package com.example.animalfolklore.ship;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 배를 탄 채 I 키: 배 보관함을 연다 (서버가 탄 배를 찾는다, 손님은 아무 값도 보내지 않는다). */
public record ShipKeyPayload() implements CustomPacketPayload {
    public static final ShipKeyPayload INSTANCE = new ShipKeyPayload();
    public static final Type<ShipKeyPayload> TYPE = new Type<>(AnimalFolklore.id("ship_storage"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ShipKeyPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ShipKeyPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp && sp.getVehicle() instanceof ShipEntity ship) ship.openStorage(sp);
        });
    }
}
