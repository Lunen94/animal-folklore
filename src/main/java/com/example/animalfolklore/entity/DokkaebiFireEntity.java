package com.example.animalfolklore.entity;

import java.util.EnumSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 도깨비불 (한국 설화) - 밤에 늪이나 강가에 떠다니며 사람을 홀리는 푸른 불덩이.
 * <ul>
 *   <li><b>아주 약하다</b>: 체력 6. 대신 3~5개가 떼로 날아다닌다.</li>
 *   <li>사람에게 날아와 <b>닿으면 불이 붙고 홀린다</b>(피해 2 + 불 3초 + 멀미 4초).</li>
 *   <li>한 번 닿으면 잠깐 물러났다가 다시 달려든다.</li>
 *   <li><b>물에 닿으면 꺼진다</b>(즉사). <b>비를 맞으면</b> 2초마다 체력 1씩 줄어든다.</li>
 *   <li>스스로 빛나며 푸른 불티를 흩뿌린다.</li>
 * </ul>
 */
public class DokkaebiFireEntity extends Monster {
    private int touchCooldown;

    public DokkaebiFireEntity(EntityType<? extends DokkaebiFireEntity> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.xpReward = 3;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 6.0)
                .add(Attributes.FLYING_SPEED, 0.5)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        return navigation;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new DriftAtTargetGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 0.8));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.resetFallDistance();
        if (this.level().isClientSide()) {
            if (this.random.nextInt(2) == 0) {
                this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getRandomX(0.4), this.getRandomY(), this.getRandomZ(0.4),
                        0.0, 0.02, 0.0);
            }
            return;
        }
        ServerLevel level = (ServerLevel) this.level();
        if (this.touchCooldown > 0) {
            this.touchCooldown--;
        }
        if (this.isInWater()) {
            // 물에 닿으면 꺼진다
            level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.3, this.getZ(), 10, 0.2, 0.2, 0.2, 0.02);
            this.playSound(SoundEvents.FIRE_EXTINGUISH, 0.8f, 1.4f);
            this.hurtServer(level, this.damageSources().drown(), 100.0f);
        } else if (this.isInWaterOrRain() && this.tickCount % 40 == 0) {
            this.playSound(SoundEvents.FIRE_EXTINGUISH, 0.3f, 1.8f);
            this.hurtServer(level, this.damageSources().drown(), 1.0f);
        }
    }

    /** 닿았을 때: 불 + 홀림(멀미). */
    private void touch(ServerLevel level, LivingEntity target) {
        if (this.doHurtTarget(level, target)) {
            target.igniteForSeconds(3.0f);
            target.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 80, 0), this);
            this.playSound(SoundEvents.FIRECHARGE_USE, 0.6f, 1.6f);
        }
        this.touchCooldown = 30;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.FIRE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PLAYER_HURT_ON_FIRE; // 불을 밟았을 때처럼 '치익'
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FIRE_EXTINGUISH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.2f;
    }

    /** 목표에게 곧장 날아가 닿고, 닿은 뒤엔 잠깐 물러났다 다시 온다. */
    static class DriftAtTargetGoal extends Goal {
        private final DokkaebiFireEntity fire;

        DriftAtTargetGoal(DokkaebiFireEntity fire) {
            this.fire = fire;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = fire.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = fire.getTarget();
            if (target == null || !(fire.level() instanceof ServerLevel level)) {
                return;
            }
            fire.getLookControl().setLookAt(target, 30.0f, 30.0f);
            if (fire.touchCooldown > 0) {
                // 물러나며 맴돈다
                Vec3 away = fire.position().subtract(target.position()).normalize();
                Vec3 side = new Vec3(-away.z, 0.0, away.x).scale(Math.sin(fire.tickCount * 0.2) * 2.0);
                Vec3 to = target.position().add(away.scale(4.0)).add(side).add(0.0, 1.5, 0.0);
                fire.getMoveControl().setWantedPosition(to.x, to.y, to.z, 1.0);
                return;
            }
            fire.getMoveControl().setWantedPosition(target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(), 1.3);
            if (fire.getBoundingBox().inflate(0.3).intersects(target.getBoundingBox())) {
                fire.touch(level, target);
            }
        }
    }
}
