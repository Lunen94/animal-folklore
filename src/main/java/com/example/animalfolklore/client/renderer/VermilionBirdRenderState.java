package com.example.animalfolklore.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class VermilionBirdRenderState extends LivingEntityRenderState {
    /** 불꽃 숨결·급강하 중 (목을 뻗고 부리를 벌린다). */
    public boolean attacking;
    /** 깃털 뿌리기 중 (날개를 치켜들고 턴다). */
    public boolean scattering;
    /** 둥지에 내려앉아 날개를 접고 쉬는 중. */
    public boolean perched;
}
