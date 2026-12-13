package com.example.animalfolklore.gear.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.gear.QilinSpiritEntity;
import com.example.animalfolklore.qilin.client.QilinModel;
import com.example.animalfolklore.qilin.client.QilinRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

/** 기린의 영혼: 기린 모델을 금빛 반투명으로, 달리는 모습으로 그린다. */
public class QilinSpiritRenderer extends MobRenderer<QilinSpiritEntity, QilinRenderState, QilinModel> {
    private static final Identifier TEX = AnimalFolklore.id("textures/entity/qilin.png");

    public QilinSpiritRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new QilinModel(ctx.bakeLayer(QilinModel.LAYER)), 0.0f);
    }

    @Override
    public QilinRenderState createRenderState() {
        return new QilinRenderState();
    }

    @Override
    public void extractRenderState(QilinSpiritEntity e, QilinRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.golden = true;
        s.walkAnimationPos = (e.tickCount + partial) * 1.1f;
        s.walkAnimationSpeed = 1.2f;
    }

    @Override
    protected void scale(QilinRenderState s, PoseStack pose) {
        pose.scale(5.0f, 5.0f, 5.0f);   // 코끝~꼬리 약 15칸, 키 약 13칸
    }

    @Override
    protected RenderType getRenderType(QilinRenderState state, boolean bodyVisible, boolean translucent, boolean glowing) {
        return RenderTypes.entityTranslucentEmissive(TEX);
    }

    @Override
    protected int getModelTint(QilinRenderState state) {
        return 0xB0FFE9A0;   // 금빛, 반투명
    }

    @Override
    protected int getBlockLightLevel(QilinSpiritEntity e, BlockPos pos) {
        return 15;
    }

    @Override
    public Identifier getTextureLocation(QilinRenderState s) {
        return TEX;
    }
}
