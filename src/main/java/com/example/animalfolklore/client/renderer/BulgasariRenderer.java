package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.BulgasariModel;
import com.example.animalfolklore.entity.BulgasariEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class BulgasariRenderer extends MobRenderer<BulgasariEntity, BulgasariRenderState, BulgasariModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/bulgasari.png");

    public BulgasariRenderer(EntityRendererProvider.Context context) {
        super(context, new BulgasariModel(context.bakeLayer(BulgasariModel.LAYER)), 0.8f);
    }

    @Override
    public BulgasariRenderState createRenderState() {
        return new BulgasariRenderState();
    }

    @Override
    public void extractRenderState(BulgasariEntity entity, BulgasariRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        int eat = entity.getEatingTicks();
        state.eating = eat <= 0 ? 0.0f : (float) Math.sin(Math.PI * (eat - partialTick) / 20.0);
        state.attackProgress = entity.getAttackAnim(partialTick);
    }

    @Override
    public Identifier getTextureLocation(BulgasariRenderState state) {
        return TEXTURE;
    }
}
