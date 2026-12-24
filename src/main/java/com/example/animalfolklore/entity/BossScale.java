package com.example.animalfolklore.entity;

import java.util.Map;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * 보스 크기 배율 (2026-12-24 사용자 결정: 온몸과 패턴이 보이게 줄인다. 키 6~9블록).
 * 사방신은 모델·몸 상자·부위 히트박스가 함께 이 배율을 쓰고, 나머지 보스는 SCALE 속성을 쓴다.
 */
public final class BossScale {
    /** 부위 상자의 기본 배율 (이무기). */
    public static final float S = 1.3f;
    /** 예전 1.3 에 백호 0.55 · 현무 0.5 · 주작 0.6 · 청룡 0.75 를 곱했다. */
    public static final float TIGER = 0.72f, TORTOISE = 0.65f, VERMILION = 0.78f, AZURE = 0.98f;
    /** 백호의 공격 거리·범위: 몸보다 덜 줄인다. */
    public static final float TIGER_REACH = 1.0f;

    /** SCALE 속성을 쓰는 보스: {예전 값, 새 값}. 이미 나와 있던 보스도 불러올 때 새 크기가 된다. */
    private static final Map<String, double[]> RESIZED = Map.of(
            "luwu", new double[]{3.5, 1.4}, "qiongqi", new double[]{7.0, 2.8}, "taotie", new double[]{4.0, 1.8}, "bifang", new double[]{2.1, 1.05},
            "fenrir", new double[]{4.2, 2.1}, "taowu", new double[]{4.9, 2.45}, "surtr", new double[]{2.6, 1.45}, "hel", new double[]{5.2, 2.9}, "hundun", new double[]{6.5, 3.7});

    private BossScale() {
    }

    static float part(LivingEntity boss) {
        return boss instanceof WhiteTigerEntity ? TIGER : boss instanceof BlackTortoiseEntity ? TORTOISE : boss instanceof VermilionBirdEntity ? VERMILION : boss instanceof AzureDragonEntity ? AZURE : S;
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(BossScale::onJoin);
    }

    private static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof LivingEntity e)) return;
        var key = EntityType.getKey(e.getType());
        double[] r = key.getNamespace().equals(com.example.animalfolklore.AnimalFolklore.MODID) ? RESIZED.get(key.getPath()) : null;
        var scale = r == null ? null : e.getAttribute(Attributes.SCALE);
        if (scale != null && Math.abs(scale.getBaseValue() - r[0]) < 0.01) scale.setBaseValue(r[1]);
    }
}
