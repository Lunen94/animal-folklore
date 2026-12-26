package com.example.animalfolklore.vermin.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kelite.client.EliteRenderer;
import com.example.animalfolklore.kelite.client.GuModel;
import com.example.animalfolklore.kfolk.client.KfolkRenderer;
import com.example.animalfolklore.vermin.VerminRegistry;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class VerminClient {
    private VerminClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(WaspModel.LAYER, WaspModel::createBodyLayer);
        event.registerLayerDefinition(ScorpionModel.LAYER, ScorpionModel::createBodyLayer);
        event.registerLayerDefinition(MothModel.LAYER, MothModel::createBodyLayer);
        event.registerLayerDefinition(VenomSpiderModel.LAYER, VenomSpiderModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(VerminRegistry.WASP.get(), ctx -> KfolkRenderer.glowing(ctx, new WaspModel(ctx.bakeLayer(WaspModel.LAYER)), "giant_wasp", 0.4f, 1.2f));
        event.registerEntityRenderer(VerminRegistry.SCORPION.get(), ctx -> KfolkRenderer.glowing(ctx, new ScorpionModel(ctx.bakeLayer(ScorpionModel.LAYER)), "giant_scorpion", 0.7f, 1.2f));
        event.registerEntityRenderer(VerminRegistry.MOTH.get(), ctx -> KfolkRenderer.glowing(ctx, new MothModel(ctx.bakeLayer(MothModel.LAYER)), "giant_moth", 0.4f, 1.2f));
        event.registerEntityRenderer(VerminRegistry.SPIDER.get(), ctx -> KfolkRenderer.glowing(ctx, new VenomSpiderModel(ctx.bakeLayer(VenomSpiderModel.LAYER)), "giant_venom_spider", 0.8f, 1.1f));
        event.registerEntityRenderer(VerminRegistry.GU_SUMMON.get(), ctx -> new EliteRenderer<com.example.animalfolklore.vermin.GuSummonEntity>(ctx, new GuModel(ctx.bakeLayer(GuModel.LAYER)), "gu", 1.2f, 1.0f, false).withGlow("gu"));
        event.registerEntityRenderer(VerminRegistry.GU_STINGER.get(), ctx -> new ThrownItemRenderer<>(ctx, 0.8f, false));
    }
}
