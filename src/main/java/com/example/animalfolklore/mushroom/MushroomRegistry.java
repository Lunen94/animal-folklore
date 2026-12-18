package com.example.animalfolklore.mushroom;

import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

/** 버섯들의 전쟁: 버섯 백성·완두콩 군대, 완두콩 탄, 재료·음식, 숲의 전쟁터. */
public final class MushroomRegistry {
    private MushroomRegistry() {}

    private static DeferredHolder<EntityType<?>, EntityType<WarFolkEntity>> folk(String id, float w, float h) {
        return ModEntities.ENTITY_TYPES.registerEntityType(id, WarFolkEntity::new, MobCategory.CREATURE,
                b -> b.sized(w, h).eyeHeight(h * 0.8f).clientTrackingRange(10));
    }

    // ---- 몹 ----
    public static final DeferredHolder<EntityType<?>, EntityType<WarFolkEntity>> MILK_CAP = folk("milk_cap", 0.6f, 1.0f);
    public static final DeferredHolder<EntityType<?>, EntityType<WarFolkEntity>> FLY_AGARIC = folk("fly_agaric", 0.7f, 1.4f);
    public static final DeferredHolder<EntityType<?>, EntityType<WarFolkEntity>> CHANTERELLE = folk("chanterelle", 0.6f, 1.2f);
    public static final DeferredHolder<EntityType<?>, EntityType<WarFolkEntity>> BOROVIK = folk("borovik", 1.2f, 2.6f);
    public static final DeferredHolder<EntityType<?>, EntityType<WarFolkEntity>> PEA_SOLDIER = folk("pea_soldier", 0.6f, 1.2f);
    public static final DeferredHolder<EntityType<?>, EntityType<WarFolkEntity>> TSAR_GOROKH = folk("tsar_gorokh", 1.1f, 2.4f);
    public static final DeferredHolder<EntityType<?>, EntityType<PeaProjectile>> PEA =
            ModEntities.ENTITY_TYPES.registerEntityType("pea", PeaProjectile::new, MobCategory.MISC,
                    b -> b.sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10));

    // ---- 아이템 ----
    /** 단단한 완두콩: 완두콩 병사가 떨군다 (일반급 재료). 완두콩 병사의 탄이기도 하다. */
    /** 단단한 완두콩: 날로도 먹을 수 있지만 (감자처럼) 배는 별로 안 찬다. 구우면 삶은 완두콩. */
    public static final DeferredItem<TooltipItem> HARD_PEA = ModItems.ITEMS.registerItem("hard_pea", p -> new TooltipItem(p, "hard_pea", 1),
            p -> p.food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.3f).build()));
    /** 완두콩 껍질: 삶은 완두콩을 먹으면 남는다. 제작대에 올리면 뼛가루(비료). */
    public static final DeferredItem<TooltipItem> PEA_HUSK = ModItems.ITEMS.registerItem("pea_husk", p -> new TooltipItem(p, "pea_husk", 1));
    /** 삶은 완두콩: 단단한 완두콩을 화로·훈연기·모닥불에 익힌다. 다 먹으면 완두콩 껍질이 남는다. */
    public static final DeferredItem<TooltipItem> BOILED_PEAS = ModItems.ITEMS.registerItem("boiled_peas", p -> new TooltipItem(p, "boiled_peas", 1),
            p -> p.usingConvertsTo(PEA_HUSK.get())
                    .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6f).build()));
    /** 젖버섯 유액: 젖버섯이 떨군다 (일반급 재료). */
    public static final DeferredItem<TooltipItem> MILK_CAP_SAP = ModItems.ITEMS.registerItem("milk_cap_sap", p -> new TooltipItem(p, "milk_cap_sap", 1));
    /** 광대버섯 갓: 광대버섯이 떨군다 (일반급 재료). 먹으면 독. */
    public static final DeferredItem<TooltipItem> FLY_AGARIC_CAP = ModItems.ITEMS.registerItem("fly_agaric_cap", p -> new TooltipItem(p, "fly_agaric_cap", 1),
            p -> p.food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.1f).alwaysEdible().build(),
                    Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(List.of(
                            new MobEffectInstance(MobEffects.POISON, 200, 1), new MobEffectInstance(MobEffects.NAUSEA, 300, 0)))).build()));
    /** 꾀꼬리버섯: 음식. */
    public static final DeferredItem<Item> CHANTERELLE_ITEM = ModItems.ITEMS.registerSimpleItem("chanterelle",
            p -> p.food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.6f).build()));
    /** 버섯 왕의 갓: 보로비크 (엘리트). 먹으면 영양 6, 재생 10초. */
    public static final DeferredItem<TooltipItem> BOROVIK_CAP = ModItems.ITEMS.registerItem("borovik_cap", p -> new TooltipItem(p, "borovik_cap", 1),
            p -> p.rarity(Rarity.UNCOMMON).food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.8f).build(),
                    Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1))).build()));
    /** 황금 완두콩 꼬투리: 완두콩 차르 (엘리트). 먹으면 영양 6, 성급함 2분. */
    public static final DeferredItem<TooltipItem> GOLDEN_PEA_POD = ModItems.ITEMS.registerItem("golden_pea_pod", p -> new TooltipItem(p, "golden_pea_pod", 1),
            p -> p.rarity(Rarity.UNCOMMON).food(new FoodProperties.Builder().nutrition(6).saturationModifier(1.2f).build(),
                    Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HASTE, 2400, 1))).build()));

    /** 합성 버섯 모자: 장신구 머리 칸. 버섯 백성이 공격하지 않고, 30초마다 10초 재생 II·힘 I·신속 I (FungalHat). */
    public static final DeferredItem<TooltipItem> FUNGAL_HAT = ModItems.ITEMS.registerItem("fungal_hat", p -> new TooltipItem(p, "fungal_hat", 3),
            p -> p.stacksTo(1).rarity(Rarity.RARE));

    private static DeferredItem<SpawnEggItem> egg(String id, java.util.function.Supplier<? extends EntityType<? extends net.minecraft.world.entity.Mob>> type) {
        return ModItems.ITEMS.registerItem(id + "_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(type.get())));
    }
    public static final DeferredItem<SpawnEggItem> MILK_CAP_EGG = egg("milk_cap", MILK_CAP);
    public static final DeferredItem<SpawnEggItem> FLY_AGARIC_EGG = egg("fly_agaric", FLY_AGARIC);
    public static final DeferredItem<SpawnEggItem> CHANTERELLE_EGG = egg("chanterelle", CHANTERELLE);
    public static final DeferredItem<SpawnEggItem> BOROVIK_EGG = egg("borovik", BOROVIK);
    public static final DeferredItem<SpawnEggItem> PEA_SOLDIER_EGG = egg("pea_soldier", PEA_SOLDIER);
    public static final DeferredItem<SpawnEggItem> TSAR_GOROKH_EGG = egg("tsar_gorokh", TSAR_GOROKH);

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(BOROVIK_EGG, MILK_CAP_EGG, FLY_AGARIC_EGG, CHANTERELLE_EGG, TSAR_GOROKH_EGG, PEA_SOLDIER_EGG,
                MILK_CAP_SAP, FLY_AGARIC_CAP, HARD_PEA, BOILED_PEAS, PEA_HUSK, CHANTERELLE_ITEM, BOROVIK_CAP, GOLDEN_PEA_POD, FUNGAL_HAT);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(MushroomRegistry::attributes);
        modBus.addListener(MushroomRegistry::spawnPlacements);
        NeoForge.EVENT_BUS.addListener(MushroomWar::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(FungalHat::onPlayerTick);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(MILK_CAP.get(), WarFolkEntity.attributes(10, 0.28, 2, 0).build());
        event.put(FLY_AGARIC.get(), WarFolkEntity.attributes(14, 0.24, 0, 0).build());
        event.put(CHANTERELLE.get(), WarFolkEntity.attributes(10, 0.3, 0, 0).build());
        event.put(BOROVIK.get(), WarFolkEntity.attributes(120, 0.26, 8, 6).add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS, 1.0).add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 0.6).build());
        event.put(PEA_SOLDIER.get(), WarFolkEntity.attributes(12, 0.26, 2, 2).build());
        event.put(TSAR_GOROKH.get(), WarFolkEntity.attributes(110, 0.24, 8, 5).add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 0.6).build());
    }

    /** 버섯 들판의 균사체·버섯 블록 위 (밝기 상관없음). */
    private static boolean onMycelium(EntityType<WarFolkEntity> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return level.getBlockState(pos.below()).is(Blocks.MYCELIUM) || level.getBlockState(pos.below()).is(BlockTags.MOOSHROOMS_SPAWNABLE_ON);
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        for (var t : List.of(MILK_CAP, FLY_AGARIC, CHANTERELLE, BOROVIK, PEA_SOLDIER, TSAR_GOROKH)) {
            event.register(t.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    MushroomRegistry::onMycelium, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        }
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            for (var e : List.of(BOROVIK_EGG, MILK_CAP_EGG, FLY_AGARIC_EGG, CHANTERELLE_EGG, TSAR_GOROKH_EGG, PEA_SOLDIER_EGG)) event.accept(e);
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(MILK_CAP_SAP); event.accept(HARD_PEA); event.accept(PEA_HUSK);
        } else if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(FLY_AGARIC_CAP); event.accept(CHANTERELLE_ITEM); event.accept(BOROVIK_CAP); event.accept(GOLDEN_PEA_POD); event.accept(BOILED_PEAS);
        }
    }
}
