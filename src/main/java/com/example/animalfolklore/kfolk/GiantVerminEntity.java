package com.example.animalfolklore.kfolk;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 거대 지네 · 거대 구렁이 · 거대 두꺼비 공통: 지네와 두꺼비, 구렁이가 원수지간인 옛이야기.
 * 나머지 네 독충과도 싸운다 (vermin/Vermin).
 */
public abstract class GiantVerminEntity extends Monster {
    protected GiantVerminEntity(EntityType<? extends GiantVerminEntity> type, Level level) {
        super(type, level);
        this.xpReward = 7;
    }

    protected double chaseSpeed() {
        return 1.1;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, this.chaseSpeed(), true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, com.example.animalfolklore.vermin.Vermin.rivalGoal(this));
    }
}
