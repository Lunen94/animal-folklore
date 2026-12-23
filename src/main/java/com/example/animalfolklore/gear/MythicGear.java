package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.imugi.ImugiRegistry;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEffects;
import com.example.animalfolklore.registry.ModItems;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 신화 금속 장비 (사용자 결정 2026-12-22): 이무기의 금속가죽 · 이무기 창 · 얼어붙은 오리할콘 전쟁갑옷 4종 · 얼어붙은 전쟁둔기.
 * 이무기 갑옷 4종은 ImugiRegistry (ID 그대로, 외형과 조합만 바뀜). 입은 모습은 BeastArmorLayer 의 입체 모델.
 * 얼어붙은 장비의 능력은 MythicEvents.
 */
public final class MythicGear {
    private MythicGear() {}

    public static final DeferredItem<TooltipItem> IMUGI_METALHIDE = ModItems.ITEMS.registerItem("imugi_metalhide",
            p -> new TooltipItem(p, "imugi_metalhide", 1), p -> p.rarity(Rarity.EPIC).fireResistant());

    private static TagKey<Item> tag(String name) {
        return TagKey.create(Registries.ITEM, AnimalFolklore.id(name));
    }

    private static ItemAttributeModifiers melee(double damage, double speed, double reach) {
        var add = AttributeModifier.Operation.ADD_VALUE;
        var b = ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Identifier.withDefaultNamespace("base_attack_damage"), damage - 1.0, add), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Identifier.withDefaultNamespace("base_attack_speed"), speed - 4.0, add), EquipmentSlotGroup.MAINHAND);
        if (reach > 0) b.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(AnimalFolklore.id("spear_reach"), reach, add), EquipmentSlotGroup.MAINHAND);
        return b.build();
    }

    private static DeferredItem<TooltipItem> weapon(String name, ToolMaterial tm, double damage, double speed, double reach, Rarity rarity, SwingAnimation swing) {
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, name.equals("frozen_war_mace") ? 3 : 2),
                p -> p.sword(tm, (float) (damage - 1.0 - tm.attackDamageBonus()), (float) (speed - 4.0)).attributes(melee(damage, speed, reach))
                        .fireResistant().rarity(rarity).component(DataComponents.SWING_ANIMATION, swing));
    }

    /** 이무기 창: 피해 10 + 물 6, 공격 속도 1.2, 사거리 +1, 찌르기. 독은 독니검과 같다 (ImugiGearEvents). */
    public static final DeferredItem<TooltipItem> IMUGI_SPEAR = weapon("imugi_spear", ImugiRegistry.IMUGI_TOOL, 10.0, 1.2, 1.0, Rarity.EPIC,
            new SwingAnimation(SwingAnimationType.STAB, 10));

    public static final DeferredHolder<MobEffect, FrostBerserkEffect> FROST_BERSERK = ModEffects.EFFECTS.register("frost_berserk", FrostBerserkEffect::new);

    public static final ToolMaterial FROZEN_TOOL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2200, 9.0f, 4.0f, 15, tag("repairs_frozen_war_mace"));
    /** 얼어붙은 전쟁둔기: 피해 11 + 냉기 5, 공격 속도 0.8, 기절 15%·얼어붙음 25%, 휩쓸기 없음. 현무 망치와 같은 두 손 내려찍기 모션. */
    public static final DeferredItem<TooltipItem> FROZEN_WAR_MACE = weapon("frozen_war_mace", FROZEN_TOOL, 11.0, 0.8, 0.0, Rarity.RARE,
            new SwingAnimation(SwingAnimationType.WHACK, 17));

    private static final ArmorMaterial FROZEN = frozen();

    private static ArmorMaterial frozen() {
        Map<ArmorType, Integer> d = new EnumMap<>(ArmorType.class);
        d.put(ArmorType.HELMET, 4);
        d.put(ArmorType.CHESTPLATE, 8);
        d.put(ArmorType.LEGGINGS, 7);
        d.put(ArmorType.BOOTS, 3);
        d.put(ArmorType.BODY, 11);
        return new ArmorMaterial(37, d, 15, SoundEvents.ARMOR_EQUIP_NETHERITE, 3.0f, 0.1f, tag("repairs_frozen_orichalcum"),
                ResourceKey.create(EquipmentAssets.ROOT_ID, AnimalFolklore.id("frozen_orichalcum")));   // 자산 파일 없음: 입체 모델만 그린다
    }

    private static DeferredItem<TooltipItem> piece(ArmorType type) {
        String name = "frozen_orichalcum_" + type.getName();
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, type == ArmorType.LEGGINGS ? 1 : 2), p -> {
            Item.Properties q = p.humanoidArmor(FROZEN, type).rarity(Rarity.RARE).fireResistant();
            if (type != ArmorType.BOOTS) return q;
            var add = AttributeModifier.Operation.ADD_VALUE;
            Identifier id = Identifier.withDefaultNamespace("armor.boots");   // 무거운 부츠: 이동 속도 -15%
            return q.attributes(ItemAttributeModifiers.builder()
                    .add(Attributes.ARMOR, new AttributeModifier(id, 3.0, add), EquipmentSlotGroup.FEET)
                    .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, 3.0, add), EquipmentSlotGroup.FEET)
                    .add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, 0.1, add), EquipmentSlotGroup.FEET)
                    .add(Attributes.MOVEMENT_SPEED, new AttributeModifier(AnimalFolklore.id("frozen_boots_weight"), -0.15, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.FEET)
                    .build());
        });
    }

    public static final DeferredItem<TooltipItem> FROZEN_HELMET = piece(ArmorType.HELMET);
    public static final DeferredItem<TooltipItem> FROZEN_CHESTPLATE = piece(ArmorType.CHESTPLATE);
    public static final DeferredItem<TooltipItem> FROZEN_LEGGINGS = piece(ArmorType.LEGGINGS);
    public static final DeferredItem<TooltipItem> FROZEN_BOOTS = piece(ArmorType.BOOTS);

    /** 입체 모델로 그리는 세트: 0 이무기 금속가죽, 1 얼어붙은 오리할콘, 아니면 -1. */
    public static int setOf(ItemStack s) {
        if (s.isEmpty()) return -1;
        if (s.is(ImugiRegistry.IMUGI_HELMET.get()) || s.is(ImugiRegistry.IMUGI_CHESTPLATE.get()) || s.is(ImugiRegistry.IMUGI_LEGGINGS.get()) || s.is(ImugiRegistry.IMUGI_BOOTS.get())) return 0;
        if (s.is(FROZEN_HELMET.get()) || s.is(FROZEN_CHESTPLATE.get()) || s.is(FROZEN_LEGGINGS.get()) || s.is(FROZEN_BOOTS.get())) return 1;
        return -1;
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        List<DeferredItem<? extends Item>> l = new java.util.ArrayList<>(List.of(IMUGI_METALHIDE, IMUGI_SPEAR, FROZEN_HELMET, FROZEN_CHESTPLATE, FROZEN_LEGGINGS, FROZEN_BOOTS, FROZEN_WAR_MACE));
        l.addAll(JormGear.tabItems());
        return l;
    }

    public static void init() {
        JormGear.init();
        com.example.animalfolklore.combat.Cue.init();
        com.example.animalfolklore.worldgen.WhiteTigerTrail.init();
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, DamageRules::onDamage);
        NeoForge.EVENT_BUS.addListener(MythicEvents::onDamage);
        NeoForge.EVENT_BUS.addListener(MythicEvents::onDamaged);
        NeoForge.EVENT_BUS.addListener(MythicEvents::onAttack);
        NeoForge.EVENT_BUS.addListener(MythicEvents::onSweep);
        NeoForge.EVENT_BUS.addListener(MythicEvents::onPlayerTick);
    }
}
