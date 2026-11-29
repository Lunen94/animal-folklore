package com.example.animalfolklore.caleuche;

import com.example.animalfolklore.ship.ShipEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

/**
 * 칼레우체의 유령 선원 (일반). 배 갑판 위를 오가다가, 배가 붙으면 상대 배로 넘어와 싸운다.
 * 배 위는 길찾기가 안 되므로 직접 걸어간다 (이동 조종). 바다에 빠지면 안개가 되어 배로 돌아간다.
 */
public class GhostSailorEntity extends Skeleton {
    private @Nullable UUID homeShip;
    private @Nullable UUID onShip;
    private int waterTicks, orphanTicks;
    protected int attackCooldown;

    public GhostSailorEntity(EntityType<? extends Skeleton> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new ChaseGoal());
        this.goalSelector.addGoal(5, new DeckWanderGoal());
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    // 해골 뼈 소리 대신 유령 소리
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VEX_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VEX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VEX_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        // 발이 없다
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6f;
    }

    /** 해골의 기본 장비(활)를 쓰지 않고 칼과 옷을 입는다 (알·명령어·자연 소환 모두). */
    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        this.equipGhost(this instanceof DeadCaptainEntity);
    }

    @Override
    public void reassessWeaponGoal() {
        // 활을 쓰지 않는다 (칼만): 기본 근접 목표도 두지 않는다
    }

    public void setHomeShip(ShipEntity ship) {
        this.homeShip = ship.getUUID();
        this.onShip = ship.getUUID();
    }

    /** 칼레우체에서 나올 때 입는 것 (보이기만 하고 떨어뜨리지 않는다: 드롭은 루트 테이블). */
    public void equipGhost(boolean captain) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(captain ? CaleucheRegistry.DEAD_CAPTAIN_CUTLASS.get() : CaleucheRegistry.GHOST_SAILOR_CUTLASS.get()));
        if (captain) {
            this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(CaleucheRegistry.DEAD_CAPTAIN_HAT.get()));
            this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(CaleucheRegistry.DEAD_CAPTAIN_COAT.get()));
        } else if (this.random.nextBoolean()) {
            this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(CaleucheRegistry.GHOST_SAILOR_CAP.get()));
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) this.setDropChance(slot, 0.0f);
    }

    protected @Nullable ShipEntity ship(ServerLevel level, @Nullable UUID id) {
        return id != null && level.getEntity(id) instanceof ShipEntity s && s.isAlive() ? s : null;
    }

    /** 붙은 배로 넘어간다. */
    public void boardTo(ServerLevel level, ShipEntity target, Vec3 at) {
        level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 1, this.getZ(), 12, 0.3, 0.6, 0.3, 0.03);
        this.teleportTo(at.x, at.y, at.z);
        this.setDeltaMovement(Vec3.ZERO);
        this.onShip = target.getUUID();
        level.sendParticles(ParticleTypes.SOUL, at.x, at.y + 1, at.z, 12, 0.3, 0.6, 0.3, 0.03);
    }

    /** 칼레우체 갑판으로 돌아간다. */
    public void returnHome(ServerLevel level) {
        ShipEntity home = this.ship(level, this.homeShip);
        if (home == null) return;
        List<BlockPos> spots = home.deckSpots();
        if (spots.isEmpty()) return;
        BlockPos l = spots.get(this.random.nextInt(spots.size()));
        this.boardTo(level, home, home.toWorld(l.getX(), l.getY() + 0.05, l.getZ()));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.attackCooldown > 0) this.attackCooldown--;
        ShipEntity home = this.ship(level, this.homeShip);
        if (this.homeShip != null && home == null) {
            if (++this.orphanTicks > 600) this.discard();   // 배가 사라졌다
        } else this.orphanTicks = 0;
        if (this.isInWater()) {
            if (++this.waterTicks > 30) {
                this.waterTicks = 0;
                ShipEntity on = this.ship(level, this.onShip);
                ShipEntity back = on != null ? on : home;
                if (back != null) {
                    List<BlockPos> spots = back.deckSpots();
                    if (!spots.isEmpty()) {
                        BlockPos l = spots.get(this.random.nextInt(spots.size()));
                        this.boardTo(level, back, back.toWorld(l.getX(), l.getY() + 0.05, l.getZ()));
                    }
                } else if (this.homeShip != null) {
                    this.discard();
                }
            }
        } else this.waterTicks = 0;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypes.DROWN) || source.is(DamageTypes.FREEZE)) return false;
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return this.homeShip == null && super.removeWhenFarAway(d);
    }

    protected float reach() {
        return 2.3f + this.getBbWidth() * 0.5f;
    }

    /** 바로 다가가 칼질 (배 위라 길찾기 대신 이동 조종). */
    class ChaseGoal extends Goal {
        ChaseGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = GhostSailorEntity.this.getTarget();
            return t != null && t.isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            GhostSailorEntity me = GhostSailorEntity.this;
            LivingEntity t = me.getTarget();
            if (t == null) return;
            me.getLookControl().setLookAt(t, 30.0f, 30.0f);
            double d = me.distanceTo(t);
            if (d > 1.2) me.getMoveControl().setWantedPosition(t.getX(), t.getY(), t.getZ(), 1.15);
            if (d <= me.reach() && me.attackCooldown <= 0 && me.level() instanceof ServerLevel sl) {
                me.swing(InteractionHand.MAIN_HAND);
                me.doHurtTarget(sl, t);
                me.attackCooldown = 20;
            }
        }
    }

    /** 갑판 위를 오간다. */
    class DeckWanderGoal extends Goal {
        private Vec3 goal = Vec3.ZERO;
        private int time;

        DeckWanderGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            GhostSailorEntity me = GhostSailorEntity.this;
            if (me.getTarget() != null || me.getRandom().nextInt(50) != 0 || !(me.level() instanceof ServerLevel sl)) return false;
            ShipEntity s = me.ship(sl, me.onShip);
            if (s == null) s = me.ship(sl, me.homeShip);
            if (s == null) return false;
            List<BlockPos> spots = s.deckSpots();
            if (spots.isEmpty()) return false;
            BlockPos l = spots.get(me.getRandom().nextInt(spots.size()));
            this.goal = s.toWorld(l.getX(), l.getY(), l.getZ());
            return true;
        }

        @Override
        public void start() {
            this.time = 0;
        }

        @Override
        public boolean canContinueToUse() {
            GhostSailorEntity me = GhostSailorEntity.this;
            return me.getTarget() == null && this.time < 80 && me.position().distanceToSqr(this.goal) > 1.0;
        }

        @Override
        public void tick() {
            this.time++;
            GhostSailorEntity.this.getMoveControl().setWantedPosition(this.goal.x, this.goal.y, this.goal.z, 0.7);
        }
    }

    // ------------------------------------------------------------------ 저장

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (this.homeShip != null) out.putIntArray("HomeShip", net.minecraft.core.UUIDUtil.uuidToIntArray(this.homeShip));
        if (this.onShip != null) out.putIntArray("OnShip", net.minecraft.core.UUIDUtil.uuidToIntArray(this.onShip));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        in.getIntArray("HomeShip").filter(a -> a.length == 4).ifPresent(a -> this.homeShip = net.minecraft.core.UUIDUtil.uuidFromIntArray(a));
        in.getIntArray("OnShip").filter(a -> a.length == 4).ifPresent(a -> this.onShip = net.minecraft.core.UUIDUtil.uuidFromIntArray(a));
    }

}
