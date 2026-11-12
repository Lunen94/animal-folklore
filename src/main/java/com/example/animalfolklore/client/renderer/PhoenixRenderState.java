package com.example.animalfolklore.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PhoenixRenderState extends LivingEntityRenderState {
    /** 공중에 떠 있는가 (날개를 펼치고 퍼덕인다). */
    public boolean flying;
    /** 주인의 명령으로 앉아 있는가. */
    public boolean sitting;
    /** 진 각성했는가 (불꽃 깃·긴 꼬리, 밝은 텍스처). */
    public boolean awakened;
    /** 쪼기/할퀴기 동작 진행도 0~1. */
    public float attackProgress;
}
