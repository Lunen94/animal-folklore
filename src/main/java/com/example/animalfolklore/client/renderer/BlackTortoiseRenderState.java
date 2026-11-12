package com.example.animalfolklore.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class BlackTortoiseRenderState extends LivingEntityRenderState {
    /** BlackTortoiseEntity 의 상태 (EMERGING, ROAMING, SHELL, ...). */
    public int bossState;
    /** 그 상태가 된 뒤 지난 시간 (틱, 부분 틱 포함). */
    public float stateAge;
    /** 물이 찬 신전에서 헤엄치는 중. */
    public boolean swimming;
}
