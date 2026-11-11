package com.example.animalfolklore.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class HaetaeRenderState extends LivingEntityRenderState {
    /** 석상 상태인가 (돌 텍스처 + 앉은 자세). */
    public boolean statue;
    /** 무는 동작 진행도 0~1. */
    public float biteProgress;
    /** 돌진 중 (고개를 숙이고 질주). */
    public boolean charging;
    /** 뿔에 꿴 상대를 붙잡고 할퀴는 중 (뒷발로 서서 앞발 연타). */
    public boolean pinning;
}
