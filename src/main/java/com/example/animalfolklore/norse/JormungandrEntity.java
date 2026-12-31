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
import net.minecraft.tags.FluidTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.material.FluidState;

/**
 * 요르문간드 (북유럽) — 바다를 한 바퀴 감고 제 꼬리를 문 세계뱀. 라그나로크에 대기와 물을 독으로 물들이고 홍수로 땅을 휩쓸며 바다에서 나와 신들을 친다.
 * 네더에서는 용암 바다에서 솟는다. 중간보스, 체력 520 · 방어 12 · 공격 16, 배만 한 거인(똬리를 튼 키 약 14블록).
 * <ul>
 *   <li>물면 휘감아 속박 3초 + <b>아홉 걸음의 맹독</b>. 5초마다 독을 뿜는다(8 + 독 II 5초 + 아홉 걸음).</li>
 *   <li><b>대기를 물들이는 독</b>: 싸움이 길어질수록 둘레의 독안개가 30초마다 넓어진다(반경 20 → 최대 44, 독 I).</li>
 *   <li><b>독에 물든 용암 바다</b>: 곁 32블록의 용암·물 속이나 위에 있으면 독 II + 시듦.</li>
 *   <li><b>홍수</b> (15초마다): 몸을 높이 일으켰다가 앞쪽으로 내리쳐 용암 해일 — 14 + 크게 밀침 + 불 4초.</li>
 *   <li><b>바다에서 솟구치기</b> (12초마다): 용암 속으로 사라졌다가 1초 예고(거품) 뒤 상대 발밑에서 솟구쳐 문다 — 18 + 띄움 + 아홉 걸음.</li>
 *   <li><b>우로보로스</b> (체력 30% 아래 한 번): 4초 동안 제 꼬리를 물고 고리가 되어 받는 피해 1/10, 체력 20% 회복, 고리 안의 상대는 1초마다 6 + 속박.</li>
 *   <li><b>숙적 토르</b>: 묠니르로 맞으면 피해 2배. 하지만 묠니르로 마지막 일격을 넣은 사람에게 아홉 걸음의 맹독이 남는다.</li>
 *   <li>꼬리 휩쓸기 (체력 절반 아래): 둘레 10 + 넉백.</li>
 * </ul>
 * 드롭: 요르문간드의 비늘 (니드호그를 부르는 재료).
 */
public class JormungandrEntity extends NorseBoss {
    /** 모델 자세: 0 똬리 · 1 홍수(일으킴) · 2 잠수 · 3 우로보로스. */
    private static final EntityDataAccessor<Integer> DATA_POSE = SynchedEntityData.defineId(JormungandrEntity.class, EntityDataSerializers.INT);
    public static final int COIL = 0, REAR = 1, DIVE = 2, OUROBOROS = 3;
    private int spit = 60, sweep = 160, flood = 200, surge = 160, poseTicks, fightTicks;
    // 기본 공격 22: 약패턴 = 11, 용암 해일 = 큰 패턴 ×1.4
    private static final float WEAK = 11.0f, FLOOD = 22.0f;
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(18, 5);
    private final com.example.animalfolklore.arena.ArenaDevices devices = new com.example.animalfolklore.arena.ArenaDevices();
    /** 발악: 세계를 감은 고리 — 요르문간드의 포옹 (체력 25%, 8초, 전멸형). 고리 밖(36블록)으로 빠져나가거나 물속 깊이(4칸) 잠수 */
    private final com.example.animalfolklore.combat.Desperation desperation = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.jormungandr.0", 0.25f, 8, com.example.animalfolklore.combat.Desperation.Kind.WIPE, 36)
            .devices(this.devices, com.example.animalfolklore.arena.GimmickPadBlock.Kind.WATER)
            .safe(com.example.animalfolklore.combat.Desperation.underwater(4))
            .onTick((l, b, left, total) -> {
                if (left % 3 != 0) return;
                double r = 36.0 * (1.0 - (double) left / total) + 4;
                for (int i = 0; i < 48; i++) {
                    double a = i * Math.PI / 24;
                    l.sendParticles(ParticleTypes.LAVA, b.getX() + Math.cos(a) * r, b.getY() + 0.5, b.getZ() + Math.sin(a) * r, 1, 0.2, 0.2, 0.2, 0);
                }
                l.sendParticles(ParticleTypes.ITEM_SLIME, b.getX(), b.getY() + 2, b.getZ(), 40, 16, 2, 16, 0);
            });
    private boolean ouroborosUsed;
    private @Nullable Player mjolnirKiller;

    public JormungandrEntity(EntityType<? extends JormungandrEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.GREEN);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(950, 16, 22, 0.26).add(Attributes.ARMOR_TOUGHNESS, 6.0)
                .add(Attributes.SCALE, 3.4);   // 배만 한 거인
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_POSE, COIL);
    }

    public int jPose() {
        return this.entityData.get(DATA_POSE);
    }

    private void setJPose(int p, int ticks) {
        this.entityData.set(DATA_POSE, p);
        this.poseTicks = ticks;
    }

    @Override
    public boolean canStandOnFluid(FluidState fluid) {
        return fluid.is(FluidTags.LAVA);
    }

    private static void nineSteps(LivingEntity e, Mob from) {
        e.addEffect(new MobEffectInstance(ModEffects.NINE_STEPS, 600, 0), from);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level() instanceof ServerLevel sl && this.lair() != null) this.devices.tick(sl, this, com.example.animalfolklore.arena.ArenaDevices.Layout.VENOM, this.lair().above());
        if (!(this.level() instanceof ServerLevel level)) return;
        int p = this.jPose();
        if (this.poseTicks > 0 && --this.poseTicks == 0) this.poseEnd(level, p);
        if (p == DIVE) {                       // 잠수: 용암 속에서 상대 발밑으로 다가간다
            this.getNavigation().stop();
            this.setDeltaMovement(Vec3.ZERO);
            LivingEntity t = this.getTarget();
            if (t != null && this.poseTicks <= 20) {
                level.sendParticles(ParticleTypes.LAVA, t.getX(), t.getY() + 0.2, t.getZ(), 4, 1.5, 0.1, 1.5, 0.0);
                level.sendParticles(ParticleTypes.BUBBLE_POP, t.getX(), t.getY() + 0.3, t.getZ(), 10, 2.0, 0.2, 2.0, 0.05);
            }
            return;
        }
        if (p == OUROBOROS) {                  // 제 꼬리를 문 고리: 회복하며 안쪽을 조인다
            this.getNavigation().stop();
            this.heal(this.getMaxHealth() * 0.2f / 80.0f);
            if (this.tickCount % 20 == 0) {
                double r = 6.0 * this.reach();
                level.sendParticles(ParticleTypes.ITEM_SLIME, this.getX(), this.getY() + 1, this.getZ(), 30, r * 0.6, 0.5, r * 0.6, 0.0);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 3.0, r), e -> e != this && e.isAlive() && e.distanceTo(this) < r)) {
                    if (e.hurtServer(level, this.damageSources().mobAttack(this), 6.0f)) e.addEffect(new MobEffectInstance(ModEffects.BINDING, 30, 0), this);
                }
            }
            return;
        }
        LivingEntity t = this.getTarget();
        if (t != null) this.fightTicks++;
        else this.fightTicks = Math.max(0, this.fightTicks - 2);
        // 대기를 물들이는 독: 싸움이 길어질수록 넓어진다
        if (this.fightTicks > 0 && this.tickCount % 20 == 0) {
            double r = Math.min(44.0, 20.0 + 6.0 * (this.fightTicks / 600));
            for (int k = 0; k < 24; k++) {
                double a = this.random.nextDouble() * Math.PI * 2, d = this.random.nextDouble() * r;
                level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, this.getX() + Math.cos(a) * d, this.getY() + 1 + this.random.nextDouble() * 6, this.getZ() + Math.sin(a) * d, 1, 0, 0, 0, 0);
            }
            for (Player pl : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(r, 12, r), pl -> pl.isAlive() && !pl.isCreative() && !pl.isSpectator() && pl.distanceTo(this) < r)) {
                pl.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), this);
            }
        }
        // 독에 물든 용암 바다
        if (this.tickCount % 10 == 0) {
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(32, 8, 32), e -> e != this && e.isAlive() && !(e instanceof NorseBoss))) {
                boolean sea = e.isInLava() || e.isInWater() || !level.getFluidState(e.blockPosition().below()).isEmpty();
                if (!sea || (e instanceof Player pl && (pl.isCreative() || pl.isSpectator()))) continue;
                e.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 1), this);
                e.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0), this);
            }
        }
        if (t == null || !t.isAlive()) return;
        if (p == COIL && this.desperation.tick(level, this)) return;
        if (!this.ouroborosUsed && this.getHealth() < this.getMaxHealth() * 0.3f) {
            this.ouroborosUsed = true;
            this.setJPose(OUROBOROS, 80);
            Cue.pool(level, this, 6.0 * this.reach(), 80, Cue.POISON);
            this.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 3.0f, 0.5f);
            this.announce(level, "message.animalfolklore.jormungandr.ouroboros");
            return;
        }
        if (Cue.busy(this)) return;
        if (p == REAR) return;                 // 홍수를 일으키는 중
        if (--this.flood <= 0 && this.bigGate.ready(this.tickCount) && this.distanceToSqr(t) < Math.pow(14 * this.reach(), 2)) {
            this.flood = 300;
            this.bigGate.bigUsed(this.tickCount);
            this.setJPose(REAR, 28);
            Cue.cone(level, this, this.position(), Vec3.directionFromRotation(0, this.yBodyRot), 12.0 * this.reach(), 69.0, 28, Cue.FIRE);
            Cue.warn(level, this, true);
            this.floodYaw = this.yBodyRot;
            this.getNavigation().stop();
            this.playSound(SoundEvents.ELDER_GUARDIAN_AMBIENT, 3.0f, 0.5f);
            return;
        }
        if (--this.surge <= 0 && this.distanceToSqr(t) > 25) {
            this.surge = 240;
            this.bigGate.weakUsed();
            this.setJPose(DIVE, 40);
            Cue.circle(level, t, 2.0 + this.getBbWidth() * 0.5, 40, Cue.FIRE);
            this.setInvisible(true);
            this.playSound(SoundEvents.GENERIC_SPLASH, 3.0f, 0.5f);
            level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 1, this.getZ(), 30, 3, 0.5, 3, 0.0);
            return;
        }
        if (--this.spit <= 0 && this.inRange(t, 4 * this.reach(), 16 * this.reach())) {
            this.spit = 100;
            this.line(level, this.getEyePosition(), t.getEyePosition(), ParticleTypes.ITEM_SLIME, 14);
            t.hurtServer(level, this.damageSources().mobProjectile(this, this), WEAK);
            this.bigGate.weakUsed();
            t.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), this);
            nineSteps(t, this);
            this.playSound(SoundEvents.LLAMA_SPIT, 2.0f, 0.4f);
        }
        if (this.getHealth() < this.getMaxHealth() * 0.5f && --this.sweep <= 0) {
            this.sweep = 140;
            this.bigGate.weakUsed();
            Cue.circle(level, this, 5.0 * this.reach() + this.getBbWidth() * 0.5, 16, Cue.DANGER);
            Cue.after(level, this, 16, true, () -> {
                        level.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX(), this.getY() + 1.0, this.getZ(), 10, 3.0, 0.3, 3.0, 0.0);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(5.0 * this.reach()), e -> e != this)) {
                if (e.hurtServer(level, this.damageSources().mobAttack(this), WEAK)) e.knockback(1.5, this.getX() - e.getX(), this.getZ() - e.getZ());
            }
            this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0f, 0.4f);
            });
        }
    }

    private float floodYaw;

    /** 자세가 끝날 때: 홍수 내리치기 / 솟구치기 / 고리 풀기. */
    private void poseEnd(ServerLevel level, int p) {
        this.entityData.set(DATA_POSE, COIL);
        LivingEntity t = this.getTarget();
        if (p == REAR) {                        // 홍수: 앞쪽 부채꼴 용암 해일
            Vec3 fwd = Vec3.directionFromRotation(0, this.floodYaw);   // 예고한 쪽 그대로
            Cue.impact(level, this, this.position(), 8.0, 1.8f, Cue.FIRE);
            double r = 12.0 * this.reach();
            this.playSound(SoundEvents.GENERIC_SPLASH, 4.0f, 0.4f);
            this.playSound(SoundEvents.LAVA_POP, 4.0f, 0.5f);
            for (int i = 2; i < (int) r; i += 2) {
                for (int k = -2; k <= 2; k++) {
                    Vec3 side = new Vec3(-fwd.z, 0, fwd.x).scale(k * i * 0.25);
                    level.sendParticles(ParticleTypes.LAVA, this.getX() + fwd.x * i + side.x, this.getY() + 0.5, this.getZ() + fwd.z * i + side.z, 2, 0.5, 0.3, 0.5, 0.0);
                    level.sendParticles(ParticleTypes.FALLING_LAVA, this.getX() + fwd.x * i + side.x, this.getY() + 2.5, this.getZ() + fwd.z * i + side.z, 2, 0.5, 1.0, 0.5, 0.0);
                }
            }
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 4.0, r), e -> e != this && e.isAlive())) {
                Vec3 to = e.position().subtract(this.position()).multiply(1, 0, 1);
                if (to.length() > r || to.lengthSqr() < 1.0e-4 || fwd.dot(to.normalize()) < 0.35) continue;
                if (e.hurtServer(level, com.example.animalfolklore.combat.BossElement.FIRE.by(level, this), FLOOD)) {
                    Vec3 push = to.normalize().scale(2.0);
                    e.setDeltaMovement(push.x, 0.7, push.z);
                    e.hurtMarked = true;
                    e.igniteForSeconds(4.0f);
                }
            }
        } else if (p == DIVE) {                 // 상대 발밑에서 솟구친다
            this.setInvisible(false);
            if (t != null && t.isAlive()) {
                this.teleportTo(t.getX(), t.getY(), t.getZ());
                level.sendParticles(ParticleTypes.LAVA, t.getX(), t.getY() + 1, t.getZ(), 40, 2, 1.5, 2, 0.0);
                this.playSound(SoundEvents.ENDER_DRAGON_GROWL, 3.0f, 1.3f);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(2.0), e -> e != this && e.isAlive())) {
                    if (e.hurtServer(level, com.example.animalfolklore.combat.BossElement.FIRE.by(level, this), 8.0f)) {
                        e.setDeltaMovement(e.getDeltaMovement().add(0, 1.2, 0));
                        e.hurtMarked = true;
                        nineSteps(e, this);
                    }
                }
            }
        }
    }

    private void announce(ServerLevel level, String key) {
        for (net.minecraft.server.level.ServerPlayer pl : level.getEntitiesOfClass(net.minecraft.server.level.ServerPlayer.class, this.getBoundingBox().inflate(64))) {
            pl.displayClientMessage(net.minecraft.network.chat.Component.translatable(key).withStyle(ChatFormatting.DARK_GREEN), true);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.jPose() == DIVE) return false;                          // 용암 속에 숨었다
        if (this.jPose() == OUROBOROS) amount *= 0.1f;
        boolean mjolnir = source.getEntity() instanceof Player pl && pl.getMainHandItem().is(NorseRegistry.MJOLNIR.get())
                && source.getDirectEntity() == pl;
        if (mjolnir) amount *= 2.0f;                                     // 숙적 토르의 망치
        boolean hit = super.hurtServer(level, source, amount);
        if (hit && mjolnir && this.isDeadOrDying()) this.mjolnirKiller = (Player) source.getEntity();
        return hit;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.mjolnirKiller != null && this.level() instanceof ServerLevel) {   // 이겼지만 아홉 걸음의 맹독이 남는다
            nineSteps(this.mjolnirKiller, this);
            this.mjolnirKiller.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.animalfolklore.jormungandr.nine_steps").withStyle(ChatFormatting.DARK_GREEN), true);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l) {
            l.addEffect(new MobEffectInstance(ModEffects.BINDING, 60, 0), this);
            nineSteps(l, this);
        }
        return hit;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putBoolean("Ouroboros", this.ouroborosUsed);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.ouroborosUsed = in.getBooleanOr("Ouroboros", false);
        this.setInvisible(false);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.ELDER_GUARDIAN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ELDER_GUARDIAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ELDER_GUARDIAN_DEATH;
    }
}
