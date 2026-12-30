package com.example.animalfolklore.gear;

import com.example.animalfolklore.combat.BossElement;
import com.example.animalfolklore.gear.ElementCycle.Element;
import com.example.animalfolklore.imugi.ImugiRegistry;
import com.example.animalfolklore.registry.ModEffects;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 이무기 가죽 갑옷 (사용자 결정 2026-12-30).
 * <ul>
 *   <li>부위마다 물 속성 +5, 불·바람·쇠 속성 +2, 마법 방어 +5%, 마법부여 최대 단계 +3</li>
 *   <li>투구: 중독된 적에게 주는 피해 +20%, 숨이 줄어드는 속도 -40%, 물속이 밝게 보인다</li>
 *   <li>상의: 투사체에 맞으면 20%로 쏜 적을 내 앞으로 끌어온다(상급 엘리트까지), 근접으로 맞으면 20%로 속박 3초</li>
 *   <li>하의: 이동 속도 +10%, 10초 동안 다치지 않으면 보호막 다섯 칸(10), 마법 공격력 +1</li>
 *   <li>신발: 세 칸 넘게 떨어져 땅에 닿으면 꼬리 치기, 낙하 피해 -10%, 물속 이동 속도 +15%</li>
 *   <li>두 벌: 물 속성 피해 +5%, 마법 공격력 +5%. 네 벌: 때리면 공격력의 30%만큼 마법 피해를 더한다</li>
 * </ul>
 */
public final class ImugiSet {
    private static final float POISONED = 1.20f, PULL = 0.20f, BIND = 0.20f, HEX = 0.30f, TAIL_DAMAGE = 12.0f;
    private static final double TAIL_RADIUS = 4.0, TAIL_FALL = 3.0;
    private static final int TAIL_STUN = 20, TAIL_WAIT = 160;
    /** 다른 속성: 부위마다. */
    private static final float SIDE = 2.0f;
    private static final Map<Player, Long> TAIL = new WeakHashMap<>();

    private ImugiSet() {}

    private static boolean head(LivingEntity e) {
        return ImugiRegistry.wears(e, EquipmentSlot.HEAD, ImugiRegistry.IMUGI_HELMET);
    }

    private static boolean chest(LivingEntity e) {
        return ImugiRegistry.wears(e, EquipmentSlot.CHEST, ImugiRegistry.IMUGI_CHESTPLATE);
    }

    static boolean legs(LivingEntity e) {
        return ImugiRegistry.wears(e, EquipmentSlot.LEGS, ImugiRegistry.IMUGI_LEGGINGS);
    }

    private static boolean feet(LivingEntity e) {
        return ImugiRegistry.wears(e, EquipmentSlot.FEET, ImugiRegistry.IMUGI_BOOTS);
    }

    static int count(LivingEntity e) {
        return (head(e) ? 1 : 0) + (chest(e) ? 1 : 0) + (legs(e) ? 1 : 0) + (feet(e) ? 1 : 0);
    }

    /** 부위마다 더해지는 불·바람·쇠 속성치. */
    static float ward(LivingEntity e, Element attack) {
        int n = count(e);
        if (n == 0) return 0.0f;
        float sum = 0.0f;
        for (Element own : new Element[]{Element.FIRE, Element.WIND, Element.METAL}) sum += own.beats(attack) ? SIDE : own == attack ? SIDE * 0.5f : 0.0f;
        return sum * n;
    }

    static float power(Player p, Element e) {
        return e == Element.WATER && count(p) >= 2 ? 0.05f : 0.0f;
    }

    static float magic(LivingEntity e) {
        return count(e) >= 2 ? 1.05f : 1.0f;
    }

    static float magicFlat(LivingEntity e) {
        return legs(e) ? 1.0f : 0.0f;
    }

    /** 중독된 적에게 주는 피해. */
    static float venom(LivingEntity by, LivingEntity victim) {
        return head(by) && victim.hasEffect(MobEffects.POISON) ? POISONED : 1.0f;
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(ImugiSet::onTick);
        NeoForge.EVENT_BUS.addListener(ImugiSet::onDamaged);
        NeoForge.EVENT_BUS.addListener(ImugiSet::onFall);
    }

    private static void onTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.tickCount % 10 != 0 || !(p.level() instanceof ServerLevel)) return;
        SetBonus.set(p, "imugi_head", Attributes.OXYGEN_BONUS, head(p) ? 1.0 / 0.6 - 1.0 : 0.0, Operation.ADD_VALUE);   // 숨이 줄 확률 1/(1+보너스) = 0.6
        if (head(p) && p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, true));
        SetBonus.set(p, "imugi_legs", Attributes.MOVEMENT_SPEED, legs(p) ? 0.10 : 0.0, Operation.ADD_MULTIPLIED_TOTAL);
        SetBonus.set(p, "imugi_swim", NeoForgeMod.SWIM_SPEED, feet(p) ? 0.15 : 0.0, Operation.ADD_MULTIPLIED_TOTAL);
        SetBonus.set(p, "imugi_fall", Attributes.FALL_DAMAGE_MULTIPLIER, feet(p) ? -0.10 : 0.0, Operation.ADD_MULTIPLIED_TOTAL);
    }

    private static void onDamaged(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        DamageSource src = event.getSource();
        if (event.getNewDamage() <= 0.0f || !(victim.level() instanceof ServerLevel level) || !(src.getEntity() instanceof LivingEntity by) || by == victim) return;
        if (victim instanceof Player p && chest(p) && by.isAlive() && !src.is(DamageRules.TRUE_DAMAGE)) {
            if (src.is(DamageTypeTags.IS_PROJECTILE)) {
                if (by instanceof Mob m && !DamageRules.midboss(m) && p.getRandom().nextFloat() < PULL) pull(level, p, m);
            } else if (PieceBonus.melee(src, p) && p.getRandom().nextFloat() < BIND) by.addEffect(new MobEffectInstance(ModEffects.BINDING, 60, 0), p);
        }
        // 네 벌: 살짝 친 공격은 그만큼 약하게
        if (by instanceof Player p && src.is(DamageTypes.PLAYER_ATTACK) && src.getDirectEntity() == p && victim.isAlive() && SetBonus.of(p) == SetBonus.IMUGI) {
            float attack = (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE);
            if (attack > 0.0f) PieceBonus.strike(level, victim, level.damageSources().indirectMagic(p, p), attack * HEX * Math.min(1.0f, event.getOriginalDamage() / attack));
        }
    }

    /** 바라보는 쪽 두 칸 앞으로 끌어온다. 앞이 막혔으면 바로 곁으로, 거기도 비좁으면 그만둔다. */
    private static boolean pull(ServerLevel level, Player p, Mob m) {
        Vec3 look = Vec3.directionFromRotation(0.0f, p.getYRot());
        for (double d : new double[]{1.5 + m.getBbWidth() * 0.5, 0.0}) {
            Vec3 to = p.position().add(look.scale(d));
            if (!level.noCollision(m, m.getBoundingBox().move(to.subtract(m.position())))) continue;
            Vec3 a = m.getBoundingBox().getCenter(), b = p.getBoundingBox().getCenter();
            for (int i = 0; i <= 16; i++) {
                Vec3 q = a.lerp(b, i / 16.0);
                level.sendParticles(ParticleTypes.SPLASH, q.x, q.y, q.z, 4, 0.1, 0.1, 0.1, 0.0);
            }
            m.stopRiding();
            m.teleportTo(to.x, to.y, to.z);
            m.setDeltaMovement(Vec3.ZERO);
            m.getNavigation().stop();
            m.hurtMarked = true;
            level.playSound(null, p.blockPosition(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.PLAYERS, 1.0f, 0.6f);
            return true;
        }
        return false;
    }

    private static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player p && event.getDistance() > TAIL_FALL && p.level() instanceof ServerLevel level && feet(p) && !p.isSpectator()) tail(level, p);
    }

    /** 꼬리 치기: 둘레 4블록의 적에게 물 피해 12 와 기절 1초 (8초에 한 번). */
    private static int tail(ServerLevel level, Player p) {
        long now = level.getGameTime();
        if (now - TAIL.getOrDefault(p, -(long) TAIL_WAIT) < TAIL_WAIT) return 0;
        TAIL.put(p, now);
        int n = 0;
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(TAIL_RADIUS, 1.5, TAIL_RADIUS), x -> PieceBonus.hostile(x, p))) {
            if (PieceBonus.strike(level, m, BossElement.WATER.by(level, p), TAIL_DAMAGE) && m.isAlive()) m.addEffect(new MobEffectInstance(ModEffects.STUN, TAIL_STUN, 0), p);
            n++;
        }
        for (int i = 0; i < 40; i++) {
            double a = i / 40.0 * Math.PI * 2.0;
            level.sendParticles(ParticleTypes.SPLASH, p.getX() + Math.cos(a) * TAIL_RADIUS * 0.8, p.getY() + 0.2, p.getZ() + Math.sin(a) * TAIL_RADIUS * 0.8, 5, 0.2, 0.1, 0.2, 0.1);
        }
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.getX(), p.getY() + 0.3, p.getZ(), 6, 1.5, 0.1, 1.5, 0.0);
        level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.PLAYERS, 1.0f, 0.7f);
        return n;
    }

    // ------------------------------------------------------------------ 자동 시험

    /** 가짜 플레이어는 틱이 돌지 않아 입은 것의 능력치가 붙지 않는다: 손으로 붙였다 뗀다. */
    private static void modifiers(Player p, boolean on) {
        for (EquipmentSlot slot : EquipmentSlot.values())
            p.getItemBySlot(slot).forEachModifier(slot, (attr, mod) -> {
                var inst = p.getAttribute(attr);
                if (inst == null) return;
                if (on) inst.addOrUpdateTransientModifier(mod);
                else inst.removeModifier(mod.id());
            });
    }

    public static void selfTest(ServerLevel level) {
        var p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        int age = p.tickCount;
        p.setPos(40.5, 210, 40.5);
        p.setYRot(0.0f);
        SetBonus.dress(p, null);
        p.tickCount = 10;
        onTick(new PlayerTickEvent.Post(p));
        double walk = p.getAttributeValue(Attributes.MOVEMENT_SPEED), swim = p.getAttributeValue(NeoForgeMod.SWIM_SPEED), fall = p.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER);
        var held = p.getMainHandItem();
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD));
        SetBonus.dress(p, "imugi");
        modifiers(p, true);
        onTick(new PlayerTickEvent.Post(p));
        StringBuilder out = new StringBuilder("SMOKE imugi set ").append(SetBonus.of(p) == SetBonus.IMUGI);
        out.append(String.format(" armor %.0f/%.1f durability %d speed x%.2f swim x%.2f fall x%.2f breath x%.2f enchant +%d magicdef %.2f poison %.2f", p.getAttributeValue(Attributes.ARMOR), p.getAttributeValue(Attributes.ARMOR_TOUGHNESS),
                p.getItemBySlot(EquipmentSlot.HEAD).getMaxDamage() + p.getItemBySlot(EquipmentSlot.CHEST).getMaxDamage() + p.getItemBySlot(EquipmentSlot.LEGS).getMaxDamage() + p.getItemBySlot(EquipmentSlot.FEET).getMaxDamage(),
                p.getAttributeValue(Attributes.MOVEMENT_SPEED) / walk, p.getAttributeValue(NeoForgeMod.SWIM_SPEED) / swim, p.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER) / fall, 1.0 / (1.0 + p.getAttributeValue(Attributes.OXYGEN_BONUS)),
                GearRegistry.tierBonus(p.getItemBySlot(EquipmentSlot.FEET)), DamageRules.magicDefense(p), DamageRules.poisonResistance(p)));
        for (Element e : Element.values()) out.append(String.format(" vs%s %.3f", e.name(), DamageRules.elementDefense(p, e)));
        out.append(String.format(" water+%.2f magic x%.2f +%.0f shield %.0f", DamageRules.accessoryPower(p, Element.WATER), PieceBonus.magic(p), magicFlat(p), ShellShield.room(p)));
        // 상의
        var skeleton = EntityType.SKELETON.create(level, EntitySpawnReason.COMMAND);
        var boss = com.example.animalfolklore.registry.ModEntities.RAIJU.get().create(level, EntitySpawnReason.COMMAND);
        var arrow = EntityType.ARROW.create(level, EntitySpawnReason.COMMAND);
        int pulled = 0, bosses = 0, bound = 0;
        for (int i = 0; i < 1000; i++) {
            for (Mob m : new Mob[]{skeleton, boss}) {
                m.setPos(40.5, 210, 52.5);
                onDamaged(new LivingDamageEvent.Post(p, new DamageContainer(level.damageSources().arrow(arrow, m), 5.0f)));
                if (m.distanceTo(p) < 4.0) { if (m == boss) bosses++; else pulled++; }
            }
            skeleton.setPos(41.5, 210, 40.5);
            skeleton.removeAllEffects();
            onDamaged(new LivingDamageEvent.Post(p, new DamageContainer(level.damageSources().mobAttack(skeleton), 5.0f)));
            if (skeleton.hasEffect(ModEffects.BINDING)) bound++;
        }
        out.append(String.format(" pull %d boss %d bind %d /1000", pulled, bosses, bound));
        // 꼬리 치기: 4블록 안, 7블록 밖, 다시 치면 쉬는 시간
        TAIL.remove(p);
        Mob near = PieceBonus.husk(level, 42.5, 40.5), far = PieceBonus.husk(level, 48.5, 40.5);
        onFall(new LivingFallEvent(p, 2.5, 1.0f));
        float low = near.getMaxHealth() - near.getHealth();
        onFall(new LivingFallEvent(p, 5.0, 1.0f));
        out.append(String.format(" tail low %.1f near %.1f stun %s far %.1f again %d", low, near.getMaxHealth() - near.getHealth(), near.hasEffect(ModEffects.STUN), far.getMaxHealth() - far.getHealth(), tail(level, p)));
        near.discard();
        far.discard();
        // 네 벌: 공격력의 30% 마법, 중독된 적
        for (boolean poison : new boolean[]{false, true}) {
            Mob g = EntityType.IRON_GOLEM.create(level, EntitySpawnReason.COMMAND);
            g.setPos(42.5, 210, 40.5);
            level.addFreshEntity(g);
            if (poison) g.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
            g.hurtServer(level, level.damageSources().playerAttack(p), 10.0f);
            out.append(String.format(" hit10%s %.2f", poison ? " poisoned" : "", g.getMaxHealth() - g.getHealth()));
            g.discard();
        }
        out.append(String.format(" (attack %.1f)", p.getAttributeValue(Attributes.ATTACK_DAMAGE)));
        modifiers(p, false);
        SetBonus.dress(p, null);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, held);
        onTick(new PlayerTickEvent.Post(p));
        TAIL.remove(p);
        p.tickCount = age;
        System.out.println(out);
    }
}
