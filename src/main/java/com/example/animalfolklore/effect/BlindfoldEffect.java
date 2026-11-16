package com.example.animalfolklore.effect;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.entity.BossEffects;
import com.example.animalfolklore.registry.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

/**
 * 눈가림 ({@code animalfolklore:blindness}): 앞이 보이지 않는다. 겹치지 않고 시간만 다시 채운다.
 * <ul>
 *   <li>직접 휘두르는 공격(근접)이 {@link #MISS_CHANCE} 확률로 빗나간다. 사방신은 그 절반.
 *       투사체·폭발은 건드리지 않는다 (간단한 총기모드 총탄은 저절로 빠진다).</li>
 *   <li>몹: 추적 거리 ×0.25, 그 밖의 대상은 놓친다. 원거리 몹이 쏘는 투사체는 방향이 흔들린다.
 *       사방신은 대상을 놓치지 않고 추적 거리도 그대로이며, 투사체 흔들림만 절반.</li>
 *   <li>플레이어: 바닐라 실명처럼 앞이 어두워진다 (같은 시간의 실명을 함께 건다). 플레이어끼리도 빗나간다.</li>
 *   <li>사방신은 신수의 저항 규칙대로 시간이 절반.</li>
 * </ul>
 */
public class BlindfoldEffect extends MobEffect {
    /** 일반 대상이 빗나갈 확률. 사방신은 절반. */
    public static final float MISS_CHANCE = 0.30f;
    /** 원거리 투사체 방향 흔들림 (속도에 대한 비율). 사방신은 절반. */
    public static final double SPREAD = 0.18;
    private static final Identifier FOLLOW_ID = AnimalFolklore.id("blindfold_follow_range");
    private static final double FOLLOW_FACTOR = -0.75;

    public BlindfoldEffect() {
        super(MobEffectCategory.HARMFUL, 0x2E2838);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 10 == 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity instanceof Mob mob && !BossEffects.isGuardian(mob)) {
            AttributeInstance follow = mob.getAttribute(Attributes.FOLLOW_RANGE);
            if (follow != null && !follow.hasModifier(FOLLOW_ID)) {
                follow.addTransientModifier(new AttributeModifier(FOLLOW_ID, FOLLOW_FACTOR, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
            LivingEntity target = mob.getTarget();
            if (target != null && follow != null && mob.distanceTo(target) > follow.getValue()) {
                mob.setTarget(null);   // 보이지 않으니 놓친다
            }
        }
        level.sendParticles(ParticleTypes.SQUID_INK, entity.getX(), entity.getEyeY(), entity.getZ(), 1, 0.2, 0.1, 0.2, 0.0);
        return true;
    }

    private static boolean has(LivingEntity e) {
        return e.hasEffect(ModEffects.BLINDFOLD);
    }

    private static void clearFollow(LivingEntity e) {
        AttributeInstance follow = e.getAttribute(Attributes.FOLLOW_RANGE);
        if (follow != null) {
            follow.removeModifier(FOLLOW_ID);
        }
    }

    // ------------------------------------------------------------------ 이벤트

    /** 근접 공격 빗나감. */
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        if (!(source.getEntity() instanceof LivingEntity attacker) || source.getDirectEntity() != attacker || !has(attacker)
                || source.is(DamageTypeTags.IS_PROJECTILE) || source.is(DamageTypeTags.IS_EXPLOSION)) {
            return;
        }
        float chance = BossEffects.isGuardian(attacker) ? MISS_CHANCE * 0.5f : MISS_CHANCE;
        if (attacker.getRandom().nextFloat() >= chance) {
            return;
        }
        event.setCanceled(true);
        LivingEntity victim = event.getEntity();
        if (victim.level() instanceof ServerLevel level) {
            level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE,
                    SoundSource.HOSTILE, 1.0f, 1.2f);
            level.sendParticles(ParticleTypes.SMOKE, victim.getX(), victim.getY() + victim.getBbHeight() * 0.6, victim.getZ(),
                    5, 0.25, 0.25, 0.25, 0.01);
        }
    }

    /** 눈가림이 걸린 몹이 쏜 투사체는 방향이 흔들린다. */
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() || event.getLevel().isClientSide() || !(event.getEntity() instanceof Projectile projectile)) {
            return;
        }
        Entity owner = projectile.getOwner();
        if (!(owner instanceof Mob mob) || !has(mob)) {
            return;
        }
        Vec3 v = projectile.getDeltaMovement();
        double speed = v.length();
        if (speed < 1.0e-4) {
            return;
        }
        double spread = SPREAD * (BossEffects.isGuardian(mob) ? 0.5 : 1.0) * speed;
        var r = mob.getRandom();
        projectile.setDeltaMovement(v.add(r.nextGaussian() * spread, r.nextGaussian() * spread * 0.6, r.nextGaussian() * spread));
    }

    /** 플레이어에게 걸리면 앞이 어두워지도록 바닐라 실명을 같이 건다. */
    public static void onAdded(MobEffectEvent.Added event) {
        MobEffectInstance in = event.getEffectInstance();
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide() || in == null || !in.getEffect().is(ModEffects.BLINDFOLD.getKey())) {
            return;
        }
        if (entity instanceof Player player) {
            MobEffectInstance dark = player.getEffect(MobEffects.BLINDNESS);
            if (dark == null || dark.getDuration() < in.getDuration()) {
                player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, in.getDuration(), 0, false, false, false));
            }
        }
    }

    public static void onExpired(MobEffectEvent.Expired event) {
        if (event.getEffectInstance() != null && event.getEffectInstance().getEffect().is(ModEffects.BLINDFOLD.getKey())) {
            clearFollow(event.getEntity());
        }
    }

    public static void onRemove(MobEffectEvent.Remove event) {
        if (event.getEffectInstance() != null && event.getEffectInstance().getEffect().is(ModEffects.BLINDFOLD.getKey())) {
            clearFollow(event.getEntity());
            if (event.getEntity() instanceof Player player) {
                player.removeEffect(MobEffects.BLINDNESS);
            }
        }
    }
}
