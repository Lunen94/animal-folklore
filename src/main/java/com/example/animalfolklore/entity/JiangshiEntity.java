package com.example.animalfolklore.entity;

import com.example.animalfolklore.entity.ai.HopMoveControl;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 강시 (중국 설화) - 굳은 채 두 팔을 앞으로 뻗고 콩콩 뛰어다니는 시체. 청나라 관복과 관모 차림.
 * <ul>
 *   <li><b>뛰어서만 움직인다</b> ({@link HopMoveControl}): 한 번에 약 3블록. 달리면 따돌릴 수 있다.</li>
 *   <li><b>숨결을 쫓는다</b>: 눈이 멀어 벽 너머도 숨소리로 찾아온다. 대신 <b>웅크리면(숨 참기)</b>
 *       바로 옆(2.5블록)이 아니면 찾지 못하고, 쫓던 중에도 놓친다.</li>
 *   <li><b>기를 빨아들인다</b>: 물리면 허기와 잠깐의 느려짐, 강시는 체력 1을 회복한다. 전체적으로 좀비보다 조금 센 정도.</li>
 *   <li>햇빛에 타고, <b>닭(새벽을 알리는 수탉)</b>을 무서워해 피한다. 주민도 노린다. 언데드라 강타에 약하다.</li>
 * </ul>
 */
public class JiangshiEntity extends Monster {
    private static final double BREATH_SENSE_CLOSE = 2.5;   // 숨을 참아도 이만큼 가까우면 들킨다
    private static final int LOSE_TRACK_TICKS = 30;

    private int holdBreathTicks;
    private boolean wasOnGround = true;

    public JiangshiEntity(EntityType<? extends JiangshiEntity> type, Level level) {
        super(type, level);
        this.moveControl = new HopMoveControl(this, 6);
        this.xpReward = 7;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 22.0)      // 좀비 20
                .add(Attributes.ARMOR, 2.0)            // 좀비와 같음
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 4.0)     // 좀비 3
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.1)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        // 새벽을 알리는 닭을 피한다
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, LivingEntity.class, 6.0f, 1.0, 1.3,
                e -> e.getType() == EntityType.CHICKEN));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25, false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        // 시야가 아니라 숨결로 찾는다 (mustSee = false)
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, false, false,
                (target, level) -> this.canSenseBreath(target)));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, false, false,
                (target, level) -> target.getType() == EntityType.VILLAGER || target.getType() == EntityType.WANDERING_TRADER));
    }

    private boolean canSenseBreath(LivingEntity target) {
        return !target.isShiftKeyDown() || this.distanceTo(target) < BREATH_SENSE_CLOSE;
    }

    // ------------------------------------------------------------------ 상태

    @Override
    public void aiStep() {
        super.aiStep();
        // 강시는 햇빛에 탄다 (좀비처럼): 낮에 하늘이 보이고 물·비·머리 가리개가 없으면
        com.example.animalfolklore.entity.SunBurn.tick(this);
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        // 착지할 때 쿵
        if (this.onGround() && !this.wasOnGround) {
            this.playSound(SoundEvents.ZOMBIE_STEP, 0.7f, 0.6f);
        }
        this.wasOnGround = this.onGround();

        // 숨을 참으면 놓친다
        if (this.getTarget() instanceof Player player && !this.canSenseBreath(player)) {
            if (++this.holdBreathTicks > LOSE_TRACK_TICKS) {
                this.setTarget(null);
                this.holdBreathTicks = 0;
            }
        } else {
            this.holdBreathTicks = 0;
        }

        // 햇빛에 탄다
        if (this.isAlive() && this.isInSunlight(level)) {
            this.igniteForSeconds(8.0f);
        }
    }

    private boolean isInSunlight(ServerLevel level) {
        if (!level.dimensionType().hasSkyLight() || level.isRaining() || this.isInWater()) {
            return false;
        }
        long time = Math.floorMod(level.getDayTime(), 24000L);
        if (time >= 12500L) {
            return false;
        }
        return level.canSeeSky(BlockPos.containing(this.getX(), this.getEyeY(), this.getZ()));
    }

    // ------------------------------------------------------------------ 전투

    /** 기를 빨아들인다: 허기와 잠깐의 느려짐, 자신은 회복. */
    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 0), this);
            living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 1), this);
            this.heal(1.0f);
            level.sendParticles(ParticleTypes.SOUL, target.getX(), target.getEyeY() - 0.2, target.getZ(), 4, 0.2, 0.2, 0.2, 0.02);
        }
        return hit;
    }

    // ------------------------------------------------------------------ 소리

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ZOMBIE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6f;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }
}
