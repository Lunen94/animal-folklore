package com.example.animalfolklore.wfolk.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class WfolkRenderState extends LivingEntityRenderState {
    public float attackTime;
    public boolean hunting;
    public boolean airborne;
    /** 카마이타치 역할 (0 넘어뜨림, 1 벰, 2 약). */
    public int role;
    /** 코로폭쿠루: 잎 아래 숨음. */
    public boolean hiding;
    /** 브라우니: 앉아 있음. */
    public boolean sitting;
    /** 탈것에 타 있음 (다리를 벌려 앞으로 뻗고 앉는다). */
    public boolean riding;
}
