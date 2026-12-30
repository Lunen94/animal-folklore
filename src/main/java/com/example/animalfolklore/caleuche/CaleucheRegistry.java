package com.example.animalfolklore.caleuche;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import com.example.animalfolklore.ship.CaleucheEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

/** 칼레우체 (상급 엘리트 유령선) · 망자 선장 (엘리트) · 유령 선원 (일반) · 그들의 장비. */
public final class CaleucheRegistry {
    private CaleucheRegistry() {}

    public static final DeferredHolder<EntityType<?>, EntityType<CaleucheEntity>> CALEUCHE =
            ModEntities.ENTITY_TYPES.registerEntityType("caleuche", CaleucheEntity::new, MobCategory.MISC,
                    b -> b.sized(1.0f, 1.0f).clientTrackingRange(16).updateInterval(1).fireImmune());
    public static final DeferredHolder<EntityType<?>, EntityType<GhostSailorEntity>> GHOST_SAILOR =
            ModEntities.ENTITY_TYPES.registerEntityType("ghost_sailor", GhostSailorEntity::new, MobCategory.MONSTER,
                    b -> b.sized(0.6f, 1.99f).eyeHeight(1.74f).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<DeadCaptainEntity>> DEAD_CAPTAIN =
            ModEntities.ENTITY_TYPES.registerEntityType("dead_captain", DeadCaptainEntity::new, MobCategory.MONSTER,
                    b -> b.sized(0.7f, 2.4f).eyeHeight(2.1f).clientTrackingRange(10));

    private static ArmorMaterial copy(ArmorMaterial m, String asset) {
        ResourceKey<EquipmentAsset> key = ResourceKey.create(EquipmentAssets.ROOT_ID, AnimalFolklore.id(asset));
        return new ArmorMaterial(m.durability(), m.defense(), m.enchantmentValue(), m.equipSound(), m.toughness(), m.knockbackResistance(),
                m.repairIngredient(), key);
    }

    /** 망자 선장: 철급. */
    private static final ArmorMaterial CAPTAIN = copy(ArmorMaterials.IRON, "dead_captain");
    /** 유령 선원: 구리급. */
    private static final ArmorMaterial SAILOR = copy(ArmorMaterials.COPPER, "ghost_sailor");

    public static final DeferredItem<Item> DEAD_CAPTAIN_HAT = armor("dead_captain_hat", CAPTAIN, ArmorType.HELMET, Rarity.UNCOMMON);
    public static final DeferredItem<Item> DEAD_CAPTAIN_COAT = armor("dead_captain_coat", CAPTAIN, ArmorType.CHESTPLATE, Rarity.UNCOMMON);
    public static final DeferredItem<Item> DEAD_CAPTAIN_TROUSERS = armor("dead_captain_trousers", CAPTAIN, ArmorType.LEGGINGS, Rarity.UNCOMMON);
    public static final DeferredItem<Item> DEAD_CAPTAIN_BOOTS = ModItems.ITEMS.<Item>registerItem("dead_captain_boots",
            p -> new com.example.animalfolklore.item.TooltipItem(p, "dead_captain_boots", 1), p -> p.humanoidArmor(CAPTAIN, ArmorType.BOOTS).rarity(Rarity.UNCOMMON).fireResistant());
    public static final DeferredItem<Item> GHOST_SAILOR_CAP = armor("ghost_sailor_cap", SAILOR, ArmorType.HELMET, Rarity.COMMON);
    public static final DeferredItem<Item> GHOST_SAILOR_SHIRT = armor("ghost_sailor_shirt", SAILOR, ArmorType.CHESTPLATE, Rarity.COMMON);
    public static final DeferredItem<Item> GHOST_SAILOR_TROUSERS = armor("ghost_sailor_trousers", SAILOR, ArmorType.LEGGINGS, Rarity.COMMON);
    public static final DeferredItem<Item> GHOST_SAILOR_BOOTS = armor("ghost_sailor_boots", SAILOR, ArmorType.BOOTS, Rarity.COMMON);

    /** 망자 선장의 커틀러스: 다이아몬드급 (7, 조금 빠르다). */
    public static final DeferredItem<Item> DEAD_CAPTAIN_CUTLASS = ModItems.ITEMS.registerSimpleItem("dead_captain_cutlass",
            p -> p.sword(ToolMaterial.DIAMOND, 2.0f, -2.2f).rarity(Rarity.UNCOMMON));
    /** 유령 선원의 커틀러스: 구리급. */
    public static final DeferredItem<Item> GHOST_SAILOR_CUTLASS = ModItems.ITEMS.registerSimpleItem("ghost_sailor_cutlass",
            p -> p.sword(ToolMaterial.COPPER, 3.0f, -2.2f));

    public static final DeferredItem<CaleucheHornItem> CALEUCHE_HORN = ModItems.ITEMS.registerItem("caleuche_horn",
            CaleucheHornItem::new, p -> p.stacksTo(16).rarity(Rarity.RARE));
    public static final DeferredItem<SpawnEggItem> GHOST_SAILOR_EGG = ModItems.ITEMS.registerItem("ghost_sailor_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(GHOST_SAILOR.get())));
    public static final DeferredItem<SpawnEggItem> DEAD_CAPTAIN_EGG = ModItems.ITEMS.registerItem("dead_captain_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(DEAD_CAPTAIN.get())));

    private static DeferredItem<Item> armor(String name, ArmorMaterial m, ArmorType type, Rarity r) {
        return ModItems.ITEMS.registerSimpleItem(name, p -> p.humanoidArmor(m, type).rarity(r));
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(CALEUCHE_HORN, DEAD_CAPTAIN_EGG, GHOST_SAILOR_EGG, DEAD_CAPTAIN_CUTLASS, DEAD_CAPTAIN_HAT, DEAD_CAPTAIN_COAT,
                DEAD_CAPTAIN_TROUSERS, DEAD_CAPTAIN_BOOTS, GHOST_SAILOR_CUTLASS, GHOST_SAILOR_CAP, GHOST_SAILOR_SHIRT, GHOST_SAILOR_TROUSERS,
                GHOST_SAILOR_BOOTS);
    }

    public static void init(IEventBus modBus) {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(LavaBoots::onPreTick);
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(GHOST_SAILOR.get(), GhostSailorEntity.createAttributes().build());
            e.put(DEAD_CAPTAIN.get(), DeadCaptainEntity.createAttributes().build());
        });
        // 유령선원·선장이 떨구는 장비: 남은 내구도 2 ~ 최대의 절반 (다 부서져 가는 유령선 장비)
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDropsEvent e) -> {
            if (!(e.getEntity() instanceof GhostSailorEntity me)) return;
            for (var drop : e.getDrops()) {
                var st = drop.getItem();
                if (!st.isDamageableItem() || !LIST_IDS_CONTAINS(st.getItem())) continue;
                int max = st.getMaxDamage(), hi = max / 2;
                if (hi < 2) continue;
                st.setDamageValue(max - (2 + me.getRandom().nextInt(hi - 1)));
            }
        });
    }

    private static boolean LIST_IDS_CONTAINS(Item item) {
        for (var d : tabItems()) if (d.get() == item) return true;
        return false;
    }
}
