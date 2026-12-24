package com.example.animalfolklore.qilin.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** 기린 렌더 상태. */
public class QilinRenderState extends LivingEntityRenderState {
    public int cast;
    public float castAge;
    /** 예고된 기술의 준비 자세. */
    public com.example.animalfolklore.client.geo.BossPose pose = com.example.animalfolklore.client.geo.BossPose.NONE;
    /** 이번 휘두르기가 왼쪽 차례인가. */
    public boolean left;
    public boolean golden, frost;
}
