package com.example.animalfolklore.kraken;

import com.example.animalfolklore.effect.BleedingEffect;
import com.example.animalfolklore.registry.ModEffects;
import com.example.animalfolklore.ship.ShipEntity;
import net.minecraft.ChatFormatting;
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
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 크라켄 (북유럽 설화): 배를 통째로 끌어 내리는 거대 오징어. 중간보스급, 깊은 바다.
 * 깊은 바다에서 배를 몰고 있으면 나타나 <b>배에 달라붙는다</b> (배가 멈춘다). 빨리 잡지 않으면 선체가 부서진다.
 * <ul>
 *   <li><b>선체 부수기</b>: 2초마다 촉수로 선체 내구 -6 (돛단배 100, 범선 300, 거북선 500).</li>
 *   <li><b>먹물</b>: 갑판에 먹물을 뿜어 둘레 12블록 눈가림 5초.</li>
 *   <li><b>조이기</b>: 촉수가 갑판 위 한 사람을 휘감는다 (속박 4초, 1초마다 3). 감긴 채 배가 부서지면 <b>물속으로 끌고 들어간다</b>.</li>
 *   <li><b>깨물기</b>: 머리 가까이 오면 12 + 출혈.</li>
 *   <li>배가 부서지면 물에 빠진 사람을 쫓아 조이고 끌어내린다. 1분 동안 노릴 게 없으면 깊은 곳으로 사라진다.</li>
 * </ul>
 */
public class KrakenEntity extends PathfinderMob {
    private static final EntityDataAccessor<Integer> DATA_CAST = SynchedEntityData.defineId(KrakenEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_HOLDING = SynchedEntityData.defineId(KrakenEntity.class, EntityDataSerializers.BOOLEAN);
    public static final int INK = 1, SQUEEZE = 2, BITE = 3, SMASH = 4;

    private final ServerBossEvent bossBar = new ServerBossEvent(Component.translatable("entity.animalfolklore.kraken"),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
    private @Nullable UUID shipId;
    private int side = 1;
    // 기본 공격 20: 약패턴 = 10, 깨물기 = 큰 패턴 ×1.4 (문이 열렸을 때만, 평소 깨물기는 약패턴)
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(18, 5);
    /** 발악: 소용돌이 삼킴 — 바다 밑으로 (체력 30%, 8초, 전멸형). 물 밖 단단한 땅 위면 무사 */
    private final com.example.animalfolklore.combat.Desperation desperation = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.kraken.0", 0.3f, 8, com.example.animalfolklore.combat.Desperation.Kind.WIPE, 40)
            .safe((l, b, e) -> !e.isInWater() && e.onGround() && l.getFluidState(e.blockPosition().below()).isEmpty() && !l.getBlockState(e.blockPosition().below()).isAir())
            .onTick((l, b, left, total) -> {
                if (left % 2 != 0) return;
                for (int i = 0; i < 24; i++) {
                    double a = i * Math.PI / 12 + left * 0.2, r = 4 + (i % 6) * 6;
                    l.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, b.getX() + Math.cos(a) * r, l.getSeaLevel() - 0.5, b.getZ() + Math.sin(a) * r, 2, 0.3, 0.1, 0.3, 0.05);
                }
                for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, b.getBoundingBox().inflate(40), e -> e != b && e.isInWater())) {
                    Vec3 in = b.position().subtract(e.position()).multiply(1, 0, 1).normalize().scale(0.06);
                    e.setDeltaMovement(e.getDeltaMovement().add(in));
                    e.hurtMarked = true;
                }
            });

    private float biteDamage() {
        if (this.bigGate.ready(this.tickCount)) {
            this.bigGate.bigUsed(this.tickCount);
            return com.example.animalfolklore.combat.Patterns.big(this, 1.4f);
        }
        this.bigGate.weakUsed();
        return com.example.animalfolklore.combat.Patterns.weak(this);
    }
    private int castTicks, smashCooldown = 40, skillCooldown = 60, biteCooldown, aloneTicks;
    /** 감고 있는 상대 → 남은 틱. */
    private final Map<UUID, Integer> squeezed = new HashMap<>();

    public KrakenEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 150;
        this.setPersistenceRequired();
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 700.0)
                .add(Attributes.ARMOR, 12.0)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 20.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 64.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CAST, 0);
        builder.define(DATA_HOLDING, false);
    }

    public int cast() {
        return this.entityData.get(DATA_CAST);
    }

    /** 배를 붙잡고 있다 (촉수를 위로 감아올린다). */
    public boolean isHolding() {
        return this.entityData.get(DATA_HOLDING);
    }

    public void targetShip(ShipEntity ship) {
        this.shipId = ship.getUUID();
    }

    // ------------------------------------------------------------------ 성질

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypes.DROWN) || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.FALL)) return false;
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
    }

    private boolean isFoe(LivingEntity e) {
        if (e == this || !e.isAlive() || e instanceof KrakenEntity) return false;
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator();
        return e == this.getTarget();
    }

    private @Nullable ShipEntity ship(ServerLevel level) {
        if (this.shipId == null) return null;
        Entity e = level.getEntity(this.shipId);
        return e instanceof ShipEntity s && s.isAlive() ? s : null;
    }

    private Vec3 headPos() {
        return this.position().add(0, this.getBbHeight() * 0.7, 0);
    }

    // ------------------------------------------------------------------ 행동

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.tickBossBar(level);
        this.tickSqueeze(level);
        if (this.getTarget() != null || this.shipId != null) {
            if (this.desperation.tick(level, this)) return;
        }
        ShipEntity ship = this.ship(level);
        if (ship == null && this.shipId == null) {
            // 노릴 배를 찾는다: 둘레 48블록에서 사람이 탄 배
            for (ShipEntity s : level.getEntitiesOfClass(ShipEntity.class, this.getBoundingBox().inflate(48))) {
                if (!s.getPassengers().isEmpty() || !level.getEntitiesOfClass(Player.class, new AABB(s.position(), s.position()).inflate(s.radius() + 2, 8, s.radius() + 2)).isEmpty()) {
                    this.shipId = s.getUUID();
                    ship = s;
                    break;
                }
            }
        }
        if (ship != null) {
            this.cling(level, ship);
        } else {
            this.entityData.set(DATA_HOLDING, false);
            this.hunt(level);
        }
        if (this.castTicks > 0 && --this.castTicks == 0) this.entityData.set(DATA_CAST, 0);
    }

    /** 배 옆구리에 달라붙는다: 배를 멈추고 선체를 부수며 갑판 위 사람을 공격한다. */
    private void cling(ServerLevel level, ShipEntity ship) {
        Vec3 o = ship.toWorld(0, 0, 0);
        Vec3 right = ship.toWorld(1, 0, 0).subtract(o);
        double half = ship.radius();
        Vec3 anchor = o.add(right.scale(this.side * (half * 0.45 + 4.5))).add(0, -3.0, 0);   // 몸이 두 배라 조금 더 바깥·아래에 붙는다
        Vec3 to = anchor.subtract(this.position());
        boolean attached = to.length() < 4.5;
        if (to.length() > 0.2) this.setDeltaMovement(to.normalize().scale(Math.min(attached ? 0.3 : 0.45, to.length())));
        this.setYRot((float) (Mth.atan2(right.x * this.side, -right.z * this.side) * Mth.RAD_TO_DEG));
        this.yBodyRot = this.getYRot();
        this.entityData.set(DATA_HOLDING, attached);
        if (!attached) return;
        ship.hold(10);
        // 선체 부수기
        if (--this.smashCooldown <= 0) {
            this.smashCooldown = 40;
            this.cast(SMASH, 15);
            ship.damageHull(level, 6);
            if (!ship.isAlive()) {
                this.shipId = null;
                return;
            }
        }
        List<LivingEntity> deck = level.getEntitiesOfClass(LivingEntity.class, new AABB(o, o).inflate(ship.radius() + 2, 8, ship.radius() + 2), this::isFoe);
        if (this.biteCooldown > 0) this.biteCooldown--;
        for (LivingEntity e : deck) {
            if (this.biteCooldown == 0 && e.position().distanceTo(this.headPos()) < 8.0) {
                this.cast(BITE, 10);
                this.biteCooldown = 30;
                if (e.hurtServer(level, this.damageSources().mobAttack(this), this.biteDamage())) BleedingEffect.apply(e, 80, this);
                level.playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.SQUID_HURT, SoundSource.HOSTILE, 2.0f, 0.4f);
            }
        }
        if (--this.skillCooldown > 0 || deck.isEmpty()) return;
        this.skillCooldown = 100 + this.random.nextInt(60);
        if (this.random.nextBoolean()) this.ink(level, deck);
        else this.squeeze(level, deck.get(this.random.nextInt(deck.size())));
    }

    /** 배가 없으면: 물에 있는 사람을 쫓아 조이고 끌어내린다. 1분 동안 아무도 없으면 사라진다. */
    private void hunt(ServerLevel level) {
        this.shipId = null;
        LivingEntity target = null;
        double best = 40 * 40;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(40), this::isFoe)) {
            double d = e.distanceToSqr(this);
            if (d < best && (e.isInWater() || this.squeezed.containsKey(e.getUUID()))) {
                best = d;
                target = e;
            }
        }
        if (target == null) {
            if (++this.aloneTicks > 1200) {
                level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1, this.getZ(), 80, 2, 2, 2, 0.1);
                this.discard();
            }
            this.setDeltaMovement(this.getDeltaMovement().scale(0.8));
            return;
        }
        this.aloneTicks = 0;
        Vec3 to = target.position().subtract(this.position());
        if (to.length() > 3) this.setDeltaMovement(to.normalize().scale(0.35));
        else this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
        this.setYRot((float) (Mth.atan2(-to.x, to.z) * Mth.RAD_TO_DEG));
        this.yBodyRot = this.getYRot();
        if (this.biteCooldown > 0) this.biteCooldown--;
        if (to.length() < 5 && !this.squeezed.containsKey(target.getUUID()) && --this.skillCooldown <= 0) {
            this.skillCooldown = 80;
            this.squeeze(level, target);
        } else if (this.biteCooldown == 0 && to.length() < 4) {
            this.biteCooldown = 30;
            this.cast(BITE, 10);
            if (target.hurtServer(level, this.damageSources().mobAttack(this), this.biteDamage())) BleedingEffect.apply(target, 80, this);
        }
    }

    private void cast(int kind, int ticks) {
        this.entityData.set(DATA_CAST, kind);
        this.castTicks = ticks;
    }

    private void ink(ServerLevel level, List<LivingEntity> deck) {
        this.cast(INK, 20);
        Vec3 c = deck.get(0).position();
        level.sendParticles(ParticleTypes.SQUID_INK, c.x, c.y + 1, c.z, 200, 5, 1.5, 5, 0.05);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.SQUID_SQUIRT, SoundSource.HOSTILE, 3.0f, 0.4f);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(12), this::isFoe)) {
            e.hurtServer(level, com.example.animalfolklore.combat.BossElement.WATER.by(level, this), 10.0f);
            e.addEffect(new MobEffectInstance(ModEffects.BLINDFOLD, 100, 0), this);
        }
    }

    private void squeeze(ServerLevel level, LivingEntity e) {
        this.cast(SQUEEZE, 20);
        this.squeezed.put(e.getUUID(), 80);
        e.addEffect(new MobEffectInstance(ModEffects.BINDING, 80, 0), this);
        level.playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 2.0f, 0.5f);
        if (e instanceof ServerPlayer p) p.displayClientMessage(Component.translatable("message.animalfolklore.kraken.squeezed").withStyle(ChatFormatting.DARK_PURPLE), true);
    }

    /** 감긴 상대: 1초마다 3. 배가 없으면(부서졌거나 물속) 크라켄 쪽으로, 아래로 끌고 들어간다. */
    private void tickSqueeze(ServerLevel level) {
        if (this.squeezed.isEmpty()) return;
        boolean noShip = this.ship(level) == null;
        var it = this.squeezed.entrySet().iterator();
        while (it.hasNext()) {
            var en = it.next();
            Entity e = level.getEntity(en.getKey());
            int left = en.getValue() - 1;
            if (!(e instanceof LivingEntity le) || !le.isAlive() || left <= 0) {
                it.remove();
                continue;
            }
            en.setValue(left);
            if (left % 20 == 0) com.example.animalfolklore.combat.BossElement.both(level, le, this.damageSources().mobAttack(this), 3.0f, com.example.animalfolklore.combat.BossElement.WATER.by(level, this), 3.0f);
            if (noShip && le.isInWater()) {
                Vec3 pull = this.position().add(0, -2, 0).subtract(le.position());
                Vec3 v = pull.lengthSqr() > 1 ? pull.normalize().scale(0.18) : Vec3.ZERO;
                le.setDeltaMovement(v.x, Math.min(v.y, -0.12), v.z);
                le.hurtMarked = true;
                if (!le.hasEffect(ModEffects.BINDING)) le.addEffect(new MobEffectInstance(ModEffects.BINDING, 40, 0), this);
            }
            if (left % 5 == 0) level.sendParticles(ParticleTypes.SQUID_INK, le.getX(), le.getY() + 0.5, le.getZ(), 3, 0.3, 0.4, 0.3, 0.01);
        }
    }

    // ------------------------------------------------------------------ 체력바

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

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.SQUID_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SQUID_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SQUID_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.35f;
    }

    @Override
    protected float getSoundVolume() {
        return 3.0f;
    }
}
