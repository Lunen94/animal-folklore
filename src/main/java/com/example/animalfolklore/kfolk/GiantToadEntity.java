package com.example.animalfolklore.kfolk;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 거대 두꺼비 (한국) — 늪에 사는 송아지만 한 두꺼비. 일반급 적대, 체력 30.
 * 5초마다 3~9블록 떨어진 상대를 긴 혀로 끌어당긴다. 몸의 독 점액 때문에 맨몸으로 가까이서 때리면 때린 쪽이 독 Ⅰ 3초.
 * 거대 지네·거대 구렁이와 원수. 드롭: 거대 두꺼비의 독 점액.
 */
public class GiantToadEntity extends GiantVerminEntity {
    private static final EntityDataAccessor<Integer> DATA_TONGUE = SynchedEntityData.defineId(GiantToadEntity.class, EntityDataSerializers.INT);
    private int tongueCooldown = 60;

    public GiantToadEntity(EntityType<? extends GiantToadEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TONGUE, 0);
    }

    /** 혀를 뻗은 길이 (블록, 0 = 안 뻗음). */
    public int tongueLength() {
        return this.entityData.get(DATA_TONGUE);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.tongueLength() > 0 && this.tickCount % 2 == 0) this.entityData.set(DATA_TONGUE, Math.max(0, this.tongueLength() - 1));
        LivingEntity target = this.getTarget();
        if (--this.tongueCooldown > 0 || target == null || !target.isAlive()) return;
        double d = this.distanceToSqr(target);
        if (d < 3 * 3 || d > 9 * 9 || !this.hasLineOfSight(target)) return;
        this.tongueCooldown = 100;
        this.getLookControl().setLookAt(target, 90.0f, 90.0f);
        this.entityData.set(DATA_TONGUE, (int) Math.ceil(Math.sqrt(d)));
        Vec3 pull = this.position().subtract(target.position()).normalize().scale(1.1);
        target.setDeltaMovement(pull.x, 0.35, pull.z);
        target.hurtMarked = true;
        level.sendParticles(ParticleTypes.ITEM_SLIME, target.getX(), target.getY() + 1.0, target.getZ(), 8, 0.2, 0.3, 0.2, 0.05);
        this.playSound(SoundEvents.FROG_TONGUE, 1.2f, 0.6f);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getDirectEntity() instanceof LivingEntity attacker && attacker.distanceToSqr(this) < 4 * 4) {
            attacker.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), this);
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living && this.rivalBonus(living) > 1) {
            living.hurtServer(level, this.damageSources().mobAttack(this), 2.0f);
        }
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.FROG_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.5f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.FROG_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FROG_DEATH;
    }
}
