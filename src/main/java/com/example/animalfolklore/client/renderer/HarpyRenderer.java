package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.HarpyModel;
import com.example.animalfolklore.entity.HarpyEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class HarpyRenderer extends MobRenderer<HarpyEntity, HarpyRenderState, HarpyModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/harpy.png");
    private static final float SCALE = 1.05f;

    public HarpyRenderer(EntityRendererProvider.Context context) {
        super(context, new HarpyModel(context.bakeLayer(HarpyModel.LAYER)), 0.5f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "harpy"));
    }

    @Override
    public HarpyRenderState createRenderState() {
        return new HarpyRenderState();
    }

    @Override
    public void extractRenderState(HarpyEntity entity, HarpyRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.state = entity.getState();
    }

    @Override
    protected void scale(HarpyRenderState state, PoseStack poseStack) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override
    public Identifier getTextureLocation(HarpyRenderState state) {
        return TEXTURE;
    }
}
