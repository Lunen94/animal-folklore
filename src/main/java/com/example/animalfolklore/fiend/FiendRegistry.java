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
 * 도철 항아리(아이템·경험치 흡수), 궁기의 약탈장갑(손 칸, 버프 빼앗기), 혼돈의 구멍(들고 다니는 간이 포탈), 도올의 엄니 탈(머리 칸, 난훈).
 * 완성 아이템은 순임금을 부르는 사흉의 증표로 치지 않는다 (사용자 결정).
 */
public final class FiendRegistry {
    private FiendRegistry() {}

    public static final DeferredItem<TaotieJarItem> TAOTIE_JAR = ModItems.ITEMS.registerItem("taotie_jar", TaotieJarItem::new,
            p -> p.stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    public static final DeferredItem<TooltipItem> QIONGQI_GAUNTLET = ModItems.ITEMS.registerItem("qiongqi_plunder_gauntlet",
            p -> new TooltipItem(p, "qiongqi_plunder_gauntlet", 3), p -> p.stacksTo(1).rarity(Rarity.EPIC).fireResistant());

    public static final DeferredItem<HundunHoleItem> HUNDUN_HOLE = ModItems.ITEMS.registerItem("hundun_hole", HundunHoleItem::new,
            p -> p.stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    public static final DeferredItem<TooltipItem> TAOWU_MASK = ModItems.ITEMS.registerItem("taowu_tusk_mask",
            p -> new TooltipItem(p, "taowu_tusk_mask", 4), p -> p.stacksTo(1).rarity(Rarity.EPIC).fireResistant());

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(TAOTIE_JAR, QIONGQI_GAUNTLET, HUNDUN_HOLE, TAOWU_MASK);
    }

    public static void init(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(TaotieJarItem::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(FiendEvents::onDamaged);
        NeoForge.EVENT_BUS.addListener(TaowuRage::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(TaowuRage::onDamagePre);
        NeoForge.EVENT_BUS.addListener(TaowuRage::onDamagePost);
    }
}
