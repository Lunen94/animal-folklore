package com.example.animalfolklore.imugi;

import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

/** 이무기 장비의 능력. */
public final class ImugiGearEvents {
    private ImugiGearEvents() {}

    /** 이무기·요르문간드 갑옷: 독 저항 (20·50·30·15%). 합이 100%를 넘으면 독에 걸리지 않고, 못 미치면 독 피해가 그만큼 준다. */
    public static void onEffect(MobEffectEvent.Applicable event) {
        MobEffectInstance in = event.getEffectInstance();
        if (in == null || event.getEntity().level().isClientSide()) return;
        if (in.getEffect().is(MobEffects.POISON) && com.example.animalfolklore.gear.DamageRules.poisonResistance(event.getEntity()) >= 1.0f) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    /** 이무기 창: 이미 중독된 상대에게 +4, 벨 때마다 독 II 5초 (언데드는 시듦 5초). */
    public static void onHurt(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide() || !(event.getSource().getEntity() instanceof LivingEntity attacker)
                || event.getSource().getDirectEntity() != attacker) return;
        ItemStack weapon = attacker.getMainHandItem();
        if (!weapon.is(com.example.animalfolklore.gear.MythicGear.IMUGI_SPEAR.get())) return;
        if (victim.hasEffect(MobEffects.POISON) || victim.hasEffect(MobEffects.WITHER)) event.setAmount(event.getAmount() + 4.0f);
        boolean undead = victim.getType().is(EntityTypeTags.UNDEAD);
        victim.addEffect(new MobEffectInstance(undead ? MobEffects.WITHER : MobEffects.POISON, 100, undead ? 0 : 1), attacker);
    }
}
