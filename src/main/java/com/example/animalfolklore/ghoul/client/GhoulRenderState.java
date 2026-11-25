package com.example.animalfolklore.ghoul.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class GhoulRenderState extends LivingEntityRenderState {
    /** 정체를 드러냈나 (false = 하이에나 모습). */
    public boolean revealed;
    /** 엎어져 있나 (처음 쓰러진 뒤 3초). */
    public boolean down;
    /** 고기를 먹는 중. */
    public boolean eating;
    /** 할퀴기 진행도 0~1. */
    public float attackTime;
}
