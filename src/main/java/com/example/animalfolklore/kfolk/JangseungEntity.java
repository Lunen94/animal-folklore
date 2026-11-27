package com.example.animalfolklore.kfolk;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 장승 (한국) — 마을 어귀·고갯길에 서서 잡귀를 막는 나무 목상. 일반급 적대(밤길의 낯선 이를 쫓는다), 체력 30, 방어 2.
 * 키가 4칸이고 제자리에서 움직이지 못하며 밀리지도 않는다. 3초마다 12블록 안에서 눈에 보이는 상대 하나에게
 * 부릅뜬 눈빛을 쏘아 3 피해 + 구속 Ⅰ 2초. 드롭: 장승의 오래된 목재.
 */
public class JangseungEntity extends Monster {
    private int glare = 40;

    public JangseungEntity(EntityType<? extends JangseungEntity> type, Level level) {
        super(type, level);
        this.xpReward = 6;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 12.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0f, 1.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(double x, double y, double z) {
    }

    @Override
    public void aiStep() {
        this.setDeltaMovement(0, Math.min(0, this.getDeltaMovement().y), 0);
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level) || --this.glare > 0) return;
        this.glare = 60;
        var target = this.getTarget();
        if (target == null || !target.isAlive() || this.distanceToSqr(target) > 12 * 12 || !this.hasLineOfSight(target)) return;
        Vec3 eye = this.getEyePosition();
        Vec3 to = target.getEyePosition().subtract(eye);
        for (int i = 1; i <= 12; i++) {
            Vec3 p = eye.add(to.scale(i / 12.0));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
        }
        target.hurtServer(level, this.damageSources().indirectMagic(this, this), 3.0f);
        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0), this);
        level.playSound(null, this.getX(), this.getEyeY(), this.getZ(), SoundEvents.WOOD_HIT, SoundSource.HOSTILE, 1.2f, 0.6f);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return distance > 96 * 96 && !this.hasCustomName();
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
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
