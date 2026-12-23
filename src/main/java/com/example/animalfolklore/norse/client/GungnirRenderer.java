package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.norse.GungnirProjectile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

/** 던진 궁니르: 손에 드는 입체 모델을 날아가는 쪽으로 눕혀 그린다 (모델의 창끝은 +Y). */
public class GungnirRenderer extends EntityRenderer<GungnirProjectile, GungnirRenderer.State> {
    public static class State extends EntityRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
        float yaw, pitch;
    }

    private final ItemModelResolver resolver;

    public GungnirRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.resolver = ctx.getItemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(GungnirProjectile e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        s.yaw = e.getYRot();
        s.pitch = e.getXRot();
        this.resolver.updateForNonLiving(s.item, e.getItem(), ItemDisplayContext.NONE, e);
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(s.yaw - 90.0f));
        pose.mulPose(Axis.ZP.rotationDegrees(s.pitch - 90.0f));
        pose.translate(0.0f, -0.6f, 0.0f);   // 창끝이 맞은 자리에 오게
        s.item.submit(pose, collector, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
        pose.popPose();
        super.submit(s, pose, collector, camera);
    }
}
