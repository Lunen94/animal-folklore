package com.example.animalfolklore.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class JiangshiRenderState extends LivingEntityRenderState {
    /** 뛰어오른 중인가 (관복 자락이 펄럭인다). */
    public boolean hopping;
    /** 이마에 부적이 붙어 굳었는가. */
    public boolean sealed;
    /** 할퀴기 동작 진행도 0~1. */
    public float attackProgress;
}
