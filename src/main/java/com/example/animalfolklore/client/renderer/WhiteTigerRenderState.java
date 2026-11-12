package com.example.animalfolklore.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class WhiteTigerRenderState extends LivingEntityRenderState {
    /** WhiteTigerEntity 의 상태 (EMERGING, PROWL, POUNCE, ...). */
    public int bossState;
    /** 그 상태가 된 뒤 지난 시간 (틱, 부분 틱 포함). */
    public float stateAge;
}
