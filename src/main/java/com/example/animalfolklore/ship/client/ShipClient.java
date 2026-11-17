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
    }

    @SubscribeEvent
    static void screens(RegisterMenuScreensEvent event) {
        event.<net.minecraft.world.inventory.ChestMenu, net.minecraft.client.gui.screens.inventory.ContainerScreen>register(
                ShipRegistry.SHIP_MENU.get(), (menu, inv, title) -> new ShipScreen((com.example.animalfolklore.ship.ShipMenu) menu, inv, title));
    }
}
