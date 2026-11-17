package com.example.animalfolklore.ship.client;

import com.example.animalfolklore.ship.ShipEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;

/** 배: 들고 있는 블록을 하나하나 배 방향대로 돌려 그린다 (밝기는 배 가운데 밝기 하나). */
public class ShipRenderer extends EntityRenderer<ShipEntity, ShipRenderState> {
    public ShipRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.0f;
    }

    @Override
    public ShipRenderState createRenderState() {
        return new ShipRenderState();
    }

    @Override
    public void extractRenderState(ShipEntity ship, ShipRenderState s, float partial) {
        super.extractRenderState(ship, s, partial);
        s.blocks = ship.blocks();
        s.yaw = Mth.rotLerp(partial, ship.prevYaw, ship.shipYaw());
    }

    @Override
    public void submit(ShipRenderState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-s.yaw));
        for (Map.Entry<BlockPos, BlockState> e : s.blocks.entrySet()) {
            BlockState st = e.getValue();
            if (st.getRenderShape() != RenderShape.MODEL) continue;
            BlockPos p = e.getKey();
            pose.pushPose();
            pose.translate(p.getX() - 0.5f, p.getY(), p.getZ() - 0.5f);
            collector.submitBlock(pose, st, s.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
        pose.popPose();
        super.submit(s, pose, collector, camera);
    }
}
