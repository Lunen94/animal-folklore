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
        if (this.level() instanceof ServerLevel level && !(hit.getEntity() instanceof ShipEntity)) {
            hit.getEntity().hurtServer(level, this.damageSources().thrown(this, this.getOwner()), 16.0f);
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        if (hit instanceof EntityHitResult e && e.getEntity() instanceof ShipEntity) return;   // 제 배는 지나간다
        super.onHit(hit);
        if (this.level() instanceof ServerLevel level) {
            level.explode(this, this.getX(), this.getY(), this.getZ(), 2.0f, Level.ExplosionInteraction.NONE);
            this.discard();
        }
    }
}
