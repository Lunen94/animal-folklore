package com.example.animalfolklore.mushroom.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.mushroom.MushroomRegistry;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class MushroomClient {
    private MushroomClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(MushroomFolkModel.LAYER, MushroomFolkModel::createBodyLayer);
        event.registerLayerDefinition(PeaModel.LAYER, PeaModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MushroomRegistry.MILK_CAP.get(), ctx -> new FolkRenderer(ctx, new MushroomFolkModel(ctx.bakeLayer(MushroomFolkModel.LAYER)), "milk_cap", 0.35f, 0.62f));
        event.registerEntityRenderer(MushroomRegistry.FLY_AGARIC.get(), ctx -> new FolkRenderer(ctx, new MushroomFolkModel(ctx.bakeLayer(MushroomFolkModel.LAYER)), "fly_agaric", 0.45f, 0.86f));
        event.registerEntityRenderer(MushroomRegistry.CHANTERELLE.get(), ctx -> new FolkRenderer(ctx, new MushroomFolkModel(ctx.bakeLayer(MushroomFolkModel.LAYER)), "chanterelle", 0.4f, 0.74f));
        event.registerEntityRenderer(MushroomRegistry.BOROVIK.get(), ctx -> new FolkRenderer(ctx, new MushroomFolkModel(ctx.bakeLayer(MushroomFolkModel.LAYER)), "borovik", 0.9f, 1.55f));
        event.registerEntityRenderer(MushroomRegistry.PEA_SOLDIER.get(), ctx -> new FolkRenderer(ctx, new PeaModel(ctx.bakeLayer(PeaModel.LAYER)), "pea_soldier", 0.35f, 0.8f));
        event.registerEntityRenderer(MushroomRegistry.TSAR_GOROKH.get(), ctx -> new FolkRenderer(ctx, new PeaModel(ctx.bakeLayer(PeaModel.LAYER)), "tsar_gorokh", 0.8f, 1.6f));
        event.registerEntityRenderer(MushroomRegistry.PEA.get(), ctx -> new ThrownItemRenderer<>(ctx, 0.6f, false));
    }
}
