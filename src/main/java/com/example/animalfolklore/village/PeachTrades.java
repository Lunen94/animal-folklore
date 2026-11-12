package com.example.animalfolklore.village;

import com.example.animalfolklore.registry.ModItems;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.BasicItemListing;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

/**
 * 천도복숭아 거래 (중반의 최대 체력 출처):
 * 농부 장인(5단계)이 에메랄드 24개에 1개(재고 2), 떠돌이 상인이 드물게 에메랄드 32개에 1개(재고 1).
 */
public final class PeachTrades {
    private PeachTrades() {}

    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (VillagerProfession.FARMER.equals(event.getType())) {
            event.getTrades().get(5).add(new BasicItemListing(24, new ItemStack(ModItems.PEACH_OF_IMMORTALITY.get()), 2, 30, 0.05f));
        }
    }

    public static void onWandererTrades(WandererTradesEvent event) {
        event.getRareTrades().add(new BasicItemListing(32, new ItemStack(ModItems.PEACH_OF_IMMORTALITY.get()), 1, 20, 0.05f));
    }
}
