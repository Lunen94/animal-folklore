package com.example.animalfolklore.gear;

import java.util.List;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;

/**
 * 청룡 지팡이 (사용자 설계 2026-12-11, 완전 원거리):
 * 1. 좌클릭: 바라보는 곳(최대 36칸, 맞은 적 또는 블록)에 낙뢰. 둘레 2.5칸 피해. 지팡이로 직접 때리지 않는다.
 * 2. 우클릭(누르고 있기, 최대 3초): 용머리 입의 여의주에서 바라보는 방향으로 청룡의 브레스 (AzureStaffItem).
 */
public final class AzureStaff {
    private AzureStaff() {}

    public static final double STRIKE_RANGE = 36.0;
    public static final double STRIKE_RADIUS = 2.5;
    public static final float STRIKE_DAMAGE = 12.0f;
    public static final double BREATH_RANGE = 14.0;
    public static final float BREATH_DAMAGE = 6.0f;   // 0.5초마다
    public static final int BREATH_TICKS = 60, BREATH_INTERVAL = 10, BREATH_COOLDOWN = 240;
    public static final int DUST_BLUE = 0x2F6CFF, DUST_CYAN = 0x5FE8FF;

    public static boolean holds(Player p) {
        return p.getMainHandItem().is(BeastGear.AZURE_DRAGON_STAFF.get());
    }

    /** 나·내 펫은 맞지 않는다. */
    static boolean foe(Entity e, Player p) {
        return e instanceof LivingEntity && e.isAlive() && e != p && !e.isSpectator()
                && !(e instanceof TamableAnimal t && t.getOwner() == p);
    }

    /** 용머리 입(여의주) 근처. */
    static Vec3 mouth(Player p) {
        Vec3 look = p.getLookAngle();
        Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize();
        return p.getEyePosition().add(look.scale(0.9)).add(right.scale(0.35)).add(0, -0.1, 0);
    }

    /** 시선을 따라 가장 가까운 적 (없으면 null). to 까지. */
    static Entity firstFoe(ServerPlayer p, Vec3 from, Vec3 to, double inflate) {
        Entity best = null;
        double bestD = Double.MAX_VALUE;
        for (Entity e : p.level().getEntities(p, new AABB(from, to).inflate(1.0), e -> foe(e, p))) {
            var hit = e.getBoundingBox().inflate(inflate).clip(from, to);
            if (hit.isPresent()) {
                double d = from.distanceToSqr(hit.get());
                if (d < bestD) { bestD = d; best = e; }
            }
        }
        return best;
    }

    /** 좌클릭 한 번 (허공·적 모두). 공격 쿨다운이 덜 찼으면 약하게, 너무 덜 찼으면 치지 않는다. */
    public static void swing(ServerPlayer p, Entity aimed) {
        if (!holds(p)) return;
        float power = p.getAttackStrengthScale(0.5f);
        if (power < 0.3f) return;
        p.resetAttackStrengthTicker();
        ServerLevel level = (ServerLevel) p.level();
        Vec3 eye = p.getEyePosition();
        Vec3 end = eye.add(p.getLookAngle().scale(STRIKE_RANGE));
        var block = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (block.getType() != HitResult.Type.MISS) end = block.getLocation();
        Entity target = aimed != null ? aimed : firstFoe(p, eye, end, 0.3);
        Vec3 at = target != null ? target.position() : end;
        strike(level, p, at, STRIKE_DAMAGE * (0.2f + 0.8f * power * power));
        Vec3 m = mouth(p);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, m.x, m.y, m.z, 10, 0.15, 0.15, 0.15, 0.2);
        p.getMainHandItem().hurtAndBreak(1, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
    }

    /** at 에서 번개가 터진다 (마크 낙뢰는 안 떨어뜨림 — 큰 천둥소리·불 없음): 둘레 피해 + 가운데서 사방으로 갈라져 뻗는 번개 터짐. */
    static void strike(ServerLevel level, ServerPlayer p, Vec3 at, float damage) {
        List<Entity> hit = level.getEntities(p, new AABB(at, at).inflate(STRIKE_RADIUS, STRIKE_RADIUS + 1.0, STRIKE_RADIUS), e -> foe(e, p));
        for (Entity e : hit) {
            if (e.position().distanceTo(at) > STRIKE_RADIUS + 0.5 + e.getBbWidth() / 2) continue;
            e.hurtServer(level, DamageRules.source(level, DamageRules.AZURE_LIGHTNING, p, p), damage + (e instanceof net.minecraft.world.entity.LivingEntity le ? DamageRules.enchantBonus(level, p.getMainHandItem(), le) : 0.0f) * damage / STRIKE_DAMAGE);
        }
        burst(level, at.add(0, 0.7, 0), p.getRandom());
        level.playSound(null, at.x, at.y, at.z, com.example.animalfolklore.registry.ModSounds.AZURE_STAFF_ZAP.get(), SoundSource.PLAYERS, 0.8f, 0.92f + p.getRandom().nextFloat() * 0.16f);
    }

    /** 가운데 눈부신 구슬에서 사방으로 갈라지는 번개 가지 (참고 그림처럼). */
    static void burst(ServerLevel level, Vec3 c, net.minecraft.util.RandomSource rnd) {
        level.sendParticles(ParticleTypes.END_ROD, c.x, c.y, c.z, 14, 0.12, 0.12, 0.12, 0.12);
        level.sendParticles(new DustParticleOptions(0xFFFFFF, 2.6f), c.x, c.y, c.z, 6, 0.1, 0.1, 0.1, 0.0);
        level.sendParticles(new DustParticleOptions(DUST_CYAN, 2.2f), c.x, c.y, c.z, 10, 0.3, 0.3, 0.3, 0.0);
        int branches = 13;
        for (int i = 0; i < branches; i++) {
            double yaw = (i + rnd.nextDouble() * 0.6) / branches * Math.PI * 2;
            double pitch = (rnd.nextDouble() - 0.35) * 0.9;            // 위로 살짝 치우침
            Vec3 pos = c;
            Vec3 dir = new Vec3(Math.cos(yaw) * Math.cos(pitch), Math.sin(pitch), Math.sin(yaw) * Math.cos(pitch));
            int segs = 4 + rnd.nextInt(4);
            for (int s = 0; s < segs; s++) {
                dir = dir.add((rnd.nextDouble() - 0.5) * 0.9, (rnd.nextDouble() - 0.5) * 0.7, (rnd.nextDouble() - 0.5) * 0.9).normalize();
                double len = 0.35 + rnd.nextDouble() * 0.3;
                for (int k = 1; k <= 2; k++) {                          // 한 마디를 두 점으로 이어 그림
                    Vec3 q = pos.add(dir.scale(len * k / 2.0));
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, q.x, q.y, q.z, 1, 0.02, 0.02, 0.02, 0.0);
                }
                pos = pos.add(dir.scale(len));
                if (s == 2 && rnd.nextInt(2) == 0) {                    // 잔가지
                    Vec3 fd = dir.add((rnd.nextDouble() - 0.5) * 1.6, (rnd.nextDouble() - 0.5) * 1.0, (rnd.nextDouble() - 0.5) * 1.6).normalize();
                    for (int f = 1; f <= 3; f++) {
                        Vec3 q = pos.add(fd.scale(0.3 * f));
                        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, q.x, q.y, q.z, 1, 0.03, 0.03, 0.03, 0.0);
                    }
                }
                if (s == segs - 1) level.sendParticles(new DustParticleOptions(DUST_BLUE, 1.2f), pos.x, pos.y, pos.z, 1, 0.05, 0.05, 0.05, 0.0);
            }
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 30, 1.4, 0.6, 1.4, 0.5);
    }

    /** 적을 직접 때리면: 근접 피해 대신 그 적에게 낙뢰. */
    public static void onAttack(AttackEntityEvent event) {
        Player p = event.getEntity();
        if (!holds(p)) return;
        event.setCanceled(true);
        if (p instanceof ServerPlayer sp) {
            sp.swing(InteractionHand.MAIN_HAND, true);
            swing(sp, foe(event.getTarget(), p) ? event.getTarget() : null);
        }
    }

    /** 브레스 한 틱: 입에서 바라보는 방향으로 (블록에서 멈춤). pulse 면 닿는 적에게 피해. */
    static void breath(ServerPlayer p, int used, boolean pulse) {
        ServerLevel level = (ServerLevel) p.level();
        Vec3 from = mouth(p);
        Vec3 dir = p.getLookAngle();
        Vec3 to = from.add(dir.scale(BREATH_RANGE));
        var block = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (block.getType() != HitResult.Type.MISS) to = block.getLocation();
        double len = from.distanceTo(to);
        var rnd = p.getRandom();
        for (double d = 0.6; d < len; d += 0.7) {
            Vec3 q = from.add(dir.scale(d));
            double spread = 0.08 + d * 0.06;   // 멀수록 퍼진다
            level.sendParticles(new DustParticleOptions(rnd.nextBoolean() ? DUST_BLUE : DUST_CYAN, 1.6f), q.x, q.y, q.z, 2, spread, spread, spread, 0.0);
            if (rnd.nextInt(3) == 0) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, q.x, q.y, q.z, 1, spread, spread, spread, 0.1);
        }
        if (used % 6 == 0) level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BREEZE_SHOOT, SoundSource.PLAYERS, 0.7f, 0.6f);
        if (!pulse) return;
        for (Entity e : level.getEntities(p, new AABB(from, to).inflate(1.5), e -> foe(e, p))) {
            double r = 0.6 + Math.min(1.0, from.distanceTo(e.position()) * 0.06);
            if (e.getBoundingBox().inflate(r).clip(from, to).isPresent() || e.getBoundingBox().inflate(r).contains(from)) {
                e.hurtServer(level, DamageRules.source(level, DamageRules.AZURE_LIGHTNING, p, p), BREATH_DAMAGE);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getY() + e.getBbHeight() * 0.6, e.getZ(), 8, 0.3, 0.4, 0.3, 0.2);
            }
        }
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.12f, 2.0f);
    }
}
