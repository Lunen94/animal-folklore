package com.example.animalfolklore.imugi;

import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** 이무기 장비의 능력. */
public final class ImugiGearEvents {
    private ImugiGearEvents() {}

    /** 투구: 물속 호흡 + 밝게 보기, 각반: 물속 빠른 헤엄 (장화의 물속 걷기는 능력치). */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide() || p.tickCount % 20 != 0 || !p.isInWater()) return;
        if (ImugiRegistry.wears(p, EquipmentSlot.HEAD, ImugiRegistry.IMUGI_HELMET) && p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)) {
            p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 60, 0, true, false, true));
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, true));
        }
        if (ImugiRegistry.wears(p, EquipmentSlot.LEGS, ImugiRegistry.IMUGI_LEGGINGS)) {
            p.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 40, 0, true, false, true));
        }
    }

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
