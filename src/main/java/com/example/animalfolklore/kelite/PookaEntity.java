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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

/**
 * 푸카 (아일랜드) — 검은 말·염소·토끼로 모습을 바꾸는 요정. 엘리트 중립, 체력 100 · 방어 4 · 공격 8. 평원·늪에 산다.
 * 30초마다 모습을 바꾼다(말 → 염소 → 토끼). 말 모습일 때 올라타면 6초 동안 제멋대로 질주하다가 등 뒤로 내던진다(나중에 다시 탈 수 있다).
 * 건드리면 들이받는다. 드롭: 푸카의 검은 갈기.
 */
public class PookaEntity extends PathfinderMob implements EliteVisual {
    private static final EntityDataAccessor<Integer> DATA_FORM = SynchedEntityData.defineId(PookaEntity.class, EntityDataSerializers.INT);
    public static final int HORSE = 0, GOAT = 1, HARE = 2;
    private int shiftIn = 600, rideTicks;
    private Vec3 runDir = Vec3.ZERO;

    public PookaEntity(EntityType<? extends PookaEntity> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 90.0).add(Attributes.ARMOR, 3.0)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 7.0).add(Attributes.FOLLOW_RANGE, 24.0).add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FORM, HORSE);
    }

    @Override
    public int visualForm() {
        return this.entityData.get(DATA_FORM);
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
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.visualForm() != HORSE || this.isVehicle() || this.getTarget() != null || !player.getItemInHand(hand).isEmpty()) return super.mobInteract(player, hand);
        if (!this.level().isClientSide()) {
            player.startRiding(this);
            this.rideTicks = 120;
            float yaw = this.random.nextFloat() * Mth.TWO_PI;
            this.runDir = new Vec3(Mth.sin(yaw), 0, Mth.cos(yaw));
            this.playSound(SoundEvents.HORSE_ANGRY, 1.2f, 0.8f);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.isVehicle()) {
            if (this.tickCount % 30 == 0) {
                float yaw = this.random.nextFloat() * Mth.TWO_PI;
                this.runDir = new Vec3(Mth.sin(yaw), 0, Mth.cos(yaw));
            }
            this.setYRot((float) (Math.atan2(this.runDir.z, this.runDir.x) * (180 / Math.PI)) - 90.0f);
            this.setDeltaMovement(this.runDir.x * 0.45, this.getDeltaMovement().y, this.runDir.z * 0.45);
            if (this.horizontalCollision && this.onGround()) this.setDeltaMovement(this.getDeltaMovement().add(0, 0.5, 0));
            if (--this.rideTicks <= 0) {
                for (Entity rider : this.getPassengers()) {
                    rider.stopRiding();
                    rider.setDeltaMovement(-this.runDir.x * 0.8, 0.8, -this.runDir.z * 0.8);
                    rider.hurtMarked = true;
                    Kfolk.tell(rider, "pooka.thrown", ChatFormatting.DARK_PURPLE);
                }
                this.playSound(SoundEvents.HORSE_ANGRY, 1.2f, 1.2f);
            }
            return;
        }
        if (--this.shiftIn <= 0) {
            this.shiftIn = 600;
            this.entityData.set(DATA_FORM, (this.visualForm() + 1) % 3);
            level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.7, this.getZ(), 20, 0.4, 0.5, 0.4, 0.02);
            this.playSound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.0f, 1.0f);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("Form", this.visualForm());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.entityData.set(DATA_FORM, in.getIntOr("Form", HORSE));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return switch (this.visualForm()) {
            case GOAT -> SoundEvents.GOAT_AMBIENT;
            case HARE -> SoundEvents.RABBIT_AMBIENT;
            default -> SoundEvents.HORSE_AMBIENT;
        };
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.HORSE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.HORSE_DEATH;
    }
}
