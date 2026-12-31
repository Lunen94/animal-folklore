package com.example.animalfolklore.peril;

import com.example.animalfolklore.combat.Cue;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 궁기 (窮奇, 사흉) — 날개 달린 범. 싸우는 사람을 보면 바른 쪽을 잡아먹고, 나쁜 짓 한 자에게는 짐승을 잡아다 바친다고 한다. 독립 중간보스.
 * <ul>
 *   <li>바람 부는 언덕·봉우리에 마인크래프트 하루 한 번쯤. 체력 500, 방어 14(강도 8).</li>
 *   <li><b>날아 덮치기</b> (8초마다): 날개를 펴 높이 솟았다가 상대에게 내리꽂힌다 (피해 16 + 밀쳐 냄).</li>
 *   <li><b>악을 돕는다</b> (10초마다): 16블록 안 다른 적대 몹에게 힘 I·신속 I 10초 + 체력 6 회복.</li>
 *   <li><b>바른 자를 문다</b>: 체력이 가득한 상대를 물면 피해 1.5배.</li>
 *   <li><b>코 물어뜯기</b>: 물면 출혈을 걸고, 상대에게 걸린 이로운 효과 하나를 빼앗아 제가 가진다 (정직한 자의 코를 먹는다).</li>
 *   <li><b>짐승 선물</b> (25초마다): 늑대 둘(체력 절반 아래면 셋)을 붙잡아 와 상대에게 풀어 놓는다.</li>
 *   <li><b>날개 바람</b> (7초마다, 10블록): 앞쪽 원뿔로 바람을 일으켜 8 + 밀쳐 띄운다.</li>
 * </ul>
 */
public class QiongqiEntity extends PerilBoss {
    private int flyCooldown = 100;
    // 기본 공격 22: 약패턴 = 11, 날아올라 덮치기 = 큰 패턴 ×1.5
    private static final float WEAK = 11.0f, POUNCE = 33.0f;
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(18, 5);
    private final com.example.animalfolklore.arena.ArenaDevices devices = new com.example.animalfolklore.arena.ArenaDevices();
    /** 발악: 악을 부르는 폭풍 (체력 40%, 6초, 반칸형). 블록 뒤에 숨으면 무사 */
    private final com.example.animalfolklore.combat.Desperation desperation = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.qiongqi.0", 0.4f, 6, com.example.animalfolklore.combat.Desperation.Kind.HALF, 28)
            .devices(this.devices, com.example.animalfolklore.arena.GimmickPadBlock.Kind.ROCK)
            .safe(com.example.animalfolklore.combat.Desperation.hidden())
            .onTick((l, b, left, total) -> {
                b.setNoGravity(true);
                b.setDeltaMovement(0, left > total - 20 ? 0.25 : 0, 0);
                if (left % 3 == 0) l.sendParticles(ParticleTypes.CLOUD, b.getX(), b.getY(), b.getZ(), 30, 12, 2, 12, 0.2);
            })
            .onEnd((l, b, left, total) -> b.setNoGravity(false));
    private int flyTicks;
    private int aidCooldown = 100, giftCooldown = 300, gustCooldown = 140;

    public QiongqiEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossEvent.BossBarColor.RED);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 650.0)
                .add(Attributes.ARMOR, 14.0)
                .add(Attributes.ARMOR_TOUGHNESS, 5.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 22.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
                .add(Attributes.STEP_HEIGHT, 1.5)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.SCALE, 2.8);   // 온몸이 보이는 크기 (2026-12-24, 예전 7.0)
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public boolean isFlying() {
        return this.flyTicks > 0;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level() instanceof ServerLevel sl && this.lair() != null && !this.isSealed()) this.devices.tick(sl, this, com.example.animalfolklore.arena.ArenaDevices.Layout.PEAK, this.lair().above());
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.isSealed()) return;   // 사슬에 묶인 동안엔 기술을 못 쓴다
        LivingEntity t = this.getTarget();
        if (t != null && this.desperation.tick(level, this)) return;
        if (this.flyTicks > 0) {
            this.flyTicks--;
            this.setNoGravity(this.flyTicks > 0);
            if (t != null) {
                Vec3 want = this.flyTicks > 20 ? com.example.animalfolklore.combat.Patterns.flyBase(this, t).add(0, 7, 0) : t.position().add(0, 0.5, 0);
                Vec3 v = want.subtract(this.position());
                double sp = this.flyTicks > 20 ? 0.6 : 1.4;
                this.setDeltaMovement(v.length() > sp ? v.normalize().scale(sp) : v);
                if (this.flyTicks <= 20 && this.getBoundingBox().inflate(0.5 * this.reach()).intersects(t.getBoundingBox())) {
                    com.example.animalfolklore.combat.BossElement.both(level, t, this.damageSources().mobAttack(this), POUNCE, com.example.animalfolklore.combat.BossElement.WIND.by(level, this), 12.0f);
                    Vec3 away = t.position().subtract(this.position()).multiply(1, 0, 1).normalize();
                    t.push(away.x * 1.2, 0.5, away.z * 1.2);
                    t.hurtMarked = true;
                    this.flyTicks = 0;
                    this.setNoGravity(false);
                }
            }
            if (this.tickCount % 3 == 0) level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 1, this.getZ(), 2, 1.0, 0.2, 1.0, 0.02);
            return;
        }
        if (t == null || !t.isAlive()) return;
        if (Cue.busy(this)) return;   // 날개 바람을 모으는 중
        if (--this.flyCooldown <= 0 && this.bigGate.ready(this.tickCount) && this.distanceToSqr(t) > 5 * 5 * this.reach() * this.reach()) {
            this.flyCooldown = 160;
            this.bigGate.bigUsed(this.tickCount);
            this.flyTicks = 50;
            Cue.circle(level, t, 3.0, 30, Cue.DANGER);
            Cue.pose(this, com.example.animalfolklore.combat.BossPosePayload.SLAM, 30);
            Cue.warn(level, this, true);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 2.0f, 0.9f);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), PerilRegistry.PERIL_ROAR.get(), SoundSource.HOSTILE, 2.5f, 1.1f);
        }
        if (--this.giftCooldown <= 0 && this.distanceToSqr(t) < 24 * 24 * this.reach() * this.reach()) {
            this.giftCooldown = 500;
            this.giftBeasts(level, t);
        }
        if (--this.gustCooldown <= 0 && this.distanceToSqr(t) < 10 * 10 * this.reach() * this.reach()) {
            this.gustCooldown = 100;
            Cue.cone(level, this, this.getY(), 10.0, 53.0, 15, 0, Cue.GALE);
            Cue.after(level, this, 15, true, () -> this.gust(level));
            this.bigGate.weakUsed();
        }
        if (--this.aidCooldown <= 0) {
            this.aidCooldown = 200;
            for (Monster m : level.getEntitiesOfClass(Monster.class, this.getBoundingBox().inflate(16 * this.reach()), m -> m != this && m.isAlive())) {
                m.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 200, 0), this);
                m.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 0), this);
                m.heal(6.0f);
                level.sendParticles(ParticleTypes.ANGRY_VILLAGER, m.getX(), m.getEyeY() + 0.4, m.getZ(), 3, 0.3, 0.2, 0.3, 0.0);
            }
        }
    }

    /** 짐승 선물: 늑대 둘(절반 아래 셋)을 상대에게 풀어 놓는다. */
    private void giftBeasts(ServerLevel level, LivingEntity t) {
        int n = this.getHealth() < this.getMaxHealth() * 0.5f ? 3 : 2;
        for (int i = 0; i < n; i++) {
            if (!(EntityType.WOLF.create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED) instanceof net.minecraft.world.entity.Mob w)) continue;
            double a = this.random.nextDouble() * Math.PI * 2;
            w.snapTo(this.getX() + Math.cos(a) * 2.5, this.getY(), this.getZ() + Math.sin(a) * 2.5, (float) (a * 180 / Math.PI), 0);
            level.addFreshEntity(w);
            w.setTarget(t);
            if (w instanceof net.minecraft.world.entity.NeutralMob angry) angry.startPersistentAngerTimer();
            level.sendParticles(ParticleTypes.CLOUD, w.getX(), w.getY() + 0.5, w.getZ(), 10, 0.3, 0.3, 0.3, 0.02);
        }
        level.playSound(null, this.getX(), this.getY(), this.getZ(), PerilRegistry.PERIL_ROAR.get(), SoundSource.HOSTILE, 2.5f, 1.3f);
    }

    /** 날개 바람: 앞쪽 원뿔 10블록, 8 + 밀쳐 띄움. */
    private void gust(ServerLevel level) {
        Vec3 fwd = Vec3.directionFromRotation(0.0f, this.getYRot());
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 2.5f, 0.7f);
        for (int i = 1; i <= 10; i++) {
            level.sendParticles(ParticleTypes.CLOUD, this.getX() + fwd.x * i, this.getY() + 1.2, this.getZ() + fwd.z * i, 4, i * 0.2, 0.4, i * 0.2, 0.05);
        }
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(10.0 * this.reach(), 3.0 * this.reach(), 10.0 * this.reach()), e -> e != this && e.isAlive())) {
            Vec3 to = e.position().subtract(this.position()).multiply(1, 0, 1);
            if (to.length() > 10.0 || to.lengthSqr() < 1.0e-4 || fwd.dot(to.normalize()) < 0.6) continue;
            if (e.hurtServer(level, com.example.animalfolklore.combat.BossElement.WIND.by(level, this), WEAK)) {
                Vec3 push = to.normalize().scale(1.5);
                e.setDeltaMovement(push.x, 0.6, push.z);
                e.hurtMarked = true;
            }
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean full = target instanceof LivingEntity l && l.getHealth() >= l.getMaxHealth();
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity bitten) {
            com.example.animalfolklore.effect.BleedingEffect.apply(bitten, 60, this);
            for (MobEffectInstance fx : java.util.List.copyOf(bitten.getActiveEffects())) {   // 코를 먹는다: 이로운 효과 하나를 빼앗음
                if (fx.getEffect().value().isBeneficial()) {
                    bitten.removeEffect(fx.getEffect());
                    this.addEffect(new MobEffectInstance(fx.getEffect(), Math.min(fx.getDuration(), 600), fx.getAmplifier()));
                    break;
                }
            }
        }
        if (hit && full && target instanceof LivingEntity l2) {
            l2.hurtServer(level, this.damageSources().mobAttack(this), WEAK);
            this.bigGate.weakUsed();   // 바른 자를 문다: +50%
        }
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return PerilRegistry.PERIL_ROAR.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }

    /** 몸은 줄었지만 기술 범위는 덜 줄인다. */
    @Override
    protected double reachFactor() {
        return 0.9;
    }
}
