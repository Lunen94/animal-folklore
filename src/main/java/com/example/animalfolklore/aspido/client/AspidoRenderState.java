package com.example.animalfolklore.aspido.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;

public class AspidoRenderState extends LivingEntityRenderState {
    public int cast;
    public float castAge;
    public Map<BlockPos, BlockState> island = Map.of();
}
