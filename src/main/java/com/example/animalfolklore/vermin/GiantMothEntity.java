package com.example.animalfolklore.vermin;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * 거대 나방 — 날개를 펴면 사람 팔 길이만 한 독나방. 일반급 적대, 체력 14, 느리게 펄럭인다.
 * 부딪히면 날개 가루가 흩날려 피해 2 + 독 Ⅰ 3초 + 멀미 3초. 날 때 늘 희미한 가루를 떨어뜨린다. 드롭: 거대 나방의 독날개.
 */
public class GiantMothEntity extends FlyingVerminEntity {
    private static final int DUST = 0xB9A98A;

    public GiantMothEntity(EntityType<? extends GiantMothEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 14.0).add(Attributes.FLYING_SPEED, 0.4)
                .add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.ATTACK_DAMAGE, 2.0).add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected int biteInterval() {
        return 30;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level() instanceof ServerLevel level && this.tickCount % 6 == 0) {
            level.sendParticles(new DustParticleOptions(DUST, 0.7f), this.getX(), this.getY() + 0.3, this.getZ(), 1, 0.4, 0.1, 0.4, 0.0);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l) {
            l.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), this);
            l.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 60, 0), this);
            level.sendParticles(new DustParticleOptions(DUST, 1.0f), l.getX(), l.getY(0.7), l.getZ(), 14, 0.4, 0.3, 0.4, 0.0);
        }
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PHANTOM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PHANTOM_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.4f;
    }
}
