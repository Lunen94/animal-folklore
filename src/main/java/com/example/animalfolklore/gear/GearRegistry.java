package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 신수 장비: 사방신 장비 4부위 (네더라이트 + 사방신 재료, 대장장이 작업대) → 기린 장비 4부위 (사방신 장비 + 기린의 비늘),
 * 한계 돌파석, 신수 단조 견본, 새 마법부여 (신수 사냥 · 갑옷 꿰뚫기), 오행 상극.
 */
public final class GearRegistry {
    private GearRegistry() {}

    // ---- 재질 ----
    public static final TagKey<Item> DIVINE_MATERIALS = TagKey.create(Registries.ITEM, AnimalFolklore.id("divine_materials"));

    private static ArmorMaterial material(String asset, int durability, int[] defense, int enchant, float tough, float kb, String repair) {
        Map<ArmorType, Integer> d = new EnumMap<>(ArmorType.class);
        d.put(ArmorType.HELMET, defense[0]);
        d.put(ArmorType.CHESTPLATE, defense[1]);
        d.put(ArmorType.LEGGINGS, defense[2]);
        d.put(ArmorType.BOOTS, defense[3]);
        d.put(ArmorType.BODY, defense[1] + 3);
        return new ArmorMaterial(durability, d, enchant, SoundEvents.ARMOR_EQUIP_NETHERITE, tough, kb,
                TagKey.create(Registries.ITEM, AnimalFolklore.id(repair)), asset(asset));
    }

    private static ResourceKey<EquipmentAsset> asset(String name) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID, AnimalFolklore.id(name));
    }

    /** 사방신 장비: 네더라이트(3·8·6·3, 강도 3, 밀치기 0.1, 내구 37배)보다 한 단 위. */
    static final int[] GUARDIAN_DEF = {4, 9, 7, 4};
    static final float GUARDIAN_TOUGH = 4.0f, GUARDIAN_KB = 0.15f;
    /** 기린 장비: 그보다 또 한 단 위. */
    static final int[] QILIN_DEF = {5, 10, 8, 5};
    static final float QILIN_TOUGH = 5.0f, QILIN_KB = 0.2f;

    private static final ArmorMaterial BLACK_TORTOISE = material("black_tortoise", 45, GUARDIAN_DEF, 18, GUARDIAN_TOUGH, GUARDIAN_KB, "repairs_black_tortoise_helmet");
    private static final ArmorMaterial VERMILION = material("vermilion", 45, GUARDIAN_DEF, 18, GUARDIAN_TOUGH, GUARDIAN_KB, "repairs_vermilion_chestplate");
    private static final ArmorMaterial AZURE_DRAGON = material("azure_dragon", 45, GUARDIAN_DEF, 18, GUARDIAN_TOUGH, GUARDIAN_KB, "repairs_azure_dragon_leggings");
    private static final ArmorMaterial WHITE_TIGER = material("white_tiger", 45, GUARDIAN_DEF, 18, GUARDIAN_TOUGH, GUARDIAN_KB, "repairs_white_tiger_boots");
    private static final ArmorMaterial QILIN = material("qilin", 55, QILIN_DEF, 22, QILIN_TOUGH, QILIN_KB, "repairs_qilin_armor");

    // ---- 사방신 장비 ----
    /** 현무의 투구: 숨이 줄지 않는다. */
    public static final DeferredItem<TooltipItem> BLACK_TORTOISE_HELMET = piece("black_tortoise_helmet", BLACK_TORTOISE, ArmorType.HELMET, false, Rarity.EPIC);
    /** 주작의 갑옷: 쓰러지면 불꽃 속에서 다시 일어난다 (5분에 한 번). */
    public static final DeferredItem<TooltipItem> VERMILION_CHESTPLATE = piece("vermilion_chestplate", VERMILION, ArmorType.CHESTPLATE, false, Rarity.EPIC);
    /** 날개 돋친 주작의 갑옷: 주작의 갑옷 + 불사조 날개. 겉날개처럼 난다. */
    public static final DeferredItem<TooltipItem> VERMILION_WINGED_CHESTPLATE = piece("vermilion_winged_chestplate", VERMILION, ArmorType.CHESTPLATE, true, Rarity.EPIC);
    /** 청룡의 각반: 구름 밟기(2단 점프), 비·뇌우 속 폭풍 질주, 번개·마비 면역. */
    public static final DeferredItem<TooltipItem> AZURE_DRAGON_LEGGINGS = piece("azure_dragon_leggings", AZURE_DRAGON, ArmorType.LEGGINGS, false, Rarity.EPIC);
    /** 백호의 신발: 질주(달리기 +30%, 한 칸 반 오르기), 낙하 면역, 출혈 면역, 근접 공격에 출혈. */
    public static final DeferredItem<TooltipItem> WHITE_TIGER_BOOTS = piece("white_tiger_boots", WHITE_TIGER, ArmorType.BOOTS, false, Rarity.EPIC);

    // ---- 기린 장비 (사방신 능력 그대로 + 네 벌이면 오행 조화) ----
    public static final DeferredItem<TooltipItem> QILIN_HELMET = piece("qilin_helmet", QILIN, ArmorType.HELMET, false, Rarity.EPIC);
    public static final DeferredItem<TooltipItem> QILIN_CHESTPLATE = piece("qilin_chestplate", QILIN, ArmorType.CHESTPLATE, false, Rarity.EPIC);
    public static final DeferredItem<TooltipItem> QILIN_WINGED_CHESTPLATE = piece("qilin_winged_chestplate", QILIN, ArmorType.CHESTPLATE, true, Rarity.EPIC);
    public static final DeferredItem<TooltipItem> QILIN_LEGGINGS = piece("qilin_leggings", QILIN, ArmorType.LEGGINGS, false, Rarity.EPIC);
    public static final DeferredItem<TooltipItem> QILIN_BOOTS = piece("qilin_boots", QILIN, ArmorType.BOOTS, false, Rarity.EPIC);

    // ---- 재료 ----
    /** 신수 단조 견본: 대장장이 작업대에서 네더라이트 장비를 사방신 장비로, 사방신 장비를 기린 장비로 올린다. */
    public static final DeferredItem<TooltipItem> DIVINE_TEMPLATE = ModItems.ITEMS.registerItem("divine_smithing_template",
            p -> new TooltipItem(p, "divine_smithing_template", 2), p -> p.rarity(Rarity.EPIC).fireResistant());
    /** 한계 돌파석: 모루에서 마법부여를 상한보다 한 단 더 (상한 +2까지). */
    public static final DeferredItem<TooltipItem> LIMIT_BREAK_STONE = ModItems.ITEMS.registerItem("limit_break_stone",
            p -> new TooltipItem(p, "limit_break_stone", 3), p -> p.rarity(Rarity.EPIC).fireResistant()
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    /** 신수의 돌파석: 기린의 비늘로 만든다. 상한의 두 배까지. */
    public static final DeferredItem<TooltipItem> QILIN_BREAK_STONE = ModItems.ITEMS.registerItem("qilin_break_stone",
            p -> new TooltipItem(p, "qilin_break_stone", 3), p -> p.rarity(Rarity.EPIC).fireResistant()
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    // ---- 마법부여 ----
    public static final ResourceKey<Enchantment> DIVINE_BANE = ResourceKey.create(Registries.ENCHANTMENT, AnimalFolklore.id("divine_bane"));
    public static final ResourceKey<Enchantment> ARMOR_PIERCE = ResourceKey.create(Registries.ENCHANTMENT, AnimalFolklore.id("armor_pierce"));

    private static DeferredItem<TooltipItem> piece(String name, ArmorMaterial m, ArmorType type, boolean winged, Rarity rarity) {
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, 3), p -> {
            Item.Properties q = p.humanoidArmor(m, type).rarity(rarity).fireResistant().attributes(attrs(name, m, type));
            if (winged) {
                q = q.component(DataComponents.GLIDER, Unit.INSTANCE)
                        .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.CHEST)
                                .setEquipSound(SoundEvents.ARMOR_EQUIP_NETHERITE)
                                .setAsset(asset(name.startsWith("qilin") ? "qilin_winged" : "vermilion_winged"))
                                .build());
            }
            return q;
        });
    }

    /** 방어·강도·밀치기 + 부위마다 붙는 것 (백호·기린 신발: 한 칸 반 오르기, 낙하 피해 없음). */
    private static ItemAttributeModifiers attrs(String name, ArmorMaterial m, ArmorType type) {
        EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(type.getSlot());
        Identifier id = Identifier.withDefaultNamespace("armor." + type.getName());
        var add = AttributeModifier.Operation.ADD_VALUE;
        ItemAttributeModifiers.Builder b = ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR, new AttributeModifier(id, m.defense().get(type), add), group)
                .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, m.toughness(), add), group)
                .add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, m.knockbackResistance(), add), group);
        if (type == ArmorType.BOOTS) {
            b.add(Attributes.STEP_HEIGHT, new AttributeModifier(AnimalFolklore.id(name + "_step"), 0.5, add), group);
            b.add(Attributes.FALL_DAMAGE_MULTIPLIER, new AttributeModifier(AnimalFolklore.id(name + "_fall"), -1.0,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), group);
        }
        return b.build();
    }

    // ---- 입고 있는지 ----
    public static boolean tortoiseHelmet(LivingEntity e) {
        ItemStack s = e.getItemBySlot(EquipmentSlot.HEAD);
        return s.is(BLACK_TORTOISE_HELMET.get()) || s.is(QILIN_HELMET.get());
    }

    public static boolean vermilionChest(LivingEntity e) {
        ItemStack s = e.getItemBySlot(EquipmentSlot.CHEST);
        return s.is(VERMILION_CHESTPLATE.get()) || s.is(VERMILION_WINGED_CHESTPLATE.get()) || s.is(QILIN_CHESTPLATE.get()) || s.is(QILIN_WINGED_CHESTPLATE.get());
    }

    /** 날개 돋친 가슴 장비 (불사조 날개처럼 불꽃 자취·날갯짓 가속). */
    public static boolean wingedChest(ItemStack s) {
        return s.is(VERMILION_WINGED_CHESTPLATE.get()) || s.is(QILIN_WINGED_CHESTPLATE.get());
    }

    public static boolean dragonLegs(LivingEntity e) {
        ItemStack s = e.getItemBySlot(EquipmentSlot.LEGS);
        return s.is(AZURE_DRAGON_LEGGINGS.get()) || s.is(QILIN_LEGGINGS.get());
    }

    public static boolean tigerBoots(LivingEntity e) {
        ItemStack s = e.getItemBySlot(EquipmentSlot.FEET);
        return s.is(WHITE_TIGER_BOOTS.get()) || s.is(QILIN_BOOTS.get());
    }

    /** 기린 장비 네 벌 (가슴은 날개 돋친 것도 친다). */
    public static boolean fullQilin(LivingEntity e) {
        ItemStack c = e.getItemBySlot(EquipmentSlot.CHEST);
        return e.getItemBySlot(EquipmentSlot.HEAD).is(QILIN_HELMET.get()) && (c.is(QILIN_CHESTPLATE.get()) || c.is(QILIN_WINGED_CHESTPLATE.get()))
                && e.getItemBySlot(EquipmentSlot.LEGS).is(QILIN_LEGGINGS.get()) && e.getItemBySlot(EquipmentSlot.FEET).is(QILIN_BOOTS.get());
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(BLACK_TORTOISE_HELMET, VERMILION_CHESTPLATE, VERMILION_WINGED_CHESTPLATE, AZURE_DRAGON_LEGGINGS, WHITE_TIGER_BOOTS,
                QILIN_HELMET, QILIN_CHESTPLATE, QILIN_WINGED_CHESTPLATE, QILIN_LEGGINGS, QILIN_BOOTS, DIVINE_TEMPLATE, LIMIT_BREAK_STONE, QILIN_BREAK_STONE);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(GearRegistry::vanillaTabs);
        NeoForge.EVENT_BUS.addListener(DivineGearEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(DivineGearEvents::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(DivineGearEvents::onApplicable);
        NeoForge.EVENT_BUS.addListener(DivineGearEvents::onDeath);
        NeoForge.EVENT_BUS.addListener(LimitBreak::onAnvil);
        NeoForge.EVENT_BUS.addListener(LimitBreak::onAnvilTake);
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            for (var it : List.of(BLACK_TORTOISE_HELMET, VERMILION_CHESTPLATE, VERMILION_WINGED_CHESTPLATE, AZURE_DRAGON_LEGGINGS, WHITE_TIGER_BOOTS,
                    QILIN_HELMET, QILIN_CHESTPLATE, QILIN_WINGED_CHESTPLATE, QILIN_LEGGINGS, QILIN_BOOTS)) event.accept(it);
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(DIVINE_TEMPLATE); event.accept(LIMIT_BREAK_STONE); event.accept(QILIN_BREAK_STONE);
        }
    }

    static Holder<Attribute> unused() {
        return Attributes.ARMOR;
    }
}
