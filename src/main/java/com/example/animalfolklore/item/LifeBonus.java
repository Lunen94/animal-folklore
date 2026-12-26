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
 * 먹을 때 체력도 곧바로 찬다: 산삼 15%, 천도복숭아 15%, 용궁의 영약 50%(+재생 II), 불로장생 영약 50%, 진기 전부 (사용자 결정 2026-12-27).
 * 최대 체력을 다 늘린 뒤에도 다쳤을 때 회복용으로 먹을 수 있다(20초에 하나, 진기는 빼고).
 * 몇 개 먹었는지는 플레이어 데이터(NeoForge persistent data)의 "animalfolklore:life"에 저장하고,
 * 접속·부활할 때 최대 체력 속성에 다시 붙인다.
 */
public final class LifeBonus {
    private static final String KEY = AnimalFolklore.MODID + ":life";
    private static final Identifier MODIFIER = AnimalFolklore.id("life_bonus");

    /** 최대 체력을 늘려 주는 출처. hearts = 하나 먹을 때 느는 칸 수, max = 그 출처로 먹을 수 있는 개수. */
    public enum Source {
        GINSENG("ginseng", 1, 6, 0.15f),
        PEACH("peach", 1, 6, 0.15f),
        ELIXIR("elixir", 1, 6, 0.5f),
        YONGGUNG("yonggung", 1, 6, 0.5f),   // 용궁의 영약 (메기 신하에게 토끼발)
        // 사방신의 진기 (사방신 보스를 추가할 때 아이템을 붙인다)
        SPIRIT_AZURE_DRAGON("spirit_azure_dragon", 3, 1, 1.0f),
        SPIRIT_WHITE_TIGER("spirit_white_tiger", 3, 1, 1.0f),
        SPIRIT_VERMILION_BIRD("spirit_vermilion_bird", 3, 1, 1.0f),
        SPIRIT_BLACK_TORTOISE("spirit_black_tortoise", 3, 1, 1.0f),
        SPIRIT_QILIN("spirit_qilin", 5, 1, 1.0f);   // 기린의 진기 (신급)

        final String id;
        final int hearts;
        final int max;
        /** 먹을 때 곧바로 차는 체력: 최대 체력의 몇 배 (사용자 요청 2026-12-27). */
        final float heal;

        Source(String id, int hearts, int max, float heal) {
            this.id = id;
            this.hearts = hearts;
            this.max = max;
            this.heal = heal;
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

    /** 최대 체력을 더 늘리지 못하고 회복으로만 먹었을 때 다시 먹기까지 (20초). */
    public static final int HEAL_COOLDOWN = 400;

    /** 먹은 만큼 최대 체력을 늘리고(남아 있으면) 체력을 비율로 채운다. */
    public static void eat(ServerPlayer player, Source source, net.minecraft.world.item.ItemStack stack) {
        if (!consume(player, source)) player.getCooldowns().addCooldown(stack, HEAL_COOLDOWN);
        if (player.getHealth() < player.getMaxHealth()) {
            player.heal(player.getMaxHealth() * source.heal);
            ((ServerLevel) player.level()).sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.6, player.getZ(), 5, 0.4, 0.3, 0.4, 0.0);
        }
    }

    // ---- 개발용 (CI 서버 시험) ----
    public static void selfTest(ServerLevel level) {
        ServerPlayer p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        CompoundTag before = data(p).copy();
        p.getPersistentData().remove(KEY);
        for (String id : java.util.List.of("wild_ginseng", "peach_of_immortality", "elixir_of_life", "yonggung_elixir", "vermilion_spirit")) {
            var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(AnimalFolklore.id(id));
            StringBuilder out = new StringBuilder("SMOKE life " + id);
            for (int i = 0; i < 7; i++) {
                if (i > 0 && i < 6 && !id.equals("vermilion_spirit")) {
                    new net.minecraft.world.item.ItemStack(item).finishUsingItem(level, p);
                    continue;
                }
                if (i > 0 && id.equals("vermilion_spirit")) break;
                p.setHealth(1.0f);
                var stack = new net.minecraft.world.item.ItemStack(item);
                stack.finishUsingItem(level, p);
                out.append(i == 0 ? " first " : " | maxed ").append(p.getHealth()).append('/').append(p.getMaxHealth()).append(" cooldown ").append(p.getCooldowns().isOnCooldown(new net.minecraft.world.item.ItemStack(item)));
            }
            System.out.println(out);
        }
        p.removeAllEffects();
        p.getPersistentData().put(KEY, before);
        apply(p);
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
