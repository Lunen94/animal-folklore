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
import net.minecraft.world.level.block.BaseFireBlock;

/**
 * 오빈닉 (슬라브) — 곡식 말리는 헛간(오빈)에 사는 정령. 커다란 검은 고양이 모습으로 건초 속에 웅크리고 있다. 일반급 중립, 체력 18.
 * 건드리지 않으면 얌전하다. 화나면 할퀴며, 5초마다 상대의 발밑에 불을 붙인다 (불에 타지 않는다). 드롭: 그을린 검은 털.
 */
public class OvinnikEntity extends PathfinderMob {
    private int fireCooldown = 60;

    public OvinnikEntity(EntityType<? extends OvinnikEntity> type, Level level) {
        super(type, level);
        this.xpReward = 3;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 18.0).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 3.0).add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        LivingEntity t = this.getTarget();
        if (t == null) return;
        if (this.tickCount % 4 == 0) level.sendParticles(ParticleTypes.SMALL_FLAME, this.getX(), this.getY() + 0.6, this.getZ(), 1, 0.2, 0.2, 0.2, 0.0);
        if (--this.fireCooldown > 0 || this.distanceToSqr(t) > 10 * 10) return;
        this.fireCooldown = 100;
        BlockPos at = t.blockPosition();
        if (level.getBlockState(at).isAir() && BaseFireBlock.canBePlacedAt(level, at, net.minecraft.core.Direction.UP)) {
            level.setBlockAndUpdate(at, BaseFireBlock.getState(level, at));
            level.playSound(null, at, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.0f, 1.0f);
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.getTarget() != null ? SoundEvents.CAT_HISS : SoundEvents.CAT_PURR;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.CAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.CAT_DEATH;
    }
}
