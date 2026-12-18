package com.example.animalfolklore.uelite;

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
import com.example.animalfolklore.kelite.EliteVisual;

/**
 * 미노타우로스 (그리스) — 크레타 미궁에 갇힌 황소 머리의 거인. 상급 엘리트 적대, 체력 280 · 방어 14 · 공격 18.
 * 6초마다 머리를 낮추고 직선으로 돌진한다(2초, 부딪히면 10 피해 + 크게 밀침). 돌진하다 벽에 부딪히면 3초 동안 어질어질해서
 * 움직이지 못하고 받는 피해가 1.5배 — 그때가 기회다. (미궁 구조물은 아직 없어 메마른 땅에 드물게 나온다.) 드롭: 미노타우로스의 뿔.
 */
public class MinotaurEntity extends Monster implements EliteVisual {
    private int cooldown = 80, charging, dazed, chargeWind, buttCd = 60;
    /** 미궁 돌진 = 큰 패턴(1.5배, 1초 발굽 긁기 뒤), 머리 박기 = 약패턴 5초 */
    private final com.example.animalfolklore.combat.Patterns.BigGate chargeGate = new com.example.animalfolklore.combat.Patterns.BigGate(20, 5);
    private Vec3 heading = Vec3.ZERO;

    public MinotaurEntity(EntityType<? extends MinotaurEntity> type, Level level) {
        super(type, level);
        this.xpReward = 40;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 350.0).add(Attributes.ARMOR, 12.0)
                .add(Attributes.ARMOR_TOUGHNESS, 3.0).add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, 18.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.9).add(Attributes.FOLLOW_RANGE, 40.0).add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public int visualForm() {
        return this.charging > 0 ? 1 : 0;
    }

    @Override
    public boolean isImmobile() {
        return super.isImmobile() || this.dazed > 0;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.dazed > 0) {
            this.dazed--;
            if (this.tickCount % 5 == 0) level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getEyeY() + 0.5, this.getZ(), 3, 0.4, 0.1, 0.4, 0.0);
            return;
        }
        if (this.charging > 0) {
            this.charging--;
            this.setDeltaMovement(this.heading.x, this.getDeltaMovement().y, this.heading.z);
            this.hurtMarked = true;
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.5), e -> e != this)) {
                if (com.example.animalfolklore.combat.Patterns.hitBig(level, this, e, 1.5f)) {
                    e.knockback(2.0, -this.heading.x, -this.heading.z);
                    e.setDeltaMovement(e.getDeltaMovement().add(0, 0.5, 0));
                    this.charging = 0;
                }
            }
            if (this.horizontalCollision) {
                this.charging = 0;
                this.dazed = 60;
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.HOSTILE, 1.5f, 0.5f);
                level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 1.5, this.getZ(), 2, 0.5, 0.5, 0.5, 0.0);
            }
            return;
        }
        LivingEntity t = this.getTarget();
        if (this.chargeWind > 0) {   // 머리를 낮추고 발굽을 긁는다
            this.getNavigation().stop();
            if (this.tickCount % 4 == 0) level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(this.blockPosition().below())), this.getX(), this.getY() + 0.1, this.getZ(), 6, 0.4, 0.05, 0.4, 0.05);
            if (--this.chargeWind == 0 && t != null) {
                this.charging = 40;
                this.heading = t.position().subtract(this.position()).multiply(1, 0, 1).normalize().scale(0.7);
                this.setYRot((float) (Math.atan2(this.heading.z, this.heading.x) * (180 / Math.PI)) - 90.0f);
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.5f, 0.8f);
            }
            return;
        }
        if (t != null && --this.buttCd <= 0 && this.distanceToSqr(t) < 3 * 3) {   // 머리 박기
            this.buttCd = 100;
            this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            if (com.example.animalfolklore.combat.Patterns.hitWeak(level, this, t)) t.knockback(1.0, this.getX() - t.getX(), this.getZ() - t.getZ());
            this.chargeGate.weakUsed();
        }
        if (--this.cooldown > 0 || t == null || !this.onGround()) return;
        double d = this.distanceToSqr(t);
        if (d < 4 * 4 || d > 24 * 24 || !this.hasLineOfSight(t)) return;
        if (!this.chargeGate.ready(this.tickCount)) { this.cooldown = 20; return; }
        this.chargeGate.bigUsed(this.tickCount);
        this.cooldown = 120;
        this.chargeWind = 20;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return super.hurtServer(level, source, this.dazed > 0 ? amount * 1.5f : amount);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.COW_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.5f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }
}
