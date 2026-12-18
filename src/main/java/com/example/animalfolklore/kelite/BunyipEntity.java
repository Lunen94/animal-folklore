package com.example.animalfolklore.kelite;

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
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;

/**
 * 부니입 (호주 원주민 설화) — 늪과 강 어귀에 숨어 사는, 바다표범 같은 몸에 개 얼굴과 엄니를 가진 물가의 괴물. 엘리트 적대, 체력 140 · 방어 6 · 공격 12.
 * (원주민 설화라 신성한 요소는 빼고 물가 괴물로서의 모습만 쓴다.) 물속에서 숨 쉬고 헤엄친다.
 * 8초마다 울부짖어 10블록 안 상대를 겁먹게 한다(나약함 Ⅰ·구속 Ⅰ 3초) — 그 직후 덮친다. 드롭: 부니입의 가죽.
 */
public class BunyipEntity extends Monster {
    private int roar = 100;

    public BunyipEntity(EntityType<? extends BunyipEntity> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 130.0).add(Attributes.ARMOR, 6.0)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0).add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0).add(Attributes.ATTACK_DAMAGE, 10.0).add(Attributes.FOLLOW_RANGE, 28.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        LivingEntity t = this.getTarget();
        if (--this.roar > 0 || t == null || this.distanceToSqr(t) > 10 * 10) return;
        this.roar = 160;
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2.0f, 0.5f);
        level.sendParticles(this.isInWater() ? ParticleTypes.BUBBLE_COLUMN_UP : ParticleTypes.CLOUD, this.getX(), this.getY() + 1.0, this.getZ(), 20, 0.6, 0.4, 0.6, 0.05);
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(10.0))) {
            p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0), this);
            p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 0), this);
            com.example.animalfolklore.combat.Patterns.hitWeak(level, this, p);   // 약패턴
            Kfolk.tell(p, "bunyip.roar", ChatFormatting.DARK_GREEN);
        }
        Vec3 to = t.position().subtract(this.position()).normalize();
        this.setDeltaMovement(to.x * 1.0, 0.35, to.z * 1.0);
        this.hurtMarked = true;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.POLAR_BEAR_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.POLAR_BEAR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.POLAR_BEAR_DEATH;
    }
}
