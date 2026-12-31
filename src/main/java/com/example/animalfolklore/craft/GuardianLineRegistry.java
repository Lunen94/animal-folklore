package com.example.animalfolklore.craft;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEffects;
import com.example.animalfolklore.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 주작·현무·백호 계열 장비 (2026-12-17 사용자 지정, 외형은 게시판 [411] 시안).
 * <ul>
 *   <li>주작: 필방의 부리 반지 (반지) · 내열 비늘 · 내열 비늘 갑옷 4종 · 지옥불꽃 창 · 필방 불깃 갑옷 4종 · 필방의 불깃 부채.</li>
 *   <li>현무: 검은 물결비단 망토 (등) · 먹빛 물비단 · 먹빛 물비단 옷 4종 · 검은 비단 채찍 · 대지거북 등딱지 갑옷 4종 · 대지거북의 방패 (아스피도켈론 드랍) 조합법.</li>
 *   <li>백호: 가벼운 흰 범 허리띠 (허리) · 쇠바늘 흰털 · 쇠바늘 흰털 갑옷 4종 · 아마로크 발톱 장갑 · 육오 털가죽 갑옷 4종 · 육오의 발톱 전투도끼.</li>
 * </ul>
 * 효과는 {@link GuardianLineEvents}, 그림·조합법·번역은 tools/guardian_line_gen.py.
 */
public final class GuardianLineRegistry {
    private GuardianLineRegistry() {}

    // ---- 상태 효과 ----
    /** 산군의 노기 (육오의 발톱 전투도끼 우클릭): 공격 속도 +0.2, 공격력 +2, 이동 속도 +20%, 받는 피해 -2. */
    public static final DeferredHolder<MobEffect, LuwuFuryEffect> LUWU_FURY = ModEffects.EFFECTS.register("luwu_fury", LuwuFuryEffect::new);

    // ---- 재료 ----
    public static final DeferredItem<TooltipItem> HEAT_SCALE = material("heat_scale", true);
    public static final DeferredItem<TooltipItem> INK_SILK = material("ink_silk", false);
    public static final DeferredItem<TooltipItem> BRISTLE_WHITE_FUR = material("bristle_white_fur", false);

    private static DeferredItem<TooltipItem> material(String name, boolean fireproof) {
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, 1),
                p -> fireproof ? p.rarity(Rarity.UNCOMMON).fireResistant() : p.rarity(Rarity.UNCOMMON));
    }

    // ---- 장신구 ----
    public static final DeferredItem<TooltipItem> BIFANG_BEAK_RING = accessory("bifang_beak_ring", 4);
    public static final DeferredItem<TooltipItem> BLACK_WAVE_CAPE = accessory("black_wave_silk_cape", 4);
    public static final DeferredItem<TooltipItem> WHITE_TIGER_BELT = accessory("light_white_tiger_belt", 4);

    private static DeferredItem<TooltipItem> accessory(String name, int lines) {
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, lines), p -> p.stacksTo(1).rarity(Rarity.RARE));
    }

    // ---- 갑옷 ----
    /** 하위신수 단계 재료 갑옷 (방어·강도 합): 먹빛 물비단 20·10, 쇠바늘 흰털 21·11, 내열 비늘 23·13 (사용자 결정 2026-12-28). */
    static final ArmorMaterial HEAT_SCALE_MAT = SkyRegistry.armor("heat_scale", 35, new int[]{4, 8, 7, 4}, 18, SoundEvents.ARMOR_EQUIP_IRON, 3.25f, 0.0f);
    static final ArmorMaterial INK_SILK_MAT = SkyRegistry.armor("ink_silk", 35, new int[]{3, 8, 7, 4}, 20, SoundEvents.ARMOR_EQUIP_LEATHER, 3.0f, 0.0f);
    static final ArmorMaterial BRISTLE_WHITE_FUR_MAT = SkyRegistry.armor("bristle_white_fur", 35, new int[]{3, 8, 7, 3}, 18, SoundEvents.ARMOR_EQUIP_LEATHER, 2.75f, 0.0f);
    /** 중간보스 단계 재료 갑옷 (방어·강도 합): 필방 24·13, 육오 23·14, 대지거북 25·15. 등딱지는 밀치기 저항 +5%씩. */
    static final ArmorMaterial BIFANG_FLAME_MAT = SkyRegistry.armor("bifang_flame", 48, new int[]{4, 9, 7, 4}, 15, SoundEvents.ARMOR_EQUIP_ELYTRA, 3.25f, 0.0f);
    static final ArmorMaterial EARTH_TURTLE_MAT = SkyRegistry.armor("earth_turtle", 48, new int[]{4, 9, 8, 4}, 12, SoundEvents.ARMOR_EQUIP_TURTLE, 3.75f, 0.05f);
    static final ArmorMaterial LUWU_PELT_MAT = SkyRegistry.armor("luwu_pelt", 48, new int[]{4, 8, 7, 4}, 15, SoundEvents.ARMOR_EQUIP_LEATHER, 3.5f, 0.0f);

    private static final ArmorType[] TYPES = {ArmorType.HELMET, ArmorType.CHESTPLATE, ArmorType.LEGGINGS, ArmorType.BOOTS};
    private static final String[] PARTS = {"helmet", "chestplate", "leggings", "boots"};

    @SuppressWarnings("unchecked")
    private static DeferredItem<TooltipItem>[] set(String name, ArmorMaterial m, Rarity rarity, boolean fireproof) {
        DeferredItem<TooltipItem>[] out = new DeferredItem[4];
        for (int i = 0; i < 4; i++) {
            ArmorType type = TYPES[i];
            out[i] = ModItems.ITEMS.registerItem(name + "_" + PARTS[i], p -> new TooltipItem(p, name + "_armor", 1), p -> {
                Item.Properties q = p.humanoidArmor(m, type).rarity(rarity);
                return fireproof ? q.fireResistant() : q;
            });
        }
        return out;
    }

    public static final DeferredItem<TooltipItem>[] HEAT_SCALE_ARMOR = set("heat_scale", HEAT_SCALE_MAT, Rarity.UNCOMMON, true);
    public static final DeferredItem<TooltipItem>[] BIFANG_FLAME_ARMOR = set("bifang_flame", BIFANG_FLAME_MAT, Rarity.RARE, true);
    public static final DeferredItem<TooltipItem>[] INK_SILK_ARMOR = set("ink_silk", INK_SILK_MAT, Rarity.UNCOMMON, false);
    public static final DeferredItem<TooltipItem>[] EARTH_TURTLE_ARMOR = set("earth_turtle", EARTH_TURTLE_MAT, Rarity.RARE, false);
    public static final DeferredItem<TooltipItem>[] BRISTLE_WHITE_FUR_ARMOR = set("bristle_white_fur", BRISTLE_WHITE_FUR_MAT, Rarity.UNCOMMON, false);
    public static final DeferredItem<TooltipItem>[] LUWU_PELT_ARMOR = set("luwu_pelt", LUWU_PELT_MAT, Rarity.RARE, false);

    // ---- 무기 ----
    private static ItemAttributeModifiers melee(String name, double damage, double speed, double reach) {
        var b = ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Identifier.withDefaultNamespace("base_attack_damage"), damage - 1.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Identifier.withDefaultNamespace("base_attack_speed"), speed - 4.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        if (reach > 0) b.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(AnimalFolklore.id(name + "_reach"), reach, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        return b.build();
    }

    private static Item.Properties weapon(Item.Properties p, String name, ToolMaterial tm, double damage, double speed, double reach) {
        return p.sword(tm, (float) (damage - 1.0 - tm.attackDamageBonus()), (float) (speed - 4.0)).attributes(melee(name, damage, speed, reach)).repairable(com.example.animalfolklore.gear.GearRegistry.repairs(name));
    }

    /** 지옥불꽃 창: 피해 8, 공격 속도 1.2, 사거리 +1. 찌르는 동작. 맞으면 5초 불. */
    public static final double SPEAR_REACH = 1.0;
    public static final DeferredItem<TooltipItem> HELLFIRE_SPEAR = ModItems.ITEMS.registerItem("hellfire_spear", p -> new TooltipItem(p, "hellfire_spear", 2),
            p -> weapon(p, "hellfire_spear", ToolMaterial.DIAMOND, 7.0, 1.2, SPEAR_REACH).fireResistant().rarity(Rarity.RARE)
                    .component(DataComponents.SWING_ANIMATION, new SwingAnimation(SwingAnimationType.STAB, 10)));
    /** 검은 비단 채찍: 피해 4, 공격 속도 2.0 (빠름), 사거리 창 + 0.5. 맞으면 실명 3초 · 느려짐 5초. */
    public static final DeferredItem<TooltipItem> BLACK_SILK_WHIP = ModItems.ITEMS.registerItem("black_silk_whip", p -> new TooltipItem(p, "black_silk_whip", 2),
            p -> weapon(p, "black_silk_whip", ToolMaterial.IRON, 4.0, 2.0, SPEAR_REACH + 0.5).rarity(Rarity.RARE)
                    .component(DataComponents.SWING_ANIMATION, new SwingAnimation(SwingAnimationType.WHACK, 8)));
    /** 아마로크 발톱 장갑: 피해 6, 공격 속도 1.6. 한 번 휘두르면 두 번 벤다 (두 번째 0.2초 뒤, 공격력의 60%), 벨 때마다 출혈. */
    public static final DeferredItem<TooltipItem> AMAROK_CLAW_GLOVES = ModItems.ITEMS.registerItem("amarok_claw_gloves", p -> new TooltipItem(p, "amarok_claw_gloves", 3),
            p -> weapon(p, "amarok_claw_gloves", ToolMaterial.DIAMOND, 6.0, 1.6, 0.0).rarity(Rarity.RARE));
    /** 육오의 발톱 전투도끼: 피해 13, 공격 속도 0.8. 25% 출혈 5초. 우클릭 산군의 노기 (60초에 한 번). */
    public static final DeferredItem<LuwuAxeItem> LUWU_CLAW_AXE = ModItems.ITEMS.registerItem("luwu_claw_battleaxe", LuwuAxeItem::new,
            p -> weapon(p, "luwu_claw_battleaxe", ToolMaterial.DIAMOND, 11.0, 0.8, 0.0).rarity(Rarity.EPIC)
                    .component(DataComponents.SWING_ANIMATION, new SwingAnimation(SwingAnimationType.WHACK, 14)));
    /** 필방의 불깃 부채: 내구도 400, 필방의 불깃으로 고친다. 공격 속도 1.0. */
    public static final DeferredItem<BifangFanItem> BIFANG_FAN = ModItems.ITEMS.registerItem("bifang_flame_fan", BifangFanItem::new,
            p -> p.durability(400).repairable(TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_bifang_flame_fan"))).fireResistant().rarity(Rarity.EPIC)
                    .attributes(ItemAttributeModifiers.builder()
                            .add(Attributes.ATTACK_SPEED, new AttributeModifier(AnimalFolklore.id("bifang_fan_speed"), -3.0, AttributeModifier.Operation.ADD_VALUE),
                                    EquipmentSlotGroup.MAINHAND).build()));

    /** 아마로크 발톱 장갑의 두 번째 벰 (무적 시간 무시). */
    public static final ResourceKey<DamageType> CLAW_SLASH = ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("amarok_claw_slash"));
    /** 필방의 불깃 부채 불꽃 (마법 4, 불 6 은 DamageRules 가 더한다. 사용자 결정 2026-12-26). */
    public static final ResourceKey<DamageType> FAN_FLAME = ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("bifang_fan_flame"));
    /** 필방의 불깃 부채 소용돌이 (마법 2 + 불 4). */
    public static final ResourceKey<DamageType> FAN_VORTEX = ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("bifang_fan_vortex"));

    public static List<DeferredItem<? extends Item>> tabItems() {
        List<DeferredItem<? extends Item>> out = new ArrayList<>();
        out.add(BIFANG_BEAK_RING);
        out.add(HEAT_SCALE);
        out.addAll(List.of(HEAT_SCALE_ARMOR));
        out.add(HELLFIRE_SPEAR);
        out.addAll(List.of(BIFANG_FLAME_ARMOR));
        out.add(BIFANG_FAN);
        out.add(BLACK_WAVE_CAPE);
        out.add(INK_SILK);
        out.addAll(List.of(INK_SILK_ARMOR));
        out.add(BLACK_SILK_WHIP);
        out.addAll(List.of(EARTH_TURTLE_ARMOR));
        out.add(WHITE_TIGER_BELT);
        out.add(BRISTLE_WHITE_FUR);
        out.addAll(List.of(BRISTLE_WHITE_FUR_ARMOR));
        out.add(AMAROK_CLAW_GLOVES);
        out.addAll(List.of(LUWU_PELT_ARMOR));
        out.add(LUWU_CLAW_AXE);
        return out;
    }

    public static void init(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(GuardianLineEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(GuardianLineEvents::onDamage);
        NeoForge.EVENT_BUS.addListener(GuardianLineEvents::onDamaged);
        NeoForge.EVENT_BUS.addListener(GuardianLineEvents::onAttack);
        NeoForge.EVENT_BUS.addListener(GuardianLineEvents::onServerTick);
    }
}
