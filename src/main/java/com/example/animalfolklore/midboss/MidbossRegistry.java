package com.example.animalfolklore.midboss;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.entity.BulgasariEntity;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 사방신의 중간보스: 필방(주작)·육오(백호)·라이주(청룡)·아스피도켈론(현무).
 * 중간보스마다 그 사방신의 혼에 들어가는 핵심 재료를 하나씩 떨군다.
 */
public final class MidbossRegistry {
    private MidbossRegistry() {}

    public static final ResourceKey<DamageType> BIFANG_FIRE = ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("bifang_fire"));

    /** 필방: 외다리 불새, 키 약 7블록 (모델을 3배로 키워 그린다). */
    public static final DeferredHolder<EntityType<?>, EntityType<BifangEntity>> BIFANG =
            ModEntities.ENTITY_TYPES.registerEntityType("bifang", BifangEntity::new, MobCategory.MONSTER,
                    b -> b.sized(3.0f, 6.8f).eyeHeight(6.0f).fireImmune().clientTrackingRange(14));
    /** 육오: 범의 몸에 사람 얼굴, 아홉 꼬리 (모델을 2.4배로 키워 그린다: 몸 높이 약 3블록, 길이 약 7블록). */
    public static final DeferredHolder<EntityType<?>, EntityType<LuwuEntity>> LUWU =
            ModEntities.ENTITY_TYPES.registerEntityType("luwu", LuwuEntity::new, MobCategory.MONSTER,
                    b -> b.sized(3.2f, 3.2f).eyeHeight(2.6f).clientTrackingRange(12));

    // ---- 사방신 혼의 핵심 재료 ----
    public static final DeferredItem<TooltipItem> BIFANG_FLAME_FEATHER = core("bifang_flame_feather");
    public static final DeferredItem<TooltipItem> LUWU_TAIL_HAIR = core("luwu_tail_hair");
    public static final DeferredItem<TooltipItem> RAIJU_THUNDER_ORB = core("raiju_thunder_orb");
    public static final DeferredItem<TooltipItem> EARTH_TURTLE_CARAPACE = core("earth_turtle_carapace");

    public static final DeferredItem<SpawnEggItem> BIFANG_EGG = ModItems.ITEMS.registerItem("bifang_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(BIFANG.get())));
    public static final DeferredItem<SpawnEggItem> LUWU_EGG = ModItems.ITEMS.registerItem("luwu_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(LUWU.get())));

    // ---- 독립 중간보스의 보금자리 (Den) ----
    public static final net.neoforged.neoforge.registries.DeferredBlock<DenStoneBlock> DEN_STONE =
            com.example.animalfolklore.registry.ModBlocks.BLOCKS.registerBlock("den_stone", DenStoneBlock::new,
                    p -> p.mapColor(net.minecraft.world.level.material.MapColor.COLOR_BLACK).strength(-1.0f, 3600000.0f).noLootTable()
                            .lightLevel(st -> 9).sound(net.minecraft.world.level.block.SoundType.STONE));
    public static final DeferredHolder<net.minecraft.world.level.levelgen.structure.StructureType<?>, net.minecraft.world.level.levelgen.structure.StructureType<DenStructure>> DEN =
            com.example.animalfolklore.registry.ModStructures.STRUCTURE_TYPES.register("midboss_den", () -> () -> DenStructure.CODEC);
    public static final DeferredHolder<net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType, net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType> DEN_PIECE =
            com.example.animalfolklore.registry.ModStructures.PIECE_TYPES.register("midboss_den", () -> (net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType.ContextlessType) DenPiece::new);

    private static DeferredItem<TooltipItem> core(String name) {
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, 2), p -> p.rarity(Rarity.RARE));
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(BIFANG_EGG, LUWU_EGG, BIFANG_FLAME_FEATHER, LUWU_TAIL_HAIR, RAIJU_THUNDER_ORB, EARTH_TURTLE_CARAPACE);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(BIFANG.get(), BifangEntity.createAttributes().build());
            e.put(LUWU.get(), LuwuEntity.createAttributes().build());
        });
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
                e.accept(BIFANG_EGG);
                e.accept(LUWU_EGG);
            } else if (e.getTabKey() == CreativeModeTabs.INGREDIENTS) {
                e.accept(BIFANG_FLAME_FEATHER);
                e.accept(LUWU_TAIL_HAIR);
                e.accept(RAIJU_THUNDER_ORB);
                e.accept(EARTH_TURTLE_CARAPACE);
            }
        });
        NeoForge.EVENT_BUS.addListener(BulgasariEntity::onDeath);   // 불가사리: 불이 아니면 쓰러지지 않는다
    }
}
