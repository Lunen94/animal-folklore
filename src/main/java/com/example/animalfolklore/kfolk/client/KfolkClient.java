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
        event.registerLayerDefinition(KHumanoidModel.SON_GAKSI, KHumanoidModel::sonGaksi);
        event.registerLayerDefinition(KHumanoidModel.MONGDAL, KHumanoidModel::mongdal);
        event.registerLayerDefinition(KHumanoidModel.GAEKGWI, KHumanoidModel::gaekgwi);
        event.registerLayerDefinition(KHumanoidModel.AGWI, KHumanoidModel::agwi);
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
        event.registerEntityRenderer(KfolkRegistry.SON_GAKSI.get(), ctx -> new KfolkRenderer<>(ctx, new KHumanoidModel(ctx.bakeLayer(KHumanoidModel.SON_GAKSI), true, true), "son_gaksi", 0.3f));
        event.registerEntityRenderer(KfolkRegistry.MONGDAL.get(), ctx -> new KfolkRenderer<>(ctx, new KHumanoidModel(ctx.bakeLayer(KHumanoidModel.MONGDAL), false, true), "mongdal_ghost", 0.45f));
        event.registerEntityRenderer(KfolkRegistry.GAEKGWI.get(), ctx -> new KfolkRenderer<>(ctx, new KHumanoidModel(ctx.bakeLayer(KHumanoidModel.GAEKGWI), false, false), "gaekgwi", 0.45f));
        event.registerEntityRenderer(KfolkRegistry.AGWI.get(), ctx -> new KfolkRenderer<>(ctx, new KHumanoidModel(ctx.bakeLayer(KHumanoidModel.AGWI), false, true), "agwi", 0.45f));
        event.registerEntityRenderer(KfolkRegistry.BROOM.get(), ctx -> new KfolkRenderer<>(ctx, new BroomModel(ctx.bakeLayer(BroomModel.LAYER)), "broom_dokkaebi", 0.3f));
        event.registerEntityRenderer(KfolkRegistry.AMPAENGI.get(), ctx -> new KfolkRenderer<>(ctx, new AmpaengiModel(ctx.bakeLayer(AmpaengiModel.LAYER)), "ampaengi", 0.3f));
        event.registerEntityRenderer(KfolkRegistry.JANGSEUNG.get(), ctx -> new KfolkRenderer<>(ctx, new JangseungModel(ctx.bakeLayer(JangseungModel.LAYER)), "jangseung", 0.6f));
        event.registerEntityRenderer(KfolkRegistry.BYEOLJUBU.get(), ctx -> new KfolkRenderer<>(ctx, new ByeoljubuModel(ctx.bakeLayer(ByeoljubuModel.LAYER)), "byeoljubu", 0.55f));
        event.registerEntityRenderer(KfolkRegistry.CENTIPEDE.get(), ctx -> KfolkRenderer.glowing(ctx, new CentipedeModel(ctx.bakeLayer(CentipedeModel.LAYER)), "giant_centipede", 0.6f, 1.0f));
        event.registerEntityRenderer(KfolkRegistry.SERPENT.get(), ctx -> KfolkRenderer.glowing(ctx, new SerpentModel(ctx.bakeLayer(SerpentModel.LAYER)), "giant_serpent", 0.6f, 1.0f));
        event.registerEntityRenderer(KfolkRegistry.SHOE_PROJECTILE.get(), ctx -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(ctx, 1.0f, false));
        event.registerEntityRenderer(KfolkRegistry.TOAD.get(), ctx -> KfolkRenderer.glowing(ctx, new ToadModel(ctx.bakeLayer(ToadModel.LAYER)), "giant_toad", 0.7f, 1.0f));
    }
}
