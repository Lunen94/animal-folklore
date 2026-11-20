package com.example.animalfolklore.midboss;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.entity.BulgasariEntity;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 사방신의 중간보스: 필방(주작)·불가사리(백호)·라이주(청룡)·아스피도켈론(현무).
 * 중간보스마다 그 사방신의 혼에 들어가는 핵심 재료를 하나씩 떨군다.
 */
public final class MidbossRegistry {
    private MidbossRegistry() {}

    public static final ResourceKey<DamageType> BIFANG_FIRE = ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("bifang_fire"));

    /** 필방: 외다리 불새. 몸통 히트박스 1.6 x 3.6 (모델을 1.6배로 키워 그린다). */
    public static final DeferredHolder<EntityType<?>, EntityType<BifangEntity>> BIFANG =
            ModEntities.ENTITY_TYPES.registerEntityType("bifang", BifangEntity::new, MobCategory.MONSTER,
                    b -> b.sized(1.6f, 3.6f).eyeHeight(3.2f).fireImmune().clientTrackingRange(12));

    // ---- 사방신 혼의 핵심 재료 ----
    public static final DeferredItem<TooltipItem> BIFANG_FLAME_FEATHER = core("bifang_flame_feather");
    public static final DeferredItem<TooltipItem> BULGASARI_IRON_HEART = core("bulgasari_iron_heart");
    public static final DeferredItem<TooltipItem> RAIJU_THUNDER_ORB = core("raiju_thunder_orb");
    public static final DeferredItem<TooltipItem> EARTH_TURTLE_CARAPACE = core("earth_turtle_carapace");

    public static final DeferredItem<SpawnEggItem> BIFANG_EGG = ModItems.ITEMS.registerItem("bifang_spawn_egg",
            p -> new SpawnEggItem(p.spawnEgg(BIFANG.get())));

    private static DeferredItem<TooltipItem> core(String name) {
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, 2), p -> p.rarity(Rarity.RARE));
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(BIFANG_EGG, BIFANG_FLAME_FEATHER, BULGASARI_IRON_HEART, RAIJU_THUNDER_ORB, EARTH_TURTLE_CARAPACE);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(BIFANG.get(), BifangEntity.createAttributes().build()));
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
                e.accept(BIFANG_EGG);
            } else if (e.getTabKey() == CreativeModeTabs.INGREDIENTS) {
                e.accept(BIFANG_FLAME_FEATHER);
                e.accept(BULGASARI_IRON_HEART);
                e.accept(RAIJU_THUNDER_ORB);
                e.accept(EARTH_TURTLE_CARAPACE);
            }
        });
        NeoForge.EVENT_BUS.addListener(BulgasariEntity::onDeath);   // 불가사리: 불이 아니면 쓰러지지 않는다
    }
}
