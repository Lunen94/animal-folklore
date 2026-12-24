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
import com.example.animalfolklore.peril.PerilBoss;
import net.minecraft.world.BossEvent;

/** 네더 북유럽 보스 공통 (체력바·낙하 피해 없음·불에 타지 않음은 등록에서). 쿨타임 도우미. */
public abstract class NorseBoss extends PerilBoss implements com.example.animalfolklore.kelite.EliteVisual {
    /** 큰 기술을 준비하는 중 (모델이 자세를 잡는다). */
    private static final EntityDataAccessor<Boolean> DATA_ACT = SynchedEntityData.defineId(NorseBoss.class, EntityDataSerializers.BOOLEAN);
    private float act, actO;

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ACT, false);
    }

    protected void setAct(boolean on) {
        if (this.entityData.get(DATA_ACT) != on) this.entityData.set(DATA_ACT, on);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) return;
        this.actO = this.act;
        boolean on = this.entityData.get(DATA_ACT);
        this.act = on ? Math.min(1.0f, this.act + 0.12f) : Math.max(0.0f, this.act - 0.3f);   // 천천히 들고 빠르게 내리친다
    }

    @Override
    public float visualAct(float partial) {
        float a = net.minecraft.util.Mth.lerp(partial, this.actO, this.act);
        return a * a * (3.0f - 2.0f * a);
    }

    protected NorseBoss(EntityType<? extends Monster> type, Level level, BossEvent.BossBarColor color) {
        super(type, level, color);
        this.xpReward = 200;
        this.setPersistenceRequired();
    }

    protected static AttributeSupplier.Builder base(double hp, double armor, double atk, double speed) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, hp).add(Attributes.ARMOR, armor).add(Attributes.ATTACK_DAMAGE, atk)
                .add(Attributes.MOVEMENT_SPEED, speed).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 64.0).add(Attributes.STEP_HEIGHT, 1.5);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return false;
    }

    /** 상대와의 거리(블록)가 lo~hi 이고 보이는가. */
    protected boolean inRange(@Nullable LivingEntity t, double lo, double hi) {
        if (t == null || !t.isAlive()) return false;
        double d = this.distanceToSqr(t);
        return d >= lo * lo && d <= hi * hi && this.hasLineOfSight(t);
    }

    protected void line(ServerLevel level, Vec3 a, Vec3 b, net.minecraft.core.particles.ParticleOptions p, int n) {
        for (int i = 0; i <= n; i++) {
            Vec3 q = a.lerp(b, i / (double) n);
            level.sendParticles(p, q.x, q.y, q.z, 1, 0.05, 0.05, 0.05, 0.0);
        }
    }

    protected int countNear(ServerLevel level, EntityType<?> type, double r) {
        return level.getEntities(type, this.getBoundingBox().inflate(r), e -> e.isAlive()).size();
    }

    protected void summonMinion(ServerLevel level, EntityType<? extends Mob> type, LivingEntity target) {
        Mob m = type.create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
        if (m == null) return;
        double a = this.random.nextDouble() * Math.PI * 2;
        m.snapTo(this.getX() + Math.cos(a) * 3, this.getY(), this.getZ() + Math.sin(a) * 3, this.random.nextFloat() * 360, 0);
        m.setTarget(target);
        level.addFreshEntity(m);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.getX(), m.getY() + 1.0, m.getZ(), 15, 0.3, 0.6, 0.3, 0.02);
    }
}
