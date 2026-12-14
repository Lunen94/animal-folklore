package com.example.animalfolklore.vermin;

import com.example.animalfolklore.kelite.EliteVisual;
import java.util.EnumSet;
import java.util.UUID;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 가득 찬 고독에서 나온 내 편 고독. 1분 동안 불러낸 사람 곁에서 둘레의 적(몬스터)을 모두 공격한다. 불러낸 사람·그 사람의 길들인 동물은 건드리지 않는다.
 * 물기(근거리) 피해 8, 4~16블록 떨어진 적에게는 2초마다 독침(원거리) 피해 5. 두 공격 모두 30% 확률로 독 Ⅱ 4초.
 * 주인이 때린 상대·주인을 때린 상대를 먼저 노린다. 주인에게서 24블록 넘게 떨어지면 곁으로 건너온다.
 */
public class GuSummonEntity extends PathfinderMob implements EliteVisual {
    public static final float BITE_DAMAGE = 8.0f, STING_DAMAGE = 5.0f, POISON_CHANCE = 0.3f;
    public static final int LIFE = 1200;
    private @Nullable UUID owner;
    private int life = LIFE;
    private int stingCooldown = 20;

    public GuSummonEntity(EntityType<? extends GuSummonEntity> type, Level level) {
        super(type, level);
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 60.0).add(Attributes.ARMOR, 4.0).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, BITE_DAMAGE).add(Attributes.FOLLOW_RANGE, 24.0).add(Attributes.STEP_HEIGHT, 1.0);
    }

    public void setOwner(Player p) {
        this.owner = p.getUUID();
    }

    public @Nullable Player ownerPlayer() {
        return this.owner == null ? null : this.level().getPlayerByUUID(this.owner);
    }

    /** 같은 편인가: 주인, 주인의 길들인 동물, 같은 주인의 다른 고독. */
    public boolean isFriend(Entity e) {
        if (this.owner == null) return false;
        if (e.getUUID().equals(this.owner)) return true;
        if (e instanceof TamableAnimal t && t.getOwner() != null && this.owner.equals(t.getOwner().getUUID())) return true;
        return e instanceof GuSummonEntity g && this.owner.equals(g.owner);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new StingGoal());
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25, true));
        this.goalSelector.addGoal(3, new FollowOwnerGoal());
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new OwnerFightGoal());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Mob.class, 5, true, false,
                (t, l) -> t instanceof Enemy && !this.isFriend(t) && t.distanceToSqr(this) < 16 * 16));
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return !this.isFriend(target) && super.canAttack(target);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() != null && this.isFriend(source.getEntity())) return false;
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l && this.random.nextFloat() < POISON_CHANCE) {
            l.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1), this);
        }
        return hit;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.stingCooldown > 0) this.stingCooldown--;
        if (--this.life <= 0 || (this.owner != null && this.tickCount > 40 && this.ownerPlayer() == null && this.tickCount % 20 == 0 && this.life < LIFE - 200)) {
            level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.5, this.getZ(), 20, 0.4, 0.4, 0.4, 0.02);
            this.playSound(SoundEvents.SILVERFISH_DEATH, 1.0f, 0.5f);
            this.discard();
            return;
        }
        if (this.tickCount % 10 == 0) level.sendParticles(ParticleTypes.ITEM_SLIME, this.getX(), this.getY() + 0.3, this.getZ(), 1, 0.3, 0.1, 0.3, 0.0);
    }

    /** 4~16블록 떨어진 적에게 독침을 쏜다. */
    class StingGoal extends Goal {
        StingGoal() {
            this.setFlags(EnumSet.of(Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = GuSummonEntity.this.getTarget();
            if (t == null || !t.isAlive() || GuSummonEntity.this.stingCooldown > 0) return false;
            double d = GuSummonEntity.this.distanceToSqr(t);
            return d > 4 * 4 && d < 16 * 16 && GuSummonEntity.this.hasLineOfSight(t);
        }

        @Override
        public void start() {
            GuSummonEntity self = GuSummonEntity.this;
            LivingEntity t = self.getTarget();
            if (t == null) return;
            self.getLookControl().setLookAt(t, 30, 30);
            self.stingCooldown = 40;
            GuStingerProjectile p = new GuStingerProjectile(self.level(), self);
            p.setPos(self.getX(), self.getEyeY() - 0.2, self.getZ());
            double dx = t.getX() - self.getX(), dz = t.getZ() - self.getZ();
            double dy = t.getY(0.5) - p.getY();
            double h = Math.sqrt(dx * dx + dz * dz);
            p.shoot(dx, dy + h * 0.08, dz, 1.5f, 2.0f);
            self.level().addFreshEntity(p);
            self.playSound(SoundEvents.LLAMA_SPIT, 1.0f, 0.6f);
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }
    }

    /** 주인 곁을 지킨다: 10블록 넘게 떨어지면 따라가고, 24블록 넘으면 곁으로 건너온다. */
    class FollowOwnerGoal extends Goal {
        FollowOwnerGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            Player p = GuSummonEntity.this.ownerPlayer();
            return p != null && GuSummonEntity.this.getTarget() == null && GuSummonEntity.this.distanceToSqr(p) > 10 * 10;
        }

        @Override
        public boolean canContinueToUse() {
            Player p = GuSummonEntity.this.ownerPlayer();
            return p != null && GuSummonEntity.this.getTarget() == null && GuSummonEntity.this.distanceToSqr(p) > 4 * 4;
        }

        @Override
        public void tick() {
            GuSummonEntity self = GuSummonEntity.this;
            Player p = self.ownerPlayer();
            if (p == null) return;
            if (self.distanceToSqr(p) > 24 * 24 && p.onGround()) {
                Vec3 at = p.position().subtract(p.getLookAngle().multiply(1, 0, 1).normalize().scale(1.5));
                self.snapTo(at.x, p.getY(), at.z, self.getYRot(), 0);
                self.getNavigation().stop();
                return;
            }
            if (self.tickCount % 10 == 0) self.getNavigation().moveTo(p, 1.2);
        }
    }

    /** 주인이 때린 상대, 주인을 때린 상대를 먼저 노린다. */
    class OwnerFightGoal extends Goal {
        @Override
        public boolean canUse() {
            Player p = GuSummonEntity.this.ownerPlayer();
            if (p == null) return false;
            LivingEntity t = p.getLastHurtByMob();
            if (t == null || !t.isAlive() || GuSummonEntity.this.isFriend(t)) t = p.getLastHurtMob();
            if (t == null || !t.isAlive() || GuSummonEntity.this.isFriend(t) || t.distanceToSqr(GuSummonEntity.this) > 20 * 20) return false;
            if (t == GuSummonEntity.this.getTarget()) return false;
            GuSummonEntity.this.setTarget(t);
            return false;
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (this.owner != null) out.putString("Owner", this.owner.toString());
        out.putInt("Life", this.life);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        String o = in.getStringOr("Owner", "");
        try {
            this.owner = o.isEmpty() ? null : UUID.fromString(o);
        } catch (IllegalArgumentException e) {
            this.owner = null;
        }
        this.life = in.getIntOr("Life", LIFE);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.SILVERFISH_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SILVERFISH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SILVERFISH_DEATH;
    }
}
