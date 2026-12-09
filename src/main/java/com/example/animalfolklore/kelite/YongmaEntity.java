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
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.tags.FluidTags;

/**
 * 용마 (한국·중국) — 물에서 나온다는 용의 피가 섞인 말. 엘리트 우호, 체력 70 · 방어 4. 물가 평원에 산다.
 * 말처럼 올라타 길들이고(황금 당근·황금 사과를 먹이면 빨리 길든다) 안장을 얹어 탄다. 물 위를 땅처럼 달리고, 떨어질 때 천천히 내려온다.
 * 우투리(상급 엘리트)를 길들이면 우투리가 용마에 탄다(우투리 묶음에서 이어 붙임).
 */
public class YongmaEntity extends AbstractHorse implements EliteVisual {
    public YongmaEntity(EntityType<? extends YongmaEntity> type, Level level) {
        super(type, level);
    }

    private static final net.minecraft.resources.Identifier WATER_RUN = com.example.animalfolklore.AnimalFolklore.id("yongma_water_run");

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractHorse.createBaseHorseAttributes().add(Attributes.MAX_HEALTH, 70.0).add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32).add(Attributes.JUMP_STRENGTH, 0.95).add(Attributes.SAFE_FALL_DISTANCE, 10.0);
    }

    @Override
    public boolean canStandOnFluid(FluidState fluid) {
        return fluid.is(FluidTags.WATER);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // 용린 마갑: 물 위에서 30% 더 빠르고, 탄 사람은 물속에서 숨을 쉰다
        if (!this.level().isClientSide() && this.tickCount % 10 == 0) {
            boolean scales = this.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.BODY).is(KeliteRegistry.YONGMA_DRAGON_BARDING.get());
            var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
            boolean onWater = this.level().getFluidState(this.blockPosition().below()).is(FluidTags.WATER) || this.isInWater();
            if (speed != null) {
                speed.removeModifier(WATER_RUN);
                if (scales && onWater) speed.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(WATER_RUN, 0.3, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            }
            if (scales && this.getFirstPassenger() instanceof net.minecraft.world.entity.LivingEntity r) {
                r.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WATER_BREATHING, 60, 0, true, false, true));
            }
        }
        if (!this.onGround() && this.getDeltaMovement().y < -0.25) this.setDeltaMovement(this.getDeltaMovement().multiply(1, 0.8, 1));
        if (this.level() instanceof ServerLevel level && this.isVehicle() && this.getDeltaMovement().horizontalDistanceSqr() > 0.02 && this.tickCount % 3 == 0
                && this.level().getFluidState(this.blockPosition().below()).is(FluidTags.WATER)) {
            level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.1, this.getZ(), 4, 0.4, 0.0, 0.4, 0.1);
        }
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    public boolean visualFlag() {
        return this.isSaddled();
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.HORSE_AMBIENT;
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
