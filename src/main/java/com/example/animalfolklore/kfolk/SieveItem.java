package com.example.animalfolklore.kfolk;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** 체 (구멍이 많은 체). 쓰면 앞으로 던진다. 암팽이(야광귀)는 바닥의 체를 보면 구멍을 세느라 꼼짝하지 않는다. */
public class SieveItem extends Item {
    public SieveItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            player.drop(stack.split(1), false, true);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SCAFFOLDING_PLACE, SoundSource.PLAYERS, 0.8f, 1.3f);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.animalfolklore.sieve.0").withStyle(ChatFormatting.GOLD));
        tooltip.accept(Component.translatable("tooltip.animalfolklore.sieve.1").withStyle(ChatFormatting.GRAY));
    }
}
