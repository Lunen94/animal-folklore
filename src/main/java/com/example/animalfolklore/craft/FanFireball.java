package com.example.animalfolklore.craft;

import com.example.animalfolklore.gear.DamageRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** 필방의 불깃 부채 불꽃: 작은 화염구와 같지만 16칸을 날면 사라지고, 블록에 불을 놓지 않는다. */
public class FanFireball extends SmallFireball {
    public static final double RANGE = 16.0;
    public static final float DAMAGE = 4.0f;
    private final Vec3 origin;

    public FanFireball(Level level, LivingEntity owner, Vec3 dir, Vec3 from) {
        super(level, owner, dir);
        this.setPos(from.x, from.y, from.z);
        this.origin = from;
    }

    /** 던진·쏜 사람이 타고 있는 동물은 지나간다. */
    @Override
    protected boolean canHitEntity(net.minecraft.world.entity.Entity target) {
        return super.canHitEntity(target) && !com.example.animalfolklore.entity.Allies.sharesMount(this.getOwner(), target);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && this.isAlive() && this.position().distanceToSqr(this.origin) > RANGE * RANGE) this.discard();
    }

    /** 마법 피해 4 (불 6 은 DamageRules 가 더한다)와 불 5초. 바닐라 화염구 피해(불·방어력에 깎임)는 쓰지 않는다. */
    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!(this.level() instanceof ServerLevel level)) return;
        Entity e = result.getEntity();
        int fire = e.getRemainingFireTicks();
        e.igniteForSeconds(5.0f);
        if (!e.hurtServer(level, DamageRules.source(level, GuardianLineRegistry.FAN_FLAME, this, this.getOwner()), DAMAGE)) e.setRemainingFireTicks(fire);
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        // 블록에는 불을 놓지 않는다 (사라지기만).
    }
}
