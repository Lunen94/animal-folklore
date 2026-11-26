package com.example.animalfolklore.beast.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.beast.BeastRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class BeastClient {
    private BeastClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(RocModel.LAYER, RocModel::createBodyLayer);
        event.registerLayerDefinition(MokeleModel.LAYER, MokeleModel::createBodyLayer);
        event.registerLayerDefinition(BasiliskModel.LAYER, BasiliskModel::createBodyLayer);
        event.registerLayerDefinition(CockatriceModel.LAYER, CockatriceModel::createBodyLayer);
        event.registerLayerDefinition(WyvernModel.LAYER, WyvernModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(BeastRegistry.ROC.get(), ctx -> new BeastRenderer<>(ctx, new RocModel(ctx.bakeLayer(RocModel.LAYER)), "roc", 1.5f, 2.0f));
        event.registerEntityRenderer(BeastRegistry.MOKELE_MBEMBE.get(), ctx -> new BeastRenderer<>(ctx, new MokeleModel(ctx.bakeLayer(MokeleModel.LAYER)), "mokele_mbembe", 1.4f, 1.5f));
        event.registerEntityRenderer(BeastRegistry.BASILISK.get(), ctx -> new BeastRenderer<>(ctx, new BasiliskModel(ctx.bakeLayer(BasiliskModel.LAYER)), "basilisk", 0.7f, 1.3f));
        event.registerEntityRenderer(BeastRegistry.COCKATRICE.get(), ctx -> new BeastRenderer<>(ctx, new CockatriceModel(ctx.bakeLayer(CockatriceModel.LAYER)), "cockatrice", 0.8f, 1.4f));
        event.registerEntityRenderer(BeastRegistry.WYVERN.get(), ctx -> new BeastRenderer<>(ctx, new WyvernModel(ctx.bakeLayer(WyvernModel.LAYER)), "wyvern", 1.6f, 1.7f));
    }
}
