package com.example.animalfolklore.norse.dvergr;

import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import com.example.animalfolklore.registry.ModStructures;
import java.util.List;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** 드베르그 대장장이 마을 · 파프니르 · 신화 금속 (오리할콘, 아다만타이트). 광맥은 없다 (사용자 결정 2026-12-22). */
public final class DvergrRegistry {
    private DvergrRegistry() {}

    public static final DeferredItem<TooltipItem> ORICHALCUM = ModItems.ITEMS.registerItem("orichalcum_ingot", p -> new TooltipItem(p, "orichalcum_ingot", 2), p -> p.rarity(Rarity.RARE).fireResistant());
    public static final DeferredItem<TooltipItem> ADAMANTITE = ModItems.ITEMS.registerItem("adamantite_ingot", p -> new TooltipItem(p, "adamantite_ingot", 2), p -> p.rarity(Rarity.RARE).fireResistant());

    public static final DeferredHolder<EntityType<?>, EntityType<FafnirEntity>> FAFNIR = ModEntities.ENTITY_TYPES.registerEntityType("fafnir", FafnirEntity::new, MobCategory.MONSTER,
            b -> b.sized(1.4f, 1.3f).eyeHeight(1.1f).clientTrackingRange(10).fireImmune());
    public static final DeferredItem<SpawnEggItem> FAFNIR_EGG = ModItems.ITEMS.registerItem("fafnir_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(FAFNIR.get())));

    public static final DeferredHolder<StructureType<?>, StructureType<DvergrVillageStructure>> VILLAGE = ModStructures.STRUCTURE_TYPES.register("dvergr_village", () -> () -> DvergrVillageStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> VILLAGE_PIECE = ModStructures.PIECE_TYPES.register("dvergr_village", () -> (StructurePieceType.ContextlessType) DvergrVillagePiece::new);

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(ORICHALCUM, ADAMANTITE, FAFNIR_EGG);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(FAFNIR.get(), FafnirEntity.createAttributes().build()));
        NeoForge.EVENT_BUS.addListener(DvergrVillages::onClick);
        NeoForge.EVENT_BUS.addListener(DvergrVillages::onOpen);
        NeoForge.EVENT_BUS.addListener(DvergrVillages::onTick);
        NeoForge.EVENT_BUS.addListener(DvergrVillages::onBreak);
    }
}
