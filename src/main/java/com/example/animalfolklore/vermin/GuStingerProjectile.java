package com.example.animalfolklore.vermin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** 내 편 고독이 쏘는 독침: 피해 5, 30% 확률로 독 Ⅱ 4초. 고독과 그 주인은 맞지 않는다. */
public class GuStingerProjectile extends ThrowableItemProjectile {
    public GuStingerProjectile(EntityType<? extends GuStingerProjectile> type, Level level) {
        super(type, level);
    }

    public GuStingerProjectile(Level level, LivingEntity shooter) {
        super(VerminRegistry.GU_STINGER.get(), shooter, level, new ItemStack(VerminRegistry.WASP_STINGER.get()));
    }

    @Override
    protected Item getDefaultItem() {
        return VerminRegistry.WASP_STINGER.get();
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        Entity owner = this.getOwner();
        if (owner instanceof GuSummonEntity gu && (target == gu || gu.isFriend(target))) return false;
        return super.canHitEntity(target);
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (!(this.level() instanceof ServerLevel level)) return;
        Entity shooter = this.getOwner();
        Entity target = hit.getEntity();
        target.hurtServer(level, this.damageSources().mobProjectile(this, shooter instanceof LivingEntity l ? l : null), GuSummonEntity.STING_DAMAGE);
        if (target instanceof LivingEntity l && this.random.nextFloat() < GuSummonEntity.POISON_CHANCE) {
            l.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1), shooter);
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.ITEM_SLIME, this.getX(), this.getY(), this.getZ(), 5, 0.1, 0.1, 0.1, 0.05);
            this.discard();
        }
    }
}
