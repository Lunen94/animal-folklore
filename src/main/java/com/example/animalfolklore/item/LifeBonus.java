package com.example.animalfolklore.item;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * 최대 체력 증가 (영구, 죽어도 유지). 출처마다 따로 쌓인다:
 * <pre>
 *   기본 10칸
 *   산삼 (채집)            +1칸씩, 최대 6  -> 16칸
 *   천도복숭아 (거래)      +1칸씩, 최대 6  -> 22칸
 *   불로장생 영약 (강한 몹) +1칸씩, 최대 6  -> 28칸
 *   용궁의 영약 (토끼발)   +1칸씩, 최대 6  -> 34칸
 *   사방신의 진기 4종       각 +3칸         -> 46칸
 *   기린의 진기             +5칸            -> 51칸 (체력 102)
 * </pre>
 * 몇 개 먹었는지는 플레이어 데이터(NeoForge persistent data)의 "animalfolklore:life"에 저장하고,
 * 접속·부활할 때 최대 체력 속성에 다시 붙인다.
 */
public final class LifeBonus {
    private static final String KEY = AnimalFolklore.MODID + ":life";
    private static final Identifier MODIFIER = AnimalFolklore.id("life_bonus");

    /** 최대 체력을 늘려 주는 출처. hearts = 하나 먹을 때 느는 칸 수, max = 그 출처로 먹을 수 있는 개수. */
    public enum Source {
        GINSENG("ginseng", 1, 6),
        PEACH("peach", 1, 6),
        ELIXIR("elixir", 1, 6),
        YONGGUNG("yonggung", 1, 6),   // 용궁의 영약 (메기 신하에게 토끼발)
        // 사방신의 진기 (사방신 보스를 추가할 때 아이템을 붙인다)
        SPIRIT_AZURE_DRAGON("spirit_azure_dragon", 3, 1),
        SPIRIT_WHITE_TIGER("spirit_white_tiger", 3, 1),
        SPIRIT_VERMILION_BIRD("spirit_vermilion_bird", 3, 1),
        SPIRIT_BLACK_TORTOISE("spirit_black_tortoise", 3, 1),
        SPIRIT_QILIN("spirit_qilin", 5, 1);   // 기린의 진기 (신급)

        final String id;
        final int hearts;
        final int max;

        Source(String id, int hearts, int max) {
            this.id = id;
            this.hearts = hearts;
            this.max = max;
        }
    }

    private LifeBonus() {}

    private static CompoundTag data(Player player) {
        return player.getPersistentData().getCompoundOrEmpty(KEY);
    }

    public static int eaten(Player player, Source source) {
        return data(player).getIntOr(source.id, 0);
    }

    public static boolean isMaxed(Player player, Source source) {
        return eaten(player, source) >= source.max;
    }

    /** 하나 먹는다. 이미 다 먹었으면 false. */
    public static boolean consume(ServerPlayer player, Source source) {
        int count = eaten(player, source);
        if (count >= source.max) {
            return false;
        }
        CompoundTag tag = data(player).copy();
        tag.putInt(source.id, count + 1);
        player.getPersistentData().put(KEY, tag);
        apply(player);
        player.heal(source.hearts * 2.0f);
        ServerLevel level = (ServerLevel) player.level();
        level.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.8, player.getZ(), 6, 0.4, 0.3, 0.4, 0.0);
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7f, 1.3f);
        player.sendSystemMessage(Component.translatable("message.animalfolklore.life_up", source.hearts,
                Component.translatable("life_source.animalfolklore." + source.id), count + 1, source.max,
                (int) (player.getMaxHealth() / 2)).withStyle(ChatFormatting.LIGHT_PURPLE), true);
        return true;
    }

    /** 쌓인 만큼 최대 체력 속성에 붙인다 (기존 것은 바꾼다). */
    public static void apply(Player player) {
        int hearts = 0;
        CompoundTag tag = data(player);
        for (Source source : Source.values()) {
            hearts += Math.min(tag.getIntOr(source.id, 0), source.max) * source.hearts;
        }
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) {
            return;
        }
        maxHealth.removeModifier(MODIFIER);
        if (hearts > 0) {
            maxHealth.addPermanentModifier(new AttributeModifier(MODIFIER, hearts * 2.0, AttributeModifier.Operation.ADD_VALUE));
        }
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    // ---- 이벤트: 죽거나 차원을 옮겨 새 플레이어 객체가 생겨도 이어지게 ----

    public static void onClone(PlayerEvent.Clone event) {
        CompoundTag old = event.getOriginal().getPersistentData().getCompoundOrEmpty(KEY);
        if (!old.isEmpty()) {
            event.getEntity().getPersistentData().put(KEY, old.copy());
        }
        apply(event.getEntity());
    }

    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        apply(event.getEntity());
        event.getEntity().setHealth(event.getEntity().getMaxHealth());
    }

    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        apply(event.getEntity());
    }
}
