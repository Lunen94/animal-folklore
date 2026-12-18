package com.example.animalfolklore.kelite;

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
 * 와뉴도 (일본) — 불붙은 소달구지 바퀴 한가운데 성난 남자의 얼굴이 달린 요괴. 엘리트 적대, 체력 110 · 방어 6 · 공격 11. 불에 타지 않는다.
 * 4초마다 상대 쪽으로 곧게 굴러 돌진한다(1.5초 동안 빠르게, 지나간 자리에 불 자국). 돌진에 부딪히면 8 피해 + 불 5초.
 * 드롭: 그슬린 바퀴살.
 */
public class WanyudoEntity extends Monster implements EliteVisual {
    private int cooldown = 60, rolling;
    private Vec3 heading = Vec3.ZERO;

    public WanyudoEntity(EntityType<? extends WanyudoEntity> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 110.0).add(Attributes.ARMOR, 6.0)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0).add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.ATTACK_DAMAGE, 9.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean visualFlag() {
        return this.rolling > 0 || this.getDeltaMovement().horizontalDistanceSqr() > 0.003;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.tickCount % 2 == 0) level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.9, this.getZ(), 2, 0.6, 0.6, 0.2, 0.01);
        if (this.rolling > 0) {
            this.rolling--;
            this.setDeltaMovement(this.heading.x, this.getDeltaMovement().y, this.heading.z);
            this.hurtMarked = true;
            BlockPos at = this.blockPosition();
            if (this.rolling % 2 == 0 && level.getBlockState(at).isAir() && BaseFireBlock.canBePlacedAt(level, at, net.minecraft.core.Direction.UP)) {
                level.setBlockAndUpdate(at, BaseFireBlock.getState(level, at));
            }
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.4), e -> e != this)) {
                if (com.example.animalfolklore.combat.Patterns.hitWeak(level, this, e)) {
                    e.igniteForSeconds(5.0f);
                    e.knockback(1.2, -this.heading.x, -this.heading.z);
                }
            }
            if (this.horizontalCollision) this.rolling = 0;
            return;
        }
        LivingEntity t = this.getTarget();
        if (--this.cooldown > 0 || t == null || !this.onGround()) return;
        double d = this.distanceToSqr(t);
        if (d < 4 * 4 || d > 20 * 20 || !this.hasLineOfSight(t)) return;
        this.cooldown = 80;
        this.rolling = 30;
        this.heading = t.position().subtract(this.position()).multiply(1, 0, 1).normalize().scale(0.75);
        this.setYRot((float) (Math.atan2(this.heading.z, this.heading.x) * (180 / Math.PI)) - 90.0f);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.5f, 0.5f);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.FIRE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WOOD_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOOD_BREAK;
    }
}
