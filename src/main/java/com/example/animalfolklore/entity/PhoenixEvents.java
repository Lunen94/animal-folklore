package com.example.animalfolklore.entity;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import com.example.animalfolklore.registry.ModItems;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/** 불사조가 주인 대신 환생을 써서 주인을 살린다 (불사의 토템과 같은 효과). */
public final class PhoenixEvents {
    private static final double SEARCH_RADIUS = 24.0;

    private PhoenixEvents() {}

    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        List<PhoenixEntity> phoenixes = level.getEntitiesOfClass(PhoenixEntity.class,
                player.getBoundingBox().inflate(SEARCH_RADIUS),
                p -> p.isAlive() && p.isTame() && p.isOwnedBy(player) && p.canRevive());
        if (phoenixes.isEmpty()) {
            return;
        }
        event.setCanceled(true);
        phoenixes.get(0).sacrificeFor(level, player);

        player.setHealth(10.0f);
        player.removeAllEffects();
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
        player.clearFire();
        level.broadcastEntityEvent(player, (byte) 35); // 불사의 토템 연출
    }

    /** 불사조의 재에 주인을 새긴다: 원래 주인이 재를 쓰면 길들여진 채로 다시 태어난다. */
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof PhoenixEntity phoenix)) {
            return;
        }
        UUID owner = phoenix.getOwnerUuid();
        if (owner == null) {
            return;
        }
        for (ItemEntity drop : event.getDrops()) {
            if (drop.getItem().is(ModItems.PHOENIX_ASHES.get())) {
                CompoundTag tag = new CompoundTag();
                tag.putString(PhoenixEntity.ASHES_OWNER_KEY, owner.toString());
                drop.getItem().set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            }
        }
    }

    /** 목걸이로 불러낸 해태는 아무것도 떨구지 않는다 (목걸이 복제 방지). */
    public static void onHaetaeDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof HaetaeEntity haetae && haetae.isCompanion()) {
            event.setCanceled(true);
        }
    }
}
