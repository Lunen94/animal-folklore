package com.example.animalfolklore.entity;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.registry.ModSounds;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 물귀신 (한국 설화): 물에 빠져 죽은 혼. 흰 소복에 긴 검은 머리. 현무 쪽 상급 엘리트.
 * <ul>
 *   <li>강·바다·늪의 물속에 숨어 있다가 물속을 빠르게 헤엄쳐 다가온다. 익사하지 않는다.</li>
 *   <li><b>들러붙기</b>: 붙잡으면 상대의 등에 매달려 0.5초마다 피해 3 + 느려짐 II.
 *       땅 위라면 가까운 물(16블록 안)로 끌고 가고, 물속이면 바닥으로 끌어내린다.</li>
 *   <li>매달린 동안 물귀신에게 피해 30을 주면 떨어져 나가 잠깐 비틀거린다. 8초가 지나도 스스로 놓는다.</li>
 * </ul>
 */
public class WaterGhostEntity extends Monster {
    public static final ResourceKey<DamageType> GRIP_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("drowning_grip"));
    private static final float GRIP_AMOUNT = 12.0f;
    private static final int GRIP_INTERVAL = 10;
    private static final int GRIP_MAX_TICKS = 160;
    private static final float BREAK_DAMAGE = 30.0f;
    private static final int GRAB_COOLDOWN = 100;
    private static final double SWIM_SPEED = 0.16;
    private static final EntityDataAccessor<Boolean> DATA_CLINGING = SynchedEntityData.defineId(WaterGhostEntity.class, EntityDataSerializers.BOOLEAN);

    private @Nullable LivingEntity clinging;
    private @Nullable BlockPos waterSpot;
    private int clingTicks;
    private int grabCooldown;
    private int stagger;
    private float damageWhileClinging;

    public WaterGhostEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 170.0)
                .add(Attributes.ARMOR, 16.0)
                .add(Attributes.ARMOR_TOUGHNESS, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 24.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    /** 물속, 충분히 어두울 때, 평화로움이 아닐 때. */
    public static boolean checkSpawnRules(EntityType<WaterGhostEntity> type, ServerLevelAccessor level, EntitySpawnReason reason,
                                          BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL
                && level.getFluidState(pos).is(FluidTags.WATER)
                && (EntitySpawnReason.isSpawner(reason) || Monster.isDarkEnoughToSpawn(level, pos, random));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CLINGING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new ChaseAndGrabGoal(this));
        this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** 붙잡은 동안 받은 피해 (서버 전용). 이만큼 되면 풀려난다: {@link #BREAK_DAMAGE_PUBLIC}. */
    public float getGripDamage() {
        return this.damageWhileClinging;
    }

    public static final float BREAK_DAMAGE_PUBLIC = BREAK_DAMAGE;

    public boolean isClinging() {
        return this.entityData.get(DATA_CLINGING);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return !this.isClinging() && super.isPushable();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypes.DROWN)) {
            return false;
        }
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.clinging != null) {
            this.damageWhileClinging += amount;
            if (this.damageWhileClinging >= BREAK_DAMAGE) {
                this.release(true); // 버텨 내면 떨어져 나간다
            }
        }
        return hurt;
    }

    private void startCling(LivingEntity target) {
        this.clinging = target;
        this.clingTicks = 0;
        this.damageWhileClinging = 0.0f;
        this.entityData.set(DATA_CLINGING, true);
        this.waterSpot = target.isInWater() ? null : BlockPos.findClosestMatch(target.blockPosition(), 16, 6,
                p -> this.level().getFluidState(p).is(FluidTags.WATER) && this.level().getBlockState(p.above()).isAir()).orElse(null);
        this.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 0.5f, 1.8f);
    }

    private void release(boolean thrown) {
        LivingEntity target = this.clinging;
        this.clinging = null;
        this.waterSpot = null;
        this.entityData.set(DATA_CLINGING, false);
        this.grabCooldown = GRAB_COOLDOWN;
        if (thrown) {
            this.stagger = 30;
            if (target != null) {
                Vec3 away = this.position().subtract(target.position()).multiply(1, 0, 1).normalize();
                this.setDeltaMovement(away.x * 0.6, 0.3, away.z * 0.6);
            }
            this.playSound(SoundEvents.DROWNED_HURT, 1.0f, 1.6f);
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.grabCooldown > 0) {
            this.grabCooldown--;
        }
        if (this.stagger > 0) {
            this.stagger--;
        }
        this.setNoGravity(this.isInWater() || this.clinging != null);
        LivingEntity target = this.clinging;
        if (target == null) {
            return;
        }
        if (!target.isAlive() || target.isRemoved() || this.distanceToSqr(target) > 5.0 * 5.0
                || (target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            this.release(false);
            return;
        }
        // 상대의 등에 매달린다
        Vec3 back = Vec3.directionFromRotation(0.0f, target.getYRot() + 180.0f);
        double gap = target.getBbWidth() * 0.5 + 0.25;
        this.setPos(target.getX() + back.x * gap, target.getY() + 0.15, target.getZ() + back.z * gap);
        this.setDeltaMovement(Vec3.ZERO);
        this.setYRot(target.getYRot());
        this.setYBodyRot(target.getYRot());
        this.setYHeadRot(target.getYRot());

        // 물로 끌고 간다
        Vec3 v = target.getDeltaMovement();
        if (target.isInWater()) {
            target.setDeltaMovement(v.x * 0.5, Math.min(v.y, -0.12), v.z * 0.5);
        } else if (this.waterSpot != null) {
            Vec3 to = Vec3.atCenterOf(this.waterSpot).subtract(target.position()).multiply(1, 0, 1);
            if (to.lengthSqr() > 0.25) {
                to = to.normalize().scale(0.16);
                target.setDeltaMovement(to.x, v.y, to.z);
            }
        } else {
            target.setDeltaMovement(v.x * 0.4, v.y, v.z * 0.4); // 물이 없으면 매달려 붙든다
        }
        target.hurtMarked = true;

        this.clingTicks++;
        if (this.clingTicks % GRIP_INTERVAL == 0) {
            DamageSource grip = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(GRIP_DAMAGE), this);
            target.hurtServer(level, grip, GRIP_AMOUNT);
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1), this);
            level.sendParticles(ParticleTypes.SPLASH, target.getX(), target.getY(0.8), target.getZ(), 8, 0.3, 0.3, 0.3, 0.0);
        }
        if (this.clingTicks >= GRIP_MAX_TICKS) {
            this.release(false);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide() && this.random.nextInt(4) == 0) {
            this.level().addParticle(this.isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.DRIPPING_WATER,
                    this.getRandomX(0.4), this.getRandomY(), this.getRandomZ(0.4), 0.0, 0.0, 0.0);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        this.clinging = null;
        super.remove(reason);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return ModSounds.JANGSANBEOM_CRY.get(); // 물가에서 들려오는 여자의 흐느낌
    }

    @Override
    protected float getSoundVolume() {
        return 0.7f;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isInWater() ? SoundEvents.DROWNED_HURT_WATER : SoundEvents.DROWNED_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isInWater() ? SoundEvents.DROWNED_DEATH_WATER : SoundEvents.DROWNED_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.25f;
    }

    /** 쫓아가서 붙잡는다: 물속에선 곧장 헤엄치고, 땅 위에선 걸어간다. */
    static class ChaseAndGrabGoal extends Goal {
        private final WaterGhostEntity ghost;
        private int repath;

        ChaseAndGrabGoal(WaterGhostEntity ghost) {
            this.ghost = ghost;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.ghost.getTarget();
            return target != null && target.isAlive() && this.ghost.clinging == null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.ghost.setAggressive(true);
        }

        @Override
        public void stop() {
            this.ghost.setAggressive(false);
            this.ghost.getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity target = this.ghost.getTarget();
            if (target == null) {
                return;
            }
            this.ghost.getLookControl().setLookAt(target, 30.0f, 30.0f);
            if (this.ghost.stagger > 0) {
                this.ghost.getNavigation().stop();
                return;
            }
            double dist = this.ghost.distanceTo(target);
            if (this.ghost.isInWater()) {
                this.ghost.getNavigation().stop();
                Vec3 to = target.getEyePosition().subtract(this.ghost.position().add(0, this.ghost.getBbHeight() * 0.5, 0));
                Vec3 want = to.normalize().scale(SWIM_SPEED);
                if (this.ghost.horizontalCollision) {
                    want = want.add(0, 0.25, 0); // 물가 둑을 기어오른다
                }
                Vec3 cur = this.ghost.getDeltaMovement();
                this.ghost.setDeltaMovement(cur.add(want.subtract(cur).scale(0.3)));
                float yaw = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90.0f;
                this.ghost.setYRot(yaw);
                this.ghost.setYBodyRot(yaw);
            } else if (--this.repath <= 0) {
                this.repath = 8;
                this.ghost.getNavigation().moveTo(target, 1.15);
            }
            if (dist < 1.8 && this.ghost.grabCooldown == 0 && this.ghost.hasLineOfSight(target)) {
                this.ghost.getNavigation().stop();
                this.ghost.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                this.ghost.startCling(target);
            }
        }
    }

    /** 처음 생길 때 물속에 서 있는 모습. */
    @Override
    public boolean checkSpawnObstruction(net.minecraft.world.level.LevelReader level) {
        return level.isUnobstructed(this);
    }

}
