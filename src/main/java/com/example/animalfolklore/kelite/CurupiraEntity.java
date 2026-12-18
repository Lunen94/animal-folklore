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
import net.minecraft.util.Mth;

/**
 * 쿠루피라 (브라질) — 불타는 듯한 붉은 갈기에 발이 거꾸로 달린 숲의 수호자. 사냥꾼을 숲에서 헤매게 한다. 엘리트 중립, 체력 110 · 방어 5 · 공격 9.
 * 밀림에 산다. 건드리면 휘파람을 불어 때린 상대를 현혹한다(멀미 8초, 3초마다 엉뚱한 방향으로 휘청 밀림, 눈가림 1초).
 * 걸을 때 거꾸로 찍힌 발자국이 남는다. 드롭: 쿠루피라의 붉은 갈기.
 */
public class CurupiraEntity extends PathfinderMob {
    private int bewitch;

    public CurupiraEntity(EntityType<? extends CurupiraEntity> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 100.0).add(Attributes.ARMOR, 4.0)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0).add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 7.0).add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean r = super.hurtServer(level, source, amount);
        if (r && source.getEntity() instanceof LivingEntity attacker && this.bewitch <= 0) {
            this.bewitch = 160;
            attacker.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 160, 0), this);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.HOSTILE, 2.0f, 1.8f);
            level.sendParticles(ParticleTypes.NOTE, this.getX(), this.getEyeY() + 0.5, this.getZ(), 5, 0.4, 0.3, 0.4, 1.0);
            Kfolk.tell(attacker, "curupira.whistle", ChatFormatting.DARK_GREEN);
        }
        return r;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.getDeltaMovement().horizontalDistanceSqr() > 0.003 && this.onGround() && this.tickCount % 6 == 0) {
            level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(this.blockPosition().below())),
                    this.getX(), this.getY() + 0.05, this.getZ(), 3, 0.1, 0.0, 0.1, 0.0);
        }
        if (this.bewitch > 0) {
            this.bewitch--;
            LivingEntity t = this.getTarget();
            if (t != null && this.bewitch % 60 == 0) {
                float yaw = this.random.nextFloat() * Mth.TWO_PI;
                t.knockback(0.7, Mth.sin(yaw), Mth.cos(yaw));
                t.addEffect(new MobEffectInstance(ModEffects.BLINDFOLD, 20, 0), this);
            }
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.NOTE_BLOCK_FLUTE.value();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PLAYER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PLAYER_DEATH;
    }
}
