package com.example.animalfolklore.item;

import com.example.animalfolklore.entity.HaetaeEntity;
import com.example.animalfolklore.registry.ModEntities;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * 해태의 목걸이: 해태 갈기 5개 + 금괴(방울)로 만든다.
 * 쓰면 길들여진 해태가 곁에 나타나고, 다시 쓰면 목걸이로 돌아간다.
 * 돌아가 있는 동안 초당 체력 1씩 회복하고, 쓰러지면 5분 동안 쉬어야 다시 부를 수 있다.
 */
public class HaetaeNecklaceItem extends TooltipItem {
    public HaetaeNecklaceItem(Properties properties) {
        super(properties, "haetae_necklace", 3);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        String id = tag.getStringOr(HaetaeEntity.NECKLACE_ID, "");
        long now = serverLevel.getGameTime();

        if (!id.isEmpty()) {
            // ---- 돌려보내기 ----
            HaetaeEntity haetae = find(serverLevel, UUID.fromString(id));
            if (haetae != null && haetae.isAlive()) {
                tag.putFloat(HaetaeEntity.NECKLACE_HEALTH, haetae.getHealth());
                ((ServerLevel) haetae.level()).sendParticles(ParticleTypes.CLOUD, haetae.getX(), haetae.getY() + 0.8, haetae.getZ(),
                        25, 0.6, 0.6, 0.6, 0.03);
                haetae.ejectPassengers();
                haetae.discard();
            }
            tag.remove(HaetaeEntity.NECKLACE_ID);
            tag.putLong(HaetaeEntity.NECKLACE_RECALLED, now);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            stack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
            level.playSound(null, player.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 0.6f, 1.6f);
            serverPlayer.sendSystemMessage(Component.translatable("message.animalfolklore.haetae_recalled"), true);
            player.getCooldowns().addCooldown(stack, 20);
            return InteractionResult.SUCCESS;
        }

        long resting = tag.getLongOr(HaetaeEntity.NECKLACE_RESTING, 0L);
        if (resting > now) {
            serverPlayer.sendSystemMessage(Component.translatable("message.animalfolklore.haetae_resting",
                    (resting - now + 19) / 20).withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.FAIL;
        }

        // ---- 불러내기 ----
        HaetaeEntity haetae = ModEntities.HAETAE.get().create(serverLevel, EntitySpawnReason.MOB_SUMMONED);
        if (haetae == null) {
            return InteractionResult.FAIL;
        }
        Vec3 look = Vec3.directionFromRotation(0.0f, player.getYRot());
        haetae.snapTo(player.getX() + look.x * 2.0, player.getY(), player.getZ() + look.z * 2.0, player.getYRot() + 180.0f, 0.0f);
        haetae.makeCompanion(player);
        if (tag.contains(HaetaeEntity.NECKLACE_HEALTH)) {
            float stored = tag.getFloatOr(HaetaeEntity.NECKLACE_HEALTH, haetae.getMaxHealth());
            long away = now - tag.getLongOr(HaetaeEntity.NECKLACE_RECALLED, now);
            haetae.setHealth(Math.min(haetae.getMaxHealth(), stored + away / 20.0f)); // 쉬는 동안 초당 1 회복
        }
        serverLevel.addFreshEntity(haetae);

        tag.putString(HaetaeEntity.NECKLACE_ID, haetae.getUUID().toString());
        tag.remove(HaetaeEntity.NECKLACE_RESTING);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true); // 불러낸 동안 빛난다
        serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()),
                haetae.getX(), haetae.getY() + 0.8, haetae.getZ(), 40, 0.6, 0.6, 0.6, 0.15);
        level.playSound(null, haetae.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 0.8f, 1.2f);
        level.playSound(null, haetae.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.NEUTRAL, 1.0f, 1.3f);
        serverPlayer.sendSystemMessage(Component.translatable("message.animalfolklore.haetae_summoned"), true);
        player.getCooldowns().addCooldown(stack, 20);
        return InteractionResult.SUCCESS;
    }

    private static HaetaeEntity find(ServerLevel any, UUID id) {
        for (ServerLevel level : any.getServer().getAllLevels()) {
            Entity entity = level.getEntity(id);
            if (entity instanceof HaetaeEntity haetae) {
                return haetae;
            }
        }
        return null;
    }
}
