package com.example.animalfolklore.standin;

import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** 대타 (시험용 허수아비 전사). */
public final class StandInRegistry {
    private StandInRegistry() {}

    public static final DeferredHolder<EntityType<?>, EntityType<StandInEntity>> STAND_IN =
            ModEntities.ENTITY_TYPES.registerEntityType("stand_in", StandInEntity::new, MobCategory.MISC,
                    b -> b.sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(10));

    public static final DeferredItem<SpawnEggItem> STAND_IN_EGG =
            ModItems.ITEMS.registerItem("stand_in_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(STAND_IN.get())));

    public static void init(IEventBus modBus) {
        modBus.addListener(StandInRegistry::attributes);
        modBus.addListener(StandInRegistry::tabs);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(STAND_IN.get(), StandInEntity.createAttributes().build());
    }

    private static void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) event.accept(STAND_IN_EGG);
    }
}
