package com.example.animalfolklore.registry;

import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.ArmorMaterial;
import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.item.PhoenixAshesItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ToolMaterial;
import com.example.animalfolklore.item.TooltipItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 아이템과 크리에이티브 탭. */
public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AnimalFolklore.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AnimalFolklore.MODID);

    // ---- 재료 ----

    /** 추파카브라 송곳니. 지금은 재료일 뿐이지만, 나중에 총기 모드의 특수탄 재료 등으로 쓸 수 있다. */
    public static final DeferredItem<Item> CHUPACABRA_FANG = ITEMS.registerSimpleItem("chupacabra_fang");

    /** 강시 손톱: 강시가 떨군다. 저주받은 손톱 칼의 재료이자 수리 재료. */
    public static final DeferredItem<Item> JIANGSHI_CLAW = ITEMS.registerSimpleItem("jiangshi_claw");

    /** 푸른 불씨: 도깨비불이 남긴다. 영혼 횃불·영혼 랜턴 재료. */
    public static final DeferredItem<Item> BLUE_EMBER = ITEMS.registerSimpleItem("blue_ember", props -> props.fireResistant());

    /** 그림자 조각: 어둑시니가 남긴다. 그림자 망토 재료. */
    public static final DeferredItem<Item> SHADOW_FRAGMENT = ITEMS.registerSimpleItem("shadow_fragment");

    /** 잭알로프 뿔: 행운의 뿔 부적 재료. */
    public static final DeferredItem<Item> JACKALOPE_ANTLER = ITEMS.registerSimpleItem("jackalope_antler");

    /** 불가사리 쇠바늘: 불가사리의 털. 쇠바늘 팔찌 재료. */
    public static final DeferredItem<Item> IRON_BRISTLE = ITEMS.registerSimpleItem("iron_bristle");

    // ---- 최대 체력 (LifeBonus): 출처마다 6개까지, 하나에 +1칸 ----

    /** 산삼: 깊은 숲에 드물게 난다(채집). 먹으면 최대 체력 +1칸 (최대 6). */
    public static final DeferredItem<com.example.animalfolklore.item.LifeFoodItem> WILD_GINSENG = ITEMS.registerItem("wild_ginseng",
            p -> new com.example.animalfolklore.item.LifeFoodItem(p, "wild_ginseng", com.example.animalfolklore.item.LifeBonus.Source.GINSENG),
            p -> p.food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.6f).alwaysEdible().build()));

    /** 천도복숭아: 신선의 복숭아. 농부(장인)·떠돌이 상인과 거래. 먹으면 최대 체력 +1칸 (최대 6). */
    public static final DeferredItem<com.example.animalfolklore.item.LifeFoodItem> PEACH_OF_IMMORTALITY = ITEMS.registerItem("peach_of_immortality",
            p -> new com.example.animalfolklore.item.LifeFoodItem(p, "peach_of_immortality", com.example.animalfolklore.item.LifeBonus.Source.PEACH),
            p -> p.rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .food(new FoodProperties.Builder().nutrition(6).saturationModifier(1.0f).alwaysEdible().build()));

    /** 불로장생 영약: 산삼·천도복숭아·꿀병·황금 사과·불사조 깃털로 빚는다 (강한 몹 재료는 나중에 추가). 마시면 최대 체력 +1칸 (최대 6). */
    public static final DeferredItem<com.example.animalfolklore.item.LifeFoodItem> ELIXIR_OF_LIFE = ITEMS.registerItem("elixir_of_life",
            p -> new com.example.animalfolklore.item.LifeFoodItem(p, "elixir_of_life", com.example.animalfolklore.item.LifeBonus.Source.ELIXIR),
            p -> p.stacksTo(16).rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .usingConvertsTo(Items.GLASS_BOTTLE)
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.5f).alwaysEdible().build(),
                            Consumables.defaultDrink().build()));

    // ---- 주작 (사방신) ----

    /** 주작의 진기: 주작을 쓰러뜨리면 얻는다. 먹으면 최대 체력 +3칸 (한 번). */
    public static final DeferredItem<com.example.animalfolklore.item.LifeFoodItem> VERMILION_SPIRIT = ITEMS.registerItem("vermilion_spirit",
            p -> new com.example.animalfolklore.item.LifeFoodItem(p, "vermilion_spirit", com.example.animalfolklore.item.LifeBonus.Source.SPIRIT_VERMILION_BIRD),
            p -> p.stacksTo(1).fireResistant().rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(1.0f).alwaysEdible().build()));

    /** 주작의 깃: 주작이 떨군다. 주작 흉갑(네더라이트 강화)의 재료가 될 예정. */
    public static final DeferredItem<Item> VERMILION_PLUME = ITEMS.registerSimpleItem("vermilion_plume",
            p -> p.fireResistant().rarity(Rarity.EPIC));

    public static final DeferredItem<BlockItem> VERMILION_ALTAR = ITEMS.registerSimpleBlockItem("vermilion_altar", ModBlocks.VERMILION_ALTAR);

    // ---- 현무 (사방신) ----

    /** 현무의 진기: 현무를 쓰러뜨리면 얻는다. 먹으면 최대 체력 +3칸 (한 번). */
    public static final DeferredItem<com.example.animalfolklore.item.LifeFoodItem> BLACK_TORTOISE_SPIRIT = ITEMS.registerItem("black_tortoise_spirit",
            p -> new com.example.animalfolklore.item.LifeFoodItem(p, "black_tortoise_spirit", com.example.animalfolklore.item.LifeBonus.Source.SPIRIT_BLACK_TORTOISE),
            p -> p.stacksTo(1).rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(1.0f).alwaysEdible().build()));

    /** 현무의 등딱지 조각: 현무가 떨군다. 현무 투구의 재료가 될 예정. */
    public static final DeferredItem<Item> BLACK_TORTOISE_SHELL = ITEMS.registerSimpleItem("black_tortoise_shell",
            p -> p.fireResistant().rarity(Rarity.EPIC));

    public static final DeferredItem<BlockItem> BLACK_TORTOISE_ALTAR = ITEMS.registerSimpleBlockItem("black_tortoise_altar", ModBlocks.BLACK_TORTOISE_ALTAR);

    // ---- 백호 (사방신) ----

    /** 백호의 진기: 백호를 쓰러뜨리면 얻는다. 먹으면 최대 체력 +3칸 (한 번). */
    public static final DeferredItem<com.example.animalfolklore.item.LifeFoodItem> WHITE_TIGER_SPIRIT = ITEMS.registerItem("white_tiger_spirit",
            p -> new com.example.animalfolklore.item.LifeFoodItem(p, "white_tiger_spirit", com.example.animalfolklore.item.LifeBonus.Source.SPIRIT_WHITE_TIGER),
            p -> p.stacksTo(1).rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(1.0f).alwaysEdible().build()));

    /** 백호의 발톱: 백호가 떨군다. 백호 부츠의 재료가 될 예정. */
    public static final DeferredItem<Item> WHITE_TIGER_CLAW = ITEMS.registerSimpleItem("white_tiger_claw",
            p -> p.fireResistant().rarity(Rarity.EPIC));

    public static final DeferredItem<BlockItem> WHITE_TIGER_ALTAR = ITEMS.registerSimpleBlockItem("white_tiger_altar", ModBlocks.WHITE_TIGER_ALTAR);

    // ---- 청룡 (사방신) ----

    /** 청룡의 진기: 청룡을 쓰러뜨리면 얻는다. 먹으면 최대 체력 +3칸 (한 번). */
    public static final DeferredItem<com.example.animalfolklore.item.LifeFoodItem> AZURE_DRAGON_SPIRIT = ITEMS.registerItem("azure_dragon_spirit",
            p -> new com.example.animalfolklore.item.LifeFoodItem(p, "azure_dragon_spirit", com.example.animalfolklore.item.LifeBonus.Source.SPIRIT_AZURE_DRAGON),
            p -> p.stacksTo(1).rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(1.0f).alwaysEdible().build()));

    /** 청룡의 비늘: 청룡이 떨군다. 청룡 각반의 재료가 될 예정. */
    public static final DeferredItem<Item> AZURE_DRAGON_SCALE = ITEMS.registerSimpleItem("azure_dragon_scale",
            p -> p.fireResistant().rarity(Rarity.EPIC));

    public static final DeferredItem<BlockItem> AZURE_DRAGON_ALTAR = ITEMS.registerSimpleBlockItem("azure_dragon_altar", ModBlocks.AZURE_DRAGON_ALTAR);

    // ---- 장비 ----

    /** 저주받은 손톱 칼의 재질: 철보다 조금 튼튼하고, 강시 손톱으로 고친다. */
    public static final TagKey<Item> CLAW_BLADE_REPAIR = TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_cursed_claw_blade"));
    public static final ToolMaterial CLAW_MATERIAL =
            new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 320, 6.0f, 2.0f, 14, CLAW_BLADE_REPAIR);

    /** 추파카브라 송곳니 목걸이: 장신구(목걸이) 칸에 끼면 근접 공격으로 피해를 줄 때 체력 1 회복. */
    public static final DeferredItem<TooltipItem> CHUPACABRA_NECKLACE = ITEMS.registerItem("chupacabra_necklace",
            props -> new TooltipItem(props, "chupacabra_necklace", 3), props -> props.stacksTo(1));

    /** 해태 갈기: 해태가 50% 확률로 떨군다(목걸이 하나에 약 10마리). 해태의 목걸이 재료. */
    public static final DeferredItem<Item> HAETAE_MANE = ITEMS.registerSimpleItem("haetae_mane", props -> props.fireResistant());

    /** 해태의 목걸이: 해태 갈기 5 + 금괴로 만든다. 쓰면 길들여진 해태를 불러내고, 다시 쓰면 돌려보낸다. */
    public static final DeferredItem<com.example.animalfolklore.item.HaetaeNecklaceItem> HAETAE_NECKLACE = ITEMS.registerItem("haetae_necklace",
            com.example.animalfolklore.item.HaetaeNecklaceItem::new, props -> props.stacksTo(1).fireResistant());

    /** 레드캡의 쇠장화: 장신구 발 칸. 신고 있는 동안 늘 신속 I (쇠장화를 신고도 빠른 레드캡처럼). */
    public static final DeferredItem<TooltipItem> REDCAP_BOOTS = ITEMS.registerItem("redcap_boots",
            props -> new TooltipItem(props, "redcap_boots", 3), props -> props.stacksTo(1));

    /** 갓파의 접시: 장신구 부적 칸. 물속에서 숨 쉬고 빠르게 헤엄친다. */
    public static final DeferredItem<TooltipItem> KAPPA_DISH = ITEMS.registerItem("kappa_dish",
            props -> new TooltipItem(props, "kappa_dish", 3), props -> props.stacksTo(1));

    /** 그림자 망토: 장신구 등 칸. 밤이나 어두운 곳에서 몬스터에게 잘 들키지 않는다. */
    public static final DeferredItem<TooltipItem> SHADOW_CLOAK = ITEMS.registerItem("shadow_cloak",
            props -> new TooltipItem(props, "shadow_cloak", 3), props -> props.stacksTo(1));

    /** 화서의 털가죽 / 살라만더 비늘: 불에 타지 않는 재료. */
    public static final DeferredItem<Item> FIRE_RAT_FUR = ITEMS.registerSimpleItem("fire_rat_fur", props -> props.fireResistant());
    public static final DeferredItem<Item> SALAMANDER_SCALE = ITEMS.registerSimpleItem("salamander_scale", props -> props.fireResistant());



    /** 장산범의 흰 털. */
    public static final DeferredItem<Item> JANGSANBEOM_FUR = ITEMS.registerSimpleItem("jangsanbeom_fur");


    // ---- 보스 막이 방어구 (투구·갑옷·바지·신발) ----

    /** 불타는 내열 비늘 (살라만더 비늘 + 화서의 털가죽): 네더라이트급, 살라만더 비늘로 고친다. 부위마다 주작의 열기 -25%, 불 피해 -12.5%. */
    public static final TagKey<Item> HEATPROOF_REPAIR = TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_heatproof_scale_armor"));
    /** 2026-12-17 사용자: 네더라이트 진화 장비는 폭풍 바지처럼 — 하위는 엘리트 재료 갑옷보다, 중간은 중간보스 재료 갑옷보다 약하게. */
    public static final ArmorMaterial HEATPROOF_MATERIAL = pieceArmor("heatproof_scale", HEATPROOF_REPAIR, 22, 5, 0.5f, 20);
    public static final ArmorMaterial BLAZING_HEATPROOF_MATERIAL = pieceArmor("heatproof_scale", HEATPROOF_REPAIR, 30, 7, 1.5f, 15);
    /** 쇠바늘 흰털 (불가사리 쇠바늘 + 장산범의 흰 털): 네더라이트급, 쇠바늘로 고친다. 부위마다 백호의 칼바람·출혈 -25%. */
    public static final TagKey<Item> BRISTLE_FUR_REPAIR = TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_bristle_fur_armor"));
    public static final ArmorMaterial BRISTLE_FUR_MATERIAL = pieceArmor("bristle_fur", BRISTLE_FUR_REPAIR, 22, 1, 0.5f, 20);
    public static final ArmorMaterial LUWU_BRISTLE_FUR_MATERIAL = pieceArmor("bristle_fur", BRISTLE_FUR_REPAIR, 30, 2, 1.5f, 15);

    public static final DeferredItem<TooltipItem> HEATPROOF_SCALE_CHESTPLATE = wardPiece("heatproof_scale_chestplate", HEATPROOF_MATERIAL, ArmorType.CHESTPLATE, true);
    public static final DeferredItem<TooltipItem> BRISTLE_FUR_BOOTS = wardPiece("bristle_fur_boots", BRISTLE_FUR_MATERIAL, ArmorType.BOOTS, false);
    /** 중간 단계 (번개폭풍 바지와 같은 자리): 하위 + 중간보스 재료 (대장장이 작업대). */
    public static final DeferredItem<TooltipItem> BLAZING_HEATPROOF_SCALE_CHESTPLATE = midWard("blazing_heatproof_scale_chestplate", BLAZING_HEATPROOF_MATERIAL, ArmorType.CHESTPLATE);
    public static final DeferredItem<TooltipItem> LUWU_BRISTLE_FUR_BOOTS = midWard("luwu_bristle_fur_boots", LUWU_BRISTLE_FUR_MATERIAL, ArmorType.BOOTS);

    /** 흐르는 물의 냉기 (얼어붙은 갑주 조각 + 물에 젖은 소복): 네더라이트급, 얼어붙은 갑주 조각으로 고친다.
     *  투구 물속 호흡, 갑옷·바지 냉기 피해 -50%씩 (둘 다면 현무의 혹한 차단), 신발 물속 이동(물갈퀴 III). */
    public static final TagKey<Item> FLOWING_FROST_REPAIR = TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_flowing_frost_armor"));
    public static final ArmorMaterial FLOWING_FROST_MATERIAL = pieceArmor("flowing_frost", FLOWING_FROST_REPAIR, 22, 2, 0.5f, 20);
    public static final ArmorMaterial EARTH_FROST_MATERIAL = pieceArmor("flowing_frost", FLOWING_FROST_REPAIR, 30, 2, 1.5f, 15);
    public static final DeferredItem<TooltipItem> FLOWING_FROST_HELMET = frostPiece("flowing_frost_helmet", ArmorType.HELMET);
    public static final DeferredItem<TooltipItem> EARTH_FROST_HELMET = midWard("earth_turtle_flowing_frost_helmet", EARTH_FROST_MATERIAL, ArmorType.HELMET);

    private static DeferredItem<TooltipItem> midWard(String name, ArmorMaterial material, ArmorType type) {
        return ITEMS.registerItem(name, props -> new TooltipItem(props, name, 2), props -> props.humanoidArmor(material, type).rarity(Rarity.EPIC).fireResistant());
    }

    /** 한 부위만 쓰는 재질: 모든 칸 방어 def (실제로 쓰는 칸은 하나). */
    private static ArmorMaterial pieceArmor(String asset, TagKey<Item> repair, int durability, int def, float tough, int enchant) {
        java.util.Map<ArmorType, Integer> defense = new java.util.EnumMap<>(ArmorType.class);
        for (ArmorType t : ArmorType.values()) defense.put(t, def);
        return new ArmorMaterial(durability, defense, enchant, SoundEvents.ARMOR_EQUIP_NETHERITE, tough, 0.0f, repair,
                ResourceKey.create(EquipmentAssets.ROOT_ID, AnimalFolklore.id(asset)));
    }

    private static DeferredItem<TooltipItem> frostPiece(String name, ArmorType type) {
        return ITEMS.registerItem(name, props -> new TooltipItem(props, name, 2), props -> {
            Item.Properties p = props.humanoidArmor(FLOWING_FROST_MATERIAL, type).rarity(Rarity.RARE).fireResistant();
            if (type == ArmorType.BOOTS) {
                // 신발: 물갈퀴 III만큼 물속에서 빠르다 (기본 방어 능력치는 그대로 두고 덧붙인다)
                net.minecraft.world.entity.EquipmentSlotGroup feet = net.minecraft.world.entity.EquipmentSlotGroup.FEET;
                p = p.attributes(net.minecraft.world.item.component.ItemAttributeModifiers.builder()
                        .add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR, new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                                net.minecraft.resources.Identifier.withDefaultNamespace("armor.boots"), 3.0, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE), feet)
                        .add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS, new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                                net.minecraft.resources.Identifier.withDefaultNamespace("armor.boots"), 3.5, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE), feet)
                        .add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                                net.minecraft.resources.Identifier.withDefaultNamespace("armor.boots"), 0.1, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE), feet)
                        .add(net.minecraft.world.entity.ai.attributes.Attributes.WATER_MOVEMENT_EFFICIENCY, new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                                AnimalFolklore.id("flowing_frost_boots"), 1.0, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE), feet)
                        .build());
            }
            return p;
        });
    }

    // ---- 현무 쪽 상급 엘리트 재료 ----
    /** 얼어붙은 갑주 조각 (드라우그): 흐르는 물의 냉기 방어구 재료(모서리)·수리. */
    public static final DeferredItem<Item> FROZEN_ARMOR_SHARD = ITEMS.registerSimpleItem("frozen_armor_shard");
    /** 서리뼈 (드라우그): 다이아몬드 검과 합치면 냉기 다이아몬드 검. */
    public static final DeferredItem<Item> FROST_BONE = ITEMS.registerSimpleItem("frost_bone");
    /** 물에 젖은 소복 (물귀신): 흐르는 물의 냉기 방어구 재료(가장자리). */
    public static final DeferredItem<Item> SOAKED_SOBOK = ITEMS.registerSimpleItem("soaked_sobok");
    /** 냉기 다이아몬드 검: 다이아몬드 검(피해 7) + 벨 때마다 냉기 피해 4·느려짐·서리. */
    public static final DeferredItem<TooltipItem> FROST_DIAMOND_SWORD = ITEMS.registerItem("frost_diamond_sword",
            props -> new TooltipItem(props, "frost_diamond_sword", 2), props -> props.sword(net.minecraft.world.item.ToolMaterial.NETHERITE, 5.0f, -2.4f).fireResistant().rarity(Rarity.RARE));

    public static final DeferredItem<SpawnEggItem> DRAUGR_SPAWN_EGG =
            ITEMS.registerItem("draugr_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.DRAUGR.get())));
    public static final DeferredItem<SpawnEggItem> WATER_GHOST_SPAWN_EGG =
            ITEMS.registerItem("water_ghost_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.WATER_GHOST.get())));

    /** 번개를 두른 깃털 (하피의 깃털 + 라이주의 꼬리): 네더라이트급, 하피의 깃털로 고친다.
     *  투구 마비가 쌓일 확률 절반, 갑옷·바지 번개 피해 -50%씩 (둘 다면 청룡의 번개 두르기 차단), 신발 느린 낙하·가벼운 착지. */
    public static final TagKey<Item> STORM_FEATHER_REPAIR = TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_storm_feather_armor"));
    /** 2026-12-17 사용자: 폭풍 바지는 하늘 깃털 바지(5, 강도 1)보다, 번개폭풍 바지는 라이주 가죽 바지(6, 강도 2)보다 약하게. */
    public static final ArmorMaterial STORM_FEATHER_MATERIAL = legsArmor("storm_feather", STORM_FEATHER_REPAIR, 22, 4, 0.5f, 20);
    public static final ArmorMaterial THUNDER_STORM_FEATHER_MATERIAL = legsArmor("storm_feather", STORM_FEATHER_REPAIR, 30, 5, 1.5f, 15);
    public static final DeferredItem<TooltipItem> STORM_FEATHER_LEGGINGS = stormPiece("storm_feather_leggings", ArmorType.LEGGINGS);
    /** 번개폭풍의 하늘깃털바지: 폭풍의 하늘깃털바지 + 뇌수의 번개 구슬 (대장장이 작업대). 번개 막기는 같다. */
    public static final DeferredItem<TooltipItem> THUNDER_STORM_FEATHER_LEGGINGS = ITEMS.registerItem("thunder_storm_feather_leggings",
            props -> new TooltipItem(props, "thunder_storm_feather_leggings", 2),
            props -> props.humanoidArmor(THUNDER_STORM_FEATHER_MATERIAL, ArmorType.LEGGINGS).rarity(Rarity.EPIC).fireResistant());

    /** 바지 하나만 쓰는 재질: 바지 방어 legs, 나머지 칸은 비슷한 비율로. */
    private static ArmorMaterial legsArmor(String asset, TagKey<Item> repair, int durability, int legs, float tough, int enchant) {
        java.util.Map<ArmorType, Integer> defense = new java.util.EnumMap<>(ArmorType.class);
        defense.put(ArmorType.BOOTS, Math.max(1, legs / 2));
        defense.put(ArmorType.LEGGINGS, legs);
        defense.put(ArmorType.CHESTPLATE, legs + 1);
        defense.put(ArmorType.HELMET, Math.max(1, legs / 2));
        defense.put(ArmorType.BODY, legs + 3);
        return new ArmorMaterial(durability, defense, enchant, SoundEvents.ARMOR_EQUIP_ELYTRA, tough, 0.0f, repair,
                ResourceKey.create(EquipmentAssets.ROOT_ID, AnimalFolklore.id(asset)));
    }

    private static DeferredItem<TooltipItem> stormPiece(String name, ArmorType type) {
        return ITEMS.registerItem(name, props -> new TooltipItem(props, name, 2), props -> {
            Item.Properties p = props.humanoidArmor(STORM_FEATHER_MATERIAL, type).rarity(Rarity.RARE).fireResistant();
            if (type == ArmorType.BOOTS) {
                // 신발: 가벼운 착지 (안전한 낙하 거리 +6, 낙하 피해 절반). 느린 낙하는 RelicEvents에서.
                p = p.attributes(bootsWith(
                        net.minecraft.world.entity.ai.attributes.Attributes.SAFE_FALL_DISTANCE, AnimalFolklore.id("storm_feather_boots_fall"), 6.0,
                        net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE,
                        net.minecraft.world.entity.ai.attributes.Attributes.FALL_DAMAGE_MULTIPLIER, AnimalFolklore.id("storm_feather_boots_landing"), -0.5,
                        net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
            return p;
        });
    }

    /** 네더라이트급 신발 기본 능력치에 두 가지를 덧붙인다. */
    private static net.minecraft.world.item.component.ItemAttributeModifiers bootsWith(
            net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a1, net.minecraft.resources.Identifier id1, double v1,
            net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation o1,
            net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a2, net.minecraft.resources.Identifier id2, double v2,
            net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation o2) {
        net.minecraft.world.entity.EquipmentSlotGroup feet = net.minecraft.world.entity.EquipmentSlotGroup.FEET;
        net.minecraft.resources.Identifier armor = net.minecraft.resources.Identifier.withDefaultNamespace("armor.boots");
        var add = net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE;
        return net.minecraft.world.item.component.ItemAttributeModifiers.builder()
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR, new net.minecraft.world.entity.ai.attributes.AttributeModifier(armor, 3.0, add), feet)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS, new net.minecraft.world.entity.ai.attributes.AttributeModifier(armor, 3.5, add), feet)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, new net.minecraft.world.entity.ai.attributes.AttributeModifier(armor, 0.1, add), feet)
                .add(a1, new net.minecraft.world.entity.ai.attributes.AttributeModifier(id1, v1, o1), feet)
                .add(a2, new net.minecraft.world.entity.ai.attributes.AttributeModifier(id2, v2, o2), feet)
                .build();
    }

    // ---- 청룡 쪽 상급 엘리트 재료 ----
    /** 라이주의 꼬리: 번개를 두른 깃털 방어구(가장자리)·번개를 두른 바람의 검 재료. */
    public static final DeferredItem<Item> RAIJU_TAIL = ITEMS.registerSimpleItem("raiju_tail");
    /** 하피의 깃털: 번개를 두른 깃털 방어구(모서리) 재료·수리. */
    public static final DeferredItem<Item> HARPY_FEATHER = ITEMS.registerSimpleItem("harpy_feather");
    /** 하피의 발톱: 번개를 두른 바람의 검 재료. */
    public static final DeferredItem<Item> HARPY_TALON = ITEMS.registerSimpleItem("harpy_talon");
    /** 번개를 두른 바람의 검: 다이아몬드 검(피해 7) + 벨 때마다 번개 피해 4·바람에 밀침·마비 25%. */
    public static final DeferredItem<TooltipItem> STORM_WIND_SWORD = ITEMS.registerItem("storm_wind_sword",
            props -> new TooltipItem(props, "storm_wind_sword", 2), props -> props.sword(net.minecraft.world.item.ToolMaterial.NETHERITE, 5.0f, -2.4f).fireResistant().rarity(Rarity.RARE));

    public static final DeferredItem<SpawnEggItem> RAIJU_SPAWN_EGG =
            ITEMS.registerItem("raiju_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.RAIJU.get())));
    public static final DeferredItem<SpawnEggItem> HARPY_SPAWN_EGG =
            ITEMS.registerItem("harpy_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.HARPY.get())));

    // ---- 폴루드니차 ----
    /** 피 묻은 낫: 철 검보다 빠르고 약하다 (피해 4.5, 속도 2.1). 우클릭으로 3x3 다 자란 작물을 거두고 다시 심는다. */
    public static final DeferredItem<com.example.animalfolklore.item.BloodySickleItem> BLOODY_SICKLE = ITEMS.registerItem("bloody_sickle",
            com.example.animalfolklore.item.BloodySickleItem::new, props -> props.sword(net.minecraft.world.item.ToolMaterial.IRON, 1.5f, -1.9f));
    public static final DeferredItem<SpawnEggItem> POLUDNITSA_SPAWN_EGG =
            ITEMS.registerItem("poludnitsa_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.POLUDNITSA.get())));

    /** 하위 신수 방어구: 네더라이트 + 하위 신수의 혼. 방어는 네더라이트와 같고(3·8·6·3) 강도 3.5, 내구도 40배, 마법부여 16. */
    private static ArmorMaterial wardArmor(String asset, TagKey<Item> repair) {
        java.util.Map<ArmorType, Integer> defense = new java.util.EnumMap<>(ArmorType.class);
        defense.put(ArmorType.BOOTS, 3);
        defense.put(ArmorType.LEGGINGS, 6);
        defense.put(ArmorType.CHESTPLATE, 8);
        defense.put(ArmorType.HELMET, 3);
        defense.put(ArmorType.BODY, 11);
        return new ArmorMaterial(40, defense, 16, SoundEvents.ARMOR_EQUIP_NETHERITE, 3.5f, 0.1f, repair,
                ResourceKey.create(EquipmentAssets.ROOT_ID, AnimalFolklore.id(asset)));
    }

    private static DeferredItem<TooltipItem> wardPiece(String name, ArmorMaterial material, ArmorType type, boolean fireproof) {
        return ITEMS.registerItem(name, props -> new TooltipItem(props, name.startsWith("heatproof") ? "heatproof_scale_armor" : "bristle_fur_armor", 3),
                props -> {
                    return props.humanoidArmor(material, type).rarity(Rarity.RARE).fireResistant();   // 네더라이트에서 진화
                });
    }

    /** 행운의 뿔 부적: 장신구 부적 칸. 늘 행운 I. */
    public static final DeferredItem<TooltipItem> LUCKY_ANTLER_CHARM = ITEMS.registerItem("lucky_antler_charm",
            props -> new TooltipItem(props, "lucky_antler_charm", 3), props -> props.stacksTo(1));



    /** 저주받은 손톱 칼: 철 검보다 조금 강하다(피해 7). 밤에만 벤 상대를 잠깐 굳히고 눈을 가린다, 대가는 허기. */
    public static final DeferredItem<TooltipItem> CURSED_CLAW_BLADE = ITEMS.registerItem("cursed_claw_blade",
            props -> new TooltipItem(props, "cursed_claw_blade", 3), props -> props.sword(CLAW_MATERIAL, 4.0f, -2.4f));

    /** 죄악의 구슬: 일곱 일반급 몬스터의 재료를 묶은 섬뜩한 구슬. 사신의 낫 재료. */
    public static final DeferredItem<TooltipItem> SIN_ORB = ITEMS.registerItem("sin_orb",
            props -> new TooltipItem(props, "sin_orb", 2), props -> props.stacksTo(16).rarity(net.minecraft.world.item.Rarity.EPIC));
    public static final TagKey<Item> REAPER_SCYTHE_REPAIR = TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_reaper_scythe"));
    public static final ToolMaterial REAPER_MATERIAL =
            new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2031, 8.0f, 0.0f, 15, REAPER_SCYTHE_REPAIR);
    /** 사신의 낫: 공격 10, 도끼 속도(1.0). 맞은 적에게 시듦 10초, 휘두를 때마다 내 체력 1 (RelicEvents). */
    public static final DeferredItem<TooltipItem> REAPER_SCYTHE = ITEMS.registerItem("reaper_scythe",
            props -> new TooltipItem(props, "reaper_scythe", 3), props -> props.sword(REAPER_MATERIAL, 9.0f, -3.0f).rarity(net.minecraft.world.item.Rarity.EPIC));

    /** 짚: 밀에서 얻는다. 초가 지붕의 재료. */
    public static final DeferredItem<Item> STRAW = ITEMS.registerSimpleItem("straw");

    /** 불사조 깃털: 길들인 불사조가 가끔 떨군다. 화로 연료(블레이즈 막대 1개분), 나중에 총기 모드 소이탄 재료. */
    public static final DeferredItem<Item> PHOENIX_FEATHER = ITEMS.registerSimpleItem("phoenix_feather",
            props -> props.fireResistant());

    /**
     * 불사의 환단: 달콤한 열매·발광 열매·꿀로 빚은 붉은 환단. 은은하게 빛난다.
     * 불사조에게 먹이면 길들이거나 치료하고, 사람이 먹으면 재생 II(8초) — 배가 불러도 먹을 수 있다.
     */
    public static final DeferredItem<Item> PHOENIX_TREAT = ITEMS.registerSimpleItem("phoenix_treat",
            props -> props.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.6f).alwaysEdible().build(),
                            Consumables.defaultFood()
                                    .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 1)))
                                    .build()));

    /** 아침 이슬: 맑은 날 새벽에 빈 유리병으로 풀·꽃·나뭇잎을 우클릭해 받는다. 조합하면 유리병이 남는다. */
    public static final DeferredItem<Item> MORNING_DEW = ITEMS.registerSimpleItem("morning_dew",
            props -> props.stacksTo(16).craftRemainder(Items.GLASS_BOTTLE));

    /** 새벽의 정수: 새벽하늘 빛깔(파랑·분홍 염료, 금괴) + 아침 이슬 + 해바라기 + 발광석(떠오르는 해). 불의 정수의 재료. */
    public static final DeferredItem<Item> DAWN_ESSENCE = ITEMS.registerSimpleItem("dawn_essence",
            props -> props.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    /** 불의 정수: 블레이즈 가루·석탄(목탄)·새벽의 정수에 불사의 환단을 넣어 만든다. 길들인 불사조에게 먹이면 진 각성. */
    public static final DeferredItem<Item> FIRE_ESSENCE = ITEMS.registerSimpleItem("fire_essence",
            props -> props.fireResistant().component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    /** 불사조 날개의 겉모습(등에 그려지는 날개 텍스처): assets/animalfolklore/equipment/phoenix_wings.json */
    public static final ResourceKey<EquipmentAsset> PHOENIX_WINGS_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, AnimalFolklore.id("phoenix_wings"));
    public static final TagKey<Item> PHOENIX_WINGS_REPAIR = TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_phoenix_wings"));

    /**
     * 불사조 날개: 겉날개 + 불사조 깃털 8개. 가슴 칸에 입는 겉날개로, 내구도 2배·용암에 타지 않고 불사조 깃털로 고친다.
     * 활공 중 불꽃 자취와 화염 저항, 스페이스로 날갯짓 가속 (RelicEvents).
     */
    public static final DeferredItem<TooltipItem> PHOENIX_WINGS = ITEMS.registerItem("phoenix_wings",
            props -> new TooltipItem(props, "phoenix_wings", 4),
            props -> props.durability(864).rarity(Rarity.EPIC).fireResistant()
                    .component(DataComponents.GLIDER, Unit.INSTANCE)
                    .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.CHEST)
                            .setEquipSound(SoundEvents.ARMOR_EQUIP_ELYTRA)
                            .setAsset(PHOENIX_WINGS_ASSET)
                            .setDamageOnHurt(false)
                            .build())
                    .repairable(PHOENIX_WINGS_REPAIR));

    /** 불사조의 재: 환생 대기 중에 쓰러진 불사조가 남긴다. 땅에 쓰면 다시 태어난다. */
    public static final DeferredItem<PhoenixAshesItem> PHOENIX_ASHES = ITEMS.registerItem("phoenix_ashes",
            PhoenixAshesItem::new, props -> props.stacksTo(1).fireResistant());

    /** 부적: 노란 종이에 붉은 주사(레드스톤)와 먹물로 쓴 부적. 강시 이마에 붙이면(우클릭) 굳는다. */
    public static final DeferredItem<Item> TALISMAN = ITEMS.registerSimpleItem("talisman", props -> props.stacksTo(16));

    // ---- 한옥 건축 블록 ----

    public static final DeferredItem<BlockItem> GIWA_TILES = ITEMS.registerSimpleBlockItem("giwa_tiles", ModBlocks.GIWA_TILES);
    public static final DeferredItem<BlockItem> GIWA_TILE_STAIRS = ITEMS.registerSimpleBlockItem("giwa_tile_stairs", ModBlocks.GIWA_TILE_STAIRS);
    public static final DeferredItem<BlockItem> GIWA_TILE_SLAB = ITEMS.registerSimpleBlockItem("giwa_tile_slab", ModBlocks.GIWA_TILE_SLAB);
    public static final DeferredItem<BlockItem> THATCH = ITEMS.registerSimpleBlockItem("thatch", ModBlocks.THATCH);
    public static final DeferredItem<BlockItem> THATCH_STAIRS = ITEMS.registerSimpleBlockItem("thatch_stairs", ModBlocks.THATCH_STAIRS);
    public static final DeferredItem<BlockItem> THATCH_SLAB = ITEMS.registerSimpleBlockItem("thatch_slab", ModBlocks.THATCH_SLAB);

    // ---- 생성 알 (엔티티 타입은 람다 안에서 꺼내야 등록 순서 문제가 없다) ----

    public static final DeferredItem<SpawnEggItem> CHUPACABRA_SPAWN_EGG =
            ITEMS.registerItem("chupacabra_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.CHUPACABRA.get())));

    /** 해태 생성 알: 놓은 자리를 석단 삼아 석상 상태로 생긴다. */
    public static final DeferredItem<SpawnEggItem> HAETAE_SPAWN_EGG =
            ITEMS.registerItem("haetae_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.HAETAE.get())));

    public static final DeferredItem<SpawnEggItem> PHOENIX_SPAWN_EGG =
            ITEMS.registerItem("phoenix_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.PHOENIX.get())));

    public static final DeferredItem<SpawnEggItem> JIANGSHI_SPAWN_EGG =
            ITEMS.registerItem("jiangshi_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.JIANGSHI.get())));

    public static final DeferredItem<SpawnEggItem> REDCAP_SPAWN_EGG =
            ITEMS.registerItem("redcap_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.REDCAP.get())));

    public static final DeferredItem<SpawnEggItem> DOKKAEBI_FIRE_SPAWN_EGG =
            ITEMS.registerItem("dokkaebi_fire_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.DOKKAEBI_FIRE.get())));
    public static final DeferredItem<SpawnEggItem> KAPPA_SPAWN_EGG =
            ITEMS.registerItem("kappa_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.KAPPA.get())));
    public static final DeferredItem<SpawnEggItem> EODUKSHINI_SPAWN_EGG =
            ITEMS.registerItem("eodukshini_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.EODUKSHINI.get())));
    public static final DeferredItem<SpawnEggItem> JACKALOPE_SPAWN_EGG =
            ITEMS.registerItem("jackalope_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.JACKALOPE.get())));

    public static final DeferredItem<SpawnEggItem> BULGASARI_SPAWN_EGG =
            ITEMS.registerItem("bulgasari_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.BULGASARI.get())));

    public static final DeferredItem<SpawnEggItem> FIRE_RAT_SPAWN_EGG =
            ITEMS.registerItem("fire_rat_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.FIRE_RAT.get())));
    public static final DeferredItem<SpawnEggItem> SALAMANDER_SPAWN_EGG =
            ITEMS.registerItem("salamander_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.SALAMANDER.get())));

    public static final DeferredItem<SpawnEggItem> BLACK_TORTOISE_SPAWN_EGG =
            ITEMS.registerItem("black_tortoise_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.BLACK_TORTOISE.get())));

    public static final DeferredItem<SpawnEggItem> WHITE_TIGER_SPAWN_EGG =
            ITEMS.registerItem("white_tiger_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.WHITE_TIGER.get())));

    public static final DeferredItem<SpawnEggItem> JANGSANBEOM_SPAWN_EGG =
            ITEMS.registerItem("jangsanbeom_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.JANGSANBEOM.get())));

    public static final DeferredItem<SpawnEggItem> AZURE_DRAGON_SPAWN_EGG =
            ITEMS.registerItem("azure_dragon_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.AZURE_DRAGON.get())));

    public static final DeferredItem<SpawnEggItem> VERMILION_BIRD_SPAWN_EGG =
            ITEMS.registerItem("vermilion_bird_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.VERMILION_BIRD.get())));

    // ---- 동물설화 전용 탭 ----

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.animalfolklore"))
            .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
            .icon(() -> CHUPACABRA_FANG.get().getDefaultInstance())
            .displayItems((parameters, output) -> fillAll(CreativeTabSort.only(output, CreativeTabSort.Kind.MAIN)))
            .build());

    /** 무기·방어구·도구. */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> GEAR_TAB = TABS.register("gear", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.animalfolklore.gear"))
            .withTabsBefore(MAIN_TAB.getKey())
            .icon(() -> com.example.animalfolklore.norse.NorseRegistry.MJOLNIR.get().getDefaultInstance())
            .displayItems((parameters, output) -> fillAll(CreativeTabSort.only(output, CreativeTabSort.Kind.GEAR)))
            .build());

    /** 스폰 알: 등급순. */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EGG_TAB = TABS.register("spawn_eggs", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.animalfolklore.spawn_eggs"))
            .withTabsBefore(GEAR_TAB.getKey())
            .icon(() -> HAETAE_SPAWN_EGG.get().getDefaultInstance())
            .displayItems((parameters, output) -> CreativeTabSort.spawnEggs(output))
            .build());

    /** 개발용: 탭에 나오는 순서 그대로 아이템 id 를 넘긴다 (엑셀 정리표 순서 맞춤). */
    public static void dumpTab(CreativeModeTab.Output out, CreativeTabSort.Kind kind) {
        fillAll(CreativeTabSort.only(out, kind));
    }

    /** 모드의 모든 아이템 (탭마다 걸러 쓴다). */
    private static void fillAll(CreativeModeTab.Output output) {
                output.accept(VERMILION_BIRD_SPAWN_EGG.get());
                output.accept(BLACK_TORTOISE_SPAWN_EGG.get());
                output.accept(WHITE_TIGER_SPAWN_EGG.get());
                output.accept(AZURE_DRAGON_SPAWN_EGG.get());
                output.accept(VERMILION_ALTAR.get());
                output.accept(VERMILION_SPIRIT.get());
                output.accept(VERMILION_PLUME.get());
                output.accept(BLACK_TORTOISE_ALTAR.get());
                output.accept(BLACK_TORTOISE_SPIRIT.get());
                output.accept(BLACK_TORTOISE_SHELL.get());
                output.accept(WHITE_TIGER_ALTAR.get());
                output.accept(WHITE_TIGER_SPIRIT.get());
                output.accept(WHITE_TIGER_CLAW.get());
                output.accept(AZURE_DRAGON_ALTAR.get());
                output.accept(AZURE_DRAGON_SPIRIT.get());
                output.accept(AZURE_DRAGON_SCALE.get());
                output.accept(HAETAE_SPAWN_EGG.get());
                output.accept(BULGASARI_SPAWN_EGG.get());
                output.accept(PHOENIX_SPAWN_EGG.get());
                output.accept(CHUPACABRA_SPAWN_EGG.get());
                output.accept(JIANGSHI_SPAWN_EGG.get());
                output.accept(REDCAP_SPAWN_EGG.get());
                output.accept(DOKKAEBI_FIRE_SPAWN_EGG.get());
                output.accept(KAPPA_SPAWN_EGG.get());
                output.accept(EODUKSHINI_SPAWN_EGG.get());
                output.accept(JACKALOPE_SPAWN_EGG.get());
                output.accept(FIRE_RAT_SPAWN_EGG.get());
                output.accept(JANGSANBEOM_SPAWN_EGG.get());
                output.accept(SALAMANDER_SPAWN_EGG.get());
                output.accept(CHUPACABRA_FANG.get());
                output.accept(TALISMAN.get());
                output.accept(HAETAE_MANE.get());
                output.accept(BLUE_EMBER.get());
                output.accept(SHADOW_FRAGMENT.get());
                output.accept(JACKALOPE_ANTLER.get());
                output.accept(IRON_BRISTLE.get());
                output.accept(FIRE_RAT_FUR.get());
                output.accept(JANGSANBEOM_FUR.get());
                output.accept(SALAMANDER_SCALE.get());
                output.accept(JIANGSHI_CLAW.get());
                output.accept(CHUPACABRA_NECKLACE.get());
                output.accept(REDCAP_BOOTS.get());
                output.accept(KAPPA_DISH.get());
                output.accept(SHADOW_CLOAK.get());
                output.accept(LUCKY_ANTLER_CHARM.get());
                output.accept(HAETAE_NECKLACE.get());
                output.accept(CURSED_CLAW_BLADE.get());
                output.accept(REAPER_SCYTHE.get());
                output.accept(SIN_ORB.get());
                output.accept(HEATPROOF_SCALE_CHESTPLATE.get());
                output.accept(BRISTLE_FUR_BOOTS.get());
                output.accept(FLOWING_FROST_HELMET.get());
                output.accept(BLAZING_HEATPROOF_SCALE_CHESTPLATE.get());
                output.accept(EARTH_FROST_HELMET.get());
                output.accept(LUWU_BRISTLE_FUR_BOOTS.get());
                output.accept(FROZEN_ARMOR_SHARD.get());
                output.accept(FROST_BONE.get());
                output.accept(SOAKED_SOBOK.get());
                output.accept(FROST_DIAMOND_SWORD.get());
                output.accept(DRAUGR_SPAWN_EGG.get());
                output.accept(WATER_GHOST_SPAWN_EGG.get());
                output.accept(STORM_FEATHER_LEGGINGS.get());
                output.accept(THUNDER_STORM_FEATHER_LEGGINGS.get());
                output.accept(RAIJU_TAIL.get());
                output.accept(HARPY_FEATHER.get());
                output.accept(HARPY_TALON.get());
                output.accept(STORM_WIND_SWORD.get());
                output.accept(RAIJU_SPAWN_EGG.get());
                output.accept(HARPY_SPAWN_EGG.get());
                output.accept(BLOODY_SICKLE.get());
                output.accept(POLUDNITSA_SPAWN_EGG.get());
                output.accept(PHOENIX_WINGS.get());
                output.accept(PHOENIX_TREAT.get());
                output.accept(MORNING_DEW.get());
                output.accept(DAWN_ESSENCE.get());
                output.accept(FIRE_ESSENCE.get());
                output.accept(PHOENIX_FEATHER.get());
                output.accept(PHOENIX_ASHES.get());
                output.accept(STRAW.get());
                output.accept(WILD_GINSENG.get());
                output.accept(PEACH_OF_IMMORTALITY.get());
                output.accept(ELIXIR_OF_LIFE.get());
                output.accept(GIWA_TILES.get());
                output.accept(GIWA_TILE_STAIRS.get());
                output.accept(GIWA_TILE_SLAB.get());
                output.accept(THATCH.get());
                output.accept(THATCH_STAIRS.get());
                output.accept(THATCH_SLAB.get());
                for (var it : com.example.animalfolklore.sea.SeaMobs.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.palace.PalaceRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.mushroom.MushroomRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.ghoul.GhoulRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.nightfolk.NightfolkRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.kfolk.KfolkRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.vermin.VerminRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.folkgear.FolkGearRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.craft.CraftRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.craft.SkyRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.craft.GuardianLineRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.fiend.FiendRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.wfolk.WfolkRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.norse.NorseRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.norse.dvergr.DvergrRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.ancient.AncientRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.kelite.KeliteRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.uelite.UeliteRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.legend.LegendRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.beast.BeastRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.peril.PerilRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.friend.FriendRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.qilin.QilinRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.gear.GearRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.gear.BeastGear.all()) output.accept(it.get());
                for (var it : com.example.animalfolklore.gear.MythicGear.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.pet.PetRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.aspido.AspidoRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.kraken.KrakenRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.imugi.ImugiRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.midboss.MidbossRegistry.tabItems()) output.accept(it.get());
                for (var it : com.example.animalfolklore.caleuche.CaleucheRegistry.tabItems()) output.accept(it.get());
                output.accept(com.example.animalfolklore.ship.ShipRegistry.SAIL_CLOTH_ITEM.get());
                output.accept(com.example.animalfolklore.ship.ShipRegistry.RED_SAIL_CLOTH_ITEM.get());
                output.accept(com.example.animalfolklore.kelite.KeliteRegistry.YONGMA_DRAGON_BARDING.get());
                output.accept(com.example.animalfolklore.kelite.KeliteRegistry.SLEIPNIR_RUNE_BARDING.get());
                output.accept(com.example.animalfolklore.ship.ShipRegistry.SHIP_BOW.get());
                output.accept(com.example.animalfolklore.ship.ShipRegistry.SHIP_CABIN.get());
                output.accept(com.example.animalfolklore.ship.ShipRegistry.SHIP_STERN.get());
                output.accept(com.example.animalfolklore.ship.ShipRegistry.SAILBOAT_CAPSULE.get());
                output.accept(com.example.animalfolklore.ship.ShipRegistry.GALLEON_CAPSULE.get());
                output.accept(com.example.animalfolklore.ship.ShipRegistry.TURTLE_SHIP_CAPSULE.get());
                output.accept(com.example.animalfolklore.ship.ShipRegistry.SHIP_CANNON_ITEM.get());
                output.accept(com.example.animalfolklore.ship.ShipRegistry.CANNONBALL.get());
    }


    private ModItems() {}

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
    }

    private static void addToVanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(HAETAE_SPAWN_EGG);
            event.accept(PHOENIX_SPAWN_EGG);
            event.accept(CHUPACABRA_SPAWN_EGG);
            event.accept(JIANGSHI_SPAWN_EGG);
            event.accept(REDCAP_SPAWN_EGG);
            event.accept(DOKKAEBI_FIRE_SPAWN_EGG);
            event.accept(KAPPA_SPAWN_EGG);
            event.accept(EODUKSHINI_SPAWN_EGG);
            event.accept(JACKALOPE_SPAWN_EGG);
            event.accept(BULGASARI_SPAWN_EGG);
            event.accept(VERMILION_BIRD_SPAWN_EGG);
            event.accept(BLACK_TORTOISE_SPAWN_EGG);
            event.accept(WHITE_TIGER_SPAWN_EGG);
            event.accept(AZURE_DRAGON_SPAWN_EGG);
            event.accept(FIRE_RAT_SPAWN_EGG);
            event.accept(JANGSANBEOM_SPAWN_EGG);
            event.accept(SALAMANDER_SPAWN_EGG);
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(CHUPACABRA_FANG);
            event.accept(TALISMAN);
            event.accept(HAETAE_MANE);
            event.accept(BLUE_EMBER);
            event.accept(SHADOW_FRAGMENT);
            event.accept(JACKALOPE_ANTLER);
            event.accept(IRON_BRISTLE);
            event.accept(FIRE_RAT_FUR);
            event.accept(JANGSANBEOM_FUR);
            event.accept(SALAMANDER_SCALE);
            event.accept(JIANGSHI_CLAW);
            event.accept(PHOENIX_TREAT);
            event.accept(MORNING_DEW);
            event.accept(DAWN_ESSENCE);
            event.accept(FIRE_ESSENCE);
            event.accept(PHOENIX_FEATHER);
            event.accept(STRAW);
        } else if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(WILD_GINSENG);
            event.accept(PEACH_OF_IMMORTALITY);
            event.accept(ELIXIR_OF_LIFE);
        } else if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(CURSED_CLAW_BLADE);
            event.accept(HEATPROOF_SCALE_CHESTPLATE);
            event.accept(BRISTLE_FUR_BOOTS);
            event.accept(FLOWING_FROST_HELMET);
            event.accept(BLAZING_HEATPROOF_SCALE_CHESTPLATE);
            event.accept(EARTH_FROST_HELMET);
            event.accept(LUWU_BRISTLE_FUR_BOOTS);
            event.accept(FROZEN_ARMOR_SHARD);
            event.accept(FROST_BONE);
            event.accept(SOAKED_SOBOK);
            event.accept(FROST_DIAMOND_SWORD);
            event.accept(DRAUGR_SPAWN_EGG);
            event.accept(WATER_GHOST_SPAWN_EGG);
            event.accept(STORM_FEATHER_LEGGINGS);
            event.accept(THUNDER_STORM_FEATHER_LEGGINGS);
            event.accept(RAIJU_TAIL);
            event.accept(HARPY_FEATHER);
            event.accept(HARPY_TALON);
            event.accept(STORM_WIND_SWORD);
            event.accept(RAIJU_SPAWN_EGG);
            event.accept(HARPY_SPAWN_EGG);
            event.accept(BLOODY_SICKLE);
            event.accept(POLUDNITSA_SPAWN_EGG);
            event.accept(PHOENIX_WINGS);
            event.accept(CHUPACABRA_NECKLACE);
            event.accept(REDCAP_BOOTS);
            event.accept(KAPPA_DISH);
            event.accept(SIN_ORB);
            event.accept(REAPER_SCYTHE);
            event.accept(SHADOW_CLOAK);
            event.accept(LUCKY_ANTLER_CHARM);
            event.accept(HAETAE_NECKLACE);
        } else if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(GIWA_TILES);
            event.accept(GIWA_TILE_STAIRS);
            event.accept(GIWA_TILE_SLAB);
            event.accept(THATCH);
            event.accept(THATCH_STAIRS);
            event.accept(THATCH_SLAB);
        }
    }
}
