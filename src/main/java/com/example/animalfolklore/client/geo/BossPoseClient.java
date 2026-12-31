package com.example.animalfolklore.client.geo;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.combat.BossPosePayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

/** 보스 자세 통신을 받는 곳. */
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class BossPoseClient {
    private BossPoseClient() {}

    @SubscribeEvent
    static void payloads(RegisterClientPayloadHandlersEvent event) {
        event.register(BossPosePayload.TYPE, (payload, ctx) -> ctx.enqueueWork(() -> BossPose.receive(payload)));
    }
}
