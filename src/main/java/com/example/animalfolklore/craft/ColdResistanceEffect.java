package com.example.animalfolklore.craft;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** 냉기 저항: 단계마다 냉기(얼음) 피해 -10%. 계산은 {@link CraftEvents#coldReduction}. */
public class ColdResistanceEffect extends MobEffect {
    public ColdResistanceEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x9FD8F2);
    }
}
