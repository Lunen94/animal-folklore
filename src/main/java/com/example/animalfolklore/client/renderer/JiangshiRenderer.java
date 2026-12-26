package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.JiangshiModel;
import com.example.animalfolklore.entity.JiangshiEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class JiangshiRenderer extends MobRenderer<JiangshiEntity, JiangshiRenderState, JiangshiModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/jiangshi.png");

    public JiangshiRenderer(EntityRendererProvider.Context context) {
        super(context, new JiangshiModel(context.bakeLayer(JiangshiModel.LAYER)), 0.5f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "jiangshi"));
    }

    @Override
    protected void scale(JiangshiRenderState state, com.mojang.blaze3d.vertex.PoseStack pose) {
        pose.scale(0.97f, 0.97f, 0.97f);
    }

    @Override
    public JiangshiRenderState createRenderState() {
        return new JiangshiRenderState();
    }

    @Override
    public void extractRenderState(JiangshiEntity entity, JiangshiRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.hopping = !entity.onGround();
        state.attackProgress = entity.getAttackAnim(partialTick);
    }

    @Override
    public Identifier getTextureLocation(JiangshiRenderState state) {
        return TEXTURE;
    }
}
