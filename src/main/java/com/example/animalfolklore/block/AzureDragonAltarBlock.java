package com.example.animalfolklore.block;

import com.example.animalfolklore.entity.AzureDragonEntity;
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
 * 청룡의 제단: 하늘섬 정자 안. 청룡의 공물을 들고 우클릭하면 동쪽 하늘에 구름이 몰려들었다가 걷히며 청룡이 나타난다.
 */
public class AzureDragonAltarBlock extends Block {
    /** 새 회오리 산 고원의 제단인가. 옛 하늘섬(지금 라이주 자리)의 제단은 false 로 예전처럼(공물) 동작한다. */
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty SKY = net.minecraft.world.level.block.state.properties.BooleanProperty.create("sky");
    /** 이번 라이주의 쉼 동안 청룡이 이미 나타났는가. */
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty RISEN = net.minecraft.world.level.block.state.properties.BooleanProperty.create("risen");

    public AzureDragonAltarBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(com.example.animalfolklore.midboss.MidbossLair.defaults(this.stateDefinition.any()).setValue(SKY, false).setValue(RISEN, false));
    }

    // ---- 중간보스 자리 (MidbossLair) ----

    /** 사방신 던전 제단은 지키는 중간보스를 쓰러뜨리기 전엔 보이지도 만져지지도 않는다. */
    public static boolean hidden(BlockState state) {
        return state.getValue(SKY) && (state.getValue(com.example.animalfolklore.midboss.MidbossLair.LAIR) != com.example.animalfolklore.midboss.MidbossLair.RESTING);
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
        builder.add(com.example.animalfolklore.midboss.MidbossLair.LAIR, com.example.animalfolklore.midboss.MidbossLair.LAIR_DAY, SKY, RISEN);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, net.minecraft.util.RandomSource random) {
        com.example.animalfolklore.midboss.MidbossLair.randomTick(state, level, pos);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, net.minecraft.util.RandomSource random) {
        com.example.animalfolklore.midboss.MidbossLair.tick(com.example.animalfolklore.midboss.MidbossLair.Kind.RAIJU, level.getBlockState(pos), level, pos);
    }

    /** 회오리 산 고원: 라이주가 쓰러져 쉬는 동안 정자(반경 12)에 서바이벌 플레이어가 다가오면 동쪽 하늘 구름 속에서 청룡이 나타난다 (한 번의 쉼에 한 번). */
    private void sky(ServerLevel level, BlockPos pos, net.minecraft.world.entity.LivingEntity force) {
        BlockState s = level.getBlockState(pos);
        if (!s.is(this)) return;
        boolean resting = s.getValue(com.example.animalfolklore.midboss.MidbossLair.LAIR) == com.example.animalfolklore.midboss.MidbossLair.RESTING;
        if (!resting) {
            if (s.getValue(RISEN)) level.setBlock(pos, s.setValue(RISEN, false), Block.UPDATE_CLIENTS);
            return;
        }
        net.minecraft.world.entity.LivingEntity who = force;
        if (who == null || !level.getEntitiesOfClass(AzureDragonEntity.class, new AABB(pos).inflate(160.0)).isEmpty()) return;
        AzureDragonEntity dragon = ModEntities.AZURE_DRAGON.get().create(level, EntitySpawnReason.TRIGGERED);
        if (dragon == null) return;
        dragon.snapTo(pos.getX() + 0.5 + 70.0, pos.getY() + 18.0, pos.getZ() + 0.5, 90.0f, 0.0f);
        dragon.setHome(pos);
        level.addFreshEntity(dragon);
        level.setBlock(pos, s.setValue(RISEN, true), Block.UPDATE_CLIENTS);
        level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 70.5, pos.getY() + 18, pos.getZ() + 0.5, 200, 8, 4, 8, 0.05);
        level.playSound(null, pos, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 8.0f, 0.6f);
        for (ServerPlayer nearby : level.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(128.0))) {
            nearby.sendSystemMessage(Component.translatable("message.animalfolklore.azure_dragon_risen").withStyle(ChatFormatting.AQUA));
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
        if (state.getValue(SKY)) {   // 사방신 던전 제단: 중간보스를 쓰러뜨린 뒤(쉬는 동안)에만 우클릭을 받는다
            if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;
            if (state.getValue(com.example.animalfolklore.midboss.MidbossLair.LAIR) != com.example.animalfolklore.midboss.MidbossLair.RESTING) {
                return InteractionResult.FAIL;
            }
            BlockState before = state.setValue(RISEN, false);
            serverLevel.setBlock(pos, before, Block.UPDATE_CLIENTS);
            this.sky(serverLevel, pos, player);
            if (!serverLevel.getBlockState(pos).getValue(RISEN)) {   // 이미 나와 있음
                if (player instanceof ServerPlayer sp) sp.sendSystemMessage(Component.translatable("message.animalfolklore.altar_busy").withStyle(ChatFormatting.GRAY), true);
                return InteractionResult.FAIL;
            }
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        if (!serverLevel.getEntitiesOfClass(AzureDragonEntity.class, new AABB(pos).inflate(160.0)).isEmpty()) {
            if (player instanceof ServerPlayer sp) {
                sp.sendSystemMessage(Component.translatable("message.animalfolklore.azure_dragon_already").withStyle(ChatFormatting.GRAY), true);
            }
            return InteractionResult.FAIL;
        }
        AzureDragonEntity dragon = ModEntities.AZURE_DRAGON.get().create(serverLevel, EntitySpawnReason.TRIGGERED);
        if (dragon == null) {
            return InteractionResult.FAIL;
        }
        // 동쪽 하늘에 구름이 몰려든다: 그 속에서 섬 쪽(서쪽)을 보며 나타난다
        dragon.snapTo(pos.getX() + 0.5 + 70.0, pos.getY() + 18.0, pos.getZ() + 0.5, 90.0f, 0.0f);
        dragon.setHome(pos);
        serverLevel.addFreshEntity(dragon);

        serverLevel.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 60, 0.4, 1.5, 0.4, 0.05);
        serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 40, 0.6, 0.6, 0.6, 0.5);
        serverLevel.playSound(null, pos, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 6.0f, 0.7f);
        for (ServerPlayer nearby : serverLevel.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(96.0))) {
            nearby.sendSystemMessage(Component.translatable("message.animalfolklore.azure_dragon_summoned").withStyle(ChatFormatting.AQUA));
        }
        return InteractionResult.SUCCESS;
    }
}
