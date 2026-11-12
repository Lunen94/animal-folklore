package com.example.animalfolklore.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 담 넘기 능력: 앞을 막은 장애물이 {@code maxHeight}칸 이하이면 그 높이에 맞춰 도약해 넘는다.
 * 추파카브라는 2칸(한옥 마을 돌담), 해태는 4칸.
 *
 * <p>사용법 (몹 클래스에서):
 * <pre>
 *   private final WallLeaper wallLeaper = new WallLeaper(2, 2);
 *
 *   protected PathNavigation createNavigation(Level level) {
 *       return new WallClimberNavigation(this, level); // 길이 막혀도 목표 쪽으로 계속 밀고 간다
 *   }
 *
 *   public void aiStep() {
 *       super.aiStep();
 *       if (!level().isClientSide()) wallLeaper.tick(this);
 *   }
 * </pre>
 */
public class WallLeaper {
    private static final double GRAVITY = 0.08;
    private static final double DRAG = 0.98;
    private static final double LEAP_FORWARD = 0.3;
    /** 장애물 위로 넉넉히 넘기 위한 여유 높이. */
    private static final double MARGIN = 0.4;

    private final int maxHeight;
    private final int headroom;
    private int cooldown;

    /**
     * @param maxHeight 넘을 수 있는 최대 장애물 높이(칸)
     * @param headroom  장애물 위에 필요한 빈 공간(칸) = 몹 키를 올림한 값
     */
    public WallLeaper(int maxHeight, int headroom) {
        this.maxHeight = maxHeight;
        this.headroom = headroom;
    }

    public void tick(Mob mob) {
        if (this.cooldown > 0) {
            this.cooldown--;
            return;
        }
        if (!mob.horizontalCollision || !mob.onGround()) {
            return;
        }
        if (mob.getTarget() == null && !mob.getNavigation().isInProgress()) {
            return;
        }
        this.leapIfBlocked(mob);
    }

    /** 사람이 탄 채로 벽에 부딪혔을 때처럼, 목표가 없어도 앞이 막혔으면 넘는다. */
    public void tickRidden(Mob mob) {
        if (this.cooldown > 0) {
            this.cooldown--;
            return;
        }
        if (mob.horizontalCollision && mob.onGround()) {
            this.leapIfBlocked(mob);
        }
    }

    private void leapIfBlocked(Mob mob) {
        Vec3 facing = Vec3.directionFromRotation(0.0f, mob.getYRot());
        BlockPos front = BlockPos.containing(mob.getX() + facing.x * (mob.getBbWidth() * 0.5 + 0.5), mob.getY(), mob.getZ() + facing.z * (mob.getBbWidth() * 0.5 + 0.5));
        if (front.equals(mob.blockPosition())) {
            return;
        }
        Level level = mob.level();
        // 앞 장애물의 높이를 잰다 (발 높이부터 연속으로 막힌 칸 수)
        int height = 0;
        while (height <= this.maxHeight && !isPassable(level, front.above(height))) {
            height++;
        }
        if (height < 2 || height > this.maxHeight) {
            return; // 1칸은 평범한 점프로 충분하고, 너무 높으면 못 넘는다
        }
        for (int i = 0; i < this.headroom; i++) {
            if (!isPassable(level, front.above(height + i))) {
                return; // 장애물 위에 설 자리가 없다
            }
        }
        mob.setDeltaMovement(facing.x * LEAP_FORWARD, velocityForHeight(height + MARGIN), facing.z * LEAP_FORWARD);
        this.cooldown = 20;
    }

    /** 바닐라 중력(0.08)과 공기 저항(0.98)으로 원하는 높이까지 오르는 최소 수직 속도. */
    public static double velocityForHeight(double height) {
        for (double v = 0.42; v < 3.0; v += 0.01) {
            double y = 0.0;
            double vy = v;
            while (vy > 0.0) {
                y += vy;
                vy = (vy - GRAVITY) * DRAG;
            }
            if (y >= height) {
                return v;
            }
        }
        return 3.0;
    }

    private static boolean isPassable(Level level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }
}
