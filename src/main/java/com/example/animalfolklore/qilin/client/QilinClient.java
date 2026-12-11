package com.example.animalfolklore.qilin.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.qilin.QilinRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** 기린의 모델 레이어와 렌더러. */
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class QilinClient {
    private QilinClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(QilinModel.LAYER, QilinModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(QilinRegistry.QILIN.get(), QilinRenderer::new);
        event.registerEntityRenderer(QilinRegistry.STATUE_BLACK_TORTOISE.get(), StatueRenderers.Tortoise::new);
        event.registerEntityRenderer(QilinRegistry.STATUE_AZURE_DRAGON.get(), StatueRenderers.Dragon::new);
        event.registerEntityRenderer(QilinRegistry.STATUE_WHITE_TIGER.get(), StatueRenderers.Tiger::new);
        event.registerEntityRenderer(QilinRegistry.STATUE_VERMILION_BIRD.get(), StatueRenderers.Vermilion::new);
    }
}
