package com.example.animalfolklore.norse;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 토르·오딘과 나누는 대화 창의 통신. 창은 norse/client/DuelScreen. */
public final class DuelTalk {
    private DuelTalk() {}

    /** 서버 → 클라: 대화 창을 연다. worthy 가 거짓이면 결투를 고를 수 없고 거절하는 말만 나온다. */
    public record Open(int boss, String key, boolean worthy) implements CustomPacketPayload {
        public static final Type<Open> TYPE = new Type<>(AnimalFolklore.id("duel_open"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Open> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Open::boss, ByteBufCodecs.STRING_UTF8, Open::key, ByteBufCodecs.BOOL, Open::worthy, Open::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** 클라 → 서버: 결투를 받아들인다. 자격·거리는 서버가 다시 본다. */
    public record Accept(int boss) implements CustomPacketPayload {
        public static final Type<Accept> TYPE = new Type<>(AnimalFolklore.id("duel_accept"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Accept> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Accept::boss, Accept::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(Accept payload, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player() instanceof ServerPlayer p && p.level().getEntity(payload.boss()) instanceof DuelBoss boss) boss.accept(p);
            });
        }
    }
}
