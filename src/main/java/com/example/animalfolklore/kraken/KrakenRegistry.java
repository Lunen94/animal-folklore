package com.example.animalfolklore.kraken;

import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

/** 크라켄 (중간보스): 몸, 거대 오징어 살, 크라켄의 먹물. */
public final class KrakenRegistry {
    private KrakenRegistry() {}

    public static final DeferredHolder<EntityType<?>, EntityType<KrakenEntity>> KRAKEN =
            ModEntities.ENTITY_TYPES.registerEntityType("kraken", KrakenEntity::new, MobCategory.MISC,
                    b -> b.sized(4.0f, 4.5f).eyeHeight(3.0f).clientTrackingRange(12));

    public static final DeferredItem<Item> GIANT_SQUID = ModItems.ITEMS.registerSimpleItem("giant_squid",
            p -> p.food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3f).build()));
    public static final DeferredItem<Item> COOKED_GIANT_SQUID = ModItems.ITEMS.registerSimpleItem("cooked_giant_squid",
            p -> p.food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.8f).build()));
    public static final DeferredItem<TooltipItem> KRAKEN_INK = ModItems.ITEMS.registerItem("kraken_ink",
            p -> new TooltipItem(p, "kraken_ink", 1), p -> p.rarity(Rarity.RARE));
    public static final DeferredItem<SpawnEggItem> KRAKEN_EGG = ModItems.ITEMS.registerItem("kraken_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(KRAKEN.get())));

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(KRAKEN_EGG, GIANT_SQUID, COOKED_GIANT_SQUID, KRAKEN_INK);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(KRAKEN.get(), KrakenEntity.createAttributes().build()));
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.SPAWN_EGGS) e.accept(KRAKEN_EGG);
            else if (e.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) { e.accept(GIANT_SQUID); e.accept(COOKED_GIANT_SQUID); }
            else if (e.getTabKey() == CreativeModeTabs.INGREDIENTS) e.accept(KRAKEN_INK);
        });
    }
}
