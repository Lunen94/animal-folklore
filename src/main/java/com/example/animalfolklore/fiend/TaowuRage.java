package com.example.animalfolklore.fiend;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.compat.Accessories;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 도올의 엄니 탈 (머리 칸, 사용자 결정 2026-12-21) — 난훈(가르쳐도 듣지 않는 자).
 * 체력이 절반 이하로 떨어지면 난훈 상태: 주는 피해 1.5배(모든 공격), 이동 속도 1.5배, 밀치기 저항 100%, 준 피해의 30% 흡혈.
 * 10초 동안 피해를 주지도 받지도 않으면 풀리며 체력이 1칸(2)으로 떨어진다. 풀린 뒤에는 체력이 절반을 넘었다가 다시 떨어져야 또 걸린다.
 */
public final class TaowuRage {
    public static final float THRESHOLD = 0.5f, DAMAGE_MULT = 1.5f, LIFESTEAL = 0.3f, AFTER_HP = 2.0f;
    public static final int CALM_TICKS = 200;
    private static final Identifier SPEED = AnimalFolklore.id("taowu_rage_speed"), KNOCKBACK = AnimalFolklore.id("taowu_rage_knockback");
    /** 난훈 중인 플레이어 → 마지막으로 싸운 시각 (게임 틱). */
    private static final Map<UUID, Long> RAGE = new ConcurrentHashMap<>();
    /** 풀린 뒤 체력이 절반을 넘기 전까지 다시 걸리지 않음. */
    private static final Map<UUID, Boolean> SPENT = new ConcurrentHashMap<>();

    private TaowuRage() {}

    public static boolean wears(Player p) {
        return Accessories.isWearing(p, "head", FiendRegistry.TAOWU_MASK.get());
    }

    public static boolean raging(LivingEntity e) {
        return e instanceof Player p && RAGE.containsKey(p.getUUID());
    }

    private static void mod(Player p, Holder<Attribute> attr, Identifier id, double v, AttributeModifier.Operation op, boolean on) {
        AttributeInstance inst = p.getAttribute(attr);
        if (inst == null) return;
        if (on) inst.addOrUpdateTransientModifier(new AttributeModifier(id, v, op));
        else inst.removeModifier(id);
    }

    private static void end(Player p, boolean dropHp) {
        RAGE.remove(p.getUUID());
        mod(p, Attributes.MOVEMENT_SPEED, SPEED, 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, false);
        mod(p, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK, 0, AttributeModifier.Operation.ADD_VALUE, false);
        if (dropHp && p.isAlive()) {
            p.setHealth(Math.min(p.getHealth(), AFTER_HP));
            SPENT.put(p.getUUID(), true);
            p.displayClientMessage(Component.translatable("message.animalfolklore.taowu.calm").withStyle(ChatFormatting.GRAY), true);
        }
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (!(p.level() instanceof ServerLevel level)) return;
        UUID id = p.getUUID();
        boolean wearing = wears(p);
        if (!wearing || !p.isAlive()) {
            if (RAGE.containsKey(id)) end(p, false);
            return;
        }
        float frac = p.getHealth() / p.getMaxHealth();
        if (frac > THRESHOLD) SPENT.remove(id);
        Long last = RAGE.get(id);
        if (last == null) {
            if (frac <= THRESHOLD && !SPENT.containsKey(id)) {
                RAGE.put(id, level.getGameTime());
                level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 0.8f, 1.3f);
                p.displayClientMessage(Component.translatable("message.animalfolklore.taowu.rage").withStyle(ChatFormatting.DARK_RED), true);
            } else return;
        } else if (level.getGameTime() - last >= CALM_TICKS) {
            end(p, true);
            return;
        }
        mod(p, Attributes.MOVEMENT_SPEED, SPEED, 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, true);
        mod(p, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK, 1.0, AttributeModifier.Operation.ADD_VALUE, true);
        if (p.tickCount % 5 == 0) level.sendParticles(new DustParticleOptions(0xB01818, 1.0f), p.getX(), p.getY() + 1.0, p.getZ(), 3, 0.3, 0.5, 0.3, 0.0);
    }

    /** 피해 1.5배 (난훈 중 플레이어가 준 모든 피해), 그리고 싸운 시각 갱신 (주거나 받거나). */
    public static void onDamagePre(LivingDamageEvent.Pre event) {
        if (event.getSource().getEntity() instanceof Player p && p != event.getEntity() && RAGE.containsKey(p.getUUID())) {
            event.setNewDamage(event.getNewDamage() * DAMAGE_MULT);
        }
    }

    public static void onDamagePost(LivingDamageEvent.Post event) {
        if (event.getNewDamage() <= 0.0f) return;
        LivingEntity victim = event.getEntity();
        long now = victim.level().getGameTime();
        if (victim instanceof Player hurt && RAGE.containsKey(hurt.getUUID())) RAGE.put(hurt.getUUID(), now);
        if (event.getSource().getEntity() instanceof Player p && p != victim && RAGE.containsKey(p.getUUID())) {
            RAGE.put(p.getUUID(), now);
            p.heal(event.getNewDamage() * LIFESTEAL);
        }
    }
}
