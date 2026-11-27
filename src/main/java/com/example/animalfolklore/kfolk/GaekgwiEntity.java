package com.example.animalfolklore.kfolk;

import java.util.EnumSet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * 객귀 (한국) — 집을 떠나 길에서 객사한 떠돌이 귀신. 일반급 적대, 체력 20.
 * 끈질기게 따라붙지만(추적 32블록), 땅에 음식을 던져 주면(8블록) 달려가 먹고 고개를 숙인 뒤 물러나 사라진다
 * (객귀 물리기: 바가지에 밥을 담아 내던지던 풍습). 드롭: 객귀의 헌 바가지.
 */
public class GaekgwiEntity extends Monster {
    private int appeased;

    public GaekgwiEntity(EntityType<? extends GaekgwiEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new TakeOfferingGoal());
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level) || this.appeased <= 0) return;
        this.setTarget(null);
        if (this.tickCount % 5 == 0) level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 1.0, this.getZ(), 1, 0.2, 0.4, 0.2, 0.01);
        if (--this.appeased == 0) {
            level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 1.0, this.getZ(), 20, 0.3, 0.7, 0.3, 0.04);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.HOSTILE, 1.0f, 0.9f);
            this.discard();
        }
    }

    class TakeOfferingGoal extends Goal {
        private @Nullable ItemEntity food;

        TakeOfferingGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            if (GaekgwiEntity.this.appeased > 0 || GaekgwiEntity.this.tickCount % 5 != 0) return false;
            this.food = Kfolk.nearestItem(GaekgwiEntity.this, 8.0, Kfolk::isFood);
            return this.food != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.food != null && this.food.isAlive() && GaekgwiEntity.this.appeased <= 0;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.food == null) return;
            GaekgwiEntity self = GaekgwiEntity.this;
            self.setTarget(null);
            self.getLookControl().setLookAt(this.food.getX(), this.food.getY(), this.food.getZ());
            if (self.distanceToSqr(this.food) > 1.6 * 1.6) {
                self.getNavigation().moveTo(this.food, 1.2);
                return;
            }
            this.food.getItem().shrink(1);
            if (this.food.getItem().isEmpty()) this.food.discard();
            self.playSound(SoundEvents.GENERIC_EAT.value(), 1.0f, 0.8f);
            self.appeased = 60;
            self.getNavigation().stop();
            if (self.level() instanceof ServerLevel level) {
                for (Player p : level.getEntitiesOfClass(Player.class, self.getBoundingBox().inflate(12.0))) {
                    Kfolk.tell(p, "gaekgwi.appeased", ChatFormatting.AQUA);
                }
            }
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.9f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ZOMBIE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }
}
