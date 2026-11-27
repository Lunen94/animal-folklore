package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.norse.NorseRegistry;
import com.example.animalfolklore.wfolk.client.WHumanoidModel;
import com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind;
import com.example.animalfolklore.wfolk.client.WfolkRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** 네더 북유럽 라인 렌더러 (모델 층 등록은 WfolkClient가 Kind 전부를 한꺼번에 한다). */
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class NorseClient {
    private NorseClient() {}

    private static final net.minecraft.client.model.geom.ModelLayerLocation SLEIPNIR = new net.minecraft.client.model.geom.ModelLayerLocation(AnimalFolklore.id("sleipnir"), "main");

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(com.example.animalfolklore.kelite.client.BigDogModel.layer("fenrir"), com.example.animalfolklore.kelite.client.BigDogModel::createBodyLayer);
        event.registerLayerDefinition(SLEIPNIR, () -> com.example.animalfolklore.kelite.client.QuadBeastModel.create(false, true));
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(NorseRegistry.DVERGR.get(), ctx -> new WfolkRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.DVERGR)), Kind.DVERGR), "dvergr", 0.5f, 0.62f, false));
        event.registerEntityRenderer(NorseRegistry.MUSPEL_MINION.get(), ctx -> new WfolkRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.MUSPEL)), Kind.MUSPEL), "muspel_minion", 0.5f, 1.05f, true));
        event.registerEntityRenderer(NorseRegistry.JORMUNGANDR.get(), ctx -> new com.example.animalfolklore.kfolk.client.KfolkRenderer<>(ctx, new com.example.animalfolklore.kfolk.client.SerpentModel(ctx.bakeLayer(com.example.animalfolklore.kfolk.client.SerpentModel.LAYER)), "jormungandr", 0.6f, 2.6f));
        event.registerEntityRenderer(NorseRegistry.NIDHOGG.get(), ctx -> new com.example.animalfolklore.kfolk.client.KfolkRenderer<>(ctx, new com.example.animalfolklore.kfolk.client.SerpentModel(ctx.bakeLayer(com.example.animalfolklore.kfolk.client.SerpentModel.LAYER)), "nidhogg", 0.6f, 3.4f));
        event.registerEntityRenderer(NorseRegistry.SURTR.get(), ctx -> new com.example.animalfolklore.kelite.client.EliteRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.MUSPEL)), Kind.MUSPEL), "surtr", 0.5f, 2.6f, true));
        event.registerEntityRenderer(NorseRegistry.LOKI.get(), ctx -> new com.example.animalfolklore.kelite.client.EliteRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.MUSPEL)), Kind.MUSPEL), "loki", 0.5f, 1.15f, false));
        event.registerEntityRenderer(NorseRegistry.HEL.get(), ctx -> new com.example.animalfolklore.kelite.client.EliteRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.HEL_DEAD)), Kind.HEL_DEAD), "hel", 0.5f, 1.5f, false));
        event.registerEntityRenderer(NorseRegistry.FENRIR.get(), ctx -> new com.example.animalfolklore.kelite.client.EliteRenderer<>(ctx, new com.example.animalfolklore.kelite.client.BigDogModel(ctx.bakeLayer(com.example.animalfolklore.kelite.client.BigDogModel.layer("fenrir"))), "fenrir", 0.6f, 2.4f, false));
        event.registerEntityRenderer(NorseRegistry.THOR.get(), ctx -> new com.example.animalfolklore.kelite.client.EliteRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.DVERGR)), Kind.DVERGR), "thor", 0.5f, 1.45f, false));
        event.registerEntityRenderer(NorseRegistry.ODIN.get(), ctx -> new com.example.animalfolklore.kelite.client.EliteRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.LEPRECHAUN)), Kind.LEPRECHAUN), "odin", 0.5f, 1.3f, false));
        event.registerEntityRenderer(NorseRegistry.SLEIPNIR.get(), ctx -> new com.example.animalfolklore.kelite.client.EliteRenderer<>(ctx, new com.example.animalfolklore.kelite.client.QuadBeastModel(ctx.bakeLayer(SLEIPNIR), false), "sleipnir", 0.8f, 1.15f, false));
        event.registerEntityRenderer(NorseRegistry.HEL_DEAD.get(), ctx -> new WfolkRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.HEL_DEAD)), Kind.HEL_DEAD), "hel_dead", 0.5f, 1.0f, false));
    }
}
