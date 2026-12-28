package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.effect.BleedingEvents;
import com.example.animalfolklore.gear.ElementCycle.Element;
import com.example.animalfolklore.registry.ModEffects;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * 진화 갑옷 네 갈래 × 네 단계 (사용자 결정 2026-12-24): 완전 차단·면역을 없애고 단계마다 오르는 비율로 바꿨다.
 * 사용자가 정한 것은 바지(번개) 네 단계이고, 투구·갑옷·신발은 같은 수치를 그 속성에 맞는 상태로 옮긴 것이다.
 * <pre>
 *           상태 면역  속성 피해 감소  이동·공격 속도  마법부여  속성치      마법 방어  밀치기 저항
 * 하위신수     10%         5%             -           +1       18          5%        5%
 * 중간보스     20%        10%            5%           +2       26         10%       10%
 * 사방신       40%        20%           15%           +3       32         15%       15%
 * 기린         60%        30%           20%           +5     황금 15      15%       20%
 * </pre>
 * 속성치·마법 방어는 {@link DamageRules}, 밀치기 저항은 {@link #attributes}.
 */
public final class GuardianArmor {
    private GuardianArmor() {}

    /** 투구=물(둔화·빙결, 물속), 갑옷=불(화상·시듦, 불붙음·네더), 바지=바람(기절·마비, 비·뇌우), 신발=쇠(출혈·속박, 달리기). */
    public enum Line {
        WATER(EquipmentSlot.HEAD, Element.WATER), FIRE(EquipmentSlot.CHEST, Element.FIRE), WIND(EquipmentSlot.LEGS, Element.WIND), METAL(EquipmentSlot.FEET, Element.METAL);

        final EquipmentSlot slot;
        final Element element;

        Line(EquipmentSlot slot, Element element) {
            this.slot = slot;
            this.element = element;
        }

        String key() {
            return this.element.key();
        }
    }

    public record Tier(int status, int damage, int haste, int enchant, int knockback) {}

    private static final Tier[] TIERS = {new Tier(10, 5, 0, 1, 5), new Tier(20, 10, 5, 2, 10), new Tier(40, 20, 15, 3, 15), new Tier(60, 30, 20, 5, 20)};

    private record Piece(Line line, Tier tier) {}

    private static final Map<String, Piece> PIECES = new HashMap<>();

    private static void put(Line line, int tier, String... names) {
        for (String s : names) PIECES.put(s, new Piece(line, TIERS[tier]));
    }

    static {
        put(Line.WATER, 0, "flowing_frost_helmet");
        put(Line.WATER, 1, "earth_turtle_flowing_frost_helmet");
        put(Line.WATER, 2, "black_tortoise_helmet");
        put(Line.WATER, 3, "qilin_helmet");
        put(Line.FIRE, 0, "heatproof_scale_chestplate");
        put(Line.FIRE, 1, "blazing_heatproof_scale_chestplate");
        put(Line.FIRE, 2, "vermilion_chestplate", "vermilion_winged_chestplate");
        put(Line.FIRE, 3, "qilin_chestplate", "qilin_winged_chestplate");
        put(Line.WIND, 0, "storm_feather_leggings");
        put(Line.WIND, 1, "thunder_storm_feather_leggings");
        put(Line.WIND, 2, "azure_dragon_leggings");
        put(Line.WIND, 3, "qilin_leggings");
        put(Line.METAL, 0, "bristle_fur_boots");
        put(Line.METAL, 1, "luwu_bristle_fur_boots");
        put(Line.METAL, 2, "white_tiger_boots");
        put(Line.METAL, 3, "qilin_boots");
    }

    public static java.util.Set<String> names() {
        return java.util.Collections.unmodifiableSet(PIECES.keySet());
    }

    private static @Nullable Piece piece(ItemStack s) {
        if (s.isEmpty()) return null;
        Identifier id = BuiltInRegistries.ITEM.getKey(s.getItem());
        return id.getNamespace().equals(AnimalFolklore.MODID) ? PIECES.get(id.getPath()) : null;
    }

    private static @Nullable Tier worn(LivingEntity e, Line line) {
        Piece p = piece(e.getItemBySlot(line.slot));
        return p != null && p.line == line ? p.tier : null;
    }

    static @Nullable Line line(ItemStack s) {
        Piece p = piece(s);
        return p == null ? null : p.line;
    }

    /** 진화 단계 0~3 (진화 갑옷이 아니면 -1). */
    static int level(ItemStack s) {
        Piece p = piece(s);
        return p == null ? -1 : java.util.Arrays.asList(TIERS).indexOf(p.tier);
    }

    static int level(LivingEntity e, Line line) {
        ItemStack s = e.getItemBySlot(line.slot);
        return line(s) == line ? level(s) : -1;
    }

    /** 이 갑옷의 마법부여 최대 단계 증가 (진화 갑옷이 아니면 -1). */
    public static int enchant(ItemStack s) {
        Piece p = piece(s);
        return p == null ? -1 : p.tier.enchant();
    }

    /** 이 갈래의 피해에 곱할 값 (1 = 그대로). */
    public static float damageFactor(LivingEntity e, Element element) {
        for (Line l : Line.values()) {
            if (l.element != element) continue;
            Tier t = worn(e, l);
            return t == null ? 1.0f : 1.0f - t.damage() / 100.0f;
        }
        return 1.0f;
    }

    /** 이 갈래의 상태 이상을 흘려보낼 확률(%). */
    static int statusChance(LivingEntity e, Line line) {
        Tier t = worn(e, line);
        return t == null ? 0 : t.status();
    }

    /** 상태 이상을 흘려보냈는가 (한 번 걸릴 때마다 한 번 굴린다). pierce 면 막을 확률이 30% 준다 (기린의 기술). */
    public static boolean resists(LivingEntity e, Line line, boolean pierce) {
        Tier t = worn(e, line);
        return t != null && e.getRandom().nextFloat() * 100.0f < t.status() * (pierce ? 1.0f - com.example.animalfolklore.qilin.QilinEntity.PIERCE : 1.0f);
    }

    /** 효과로 걸리는 상태의 갈래. 마비는 겹이 쌓이는 곳(ParalysisEffect)에서, 화상·빙결은 매 틱 따로 본다. */
    static @Nullable Line lineOf(Holder<MobEffect> effect) {
        if (effect.is(ModEffects.STUN.getKey())) return Line.WIND;
        if (effect.is(MobEffects.SLOWNESS)) return Line.WATER;
        if (effect.is(MobEffects.WITHER)) return Line.FIRE;
        if (effect.is(ModEffects.BINDING.getKey()) || effect.is(ModEffects.BLEEDING.getKey())
                || effect.is(BleedingEvents.SCRAPFIRE_BLEEDING) || effect.is(BleedingEvents.SIMPLEGUNMOD_BLEEDING)) return Line.METAL;
        return null;
    }

    // ------------------------------------------------------------------ 매 틱

    private static final Map<UUID, int[]> LAST = new HashMap<>();   // {불, 빙결}

    static void forget(UUID id) {
        LAST.remove(id);
    }

    static void tick(Player p, ServerLevel level) {
        // 화상·빙결: 지난 틱보다 늘었으면 새로 걸린 것이다
        int[] last = LAST.computeIfAbsent(p.getUUID(), k -> new int[2]);
        int fire = p.getRemainingFireTicks(), frozen = p.getTicksFrozen();
        if (fire > Math.max(0, last[0]) && resists(p, Line.FIRE, false)) p.setRemainingFireTicks(fire = Math.max(0, last[0]));
        if (frozen > last[1] && (resists(p, Line.WATER, false) || com.example.animalfolklore.craft.CommonGear.resistsFreezing(p))) p.setTicksFrozen(frozen = last[1]);
        last[0] = fire;
        last[1] = frozen;
        for (Line l : Line.values()) {
            Tier t = worn(p, l);
            double n = t != null && t.haste() > 0 && active(p, level, l) ? t.haste() / 100.0 : 0.0;
            set(p, l == Line.WATER ? net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED : Attributes.MOVEMENT_SPEED, AnimalFolklore.id("guardian_" + l.key() + "_speed"), n);
            set(p, Attributes.ATTACK_SPEED, AnimalFolklore.id("guardian_" + l.key() + "_attack"), n);
        }
    }

    private static boolean active(Player p, ServerLevel level, Line l) {
        return switch (l) {
            case WATER -> p.isInWater();
            case FIRE -> p.isOnFire() || p.isInLava() || level.dimension() == Level.NETHER;
            case WIND -> level.isRainingAt(p.blockPosition().above());
            case METAL -> p.isSprinting();
        };
    }

    private static void set(Player p, Holder<Attribute> attribute, Identifier id, double amount) {
        var a = p.getAttribute(attribute);
        if (a == null) return;
        AttributeModifier now = a.getModifier(id);
        if (amount <= 0.0) {
            if (now != null) a.removeModifier(id);
        } else if (now == null || now.amount() != amount) {
            a.addOrUpdateTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    // ------------------------------------------------------------------ 아이템

    /** 방어·강도·밀치기 저항. 밀치기 저항은 설명 줄에서 % 로 보여 주므로 바닐라 줄은 감춘다. */
    public static ItemAttributeModifiers attributes(String name, ArmorMaterial m, ArmorType type) {
        Piece piece = PIECES.get(name);
        EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(type.getSlot());
        Identifier id = Identifier.withDefaultNamespace("armor." + type.getName());
        var add = AttributeModifier.Operation.ADD_VALUE;
        ItemAttributeModifiers.Builder b = ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR, new AttributeModifier(id, m.defense().get(type), add), group)
                .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, m.toughness(), add), group)
                .add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, piece.tier.knockback() / 100.0, add), group, ItemAttributeModifiers.Display.hidden());
        if (name.equals("white_tiger_boots") || name.equals("qilin_boots")) {   // 한 칸 반 오르기, 낙하 피해 없음
            b.add(Attributes.STEP_HEIGHT, new AttributeModifier(AnimalFolklore.id(name + "_step"), 0.5, add), group);
            b.add(Attributes.FALL_DAMAGE_MULTIPLIER, new AttributeModifier(AnimalFolklore.id(name + "_fall"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), group);
        }
        return b.build();
    }

    private static final String K = "tooltip.animalfolklore.guardian.";

    static void tooltip(ItemStack s, Consumer<Component> out) {
        Piece p = piece(s);
        if (p == null) return;
        String k = K + p.line.key();
        EvoBonus.tooltip(s, out);
        if (p.tier.haste() > 0) out.accept(Component.translatable(k + ".haste", p.tier.haste()).withStyle(ChatFormatting.AQUA));
        out.accept(Component.translatable(k + ".status1", p.tier.status()).withStyle(ChatFormatting.YELLOW));
        out.accept(Component.translatable(k + ".status2", p.tier.status()).withStyle(ChatFormatting.YELLOW));
        out.accept(Component.translatable(k + ".damage", p.tier.damage()).withStyle(ChatFormatting.YELLOW));
        out.accept(Component.translatable(K + "enchant", p.tier.enchant()).withStyle(ChatFormatting.GRAY));
    }

    static void tooltipEnd(ItemStack s, Consumer<Component> out) {
        Piece p = piece(s);
        if (p != null) out.accept(Component.translatable(K + "knockback", p.tier.knockback()).withStyle(ChatFormatting.GRAY));
    }

    // ------------------------------------------------------------------ 개발용 (CI 서버 시험)

    static void selfTest(ServerLevel level) {
        for (String n : new java.util.TreeSet<>(PIECES.keySet())) {
            try {
                Piece p = PIECES.get(n);
                ItemStack s = new ItemStack(BuiltInRegistries.ITEM.getValue(AnimalFolklore.id(n)));
                var z = net.minecraft.world.entity.EntityType.HUSK.create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
                z.setItemSlot(p.line.slot, s);
                int blocked = 0;
                Holder<MobEffect> eff = switch (p.line) { case WATER -> MobEffects.SLOWNESS; case FIRE -> MobEffects.WITHER; case WIND -> ModEffects.STUN; case METAL -> ModEffects.BINDING; };
                for (int i = 0; i < 2000; i++) {
                    z.removeAllEffects();
                    if (!z.addEffect(new net.minecraft.world.effect.MobEffectInstance(eff, 40, 0))) blocked++;
                }
                double kb = s.get(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS).modifiers().stream().filter(m -> m.attribute().is(Attributes.KNOCKBACK_RESISTANCE)).mapToDouble(m -> m.modifier().amount()).sum();
                StringBuilder el = new StringBuilder();
                for (Element e : Element.values()) el.append(' ').append(e.key()).append('=').append(Math.round((DamageRules.elementDefense(z, e) + 0.2f) * 100));
                System.out.println("SMOKE guardian " + n + " blocked " + blocked / 20.0 + "% damage x" + damageFactor(z, p.line.element) + " enchant +" + GearRegistry.tierBonus(s)
                        + " magic " + Math.round(DamageRules.magicDefense(z) * 100) + " kb " + kb + el);
            } catch (Throwable t) {
                System.out.println("SMOKE guardian FAILED " + n + " " + t);
            }
        }
    }
}
