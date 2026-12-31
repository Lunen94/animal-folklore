package com.example.animalfolklore.entity;

import com.example.animalfolklore.combat.Cue;
import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.effect.ParalysisEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 라이주 (뇌수, 일본 설화): 뇌신 라이진이 데리고 다니며 뇌우와 함께 땅에 떨어지는 번개 짐승.
 * 청룡의 하늘섬 아래 승천 연못을 지키는 <b>중간보스</b> (몸집 2.8배: 족제비 때 키 약 1.4블록, 늑대가 되면 약 3블록).
 * <ul>
 *   <li><b>뇌운 부르기</b>: 상대와 그 둘레에 먹구름이 뭉치고 1.25초 뒤 번개가 내리꽂힌다 (12 + 마비).</li>
 * </ul>
 * <ul>
 *   <li>처음엔 작은 <b>족제비</b> 모습 (작은 히트박스, 아주 빠름). 가까우면 물고(6), 틈이 나면</li>
 *   <li><b>번개 박치기</b>: 0.75초 앉아 번개를 두르고 일직선으로 돌진. 맞으면 번개 피해 12 + 마비 한 겹 + 밀침.
 *       벽에 박으면 스스로 2초 기절.</li>
 *   <li>원거리 공격(투사체)을 40% 확률로 뛰어올라 피한다 (기절 중엔 못 피함).</li>
 *   <li>싸움이 10초 이어지면 몸에서 번개가 터지며 <b>늑대</b>로 진화: 최대 체력 1.3배, 체력 절반 회복, 몸이 커진다.</li>
 *   <li><b>번개 꼬리</b> (5초): 상대가 옆·뒤 7블록 안에 있으면 꼬리를 휘둘러 번개 줄기 (10 + 밀침).</li>
 *   <li><b>천둥 발구르기</b> (늑대 모습, 7초): 앞발로 땅을 내리쳐 둘레 6블록 10 + 마비.</li>
 *   <li><b>뇌수 낙하</b> (15초): 하늘로 뛰어올라 사라졌다가, 1초 예고(상대 발밑에 번개 불꽃) 뒤 번개와 함께 그 자리에 떨어진다 (반경 3, 16 + 마비 2겹).</li>
 *   <li>자리 밖에서는 들판·숲의 뇌우 치는 밤에만 드물게 떨어진다 ({@link EliteEncounters}).</li>
 * </ul>
 */
public class RaijuEntity extends Monster implements com.example.animalfolklore.midboss.MidbossLair.Bound {
    public static final ResourceKey<DamageType> CHARGE_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("raiju_charge"));
    private static final Identifier EVOLVED = AnimalFolklore.id("raiju_wolf");

    public static final int PROWL = 0, CHARGING = 1, DASH = 2, RECOVER = 3, STUNNED = 4, WAIT = 5;
    private static final int CHARGE_TICKS = 22, DASH_TICKS = 24, RECOVER_TICKS = 10, STUN_TICKS = 40;
    /** 족제비 때 키 약 1블록, 늑대가 되면 폭 5.2·키 약 5.5블록. */
    public static final double WEASEL_SCALE = 1.7;
    public static final double WOLF_SCALE = 5.2;

    /** 몸이 커진 만큼 기술 거리를 늘리는 배수 (족제비 1, 늑대 1.3). */
    private double reach() {
        return Math.max(1.0, this.getScale() / 4.0);
    }
    private static final double WAKE_RANGE = 12.0;
    // 기본 공격 20: 약패턴 = 10, 번개 박치기 = 큰 패턴 ×1.5
    private static final float BOLT_DAMAGE = 10.0f, WEAK = 10.0f;
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(18, 5);
    private final com.example.animalfolklore.arena.ArenaDevices devices = new com.example.animalfolklore.arena.ArenaDevices();
    /** 발악: 천둥 폭풍 — 뇌운 총공격 (체력 30%, 8초, 반칸형). 구리 피뢰침 3칸 안이면 낙뢰가 그리로 빨려 감.
     *  시작할 때 떨어지던 벼락을 거두고 사람들의 마비·기절을 풀어 준다 (피하러 갈 수 있게, 2026-12-30) */
    private final com.example.animalfolklore.combat.Desperation desperation = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.raiju.0", 0.3f, 8, com.example.animalfolklore.combat.Desperation.Kind.HALF, 32)
            .devices(this.devices, com.example.animalfolklore.arena.GimmickPadBlock.Kind.ROD)
            .safe(com.example.animalfolklore.combat.Desperation.nearNamed("lightning_rod", 3))
            .onStart((l, b, left, total) -> {
                ((RaijuEntity) b).strikes.clear();
                for (Player p : l.getEntitiesOfClass(Player.class, b.getBoundingBox().inflate(48.0))) {
                    p.removeEffect(com.example.animalfolklore.registry.ModEffects.PARALYSIS);
                    p.removeEffect(com.example.animalfolklore.registry.ModEffects.STUN);
                }
            })
            .onTick((l, b, left, total) -> {
                if (left % Math.max(2, left / 8) == 0) l.sendParticles(ParticleTypes.ELECTRIC_SPARK, b.getX(), b.getY() + 10, b.getZ(), 40, 16, 1, 16, 0.2);
                if (left % 5 == 0) l.sendParticles(ParticleTypes.LARGE_SMOKE, b.getX(), b.getY() + 12, b.getZ(), 40, 16, 1, 16, 0.0);
            })
            .onEnd((l, b, left, total) -> {
                for (int i = 0; i < 12; i++) {   // 진짜 번개는 둘만, 나머지는 소리 작은 줄기
                    if (i >= 2) {
                        com.example.animalfolklore.combat.Cue.bolt(l, new Vec3(b.getX() + (b.getRandom().nextDouble() - 0.5) * 50, b.getY(), b.getZ() + (b.getRandom().nextDouble() - 0.5) * 50));
                        continue;
                    }
                    LightningBolt lb = EntityType.LIGHTNING_BOLT.create(l, EntitySpawnReason.TRIGGERED);
                    if (lb == null) continue;
                    lb.snapTo(b.getX() + (b.getRandom().nextDouble() - 0.5) * 50, b.getY(), b.getZ() + (b.getRandom().nextDouble() - 0.5) * 50);
                    lb.setVisualOnly(true);
                    l.addFreshEntity(lb);
                }
            });
    private static final int EVOLVE_AFTER = 200;
    private static final float CHARGE_AMOUNT = 30.0f;
    private static final float DODGE_CHANCE = 0.4f;
    private static final EntityDimensions WOLF_SIZE = EntityDimensions.scalable(1.0f, 1.05f).withEyeHeight(0.85f);

    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(RaijuEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_WOLF = SynchedEntityData.defineId(RaijuEntity.class, EntityDataSerializers.BOOLEAN);

    private int stateTicks;
    private int combatTicks;
    private int dashCooldown = 40;
    private Vec3 dashDir = Vec3.ZERO;
    private record Strike(Vec3 pos, int ticks) {}
    private final java.util.List<Strike> strikes = new java.util.ArrayList<>();
    private int thunderCooldown = 100, aloneTicks;
    private int tailCooldown = 100, stompCooldown = 140, dropCooldown = 240, dropTicks;
    private Vec3 dropAt = Vec3.ZERO;
    private @Nullable BlockPos lair;
    private @Nullable Vec3 seat;
    private float seatYaw;
    private int idleTicks;
    private final com.example.animalfolklore.midboss.MidbossBar bossBar =
            new com.example.animalfolklore.midboss.MidbossBar(this, net.minecraft.world.BossEvent.BossBarColor.YELLOW);

    public RaijuEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 200;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 560.0)
                .add(Attributes.ARMOR, 12.0)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.4)
                .add(Attributes.ATTACK_DAMAGE, 20.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.STEP_HEIGHT, 1.5)
                .add(Attributes.SCALE, WEASEL_SCALE);
    }

    /** 생성기·명령어용 (자연 등장은 EliteEncounters가 맡는다). */
    public static boolean checkSpawnRules(EntityType<RaijuEntity> type, ServerLevelAccessor level, EntitySpawnReason reason,
                                          BlockPos pos, RandomSource random) {
        return Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, PROWL);
        builder.define(DATA_WOLF, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.15, true) {
            @Override
            public boolean canUse() {
                return RaijuEntity.this.getState() == PROWL && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return RaijuEntity.this.getState() == PROWL && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public int getState() {
        return this.entityData.get(DATA_STATE);
    }

    private void setState(int state) {
        this.entityData.set(DATA_STATE, state);
        this.stateTicks = 0;
    }

    /** 진화까지 남은 틱 (서버 전용). */
    public int ticksToEvolve() {
        return Math.max(0, EVOLVE_AFTER - this.combatTicks);
    }

    public boolean isInCombat() {
        return this.combatTicks > 0;
    }

    public boolean isWolf() {
        return this.entityData.get(DATA_WOLF);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_WOLF.equals(key)) {
            this.refreshDimensions();
        }
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return this.isWolf() ? WOLF_SIZE : super.getDefaultDimensions(pose);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        LivingEntity target = this.getTarget();
        boolean fighting = target != null && target.isAlive() && this.distanceToSqr(target) < 40.0 * 40.0 * this.reach() * this.reach();
        this.combatTicks = fighting ? this.combatTicks + 1 : Math.max(0, this.combatTicks - 2);
        this.bossBar.tick(level, this, fighting);
        this.tickStrikes(level);
        if (this.lair != null) {
            boolean anyone = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 64.0,
                    e -> e instanceof Player p && !p.isCreative() && !p.isSpectator()) != null;
            this.aloneTicks = anyone ? 0 : this.aloneTicks + 1;
            if (this.aloneTicks > com.example.animalfolklore.midboss.MidbossLair.ALONE_LIMIT) {
                this.vanish(level);
                return;
            }
        }
        // 하늘섬 입구에서 웅크려 기다린다
        if (this.getState() == WAIT) {
            this.getNavigation().stop();
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.0, 1.0, 0.0));
            if (this.seat != null) {
                this.setYRot(this.seatYaw);
                this.setYBodyRot(this.seatYaw);
            }
            if (fighting && this.distanceTo(target) < WAKE_RANGE) this.wake(level);
            return;
        }
        if (this.seat != null) {
            this.idleTicks = fighting ? 0 : this.idleTicks + 1;
            if (this.idleTicks > 100 && this.getState() == PROWL) {
                // 싸울 상대가 없으면 입구로 돌아가 다시 기다린다
                if (this.position().distanceTo(this.seat) < 1.5) {
                    this.snapTo(this.seat.x, this.seat.y, this.seat.z, this.seatYaw, 0.0f);
                    this.setState(WAIT);
                    this.heal(this.getMaxHealth() * 0.25f);
                    return;
                }
                if (this.tickCount % 20 == 0) this.getNavigation().moveTo(this.seat.x, this.seat.y, this.seat.z, 0.8);
            }
        }
        if (this.dropTicks == 0 && (this.isInvisible() || this.isNoGravity())) {   // 낙하 도중 저장·불러오기 된 경우
            this.setInvisible(false);
            this.setNoGravity(false);
        }
        if (this.dropTicks > 0) {   // 뇌수 낙하 중
            this.tickDrop(level);
            return;
        }
        if (Cue.busy(this)) return;   // 발구르기·꼬리를 준비하는 중
        if (this.tailCooldown > 0) this.tailCooldown--;
        if (this.stompCooldown > 0) this.stompCooldown--;
        if (this.dropCooldown > 0) this.dropCooldown--;
        if (fighting && this.getState() == PROWL) {
            double d = this.distanceTo(target);
            if (this.dropCooldown == 0 && d > 5.0 && d < 24.0) {
                this.dropCooldown = (this.isWolf() ? 240 : 300) + this.random.nextInt(60);
                this.startDrop(level, target);
                return;
            }
            if (this.isWolf() && this.stompCooldown == 0 && d < 6.0) {
                this.stompCooldown = 140 + this.random.nextInt(40);
                Cue.circle(level, this, 6.0 * this.reach(), 16, Cue.WIND);
                Cue.warn(level, this, false);
                Cue.after(level, this, 16, true, () -> this.stomp(level));
                return;
            }
            if (this.tailCooldown == 0 && d < 7.0) {
                Vec3 fwd = Vec3.directionFromRotation(0.0f, this.getYRot());
                Vec3 to = target.position().subtract(this.position()).multiply(1, 0, 1).normalize();
                if (fwd.dot(to) < 0.3) {   // 옆이나 뒤
                    this.tailCooldown = 100 + this.random.nextInt(30);
                    Cue.cone(level, this, this.position(), fwd.scale(-1.0), 7.0, 107.0, 14, Cue.WIND);
                    Cue.pose(this, com.example.animalfolklore.combat.BossPosePayload.SPIN, 14);
                    Cue.after(level, this, 14, true, () -> this.tailLash(level, fwd));
                    this.bigGate.weakUsed();
                    return;
                }
            }
        }
        if (this.thunderCooldown > 0) this.thunderCooldown--;
        if (fighting && this.thunderCooldown == 0 && this.getState() != STUNNED && this.hasLineOfSight(target)) {
            this.callThunder(level, target);
            this.bigGate.weakUsed();
            this.thunderCooldown = (this.isWolf() ? 200 : 260) + this.random.nextInt(60);
        }
        if (!this.isWolf() && this.combatTicks >= EVOLVE_AFTER) {
            this.evolve(level);
        }
        if (this.dashCooldown > 0) {
            this.dashCooldown--;
        }
        if (this.lair != null) this.devices.tick(level, this, level.getBlockState(this.lair).is(com.example.animalfolklore.registry.ModBlocks.AZURE_DRAGON_ALTAR.get()) ? com.example.animalfolklore.arena.ArenaDevices.Layout.PLATEAU
                : level.getBlockState(this.lair).is(com.example.animalfolklore.registry.ModBlocks.MIDBOSS_NEST.get()) ? (level.getBlockState(this.lair.offset(11, 6, 8)).is(net.minecraft.world.level.block.Blocks.LIGHTNING_ROD) || level.getBlockState(this.lair.offset(-11, 6, -8)).is(net.minecraft.world.level.block.Blocks.LIGHTNING_ROD)
                        ? com.example.animalfolklore.arena.ArenaDevices.Layout.SHRINE_OLD : com.example.animalfolklore.arena.ArenaDevices.Layout.SHRINE) : null, this.lair);
        if (!fighting && this.desperation.active()) this.desperation.cancel(level, this);   // 상대가 사라졌다: 잠깐 세운 피뢰침을 거둔다
        if (fighting && this.desperation.tick(level, this)) return;
        this.stateTicks++;
        switch (this.getState()) {
            case PROWL -> {
                if (fighting && this.dashCooldown == 0 && this.hasLineOfSight(target) && this.bigGate.ready(this.tickCount)) {
                    double d = this.distanceTo(target);
                    if (d > 5.0 && d < 22.0) {
                        this.getNavigation().stop();
                        this.setState(CHARGING);
                        Cue.line(level, this, this.getY(), (this.isWolf() ? 1.1 : 0.95) * DASH_TICKS, this.getBbWidth() + 0.8 * this.reach(), CHARGE_TICKS, 0, Cue.WIND);
                        Cue.warn(level, this, true);
                        this.bigGate.bigUsed(this.tickCount);
                        this.playSound(SoundEvents.FOX_AGGRO, 1.0f, this.isWolf() ? 0.7f : 1.3f);
                    }
                }
            }
            case CHARGING -> {
                this.getNavigation().stop();
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.0, 1.0, 0.0));
                if (target != null) {
                    this.getLookControl().setLookAt(target, 60.0f, 60.0f);
                    this.faceTowards(target.position());
                }
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(0.5), this.getZ(), 4,
                        this.getBbWidth() * 0.6, this.getBbHeight() * 0.4, this.getBbWidth() * 0.6, 0.1);
                if (this.stateTicks >= CHARGE_TICKS) {
                    Vec3 to = target != null ? target.position().subtract(this.position()) : Vec3.directionFromRotation(0.0f, this.getYRot());
                    this.dashDir = new Vec3(to.x, 0.0, to.z).normalize();
                    this.setState(DASH);
                    this.playSound(SoundEvents.LIGHTNING_BOLT_IMPACT, 0.8f, 1.7f);
                }
            }
            case DASH -> this.tickDash(level);
            case RECOVER -> {
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.5, 1.0, 0.5));
                if (this.stateTicks >= RECOVER_TICKS) {
                    this.dashCooldown = 50 + this.random.nextInt(40);
                    this.setState(PROWL);
                }
            }
            case STUNNED -> {
                this.getNavigation().stop();
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.0, 1.0, 0.0));
                if (this.stateTicks % 5 == 0) {
                    level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(1.0) + 0.3, this.getZ(), 3, 0.25, 0.05, 0.25, 0.0);
                }
                if (this.stateTicks >= STUN_TICKS) {
                    this.dashCooldown = 40;
                    this.setState(PROWL);
                }
            }
            default -> this.setState(PROWL);
        }
    }

    private void tickDash(ServerLevel level) {
        double speed = this.isWolf() ? 1.1 : 0.95;
        this.setDeltaMovement(this.dashDir.x * speed, this.getDeltaMovement().y, this.dashDir.z * speed);
        this.faceTowards(this.position().add(this.dashDir));
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(0.5), this.getZ(), 3, 0.2, 0.2, 0.2, 0.05);
        AABB box = this.getBoundingBox().inflate(0.4 * this.reach());
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != this && e.isAlive() && !(e instanceof RaijuEntity))) {
            DamageSource charge = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(CHARGE_DAMAGE), this);
            if (hit.hurtServer(level, charge, CHARGE_AMOUNT)) {
                ParalysisEffect.addStack(level, hit);
                hit.knockback(1.2, -this.dashDir.x, -this.dashDir.z);
                this.playSound(SoundEvents.LIGHTNING_BOLT_IMPACT, 0.6f, 1.4f);
            }
            this.setState(RECOVER);
            return;
        }
        if (this.stateTicks > 2 && this.horizontalCollision) {
            // 벽에 머리를 박았다
            this.setState(STUNNED);
            this.playSound(SoundEvents.ANVIL_LAND, 0.4f, 1.6f);
            level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(0.8), this.getZ(), 12, 0.3, 0.3, 0.3, 0.2);
            return;
        }
        if (this.stateTicks >= DASH_TICKS) {
            this.setState(RECOVER);
        }
    }

    private DamageSource bolt(ServerLevel level) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(CHARGE_DAMAGE), this);
    }

    /** 번개 꼬리: 옆·뒤 7블록 부채꼴에 번개 줄기. */
    private void tailLash(ServerLevel level, Vec3 fwd) {
        this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0f, 1.4f);
        for (int i = 0; i < 24; i++) {
            double a = Math.atan2(fwd.z, fwd.x) + Math.PI * 0.35 + i / 23.0 * Math.PI * 1.3;
            for (double r = 1.5; r <= 7.0; r += 1.1) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX() + Math.cos(a) * r, this.getY(0.4), this.getZ() + Math.sin(a) * r, 1, 0.05, 0.05, 0.05, 0.0);
            }
        }
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(7.0 * this.reach()), e -> e != this && e.isAlive() && !(e instanceof RaijuEntity))) {
            Vec3 to = hit.position().subtract(this.position()).multiply(1, 0, 1);
            if (to.length() > 7.0 || fwd.dot(to.normalize()) >= 0.3) continue;
            if (hit.hurtServer(level, this.bolt(level), WEAK)) hit.knockback(1.5, this.getX() - hit.getX(), this.getZ() - hit.getZ());
        }
    }

    /** 천둥 발구르기 (늑대): 둘레 6블록 10 + 마비. */
    private void stomp(ServerLevel level) {
        this.playSound(SoundEvents.LIGHTNING_BOLT_IMPACT, 1.2f, 0.7f);
        Cue.impact(level, this, this.position(), 6.0 * this.reach(), 1.2f, Cue.WIND);
        for (int i = 0; i < 40; i++) {
            double a = i / 40.0 * Math.PI * 2.0;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX() + Math.cos(a) * 5.0, this.getY() + 0.2, this.getZ() + Math.sin(a) * 5.0, 2, 0.2, 0.1, 0.2, 0.05);
        }
        level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.3, this.getZ(), 1, 0, 0, 0, 0);
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(6.0 * this.reach()), e -> e != this && e.isAlive() && !(e instanceof RaijuEntity))) {
            if (hit.distanceTo(this) < 6.0 * this.reach() && hit.hurtServer(level, this.bolt(level), WEAK)) ParalysisEffect.addStack(level, hit);
        }
    }

    /** 뇌수 낙하: 뛰어올라 사라짐 → 상대 발밑 1초 예고 → 번개와 함께 떨어짐. */
    private void startDrop(ServerLevel level, LivingEntity target) {
        this.getNavigation().stop();
        this.dropAt = target.position();
        this.dropTicks = 30;
        this.setState(PROWL);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(0.5), this.getZ(), 40, 0.6, 0.6, 0.6, 0.3);
        this.playSound(SoundEvents.LIGHTNING_BOLT_IMPACT, 1.0f, 1.8f);
        this.setDeltaMovement(0, 1.6, 0);
        this.hurtMarked = true;
    }

    private void tickDrop(ServerLevel level) {
        this.dropTicks--;
        this.getNavigation().stop();
        if (this.dropTicks > 20) return;   // 솟구치는 중
        if (this.dropTicks == 20) {
            this.setNoGravity(true);
            this.setInvisible(true);
            this.setDeltaMovement(Vec3.ZERO);
            LivingEntity t = this.getTarget();
            if (t != null) this.dropAt = t.position();   // 마지막으로 상대 자리를 노린다
            Cue.circle(level, this, this.dropAt, 3.5 * this.reach(), 20, Cue.WIND);
        }
        if (this.dropTicks % 3 == 0) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.dropAt.x, this.dropAt.y + 0.1, this.dropAt.z, 12, 1.5, 0.05, 1.5, 0.02);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, this.dropAt.x, this.dropAt.y + 8.0, this.dropAt.z, 6, 1.0, 0.3, 1.0, 0.0);
        }
        if (this.dropTicks > 0) return;
        this.setNoGravity(false);
        this.setInvisible(false);
        this.teleportTo(this.dropAt.x, this.dropAt.y, this.dropAt.z);
        Cue.bolt(level, this.dropAt);
        Cue.impact(level, this, this.dropAt, 3.5 * this.reach(), 1.4f, Cue.WIND);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.dropAt.x, this.dropAt.y, this.dropAt.z, 1, 0, 0, 0, 0);
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.0 * this.reach()), e -> e != this && e.isAlive() && !(e instanceof RaijuEntity))) {
            if (hit.distanceTo(this) < 3.5 * this.reach() && hit.hurtServer(level, this.bolt(level), WEAK)) {
                ParalysisEffect.addStack(level, hit);
                ParalysisEffect.addStack(level, hit);
            }
        }
        this.dashCooldown = Math.max(this.dashCooldown, 30);
    }

    private void faceTowards(Vec3 point) {
        Vec3 to = point.subtract(this.position());
        float yaw = (float) (Math.atan2(to.z, to.x) * (180.0 / Math.PI)) - 90.0f;
        this.setYRot(yaw);
        this.setYBodyRot(yaw);
        this.setYHeadRot(yaw);
    }

    /** 몸에서 번개가 터지며 늑대로. */
    private void evolve(ServerLevel level) {
        this.entityData.set(DATA_WOLF, true);
        AttributeInstance scale = this.getAttribute(Attributes.SCALE);
        if (scale != null) scale.setBaseValue(WOLF_SCALE);
        this.refreshDimensions();
        AttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health != null && !health.hasModifier(EVOLVED)) {
            health.addPermanentModifier(new AttributeModifier(EVOLVED, 0.3, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        this.heal(this.getMaxHealth() * 0.5f);
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (bolt != null) {
            bolt.snapTo(this.getX(), this.getY(), this.getZ());
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        DamageSource burst = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(CHARGE_DAMAGE), this);
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(7.0 * this.reach()), e -> e != this && e.isAlive())) {
            if (hit.distanceTo(this) < 8.0 * this.reach() && hit.hurtServer(level, burst, WEAK)) {
                ParalysisEffect.addStack(level, hit);
            }
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(0.5), this.getZ(), 80, 1.2, 1.0, 1.2, 0.5);
        this.setState(PROWL);
        this.dashCooldown = 20;
    }

    // ------------------------------------------------------------------ 중간보스

    @Override
    public @Nullable BlockPos lair() {
        return this.lair;
    }

    @Override
    public void setLair(@Nullable BlockPos lair) {
        this.lair = lair;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return this.lair == null && super.removeWhenFarAway(distanceToClosestPlayer);
    }

    @Override
    public void setSeat(Vec3 seat, float yaw) {
        this.seat = seat;
        this.seatYaw = yaw;
        this.setState(WAIT);
    }

    /** 기다리다 깨어난다: 몸에서 번개가 튀며 일어선다. */
    private void wake(ServerLevel level) {
        this.setState(PROWL);
        this.idleTicks = 0;
        this.dashCooldown = 20;
        this.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 1.5f, 1.6f);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(0.5), this.getZ(), 40, 0.6, 0.4, 0.6, 0.3);
    }

    /** 뇌운 부르기: 상대 자리와 그 둘레 세 곳에 먹구름이 뭉친다. */
    private void callThunder(ServerLevel level, LivingEntity target) {
        this.playSound(SoundEvents.LIGHTNING_BOLT_IMPACT, 0.8f, 1.4f);
        int n = this.getHealth() < this.getMaxHealth() * 0.5f ? 3 : 2;
        this.strikes.add(new Strike(target.position(), 25));
        for (int i = 0; i < n; i++) {
            double a = this.random.nextDouble() * Math.PI * 2.0, r = 2.5 + this.random.nextDouble() * 3.5;
            this.strikes.add(new Strike(target.position().add(Math.cos(a) * r, 0, Math.sin(a) * r), 25 + i * 3));
        }
        for (Strike s : this.strikes) Cue.circle(level, this, s.pos, 2.1, s.ticks, Cue.WIND);
    }

    private void tickStrikes(ServerLevel level) {
        if (this.strikes.isEmpty()) return;
        java.util.List<Strike> next = new java.util.ArrayList<>();
        DamageSource bolt = null;
        for (Strike s : this.strikes) {
            if (s.ticks > 0) {
                if (s.ticks % 4 == 0) {
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, s.pos.x, s.pos.y + 0.2, s.pos.z, 6, 0.6, 0.05, 0.6, 0.02);
                    level.sendParticles(ParticleTypes.LARGE_SMOKE, s.pos.x, s.pos.y + 7.0, s.pos.z, 4, 0.8, 0.3, 0.8, 0.0);
                }
                next.add(new Strike(s.pos, s.ticks - 1));
                continue;
            }
            Cue.bolt(level, s.pos);
            if (bolt == null) {
                bolt = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(CHARGE_DAMAGE), this);
            }
            for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, new AABB(s.pos, s.pos).inflate(2.0, 3.0, 2.0),
                    e -> e != this && e.isAlive() && !(e instanceof RaijuEntity))) {
                if (com.example.animalfolklore.combat.BossElement.both(level, hit, bolt, BOLT_DAMAGE, com.example.animalfolklore.combat.BossElement.FIRE.by(level, this), 6.0f)) ParalysisEffect.addStack(level, hit);
            }
        }
        this.strikes.clear();
        this.strikes.addAll(next);
    }

    private void vanish(ServerLevel level) {
        Cue.bolt(level, this.position());
        this.bossBar.clear();
        this.discard();   // 번개를 타고 하늘로 돌아간다
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        this.bossBar.clear();
        if (this.level() instanceof ServerLevel l) this.desperation.cancel(l, this);
        if (this.level() instanceof ServerLevel sl) com.example.animalfolklore.midboss.MidbossLair.report(sl, this.lair);
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        this.bossBar.clear();
    }

    @Override
    public void stopSeenByPlayer(net.minecraft.server.level.ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.remove(player);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_LIGHTNING)) {
            return false; // 번개 짐승
        }
        if (this.getState() == WAIT && source.getEntity() instanceof LivingEntity) {
            this.wake(level);
        }
        if (source.is(DamageTypeTags.IS_PROJECTILE) && this.getState() != STUNNED && this.random.nextFloat() < DODGE_CHANCE) {
            // 뛰어올라 옆으로 피한다
            Vec3 side = Vec3.directionFromRotation(0.0f, this.getYRot() + (this.random.nextBoolean() ? 90.0f : -90.0f));
            this.setDeltaMovement(side.x * 0.8, 0.55, side.z * 0.8);
            this.hurtMarked = true;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(0.5), this.getZ(), 10, 0.3, 0.3, 0.3, 0.2);
            this.playSound(SoundEvents.FOX_SNIFF, 1.0f, 1.8f);
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public void thunderHit(ServerLevel level, LightningBolt lightning) {
        // 번개를 맞아도 멀쩡하다
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide() && this.random.nextInt(this.isWolf() ? 2 : 4) == 0) {
            this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, this.getRandomX(0.6), this.getRandomY(), this.getRandomZ(0.6), 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Wolf", this.isWolf());
        if (this.lair != null) output.putLong("Lair", this.lair.asLong());
        if (this.seat != null) {
            output.putBoolean("HasSeat", true);
            output.putDouble("SeatX", this.seat.x);
            output.putDouble("SeatY", this.seat.y);
            output.putDouble("SeatZ", this.seat.z);
            output.putFloat("SeatYaw", this.seatYaw);
            output.putBoolean("Waiting", this.getState() == WAIT);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(DATA_WOLF, input.getBooleanOr("Wolf", false));
        input.getLong("Lair").ifPresent(l -> this.lair = BlockPos.of(l));
        if (input.getBooleanOr("HasSeat", false)) {
            this.seat = new Vec3(input.getDoubleOr("SeatX", 0), input.getDoubleOr("SeatY", 0), input.getDoubleOr("SeatZ", 0));
            this.seatYaw = input.getFloatOr("SeatYaw", 0.0f);
            if (input.getBooleanOr("Waiting", false)) this.entityData.set(DATA_STATE, WAIT);
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.FOX_AMBIENT;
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
        return super.getVoicePitch() * (this.isWolf() ? 0.65f : 1.25f);
    }
}
