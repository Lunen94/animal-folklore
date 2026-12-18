package com.example.animalfolklore.mushroom;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** 완두콩 병사가 쏘는 단단한 완두콩: 맞으면 피해 3, 같은 완두콩 편은 다치지 않는다. */
public class PeaProjectile extends ThrowableItemProjectile {
    public PeaProjectile(EntityType<? extends PeaProjectile> type, Level level) {
        super(type, level);
    }

    public PeaProjectile(Level level, LivingEntity owner) {
        super(MushroomRegistry.PEA.get(), owner, level, new ItemStack(MushroomRegistry.HARD_PEA.get()));
    }

    /** 맞힌 피해 (기본 3). 차르의 일제 사격은 약패턴 피해 + 느림 */
    public float damage = 3.0f;
    public boolean slows;

    @Override
    protected Item getDefaultItem() {
        return MushroomRegistry.HARD_PEA.get();
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (!(this.level() instanceof ServerLevel level)) return;
        if (hit.getEntity() instanceof WarFolkEntity w && w.isPea()) return;
        hit.getEntity().hurtServer(level, this.damageSources().thrown(this, this.getOwner()), this.damage);
        if (this.slows && hit.getEntity() instanceof LivingEntity l) l.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS, 40, 0));
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.COMPOSTER, this.getX(), this.getY(), this.getZ(), 6, 0.1, 0.1, 0.1, 0.05);
            this.discard();
        }
    }
}
