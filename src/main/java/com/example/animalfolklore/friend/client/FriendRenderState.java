package com.example.animalfolklore.friend.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class FriendRenderState extends LivingEntityRenderState {
    public float attackTime;
    /** 시무르그: 땅에서 떠 있다. */
    public boolean flying;
    /** 아세나: 싸우는 중. */
    public boolean hunting;
    /** 토템: 남은 시간 (틱). */
    public int life;
}
