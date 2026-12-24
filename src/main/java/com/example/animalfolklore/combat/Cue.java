package com.example.animalfolklore.combat;

import com.example.animalfolklore.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * 공격 예고와 충격 (사용자 요청 2026-12-24: 보스 패턴이 잘 보이게).
 * <ul>
 *   <li>예고: {@link #circle}·{@link #ring}·{@link #cone}·{@link #line} — 닿을 자리를 땅에 그리고 time 틱 동안 차오른다. 색은 속성.</li>
 *   <li>충격: {@link #impact} — 내리친 순간 퍼지는 고리, 튀어 오르는 흙, 화면 흔들림.</li>
 *   <li>미루기: {@link #after} — 준비 동작이 없던 공격에 준비 시간을 준다. 그동안 몹은 제자리에 선다.</li>
 * </ul>
 */
public final class Cue {
    private Cue() {}

    public static final int DANGER = 0xFF3A2A, FIRE = 0xFF7A1A, WATER = 0x46A8FF, WIND = 0xFFF25A, GALE = 0x9CFFC8, METAL = 0xFF5A48, GOLD = 0xFFC93A,
            POISON = 0x86E84A, DARK = 0xA45CFF, EARTH = 0xD8A060, SAFE = 0x4AFF7A;

    public static final DeferredHolder<EntityType<?>, EntityType<AttackMark>> MARK = ModEntities.ENTITY_TYPES.registerEntityType("attack_mark", AttackMark::new, MobCategory.MISC,
            b -> b.sized(0.1f, 0.1f).fireImmune().noSummon().clientTrackingRange(8).updateInterval(1));
    public static final DeferredHolder<EntityType<?>, EntityType<QuietBolt>> QUIET_BOLT = ModEntities.ENTITY_TYPES.registerEntityType("quiet_bolt", QuietBolt::new, MobCategory.MISC,
            b -> b.sized(0.0f, 0.0f).fireImmune().noSummon().clientTrackingRange(8).updateInterval(20));

    public static void init() {
        NeoForge.EVENT_BUS.addListener(Cue::onTick);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> LATER.clear());
    }

    // ------------------------------------------------------------------ 예고

    private static @org.jspecify.annotations.Nullable AttackMark add(ServerLevel level, Entity owner, int follow, Vec3 at, float yaw, int shape, double a, double b, int time, int hold, int color, float shake) {
        AttackMark m = MARK.get().create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        if (m == null) return null;
        m.set(shape, (float) a, (float) b, time, color, shake).owner(owner, follow, hold);
        m.snapTo(at.x, at.y, at.z, Mth.wrapDegrees(yaw), 0.0f);
        level.addFreshEntity(m);
        if (owner instanceof Mob mob && time >= 6 && shape != AttackMark.WAVE && shape != AttackMark.POOL) {   // 그림에 맞는 준비 자세
            BossPosePayload.send(mob, shape == AttackMark.LINE ? BossPosePayload.CHARGE : shape == AttackMark.CONE ? BossPosePayload.BREATH
                    : follow == 1 || at.distanceToSqr(owner.position()) < 4.0 ? BossPosePayload.SLAM : BossPosePayload.CAST, time);
        }
        return m;
    }

    /** 준비 자세를 직접 고른다 (예고를 그린 다음에 부른다). kind 는 {@link BossPosePayload}. */
    public static void pose(Mob mob, int kind, int time) {
        BossPosePayload.send(mob, kind, time);
    }

    /** 그 자리의 원. */
    public static @org.jspecify.annotations.Nullable AttackMark circle(ServerLevel level, Entity owner, Vec3 at, double radius, int time, int color) {
        return add(level, owner, 0, at, 0.0f, AttackMark.CIRCLE, radius, 0.0, time, 0, color, 0.0f);
    }

    /** 몹(또는 노리는 상대)을 따라다니는 원. */
    public static void circle(ServerLevel level, Entity owner, double radius, int time, int color) {
        add(level, owner, 1, owner.position(), owner.getYRot(), AttackMark.CIRCLE, radius, 0.0, time, 0, color, 0.0f);
    }

    /** 고리: 안쪽 inner 는 안전. */
    public static void ring(ServerLevel level, Entity owner, Vec3 at, double inner, double outer, int time, int color) {
        add(level, owner, 0, at, 0.0f, AttackMark.RING, outer, inner, time, 0, color, 0.0f);
    }

    /** 머무는 자리: 독 늪, 안전한 원. */
    public static @org.jspecify.annotations.Nullable AttackMark pool(ServerLevel level, Entity owner, Vec3 at, double radius, int time, int color) {
        return add(level, owner, 0, at, 0.0f, AttackMark.POOL, radius, 0.0, time, 0, color, 0.0f);
    }

    /** 몹을 따라다니는 자리: 둘레에 두른 기운. */
    public static void pool(ServerLevel level, Entity owner, double radius, int time, int color) {
        add(level, owner, 1, owner.position(), owner.getYRot(), AttackMark.POOL, radius, 0.0, time, 0, color, 0.0f);
    }

    /** 몹이 보는 쪽 부채꼴 (몹이 돌면 따라 돈다). half = 반쪽 각도(도). hold = 다 찬 뒤 뿜는 동안. y = 깔릴 높이. */
    public static void cone(ServerLevel level, Entity owner, double y, double length, double half, int time, int hold, int color) {
        add(level, owner, 2, new Vec3(owner.getX(), y, owner.getZ()), owner.getYRot(), AttackMark.CONE, length, half, time, hold, color, 0.0f);
    }

    /** 정해진 방향의 부채꼴. */
    public static void cone(ServerLevel level, Entity owner, Vec3 at, Vec3 dir, double length, double half, int time, int color) {
        add(level, owner, 0, at, yaw(dir), AttackMark.CONE, length, half, time, 0, color, 0.0f);
    }

    /** 몹이 보는 쪽 직선 (돌진·숨결; 몹이 돌면 따라 돈다). */
    public static void line(ServerLevel level, Entity owner, double y, double length, double width, int time, int hold, int color) {
        add(level, owner, 2, new Vec3(owner.getX(), y, owner.getZ()), owner.getYRot(), AttackMark.LINE, length, width, time, hold, color, 0.0f);
    }

    /** 정해진 방향의 직선. */
    public static void line(ServerLevel level, Entity owner, Vec3 at, Vec3 dir, double length, double width, int time, int color) {
        add(level, owner, 0, at, yaw(dir), AttackMark.LINE, length, width, time, 0, color, 0.0f);
    }

    /** 그 직선(가로만 본다) 안에 있는가. */
    public static boolean inLine(Entity e, Vec3 at, Vec3 dir, double length, double width) {
        Vec3 d = dir.multiply(1, 0, 1).normalize(), rel = e.position().subtract(at).multiply(1, 0, 1);
        double along = rel.dot(d);
        return along > -1.0 && along < length + 0.5 && rel.subtract(d.scale(along)).length() < (width + e.getBbWidth()) * 0.5;
    }

    /** 그 원(가로만 본다) 안에 있는가. */
    public static boolean inCircle(Entity e, Vec3 at, double radius) {
        return Math.hypot(e.getX() - at.x, e.getZ() - at.z) <= radius + e.getBbWidth() * 0.5 && Math.abs(e.getY() - at.y) < 5.0;
    }

    private static float yaw(Vec3 d) {
        return (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0f;
    }

    /** 준비 소리: 크고 위험한 기술일수록 낮고 크게. */
    public static void warn(ServerLevel level, Entity owner, boolean big) {
        level.playSound(null, owner.getX(), owner.getY(), owner.getZ(), big ? SoundEvents.WARDEN_SONIC_CHARGE : SoundEvents.TRIDENT_RIPTIDE_1.value(), SoundSource.HOSTILE,
                big ? 3.0f : 1.2f, big ? 0.8f : 0.6f);
    }

    // ------------------------------------------------------------------ 충격

    /** 내리친 자리에서 충격파가 퍼지고 땅이 튀고 화면이 흔들린다. power 1 = 보통, 2 = 큰 기술. */
    public static void impact(ServerLevel level, Entity owner, Vec3 at, double radius, float power, int color) {
        add(level, owner, 0, at, 0.0f, AttackMark.WAVE, radius * 1.15, Math.max(0.5, radius * 0.15), 9, 0, color, power);
        BlockState ground = level.getBlockState(BlockPos.containing(at.x, at.y - 0.5, at.z));
        if (ground.isAir() || !ground.getFluidState().isEmpty()) return;
        BlockParticleOption dirt = new BlockParticleOption(ParticleTypes.BLOCK, ground);
        int n = (int) Mth.clamp(radius * 5.0, 10.0, 48.0);
        for (int i = 0; i < n; i++) {
            double a = i * Math.PI * 2.0 / n, r = radius * (0.55 + 0.4 * level.getRandom().nextDouble());
            level.sendParticles(dirt, at.x + Math.cos(a) * r, at.y + 0.2, at.z + Math.sin(a) * r, 4, 0.2, 0.3, 0.2, 0.25);
        }
    }

    /** 바닥을 따라 퍼져 나가는 물결 (from → to 를 time 틱에). */
    public static void wave(ServerLevel level, Entity owner, Vec3 at, double from, double to, int time, int color, float power) {
        add(level, owner, 0, at, 0.0f, AttackMark.WAVE, to, from, time, 0, color, power);
    }

    /** 조용한 번개 줄기. */
    public static void bolt(ServerLevel level, Vec3 at) {
        QuietBolt b = QUIET_BOLT.get().create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        if (b == null) return;
        b.snapTo(at.x, at.y, at.z);
        level.addFreshEntity(b);
    }

    // ------------------------------------------------------------------ 미루기

    private record Later(Mob mob, ServerLevel level, boolean hold, Vec3 at, int[] left, Runnable run) {}

    private static final List<Later> LATER = new ArrayList<>();

    /** time 틱 뒤에 run 을 부른다. 몹이 죽으면 취소. hold 면 그동안 제자리에 선다. */
    public static void after(ServerLevel level, Mob mob, int time, boolean hold, Runnable run) {
        LATER.add(new Later(mob, level, hold, mob.position(), new int[] {Math.max(1, time)}, run));
    }

    /** 준비 동작 중인가 (다른 기술을 시작하지 않게). */
    public static boolean busy(Mob mob) {
        for (Later l : LATER) if (l.mob() == mob && l.hold()) return true;
        return false;
    }

    private static void onTick(ServerTickEvent.Post event) {
        if (LATER.isEmpty()) return;
        List<Later> due = new ArrayList<>();
        LATER.removeIf(l -> {
            if (!l.mob().isAlive() || l.mob().isRemoved() || l.mob().level() != l.level()) return true;
            if (l.hold()) {
                l.mob().getNavigation().stop();
                Vec3 v = l.mob().getDeltaMovement();
                l.mob().setDeltaMovement(v.x * 0.2, Math.min(v.y, 0.0), v.z * 0.2);
            }
            if (--l.left()[0] > 0) return false;
            due.add(l);
            return true;
        });
        for (Later l : due) l.run().run();
    }
}
