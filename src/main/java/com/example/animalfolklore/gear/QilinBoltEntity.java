package com.example.animalfolklore.gear;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** 기린 지팡이 좌클릭: 금빛·옥빛 기린의 기운. 곧게 날아가(중력 없음) 약 36칸 뒤 사라진다. 그림은 입자뿐. */
public class QilinBoltEntity extends ThrowableItemProjectile {
    private float damage = QilinStaff.BOLT_DAMAGE;

    public QilinBoltEntity(EntityType<? extends QilinBoltEntity> type, Level level) {
        super(type, level);
    }

    public QilinBoltEntity(Level level, LivingEntity owner, float damage) {
        super(BeastGear.QILIN_BOLT.get(), owner, level, new net.minecraft.world.item.ItemStack(Items.GLOWSTONE_DUST));
        this.damage = damage;
    }

    /** 기운이 날아가는 최대 거리 (블록) */
    public static final double MAX_RANGE = 16.0;
    private net.minecraft.world.phys.Vec3 origin;

    @Override
    protected Item getDefaultItem() {
        return Items.GLOWSTONE_DUST;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }

    @Override
    public void tick() {
        if (this.origin == null) this.origin = this.position();
        super.tick();
        if (this.level() instanceof ServerLevel level) {
            if (this.tickCount > 20 || this.position().distanceToSqr(this.origin) > MAX_RANGE * MAX_RANGE) {
                level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 6, 0.15, 0.15, 0.15, 0.02);
                this.discard();
                return;
            }
            level.sendParticles(new DustParticleOptions(QilinStaff.DUST_GOLD, 1.3f), this.getX(), this.getY(), this.getZ(), 3, 0.08, 0.08, 0.08, 0.0);
            level.sendParticles(new DustParticleOptions(QilinStaff.DUST_JADE, 1.0f), this.getX(), this.getY(), this.getZ(), 2, 0.12, 0.12, 0.12, 0.0);
            level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 1, 0.02, 0.02, 0.02, 0.0);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (!(this.level() instanceof ServerLevel level)) return;
        Entity owner = this.getOwner();
        if (hit.getEntity() == owner) return;
        float amount = this.damage;
        if (owner instanceof ServerPlayer sp && QilinStaff.holds(sp) && hit.getEntity() instanceof LivingEntity victim) {
            amount += DamageRules.enchantBonus(level, sp.getMainHandItem(), victim) * this.damage / QilinStaff.BOLT_DAMAGE;   // 날카로움·신수 특효
        }
        if (hit.getEntity().hurtServer(level, DamageRules.source(level, DamageRules.QILIN_ENERGY, this, owner), amount)
                && owner instanceof ServerPlayer p && hit.getEntity() instanceof LivingEntity target) {
            QilinStaff.onHit(p, target);
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(new DustParticleOptions(QilinStaff.DUST_GOLD, 2.0f), this.getX(), this.getY(), this.getZ(), 16, 0.25, 0.25, 0.25, 0.0);
            level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 8, 0.1, 0.1, 0.1, 0.08);
            this.discard();
        }
    }
}
