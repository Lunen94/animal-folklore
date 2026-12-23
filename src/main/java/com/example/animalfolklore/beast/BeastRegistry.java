package com.example.animalfolklore.beast;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import com.example.animalfolklore.registry.ModSounds;
import java.util.List;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 전설의 괴수 (상급 엘리트 5종): 로크(아랍) · 모켈레음벰베(콩고) · 바실리스크(유럽) · 코카트리스(유럽) · 와이번(유럽).
 * 자연 등장은 EliteEncounters (상급 엘리트처럼 그 지역 플레이어 곁, 초보 보호).
 */
public final class BeastRegistry {
    private BeastRegistry() {}

    public static final DeferredHolder<EntityType<?>, EntityType<RocEntity>> ROC =
            ModEntities.ENTITY_TYPES.registerEntityType("roc", RocEntity::new, MobCategory.MONSTER,
                    b -> b.sized(3.0f, 2.0f).eyeHeight(1.4f).clientTrackingRange(14));
    public static final DeferredHolder<EntityType<?>, EntityType<MokeleEntity>> MOKELE_MBEMBE =
            ModEntities.ENTITY_TYPES.registerEntityType("mokele_mbembe", MokeleEntity::new, MobCategory.MONSTER,
                    b -> b.sized(2.6f, 3.6f).eyeHeight(3.3f).clientTrackingRange(12));
    public static final DeferredHolder<EntityType<?>, EntityType<BasiliskEntity>> BASILISK =
            ModEntities.ENTITY_TYPES.registerEntityType("basilisk", BasiliskEntity::new, MobCategory.MONSTER,
                    b -> b.sized(1.2f, 1.3f).eyeHeight(1.1f).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<CockatriceEntity>> COCKATRICE =
            ModEntities.ENTITY_TYPES.registerEntityType("cockatrice", CockatriceEntity::new, MobCategory.MONSTER,
                    b -> b.sized(1.2f, 2.0f).eyeHeight(1.8f).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<WyvernEntity>> WYVERN =
            ModEntities.ENTITY_TYPES.registerEntityType("wyvern", WyvernEntity::new, MobCategory.MONSTER,
                    b -> b.sized(2.4f, 2.4f).eyeHeight(1.9f).clientTrackingRange(14));

    // ---- 소리 ----
    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return ModSounds.SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(AnimalFolklore.id(name)));
    }
    public static final DeferredHolder<SoundEvent, SoundEvent> ROC_SCREECH = sound("entity.roc.screech");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOKELE_BELLOW = sound("entity.mokele_mbembe.bellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> BASILISK_HISS = sound("entity.basilisk.hiss");
    public static final DeferredHolder<SoundEvent, SoundEvent> COCKATRICE_SCREECH = sound("entity.cockatrice.screech");
    public static final DeferredHolder<SoundEvent, SoundEvent> WYVERN_ROAR = sound("entity.wyvern.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> WYVERN_HISS = sound("entity.wyvern.hiss");
    public static final DeferredHolder<SoundEvent, SoundEvent> WYVERN_HURT = sound("entity.wyvern.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> WYVERN_DEATH = sound("entity.wyvern.death");

    // ---- 아이템 (상급 엘리트 재료: 크로스 공정 금지) ----
    private static DeferredItem<TooltipItem> material(String id) {
        return ModItems.ITEMS.registerItem(id, p -> new TooltipItem(p, id, 1), p -> p.rarity(Rarity.UNCOMMON));
    }
    public static final DeferredItem<TooltipItem> ROC_FEATHER = material("roc_feather");
    public static final DeferredItem<TooltipItem> MOKELE_HIDE = material("mokele_mbembe_hide");
    public static final DeferredItem<TooltipItem> BASILISK_CREST = material("basilisk_crest");
    public static final DeferredItem<TooltipItem> COCKATRICE_COMB = material("cockatrice_comb");
    public static final DeferredItem<TooltipItem> WYVERN_SCALE = material("wyvern_scale");

    private static DeferredItem<SpawnEggItem> egg(String id, java.util.function.Supplier<? extends EntityType<? extends Mob>> type) {
        return ModItems.ITEMS.registerItem(id + "_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(type.get())));
    }
    public static final DeferredItem<SpawnEggItem> ROC_EGG = egg("roc", ROC);
    public static final DeferredItem<SpawnEggItem> MOKELE_EGG = egg("mokele_mbembe", MOKELE_MBEMBE);
    public static final DeferredItem<SpawnEggItem> BASILISK_EGG = egg("basilisk", BASILISK);
    public static final DeferredItem<SpawnEggItem> COCKATRICE_EGG = egg("cockatrice", COCKATRICE);
    public static final DeferredItem<SpawnEggItem> WYVERN_EGG = egg("wyvern", WYVERN);

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(ROC_EGG, MOKELE_EGG, BASILISK_EGG, COCKATRICE_EGG, WYVERN_EGG, ROC_FEATHER, MOKELE_HIDE, BASILISK_CREST, COCKATRICE_COMB, WYVERN_SCALE);
    }

    public static boolean isDay(net.minecraft.world.level.Level level) {
        return (level.getDayTime() % 24000L) < 12500L;
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(BeastRegistry::attributes);
        modBus.addListener(BeastRegistry::spawnPlacements);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(ROC.get(), RocEntity.createAttributes().build());
        event.put(MOKELE_MBEMBE.get(), MokeleEntity.createAttributes().build());
        event.put(BASILISK.get(), BasiliskEntity.createAttributes().build());
        event.put(COCKATRICE.get(), CockatriceEntity.createAttributes().build());
        event.put(WYVERN.get(), WyvernEntity.createAttributes().build());
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(ROC.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkAnyLightMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(MOKELE_MBEMBE.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkAnyLightMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        for (var t : List.of(BASILISK, COCKATRICE, WYVERN)) {
            event.register(t.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Monster::checkAnyLightMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        }
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            for (var e : List.of(ROC_EGG, MOKELE_EGG, BASILISK_EGG, COCKATRICE_EGG, WYVERN_EGG)) event.accept(e);
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            for (var e : List.of(ROC_FEATHER, MOKELE_HIDE, BASILISK_CREST, COCKATRICE_COMB, WYVERN_SCALE)) event.accept(e);
        }
    }
}
