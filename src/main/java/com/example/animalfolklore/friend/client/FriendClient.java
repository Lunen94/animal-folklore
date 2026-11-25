package com.example.animalfolklore.friend.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.friend.FriendRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class FriendClient {
    private FriendClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SimurghModel.LAYER, SimurghModel::createBodyLayer);
        event.registerLayerDefinition(AsenaModel.LAYER, AsenaModel::createBodyLayer);
        event.registerLayerDefinition(SimurghTotemModel.LAYER, SimurghTotemModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FriendRegistry.SIMURGH.get(), ctx -> new FriendRenderer<>(ctx, new SimurghModel(ctx.bakeLayer(SimurghModel.LAYER)), "simurgh", 1.0f, 1.6f));
        event.registerEntityRenderer(FriendRegistry.ASENA.get(), ctx -> new FriendRenderer<>(ctx, new AsenaModel(ctx.bakeLayer(AsenaModel.LAYER)), "asena", 0.7f, 1.3f));
        event.registerEntityRenderer(FriendRegistry.SIMURGH_TOTEM.get(), ctx -> new FriendRenderer<>(ctx, new SimurghTotemModel(ctx.bakeLayer(SimurghTotemModel.LAYER)), "simurgh_totem", 0.3f, 1.0f));
    }
}
