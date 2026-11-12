package com.example.animalfolklore.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class BulgasariRenderState extends LivingEntityRenderState {
    /** 먹는 동작 정도 0~1. */
    public float eating;
    /** 들이받기 동작 0~1. */
    public float attackProgress;
}
