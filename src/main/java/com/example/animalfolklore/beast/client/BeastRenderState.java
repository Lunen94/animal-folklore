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
}
