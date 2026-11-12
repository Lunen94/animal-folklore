package com.example.animalfolklore.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class KappaRenderState extends LivingEntityRenderState {
    /** 접시의 물을 쏟았는가. */
    public boolean dishEmpty;
    /** 절하는 정도 0~1. */
    public float bow;
    /** 붙잡기 동작 0~1. */
    public float attackProgress;
}
