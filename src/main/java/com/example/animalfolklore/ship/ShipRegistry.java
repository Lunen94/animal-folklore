package com.example.animalfolklore.ship;

import com.example.animalfolklore.registry.ModBlocks;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** 대형 선박: 고정 설계 배 셋(캡슐), 움직이는 배 엔티티, 배 안의 조타륜 블록. */
public final class ShipRegistry {
    private ShipRegistry() {}

    public static final DeferredBlock<ShipHelmBlock> SHIP_HELM = ModBlocks.BLOCKS.registerBlock("ship_helm", ShipHelmBlock::new,
            p -> p.mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD).noOcclusion().ignitedByLava());

    /** 돛천: 양털 대신 돛에 쓰는 현수막처럼 얇은 천 (흰 천·붉은 천). */
    public static final DeferredBlock<SailClothBlock> SAIL_CLOTH = ModBlocks.BLOCKS.registerBlock("sail_cloth", SailClothBlock::new,
            p -> p.mapColor(MapColor.SNOW).strength(0.8f).sound(SoundType.WOOL).noOcclusion().ignitedByLava());
    public static final DeferredBlock<SailClothBlock> RED_SAIL_CLOTH = ModBlocks.BLOCKS.registerBlock("red_sail_cloth", SailClothBlock::new,
            p -> p.mapColor(MapColor.COLOR_RED).strength(0.8f).sound(SoundType.WOOL).noOcclusion().ignitedByLava());
    public static final DeferredItem<net.minecraft.world.item.BlockItem> SAIL_CLOTH_ITEM = ModItems.ITEMS.registerSimpleBlockItem("sail_cloth", SAIL_CLOTH);
    public static final DeferredItem<net.minecraft.world.item.BlockItem> RED_SAIL_CLOTH_ITEM = ModItems.ITEMS.registerSimpleBlockItem("red_sail_cloth", RED_SAIL_CLOTH);

    /** 배 (들고 다니는 배, ID는 옛 캡슐 그대로): 미리 지어 둔 배 셋. 물가에서 쓰면 배가 뜨고, 멈춘 배를 회수하면 다시 손에 든다. */
    public static final DeferredItem<ShipCapsuleItem> SAILBOAT_CAPSULE = ModItems.ITEMS.registerItem("sailboat_capsule",
            p -> new ShipCapsuleItem(p, "sailboat"), p -> p.stacksTo(1));
    public static final DeferredItem<ShipCapsuleItem> GALLEON_CAPSULE = ModItems.ITEMS.registerItem("galleon_capsule",
            p -> new ShipCapsuleItem(p, "galleon"), p -> p.stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON));
    public static final DeferredItem<ShipCapsuleItem> TURTLE_SHIP_CAPSULE = ModItems.ITEMS.registerItem("turtle_ship_capsule",
            p -> new ShipCapsuleItem(p, "turtle_ship"), p -> p.stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE));

    /** 배 부품 (조합 재료): 뱃머리 · 선실 · 배후미 — 셋을 아랫줄에 놓으면 돛단배, 돛단배를 넣으면 범선. */
    public static final DeferredItem<com.example.animalfolklore.item.TooltipItem> SHIP_BOW = ModItems.ITEMS.registerItem("ship_bow",
            p -> new com.example.animalfolklore.item.TooltipItem(p, "ship_bow", 1));
    public static final DeferredItem<com.example.animalfolklore.item.TooltipItem> SHIP_CABIN = ModItems.ITEMS.registerItem("ship_cabin",
            p -> new com.example.animalfolklore.item.TooltipItem(p, "ship_cabin", 1));
    public static final DeferredItem<com.example.animalfolklore.item.TooltipItem> SHIP_STERN = ModItems.ITEMS.registerItem("ship_stern",
            p -> new com.example.animalfolklore.item.TooltipItem(p, "ship_stern", 1));

    /** 배 대포 (블록 겸 아이템): 들고 배를 우클릭하면 배에 단다. */
    public static final DeferredBlock<ShipCannonBlock> SHIP_CANNON = ModBlocks.BLOCKS.registerBlock("ship_cannon", ShipCannonBlock::new,
            p -> p.mapColor(MapColor.METAL).strength(3.0f).sound(SoundType.ANVIL).noOcclusion());
    public static final DeferredItem<net.minecraft.world.item.BlockItem> SHIP_CANNON_ITEM = ModItems.ITEMS.registerSimpleBlockItem("ship_cannon", SHIP_CANNON);
    /** 포탄: 배 보관함에 화약과 함께 넣어 둔다. */
    public static final DeferredItem<net.minecraft.world.item.Item> CANNONBALL = ModItems.ITEMS.registerSimpleItem("cannonball");
    public static final DeferredHolder<EntityType<?>, EntityType<CannonballProjectile>> CANNONBALL_ENTITY =
            ModEntities.ENTITY_TYPES.registerEntityType("cannonball", CannonballProjectile::new, MobCategory.MISC,
                    b -> b.sized(0.35f, 0.35f).clientTrackingRange(8).updateInterval(5));

    public static final DeferredHolder<EntityType<?>, EntityType<ShipEntity>> SHIP =
            ModEntities.ENTITY_TYPES.registerEntityType("ship", ShipEntity::new, MobCategory.MISC,
                    b -> b.sized(1.0f, 1.0f).clientTrackingRange(16).updateInterval(1).fireImmune().noSummon());

    public static final net.neoforged.neoforge.registries.DeferredRegister<net.minecraft.world.inventory.MenuType<?>> MENUS =
            net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.MENU, com.example.animalfolklore.AnimalFolklore.MODID);
    public static final DeferredHolder<net.minecraft.world.inventory.MenuType<?>, net.minecraft.world.inventory.MenuType<ShipMenu>> SHIP_MENU =
            MENUS.register("ship", () -> net.neoforged.neoforge.common.extensions.IMenuTypeExtension.create(ShipMenu::new));

    public static void init(IEventBus modBus) {
        MENUS.register(modBus);
        modBus.addListener((net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent e) ->
                e.registrar("1").playToServer(ShipKeyPayload.TYPE, ShipKeyPayload.CODEC, ShipKeyPayload::handle));
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS || event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(SAILBOAT_CAPSULE); event.accept(SAIL_CLOTH_ITEM); event.accept(RED_SAIL_CLOTH_ITEM); event.accept(SHIP_CANNON_ITEM); event.accept(CANNONBALL); event.accept(GALLEON_CAPSULE); event.accept(TURTLE_SHIP_CAPSULE);
        }
    }
}
