package com.example.animalfolklore.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import top.theillusivec4.curios.api.CuriosApi;

/** Curios가 설치돼 있을 때만 불리는 클래스 (Curios 클래스를 여기서만 참조한다). */
final class CuriosCompat {
    private CuriosCompat() {}

    /** 해당 칸(예: "necklace")의 활성화된 자리에 아이템을 끼고 있는가. */
    static boolean isWearing(Player player, String slot, Item item) {
        return CuriosApi.getCuriosInventory(player).flatMap(inv -> inv.getStacksHandler(slot))
                .map(handler -> {
                    var stacks = handler.getStacks();
                    var active = handler.getActiveStates();
                    for (int i = 0; i < stacks.getSlots(); i++) {
                        if ((i >= active.size() || active.get(i)) && stacks.getStackInSlot(i).is(item)) {
                            return true;
                        }
                    }
                    return false;
                }).orElse(false);
    }
}
