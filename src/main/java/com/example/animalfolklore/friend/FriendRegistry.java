package com.example.animalfolklore.friend;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.registry.ModEffects;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import com.example.animalfolklore.registry.ModSounds;
import java.util.List;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** 우호 신수: 시무르그(페르시아, 치유의 깃털) · 아세나(튀르크, 늑대의 축복). */
public final class FriendRegistry {
    private FriendRegistry() {}

    public static final DeferredHolder<EntityType<?>, EntityType<SimurghEntity>> SIMURGH =
            ModEntities.ENTITY_TYPES.registerEntityType("simurgh", SimurghEntity::new, MobCategory.CREATURE,
                    b -> b.sized(1.6f, 1.4f).eyeHeight(1.2f).clientTrackingRange(12));
    public static final DeferredHolder<EntityType<?>, EntityType<AsenaEntity>> ASENA =
            ModEntities.ENTITY_TYPES.registerEntityType("asena", AsenaEntity::new, MobCategory.CREATURE,
                    b -> b.sized(1.0f, 1.2f).eyeHeight(1.0f).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<SimurghTotem>> SIMURGH_TOTEM =
            ModEntities.ENTITY_TYPES.registerEntityType("simurgh_totem", SimurghTotem::new, MobCategory.MISC,
                    b -> b.sized(0.6f, 1.8f).eyeHeight(1.5f).clientTrackingRange(10).fireImmune());

    /** 아세나의 축복: 근접으로 때릴 때 25% 확률로 피해 1.5배 (늑대가 컹컹 짖음). */
    public static final DeferredHolder<net.minecraft.world.effect.MobEffect, AsenaBlessingEffect> ASENA_BLESSING =
            ModEffects.EFFECTS.register("asena_blessing", AsenaBlessingEffect::new);

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return ModSounds.SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(AnimalFolklore.id(name)));
    }
    public static final DeferredHolder<SoundEvent, SoundEvent> SIMURGH_CALL = sound("entity.simurgh.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> ASENA_HOWL = sound("entity.asena.howl");
    public static final DeferredHolder<SoundEvent, SoundEvent> ASENA_BARK = sound("entity.asena.bark");
    public static final DeferredHolder<SoundEvent, SoundEvent> TOTEM_CHIME = sound("entity.simurgh_totem.chime");

    public static final DeferredItem<SimurghFeatherItem> SIMURGH_FEATHER =
            ModItems.ITEMS.registerItem("simurgh_feather", SimurghFeatherItem::new, p -> p.rarity(Rarity.RARE).stacksTo(16));

    private static DeferredItem<SpawnEggItem> egg(String id, java.util.function.Supplier<? extends EntityType<? extends Mob>> type) {
        return ModItems.ITEMS.registerItem(id + "_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(type.get())));
    }
    public static final DeferredItem<SpawnEggItem> SIMURGH_EGG = egg("simurgh", SIMURGH);
    public static final DeferredItem<SpawnEggItem> ASENA_EGG = egg("asena", ASENA);

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(SIMURGH_EGG, ASENA_EGG, SIMURGH_FEATHER);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(FriendRegistry::attributes);
        modBus.addListener(FriendRegistry::spawnPlacements);
        modBus.addListener(FriendRegistry::vanillaTabs);
        NeoForge.EVENT_BUS.addListener(AsenaBlessingEffect::onIncomingDamage);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(SIMURGH.get(), SimurghEntity.createAttributes().build());
        event.put(ASENA.get(), AsenaEntity.createAttributes().build());
        event.put(SIMURGH_TOTEM.get(), SimurghTotem.createAttributes().build());
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(SIMURGH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ASENA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(SIMURGH_EGG);
            event.accept(ASENA_EGG);
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(SIMURGH_FEATHER);
        }
    }
}
