package com.example.animalfolklore.beast;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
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
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 와이번 (Wyvern, 서양 설화·문장학) — 다리 둘, 날개 둘, 독 있는 꼬리를 가진 용. 상급 엘리트 적대, <b>피지컬파</b>.
 * 체력·방어·공격이 모두 높고, 독이 곁들여진다.
 * <ul>
 *   <li>평소엔 산비탈에 앉아 쉰다. 사람을 알아채면 날아올라 <b>맴돌며</b> 독 웅덩이를 뱉는다 (3.5초마다).</li>
 *   <li><b>급강하</b>: 내리꽂아 받아 친다 (피해 20 + 독 II 10초 + 밀침) 뒤 <b>내려앉아</b> 땅에서 싸운다 (13초).</li>
 *   <li>땅에서는 <b>독니</b> (물기 15 + 독 II 8초)와 <b>꼬리 독침</b> (4.5초마다, 0.8초 모은 뒤 둘레 4블록: 피해 14 + 독 III 6초 + 밀침).</li>
 *   <li>다시 날아오를 때 날갯짓으로 가까운 것을 밀어낸다.</li>
 * </ul>
 */
public class WyvernEntity extends Monster {
    public static final int PERCH = 0, AIR = 1, LANDED = 2;
    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(WyvernEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_TAIL = SynchedEntityData.defineId(WyvernEntity.class, EntityDataSerializers.BOOLEAN);
    private static final DustParticleOptions VENOM = new DustParticleOptions(0x5FC030, 1.4f);

    /** 독 웅덩이. */
    private static final class Pool {
        final Vec3 pos;
        int ticks = 120;

        Pool(Vec3 pos) {
            this.pos = pos;
        }
    }

    private final List<Pool> pools = new ArrayList<>();

    public WyvernEntity(EntityType<? extends WyvernEntity> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.xpReward = 40;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 330.0)
                .add(Attributes.ARMOR, 12.0)
                .add(Attributes.ARMOR_TOUGHNESS, 5.0)
                .add(Attributes.FLYING_SPEED, 0.6)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 16.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, PERCH);
        builder.define(DATA_TAIL, false);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanFloat(true);
        return nav;
    }

    /** 앉아 있을 때만 중력을 받는다. */
    @Override
    public boolean isNoGravity() {
        return this.getState() != PERCH && this.isAlive();
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new AssaultGoal());
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** 0 앉음 · 1 날아다님 · 2 내려앉아 싸움. */
    public int getState() {
        return this.entityData.get(DATA_STATE);
    }

    void setState(int state) {
        this.entityData.set(DATA_STATE, state);
    }

    /** 꼬리를 치켜든 채 독침을 모으는 중. */
    public boolean isTailRaised() {
        return this.entityData.get(DATA_TAIL);
    }

    // ------------------------------------------------------------------ 공격

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity le) {
            le.addEffect(new MobEffectInstance(MobEffects.POISON, 160, 1), this);
        }
        return hit;
    }

    /** 독 웅덩이를 뱉는다. */
    private void spit(ServerLevel level, LivingEntity target) {
        this.pools.add(new Pool(target.position()));
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.LLAMA_SPIT, SoundSource.HOSTILE, 2.0f, 0.6f);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), BeastRegistry.WYVERN_HISS.get(), SoundSource.HOSTILE, 2.0f, 1.0f);
        level.sendParticles(VENOM, this.getX(), this.getY() + 1.5, this.getZ(), 12, 0.3, 0.3, 0.3, 0.05);
        if (target instanceof ServerPlayer sp) {
            sp.displayClientMessage(Component.translatable("message.animalfolklore.wyvern.spit").withStyle(ChatFormatting.GREEN), true);
        }
    }

    private void tickPools(ServerLevel level) {
        for (Iterator<Pool> it = this.pools.iterator(); it.hasNext(); ) {
            Pool p = it.next();
            if (--p.ticks <= 0) {
                it.remove();
                continue;
            }
            if (this.tickCount % 3 == 0) {
                level.sendParticles(VENOM, p.pos.x + (this.random.nextDouble() - 0.5) * 4.0, p.pos.y + 0.1, p.pos.z + (this.random.nextDouble() - 0.5) * 4.0, 3, 0.2, 0.05, 0.2, 0.0);
            }
            if (p.ticks % 20 == 0) {
                AABB box = new AABB(p.pos, p.pos).inflate(2.5, 1.5, 2.5);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, e -> e.isAlive() && !(e instanceof WyvernEntity))) {
                    e.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0), this);
                }
            }
        }
    }

    /** 급강하 받아 치기. */
    private void impact(ServerLevel level, LivingEntity t) {
        t.hurtServer(level, this.damageSources().mobAttack(this), com.example.animalfolklore.combat.Patterns.base(this));
        t.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 1), this);
        Vec3 away = t.position().subtract(this.position()).multiply(1, 0, 1).normalize();
        t.push(away.x * 1.4, 0.5, away.z * 1.4);
        t.hurtMarked = true;
        level.playSound(null, this.getX(), this.getY(), this.getZ(), BeastRegistry.WYVERN_ROAR.get(), SoundSource.HOSTILE, 3.0f, 1.0f);
        level.sendParticles(ParticleTypes.EXPLOSION, t.getX(), t.getY() + 0.5, t.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(VENOM, t.getX(), t.getY() + 0.8, t.getZ(), 25, 0.6, 0.6, 0.6, 0.05);
    }

    final com.example.animalfolklore.combat.Patterns.BigGate stingGate = new com.example.animalfolklore.combat.Patterns.BigGate(20, 6);

    /** 꼬리 독침: 둘레를 휩쓴다. */
    private void tailSting(ServerLevel level) {
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 2.5f, 0.5f);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX(), this.getY() + 0.8, this.getZ(), 6, 2.5, 0.3, 2.5, 0.0);
        level.sendParticles(VENOM, this.getX(), this.getY() + 0.8, this.getZ(), 30, 2.5, 0.4, 2.5, 0.05);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.0, 1.5, 4.0),
                e -> e != this && e.isAlive() && !(e instanceof WyvernEntity))) {
            com.example.animalfolklore.combat.Patterns.hitBig(level, this, e, 1.3f);   // 큰 패턴: 꼬리 독침
            e.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 2), this);
            Vec3 away = e.position().subtract(this.position()).multiply(1, 0, 1).normalize();
            e.push(away.x * 1.4, 0.4, away.z * 1.4);
            e.hurtMarked = true;
        }
    }

    /** 날아오를 때 날갯바람. */
    private void gust(ServerLevel level) {
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 3.0f, 0.8f);
        level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.3, this.getZ(), 30, 2.5, 0.3, 2.5, 0.08);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(5.0, 3.0, 5.0), e -> e != this && !(e instanceof WyvernEntity))) {
            Vec3 away = e.position().subtract(this.position()).multiply(1, 0, 1).normalize();
            e.push(away.x * 0.9, 0.35, away.z * 0.9);
            e.hurtMarked = true;
        }
    }

    // ------------------------------------------------------------------ 틱

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        this.tickPools(level);
        // 앉은 채 공중에 있으면 천천히 내려앉는다
        if (this.getState() == PERCH && !this.onGround() && this.getDeltaMovement().y < -0.2) {
            Vec3 v = this.getDeltaMovement();
            this.setDeltaMovement(v.x, -0.2, v.z);
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.getState() == PERCH ? null : BeastRegistry.WYVERN_ROAR.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return BeastRegistry.WYVERN_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return BeastRegistry.WYVERN_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7f;
    }

    @Override
    protected float getSoundVolume() {
        return 2.5f;
    }

    /** 날아올라 맴돌며 독을 뱉고, 급강하해 내려앉아 물어뜯고 꼬리로 휩쓴다. */
    class AssaultGoal extends Goal {
        private static final int CIRCLE = 0, DIVE = 1, LAND = 2;
        private int phase;
        private int timer;
        private float angle;
        private int spitTimer;
        private int biteCd;
        private int tailCd;
        private int tailWind;

        AssaultGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = WyvernEntity.this.getTarget();
            return t != null && t.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            WyvernEntity me = WyvernEntity.this;
            if (me.getState() == PERCH) {
                me.setDeltaMovement(0.0, 0.6, 0.0);
                if (me.level() instanceof ServerLevel level) {
                    level.playSound(null, me.getX(), me.getY(), me.getZ(), BeastRegistry.WYVERN_ROAR.get(), SoundSource.HOSTILE, 3.0f, 0.9f);
                }
            }
            me.setState(AIR);
            this.phase = CIRCLE;
            this.timer = 100;
            this.spitTimer = 50;
        }

        @Override
        public void stop() {
            WyvernEntity me = WyvernEntity.this;
            me.setState(PERCH);
            me.entityData.set(DATA_TAIL, false);
        }

        private void takeOff(ServerLevel level) {
            WyvernEntity me = WyvernEntity.this;
            me.gust(level);
            me.setState(AIR);
            me.setDeltaMovement(0.0, 0.5, 0.0);
            this.phase = CIRCLE;
            this.timer = 160;
            this.spitTimer = 40;
        }

        @Override
        public void tick() {
            WyvernEntity me = WyvernEntity.this;
            LivingEntity t = me.getTarget();
            if (t == null || !(me.level() instanceof ServerLevel level)) return;
            me.getLookControl().setLookAt(t, 20.0f, 20.0f);
            switch (this.phase) {
                case CIRCLE -> {
                    this.angle += 0.045f;
                    Vec3 c = com.example.animalfolklore.combat.Patterns.flyBase(me, t).add(Mth.cos(this.angle) * 10.0, 9.0, Mth.sin(this.angle) * 10.0);
                    me.getMoveControl().setWantedPosition(c.x, c.y, c.z, 1.0);
                    if (--this.spitTimer <= 0) {
                        this.spitTimer = 70;
                        me.spit(level, t);
                    }
                    if (--this.timer <= 0) {
                        this.phase = DIVE;
                        this.timer = 120;
                        level.playSound(null, me.getX(), me.getY(), me.getZ(), BeastRegistry.WYVERN_ROAR.get(), SoundSource.HOSTILE, 4.0f, 1.1f);
                        if (t instanceof ServerPlayer sp) {
                            sp.displayClientMessage(Component.translatable("message.animalfolklore.wyvern.dive").withStyle(ChatFormatting.RED), true);
                        }
                    }
                }
                case DIVE -> {
                    me.getMoveControl().setWantedPosition(t.getX(), t.getY() + 0.8, t.getZ(), 2.0);
                    if (me.getBoundingBox().inflate(0.8).intersects(t.getBoundingBox())) {
                        me.impact(level, t);
                        me.setState(LANDED);
                        this.phase = LAND;
                        this.timer = 260;
                        this.biteCd = 20;
                        this.tailCd = 50;
                        this.tailWind = 0;
                    } else if (--this.timer <= 0) {
                        this.phase = CIRCLE;
                        this.timer = 100;
                    }
                }
                default -> {
                    double d2 = me.distanceToSqr(t);
                    if (d2 > 3.2 * 3.2) {
                        me.getMoveControl().setWantedPosition(t.getX(), t.getY(), t.getZ(), 1.3);
                    }
                    if (this.biteCd > 0) this.biteCd--;
                    if (this.biteCd <= 0 && d2 < 4.2 * 4.2 && this.tailWind == 0) {
                        me.swing(InteractionHand.MAIN_HAND);
                        me.doHurtTarget(level, t);
                        this.biteCd = 24;
                        me.stingGate.weakUsed();
                    }
                    if (this.tailWind > 0) {
                        if (--this.tailWind == 0) {
                            me.entityData.set(DATA_TAIL, false);
                            me.tailSting(level);
                            this.tailCd = 90;
                        }
                    } else if (--this.tailCd <= 0 && d2 < 5.0 * 5.0 && me.stingGate.ready(me.tickCount)) {
                        me.stingGate.bigUsed(me.tickCount);
                        this.tailWind = 16;
                        me.entityData.set(DATA_TAIL, true);
                        level.playSound(null, me.getX(), me.getY(), me.getZ(), BeastRegistry.WYVERN_HISS.get(), SoundSource.HOSTILE, 2.0f, 0.8f);
                    }
                    if (--this.timer <= 0) {
                        me.entityData.set(DATA_TAIL, false);
                        this.takeOff(level);
                    }
                }
            }
        }
    }
}
