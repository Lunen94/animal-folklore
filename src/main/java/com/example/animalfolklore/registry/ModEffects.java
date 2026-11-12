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

    /** 출혈: 1초마다 피해 1 (방어 무시). 바늘 철퇴로 맞으면 3초. */
    public static final DeferredHolder<MobEffect, BleedingEffect> BLEEDING = EFFECTS.register("bleeding", BleedingEffect::new);

    private ModEffects() {}

    public static MobEffectInstance bleeding(int ticks) {
        return new MobEffectInstance(BLEEDING, ticks, 0);
    }

    public static void register(IEventBus modEventBus) {
        EFFECTS.register(modEventBus);
    }
}
