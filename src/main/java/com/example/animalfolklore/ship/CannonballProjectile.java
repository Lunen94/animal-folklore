package com.example.animalfolklore.ship;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** 포탄: 맞은 것에 16, 떨어진 자리에서 작은 폭발 (블록은 부수지 않는다). */
public class CannonballProjectile extends ThrowableItemProjectile {
    public CannonballProjectile(EntityType<? extends CannonballProjectile> type, Level level) {
        super(type, level);
    }

    public CannonballProjectile(Level level, LivingEntity owner) {
        super(ShipRegistry.CANNONBALL_ENTITY.get(), owner, level, new ItemStack(ShipRegistry.CANNONBALL.get()));
    }

    private boolean fiery;
    /** 쏜 배 (그 배는 지나간다). 없으면 예전처럼 모든 배를 지나간다. */
    private @org.jetbrains.annotations.Nullable java.util.UUID homeShip;

    public void setHomeShip(ShipEntity ship) {
        this.homeShip = ship.getUUID();
    }

    /** 포탄이 다른 배에 맞으면 선체 피해. */
    private boolean passesThrough(net.minecraft.world.entity.Entity e) {
        return e instanceof ShipEntity s && (this.homeShip == null || s.getUUID().equals(this.homeShip));
    }

    /** 용머리 화포 탄: 더 크게 터지고 둘레를 불태운다 (블록은 태우지 않는다). */
    public void setFiery(boolean fiery) {
        this.fiery = fiery;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.fiery && this.level().isClientSide()) {
            this.level().addParticle(net.minecraft.core.particles.ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
        } else if (this.fiery && this.level() instanceof ServerLevel level) {
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 2, 0.05, 0.05, 0.05, 0.01);
        }
    }

    @Override
    protected Item getDefaultItem() {
        return ShipRegistry.CANNONBALL.get();
    }

    @Override
    protected double getDefaultGravity() {
        return 0.04;
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (!(this.level() instanceof ServerLevel level)) return;
        if (hit.getEntity() instanceof ShipEntity ship) {
            if (!this.passesThrough(ship)) ship.damageHull(level, this.fiery ? 24 : 16);
        } else {
            hit.getEntity().hurtServer(level, this.damageSources().thrown(this, this.getOwner()), this.fiery ? 24.0f : 16.0f);
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        if (hit instanceof EntityHitResult e && this.passesThrough(e.getEntity())) return;   // 제 배는 지나간다
        super.onHit(hit);
        if (this.level() instanceof ServerLevel level) {
            level.explode(this, this.getX(), this.getY(), this.getZ(), this.fiery ? 3.0f : 2.0f, Level.ExplosionInteraction.NONE);
            if (this.fiery) {
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.5), e -> !(e.getVehicle() instanceof ShipEntity))) {
                    e.igniteForSeconds(6);
                }
            }
            this.discard();
        }
    }
}
