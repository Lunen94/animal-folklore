package com.example.animalfolklore.midboss.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class BifangRenderState extends LivingEntityRenderState {
    public int state;
    public boolean flying;
    /** 지금 상태가 된 뒤 지난 틱 (깨어나는 날개 펼치기용). */
    public float stateAge;
}
