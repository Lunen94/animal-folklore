package com.example.animalfolklore.imugi.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.imugi.ImugiRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class ImugiClient {
    private ImugiClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ImugiModel.LAYER, ImugiModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ImugiRegistry.IMUGI.get(), ImugiRenderer::new);
        event.registerEntityRenderer(ImugiRegistry.DIVINE_DRAGON.get(), DivineDragonRenderer::new);
    }
}
