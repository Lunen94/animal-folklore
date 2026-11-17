package com.example.animalfolklore.sea;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

/**
 * 부 다리야 (걸프 연안 설화): 밤바다에서 선원과 진주 잡이 잠수부를 덮치는 바다의 악령. 일반급.
 * <ul>
 *   <li>밤바다 깊이 가라앉아 있다가, 물에 들어온 사람이나 배 탄 사람 아래로 다가가 <b>물속에서 빠르게 솟구쳐</b> 덮친다.</li>
 *   <li>배를 탄 상대를 덮치면 절반 확률로 배에서 끌어내린다. 맞으면 2초 느려짐.</li>
 *   <li>물 밖으로는 나오지 않는다 (땅 위의 사람은 쫓지 않는다).</li>
 * </ul>
 */
public class BuDaryaEntity extends Monster {
    private static final double SWIM = 0.13;
    private int riseCooldown = 40;
    private int riseTicks;
    private int meleeCooldown;
    private int wander;
    private Vec3 wanderTo = null;

    public BuDaryaEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    /** 밤(어두울 때) 해수면 아래 3칸 이상 깊은 물속. */
    public static boolean checkSpawnRules(EntityType<BuDaryaEntity> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL
                && pos.getY() < level.getSeaLevel() - 3
                && level.getFluidState(pos).is(FluidTags.WATER) && level.getFluidState(pos.above()).is(FluidTags.WATER)
                && (EntitySpawnReason.isSpawner(reason) || Monster.isDarkEnoughToSpawn(level, pos, random));
    }

    /** 물에 들어와 있거나 배를 탄 상대만 노린다. */
    static boolean atSea(LivingEntity e) {
        return e.isInWater() || e.getVehicle() instanceof AbstractBoat;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new LurkAndRiseGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, false, false,
                (target, level) -> atSea(target)));
    }

    public boolean isRising() {
        return this.riseTicks > 0;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return !source.is(DamageTypes.DROWN) && super.hurtServer(level, source, amount);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.setNoGravity(this.isInWater());
        if (this.riseCooldown > 0) this.riseCooldown--;
        if (this.meleeCooldown > 0) this.meleeCooldown--;
        LivingEntity target = this.getTarget();
        if (target != null && !atSea(target) && this.getLastHurtByMob() != target) {
            this.setTarget(null);   // 뭍으로 달아나면 놓아준다
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide() && this.isInWater() && this.random.nextInt(this.isRising() ? 1 : 6) == 0) {
            this.level().addParticle(ParticleTypes.BUBBLE, this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 0, 0.05, 0);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SeaMobs.BU_DARYA_WAIL.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isInWater() ? SoundEvents.DROWNED_HURT_WATER : SoundEvents.DROWNED_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isInWater() ? SoundEvents.DROWNED_DEATH_WATER : SoundEvents.DROWNED_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7f;
    }

    /** 물속에서만 움직인다: 상대 아래로 깊이 다가가 솟구치고, 상대가 없으면 바닥 가까이 떠돈다. */
    static class LurkAndRiseGoal extends Goal {
        private final BuDaryaEntity mob;

        LurkAndRiseGoal(BuDaryaEntity mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.mob.isInWater() || this.mob.isRising();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        private void swimTo(Vec3 to, double speed) {
            Vec3 d = to.subtract(this.mob.position());
            if (d.lengthSqr() < 0.04) return;
            Vec3 want = d.normalize().scale(speed);
            Vec3 next = this.mob.position().add(want.scale(4));
            if (!this.mob.level().getFluidState(BlockPos.containing(next.x, next.y + 0.5, next.z)).is(FluidTags.WATER)) {
                want = new Vec3(want.x * 0.2, Math.min(want.y, 0), want.z * 0.2);   // 물 밖으로는 나가지 않는다
            }
            Vec3 cur = this.mob.getDeltaMovement();
            this.mob.setDeltaMovement(cur.add(want.subtract(cur).scale(0.25)));
            float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0f;
            this.mob.setYRot(yaw);
            this.mob.setYBodyRot(yaw);
        }

        @Override
        public void tick() {
            BuDaryaEntity m = this.mob;
            LivingEntity target = m.getTarget();
            if (m.riseTicks > 0) {
                m.riseTicks++;
                if (target != null) {
                    Vec3 to = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(m.position()).normalize().scale(0.85);
                    m.setDeltaMovement(to);
                    if (m.getBoundingBox().inflate(0.4).intersects(target.getBoundingBox()) && m.level() instanceof ServerLevel sl) {
                        m.doHurtTarget(sl, target);
                        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1), m);
                        if (target.getVehicle() instanceof AbstractBoat boat && m.random.nextBoolean()) {
                            target.stopRiding();
                            boat.setDeltaMovement(boat.getDeltaMovement().add(0, 0.5, 0));
                            target.setDeltaMovement(target.getDeltaMovement().add(0, -0.3, 0));
                        }
                        sl.sendParticles(ParticleTypes.SPLASH, target.getX(), target.getY() + 0.5, target.getZ(), 30, 0.6, 0.4, 0.6, 0.2);
                        m.riseTicks = 0;
                    }
                }
                if (m.riseTicks > 16) m.riseTicks = 0;
                return;
            }
            if (target == null || !target.isAlive()) {
                // 바닥 가까이 천천히 떠돈다
                if (--m.wander <= 0 || m.wanderTo == null) {
                    m.wander = 80 + m.random.nextInt(80);
                    m.wanderTo = m.position().add(m.random.nextGaussian() * 6, -1 - m.random.nextDouble() * 2, m.random.nextGaussian() * 6);
                }
                this.swimTo(m.wanderTo, 0.05);
                return;
            }
            m.getLookControl().setLookAt(target, 30.0f, 30.0f);
            double hx = target.getX() - m.getX(), hz = target.getZ() - m.getZ();
            double horiz = Math.sqrt(hx * hx + hz * hz);
            double below = target.getY() - m.getY();
            if (horiz < 4.0 && below > 1.5 && m.riseCooldown == 0) {
                m.riseTicks = 1;                                  // 솟구친다
                m.riseCooldown = 50 + m.random.nextInt(30);
                m.playSound(SoundEvents.DROWNED_SHOOT, 1.0f, 0.6f);
                return;
            }
            if (horiz < 1.8 && Math.abs(below) < 2.0 && m.meleeCooldown == 0 && m.level() instanceof ServerLevel sl) {
                m.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                m.doHurtTarget(sl, target);
                m.meleeCooldown = 20;
            }
            // 상대 발밑 4칸 아래로 다가간다
            this.swimTo(new Vec3(target.getX(), Math.min(target.getY() - 4.0, m.level().getSeaLevel() - 2.0), target.getZ()), SWIM);
        }
    }
}
