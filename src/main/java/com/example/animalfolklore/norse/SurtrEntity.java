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
import net.minecraft.world.BossEvent;

/**
 * 수르트 (북유럽) — 불의 나라 무스펠헤임을 지키다 라그나로크에 불꽃 검으로 세상을 태운 거인. 중간보스, 체력 600 · 방어 14 · 공격 20.
 * 무스펠의 불씨 지팡이를 쓰면 불러낸다. 6초마다 불꽃 검을 휘둘러 앞쪽 7블록 부채꼴을 태운다(10 피해 + 불 6초),
 * 15초마다 무스펠의 불꽃 졸개 둘을 불러낸다(곁에 넷까지). 드롭: 수르트의 불꽃 검 조각 (니드호그를 부르는 재료).
 */
public class SurtrEntity extends NorseBoss {
    private int swing = 80, call = 200;

    public SurtrEntity(EntityType<? extends SurtrEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.RED);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(900, 16, 25, 0.25).add(Attributes.ARMOR_TOUGHNESS, 6.0).add(Attributes.ARMOR_TOUGHNESS, 6.0)
                .add(Attributes.SCALE, 2.6);   // 배만 한 거인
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
        if (!(this.level() instanceof ServerLevel level)) return;
        LivingEntity t = this.getTarget();
        if (t == null) return;
        if (--this.swing <= 0 && this.inRange(t, 0 * this.reach(), 7 * this.reach())) {
            this.swing = 120;
            this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            Vec3 face = t.position().subtract(this.position()).multiply(1, 0, 1).normalize();
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(7.0 * this.reach()), e -> e != this && !(e instanceof MuspelMinionEntity))) {
                Vec3 to = e.position().subtract(this.position()).multiply(1, 0, 1).normalize();
                if (to.dot(face) > 0.4 && e.hurtServer(level, this.damageSources().mobAttack(this), 10.0f)) e.igniteForSeconds(6.0f);
            }
            for (int i = 1; i <= 7; i++) level.sendParticles(ParticleTypes.FLAME, this.getX() + face.x * i, this.getY() + 1.0, this.getZ() + face.z * i, 8, 0.8, 0.4, 0.8, 0.02);
            this.playSound(SoundEvents.BLAZE_SHOOT, 2.0f, 0.5f);
        }
        if (--this.call <= 0) {
            this.call = 300;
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
}
