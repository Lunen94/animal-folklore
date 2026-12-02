package com.example.animalfolklore.registry;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.effect.BleedingEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 상태 효과. */
public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, AnimalFolklore.MODID);

    /** 출혈: 1초마다 겹 수만큼 피해 (방어 무시, 최대 3겹). 거는 곳은 BleedingEffect.apply. */
    public static final DeferredHolder<MobEffect, BleedingEffect> BLEEDING = EFFECTS.register("bleeding", BleedingEffect::new);
    /** 아홉 걸음의 맹독 (요르문간드). */
    public static final DeferredHolder<MobEffect, com.example.animalfolklore.effect.NineStepsEffect> NINE_STEPS =
            EFFECTS.register("nine_steps", com.example.animalfolklore.effect.NineStepsEffect::new);
    /** 마비: 번개에 맞을 때마다 쌓인다. 다섯 겹이면 기절. */
    public static final DeferredHolder<MobEffect, com.example.animalfolklore.effect.ParalysisEffect> PARALYSIS =
            EFFECTS.register("paralysis", com.example.animalfolklore.effect.ParalysisEffect::new);
    /** 기절: 잠깐 동안 움직이지 못한다. */
    public static final DeferredHolder<MobEffect, com.example.animalfolklore.effect.StunEffect> STUN =
            EFFECTS.register("stun", com.example.animalfolklore.effect.StunEffect::new);

    /** 눈가림: 근접 공격이 30% 빗나감(사방신 15%), 몹은 추적 거리 ×0.25·원거리 흔들림, 플레이어는 실명. */
    public static final DeferredHolder<MobEffect, com.example.animalfolklore.effect.BlindfoldEffect> BLINDFOLD =
            EFFECTS.register("blindness", com.example.animalfolklore.effect.BlindfoldEffect::new);

    /** 속박: 덩굴·촉수·뱀 몸에 감겨 걷지도 뛰지도 못한다 (공격은 된다). */
    public static final DeferredHolder<MobEffect, com.example.animalfolklore.effect.BindingEffect> BINDING =
            EFFECTS.register("binding", com.example.animalfolklore.effect.BindingEffect::new);

    private ModEffects() {}

    public static MobEffectInstance bleeding(int ticks) {
        return new MobEffectInstance(BLEEDING, ticks, 0);
    }

    public static void register(IEventBus modEventBus) {
        EFFECTS.register(modEventBus);
    }
}
