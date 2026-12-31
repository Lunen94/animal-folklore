package com.example.animalfolklore.midboss;

import com.example.animalfolklore.combat.Cue;
import com.example.animalfolklore.effect.BleedingEffect;
import com.example.animalfolklore.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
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
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 육오 (陸吾, 『산해경』 서차삼경): 곤륜산을 맡은 신. 범의 몸에 아홉 꼬리, 사람의 얼굴에 범의 발톱.
 * 하늘의 아홉 경계(九部)와 천제의 동산을 다스린다. 백호의 산신각 돌 마당을 지키는 <b>중간보스</b>.
 * <ul>
 *   <li>마당 한가운데 앉아 동쪽 문을 지킨다. 24블록 안에 들어오거나 때리면 일어나 포효한다.</li>
 *   <li><b>범의 발톱</b>: 가까우면 할퀸다 (16).</li>
 *   <li><b>덮치기</b>: 0.8초 엎드렸다 뛰어올라 덮친다 (내려앉은 자리 반경 4, 18 + 출혈).</li>
 *   <li><b>아홉 꼬리 휘두르기</b>: 꼬리를 치켜세웠다가 한 바퀴 휘두른다 (반경 7.5, 12 + 크게 밀침).</li>
 *   <li><b>아홉 경계</b>: 상대 자리와 둘레 여덟 곳(체력 절반 아래 열두 곳)에 표시가 뜨고 1.5초 뒤 쇠 칼날이 솟는다 (14 + 출혈).</li>
 *   <li><b>천제의 문지기</b>: 사람 목소리로 꾸짖는다. 14블록 안 플레이어에게 나약함 6초·구속 II 2초와 4 피해.</li>
 *   <li><b>곤륜의 포효</b> (18초): 크게 울부짖어 16블록 안 상대를 2초 굳히고(기절) 어둠을 건 뒤, 곧바로 덮치기로 이어 간다.</li>
 * </ul>
 */
public class LuwuEntity extends Monster implements MidbossLair.Bound, com.example.animalfolklore.entity.BossPart.Host {
    // ---------------------------------------------------------------- 거인 몸 (모델 모양대로 부위 판정)
    private final com.example.animalfolklore.entity.@org.jspecify.annotations.Nullable GiantBody giant = com.example.animalfolklore.entity.GiantBody.create(this, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()).getPath());

    {
        if (this.giant != null) {
            this.setId(ENTITY_COUNTER.getAndAdd(this.giant.parts.length + 1) + 1);
            this.refreshDimensions();
        }
    }

    @Override
    public boolean isMultipartEntity() {
        return this.giant != null;
    }

    @Override
    public net.neoforged.neoforge.entity.PartEntity<?> @org.jspecify.annotations.Nullable [] getParts() {
        return this.giant != null ? this.giant.parts : null;
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (this.giant != null) this.giant.setIds(id);
    }

    @Override
    public boolean hurtFromPart(ServerLevel level, com.example.animalfolklore.entity.BossPart part, net.minecraft.world.damagesource.DamageSource source, float amount) {
        return this.hurtServer(level, source, amount);
    }

    @Override
    protected net.minecraft.world.entity.EntityDimensions getDefaultDimensions(net.minecraft.world.entity.Pose pose) {
        return com.example.animalfolklore.entity.GiantBody.bodyDimensions(super.getDefaultDimensions(pose), this.getScale());
    }

    @Override
    protected net.minecraft.world.phys.AABB getAttackBoundingBox(double reach) {
        return com.example.animalfolklore.entity.GiantBody.attackBox(super.getAttackBoundingBox(reach), this.getScale(), this.getType().getWidth());
    }

    /** 몸이 커진 만큼 기술 거리를 늘리는 배수. */
    private double reach() {
        return Math.max(1.0, this.getScale() * 0.9);
    }

    public static final int SIT = 0, WAKE = 1, PROWL = 2, POUNCE_WIND = 3, POUNCE = 4, TAIL_WIND = 5, TAIL_SWEEP = 6, BOUNDARY = 7, ROAR = 8, KUNLUN = 9;
    private static final double WAKE_RANGE = 24.0, TAIL_RADIUS = 7.5, POUNCE_RADIUS = 4.0;
    // 기본 공격 22: 약패턴 = 11, 덮치기 = 큰 패턴 ×1.6, 아홉 경계 칼날 = 큰 패턴 ×1.3
    private static final float POUNCE_DAMAGE = 35.0f, TAIL_DAMAGE = 11.0f, BLADE_DAMAGE = 28.0f, ROAR_DAMAGE = 11.0f;
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(18, 6);
    /** 발악: 곤륜의 심판 — 아홉 꼬리 소용돌이 (체력 40%, 8초 전조, 반칸형). 아홉 줄 쇠 문양 사이 틈이나 2칸 위는 무사 */
    private final com.example.animalfolklore.combat.Desperation desperation = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.luwu.0", 0.4f, 8, com.example.animalfolklore.combat.Desperation.Kind.HALF, 28)
            .onTick((l, b, left, total) -> { if (left % 4 == 0) com.example.animalfolklore.combat.Desperation.drawRadial(l, this.desperationRef(), 9, 28, new net.minecraft.core.particles.DustParticleOptions(0xB0B0C0, 1.6f)); });
    {
        this.desperation.safe(com.example.animalfolklore.combat.Desperation.radialGap(this.desperation, 9, 9).or(com.example.animalfolklore.combat.Desperation.high(this.desperation, 2)));
    }

    private com.example.animalfolklore.combat.Desperation desperationRef() {
        return this.desperation;
    }
    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(LuwuEntity.class, EntityDataSerializers.INT);

    private record Blade(Vec3 pos) {}

    private final MidbossBar bossBar = new MidbossBar(this, BossEvent.BossBarColor.WHITE);
    private final List<Blade> blades = new ArrayList<>();
    private @Nullable BlockPos lair;
    private @Nullable Vec3 seat;
    private float seatYaw;
    private int stateTicks, skillCooldown = 60, roarCooldown = 200, kunlunCooldown = 160, idleTicks, aloneTicks;
    private boolean landed;

    public LuwuEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 200;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 700.0)
                .add(Attributes.ARMOR, 16.0)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 22.0)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.STEP_HEIGHT, 1.5)
                .add(Attributes.SCALE, 1.4);   // 온몸이 보이는 크기 (2026-12-24, 예전 3.5)
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, PROWL);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true) {
            @Override
            public boolean canUse() {
                return LuwuEntity.this.getState() == PROWL && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return LuwuEntity.this.getState() == PROWL && super.canContinueToUse();
            }
        });
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public int getState() {
        return this.entityData.get(DATA_STATE);
    }

    private void setState(int state) {
        this.entityData.set(DATA_STATE, state);
        this.stateTicks = 0;
    }

    private boolean phaseTwo() {
        return this.getHealth() <= this.getMaxHealth() * 0.5f;
    }

    // ------------------------------------------------------------------ 자리

    @Override
    public @Nullable BlockPos lair() {
        return this.lair;
    }

    @Override
    public void setLair(@Nullable BlockPos lair) {
        this.lair = lair;
    }

    @Override
    public void setSeat(Vec3 seat, float yaw) {
        this.seat = seat;
        this.seatYaw = yaw;
        this.setState(SIT);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return this.lair == null && super.removeWhenFarAway(distance);
    }

    // ------------------------------------------------------------------ 행동

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.giant != null) this.giant.tick();
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.tickBlades(level);
        LivingEntity target = this.getTarget();
        boolean fighting = target != null && target.isAlive() && this.distanceToSqr(target) < 40 * 40 * this.reach() * this.reach()
                && !(target instanceof Player p && (p.isCreative() || p.isSpectator()));
        this.bossBar.tick(level, this, fighting && this.getState() != SIT);
        if (this.lair != null) {
            boolean anyone = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 64.0,
                    e -> e instanceof Player p && !p.isCreative() && !p.isSpectator()) != null;
            this.aloneTicks = anyone ? 0 : this.aloneTicks + 1;
            if (this.aloneTicks > MidbossLair.ALONE_LIMIT) {
                this.bossBar.clear();
                this.discard();
                return;
            }
        }
        this.stateTicks++;
        if (this.skillCooldown > 0) this.skillCooldown--;
        if (this.roarCooldown > 0) this.roarCooldown--;
        if (this.kunlunCooldown > 0) this.kunlunCooldown--;

        if (this.getState() == SIT) {
            this.getNavigation().stop();
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.0, 1.0, 0.0));
            this.setYRot(this.seatYaw);
            this.setYBodyRot(this.seatYaw);
            if (fighting && this.distanceTo(target) < WAKE_RANGE) this.wake();
            return;
        }
        if (!fighting) {
            if (this.getState() != PROWL) this.setState(PROWL);
            this.idleTicks++;
            if (this.seat != null && this.idleTicks > 100) {
                if (this.position().distanceTo(this.seat) < 1.5) {
                    this.snapTo(this.seat.x, this.seat.y, this.seat.z, this.seatYaw, 0.0f);
                    this.heal(this.getMaxHealth() * 0.25f);
                    this.setState(SIT);
                } else if (this.tickCount % 20 == 0) {
                    this.getNavigation().moveTo(this.seat.x, this.seat.y, this.seat.z, 0.9);
                }
            }
            return;
        }
        this.idleTicks = 0;
        if (this.desperation.tick(level, this)) {
            if (this.getState() != PROWL) this.setState(PROWL);
            return;
        }
        switch (this.getState()) {
            case WAKE -> {
                this.getNavigation().stop();
                this.getLookControl().setLookAt(target, 30.0f, 30.0f);
                if (this.stateTicks == 12) {
                    this.playSound(ModSounds.WHITE_TIGER_ROAR.get(), 3.0f, 0.8f);
                    level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY(0.8), this.getZ(), 30, 1.5, 0.5, 1.5, 0.05);
                }
                if (this.stateTicks >= 40) this.setState(PROWL);
            }
            case PROWL -> this.pickSkill(level, target);
            case POUNCE_WIND -> {
                this.getNavigation().stop();
                this.getLookControl().setLookAt(target, 60.0f, 60.0f);
                if (this.stateTicks == 1) {
                    Cue.circle(level, target, POUNCE_RADIUS + this.getBbWidth() * 0.5, 15, Cue.METAL);
                    Cue.warn(level, this, true);
                }
                if (this.stateTicks >= 16) {
                    Cue.circle(level, this, target.position(), POUNCE_RADIUS + this.getBbWidth() * 0.5, 15, Cue.DANGER);
                    Vec3 to = target.position().subtract(this.position());
                    double flat = Math.sqrt(to.x * to.x + to.z * to.z);
                    double v = Math.min(1.3, flat / 13.0);
                    this.setDeltaMovement(to.x / Math.max(1.0e-3, flat) * v, 0.65, to.z / Math.max(1.0e-3, flat) * v);
                    this.hurtMarked = true;
                    this.landed = false;
                    this.playSound(ModSounds.WHITE_TIGER_SNARL.get(), 2.0f, 0.9f);
                    this.setState(POUNCE);
                }
            }
            case POUNCE -> {
                if (!this.landed && this.stateTicks > 4 && (this.onGround() || this.stateTicks > 40)) {
                    this.landed = true;
                    this.pounceLand(level);
                }
                if (this.landed && this.stateTicks > 6) this.endSkill(80);
            }
            case TAIL_WIND -> {
                this.getNavigation().stop();
                if (this.stateTicks == 1) Cue.circle(level, this, TAIL_RADIUS, 17, Cue.METAL);
                if (this.stateTicks >= 14) {
                    this.setState(TAIL_SWEEP);
                    this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.5f, 0.5f);
                }
            }
            case TAIL_SWEEP -> {
                this.getNavigation().stop();
                if (this.stateTicks == 3) this.tailSweep(level);
                if (this.stateTicks >= 10) this.endSkill(70);
            }
            case BOUNDARY -> {
                this.getNavigation().stop();
                this.getLookControl().setLookAt(target, 30.0f, 30.0f);
                if (this.stateTicks == 1) this.markBoundary(level, target);
                if (this.stateTicks >= 36) this.endSkill(90);
            }
            case ROAR -> {
                this.getNavigation().stop();
                if (this.stateTicks == 1) Cue.circle(level, this, 14.0 * this.reach(), 17, Cue.METAL);
                if (this.stateTicks == 18) this.roar(level);
                if (this.stateTicks >= 32) this.endSkill(50);
            }
            case KUNLUN -> {
                this.getNavigation().stop();
                this.getLookControl().setLookAt(target, 30.0f, 30.0f);
                if (this.stateTicks == 1) {
                    Cue.circle(level, this, 16.0 * this.reach(), 21, Cue.DANGER);
                    Cue.warn(level, this, true);
                }
                if (this.stateTicks == 22) this.kunlunRoar(level);
                if (this.stateTicks >= 52) this.setState(POUNCE_WIND);   // 굳은 상대가 풀려난 뒤에 덮친다: 보고 피할 수 있게 (2026-12-30)
            }
            default -> this.setState(PROWL);
        }
    }

    /** 곤륜의 포효: 16블록 안 상대 1.5초 기절 + 어둠 4초. */
    private void kunlunRoar(ServerLevel level) {
        this.playSound(ModSounds.WHITE_TIGER_ROAR.get(), 4.0f, 0.6f);
        for (int i = 0; i < 16; i++) {
            double a = i / 16.0 * Math.PI * 2.0;
            for (double r = 5; r <= 15; r += 5) {
                level.sendParticles(ParticleTypes.SONIC_BOOM, this.getX() + Math.cos(a) * r, this.getY(0.6), this.getZ() + Math.sin(a) * r, 1, 0, 0, 0, 0);
            }
        }
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(16.0 * this.reach()), p -> !p.isCreative() && !p.isSpectator() && p.distanceTo(this) < 16.0 * this.reach())) {
            p.addEffect(new MobEffectInstance(com.example.animalfolklore.registry.ModEffects.STUN, 30, 0), this);
            p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0), this);
        }
    }

    private void wake() {
        this.setState(WAKE);
        this.skillCooldown = 40;
    }

    private void pickSkill(ServerLevel level, LivingEntity target) {
        if (this.skillCooldown > 0) return;
        double d = this.distanceTo(target);
        boolean see = this.hasLineOfSight(target);
        boolean big = this.bigGate.ready(this.tickCount);
        if (big && this.kunlunCooldown <= 0 && see && d < 16.0 && d > 4.0) {   // 곤륜의 포효 → 덮치기 (큰 패턴)
            this.kunlunCooldown = this.phaseTwo() ? 260 : 360;
            this.bigGate.bigUsed(this.tickCount);
            this.setState(KUNLUN);
        } else if (big && see && d < 24.0 && this.random.nextFloat() < 0.4f) {   // 아홉 경계 칼날 (큰 패턴)
            this.bigGate.bigUsed(this.tickCount);
            this.setState(BOUNDARY);
        } else if (big && see && d > 6.0 && d < 18.0) {   // 덮치기 (큰 패턴)
            this.bigGate.bigUsed(this.tickCount);
            this.setState(POUNCE_WIND);
        } else if (this.roarCooldown <= 0 && d < 14.0) {   // 천제의 문지기 (약패턴)
            this.roarCooldown = this.phaseTwo() ? 160 : 240;
            this.bigGate.weakUsed();
            this.setState(ROAR);
        } else if (d < TAIL_RADIUS - 1.0) {   // 아홉 꼬리 휘두르기 (약패턴)
            this.bigGate.weakUsed();
            this.setState(TAIL_WIND);
            this.playSound(ModSounds.WHITE_TIGER_GROWL.get(), 2.0f, 0.8f);
        } else {
            this.skillCooldown = 20;   // 걸어서 다가간다
        }
    }

    private void endSkill(int cooldown) {
        this.setState(PROWL);
        this.skillCooldown = (int) (cooldown * (this.phaseTwo() ? 0.6f : 1.0f)) + this.random.nextInt(20);
    }

    private void pounceLand(ServerLevel level) {
        Cue.impact(level, this, this.position(), POUNCE_RADIUS + this.getBbWidth() * 0.5, 1.5f, Cue.METAL);
        this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.5f, 1.2f);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()), this.getX(), this.getY() + 0.2, this.getZ(),
                40, 2.0, 0.1, 2.0, 0.2);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(POUNCE_RADIUS, 2.0, POUNCE_RADIUS),
                e -> e != this && e.isAlive() && !(e instanceof LuwuEntity))) {
            if (e.distanceTo(this) > POUNCE_RADIUS + this.getBbWidth() * 0.5) continue;
            if (e.hurtServer(level, this.damageSources().mobAttack(this), POUNCE_DAMAGE)) {
                BleedingEffect.apply(e, 80, this);
            }
        }
    }

    private void tailSweep(ServerLevel level) {
        for (int i = 0; i < 36; i++) {
            double a = i / 36.0 * Math.PI * 2.0;
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX() + Math.cos(a) * TAIL_RADIUS * 0.7, this.getY(0.4), this.getZ() + Math.sin(a) * TAIL_RADIUS * 0.7, 1, 0, 0, 0, 0);
        }
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(TAIL_RADIUS, 2.5, TAIL_RADIUS),
                e -> e != this && e.isAlive() && !(e instanceof LuwuEntity))) {
            double d = Math.hypot(e.getX() - this.getX(), e.getZ() - this.getZ());
            if (d > TAIL_RADIUS) continue;
            if (e.hurtServer(level, this.damageSources().mobAttack(this), TAIL_DAMAGE)) {
                Vec3 push = new Vec3(e.getX() - this.getX(), 0, e.getZ() - this.getZ()).normalize();
                e.push(push.x * 1.6, 0.45, push.z * 1.6);
                e.hurtMarked = true;
            }
        }
    }

    /** 아홉 경계: 상대 자리와 둘레에 표시를 남긴다. 1.5초 뒤 쇠 칼날이 솟는다. */
    private void markBoundary(ServerLevel level, LivingEntity target) {
        this.playSound(SoundEvents.EVOKER_PREPARE_ATTACK, 2.0f, 0.6f);
        this.blades.clear();
        int n = this.phaseTwo() ? 12 : 8;
        this.blades.add(new Blade(target.position()));
        for (int i = 0; i < n; i++) {
            double a = (i + this.random.nextDouble() * 0.5) / n * Math.PI * 2.0;
            double r = 2.5 + this.random.nextDouble() * 3.5;
            Vec3 p = target.position().add(Math.cos(a) * r, 0, Math.sin(a) * r);
            BlockPos ground = BlockPos.containing(p);
            for (int k = 0; k < 4 && level.getBlockState(ground.below()).isAir(); k++) ground = ground.below();
            this.blades.add(new Blade(new Vec3(p.x, ground.getY(), p.z)));
        }
        this.bladeTicks = 30;
        for (Blade b : this.blades) Cue.circle(level, this, b.pos, 1.7, 30, Cue.METAL);
    }

    private int bladeTicks;

    private void tickBlades(ServerLevel level) {
        if (this.blades.isEmpty()) return;
        this.bladeTicks--;
        if (this.bladeTicks > 0) {
            if (this.bladeTicks % 4 == 0) {
                for (Blade b : this.blades) {
                    level.sendParticles(ParticleTypes.ENCHANT, b.pos.x, b.pos.y + 0.3, b.pos.z, 8, 0.5, 0.1, 0.5, 0.2);
                    level.sendParticles(ParticleTypes.CRIT, b.pos.x, b.pos.y + 0.1, b.pos.z, 3, 0.6, 0.0, 0.6, 0.0);
                }
            }
            return;
        }
        this.playSound(SoundEvents.ANVIL_LAND, 1.5f, 0.6f);
        for (Blade b : this.blades) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.IRON_BLOCK.defaultBlockState()), b.pos.x, b.pos.y + 1.0, b.pos.z,
                    20, 0.3, 0.8, 0.3, 0.1);
            level.sendParticles(ParticleTypes.CRIT, b.pos.x, b.pos.y + 1.2, b.pos.z, 10, 0.2, 0.9, 0.2, 0.2);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(b.pos, b.pos).inflate(1.6, 2.0, 1.6),
                    e -> e != this && e.isAlive() && !(e instanceof LuwuEntity))) {
                if (e.hurtServer(level, com.example.animalfolklore.combat.BossElement.METAL.by(level, this), BLADE_DAMAGE)) {
                    BleedingEffect.apply(e, 80, this);
                    e.push(0, 0.5, 0);
                    e.hurtMarked = true;
                }
            }
        }
        this.blades.clear();
    }

    /** 천제의 문지기: 사람 목소리로 꾸짖는다. */
    private void roar(ServerLevel level) {
        this.playSound(ModSounds.WHITE_TIGER_ROAR.get(), 3.0f, 0.6f);
        this.playSound(SoundEvents.EVOKER_CAST_SPELL, 2.0f, 0.5f);
        level.sendParticles(ParticleTypes.SONIC_BOOM, this.getX(), this.getY(0.7), this.getZ(), 1, 0, 0, 0, 0);
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(14.0 * this.reach()),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && p.distanceTo(this) < 14.0 * this.reach())) {
            p.hurtServer(level, this.damageSources().mobAttack(this), ROAR_DAMAGE);
            p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0), this);
            p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1), this);
            if (p instanceof ServerPlayer sp) {
                sp.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.animalfolklore.luwu.roar"), true);
            }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.getState() == SIT && source.getEntity() instanceof LivingEntity) {
            this.wake();
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    // ------------------------------------------------------------------ 저장 · 죽음

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (this.lair != null) output.putLong("Lair", this.lair.asLong());
        if (this.seat != null) {
            output.putBoolean("HasSeat", true);
            output.putDouble("SeatX", this.seat.x);
            output.putDouble("SeatY", this.seat.y);
            output.putDouble("SeatZ", this.seat.z);
            output.putFloat("SeatYaw", this.seatYaw);
        }
        output.putBoolean("Sitting", this.getState() == SIT);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.getLong("Lair").ifPresent(l -> this.lair = BlockPos.of(l));
        if (input.getBooleanOr("HasSeat", false)) {
            this.seat = new Vec3(input.getDoubleOr("SeatX", 0), input.getDoubleOr("SeatY", 0), input.getDoubleOr("SeatZ", 0));
            this.seatYaw = input.getFloatOr("SeatYaw", 0.0f);
        }
        if (input.getBooleanOr("Sitting", false)) this.entityData.set(DATA_STATE, SIT);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        this.bossBar.clear();
        if (this.level() instanceof ServerLevel level) MidbossLair.report(level, this.lair);
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        this.bossBar.clear();
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.remove(player);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.getState() == SIT ? null : ModSounds.WHITE_TIGER_GROWL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.WHITE_TIGER_SNARL.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.WHITE_TIGER_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.8f;
    }
}
