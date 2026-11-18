package com.example.animalfolklore.ship.client;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;

public class ShipRenderState extends EntityRenderState {
    public Map<BlockPos, BlockState> blocks = Map.of();
    public float yaw;
    public int cannons;
    public String design = "sailboat";
}
