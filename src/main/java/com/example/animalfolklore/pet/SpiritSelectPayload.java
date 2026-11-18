package com.example.animalfolklore.pet;

import com.example.animalfolklore.AnimalFolklore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 영혼 목록에서 고른 영물 (손님 → 서버). 서버가 노리개를 다시 확인한다. */
public record SpiritSelectPayload(int kind) implements CustomPacketPayload {
    public static final Type<SpiritSelectPayload> TYPE = new Type<>(AnimalFolklore.id("spirit_select"));
    public static final StreamCodec<ByteBuf, SpiritSelectPayload> CODEC = ByteBufCodecs.VAR_INT.map(SpiritSelectPayload::new, SpiritSelectPayload::kind);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SpiritSelectPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp && payload.kind >= 0 && payload.kind < SpiritKind.values().length) {
                PetManager.select(sp, SpiritKind.values()[payload.kind]);
            }
        });
    }
}
