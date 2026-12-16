package com.example.animalfolklore.craft.client;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.util.context.ContextKey;

/** 몸·머리 장신구가 플레이어 렌더 상태에 싣는 값. */
public final class CraftRenderData {
    /** 몸 장신구 겉옷: 1 = 검붉은 흰 털옷, 2 = 매머드 뼈 갑옷 (없거나 0이면 그리지 않는다). */
    public static final ContextKey<Integer> TOP = new ContextKey<>(AnimalFolklore.id("worn_top"));
    /** 천상천하 유아독존 광배. */
    public static final ContextKey<Boolean> HALO = new ContextKey<>(AnimalFolklore.id("worn_halo"));

    private CraftRenderData() {}
}
