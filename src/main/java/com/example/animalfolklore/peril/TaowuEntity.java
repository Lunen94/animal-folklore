package com.example.animalfolklore.peril;

import com.example.animalfolklore.combat.Cue;
import com.example.animalfolklore.registry.ModEffects;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 도올 (檮杌, 사흉) — 범의 몸에 사람 얼굴, 멧돼지 엄니, 한 장 반이나 되는 긴 꼬리. 가르쳐도 듣지 않고 고집을 꺾지 않는 흉수. 독립 중간보스.
 * <ul>
 *   <li>악지에 마인크래프트 하루 한 번쯤. 체력 560, 방어 16(강도 8), 넉백 면역.</li>
 *   <li><b>꺾이지 않는 고집</b>: 구속·속박·기절·공중 부양이 듣지 않는다.</li>
 *   <li><b>들이받기</b> (7초마다, 6~22블록): 고개를 숙이고 한 방향으로 3초 동안 내달린다. 길에 있는 것은 피해 16 + 크게 날아간다.
 *       <b>벽에 부딪히면 3초 동안 멍하니</b> 서서 받는 피해 1.5배.</li>
 *   <li><b>긴 꼬리 한 바퀴</b> (5초마다, 8블록): 한 장 반 꼬리로 한 바퀴 휘두른다 (12 + 크게 밀침). 엄니 16.</li>
 *   <li><b>엄니 쳐올리기</b> (6초마다, 3.5블록): 멧돼지 엄니로 퍼 올린다 (14 + 높이 띄움).</li>
 *   <li><b>마구 짓밟기</b> (8초마다, 5블록): 앞발로 네 번 연달아 내리찍는다 (반경 4, 번마다 6).</li>
 *   <li><b>난훈</b>: 가르쳐도 듣지 않고 죽을 때까지 싸운다 — 체력 30% 아래면 공격 1.5배, 빨라진다.</li>
 * </ul>
 */
public class TaowuEntity extends PerilBoss {
    private static final EntityDataAccessor<Integer> DATA_CHARGE = SynchedEntityData.defineId(TaowuEntity.class, EntityDataSerializers.INT);
    private int chargeCooldown = 100;
    // 기본 공격 24: 약패턴 = 12, 들이받기 = 큰 패턴 ×1.6
    private static final float WEAK = 12.0f, RAM = 38.4f;
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(18, 5);
    private final Vec3[] rageLines = new Vec3[3];
    /** 발악: 난훈 폭주 — 짓밟는 분노 (체력 30%, 5초, 반칸형). 바닥의 세 줄 균열을 벗어나거나 두 칸 위로 */
    private final com.example.animalfolklore.combat.Desperation desperation = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.taowu.0", 0.3f, 5, com.example.animalfolklore.combat.Desperation.Kind.HALF, 30)
            .onStart((l, b, left, total) -> {
                this.pickRageLines();
                for (Vec3 dir : this.rageLines) Cue.line(l, b, b.position().add(0, 0.05, 0), dir, 30.0, 4.0, total, 0xD81038);
            })
            .onTick((l, b, left, total) -> {
                if (left % 4 != 0) return;
                for (Vec3 dir : this.rageLines) for (double r = 1; r < 30; r += 1) l.sendParticles(new net.minecraft.core.particles.DustParticleOptions(0x802010, 1.8f), b.getX() + dir.x * r, b.getY() + 0.2, b.getZ() + dir.z * r, 1, 0, 0, 0, 0);
            });
    {
        this.desperation.safe(((com.example.animalfolklore.combat.Desperation.Safe) (l, b, e) -> {
            for (Vec3 dir : this.rageLines) {
                if (dir == null) continue;
                Vec3 rel = e.position().subtract(this.desperation.origin).multiply(1, 0, 1);
                double along = rel.dot(dir);
                if (along > 0 && rel.subtract(dir.scale(along)).length() < 2.0) return false;
            }
            return true;
        }).or(com.example.animalfolklore.combat.Desperation.high(this.desperation, 2)));
    }

    private void pickRageLines() {
        LivingEntity t = this.getTarget();
        Vec3 f = t != null ? t.position().subtract(this.position()).multiply(1, 0, 1).normalize() : new Vec3(1, 0, 0);
        this.rageLines[0] = f;
        this.rageLines[1] = f.yRot(0.6f);
        this.rageLines[2] = f.yRot(-0.6f);
    }
    private int tailCooldown = 60, tuskCooldown = 80, stompCooldown = 120, stompLeft;
    private boolean berserk;
    private int dazed;
    private Vec3 chargeDir = Vec3.ZERO;
    private final Set<Integer> rammed = new HashSet<>();

    public TaowuEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossEvent.BossBarColor.PURPLE);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 750.0)
                .add(Attributes.ARMOR, 16.0)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 24.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 1.5)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.SCALE, 2.45);   // 온몸이 보이는 크기 (2026-12-24, 예전 4.9)
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CHARGE, 0);
    }

    /** 0 = 평소, 1 = 들이받는 중, 2 = 멍함. */
    public int chargeState() {
        return this.entityData.get(DATA_CHARGE);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true) {
            @Override
            public boolean canUse() {
                return TaowuEntity.this.chargeState() == 0 && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return TaowuEntity.this.chargeState() == 0 && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (effect.is(MobEffects.SLOWNESS) || effect.is(MobEffects.LEVITATION) || effect.is(ModEffects.BINDING) || effect.is(ModEffects.STUN)) return false;
        return super.canBeAffected(effect);
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.chargeState() == 2;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.isSealed()) return;   // 사슬에 묶인 동안엔 기술을 못 쓴다
        if (this.getTarget() != null && this.chargeState() == 0 && this.desperation.tick(level, this)) return;
        int state = this.chargeState();
        if (state == 2) {
            if (this.tickCount % 5 == 0) level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getEyeY() + 0.5, this.getZ(), 4, 0.4, 0.1, 0.4, 0.0);
            if (--this.dazed <= 0) this.entityData.set(DATA_CHARGE, 0);
            return;
        }
        if (state == 1) {
            this.setDeltaMovement(this.chargeDir.x, this.getDeltaMovement().y, this.chargeDir.z);
            this.setYRot((float) (Math.atan2(this.chargeDir.z, this.chargeDir.x) * 180 / Math.PI) - 90.0f);
            this.yBodyRot = this.getYRot();
            level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.3, this.getZ(), 6, 1.0, 0.2, 1.0, 0.03);
            if (this.tickCount % 2 == 0) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(this.blockPosition().below())),
                        this.getX(), this.getY() + 0.1, this.getZ(), 8, 0.8, 0.1, 0.8, 0.1);
            }
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.6 * this.reach()), e -> e != this && e.isAlive())) {
                if (this.rammed.add(e.getId()) && com.example.animalfolklore.combat.BossElement.both(level, e, this.damageSources().mobAttack(this), RAM, com.example.animalfolklore.combat.BossElement.FIRE.by(level, this), 12.0f)) {
                    e.push(this.chargeDir.x * 2.0, 0.7, this.chargeDir.z * 2.0);
                    e.hurtMarked = true;
                }
            }
            if (this.horizontalCollision) {
                // 벽에 박고 멍해진다
                this.entityData.set(DATA_CHARGE, 2);
                this.dazed = 60;
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.5f, 0.5f);
                for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(24 * this.reach()))) {
                    p.displayClientMessage(Component.translatable("message.animalfolklore.taowu.dazed").withStyle(ChatFormatting.GOLD), true);
                }
            } else if (--this.dazed <= 0) {
                this.entityData.set(DATA_CHARGE, 0);
            }
            return;
        }
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive()) return;
        if (Cue.busy(this)) return;   // 기술을 준비하는 중
        double d = this.distanceToSqr(t);
        if (!this.berserk && this.getHealth() < this.getMaxHealth() * 0.3f) {
            this.berserk = true;   // 난훈: 죽을 때까지 싸운다
            var atk = this.getAttribute(Attributes.ATTACK_DAMAGE);
            if (atk != null) atk.setBaseValue(31.0);   // 24 의 1.3배
            var sp = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (sp != null) sp.setBaseValue(0.36);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), PerilRegistry.PERIL_ROAR.get(), SoundSource.HOSTILE, 3.0f, 0.5f);
            level.sendParticles(ParticleTypes.ANGRY_VILLAGER, this.getX(), this.getEyeY() + 0.5, this.getZ(), 10, 0.8, 0.4, 0.8, 0.0);
            for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(24 * this.reach()))) {
                p.displayClientMessage(Component.translatable("message.animalfolklore.taowu.berserk").withStyle(ChatFormatting.RED), true);
            }
        }
        if (this.stompLeft > 0) {
            this.getNavigation().stop();
            if (this.tickCount % 6 == 0) {
                this.stompLeft--;
                Cue.impact(level, this, this.position(), 4.0 * this.reach() + this.getBbWidth() * 0.5, 0.9f, Cue.FIRE);
                level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.2, this.getZ(), 40, 2.5, 0.1, 2.5, 0.05);
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_STEP, SoundSource.HOSTILE, 2.0f, 0.6f);
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(this.blockPosition().below())),
                        this.getX(), this.getY() + 0.1, this.getZ(), 30, 2.0, 0.1, 2.0, 0.1);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.0 * this.reach(), 1.0 * this.reach(), 4.0 * this.reach()), e -> e != this && e.isAlive())) {
                    com.example.animalfolklore.combat.BossElement.both(level, e, this.damageSources().mobAttack(this), 6.0f, com.example.animalfolklore.combat.BossElement.FIRE.by(level, this), 4.0f);
                }
            }
            return;
        }
        if (--this.stompCooldown <= 0 && d < 5 * 5 * this.reach() * this.reach()) {
            this.stompCooldown = 160;
            Cue.circle(level, this, 4.0 * this.reach() + this.getBbWidth() * 0.5, 16, Cue.EARTH);
            Cue.pose(this, com.example.animalfolklore.combat.BossPosePayload.STOMP, 40);
            Cue.warn(level, this, false);
            Cue.after(level, this, 16, true, () -> this.stompLeft = 4);
            this.bigGate.weakUsed();
            return;
        }
        if (--this.tuskCooldown <= 0 && d < 3.5 * 3.5 * this.reach() * this.reach()) {
            this.tuskCooldown = 120;
            Cue.pose(this, com.example.animalfolklore.combat.BossPosePayload.TOSS, 3);
            this.bigGate.weakUsed();
            if (t.hurtServer(level, this.damageSources().mobAttack(this), WEAK)) {
                t.setDeltaMovement(t.getDeltaMovement().add(0, 1.0, 0));
                t.hurtMarked = true;
            }
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.HOGLIN_ATTACK, SoundSource.HOSTILE, 2.0f, 0.6f);
        }
        if (--this.chargeCooldown <= 0 && this.bigGate.ready(this.tickCount) && d > 6 * 6 * this.reach() * this.reach() && d < 22 * 22 * this.reach() * this.reach() && this.onGround()) {
            this.chargeCooldown = 140;
            this.bigGate.bigUsed(this.tickCount);
            this.chargeDir = t.position().subtract(this.position()).multiply(1, 0, 1).normalize().scale(0.75);
            this.rammed.clear();
            Cue.line(level, this, this.position(), this.chargeDir, 45.0, this.getBbWidth() + 1.2 * this.reach(), 24, Cue.DANGER);
            Cue.warn(level, this, true);
            Cue.after(level, this, 24, true, () -> {
                this.dazed = 60;   // 들이받는 시간 (3초)
                this.entityData.set(DATA_CHARGE, 1);
            });
            this.getNavigation().stop();
            level.playSound(null, this.getX(), this.getY(), this.getZ(), PerilRegistry.PERIL_ROAR.get(), SoundSource.HOSTILE, 2.5f, 0.8f);
            return;
        }
        if (--this.tailCooldown <= 0 && d < 8 * 8 * this.reach() * this.reach()) {
            this.tailCooldown = 100;
            this.bigGate.weakUsed();
            Cue.circle(level, this, 8.0 * this.reach(), 16, Cue.DANGER);
            Cue.pose(this, com.example.animalfolklore.combat.BossPosePayload.SPIN, 16);
            Cue.after(level, this, 16, true, () -> {
                        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 2.5f, 0.4f);
            for (int i = 0; i < 16; i++) {
                double a = i / 16.0 * Math.PI * 2;
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX() + Math.cos(a) * 5, this.getY() + 1, this.getZ() + Math.sin(a) * 5, 1, 0, 0, 0, 0);
            }
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(8.0 * this.reach(), 1.5 * this.reach(), 8.0 * this.reach()), e -> e != this && e.isAlive() && e.distanceTo(this) < 8.0 * this.reach())) {
                if (e.hurtServer(level, this.damageSources().mobAttack(this), WEAK)) {
                    e.knockback(1.5, this.getX() - e.getX(), this.getZ() - e.getZ());
                }
            }
            });
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.chargeState() == 2) amount *= 1.5f;
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putBoolean("Berserk", this.berserk);
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput in) {
        super.readAdditionalSaveData(in);
        this.berserk = in.getBooleanOr("Berserk", false);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return PerilRegistry.PERIL_ROAR.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.HOGLIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.HOGLIN_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7f;
    }

    /** 몸은 줄었지만 기술 범위는 덜 줄인다. */
    @Override
    protected double reachFactor() {
        return 0.9;
    }
}
