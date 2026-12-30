package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.AzureDragonModel;
import com.example.animalfolklore.entity.AzureDragonBody;
import com.example.animalfolklore.entity.AzureDragonEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

/** 청룡: 모델을 4.5배로 키워 그린다 (몸길이 약 37블록). 은은하게 빛난다. */
public class AzureDragonRenderer extends MobRenderer<AzureDragonEntity, AzureDragonRenderState, AzureDragonModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/azure_dragon.png");

    public AzureDragonRenderer(EntityRendererProvider.Context context) {
        super(context, new AzureDragonModel(context.bakeLayer(AzureDragonModel.LAYER)), 0.0f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, s -> s.storm ? "azure_dragon_storm" : "azure_dragon"));
    }

    @Override
    public AzureDragonRenderState createRenderState() {
        return new AzureDragonRenderState();
    }

    @Override
    public void extractRenderState(AzureDragonEntity entity, AzureDragonRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.bossState = entity.getState();
        state.stateAge = entity.getClientStateAge() + partialTick;
        state.waveTime = entity.level().getGameTime() + partialTick;
        state.waveSpeed = entity.waveSpeed();
        state.waveCoil = entity.waveCoil();
        state.storm = entity.isStorm();
    }

    @Override
    protected void scale(AzureDragonRenderState state, PoseStack poseStack) {
        poseStack.scale(AzureDragonBody.SCALE, AzureDragonBody.SCALE, AzureDragonBody.SCALE);
    }

    @Override
    protected AABB getBoundingBoxForCulling(AzureDragonEntity entity) {
        return entity.getBoundingBox().inflate(26.0 * com.example.animalfolklore.entity.BossScale.AZURE, 10.0 * com.example.animalfolklore.entity.BossScale.AZURE, 26.0 * com.example.animalfolklore.entity.BossScale.AZURE);
    }

    @Override
    protected float getFlipDegrees() {
        return 0.0f;
    }

    @Override
    protected int getBlockLightLevel(AzureDragonEntity entity, BlockPos pos) {
        return entity.isStorm() ? 15 : Math.max(10, super.getBlockLightLevel(entity, pos));
    }

    @Override
    public Identifier getTextureLocation(AzureDragonRenderState state) {
        return TEXTURE;
    }
}
