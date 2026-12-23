package com.example.animalfolklore.kelite;

import com.example.animalfolklore.combat.Cue;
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

/**
 * 기(夔) (중국 산해경) — 푸른 소 같은 몸에 뿔 없이 다리가 하나뿐인 뇌수. 울음소리가 천둥 같다. 엘리트 적대, 체력 130 · 방어 6 · 공격 12.
 * 비가 올 때만 숲·산에 나온다. 외다리로 껑충껑충 뛰고, 8초마다 포효하며 상대 곁에 1초 예고 뒤 번개 줄기를 내리친다(피해 5 + 마비 1겹 — 라이주보다 약하게).
 * 드롭: 기의 뼈·기의 가죽(→ 북채와 북).
 */
public class KuiEntity extends Monster {
    private int roar = 100;

    public KuiEntity(EntityType<? extends KuiEntity> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 120.0).add(Attributes.ARMOR, 6.0)
                .add(Attributes.ARMOR_TOUGHNESS, 1.0).add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, 10.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.6).add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.onGround() && this.getDeltaMovement().horizontalDistanceSqr() > 0.002 && this.tickCount % 9 == 0) {
            this.setDeltaMovement(this.getDeltaMovement().add(0, 0.35, 0));
        }
        LivingEntity t = this.getTarget();
        if (--this.roar > 0 || t == null || this.distanceToSqr(t) > 20 * 20) return;
        this.roar = 160;
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.4f, 0.6f);
        // 땅에 1초 예고 뒤 소리 작은 번개 줄기: 온 세상에 울리는 진짜 번개는 쓰지 않는다 (사용자 지적 2026-12-24)
        Vec3 at = t.position().add(this.random.nextInt(3) - 1, 0, this.random.nextInt(3) - 1);
        Cue.circle(level, this, at, 2.2, 20, Cue.WIND);
        Cue.after(level, this, 20, false, () -> {
            Cue.bolt(level, at);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(at, at).inflate(3.0), e -> e != this && e.isAlive() && Cue.inCircle(e, at, 2.2))) {
                if (e.hurtServer(level, this.damageSources().lightningBolt(), 5.0f)) e.addEffect(new MobEffectInstance(ModEffects.PARALYSIS, 120, 0), this);
            }
        });
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_LIGHTNING)) return false;
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.RAVAGER_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7f;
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
