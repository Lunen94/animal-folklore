package com.example.animalfolklore.craft;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.compat.Accessories;
import com.example.animalfolklore.effect.BleedingEffect;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** {@link GuardianLineRegistry} 장비의 효과. */
public final class GuardianLineEvents {
    private static final Identifier RING_BURN = AnimalFolklore.id("bifang_beak_ring_burn"), RING_SPEED = AnimalFolklore.id("bifang_beak_ring_speed"),
            CAPE_AIR = AnimalFolklore.id("black_wave_cape_air"), CAPE_SWIM = AnimalFolklore.id("black_wave_cape_swim"),
            BELT_FALL = AnimalFolklore.id("white_tiger_belt_fall"), BELT_SPEED = AnimalFolklore.id("white_tiger_belt_speed");
    /** 부채 소용돌이: 7블록 나아가고(1초) 멈춰서 2초. 1초마다 불 피해 4 + 불 4초. */
    public static final double VORTEX_TRAVEL = 7.0, VORTEX_RADIUS = 1.4;
    public static final int VORTEX_MOVE = 20, VORTEX_STAY = 40;
    public static final float VORTEX_DAMAGE = 2.0f, SLASH_RATIO = 0.6f;

    private GuardianLineEvents() {}

    // ---- 장신구 ----
    public static boolean wearsRing(LivingEntity e) {
        return e instanceof Player p && Accessories.isWearing(p, "ring", GuardianLineRegistry.BIFANG_BEAK_RING.get());
    }

    public static boolean wearsCape(LivingEntity e) {
        return e instanceof Player p && Accessories.isWearing(p, "back", GuardianLineRegistry.BLACK_WAVE_CAPE.get());
    }

    public static boolean wearsBelt(LivingEntity e) {
        return e instanceof Player p && Accessories.isWearing(p, "belt", GuardianLineRegistry.WHITE_TIGER_BELT.get());
    }

    /** 가벼운 흰 범 허리띠: 출혈이 걸리려 할 때 60% 확률로 버틴다. */
    public static boolean resistsBleeding(LivingEntity e) {
        return wearsBelt(e) && e.getRandom().nextFloat() < 0.60f;
    }

    private static void set(Player p, Holder<Attribute> attr, Identifier id, double amount, AttributeModifier.Operation op, boolean on) {
        AttributeInstance inst = p.getAttribute(attr);
        if (inst == null) return;
        if (on) inst.addOrUpdateTransientModifier(new AttributeModifier(id, amount, op));
        else inst.removeModifier(id);
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide() || p.tickCount % 10 != 0) return;
        boolean ring = wearsRing(p), cape = wearsCape(p), belt = wearsBelt(p);
        set(p, Attributes.BURNING_TIME, RING_BURN, -0.6, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, ring);
        set(p, Attributes.ATTACK_SPEED, RING_SPEED, 0.1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, ring);
        set(p, Attributes.OXYGEN_BONUS, CAPE_AIR, 1.0, AttributeModifier.Operation.ADD_VALUE, cape);
        set(p, Attributes.WATER_MOVEMENT_EFFICIENCY, CAPE_SWIM, 0.1, AttributeModifier.Operation.ADD_VALUE, cape);
        set(p, Attributes.FALL_DAMAGE_MULTIPLIER, BELT_FALL, -0.3, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, belt);
        set(p, Attributes.MOVEMENT_SPEED, BELT_SPEED, 0.1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, belt);
    }

    /** 필방의 부리 반지: 불 피해 -60%. 산군의 노기: 받는 피해 -2. (냉기 -60% 망토는 {@link CraftEvents#coldReduction}.) */
    public static void onDamage(LivingDamageEvent.Pre event) {
        LivingEntity e = event.getEntity();
        if (com.example.animalfolklore.gear.ElementCycle.of(event.getSource()) == com.example.animalfolklore.gear.ElementCycle.Element.FIRE && wearsRing(e)) event.setNewDamage(event.getNewDamage() * 0.4f);
        if (e.hasEffect(GuardianLineRegistry.LUWU_FURY)) event.setNewDamage(Math.max(0.0f, event.getNewDamage() - 2.0f));
    }

    // ---- 근접 무기 ----
    private record Slash(ServerLevel level, Player attacker, LivingEntity victim, float damage, long at) {}

    private static final List<Slash> SLASHES = new ArrayList<>();

    private static boolean melee(DamageSource src, Player p) {
        return src.getDirectEntity() == p && src.is(DamageTypes.PLAYER_ATTACK);
    }

    public static void onDamaged(LivingDamageEvent.Post event) {
        DamageSource src = event.getSource();
        LivingEntity victim = event.getEntity();
        if (event.getNewDamage() <= 0.0f || !(src.getEntity() instanceof Player p) || victim == p || !melee(src, p)
                || !(p.level() instanceof ServerLevel level)) return;
        ItemStack hand = p.getMainHandItem();
        if (hand.is(GuardianLineRegistry.HELLFIRE_SPEAR.get())) {
            victim.igniteForSeconds(5.0f);
            level.sendParticles(ParticleTypes.FLAME, victim.getX(), victim.getY(0.6), victim.getZ(), 10, 0.25, 0.35, 0.25, 0.03);
        } else if (hand.is(GuardianLineRegistry.BLACK_SILK_WHIP.get())) {
            victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0), p);
            victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 0), p);
            level.sendParticles(ParticleTypes.SQUID_INK, victim.getX(), victim.getY(0.8), victim.getZ(), 6, 0.2, 0.2, 0.2, 0.02);
        } else if (hand.is(GuardianLineRegistry.AMAROK_CLAW_GLOVES.get())) {
            BleedingEffect.apply(victim, 60, p);
            SLASHES.add(new Slash(level, p, victim, (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE) * SLASH_RATIO, level.getGameTime() + 4));
        } else if (hand.is(GuardianLineRegistry.LUWU_CLAW_AXE.get())) {
            if (p.getRandom().nextFloat() < 0.25f) BleedingEffect.apply(victim, 100, p);
        }
    }

    /** 창을 휘두르면 불꽃 튀는 소리, 부채로 적을 직접 치면 근접 대신 불꽃을 날린다. */
    public static void onAttack(AttackEntityEvent event) {
        Player p = event.getEntity();
        ItemStack hand = p.getMainHandItem();
        if (hand.is(GuardianLineRegistry.BIFANG_FAN.get())) {
            event.setCanceled(true);
            if (p instanceof ServerPlayer sp) {
                sp.swing(InteractionHand.MAIN_HAND, true);
                fanShot(sp);
            }
        } else if (hand.is(GuardianLineRegistry.HELLFIRE_SPEAR.get()) && p instanceof ServerPlayer sp) {
            spearCrackle(sp);
        }
    }

    public static boolean holdsFan(Player p) {
        return p.getMainHandItem().is(GuardianLineRegistry.BIFANG_FAN.get());
    }

    public static boolean holdsSpear(Player p) {
        return p.getMainHandItem().is(GuardianLineRegistry.HELLFIRE_SPEAR.get());
    }

    /** 지옥불꽃 창: 창끝에서 불꽃이 튀는 소리 (허공에 휘둘러도). */
    public static void spearCrackle(ServerPlayer p) {
        ServerLevel level = (ServerLevel) p.level();
        Vec3 tip = p.getEyePosition().add(p.getLookAngle().scale(2.2)).add(0, -0.3, 0);
        level.playSound(null, tip.x, tip.y, tip.z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.45f, 1.5f + p.getRandom().nextFloat() * 0.3f);
        level.sendParticles(ParticleTypes.FLAME, tip.x, tip.y, tip.z, 5, 0.12, 0.12, 0.12, 0.04);
        level.sendParticles(ParticleTypes.LAVA, tip.x, tip.y, tip.z, 1, 0.05, 0.05, 0.05, 0.0);
    }

    /** 부채 좌클릭: 바라보는 쪽으로 불꽃 (16칸을 날면 사라진다). 공격 쿨다운이 다 차야 나간다. */
    public static void fanShot(ServerPlayer p) {
        if (!holdsFan(p) || p.getAttackStrengthScale(0.5f) < 0.9f) return;
        p.resetAttackStrengthTicker();
        ServerLevel level = (ServerLevel) p.level();
        Vec3 dir = p.getLookAngle();
        Vec3 from = p.getEyePosition().add(dir.scale(0.8)).add(0, -0.15, 0);
        level.addFreshEntity(new FanFireball(level, p, dir, from));
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.7f, 1.3f);
        p.getMainHandItem().hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
    }

    // ---- 부채 우클릭: 불꽃 소용돌이 ----
    private static final class Vortex {
        final ServerLevel level;
        final ServerPlayer owner;
        final Vec3 step;
        Vec3 pos;
        int age;
        boolean stopped;
        final Map<Integer, Long> lastHit = new HashMap<>();

        Vortex(ServerLevel level, ServerPlayer owner, Vec3 pos, Vec3 step) {
            this.level = level;
            this.owner = owner;
            this.pos = pos;
            this.step = step;
        }
    }

    private static final List<Vortex> VORTICES = new ArrayList<>();

    public static void vortex(ServerLevel level, ServerPlayer p, ItemStack stack, InteractionHand hand) {
        Vec3 flat = new Vec3(p.getLookAngle().x, 0, p.getLookAngle().z);
        if (flat.lengthSqr() < 1.0e-4) flat = Vec3.directionFromRotation(0, p.getYRot());
        flat = flat.normalize();
        VORTICES.add(new Vortex(level, p, p.position().add(flat.scale(1.2)), flat.scale(VORTEX_TRAVEL / VORTEX_MOVE)));
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.0f, 0.6f);
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.8f, 0.7f);
        stack.hurtAndBreak(2, p, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
    }

    private static DamageSource vortexDamage(ServerLevel level, Player p) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(GuardianLineRegistry.FAN_VORTEX), p);
    }

    private static DamageSource slashDamage(ServerLevel level, Player p) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(GuardianLineRegistry.CLAW_SLASH), p);
    }

    private static void tickVortex(Vortex v) {
        v.age++;
        if (v.age <= VORTEX_MOVE && !v.stopped) {
            Vec3 next = v.pos.add(v.step);
            BlockPos at = BlockPos.containing(next.x, next.y + 0.5, next.z);
            if (v.level.getBlockState(at).isCollisionShapeFullBlock(v.level, at)) {
                v.stopped = true;                                     // 벽에 닿으면 그 자리에 멈춘다
            } else {
                BlockPos below = BlockPos.containing(next.x, next.y - 0.1, next.z);
                if (v.level.getBlockState(below).isAir() && v.level.getBlockState(below.below()).isCollisionShapeFullBlock(v.level, below.below())) {
                    next = next.add(0, -1, 0);                       // 한 칸 내리막은 따라 내려간다
                }
                v.pos = next;
            }
        }
        // 불꽃 기둥이 휘감아 돈다
        for (int i = 0; i < 4; i++) {
            float a = v.age * 0.55f + i * Mth.HALF_PI;
            double h = (v.age * 0.12 + i * 0.6) % 2.4;
            double r = 0.35 + h * 0.4;
            v.level.sendParticles(ParticleTypes.FLAME, v.pos.x + Mth.cos(a) * r, v.pos.y + h, v.pos.z + Mth.sin(a) * r, 1, 0.0, 0.05, 0.0, 0.01);
        }
        if (v.age % 4 == 0) v.level.sendParticles(ParticleTypes.LARGE_SMOKE, v.pos.x, v.pos.y + 1.2, v.pos.z, 1, 0.3, 0.4, 0.3, 0.01);
        if (v.age % 10 == 0) v.level.playSound(null, v.pos.x, v.pos.y, v.pos.z, SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 0.9f, 0.8f);
        long now = v.level.getGameTime();
        AABB box = new AABB(v.pos.x - VORTEX_RADIUS, v.pos.y - 0.2, v.pos.z - VORTEX_RADIUS, v.pos.x + VORTEX_RADIUS, v.pos.y + 2.4, v.pos.z + VORTEX_RADIUS);
        for (Entity e : v.level.getEntities(v.owner, box, e -> SkyEvents.foe(e, v.owner))) {
            Long last = v.lastHit.get(e.getId());
            if (last != null && now - last < 20) continue;
            v.lastHit.put(e.getId(), now);
            e.hurtServer(v.level, vortexDamage(v.level, v.owner), VORTEX_DAMAGE);
            e.igniteForSeconds(4.0f);
        }
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        if (!VORTICES.isEmpty()) {
            Iterator<Vortex> it = VORTICES.iterator();
            while (it.hasNext()) {
                Vortex v = it.next();
                if (v.owner.isRemoved() || v.age >= VORTEX_MOVE + VORTEX_STAY) {
                    it.remove();
                    continue;
                }
                tickVortex(v);
            }
        }
        if (!SLASHES.isEmpty()) {
            Iterator<Slash> it = SLASHES.iterator();
            while (it.hasNext()) {
                Slash s = it.next();
                if (s.level().getGameTime() < s.at()) continue;
                it.remove();
                if (!s.victim().isAlive() || s.attacker().isRemoved() || s.victim().distanceTo(s.attacker()) > 6.0) continue;
                // 두 번째 벰: 무적 시간을 무시하고 공격력의 60%, 다시 출혈
                s.victim().hurtServer(s.level(), slashDamage(s.level(), s.attacker()), s.damage());
                BleedingEffect.apply(s.victim(), 60, s.attacker());
                s.level().sendParticles(ParticleTypes.SWEEP_ATTACK, s.victim().getX(), s.victim().getY(0.6), s.victim().getZ(), 1, 0.0, 0.0, 0.0, 0.0);
                s.level().playSound(null, s.victim().getX(), s.victim().getY(), s.victim().getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.6f, 1.4f);
            }
        }
    }
}
