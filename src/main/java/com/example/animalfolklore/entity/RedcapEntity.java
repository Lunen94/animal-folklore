package com.example.animalfolklore.entity;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * 레드캡 (스코틀랜드·잉글랜드 국경 설화) - 폐성에 사는 작은 노인 모습의 요괴.
 * 희생자의 피에 모자를 적셔 붉게 유지하고, 모자가 마르면 죽는다고 한다. 쇠장화를 신고도 매우 빠르다.
 * <ul>
 *   <li><b>약하다</b>: 체력 10. 샷건 한 방. 대신 빠르고 2~4마리씩 몰려다닌다.</li>
 *   <li><b>핏빛 모자</b>: 모자는 30초에 걸쳐 마른다. 무언가를 때리면 모자가 다시 젖어 체력 2 회복 + 잠깐 빨라진다.</li>
 *   <li><b>마른 모자</b>: 다 마르면 30% 느려지고 공격력이 떨어지며 2초마다 체력 1씩 시든다. 모자도 갈색으로 바랜다.</li>
 *   <li><b>물과 비</b>: 모자의 피가 씻겨 4배 빨리 마른다. 물가로 끌어들이면 쉽다.</li>
 *   <li>쇠장화 발소리가 철컹거린다.</li>
 * </ul>
 */
public class RedcapEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_DRY =
            SynchedEntityData.defineId(RedcapEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int CAP_FRESH_TICKS = 600;       // 30초
    private static final int WASH_RATE = 4;               // 물·비에선 4배 빨리 마른다
    private static final Identifier DRY_SLOW = AnimalFolklore.id("redcap_dry_slow");
    private static final Identifier DRY_WEAK = AnimalFolklore.id("redcap_dry_weak");

    private int capTicks;

    public RedcapEntity(EntityType<? extends RedcapEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
        this.capTicks = CAP_FRESH_TICKS / 2 + this.random.nextInt(CAP_FRESH_TICKS / 2);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.34)    // 쇠장화를 신고도 빠르다 (좀비 0.23)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers()); // 무리가 함께 덤빈다
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                (target, level) -> target.getType() == EntityType.VILLAGER || target.getType() == EntityType.WANDERING_TRADER));
    }

    // ------------------------------------------------------------------ 핏빛 모자

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DRY, false);
    }

    public boolean isCapDry() {
        return this.entityData.get(DATA_DRY);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("CapTicks", this.capTicks);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.capTicks = input.getIntOr("CapTicks", CAP_FRESH_TICKS);
        this.setDry(this.capTicks <= 0);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) {
            if (!this.isCapDry() && this.random.nextInt(12) == 0) {
                // 젖은 모자에서 핏방울이 떨어진다
                this.level().addParticle(ParticleTypes.DRIPPING_LAVA, this.getRandomX(0.3), this.getY() + this.getBbHeight(),
                        this.getRandomZ(0.3), 0.0, 0.0, 0.0);
            }
            return;
        }
        if (this.capTicks > 0) {
            this.capTicks -= this.isInWaterOrRain() ? WASH_RATE : 1;
            if (this.capTicks <= 0) {
                this.capTicks = 0;
                this.setDry(true);
                this.playSound(SoundEvents.FIRE_EXTINGUISH, 0.6f, 1.6f);
            }
        } else if (this.tickCount % 40 == 0 && this.isAlive()) {
            this.hurtServer(level, this.damageSources().wither(), 1.0f); // 마른 모자: 시든다
        }
    }

    private void setDry(boolean dry) {
        this.entityData.set(DATA_DRY, dry);
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeInstance attack = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (speed == null || attack == null) {
            return;
        }
        speed.removeModifier(DRY_SLOW);
        attack.removeModifier(DRY_WEAK);
        if (dry) {
            speed.addTransientModifier(new AttributeModifier(DRY_SLOW, -0.3, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            attack.addTransientModifier(new AttributeModifier(DRY_WEAK, -1.0, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    /** 피를 묻혀 모자를 다시 적신다. */
    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            this.capTicks = CAP_FRESH_TICKS;
            if (this.isCapDry()) {
                this.setDry(false);
            }
            this.heal(2.0f);
            this.addEffect(new MobEffectInstance(MobEffects.SPEED, 40, 0));
            level.sendParticles(new DustParticleOptions(0x8A0E12, 1.2f), this.getX(), this.getY() + this.getBbHeight(), this.getZ(),
                    8, 0.2, 0.1, 0.2, 0.0);
        }
        return hit;
    }

    // ------------------------------------------------------------------ 소리

    /** 쇠장화가 철컹거린다. */
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.CHAIN_STEP, 0.4f, 1.3f);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.PIGLIN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PIGLIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PIGLIN_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.6f; // 작은 노인의 날카로운 킬킬거림
    }
}
