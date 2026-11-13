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
 * - 움직임에 관한 효과는 모두 막는다: 느림·마비·기절·공중부양·느린 낙하, 그리고 다른 모드 것이라도
 *   이동 속도·비행 속도·점프·중력·발걸음 능력치를 건드리는 효과.
 * - 자기 영역의 효과는 막는다 (보스마다 따로, {@link #canAffect}의 domain).
 * - 그 밖의 해로운 효과(출혈·독·시듦·약화·실명·발광 등)는 걸리지만 시간이 절반이다.
 * - 약화: 보스가 주는 피해가 단계마다 15% 줄어든다 (최대 45%).
 */
public final class BossEffects {
    private static final Set<Holder<Attribute>> MOVEMENT = Set.of(Attributes.MOVEMENT_SPEED, Attributes.FLYING_SPEED,
            Attributes.JUMP_STRENGTH, Attributes.GRAVITY, Attributes.MOVEMENT_EFFICIENCY, Attributes.WATER_MOVEMENT_EFFICIENCY,
            Attributes.STEP_HEIGHT);

    /** 백호(쇠)의 영역: 출혈. */
    public static final Set<ResourceKey<MobEffect>> METAL = Set.of(ModEffects.BLEEDING.getKey(), BleedingEvents.SCRAPFIRE_BLEEDING);

    private BossEffects() {
    }

    public static boolean canAffect(MobEffectInstance instance, Set<ResourceKey<MobEffect>> domain) {
        Holder<MobEffect> effect = instance.getEffect();
        if (effect.value().getCategory() == MobEffectCategory.BENEFICIAL || isMovement(effect, instance.getAmplifier())) {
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
                || effect.is(ModEffects.PARALYSIS.getKey()) || effect.is(ModEffects.STUN.getKey())) {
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
                float cut = Math.min(0.45f, 0.15f * (weakness.getAmplifier() + 1));
                event.setAmount(event.getAmount() * (1.0f - cut));
            }
        }
    }
}
