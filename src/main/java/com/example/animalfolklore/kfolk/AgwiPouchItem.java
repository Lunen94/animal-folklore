package com.example.animalfolklore.kfolk;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 아귀의 가죽 주머니 — 음식만 넣을 수 있는 꾸러미(번들과 같은 방식으로 넣고 꺼냄, 무게 1묶음).
 * 가방에 들고 있으면, 배고픔이 가득 차지 않았을 때 2초마다 안의 음식을 하나씩 저절로 꺼내 먹는다
 * (가득 차기 직전에도 먹으므로 낭비될 수 있다). 음식 성분(FOOD)이 있으면 다른 모드의 음식도 된다.
 */
public class AgwiPouchItem extends BundleItem {
    public AgwiPouchItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack pouch, Slot slot, ClickAction action, Player player) {
        ItemStack other = slot.getItem();
        if (action == ClickAction.SECONDARY && !other.isEmpty() && !Kfolk.isFood(other)) return false;
        return super.overrideStackedOnOther(pouch, slot, action, player);
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack pouch, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access) {
        if (!other.isEmpty() && !Kfolk.isFood(other)) return false;
        return super.overrideOtherStackedOnMe(pouch, other, slot, action, player, access);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.animalfolklore.agwi_pouch.0").withStyle(ChatFormatting.GOLD));
        tooltip.accept(Component.translatable("tooltip.animalfolklore.agwi_pouch.1").withStyle(ChatFormatting.GRAY));
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.tickCount % 40 != 0 || !player.getFoodData().needsFood() || player.isCreative()) return;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack pouch = inv.getItem(i);
            if (!(pouch.getItem() instanceof AgwiPouchItem)) continue;
            BundleContents contents = pouch.get(DataComponents.BUNDLE_CONTENTS);
            if (contents == null || contents.isEmpty()) continue;
            int pick = -1;
            for (int j = 0; j < contents.size(); j++) {
                if (Kfolk.isFood(contents.getItemUnsafe(j))) { pick = j; break; }
            }
            if (pick < 0) continue;
            BundleContents.Mutable rebuilt = new BundleContents.Mutable(BundleContents.EMPTY);
            ItemStack meal = ItemStack.EMPTY;
            for (int j = 0; j < contents.size(); j++) {
                ItemStack s = contents.getItemUnsafe(j).copy();
                if (j == pick) {
                    meal = s.split(1);
                    if (s.isEmpty()) continue;
                }
                rebuilt.tryInsert(s);
            }
            pouch.set(DataComponents.BUNDLE_CONTENTS, rebuilt.toImmutable());
            ItemStack left = meal.finishUsingItem(player.level(), player);
            if (!left.isEmpty() && !ItemStack.isSameItem(left, meal) && !player.getInventory().add(left)) player.drop(left, false);
            return;
        }
    }
}
