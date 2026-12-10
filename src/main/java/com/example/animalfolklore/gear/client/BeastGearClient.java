package com.example.animalfolklore.gear.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.gear.BeastGear;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.PlayerModelType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** 신수 갑주 입체 모델 등록 + 플레이어·마네킹·갑옷 거치대에 그리기 층을 붙인다. */
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class BeastGearClient {
    private BeastGearClient() {}

    private static final ModelLayerLocation[] LAYERS = new ModelLayerLocation[5];
    static {
        for (int i = 0; i < 5; i++) LAYERS[i] = new ModelLayerLocation(AnimalFolklore.id("beast_armor_" + BeastGear.SETS[i]), "main");
    }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        LayerDefinition[] defs = {BeastArmorModels.qilin(), BeastArmorModels.azureDragon(), BeastArmorModels.blackTortoise(),
                BeastArmorModels.vermilion(), BeastArmorModels.whiteTiger()};
        for (int i = 0; i < 5; i++) {
            LayerDefinition d = defs[i];
            event.registerLayerDefinition(LAYERS[i], () -> d);
        }
    }

    private static BeastArmorModel[] bake(EntityRenderersEvent.AddLayers event) {
        BeastArmorModel[] m = new BeastArmorModel[5];
        for (int i = 0; i < 5; i++) m[i] = new BeastArmorModel(event.getEntityModels().bakeLayer(LAYERS[i]));
        return m;
    }

    @SubscribeEvent
    static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerModelType skin : event.getSkins()) {
            var player = event.getPlayerRenderer(skin);
            if (player != null) player.addLayer(new BeastArmorLayer<>(player, bake(event)));
            var mannequin = event.getMannequinRenderer(skin);
            if (mannequin != null) mannequin.addLayer(new BeastArmorLayer<>(mannequin, bake(event)));
        }
        ArmorStandRenderer stand = event.getRenderer(EntityType.ARMOR_STAND);
        if (stand != null) stand.addLayer(new BeastArmorLayer<>(stand, bake(event)));
    }
}
