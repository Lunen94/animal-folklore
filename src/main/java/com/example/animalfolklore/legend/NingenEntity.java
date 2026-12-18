package com.example.animalfolklore.legend;

import com.example.animalfolklore.registry.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 닌겐 (남극 바다 괴담, 2000년대 일본 인터넷) — 포경선 선원들이 얼음 바다에서 봤다는 하얗고 매끈한 거대한 사람 모양. 처음엔 빙산인 줄 알았는데
 * 눈과 입이 있었다고 한다. 엘리트급 적대.
 * <ul>
 *   <li>차가운·얼어붙은 깊은 바다에서 배를 타거나 헤엄치는 사람 곁에 나온다 (밤).</li>
 *   <li><b>빙산인 척</b>: 처음엔 눈을 감고 수면에 떠 있다. 14블록 안에 오거나 맞으면 눈을 뜨고 다가온다.</li>
 *   <li><b>끌어내리는 손</b> (4블록): 피해 8, 배에서 끌어내리고 속박 3초, 물속으로 잡아당긴다.</li>
 *   <li><b>냉기의 숨</b> (10초마다, 16블록): 상대 둘레 반지름 4의 수면을 얼려(곧 녹는 얼음) 배를 가두고, 얼어붙음 5초 + 구속 II 4초.</li>
 *   <li>물 밖으로는 나오지 않는다. 40초 동안 상대가 없으면 다시 빙산인 척한다.</li>
 * </ul>
 */
public class NingenEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_AWAKE = SynchedEntityData.defineId(NingenEntity.class, EntityDataSerializers.BOOLEAN);
    private int grabCooldown = 40;
    private int breathCooldown = 120;
    private int calmTicks;

    public NingenEntity(EntityType<? extends NingenEntity> type, Level level) {
        super(type, level);
        this.xpReward = 35;
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 130.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.ARMOR_TOUGHNESS, 1.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_AWAKE, false);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    public boolean isAwake() {
        return this.entityData.get(DATA_AWAKE);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return dist > 128 * 128;
    }

    private void wake(ServerLevel level) {
        this.calmTicks = 0;
        if (this.isAwake()) return;
        this.entityData.set(DATA_AWAKE, true);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), LegendRegistry.NINGEN_CALL.get(), SoundSource.HOSTILE, 4.0f, 1.0f);
        level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 4, this.getZ(), 60, 1.0, 1.0, 1.0, 0.05);
    }

    private static boolean wet(LivingEntity e) {
        return e.isInWater() || e.getVehicle() instanceof net.minecraft.world.entity.vehicle.boat.AbstractBoat
                || e.level().getFluidState(e.blockPosition().below()).is(FluidTags.WATER);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        LivingEntity t = this.getTarget();

        // 머리만 물 위로: 눈높이를 수면 조금 위에 맞춘다
        double wantY = level.getSeaLevel() - 3.6;
        double vy = Mth.clamp((wantY - this.getY()) * 0.08, -0.15, 0.15);
        Vec3 h = Vec3.ZERO;
        if (this.isAwake() && t != null && t.isAlive() && wet(t)) {
            Vec3 to = t.position().subtract(this.position()).multiply(1, 0, 1);
            if (to.lengthSqr() > 3.0 * 3.0) h = to.normalize().scale(0.14);
            this.getLookControl().setLookAt(t, 20.0f, 20.0f);
            this.setYRot((float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90.0f);
            this.yBodyRot = this.getYRot();
        }
        // 물 밖으로는 나가지 않는다
        BlockPos ahead = BlockPos.containing(this.getX() + h.x * 10, level.getSeaLevel() - 1, this.getZ() + h.z * 10);
        if (!level.getFluidState(ahead).is(FluidTags.WATER)) h = Vec3.ZERO;
        this.setDeltaMovement(h.x, vy, h.z);

        if (!this.isAwake()) {
            Player near = level.getNearestPlayer(this, 14.0);
            if (near != null && !near.isCreative() && !near.isSpectator()) {
                this.setTarget(near);
                this.wake(level);
            }
            return;
        }
        if (t == null || !t.isAlive()) {
            if (++this.calmTicks > 800) this.entityData.set(DATA_AWAKE, false);
            return;
        }
        this.calmTicks = 0;
        double d = this.position().multiply(1, 0, 1).distanceToSqr(t.position().multiply(1, 0, 1));
        if (--this.grabCooldown <= 0 && d < 4.0 * 4.0) {
            this.grabCooldown = 120;   // 약패턴 6초
            this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            if (t.isPassenger()) t.stopRiding();
            if (com.example.animalfolklore.combat.Patterns.hitWeak(level, this, t)) {
                t.addEffect(new MobEffectInstance(ModEffects.BINDING, 60, 0), this);
                t.setDeltaMovement(t.getDeltaMovement().add(0, -0.7, 0));
                t.hurtMarked = true;
            }
            level.playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 2.0f, 0.6f);
            level.sendParticles(ParticleTypes.SPLASH, t.getX(), t.getY() + 1, t.getZ(), 40, 0.6, 0.6, 0.6, 0.2);
        }
        if (--this.breathCooldown <= 0 && d < 16.0 * 16.0) {
            this.breathCooldown = 200;
            this.frostBreath(level, t);
        }
    }

    /** 상대 둘레 수면을 얼린다 (곧 녹는 얼음). */
    private void frostBreath(ServerLevel level, LivingEntity t) {
        level.playSound(null, this.getX(), this.getY() + 4, this.getZ(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.HOSTILE, 3.0f, 0.5f);
        Vec3 mouth = this.getEyePosition();
        Vec3 to = t.getEyePosition().subtract(mouth);
        for (int i = 1; i <= 12; i++) {
            Vec3 p = mouth.add(to.scale(i / 12.0));
            level.sendParticles(ParticleTypes.SNOWFLAKE, p.x, p.y, p.z, 4, 0.3, 0.3, 0.3, 0.02);
        }
        int surface = level.getSeaLevel() - 1;
        BlockPos c = BlockPos.containing(t.getX(), surface, t.getZ());
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-4, 0, -4), c.offset(4, 0, 4))) {
            if (p.distSqr(c) > 16.5) continue;
            if (level.getBlockState(p).is(Blocks.WATER) && level.getFluidState(p).isSource() && level.getBlockState(p.above()).isAir()) {
                level.setBlockAndUpdate(p, Blocks.FROSTED_ICE.defaultBlockState());
                level.scheduleTick(p.immutable(), Blocks.FROSTED_ICE, 100 + this.random.nextInt(60));
            }
        }
        t.setTicksFrozen(Math.min(t.getTicksRequiredToFreeze() + 100, t.getTicksFrozen() + 100));
        t.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 1), this);
        com.example.animalfolklore.combat.Patterns.hitWeak(level, this, t);   // 약패턴 피해
        if (t instanceof ServerPlayer p) {
            p.displayClientMessage(Component.translatable("message.animalfolklore.ningen.frost").withStyle(ChatFormatting.AQUA), true);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypes.DROWN) || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.FREEZE)) return false;
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && !this.isAwake()) {
            if (source.getEntity() instanceof LivingEntity l) this.setTarget(l);
            this.wake(level);
        }
        return hurt;
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Awake", this.isAwake());
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(DATA_AWAKE, input.getBooleanOr("Awake", false));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.isAwake() ? LegendRegistry.NINGEN_CALL.get() : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.GLASS_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GLASS_BREAK;
    }
}
