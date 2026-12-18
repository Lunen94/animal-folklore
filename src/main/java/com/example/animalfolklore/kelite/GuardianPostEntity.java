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
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * 천하대장군 · 지하여장군 (한국) — 마을 어귀를 지키는 장승 한 쌍. 엘리트 중립, 체력 150 · 방어 8 · 공격 12. 둘이 함께 나온다.
 * 움직이지 못하고 밀리지 않는다. 늘 위압감을 두른다: 8블록 안 플레이어는 구속 Ⅰ. 건드리면 둘 다 성을 내어
 * 3초마다 눈빛(6 피해), 2초마다 위압감 피해(2). 드롭: 대장군·여장군의 오래된 얼굴 조각.
 */
public class GuardianPostEntity extends Monster {
    private int glare = 60;

    public GuardianPostEntity(EntityType<? extends GuardianPostEntity> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 130.0).add(Attributes.ARMOR, 8.0)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0).add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.ATTACK_DAMAGE, 10.0).add(Attributes.FOLLOW_RANGE, 16.0);
    }

    private EntityType<?> partnerType() {
        return this.getType() == KeliteRegistry.JIHA.get() ? KeliteRegistry.CHEONHA.get() : KeliteRegistry.JIHA.get();
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        SpawnGroupData out = super.finalizeSpawn(level, difficulty, reason, data);
        if (reason == EntitySpawnReason.NATURAL && this.partnerType().create(level.getLevel(), EntitySpawnReason.EVENT) instanceof GuardianPostEntity mate) {
            mate.snapTo(this.getX() + 3, this.getY(), this.getZ(), this.getYRot(), 0);
            if (level.noCollision(mate)) level.addFreshEntity(mate);
        }
        return out;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0f, 1.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(double x, double y, double z) {
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean r = super.hurtServer(level, source, amount);
        if (source.getEntity() instanceof LivingEntity attacker) {
            for (GuardianPostEntity g : level.getEntitiesOfClass(GuardianPostEntity.class, this.getBoundingBox().inflate(16.0))) {
                if (g.getTarget() == null) g.setTarget(attacker);
            }
        }
        return r;
    }

    @Override
    public void aiStep() {
        this.setDeltaMovement(0, Math.min(0, this.getDeltaMovement().y), 0);
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        LivingEntity t = this.getTarget();
        if (this.tickCount % 20 == 0) {
            for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(8.0), p -> !p.isCreative() && !p.isSpectator())) {
                p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 0, false, false, true), this);
                if (t != null && this.tickCount % 40 == 0) p.hurtServer(level, this.damageSources().indirectMagic(this, this), 2.0f);
            }
            if (t != null) level.sendParticles(ParticleTypes.ANGRY_VILLAGER, this.getX(), this.getEyeY() + 0.8, this.getZ(), 1, 0.3, 0.2, 0.3, 0.0);
        }
        if (--this.glare > 0 || t == null || !t.isAlive() || this.distanceToSqr(t) > 16 * 16 || !this.hasLineOfSight(t)) return;
        this.glare = 60;
        Vec3 eye = this.getEyePosition(), to = t.getEyePosition().subtract(eye);
        for (int i = 1; i <= 14; i++) {
            Vec3 p = eye.add(to.scale(i / 14.0));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
        }
        if (t.hurtServer(level, this.damageSources().indirectMagic(this, this), com.example.animalfolklore.combat.Patterns.weak(this)))   // 약패턴: 눈빛
            t.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0), this);
        level.playSound(null, this.getX(), this.getEyeY(), this.getZ(), SoundEvents.WOOD_HIT, SoundSource.HOSTILE, 1.5f, 0.5f);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WOOD_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOOD_BREAK;
    }
}
