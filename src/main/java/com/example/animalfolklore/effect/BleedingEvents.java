package com.example.animalfolklore.effect;

import com.example.animalfolklore.registry.ModEffects;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

/**
 * 출혈은 하나로 친다.
 * - Scrapfire 출혈탄(scrapfire:bleeding)이 걸리려 하면 막고, 같은 시간·단계의 동물설화 출혈로 대신 건다.
 *   (Scrapfire 클래스를 쓰지 않고 ID로만 알아본다. Scrapfire가 없으면 아무 일도 없다.)
 *   그래서 아이콘은 하나, 같은 효과를 다시 맞으면 시간만 다시 채워지고(겹쳐 쌓이지 않음), 칼바람 막이도 똑같이 듣는다.
 * - 플레이어가 건 출혈은 주인을 기록해 그 플레이어의 피해로 친다. 다른 것이 다시 걸면 주인이 바뀐다.
 */
public final class BleedingEvents {
    public static final ResourceKey<MobEffect> SCRAPFIRE_BLEEDING =
            ResourceKey.create(Registries.MOB_EFFECT, Identifier.fromNamespaceAndPath("scrapfire", "bleeding"));

    private BleedingEvents() {
    }

    public static void onApplicable(MobEffectEvent.Applicable event) {
        LivingEntity entity = event.getEntity();
        MobEffectInstance in = event.getEffectInstance();
        if (entity.level().isClientSide() || in == null || !in.getEffect().is(SCRAPFIRE_BLEEDING)) {
            return;
        }
        event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        // 신수처럼 상태 효과를 받지 않는 대상은 여기서도 걸리지 않는다 (addEffect가 다시 확인)
        entity.addEffect(new MobEffectInstance(ModEffects.BLEEDING, in.getDuration(), in.getAmplifier(),
                in.isAmbient(), in.isVisible(), in.showIcon()), event.getEffectSource());
    }

    public static void onAdded(MobEffectEvent.Added event) {
        MobEffectInstance in = event.getEffectInstance();
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide() || in == null || !in.getEffect().is(ModEffects.BLEEDING.getKey())) {
            return;
        }
        if (event.getEffectSource() instanceof Player player && player != entity) {
            entity.getPersistentData().putString(BleedingEffect.OWNER, player.getUUID().toString());
        } else {
            entity.getPersistentData().remove(BleedingEffect.OWNER);
        }
    }

    public static void onExpired(MobEffectEvent.Expired event) {
        MobEffectInstance in = event.getEffectInstance();
        if (in != null && in.getEffect().is(ModEffects.BLEEDING.getKey())) {
            event.getEntity().getPersistentData().remove(BleedingEffect.OWNER);
        }
    }

    public static void onRemove(MobEffectEvent.Remove event) {
        if (event.getEffect() != null && event.getEffect().is(ModEffects.BLEEDING.getKey())) {
            event.getEntity().getPersistentData().remove(BleedingEffect.OWNER);
        }
    }
}
