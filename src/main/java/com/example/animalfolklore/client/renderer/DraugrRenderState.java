package com.example.animalfolklore.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class DraugrRenderState extends LivingEntityRenderState {
    /** 내려찍기 진행도 0~1. */
    public float attackTime;
    /** 이번 내려찍기가 왼손인가. */
    public boolean leftSwing;
    /** 체력 60% 아래 분노 상태. */
    public boolean enraged;
}
