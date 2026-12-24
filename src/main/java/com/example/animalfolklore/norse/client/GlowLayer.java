package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.AnimalFolklore;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/** 어두운 곳에서도 스스로 빛나는 부분(용암 틈·눈·옆줄·넋불)을 덧그린다. 그림은 textures/entity/<이름>_glow.png. */
public class GlowLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    private final Identifier texture;

    public GlowLayer(RenderLayerParent<S, M> parent, String name) {
        super(parent);
        this.texture = AnimalFolklore.id("textures/entity/" + name + "_glow.png");
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S s, float yRot, float xRot) {
        if (s.isInvisible) return;
        collector.order(1).submitModel(this.getParentModel(), s, pose, RenderTypes.entityTranslucentEmissive(this.texture), 0xF000F0, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor, null);
    }
}
