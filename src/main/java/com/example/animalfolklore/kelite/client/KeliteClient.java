package com.example.animalfolklore.kelite.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kelite.KeliteRegistry;
import com.example.animalfolklore.kfolk.client.JangseungModel;
import com.example.animalfolklore.kfolk.client.KfolkRenderer;
import com.example.animalfolklore.wfolk.client.WHumanoidModel;
import com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class KeliteClient {
    private KeliteClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BigDogModel.layer("sapsal"), BigDogModel::createBodyLayer);
        event.registerLayerDefinition(QuadBeastModel.YONGMA, () -> QuadBeastModel.create(false));
        event.registerLayerDefinition(QuadBeastModel.CENTAUR, () -> QuadBeastModel.create(true));
        event.registerLayerDefinition(WheelModel.LAYER, WheelModel::createBodyLayer);
        event.registerLayerDefinition(KuiModel.LAYER, KuiModel::createBodyLayer);
        event.registerLayerDefinition(NureOnnaModel.LAYER, NureOnnaModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(KeliteRegistry.SAPSAL.get(), ctx -> new EliteRenderer<>(ctx, new BigDogModel(ctx.bakeLayer(BigDogModel.layer("sapsal"))), "sapsal", 0.6f, 1.0f, false));
        event.registerEntityRenderer(KeliteRegistry.DOKKAEBI.get(), ctx -> new EliteRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.DOKKAEBI)), Kind.DOKKAEBI), "dokkaebi", 0.5f, 1.35f, false));
        event.registerEntityRenderer(KeliteRegistry.JIHA.get(), ctx -> new KfolkRenderer<>(ctx, new JangseungModel(ctx.bakeLayer(JangseungModel.LAYER)), "jiha_yeojanggun", 0.6f));
        event.registerEntityRenderer(KeliteRegistry.CHEONHA.get(), ctx -> new KfolkRenderer<>(ctx, new JangseungModel(ctx.bakeLayer(JangseungModel.LAYER)), "cheonha_daejanggun", 0.6f));
        event.registerEntityRenderer(KeliteRegistry.YONGMA.get(), ctx -> new EliteRenderer<>(ctx, new QuadBeastModel(ctx.bakeLayer(QuadBeastModel.YONGMA), false), "yongma", 0.8f, 1.0f, false));
        event.registerEntityRenderer(KeliteRegistry.WANYUDO.get(), ctx -> new EliteRenderer<>(ctx, new WheelModel(ctx.bakeLayer(WheelModel.LAYER)), "wanyudo", 0.8f, 1.0f, true));
        event.registerEntityRenderer(KeliteRegistry.KUI.get(), ctx -> new EliteRenderer<>(ctx, new KuiModel(ctx.bakeLayer(KuiModel.LAYER)), "kui", 0.8f, 1.0f, false));
        event.registerEntityRenderer(KeliteRegistry.NURE_ONNA.get(), ctx -> new EliteRenderer<>(ctx, new NureOnnaModel(ctx.bakeLayer(NureOnnaModel.LAYER)), "nure_onna", 0.6f, 1.0f, false));
        event.registerEntityRenderer(KeliteRegistry.CENTAUR.get(), ctx -> new EliteRenderer<>(ctx, new QuadBeastModel(ctx.bakeLayer(QuadBeastModel.CENTAUR), true), "centaur", 0.8f, 1.0f, false));
    }
}
