package com.example.animalfolklore.kfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kfolk.ByeoljubuAnswerPayload;
import com.example.animalfolklore.kfolk.ByeoljubuInvitePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

/** 별주부의 용궁 초대 창 (예/아니오). */
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class ByeoljubuClient {
    private ByeoljubuClient() {}

    @SubscribeEvent
    static void payloads(RegisterClientPayloadHandlersEvent event) {
        event.register(com.example.animalfolklore.combat.BossPosePayload.TYPE, (payload, ctx) -> ctx.enqueueWork(() -> com.example.animalfolklore.client.geo.BossPose.receive(payload)));
        event.register(ByeoljubuInvitePayload.TYPE, (payload, ctx) -> ctx.enqueueWork(ByeoljubuClient::open));
    }

    private static void open() {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new ConfirmScreen(accept -> {
            ClientPacketDistributor.sendToServer(new ByeoljubuAnswerPayload(accept));
            mc.setScreen(null);
        }, Component.translatable("screen.animalfolklore.byeoljubu_invite.title"),
                Component.translatable("screen.animalfolklore.byeoljubu_invite.body")));
    }
}
