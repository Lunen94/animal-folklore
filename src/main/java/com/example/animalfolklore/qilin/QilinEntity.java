package com.example.animalfolklore.qilin;

import com.example.animalfolklore.combat.Cue;
import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.effect.BleedingEffect;
import com.example.animalfolklore.effect.ParalysisEffect;
import com.example.animalfolklore.entity.BossEffects;
import com.example.animalfolklore.item.ElementWard;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 기린 (麒麟, 동아시아 설화): 사방신의 한가운데를 다스리는 신수. <b>신급</b> 최종 보스.
 * 엔드의 큰 떠 있는 섬, 하늘이 뚫린 신전에서 동·서·남·북 제단에 청룡·백호·주작·현무의 진기를 바치면 내려온다.
 * <ul>
 *   <li>기본: <b>앞발 차기</b> (앞쪽 5블록, 20 + 밀침).</li>
 *   <li>1. <b>사방 돌진</b>: 제자리에서 뛰어올라 사라진 뒤 동·서·남·북에서 한 번씩(순서는 무작위) 신전을 가로질러 박치기 (22, 엔더 드래곤처럼 크게 튕겨 냄).
 *       돌진 전 1초 동안 그 자리에 나타나 길을 비춘다.</li>
 *   <li>2. <b>번개 방출</b>: 뿔에서 번개. 둘레 반지름 5 원 + 바라보는 쪽으로 길게 30블록 (18 + 마비). 번개 막이 장비를 30% 무시한다.</li>
 *   <li>3. <b>독기의 늪</b>: 피부에서 독기를 뿜어 둘레 바닥에 10초 동안 남는 늪 9곳 (0.5초마다 2 + 독 II).</li>
 *   <li>4. <b>칼날바람</b>: 크게 울부짖어 앞쪽 원뿔(70°, 22블록)로 바람의 칼날 (16, 40% 출혈). 출혈 막이 장비를 30% 무시한다.</li>
 *   <li>5. <b>금신</b>: 8초 동안 몸이 금빛으로 빛나며 느려지고(이동 절반) 받는 피해 절반. 끝나면 받은 피해의 절반을 반지름 16 폭발로 돌려준다 (최소 8, 한도 없음).</li>
 *   <li>6. <b>비늘 비</b>: 허공을 밟고 뛰어올라 신전 위를 돌며 비늘을 떨군다. 떨어진 비늘은 1.5초 뒤 터진다 (반지름 2.5, 12 + 불).</li>
 *   <li>7. <b>서리 갈기</b>: 갈기를 털면 10초 동안 하얗게 빛나며 둘레 6블록에 냉기(1초마다 3), 지나간 자리에 8초 동안 서리가 남는다 (0.5초마다 2 + 느림 II).</li>
 *   <li>체력 절반 아래(2단계): 기술 간격이 짧아지고 돌진이 빨라진다.</li>
 *   <li>신수의 저항 (사방신과 같은 규칙) + 독 면역(독기의 주인). 떨어짐·불 피해 없음. 상대가 없으면 신전 가운데로 돌아가 쉬며 1초마다 1% 회복.</li>
 * </ul>
 */
public class QilinEntity extends PathfinderMob {
    public static final ResourceKey<DamageType> THUNDER_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("qilin_thunder"));
    public static final ResourceKey<DamageType> FROST_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("qilin_frost"));

    private static final EntityDataAccessor<Integer> DATA_CAST = SynchedEntityData.defineId(QilinEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_GOLDEN = SynchedEntityData.defineId(QilinEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_FROST = SynchedEntityData.defineId(QilinEntity.class, EntityDataSerializers.BOOLEAN);
    public static final int KICK = 1, DASH = 2, THUNDER = 3, MIASMA = 4, GALE = 5, GOLDEN = 6, SCALES = 7, FROST = 8;

    /** 신전 마당 반지름 (템플릿과 같다). */
    public static final double ARENA = 24.0;
    private static final Identifier SLOW_ID = AnimalFolklore.id("qilin_golden_slow");
    private static final float KICK_DAMAGE = 20, DASH_DAMAGE = 22, THUNDER_AMOUNT = 18, GALE_DAMAGE = 16, SCALE_DAMAGE = 12,
            MIASMA_DAMAGE = 2, FROST_AURA = 3, FROST_TRAIL = 2;
    /** 번개·출혈 막이를 무시하는 비율. */
    public static final float PIERCE = 0.3f;

    private final ServerBossEvent bossBar = new ServerBossEvent(Component.translatable("entity.animalfolklore.qilin"),
            BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10);
    private @Nullable BlockPos home;
    private int castTicks, castAge;
    private int skillCooldown = 80, meleeCooldown, idleTicks;
    private int lastSkill;
    private Vec3 aim = Vec3.ZERO;
    // 사방 돌진
    private final List<int[]> dashOrder = new ArrayList<>();
    private final Set<Integer> dashHit = new HashSet<>();
    // 금신
    private int goldenTicks;
    private float stored;
    // 서리 갈기
    private int frostTicks;
    private final List<Patch> frostPatches = new ArrayList<>();
    private final List<Patch> swamps = new ArrayList<>();
    private final List<Scale> scales = new ArrayList<>();

    private record Patch(Vec3 pos, double radius, int life) {}
    private record Scale(Vec3 pos, Vec3 vel, boolean landed, int fuse) {}

    public QilinEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 1500;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 3000.0)
                .add(Attributes.ARMOR, 24.0)
                .add(Attributes.ARMOR_TOUGHNESS, 14.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 20.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 64.0)
                .add(Attributes.STEP_HEIGHT, 2.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CAST, 0);
        builder.define(DATA_GOLDEN, false);
        builder.define(DATA_FROST, false);
    }

    public int cast() {
        return this.entityData.get(DATA_CAST);
    }

    public boolean isGolden() {
        return this.entityData.get(DATA_GOLDEN);
    }

    public boolean isFrostMane() {
        return this.entityData.get(DATA_FROST);
    }

    public boolean isPhaseTwo() {
        return this.getHealth() <= this.getMaxHealth() * 0.5f;
    }

    public void setHome(BlockPos home) {
        this.home = home;
    }

    private Vec3 center() {
        return this.home == null ? this.position() : Vec3.atBottomCenterOf(this.home);
    }

    // ------------------------------------------------------------------ 성질

    @Override
    public boolean removeWhenFarAway(double dist) {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (effect.getEffect().is(MobEffects.POISON)) return false;          // 독기의 주인
        return BossEffects.canAffect(this, effect, Set.of());
    }

    @Override
    public boolean addEffect(MobEffectInstance effect, @Nullable Entity source) {
        MobEffectInstance halved = BossEffects.halved(effect);
        boolean added = super.addEffect(halved, source);
        if (added) BossEffects.onAdded(this, halved);
        return added;
    }

    @Override
    public void tick() {
        Vec3 before = this.position();
        super.tick();
        if (!this.level().isClientSide()) {
            if (this.cast() != DASH && this.cast() != SCALES) BossEffects.afterTick(this, before);
        } else {
            this.clientEffects();
        }
    }

    private void clientEffects() {
        Level level = this.level();
        if (this.isGolden() && this.random.nextInt(2) == 0) {
            level.addParticle(new DustParticleOptions(0xFFD34A, 1.6f), this.getRandomX(1.0), this.getRandomY(), this.getRandomZ(1.0), 0, 0, 0);
        }
        if (this.isFrostMane() && this.random.nextInt(2) == 0) {
            level.addParticle(ParticleTypes.SNOWFLAKE, this.getRandomX(0.8), this.getY() + this.getBbHeight() * 0.8, this.getRandomZ(0.8), 0, -0.02, 0);
        }
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypes.FALL) || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.DROWN)
                || source.is(THUNDER_DAMAGE) || source.is(FROST_DAMAGE) || source.getEntity() == this) return false;
        if (this.cast() == DASH && this.isInvisible()) return false;          // 사라진 동안은 닿지 않는다
        if (this.isGolden()) amount *= 0.5f;
        float before = this.getHealth();
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.isGolden()) this.stored += Math.max(0.0f, before - this.getHealth());
        if (hurt && source.getEntity() instanceof LivingEntity attacker && attacker != this
                && !(attacker instanceof Player p && (p.isCreative() || p.isSpectator()))
                && (this.getTarget() == null || !this.getTarget().isAlive())) {
            this.setTarget(attacker);
        }
        return hurt;
    }

    // ------------------------------------------------------------------ 저장

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (this.home != null) out.putLong("Home", this.home.asLong());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        in.getLong("Home").ifPresent(h -> this.home = BlockPos.of(h));
    }

    // ------------------------------------------------------------------ 행동

    private boolean isFoe(LivingEntity e) {
        if (e == this || !e.isAlive() || e instanceof QilinEntity) return false;
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator();
        return e == this.getTarget() || (e instanceof Mob m && m.getTarget() == this);
    }

    private List<LivingEntity> foesIn(ServerLevel level, AABB box) {
        return level.getEntitiesOfClass(LivingEntity.class, box, this::isFoe);
    }

    private List<LivingEntity> arenaFoes(ServerLevel level) {
        Vec3 c = this.center();
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(ARENA + 8, 16, ARENA + 8),
                e -> this.isFoe(e) && e.position().distanceToSqr(c.x, e.getY(), c.z) < (ARENA + 8) * (ARENA + 8));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.home == null) this.home = this.blockPosition();
        this.updateBossBar(level);
        this.tickGolden(level);
        this.tickFrostMane(level);
        this.tickSwamps(level);
        this.tickScales(level);
        if (BossEffects.isStunned(this) && this.cast() != DASH && this.cast() != SCALES) {
            this.getNavigation().stop();
            return;
        }
        if (this.cast() != 0) {
            this.castAge++;
            this.tickCast(level);
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null || !this.isFoe(target) || target.position().distanceTo(this.center()) > ARENA + 16) {
            target = null;
            this.setTarget(null);
            List<LivingEntity> foes = this.arenaFoes(level);
            if (!foes.isEmpty()) {
                foes.sort((a, b) -> Double.compare(a.distanceToSqr(this), b.distanceToSqr(this)));
                target = foes.get(0);
                this.setTarget(target);
            }
        }
        if (target == null) {
            this.idleTicks++;
            Vec3 c = this.center();
            if (this.position().distanceTo(c) > 2.0 && this.getNavigation().isDone()) this.getNavigation().moveTo(c.x, c.y, c.z, 0.9);
            if (this.idleTicks > 200 && this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) {
                this.heal(this.getMaxHealth() * 0.01f);
            }
            return;
        }
        this.idleTicks = 0;
        double dist = this.distanceTo(target);
        this.getLookControl().setLookAt(target, 30.0f, 30.0f);
        if (dist > 4.5) this.getNavigation().moveTo(target, 1.1);
        else this.getNavigation().stop();
        if (this.meleeCooldown > 0) this.meleeCooldown--;
        if (dist < 6.0 && this.meleeCooldown == 0) {
            this.startCast(level, KICK, 16);
            this.meleeCooldown = this.isPhaseTwo() ? 22 : 30;
            return;
        }
        if (--this.skillCooldown > 0) return;
        this.skillCooldown = (this.isPhaseTwo() ? 70 : 110) + this.random.nextInt(40);
        List<Integer> pool = new ArrayList<>(List.of(DASH, THUNDER, MIASMA, GALE, SCALES));
        if (this.goldenTicks == 0) pool.add(GOLDEN);
        if (this.frostTicks == 0) pool.add(FROST);
        if (pool.size() > 1) pool.remove((Integer) this.lastSkill);
        int skill = pool.get(this.random.nextInt(pool.size()));
        this.lastSkill = skill;
        switch (skill) {
            case DASH -> this.startCast(level, DASH, 1000);
            case THUNDER -> this.startCast(level, THUNDER, 40);
            case MIASMA -> this.startCast(level, MIASMA, 30);
            case GALE -> this.startCast(level, GALE, 32);
            case GOLDEN -> this.startCast(level, GOLDEN, 20);
            case SCALES -> this.startCast(level, SCALES, 170);
            default -> this.startCast(level, FROST, 24);
        }
    }

    private void startCast(ServerLevel level, int kind, int ticks) {
        this.entityData.set(DATA_CAST, kind);
        this.castTicks = ticks;
        this.castAge = 0;
        this.getNavigation().stop();
        LivingEntity target = this.getTarget();
        Vec3 toTarget = target == null ? this.getLookAngle() : target.position().subtract(this.position());
        this.aim = new Vec3(toTarget.x, 0, toTarget.z).normalize();
        if (this.aim.lengthSqr() < 1.0e-4) this.aim = new Vec3(0, 0, 1);
        switch (kind) {
            case DASH -> {
                this.dashOrder.clear();
                this.dashOrder.addAll(List.of(new int[]{1, 0}, new int[]{-1, 0}, new int[]{0, 1}, new int[]{0, -1}));
                Collections.shuffle(this.dashOrder, new java.util.Random(this.random.nextLong()));
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.HORSE_ANGRY, SoundSource.HOSTILE, 4.0f, 0.5f);
            }
            case KICK -> Cue.circle(level, this, this.position().add(this.aim.scale(5.4)), 4.4, 9, Cue.GOLD);
            case THUNDER -> {
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.HOSTILE, 2.0f, 1.5f);
                Cue.circle(level, this, this.position(), 5.0, 22, Cue.WIND);
                Cue.line(level, this, this.position(), this.aim, 30.0, 4.0, 22, Cue.WIND);
            }
            case MIASMA -> level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_SHOOT, SoundSource.HOSTILE, 3.0f, 0.6f);
            case GALE -> {
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 4.0f, 0.7f);
                Cue.cone(level, this, this.position(), this.aim, 22.0, 35.0, 20, Cue.METAL);
            }
            case GOLDEN -> level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 4.0f, 0.6f);
            case SCALES -> level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.HORSE_JUMP, SoundSource.HOSTILE, 4.0f, 0.5f);
            case FROST -> level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.HORSE_BREATHE, SoundSource.HOSTILE, 4.0f, 0.5f);
            default -> { }
        }
    }

    private void endCast() {
        this.entityData.set(DATA_CAST, 0);
        this.castTicks = 0;
        this.noPhysics = false;
        this.setNoGravity(false);
        this.setInvisible(false);
    }

    private void tickCast(ServerLevel level) {
        int kind = this.cast();
        LivingEntity target = this.getTarget();
        if (target != null && kind != DASH && kind != SCALES && kind != THUNDER && kind != GALE) {
            this.getLookControl().setLookAt(target, 30.0f, 30.0f);
        }
        switch (kind) {
            case KICK -> this.tickKick(level);
            case DASH -> this.tickDash(level);
            case THUNDER -> this.tickThunder(level);
            case MIASMA -> this.tickMiasma(level);
            case GALE -> this.tickGale(level);
            case GOLDEN -> this.tickGoldenStart(level);
            case SCALES -> this.tickScaleRun(level);
            case FROST -> this.tickFrostStart(level);
            default -> this.endCast();
        }
        if (this.cast() != 0 && --this.castTicks <= 0) this.endCast();
    }

    private void face(Vec3 dir) {
        float yaw = (float) (Mth.atan2(-dir.x, dir.z) * Mth.RAD_TO_DEG);
        this.setYRot(yaw);
        this.setYBodyRot(yaw);
        this.setYHeadRot(yaw);
    }

    // ---- 기본: 앞발 차기
    private void tickKick(ServerLevel level) {
        if (this.castAge != 9) return;
        Vec3 fwd = this.getLookAngle().multiply(1, 0, 1).normalize();
        Vec3 at = this.position().add(fwd.scale(5.4));   // 커진 몸 (렌더 3.6배) 앞발 끝
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, this.getY() + 1.5, at.z, 2, 0.6, 0.3, 0.6, 0);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.HORSE_STEP_WOOD, SoundSource.HOSTILE, 3.0f, 0.5f);
        for (LivingEntity hit : this.foesIn(level, new AABB(at, at).inflate(4.0, 4.0, 4.0))) {
            if (hit.hurtServer(level, this.damageSources().mobAttack(this), KICK_DAMAGE)) {
                hit.knockback(1.4, -fwd.x, -fwd.z);
                hit.hurtMarked = true;
            }
        }
    }

    // ---- 1. 사방 돌진
    private static final int DASH_LEAP = 16, DASH_EACH = 50, DASH_WARN = 20;

    private void tickDash(ServerLevel level) {
        Vec3 c = this.center();
        int t = this.castAge;
        if (t < DASH_LEAP) {
            // 제자리 높이뛰기 → 사라짐
            if (t == 1) this.setDeltaMovement(0, 1.3, 0);
            if (t == DASH_LEAP - 1) {
                level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 2, this.getZ(), 50, 1.2, 1.5, 1.2, 0.15);
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 3.0f, 0.5f);
                this.setInvisible(true);
                this.noPhysics = true;
                this.setNoGravity(true);
                this.setDeltaMovement(Vec3.ZERO);
            }
            return;
        }
        int k = (t - DASH_LEAP) / DASH_EACH, s = (t - DASH_LEAP) % DASH_EACH;
        if (k >= this.dashOrder.size()) {
            // 가운데로 내려선다
            this.setPos(c.x, c.y, c.z);
            this.setInvisible(false);
            level.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y + 1, c.z, 4, 1.5, 0.5, 1.5, 0);
            level.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 3.0f, 0.7f);
            this.endCast();
            return;
        }
        int[] d = this.dashOrder.get(k);
        Vec3 dir = new Vec3(-d[0], 0, -d[1]);                 // 동쪽에서 오면 서쪽으로 달린다
        double half = ARENA - 2;
        Vec3 start = c.add(d[0] * half, 0, d[1] * half);
        int warn = this.isPhaseTwo() ? 14 : DASH_WARN;
        double speed = this.isPhaseTwo() ? 2.4 : 2.0;
        if (s == 0) {
            this.dashHit.clear();
            this.setPos(start.x, start.y, start.z);
            this.face(dir);
            this.setInvisible(false);
            Cue.line(level, this, start, dir, half * 2 + 4, 7.6, warn, Cue.GOLD);
            level.sendParticles(ParticleTypes.END_ROD, start.x, start.y + 2, start.z, 40, 1.0, 1.5, 1.0, 0.1);
            level.playSound(null, start.x, start.y, start.z, SoundEvents.HORSE_ANGRY, SoundSource.HOSTILE, 5.0f, 0.6f);
        }
        if (s < warn) {
            // 예고: 달릴 길을 금빛으로 비춘다
            if (s % 3 == 0) {
                for (int i = 0; i <= 44; i += 2) {
                    Vec3 p = start.add(dir.scale(i));
                    level.sendParticles(new DustParticleOptions(0xFFC830, 1.8f), p.x, p.y + 0.2, p.z, 1, 1.2, 0.05, 1.2, 0);
                }
            }
            return;
        }
        double traveled = (s - warn) * speed;
        if (traveled > half * 2 + 6) {
            if (s == DASH_EACH - 1) this.setInvisible(true);
            return;
        }
        Vec3 from = this.position();
        Vec3 to = start.add(dir.scale(traveled));
        this.setPos(to.x, to.y, to.z);
        if (s % 2 == 0) level.sendParticles(ParticleTypes.CLOUD, to.x, to.y + 0.5, to.z, 6, 1.0, 0.3, 1.0, 0.05);
        if (s == warn) level.playSound(null, to.x, to.y, to.z, SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 4.0f, 0.9f);
        AABB sweep = new AABB(from, to).inflate(3.8, 0, 3.8).expandTowards(0, 8.0, 0);
        for (LivingEntity hit : this.foesIn(level, sweep)) {
            if (!this.dashHit.add(hit.getId())) continue;
            if (hit.hurtServer(level, this.damageSources().mobAttack(this), DASH_DAMAGE)) {
                // 엔더 드래곤 박치기처럼: 달리는 쪽 + 옆으로 크게, 위로 띄운다
                Vec3 side = hit.position().subtract(to).multiply(1, 0, 1);
                side = side.lengthSqr() < 1.0e-3 ? new Vec3(dir.z, 0, -dir.x) : side.normalize();
                hit.push(dir.x * 2.2 + side.x * 1.4, 0.9, dir.z * 2.2 + side.z * 1.4);
                hit.hurtMarked = true;
                level.sendParticles(ParticleTypes.CRIT, hit.getX(), hit.getY() + 1, hit.getZ(), 20, 0.5, 0.5, 0.5, 0.3);
            }
        }
    }

    // ---- 2. 번개 방출
    private void tickThunder(ServerLevel level) {
        Vec3 o = this.position();
        this.face(this.aim);
        int fire = 22;
        if (this.castAge < fire) {
            // 뿔에 번개가 모인다 + 맞을 자리 예고
            Vec3 horn = o.add(this.aim.scale(2.6)).add(0, 4.6, 0);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, horn.x, horn.y, horn.z, 6, 0.3, 0.3, 0.3, 0.2);
            if (this.castAge % 4 == 0) {
                for (int i = 0; i < 16; i++) {
                    double a = i * Mth.TWO_PI / 16;
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, o.x + Math.cos(a) * 5, o.y + 0.2, o.z + Math.sin(a) * 5, 1, 0, 0, 0, 0);
                }
                for (int i = 3; i <= 30; i += 2) {
                    Vec3 p = o.add(this.aim.scale(i));
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y + 0.2, p.z, 1, 0.6, 0, 0.6, 0);
                }
            }
            return;
        }
        if (this.castAge != fire) return;
        level.playSound(null, o.x, o.y, o.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 2.0f, 1.2f);
        Cue.impact(level, this, o, 5.0, 1.2f, Cue.WIND);
        for (int i = 0; i <= 30; i += 6) {
            Vec3 p = o.add(this.aim.scale(Math.max(3, i)));
            Cue.bolt(level, p);
        }
        for (int i = 2; i <= 30; i++) {
            Vec3 p = o.add(this.aim.scale(i)).add(0, 1.0, 0);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 6, 0.8, 0.8, 0.8, 0.3);
        }
        DamageSource src = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(THUNDER_DAMAGE), this);
        for (LivingEntity hit : this.foesIn(level, this.getBoundingBox().inflate(31, 4, 31))) {
            Vec3 rel = hit.position().subtract(o);
            double along = rel.x * this.aim.x + rel.z * this.aim.z;
            double across = Math.abs(rel.x * this.aim.z - rel.z * this.aim.x);
            boolean ring = Math.hypot(rel.x, rel.z) <= 5.0;
            boolean line = along > 0 && along <= 30 && across <= 2.0;
            if (!ring && !line) continue;
            // 번개를 두른 깃털 갑옷·바지 (하나마다 -50%) 를 30% 무시
            float ward = Math.min(1.0f, 0.5f * ElementWard.storm(hit)) * (1.0f - PIERCE);
            if (hit.hurtServer(level, src, THUNDER_AMOUNT * (1.0f - ward))) {
                hit.getPersistentData().putLong(com.example.animalfolklore.gear.DivineGearEvents.PARALYSIS_PIERCE_TICK, level.getGameTime());
                ParalysisEffect.addStack(level, hit, true);
            }
        }
    }

    // ---- 3. 독기의 늪
    private void tickMiasma(ServerLevel level) {
        if (this.castAge == 1) Cue.circle(level, this, this.position(), 10.0, 19, Cue.DARK);
        if (this.castAge < 20) {
            level.sendParticles(ParticleTypes.WITCH, this.getX(), this.getY() + 2.5, this.getZ(), 10, 1.5, 1.0, 1.5, 0.02);
            return;
        }
        if (this.castAge != 20) return;
        Vec3 o = this.position();
        level.playSound(null, o.x, o.y, o.z, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 3.0f, 1.4f);
        int before = this.swamps.size();
        this.swamps.add(new Patch(o, 4.0, 200));
        for (int i = 0; i < 7; i++) {
            double a = i * Mth.TWO_PI / 7 + this.random.nextDouble() * 0.4, r = 6 + this.random.nextDouble() * 4;
            this.swamps.add(new Patch(this.ground(level, o.add(Math.cos(a) * r, 0, Math.sin(a) * r)), 3.5, 200));
        }
        if (this.getTarget() != null) this.swamps.add(new Patch(this.ground(level, this.getTarget().position()), 3.5, 200));
        for (Patch p : this.swamps.subList(before, this.swamps.size())) Cue.pool(level, this, p.pos(), p.radius(), p.life(), Cue.DARK);
    }

    private Vec3 ground(ServerLevel level, Vec3 p) {
        BlockPos b = BlockPos.containing(p.x, this.center().y + 3, p.z);
        for (int i = 0; i < 10 && level.getBlockState(b.below()).getCollisionShape(level, b.below()).isEmpty(); i++) b = b.below();
        return new Vec3(p.x, b.getY(), p.z);
    }

    private void tickSwamps(ServerLevel level) {
        if (this.swamps.isEmpty()) return;
        List<Patch> next = new ArrayList<>();
        for (Patch p : this.swamps) {
            int life = p.life() - 1;
            if (this.tickCount % 3 == 0) {
                for (int i = 0; i < 4; i++) {
                    double a = this.random.nextDouble() * Mth.TWO_PI, r = Math.sqrt(this.random.nextDouble()) * p.radius();
                    level.sendParticles(i % 2 == 0 ? ParticleTypes.WITCH : ParticleTypes.SQUID_INK,
                            p.pos().x + Math.cos(a) * r, p.pos().y + 0.15, p.pos().z + Math.sin(a) * r, 1, 0, 0.05, 0, 0.01);
                }
                level.sendParticles(new DustParticleOptions(0x5E2A84, 2.0f), p.pos().x, p.pos().y + 0.2, p.pos().z, 3, p.radius() * 0.5, 0.05, p.radius() * 0.5, 0);
            }
            if (this.tickCount % 10 == 0) {
                for (LivingEntity hit : this.foesIn(level, new AABB(p.pos(), p.pos()).inflate(p.radius(), 1.5, p.radius()))) {
                    if (hit.position().distanceToSqr(p.pos().x, hit.getY(), p.pos().z) > p.radius() * p.radius()) continue;
                    if (hit.hurtServer(level, this.damageSources().indirectMagic(this, this), MIASMA_DAMAGE)) {
                        hit.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 1), this);
                    }
                }
            }
            if (life > 0) next.add(new Patch(p.pos(), p.radius(), life));
        }
        this.swamps.clear();
        this.swamps.addAll(next);
    }

    // ---- 4. 칼날바람
    private void tickGale(ServerLevel level) {
        this.face(this.aim);
        Vec3 o = this.position().add(0, 2.5, 0);
        int fire = 20;
        if (this.castAge < fire) {
            if (this.castAge % 3 == 0) {
                for (int i = -3; i <= 3; i++) {
                    Vec3 d = this.aim.yRot(i * 0.2f);
                    Vec3 p = o.add(d.scale(4));
                    level.sendParticles(ParticleTypes.CLOUD, p.x, p.y - 2, p.z, 1, 0.2, 0, 0.2, 0);
                }
            }
            return;
        }
        int wave = this.castAge - fire;
        if (wave > 10) return;
        if (wave == 0) level.playSound(null, o.x, o.y, o.z, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 5.0f, 1.6f);
        // 소리가 칼바람이 되어 퍼져 나간다 (2블록씩)
        double r = 2 + wave * 2.0;
        for (int i = -6; i <= 6; i++) {
            Vec3 p = o.add(this.aim.yRot(i * 0.1f).scale(r));
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y - 1, p.z, 1, 0.2, 0.6, 0.2, 0);
        }
        if (wave != 0) return;
        for (LivingEntity hit : this.foesIn(level, this.getBoundingBox().inflate(23, 5, 23))) {
            Vec3 rel = hit.position().subtract(this.position()).multiply(1, 0, 1);
            double dist = rel.length();
            if (dist > 22 || dist < 0.1 || rel.normalize().dot(this.aim) < Math.cos(Math.toRadians(35))) continue;
            if (hit.hurtServer(level, this.damageSources().mobAttack(this), GALE_DAMAGE)) {
                hit.knockback(0.8, -this.aim.x, -this.aim.z);
                // 쇠바늘 흰털 (부위마다 -25%) 을 30% 무시: 걸릴 확률도, 흐르는 피도
                float ward = Math.min(1.0f, 0.25f * ElementWard.metal(hit)) * (1.0f - PIERCE);
                if (this.random.nextFloat() < 0.4f * (1.0f - ward)) {
                    hit.getPersistentData().putLong(BleedingEffect.PIERCE_UNTIL, level.getGameTime() + 105);
                    BleedingEffect.apply(hit, 100, this);
                }
            }
        }
    }

    // ---- 5. 금신
    private void tickGoldenStart(ServerLevel level) {
        level.sendParticles(new DustParticleOptions(0xFFD34A, 2.0f), this.getX(), this.getY() + 2, this.getZ(), 12, 1.5, 1.5, 1.5, 0);
        if (this.castAge != 18) return;
        this.goldenTicks = 160;
        this.stored = 0;
        this.entityData.set(DATA_GOLDEN, true);
        var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.addOrUpdateTransientModifier(new AttributeModifier(SLOW_ID, -0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 4.0f, 0.8f);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(48))) {
            p.displayClientMessage(Component.translatable("message.animalfolklore.qilin.golden").withStyle(ChatFormatting.GOLD), true);
        }
    }

    private void tickGolden(ServerLevel level) {
        if (this.goldenTicks <= 0) return;
        if (--this.goldenTicks > 0) {
            if (this.goldenTicks == 40) {
                Cue.circle(level, this, 16.0, 40, Cue.GOLD);
                Cue.warn(level, this, true);
            }
            if (this.goldenTicks < 40 && this.goldenTicks % 10 == 0) {
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.HOSTILE, 3.0f, 0.5f + (40 - this.goldenTicks) * 0.03f);
            }
            return;
        }
        this.entityData.set(DATA_GOLDEN, false);
        Cue.impact(level, this, this.position(), 16.0, 2.4f, Cue.GOLD);
        var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(SLOW_ID);
        // 받은 피해의 절반을 터뜨린다
        float blast = Math.max(8.0f, this.stored * 0.5f);   // 한도 없음: 많이 때릴수록 크게 돌아온다
        Vec3 o = this.position();
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, o.x, o.y + 1, o.z, 1, 0, 0, 0, 0);
        level.sendParticles(new DustParticleOptions(0xFFD34A, 3.0f), o.x, o.y + 1, o.z, 200, 8, 2, 8, 0);
        level.sendParticles(ParticleTypes.END_ROD, o.x, o.y + 1, o.z, 80, 2, 2, 2, 0.6);
        level.playSound(null, o.x, o.y, o.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 6.0f, 0.6f);
        for (LivingEntity hit : this.foesIn(level, this.getBoundingBox().inflate(16, 8, 16))) {
            if (hit.distanceTo(this) > 16) continue;
            if (hit.hurtServer(level, this.damageSources().indirectMagic(this, this), blast)) {
                Vec3 push = hit.position().subtract(o).multiply(1, 0, 1).normalize();
                hit.push(push.x * 1.2, 0.6, push.z * 1.2);
                hit.hurtMarked = true;
            }
        }
        this.stored = 0;
    }

    // ---- 6. 비늘 비 (허공 달리기)
    private void tickScaleRun(ServerLevel level) {
        Vec3 c = this.center();
        int t = this.castAge;
        double radius = 13;
        if (t == 1) {
            this.noPhysics = true;
            this.setNoGravity(true);
        }
        double rise = Math.min(1.0, t / 20.0);
        double fall = Math.max(0.0, (t - 150) / 20.0);
        double h = 8 * rise * (1 - fall);
        double ang = t * (this.isPhaseTwo() ? 0.07 : 0.055);
        Vec3 p = t < 20 ? this.position().lerp(c.add(Math.cos(ang) * radius, h, Math.sin(ang) * radius), 0.15)
                : c.add(Math.cos(ang) * radius, h, Math.sin(ang) * radius);
        Vec3 vel = p.subtract(this.position());
        this.setPos(p.x, p.y, p.z);
        if (vel.horizontalDistanceSqr() > 1.0e-4) this.face(vel);
        // 허공을 밟는 발자국
        if (t % 4 == 0) {
            level.sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 4, 0.6, 0.05, 0.6, 0.01);
            level.playSound(null, p.x, p.y, p.z, SoundEvents.HORSE_GALLOP, SoundSource.HOSTILE, 2.0f, 0.6f);
        }
        if (t >= 20 && t < 150 && t % 3 == 0) {
            for (int i = 0; i < 2; i++) {
                Vec3 v = new Vec3((this.random.nextDouble() - 0.5) * 0.5, -0.1, (this.random.nextDouble() - 0.5) * 0.5);
                this.scales.add(new Scale(p.add(0, 1.5, 0), v, false, 30));
            }
        }
        if (t >= 168) {
            Vec3 g = this.ground(level, p);
            this.setPos(p.x, g.y, p.z);
            this.endCast();
        }
    }

    private void tickScales(ServerLevel level) {
        if (this.scales.isEmpty()) return;
        ItemParticleOption scale = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(QilinRegistry.QILIN_SCALE.get()));
        List<Scale> next = new ArrayList<>();
        for (Scale s : this.scales) {
            if (!s.landed()) {
                Vec3 vel = new Vec3(s.vel().x * 0.95, Math.max(-0.6, s.vel().y - 0.04), s.vel().z * 0.95);
                Vec3 pos = s.pos().add(vel);
                level.sendParticles(scale, pos.x, pos.y, pos.z, 1, 0.05, 0.05, 0.05, 0);
                BlockPos below = BlockPos.containing(pos);
                boolean hit = !level.getBlockState(below).getCollisionShape(level, below).isEmpty() || pos.y < this.center().y - 4;
                if (hit) Cue.circle(level, this, new Vec3(pos.x, Math.floor(pos.y) + 1.0, pos.z), 2.6, s.fuse(), Cue.GOLD);
                next.add(hit ? new Scale(new Vec3(pos.x, Math.floor(pos.y) + 1.0, pos.z), Vec3.ZERO, true, s.fuse()) : new Scale(pos, vel, false, s.fuse()));
            } else {
                int fuse = s.fuse() - 1;
                if (fuse <= 0) {
                    this.scaleBlast(level, s.pos());
                } else {
                    level.sendParticles(scale, s.pos().x, s.pos().y + 0.1, s.pos().z, 1, 0, 0, 0, 0);
                    level.sendParticles(ParticleTypes.FLAME, s.pos().x, s.pos().y + 0.2, s.pos().z, fuse < 10 ? 3 : 1, 0.15, 0.1, 0.15, 0.01);
                    next.add(new Scale(s.pos(), Vec3.ZERO, true, fuse));
                }
            }
        }
        this.scales.clear();
        this.scales.addAll(next);
    }

    private void scaleBlast(ServerLevel level, Vec3 at) {
        level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.3, at.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.3, at.z, 20, 1.0, 0.4, 1.0, 0.06);
        level.playSound(null, BlockPos.containing(at), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.0f, 1.6f);
        for (LivingEntity hit : this.foesIn(level, new AABB(at, at).inflate(2.5))) {
            if (hit.position().distanceTo(at) > 2.8) continue;
            if (hit.hurtServer(level, this.damageSources().mobAttack(this), SCALE_DAMAGE)) {
                hit.igniteForSeconds(4.0f);
            }
        }
    }

    // ---- 7. 서리 갈기
    private void tickFrostStart(ServerLevel level) {
        level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 4, this.getZ(), 10, 1.0, 0.8, 1.0, 0.05);
        if (this.castAge != 20) return;
        this.frostTicks = 200;
        Cue.pool(level, this, 6.0 + this.getBbWidth() / 2, 200, Cue.WATER);
        this.entityData.set(DATA_FROST, true);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.POWDER_SNOW_BREAK, SoundSource.HOSTILE, 4.0f, 0.5f);
        level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 3, this.getZ(), 80, 3, 1.5, 3, 0.1);
    }

    private void tickFrostMane(ServerLevel level) {
        DamageSource frost = null;
        if (this.frostTicks > 0) {
            this.frostTicks--;
            if (this.frostTicks == 0) this.entityData.set(DATA_FROST, false);
            if (this.tickCount % 20 == 0) {
                frost = this.frostSource(level);
                for (LivingEntity hit : this.foesIn(level, this.getBoundingBox().inflate(6, 3, 6))) {
                    if (hit.distanceTo(this) > 6 + this.getBbWidth() / 2 || hit.getType().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES)) continue;
                    if (hit.hurtServer(level, frost, FROST_AURA)) hit.setTicksFrozen(Math.max(hit.getTicksFrozen(), 140));
                }
                level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 1, this.getZ(), 30, 4, 1, 4, 0.02);
            }
            // 지나간 자리에 서리
            if (this.tickCount % 4 == 0 && this.onGround()) {
                Vec3 at = this.position();
                boolean near = false;
                for (Patch p : this.frostPatches) near |= p.pos().distanceToSqr(at) < 2.0;
                if (!near) this.frostPatches.add(new Patch(at, 1.8, 160));
            }
        }
        if (this.frostPatches.isEmpty()) return;
        List<Patch> next = new ArrayList<>();
        boolean dmg = this.tickCount % 10 == 0;
        for (Patch p : this.frostPatches) {
            if (this.tickCount % 4 == 0) {
                level.sendParticles(ParticleTypes.SNOWFLAKE, p.pos().x, p.pos().y + 0.1, p.pos().z, 2, 0.8, 0.05, 0.8, 0.0);
                level.sendParticles(new DustParticleOptions(0xDDF4FF, 1.5f), p.pos().x, p.pos().y + 0.1, p.pos().z, 2, 0.8, 0.02, 0.8, 0.0);
            }
            if (dmg) {
                if (frost == null) frost = this.frostSource(level);
                for (LivingEntity hit : this.foesIn(level, new AABB(p.pos(), p.pos()).inflate(p.radius(), 1.0, p.radius()))) {
                    if (hit.getType().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES)) continue;
                    if (hit.hurtServer(level, frost, FROST_TRAIL)) {
                        hit.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1), this);
                        hit.setTicksFrozen(Math.max(hit.getTicksFrozen(), 140));
                    }
                }
            }
            if (p.life() > 1) next.add(new Patch(p.pos(), p.radius(), p.life() - 1));
        }
        this.frostPatches.clear();
        this.frostPatches.addAll(next);
    }

    private DamageSource frostSource(ServerLevel level) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(FROST_DAMAGE), this);
    }

    // ------------------------------------------------------------------ 체력바 · 죽음

    private void updateBossBar(ServerLevel level) {
        this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());
        if (this.tickCount % 20 != 0) return;
        Vec3 c = this.center();
        for (ServerPlayer player : level.players()) {
            boolean show = player.distanceToSqr(c) < 80.0 * 80.0;
            if (show && !this.bossBar.getPlayers().contains(player)) this.bossBar.addPlayer(player);
            else if (!show && this.bossBar.getPlayers().contains(player)) this.bossBar.removePlayer(player);
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        this.bossBar.removeAllPlayers();
        if (this.level() instanceof ServerLevel level) {
            for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(96.0))) {
                p.sendSystemMessage(Component.translatable("message.animalfolklore.qilin.death").withStyle(ChatFormatting.GOLD));
            }
            level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 2, this.getZ(), 200, 2, 3, 2, 0.4);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        this.bossBar.removeAllPlayers();
    }

    // ------------------------------------------------------------------ 소리

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.HORSE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.HORSE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return com.example.animalfolklore.registry.ModSounds.DRAGON_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        return 0.45f;
    }

    @Override
    protected float getSoundVolume() {
        return 3.0f;
    }
}
