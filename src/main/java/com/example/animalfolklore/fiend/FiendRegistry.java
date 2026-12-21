package com.example.animalfolklore.fiend;

import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModItems;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 사흉(四凶) 재료로 만드는 특수 아이템 (사용자 결정 2026-12-21).
 * 도철 항아리: 손에 들면 둘레 16블록 아이템·경험치를 빨아들인다. 궁기의 약탈장갑: 손 칸 장신구, 때린 적의 이로운 효과를 빼앗는다.
 */
public final class FiendRegistry {
    private FiendRegistry() {}

    public static final DeferredItem<TaotieJarItem> TAOTIE_JAR = ModItems.ITEMS.registerItem("taotie_jar", TaotieJarItem::new,
            p -> p.stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    public static final DeferredItem<TooltipItem> QIONGQI_GAUNTLET = ModItems.ITEMS.registerItem("qiongqi_plunder_gauntlet",
            p -> new TooltipItem(p, "qiongqi_plunder_gauntlet", 3), p -> p.stacksTo(1).rarity(Rarity.EPIC).fireResistant());

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(TAOTIE_JAR, QIONGQI_GAUNTLET);
    }

    public static void init(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(TaotieJarItem::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(FiendEvents::onDamaged);
    }
}
