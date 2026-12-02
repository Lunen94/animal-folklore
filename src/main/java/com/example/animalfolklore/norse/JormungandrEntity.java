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
import net.minecraft.tags.FluidTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.material.FluidState;

/**
 * 요르문간드 (북유럽) — 바다를 한 바퀴 감고 제 꼬리를 문 세계뱀. 네더에서는 용암 바다에서 솟는다. 중간보스, 체력 520 · 방어 12 · 공격 16.
 * 황소 머리 미끼를 용암 가까이에서 쓰면 불러낸다. 용암 위를 땅처럼 다닌다. 물면 휘감아 속박 3초,
 * 5초마다 4~16블록 상대에게 독을 뿜고(8 피해 + 독 Ⅱ 5초), 체력이 절반 아래면 꼬리로 주위 5블록을 휩쓴다(10 피해 + 넉백).
 * 드롭: 요르문간드의 비늘 (니드호그를 부르는 재료).
 */
public class JormungandrEntity extends NorseBoss {
    private int spit = 60, sweep = 160;

    public JormungandrEntity(EntityType<? extends JormungandrEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.GREEN);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(520, 12, 16, 0.26)
                .add(Attributes.SCALE, 3.4);   // 배만 한 거인
    }

    @Override
    public boolean canStandOnFluid(FluidState fluid) {
        return fluid.is(FluidTags.LAVA);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        LivingEntity t = this.getTarget();
        if (--this.spit <= 0 && this.inRange(t, 4 * this.reach(), 16 * this.reach())) {
            this.spit = 100;
            this.line(level, this.getEyePosition(), t.getEyePosition(), ParticleTypes.ITEM_SLIME, 14);
            t.hurtServer(level, this.damageSources().mobProjectile(this, this), 8.0f);
            t.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), this);
            this.playSound(SoundEvents.LLAMA_SPIT, 2.0f, 0.4f);
        }
        if (this.getHealth() < this.getMaxHealth() * 0.5f && --this.sweep <= 0 && t != null) {
            this.sweep = 140;
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX(), this.getY() + 1.0, this.getZ(), 10, 3.0, 0.3, 3.0, 0.0);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(5.0 * this.reach()), e -> e != this)) {
                if (e.hurtServer(level, this.damageSources().mobAttack(this), 10.0f)) e.knockback(1.5, this.getX() - e.getX(), this.getZ() - e.getZ());
            }
            this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0f, 0.4f);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l) l.addEffect(new MobEffectInstance(ModEffects.BINDING, 60, 0), this);
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.ELDER_GUARDIAN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ELDER_GUARDIAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ELDER_GUARDIAN_DEATH;
    }
}
