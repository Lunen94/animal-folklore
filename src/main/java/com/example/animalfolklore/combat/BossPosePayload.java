package com.example.animalfolklore.combat;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.network.PacketDistributor;

/** 서버 → 클라: 이 보스가 wind 틱 동안 kind 자세로 기술을 준비한다 (모델이 몸을 움직인다). */
public record BossPosePayload(int entity, int kind, int wind) implements CustomPacketPayload {
    /** 돌진 · 내려찍기(몸 둘레) · 주문(먼 자리) · 숨결(부채꼴) · 포효 · 한 바퀴 휘두르기 · 짓밟기 · 후려치기 · 던지기·쏘기 · 치켜올리기. */
    public static final int CHARGE = 1, SLAM = 2, CAST = 3, BREATH = 4, ROAR = 5, SPIN = 6, STOMP = 7, SWIPE = 8, THROW = 9, TOSS = 10;
    public static final Type<BossPosePayload> TYPE = new Type<>(AnimalFolklore.id("boss_pose"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BossPosePayload> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, BossPosePayload::entity,
            ByteBufCodecs.VAR_INT, BossPosePayload::kind, ByteBufCodecs.VAR_INT, BossPosePayload::wind, BossPosePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** 자세를 알린다. 같은 틱에 여러 번 부르면 마지막 것이 남는다. */
    public static void send(Mob mob, int kind, int wind) {
        if (!mob.level().isClientSide()) PacketDistributor.sendToPlayersTrackingEntity(mob, new BossPosePayload(mob.getId(), kind, wind));
    }
}
