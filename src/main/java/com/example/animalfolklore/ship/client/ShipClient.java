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

    /** 조타륜을 잡을 때 1인칭이었으면 3인칭으로 바꿨다 (놓으면 되돌린다). */
    private static boolean switchedView;
    private static boolean wasSteering;

    /** 조타륜을 잡은 동안 3인칭 카메라를 배 크기에 맞춰 멀리 둔다 (선체·돛에 가려 앞이 안 보이지 않게). */
    @SubscribeEvent
    static void cameraDistance(net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent event) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player != null && mc.player.getVehicle() instanceof com.example.animalfolklore.ship.ShipEntity ship) {
            event.setDistance((float) Math.max(event.getDistance(), helmDistance(ship)));
        }
    }

    static double helmDistance(com.example.animalfolklore.ship.ShipEntity ship) {
        return Math.min(24.0, 4.0 + ship.radius() * 0.9);
    }

    @SubscribeEvent
    static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        boolean steering = mc.player != null && mc.player.getVehicle() instanceof com.example.animalfolklore.ship.ShipEntity;
        if (steering && !wasSteering) {
            if (mc.options.getCameraType() == net.minecraft.client.CameraType.FIRST_PERSON) {
                mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
                switchedView = true;
            }
            if (mc.player.getXRot() < 18.0f) mc.player.setXRot(18.0f);   // 살짝 내려다보면 카메라가 지붕·선루 위로 올라간다
        } else if (!steering && wasSteering) {
            if (switchedView && mc.options.getCameraType() == net.minecraft.client.CameraType.THIRD_PERSON_BACK) {
                mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
            }
            switchedView = false;
        }
        wasSteering = steering;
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
