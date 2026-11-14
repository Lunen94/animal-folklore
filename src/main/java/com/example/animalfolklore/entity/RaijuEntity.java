package com.example.animalfolklore.entity;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.effect.ParalysisEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 라이주 (뇌수, 일본 설화): 뇌우와 함께 땅에 떨어지는 번개 짐승. 청룡 쪽 상급 엘리트.
 * <ul>
 *   <li>처음엔 작은 <b>족제비</b> 모습 (작은 히트박스, 아주 빠름). 가까우면 물고(6), 틈이 나면</li>
 *   <li><b>번개 박치기</b>: 0.75초 앉아 번개를 두르고 일직선으로 돌진. 맞으면 번개 피해 12 + 마비 한 겹 + 밀침.
 *       벽에 박으면 스스로 2초 기절.</li>
 *   <li>원거리 공격(투사체)을 40% 확률로 뛰어올라 피한다 (기절 중엔 못 피함).</li>
 *   <li>싸움이 10초 이어지면 몸에서 번개가 터지며 <b>늑대</b>로 진화: 최대 체력 1.3배, 체력 절반 회복, 몸이 커진다.</li>
 *   <li>들판·숲 등의 밤에 나오고 뇌우가 치면 두 배로 자주 나온다 ({@link EliteEncounters}).</li>
 * </ul>
 */
public class RaijuEntity extends Monster {
    public static final ResourceKey<DamageType> CHARGE_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("raiju_charge"));
    private static final Identifier EVOLVED = AnimalFolklore.id("raiju_wolf");

    public static final int PROWL = 0, CHARGING = 1, DASH = 2, RECOVER = 3, STUNNED = 4;
    private static final int CHARGE_TICKS = 15, DASH_TICKS = 18, RECOVER_TICKS = 10, STUN_TICKS = 40;
    private static final int EVOLVE_AFTER = 200;
    private static final float CHARGE_AMOUNT = 12.0f;
    private static final float DODGE_CHANCE = 0.4f;
    private static final EntityDimensions WOLF_SIZE = EntityDimensions.scalable(1.0f, 1.05f).withEyeHeight(0.85f);

    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(RaijuEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_WOLF = SynchedEntityData.defineId(RaijuEntity.class, EntityDataSerializers.BOOLEAN);

    private int stateTicks;
    private int combatTicks;
    private int dashCooldown = 40;
    private Vec3 dashDir = Vec3.ZERO;

    public RaijuEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 150.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.42)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    /** 생성기·명령어용 (자연 등장은 EliteEncounters가 맡는다). */
    public static boolean checkSpawnRules(EntityType<RaijuEntity> type, ServerLevelAccessor level, EntitySpawnReason reason,
                                          BlockPos pos, RandomSource random) {
        return Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, PROWL);
        builder.define(DATA_WOLF, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.15, true) {
            @Override
            public boolean canUse() {
                return RaijuEntity.this.getState() == PROWL && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return RaijuEntity.this.getState() == PROWL && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public int getState() {
        return this.entityData.get(DATA_STATE);
    }

    private void setState(int state) {
        this.entityData.set(DATA_STATE, state);
        this.stateTicks = 0;
    }

    /** 진화까지 남은 틱 (서버 전용). */
    public int ticksToEvolve() {
        return Math.max(0, EVOLVE_AFTER - this.combatTicks);
    }

    public boolean isInCombat() {
        return this.combatTicks > 0;
    }

    public boolean isWolf() {
        return this.entityData.get(DATA_WOLF);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_WOLF.equals(key)) {
            this.refreshDimensions();
        }
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return this.isWolf() ? WOLF_SIZE : super.getDefaultDimensions(pose);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        LivingEntity target = this.getTarget();
        boolean fighting = target != null && target.isAlive() && this.distanceToSqr(target) < 32.0 * 32.0;
        this.combatTicks = fighting ? this.combatTicks + 1 : Math.max(0, this.combatTicks - 2);
        if (!this.isWolf() && this.combatTicks >= EVOLVE_AFTER) {
            this.evolve(level);
        }
        if (this.dashCooldown > 0) {
            this.dashCooldown--;
        }
        this.stateTicks++;
        switch (this.getState()) {
            case PROWL -> {
                if (fighting && this.dashCooldown == 0 && this.hasLineOfSight(target)) {
                    double d = this.distanceTo(target);
                    if (d > 3.5 && d < 16.0) {
                        this.getNavigation().stop();
                        this.setState(CHARGING);
                        this.playSound(SoundEvents.FOX_AGGRO, 1.0f, this.isWolf() ? 0.7f : 1.3f);
                    }
                }
            }
            case CHARGING -> {
                this.getNavigation().stop();
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.0, 1.0, 0.0));
                if (target != null) {
                    this.getLookControl().setLookAt(target, 60.0f, 60.0f);
                    this.faceTowards(target.position());
                }
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(0.5), this.getZ(), 4,
                        this.getBbWidth() * 0.6, this.getBbHeight() * 0.4, this.getBbWidth() * 0.6, 0.1);
                if (this.stateTicks >= CHARGE_TICKS) {
                    Vec3 to = target != null ? target.position().subtract(this.position()) : Vec3.directionFromRotation(0.0f, this.getYRot());
                    this.dashDir = new Vec3(to.x, 0.0, to.z).normalize();
                    this.setState(DASH);
                    this.playSound(SoundEvents.LIGHTNING_BOLT_IMPACT, 0.8f, 1.7f);
                }
            }
            case DASH -> this.tickDash(level);
            case RECOVER -> {
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.5, 1.0, 0.5));
                if (this.stateTicks >= RECOVER_TICKS) {
                    this.dashCooldown = 50 + this.random.nextInt(40);
                    this.setState(PROWL);
                }
            }
            case STUNNED -> {
                this.getNavigation().stop();
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.0, 1.0, 0.0));
                if (this.stateTicks % 5 == 0) {
                    level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(1.0) + 0.3, this.getZ(), 3, 0.25, 0.05, 0.25, 0.0);
                }
                if (this.stateTicks >= STUN_TICKS) {
                    this.dashCooldown = 40;
                    this.setState(PROWL);
                }
            }
            default -> this.setState(PROWL);
        }
    }

    private void tickDash(ServerLevel level) {
        double speed = this.isWolf() ? 1.0 : 0.85;
        this.setDeltaMovement(this.dashDir.x * speed, this.getDeltaMovement().y, this.dashDir.z * speed);
        this.faceTowards(this.position().add(this.dashDir));
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(0.5), this.getZ(), 3, 0.2, 0.2, 0.2, 0.05);
        AABB box = this.getBoundingBox().inflate(0.4);
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != this && e.isAlive() && !(e instanceof RaijuEntity))) {
            DamageSource charge = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(CHARGE_DAMAGE), this);
            if (hit.hurtServer(level, charge, CHARGE_AMOUNT)) {
                ParalysisEffect.addStack(level, hit);
                hit.knockback(1.2, -this.dashDir.x, -this.dashDir.z);
                this.playSound(SoundEvents.LIGHTNING_BOLT_IMPACT, 0.6f, 1.4f);
            }
            this.setState(RECOVER);
            return;
        }
        if (this.stateTicks > 2 && this.horizontalCollision) {
            // 벽에 머리를 박았다
            this.setState(STUNNED);
            this.playSound(SoundEvents.ANVIL_LAND, 0.4f, 1.6f);
            level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(0.8), this.getZ(), 12, 0.3, 0.3, 0.3, 0.2);
            return;
        }
        if (this.stateTicks >= DASH_TICKS) {
            this.setState(RECOVER);
        }
    }

    private void faceTowards(Vec3 point) {
        Vec3 to = point.subtract(this.position());
        float yaw = (float) (Math.atan2(to.z, to.x) * (180.0 / Math.PI)) - 90.0f;
        this.setYRot(yaw);
        this.setYBodyRot(yaw);
        this.setYHeadRot(yaw);
    }

    /** 몸에서 번개가 터지며 늑대로. */
    private void evolve(ServerLevel level) {
        this.entityData.set(DATA_WOLF, true);
        this.refreshDimensions();
        AttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health != null && !health.hasModifier(EVOLVED)) {
            health.addPermanentModifier(new AttributeModifier(EVOLVED, 0.3, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        this.heal(this.getMaxHealth() * 0.5f);
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (bolt != null) {
            bolt.snapTo(this.getX(), this.getY(), this.getZ());
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        DamageSource burst = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(CHARGE_DAMAGE), this);
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.0), e -> e != this && e.isAlive())) {
            if (hit.distanceTo(this) < 4.5 && hit.hurtServer(level, burst, 6.0f)) {
                ParalysisEffect.addStack(level, hit);
            }
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(0.5), this.getZ(), 80, 1.2, 1.0, 1.2, 0.5);
        this.setState(PROWL);
        this.dashCooldown = 20;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_LIGHTNING)) {
            return false; // 번개 짐승
        }
        if (source.is(DamageTypeTags.IS_PROJECTILE) && this.getState() != STUNNED && this.random.nextFloat() < DODGE_CHANCE) {
            // 뛰어올라 옆으로 피한다
            Vec3 side = Vec3.directionFromRotation(0.0f, this.getYRot() + (this.random.nextBoolean() ? 90.0f : -90.0f));
            this.setDeltaMovement(side.x * 0.8, 0.55, side.z * 0.8);
            this.hurtMarked = true;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(0.5), this.getZ(), 10, 0.3, 0.3, 0.3, 0.2);
            this.playSound(SoundEvents.FOX_SNIFF, 1.0f, 1.8f);
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public void thunderHit(ServerLevel level, LightningBolt lightning) {
        // 번개를 맞아도 멀쩡하다
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide() && this.random.nextInt(this.isWolf() ? 2 : 4) == 0) {
            this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, this.getRandomX(0.6), this.getRandomY(), this.getRandomZ(0.6), 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Wolf", this.isWolf());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(DATA_WOLF, input.getBooleanOr("Wolf", false));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.FOX_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.FOX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FOX_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * (this.isWolf() ? 0.65f : 1.25f);
    }
}
