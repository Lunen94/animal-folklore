package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.BlackTortoiseModel;
import com.example.animalfolklore.entity.BlackTortoiseEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

/** 현무: 모델을 10배로 키워 그린다 (몸길이 약 20블록, 뱀까지 높이 약 13블록). 등딱지 실금이 은은하게 빛난다. */
public class BlackTortoiseRenderer extends MobRenderer<BlackTortoiseEntity, BlackTortoiseRenderState, BlackTortoiseModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/black_tortoise.png");
    private static final float SCALE = 10.0f * com.example.animalfolklore.entity.BossScale.TORTOISE;

    public BlackTortoiseRenderer(EntityRendererProvider.Context context) {
        super(context, new BlackTortoiseModel(context.bakeLayer(BlackTortoiseModel.LAYER)), 4.5f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "black_tortoise"));
    }

    @Override
    public BlackTortoiseRenderState createRenderState() {
        return new BlackTortoiseRenderState();
    }

    @Override
    public void extractRenderState(BlackTortoiseEntity entity, BlackTortoiseRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.bossState = entity.getState();
        state.stateAge = entity.getClientStateAge() + partialTick;
        state.swimming = entity.isSwimmingBoss();
    }

    @Override
    protected void scale(BlackTortoiseRenderState state, PoseStack poseStack) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override
    protected AABB getBoundingBoxForCulling(BlackTortoiseEntity entity) {
        return entity.getBoundingBox().inflate(16.0 * com.example.animalfolklore.entity.BossScale.TORTOISE, 11.0 * com.example.animalfolklore.entity.BossScale.TORTOISE, 16.0 * com.example.animalfolklore.entity.BossScale.TORTOISE);
    }

    @Override
    protected int getBlockLightLevel(BlackTortoiseEntity entity, BlockPos pos) {
        return Math.max(9, super.getBlockLightLevel(entity, pos));
    }

    @Override
    public Identifier getTextureLocation(BlackTortoiseRenderState state) {
        return TEXTURE;
    }
}
