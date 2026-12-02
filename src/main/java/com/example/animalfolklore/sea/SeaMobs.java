package com.example.animalfolklore.sea;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import com.example.animalfolklore.registry.ModSounds;
import com.example.animalfolklore.registry.ModStructures;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** 바다 설화 몹: 부 다리야·세이렌(일반급), 인어(중립, 인어 섬), 핀코야(우호), 우미보즈(엘리트). */
public final class SeaMobs {
    private SeaMobs() {}

    // ---- 몹 ----
    public static final DeferredHolder<EntityType<?>, EntityType<BuDaryaEntity>> BU_DARYA =
            ModEntities.ENTITY_TYPES.registerEntityType("bu_darya", BuDaryaEntity::new, MobCategory.MONSTER,
                    b -> b.sized(0.7f, 1.9f).eyeHeight(1.65f).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<SirenEntity>> SIREN =
            ModEntities.ENTITY_TYPES.registerEntityType("siren", SirenEntity::new, MobCategory.MONSTER,
                    b -> b.sized(0.7f, 1.7f).eyeHeight(1.5f).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<MermaidEntity>> MERMAID =
            ModEntities.ENTITY_TYPES.registerEntityType("mermaid", MermaidEntity::new, MobCategory.WATER_CREATURE,
                    b -> b.sized(0.7f, 1.7f).eyeHeight(1.5f).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<PincoyaEntity>> PINCOYA =
            ModEntities.ENTITY_TYPES.registerEntityType("pincoya", PincoyaEntity::new, MobCategory.MISC,
                    b -> b.sized(0.6f, 1.85f).eyeHeight(1.6f).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<UmibozuEntity>> UMIBOZU =
            ModEntities.ENTITY_TYPES.registerEntityType("umibozu", UmibozuEntity::new, MobCategory.MONSTER,
                    b -> b.sized(3.0f, 7.2f).eyeHeight(5.9f).clientTrackingRange(12).updateInterval(1));

    // ---- 소리 ----
    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return ModSounds.SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(AnimalFolklore.id(name)));
    }
    public static final DeferredHolder<SoundEvent, SoundEvent> BU_DARYA_WAIL = sound("entity.bu_darya.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> SIREN_SONG = sound("entity.siren.song");
    public static final DeferredHolder<SoundEvent, SoundEvent> SIREN_SHRIEK = sound("entity.siren.shriek");
    public static final DeferredHolder<SoundEvent, SoundEvent> MERMAID_HUM = sound("entity.mermaid.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> UMIBOZU_RUMBLE = sound("entity.umibozu.ambient");

    // ---- 아이템 ----
    /** 검은 진주: 부 다리야가 떨군다 (일반급 재료). */
    public static final DeferredItem<TooltipItem> BLACK_PEARL = ModItems.ITEMS.registerItem("black_pearl", p -> new TooltipItem(p, "black_pearl", 1));
    /** 세이렌의 비늘: 세이렌이 떨군다 (일반급 재료). */
    public static final DeferredItem<TooltipItem> SIREN_SCALE = ModItems.ITEMS.registerItem("siren_scale", p -> new TooltipItem(p, "siren_scale", 1));
    /** 인어의 비늘: 인어를 죽이면 나온다 (바다의 원한을 받는다). */
    public static final DeferredItem<TooltipItem> MERMAID_SCALE = ModItems.ITEMS.registerItem("mermaid_scale", p -> new TooltipItem(p, "mermaid_scale", 1));
    /** 인어의 눈물: 인어에게 물고기를 주면 가끔 받는 진주. */
    public static final DeferredItem<TooltipItem> MERMAID_TEAR = ModItems.ITEMS.registerItem("mermaid_tear", p -> new TooltipItem(p, "mermaid_tear", 1),
            p -> p.rarity(Rarity.UNCOMMON));
    /** 우미보즈의 먹물: 우미보즈를 쓰러뜨리면 나온다 (엘리트 재료). */
    public static final DeferredItem<TooltipItem> UMIBOZU_INK = ModItems.ITEMS.registerItem("umibozu_ink", p -> new TooltipItem(p, "umibozu_ink", 1),
            p -> p.rarity(Rarity.RARE));
    /** 바닥이 뚫린 양동이: 우미보즈에게 건네면 싸우지 않고 넘어간다. 양동이 + 부싯돌. */
    public static final DeferredItem<TooltipItem> LEAKY_BUCKET = ModItems.ITEMS.registerItem("leaky_bucket", p -> new TooltipItem(p, "leaky_bucket", 2),
            p -> p.stacksTo(16));

    public static final DeferredItem<SpawnEggItem> BU_DARYA_EGG = ModItems.ITEMS.registerItem("bu_darya_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(BU_DARYA.get())));
    public static final DeferredItem<SpawnEggItem> SIREN_EGG = ModItems.ITEMS.registerItem("siren_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(SIREN.get())));
    public static final DeferredItem<SpawnEggItem> MERMAID_EGG = ModItems.ITEMS.registerItem("mermaid_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(MERMAID.get())));
    public static final DeferredItem<SpawnEggItem> PINCOYA_EGG = ModItems.ITEMS.registerItem("pincoya_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(PINCOYA.get())));
    public static final DeferredItem<SpawnEggItem> UMIBOZU_EGG = ModItems.ITEMS.registerItem("umibozu_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(UMIBOZU.get())));

    // ---- 인어 섬 ----
    public static final DeferredHolder<StructureType<?>, StructureType<MermaidIsleStructure>> MERMAID_ISLE =
            ModStructures.STRUCTURE_TYPES.register("mermaid_isle", () -> () -> MermaidIsleStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> MERMAID_ISLE_PIECE =
            ModStructures.PIECE_TYPES.register("mermaid_isle", () -> (StructurePieceType.ContextlessType) MermaidIslePiece::new);

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(BU_DARYA_EGG, SIREN_EGG, MERMAID_EGG, PINCOYA_EGG, UMIBOZU_EGG,
                BLACK_PEARL, SIREN_SCALE, MERMAID_SCALE, MERMAID_TEAR, UMIBOZU_INK, LEAKY_BUCKET);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(SeaMobs::attributes);
        modBus.addListener(SeaMobs::spawnPlacements);
        modBus.addListener(SeaMobs::vanillaTabs);
        NeoForge.EVENT_BUS.addListener(PincoyaEntity::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(PincoyaFarmingCompat::onFished);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(BU_DARYA.get(), BuDaryaEntity.createAttributes().build());
        event.put(SIREN.get(), SirenEntity.createAttributes().build());
        event.put(MERMAID.get(), MermaidEntity.createAttributes().build());
        event.put(PINCOYA.get(), PincoyaEntity.createAttributes().build());
        event.put(UMIBOZU.get(), UmibozuEntity.createAttributes().build());
    }

    private static boolean mermaidRule(EntityType<MermaidEntity> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return level.getFluidState(pos).is(FluidTags.WATER) && pos.getY() >= level.getSeaLevel() - 8;
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(BU_DARYA.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                BuDaryaEntity::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(SIREN.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                SirenEntity::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(MERMAID.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                SeaMobs::mermaidRule, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(UMIBOZU.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(BU_DARYA_EGG); event.accept(SIREN_EGG); event.accept(MERMAID_EGG); event.accept(PINCOYA_EGG); event.accept(UMIBOZU_EGG);
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(BLACK_PEARL); event.accept(SIREN_SCALE); event.accept(MERMAID_SCALE); event.accept(MERMAID_TEAR); event.accept(UMIBOZU_INK);
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(LEAKY_BUCKET);
        }
    }
}
