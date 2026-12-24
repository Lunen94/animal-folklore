package com.example.animalfolklore.kraken.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kraken.KrakenEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class KrakenRenderer extends MobRenderer<KrakenEntity, KrakenRenderState, KrakenModel> {
    private static final Identifier TEX = AnimalFolklore.id("textures/entity/kraken.png");

    public KrakenRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new KrakenModel(ctx.bakeLayer(KrakenModel.LAYER)), 0.0f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "kraken"));
    }

    @Override
    public KrakenRenderState createRenderState() {
        return new KrakenRenderState();
    }

    @Override
    public void extractRenderState(KrakenEntity e, KrakenRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.cast = e.cast();
        s.castAge = com.example.animalfolklore.client.geo.BossPose.age(e, s.cast, partial);
        s.holding = e.isHolding();
    }

    @Override
    protected void scale(KrakenRenderState s, PoseStack pose) {
        pose.scale(6.0f, 6.0f, 6.0f);   // 배를 감쌀 만큼 큰 몸
    }

    @Override
    protected float getFlipDegrees() {
        return 0.0f;
    }

    @Override
    public Identifier getTextureLocation(KrakenRenderState s) {
        return TEX;
    }
}
