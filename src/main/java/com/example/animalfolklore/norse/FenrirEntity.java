package com.example.animalfolklore.norse;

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
import com.example.animalfolklore.effect.BleedingEffect;
import net.minecraft.world.BossEvent;

/**
 * 펜리르 (북유럽) — 신들이 글레이프니르로 묶어 두었던 거대한 늑대. 끊어진 사슬을 두르고 있다. 중간보스, 체력 560 · 방어 12 · 공격 20.
 * 글레이프니르 조각을 쓰면 묶였던 그가 풀려 나온다. 물면 출혈 2겹, 5초마다 4~14블록 상대에게 덮치고(착지 3블록 충격 8 피해),
 * 10초마다 울부짖어 16블록 안 상대에게 구속 Ⅱ·나약함 Ⅰ 3초. 드롭: 펜리르의 송곳니 (로키를 부르는 재료).
 */
public class FenrirEntity extends NorseBoss {
    private int leap = 80, howl = 160;
    // 기본 공격 24: 약패턴 = 12, 덮치기 = 큰 패턴 ×1.4
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(18, 5);
    /** 발악: 해를 삼키는 입 — 아홉 아가리 (체력 25%, 6초, 반칸형). 이빨 사이 흰 원 안이면 무사 */
    private final com.example.animalfolklore.combat.Desperation desperation = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.fenrir.0", 0.25f, 6, com.example.animalfolklore.combat.Desperation.Kind.HALF, 26)
            .onStart((l, b, left, total) -> this.fenrirSpots(l))
            .onTick((l, b, left, total) -> {
                if (left % 4 == 0) for (int i = 0; i < 4; i++) {
                    double a = i * Math.PI / 2;
                    com.example.animalfolklore.combat.Desperation.drawCircle(l, b.position().add(Math.cos(a) * 12, 0, Math.sin(a) * 12), 6, new net.minecraft.core.particles.DustParticleOptions(0x600000, 1.8f));
                }
            });
    {
        this.desperation.safe(com.example.animalfolklore.combat.Desperation.inSpots(this.desperation));
    }

    private void fenrirSpots(ServerLevel l) {
        this.desperation.pickSpots(l, this, 4, 5, 20, 2.0);
    }

    public FenrirEntity(EntityType<? extends FenrirEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.WHITE);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(850, 14, 24, 0.33).add(Attributes.ARMOR_TOUGHNESS, 5.0)
                .add(Attributes.SCALE, 2.1);   // 온몸이 보이는 크기 (2026-12-24, 예전 4.2)
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.isSealed()) return;   // 글레이프니르에 묶인 동안엔 덮치기·울부짖기를 못 한다
        LivingEntity t = this.getTarget();
        if (t == null) return;
        if (this.desperation.tick(level, this)) return;
        if (Cue.busy(this)) return;   // 덮치려고 웅크린 중
        if (--this.leap <= 0 && this.bigGate.ready(this.tickCount) && this.onGround() && this.inRange(t, 4 * this.reach(), 14 * this.reach())) {
            this.leap = 100;
            this.bigGate.bigUsed(this.tickCount);
            Vec3 to = t.position().subtract(this.position()).multiply(1, 0, 1).normalize();
            Cue.line(level, this, this.position(), to, 15.0, this.getBbWidth() + 2.0, 18, Cue.DANGER);
            Cue.warn(level, this, true);
            Cue.after(level, this, 18, true, () -> {
                this.setDeltaMovement(to.x * 1.4, 0.6, to.z * 1.4);
                this.hurtMarked = true;
                this.playSound(SoundEvents.RAVAGER_ROAR, 1.5f, 1.2f);
                Cue.circle(level, this, 3.0 * this.reach() + this.getBbWidth() * 0.5, 15, Cue.DANGER);
            });
            return;
        }
        if (this.leap == 85) {
            Cue.impact(level, this, this.position(), 3.0 * this.reach() + this.getBbWidth() * 0.5, 1.8f, Cue.EARTH);
            level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 3, 1.0, 0.1, 1.0, 0.0);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.0 * this.reach()), e -> e != this && e.isAlive())) {
                com.example.animalfolklore.combat.BossElement.extra(level, e, com.example.animalfolklore.combat.BossElement.METAL.by(level, this), 14.0f);
                if (e.isAlive()) com.example.animalfolklore.combat.Patterns.hitBig(level, this, e, 1.4f);
            }
        }
        if (--this.howl <= 0) {
            this.howl = 200;
            this.bigGate.weakUsed();
            Cue.circle(level, this, 16.0 * this.reach(), 20, Cue.WATER);
            Cue.pose(this, com.example.animalfolklore.combat.BossPosePayload.ROAR, 20);
            Cue.after(level, this, 20, true, () -> {
                        level.playSound(null, this.getX(), this.getY(), this.getZ(), com.example.animalfolklore.legend.LegendRegistry.WEREWOLF_HOWL.get(), SoundSource.HOSTILE, 3.0f, 0.5f);
            for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(16.0 * this.reach()))) {
                p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), this);
                p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0), this);
                com.example.animalfolklore.combat.Patterns.hitWeak(level, this, p);
            }
            });
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (target instanceof LivingEntity l) com.example.animalfolklore.combat.BossElement.extra(level, l, com.example.animalfolklore.combat.BossElement.METAL.by(level, this), 6.0f);   // 쇠 이빨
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

    /** 몸은 줄었지만 기술 범위는 덜 줄인다. */
    @Override
    protected double reachFactor() {
        return 0.9;
    }
}
