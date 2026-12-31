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
import net.minecraft.world.BossEvent;

/**
 * 수르트 (북유럽) — 불의 나라 무스펠헤임을 지키다 라그나로크에 불꽃 검으로 세상을 태운 거인. 중간보스, 체력 600 · 방어 14 · 공격 20.
 * 무스펠의 불씨 지팡이를 쓰면 불러낸다. 6초마다 불꽃 검을 휘둘러 앞쪽 7블록 부채꼴을 태운다(10 피해 + 불 6초),
 * 15초마다 무스펠의 불꽃 졸개 둘을 불러낸다(곁에 넷까지). 드롭: 수르트의 불꽃 검 조각 (니드호그를 부르는 재료).
 */
public class SurtrEntity extends NorseBoss {
    private int swing = 80, call = 200, smashWind;
    // 기본 공격 25: 약패턴 = 12.5, 화염 내려찍기 = 큰 패턴 ×1.5
    private static final float WEAK = 12.5f;
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(18, 5);
    private final com.example.animalfolklore.arena.ArenaDevices devices = new com.example.animalfolklore.arena.ArenaDevices();
    /** 발악: 라그나로크의 불 — 세계를 태우는 검 (체력 30%, 9초, 전멸형). 땅속(머리 위 세 칸)이나 깊은 물속이면 무사 */
    private final com.example.animalfolklore.combat.Desperation desperation = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.surtr.0", 0.3f, 9, com.example.animalfolklore.combat.Desperation.Kind.WIPE, 40)
            .devices(this.devices, com.example.animalfolklore.arena.GimmickPadBlock.Kind.SHELTER)
            .safe(com.example.animalfolklore.combat.Desperation.covered(3).or(com.example.animalfolklore.combat.Desperation.underwater(3)))
            .onTick((l, b, left, total) -> {
                if (left % 2 == 0) l.sendParticles(ParticleTypes.FLAME, b.getX(), b.getY() + 6, b.getZ(), 6, 0.3, 2.5, 0.3, 0.05);
                if (left % 4 == 0) l.sendParticles(ParticleTypes.LAVA, b.getX(), b.getY() + 15, b.getZ(), 30, 20, 2, 20, 0);
            })
            .onEnd((l, b, left, total) -> l.sendParticles(ParticleTypes.EXPLOSION_EMITTER, b.getX(), b.getY() + 1, b.getZ(), 6, 12, 1, 12, 0));

    public SurtrEntity(EntityType<? extends SurtrEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.RED);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(900, 16, 25, 0.25).add(Attributes.ARMOR_TOUGHNESS, 6.0)
                .add(Attributes.SCALE, 1.45);   // 온몸이 보이는 크기 (2026-12-24, 예전 2.6)
    }

    /** 몸이 타오른다: 온몸 곳곳에서 불꽃이 솟고, 어깨·머리 위로 불길과 연기, 가끔 용암 방울이 떨어진다 (보는 쪽에서만 그림). */
    private void burnFx() {
        Level lv = this.level();
        double w = this.getBbWidth() * 0.5, h = this.getBbHeight();
        var r = this.getRandom();
        for (int i = 0; i < 6; i++) {                       // 온몸에서 솟는 불꽃
            double a = r.nextDouble() * Math.PI * 2, d = w * (0.6 + 0.4 * r.nextDouble());
            double y = this.getY() + h * r.nextDouble();
            lv.addParticle(r.nextInt(3) == 0 ? ParticleTypes.SMALL_FLAME : ParticleTypes.FLAME,
                    this.getX() + Math.cos(a) * d, y, this.getZ() + Math.sin(a) * d,
                    (r.nextDouble() - 0.5) * 0.02, 0.04 + r.nextDouble() * 0.06, (r.nextDouble() - 0.5) * 0.02);
        }
        for (int i = 0; i < 2; i++) {                       // 어깨·머리 위로 치솟는 불길
            lv.addParticle(ParticleTypes.FLAME, this.getX() + (r.nextDouble() - 0.5) * w * 1.6, this.getY() + h * (0.8 + 0.25 * r.nextDouble()),
                    this.getZ() + (r.nextDouble() - 0.5) * w * 1.6, 0.0, 0.1 + r.nextDouble() * 0.08, 0.0);
        }
        if (this.tickCount % 3 == 0) lv.addParticle(ParticleTypes.LARGE_SMOKE, this.getX() + (r.nextDouble() - 0.5) * w, this.getY() + h + 0.3,
                this.getZ() + (r.nextDouble() - 0.5) * w, 0.0, 0.06, 0.0);
        if (r.nextInt(6) == 0) lv.addParticle(ParticleTypes.DRIPPING_LAVA, this.getX() + (r.nextDouble() - 0.5) * w * 1.6, this.getY() + h * (0.3 + 0.5 * r.nextDouble()),
                this.getZ() + (r.nextDouble() - 0.5) * w * 1.6, 0.0, 0.0, 0.0);
        if (r.nextInt(10) == 0) lv.addParticle(ParticleTypes.LAVA, this.getX(), this.getY() + h * 0.6, this.getZ(), 0.0, 0.0, 0.0);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide()) {
            this.burnFx();
            return;
        }
        if (this.level() instanceof ServerLevel sl && this.lair() != null) this.devices.tick(sl, this, com.example.animalfolklore.arena.ArenaDevices.Layout.MUSPEL, this.lair().above());
        if (!(this.level() instanceof ServerLevel level)) return;
        this.setAct(this.smashWind > 0);
        LivingEntity t = this.getTarget();
        if (t == null) return;
        if (this.desperation.tick(level, this)) return;
        if (Cue.busy(this)) return;   // 검을 휘두르려는 중
        if (this.smashWind > 0) {   // 검을 두 손으로 머리 위에 든다
            this.getNavigation().stop();
            level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + this.getBbHeight() + 1, this.getZ(), 6, 0.4, 0.4, 0.4, 0.02);
            if (--this.smashWind == 0) {
                double r = 6.0 * this.reach();
                Cue.impact(level, this, this.position(), r + this.getBbWidth() * 0.5, 2.0f, Cue.FIRE);
                level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 6, r * 0.5, 0.3, r * 0.5, 0);
                level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.3, this.getZ(), 120, r * 0.6, 0.3, r * 0.6, 0.1);
                this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 3.0f, 0.6f);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 3, r), e -> e != this && e.isAlive() && !(e instanceof MuspelMinionEntity) && e.distanceTo(this) < r + this.getBbWidth() * 0.5)) {
                    if (com.example.animalfolklore.combat.Patterns.hitBig(level, this, e, 1.5f, com.example.animalfolklore.combat.BossElement.FIRE)) {
                        e.igniteForSeconds(6.0f);
                        e.setDeltaMovement(e.getDeltaMovement().add(0, 0.9, 0));
                        e.hurtMarked = true;
                    }
                }
            }
            return;
        }
        if (this.bigGate.ready(this.tickCount) && this.inRange(t, 0, 7 * this.reach())) {
            this.bigGate.bigUsed(this.tickCount);
            this.smashWind = 26;
            Cue.circle(level, this, 6.0 * this.reach() + this.getBbWidth() * 0.5, 26, Cue.FIRE);
            Cue.warn(level, this, true);
            this.playSound(SoundEvents.BLAZE_AMBIENT, 3.0f, 0.4f);
            return;
        }
        if (--this.swing <= 0 && this.inRange(t, 0 * this.reach(), 7 * this.reach())) {
            this.swing = 120;
            this.bigGate.weakUsed();
            Vec3 face = t.position().subtract(this.position()).multiply(1, 0, 1).normalize();
            Cue.cone(level, this, this.position(), face, 7.0 * this.reach() + this.getBbWidth() * 0.5, 66.0, 15, Cue.FIRE);
            Cue.after(level, this, 15, true, () -> {
            this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(7.0 * this.reach()), e -> e != this && !(e instanceof MuspelMinionEntity))) {
                Vec3 to = e.position().subtract(this.position()).multiply(1, 0, 1).normalize();
                if (to.dot(face) > 0.4 && e.hurtServer(level, com.example.animalfolklore.combat.BossElement.FIRE.by(level, this), WEAK)) e.igniteForSeconds(6.0f);
            }
            for (int i = 1; i <= 7; i++) level.sendParticles(ParticleTypes.FLAME, this.getX() + face.x * i, this.getY() + 1.0, this.getZ() + face.z * i, 8, 0.8, 0.4, 0.8, 0.02);
            this.playSound(SoundEvents.BLAZE_SHOOT, 2.0f, 0.5f);
            });
            return;
        }
        if (--this.call <= 0) {
            this.call = 300;
            this.bigGate.weakUsed();
            if (this.countNear(level, NorseRegistry.MUSPEL_MINION.get(), 24) < 4) {
                this.summonMinion(level, NorseRegistry.MUSPEL_MINION.get(), t);
                this.summonMinion(level, NorseRegistry.MUSPEL_MINION.get(), t);
            }
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) target.igniteForSeconds(6.0f);
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.BLAZE_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return 0.4f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BLAZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BLAZE_DEATH;
    }

    /** 몸은 줄었지만 기술 범위는 덜 줄인다. */
    @Override
    protected double reachFactor() {
        return 0.9;
    }
}
