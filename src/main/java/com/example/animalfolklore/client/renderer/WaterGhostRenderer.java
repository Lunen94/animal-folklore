package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.WaterGhostModel;
import com.example.animalfolklore.entity.WaterGhostEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class WaterGhostRenderer extends MobRenderer<WaterGhostEntity, WaterGhostRenderState, WaterGhostModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/water_ghost.png");

    public WaterGhostRenderer(EntityRendererProvider.Context context) {
        super(context, new WaterGhostModel(context.bakeLayer(WaterGhostModel.LAYER)), 0.4f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "water_ghost"));
    }

    @Override
    public WaterGhostRenderState createRenderState() {
        return new WaterGhostRenderState();
    }

    @Override
    public void extractRenderState(WaterGhostEntity entity, WaterGhostRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.clinging = entity.isClinging();
        state.chasing = entity.isAggressive();
    }

    @Override
    public Identifier getTextureLocation(WaterGhostRenderState state) {
        return TEXTURE;
    }
}
