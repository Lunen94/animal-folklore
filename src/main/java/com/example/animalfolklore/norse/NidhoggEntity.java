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
 * 니드호그 (북유럽) — 세계수 이그드라실의 뿌리를 갉고 시체를 뜯는 독룡. 사방신급, 체력 1200 · 방어 18 · 공격 24.
 * 요르문간드와 수르트를 쓰러뜨려 얻은 재료로 만든 "갉힌 세계수 뿌리"를 쓰면 불러낸다. 공중을 떠다니며 싸운다.
 * 6초마다 독 숨결(앞쪽 10블록 부채꼴 10 피해 + 독 Ⅱ·시듦 5초), 10초마다 상대 주위에 뼈 조각을 쏟아붓고(다섯 군데 8 피해),
 * 8초마다 내리꽂혀 문다. 드롭: 니드호그의 독 비늘.
 */
public class NidhoggEntity extends NorseBoss {
    private int breath = 100, rain = 200, dive = 160, diving;

    public NidhoggEntity(EntityType<? extends NidhoggEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.GREEN);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(1200, 18, 24, 0.3).add(Attributes.FLYING_SPEED, 0.5);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 32.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive()) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.8));
            return;
        }
        this.getLookControl().setLookAt(t, 20, 20);
        Vec3 goal = this.diving > 0 ? t.position().add(0, 0.5, 0) : t.position().add(Math.sin(this.tickCount * 0.03) * 8, 6, Math.cos(this.tickCount * 0.03) * 8);
        Vec3 to = goal.subtract(this.position());
        double speed = this.diving > 0 ? 0.9 : 0.35;
        if (to.lengthSqr() > 1) this.setDeltaMovement(this.getDeltaMovement().scale(0.6).add(to.normalize().scale(speed * 0.4)));
        this.setYRot((float) (Math.atan2(to.z, to.x) * (180 / Math.PI)) - 90.0f);
        if (this.diving > 0 && --this.diving > 0 && this.distanceToSqr(t) < 3 * 3) {
            this.doHurtTarget(level, t);
            this.diving = 0;
        }
        if (--this.dive <= 0) {
            this.dive = 160;
            this.diving = 40;
            this.playSound(SoundEvents.ENDER_DRAGON_GROWL, 2.0f, 0.7f);
        }
        if (--this.breath <= 0 && this.inRange(t, 0, 12)) {
            this.breath = 120;
            Vec3 face = t.position().subtract(this.position()).normalize();
            for (int i = 1; i <= 10; i++) level.sendParticles(ParticleTypes.SNEEZE, this.getX() + face.x * i, this.getEyeY() + face.y * i, this.getZ() + face.z * i, 10, 0.6, 0.6, 0.6, 0.01);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(10.0), e -> e != this)) {
                if (e.position().subtract(this.position()).normalize().dot(face) > 0.6 && e.hurtServer(level, this.damageSources().indirectMagic(this, this), 10.0f)) {
                    e.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), this);
                    e.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0), this);
                }
            }
            this.playSound(SoundEvents.ENDER_DRAGON_SHOOT, 2.0f, 0.6f);
        }
        if (--this.rain <= 0) {
            this.rain = 200;
            for (int i = 0; i < 5; i++) {
                double x = t.getX() + this.random.nextInt(9) - 4, z = t.getZ() + this.random.nextInt(9) - 4;
                level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.BONE_BLOCK.defaultBlockState()), x, t.getY() + 0.5, z, 20, 0.5, 0.5, 0.5, 0.2);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(x - 1.5, t.getY() - 1, z - 1.5, x + 1.5, t.getY() + 3, z + 1.5), e -> e != this)) {
                    e.hurtServer(level, this.damageSources().mobAttack(this), 8.0f);
                }
            }
            this.playSound(SoundEvents.SKELETON_HURT, 2.0f, 0.4f);
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.ENDER_DRAGON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENDER_DRAGON_GROWL;
    }
}
