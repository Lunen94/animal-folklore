package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.RedcapModel;
import com.example.animalfolklore.entity.RedcapEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class RedcapRenderer extends MobRenderer<RedcapEntity, RedcapRenderState, RedcapModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/redcap.png");
    private static final Identifier DRY_TEXTURE = AnimalFolklore.id("textures/entity/redcap_dry.png");

    public RedcapRenderer(EntityRendererProvider.Context context) {
        super(context, new RedcapModel(context.bakeLayer(RedcapModel.LAYER)), 0.3f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "redcap"));
    }

    @Override
    protected void scale(RedcapRenderState state, com.mojang.blaze3d.vertex.PoseStack pose) {
        pose.scale(0.72f, 0.72f, 0.72f);
    }

    @Override
    public RedcapRenderState createRenderState() {
        return new RedcapRenderState();
    }

    @Override
    public void extractRenderState(RedcapEntity entity, RedcapRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.capDry = entity.isCapDry();
        state.attackProgress = entity.getAttackAnim(partialTick);
        state.aggressive = entity.isAggressive();
    }

    @Override
    public Identifier getTextureLocation(RedcapRenderState state) {
        return state.capDry ? DRY_TEXTURE : TEXTURE;
    }
}
