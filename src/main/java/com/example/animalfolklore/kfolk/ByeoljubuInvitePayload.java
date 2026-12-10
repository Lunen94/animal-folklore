package com.example.animalfolklore.kfolk;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 서버 → 클라: 별주부가 용궁으로 초대 (예/아니오 창을 띄움). */
public record ByeoljubuInvitePayload() implements CustomPacketPayload {
    public static final ByeoljubuInvitePayload INSTANCE = new ByeoljubuInvitePayload();
    public static final Type<ByeoljubuInvitePayload> TYPE = new Type<>(AnimalFolklore.id("byeoljubu_invite"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ByeoljubuInvitePayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
