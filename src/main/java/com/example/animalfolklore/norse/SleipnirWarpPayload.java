package com.example.animalfolklore.norse;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 슬레이프니르를 탄 채 도약 키(기본 R): 오딘의 왕좌로 차원 도약 (서버가 탄 말을 찾는다). */
public record SleipnirWarpPayload() implements CustomPacketPayload {
    public static final SleipnirWarpPayload INSTANCE = new SleipnirWarpPayload();
    public static final Type<SleipnirWarpPayload> TYPE = new Type<>(AnimalFolklore.id("sleipnir_warp"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SleipnirWarpPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SleipnirWarpPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp) SleipnirEntity.onWarpKey(sp);
        });
    }
}
