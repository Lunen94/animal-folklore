package com.example.animalfolklore.entity;

import com.example.animalfolklore.combat.Cue;
import com.example.animalfolklore.registry.ModBlocks;
import com.example.animalfolklore.worldgen.BlackTortoiseTemplePiece;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 현무 (사방신, 북쪽·물) - 거대 보스. 뱀이 휘감은 거대한 거북 (몸길이 약 20블록).
 * 깊은 바다 밑 해저 신전의 제단에 공물을 바치면 북쪽 연못에서 솟아오른다.
 * <ul>
 *   <li>체력 1200, 방어 30, 방어 강도 20. 밀리지 않는다. 느리지만 단단하다.</li>
 *   <li><b>등딱지 숨기</b>: 3.5초 동안 머리·다리를 집어넣는다. 받는 피해 1/10, 때린 사람은 절반을 되돌려 받는다. 나오면서 충격파.</li>
 *   <li><b>해일 구르기</b>: 앞발을 들었다 내리찍어 바닥을 따라 퍼지는 물결 고리 (뛰어서 넘는다). 피해 14 + 밀침 + 느려짐.</li>
 *   <li><b>얼음 가시</b>: 상대 발밑에 서리가 맺히고 1.5초 뒤 얼음 가시가 솟는다. 피해 16 + 느려짐 II.</li>
 *   <li><b>뱀의 독니</b>: 등의 뱀이 고개를 쳐들었다가(1초) 겨눈 곳으로 길게 내리문다. 피해 12 + 독 II.</li>
 *   <li><b>2단계 (체력 절반 이하)</b>: 신전 안을 물로 가득 채운다(약 6초, 그동안 무적). 그 뒤로는 헤엄치며
 *       <b>소용돌이</b>(끌어당긴 뒤 물어뜯기 18), <b>돌진</b>(18), 독니 두 번, 얼음 가시를 쓴다.
 *       신전 안은 <b>혹한</b>: 1초마다 냉기 피해 2 (방어구 무시, 방한 장비로 막는다).</li>
 *   <li>쓰러지거나 떠나면 신전의 물이 빠진다. 아무도 없으면 1분 뒤 연못으로 돌아간다.</li>
 * </ul>
 */
public class BlackTortoiseEntity extends Monster implements BossPart.Host {
    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(BlackTortoiseEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_SWIMMING =
            SynchedEntityData.defineId(BlackTortoiseEntity.class, EntityDataSerializers.BOOLEAN);
    public static final int EMERGING = 0, ROAMING = 1, SHELL = 2, WAVE = 3, SPIKES = 4, SNAKE = 5,
            FLOODING = 6, WHIRLPOOL = 7, CHARGE = 8, RETURNING = 9, RESTING = 10, BREATH = 11;

    public static final ResourceKey<DamageType> FROST_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, com.example.animalfolklore.AnimalFolklore.id("black_tortoise_frost"));
    private static final int R = BlackTortoiseTemplePiece.R;
    private static final int H = BlackTortoiseTemplePiece.H;
    // 기본 공격 24: 약패턴 = 12, 소용돌이 = 큰 패턴 ×1.3, 돌진 ×1.5, 해일 구르기 ×1.4
    private static final float CONTACT_DAMAGE = 12.0f;
    private static final float WAVE_DAMAGE = 33.6f;
    private static final float SPIKE_DAMAGE = 12.0f;
    private static final float SNAKE_DAMAGE = 12.0f;
    private static final float BITE_DAMAGE = 31.2f;
    private static final float CHARGE_DAMAGE = 36.0f;
    private static final int CHARGE_WIND = 44;
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(15, 5);
    private final com.example.animalfolklore.arena.ArenaDevices devices = new com.example.animalfolklore.arena.ArenaDevices();
    /** 발악 1: 얼음 감옥 — 북쪽의 겨울 (체력 60%, 8초, 반칸형). 불·용암 3칸 안이나 높은 곳(6칸 위) */
    private final com.example.animalfolklore.combat.Desperation desp0 = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.black_tortoise.0", 0.6f, 8, com.example.animalfolklore.combat.Desperation.Kind.HALF, 52)
            .devices(this.devices, com.example.animalfolklore.arena.GimmickPadBlock.Kind.FIRE, com.example.animalfolklore.arena.GimmickPadBlock.Kind.HIGH)
            .onTick((l, b, left, total) -> { if (left % 3 == 0) l.sendParticles(ParticleTypes.SNOWFLAKE, b.getX(), b.getY() + 2, b.getZ(), 120, 26, 2, 26, 0.02); });
    /** 발악 2: 등딱지 대폭발 (체력 25%, 10초, 전멸형). 등딱지 위(12칸 위)나 땅속 방공호 */
    private final com.example.animalfolklore.combat.Desperation desp1 = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.black_tortoise.1", 0.25f, 10, com.example.animalfolklore.combat.Desperation.Kind.WIPE, 52)
            .devices(this.devices, com.example.animalfolklore.arena.GimmickPadBlock.Kind.SHELTER)
            .onTick((l, b, left, total) -> { if (left % 4 == 0) l.sendParticles(ParticleTypes.CLOUD, b.getX(), b.getY() + 4, b.getZ(), 40, 8, 4, 8, 0.05); })
            .onEnd((l, b, left, total) -> l.sendParticles(ParticleTypes.EXPLOSION_EMITTER, b.getX(), b.getY(), b.getZ(), 10, 16, 2, 16, 0));
    {
        this.desp0.safe(com.example.animalfolklore.combat.Desperation.nearHeat(3).or(com.example.animalfolklore.combat.Desperation.high(this.desp0, 6)));
        this.desp1.safe(com.example.animalfolklore.combat.Desperation.high(this.desp1, 12).or(com.example.animalfolklore.combat.Desperation.covered(3)));
    }
    private static final float FROST_AMOUNT = 2.0f;
    private static final int SPIKE_FUSE = 30;
    private static final float BREATH_DAMAGE = 4.0f;      // 0.25초마다
    private static final double BREATH_RANGE = 26.0;
    private static final int BREATH_WINDUP = 20;
    private static final int BREATH_TIME = 50;

    private final ServerBossEvent bossBar = new ServerBossEvent(Component.translatable("entity.animalfolklore.black_tortoise"),
            BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_10);
    private @Nullable BlockPos home;
    private boolean phaseTwo;
    private boolean flooded;
    private int floodLayer;          // 물이 차오른 높이 (0 = 아직)
    private int drainLayer = -1;     // 물을 빼는 중인 높이 (-1 = 안 뺌)
    private int stateTicks;
    private int idleTicks;
    private int attackCooldown = 60;
    private double waveRadius;
    private int strikes;
    private Vec3 aim = Vec3.ZERO;
    private final Set<UUID> hitOnce = new HashSet<>();
    private final List<Spike> spikes = new ArrayList<>();

    private record Spike(Vec3 pos, int height, int fuse) {}

    /** 연못에서 기어 나오는 중 (블록을 뚫고 비스듬히 올라온다). */
    private boolean climbing;

    // ---- 부위 히트박스 (모델 좌표: x 왼쪽+, y 아래+ (발 = 24), z 앞-) ----
    /** 뱀 몸의 마디 점 (BlackTortoiseModel.SNAKE 와 같다). */
    private static final float[][] SNAKE_POINTS = {
            {3, 16, 13}, {7, 14, 10}, {7.5f, 13, 4}, {5, 11, -1}, {0, 9.5f, -3}, {-5, 11, -4},
            {-7.5f, 13, -7}, {-7, 10, -11}, {-5, 6, -14}, {-2, 3.5f, -18}, {0, 4.5f, -22}};
    private static final float MODEL_UNIT = 10.0f * BossScale.TORTOISE / 16.0f;   // 렌더러가 10×1.3배로 키운다
    private final BossPart head;
    private final BossPart neck;
    private final BossPart shellTop;
    private final BossPart[] snakeParts = new BossPart[SNAKE_POINTS.length];
    private final BossPart snakeHeadPart;
    private final BossPart[] parts;

    public BlackTortoiseEntity(EntityType<? extends BlackTortoiseEntity> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        this.setPersistenceRequired();
        this.head = new BossPart(this, "head", 3.5f, 3.5f, 1.5f);          // 약점: 1.5배
        this.neck = new BossPart(this, "neck", 3.0f, 3.0f, 1.0f);
        this.shellTop = new BossPart(this, "shell_top", 6.5f, 3.0f, 1.0f);
        for (int i = 0; i < SNAKE_POINTS.length; i++) {
            this.snakeParts[i] = new BossPart(this, "snake_" + i, 2.0f, 2.0f, 1.0f);
        }
        this.snakeHeadPart = new BossPart(this, "snake_head", 2.5f, 2.5f, 1.25f);
        List<BossPart> all = new ArrayList<>(List.of(this.head, this.neck, this.shellTop));
        all.addAll(List.of(this.snakeParts));
        all.add(this.snakeHeadPart);
        this.parts = all.toArray(new BossPart[0]);
        this.setId(this.getId());
    }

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

    /** 모델 좌표의 한 점을 중심으로 부위를 놓는다. */
    private void placePart(BossPart part, float mx, float my, float mz) {
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double left = mx * MODEL_UNIT, forward = -mz * MODEL_UNIT, up = (24.0f - my) * MODEL_UNIT;
        double x = this.getX() + Mth.cos(yaw) * left - Mth.sin(yaw) * forward;
        double z = this.getZ() + Mth.sin(yaw) * left + Mth.cos(yaw) * forward;
        part.moveTo(new Vec3(x, this.getY() + up - part.getBbHeight() * 0.5, z));
    }

    /** 부위 히트박스를 모델(등딱지 숨기 포함)에 맞춰 옮긴다. 서버·클라이언트 둘 다. */
    private void tickParts() {
        boolean shell = this.getState() == SHELL || this.getState() == RESTING;
        float drop = shell ? 3.0f : 0.0f;
        float back = shell ? 5.0f : 0.0f;
        this.placePart(this.head, 0.0f, 16.5f + drop, -16.5f + back);
        this.placePart(this.neck, 0.0f, 17.0f + drop, -10.0f + back);
        this.placePart(this.shellTop, 0.0f, 11.5f + drop, 0.0f);
        for (int i = 0; i < SNAKE_POINTS.length; i++) {
            this.placePart(this.snakeParts[i], SNAKE_POINTS[i][0], SNAKE_POINTS[i][1] + drop, SNAKE_POINTS[i][2]);
        }
        this.placePart(this.snakeHeadPart, 0.0f, 9.0f + drop, -25.5f);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 2400.0)
                .add(Attributes.ARMOR, 28.0)
                .add(Attributes.ARMOR_TOUGHNESS, 16.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.ATTACK_DAMAGE, 24.0)
                .add(Attributes.FOLLOW_RANGE, 64.0)
                .add(Attributes.STEP_HEIGHT, 1.5)
                .add(Attributes.MOVEMENT_SPEED, 0.2);
    }

    // ------------------------------------------------------------------ 상태

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, EMERGING);
        builder.define(DATA_SWIMMING, false);
    }

    /** 2단계(분노)에 들어섰는가 (서버 전용, Jade 표시용). */
    public boolean isPhaseTwo() {
        return this.phaseTwo;
    }

    public int getState() {
        return this.entityData.get(DATA_STATE);
    }

    /** 물이 찬 신전에서 헤엄치는 중 (모델이 다리를 젓는다). */
    public boolean isSwimmingBoss() {
        return this.entityData.get(DATA_SWIMMING);
    }

    /** 상태가 시작된 뒤 지난 틱 (모델 애니메이션용, 서버에서만 정확). */
    public int getStateTicks() {
        return this.stateTicks;
    }

    private void setState(int state) {
        this.entityData.set(DATA_STATE, state);
        this.stateTicks = 0;
        this.hitOnce.clear();
    }

    /** 제단에서 불렸을 때: 이 제단의 신전을 지킨다. */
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
        output.putBoolean("Flooded", this.flooded);
        output.putInt("FloodLayer", this.floodLayer);
        output.putInt("DrainLayer", this.drainLayer);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        if (input.getInt("HomeX").isPresent()) {
            this.home = new BlockPos(input.getIntOr("HomeX", 0), input.getIntOr("HomeY", 0), input.getIntOr("HomeZ", 0));
        }
        this.phaseTwo = input.getBooleanOr("PhaseTwo", false);
        this.flooded = input.getBooleanOr("Flooded", false);
        this.floodLayer = input.getIntOr("FloodLayer", 0);
        this.drainLayer = input.getIntOr("DrainLayer", -1);
        if (this.hasCustomName()) {
            this.bossBar.setName(this.getDisplayName());
        }
        this.setState(this.phaseTwo && !this.flooded && this.floodLayer > 0 ? FLOODING : ROAMING);
    }

    @Override
    public boolean isNoGravity() {
        return true; // 중력은 직접 계산한다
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
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance effect) {
        // 신수의 저항: 움직임·이로운 효과·자기 영역(물·추위)은 막고, 나머지 해로운 효과는 걸린다
        return BossEffects.canAffect(this, effect, java.util.Set.of());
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
        // 움직임은 walkTowards / hold 가 직접 한다
    }

    // ------------------------------------------------------------------ 신전 기하

    private int floorY() {
        return this.home.getY() - 1;
    }

    private Vec3 center() {
        return new Vec3(this.home.getX() + 0.5, this.home.getY(), this.home.getZ() + 0.5);
    }

    private Vec3 poolCenter() {
        return this.center().add(0.0, 0.0, BlackTortoiseTemplePiece.POOL_DZ);
    }

    /** 진짜 신전 안에서 불렸는가 (그래야 물을 채우고 뺄 수 있다). */
    private boolean hasTemple(ServerLevel level) {
        return level.getBlockState(this.home).is(ModBlocks.BLACK_TORTOISE_ALTAR.get());
    }

    private boolean inArena(Entity e) {
        double dx = e.getX() - (this.home.getX() + 0.5), dz = e.getZ() - (this.home.getZ() + 0.5);
        return dx * dx + dz * dz <= (R + 3) * (R + 3) && e.getY() >= this.floorY() - 2 && e.getY() <= this.floorY() + H + 3;
    }

    /** 돔 안쪽으로 목표 지점을 당긴다 (거북이 벽에 끼지 않게). */
    private Vec3 clampArena(Vec3 p) {
        Vec3 c = this.center();
        double dx = p.x - c.x, dz = p.z - c.z;
        double d = Math.sqrt(dx * dx + dz * dz);
        double max = R - 9.0;
        if (d > max) {
            dx *= max / d;
            dz *= max / d;
        }
        double x = c.x + dx, z = c.z + dz;
        if (!this.flooded) {
            // 물이 차기 전에는 북쪽 연못에 빠지지 않게 가장자리 밖으로
            Vec3 pc = this.poolCenter();
            double px = x - pc.x, pz = z - pc.z, pd = Math.sqrt(px * px + pz * pz);
            double min = BlackTortoiseTemplePiece.POOL_R + 6.0;
            if (pd < min) {
                if (pd < 0.01) {
                    px = 0.0;
                    pz = 1.0;
                    pd = 1.0;
                }
                x = pc.x + px / pd * min;
                z = pc.z + pz / pd * min;
            }
        }
        double y = Mth.clamp(p.y, this.floorY() + 1.0, this.floorY() + H - 10.0);
        return new Vec3(x, y, z);
    }

    // ------------------------------------------------------------------ 매 틱

    @Override
    public void aiStep() {
        super.aiStep();
        this.tickParts();
        if (this.level().isClientSide()) {
            this.clientEffects();
            return;
        }
        ServerLevel level = (ServerLevel) this.level();
        if (this.home == null) {
            this.home = this.blockPosition();
        }
        this.tickDrain(level);
        if (!this.isAlive()) {
            return;
        }
        this.stateTicks++;
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        this.entityData.set(DATA_SWIMMING, this.flooded && this.isInWater());
        if (this.floodLayer == 0 && !this.flooded && this.hasTemple(level)) this.devices.tick(level, this, com.example.animalfolklore.arena.ArenaDevices.Layout.DOME, this.home);
        this.updateBossBar(level);
        this.updateTarget(level);
        this.tickSpikes(level);
        if (this.getState() != EMERGING && this.getState() != RETURNING && !this.flooded && !this.climbing
                && this.getY() < this.floorY() + 0.5 && this.hasTemple(level)) {
            this.climbing = true; // 연못에 빠졌다
        }
        if (this.climbing) {
            this.tickClimb(level);
            if (this.phaseTwo) {
                this.tickFrost(level);
            }
            return;
        }
        if (!this.phaseTwo && this.getState() != EMERGING && this.getHealth() < this.getMaxHealth() * 0.5f) {
            this.enterPhaseTwo(level);
        }
        if (BossEffects.isStunned(this)) {
            this.stateTicks--; // 기절: 하던 일이 멈춘다 (시간도 흐르지 않는다)
        } else if (this.getTarget() != null && this.getState() == ROAMING && (this.desp0.tick(level, this) || this.desp1.tick(level, this))) {
            this.stateTicks = 0;   // 발악 중
        } else
        switch (this.getState()) {
            case EMERGING -> this.tickEmerging(level);
            case SHELL -> this.tickShell(level);
            case WAVE -> this.tickWave(level);
            case SPIKES -> this.tickSpikesState(level);
            case SNAKE -> this.tickSnake(level);
            case FLOODING -> this.tickFlooding(level);
            case WHIRLPOOL -> this.tickWhirlpool(level);
            case CHARGE -> this.tickCharge(level);
            case RETURNING -> this.tickReturning(level);
            case RESTING -> this.tickResting(level);
            case BREATH -> this.tickBreath(level);
            default -> this.tickRoaming(level);
        }
        if (this.phaseTwo && this.getState() != FLOODING && this.getState() != RETURNING) {
            this.tickFrost(level);
        }
        if (this.tickCount % 10 == 0 && this.getState() != EMERGING && this.getState() != SHELL) {
            this.contactDamage(level);
        }
    }

    private int lastClientState = -1;
    private int clientStateAge;

    /** 클라이언트: 지금 상태가 된 뒤 지난 틱 (모델 애니메이션용). */
    public int getClientStateAge() {
        return this.clientStateAge;
    }

    private void clientEffects() {
        if (this.getState() != this.lastClientState) {
            this.lastClientState = this.getState();
            this.clientStateAge = 0;
        } else {
            this.clientStateAge++;
        }
        if (this.random.nextInt(4) == 0) {
            this.level().addParticle(ParticleTypes.SNOWFLAKE, this.getRandomX(1.0), this.getY() + this.random.nextDouble() * 5.0,
                    this.getRandomZ(1.0), 0.0, -0.02, 0.0);
        }
    }

    private boolean swimming() {
        return this.flooded && this.isInWater();
    }

    /** 땅에서는 걷고(중력), 물이 찬 뒤에는 헤엄친다. */
    void walkTowards(Vec3 to, double speed) {
        Vec3 diff = to.subtract(this.position());
        Vec3 cur = this.getDeltaMovement();
        Vec3 motion;
        if (this.swimming()) {
            double dist = diff.length();
            Vec3 wanted = dist < 0.5 ? Vec3.ZERO : diff.scale(Math.min(speed, dist) / dist);
            motion = cur.lerp(wanted, 0.08);
        } else {
            Vec3 flat = new Vec3(diff.x, 0.0, diff.z);
            double dist = flat.length();
            Vec3 wanted = dist < 0.5 ? Vec3.ZERO : flat.scale(Math.min(speed, dist) / dist);
            motion = new Vec3(Mth.lerp(0.15, cur.x, wanted.x), this.onGround() ? -0.1 : Math.max(-1.5, cur.y - 0.08), Mth.lerp(0.15, cur.z, wanted.z));
        }
        this.setDeltaMovement(motion);
        Vec3 from = this.position();
        this.move(MoverType.SELF, motion);
        BossScale.stride(this, from, motion);
        if (motion.horizontalDistanceSqr() > 0.0004) {
            this.faceYaw((float) (Mth.atan2(motion.z, motion.x) * Mth.RAD_TO_DEG) - 90.0f, 0.06f);
        }
    }

    /** 그 자리에 버틴다 (중력·물 속 감속만). */
    private void hold() {
        Vec3 cur = this.getDeltaMovement();
        Vec3 motion = this.swimming() ? cur.scale(0.8)
                : new Vec3(cur.x * 0.6, this.onGround() ? -0.1 : Math.max(-1.5, cur.y - 0.08), cur.z * 0.6);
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

    /** 뱀 머리가 있는 곳 (등 위로 솟아 거북 머리 앞에서 마주 본다). */
    private Vec3 snakeHead() {
        return this.snakeHeadPart.getBoundingBox().getCenter();
    }

    private Vec3 turtleHead() {
        return this.head.getBoundingBox().getCenter();
    }

    private void updateTarget(ServerLevel level) {
        LivingEntity target = this.getTarget();
        if (target != null && (!target.isAlive() || !this.inArena(target)
                || target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            this.setTarget(null);
        }
        if (this.getTarget() == null && this.tickCount % 20 == 0) {
            LivingEntity attacker = this.getLastHurtByMob();
            if (attacker != null && attacker.isAlive() && this.inArena(attacker)) {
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
        return level.getEntitiesOfClass(Player.class, new AABB(this.home).inflate(R + 4, H + 4, R + 4),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && this.inArena(p));
    }

    private List<LivingEntity> arenaVictims(ServerLevel level) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(this.home).inflate(R + 4, H + 4, R + 4),
                e -> e != this && e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())) && this.inArena(e));
    }

    // ------------------------------------------------------------------ 등장 · 배회 · 퇴장

    private void tickEmerging(ServerLevel level) {
        this.noPhysics = true;
        this.setDeltaMovement(0.0, 0.08, 0.0);
        this.setPos(this.getX(), this.getY() + 0.08, this.getZ());
        if (this.tickCount % 4 == 0) {
            level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.floorY() + 1.2, this.getZ(), 40, 4.0, 0.2, 4.0, 0.2);
            level.sendParticles(ParticleTypes.BUBBLE_POP, this.getX(), this.floorY() + 1.0, this.getZ(), 20, 4.0, 0.2, 4.0, 0.05);
        }
        if (this.getY() >= this.floorY() + 1.0) {
            this.setPos(this.getX(), this.floorY() + 1.0, this.getZ());
            this.roar(level);
            this.climbing = true; // 연못 밖(남쪽, 제단 쪽)으로 걸어 나온다
            this.setState(ROAMING);
            this.attackCooldown = 60;
        }
    }

    /** 연못 밖 남쪽으로 비스듬히 올라온다. */
    private void tickClimb(ServerLevel level) {
        this.noPhysics = true;
        Vec3 pc = this.poolCenter();
        double px = this.getX() - pc.x, pz = this.getZ() - pc.z, pd = Math.sqrt(px * px + pz * pz);
        if (pd < 0.5) {
            px = 0.0;
            pz = 1.0;
            pd = 1.0;
        }
        double min = BlackTortoiseTemplePiece.POOL_R + 6.0;
        double nx = this.getX(), nz = this.getZ();
        if (pd < min) {
            nx += px / pd * 0.25;
            nz += pz / pd * 0.25;
            this.faceYaw((float) (Mth.atan2(pz, px) * Mth.RAD_TO_DEG) - 90.0f, 0.1f);
        }
        double ny = Math.min(this.floorY() + 1.0, this.getY() + 0.12);
        this.setDeltaMovement(Vec3.ZERO);
        this.setPos(nx, ny, nz);
        if (this.tickCount % 4 == 0) {
            level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.floorY() + 1.2, this.getZ(), 30, 4.0, 0.2, 4.0, 0.2);
        }
        if (pd >= min && ny >= this.floorY() + 1.0) {
            this.noPhysics = false;
            this.climbing = false;
        }
    }

    private void tickRoaming(ServerLevel level) {
        LivingEntity target = this.getTarget();
        if (target == null) {
            if (this.idleTicks > 40) {
                this.setState(RESTING); // 노릴 상대가 없으면 등딱지에 숨어 버틴다
                return;
            }
            this.walkTowards(this.clampArena(this.center()), 0.12);
            return;
        }
        double dist = this.distanceTo(target);
        if (dist > 11.0 * BossScale.TORTOISE) {
            this.walkTowards(this.clampArena(target.position()), this.swimming() ? 0.35 : 0.18);
        } else {
            this.hold();
            this.faceTowards(target.position(), 0.08f);
        }
        if (this.attackCooldown <= 0) {
            float roll = this.random.nextFloat();
            if (this.bigGate.ready(this.tickCount)) {   // 큰 패턴: 해일 구르기 / 소용돌이·돌진(물에 잠긴 2단계)
                this.bigGate.bigUsed(this.tickCount);
                this.setState(this.phaseTwo && this.flooded ? (roll < 0.5f ? WHIRLPOOL : CHARGE) : WAVE);
            } else {
                this.bigGate.weakUsed();
                if (dist >= 13.0 && roll < 0.45f) {
                    this.setState(BREATH); // 멀리 있는 상대에겐 냉기 숨결
                } else {
                    float r2 = this.random.nextFloat();
                    this.setState(r2 < 0.3f ? SPIKES : r2 < 0.6f ? SNAKE : r2 < 0.8f ? BREATH : SHELL);
                }
            }
            this.strikes = 0;
        }
    }

    private void endAttack(int cooldown) {
        this.attackCooldown = this.phaseTwo ? cooldown * 2 / 3 : cooldown;
        this.setState(ROAMING);
    }

    /**
     * 쉬기: 등딱지에 숨는다. 받는 피해 1/20, 용암·불·가시·폭발 같은 주변 피해는 받지 않는다.
     * 노릴 상대가 생기면 나온다. 1분 동안 아무도 없으면 연못으로 돌아간다.
     */
    private void tickResting(ServerLevel level) {
        this.hold();
        if (this.stateTicks == 1) {
            this.playSound(SoundEvents.SHULKER_CLOSE, 4.0f, 0.5f);
        }
        if (this.getTarget() != null) {
            this.playSound(SoundEvents.SHULKER_OPEN, 4.0f, 0.5f);
            this.attackCooldown = 30;
            this.setState(ROAMING);
            return;
        }
        if (this.idleTicks > 1200) {
            this.setState(RETURNING);
            if (this.flooded || this.floodLayer > 0) {
                this.drainLayer = H;
            }
            return;
        }
        if (this.stateTicks % 40 == 0) {
            level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 4.0, this.getZ(), 15, 4.0, 1.5, 4.0, 0.01);
        }
    }

    private void tickReturning(ServerLevel level) {
        Vec3 pool = this.poolCenter();
        Vec3 flat = new Vec3(pool.x - this.getX(), 0.0, pool.z - this.getZ());
        if (flat.length() > 1.5 && this.stateTicks < 400) {
            this.walkTowards(new Vec3(pool.x, this.floorY() + 1.0, pool.z), 0.2);
            return;
        }
        // 연못 속으로 가라앉는다
        this.noPhysics = true;
        this.setPos(this.getX(), this.getY() - 0.06, this.getZ());
        if (this.tickCount % 4 == 0) {
            level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.floorY() + 1.2, this.getZ(), 30, 4.0, 0.2, 4.0, 0.2);
        }
        if (this.getY() < this.floorY() - 8 && this.drainLayer < 0) {
            this.bossBar.removeAllPlayers();
            this.discard();
        }
    }

    // ------------------------------------------------------------------ 1단계 기술

    /** 등딱지 숨기: 3.5초 동안 숨어 피해를 1/10로 받고 되돌린다. 나오면서 충격파. */
    private void tickShell(ServerLevel level) {
        this.hold();
        if (this.stateTicks == 1) {
            this.playSound(SoundEvents.SHULKER_CLOSE, 4.0f, 0.5f);
        }
        if (this.stateTicks == 40) Cue.circle(level, this, 10.0, 30, Cue.WATER);
        if (this.stateTicks % 10 == 0) {
            level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 3.0, this.getZ(), 20, 4.0, 2.0, 4.0, 0.02);
        }
        if (this.stateTicks >= 70) {
            this.playSound(SoundEvents.SHULKER_OPEN, 4.0f, 0.5f);
            this.shockwave(level, this.position(), 10.0, 10.0f);
            this.endAttack(70);
        }
    }

    /** 해일 구르기: 1초 동안 앞발을 들었다 내리찍고, 바닥을 따라 물결 고리가 퍼진다. */
    private void tickWave(ServerLevel level) {
        this.hold();
        LivingEntity target = this.getTarget();
        if (target != null && this.stateTicks < 20) {
            this.faceTowards(target.position(), 0.1f);
        }
        if (this.stateTicks == 1) {
            Cue.circle(level, this, 6.0, 20, Cue.WATER);
            Cue.warn(level, this, true);
        }
        if (this.stateTicks < 20) {
            if (this.stateTicks % 4 == 0) {
                level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.3, this.getZ(), 12, 4.0, 0.1, 4.0, 0.02);
            }
            return;
        }
        if (this.stateTicks == 20) {
            this.waveRadius = 4.0;
            Cue.wave(level, this, new Vec3(this.getX(), this.floorY() + 1.0, this.getZ()), 4.0, R, Math.max(1, (int) ((R - 4.0) / 0.9)), Cue.WATER, 1.6f);
            level.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 4.0f, 0.5f);
            level.playSound(null, this.blockPosition(), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 4.0f, 0.6f);
        }
        this.waveRadius += 0.9;
        double fy = this.floorY() + 1.0;
        for (int i = 0; i < 32; i++) {
            double a = i * Math.PI * 2.0 / 32.0;
            double x = this.getX() + Math.cos(a) * this.waveRadius, z = this.getZ() + Math.sin(a) * this.waveRadius;
            level.sendParticles(ParticleTypes.SPLASH, x, fy + 0.2, z, 4, 0.3, 0.3, 0.3, 0.1);
            if (i % 4 == 0) {
                level.sendParticles(ParticleTypes.CLOUD, x, fy + 0.4, z, 1, 0.2, 0.2, 0.2, 0.01);
            }
        }
        for (LivingEntity hit : this.arenaVictims(level)) {
            double d = Math.sqrt(hit.distanceToSqr(this.getX(), hit.getY(), this.getZ()));
            if (Math.abs(d - this.waveRadius) > 1.3 || hit.getY() > fy + 0.6 || this.hitOnce.contains(hit.getUUID())) {
                continue; // 뛰어서 넘으면 피한다
            }
            this.hitOnce.add(hit.getUUID());
            if (hit.hurtServer(level, com.example.animalfolklore.combat.BossElement.WATER.by(level, this), WAVE_DAMAGE)) {
                Vec3 out = hit.position().subtract(this.position()).normalize();
                hit.push(out.x * 1.4, 0.5, out.z * 1.4);
                hit.hurtMarked = true;
                hit.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1));
            }
        }
        if (this.waveRadius > R) {
            this.endAttack(70);
        }
    }

    /**
     * 냉기 숨결: 1초 동안 입에 서리를 모은 뒤 2.5초 동안 상대 쪽으로 얼음 숨결을 뿜는다 (사거리 26, 원뿔).
     * 뿜는 동안 고개를 천천히 돌려 따라오므로 옆으로 크게 돌면 벗어날 수 있다.
     * 0.25초마다 피해 4 + 느려짐 II + 얼어붙음. 방한 장비 한 부위마다 피해 -25%.
     */
    private void tickBreath(ServerLevel level) {
        this.hold();
        LivingEntity target = this.getTarget();
        int t = this.stateTicks;
        Vec3 mouth = this.turtleHead();
        if (target != null) {
            Vec3 want = target.getEyePosition().subtract(mouth).normalize();
            this.aim = this.aim.equals(Vec3.ZERO) || t <= 1 ? want : this.aim.lerp(want, t < BREATH_WINDUP ? 0.3 : 0.06).normalize();
            this.faceTowards(target.position(), t < BREATH_WINDUP ? 0.15f : 0.04f);
        }
        if (t < BREATH_WINDUP) {
            if (t == 1) {
                this.playSound(SoundEvents.POWDER_SNOW_STEP, 5.0f, 0.4f);
                Cue.cone(level, this, this.getY(), BREATH_RANGE, 11.0, BREATH_WINDUP, BREATH_TIME, Cue.WATER);
            }
            level.sendParticles(ParticleTypes.SNOWFLAKE, mouth.x, mouth.y, mouth.z, 6, 0.8, 0.6, 0.8, 0.02);
            level.sendParticles(ParticleTypes.CLOUD, mouth.x, mouth.y, mouth.z, 2, 0.5, 0.4, 0.5, 0.0);
            return;
        }
        if (t >= BREATH_WINDUP + BREATH_TIME || this.aim.equals(Vec3.ZERO)) {
            this.aim = Vec3.ZERO;
            this.endAttack(70);
            return;
        }
        if (t % 6 == 0) {
            this.playSound(SoundEvents.POWDER_SNOW_BREAK, 4.0f, 0.5f);
        }
        // 숨결 줄기: 입에서 멀어질수록 넓어지는 서리 원뿔
        BlockParticleOption ice = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState());
        for (int i = 1; i <= 13; i++) {
            double d = i * 2.0;
            Vec3 p = mouth.add(this.aim.scale(d));
            double w = 0.3 + d * 0.12;
            level.sendParticles(ParticleTypes.SNOWFLAKE, p.x, p.y, p.z, 4, w, w, w, 0.03);
            level.sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 1, w * 0.6, w * 0.6, w * 0.6, 0.01);
            if (i % 3 == 0) {
                level.sendParticles(ice, p.x, p.y, p.z, 2, w * 0.5, w * 0.5, w * 0.5, 0.0);
            }
        }
        if (t % 5 != 0) {
            return;
        }
        AABB box = new AABB(mouth, mouth.add(this.aim.scale(BREATH_RANGE))).inflate(4.0);
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != this && e.isAlive())) {
            Vec3 to = hit.getBoundingBox().getCenter().subtract(mouth);
            double along = to.dot(this.aim);
            if (along < 0.0 || along > BREATH_RANGE) {
                continue;
            }
            double off = to.subtract(this.aim.scale(along)).length();
            if (off > 1.2 + along * 0.12 + hit.getBbWidth() * 0.5) {
                continue; // 원뿔 밖
            }
            if (hit.hurtServer(level, com.example.animalfolklore.combat.BossElement.FROST.by(level, this), BREATH_DAMAGE)) {
                hit.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1));
                if (!hit.getType().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES)) {
                    hit.setTicksFrozen(Math.min(hit.getTicksFrozen() + 25, 130));
                }
            }
        }
    }

    /** 얼음 가시: 상대마다 발밑과 주변에 가시 셋. */
    private void tickSpikesState(ServerLevel level) {
        this.hold();
        if (this.stateTicks == 5) {
            this.playSound(SoundEvents.GLASS_BREAK, 4.0f, 0.4f);
            for (Player p : this.arenaPlayers(level)) {
                int height = this.flooded ? 9 : 5;
                this.spikes.add(new Spike(new Vec3(p.getX(), this.floorY() + 1.0, p.getZ()), height, SPIKE_FUSE));
                for (int i = 0; i < 2; i++) {
                    double ox = (this.random.nextDouble() - 0.5) * 7.0, oz = (this.random.nextDouble() - 0.5) * 7.0;
                    this.spikes.add(new Spike(new Vec3(p.getX() + ox, this.floorY() + 1.0, p.getZ() + oz), height, SPIKE_FUSE + 6 + i * 6));
                }
            }
        }
        if (this.stateTicks == 5) for (Spike s : this.spikes) Cue.circle(level, this, s.pos(), 1.9, s.fuse(), Cue.WATER);
        if (this.stateTicks >= 30) {
            this.endAttack(60);
        }
    }

    private void tickSpikes(ServerLevel level) {
        if (this.spikes.isEmpty()) {
            return;
        }
        BlockParticleOption ice = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState());
        List<Spike> next = new ArrayList<>();
        for (Spike s : this.spikes) {
            int fuse = s.fuse() - 1;
            if (fuse > 0) {
                if (fuse % 4 == 0) {   // 예고: 바닥에 서리가 맺힌다
                    level.sendParticles(ParticleTypes.SNOWFLAKE, s.pos().x, s.pos().y + 0.1, s.pos().z, 6, 0.8, 0.05, 0.8, 0.0);
                    level.sendParticles(ice, s.pos().x, s.pos().y + 0.1, s.pos().z, 4, 0.6, 0.05, 0.6, 0.0);
                }
                next.add(new Spike(s.pos(), s.height(), fuse));
                continue;
            }
            // 얼음 가시가 솟는다
            for (int h = 0; h < s.height(); h++) {
                level.sendParticles(ice, s.pos().x, s.pos().y + h, s.pos().z, 12, 0.4 * (1.0 - h / (double) s.height()), 0.4, 0.4 * (1.0 - h / (double) s.height()), 0.1);
            }
            level.sendParticles(ParticleTypes.SNOWFLAKE, s.pos().x, s.pos().y + s.height() * 0.5, s.pos().z, 20, 0.5, s.height() * 0.4, 0.5, 0.05);
            level.playSound(null, BlockPos.containing(s.pos()), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.5f, 0.6f);
            AABB box = new AABB(s.pos().x - 1.8, s.pos().y - 0.5, s.pos().z - 1.8, s.pos().x + 1.8, s.pos().y + s.height(), s.pos().z + 1.8);
            for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != this && e.isAlive())) {
                if (hit.hurtServer(level, com.example.animalfolklore.combat.BossElement.FROST.by(level, this), SPIKE_DAMAGE)) {
                    hit.push(0.0, 0.7, 0.0);
                    hit.hurtMarked = true;
                    hit.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
                }
            }
        }
        this.spikes.clear();
        this.spikes.addAll(next);
    }

    /** 뱀의 독니: 1초 동안 고개를 쳐들고, 0.3초 전에 겨눈 곳을 따라 길게 내리문다. 2단계에선 두 번. */
    private void tickSnake(ServerLevel level) {
        this.hold();
        LivingEntity target = this.getTarget();
        int t = this.stateTicks;
        if (t == 1) {
            this.playSound(SoundEvents.CAT_HISS, 5.0f, 0.4f);
        }
        if (target != null && t < 20) {
            this.faceTowards(target.position(), 0.1f);
        }
        if (target != null && t == 8) {   // 겨눈 곳이 굳는다: 0.6초 안에 줄 밖으로
            this.aim = target.getEyePosition();
            Vec3 from = this.snakeHead(), dir = this.aim.subtract(from);
            Cue.line(level, this, new Vec3(from.x, target.getY(), from.z), dir, Math.min(26.0, dir.multiply(1, 0, 1).length() + 4.0), 3.4, 12, Cue.POISON);
        }
        if (t == 20 && !this.aim.equals(Vec3.ZERO)) {
            Vec3 from = this.snakeHead();
            Vec3 dir = this.aim.subtract(from);
            double len = Math.min(26.0, dir.length() + 4.0);
            Vec3 to = from.add(dir.normalize().scale(len));
            for (int i = 0; i <= (int) (len * 2); i++) {
                Vec3 p = from.add(to.subtract(from).scale(i / (len * 2)));
                level.sendParticles(ParticleTypes.SQUID_INK, p.x, p.y, p.z, 2, 0.1, 0.1, 0.1, 0.01);
                level.sendParticles(ParticleTypes.ITEM_SLIME, p.x, p.y, p.z, 1, 0.1, 0.1, 0.1, 0.0);
            }
            this.playSound(SoundEvents.EVOKER_FANGS_ATTACK, 4.0f, 0.6f);
            for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(2.0), e -> e != this && e.isAlive())) {
                if (distanceToSegment(hit.getBoundingBox().getCenter(), from, to) < 1.6 + hit.getBbWidth() * 0.5
                        && hit.hurtServer(level, this.damageSources().mobAttack(this), SNAKE_DAMAGE)) {
                    hit.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 1));
                }
            }
            this.strikes++;
        }
        if (t >= 30) {
            if (this.phaseTwo && this.strikes < 2) {
                this.stateTicks = 4;
                this.aim = Vec3.ZERO;
            } else {
                this.endAttack(60);
            }
        }
    }

    private static double distanceToSegment(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double t = Mth.clamp(p.subtract(a).dot(ab) / Math.max(1.0e-6, ab.lengthSqr()), 0.0, 1.0);
        return p.distanceTo(a.add(ab.scale(t)));
    }

    // ------------------------------------------------------------------ 2단계

    private void enterPhaseTwo(ServerLevel level) {
        this.phaseTwo = true;
        this.spikes.clear();
        this.roar(level);
        if (this.hasTemple(level)) {
            this.floodLayer = 0;
            this.setState(FLOODING);
            this.broadcast(level, Component.translatable("message.animalfolklore.black_tortoise_flood").withStyle(ChatFormatting.AQUA));
        } else {
            this.flooded = true; // 신전 밖(생성 알)이면 물을 채우지 않고 바로 2단계
            this.setState(ROAMING);
            this.broadcast(level, Component.translatable("message.animalfolklore.black_tortoise_phase_two").withStyle(ChatFormatting.AQUA));
        }
    }

    /** 신전 안을 아래부터 물로 채운다 (5틱마다 한 층, 그동안 무적). */
    private void tickFlooding(ServerLevel level) {
        this.hold();
        if (this.stateTicks % 5 != 0) {
            return;
        }
        this.floodLayer++;
        this.setLayer(level, this.floodLayer, true);
        if (this.floodLayer % 3 == 0) {
            level.playSound(null, this.home.above(this.floodLayer), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 4.0f, 0.5f);
        }
        if (this.floodLayer >= H) {
            this.flooded = true;
            this.roar(level);
            this.broadcast(level, Component.translatable("message.animalfolklore.black_tortoise_phase_two").withStyle(ChatFormatting.AQUA));
            this.setState(ROAMING);
            this.attackCooldown = 40;
        }
    }

    /** 물을 뺀다: 위층부터 한 틱에 한 층. */
    private void tickDrain(ServerLevel level) {
        if (this.drainLayer < 0 || this.home == null) {
            return;
        }
        if (this.drainLayer >= 1 && this.hasTemple(level)) {
            this.setLayer(level, this.drainLayer, false);
        }
        this.drainLayer--;
        if (this.drainLayer < 1) {
            this.drainLayer = -1;
            this.flooded = false;
            this.floodLayer = 0;
        }
    }

    private void drainAll(ServerLevel level) {
        if (this.home == null || !this.hasTemple(level) || (!this.flooded && this.floodLayer == 0 && this.drainLayer < 0)) {
            return;
        }
        for (int dy = H; dy >= 1; dy--) {
            this.setLayer(level, dy, false);
        }
        this.drainLayer = -1;
        this.flooded = false;
        this.floodLayer = 0;
    }

    /** 돔 안 한 층(바닥 위 dy)을 물로 채우거나(true) 비운다(false). 문·통로 아래쪽 물도 함께 뺀다. */
    private void setLayer(ServerLevel level, int dy, boolean fill) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int cx = this.home.getX(), cz = this.home.getZ(), y = this.floorY() + dy;
        for (int dx = -R; dx <= R; dx++) {
            for (int dz = -R; dz <= BlackTortoiseTemplePiece.R + 5; dz++) {
                boolean dome = BlackTortoiseTemplePiece.insideDome(dx, dy, dz);
                boolean door = Math.abs(dx) <= 1 && dz >= R - 4 && dz <= R + 4 && dy <= 4;
                if (!dome && !(door && !fill)) {
                    continue;
                }
                pos.set(cx + dx, y, cz + dz);
                var state = level.getBlockState(pos);
                if (fill && dome && state.isAir()) {
                    level.setBlock(pos, Blocks.WATER.defaultBlockState(), 2);
                } else if (!fill && state.getFluidState().is(FluidTags.WATER) && state.is(Blocks.WATER)) {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
        if (fill) {
            for (int i = 0; i < 16; i++) {
                double a = this.random.nextDouble() * Math.PI * 2.0, r = this.random.nextDouble() * (R - 4);
                level.sendParticles(ParticleTypes.SPLASH, cx + 0.5 + Math.cos(a) * r, y + 1.0, cz + 0.5 + Math.sin(a) * r, 6, 0.5, 0.1, 0.5, 0.1);
            }
        }
    }

    /** 소용돌이: 4.5초 동안 신전 안의 모두를 끌어당긴 뒤 크게 물어뜯는다. */
    private void tickWhirlpool(ServerLevel level) {
        this.walkTowards(this.clampArena(this.center().add(0.0, 4.0, 0.0)), 0.25);
        int t = this.stateTicks;
        if (t == 1) {
            this.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 4.0f, 0.6f);
        }
        if (t == 40) Cue.circle(level, this, this.turtleHead(), 7.0, 30, Cue.DANGER);
        if (t >= 10 && t < 70) {
            for (LivingEntity hit : this.arenaVictims(level)) {
                Vec3 to = this.turtleHead().subtract(hit.position());
                double d = to.length();
                if (d < 2.0) {
                    continue;
                }
                Vec3 tangent = new Vec3(-to.z, 0.0, to.x).normalize().scale(0.03);
                hit.push(to.x / d * 0.07 + tangent.x, to.y / d * 0.05, to.z / d * 0.07 + tangent.z);
                hit.hurtMarked = true;
            }
            for (int i = 0; i < 24; i++) {
                double a = (t * 0.3 + i * Math.PI * 2.0 / 24.0), r = 4.0 + (i % 6) * 4.0;
                level.sendParticles(ParticleTypes.BUBBLE, this.getX() + Math.cos(a) * r, this.getY() + 2.0 + (i % 4), this.getZ() + Math.sin(a) * r,
                        2, 0.2, 0.2, 0.2, 0.02);
            }
        }
        if (t == 70) {
            Vec3 head = this.turtleHead();
            Cue.impact(level, this, head, 7.0, 1.5f, Cue.WATER);
            this.playSound(SoundEvents.EVOKER_FANGS_ATTACK, 5.0f, 0.4f);
            level.sendParticles(ParticleTypes.SPLASH, head.x, head.y, head.z, 80, 3.0, 2.0, 3.0, 0.3);
            for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, new AABB(BlockPos.containing(head)).inflate(7.0), e -> e != this && e.isAlive())) {
                if (hit.position().distanceTo(head) <= 7.0 && hit.hurtServer(level, this.damageSources().mobAttack(this), BITE_DAMAGE)) {
                    Vec3 out = hit.position().subtract(head).normalize();
                    hit.push(out.x * 1.5, 0.6, out.z * 1.5);
                    hit.hurtMarked = true;
                }
            }
        }
        if (t >= 90) {
            this.endAttack(60);
        }
    }

    /** 돌진: 2.2초 겨눈 뒤(앞의 1.2초만 상대를 따라 돌고, 그 뒤로는 방향이 정해진다) 물살을 가르며 들이받는다. */
    private void tickCharge(ServerLevel level) {
        LivingEntity target = this.getTarget();
        int t = this.stateTicks;
        if (t == 1) {
            Cue.line(level, this, this.getY(), 32.0, this.getBbWidth() + 2.0, CHARGE_WIND, 0, Cue.DANGER);
            Cue.warn(level, this, true);
        }
        if (t < CHARGE_WIND) {
            this.hold();
            if (target != null && t <= CHARGE_WIND - 20) {
                this.faceTowards(target.position(), 0.2f);
                this.aim = target.position().add(0.0, 1.0, 0.0).subtract(this.position()).normalize();
            }
            level.sendParticles(ParticleTypes.BUBBLE, this.getX(), this.getY() + 2.0, this.getZ(), 10, 3.0, 2.0, 3.0, 0.1);
            return;
        }
        if (t == CHARGE_WIND) {
            this.playSound(SoundEvents.RAVAGER_ROAR, 5.0f, 0.5f);
        }
        Vec3 motion = this.aim.scale(1.1);
        this.setDeltaMovement(motion);
        Vec3 from = this.position();
        this.move(MoverType.SELF, motion);
        BossScale.stride(this, from, motion);
        level.sendParticles(ParticleTypes.BUBBLE, this.getX(), this.getY() + 2.0, this.getZ(), 20, 3.0, 2.0, 3.0, 0.1);
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(1.0), e -> e != this && e.isAlive())) {
            if (this.hitOnce.add(hit.getUUID()) && hit.hurtServer(level, this.damageSources().mobAttack(this), CHARGE_DAMAGE)) {
                hit.push(this.aim.x * 1.8, 0.6, this.aim.z * 1.8);
                hit.hurtMarked = true;
            }
        }
        Vec3 c = this.center();
        double fromCenter = Math.sqrt(Math.pow(this.getX() - c.x, 2) + Math.pow(this.getZ() - c.z, 2));
        if (t > CHARGE_WIND + 30 || this.verticalCollision || fromCenter > R - 7) {
            this.setDeltaMovement(Vec3.ZERO);
            this.endAttack(50);
        }
    }

    /** 혹한: 2단계 동안 신전 안 모두에게 1초마다 냉기 피해. 방한 장비 한 부위면 절반, 두 부위면 막힌다. */
    private void tickFrost(ServerLevel level) {
        if (this.tickCount % 20 != 0) {
            return;
        }
        DamageSource frost = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(FROST_DAMAGE), this);
        for (LivingEntity hit : this.arenaVictims(level)) {
            if (hit.getType().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES)) {
                level.sendParticles(ParticleTypes.CLOUD, hit.getX(), hit.getY() + hit.getBbHeight() * 0.5, hit.getZ(), 2, 0.3, 0.3, 0.3, 0.0);
                continue;
            }
            if (hit.hurtServer(level, frost, FROST_AMOUNT)) {
                hit.setTicksFrozen(Math.max(hit.getTicksFrozen(), 110));
                level.sendParticles(ParticleTypes.SNOWFLAKE, hit.getX(), hit.getY() + hit.getBbHeight() * 0.5, hit.getZ(), 8, 0.3, 0.4, 0.3, 0.02);
            }
        }
    }

    // ------------------------------------------------------------------ 공통

    private void shockwave(ServerLevel level, Vec3 at, double radius, float damage) {
        Cue.impact(level, this, at, radius, 1.4f, Cue.WATER);
        level.sendParticles(ParticleTypes.SPLASH, at.x, at.y + 1.0, at.z, 120, radius * 0.5, 0.5, radius * 0.5, 0.3);
        level.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y + 1.0, at.z, 60, radius * 0.5, 1.0, radius * 0.5, 0.1);
        level.playSound(null, BlockPos.containing(at), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 3.0f, 0.6f);
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, new AABB(BlockPos.containing(at)).inflate(radius), e -> e != this && e.isAlive())) {
            double d = hit.position().distanceTo(at);
            if (d <= radius && hit.hurtServer(level, com.example.animalfolklore.combat.BossElement.WATER.by(level, this), damage)) {
                Vec3 out = hit.position().subtract(at).normalize();
                hit.push(out.x * 1.5, 0.5, out.z * 1.5);
                hit.hurtMarked = true;
            }
        }
    }

    private void contactDamage(ServerLevel level) {
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.5), e -> e != this && e.isAlive())) {
            hit.hurtServer(level, this.damageSources().mobAttack(this), CONTACT_DAMAGE);
        }
    }

    private void roar(ServerLevel level) {
        level.playSound(null, this.blockPosition(), SoundEvents.ELDER_GUARDIAN_AMBIENT, SoundSource.HOSTILE, 8.0f, 0.4f);
        level.playSound(null, this.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 6.0f, 0.4f);
        level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 4.0, this.getZ(), 200, 6.0, 3.0, 6.0, 0.15);
    }

    private void broadcast(ServerLevel level, Component message) {
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(96.0))) {
            player.sendSystemMessage(message);
        }
    }

    private void updateBossBar(ServerLevel level) {
        this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());
        if (this.tickCount % 20 != 0) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            boolean near = player.distanceToSqr(this) < 80.0 * 80.0;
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
        if (source.is(DamageTypeTags.IS_DROWNING) || source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_FREEZING)
                || source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)) {
            return false;
        }
        if (this.getState() == EMERGING || this.getState() == FLOODING) {
            return false; // 솟아오르거나 물을 채우는 동안은 무적
        }
        if (this.getTarget() == null && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            // 노릴 상대가 없을 때(등딱지에 숨어 쉬는 중): 주변 피해는 무시, 누가 때린 피해는 1/20
            if (source.getEntity() == null) {
                return false;
            }
            amount *= 0.05f;
        }
        if (this.getState() == SHELL && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            // 등딱지 속: 1/10만 받고, 직접 때린 상대에게 절반을 되돌린다
            if (source.getDirectEntity() instanceof LivingEntity attacker && attacker != this
                    && !source.is(DamageTypeTags.IS_PROJECTILE)) { // 총(히트스캔)·활은 되돌리지 않는다
                attacker.hurtServer(level, this.damageSources().thorns(this), amount * 0.5f);
            }
            level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 4.0, this.getZ(), 10, 3.0, 1.0, 3.0, 0.2);
            this.playSound(SoundEvents.ANVIL_LAND, 1.5f, 0.6f);
            amount *= 0.1f;
        }
        return super.hurtServer(level, source, amount);
    }

    /** 5초 동안 얼음 안개 속에 가라앉으며, 그 사이 신전의 물이 빠진다. */
    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (this.level() instanceof ServerLevel level) {
            if (this.deathTime == 1) {
                this.bossBar.removeAllPlayers();
                level.playSound(null, this.blockPosition(), SoundEvents.ELDER_GUARDIAN_DEATH, SoundSource.HOSTILE, 8.0f, 0.5f);
                if ((this.flooded || this.floodLayer > 0) && this.drainLayer < 0) {
                    this.drainLayer = H;
                }
                this.spikes.clear();
            }
            if (this.deathTime % 5 == 0) {
                level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 3.0, this.getZ(), 60, 5.0, 3.0, 5.0, 0.1);
                level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 2.0, this.getZ(), 20, 5.0, 2.0, 5.0, 0.05);
            }
            if (this.deathTime >= 100 && !this.isRemoved()) {
                this.drainAll(level);
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 2.0, this.getZ(), 3, 3.0, 2.0, 3.0, 0.0);
                this.remove(Entity.RemovalReason.KILLED);
            }
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level) {
            this.broadcast(level, Component.translatable("message.animalfolklore.black_tortoise_defeated").withStyle(ChatFormatting.DARK_AQUA));
        }
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (reason.shouldDestroy() && this.level() instanceof ServerLevel level) {
            this.drainAll(level); // 어떻게 사라지든 신전에 물이 남지 않게
        }
        super.remove(reason);
        this.bossBar.removeAllPlayers();
    }

    // ------------------------------------------------------------------ 소리

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.ELDER_GUARDIAN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.TURTLE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ELDER_GUARDIAN_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.5f;
    }

    @Override
    protected float getSoundVolume() {
        return 5.0f;
    }
}
