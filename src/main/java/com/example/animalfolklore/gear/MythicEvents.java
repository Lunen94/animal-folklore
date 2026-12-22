package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.entity.Allies;
import com.example.animalfolklore.registry.ModEffects;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** 얼어붙은 오리할콘 전쟁장비·전쟁둔기의 능력 (사용자 결정 2026-12-22). */
public final class MythicEvents {
    private MythicEvents() {}

    /** 부위마다: 받는 냉기 피해 -15%, 주는 냉기 피해 +5%. */
    public static final float COLD_RESIST = 0.15f, COLD_POWER = 0.05f;
    /** 헬멧: 둘레의 적에게 1초마다 냉기 1. */
    public static final float AURA_DAMAGE = 1.0f;
    public static final double AURA_RADIUS = 4.0;
    /** 갑옷: 공격받으면 5% 확률로 광폭화. */
    public static final float BERSERK_CHANCE = 0.05f, BERSERK_DEALT = 1.30f, BERSERK_TAKEN = 1.10f;
    public static final int BERSERK_TICKS = 200;
    /** 둔기: 냉기 +5, 기절 15% (2초), 얼어붙음 25% (5초). */
    public static final float MACE_COLD = 5.0f, MACE_STUN = 0.15f, MACE_FREEZE = 0.25f;
    public static final int STUN_TICKS = 40, FREEZE_TICKS = 100;

    private static final ResourceKey<DamageType> FROST_BLADE = ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("frost_blade"));
    /** 이번에 휘두른 힘이 얼마나 찼는지 (마구 눌러 냉기 피해만 쌓지 못하게). */
    private static final Map<UUID, Float> CHARGE = new HashMap<>();

    /** 입은 얼어붙은 방어구 수. */
    public static int pieces(LivingEntity e) {
        int n = 0;
        if (e.getItemBySlot(EquipmentSlot.HEAD).is(MythicGear.FROZEN_HELMET.get())) n++;
        if (e.getItemBySlot(EquipmentSlot.CHEST).is(MythicGear.FROZEN_CHESTPLATE.get())) n++;
        if (e.getItemBySlot(EquipmentSlot.LEGS).is(MythicGear.FROZEN_LEGGINGS.get())) n++;
        if (e.getItemBySlot(EquipmentSlot.FEET).is(MythicGear.FROZEN_BOOTS.get())) n++;
        return n;
    }

    private static DamageSource cold(ServerLevel level, LivingEntity by) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(FROST_BLADE), by);
    }

    /** 주는 냉기 피해 +5%씩, 광폭화. (받는 냉기 피해 감소는 CraftEvents.coldReduction 에 더한다.) */
    public static void onDamage(LivingDamageEvent.Pre event) {
        float k = 1.0f;
        if (event.getEntity().hasEffect(MythicGear.FROST_BERSERK)) k *= BERSERK_TAKEN;
        if (event.getSource().getEntity() instanceof LivingEntity by && by != event.getEntity()) {
            if (by.hasEffect(MythicGear.FROST_BERSERK)) k *= BERSERK_DEALT;
            if (event.getSource().is(DamageTypeTags.IS_FREEZING)) k *= 1.0f + COLD_POWER * pieces(by);
        }
        if (k != 1.0f) event.setNewDamage(event.getNewDamage() * k);
    }

    public static void onDamaged(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        DamageSource src = event.getSource();
        if (event.getNewDamage() <= 0.0f || !(victim.level() instanceof ServerLevel level) || !(src.getEntity() instanceof LivingEntity by) || by == victim) return;
        // 갑옷: 공격받으면 5% 확률로 광폭화
        if (victim.isAlive() && victim.getItemBySlot(EquipmentSlot.CHEST).is(MythicGear.FROZEN_CHESTPLATE.get()) && victim.getRandom().nextFloat() < BERSERK_CHANCE) {
            victim.addEffect(new MobEffectInstance(MythicGear.FROST_BERSERK, BERSERK_TICKS, 0));
            level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 0.7f, 1.4f);
            level.sendParticles(ParticleTypes.SNOWFLAKE, victim.getX(), victim.getY(0.6), victim.getZ(), 30, 0.5, 0.7, 0.5, 0.08);
        }
        // 둔기: 직접 때렸을 때
        if (src.getDirectEntity() != by || !by.getMainHandItem().is(MythicGear.FROZEN_WAR_MACE.get()) || !(src.is(DamageTypes.PLAYER_ATTACK) || src.is(DamageTypes.MOB_ATTACK) || src.is(DamageTypes.MOB_ATTACK_NO_AGGRO))) return;
        Float c = CHARGE.remove(by.getUUID());
        float charge = c == null ? 1.0f : c;
        victim.hurtServer(level, cold(level, by), MACE_COLD * charge);
        level.sendParticles(ParticleTypes.SNOWFLAKE, victim.getX(), victim.getY(0.6), victim.getZ(), 10, 0.3, 0.3, 0.3, 0.03);
        if (charge < 0.9f || !victim.isAlive()) return;
        if (by.getRandom().nextFloat() < MACE_STUN) victim.addEffect(new MobEffectInstance(ModEffects.STUN, STUN_TICKS, 0), by);
        if (by.getRandom().nextFloat() < MACE_FREEZE && victim.canFreeze()) {
            // 얼어붙음: 가루눈에 완전히 언 상태를 5초 (한 틱에 2씩 녹는다) + 느려짐 II
            victim.setTicksFrozen(Math.max(victim.getTicksFrozen(), victim.getTicksRequiredToFreeze() + FREEZE_TICKS * 2));
            victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, FREEZE_TICKS, 1), by);
            level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 1.0f, 0.8f);
            level.sendParticles(ParticleTypes.SNOWFLAKE, victim.getX(), victim.getY(0.5), victim.getZ(), 30, 0.4, 0.6, 0.4, 0.02);
        }
    }

    public static void onAttack(AttackEntityEvent event) {
        Player p = event.getEntity();
        if (!p.level().isClientSide() && p.getMainHandItem().is(MythicGear.FROZEN_WAR_MACE.get())) CHARGE.put(p.getUUID(), p.getAttackStrengthScale(0.5f));
    }

    /** 둔기는 휩쓸기를 하지 않는다. */
    public static void onSweep(SweepAttackEvent event) {
        if (event.getEntity().getMainHandItem().is(MythicGear.FROZEN_WAR_MACE.get())) event.setSweeping(false);
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level() instanceof ServerLevel level && p.tickCount % 20 == 0 && p.isAlive() && !p.isSpectator()
                && p.getItemBySlot(EquipmentSlot.HEAD).is(MythicGear.FROZEN_HELMET.get())) aura(level, p);
    }

    /** 헬멧의 냉기: 보이는 적대 몹에게만 (길들인 몹 제외, 중립 몹은 이쪽을 노릴 때만). */
    public static int aura(ServerLevel level, LivingEntity wearer) {
        int n = 0;
        for (Mob m : level.getEntitiesOfClass(Mob.class, wearer.getBoundingBox().inflate(AURA_RADIUS), x -> x.isAlive() && x instanceof Enemy && !Allies.tamedMonster(x))) {
            if (m == wearer || (m instanceof NeutralMob && m.getTarget() != wearer) || !m.hasLineOfSight(wearer)) continue;
            int inv = m.invulnerableTime;
            if (m.hurtServer(level, cold(level, wearer), AURA_DAMAGE)) n++;
            m.invulnerableTime = inv;   // 오라가 칼·총의 피해를 막지 않게
        }
        level.sendParticles(ParticleTypes.SNOWFLAKE, wearer.getX(), wearer.getY() + 0.8, wearer.getZ(), 10, AURA_RADIUS * 0.45, 0.6, AURA_RADIUS * 0.45, 0.01);
        return n;
    }
}
