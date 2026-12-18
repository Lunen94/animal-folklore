package com.example.animalfolklore.uelite;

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
import net.minecraft.world.entity.TamableAnimal;

/**
 * 아마로크 (이누이트) — 무리 없이 홀로 사냥에 나선 자를 노리는 거대한 늑대. 상급 엘리트 적대, 체력 230 · 방어 12 · 공격 16. 설원의 밤에 나온다.
 * 상대 곁 12블록 안에 다른 플레이어나 길들인 동물이 없으면(혼자면) 주는 피해 1.5배에 더 빨라지고, 곁에 동료가 있으면 주는 피해가 0.6배로 약해진다.
 * 드롭: 아마로크의 두터운 털.
 */
public class AmarokEntity extends Monster {
    public AmarokEntity(EntityType<? extends AmarokEntity> type, Level level) {
        super(type, level);
        this.xpReward = 40;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 250.0).add(Attributes.ARMOR, 10.0)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0).add(Attributes.MOVEMENT_SPEED, 0.33)
                .add(Attributes.ATTACK_DAMAGE, 15.0).add(Attributes.FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    private boolean alone(LivingEntity t) {
        return this.level().getEntitiesOfClass(LivingEntity.class, t.getBoundingBox().inflate(12.0),
                e -> e != t && e.isAlive() && (e instanceof Player || (e instanceof TamableAnimal a && a.isTame()))).isEmpty();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        LivingEntity t = this.getTarget();
        if (t != null && this.tickCount % 20 == 0 && this.alone(t)) this.getNavigation().setSpeedModifier(1.45);
    }

    private int biteReady;

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (!(target instanceof LivingEntity l)) return super.doHurtTarget(level, target);
        boolean alone = this.alone(l);
        var atk = this.getAttribute(Attributes.ATTACK_DAMAGE);
        double base = atk.getBaseValue();
        atk.setBaseValue(base * (alone ? 1.5 : 0.6));
        boolean hit = super.doHurtTarget(level, target);
        atk.setBaseValue(base);
        if (hit && alone) Kfolk.tell(l, "amarok.alone", ChatFormatting.DARK_AQUA);
        if (hit && this.tickCount >= this.biteReady) {   // 물어 뜯기 (약패턴 5초): 출혈
            this.biteReady = this.tickCount + 100;
            l.addEffect(com.example.animalfolklore.registry.ModEffects.bleeding(60), this);
        }
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.getTarget() != null ? SoundEvents.FOX_AGGRO : SoundEvents.FOX_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.35f;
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
