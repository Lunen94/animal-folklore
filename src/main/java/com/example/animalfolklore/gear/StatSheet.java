package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.gear.ElementCycle.Element;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 상세 능력치 (사용자 요청 2026-12-26: 인벤토리 옆에 펼치는 상태창). 창이 열려 있는 동안 클라이언트가 0.5초마다 묻고 서버가 실제 계산에 쓰는 값으로 답한다.
 * 화면은 gear/client/StatPanel.
 */
public final class StatSheet {
    private StatSheet() {}

    public enum Kind { NUMBER, PERCENT, PLUS_PERCENT, TIMES }

    /** 보여 주는 순서 그대로. optional 이면 0 일 때 숨긴다. */
    public enum Stat {
        ATTACK("offense", Kind.NUMBER, false), MAGIC("offense", Kind.NUMBER, true), ADD_FIRE("offense", Kind.NUMBER, true), ADD_WATER("offense", Kind.NUMBER, true), ADD_WIND("offense", Kind.NUMBER, true),
        ADD_METAL("offense", Kind.NUMBER, true), ADD_GOLD("offense", Kind.NUMBER, true), TRUE("offense", Kind.NUMBER, true), ATTACK_SPEED("offense", Kind.NUMBER, false), DPS("offense", Kind.NUMBER, false),
        PIERCE("offense", Kind.PERCENT, true), REACH("offense", Kind.NUMBER, false),
        UP_FIRE("offense", Kind.PLUS_PERCENT, true), UP_WATER("offense", Kind.PLUS_PERCENT, true), UP_WIND("offense", Kind.PLUS_PERCENT, true), UP_METAL("offense", Kind.PLUS_PERCENT, true),
        ARMOR("defense", Kind.NUMBER, false), TOUGHNESS("defense", Kind.NUMBER, false), PHYSICAL_CUT("defense", Kind.PERCENT, false), MAGIC_CUT("defense", Kind.PERCENT, false),
        CUT_FIRE("defense", Kind.PERCENT, false), CUT_WATER("defense", Kind.PERCENT, false), CUT_WIND("defense", Kind.PERCENT, false), CUT_METAL("defense", Kind.PERCENT, false), CUT_GOLD("defense", Kind.PERCENT, false),
        POISON("defense", Kind.PERCENT, true), WARD_WATER("defense", Kind.PERCENT, true), WARD_FIRE("defense", Kind.PERCENT, true), WARD_WIND("defense", Kind.PERCENT, true), WARD_METAL("defense", Kind.PERCENT, true),
        KNOCKBACK("defense", Kind.PERCENT, false), FALL("defense", Kind.PERCENT, true),
        MOVE_SPEED("body", Kind.PERCENT, false), SWIM_SPEED("body", Kind.PERCENT, false), JUMP("body", Kind.PERCENT, false), STEP("body", Kind.NUMBER, false), MINING("body", Kind.PERCENT, false), LUCK("body", Kind.NUMBER, false);

        public final String section;
        public final Kind kind;
        public final boolean optional;

        Stat(String section, Kind kind, boolean optional) {
            this.section = section;
            this.kind = kind;
            this.optional = optional;
        }

        public String key() {
            return "stat.animalfolklore." + this.name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** 1.5 → "1.5", 3.0 → "3", 1.625 → "1.63". */
    public static String number(double v) {
        String s = String.format(java.util.Locale.ROOT, "%.2f", v);
        s = s.replaceAll("0+$", "").replaceAll("\\.$", "");
        return s.equals("-0") ? "0" : s;
    }

    public static String show(Stat stat, float v) {
        return switch (stat.kind) {
            case NUMBER -> number(v);
            case PERCENT -> number(Math.round(v * 10) / 10.0) + "%";
            case PLUS_PERCENT -> "+" + number(v) + "%";
            case TIMES -> "x" + number(v);
        };
    }

    // ------------------------------------------------------------------ 계산

    /** 물리 피해가 줄어드는 비율 (0..1): 방어력·강도, 저항 효과, 보호 마법부여. 한 번에 damage 를 받을 때. */
    static float physicalCut(ServerLevel level, LivingEntity e, DamageSource source, float damage) {
        float left = 1.0f - DamageRules.armorCut(e, damage);
        return 1.0f - left * other(level, e, source);
    }

    private static float other(ServerLevel level, LivingEntity e, DamageSource source) {
        var r = e.getEffect(MobEffects.RESISTANCE);
        float left = r == null ? 1.0f : Math.max(0.0f, 1.0f - 0.2f * (r.getAmplifier() + 1));
        return left * (1.0f - Math.min(20.0f, Math.max(0.0f, EnchantmentHelper.getDamageProtection(level, e, source))) / 25.0f);
    }

    /** 속성 피해가 줄어드는 비율: 속성 저항과 진화 갑옷의 감소. */
    static float elementCut(LivingEntity e, Element element) {
        return 1.0f - Math.max(0.0f, 1.0f - DamageRules.elementDefense(e, element)) * GuardianArmor.damageFactor(e, element);
    }

    private static Stat of(String prefix, Element e) {
        return Stat.valueOf(prefix + e.name());
    }

    public static float[] compute(Player p, ServerLevel level) {
        float[] v = new float[Stat.values().length];
        ItemStack w = p.getMainHandItem();
        java.util.function.BiConsumer<Stat, Double> put = (s, n) -> v[s.ordinal()] = n.floatValue();
        // 공격
        int sharp = DamageRules.level(level, w, net.minecraft.world.item.enchantment.Enchantments.SHARPNESS);
        double hit = p.getAttributeValue(Attributes.ATTACK_DAMAGE) + (sharp > 0 ? 0.5 * sharp + 0.5 : 0.0), speed = p.getAttributeValue(Attributes.ATTACK_SPEED);
        put.accept(Stat.ATTACK, hit);
        put.accept(Stat.MAGIC, PieceBonus.magic(p) * (DamageRules.magicOf(w) > 0 ? DamageRules.magicOf(w) + ImugiSet.magicFlat(p) : 0.0) * (1.0 + DamageRules.AMPLIFY * DamageRules.level(level, w, GearRegistry.MAGIC_AMPLIFY)));
        DamageRules.Infusion in = DamageRules.infusionOf(w);
        double melee = hit + DamageRules.fixedDamage(w);
        if (in != null) {
            double n = in.amount() * (1.0 + DamageRules.accessoryPower(p, in.element()));
            put.accept(of("ADD_", in.element()), n);
            if (in.base() == 0.0f) melee += n;   // 활·지팡이의 속성 피해는 베기에 붙지 않는다
        }
        put.accept(Stat.TRUE, (double) DamageRules.fixedDamage(w));
        put.accept(Stat.ATTACK_SPEED, speed);
        put.accept(Stat.DPS, melee * Math.min(speed, 20.0));
        put.accept(Stat.PIERCE, Math.min(30.0, 3.0 * DamageRules.level(level, w, GearRegistry.ARMOR_PIERCE)));
        put.accept(Stat.REACH, p.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE));
        for (Element e : Element.values()) if (e != Element.GOLD) put.accept(of("UP_", e), Math.round(DamageRules.accessoryPower(p, e) * 1000) / 10.0);
        // 방어
        put.accept(Stat.ARMOR, p.getAttributeValue(Attributes.ARMOR));
        put.accept(Stat.TOUGHNESS, p.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
        put.accept(Stat.PHYSICAL_CUT, 100.0 * physicalCut(level, p, level.damageSources().mobAttack(p), 10.0f));
        put.accept(Stat.MAGIC_CUT, 100.0 * DamageRules.magicDefense(p));
        for (Element e : Element.values()) put.accept(of("CUT_", e), 100.0 * elementCut(p, e));
        put.accept(Stat.POISON, 100.0 * Math.min(1.0f, DamageRules.poisonResistance(p)));
        for (GuardianArmor.Line l : GuardianArmor.Line.values()) put.accept(Stat.valueOf("WARD_" + l.name()), (double) GuardianArmor.statusChance(p, l));
        put.accept(Stat.KNOCKBACK, 100.0 * p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        put.accept(Stat.FALL, 100.0 * (1.0 - p.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER)));
        // 몸놀림 (맨몸 = 100%)
        put.accept(Stat.MOVE_SPEED, 1000.0 * p.getAttributeValue(Attributes.MOVEMENT_SPEED));
        put.accept(Stat.SWIM_SPEED, 100.0 * p.getAttributeValue(NeoForgeMod.SWIM_SPEED));
        put.accept(Stat.JUMP, 100.0 * p.getAttributeValue(Attributes.JUMP_STRENGTH) / 0.42);
        put.accept(Stat.STEP, p.getAttributeValue(Attributes.STEP_HEIGHT));
        put.accept(Stat.MINING, 100.0 * p.getAttributeValue(Attributes.BLOCK_BREAK_SPEED));
        put.accept(Stat.LUCK, p.getAttributeValue(Attributes.LUCK));
        return v;
    }

    // ------------------------------------------------------------------ 주고받기

    /** 클라 → 서버: 상태창이 열려 있으니 값을 달라. */
    public record Ask() implements CustomPacketPayload {
        public static final Ask INSTANCE = new Ask();
        public static final Type<Ask> TYPE = new Type<>(AnimalFolklore.id("stat_ask"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Ask> CODEC = StreamCodec.unit(INSTANCE);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(Ask payload, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player() instanceof ServerPlayer sp && sp.level() instanceof ServerLevel level) PacketDistributor.sendToPlayer(sp, answer(sp, level));
            });
        }
    }

    static Answer answer(Player p, ServerLevel level) {
        List<Float> values = new ArrayList<>();
        for (float f : compute(p, level)) values.add(f);
        return new Answer(values, Climate.lines(Climate.of(p)));
    }

    /** 서버 → 클라: {@link Stat} 순서의 값과 환경 줄. */
    public record Answer(List<Float> values, List<Component> climate) implements CustomPacketPayload {
        public static final Type<Answer> TYPE = new Type<>(AnimalFolklore.id("stat_answer"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Answer> CODEC = StreamCodec.composite(ByteBufCodecs.FLOAT.apply(ByteBufCodecs.list()), Answer::values,
                ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list()), Answer::climate, Answer::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    // ------------------------------------------------------------------ 개발용 (CI 서버 시험)

    private static ItemStack item(String id) {
        return new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(Identifier.parse(id)));
    }

    /** 상태창의 비율이 실제로 깎이는 양과 같은지, 날씨·고장의 능력치가 제대로 붙고 떨어지는지. */
    public static void selfTest(ServerLevel level) {
        for (String set : List.of("minecraft:diamond", "animalfolklore:heat_scale", "animalfolklore:qilin", "animalfolklore:black_tortoise_guard")) {
            float[] left = new float[4], told = new float[4];
            for (int i = 0; i < 4; i++) {
                var z = EntityType.HUSK.create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
                z.setItemSlot(EquipmentSlot.HEAD, item(set + "_helmet"));
                z.setItemSlot(EquipmentSlot.CHEST, item(set + "_chestplate"));
                z.setItemSlot(EquipmentSlot.LEGS, item(set + "_leggings"));
                z.setItemSlot(EquipmentSlot.FEET, item(set + "_boots"));
                z.setPos(40.5, 210, 40.5);
                level.addFreshEntity(z);
                z.tick();
                DamageSource s = switch (i) {
                    case 0 -> level.damageSources().mobAttack(z);
                    case 1 -> level.damageSources().magic();
                    case 2 -> level.damageSources().onFire();
                    default -> level.damageSources().freeze();
                };
                float before = z.getHealth();
                told[i] = 10 * (1 - switch (i) {
                    case 0 -> physicalCut(level, z, s, 10);
                    case 1 -> DamageRules.magicDefense(z);
                    case 2 -> elementCut(z, Element.FIRE);
                    default -> elementCut(z, Element.WATER);
                });
                z.invulnerableTime = 0;
                z.hurtServer(level, s, 10.0f);
                left[i] = before - z.getHealth();
                z.discard();
            }
            StringBuilder out = new StringBuilder("SMOKE stat " + set);
            for (int i = 0; i < 4; i++) out.append(' ').append(List.of("physical", "magic", "fire", "cold").get(i)).append(' ').append(number(told[i])).append('/').append(number(left[i]));
            System.out.println(out);
        }
        Player p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        for (String w : List.of("minecraft:diamond_sword", "animalfolklore:qilin_sword", "animalfolklore:qilin_staff", "animalfolklore:gungnir")) {
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, item(w));
            float[] v = compute(p, level);
            System.out.println("SMOKE stat hand " + w + " magic " + number(v[Stat.MAGIC.ordinal()]) + " gold " + number(v[Stat.ADD_GOLD.ordinal()]) + " true " + number(v[Stat.TRUE.ordinal()]));
        }
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        for (Climate.Region r : Climate.Region.values()) for (int gear = 0; gear < 2; gear++) {
            if (gear == 1) for (var e : Map.of(EquipmentSlot.HEAD, "helmet", EquipmentSlot.CHEST, "chestplate").entrySet()) p.setItemSlot(e.getKey(), item("animalfolklore:qilin_guard_" + e.getValue()));
            Climate.State s = Climate.look(p, r, Climate.Weather.CLEAR);
            Climate.apply(p, s);
            double now = r.change == null ? 0 : p.getAttribute(r.change.attribute()).getModifiers().stream().filter(m -> m.id().equals(AnimalFolklore.id("climate_region"))).mapToDouble(m -> m.amount()).sum();
            if (gear == 0 || r == Climate.Region.SNOW) System.out.println("SMOKE climate " + r + " gear " + gear + " " + now);
            p.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            p.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        }
        for (Climate.Weather w : Climate.Weather.values()) {
            StringBuilder out = new StringBuilder("SMOKE climate " + w + " speed");
            for (int gear = 0; gear < 3; gear++) {
                p.setItemSlot(EquipmentSlot.HEAD, gear > 0 ? item("animalfolklore:qilin_helmet") : ItemStack.EMPTY);
                p.setItemSlot(EquipmentSlot.FEET, gear > 1 ? item("animalfolklore:qilin_boots") : ItemStack.EMPTY);
                Climate.apply(p, Climate.look(p, Climate.Region.NONE, w));
                out.append(' ').append(number(1000 * p.getAttributeValue(Attributes.MOVEMENT_SPEED))).append(" swing ").append(number(p.getAttributeValue(Attributes.ATTACK_SPEED)));
            }
            System.out.println(out);
        }
        p.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        p.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        Climate.apply(p, new Climate.State(Climate.Region.NONE, false, Climate.Weather.CLEAR, 0, false, false));
        StringBuilder left = new StringBuilder();
        for (Climate.Region r : Climate.Region.values()) if (r.change != null && p.getAttribute(r.change.attribute()).getModifiers().stream().anyMatch(m -> m.id().getPath().startsWith("climate"))) left.append(r).append(' ');
        // 실제 땅: 여러 곳의 고장
        Map<Climate.Region, Integer> seen = new java.util.EnumMap<>(Climate.Region.class);
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) seen.merge(Climate.regionAt(level, new BlockPosAt(x * 16, z * 16).pos()), 1, Integer::sum);
        var buf = new RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), level.registryAccess(), net.neoforged.neoforge.network.connection.ConnectionType.NEOFORGE);
        Answer a = answer(p, level);
        Answer.CODEC.encode(buf, a);
        Answer b = Answer.CODEC.decode(buf);
        System.out.println("SMOKE climate leftover [" + left + "] seen " + seen + " packet " + (b.values().equals(a.values()) && b.climate().equals(a.climate())) + " " + b.values().size());
    }

    private record BlockPosAt(int x, int z) {
        net.minecraft.core.BlockPos pos() {
            return new net.minecraft.core.BlockPos(this.x, 90, this.z);
        }
    }
}
