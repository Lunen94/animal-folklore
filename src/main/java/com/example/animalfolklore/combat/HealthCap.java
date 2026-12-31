package com.example.animalfolklore.combat;

import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * 바닐라의 최대 체력 상한 1024 를 올린다 (사용자 지적 2026-12-24: 기린 3000·오딘 2700 이 모두 1024 로 잘리고 있었다).
 * 다른 모드가 이미 더 올렸으면 그대로 둔다. 서버와 클라이언트 둘 다 올려야 체력바가 맞다.
 */
public final class HealthCap {
    private HealthCap() {}

    private static final double OLD = 1024.0, CAP = 1_000_000.0;

    public static void init(IEventBus modBus) {
        modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(HealthCap::raise));
        NeoForge.EVENT_BUS.addListener(HealthCap::onJoin);
    }

    private static void raise() {
        if (Attributes.MAX_HEALTH.value() instanceof RangedAttribute a && a.maxValue < CAP) a.maxValue = CAP;
        // 방어력 30·강도 20 상한도 올린다 (사용자 결정 2026-12-31)
        if (Attributes.ARMOR.value() instanceof RangedAttribute a && a.maxValue < 100.0) a.maxValue = 100.0;
        if (Attributes.ARMOR_TOUGHNESS.value() instanceof RangedAttribute a && a.maxValue < 50.0) a.maxValue = 50.0;
        LogUtils.getLogger().info("Max health cap: 3000 -> {}", Attributes.MAX_HEALTH.value().sanitizeValue(3000.0));
    }

    /** 상한에 잘린 채 저장된 다치지 않은 보스는 새 최대 체력까지 채운다 (반쯤 죽은 것으로 여겨 발악부터 시작하지 않게). */
    private static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof LivingEntity e)) return;
        if (e.getHealth() == (float) OLD && e.getMaxHealth() > OLD) e.setHealth(e.getMaxHealth());
    }
}
