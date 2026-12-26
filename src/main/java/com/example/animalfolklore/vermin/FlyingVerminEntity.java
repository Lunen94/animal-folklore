package com.example.animalfolklore.vermin;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** 날벌레 공용 (거대 말벌·거대 나방): 떠다니다 상대에게 곧장 날아들어 쏘거나 문다. 떨어져도 다치지 않는다. */
public abstract class FlyingVerminEntity extends Monster {
    private int biteCooldown;

    protected FlyingVerminEntity(EntityType<? extends FlyingVerminEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanFloat(true);
        nav.setCanOpenDoors(false);
        return nav;
    }

    /** 공격 사이 틱. */
    protected int biteInterval() {
        return 20;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new SwoopGoal());
        this.goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, Vermin.rivalGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.biteCooldown > 0) this.biteCooldown--;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    class SwoopGoal extends Goal {
        SwoopGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = FlyingVerminEntity.this.getTarget();
            return t != null && t.isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            FlyingVerminEntity self = FlyingVerminEntity.this;
            LivingEntity t = self.getTarget();
            if (t == null) return;
            self.getLookControl().setLookAt(t, 30.0f, 30.0f);
            self.getMoveControl().setWantedPosition(t.getX(), t.getY() + t.getBbHeight() * 0.6, t.getZ(), 1.0);
            double reach = 1.0 + self.getBbWidth() * 0.6 + t.getBbWidth() * 0.5;
            if (self.biteCooldown <= 0 && self.distanceToSqr(t) < reach * reach && self.level() instanceof ServerLevel level) {
                self.biteCooldown = self.biteInterval();
                self.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                self.doHurtTarget(level, t);
            }
        }
    }
}
