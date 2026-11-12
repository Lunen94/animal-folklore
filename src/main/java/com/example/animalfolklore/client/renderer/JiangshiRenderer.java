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
    }

    @Override
    public JiangshiRenderState createRenderState() {
        return new JiangshiRenderState();
    }

    @Override
    public void extractRenderState(JiangshiEntity entity, JiangshiRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.hopping = !entity.onGround();
        state.sealed = entity.isSealed();
        state.attackProgress = entity.getAttackAnim(partialTick);
    }

    @Override
    public Identifier getTextureLocation(JiangshiRenderState state) {
        return TEXTURE;
    }
}
