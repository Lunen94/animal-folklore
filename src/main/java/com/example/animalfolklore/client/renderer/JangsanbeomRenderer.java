package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.JangsanbeomModel;
import com.example.animalfolklore.entity.JangsanbeomEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

/** 장산범: 긴 흰 털이 늘어진 네발 괴물 (모델을 1.6배로 그린다). */
public class JangsanbeomRenderer extends MobRenderer<JangsanbeomEntity, LivingEntityRenderState, JangsanbeomModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/jangsanbeom.png");

    public JangsanbeomRenderer(EntityRendererProvider.Context context) {
        super(context, new JangsanbeomModel(context.bakeLayer(JangsanbeomModel.LAYER)), 0.6f);
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    protected void scale(LivingEntityRenderState state, PoseStack poseStack) {
        poseStack.scale(1.6f, 1.6f, 1.6f);
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return TEXTURE;
    }
}
