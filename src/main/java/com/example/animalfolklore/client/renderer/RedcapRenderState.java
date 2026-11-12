package com.example.animalfolklore.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class RedcapRenderState extends LivingEntityRenderState {
    /** 모자가 말라 갈색으로 바랬는가. */
    public boolean capDry;
    /** 창 찌르기 진행도 0~1. */
    public float attackProgress;
    /** 추격 중인가 (창을 앞으로 겨눈다). */
    public boolean aggressive;
}
