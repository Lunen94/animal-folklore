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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.item.ItemStack;

/**
 * 오딘 (북유럽) — 아스가르드의 주신. 창 궁니르를 들고, 여덟 다리 말 슬레이프니르를 부린다. 신급 중립, 체력 2600 · 방어 20 · 공격 24.
 * 네더 어딘가의 신전(왕좌가 있는 곳)에 있고, 슬레이프니르는 곁에 따로 서 있다. 묠니르를 지니고 말을 걸면 "자격 있는 자"라며 싸울지 묻는다(예·아니오).
 * <ul>
 *   <li>1단계 (걸어서): 4초마다 궁니르를 던진다(방어를 무시하는 14 피해), 10초마다 바람을 일으켜 8블록 안을 밀쳐 낸다, 가까우면 창으로 찌른다.</li>
 *   <li>2단계 (체력 절반 아래, 한 번): 슬레이프니르를 불러 올라탄다. 말이 빠르게 내달려 거리를 좁히고,
 *       6초마다 상대를 향해 <b>돌진</b>(지나가며 16 + 크게 밀침), 상대가 말 뒤에 있으면 3초마다 <b>뒷발차기</b>(18 + 멀리 차냄).
 *       말이 빠를수록 궁니르가 세진다 (달리는 속도에 따라 최대 2배, 28).</li>
 *   <li>결투 중 슬레이프니르가 쓰러지면 다시 걸어서 싸운다.</li>
 * </ul>
 * 이기면: 궁니르·오딘의 투구·오딘의 망토 가운데 하나를 주고, 슬레이프니르가 이긴 사람의 것이 되며(왕좌로 가는 차원 이동),
 * 64블록 안 왕좌가 그 사람의 권역이 된다.
 */
public class OdinEntity extends DuelBoss {
    private int spear = 80, gale = 200, charge = 120, kick = 60, charging = 0;
    private boolean called;
    private final java.util.Set<java.util.UUID> chargeHit = new java.util.HashSet<>();

    public OdinEntity(EntityType<? extends OdinEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.YELLOW);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(2700, 23, 32, 0.3).add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS, 13.0);
    }

    @Override
    protected String key() {
        return "odin";
    }

    @Override
    protected @Nullable String unworthy(Player p) {
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            if (p.getInventory().getItem(i).is(NorseRegistry.MJOLNIR.get())) return null;
        }
        return "unworthy";
    }

    private @Nullable SleipnirEntity horse() {
        return this.getVehicle() instanceof SleipnirEntity h ? h : null;
    }

    /** 말이 땅 위를 달리는 빠르기 (블록/틱). */
    private double gallop() {
        SleipnirEntity h = this.horse();
        if (h == null) return 0.0;
        Vec3 v = h.getDeltaMovement();
        return Math.sqrt(v.x * v.x + v.z * v.z);
    }

    @Override
    protected void endDuel() {
        super.endDuel();
        SleipnirEntity h = this.horse();
        if (h != null) {
            this.stopRiding();
            h.setHealth(h.getMaxHealth());
        }
        this.called = false;
        this.charging = 0;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, net.minecraft.world.entity.Entity target) {
        if (target instanceof LivingEntity l) com.example.animalfolklore.combat.BossElement.extra(level, l, com.example.animalfolklore.combat.BossElement.WIND.by(level, this), 8.0f);   // 폭풍을 이끄는 신
        return super.doHurtTarget(level, target);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (!this.dueling()) {
            if (this.horse() != null) this.stopRiding();   // 예전 신전: 결투 전에는 내려서 서 있다
            return;
        }
        LivingEntity t = this.getTarget();
        if (t == null) return;
        if (!this.called && this.getHealth() <= this.getMaxHealth() * 0.5f) this.callSleipnir(level, t);
        SleipnirEntity horse = this.horse();
        if (horse != null) this.mounted(level, horse, t);
        if (this.distanceToSqr(t) < 4 * 4 && this.tickCount % 25 == 0) {
            this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            this.doHurtTarget(level, t);
        }
        if (--this.spear <= 0 && this.inRange(t, 0, 24)) {
            this.spear = 80;
            float boost = (float) Math.min(1.0, this.gallop() * 2.5);   // 슬레이프니르의 기세: 최대 2배
            Vec3 from = this.position(), to = t.position().subtract(from), aim = t.getEyePosition();   // 겨눈 줄 밖으로 비키면 빗나간다
            double len = to.horizontalDistance() + 2.0;
            Cue.line(level, this, new Vec3(from.x, t.getY(), from.z), to, len, 2.2, 24, Cue.GOLD);
            Cue.after(level, this, 24, false, () -> {
                this.line(level, this.getEyePosition(), aim, boost > 0.3f ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.END_ROD, 20 + (int) (boost * 20));
                if (Cue.inLine(t, from, to, len, 2.2)) t.hurtServer(level, this.damageSources().indirectMagic(this, this), 22.0f * (1.0f + boost));
                this.playSound(SoundEvents.TRIDENT_THROW.value(), 2.0f, 0.7f + boost * 0.4f);
            });
        }
        if (--this.gale <= 0) {
            this.gale = 200;
            Cue.circle(level, this, 8.0 + this.getBbWidth() * 0.5, 16, Cue.GALE);
            Cue.after(level, this, 16, false, () -> {
                        level.sendParticles(ParticleTypes.GUST_EMITTER_LARGE, this.getX(), this.getY() + 1.0, this.getZ(), 1, 0, 0, 0, 0);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(8.0), e -> e != this && e != this.getVehicle())) {
                e.knockback(2.5, this.getX() - e.getX(), this.getZ() - e.getZ());
                e.setDeltaMovement(e.getDeltaMovement().add(0, 0.6, 0));
            }
            this.playSound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 2.0f, 0.6f);
            });
        }
    }

    /** 2단계: 곁(48블록)의 주인 없는 슬레이프니르를 불러 올라탄다. */
    private void callSleipnir(ServerLevel level, LivingEntity t) {
        this.called = true;
        SleipnirEntity best = null;
        double bd = 48 * 48;
        for (SleipnirEntity s : level.getEntitiesOfClass(SleipnirEntity.class, this.getBoundingBox().inflate(48.0), s -> !s.isTamed() && s.isAlive() && s.getPassengers().isEmpty())) {
            double d = s.distanceToSqr(this);
            if (d < bd) { bd = d; best = s; }
        }
        if (best == null) return;
        level.sendParticles(ParticleTypes.CLOUD, best.getX(), best.getY() + 1.0, best.getZ(), 30, 0.6, 0.6, 0.6, 0.05);
        best.teleportTo(this.getX(), this.getY(), this.getZ());
        best.setHealth(best.getMaxHealth());
        this.startRiding(best);
        level.sendParticles(ParticleTypes.GUST_EMITTER_SMALL, this.getX(), this.getY() + 1.0, this.getZ(), 1, 0, 0, 0, 0);
        this.playSound(SoundEvents.HORSE_ANGRY, 2.0f, 0.7f);
        Kfolk.tell(t, "odin.mount", ChatFormatting.RED);
    }

    /** 말 위에서: 쫓기, 돌진, 뒷발차기. */
    private void mounted(ServerLevel level, SleipnirEntity horse, LivingEntity t) {
        double dist = horse.distanceTo(t);
        if (this.charging > 0) {
            this.charging--;
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, horse.getBoundingBox().inflate(0.8), e -> e != this && e != horse && !this.chargeHit.contains(e.getUUID()))) {
                this.chargeHit.add(e.getUUID());
                e.hurtServer(level, this.damageSources().mobAttack(this), 62.0f);
                e.knockback(2.0, horse.getX() - e.getX(), horse.getZ() - e.getZ());
                e.setDeltaMovement(e.getDeltaMovement().add(0, 0.4, 0));
            }
            if (this.tickCount % 2 == 0) level.sendParticles(ParticleTypes.CLOUD, horse.getX(), horse.getY() + 0.3, horse.getZ(), 3, 0.4, 0.1, 0.4, 0.01);
        } else if (this.tickCount % 10 == 0) {
            if (dist > 3.5) horse.getNavigation().moveTo(t, 1.8); else horse.getNavigation().stop();
        }
        if (this.charge == 16 && dist < 32.0) Cue.line(level, horse, horse.getY(), 28.0, horse.getBbWidth() + 1.6, 16, 0, Cue.DANGER);
        if (--this.charge <= 0 && dist > 5.0 && dist < 28.0) {
            this.charge = 120;
            this.charging = 24;
            this.chargeHit.clear();
            horse.getNavigation().moveTo(t.getX() + (t.getX() - horse.getX()) * 0.4, t.getY(), t.getZ() + (t.getZ() - horse.getZ()) * 0.4, 3.0);
            Vec3 dir = t.position().subtract(horse.position()).multiply(1, 0, 1).normalize();
            horse.setDeltaMovement(dir.x * 1.2, 0.1, dir.z * 1.2);
            this.playSound(SoundEvents.HORSE_GALLOP, 2.0f, 0.6f);
        }
        if (--this.kick <= 0 && dist < 4.5) {
            float yaw = horse.getYRot() * ((float) Math.PI / 180.0f);
            Vec3 fwd = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
            Vec3 to = t.position().subtract(horse.position()).multiply(1, 0, 1).normalize();
            if (fwd.dot(to) < -0.2) {   // 말 뒤에 있으면 뒷발로 찬다
                this.kick = 60;
                t.hurtServer(level, this.damageSources().mobAttack(horse), 40.0f);
                t.knockback(3.0, horse.getX() - t.getX(), horse.getZ() - t.getZ());
                t.setDeltaMovement(t.getDeltaMovement().add(0, 0.5, 0));
                level.sendParticles(ParticleTypes.EXPLOSION, t.getX(), t.getY() + 0.8, t.getZ(), 1, 0, 0, 0, 0);
                this.playSound(SoundEvents.HORSE_ANGRY, 2.0f, 0.6f);
            } else {
                this.kick = 10;
            }
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        ItemStack gift = switch (this.random.nextInt(3)) {
            case 0 -> NorseRegistry.GUNGNIR.get().getDefaultInstance();
            case 1 -> NorseRegistry.ODIN_HELM.get().getDefaultInstance();
            default -> NorseRegistry.ODIN_CLOAK.get().getDefaultInstance();
        };
        this.spawnAtLocation(level, gift);
        ServerPlayer winner = this.challengerPlayer(level);
        if (winner == null && source.getEntity() instanceof ServerPlayer sp) winner = sp;
        if (winner == null) return;
        ThroneBlockEntity throne = ThroneBlockEntity.nearest(level, this.blockPosition(), 64);
        if (throne != null) throne.claim(winner);
        SleipnirEntity horse = this.horse();
        if (horse != null) {
            this.stopRiding();
        } else {
            double bd = 64 * 64;
            for (SleipnirEntity s : level.getEntitiesOfClass(SleipnirEntity.class, this.getBoundingBox().inflate(64.0), s -> !s.isTamed() && s.isAlive())) {
                double d = s.distanceToSqr(this);
                if (d < bd) { bd = d; horse = s; }
            }
        }
        if (horse != null) {
            horse.tameWithName(winner);
            if (throne != null) horse.setThrone(throne.getBlockPos());
        }
        Kfolk.tell(winner, "odin.won", ChatFormatting.GOLD);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.EVOKER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.EVOKER_DEATH;
    }
}
