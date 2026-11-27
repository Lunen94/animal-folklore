package com.example.animalfolklore.kfolk;

import com.example.animalfolklore.nightfolk.NightfolkRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 손각시 (한국) — 혼례를 치르지 못하고 죽은 처녀귀신. 일반급 적대, 체력 18.
 * 흐느끼며 다가오고, 노리는 상대와 4~14블록 떨어져 있으면 6초마다 그 등 뒤로 짧게 옮겨 온다.
 * 몽달귀신이 12블록 안에 있으면 공격이 1.5배. 드롭: 손각시의 붉은 댕기.
 */
public class SonGaksiEntity extends LovelornGhostEntity {
    private int blinkCooldown = 80;

    public SonGaksiEntity(EntityType<? extends SonGaksiEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 18.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected EntityType<? extends LovelornGhostEntity> partnerType() {
        return KfolkRegistry.MONGDAL.get();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level) || this.isWedding()) return;
        if (this.tickCount % 6 == 0) level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 0.2, this.getZ(), 1, 0.2, 0.1, 0.2, 0.0);
        LivingEntity target = this.getTarget();
        if (--this.blinkCooldown > 0 || target == null || !target.isAlive()) return;
        double d = this.distanceToSqr(target);
        if (d < 4 * 4 || d > 14 * 14) return;
        Vec3 back = target.getViewVector(1.0f).multiply(1, 0, 1).normalize().scale(-1.8);
        BlockPos spot = BlockPos.containing(target.getX() + back.x, target.getY(), target.getZ() + back.z);
        for (int dy = 1; dy >= -2; dy--) {
            BlockPos p = spot.above(dy);
            if (level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)
                    && level.noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(Vec3.atBottomCenterOf(p)))) {
                level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 1.0, this.getZ(), 14, 0.3, 0.6, 0.3, 0.03);
                this.teleportTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
                this.getNavigation().stop();
                level.playSound(null, this.getX(), this.getY(), this.getZ(), NightfolkRegistry.EGG_GHOST_WEEP.get(), SoundSource.HOSTILE, 1.0f, 1.15f);
                break;
            }
        }
        this.blinkCooldown = 120;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (!this.partnerNear()) return super.doHurtTarget(level, target);
        var attr = this.getAttribute(Attributes.ATTACK_DAMAGE);
        double base = attr.getBaseValue();
        attr.setBaseValue(base * 1.5);
        boolean hit = super.doHurtTarget(level, target);
        attr.setBaseValue(base);
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return NightfolkRegistry.EGG_GHOST_WEEP.get();
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.15f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VEX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VEX_DEATH;
    }
}
