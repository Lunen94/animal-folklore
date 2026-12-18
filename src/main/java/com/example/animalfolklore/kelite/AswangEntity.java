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
import com.example.animalfolklore.effect.BleedingEffect;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * 아스왕 (필리핀) — 낮에는 평범한 이웃처럼 지내다 밤이면 본모습을 드러내는 사냥꾼. 엘리트 적대, 체력 130 · 방어 5 · 공격 10. 밤 마을 외곽에 나온다.
 * <ul>
 *   <li>낮에는 사람 모습(변장)으로 얌전히 지낸다 — 먼저 건드리지 않으면 덤비지 않는다. 밤이 되면 본모습이 된다.</li>
 *   <li>대롱 같은 긴 혀로 물면 출혈 1겹이 쌓이고 준 피해만큼 체력을 되찾는다.</li>
 *   <li>노리는 상대에게 3초마다 "틱틱" 새 울음이 들리는데, <b>가까이 올수록 소리가 작아진다</b>(멀면 크게 들림).</li>
 *   <li>변종: 4마리 중 1마리는 마나낭갈 — 밤이 되면 상반신만 떨어져 박쥐 날개로 날아다닌다.</li>
 * </ul>
 * 드롭: 아스왕의 가시 혀.
 */
public class AswangEntity extends Monster implements EliteVisual {
    private static final EntityDataAccessor<Integer> DATA_FORM = SynchedEntityData.defineId(AswangEntity.class, EntityDataSerializers.INT);
    public static final int DISGUISED = 0, TRUE = 1, MANANANGGAL = 2;
    private boolean manananggal;

    public AswangEntity(EntityType<? extends AswangEntity> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 120.0).add(Attributes.ARMOR, 5.0)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0).add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.FLYING_SPEED, 0.4).add(Attributes.ATTACK_DAMAGE, 9.0).add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FORM, TRUE);
    }

    @Override
    public int visualForm() {
        return this.entityData.get(DATA_FORM);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        this.manananggal = this.random.nextInt(4) == 0;
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true) {
            @Override
            public boolean canUse() {
                return AswangEntity.this.visualForm() != MANANANGGAL && super.canUse();
            }
        });
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (t, l) -> this.visualForm() != DISGUISED));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        boolean day = Kfolk.isDay(level);
        int want = day && this.getLastHurtByMob() == null ? DISGUISED : (this.manananggal ? MANANANGGAL : TRUE);
        if (want != this.visualForm()) {
            this.entityData.set(DATA_FORM, want);
            this.setNoGravity(want == MANANANGGAL);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.0, this.getZ(), 20, 0.3, 0.6, 0.3, 0.02);
            if (want == DISGUISED) this.setTarget(null);
        }
        LivingEntity t = this.getTarget();
        if (this.visualForm() == MANANANGGAL) {
            if (t != null) {
                Vec3 to = t.getEyePosition().subtract(this.position()).normalize().scale(0.3);
                this.setDeltaMovement(to);
                this.getLookControl().setLookAt(t, 30, 30);
                if (this.distanceToSqr(t) < 1.8 * 1.8 && this.tickCount % 20 == 0) this.doHurtTarget(level, t);
            } else {
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.8, 0.5, 0.8));
            }
        }
        if (t != null && this.tickCount % 60 == 0 && t instanceof Player p) {   // 틱틱 — 가까울수록 작게
            float dist = (float) Math.sqrt(this.distanceToSqr(p));
            float vol = Mth.clamp(dist / 20.0f, 0.08f, 1.0f);
            level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PARROT_AMBIENT, SoundSource.HOSTILE, vol, 1.6f);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        float before = target instanceof LivingEntity l ? l.getHealth() : 0;
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l) {
            BleedingEffect.apply(l, 120, this);
            this.heal(Math.max(1.0f, before - l.getHealth()));
        }
        return hit;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putBoolean("Manananggal", this.manananggal);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.manananggal = in.getBooleanOr("Manananggal", false);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.visualForm() == DISGUISED ? SoundEvents.VILLAGER_AMBIENT : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.visualForm() == DISGUISED ? SoundEvents.VILLAGER_HURT : SoundEvents.PHANTOM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PHANTOM_DEATH;
    }
}
