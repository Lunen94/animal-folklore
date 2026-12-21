package com.example.animalfolklore.gear;

import com.example.animalfolklore.effect.BleedingEffect;
import com.example.animalfolklore.effect.ParalysisEffect;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** 진화한 검이 벨 때 일으키는 기운 (덧붙는 피해 없이 상태만: 피해 이벤트 안에서 또 때리지 않게). */
final class SwordProcs {
    private SwordProcs() {}

    static void onHit(ServerLevel level, LivingEntity attacker, ItemStack weapon, LivingEntity victim) {
        var r = attacker.getRandom();
        if (weapon.is(GearRegistry.FLAME_SCALE_SWORD.get())) {
            fire(level, victim);
        } else if (weapon.is(GearRegistry.IRON_BRISTLE_SWORD.get())) {
            bleed(level, attacker, victim);
        } else if (weapon.is(GearRegistry.LESSER_GUARDIAN_SWORD.get())) {
            if (r.nextFloat() < 0.15f) proc(level, attacker, victim, r.nextInt(4));
        } else if (weapon.is(GearRegistry.GUARDIAN_SWORD.get())) {
            if (r.nextFloat() < 0.2f) proc(level, attacker, victim, r.nextInt(4));
        } else if (weapon.is(GearRegistry.FOUR_GUARDIAN_SWORD.get())) {
            if (r.nextFloat() < 0.3f) proc(level, attacker, victim, r.nextInt(4));
        } else if (weapon.is(GearRegistry.QILIN_SWORD.get())) {
            if (r.nextFloat() < 0.4f) {
                int a = r.nextInt(4), b = (a + 1 + r.nextInt(3)) % 4;
                proc(level, attacker, victim, a);
                proc(level, attacker, victim, b);
                level.sendParticles(new DustParticleOptions(0xFFD34A, 1.4f), victim.getX(), victim.getY(0.6), victim.getZ(), 12, 0.3, 0.4, 0.3, 0);
            }
        }
    }

    private static void proc(ServerLevel level, LivingEntity attacker, LivingEntity victim, int kind) {
        switch (kind) {
            case 0 -> fire(level, victim);
            case 1 -> {   // 서리
                victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), attacker);
                if (victim.canFreeze()) victim.setTicksFrozen(Math.min(victim.getTicksFrozen() + 60, 160));
                level.sendParticles(ParticleTypes.SNOWFLAKE, victim.getX(), victim.getY(0.6), victim.getZ(), 10, 0.3, 0.3, 0.3, 0.02);
            }
            case 2 -> {   // 번개
                ParalysisEffect.addStack(level, victim);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, victim.getX(), victim.getY(0.6), victim.getZ(), 12, 0.3, 0.4, 0.3, 0.1);
            }
            default -> bleed(level, attacker, victim);
        }
    }

    private static void fire(ServerLevel level, LivingEntity victim) {
        victim.igniteForSeconds(4.0f);
        level.sendParticles(ParticleTypes.FLAME, victim.getX(), victim.getY(0.6), victim.getZ(), 10, 0.3, 0.3, 0.3, 0.03);
    }

    private static void bleed(ServerLevel level, LivingEntity attacker, LivingEntity victim) {
        BleedingEffect.apply(victim, 60, attacker);
        level.sendParticles(new DustParticleOptions(0x9A0E14, 1.0f), victim.getX(), victim.getY(0.6), victim.getZ(), 6, 0.25, 0.3, 0.25, 0);
    }
}
