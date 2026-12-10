package com.example.animalfolklore.kfolk;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 클라 → 서버: 용궁 초대에 예/아니오. */
public record ByeoljubuAnswerPayload(boolean accept) implements CustomPacketPayload {
    public static final Type<ByeoljubuAnswerPayload> TYPE = new Type<>(AnimalFolklore.id("byeoljubu_answer"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ByeoljubuAnswerPayload> CODEC =
            ByteBufCodecs.BOOL.map(ByeoljubuAnswerPayload::new, ByeoljubuAnswerPayload::accept).cast();

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ByeoljubuAnswerPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp) ByeoljubuQuest.answer(sp, payload.accept());
        });
    }
}
