package com.example.animalfolklore.gear.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.gear.ShellShield;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

/** 보호막을 체력·방어 줄 위에 하늘색 방패로 그린다. 한 칸에 2, 열 칸이 넘으면 한 줄 더. */
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class ShellShieldHud {
    private static final Identifier FULL = AnimalFolklore.id("hud/shell_shield_full"), HALF = AnimalFolklore.id("hud/shell_shield_half"), EMPTY = AnimalFolklore.id("hud/shell_shield_empty");
    /** 화면 확인용 시험(ClientShots)에서도 바꾼다. */
    public static ShellShield.Show now = new ShellShield.Show(0.0f, 0.0f);

    private ShellShieldHud() {}

    @SubscribeEvent
    static void payloads(RegisterClientPayloadHandlersEvent event) {
        event.register(ShellShield.Show.TYPE, (payload, ctx) -> ctx.enqueueWork(() -> now = payload));
    }

    @SubscribeEvent
    static void leave(ClientPlayerNetworkEvent.LoggingOut event) {
        now = new ShellShield.Show(0.0f, 0.0f);
    }

    @SubscribeEvent
    static void layers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.ARMOR_LEVEL, AnimalFolklore.id("shell_shield"), ShellShieldHud::draw);
    }

    private static void draw(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (now.max() <= 0.0f || mc.gameMode == null || !mc.gameMode.canHurtPlayer()) return;
        int cells = (int) Math.ceil(now.max() / 2.0f), left = (int) Math.ceil(now.left()), x = g.guiWidth() / 2 - 91;
        for (int row = 0; row * 10 < cells; row++) {
            int y = g.guiHeight() - mc.gui.leftHeight;
            for (int i = row * 10; i < Math.min(cells, row * 10 + 10); i++)
                g.blitSprite(RenderPipelines.GUI_TEXTURED, left >= i * 2 + 2 ? FULL : left == i * 2 + 1 ? HALF : EMPTY, x + (i % 10) * 8, y, 9, 9);
            mc.gui.leftHeight += 10;
        }
    }
}
