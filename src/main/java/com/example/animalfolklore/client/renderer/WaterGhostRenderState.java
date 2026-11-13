package com.example.animalfolklore.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class WaterGhostRenderState extends LivingEntityRenderState {
    /** 상대의 등에 매달려 있는가. */
    public boolean clinging;
    /** 노리는 상대가 있는가 (팔을 앞으로 뻗는다). */
    public boolean chasing;
}
