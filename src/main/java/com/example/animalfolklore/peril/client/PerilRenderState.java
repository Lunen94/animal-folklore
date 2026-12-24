package com.example.animalfolklore.peril.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PerilRenderState extends LivingEntityRenderState {
    public float attackTime;
    /** mode 가 바뀐 뒤 지난 시간. */
    public float modeAge;
    /** 예고된 기술의 준비 자세. */
    public com.example.animalfolklore.client.geo.BossPose pose = com.example.animalfolklore.client.geo.BossPose.NONE;
    /** 이번 휘두르기가 왼쪽 차례인가. */
    public boolean left;
    public boolean hunting;
    /** 궁기: 날고 있다. */
    public boolean flying;
    /** 도올: 0 평소 · 1 들이받기 · 2 멍함 / 도철: 0 평소 · 1 삼키기 · 2 배부름. */
    public int mode;
    /** 혼돈: 뚫린 구멍 수 · 훔바바: 남은 광휘 수. */
    public int count;
}
