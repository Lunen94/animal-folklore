package com.example.animalfolklore.imugi;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;

/**
 * 용소의 심장: 이무기의 소(폭포 아래 호수) 바닥 한가운데 숨어 있다 (부술 수 없다).
 * <ul>
 *   <li>잠잠함(0): 서바이벌 플레이어가 호수 가까이(30블록) 오면 이무기가 떠오른다. 그때 비가 오면 숨겨진 이무기.</li>
 *   <li>깨어남(1): 이무기가 호수에 있다. 이무기가 떠나면(아무도 없거나 비가 그침) 다시 잠잠함.</li>
 *   <li>쉼(2): 이무기가 쓰러졌다. 마크 7일 뒤 새 이무기가 자란다 (쓰러진 날을 월드 날짜로 적어 두므로, 멀리 가 있어도 날은 흐른다).</li>
 *   <li>승천(3): 이무기가 신룡이 되어 떠났다. 다시는 나오지 않는다.</li>
 * </ul>
 */
public class ImugiPoolHeartBlock extends Block {
    public static final MapCodec<ImugiPoolHeartBlock> CODEC = simpleCodec(ImugiPoolHeartBlock::new);
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 3);
    /** 쓰러진 날 (월드 날짜 % 64). */
    public static final IntegerProperty DAY = IntegerProperty.create("day", 0, 63);
    public static final int REST_DAYS = 7;
    public static final int READY = 0, AWAKE = 1, RESTING = 2, ASCENDED = 3;
    static final int CHECK = 40, REST_STEP = 1200, NEAR = 30;

    static int day(Level level) {
        return (int) ((level.getGameTime() / 24000L) % 64L);
    }

    public ImugiPoolHeartBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(STAGE, READY).setValue(DAY, 0));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE, DAY);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!oldState.is(this)) level.scheduleTick(pos, this, CHECK);
    }

    /** 물낯 (가장 위 물 블록). */
    static BlockPos surface(Level level, BlockPos heart) {
        BlockPos.MutableBlockPos p = heart.above().mutable();
        int guard = 0;
        while (level.getFluidState(p.above()).is(FluidTags.WATER) && guard++ < 24) p.move(0, 1, 0);
        return p.immutable();
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int stage = state.getValue(STAGE);
        switch (stage) {
            case READY -> {
                BlockPos top = surface(level, pos);
                AABB near = new AABB(top).inflate(NEAR, 24, NEAR);
                net.minecraft.world.entity.LivingEntity p = level.getNearestPlayer(top.getX() + 0.5, top.getY(), top.getZ() + 0.5, NEAR, e -> e instanceof Player pl && !pl.isCreative() && !pl.isSpectator());
                if (p == null) p = level.getEntitiesOfClass(com.example.animalfolklore.standin.StandInEntity.class, near, net.minecraft.world.entity.LivingEntity::isAlive).stream().findFirst().orElse(null);   // 시험용 대타
                if (p != null && level.getEntitiesOfClass(ImugiEntity.class, near.inflate(40)).isEmpty()) {
                    ImugiEntity.rise(level, pos, top, p);
                    level.setBlock(pos, state.setValue(STAGE, AWAKE), 2);
                }
                level.scheduleTick(pos, this, CHECK);
            }
            case AWAKE -> {
                boolean here = !level.getEntitiesOfClass(ImugiEntity.class, new AABB(pos).inflate(96), i -> pos.equals(i.heart())).isEmpty();
                if (!here) level.setBlock(pos, state.setValue(STAGE, READY), 2);
                level.scheduleTick(pos, this, CHECK);
            }
            case RESTING -> {
                int passed = (day(level) - state.getValue(DAY) + 64) % 64;
                boolean ready = passed > REST_DAYS;   // 7일이 다 지나면
                if (ready) level.setBlock(pos, state.setValue(STAGE, READY), 2);
                level.scheduleTick(pos, this, ready ? CHECK : REST_STEP);
            }
            default -> {
            }
        }
    }

    /** 이무기가 쓰러짐 / 승천함. */
    static void report(ServerLevel level, BlockPos heart, boolean ascended) {
        BlockState s = level.getBlockState(heart);
        if (!(s.getBlock() instanceof ImugiPoolHeartBlock block)) return;
        level.setBlock(heart, ascended ? s.setValue(STAGE, ASCENDED) : s.setValue(STAGE, RESTING).setValue(DAY, day(level)), 2);
        if (!ascended) level.scheduleTick(heart, block, REST_STEP);
    }
}
