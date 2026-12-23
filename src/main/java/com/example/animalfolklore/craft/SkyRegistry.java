package com.example.animalfolklore.craft;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModItems;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 하늘·번개 장비 (2026-12-16 사용자 지정) 와 새 드랍 재료.
 * <ul>
 *   <li>번개구슬 목걸이 (목 장신구): 번개 피해 -60%, 마비 60% 버팀, 밀치기 저항 +10%.</li>
 *   <li>하늘 깃털 (하피의 깃털 + 로크의 깃털) · 하늘 깃털 갑옷 4종 · 천상의 궁 (한 번에 두 발, 마법부여 최대 단계 +1, 하프 소리).</li>
 *   <li>라이주 가죽 갑옷 4종 · 뇌수의 번개구슬 완드 (좌클릭 16칸 번개, 우클릭 둘레 10칸 번개).</li>
 *   <li>번개바지 = 기존 '번개를 두른 깃털 바지': 네더라이트 바지 + 하늘 깃털 (대장장이 작업대, 견본 없이).</li>
 * </ul>
 */
public final class SkyRegistry {
    private SkyRegistry() {}

    // ---- 새 드랍 재료 ----
    public static final DeferredItem<TooltipItem> LUWU_CLAW = material("luwu_claw");
    public static final DeferredItem<TooltipItem> AMAROK_CLAW = material("amarok_claw");
    public static final DeferredItem<TooltipItem> BIFANG_WHITE_BEAK = material("bifang_white_beak");
    public static final DeferredItem<TooltipItem> FIRE_RAT_INCISOR = material("fire_rat_incisor");
    public static final DeferredItem<TooltipItem> EARTH_TURTLE_HEART = material("earth_turtle_heart");
    public static final DeferredItem<TooltipItem> UMIBOZU_TORN_ROBE = material("umibozu_torn_robe");

    private static DeferredItem<TooltipItem> material(String name) {
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, 1), p -> p.rarity(Rarity.UNCOMMON));
    }

    // ---- 하늘 깃털 ----
    public static final DeferredItem<TooltipItem> SKY_FEATHER = ModItems.ITEMS.registerItem("sky_feather",
            p -> new TooltipItem(p, "sky_feather", 1), p -> p.rarity(Rarity.UNCOMMON));

    public static final DeferredItem<TooltipItem> THUNDER_ORB_NECKLACE = ModItems.ITEMS.registerItem("thunder_orb_necklace",
            p -> new TooltipItem(p, "thunder_orb_necklace", 4), p -> p.stacksTo(1).rarity(Rarity.RARE));

    static ResourceKey<EquipmentAsset> asset(String name) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID, AnimalFolklore.id(name));
    }

    static ArmorMaterial armor(String name, int durability, int[] def, int enchant, net.minecraft.core.Holder<SoundEvent> sound, float tough, float kb) {
        Map<ArmorType, Integer> d = new EnumMap<>(ArmorType.class);
        d.put(ArmorType.HELMET, def[0]);
        d.put(ArmorType.CHESTPLATE, def[1]);
        d.put(ArmorType.LEGGINGS, def[2]);
        d.put(ArmorType.BOOTS, def[3]);
        d.put(ArmorType.BODY, def[1] + 2);
        return new ArmorMaterial(durability, d, enchant, sound, tough, kb,
                TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_" + name + "_armor")), asset(name));
    }

    /** 하늘 깃털 갑옷: 하위신수 단계 (방어 합 19, 강도 합 9). 단계표는 gear/BeastArmorStats. 하늘 깃털로 고친다. */
    static final ArmorMaterial SKY_FEATHER_MATERIAL = armor("sky_feather", 33, new int[]{3, 7, 6, 3}, 20, SoundEvents.ARMOR_EQUIP_ELYTRA, 2.25f, 0.0f);
    /** 라이주 가죽 갑옷: 중간보스 단계 (방어 합 21, 강도 합 12). 라이주의 꼬리로 고친다. */
    static final ArmorMaterial RAIJU_MATERIAL = armor("raiju_hide", 37, new int[]{3, 8, 7, 3}, 15, SoundEvents.ARMOR_EQUIP_LEATHER, 3.0f, 0.0f);

    private static DeferredItem<TooltipItem> piece(String name, ArmorMaterial m, ArmorType type, Rarity rarity) {
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, 1), p -> p.humanoidArmor(m, type).rarity(rarity));
    }

    public static final DeferredItem<TooltipItem> SKY_HELMET = piece("sky_feather_helmet", SKY_FEATHER_MATERIAL, ArmorType.HELMET, Rarity.UNCOMMON);
    public static final DeferredItem<TooltipItem> SKY_CHESTPLATE = piece("sky_feather_chestplate", SKY_FEATHER_MATERIAL, ArmorType.CHESTPLATE, Rarity.UNCOMMON);
    public static final DeferredItem<TooltipItem> SKY_LEGGINGS = piece("sky_feather_leggings", SKY_FEATHER_MATERIAL, ArmorType.LEGGINGS, Rarity.UNCOMMON);
    public static final DeferredItem<TooltipItem> SKY_BOOTS = piece("sky_feather_boots", SKY_FEATHER_MATERIAL, ArmorType.BOOTS, Rarity.UNCOMMON);
    public static final DeferredItem<TooltipItem> RAIJU_HELMET = piece("raiju_hide_helmet", RAIJU_MATERIAL, ArmorType.HELMET, Rarity.RARE);
    public static final DeferredItem<TooltipItem> RAIJU_CHESTPLATE = piece("raiju_hide_chestplate", RAIJU_MATERIAL, ArmorType.CHESTPLATE, Rarity.RARE);
    public static final DeferredItem<TooltipItem> RAIJU_LEGGINGS = piece("raiju_hide_leggings", RAIJU_MATERIAL, ArmorType.LEGGINGS, Rarity.RARE);
    public static final DeferredItem<TooltipItem> RAIJU_BOOTS = piece("raiju_hide_boots", RAIJU_MATERIAL, ArmorType.BOOTS, Rarity.RARE);

    /** 천상의 궁: 내구도 500 (활 384), 하늘 깃털로 고친다. */
    public static final DeferredItem<CelestialBowItem> CELESTIAL_BOW = ModItems.ITEMS.registerItem("celestial_bow", CelestialBowItem::new,
            p -> p.durability(500).enchantable(1).repairable(TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_celestial_bow"))).rarity(Rarity.EPIC));

    /** 뇌수의 번개구슬 완드: 내구도 300, 라이주의 꼬리로 고친다. 공격 속도 1.0 (좌클릭 1초마다 힘껏). */
    public static final DeferredItem<ThunderWandItem> THUNDER_WAND = ModItems.ITEMS.registerItem("thunder_orb_wand", ThunderWandItem::new,
            p -> p.durability(300).repairable(TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_thunder_orb_wand"))).rarity(Rarity.EPIC)
                    .attributes(net.minecraft.world.item.component.ItemAttributeModifiers.builder()
                            .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED,
                                    new net.minecraft.world.entity.ai.attributes.AttributeModifier(AnimalFolklore.id("thunder_wand_speed"), -3.0,
                                            net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                                    net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND).build()));

    /** 번개구슬 완드의 번개 (번개 피해 태그에 들어 있어 번개 저항이 막는다). */
    public static final ResourceKey<DamageType> THUNDER_ORB_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("thunder_orb"));

    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, AnimalFolklore.MODID);
    /** 천상의 궁: 하프 줄을 튕기는 듯한 소리 (tools/sky_sounds.py 합성). */
    public static final DeferredHolder<SoundEvent, SoundEvent> HARP_SHOT = SOUNDS.register("item.celestial_bow.shoot",
            id -> SoundEvent.createVariableRangeEvent(id));

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(SKY_FEATHER, THUNDER_ORB_NECKLACE, SKY_HELMET, SKY_CHESTPLATE, SKY_LEGGINGS, SKY_BOOTS, CELESTIAL_BOW,
                RAIJU_HELMET, RAIJU_CHESTPLATE, RAIJU_LEGGINGS, RAIJU_BOOTS, THUNDER_WAND,
                LUWU_CLAW, AMAROK_CLAW, BIFANG_WHITE_BEAK, FIRE_RAT_INCISOR, EARTH_TURTLE_HEART, UMIBOZU_TORN_ROBE);
    }

    public static void init(IEventBus modBus) {
        SOUNDS.register(modBus);
        NeoForge.EVENT_BUS.addListener(SkyEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(SkyEvents::onDamage);
        NeoForge.EVENT_BUS.addListener(SkyEvents::onAttack);
    }
}
