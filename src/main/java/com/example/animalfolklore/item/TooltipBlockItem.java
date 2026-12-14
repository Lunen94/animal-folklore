package com.example.animalfolklore.item;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

/** 설명 줄이 붙는 블록 아이템 (TooltipItem 과 같은 키: tooltip.animalfolklore.<이름>.<줄>). */
public class TooltipBlockItem extends BlockItem {
    private final String key;
    private final int lines;

    public TooltipBlockItem(Block block, Properties properties, String name, int lines) {
        super(block, properties);
        this.key = "tooltip.animalfolklore." + name + ".";
        this.lines = lines;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        for (int i = 0; i < this.lines; i++) {
            tooltip.accept(Component.translatable(this.key + i).withStyle(i == 0 ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        }
    }
}
