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
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * 켄타우로스 (그리스) — 말의 몸에 사람의 상반신을 가진 사냥꾼. 엘리트 중립, 체력 110 · 방어 5 · 공격 10. 평원·숲에 산다.
 * 건드리면 싸운다: 6~16블록에서는 1.5초마다 활을 쏘고, 5블록 안으로 들어오면 뒤로 물러나 거리를 벌리며, 10초마다 한 번 내달려 들이받는다.
 * 드롭: 켄타우로스의 말털, 낮은 확률로 활 마법부여 책.
 */
public class CentaurEntity extends PathfinderMob {
    private int shot = 30, charge = 200, charging;

    public CentaurEntity(EntityType<? extends CentaurEntity> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 110.0).add(Attributes.ARMOR, 5.0)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 9.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.4).add(Attributes.FOLLOW_RANGE, 32.0).add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive()) return;
        this.getLookControl().setLookAt(t, 30.0f, 30.0f);
        double d = this.distanceToSqr(t);
        if (this.charging > 0) {
            this.charging--;
            this.getNavigation().moveTo(t, 1.9);
            if (d < 2.5 * 2.5) {
                this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                this.doHurtTarget(level, t);
                t.knockback(1.0, this.getX() - t.getX(), this.getZ() - t.getZ());
                this.charging = 0;
            }
            return;
        }
        if (--this.charge <= 0 && d < 20 * 20) {
            this.charge = 200;
            this.charging = 40;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.HORSE_ANGRY, SoundSource.HOSTILE, 1.2f, 0.9f);
            return;
        }
        if (this.tickCount % 10 == 0) {
            if (d < 5 * 5) {
                Vec3 away = this.position().subtract(t.position()).multiply(1, 0, 1).normalize().scale(8);
                this.getNavigation().moveTo(this.getX() + away.x, this.getY(), this.getZ() + away.z, 1.4);
            } else if (d > 16 * 16) {
                this.getNavigation().moveTo(t, 1.1);
            } else {
                this.getNavigation().stop();
            }
        }
        if (--this.shot <= 0 && d > 3 * 3 && d < 24 * 24 && this.hasLineOfSight(t)) {
            this.shot = 30;
            ItemStack bow = new ItemStack(Items.BOW);
            AbstractArrow arrow = ProjectileUtil.getMobArrow(this, new ItemStack(Items.ARROW), 1.0f, bow);
            double dx = t.getX() - this.getX(), dz = t.getZ() - this.getZ();
            double dy = t.getY(0.33) - arrow.getY();
            arrow.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.2, dz, 1.7f, 6.0f);
            arrow.setBaseDamage(4.0);
            level.addFreshEntity(arrow);
            this.playSound(SoundEvents.SKELETON_SHOOT, 1.0f, 0.8f);
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.HORSE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.HORSE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.HORSE_DEATH;
    }
}
