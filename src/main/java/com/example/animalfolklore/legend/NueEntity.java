package com.example.animalfolklore.legend;

import java.util.EnumSet;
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
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 누에 (鵺, 일본 『헤이케 이야기』) — 원숭이 얼굴, 너구리 몸, 범의 팔다리, 뱀 꼬리를 한 괴물. 밤마다 검은 구름을 타고 궁궐 위에 내려앉아
 * 섬뜩한 울음으로 천황을 앓게 했고, 무사 미나모토노 요리마사의 <b>화살 한 대</b>에 떨어졌다. 엘리트급 적대.
 * <ul>
 *   <li>숲·대나무 숲의 밤에 <b>검은 구름</b>을 두르고 날아다닌다. 상대 머리 위 6~7블록에 떠서 맴돌다 가끔 내려와 할퀸다.</li>
 *   <li><b>앓게 하는 울음</b> (12초마다): 20블록 안 플레이어에게 나약함 10초 + 채굴 피로 10초.</li>
 *   <li><b>화살에 약하다</b>: 화살 피해 3배, 날아다닐 때 화살에 맞으면 구름에서 <b>떨어져 6초 동안 땅에서</b> 싸운다.</li>
 *   <li>땅에서는 범의 발톱(10)과 <b>뱀 꼬리</b>(물면 독 5초)로 싸운다.</li>
 * </ul>
 */
public class NueEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_GROUNDED = SynchedEntityData.defineId(NueEntity.class, EntityDataSerializers.BOOLEAN);
    private final MoveControl flyControl;
    private final MoveControl walkControl;
    private final PathNavigation flyNav;
    private final PathNavigation walkNav;
    private int groundedTicks;
    private int cryCooldown = 100;

    public NueEntity(EntityType<? extends NueEntity> type, Level level) {
        super(type, level);
        this.xpReward = 30;
        this.flyControl = new FlyingMoveControl(this, 20, true);
        this.walkControl = new MoveControl(this);
        this.moveControl = this.flyControl;
        FlyingPathNavigation fly = new FlyingPathNavigation(this, level);
        fly.setCanFloat(true);
        this.flyNav = fly;
        this.walkNav = new GroundPathNavigation(this, level);
        this.navigation = this.flyNav;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 120.0)
                .add(Attributes.ARMOR, 5.0)
                .add(Attributes.ARMOR_TOUGHNESS, 1.0)
                .add(Attributes.FLYING_SPEED, 0.5)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 10.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_GROUNDED, false);
    }

    public boolean isGrounded() {
        return this.entityData.get(DATA_GROUNDED);
    }

    @Override
    public boolean isNoGravity() {
        return !this.isGrounded();
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true) {
            @Override
            public boolean canUse() {
                return NueEntity.this.isGrounded() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return NueEntity.this.isGrounded() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(2, new HoverGoal());
        this.goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 0.8));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    private void setGrounded(boolean g) {
        this.entityData.set(DATA_GROUNDED, g);
        this.moveControl = g ? this.walkControl : this.flyControl;
        this.navigation.stop();
        this.navigation = g ? this.walkNav : this.flyNav;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        // 검은 구름
        if (!this.isGrounded()) {
            level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.2, this.getZ(), 3, 0.8, 0.3, 0.8, 0.005);
            if (this.tickCount % 3 == 0) level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY(), this.getZ(), 2, 0.9, 0.2, 0.9, 0.0);
        } else if (--this.groundedTicks <= 0) {
            this.setGrounded(false);
            this.setDeltaMovement(this.getDeltaMovement().add(0, 0.6, 0));
            level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY(), this.getZ(), 30, 0.8, 0.4, 0.8, 0.02);
        }
        // 앓게 하는 울음
        if (--this.cryCooldown <= 0 && this.getTarget() != null) {
            this.cryCooldown = 240;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), LegendRegistry.NUE_CRY.get(), SoundSource.HOSTILE, 3.0f, 1.0f);
            for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(20), pl -> pl.isAlive() && !pl.isSpectator())) {
                p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0), this);
                p.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 100, 0), this);
                if (p instanceof ServerPlayer sp) {
                    sp.displayClientMessage(Component.translatable("message.animalfolklore.nue.cry").withStyle(ChatFormatting.DARK_PURPLE), true);
                }
            }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean arrow = source.getDirectEntity() instanceof AbstractArrow;
        if (arrow) amount *= 3.0f;
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && arrow && this.isAlive() && !this.isGrounded()) {
            // 요리마사의 화살처럼: 구름에서 떨어진다
            this.setGrounded(true);
            this.groundedTicks = 120;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), LegendRegistry.NUE_CRY.get(), SoundSource.HOSTILE, 2.0f, 0.6f);
            if (source.getEntity() instanceof ServerPlayer p) {
                p.displayClientMessage(Component.translatable("message.animalfolklore.nue.fall").withStyle(ChatFormatting.GOLD), true);
            }
        }
        return hurt;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        // 뱀 꼬리가 함께 문다 (절반 확률)
        if (hit && target instanceof LivingEntity l && this.random.nextBoolean()) {
            l.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 0), this);
        }
        return hit;
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Grounded", this.isGrounded() ? this.groundedTicks : 0);
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
        super.readAdditionalSaveData(input);
        this.groundedTicks = input.getIntOr("Grounded", 0);
        if (this.groundedTicks > 0) this.setGrounded(true);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return LegendRegistry.NUE_CRY.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.CAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.OCELOT_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6f;
    }

    /** 상대 머리 위 6~7블록에서 맴돌다 5~7초마다 내려와 할퀸다. */
    class HoverGoal extends Goal {
        private float angle;
        private int diveTimer = 100;

        HoverGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return !NueEntity.this.isGrounded() && NueEntity.this.getTarget() != null && NueEntity.this.getTarget().isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            NueEntity me = NueEntity.this;
            LivingEntity t = me.getTarget();
            if (t == null || !(me.level() instanceof ServerLevel level)) return;
            me.getLookControl().setLookAt(t, 30.0f, 30.0f);
            if (--this.diveTimer < 0) {
                me.getMoveControl().setWantedPosition(t.getX(), t.getY() + 0.8, t.getZ(), 1.6);
                if (me.getBoundingBox().inflate(0.5).intersects(t.getBoundingBox())) {
                    me.doHurtTarget(level, t);
                    me.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                    this.diveTimer = 100 + me.random.nextInt(40);
                } else if (this.diveTimer < -60) {
                    this.diveTimer = 80;
                }
                return;
            }
            this.angle += 0.05f;
            Vec3 c = com.example.animalfolklore.combat.Patterns.flyBase(me, t).add(Mth.cos(this.angle) * 4.0, 6.5, Mth.sin(this.angle) * 4.0);
            me.getMoveControl().setWantedPosition(c.x, c.y, c.z, 0.9);
        }
    }
}
