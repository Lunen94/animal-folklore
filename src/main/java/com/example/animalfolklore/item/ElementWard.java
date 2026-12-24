package com.example.animalfolklore.item;

import com.example.animalfolklore.effect.BleedingEffect;
import com.example.animalfolklore.gear.ElementCycle;
import com.example.animalfolklore.gear.GuardianArmor;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** 진화 갑옷의 속성 피해 감소 (번개·냉기·불·칼날참격과 출혈). 사방신의 오라도 완전히 막지 못하고 이만큼만 준다. 수치는 {@link GuardianArmor}. */
public final class ElementWard {
    private ElementWard() {}

    public static void onDamage(LivingDamageEvent.Pre event) {
        var source = event.getSource();
        var element = source.is(BleedingEffect.BLEEDING_DAMAGE) ? ElementCycle.Element.METAL : ElementCycle.of(source);
        if (element == null) return;
        float f = GuardianArmor.damageFactor(event.getEntity(), element);
        if (f < 1.0f) event.setNewDamage(event.getNewDamage() * f);
    }
}
