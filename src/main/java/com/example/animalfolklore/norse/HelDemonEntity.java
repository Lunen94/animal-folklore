package com.example.animalfolklore.norse;

import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * 헬의 악마 (『사도 바르톨로메오의 사가』: 기독교 지옥의 여왕이 된 헬이 부리는 악마들). 일반급, 체력 20, 작다(키 약 1.2블록).
 * 흐림·모드구드 같은 거인 곁에 둘씩 붙어 다니며 거인이 노리는 상대를 함께 덮친다. 쇠스랑에 찔리면 불이 붙는다.
 */
public class HelDemonEntity extends Monster {
    private @Nullable UUID master;

    public HelDemonEntity(EntityType<? extends HelDemonEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 4.0).add(Attributes.FOLLOW_RANGE, 32.0);
    }

    public void setMaster(LivingEntity m) {
        this.master = m.getUUID();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.45f));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.15, false));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.tickCount % 6 == 0) level.sendParticles(ParticleTypes.SMALL_FLAME, this.getX(), this.getY() + 0.6, this.getZ(), 1, 0.15, 0.2, 0.15, 0.0);
        if (this.master == null || this.tickCount % 10 != 0) return;
        Entity m = level.getEntity(this.master);
        if (!(m instanceof Mob boss) || !boss.isAlive()) return;
        LivingEntity t = boss.getTarget();
        if (t != null && t != this.getTarget()) this.setTarget(t);                 // 거인이 노리는 상대를 함께
        if (this.getTarget() == null && this.distanceToSqr(boss) > 8 * 8) this.getNavigation().moveTo(boss, 1.1);   // 곁에 붙어 다닌다
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) target.igniteForSeconds(2.0f);
        return hit;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (this.master != null) out.putString("Master", this.master.toString());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        String s = in.getStringOr("Master", "");
        this.master = s.isEmpty() ? null : UUID.fromString(s);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.VEX_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VEX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VEX_DEATH;
    }

    /** 거인 곁에 악마 둘을 붙인다. */
    static void escort(ServerLevel level, Mob giant) {
        for (int i = 0; i < 2; i++) {
            HelDemonEntity d = NorseRegistry.HEL_DEMON.get().create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
            if (d == null) continue;
            double a = i * Math.PI + giant.getRandom().nextDouble();
            d.snapTo(giant.getX() + Math.cos(a) * 2.5, giant.getY(), giant.getZ() + Math.sin(a) * 2.5, giant.getYRot(), 0);
            d.setMaster(giant);
            if (giant.isPersistenceRequired()) d.setPersistenceRequired();
            level.addFreshEntity(d);
            level.sendParticles(ParticleTypes.FLAME, d.getX(), d.getY() + 0.6, d.getZ(), 12, 0.3, 0.4, 0.3, 0.02);
        }
    }
}
