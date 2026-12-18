package com.example.animalfolklore.legend;

import java.util.UUID;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 켈피 (스코틀랜드 설화) — 강가·호숫가에 나타나는 아름다운 검은 말. 올라타면 가죽이 손에 들러붙어 내릴 수 없고, 그대로 물속 깊이 뛰어들어
 * 사람을 빠뜨린다. 하지만 그 <b>굴레</b>를 손에 넣은 자는 켈피를 부린다. 엘리트급.
 * <ul>
 *   <li>강·늪·바닷가에 나온다. 평소엔 얌전히 풀을 뜯고 <b>먼저 덤비지 않는다</b> (맞으면 걷어차고 문다, 12).</li>
 *   <li><b>올라타 보라고 유혹한다</b>: 빈손으로 우클릭하면 탈 수 있지만, 3초 뒤 <b>손이 들러붙어 내릴 수 없다</b>. 켈피는 가장 가까운 물로 달려가
 *       바닥까지 가라앉는다. 탄 채로 <b>세 번 때리면</b> 떨쳐 낼 수 있다 (20초가 지나도 떨어진다).</li>
 *   <li>물속에서는 1초마다 체력 1을 회복한다.</li>
 *   <li><b>켈피의 굴레</b>(켈피를 쓰러뜨리면 나옴)를 들고 다른 켈피를 우클릭하면 <b>길들인다</b>. 길들인 켈피는 주인만 태우고,
 *       땅과 물속을 빠르게 달리며(바라보는 쪽으로 잠수), 타고 있는 동안 물속에서 숨을 쉴 수 있다.</li>
 * </ul>
 */
public class KelpieEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_TAMED = SynchedEntityData.defineId(KelpieEntity.class, EntityDataSerializers.BOOLEAN);
    /** 주인 UUID (빈 문자열 = 없음). 클라이언트도 "내가 조종자인지" 알아야 움직일 수 있어서 동기화한다. */
    private static final EntityDataAccessor<String> DATA_OWNER = SynchedEntityData.defineId(KelpieEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> DATA_STICKY = SynchedEntityData.defineId(KelpieEntity.class, EntityDataSerializers.BOOLEAN);

    private @Nullable UUID stuckRider;
    private int lureTicks;
    private int stuckTicks;
    private int struggle;
    private @Nullable BlockPos water;

    public KelpieEntity(EntityType<? extends KelpieEntity> type, Level level) {
        super(type, level);
        this.xpReward = 30;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 100.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 10.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
                .add(Attributes.STEP_HEIGHT, 1.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TAMED, false);
        builder.define(DATA_OWNER, "");
        builder.define(DATA_STICKY, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3, true) {
            @Override
            public boolean canUse() {
                return !KelpieEntity.this.isVehicle() && !KelpieEntity.this.isTamed() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !KelpieEntity.this.isVehicle() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.7) {
            @Override
            public boolean canUse() {
                return !KelpieEntity.this.isVehicle() && super.canUse();
            }
        });
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return !KelpieEntity.this.isTamed() && !KelpieEntity.this.isVehicle() && super.canUse();
            }
        });
    }

    private @Nullable UUID ownerId() {
        String s = this.entityData.get(DATA_OWNER);
        if (s.isEmpty()) return null;
        try { return UUID.fromString(s); } catch (IllegalArgumentException e) { return null; }
    }

    private void setOwnerId(@Nullable UUID id) {
        this.entityData.set(DATA_OWNER, id == null ? "" : id.toString());
    }

    public boolean isTamed() {
        return this.entityData.get(DATA_TAMED);
    }

    public boolean isSticky() {
        return this.entityData.get(DATA_STICKY);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return !this.isTamed() && !this.isVehicle() && super.removeWhenFarAway(dist);
    }

    // ---- 올라타기 · 길들이기 ----

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (this.isTamed()) {
            if (player.getUUID().equals(this.ownerId()) && !this.isVehicle() && !player.isSecondaryUseActive()) {
                if (!this.level().isClientSide()) player.startRiding(this);
                return InteractionResult.SUCCESS;
            }
            return super.mobInteract(player, hand);
        }
        if (held.is(LegendRegistry.KELPIE_BRIDLE.get()) && !this.isVehicle()) {
            if (this.level() instanceof ServerLevel level) {
                held.consume(1, player);
                this.entityData.set(DATA_TAMED, true);
                this.setOwnerId(player.getUUID());
                this.setTarget(null);
                this.setPersistenceRequired();
                this.setHealth(this.getMaxHealth());
                level.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 1.6, this.getZ(), 8, 0.5, 0.3, 0.5, 0.0);
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.HORSE_EAT, SoundSource.NEUTRAL, 1.0f, 0.8f);
                player.displayClientMessage(Component.translatable("message.animalfolklore.kelpie.tamed").withStyle(ChatFormatting.AQUA), true);
            }
            return InteractionResult.SUCCESS;
        }
        if (held.isEmpty() && !this.isVehicle() && this.getTarget() == null) {
            if (this.level() instanceof ServerLevel) {
                player.startRiding(this);
                this.lureTicks = 60;
                this.struggle = 0;
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        if (this.isTamed() && this.getFirstPassenger() instanceof Player p && p.getUUID().equals(this.ownerId())) return p;
        return null;
    }

    @Override
    protected void tickRidden(Player player, Vec3 travel) {
        super.tickRidden(player, travel);
        this.setYRot(player.getYRot());
        this.yRotO = this.getYRot();
        this.setXRot(player.getXRot() * 0.5f);
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
        if (player.tickCount % 40 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 60, 0, true, false));
        }
    }

    /** 앞(W)은 바라보는 쪽, 물속에서는 위아래도 바라보는 쪽으로. */
    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travel) {
        float strafe = player.xxa * 0.5f, up = 0.0f, forward = 0.0f;
        if (player.zza != 0.0f) {
            forward = 1.0f;
            if (this.isInWater()) {
                float pitch = player.getXRot() * Mth.DEG_TO_RAD;
                forward = Mth.cos(pitch);
                up = -Mth.sin(pitch);
            }
            if (player.zza < 0.0f) {
                forward *= -0.4f;
                up *= -0.4f;
            }
        }
        return new Vec3(strafe, up, forward);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        float speed = (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * (this.isInWater() ? 1.6f : 1.1f);
        return player.isSprinting() ? speed * 1.4f : speed;
    }

    @Override
    public void travel(Vec3 input) {
        if (this.getControllingPassenger() != null && this.isInWater()) {
            this.setNoGravity(true);
            this.moveRelative(this.getSpeed() * 0.5f, input);
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.85));
            return;
        }
        this.setNoGravity(false);
        super.travel(input);
    }

    // ---- 들러붙어 물속으로 ----

    private @Nullable BlockPos findWater(ServerLevel level) {
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        BlockPos at = this.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-16, -4, -16), at.offset(16, 2, 16))) {
            if (level.getFluidState(p).is(FluidTags.WATER) && level.getFluidState(p.below()).is(FluidTags.WATER)) {
                double d = p.distSqr(at);
                if (d < bestD) { bestD = d; best = p.immutable(); }
            }
        }
        return best;
    }

    private void release(ServerLevel level, boolean thrown) {
        this.entityData.set(DATA_STICKY, false);
        this.stuckRider = null;
        this.stuckTicks = 0;
        Entity rider = this.getFirstPassenger();
        this.ejectPassengers();
        if (thrown && rider instanceof LivingEntity l) {
            l.push(0, 0.6, 0);
            l.hurtMarked = true;
            this.setTarget(l);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.isInWater() && this.tickCount % 20 == 0 && !this.isTamed()) this.heal(1.0f);
        if (this.isTamed()) return;

        Entity rider = this.getFirstPassenger();
        if (rider != null && !this.isSticky() && this.lureTicks > 0 && --this.lureTicks == 0) {
            // 손이 들러붙는다
            this.entityData.set(DATA_STICKY, true);
            this.stuckRider = rider.getUUID();
            this.stuckTicks = 400;
            this.water = this.findWater(level);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.HORSE_ANGRY, SoundSource.HOSTILE, 1.5f, 0.6f);
            if (rider instanceof ServerPlayer p) {
                p.displayClientMessage(Component.translatable("message.animalfolklore.kelpie.stuck").withStyle(ChatFormatting.DARK_AQUA), true);
            }
        }
        if (!this.isSticky()) return;

        // 내려도 다시 들러붙는다
        if (rider == null && this.stuckRider != null) {
            Entity e = level.getEntity(this.stuckRider);
            if (e instanceof LivingEntity l && l.isAlive() && l.distanceToSqr(this) < 5 * 5) {
                l.startRiding(this, true, true);
            } else {
                this.release(level, false);
                return;
            }
        }
        if (--this.stuckTicks <= 0) {
            this.release(level, true);
            return;
        }
        // 물로 달려가 바닥까지 가라앉는다
        if (this.isInWater()) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.8, 1, 0.8).add(0, -0.08, 0));
            if (this.tickCount % 10 == 0) level.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, this.getX(), this.getY() + 1, this.getZ(), 6, 0.5, 0.5, 0.5, 0.0);
        } else if (this.water != null && this.tickCount % 5 == 0) {
            this.getNavigation().moveTo(this.water.getX() + 0.5, this.water.getY(), this.water.getZ() + 0.5, 1.6);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isSticky() && source.getEntity() != null && source.getEntity() == this.getFirstPassenger()) {
            // 탄 채로 세 번 때리면 떨쳐 낸다
            if (++this.struggle >= 3) {
                this.release(level, true);
                if (source.getEntity() instanceof ServerPlayer p) {
                    p.displayClientMessage(Component.translatable("message.animalfolklore.kelpie.free").withStyle(ChatFormatting.GOLD), true);
                }
            }
            return super.hurtServer(level, source, amount);
        }
        if (this.isTamed() && source.getEntity() != null && source.getEntity().getUUID().equals(this.ownerId())) return false;
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) this.playSound(SoundEvents.HORSE_ANGRY, 1.0f, 0.7f);
        return hit;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Tamed", this.isTamed());
        if (this.ownerId() != null) output.putString("Owner", this.ownerId().toString());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(DATA_TAMED, input.getBooleanOr("Tamed", false));
        String o = input.getStringOr("Owner", "");
        this.setOwnerId(o.isEmpty() ? null : UUID.fromString(o));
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

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.8f;
    }
}
