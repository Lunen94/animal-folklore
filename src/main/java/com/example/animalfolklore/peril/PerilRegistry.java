package com.example.animalfolklore.peril;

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
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 독립 중간보스: 사흉(혼돈·궁기·도올·도철, 중국 『좌전』·『산해경』) · 훔바바(메소포타미아 『길가메시 서사시』) · 가루다(인도·동남아).
 * 사방신에 딸리지 않고, 저마다의 지역에 마인크래프트 하루 한 번쯤 나타난다 (EliteEncounters).
 */
public final class PerilRegistry {
    private PerilRegistry() {}

    public static final DeferredHolder<EntityType<?>, EntityType<HundunEntity>> HUNDUN =
            ModEntities.ENTITY_TYPES.registerEntityType("hundun", HundunEntity::new, MobCategory.MONSTER,
                    b -> b.sized(2.6f, 2.4f).eyeHeight(1.6f).clientTrackingRange(12));
    public static final DeferredHolder<EntityType<?>, EntityType<QiongqiEntity>> QIONGQI =
            ModEntities.ENTITY_TYPES.registerEntityType("qiongqi", QiongqiEntity::new, MobCategory.MONSTER,
                    b -> b.sized(2.4f, 2.2f).eyeHeight(1.8f).clientTrackingRange(12));
    public static final DeferredHolder<EntityType<?>, EntityType<TaowuEntity>> TAOWU =
            ModEntities.ENTITY_TYPES.registerEntityType("taowu", TaowuEntity::new, MobCategory.MONSTER,
                    b -> b.sized(2.4f, 2.4f).eyeHeight(2.0f).clientTrackingRange(12));
    public static final DeferredHolder<EntityType<?>, EntityType<TaotieEntity>> TAOTIE =
            ModEntities.ENTITY_TYPES.registerEntityType("taotie", TaotieEntity::new, MobCategory.MONSTER,
                    b -> b.sized(2.8f, 2.8f).eyeHeight(2.2f).clientTrackingRange(12));
    public static final DeferredHolder<EntityType<?>, EntityType<HumbabaEntity>> HUMBABA =
            ModEntities.ENTITY_TYPES.registerEntityType("humbaba", HumbabaEntity::new, MobCategory.MONSTER,
                    b -> b.sized(1.6f, 3.6f).eyeHeight(3.2f).clientTrackingRange(12));
    public static final DeferredHolder<EntityType<?>, EntityType<GarudaEntity>> GARUDA =
            ModEntities.ENTITY_TYPES.registerEntityType("garuda", GarudaEntity::new, MobCategory.MONSTER,
                    b -> b.sized(1.4f, 3.2f).eyeHeight(2.8f).fireImmune().clientTrackingRange(14));

    /** 순임금: 사흉을 부리는 사방신급 보스. 사흉의 봉인으로 불러낸다. */
    public static final DeferredHolder<EntityType<?>, EntityType<ShunEntity>> SHUN =
            ModEntities.ENTITY_TYPES.registerEntityType("shun", ShunEntity::new, MobCategory.MONSTER,
                    b -> b.sized(1.4f, 4.2f).eyeHeight(3.8f).clientTrackingRange(16));

    /** 가루다가 세 배로 다치게 하는 뱀·용 무리 (나가의 천적). */
    public static final TagKey<EntityType<?>> SERPENTS = TagKey.create(Registries.ENTITY_TYPE, AnimalFolklore.id("serpents"));

    // ---- 소리 ----
    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return ModSounds.SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(AnimalFolklore.id(name)));
    }
    public static final DeferredHolder<SoundEvent, SoundEvent> HUNDUN_SONG = sound("entity.hundun.song");
    public static final DeferredHolder<SoundEvent, SoundEvent> PERIL_ROAR = sound("entity.peril.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> TAOTIE_GULP = sound("entity.taotie.gulp");
    public static final DeferredHolder<SoundEvent, SoundEvent> HUMBABA_ROAR = sound("entity.humbaba.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> GARUDA_CRY = sound("entity.garuda.cry");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHUN_SONG = sound("entity.shun.song");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHUN_GONG = sound("entity.shun.gong");

    // ---- 중간보스 재료 ----
    private static DeferredItem<TooltipItem> core(String id) {
        return ModItems.ITEMS.registerItem(id, p -> new TooltipItem(p, id, 1), p -> p.rarity(Rarity.RARE));
    }
    public static final DeferredItem<TooltipItem> HUNDUN_HEART = core("hundun_heart");
    public static final DeferredItem<TooltipItem> QIONGQI_WING = core("qiongqi_wing");
    public static final DeferredItem<TooltipItem> TAOWU_TUSK = core("taowu_tusk");
    public static final DeferredItem<TooltipItem> TAOTIE_HORN = core("taotie_horn");
    public static final DeferredItem<TooltipItem> HUMBABA_AURA = core("humbaba_aura");
    public static final DeferredItem<TooltipItem> GARUDA_FEATHER = core("garuda_feather");
    /** 사흉의 봉인 (사흉 재료 넷 + 금 블록 넷 + 다이아몬드 블록) → 순임금을 불러낸다. */
    public static final DeferredItem<FourPerilsSealItem> FOUR_PERILS_SEAL =
            ModItems.ITEMS.registerItem("four_perils_seal", FourPerilsSealItem::new, p -> p.rarity(Rarity.EPIC).stacksTo(1));
    /** 순임금의 진기 (사방신급 재료, 아직 쓰는 곳 없음). */
    public static final DeferredItem<TooltipItem> SHUN_ESSENCE =
            ModItems.ITEMS.registerItem("shun_essence", p -> new TooltipItem(p, "shun_essence", 1), p -> p.rarity(Rarity.EPIC));

    private static DeferredItem<SpawnEggItem> egg(String id, java.util.function.Supplier<? extends EntityType<? extends Mob>> type) {
        return ModItems.ITEMS.registerItem(id + "_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(type.get())));
    }
    public static final DeferredItem<SpawnEggItem> HUNDUN_EGG = egg("hundun", HUNDUN);
    public static final DeferredItem<SpawnEggItem> QIONGQI_EGG = egg("qiongqi", QIONGQI);
    public static final DeferredItem<SpawnEggItem> TAOWU_EGG = egg("taowu", TAOWU);
    public static final DeferredItem<SpawnEggItem> TAOTIE_EGG = egg("taotie", TAOTIE);
    public static final DeferredItem<SpawnEggItem> HUMBABA_EGG = egg("humbaba", HUMBABA);
    public static final DeferredItem<SpawnEggItem> GARUDA_EGG = egg("garuda", GARUDA);
    public static final DeferredItem<SpawnEggItem> SHUN_EGG = egg("shun", SHUN);

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(HUNDUN_EGG, QIONGQI_EGG, TAOWU_EGG, TAOTIE_EGG, HUMBABA_EGG, GARUDA_EGG, SHUN_EGG,
                HUNDUN_HEART, QIONGQI_WING, TAOWU_TUSK, TAOTIE_HORN, HUMBABA_AURA, GARUDA_FEATHER, FOUR_PERILS_SEAL, SHUN_ESSENCE);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(PerilRegistry::attributes);
        modBus.addListener(PerilRegistry::spawnPlacements);
        modBus.addListener(PerilRegistry::vanillaTabs);
        NeoForge.EVENT_BUS.addListener(HumbabaEntity::onLogBroken);
        NeoForge.EVENT_BUS.addListener(ShunEntity::onDrops);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(HUNDUN.get(), HundunEntity.createAttributes().build());
        event.put(QIONGQI.get(), QiongqiEntity.createAttributes().build());
        event.put(TAOWU.get(), TaowuEntity.createAttributes().build());
        event.put(TAOTIE.get(), TaotieEntity.createAttributes().build());
        event.put(HUMBABA.get(), HumbabaEntity.createAttributes().build());
        event.put(GARUDA.get(), GarudaEntity.createAttributes().build());
        event.put(SHUN.get(), ShunEntity.createAttributes().build());
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        for (var t : List.of(HUNDUN, QIONGQI, TAOWU, TAOTIE, HUMBABA, GARUDA)) {
            event.register(t.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Monster::checkAnyLightMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        }
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            for (var e : List.of(HUNDUN_EGG, QIONGQI_EGG, TAOWU_EGG, TAOTIE_EGG, HUMBABA_EGG, GARUDA_EGG, SHUN_EGG)) event.accept(e);
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            for (var e : List.of(HUNDUN_HEART, QIONGQI_WING, TAOWU_TUSK, TAOTIE_HORN, HUMBABA_AURA, GARUDA_FEATHER, FOUR_PERILS_SEAL, SHUN_ESSENCE)) event.accept(e);
        }
    }

    public static boolean isDay(net.minecraft.world.level.Level level) {
        return (level.getDayTime() % 24000L) < 12500L;
    }
}
