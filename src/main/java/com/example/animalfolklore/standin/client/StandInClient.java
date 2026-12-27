package com.example.animalfolklore.standin.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kfolk.client.KfolkRenderer;
import com.example.animalfolklore.standin.StandInRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** 대타: 땋은 머리의 사람꼴 모델에 푸른 옷 텍스처. */
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class StandInClient {
    private StandInClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(StandInModel.LAYER, StandInModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(StandInRegistry.STAND_IN.get(), ctx -> new KfolkRenderer<>(ctx, new StandInModel(ctx.bakeLayer(StandInModel.LAYER), false, false), "stand_in", 0.45f));
    }
}
