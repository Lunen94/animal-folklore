package com.example.animalfolklore.ship.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

/** 손님 쪽에서만 부른다 (서버에선 이 클래스를 읽지 않는다). */
public final class ShipClientHooks {
    private ShipClientHooks() {}

    public static Entity localPlayer() {
        return Minecraft.getInstance().player;
    }
}
