package com.example.animalfolklore.norse;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * 모드구드 (Móðguðr) — 헬헤임으로 가는 다리 걀라르브루를 지키는 수문장. '전투의 광란'이라는 이름의 거인 여전사. 상급 엘리트, 키 약 5.2블록,
 * 체력 260 · 방어 14 · 공격 13. 작은 악마 둘이 따라다닌다.
 * <ul>
 *   <li><b>쌍도끼</b>: 한 번 휘두르면 왼손 도끼가 뒤따라 한 번 더 내리친다 (두 번째 70%).</li>
 *   <li><b>도끼 회오리</b> (9초마다, 6블록): 1.5초 동안 빙글빙글 돌며 둘레 4.5블록을 0.25초마다 7씩 벤다.</li>
 *   <li><b>전투의 광란</b> (20초마다 8초, 체력 절반 아래에선 끝없이): 빨라지고 주는 피해 1.5배, 대신 받는 피해 1.2배.</li>
 * </ul>
 */
public class ModgudrEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_FRENZY = SynchedEntityData.defineId(ModgudrEntity.class, EntityDataSerializers.BOOLEAN);
    private int frenzyCooldown = 200, frenzyTicks, whirlCooldown = 140, whirlTicks, followUp;
    private @Nullable LivingEntity followTarget;
    private boolean escorted;

    public ModgudrEntity(EntityType<? extends ModgudrEntity> type, Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 260.0).add(Attributes.ARMOR, 12.0).add(Attributes.ARMOR_TOUGHNESS, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28).add(Attributes.ATTACK_DAMAGE, 13.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
                .add(Attributes.FOLLOW_RANGE, 40.0).add(Attributes.STEP_HEIGHT, 1.5);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FRENZY, false);
    }

    public boolean frenzied() {
        return this.entityData.get(DATA_FRENZY);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (!this.escorted) {
            this.escorted = true;
            HelDemonEntity.escort(level, this);
        }
        boolean low = this.getHealth() < this.getMaxHealth() * 0.5f;
        if (this.frenzyTicks > 0) this.frenzyTicks--;
        boolean frenzy = low || this.frenzyTicks > 0;
        if (frenzy != this.frenzied()) {
            this.entityData.set(DATA_FRENZY, frenzy);
            if (frenzy) level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 3.0f, 1.3f);
        }
        var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.setBaseValue(frenzy ? 0.38 : 0.28);
        if (frenzy && this.tickCount % 4 == 0) level.sendParticles(ParticleTypes.ANGRY_VILLAGER, this.getX(), this.getEyeY() + 0.5, this.getZ(), 1, 0.6, 0.3, 0.6, 0.0);
        // 쌍도끼: 왼손이 뒤따라 친다
        if (this.followUp > 0 && --this.followUp == 0 && this.followTarget != null && this.followTarget.isAlive() && this.distanceToSqr(this.followTarget) < 7 * 7) {
            this.followTarget.invulnerableTime = 0;
            this.followTarget.hurtServer(level, this.damageSources().mobAttack(this), this.damage() * 0.7f);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 1.5f, 0.7f);
        }
        if (this.whirlTicks > 0) {
            this.whirlTicks--;
            this.getNavigation().stop();
            this.setYRot(this.getYRot() + 40.0f);
            this.yBodyRot = this.getYRot();
            if (this.whirlTicks % 5 == 0) {
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX(), this.getY() + 1.5, this.getZ(), 4, 2.5, 0.3, 2.5, 0.0);
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.5f, 0.6f);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.5, 1.0, 4.5), e -> e != this && e.isAlive() && !(e instanceof HelDemonEntity))) {
                    e.hurtServer(level, this.damageSources().mobAttack(this), com.example.animalfolklore.combat.Patterns.weak(this) * (this.frenzied() ? 1.5f : 1.0f));
                }
            }
            return;
        }
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive()) return;
        if (--this.frenzyCooldown <= 0) {
            this.frenzyCooldown = 400;
            this.frenzyTicks = 160;
        }
        if (--this.whirlCooldown <= 0 && this.distanceToSqr(t) < 6 * 6) {
            this.whirlCooldown = 180;
            this.whirlTicks = 30;
        }
    }

    private float damage() {
        return (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * (this.frenzied() ? 1.5f : 1.0f);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l) {
            if (this.frenzied()) {
                l.invulnerableTime = 0;
                l.hurtServer(level, this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5f);
            }
            this.followTarget = l;
            this.followUp = 5;
        }
        return hit;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return super.hurtServer(level, source, this.frenzied() ? amount * 1.2f : amount);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putBoolean("Escorted", this.escorted);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.escorted = in.getBooleanOr("Escorted", false);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.WITCH_CELEBRATE;
    }

    @Override
    public float getVoicePitch() {
        return 0.6f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITCH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITCH_DEATH;
    }
}
