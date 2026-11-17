package com.example.animalfolklore.sea;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * 인어 (일본 닝교·동아시아 인어 설화): 바다 위 작은 섬(인어 섬) 둘레에 사는 중립 생물.
 * <ul>
 *   <li>섬 둘레를 헤엄치다가, 가끔 물가 바위나 모래 위로 올라와 앉아 쉰다.</li>
 *   <li><b>물고기</b>를 건네면 받아먹고 선물을 준다: 인어의 눈물(진주)·프리즈머린·앵무조개 껍데기, 아주 드물게 바다의 심장. 한 마리마다 1분에 한 번.</li>
 *   <li>때리면 물보라를 일으키며 달아나고 곁의 인어들도 함께 숨는다. 인어를 죽이면 바다의 원한(불운 10분)을 받는다.</li>
 * </ul>
 */
public class MermaidEntity extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> DATA_SITTING = SynchedEntityData.defineId(MermaidEntity.class, EntityDataSerializers.BOOLEAN);
    private BlockPos home;
    private Vec3 swimTo;
    private int retarget;
    private int sitTicks;
    private int giftCooldown;
    private int fleeTicks;
    private Vec3 fleeFrom;

    public MermaidEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 3;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SITTING, false);
    }

    public void setHome(BlockPos home) {
        this.home = home.immutable();
    }

    public boolean isSitting() {
        return this.entityData.get(DATA_SITTING);
    }

    public boolean isFleeing() {
        return this.fleeTicks > 0;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (this.home != null) out.putLong("Home", this.home.asLong());
        out.putInt("GiftCooldown", this.giftCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        in.getLong("Home").ifPresent(h -> this.home = BlockPos.of(h));
        this.giftCooldown = in.getIntOr("GiftCooldown", 0);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return false;
    }

    private static boolean isFish(ItemStack stack) {
        return stack.is(ItemTags.FISHES) || stack.is(SeaRegistry.MACKEREL_RAW.get()) || stack.is(SeaRegistry.SPANISH_MACKEREL_RAW.get())
                || stack.is(SeaRegistry.TUNA_RAW.get()) || stack.is(SeaRegistry.PRAWN_RAW.get()) || stack.is(SeaRegistry.SCALLOP_RAW.get())
                || stack.is(SeaRegistry.MACKEREL_COOKED.get()) || stack.is(SeaRegistry.SPANISH_MACKEREL_COOKED.get()) || stack.is(SeaRegistry.TUNA_COOKED.get());
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!isFish(stack) || this.isFleeing()) return super.mobInteract(player, hand);
        if (!(this.level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        if (this.giftCooldown > 0) {
            level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 1.2, this.getZ(), 4, 0.2, 0.2, 0.2, 0.01);
            return InteractionResult.CONSUME;   // 배부르다
        }
        stack.consume(1, player);
        this.giftCooldown = 1200;
        this.playSound(SoundEvents.DOLPHIN_EAT, 1.0f, 1.3f);
        level.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 1.4, this.getZ(), 5, 0.4, 0.3, 0.4, 0.0);
        float r = this.random.nextFloat();
        ItemStack gift;
        if (r < 0.35f) gift = new ItemStack(SeaMobs.MERMAID_TEAR.get());
        else if (r < 0.60f) gift = new ItemStack(Items.PRISMARINE_CRYSTALS, 1 + this.random.nextInt(3));
        else if (r < 0.80f) gift = new ItemStack(Items.PRISMARINE_SHARD, 1 + this.random.nextInt(3));
        else if (r < 0.92f) gift = new ItemStack(Items.NAUTILUS_SHELL);
        else if (r < 0.98f) gift = new ItemStack(Items.TURTLE_SCUTE);
        else gift = new ItemStack(Items.HEART_OF_THE_SEA);
        Vec3 toward = player.position().subtract(this.position()).normalize().scale(0.25);
        ItemEntity drop = new ItemEntity(level, this.getX(), this.getY() + 1.0, this.getZ(), gift, toward.x, 0.25, toward.z);
        level.addFreshEntity(drop);
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypes.DROWN)) return false;
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && source.getEntity() != null) {
            this.startFleeing(source.getEntity());
            for (MermaidEntity other : level.getEntitiesOfClass(MermaidEntity.class, this.getBoundingBox().inflate(24.0))) {
                if (other != this) other.startFleeing(source.getEntity());
            }
            level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.8, this.getZ(), 30, 0.6, 0.5, 0.6, 0.3);
        }
        return hurt;
    }

    private void startFleeing(Entity from) {
        this.fleeTicks = 200;
        this.fleeFrom = from.position();
        this.entityData.set(DATA_SITTING, false);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (source.getEntity() instanceof Player p && !this.level().isClientSide()) {
            p.addEffect(new MobEffectInstance(MobEffects.UNLUCK, 12000, 0));   // 바다의 원한
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.home == null) this.home = this.blockPosition();
        if (this.giftCooldown > 0) this.giftCooldown--;
        boolean water = this.isInWater();
        this.setNoGravity(water);

        if (this.fleeTicks > 0) {
            this.fleeTicks--;
            if (water && this.fleeFrom != null) {
                Vec3 away = this.position().subtract(this.fleeFrom).multiply(1, 0, 1);
                if (away.lengthSqr() < 1.0e-3) away = new Vec3(1, 0, 0);
                this.swim(this.position().add(away.normalize().scale(6)).add(0, -2, 0), 0.22);
            }
            if (this.fleeTicks == 0 && this.fleeFrom != null && level.getNearestPlayer(this, 12.0) != null) {
                level.sendParticles(ParticleTypes.BUBBLE, this.getX(), this.getY() + 0.5, this.getZ(), 30, 0.4, 0.5, 0.4, 0.1);
                this.discard();   // 깊이 숨어 버린다
            }
            return;
        }

        if (this.isSitting()) {
            this.setDeltaMovement(Vec3.ZERO);
            Player p = level.getNearestPlayer(this, 10.0);
            if (p != null) this.getLookControl().setLookAt(p, 20, 20);
            if (--this.sitTicks <= 0 || water) {
                this.entityData.set(DATA_SITTING, false);
                Vec3 off = this.findWaterNear(this.blockPosition(), 3);
                if (off != null) this.setDeltaMovement(off.subtract(this.position()).normalize().scale(0.3).add(0, 0.2, 0));
            }
            return;
        }

        if (!water) {
            // 물 밖에 있으면 가장 가까운 물로 돌아간다
            Vec3 w = this.findWaterNear(this.blockPosition(), 6);
            if (w != null && this.onGround()) this.setDeltaMovement(w.subtract(this.position()).normalize().scale(0.25).add(0, 0.25, 0));
            return;
        }

        if (--this.retarget <= 0 || this.swimTo == null || this.position().distanceToSqr(this.swimTo) < 1.0) {
            this.retarget = 80 + this.random.nextInt(100);
            double a = this.random.nextDouble() * Math.PI * 2, r = 6 + this.random.nextDouble() * 10;
            this.swimTo = new Vec3(this.home.getX() + Math.cos(a) * r, level.getSeaLevel() - 1.5 - this.random.nextDouble() * 4, this.home.getZ() + Math.sin(a) * r);
        }
        this.swim(this.swimTo, 0.09);

        // 물가 바위·모래 위로 올라와 앉는다
        if (this.random.nextInt(200) == 0 && this.getY() > level.getSeaLevel() - 2.5) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos side = BlockPos.containing(this.getX(), level.getSeaLevel(), this.getZ()).relative(d);
                if (level.getBlockState(side.below()).isFaceSturdy(level, side.below(), Direction.UP)
                        && level.getBlockState(side).isAir() && level.getBlockState(side.above()).isAir()) {
                    this.setPos(side.getX() + 0.5, side.getY(), side.getZ() + 0.5);
                    this.setYRot(d.getOpposite().toYRot());
                    this.setYBodyRot(this.getYRot());
                    this.entityData.set(DATA_SITTING, true);
                    this.sitTicks = 300 + this.random.nextInt(400);
                    this.playSound(SoundEvents.DOLPHIN_JUMP, 0.6f, 1.4f);
                    break;
                }
            }
        }
    }

    private Vec3 findWaterNear(BlockPos at, int r) {
        BlockPos best = null;
        double bd = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-r, -2, -r), at.offset(r, 1, r))) {
            if (this.level().getFluidState(p).is(FluidTags.WATER) && this.level().getFluidState(p.below()).is(FluidTags.WATER)) {
                double d = p.distSqr(at);
                if (d < bd) { bd = d; best = p.immutable(); }
            }
        }
        return best == null ? null : Vec3.atCenterOf(best);
    }

    private void swim(Vec3 to, double speed) {
        Vec3 d = to.subtract(this.position());
        if (d.lengthSqr() < 0.04) return;
        Vec3 want = d.normalize().scale(speed);
        Vec3 next = this.position().add(want.scale(3));
        if (!this.level().getFluidState(BlockPos.containing(next.x, next.y + 0.3, next.z)).is(FluidTags.WATER)) {
            want = new Vec3(-want.z, Math.min(0, want.y), want.x);   // 뭍에 부딪히면 옆으로 돈다
        }
        Vec3 cur = this.getDeltaMovement();
        this.setDeltaMovement(cur.add(want.subtract(cur).scale(0.2)));
        float yaw = (float) (Mth.atan2(want.z, want.x) * Mth.RAD_TO_DEG) - 90.0f;
        this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 10));
        this.setYBodyRot(this.getYRot());
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isFleeing() ? null : SeaMobs.MERMAID_HUM.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 300;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.DOLPHIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.DOLPHIN_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.3f;
    }

}
