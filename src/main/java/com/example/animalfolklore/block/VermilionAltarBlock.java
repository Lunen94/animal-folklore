package com.example.animalfolklore.block;

import com.example.animalfolklore.entity.VermilionBirdEntity;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 주작의 제단: 화산 둥지 한가운데 섬 위에 있다.
 * 주작의 공물을 들고 우클릭하면 남쪽 하늘에서 주작이 날아온다 (이미 날고 있으면 안 된다).
 */
public class VermilionAltarBlock extends Block {
    /** 새 화산(산등성이·분화구 문)의 둥지 제단인가. 옛 화산의 제단은 false 로 예전처럼 동작한다. */
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty NEST = net.minecraft.world.level.block.state.properties.BooleanProperty.create("nest");
    /** 이번 필방의 쉼 동안 주작이 이미 솟아올랐는가. */
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty RISEN = net.minecraft.world.level.block.state.properties.BooleanProperty.create("risen");
    /** 주작이 나타나는 곳: 제단에서 남쪽(+Z)으로 120블록, 위로 45블록. */
    private static final int ARRIVE_SOUTH = 120;
    private static final int ARRIVE_UP = 45;

    public VermilionAltarBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(com.example.animalfolklore.midboss.MidbossLair.defaults(this.stateDefinition.any()).setValue(NEST, false).setValue(RISEN, false));
    }

    // ---- 중간보스 자리 (MidbossLair) ----

    /** 사방신 던전 제단은 지키는 중간보스를 쓰러뜨리기 전엔 보이지도 만져지지도 않는다. */
    public static boolean hidden(BlockState state) {
        return state.getValue(NEST) && (state.getValue(com.example.animalfolklore.midboss.MidbossLair.LAIR) != com.example.animalfolklore.midboss.MidbossLair.RESTING);
    }

    @Override
    protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        return hidden(state) ? net.minecraft.world.phys.shapes.Shapes.empty() : net.minecraft.world.phys.shapes.Shapes.block();
    }

    @Override
    protected net.minecraft.world.level.block.RenderShape getRenderShape(BlockState state) {
        return hidden(state) ? net.minecraft.world.level.block.RenderShape.INVISIBLE : net.minecraft.world.level.block.RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(com.example.animalfolklore.midboss.MidbossLair.LAIR, com.example.animalfolklore.midboss.MidbossLair.LAIR_DAY, NEST, RISEN);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, net.minecraft.util.RandomSource random) {
        com.example.animalfolklore.midboss.MidbossLair.randomTick(state, level, pos);
    }

    /** 사방신 제단 공용: 중간보스가 쉬고 사방신이 아직 안 나왔으면 2초 뒤에 다시 살핀다 (중간보스 자리의 1분짜리 쉼 틱보다 먼저 잡아 둔다). */
    static void waitTick(ServerLevel level, BlockPos pos, Block block) {
        BlockState s = level.getBlockState(pos);
        if (!s.is(block) || !s.hasProperty(com.example.animalfolklore.midboss.MidbossLair.LAIR)) return;
        if (s.getValue(com.example.animalfolklore.midboss.MidbossLair.LAIR) != com.example.animalfolklore.midboss.MidbossLair.RESTING) return;
        for (var p : s.getProperties()) {
            if (p.getName().equals("risen") && Boolean.TRUE.equals(s.getValue(p))) return;
        }
        level.scheduleTick(pos, block, 40);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, net.minecraft.util.RandomSource random) {
        com.example.animalfolklore.midboss.MidbossLair.tick(com.example.animalfolklore.midboss.MidbossLair.Kind.BIFANG, level.getBlockState(pos), level, pos);
    }

    /** 새 화산: 필방이 쓰러져 쉬는 동안 분화구에 서바이벌 플레이어가 들어서면 주작이 용암 호수에서 솟아오른다 (한 번의 쉼에 한 번). */
    private void nest(ServerLevel level, BlockPos pos, net.minecraft.world.entity.LivingEntity force) {
        BlockState s = level.getBlockState(pos);
        if (!s.is(this)) return;
        boolean resting = s.getValue(com.example.animalfolklore.midboss.MidbossLair.LAIR) == com.example.animalfolklore.midboss.MidbossLair.RESTING;
        if (!resting) {
            if (s.getValue(RISEN)) level.setBlock(pos, s.setValue(RISEN, false), Block.UPDATE_CLIENTS);
            return;
        }
        net.minecraft.world.entity.LivingEntity who = force;
        if (who == null || !level.getEntitiesOfClass(VermilionBirdEntity.class, new AABB(pos).inflate(256.0)).isEmpty()) return;
        VermilionBirdEntity bird = ModEntities.VERMILION_BIRD.get().create(level, EntitySpawnReason.TRIGGERED);
        if (bird == null) return;
        bird.snapTo(pos.getX() + 0.5, pos.getY() + 4, pos.getZ() - 10.5, 180.0f, 0.0f);
        bird.setHome(pos);
        level.addFreshEntity(bird);
        level.setBlock(pos, s.setValue(RISEN, true), Block.UPDATE_CLIENTS);
        level.sendParticles(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() - 3, pos.getZ() - 10.5, 120, 4, 1, 4, 0.0);
        level.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 2, pos.getZ() - 10.5, 200, 3, 4, 3, 0.1);
        level.playSound(null, pos, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 8.0f, 0.6f);
        for (ServerPlayer nearby : level.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(160.0))) {
            nearby.sendSystemMessage(Component.translatable("message.animalfolklore.vermilion_risen").withStyle(ChatFormatting.RED));
        }
    }

    /** 공물 없이 빈손·아무 손으로 우클릭해도 깨운다 (2026-12-16 사용자: 사방신 제물 삭제). */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return this.useItemOn(ItemStack.EMPTY, state, level, pos, player, InteractionHand.MAIN_HAND, hit);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(NEST)) {   // 사방신 던전 제단: 중간보스를 쓰러뜨린 뒤(쉬는 동안)에만 우클릭을 받는다
            if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;
            if (state.getValue(com.example.animalfolklore.midboss.MidbossLair.LAIR) != com.example.animalfolklore.midboss.MidbossLair.RESTING) {
                return InteractionResult.FAIL;
            }
            BlockState before = state.setValue(RISEN, false);
            serverLevel.setBlock(pos, before, Block.UPDATE_CLIENTS);
            this.nest(serverLevel, pos, player);
            if (!serverLevel.getBlockState(pos).getValue(RISEN)) {   // 이미 나와 있음
                if (player instanceof ServerPlayer sp) sp.sendSystemMessage(Component.translatable("message.animalfolklore.altar_busy").withStyle(ChatFormatting.GRAY), true);
                return InteractionResult.FAIL;
            }
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        if (!serverLevel.getEntitiesOfClass(VermilionBirdEntity.class, new AABB(pos).inflate(256.0)).isEmpty()) {
            if (player instanceof ServerPlayer sp) {
                sp.sendSystemMessage(Component.translatable("message.animalfolklore.vermilion_already").withStyle(ChatFormatting.GRAY), true);
            }
            return InteractionResult.FAIL;
        }
        VermilionBirdEntity bird = ModEntities.VERMILION_BIRD.get().create(serverLevel, EntitySpawnReason.TRIGGERED);
        if (bird == null) {
            return InteractionResult.FAIL;
        }
        bird.snapTo(pos.getX() + 0.5, pos.getY() + ARRIVE_UP, pos.getZ() + 0.5 + ARRIVE_SOUTH, 180.0f, 0.0f);
        bird.setHome(pos);
        serverLevel.addFreshEntity(bird);

        // 공물이 불타오르며 남쪽 하늘이 붉어진다
        serverLevel.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 80, 0.4, 1.5, 0.4, 0.08);
        serverLevel.sendParticles(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 20, 0.4, 0.4, 0.4, 0.0);
        serverLevel.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 2.0f, 0.5f);
        serverLevel.playSound(null, pos, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 8.0f, 0.6f);
        for (ServerPlayer nearby : serverLevel.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(160.0))) {
            nearby.sendSystemMessage(Component.translatable("message.animalfolklore.vermilion_summoned").withStyle(ChatFormatting.RED));
        }
        return InteractionResult.SUCCESS;
    }
}
