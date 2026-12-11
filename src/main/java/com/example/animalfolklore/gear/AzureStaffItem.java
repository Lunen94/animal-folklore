package com.example.animalfolklore.gear;

import com.example.animalfolklore.item.TooltipItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

/** 청룡 지팡이: 우클릭을 누르고 있는 동안(최대 3초) 청룡의 브레스. 끝나면 12초 쿨다운 (AzureStaff). */
public class AzureStaffItem extends TooltipItem {
    private static final int USE = 72000;

    public AzureStaffItem(Properties p) {
        super(p, "azure_dragon_staff", 3);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        player.startUsingItem(hand);
        if (!level.isClientSide()) level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.6f, 1.5f);
        return InteractionResult.CONSUME;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return USE;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (!(level instanceof ServerLevel) || !(entity instanceof ServerPlayer p)) return;
        int used = USE - remaining;
        AzureStaff.breath(p, used, used % AzureStaff.BREATH_INTERVAL == 1);
        if (used >= AzureStaff.BREATH_TICKS) {
            finish(p, stack);
            p.stopUsingItem();
        }
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!level.isClientSide() && entity instanceof ServerPlayer p) finish(p, stack);
        return true;
    }

    private static void finish(ServerPlayer p, ItemStack stack) {
        p.getCooldowns().addCooldown(stack, AzureStaff.BREATH_COOLDOWN);
        stack.hurtAndBreak(3, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
    }
}
