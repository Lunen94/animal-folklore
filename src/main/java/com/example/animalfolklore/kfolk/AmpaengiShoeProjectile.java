package com.example.animalfolklore.kfolk;

import net.minecraft.core.particles.ItemParticleOption;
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

/** 던진 암팽이의 신발 한 짝: 눈덩이처럼 날아가 맞으면 피해 1.5. 맞으면 사라진다. */
public class AmpaengiShoeProjectile extends ThrowableItemProjectile {
    public static final float DAMAGE = 1.5f;

    public AmpaengiShoeProjectile(EntityType<? extends AmpaengiShoeProjectile> type, Level level) {
        super(type, level);
    }

    public AmpaengiShoeProjectile(Level level, LivingEntity owner, ItemStack stack) {
        super(KfolkRegistry.SHOE_PROJECTILE.get(), owner, level, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return KfolkRegistry.AMPAENGI_SHOE.get();
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (this.level() instanceof ServerLevel level) {
            hit.getEntity().hurtServer(level, this.damageSources().thrown(this, this.getOwner()), DAMAGE);
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, this.getItem()), this.getX(), this.getY(), this.getZ(), 8, 0.1, 0.1, 0.1, 0.05);
            this.discard();
        }
    }
}
