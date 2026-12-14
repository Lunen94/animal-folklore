package com.example.animalfolklore.folkgear.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.compat.Accessories;
import com.example.animalfolklore.folkgear.FolkGearRegistry;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class FolkGearClient {
    /** 렌더 상태에 붙이는 값: 포포바와 날개 장식을 끼고 있는가. */
    public static final ContextKey<Boolean> WINGS = new ContextKey<>(AnimalFolklore.id("popobawa_wings"));

    private FolkGearClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(DemonWingsModel.LAYER, DemonWingsModel::createLayer);
    }

    @SubscribeEvent
    @SuppressWarnings({"unchecked", "rawtypes"})
    static void renderState(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier((Class) LivingEntityRenderer.class, (java.util.function.BiConsumer<LivingEntity, LivingEntityRenderState>) (e, s) ->
                s.setRenderData(WINGS, e instanceof Player p && Accessories.isWearing(p, "curio", FolkGearRegistry.WING_ORNAMENT.get())));
    }

    @SubscribeEvent
    static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerModelType skin : event.getSkins()) {
            var player = event.getPlayerRenderer(skin);
            if (player != null) player.addLayer(new DemonWingsLayer<>(player, new DemonWingsModel(event.getEntityModels().bakeLayer(DemonWingsModel.LAYER))));
        }
    }
}
