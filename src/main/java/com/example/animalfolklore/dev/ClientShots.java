package com.example.animalfolklore.dev;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** 개발용: CI 의 가상 화면에서 인벤토리 화면을 차례로 띄운다 (tools/clientshots/run.sh). 시스템 속성이 없으면 아무것도 하지 않는다. */
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class ClientShots {
    private static final boolean ON = Boolean.getBoolean("animalfolklore.shots");
    private static int tick;

    private ClientShots() {}

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        if (!ON) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (tick++ == 60) System.out.println("SHOTS joined " + mc.getWindow().getGuiScaledWidth());
        if (tick == 100) System.out.println("SHOTS done");
    }
}
