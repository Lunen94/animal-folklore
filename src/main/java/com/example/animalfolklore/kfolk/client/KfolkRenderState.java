package com.example.animalfolklore.kfolk.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class KfolkRenderState extends LivingEntityRenderState {
    public float attackTime;
    public boolean hunting;
    /** 예고된 기술의 준비 자세. */
    public com.example.animalfolklore.client.geo.BossPose pose = com.example.animalfolklore.client.geo.BossPose.NONE;
    /** 빗자루 도깨비: 낮에 쓰러져 있음. */
    public boolean lying;
    /** 암팽이: 체 구멍 세는 중. */
    public boolean counting;
    /** 별주부: 등딱지에 숨음. */
    public boolean shell;
    /** 거대 두꺼비: 혀 길이(블록). */
    public int tongue;
    /** 손각시·몽달귀신: 영혼 결혼식 중. */
    public boolean wedding;
}
