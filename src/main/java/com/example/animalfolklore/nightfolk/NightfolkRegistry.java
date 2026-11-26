package com.example.animalfolklore.nightfolk;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import com.example.animalfolklore.registry.ModSounds;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 밤길의 요괴들 (일반급 6종): 그슨새(제주) · 누리카베(일본) · 달걀귀신(한국) · 포포바와(탄자니아) · 웬디고(북미) · 구미호(한국).
 * 어디에 나올지는 data/animalfolklore/neoforge/biome_modifier/add_*_spawns.json (tools/nightfolk_gen.py).
 */
public final class NightfolkRegistry {
    private NightfolkRegistry() {}

    public static final DeferredHolder<EntityType<?>, EntityType<GusnsaeEntity>> GUSNSAE =
            ModEntities.ENTITY_TYPES.registerEntityType("gusnsae", GusnsaeEntity::new, MobCategory.MONSTER,
                    b -> b.sized(0.8f, 1.7f).eyeHeight(1.4f).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<NurikabeEntity>> NURIKABE =
            ModEntities.ENTITY_TYPES.registerEntityType("nurikabe", NurikabeEntity::new, MobCategory.MONSTER,
                    b -> b.sized(2.0f, 2.6f).eyeHeight(2.0f).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<EggGhostEntity>> EGG_GHOST =
            ModEntities.ENTITY_TYPES.registerEntityType("egg_ghost", EggGhostEntity::new, MobCategory.MONSTER,
                    b -> b.sized(0.6f, 1.9f).eyeHeight(1.7f).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<PopobawaEntity>> POPOBAWA =
            ModEntities.ENTITY_TYPES.registerEntityType("popobawa", PopobawaEntity::new, MobCategory.MONSTER,
                    b -> b.sized(0.9f, 0.9f).eyeHeight(0.6f).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<WendigoEntity>> WENDIGO =
            ModEntities.ENTITY_TYPES.registerEntityType("wendigo", WendigoEntity::new, MobCategory.MONSTER,
                    b -> b.sized(0.8f, 2.5f).eyeHeight(2.2f).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<GumihoEntity>> GUMIHO =
            ModEntities.ENTITY_TYPES.registerEntityType("gumiho", GumihoEntity::new, MobCategory.MONSTER,
                    b -> b.sized(0.7f, 1.75f).eyeHeight(1.55f).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<GumihoCloneEntity>> GUMIHO_CLONE =
            ModEntities.ENTITY_TYPES.registerEntityType("gumiho_clone", GumihoCloneEntity::new, MobCategory.MONSTER,
                    b -> b.sized(0.7f, 1.75f).eyeHeight(1.55f).clientTrackingRange(10));

    // ---- 소리 ----
    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return ModSounds.SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(AnimalFolklore.id(name)));
    }
    public static final DeferredHolder<SoundEvent, SoundEvent> GUSNSAE_WHISPER = sound("entity.gusnsae.whisper");
    public static final DeferredHolder<SoundEvent, SoundEvent> NURIKABE_RUMBLE = sound("entity.nurikabe.rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> EGG_GHOST_SCREAM = sound("entity.egg_ghost.scream");
    public static final DeferredHolder<SoundEvent, SoundEvent> EGG_GHOST_WEEP = sound("entity.egg_ghost.weep");
    public static final DeferredHolder<SoundEvent, SoundEvent> POPOBAWA_SCREECH = sound("entity.popobawa.screech");
    public static final DeferredHolder<SoundEvent, SoundEvent> WENDIGO_CALL = sound("entity.wendigo.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUMIHO_LAUGH = sound("entity.gumiho.laugh");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUMIHO_CRY = sound("entity.gumiho.cry");

    // ---- 아이템 (모두 일반급 재료) ----
    private static DeferredItem<TooltipItem> material(String id) {
        return ModItems.ITEMS.registerItem(id, p -> new TooltipItem(p, id, 1));
    }
    public static final DeferredItem<TooltipItem> WET_STRAW = material("gusnsae_wet_straw");
    public static final DeferredItem<TooltipItem> PLASTER_SHARD = material("nurikabe_plaster");
    public static final DeferredItem<TooltipItem> GHOST_HAIR = material("egg_ghost_hair");
    public static final DeferredItem<TooltipItem> POPOBAWA_WING = material("popobawa_wing");
    public static final DeferredItem<TooltipItem> WENDIGO_ANTLER = material("wendigo_antler");
    public static final DeferredItem<TooltipItem> GUMIHO_BEAD = material("gumiho_bead");

    private static DeferredItem<SpawnEggItem> egg(String id, java.util.function.Supplier<? extends EntityType<? extends Mob>> type) {
        return ModItems.ITEMS.registerItem(id + "_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(type.get())));
    }
    public static final DeferredItem<SpawnEggItem> GUSNSAE_EGG = egg("gusnsae", GUSNSAE);
    public static final DeferredItem<SpawnEggItem> NURIKABE_EGG = egg("nurikabe", NURIKABE);
    public static final DeferredItem<SpawnEggItem> EGG_GHOST_EGG = egg("egg_ghost", EGG_GHOST);
    public static final DeferredItem<SpawnEggItem> POPOBAWA_EGG = egg("popobawa", POPOBAWA);
    public static final DeferredItem<SpawnEggItem> WENDIGO_EGG = egg("wendigo", WENDIGO);
    public static final DeferredItem<SpawnEggItem> GUMIHO_EGG = egg("gumiho", GUMIHO);

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(GUSNSAE_EGG, NURIKABE_EGG, EGG_GHOST_EGG, POPOBAWA_EGG, WENDIGO_EGG, GUMIHO_EGG,
                WET_STRAW, PLASTER_SHARD, GHOST_HAIR, POPOBAWA_WING, WENDIGO_ANTLER, GUMIHO_BEAD);
    }

    /** 낮인가 (해 뜬 뒤 ~ 해 지기 전). */
    public static boolean isDay(net.minecraft.world.level.Level level) {
        return (level.getDayTime() % 24000L) < 12500L;
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(NightfolkRegistry::attributes);
        modBus.addListener(NightfolkRegistry::spawnPlacements);
        modBus.addListener(NightfolkRegistry::vanillaTabs);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(GUSNSAE.get(), GusnsaeEntity.createAttributes().build());
        event.put(NURIKABE.get(), NurikabeEntity.createAttributes().build());
        event.put(EGG_GHOST.get(), EggGhostEntity.createAttributes().build());
        event.put(POPOBAWA.get(), PopobawaEntity.createAttributes().build());
        event.put(WENDIGO.get(), WendigoEntity.createAttributes().build());
        event.put(GUMIHO.get(), GumihoEntity.createAttributes().build());
        event.put(GUMIHO_CLONE.get(), GumihoCloneEntity.createAttributes().build());
    }

    /** 그슨새: 비 오는 곳에서만. */
    private static boolean inRain(EntityType<? extends Monster> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return (reason != EntitySpawnReason.NATURAL || level.getLevel().isRainingAt(pos.above()))
                && Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(GUSNSAE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                NightfolkRegistry::inRain, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(NURIKABE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(EGG_GHOST.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(POPOBAWA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(WENDIGO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(GUMIHO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            for (var e : List.of(GUSNSAE_EGG, NURIKABE_EGG, EGG_GHOST_EGG, POPOBAWA_EGG, WENDIGO_EGG, GUMIHO_EGG)) event.accept(e);
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            for (var e : List.of(WET_STRAW, PLASTER_SHARD, GHOST_HAIR, POPOBAWA_WING, WENDIGO_ANTLER, GUMIHO_BEAD)) event.accept(e);
        }
    }
}
