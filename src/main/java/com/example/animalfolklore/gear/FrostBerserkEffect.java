package com.example.animalfolklore.gear;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** 광폭화 (얼어붙은 오리할콘 전쟁갑옷): 주는 피해 +30%, 받는 피해 +10%. 계산은 {@link MythicEvents#onDamage}. */
public class FrostBerserkEffect extends MobEffect {
    public FrostBerserkEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x6FC3F0);
    }
}
