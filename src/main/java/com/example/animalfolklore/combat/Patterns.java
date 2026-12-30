package com.example.animalfolklore.combat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 특수공격 3종 공용 기준 (특수공격_설계안.xlsx).
 * 약패턴: 기본 공격력의 절반, 쿨타임마다. 큰 패턴: 기본 공격력 1.2~1.7배, 최소 쿨타임 + 약패턴 n회 뒤.
 * 발악: {@link Desperation}.
 */
public final class Patterns {
    private Patterns() {}

    /** 몹의 기본 공격력(속성값). 없으면 0. */
    public static float base(Mob m) {
        var a = m.getAttribute(Attributes.ATTACK_DAMAGE);
        return a == null ? 0f : (float) a.getBaseValue();
    }

    /** 약패턴 피해: 기본 공격력의 절반 (최소 2). */
    public static float weak(Mob m) {
        return Math.max(2f, base(m) * 0.5f);
    }

    /** 큰 패턴 피해: 기본 공격력 × 배율(1.2~1.7). */
    public static float big(Mob m, float mult) {
        return base(m) * mult;
    }

    /** 시험용: 켜면 높이 제한을 끈다 (예전 동작과 비교). */
    public static boolean uncapped;

    /**
     * 나는 몹이 상대 위를 맴돌 때 높이를 재는 기준 자리. 상대가 플레이어면 그 자리 그대로.
     * 나는 동료(용마 우투리 등)면 사람이 선 높이(또는 땅) + 3칸까지만 친다: 서로 위로 따라 올라가며 하늘 끝까지 가던 것을 막는다 (2026-12-30).
     */
    public static net.minecraft.world.phys.Vec3 flyBase(Mob self, LivingEntity t) {
        net.minecraft.world.phys.Vec3 p = t.position();
        if (uncapped || t instanceof net.minecraft.world.entity.player.Player) return p;
        int ground = t.level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, t.getBlockX(), t.getBlockZ());
        var player = t.level().getNearestPlayer(self, 96.0);   // 관전자는 빼고 찾는다
        if (player == null && ground <= t.level().getMinY()) return p;   // 허공 위
        double floor = player == null ? ground : Math.max(player.getY(), ground);
        return new net.minecraft.world.phys.Vec3(p.x, Math.min(p.y, floor + 3.0), p.z);
    }

    /** 기술을 쓴 뒤 다시 오를 자리: up 만큼 오르되, 맴도는 높이(기준 + orbit)보다 위로는 가지 않는다. 이미 더 높으면 그 높이로 내려온다. */
    public static net.minecraft.world.phys.Vec3 climbTo(Mob self, LivingEntity t, net.minecraft.world.phys.Vec3 up, double orbit) {
        if (uncapped) return up;
        return new net.minecraft.world.phys.Vec3(up.x, Math.min(up.y, flyBase(self, t).y + orbit), up.z);
    }

    /** 약패턴 피해를 준다. */
    public static boolean hitWeak(ServerLevel level, Mob m, LivingEntity t) {
        return t.hurtServer(level, m.damageSources().mobAttack(m), weak(m));
    }

    public static boolean hitBig(ServerLevel level, Mob m, LivingEntity t, float mult) {
        return t.hurtServer(level, m.damageSources().mobAttack(m), big(m, mult));
    }

    /** 속성으로 들어가는 큰 패턴. */
    public static boolean hitBig(ServerLevel level, Mob m, LivingEntity t, float mult, BossElement element) {
        return t.hurtServer(level, element.by(level, m), big(m, mult));
    }

    /** 초 → 틱 */
    public static int sec(double s) {
        return (int) Math.round(s * 20);
    }

    /**
     * 큰 패턴 문: 최소 쿨타임이 지나고 약패턴을 need 번 쓴 뒤 열린다.
     * 약패턴을 쓸 때마다 {@link #weakUsed()}, 큰 패턴을 쓰면 {@link #bigUsed(int)}.
     */
    public static final class BigGate {
        private final int minTicks, need;
        private int weak, readyAt;

        public BigGate(double minSeconds, int needWeak) {
            this.minTicks = sec(minSeconds);
            this.need = needWeak;
            this.readyAt = this.minTicks;
        }

        public void weakUsed() {
            this.weak++;
        }

        public boolean ready(int tickCount) {
            return this.weak >= this.need && tickCount >= this.readyAt;
        }

        public void bigUsed(int tickCount) {
            this.weak = 0;
            this.readyAt = tickCount + this.minTicks;
        }

        /** 쿨타임 초기화 (예: 화서 대화재가 불꽃몸을 초기화) */
        public void reset() {
            this.weak = this.need;
            this.readyAt = 0;
        }
    }
}
