package com.example.animalfolklore.imugi.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.imugi.ImugiBody;
import com.example.animalfolklore.imugi.ImugiEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

public class ImugiRenderer extends MobRenderer<ImugiEntity, ImugiRenderState, ImugiModel> {
    private static final Identifier TEX = AnimalFolklore.id("textures/entity/imugi.png");

    public ImugiRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ImugiModel(ctx.bakeLayer(ImugiModel.LAYER)), 0.0f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "imugi"));
    }

    @Override
    public ImugiRenderState createRenderState() {
        return new ImugiRenderState();
    }

    @Override
    public void extractRenderState(ImugiEntity e, ImugiRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.bossState = e.getState();
        s.stateAge = e.stateAge() + partial;
        s.waveTime = e.level().getGameTime() + partial;
        s.drop = e.tailDrop();
        s.friendly = e.isFriendly();
    }

    @Override
    protected void scale(ImugiRenderState s, PoseStack pose) {
        pose.scale(ImugiBody.SCALE, ImugiBody.SCALE, ImugiBody.SCALE);
    }

    @Override
    protected AABB getBoundingBoxForCulling(ImugiEntity e) {
        return e.getBoundingBox().inflate(26, 16, 26);
    }

    @Override
    protected float getFlipDegrees() {
        return 0.0f;
    }

    @Override
    protected int getBlockLightLevel(ImugiEntity e, BlockPos pos) {
        return e.isAscending() ? 15 : super.getBlockLightLevel(e, pos);
    }

    @Override
    public Identifier getTextureLocation(ImugiRenderState s) {
        return TEX;
    }
}
