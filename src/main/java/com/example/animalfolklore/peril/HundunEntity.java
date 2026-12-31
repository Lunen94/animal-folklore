package com.example.animalfolklore.peril;

import com.example.animalfolklore.combat.Cue;
import com.example.animalfolklore.registry.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 혼돈 (渾沌, 사흉) — 『산해경』의 제강(帝江): 불처럼 붉은 누런 자루 같은 몸에 다리 여섯·날개 넷, <b>얼굴이 없다</b>. 노래와 춤을 안다.
 * 『장자』에서 친구들이 혼돈에게 하루에 한 구멍씩 일곱 구멍을 뚫어 주자 이레 만에 죽었다. 독립 중간보스.
 * <ul>
 *   <li>늪·맹그로브 늪에 마인크래프트 하루 한 번쯤 나타난다. 체력 520, 방어 14(강도 8), 넉백 면역.</li>
 *   <li><b>얼굴이 없다</b>: 실명·어둠·눈가림이 듣지 않는다.</li>
 *   <li><b>뒤죽박죽 춤</b> (12초마다): 노래하며 춤추면, 12블록 안 사람들이 <b>둘레 6블록 아무 데로나 뒤섞이고</b> 멀미 6초.</li>
 *   <li><b>덮치기</b> (6초마다, 4~14블록): 크게 뛰어올라 내려앉으며 둘레 3블록 피해 14. 들이받기 12.</li>
 *   <li><b>일곱 구멍</b>: 투사체(화살·총탄·삼지창…)에 맞을 때마다 구멍이 하나씩 뚫린다(1초에 하나, 최대 7). 구멍마다 받는 피해 +15%,
 *       <b>일곱 구멍이 다 뚫리면</b> 받는 피해가 두 배가 되고 1초마다 체력이 1%씩 새어 나간다.</li>
 *   <li><b>꼬리 물고 맴돌기</b> (10초마다, 8블록 안): 3초 동안 제자리에서 빙빙 돌며 둘레 5블록을 빨아들이고(0.5초마다 4), 끝에 사방으로 튕겨 낸다.</li>
 *   <li><b>하늘 보고 웃기</b> (15초마다): 16블록 안 사람들에게 멀미와 무작위 해로운 효과 하나(6초).</li>
 *   <li><b>냄새로 쫓는다</b>: 눈·귀가 없어 냄새로 찾는다 — 투명·웅크리기로 숨을 수 없다 (24블록).</li>
 *   <li><b>덕망 있는 자를 미워한다</b>: 마을의 영웅 효과가 있는 상대에게 주는 피해 1.5배.</li>
 * </ul>
 */
public class HundunEntity extends PerilBoss {
    private static final EntityDataAccessor<Integer> DATA_HOLES = SynchedEntityData.defineId(HundunEntity.class, EntityDataSerializers.INT);
    private int danceCooldown = 120;
    // 기본 공격 15: 약패턴 = 7.5, 덮쳐 내려찍기 = 큰 패턴 ×1.4
    private static final float WEAK = 7.5f, SLAM = 21.0f;
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(18, 5);
    private int despHits;
    /** 발악: 일곱 구멍 — 숨 막히는 혼돈 (체력 35%, 7초, 전멸형). 전조 동안 일곱 번 때려 구멍을 막으면 취소 */
    private final com.example.animalfolklore.combat.Desperation desperation = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.hundun.0", 0.35f, 7, com.example.animalfolklore.combat.Desperation.Kind.WIPE, 24)
            .onStart((l, b, left, total) -> this.despHits = 0)
            .onTick((l, b, left, total) -> {
                if (left % 20 == 0) {
                    l.sendParticles(ParticleTypes.SQUID_INK, b.getX(), b.getY() + 1.4, b.getZ(), 30, 1.0, 0.8, 1.0, 0.05);
                    for (Player p : l.getEntitiesOfClass(Player.class, b.getBoundingBox().inflate(24))) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS, 25, 0), b);
                }
                for (Player p : l.getEntitiesOfClass(Player.class, b.getBoundingBox().inflate(24))) {
                    Vec3 pull = b.position().subtract(p.position()).multiply(1, 0, 1);
                    if (pull.lengthSqr() > 4) p.setDeltaMovement(p.getDeltaMovement().add(pull.normalize().scale(0.03)));
                    p.hurtMarked = true;
                }
            });
    private int pounceCooldown = 80;
    private int spinCooldown = 160, spinTicks, laughCooldown = 240;
    private long lastHole;

    public HundunEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossEvent.BossBarColor.YELLOW);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 800.0)
                .add(Attributes.ARMOR, 12.0)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.ATTACK_DAMAGE, 15.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 1.5)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.SCALE, 3.7);   // 온몸이 보이는 크기 (2026-12-24, 예전 6.5)
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_HOLES, 0);
    }

    public int holes() {
        return this.entityData.get(DATA_HOLES);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** 얼굴이 없어 보지 못하는 효과는 듣지 않는다. */
    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (effect.is(MobEffects.BLINDNESS) || effect.is(MobEffects.DARKNESS) || effect.is(ModEffects.BLINDFOLD)) return false;
        return super.canBeAffected(effect);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.isSealed()) return;   // 사슬에 묶인 동안엔 기술을 못 쓴다
        int holes = this.holes();
        if (holes < 7 && this.getTarget() != null && this.desperation.tick(level, this)) return;
        if (holes >= 7 && this.tickCount % 20 == 0) {
            this.hurtServer(level, this.damageSources().magic(), this.getMaxHealth() * 0.01f);
            level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 1.4, this.getZ(), 10, 0.8, 0.6, 0.8, 0.02);
        }
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive()) {
            // 냄새로 찾는다: 투명하거나 웅크려도 24블록 안이면 안다
            Player near = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 24.0, e -> e instanceof Player p && !p.isCreative() && !p.isSpectator());
            if (near != null) this.setTarget(near);
            return;
        }
        if (Cue.busy(this)) return;   // 덮치려고 웅크린 중
        double d = this.distanceToSqr(t);
        if (this.spinTicks > 0) {
            this.spin(level);
            return;
        }
        if (--this.spinCooldown <= 0 && d < 8 * 8 * this.reach() * this.reach()) {
            this.spinCooldown = 200;
            this.spinTicks = 60;
            Cue.pool(level, this, 5.0 * this.reach() + this.getBbWidth() * 0.5, 60, Cue.DARK);
            this.bigGate.weakUsed();
            this.getNavigation().stop();
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 2.0f, 0.4f);
            return;
        }
        if (--this.laughCooldown <= 0 && d < 16 * 16 * this.reach() * this.reach()) {
            this.laughCooldown = 300;
            this.laugh(level);
            this.bigGate.weakUsed();
        }
        if (--this.danceCooldown <= 0 && d < 12 * 12 * this.reach() * this.reach()) {
            this.danceCooldown = 240;
            this.dance(level);
            this.bigGate.weakUsed();
        }
        if (--this.pounceCooldown <= 0 && this.bigGate.ready(this.tickCount) && this.onGround() && d > 4 * 4 * this.reach() * this.reach() && d < 14 * 14 * this.reach() * this.reach()) {
            this.pounceCooldown = 120;
            this.bigGate.bigUsed(this.tickCount);
            Vec3 to = t.position().subtract(this.position());
            Vec3 h = new Vec3(to.x, 0, to.z).normalize().scale(Math.min(1.5, Math.sqrt(d) * 0.11));
            Cue.circle(level, this, t.position(), 3.0 * this.reach() + this.getBbWidth() * 0.5, 36, Cue.DANGER);
            Cue.warn(level, this, true);
            Cue.after(level, this, 18, true, () -> {
                this.setDeltaMovement(h.x, 0.9, h.z);
                this.hurtMarked = true;
                this.setOnGround(false);
                this.slamPending = true;
            });
            return;
        }
        if (this.slamPending && this.onGround() && this.getDeltaMovement().y <= 0.0 && this.tickCount % 2 == 0) {
            this.slamPending = false;
            Cue.impact(level, this, this.position(), 3.0 * this.reach() + this.getBbWidth() * 0.5, 1.8f, Cue.EARTH);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.2f, 0.6f);
            level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.3, this.getZ(), 4, 1.5, 0.2, 1.5, 0.0);
            var four = new com.example.animalfolklore.combat.BossElement[]{com.example.animalfolklore.combat.BossElement.FIRE, com.example.animalfolklore.combat.BossElement.WATER, com.example.animalfolklore.combat.BossElement.WIND, com.example.animalfolklore.combat.BossElement.METAL};
            var chaos = four[this.random.nextInt(4)];   // 형체 없는 혼돈: 내려찍을 때마다 다른 속성
            level.sendParticles(chaos == com.example.animalfolklore.combat.BossElement.FIRE ? ParticleTypes.FLAME : chaos == com.example.animalfolklore.combat.BossElement.WATER ? ParticleTypes.SPLASH : chaos == com.example.animalfolklore.combat.BossElement.WIND ? ParticleTypes.CLOUD : ParticleTypes.CRIT, this.getX(), this.getY() + 0.5, this.getZ(), 60, 2.5, 0.3, 2.5, 0.1);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.0 * this.reach(), 1.0 * this.reach(), 3.0 * this.reach()), e -> e != this)) {
                com.example.animalfolklore.combat.BossElement.both(level, e, this.damageSources().mobAttack(this), SLAM, chaos.by(level, this), 8.0f);
            }
        }
    }

    private boolean slamPending;

    /** 꼬리 물고 맴돌기: 3초 빨아들이고(0.5초마다 4) 끝에 튕겨 낸다. */
    private void spin(ServerLevel level) {
        this.spinTicks--;
        this.getNavigation().stop();
        this.setDeltaMovement(this.getDeltaMovement().multiply(0, 1, 0));
        this.setYRot(this.getYRot() + 36.0f);
        this.yBodyRot = this.getYRot();
        if (this.spinTicks % 3 == 0) level.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX(), this.getY() + 1, this.getZ(), 3, 2.5, 0.3, 2.5, 0.0);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(5.0 * this.reach(), 2.0 * this.reach(), 5.0 * this.reach()), e -> e != this && e.isAlive())) {
            if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            Vec3 pull = this.position().subtract(e.position()).multiply(1, 0, 1);
            if (this.spinTicks > 0) {
                if (pull.lengthSqr() > 0.5) e.setDeltaMovement(e.getDeltaMovement().add(pull.normalize().scale(0.08)));
                if (this.spinTicks % 10 == 0) e.hurtServer(level, this.damageSources().mobAttack(this), WEAK);
            } else {
                Vec3 out = pull.lengthSqr() > 1.0e-4 ? pull.normalize().scale(-1.6) : new Vec3(1.6, 0, 0);
                e.setDeltaMovement(out.x, 0.6, out.z);
            }
            e.hurtMarked = true;
        }
        if (this.spinTicks == 0) level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 2.0f, 0.5f);
    }

    /** 하늘 보고 웃기: 16블록 안 사람들에게 멀미 + 무작위 해로운 효과. */
    private void laugh(ServerLevel level) {
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WITCH_AMBIENT, SoundSource.HOSTILE, 3.0f, 0.5f);
        level.sendParticles(ParticleTypes.ANGRY_VILLAGER, this.getX(), this.getY() + 2.8, this.getZ(), 8, 1.0, 0.4, 1.0, 0.0);
        var bad = java.util.List.of(MobEffects.WEAKNESS, MobEffects.SLOWNESS, MobEffects.MINING_FATIGUE, MobEffects.HUNGER, MobEffects.POISON);
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(16 * this.reach()), pl -> pl.isAlive() && !pl.isSpectator() && !pl.isCreative())) {
            p.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 120, 0), this);
            p.addEffect(new MobEffectInstance(bad.get(this.random.nextInt(bad.size())), 120, 0), this);
            if (p instanceof ServerPlayer sp) sp.displayClientMessage(Component.translatable("message.animalfolklore.hundun.laugh").withStyle(ChatFormatting.YELLOW), true);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, net.minecraft.world.entity.Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l && l.hasEffect(MobEffects.HERO_OF_THE_VILLAGE)) {
            l.hurtServer(level, this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5f);   // 덕망 있는 자를 미워한다
        }
        return hit;
    }

    /** 노래하며 춤추면 둘레 사람들이 아무 데로나 뒤섞인다. */
    private void dance(ServerLevel level) {
        level.playSound(null, this.getX(), this.getY(), this.getZ(), PerilRegistry.HUNDUN_SONG.get(), SoundSource.HOSTILE, 3.0f, 1.0f);
        level.sendParticles(ParticleTypes.NOTE, this.getX(), this.getY() + 2.6, this.getZ(), 12, 1.2, 0.5, 1.2, 1.0);
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(12 * this.reach()), pl -> pl.isAlive() && !pl.isSpectator() && !pl.isCreative())) {
            for (int tries = 0; tries < 10; tries++) {
                double a = this.random.nextDouble() * Math.PI * 2, r = 2 + this.random.nextDouble() * 4;
                BlockPos at = BlockPos.containing(this.getX() + Math.cos(a) * r, this.getY() + 2, this.getZ() + Math.sin(a) * r);
                for (int dy = 0; dy > -5; dy--) {
                    BlockPos q = at.above(dy);
                    if (level.getBlockState(q.below()).isFaceSturdy(level, q.below(), net.minecraft.core.Direction.UP)
                            && level.noCollision(p, p.getDimensions(p.getPose()).makeBoundingBox(Vec3.atBottomCenterOf(q)))) {
                        level.sendParticles(ParticleTypes.PORTAL, p.getX(), p.getY() + 1, p.getZ(), 20, 0.3, 0.6, 0.3, 0.2);
                        p.teleportTo(q.getX() + 0.5, q.getY(), q.getZ() + 0.5);
                        tries = 99;
                        break;
                    }
                }
            }
            p.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 120, 0), this);
            if (p instanceof ServerPlayer sp) sp.displayClientMessage(Component.translatable("message.animalfolklore.hundun.dance").withStyle(ChatFormatting.YELLOW), true);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        int holes = this.holes();
        boolean projectile = source.getDirectEntity() != null && source.getDirectEntity() != source.getEntity();
        amount *= 1.0f + 0.15f * holes;
        if (holes >= 7) amount *= 2.0f;
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.desperation.active() && source.getEntity() instanceof Player && ++this.despHits >= 7) this.desperation.cancel(level, this);   // 일곱 구멍을 막았다
        if (hurt && projectile && holes < 7 && level.getGameTime() - this.lastHole >= 20) {
            this.lastHole = level.getGameTime();
            this.entityData.set(DATA_HOLES, holes + 1);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 1.5f, 0.6f);
            if (source.getEntity() instanceof ServerPlayer p) {
                p.displayClientMessage(Component.translatable(holes + 1 >= 7 ? "message.animalfolklore.hundun.seven" : "message.animalfolklore.hundun.hole", holes + 1)
                        .withStyle(holes + 1 >= 7 ? ChatFormatting.GOLD : ChatFormatting.YELLOW), true);
            }
        }
        return hurt;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Holes", this.holes());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(DATA_HOLES, input.getIntOr("Holes", 0));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return PerilRegistry.HUNDUN_SONG.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SLIME_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SLIME_DEATH;
    }

    /** 몸은 줄었지만 기술 범위는 덜 줄인다. */
    @Override
    protected double reachFactor() {
        return 0.9;
    }
}
