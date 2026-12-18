package com.example.animalfolklore.kelite;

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

/**
 * 블랙 샥 (잉글랜드 동부) — 붉은 외눈이 이글거리는 송아지만 한 검은 개. 보는 사람에게 죽음을 예고한다고 한다. 엘리트 적대, 체력 120 · 방어 4 · 공격 11.
 * 안개 낀 밤 평원·늪에 나온다. 발소리가 나지 않는다. 노리는 상대가 이쪽을 보지 않으면 6초마다 등 뒤 3블록으로 옮겨 오고,
 * 그때 상대는 어둠 3초. 드롭: 블랙 샥의 그림자 털.
 */
public class BlackShuckEntity extends Monster {
    private int stalk = 80;

    public BlackShuckEntity(EntityType<? extends BlackShuckEntity> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 110.0).add(Attributes.ARMOR, 4.0)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0).add(Attributes.MOVEMENT_SPEED, 0.33)
                .add(Attributes.ATTACK_DAMAGE, 10.0).add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        LivingEntity t = this.getTarget();
        if (--this.stalk > 0 || t == null || !t.isAlive()) return;
        double d = this.distanceToSqr(t);
        Vec3 look = t.getViewVector(1.0f).multiply(1, 0, 1).normalize();
        Vec3 to = this.position().subtract(t.position()).multiply(1, 0, 1).normalize();
        if (d < 5 * 5 || d > 24 * 24 || look.dot(to) > 0.5) return;
        Vec3 back = look.scale(-3.0);
        BlockPos spot = BlockPos.containing(t.getX() + back.x, t.getY(), t.getZ() + back.z);
        for (int dy = 1; dy >= -2; dy--) {
            BlockPos p = spot.above(dy);
            if (level.getBlockState(p.below()).isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP)
                    && level.noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(Vec3.atBottomCenterOf(p)))) {
                level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.6, this.getZ(), 15, 0.4, 0.4, 0.4, 0.01);
                this.teleportTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
                t.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0), this);
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.0f, 0.8f);
                break;
            }
        }
        this.stalk = 120;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.FOX_HURT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.4f;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FOX_DEATH;
    }
}
