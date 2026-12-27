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
