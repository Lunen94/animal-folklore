package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.EodukshiniModel;
import com.example.animalfolklore.entity.EodukshiniEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class EodukshiniRenderer extends MobRenderer<EodukshiniEntity, EodukshiniRenderState, EodukshiniModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/eodukshini.png");

    public EodukshiniRenderer(EntityRendererProvider.Context context) {
        super(context, new EodukshiniModel(context.bakeLayer(EodukshiniModel.LAYER)), 0.5f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "eodukshini"));
    }

    @Override
    public EodukshiniRenderState createRenderState() {
        return new EodukshiniRenderState();
    }

    @Override
    public void extractRenderState(EodukshiniEntity entity, EodukshiniRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.attackProgress = entity.getAttackAnim(partialTick);
        state.aggressive = entity.isAggressive();
    }

    @Override
    public Identifier getTextureLocation(EodukshiniRenderState state) {
        return TEXTURE;
    }
}
