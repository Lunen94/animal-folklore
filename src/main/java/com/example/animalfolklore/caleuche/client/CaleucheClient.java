package com.example.animalfolklore.caleuche.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.caleuche.CaleucheRegistry;
import com.example.animalfolklore.ship.client.ShipRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.AbstractSkeletonRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class CaleucheClient {
    private CaleucheClient() {}

    /** 유령 선원: 다리 없이 떠 있는 반투명 유령 (스스로 빛난다). 손의 칼과 모자·코트는 그대로 그린다. */
    static class GhostRenderer extends AbstractSkeletonRenderer<Skeleton, SkeletonRenderState> {
        private final Identifier tex;
        private final float scale;

        GhostRenderer(EntityRendererProvider.Context ctx, String texture, float scale) {
            super(ctx, ModelLayers.SKELETON_ARMOR, new GhostModel(ctx.bakeLayer(GhostModel.LAYER)));
            this.tex = AnimalFolklore.id("textures/entity/" + texture + ".png");
            this.scale = scale;
        }

        @Override
        public SkeletonRenderState createRenderState() {
            return new SkeletonRenderState();
        }

        @Override
        public Identifier getTextureLocation(SkeletonRenderState state) {
            return this.tex;
        }

        @Override
        protected RenderType getRenderType(SkeletonRenderState state, boolean bodyVisible, boolean translucent, boolean glowing) {
            if (!bodyVisible && !translucent) return super.getRenderType(state, bodyVisible, translucent, glowing);
            return RenderTypes.entityTranslucentEmissive(this.tex);
        }

        @Override
        protected void scale(SkeletonRenderState state, PoseStack pose) {
            pose.translate(0.0f, 0.1f + Mth.sin(state.ageInTicks * 0.08f) * 0.06f, 0.0f);     // 둥둥 떠 있다
            pose.scale(this.scale, this.scale, this.scale);
        }
    }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GhostModel.LAYER, GhostModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(CaleucheRegistry.CALEUCHE.get(), ShipRenderer::new);
        event.registerEntityRenderer(CaleucheRegistry.GHOST_SAILOR.get(), ctx -> new GhostRenderer(ctx, "ghost_sailor", 1.0f));
        event.registerEntityRenderer(CaleucheRegistry.DEAD_CAPTAIN.get(), ctx -> new GhostRenderer(ctx, "dead_captain", 1.2f));
    }
}
