package com.example.animalfolklore.pet.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.pet.PetRegistry;
import com.example.animalfolklore.pet.SpiritKind;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

/** 영물 렌더러, 영혼 목록 키 (G). */
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class PetClient {
    private PetClient() {}

    private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(AnimalFolklore.id("spirits"));
    private static final KeyMapping SPIRITS = new KeyMapping("key.animalfolklore.spirits", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);

    @SubscribeEvent
    static void keys(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(SPIRITS);
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (SPIRITS.consumeClick()) {
            if (mc.player != null && mc.screen == null) mc.setScreen(new SpiritScreen());
        }
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(PetRegistry.type(SpiritKind.VERMILION), PetRenderers.Vermilion::new);
        event.registerEntityRenderer(PetRegistry.type(SpiritKind.BLACK_TORTOISE), PetRenderers.Tortoise::new);
        event.registerEntityRenderer(PetRegistry.type(SpiritKind.WHITE_TIGER), PetRenderers.Tiger::new);
        event.registerEntityRenderer(PetRegistry.type(SpiritKind.AZURE_DRAGON), PetRenderers.Dragon::new);
        event.registerEntityRenderer(PetRegistry.type(SpiritKind.QILIN), PetRenderers.Qilin::new);
        event.registerEntityRenderer(PetRegistry.type(SpiritKind.FIRE_RAT), PetRenderers.FireRat::new);
        event.registerEntityRenderer(PetRegistry.type(SpiritKind.BULGASARI), PetRenderers.Bulgasari::new);
        event.registerEntityRenderer(PetRegistry.type(SpiritKind.RAIJU), PetRenderers.Raiju::new);
        event.registerEntityRenderer(PetRegistry.type(SpiritKind.KAPPA), PetRenderers.Kappa::new);
    }
}
