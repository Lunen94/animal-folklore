package com.example.animalfolklore.palace.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** 용왕·메기 신하 렌더 상태. */
public class PalaceRenderState extends LivingEntityRenderState {
    public float attackTime;
    public int cast;          // 용왕 기술 (DragonKingEntity.CAST_*)
    public boolean angry;
}
