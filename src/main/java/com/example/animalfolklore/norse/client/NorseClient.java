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

    private static final net.minecraft.client.KeyMapping.Category CATEGORY = new net.minecraft.client.KeyMapping.Category(AnimalFolklore.id("norse"));
    /** 슬레이프니르를 탄 채: 오딘의 왕좌로 차원 도약. */
    private static final net.minecraft.client.KeyMapping WARP = new net.minecraft.client.KeyMapping("key.animalfolklore.sleipnir_warp",
            net.neoforged.neoforge.client.settings.KeyConflictContext.IN_GAME, com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,
            org.lwjgl.glfw.GLFW.GLFW_KEY_R, CATEGORY);

    @SubscribeEvent
    static void keys(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(WARP);
    }

    @SubscribeEvent
    static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        while (WARP.consumeClick()) {
            if (mc.player != null && mc.screen == null && mc.player.getVehicle() instanceof com.example.animalfolklore.norse.SleipnirEntity) {
                net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(com.example.animalfolklore.norse.SleipnirWarpPayload.INSTANCE);
            }
        }
    }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SurtrModel.LAYER, SurtrModel::createBodyLayer);
        event.registerLayerDefinition(HelModel.LAYER, HelModel::createBodyLayer);
        event.registerLayerDefinition(FenrirModel.LAYER, FenrirModel::createBodyLayer);
        event.registerLayerDefinition(FafnirModel.LAYER, FafnirModel::createBodyLayer);
        event.registerLayerDefinition(ThorModel.LAYER, ThorModel::createBodyLayer);
        event.registerLayerDefinition(OdinModel.LAYER, OdinModel::createBodyLayer);
        event.registerLayerDefinition(LokiModel.LAYER, LokiModel::createBodyLayer);
        event.registerLayerDefinition(NidhoggModel.LAYER, NidhoggModel::createBodyLayer);
        event.registerLayerDefinition(JormungandrModel.LAYER, JormungandrModel::createBodyLayer);
        event.registerLayerDefinition(SLEIPNIR, () -> com.example.animalfolklore.kelite.client.QuadBeastModel.create(false, true));
        event.registerLayerDefinition(com.example.animalfolklore.kelite.client.QuadBeastModel.SLEIPNIR_ARMOR, () -> com.example.animalfolklore.kelite.client.QuadBeastModel.create(false, true, new net.minecraft.client.model.geom.builders.CubeDeformation(0.35f)));
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(NorseRegistry.GUNGNIR_THROWN.get(), GungnirRenderer::new);
        event.registerEntityRenderer(NorseRegistry.DVERGR.get(), ctx -> new WfolkRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.DVERGR)), Kind.DVERGR), "dvergr", 0.5f, 0.62f, false));
        event.registerEntityRenderer(NorseRegistry.MUSPEL_MINION.get(), ctx -> new WfolkRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.MUSPEL)), Kind.MUSPEL), "muspel_minion", 0.5f, 1.05f, true));
        event.registerEntityRenderer(NorseRegistry.JORMUNGANDR.get(), ctx -> new com.example.animalfolklore.peril.client.PerilRenderer<com.example.animalfolklore.norse.JormungandrEntity>(ctx, new JormungandrModel(ctx.bakeLayer(JormungandrModel.LAYER)), "jormungandr", 1.2f, 1.2f).withGlow("jormungandr"));
        event.registerEntityRenderer(NorseRegistry.GOINN.get(), ctx -> new com.example.animalfolklore.kfolk.client.KfolkRenderer<>(ctx, new com.example.animalfolklore.kfolk.client.SerpentModel(ctx.bakeLayer(com.example.animalfolklore.kfolk.client.SerpentModel.LAYER)), "goinn", 0.6f, 1.4f));
        event.registerEntityRenderer(NorseRegistry.MOINN.get(), ctx -> new com.example.animalfolklore.kfolk.client.KfolkRenderer<>(ctx, new com.example.animalfolklore.kfolk.client.SerpentModel(ctx.bakeLayer(com.example.animalfolklore.kfolk.client.SerpentModel.LAYER)), "moinn", 0.6f, 1.4f));
        event.registerEntityRenderer(NorseRegistry.GRAFVITNIR.get(), ctx -> new com.example.animalfolklore.kfolk.client.KfolkRenderer<>(ctx, new com.example.animalfolklore.kfolk.client.SerpentModel(ctx.bakeLayer(com.example.animalfolklore.kfolk.client.SerpentModel.LAYER)), "grafvitnir", 0.6f, 1.4f));
        event.registerEntityRenderer(NorseRegistry.GRABAKR.get(), ctx -> new com.example.animalfolklore.kfolk.client.KfolkRenderer<>(ctx, new com.example.animalfolklore.kfolk.client.SerpentModel(ctx.bakeLayer(com.example.animalfolklore.kfolk.client.SerpentModel.LAYER)), "grabakr", 0.6f, 1.4f));
        event.registerEntityRenderer(NorseRegistry.GRAFVOLLUDR.get(), ctx -> new com.example.animalfolklore.kfolk.client.KfolkRenderer<>(ctx, new com.example.animalfolklore.kfolk.client.SerpentModel(ctx.bakeLayer(com.example.animalfolklore.kfolk.client.SerpentModel.LAYER)), "grafvolludr", 0.6f, 1.8f));
        event.registerEntityRenderer(NorseRegistry.OFNIR.get(), ctx -> new com.example.animalfolklore.kfolk.client.KfolkRenderer<>(ctx, new com.example.animalfolklore.kfolk.client.SerpentModel(ctx.bakeLayer(com.example.animalfolklore.kfolk.client.SerpentModel.LAYER)), "ofnir", 0.6f, 1.8f));
        event.registerEntityRenderer(NorseRegistry.SVAFNIR.get(), ctx -> new com.example.animalfolklore.kfolk.client.KfolkRenderer<>(ctx, new com.example.animalfolklore.kfolk.client.SerpentModel(ctx.bakeLayer(com.example.animalfolklore.kfolk.client.SerpentModel.LAYER)), "svafnir", 0.6f, 1.8f));
        event.registerEntityRenderer(NorseRegistry.NIDHOGG.get(), ctx -> new com.example.animalfolklore.kfolk.client.KfolkRenderer<com.example.animalfolklore.norse.NidhoggEntity>(ctx, new NidhoggModel(ctx.bakeLayer(NidhoggModel.LAYER)), "nidhogg", 2.0f, 1.0f).withGlow("nidhogg"));
        event.registerEntityRenderer(com.example.animalfolklore.norse.dvergr.DvergrRegistry.FAFNIR.get(), ctx -> new com.example.animalfolklore.kfolk.client.KfolkRenderer<com.example.animalfolklore.norse.dvergr.FafnirEntity>(ctx, new FafnirModel(ctx.bakeLayer(FafnirModel.LAYER)), "fafnir", 1.0f, 1.0f).withGlow("fafnir"));
        event.registerEntityRenderer(NorseRegistry.SURTR.get(), ctx -> new com.example.animalfolklore.kelite.client.EliteRenderer<com.example.animalfolklore.norse.SurtrEntity>(ctx, new SurtrModel(ctx.bakeLayer(SurtrModel.LAYER)), "surtr", 0.6f, 2.6f, false).withGlow("surtr"));
        event.registerEntityRenderer(NorseRegistry.LOKI.get(), LokiRenderer::new);
        event.registerEntityRenderer(NorseRegistry.HEL.get(), ctx -> new com.example.animalfolklore.kelite.client.EliteRenderer<com.example.animalfolklore.norse.HelEntity>(ctx, new HelModel(ctx.bakeLayer(HelModel.LAYER)), "hel", 0.5f, 1.5f, false).withGlow("hel"));
        event.registerEntityRenderer(NorseRegistry.FENRIR.get(), ctx -> new com.example.animalfolklore.kelite.client.EliteRenderer<com.example.animalfolklore.norse.FenrirEntity>(ctx, new FenrirModel(ctx.bakeLayer(FenrirModel.LAYER)), "fenrir", 0.6f, 2.2f, false).withGlow("fenrir"));
        event.registerEntityRenderer(NorseRegistry.THOR.get(), ThorRenderer::new);
        event.registerEntityRenderer(NorseRegistry.SVADILFARI.get(), ctx -> new com.example.animalfolklore.kelite.client.EliteRenderer<>(ctx, new com.example.animalfolklore.ancient.client.AncientModel(ctx.bakeLayer(com.example.animalfolklore.ancient.client.AncientModel.layer("svadilfari")), "svadilfari"), "svadilfari", 0.6f, 1.5f, false));
        event.registerEntityRenderer(NorseRegistry.ODIN.get(), ctx -> new com.example.animalfolklore.kelite.client.EliteRenderer<com.example.animalfolklore.norse.OdinEntity>(ctx, new OdinModel(ctx.bakeLayer(OdinModel.LAYER)), "odin", 0.5f, 2.5f, false).withGlow("odin"));
        event.registerEntityRenderer(NorseRegistry.SLEIPNIR.get(), ctx -> new com.example.animalfolklore.kelite.client.EliteRenderer<com.example.animalfolklore.norse.SleipnirEntity>(ctx, new com.example.animalfolklore.kelite.client.QuadBeastModel(ctx.bakeLayer(SLEIPNIR), false), "sleipnir", 0.8f, 2.0f, false)
                .withBarding(new com.example.animalfolklore.kelite.client.QuadBeastModel(ctx.bakeLayer(com.example.animalfolklore.kelite.client.QuadBeastModel.SLEIPNIR_ARMOR), false)));
        event.registerEntityRenderer(NorseRegistry.GANGLOT.get(), ctx -> new WfolkRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.GANGLOT)), Kind.GANGLOT), "ganglot", 0.5f, 1.0f, false));
        event.registerEntityRenderer(NorseRegistry.GANGLATI.get(), ctx -> new WfolkRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.GANGLATI)), Kind.GANGLATI), "ganglati", 0.5f, 1.0f, false));
        event.registerEntityRenderer(NorseRegistry.HEL_WARRIOR.get(), ctx -> new WfolkRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.HEL_WARRIOR)), Kind.HEL_WARRIOR), "hel_warrior", 0.5f, 1.2f, false));
        event.registerEntityRenderer(NorseRegistry.HRYMR.get(), ctx -> new WfolkRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.HRYMR)), Kind.HRYMR), "hrymr", 0.5f, 2.8f, false));
        event.registerEntityRenderer(NorseRegistry.MODGUDR.get(), ctx -> new WfolkRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.MODGUDR)), Kind.MODGUDR), "modgudr", 0.5f, 2.6f, false));
        event.registerEntityRenderer(NorseRegistry.HEL_DEMON.get(), ctx -> new WfolkRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.HEL_DEMON)), Kind.HEL_DEMON), "hel_demon", 0.4f, 0.6f, true));
        event.registerEntityRenderer(NorseRegistry.HEL_DEAD.get(), ctx -> new WfolkRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.HEL_DEAD)), Kind.HEL_DEAD), "hel_dead", 0.5f, 1.0f, false));
    }
}
