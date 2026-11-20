package com.example.animalfolklore.midboss.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.midboss.MidbossRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class BifangClient {
    private BifangClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BifangModel.LAYER, BifangModel::createBodyLayer);
        event.registerLayerDefinition(LuwuModel.LAYER, LuwuModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MidbossRegistry.BIFANG.get(), BifangRenderer::new);
        event.registerEntityRenderer(MidbossRegistry.LUWU.get(), LuwuRenderer::new);
    }
}
