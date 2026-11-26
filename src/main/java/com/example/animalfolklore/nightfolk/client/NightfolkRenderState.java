package com.example.animalfolklore.nightfolk.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class NightfolkRenderState extends LivingEntityRenderState {
    /** 공격 동작 진행도 0~1. */
    public float attackTime;
    /** 달걀귀신: 돌아봤나. */
    public boolean turned;
    /** 구미호: 본모습(여우)인가 (분신은 항상 여우). */
    public boolean fox;
    /** 노리는 상대가 있나. */
    public boolean hunting;
}
