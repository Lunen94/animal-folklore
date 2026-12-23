package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** 수르트의 불길 (레바테인 우클릭): 공격력 +2. 불 피해 +5 는 {@link JormGear#onDamaged}. */
public class LaevateinnBlazeEffect extends MobEffect {
    public LaevateinnBlazeEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF7A1E);
        this.addAttributeModifier(Attributes.ATTACK_DAMAGE, AnimalFolklore.id("laevateinn_blaze_damage"), 2.0, AttributeModifier.Operation.ADD_VALUE);
    }
}
