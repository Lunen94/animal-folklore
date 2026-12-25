package com.example.animalfolklore.craft;

import com.example.animalfolklore.item.TooltipItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 필방의 불깃 부채: 좌클릭은 {@link GuardianLineEvents#fanShot}, 우클릭은 불꽃 소용돌이 (10초에 한 번). */
public class BifangFanItem extends TooltipItem {
    public static final int VORTEX_COOLDOWN = 200;

    public BifangFanItem(Properties properties) {
        super(properties, "bifang_flame_fan", 3);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) return InteractionResult.FAIL;
        if (level instanceof ServerLevel server && player instanceof ServerPlayer sp) GuardianLineEvents.vortex(server, sp, stack, hand);
        player.getCooldowns().addCooldown(stack, VORTEX_COOLDOWN);
        return InteractionResult.SUCCESS;
    }
}
