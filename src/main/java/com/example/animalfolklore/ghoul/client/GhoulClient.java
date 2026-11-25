package com.example.animalfolklore.ghoul.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.ghoul.GhoulRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class GhoulClient {
    private GhoulClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GhoulModel.LAYER, GhoulModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(GhoulRegistry.GHOUL.get(), GhoulRenderer::new);
    }
}
