package com.example.animalfolklore.aspido.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.aspido.AspidochelonEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;

/** 아스피도켈론: 머리·지느러미 모델(4배) + 등에 진 섬 블록 (몸 방향을 따라 돈다). */
public class AspidoRenderer extends MobRenderer<AspidochelonEntity, AspidoRenderState, AspidoModel> {
    private static final Identifier TEX = AnimalFolklore.id("textures/entity/aspidochelone.png");

    public AspidoRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new AspidoModel(ctx.bakeLayer(AspidoModel.LAYER)), 0.0f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "aspidochelone"));
    }

    @Override
    public AspidoRenderState createRenderState() {
        return new AspidoRenderState();
    }

    @Override
    public void extractRenderState(AspidochelonEntity e, AspidoRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.cast = e.cast();
        s.castAge = com.example.animalfolklore.client.geo.BossPose.age(e, s.cast, partial);
        s.island = e.island();
    }

    @Override
    protected void scale(AspidoRenderState s, PoseStack pose) {
        pose.scale(4.0f, 4.0f, 4.0f);
    }

    @Override
    protected float getFlipDegrees() {
        return 0.0f;
    }

    @Override
    public void submit(AspidoRenderState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(s, pose, collector, camera);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-s.bodyRot));
        for (Map.Entry<BlockPos, BlockState> e : s.island.entrySet()) {
            BlockState st = e.getValue();
            if (st.getRenderShape() != RenderShape.MODEL) continue;
            BlockPos p = e.getKey();
            pose.pushPose();
            pose.translate(p.getX() - 0.5f, p.getY() + AspidochelonEntity.SINK, p.getZ() - 0.5f);
            collector.submitBlock(pose, st, s.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
        pose.popPose();
    }

    @Override
    public Identifier getTextureLocation(AspidoRenderState s) {
        return TEX;
    }
}
