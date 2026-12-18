package com.example.animalfolklore.beast;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 모켈레음벰베 (콩고 분지 설화) — "강물을 멈추게 하는 자". 긴 목과 긴 꼬리를 가진 코끼리만 한 짐승으로, 풀만 먹지만
 * 자기 물에 들어온 하마·카누를 뒤집어 죽인다고 한다. 상급 엘리트 (텃세).
 * <ul>
 *   <li>늪·맹그로브 늪·정글의 강가에 산다. 뭍에서는 건드리지 않으면 덤비지 않지만, <b>자기 곁 12블록 물에 들어오거나 배를 타면</b> 덤빈다.</li>
 *   <li><b>배 뒤집기</b>: 배를 탄 상대를 들이받아 배에서 떨어뜨리고 배를 내동댕이친다.</li>
 *   <li><b>꼬리 휘두르기</b> (5초마다, 6블록): 둘레 모두 피해 10 + 크게 밀쳐 냄. <b>짓밟기</b>: 뭍에서 4블록 안 피해 8 + 구속 II.</li>
 *   <li>물에서 1초마다 체력 2 회복, 숨 쉬지 않아도 된다.</li>
 * </ul>
 */
public class MokeleEntity extends Monster {
    private int sweepCooldown = 100;
    private int stompCooldown = 80;

    public MokeleEntity(EntityType<? extends MokeleEntity> type, Level level) {
        super(type, level);
        this.xpReward = 40;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 360.0)
                .add(Attributes.ARMOR, 12.0)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.ATTACK_DAMAGE, 14.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 1.5)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        // 자기 물을 지킨다: 물에 들어오거나 배를 탄 사람
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                (t, level) -> (t.isInWater() || t.getVehicle() instanceof AbstractBoat) && t.distanceToSqr(this) < 12 * 12));
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.isInWater() && this.tickCount % 20 == 0) this.heal(2.0f);
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive()) return;
        double d = this.distanceToSqr(t);

        // 배 뒤집기
        if (t.getVehicle() instanceof AbstractBoat boat && d < 5 * 5) {
            t.stopRiding();
            Vec3 away = boat.position().subtract(this.position()).multiply(1, 0, 1).normalize();
            boat.setDeltaMovement(away.x * 1.5, 0.9, away.z * 1.5);
            boat.hurtMarked = true;
            t.hurtServer(level, this.damageSources().mobAttack(this), com.example.animalfolklore.combat.Patterns.weak(this));
            level.sendParticles(ParticleTypes.SPLASH, boat.getX(), boat.getY() + 0.5, boat.getZ(), 60, 1.0, 0.5, 1.0, 0.3);
            level.playSound(null, boat.getX(), boat.getY(), boat.getZ(), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 2.0f, 0.6f);
            if (t instanceof ServerPlayer p) {
                p.displayClientMessage(Component.translatable("message.animalfolklore.mokele_mbembe.capsize").withStyle(ChatFormatting.DARK_GREEN), true);
            }
        }
        if (--this.sweepCooldown <= 0 && d < 6 * 6) {
            this.sweepCooldown = 100;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 2.0f, 0.4f);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX(), this.getY() + 1.0, this.getZ(), 8, 2.5, 0.3, 2.5, 0.0);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.0, 1.0, 4.0), e -> e != this && e.isAlive())) {
                if (e.hurtServer(level, this.damageSources().mobAttack(this), com.example.animalfolklore.combat.Patterns.weak(this))) {
                    Vec3 away = e.position().subtract(this.position()).multiply(1, 0, 1).normalize();
                    e.push(away.x * 1.4, 0.4, away.z * 1.4);
                    e.hurtMarked = true;
                }
            }
        }
        if (--this.stompCooldown <= 0 && d < 4 * 4 && this.onGround() && !this.isInWater()) {
            this.stompCooldown = 120;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_STEP, SoundSource.HOSTILE, 3.0f, 0.5f);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(this.blockPosition().below())),
                    this.getX(), this.getY() + 0.1, this.getZ(), 50, 2.0, 0.1, 2.0, 0.2);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.0, 0.5, 3.0), e -> e != this && e.onGround())) {
                if (e.hurtServer(level, this.damageSources().mobAttack(this), com.example.animalfolklore.combat.Patterns.weak(this))) {
                    e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), this);
                }
            }
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) level.playSound(null, this.getX(), this.getY(), this.getZ(), BeastRegistry.MOKELE_BELLOW.get(), SoundSource.HOSTILE, 2.0f, 1.1f);
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return BeastRegistry.MOKELE_BELLOW.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 2.5f;
    }
}
