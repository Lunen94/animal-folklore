package com.example.animalfolklore.qilin;

import com.example.animalfolklore.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 기린의 제단: 기린의 신전 동·서·남·북 끝에 하나씩 (facing = 그 방향).
 * 그 방향을 맡은 사방신의 진기(동 청룡 · 서 백호 · 남 주작 · 북 현무)를 들고 우클릭하면 진기를 바친다.
 * 네 제단이 모두 차면 하늘이 뚫린 신전 가운데로 기린이 내려오고, 제단은 다시 빈다.
 */
public class QilinAltarBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<QilinAltarBlock> CODEC = simpleCodec(QilinAltarBlock::new);
    public static final BooleanProperty FILLED = BooleanProperty.create("filled");
    /** 제단에서 신전 가운데까지 (tools/qilin_temple_gen.py ALTAR_R). */
    public static final int CENTER_DISTANCE = 42;
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 14, 15);

    public QilinAltarBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.EAST).setValue(FILLED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FILLED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    /** 이 방향 제단이 받는 진기. */
    public static Item spiritFor(Direction d) {
        return switch (d) {
            case EAST -> ModItems.AZURE_DRAGON_SPIRIT.get();
            case WEST -> ModItems.WHITE_TIGER_SPIRIT.get();
            case SOUTH -> ModItems.VERMILION_SPIRIT.get();
            default -> ModItems.BLACK_TORTOISE_SPIRIT.get();
        };
    }

    private static int color(Direction d) {
        return switch (d) {
            case EAST -> 0x2F7BFF;
            case WEST -> 0xF2F2F2;
            case SOUTH -> 0xE0302A;
            default -> 0x3A2A4A;
        };
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        Direction side = state.getValue(FACING);
        if (state.getValue(FILLED)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!stack.is(spiritFor(side))) {
            if (player instanceof ServerPlayer sp) {
                sp.displayClientMessage(Component.translatable("message.animalfolklore.qilin_altar.needs." + side.getSerializedName())
                        .withStyle(ChatFormatting.GRAY), true);
            }
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!(level instanceof ServerLevel server)) {
            return InteractionResult.SUCCESS;
        }
        BlockPos center = pos.relative(side.getOpposite(), CENTER_DISTANCE);
        if (!server.getEntitiesOfClass(QilinEntity.class, new AABB(center).inflate(120.0)).isEmpty()) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.qilin_altar.already").withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.FAIL;
        }
        stack.consume(1, player);
        server.setBlock(pos, state.setValue(FILLED, true), Block.UPDATE_ALL);
        server.sendParticles(new DustParticleOptions(color(side), 2.0f), pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 40, 0.4, 0.8, 0.4, 0);
        server.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 20, 0.2, 1.5, 0.2, 0.05);
        server.playSound(null, pos, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 2.0f, 0.8f);
        int filled = 0;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockState other = server.getBlockState(center.relative(d, CENTER_DISTANCE));
            if (other.getBlock() instanceof QilinAltarBlock && other.getValue(FACING) == d && other.getValue(FILLED)) filled++;
        }
        for (ServerPlayer near : server.getEntitiesOfClass(ServerPlayer.class, new AABB(center).inflate(96.0))) {
            near.displayClientMessage(Component.translatable("message.animalfolklore.qilin_altar.filled", Component.translatable(
                    "message.animalfolklore.qilin_altar.side." + side.getSerializedName()), filled).withStyle(ChatFormatting.GOLD), true);
        }
        if (filled == 4) summon(server, center);
        return InteractionResult.SUCCESS;
    }

    /** 네 제단이 다 찼다: 제단을 비우고 기린을 내린다. */
    static void summon(ServerLevel level, BlockPos center) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos a = center.relative(d, CENTER_DISTANCE);
            BlockState s = level.getBlockState(a);
            if (s.getBlock() instanceof QilinAltarBlock) level.setBlock(a, s.setValue(FILLED, false), Block.UPDATE_ALL);
            // 네 제단에서 가운데로 빛줄기
            for (int i = 0; i <= CENTER_DISTANCE; i += 2) {
                BlockPos p = a.relative(d.getOpposite(), i);
                level.sendParticles(new DustParticleOptions(color(d), 2.5f), p.getX() + 0.5, p.getY() + 1.5, p.getZ() + 0.5, 3, 0.2, 0.2, 0.2, 0);
            }
        }
        QilinEntity qilin = QilinRegistry.QILIN.get().create(level, EntitySpawnReason.TRIGGERED);
        if (qilin == null) return;
        // 가운데 둥근 단 맨 윗면 (두 단으로 솟아 있다): 가운데 아래에서 위로 올라가며 찾는다
        BlockPos floor = center.below(2);
        for (int i = 0; i < 6 && !level.getBlockState(floor.above()).isAir(); i++) floor = floor.above();
        qilin.snapTo(floor.getX() + 0.5, floor.getY() + 12.0, floor.getZ() + 0.5, level.getRandom().nextFloat() * 360f, 0f);
        qilin.setHome(floor);
        level.addFreshEntity(qilin);
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (bolt != null) {
            bolt.snapTo(floor.getX() + 0.5, floor.getY(), floor.getZ() + 0.5);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        level.sendParticles(ParticleTypes.END_ROD, floor.getX() + 0.5, floor.getY() + 8, floor.getZ() + 0.5, 300, 1.0, 10.0, 1.0, 0.05);
        level.sendParticles(new DustParticleOptions(0xFFD34A, 3.0f), floor.getX() + 0.5, floor.getY() + 1, floor.getZ() + 0.5, 200, 6, 1, 6, 0);
        level.playSound(null, floor, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 8.0f, 0.8f);
        level.playSound(null, floor, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 8.0f, 1.3f);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(center).inflate(128.0))) {
            p.sendSystemMessage(Component.translatable("message.animalfolklore.qilin.summoned").withStyle(ChatFormatting.GOLD));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(FILLED) || random.nextInt(3) == 0) {
            level.addParticle(new DustParticleOptions(color(state.getValue(FACING)), state.getValue(FILLED) ? 1.6f : 0.8f),
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.6, pos.getY() + 1.0 + random.nextDouble() * (state.getValue(FILLED) ? 1.5 : 0.3),
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.6, 0, 0.02, 0);
        }
    }
}
