package com.example.animalfolklore.entity;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.entity.ai.WallLeaper;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 추파카브라 (중남미 설화) - 가축의 피를 빨아먹는다는 작은 괴물.
 * <ul>
 *   <li>약하다: 체력 12. 샷건 두 방이면 쓰러진다.</li>
 *   <li>밤에 나타나 <b>가축을 먼저 노리고</b>, 근처에 가축이 없으면 플레이어를 노린다.</li>
 *   <li>달려들 때 <b>좌우로 껑충껑충 뛰며 지그재그</b>로 다가와서 단발 무기로는 맞히기 어렵다.</li>
 *   <li>물 때마다 피를 빨아 체력을 회복한다.</li>
 *   <li>2칸 높이의 돌담 정도는 훌쩍 뛰어넘는다 ({@link WallLeaper}).</li>
 * </ul>
 */
public class ChupacabraEntity extends Monster {
    /** 노리는 가축 목록. data/animalfolklore/tags/entity_type/chupacabra_prey.json 에서 바꿀 수 있다. */
    public static final TagKey<EntityType<?>> PREY = TagKey.create(Registries.ENTITY_TYPE, AnimalFolklore.id("chupacabra_prey"));

    private static final float BITE_HEAL = 2.0f;
    private int zigzagCooldown = 0;
    private int zigzagDirection = 1;
    private final WallLeaper wallLeaper = new WallLeaper(2, 2); // 2칸 담까지, 키 1.4 -> 머리 공간 2칸

    public ChupacabraEntity(EntityType<? extends ChupacabraEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 12.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        // 1순위: 나를 때린 상대에게 반격 / 2순위: 가축 / 3순위: 플레이어
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                (target, level) -> target.getType().is(PREY)));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** 길이 막혀도 목표 쪽으로 계속 다가가서 담에 부딪히면 뛰어넘는다. */
    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide()) {
            this.wallLeaper.tick(this);
            this.zigzagTowardsTarget();
        }
    }

    /** 목표와 3~20블록 거리일 때, 일정 간격으로 좌우 번갈아 옆으로 뛴다. */
    private void zigzagTowardsTarget() {
        LivingEntity target = this.getTarget();
        if (target == null || !this.onGround()) {
            return;
        }
        if (--this.zigzagCooldown > 0) {
            return;
        }
        double distSqr = this.distanceToSqr(target);
        if (distSqr < 3 * 3 || distSqr > 20 * 20) {
            return;
        }
        Vec3 toTarget = target.position().subtract(this.position());
        Vec3 forward = new Vec3(toTarget.x, 0, toTarget.z).normalize();
        Vec3 side = new Vec3(-forward.z, 0, forward.x).scale(0.45 * this.zigzagDirection);
        this.setDeltaMovement(this.getDeltaMovement().add(side.x, 0.28, side.z));

        this.zigzagDirection = -this.zigzagDirection;
        this.zigzagCooldown = 10 + this.random.nextInt(10);
    }

    /** 물면 피를 빨아 회복한다. */
    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            this.heal(BITE_HEAL);
            this.playSound(SoundEvents.FOX_BITE, 1.0f, 0.6f);
        }
        return hit;
    }

    // ---- 소리: 여우 소리를 낮고 거칠게 ----

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.isAggressive() ? SoundEvents.FOX_SCREECH : SoundEvents.FOX_AGGRO;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.FOX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FOX_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.65f;
    }
}
