package com.example.animalfolklore.peril;

import com.example.animalfolklore.combat.Cue;
import java.util.EnumSet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 가루다 (인도·동남아 신화) — 사람 몸에 독수리 머리와 금빛 날개를 단 새들의 왕, 비슈누의 탈것. 태어날 때 해처럼 빛나 신들도 두려워했고,
 * 어머니를 구하려 신들에게서 <b>불사의 감로(암리타)</b>를 빼앗아 왔다. <b>뱀(나가)의 천적</b>. 상급 엘리트 (2026-12-16 중간보스에서 강등).
 * <ul>
 *   <li>정글·대나무 정글 낮 하늘에 마인크래프트 하루 두 마리쯤 (보금자리 없음). 키 약 3블록, 체력 260, 방어 14(강도 6), 불에 타지 않는다. 체력바 없음.</li>
 *   <li><b>뱀 사냥꾼</b>: 곁에 뱀·용(태그 {@code animalfolklore:serpents}: 바실리스크·이무기·청룡)이 있으면 그쪽을 먼저 노리고 <b>세 배</b>로 할퀸다.</li>
 *   <li><b>금빛 내리꽂기</b> (5초마다): 상대 위를 맴돌다 내리꽂아 할퀸다 (피해 16 + 불 4초).</li>
 *   <li><b>날갯바람</b> (10초마다, 10블록): 둘레를 높이 띄워 날려 보낸다 (공중 부양 1.5초).</li>
 *   <li><b>암리타</b>: 체력이 30% 아래로 떨어지면 한 번, 감로를 마셔 최대 체력 30%를 되찾고 저항 II 10초.</li>
 * </ul>
 */
public class GarudaEntity extends PerilBoss {
    private boolean drankAmrita;
    private int gustCooldown = 140, diveTicks;
    /** 내리꽂기 (큰 패턴 1.4배): 높이 올라 1초 멈췄다가 내리꽂아 불 4초 */
    private final com.example.animalfolklore.combat.Patterns.BigGate diveGate = new com.example.animalfolklore.combat.Patterns.BigGate(20, 5);

    public GarudaEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossEvent.BossBarColor.YELLOW);
        this.moveControl = new FlyingMoveControl(this, 15, true);
        this.xpReward = 50;
    }

    /** 상급 엘리트라 체력바를 띄우지 않는다. */
    @Override
    protected boolean showBar() {
        return false;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 360.0)
                .add(Attributes.ARMOR, 12.0)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0)
                .add(Attributes.FLYING_SPEED, 0.7)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 16.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 48.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanFloat(true);
        return nav;
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new StrikeGoal());
        this.goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 0.7));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, false, false,
                (t, level) -> t.getType().is(PerilRegistry.SERPENTS)));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.tickCount % 3 == 0) {
            level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.8, this.getZ(), 1, 1.2, 0.8, 1.2, 0.0);
        }
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive()) return;
        if (Cue.busy(this)) return;
        if (this.diveTicks > 0) {
            this.diveTicks--;
            this.getNavigation().stop();
            if (this.diveTicks > 40) {   // 전조: 높이 올라 멈춤
                this.setDeltaMovement(0, this.diveTicks > 50 ? 0.5 : 0.0, 0);
                this.setNoGravity(true);
                if (this.diveTicks % 4 == 0) level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1, this.getZ(), 10, 1.0, 1.0, 1.0, 0.05);
            } else {
                Vec3 v = t.position().add(0, 0.5, 0).subtract(this.position()).normalize().scale(1.6);
                this.setDeltaMovement(v);
                this.hurtMarked = true;
                if (this.getBoundingBox().inflate(1.0).intersects(t.getBoundingBox()) || this.diveTicks == 0) {
                    this.diveTicks = 0;
                    this.setNoGravity(false);
                    if (this.getBoundingBox().inflate(1.0).intersects(t.getBoundingBox()) && com.example.animalfolklore.combat.Patterns.hitBig(level, this, t, 1.4f)) t.igniteForSeconds(4.0f);
                    level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 2, 0.5, 0.5, 0.5, 0);
                }
            }
            return;
        }
        if (this.diveGate.ready(this.tickCount) && this.distanceToSqr(t) < 24 * 24) {
            this.diveGate.bigUsed(this.tickCount);
            this.diveTicks = 60;
            Cue.circle(level, t, 3.0, 20, Cue.FIRE);
            Cue.warn(level, this, true);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 2.0f, 1.4f);
            return;
        }
        if (--this.gustCooldown <= 0 && this.distanceToSqr(t) < 10 * 10 * this.reach() * this.reach()) {
            this.gustCooldown = 100;   // 약패턴 5초
            this.diveGate.weakUsed();
            Cue.circle(level, this, new Vec3(this.getX(), t.getY(), this.getZ()), 10.0 * this.reach(), 16, Cue.GALE);
            Cue.after(level, this, 16, true, () -> {
                        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 3.0f, 1.0f);
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY(), this.getZ(), 60, 4.0, 1.0, 4.0, 0.2);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(10.0 * this.reach()), e -> e != this && e.isAlive())) {
                Vec3 away = e.position().subtract(this.position()).multiply(1, 0, 1).normalize();
                e.push(away.x * 1.5, 1.0, away.z * 1.5);
                e.hurtMarked = true;
                e.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 30, 1), this);
                com.example.animalfolklore.combat.Patterns.hitWeak(level, this, e);
            }
            });
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.isAlive() && !this.drankAmrita && this.getHealth() < this.getMaxHealth() * 0.3f) {
            this.drankAmrita = true;
            this.heal(this.getMaxHealth() * 0.3f);
            this.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 200, 1));
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.TOTEM_USE, SoundSource.HOSTILE, 2.0f, 0.8f);
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, this.getX(), this.getY() + 1.5, this.getZ(), 80, 1.0, 1.5, 1.0, 0.4);
            for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(32 * this.reach()))) {
                p.displayClientMessage(Component.translatable("message.animalfolklore.garuda.amrita").withStyle(ChatFormatting.GOLD), true);
            }
        }
        return hurt;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l) {
            l.igniteForSeconds(4.0f);
            if (l.getType().is(PerilRegistry.SERPENTS)) {
                l.hurtServer(level, this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 2.0f);
            }
        }
        return hit;
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Amrita", this.drankAmrita);
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
        super.readAdditionalSaveData(input);
        this.drankAmrita = input.getBooleanOr("Amrita", false);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return PerilRegistry.GARUDA_CRY.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PARROT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PARROT_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.5f;
    }

    /** 상대 위를 맴돌다 5초마다 내리꽂는다. */
    class StrikeGoal extends Goal {
        private float angle;
        private int timer = 80;
        private boolean diving;

        StrikeGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return GarudaEntity.this.getTarget() != null && GarudaEntity.this.getTarget().isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            GarudaEntity me = GarudaEntity.this;
            LivingEntity t = me.getTarget();
            if (t == null || !(me.level() instanceof ServerLevel level)) return;
            me.getLookControl().setLookAt(t, 30.0f, 30.0f);
            if (this.diving) {
                me.getMoveControl().setWantedPosition(t.getX(), t.getY() + t.getBbHeight() * 0.5, t.getZ(), 2.0);
                if (me.getBoundingBox().inflate(0.5).intersects(t.getBoundingBox())) {
                    me.doHurtTarget(level, t);
                    me.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                    this.diving = false;
                    this.timer = 100;
                } else if (--this.timer < -60) {
                    this.diving = false;
                    this.timer = 60;
                }
                return;
            }
            this.angle += 0.06f;
            Vec3 c = com.example.animalfolklore.combat.Patterns.flyBase(me, t).add(Mth.cos(this.angle) * 6.0, 7.0, Mth.sin(this.angle) * 6.0);
            me.getMoveControl().setWantedPosition(c.x, c.y, c.z, 1.0);
            if (--this.timer <= 0) {
                this.diving = true;
                this.timer = 0;
                level.playSound(null, me.getX(), me.getY(), me.getZ(), PerilRegistry.GARUDA_CRY.get(), SoundSource.HOSTILE, 3.0f, 1.1f);
            }
        }
    }
}
