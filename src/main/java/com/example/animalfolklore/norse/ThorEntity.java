package com.example.animalfolklore.norse;

import com.example.animalfolklore.combat.Cue;
import com.example.animalfolklore.kfolk.Kfolk;
import com.example.animalfolklore.registry.ModEffects;
import java.util.EnumSet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LightningBolt;

/**
 * 토르 (북유럽) — 번개를 부르는 망치 묠니르를 든 천둥의 신. 사방신급 중립, 체력 1300 · 방어 18 · 공격 22. 네더 어딘가의 콜로세움에 있다.
 * 호전적이라 말을 걸면 싸울지 묻는다(예 → 결투, 아니오 → 그대로 중립, 다시 말하면 또 묻는다).
 * <ul>
 *   <li>6초마다 상대 곁에 번개 (2단계는 둘), 10초마다 묠니르를 던져 맞힌다(12 피해 + 크게 밀침).</li>
 *   <li>20초마다 <b>천둥 내려찍기</b>: 묠니르를 치켜들고 하늘로 날아올랐다가 상대를 향해 내리꽂는다 —
 *       떨어진 곳에서 40블록 안 모두에게 14 피해 + 마비 2겹 + 번개.</li>
 *   <li>2단계 (체력 절반 아래, 한 번): "내 이름은 토르, 오딘의 아들!"이라 외치며 갑옷을 입는다 —
 *       방어 18 → 28, 이동 속도 1.3배, 곁(6블록)에 1초마다 번개 피해 2.</li>
 * </ul>
 * 번개·불에는 다치지 않는다. 쓰러뜨리면 묠니르를 떨어뜨린다 — 그것을 가지고 오딘에게 가면 자격 있는 자로 인정받는다.
 */
public class ThorEntity extends DuelBoss implements com.example.animalfolklore.kelite.EliteVisual {
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> DATA_ARMORED =
            net.minecraft.network.syncher.SynchedEntityData.defineId(ThorEntity.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
    private int bolt = 120, hammer = 200, slam = 400, slamPhase, slamTicks, burstWind;
    // 기본 공격 38: 약패턴 = 19, 천둥 내려찍기 = 큰 패턴 ×1.5, 번개 갑옷 폭발(2단계) = ×1.4
    private static final float WEAK = 19.0f, SLAM = 57.0f;
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(15, 5);
    private boolean burstNext;
    private final java.util.List<Vec3> marks = new java.util.ArrayList<>();
    private final com.example.animalfolklore.arena.ArenaDevices devices = new com.example.animalfolklore.arena.ArenaDevices();
    /** 발악 1: 묠니르 낙뢰 — 천둥신의 분노 (체력 40%, 7초, 반칸형). 번개 표식 밖에 서거나 피뢰침 곁 */
    private final com.example.animalfolklore.combat.Desperation desp0 = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.thor.0", 0.4f, 7, com.example.animalfolklore.combat.Desperation.Kind.HALF, 36)
            .devices(this.devices, com.example.animalfolklore.arena.GimmickPadBlock.Kind.ROD)
            .onStart((l, b, left, total) -> {
                this.marks.clear();
                for (int i = 0; i < 20; i++) {
                    double a = this.random.nextDouble() * Math.PI * 2, r = 3 + this.random.nextDouble() * 30;
                    this.marks.add(this.position().add(Math.cos(a) * r, 0, Math.sin(a) * r));
                }
                for (Player p : l.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(36))) this.marks.add(p.position());   // 서 있던 자리에도
            })
            .onTick((l, b, left, total) -> {
                if (left % 4 == 0) for (Vec3 m : this.marks) com.example.animalfolklore.combat.Desperation.drawCircle(l, m, 3, ParticleTypes.ELECTRIC_SPARK);
            })
            .onEnd((l, b, left, total) -> { for (Vec3 m : this.marks) this.strike(l, m.x, m.y, m.z, true); })
            .safe(((com.example.animalfolklore.combat.Desperation.Safe) (l, b, e) -> {
                for (Vec3 m : this.marks) if (Math.hypot(e.getX() - m.x, e.getZ() - m.z) < 3) return false;
                return true;
            }).or(com.example.animalfolklore.combat.Desperation.nearNamed("lightning_rod", 3)));
    /** 발악 2: 세계뱀과의 마지막 일격 (체력 25%, 10초, 전멸형). 땅속 방공호(머리 위 세 칸)나 40블록 밖 */
    private final com.example.animalfolklore.combat.Desperation desp1 = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.thor.1", 0.25f, 10, com.example.animalfolklore.combat.Desperation.Kind.WIPE, 40)
            .devices(this.devices, com.example.animalfolklore.arena.GimmickPadBlock.Kind.SHELTER)
            .safe(com.example.animalfolklore.combat.Desperation.covered(3))
            .onTick((l, b, left, total) -> {
                b.setNoGravity(true);
                b.setDeltaMovement(0, left > total - 30 ? 0.35 : 0, 0);
                if (left % 2 == 0) l.sendParticles(ParticleTypes.ELECTRIC_SPARK, b.getX(), b.getY() + 2, b.getZ(), 30, 1.5, 1.5, 1.5, 0.3);
            })
            .onEnd((l, b, left, total) -> {
                b.setNoGravity(false);
                l.sendParticles(ParticleTypes.EXPLOSION_EMITTER, b.getX(), b.getY() - 10, b.getZ(), 10, 16, 1, 16, 0);
            });

    public ThorEntity(EntityType<? extends ThorEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.BLUE);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(2600, 24, 38, 0.3).add(Attributes.ARMOR_TOUGHNESS, 12.0);
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ARMORED, false);
    }

    @Override
    public boolean visualFlag() {
        return this.entityData.get(DATA_ARMORED);
    }

    @Override
    protected String key() {
        return "thor";
    }

    private void strike(ServerLevel level, double x, double y, double z, boolean visual) {
        LightningBolt b = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.EVENT);
        if (b == null) return;
        b.snapTo(x, y, z);
        if (visual) b.setVisualOnly(true);
        level.addFreshEntity(b);
    }

    private void armor(boolean on) {
        this.entityData.set(DATA_ARMORED, on);
        var a = this.getAttribute(Attributes.ARMOR);
        if (a != null) a.setBaseValue(on ? 28.0 : 18.0);
        var sp = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (sp != null) sp.setBaseValue(on ? 0.39 : 0.3);
    }

    @Override
    protected void endDuel() {
        super.endDuel();
        this.armor(false);
        this.slamPhase = 0;
        this.setNoGravity(false);
    }

    /** 콜로세움 한가운데 (번개 기둥 넷의 가운데, 선 발 높이). 콜로세움이 아니면 null. */
    private net.minecraft.core.@org.jspecify.annotations.Nullable BlockPos colosseum(ServerLevel level) {
        if ((this.tickCount + 7) % 10 != 0 || this.tickCount > 1300) return null;
        net.minecraft.core.BlockPos c = this.blockPosition();
        for (net.minecraft.core.BlockPos p : net.minecraft.core.BlockPos.betweenClosed(c.offset(-20, -2, -20), c.offset(6, 8, 6))) {
            if (level.getBlockState(p).is(net.minecraft.world.level.block.Blocks.LIGHTNING_ROD) && level.getBlockState(p.offset(14, 0, 0)).is(net.minecraft.world.level.block.Blocks.LIGHTNING_ROD)
                    && level.getBlockState(p.offset(0, 0, 14)).is(net.minecraft.world.level.block.Blocks.LIGHTNING_ROD) && level.getBlockState(p.offset(14, 0, 14)).is(net.minecraft.world.level.block.Blocks.LIGHTNING_ROD)) return p.offset(7, -5, 7).immutable();
        }
        return null;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level() instanceof ServerLevel sl) this.devices.tick(sl, this, com.example.animalfolklore.arena.ArenaDevices.Layout.COLOSSEUM, this.colosseum(sl));
        if (!(this.level() instanceof ServerLevel level) || !this.dueling()) return;
        LivingEntity t = this.getTarget();
        if (t == null) return;
        if (!this.visualFlag() && this.getHealth() < this.getMaxHealth() * 0.5f) {
            this.armor(true);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 1.2, this.getZ(), 80, 0.8, 1.2, 0.8, 0.3);
            this.strike(level, this.getX(), this.getY(), this.getZ(), true);
            for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(48.0))) {
                p.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.animalfolklore.thor.armor").withStyle(net.minecraft.ChatFormatting.AQUA), false);
            }
        }
        if (this.visualFlag() && this.tickCount % 20 == 0) {   // 갑옷에 두른 번개
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 1.0, this.getZ(), 20, 3.0, 1.0, 3.0, 0.1);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(6.0), e -> e != this)) {
                e.hurtServer(level, this.damageSources().lightningBolt(), 2.0f);
            }
        }
        if (this.slamPhase > 0) {
            this.slamStep(level, t);
            return;
        }
        if (this.desp0.tick(level, this) || this.desp1.tick(level, this)) return;
        if (Cue.busy(this)) return;   // 망치를 겨누는 중
        if (this.burstWind > 0) {   // 번개 갑옷 폭발: 몸에 번개를 모은다
            this.getNavigation().stop();
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 1.2, this.getZ(), 10, 0.6, 1.0, 0.6, 0.2);
            if (--this.burstWind == 0) {
                Cue.bolt(level, this.position());
                Cue.impact(level, this, this.position(), 6.0 + this.getBbWidth() * 0.5, 1.6f, Cue.WIND);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(6.0), e -> e != this && e.isAlive())) {
                    if (com.example.animalfolklore.combat.Patterns.hitBig(level, this, e, 1.4f, com.example.animalfolklore.combat.BossElement.LIGHTNING)) com.example.animalfolklore.effect.ParalysisEffect.addStack(level, e);
                }
            }
            return;
        }
        if (this.visualFlag() && this.burstNext && this.bigGate.ready(this.tickCount) && this.inRange(t, 0, 6)) {
            this.bigGate.bigUsed(this.tickCount);
            this.burstNext = false;
            this.burstWind = 22;
            Cue.circle(level, this, 6.0 + this.getBbWidth() * 0.5, 22, Cue.WIND);
            Cue.warn(level, this, true);
            return;
        }
        if (--this.slam <= 0 && this.onGround() && this.bigGate.ready(this.tickCount)) {
            this.slam = 400;
            this.bigGate.bigUsed(this.tickCount);
            this.burstNext = true;
            this.slamPhase = 1;
            this.slamTicks = 20;
            Cue.circle(level, this, this.position(), 40.0, 42, Cue.WIND);
            Cue.pose(this, com.example.animalfolklore.combat.BossPosePayload.CAST, 42);
            Cue.warn(level, this, true);
            this.setNoGravity(true);
            this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            this.playSound(SoundEvents.TRIDENT_THUNDER.value(), 3.0f, 0.6f);
            for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(48.0))) {
                p.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.animalfolklore.thor.slam").withStyle(net.minecraft.ChatFormatting.YELLOW), true);
            }
            return;
        }
        if (--this.bolt <= 0) {
            this.bolt = 120;
            this.bigGate.weakUsed();
            int n = this.visualFlag() ? 2 : 1;
            for (int i = 0; i < n; i++) {   // 1초 예고 뒤 소리 작은 번개
                Vec3 at = t.position().add(this.random.nextInt(3) - 1, 0, this.random.nextInt(3) - 1);
                Cue.circle(level, this, at, 2.5, 20, Cue.WIND);
                Cue.after(level, this, 20, false, () -> {
                    Cue.bolt(level, at);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(at, at).inflate(3.5), e -> e != this && e.isAlive() && Cue.inCircle(e, at, 2.5))) {
                        if (e.hurtServer(level, this.damageSources().lightningBolt(), 5.0f)) e.igniteForSeconds(4.0f);
                    }
                });
            }
        }
        if (--this.hammer <= 0 && this.inRange(t, 3, 20)) {
            this.hammer = 200;
            this.bigGate.weakUsed();
            this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            Vec3 from = this.position(), to = t.position().subtract(from), aim = t.getEyePosition();
            double len = to.horizontalDistance() + 2.0;
            Cue.line(level, this, from, to, len, 2.4, 15, Cue.WIND);
            Cue.after(level, this, 15, true, () -> {
                this.line(level, this.getEyePosition(), aim, ParticleTypes.ELECTRIC_SPARK, 20);
                if (Cue.inLine(t, from, to, len, 2.4) && t.hurtServer(level, com.example.animalfolklore.combat.BossElement.LIGHTNING.by(level, this), WEAK)) {
                    t.knockback(2.0, this.getX() - t.getX(), this.getZ() - t.getZ());
                    t.setDeltaMovement(t.getDeltaMovement().add(0, 0.5, 0));
                }
                this.playSound(SoundEvents.TRIDENT_HIT, 2.0f, 0.7f);
            });
        }
    }

    /** 천둥 내려찍기: 1 날아오름(1초) → 2 머묾(0.5초) → 3 내리꽂힘 → 땅에 닿으면 40블록 안 모두에게. */
    private void slamStep(ServerLevel level, LivingEntity t) {
        this.getNavigation().stop();
        switch (this.slamPhase) {
            case 1 -> {
                this.setDeltaMovement(0, 0.6, 0);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(), this.getZ(), 6, 0.4, 0.2, 0.4, 0.05);
                if (--this.slamTicks <= 0) { this.slamPhase = 2; this.slamTicks = 10; }
            }
            case 2 -> {
                this.setDeltaMovement(0, 0, 0);
                this.getLookControl().setLookAt(t, 30, 30);
                if (--this.slamTicks <= 0) { this.slamPhase = 3; this.slamTicks = 40; }
            }
            default -> {
                Vec3 to = t.position().subtract(this.position());
                Vec3 h = to.multiply(1, 0, 1);
                Vec3 v = (h.lengthSqr() > 1 ? h.normalize().scale(Math.min(1.2, h.length() * 0.15)) : Vec3.ZERO).add(0, -1.6, 0);
                this.setDeltaMovement(v);
                if (this.onGround() || --this.slamTicks <= 0) this.land(level);
            }
        }
    }

    private void land(ServerLevel level) {
        Cue.impact(level, this, this.position(), 24.0, 2.5f, Cue.WIND);
        this.slamPhase = 0;
        this.setNoGravity(false);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY(), this.getZ(), 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.5, this.getZ(), 150, 6.0, 0.5, 6.0, 0.4);
        this.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 2.0f, 0.7f);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(40.0), e -> e != this && e.distanceToSqr(this) < 40 * 40)) {
            if (e.hurtServer(level, com.example.animalfolklore.combat.BossElement.THUNDER.by(level, this), SLAM)) {
                com.example.animalfolklore.effect.ParalysisEffect.addStack(level, e);
                com.example.animalfolklore.effect.ParalysisEffect.addStack(level, e);
            }
            if (e instanceof Player) Cue.bolt(level, e.position());
        }
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putBoolean("Armored", this.visualFlag());
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput in) {
        super.readAdditionalSaveData(in);
        this.armor(in.getBooleanOr("Armored", false));
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_LIGHTNING) || source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) return false;
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.VINDICATOR_CELEBRATE;
    }

    @Override
    public float getVoicePitch() {
        return 0.6f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VINDICATOR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VINDICATOR_DEATH;
    }
}
