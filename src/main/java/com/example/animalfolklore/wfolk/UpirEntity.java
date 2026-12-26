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

/**
 * 우피르 (슬라브) — 박쥐 날개를 단 흡혈귀. 일반급 적대, 체력 22. 밤 묘지·숲에 나온다.
 * 물면 출혈 1겹이 쌓이고 준 피해만큼 체력을 되찾는다. 4초마다 날개를 펴고 상대에게 활공하듯 덮친다. 드롭: 굳은 피 덩어리.
 */
public class UpirEntity extends Monster {
    private int glide = 60;

    public UpirEntity(EntityType<? extends UpirEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 22.0).add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 3.0).add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {

    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        LivingEntity t = this.getTarget();
        if (!this.onGround() && this.getDeltaMovement().y < 0) this.setDeltaMovement(this.getDeltaMovement().multiply(1, 0.75, 1));
        if (--this.glide > 0 || t == null || !this.onGround()) return;
        double d = this.distanceToSqr(t);
        if (d < 4 * 4 || d > 12 * 12 || !this.hasLineOfSight(t)) return;
        this.glide = 80;
        Vec3 to = t.position().subtract(this.position()).multiply(1, 0, 1).normalize();
        this.setDeltaMovement(to.x * 0.9, 0.55, to.z * 0.9);
        this.hurtMarked = true;
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 0.5f, 1.3f);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        float before = target instanceof LivingEntity l ? l.getHealth() : 0;
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l) {
            BleedingEffect.apply(l, 120, this);
            this.heal(Math.max(1.0f, before - l.getHealth()));
            level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, this.getX(), this.getY() + 1.6, this.getZ(), 3, 0.2, 0.2, 0.2, 0.0);
        }
        return hit;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return com.example.animalfolklore.registry.ModSounds.UPIR_AMBIENT.get();
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return com.example.animalfolklore.registry.ModSounds.UPIR_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return com.example.animalfolklore.registry.ModSounds.UPIR_DEATH.get();
    }
}
