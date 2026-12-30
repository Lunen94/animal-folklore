package com.example.animalfolklore.norse;

import com.example.animalfolklore.combat.Cue;
import net.minecraft.world.entity.EntitySpawnReason;

import net.minecraft.world.entity.Pose;

import net.minecraft.world.entity.EntityDimensions;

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
import com.example.animalfolklore.effect.BleedingEffect;
import com.example.animalfolklore.kelite.EliteVisual;
import net.minecraft.world.BossEvent;

/**
 * 로키 (북유럽) — 모습을 바꾸는 꾀많은 신. 라그나로크에 나글파르를 이끌고 온다. 사방신급, 체력 1400 · 방어 16 · 공격 20.
 * 헬과 펜리르를 쓰러뜨려 얻은 재료로 만든 "로키의 결박"을 나글파르 키 곁에서 쓰면 불러낸다.
 * 15초마다 모습을 바꾼다: 사람 모습(속임수) → 짐승 넷 가운데 하나 → 사람 모습 → …
 * <ul>
 *   <li><b>사람 (속임수)</b>: 3초마다 등 뒤로 순간이동해 잠깐 투명해지고 눈가림을 걸거나, 불줄기(10 + 불)를 쏜다.</li>
 *   <li><b>암말</b>: 바위 나르는 수말 스바딜파리를 부른다(한 번에 하나). 스바딜파리가 곁(32블록)에 살아 있는 동안 홀려서 받는 피해 절반.</li>
 *   <li><b>매</b>: 하늘을 빠르게 날며 2초마다 내리꽂아 할퀸다(14).</li>
 *   <li><b>물개</b>: 1초마다 둘레 5블록에 물 피해 4, 두꺼운 지방으로 물(익사·얼음)·불 피해 60% 덜 받는다.</li>
 *   <li><b>파리</b>: 몸이 아주 작아져 맞히기 어렵다. 대신 한 번이라도 맞으면 최대 체력의 1/5이 깎이고 사람 모습으로 돌아온다.</li>
 * </ul>
 * 드롭: 로키의 변신 가면.
 */
public class LokiEntity extends NorseBoss implements EliteVisual {
    private static final EntityDataAccessor<Integer> DATA_FORM = SynchedEntityData.defineId(LokiEntity.class, EntityDataSerializers.INT);
    public static final int HUMAN = 0, MARE = 1, HAWK = 2, SEAL = 3, FLY = 4;
    private int shift = 300, act = 60, lastBeast = -1;
    // 기본 공격 30: 약패턴 = 15, 매 내리꽂기 = 큰 패턴 ×1.4 (문이 열렸을 때)
    private static final float WEAK = 15.0f;
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(15, 5);
    private final java.util.List<Vec3> decoys = new java.util.ArrayList<>();
    private Vec3 ember = Vec3.ZERO;
    /** 발악 1: 거짓말의 분신 — 사방의 로키 (체력 50%, 6초, 반칸형). 다섯 그림자 중 진짜 로키를 때리면 취소 */
    private final com.example.animalfolklore.combat.Desperation desp0 = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.loki.0", 0.5f, 6, com.example.animalfolklore.combat.Desperation.Kind.HALF, 32)
            .onStart((l, b, left, total) -> {
                this.decoys.clear();
                for (int i = 0; i < 4; i++) {
                    double a = i * Math.PI / 2 + 0.6, r = 6 + this.random.nextDouble() * 4;
                    this.decoys.add(this.position().add(Math.cos(a) * r, 0, Math.sin(a) * r));
                }
                this.setForm(l, HUMAN);
                this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 130, 0, false, false));
            })
            .onTick((l, b, left, total) -> {
                if (left % 2 != 0) return;
                for (Vec3 d : this.decoys) l.sendParticles(ParticleTypes.WITCH, d.x, d.y + 1.0, d.z, 6, 0.25, 0.6, 0.25, 0);
                l.sendParticles(ParticleTypes.WITCH, b.getX(), b.getY() + 1.0, b.getZ(), 6, 0.25, 0.6, 0.25, 0);
            })
            .onEnd((l, b, left, total) -> this.removeEffect(MobEffects.INVISIBILITY));
    /** 발악 2: 라그나로크의 불씨 (체력 20%, 9초, 전멸형). 하늘의 불씨를 화살·투사체로 맞히면 취소 */
    private final com.example.animalfolklore.combat.Desperation desp1 = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.loki.1", 0.2f, 9, com.example.animalfolklore.combat.Desperation.Kind.WIPE, 40)
            .onStart((l, b, left, total) -> {
                this.ember = this.position().add(0, 12, 0);
                this.setForm(l, HUMAN);
            })
            .onTick((l, b, left, total) -> {
                this.ember = this.ember.add(0, -10.0 / total, 0);
                l.sendParticles(ParticleTypes.FLAME, this.ember.x, this.ember.y, this.ember.z, 6, 0.3, 0.3, 0.3, 0.01);
                l.sendParticles(ParticleTypes.LAVA, this.ember.x, this.ember.y, this.ember.z, 1, 0.2, 0.2, 0.2, 0);
                if (!l.getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class, new net.minecraft.world.phys.AABB(this.ember, this.ember).inflate(1.5), pr -> pr.getOwner() instanceof net.minecraft.world.entity.player.Player).isEmpty()) {
                    l.sendParticles(ParticleTypes.EXPLOSION, this.ember.x, this.ember.y, this.ember.z, 1, 0, 0, 0, 0);
                    this.desp1.cancel(l, this);
                }
            })
            .onEnd((l, b, left, total) -> l.sendParticles(ParticleTypes.FLAME, b.getX(), b.getY() + 1, b.getZ(), 400, 20, 2, 20, 0.1));
    private boolean flameNext;

    public LokiEntity(EntityType<? extends LokiEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.GREEN);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(1500, 16, 30, 0.3).add(Attributes.ARMOR_TOUGHNESS, 8.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FORM, HUMAN);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_FORM.equals(key)) this.refreshDimensions();
    }

    @Override
    public int visualForm() {
        return this.entityData.get(DATA_FORM);
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return this.visualForm() == FLY ? EntityDimensions.scalable(0.3f, 0.3f) : super.getDefaultDimensions(pose);
    }

    private void setForm(ServerLevel level, int form) {
        this.entityData.set(DATA_FORM, form);
        this.setNoGravity(form == HAWK || form == FLY);
        this.refreshDimensions();
        level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.0, this.getZ(), 30, 0.5, 1.0, 0.5, 0.05);
        this.playSound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 2.0f, 0.8f);
        this.act = 40;
        if (form == MARE) this.callSvadilfari(level);
    }

    private boolean svadilfariNear(ServerLevel level) {
        return !level.getEntitiesOfClass(SvadilfariEntity.class, this.getBoundingBox().inflate(32.0), Entity::isAlive).isEmpty();
    }

    private void callSvadilfari(ServerLevel level) {
        if (this.svadilfariNear(level)) return;
        SvadilfariEntity h = NorseRegistry.SVADILFARI.get().create(level, EntitySpawnReason.MOB_SUMMONED);
        if (h == null) return;
        h.snapTo(this.getX() + 2, this.getY(), this.getZ() + 2, this.getYRot(), 0);
        h.setTarget(this.getTarget());
        level.addFreshEntity(h);
        level.sendParticles(ParticleTypes.CLOUD, h.getX(), h.getY() + 1, h.getZ(), 30, 0.8, 0.8, 0.8, 0.05);
        h.playSound(SoundEvents.HORSE_ANGRY, 2.0f, 0.8f);
        if (this.getTarget() instanceof Player p) Kfolk.tell(p, "loki.mare", net.minecraft.ChatFormatting.LIGHT_PURPLE);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        LivingEntity t = this.getTarget();
        if (t == null) {
            if (this.visualForm() != HUMAN) this.setForm(level, HUMAN);
            return;
        }
        if (--this.shift <= 0) {
            this.shift = 300;
            if (this.visualForm() == HUMAN) {
                int f;
                do f = 1 + this.random.nextInt(4); while (f == this.lastBeast);
                this.lastBeast = f;
                this.setForm(level, f);
            } else {
                this.setForm(level, HUMAN);
            }
        }
        if (this.desp0.tick(level, this) || this.desp1.tick(level, this)) return;
        if (Cue.busy(this)) return;   // 불길을 모으는 중
        int form = this.visualForm();
        if (form == HAWK || form == FLY) this.getNavigation().stop();
        switch (form) {
            case HAWK -> this.hawk(level, t);
            case FLY -> this.fly(level, t);
            case SEAL -> {
                if (this.tickCount % 20 == 0) {
                    level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.5, this.getZ(), 60, 2.5, 0.3, 2.5, 0.1);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(5.0), e -> e != this && !(e instanceof SvadilfariEntity))) {
                        e.hurtServer(level, this.damageSources().drown(), 4.0f);
                    }
                }
            }
            case MARE -> this.getNavigation().setSpeedModifier(1.3);
            default -> this.human(level, t);
        }
    }

    private void human(ServerLevel level, LivingEntity t) {
        if (--this.act > 0) return;
        this.act = 60;
        this.flameNext = !this.flameNext;
        if (this.flameNext && this.inRange(t, 2, 18)) {
            this.bigGate.weakUsed();
            Vec3 from = this.position(), to = t.position().subtract(from), aim = t.getEyePosition();
            double len = to.horizontalDistance() + 2.0;
            Cue.line(level, this, from, to, len, 2.0, 14, Cue.FIRE);
            Cue.after(level, this, 14, true, () -> {
                this.line(level, this.getEyePosition(), aim, ParticleTypes.FLAME, 18);
                if (Cue.inLine(t, from, to, len, 2.0) && t.hurtServer(level, com.example.animalfolklore.combat.BossElement.FLAME.by(level, this), WEAK)) t.igniteForSeconds(5.0f);
                this.playSound(SoundEvents.BLAZE_SHOOT, 2.0f, 0.8f);
            });
            return;
        }
        Vec3 back = t.getViewVector(1.0f).multiply(1, 0, 1).normalize().scale(-2.5);
        level.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 1.0, this.getZ(), 30, 0.4, 0.8, 0.4, 0.3);
        this.teleportTo(t.getX() + back.x, t.getY(), t.getZ() + back.z);
        this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 40, 0, false, false));
        t.addEffect(new MobEffectInstance(ModEffects.BLINDFOLD, 40, 0), this);
        this.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.5f, 0.8f);
    }

    /** 매: 상대 위를 돌다가 2초마다 내리꽂는다. */
    private void hawk(ServerLevel level, LivingEntity t) {
        this.getLookControl().setLookAt(t, 30, 30);
        if (this.act == 14) Cue.circle(level, t, 2.0, 14, Cue.DANGER);
        if (--this.act <= 0 && this.act > -16) {
            Vec3 d = t.getEyePosition().subtract(this.position()).normalize().scale(1.1);
            this.setDeltaMovement(d);
            if (this.distanceToSqr(t) < 2.5 * 2.5) {
                if (this.bigGate.ready(this.tickCount)) {   // 큰 패턴: 매 내리꽂기
                    this.bigGate.bigUsed(this.tickCount);
                    com.example.animalfolklore.combat.Patterns.hitBig(level, this, t, 1.4f);
                } else {
                    this.bigGate.weakUsed();
                    t.hurtServer(level, this.damageSources().mobAttack(this), WEAK);
                }
                this.act = 40;
            }
            return;
        }
        if (this.act <= -16) this.act = 40;
        Vec3 goal = com.example.animalfolklore.combat.Patterns.flyBase(this, t).add(Math.sin(this.tickCount * 0.08) * 6, 5, Math.cos(this.tickCount * 0.08) * 6);
        Vec3 to = goal.subtract(this.position());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.6).add(to.normalize().scale(Math.min(0.5, to.length() * 0.1))));
        if (this.tickCount % 4 == 0) level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.3, this.getZ(), 1, 0.1, 0.1, 0.1, 0);
    }

    /** 파리: 상대 머리 둘레를 이리저리 날며 가끔 문다. */
    private void fly(ServerLevel level, LivingEntity t) {
        double a = this.tickCount * 0.35 + Math.sin(this.tickCount * 0.11) * 2;
        Vec3 goal = t.getEyePosition().add(Math.cos(a) * 2.2, Math.sin(this.tickCount * 0.23) * 0.8, Math.sin(a) * 2.2);
        Vec3 to = goal.subtract(this.position());
        this.setDeltaMovement(to.scale(0.3));
        if (--this.act <= 0) {
            this.act = 20;
            if (this.distanceToSqr(t) < 3.5 * 3.5) {
                t.hurtServer(level, this.damageSources().mobAttack(this), 4.0f);
                this.playSound(SoundEvents.BEE_STING, 1.0f, 1.4f);
            }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        int form = this.visualForm();
        if (form == SEAL && (source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE) || source.is(net.minecraft.tags.DamageTypeTags.IS_DROWNING)
                || source.is(net.minecraft.tags.DamageTypeTags.IS_FREEZING))) amount *= 0.4f;   // 두꺼운 지방
        if (form == MARE && this.svadilfariNear(level)) amount *= 0.5f;   // 스바딜파리에 홀려 있음
        boolean hit = super.hurtServer(level, source, amount);
        if (hit && this.desp0.active() && source.getEntity() instanceof net.minecraft.world.entity.player.Player) this.desp0.cancel(level, this);   // 진짜 로키를 찾아냈다
        if (hit && form == FLY && this.isAlive()) {
            this.setHealth(Math.max(1.0f, this.getHealth() - this.getMaxHealth() / 5.0f));   // 파리를 맞히면 크게 깎인다
            level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(), 30, 0.3, 0.3, 0.3, 0.2);
            this.shift = 300;
            this.setForm(level, HUMAN);
            if (source.getEntity() instanceof Player p) Kfolk.tell(p, "loki.fly_hit", net.minecraft.ChatFormatting.GOLD);
        }
        return hit;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level) {
            for (SvadilfariEntity h : level.getEntitiesOfClass(SvadilfariEntity.class, this.getBoundingBox().inflate(64.0))) {
                level.sendParticles(ParticleTypes.CLOUD, h.getX(), h.getY() + 1, h.getZ(), 20, 0.6, 0.6, 0.6, 0.05);
                h.discard();   // 홀림이 풀려 떠난다
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("Form", this.visualForm());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        int f = in.getIntOr("Form", HUMAN);
        this.entityData.set(DATA_FORM, f < 0 || f > FLY ? HUMAN : f);
        this.setNoGravity(f == HAWK || f == FLY);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.ILLUSIONER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ILLUSIONER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ILLUSIONER_DEATH;
    }
}
