package com.example.animalfolklore.craft;

import com.example.animalfolklore.item.TooltipItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 뇌수의 번개구슬 완드: 좌클릭은 {@link SkyEvents#swing}, 우클릭은 둘레 10칸 번개 (5초에 한 번). */
public class ThunderWandItem extends TooltipItem {
    public static final int NOVA_COOLDOWN = 100;

    public ThunderWandItem(Properties properties) {
        super(properties, "thunder_orb_wand", 3);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) return InteractionResult.FAIL;
        if (level instanceof ServerLevel server && player instanceof ServerPlayer sp) SkyEvents.nova(server, sp, stack, hand);
        player.getCooldowns().addCooldown(stack, NOVA_COOLDOWN);
        return InteractionResult.SUCCESS;
    }
}
