package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.PoludnitsaModel;
import com.example.animalfolklore.entity.PoludnitsaEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class PoludnitsaRenderer extends MobRenderer<PoludnitsaEntity, PoludnitsaRenderState, PoludnitsaModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/poludnitsa.png");

    public PoludnitsaRenderer(EntityRendererProvider.Context context) {
        super(context, new PoludnitsaModel(context.bakeLayer(PoludnitsaModel.LAYER)), 0.45f);
    }

    @Override
    public PoludnitsaRenderState createRenderState() {
        return new PoludnitsaRenderState();
    }

    @Override
    public void extractRenderState(PoludnitsaEntity entity, PoludnitsaRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.attackTime = entity.getAttackAnim(partialTick);
    }

    @Override
    public Identifier getTextureLocation(PoludnitsaRenderState state) {
        return TEXTURE;
    }
}
