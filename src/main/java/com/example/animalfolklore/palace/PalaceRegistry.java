package com.example.animalfolklore.palace;

import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import com.example.animalfolklore.registry.ModStructures;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.tags.FluidTags;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

/** 용궁: 용왕·메기 신하, 용궁의 영약·여의주, 용궁 구조물. */
public final class PalaceRegistry {
    private PalaceRegistry() {}

    // ---- 몹 ----
    public static final DeferredHolder<EntityType<?>, EntityType<DragonKingEntity>> DRAGON_KING =
            ModEntities.ENTITY_TYPES.registerEntityType("dragon_king", DragonKingEntity::new, MobCategory.MISC,
                    b -> b.sized(1.5f, 4.4f).eyeHeight(3.9f).clientTrackingRange(12).fireImmune());
    public static final DeferredHolder<EntityType<?>, EntityType<CatfishMinisterEntity>> CATFISH_MINISTER =
            ModEntities.ENTITY_TYPES.registerEntityType("catfish_minister", CatfishMinisterEntity::new, MobCategory.MISC,
                    b -> b.sized(0.7f, 1.9f).eyeHeight(1.65f).clientTrackingRange(10));

    // ---- 아이템 ----
    /** 용궁의 영약: 메기 신하에게 토끼발을 건네면 받는다. */
    public static final DeferredItem<YonggungElixirItem> YONGGUNG_ELIXIR = ModItems.ITEMS.registerItem("yonggung_elixir",
            YonggungElixirItem::new,
            p -> p.stacksTo(16).rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .usingConvertsTo(Items.GLASS_BOTTLE)
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.5f).alwaysEdible().build(),
                            Consumables.defaultDrink().build()));
    /** 여의주: 용왕을 쓰러뜨리면 나온다. 지니고 물에 들어가면 숨이 막히지 않고 빨리 헤엄치며 물속이 밝게 보인다. */
    public static final DeferredItem<TooltipItem> DRAGON_PEARL = ModItems.ITEMS.registerItem("dragon_pearl",
            p -> new TooltipItem(p, "dragon_pearl", 2),
            p -> p.stacksTo(1).fireResistant().rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final DeferredItem<SpawnEggItem> DRAGON_KING_EGG = ModItems.ITEMS.registerItem("dragon_king_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(DRAGON_KING.get())));
    public static final DeferredItem<SpawnEggItem> CATFISH_MINISTER_EGG = ModItems.ITEMS.registerItem("catfish_minister_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(CATFISH_MINISTER.get())));

    // ---- 용궁 ----
    public static final DeferredHolder<StructureType<?>, StructureType<YonggungStructure>> YONGGUNG =
            ModStructures.STRUCTURE_TYPES.register("yonggung", () -> () -> YonggungStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> YONGGUNG_PIECE =
            ModStructures.PIECE_TYPES.register("yonggung", () -> (StructurePieceType.StructureTemplateType) YonggungPiece::new);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> YONGGUNG_BASIN_PIECE =
            ModStructures.PIECE_TYPES.register("yonggung_basin", () -> (StructurePieceType.ContextlessType) YonggungBasinPiece::new);

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(DRAGON_KING_EGG, CATFISH_MINISTER_EGG, YONGGUNG_ELIXIR, DRAGON_PEARL);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(PalaceRegistry::attributes);
        modBus.addListener(PalaceRegistry::vanillaTabs);
        NeoForge.EVENT_BUS.addListener(PalaceRegistry::onPlayerTick);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(DRAGON_KING.get(), DragonKingEntity.createAttributes().build());
        event.put(CATFISH_MINISTER.get(), CatfishMinisterEntity.createAttributes().build());
    }

    /** 여의주를 지니고 물에 들면: 수중 호흡, 돌고래의 은총, (머리까지 잠기면) 야간 투시. */
    private static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.tickCount % 20 != 0 || !player.isInWater()) return;
        Inventory inv = player.getInventory();
        boolean has = false;
        for (int i = 0; i < inv.getContainerSize() && !has; i++) {
            has = inv.getItem(i).is(DRAGON_PEARL.get());
        }
        if (!has) return;
        player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 60, 0, true, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 60, 0, true, false, true));
        if (player.isEyeInFluid(FluidTags.WATER)) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, true));
        }
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(DRAGON_KING_EGG); event.accept(CATFISH_MINISTER_EGG);
        } else if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(YONGGUNG_ELIXIR);
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(DRAGON_PEARL);
        }
    }
}
