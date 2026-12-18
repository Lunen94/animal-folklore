package com.example.animalfolklore.norse;

import net.minecraft.world.entity.LivingEntity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * 강글로트(하녀)·강글라티(하인) — 헬의 시중을 드는 '느리게 걷는 자'. 엘리트급, 체력 120 · 방어 6 · 아주 느림.
 * 헬 곁(24블록)을 떠나지 않으며 2초마다 시중을 든다: 강글로트는 헬의 체력을 최대 1.5%씩 돌보고(재생), 강글라티는 저항·힘을 건다.
 */
public class HelServantEntity extends Monster {
    public HelServantEntity(EntityType<? extends HelServantEntity> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 100.0).add(Attributes.ARMOR, 6.0)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0).add(Attributes.MOVEMENT_SPEED, 0.12)
                .add(Attributes.ATTACK_DAMAGE, 5.0).add(Attributes.FOLLOW_RANGE, 32.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
    }

    public boolean isMaid() {
        return this.getType() == NorseRegistry.GANGLOT.get();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    private @Nullable HelEntity mistress(ServerLevel level) {
        var list = level.getEntitiesOfClass(HelEntity.class, this.getBoundingBox().inflate(48), HelEntity::isAlive);
        return list.isEmpty() ? null : list.get(0);
    }

    private int slowHit = 80, slowWind;

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        // 느릿한 손짓(강글로트)·발길질(강글라티) — 약패턴 6초: 1초 동안 천천히 들었다가 피해 + 느림 II 2초
        LivingEntity tg = this.getTarget();
        if (this.slowWind > 0) {
            if (--this.slowWind == 0 && tg != null && this.distanceToSqr(tg) < 3.5 * 3.5) {
                if (com.example.animalfolklore.combat.Patterns.hitWeak(level, this, tg)) tg.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1), this);
                this.playSound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 0.8f, 0.5f);
            }
        } else if (--this.slowHit <= 0 && tg != null && this.distanceToSqr(tg) < 3.0 * 3.0) {
            this.slowHit = 120;
            this.slowWind = 20;
            this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        }
        if (this.tickCount % 10 != 0) return;
        HelEntity hel = this.mistress(level);
        if (hel == null) return;
        if (this.getTarget() == null && hel.getTarget() != null) this.setTarget(hel.getTarget());
        double d = this.distanceToSqr(hel);
        if (d > 10 * 10) this.getNavigation().moveTo(hel, 1.0);   // 곁으로 돌아간다
        if (this.tickCount % 40 != 0 || d > 24 * 24) return;
        if (this.isMaid()) {
            hel.heal(hel.getMaxHealth() * 0.015f);
            level.sendParticles(ParticleTypes.HEART, hel.getX(), hel.getY() + hel.getBbHeight() * 0.7, hel.getZ(), 3, 1.0, 1.0, 1.0, 0.0);
        } else {
            hel.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60, 0), this);
            hel.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 60, 0), this);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, hel.getX(), hel.getY() + hel.getBbHeight() * 0.7, hel.getZ(), 6, 1.0, 1.0, 1.0, 0.01);
        }
        level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 1.6, this.getZ(), 3, 0.2, 0.2, 0.2, 0.01);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.isMaid() ? SoundEvents.WITCH_AMBIENT : SoundEvents.ZOMBIE_VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ZOMBIE_VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_VILLAGER_DEATH;
    }
}
