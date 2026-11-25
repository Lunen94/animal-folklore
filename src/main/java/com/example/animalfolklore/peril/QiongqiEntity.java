package com.example.animalfolklore.peril;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 궁기 (窮奇, 사흉) — 날개 달린 범. 싸우는 사람을 보면 바른 쪽을 잡아먹고, 나쁜 짓 한 자에게는 짐승을 잡아다 바친다고 한다. 독립 중간보스.
 * <ul>
 *   <li>바람 부는 언덕·봉우리에 마인크래프트 하루 한 번쯤. 체력 500, 방어 14(강도 8).</li>
 *   <li><b>날아 덮치기</b> (8초마다): 날개를 펴 높이 솟았다가 상대에게 내리꽂힌다 (피해 16 + 밀쳐 냄).</li>
 *   <li><b>악을 돕는다</b> (10초마다): 16블록 안 다른 적대 몹에게 힘 I·신속 I 10초 + 체력 6 회복.</li>
 *   <li><b>바른 자를 문다</b>: 체력이 가득한 상대를 물면 피해 1.5배.</li>
 * </ul>
 */
public class QiongqiEntity extends PerilBoss {
    private int flyCooldown = 100;
    private int flyTicks;
    private int aidCooldown = 100;

    public QiongqiEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossEvent.BossBarColor.RED);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 500.0)
                .add(Attributes.ARMOR, 14.0)
                .add(Attributes.ARMOR_TOUGHNESS, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 14.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
                .add(Attributes.STEP_HEIGHT, 1.5)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public boolean isFlying() {
        return this.flyTicks > 0;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        LivingEntity t = this.getTarget();
        if (this.flyTicks > 0) {
            this.flyTicks--;
            this.setNoGravity(this.flyTicks > 0);
            if (t != null) {
                Vec3 want = this.flyTicks > 20 ? t.position().add(0, 7, 0) : t.position().add(0, 0.5, 0);
                Vec3 v = want.subtract(this.position());
                double sp = this.flyTicks > 20 ? 0.6 : 1.4;
                this.setDeltaMovement(v.length() > sp ? v.normalize().scale(sp) : v);
                if (this.flyTicks <= 20 && this.getBoundingBox().inflate(0.5).intersects(t.getBoundingBox())) {
                    t.hurtServer(level, this.damageSources().mobAttack(this), 16.0f);
                    Vec3 away = t.position().subtract(this.position()).multiply(1, 0, 1).normalize();
                    t.push(away.x * 1.2, 0.5, away.z * 1.2);
                    t.hurtMarked = true;
                    this.flyTicks = 0;
                    this.setNoGravity(false);
                }
            }
            if (this.tickCount % 3 == 0) level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 1, this.getZ(), 2, 1.0, 0.2, 1.0, 0.02);
            return;
        }
        if (t == null || !t.isAlive()) return;
        if (--this.flyCooldown <= 0 && this.distanceToSqr(t) > 5 * 5) {
            this.flyCooldown = 160;
            this.flyTicks = 50;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 2.0f, 0.9f);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), PerilRegistry.PERIL_ROAR.get(), SoundSource.HOSTILE, 2.5f, 1.1f);
        }
        if (--this.aidCooldown <= 0) {
            this.aidCooldown = 200;
            for (Monster m : level.getEntitiesOfClass(Monster.class, this.getBoundingBox().inflate(16), m -> m != this && m.isAlive())) {
                m.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 200, 0), this);
                m.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 0), this);
                m.heal(6.0f);
                level.sendParticles(ParticleTypes.ANGRY_VILLAGER, m.getX(), m.getEyeY() + 0.4, m.getZ(), 3, 0.3, 0.2, 0.3, 0.0);
            }
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean full = target instanceof LivingEntity l && l.getHealth() >= l.getMaxHealth();
        boolean hit = super.doHurtTarget(level, target);
        if (hit && full && target instanceof LivingEntity l2) {
            l2.hurtServer(level, this.damageSources().mobAttack(this), 7.0f);   // 바른 자를 문다: +50%
        }
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return PerilRegistry.PERIL_ROAR.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }
}
