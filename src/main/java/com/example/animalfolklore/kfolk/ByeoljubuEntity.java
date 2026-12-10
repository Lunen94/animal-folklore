package com.example.animalfolklore.kfolk;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * 별주부 (한국, 별주부전) — 용왕의 병을 고치려 토끼 간을 구하러 뭍에 오른 자라. 일반급 중립, 체력 24.
 * 먼저 건드리지 않으면 물가를 느릿느릿 오간다. 맞으면 5초 동안 등딱지에 숨어(움직이지 못함) 받는 피해가 1/4이 되고,
 * 나와서는 때린 상대를 문다. 물속에서 숨을 쉰다. 드롭: 거북 인갑 1~2. 우클릭: 별주부 심부름 (ByeoljubuQuest).
 */
public class ByeoljubuEntity extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> DATA_SHELL = SynchedEntityData.defineId(ByeoljubuEntity.class, EntityDataSerializers.BOOLEAN);
    private int shellTicks;
    private int shellCooldown;

    public ByeoljubuEntity(EntityType<? extends ByeoljubuEntity> type, Level level) {
        super(type, level);
        this.xpReward = 3;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.16)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SHELL, false);
    }

    public boolean inShell() {
        return this.entityData.get(DATA_SHELL);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3, true));
        this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isImmobile() {
        return super.isImmobile() || this.inShell();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide()) return;
        if (this.shellCooldown > 0) this.shellCooldown--;
        if (this.shellTicks > 0 && --this.shellTicks == 0) this.entityData.set(DATA_SHELL, false);
        if (this.inShell()) this.getNavigation().stop();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.inShell()) {
            amount *= 0.25f;
            level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 0.4, this.getZ(), 4, 0.3, 0.1, 0.3, 0.1);
        } else if (this.shellCooldown <= 0 && source.getEntity() != null) {
            this.shellTicks = 100;
            this.shellCooldown = 240;
            this.entityData.set(DATA_SHELL, true);
            this.playSound(SoundEvents.TURTLE_HURT, 1.0f, 0.7f);
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected net.minecraft.world.InteractionResult mobInteract(Player player, net.minecraft.world.InteractionHand hand) {
        return ByeoljubuQuest.interact(this, player, hand);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.TURTLE_AMBIENT_LAND;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.TURTLE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.TURTLE_DEATH;
    }
}
