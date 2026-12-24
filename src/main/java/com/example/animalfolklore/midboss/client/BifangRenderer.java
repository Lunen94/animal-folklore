package com.example.animalfolklore.midboss.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.midboss.BifangEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class BifangRenderer extends MobRenderer<BifangEntity, BifangRenderState, BifangModel> {
    private static final Identifier TEX = AnimalFolklore.id("textures/entity/bifang.png");
    /** 키 약 7블록. */
    public static final float SCALE = 3.0f;

    public BifangRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new BifangModel(ctx.bakeLayer(BifangModel.LAYER)), 1.6f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "bifang"));
    }

    @Override
    public BifangRenderState createRenderState() {
        return new BifangRenderState();
    }

    @Override
    public void extractRenderState(BifangEntity e, BifangRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.state = e.getState();
        s.flying = !e.onGround();
        s.stateAge = e.getStateAge() + partial;
    }

    @Override
    protected void scale(BifangRenderState s, PoseStack pose) {
        pose.scale(SCALE, SCALE, SCALE);
    }

    /** 불의 새: 어두운 곳에서도 밝게. */
    @Override
    protected int getBlockLightLevel(BifangEntity entity, BlockPos pos) {
        return 13;
    }

    @Override
    public Identifier getTextureLocation(BifangRenderState s) {
        return TEX;
    }
}
