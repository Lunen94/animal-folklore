package com.example.animalfolklore.midboss;

import com.example.animalfolklore.combat.Cue;
import com.example.animalfolklore.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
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
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 필방 (畢方, 『산해경』): 학처럼 생긴 외다리 새. 푸른 바탕에 붉은 무늬, 흰 부리. 나타나는 곳마다 괴이한 불이 일어난다.
 * 주작의 화산 둥지 한가운데 제단을 날개로 감싸고 앉아 있다가, 다리를 건너오면(22블록) 날개를 활짝 펴고 깨어나는 <b>중간보스</b>. 키 약 7블록.
 * <ul>
 *   <li><b>불씨 뿌리기</b>: 날갯짓으로 불씨를 흩뿌린다. 떨어진 자리는 5초 동안 불길 (0.5초마다 4 + 불).</li>
 *   <li><b>불 날개바람</b>: 멈춰 떠서 앞쪽 원뿔(18블록)로 불바람 (0.2초마다 4 + 불, 2초).</li>
 *   <li><b>외발 내려찍기</b>: 내리꽂아 한 발로 내려앉으며 불의 고리 (반경 8, 14 + 불 + 밀침). 내려앉은 1.5초가 빈틈.</li>
 *   <li><b>괴이한 울음</b>: 24블록 안의 모두에게 5초 불이 붙는다.</li>
 *   <li><b>불새 돌진</b>: 낮게 내려와 상대 쪽으로 활공하며 지나간 자리에 불길을 남긴다 (부딪히면 12 + 불).</li>
 *   <li><b>불기둥</b>: 상대 발밑(체력 절반 아래면 둘레 두 곳 더)에 1초 예고 뒤 불기둥이 솟는다 (12 + 불 + 높이 띄움).</li>
 *   <li>체력 절반 아래: 기술 간격이 짧아지고 불씨가 늘어난다.</li>
 *   <li>불 면역. <b>물에 약하다</b>: 물·비에 닿으면 1초마다 2씩 다치고, 비 속에선 불 날개바람을 못 쓴다.</li>
 * </ul>
 */
public class BifangEntity extends Monster implements MidbossLair.Bound, com.example.animalfolklore.entity.BossPart.Host {
    // ---------------------------------------------------------------- 거인 몸 (모델 모양대로 부위 판정)
    private final com.example.animalfolklore.entity.@org.jspecify.annotations.Nullable GiantBody giant = com.example.animalfolklore.entity.GiantBody.create(this, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()).getPath());

    {
        if (this.giant != null) {
            this.setId(ENTITY_COUNTER.getAndAdd(this.giant.parts.length + 1) + 1);
            this.refreshDimensions();
        }
    }

    @Override
    public boolean isMultipartEntity() {
        return this.giant != null;
    }

    @Override
    public net.neoforged.neoforge.entity.PartEntity<?> @org.jspecify.annotations.Nullable [] getParts() {
        return this.giant != null ? this.giant.parts : null;
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (this.giant != null) this.giant.setIds(id);
    }

    @Override
    public boolean hurtFromPart(ServerLevel level, com.example.animalfolklore.entity.BossPart part, net.minecraft.world.damagesource.DamageSource source, float amount) {
        return this.hurtServer(level, source, amount);
    }

    @Override
    protected net.minecraft.world.entity.EntityDimensions getDefaultDimensions(net.minecraft.world.entity.Pose pose) {
        return com.example.animalfolklore.entity.GiantBody.bodyDimensions(super.getDefaultDimensions(pose), this.getScale());
    }

    @Override
    protected net.minecraft.world.phys.AABB getAttackBoundingBox(double reach) {
        return com.example.animalfolklore.entity.GiantBody.attackBox(super.getAttackBoundingBox(reach), this.getScale(), this.getType().getWidth());
    }

    /** 몸이 커진 만큼 기술 거리를 늘리는 배수. */
    private double reach() {
        return Math.max(1.0, this.getScale() * 0.9);
    }

    public static final int PERCH = 0, CIRCLE = 1, EMBERS = 2, BREATH = 3, DIVE = 4, LANDED = 5, CRY = 6, CLIMB = 7, SIT = 8, WAKE = 9, GLIDE = 10, PILLAR = 11;
    // 기본 공격 18: 약패턴 = 9, 외발 내려찍기 = 큰 패턴 ×1.5
    private static final float PATCH_DAMAGE = 9.0f, BREATH_DAMAGE = 9.0f, STOMP_DAMAGE = 27.0f, WEAK_FIRE = 9.0f;
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(18, 6);
    private final com.example.animalfolklore.arena.ArenaDevices devices = new com.example.animalfolklore.arena.ArenaDevices();
    /** 발악: 화재 징조 — 불새의 대화재 (체력 40%, 7초, 전멸형). 물 칸에 서거나 화염 저항이면 무사 */
    private final com.example.animalfolklore.combat.Desperation desperation = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.bifang.0", 0.4f, 7, com.example.animalfolklore.combat.Desperation.Kind.WIPE, 40)
            .devices(this.devices, com.example.animalfolklore.arena.GimmickPadBlock.Kind.WATER)
            .safe(com.example.animalfolklore.combat.Desperation.inWater().or(com.example.animalfolklore.combat.Desperation.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE)))
            .onTick((l, b, left, total) -> {
                b.setDeltaMovement(0, left > total - 30 ? 0.3 : 0, 0);
                if (left % 3 == 0) l.sendParticles(ParticleTypes.FLAME, b.getX(), b.getY() - 10, b.getZ(), 60, 18, 1, 18, 0.02);
            })
            .onEnd((l, b, left, total) -> l.sendParticles(ParticleTypes.FLAME, b.getX(), b.getY() - 10, b.getZ(), 600, 20, 2, 20, 0.1));
    private static final double BREATH_RANGE = 18.0, STOMP_RADIUS = 8.0, WAKE_RANGE = 22.0;
    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(BifangEntity.class, EntityDataSerializers.INT);

    private record Ember(Vec3 pos, Vec3 vel) {}
    private record Patch(Vec3 pos, int life) {}

    private final MidbossBar bossBar = new MidbossBar(this, BossEvent.BossBarColor.RED);
    private final List<Ember> embers = new ArrayList<>();
    private final List<Patch> patches = new ArrayList<>();
    private @Nullable BlockPos lair;
    private int stateTicks;
    private int circleTime = 60;
    private int cryCooldown = 200;
    private int aloneTicks;
    private float orbitAngle;
    private boolean diveHit;
    private Vec3 glideDir = Vec3.ZERO;
    private final List<Vec3> pillars = new ArrayList<>();
    private @Nullable Vec3 wanderTo;
    private @Nullable Vec3 seat;
    private float seatYaw;
    private int idleTicks;

    public BifangEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 200;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 560.0)
                .add(Attributes.ARMOR, 12.0)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FLYING_SPEED, 0.6)
                .add(Attributes.ATTACK_DAMAGE, 18.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.SCALE, 1.05);   // 온몸이 보이는 크기 (2026-12-24, 예전 2.1)
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, PERCH);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    public int getState() {
        return this.entityData.get(DATA_STATE);
    }

    private int clientStateAge;

    /** 지금 상태가 된 뒤 지난 틱 (클라이언트 그리기용). */
    public int getStateAge() {
        return this.level().isClientSide() ? this.clientStateAge : this.stateTicks;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_STATE.equals(key)) this.clientStateAge = 0;
    }

    private void setState(int state) {
        this.entityData.set(DATA_STATE, state);
        this.stateTicks = 0;
    }

    public boolean isPhaseTwo() {
        return this.getHealth() <= this.getMaxHealth() * 0.5f;
    }

    @Override
    public @Nullable BlockPos lair() {
        return this.lair;
    }

    @Override
    public void setLair(@Nullable BlockPos lair) {
        this.lair = lair;
    }

    @Override
    public void setSeat(Vec3 seat, float yaw) {
        this.seat = seat;
        this.seatYaw = yaw;
        this.setState(SIT);
        this.setNoGravity(true);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return this.lair == null && super.removeWhenFarAway(distance);
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    // ------------------------------------------------------------------ 피해

    private DamageSource fire(ServerLevel level) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(MidbossRegistry.BIFANG_FIRE), this);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypes.FALL) || source.is(MidbossRegistry.BIFANG_FIRE)) {
            return false;
        }
        if (this.getState() == SIT && source.getEntity() instanceof LivingEntity) {
            this.setState(WAKE);
        }
        return super.hurtServer(level, source, amount);
    }

    // ------------------------------------------------------------------ 행동

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.tickEmbers(level);
        this.tickPatches(level);
        if (this.cryCooldown > 0) this.cryCooldown--;
        // 물에 약하다
        if (this.tickCount % 20 == 0 && this.isInWaterOrRain()) {
            this.hurtServer(level, this.damageSources().drown(), 2.0f);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY(0.6), this.getZ(), 6, 0.4, 0.4, 0.4, 0.02);
        }
        LivingEntity target = this.getTarget();
        boolean fighting = target != null && target.isAlive() && this.distanceToSqr(target) < 64 * 64 * this.reach() * this.reach()
                && !(target instanceof Player p && (p.isCreative() || p.isSpectator()));
        this.bossBar.tick(level, this, fighting && this.getState() != SIT);
        if (this.lair != null) this.devices.tick(level, this, level.getBlockState(this.lair).is(com.example.animalfolklore.registry.ModBlocks.VERMILION_ALTAR.get()) ? com.example.animalfolklore.arena.ArenaDevices.Layout.VOLCANO : level.getBlockState(this.lair.offset(9, -1, 3)).isAir() ? com.example.animalfolklore.arena.ArenaDevices.Layout.NEST_OLD : com.example.animalfolklore.arena.ArenaDevices.Layout.NEST, this.lair);
        this.tickAlone(level);
        // 제단을 감싸고 앉아 기다린다
        if (this.getState() == SIT) {
            this.setNoGravity(true);
            this.setDeltaMovement(Vec3.ZERO);
            if (this.seat != null && this.position().distanceToSqr(this.seat) > 0.01) {
                this.setPos(this.seat.x, this.seat.y, this.seat.z);
            }
            this.setYRot(this.seatYaw);
            this.setYBodyRot(this.seatYaw);
            this.setYHeadRot(this.seatYaw);
            if (fighting && this.distanceTo(target) < WAKE_RANGE) this.setState(WAKE);
            return;
        }
        if (this.getState() == WAKE) {
            this.stateTicks++;
            this.setNoGravity(true);
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5).add(0, 0.02, 0));
            if (target != null) this.faceTowards(target.position());
            if (this.stateTicks == 8) {
                // 날개를 활짝 펼치며 불을 뿜어 올린다
                this.playSound(ModSounds.VERMILION_ROAR.get(), 4.0f, 1.5f);
                this.playSound(SoundEvents.FIRECHARGE_USE, 3.0f, 0.5f);
                for (int i = 0; i < 60; i++) {
                    double a = i / 60.0 * Math.PI * 2.0;
                    level.sendParticles(ParticleTypes.FLAME, this.getX() + Math.cos(a) * 6.0, this.getY(0.5), this.getZ() + Math.sin(a) * 6.0,
                            2, 0.1, 0.4, 0.1, 0.05);
                }
                level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY(0.5), this.getZ(), 20, 2.0, 1.0, 2.0, 0.0);
            }
            if (this.stateTicks >= 30) this.setState(CLIMB);
            return;
        }
        if (!fighting) {
            this.setTarget(null);
            if (this.seat != null) {
                // 싸울 상대가 없으면 제단으로 돌아가 다시 앉는다
                this.idleTicks++;
                this.setNoGravity(true);
                if (this.idleTicks > 100) {
                    if (this.position().distanceTo(this.seat) < 1.2) {
                        this.heal(this.getMaxHealth() * 0.25f);
                        this.setState(SIT);
                    } else {
                        this.flyTowards(this.seat, 0.5);
                        this.faceTowards(this.seat);
                    }
                } else {
                    this.setDeltaMovement(this.getDeltaMovement().scale(0.8));
                }
                return;
            }
            if (this.getState() != PERCH) this.setState(PERCH);
            this.tickPerch(level);
            return;
        }
        this.idleTicks = 0;
        if (this.desperation.tick(level, this)) {
            this.setNoGravity(true);
            return;
        }
        this.setNoGravity(this.getState() != LANDED);
        if (this.getState() == PERCH) {
            this.setState(CLIMB);
            this.playSound(ModSounds.VERMILION_AMBIENT.get(), 2.0f, 1.6f);
        }
        this.stateTicks++;
        switch (this.getState()) {
            case CIRCLE -> {
                this.orbitAngle += 0.045f;
                Vec3 orbit = com.example.animalfolklore.combat.Patterns.flyBase(this, target).add(Mth.cos(this.orbitAngle) * 16.0, 11.0, Mth.sin(this.orbitAngle) * 16.0);
                this.flyTowards(orbit, 0.5);
                this.faceTowards(this.position().add(this.getDeltaMovement()));
                if (this.stateTicks >= this.circleTime && this.hasLineOfSight(target)) {
                    this.pickSkill(level, target);
                }
            }
            case EMBERS -> {
                this.setDeltaMovement(this.getDeltaMovement().scale(0.7));
                this.faceTowards(target.position());
                if (this.stateTicks % 5 == 0) this.playSound(SoundEvents.PHANTOM_FLAP, 1.5f, 0.8f);
                if (this.stateTicks == 14) this.scatterEmbers(level, target);
                if (this.stateTicks >= 26) this.backToCircle();
            }
            case BREATH -> {
                this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
                this.faceTowards(target.position());
                if (this.stateTicks == 1) Cue.cone(level, this, target.getY(), BREATH_RANGE, 28.0, 17, 40, Cue.FIRE);
                if (this.stateTicks >= 18 && this.stateTicks % 4 == 0) this.breathe(level, target);
                if (this.stateTicks >= 58) this.backToCircle();
            }
            case DIVE -> {
                Vec3 aim = target.position().subtract(this.position());
                if (this.stateTicks == 1) {
                    Cue.circle(level, target, STOMP_RADIUS, 9, Cue.FIRE);
                    Cue.warn(level, this, true);
                }
                if (this.stateTicks == 10) Cue.circle(level, this, target.position(), STOMP_RADIUS, (int) Mth.clamp(aim.length() / 1.1, 6, 28), Cue.DANGER);
                Vec3 want = aim.normalize().scale(1.1);
                Vec3 cur = this.getDeltaMovement();
                this.setDeltaMovement(this.stateTicks < 10 ? cur.add(want.subtract(cur).scale(0.35)) : cur);
                this.faceTowards(this.position().add(this.getDeltaMovement()));
                if (!this.diveHit && this.getBoundingBox().inflate(0.6 * this.reach()).intersects(target.getBoundingBox())) {
                    this.diveHit = true;
                    target.hurtServer(level, this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE));
                }
                if (this.onGround() || this.verticalCollision || this.stateTicks > 40) {
                    this.stomp(level);
                    this.setState(LANDED);
                }
            }
            case LANDED -> {
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.0, 1.0, 0.0));
                this.faceTowards(target.position());
                if (this.stateTicks >= 30) this.setState(CLIMB);
            }
            case CRY -> {
                this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
                if (this.stateTicks == 8) this.cry(level);
                if (this.stateTicks >= 24) this.backToCircle();
            }
            case GLIDE -> {
                if (this.stateTicks == 1) Cue.line(level, this, target.position().subtract(this.glideDir.scale(14.0)), this.glideDir, 30.0, this.getBbWidth() + 1.6 * this.reach(), 14, Cue.FIRE);
                if (this.stateTicks < 12) {   // 낮게 내려온다
                    this.flyTowards(target.position().subtract(this.glideDir.scale(14.0)).add(0, 2.0, 0), 0.7);
                    this.faceTowards(target.position());
                } else {
                    this.setDeltaMovement(this.glideDir.x * 0.95, (target.getY() + 1.5 - this.getY()) * 0.2, this.glideDir.z * 0.95);
                    this.faceTowards(this.position().add(this.glideDir));
                    if (this.stateTicks % 2 == 0) {
                        int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(this.getX()), Mth.floor(this.getZ()));
                        if (this.getY() - ground < 8) this.patches.add(new Patch(new Vec3(this.getX(), ground, this.getZ()), this.isPhaseTwo() ? 120 : 80));
                    }
                    level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY(0.5), this.getZ(), 8, 1.5, 0.5, 1.5, 0.02);
                    if (!this.diveHit && this.getBoundingBox().inflate(0.8 * this.reach()).intersects(target.getBoundingBox())) {
                        this.diveHit = true;
                        if (target.hurtServer(level, this.fire(level), WEAK_FIRE)) target.igniteForSeconds(4.0f);
                    }
                }
                if (this.stateTicks >= 44 || (this.stateTicks > 12 && this.horizontalCollision)) this.setState(CLIMB);
            }
            case PILLAR -> {
                this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
                this.faceTowards(target.position());
                if (this.stateTicks == 1) {
                    this.pillars.clear();
                    this.pillars.add(target.position());
                    if (this.isPhaseTwo()) {
                        for (int i = 0; i < 2; i++) {
                            double a = this.random.nextDouble() * Math.PI * 2;
                            this.pillars.add(target.position().add(Math.cos(a) * 3.5, 0, Math.sin(a) * 3.5));
                        }
                    }
                    this.playSound(SoundEvents.BLAZE_AMBIENT, 2.0f, 0.5f);
                    for (Vec3 p : this.pillars) Cue.circle(level, this, p, 1.8, 19, Cue.FIRE);
                }
                if (this.stateTicks < 20 && this.stateTicks % 3 == 0) {
                    for (Vec3 p : this.pillars) level.sendParticles(ParticleTypes.SMALL_FLAME, p.x, p.y + 0.1, p.z, 10, 1.0, 0.05, 1.0, 0.01);
                }
                if (this.stateTicks == 20) {
                    for (Vec3 p : this.pillars) {
                        for (int h = 0; h < 8; h++) level.sendParticles(ParticleTypes.FLAME, p.x, p.y + h, p.z, 12, 0.5, 0.4, 0.5, 0.05);
                        level.sendParticles(ParticleTypes.LAVA, p.x, p.y + 1, p.z, 6, 0.4, 0.4, 0.4, 0.0);
                        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(p.x - 1.5, p.y - 0.5, p.z - 1.5, p.x + 1.5, p.y + 6, p.z + 1.5), e -> e != this && e.isAlive())) {
                            if (e.hurtServer(level, this.fire(level), WEAK_FIRE)) {
                                e.igniteForSeconds(4.0f);
                                e.setDeltaMovement(e.getDeltaMovement().add(0, 0.9, 0));
                                e.hurtMarked = true;
                            }
                        }
                    }
                    this.playSound(SoundEvents.FIRECHARGE_USE, 3.0f, 0.6f);
                }
                if (this.stateTicks >= 32) this.backToCircle();
            }
            case CLIMB -> {
                Vec3 up = com.example.animalfolklore.combat.Patterns.climbTo(this, target, this.position().add(0, 8.0, 0), 11.0);
                this.flyTowards(up, 0.5);
                if (this.stateTicks >= 20) this.backToCircle();
            }
            default -> this.backToCircle();
        }
    }

    private void pickSkill(ServerLevel level, LivingEntity target) {
        this.diveHit = false;
        if (this.cryCooldown <= 0) {
            this.setState(CRY);
            this.cryCooldown = this.isPhaseTwo() ? 360 : 520;
            return;
        }
        float r = this.random.nextFloat();
        this.bigGate.weakUsed();
        boolean rain = this.isInWaterOrRain();
        if (r < 0.25f) {
            this.setState(EMBERS);
        } else if (r < 0.45f && !rain) {
            this.setState(BREATH);
            this.playSound(SoundEvents.BLAZE_SHOOT, 2.0f, 0.5f);
        } else if (r < 0.63f) {
            Vec3 to = target.position().subtract(this.position()).multiply(1, 0, 1);
            this.glideDir = to.lengthSqr() < 1.0e-4 ? new Vec3(1, 0, 0) : to.normalize();
            this.setState(GLIDE);
            this.playSound(SoundEvents.PHANTOM_SWOOP, 2.0f, 0.6f);
        } else if (r < 0.8f || !this.bigGate.ready(this.tickCount)) {
            this.setState(PILLAR);
        } else {   // 외발 내려찍기 (큰 패턴)
            this.bigGate.bigUsed(this.tickCount);
            this.setState(DIVE);
            this.playSound(SoundEvents.PHANTOM_SWOOP, 2.0f, 0.8f);
        }
    }

    private void backToCircle() {
        this.setState(CIRCLE);
        this.circleTime = (this.isPhaseTwo() ? 25 : 45) + this.random.nextInt(30);
    }

    /** 싸울 상대가 없으면: 자리 둘레의 땅에 한 발로 서 있거나, 천천히 맴돈다. */
    private void tickPerch(ServerLevel level) {
        Vec3 home = this.lair != null ? Vec3.atCenterOf(this.lair).add(0, 0, -30) : null;
        if (this.onGround() && (home == null || this.position().distanceToSqr(home.x, this.getY(), home.z) < 32 * 32)) {
            this.setNoGravity(false);
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.5, 1.0, 0.5));
            return;
        }
        this.setNoGravity(true);
        if (this.wanderTo == null || this.position().distanceToSqr(this.wanderTo) < 4.0 || this.tickCount % 200 == 0) {
            double cx = home != null ? home.x : this.getX(), cz = home != null ? home.z : this.getZ();
            double x = cx + (this.random.nextDouble() - 0.5) * 20.0;
            double z = cz + (this.random.nextDouble() - 0.5) * 20.0;
            int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
            this.wanderTo = new Vec3(x, ground + 0.2, z);   // 내려앉을 곳
        }
        this.flyTowards(this.wanderTo, 0.25);
        this.faceTowards(this.position().add(this.getDeltaMovement()));
    }

    /** 자리에서 부른 필방은 1분 동안 아무도 없으면 날아가 버린다. */
    private void tickAlone(ServerLevel level) {
        if (this.lair == null) return;
        boolean anyone = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 64.0,
                e -> e instanceof Player p && !p.isCreative() && !p.isSpectator()) != null;
        this.aloneTicks = anyone ? 0 : this.aloneTicks + 1;
        if (this.aloneTicks > MidbossLair.ALONE_LIMIT) {
            level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY(0.5), this.getZ(), 60, 1.0, 1.0, 1.0, 0.1);
            this.bossBar.clear();
            this.discard();
        }
    }

    // ------------------------------------------------------------------ 기술

    private void scatterEmbers(ServerLevel level, LivingEntity target) {
        int n = this.isPhaseTwo() ? 14 : 9;
        Vec3 from = this.position().add(0, this.getBbHeight() * 0.5, 0);
        for (int i = 0; i < n; i++) {
            // 절반은 상대 쪽으로, 절반은 둘레로
            Vec3 aim = i % 2 == 0
                    ? target.position().add((this.random.nextDouble() - 0.5) * 6.0, 0, (this.random.nextDouble() - 0.5) * 6.0)
                    : this.position().add((this.random.nextDouble() - 0.5) * 22.0, -8.0, (this.random.nextDouble() - 0.5) * 22.0);
            Vec3 d = aim.subtract(from);
            double t = 18.0;   // 약 18틱 뒤 닿게
            Vec3 vel = new Vec3(d.x / t, d.y / t + 0.04 * t / 2.0, d.z / t);
            this.embers.add(new Ember(from, vel));
        }
        this.playSound(SoundEvents.FIRECHARGE_USE, 2.0f, 0.6f);
    }

    private void tickEmbers(ServerLevel level) {
        if (this.embers.isEmpty()) return;
        List<Ember> next = new ArrayList<>();
        for (Ember e : this.embers) {
            Vec3 to = e.pos.add(e.vel);
            HitResult hit = level.clip(new ClipContext(e.pos, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
            if (hit.getType() != HitResult.Type.MISS || to.y < level.getMinY()) {
                Vec3 at = hit.getLocation();
                if (!level.getFluidState(BlockPos.containing(at)).isEmpty()) {
                    level.sendParticles(ParticleTypes.SMOKE, at.x, at.y + 0.2, at.z, 6, 0.3, 0.1, 0.3, 0.02);
                } else {
                    this.patches.add(new Patch(at, this.isPhaseTwo() ? 140 : 100));
                    level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.1, at.z, 3, 0.2, 0.0, 0.2, 0.0);
                }
                continue;
            }
            level.sendParticles(ParticleTypes.FLAME, to.x, to.y, to.z, 2, 0.05, 0.05, 0.05, 0.01);
            next.add(new Ember(to, e.vel.add(0, -0.04, 0)));
        }
        this.embers.clear();
        this.embers.addAll(next);
    }

    private void tickPatches(ServerLevel level) {
        if (this.patches.isEmpty()) return;
        boolean hitTick = this.tickCount % 10 == 0;
        DamageSource src = hitTick ? this.fire(level) : null;
        List<Patch> next = new ArrayList<>();
        for (Patch p : this.patches) {
            if (this.tickCount % 3 == 0) {
                level.sendParticles(ParticleTypes.FLAME, p.pos.x, p.pos.y + 0.1, p.pos.z, 3, 0.7, 0.05, 0.7, 0.01);
            }
            if (hitTick) {
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(p.pos, p.pos).inflate(1.6, 1.2, 1.6),
                        e -> e != this && e.isAlive() && !(e instanceof BifangEntity))) {
                    if (e.hurtServer(level, src, PATCH_DAMAGE)) e.igniteForSeconds(3.0f);
                }
            }
            if (p.life > 1) next.add(new Patch(p.pos, p.life - 1));
        }
        this.patches.clear();
        this.patches.addAll(next);
    }

    /** 앞쪽 원뿔로 불바람. */
    private void breathe(ServerLevel level, LivingEntity target) {
        Vec3 from = this.position().add(0, this.getBbHeight() * 0.55, 0);
        Vec3 dir = target.getEyePosition().subtract(from).normalize();
        for (int i = 1; i <= 7; i++) {
            Vec3 p = from.add(dir.scale(i * 2.6));
            double spread = i * 0.25;
            level.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 6, spread, spread, spread, 0.03);
        }
        DamageSource src = this.fire(level);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(BREATH_RANGE),
                e -> e != this && e.isAlive() && !(e instanceof BifangEntity))) {
            Vec3 to = e.position().add(0, e.getBbHeight() * 0.5, 0).subtract(from);
            double d = to.length();
            if (d > BREATH_RANGE || d < 0.5 || to.normalize().dot(dir) < 0.88) continue;
            if (level.clip(new ClipContext(from, e.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) continue;
            if (e.hurtServer(level, src, BREATH_DAMAGE)) e.igniteForSeconds(4.0f);
        }
        if (this.stateTicks % 8 == 0) this.playSound(SoundEvents.BLAZE_BURN, 2.0f, 0.6f);
    }

    /** 한 발로 내려앉으며 불의 고리. */
    private void stomp(ServerLevel level) {
        Cue.impact(level, this, this.position(), STOMP_RADIUS, 1.6f, Cue.FIRE);
        this.setDeltaMovement(0, 0, 0);
        this.setNoGravity(false);
        DamageSource src = this.fire(level);
        for (int i = 0; i < 48; i++) {
            double a = i / 48.0 * Math.PI * 2.0;
            for (double r = 1.5; r <= STOMP_RADIUS; r += 1.5) {
                level.sendParticles(ParticleTypes.FLAME, this.getX() + Math.cos(a) * r, this.getY() + 0.2, this.getZ() + Math.sin(a) * r, 1, 0.05, 0.05, 0.05, 0.02);
            }
        }
        level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.5, this.getZ(), 2, 0.5, 0.2, 0.5, 0.0);
        this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 2.0f, 0.8f);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(STOMP_RADIUS, 2.0, STOMP_RADIUS),
                e -> e != this && e.isAlive() && !(e instanceof BifangEntity))) {
            double d = Math.hypot(e.getX() - this.getX(), e.getZ() - this.getZ());
            if (d > STOMP_RADIUS) continue;
            if (e.hurtServer(level, src, STOMP_DAMAGE * (float) (1.0 - d / STOMP_RADIUS * 0.5))) {
                e.igniteForSeconds(3.0f);
                Vec3 push = new Vec3(e.getX() - this.getX(), 0, e.getZ() - this.getZ()).normalize();
                e.push(push.x * 1.2, 0.5, push.z * 1.2);
                e.hurtMarked = true;
            }
        }
    }

    /** 괴이한 울음: 둘레의 모두에게 불이 붙는다. */
    private void cry(ServerLevel level) {
        this.playSound(ModSounds.VERMILION_AMBIENT.get(), 4.0f, 1.9f);
        this.playSound(SoundEvents.FIRECHARGE_USE, 3.0f, 0.4f);
        level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY(0.8), this.getZ(), 80, 2.0, 1.0, 2.0, 0.15);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(24.0 * this.reach()),
                e -> e != this && e.isAlive() && !(e instanceof BifangEntity) && e.distanceTo(this) < 24.0 * this.reach())) {
            if (e.fireImmune()) continue;
            e.igniteForSeconds(5.0f);
            level.sendParticles(ParticleTypes.FLAME, e.getX(), e.getY(0.5), e.getZ(), 12, 0.3, 0.5, 0.3, 0.05);
            if (e instanceof ServerPlayer sp) {
                sp.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.animalfolklore.bifang.cry"), true);
            }
        }
    }

    // ------------------------------------------------------------------ 이동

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

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.giant != null) this.giant.tick();
        if (this.level().isClientSide()) this.clientStateAge++;
        if (this.level().isClientSide() && this.getState() != SIT && this.random.nextInt(3) == 0) {
            // 불꽃 꼬리와 볏에서 불티
            this.level().addParticle(ParticleTypes.FLAME, this.getRandomX(0.5), this.getY(0.4 + this.random.nextDouble() * 0.5), this.getRandomZ(0.5), 0.0, 0.02, 0.0);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        return false;   // 공격은 기술로만
    }

    // ------------------------------------------------------------------ 저장 · 죽음

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (this.lair != null) output.putLong("Lair", this.lair.asLong());
        if (this.seat != null) {
            output.putBoolean("HasSeat", true);
            output.putDouble("SeatX", this.seat.x);
            output.putDouble("SeatY", this.seat.y);
            output.putDouble("SeatZ", this.seat.z);
            output.putFloat("SeatYaw", this.seatYaw);
        }
        output.putBoolean("Sitting", this.getState() == SIT);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.getLong("Lair").ifPresent(l -> this.lair = BlockPos.of(l));
        if (input.getBooleanOr("HasSeat", false)) {
            this.seat = new Vec3(input.getDoubleOr("SeatX", 0), input.getDoubleOr("SeatY", 0), input.getDoubleOr("SeatZ", 0));
            this.seatYaw = input.getFloatOr("SeatYaw", 0.0f);
        }
        if (input.getBooleanOr("Sitting", false)) this.entityData.set(DATA_STATE, SIT);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        this.bossBar.clear();
        if (this.level() instanceof ServerLevel level) MidbossLair.report(level, this.lair);
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        this.bossBar.clear();
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.remove(player);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.getState() == SIT ? null : ModSounds.VERMILION_AMBIENT.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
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
        return super.getVoicePitch() * 1.25f;
    }
}
