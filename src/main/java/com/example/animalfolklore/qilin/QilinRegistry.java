package com.example.animalfolklore.qilin;

import com.example.animalfolklore.item.LifeBonus;
import com.example.animalfolklore.item.LifeFoodItem;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModBlocks;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import com.example.animalfolklore.registry.ModStructures;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

/** 기린 (신급 최종 보스): 몹, 제단, 신전, 드롭. */
public final class QilinRegistry {
    private QilinRegistry() {}

    public static final DeferredHolder<EntityType<?>, EntityType<QilinEntity>> QILIN =
            ModEntities.ENTITY_TYPES.registerEntityType("qilin", QilinEntity::new, MobCategory.MISC,
                    b -> b.sized(5.4f, 8.3f).eyeHeight(7.6f).clientTrackingRange(16).fireImmune());

    /** 기린 신전의 사방신 조각 (보스와 같은 모델을 그리는 움직이지 않는 모형). */
    public static final DeferredHolder<EntityType<?>, EntityType<SacredStatueEntity>> STATUE_BLACK_TORTOISE = statue("statue_black_tortoise");
    public static final DeferredHolder<EntityType<?>, EntityType<SacredStatueEntity>> STATUE_AZURE_DRAGON = statue("statue_azure_dragon");
    public static final DeferredHolder<EntityType<?>, EntityType<SacredStatueEntity>> STATUE_WHITE_TIGER = statue("statue_white_tiger");
    public static final DeferredHolder<EntityType<?>, EntityType<SacredStatueEntity>> STATUE_VERMILION_BIRD = statue("statue_vermilion_bird");

    private static DeferredHolder<EntityType<?>, EntityType<SacredStatueEntity>> statue(String name) {
        return ModEntities.ENTITY_TYPES.registerEntityType(name, SacredStatueEntity::new, MobCategory.MISC,
                b -> b.sized(1.0f, 1.0f).clientTrackingRange(16).fireImmune().noSummon());
    }

    /** 기린의 제단: 부술 수 없다 (신전에만 있다). */
    public static final DeferredBlock<QilinAltarBlock> QILIN_ALTAR = ModBlocks.BLOCKS.registerBlock("qilin_altar", QilinAltarBlock::new,
            p -> p.mapColor(MapColor.GOLD).strength(-1.0f, 3600000.0f).noLootTable()
                    .lightLevel(s -> s.getValue(QilinAltarBlock.FILLED) ? 15 : 9).sound(SoundType.POLISHED_DEEPSLATE).noOcclusion());
    public static final DeferredItem<BlockItem> QILIN_ALTAR_ITEM = ModItems.ITEMS.registerSimpleBlockItem("qilin_altar", QILIN_ALTAR,
            p -> p.rarity(Rarity.EPIC));

    /** 기린의 진기: 먹으면 최대 체력 +5칸 (한 번). */
    public static final DeferredItem<LifeFoodItem> QILIN_SPIRIT = ModItems.ITEMS.registerItem("qilin_spirit",
            p -> new LifeFoodItem(p, "qilin_spirit", LifeBonus.Source.SPIRIT_QILIN),
            p -> p.stacksTo(1).fireResistant().rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .food(new FoodProperties.Builder().nutrition(6).saturationModifier(1.2f).alwaysEdible().build()));
    /** 기린의 뿔: 기린이 떨군다 (장비 재료가 될 예정). */
    public static final DeferredItem<TooltipItem> QILIN_HORN = ModItems.ITEMS.registerItem("qilin_horn",
            p -> new TooltipItem(p, "qilin_horn", 1), p -> p.stacksTo(16).fireResistant().rarity(Rarity.EPIC));
    /** 기린의 비늘: 기린이 떨군다 (장비 재료가 될 예정). 비늘 비의 비늘 모양으로도 쓴다. */
    public static final DeferredItem<Item> QILIN_SCALE = ModItems.ITEMS.registerSimpleItem("qilin_scale",
            p -> p.fireResistant().rarity(Rarity.EPIC));

    public static final DeferredItem<SpawnEggItem> QILIN_EGG = ModItems.ITEMS.registerItem("qilin_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(QILIN.get())));

    public static final DeferredHolder<StructureType<?>, StructureType<QilinTempleStructure>> QILIN_TEMPLE =
            ModStructures.STRUCTURE_TYPES.register("qilin_temple", () -> () -> QilinTempleStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> QILIN_TEMPLE_PIECE =
            ModStructures.PIECE_TYPES.register("qilin_temple", () -> (StructurePieceType.StructureTemplateType) QilinTemplePiece::new);

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(QILIN_EGG, QILIN_ALTAR_ITEM, QILIN_SPIRIT, QILIN_HORN, QILIN_SCALE);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(QILIN.get(), QilinEntity.createAttributes().build());
            for (var t : List.of(STATUE_BLACK_TORTOISE, STATUE_AZURE_DRAGON, STATUE_WHITE_TIGER, STATUE_VERMILION_BIRD)) e.put(t.get(), SacredStatueEntity.createAttributes().build());
        });
        modBus.addListener(QilinRegistry::vanillaTabs);
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(QILIN_EGG);
        } else if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(QILIN_SPIRIT);
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(QILIN_HORN); event.accept(QILIN_SCALE);
        }
    }
}
