package com.example.animalfolklore.entity;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 하피 (그리스 신화): 폭풍 바람의 정령. 새의 날개와 발톱을 가진 여자. 청룡 쪽 상급 엘리트, 늘 날아다닌다.
 * <ul>
 *   <li>상대의 머리 위를 빠르게 돌다가</li>
 *   <li><b>바람 날리기</b>: 제자리에서 날갯짓해 돌풍을 날린다 (9 + 크게 밀침, 블록에 막힘).</li>
 *   <li><b>급강하</b>: 빠르게 내리꽂으며 발톱으로 할퀸다 (16), 다시 솟구친다.</li>
 *   <li>단순하지만 능력치가 높다: 체력 230, 방어 14.</li>
 * </ul>
 */
public class HarpyEntity extends Monster {
    public static final ResourceKey<DamageType> GALE_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("harpy_gale"));
    public static final int WANDER = 0, CIRCLE = 1, GUST = 2, DIVE = 3, CLIMB = 4;
    /** 돌풍 = 약패턴(기본 공격의 절반), 급강하 = 큰 패턴(1.5배, 2초 멈췄다가) */
    private final com.example.animalfolklore.combat.Patterns.BigGate diveGate = new com.example.animalfolklore.combat.Patterns.BigGate(20, 6);
    private int featherCd = 40;
    private static final int DIVE_HOLD = 40;
    private static final double GUST_SPEED = 1.4, GUST_RANGE = 32.0;
    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(HarpyEntity.class, EntityDataSerializers.INT);

    private record Gust(Vec3 pos, Vec3 dir, double travelled) {}

    private final List<Gust> gusts = new ArrayList<>();
    private int stateTicks;
    private int circleTime;
    private float orbitAngle;
    private boolean diveHit;
    private @Nullable Vec3 wanderTo;

    public HarpyEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 50;
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 200.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.ARMOR_TOUGHNESS, 3.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FLYING_SPEED, 0.6)
                .add(Attributes.ATTACK_DAMAGE, 14.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, WANDER);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    public int getState() {
        return this.entityData.get(DATA_STATE);
    }

    private void setState(int state) {
        this.entityData.set(DATA_STATE, state);
        this.stateTicks = 0;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.world.damagesource.DamageTypes.FALL)) {
            return false; // 날개가 있다
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.setNoGravity(true);
        this.tickGusts(level);
        LivingEntity target = this.getTarget();
        boolean fighting = target != null && target.isAlive() && !(target instanceof Player p && (p.isCreative() || p.isSpectator()));
        if (!fighting && this.getState() != WANDER) {
            this.setState(WANDER);
        } else if (fighting && this.getState() == WANDER) {
            this.setState(CIRCLE);
            this.circleTime = 40 + this.random.nextInt(30);
            this.playSound(ModSounds.VERMILION_AMBIENT.get(), 1.2f, 1.45f);
        }
        this.stateTicks++;
        switch (this.getState()) {
            case WANDER -> this.tickWander(level);
            case CIRCLE -> {
                this.orbitAngle += 0.06f;
                Vec3 orbit = com.example.animalfolklore.combat.Patterns.flyBase(this, target).add(Mth.cos(this.orbitAngle) * 8.0, 6.0, Mth.sin(this.orbitAngle) * 8.0);
                this.flyTowards(orbit, 0.55);
                this.faceTowards(this.position().add(this.getDeltaMovement()));
                // 깃털 공격 (약패턴 2초): 깃털 하나를 날려 3
                if (--this.featherCd <= 0 && this.hasLineOfSight(target)) {
                    this.featherCd = 40;
                    Vec3 a = this.position().add(0, this.getBbHeight() * 0.6, 0), b = target.getEyePosition();
                    for (int i = 0; i <= 10; i++) {
                        Vec3 p = a.lerp(b, i / 10.0);
                        level.sendParticles(ParticleTypes.WHITE_ASH, p.x, p.y, p.z, 2, 0.03, 0.03, 0.03, 0.0);
                    }
                    target.hurtServer(level, this.damageSources().mobAttack(this), 3.0f);
                    this.playSound(SoundEvents.ARROW_SHOOT, 0.8f, 1.6f);
                    this.diveGate.weakUsed();
                }
                if (this.stateTicks >= this.circleTime && this.hasLineOfSight(target)) {
                    boolean dive = this.diveGate.ready(this.tickCount);
                    if (!dive) this.diveGate.weakUsed();
                    else this.diveGate.bigUsed(this.tickCount);
                    this.setState(dive ? DIVE : GUST);
                    this.diveHit = false;
                    if (this.getState() == DIVE) {
                        this.playSound(SoundEvents.PHANTOM_SWOOP, 1.5f, 1.2f);
                    }
                }
            }
            case GUST -> {
                this.setDeltaMovement(this.getDeltaMovement().scale(0.7));
                this.faceTowards(target.position());
                if (this.stateTicks % 6 == 0) {
                    this.playSound(SoundEvents.PHANTOM_FLAP, 1.2f, 1.3f);
                }
                if (this.stateTicks == 14) {
                    Vec3 from = this.position().add(0, this.getBbHeight() * 0.6, 0);
                    Vec3 dir = target.getEyePosition().subtract(from).normalize();
                    this.gusts.add(new Gust(from, dir, 0.0));
                    this.playSound(SoundEvents.ENDER_DRAGON_FLAP, 1.4f, 1.7f);
                }
                if (this.stateTicks >= 22) {
                    this.backToCircle();
                }
            }
            case DIVE -> {
                if (this.stateTicks < DIVE_HOLD) {   // 전조: 높이 올라 2초 동안 멈춰 노려본다
                    this.setDeltaMovement(0, this.stateTicks < 10 ? 0.15 : 0, 0);
                    this.faceTowards(target.position());
                    if (this.stateTicks % 8 == 0) level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 1, this.getZ(), 6, 0.4, 0.4, 0.4, 0.1);
                    return;
                }
                Vec3 aim = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(this.position());
                Vec3 want = aim.normalize().scale(1.15);
                Vec3 cur = this.getDeltaMovement();
                this.setDeltaMovement(this.stateTicks < DIVE_HOLD + 8 ? cur.add(want.subtract(cur).scale(0.4)) : cur);
                this.faceTowards(this.position().add(this.getDeltaMovement()));
                if (!this.diveHit && this.getBoundingBox().inflate(0.6).intersects(target.getBoundingBox())) {
                    this.diveHit = true;
                    if (com.example.animalfolklore.combat.Patterns.hitBig(level, this, target, 1.5f)) {
                        target.addEffect(com.example.animalfolklore.registry.ModEffects.bleeding(60), this);
                        Vec3 d = this.getDeltaMovement().multiply(1, 0, 1).normalize();
                        target.knockback(0.8, -d.x, -d.z);
                        this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0f, 1.3f);
                    }
                    this.setState(CLIMB);
                } else if (this.stateTicks > DIVE_HOLD + 30 || this.onGround() || this.horizontalCollision) {
                    this.setState(CLIMB);
                }
            }
            case CLIMB -> {
                Vec3 up = this.position().add(this.getDeltaMovement().multiply(1, 0, 1).normalize().scale(4.0)).add(0, 6.0, 0);
                up = com.example.animalfolklore.combat.Patterns.climbTo(this, target, up, 6.0);
                this.flyTowards(up, 0.6);
                this.faceTowards(this.position().add(this.getDeltaMovement()));
                if (this.stateTicks >= 20) {
                    this.backToCircle();
                }
            }
            default -> this.setState(WANDER);
        }
    }

    private void backToCircle() {
        this.setState(CIRCLE);
        this.circleTime = 40 + this.random.nextInt(40);
    }

    private void tickWander(ServerLevel level) {
        if (this.wanderTo == null || this.position().distanceToSqr(this.wanderTo) < 4.0 || this.stateTicks % 120 == 0) {
            double x = this.getX() + (this.random.nextDouble() - 0.5) * 24.0;
            double z = this.getZ() + (this.random.nextDouble() - 0.5) * 24.0;
            int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
            this.wanderTo = new Vec3(x, ground + 6.0 + this.random.nextDouble() * 6.0, z);
        }
        this.flyTowards(this.wanderTo, 0.25);
        this.faceTowards(this.position().add(this.getDeltaMovement()));
    }

    private void flyTowards(Vec3 to, double speed) {
        Vec3 want = to.subtract(this.position());
        if (want.lengthSqr() > speed * speed) {
            want = want.normalize().scale(speed);
        }
        Vec3 cur = this.getDeltaMovement();
        this.setDeltaMovement(cur.add(want.subtract(cur).scale(0.15)));
    }

    private void faceTowards(Vec3 point) {
        Vec3 to = point.subtract(this.position());
        if (to.horizontalDistanceSqr() < 1.0e-4) {
            return;
        }
        float yaw = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90.0f;
        this.setYRot(yaw);
        this.setYBodyRot(yaw);
        this.setYHeadRot(yaw);
    }

    private void tickGusts(ServerLevel level) {
        if (this.gusts.isEmpty()) {
            return;
        }
        DamageSource gale = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(GALE_DAMAGE), this);
        List<Gust> next = new ArrayList<>();
        for (Gust g : this.gusts) {
            Vec3 to = g.pos.add(g.dir.scale(GUST_SPEED));
            if (level.clip(new ClipContext(g.pos, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) {
                level.sendParticles(ParticleTypes.CLOUD, to.x, to.y, to.z, 8, 0.4, 0.4, 0.4, 0.05);
                continue;
            }
            level.sendParticles(ParticleTypes.CLOUD, to.x, to.y, to.z, 3, 0.25, 0.25, 0.25, 0.02);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, to.x, to.y, to.z, 1, 0.0, 0.0, 0.0, 0.0);
            boolean hit = false;
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(to, to).inflate(1.1),
                    e -> e != this && e.isAlive() && !(e instanceof HarpyEntity))) {
                if (e.hurtServer(level, gale, com.example.animalfolklore.combat.Patterns.weak(this))) {
                    e.push(g.dir.x * 1.6, 0.45, g.dir.z * 1.6);
                    e.hurtMarked = true;
                }
                hit = true;
            }
            if (!hit && g.travelled + GUST_SPEED < GUST_RANGE) {
                next.add(new Gust(to, g.dir, g.travelled + GUST_SPEED));
            }
        }
        this.gusts.clear();
        this.gusts.addAll(next);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide() && this.getState() == DIVE && this.random.nextInt(2) == 0) {
            this.level().addParticle(ParticleTypes.CLOUD, this.getX(), this.getY(0.5), this.getZ(), 0.0, 0.0, 0.0);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, net.minecraft.world.entity.Entity target) {
        return false; // 공격은 바람과 급강하로만
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return ModSounds.VERMILION_AMBIENT.get();
    }

    @Override
    protected float getSoundVolume() {
        return 0.8f;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.PHOENIX_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.PHOENIX_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.4f;
    }
}
