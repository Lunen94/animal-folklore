package com.example.animalfolklore.ship;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/**
 * 바다 바람: 세계마다 정해진 쪽에서 불기 시작해 마크 하루에 약 1/3 바퀴씩 천천히 돈다.
 * 돛으로 받는 힘: 뒤바람 100%, 옆바람 약 77%, 맞바람 55%.
 */
public final class Wind {
    private Wind() {}

    /** 바람이 불어 가는 쪽 (수평 단위 벡터). */
    public static Vec3 direction(ServerLevel level) {
        double a = (level.getDayTime() / 24000.0) * Math.PI * 2 * 0.37 + (level.getSeed() % 6283) / 1000.0;
        return new Vec3(Math.cos(a), 0, Math.sin(a));
    }

    /** floor = 맞바람일 때 남는 힘 (노꾼이 있는 거북선은 0.85). */
    public static double factor(ServerLevel level, Vec3 forward, double floor) {
        double cos = forward.normalize().dot(direction(level));
        return floor + (1 - floor) * (cos + 1) / 2;
    }

    /** "뒤바람" / "옆바람" / "맞바람". */
    public static String kind(ServerLevel level, Vec3 forward) {
        double cos = forward.normalize().dot(direction(level));
        return cos > 0.5 ? "tail" : cos < -0.5 ? "head" : "cross";
    }
}
