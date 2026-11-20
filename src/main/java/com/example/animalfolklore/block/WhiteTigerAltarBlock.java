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
import net.minecraft.world.phys.BlockHitResult;

/**
 * 백호의 제단: 산봉우리 산신각 안. 백호의 공물을 들고 우클릭하면 서쪽 굴에서 백호가 포효하며 뛰쳐나온다.
 */
public class WhiteTigerAltarBlock extends Block {
    public WhiteTigerAltarBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(com.example.animalfolklore.midboss.MidbossLair.defaults(this.stateDefinition.any()));
    }

    // ---- 중간보스 자리 (MidbossLair) ----

    @Override
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(com.example.animalfolklore.midboss.MidbossLair.LAIR, com.example.animalfolklore.midboss.MidbossLair.LAIR_DAY);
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
        com.example.animalfolklore.midboss.MidbossLair.tick(com.example.animalfolklore.midboss.MidbossLair.Kind.BULGASARI, state, level, pos);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModItems.WHITE_TIGER_OFFERING.get())) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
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
        stack.consume(1, player);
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
