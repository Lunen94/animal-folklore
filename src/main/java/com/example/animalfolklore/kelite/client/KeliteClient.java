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
        event.registerLayerDefinition(SapsalModel.layer("sapsal"), SapsalModel::createBodyLayer);
        event.registerLayerDefinition(SapsalModel.layer("sapsal_armor"), SapsalModel::createArmorLayer);
        event.registerLayerDefinition(QuadBeastModel.YONGMA, () -> QuadBeastModel.create(false));
        event.registerLayerDefinition(QuadBeastModel.YONGMA_ARMOR, () -> QuadBeastModel.create(false, false, new net.minecraft.client.model.geom.builders.CubeDeformation(0.35f)));   // 마갑 겹
        event.registerLayerDefinition(QuadBeastModel.CENTAUR, () -> QuadBeastModel.create(true));
        event.registerLayerDefinition(WheelModel.LAYER, WheelModel::createBodyLayer);
        event.registerLayerDefinition(KuiModel.LAYER, KuiModel::createBodyLayer);
        event.registerLayerDefinition(NureOnnaModel.LAYER, NureOnnaModel::createBodyLayer);
        for (String n : new String[]{"black_shuck", "skoll", "hati", "bunyip"}) event.registerLayerDefinition(BigDogModel.layer(n), BigDogModel::createBodyLayer);
        event.registerLayerDefinition(PookaModel.LAYER, PookaModel::createBodyLayer);
        event.registerLayerDefinition(GuModel.LAYER, GuModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(KeliteRegistry.SAPSAL.get(), ctx -> new EliteRenderer<>(ctx, new SapsalModel(ctx.bakeLayer(SapsalModel.layer("sapsal"))), "sapsal", 0.6f, 1.0f, false)
                .withBarding(new SapsalModel(ctx.bakeLayer(SapsalModel.layer("sapsal_armor")))));
        event.registerEntityRenderer(KeliteRegistry.DOKKAEBI.get(), ctx -> new EliteRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.DOKKAEBI)), Kind.DOKKAEBI), "dokkaebi", 0.5f, 1.35f, false));
        event.registerEntityRenderer(KeliteRegistry.JIHA.get(), ctx -> new KfolkRenderer<>(ctx, new JangseungModel(ctx.bakeLayer(JangseungModel.LAYER)), "jiha_yeojanggun", 0.6f));
        event.registerEntityRenderer(KeliteRegistry.CHEONHA.get(), ctx -> new KfolkRenderer<>(ctx, new JangseungModel(ctx.bakeLayer(JangseungModel.LAYER)), "cheonha_daejanggun", 0.6f));
        event.registerEntityRenderer(KeliteRegistry.YONGMA.get(), ctx -> new EliteRenderer<com.example.animalfolklore.kelite.YongmaEntity>(ctx, new QuadBeastModel(ctx.bakeLayer(QuadBeastModel.YONGMA), false), "yongma", 0.8f, 1.0f, false)
                .withBarding(new QuadBeastModel(ctx.bakeLayer(QuadBeastModel.YONGMA_ARMOR), false)));
        event.registerEntityRenderer(KeliteRegistry.WANYUDO.get(), ctx -> new EliteRenderer<>(ctx, new WheelModel(ctx.bakeLayer(WheelModel.LAYER)), "wanyudo", 0.8f, 1.0f, true));
        event.registerEntityRenderer(KeliteRegistry.KUI.get(), ctx -> new EliteRenderer<>(ctx, new KuiModel(ctx.bakeLayer(KuiModel.LAYER)), "kui", 0.8f, 1.0f, false));
        event.registerEntityRenderer(KeliteRegistry.NURE_ONNA.get(), ctx -> new EliteRenderer<>(ctx, new NureOnnaModel(ctx.bakeLayer(NureOnnaModel.LAYER)), "nure_onna", 0.6f, 1.0f, false));
        event.registerEntityRenderer(KeliteRegistry.BLACK_SHUCK.get(), ctx -> new EliteRenderer<>(ctx, new BigDogModel(ctx.bakeLayer(BigDogModel.layer("black_shuck"))), "black_shuck", 0.6f, 1.3f, false));
        event.registerEntityRenderer(KeliteRegistry.SKOLL.get(), ctx -> new EliteRenderer<>(ctx, new BigDogModel(ctx.bakeLayer(BigDogModel.layer("skoll"))), "skoll", 0.6f, 1.3f, true));
        event.registerEntityRenderer(KeliteRegistry.HATI.get(), ctx -> new EliteRenderer<>(ctx, new BigDogModel(ctx.bakeLayer(BigDogModel.layer("hati"))), "hati", 0.6f, 1.3f, true));
        event.registerEntityRenderer(KeliteRegistry.BUNYIP.get(), ctx -> new EliteRenderer<>(ctx, new BigDogModel(ctx.bakeLayer(BigDogModel.layer("bunyip"))), "bunyip", 0.6f, 1.5f, false));
        event.registerEntityRenderer(KeliteRegistry.POOKA.get(), ctx -> new EliteRenderer<>(ctx, new PookaModel(ctx.bakeLayer(PookaModel.LAYER)), "pooka", 0.7f, 1.0f, false));
        event.registerEntityRenderer(KeliteRegistry.GU.get(), ctx -> new EliteRenderer<com.example.animalfolklore.kelite.GuEntity>(ctx, new GuModel(ctx.bakeLayer(GuModel.LAYER)), "gu", 0.6f, 2.0f, false).withGlow("gu"));
        event.registerEntityRenderer(KeliteRegistry.KRAMPUS.get(), ctx -> new EliteRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.KRAMPUS)), Kind.KRAMPUS), "krampus", 0.5f, 1.15f, false));
        event.registerEntityRenderer(KeliteRegistry.CURUPIRA.get(), ctx -> new EliteRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.CURUPIRA)), Kind.CURUPIRA), "curupira", 0.5f, 0.85f, false));
        event.registerEntityRenderer(KeliteRegistry.ASWANG.get(), AswangRenderer::new);
        event.registerEntityRenderer(KeliteRegistry.CENTAUR.get(), ctx -> new EliteRenderer<>(ctx, new QuadBeastModel(ctx.bakeLayer(QuadBeastModel.CENTAUR), true), "centaur", 0.8f, 1.0f, false));
    }
}
