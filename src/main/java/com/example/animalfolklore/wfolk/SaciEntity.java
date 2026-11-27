package com.example.animalfolklore.wfolk;

import com.example.animalfolklore.kfolk.Kfolk;
import com.example.animalfolklore.registry.ModEffects;
import java.util.EnumSet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 사시 페레레 (브라질) — 붉은 모자를 쓴 외다리 장난꾸러기. 회오리바람 속에 숨어 다닌다. 일반급 적대, 체력 12.
 * 회오리처럼 빙글빙글 돌며 다가오고, 맞으면 멀미 4초에 몸이 휘청 밀린다. 체력이 30% 이하가 되면 모습을 감춘다(투명).
 * 죽으면 버섯이 남는다(사시는 죽으면 독버섯이 된다는 이야기). 드롭: 사시의 붉은 모자.
 */
public class SaciEntity extends Monster {
    public SaciEntity(EntityType<? extends SaciEntity> type, Level level) {
        super(type, level);
        this.xpReward = 4;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 12.0).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 2.0).add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        boolean hide = this.getHealth() <= this.getMaxHealth() * 0.3f;
        if (hide != this.isInvisible()) {
            this.setInvisible(hide);
            if (hide) level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.6, this.getZ(), 15, 0.3, 0.5, 0.3, 0.02);
        }
        if (this.getTarget() != null && this.tickCount % 2 == 0) {
            double a = this.tickCount * 0.5;
            level.sendParticles(ParticleTypes.CLOUD, this.getX() + Math.cos(a) * 0.6, this.getY() + 0.2 + (this.tickCount % 10) * 0.1, this.getZ() + Math.sin(a) * 0.6, 1, 0, 0, 0, 0);
        }
        if (this.onGround() && this.getDeltaMovement().horizontalDistanceSqr() > 0.002 && this.tickCount % 7 == 0) {
            this.setDeltaMovement(this.getDeltaMovement().add(0, 0.3, 0));
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l) {
            l.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 80, 0), this);
            float yaw = this.random.nextFloat() * 360.0f;
            l.knockback(0.6, Math.sin(yaw), Math.cos(yaw));
        }
        return hit;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.BREEZE_IDLE_GROUND;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BREEZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BREEZE_DEATH;
    }
}
