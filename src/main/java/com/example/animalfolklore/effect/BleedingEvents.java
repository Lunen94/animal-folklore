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
 * - 간단한 총기모드 출혈탄(simplegunmod:bleeding, 0.23.1까지 scrapfire:bleeding)이 걸리려 하면 막고, 같은 시간·단계의 동물설화 출혈로 대신 건다.
 *   (Scrapfire 클래스를 쓰지 않고 ID로만 알아본다. Scrapfire가 없으면 아무 일도 없다.)
 *   그래서 아이콘은 하나, 다시 맞으면 한 겹 더 쌓이고(최대 3겹) 시간이 다시 채워지며, 칼바람 막이도 똑같이 듣는다.
 * - 플레이어가 건 출혈은 주인을 기록해 그 플레이어의 피해로 친다. 다른 것이 다시 걸면 주인이 바뀐다.
 */
public final class BleedingEvents {
    public static final ResourceKey<MobEffect> SCRAPFIRE_BLEEDING =
            ResourceKey.create(Registries.MOB_EFFECT, Identifier.fromNamespaceAndPath("scrapfire", "bleeding"));
    /** 간단한 총기모드 0.24.0부터의 출혈 ID (모드 ID가 scrapfire → simplegunmod). */
    public static final ResourceKey<MobEffect> SIMPLEGUNMOD_BLEEDING =
            ResourceKey.create(Registries.MOB_EFFECT, Identifier.fromNamespaceAndPath("simplegunmod", "bleeding"));

    private BleedingEvents() {
    }

    /** 우리가 직접 거는 중인지 (다시 가로채지 않게). */
    private static final ThreadLocal<Boolean> APPLYING = ThreadLocal.withInitial(() -> false);

    /**
     * 효과를 거는 길이 어디든(Scrapfire 탄, 명령어, 다른 모드가 ID로 거는 것) 같은 규칙으로 쌓이게 한다.
     * - simplegunmod:bleeding, scrapfire:bleeding, animalfolklore:bleeding → 출혈 한 겹 (최대 3겹, 시간 다시 채움)
     * - animalfolklore:paralysis → 마비 한 겹 (5겹이면 기절)
     */
    public static void onApplicable(MobEffectEvent.Applicable event) {
        LivingEntity entity = event.getEntity();
        MobEffectInstance in = event.getEffectInstance();
        if (APPLYING.get() || !(entity.level() instanceof net.minecraft.server.level.ServerLevel level) || in == null) {
            return;
        }
        boolean bleeding = in.getEffect().is(SIMPLEGUNMOD_BLEEDING) || in.getEffect().is(SCRAPFIRE_BLEEDING)
                || in.getEffect().is(ModEffects.BLEEDING.getKey());
        boolean paralysis = in.getEffect().is(ModEffects.PARALYSIS.getKey());
        if (!bleeding && !paralysis) {
            return;
        }
        event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        APPLYING.set(true);
        try {
            // 신수처럼 상태 효과를 받지 않는 대상은 여기서도 걸리지 않는다 (addEffect가 다시 확인)
            if (bleeding) {
                BleedingEffect.apply(entity, in.getDuration(), event.getEffectSource());
            } else if (entity.canBeAffected(in) && !com.example.animalfolklore.craft.SkyEvents.resistsParalysis(entity)) {   // 번개구슬 목걸이: 60% 버팀
                ParalysisEffect.addStack(level, entity);
            }
        } finally {
            APPLYING.set(false);
        }
    }

    /** 지금 우리 코드가 직접 거는 중인가 (실제로 효과가 붙는 순간). */
    public static boolean isDirect() {
        return APPLYING.get();
    }

    /** 우리 코드가 직접 거는 효과 (가로채지 않는다). */
    public static void applyDirect(Runnable action) {
        boolean was = APPLYING.get();
        APPLYING.set(true);
        try {
            action.run();
        } finally {
            APPLYING.set(was);
        }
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
