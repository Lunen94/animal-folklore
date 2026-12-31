package com.example.animalfolklore.entity;

import com.example.animalfolklore.combat.Cue;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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
 * 주작 (사방신, 남쪽·불) - 거대 보스. 날개 폭 약 26블록(엔더 드래곤보다 크다).
 * 화산 둥지의 제단에 공물을 바치면 남쪽 하늘에서 날아와 제단 위를 맴돈다.
 * <ul>
 *   <li>체력 1000, 방어 20, 방어 강도 12. 불·용암 면역, 밀리지 않는다. 해태 다섯이 덤벼도 이긴다.</li>
 *   <li><b>불꽃 숨결</b>: 멈춰 서서 상대를 향해 불길을 뿜는다 (0.5초마다 피해 8 + 불, 2.5초).</li>
 *   <li><b>급강하</b>: 상대 머리 위로 솟았다가 내리꽂아 폭발 (반경 6, 최대 피해 30 + 위로 튕김 + 불).</li>
 *   <li><b>깃털 뿌리기</b>: 높이 떠서 불붙은 깃털 16장을 흩뿌린다. 팔랑이며 떨어져 땅에 닿고 1.5초 뒤 폭발 (반경 2.5, 피해 12 + 불).</li>
 *   <li><b>불비</b> (2단계, 체력 절반 이하): 하늘 높이 올라 상대 주변에 불기둥 8개 (1.5초 예고 뒤 피해 20).</li>
 *   <li><b>불사</b>: 처음 쓰러지면 불꽃 속에서 체력 40%로 한 번 되살아난다.</li>
 *   <li>몸에 부딪히면 피해 10. 아무도 없으면 1분 뒤 남쪽으로 날아가 버린다.</li>
 * </ul>
 */
public class VermilionBirdEntity extends Monster implements BossPart.Host {
    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(VermilionBirdEntity.class, EntityDataSerializers.INT);
    public static final int ARRIVING = 0, CIRCLING = 1, BREATH = 2, DIVE = 3, METEOR = 4, LEAVING = 5, FEATHERS = 6, RESTING = 7;
    private static final EntityDataAccessor<Boolean> DATA_PERCHED =
            SynchedEntityData.defineId(VermilionBirdEntity.class, EntityDataSerializers.BOOLEAN);

    private static final double ORBIT_RADIUS = 18.0;   // 커진 날개(폭 46)가 분화구 벽에 박히지 않게 안쪽으로 좁히고 위로 올렸다. 가운데에서 잰 거리는 그대로 35
    private static final double ORBIT_HEIGHT = 30.0;
    private static final double ARENA = 80.0;          // 이 범위의 플레이어와 싸운다
    // 기본 공격 30: 약패턴 = 15 (숨결은 0.5초마다 7.5), 급강하 = 큰 패턴 ×1.5, 불비 = 큰 패턴 ×1.3
    private static final float BREATH_DAMAGE = 7.5f;
    private static final float DIVE_DAMAGE = 45.0f;
    private static final float METEOR_DAMAGE = 39.0f;
    private static final float CONTACT_DAMAGE = 15.0f;
    private static final float FEATHER_DAMAGE = 15.0f;
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(15, 5);
    private final com.example.animalfolklore.arena.ArenaDevices devices = new com.example.animalfolklore.arena.ArenaDevices();
    /** 발악 1: 불의 심판 — 붉은 하늘 (체력 60%, 8초, 반칸형). 물 칸에 서거나 화염 저항 */
    private final com.example.animalfolklore.combat.Desperation desp0 = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.vermilion_bird.0", 0.6f, 8, com.example.animalfolklore.combat.Desperation.Kind.HALF, 56)
            .devices(this.devices, com.example.animalfolklore.arena.GimmickPadBlock.Kind.WATER)
            .safe(com.example.animalfolklore.combat.Desperation.inWater().or(com.example.animalfolklore.combat.Desperation.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE)))
            .onTick((l, b, left, total) -> {
                b.setDeltaMovement(Vec3.ZERO);
                if (left % 3 == 0) l.sendParticles(ParticleTypes.FLAME, b.getX(), b.getY() - 15, b.getZ(), 80, 28, 2, 28, 0.02);
            });
    /** 발악 2: 불사조의 폭발 낙하 (체력 25%, 9초, 전멸형). 땅속 방공호(머리 위 세 칸)에 숨어라 */
    private final com.example.animalfolklore.combat.Desperation desp1 = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.vermilion_bird.1", 0.25f, 9, com.example.animalfolklore.combat.Desperation.Kind.WIPE, 56)
            .devices(this.devices, com.example.animalfolklore.arena.GimmickPadBlock.Kind.SHELTER)
            .safe(com.example.animalfolklore.combat.Desperation.covered(3))
            .onTick((l, b, left, total) -> {
                b.setDeltaMovement(0, left > total - 40 ? 0.4 : 0, 0);
                if (left % 2 == 0) l.sendParticles(ParticleTypes.END_ROD, b.getX(), b.getY() + 3, b.getZ(), 10, 2, 2, 2, 0.05);
            })
            .onEnd((l, b, left, total) -> l.sendParticles(ParticleTypes.EXPLOSION_EMITTER, b.getX(), b.getY() - 20, b.getZ(), 12, 20, 2, 20, 0));
    private static final double HEAT_RADIUS = 36.0;      // 2단계 열기: 수평 반경
    private static final double HEAT_HEIGHT = 48.0;      // 위아래 범위 (하늘을 도는 주작 아래 땅까지 닿게)
    private static final float HEAT_DAMAGE_AMOUNT = 2.0f;
    public static final net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType> HEAT_DAMAGE =
            net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE,
                    com.example.animalfolklore.AnimalFolklore.id("vermilion_heat"));
    private static final int FEATHER_FUSE = 30;         // 땅에 떨어지고 1.5초 뒤 터진다

    private final ServerBossEvent bossBar = new ServerBossEvent(Component.translatable("entity.animalfolklore.vermilion_bird"),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
    private @Nullable BlockPos home;
    private boolean reborn;
    private boolean phaseTwo;
    private int stateTicks;
    private int idleTicks;
    private int attackCooldown = 60;
    private double orbitAngle;
    private Vec3 diveTarget = Vec3.ZERO;
    private final List<Strike> strikes = new ArrayList<>();
    private final List<Feather> feathers = new ArrayList<>();

    private record Strike(Vec3 pos, int fuse) {}

    /** 흩뿌린 불깃: 팔랑이며 떨어지다(landed=false) 땅에 닿으면 fuse 뒤 폭발. */
    private record Feather(Vec3 pos, Vec3 vel, boolean landed, int fuse, int age) {}

    // ---- 부위 히트박스 (모델 좌표: x 왼쪽+, y 아래+ (발 = 24), z 앞-) ----
    private static final float MODEL_UNIT = 6.0f * BossScale.VERMILION / 16.0f;   // 렌더러가 6×1.3배로 키운다
    private static final float MODEL_DROP = 1.5f * BossScale.VERMILION;           // 렌더러가 1.5블록 내려 그린다
    private final BossPart headPart;
    private final BossPart neckPart;
    private final BossPart[] wingParts = new BossPart[6];   // 오른쪽 안·바깥·깃끝, 왼쪽 안·바깥·깃끝
    private final BossPart tailPart;
    private final BossPart[] streamerParts = new BossPart[6];
    private final BossPart[] parts;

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

    private void placePart(BossPart part, float mx, float my, float mz) {
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double left = mx * MODEL_UNIT, forward = -mz * MODEL_UNIT, up = (24.0f - my) * MODEL_UNIT - MODEL_DROP;
        double x = this.getX() + Mth.cos(yaw) * left - Mth.sin(yaw) * forward;
        double z = this.getZ() + Mth.sin(yaw) * left + Mth.cos(yaw) * forward;
        part.moveTo(new Vec3(x, this.getY() + up - part.getBbHeight() * 0.5, z));
    }

    /** 부위 히트박스를 날갯짓(VermilionBirdModel 과 같은 공식)에 맞춰 옮긴다. 서버·클라이언트 둘 다. */
    /** 둥지에 내려앉아 날개를 접고 쉬는 중 (모델이 날개를 접는다). */
    public boolean isPerched() {
        return this.entityData.get(DATA_PERCHED);
    }

    private void tickParts() {
        if (this.isPerched()) {
            // 날개를 등 뒤로 접고, 꼬리 리본을 늘어뜨렸다
            this.placePart(this.headPart, 0.0f, 9.0f, -17.0f);
            this.placePart(this.neckPart, 0.0f, 12.0f, -11.0f);
            for (int side = 0; side < 2; side++) {
                float sx = side == 0 ? -1.0f : 1.0f;
                this.placePart(this.wingParts[side * 3], sx * 4.5f, 14.0f, 3.0f);
                this.placePart(this.wingParts[side * 3 + 1], sx * 5.0f, 14.0f, 10.0f);
                this.placePart(this.wingParts[side * 3 + 2], sx * 5.0f, 14.5f, 17.0f);
                this.placePart(this.streamerParts[side * 3], sx * 3.5f, 16.0f, 12.5f);
                this.placePart(this.streamerParts[side * 3 + 1], sx * 5.5f, 17.0f, 21.5f);
                this.placePart(this.streamerParts[side * 3 + 2], sx * 7.0f, 18.0f, 30.0f);
            }
            this.placePart(this.tailPart, 0.0f, 15.0f, 11.0f);
            return;
        }
        float t = this.tickCount;
        boolean scattering = this.getState() == FEATHERS;
        float speed = scattering ? 0.6f : 0.22f;
        float flap = Mth.sin(t * speed), lag = Mth.sin(t * speed - 0.8f);
        float inner = scattering ? 0.9f + flap * 0.25f : 0.15f + flap * 0.55f;
        float outer = scattering ? -0.3f + lag * 0.3f : lag * 0.4f;
        this.placePart(this.headPart, 0.0f, 9.0f, -17.0f);
        this.placePart(this.neckPart, 0.0f, 12.0f, -11.0f);
        for (int side = 0; side < 2; side++) {
            float sx = side == 0 ? -1.0f : 1.0f;
            // 날개 뿌리 (x 3, y 13.5) 에서 안쪽 12 → 관절, 그 뒤 바깥쪽·깃끝
            float jx = 3.0f + 12.0f * Mth.cos(inner), jy = 13.5f - 12.0f * Mth.sin(inner);
            float ix = 3.0f + 6.0f * Mth.cos(inner), iy = 13.5f - 6.0f * Mth.sin(inner);
            float ox = jx + 6.0f * Mth.cos(inner + outer), oy = jy - 6.0f * Mth.sin(inner + outer);
            float tx = jx + 16.0f * Mth.cos(inner + outer), ty = jy - 16.0f * Mth.sin(inner + outer);
            this.placePart(this.wingParts[side * 3], sx * ix, iy, 2.0f);
            this.placePart(this.wingParts[side * 3 + 1], sx * ox, oy, 4.5f);
            this.placePart(this.wingParts[side * 3 + 2], sx * tx, ty, 6.0f);
            // 꼬리 리본: 뿌리에서 바깥쪽 뒤로 흐르다 위로 말린다
            this.placePart(this.streamerParts[side * 3], sx * 3.5f, 15.0f, 12.5f);
            this.placePart(this.streamerParts[side * 3 + 1], sx * 6.0f, 14.0f, 21.5f);
            this.placePart(this.streamerParts[side * 3 + 2], sx * 8.0f, 11.5f, 30.0f);
        }
        this.placePart(this.tailPart, 0.0f, 15.0f, 11.0f);
    }

    public VermilionBirdEntity(EntityType<? extends VermilionBirdEntity> type, Level level) {
        super(type, level);
        this.headPart = new BossPart(this, "head", 2.0f, 2.0f, 1.5f);      // 약점: 1.5배
        this.neckPart = new BossPart(this, "neck", 1.6f, 1.6f, 1.0f);
        for (int i = 0; i < 6; i++) {
            this.wingParts[i] = new BossPart(this, "wing_" + i, 3.5f, 3.0f, 1.0f);
        }
        this.tailPart = new BossPart(this, "tail", 3.0f, 1.5f, 1.0f);
        for (int i = 0; i < 6; i++) {
            this.streamerParts[i] = new BossPart(this, "streamer_" + i, 2.2f, 2.0f, 1.0f);
        }
        java.util.List<BossPart> all = new java.util.ArrayList<>(java.util.List.of(this.headPart, this.neckPart, this.tailPart));
        all.addAll(java.util.List.of(this.wingParts));
        all.addAll(java.util.List.of(this.streamerParts));
        this.parts = all.toArray(new BossPart[0]);
        this.setId(this.getId());
        this.xpReward = 500;
        this.noPhysics = false;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1200.0)
                .add(Attributes.ARMOR, 16.0)
                .add(Attributes.ARMOR_TOUGHNESS, 8.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.ATTACK_DAMAGE, 30.0)
                .add(Attributes.FOLLOW_RANGE, ARENA)
                .add(Attributes.FLYING_SPEED, 1.0);
    }

    // ------------------------------------------------------------------ 상태

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, ARRIVING);
        builder.define(DATA_PERCHED, false);
    }

    /** 2단계(분노)에 들어섰는가 (서버 전용, Jade 표시용). */
    /** 이미 한 번 되살아났는가 (서버 전용). */
    public boolean isReborn() {
        return this.reborn;
    }

    public boolean isPhaseTwo() {
        return this.phaseTwo;
    }

    public int getState() {
        return this.entityData.get(DATA_STATE);
    }

    private void setState(int state) {
        this.entityData.set(DATA_STATE, state);
        this.stateTicks = 0;
    }

    /** 제단에서 불렸을 때: 이 제단 위를 지킨다. */
    public void setHome(BlockPos home) {
        this.home = home.immutable();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (this.home != null) {
            output.putInt("HomeX", this.home.getX());
            output.putInt("HomeY", this.home.getY());
            output.putInt("HomeZ", this.home.getZ());
        }
        output.putBoolean("Reborn", this.reborn);
        output.putBoolean("PhaseTwo", this.phaseTwo);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        if (input.getInt("HomeX").isPresent()) {
            this.home = new BlockPos(input.getIntOr("HomeX", 0), input.getIntOr("HomeY", 0), input.getIntOr("HomeZ", 0));
        }
        this.reborn = input.getBooleanOr("Reborn", false);
        this.phaseTwo = input.getBooleanOr("PhaseTwo", false);
        if (this.hasCustomName()) {
            this.bossBar.setName(this.getDisplayName());
        }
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
        // 거대한 신수는 밀리지 않는다
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.removePlayer(player);
    }

    // ------------------------------------------------------------------ 비행 AI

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
            this.home = this.blockPosition().below(20);
        }
        this.stateTicks++;
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        this.devices.tick(level, this, com.example.animalfolklore.arena.ArenaDevices.Layout.VOLCANO, this.home);
        this.updateBossBar(level);
        this.updateTarget(level);
        this.tickStrikes(level);
        this.tickFeathers(level);
        if (!this.phaseTwo && this.getHealth() < this.getMaxHealth() * 0.5f) {
            this.enterPhaseTwo(level);
        }

        if (BossEffects.isStunned(this)) {
            this.stateTicks--; // 기절: 하던 일이 멈춘다 (시간도 흐르지 않는다)
        } else if (this.getTarget() != null && this.getState() == CIRCLING && (this.desp0.tick(level, this) || this.desp1.tick(level, this))) {
            this.stateTicks = 0;   // 발악 중
        } else
        switch (this.getState()) {
            case ARRIVING -> this.tickArriving(level);
            case BREATH -> this.tickBreath(level);
            case DIVE -> this.tickDive(level);
            case METEOR -> this.tickMeteor(level);
            case FEATHERS -> this.tickFeatherScatter(level);
            case LEAVING -> this.tickLeaving(level);
            case RESTING -> this.tickResting(level);
            default -> this.tickCircling(level);
        }
        if (this.tickCount % 10 == 0) {
            this.contactDamage(level);
        }
        if (this.phaseTwo && this.isAlive() && this.getState() != ARRIVING && this.getState() != LEAVING) {
            this.tickHeatAura(level);
        }
        if (this.tickCount % 24 == 0 && !this.isPerched()) {
            this.playSound(SoundEvents.ENDER_DRAGON_FLAP, 4.0f, 0.6f);
        }
    }

    private void clientEffects() {
        // 온몸에서 불티가 흩날리고 꼬리에서 불꽃이 끌린다
        for (int i = 0; i < 3; i++) {
            this.level().addParticle(ParticleTypes.FLAME, this.getRandomX(3.0), this.getY() + this.random.nextDouble() * 4.0,
                    this.getRandomZ(3.0), 0.0, 0.05, 0.0);
        }
        if (this.random.nextInt(3) == 0) {
            this.level().addParticle(ParticleTypes.LAVA, this.getRandomX(2.0), this.getY() + 1.5, this.getRandomZ(2.0), 0.0, 0.0, 0.0);
        }
    }

    private Vec3 homeCenter() {
        return Vec3.atCenterOf(this.home);
    }

    /** 목표 지점으로 부드럽게 날아간다. */
    private void flyTowards(Vec3 to, double speed) {
        Vec3 diff = to.subtract(this.position());
        double dist = diff.length();
        Vec3 wanted = dist < 0.5 ? Vec3.ZERO : diff.scale(Math.min(speed, dist) / dist);
        Vec3 motion = this.getDeltaMovement().lerp(wanted, 0.12);
        this.setDeltaMovement(motion);
        this.move(net.minecraft.world.entity.MoverType.SELF, motion);
        if (motion.horizontalDistanceSqr() > 0.01) {
            this.faceYaw((float) (Mth.atan2(motion.z, motion.x) * Mth.RAD_TO_DEG) - 90.0f);
        }
    }

    private void faceYaw(float yaw) {
        this.setYRot(Mth.rotLerp(0.15f, this.getYRot(), yaw));
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
    }

    private void faceTowards(Vec3 point) {
        Vec3 d = point.subtract(this.position());
        this.faceYaw((float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0f);
    }

    @Override
    public void travel(Vec3 input) {
        // 움직임은 flyTowards가 직접 한다
    }

    private void updateTarget(ServerLevel level) {
        LivingEntity target = this.getTarget();
        if (target != null && (!target.isAlive() || target.distanceToSqr(this.homeCenter()) > ARENA * ARENA
                || target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            this.setTarget(null);
        }
        if (this.getTarget() == null && this.tickCount % 20 == 0) {
            LivingEntity attacker = this.getLastHurtByMob();
            if (attacker != null && attacker.isAlive() && attacker.distanceToSqr(this.homeCenter()) < ARENA * ARENA) {
                this.setTarget(attacker);
                return;
            }
            level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new AABB(this.home).inflate(ARENA),
                            p -> com.example.animalfolklore.standin.StandInEntity.counts(p))   // 서바이벌 플레이어 또는 시험용 대타
                    .stream().min(Comparator.comparingDouble(p -> p.distanceToSqr(this))).ifPresent(this::setTarget);
        }
        if (this.getTarget() == null) {
            this.idleTicks++;
        } else {
            this.idleTicks = 0;
        }
    }

    private void tickArriving(ServerLevel level) {
        Vec3 above = this.homeCenter().add(0.0, ORBIT_HEIGHT, 0.0);
        this.flyTowards(above, 1.4);
        if (this.position().distanceTo(above) < 10.0) {
            this.roar(level);
            this.setState(CIRCLING);
        }
    }

    private void tickCircling(ServerLevel level) {
        this.orbitAngle += this.phaseTwo ? 0.034 : 0.025;
        double bob = Math.sin(this.tickCount * 0.03) * 4.0;
        Vec3 orbit = this.homeCenter().add(Math.cos(this.orbitAngle) * ORBIT_RADIUS, ORBIT_HEIGHT + bob, Math.sin(this.orbitAngle) * ORBIT_RADIUS);
        this.flyTowards(orbit, this.phaseTwo ? 1.3 : 1.0);
        LivingEntity target = this.getTarget();
        if (target != null && this.attackCooldown <= 0) {
            float roll = this.random.nextFloat();
            if (this.bigGate.ready(this.tickCount)) {   // 큰 패턴: 급강하 / 불비(2단계)
                this.bigGate.bigUsed(this.tickCount);
                if (this.phaseTwo && roll < 0.5f) {
                    this.setState(METEOR);
                } else {
                    this.diveTarget = target.position();
                    this.setState(DIVE);
                }
            } else if (roll < 0.5f) {
                this.bigGate.weakUsed();
                this.setState(FEATHERS);
            } else {
                this.bigGate.weakUsed();
                this.setState(BREATH);
            }
        } else if (target == null && this.idleTicks > 60) {
            this.setState(RESTING); // 노릴 상대가 없으면 둥지에 내려앉아 쉰다
        }
    }

    /** 상대에게서 18블록 떨어져 멈춰 서서 불길을 뿜는다. */
    private void tickBreath(ServerLevel level) {
        LivingEntity target = this.getTarget();
        if (target == null || this.stateTicks > 70) {
            this.endAttack(this.phaseTwo ? 50 : 80);
            return;
        }
        Vec3 away = this.position().subtract(target.position()).multiply(1.0, 0.0, 1.0).normalize();
        Vec3 hover = com.example.animalfolklore.combat.Patterns.flyBase(this, target).add(away.scale(18.0)).add(0.0, 10.0, 0.0);
        this.flyTowards(hover, 0.9);
        this.faceTowards(target.position());
        if (this.stateTicks < 20) {
            if (this.stateTicks == 1) {
                this.playSound(com.example.animalfolklore.registry.ModSounds.VERMILION_ROAR.get(), 5.0f, 0.9f + this.random.nextFloat() * 0.2f);
                Cue.circle(level, target, 2.4, 19, Cue.FIRE);
            }
            return; // 숨을 들이켠다 (예고)
        }
        Vec3 mouth = this.position().add(0.0, 2.0 * BossScale.VERMILION, 0.0).add(Vec3.directionFromRotation(0.0f, this.getYRot()).scale(4.0 * BossScale.VERMILION));
        Vec3 to = target.getEyePosition();
        Vec3 step = to.subtract(mouth);
        int points = (int) (step.length() * 2);
        for (int i = 0; i <= points; i++) {
            Vec3 p = mouth.add(step.scale(i / (double) points));
            level.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 3, 0.4, 0.4, 0.4, 0.02);
        }
        if (this.stateTicks % 10 == 0) {
            this.playSound(SoundEvents.BLAZE_SHOOT, 4.0f, 0.5f);
            AABB beam = new AABB(mouth, to).inflate(1.5);
            for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, beam, e -> e != this && e.isAlive())) {
                if (this.isNearSegment(hit.position().add(0.0, hit.getBbHeight() * 0.5, 0.0), mouth, to, 2.0)) {
                    hit.hurtServer(level, com.example.animalfolklore.combat.BossElement.FIRE.by(level, this), BREATH_DAMAGE);
                    hit.igniteForSeconds(5.0f);
                }
            }
        }
    }

    private boolean isNearSegment(Vec3 p, Vec3 a, Vec3 b, double radius) {
        Vec3 ab = b.subtract(a);
        double t = Mth.clamp(p.subtract(a).dot(ab) / Math.max(1.0e-6, ab.lengthSqr()), 0.0, 1.0);
        return a.add(ab.scale(t)).distanceToSqr(p) < radius * radius;
    }

    /** 머리 위로 솟구쳤다가 내리꽂는다. */
    private void tickDive(ServerLevel level) {
        LivingEntity target = this.getTarget();
        if (target != null && this.stateTicks == 1) {
            Cue.circle(level, target, 6.0, 29, Cue.FIRE);
            Cue.warn(level, this, true);
        }
        if (this.stateTicks == 30) Cue.circle(level, this, this.diveTarget, 6.0, (int) Math.max(6, this.position().distanceTo(this.diveTarget) / 2.2), Cue.DANGER);
        if (target != null && this.stateTicks < 30) {
            this.diveTarget = target.position();
            this.flyTowards(com.example.animalfolklore.combat.Patterns.flyBase(this, target).add(0.0, 24.0, 0.0), 1.6); // 솟구친다
            if (this.stateTicks == 25) {
                this.playSound(com.example.animalfolklore.registry.ModSounds.VERMILION_ROAR.get(), 5.0f, 0.9f + this.random.nextFloat() * 0.2f);
            }
            return;
        }
        // 내리꽂기
        Vec3 diff = this.diveTarget.subtract(this.position());
        Vec3 motion = diff.normalize().scale(2.2);
        this.setDeltaMovement(motion);
        this.move(net.minecraft.world.entity.MoverType.SELF, motion);
        this.faceTowards(this.diveTarget);
        level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.0, this.getZ(), 15, 1.5, 1.0, 1.5, 0.05);
        if (diff.length() < 3.0 || this.onGround() || this.horizontalCollision || this.verticalCollision || this.stateTicks > 90) {
            this.impact(level, this.position(), 6.0, DIVE_DAMAGE);
            this.endAttack(this.phaseTwo ? 50 : 80);
        }
    }

    /** 폭발하는 불꽃 충격 (블록은 부수지 않는다). */
    private void impact(ServerLevel level, Vec3 at, double radius, float damage) {
        this.impact(level, at, radius, damage, 0.0f);
    }

    /** magic: 불에 얹는 마법 피해 (불비). */
    private void impact(ServerLevel level, Vec3 at, double radius, float damage, float magic) {
        Cue.impact(level, this, at, radius, radius > 4.0 ? 1.8f : 0.5f, Cue.FIRE);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y + 0.5, at.z, 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.5, at.z, 120, radius * 0.5, 1.0, radius * 0.5, 0.15);
        level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.5, at.z, 20, radius * 0.4, 0.5, radius * 0.4, 0.0);
        level.playSound(null, BlockPos.containing(at), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 4.0f, 0.7f);
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, new AABB(BlockPos.containing(at)).inflate(radius),
                e -> e != this && e.isAlive())) {
            double d = hit.position().distanceTo(at);
            if (d > radius) {
                continue;
            }
            float scaled = (float) (damage * (1.0 - d / radius * 0.6));
            if (magic > 0.0f) com.example.animalfolklore.combat.BossElement.extra(level, hit, this.damageSources().indirectMagic(this, this), magic);
            if (hit.isAlive() && hit.hurtServer(level, com.example.animalfolklore.combat.BossElement.FIRE.by(level, this), scaled)) {
                Vec3 push = hit.position().subtract(at).normalize();
                hit.push(push.x * 1.2, 0.8, push.z * 1.2);
                hit.hurtMarked = true;
                hit.igniteForSeconds(5.0f);
            }
        }
    }

    /** 2단계: 하늘 높이 올라 상대 주변에 불기둥을 떨어뜨린다. */
    private void tickMeteor(ServerLevel level) {
        this.flyTowards(this.homeCenter().add(0.0, ORBIT_HEIGHT + 14.0, 0.0), 1.2);
        if (this.stateTicks == 20) {
            this.playSound(com.example.animalfolklore.registry.ModSounds.VERMILION_ROAR.get(), 6.0f, 0.9f + this.random.nextFloat() * 0.2f);
            List<LivingEntity> victims = new ArrayList<>(level.getEntitiesOfClass(LivingEntity.class,
                    new AABB(this.home).inflate(ARENA, 40.0, ARENA), e -> e instanceof Player p && !p.isCreative() && !p.isSpectator()));
            LivingEntity target = this.getTarget();
            if (target != null && !victims.contains(target)) {
                victims.add(target);
            }
            for (LivingEntity v : victims) {
                for (int i = 0; i < 8; i++) {
                    double x = v.getX() + (this.random.nextDouble() - 0.5) * 16.0;
                    double z = v.getZ() + (this.random.nextDouble() - 0.5) * 16.0;
                    BlockPos ground = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, BlockPos.containing(x, v.getY(), z));
                    double y = Math.min(ground.getY(), v.getY() + 2.0);
                    this.strikes.add(new Strike(new Vec3(x, y, z), 30 + i * 4));
                    Cue.circle(level, this, new Vec3(x, y, z), 3.0, 30 + i * 4, Cue.FIRE);
                }
            }
        }
        if (this.stateTicks > 70) {
            this.endAttack(60);
        }
    }

    private void tickStrikes(ServerLevel level) {
        if (this.strikes.isEmpty()) {
            return;
        }
        List<Strike> next = new ArrayList<>();
        for (Strike s : this.strikes) {
            int fuse = s.fuse() - 1;
            if (fuse <= 0) {
                // 불기둥이 내리꽂힌다
                for (int h = 0; h < 12; h++) {
                    level.sendParticles(ParticleTypes.FLAME, s.pos().x, s.pos().y + h, s.pos().z, 6, 0.4, 0.3, 0.4, 0.02);
                }
                this.impact(level, s.pos(), 3.0, METEOR_DAMAGE, 12.0f);
            } else {
                if (fuse % 5 == 0) {
                    // 예고: 땅에 불티가 맴돈다
                    level.sendParticles(ParticleTypes.FLAME, s.pos().x, s.pos().y + 0.1, s.pos().z, 8, 1.2, 0.0, 1.2, 0.0);
                    level.sendParticles(ParticleTypes.SMOKE, s.pos().x, s.pos().y + 0.1, s.pos().z, 4, 1.0, 0.0, 1.0, 0.0);
                }
                next.add(new Strike(s.pos(), fuse));
            }
        }
        this.strikes.clear();
        this.strikes.addAll(next);
    }

    /** 깃털 뿌리기: 높이 떠서 날개를 털며 불깃을 흩뿌린다. 절반은 상대 쪽으로, 절반은 주변 아무 데나. */
    private void tickFeatherScatter(ServerLevel level) {
        LivingEntity target = this.getTarget();
        Vec3 over = target != null ? com.example.animalfolklore.combat.Patterns.flyBase(this, target).add(0.0, 16.0, 0.0) : this.homeCenter().add(0.0, ORBIT_HEIGHT, 0.0);
        this.flyTowards(over, 0.8);
        if (this.stateTicks == 10) {
            this.playSound(com.example.animalfolklore.registry.ModSounds.VERMILION_ROAR.get(), 5.0f, 0.9f + this.random.nextFloat() * 0.2f);
        }
        if (this.stateTicks >= 15 && this.stateTicks < 47 && this.stateTicks % 2 == 0) {
            Vec3 from = this.position().add(0.0, 2.0, 0.0);
            Vec3 vel;
            if (target != null && this.random.nextBoolean()) {
                // 상대가 있는 쪽으로 (도착할 즈음 상대 주변 몇 블록 안에 떨어지게)
                Vec3 to = target.position().add((this.random.nextDouble() - 0.5) * 10.0, 0.0, (this.random.nextDouble() - 0.5) * 10.0);
                Vec3 flat = to.subtract(from).multiply(1.0, 0.0, 1.0);
                vel = flat.scale(1.0 / 45.0).add(0.0, 0.15, 0.0);
            } else {
                double a = this.random.nextDouble() * Math.PI * 2.0;
                double s = 0.2 + this.random.nextDouble() * 0.35;
                vel = new Vec3(Math.cos(a) * s, 0.2, Math.sin(a) * s);
            }
            this.feathers.add(new Feather(from, vel, false, FEATHER_FUSE, 0));
            this.playSound(SoundEvents.ENDER_DRAGON_FLAP, 3.0f, 1.4f);
        }
        if (this.stateTicks > 60) {
            this.endAttack(this.phaseTwo ? 50 : 70);
        }
    }

    private void tickFeathers(ServerLevel level) {
        if (this.feathers.isEmpty()) {
            return;
        }
        net.minecraft.core.particles.ItemParticleOption plume = new net.minecraft.core.particles.ItemParticleOption(
                ParticleTypes.ITEM, new net.minecraft.world.item.ItemStack(com.example.animalfolklore.registry.ModItems.VERMILION_PLUME.get()));
        List<Feather> next = new ArrayList<>();
        for (Feather f : this.feathers) {
            int age = f.age() + 1;
            if (!f.landed()) {
                // 팔랑팔랑: 느리게 떨어지며 좌우로 흔들린다
                Vec3 vel = new Vec3(f.vel().x * 0.97 + Math.sin(age * 0.4) * 0.02, Math.max(-0.35, f.vel().y - 0.025), f.vel().z * 0.97 + Math.cos(age * 0.4) * 0.02);
                Vec3 pos = f.pos().add(vel);
                level.sendParticles(plume, pos.x, pos.y, pos.z, 1, 0.05, 0.05, 0.05, 0.0);
                level.sendParticles(ParticleTypes.FLAME, pos.x, pos.y, pos.z, 1, 0.05, 0.05, 0.05, 0.005);
                BlockPos below = BlockPos.containing(pos);
                boolean hitGround = !level.getBlockState(below).getCollisionShape(level, below).isEmpty() || level.getBlockState(below).liquid();
                if (hitGround || age > 200) {
                    Vec3 rest = new Vec3(pos.x, Math.floor(pos.y) + 1.0, pos.z);
                    level.playSound(null, below, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 0.6f, 1.6f);
                    Cue.circle(level, this, rest, 2.5, f.fuse(), Cue.FIRE);
                    next.add(new Feather(rest, Vec3.ZERO, true, f.fuse(), age));
                } else {
                    next.add(new Feather(pos, vel, false, f.fuse(), age));
                }
            } else {
                int fuse = f.fuse() - 1;
                if (fuse <= 0) {
                    this.featherBlast(level, f.pos());
                } else {
                    // 땅에 꽂힌 불깃: 점점 거세지는 불꽃 (예고)
                    level.sendParticles(plume, f.pos().x, f.pos().y + 0.1, f.pos().z, 1, 0.0, 0.0, 0.0, 0.0);
                    level.sendParticles(ParticleTypes.FLAME, f.pos().x, f.pos().y + 0.2, f.pos().z, fuse < 10 ? 4 : 1, 0.15, 0.1, 0.15, 0.01);
                    next.add(new Feather(f.pos(), Vec3.ZERO, true, fuse, age));
                }
            }
        }
        this.feathers.clear();
        this.feathers.addAll(next);
    }

    /** 불깃 폭발: 작은 폭발 (블록은 부수지 않는다). */
    private void featherBlast(ServerLevel level, Vec3 at) {
        level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.3, at.z, 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.3, at.z, 25, 1.0, 0.5, 1.0, 0.08);
        level.playSound(null, BlockPos.containing(at), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.2f, 1.5f);
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, new AABB(BlockPos.containing(at)).inflate(2.5),
                e -> e != this && e.isAlive() && e.position().distanceTo(at) <= 2.5)) {
            if (com.example.animalfolklore.combat.BossElement.both(level, hit, com.example.animalfolklore.combat.BossElement.FIRE.by(level, this), FEATHER_DAMAGE, this.damageSources().indirectMagic(this, this), 8.0f)) {
                Vec3 push = hit.position().subtract(at).normalize();
                hit.push(push.x * 0.6, 0.4, push.z * 0.6);
                hit.hurtMarked = true;
                hit.igniteForSeconds(4.0f);
            }
        }
    }

    /**
     * 쉬기: 제단 옆에 내려앉아 날개를 접고, 1초마다 최대 체력의 1%를 회복한다.
     * 이때는 받는 피해가 1/20이고 용암·가시 같은 주변 피해는 받지 않는다. 노릴 상대가 생기면 포효하며 날아오른다.
     * 1분 동안 아무도 없으면 남쪽 하늘로 돌아간다.
     */
    private void tickResting(ServerLevel level) {
        LivingEntity target = this.getTarget();
        if (target != null) {
            this.entityData.set(DATA_PERCHED, false);
            this.setDeltaMovement(0.0, 0.8, 0.0);
            this.roar(level);
            this.attackCooldown = 30;
            this.setState(CIRCLING);
            return;
        }
        if (this.idleTicks > 1200) {
            this.entityData.set(DATA_PERCHED, false);
            this.setState(LEAVING);
            return;
        }
        Vec3 perch = this.perchPoint(level);
        if (!this.isPerched()) {
            this.flyTowards(perch, 0.8);
            if (this.position().distanceTo(perch) < 1.2) {
                this.setDeltaMovement(Vec3.ZERO);
                this.setPos(perch.x, perch.y, perch.z);
                this.entityData.set(DATA_PERCHED, true);
                this.playSound(SoundEvents.ENDER_DRAGON_FLAP, 4.0f, 0.4f);
            }
            return;
        }
        this.setDeltaMovement(Vec3.ZERO);
        this.setPos(perch.x, perch.y, perch.z);
        if (this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) {
            this.heal(this.getMaxHealth() * 0.01f);
            level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 2.0, this.getZ(), 30, 2.5, 1.5, 2.5, 0.05);
            level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 3.0, this.getZ(), 8, 2.0, 1.5, 2.0, 0.02);
        }
    }

    /** 내려앉을 자리: 제단에서 북쪽으로 5블록, 그 자리의 땅 위. */
    private Vec3 perchPoint(ServerLevel level) {
        int x = this.home.getX(), z = this.home.getZ() - 5;
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z);
        return new Vec3(x + 0.5, y, z + 0.5);
    }

    private void tickLeaving(ServerLevel level) {
        // 남쪽(+Z) 하늘로 날아가 사라진다
        this.flyTowards(this.homeCenter().add(0.0, 60.0, 200.0), 1.6);
        if (this.getTarget() != null) {
            this.setState(CIRCLING);
        } else if (this.stateTicks > 200) {
            this.bossBar.removeAllPlayers();
            this.discard();
        }
    }

    private void endAttack(int cooldown) {
        this.attackCooldown = cooldown;
        this.setState(CIRCLING);
    }

    private void contactDamage(ServerLevel level) {
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(1.0), e -> e != this && e.isAlive())) {
            if (hit.hurtServer(level, com.example.animalfolklore.combat.BossElement.FIRE.by(level, this), CONTACT_DAMAGE)) {
                hit.igniteForSeconds(3.0f);
            }
        }
    }

    private void roar(ServerLevel level) {
        level.playSound(null, this.blockPosition(), com.example.animalfolklore.registry.ModSounds.VERMILION_ROAR.get(), SoundSource.HOSTILE, 10.0f, 0.85f);
        level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 2.0, this.getZ(), 200, 4.0, 2.0, 4.0, 0.2);
    }

    /**
     * 2단계: 타오르는 열기. 주작 둘레(수평 36블록, 위아래 48블록) 안의 생명체는 1초마다 열기 피해 2(하트 1칸)를 받는다.
     * 불 피해(is_fire)라 화염 저항이 있거나 불에 면역이면 막히고, 방어구는 무시하지만 화염 보호 마법부여는 줄여 준다.
     * 화완포 두루마기·살라만더 비늘 장갑은 한 부위면 절반, 둘 다면 완전히 막는다.
     */
    private void tickHeatAura(ServerLevel level) {
        if (this.tickCount % 20 != 0) {
            return;
        }
        AABB area = this.getBoundingBox().inflate(HEAT_RADIUS, HEAT_HEIGHT, HEAT_RADIUS);
        DamageSource heat = new DamageSource(
                level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE).getOrThrow(HEAT_DAMAGE), this);
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != this && e.isAlive() && !e.isSpectator() && !(e instanceof Player p && p.isCreative()))) {
            double dx = hit.getX() - this.getX();
            double dz = hit.getZ() - this.getZ();
            if (dx * dx + dz * dz > HEAT_RADIUS * HEAT_RADIUS) {
                continue;
            }
            boolean resisted = hit.fireImmune() || hit.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE);
            if (!resisted && hit.hurtServer(level, heat, HEAT_DAMAGE_AMOUNT)) {
                level.sendParticles(ParticleTypes.FLAME, hit.getX(), hit.getY() + hit.getBbHeight() * 0.5, hit.getZ(),
                        8, hit.getBbWidth() * 0.5, hit.getBbHeight() * 0.4, hit.getBbWidth() * 0.5, 0.02);
            } else if (resisted) {
                // 화염 저항이 열기를 막아내는 표시: 몸 둘레에 희미한 연기만
                level.sendParticles(ParticleTypes.SMOKE, hit.getX(), hit.getY() + hit.getBbHeight() * 0.5, hit.getZ(),
                        3, hit.getBbWidth() * 0.5, hit.getBbHeight() * 0.4, hit.getBbWidth() * 0.5, 0.0);
            }
        }
        // 공기가 일렁이는 열기: 주작 아래쪽 땅 둘레로 불티가 피어오른다
        for (int i = 0; i < 24; i++) {
            double ang = this.random.nextDouble() * Math.PI * 2.0;
            double r = this.random.nextDouble() * HEAT_RADIUS;
            double x = this.getX() + Math.cos(ang) * r;
            double z = this.getZ() + Math.sin(ang) * r;
            int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
            level.sendParticles(ParticleTypes.SMALL_FLAME, x, y + 0.2, z, 1, 0.2, 0.3, 0.2, 0.01);
        }
    }

    private void enterPhaseTwo(ServerLevel level) {
        this.phaseTwo = true;
        this.roar(level);
        this.broadcast(level, Component.translatable("message.animalfolklore.vermilion_phase_two").withStyle(ChatFormatting.GOLD));
    }

    private void broadcast(ServerLevel level, Component message) {
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(160.0))) {
            player.sendSystemMessage(message);
        }
    }

    private void updateBossBar(ServerLevel level) {
        this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());
        if (this.tickCount % 20 != 0) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            boolean near = player.distanceToSqr(this) < 128.0 * 128.0;
            if (near && !this.bossBar.getPlayers().contains(player)) {
                this.bossBar.addPlayer(player);
            } else if (!near && this.bossBar.getPlayers().contains(player)) {
                this.bossBar.removePlayer(player);
            }
        }
    }

    // ------------------------------------------------------------------ 피해 · 불사 · 죽음

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_DROWNING)) {
            return false;
        }
        if (this.getTarget() == null && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            // 노릴 상대가 없을 때(쉬는 중): 주변 피해는 무시, 누가 때린 피해는 1/20
            if (source.getEntity() == null) {
                return false;
            }
            amount *= 0.05f;
        }
        if (!this.reborn && amount >= this.getHealth() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            // 불사: 처음 쓰러지면 한 번 되살아난다
            this.reborn = true;
            this.setHealth(this.getMaxHealth() * 0.4f);
            this.invulnerableTime = 60;
            this.roar(level);
            this.impact(level, this.position(), 10.0, 15.0f);
            this.broadcast(level, Component.translatable("message.animalfolklore.vermilion_reborn").withStyle(ChatFormatting.RED));
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    /** 4초 동안 불꽃에 휩싸여 흩어진다. */
    @Override
    protected void tickDeath() {
        this.deathTime++;
        this.setDeltaMovement(0.0, 0.05, 0.0);
        this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
        if (this.level() instanceof ServerLevel level) {
            if (this.deathTime % 5 == 0) {
                level.sendParticles(ParticleTypes.EXPLOSION, this.getRandomX(4.0), this.getY() + this.random.nextDouble() * 4.0,
                        this.getRandomZ(4.0), 2, 0.0, 0.0, 0.0, 0.0);
                level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 2.0, this.getZ(), 40, 3.0, 2.0, 3.0, 0.1);
            }
            if (this.deathTime == 1) {
                level.playSound(null, this.blockPosition(), com.example.animalfolklore.registry.ModSounds.VERMILION_DEATH.get(), SoundSource.HOSTILE, 8.0f, 1.0f);
                this.bossBar.removeAllPlayers();
            }
            if (this.deathTime >= 80 && !this.isRemoved()) {
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 2.0, this.getZ(), 3, 2.0, 2.0, 2.0, 0.0);
                this.remove(Entity.RemovalReason.KILLED);
            }
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level) {
            this.broadcast(level, Component.translatable("message.animalfolklore.vermilion_defeated").withStyle(ChatFormatting.GOLD));
        }
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        super.remove(reason);
        this.bossBar.removeAllPlayers();
    }

    @Override
    public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance effect) {
        // 신수의 저항: 움직임·이로운 효과·자기 영역(불)은 막고, 나머지 해로운 효과는 걸린다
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

    // ------------------------------------------------------------------ 소리

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return com.example.animalfolklore.registry.ModSounds.VERMILION_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return com.example.animalfolklore.registry.ModSounds.VERMILION_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return com.example.animalfolklore.registry.ModSounds.VERMILION_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        return 0.9f + this.random.nextFloat() * 0.2f;
    }

    @Override
    protected float getSoundVolume() {
        return 5.0f;
    }
}
