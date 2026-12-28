package com.example.animalfolklore.folkgear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModItems;
import java.util.EnumMap;
import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 일반급 몹 재료로 만드는 방어구: 누리카베 투구(철급, 이동 속도 -5%, 가만히 서 있으면 방어 +1·방어 강도 +1·밀치기 저항 +5%),
 * 인어의 비늘 바지(철급 +1, 물속에서 헤엄 속도·방어 증가). 효과는 {@link FolkGearEvents}, 텍스처·조합법은 tools/folkgear_gen.py.
 */
public final class FolkGearRegistry {
    private FolkGearRegistry() {}

    private static ArmorMaterial iron(String asset, int legBonus) {
        var def = new EnumMap<ArmorType, Integer>(ArmorType.class);
        def.putAll(ArmorMaterials.IRON.defense());
        def.put(ArmorType.LEGGINGS, def.get(ArmorType.LEGGINGS) + legBonus);
        return new ArmorMaterial(ArmorMaterials.IRON.durability(), def, ArmorMaterials.IRON.enchantmentValue(), ArmorMaterials.IRON.equipSound(),
                ArmorMaterials.IRON.toughness(), ArmorMaterials.IRON.knockbackResistance(), ArmorMaterials.IRON.repairIngredient(),
                ResourceKey.create(EquipmentAssets.ROOT_ID, AnimalFolklore.id(asset)));
    }

    private static final ArmorMaterial NURIKABE = iron("nurikabe", 0);
    private static final ArmorMaterial MERMAID = iron("mermaid_scale", 1);

    /** 누리카베 투구: 회벽 3 / 점토 · 빈칸 · 점토. */
    public static final DeferredItem<TooltipItem> NURIKABE_HELMET = ModItems.ITEMS.registerItem("nurikabe_helmet",
            p -> new TooltipItem(p.humanoidArmor(NURIKABE, ArmorType.HELMET).repairable(com.example.animalfolklore.gear.GearRegistry.repairs("nurikabe_helmet")).attributes(NURIKABE.createAttributes(ArmorType.HELMET)
                    .withModifierAdded(Attributes.MOVEMENT_SPEED, new AttributeModifier(AnimalFolklore.id("nurikabe_helmet_slow"), -0.05,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.HEAD)).rarity(Rarity.UNCOMMON), "nurikabe_helmet", 3));
    /** 인어의 비늘 바지: 철 2 + 인어의 비늘 5. */
    public static final DeferredItem<TooltipItem> MERMAID_LEGGINGS = ModItems.ITEMS.registerItem("mermaid_scale_leggings",
            p -> new TooltipItem(p.humanoidArmor(MERMAID, ArmorType.LEGGINGS).repairable(com.example.animalfolklore.gear.GearRegistry.repairs("mermaid_scale_leggings")).rarity(Rarity.UNCOMMON), "mermaid_scale_leggings", 2));

    /** 인어의 눈물 팔찌 (장신구 팔찌 칸): 물속에서 야간 투시 + 수중 호흡. 눈물 4 + 프리즈머린 조각 3 + 인어의 비늘 (가운데 빈칸). */
    public static final DeferredItem<TooltipItem> TEAR_BRACELET = ModItems.ITEMS.registerItem("mermaid_tear_bracelet",
            p -> new TooltipItem(p.stacksTo(1).rarity(Rarity.UNCOMMON), "mermaid_tear_bracelet", 3));

    /** 포포바와 날개 장식 (장신구 기타 칸): 성능 없이 등에 악마 날개가 돋아 보인다. */
    public static final DeferredItem<TooltipItem> WING_ORNAMENT = ModItems.ITEMS.registerItem("popobawa_wing_ornament",
            p -> new TooltipItem(p.stacksTo(1).rarity(Rarity.UNCOMMON), "popobawa_wing_ornament", 3));

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(NURIKABE_HELMET, MERMAID_LEGGINGS, TEAR_BRACELET, WING_ORNAMENT);
    }

    public static void init(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(FolkGearEvents::onPlayerTick);
    }
}
