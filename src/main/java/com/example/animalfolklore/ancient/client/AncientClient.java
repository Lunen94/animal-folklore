package com.example.animalfolklore.ancient.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.ancient.AncientRegistry;
import com.example.animalfolklore.kelite.client.EliteRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** 멸종·설화 동물 렌더러: 모두 공용 모델(AncientModel) + 엘리트 렌더러(크기·그림자·발광, 새끼는 절반). */
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class AncientClient {
    private AncientClient() {}

    private static final String[] KINDS = {"baekrok", "bulgae", "glyptodon", "steller_sea_cow", "mammoth", "aurochs", "entelodon", "irish_elk", "moa", "dodo", "ammonite", "trilobite",
            "loki_mare", "svadilfari", "loki_hawk", "loki_seal", "loki_fly"};   // 로키의 변신·스바딜파리 (렌더러는 NorseClient)

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (String k : KINDS) event.registerLayerDefinition(AncientModel.layer(k), () -> AncientModel.create(k));
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(AncientRegistry.BAEKROK.get(), ctx -> new EliteRenderer<>(ctx, new AncientModel(ctx.bakeLayer(AncientModel.layer("baekrok")), "baekrok"), "baekrok", 0.5f, 1.1f, false));
        event.registerEntityRenderer(AncientRegistry.BULGAE.get(), ctx -> new EliteRenderer<>(ctx, new AncientModel(ctx.bakeLayer(AncientModel.layer("bulgae")), "bulgae"), "bulgae", 0.5f, 1.15f, true));
        event.registerEntityRenderer(AncientRegistry.GLYPTODON.get(), ctx -> new EliteRenderer<>(ctx, new AncientModel(ctx.bakeLayer(AncientModel.layer("glyptodon")), "glyptodon"), "glyptodon", 0.8f, 1.3f, false));
        event.registerEntityRenderer(AncientRegistry.MAMMOTH.get(), ctx -> new EliteRenderer<>(ctx, new AncientModel(ctx.bakeLayer(AncientModel.layer("mammoth")), "mammoth"), "mammoth", 0.8f, 2.0f, false));
        event.registerEntityRenderer(AncientRegistry.AUROCHS.get(), ctx -> new EliteRenderer<>(ctx, new AncientModel(ctx.bakeLayer(AncientModel.layer("aurochs")), "aurochs"), "aurochs", 0.7f, 1.3f, false));
        event.registerEntityRenderer(AncientRegistry.ENTELODON.get(), ctx -> new EliteRenderer<>(ctx, new AncientModel(ctx.bakeLayer(AncientModel.layer("entelodon")), "entelodon"), "entelodon", 0.6f, 1.25f, false));
        event.registerEntityRenderer(AncientRegistry.IRISH_ELK.get(), ctx -> new EliteRenderer<>(ctx, new AncientModel(ctx.bakeLayer(AncientModel.layer("irish_elk")), "irish_elk"), "irish_elk", 0.6f, 1.35f, false));
        event.registerEntityRenderer(AncientRegistry.MOA.get(), ctx -> new EliteRenderer<>(ctx, new AncientModel(ctx.bakeLayer(AncientModel.layer("moa")), "moa"), "moa", 0.5f, 1.5f, false));
        event.registerEntityRenderer(AncientRegistry.DODO.get(), ctx -> new EliteRenderer<>(ctx, new AncientModel(ctx.bakeLayer(AncientModel.layer("dodo")), "dodo"), "dodo", 0.4f, 1.0f, false));
        event.registerEntityRenderer(AncientRegistry.AMMONITE.get(), ctx -> new EliteRenderer<>(ctx, new AncientModel(ctx.bakeLayer(AncientModel.layer("ammonite")), "ammonite"), "ammonite", 0.3f, 1.2f, false));
        event.registerEntityRenderer(AncientRegistry.TRILOBITE.get(), ctx -> new EliteRenderer<>(ctx, new AncientModel(ctx.bakeLayer(AncientModel.layer("trilobite")), "trilobite"), "trilobite", 0.3f, 1.0f, false));
        event.registerEntityRenderer(AncientRegistry.STELLER.get(), ctx -> new EliteRenderer<>(ctx, new AncientModel(ctx.bakeLayer(AncientModel.layer("steller_sea_cow")), "steller_sea_cow"), "steller_sea_cow", 0.8f, 1.8f, false));
    }
}
