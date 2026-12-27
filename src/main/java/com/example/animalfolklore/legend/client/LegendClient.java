package com.example.animalfolklore.legend.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.legend.LegendRegistry;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class LegendClient {
    private LegendClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(NueModel.LAYER, NueModel::createBodyLayer);
        event.registerLayerDefinition(AnansiModel.LAYER, AnansiModel::createBodyLayer);
        event.registerLayerDefinition(KelpieModel.LAYER, KelpieModel::createBodyLayer);
        event.registerLayerDefinition(TrollModel.LAYER, TrollModel::createBodyLayer);
        event.registerLayerDefinition(WerewolfModel.LAYER, WerewolfModel::createBodyLayer);
        event.registerLayerDefinition(NingenModel.LAYER, NingenModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(LegendRegistry.NUE.get(), ctx -> new LegendRenderer<>(ctx, new NueModel(ctx.bakeLayer(NueModel.LAYER)), "nue", 0.6f, 1.25f));
        event.registerEntityRenderer(LegendRegistry.ANANSI.get(), ctx -> new LegendRenderer<>(ctx, new AnansiModel(ctx.bakeLayer(AnansiModel.LAYER)), "anansi", 0.9f, 1.5f));
        event.registerEntityRenderer(LegendRegistry.KELPIE.get(), ctx -> new LegendRenderer<>(ctx, new KelpieModel(ctx.bakeLayer(KelpieModel.LAYER)), "kelpie", 0.8f, 1.0f));
        event.registerEntityRenderer(LegendRegistry.TROLL.get(), ctx -> new LegendRenderer<>(ctx, new TrollModel(ctx.bakeLayer(TrollModel.LAYER)), "troll", 1.0f, 1.6f));
        event.registerEntityRenderer(LegendRegistry.WEREWOLF.get(), ctx -> new LegendRenderer<com.example.animalfolklore.legend.WerewolfEntity>(ctx, new WerewolfModel(ctx.bakeLayer(WerewolfModel.LAYER)), "werewolf", 0.6f, 1.25f).withGlow("werewolf"));
        event.registerEntityRenderer(LegendRegistry.NINGEN.get(), ctx -> new LegendRenderer<>(ctx, new NingenModel(ctx.bakeLayer(NingenModel.LAYER)), "ningen", 1.2f, 2.5f));
        event.registerEntityRenderer(LegendRegistry.TROLL_BOULDER.get(), ctx -> new ThrownItemRenderer<>(ctx, 2.2f, false));
        event.registerEntityRenderer(LegendRegistry.ANANSI_WEB.get(), ctx -> new ThrownItemRenderer<>(ctx, 1.2f, false));
    }
}
