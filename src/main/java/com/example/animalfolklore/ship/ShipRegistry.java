package com.example.animalfolklore.ship;

import com.example.animalfolklore.registry.ModBlocks;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** 대형 선박: 조타륜 블록과 움직이는 배 엔티티. */
public final class ShipRegistry {
    private ShipRegistry() {}

    public static final DeferredBlock<ShipHelmBlock> SHIP_HELM = ModBlocks.BLOCKS.registerBlock("ship_helm", ShipHelmBlock::new,
            p -> p.mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD).noOcclusion().ignitedByLava());
    public static final DeferredItem<BlockItem> SHIP_HELM_ITEM = ModItems.ITEMS.registerSimpleBlockItem("ship_helm", SHIP_HELM);

    /** 배 캡슐: 빈 것 / 배가 든 것 (같은 아이템, 든 배는 아이템 데이터에). */
    public static final DeferredItem<ShipCapsuleItem> SHIP_CAPSULE = ModItems.ITEMS.registerItem("ship_capsule",
            p -> new ShipCapsuleItem(p, null), p -> p.stacksTo(1));
    /** 설계 캡슐: 미리 지어 둔 배. 쓰면 빈 캡슐이 남는다. */
    public static final DeferredItem<ShipCapsuleItem> SAILBOAT_CAPSULE = ModItems.ITEMS.registerItem("sailboat_capsule",
            p -> new ShipCapsuleItem(p, "sailboat"), p -> p.stacksTo(1));
    public static final DeferredItem<ShipCapsuleItem> GALLEON_CAPSULE = ModItems.ITEMS.registerItem("galleon_capsule",
            p -> new ShipCapsuleItem(p, "galleon"), p -> p.stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON));
    public static final DeferredItem<ShipCapsuleItem> TURTLE_SHIP_CAPSULE = ModItems.ITEMS.registerItem("turtle_ship_capsule",
            p -> new ShipCapsuleItem(p, "turtle_ship"), p -> p.stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE));

    public static final DeferredHolder<EntityType<?>, EntityType<ShipEntity>> SHIP =
            ModEntities.ENTITY_TYPES.registerEntityType("ship", ShipEntity::new, MobCategory.MISC,
                    b -> b.sized(1.0f, 1.0f).clientTrackingRange(16).updateInterval(1).fireImmune().noSummon());

    public static void init(IEventBus modBus) {
        modBus.addListener(ShipRegistry::vanillaTabs);
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS || event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(SHIP_HELM_ITEM);
            event.accept(SHIP_CAPSULE); event.accept(SAILBOAT_CAPSULE); event.accept(GALLEON_CAPSULE); event.accept(TURTLE_SHIP_CAPSULE);
        }
    }
}
