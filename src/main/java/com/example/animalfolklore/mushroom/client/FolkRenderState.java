package com.example.animalfolklore.mushroom.client;

import com.example.animalfolklore.mushroom.WarFolkEntity;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class FolkRenderState extends LivingEntityRenderState {
    public float attackTime;
    public WarFolkEntity.Kind kind = WarFolkEntity.Kind.MILK_CAP;
    public boolean atWar;
}
