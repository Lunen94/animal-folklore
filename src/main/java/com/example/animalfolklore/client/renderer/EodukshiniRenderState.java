package com.example.animalfolklore.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class EodukshiniRenderState extends LivingEntityRenderState {
    /** 덮치기 동작 0~1. */
    public float attackProgress;
    /** 쫓는 중 (두 팔을 뻗는다). */
    public boolean aggressive;
}
