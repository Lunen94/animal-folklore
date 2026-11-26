package com.example.animalfolklore.beast.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class BeastRenderState extends LivingEntityRenderState {
    public float attackTime;
    public boolean hunting;
    /** 로크: 움켜쥔 채 날아오르는 중. */
    public boolean carrying;
    /** 코카트리스: 닭 때문에 겁먹음. */
    public boolean afraid;
    public boolean inWater;
    /** 와이번: 0 앉음 · 1 비행 · 2 내려앉음. */
    public int wyvernState;
    /** 와이번: 꼬리 독침을 모으는 중. */
    public boolean tailRaised;
}
