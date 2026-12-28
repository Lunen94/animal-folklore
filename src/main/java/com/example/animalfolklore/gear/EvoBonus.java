package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.craft.SkyEvents;
import com.example.animalfolklore.effect.BleedingEffect;
import com.example.animalfolklore.gear.ElementCycle.Element;
import com.example.animalfolklore.gear.GuardianArmor.Line;
import com.example.animalfolklore.registry.ModEffects;
import java.util.Comparator;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 진화 갑옷이 부위마다 더 가진 능력 (사용자 결정 2026-12-28). 세트 효과는 없다. 배열은 1 하위신수 · 2 중간보스 · 3 사방신 · 4 기린 차례.
 * 투구의 보호막은 {@link ShellShield}, 갑옷의 회피는 {@link PieceBonus} 의 회피에 더한다.
 */
public final class EvoBonus {
    private static final int[] HEAL_TICKS = {100, 60, 40, 60};
    private static final float[] HEAL = {1, 1, 1, 2};
    private static final float[] SCORCH = {0.15f, 0.20f, 0.25f, 0.35f}, SCORCH_TIME = {4, 4, 5, 5}, DODGE = {0, 0.10f, 0.10f, 0.20f};
    private static final double[] SPEED = {0.10, 0.10, 0.12, 0.15}, REACH = {0, 4, 4, 5};
    private static final float[] BOLT = {0, 0.10f, 0.20f, 0.20f}, BOLT_DAMAGE = {0, 3, 7, 12};
    private static final int[] TARGETS = {0, 3, 5, 6};
    private static final double[] ATTACK = {1, 1, 2, 2};
    private static final float[] BLEED = {0.10f, 0.15f, 0.15f, 0.20f}, HUNT = {0, 0.10f, 0.15f, 0.20f};

    private EvoBonus() {}

    public static void init() {
        NeoForge.EVENT_BUS.addListener(EvoBonus::onTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, EvoBonus::onDamage);
        NeoForge.EVENT_BUS.addListener(EvoBonus::onDamaged);
    }

    static void tooltip(ItemStack s, Consumer<Component> out) {
        String n = BuiltInRegistries.ITEM.getKey(s.getItem()).getPath();
        if (n.equals("white_tiger_boots") || n.equals("qilin_boots")) return;   // 이 둘은 아이템 설명 줄에 들어 있다
        Line line = GuardianArmor.line(s);
        out.accept(Component.translatable("evo_bonus.animalfolklore." + line.key() + "." + (GuardianArmor.level(s) + 1)).withStyle(ChatFormatting.AQUA));
    }

    private static int level(LivingEntity e, Line l) {
        return GuardianArmor.level(e, l);
    }

    static float power(Player p, Element e) {
        int t = level(p, Line.FIRE);
        return t == 3 ? 0.15f : t == 2 && e == Element.FIRE ? 0.10f : 0.0f;
    }

    static float dodge(Player p) {
        int t = level(p, Line.FIRE);
        return t < 0 ? 0.0f : DODGE[t];
    }

    static void onTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.tickCount % 10 != 0 || p.level().isClientSide()) return;
        int legs = level(p, Line.WIND), feet = level(p, Line.METAL), head = level(p, Line.WATER);
        SetBonus.set(p, "evo_legs", Attributes.MOVEMENT_SPEED, legs < 0 ? 0.0 : SPEED[legs], Operation.ADD_MULTIPLIED_TOTAL);
        SetBonus.set(p, "evo_boots", Attributes.ATTACK_DAMAGE, feet < 0 ? 0.0 : ATTACK[feet], Operation.ADD_VALUE);
        if (head < 0) return;
        if (p.isInWaterOrRain()) {
            if (p.tickCount % HEAL_TICKS[head] == 0) p.heal(HEAL[head]);
        } else if (head == 3 && p.tickCount % 100 == 0) p.heal(2.0f);
    }

    static void onDamage(LivingDamageEvent.Pre event) {
        LivingEntity victim = event.getEntity();
        if (!(event.getSource().getEntity() instanceof Player p) || p == victim || event.getSource().is(DamageRules.TRUE_DAMAGE)) return;
        int feet = level(p, Line.METAL);
        if (feet > 0 && victim.hasEffect(ModEffects.BLEEDING)) event.setNewDamage(event.getNewDamage() * (1.0f + HUNT[feet]));
    }

    static void onDamaged(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        var src = event.getSource();
        if (event.getNewDamage() <= 0.0f || !(victim.level() instanceof ServerLevel level)) return;
        if (victim instanceof Player hurt) {
            int chest = level(hurt, Line.FIRE);
            if (chest >= 0 && PieceBonus.melee(src, hurt) && hurt.getRandom().nextFloat() < SCORCH[chest]) src.getEntity().igniteForSeconds(SCORCH_TIME[chest]);
        }
        if (!src.is(DamageTypes.PLAYER_ATTACK) || !(src.getEntity() instanceof Player p) || src.getDirectEntity() != p || victim == p) return;
        int legs = level(p, Line.WIND), feet = level(p, Line.METAL);
        if (legs > 0 && p.getRandom().nextFloat() < BOLT[legs]) storm(level, p, victim, REACH[legs], TARGETS[legs], BOLT_DAMAGE[legs]);
        if (feet >= 0 && victim.isAlive() && p.getRandom().nextFloat() < BLEED[feet]) BleedingEffect.apply(victim, 100, p);
    }

    /** 맞은 적과 그 둘레의 적에게 가까운 차례로 번개 (바람 피해). */
    static void storm(ServerLevel level, Player p, LivingEntity from, double reach, int targets, float damage) {
        var start = p.getBoundingBox().getCenter();
        level.getEntitiesOfClass(LivingEntity.class, from.getBoundingBox().inflate(reach), e -> e == from ? e.isAlive() : e instanceof Enemy && SkyEvents.foe(e, p)).stream()
                .sorted(Comparator.comparingDouble(e -> e.distanceToSqr(from))).limit(targets).forEach(e -> {
                    SkyEvents.arc(level, e == from ? start : from.getBoundingBox().getCenter(), e.getBoundingBox().getCenter());
                    PieceBonus.strike(level, e, DamageRules.source(level, DamageTypes.LIGHTNING_BOLT, p, p), damage);
                });
    }

    // ------------------------------------------------------------------ 자동 시험

    public static void selfTest(ServerLevel level) {
        var p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        int age = p.tickCount;
        p.setPos(40.5, 210, 40.5);
        p.invulnerableTime = 0;
        SetBonus.dress(p, null);
        StringBuilder out = new StringBuilder("SMOKE evobonus");
        String[][] items = {{"flowing_frost_helmet", "heatproof_scale_chestplate", "storm_feather_leggings", "bristle_fur_boots"},
                {"earth_turtle_flowing_frost_helmet", "blazing_heatproof_scale_chestplate", "thunder_storm_feather_leggings", "luwu_bristle_fur_boots"},
                {"black_tortoise_helmet", "vermilion_winged_chestplate", "azure_dragon_leggings", "white_tiger_boots"}, {"qilin_helmet", "qilin_chestplate", "qilin_leggings", "qilin_boots"}};
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int t = 0; t < 4; t++) {
            for (int i = 0; i < 4; i++) p.setItemSlot(slots[i], new ItemStack(BuiltInRegistries.ITEM.getValue(AnimalFolklore.id(items[t][i]))));
            float dry = 0;
            p.setHealth(5.0f);
            for (int k = 10; k <= 300; k += 10) {   // 마른 곳에서 15초
                p.tickCount = k;
                onTick(new PlayerTickEvent.Post(p));
            }
            dry = p.getHealth() - 5.0f;
            out.append(String.format(" | %d speed %.3f attack %.1f dry heal %.0f fire+%.2f water+%.2f shield %.0f", t + 1, p.getAttributeValue(Attributes.MOVEMENT_SPEED), p.getAttributeValue(Attributes.ATTACK_DAMAGE), dry,
                    DamageRules.accessoryPower(p, Element.FIRE), DamageRules.accessoryPower(p, Element.WATER), ShellShield.room(p)));
            var pos = net.minecraft.core.BlockPos.containing(40.5, 210, 40.5);
            var was = level.getBlockState(pos);
            level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState());
            p.baseTick();
            p.setHealth(5.0f);
            for (int k = 10; k <= 300; k += 10) {
                p.tickCount = k;
                onTick(new PlayerTickEvent.Post(p));
            }
            out.append(String.format(" wet heal %.0f", p.getHealth() - 5.0f));
            level.setBlockAndUpdate(pos, was);
            p.baseTick();
            int dodged = 0, burned = 0, bled = 0, bolts = 0;
            float hurt = 0;
            for (int i = 0; i < 400; i++) {
                var a = PieceBonus.husk(level, 40.5, 42.5);
                var c = PieceBonus.husk(level, 42.5, 42.5);
                var bite = level.damageSources().mobAttack(a);
                var in = new LivingIncomingDamageEvent(p, new DamageContainer(bite, 5.0f));
                PieceBonus.onIncoming(in);
                if (in.isCanceled()) dodged++;
                onDamaged(new LivingDamageEvent.Post(p, new DamageContainer(bite, 5.0f)));
                if (a.isOnFire()) burned++;
                a.clearFire();
                a.hurtServer(level, level.damageSources().playerAttack(p), 1.0f);
                if (a.hasEffect(ModEffects.BLEEDING)) bled++;
                if (c.getHealth() < c.getMaxHealth()) {
                    bolts++;
                    hurt = c.getMaxHealth() - c.getHealth();
                }
                a.discard();
                c.discard();
            }
            out.append(String.format(" /400 dodge %d fire %d bleed %d bolt %d (%.1f)", dodged, burned, bled, bolts, hurt));
            var m = PieceBonus.husk(level, 40.5, 42.5);
            BleedingEffect.apply(m, 60, p);
            var e = new LivingDamageEvent.Pre(m, new DamageContainer(level.damageSources().playerAttack(p), 10.0f));
            onDamage(e);
            out.append(String.format(" bleeding x%.2f", e.getNewDamage() / 10.0f));
            m.discard();
        }
        SetBonus.dress(p, null);
        p.tickCount = 10;
        onTick(new PlayerTickEvent.Post(p));
        out.append(String.format(" | off speed %.3f attack %.1f", p.getAttributeValue(Attributes.MOVEMENT_SPEED), p.getAttributeValue(Attributes.ATTACK_DAMAGE)));
        p.setHealth(p.getMaxHealth());
        p.tickCount = age;
        System.out.println(out);
    }
}
