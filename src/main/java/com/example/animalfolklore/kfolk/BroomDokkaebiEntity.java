package com.example.animalfolklore.kfolk;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 빗자루 도깨비 (한국) — 오래 써서 닳은 몽당빗자루가 도깨비가 된 것. 일반급 적대, 체력 14.
 * 낮에는 쓰러진 빗자루처럼 땅에 누워 꼼짝하지 않는다(때리면 일어난다). 밤에는 벌떡 일어나
 * 껑충 날아들며 들이받는다(3초마다, 맞으면 밀려남). 떨어져도 다치지 않는다. 드롭: 빗자루 술(땔감, 0.25개 분량).
 */
public class BroomDokkaebiEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_LYING = SynchedEntityData.defineId(BroomDokkaebiEntity.class, EntityDataSerializers.BOOLEAN);
    private int leapCooldown = 40;
    private int wokenTicks;

    public BroomDokkaebiEntity(EntityType<? extends BroomDokkaebiEntity> type, Level level) {
        super(type, level);
        this.xpReward = 4;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 14.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.ATTACK_KNOCKBACK, 0.8)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_LYING, false);
    }

    public boolean isLying() {
        return this.entityData.get(DATA_LYING);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (t, l) -> !this.isLying()));
    }

    @Override
    public boolean isImmobile() {
        return super.isImmobile() || this.isLying();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.wokenTicks > 0) this.wokenTicks--;
        boolean lie = Kfolk.isDay(level) && this.wokenTicks <= 0 && this.getTarget() == null;
        if (lie != this.isLying()) {
            this.entityData.set(DATA_LYING, lie);
            if (!lie) level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BAMBOO_HIT, SoundSource.HOSTILE, 1.0f, 0.8f);
        }
        if (lie) {
            this.getNavigation().stop();
            return;
        }
        LivingEntity target = this.getTarget();
        if (--this.leapCooldown > 0 || target == null || !this.onGround()) return;
        double d = this.distanceToSqr(target);
        if (d < 3 * 3 || d > 10 * 10 || !this.hasLineOfSight(target)) return;
        Vec3 to = target.position().subtract(this.position()).multiply(1, 0, 1).normalize();
        this.setDeltaMovement(to.x * 0.75, 0.42, to.z * 0.75);
        this.hurtMarked = true;
        level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.1, this.getZ(), 6, 0.2, 0.05, 0.2, 0.02);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BAMBOO_STEP, SoundSource.HOSTILE, 1.0f, 1.4f);
        this.leapCooldown = 60;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        this.wokenTicks = 600;
        if (this.isLying()) this.entityData.set(DATA_LYING, false);
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BAMBOO_BREAK, SoundSource.HOSTILE, 1.0f, 1.2f);
        return hit;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.isLying() ? null : SoundEvents.BAMBOO_STEP;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BAMBOO_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BAMBOO_BREAK;
    }
}
