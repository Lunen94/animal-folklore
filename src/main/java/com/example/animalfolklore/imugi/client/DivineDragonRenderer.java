package com.example.animalfolklore.imugi.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.AzureDragonModel;
import com.example.animalfolklore.client.renderer.AzureDragonRenderState;
import com.example.animalfolklore.entity.AzureDragonBody;
import com.example.animalfolklore.imugi.DivineDragonEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

/** 신룡: 청룡과 같은 몸에 금빛 비늘. 늘 밝게 빛난다. */
public class DivineDragonRenderer extends MobRenderer<DivineDragonEntity, AzureDragonRenderState, AzureDragonModel> {
    private static final Identifier TEX = AnimalFolklore.id("textures/entity/divine_dragon.png");

    public DivineDragonRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new AzureDragonModel(ctx.bakeLayer(AzureDragonModel.LAYER)), 0.0f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "divine_dragon"));
    }

    @Override
    public AzureDragonRenderState createRenderState() {
        return new AzureDragonRenderState();
    }

    @Override
    public void extractRenderState(DivineDragonEntity e, AzureDragonRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.waveTime = e.level().getGameTime() + partial;
        s.waveSpeed = 0.8f;
        s.waveCoil = 1.0f;
    }

    @Override
    protected void scale(AzureDragonRenderState s, PoseStack pose) {
        float k = AzureDragonBody.SCALE * 0.8f;
        pose.scale(k, k, k);
    }

    @Override
    protected AABB getBoundingBoxForCulling(DivineDragonEntity e) {
        return e.getBoundingBox().inflate(32, 14, 32);
    }

    @Override
    protected float getFlipDegrees() {
        return 0.0f;
    }

    @Override
    protected int getBlockLightLevel(DivineDragonEntity e, BlockPos pos) {
        return 15;
    }

    @Override
    public Identifier getTextureLocation(AzureDragonRenderState s) {
        return TEX;
    }
}
