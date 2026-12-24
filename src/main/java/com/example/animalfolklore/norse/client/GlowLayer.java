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
    private final java.util.function.Function<S, String> name;
    private final java.util.Map<String, Identifier> textures = new java.util.HashMap<>();

    public GlowLayer(RenderLayerParent<S, M> parent, String name) {
        this(parent, s -> name);
    }

    /** 상태에 따라 고른다 (null = 빛나지 않음). */
    public GlowLayer(RenderLayerParent<S, M> parent, java.util.function.Function<S, String> name) {
        super(parent);
        this.name = name;
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S s, float yRot, float xRot) {
        String n = s.isInvisible ? null : this.name.apply(s);
        if (n == null) return;
        Identifier texture = this.textures.computeIfAbsent(n, x -> AnimalFolklore.id("textures/entity/" + x + "_glow.png"));
        collector.order(1).submitModel(this.getParentModel(), s, pose, RenderTypes.entityTranslucentEmissive(texture), 0xF000F0, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor, null);
    }
}
