package com.example.animalfolklore.item;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** 설명 줄(tooltip.animalfolklore.<아이템>.0, .1, ...)을 보여 주는 아이템. */
public class TooltipItem extends Item {
    private final String key;
    private final int lines;

    public TooltipItem(Properties properties, String name, int lines) {
        super(properties);
        this.key = "tooltip.animalfolklore." + name + ".";
        this.lines = lines;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        for (int i = 0; i < this.lines; i++) {
            tooltip.accept(Component.translatable(this.key + i).withStyle(i == 0 ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        }
        com.example.animalfolklore.gear.DamageRules.tooltip(stack, tooltip);
    }
}
