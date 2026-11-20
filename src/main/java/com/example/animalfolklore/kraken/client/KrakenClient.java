package com.example.animalfolklore.kraken.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kraken.KrakenRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class KrakenClient {
    private KrakenClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(KrakenModel.LAYER, KrakenModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(KrakenRegistry.KRAKEN.get(), KrakenRenderer::new);
    }
}
