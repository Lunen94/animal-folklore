package com.example.animalfolklore.nightfolk;

import java.util.EnumSet;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 포포바와 (탄자니아 잔지바르 설화) — 밤에 박쥐 날개를 펴고 날아드는 외눈박이 요괴. 지나간 자리에 매캐한 유황 냄새가 남고,
 * 낮에는 사람으로 둔갑해 섞여 산다고 한다. 일반급 적대.
 * <ul>
 *   <li>밤에 사바나·정글·바닷가 하늘을 날아다닌다. <b>날이 밝으면 사람으로 둔갑해 사라진다</b> (붙잡아 둔 것은 남음).</li>
 *   <li><b>머리 위를 맴돌다 내리꽂힌다</b>: 상대 위 5~6블록을 돌다가 3~4초마다 급강하해 할퀴고 다시 솟는다.</li>
 *   <li><b>유황 냄새</b>: 할퀴면 멀미 4초 + 나약함 6초. <b>잠든 사람</b>은 깨우며 두 배로 할퀸다.</li>
 * </ul>
 */
public class PopobawaEntity extends Monster {
    private static final DustParticleOptions SULFUR = new DustParticleOptions(0xD8C030, 1.2f);

    public PopobawaEntity(EntityType<? extends PopobawaEntity> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 14.0)
                .add(Attributes.FLYING_SPEED, 0.7)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        return nav;
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new SwoopGoal());
        this.goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 0.8));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.tickCount % 3 == 0) {
            level.sendParticles(SULFUR, this.getX(), this.getY() + 0.3, this.getZ(), 1, 0.3, 0.2, 0.3, 0.0);
        }
        if (NightfolkRegistry.isDay(level) && !this.isPersistenceRequired() && level.canSeeSky(this.blockPosition())) {
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.4, this.getZ(), 15, 0.3, 0.3, 0.3, 0.02);
            this.discard();
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean sleeping = target instanceof Player p && p.isSleeping();
        if (sleeping) ((Player) target).stopSleeping();
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living) {
            if (sleeping) living.hurtServer(level, this.damageSources().mobAttack(this), 3.0f);
            living.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 80, 0), this);
            living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0), this);
            level.sendParticles(SULFUR, target.getX(), target.getY() + 1.0, target.getZ(), 15, 0.4, 0.4, 0.4, 0.0);
        }
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return NightfolkRegistry.POPOBAWA_SCREECH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BAT_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7f;
    }

    /** 상대 머리 위를 맴돌다 내리꽂혀 할퀴고 다시 솟는다. */
    class SwoopGoal extends Goal {
        private int timer;
        private boolean diving;
        private float angle;

        SwoopGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = PopobawaEntity.this.getTarget();
            return t != null && t.isAlive();
        }

        @Override
        public void start() {
            this.timer = 40 + PopobawaEntity.this.random.nextInt(30);
            this.diving = false;
            this.angle = PopobawaEntity.this.random.nextFloat() * Mth.TWO_PI;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            PopobawaEntity me = PopobawaEntity.this;
            LivingEntity t = me.getTarget();
            if (t == null || !(me.level() instanceof ServerLevel level)) return;
            me.getLookControl().setLookAt(t, 30.0f, 30.0f);
            if (this.diving) {
                me.getMoveControl().setWantedPosition(t.getX(), t.getY() + t.getBbHeight() * 0.6, t.getZ(), 2.0);
                if (me.getBoundingBox().inflate(0.4).intersects(t.getBoundingBox())) {
                    me.doHurtTarget(level, t);
                    me.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                    this.diving = false;
                    this.timer = 60 + me.random.nextInt(30);
                } else if (--this.timer <= 0) {
                    this.diving = false;
                    this.timer = 40;
                }
                return;
            }
            this.angle += 0.08f;
            Vec3 c = t.position().add(Mth.cos(this.angle) * 5.0, 5.5, Mth.sin(this.angle) * 5.0);
            me.getMoveControl().setWantedPosition(c.x, c.y, c.z, 1.0);
            if (--this.timer <= 0) {
                this.diving = true;
                this.timer = 40;
                level.playSound(null, me.getX(), me.getY(), me.getZ(), NightfolkRegistry.POPOBAWA_SCREECH.get(), SoundSource.HOSTILE, 1.5f, 1.1f);
            }
        }
    }
}
