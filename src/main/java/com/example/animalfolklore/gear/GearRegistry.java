package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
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
 * 신수 장비 진화 (대장장이 작업대, 견본 없이):
 * 다이아몬드 + 하위 신수 재료 → 하위 신수 장비(막이 방어구·하위 검) → + 신수의 혼(검은 사방의 혼) → 사방신 장비·사신검 → + 기린의 혼 → 기린 장비·기린검.
 * 진화할수록 마법부여 최대 단계가 오른다 ({@link TierEnchant}). 새 마법부여 (신수 사냥 · 갑옷 꿰뚫기), 오행 상극.
 */
public final class GearRegistry {
    private GearRegistry() {}

    // ---- 재질 ----
    public static final TagKey<Item> DIVINE_MATERIALS = TagKey.create(Registries.ITEM, AnimalFolklore.id("divine_materials"));

    static ArmorMaterial material(String asset, int durability, int[] defense, int enchant, float tough, float kb, String repair) {
        Map<ArmorType, Integer> d = new EnumMap<>(ArmorType.class);
        d.put(ArmorType.HELMET, defense[0]);
        d.put(ArmorType.CHESTPLATE, defense[1]);
        d.put(ArmorType.LEGGINGS, defense[2]);
        d.put(ArmorType.BOOTS, defense[3]);
        d.put(ArmorType.BODY, defense[1] + 3);
        return new ArmorMaterial(durability, d, enchant, SoundEvents.ARMOR_EQUIP_NETHERITE, tough, kb,
                TagKey.create(Registries.ITEM, AnimalFolklore.id(repair)), asset(asset));
    }

    static ResourceKey<EquipmentAsset> asset(String name) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID, AnimalFolklore.id(name));
    }

    /** 사방신 진화 장비 (현무 투구·주작 갑옷·청룡 각반·백호 신발 합 26, 강도 16). 단계표는 {@link BeastArmorStats}. */
    static final int[] GUARDIAN_DEF = {5, 9, 8, 4};
    static final float GUARDIAN_TOUGH = 4.0f, GUARDIAN_KB = 0.15f;
    /** 기린 진화 장비: 합 28, 강도 18. */
    static final int[] QILIN_DEF = {5, 10, 8, 5};
    static final float QILIN_TOUGH = 4.5f, QILIN_KB = 0.2f;

    private static final ArmorMaterial BLACK_TORTOISE = material("black_tortoise", 74, GUARDIAN_DEF, 18, GUARDIAN_TOUGH, GUARDIAN_KB, "repairs_black_tortoise_helmet");
    private static final ArmorMaterial VERMILION = material("vermilion", 74, GUARDIAN_DEF, 18, GUARDIAN_TOUGH, GUARDIAN_KB, "repairs_vermilion_chestplate");
    private static final ArmorMaterial AZURE_DRAGON = material("azure_dragon", 74, GUARDIAN_DEF, 18, GUARDIAN_TOUGH, GUARDIAN_KB, "repairs_azure_dragon_leggings");
    private static final ArmorMaterial WHITE_TIGER = material("white_tiger", 74, GUARDIAN_DEF, 18, GUARDIAN_TOUGH, GUARDIAN_KB, "repairs_white_tiger_boots");
    private static final ArmorMaterial QILIN = material("qilin", 93, QILIN_DEF, 22, QILIN_TOUGH, QILIN_KB, "repairs_qilin_armor");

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

    // ---- 혼 (진화 재료) ----
    /** 소혼 (하위 사방의 혼): 내열 비늘 + 쇠바늘 흰털 + 먹빛 물비단 + 하늘 깃털. 다이아몬드 검을 소혼검으로. */
    public static final DeferredItem<TooltipItem> LESSER_FOUR_SOUL = soul("lesser_four_soul", Rarity.RARE);
    /** 신수의 혼: 보스 재료 8 + 네더라이트 주괴. 하위 신수 장비를 사방신 장비로. */
    public static final DeferredItem<TooltipItem> VERMILION_SOUL = soul("vermilion_soul", Rarity.EPIC);
    public static final DeferredItem<TooltipItem> BLACK_TORTOISE_SOUL = soul("black_tortoise_soul", Rarity.EPIC);
    public static final DeferredItem<TooltipItem> WHITE_TIGER_SOUL = soul("white_tiger_soul", Rarity.EPIC);
    public static final DeferredItem<TooltipItem> AZURE_DRAGON_SOUL = soul("azure_dragon_soul", Rarity.EPIC);
    /** 수호혼: 필방의 흰 부리 + 육오의 발톱 + 대지거북의 심장 + 뇌수의 번개 구슬. 소혼검을 수호신 검으로. */
    public static final DeferredItem<TooltipItem> GUARDIAN_SOUL = soul("guardian_soul", Rarity.EPIC);
    /** 사방혼 (사방의 혼): 주작·현무·백호·청룡의 혼 넷. 수호신 검을 사방신 검으로. */
    public static final DeferredItem<TooltipItem> FOUR_GUARDIAN_SOUL = soul("four_guardian_soul", Rarity.EPIC);
    /** 기린의 혼: 기린의 비늘 2 + 기린의 진기. 사방신 장비·사방신 검을 기린 장비·기린검으로. */
    public static final DeferredItem<TooltipItem> QILIN_SOUL = soul("qilin_soul", Rarity.EPIC);

    private static DeferredItem<TooltipItem> soul(String name, Rarity r) {
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, 2), p -> p.rarity(r).fireResistant()
                .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    }

    // ---- 검 (다이아몬드 7 → 소혼검 10 → 수호신 검 11.5 → 사방신 검 13 → 기린검 16) ----
    public static final net.minecraft.world.item.ToolMaterial DIVINE_TOOL = new net.minecraft.world.item.ToolMaterial(
            net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 3000, 9.0f, 4.0f, 18,
            TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_four_guardian_sword")));
    public static final net.minecraft.world.item.ToolMaterial QILIN_TOOL = new net.minecraft.world.item.ToolMaterial(
            net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 4000, 10.0f, 4.0f, 22,
            TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_qilin_armor")));
    /** 소혼검: 다이아몬드 검 + 소혼. 피해 10, 벨 때마다 15% 확률로 불·서리·마비·출혈 가운데 하나. */
    public static final DeferredItem<TooltipItem> LESSER_GUARDIAN_SWORD = ModItems.ITEMS.registerItem("lesser_guardian_sword",
            p -> new TooltipItem(p, "lesser_guardian_sword", 2), p -> p.sword(net.minecraft.world.item.ToolMaterial.NETHERITE, 5.0f, -2.4f).repairable(repairs("lesser_guardian_sword")).fireResistant().rarity(Rarity.RARE));
    /** 수호신 검: 소혼검 + 수호혼. 피해 11.5, 벨 때마다 20% 확률로 불·서리·마비·출혈 가운데 하나. */
    public static final DeferredItem<TooltipItem> GUARDIAN_SWORD = ModItems.ITEMS.registerItem("guardian_sword",
            p -> new TooltipItem(p, "guardian_sword", 2), p -> p.sword(net.minecraft.world.item.ToolMaterial.NETHERITE, 6.5f, -2.4f).repairable(repairs("guardian_sword")).fireResistant().rarity(Rarity.EPIC));
    /** 사방신 검 (四神劍): 수호신 검 + 사방혼. 피해 13. 벨 때마다 30% 확률로 불·서리·마비·출혈 가운데 하나. */
    public static final DeferredItem<TooltipItem> FOUR_GUARDIAN_SWORD = ModItems.ITEMS.registerItem("four_guardian_sword",
            p -> new TooltipItem(p, "four_guardian_sword", 3), p -> p.sword(DIVINE_TOOL, 8.0f, -2.4f).fireResistant().rarity(Rarity.EPIC));
    /** 기린검: 피해 16, 흙 속성. 벨 때마다 40% 확률로 두 가지 기운. */
    public static final DeferredItem<TooltipItem> QILIN_SWORD = ModItems.ITEMS.registerItem("qilin_sword",
            p -> new TooltipItem(p, "qilin_sword", 3), p -> p.sword(QILIN_TOOL, 15.0f, -2.4f).fireResistant().rarity(Rarity.EPIC));

    // ---- 진화 단계 (마법부여 최대 단계가 오른다) ----
    public static final TagKey<Item> TIER_LESSER = TagKey.create(Registries.ITEM, AnimalFolklore.id("tier/lesser"));
    public static final TagKey<Item> TIER_DIVINE = TagKey.create(Registries.ITEM, AnimalFolklore.id("tier/divine"));
    public static final TagKey<Item> TIER_QILIN = TagKey.create(Registries.ITEM, AnimalFolklore.id("tier/qilin"));

    /** 무기: 하위 +1, 사방신 +2, 기린 +3. 진화 갑옷은 +1·+2·+3·+5 ({@link GuardianArmor}), 만드는 갑옷 세트도 등급대로 +1·+2·+3·+5 ({@link SetBonus#enchant}). 그 밖 0. */
    public static int tierBonus(ItemStack s) {
        int armor = GuardianArmor.enchant(s);
        if (armor >= 0) return armor;
        int set = SetBonus.enchant(s);
        if (set > 0) return set;
        return s.is(TIER_QILIN) ? 3 : s.is(TIER_DIVINE) ? 2 : s.is(TIER_LESSER) ? 1 : 0;
    }

    // ---- 마법부여 ----
    public static final ResourceKey<Enchantment> DIVINE_BANE = ResourceKey.create(Registries.ENCHANTMENT, AnimalFolklore.id("divine_bane"));
    public static final ResourceKey<Enchantment> ARMOR_PIERCE = ResourceKey.create(Registries.ENCHANTMENT, AnimalFolklore.id("armor_pierce"));
    /** 마력 증폭: 마법 무기의 마법·불꽃 피해를 단계마다 6% 올린다. 날카로움 자리이며 신수 사냥과 함께 붙지 않는다 (사용자 요청 2026-12-25). */
    public static final ResourceKey<Enchantment> MAGIC_AMPLIFY = ResourceKey.create(Registries.ENCHANTMENT, AnimalFolklore.id("magic_amplify"));
    /** 직접 때리지 않고 마법으로만 공격하는 무기: 기린 지팡이·청룡 스테프·번개구슬 완드·불깃 부채. */
    public static final TagKey<net.minecraft.world.item.Item> MAGIC_WEAPON = TagKey.create(Registries.ITEM, AnimalFolklore.id("enchantable/magic_weapon"));

    /** 마법부여 값이 없는 이 모드의 장비(내구도가 있거나 머리·몸에 입는 것)에 값을 준다: 마법 부여대에 올릴 수 있다. */
    public static void onModifyComponents(net.neoforged.neoforge.event.ModifyDefaultComponentsEvent event) {
        for (var item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
            if (!AnimalFolklore.MODID.equals(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getNamespace())) continue;
            if (!gear(item) || item.components().has(DataComponents.ENCHANTABLE)) continue;
            event.modify(item, b -> b.set(DataComponents.ENCHANTABLE, new net.minecraft.world.item.enchantment.Enchantable(15)));
        }
    }

    /** 마법부여할 장비인가. 장신구(Curios)와 탈것의 마갑은 내구도도 붙일 마법부여도 없어 뺀다. */
    static boolean gear(net.minecraft.world.item.Item item) {
        if (item.components().has(DataComponents.MAX_DAMAGE)) return true;
        Equippable e = item.components().get(DataComponents.EQUIPPABLE);
        return e != null && e.slot().getType() == net.minecraft.world.entity.EquipmentSlot.Type.HUMANOID_ARMOR;
    }

    /** 수리 재료 태그: 만드는 재료로 고친다 (tools/repair_data.py 가 조합법에서 뽑는다). */
    public static TagKey<net.minecraft.world.item.Item> repairs(String name) {
        return TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_" + name));
    }

    // ---- 개발용 (CI 서버 시험) ----
    private static void repairTest(net.minecraft.server.level.ServerLevel level) {
        var reg = net.minecraft.core.registries.BuiltInRegistries.ITEM;
        for (var item : reg) {
            if (!AnimalFolklore.MODID.equals(reg.getKey(item).getNamespace()) || !item.components().has(DataComponents.MAX_DAMAGE)) continue;
            ItemStack s = item.getDefaultInstance();
            StringBuilder out = new StringBuilder("SMOKE repair " + reg.getKey(item).getPath() + " =");
            for (var m : reg) if (s.isValidRepairItem(m.getDefaultInstance())) out.append(' ').append(reg.getKey(m));
            System.out.println(out);
        }
        // 모루에 닳은 완드와 번개 구슬을 실제로 올려 본다
        var p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        ItemStack wand = com.example.animalfolklore.craft.SkyRegistry.THUNDER_WAND.get().getDefaultInstance();
        wand.setDamageValue(200);
        var anvil = new net.minecraft.world.inventory.AnvilMenu(0, p.getInventory());
        anvil.getSlot(0).set(wand);
        anvil.getSlot(1).set(new ItemStack(reg.getValue(AnimalFolklore.id("raiju_thunder_orb"))));
        anvil.createResult();
        ItemStack fixed = anvil.getSlot(2).getItem();
        System.out.println("SMOKE anvil wand worn 200 + orb -> " + fixed + " worn " + fixed.getDamageValue() + " cost " + anvil.getCost());
        anvil.getSlot(0).set(ItemStack.EMPTY);
        anvil.getSlot(1).set(ItemStack.EMPTY);
    }

    public static void selfTest(net.minecraft.server.level.ServerLevel level) {
        var all = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var table = all.getOrThrow(net.minecraft.tags.EnchantmentTags.IN_ENCHANTING_TABLE);
        int n = 0, bad = 0;
        for (var item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
            var id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
            if (!AnimalFolklore.MODID.equals(id.getNamespace()) || !gear(item)) continue;
            ItemStack s = item.getDefaultInstance();
            n++;
            StringBuilder out = new StringBuilder();
            int k = 0;
            for (var e : table) if (s.isPrimaryItemFor(e)) { k++; out.append(' ').append(e.getKey().identifier().getPath()); }
            int rolled = 0;
            for (int i = 0; i < 20; i++) if (!net.minecraft.world.item.enchantment.EnchantmentHelper.selectEnchantment(level.getRandom(), s, 30, table.stream()).isEmpty()) rolled++;
            boolean ok = s.isEnchantable() && k > 0 && rolled == 20;
            if (!ok) bad++;
            System.out.println("SMOKE table " + (ok ? "ok " : "BAD ") + id.getPath() + " rolled " + rolled + "/20:" + out);
        }
        System.out.println("SMOKE table total " + n + " bad " + bad);
        repairTest(level);
        DamageRules.selfTest(level);
    }

    private static DeferredItem<TooltipItem> piece(String name, ArmorMaterial m, ArmorType type, boolean winged, Rarity rarity) {
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, winged || type == ArmorType.BOOTS ? 2 : 1), p -> {
            Item.Properties q = p.humanoidArmor(m, type).rarity(rarity).fireResistant().attributes(GuardianArmor.attributes(name, m, type));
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

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(LESSER_FOUR_SOUL, GUARDIAN_SOUL, VERMILION_SOUL, BLACK_TORTOISE_SOUL,
                WHITE_TIGER_SOUL, AZURE_DRAGON_SOUL, FOUR_GUARDIAN_SOUL, QILIN_SOUL, LESSER_GUARDIAN_SWORD, GUARDIAN_SWORD, FOUR_GUARDIAN_SWORD, QILIN_SWORD,
                BLACK_TORTOISE_HELMET, VERMILION_CHESTPLATE, VERMILION_WINGED_CHESTPLATE, AZURE_DRAGON_LEGGINGS, WHITE_TIGER_BOOTS,
                QILIN_HELMET, QILIN_CHESTPLATE, QILIN_WINGED_CHESTPLATE, QILIN_LEGGINGS, QILIN_BOOTS);
    }

    public static void init(IEventBus modBus) {
        SetBonus.init();
        PieceBonus.init();
        ShellShield.init();
        EvoBonus.init();
        QilinSet.init();
        NeoForge.EVENT_BUS.addListener(DivineGearEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(DivineGearEvents::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(DivineGearEvents::onApplicable);
        NeoForge.EVENT_BUS.addListener(DivineGearEvents::onDeath);
        NeoForge.EVENT_BUS.addListener(TierEnchant::onAnvil);
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            for (var it : List.of(BLACK_TORTOISE_HELMET, VERMILION_CHESTPLATE, VERMILION_WINGED_CHESTPLATE, AZURE_DRAGON_LEGGINGS, WHITE_TIGER_BOOTS,
                    QILIN_HELMET, QILIN_CHESTPLATE, QILIN_WINGED_CHESTPLATE, QILIN_LEGGINGS, QILIN_BOOTS,
                    LESSER_GUARDIAN_SWORD, GUARDIAN_SWORD, FOUR_GUARDIAN_SWORD, QILIN_SWORD)) event.accept(it);
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            for (var it : List.of(LESSER_FOUR_SOUL, GUARDIAN_SOUL, VERMILION_SOUL, BLACK_TORTOISE_SOUL,
                    WHITE_TIGER_SOUL, AZURE_DRAGON_SOUL, FOUR_GUARDIAN_SOUL, QILIN_SOUL)) event.accept(it);
        }
    }

}
