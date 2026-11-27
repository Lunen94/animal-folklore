package com.example.animalfolklore.norse;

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
import com.example.animalfolklore.kelite.EliteVisual;
import net.minecraft.world.BossEvent;

/**
 * 로키 (북유럽) — 모습을 바꾸는 꾀많은 신. 라그나로크에 나글파르를 이끌고 온다. 사방신급, 체력 1400 · 방어 16 · 공격 20.
 * 헬과 펜리르를 쓰러뜨려 얻은 재료로 만든 "로키의 결박"을 나글파르 키 곁에서 쓰면 불러낸다.
 * 15초마다 모습을 바꾼다 — 불꽃(4초마다 불줄기 10 피해 + 불), 속임수(3초마다 등 뒤로 순간이동, 잠깐 투명해지고 눈가림),
 * 늑대(빨라지고 물면 출혈 2겹). 드롭: 로키의 변신 가면.
 */
public class LokiEntity extends NorseBoss implements EliteVisual {
    private static final EntityDataAccessor<Integer> DATA_FORM = SynchedEntityData.defineId(LokiEntity.class, EntityDataSerializers.INT);
    public static final int FLAME = 0, TRICK = 1, WOLF = 2;
    private int shift = 300, act = 60;

    public LokiEntity(EntityType<? extends LokiEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.GREEN);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(1400, 16, 20, 0.3);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FORM, FLAME);
    }

    @Override
    public int visualForm() {
        return this.entityData.get(DATA_FORM);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        LivingEntity t = this.getTarget();
        if (t == null) return;
        if (--this.shift <= 0) {
            this.shift = 300;
            this.entityData.set(DATA_FORM, (this.visualForm() + 1) % 3);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.0, this.getZ(), 30, 0.5, 1.0, 0.5, 0.05);
            this.playSound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 2.0f, 0.8f);
        }
        if (this.visualForm() == WOLF) this.getNavigation().setSpeedModifier(1.5);
        if (--this.act > 0) return;
        switch (this.visualForm()) {
            case FLAME -> {
                this.act = 80;
                if (this.inRange(t, 2, 18)) {
                    this.line(level, this.getEyePosition(), t.getEyePosition(), ParticleTypes.FLAME, 18);
                    if (t.hurtServer(level, this.damageSources().indirectMagic(this, this), 10.0f)) t.igniteForSeconds(5.0f);
                    this.playSound(SoundEvents.BLAZE_SHOOT, 2.0f, 0.8f);
                }
            }
            case TRICK -> {
                this.act = 60;
                Vec3 back = t.getViewVector(1.0f).multiply(1, 0, 1).normalize().scale(-2.5);
                level.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 1.0, this.getZ(), 30, 0.4, 0.8, 0.4, 0.3);
                this.teleportTo(t.getX() + back.x, t.getY(), t.getZ() + back.z);
                this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 40, 0, false, false));
                t.addEffect(new MobEffectInstance(ModEffects.BLINDFOLD, 40, 0), this);
                this.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.5f, 0.8f);
            }
            default -> this.act = 40;
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && this.visualForm() == WOLF && target instanceof LivingEntity l) {
            BleedingEffect.apply(l, 160, this);
            BleedingEffect.apply(l, 160, this);
        }
        return hit;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("Form", this.visualForm());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.entityData.set(DATA_FORM, in.getIntOr("Form", FLAME));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.ILLUSIONER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ILLUSIONER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ILLUSIONER_DEATH;
    }
}
