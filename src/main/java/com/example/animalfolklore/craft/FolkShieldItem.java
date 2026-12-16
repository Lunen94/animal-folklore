package com.example.animalfolklore.craft;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** 설명 줄이 붙은 방패 (막기 동작은 blocks_attacks 컴포넌트, 반격은 {@link CraftEvents#onShieldBlock}). */
public class FolkShieldItem extends ShieldItem {
    private final String key;
    private final int lines;

    public FolkShieldItem(Properties properties, String name, int lines) {
        super(properties);
        this.key = "tooltip.animalfolklore." + name + ".";
        this.lines = lines;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        for (int i = 0; i < this.lines; i++) {
            tooltip.accept(Component.translatable(this.key + i).withStyle(i == 0 ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        }
    }
}
