package com.example.animalfolklore.norse;

import com.example.animalfolklore.registry.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 흐림 (Hrymr) — 나글파르의 선장, 라그나로크에 거인의 군대를 이끌고 비그리드로 나아가는 방패 든 거인 전사. 상급 엘리트, 키 약 5.6블록,
 * 체력 280 · 방어 18 · 공격 15. 작은 악마 둘이 따라다닌다.
 * <ul>
 *   <li><b>방패</b>: 앞에서 오는 공격은 30%만 받고, 앞에서 날아온 투사체는 튕겨 낸다. 등 뒤·옆은 그대로 맞는다.</li>
 *   <li><b>방패 돌진</b> (8초마다, 5~16블록): 방패를 앞세워 내달려 부딪히면 14 + 크게 밀침 + 1초 기절.</li>
 *   <li><b>선봉장의 함성</b> (15초마다): 16블록 안 같은 편 몬스터에게 신속·힘 8초.</li>
 * </ul>
 */
public class HrymrEntity extends Monster {
    private int bashCooldown = 100, shoutCooldown = 160, bashTicks, shoveCd = 60;
    private Vec3 bashDir = Vec3.ZERO;
    private boolean escorted;

    public HrymrEntity(EntityType<? extends HrymrEntity> type, Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 300.0).add(Attributes.ARMOR, 14.0).add(Attributes.ARMOR_TOUGHNESS, 5.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.ATTACK_DAMAGE, 15.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 40.0).add(Attributes.STEP_HEIGHT, 1.5);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true) {
            @Override
            public boolean canUse() {
                return HrymrEntity.this.bashTicks <= 0 && super.canUse();
            }
        });
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (!this.escorted) {
            this.escorted = true;
            HelDemonEntity.escort(level, this);
        }
        LivingEntity t = this.getTarget();
        if (this.bashTicks > 0) {
            this.bashTicks--;
            this.setDeltaMovement(this.bashDir.x, this.getDeltaMovement().y, this.bashDir.z);
            if (this.tickCount % 2 == 0) level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.3, this.getZ(), 3, 0.6, 0.1, 0.6, 0.02);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.8), e -> e != this && e.isAlive() && !(e instanceof HelDemonEntity))) {
                if (com.example.animalfolklore.combat.Patterns.hitWeak(level, this, e)) {
                    e.push(this.bashDir.x * 2.0, 0.6, this.bashDir.z * 2.0);
                    e.hurtMarked = true;
                    e.addEffect(new MobEffectInstance(ModEffects.STUN, 20, 0), this);
                    level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.HOSTILE, 2.0f, 0.6f);
                    this.bashTicks = 0;
                }
            }
            if (this.horizontalCollision) this.bashTicks = 0;
            return;
        }
        if (t == null || !t.isAlive()) return;
        double d = this.distanceToSqr(t);
        if (--this.shoveCd <= 0 && d < 3 * 3) {   // 방패 밀치기 (약패턴 5초)
            this.shoveCd = 100;
            this.swing(net.minecraft.world.InteractionHand.OFF_HAND);
            if (com.example.animalfolklore.combat.Patterns.hitWeak(level, this, t)) {
                t.knockback(1.2, this.getX() - t.getX(), this.getZ() - t.getZ());
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.HOSTILE, 1.5f, 0.8f);
            }
        }
        if (--this.shoutCooldown <= 0) {
            this.shoutCooldown = 300;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 3.0f, 0.7f);
            for (Monster m : level.getEntitiesOfClass(Monster.class, this.getBoundingBox().inflate(16), m -> m != this && m.isAlive())) {
                m.addEffect(new MobEffectInstance(MobEffects.SPEED, 160, 0), this);
                m.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 160, 0), this);
            }
        }
        if (--this.bashCooldown <= 0 && d > 5 * 5 && d < 16 * 16 && this.onGround()) {
            this.bashCooldown = 160;
            this.bashTicks = 24;
            this.bashDir = t.position().subtract(this.position()).multiply(1, 0, 1).normalize().scale(0.75);
            this.getNavigation().stop();
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2.5f, 1.1f);
        }
    }

    /** 공격이 앞(방패 쪽)에서 왔는가. */
    private boolean fromFront(DamageSource source) {
        Vec3 from = source.getSourcePosition();
        if (from == null) return false;
        Vec3 to = from.subtract(this.position()).multiply(1, 0, 1);
        if (to.lengthSqr() < 1.0e-4) return false;
        return this.getViewVector(1.0f).multiply(1, 0, 1).normalize().dot(to.normalize()) > 0.35;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.fromFront(source) && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD)) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.HOSTILE, 1.5f, 0.7f);
            if (source.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)) return false;   // 방패가 튕겨 낸다
            amount *= 0.3f;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putBoolean("Escorted", this.escorted);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.escorted = in.getBooleanOr("Escorted", false);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.VINDICATOR_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return 0.5f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }
}
