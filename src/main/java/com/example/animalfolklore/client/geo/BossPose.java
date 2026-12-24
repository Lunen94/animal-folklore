package com.example.animalfolklore.client.geo;

import com.example.animalfolklore.combat.BossPosePayload;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * 보스가 지금 준비하는 기술의 자세. k = 준비가 찬 정도(0→1, 내지르면 다시 0), r = 내지른 뒤 지난 정도(0→1).
 * 서버가 예고를 그릴 때 {@link BossPosePayload} 로 알린다. 상태 번호만 있는 보스의 "그 상태가 된 뒤 지난 시간"과 휘두른 횟수도 여기서 센다.
 */
public record BossPose(int kind, float k, float r) {
    public static final BossPose NONE = new BossPose(0, 0.0f, 0.0f);
    private static final float RELEASE = 9.0f;

    private static final class Clock {
        int kind, wind, mode = Integer.MIN_VALUE, swings;
        double start, modeStart;
        float lastSwing;
    }

    private static final Map<Entity, Clock> CLOCKS = new WeakHashMap<>();

    private static Clock clock(Entity e) {
        return CLOCKS.computeIfAbsent(e, x -> new Clock());
    }

    public static void receive(BossPosePayload p) {
        var level = Minecraft.getInstance().level;
        Entity e = level == null ? null : level.getEntity(p.entity());
        if (e == null) return;
        Clock c = clock(e);
        c.kind = p.kind();
        c.wind = Math.max(1, p.wind());
        c.start = e.tickCount;
    }

    public static BossPose of(Entity e, float partial) {
        Clock c = CLOCKS.get(e);
        if (c == null || c.kind == 0) return NONE;
        float age = (float) (e.tickCount + partial - c.start);
        if (age > c.wind + RELEASE || age < 0) {
            c.kind = 0;
            return NONE;
        }
        float r = Mth.clamp((age - c.wind) / RELEASE, 0.0f, 1.0f);
        return new BossPose(c.kind, ease(age / Math.min(c.wind, 14.0f)) * (1.0f - ease(r)), r);
    }

    /** 이 상태가 된 뒤 지난 시간 (틱). */
    public static float age(Entity e, int mode, float partial) {
        Clock c = clock(e);
        if (c.mode != mode) {
            c.modeStart = c.mode == Integer.MIN_VALUE ? e.tickCount - 100 : e.tickCount;
            c.mode = mode;
        }
        return Math.max(0.0f, (float) (e.tickCount + partial - c.modeStart));
    }

    /** 이번 휘두르기가 왼쪽 차례인가 (번갈아). */
    public static boolean left(LivingEntity e, float partial) {
        Clock c = clock(e);
        float a = e.getAttackAnim(partial);
        if (a > 0 && a < c.lastSwing - 0.2f || a > 0 && c.lastSwing == 0) c.swings++;
        c.lastSwing = a;
        return c.swings % 2 == 0;
    }

    public boolean is(int kind) {
        return this.kind == kind;
    }

    /** 내지르는 순간의 힘 (0→1→0). */
    public float hit() {
        return this.r <= 0 ? 0.0f : Mth.sin(Mth.sqrt(this.r) * Mth.PI);
    }

    public static float ease(float x) {
        x = Mth.clamp(x, 0.0f, 1.0f);
        return x * x * (3.0f - 2.0f * x);
    }
}
