package com.example.animalfolklore.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class ChupacabraRenderState extends LivingEntityRenderState {
    /** 사냥 중인가 (등 가시를 곤두세운다). */
    public boolean hunting;
    /** 무는 동작 진행도 0~1. */
    public float biteProgress;
}
