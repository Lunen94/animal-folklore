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
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * 네 부위 세트 효과 (사용자 결정 2026-12-28). 진화 갑옷은 세트 효과가 없는 대신 부위마다 강하다.
 * 이무기는 ImugiSet, 요르문간드의 세트 효과는 전부터 각자 코드에 있다.
 */
public enum SetBonus {
    WEREWOLF("werewolf_pelt"), SKY_FEATHER("sky_feather"), HEAT_SCALE("heat_scale"), BRISTLE("bristle_white_fur"), INK_SILK("ink_silk"), ORICHALCUM("frozen_orichalcum"),
    RAIJU("raiju_hide"), BIFANG("bifang_flame"), LUWU("luwu_pelt"), TURTLE("earth_turtle"),
    AZURE_DRAGON("azure_dragon_guard"), VERMILION("vermilion_guard"), WHITE_TIGER("white_tiger_guard"), BLACK_TORTOISE("black_tortoise_guard"), QILIN("qilin_guard"), IMUGI("imugi");

    private static final float BRISTLE_BLEED = 0.15f, BRISTLE_BACK = 0.20f, BRISTLE_TRUE = 10.0f, HEAT = 0.05f, RAIJU_CHANCE = 0.20f, RAIJU_DAMAGE = 5.0f, RAIJU_POWER = 0.15f, RAIJU_CHARGE = 1.10f, LUWU_BLEED = 0.20f, ELEMENT = 0.10f, WOLF_CHANCE = 0.30f, WOLF_HEAL = 1.0f;
    private static final int RAIJU_TARGETS = 3, CHARGE_TICKS = 200;
    /** 점프 힘에 더하면 한 칸쯤 더 뛴다. */
    static final double JUMP_ONE = 0.165;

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
            case RAIJU -> e == Element.WIND ? RAIJU_POWER : 0.0f;
            case AZURE_DRAGON -> e == Element.WIND ? 0.20f : 0.0f;
            case VERMILION -> e == Element.FIRE ? 0.15f : 0.0f;
            case WHITE_TIGER -> e == Element.METAL ? 0.15f : 0.0f;
            case SKY_FEATHER -> e == Element.WIND ? ELEMENT : 0.0f;
            case BIFANG -> e == Element.FIRE ? ELEMENT : 0.0f;
            case LUWU -> e == Element.METAL ? ELEMENT : 0.0f;
            case QILIN -> 0.20f;
            default -> 0.0f;
        };
    }

    /** 속성치: 이기는 속성의 피해는 그대로, 같은 속성은 절반만 줄인다 (갑옷의 속성과 같은 셈). */
    private static float ward(Element own, float points, Element attack) {
        return own.beats(attack) ? points : own == attack ? points * 0.5f : 0.0f;
    }

    /** 세트와 신발이 더해 주는 속성치 (DamageRules.elementDefense). */
    static float ward(LivingEntity e, Element attack) {
        SetBonus b = of(e);
        float n = PieceBonus.fireBoots(e) ? ward(Element.FIRE, 10.0f, attack) : PieceBonus.turtleBoots(e) || PieceBonus.tortoiseBoots(e) ? ward(Element.WATER, 10.0f, attack) : 0.0f;
        float gold = (PieceBonus.qilinHelmet(e) ? 5.0f : 0.0f) + (PieceBonus.qilinChest(e) ? 10.0f : 0.0f) + (PieceBonus.qilinLegs(e) ? 8.0f : 0.0f);
        if (gold > 0.0f) n += ward(Element.GOLD, gold, attack);
        if (PieceBonus.azureLegs(e)) n += ward(Element.WIND, 10.0f, attack);
        if (b == SKY_FEATHER) n += ward(Element.WIND, 5.0f, attack);
        else if (b == RAIJU) n += ward(Element.WIND, e instanceof Player p && charged(p) ? 20.0f : 10.0f, attack);
        return n;
    }

    static boolean charged(Player p) {
        Long until = CHARGED.get(p);
        return until != null && p.level().getGameTime() < until && of(p) == RAIJU;
    }

    private static final String[] PARTS = {"_helmet", "_chestplate", "_leggings", "_boots"};

    /** 만드는 갑옷 세트의 마법부여 최대 단계: 상급 엘리트 +1, 중간보스·요르문간드 +2, 사방신·이무기 +3, 기린 +5 (사용자 결정 2026-12-28: 하늘 깃털부터 +1). */
    public static int enchant(ItemStack s) {
        if (s.isEmpty()) return 0;
        for (String part : PARTS) {
            SetBonus b = piece(s, part);
            if (b != null) return switch (b) {
                case WEREWOLF -> 0;
                case SKY_FEATHER, HEAT_SCALE, BRISTLE, INK_SILK, ORICHALCUM -> 1;
                case RAIJU, BIFANG, LUWU, TURTLE -> 2;
                case AZURE_DRAGON, VERMILION, WHITE_TIGER, BLACK_TORTOISE, IMUGI -> 3;
                case QILIN -> 5;
            };
            Identifier id = BuiltInRegistries.ITEM.getKey(s.getItem());
            if (id.getNamespace().equals(AnimalFolklore.MODID) && id.getPath().equals("jormungandr" + part)) return 2;
        }
        return 0;
    }

    static void tooltip(ItemStack stack, Consumer<Component> out) {
        PieceBonus.tooltip(stack, out);
        int up = enchant(stack);
        if (up > 0) out.accept(Component.translatable("tooltip.animalfolklore.guardian.enchant", up).withStyle(ChatFormatting.GRAY));
        for (String part : new String[]{"_helmet", "_chestplate", "_leggings", "_boots"}) {
            SetBonus b = piece(stack, part);
            if (b == null) continue;
            if (b == IMUGI) out.accept(Component.translatable("tooltip.animalfolklore.set_bonus_two", Component.translatable("set_bonus_two.animalfolklore.imugi")).withStyle(ChatFormatting.GOLD));
            out.accept(Component.translatable("tooltip.animalfolklore.set_bonus", Component.translatable("set_bonus.animalfolklore." + b.prefix)).withStyle(ChatFormatting.GOLD));
            return;
        }
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(SetBonus::onTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, SetBonus::onIncoming);
        NeoForge.EVENT_BUS.addListener(SetBonus::onDamage);
        NeoForge.EVENT_BUS.addListener(SetBonus::onDamaged);
    }

    // ------------------------------------------------------------------ 매 틱

    /** 라이주 네 벌이 번개에 맞아 힘이 오른 때의 끝. */
    private static final Map<Player, Long> CHARGED = new WeakHashMap<>();

    static void set(Player p, String name, Holder<Attribute> attr, double amount, Operation op) {
        var inst = p.getAttribute(attr);
        if (inst == null) return;
        Identifier id = AnimalFolklore.id("set_bonus_" + name);
        if (amount != 0.0) inst.addOrUpdateTransientModifier(new AttributeModifier(id, amount, op));
        else inst.removeModifier(id);
    }

    static void onTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.tickCount % 10 != 0 || !(p.level() instanceof ServerLevel level)) return;
        SetBonus b = of(p);
        set(p, "fall", Attributes.FALL_DAMAGE_MULTIPLIER, b == SKY_FEATHER ? -0.35 : 0.0, Operation.ADD_MULTIPLIED_BASE);
        boolean hot = b == HEAT_SCALE && hot(level, p.blockPosition());
        set(p, "hot_attack", Attributes.ATTACK_DAMAGE, hot ? 1.0 : 0.0, Operation.ADD_VALUE);
        set(p, "hot_speed", Attributes.MOVEMENT_SPEED, hot ? 0.05 : 0.0, Operation.ADD_MULTIPLIED_TOTAL);
        set(p, "bifang_attack", Attributes.ATTACK_DAMAGE, b == BIFANG ? 2.0 : 0.0, Operation.ADD_VALUE);
        set(p, "bifang_speed", Attributes.MOVEMENT_SPEED, b == BIFANG ? 0.05 : 0.0, Operation.ADD_MULTIPLIED_TOTAL);
        set(p, "bifang_jump", Attributes.JUMP_STRENGTH, b == BIFANG ? JUMP_ONE : 0.0, Operation.ADD_VALUE);
        set(p, "bristle", Attributes.KNOCKBACK_RESISTANCE, b == BRISTLE || b == LUWU ? 0.20 : 0.0, Operation.ADD_VALUE);
        boolean storm = b == AZURE_DRAGON && level.isRainingAt(p.blockPosition().above()), rage = b == VERMILION && p.getHealth() <= p.getMaxHealth() * 0.5f;
        set(p, "swing", Attributes.ATTACK_SPEED, b == WHITE_TIGER ? 0.15 : b == LUWU || rage ? 0.10 : storm ? 0.15 : 0.0, Operation.ADD_MULTIPLIED_TOTAL);
        set(p, "storm", Attributes.MOVEMENT_SPEED, storm ? 0.15 : 0.0, Operation.ADD_MULTIPLIED_TOTAL);
        set(p, "rage", Attributes.ATTACK_DAMAGE, rage ? 3.0 : 0.0, Operation.ADD_VALUE);
        if ((b == TURTLE || b == BLACK_TORTOISE) && p.tickCount % 60 == 0 && p.isInWaterOrRain()) p.heal(b == TURTLE ? 2.0f : 3.0f);
    }

    /** 네더, 사막, 악지. */
    static boolean hot(Level level, net.minecraft.core.BlockPos pos) {
        var b = level.getBiome(pos);
        return level.dimension() == Level.NETHER || b.is(net.minecraft.world.level.biome.Biomes.DESERT) || b.is(net.minecraft.tags.BiomeTags.IS_BADLANDS);
    }

    // ------------------------------------------------------------------ 피해

    /** 라이주: 번개에 맞으면 (막아 냈어도) 10초 동안 바람 속성 +10, 번개 피해 +10%. */
    static void onIncoming(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Player p && !p.level().isClientSide() && event.getSource().is(DamageTypeTags.IS_LIGHTNING) && of(p) == RAIJU) CHARGED.put(p, p.level().getGameTime() + CHARGE_TICKS);
    }

    private static void onDamage(LivingDamageEvent.Pre event) {
        if (event.getSource().is(DamageTypeTags.IS_LIGHTNING) && event.getSource().getEntity() instanceof Player by && by != event.getEntity() && charged(by)) event.setNewDamage(event.getNewDamage() * RAIJU_CHARGE);
        if (!(event.getEntity() instanceof Player p) || event.getSource().is(DamageRules.TRUE_DAMAGE) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        SetBonus b = of(p);
        float less = b == BLACK_TORTOISE ? 0.12f : b == QILIN ? 0.10f : b == ORICHALCUM || b == TURTLE ? 0.05f : 0.0f;
        if (less > 0.0f) event.setNewDamage(event.getNewDamage() * (1.0f - less));
    }

    static void onDamaged(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        if (event.getNewDamage() <= 0.0f && event.getOriginalDamage() <= 0.0f || !(victim.level() instanceof ServerLevel level)) return;
        var src = event.getSource();
        if (victim instanceof Player hurt) {
            if (event.getNewDamage() > 0.0f && src.getEntity() instanceof LivingEntity && of(hurt) == WHITE_TIGER && hurt.getRandom().nextFloat() < 0.10f) roar(level, hurt);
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
        } else if (b == LUWU) {
            if (p.getRandom().nextFloat() < LUWU_BLEED) BleedingEffect.apply(victim, 100, p);
        } else if (b == RAIJU && p.getRandom().nextFloat() < RAIJU_CHANCE) spark(level, p, victim, RAIJU_TARGETS, RAIJU_DAMAGE);
        else if (b == AZURE_DRAGON && p.getRandom().nextFloat() < 0.25f) spark(level, p, victim, 5, 8.0f);
        else if (b == QILIN && victim.isAlive() && p.getRandom().nextFloat() < 0.25f) QilinSet.blessing(level, p, victim, p.getRandom().nextInt(4));
        else if (b == WHITE_TIGER && p.getRandom().nextFloat() < 0.30f) BleedingEffect.apply(victim, 100, p);
        else if (b == BLACK_TORTOISE && p.getRandom().nextFloat() < 0.20f) victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 60, 1), p);
    }

    /** 늑대인간: 근접으로 때리면 30%로 체력 1 회복. 휩쓸기로 여럿을 맞히면 맞은 적마다 굴린다 (사용자 결정 2026-12-28). */
    private static void feast(Player p) {
        if (p.getRandom().nextFloat() < WOLF_CHANCE) p.heal(WOLF_HEAL);
    }

    private static final Map<Player, Long> ROARED = new WeakHashMap<>();

    /** 백호: 포효해 5블록 안의 적을 1.5초 기절시킨다 (30초에 한 번). */
    private static void roar(ServerLevel level, Player p) {
        long now = level.getGameTime();
        if (now - ROARED.getOrDefault(p, -600L) < 600L) return;
        ROARED.put(p, now);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(5.0), e -> e instanceof Enemy && SkyEvents.foe(e, p)))
            e.addEffect(new net.minecraft.world.effect.MobEffectInstance(com.example.animalfolklore.registry.ModEffects.STUN, 30, 0), p);
        level.playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.RAVAGER_ROAR, net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.2f);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.SONIC_BOOM, p.getX(), p.getEyeY(), p.getZ(), 1, 0, 0, 0, 0);
    }

    /** 맞은 적에서 5칸 안의 가까운 다른 적에게 번개 (바람 피해): 라이주 셋까지 5, 청룡 다섯까지 8. */
    private static void spark(ServerLevel level, Player p, LivingEntity from, int targets, float damage) {
        level.getEntitiesOfClass(LivingEntity.class, from.getBoundingBox().inflate(5.0), e -> e != from && e instanceof Enemy && SkyEvents.foe(e, p)).stream()
                .sorted(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(from))).limit(targets).forEach(e -> {
                    SkyEvents.arc(level, from.getBoundingBox().getCenter(), e.getBoundingBox().getCenter());
                    PieceBonus.strike(level, e, DamageRules.source(level, DamageTypes.LIGHTNING_BOLT, p, p), damage);
                });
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
                case INK_SILK -> out.append(" storm shield ").append(Climate.umbrellaShield(p));
                case TURTLE -> ShellShield.selfTest(level, p, out);
                case VERMILION -> {
                    p.setHealth(5.0f);
                    onTick(new PlayerTickEvent.Post(p));
                    out.append(String.format(" fire+%.2f rage attack %.1f swing %.2f", DamageRules.accessoryPower(p, Element.FIRE), p.getAttributeValue(Attributes.ATTACK_DAMAGE), p.getAttributeValue(Attributes.ATTACK_SPEED)));
                    for (int i = 0; i < 2; i++) {
                        var die = new net.neoforged.neoforge.event.entity.living.LivingDeathEvent(p, level.damageSources().generic());
                        DivineGearEvents.onDeath(die);
                        out.append(" rebirth ").append(die.isCanceled()).append(' ').append(p.getHealth());
                    }
                    p.getPersistentData().remove(DivineGearEvents.REBIRTH_READY);
                    p.removeAllEffects();
                }
                case BIFANG -> {
                    out.append(String.format(" fire+%.2f vsMetal %.3f attack %.1f speed %.4f jump %.3f", DamageRules.accessoryPower(p, Element.FIRE), DamageRules.elementDefense(p, Element.METAL),
                            p.getAttributeValue(Attributes.ATTACK_DAMAGE), p.getAttributeValue(Attributes.MOVEMENT_SPEED), p.getAttributeValue(Attributes.JUMP_STRENGTH)));
                    climate(p, out, Climate.Region.DESERT, Climate.Region.SNOW, Climate.Weather.HEAT, Climate.Weather.COLD);
                }
                case QILIN -> {
                    QilinSet.selfTest(level, p, out);
                    ShellShield.selfTest(level, p, out);
                    for (SetBonus x : values()) out.append(" +").append(com.example.animalfolklore.gear.GearRegistry.tierBonus(new ItemStack(BuiltInRegistries.ITEM.getValue(AnimalFolklore.id(x.prefix + "_helmet")))));
                    climate(p, out, Climate.Region.FOREST, Climate.Region.SNOW, Climate.Weather.RAIN, Climate.Weather.COLD);
                    for (Element e : Element.values()) out.append(String.format(" %s+%.2f", e.name().charAt(0), DamageRules.accessoryPower(p, e)));
                }
                case WEREWOLF, BRISTLE, LUWU, RAIJU, AZURE_DRAGON, WHITE_TIGER, BLACK_TORTOISE -> {
                    if (b == BLACK_TORTOISE) ShellShield.selfTest(level, p, out);
                    if (b == AZURE_DRAGON) out.append(String.format(" wind+%.2f rain shield %d vsWater %.3f", DamageRules.accessoryPower(p, Element.WIND), Climate.umbrellaShield(p), DamageRules.elementDefense(p, Element.WATER)));
                    if (b == WHITE_TIGER) out.append(String.format(" metal+%.2f swing %.2f", DamageRules.accessoryPower(p, Element.METAL), p.getAttributeValue(Attributes.ATTACK_SPEED)));
                    if (b == LUWU) {
                        out.append(String.format(" swing %.2f kb %.2f metal+%.2f", p.getAttributeValue(Attributes.ATTACK_SPEED), p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), DamageRules.accessoryPower(p, Element.METAL)));
                        climate(p, out, Climate.Region.SNOW, Climate.Region.DESERT, Climate.Weather.COLD, Climate.Weather.HEAT);
                    }
                    if (b == RAIJU) {
                        out.append(String.format(" wind+%.2f storm %d vsWater %.3f", DamageRules.accessoryPower(p, Element.WIND), Climate.umbrellaShield(p), DamageRules.elementDefense(p, Element.WATER)));
                        onIncoming(new LivingIncomingDamageEvent(p, new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().lightningBolt(), 5.0f)));
                        out.append(String.format(" charged %s vsWater %.3f", charged(p), DamageRules.elementDefense(p, Element.WATER)));
                        CHARGED.remove(p);
                    }
                    if (b == BRISTLE) out.append(String.format(" kb %.2f", p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)));
                    if (b == BRISTLE) climate(p, out, Climate.Region.SNOW, Climate.Region.DESERT, Climate.Weather.COLD, Climate.Weather.HEAT);
                    int fires = 0, sparks = 0, heals = 0, bleeds = 0;
                    float dealt = 0;
                    for (int i = 0; i < 400; i++) {
                        net.minecraft.world.entity.Mob a = b == BLACK_TORTOISE ? net.minecraft.world.entity.EntityType.CREEPER.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND) : net.minecraft.world.entity.EntityType.HUSK.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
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
                        if (a.hasEffect(com.example.animalfolklore.registry.ModEffects.BLEEDING) || a.hasEffect(net.minecraft.world.effect.MobEffects.POISON)) bleeds++;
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
        p.setHealth(p.getMaxHealth());
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, held);
        p.tickCount = age;
        System.out.println(out);
    }
}
