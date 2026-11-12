package com.example.animalfolklore.block;

import com.example.animalfolklore.entity.BlackTortoiseEntity;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import com.example.animalfolklore.worldgen.BlackTortoiseTemplePiece;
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
 * 현무의 제단: 해저 신전 한가운데. 현무의 공물을 들고 우클릭하면 북쪽 연못에서 현무가 솟아오른다.
 */
public class BlackTortoiseAltarBlock extends Block {
    public BlackTortoiseAltarBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModItems.BLACK_TORTOISE_OFFERING.get())) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        if (!serverLevel.getEntitiesOfClass(BlackTortoiseEntity.class, new AABB(pos).inflate(96.0)).isEmpty()) {
            if (player instanceof ServerPlayer sp) {
                sp.sendSystemMessage(Component.translatable("message.animalfolklore.black_tortoise_already").withStyle(ChatFormatting.GRAY), true);
            }
            return InteractionResult.FAIL;
        }
        BlackTortoiseEntity tortoise = ModEntities.BLACK_TORTOISE.get().create(serverLevel, EntitySpawnReason.TRIGGERED);
        if (tortoise == null) {
            return InteractionResult.FAIL;
        }
        stack.consume(1, player);
        // 북쪽 연못 깊은 곳에서 남쪽(제단 쪽)을 보며 솟아오른다
        tortoise.snapTo(pos.getX() + 0.5, pos.getY() - 11.0, pos.getZ() + 0.5 + BlackTortoiseTemplePiece.POOL_DZ, 0.0f, 0.0f);
        tortoise.setHome(pos);
        serverLevel.addFreshEntity(tortoise);

        serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 80, 0.4, 1.5, 0.4, 0.05);
        serverLevel.sendParticles(ParticleTypes.NAUTILUS, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 40, 0.6, 0.6, 0.6, 0.5);
        serverLevel.playSound(null, pos, SoundEvents.CONDUIT_ACTIVATE, SoundSource.BLOCKS, 3.0f, 0.5f);
        serverLevel.playSound(null, pos, SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 6.0f, 0.5f);
        for (ServerPlayer nearby : serverLevel.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(96.0))) {
            nearby.sendSystemMessage(Component.translatable("message.animalfolklore.black_tortoise_summoned").withStyle(ChatFormatting.DARK_AQUA));
        }
        return InteractionResult.SUCCESS;
    }
}
