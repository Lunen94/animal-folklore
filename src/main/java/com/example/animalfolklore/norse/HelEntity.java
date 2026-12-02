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
 * 헬 (북유럽) — 로키의 딸, 저승의 여왕. 몸의 반은 산 사람, 반은 썩은 시체다. 중간보스, 체력 540 · 방어 12 · 공격 16.
 * 헬의 부름(가름의 핏빛 목줄로 만든다)을 쓰면 불러낸다. 12초마다 헬의 망자 셋을 불러내고(곁에 여섯까지),
 * 6초마다 3~16블록 상대의 생기를 빨아들인다(8 피해 + 시듦 4초, 준 만큼 회복). 드롭: 헬의 반쪽 왕관 (로키를 부르는 재료).
 */
public class HelEntity extends NorseBoss {
    private int drain = 80, call = 120;

    public HelEntity(EntityType<? extends HelEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.PURPLE);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(540, 12, 16, 0.24)
                .add(Attributes.SCALE, 5.2);   // 배만 한 거인
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.tickCount % 4 == 0) level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 1.0, this.getZ(), 1, 0.4, 0.8, 0.4, 0.01);
        LivingEntity t = this.getTarget();
        if (t == null) return;
        if (--this.drain <= 0 && this.inRange(t, 3 * this.reach(), 16 * this.reach())) {
            this.drain = 120;
            this.line(level, t.getEyePosition(), this.getEyePosition(), ParticleTypes.SCULK_SOUL, 16);
            float before = t.getHealth();
            t.hurtServer(level, this.damageSources().indirectMagic(this, this), 8.0f);
            t.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0), this);
            this.heal(Math.max(2.0f, before - t.getHealth()));
            this.playSound(SoundEvents.SOUL_ESCAPE.value(), 2.0f, 0.5f);
        }
        if (--this.call <= 0) {
            this.call = 240;
            if (this.countNear(level, NorseRegistry.HEL_DEAD.get(), 24) < 6) {
                for (int i = 0; i < 3; i++) this.summonMinion(level, NorseRegistry.HEL_DEAD.get(), t);
            }
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.WITCH_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return 0.6f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITCH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITCH_DEATH;
    }
}
