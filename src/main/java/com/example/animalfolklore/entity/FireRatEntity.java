package com.example.animalfolklore.entity;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 화서(火鼠, 불쥐) - 남쪽 불의 산 속에 산다는 쥐. 그 털로 짠 천(화완포)은 불에 넣으면 오히려 깨끗해진다.
 * <ul>
 *   <li>중립. 체력 10, 불·용암에 면역. 네더와 주작의 화산 둥지에 무리 지어 산다.</li>
 *   <li>건드리면 무리가 함께 덤빈다. 물면 3초 동안 불붙는다 (피해 3).</li>
 *   <li>체력이 절반 아래면 <b>불길을 남기며 도망친다</b>.</li>
 *   <li><b>물에 약하다</b>: 물·비에 닿으면 데고, 투척용 물병에도 다친다 (불이 꺼지는 쥐).</li>
 * </ul>
 */
public class FireRatEntity extends Monster {
    private static final float BITE_FIRE_SECONDS = 3.0f;

    public FireRatEntity(EntityType<? extends FireRatEntity> type, Level level) {
        super(type, level);
        this.xpReward = 40;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 170.0)
                .add(Attributes.ARMOR, 22.0)
                .add(Attributes.ARMOR_TOUGHNESS, 11.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 42.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.SCALE, 2.15); // 키 약 1.5블록 (250kg짜리 쥐)
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new FleeBurningGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }

    /** 밝은 낮에도 화산 둥지에서 나올 수 있도록 장소를 가리지 않는다. */
    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return 0.0f;
    }

    @Override
    public boolean isSensitiveToWater() {
        return true;
    }

    public boolean isFleeing() {
        return this.getHealth() < this.getMaxHealth() * 0.5f;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            target.igniteForSeconds(BITE_FIRE_SECONDS);
        }
        return hit;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide()) {
            // 털끝에서 늘 불티가 날린다
            if (this.random.nextInt(3) == 0) {
                this.level().addParticle(ParticleTypes.SMALL_FLAME, this.getRandomX(0.4), this.getY() + 0.4, this.getRandomZ(0.4), 0.0, 0.02, 0.0);
            }
            return;
        }
        // 도망칠 때 지나간 자리에 불길을 남긴다
        if (this.isFleeing() && this.tickCount % 5 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.002
                && this.level() instanceof ServerLevel level
                && net.neoforged.neoforge.event.EventHooks.canEntityGrief(level, this)) {
            BlockPos pos = this.blockPosition();
            if (level.getBlockState(pos).isAir() && BaseFireBlock.canBePlacedAt(level, pos, Direction.NORTH)) {
                level.setBlockAndUpdate(pos, BaseFireBlock.getState(level, pos));
            }
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.SILVERFISH_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SILVERFISH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SILVERFISH_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.3f;
    }

    /** 체력이 절반 아래면 상대에게서 멀리 달아난다. */
    static class FleeBurningGoal extends Goal {
        private final FireRatEntity rat;

        FleeBurningGoal(FireRatEntity rat) {
            this.rat = rat;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return rat.isFleeing() && rat.getTarget() != null;
        }

        @Override
        public void tick() {
            LivingEntity target = rat.getTarget();
            if (target == null || rat.tickCount % 10 != 0) {
                return;
            }
            Vec3 away = DefaultRandomPos.getPosAway(rat, 12, 5, target.position());
            if (away != null) {
                rat.getNavigation().moveTo(away.x, away.y, away.z, 1.5);
            }
        }
    }
}
