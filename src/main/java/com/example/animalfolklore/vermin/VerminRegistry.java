package com.example.animalfolklore.vermin;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 독충 일반급 4종(거대 말벌 · 거대 전갈 · 거대 나방 · 거대 독거미)과 독충 재료로 만드는 것들:
 * 칼루팔릭 손톱검, 네잎클로버 반지, 거대 허물 날개, 가득 찬 고독(들고 쓰면 내 편 고독을 불러낸다).
 * 스폰·드롭·텍스처·번역은 tools/vermin_gen.py.
 */
public final class VerminRegistry {
    private VerminRegistry() {}

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> mob(String id, EntityType.EntityFactory<T> f, MobCategory c, float w, float h, float eye) {
        return ModEntities.ENTITY_TYPES.registerEntityType(id, f, c, b -> b.sized(w, h).eyeHeight(eye).clientTrackingRange(10));
    }

    public static final DeferredHolder<EntityType<?>, EntityType<GiantWaspEntity>> WASP = mob("giant_wasp", GiantWaspEntity::new, MobCategory.MONSTER, 0.9f, 0.7f, 0.45f);
    public static final DeferredHolder<EntityType<?>, EntityType<GiantScorpionEntity>> SCORPION = mob("giant_scorpion", GiantScorpionEntity::new, MobCategory.MONSTER, 1.3f, 0.8f, 0.5f);
    public static final DeferredHolder<EntityType<?>, EntityType<GiantMothEntity>> MOTH = mob("giant_moth", GiantMothEntity::new, MobCategory.MONSTER, 1.2f, 0.8f, 0.5f);
    public static final DeferredHolder<EntityType<?>, EntityType<GiantVenomSpiderEntity>> SPIDER = mob("giant_venom_spider", GiantVenomSpiderEntity::new, MobCategory.MONSTER, 1.4f, 0.9f, 0.6f);
    /** 가득 찬 고독으로 불러낸 내 편 고독 (알 없음). */
    public static final DeferredHolder<EntityType<?>, EntityType<GuSummonEntity>> GU_SUMMON = mob("gu_summon", GuSummonEntity::new, MobCategory.MISC, 1.2f, 1.2f, 0.8f);
    public static final DeferredHolder<EntityType<?>, EntityType<GuStingerProjectile>> GU_STINGER =
            ModEntities.ENTITY_TYPES.registerEntityType("gu_stinger", GuStingerProjectile::new, MobCategory.MISC,
                    b -> b.sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10));

    private static DeferredItem<TooltipItem> material(String id, int lines) {
        return ModItems.ITEMS.registerItem(id, p -> new TooltipItem(p, id, lines));
    }
    public static final DeferredItem<TooltipItem> WASP_STINGER = material("giant_wasp_stinger", 2);
    public static final DeferredItem<TooltipItem> SCORPION_STINGER = material("giant_scorpion_stinger", 2);
    public static final DeferredItem<TooltipItem> MOTH_WING = material("giant_moth_wing", 2);
    public static final DeferredItem<TooltipItem> SPIDER_FANG = material("giant_venom_spider_fang", 2);

    /** 가득 찬 고독: 들고 쓰면 내 편 고독이 나와 1분 동안 둘레의 적과 싸운다. */
    public static final DeferredItem<FullGuItem> FULL_GU = ModItems.ITEMS.registerItem("full_gu", p -> new FullGuItem(p.stacksTo(16).rarity(Rarity.RARE)));

    /** 칼루팔릭 손톱검: 철 검급, 벨 때 10% 확률로 냉기 피해 10. */
    public static final DeferredItem<TooltipItem> NAIL_SWORD = ModItems.ITEMS.registerItem("qalupalik_nail_sword",
            p -> new TooltipItem(p.sword(ToolMaterial.IRON, 3.0f, -2.4f).repairable(com.example.animalfolklore.gear.GearRegistry.repairs("qalupalik_nail_sword")), "qalupalik_nail_sword", 2));
    /** 네잎클로버 반지 (장신구 반지 칸): 늘 행운 I, 잡은 몹의 약탈 +1. */
    public static final DeferredItem<TooltipItem> CLOVER_RING = ModItems.ITEMS.registerItem("four_leaf_clover_ring",
            p -> new TooltipItem(p.stacksTo(1).rarity(Rarity.UNCOMMON), "four_leaf_clover_ring", 3));

    private static final ArmorMaterial SLOUGH = new ArmorMaterial(ArmorMaterials.IRON.durability(), ArmorMaterials.IRON.defense(),
            ArmorMaterials.IRON.enchantmentValue(), ArmorMaterials.IRON.equipSound(), ArmorMaterials.IRON.toughness(), ArmorMaterials.IRON.knockbackResistance(),
            ArmorMaterials.IRON.repairIngredient(), ResourceKey.create(EquipmentAssets.ROOT_ID, AnimalFolklore.id("giant_slough_wings")));
    /** 거대 허물 날개 (상의): 철 갑옷급, 독 내성 +1, 떨어지는 중 점프를 한 번 더 누르면 5초 느린 낙하 (내구도 1). */
    public static final DeferredItem<TooltipItem> SLOUGH_WINGS = ModItems.ITEMS.registerItem("giant_slough_wings",
            p -> new TooltipItem(p.humanoidArmor(SLOUGH, ArmorType.CHESTPLATE).repairable(com.example.animalfolklore.gear.GearRegistry.repairs("giant_slough_wings")).rarity(Rarity.UNCOMMON), "giant_slough_wings", 3));

    private static DeferredItem<SpawnEggItem> egg(String id, java.util.function.Supplier<? extends EntityType<? extends Mob>> type) {
        return ModItems.ITEMS.registerItem(id + "_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(type.get())));
    }
    public static final DeferredItem<SpawnEggItem> WASP_EGG = egg("giant_wasp", WASP);
    public static final DeferredItem<SpawnEggItem> SCORPION_EGG = egg("giant_scorpion", SCORPION);
    public static final DeferredItem<SpawnEggItem> MOTH_EGG = egg("giant_moth", MOTH);
    public static final DeferredItem<SpawnEggItem> SPIDER_EGG = egg("giant_venom_spider", SPIDER);

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(WASP_EGG, SCORPION_EGG, MOTH_EGG, SPIDER_EGG, WASP_STINGER, SCORPION_STINGER, MOTH_WING, SPIDER_FANG,
                FULL_GU, NAIL_SWORD, CLOVER_RING, SLOUGH_WINGS);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(VerminRegistry::attributes);
        modBus.addListener(VerminRegistry::spawnPlacements);
        NeoForge.EVENT_BUS.addListener(Vermin::onDamage);
        NeoForge.EVENT_BUS.addListener(VerminGearEvents::onDamage);
        NeoForge.EVENT_BUS.addListener(VerminGearEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(VerminGearEvents::onEffectApplicable);
        NeoForge.EVENT_BUS.addListener(VerminGearEvents::onDeath);
        NeoForge.EVENT_BUS.addListener(VerminGearEvents::onDrops);
        NeoForge.EVENT_BUS.addListener(VerminGearEvents::onEnchantmentLevel);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(WASP.get(), GiantWaspEntity.createAttributes().build());
        event.put(SCORPION.get(), GiantScorpionEntity.createAttributes().build());
        event.put(MOTH.get(), GiantMothEntity.createAttributes().build());
        event.put(SPIDER.get(), GiantVenomSpiderEntity.createAttributes().build());
        event.put(GU_SUMMON.get(), GuSummonEntity.createAttributes().build());
    }

    @SuppressWarnings("unchecked")
    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        for (var t : List.of(SCORPION, SPIDER)) {
            EntityType<Monster> type = (EntityType<Monster>) (EntityType<?>) t.get();
            event.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        }
        for (var t : List.of(WASP, MOTH)) {   // 날벌레: 땅 위 아무 데나 (밤·어두운 곳)
            EntityType<Monster> type = (EntityType<Monster>) (EntityType<?>) t.get();
            event.register(type, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        }
    }
}
