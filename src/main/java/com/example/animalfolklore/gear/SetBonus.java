package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.craft.SkyEvents;
import com.example.animalfolklore.effect.BleedingEffect;
import com.example.animalfolklore.gear.ElementCycle.Element;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * 네 부위 세트 효과 (사용자 결정 2026-12-28). 진화 갑옷은 세트 효과가 없는 대신 부위마다 강하다.
 * 이무기·요르문간드의 세트 효과는 전부터 각자 코드에 있다.
 */
public enum SetBonus {
    WEREWOLF("werewolf_pelt"), SKY_FEATHER("sky_feather"), HEAT_SCALE("heat_scale"), BRISTLE("bristle_white_fur"), INK_SILK("ink_silk"), ORICHALCUM("frozen_orichalcum"),
    RAIJU("raiju_hide"), BIFANG("bifang_flame"), LUWU("luwu_pelt"), TURTLE("earth_turtle"),
    AZURE_DRAGON("azure_dragon_guard"), VERMILION("vermilion_guard"), WHITE_TIGER("white_tiger_guard"), BLACK_TORTOISE("black_tortoise_guard"), QILIN("qilin_guard");

    private static final float BRISTLE_BLEED = 0.15f, BRISTLE_BACK = 0.20f, BRISTLE_TRUE = 10.0f, HEAT = 0.05f, RAIJU_CHANCE = 0.15f, RAIJU_DAMAGE = 3.0f, ELEMENT = 0.10f, WOLF_CHANCE = 0.30f, WOLF_HEAL = 1.0f;
    static final float SKY_WARD = 5.0f;
    private static final int TURTLE_CALM = 200;
    private static final float TURTLE_SHIELD = 4.0f;

    final String prefix;

    SetBonus(String prefix) {
        this.prefix = prefix;
    }

    private static @Nullable SetBonus piece(ItemStack s, String part) {
        if (s.isEmpty()) return null;
        Identifier id = BuiltInRegistries.ITEM.getKey(s.getItem());
        if (!id.getNamespace().equals(AnimalFolklore.MODID)) return null;
        for (SetBonus b : values()) if (id.getPath().equals(b.prefix + part)) return b;
        return null;
    }

    /** 네 부위를 다 입은 세트, 없으면 null. */
    public static @Nullable SetBonus of(LivingEntity e) {
        SetBonus b = piece(e.getItemBySlot(EquipmentSlot.HEAD), "_helmet");
        return b != null && piece(e.getItemBySlot(EquipmentSlot.CHEST), "_chestplate") == b && piece(e.getItemBySlot(EquipmentSlot.LEGS), "_leggings") == b
                && piece(e.getItemBySlot(EquipmentSlot.FEET), "_boots") == b ? b : null;
    }

    /** 이 세트가 올리는 속성 피해 (장신구에 더한다: DamageRules.accessoryPower). */
    static float power(Player p, Element e) {
        SetBonus b = of(p);
        if (b == null) return 0.0f;
        return switch (b) {
            case HEAT_SCALE -> e == Element.FIRE ? HEAT : 0.0f;
            case SKY_FEATHER, AZURE_DRAGON -> e == Element.WIND ? ELEMENT : 0.0f;
            case VERMILION -> e == Element.FIRE ? ELEMENT : 0.0f;
            case WHITE_TIGER -> e == Element.METAL ? ELEMENT : 0.0f;
            case QILIN -> ELEMENT;
            default -> 0.0f;
        };
    }

    static void tooltip(ItemStack stack, Consumer<Component> out) {
        PieceBonus.tooltip(stack, out);
        for (String part : new String[]{"_helmet", "_chestplate", "_leggings", "_boots"}) {
            SetBonus b = piece(stack, part);
            if (b == null) continue;
            out.accept(Component.translatable("tooltip.animalfolklore.set_bonus", Component.translatable("set_bonus.animalfolklore." + b.prefix)).withStyle(ChatFormatting.GOLD));
            return;
        }
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(SetBonus::onTick);
        NeoForge.EVENT_BUS.addListener(SetBonus::onDamage);
        NeoForge.EVENT_BUS.addListener(SetBonus::onDamaged);
    }

    // ------------------------------------------------------------------ 매 틱

    private static final Map<Player, Long> HURT = new WeakHashMap<>();
    /** 대지거북의 보호막을 우리가 걸어 둔 사람. */
    private static final Map<Player, Boolean> SHIELDED = new WeakHashMap<>();

    static void set(Player p, String name, Holder<Attribute> attr, double amount, Operation op) {
        var inst = p.getAttribute(attr);
        if (inst == null) return;
        Identifier id = AnimalFolklore.id("set_bonus_" + name);
        if (amount != 0.0) inst.addOrUpdateTransientModifier(new AttributeModifier(id, amount, op));
        else inst.removeModifier(id);
    }

    private static void onTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.tickCount % 10 != 0 || !(p.level() instanceof ServerLevel level)) return;
        SetBonus b = of(p);
        set(p, "fall", Attributes.FALL_DAMAGE_MULTIPLIER, b == SKY_FEATHER ? -0.35 : 0.0, Operation.ADD_MULTIPLIED_BASE);
        boolean hot = b == HEAT_SCALE && hot(level, p.blockPosition());
        set(p, "hot_attack", Attributes.ATTACK_DAMAGE, hot ? 1.0 : 0.0, Operation.ADD_VALUE);
        set(p, "hot_speed", Attributes.MOVEMENT_SPEED, hot ? 0.05 : 0.0, Operation.ADD_MULTIPLIED_TOTAL);
        set(p, "bristle", Attributes.KNOCKBACK_RESISTANCE, b == BRISTLE ? 0.20 : 0.0, Operation.ADD_VALUE);
        set(p, "swing", Attributes.ATTACK_SPEED, b == LUWU ? 0.08 : 0.0, Operation.ADD_MULTIPLIED_TOTAL);
        shield(p, b == TURTLE, level.getGameTime());
    }

    /** 네더, 사막, 악지. */
    static boolean hot(Level level, net.minecraft.core.BlockPos pos) {
        var b = level.getBiome(pos);
        return level.dimension() == Level.NETHER || b.is(net.minecraft.world.level.biome.Biomes.DESERT) || b.is(net.minecraft.tags.BiomeTags.IS_BADLANDS);
    }

    /** 대지거북: 10초 동안 다치지 않으면 보호막 4 (다 차 있으면 그대로). 벗으면 걷는다. 다른 흡수 효과가 있으면 손대지 않는다. */
    private static void shield(Player p, boolean on, long now) {
        if (!on) {
            if (SHIELDED.remove(p) != null) {
                MobEffectInstance e = p.getEffect(MobEffects.ABSORPTION);
                if (e != null && e.isInfiniteDuration()) p.removeEffect(MobEffects.ABSORPTION);
            }
            return;
        }
        if (now - HURT.getOrDefault(p, -1000L) < TURTLE_CALM || p.getAbsorptionAmount() >= TURTLE_SHIELD) return;
        MobEffectInstance e = p.getEffect(MobEffects.ABSORPTION);
        if (e != null && e.isInfiniteDuration()) p.setAbsorptionAmount(TURTLE_SHIELD);
        else if (e == null) p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, MobEffectInstance.INFINITE_DURATION, 0, true, false, true));
        SHIELDED.put(p, true);
    }

    // ------------------------------------------------------------------ 피해

    private static void onDamage(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof Player p) || event.getSource().is(DamageRules.TRUE_DAMAGE) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        SetBonus b = of(p);
        float less = b == BLACK_TORTOISE ? 0.08f : b == ORICHALCUM || b == QILIN ? 0.05f : 0.0f;
        if (less > 0.0f) event.setNewDamage(event.getNewDamage() * (1.0f - less));
    }

    static void onDamaged(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        if (event.getNewDamage() <= 0.0f && event.getOriginalDamage() <= 0.0f || !(victim.level() instanceof ServerLevel level)) return;
        var src = event.getSource();
        if (victim instanceof Player hurt) {
            HURT.put(hurt, level.getGameTime());
            // 쇠바늘 흰털: 근접으로 맞으면 20%로 고정 피해 10 을 되돌린다
            if (PieceBonus.melee(src, hurt) && of(hurt) == BRISTLE && hurt.getRandom().nextFloat() < BRISTLE_BACK) {
                var by = (LivingEntity) src.getEntity();
                int inv = by.invulnerableTime;
                by.invulnerableTime = 0;
                by.hurtServer(level, DamageRules.source(level, DamageRules.TRUE_DAMAGE, hurt, hurt), BRISTLE_TRUE);
                by.invulnerableTime = inv;
            }
        }
        if (event.getNewDamage() <= 0.0f || !src.is(DamageTypes.PLAYER_ATTACK) || !(src.getEntity() instanceof Player p) || src.getDirectEntity() != p || victim == p) return;
        SetBonus b = of(p);
        if (b == WEREWOLF) feast(p);
        else if (b == BRISTLE) {
            if (p.getRandom().nextFloat() < BRISTLE_BLEED) BleedingEffect.apply(victim, 100, p);
        } else if (b == BIFANG) victim.igniteForSeconds(3.0f);
        else if (b == RAIJU && p.getRandom().nextFloat() < RAIJU_CHANCE) spark(level, p, victim);
    }

    /** 늑대인간: 근접으로 때리면 30%로 체력 1 회복. 휩쓸기로 여럿을 맞히면 맞은 적마다 굴린다 (사용자 결정 2026-12-28). */
    private static void feast(Player p) {
        if (p.getRandom().nextFloat() < WOLF_CHANCE) p.heal(WOLF_HEAL);
    }

    /** 라이주: 맞은 적에서 5칸 안의 가장 가까운 다른 적에게 번개 (바람 피해 3). */
    private static @Nullable LivingEntity spark(ServerLevel level, Player p, LivingEntity from) {
        LivingEntity next = null;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, from.getBoundingBox().inflate(5.0), e -> e != from && e instanceof Enemy && SkyEvents.foe(e, p)))
            if (next == null || e.distanceToSqr(from) < next.distanceToSqr(from)) next = e;
        if (next == null) return null;
        SkyEvents.arc(level, from.getBoundingBox().getCenter(), next.getBoundingBox().getCenter());
        next.hurtServer(level, DamageRules.source(level, DamageTypes.LIGHTNING_BOLT, p, p), RAIJU_DAMAGE);
        return next;
    }

    // ------------------------------------------------------------------ 자동 시험

    static void dress(Player p, String prefix) {
        String[] parts = {"_helmet", "_chestplate", "_leggings", "_boots"};
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < 4; i++) p.setItemSlot(slots[i], prefix == null ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.getValue(AnimalFolklore.id(prefix + parts[i]))));
    }

    /** 맞는 고장·다른 고장, 맞는 날씨·다른 날씨의 배수. */
    private static void climate(Player p, StringBuilder out, Climate.Region in, Climate.Region other, Climate.Weather bad, Climate.Weather safe) {
        out.append(String.format(" region x%.1f other x%.1f weather x%.1f other x%.1f", Climate.look(p, in, bad).regionScale(), Climate.look(p, other, safe).regionScale(),
                Climate.look(p, in, bad).weatherScale(), Climate.look(p, other, safe).weatherScale()));
    }

    public static void selfTest(ServerLevel level) {
        var p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        ItemStack held = p.getMainHandItem();
        int age = p.tickCount;
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        p.setPos(40.5, 210, 40.5);
        p.tickCount = 10;
        StringBuilder out = new StringBuilder("SMOKE setbonus");
        for (SetBonus b : values()) {
            dress(p, b.prefix);
            out.append(' ').append(b.prefix).append('=').append(of(p) == b);
            p.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
            if (of(p) != null) out.append("(three pieces!)");
            dress(p, b.prefix);
            onTick(new PlayerTickEvent.Post(p));
            switch (b) {
                case SKY_FEATHER -> out.append(String.format(" fall %.2f vsWater %.3f vsWind %.3f wind+%.2f", p.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER), DamageRules.elementDefense(p, Element.WATER), DamageRules.elementDefense(p, Element.WIND), DamageRules.accessoryPower(p, Element.WIND)));
                case HEAT_SCALE -> {
                    out.append(String.format(" fire+%.2f", DamageRules.accessoryPower(p, Element.FIRE)));
                    var at = level.findClosestBiome3d(h -> h.is(net.minecraft.world.level.biome.Biomes.DESERT) || h.is(net.minecraft.tags.BiomeTags.IS_BADLANDS), p.blockPosition(), 6400, 64, 64);
                    if (at != null) {
                        double hit = p.getAttributeValue(Attributes.ATTACK_DAMAGE), speed = p.getAttributeValue(Attributes.MOVEMENT_SPEED);
                        p.setPos(at.getFirst().getX() + 0.5, at.getFirst().getY(), at.getFirst().getZ() + 0.5);
                        onTick(new PlayerTickEvent.Post(p));
                        out.append(String.format(" hot attack+%.1f speed x%.2f", p.getAttributeValue(Attributes.ATTACK_DAMAGE) - hit, p.getAttributeValue(Attributes.MOVEMENT_SPEED) / speed));
                        p.setPos(40.5, 210, 40.5);
                        onTick(new PlayerTickEvent.Post(p));
                    } else out.append(" no hot biome");
                    climate(p, out, Climate.Region.DESERT, Climate.Region.SNOW, Climate.Weather.HEAT, Climate.Weather.COLD);
                }
                case LUWU -> out.append(String.format(" swing %.2f", p.getAttributeValue(Attributes.ATTACK_SPEED)));
                case INK_SILK -> out.append(" storm shield ").append(Climate.umbrellaShield(p));
                case TURTLE -> {
                    out.append(" shield ").append(p.getAbsorptionAmount());
                    p.setAbsorptionAmount(1.0f);
                    HURT.put(p, level.getGameTime());
                    onTick(new PlayerTickEvent.Post(p));
                    out.append(" hurt ").append(p.getAbsorptionAmount());
                    HURT.put(p, level.getGameTime() - TURTLE_CALM);
                    onTick(new PlayerTickEvent.Post(p));
                    out.append(" calm ").append(p.getAbsorptionAmount());
                }
                case AZURE_DRAGON, VERMILION, WHITE_TIGER, QILIN -> {
                    for (Element e : Element.values()) out.append(String.format(" %s+%.2f", e.name().charAt(0), DamageRules.accessoryPower(p, e)));
                }
                case WEREWOLF, BRISTLE, BIFANG, RAIJU -> {
                    if (b == BRISTLE) out.append(String.format(" kb %.2f", p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)));
                    if (b == BRISTLE) climate(p, out, Climate.Region.SNOW, Climate.Region.DESERT, Climate.Weather.COLD, Climate.Weather.HEAT);
                    int fires = 0, sparks = 0, heals = 0, bleeds = 0;
                    float dealt = 0;
                    for (int i = 0; i < 400; i++) {
                        var a = net.minecraft.world.entity.EntityType.HUSK.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                        var c = net.minecraft.world.entity.EntityType.HUSK.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                        a.setPos(40.5, 210, 42.5);
                        c.setPos(42.5, 210, 42.5);
                        level.addFreshEntity(a);
                        level.addFreshEntity(c);
                        p.setHealth(5.0f);
                        a.hurtServer(level, level.damageSources().playerAttack(p), 1.0f);
                        c.invulnerableTime = 0;
                        if (b == WEREWOLF) c.hurtServer(level, level.damageSources().playerAttack(p), 1.0f);   // 같은 틱의 둘째 적도 따로 굴린다
                        heals += Math.round(p.getHealth() - 5.0f);
                        if (a.hasEffect(com.example.animalfolklore.registry.ModEffects.BLEEDING)) bleeds++;
                        if (a.isOnFire()) fires++;
                        if (c.getHealth() < c.getMaxHealth()) {
                            sparks++;
                            dealt = c.getMaxHealth() - c.getHealth();
                        }
                        a.discard();
                        c.discard();
                    }
                    out.append(String.format(" fire %d spark %d/400 dealt %.2f heal %d/400 bleed %d/400", fires, sparks, dealt, heals, bleeds));
                }
                default -> {}
            }
        }
        dress(p, null);
        onTick(new PlayerTickEvent.Post(p));
        out.append(String.format(" | off kb %.2f swing %.2f shield %.0f", p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), p.getAttributeValue(Attributes.ATTACK_SPEED), p.getAbsorptionAmount()));
        HURT.remove(p);
        p.setHealth(p.getMaxHealth());
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, held);
        p.tickCount = age;
        System.out.println(out);
    }
}
