package com.example.animalfolklore.gear.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.gear.ShellShield;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

/**
 * 보호막만큼 체력바의 하트를 하늘색으로 덮는다 (사용자 결정 2026-12-28). 하트 하나에 2.
 * 보호막이 체력바보다 크면 넘친 만큼 처음 하트부터 더 짙은 파랑으로 한 겹 더 덮는다. 하트 자리는 mixin/HealthBarMixin 이 알려 준다.
 */
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class ShellShieldHud {
    private static final Identifier[] FULL = {AnimalFolklore.id("hud/shell_heart_full"), AnimalFolklore.id("hud/shell_heart_deep_full")},
            HALF = {AnimalFolklore.id("hud/shell_heart_half"), AnimalFolklore.id("hud/shell_heart_deep_half")};
    /** 화면 확인용 시험(ClientShots)에서도 바꾼다. */
    public static ShellShield.Show now = new ShellShield.Show(0.0f, 0.0f);
    /** 이번에 그린 하트 자리. 바닐라는 마지막 하트부터 그린다. */
    private static final List<int[]> HEARTS = new ArrayList<>();

    private ShellShieldHud() {}

    @SubscribeEvent
    static void payloads(RegisterClientPayloadHandlersEvent event) {
        event.register(ShellShield.Show.TYPE, (payload, ctx) -> ctx.enqueueWork(() -> now = payload));
    }

    @SubscribeEvent
    static void leave(ClientPlayerNetworkEvent.LoggingOut event) {
        now = new ShellShield.Show(0.0f, 0.0f);
    }

    public static void begin() {
        HEARTS.clear();
    }

    public static void heart(int x, int y) {
        HEARTS.add(new int[]{x, y});
    }

    public static void cover(GuiGraphics g) {
        var p = Minecraft.getInstance().player;
        int left = Mth.ceil(now.left());
        if (p == null || left <= 0 || HEARTS.isEmpty()) return;
        int hearts = Math.min(HEARTS.size(), Mth.ceil(p.getMaxHealth() / 2.0f));   // 노란 체력 칸은 덮지 않는다
        for (int i = 0; i * 2 < left; i++) {
            int layer = i / hearts;
            if (layer > 1) break;
            int[] at = HEARTS.get(HEARTS.size() - 1 - i % hearts);
            g.blitSprite(RenderPipelines.GUI_TEXTURED, (left >= i * 2 + 2 ? FULL : HALF)[layer], at[0], at[1], 9, 9);
        }
    }
}
