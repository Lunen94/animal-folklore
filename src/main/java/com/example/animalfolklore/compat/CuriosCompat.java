package com.example.animalfolklore.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import top.theillusivec4.curios.api.CuriosApi;

/** Curios가 설치돼 있을 때만 불리는 클래스 (Curios 클래스를 여기서만 참조한다). */
final class CuriosCompat {
    private CuriosCompat() {}

    /** 자동 시험용. */
    static void wear(Player player, String slot, net.minecraft.world.item.ItemStack stack) {
        CuriosApi.getCuriosInventory(player).ifPresent(h -> {
            if (h.getStacksHandler(slot).isEmpty()) h.reset();   // 가짜 플레이어는 접속을 거치지 않아 칸이 비어 있다
            h.setEquippedCurio(slot, 0, stack);
        });
    }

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

    /** 해당 칸에서 그 아이템이 든 스택 (없으면 빈 스택). 스택을 고치면 장신구 칸의 것이 바뀐다. */
    static net.minecraft.world.item.ItemStack find(Player player, String slot, Item item) {
        return CuriosApi.getCuriosInventory(player).flatMap(inv -> inv.getStacksHandler(slot))
                .map(handler -> {
                    var stacks = handler.getStacks();
                    for (int i = 0; i < stacks.getSlots(); i++) {
                        if (stacks.getStackInSlot(i).is(item)) return stacks.getStackInSlot(i);
                    }
                    return net.minecraft.world.item.ItemStack.EMPTY;
                }).orElse(net.minecraft.world.item.ItemStack.EMPTY);
    }
}
