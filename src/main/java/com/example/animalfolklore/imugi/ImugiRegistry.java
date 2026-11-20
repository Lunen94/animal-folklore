package com.example.animalfolklore.imugi;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModBlocks;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import com.example.animalfolklore.registry.ModStructures;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** 이무기 (사방신급 보스) · 신룡 · 이무기 장비 · 신역의 제단. */
public final class ImugiRegistry {
    private ImugiRegistry() {}

    public static final DeferredHolder<EntityType<?>, EntityType<ImugiEntity>> IMUGI =
            ModEntities.ENTITY_TYPES.registerEntityType("imugi", ImugiEntity::new, MobCategory.MISC,
                    b -> b.sized(2.2f, 2.0f).eyeHeight(1.5f).clientTrackingRange(12));
    public static final DeferredHolder<EntityType<?>, EntityType<DivineDragonEntity>> DIVINE_DRAGON =
            ModEntities.ENTITY_TYPES.registerEntityType("divine_dragon", DivineDragonEntity::new, MobCategory.MISC,
                    b -> b.sized(4.0f, 4.0f).eyeHeight(2.0f).clientTrackingRange(16));

    public static final DeferredItem<TooltipItem> IMUGI_FANG = ModItems.ITEMS.registerItem("imugi_fang",
            p -> new TooltipItem(p, "imugi_fang", 1), p -> p.rarity(Rarity.EPIC));
    public static final DeferredItem<TooltipItem> IMUGI_HIDE = ModItems.ITEMS.registerItem("imugi_hide",
            p -> new TooltipItem(p, "imugi_hide", 1), p -> p.rarity(Rarity.EPIC));

    // ---- 이무기 장비: 네더라이트 장비 + 이무기 재료 (대장장이 작업대)
    public static final ToolMaterial IMUGI_TOOL = new ToolMaterial(net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2600, 9.0f, 4.0f, 18,
            TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_imugi_gear")));
    /** 이무기 독니검 (10): 벨 때마다 독 II 5초, 이미 중독된 상대에게 +4 (언데드는 시듦). */
    public static final DeferredItem<TooltipItem> IMUGI_FANG_SWORD = ModItems.ITEMS.registerItem("imugi_fang_sword",
            p -> new TooltipItem(p, "imugi_fang_sword", 2), p -> p.sword(IMUGI_TOOL, 5.0f, -2.4f).fireResistant().rarity(Rarity.EPIC));

    private static final ResourceKey<EquipmentAsset> IMUGI_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, AnimalFolklore.id("imugi"));
    private static final ArmorMaterial IMUGI_ARMOR = material();

    private static ArmorMaterial material() {
        Map<ArmorType, Integer> d = new EnumMap<>(ArmorType.class);
        d.put(ArmorType.HELMET, 3);
        d.put(ArmorType.CHESTPLATE, 8);
        d.put(ArmorType.LEGGINGS, 6);
        d.put(ArmorType.BOOTS, 3);
        d.put(ArmorType.BODY, 11);
        return new ArmorMaterial(40, d, 18, SoundEvents.ARMOR_EQUIP_LEATHER, 3.5f, 0.1f,
                TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_imugi_gear")), IMUGI_ASSET);
    }

    /** 투구: 물속이 밝게 보인다. 갑옷: 독 면역. 각반: 물속에서 빨리 헤엄친다. 장화: 물속에서 땅처럼 걷는다. */
    public static final DeferredItem<TooltipItem> IMUGI_HELMET = piece("imugi_helmet", ArmorType.HELMET);
    public static final DeferredItem<TooltipItem> IMUGI_CHESTPLATE = piece("imugi_chestplate", ArmorType.CHESTPLATE);
    public static final DeferredItem<TooltipItem> IMUGI_LEGGINGS = piece("imugi_leggings", ArmorType.LEGGINGS);
    public static final DeferredItem<TooltipItem> IMUGI_BOOTS = piece("imugi_boots", ArmorType.BOOTS);

    private static DeferredItem<TooltipItem> piece(String name, ArmorType type) {
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, 2), p -> {
            Item.Properties q = p.humanoidArmor(IMUGI_ARMOR, type).rarity(Rarity.EPIC).fireResistant();
            if (type == ArmorType.BOOTS) {
                EquipmentSlotGroup g = EquipmentSlotGroup.FEET;
                var add = AttributeModifier.Operation.ADD_VALUE;
                net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.withDefaultNamespace("armor.boots");
                q = q.attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ARMOR, new AttributeModifier(id, 3, add), g)
                        .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, 3.5, add), g)
                        .add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, 0.1, add), g)
                        .add(Attributes.WATER_MOVEMENT_EFFICIENCY, new AttributeModifier(AnimalFolklore.id("imugi_boots_water"), 1.0, add), g)
                        .build());
            }
            return q;
        });
    }

    public static boolean wears(LivingEntity e, EquipmentSlot slot, DeferredItem<TooltipItem> item) {
        ItemStack s = e.getItemBySlot(slot);
        return s.is(item.get());
    }

    // ---- 이무기의 소 (폭포 아래 호수)
    public static final DeferredHolder<StructureType<?>, StructureType<ImugiPoolStructure>> IMUGI_POOL =
            ModStructures.STRUCTURE_TYPES.register("imugi_pool", () -> () -> ImugiPoolStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> IMUGI_POOL_PIECE =
            ModStructures.PIECE_TYPES.register("imugi_pool", () -> (StructurePieceType.ContextlessType) ImugiPoolPiece::new);
    /** 용소의 심장: 호수 바닥 한가운데 (부술 수 없다). */
    public static final DeferredBlock<ImugiPoolHeartBlock> IMUGI_POOL_HEART = ModBlocks.BLOCKS.registerBlock("imugi_pool_heart", ImugiPoolHeartBlock::new,
            p -> p.mapColor(MapColor.WATER).strength(-1.0f, 3600000.0f).noLootTable().sound(SoundType.STONE));

    // ---- 신역의 제단
    public static final DeferredBlock<SanctuaryAltarBlock> SANCTUARY_ALTAR = ModBlocks.BLOCKS.registerBlock("sanctuary_altar", SanctuaryAltarBlock::new,
            p -> p.mapColor(MapColor.GOLD).strength(5.0f, 1200.0f).requiresCorrectToolForDrops().lightLevel(s -> 15)
                    .sound(SoundType.AMETHYST).noOcclusion());
    public static final DeferredItem<BlockItem> SANCTUARY_ALTAR_ITEM = ModItems.ITEMS.registerSimpleBlockItem("sanctuary_altar", SANCTUARY_ALTAR,
            p -> p.rarity(Rarity.EPIC).fireResistant());

    public static final DeferredItem<SpawnEggItem> IMUGI_EGG = ModItems.ITEMS.registerItem("imugi_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(IMUGI.get())));
    public static final DeferredItem<SpawnEggItem> DIVINE_DRAGON_EGG = ModItems.ITEMS.registerItem("divine_dragon_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(DIVINE_DRAGON.get())));

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(IMUGI_EGG, DIVINE_DRAGON_EGG, IMUGI_FANG, IMUGI_HIDE, IMUGI_FANG_SWORD, IMUGI_HELMET, IMUGI_CHESTPLATE, IMUGI_LEGGINGS,
                IMUGI_BOOTS, SANCTUARY_ALTAR_ITEM);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(IMUGI.get(), ImugiEntity.createAttributes().build());
            e.put(DIVINE_DRAGON.get(), DivineDragonEntity.createAttributes().build());
        });
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.SPAWN_EGGS) { e.accept(IMUGI_EGG); e.accept(DIVINE_DRAGON_EGG); }
            else if (e.getTabKey() == CreativeModeTabs.COMBAT) {
                e.accept(IMUGI_FANG_SWORD); e.accept(IMUGI_HELMET); e.accept(IMUGI_CHESTPLATE); e.accept(IMUGI_LEGGINGS); e.accept(IMUGI_BOOTS);
            } else if (e.getTabKey() == CreativeModeTabs.INGREDIENTS) { e.accept(IMUGI_FANG); e.accept(IMUGI_HIDE); }
            else if (e.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) e.accept(SANCTUARY_ALTAR_ITEM);
        });
        NeoForge.EVENT_BUS.addListener(ImugiGearEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(ImugiGearEvents::onHurt);
        NeoForge.EVENT_BUS.addListener(ImugiGearEvents::onEffect);
        NeoForge.EVENT_BUS.addListener(DivineBlessing::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(DivineBlessing::onClone);
        NeoForge.EVENT_BUS.addListener(DivineBlessing::onRespawn);
        NeoForge.EVENT_BUS.addListener(DivineBlessing::onLogin);
        NeoForge.EVENT_BUS.addListener(SanctuaryAltarBlock::onJoin);
    }
}
