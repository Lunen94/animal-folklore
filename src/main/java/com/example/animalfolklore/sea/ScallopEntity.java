package com.example.animalfolklore.sea;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 가리비: 평소엔 바닥에 가만히 있다가, 가끔(놀라면 자주) 껍데기를 탁 닫아 물을 뿜으며 튀어 오른다.
 */
public class ScallopEntity extends AbstractFish {
    /** 마지막으로 껍데기를 닫은 tickCount (렌더러가 여닫는 동작에 쓴다). */
    private static final EntityDataAccessor<Integer> CLAP_TICK = SynchedEntityData.defineId(ScallopEntity.class, EntityDataSerializers.INT);
    private int clapCooldown = 40;

    public ScallopEntity(EntityType<? extends ScallopEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CLAP_TICK, -100);
    }

    public int getClapTick() {
        return this.entityData.get(CLAP_TICK);
    }

    @Override
    protected boolean canRandomSwim() {
        return false;   // 물고기처럼 돌아다니지 않는다
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide() || !this.isInWater()) return;
        Player near = this.level().getNearestPlayer(this, 5.0);
        boolean scared = near != null || this.getLastHurtByMob() != null && this.tickCount - this.getLastHurtByMobTimestamp() < 100;
        if (--this.clapCooldown > 0) return;
        this.clapCooldown = scared ? 12 + this.random.nextInt(14) : 80 + this.random.nextInt(160);
        Vec3 dir;
        if (near != null) {
            dir = this.position().subtract(near.position()).multiply(1, 0, 1);
            if (dir.lengthSqr() < 1.0e-4) dir = new Vec3(1, 0, 0);
            dir = dir.normalize();
        } else {
            double a = this.random.nextDouble() * Math.PI * 2;
            dir = new Vec3(Math.cos(a), 0, Math.sin(a));
        }
        double power = scared ? 0.45 : 0.25;
        this.setDeltaMovement(this.getDeltaMovement().add(dir.x * power, 0.18 + this.random.nextDouble() * 0.1, dir.z * power));
        this.setYRot((float) (Math.atan2(dir.z, dir.x) * 180.0 / Math.PI) - 90.0f);
        this.yBodyRot = this.getYRot();
        this.entityData.set(CLAP_TICK, this.tickCount);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SHULKER_CLOSE, SoundSource.NEUTRAL, 0.35f, 1.7f + this.random.nextFloat() * 0.3f);
    }

    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(SeaRegistry.SCALLOP_BUCKET.get());
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.TROPICAL_FISH_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.TROPICAL_FISH_HURT;
    }

    @Override
    protected SoundEvent getFlopSound() {
        return SoundEvents.TROPICAL_FISH_FLOP;
    }
}
