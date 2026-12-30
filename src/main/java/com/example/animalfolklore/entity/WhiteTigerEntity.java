package com.example.animalfolklore.entity;

import com.example.animalfolklore.combat.Cue;
import com.example.animalfolklore.registry.ModBlocks;
import com.example.animalfolklore.registry.ModEffects;
import com.example.animalfolklore.worldgen.WhiteTigerShrinePiece;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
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
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 백호 (사방신, 서쪽·쇠) - 거대 보스. 검은 줄무늬의 거대한 흰 호랑이 (몸길이 약 20블록, 어깨높이 약 7블록).
 * 산봉우리 산신각의 제단에 공물을 바치면 서쪽 굴에서 포효하며 뛰쳐나온다. 사방신 중 가장 빠르고 사나운 근접형.
 * <ul>
 *   <li>체력 1100, 방어 16, 방어 강도 8. 밀리지 않고, 떨어져도 다치지 않는다.</li>
 *   <li><b>덮치기</b>: 몸을 낮췄다가(0.9초) 높이 뛰어 내리찍는다. 착지 반경 5.5에 피해 18 + 출혈.</li>
 *   <li><b>발톱 연타</b>: 가까우면 앞발로 세 번 할퀸다 (앞쪽 부채꼴, 피해 10 + 출혈).</li>
 *   <li><b>꼬리 휘두르기</b>: 뒤에 있는 상대를 꼬리로 후려친다 (피해 12 + 크게 밀침).</li>
 *   <li><b>포효</b>: 고개를 들고 포효해 주변 플레이어를 1.5초 동안 굳게 하고 앞을 어둡게 한다 (피해 4).</li>
 *   <li><b>2단계 (체력 절반 이하)</b>: 더 빨라지고, 쇠의 기운을 부린다.
 *       <b>쇠칼날 비</b>(상대 둘레에 1.2초 예고 뒤 칼날이 떨어짐, 14 + 출혈), <b>쇠창살</b>(땅을 따라 상대에게 뻗는 창살 줄기, 12 + 띄움).
 *       산신각 마당은 <b>칼바람</b>: 1초마다 베임 피해 2 (방어구 무시, 막는 장비 예정).</li>
 *   <li>노릴 상대가 없으면 엎드려 쉰다: 받는 피해 1/20, 주변 피해 무효, 1초마다 최대 체력 1% 회복. 1분 동안 아무도 없으면 굴로 돌아간다.</li>
 * </ul>
 */
public class WhiteTigerEntity extends Monster implements BossPart.Host {
    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(WhiteTigerEntity.class, EntityDataSerializers.INT);
    public static final int EMERGING = 0, PROWL = 1, POUNCE = 2, CLAWS = 3, TAIL = 4, ROAR = 5, BLADES = 6, SPIKES = 7,
            RESTING = 8, LEAVING = 9;

    public static final ResourceKey<DamageType> GALE_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, com.example.animalfolklore.AnimalFolklore.id("white_tiger_gale"));
    private static final int R = WhiteTigerShrinePiece.R;
    // 기본 공격 38: 약패턴 = 19 (발톱 연타는 세 번에 나눔), 덮치기 = 큰 패턴 ×1.5, 쇠칼날 비·쇠창살 = ×1.3
    private static final float CONTACT_DAMAGE = 9.5f;
    private static final float POUNCE_DAMAGE = 57.0f;
    private static final float CLAW_DAMAGE = 6.5f;
    private static final float TAIL_DAMAGE = 19.0f;
    private static final float BLADE_DAMAGE = 49.4f;
    private static final float SPIKE_DAMAGE = 49.4f;
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(15, 5);
    private @Nullable LivingEntity marked;
    private Vec3 markDir = Vec3.ZERO;
    private final com.example.animalfolklore.arena.ArenaDevices devices = new com.example.animalfolklore.arena.ArenaDevices();
    /** 발악 1: 서역의 칼날 폭풍 (체력 60%, 7초, 반칸형). 블록 뒤에 숨으면 무사 */
    private final com.example.animalfolklore.combat.Desperation desp0 = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.white_tiger.0", 0.6f, 7, com.example.animalfolklore.combat.Desperation.Kind.HALF, 48)
            .devices(this.devices, com.example.animalfolklore.arena.GimmickPadBlock.Kind.ROCK)
            .safe(com.example.animalfolklore.combat.Desperation.hidden())
            .onTick((l, b, left, total) -> { if (left % 2 == 0) l.sendParticles(ParticleTypes.SWEEP_ATTACK, b.getX(), b.getY() + 6, b.getZ(), 10, 20, 4, 20, 0); });
    /** 발악 2: 호랑이의 일격 — 백호의 눈 (체력 20%, 10초, 전멸형). 노려본 한 사람만: 마지막 순간 방패로 막거나 정면에서 비껴 서라 */
    private final com.example.animalfolklore.combat.Desperation desp1 = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.white_tiger.1", 0.2f, 10, com.example.animalfolklore.combat.Desperation.Kind.WIPE, 48)
            .onStart((l, b, left, total) -> {
                this.marked = this.getTarget();
                this.markDir = this.marked == null ? this.forward() : this.marked.position().subtract(this.position()).multiply(1, 0, 1).normalize();
            })
            .onTick((l, b, left, total) -> {
                if (this.marked != null && left % 3 == 0) {
                    Vec3 a = this.position().add(0, 2, 0);
                    for (int i = 1; i <= 30; i++) l.sendParticles(new net.minecraft.core.particles.DustParticleOptions(0xFF2020, 1.5f), a.x + this.markDir.x * i, a.y, a.z + this.markDir.z * i, 1, 0, 0, 0, 0);
                }
            })
            .safe((l, b, e) -> {
                if (e != this.marked) return true;
                if (e.isBlocking()) return true;
                Vec3 to = e.position().subtract(b.position()).multiply(1, 0, 1).normalize();
                return to.dot(this.markDir) < 0.96;   // 정면 줄에서 비껴 섰다
            });
    private static final float GALE_AMOUNT = 2.0f;
    public static final int POUNCE_CROUCH = 18;
    /** 발톱 한 번의 박자(틱), 그 가운데 내리치는 때. 꼬리·포효·창살이 들어오는 때. */
    public static final int CLAW = 17, CLAW_HIT = 14, TAIL_HIT = 16, ROAR_HIT = 24, SPIKES_HIT = 16;

    private final ServerBossEvent bossBar = new ServerBossEvent(Component.translatable("entity.animalfolklore.white_tiger"),
            BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.NOTCHED_10);
    private @Nullable BlockPos home;
    private boolean phaseTwo;
    private int stateTicks;
    private int idleTicks;
    private int attackCooldown = 40;
    private int roarCooldown = 200;
    private int swipes;
    private Vec3 leap = Vec3.ZERO;
    private boolean airborne;
    private final Set<UUID> hitOnce = new HashSet<>();
    private final List<Strike> strikes = new ArrayList<>();

    /** 땅에서 솟거나(창살) 하늘에서 떨어지는(칼날) 지연 공격. */
    private record Strike(Vec3 pos, int fuse, boolean blade) {}

    // ---- 부위 히트박스 (모델 좌표: x 왼쪽+, y 아래+ (발 = 24), z 앞-) ----
    private static final float MODEL_UNIT = 6.0f * BossScale.TIGER / 16.0f;   // 렌더러가 6×1.3배로 키운다
    private final BossPart head;
    private final BossPart chest;
    private final BossPart hips;
    private final BossPart[] tailParts = new BossPart[3];
    private final BossPart[] parts;

    public WhiteTigerEntity(EntityType<? extends WhiteTigerEntity> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        this.setPersistenceRequired();
        this.head = new BossPart(this, "head", 3.5f, 3.5f, 1.5f);          // 약점: 1.5배
        this.chest = new BossPart(this, "chest", 4.5f, 6.5f, 1.0f);
        this.hips = new BossPart(this, "hips", 4.5f, 6.5f, 1.0f);
        for (int i = 0; i < 3; i++) {
            this.tailParts[i] = new BossPart(this, "tail_" + i, 2.0f, 2.0f, 1.0f);
        }
        List<BossPart> all = new ArrayList<>(List.of(this.head, this.chest, this.hips));
        all.addAll(List.of(this.tailParts));
        this.parts = all.toArray(new BossPart[0]);
        this.setId(this.getId());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1800.0)
                .add(Attributes.ARMOR, 20.0)
                .add(Attributes.ARMOR_TOUGHNESS, 10.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.ATTACK_DAMAGE, 38.0)
                .add(Attributes.FOLLOW_RANGE, 64.0)
                .add(Attributes.STEP_HEIGHT, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.35);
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

    private void placePart(BossPart part, float mx, float my, float mz) {
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double left = mx * MODEL_UNIT, forward = -mz * MODEL_UNIT, up = (24.0f - my) * MODEL_UNIT;
        double x = this.getX() + Mth.cos(yaw) * left - Mth.sin(yaw) * forward;
        double z = this.getZ() + Mth.sin(yaw) * left + Mth.cos(yaw) * forward;
        part.moveTo(new Vec3(x, this.getY() + up - part.getBbHeight() * 0.5, z));
    }

    private void tickParts() {
        float drop = this.getState() == RESTING || this.isDeadOrDying() ? 8.0f : 0.0f;   // 엎드리면 낮아진다
        this.placePart(this.head, 0.0f, 7.0f + drop, -16.0f);
        this.placePart(this.chest, 0.0f, 15.0f + drop * 0.5f, -7.0f);
        this.placePart(this.hips, 0.0f, 15.0f + drop * 0.5f, 8.0f);
        this.placePart(this.tailParts[0], 0.0f, 11.0f + drop, 14.0f);
        this.placePart(this.tailParts[1], 0.0f, 15.0f + drop, 19.0f);
        this.placePart(this.tailParts[2], 0.0f, 12.0f + drop, 24.5f);
    }

    // ------------------------------------------------------------------ 상태

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, EMERGING);
    }

    /** 2단계(분노)에 들어섰는가 (서버 전용, Jade 표시용). */
    public boolean isPhaseTwo() {
        return this.phaseTwo;
    }

    public int getState() {
        return this.entityData.get(DATA_STATE);
    }

    private void setState(int state) {
        this.entityData.set(DATA_STATE, state);
        this.stateTicks = 0;
        this.hitOnce.clear();
    }

    private int lastClientState = -1;
    private int clientStateAge;

    /** 클라이언트: 지금 상태가 된 뒤 지난 틱 (모델 애니메이션용). */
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
        if (this.hasCustomName()) {
            this.bossBar.setName(this.getDisplayName());
        }
        this.setState(PROWL);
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
    public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance effect) {
        // 신수의 저항: 움직임·이로운 효과·자기 영역(쇠: 출혈)은 막고, 나머지 해로운 효과는 걸린다
        return BossEffects.canAffect(this, effect, BossEffects.METAL);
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

    // ------------------------------------------------------------------ 산신각 기하

    /** 진짜 산신각에서 불렸는가. */
    private boolean hasShrine(ServerLevel level) {
        return level.getBlockState(this.home).is(ModBlocks.WHITE_TIGER_ALTAR.get());
    }

    /** 마당 한가운데 (서 있는 높이). 제단은 마당 중심에서 동쪽으로 21, 기단 위(바닥 +2). */
    /** 새 바위산 공동의 제단에서 나왔는가. */
    private boolean cavern() {
        if (this.home == null) return false;
        BlockState s = this.level().getBlockState(this.home);
        return s.is(ModBlocks.WHITE_TIGER_ALTAR.get()) && s.getValue(com.example.animalfolklore.block.WhiteTigerAltarBlock.CAVERN);
    }

    private Vec3 center() {
        if (this.cavern()) {   // 공동 한가운데
            return Vec3.atBottomCenterOf(this.home.offset(0, WhiteTigerShrinePiece.ARENA_DY, WhiteTigerShrinePiece.ARENA_DZ));
        }
        if (this.level() instanceof ServerLevel level && this.hasShrine(level)) {
            return new Vec3(this.home.getX() - WhiteTigerShrinePiece.ALTAR_DX + 0.5, this.home.getY() - 1, this.home.getZ() + 0.5);
        }
        return Vec3.atBottomCenterOf(this.home);
    }

    private Vec3 caveEnd() {
        if (this.cavern()) return Vec3.atBottomCenterOf(this.home.offset(0, 0, WhiteTigerShrinePiece.TIGER_DZ));   // 산신각 안
        Vec3 c = this.center();
        return c.add(WhiteTigerShrinePiece.CAVE_END + 5, 0.0, 0.0);
    }

    private boolean inArena(Entity e) {
        Vec3 c = this.center();
        double dx = e.getX() - c.x, dz = e.getZ() - c.z;
        if (this.cavern()) {   // 공동 안
            return dx * dx + dz * dz <= (WhiteTigerShrinePiece.CR + 2) * (WhiteTigerShrinePiece.CR + 2) && e.getY() >= c.y - 4 && e.getY() <= c.y + WhiteTigerShrinePiece.CH;
        }
        boolean plaza = dx * dx + dz * dz <= (R + 3) * (R + 3);
        boolean cave = dx < -R + 4 && dx > WhiteTigerShrinePiece.CAVE_END - 2 && Math.abs(dz) < 8;
        return (plaza || cave) && e.getY() >= c.y - 6 && e.getY() <= c.y + WhiteTigerShrinePiece.CLEAR + 4;
    }

    private Vec3 clampArena(Vec3 p) {
        Vec3 c = this.center();
        double dx = p.x - c.x, dz = p.z - c.z, d = Math.sqrt(dx * dx + dz * dz), max = R - 9.0;   // 몸길이 35블록이 벽에 덜 박히게
        if (d > max) {
            dx *= max / d;
            dz *= max / d;
        }
        return new Vec3(c.x + dx, p.y, c.z + dz);
    }

    // ------------------------------------------------------------------ 매 틱

    @Override
    public void aiStep() {
        super.aiStep();
        this.tickParts();
        if (this.level().isClientSide()) {
            if (this.getState() != this.lastClientState) {
                this.lastClientState = this.getState();
                this.clientStateAge = 0;
            } else {
                this.clientStateAge++;
            }
            if (this.phaseTwo() && this.random.nextInt(2) == 0) {
                this.level().addParticle(ParticleTypes.CRIT, this.getRandomX(3.0), this.getY() + this.random.nextDouble() * 6.0,
                        this.getRandomZ(3.0), (this.random.nextDouble() - 0.5) * 0.6, 0.05, (this.random.nextDouble() - 0.5) * 0.6);
            }
            return;
        }
        ServerLevel level = (ServerLevel) this.level();
        if (this.home == null) {
            this.home = this.blockPosition();
        }
        if (!this.isAlive()) {
            return;
        }
        this.stateTicks++;
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        if (this.roarCooldown > 0) {
            this.roarCooldown--;
        }
        if (this.getState() != EMERGING) this.devices.tick(level, this, com.example.animalfolklore.arena.ArenaDevices.Layout.CAVERN, BlockPos.containing(this.center()));
        this.updateBossBar(level);
        this.updateTarget(level);
        this.tickStrikes(level);
        if (!this.phaseTwo && this.getState() != EMERGING && this.getHealth() < this.getMaxHealth() * 0.5f) {
            this.enterPhaseTwo(level);
        }
        if (BossEffects.isStunned(this)) {
            this.stateTicks--; // 기절: 하던 일이 멈춘다 (시간도 흐르지 않는다)
        } else if (this.getTarget() != null && this.getState() == PROWL && (this.desp0.tick(level, this) || this.desp1.tick(level, this))) {
            this.stateTicks = 0;   // 발악 중
        } else
        switch (this.getState()) {
            case EMERGING -> this.tickEmerging(level);
            case POUNCE -> this.tickPounce(level);
            case CLAWS -> this.tickClaws(level);
            case TAIL -> this.tickTail(level);
            case ROAR -> this.tickRoar(level);
            case BLADES -> this.tickBlades(level);
            case SPIKES -> this.tickSpikesState(level);
            case RESTING -> this.tickResting(level);
            case LEAVING -> this.tickLeaving(level);
            default -> this.tickProwl(level);
        }
        if (this.phaseTwo && this.getState() != LEAVING && this.getState() != RESTING) {
            this.tickGale(level);
        }
        if (this.tickCount % 10 == 0 && this.getState() != RESTING && this.getState() != EMERGING) {
            this.contactDamage(level);
        }
    }

    /** 클라이언트에서도 보이는 2단계 여부 (체력으로 판단). */
    private boolean phaseTwo() {
        return this.phaseTwo || this.getHealth() < this.getMaxHealth() * 0.5f;
    }

    private void walkTowards(Vec3 to, double speed) {
        Vec3 diff = to.subtract(this.position());
        Vec3 flat = new Vec3(diff.x, 0.0, diff.z);
        double dist = flat.length();
        Vec3 cur = this.getDeltaMovement();
        Vec3 wanted = dist < 0.5 ? Vec3.ZERO : flat.scale(Math.min(speed, dist) / dist);
        Vec3 motion = new Vec3(Mth.lerp(0.25, cur.x, wanted.x), this.onGround() ? -0.1 : Math.max(-2.0, cur.y - 0.08), Mth.lerp(0.25, cur.z, wanted.z));
        this.setDeltaMovement(motion);
        this.move(MoverType.SELF, motion);
        if (motion.horizontalDistanceSqr() > 0.0004) {
            this.faceYaw((float) (Mth.atan2(motion.z, motion.x) * Mth.RAD_TO_DEG) - 90.0f, 0.18f);
        }
    }

    private void hold() {
        Vec3 cur = this.getDeltaMovement();
        Vec3 motion = new Vec3(cur.x * 0.5, this.onGround() ? -0.1 : Math.max(-2.0, cur.y - 0.08), cur.z * 0.5);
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
        return level.getEntitiesOfClass(Player.class, new AABB(BlockPos.containing(this.center())).inflate(R + 30, 30, R + 30),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && this.inArena(p));
    }

    private List<LivingEntity> arenaVictims(ServerLevel level) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(BlockPos.containing(this.center())).inflate(R + 30, 30, R + 30),
                e -> e != this && e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())) && this.inArena(e));
    }

    // ------------------------------------------------------------------ 등장 · 추격 · 쉬기 · 퇴장

    /** 굴 깊은 곳에서 마당으로 뛰쳐나온다. */
    private void tickEmerging(ServerLevel level) {
        Vec3 c = this.center();
        this.walkTowards(c, 0.5);
        if (this.stateTicks > 10 && (this.horizontalCollision || !level.noCollision(this))) this.setPos(c.x, c.y, c.z);   // 커진 몸이 문에 걸리면 마당 가운데로 뛰쳐나온다
        if (this.tickCount % 3 == 0) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GRAVEL.defaultBlockState()),
                    this.getX(), this.getY() + 0.2, this.getZ(), 10, 2.0, 0.1, 2.0, 0.1);
        }
        boolean out = this.cavern() ? this.getZ() > c.z - R + 12 : this.getX() > c.x - R + 8;   // 공동: 산신각 밖으로 나오면
        if (out || this.stateTicks > 200) {
            this.roar(level, true);
            this.setState(PROWL);
            this.attackCooldown = 20;
        }
    }

    private void tickProwl(ServerLevel level) {
        LivingEntity target = this.getTarget();
        if (target == null) {
            this.hold();
            if (this.idleTicks > 40) {
                this.setState(RESTING);
            }
            return;
        }
        double dist = this.distanceTo(target);
        double speed = this.phaseTwo ? 0.45 : 0.35;
        if (dist > 7.0 * BossScale.TIGER_REACH) {
            this.walkTowards(this.clampArena(target.position()), speed);
        } else {
            this.hold();
            this.faceTowards(target.position(), 0.25f);
        }
        if (this.attackCooldown > 0) {
            return;
        }
        Vec3 to = target.position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
        boolean behind = to.dot(this.forward()) < -0.3;
        float roll = this.random.nextFloat();
        if (this.bigGate.ready(this.tickCount)) {   // 큰 패턴: 덮치기 / 쇠칼날 비·쇠창살(2단계)
            this.bigGate.bigUsed(this.tickCount);
            this.setState(this.phaseTwo && roll < 0.35f ? BLADES : this.phaseTwo && roll < 0.65f ? SPIKES : POUNCE);
            return;
        }
        this.bigGate.weakUsed();
        if (behind && dist < 13.0 * BossScale.TIGER_REACH && roll < 0.75f) {
            this.setState(TAIL);
        } else if (this.roarCooldown <= 0 && roll < 0.3f) {
            this.setState(ROAR);
        } else if (dist < 9.0 * BossScale.TIGER_REACH) {
            this.swipes = 0;
            this.setState(CLAWS);
        } else {
            this.attackCooldown = 10;   // 다가간다
        }
    }

    private void endAttack(int cooldown) {
        this.attackCooldown = this.phaseTwo ? cooldown * 2 / 3 : cooldown;
        this.airborne = false;
        this.setState(PROWL);
    }

    /** 쉬기: 엎드려 상처를 핥는다. 받는 피해 1/20, 주변 피해 무효, 1초마다 최대 체력 1% 회복. */
    private void tickResting(ServerLevel level) {
        this.hold();
        if (this.getTarget() != null) {
            this.roar(level, false);
            this.attackCooldown = 20;
            this.setState(PROWL);
            return;
        }
        if (this.idleTicks > 1200) {
            this.setState(LEAVING);
            return;
        }
        if (this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) {
            this.heal(this.getMaxHealth() * 0.01f);
            level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 2.0, this.getZ(), 6, 2.5, 1.0, 2.5, 0.01);
        }
    }

    /** 1분 동안 아무도 없으면 굴 깊은 곳으로 돌아가 사라진다. */
    private void tickLeaving(ServerLevel level) {
        if (this.getTarget() != null) {
            this.roar(level, false);
            this.setState(PROWL);
            return;
        }
        Vec3 end = this.caveEnd();
        this.walkTowards(end, 0.3);
        if (this.position().distanceTo(new Vec3(end.x, this.getY(), end.z)) < 3.0 || this.stateTicks > 600) {
            this.bossBar.removeAllPlayers();
            this.discard();
        }
    }

    // ------------------------------------------------------------------ 1단계 기술

    /** 덮치기: 0.9초 몸을 낮췄다가 높이 뛰어 상대가 있던 곳에 내리찍는다. */
    private void tickPounce(ServerLevel level) {
        LivingEntity target = this.getTarget();
        int t = this.stateTicks;
        if (t == 1 && target != null) {
            Cue.circle(level, target, BossScale.TIGER_POUNCE, POUNCE_CROUCH, Cue.METAL);
            Cue.warn(level, this, true);
        }
        if (t < POUNCE_CROUCH) {
            this.hold();
            if (target != null) {
                this.faceTowards(target.position(), 0.3f);
            }
            if (t % 4 == 0) {
                level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 6, 2.0, 0.1, 2.0, 0.02);
            }
            return;
        }
        if (t == POUNCE_CROUCH) {
            if (target == null) {
                this.endAttack(20);
                return;
            }
            Vec3 land = this.clampArena(target.position());
            Vec3 d = land.subtract(this.position());
            double horiz = Math.sqrt(d.x * d.x + d.z * d.z);
            double time = Mth.clamp(horiz / 1.1, 24.0, 32.0)   /* 떨어질 자리가 정해지고 1.2초 넘게 */;
            this.leap = new Vec3(d.x / time, 0.04 * time + d.y / time, d.z / time);
            this.setDeltaMovement(this.leap);
            this.airborne = true;
            Vec3 ahead = new Vec3(d.x, 0.0, d.z).normalize().scale(3.0 * BossScale.TIGER_REACH);
            Cue.circle(level, this, land.add(ahead), BossScale.TIGER_POUNCE, (int) time + 2, Cue.METAL);
            this.playSound(com.example.animalfolklore.registry.ModSounds.WHITE_TIGER_SNARL.get(), 4.0f, 0.9f);
        }
        Vec3 motion = this.getDeltaMovement();
        motion = new Vec3(this.leap.x, motion.y - 0.08, this.leap.z);
        this.setDeltaMovement(motion);
        this.move(MoverType.SELF, motion);
        if ((this.onGround() && t > POUNCE_CROUCH + 3) || t > POUNCE_CROUCH + 40) {
            this.airborne = false;
            this.impact(level, this.position().add(this.forward().scale(3.0 * BossScale.TIGER_REACH)), BossScale.TIGER_POUNCE, POUNCE_DAMAGE);
            this.endAttack(40);
        }
    }

    /** 발톱 연타: 앞발을 들었다가 세 번 할퀸다. */
    private void tickClaws(ServerLevel level) {
        this.hold();
        LivingEntity target = this.getTarget();
        int t = this.stateTicks;
        if (t % CLAW == 1 && this.swipes < 3) Cue.cone(level, this, this.getY(), 11.0 * BossScale.TIGER_REACH, 69.0, CLAW_HIT - 1, 0, Cue.METAL);
        if (target != null && t % CLAW < CLAW_HIT - 1) {
            this.faceTowards(target.position(), 0.3f);
        }
        if (t % CLAW == CLAW_HIT) {
            // 한 번 할퀴며 조금 파고든다
            Vec3 lunge = this.forward().scale(0.8);
            this.move(MoverType.SELF, lunge);
            Vec3 from = this.position().add(this.forward().scale(5.0 * BossScale.TIGER_REACH));
            this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 4.0f, 0.5f);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, from.x, this.getY() + 2.0, from.z, 4, 2.0, 0.8, 2.0, 0.0);
            for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, new AABB(BlockPos.containing(from)).inflate(6.0 * BossScale.TIGER_REACH, 4.0 * BossScale.TIGER_REACH, 6.0 * BossScale.TIGER_REACH),
                    e -> e != this && e.isAlive())) {
                Vec3 to = hit.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
                double d = to.length();
                if (d > 11.0 * BossScale.TIGER_REACH || d < 0.1 || to.normalize().dot(this.forward()) < 0.35) {
                    continue; // 앞쪽 부채꼴 밖
                }
                if (hit.hurtServer(level, this.damageSources().mobAttack(this), CLAW_DAMAGE)) {
                    com.example.animalfolklore.effect.BleedingEffect.apply(hit, 60, this);
                    Vec3 push = to.normalize();
                    hit.push(push.x * 0.8, 0.3, push.z * 0.8);
                    hit.hurtMarked = true;
                }
            }
            this.swipes++;
        }
        if (this.swipes >= 3 && t % CLAW == CLAW - 1) {
            this.endAttack(35);
        }
    }

    /** 꼬리 휘두르기: 뒤쪽의 상대를 꼬리로 크게 후려친다. */
    private void tickTail(ServerLevel level) {
        this.hold();
        if (this.stateTicks == 1) Cue.cone(level, this, this.position(), this.forward().scale(-1.0), 14.0 * BossScale.TIGER_REACH, 101.0, TAIL_HIT, Cue.METAL);
        if (this.stateTicks == TAIL_HIT) {
            this.playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 4.0f, 0.5f);
            Vec3 back = this.position().subtract(this.forward().scale(8.0 * BossScale.TIGER_REACH));
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, back.x, this.getY() + 1.5, back.z, 6, 3.0, 0.5, 3.0, 0.0);
            for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(13.0 * BossScale.TIGER_REACH, 3.0, 13.0 * BossScale.TIGER_REACH), e -> e != this && e.isAlive())) {
                Vec3 to = hit.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
                double d = to.length();
                if (d > 14.0 * BossScale.TIGER_REACH || d < 0.1 || to.normalize().dot(this.forward()) > 0.2) {
                    continue; // 뒤쪽 반원만
                }
                if (hit.hurtServer(level, this.damageSources().mobAttack(this), TAIL_DAMAGE)) {
                    Vec3 side = new Vec3(-this.forward().z, 0.0, this.forward().x);
                    Vec3 push = to.normalize().add(side.scale(this.random.nextBoolean() ? 1.0 : -1.0)).normalize();
                    hit.push(push.x * 1.8, 0.6, push.z * 1.8);
                    hit.hurtMarked = true;
                }
            }
        }
        if (this.stateTicks >= TAIL_HIT + 14) {
            this.endAttack(30);
        }
    }

    /** 포효: 고개를 들었다가 크게 포효한다. 주변 플레이어가 1.5초 굳고 앞이 어두워진다. */
    private void tickRoar(ServerLevel level) {
        this.hold();
        if (this.stateTicks == 1) {
            Cue.circle(level, this, 34.0, ROAR_HIT, Cue.DANGER);
            Cue.warn(level, this, true);
        }
        if (this.stateTicks == ROAR_HIT) {
            this.roar(level, true);
            Cue.impact(level, this, this.position(), 20.0, 1.6f, Cue.METAL);
            for (LivingEntity hit : this.arenaVictims(level)) {
                if (hit.distanceTo(this) > 34.0) {
                    continue;
                }
                hit.hurtServer(level, this.damageSources().mobAttack(this), TAIL_DAMAGE);
                hit.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 4));
                hit.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
            }
            this.roarCooldown = 400;
        }
        if (this.stateTicks >= ROAR_HIT + 16) {
            this.endAttack(20);
        }
    }

    // ------------------------------------------------------------------ 2단계: 쇠의 기운

    private void enterPhaseTwo(ServerLevel level) {
        this.phaseTwo = true;
        this.roar(level, true);
        this.broadcast(level, Component.translatable("message.animalfolklore.white_tiger_phase_two").withStyle(ChatFormatting.WHITE));
        if (this.getState() != POUNCE) {
            this.setState(PROWL);
        }
    }

    /** 쇠칼날 비: 하늘을 향해 포효하면 각 상대 둘레에 칼날 여섯이 1.2초 뒤 떨어진다. */
    private void tickBlades(ServerLevel level) {
        this.hold();
        if (this.stateTicks == 12) {
            this.roar(level, false);
            for (Player p : this.arenaPlayers(level)) {
                this.strikes.add(new Strike(new Vec3(p.getX(), p.getY(), p.getZ()), 24, true));
                for (int i = 0; i < 5; i++) {
                    double a = this.random.nextDouble() * Math.PI * 2.0, r = 2.0 + this.random.nextDouble() * 4.0;
                    this.strikes.add(new Strike(new Vec3(p.getX() + Math.cos(a) * r, p.getY(), p.getZ() + Math.sin(a) * r), 24 + i * 3, true));
                }
            }
        }
        if (this.stateTicks == 12) for (Strike s : this.strikes) if (s.blade()) Cue.circle(level, this, s.pos(), 1.7, s.fuse(), Cue.METAL);
        if (this.stateTicks >= 30) {
            this.endAttack(45);
        }
    }

    /** 쇠창살: 앞발로 땅을 내리치면 상대 쪽으로 쇠창살이 차례로 솟는다. */
    private void tickSpikesState(ServerLevel level) {
        this.hold();
        LivingEntity target = this.getTarget();
        if (this.stateTicks == 1) Cue.line(level, this, this.getY(), 5.0 * BossScale.TIGER_REACH + 14 * 1.8, 3.0, SPIKES_HIT, 0, Cue.METAL);
        if (target != null && this.stateTicks < SPIKES_HIT - 5) {
            this.faceTowards(target.position(), 0.3f);
        }
        if (this.stateTicks == SPIKES_HIT && target != null) {
            this.playSound(SoundEvents.ANVIL_LAND, 3.0f, 0.5f);
            Vec3 dir = this.forward();   // 땅에 그어진 줄 그대로
            Cue.impact(level, this, this.position().add(dir.scale(3.0 * BossScale.TIGER_REACH)), 4.0, 1.0f, Cue.METAL);
            Vec3 start = this.position().add(dir.scale(5.0 * BossScale.TIGER_REACH));
            for (int i = 0; i < 14; i++) {
                Vec3 p = start.add(dir.scale(i * 1.8));
                this.strikes.add(new Strike(new Vec3(p.x, this.getY(), p.z), 4 + i * 2, false));
            }
        }
        if (this.stateTicks >= SPIKES_HIT + 14) {
            this.endAttack(40);
        }
    }

    private void tickStrikes(ServerLevel level) {
        if (this.strikes.isEmpty()) {
            return;
        }
        ItemParticleOption blade = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.IRON_SWORD));
        BlockParticleOption iron = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.IRON_BARS.defaultBlockState());
        List<Strike> next = new ArrayList<>();
        for (Strike s : this.strikes) {
            int fuse = s.fuse() - 1;
            Vec3 p = s.pos();
            if (fuse > 0) {
                if (s.blade() && fuse % 3 == 0) {   // 예고: 땅에 쇳빛이 번득이고 하늘에서 칼날이 내려온다
                    level.sendParticles(ParticleTypes.ENCHANTED_HIT, p.x, p.y + 0.2, p.z, 4, 0.6, 0.05, 0.6, 0.0);
                    level.sendParticles(blade, p.x, p.y + 4.0 + fuse * 0.5, p.z, 1, 0.1, 0.1, 0.1, 0.0);
                } else if (!s.blade() && fuse % 2 == 0) {
                    level.sendParticles(ParticleTypes.CRIT, p.x, p.y + 0.2, p.z, 3, 0.4, 0.05, 0.4, 0.0);
                }
                next.add(new Strike(p, fuse, s.blade()));
                continue;
            }
            if (s.blade()) {
                level.sendParticles(blade, p.x, p.y + 1.0, p.z, 16, 0.4, 1.2, 0.4, 0.2);
                level.sendParticles(ParticleTypes.CRIT, p.x, p.y + 0.5, p.z, 20, 0.6, 0.6, 0.6, 0.3);
                level.playSound(null, BlockPos.containing(p), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.8f, 1.6f);
            } else {
                for (int h = 0; h < 3; h++) {
                    level.sendParticles(iron, p.x, p.y + h, p.z, 8, 0.3, 0.3, 0.3, 0.1);
                }
                level.playSound(null, BlockPos.containing(p), SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 0.8f, 0.7f);
            }
            double radius = s.blade() ? 1.6 : 1.4;
            AABB box = new AABB(p.x - radius, p.y - 0.5, p.z - radius, p.x + radius, p.y + 3.0, p.z + radius);
            for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != this && e.isAlive())) {
                if (hit.hurtServer(level, com.example.animalfolklore.combat.BossElement.METAL.by(level, this), s.blade() ? BLADE_DAMAGE : SPIKE_DAMAGE)) {
                    com.example.animalfolklore.effect.BleedingEffect.apply(hit, 60, this);
                    if (!s.blade()) {
                        hit.push(0.0, 0.8, 0.0);
                        hit.hurtMarked = true;
                    }
                }
            }
        }
        this.strikes.clear();
        this.strikes.addAll(next);
    }

    /** 칼바람: 2단계 동안 마당 안 모두에게 1초마다 베임 피해 2 (방어구 무시). 막는 장비 한 부위면 절반, 두 부위면 막힌다. */
    private void tickGale(ServerLevel level) {
        if (this.tickCount % 20 != 0) {
            return;
        }
        DamageSource gale = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(GALE_DAMAGE), this);
        for (LivingEntity hit : this.arenaVictims(level)) {
            if (hit.hurtServer(level, gale, GALE_AMOUNT)) {
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, hit.getX(), hit.getY() + hit.getBbHeight() * 0.5, hit.getZ(), 1, 0.2, 0.3, 0.2, 0.0);
                level.sendParticles(ParticleTypes.CRIT, hit.getX(), hit.getY() + hit.getBbHeight() * 0.5, hit.getZ(), 6, 0.4, 0.4, 0.4, 0.2);
            }
        }
        // 마당을 가르는 쇳빛 바람
        Vec3 c = this.center();
        for (int i = 0; i < 20; i++) {
            double a = this.random.nextDouble() * Math.PI * 2.0, r = this.random.nextDouble() * R;
            level.sendParticles(ParticleTypes.CRIT, c.x + Math.cos(a) * r, c.y + 0.5 + this.random.nextDouble() * 4.0, c.z + Math.sin(a) * r,
                    1, 0.0, 0.0, 0.0, 0.4);
        }
    }

    // ------------------------------------------------------------------ 공통

    private void impact(ServerLevel level, Vec3 at, double radius, float damage) {
        Cue.impact(level, this, at, radius, 1.6f, Cue.METAL);
        level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.5, at.z, 3, radius * 0.4, 0.3, radius * 0.4, 0.0);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE_BRICKS.defaultBlockState()),
                at.x, at.y + 0.3, at.z, 80, radius * 0.5, 0.3, radius * 0.5, 0.2);
        level.playSound(null, BlockPos.containing(at), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2.5f, 0.7f);
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, new AABB(BlockPos.containing(at)).inflate(radius), e -> e != this && e.isAlive())) {
            double d = hit.position().distanceTo(at);
            if (d <= radius && hit.hurtServer(level, this.damageSources().mobAttack(this), damage)) {
                com.example.animalfolklore.effect.BleedingEffect.apply(hit, 60, this);
                Vec3 out = hit.position().subtract(at).normalize();
                hit.push(out.x * 1.3, 0.6, out.z * 1.3);
                hit.hurtMarked = true;
            }
        }
    }

    private void contactDamage(ServerLevel level) {
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.5), e -> e != this && e.isAlive())) {
            hit.hurtServer(level, this.damageSources().mobAttack(this), CONTACT_DAMAGE);
        }
    }

    private void roar(ServerLevel level, boolean big) {
        level.playSound(null, this.blockPosition(), com.example.animalfolklore.registry.ModSounds.WHITE_TIGER_ROAR.get(), SoundSource.HOSTILE, big ? 8.0f : 5.0f,
                0.95f + this.random.nextFloat() * 0.1f);
        level.playSound(null, this.blockPosition(), SoundEvents.POLAR_BEAR_WARNING, SoundSource.HOSTILE, big ? 2.5f : 1.5f, 0.45f); // 무게감
        if (big) {
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 5.0, this.getZ(), 80, 4.0, 2.0, 4.0, 0.2);
        }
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
        if (source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypes.IN_WALL)) {
            return false;
        }
        if (this.getState() == EMERGING) {
            return false;
        }
        if (this.getTarget() == null && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            // 노릴 상대가 없을 때(쉬는 중): 주변 피해는 무시, 누가 때린 피해는 1/20
            if (source.getEntity() == null) {
                return false;
            }
            amount *= 0.05f;
        }
        return super.hurtServer(level, source, amount);
    }

    /** 4초 동안 엎드려 흰 빛으로 흩어진다. */
    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (this.level() instanceof ServerLevel level) {
            if (this.deathTime == 1) {
                this.bossBar.removeAllPlayers();
                this.strikes.clear();
                level.playSound(null, this.blockPosition(), com.example.animalfolklore.registry.ModSounds.WHITE_TIGER_DEATH.get(), SoundSource.HOSTILE, 8.0f, 1.0f);
            }
            if (this.deathTime % 5 == 0) {
                level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 2.0, this.getZ(), 30, 4.0, 2.0, 4.0, 0.05);
                level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 2.0, this.getZ(), 30, 4.0, 2.0, 4.0, 0.2);
            }
            if (this.deathTime >= 80 && !this.isRemoved()) {
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 2.0, this.getZ(), 2, 2.0, 1.0, 2.0, 0.0);
                this.remove(Entity.RemovalReason.KILLED);
            }
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level) {
            this.broadcast(level, Component.translatable("message.animalfolklore.white_tiger_defeated").withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        super.remove(reason);
        this.bossBar.removeAllPlayers();
    }

    // ------------------------------------------------------------------ 소리

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return com.example.animalfolklore.registry.ModSounds.WHITE_TIGER_GROWL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return com.example.animalfolklore.registry.ModSounds.WHITE_TIGER_SNARL.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return com.example.animalfolklore.registry.ModSounds.WHITE_TIGER_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        return 0.92f + this.random.nextFloat() * 0.16f;
    }

    @Override
    protected float getSoundVolume() {
        return 4.0f;
    }

    /** 덮치기 중 공중에 떠 있는가 (모델용 서버 값, 클라이언트는 상태와 나이로 판단). */
    public boolean isAirborne() {
        return this.airborne;
    }
}
