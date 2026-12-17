package com.example.animalfolklore.craft;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** 필방의 불깃 부채 불꽃: 작은 화염구와 같지만 16칸을 날면 사라지고, 블록에 불을 놓지 않는다. */
public class FanFireball extends SmallFireball {
    public static final double RANGE = 16.0;
    private final Vec3 origin;

    public FanFireball(Level level, LivingEntity owner, Vec3 dir, Vec3 from) {
        super(level, owner, dir);
        this.setPos(from.x, from.y, from.z);
        this.origin = from;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && this.isAlive() && this.position().distanceToSqr(this.origin) > RANGE * RANGE) this.discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        // 블록에는 불을 놓지 않는다 (사라지기만).
    }
}
