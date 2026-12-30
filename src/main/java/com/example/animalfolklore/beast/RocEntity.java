package com.example.animalfolklore.beast;

import com.example.animalfolklore.legend.TrollBoulder;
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
import net.minecraft.world.damagesource.DamageSource;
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
 * 로크 (아랍 설화, 『천일야화』 신드바드) — 코끼리를 움켜쥐고 날아오른다는 거대한 새. 신드바드의 배에 바위를 떨어뜨려 부쉈다. 상급 엘리트 적대.
 * <ul>
 *   <li>사막·악지·바람 부는 산의 낮 하늘을 높이 맴돈다 (날개 폭 약 8블록).</li>
 *   <li><b>움켜쥐어 날아오르기</b> (12초마다): 내리꽂혀 상대(너비 1.5블록 이하)를 움켜쥐고 3초 동안 높이 솟았다가 <b>떨어뜨린다</b>.
 *       붙잡힌 채로 <b>두 번 때리면</b> 놓친다.</li>
 *   <li><b>바위 떨어뜨리기</b> (7초마다): 높이서 상대 머리 위로 바위 셋 (각 피해 9).</li>
 *   <li><b>날갯바람</b>: 가까이 내려왔을 때 6블록 안을 크게 밀쳐 낸다. 발톱 12.</li>
 * </ul>
 */
public class RocEntity extends Monster {
    private @Nullable LivingEntity carried;
    private int carryTicks;
    private int carryHits;

    public RocEntity(EntityType<? extends RocEntity> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.xpReward = 40;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 320.0)
                .add(Attributes.ARMOR, 10.0)
                .add(Attributes.ARMOR_TOUGHNESS, 3.0)
                .add(Attributes.FLYING_SPEED, 0.7)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 16.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 64.0);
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
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new SoarGoal());
        this.goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 0.7));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    public boolean isCarrying() {
        return this.carried != null;
    }

    private void release(ServerLevel level) {
        if (this.carried != null) {
            this.carried.setDeltaMovement(this.getDeltaMovement().multiply(1, 0, 1));
            this.carried.hurtMarked = true;
        }
        this.carried = null;
        this.carryTicks = 0;
        this.carryHits = 0;
        level.playSound(null, this.getX(), this.getY(), this.getZ(), BeastRegistry.ROC_SCREECH.get(), SoundSource.HOSTILE, 3.0f, 1.1f);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.carried != null) {
            LivingEntity c = this.carried;
            if (!c.isAlive() || c.level() != level || --this.carryTicks <= 0) {
                this.release(level);
                return;
            }
            // 발톱에 매달아 데리고 솟는다
            c.teleportTo(this.getX(), this.getY() - 2.2, this.getZ());
            c.setDeltaMovement(Vec3.ZERO);
            c.resetFallDistance();
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.9, 0, 0.9).add(0, 0.35, 0));
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.carried != null && source.getEntity() == this.carried && ++this.carryHits >= 2) {
            if (this.carried instanceof ServerPlayer p) {
                p.displayClientMessage(Component.translatable("message.animalfolklore.roc.free").withStyle(ChatFormatting.GOLD), true);
            }
            this.release(level);
        }
        return hurt;
    }

    private void grab(ServerLevel level, LivingEntity t) {
        if (t.getBbWidth() > 1.5f || t.isPassenger()) {
            this.doHurtTarget(level, t);
            return;
        }
        this.carried = t;
        this.carryTicks = 60;
        this.carryHits = 0;
        com.example.animalfolklore.combat.Patterns.hitBig(level, this, t, 1.5f);   // 큰 패턴: 움켜쥐어 던지기
        level.playSound(null, this.getX(), this.getY(), this.getZ(), BeastRegistry.ROC_SCREECH.get(), SoundSource.HOSTILE, 3.0f, 0.9f);
        if (t instanceof ServerPlayer p) {
            p.displayClientMessage(Component.translatable("message.animalfolklore.roc.grab").withStyle(ChatFormatting.RED), true);
        }
    }

    private void dropRocks(ServerLevel level, LivingEntity t) {
        for (int i = 0; i < 3; i++) {
            TrollBoulder rock = new TrollBoulder(level, this);
            rock.damageScale = 0.5f;
            rock.setPos(this.getX() + (this.random.nextDouble() - 0.5) * 2, this.getY() - 1.0, this.getZ() + (this.random.nextDouble() - 0.5) * 2);
            Vec3 to = t.position().add((this.random.nextDouble() - 0.5) * 3, 0, (this.random.nextDouble() - 0.5) * 3).subtract(rock.position());
            rock.shoot(to.x, to.y, to.z, 1.1f, 1.0f);
            level.addFreshEntity(rock);
        }
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.STONE_BREAK, SoundSource.HOSTILE, 2.0f, 0.5f);
    }

    private void gust(ServerLevel level) {
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 3.0f, 0.8f);
        level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY(), this.getZ(), 40, 3.0, 0.5, 3.0, 0.1);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(6.0, 4.0, 6.0), e -> e != this && e != this.carried)) {
            Vec3 away = e.position().subtract(this.position()).multiply(1, 0, 1).normalize();
            e.push(away.x * 1.6, 0.5, away.z * 1.6);
            e.hurtMarked = true;
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return BeastRegistry.ROC_SCREECH.get();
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
        return super.getVoicePitch() * 0.4f;
    }

    @Override
    protected float getSoundVolume() {
        return 3.0f;
    }

    /** 높이 맴돌며 바위를 떨어뜨리고, 때때로 내리꽂아 움켜쥔다. */
    class SoarGoal extends Goal {
        private float angle;
        private int diveTimer = 160;
        private final com.example.animalfolklore.combat.Patterns.BigGate grabGate = new com.example.animalfolklore.combat.Patterns.BigGate(20, 6);
        private int rockTimer = 100;
        private boolean diving;

        SoarGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return RocEntity.this.getTarget() != null && RocEntity.this.getTarget().isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            RocEntity me = RocEntity.this;
            LivingEntity t = me.getTarget();
            if (t == null || !(me.level() instanceof ServerLevel level)) return;
            if (me.isCarrying()) return;
            me.getLookControl().setLookAt(t, 20.0f, 20.0f);
            if (this.diving) {
                me.getMoveControl().setWantedPosition(t.getX(), t.getY() + 1.0, t.getZ(), 2.2);
                if (me.getBoundingBox().inflate(0.6).intersects(t.getBoundingBox())) {
                    this.diving = false;
                    this.diveTimer = 240;
                    me.grab(level, t);
                    me.gust(level);
                } else if (--this.diveTimer < -80) {
                    this.diving = false;
                    this.diveTimer = 120;
                }
                return;
            }
            this.angle += 0.025f;
            Vec3 c = com.example.animalfolklore.combat.Patterns.flyBase(me, t).add(Mth.cos(this.angle) * 10.0, 14.0, Mth.sin(this.angle) * 10.0);
            me.getMoveControl().setWantedPosition(c.x, c.y, c.z, 1.0);
            if (--this.rockTimer <= 0) {
                this.rockTimer = 140;
                me.dropRocks(level, t);
                this.grabGate.weakUsed();
            }
            if (--this.diveTimer <= 0 && this.grabGate.ready(me.tickCount)) {
                this.grabGate.bigUsed(me.tickCount);
                this.diving = true;
                this.diveTimer = 0;
                level.playSound(null, me.getX(), me.getY(), me.getZ(), BeastRegistry.ROC_SCREECH.get(), SoundSource.HOSTILE, 4.0f, 1.0f);
            }
        }
    }
}
