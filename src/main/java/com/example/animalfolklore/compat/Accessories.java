package com.example.animalfolklore.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModList;

/**
 * 장신구 착용 확인. Curios가 있으면 해당 장신구 칸을 보고,
 * 없으면 왼손(보조 손)에 들고 있을 때 낀 것으로 친다.
 */
public final class Accessories {
    private static final boolean CURIOS = ModList.get().isLoaded("curios");

    private Accessories() {}

    /** 자동 시험용: 장신구 칸(없으면 왼손)에 끼운다. */
    public static void wearForTest(Player player, String slot, net.minecraft.world.item.ItemStack stack) {
        if (CURIOS) CuriosCompat.wear(player, slot, stack);
        else player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, stack);
    }

    public static boolean isWearing(Player player, String slot, Item item) {
        if (CURIOS) {
            return CuriosCompat.isWearing(player, slot, item);
        }
        return player.getOffhandItem().is(item);
    }

    /** 장신구 칸(Curios가 있으면)이나 가방 어디든 그 아이템이 든 스택. 없으면 빈 스택. */
    public static net.minecraft.world.item.ItemStack find(Player player, String slot, Item item) {
        if (CURIOS) {
            var s = CuriosCompat.find(player, slot, item);
            if (!s.isEmpty()) return s;
        }
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i).is(item)) return inv.getItem(i);
        }
        return net.minecraft.world.item.ItemStack.EMPTY;
    }

    /** Curios 장신구 칸에 낀 것만 (영혼 노리개). */
    public static net.minecraft.world.item.ItemStack findWorn(Player player, String slot, Item item) {
        return CURIOS ? CuriosCompat.find(player, slot, item) : net.minecraft.world.item.ItemStack.EMPTY;
    }
}
