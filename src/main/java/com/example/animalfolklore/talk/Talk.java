package com.example.animalfolklore.talk;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kfolk.ByeoljubuQuest;
import com.example.animalfolklore.norse.DuelBoss;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 말하는 몹과의 대화 창 (사용자 결정 2027-01-01: 모든 대화를 화면 가운데의 같은 창으로).
 * 토르·오딘·별주부·용왕·메기 신하·순임금이 쓴다. 창은 talk/client/TalkScreen.
 * 싸움 중의 외침과 상황 설명은 화면을 가리지 않게 채팅에 남긴다.
 */
public final class Talk {
    /** 마지막 대사에 붙는 선택지: 없음 · 결투 · 용궁 초대. */
    public static final String NONE = "", DUEL = "duel", PALACE = "palace";
    public static final int GOLD = 0xFFFFD34A, SKY = 0xFF7FD4FF, SEA = 0xFF6FE0C8;

    private Talk() {}

    /** 서버 → 클라. speaker 가 -1 이면 가까운 mob 을 찾아 초상으로 쓴다. */
    public record Open(int speaker, String mob, int accent, List<Component> lines, String ask) implements CustomPacketPayload {
        public static final Type<Open> TYPE = new Type<>(AnimalFolklore.id("talk_open"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Open> CODEC = StreamCodec.composite(ByteBufCodecs.INT, Open::speaker, ByteBufCodecs.STRING_UTF8, Open::mob, ByteBufCodecs.INT, Open::accent,
                ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list()), Open::lines, ByteBufCodecs.STRING_UTF8, Open::ask, Open::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** 클라 → 서버: 고른 답. 자격·거리·물건은 서버가 다시 본다. */
    public record Answer(int speaker, String ask, boolean yes) implements CustomPacketPayload {
        public static final Type<Answer> TYPE = new Type<>(AnimalFolklore.id("talk_answer"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Answer> CODEC = StreamCodec.composite(ByteBufCodecs.INT, Answer::speaker, ByteBufCodecs.STRING_UTF8, Answer::ask, ByteBufCodecs.BOOL, Answer::yes, Answer::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(Answer a, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (!(ctx.player() instanceof ServerPlayer p)) return;
                if (a.ask().equals(PALACE)) ByeoljubuQuest.answer(p, a.yes());
                else if (a.ask().equals(DUEL) && p.level().getEntity(a.speaker()) instanceof DuelBoss boss && boss.distanceToSqr(p) < 24 * 24) {
                    if (a.yes()) boss.accept(p);
                    else boss.declined(p);
                }
            });
        }
    }

    public static void say(Player p, LivingEntity speaker, int accent, Component... lines) {
        ask(p, speaker, accent, NONE, lines);
    }

    public static void ask(Player p, LivingEntity speaker, int accent, String ask, Component... lines) {
        send(p, speaker.getId(), speaker.getType(), accent, ask, lines);
    }

    /** 아직 곁에 없는 몹의 말 (옮겨 간 곳의 용왕). */
    public static void sayNear(Player p, EntityType<?> speaker, int accent, Component... lines) {
        send(p, -1, speaker, accent, NONE, lines);
    }

    private static void send(Player p, int id, EntityType<?> type, int accent, String ask, Component... lines) {
        if (p instanceof ServerPlayer sp) PacketDistributor.sendToPlayer(sp, new Open(id, BuiltInRegistries.ENTITY_TYPE.getKey(type).toString(), accent, List.of(lines), ask));
    }
}
