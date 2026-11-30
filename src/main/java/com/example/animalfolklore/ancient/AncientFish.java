package com.example.animalfolklore.ancient;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

/**
 * 따뜻한 바다의 옛 생물.
 * <ul>
 *   <li>암모나이트: 감긴 껍데기를 지고 촉수를 늘어뜨린 채 물고기처럼 떠다닌다. 잡으면 살·껍데기·먹물.</li>
 *   <li>삼엽충: 바다 바닥에 붙어 지내며 가끔 조금씩 기어 옮긴다 (놀라면 자주). 잡으면 껍질.</li>
 * </ul>
 * 양동이로 뜨지는 못한다.
 */
public class AncientFish extends AbstractFish {
    private int crawl = 40;

    public AncientFish(EntityType<? extends AncientFish> type, Level level) {
        super(type, level);
    }

    public AncientKind kind() {
        return AncientKind.of(this.getType());
    }

    private boolean crawler() {
        return this.kind() == AncientKind.TRILOBITE;
    }

    @Override
    protected boolean canRandomSwim() {
        return !this.crawler();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide() || !this.crawler() || !this.isInWater()) return;
        if (--this.crawl > 0) return;
        Player near = this.level().getNearestPlayer(this, 4.0);
        this.crawl = near != null ? 10 + this.random.nextInt(10) : 60 + this.random.nextInt(120);
        Vec3 dir;
        if (near != null) {
            dir = this.position().subtract(near.position()).multiply(1, 0, 1);
            if (dir.lengthSqr() < 1.0e-4) dir = new Vec3(1, 0, 0);
            dir = dir.normalize();
        } else {
            double a = this.random.nextDouble() * Math.PI * 2;
            dir = new Vec3(Math.cos(a), 0, Math.sin(a));
        }
        double power = near != null ? 0.18 : 0.08;
        this.setDeltaMovement(this.getDeltaMovement().add(dir.x * power, -0.02, dir.z * power));
        this.setYRot((float) (Math.atan2(dir.z, dir.x) * 180.0 / Math.PI) - 90.0f);
        this.yBodyRot = this.getYRot();
    }

    @Override
    public ItemStack getBucketItemStack() {
        return ItemStack.EMPTY;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player.getItemInHand(hand).is(Items.WATER_BUCKET)) return InteractionResult.PASS;   // 양동이에 들어가지 않는다
        return super.mobInteract(player, hand);
    }

    /** 바닷물 속 (수면 아래). */
    public static boolean checkSpawn(EntityType<AncientFish> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return pos.getY() < level.getSeaLevel() && level.getFluidState(pos).is(FluidTags.WATER) && level.getFluidState(pos.above()).is(FluidTags.WATER);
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
