package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.VermilionBirdModel;
import com.example.animalfolklore.entity.VermilionBirdEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

/** 주작: 주작 모델을 6배로 키워 그린다 (날개 폭 약 26블록, 몸길이 약 26블록). 스스로 빛난다. */
public class VermilionBirdRenderer extends MobRenderer<VermilionBirdEntity, VermilionBirdRenderState, VermilionBirdModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/vermilion_bird.png");
    private static final float SCALE = 6.0f * com.example.animalfolklore.entity.BossScale.VERMILION;

    public VermilionBirdRenderer(EntityRendererProvider.Context context) {
        super(context, new VermilionBirdModel(context.bakeLayer(VermilionBirdModel.LAYER)), 3.0f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "vermilion_bird"));
    }

    @Override
    public VermilionBirdRenderState createRenderState() {
        return new VermilionBirdRenderState();
    }

    @Override
    public void extractRenderState(VermilionBirdEntity entity, VermilionBirdRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        int s = entity.getState();
        state.attacking = s == VermilionBirdEntity.BREATH || s == VermilionBirdEntity.DIVE;
        state.scattering = s == VermilionBirdEntity.FEATHERS;
        state.perched = entity.isPerched();
        state.bossState = s;
        state.stateAge = com.example.animalfolklore.client.geo.BossPose.age(entity, s, partialTick);
    }

    /** 6배로 키우고, 몸통이 히트박스(높이 3) 안에 오도록 조금 내린다. */
    @Override
    protected void scale(VermilionBirdRenderState state, PoseStack poseStack) {
        poseStack.scale(SCALE, SCALE, SCALE);
        poseStack.translate(0.0f, state.perched ? -0.06f : 0.25f, 0.0f); // 앉으면 발이 땅에 닿게
    }

    /** 몸(히트박스)보다 훨씬 큰 날개와 꼬리가 화면 가장자리에서 잘리지 않도록 넓게 잡는다. */
    @Override
    protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(VermilionBirdEntity entity) {
        return entity.getBoundingBox().inflate(17.0 * com.example.animalfolklore.entity.BossScale.VERMILION, 9.0 * com.example.animalfolklore.entity.BossScale.VERMILION, 17.0 * com.example.animalfolklore.entity.BossScale.VERMILION);
    }

    @Override
    protected int getBlockLightLevel(VermilionBirdEntity entity, BlockPos pos) {
        return 15;
    }

    @Override
    public Identifier getTextureLocation(VermilionBirdRenderState state) {
        return TEXTURE;
    }
}
