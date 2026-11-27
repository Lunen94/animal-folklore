package com.example.animalfolklore.kfolk;

import com.example.animalfolklore.registry.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * 거대 구렁이 (한국) — 집을 지키던 업구렁이가 오래 묵어 커진 것. 일반급 적대, 체력 30.
 * 몸으로 감으면 속박 2초(이동 불가). 10~20분마다 허물을 벗어 바닥에 남긴다(거대 구렁이의 허물).
 * 거대 지네·거대 두꺼비와 원수.
 */
public class GiantSerpentEntity extends GiantVerminEntity {
    private int shedIn;

    public GiantSerpentEntity(EntityType<? extends GiantSerpentEntity> type, Level level) {
        super(type, level);
        this.shedIn = 12000 + this.random.nextInt(12000);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level() instanceof ServerLevel level && --this.shedIn <= 0) {
            this.shedIn = 12000 + this.random.nextInt(12000);
            this.spawnAtLocation(level, KfolkRegistry.SERPENT_SLOUGH.get().getDefaultInstance());
            this.playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.0f, 0.6f);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(ModEffects.BINDING, 40, 0), this);
            if (this.rivalBonus(living) > 1) living.hurtServer(level, this.damageSources().mobAttack(this), 2.0f);
        }
        return hit;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("ShedIn", this.shedIn);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.shedIn = in.getIntOr("ShedIn", 12000);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.LLAMA_SPIT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.5f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.TURTLE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.TURTLE_DEATH;
    }
}
