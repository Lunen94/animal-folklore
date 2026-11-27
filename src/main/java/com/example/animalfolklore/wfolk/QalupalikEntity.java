package com.example.animalfolklore.wfolk;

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
import net.minecraft.world.level.material.FluidState;
import net.minecraft.tags.FluidTags;

/**
 * 칼루팔릭 (이누이트) — 얼음 아래 바다에 살며, 물가에 너무 가까이 간 아이를 등 주머니(아마우티)에 넣어 데려간다는 노파. 일반급 적대, 체력 20.
 * 허밍으로 사람을 꾄다: 16블록 안 상대를 4초마다 조금씩 자기 쪽으로 끌어당긴다. 맞으면 속박 2초, 근처(5블록)에 물이 있으면 물 쪽으로 끌려간다.
 * 물속에서 숨 쉬고 헤엄친다. 드롭: 칼루팔릭의 긴 손톱.
 */
public class QalupalikEntity extends Monster {
    public QalupalikEntity(EntityType<? extends QalupalikEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0).add(Attributes.ATTACK_DAMAGE, 3.0).add(Attributes.FOLLOW_RANGE, 24.0);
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
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level) || this.tickCount % 80 != 0) return;
        LivingEntity t = this.getTarget();
        if (t == null || this.distanceToSqr(t) > 16 * 16 || this.distanceToSqr(t) < 3 * 3) return;
        Vec3 pull = this.position().subtract(t.position()).multiply(1, 0, 1).normalize().scale(0.35);
        t.push(pull.x, 0.05, pull.z);
        t.hurtMarked = true;
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, SoundSource.HOSTILE, 1.4f, 0.5f);
        level.sendParticles(ParticleTypes.NOTE, this.getX(), this.getEyeY() + 0.4, this.getZ(), 1, 0.2, 0.1, 0.2, 0.5);
        Kfolk.tell(t, "qalupalik.hum", ChatFormatting.AQUA);
    }

    private @Nullable BlockPos nearestWater(BlockPos from) {
        for (BlockPos p : BlockPos.withinManhattan(from, 5, 2, 5)) {
            FluidState f = this.level().getFluidState(p);
            if (f.is(FluidTags.WATER)) return p.immutable();
        }
        return null;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l) {
            l.addEffect(new MobEffectInstance(ModEffects.BINDING, 40, 0), this);
            BlockPos w = this.nearestWater(l.blockPosition());
            if (w != null && !l.isInWater()) {
                Vec3 to = Vec3.atCenterOf(w).subtract(l.position()).normalize().scale(0.7);
                l.setDeltaMovement(to.x, 0.2, to.z);
                l.hurtMarked = true;
            }
        }
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM;
    }

    @Override
    public float getVoicePitch() {
        return 0.5f;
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
