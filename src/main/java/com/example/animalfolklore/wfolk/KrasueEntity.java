package com.example.animalfolklore.wfolk;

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
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;

/**
 * 크라슈(크라수에) (태국) — 밤이면 머리만 몸에서 빠져나와 내장을 늘어뜨린 채 떠다니는 여자 귀신. 일반급 적대, 체력 14.
 * 공중을 떠다니며 은은하게 빛난다(어둠 속에서도 밝게 보임). 닿으면 독 Ⅰ 4초. 낮에는 나오지 않는다. 드롭: 인광 점액.
 * 늘어뜨린 내장이 가시에 걸릴까 봐 달콤한 열매 덤불(가시덤불)을 무서워한다: 6블록 안에 덤불이 있으면 쫓던 것도 그만두고 달아난다.
 */
public class KrasueEntity extends Monster {
    private int biteCooldown;

    public KrasueEntity(EntityType<? extends KrasueEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 14.0).add(Attributes.FLYING_SPEED, 0.45)
                .add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ATTACK_DAMAGE, 2.0).add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanFloat(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FleeBerryBushGoal());
        this.goalSelector.addGoal(2, new SwoopGoal());
        this.goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** 가까운 달콤한 열매 덤불 (없으면 null). 0.5초마다만 찾는다. */
    private @Nullable net.minecraft.core.BlockPos fearedBush;
    private int bushScan;

    private @Nullable net.minecraft.core.BlockPos findBush() {
        if (--this.bushScan > 0) return this.fearedBush;
        this.bushScan = 10;
        this.fearedBush = null;
        double best = Double.MAX_VALUE;
        net.minecraft.core.BlockPos c = this.blockPosition();
        for (net.minecraft.core.BlockPos q : net.minecraft.core.BlockPos.betweenClosed(c.offset(-6, -5, -6), c.offset(6, 3, 6))) {
            if (!this.level().getBlockState(q).is(net.minecraft.world.level.block.Blocks.SWEET_BERRY_BUSH)) continue;
            double d = q.distToCenterSqr(this.position());
            if (d < best && d <= 36) { best = d; this.fearedBush = q.immutable(); }
        }
        return this.fearedBush;
    }

    /** 가시덤불이 무서워 달아난다 (덤불에서 9블록쯤 멀어질 때까지). */
    class FleeBerryBushGoal extends Goal {
        FleeBerryBushGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return KrasueEntity.this.findBush() != null;
        }

        @Override
        public boolean canContinueToUse() {
            var b = KrasueEntity.this.fearedBush;
            return b != null && b.distToCenterSqr(KrasueEntity.this.position()) < 9 * 9;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            KrasueEntity self = KrasueEntity.this;
            var b = self.fearedBush;
            if (b == null) return;
            net.minecraft.world.phys.Vec3 away = self.position().subtract(net.minecraft.world.phys.Vec3.atCenterOf(b));
            away = new net.minecraft.world.phys.Vec3(away.x, 0, away.z);
            if (away.lengthSqr() < 1.0E-4) away = new net.minecraft.world.phys.Vec3(1, 0, 0);
            away = away.normalize().scale(6);
            self.getMoveControl().setWantedPosition(self.getX() + away.x, Math.max(self.getY(), b.getY() + 3.0), self.getZ() + away.z, 1.4);
            self.getLookControl().setLookAt(self.getX() + away.x, self.getEyeY(), self.getZ() + away.z);
        }
    }

    class SwoopGoal extends Goal {
        SwoopGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return KrasueEntity.this.getTarget() != null && KrasueEntity.this.getTarget().isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            KrasueEntity self = KrasueEntity.this;
            LivingEntity t = self.getTarget();
            if (t == null) return;
            self.getLookControl().setLookAt(t, 30.0f, 30.0f);
            self.getMoveControl().setWantedPosition(t.getX(), t.getY() + 1.2, t.getZ(), 1.0);
            if (self.biteCooldown <= 0 && self.distanceToSqr(t) < 1.6 * 1.6 && self.level() instanceof ServerLevel level) {
                self.biteCooldown = 20;
                self.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                self.doHurtTarget(level, t);
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.biteCooldown > 0) this.biteCooldown--;
        if (this.level() instanceof ServerLevel level) {
            if (this.tickCount % 5 == 0) level.sendParticles(ParticleTypes.GLOW, this.getX(), this.getY() + 0.2, this.getZ(), 1, 0.15, 0.2, 0.15, 0.0);
            if (Kfolk.isDay(level) && level.canSeeSky(this.blockPosition()) && !this.isPersistenceRequired() && this.tickCount % 20 == 0) {
                level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.5, this.getZ(), 10, 0.2, 0.2, 0.2, 0.02);
                this.discard();
            }
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l) l.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0), this);
        return hit;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.VEX_CHARGE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VEX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VEX_DEATH;
    }
}
