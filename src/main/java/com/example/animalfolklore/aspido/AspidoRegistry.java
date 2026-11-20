package com.example.animalfolklore.aspido;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModBlocks;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import com.example.animalfolklore.registry.ModStructures;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

/** 아스피도켈론 (중간보스): 잠든 섬, 몸, 대지거북의 방패. */
public final class AspidoRegistry {
    private AspidoRegistry() {}

    public static final DeferredHolder<EntityType<?>, EntityType<AspidochelonEntity>> ASPIDOCHELONE =
            ModEntities.ENTITY_TYPES.registerEntityType("aspidochelone", AspidochelonEntity::new, MobCategory.MISC,
                    b -> b.sized(14.0f, AspidochelonEntity.SINK + 2.0f).eyeHeight(3.0f).clientTrackingRange(12));

    /** 잠든 섬의 심장: 섬 가운데 모래 밑에 숨어 있다 (부술 수 없다). */
    public static final DeferredBlock<Block> SLEEPING_HEART = ModBlocks.BLOCKS.registerSimpleBlock("sleeping_island_heart",
            p -> p.mapColor(MapColor.COLOR_GREEN).strength(-1.0f, 3600000.0f).noLootTable().sound(SoundType.MOSS));

    public static final DeferredItem<TooltipItem> EARTH_TURTLE_SHIELD = ModItems.ITEMS.registerItem("earth_turtle_shield",
            p -> new TooltipItem(p, "earth_turtle_shield", 3), p -> p.durability(1680).rarity(Rarity.EPIC)
                    .repairable(TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_earth_turtle_shield"))).enchantable(14));

    public static final DeferredItem<SpawnEggItem> ASPIDOCHELONE_EGG = ModItems.ITEMS.registerItem("aspidochelone_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(ASPIDOCHELONE.get())));

    public static final DeferredHolder<StructureType<?>, StructureType<SleepingIslandStructure>> SLEEPING_ISLAND =
            ModStructures.STRUCTURE_TYPES.register("sleeping_island", () -> () -> SleepingIslandStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> SLEEPING_ISLAND_PIECE =
            ModStructures.PIECE_TYPES.register("sleeping_island", () -> (StructurePieceType.StructureTemplateType) SleepingIslandPiece::new);

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(ASPIDOCHELONE_EGG, EARTH_TURTLE_SHIELD);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(ASPIDOCHELONE.get(), AspidochelonEntity.createAttributes().build()));
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.SPAWN_EGGS) e.accept(ASPIDOCHELONE_EGG);
            else if (e.getTabKey() == CreativeModeTabs.COMBAT) e.accept(EARTH_TURTLE_SHIELD);
        });
        NeoForge.EVENT_BUS.addListener(SleepingIsland::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(EarthTurtleShield::onIncomingDamage);
    }
}
