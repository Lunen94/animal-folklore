package com.example.animalfolklore.sea.client;

import com.example.animalfolklore.AnimalFolklore;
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
        event.registerLayerDefinition(MerfolkModel.LAYER, MerfolkModel::createBodyLayer);
        event.registerLayerDefinition(BuDaryaModel.LAYER, BuDaryaModel::createBodyLayer);
        event.registerLayerDefinition(PincoyaModel.LAYER, PincoyaModel::createBodyLayer);
        event.registerLayerDefinition(UmibozuModel.LAYER, UmibozuModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(com.example.animalfolklore.sea.SeaMobs.SIREN.get(),
                ctx -> new SeaMobRenderer<>(ctx, new MerfolkModel(ctx.bakeLayer(MerfolkModel.LAYER)), "siren", 0.4f, 0.85f));
        event.registerEntityRenderer(com.example.animalfolklore.sea.SeaMobs.MERMAID.get(),
                ctx -> new SeaMobRenderer<>(ctx, new MerfolkModel(ctx.bakeLayer(MerfolkModel.LAYER)), "mermaid", 0.4f, 0.85f));
        event.registerEntityRenderer(com.example.animalfolklore.sea.SeaMobs.BU_DARYA.get(),
                ctx -> new SeaMobRenderer<>(ctx, new BuDaryaModel(ctx.bakeLayer(BuDaryaModel.LAYER)), "bu_darya", 0.45f, 1.0f));
        event.registerEntityRenderer(com.example.animalfolklore.sea.SeaMobs.PINCOYA.get(),
                ctx -> new SeaMobRenderer<>(ctx, new PincoyaModel(ctx.bakeLayer(PincoyaModel.LAYER)), "pincoya", 0.45f, 0.95f));
        event.registerEntityRenderer(com.example.animalfolklore.sea.SeaMobs.UMIBOZU.get(),
                ctx -> new SeaMobRenderer<>(ctx, new UmibozuModel(ctx.bakeLayer(UmibozuModel.LAYER)), "umibozu", 0.0f, 3.6f));
    }
}
