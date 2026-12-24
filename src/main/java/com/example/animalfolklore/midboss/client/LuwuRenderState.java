package com.example.animalfolklore.midboss.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class LuwuRenderState extends LivingEntityRenderState {
    public int state;
    public float stateAge;
    public float attackTime;
    /** 예고된 기술의 준비 자세. */
    public com.example.animalfolklore.client.geo.BossPose pose = com.example.animalfolklore.client.geo.BossPose.NONE;
    /** 이번 휘두르기가 왼쪽 차례인가. */
    public boolean left;
}
