package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.JackalopeModel;
import com.example.animalfolklore.entity.JackalopeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class JackalopeRenderer extends MobRenderer<JackalopeEntity, JackalopeRenderState, JackalopeModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/jackalope.png");

    public JackalopeRenderer(EntityRendererProvider.Context context) {
        super(context, new JackalopeModel(context.bakeLayer(JackalopeModel.LAYER)), 0.3f);
    }

    @Override
    public JackalopeRenderState createRenderState() {
        return new JackalopeRenderState();
    }

    @Override
    public void extractRenderState(JackalopeEntity entity, JackalopeRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.charging = entity.isCharging();
    }

    @Override
    public Identifier getTextureLocation(JackalopeRenderState state) {
        return TEXTURE;
    }
}
