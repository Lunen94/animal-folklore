package com.example.animalfolklore.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 먹으면 최대 체력이 늘어나는 음식 (산삼·천도복숭아·불로장생 영약). 그 출처를 다 먹었으면 먹을 수 없다. */
public class LifeFoodItem extends TooltipItem {
    private final LifeBonus.Source source;

    public LifeFoodItem(Properties properties, String name, LifeBonus.Source source) {
        super(properties, name, 3);
        this.source = source;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        // 다 늘린 뒤에는 다쳤을 때만 회복으로 먹는다. 진기는 재료이기도 해서 두 번 먹지 못하게 한다
        if (LifeBonus.isMaxed(player, this.source) && (this.source.max == 1 || player.getHealth() >= player.getMaxHealth())) {
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendSystemMessage(Component.translatable("message.animalfolklore.life_maxed",
                        Component.translatable("life_source.animalfolklore." + this.source.id)).withStyle(ChatFormatting.GRAY), true);
            }
            return InteractionResult.FAIL;
        }
        return super.use(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            LifeBonus.eat(player, this.source, stack);
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
