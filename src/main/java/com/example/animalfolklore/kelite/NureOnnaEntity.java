package com.example.animalfolklore.kelite;

import com.example.animalfolklore.registry.ModEffects;
import com.example.animalfolklore.kfolk.Kfolk;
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

/**
 * 누레온나 (일본) — 물가에서 젖은 머리를 늘어뜨린 여자의 모습으로 나타나는, 몸은 커다란 뱀인 요괴. 엘리트 적대, 체력 120 · 방어 4 · 공격 9.
 * 처음에는 아기를 안은 척하며 물가에서 기다린다(다가오지 않음). 4블록 안으로 들어오면 뱀 몸으로 휘감아 속박 3초 + 6 피해,
 * 그 뒤로는 덤벼들며 물 때마다 속박 1.5초. 물속에서 숨 쉬고 헤엄친다. 드롭: 누레온나의 젖은 머리칼.
 */
public class NureOnnaEntity extends Monster implements EliteVisual {
    private static final EntityDataAccessor<Boolean> DATA_LURING = SynchedEntityData.defineId(NureOnnaEntity.class, EntityDataSerializers.BOOLEAN);

    public NureOnnaEntity(EntityType<? extends NureOnnaEntity> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 120.0).add(Attributes.ARMOR, 4.0)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0).add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0).add(Attributes.ATTACK_DAMAGE, 8.0).add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_LURING, true);
    }

    @Override
    public boolean visualFlag() {
        return this.entityData.get(DATA_LURING);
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
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true) {
            @Override
            public boolean canUse() {
                return !NureOnnaEntity.this.visualFlag() && super.canUse();
            }
        });
        this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.5));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level) || !this.visualFlag()) return;
        LivingEntity t = this.getTarget();
        if (t == null) return;
        this.getNavigation().stop();
        if (this.distanceToSqr(t) < 4 * 4) {
            this.entityData.set(DATA_LURING, false);
            t.addEffect(new MobEffectInstance(ModEffects.BINDING, 60, 0), this);
            com.example.animalfolklore.combat.Patterns.hitWeak(level, this, t);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 1.5f, 0.5f);
            Kfolk.tell(t, "nure_onna.coil", ChatFormatting.DARK_AQUA);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        this.entityData.set(DATA_LURING, false);
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l) l.addEffect(new MobEffectInstance(ModEffects.BINDING, 30, 0), this);
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.visualFlag() ? SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM : SoundEvents.SLIME_SQUISH;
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
