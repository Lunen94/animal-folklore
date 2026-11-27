package com.example.animalfolklore.norse;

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
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LightningBolt;

/**
 * 토르 (북유럽) — 번개를 부르는 망치 묠니르를 든 천둥의 신. 사방신급 중립, 체력 1300 · 방어 18 · 공격 22. 네더 어딘가의 콜로세움에 있다.
 * 호전적이라 말을 걸면 싸울지 묻는다(예 → 결투, 아니오 → 그대로 중립, 다시 말하면 또 묻는다).
 * 결투: 5초마다 상대 곁에 번개, 8초마다 묠니르를 던져 맞힌다(12 피해 + 크게 밀침), 체력이 절반 아래면 번개가 둘. 번개에는 다치지 않는다.
 * 쓰러뜨리면 묠니르를 떨어뜨린다 — 그것을 가지고 오딘에게 가면 자격 있는 자로 인정받는다.
 */
public class ThorEntity extends DuelBoss {
    private int bolt = 100, hammer = 160;

    public ThorEntity(EntityType<? extends ThorEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.BLUE);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(1300, 18, 22, 0.3);
    }

    @Override
    protected String key() {
        return "thor";
    }

    private void strike(ServerLevel level, double x, double y, double z) {
        LightningBolt b = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.EVENT);
        if (b == null) return;
        b.snapTo(x, y, z);
        level.addFreshEntity(b);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level) || !this.dueling()) return;
        LivingEntity t = this.getTarget();
        if (t == null) return;
        if (--this.bolt <= 0) {
            this.bolt = 100;
            int n = this.getHealth() < this.getMaxHealth() * 0.5f ? 2 : 1;
            for (int i = 0; i < n; i++) this.strike(level, t.getX() + this.random.nextInt(3) - 1, t.getY(), t.getZ() + this.random.nextInt(3) - 1);
        }
        if (--this.hammer <= 0 && this.inRange(t, 3, 20)) {
            this.hammer = 160;
            this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            this.line(level, this.getEyePosition(), t.getEyePosition(), ParticleTypes.ELECTRIC_SPARK, 20);
            if (t.hurtServer(level, this.damageSources().mobAttack(this), 12.0f)) {
                t.knockback(2.0, this.getX() - t.getX(), this.getZ() - t.getZ());
                t.setDeltaMovement(t.getDeltaMovement().add(0, 0.5, 0));
            }
            this.playSound(SoundEvents.TRIDENT_THUNDER.value(), 2.0f, 1.0f);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_LIGHTNING) || source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) return false;
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.VINDICATOR_CELEBRATE;
    }

    @Override
    public float getVoicePitch() {
        return 0.6f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VINDICATOR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VINDICATOR_DEATH;
    }
}
