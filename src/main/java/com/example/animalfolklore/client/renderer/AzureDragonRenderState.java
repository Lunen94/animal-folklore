package com.example.animalfolklore.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class AzureDragonRenderState extends LivingEntityRenderState {
    public int bossState;
    public float stateAge;
    /** 몸 물결 시간 (월드 시간 + 부분 틱: 서버 히트박스와 같은 시간). */
    public float waveTime;
    public float waveSpeed = 1.0f;
    public float waveCoil = 1.0f;
    public boolean storm;
}
