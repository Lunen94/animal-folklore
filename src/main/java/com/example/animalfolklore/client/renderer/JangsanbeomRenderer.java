package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.JangsanbeomModel;
import com.example.animalfolklore.entity.JangsanbeomEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import com.example.animalfolklore.nightfolk.client.NightfolkRenderState;
import net.minecraft.resources.Identifier;

/** 장산범: 긴 흰 털이 늘어진 네발 괴물 (모델을 1.35배로 그린다). */
public class JangsanbeomRenderer extends MobRenderer<JangsanbeomEntity, NightfolkRenderState, JangsanbeomModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/jangsanbeom.png");

    public JangsanbeomRenderer(EntityRendererProvider.Context context) {
        super(context, new JangsanbeomModel(context.bakeLayer(JangsanbeomModel.LAYER)), 0.6f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "jangsanbeom"));
    }

    @Override
    public NightfolkRenderState createRenderState() {
        return new NightfolkRenderState();
    }

    @Override
    public void extractRenderState(JangsanbeomEntity e, NightfolkRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.attackTime = e.getAttackAnim(partial);
        s.hunting = e.isAggressive();
    }

    @Override
    protected void scale(NightfolkRenderState state, PoseStack poseStack) {
        poseStack.scale(1.35f, 1.35f, 1.35f);
    }

    @Override
    public Identifier getTextureLocation(NightfolkRenderState state) {
        return TEXTURE;
    }
}
