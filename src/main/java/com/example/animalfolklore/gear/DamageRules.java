package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.craft.FolkTrinkets;
import com.example.animalfolklore.craft.GuardianLineRegistry;
import com.example.animalfolklore.craft.SkyRegistry;
import com.example.animalfolklore.effect.BleedingEffect;
import com.example.animalfolklore.gear.ElementCycle.Element;
import com.example.animalfolklore.compat.Accessories;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.jspecify.annotations.Nullable;

/**
 * 피해 종류 넷 (사용자 결정 2026-12-23).
 * <ul>
 *   <li><b>물리</b>: 방어력으로 줄인다. 출혈은 방어력을 절반만 적용한다.</li>
 *   <li><b>마법</b> (피해 종류 태그 animalfolklore:magic): 마법 방어(%)로 줄인다. 갑옷 꿰뚫기는 마법 방어도 그만큼 뚫는다.</li>
 *   <li><b>속성</b> (불·물·바람·쇠·황금): 속성 저항으로만 줄이고 상성 1.5배를 받는다. 화염·냉기·번개 같은 피해 종류와, 무기의 물리·마법 피해에 덧붙는 속성 피해.
 *       몹의 속성 공격 가운데 원래 방어력으로 줄던 것은 방어력도 함께 적용한다(예전 피해량 그대로).</li>
 *   <li><b>고정</b>: 줄지도 늘지도 않는다. 시듦(바닐라), 궁니르 +5 와 던진 궁니르 전부, 보스 즉사기(animalfolklore:true_damage).</li>
 * </ul>
 * 방어구의 속성치·마법 방어·독 저항, 장신구의 속성 피해 증가도 여기서 다룬다.
 */
public final class DamageRules {
    private DamageRules() {}

    public static final TagKey<DamageType> MAGIC = TagKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("magic"));
    public static final ResourceKey<DamageType> TRUE_DAMAGE = type("true_damage"), QILIN_ENERGY = type("qilin_energy"), AZURE_LIGHTNING = type("azure_lightning"), GUNGNIR_THROW = type("gungnir_throw");
    private static final ResourceKey<DamageType> NEO_POISON = ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath("neoforge", "poison"));
    private static final ResourceKey<Enchantment> SHARPNESS = vanilla("sharpness"), IMPALING = vanilla("impaling");
    private static final TagKey<EntityType<?>> DIVINE_BEASTS = TagKey.create(Registries.ENTITY_TYPE, AnimalFolklore.id("divine_beasts"));
    private static final TagKey<EntityType<?>> AQUATIC = TagKey.create(Registries.ENTITY_TYPE, Identifier.withDefaultNamespace("sensitive_to_impaling"));
    /** 장신구의 속성 피해 증가. */
    public static final float ACCESSORY_POWER = 0.05f;

    private static ResourceKey<DamageType> type(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id(name));
    }

    private static ResourceKey<Enchantment> vanilla(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, Identifier.withDefaultNamespace(name));
    }

    public static DamageSource source(ServerLevel level, ResourceKey<DamageType> type, @Nullable Entity direct, @Nullable Entity owner) {
        Holder<DamageType> h = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(type);
        return new DamageSource(h, direct, owner);
    }

    // ------------------------------------------------------------------ 방어구 표

    /** 방어구 한 부위: 속성, 속성치(%), 마법 방어(%), 독 저항(%). */
    public record Ward(@Nullable Element element, int points, int magic, int poison) {}

    private static final Map<String, Ward> WARDS = new HashMap<>();
    private static final String[] PIECES = {"helmet", "chestplate", "leggings", "boots"};
    private static final int[] VENOM = {20, 50, 30, 15};   // 투구·갑옷·각반·장화, 합 115

    private static void set(String name, Element e, int points, int magic, boolean venom) {
        for (int i = 0; i < 4; i++) WARDS.put(name + "_" + PIECES[i], new Ward(e, points, magic, venom ? VENOM[i] : 0));
    }

    /** 한 벌 합을 부위에 나눈다 (투구 20%, 갑옷 34%, 각반 26%, 신발 20%). 사용자 결정 2026-12-31: 1단계 30, 2단계 45, 사방신 60.
     *  마법 방어 (한 벌, 사용자 결정 2026-12-31): 1단계 30, 2단계 35, 이무기 45, 사방신 55, 청룡 65, 기린 80. */
    private static void suit(String name, Element e, int total, int magic, boolean venom) {
        int[] n = split(total), m = split(magic);
        for (int i = 0; i < 4; i++) WARDS.put(name + "_" + PIECES[i], new Ward(e, n[i], m[i], venom ? VENOM[i] : 0));
    }

    /** 한 벌 합 → 투구·갑옷·각반·신발. */
    private static int[] split(int total) {
        int side = total / 5, chest = Math.round(total * 0.34f);
        return new int[]{side, chest, total - side * 2 - chest, side};
    }

    private static void one(Element e, int points, int magic, String... items) {
        for (String s : items) WARDS.put(s, new Ward(e, points, magic, 0));
    }

    static {
        suit("heat_scale", Element.FIRE, 30, 30, false);
        suit("ink_silk", Element.WATER, 30, 30, false);
        suit("sky_feather", Element.WIND, 30, 30, false);
        suit("bristle_white_fur", Element.METAL, 30, 30, false);
        suit("bifang_flame", Element.FIRE, 45, 35, false);
        suit("earth_turtle", Element.WATER, 45, 35, false);
        suit("raiju_hide", Element.WIND, 45, 35, false);
        suit("luwu_pelt", Element.METAL, 45, 35, false);
        suit("jormungandr", Element.WATER, 45, 35, true);
        suit("imugi", Element.WATER, 40, 45, true);   // 불·바람·쇠 +2 는 ImugiSet
        suit("vermilion_guard", Element.FIRE, 60, 55, false);
        suit("black_tortoise_guard", Element.WATER, 60, 55, false);
        suit("azure_dragon_guard", Element.WIND, 60, 65, false);
        suit("white_tiger_guard", Element.METAL, 60, 55, false);
        suit("qilin_guard", Element.GOLD, 28, 80, false);
        for (String q : PIECES) WARDS.computeIfPresent("qilin_guard_" + q, (k, w) -> new Ward(w.element(), 7, w.magic(), w.poison()));   // 속성치는 부위마다 7
        set("qilin", Element.GOLD, 15, 19, false);   // 진화 갑옷 (사용자 결정 2026-12-24): 속성 18 → 26 → 32 → 황금 15, 마법 방어는 2026-12-31 사용자 결정 7 → 8 → 13 → 19
        one(Element.GOLD, 15, 19, "qilin_winged_chestplate");
        one(Element.FIRE, 18, 7, "heatproof_scale_chestplate");
        one(Element.WATER, 18, 7, "flowing_frost_helmet");
        one(Element.WIND, 18, 7, "storm_feather_leggings");
        one(Element.METAL, 18, 7, "bristle_fur_boots");
        one(Element.FIRE, 26, 8, "blazing_heatproof_scale_chestplate");
        one(Element.WATER, 26, 8, "earth_turtle_flowing_frost_helmet");
        one(Element.WIND, 26, 8, "thunder_storm_feather_leggings");
        one(Element.METAL, 26, 8, "luwu_bristle_fur_boots");
        one(Element.FIRE, 32, 13, "vermilion_chestplate", "vermilion_winged_chestplate");
        one(Element.WATER, 32, 13, "black_tortoise_helmet");
        one(Element.WATER, 12, 7, "hel_half_helmet");   // 2단계 투구와 같은 마법 방어
        one(Element.WIND, 32, 13, "azure_dragon_leggings");
        one(Element.METAL, 32, 13, "white_tiger_boots");
    }

    private static @Nullable String path(@Nullable Identifier id) {
        return id != null && id.getNamespace().equals(AnimalFolklore.MODID) ? id.getPath() : null;
    }

    static @Nullable Ward ward(ItemStack s) {
        if (s.isEmpty()) return null;
        String p = path(BuiltInRegistries.ITEM.getKey(s.getItem()));
        return p == null ? null : WARDS.get(p);
    }

    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    /** 속성 피해를 줄이는 비율: 몹의 등급별 저항 + 입은 방어구의 속성치(이기는 속성은 그대로, 같은 속성은 절반). 음수면 더 받고, 1 이상이면 다치지 않는다. */
    public static float elementDefense(LivingEntity e, Element attack) {
        float n = mobResistance(e, attack);
        for (EquipmentSlot s : ARMOR) {
            Ward w = ward(e.getItemBySlot(s));
            if (w == null || w.element() == null) continue;
            if (w.element().beats(attack)) n += w.points();
            else if (w.element() == attack) n += w.points() * 0.5f;
        }
        if (FolkTrinkets.wearsBelt(e)) n += Element.FIRE.beats(attack) ? FolkTrinkets.BELT_FIRE : attack == Element.FIRE ? FolkTrinkets.BELT_FIRE * 0.5f : 0.0f;   // 지옥 파수꾼의 허리띠: 불 속성 +10
        if (com.example.animalfolklore.craft.FolkGear2.wearsWings(e)) n += Element.WIND.beats(attack) ? com.example.animalfolklore.craft.FolkGear2.WING_WIND : attack == Element.WIND ? com.example.animalfolklore.craft.FolkGear2.WING_WIND * 0.5f : 0.0f;   // 가루다의 금빛 날개
        int humbaba = com.example.animalfolklore.craft.HumbabaGear.gold(e);   // 일곱 광휘의 겉옷, 훔바바의 얼굴 부적
        if (humbaba > 0) n += Element.GOLD.beats(attack) ? humbaba : humbaba * 0.5f;
        int wet = com.example.animalfolklore.craft.FolkGear2.water(e);   // 누레온나의 젖은 비늘
        if (wet > 0) n += Element.WATER.beats(attack) ? wet : attack == Element.WATER ? wet * 0.5f : 0.0f;
        n += ImugiSet.ward(e, attack);
        n += SetBonus.ward(e, attack);   // 세트와 신발의 속성
        return n / 100.0f;
    }

    /** 독 저항 (1 이상이면 독에 걸리지 않는다). 이무기·요르문간드 갑옷은 네 벌이면 1.15. */
    public static float poisonResistance(LivingEntity e) {
        int n = 0;
        for (EquipmentSlot s : ARMOR) {
            Ward w = ward(e.getItemBySlot(s));
            if (w != null) n += w.poison();
        }
        return n / 100.0f + (com.example.animalfolklore.craft.SpoilsGear.wearsCape(e) ? com.example.animalfolklore.craft.SpoilsGear.CAPE_POISON : 0.0f);
    }

    // ------------------------------------------------------------------ 몹의 등급: 마법 방어와 속성 저항

    /** 몹 하나: 마법 방어(%), 모든 속성 저항(%). */
    private record Grade(int magic, int element) {}

    private static final Map<String, Grade> MOBS = new HashMap<>();
    /** 등급이 없는 적(일반)의 모든 속성 저항. 바닐라 적도 같다. 적이 아닌 동물·주민과 다른 모드의 몹은 0. */
    private static final int COMMON = -20;
    /** 바닐라 보스는 중간보스로 친다. */
    private static final java.util.Set<String> VANILLA_BOSSES = java.util.Set.of("ender_dragon", "wither", "warden");
    /** 설화에 맞춘 개별 첨삭: "몹 이름" → 속성별로 등급 저항에 더하는 값(%). 한 속성은 100을 넘어도 된다(사용자 결정 2026-12-23): 그 속성에 다치지 않고, 넘친 만큼은 저항 감소를 버틴다. */
    private static final Map<String, Map<Element, Integer>> ADJUST = new HashMap<>();

    private static void adjust(Element e, int more, String... names) {
        for (String s : names) ADJUST.computeIfAbsent(s, k -> new java.util.EnumMap<>(Element.class)).put(e, more);
    }

    static {
        // 사방신은 자기 속성 90%, 기린은 황금 70% (사용자 결정 2026-12-23). 나머지는 지배자인 사방신보다 낮게 둔다. 주석의 값은 등급 저항과 더한 합
        adjust(Element.FIRE, 55, "vermilion_bird");      // 90
        adjust(Element.WATER, 55, "black_tortoise");
        adjust(Element.METAL, 55, "white_tiger");
        adjust(Element.WIND, 55, "azure_dragon");
        adjust(Element.GOLD, 10, "qilin");               // 70
        adjust(Element.GOLD, 20, "humbaba");             // 40: 황금이되 낮게 (사용자 결정 2026-12-29)
        adjust(Element.FIRE, 60, "surtr");               // 80
        adjust(Element.WIND, 45, "thor");
        adjust(Element.WATER, 45, "dragon_king");
        adjust(Element.WATER, 55, "jormungandr");        // 75
        adjust(Element.FIRE, 65, "haetae");
        adjust(Element.FIRE, 75, "fire_rat", "salamander");
        adjust(Element.FIRE, 50, "bifang");              // 70
        adjust(Element.WIND, 50, "raiju");
        adjust(Element.METAL, 60, "bulgasari");
        adjust(Element.FIRE, 70, "phoenix");
        adjust(Element.WATER, 60, "wendigo");            // 60
        adjust(Element.WATER, 50, "draugr", "hrymr");
        adjust(Element.WATER, 25, "nidhogg");
        adjust(Element.WATER, 45, "kraken");             // 55
        adjust(Element.WATER, 20, "imugi");
        adjust(Element.FIRE, 50, "wanyudo");             // 50
        adjust(Element.FIRE, 70, "muspel_minion", "bulgae");
        adjust(Element.FIRE, 25, "fafnir");              // 45
        adjust(Element.METAL, 25, "fenrir");
        adjust(Element.WIND, 25, "harpy");               // 35
        adjust(Element.FIRE, 50, "dokkaebi_fire");       // 30: 뜨겁지 않은 혼불
        // 약점
        adjust(Element.WATER, -20, "surtr", "salamander", "muspel_minion");
        adjust(Element.WATER, -40, "fire_rat");          // 물에 젖으면 죽는다
        adjust(Element.FIRE, -40, "bulgasari");          // 불에만 죽는다
        adjust(Element.FIRE, -30, "wendigo", "draugr", "hrymr", "troll");
        adjust(Element.FIRE, -10, "nidhogg");
        adjust(Element.WIND, -20, "jormungandr");        // 토르의 천둥에 쓰러진다
        adjust(Element.WIND, -10, "kraken");
    }

    private static void grade(int magic, int element, String... names) {
        for (String s : names) MOBS.put(s, new Grade(magic, element));
    }

    static {
        // 엘리트
        grade(10, 0, "dead_captain", "gu", "nure_onna", "dokkaebi", "krampus", "wanyudo", "aswang", "bunyip", "cheonha_daejanggun", "jiha_yeojanggun", "curupira", "kui", "skoll", "hati",
                "black_shuck", "centaur", "ningen", "kelpie", "nue", "troll", "werewolf", "wendigo", "qalupalik", "cockatrice", "fire_rat", "water_ghost", "salamander",
                "svadilfari", "hel_warrior", "ganglot", "ganglati");
        // 상급 엘리트 (하위신수도 여기: 사용자 결정 2026-12-23)
        grade(20, 10, "haetae", "kraken", "aspidochelone", "amarok", "minotaur", "olgoi_khorkhoi", "garm", "utturi", "baekdaek", "jeoseung_saja", "shun", "garuda", "mokele_mbembe", "roc", "wyvern", "basilisk", "umibozu",
                "hrymr", "modgudr", "harpy", "bulgasari", "jangsanbeom", "draugr", "gumiho", "sleipnir");
        // 중간보스
        grade(40, 20, "bifang", "luwu", "raiju", "humbaba", "hundun", "taowu", "taotie", "qiongqi", "surtr", "fenrir", "hel", "jormungandr", "fafnir", "loki");
        // 사신수급
        grade(40, 35, "white_tiger");
        grade(50, 35, "vermilion_bird", "imugi", "dragon_king", "nidhogg", "thor");
        grade(60, 35, "azure_dragon");
        grade(70, 35, "black_tortoise");
        // 기린급
        grade(60, 60, "odin");
        grade(65, 60, "qilin", "divine_dragon");
    }

    private static float mobResistance(LivingEntity e, Element attack) {
        if (e instanceof Player) return 0.0f;
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
        String p = path(id);
        int common = e instanceof net.minecraft.world.entity.monster.Enemy ? COMMON : 0;
        if (p == null) return !id.getNamespace().equals("minecraft") ? 0 : VANILLA_BOSSES.contains(id.getPath()) ? 20 : common;
        Grade g = MOBS.get(p);
        return (g == null ? common : g.element()) + ADJUST.getOrDefault(p, Map.of()).getOrDefault(attack, 0);
    }

    /** 중간보스급 이상인가 (다른 모드의 큰 몹은 최대 체력 400 으로 가른다). */
    static boolean midboss(LivingEntity e) {
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
        String p = path(id);
        if (p == null) return VANILLA_BOSSES.contains(id.getPath()) || e.getMaxHealth() >= 400.0f;
        if (p.equals("haetae") || p.equals("kraken") || p.equals("aspidochelone")) return true;   // 저항은 상급 엘리트와 같지만 등급은 중간보스
        Grade g = MOBS.get(p);
        return g != null && g.element() >= 20;
    }

    /** 마법 방어 (0..1): 몹은 표, 사람은 입은 방어구의 합. */
    public static float magicDefense(LivingEntity e) {
        int n = 0;
        String p = path(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()));
        Grade g = p == null ? null : MOBS.get(p);
        if (g != null) n = g.magic();
        for (EquipmentSlot s : ARMOR) {
            Ward w = ward(e.getItemBySlot(s));
            if (w != null) n += w.magic();
        }
        return Math.min(0.9f, n / 100.0f);
    }

    // ------------------------------------------------------------------ 무기

    /** 무기에 붙은 고정 피해. */
    public static float fixedDamage(ItemStack weapon) {
        if (weapon.is(com.example.animalfolklore.norse.NorseRegistry.GUNGNIR.get())) return 5.0f;
        return 0.0f;
    }

    /** 무기의 물리·마법 피해에 덧붙는 속성 피해. base 는 힘이 다 찼을 때의 물리·마법 피해(덜 찬 만큼 속성 피해도 준다), 0 이면 공격력에서 읽는다. */
    public record Infusion(Element element, float amount, float base) {}

    private static final Map<String, Infusion> INFUSED = new HashMap<>();

    static {
        INFUSED.put("qilin_staff", new Infusion(Element.GOLD, 18.0f, QilinStaff.BOLT_DAMAGE));
        INFUSED.put("qilin_sword", new Infusion(Element.GOLD, 15.0f, 0.0f));
        INFUSED.put("black_tortoise_hammer", new Infusion(Element.WATER, 16.0f, 0.0f));
        INFUSED.put("imugi_spear", new Infusion(Element.WATER, 10.0f, 0.0f));
        INFUSED.put("white_tiger_claws", new Infusion(Element.METAL, 9.0f, 0.0f));
        INFUSED.put("luwu_claw_battleaxe", new Infusion(Element.METAL, 10.0f, 0.0f));
        INFUSED.put("azure_dragon_staff", new Infusion(Element.WIND, 14.0f, AzureStaff.STRIKE_DAMAGE));
        INFUSED.put("thunder_orb_wand", new Infusion(Element.WIND, 8.0f, com.example.animalfolklore.craft.SkyEvents.SWING_DAMAGE));
        INFUSED.put("mjolnir", new Infusion(Element.WIND, 12.0f, 0.0f));
        INFUSED.put("vermilion_bow", new Infusion(Element.FIRE, 12.0f, 9.0f));
        INFUSED.put("cedar_forest_longbow", new Infusion(Element.GOLD, 8.0f, 7.5f));
        INFUSED.put("hellfire_spear", new Infusion(Element.FIRE, 6.0f, 0.0f));
        INFUSED.put("qiongqi_gale_blades", new Infusion(Element.WIND, 6.0f, 0.0f));
        INFUSED.put("taowu_tusk_greatsword", new Infusion(Element.FIRE, 10.0f, 0.0f));
        INFUSED.put("fenrir_fang_spear", new Infusion(Element.METAL, 8.0f, 0.0f));
        INFUSED.put("imugi_fang_crossbow", new Infusion(Element.WATER, 11.0f, 7.0f));   // 석궁 화살 약 7
        INFUSED.put("wendigo_antler_bow", new Infusion(Element.WATER, 5.0f, 6.0f));
        INFUSED.put("foxfire_wand", new Infusion(Element.FIRE, 5.0f, com.example.animalfolklore.craft.SpoilsGear.FOXFIRE_DAMAGE));
        INFUSED.put("hundun_wand", new Infusion(Element.FIRE, com.example.animalfolklore.craft.SpoilsGear.CHAOS, com.example.animalfolklore.craft.SpoilsGear.HUNDUN_DAMAGE));   // 속성은 맞힐 때마다 다르다
    }

    private static @Nullable Infusion infusion(ItemStack weapon) {
        String p = path(BuiltInRegistries.ITEM.getKey(weapon.getItem()));
        return p == null ? null : INFUSED.get(p);
    }

    static int level(ServerLevel level, ItemStack stack, ResourceKey<Enchantment> key) {
        var found = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(key);
        if (found.isEmpty()) return 0;
        Holder<Enchantment> h = (Holder<Enchantment>) found.get();
        return EnchantmentHelper.getItemEnchantmentLevel(h, stack);
    }

    /** 날카로움·신수 특효·찌르기가 이 상대에게 더하는 피해 (셋은 함께 붙지 않는다). */
    public static float enchantBonus(ServerLevel level, ItemStack weapon, LivingEntity target) {
        if (weapon.isEmpty()) return 0.0f;
        int sharp = level(level, weapon, SHARPNESS);
        float n = sharp > 0 ? 0.5f * sharp + 0.5f : 0.0f;
        if (target.getType().is(DIVINE_BEASTS)) n += 1.5f * level(level, weapon, GearRegistry.DIVINE_BANE);
        if (target.getType().is(AQUATIC)) n += 2.5f * level(level, weapon, IMPALING);
        return n;
    }

    /** 마력 증폭 한 단계가 올리는 비율. */
    public static final float AMPLIFY = 0.06f;
    /** 필방의 불깃 부채: 불꽃은 마법 4 + 불 6, 소용돌이는 한 번에 마법 2 + 불 4 (사용자 결정 2026-12-26). */
    private static final Infusion FAN_FLAME = new Infusion(Element.FIRE, 9.0f, com.example.animalfolklore.craft.FanFireball.DAMAGE),
            FAN_VORTEX = new Infusion(Element.FIRE, 6.0f, com.example.animalfolklore.craft.GuardianLineEvents.VORTEX_DAMAGE);

    /** 이 피해가 부채의 것이면 거기 덧붙는 불 피해. */
    private static @Nullable Infusion fan(DamageSource source) {
        return source.is(GuardianLineRegistry.FAN_FLAME) ? FAN_FLAME : source.is(GuardianLineRegistry.FAN_VORTEX) ? FAN_VORTEX : null;
    }

    /** 불꽃이 날아가는 사이 손을 바꿔도 부채의 피해로 센다 (부채를 아예 안 들었으면 마법부여 없는 부채). */
    private static ItemStack fanOf(Player p) {
        var item = GuardianLineRegistry.BIFANG_FAN.get();
        return p.getMainHandItem().is(item) ? p.getMainHandItem() : p.getOffhandItem().is(item) ? p.getOffhandItem() : item.getDefaultInstance();
    }

    /** 들고 있는 마법 무기 (오른손 먼저, 없으면 왼손). 둘 다 아니면 오른손에 든 것. */
    private static ItemStack magicWeapon(Player p) {
        return !p.getMainHandItem().is(GearRegistry.MAGIC_WEAPON) && p.getOffhandItem().is(GearRegistry.MAGIC_WEAPON) ? p.getOffhandItem() : p.getMainHandItem();
    }

    /** 마법 무기의 마법부여: 마력 증폭은 단계마다 6%, 신수 사냥(과 전에 붙인 날카로움)은 좌클릭 피해 base 에 견준 만큼 더한다. */
    private static float enchantMagic(ServerLevel level, ItemStack weapon, LivingEntity victim, float amount, float base) {
        if (!weapon.is(GearRegistry.MAGIC_WEAPON)) return amount;
        return amount * (1.0f + AMPLIFY * level(level, weapon, GearRegistry.MAGIC_AMPLIFY)) + enchantBonus(level, weapon, victim) * Math.min(1.0f, amount / base);
    }

    // ---- 개발용 (CI 서버 시험): 마력 증폭이 네 무기의 피해에 듣는가 ----
    static void selfTest(ServerLevel level) {
        var p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        ItemStack held = p.getMainHandItem();
        var book = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        record Case(ItemStack weapon, ResourceKey<DamageType> type, float amount) {}
        for (Case c : java.util.List.of(new Case(BeastGear.QILIN_STAFF.get().getDefaultInstance(), QILIN_ENERGY, 22), new Case(BeastGear.AZURE_DRAGON_STAFF.get().getDefaultInstance(), AZURE_LIGHTNING, 9),
                new Case(SkyRegistry.THUNDER_WAND.get().getDefaultInstance(), SkyRegistry.THUNDER_ORB_DAMAGE, 6), new Case(GuardianLineRegistry.BIFANG_FAN.get().getDefaultInstance(), GuardianLineRegistry.FAN_FLAME, 4),
                new Case(GuardianLineRegistry.BIFANG_FAN.get().getDefaultInstance(), GuardianLineRegistry.FAN_VORTEX, 2))) {
            StringBuilder out = new StringBuilder("SMOKE amplify " + c.weapon().getItem() + " " + c.type().identifier().getPath());
            for (int lv : new int[]{0, 1, 5}) {
                ItemStack w = c.weapon().copy();
                if (lv > 0) w.enchant(book.getOrThrow(GearRegistry.MAGIC_AMPLIFY), lv);
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, w);
                var g = EntityType.IRON_GOLEM.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                g.setPos(40.5, 210, 40.5);
                float before = g.getHealth();
                g.hurtServer(level, source(level, c.type(), p, p), c.amount());
                out.append(" ").append(lv).append(":").append(String.format("%.2f", before - g.getHealth()));
                g.discard();
            }
            System.out.println(out);
        }
        // 부채 불꽃을 실제로 쏘아 맞힌다
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, GuardianLineRegistry.BIFANG_FAN.get().getDefaultInstance());
        for (var type : java.util.List.of(EntityType.IRON_GOLEM, EntityType.BLAZE, EntityType.HUSK)) {
            var g = type.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            ((net.minecraft.world.entity.Mob) g).setNoAi(true);
            g.setNoGravity(true);
            if (type == EntityType.HUSK) g.setItemSlot(EquipmentSlot.CHEST, new ItemStack(net.minecraft.world.item.Items.DIAMOND_CHESTPLATE));
            g.setPos(40.5, 210, 44.5);
            level.addFreshEntity(g);
            g.tick();
            float before = g.getHealth();
            var ball = new com.example.animalfolklore.craft.FanFireball(level, p, new net.minecraft.world.phys.Vec3(0, 0, 1), new net.minecraft.world.phys.Vec3(40.5, 211, 41.5));
            level.addFreshEntity(ball);
            for (int t = 0; t < 40 && ball.isAlive(); t++) ball.tick();
            System.out.println("SMOKE fan flame hits " + EntityType.getKey(type) + String.format(" %.2f", before - g.getHealth()) + " burning " + g.isOnFire() + " armor " + g.getArmorValue());
            g.discard();
            ball.discard();
        }
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, held);
    }

    /** 이 장신구가 올리는 속성. */
    public static float accessoryPower(Player p, Element e) {
        boolean on = switch (e) {
            case FIRE -> Accessories.isWearing(p, "ring", GuardianLineRegistry.BIFANG_BEAK_RING.get());
            case WATER -> Accessories.isWearing(p, "back", GuardianLineRegistry.BLACK_WAVE_CAPE.get());
            case WIND -> Accessories.isWearing(p, "necklace", SkyRegistry.THUNDER_ORB_NECKLACE.get());
            case METAL -> Accessories.isWearing(p, "belt", GuardianLineRegistry.WHITE_TIGER_BELT.get());
            case GOLD -> false;
        };
        float n = on ? ACCESSORY_POWER : 0.0f;
        if (e == Element.FIRE && FolkTrinkets.wearsBelt(p)) n += FolkTrinkets.BELT_POWER;
        return n + SetBonus.power(p, e) + PieceBonus.power(p, e) + EvoBonus.power(p, e);   // 갑옷 세트와 부위
    }

    // ------------------------------------------------------------------ 피해 계산

    /** 방어력을 거친 뒤 더할 고정 피해와 속성 피해 (같은 피해의 들어옴 → 깎임 사이에만 쓴다). */
    private static @Nullable DamageSource extraSource;
    private static @Nullable LivingEntity extraVictim;
    private static float extraAmount;

    /** 속성 피해 하나가 이 상대에게 들어가는 양: 장신구 +5% · 상성 1.5배 · 속성 저항. */
    private static float elemental(ServerLevel level, LivingEntity victim, @Nullable LivingEntity by, Element attack, float amount) {
        if (by instanceof Player p) amount *= 1.0f + accessoryPower(p, attack);
        if (by != null && ElementCycle.beaten(victim, attack)) {   // 속성이 둘이면 하나만 이겨도 된다, 겹치지는 않는다
            amount *= ElementCycle.BONUS;
            level.sendParticles(ElementCycle.particle(attack), victim.getX(), victim.getY() + victim.getBbHeight() * 0.6, victim.getZ(),
                    10, victim.getBbWidth() * 0.3, victim.getBbHeight() * 0.3, victim.getBbWidth() * 0.3, 0.1);
        }
        return Math.max(0.0f, amount * (1.0f - elementDefense(victim, attack)));
    }

    static void onIncoming(LivingIncomingDamageEvent event, ServerLevel level) {
        extraSource = null;
        LivingEntity victim = event.getEntity();
        DamageSource source = event.getSource();
        float amount = event.getAmount();
        if (amount <= 0.0f || source.is(TRUE_DAMAGE) || source.is(GUNGNIR_THROW)) return;
        LivingEntity by = source.getEntity() instanceof LivingEntity l && l != victim ? l : null;
        // 사람의 방어력은 80%에서 멈추지 않는다: 바닐라 상한(20)을 넘는 만큼 더 줄인다 (사용자 결정 2026-12-31)
        if (victim instanceof Player) event.getContainer().addModifier(DamageContainer.Reduction.ARMOR, (container, reduction) -> {
            float raw = rawArmor(victim, container.getNewDamage());
            return raw > 20.0f ? reduction * overCut(raw) / 0.8f : reduction;
        });
        Element element = ElementCycle.of(source);
        if (element != null) {   // 화염·냉기·번개 …: 속성 피해
            float left = elemental(level, victim, by, element, amount);
            if (left <= 0.0f) event.setCanceled(true);
            else event.setAmount(left);
            // 적의 속성 공격에는 보호 마법부여가 절반만 듣는다 (사용자 결정 2026-12-31). 용암처럼 주인 없는 피해는 바닐라 그대로.
            if (by != null) event.getContainer().addModifier(DamageContainer.Reduction.ENCHANTMENTS, (container, reduction) -> reduction * 0.5f);
            return;
        }
        boolean magic = source.is(MAGIC);
        Infusion fan = fan(source);
        boolean staff = source.is(QILIN_ENERGY) || source.is(AZURE_LIGHTNING) || source.is(SkyRegistry.THUNDER_ORB_DAMAGE) || source.is(com.example.animalfolklore.craft.SpoilsGear.HUNDUN) || source.is(com.example.animalfolklore.craft.SpoilsGear.FOXFIRE) || fan != null;
        ItemStack weapon = source.getWeaponItem();
        if ((weapon == null || weapon.isEmpty()) && by instanceof Player p && staff) weapon = magicWeapon(p);
        if (fan != null && by instanceof Player p) weapon = fanOf(p);
        if (weapon != null && weapon.isEmpty()) weapon = null;

        // 갑옷 꿰뚫기: 상대 방어력·마법 방어가 줄여 주는 몫을 단계마다 3% 무시 (X = 30%)
        int pierce = weapon != null && by != null ? level(level, weapon, GearRegistry.ARMOR_PIERCE) : 0;
        float keep = Math.max(0.7f, 1.0f - 0.03f * pierce);

        // 무기에 덧붙은 고정 피해와 속성 피해: 덜 휘두른 힘이나 보스의 막는 자세에서는 그만큼 준다
        float extra = 0.0f;
        boolean melee = by != null && source.getDirectEntity() == by
                && (source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK) || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO));
        boolean arrow = source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.arrow.AbstractArrow;
        if (by != null && weapon != null && (melee || staff || arrow)) {
            float fixed = melee ? fixedDamage(weapon) : 0.0f;
            Infusion in = fan != null ? fan : infusion(weapon);
            if (in != null && source.is(com.example.animalfolklore.craft.SpoilsGear.HUNDUN)) in = new Infusion(com.example.animalfolklore.craft.SpoilsGear.chaos(by), in.amount(), in.base());
            if (in != null && melee && by instanceof Player pl && weapon.is(com.example.animalfolklore.craft.SpoilsGear.GREATSWORD.get())) in = new Infusion(in.element(), in.amount() * com.example.animalfolklore.craft.SpoilsGear.rage(pl), in.base());   // 도올의 엄니 대검은 불 피해도 함께 는다
            if (in != null && (in.base() == 0.0f) != melee) in = null;   // 활로 때리기, 창을 든 채 쏜 화살 등은 뺀다
            if (fixed > 0.0f || in != null) {
                float full = melee ? (float) by.getAttributeValue(Attributes.ATTACK_DAMAGE) + enchantBonus(level, weapon, victim) : in.base();
                float ratio = Math.min(1.0f, amount / Math.max(1.0f, full));
                extra = fixed * ratio + (in == null ? 0.0f : elemental(level, victim, by, in.element(), in.amount() * ratio));
            }
        }

        if (by != null && arrow && com.example.animalfolklore.craft.SpoilsGear.golden(source.getDirectEntity())) extra += elemental(level, victim, by, Element.GOLD, com.example.animalfolklore.craft.SpoilsGear.GOLD_ARROW * Math.min(1.0f, amount / 6.0f));   // 금빛 깃 화살

        Infusion own = fan != null || weapon == null ? fan : infusion(weapon);
        if (staff && by instanceof Player && own != null) amount = enchantMagic(level, weapon, victim, amount, own.base());
        if (magic) {
            amount *= 1.0f - magicDefense(victim) * keep;
        } else if (source.is(BleedingEffect.BLEEDING_DAMAGE)) {
            amount *= 1.0f - 0.5f * armorCut(victim, amount);
        } else if (pierce > 0) {
            event.getContainer().addModifier(DamageContainer.Reduction.ARMOR, (container, reduction) -> reduction * keep);
        }
        if (source.is(NEO_POISON)) {
            float r = poisonResistance(victim);
            if (r >= 1.0f) {
                event.setCanceled(true);
                return;
            }
            amount *= 1.0f - r;
        }
        event.setAmount(amount);
        if (extra > 0.0f) {
            extraSource = source;
            extraVictim = victim;
            extraAmount = extra;
        }
    }

    /** 피해에 깎이고 남은 방어력 (바닐라 공식, 상한 없이). */
    private static float rawArmor(LivingEntity e, float damage) {
        float armor = (float) e.getAttributeValue(Attributes.ARMOR), tough = (float) e.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        return Math.max(armor * 0.2f, armor - damage / (2.0f + tough / 4.0f));
    }

    /** 남은 방어력 20(80%)을 넘으면: 25 → 87%, 30 → 91%. 100% 에는 닿지 않는다. */
    private static float overCut(float raw) {
        return 1.0f - 0.2f * (20.0f / raw) * (20.0f / raw);
    }

    /** 방어력이 줄이는 비율 (몹은 0.8 까지, 사람은 그 위로도). */
    static float armorCut(LivingEntity e, float damage) {
        float raw = rawArmor(e, damage);
        return raw <= 20.0f ? raw / 25.0f : e instanceof Player ? overCut(raw) : 0.8f;
    }

    /** 자동 시험: 벌마다 방어력이 물리 12·30 을, 마법 방어가 마법을 줄이는 비율. 실제 피해 처리와 계산식이 같은지도. */
    public static void capTest(ServerLevel level, LivingEntity boss) {
        Player p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        StringBuilder out = new StringBuilder("SMOKE armorcap max ").append(Attributes.ARMOR.value().sanitizeValue(999));
        for (String kit : new String[]{"ink_silk", "earth_turtle", "imugi", "black_tortoise_guard", "azure_dragon_guard", "qilin_guard"}) {
            SetBonus.dress(p, kit);
            double a = 0, t = 0;
            for (EquipmentSlot s : ARMOR) {
                double[] v = new double[2];
                p.getItemBySlot(s).forEachModifier(s, (attr, m) -> {
                    if (attr.is(Attributes.ARMOR)) v[0] += m.amount();
                    if (attr.is(Attributes.ARMOR_TOUGHNESS)) v[1] += m.amount();
                });
                a += v[0];
                t += v[1];
            }
            double a0 = p.getAttribute(Attributes.ARMOR).getBaseValue(), t0 = p.getAttribute(Attributes.ARMOR_TOUGHNESS).getBaseValue();
            p.getAttribute(Attributes.ARMOR).setBaseValue(a - (p.getAttributeValue(Attributes.ARMOR) - a0));
            p.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(t - (p.getAttributeValue(Attributes.ARMOR_TOUGHNESS) - t0));
            var box = new DamageContainer(boss.damageSources().mobAttack(boss), 12.0f);
            onIncoming(new LivingIncomingDamageEvent(p, box), level);
            box.setReduction(DamageContainer.Reduction.ARMOR, 12.0f - net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(p, 12.0f, box.getSource(), (float) p.getAttributeValue(Attributes.ARMOR), (float) p.getAttributeValue(Attributes.ARMOR_TOUGHNESS)));
            out.append(String.format(" | %s %.0f/%.1f cut12 %.3f real %.3f cut30 %.3f magic %.2f", kit, p.getAttributeValue(Attributes.ARMOR), p.getAttributeValue(Attributes.ARMOR_TOUGHNESS), armorCut(p, 12.0f), 1.0f - box.getNewDamage() / 12.0f, armorCut(p, 30.0f), magicDefense(p)));
            p.getAttribute(Attributes.ARMOR).setBaseValue(a0);
            p.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(t0);
        }
        SetBonus.dress(p, null);
        System.out.println(out);
    }

    /** 고정 피해와 속성 피해를 방어력·보호 마법부여를 거친 뒤에 더한다. */
    public static void onDamage(LivingDamageEvent.Pre event) {
        if (extraSource == null || extraSource != event.getSource() || extraVictim != event.getEntity()) return;
        event.setNewDamage(event.getNewDamage() + extraAmount);
        extraSource = null;
        extraVictim = null;
    }

    // ------------------------------------------------------------------ 설명 줄

    private static Component name(Element e) {
        return Component.translatable("element.animalfolklore." + e.key());
    }

    private static ChatFormatting color(Element e) {
        return switch (e) {
            case FIRE -> ChatFormatting.RED;
            case WATER -> ChatFormatting.BLUE;
            case WIND -> ChatFormatting.GREEN;
            case METAL -> ChatFormatting.WHITE;
            case GOLD -> ChatFormatting.GOLD;
        };
    }

    /** 마법 무기의 기본 마법 피해 (아니면 0). */
    static int magicOf(ItemStack stack) {
        String p = path(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        return "qilin_staff".equals(p) ? 22 : "azure_dragon_staff".equals(p) ? 9 : "thunder_orb_wand".equals(p) ? 6 : "bifang_flame_fan".equals(p) ? 4 : "hundun_wand".equals(p) ? 6 : "foxfire_wand".equals(p) ? 4 : 0;
    }

    /** 이 무기가 덧붙이는 속성 피해 (설명 줄·상태창). */
    static @Nullable Infusion infusionOf(ItemStack stack) {
        if (stack.is(com.example.animalfolklore.craft.SpoilsGear.HUNDUN_WAND.get())) return null;   // 제 설명 줄에 적는다
        Infusion in = infusion(stack);
        if (in != null) return in;
        String p = path(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        if ("bifang_flame_fan".equals(p)) return FAN_FLAME;
        if ("frozen_war_mace".equals(p)) return new Infusion(Element.WATER, 7.0f, 0.0f);   // 따로 들어가는 냉기 피해
        if ("laevateinn".equals(p)) return new Infusion(Element.FIRE, 7.0f, 0.0f);
        return null;
    }

    /** 장비 설명 끝에 붙는 줄: 무기의 마법·고정·속성 피해, 방어구 속성치·마법 방어·독 저항. */
    public static void tooltip(ItemStack stack, Consumer<Component> out) {
        String p = path(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        int magic = magicOf(stack);
        if (magic > 0) out.accept(Component.translatable("tooltip.animalfolklore.damage.magic", magic).withStyle(ChatFormatting.LIGHT_PURPLE));
        float fixed = fixedDamage(stack);
        if (fixed > 0.0f) out.accept(Component.translatable("tooltip.animalfolklore.damage.true", (int) fixed).withStyle(ChatFormatting.WHITE));
        Element power = p == null ? null : switch (p) {
            case "bifang_beak_ring" -> Element.FIRE;
            case "black_wave_silk_cape" -> Element.WATER;
            case "thunder_orb_necklace" -> Element.WIND;
            case "light_white_tiger_belt" -> Element.METAL;
            default -> null;
        };
        if (power != null) out.accept(Component.translatable("tooltip.animalfolklore.element.accessory", name(power)).withStyle(color(power)));
        Infusion in = infusionOf(stack);
        if (in != null) out.accept(Component.translatable("tooltip.animalfolklore.damage.element", name(in.element()), (int) in.amount()).withStyle(color(in.element())));
        GuardianArmor.tooltip(stack, out);
        Ward w = ward(stack);
        if (w == null) {
            SetBonus.tooltip(stack, out);
            return;
        }
        if (w.element() != null) out.accept(Component.translatable("tooltip.animalfolklore.element.armor." + w.element().key(), w.points(), w.points() % 2 == 0 ? String.valueOf(w.points() / 2) : w.points() / 2 + ".5").withStyle(color(w.element())));
        if (p != null && p.startsWith("imugi_")) out.accept(Component.translatable("tooltip.animalfolklore.imugi_elements").withStyle(ChatFormatting.GRAY));
        if (w.magic() > 0) out.accept(Component.translatable("tooltip.animalfolklore.magic_defense", w.magic()).withStyle(ChatFormatting.LIGHT_PURPLE));
        if (w.poison() > 0) out.accept(Component.translatable("tooltip.animalfolklore.poison_resistance", w.poison()).withStyle(ChatFormatting.DARK_GREEN));
        GuardianArmor.tooltipEnd(stack, out);
        SetBonus.tooltip(stack, out);
    }
}
