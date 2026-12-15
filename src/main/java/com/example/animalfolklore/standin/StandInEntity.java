package com.example.animalfolklore.standin;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 대타 (시험용): 크리에이티브로 구경할 때 서바이벌 플레이어 대신 "사람이 있다"는 판정을 내 주는 허수아비 전사. 체력 800 · 공격 10.
 * <ul>
 *   <li>중간보스 자리(사방신 제단·둥지 돌·사흉 보금자리)와 사방신이 나오는 곳(분화구·물 빠진 방·산신각·정자)이 이 대타도 사람으로 센다.</li>
 *   <li>제자리에 서 있다가 둘레 16블록의 적대 몹에게 덤빈다. 맞으면 맞받아친다. 사라지지 않는다.</li>
 *   <li>보스가 플레이어만 노리는 기술은 대타를 노리지 않을 수 있다 (대타가 먼저 때리면 대부분 맞받아친다).</li>
 * </ul>
 */
public class StandInEntity extends PathfinderMob {
    public StandInEntity(EntityType<? extends StandInEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.setCustomName(Component.translatable("entity.animalfolklore.stand_in"));
        this.setCustomNameVisible(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 800.0)
                .add(Attributes.ATTACK_DAMAGE, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false, (t, l) -> t instanceof Enemy && !com.example.animalfolklore.entity.Allies.tamedMonster(t) && t.distanceTo(this) < 16));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // 둘레 적대 몹이 상대가 없거나 크리에이티브 플레이어만 보고 있으면 대타를 노리게 한다 (플레이어 대신 맞아 준다)
        if (this.level() instanceof ServerLevel level && this.tickCount % 20 == 3) {
            for (Mob m : level.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(24.0), e -> e instanceof net.minecraft.world.entity.monster.Enemy && e.isAlive() && e != this)) {
                LivingEntity t = m.getTarget();
                if (t == null || !t.isAlive() || t instanceof Player p && (p.isCreative() || p.isSpectator())) m.setTarget(this);
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    // ------------------------------------------------------------------ "사람이 있다" 판정

    /** 서바이벌 플레이어인가, 또는 대타인가. */
    public static boolean counts(net.minecraft.world.entity.Entity e) {
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator() && p.isAlive();
        return e instanceof StandInEntity s && s.isAlive();
    }

    /** 둘레의 대타들 (서바이벌 플레이어 판정에 덧붙인다). */
    public static List<StandInEntity> near(ServerLevel level, Vec3 c, double r, double h) {
        return new ArrayList<>(level.getEntitiesOfClass(StandInEntity.class, new AABB(c, c).inflate(r, h, r), LivingEntity::isAlive));
    }

    /** 판정 대상들: 서바이벌 플레이어 + 대타. */
    public static List<LivingEntity> watchers(ServerLevel level, Vec3 c, double r, double h) {
        List<LivingEntity> out = new ArrayList<>();
        for (Player p : level.players()) if (counts(p)) out.add(p);
        out.addAll(near(level, c, r, h));
        return out;
    }
}
