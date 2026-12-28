package com.example.animalfolklore.effect;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.registry.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 마비: 번개에 맞을 때마다 한 겹씩 쌓인다 (단계마다 이동 속도 -10%). 5겹이 되면 마비는 풀리고 2초 동안 기절(움직이지 못함).
 * 6초 동안 새로 쌓이지 않으면 사라진다.
 */
public class ParalysisEffect extends MobEffect {
    public static final int MAX_STACKS = 5;

    public ParalysisEffect() {
        super(MobEffectCategory.HARMFUL, 0xF2E25A);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, AnimalFolklore.id("paralysis"), -0.1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    /** 마비 한 겹을 쌓는다. 다섯 겹이면 기절. */
    public static void addStack(ServerLevel level, LivingEntity entity) {
        addStack(level, entity, false);
    }

    /** @param pierce 기린의 번개: 마비 면역 확률을 30% 무시한다. */
    public static void addStack(ServerLevel level, LivingEntity entity, boolean pierce) {
        if (com.example.animalfolklore.gear.GuardianArmor.resists(entity, com.example.animalfolklore.gear.GuardianArmor.Line.WIND, pierce)) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ(),
                    3, 0.3, 0.4, 0.3, 0.05);
            return; // 바지의 마비 면역이 흘려보냈다
        }
        if (com.example.animalfolklore.craft.SkyEvents.resistsParalysis(entity)) return;   // 번개구슬 목걸이, 붉은 벌레 가죽 팔찌
        MobEffectInstance current = entity.getEffect(ModEffects.PARALYSIS);
        int stacks = current == null ? 1 : current.getAmplifier() + 2;
        if (stacks >= MAX_STACKS) {
            entity.removeEffect(ModEffects.PARALYSIS);
            BleedingEvents.applyDirect(() -> entity.addEffect(new MobEffectInstance(ModEffects.STUN, 40, 0)));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ(),
                    30, 0.4, 0.6, 0.4, 0.3);
            level.playSound(null, entity.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 0.6f, 1.8f);
            return;
        }
        BleedingEvents.applyDirect(() -> entity.addEffect(new MobEffectInstance(ModEffects.PARALYSIS, 120, stacks - 1)));
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ(),
                6 + stacks * 3, 0.3, 0.5, 0.3, 0.1);
    }
}
