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
import net.minecraft.world.BossEvent;

/**
 * 펜리르 (북유럽) — 신들이 글레이프니르로 묶어 두었던 거대한 늑대. 끊어진 사슬을 두르고 있다. 중간보스, 체력 560 · 방어 12 · 공격 20.
 * 글레이프니르 조각을 쓰면 묶였던 그가 풀려 나온다. 물면 출혈 2겹, 5초마다 4~14블록 상대에게 덮치고(착지 3블록 충격 8 피해),
 * 10초마다 울부짖어 16블록 안 상대에게 구속 Ⅱ·나약함 Ⅰ 3초. 드롭: 펜리르의 송곳니 (로키를 부르는 재료).
 */
public class FenrirEntity extends NorseBoss {
    private int leap = 80, howl = 160;

    public FenrirEntity(EntityType<? extends FenrirEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.WHITE);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(850, 14, 24, 0.33).add(Attributes.ARMOR_TOUGHNESS, 5.0).add(Attributes.ARMOR_TOUGHNESS, 5.0)
                .add(Attributes.SCALE, 4.2);   // 거대한 늑대 (예전 6배의 0.7)
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.isSealed()) return;   // 글레이프니르에 묶인 동안엔 덮치기·울부짖기를 못 한다
        LivingEntity t = this.getTarget();
        if (t == null) return;
        if (--this.leap <= 0 && this.onGround() && this.inRange(t, 4 * this.reach(), 14 * this.reach())) {
            this.leap = 100;
            Vec3 to = t.position().subtract(this.position()).multiply(1, 0, 1).normalize();
            this.setDeltaMovement(to.x * 1.4, 0.6, to.z * 1.4);
            this.hurtMarked = true;
            this.playSound(SoundEvents.RAVAGER_ROAR, 1.5f, 1.2f);
        }
        if (this.leap == 85) {
            level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 3, 1.0, 0.1, 1.0, 0.0);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.0 * this.reach()), e -> e != this)) e.hurtServer(level, this.damageSources().mobAttack(this), 8.0f);
        }
        if (--this.howl <= 0) {
            this.howl = 200;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), com.example.animalfolklore.legend.LegendRegistry.WEREWOLF_HOWL.get(), SoundSource.HOSTILE, 3.0f, 0.5f);
            for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(16.0 * this.reach()))) {
                p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), this);
                p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0), this);
            }
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l) {
            BleedingEffect.apply(l, 160, this);
            BleedingEffect.apply(l, 160, this);
        }
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.FOX_AGGRO;
    }

    @Override
    public float getVoicePitch() {
        return 0.3f;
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
