package com.example.animalfolklore.peril;

import com.example.animalfolklore.combat.Cue;
import net.minecraft.ChatFormatting;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 도철 (饕餮, 사흉) — 청동기에 새겨진 커다란 얼굴의 탐욕스러운 괴수. 무엇이든 삼켜 끝내 제 몸까지 먹어 머리만 남았다고 한다. 독립 중간보스.
 * <ul>
 *   <li>사바나·들판에 마인크래프트 하루 한 번쯤. 체력 600, 방어 14(강도 8), 넉백 면역.</li>
 *   <li><b>삼키기</b> (12초마다, 3초 동안): 10블록 안의 사람·몹·떨어진 아이템을 입으로 빨아들인다. 닿은 아이템은 삼켜 하나에 체력 2를 회복하고,
 *       입에 닿은 몹(좀비·주민·철 골렘·길들인 짐승까지, 보스급만 빼고)은 통째로 삼켜 그 몹 남은 체력의 절반(최소 4)을 회복한다. 입 앞에 끌려온 사람은 피해 10 + 허기 II 10초.</li>
 *   <li><b>탐욕</b>: 삼킨 것이 열 개를 넘으면 <b>배가 터질 듯</b> 10초 동안 느려지고 받는 피해 1.5배, 그동안 삼키지 못한다.
 *       아무 아이템이나 던져 주면 일부러 배를 채울 수 있다.</li>
 *   <li>깨물기 16.</li>
 *   <li><b>뿔 들이받기</b> (8초마다, 5~14블록): 짧게 내달려 들이받는다 (12 + 밀침).</li>
 *   <li><b>강약약강</b>: 방어 10 미만인 상대에게 주는 피해 1.5배. 방어 20 이상인 상대가 가까이 오면 가끔 3초 엎드려 굽신대며 공격하지 않고, 그동안 받는 피해 1.5배.</li>
 * </ul>
 */
public class TaotieEntity extends PerilBoss {
    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(TaotieEntity.class, EntityDataSerializers.INT);
    public static final int IDLE = 0, DEVOUR = 1, STUFFED = 2, COWER = 3;
    private int devourCooldown = 120, hornCooldown = 100, hornTicks, cowerCooldown = 200;
    // 기본 공격 22: 약패턴 = 11, 뿔 들이받기 = 큰 패턴 ×1.4
    private static final float WEAK = 11.0f, HORN = 30.8f;
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(18, 5);
    private int despItems;
    /** 발악: 대식 — 모든 것을 삼킴 (체력 35%, 8초, 전멸형). 아이템 20개를 입에 던져 넣으면 배가 불러 취소, 아니면 14블록 밖으로 버텨라 */
    private final com.example.animalfolklore.combat.Desperation desperation = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.taotie.0", 0.35f, 8, com.example.animalfolklore.combat.Desperation.Kind.WIPE, 14)
            .onStart((l, b, left, total) -> this.despItems = 0)
            .onTick((l, b, left, total) -> this.bigInhale(l));

    private void bigInhale(ServerLevel level) {
        Vec3 mouth = this.position().add(this.getViewVector(1.0f).multiply(1, 0, 1).normalize().scale(1.8)).add(0, 1.2, 0);
        if (this.tickCount % 2 == 0) level.sendParticles(ParticleTypes.CLOUD, mouth.x, mouth.y, mouth.z, 12, 4.0, 1.5, 4.0, -0.3);
        for (Entity e : level.getEntities(this, this.getBoundingBox().inflate(20), e -> e instanceof ItemEntity || (e instanceof Player p && !p.isCreative() && !p.isSpectator()))) {
            Vec3 pull = mouth.subtract(e.position());
            if (pull.lengthSqr() < 0.01) continue;
            e.setDeltaMovement(e.getDeltaMovement().add(pull.normalize().scale(e instanceof ItemEntity ? 0.3 : 0.05)));
            e.hurtMarked = true;
            if (e instanceof ItemEntity item && e.position().distanceToSqr(mouth) < 2.5 * 2.5) {
                this.despItems += item.getItem().getCount();
                item.discard();
                this.playSound(SoundEvents.GENERIC_EAT.value(), 2.0f, 0.5f);
                if (this.despItems >= 20) {
                    this.desperation.cancel(level, this);
                    this.setState(STUFFED, 100);
                    return;
                }
            }
        }
    }
    private Vec3 hornDir = Vec3.ZERO;
    private final java.util.Set<Integer> gored = new java.util.HashSet<>();
    private int stateTicks;
    private int eaten;
    /** 도철이 쓰러지며 떨어뜨린 전리품 표시: 어느 도철도 삼키지 않는다. */
    private static final String LOOT_TAG = "animalfolklore_taotie_loot";

    public TaotieEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossEvent.BossBarColor.GREEN);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 900.0)
                .add(Attributes.ARMOR, 18.0)
                .add(Attributes.ARMOR_TOUGHNESS, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 22.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 1.5)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.SCALE, 1.8);   // 온몸이 보이는 크기 (2026-12-24, 예전 4.0)
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, IDLE);
    }

    public int state() {
        return this.entityData.get(DATA_STATE);
    }

    private void setState(int s, int ticks) {
        this.entityData.set(DATA_STATE, s);
        this.stateTicks = ticks;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true) {
            @Override
            public boolean canUse() {
                return TaotieEntity.this.state() != DEVOUR && TaotieEntity.this.state() != COWER && TaotieEntity.this.hornTicks <= 0 && super.canUse();
            }
        });
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.state() == DEVOUR;
    }

    /** 삼켜도 되는 몹: 살아 있는 몹은 다 먹는다 (좀비·주민·철 골렘·길들인 짐승까지). 보스급(최대 체력 300 넘음)과 다치지 않는 몹만 뺀다. */
    private static boolean edible(Mob m) {
        if (m instanceof PerilBoss || m.isInvulnerable() || m.getMaxHealth() > 300.0f) return false;
        return m.getType() != EntityType.ENDER_DRAGON && m.getType() != EntityType.WITHER && m.getType() != EntityType.WARDEN && m.getType() != EntityType.ELDER_GUARDIAN;
    }

    private void swallow(ServerLevel level, int count, float heal) {
        this.eaten += count;
        this.heal(heal);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), PerilRegistry.TAOTIE_GULP.get(), SoundSource.HOSTILE, 1.5f, 0.9f + this.random.nextFloat() * 0.2f);
        if (this.eaten >= 10) {
            this.eaten = 0;
            this.setState(STUFFED, 200);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_BURP, SoundSource.HOSTILE, 3.0f, 0.4f);
            for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(24 * this.reach()))) {
                p.displayClientMessage(Component.translatable("message.animalfolklore.taotie.stuffed").withStyle(ChatFormatting.GOLD), true);
            }
        }
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level) {
            for (ItemEntity it : level.getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(3.0 * this.reach()), it -> it.getAge() <= 1)) {
                it.getPersistentData().putBoolean(LOOT_TAG, true);
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level) || this.isDeadOrDying()) return;   // 쓰러지는 동안엔 삼키지 않는다 (제 전리품을 삼키던 문제)
        if (this.isSealed()) return;   // 사슬에 묶인 동안엔 기술을 못 쓴다
        var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.setBaseValue(this.state() == STUFFED ? 0.12 : 0.24);
        if (this.stateTicks > 0 && --this.stateTicks == 0) this.setState(IDLE, 0);

        if (this.state() == IDLE && this.getTarget() != null && this.desperation.tick(level, this)) return;
        Vec3 mouth = this.position().add(this.getViewVector(1.0f).multiply(1, 0, 1).normalize().scale(1.8)).add(0, 1.2, 0);
        if (this.state() == DEVOUR) {
            if (this.tickCount % 2 == 0) level.sendParticles(ParticleTypes.CLOUD, mouth.x, mouth.y, mouth.z, 6, 2.0, 1.0, 2.0, -0.2);
            for (Entity e : level.getEntities(this, this.getBoundingBox().inflate(10.0 * this.reach()), e -> (e instanceof ItemEntity it && !it.getPersistentData().getBooleanOr(LOOT_TAG, false))
                    || (e instanceof Player p && !p.isCreative() && !p.isSpectator()) || (e instanceof Mob m && m.isAlive() && edible(m)))) {
                Vec3 pull = mouth.subtract(e.position());
                if (pull.lengthSqr() < 0.01) continue;
                e.setDeltaMovement(e.getDeltaMovement().add(pull.normalize().scale(e instanceof ItemEntity ? 0.25 : 0.12)));
                e.hurtMarked = true;
                if (e.position().distanceToSqr(mouth) < 2.0 * 2.0) {
                    if (e instanceof ItemEntity item) {
                        int n = item.getItem().getCount();
                        item.discard();
                        this.swallow(level, n, n * 2.0f);
                        if (this.state() == STUFFED) return;
                    } else if (e instanceof Mob m) {   // 통째로 삼킨다: 남은 체력의 절반(최소 4)을 회복
                        level.sendParticles(ParticleTypes.POOF, m.getX(), m.getY() + 0.5, m.getZ(), 10, 0.3, 0.3, 0.3, 0.05);
                        float heal = Math.max(4.0f, m.getHealth() * 0.5f);
                        m.discard();
                        this.swallow(level, 1, heal);
                        if (this.state() == STUFFED) return;
                    } else if (e instanceof Player p && this.tickCount % 10 == 0) {
                        p.hurtServer(level, this.damageSources().mobAttack(this), WEAK);
                        p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 1), this);
                    }
                }
            }
            return;
        }
        if (this.state() == STUFFED) return;
        if (this.state() == COWER) {   // 강한 자 앞에 엎드려 굽신댄다
            this.getNavigation().stop();
            this.setDeltaMovement(this.getDeltaMovement().multiply(0, 1, 0));
            if (this.tickCount % 10 == 0) level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.8, this.getZ(), 4, 0.6, 0.2, 0.6, 0.0);
            return;
        }
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive()) return;
        if (Cue.busy(this)) return;   // 뿔을 겨누는 중
        if (this.hornTicks > 0) {
            this.hornTicks--;
            this.setDeltaMovement(this.hornDir.x, this.getDeltaMovement().y, this.hornDir.z);
            this.setYRot((float) (Math.atan2(this.hornDir.z, this.hornDir.x) * 180 / Math.PI) - 90.0f);
            this.yBodyRot = this.getYRot();
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.6 * this.reach()), e -> e != this && e.isAlive())) {
                if (this.gored.add(e.getId()) && com.example.animalfolklore.combat.BossElement.both(level, e, this.damageSources().mobAttack(this), HORN, com.example.animalfolklore.combat.BossElement.METAL.by(level, this), 12.0f)) {
                    e.push(this.hornDir.x * 1.6, 0.5, this.hornDir.z * 1.6);
                    e.hurtMarked = true;
                }
            }
            if (this.horizontalCollision) this.hornTicks = 0;
            return;
        }
        if (--this.cowerCooldown <= 0 && this.distanceToSqr(t) < 6 * 6 * this.reach() * this.reach() && t.getArmorValue() >= 20) {
            this.cowerCooldown = 300;
            if (this.random.nextFloat() < 0.6f) {
                this.setState(COWER, 60);
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PIGLIN_RETREAT, SoundSource.HOSTILE, 2.0f, 0.6f);
                if (t instanceof net.minecraft.server.level.ServerPlayer sp) {
                    sp.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.animalfolklore.taotie.cower").withStyle(net.minecraft.ChatFormatting.GOLD), true);
                }
                return;
            }
        }
        double hd = this.distanceToSqr(t);
        if (--this.hornCooldown <= 0 && this.bigGate.ready(this.tickCount) && hd > 5 * 5 * this.reach() * this.reach() && hd < 14 * 14 * this.reach() * this.reach() && this.onGround()) {
            this.hornCooldown = 160;
            this.bigGate.bigUsed(this.tickCount);
            this.hornDir = t.position().subtract(this.position()).multiply(1, 0, 1).normalize().scale(0.8);
            Cue.line(level, this, this.position(), this.hornDir, 0.8 * 16 + this.getBbWidth() * 0.5 + 1.0, this.getBbWidth() + 1.2 * this.reach(), 22, Cue.DANGER);
            Cue.warn(level, this, true);
            Cue.after(level, this, 22, true, () -> this.hornTicks = 16);
            this.gored.clear();
            this.getNavigation().stop();
            level.playSound(null, this.getX(), this.getY(), this.getZ(), PerilRegistry.PERIL_ROAR.get(), SoundSource.HOSTILE, 2.0f, 0.9f);
            return;
        }
        if (--this.devourCooldown <= 0 && this.distanceToSqr(t) < 10 * 10 * this.reach() * this.reach()) {
            this.devourCooldown = 240;
            this.bigGate.weakUsed();
            this.setState(DEVOUR, 60);
            Cue.pool(level, this, 10.0 * this.reach(), 60, Cue.DARK);
            this.getNavigation().stop();
            this.lookAt(t, 360.0f, 30.0f);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), PerilRegistry.PERIL_ROAR.get(), SoundSource.HOSTILE, 3.0f, 0.6f);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l && l.getArmorValue() < 10) {   // 약한 자는 더 괴롭힌다
            l.hurtServer(level, this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5f);
        }
        return hit;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.state() == STUFFED || this.state() == COWER) amount *= 1.5f;
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Eaten", this.eaten);
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
        super.readAdditionalSaveData(input);
        this.eaten = input.getIntOr("Eaten", 0);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return PerilRegistry.TAOTIE_GULP.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }

    /** 몸은 줄었지만 기술 범위는 덜 줄인다. */
    @Override
    protected double reachFactor() {
        return 0.9;
    }
}
