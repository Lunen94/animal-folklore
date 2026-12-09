package com.example.animalfolklore.uelite.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kelite.client.BigDogModel;
import com.example.animalfolklore.kelite.client.EliteRenderer;
import com.example.animalfolklore.kelite.client.QuadBeastModel;
import com.example.animalfolklore.kfolk.client.KfolkRenderer;
import com.example.animalfolklore.kfolk.client.SerpentModel;
import com.example.animalfolklore.uelite.UeliteRegistry;
import com.example.animalfolklore.wfolk.client.WHumanoidModel;
import com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class UeliteClient {
    private UeliteClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BigDogModel.layer("amarok"), AmarokModel::createBodyLayer);   // 얼굴 문양을 그린 거대한 늑대
        event.registerLayerDefinition(BigDogModel.layer("garm"), GarmModel::createBodyLayer);   // 가름은 홀쭉한 늑대 모델
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(UeliteRegistry.UTTURI.get(), ctx -> new EliteRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.UTTURI)), Kind.UTTURI), "utturi", 0.5f, 0.75f, false));
        event.registerEntityRenderer(UeliteRegistry.JEOSEUNG.get(), ctx -> new EliteRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.JEOSEUNG)), Kind.JEOSEUNG), "jeoseung_saja", 0.5f, 1.05f, false));
        event.registerEntityRenderer(UeliteRegistry.MINOTAUR.get(), ctx -> new EliteRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.MINOTAUR)), Kind.MINOTAUR), "minotaur", 0.5f, 1.45f, false));
        event.registerEntityRenderer(UeliteRegistry.BAEKDAEK.get(), ctx -> new EliteRenderer<>(ctx, new QuadBeastModel(ctx.bakeLayer(QuadBeastModel.YONGMA), false), "baekdaek", 0.8f, 1.1f, false));
        event.registerEntityRenderer(UeliteRegistry.DEATH_WORM.get(), ctx -> new KfolkRenderer<>(ctx, new SerpentModel(ctx.bakeLayer(SerpentModel.LAYER)), "olgoi_khorkhoi", 0.7f));
        event.registerEntityRenderer(UeliteRegistry.AMAROK.get(), ctx -> new EliteRenderer<>(ctx, new AmarokModel(ctx.bakeLayer(BigDogModel.layer("amarok"))), "amarok", 0.6f, 1.7f, false));
        event.registerEntityRenderer(UeliteRegistry.GARM.get(), ctx -> new EliteRenderer<>(ctx, new GarmModel(ctx.bakeLayer(BigDogModel.layer("garm"))), "garm", 0.6f, 1.7f, false));
    }
}
