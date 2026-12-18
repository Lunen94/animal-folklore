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

/**
 * 고독(蠱毒) (중국) — 독충을 한 항아리에 가둬 서로 잡아먹게 하고 마지막까지 살아남은 놈. 엘리트 적대, 체력 130 · 방어 5 · 공격 11.
 * 폐허·동굴·늪에 낡은 항아리로 놓여 있다(항아리일 때는 움직이지 않고 거의 다치지 않음). 4블록 안으로 다가가면 항아리가 깨지며 나온다.
 * 지네·뱀·두꺼비가 섞였다: 물면 독 Ⅰ 5초(지네), 4번에 1번은 몸으로 감아 속박 2초(뱀), 6초마다 3~9블록 상대를 혀로 끌어당긴다(두꺼비).
 * 드롭: 고독의 독낭.
 */
public class GuEntity extends Monster implements EliteVisual {
    private static final EntityDataAccessor<Boolean> DATA_JAR = SynchedEntityData.defineId(GuEntity.class, EntityDataSerializers.BOOLEAN);
    private int sting = 60, feed = 200;

    public GuEntity(EntityType<? extends GuEntity> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 100.0).add(Attributes.ARMOR, 3.0)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0).add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, 8.0).add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_JAR, true);
    }

    public boolean inJar() {
        return this.entityData.get(DATA_JAR);
    }

    @Override
    public boolean visualFlag() {
        return this.inJar();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (t, l) -> !this.inJar()));
    }

    @Override
    public boolean isImmobile() {
        return super.isImmobile() || this.inJar();
    }

    private void breakOut(ServerLevel level) {
        this.entityData.set(DATA_JAR, false);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.DECORATED_POT_SHATTER, SoundSource.HOSTILE, 1.5f, 0.7f);
        level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.TERRACOTTA.defaultBlockState()),
                this.getX(), this.getY() + 0.5, this.getZ(), 40, 0.4, 0.4, 0.4, 0.1);
        level.sendParticles(ParticleTypes.ITEM_SLIME, this.getX(), this.getY() + 0.5, this.getZ(), 15, 0.4, 0.4, 0.4, 0.05);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.inJar()) {
            this.getNavigation().stop();
            if (this.tickCount % 10 == 0) {
                Player p = level.getNearestPlayer(this, 4.0);
                if (p != null && !p.isCreative() && !p.isSpectator()) {
                    this.breakOut(level);
                    this.setTarget(p);
                }
            }
            return;
        }
        // 독 보충 (약패턴 20초): 곁의 독충을 잡아먹고 그 몹 최대 체력의 절반만큼 회복
        if (--this.feed <= 0) {
            this.feed = 400;
            net.minecraft.world.entity.Mob prey = null;
            for (net.minecraft.world.entity.Mob m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, this.getBoundingBox().inflate(6.0), GuEntity::isVermin)) {
                if (m != this && m.isAlive() && (prey == null || this.distanceToSqr(m) < this.distanceToSqr(prey))) prey = m;
            }
            if (prey != null) {
                this.heal(prey.getMaxHealth() * 0.5f);
                level.sendParticles(ParticleTypes.ITEM_SLIME, prey.getX(), prey.getY() + 0.5, prey.getZ(), 30, 0.4, 0.4, 0.4, 0.1);
                level.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 1.0, this.getZ(), 4, 0.4, 0.3, 0.4, 0.0);
                this.playSound(SoundEvents.GENERIC_EAT.value(), 1.5f, 0.6f);
                prey.discard();
            } else this.feed = 100;
        }
        LivingEntity t = this.getTarget();
        if (--this.sting > 0 || t == null) return;
        double d = this.distanceToSqr(t);
        // 독침 (약패턴 3초): 6블록 이상 떨어지면 원거리로 쏜다, 맞으면 30% 확률로 독 II 3초
        if (d < 6 * 6 || d > 16 * 16 || !this.hasLineOfSight(t)) return;
        this.sting = 60;
        Vec3 a = this.getEyePosition(), b = t.getEyePosition();
        for (int i = 0; i <= 12; i++) {
            Vec3 p = a.lerp(b, i / 12.0);
            level.sendParticles(ParticleTypes.ITEM_SLIME, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
        }
        this.playSound(SoundEvents.LLAMA_SPIT, 1.2f, 0.6f);
        if (com.example.animalfolklore.combat.Patterns.hitWeak(level, this, t) && this.random.nextFloat() < 0.3f) t.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 1), this);
    }

    /** 고독이 잡아먹는 독충: 거대 말벌·전갈·나방·독거미·거대 독충들(거대 구렁이 등) */
    private static boolean isVermin(net.minecraft.world.entity.Mob m) {
        return m instanceof com.example.animalfolklore.vermin.FlyingVerminEntity || m instanceof com.example.animalfolklore.vermin.GiantScorpionEntity
                || m instanceof com.example.animalfolklore.vermin.GiantVenomSpiderEntity || m instanceof com.example.animalfolklore.kfolk.GiantVerminEntity;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.inJar()) {
            if (source.getEntity() instanceof Player) this.breakOut(level);
            else return false;
            amount *= 0.2f;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l) {
            l.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0), this);
            if (this.random.nextInt(4) == 0) l.addEffect(new MobEffectInstance(ModEffects.BINDING, 40, 0), this);
        }
        return hit;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putBoolean("InJar", this.inJar());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.entityData.set(DATA_JAR, in.getBooleanOr("InJar", true));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.inJar() ? null : SoundEvents.SILVERFISH_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.5f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.inJar() ? SoundEvents.DECORATED_POT_HIT : SoundEvents.SILVERFISH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SILVERFISH_DEATH;
    }
}
