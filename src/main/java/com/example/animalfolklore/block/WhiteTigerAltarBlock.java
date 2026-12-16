package com.example.animalfolklore.block;

import com.example.animalfolklore.entity.WhiteTigerEntity;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import com.example.animalfolklore.worldgen.WhiteTigerShrinePiece;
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
 * 백호의 제단: 산봉우리 산신각 안. 백호의 공물을 들고 우클릭하면 서쪽 굴에서 백호가 포효하며 뛰쳐나온다.
 */
public class WhiteTigerAltarBlock extends Block {
    /** 새 바위산 공동의 산신각 제단인가. 옛 산신각(지금 육오 자리)의 제단은 false 로 예전처럼(공물) 동작한다. */
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty CAVERN = net.minecraft.world.level.block.state.properties.BooleanProperty.create("cavern");
    /** 이번 육오의 쉼 동안 백호가 이미 나타났는가. */
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty RISEN = net.minecraft.world.level.block.state.properties.BooleanProperty.create("risen");

    public WhiteTigerAltarBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(com.example.animalfolklore.midboss.MidbossLair.defaults(this.stateDefinition.any()).setValue(CAVERN, false).setValue(RISEN, false));
    }

    // ---- 중간보스 자리 (MidbossLair) ----

    /** 사방신 던전 제단은 지키는 중간보스를 쓰러뜨리기 전엔 보이지도 만져지지도 않는다. */
    public static boolean hidden(BlockState state) {
        return state.getValue(CAVERN) && (state.getValue(com.example.animalfolklore.midboss.MidbossLair.LAIR) != com.example.animalfolklore.midboss.MidbossLair.RESTING);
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
        builder.add(com.example.animalfolklore.midboss.MidbossLair.LAIR, com.example.animalfolklore.midboss.MidbossLair.LAIR_DAY, CAVERN, RISEN);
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
        com.example.animalfolklore.midboss.MidbossLair.tick(com.example.animalfolklore.midboss.MidbossLair.Kind.LUWU, level.getBlockState(pos), level, pos);
    }

    /** 바위산 공동: 육오가 쓰러져 쉬는 동안 산신각 안에 서바이벌 플레이어가 들어서면 백호가 나타난다 (한 번의 쉼에 한 번). */
    private void cavern(ServerLevel level, BlockPos pos, net.minecraft.world.entity.LivingEntity force) {
        BlockState s = level.getBlockState(pos);
        if (!s.is(this)) return;
        boolean resting = s.getValue(com.example.animalfolklore.midboss.MidbossLair.LAIR) == com.example.animalfolklore.midboss.MidbossLair.RESTING;
        if (!resting) {
            if (s.getValue(RISEN)) level.setBlock(pos, s.setValue(RISEN, false), Block.UPDATE_CLIENTS);
            return;
        }
        net.minecraft.world.entity.LivingEntity who = force;
        if (who == null || !level.getEntitiesOfClass(WhiteTigerEntity.class, new AABB(pos).inflate(128.0)).isEmpty()) return;
        WhiteTigerEntity tiger = ModEntities.WHITE_TIGER.get().create(level, EntitySpawnReason.TRIGGERED);
        if (tiger == null) return;
        tiger.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5 + WhiteTigerShrinePiece.TIGER_DZ, 0.0f, 0.0f);
        tiger.setHome(pos);
        level.addFreshEntity(tiger);
        level.setBlock(pos, s.setValue(RISEN, true), Block.UPDATE_CLIENTS);
        level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 2, pos.getZ() + 0.5 + WhiteTigerShrinePiece.TIGER_DZ, 80, 2, 3, 2, 0.05);
        level.playSound(null, pos, com.example.animalfolklore.registry.ModSounds.WHITE_TIGER_ROAR.get(), SoundSource.HOSTILE, 10.0f, 0.9f);
        for (ServerPlayer nearby : level.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(96.0))) {
            nearby.sendSystemMessage(Component.translatable("message.animalfolklore.white_tiger_risen").withStyle(ChatFormatting.DARK_AQUA));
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
        if (state.getValue(CAVERN)) {   // 사방신 던전 제단: 중간보스를 쓰러뜨린 뒤(쉬는 동안)에만 우클릭을 받는다
            if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;
            if (state.getValue(com.example.animalfolklore.midboss.MidbossLair.LAIR) != com.example.animalfolklore.midboss.MidbossLair.RESTING) {
                return InteractionResult.FAIL;
            }
            BlockState before = state.setValue(RISEN, false);
            serverLevel.setBlock(pos, before, Block.UPDATE_CLIENTS);
            this.cavern(serverLevel, pos, player);
            if (!serverLevel.getBlockState(pos).getValue(RISEN)) {   // 이미 나와 있음
                if (player instanceof ServerPlayer sp) sp.sendSystemMessage(Component.translatable("message.animalfolklore.altar_busy").withStyle(ChatFormatting.GRAY), true);
                return InteractionResult.FAIL;
            }
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        if (!serverLevel.getEntitiesOfClass(WhiteTigerEntity.class, new AABB(pos).inflate(96.0)).isEmpty()) {
            if (player instanceof ServerPlayer sp) {
                sp.sendSystemMessage(Component.translatable("message.animalfolklore.white_tiger_already").withStyle(ChatFormatting.GRAY), true);
            }
            return InteractionResult.FAIL;
        }
        WhiteTigerEntity tiger = ModEntities.WHITE_TIGER.get().create(serverLevel, EntitySpawnReason.TRIGGERED);
        if (tiger == null) {
            return InteractionResult.FAIL;
        }
        // 서쪽 굴 깊은 곳에서 동쪽(마당 쪽)을 보며 기다리다 뛰쳐나온다. 제단은 마당 중심에서 동쪽으로 21, 기단 위.
        double cx = pos.getX() + 0.5 - WhiteTigerShrinePiece.ALTAR_DX;
        tiger.snapTo(cx + WhiteTigerShrinePiece.CAVE_END + 5, pos.getY() - 1.0, pos.getZ() + 0.5, -90.0f, 0.0f);
        tiger.setHome(pos);
        serverLevel.addFreshEntity(tiger);

        serverLevel.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 60, 0.4, 1.5, 0.4, 0.05);
        serverLevel.sendParticles(ParticleTypes.CRIT, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 40, 0.6, 0.6, 0.6, 0.5);
        serverLevel.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 3.0f, 0.6f);
        serverLevel.playSound(null, pos, com.example.animalfolklore.registry.ModSounds.WHITE_TIGER_ROAR.get(), SoundSource.HOSTILE, 10.0f, 0.9f);
        for (ServerPlayer nearby : serverLevel.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(96.0))) {
            nearby.sendSystemMessage(Component.translatable("message.animalfolklore.white_tiger_summoned").withStyle(ChatFormatting.DARK_AQUA));
        }
        return InteractionResult.SUCCESS;
    }
}
