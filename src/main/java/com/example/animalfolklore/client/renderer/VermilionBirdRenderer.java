package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.PhoenixModel;
import com.example.animalfolklore.entity.VermilionBirdEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

/**
 * 주작: 각성한 불사조와 같은 뼈대(날개 두 마디 + 불꽃 깃, 긴 꼬리깃과 불꽃 꼬리 부채)를 주홍·금빛으로 칠해 8배로 그린다.
 * 날개 폭 약 26블록 (엔더 드래곤보다 크다). 늘 날개를 펴고 날갯짓한다.
 */
public class VermilionBirdRenderer extends MobRenderer<VermilionBirdEntity, PhoenixRenderState, PhoenixModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/vermilion_bird.png");
    private static final float SCALE = 8.0f;

    public VermilionBirdRenderer(EntityRendererProvider.Context context) {
        super(context, new PhoenixModel(context.bakeLayer(PhoenixModel.LAYER)), 3.0f);
    }

    @Override
    public PhoenixRenderState createRenderState() {
        return new PhoenixRenderState();
    }

    @Override
    public void extractRenderState(VermilionBirdEntity entity, PhoenixRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.flying = true;
        state.sitting = false;
        state.awakened = true;
        int s = entity.getState();
        state.attackProgress = (s == VermilionBirdEntity.BREATH || s == VermilionBirdEntity.DIVE || s == VermilionBirdEntity.FEATHERS) ? 0.5f : 0.0f;
    }

    /** 8배로 키우고, 몸통이 히트박스(높이 3) 안에 오도록 조금 내린다. */
    @Override
    protected void scale(PhoenixRenderState state, PoseStack poseStack) {
        poseStack.scale(SCALE, SCALE, SCALE);
        poseStack.translate(0.0f, 0.3f, 0.0f);
    }

    /** 몸(히트박스)보다 훨씬 큰 날개가 화면 가장자리에서 잘리지 않도록 넓게 잡는다. */
    @Override
    protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(VermilionBirdEntity entity) {
        return entity.getBoundingBox().inflate(16.0, 8.0, 16.0);
    }

    @Override
    protected int getBlockLightLevel(VermilionBirdEntity entity, BlockPos pos) {
        return 15; // 스스로 타오른다
    }

    @Override
    public Identifier getTextureLocation(PhoenixRenderState state) {
        return TEXTURE;
    }
}
