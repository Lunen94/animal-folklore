package com.example.animalfolklore.sea;

import com.example.animalfolklore.registry.ModBlocks;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

/**
 * 바다 먹거리: 헤엄치는 물고기·새우·가리비, 바닥의 키조개·전복, 날것과 구운 음식, 물고기 양동이.
 * 다른 레지스트리(ModEntities·ModItems·ModBlocks)의 DeferredRegister에 함께 등록한다.
 */
public final class SeaRegistry {
    private SeaRegistry() {}

    // ---- 몹 ----
    public static final DeferredHolder<EntityType<?>, EntityType<SeaFishEntity>> MACKEREL =
            ModEntities.ENTITY_TYPES.registerEntityType("mackerel", SeaFishEntity::new, MobCategory.WATER_AMBIENT,
                    b -> b.sized(0.5f, 0.3f).eyeHeight(0.15f).clientTrackingRange(4));
    public static final DeferredHolder<EntityType<?>, EntityType<SeaFishEntity>> SPANISH_MACKEREL =
            ModEntities.ENTITY_TYPES.registerEntityType("spanish_mackerel", SeaFishEntity::new, MobCategory.WATER_AMBIENT,
                    b -> b.sized(0.7f, 0.3f).eyeHeight(0.15f).clientTrackingRange(4));
    public static final DeferredHolder<EntityType<?>, EntityType<SeaFishEntity>> TUNA =
            ModEntities.ENTITY_TYPES.registerEntityType("tuna", SeaFishEntity::new, MobCategory.WATER_CREATURE,
                    b -> b.sized(1.0f, 0.6f).eyeHeight(0.3f).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<SeaFishEntity>> PRAWN =
            ModEntities.ENTITY_TYPES.registerEntityType("prawn", SeaFishEntity::new, MobCategory.WATER_AMBIENT,
                    b -> b.sized(0.4f, 0.25f).eyeHeight(0.12f).clientTrackingRange(4));
    public static final DeferredHolder<EntityType<?>, EntityType<ScallopEntity>> SCALLOP =
            ModEntities.ENTITY_TYPES.registerEntityType("scallop", ScallopEntity::new, MobCategory.WATER_AMBIENT,
                    b -> b.sized(0.5f, 0.25f).eyeHeight(0.12f).clientTrackingRange(4));

    // ---- 바닥 조개 블록 ----
    private static Block.Properties shell(Block.Properties p, MapColor color) {
        return p.mapColor(color).strength(0.4f).sound(SoundType.CORAL_BLOCK).noOcclusion().pushReaction(PushReaction.DESTROY);
    }
    public static final DeferredBlock<ShellfishBlock> PEN_SHELL = ModBlocks.BLOCKS.registerBlock("pen_shell",
            p -> new ShellfishBlock(Block.box(4, 0, 4, 12, 10, 12), p), p -> shell(p, MapColor.COLOR_BLACK));
    public static final DeferredBlock<ShellfishBlock> ABALONE = ModBlocks.BLOCKS.registerBlock("abalone",
            p -> new ShellfishBlock(Block.box(3, 0, 4, 13, 4, 12), p), p -> shell(p, MapColor.COLOR_GREEN));
    public static final DeferredItem<BlockItem> PEN_SHELL_ITEM = ModItems.ITEMS.registerSimpleBlockItem("pen_shell", PEN_SHELL);
    public static final DeferredItem<BlockItem> ABALONE_ITEM = ModItems.ITEMS.registerSimpleBlockItem("abalone", ABALONE);

    // ---- 음식 (날것 / 구운 것) ----
    private static DeferredItem<Item> food(String id, int nutrition, float sat) {
        return ModItems.ITEMS.registerSimpleItem(id, p -> p.food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(sat).build()));
    }
    public static final DeferredItem<Item> MACKEREL_RAW = food("mackerel", 2, 0.1f);
    public static final DeferredItem<Item> MACKEREL_COOKED = food("cooked_mackerel", 6, 0.8f);
    public static final DeferredItem<Item> SPANISH_MACKEREL_RAW = food("spanish_mackerel", 2, 0.1f);
    public static final DeferredItem<Item> SPANISH_MACKEREL_COOKED = food("cooked_spanish_mackerel", 6, 0.8f);
    /** 참치 살: 날로 먹어도(회) 꽤 든든하다. */
    public static final DeferredItem<Item> TUNA_RAW = food("tuna", 3, 0.4f);
    public static final DeferredItem<Item> TUNA_COOKED = food("cooked_tuna", 8, 0.8f);
    public static final DeferredItem<Item> PRAWN_RAW = food("prawn", 1, 0.1f);
    public static final DeferredItem<Item> PRAWN_COOKED = food("cooked_prawn", 5, 0.6f);
    public static final DeferredItem<Item> SCALLOP_RAW = food("scallop", 1, 0.1f);
    public static final DeferredItem<Item> SCALLOP_COOKED = food("grilled_scallop", 5, 0.7f);
    public static final DeferredItem<Item> PEN_SHELL_MEAT = food("pen_shell_meat", 2, 0.2f);
    public static final DeferredItem<Item> PEN_SHELL_COOKED = food("grilled_pen_shell_meat", 6, 0.8f);
    public static final DeferredItem<Item> ABALONE_MEAT = food("abalone_meat", 2, 0.2f);
    /** 전복구이: 보양식이라 잠깐 재생이 붙는다. */
    public static final DeferredItem<Item> ABALONE_COOKED = ModItems.ITEMS.registerSimpleItem("grilled_abalone",
            p -> p.food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.9f).build(),
                    Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0))).build()));

    // ---- 양동이 ----
    private static DeferredItem<MobBucketItem> bucket(String id, java.util.function.Supplier<? extends EntityType<? extends net.minecraft.world.entity.Mob>> type) {
        return ModItems.ITEMS.registerItem(id, p -> new MobBucketItem(type.get(), Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
                p -> p.stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY));
    }
    public static final DeferredItem<MobBucketItem> MACKEREL_BUCKET = bucket("mackerel_bucket", MACKEREL);
    public static final DeferredItem<MobBucketItem> SPANISH_MACKEREL_BUCKET = bucket("spanish_mackerel_bucket", SPANISH_MACKEREL);
    public static final DeferredItem<MobBucketItem> PRAWN_BUCKET = bucket("prawn_bucket", PRAWN);
    public static final DeferredItem<MobBucketItem> SCALLOP_BUCKET = bucket("scallop_bucket", SCALLOP);

    // ---- 생성 알 ----
    public static final DeferredItem<SpawnEggItem> MACKEREL_EGG = ModItems.ITEMS.registerItem("mackerel_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(MACKEREL.get())));
    public static final DeferredItem<SpawnEggItem> SPANISH_MACKEREL_EGG = ModItems.ITEMS.registerItem("spanish_mackerel_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(SPANISH_MACKEREL.get())));
    public static final DeferredItem<SpawnEggItem> TUNA_EGG = ModItems.ITEMS.registerItem("tuna_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(TUNA.get())));
    public static final DeferredItem<SpawnEggItem> PRAWN_EGG = ModItems.ITEMS.registerItem("prawn_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(PRAWN.get())));
    public static final DeferredItem<SpawnEggItem> SCALLOP_EGG = ModItems.ITEMS.registerItem("scallop_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(SCALLOP.get())));

    public static Item bucketFor(EntityType<?> type) {
        if (type == MACKEREL.get()) return MACKEREL_BUCKET.get();
        if (type == SPANISH_MACKEREL.get()) return SPANISH_MACKEREL_BUCKET.get();
        if (type == PRAWN.get()) return PRAWN_BUCKET.get();
        if (type == SCALLOP.get()) return SCALLOP_BUCKET.get();
        return null;
    }

    /** 크리에이티브 탭 순서 (설화 속 동물들 탭 끝에 붙는다). */
    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(MACKEREL_EGG, SPANISH_MACKEREL_EGG, TUNA_EGG, PRAWN_EGG, SCALLOP_EGG,
                MACKEREL_BUCKET, SPANISH_MACKEREL_BUCKET, PRAWN_BUCKET, SCALLOP_BUCKET, PEN_SHELL_ITEM, ABALONE_ITEM,
                MACKEREL_RAW, MACKEREL_COOKED, SPANISH_MACKEREL_RAW, SPANISH_MACKEREL_COOKED, TUNA_RAW, TUNA_COOKED,
                PRAWN_RAW, PRAWN_COOKED, SCALLOP_RAW, SCALLOP_COOKED, PEN_SHELL_MEAT, PEN_SHELL_COOKED, ABALONE_MEAT, ABALONE_COOKED);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(SeaRegistry::attributes);
        modBus.addListener(SeaRegistry::spawnPlacements);
        modBus.addListener(SeaRegistry::vanillaTabs);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(MACKEREL.get(), AbstractFish.createAttributes().build());
        event.put(SPANISH_MACKEREL.get(), AbstractFish.createAttributes().add(Attributes.MAX_HEALTH, 4.0).build());
        event.put(TUNA.get(), AbstractFish.createAttributes().add(Attributes.MAX_HEALTH, 12.0).add(Attributes.MOVEMENT_SPEED, 1.4).build());
        event.put(PRAWN.get(), AbstractFish.createAttributes().add(Attributes.MAX_HEALTH, 2.0).build());
        event.put(SCALLOP.get(), AbstractFish.createAttributes().add(Attributes.MAX_HEALTH, 4.0).build());
    }

    /** 바다 아무 깊이 (해수면 아래 물속). */
    private static boolean anyDepth(EntityType<? extends WaterAnimal> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return pos.getY() < level.getSeaLevel() && level.getFluidState(pos).is(FluidTags.WATER)
                && level.getFluidState(pos.above()).is(FluidTags.WATER);
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(MACKEREL.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                WaterAnimal::checkSurfaceWaterAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(SPANISH_MACKEREL.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                WaterAnimal::checkSurfaceWaterAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(TUNA.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                SeaRegistry::anyDepth, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(PRAWN.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                SeaRegistry::anyDepth, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(SCALLOP.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                SeaRegistry::anyDepth, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(MACKEREL_EGG); event.accept(SPANISH_MACKEREL_EGG); event.accept(TUNA_EGG); event.accept(PRAWN_EGG); event.accept(SCALLOP_EGG);
        } else if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            for (DeferredItem<? extends Item> it : List.of(MACKEREL_RAW, MACKEREL_COOKED, SPANISH_MACKEREL_RAW, SPANISH_MACKEREL_COOKED, TUNA_RAW, TUNA_COOKED,
                    PRAWN_RAW, PRAWN_COOKED, SCALLOP_RAW, SCALLOP_COOKED, PEN_SHELL_MEAT, PEN_SHELL_COOKED, ABALONE_MEAT, ABALONE_COOKED)) event.accept(it);
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(MACKEREL_BUCKET); event.accept(SPANISH_MACKEREL_BUCKET); event.accept(PRAWN_BUCKET); event.accept(SCALLOP_BUCKET);
        } else if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(PEN_SHELL_ITEM); event.accept(ABALONE_ITEM);
        }
    }
}
