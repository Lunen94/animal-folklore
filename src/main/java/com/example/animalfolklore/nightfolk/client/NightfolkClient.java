package com.example.animalfolklore.nightfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.nightfolk.NightfolkRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class NightfolkClient {
    private NightfolkClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GusnsaeModel.LAYER, GusnsaeModel::createBodyLayer);
        event.registerLayerDefinition(NurikabeModel.LAYER, NurikabeModel::createBodyLayer);
        event.registerLayerDefinition(EggGhostModel.LAYER, EggGhostModel::createBodyLayer);
        event.registerLayerDefinition(PopobawaModel.LAYER, PopobawaModel::createBodyLayer);
        event.registerLayerDefinition(WendigoModel.LAYER, WendigoModel::createBodyLayer);
        event.registerLayerDefinition(GumihoModel.LAYER, GumihoModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(NightfolkRegistry.GUSNSAE.get(), ctx -> new NightfolkRenderer<>(ctx, new GusnsaeModel(ctx.bakeLayer(GusnsaeModel.LAYER)), "gusnsae", 0.5f));
        event.registerEntityRenderer(NightfolkRegistry.NURIKABE.get(), ctx -> new NightfolkRenderer<>(ctx, new NurikabeModel(ctx.bakeLayer(NurikabeModel.LAYER)), "nurikabe", 1.1f));
        event.registerEntityRenderer(NightfolkRegistry.EGG_GHOST.get(), ctx -> new NightfolkRenderer<com.example.animalfolklore.nightfolk.EggGhostEntity>(ctx, new EggGhostModel(ctx.bakeLayer(EggGhostModel.LAYER)), "egg_ghost", 0.35f).glowing("egg_ghost", 0.97f));
        event.registerEntityRenderer(NightfolkRegistry.POPOBAWA.get(), ctx -> new NightfolkRenderer<>(ctx, new PopobawaModel(ctx.bakeLayer(PopobawaModel.LAYER)), "popobawa", 0.4f));
        event.registerEntityRenderer(NightfolkRegistry.WENDIGO.get(), ctx -> new NightfolkRenderer<com.example.animalfolklore.nightfolk.WendigoEntity>(ctx, new WendigoModel(ctx.bakeLayer(WendigoModel.LAYER)), "wendigo", 0.5f).glowing("wendigo", 1.12f));
        event.registerEntityRenderer(NightfolkRegistry.GUMIHO.get(), ctx -> new NightfolkRenderer<com.example.animalfolklore.nightfolk.GumihoEntity>(ctx, new GumihoModel(ctx.bakeLayer(GumihoModel.LAYER)), "gumiho", 0.45f).glowing("gumiho", 0.9f));
        event.registerEntityRenderer(NightfolkRegistry.GUMIHO_CLONE.get(), ctx -> new NightfolkRenderer<com.example.animalfolklore.nightfolk.GumihoCloneEntity>(ctx, new GumihoModel(ctx.bakeLayer(GumihoModel.LAYER)), "gumiho", 0.45f).glowing("gumiho", 0.9f));
    }
}
