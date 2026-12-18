package com.example.animalfolklore.entity;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 살라만더 - 불 속에 산다는 도마뱀 (서양 연금술 설화). 검은 몸에 불씨 같은 주황 점무늬.
 * <ul>
 *   <li>적대. 체력 20, 방어 4, 불·용암에 면역. 네더와 주작의 화산 둥지에 산다.</li>
 *   <li><b>용암 위를 걷고</b>, 용암 위에 있으면 1초마다 체력 1 회복.</li>
 *   <li><b>불덩이 뱉기</b>: 4~16블록 거리에서 입을 벌려 0.5초 예고 뒤 작은 불덩이를 뱉는다 (2.5초마다).</li>
 *   <li>물면 피해 4 + 3초 불. 물·비에 닿으면 데인다.</li>
 * </ul>
 */
public class SalamanderEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_SPITTING =
            SynchedEntityData.defineId(SalamanderEntity.class, EntityDataSerializers.BOOLEAN);

    public SalamanderEntity(EntityType<? extends SalamanderEntity> type, Level level) {
        super(type, level);
        this.xpReward = 40;
        this.setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.LAVA, 8.0f);
        this.setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.DANGER_FIRE, 0.0f);
        this.setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.DAMAGE_FIRE, 0.0f);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 190.0)
                .add(Attributes.ARMOR, 10.0)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 14.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.SCALE, 2.5); // 키 약 1블록 (맞히기 쉽게)
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SpitFireGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SPITTING, false);
    }

    /** 입을 벌리고 불덩이를 뱉으려는 중. */
    public boolean isSpitting() {
        return this.entityData.get(DATA_SPITTING);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return 0.0f;
    }

    @Override
    public boolean canStandOnFluid(FluidState fluid) {
        return fluid.is(FluidTags.LAVA);
    }

    @Override
    public boolean isSensitiveToWater() {
        return true;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            target.igniteForSeconds(3.0f);
            this.shieldGate.weakUsed();
        }
        return hit;
    }

    /** 용암 비늘 방패 (큰 패턴): 몸을 둥글게 말아 1초 대기 → 5초간 용암색, 맞으면 반사 6 + 용암이 흘러나옴 */
    final com.example.animalfolklore.combat.Patterns.BigGate shieldGate = new com.example.animalfolklore.combat.Patterns.BigGate(15, 6);
    private int curlTicks, shieldTicks;

    public boolean lavaShield() {
        return this.shieldTicks > 0;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean r = super.hurtServer(level, source, amount);
        if (r && this.shieldTicks > 0 && source.getEntity() instanceof LivingEntity att && att != this && att.distanceToSqr(this) < 8 * 8) {
            att.hurtServer(level, this.damageSources().thorns(this), 6.0f);
            att.igniteForSeconds(3.0f);
            level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.5, this.getZ(), 10, 0.4, 0.3, 0.4, 0);
            if (net.neoforged.neoforge.event.EventHooks.canEntityGrief(level, this)) {   // 비늘 틈으로 용암이 흘러나온다 (원천 없는 흐름이라 곧 마름)
                BlockPos p = this.blockPosition().relative(net.minecraft.core.Direction.Plane.HORIZONTAL.getRandomDirection(this.random));
                if (level.getBlockState(p).isAir()) level.setBlockAndUpdate(p, net.minecraft.world.level.block.Blocks.LAVA.defaultBlockState().setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL, 7));
            }
        }
        return r;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        boolean onLava = this.level().getFluidState(this.blockPosition()).is(FluidTags.LAVA)
                || this.level().getFluidState(this.blockPosition().below()).is(FluidTags.LAVA);
        if (this.level().isClientSide()) {
            if (this.random.nextInt(onLava ? 2 : 6) == 0) {
                this.level().addParticle(ParticleTypes.SMALL_FLAME, this.getRandomX(0.5), this.getY() + 0.35, this.getRandomZ(0.5), 0.0, 0.02, 0.0);
            }
            return;
        }
        if (onLava && this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) {
            this.heal(2.0f);   // 용암 걷기: 1초마다 2
        }
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.curlTicks > 0) {
            this.getNavigation().stop();
            this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
            if (--this.curlTicks == 0) {
                this.shieldTicks = 100;
                this.playSound(SoundEvents.LAVA_POP, 2.0f, 0.6f);
            }
        } else if (this.shieldTicks > 0) {
            this.shieldTicks--;
            if (this.tickCount % 2 == 0) {
                level.sendParticles(ParticleTypes.DRIPPING_LAVA, this.getRandomX(0.6), this.getY() + 0.5, this.getRandomZ(0.6), 2, 0.1, 0.1, 0.1, 0);
                level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.5, this.getZ(), 1, 0.3, 0.2, 0.3, 0);
            }
        } else if (this.getTarget() != null && this.shieldGate.ready(this.tickCount)) {
            this.shieldGate.bigUsed(this.tickCount);
            this.curlTicks = 20;
            this.playSound(SoundEvents.STRIDER_HURT, 1.2f, 0.5f);
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.STRIDER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.STRIDER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.STRIDER_DEATH;
    }

    /** 멀리 있는 상대에게 입을 벌렸다가(0.5초 예고) 작은 불덩이를 뱉는다. */
    static class SpitFireGoal extends Goal {
        private static final int WINDUP = 10;
        private static final int COOLDOWN = 50;
        private final SalamanderEntity salamander;
        private int ticks;
        private int cooldown;

        SpitFireGoal(SalamanderEntity salamander) {
            this.salamander = salamander;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            LivingEntity target = salamander.getTarget();
            if (target == null || !target.isAlive()) {
                return false;
            }
            double dist = salamander.distanceTo(target);
            return dist > 4.0 && dist < 16.0 && salamander.hasLineOfSight(target);
        }

        @Override
        public boolean canContinueToUse() {
            return this.ticks <= WINDUP && salamander.getTarget() != null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.ticks = 0;
            salamander.getNavigation().stop();
            salamander.entityData.set(DATA_SPITTING, true);
        }

        @Override
        public void stop() {
            salamander.entityData.set(DATA_SPITTING, false);
            this.cooldown = COOLDOWN;
        }

        @Override
        public void tick() {
            LivingEntity target = salamander.getTarget();
            if (target == null || !(salamander.level() instanceof ServerLevel level)) {
                return;
            }
            salamander.getLookControl().setLookAt(target, 30.0f, 30.0f);
            this.ticks++;
            if (this.ticks < WINDUP) {
                if (this.ticks % 3 == 0) {
                    Vec3 mouth = salamander.position().add(salamander.getLookAngle().scale(0.8)).add(0, 0.3, 0);
                    level.sendParticles(ParticleTypes.FLAME, mouth.x, mouth.y, mouth.z, 2, 0.05, 0.05, 0.05, 0.01);
                }
                return;
            }
            if (this.ticks == WINDUP) {
                Vec3 from = new Vec3(salamander.getX(), salamander.getY() + 0.35, salamander.getZ());
                Vec3 aim = new Vec3(target.getX(), target.getY(0.5), target.getZ()).subtract(from).normalize();
                // 상급 엘리트: 부채꼴로 불덩이 세 발
                salamander.shieldGate.weakUsed();
                for (int k = -1; k <= 1; k++) {
                    Vec3 dir = aim.yRot(k * 0.18f);
                    SmallFireball fireball = new SmallFireball(level, salamander, dir);
                    fireball.setPos(from.x + dir.x * 0.8, from.y, from.z + dir.z * 0.8);
                    level.addFreshEntity(fireball);
                }
                salamander.playSound(SoundEvents.BLAZE_SHOOT, 1.0f, 0.8f);
                this.ticks++;
            }
        }
    }
}
