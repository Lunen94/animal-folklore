package com.example.animalfolklore.folkgear.client;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.util.context.ContextKey;

/** 등 날개 장식이 플레이어 렌더 상태에 싣는 값 (렌더 상태 수정자 → 레이어·모델). */
public final class WingRenderData {
    /** 1 = 악마 날개, 2 = 드래곤 날개 (없거나 0 이면 그리지 않는다). */
    public static final ContextKey<Integer> KIND = new ContextKey<>(AnimalFolklore.id("wing_kind"));
    /** 0 = 접힘 … 1 = 펼침 (부드럽게 바뀐다). */
    public static final ContextKey<Float> OPEN = new ContextKey<>(AnimalFolklore.id("wing_open"));
    /** 가슴 갑옷 두께만큼 날개 뿌리를 뒤로 미는 거리 (모델 픽셀). */
    public static final ContextKey<Float> BACK = new ContextKey<>(AnimalFolklore.id("wing_back"));

    private WingRenderData() {}
}
