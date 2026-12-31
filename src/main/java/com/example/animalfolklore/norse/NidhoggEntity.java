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

/**
 * 니드호그 (북유럽) — 세계수 이그드라실의 뿌리를 갉고 시체를 뜯는 독룡. 사방신급, 체력 1200 · 방어 18 · 공격 24.
 * 요르문간드와 수르트를 쓰러뜨려 얻은 재료로 만든 "갉힌 세계수 뿌리"를 쓰면 불러낸다. 공중을 떠다니며 싸운다.
 * <ul>
 *   <li>독 숨결 (6초): 앞쪽 10블록 부채꼴 10 피해 + 독 Ⅱ·시듦 5초.</li>
 *   <li>뼈 조각 비 (10초): 상대 주위 다섯 군데 8 피해.</li>
 *   <li>돌진 (8초): 하늘을 올려다보며 0.5초 멈췄다가 상대를 향해 일직선으로 내리꽂힌다 (부딪히면 물기 24 + 밀침).</li>
 *   <li>세상의 종말 (25초): 둘레 24블록의 모든 생물에게 시듦 5초.</li>
 *   <li>부하 소환 (체력 2/3 아래, 한 번): 함께 뿌리를 갉는 일곱 뱀 — 고인·모인·그라프비트니르·그라바크(엘리트급),
 *       그라프볼루드·오프니르·스바프니르(상급 엘리트급) — 이 상대 둘레의 땅에서 솟아오른다.</li>
 * </ul>
 * 드롭: 니드호그의 독 비늘.
 */
public class NidhoggEntity extends NorseBoss {
    private int breath = 100, rain = 200, dash = 160, doom = 300, rearing, dashing;
    // 기본 공격 36: 약패턴 = 18, 돌진 물기 = 큰 패턴 ×1.4, 세계수 뿌리 갉기 = ×1.3
    private static final float WEAK = 18.0f;
    /** 세상의 종말: 반경. 예고 3.5초 안에 가운데에서도 걸어 나갈 수 있게 (2026-12-30). */
    private static final double DOOM = 16.0;
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(15, 5);
    private final com.example.animalfolklore.arena.ArenaDevices devices = new com.example.animalfolklore.arena.ArenaDevices();
    /** 뿌리 방 바닥 한가운데 (제단이 알려 준다). */
    private net.minecraft.core.@org.jspecify.annotations.Nullable BlockPos arena;

    public void setArena(net.minecraft.core.BlockPos arena) {
        this.arena = arena.immutable();
    }

    /** 발악 1: 라그나로크의 독 — 세계수의 비명 (체력 60%, 8초, 반칸형). 독이 닿지 않는 높은 곳(10칸 위) */
    private final com.example.animalfolklore.combat.Desperation desp0 = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.nidhogg.0", 0.6f, 8, com.example.animalfolklore.combat.Desperation.Kind.HALF, 40)
            .devices(this.devices, com.example.animalfolklore.arena.GimmickPadBlock.Kind.HIGH)
            .onTick((l, b, left, total) -> {
                b.setDeltaMovement(Vec3.ZERO);
                if (left % 3 == 0) l.sendParticles(ParticleTypes.SNEEZE, b.getX(), b.getY() - 4, b.getZ(), 120, 20, 2, 20, 0.01);
            });
    /** 발악 2: 세계수 뿌리 붕괴 (체력 25%, 10초, 전멸형). 흰 원의 단단한 발판으로 건너가거나 겉날개로 날아라 */
    private final com.example.animalfolklore.combat.Desperation desp1 = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.nidhogg.1", 0.25f, 10, com.example.animalfolklore.combat.Desperation.Kind.WIPE, 40)
            .onStart((l, b, left, total) -> this.nidSpots(l))
            .onTick((l, b, left, total) -> {
                b.setDeltaMovement(Vec3.ZERO);
                if (left % 4 == 0) l.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.ROOTED_DIRT.defaultBlockState()), b.getX(), b.getY() - 6, b.getZ(), 80, 20, 1, 20, 0.2);
            });
    {
        this.desp0.safe(com.example.animalfolklore.combat.Desperation.high(this.desp0, 10).or(this.devices.towerTop()));
        this.desp1.safe(com.example.animalfolklore.combat.Desperation.inSpots(this.desp1).or((l, b, e) -> e.isFallFlying()));
    }

    private void nidSpots(ServerLevel l) {
        this.desp1.pickSpots(l, this, 4, 8, 24, 2.5);
    }
    private boolean summoned;
    private Vec3 dashDir = Vec3.ZERO;

    public NidhoggEntity(EntityType<? extends NidhoggEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.GREEN);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(2200, 20, 36, 0.3).add(Attributes.ARMOR_TOUGHNESS, 8.0).add(Attributes.FLYING_SPEED, 0.5).add(Attributes.SCALE, 6.0);   // 거북선 세 배 (몸길이 약 75블록)
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 32.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, NidSerpentEntity.class));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level() instanceof ServerLevel sl) this.devices.tick(sl, this, com.example.animalfolklore.arena.ArenaDevices.Layout.ROOT, this.arena);
        if (!(this.level() instanceof ServerLevel level)) return;
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive()) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.8));
            this.rearing = this.dashing = 0;
            return;
        }
        if (!this.summoned && this.getHealth() <= this.getMaxHealth() * (2.0f / 3.0f)) this.summonSerpents(level, t);
        if (this.rearing == 0 && this.dashing == 0 && (this.desp0.tick(level, this) || this.desp1.tick(level, this))) return;
        if (this.rearing > 0) {
            // 하늘을 올려다보며 멈춤
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
            this.setXRot(-70.0f);
            if (--this.rearing == 0) {
                this.dashDir = t.getEyePosition().subtract(this.position()).normalize();
                this.dashing = 30;
                Cue.line(level, this, new Vec3(this.getX(), t.getY(), this.getZ()), this.dashDir, 42.0, 7.0, 10, Cue.DARK);
                this.playSound(SoundEvents.ENDER_DRAGON_FLAP, 3.0f, 0.6f);
            }
            return;
        }
        if (this.dashing > 0) {
            this.dashing--;
            this.setDeltaMovement(this.dashDir.scale(1.4));
            this.setYRot((float) (Math.atan2(this.dashDir.z, this.dashDir.x) * (180 / Math.PI)) - 90.0f);
            level.sendParticles(ParticleTypes.SNEEZE, this.getX(), this.getY() + 1.0, this.getZ(), 4, 0.8, 0.5, 0.8, 0.01);
            if (this.distanceToSqr(t) < 3.5 * 3.5) {
                com.example.animalfolklore.combat.BossElement.extra(level, t, com.example.animalfolklore.combat.BossElement.WATER.by(level, this), 12.0f);
                if (t.isAlive()) com.example.animalfolklore.combat.Patterns.hitBig(level, this, t, 1.4f);   // 큰 패턴: 돌진 물기
                t.knockback(2.0, this.getX() - t.getX(), this.getZ() - t.getZ());
                this.dashing = 0;
            } else if (this.horizontalCollision || this.verticalCollision) {
                this.dashing = 0;
            }
            return;
        }
        if (Cue.busy(this)) return;   // 기술을 준비하는 중 (제자리에 떠 있는다)
        this.getLookControl().setLookAt(t, 20, 20);
        Vec3 goal = com.example.animalfolklore.combat.Patterns.flyBase(this, t).add(Math.sin(this.tickCount * 0.03) * 8, 6, Math.cos(this.tickCount * 0.03) * 8);
        Vec3 to = goal.subtract(this.position());
        if (to.lengthSqr() > 1) this.setDeltaMovement(this.getDeltaMovement().scale(0.6).add(to.normalize().scale(0.35 * 0.4)));
        this.setYRot((float) (Math.atan2(to.z, to.x) * (180 / Math.PI)) - 90.0f);
        if (--this.dash <= 0 && this.bigGate.ready(this.tickCount)) {
            this.dash = 160;
            this.bigGate.bigUsed(this.tickCount);
            this.rearing = 22;
            Cue.circle(level, t, 3.6, 22, Cue.DARK);
            Cue.warn(level, this, true);
            this.playSound(SoundEvents.ENDER_DRAGON_GROWL, 2.0f, 0.7f);
        }
        if (--this.doom <= 0 && this.bigGate.ready(this.tickCount)) {
            this.doom = 500;
            this.bigGate.bigUsed(this.tickCount);
            Vec3 under = new Vec3(this.getX(), t.getY(), this.getZ());
            Cue.circle(level, this, under, DOOM, 70, Cue.DARK);
            Cue.warn(level, this, true);
            Cue.after(level, this, 70, true, () -> {
                Cue.impact(level, this, under, DOOM, 2.2f, Cue.DARK);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(24.0), e -> e != this && e.isAlive() && !(e instanceof NidSerpentEntity) && Math.hypot(e.getX() - under.x, e.getZ() - under.z) <= DOOM)) com.example.animalfolklore.combat.Patterns.hitBig(level, this, e, 1.3f);
                this.endOfTheWorld(level, under);
            });
            return;
        }
        if (--this.breath <= 0 && this.inRange(t, 0, 12)) {
            this.breath = 120;
            this.bigGate.weakUsed();
            Vec3 face = t.position().subtract(this.position()).normalize();
            Cue.cone(level, this, new Vec3(this.getX(), t.getY(), this.getZ()), face, 10.0 + this.getBbWidth() * 0.5, 53.0, 16, Cue.POISON);
            Cue.after(level, this, 16, true, () -> {
                        for (int i = 1; i <= 10; i++) level.sendParticles(ParticleTypes.SNEEZE, this.getX() + face.x * i, this.getEyeY() + face.y * i, this.getZ() + face.z * i, 10, 0.6, 0.6, 0.6, 0.01);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(10.0), e -> e != this && !(e instanceof NidSerpentEntity))) {
                if (e.position().subtract(this.position()).normalize().dot(face) > 0.6 && e.hurtServer(level, this.damageSources().indirectMagic(this, this), WEAK)) {
                    e.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), this);
                    e.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0), this);
                }
            }
            this.playSound(SoundEvents.ENDER_DRAGON_SHOOT, 2.0f, 0.6f);
            });
        }
        if (--this.rain <= 0) {
            this.rain = 200;
            this.bigGate.weakUsed();
            for (int i = 0; i < 5; i++) {   // 뼈 비: 떨어질 자리가 먼저 보인다
                Vec3 at = new Vec3(t.getX() + this.random.nextInt(9) - 4, t.getY(), t.getZ() + this.random.nextInt(9) - 4);
                Cue.circle(level, this, at, 1.8, 20 + i * 2, Cue.DARK);
                Cue.after(level, this, 20 + i * 2, false, () -> {
                    level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.BONE_BLOCK.defaultBlockState()), at.x, at.y + 0.5, at.z, 30, 0.6, 0.8, 0.6, 0.1);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(at.x - 1.5, at.y - 1, at.z - 1.5, at.x + 1.5, at.y + 3, at.z + 1.5), e -> e != this && !(e instanceof NidSerpentEntity))) {
                        e.hurtServer(level, this.damageSources().mobAttack(this), WEAK);
                    }
                    level.playSound(null, at.x, at.y, at.z, SoundEvents.BONE_BLOCK_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.5f, 0.6f);
                });
            }
        }
    }

    /** 세상의 종말: 둘레 24블록의 모든 생물(일곱 뱀 제외)에게 시듦 5초. */
    private void endOfTheWorld(ServerLevel level, Vec3 at) {
        for (int i = 0; i < 48; i++) {
            double a = i * Math.PI * 2 / 48;
            for (double r = 6; r <= DOOM; r += 5) {
                level.sendParticles(ParticleTypes.SOUL, at.x + Math.cos(a) * r, at.y + 0.3, at.z + Math.sin(a) * r, 1, 0.2, 0.4, 0.2, 0.01);
            }
        }
        level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1, this.getZ(), 60, 3, 2, 3, 0.05);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(24.0), e -> e != this && !(e instanceof NidSerpentEntity))) {
            if (Math.hypot(e.getX() - at.x, e.getZ() - at.z) <= DOOM) e.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0), this);
        }
        this.playSound(SoundEvents.ENDER_DRAGON_GROWL, 3.0f, 0.4f);
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(32.0))) {
            com.example.animalfolklore.kfolk.Kfolk.tell(p, "nidhogg.doom", net.minecraft.ChatFormatting.DARK_GREEN);
        }
    }

    /** 부하 소환: 일곱 뱀이 상대 둘레의 땅에서 솟는다. */
    private void summonSerpents(ServerLevel level, LivingEntity t) {
        this.summoned = true;
        var types = java.util.List.of(NorseRegistry.GOINN, NorseRegistry.MOINN, NorseRegistry.GRAFVITNIR, NorseRegistry.GRABAKR,
                NorseRegistry.GRAFVOLLUDR, NorseRegistry.OFNIR, NorseRegistry.SVAFNIR);
        for (int i = 0; i < types.size(); i++) {
            double a = i * Math.PI * 2 / types.size();
            NidSerpentEntity s = types.get(i).get().create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
            if (s == null) continue;
            s.snapTo(t.getX() + Math.cos(a) * 6, t.getY(), t.getZ() + Math.sin(a) * 6, (float) (a * 180 / Math.PI), 0);
            s.setTarget(t);
            level.addFreshEntity(s);
            level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.NETHERRACK.defaultBlockState()), s.getX(), s.getY() + 0.3, s.getZ(), 30, 0.6, 0.3, 0.6, 0.1);
        }
        this.playSound(SoundEvents.ENDER_DRAGON_GROWL, 3.0f, 0.5f);
        com.example.animalfolklore.kfolk.Kfolk.tell(t, "nidhogg.serpents", net.minecraft.ChatFormatting.DARK_GREEN);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putBoolean("Summoned", this.summoned);
        if (this.arena != null) out.putLong("Arena", this.arena.asLong());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.summoned = in.getBooleanOr("Summoned", false);
        in.getLong("Arena").ifPresent(l -> this.arena = net.minecraft.core.BlockPos.of(l));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.ENDER_DRAGON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENDER_DRAGON_GROWL;
    }
}
