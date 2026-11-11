package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.ChupacabraModel;
import com.example.animalfolklore.entity.ChupacabraEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class ChupacabraRenderer extends MobRenderer<ChupacabraEntity, ChupacabraRenderState, ChupacabraModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/chupacabra.png");

    public ChupacabraRenderer(EntityRendererProvider.Context context) {
        super(context, new ChupacabraModel(context.bakeLayer(ChupacabraModel.LAYER)), 0.4f);
    }

    @Override
    public ChupacabraRenderState createRenderState() {
        return new ChupacabraRenderState();
    }

    @Override
    public void extractRenderState(ChupacabraEntity entity, ChupacabraRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.hunting = entity.isAggressive();
        state.biteProgress = entity.getAttackAnim(partialTick);
    }

    @Override
    public Identifier getTextureLocation(ChupacabraRenderState state) {
        return TEXTURE;
    }
}
