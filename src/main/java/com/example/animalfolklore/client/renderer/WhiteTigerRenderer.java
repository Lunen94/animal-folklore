package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.WhiteTigerModel;
import com.example.animalfolklore.entity.WhiteTigerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

/** 백호: 모델을 6배로 키워 그린다 (몸길이 약 20블록, 어깨높이 약 7블록). */
public class WhiteTigerRenderer extends MobRenderer<WhiteTigerEntity, WhiteTigerRenderState, WhiteTigerModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/white_tiger.png");
    private static final float SCALE = 6.0f * com.example.animalfolklore.entity.BossScale.TIGER;

    public WhiteTigerRenderer(EntityRendererProvider.Context context) {
        super(context, new WhiteTigerModel(context.bakeLayer(WhiteTigerModel.LAYER)), 3.5f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "white_tiger"));
    }

    @Override
    public WhiteTigerRenderState createRenderState() {
        return new WhiteTigerRenderState();
    }

    @Override
    public void extractRenderState(WhiteTigerEntity entity, WhiteTigerRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.bossState = entity.getState();
        state.stateAge = entity.getClientStateAge() + partialTick;
    }

    @Override
    protected void scale(WhiteTigerRenderState state, PoseStack poseStack) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override
    protected AABB getBoundingBoxForCulling(WhiteTigerEntity entity) {
        return entity.getBoundingBox().inflate(16.0 * com.example.animalfolklore.entity.BossScale.TIGER, 8.0 * com.example.animalfolklore.entity.BossScale.TIGER, 16.0 * com.example.animalfolklore.entity.BossScale.TIGER);
    }

    /** 쓰러질 때 옆으로 넘어가지 않고 엎드린 채 흩어진다. */
    @Override
    protected float getFlipDegrees() {
        return 0.0f;
    }

    @Override
    public Identifier getTextureLocation(WhiteTigerRenderState state) {
        return TEXTURE;
    }
}
