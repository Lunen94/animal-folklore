package com.example.animalfolklore.uelite;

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
 * 알르고이 코르코이 (몽골) — 고비 사막 모래 속에 산다는 핏빛 거대 벌레. 상급 엘리트 적대, 체력 230 · 방어 12 · 공격 15. 사막에 나온다.
 * 평소에는 모래 속에 숨어 보이지 않고 거의 다치지 않는다. 8블록 안에 누가 오면 솟아오른다. 4초마다 3~12블록 떨어진 상대에게
 * 독액을 뿜고(4 피해 + 독 Ⅱ 4초), 5초마다 몸에서 전기를 내뿜어 3블록 안을 감전시킨다(6 피해 + 마비 1겹). 드롭: 붉은 벌레 가죽.
 */
public class DeathWormEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_BURIED = SynchedEntityData.defineId(DeathWormEntity.class, EntityDataSerializers.BOOLEAN);
    private int spit = 60, shock = 100;

    public DeathWormEntity(EntityType<? extends DeathWormEntity> type, Level level) {
        super(type, level);
        this.xpReward = 40;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 230.0).add(Attributes.ARMOR, 10.0)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0).add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 14.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_BURIED, true);
    }

    public boolean buried() {
        return this.entityData.get(DATA_BURIED);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean isImmobile() {
        return super.isImmobile() || this.buried();
    }

    private void surface(ServerLevel level) {
        this.entityData.set(DATA_BURIED, false);
        this.setInvisible(false);
        level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.SAND.defaultBlockState()),
                this.getX(), this.getY() + 0.5, this.getZ(), 60, 0.8, 0.5, 0.8, 0.1);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SAND_BREAK, SoundSource.HOSTILE, 2.0f, 0.5f);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.buried()) {
            this.setInvisible(true);
            if (this.tickCount % 10 == 0) {
                Player p = level.getNearestPlayer(this, 8.0);
                if (p != null && !p.isCreative() && !p.isSpectator()) {
                    this.surface(level);
                    this.setTarget(p);
                } else if (this.random.nextInt(4) == 0) {
                    level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.FALLING_DUST, net.minecraft.world.level.block.Blocks.SAND.defaultBlockState()),
                            this.getX(), this.getY() + 0.2, this.getZ(), 3, 0.4, 0.1, 0.4, 0.0);
                }
            }
            return;
        }
        LivingEntity t = this.getTarget();
        if (t == null) return;
        double d = this.distanceToSqr(t);
        if (--this.spit <= 0 && d > 3 * 3 && d < 12 * 12 && this.hasLineOfSight(t)) {
            this.spit = 80;
            Vec3 a = this.getEyePosition(), b = t.getEyePosition();
            for (int i = 0; i <= 10; i++) {
                Vec3 p = a.lerp(b, i / 10.0);
                level.sendParticles(ParticleTypes.ITEM_SLIME, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0.0);
            }
            t.hurtServer(level, this.damageSources().mobProjectile(this, this), com.example.animalfolklore.combat.Patterns.weak(this));
            t.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0), this);   // 독 I
            this.playSound(SoundEvents.LLAMA_SPIT, 1.5f, 0.5f);
        }
        if (--this.shock <= 0 && d < 4 * 4) {
            this.shock = 100;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.5, this.getZ(), 40, 1.5, 0.5, 1.5, 0.3);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.0), e -> e != this)) {
                e.hurtServer(level, this.damageSources().indirectMagic(this, this), com.example.animalfolklore.combat.Patterns.weak(this));
                e.addEffect(new MobEffectInstance(ModEffects.PARALYSIS, 120, 0), this);
            }
            this.playSound(SoundEvents.LIGHTNING_BOLT_IMPACT, 1.0f, 1.6f);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.buried()) {
            if (source.getEntity() instanceof Player) this.surface(level);
            amount *= 0.2f;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putBoolean("Buried", this.buried());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.entityData.set(DATA_BURIED, in.getBooleanOr("Buried", true));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.buried() ? null : SoundEvents.SILVERFISH_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.4f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SILVERFISH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SILVERFISH_DEATH;
    }
}
