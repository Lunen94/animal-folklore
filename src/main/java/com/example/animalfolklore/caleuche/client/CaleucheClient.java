package com.example.animalfolklore.caleuche.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.caleuche.CaleucheRegistry;
import com.example.animalfolklore.ship.client.ShipRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class CaleucheClient {
    private CaleucheClient() {}

    /** 유령 선원: 해골 몸에 푸른 넋빛 텍스처. */
    static class GhostRenderer extends SkeletonRenderer {
        private final Identifier tex;
        private final float scale;

        GhostRenderer(EntityRendererProvider.Context ctx, String texture, float scale) {
            super(ctx);
            this.tex = AnimalFolklore.id("textures/entity/" + texture + ".png");
            this.scale = scale;
        }

        @Override
        public Identifier getTextureLocation(SkeletonRenderState state) {
            return this.tex;
        }

        @Override
        protected void scale(SkeletonRenderState state, PoseStack pose) {
            pose.scale(this.scale, this.scale, this.scale);
        }
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(CaleucheRegistry.CALEUCHE.get(), ShipRenderer::new);
        event.registerEntityRenderer(CaleucheRegistry.GHOST_SAILOR.get(), ctx -> new GhostRenderer(ctx, "ghost_sailor", 1.0f));
        event.registerEntityRenderer(CaleucheRegistry.DEAD_CAPTAIN.get(), ctx -> new GhostRenderer(ctx, "dead_captain", 1.2f));
    }
}
