package com.example.animalfolklore.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class RaijuRenderState extends LivingEntityRenderState {
    public int state;
    public boolean wolf;
    public float stateAge, attackTime;
    /** 예고된 기술의 준비 자세. */
    public com.example.animalfolklore.client.geo.BossPose pose = com.example.animalfolklore.client.geo.BossPose.NONE;
    /** 이번 휘두르기가 왼쪽 차례인가. */
    public boolean left;
}
