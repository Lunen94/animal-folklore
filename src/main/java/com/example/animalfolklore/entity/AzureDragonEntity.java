package com.example.animalfolklore.entity;

import com.example.animalfolklore.combat.Cue;
import com.example.animalfolklore.effect.ParalysisEffect;
import com.example.animalfolklore.registry.ModBlocks;
import com.example.animalfolklore.worldgen.AzureDragonIslandPiece;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 청룡 (사방신, 동쪽·하늘·날씨) - 거대 보스. 푸른 비늘의 긴 용 (몸길이 약 37블록), 앞발에 여의주를 쥐었다.
 * 강·늪 위 하늘섬의 제단에 공물을 바치면 동쪽에 구름이 몰려들었다가 걷히며 나타난다. 늘 하늘에 떠 있어 원거리 공격으로 싸워야 한다.
 * <ul>
 *   <li>체력 1200, 방어 12. 땅에 내려오지 않는다.</li>
 *   <li><b>1단계</b>: 날씨를 맑게 바꾼다. <b>번개 숨결</b>(1초 모은 뒤 2초 동안 번개 줄기, 0.25초마다 4 + 마비),
 *       <b>바람의 칼날</b>(여의주에서 바람 칼날 셋, 10 + 밀침).</li>
 *   <li><b>2단계 (체력 절반 이하)</b>: 천둥 번개 치는 비로 바꾸고 몸에 번개를 두른다. 섬 둘레 모두가 1초마다 번개 피해 2 (방어구 무시),
 *       3초마다 마비 한 겹. 마비 다섯 겹이면 2초 기절. <b>낙뢰</b>: 상대 둘레에 구름을 뿌리고 1.5초 뒤 번개가 내리꽂힌다 (14 + 마비 두 겹).</li>
 *   <li>노릴 상대가 없으면 섬 위 구름 속에서 쉰다 (피해 1/20, 주변 피해 무효, 1초마다 1% 회복). 1분 동안 아무도 없으면 동쪽 구름 속으로 떠난다.</li>
 * </ul>
 */
public class AzureDragonEntity extends Monster implements BossPart.Host {
    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(AzureDragonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_STORM =
            SynchedEntityData.defineId(AzureDragonEntity.class, EntityDataSerializers.BOOLEAN);
    public static final int GATHERING = 0, ARRIVING = 1, CIRCLING = 2, BREATH = 3, BLADES = 4, THUNDER = 5, STORM_SHIFT = 6,
            RESTING = 7, LEAVING = 8;

    public static final ResourceKey<DamageType> STORM_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, com.example.animalfolklore.AnimalFolklore.id("azure_dragon_storm"));
    private static final double ORBIT_RADIUS = 30.0;
    private static final double ORBIT_HEIGHT = 20.0;
    /** 날아갈 목표는 그 아래 땅보다 이만큼 위로. */
    private static final double CLEARANCE = 10.0;
    private static final double ARENA = 64.0;
    // 기본 공격 32: 약패턴 = 16 (숨결은 0.25초마다 4), 낙뢰 = 큰 패턴 ×1.3
    private static final float BREATH_DAMAGE = 4.0f;
    private static final float BLADE_DAMAGE = 16.0f;
    private static final float BOLT_DAMAGE = 41.6f;
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(15, 5);
    private final com.example.animalfolklore.arena.ArenaDevices devices = new com.example.animalfolklore.arena.ArenaDevices();
    /** 발악 1: 대홍수 번개 — 날씨 재앙 (체력 60%, 8초, 반칸형). 구리 피뢰침 곁(3칸)이나 건물 안 */
    private final com.example.animalfolklore.combat.Desperation desp0 = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.azure_dragon.0", 0.6f, 8, com.example.animalfolklore.combat.Desperation.Kind.HALF, 56)
            .devices(this.devices, com.example.animalfolklore.arena.GimmickPadBlock.Kind.ROD)
            .safe(com.example.animalfolklore.combat.Desperation.nearNamed("lightning_rod", 3).or(com.example.animalfolklore.combat.Desperation.covered(2)))
            .onTick((l, b, left, total) -> {
                b.setDeltaMovement(Vec3.ZERO);
                if (left % Math.max(2, left / 10) == 0) l.sendParticles(ParticleTypes.ELECTRIC_SPARK, b.getX(), b.getY() - 10, b.getZ(), 60, 28, 6, 28, 0.2);
            });
    /** 발악 2: 천둥 용 — 하늘로 솟구침 (체력 20%, 10초, 전멸형). 청룡 아래(16칸 안)에 피뢰침 셋 이상이거나 피뢰침 발판 셋을 밟아 켜면 흡수, 아니면 직격 범위(24칸) 밖으로 */
    private final com.example.animalfolklore.combat.Desperation desp1 = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.azure_dragon.1", 0.2f, 10, com.example.animalfolklore.combat.Desperation.Kind.WIPE, 24)
            .devices(this.devices, com.example.animalfolklore.arena.GimmickPadBlock.Kind.ROD)
            .onTick((l, b, left, total) -> {
                b.setDeltaMovement(0, left > total - 40 ? 0.4 : 0, 0);
                if (left % 2 == 0) l.sendParticles(ParticleTypes.ELECTRIC_SPARK, b.getX(), b.getY(), b.getZ(), 30, 3, 3, 3, 0.3);
                if (left % 5 == 0 && this.devices.charged(l) >= 3 || left == 2 && this.rodsBelow(l) >= 3) this.desp1.cancel(l, this);
            });

    private int rodsBelow(ServerLevel l) {
        int n = 0;
        net.minecraft.core.BlockPos c = net.minecraft.core.BlockPos.containing(this.desp1.origin.x, this.desp1.origin.y, this.desp1.origin.z);
        for (net.minecraft.core.BlockPos p : net.minecraft.core.BlockPos.betweenClosed(c.offset(-16, -40, -16), c.offset(16, 4, 16))) {
            var st = l.getBlockState(p);
            if (!st.isAir() && net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath().contains("lightning_rod")) n++;
        }
        return n;
    }
    private static final float STORM_AMOUNT = 2.0f;
    public static final int GATHER_TIME = 100;
    public static final int BREATH_WINDUP = 20;

    private final ServerBossEvent bossBar = new ServerBossEvent(Component.translatable("entity.animalfolklore.azure_dragon"),
            BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_10);
    private @Nullable BlockPos home;
    private boolean phaseTwo;
    private int stateTicks;
    private int idleTicks;
    private int attackCooldown = 60;
    private double orbitAngle;
    private Vec3 aim = Vec3.ZERO;
    private final Set<UUID> hitOnce = new HashSet<>();
    private final List<Blade> blades = new ArrayList<>();
    private final List<Bolt> bolts = new ArrayList<>();

    private record Blade(Vec3 pos, Vec3 vel, int life) {}
    private record Bolt(Vec3 pos, int fuse) {}

    // ---- 부위 히트박스: 머리 + 몸 마디 9 + 꼬리 끝 ----
    private final BossPart head;
    private final BossPart[] segParts = new BossPart[AzureDragonBody.N - 1];
    private final BossPart tailTip;
    private final BossPart[] parts;

    public AzureDragonEntity(EntityType<? extends AzureDragonEntity> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        this.setPersistenceRequired();
        this.noPhysics = true;
        this.head = new BossPart(this, "head", 3.5f, 3.5f, 1.5f);          // 약점: 1.5배
        for (int i = 0; i < this.segParts.length; i++) {
            this.segParts[i] = new BossPart(this, "body_" + i, 2.8f, 2.8f, 1.0f);
        }
        this.tailTip = new BossPart(this, "tail", 2.5f, 2.5f, 1.0f);
        List<BossPart> all = new ArrayList<>();
        all.add(this.head);
        all.addAll(List.of(this.segParts));
        all.add(this.tailTip);
        this.parts = all.toArray(new BossPart[0]);
        this.setId(this.getId());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 2000.0)
                .add(Attributes.ARMOR, 20.0)
                .add(Attributes.ARMOR_TOUGHNESS, 10.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 96.0)
                .add(Attributes.ATTACK_DAMAGE, 32.0)
                .add(Attributes.FLYING_SPEED, 0.6);
    }

    // ------------------------------------------------------------------ 부위

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public net.neoforged.neoforge.entity.PartEntity<?>[] getParts() {
        return this.parts;
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (this.parts != null) {
            for (int i = 0; i < this.parts.length; i++) {
                this.parts[i].setId(id + i + 1);
            }
        }
    }

    @Override
    public boolean hurtFromPart(ServerLevel level, BossPart part, DamageSource source, float amount) {
        return this.hurtServer(level, source, amount);
    }

    /** 물결 빠르기 (모델과 같다). */
    public float waveSpeed() {
        int s = this.getState();
        return this.isStorm() ? 1.5f : (s == BREATH || s == BLADES || s == THUNDER) ? 1.25f : 1.0f;
    }

    public float waveCoil() {
        return this.getState() == RESTING ? 0.5f : 1.0f;
    }

    private Vec3 modelToWorld(float mx, float my, float mz) {
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double left = mx * AzureDragonBody.UNIT, forward = -mz * AzureDragonBody.UNIT, up = (24.0f - my) * AzureDragonBody.UNIT;
        return new Vec3(this.getX() + Mth.cos(yaw) * left - Mth.sin(yaw) * forward, this.getY() + up,
                this.getZ() + Mth.sin(yaw) * left + Mth.cos(yaw) * forward);
    }

    private void placePart(BossPart part, Vec3 center) {
        part.moveTo(center.subtract(0.0, part.getBbHeight() * 0.5, 0.0));
    }

    private void tickParts() {
        float[][] p = AzureDragonBody.points(this.level().getGameTime(), this.waveSpeed(), this.waveCoil());
        int n = AzureDragonBody.N;
        // 머리: 첫 점에서 목 방향으로 앞쪽 7
        float hx = p[0][0] + (p[0][0] - p[1][0]) * 0.6f, hy = p[0][1] + (p[0][1] - p[1][1]) * 0.6f, hz = p[0][2] - 7.0f;
        this.placePart(this.head, this.modelToWorld(hx, hy, hz));
        for (int i = 0; i < n - 1; i++) {
            this.placePart(this.segParts[i], this.modelToWorld((p[i][0] + p[i + 1][0]) * 0.5f, (p[i][1] + p[i + 1][1]) * 0.5f, (p[i][2] + p[i + 1][2]) * 0.5f));
        }
        this.placePart(this.tailTip, this.modelToWorld(p[n - 1][0], p[n - 1][1], p[n - 1][2] + 6.0f));
    }

    private Vec3 mouth() {
        return this.head.getBoundingBox().getCenter().add(this.forward().scale(2.0 * BossScale.AZURE));
    }

    /** 여의주를 쥔 오른 앞발 근처 (둘째 마디 아래). */
    private Vec3 pearl() {
        return this.segParts[1].getBoundingBox().getCenter().add(0.0, -1.5, 0.0);
    }

    // ------------------------------------------------------------------ 상태

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, GATHERING);
        builder.define(DATA_STORM, false);
    }

    /** 2단계(분노)에 들어섰는가 (서버 전용, Jade 표시용). */
    public boolean isPhaseTwo() {
        return this.phaseTwo;
    }

    public int getState() {
        return this.entityData.get(DATA_STATE);
    }

    /** 2단계: 몸에 번개를 둘렀다. */
    public boolean isStorm() {
        return this.entityData.get(DATA_STORM);
    }

    private void setState(int state) {
        this.entityData.set(DATA_STATE, state);
        this.stateTicks = 0;
        this.hitOnce.clear();
    }

    private int lastClientState = -1;
    private int clientStateAge;

    public int getClientStateAge() {
        return this.clientStateAge;
    }

    public void setHome(BlockPos altar) {
        this.home = altar.immutable();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (this.home != null) {
            output.putInt("HomeX", this.home.getX());
            output.putInt("HomeY", this.home.getY());
            output.putInt("HomeZ", this.home.getZ());
        }
        output.putBoolean("PhaseTwo", this.phaseTwo);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        if (input.getInt("HomeX").isPresent()) {
            this.home = new BlockPos(input.getIntOr("HomeX", 0), input.getIntOr("HomeY", 0), input.getIntOr("HomeZ", 0));
        }
        this.phaseTwo = input.getBooleanOr("PhaseTwo", false);
        this.entityData.set(DATA_STORM, this.phaseTwo);
        if (this.hasCustomName()) {
            this.bossBar.setName(this.getDisplayName());
        }
        this.setInvisible(false);
        this.setState(CIRCLING);
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void knockback(double strength, double x, double z) {
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance effect) {
        // 신수의 저항: 움직임·이로운 효과·자기 영역(번개: 마비·기절)은 막고, 나머지 해로운 효과는 걸린다
        return BossEffects.canAffect(this, effect, BossEffects.LIGHTNING);
    }

    @Override
    public boolean addEffect(net.minecraft.world.effect.MobEffectInstance effect, @org.jetbrains.annotations.Nullable net.minecraft.world.entity.Entity source) {
        net.minecraft.world.effect.MobEffectInstance halved = BossEffects.halved(effect); // 해로운 효과는 시간 절반
        boolean added = super.addEffect(halved, source);
        if (added) {
            BossEffects.onAdded(this, halved);
        }
        return added;
    }

    @Override
    public void tick() {
        net.minecraft.world.phys.Vec3 before = this.position();
        super.tick();
        if (!this.level().isClientSide()) {
            BossEffects.afterTick(this, before); // 마비·기절만큼 덜 움직인다
        }
    }

    @Override
    public void travel(Vec3 input) {
    }

    // ------------------------------------------------------------------ 섬 기하

    private Vec3 center() {
        return Vec3.atBottomCenterOf(this.home);   // 제단 = 섬 윗면 한가운데 + 1
    }

    private boolean inArena(Entity e) {
        Vec3 c = this.center();
        double dx = e.getX() - c.x, dz = e.getZ() - c.z;
        return dx * dx + dz * dz <= ARENA * ARENA && e.getY() > c.y - 40 && e.getY() < c.y + 60;
    }

    // ------------------------------------------------------------------ 매 틱

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide() && this.getState() != GATHERING && this.isAlive()) {
            this.keepAboveGround();
        }
        this.tickParts();
        if (this.level().isClientSide()) {
            if (this.getState() != this.lastClientState) {
                this.lastClientState = this.getState();
                this.clientStateAge = 0;
            } else {
                this.clientStateAge++;
            }
            if (this.isStorm() && !this.isInvisible()) {
                for (BossPart part : this.parts) {
                    if (this.random.nextInt(3) == 0) {
                        Vec3 c = part.getBoundingBox().getCenter();
                        this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, c.x + (this.random.nextDouble() - 0.5) * 3, c.y + (this.random.nextDouble() - 0.5) * 3,
                                c.z + (this.random.nextDouble() - 0.5) * 3, 0.0, 0.0, 0.0);
                    }
                }
            }
            return;
        }
        ServerLevel level = (ServerLevel) this.level();
        if (this.home == null) {
            // 제단 없이 불려 나왔으면(생성 알·명령어) 그 자리 땅을 섬 윗면으로 친다
            this.home = new BlockPos(this.getBlockX(), level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.getBlockX(), this.getBlockZ()),
                    this.getBlockZ());
        }
        if (!this.isAlive()) {
            return;
        }
        this.stateTicks++;
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        this.devices.tick(level, this, com.example.animalfolklore.arena.ArenaDevices.Layout.PLATEAU, this.home);
        this.updateBossBar(level);
        this.updateTarget(level);
        this.tickBlades(level);
        this.tickBolts(level);
        if (!this.phaseTwo && this.getState() > ARRIVING && this.getState() != LEAVING && this.getHealth() < this.getMaxHealth() * 0.5f) {
            this.phaseTwo = true;
            this.setState(STORM_SHIFT);
        }
        if (BossEffects.isStunned(this)) {
            this.stateTicks--; // 기절: 하던 일이 멈춘다 (시간도 흐르지 않는다)
        } else if (this.getTarget() != null && this.getState() == CIRCLING && (this.desp0.tick(level, this) || this.desp1.tick(level, this))) {
            this.stateTicks = 0;   // 발악 중
        } else
        switch (this.getState()) {
            case GATHERING -> this.tickGathering(level);
            case ARRIVING -> this.tickArriving(level);
            case BREATH -> this.tickBreath(level);
            case BLADES -> this.tickBladesState(level);
            case THUNDER -> this.tickThunder(level);
            case STORM_SHIFT -> this.tickStormShift(level);
            case RESTING -> this.tickResting(level);
            case LEAVING -> this.tickLeaving(level);
            default -> this.tickCircling(level);
        }
        if (this.isStorm() && this.getState() != RESTING && this.getState() != LEAVING) {
            this.tickStormAura(level);
        }
    }

    private void flyTowards(Vec3 to, double speed) {
        // 가려는 곳이 땅(산·나무) 속이면 그 위로 띄운다
        double floor = this.groundAt(to.x, to.z) + CLEARANCE;
        if (to.y < floor) {
            to = new Vec3(to.x, floor, to.z);
        }
        Vec3 diff = to.subtract(this.position());
        double dist = diff.length();
        Vec3 wanted = dist < 0.5 ? Vec3.ZERO : diff.scale(Math.min(speed, dist) / dist);
        Vec3 motion = this.getDeltaMovement().lerp(wanted, 0.08);
        this.setDeltaMovement(motion);
        this.move(MoverType.SELF, motion);
        if (motion.horizontalDistanceSqr() > 0.01) {
            this.faceYaw((float) (Mth.atan2(motion.z, motion.x) * Mth.RAD_TO_DEG) - 90.0f, 0.08f);
        }
    }

    /** 그 자리 땅(나무 잎 제외) 높이. */
    private double groundAt(double x, double z) {
        return this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z));
    }

    /**
     * 몸통 어느 마디라도 땅에 박히면 몸 전체를 들어 올린다 (청룡은 블록을 통과해 날기 때문에 직접 막는다).
     * 한 틱에 최대 1.5블록씩 올라간다.
     */
    private void keepAboveGround() {
        double lift = this.groundAt(this.getX(), this.getZ()) + 2.0 - this.getY();
        for (BossPart part : this.parts) {
            AABB box = part.getBoundingBox();
            double need = this.groundAt(box.getCenter().x, box.getCenter().z) + 1.0 - box.minY;
            lift = Math.max(lift, need);
        }
        if (lift > 0.0) {
            double step = Math.min(lift, 1.5);
            this.setPos(this.getX(), this.getY() + step, this.getZ());
            Vec3 v = this.getDeltaMovement();
            this.setDeltaMovement(v.x, Math.max(v.y, 0.0), v.z);
        }
    }

    private void hover() {
        Vec3 motion = this.getDeltaMovement().scale(0.85);
        this.setDeltaMovement(motion);
        this.move(MoverType.SELF, motion);
    }

    private void faceYaw(float yaw, float speed) {
        this.setYRot(Mth.rotLerp(speed, this.getYRot(), yaw));
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
    }

    private void faceTowards(Vec3 point, float speed) {
        Vec3 d = point.subtract(this.position());
        this.faceYaw((float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0f, speed);
    }

    private Vec3 forward() {
        float yaw = this.getYRot() * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), 0.0, Mth.cos(yaw));
    }

    private void updateTarget(ServerLevel level) {
        LivingEntity target = this.getTarget();
        if (target != null && (!target.isAlive() || !this.inArena(target)
                || target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            this.setTarget(null);
        }
        if (this.getTarget() == null && this.tickCount % 20 == 0) {
            LivingEntity attacker = this.getLastHurtByMob();
            if (attacker != null && attacker.isAlive() && this.inArena(attacker)
                    && !(attacker instanceof Player p && (p.isCreative() || p.isSpectator()))) {
                this.setTarget(attacker);
            } else {
                this.arenaFoes(level).stream().min(Comparator.comparingDouble(p -> p.distanceToSqr(this))).ifPresent(this::setTarget);
            }
        }
        this.idleTicks = this.getTarget() == null ? this.idleTicks + 1 : 0;
    }

    /** 싸움터의 상대: 서바이벌 플레이어와 시험용 대타. */
    private List<net.minecraft.world.entity.LivingEntity> arenaFoes(ServerLevel level) {
        List<net.minecraft.world.entity.LivingEntity> out = new java.util.ArrayList<>(this.arenaPlayers(level));
        for (var s : level.getEntitiesOfClass(com.example.animalfolklore.standin.StandInEntity.class, this.getBoundingBox().inflate(96.0), e -> e.isAlive() && this.inArena(e))) out.add(s);
        return out;
    }

    private List<Player> arenaPlayers(ServerLevel level) {
        return level.getEntitiesOfClass(Player.class, new AABB(this.home).inflate(ARENA, 60, ARENA),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && this.inArena(p));
    }

    private List<LivingEntity> arenaVictims(ServerLevel level) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(this.home).inflate(ARENA, 60, ARENA),
                e -> e != this && e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())) && this.inArena(e));
    }

    // ------------------------------------------------------------------ 등장 · 날기 · 쉬기 · 떠나기

    /** 동쪽에 구름이 몰려든다 (그동안 모습을 감추고 무적). 구름이 걷히며 나타난다. */
    private void tickGathering(ServerLevel level) {
        this.setInvisible(true);
        this.setDeltaMovement(Vec3.ZERO);
        double grow = Math.min(1.0, this.stateTicks / 60.0);
        level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 4.0, this.getZ(), (int) (30 + 50 * grow),
                10.0 * grow + 2.0, 4.0 * grow + 1.0, 10.0 * grow + 2.0, 0.01);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 4.0, this.getZ(), 10, 8.0 * grow, 3.0 * grow, 8.0 * grow, 0.0);
        if (this.stateTicks % 25 == 5) {
            level.playSound(null, this.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 6.0f, 0.6f);
        }
        if (this.stateTicks >= GATHER_TIME) {
            this.setInvisible(false);
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 4.0, this.getZ(), 300, 6.0, 3.0, 6.0, 0.6);  // 구름이 걷힌다
            this.roar(level);
            level.setWeatherParameters(12000, 0, false, false);   // 1단계: 맑게
            this.setState(ARRIVING);
        }
    }

    private void tickArriving(ServerLevel level) {
        Vec3 c = this.center();
        Vec3 orbit = c.add(Math.cos(this.orbitAngle) * ORBIT_RADIUS, ORBIT_HEIGHT, Math.sin(this.orbitAngle) * ORBIT_RADIUS);
        this.flyTowards(orbit, 1.0);
        if (this.position().distanceTo(orbit) < 8.0 || this.stateTicks > 300) {
            this.setState(CIRCLING);
            this.attackCooldown = 40;
        }
    }

    private void tickCircling(ServerLevel level) {
        this.orbitAngle += this.phaseTwo ? 0.014 : 0.01;
        Vec3 c = this.center();
        double bob = Math.sin(this.tickCount * 0.02) * 5.0;
        Vec3 orbit = c.add(Math.cos(this.orbitAngle) * ORBIT_RADIUS, ORBIT_HEIGHT + bob, Math.sin(this.orbitAngle) * ORBIT_RADIUS);
        this.flyTowards(orbit, this.phaseTwo ? 0.9 : 0.7);
        LivingEntity target = this.getTarget();
        if (target == null) {
            if (this.idleTicks > 40) {
                this.setState(RESTING);
            }
            return;
        }
        if (this.attackCooldown <= 0) {
            float roll = this.random.nextFloat();
            if (this.phaseTwo && this.bigGate.ready(this.tickCount)) {   // 큰 패턴: 낙뢰 (2단계)
                this.bigGate.bigUsed(this.tickCount);
                this.setState(THUNDER);
                return;
            }
            this.bigGate.weakUsed();
            if (roll < 0.5f) {
                this.setState(BREATH);
            } else {
                this.setState(BLADES);
            }
        }
    }

    private void endAttack(int cooldown) {
        this.attackCooldown = this.phaseTwo ? cooldown * 2 / 3 : cooldown;
        this.aim = Vec3.ZERO;
        this.setState(CIRCLING);
    }

    /** 쉬기: 섬 위 높은 구름 속에 똬리를 틀고 쉰다. 받는 피해 1/20, 주변 피해 무효, 1초마다 1% 회복. */
    private void tickResting(ServerLevel level) {
        Vec3 c = this.center();
        this.flyTowards(c.add(0.0, 32.0, 0.0), 0.5);
        if (this.tickCount % 10 == 0) {
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 4.0, this.getZ(), 20, 6.0, 2.0, 6.0, 0.01);
        }
        if (this.getTarget() != null) {
            this.roar(level);
            this.attackCooldown = 30;
            this.setState(CIRCLING);
            return;
        }
        if (this.idleTicks > 1200) {
            this.setState(LEAVING);
            return;
        }
        if (this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) {
            this.heal(this.getMaxHealth() * 0.01f);
        }
    }

    /** 동쪽 하늘 구름 속으로 떠난다. 날씨를 맑게 되돌린다. */
    private void tickLeaving(ServerLevel level) {
        if (this.stateTicks == 1) {
            level.setWeatherParameters(6000, 0, false, false);
        }
        this.flyTowards(this.center().add(160.0, 40.0, 0.0), 1.2);
        if (this.stateTicks % 5 == 0) {
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 4.0, this.getZ(), 40, 6.0, 3.0, 6.0, 0.05);
        }
        if (this.getTarget() != null) {
            this.setState(CIRCLING);
        } else if (this.stateTicks > 220) {
            this.bossBar.removeAllPlayers();
            this.discard();
        }
    }

    // ------------------------------------------------------------------ 기술

    /** 번개 숨결: 1초 입에 번개를 모은 뒤 2초 동안 번개 줄기를 뿜는다. 천천히 따라온다. */
    private void tickBreath(ServerLevel level) {
        this.hover();
        LivingEntity target = this.getTarget();
        int t = this.stateTicks;
        Vec3 mouth = this.mouth();
        if (target != null) {
            Vec3 want = target.getEyePosition().subtract(mouth).normalize();
            this.aim = this.aim.equals(Vec3.ZERO) ? want : this.aim.lerp(want, t < BREATH_WINDUP ? 0.3 : 0.07).normalize();
            this.faceTowards(target.position(), t < BREATH_WINDUP ? 0.12f : 0.04f);
        }
        if (t < BREATH_WINDUP) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, mouth.x, mouth.y, mouth.z, 10, 0.8, 0.8, 0.8, 0.2);
            if (t == 1) {
                level.playSound(null, BlockPos.containing(mouth), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 4.0f, 1.6f);
                Cue.line(level, this, target != null ? target.getY() : this.getY() - ORBIT_HEIGHT, 44.0, 3.4, BREATH_WINDUP, 40, Cue.WIND);
            }
            return;
        }
        if (t >= BREATH_WINDUP + 40 || this.aim.equals(Vec3.ZERO)) {
            this.endAttack(70);
            return;
        }
        double range = 44.0;
        for (int i = 1; i <= 22; i++) {
            Vec3 p = mouth.add(this.aim.scale(i * 2.0));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 3, 0.25, 0.25, 0.25, 0.05);
            if (i % 2 == 0) {
                level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.1, 0.1, 0.1, 0.0);
            }
        }
        if (t % 6 == 0) {
            level.playSound(null, BlockPos.containing(mouth), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 2.0f, 1.4f);
        }
        if (t % 5 != 0) {
            return;
        }
        Vec3 end = mouth.add(this.aim.scale(range));
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, new AABB(mouth, end).inflate(2.0), e -> e != this && e.isAlive())) {
            if (distanceToSegment(hit.getBoundingBox().getCenter(), mouth, end) < 1.6 + hit.getBbWidth() * 0.5
                    && hit.hurtServer(level, com.example.animalfolklore.combat.BossElement.LIGHTNING.by(level, this), BREATH_DAMAGE)) {
                ParalysisEffect.addStack(level, hit);
            }
        }
    }

    /** 바람의 칼날: 여의주에서 바람 칼날을 차례로 날린다 (1단계 셋, 2단계 다섯). */
    private void tickBladesState(ServerLevel level) {
        this.hover();
        LivingEntity target = this.getTarget();
        if (target != null) {
            this.faceTowards(target.position(), 0.1f);
        }
        int count = this.phaseTwo ? 5 : 3;
        int t = this.stateTicks;
        if (t == 1 && target != null) Cue.circle(level, target, 1.8, 14, Cue.GALE);
        Vec3 pearl = this.pearl();
        level.sendParticles(ParticleTypes.END_ROD, pearl.x, pearl.y, pearl.z, 3, 0.4, 0.4, 0.4, 0.02);
        if (t >= 14 && (t - 14) % 7 == 0 && (t - 14) / 7 < count && target != null) {
            Vec3 aimAt = target.getEyePosition().add(target.getDeltaMovement().scale(8.0));   // 조금 앞을 노린다
            Vec3 dir = aimAt.subtract(pearl).normalize();
            dir = dir.add((this.random.nextDouble() - 0.5) * 0.08, (this.random.nextDouble() - 0.5) * 0.05, (this.random.nextDouble() - 0.5) * 0.08).normalize();
            this.blades.add(new Blade(pearl, dir.scale(1.4), 50));
            level.playSound(null, BlockPos.containing(pearl), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 3.0f, 1.4f);
            level.playSound(null, BlockPos.containing(pearl), SoundEvents.BREEZE_SHOOT, SoundSource.HOSTILE, 3.0f, 0.8f);
        }
        if (t >= 14 + count * 7 + 6) {
            this.endAttack(60);
        }
    }

    private void tickBlades(ServerLevel level) {
        if (this.blades.isEmpty()) {
            return;
        }
        List<Blade> next = new ArrayList<>();
        for (Blade b : this.blades) {
            Vec3 p = b.pos().add(b.vel());
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
            level.sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 2, 0.2, 0.2, 0.2, 0.0);
            boolean done = b.life() <= 1;
            BlockPos bp = BlockPos.containing(p);
            if (!level.getBlockState(bp).getCollisionShape(level, bp).isEmpty()) {
                done = true;
            }
            for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, new AABB(bp).inflate(1.5), e -> e != this && e.isAlive())) {
                if (hit.getBoundingBox().inflate(1.0).contains(p) && com.example.animalfolklore.combat.BossElement.both(level, hit, com.example.animalfolklore.combat.BossElement.WIND.by(level, this), BLADE_DAMAGE, this.damageSources().indirectMagic(this, this), 8.0f)) {
                    Vec3 push = b.vel().normalize();
                    hit.push(push.x * 1.2, 0.4, push.z * 1.2);
                    hit.hurtMarked = true;
                    done = true;
                }
            }
            if (!done) {
                next.add(new Blade(p, b.vel(), b.life() - 1));
            }
        }
        this.blades.clear();
        this.blades.addAll(next);
    }

    /** 낙뢰: 상대 둘레에 구름을 뿌리고, 1.5초 뒤 구름에서 번개가 내리꽂힌다. */
    private void tickThunder(ServerLevel level) {
        this.hover();
        if (this.stateTicks == 10) {
            this.roar(level);
            Cue.warn(level, this, true);
            for (Player p : this.arenaPlayers(level)) {
                this.bolts.add(new Bolt(p.position(), 30));
                for (int i = 0; i < 4; i++) {
                    double a = this.random.nextDouble() * Math.PI * 2.0, r = 2.5 + this.random.nextDouble() * 5.0;
                    this.bolts.add(new Bolt(p.position().add(Math.cos(a) * r, 0.0, Math.sin(a) * r), 30 + i * 6));
                }
            }
        }
        if (this.stateTicks == 10) for (Bolt b : this.bolts) Cue.circle(level, this, b.pos(), 3.0, b.fuse(), Cue.WIND);
        if (this.stateTicks >= 30) {
            this.endAttack(70);
        }
    }

    private void tickBolts(ServerLevel level) {
        if (this.bolts.isEmpty()) {
            return;
        }
        List<Bolt> next = new ArrayList<>();
        for (Bolt b : this.bolts) {
            int fuse = b.fuse() - 1;
            Vec3 p = b.pos();
            if (fuse > 0) {
                if (fuse % 3 == 0) {   // 예고: 머리 위에 먹구름이 뭉친다
                    level.sendParticles(ParticleTypes.LARGE_SMOKE, p.x, p.y + 9.0, p.z, 6, 1.6, 0.4, 1.6, 0.0);
                    level.sendParticles(ParticleTypes.CLOUD, p.x, p.y + 9.0, p.z, 6, 1.6, 0.4, 1.6, 0.0);
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y + 0.2, p.z, 3, 1.0, 0.05, 1.0, 0.0);
                }
                next.add(new Bolt(p, fuse));
                continue;
            }
            Cue.bolt(level, p);   // 소리 작은 번개 줄기, 피해는 직접
            Cue.impact(level, this, p, 3.0, 0.5f, Cue.WIND);
            for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, new AABB(BlockPos.containing(p)).inflate(2.5, 4.0, 2.5),
                    e -> e != this && e.isAlive())) {
                if (hit.position().distanceTo(p) < 3.0 && com.example.animalfolklore.combat.BossElement.both(level, hit, com.example.animalfolklore.combat.BossElement.LIGHTNING.by(level, this), BOLT_DAMAGE, this.damageSources().indirectMagic(this, this), 12.0f)) {
                    ParalysisEffect.addStack(level, hit);
                    ParalysisEffect.addStack(level, hit);
                }
            }
        }
        this.bolts.clear();
        this.bolts.addAll(next);
    }

    /** 2단계로: 하늘이 어두워지고 천둥 번개 치는 비가 내린다. 몸에 번개를 두른다. */
    private void tickStormShift(ServerLevel level) {
        this.hover();
        if (this.stateTicks == 1) {
            this.roar(level);
            level.setWeatherParameters(0, 12000, true, true);
            this.entityData.set(DATA_STORM, true);
            this.broadcast(level, Component.translatable("message.animalfolklore.azure_dragon_phase_two").withStyle(ChatFormatting.AQUA));
        }
        if (this.stateTicks % 8 == 0) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
            if (bolt != null) {
                bolt.snapTo(this.getX() + (this.random.nextDouble() - 0.5) * 20.0, this.getY(), this.getZ() + (this.random.nextDouble() - 0.5) * 20.0);
                bolt.setVisualOnly(true);
                level.addFreshEntity(bolt);
            }
        }
        if (this.stateTicks >= 40) {
            this.attackCooldown = 30;
            this.setState(CIRCLING);
        }
    }

    /** 번개 두르기: 2단계 동안 섬 둘레 모두가 1초마다 번개 피해 2 (방어구 무시), 3초마다 마비 한 겹. */
    private void tickStormAura(ServerLevel level) {
        if (this.tickCount % 20 != 0) {
            return;
        }
        boolean stack = this.tickCount % 60 == 0;
        DamageSource storm = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(STORM_DAMAGE), this);
        for (LivingEntity hit : this.arenaVictims(level)) {
            if (hit.hurtServer(level, storm, STORM_AMOUNT)) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, hit.getX(), hit.getY() + hit.getBbHeight() * 0.5, hit.getZ(), 6, 0.3, 0.5, 0.3, 0.1);
                if (stack) {
                    ParalysisEffect.addStack(level, hit);
                }
            }
        }
    }

    // ------------------------------------------------------------------ 공통

    private static double distanceToSegment(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double t = Mth.clamp(p.subtract(a).dot(ab) / Math.max(1.0e-6, ab.lengthSqr()), 0.0, 1.0);
        return p.distanceTo(a.add(ab.scale(t)));
    }

    private void roar(ServerLevel level) {
        level.playSound(null, this.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 8.0f, 1.25f);
        level.playSound(null, this.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 4.0f, 0.8f);
    }

    private void broadcast(ServerLevel level, Component message) {
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(128.0))) {
            player.sendSystemMessage(message);
        }
    }

    private void updateBossBar(ServerLevel level) {
        this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());
        if (this.tickCount % 20 != 0) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            boolean near = player.distanceToSqr(this) < 100.0 * 100.0 && this.getState() != GATHERING;
            if (near && !this.bossBar.getPlayers().contains(player)) {
                this.bossBar.addPlayer(player);
            } else if (!near && this.bossBar.getPlayers().contains(player)) {
                this.bossBar.removePlayer(player);
            }
        }
    }

    // ------------------------------------------------------------------ 피해 · 죽음

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_LIGHTNING) || source.is(DamageTypes.IN_WALL)
                || source.is(DamageTypeTags.IS_DROWNING)) {
            return false;
        }
        if (this.getState() == GATHERING || this.getState() == STORM_SHIFT) {
            return false;
        }
        if (this.getTarget() == null && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (source.getEntity() == null) {
                return false;
            }
            amount *= 0.05f;
        }
        return super.hurtServer(level, source, amount);
    }

    /** 5초 동안 구름 속으로 솟아오르며 흩어진다. 비가 그친다. */
    @Override
    protected void tickDeath() {
        this.deathTime++;
        this.setDeltaMovement(0.0, 0.15, 0.0);
        this.setPos(this.getX(), this.getY() + 0.15, this.getZ());
        if (this.level() instanceof ServerLevel level) {
            if (this.deathTime == 1) {
                this.bossBar.removeAllPlayers();
                this.blades.clear();
                this.bolts.clear();
                level.setWeatherParameters(12000, 0, false, false);
                level.playSound(null, this.blockPosition(), com.example.animalfolklore.registry.ModSounds.DRAGON_DEATH.get(), SoundSource.HOSTILE, 6.0f, 1.0f);
            }
            if (this.deathTime % 4 == 0) {
                for (BossPart part : this.parts) {
                    Vec3 c = part.getBoundingBox().getCenter();
                    level.sendParticles(ParticleTypes.CLOUD, c.x, c.y, c.z, 6, 1.0, 1.0, 1.0, 0.05);
                    level.sendParticles(ParticleTypes.END_ROD, c.x, c.y, c.z, 2, 1.0, 1.0, 1.0, 0.02);
                }
            }
            if (this.deathTime >= 100 && !this.isRemoved()) {
                this.remove(Entity.RemovalReason.KILLED);
            }
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level) {
            this.broadcast(level, Component.translatable("message.animalfolklore.azure_dragon_defeated").withStyle(ChatFormatting.AQUA));
        }
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (reason.shouldDestroy() && this.level() instanceof ServerLevel level && this.isStorm()) {
            level.setWeatherParameters(6000, 0, false, false);   // 어떻게 사라지든 뇌우를 거둔다
        }
        super.remove(reason);
        this.bossBar.removeAllPlayers();
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.ENDER_DRAGON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return com.example.animalfolklore.registry.ModSounds.DRAGON_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        return 1.2f + this.random.nextFloat() * 0.1f;
    }

    @Override
    protected float getSoundVolume() {
        return 6.0f;
    }
}
