package com.example.animalfolklore.nightfolk;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 달걀귀신 (한국 설화) — 흰 소복에 긴 머리, 그런데 돌아보면 얼굴에 눈·코·입이 하나도 없이 달걀처럼 매끈한 귀신.
 * 그 얼굴을 보면 놀라 죽는다고 한다. 일반급 적대.
 * <ul>
 *   <li>평소엔 사람에게 <b>등을 돌린 채</b> 흐느끼며 서성인다 (사람 쪽을 보지 않으려 한다). 먼저 덤비지 않는다.</li>
 *   <li>4블록 안으로 다가오거나 때리면 <b>휙 돌아본다</b>: 비명과 함께, 10블록 안에서 그 얼굴을 보고 있던 사람은
 *       <b>소스라침</b> (어둠 3초, 구속 II 3초, 멀미 5초). 그 뒤로는 덤벼든다.</li>
 *   <li>덤비는 동안에도 8초마다 얼굴을 마주 본 사람을 다시 소스라치게 한다. 40초 동안 상대가 없으면 다시 돌아선다.</li>
 *   <li>발이 땅에 닿지 않아 떨어져도 다치지 않는다.</li>
 * </ul>
 */
public class EggGhostEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_TURNED = SynchedEntityData.defineId(EggGhostEntity.class, EntityDataSerializers.BOOLEAN);
    static final double TURN_DISTANCE = 4.0;
    static final double FRIGHT_RANGE = 10.0;

    private int frightCooldown;
    private int calmTicks;

    public EggGhostEntity(EntityType<? extends EggGhostEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TURNED, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true) {
            @Override
            public boolean canUse() {
                return EggGhostEntity.this.isTurned() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return EggGhostEntity.this.isTurned() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.5));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    public boolean isTurned() {
        return this.entityData.get(DATA_TURNED);
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    /** 휙 돌아본다. */
    private void turn(ServerLevel level, @Nullable LivingEntity toward) {
        this.calmTicks = 0;
        if (this.isTurned()) return;
        this.entityData.set(DATA_TURNED, true);
        if (toward != null) {
            this.setTarget(toward);
            this.lookAt(toward, 360.0f, 60.0f);
            this.setYBodyRot(this.getYRot());
            this.setYHeadRot(this.getYRot());
        }
        level.playSound(null, this.getX(), this.getY(), this.getZ(), NightfolkRegistry.EGG_GHOST_SCREAM.get(), SoundSource.HOSTILE, 2.0f, 1.0f);
        this.fright(level);
    }

    /** 얼굴을 마주 본 사람을 소스라치게 한다. */
    private void fright(ServerLevel level) {
        this.frightCooldown = 160;
        Vec3 face = this.getEyePosition();
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(FRIGHT_RANGE), pl -> pl.isAlive() && !pl.isSpectator())) {
            Vec3 toFace = face.subtract(p.getEyePosition()).normalize();
            if (p.getViewVector(1.0f).dot(toFace) < 0.85 || !p.hasLineOfSight(this)) continue;
            p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0), this);
            p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), this);
            p.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 100, 0), this);
            if (p instanceof ServerPlayer sp) {
                sp.displayClientMessage(Component.translatable("message.animalfolklore.egg_ghost.fright").withStyle(ChatFormatting.WHITE), true);
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.frightCooldown > 0) this.frightCooldown--;
        if (this.tickCount % 6 == 0) {
            level.sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY() + 0.3, this.getZ(), 2, 0.3, 0.2, 0.3, 0.0);
        }

        if (!this.isTurned()) {
            Player near = level.getNearestPlayer(this, 16.0);
            if (near == null || near.isSpectator() || near.isCreative()) return;
            if (this.distanceToSqr(near) < TURN_DISTANCE * TURN_DISTANCE) {
                this.turn(level, near);
                return;
            }
            // 사람에게 등을 돌린다
            double dx = this.getX() - near.getX(), dz = this.getZ() - near.getZ();
            float away = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0f;
            this.setYRot(away);
            this.setYBodyRot(away);
            this.setYHeadRot(away);
            return;
        }

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            if (++this.calmTicks > 800) {
                this.entityData.set(DATA_TURNED, false);
                this.calmTicks = 0;
            }
            return;
        }
        this.calmTicks = 0;
        if (this.frightCooldown <= 0 && this.distanceToSqr(target) < FRIGHT_RANGE * FRIGHT_RANGE) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(), NightfolkRegistry.EGG_GHOST_SCREAM.get(), SoundSource.HOSTILE, 1.2f, 1.2f);
            this.fright(level);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.isAlive() && !this.isTurned()) {
            this.turn(level, source.getEntity() instanceof LivingEntity l ? l : null);
        }
        return hurt;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Turned", this.isTurned());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(DATA_TURNED, input.getBooleanOr("Turned", false));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.isTurned() ? null : NightfolkRegistry.EGG_GHOST_WEEP.get();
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
