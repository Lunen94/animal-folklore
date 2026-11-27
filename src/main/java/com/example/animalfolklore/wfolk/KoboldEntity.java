package com.example.animalfolklore.wfolk;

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
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.world.item.Items;

/**
 * 코볼트 (독일) — 광산에 사는 장난꾸러기 정령 (광물 코발트의 이름이 이 요정에서 왔다는 이야기가 있다). 일반급 적대, 체력 12.
 * 땅속 깊은 곳(Y 40 아래)에 나온다. 4~14블록 떨어진 상대에게 3초마다 돌을 던진다(2 피해). 가까우면 곡괭이로 친다.
 * 드롭: 푸른 광석 부스러기(파란 염료로 만들 수 있다).
 */
public class KoboldEntity extends Monster {
    private int throwCooldown = 40;

    public KoboldEntity(EntityType<? extends KoboldEntity> type, Level level) {
        super(type, level);
        this.xpReward = 4;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 12.0).add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, 2.0).add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {

    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        LivingEntity t = this.getTarget();
        if (--this.throwCooldown > 0 || t == null || !t.isAlive()) return;
        double d = this.distanceToSqr(t);
        if (d < 4 * 4 || d > 14 * 14 || !this.hasLineOfSight(t)) return;
        this.throwCooldown = 60;
        this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        Vec3 a = this.getEyePosition(), b = t.getEyePosition();
        for (int i = 0; i <= 8; i++) {
            Vec3 p = a.lerp(b, i / 8.0).add(0, Math.sin(i / 8.0 * Math.PI) * 0.8, 0);
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new net.minecraft.world.item.ItemStack(Items.COBBLESTONE)), p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        t.hurtServer(level, this.damageSources().mobProjectile(this, this), 2.0f);
        level.playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.STONE_HIT, SoundSource.HOSTILE, 1.0f, 1.0f);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.PIGLIN_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.5f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PIGLIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PIGLIN_DEATH;
    }
}
