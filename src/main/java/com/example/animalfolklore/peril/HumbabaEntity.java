package com.example.animalfolklore.peril;

import com.example.animalfolklore.combat.Cue;
import com.example.animalfolklore.registry.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jspecify.annotations.Nullable;

/**
 * 훔바바 (메소포타미아 『길가메시 서사시』) — 신들이 삼나무 숲을 지키라고 둔 거인. 사자의 발톱, 창자가 얽힌 듯한 얼굴,
 * 몸에 <b>일곱 겹의 광휘(멜람무)</b>를 둘렀다. 길가메시와 엔키두는 숲의 나무를 베어 그를 불러냈고, 광휘를 하나씩 벗겨 쓰러뜨렸다. 독립 중간보스 (중립).
 * <ul>
 *   <li>거대 타이가·어두운 숲에 마인크래프트 하루 한 번쯤. 키 약 3.6블록, 체력 480, 방어 12(강도 6).</li>
 *   <li><b>숲을 지킨다</b>: 평소엔 덤비지 않는다. <b>48블록 안에서 나무(원목)를 베면</b> 벤 사람을 쫓아온다. 때려도 노한다.</li>
 *   <li><b>일곱 광휘</b>: 6 이상의 한 방은 피해 대신 광휘를 한 겹 벗긴다. 그보다 약한 공격은 10%만 들어간다.
 *       일곱 겹을 다 벗기면 그제야 제대로 다친다. 싸우지 않으면 15초마다 한 겹씩 되찾는다.</li>
 *   <li><b>홍수 같은 외침</b> (10초마다, 16블록): 물결처럼 크게 밀쳐 내고 구속 II·나약함 5초. <b>숲의 뿌리</b> (12초마다): 상대 발밑에서 뿌리가 솟아 속박 3초 + 피해 8.</li>
 *   <li><b>죽음의 숨</b> (10초마다, 앞쪽 10블록): 불 대신 독안개를 뿜는다. 6초 남는 구름 셋, 독 II + 나약함. (훔바바는 독에 걸리지 않는다)</li>
 *   <li><b>굳히는 눈빛</b> (14초마다): 1초 동안 눈이 번뜩인 뒤, 그때 훔바바를 바라보던 사람은 1.5초 굳는다. 고개를 돌리면 피한다.</li>
 *   <li><b>120리그를 듣는 귀</b>: 48블록 안에서 블록을 부수거나 달리면 알아챈다. 투명·웅크리기로 숨을 수 없다.</li>
 *   <li><b>숲의 병</b>: 싸우는 동안 32블록 안 사람에게 5초마다 허기·채굴 피로.</li>
 *   <li><b>숲의 생명을 지킨다</b>: 24블록 안의 동물을 때린 사람에게 덤빈다. <b>잠재우기</b> (18초마다, 10블록): 느림 III + 어둠 2초.</li>
 *   <li><b>몸</b>: 사자 앞발 할퀴기 16 + 출혈, 독수리 뒷발 차기(6초마다, 뒤쪽 4블록 14 + 멀리 차 냄), 뱀 꼬리 물기(3초마다, 뒤쪽 5블록 6 + 독 II).</li>
 * </ul>
 */
public class HumbabaEntity extends PerilBoss {
    private static final EntityDataAccessor<Integer> DATA_AURAS = SynchedEntityData.defineId(HumbabaEntity.class, EntityDataSerializers.INT);
    public static final int MAX_AURAS = 7;
    private int roarCooldown = 100;
    // 기본 공격 20: 약패턴 = 10, 홍수 같은 외침 = 큰 패턴 ×1.3
    private static final float WEAK = 10.0f, ROAR = 26.0f;
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(18, 5);
    private final com.example.animalfolklore.arena.ArenaDevices devices = new com.example.animalfolklore.arena.ArenaDevices();
    /** 발악: 삼나무 숲의 분노 — 쓰러지는 숲 (체력 30%, 6초, 반칸형). 4칸 안에 나무(통나무)가 없는 빈터나 땅속(머리 위 두 칸)이면 무사 */
    private final com.example.animalfolklore.combat.Desperation desperation = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.humbaba.0", 0.3f, 6, com.example.animalfolklore.combat.Desperation.Kind.HALF, 24)
            .devices(this.devices, com.example.animalfolklore.arena.GimmickPadBlock.Kind.SHELTER)
            .safe(((com.example.animalfolklore.combat.Desperation.Safe) (l, b, e) -> {
                BlockPos c = e.blockPosition();
                for (BlockPos p : BlockPos.betweenClosed(c.offset(-4, -1, -4), c.offset(4, 6, 4))) if (l.getBlockState(p).is(net.minecraft.tags.BlockTags.LOGS)) return false;
                return true;
            }).or(com.example.animalfolklore.combat.Desperation.covered(2)))
            .onTick((l, b, left, total) -> {
                if (left % 3 == 0) l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()), b.getX(), b.getY() + 0.3, b.getZ(), 40, 12, 0.3, 12, 0.2);
                if (left % 5 == 0) l.sendParticles(ParticleTypes.CHERRY_LEAVES, b.getX(), b.getY() + 6, b.getZ(), 40, 14, 3, 14, 0.0);
            });
    private int rootCooldown = 140;
    private int calmTicks;
    private int gasCooldown = 120, glareCooldown = 200, glareTicks, sleepCooldown = 260, kickCooldown = 60, tailCooldown = 40;
    /** 0 평소 · 1 눈빛을 모음 · 2 숨을 뿜음 (모델용). */
    private static final EntityDataAccessor<Integer> DATA_POSE = SynchedEntityData.defineId(HumbabaEntity.class, EntityDataSerializers.INT);
    private int poseTicks;

    public HumbabaEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossEvent.BossBarColor.GREEN);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 700.0)
                .add(Attributes.ARMOR, 16.0)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, 20.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 1.5)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.SCALE, 1.3);   // 닌겐만 한 크기 (키 약 5블록)
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_AURAS, MAX_AURAS);
        builder.define(DATA_POSE, 0);
    }

    public int humbabaPose() {
        return this.entityData.get(DATA_POSE);
    }

    private void setHPose(int p, int ticks) {
        this.entityData.set(DATA_POSE, p);
        this.poseTicks = ticks;
    }

    public int auras() {
        return this.entityData.get(DATA_AURAS);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    /** 120리그를 듣는 귀: 48블록 안에서 블록을 부수면(나무를 베면 물론) 가까운 훔바바가 그 사람을 쫓는다. */
    public static void onLogBroken(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Player p = event.getPlayer();
        if (p == null || p.isCreative() || p.isSpectator()) return;
        boolean log = event.getState().is(BlockTags.LOGS);
        for (HumbabaEntity h : level.getEntitiesOfClass(HumbabaEntity.class, p.getBoundingBox().inflate(48))) {
            if (h.getTarget() == null && p instanceof ServerPlayer sp && log) {
                sp.displayClientMessage(Component.translatable("message.animalfolklore.humbaba.woken").withStyle(ChatFormatting.DARK_GREEN), true);
                h.setTarget(p);
                level.playSound(null, h.getX(), h.getY(), h.getZ(), PerilRegistry.HUMBABA_ROAR.get(), SoundSource.HOSTILE, 4.0f, 1.0f);
            } else {
                h.wake(level, p);
            }
        }
    }

    private void wake(ServerLevel level, Player p) {
        if (this.getTarget() != null || p.isCreative() || p.isSpectator()) return;
        this.setTarget(p);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), PerilRegistry.HUMBABA_ROAR.get(), SoundSource.HOSTILE, 4.0f, 1.0f);
        if (p instanceof ServerPlayer sp) sp.displayClientMessage(Component.translatable("message.animalfolklore.humbaba.heard").withStyle(ChatFormatting.DARK_GREEN), true);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !effect.is(MobEffects.POISON) && super.canBeAffected(effect);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, net.minecraft.world.entity.Entity target) {
        if (target instanceof LivingEntity bitten) com.example.animalfolklore.combat.BossElement.extra(level, bitten, com.example.animalfolklore.combat.BossElement.FIRE.by(level, this), 6.0f);   // 입은 불
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l) com.example.animalfolklore.effect.BleedingEffect.apply(l, 60, this);   // 사자 앞발
        return hit;
    }

    /** 뒤쪽(등 뒤 반원) 거리 r 안의 산 것들. */
    private java.util.List<LivingEntity> behind(ServerLevel level, double r) {
        net.minecraft.world.phys.Vec3 fwd = net.minecraft.world.phys.Vec3.directionFromRotation(0, this.yBodyRot);
        return level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 2.0, r), e -> {
            if (e == this || !e.isAlive() || (e instanceof Player p && (p.isCreative() || p.isSpectator()))) return false;
            net.minecraft.world.phys.Vec3 to = e.position().subtract(this.position()).multiply(1, 0, 1);
            return to.length() < r && to.lengthSqr() > 1.0e-4 && fwd.dot(to.normalize()) < -0.2;
        });
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.poseTicks > 0 && --this.poseTicks == 0) this.entityData.set(DATA_POSE, 0);
        if (this.tickCount % 10 == 0) {
            // 숲의 생명을 지킨다: 동물을 때린 사람에게 덤빈다 / 달리는 발소리도 듣는다
            for (net.minecraft.world.entity.animal.Animal a : level.getEntitiesOfClass(net.minecraft.world.entity.animal.Animal.class, this.getBoundingBox().inflate(24 * this.reach()))) {
                if (a.getLastHurtByMob() instanceof Player p && a.tickCount - a.getLastHurtByMobTimestamp() < 20) this.wake(level, p);
            }
            for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(48 * this.reach()), Player::isSprinting)) this.wake(level, p);
        }
        int auras = this.auras();
        if (auras > 0 && this.tickCount % 4 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.8, this.getZ(), auras, 1.0, 1.4, 1.0, 0.01);
        }
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive()) {
            if (auras < MAX_AURAS && ++this.calmTicks >= 300) {
                this.calmTicks = 0;
                this.entityData.set(DATA_AURAS, auras + 1);
            }
            return;
        }
        this.calmTicks = 0;
        if (this.glareTicks == 0 && this.desperation.tick(level, this)) return;
        if (Cue.busy(this)) return;   // 기술을 준비하는 중
        double d = this.distanceToSqr(t);
        // 굳히는 눈빛: 모으는 동안엔 다른 기술을 쓰지 않는다
        if (this.glareTicks > 0) {
            this.getNavigation().stop();
            this.getLookControl().setLookAt(t, 30.0f, 30.0f);
            if (this.tickCount % 2 == 0) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getEyeY(), this.getZ(), 6, 0.5, 0.2, 0.5, 0.05);
            if (--this.glareTicks == 0) this.glare(level);
            return;
        }
        if (--this.glareCooldown <= 0 && d < 24 * 24 * this.reach() * this.reach()) {
            this.glareCooldown = 280;
            this.bigGate.weakUsed();
            this.glareTicks = 20;
            this.setHPose(1, 22);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 1.5f, 0.6f);
            for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(32 * this.reach()))) {
                p.displayClientMessage(Component.translatable("message.animalfolklore.humbaba.glare").withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        if (--this.roarCooldown <= 0 && this.bigGate.ready(this.tickCount) && d < 16 * 16 * this.reach() * this.reach()) {
            this.roarCooldown = 200;   // 홍수 같은 외침 (큰 패턴)
            this.bigGate.bigUsed(this.tickCount);
            Cue.circle(level, this, 16.0 * this.reach() + this.getBbWidth() * 0.5, 26, Cue.WATER);
            Cue.warn(level, this, true);
            Cue.after(level, this, 26, true, () -> {
                        level.playSound(null, this.getX(), this.getY(), this.getZ(), PerilRegistry.HUMBABA_ROAR.get(), SoundSource.HOSTILE, 4.0f, 0.9f);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 3.0f, 0.5f);
            Cue.impact(level, this, this.position(), 16.0 * this.reach(), 1.8f, Cue.WATER);
            for (int i = 0; i < 24; i++) {
                double a = i / 24.0 * Math.PI * 2;
                level.sendParticles(ParticleTypes.SPLASH, this.getX() + Math.cos(a) * 4, this.getY() + 0.5, this.getZ() + Math.sin(a) * 4, 6, 0.4, 0.2, 0.4, 0.3);
            }
            for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(16 * this.reach()), pl -> pl.isAlive() && !pl.isSpectator() && !pl.isCreative())) {
                p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 1), this);
                p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0), this);
                com.example.animalfolklore.combat.BossElement.both(level, p, this.damageSources().mobAttack(this), ROAR, com.example.animalfolklore.combat.BossElement.WATER.by(level, this), 10.0f);
                net.minecraft.world.phys.Vec3 out = p.position().subtract(this.position()).multiply(1, 0, 1);
                out = out.lengthSqr() > 1.0e-4 ? out.normalize().scale(1.4) : new net.minecraft.world.phys.Vec3(1.4, 0, 0);
                p.setDeltaMovement(out.x, 0.45, out.z);
                p.hurtMarked = true;
            }
            });
            return;
        }
        if (--this.gasCooldown <= 0 && d < 10 * 10 * this.reach() * this.reach()) {
            this.gasCooldown = 200;
            this.bigGate.weakUsed();
            Vec3 ahead = t.position().subtract(this.position()).multiply(1, 0, 1);
            Vec3 dir = ahead.lengthSqr() > 1.0e-4 ? ahead.normalize() : Vec3.directionFromRotation(0, this.getYRot());
            Cue.line(level, this, this.position(), dir, 13.0, 5.0, 16, Cue.POISON);
            Cue.after(level, this, 16, true, () -> this.deathBreath(level, dir));
            return;
        }
        if (--this.sleepCooldown <= 0 && d < 10 * 10 * this.reach() * this.reach()) {
            this.sleepCooldown = 360;   // 숲의 생명을 잠재우는 힘
            this.bigGate.weakUsed();
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 2.5f, 0.5f);
            level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, this.getX(), this.getY() + 2.0, this.getZ(), 60, 5.0, 1.5, 5.0, 0.0);
            for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(10 * this.reach()), pl -> pl.isAlive() && !pl.isSpectator() && !pl.isCreative())) {
                p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 2), this);
                p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 40, 0), this);
            }
        }
        if (this.tickCount % 100 == 0) {   // 숲의 병
            for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(32 * this.reach()), pl -> pl.isAlive() && !pl.isSpectator() && !pl.isCreative())) {
                p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 120, 0), this);
                p.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 120, 0), this);
            }
        }
        if (--this.kickCooldown <= 0) {   // 독수리 뒷발 차기
            var back = this.behind(level, 4.0);
            if (!back.isEmpty()) {
                this.kickCooldown = 120;
                Cue.cone(level, this, this.position(), Vec3.directionFromRotation(0, this.yBodyRot).scale(-1.0), 4.0, 78.0, 13, Cue.DANGER);
                Cue.pose(this, com.example.animalfolklore.combat.BossPosePayload.TOSS, 13);
                Cue.after(level, this, 13, true, () -> {
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_ATTACK, SoundSource.HOSTILE, 2.0f, 0.8f);
                for (LivingEntity e : this.behind(level, 4.0)) {
                    if (e.hurtServer(level, this.damageSources().mobAttack(this), WEAK)) {
                        net.minecraft.world.phys.Vec3 out = e.position().subtract(this.position()).multiply(1, 0, 1).normalize().scale(2.2);
                        e.setDeltaMovement(out.x, 0.6, out.z);
                        e.hurtMarked = true;
                    }
                }
                });
                return;
            } else this.kickCooldown = 10;
        }
        if (--this.tailCooldown <= 0) {   // 뱀 꼬리 물기
            var back = this.behind(level, 5.0);
            if (!back.isEmpty()) {
                this.tailCooldown = 60;
                LivingEntity e = back.get(this.random.nextInt(back.size()));
                level.playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.EVOKER_FANGS_ATTACK, SoundSource.HOSTILE, 1.5f, 1.4f);
                if (e.hurtServer(level, this.damageSources().mobAttack(this), WEAK)) e.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1), this);
            } else this.tailCooldown = 10;
        }
        if (--this.rootCooldown <= 0 && d < 20 * 20 * this.reach() * this.reach()) {
            this.rootCooldown = 240;
            this.bigGate.weakUsed();
            Vec3 at = t.position();   // 발밑에서 뿌리가 솟는다: 예고를 보고 벗어나면 피한다
            Cue.circle(level, this, at, 2.2, 18, Cue.EARTH);
            Cue.after(level, this, 18, false, () -> {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()), at.x, at.y + 0.3, at.z, 50, 0.9, 0.4, 0.9, 0.2);
                level.playSound(null, at.x, at.y, at.z, SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 2.0f, 0.6f);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(at, at).inflate(3.0), e -> e != this && e.isAlive() && Cue.inCircle(e, at, 2.2))) {
                    if (e.hurtServer(level, this.damageSources().mobAttack(this), WEAK)) e.addEffect(new MobEffectInstance(ModEffects.BINDING, 60, 0), this);
                }
            });
        }
    }

    /** 죽음의 숨: 앞쪽에 독안개 구름 셋 (불은 쓰지 않는다 — 삼나무 숲이 타면 안 되니까). */
    private void deathBreath(ServerLevel level, Vec3 fwd) {
        this.setHPose(2, 30);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PUFFER_FISH_BLOW_OUT, SoundSource.HOSTILE, 3.0f, 0.4f);
        for (int i = 1; i <= 3; i++) {
            double dist = i * 3.2;
            net.minecraft.world.entity.AreaEffectCloud cloud = new net.minecraft.world.entity.AreaEffectCloud(level, this.getX() + fwd.x * dist, this.getY() + 0.2, this.getZ() + fwd.z * dist);
            cloud.setOwner(this);
            cloud.setRadius(1.6f + i * 0.5f);
            cloud.setWaitTime(0);
            cloud.setDuration(120);
            cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1));
            cloud.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0));
            level.addFreshEntity(cloud);
        }
        for (int i = 1; i <= 10; i++) {
            level.sendParticles(ParticleTypes.SNEEZE, this.getX() + fwd.x * i, this.getEyeY() - 0.5, this.getZ() + fwd.z * i, 6, i * 0.15, 0.3, i * 0.15, 0.02);
        }
    }

    /** 굳히는 눈빛: 지금 이쪽을 바라보는 사람은 1.5초 굳는다. */
    private void glare(ServerLevel level) {
        net.minecraft.world.phys.Vec3 eye = this.getEyePosition();
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 2.0f, 1.4f);
        level.sendParticles(ParticleTypes.END_ROD, eye.x, eye.y, eye.z, 30, 0.3, 0.3, 0.3, 0.3);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(24 * this.reach()), pl -> pl.isAlive() && !pl.isSpectator() && !pl.isCreative())) {
            net.minecraft.world.phys.Vec3 to = eye.subtract(p.getEyePosition());
            if (to.lengthSqr() < 1.0e-4 || p.getViewVector(1.0f).dot(to.normalize()) < 0.8 || !p.hasLineOfSight(this)) continue;
            p.addEffect(new MobEffectInstance(ModEffects.STUN, 30, 0), this);
            p.displayClientMessage(Component.translatable("message.animalfolklore.humbaba.petrified").withStyle(ChatFormatting.GRAY), true);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        int auras = this.auras();
        if (auras > 0 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (source.getEntity() instanceof LivingEntity l && this.getTarget() == null) this.setTarget(l);
            if (amount >= 6.0f) {
                // 광휘를 한 겹 벗긴다
                this.entityData.set(DATA_AURAS, auras - 1);
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.HOSTILE, 2.0f, 0.6f);
                level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 2.0, this.getZ(), 30, 0.8, 1.0, 0.8, 0.15);
                if (source.getEntity() instanceof ServerPlayer p) {
                    p.displayClientMessage(Component.translatable(auras - 1 == 0 ? "message.animalfolklore.humbaba.bare" : "message.animalfolklore.humbaba.aura", auras - 1)
                            .withStyle(auras - 1 == 0 ? ChatFormatting.GOLD : ChatFormatting.YELLOW), true);
                }
                return false;
            }
            amount *= 0.1f;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected boolean showBar() {
        return this.getTarget() != null;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Auras", this.auras());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(DATA_AURAS, input.getIntOr("Auras", MAX_AURAS));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.getTarget() != null ? PerilRegistry.HUMBABA_ROAR.get() : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }
}
