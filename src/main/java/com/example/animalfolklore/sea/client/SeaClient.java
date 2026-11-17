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
        event.registerLayerDefinition(MerfolkModel.LAYER, MerfolkModel::createBodyLayer);
        event.registerLayerDefinition(BuDaryaModel.LAYER, BuDaryaModel::createBodyLayer);
        event.registerLayerDefinition(PincoyaModel.LAYER, PincoyaModel::createBodyLayer);
        event.registerLayerDefinition(UmibozuModel.LAYER, UmibozuModel::createBodyLayer);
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
        event.registerEntityRenderer(com.example.animalfolklore.sea.SeaMobs.SIREN.get(),
                ctx -> new SeaMobRenderer<>(ctx, new MerfolkModel(ctx.bakeLayer(MerfolkModel.LAYER)), "siren", 0.4f, 0.85f));
        event.registerEntityRenderer(com.example.animalfolklore.sea.SeaMobs.MERMAID.get(),
                ctx -> new SeaMobRenderer<>(ctx, new MerfolkModel(ctx.bakeLayer(MerfolkModel.LAYER)), "mermaid", 0.4f, 0.85f));
        event.registerEntityRenderer(com.example.animalfolklore.sea.SeaMobs.BU_DARYA.get(),
                ctx -> new SeaMobRenderer<>(ctx, new BuDaryaModel(ctx.bakeLayer(BuDaryaModel.LAYER)), "bu_darya", 0.45f, 1.0f));
        event.registerEntityRenderer(com.example.animalfolklore.sea.SeaMobs.PINCOYA.get(),
                ctx -> new SeaMobRenderer<>(ctx, new PincoyaModel(ctx.bakeLayer(PincoyaModel.LAYER)), "pincoya", 0.45f, 0.95f));
        event.registerEntityRenderer(com.example.animalfolklore.sea.SeaMobs.UMIBOZU.get(),
                ctx -> new SeaMobRenderer<>(ctx, new UmibozuModel(ctx.bakeLayer(UmibozuModel.LAYER)), "umibozu", 0.0f, 4.0f));
    }
}
