package com.example.animalfolklore.entity;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 갓파 (일본 설화) - 강에 사는 작은 물요괴. 등에 등딱지, 부리, 정수리에 물이 담긴 접시.
 * 사람을 물속으로 끌어들이지만, 예의가 바르다: 절을 하면 따라 절하다가 접시의 물을 쏟아 힘을 잃는다.
 * <ul>
 *   <li>체력 14, 방어 2(등딱지). 물속에서도 숨 쉬고 땅에서와 똑같이 빠르다. 강바닥을 걸어 다닌다.</li>
 *   <li>붙잡으면 상대를 2초 동안 느리게 하고 자기 쪽으로 끌어당긴다.</li>
 *   <li><b>절하기</b>: 갓파 5칸 안에서 갓파를 바라보며 <b>웅크리면</b> 갓파도 따라 절하다 접시의 물을 쏟는다.
 *       그러면 20초 동안 힘이 빠져 공격하지 못하고 느려지며, 받는 피해가 1.5배.</li>
 *   <li>물에 들어가거나 비를 맞으면 접시가 다시 찬다.</li>
 * </ul>
 */
public class KappaEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_DISH_EMPTY =
            SynchedEntityData.defineId(KappaEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_BOWING =
            SynchedEntityData.defineId(KappaEntity.class, EntityDataSerializers.INT);
    public static final int BOW_TICKS = 30;
    private static final int EMPTY_TICKS = 400;              // 20초
    private static final double BOW_RANGE = 5.0;
    private static final Identifier WEAK_SLOW = AnimalFolklore.id("kappa_weak_slow");

    private int emptyTicks;

    public KappaEntity(EntityType<? extends KappaEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
        this.setPathfindingMalus(PathType.WATER, 0.0f); // 물을 꺼리지 않는다
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 14.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0) // 물속에서도 땅처럼 빠르다
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, false));
        this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                (target, level) -> !this.isDishEmpty()));
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    // ------------------------------------------------------------------ 접시와 절

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DISH_EMPTY, false);
        builder.define(DATA_BOWING, 0);
    }

    public boolean isDishEmpty() {
        return this.entityData.get(DATA_DISH_EMPTY);
    }

    /** 절하는 동작 남은 틱 (0이면 절하지 않음). */
    public int getBowTicks() {
        return this.entityData.get(DATA_BOWING);
    }

    @Override
    protected boolean isImmobile() {
        return this.getBowTicks() > 0 || super.isImmobile();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("DishEmpty", this.emptyTicks);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.emptyTicks = input.getIntOr("DishEmpty", 0);
        this.setDishEmpty(this.emptyTicks > 0);
    }

    private void setDishEmpty(boolean empty) {
        this.entityData.set(DATA_DISH_EMPTY, empty);
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.removeModifier(WEAK_SLOW);
            if (empty) {
                speed.addTransientModifier(new AttributeModifier(WEAK_SLOW, -0.5, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            }
        }
        if (empty) {
            this.setTarget(null);
            this.getNavigation().stop();
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        int bow = this.getBowTicks();
        if (bow > 0) {
            this.entityData.set(DATA_BOWING, bow - 1);
            if (bow == BOW_TICKS / 2) {
                // 고개를 숙인 순간 접시의 물이 쏟아진다
                this.emptyTicks = EMPTY_TICKS;
                this.setDishEmpty(true);
                level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + this.getBbHeight(), this.getZ(), 25, 0.3, 0.1, 0.3, 0.1);
                level.sendParticles(ParticleTypes.FALLING_WATER, this.getX(), this.getY() + this.getBbHeight(), this.getZ(), 12, 0.3, 0.1, 0.3, 0.0);
                this.playSound(SoundEvents.BUCKET_EMPTY, 0.8f, 1.4f);
            }
            return;
        }
        if (this.isDishEmpty()) {
            if (this.isInWaterOrRain() || --this.emptyTicks <= 0) {
                this.emptyTicks = 0;
                this.setDishEmpty(false);
                this.playSound(SoundEvents.BUCKET_FILL, 0.8f, 1.3f);
            } else if (this.tickCount % 20 == 0) {
                level.sendParticles(ParticleTypes.FALLING_WATER, this.getX(), this.getY() + this.getBbHeight(), this.getZ(), 2, 0.2, 0.0, 0.2, 0.0);
            }
            return;
        }
        if (this.tickCount % 5 == 0) {
            Player bowing = this.findBowingPlayer();
            if (bowing != null) {
                // 예의 바른 갓파: 따라 절한다
                this.entityData.set(DATA_BOWING, BOW_TICKS);
                this.getNavigation().stop();
                this.getLookControl().setLookAt(bowing, 30.0f, 30.0f);
                this.setYRot((float) Math.toDegrees(Math.atan2(bowing.getZ() - this.getZ(), bowing.getX() - this.getX())) - 90.0f);
                this.yBodyRot = this.getYRot();
                this.yHeadRot = this.getYRot();
            }
        }
    }

    /** 이 갓파를 바라보며 웅크린(절하는) 플레이어. */
    private @Nullable Player findBowingPlayer() {
        for (Player player : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(BOW_RANGE))) {
            if (!player.isShiftKeyDown() || player.isSpectator() || !this.hasLineOfSight(player)) {
                continue;
            }
            Vec3 toKappa = this.getEyePosition().subtract(player.getEyePosition()).normalize();
            if (player.getViewVector(1.0f).dot(toKappa) > 0.85) {
                return player;
            }
        }
        return null;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        // 접시의 물이 빠지면 힘이 없다
        return super.hurtServer(level, source, this.isDishEmpty() ? amount * 1.5f : amount);
    }

    /** 붙잡아 끌어당긴다. */
    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (this.isDishEmpty()) {
            return false;
        }
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1), this);
            Vec3 pull = this.position().subtract(living.position()).normalize().scale(0.4);
            living.push(pull.x, 0.05, pull.z);
            living.hurtMarked = true;
            this.playSound(SoundEvents.GENERIC_SPLASH, 0.6f, 1.2f);
        }
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.FROG_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.FROG_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FROG_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.2f;
    }
}
