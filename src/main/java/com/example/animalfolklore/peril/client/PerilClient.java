package com.example.animalfolklore.peril.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.peril.PerilRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class PerilClient {
    private PerilClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(HundunModel.LAYER, HundunModel::createBodyLayer);
        event.registerLayerDefinition(QiongqiModel.LAYER, QiongqiModel::createBodyLayer);
        event.registerLayerDefinition(TaowuModel.LAYER, TaowuModel::createBodyLayer);
        event.registerLayerDefinition(TaotieModel.LAYER, TaotieModel::createBodyLayer);
        event.registerLayerDefinition(HumbabaModel.LAYER, HumbabaModel::createBodyLayer);
        event.registerLayerDefinition(GarudaModel.LAYER, GarudaModel::createBodyLayer);
        event.registerLayerDefinition(ShunModel.LAYER, ShunModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(PerilRegistry.HUNDUN.get(), ctx -> new PerilRenderer<>(ctx, new HundunModel(ctx.bakeLayer(HundunModel.LAYER)), "hundun", 1.4f, 2.0f));
        event.registerEntityRenderer(PerilRegistry.QIONGQI.get(), ctx -> new PerilRenderer<com.example.animalfolklore.peril.QiongqiEntity>(ctx, new QiongqiModel(ctx.bakeLayer(QiongqiModel.LAYER)), "qiongqi", 1.3f, 1.7f).withGlow("qiongqi"));
        event.registerEntityRenderer(PerilRegistry.TAOWU.get(), ctx -> new PerilRenderer<com.example.animalfolklore.peril.TaowuEntity>(ctx, new TaowuModel(ctx.bakeLayer(TaowuModel.LAYER)), "taowu", 1.3f, 1.7f).withGlow("taowu"));
        event.registerEntityRenderer(PerilRegistry.TAOTIE.get(), ctx -> new PerilRenderer<com.example.animalfolklore.peril.TaotieEntity>(ctx, new TaotieModel(ctx.bakeLayer(TaotieModel.LAYER)), "taotie", 1.5f, 2.2f).withGlow("taotie"));
        event.registerEntityRenderer(PerilRegistry.HUMBABA.get(), ctx -> new PerilRenderer<com.example.animalfolklore.peril.HumbabaEntity>(ctx, new HumbabaModel(ctx.bakeLayer(HumbabaModel.LAYER)), "humbaba", 1.2f, 1.8f).withGlow("humbaba"));
        event.registerEntityRenderer(PerilRegistry.GARUDA.get(), ctx -> new PerilRenderer<>(ctx, new GarudaModel(ctx.bakeLayer(GarudaModel.LAYER)), "garuda", 1.0f, 1.6f));
        event.registerEntityRenderer(PerilRegistry.SHUN.get(), ctx -> new PerilRenderer<com.example.animalfolklore.peril.ShunEntity>(ctx, new ShunModel(ctx.bakeLayer(ShunModel.LAYER)), "shun", 1.4f, 2.6f).withGlow("shun"));
    }
}
