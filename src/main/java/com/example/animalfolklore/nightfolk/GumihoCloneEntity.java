package com.example.animalfolklore.nightfolk;

import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * 구미호의 분신 — 체력 1, 공격 1. 본체와 똑같이 생겼고 (발치의 푸른 불꽃만 다르다) 맞히면 한 방에 연기로 사라진다.
 * 때리면 환각(멀미 4초). 15초 뒤, 또는 본체가 사라지면 같이 사라진다. 아무것도 떨구지 않는다.
 */
public class GumihoCloneEntity extends Monster {
    static final int LIFETIME = 300;

    private java.util.@Nullable UUID owner;
    private int life;

    public GumihoCloneEntity(EntityType<? extends GumihoCloneEntity> type, Level level) {
        super(type, level);
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1.0)
                .add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.ATTACK_DAMAGE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public java.util.@Nullable UUID ownerId() {
        return this.owner;
    }

    public void setOwner(java.util.UUID id) {
        this.owner = id;
    }

    /** 연기로 사라진다. */
    void vanish(ServerLevel level) {
        level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.6, this.getZ(), 10, 0.3, 0.4, 0.3, 0.02);
        this.discard();
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity le) {
            le.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 80, 0), this);
        }
        return hit;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        GumihoEntity boss = this.owner != null && level.getEntity(this.owner) instanceof GumihoEntity g && g.isAlive() ? g : null;
        if (++this.life > LIFETIME || boss == null) {
            this.vanish(level);
            return;
        }
        if (this.tickCount % 20 == 0 && this.getTarget() == null && boss.getTarget() != null) {
            this.setTarget(boss.getTarget());
        }
        if (this.tickCount % 10 == 0) {
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 0.15, this.getZ(), 1, 0.15, 0.0, 0.15, 0.0);
        }
    }

    @Override
    public void die(DamageSource source) {
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.6, this.getZ(), 10, 0.3, 0.4, 0.3, 0.02);
        }
        super.die(source);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (this.owner != null) output.putString("Owner", this.owner.toString());
        output.putInt("Life", this.life);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        String s = input.getStringOr("Owner", "");
        try {
            this.owner = s.isEmpty() ? null : java.util.UUID.fromString(s);
        } catch (IllegalArgumentException e) {
            this.owner = null;
        }
        this.life = input.getIntOr("Life", 0);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ILLUSIONER_MIRROR_MOVE;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ILLUSIONER_MIRROR_MOVE;
    }
}
