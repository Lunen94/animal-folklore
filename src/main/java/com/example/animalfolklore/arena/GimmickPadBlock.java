package com.example.animalfolklore.arena;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 문양 발판: 보스 싸움터의 파훼 장치 자리에 깔린다. 밟으면 빛나고, 발악 때는 써야 할 장치의 발판이 초록으로 빛난다.
 * 피뢰침 발판은 부름을 받았을 때 밟으면 금빛으로 켜진다 (청룡의 천둥 용: 셋을 켜면 막는다).
 */
public class GimmickPadBlock extends Block {
    public enum Kind implements StringRepresentable {
        WATER, SHELTER, FIRE, HIGH, ROD, ROCK;

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public static final int OFF = 0, STEPPED = 1, CALLED = 2, CHARGED = 3;
    public static final EnumProperty<Kind> KIND = EnumProperty.create("kind", Kind.class);
    public static final IntegerProperty GLOW = IntegerProperty.create("glow", 0, 3);
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 1, 16);

    public GimmickPadBlock(Properties p) {
        super(p);
        this.registerDefaultState(this.stateDefinition.any().setValue(KIND, Kind.SHELTER).setValue(GLOW, OFF));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(KIND, GLOW);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean intersects) {
        if (level instanceof ServerLevel sl && entity instanceof Player p && !p.isSpectator()) step(sl, pos, state);
    }

    /** 플레이어가 밟았다. */
    static void step(ServerLevel level, BlockPos pos, BlockState state) {
        int glow = state.getValue(GLOW);
        if (glow == OFF) {
            level.setBlock(pos, state.setValue(GLOW, STEPPED), Block.UPDATE_CLIENTS);
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.5f, 1.4f);
            level.scheduleTick(pos, state.getBlock(), 20);
        } else if (glow == CALLED && state.getValue(KIND) == Kind.ROD) {
            level.setBlock(pos, state.setValue(GLOW, CHARGED), Block.UPDATE_CLIENTS);
            level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.5f, 1.8f);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 30, 0.4, 0.8, 0.4, 0.2);
        }
    }

    /** 밟힌 빛은 발을 떼면, 부른 빛은 때가 지나면 꺼진다. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(GLOW) == OFF) return;
        if (state.getValue(GLOW) == STEPPED && !level.getEntitiesOfClass(Player.class, new AABB(pos), p -> !p.isSpectator()).isEmpty()) {
            level.scheduleTick(pos, this, 20);
            return;
        }
        level.setBlock(pos, state.setValue(GLOW, OFF), Block.UPDATE_CLIENTS);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(GLOW) < CALLED || random.nextInt(3) != 0) return;
        level.addParticle(state.getValue(GLOW) == CHARGED ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.HAPPY_VILLAGER,
                pos.getX() + random.nextDouble(), pos.getY() + 0.2 + random.nextDouble() * 1.5, pos.getZ() + random.nextDouble(), 0, 0.06, 0);
    }
}
