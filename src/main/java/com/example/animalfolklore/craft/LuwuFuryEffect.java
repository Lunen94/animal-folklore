package com.example.animalfolklore.craft;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** 산군의 노기 (육오의 발톱 전투도끼): 공격 속도 +0.2, 공격력 +2, 이동 속도 +20%. 받는 피해 -2는 {@link GuardianLineEvents#onDamage}. */
public class LuwuFuryEffect extends MobEffect {
    public LuwuFuryEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xD98A2B);
        this.addAttributeModifier(Attributes.ATTACK_SPEED, AnimalFolklore.id("luwu_fury_speed"), 0.2, AttributeModifier.Operation.ADD_VALUE);
        this.addAttributeModifier(Attributes.ATTACK_DAMAGE, AnimalFolklore.id("luwu_fury_damage"), 2.0, AttributeModifier.Operation.ADD_VALUE);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, AnimalFolklore.id("luwu_fury_move"), 0.2, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}
