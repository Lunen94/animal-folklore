package com.example.animalfolklore.aspido;

import com.example.animalfolklore.combat.Cue;
import com.example.animalfolklore.registry.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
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
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.fish.Pufferfish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 아스피도켈론 (중세 유럽 동물지): 섬인 줄 알고 내렸던 거대한 바다거북. 중간보스급.
 * 따뜻한 바다의 작은 섬으로 잠들어 있다가, 섬 위에 밝은 빛(횃불 등)이 10초 넘게 있거나 플레이어가 30초 넘게 머물면 깨어난다.
 * 등에는 그 섬(블록)을 그대로 지고 있다.
 * <ul>
 *   <li><b>바다 꺼짐</b>: 둘레 반지름 12의 바닷물이 한순간에 사라지고(바닥 2칸만 남김) 플레이어와 함께 바닥으로 떨어진다. 10초 뒤 물이 다시 찬다.</li>
 *   <li><b>향기 흡입</b>: 입을 벌려 향기를 뿜고 앞쪽 25블록의 모든 것을 4초 동안 끌어당긴다. 입에 닿으면 물기 16.</li>
 *   <li><b>등껍질 덩굴</b>: 등의 이끼·덩굴이 뻗어 둘레 14블록을 휘감는다 (속박 3초 + 독 + 6).</li>
 *   <li><b>물고기 떼</b>: 입 냄새에 끌려온 복어 떼 (30초 뒤 흩어진다).</li>
 *   <li><b>물기둥 분수</b>: 1초 예고 뒤 플레이어 발밑에서 물기둥이 솟아 높이 띄운다 (6). 바다가 꺼진 동안이면 떨어질 때 다친다.</li>
 *   <li>머리 가까이 오면 물기 14. 체력 절반 아래에서 기술 간격이 짧아진다.</li>
 *   <li>1분 동안 아무도 없으면 다시 잠들어 그 자리에 섬이 된다.</li>
 * </ul>
 */
public class AspidochelonEntity extends PathfinderMob implements IEntityWithComplexSpawn, com.example.animalfolklore.midboss.MidbossLair.Bound {
    private static final EntityDataAccessor<Integer> DATA_CAST = SynchedEntityData.defineId(AspidochelonEntity.class, EntityDataSerializers.INT);
    public static final int SUCK = 1, VINES = 2, FISH = 3, GEYSER = 4, COLLAPSE = 5, BITE = 6;
    /** 몸의 바닥이 섬의 심장보다 이만큼 아래 (등에 진 섬이 원래 높이에 오게). */
    public static final float SINK = 4.0f;
    private static final int COLLAPSE_R = 12, REFILL_AFTER = 200;

    private final ServerBossEvent bossBar = new ServerBossEvent(Component.translatable("entity.animalfolklore.aspidochelone"),
            BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_10);
    /** 등에 진 섬 (심장 기준 칸 좌표). */
    private Map<BlockPos, BlockState> island = new HashMap<>();
    private @Nullable BlockPos home;
    /** 현무의 해저 신전 제단 (중간보스 자리). */
    private @Nullable BlockPos lair;
    private int castTicks, castAge, skillCooldown = 60, biteCooldown, aloneTicks;
    // 기본 공격 16: 약패턴 = 8, 물기둥 분수 = 큰 패턴 ×1.4
    private static final float WEAK = 8.0f, GEYSER_DMG = 22.4f;
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(18, 5);
    /** 발악: 섬이 잠수한다 — 큰 바다의 귀환 (체력 40%, 6초, 전멸형). 8칸 위나 배 위면 무사 */
    private final com.example.animalfolklore.combat.Desperation desperation = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.aspidochelone.0", 0.4f, 6, com.example.animalfolklore.combat.Desperation.Kind.WIPE, 40)
            .onTick((l, b, left, total) -> {
                if (left % 4 == 0) {
                    l.sendParticles(ParticleTypes.SPLASH, b.getX(), b.getY() + 2, b.getZ(), 120, 14, 1, 14, 0.3);
                    l.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, b.getX(), b.getY(), b.getZ(), 60, 16, 1, 16, 0.2);
                }
            });
    {
        this.desperation.safe(com.example.animalfolklore.combat.Desperation.high(this.desperation, 8).or(com.example.animalfolklore.combat.Desperation.riding()));
    }
    private Vec3 aim = Vec3.ZERO;
    private final List<BlockPos> drained = new ArrayList<>();
    private int refillIn;
    private final List<UUID> fish = new ArrayList<>();
    private int fishLife;
    private final List<Vec3> geysers = new ArrayList<>();

    public AspidochelonEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 200;
        this.setPersistenceRequired();
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 900.0)
                .add(Attributes.ARMOR, 20.0)
                .add(Attributes.ARMOR_TOUGHNESS, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.1)
                .add(Attributes.ATTACK_DAMAGE, 16.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CAST, 0);
    }

    public int cast() {
        return this.entityData.get(DATA_CAST);
    }

    public Map<BlockPos, BlockState> island() {
        return this.island;
    }

    @Override
    public @Nullable BlockPos lair() {
        return this.lair;
    }

    @Override
    public void setLair(@Nullable BlockPos lair) {
        this.lair = lair;
    }

    public void wake(BlockPos heart, Map<BlockPos, BlockState> island) {
        this.home = heart;
        this.island = island;
    }

    public boolean isPhaseTwo() {
        return this.getHealth() <= this.getMaxHealth() * 0.5f;
    }

    // ------------------------------------------------------------------ 성질

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public boolean canBeCollidedWith(@Nullable Entity other) {
        return true;   // 등 위에 설 수 있다
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !effect.getEffect().is(MobEffects.POISON) && !effect.getEffect().is(ModEffects.BINDING) && super.canBeAffected(effect);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypes.DROWN) || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.FALL)) return false;
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && source.getEntity() instanceof LivingEntity a && !(a instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            if (this.getTarget() == null || !this.getTarget().isAlive()) this.setTarget(a);
        }
        return hurt;
    }

    private Vec3 headPos() {
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        return this.position().add(-Mth.sin(yaw) * 9.0, 1.5, Mth.cos(yaw) * 9.0);
    }

    private boolean isFoe(LivingEntity e) {
        if (e == this || !e.isAlive() || e instanceof AspidochelonEntity || e instanceof Pufferfish) return false;
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator();
        if (e instanceof com.example.animalfolklore.standin.StandInEntity) return true;   // 시험용 대타
        return e == this.getTarget() || (e instanceof Mob m && m.getTarget() == this);
    }

    private List<LivingEntity> foes(ServerLevel level, double r) {
        return level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r), this::isFoe);
    }

    // ------------------------------------------------------------------ 저장 · 소환 자료

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (this.home != null) out.putLong("Home", this.home.asLong());
        if (this.lair != null) out.putLong("Lair", this.lair.asLong());
        List<BlockState> states = new ArrayList<>();
        int[] pos = new int[this.island.size()];
        int i = 0;
        for (var e : this.island.entrySet()) {
            pos[i++] = pack(e.getKey());
            states.add(e.getValue());
        }
        out.putIntArray("IslandPos", pos);
        out.store("IslandState", BlockState.CODEC.listOf(), states);
        int[] dr = new int[this.drained.size() * 3];
        for (int j = 0; j < this.drained.size(); j++) {
            BlockPos p = this.drained.get(j);
            dr[j * 3] = p.getX(); dr[j * 3 + 1] = p.getY(); dr[j * 3 + 2] = p.getZ();
        }
        out.putIntArray("Drained", dr);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        in.getLong("Home").ifPresent(h -> this.home = BlockPos.of(h));
        in.getLong("Lair").ifPresent(h -> this.lair = BlockPos.of(h));
        int[] pos = in.getIntArray("IslandPos").orElse(new int[0]);
        List<BlockState> states = in.read("IslandState", BlockState.CODEC.listOf()).orElse(List.of());
        this.island = new HashMap<>();
        for (int i = 0; i < Math.min(pos.length, states.size()); i++) this.island.put(unpack(pos[i]), states.get(i));
        int[] dr = in.getIntArray("Drained").orElse(new int[0]);
        this.drained.clear();
        for (int j = 0; j + 2 < dr.length; j += 3) this.drained.add(new BlockPos(dr[j], dr[j + 1], dr[j + 2]));
        if (!this.drained.isEmpty()) this.refillIn = 20;
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(this.island.size());
        for (var e : this.island.entrySet()) {
            buf.writeInt(pack(e.getKey()));
            buf.writeVarInt(Block.getId(e.getValue()));
        }
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf buf) {
        int n = buf.readVarInt();
        Map<BlockPos, BlockState> m = new HashMap<>();
        for (int i = 0; i < n; i++) m.put(unpack(buf.readInt()), Block.stateById(buf.readVarInt()));
        this.island = m;
    }

    static int pack(BlockPos p) {
        return ((p.getX() + 512) & 1023) << 20 | ((p.getY() + 512) & 1023) << 10 | ((p.getZ() + 512) & 1023);
    }

    static BlockPos unpack(int v) {
        return new BlockPos(((v >> 20) & 1023) - 512, ((v >> 10) & 1023) - 512, (v & 1023) - 512);
    }

    // ------------------------------------------------------------------ 행동

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.home == null) this.home = BlockPos.containing(this.getX(), this.getY() + SINK, this.getZ());
        this.tickBossBar(level);
        this.tickRefill(level);
        this.tickFish(level);
        this.tickGeysers(level);
        this.keepAfloat();
        LivingEntity target = this.getTarget();
        if (target == null || !this.isFoe(target) || target.distanceToSqr(this) > 48 * 48) {
            target = null;
            this.setTarget(null);
            var near = this.foes(level, 32);
            if (!near.isEmpty()) {
                near.sort((a, b) -> Double.compare(a.distanceToSqr(this), b.distanceToSqr(this)));
                target = near.get(0);
                this.setTarget(target);
            }
        }
        if (target == null) {
            if (++this.aloneTicks > 1200) this.sleep(level);
            return;
        }
        this.aloneTicks = 0;
        if (this.desperation.tick(level, this)) return;
        if (this.cast() != 0) {
            this.castAge++;
            this.tickCast(level, target);
            if (--this.castTicks <= 0) this.entityData.set(DATA_CAST, 0);
            return;
        }
        // 천천히 돌아 상대를 본다
        Vec3 to = target.position().subtract(this.position());
        float want = (float) (Mth.atan2(-to.x, to.z) * Mth.RAD_TO_DEG);
        float yaw = Mth.approachDegrees(this.yBodyRot, want, 1.5f);
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.setYHeadRot(yaw);
        // 집에서 너무 멀어지지 않게 천천히 다가간다
        if (to.horizontalDistance() > 16 && this.home != null && this.position().distanceTo(Vec3.atCenterOf(this.home)) < 24) {
            Vec3 step = to.multiply(1, 0, 1).normalize().scale(0.04);
            this.setPos(this.getX() + step.x, this.getY(), this.getZ() + step.z);
        }
        if (this.biteCooldown > 0) this.biteCooldown--;
        if (this.biteCooldown == 0 && target.position().distanceTo(this.headPos()) < 4.5) {
            this.start(BITE, 14);
            this.biteCooldown = 30;
            return;
        }
        if (--this.skillCooldown > 0) return;
        this.skillCooldown = (this.isPhaseTwo() ? 70 : 110) + this.random.nextInt(40);
        List<Integer> pool = new ArrayList<>(List.of(SUCK, VINES, FISH));
        if (this.bigGate.ready(this.tickCount)) pool = new ArrayList<>(List.of(GEYSER));   // 큰 패턴 차례
        if (this.drained.isEmpty() && this.isInWater()) pool.add(COLLAPSE);
        if (this.drained.isEmpty() && this.isInWater() && this.random.nextInt(3) == 0) pool.add(COLLAPSE);
        int skill = pool.get(this.random.nextInt(pool.size()));
        this.aim = to.multiply(1, 0, 1).normalize();
        if (skill == GEYSER) this.bigGate.bigUsed(this.tickCount);
        else this.bigGate.weakUsed();
        switch (skill) {
            case SUCK -> this.start(SUCK, 100);
            case VINES -> this.start(VINES, 30);
            case FISH -> this.start(FISH, 20);
            case GEYSER -> this.start(GEYSER, 40);
            default -> this.start(COLLAPSE, 40);
        }
    }

    private void start(int kind, int ticks) {
        this.entityData.set(DATA_CAST, kind);
        this.castTicks = ticks;
        this.castAge = 0;
    }

    /** 바다가 꺼진 동안은 떨어지고, 그 밖엔 원래 높이에 떠 있는다. */
    private void keepAfloat() {
        if (!this.drained.isEmpty()) {
            this.setNoGravity(false);
            return;
        }
        this.setNoGravity(true);
        if (this.home == null) return;
        double wantY = this.home.getY() - SINK;
        double dy = wantY - this.getY();
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.6, 0.0, 0.6).add(0, Mth.clamp(dy, -0.2, 0.15), 0));
    }

    private void tickCast(ServerLevel level, LivingEntity target) {
        int t = this.castAge;
        Vec3 head = this.headPos();
        switch (this.cast()) {
            case BITE -> {
                if (t == 1) Cue.circle(level, this, head, 3.8, 7, Cue.DANGER);
                if (t == 8) {
                    level.playSound(null, head.x, head.y, head.z, SoundEvents.TURTLE_EGG_CRACK, SoundSource.HOSTILE, 3.0f, 0.4f);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(head, head).inflate(3.5), this::isFoe)) {
                        e.hurtServer(level, this.damageSources().mobAttack(this), com.example.animalfolklore.combat.Patterns.base(this));
                    }
                }
            }
            case SUCK -> {   // 향기 흡입
                if (t == 1) Cue.cone(level, this, head.y, 25.0, 66.0, 19, 80, Cue.WATER);
                if (t == 1) level.playSound(null, head.x, head.y, head.z, SoundEvents.CONDUIT_ACTIVATE, SoundSource.HOSTILE, 3.0f, 0.5f);
                if (t < 20) {
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER, head.x, head.y, head.z, 4, 1.0, 0.6, 1.0, 0.02);
                    return;
                }
                Vec3 fwd = this.getLookAngle().multiply(1, 0, 1).normalize();
                if (t % 2 == 0) {
                    for (int i = 0; i < 6; i++) {
                        Vec3 p = head.add(fwd.scale(3 + this.random.nextDouble() * 20)).add((this.random.nextDouble() - 0.5) * 8, this.random.nextDouble() * 3 - 1, (this.random.nextDouble() - 0.5) * 8);
                        Vec3 v = head.subtract(p).normalize().scale(0.6);
                        level.sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 0, v.x, v.y, v.z, 1.0);
                    }
                }
                for (Entity e : level.getEntities(this, new AABB(head, head).inflate(25), e -> !(e instanceof AspidochelonEntity)
                        && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
                    Vec3 rel = e.position().subtract(head);
                    if (rel.length() > 25 || rel.normalize().dot(fwd) < 0.35) continue;
                    Vec3 pull = rel.normalize().scale(-0.12);
                    e.push(pull.x, pull.y * 0.5, pull.z);
                    e.hurtMarked = true;
                    if (e instanceof LivingEntity le && rel.length() < 3.0 && this.isFoe(le) && t % 10 == 0) {
                        le.hurtServer(level, this.damageSources().mobAttack(this), WEAK);
                    }
                }
            }
            case VINES -> {   // 등껍질 덩굴
                if (t == 1) Cue.circle(level, this, this.position().add(0, SINK, 0), 14.0 + this.getBbWidth() / 2, 19, Cue.POISON);
                if (t < 20) {
                    level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, this.getX(), this.getY() + SINK + 1.5, this.getZ(), 20, 6, 1, 6, 0);
                    return;
                }
                if (t != 20) return;
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BIG_DRIPLEAF_TILT_DOWN, SoundSource.HOSTILE, 3.0f, 0.5f);
                for (LivingEntity e : this.foes(level, 14)) {
                    if (e.distanceTo(this) > 14 + this.getBbWidth() / 2) continue;
                    if (e.hurtServer(level, this.damageSources().mobAttack(this), WEAK)) {
                        e.addEffect(new MobEffectInstance(ModEffects.BINDING, 60, 0), this);
                        e.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0), this);
                    }
                    level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSS_BLOCK.defaultBlockState()),
                            e.getX(), e.getY() + 0.5, e.getZ(), 20, 0.4, 0.6, 0.4, 0.1);
                }
            }
            case FISH -> {   // 복어 떼
                if (t != 10) return;
                level.playSound(null, head.x, head.y, head.z, SoundEvents.PUFFER_FISH_BLOW_UP, SoundSource.HOSTILE, 3.0f, 0.6f);
                for (LivingEntity e : this.foes(level, 28)) {
                    if (!(e instanceof Player)) continue;
                    for (int i = 0; i < 3; i++) {
                        Pufferfish f = EntityType.PUFFERFISH.create(level, EntitySpawnReason.MOB_SUMMONED);
                        if (f == null) continue;
                        f.snapTo(e.getX() + (this.random.nextDouble() - 0.5) * 4, e.getY() + 0.5, e.getZ() + (this.random.nextDouble() - 0.5) * 4, 0, 0);
                        level.addFreshEntity(f);
                        this.fish.add(f.getUUID());
                    }
                }
                this.fishLife = 600;
            }
            case GEYSER -> {   // 물기둥 분수: 예고 1초
                if (t == 1) {
                    for (LivingEntity e : this.foes(level, 24)) if (e instanceof Player) {
                        this.geysers.add(e.position());
                        Cue.circle(level, this, e.position(), 1.9, 19, Cue.WATER);
                    }
                    level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.HOSTILE, 3.0f, 0.5f);
                }
            }
            case COLLAPSE -> {
                if (t < 30) {
                    level.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, this.getX(), this.getY(), this.getZ(), 30, 10, 2, 10, 0.2);
                    if (t % 10 == 0) level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ELDER_GUARDIAN_AMBIENT, SoundSource.HOSTILE, 3.0f, 0.5f);
                    return;
                }
                if (t == 30) this.collapse(level);
            }
            default -> { }
        }
    }

    /** 바다 꺼짐: 둘레 원 안의 물을 바닥 2칸만 남기고 비운다. 그 자리는 {@link #REFILL_AFTER} 틱 뒤 다시 찬다. */
    private void collapse(ServerLevel level) {
        BlockPos c = this.blockPosition();
        int top = this.home != null ? this.home.getY() : c.getY() + (int) SINK;
        for (int dx = -COLLAPSE_R; dx <= COLLAPSE_R; dx++) {
            for (int dz = -COLLAPSE_R; dz <= COLLAPSE_R; dz++) {
                if (dx * dx + dz * dz > COLLAPSE_R * COLLAPSE_R) continue;
                // 바닥 찾기
                int floor = top;
                while (floor > level.getMinY() && level.getFluidState(new BlockPos(c.getX() + dx, floor - 1, c.getZ() + dz)).is(FluidTags.WATER)) floor--;
                for (int y = floor + 2; y <= top + 1; y++) {
                    BlockPos p = new BlockPos(c.getX() + dx, y, c.getZ() + dz);
                    BlockState s = level.getBlockState(p);
                    if (s.getFluidState().is(FluidTags.WATER) && (s.is(Blocks.WATER) || s.is(Blocks.KELP) || s.is(Blocks.KELP_PLANT)
                            || s.is(Blocks.SEAGRASS) || s.is(Blocks.TALL_SEAGRASS) || s.is(Blocks.BUBBLE_COLUMN))) {
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                        this.drained.add(p);
                    }
                }
            }
        }
        this.refillIn = REFILL_AFTER;
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 6.0f, 0.4f);
        level.sendParticles(ParticleTypes.SPLASH, this.getX(), top + 1, this.getZ(), 300, COLLAPSE_R * 0.7, 0.5, COLLAPSE_R * 0.7, 0.3);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(40))) {
            p.displayClientMessage(Component.translatable("message.animalfolklore.aspidochelone.collapse").withStyle(ChatFormatting.AQUA), true);
        }
    }

    private void tickRefill(ServerLevel level) {
        if (this.drained.isEmpty() || --this.refillIn > 0) return;
        for (BlockPos p : this.drained) {
            if (level.getBlockState(p).isAir()) level.setBlock(p, Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        this.drained.clear();
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundSource.HOSTILE, 4.0f, 0.6f);
    }

    private void tickFish(ServerLevel level) {
        if (this.fish.isEmpty() || --this.fishLife > 0) return;
        for (UUID id : this.fish) {
            Entity e = level.getEntity(id);
            if (e != null) {
                level.sendParticles(ParticleTypes.BUBBLE, e.getX(), e.getY(), e.getZ(), 6, 0.2, 0.2, 0.2, 0.05);
                e.discard();
            }
        }
        this.fish.clear();
    }

    private void tickGeysers(ServerLevel level) {
        if (this.geysers.isEmpty()) return;
        boolean fire = this.cast() != GEYSER || this.castAge >= 20;
        for (Vec3 g : this.geysers) {
            if (!fire) {
                level.sendParticles(ParticleTypes.SPLASH, g.x, g.y + 0.2, g.z, 10, 0.6, 0.1, 0.6, 0.1);
                continue;
            }
            level.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, g.x, g.y, g.z, 80, 0.6, 3.0, 0.6, 0.4);
            level.sendParticles(ParticleTypes.SPLASH, g.x, g.y + 2, g.z, 80, 0.8, 3.0, 0.8, 0.4);
            level.playSound(null, g.x, g.y, g.z, SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 2.0f, 0.5f);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(g, g).inflate(1.6, 3, 1.6), this::isFoe)) {
                com.example.animalfolklore.combat.BossElement.both(level, e, this.damageSources().mobAttack(this), GEYSER_DMG, com.example.animalfolklore.combat.BossElement.WATER.by(level, this), 8.0f);
                e.setDeltaMovement(e.getDeltaMovement().x * 0.3, 1.7, e.getDeltaMovement().z * 0.3);
                e.hurtMarked = true;
            }
        }
        if (fire) this.geysers.clear();
    }

    /** 다시 잠든다: 그 자리에 섬을 내려놓고 사라진다. */
    private void sleep(ServerLevel level) {
        if (!this.drained.isEmpty()) {
            this.refillIn = 0;
            this.tickRefill(level);
        }
        BlockPos h = this.home != null ? this.home : BlockPos.containing(this.getX(), this.getY() + SINK, this.getZ());
        SleepingIsland.place(level, h, this.island);
        level.sendParticles(ParticleTypes.BUBBLE_POP, this.getX(), h.getY(), this.getZ(), 120, 6, 0.5, 6, 0.1);
        this.bossBar.removeAllPlayers();
        this.discard();
    }

    // ------------------------------------------------------------------ 체력바 · 죽음

    private void tickBossBar(ServerLevel level) {
        this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());
        if (this.tickCount % 20 != 0) return;
        for (ServerPlayer p : level.players()) {
            boolean show = p.distanceToSqr(this) < 64 * 64;
            if (show && !this.bossBar.getPlayers().contains(p)) this.bossBar.addPlayer(p);
            else if (!show && this.bossBar.getPlayers().contains(p)) this.bossBar.removePlayer(p);
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        this.bossBar.removeAllPlayers();
        if (this.level() instanceof ServerLevel sl) com.example.animalfolklore.midboss.MidbossLair.report(sl, this.lair);
        if (this.level() instanceof ServerLevel level && !this.drained.isEmpty()) {
            this.refillIn = 0;
            this.tickRefill(level);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        this.bossBar.removeAllPlayers();
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.removePlayer(player);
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
        return SoundEvents.TURTLE_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.3f;
    }

    @Override
    protected float getSoundVolume() {
        return 4.0f;
    }
}
