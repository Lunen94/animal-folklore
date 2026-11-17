package com.example.animalfolklore.sea;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * 떼 지어 헤엄치는 바닷물고기: 고등어·삼치·참치·대하.
 * 참치는 커서 양동이로 뜰 수 없고, 무리가 작다(최대 3).
 */
public class SeaFishEntity extends AbstractSchoolingFish {
    public SeaFishEntity(EntityType<? extends SeaFishEntity> type, Level level) {
        super(type, level);
    }

    private boolean big() {
        return this.getType() == SeaRegistry.TUNA.get();
    }

    @Override
    public ItemStack getBucketItemStack() {
        Item bucket = SeaRegistry.bucketFor(this.getType());
        return bucket == null ? ItemStack.EMPTY : new ItemStack(bucket);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (SeaRegistry.bucketFor(this.getType()) == null && player.getItemInHand(hand).is(Items.WATER_BUCKET)) {
            return InteractionResult.PASS;   // 참치는 양동이에 안 들어간다
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public int getMaxSchoolSize() {
        return big() ? 3 : this.getType() == SeaRegistry.PRAWN.get() ? 10 : 8;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return big() ? SoundEvents.SALMON_AMBIENT : SoundEvents.COD_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return big() ? SoundEvents.SALMON_DEATH : SoundEvents.COD_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return big() ? SoundEvents.SALMON_HURT : SoundEvents.COD_HURT;
    }

    @Override
    protected SoundEvent getFlopSound() {
        return big() ? SoundEvents.SALMON_FLOP : SoundEvents.COD_FLOP;
    }
}
