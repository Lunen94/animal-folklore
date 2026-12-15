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
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 가득 찬 고독에서 나온 내 편 고독. 불러낸 자리 반경 20칸 안을 지키며 다가오는 적(몬스터)을 모두 공격한다 (주인을 따라가지 않는다).
 * 불러낸 사람·그 사람의 길들인 동물은 건드리지 않는다. 시간이 지나도 사라지지 않고, 죽거나 디스폰될 때(둘레 128블록 안에 플레이어가 없을 때)만 없어진다.
 * 물기(근거리) 피해 8, 4~16블록 떨어진 적에게는 2초마다 독침(원거리) 피해 5. 두 공격 모두 30% 확률로 독 Ⅱ 4초.
 * 주인이 때린 상대·주인을 때린 상대가 지키는 자리 가까이(28블록) 있으면 먼저 노린다.
 */
public class GuSummonEntity extends PathfinderMob implements EliteVisual {
    public static final float BITE_DAMAGE = 8.0f, STING_DAMAGE = 5.0f, POISON_CHANCE = 0.3f;
    /** 지키는 반경 (칸)과 적을 알아채는 거리. */
    public static final double GUARD_RADIUS = 20.0, WATCH_RADIUS = 28.0;
    private @Nullable UUID owner;
    private @Nullable Vec3 home;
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

    /** 지키는 자리 (처음 나온 곳). */
    public Vec3 home() {
        if (this.home == null) this.home = this.position();
        return this.home;
    }

    private boolean nearHome(Entity e, double r) {
        return e.position().distanceToSqr(this.home()) < r * r;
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
        this.goalSelector.addGoal(2, new StayHomeGoal());
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.25, true) {
            @Override
            public boolean canUse() {   // 지키는 자리 밖(20칸 + 2)으로는 쫓아가 물지 않는다 (독침만)
                LivingEntity t = GuSummonEntity.this.getTarget();
                return t != null && GuSummonEntity.this.nearHome(t, GUARD_RADIUS + 2) && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                LivingEntity t = GuSummonEntity.this.getTarget();
                return t != null && GuSummonEntity.this.nearHome(t, GUARD_RADIUS + 2) && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(6, new HomeStrollGoal());
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new OwnerFightGoal());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Mob.class, 5, false, false,
                (t, l) -> t instanceof Enemy && !com.example.animalfolklore.entity.Allies.tamedMonster(t) && !this.isFriend(t) && this.nearHome(t, WATCH_RADIUS)));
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
        LivingEntity tg = this.getTarget();
        if (tg != null && !this.nearHome(tg, WATCH_RADIUS + 2)) this.setTarget(null);   // 너무 멀리 간 적은 놓아준다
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

    /** 지키는 자리에서 20칸 넘게 벗어나면 돌아온다. */
    class StayHomeGoal extends Goal {
        StayHomeGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return !GuSummonEntity.this.nearHome(GuSummonEntity.this, GUARD_RADIUS);
        }

        @Override
        public boolean canContinueToUse() {
            return !GuSummonEntity.this.nearHome(GuSummonEntity.this, GUARD_RADIUS - 1.5) && !GuSummonEntity.this.getNavigation().isDone();
        }

        @Override
        public void start() {
            Vec3 h = GuSummonEntity.this.home();
            GuSummonEntity.this.getNavigation().moveTo(h.x, h.y, h.z, 1.2);
        }
    }

    /** 할 일이 없으면 지키는 자리 안에서 가끔 어슬렁거린다. */
    class HomeStrollGoal extends Goal {
        HomeStrollGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return GuSummonEntity.this.getTarget() == null && GuSummonEntity.this.getRandom().nextInt(120) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return !GuSummonEntity.this.getNavigation().isDone() && GuSummonEntity.this.getTarget() == null;
        }

        @Override
        public void start() {
            Vec3 h = GuSummonEntity.this.home();
            double a = GuSummonEntity.this.getRandom().nextDouble() * Math.PI * 2, r = GuSummonEntity.this.getRandom().nextDouble() * (GUARD_RADIUS - 1);
            GuSummonEntity.this.getNavigation().moveTo(h.x + Math.cos(a) * r, h.y, h.z + Math.sin(a) * r, 0.7);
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
            if (t == null || !t.isAlive() || GuSummonEntity.this.isFriend(t) || !GuSummonEntity.this.nearHome(t, WATCH_RADIUS)) return false;
            if (t == GuSummonEntity.this.getTarget()) return false;
            GuSummonEntity.this.setTarget(t);
            return false;
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    /** 디스폰: 둘레 128블록 안에 플레이어가 하나도 없으면 사라진다 (시간으로는 사라지지 않는다). */
    @Override
    public void checkDespawn() {
        if (this.level().getNearestPlayer(this, 128.0) == null) this.discard();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (this.owner != null) out.putString("Owner", this.owner.toString());
        Vec3 h = this.home();
        out.putDouble("HomeX", h.x);
        out.putDouble("HomeY", h.y);
        out.putDouble("HomeZ", h.z);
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
        this.home = new Vec3(in.getDoubleOr("HomeX", this.getX()), in.getDoubleOr("HomeY", this.getY()), in.getDoubleOr("HomeZ", this.getZ()));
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
