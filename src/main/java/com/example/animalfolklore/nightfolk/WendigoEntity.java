package com.example.animalfolklore.nightfolk;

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
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * 웬디고 (북미 알곤킨계 설화) — 혹독한 겨울 굶주림 끝에 사람을 먹은 자가 변한다는 식인 정령.
 * 해골처럼 깡마른 키 큰 몸에 사슴뿔 돋은 머리, 먹을수록 커지고 커질수록 더 굶주린다. 일반급 적대.
 * <ul>
 *   <li>눈 덮인 곳의 밤에 혼자 다닌다. 추위에 얼지 않는다. 사람이 없으면 짐승도 사냥한다.</li>
 *   <li><b>얼어붙는 손아귀</b>: 할퀴면 얼어붙음(가루눈처럼 7초) + 허기 II 10초.</li>
 *   <li><b>먹을수록 커진다</b>: 무언가를 쓰러뜨릴 때마다(최대 5번) 크기 +10%, 최대 체력 +4, 공격력 +1, 빨라진다. 다 회복한다.</li>
 *   <li>멀리서 사람 목소리를 흉내 낸 듯한 부름이 들린다.</li>
 * </ul>
 */
public class WendigoEntity extends Monster {
    private static final EntityDataAccessor<Integer> DATA_FEAST = SynchedEntityData.defineId(WendigoEntity.class, EntityDataSerializers.INT);
    static final int MAX_FEAST = 5;
    static final double BASE_HEALTH = 26.0, BASE_DAMAGE = 5.0, BASE_SPEED = 0.32;

    public WendigoEntity(EntityType<? extends WendigoEntity> type, Level level) {
        super(type, level);
        this.xpReward = 7;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 26.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FEAST, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Animal.class, true));
    }

    public int feasts() {
        return this.entityData.get(DATA_FEAST);
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    /** 먹은 만큼 크기·체력·힘·빠르기를 맞춘다. */
    private void applyFeast(int n) {
        AttributeInstance a;
        if ((a = this.getAttribute(Attributes.SCALE)) != null) a.setBaseValue(1.0 + 0.1 * n);
        if ((a = this.getAttribute(Attributes.MAX_HEALTH)) != null) a.setBaseValue(BASE_HEALTH + 4.0 * n);
        if ((a = this.getAttribute(Attributes.ATTACK_DAMAGE)) != null) a.setBaseValue(BASE_DAMAGE + n);
        if ((a = this.getAttribute(Attributes.MOVEMENT_SPEED)) != null) a.setBaseValue(BASE_SPEED + 0.01 * n);
    }

    private void feast(ServerLevel level) {
        int n = Math.min(MAX_FEAST, this.feasts() + 1);
        this.entityData.set(DATA_FEAST, n);
        this.applyFeast(n);
        this.setHealth(this.getMaxHealth());
        level.playSound(null, this.getX(), this.getY(), this.getZ(), NightfolkRegistry.WENDIGO_CALL.get(), SoundSource.HOSTILE, 2.0f, 0.7f);
        level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 1.5, this.getZ(), 40, 0.6, 1.0, 0.6, 0.05);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living) {
            living.setTicksFrozen(Math.min(living.getTicksRequiredToFreeze() + 140, living.getTicksFrozen() + 140));
            living.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 1), this);
            if (!living.isAlive()) this.feast(level);
        }
        return hit;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level() instanceof ServerLevel level && this.tickCount % 5 == 0) {
            level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + this.getBbHeight() * 0.8, this.getZ(), 1, 0.3, 0.3, 0.3, 0.0);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Feasts", this.feasts());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        int n = input.getIntOr("Feasts", 0);
        this.entityData.set(DATA_FEAST, n);
        this.applyFeast(n);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return NightfolkRegistry.WENDIGO_CALL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SKELETON_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.75f;
    }
}
