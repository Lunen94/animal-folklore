package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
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
 * 피해 종류 셋 (사용자 결정 2026-12-23).
 * <ul>
 *   <li><b>물리</b>: 방어력으로 줄인다. 출혈은 방어력을 절반만 적용한다.</li>
 *   <li><b>마법</b> (피해 종류 태그 animalfolklore:magic): 마법 방어(%)로 줄인다. 갑옷 꿰뚫기는 마법 방어도 그만큼 뚫는다.
 *       플레이어 무기의 마법 피해는 방어력을 무시한다. 몹의 냉기·번개·불은 방어력도 함께 적용한다(예전 피해량 그대로).</li>
 *   <li><b>고정</b>: 줄지 않는다. 시듦(바닐라), 궁니르 +5 와 던진 궁니르 전부, 보스 즉사기(animalfolklore:true_damage).</li>
 *   <li><b>황금 속성 피해</b>: 기린검 +8. 마법 방어로만 줄고 황금 상성을 받는다.</li>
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

    private static void one(Element e, int points, int magic, String... items) {
        for (String s : items) WARDS.put(s, new Ward(e, points, magic, 0));
    }

    static {
        set("heat_scale", Element.FIRE, 4, 0, false);
        set("ink_silk", Element.WATER, 4, 0, false);
        set("sky_feather", Element.WIND, 4, 0, false);
        set("bristle_white_fur", Element.METAL, 4, 0, false);
        set("bifang_flame", Element.FIRE, 6, 2, false);
        set("earth_turtle", Element.WATER, 6, 2, false);
        set("raiju_hide", Element.WIND, 6, 2, false);
        set("luwu_pelt", Element.METAL, 6, 2, false);
        set("jormungandr", Element.WATER, 6, 2, true);
        set("imugi", Element.WATER, 7, 3, true);
        set("vermilion_guard", Element.FIRE, 10, 3, false);
        set("black_tortoise_guard", Element.WATER, 10, 3, false);
        set("azure_dragon_guard", Element.WIND, 10, 5, false);
        set("white_tiger_guard", Element.METAL, 10, 3, false);
        set("qilin_guard", Element.GOLD, 7, 5, false);
        set("qilin", Element.GOLD, 7, 5, false);
        one(Element.GOLD, 7, 5, "qilin_winged_chestplate");
        one(Element.FIRE, 4, 0, "heatproof_scale_chestplate");
        one(Element.WATER, 4, 0, "flowing_frost_helmet");
        one(Element.WIND, 4, 0, "storm_feather_leggings");
        one(Element.METAL, 4, 0, "bristle_fur_boots");
        one(Element.FIRE, 6, 2, "blazing_heatproof_scale_chestplate");
        one(Element.WATER, 6, 2, "earth_turtle_flowing_frost_helmet");
        one(Element.WIND, 6, 2, "thunder_storm_feather_leggings");
        one(Element.METAL, 6, 2, "luwu_bristle_fur_boots");
        one(Element.FIRE, 10, 3, "vermilion_chestplate", "vermilion_winged_chestplate");
        one(Element.WATER, 10, 3, "black_tortoise_helmet");
        one(Element.WIND, 10, 5, "azure_dragon_leggings");
        one(Element.METAL, 10, 3, "white_tiger_boots");
    }

    private static @Nullable String path(@Nullable Identifier id) {
        return id != null && id.getNamespace().equals(AnimalFolklore.MODID) ? id.getPath() : null;
    }

    private static @Nullable Ward ward(ItemStack s) {
        if (s.isEmpty()) return null;
        String p = path(BuiltInRegistries.ITEM.getKey(s.getItem()));
        return p == null ? null : WARDS.get(p);
    }

    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    /** 입은 방어구의 속성치가 이 속성의 피해를 줄이는 비율: 이기는 속성은 그대로, 같은 속성은 절반 (사용자 결정 2026-12-23). */
    public static float elementDefense(LivingEntity e, Element attack) {
        float n = 0.0f;
        for (EquipmentSlot s : ARMOR) {
            Ward w = ward(e.getItemBySlot(s));
            if (w == null || w.element() == null) continue;
            if (w.element().beats(attack)) n += w.points();
            else if (w.element() == attack) n += w.points() * 0.5f;
        }
        return n / 100.0f;
    }

    /** 독 저항 (1 이상이면 독에 걸리지 않는다). 이무기·요르문간드 갑옷은 네 벌이면 1.15. */
    public static float poisonResistance(LivingEntity e) {
        int n = 0;
        for (EquipmentSlot s : ARMOR) {
            Ward w = ward(e.getItemBySlot(s));
            if (w != null) n += w.poison();
        }
        return n / 100.0f;
    }

    // ------------------------------------------------------------------ 몹의 마법 방어

    private static final Map<String, Integer> MOBS = new HashMap<>();

    private static void mobs(int percent, String... names) {
        for (String s : names) MOBS.put(s, percent);
    }

    static {
        // 엘리트
        mobs(10, "dead_captain", "gu", "nure_onna", "dokkaebi", "krampus", "wanyudo", "aswang", "bunyip", "cheonha_daejanggun", "jiha_yeojanggun", "curupira", "kui", "skoll", "hati",
                "black_shuck", "centaur", "ningen", "kelpie", "nue", "troll", "werewolf", "wendigo", "qalupalik", "cockatrice", "fire_rat", "water_ghost", "salamander",
                "svadilfari", "hel_warrior", "ganglot", "ganglati");
        // 상급 엘리트
        mobs(20, "amarok", "minotaur", "olgoi_khorkhoi", "garm", "utturi", "baekdaek", "jeoseung_saja", "shun", "garuda", "mokele_mbembe", "roc", "wyvern", "basilisk", "umibozu",
                "hrymr", "modgudr", "harpy", "bulgasari", "jangsanbeom", "draugr", "gumiho", "sleipnir");
        // 하위신수
        mobs(30, "haetae", "kraken", "aspidochelone");
        // 중간보스
        mobs(40, "bifang", "luwu", "raiju", "humbaba", "hundun", "taowu", "taotie", "qiongqi", "surtr", "fenrir", "hel", "jormungandr", "fafnir", "loki", "white_tiger");
        // 사신수급
        mobs(50, "vermilion_bird", "imugi", "dragon_king", "nidhogg", "thor");
        mobs(60, "azure_dragon", "odin");
        mobs(65, "qilin", "divine_dragon");
        mobs(70, "black_tortoise");
    }

    /** 마법 방어 (0..1): 몹은 표, 사람은 입은 방어구의 합. */
    public static float magicDefense(LivingEntity e) {
        int n = 0;
        String p = path(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()));
        if (p != null) n = MOBS.getOrDefault(p, 0);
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

    /** 무기에 붙은 황금 속성 피해 (사용자 결정 2026-12-23): 마법 방어로 줄인다. */
    public static float goldDamage(ItemStack weapon) {
        return weapon.is(GearRegistry.QILIN_SWORD.get()) ? 8.0f : 0.0f;
    }

    private static int level(ServerLevel level, ItemStack stack, ResourceKey<Enchantment> key) {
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

    /** 이 장신구가 올리는 속성. */
    private static float accessoryPower(Player p, Element e) {
        boolean on = switch (e) {
            case FIRE -> Accessories.isWearing(p, "ring", GuardianLineRegistry.BIFANG_BEAK_RING.get());
            case WATER -> Accessories.isWearing(p, "back", GuardianLineRegistry.BLACK_WAVE_CAPE.get());
            case WIND -> Accessories.isWearing(p, "necklace", SkyRegistry.THUNDER_ORB_NECKLACE.get());
            case METAL -> Accessories.isWearing(p, "belt", GuardianLineRegistry.WHITE_TIGER_BELT.get());
            case GOLD -> false;
        };
        return on ? ACCESSORY_POWER : 0.0f;
    }

    // ------------------------------------------------------------------ 피해 계산

    /** 방어력을 거친 뒤 더할 고정 피해 (같은 피해의 들어옴 → 깎임 사이에만 쓴다). */
    private static @Nullable DamageSource fixedSource;
    private static @Nullable LivingEntity fixedVictim;
    private static float fixedAmount;

    static void onIncoming(LivingIncomingDamageEvent event, ServerLevel level) {
        fixedSource = null;
        LivingEntity victim = event.getEntity();
        DamageSource source = event.getSource();
        float amount = event.getAmount();
        if (amount <= 0.0f || source.is(TRUE_DAMAGE)) return;
        if (source.is(GUNGNIR_THROW)) {   // 전부 고정 피해: 상성만 받는다
            Element target = ElementCycle.of(victim);
            if (target != null && Element.GOLD.beats(target)) event.setAmount(amount * ElementCycle.BONUS);
            return;
        }
        boolean magic = source.is(MAGIC);
        LivingEntity by = source.getEntity() instanceof LivingEntity l && l != victim ? l : null;
        ItemStack weapon = source.getWeaponItem();
        if ((weapon == null || weapon.isEmpty()) && by instanceof Player && (source.is(QILIN_ENERGY) || source.is(AZURE_LIGHTNING))) weapon = by.getMainHandItem();
        if (weapon != null && weapon.isEmpty()) weapon = null;

        // 갑옷 꿰뚫기: 상대 방어력·마법 방어가 줄여 주는 몫을 단계마다 3% 무시 (X = 30%)
        int pierce = weapon != null && by != null ? level(level, weapon, GearRegistry.ARMOR_PIERCE) : 0;
        float keep = Math.max(0.7f, 1.0f - 0.03f * pierce);

        // 고정 피해와 황금 속성 피해: 덜 휘두른 힘이나 보스의 막는 자세에서는 그만큼 준다
        float fixed = 0.0f;
        if (by != null && weapon != null && !magic && source.getDirectEntity() == by) {
            float f = fixedDamage(weapon), gold = goldDamage(weapon);
            if (gold > 0.0f) f += gold * (1.0f - magicDefense(victim) * keep) * (1.0f - elementDefense(victim, Element.GOLD));
            if (f > 0.0f) {
                float full = (float) by.getAttributeValue(Attributes.ATTACK_DAMAGE) + enchantBonus(level, weapon, victim);
                fixed = f * Math.min(1.0f, amount / Math.max(1.0f, full));
            }
        }

        // 속성: 상성 1.5배 · 장신구 +5% · 방어구 속성치
        Element attack = ElementCycle.of(source, weapon);
        if (attack != null && by != null) {
            if (by instanceof Player p) amount *= 1.0f + accessoryPower(p, attack);
            Element target = ElementCycle.of(victim);
            if (target != null && attack.beats(target)) {
                amount *= ElementCycle.BONUS;
                fixed *= ElementCycle.BONUS;
                level.sendParticles(ElementCycle.particle(attack), victim.getX(), victim.getY() + victim.getBbHeight() * 0.6, victim.getZ(),
                        10, victim.getBbWidth() * 0.3, victim.getBbHeight() * 0.3, victim.getBbWidth() * 0.3, 0.1);
            }
        }
        Element hurting = attack != null ? attack : by != null && !(by instanceof Player) ? ElementCycle.of(by) : null;   // 속성 몹의 맨몸 공격은 그 몹의 속성
        if (hurting != null) amount *= 1.0f - elementDefense(victim, hurting);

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
        if (fixed > 0.0f) {
            fixedSource = source;
            fixedVictim = victim;
            fixedAmount = fixed;
        }
    }

    /** 바닐라 방어력 공식이 줄이는 비율 (0..0.8). */
    static float armorCut(LivingEntity e, float damage) {
        float armor = e.getArmorValue(), tough = (float) e.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        return Math.min(20.0f, Math.max(armor * 0.2f, armor - damage / (2.0f + tough / 4.0f))) / 25.0f;
    }

    /** 고정 피해를 방어력·보호 마법부여를 거친 뒤에 더한다. */
    public static void onDamage(LivingDamageEvent.Pre event) {
        if (fixedSource == null || fixedSource != event.getSource() || fixedVictim != event.getEntity()) return;
        event.setNewDamage(event.getNewDamage() + fixedAmount);
        fixedSource = null;
        fixedVictim = null;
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

    /** 장비 설명 끝에 붙는 줄: 무기 속성·마법/고정 피해, 방어구 속성치·마법 방어·독 저항. */
    public static void tooltip(ItemStack stack, Consumer<Component> out) {
        Element e = ElementCycle.of(stack);
        if (e != null) out.accept(Component.translatable("tooltip.animalfolklore.element.weapon", name(e)).withStyle(color(e)));
        String p = path(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        int magic = "qilin_staff".equals(p) ? 30 : "azure_dragon_staff".equals(p) ? 12 : "thunder_orb_wand".equals(p) ? 9 : "frozen_war_mace".equals(p) ? 5 : "laevateinn".equals(p) ? 2 : 0;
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
        float gold = goldDamage(stack);
        if (gold > 0.0f) out.accept(Component.translatable("tooltip.animalfolklore.damage.gold", (int) gold).withStyle(ChatFormatting.GOLD));
        Ward w = ward(stack);
        if (w == null) return;
        if (w.element() != null) out.accept(Component.translatable("tooltip.animalfolklore.element.armor." + w.element().key(), w.points(), w.points() % 2 == 0 ? String.valueOf(w.points() / 2) : w.points() / 2 + ".5").withStyle(color(w.element())));
        if (w.magic() > 0) out.accept(Component.translatable("tooltip.animalfolklore.magic_defense", w.magic()).withStyle(ChatFormatting.LIGHT_PURPLE));
        if (w.poison() > 0) out.accept(Component.translatable("tooltip.animalfolklore.poison_resistance", w.poison()).withStyle(ChatFormatting.DARK_GREEN));
    }
}
