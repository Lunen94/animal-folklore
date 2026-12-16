package com.example.animalfolklore.craft;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** 방어 강도 감소: 단계마다 방어 강도 -1 (거대 독 비늘 방패). */
public class ToughnessDownEffect extends MobEffect {
    public ToughnessDownEffect() {
        super(MobEffectCategory.HARMFUL, 0x6E8A2C);
        this.addAttributeModifier(Attributes.ARMOR_TOUGHNESS, AnimalFolklore.id("toughness_down"), -1.0, AttributeModifier.Operation.ADD_VALUE);
    }
}
