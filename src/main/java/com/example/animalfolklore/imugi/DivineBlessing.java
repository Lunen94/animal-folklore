package com.example.animalfolklore.imugi;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 신룡의 가호 (영구, 죽어도 유지): 이무기의 승천을 지켜 낸 사람에게 모든 기본 능력치가 오른다.
 * <pre>
 *   최대 체력 +5칸, 공격력 +3, 공격 속도 +10%, 이동 속도 +10%, 방어 +4, 방어 강도 +2, 넉백 저항 +10%,
 *   숨 (산소 보너스) +3, 채굴 속도 +20%, 점프 +10%, 안전 낙하 +2블록, 행운 +1,
 *   배고픔이 35% 느리게 닳는다 (배고픔 칸이 그만큼 늘어난 셈).
 * </pre>
 */
public final class DivineBlessing {
    private DivineBlessing() {}

    private static final String KEY = AnimalFolklore.MODID + ":divine_blessing";
    private static final AttributeModifier.Operation ADD = AttributeModifier.Operation.ADD_VALUE;
    private static final AttributeModifier.Operation MUL = AttributeModifier.Operation.ADD_MULTIPLIED_BASE;

    private record Bonus(Holder<Attribute> attr, double amount, AttributeModifier.Operation op) {}

    private static final List<Bonus> BONUSES = List.of(
            new Bonus(Attributes.MAX_HEALTH, 10, ADD),
            new Bonus(Attributes.ATTACK_DAMAGE, 3, ADD),
            new Bonus(Attributes.ATTACK_SPEED, 0.1, MUL),
            new Bonus(Attributes.MOVEMENT_SPEED, 0.1, MUL),
            new Bonus(Attributes.ARMOR, 4, ADD),
            new Bonus(Attributes.ARMOR_TOUGHNESS, 2, ADD),
            new Bonus(Attributes.KNOCKBACK_RESISTANCE, 0.1, ADD),
            new Bonus(Attributes.OXYGEN_BONUS, 3, ADD),
            new Bonus(Attributes.BLOCK_BREAK_SPEED, 0.2, MUL),
            new Bonus(Attributes.JUMP_STRENGTH, 0.1, MUL),
            new Bonus(Attributes.SAFE_FALL_DISTANCE, 2, ADD),
            new Bonus(Attributes.LUCK, 1, ADD));
    /** 배고픔이 덜 닳는 비율. */
    public static final float HUNGER_KEEP = 0.65f;

    /** 플레이어 → {지난 틱의 배고픔+포화, 아직 못 돌려준 양}. */
    private static final Map<UUID, float[]> STATE = new java.util.HashMap<>();

    public static boolean has(Player player) {
        return player.getPersistentData().getBooleanOr(KEY, false);
    }

    /** 가호를 내린다 (이미 받았으면 메시지만). */
    public static void grant(ServerPlayer player) {
        if (has(player)) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.divine_blessing.again").withStyle(ChatFormatting.GOLD), false);
            return;
        }
        player.getPersistentData().putBoolean(KEY, true);
        apply(player);
        player.setHealth(player.getMaxHealth());
        player.getFoodData().setFoodLevel(Math.max(20, player.getFoodData().getFoodLevel()));   // 농작물 모드가 늘린 배고픔을 깎지 않는다
        ServerLevel level = (ServerLevel) player.level();
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1, player.getZ(), 80, 0.6, 1, 0.6, 0.4);
        level.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0f, 1.2f);
        player.displayClientMessage(Component.translatable("message.animalfolklore.divine_blessing").withStyle(ChatFormatting.LIGHT_PURPLE), false);
    }

    private static net.minecraft.resources.Identifier id(int i) {
        return AnimalFolklore.id("divine_blessing_" + i);
    }

    public static void apply(Player player) {
        boolean on = has(player);
        for (int i = 0; i < BONUSES.size(); i++) {
            Bonus b = BONUSES.get(i);
            AttributeInstance inst = player.getAttribute(b.attr());
            if (inst == null) continue;
            inst.removeModifier(id(i));
            if (on) inst.addPermanentModifier(new AttributeModifier(id(i), b.amount(), b.op()));
        }
    }

    // ---- 이벤트

    public static void onClone(PlayerEvent.Clone event) {
        if (event.getOriginal().getPersistentData().getBooleanOr(KEY, false)) {
            event.getEntity().getPersistentData().putBoolean(KEY, true);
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

    /** 배고픔: 줄어든 배고픔(+포화)의 35%를 되돌려 준다 (포화 먼저, 넘치면 배고픔 칸). */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || !has(player)) return;
        FoodData food = player.getFoodData();
        float energy = food.getFoodLevel() + food.getSaturationLevel();
        float[] st = STATE.computeIfAbsent(player.getUUID(), k -> new float[]{energy, 0});
        if (energy < st[0]) {
            float give = Math.min(4.0f, st[1] + (st[0] - energy) * (1.0f - HUNGER_KEEP));
            float room = food.getFoodLevel() - food.getSaturationLevel();
            float sat = Math.min(Math.max(0, room), give);
            if (sat > 0) {
                food.setSaturation(food.getSaturationLevel() + sat);
                give -= sat;
            }
            if (give >= 1.0f && food.getFoodLevel() < 20) {
                int f = Math.min(20 - food.getFoodLevel(), (int) give);
                food.setFoodLevel(food.getFoodLevel() + f);
                give -= f;
            }
            st[1] = give;
        }
        st[0] = food.getFoodLevel() + food.getSaturationLevel();
    }
}
