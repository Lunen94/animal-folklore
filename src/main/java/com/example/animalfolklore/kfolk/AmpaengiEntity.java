package com.example.animalfolklore.kfolk;

import java.util.EnumSet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 암팽이 (한국, 야광귀) — 설날 밤 내려와 발에 맞는 신을 훔쳐 가는 귀신. 일반급 적대, 체력 10, 빠르다.
 * <ul>
 *   <li>달라붙어 할퀴면 상대 장화 내구도를 8 깎고, 3초 동안 재빨리 달아났다가 다시 온다.</li>
 *   <li>땅에 떨어진 <b>체</b>를 보면(10블록) 다가가 구멍을 세느라 30초 동안 꼼짝하지 않는다 (그사이 맞아도 그대로).</li>
 *   <li>닭을 무서워해 피한다. 해가 뜨면 사라진다 (이름표 등으로 붙잡아 두면 남음).</li>
 * </ul>
 */
public class AmpaengiEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_COUNTING = SynchedEntityData.defineId(AmpaengiEntity.class, EntityDataSerializers.BOOLEAN);
    private int fleeTicks;
    private int countCooldown;

    public AmpaengiEntity(EntityType<? extends AmpaengiEntity> type, Level level) {
        super(type, level);
        this.xpReward = 3;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_COUNTING, false);
    }

    public boolean isCounting() {
        return this.entityData.get(DATA_COUNTING);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new CountHolesGoal());
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Chicken.class, 8.0f, 1.0, 1.5));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.15, true) {
            @Override
            public boolean canUse() {
                return AmpaengiEntity.this.fleeTicks <= 0 && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return AmpaengiEntity.this.fleeTicks <= 0 && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.countCooldown > 0) this.countCooldown--;
        if (this.fleeTicks > 0) {
            this.fleeTicks--;
            if (this.fleeTicks % 10 == 0 && this.getTarget() != null) {
                Vec3 away = DefaultRandomPos.getPosAway(this, 10, 4, this.getTarget().position());
                if (away != null) this.getNavigation().moveTo(away.x, away.y, away.z, 1.6);
            }
        }
        if (Kfolk.isDay(level) && !this.isPersistenceRequired() && level.canSeeSky(this.blockPosition()) && this.tickCount % 20 == 0) {
            level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.5, this.getZ(), 10, 0.2, 0.3, 0.2, 0.02);
            this.discard();
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living) {
            ItemStack boots = living.getItemBySlot(EquipmentSlot.FEET);
            if (!boots.isEmpty()) {
                boots.hurtAndBreak(8, living, EquipmentSlot.FEET);
                Kfolk.tell(living, "ampaengi.shoe", ChatFormatting.GRAY);
            }
            this.fleeTicks = 60;
        }
        return hit;
    }

    /** 바닥에 떨어진 체로 가서 구멍을 센다. */
    class CountHolesGoal extends Goal {
        private @Nullable ItemEntity sieve;
        private int counted;

        CountHolesGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP, Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            if (AmpaengiEntity.this.countCooldown > 0 || AmpaengiEntity.this.tickCount % 5 != 0) return false;
            this.sieve = Kfolk.nearestItem(AmpaengiEntity.this, 10.0, s -> s.is(KfolkRegistry.SIEVE.get()));
            return this.sieve != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.sieve != null && this.sieve.isAlive() && this.counted < 600;
        }

        @Override
        public void start() {
            this.counted = 0;
            AmpaengiEntity.this.setTarget(null);
        }

        @Override
        public void stop() {
            AmpaengiEntity.this.entityData.set(DATA_COUNTING, false);
            AmpaengiEntity.this.countCooldown = 200;
            this.sieve = null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.sieve == null) return;
            AmpaengiEntity self = AmpaengiEntity.this;
            self.setTarget(null);
            self.getLookControl().setLookAt(this.sieve.getX(), this.sieve.getY(), this.sieve.getZ());
            if (self.distanceToSqr(this.sieve) > 1.5 * 1.5) {
                self.getNavigation().moveTo(this.sieve, 1.2);
                return;
            }
            self.getNavigation().stop();
            self.entityData.set(DATA_COUNTING, true);
            this.counted++;
            if (this.counted % 15 == 0 && self.level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.ENCHANT, this.sieve.getX(), this.sieve.getY() + 0.3, this.sieve.getZ(), 3, 0.2, 0.1, 0.2, 0.2);
            }
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.VEX_AMBIENT;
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
