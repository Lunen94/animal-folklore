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
 * 헬 (북유럽) — 로키의 딸, 저승의 여왕. 몸의 반은 산 사람, 반은 썩은 시체다. 중간보스, 체력 540 · 방어 12 · 공격 16.
 * 헬의 부름(가름의 핏빛 목줄로 만든다)을 쓰면 불러낸다. 6초마다 3~16블록 상대의 생기를 빨아들인다(8 피해 + 시듦 4초, 준 만큼 회복).
 * <ul>
 *   <li><b>강글로트·강글라티</b>: 싸움이 시작되면 하녀와 하인이 곁에 나와 헬을 돌본다(회복·저항·힘).</li>
 *   <li><b>망자의 행렬</b> (12초마다): 망자 여섯(헬의 망자 넷 + 망자 전사 둘). 열이 넘으면 먼저 불려 온 망자부터 쓰러진다.</li>
 *   <li><b>라그나로크의 군대</b> (체력 60% 아래에서 한 번): 방패 거인 흐림과 걀라르브루의 수문장 모드구드를 부른다 (저마다 악마 둘).</li>
 * </ul>
 * 드롭: 헬의 반쪽 왕관 (로키를 부르는 재료).
 */
public class HelEntity extends NorseBoss {
    private int drain = 80, call = 120, curseWind;
    private net.minecraft.world.phys.Vec3 curseAt = net.minecraft.world.phys.Vec3.ZERO;
    // 기본 공격 20: 약패턴 = 10, 반쪽 저주 = 큰 패턴 ×1.4
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(18, 5);
    /** 발악: 죽음 선고 — 산 자의 몸 반쪽 (체력 25%, 6초, 반칸형). 흰 원 안이면 무사, 하녀 강글로트를 쓰러뜨리면 취소 */
    private final com.example.animalfolklore.combat.Desperation desperation = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.hel.0", 0.25f, 6, com.example.animalfolklore.combat.Desperation.Kind.HALF, 28)
            .onStart((l, b, left, total) -> this.helSpots(l))
            .onTick((l, b, left, total) -> {
                if (left % 5 == 0) l.sendParticles(ParticleTypes.SCULK_SOUL, b.getX(), b.getY() + 0.3, b.getZ(), 60, 14, 0.2, 14, 0.01);
                if (left < total - 10 && left % 10 == 0 && l.getEntitiesOfClass(HelServantEntity.class, b.getBoundingBox().inflate(64), s -> s.isAlive() && s.isMaid()).isEmpty()) this.desperation.cancel(l, this);
            });
    {
        this.desperation.safe(com.example.animalfolklore.combat.Desperation.inSpots(this.desperation));
    }

    private void helSpots(ServerLevel l) {
        this.desperation.pickSpots(l, this, 3, 6, 18, 2.0);
    }
    private boolean servants, army;
    private static final String SUMMON_TAG = "animalfolklore_hel_summon";
    public static final int MAX_DEAD = 10;

    public HelEntity(EntityType<? extends HelEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.PURPLE);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(800, 16, 20, 0.24).add(Attributes.ARMOR_TOUGHNESS, 8.0)
                .add(Attributes.SCALE, 2.9);   // 온몸이 보이는 크기 (2026-12-24, 예전 5.2)
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        this.setAct(this.curseWind > 0);
        if (this.tickCount % 4 == 0) level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 1.0, this.getZ(), 1, 0.4, 0.8, 0.4, 0.01);
        LivingEntity t = this.getTarget();
        if (t == null) return;
        if (this.desperation.tick(level, this)) return;
        if (this.curseWind > 0) {   // 썩은 반쪽 손을 든다
            this.getNavigation().stop();
            level.sendParticles(ParticleTypes.SCULK_SOUL, this.getX(), this.getY() + 2, this.getZ(), 4, 0.4, 0.4, 0.4, 0.02);
            if (this.curseWind == 24) {   // 여기서 자리가 정해진다: 1.2초 안에 원 밖으로 나가면 피한다 (2026-12-30)
                this.curseAt = t.position();
                Cue.circle(level, this, this.curseAt, 3.0, 24, Cue.DANGER);
            }
            if (--this.curseWind == 0 && Math.hypot(t.getX() - this.curseAt.x, t.getZ() - this.curseAt.z) <= 3.0) {
                this.line(level, this.getEyePosition(), t.getEyePosition(), ParticleTypes.SCULK_SOUL, 16);
                com.example.animalfolklore.combat.BossElement.extra(level, t, com.example.animalfolklore.combat.BossElement.WATER.by(level, this), 10.0f);   // 니플헤임의 냉기
                if (t.isAlive() && com.example.animalfolklore.combat.Patterns.hitBig(level, this, t, 1.4f)) {
                    t.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1), this);
                    t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0), this);
                }
            }
            return;
        }
        if (this.bigGate.ready(this.tickCount) && this.inRange(t, 0, 16 * this.reach())) {   // 반쪽 저주 (큰 패턴)
            this.bigGate.bigUsed(this.tickCount);
            this.curseWind = 34;
            Cue.circle(level, t, 3.0, 10, Cue.DARK);
            Cue.warn(level, this, true);
            this.playSound(SoundEvents.WITHER_AMBIENT, 2.0f, 0.5f);
            return;
        }
        if (--this.drain <= 0 && this.inRange(t, 3 * this.reach(), 16 * this.reach())) {
            this.drain = 120;
            this.bigGate.weakUsed();
            this.line(level, t.getEyePosition(), this.getEyePosition(), ParticleTypes.SCULK_SOUL, 16);
            float before = t.getHealth();
            t.hurtServer(level, this.damageSources().indirectMagic(this, this), com.example.animalfolklore.combat.Patterns.weak(this));
            t.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0), this);
            this.heal(Math.max(2.0f, before - t.getHealth()));
            this.playSound(SoundEvents.SOUL_ESCAPE.value(), 2.0f, 0.5f);
        }
        if (!this.servants) {   // 하녀와 하인이 시중을 들러 나온다
            this.servants = true;
            this.summonMinion(level, NorseRegistry.GANGLOT.get(), t);
            this.summonMinion(level, NorseRegistry.GANGLATI.get(), t);
            this.announce(level, "message.animalfolklore.hel.servants");
        }
        if (!this.army && this.getHealth() < this.getMaxHealth() * 0.6f) {   // 라그나로크의 군대
            this.army = true;
            this.summonMinion(level, NorseRegistry.HRYMR.get(), t);
            this.summonMinion(level, NorseRegistry.MODGUDR.get(), t);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 4.0f, 0.8f);
            this.announce(level, "message.animalfolklore.hel.army");
        }
        if (--this.call <= 0) {   // 망자의 행렬: 여섯씩, 열까지
            this.call = 240;
            this.bigGate.weakUsed();
            for (int i = 0; i < 6; i++) {
                this.summonTagged(level, i < 4 ? NorseRegistry.HEL_DEAD.get() : NorseRegistry.HEL_WARRIOR.get(), t);
            }
            var dead = new java.util.ArrayList<>(level.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(64), e -> e.isAlive() && e.getTags().contains(SUMMON_TAG)));
            dead.sort(java.util.Comparator.comparingInt((Mob e) -> -e.tickCount));   // 오래된 것부터
            for (int i = 0; i < dead.size() - MAX_DEAD; i++) {
                Mob old = dead.get(i);
                level.sendParticles(ParticleTypes.SOUL, old.getX(), old.getY() + 1.0, old.getZ(), 12, 0.3, 0.5, 0.3, 0.02);
                old.kill(level);
            }
        }
    }

    private @Nullable Mob summonTagged(ServerLevel level, EntityType<? extends Mob> type, LivingEntity target) {
        Mob m = type.create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
        if (m == null) return null;
        double a = this.random.nextDouble() * Math.PI * 2, r = 4.0 + this.random.nextDouble() * 6.0;
        m.snapTo(this.getX() + Math.cos(a) * r, this.getY(), this.getZ() + Math.sin(a) * r, this.random.nextFloat() * 360, 0);
        m.setTarget(target);
        m.addTag(SUMMON_TAG);
        level.addFreshEntity(m);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.getX(), m.getY() + 1.0, m.getZ(), 15, 0.3, 0.6, 0.3, 0.02);
        return m;
    }

    private void announce(ServerLevel level, String key) {
        for (net.minecraft.server.level.ServerPlayer p : level.getEntitiesOfClass(net.minecraft.server.level.ServerPlayer.class, this.getBoundingBox().inflate(64))) {
            p.sendSystemMessage(net.minecraft.network.chat.Component.translatable(key).withStyle(ChatFormatting.DARK_PURPLE));
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putBoolean("Servants", this.servants);
        out.putBoolean("Army", this.army);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.servants = in.getBooleanOr("Servants", false);
        this.army = in.getBooleanOr("Army", false);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.WITCH_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return 0.6f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITCH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITCH_DEATH;
    }

    /** 몸은 줄었지만 기술 범위는 덜 줄인다. */
    @Override
    protected double reachFactor() {
        return 0.9;
    }
}
