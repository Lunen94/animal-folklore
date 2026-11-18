package com.example.animalfolklore.ship.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.ship.ShipRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class ShipClient {
    private ShipClient() {}

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ShipRegistry.SHIP.get(), ShipRenderer::new);
        event.registerEntityRenderer(ShipRegistry.CANNONBALL_ENTITY.get(), ctx -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(ctx, 1.4f, false));
    }

    private static final net.minecraft.client.KeyMapping.Category CATEGORY =
            new net.minecraft.client.KeyMapping.Category(AnimalFolklore.id("ship"));
    /** 배를 탄 채 보관함 열기 (Small Ships 의 I 키). */
    private static final net.minecraft.client.KeyMapping STORAGE = new net.minecraft.client.KeyMapping("key.animalfolklore.ship_storage",
            net.neoforged.neoforge.client.settings.KeyConflictContext.IN_GAME, com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,
            org.lwjgl.glfw.GLFW.GLFW_KEY_I, CATEGORY);

    @SubscribeEvent
    static void keys(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(STORAGE);
    }

    @SubscribeEvent
    static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        while (STORAGE.consumeClick()) {
            if (mc.player != null && mc.screen == null && mc.player.getVehicle() instanceof com.example.animalfolklore.ship.ShipEntity) {
                net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(com.example.animalfolklore.ship.ShipKeyPayload.INSTANCE);
            }
        }
    }

    @SubscribeEvent
    static void screens(RegisterMenuScreensEvent event) {
        event.<net.minecraft.world.inventory.ChestMenu, net.minecraft.client.gui.screens.inventory.ContainerScreen>register(
                ShipRegistry.SHIP_MENU.get(), (menu, inv, title) -> new ShipScreen((com.example.animalfolklore.ship.ShipMenu) menu, inv, title));
    }
}
