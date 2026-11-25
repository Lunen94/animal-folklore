package com.example.animalfolklore.ghoul;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import com.example.animalfolklore.registry.ModSounds;
import java.util.List;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** 구울 (아랍 설화의 사막 식시귀): 몹·재료·소리. 어디에 나올지는 data/animalfolklore/neoforge/biome_modifier/add_ghoul_spawns.json. */
public final class GhoulRegistry {
    private GhoulRegistry() {}

    /** 하이에나 모습(기본) 0.8 x 1.1. 정체를 드러내면 GhoulEntity.GHOUL_SIZE (0.95 x 1.65). */
    public static final DeferredHolder<EntityType<?>, EntityType<GhoulEntity>> GHOUL =
            ModEntities.ENTITY_TYPES.registerEntityType("ghoul", GhoulEntity::new, MobCategory.MONSTER,
                    b -> b.sized(0.8f, 1.1f).eyeHeight(0.85f).clientTrackingRange(10));

    // ---- 소리 ----
    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return ModSounds.SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(AnimalFolklore.id(name)));
    }
    public static final DeferredHolder<SoundEvent, SoundEvent> LAUGH = sound("entity.ghoul.laugh");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHRIEK = sound("entity.ghoul.shriek");
    public static final DeferredHolder<SoundEvent, SoundEvent> GROWL = sound("entity.ghoul.growl");

    // ---- 아이템 ----
    /** 구울의 얼룩 가죽: 구울이 떨군다 (일반급 재료). */
    public static final DeferredItem<TooltipItem> GHOUL_HIDE = ModItems.ITEMS.registerItem("ghoul_hide", p -> new TooltipItem(p, "ghoul_hide", 1));
    public static final DeferredItem<SpawnEggItem> GHOUL_SPAWN_EGG =
            ModItems.ITEMS.registerItem("ghoul_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(GHOUL.get())));

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(GHOUL_SPAWN_EGG, GHOUL_HIDE);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(GhoulRegistry::attributes);
        modBus.addListener(GhoulRegistry::spawnPlacements);
        modBus.addListener(GhoulRegistry::vanillaTabs);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(GHOUL.get(), GhoulEntity.createAttributes().build());
    }

    /** 보통 몬스터 규칙: 땅 위, 어두울 때 (사막의 밤). */
    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(GHOUL.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(GHOUL_SPAWN_EGG);
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(GHOUL_HIDE);
        }
    }
}
