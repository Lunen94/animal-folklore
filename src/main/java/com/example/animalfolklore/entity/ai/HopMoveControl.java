package com.example.animalfolklore.entity.ai;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.phys.Vec3;

/**
 * 걷지 않고 두 발을 모은 채 콩콩 뛰어서만 움직이는 이동 제어 (강시).
 * 땅에 닿으면 잠깐 멈췄다가 목표 쪽으로 한 번 뛴다. 한 번에 약 3블록.
 */
public class HopMoveControl extends MoveControl {
    private final int restTicks;
    private int hopDelay;

    public HopMoveControl(Mob mob, int restTicks) {
        super(mob);
        this.restTicks = restTicks;
    }

    @Override
    public void tick() {
        // 걷기 입력은 늘 0: 뛸 때만 움직인다
        this.mob.setSpeed(0.0f);
        this.mob.setZza(0.0f);
        this.mob.setXxa(0.0f);
        if (this.operation != Operation.MOVE_TO) {
            return;
        }
        this.operation = Operation.WAIT;
        double dx = this.wantedX - this.mob.getX();
        double dz = this.wantedZ - this.mob.getZ();
        double dy = this.wantedY - this.mob.getY();
        if (dx * dx + dz * dz < 0.05 && Math.abs(dy) < 1.0) {
            return;
        }
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0f;
        this.mob.setYRot(this.rotlerp(this.mob.getYRot(), yaw, 40.0f));
        this.mob.yBodyRot = this.mob.getYRot();
        this.mob.yHeadRot = this.mob.getYRot();
        if (!this.mob.onGround()) {
            return; // 공중에서는 뛴 기세 그대로
        }
        if (--this.hopDelay > 0) {
            return;
        }
        this.hopDelay = this.restTicks + this.mob.getRandom().nextInt(4);
        double speed = this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED) * 1.6;
        Vec3 dir = new Vec3(dx, 0.0, dz).normalize().scale(speed);
        double up = dy > 0.5 ? 0.55 : 0.42; // 한 칸 턱은 더 높이 뛰어 넘는다
        this.mob.setDeltaMovement(dir.x, up, dir.z);
        this.mob.hurtMarked = true; // 뛴 속도를 바로 클라이언트에 알린다
    }
}
