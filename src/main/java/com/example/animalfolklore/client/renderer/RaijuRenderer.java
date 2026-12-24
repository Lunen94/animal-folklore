package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.RaijuModel;
import com.example.animalfolklore.entity.RaijuEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class RaijuRenderer extends MobRenderer<RaijuEntity, RaijuRenderState, RaijuModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/raiju.png");

    public RaijuRenderer(EntityRendererProvider.Context context) {
        super(context, new RaijuModel(context.bakeLayer(RaijuModel.LAYER)), 0.4f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "raiju"));
    }

    @Override
    public RaijuRenderState createRenderState() {
        return new RaijuRenderState();
    }

    @Override
    public void extractRenderState(RaijuEntity entity, RaijuRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.state = entity.getState();
        state.wolf = entity.isWolf();
        state.stateAge = com.example.animalfolklore.client.geo.BossPose.age(entity, state.state, partialTick);
        state.attackTime = entity.getAttackAnim(partialTick);
        state.pose = com.example.animalfolklore.client.geo.BossPose.of(entity, partialTick);
    }

    @Override
    public Identifier getTextureLocation(RaijuRenderState state) {
        return TEXTURE;
    }
}
