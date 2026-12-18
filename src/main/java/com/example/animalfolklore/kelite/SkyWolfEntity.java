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

/**
 * 스콜 · 하티 (북유럽) — 해와 달을 쫓아 하늘을 달리는 두 늑대. 엘리트 적대, 체력 130 · 방어 6 · 공격 12. 네더에 산다. 불에 타지 않는다.
 * <ul>
 *   <li>스콜(해를 쫓는 늑대, 네더 황무지): 불을 두른다 — 1초마다 2.5블록 안 상대에게 불, 4초마다 불꽃을 끌며 돌진.</li>
 *   <li>하티(달을 쫓는 늑대, 영혼 모래 골짜기): 푸른 영혼 불꽃을 두르고 더 빠르다. 물면 불 + 구속 Ⅰ 2초.</li>
 * </ul>
 * 둘 중 하나가 맞으면 48블록 안의 다른 하나도 달려온다. 드롭: 스콜의 불꽃 털 / 하티의 푸른 털.
 */
public class SkyWolfEntity extends Monster {
    private int dash = 80;

    public SkyWolfEntity(EntityType<? extends SkyWolfEntity> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 120.0).add(Attributes.ARMOR, 6.0)
                .add(Attributes.ARMOR_TOUGHNESS, 1.0).add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.ATTACK_DAMAGE, 10.0).add(Attributes.FOLLOW_RANGE, 40.0);
    }

    public boolean isHati() {
        return this.getType() == KeliteRegistry.HATI.get();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        boolean hati = this.isHati();
        if (this.tickCount % 2 == 0) level.sendParticles(hati ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, this.getX(), this.getY() + 0.8, this.getZ(), 2, 0.4, 0.3, 0.6, 0.01);
        if (hati && this.getTarget() != null) this.getNavigation().setSpeedModifier(1.4);
        if (!hati && this.tickCount % 20 == 0) {
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(2.5), e -> e != this && !(e instanceof SkyWolfEntity))) e.igniteForSeconds(3.0f);
        }
        LivingEntity t = this.getTarget();
        if (hati || --this.dash > 0 || t == null || !this.onGround()) return;
        double d = this.distanceToSqr(t);
        if (d < 4 * 4 || d > 14 * 14) return;
        this.dash = 80;
        Vec3 to = t.position().subtract(this.position()).multiply(1, 0, 1).normalize();
        this.setDeltaMovement(to.x * 1.3, 0.3, to.z * 1.3);
        this.hurtMarked = true;
        level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.5, this.getZ(), 6, 0.3, 0.3, 0.3, 0.0);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l) {
            l.igniteForSeconds(4.0f);
            if (this.isHati()) l.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0), this);
        }
        return hit;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean r = super.hurtServer(level, source, amount);
        if (source.getEntity() instanceof LivingEntity attacker) {
            for (SkyWolfEntity w : level.getEntitiesOfClass(SkyWolfEntity.class, this.getBoundingBox().inflate(48.0), w -> w != this)) {
                if (w.getTarget() == null) w.setTarget(attacker);
            }
        }
        return r;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.getTarget() != null ? SoundEvents.FOX_AGGRO : SoundEvents.FOX_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.45f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.FOX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FOX_DEATH;
    }
}
