package com.example.animalfolklore.legend.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class LegendRenderState extends LivingEntityRenderState {
    public float attackTime;
    public boolean hunting;
    /** 누에: 구름에서 떨어져 땅에 있다. */
    public boolean grounded;
    /** 아난시: 벽을 타는 중. */
    public boolean climbing;
    /** 켈피: 길들였다 (굴레). / 들러붙음. */
    public boolean tamed, sticky, ridden;
    /** 트롤: 굳은 정도 0~1. */
    public float stone;
    /** 닌겐: 눈을 떴다. */
    public boolean awake;
}
