package com.example.animalfolklore.entity;

import com.example.animalfolklore.effect.BleedingEvents;
import com.example.animalfolklore.registry.ModEffects;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * 사방신이 받는 상태 효과 규칙 (신수의 저항).
 * - 이로운 효과는 받지 않는다 (플레이어 물약에 덩달아 강해지지 않게).
 * - 움직임에 관한 효과는 막는다: 느림·공중부양·느린 낙하, 그리고 다른 모드 것이라도
 *   이동 속도·비행 속도·점프·중력·발걸음 능력치를 건드리는 효과.
 * - 단, 마비·기절은 걸린다 (청룡은 자기 영역이라 막는다). 마비는 겹마다 10% 느려지고, 기절하면 하던 일을 멈춘다.
 *   기절이 풀린 뒤 10초 동안은 마비·기절이 다시 걸리지 않는다 (계속 묶어 두는 꼼수 방지).
 * - 자기 영역의 효과는 막는다 (보스마다 따로, {@link #canAffect}의 domain).
 * - 그 밖의 해로운 효과(출혈·독·시듦·약화·실명·발광 등)는 걸리지만 시간이 절반이다.
 * - 약화: 보스가 주는 피해가 단계마다 7% 줄어든다 (최대 21%).
 */
public final class BossEffects {
    private static final Set<Holder<Attribute>> MOVEMENT = Set.of(Attributes.MOVEMENT_SPEED, Attributes.FLYING_SPEED,
            Attributes.JUMP_STRENGTH, Attributes.GRAVITY, Attributes.MOVEMENT_EFFICIENCY, Attributes.WATER_MOVEMENT_EFFICIENCY,
            Attributes.STEP_HEIGHT);

    /** 청룡(번개)의 영역: 마비·기절. */
    public static final Set<ResourceKey<MobEffect>> LIGHTNING = Set.of(ModEffects.PARALYSIS.getKey(), ModEffects.STUN.getKey());
    /** 기절이 풀린 뒤 다시 묶이지 않는 시간. */
    public static final int CC_IMMUNE_TICKS = 200;
    private static final String CC_IMMUNE_UNTIL = "animalfolklore_cc_immune_until";

    /** 백호(쇠)의 영역: 출혈. */
    public static final Set<ResourceKey<MobEffect>> METAL = Set.of(ModEffects.BLEEDING.getKey(), BleedingEvents.SCRAPFIRE_BLEEDING,
            BleedingEvents.SIMPLEGUNMOD_BLEEDING);

    private BossEffects() {
    }

    /** 사방신(주작·현무·백호·청룡)인가. */
    public static boolean isGuardian(net.minecraft.world.entity.Entity e) {
        return e instanceof VermilionBirdEntity || e instanceof BlackTortoiseEntity || e instanceof WhiteTigerEntity
                || e instanceof AzureDragonEntity || e instanceof com.example.animalfolklore.palace.DragonKingEntity
                || e instanceof com.example.animalfolklore.qilin.QilinEntity || e instanceof com.example.animalfolklore.imugi.ImugiEntity
                || e instanceof com.example.animalfolklore.peril.ShunEntity;
    }

    /** 마비·기절에 다시 걸리지 않는 남은 틱. */
    public static int ccImmuneTicks(LivingEntity boss) {
        return (int) Math.max(0L, boss.getPersistentData().getLongOr(CC_IMMUNE_UNTIL, 0L) - boss.level().getGameTime());
    }

    public static boolean canAffect(LivingEntity boss, MobEffectInstance instance, Set<ResourceKey<MobEffect>> domain) {
        Holder<MobEffect> effect = instance.getEffect();
        boolean cc = isCrowdControl(effect);
        if (effect.value().getCategory() == MobEffectCategory.BENEFICIAL || (!cc && isMovement(effect, instance.getAmplifier()))) {
            return false;
        }
        if (cc && boss.level().getGameTime() < boss.getPersistentData().getLongOr(CC_IMMUNE_UNTIL, 0L)) {
            return false;
        }
        for (ResourceKey<MobEffect> key : domain) {
            if (effect.is(key)) {
                return false;
            }
        }
        return true;
    }

    public static boolean isMovement(Holder<MobEffect> effect, int amplifier) {
        MobEffect e = effect.value();
        if (e == MobEffects.SLOWNESS.value() || e == MobEffects.LEVITATION.value() || e == MobEffects.SLOW_FALLING.value()
) {
            return true;
        }
        boolean[] moves = {false};
        effect.value().createModifiers(amplifier, (attribute, modifier) -> {
            if (MOVEMENT.contains(attribute)) {
                moves[0] = true;
            }
        });
        return moves[0];
    }

    public static boolean isCrowdControl(Holder<MobEffect> effect) {
        return effect.is(ModEffects.PARALYSIS.getKey()) || effect.is(ModEffects.STUN.getKey());
    }

    /** 보스에게 효과가 걸린 뒤: 기절이면 풀린 뒤 10초까지 다시 묶이지 않게 적어 둔다. */
    public static void onAdded(LivingEntity boss, MobEffectInstance added) {
        if (added.getEffect().is(ModEffects.STUN.getKey())) {
            boss.getPersistentData().putLong(CC_IMMUNE_UNTIL, boss.level().getGameTime() + added.getDuration() + CC_IMMUNE_TICKS);
        }
    }

    public static boolean isStunned(LivingEntity boss) {
        return boss.hasEffect(ModEffects.STUN);
    }

    /**
     * 한 틱이 끝난 뒤 마비·기절만큼 움직임을 되돌린다 (보스는 움직임을 직접 계산하므로 능력치 대신 위치로).
     * 기절이면 제자리, 마비면 겹마다 10% 덜 움직인다.
     */
    public static void afterTick(LivingEntity boss, net.minecraft.world.phys.Vec3 before) {
        float keep;
        if (isStunned(boss)) {
            keep = 0.0f;
        } else {
            MobEffectInstance p = boss.getEffect(ModEffects.PARALYSIS);
            if (p == null) {
                return;
            }
            keep = Math.max(0.5f, 1.0f - 0.1f * (p.getAmplifier() + 1));
        }
        net.minecraft.world.phys.Vec3 now = boss.position();
        net.minecraft.world.phys.Vec3 pos = before.add(now.subtract(before).scale(keep));
        boss.setPos(pos.x, pos.y, pos.z);
        if (keep == 0.0f) {
            boss.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        }
    }

    /** 해로운 효과의 시간 절반 (순간 효과·무한은 그대로). */
    public static MobEffectInstance halved(MobEffectInstance in) {
        if (in.isInfiniteDuration() || in.getDuration() <= 1) {
            return in;
        }
        return new MobEffectInstance(in.getEffect(), Math.max(1, in.getDuration() / 2), in.getAmplifier(),
                in.isAmbient(), in.isVisible(), in.showIcon());
    }

    /** 약화된 보스가 주는 피해를 줄인다. */
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof LivingEntity boss && boss instanceof BossPart.Host) {
            MobEffectInstance weakness = boss.getEffect(MobEffects.WEAKNESS);
            if (weakness != null) {
                float cut = Math.min(0.21f, 0.07f * (weakness.getAmplifier() + 1));
                event.setAmount(event.getAmount() * (1.0f - cut));
            }
        }
    }
}
