package com.example.animalfolklore.kfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kfolk.KfolkRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class KfolkClient {
    private KfolkClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (KGhostModel.Kind k : KGhostModel.Kind.values()) event.registerLayerDefinition(k.at, k.layer);
        event.registerLayerDefinition(BroomModel.LAYER, BroomModel::createBodyLayer);
        event.registerLayerDefinition(AmpaengiModel.LAYER, AmpaengiModel::createBodyLayer);
        event.registerLayerDefinition(JangseungModel.LAYER, JangseungModel::createBodyLayer);
        event.registerLayerDefinition(ByeoljubuModel.LAYER, ByeoljubuModel::createBodyLayer);
        event.registerLayerDefinition(CentipedeModel.LAYER, CentipedeModel::createBodyLayer);
        event.registerLayerDefinition(SerpentModel.LAYER, SerpentModel::createBodyLayer);
        event.registerLayerDefinition(ToadModel.LAYER, ToadModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(KfolkRegistry.SON_GAKSI.get(), ctx -> ghost(ctx, KGhostModel.Kind.SON_GAKSI, 0.3f));
        event.registerEntityRenderer(KfolkRegistry.MONGDAL.get(), ctx -> ghost(ctx, KGhostModel.Kind.MONGDAL, 0.45f));
        event.registerEntityRenderer(KfolkRegistry.GAEKGWI.get(), ctx -> ghost(ctx, KGhostModel.Kind.GAEKGWI, 0.45f));
        event.registerEntityRenderer(KfolkRegistry.AGWI.get(), ctx -> ghost(ctx, KGhostModel.Kind.AGWI, 0.45f));
        event.registerEntityRenderer(KfolkRegistry.BROOM.get(), ctx -> new KfolkRenderer<>(ctx, new BroomModel(ctx.bakeLayer(BroomModel.LAYER)), "broom_dokkaebi", 0.3f));
        event.registerEntityRenderer(KfolkRegistry.AMPAENGI.get(), ctx -> new KfolkRenderer<>(ctx, new AmpaengiModel(ctx.bakeLayer(AmpaengiModel.LAYER)), "ampaengi", 0.3f));
        event.registerEntityRenderer(KfolkRegistry.JANGSEUNG.get(), ctx -> new KfolkRenderer<>(ctx, new JangseungModel(ctx.bakeLayer(JangseungModel.LAYER)), "jangseung", 0.6f));
        event.registerEntityRenderer(KfolkRegistry.BYEOLJUBU.get(), ctx -> new KfolkRenderer<>(ctx, new ByeoljubuModel(ctx.bakeLayer(ByeoljubuModel.LAYER)), "byeoljubu", 0.55f));
        event.registerEntityRenderer(KfolkRegistry.CENTIPEDE.get(), ctx -> KfolkRenderer.glowing(ctx, new CentipedeModel(ctx.bakeLayer(CentipedeModel.LAYER)), "giant_centipede", 0.6f, 1.0f));
        event.registerEntityRenderer(KfolkRegistry.SERPENT.get(), ctx -> KfolkRenderer.glowing(ctx, new SerpentModel(ctx.bakeLayer(SerpentModel.LAYER)), "giant_serpent", 0.6f, 1.0f));
        event.registerEntityRenderer(KfolkRegistry.SHOE_PROJECTILE.get(), ctx -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(ctx, 1.0f, false));
        event.registerEntityRenderer(KfolkRegistry.TOAD.get(), ctx -> KfolkRenderer.glowing(ctx, new ToadModel(ctx.bakeLayer(ToadModel.LAYER)), "giant_toad", 0.7f, 1.0f));
    }

    private static <T extends net.minecraft.world.entity.Mob> KfolkRenderer<T> ghost(net.minecraft.client.renderer.entity.EntityRendererProvider.Context ctx, KGhostModel.Kind k, float shadow) {
        return KfolkRenderer.glowing(ctx, new KGhostModel(ctx.bakeLayer(k.at), k), k.id, shadow, k.scale);
    }
}
