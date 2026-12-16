package com.example.animalfolklore.legend;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import com.example.animalfolklore.registry.ModSounds;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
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
 * 세계의 엘리트 요괴 6종: 누에(일본) · 아난시(가나) · 켈피(스코틀랜드) · 트롤(북유럽) · 늑대인간(유럽) · 닌겐(남극 바다).
 * 자연 등장은 EliteEncounters (엘리트처럼 플레이어 곁에 하루 두 마리쯤, 초보 보호).
 */
public final class LegendRegistry {
    private LegendRegistry() {}

    public static final DeferredHolder<EntityType<?>, EntityType<NueEntity>> NUE =
            ModEntities.ENTITY_TYPES.registerEntityType("nue", NueEntity::new, MobCategory.MONSTER,
                    b -> b.sized(1.2f, 1.2f).eyeHeight(0.9f).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<AnansiEntity>> ANANSI =
            ModEntities.ENTITY_TYPES.registerEntityType("anansi", AnansiEntity::new, MobCategory.MONSTER,
                    b -> b.sized(1.6f, 1.1f).eyeHeight(0.9f).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<KelpieEntity>> KELPIE =
            ModEntities.ENTITY_TYPES.registerEntityType("kelpie", KelpieEntity::new, MobCategory.MONSTER,
                    b -> b.sized(1.4f, 1.6f).eyeHeight(1.5f).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<TrollEntity>> TROLL =
            ModEntities.ENTITY_TYPES.registerEntityType("troll", TrollEntity::new, MobCategory.MONSTER,
                    b -> b.sized(1.4f, 3.2f).eyeHeight(2.7f).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<WerewolfEntity>> WEREWOLF =
            ModEntities.ENTITY_TYPES.registerEntityType("werewolf", WerewolfEntity::new, MobCategory.MONSTER,
                    b -> b.sized(0.8f, 2.3f).eyeHeight(2.0f).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<NingenEntity>> NINGEN =
            ModEntities.ENTITY_TYPES.registerEntityType("ningen", NingenEntity::new, MobCategory.MONSTER,
                    b -> b.sized(2.0f, 5.0f).eyeHeight(4.2f).clientTrackingRange(12));

    public static final DeferredHolder<EntityType<?>, EntityType<TrollBoulder>> TROLL_BOULDER =
            ModEntities.ENTITY_TYPES.registerEntityType("troll_boulder", TrollBoulder::new, MobCategory.MISC,
                    b -> b.sized(0.6f, 0.6f).clientTrackingRange(6).updateInterval(5));
    public static final DeferredHolder<EntityType<?>, EntityType<AnansiWeb>> ANANSI_WEB =
            ModEntities.ENTITY_TYPES.registerEntityType("anansi_web", AnansiWeb::new, MobCategory.MISC,
                    b -> b.sized(0.4f, 0.4f).clientTrackingRange(6).updateInterval(5));

    /** 늑대인간이 두 배로 다치는 무기 (은이 없어서 금 연장, 데이터팩으로 바꿀 수 있음). */
    public static final TagKey<Item> WEREWOLF_BANE = TagKey.create(Registries.ITEM, AnimalFolklore.id("werewolf_bane"));

    // ---- 소리 ----
    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return ModSounds.SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(AnimalFolklore.id(name)));
    }
    public static final DeferredHolder<SoundEvent, SoundEvent> NUE_CRY = sound("entity.nue.cry");
    public static final DeferredHolder<SoundEvent, SoundEvent> TROLL_ROAR = sound("entity.troll.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> WEREWOLF_HOWL = sound("entity.werewolf.howl");
    public static final DeferredHolder<SoundEvent, SoundEvent> NINGEN_CALL = sound("entity.ningen.call");

    // ---- 아이템 (엘리트 재료: 크로스 공정 금지) ----
    private static DeferredItem<TooltipItem> material(String id, int lines) {
        return ModItems.ITEMS.registerItem(id, p -> new TooltipItem(p, id, lines), p -> p.rarity(Rarity.UNCOMMON));
    }
    public static final DeferredItem<TooltipItem> NUE_SCALE = material("nue_snake_scale", 1);
    public static final DeferredItem<TooltipItem> ANANSI_SILK = material("anansi_story_silk", 1);
    /** 켈피의 굴레: 들고 켈피를 우클릭하면 길들인다. */
    public static final DeferredItem<TooltipItem> KELPIE_BRIDLE = material("kelpie_bridle", 2);
    public static final DeferredItem<TooltipItem> TROLL_TUSK = material("troll_tusk", 1);
    public static final DeferredItem<TooltipItem> WEREWOLF_PELT = material("werewolf_pelt", 1);
    /** 닌겐의 얼음 살점 (ID는 옛 얼음 살갗 그대로): 허기 1.5칸, 1분간 냉기 저항 I(냉기 피해 -10%) · 수중 호흡 I. */
    public static final DeferredItem<TooltipItem> NINGEN_SKIN = ModItems.ITEMS.registerItem("ningen_ice_skin", p -> new TooltipItem(p, "ningen_ice_skin", 2),
            p -> p.rarity(Rarity.UNCOMMON).food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(3).saturationModifier(0.4f).build(),
                    net.minecraft.world.item.component.Consumables.defaultFood().onConsume(new net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect(java.util.List.of(
                            new net.minecraft.world.effect.MobEffectInstance(com.example.animalfolklore.craft.CraftRegistry.COLD_RESISTANCE, 1200, 0),
                            new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WATER_BREATHING, 1200, 0)))).build()));

    private static DeferredItem<SpawnEggItem> egg(String id, java.util.function.Supplier<? extends EntityType<? extends Mob>> type) {
        return ModItems.ITEMS.registerItem(id + "_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(type.get())));
    }
    public static final DeferredItem<SpawnEggItem> NUE_EGG = egg("nue", NUE);
    public static final DeferredItem<SpawnEggItem> ANANSI_EGG = egg("anansi", ANANSI);
    public static final DeferredItem<SpawnEggItem> KELPIE_EGG = egg("kelpie", KELPIE);
    public static final DeferredItem<SpawnEggItem> TROLL_EGG = egg("troll", TROLL);
    public static final DeferredItem<SpawnEggItem> WEREWOLF_EGG = egg("werewolf", WEREWOLF);
    public static final DeferredItem<SpawnEggItem> NINGEN_EGG = egg("ningen", NINGEN);

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(NUE_EGG, ANANSI_EGG, KELPIE_EGG, TROLL_EGG, WEREWOLF_EGG, NINGEN_EGG,
                NUE_SCALE, ANANSI_SILK, KELPIE_BRIDLE, TROLL_TUSK, WEREWOLF_PELT, NINGEN_SKIN);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(LegendRegistry::attributes);
        modBus.addListener(LegendRegistry::spawnPlacements);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(NUE.get(), NueEntity.createAttributes().build());
        event.put(ANANSI.get(), AnansiEntity.createAttributes().build());
        event.put(KELPIE.get(), KelpieEntity.createAttributes().build());
        event.put(TROLL.get(), TrollEntity.createAttributes().build());
        event.put(WEREWOLF.get(), WerewolfEntity.createAttributes().build());
        event.put(NINGEN.get(), NingenEntity.createAttributes().build());
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        for (var t : List.of(ANANSI, KELPIE, TROLL, WEREWOLF)) {
            event.register(t.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Monster::checkAnyLightMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        }
        event.register(NUE.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkAnyLightMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(NINGEN.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                Monster::checkAnyLightMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            for (var e : List.of(NUE_EGG, ANANSI_EGG, KELPIE_EGG, TROLL_EGG, WEREWOLF_EGG, NINGEN_EGG)) event.accept(e);
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            for (var e : List.of(NUE_SCALE, ANANSI_SILK, TROLL_TUSK, WEREWOLF_PELT, NINGEN_SKIN)) event.accept(e);
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(KELPIE_BRIDLE);
        }
    }

    /** 낮인가. */
    public static boolean isDay(net.minecraft.world.level.Level level) {
        return (level.getDayTime() % 24000L) < 12500L;
    }

    /** 보름달 밤인가 (달 모양 0). */
    public static boolean fullMoon(net.minecraft.world.level.Level level) {
        return (level.getDayTime() / 24000L) % 8L == 0L && !isDay(level);
    }
}
