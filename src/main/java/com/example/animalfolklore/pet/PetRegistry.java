package com.example.animalfolklore.pet;

import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** 영혼 노리개와 영물 (사방신·기린 + 소형 화서·불가사리·라이주·갓파). */
public final class PetRegistry {
    private PetRegistry() {}

    public static final DeferredItem<SpiritNorigaeItem> SPIRIT_NORIGAE = ModItems.ITEMS.registerItem("spirit_norigae", SpiritNorigaeItem::new,
            p -> p.stacksTo(1).rarity(Rarity.RARE).fireResistant());

    private static final Map<SpiritKind, DeferredHolder<EntityType<?>, EntityType<SpiritPetEntity>>> TYPES = new EnumMap<>(SpiritKind.class);

    static {
        reg(SpiritKind.VERMILION, 0.9f, 0.9f);
        reg(SpiritKind.BLACK_TORTOISE, 1.6f, 1.0f);
        reg(SpiritKind.WHITE_TIGER, 1.2f, 1.4f);
        reg(SpiritKind.AZURE_DRAGON, 1.0f, 1.0f);
        reg(SpiritKind.QILIN, 1.3f, 2.0f);
        reg(SpiritKind.FIRE_RAT, 0.6f, 0.5f);
        reg(SpiritKind.BULGASARI, 1.0f, 1.2f);
        reg(SpiritKind.RAIJU, 0.6f, 0.5f);
        reg(SpiritKind.KAPPA, 0.6f, 1.4f);
    }

    private static void reg(SpiritKind kind, float w, float h) {
        TYPES.put(kind, ModEntities.ENTITY_TYPES.registerEntityType("spirit_" + kind.id, (t, l) -> new SpiritPetEntity(t, l, kind), MobCategory.MISC,
                b -> b.sized(w, h).passengerAttachments(h * 0.95f).clientTrackingRange(10).updateInterval(1).fireImmune()));
    }

    public static EntityType<SpiritPetEntity> type(SpiritKind kind) {
        return TYPES.get(kind).get();
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(SPIRIT_NORIGAE);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            for (var t : TYPES.values()) e.put(t.get(), SpiritPetEntity.createAttributes().build());
        });
        modBus.addListener((RegisterPayloadHandlersEvent e) -> e.registrar("1").playToServer(SpiritSelectPayload.TYPE, SpiritSelectPayload.CODEC, SpiritSelectPayload::handle));
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) e.accept(SPIRIT_NORIGAE);
        });
        NeoForge.EVENT_BUS.addListener(PetManager::onDeath);
        NeoForge.EVENT_BUS.addListener(PetManager::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(PetManager::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(PetManager::onLogout);
        NeoForge.EVENT_BUS.addListener(PetManager::onChangeDimension);
    }
}
