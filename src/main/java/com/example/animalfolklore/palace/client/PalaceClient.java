package com.example.animalfolklore.palace.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.palace.PalaceRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** 용왕·메기 신하의 모델 레이어와 렌더러. */
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class PalaceClient {
    private PalaceClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(DragonKingModel.LAYER, DragonKingModel::createBodyLayer);
        event.registerLayerDefinition(CatfishMinisterModel.LAYER, CatfishMinisterModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(PalaceRegistry.DRAGON_KING.get(),
                ctx -> new PalaceRenderer<com.example.animalfolklore.palace.DragonKingEntity>(ctx, new DragonKingModel(ctx.bakeLayer(DragonKingModel.LAYER)), "dragon_king", 1.2f, 2.6f).withGlow("dragon_king"));
        event.registerEntityRenderer(PalaceRegistry.CATFISH_MINISTER.get(),
                ctx -> new PalaceRenderer<>(ctx, new CatfishMinisterModel(ctx.bakeLayer(CatfishMinisterModel.LAYER)), "catfish_minister", 0.45f, 0.86f));
    }
}
