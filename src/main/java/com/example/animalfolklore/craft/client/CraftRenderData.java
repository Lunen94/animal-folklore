package com.example.animalfolklore.craft.client;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.util.context.ContextKey;

/** 몸·머리 장신구가 플레이어 렌더 상태에 싣는 값. */
public final class CraftRenderData {
    /** 몸 장신구 겉옷: 1 = 검붉은 흰 털옷, 2 = 매머드 뼈 갑옷 (없거나 0이면 그리지 않는다). */
    public static final ContextKey<Integer> TOP = new ContextKey<>(AnimalFolklore.id("worn_top"));
    /** 천상천하 유아독존 광배. */
    public static final ContextKey<Boolean> HALO = new ContextKey<>(AnimalFolklore.id("worn_halo"));

    /** 아마로크 발톱 장갑을 주 손에 들었다 (두 손에 장갑이 보인다). */
    public static final ContextKey<Boolean> GLOVES = new ContextKey<>(AnimalFolklore.id("worn_gloves"));
    /** 검은 물결비단 망토 (등 장신구). */
    public static final ContextKey<Boolean> WINGS = new ContextKey<>(AnimalFolklore.id("worn_garuda_wings"));
    public static final ContextKey<Boolean> CAPE = new ContextKey<>(AnimalFolklore.id("worn_cape"));
    public static final ContextKey<Boolean> WYVERN = new ContextKey<>(AnimalFolklore.id("worn_wyvern_cape"));
    /** 가벼운 흰 범 허리띠 (허리 장신구). */
    public static final ContextKey<Boolean> BELT = new ContextKey<>(AnimalFolklore.id("worn_belt"));

    private CraftRenderData() {}
}
