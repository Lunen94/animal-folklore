package com.example.animalfolklore.effect;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * 출혈: 1초마다 피해 (1 + 단계). 방어구를 무시한다 (data/minecraft/tags/damage_type/bypasses_armor.json).
 * 피해 종류는 data/animalfolklore/damage_type/bleeding.json.
 */
public class BleedingEffect extends MobEffect {
    public static final ResourceKey<DamageType> BLEEDING_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("bleeding"));

    public BleedingEffect() {
        super(MobEffectCategory.HARMFUL, 0x9A0E14);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        DamageSource source = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(BLEEDING_DAMAGE));
        entity.hurtServer(level, source, 1.0f + amplifier);
        return true;
    }
}
