package com.example.animalfolklore.wfolk;

import com.example.animalfolklore.kfolk.Kfolk;
import com.example.animalfolklore.registry.ModEffects;
import java.util.EnumSet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import com.example.animalfolklore.effect.BleedingEffect;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * 카마이타치 (일본) — 회오리바람을 타고 다니며 사람을 베는 세 마리 족제비. 일반급 적대, 체력 8, 아주 빠르다. 셋이 한 조로 나온다.
 * <ul>
 *   <li>첫째(넘어뜨리는 놈): 들이받아 넘어뜨린다 — 구속 Ⅲ 1.5초 + 넉백.</li>
 *   <li>둘째(베는 놈): 긴 낫 발톱으로 벤다 — 출혈 1겹.</li>
 *   <li>셋째(약 바르는 놈): 공격하지 않고 4초마다 8블록 안 동료와 자기를 4 회복시킨다 (원 설화에서 상처에 약을 발라 피가 안 남).</li>
 * </ul>
 * 드롭: 카마이타치의 낫발톱.
 */
public class KamaitachiEntity extends Monster {
    private static final EntityDataAccessor<Integer> DATA_ROLE = SynchedEntityData.defineId(KamaitachiEntity.class, EntityDataSerializers.INT);
    public static final int TRIP = 0, CUT = 1, SALVE = 2;

    public KamaitachiEntity(EntityType<? extends KamaitachiEntity> type, Level level) {
        super(type, level);
        this.xpReward = 3;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.4)
                .add(Attributes.ATTACK_DAMAGE, 2.0).add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ROLE, CUT);
    }

    public int role() {
        return this.entityData.get(DATA_ROLE);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        int near = level.getEntitiesOfClass(KamaitachiEntity.class, this.getBoundingBox().inflate(10.0), e -> e != this).size();
        this.entityData.set(DATA_ROLE, near % 3);
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true) {
            @Override
            public boolean canUse() {
                return KamaitachiEntity.this.role() != SALVE && super.canUse();
            }
        });
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, KamaitachiEntity.class).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.tickCount % 3 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.01) {
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 1, 0.15, 0.05, 0.15, 0.0);
        }
        if (this.role() == SALVE && this.tickCount % 80 == 0) {
            for (KamaitachiEntity k : level.getEntitiesOfClass(KamaitachiEntity.class, this.getBoundingBox().inflate(8.0))) {
                if (k.getHealth() < k.getMaxHealth()) {
                    k.heal(4.0f);
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER, k.getX(), k.getY() + 0.4, k.getZ(), 4, 0.2, 0.2, 0.2, 0.0);
                }
            }
            LivingEntity t = this.getTarget();
            if (t != null && this.distanceToSqr(t) < 4 * 4) {   // 약 바르는 놈은 상대와 거리를 둔다
                Vec3 away = this.position().subtract(t.position()).normalize().scale(4);
                this.getNavigation().moveTo(this.getX() + away.x, this.getY(), this.getZ() + away.z, 1.2);
            }
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l) {
            if (this.role() == TRIP) {
                l.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 2), this);
                l.knockback(0.8, this.getX() - l.getX(), this.getZ() - l.getZ());
            } else if (this.role() == CUT) {
                BleedingEffect.apply(l, 100, this);
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, l.getX(), l.getY() + 0.8, l.getZ(), 1, 0, 0, 0, 0);
            }
        }
        return hit;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("Role", this.role());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.entityData.set(DATA_ROLE, in.getIntOr("Role", CUT));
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
}
