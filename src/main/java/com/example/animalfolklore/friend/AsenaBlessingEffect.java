package com.example.animalfolklore.friend;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * 아세나의 축복: 걸린 쪽이 무언가를 때릴 때(근접·투사체 모두) {@link #CHANCE} 확률로 피해가 {@link #BONUS}배가 된다.
 * 푸른 늑대 불꽃이 튀는 것이 신호.
 */
public class AsenaBlessingEffect extends MobEffect {
    public static final float CHANCE = 0.25f;
    public static final float BONUS = 1.5f;

    public AsenaBlessingEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x8FB8D8);
    }

    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        if (!(source.getEntity() instanceof LivingEntity attacker) || attacker == event.getEntity()
                || !attacker.hasEffect(FriendRegistry.ASENA_BLESSING)) return;
        if (attacker.getRandom().nextFloat() >= CHANCE) return;
        event.setAmount(event.getAmount() * BONUS);
        LivingEntity victim = event.getEntity();
        if (victim.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, victim.getX(), victim.getY() + victim.getBbHeight() * 0.6, victim.getZ(),
                    12, 0.3, 0.3, 0.3, 0.05);
            level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0f, 0.7f);
        }
    }
}
