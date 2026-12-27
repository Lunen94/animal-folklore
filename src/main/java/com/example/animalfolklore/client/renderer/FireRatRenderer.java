package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.FireRatModel;
import com.example.animalfolklore.entity.FireRatEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

/** 화서: 불타는 털이 스스로 빛난다. */
public class FireRatRenderer extends MobRenderer<FireRatEntity, FireRatRenderState, FireRatModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/fire_rat.png");

    public FireRatRenderer(EntityRendererProvider.Context context) {
        super(context, new FireRatModel(context.bakeLayer(FireRatModel.LAYER)), 0.25f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "fire_rat"));
    }

    @Override
    protected void scale(FireRatRenderState state, com.mojang.blaze3d.vertex.PoseStack pose) {
        pose.scale(0.4f, 0.4f, 0.4f);
    }

    @Override
    public FireRatRenderState createRenderState() {
        return new FireRatRenderState();
    }

    @Override
    public void extractRenderState(FireRatEntity entity, FireRatRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.fleeing = entity.isFleeing();
    }

    @Override
    protected int getBlockLightLevel(FireRatEntity entity, BlockPos pos) {
        return 13;
    }

    @Override
    public Identifier getTextureLocation(FireRatRenderState state) {
        return TEXTURE;
    }
}
