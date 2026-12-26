package com.example.animalfolklore.wfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.wfolk.WfolkRegistry;
import com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class WfolkClient {
    private WfolkClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(KoboldModel.LAYER, KoboldModel::createBodyLayer);
        event.registerLayerDefinition(UpirModel.LAYER, UpirModel::createBodyLayer);
        event.registerLayerDefinition(QalupalikModel.LAYER, QalupalikModel::createBodyLayer);
        for (Kind k : Kind.values()) event.registerLayerDefinition(WHumanoidModel.layer(k), () -> WHumanoidModel.create(k));
        event.registerLayerDefinition(KarakasaModel.LAYER, KarakasaModel::createBodyLayer);
        event.registerLayerDefinition(KamaitachiModel.LAYER, KamaitachiModel::createBodyLayer);
        event.registerLayerDefinition(OvinnikModel.LAYER, OvinnikModel::createBodyLayer);
        event.registerLayerDefinition(KrasueModel.LAYER, KrasueModel::createBodyLayer);
    }

    private static <T extends Mob> void human(EntityRenderersEvent.RegisterRenderers event, EntityType<T> type, Kind k, String tex, float shadow, float scale) {
        event.registerEntityRenderer(type, (EntityRendererProvider.Context ctx) -> new WfolkRenderer<T>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(k)), k), tex, shadow, scale, false));
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        human(event, WfolkRegistry.SUNAKAKE.get(), Kind.SUNAKAKE, "sunakake_baba", 0.45f, 0.85f);
        human(event, WfolkRegistry.KIKIMORA.get(), Kind.KIKIMORA, "kikimora", 0.45f, 0.85f);
        event.registerEntityRenderer(WfolkRegistry.UPIR.get(), ctx -> {
            var r = new WfolkRenderer<com.example.animalfolklore.wfolk.UpirEntity>(ctx, new UpirModel(ctx.bakeLayer(UpirModel.LAYER)), "upir", 0.5f, 0.95f, false);
            r.glowing("upir");
            return r;
        });
        event.registerEntityRenderer(WfolkRegistry.KOBOLD.get(), ctx -> {
            var r = new WfolkRenderer<com.example.animalfolklore.wfolk.KoboldEntity>(ctx, new KoboldModel(ctx.bakeLayer(KoboldModel.LAYER)), "kobold", 0.5f, 0.52f, false);
            r.glowing("kobold");
            return r;
        });
        human(event, WfolkRegistry.BROWNIE.get(), Kind.BROWNIE, "brownie", 0.5f, 0.5f);
        human(event, WfolkRegistry.LEPRECHAUN.get(), Kind.LEPRECHAUN, "leprechaun", 0.5f, 0.5f);
        human(event, WfolkRegistry.SACI.get(), Kind.SACI, "saci", 0.5f, 0.7f);
        human(event, WfolkRegistry.KORPOKKUR.get(), Kind.KORPOKKUR, "korpokkur", 0.5f, 0.32f);
        human(event, WfolkRegistry.ALUX.get(), Kind.ALUX, "alux", 0.5f, 0.4f);
        human(event, WfolkRegistry.TOKOLOSHE.get(), Kind.TOKOLOSHE, "tokoloshe", 0.5f, 0.55f);
        event.registerEntityRenderer(WfolkRegistry.QALUPALIK.get(), ctx -> {
            var r = new WfolkRenderer<com.example.animalfolklore.wfolk.QalupalikEntity>(ctx, new QalupalikModel(ctx.bakeLayer(QalupalikModel.LAYER)), "qalupalik", 0.5f, 0.88f, false);
            r.glowing("qalupalik");
            return r;
        });
        event.registerEntityRenderer(WfolkRegistry.KARAKASA.get(), ctx -> new WfolkRenderer<>(ctx, new KarakasaModel(ctx.bakeLayer(KarakasaModel.LAYER)), "karakasa", 0.4f));
        event.registerEntityRenderer(WfolkRegistry.KAMAITACHI.get(), ctx -> new WfolkRenderer<>(ctx, new KamaitachiModel(ctx.bakeLayer(KamaitachiModel.LAYER)), "kamaitachi", 0.3f));
        event.registerEntityRenderer(WfolkRegistry.OVINNIK.get(), ctx -> new WfolkRenderer<>(ctx, new OvinnikModel(ctx.bakeLayer(OvinnikModel.LAYER)), "ovinnik", 0.4f));
        event.registerEntityRenderer(WfolkRegistry.KRASUE.get(), ctx -> new WfolkRenderer<>(ctx, new KrasueModel(ctx.bakeLayer(KrasueModel.LAYER)), "krasue", 0.3f, 1.0f, true));
    }
}
