package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.HaetaeModel;
import com.example.animalfolklore.entity.HaetaeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class HaetaeRenderer extends MobRenderer<HaetaeEntity, HaetaeRenderState, HaetaeModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/haetae.png");
    private static final Identifier STONE_TEXTURE = AnimalFolklore.id("textures/entity/haetae_stone.png");

    public HaetaeRenderer(EntityRendererProvider.Context context) {
        super(context, new HaetaeModel(context.bakeLayer(HaetaeModel.LAYER)), 0.9f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, s -> s.statue ? null : "haetae"));
    }

    @Override
    public HaetaeRenderState createRenderState() {
        return new HaetaeRenderState();
    }

    @Override
    public void extractRenderState(HaetaeEntity entity, HaetaeRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.statue = entity.isStatue();
        state.biteProgress = entity.getAttackAnim(partialTick);
        state.charging = entity.isCharging();
        state.pinning = entity.isPinning();
    }

    @Override
    public Identifier getTextureLocation(HaetaeRenderState state) {
        return state.statue ? STONE_TEXTURE : TEXTURE;
    }
}
