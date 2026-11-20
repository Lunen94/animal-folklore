package com.example.animalfolklore.aspido.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.aspido.AspidoRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class AspidoClient {
    private AspidoClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(AspidoModel.LAYER, AspidoModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(AspidoRegistry.ASPIDOCHELONE.get(), AspidoRenderer::new);
    }
}
