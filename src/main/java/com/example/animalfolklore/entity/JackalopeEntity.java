package com.example.animalfolklore.entity;

import java.util.EnumSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 잭알로프 (미국 서부 설화) - 사슴뿔이 난 산토끼. 카우보이의 노래를 흉내 내며 성질이 사납다.
 * <ul>
 *   <li>체력 8. 작고 빠르다.</li>
 *   <li><b>치고 빠지기</b>: 멀찍이서 발을 구르다(0.5초 예고) 뿔을 앞세워 쏜살같이 들이받는다(피해 5 + 크게 밀침).
 *       들이받은 뒤엔 3초 동안 도망치다가 다시 돌아선다.</li>
 *   <li>예고하는 동안이나 빗나가 달려 나간 직후가 노릴 때.</li>
 *   <li><b>소리 흉내</b>: 주민·상인·사람 소리를 흉내 내서 근처에 누가 있는 것처럼 속인다.</li>
 * </ul>
 */
public class JackalopeEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_CHARGING =
            SynchedEntityData.defineId(JackalopeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int WINDUP = 10;
    private static final int DASH = 12;
    private static final int RECOVER = 60;
    private static final float CHARGE_DAMAGE = 5.0f;
    private static final SoundEvent[] MIMIC = {
            SoundEvents.VILLAGER_AMBIENT, SoundEvents.VILLAGER_YES, SoundEvents.WANDERING_TRADER_AMBIENT,
            SoundEvents.PLAYER_HURT, SoundEvents.RABBIT_AMBIENT, SoundEvents.PLAYER_BURP };

    private int recoverTicks;

    public JackalopeEntity(EntityType<? extends JackalopeEntity> type, Level level) {
        super(type, level);
        this.xpReward = 4;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.33)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new AntlerChargeGoal(this));
        this.goalSelector.addGoal(2, new HitAndRunGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CHARGING, false);
    }

    /** 뿔을 숙이고 발을 구르거나 돌진하는 중. */
    public boolean isCharging() {
        return this.entityData.get(DATA_CHARGING);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide() && this.recoverTicks > 0) {
            this.recoverTicks--;
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        // 소리 흉내: 대부분은 사람·주민 소리
        return MIMIC[this.random.nextInt(MIMIC.length)];
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RABBIT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RABBIT_DEATH;
    }

    /** 3~12블록 거리에서 발을 구르다 들이받는다. */
    static class AntlerChargeGoal extends Goal {
        private final JackalopeEntity jackalope;
        private int ticks;
        private Vec3 direction = Vec3.ZERO;
        private boolean hit;

        AntlerChargeGoal(JackalopeEntity jackalope) {
            this.jackalope = jackalope;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = jackalope.getTarget();
            if (target == null || !target.isAlive() || jackalope.recoverTicks > 0 || !jackalope.onGround()) {
                return false;
            }
            double dist = jackalope.distanceTo(target);
            return dist > 2.5 && dist < 12.0 && jackalope.hasLineOfSight(target);
        }

        @Override
        public boolean canContinueToUse() {
            return this.ticks < WINDUP + DASH && !this.hit && jackalope.getTarget() != null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.hit = false;
            jackalope.getNavigation().stop();
            jackalope.entityData.set(DATA_CHARGING, true);
            jackalope.playSound(SoundEvents.RABBIT_JUMP, 1.0f, 0.6f);
        }

        @Override
        public void stop() {
            jackalope.entityData.set(DATA_CHARGING, false);
            jackalope.recoverTicks = RECOVER;
        }

        @Override
        public void tick() {
            LivingEntity target = jackalope.getTarget();
            if (target == null || !(jackalope.level() instanceof ServerLevel level)) {
                return;
            }
            this.ticks++;
            if (this.ticks <= WINDUP) {
                // 예고: 노려보며 발을 구른다
                jackalope.getLookControl().setLookAt(target, 30.0f, 30.0f);
                Vec3 d = target.position().subtract(jackalope.position());
                this.direction = new Vec3(d.x, 0.0, d.z).normalize();
                jackalope.setYRot((float) Math.toDegrees(Math.atan2(this.direction.z, this.direction.x)) - 90.0f);
                jackalope.yBodyRot = jackalope.getYRot();
                if (this.ticks % 4 == 0) {
                    level.sendParticles(ParticleTypes.POOF, jackalope.getX(), jackalope.getY() + 0.05, jackalope.getZ(), 2, 0.15, 0.0, 0.15, 0.01);
                }
                return;
            }
            // 돌진
            jackalope.setDeltaMovement(this.direction.x * 0.8, jackalope.getDeltaMovement().y, this.direction.z * 0.8);
            if (jackalope.getBoundingBox().inflate(0.4).intersects(target.getBoundingBox())) {
                if (target.hurtServer(level, jackalope.damageSources().mobAttack(jackalope), CHARGE_DAMAGE)) {
                    target.knockback(1.2, -this.direction.x, -this.direction.z);
                    target.hurtMarked = true;
                    jackalope.playSound(SoundEvents.GOAT_RAM_IMPACT, 1.0f, 1.4f);
                }
                this.hit = true;
            }
        }
    }

    /** 들이받은 뒤에는 도망치고, 회복이 끝나면 다시 거리를 잰다. */
    static class HitAndRunGoal extends Goal {
        private final JackalopeEntity jackalope;

        HitAndRunGoal(JackalopeEntity jackalope) {
            this.jackalope = jackalope;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return jackalope.getTarget() != null;
        }

        @Override
        public void tick() {
            LivingEntity target = jackalope.getTarget();
            if (target == null || jackalope.tickCount % 10 != 0) {
                return;
            }
            double dist = jackalope.distanceTo(target);
            if (jackalope.recoverTicks > 0 || dist < 3.0) {
                Vec3 away = DefaultRandomPos.getPosAway(jackalope, 10, 4, target.position());
                if (away != null) {
                    jackalope.getNavigation().moveTo(away.x, away.y, away.z, 1.3);
                }
            } else if (dist >= 12.0 || !jackalope.hasLineOfSight(target)) {
                jackalope.getNavigation().moveTo(target, 1.0);
            } else {
                jackalope.getNavigation().stop();
            }
        }
    }
}
