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

    public static boolean isWearing(Player player, String slot, Item item) {
        if (CURIOS) {
            return CuriosCompat.isWearing(player, slot, item);
        }
        return player.getOffhandItem().is(item);
    }
}
