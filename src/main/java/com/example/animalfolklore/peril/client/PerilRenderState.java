package com.example.animalfolklore.peril.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PerilRenderState extends LivingEntityRenderState {
    public float attackTime;
    public boolean hunting;
    /** 궁기: 날고 있다. */
    public boolean flying;
    /** 도올: 0 평소 · 1 들이받기 · 2 멍함 / 도철: 0 평소 · 1 삼키기 · 2 배부름. */
    public int mode;
    /** 혼돈: 뚫린 구멍 수 · 훔바바: 남은 광휘 수. */
    public int count;
}
