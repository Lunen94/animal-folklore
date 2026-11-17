package com.example.animalfolklore.sea.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.sea.SeaRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** 바다 먹거리 몹의 모델 레이어와 렌더러. */
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class SeaClient {
    private SeaClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (FishModel.Spec s : new FishModel.Spec[]{FishModel.MACKEREL, FishModel.SPANISH_MACKEREL, FishModel.TUNA}) {
            event.registerLayerDefinition(s.layer(), () -> FishModel.create(s));
        }
        event.registerLayerDefinition(PrawnModel.LAYER, PrawnModel::createBodyLayer);
        event.registerLayerDefinition(ScallopModel.LAYER, ScallopModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(SeaRegistry.MACKEREL.get(),
                ctx -> new SeaFishRenderer<>(ctx, new FishModel(ctx.bakeLayer(FishModel.MACKEREL.layer()), 1.0f), "mackerel", 0.25f, 4.3f, 1.0f));
        event.registerEntityRenderer(SeaRegistry.SPANISH_MACKEREL.get(),
                ctx -> new SeaFishRenderer<>(ctx, new FishModel(ctx.bakeLayer(FishModel.SPANISH_MACKEREL.layer()), 0.9f), "spanish_mackerel", 0.3f, 3.5f, 1.0f));
        event.registerEntityRenderer(SeaRegistry.TUNA.get(),
                ctx -> new SeaFishRenderer<>(ctx, new FishModel(ctx.bakeLayer(FishModel.TUNA.layer()), 0.6f), "tuna", 0.6f, 2.5f, 1.0f));
        event.registerEntityRenderer(SeaRegistry.PRAWN.get(),
                ctx -> new SeaFishRenderer<>(ctx, new PrawnModel(ctx.bakeLayer(PrawnModel.LAYER)), "prawn", 0.2f, 1.5f, 1.0f));
        event.registerEntityRenderer(SeaRegistry.SCALLOP.get(),
                ctx -> new SeaFishRenderer<>(ctx, new ScallopModel(ctx.bakeLayer(ScallopModel.LAYER)), "scallop", 0.25f, 0.0f, 1.0f));
    }
}
