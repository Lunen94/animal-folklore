package com.example.animalfolklore.kfolk;

import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 한국 설화 일반급 11종 (신규 몹 구상안 1묶음): 손각시 · 몽달귀신 · 빗자루 도깨비 · 암팽이 · 아귀 · 장승 · 객귀 · 별주부
 * · 거대 지네 · 거대 구렁이 · 거대 두꺼비. 스폰·드롭·텍스처는 tools/kfolk_gen.py.
 */
public final class KfolkRegistry {
    private KfolkRegistry() {}

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> mob(String id, EntityType.EntityFactory<T> f, MobCategory c, float w, float h, float eye) {
        return ModEntities.ENTITY_TYPES.registerEntityType(id, f, c, b -> b.sized(w, h).eyeHeight(eye).clientTrackingRange(10));
    }

    public static final DeferredHolder<EntityType<?>, EntityType<SonGaksiEntity>> SON_GAKSI = mob("son_gaksi", SonGaksiEntity::new, MobCategory.MONSTER, 0.6f, 1.85f, 1.6f);
    public static final DeferredHolder<EntityType<?>, EntityType<MongdalEntity>> MONGDAL = mob("mongdal_ghost", MongdalEntity::new, MobCategory.MONSTER, 0.6f, 1.9f, 1.65f);
    public static final DeferredHolder<EntityType<?>, EntityType<BroomDokkaebiEntity>> BROOM = mob("broom_dokkaebi", BroomDokkaebiEntity::new, MobCategory.MONSTER, 0.5f, 1.2f, 0.9f);
    public static final DeferredHolder<EntityType<?>, EntityType<AmpaengiEntity>> AMPAENGI = mob("ampaengi", AmpaengiEntity::new, MobCategory.MONSTER, 0.5f, 0.95f, 0.75f);
    public static final DeferredHolder<EntityType<?>, EntityType<AgwiEntity>> AGWI = mob("agwi", AgwiEntity::new, MobCategory.MONSTER, 0.7f, 1.8f, 1.6f);
    public static final DeferredHolder<EntityType<?>, EntityType<JangseungEntity>> JANGSEUNG = mob("jangseung", JangseungEntity::new, MobCategory.MONSTER, 0.9f, 4.0f, 3.4f);
    public static final DeferredHolder<EntityType<?>, EntityType<GaekgwiEntity>> GAEKGWI = mob("gaekgwi", GaekgwiEntity::new, MobCategory.MONSTER, 0.6f, 1.8f, 1.6f);
    public static final DeferredHolder<EntityType<?>, EntityType<ByeoljubuEntity>> BYEOLJUBU = mob("byeoljubu", ByeoljubuEntity::new, MobCategory.CREATURE, 0.9f, 0.55f, 0.4f);
    public static final DeferredHolder<EntityType<?>, EntityType<GiantCentipedeEntity>> CENTIPEDE = mob("giant_centipede", GiantCentipedeEntity::new, MobCategory.MONSTER, 1.3f, 0.6f, 0.4f);
    public static final DeferredHolder<EntityType<?>, EntityType<GiantSerpentEntity>> SERPENT = mob("giant_serpent", GiantSerpentEntity::new, MobCategory.MONSTER, 1.2f, 0.8f, 0.6f);
    public static final DeferredHolder<EntityType<?>, EntityType<GiantToadEntity>> TOAD = mob("giant_toad", GiantToadEntity::new, MobCategory.MONSTER, 1.2f, 1.0f, 0.8f);

    // ---- 아이템 (몹 재료는 모두 일반급) ----
    private static DeferredItem<TooltipItem> material(String id, int lines) {
        return ModItems.ITEMS.registerItem(id, p -> new TooltipItem(p, id, lines));
    }
    public static final DeferredItem<TooltipItem> DAENGGI = material("son_gaksi_daenggi", 1);
    public static final DeferredItem<TooltipItem> GAT = material("mongdal_gat", 1);
    public static final DeferredItem<TooltipItem> TIED_KNOT = material("tied_knot", 2);
    public static final DeferredItem<TooltipItem> BROOM_TASSEL = material("broom_tassel", 2);
    public static final DeferredItem<AmpaengiShoeItem> AMPAENGI_SHOE = ModItems.ITEMS.registerItem("ampaengi_shoe", AmpaengiShoeItem::new);
    public static final DeferredHolder<EntityType<?>, EntityType<AmpaengiShoeProjectile>> SHOE_PROJECTILE =
            ModEntities.ENTITY_TYPES.registerEntityType("ampaengi_shoe", AmpaengiShoeProjectile::new, MobCategory.MISC,
                    b -> b.sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10));
    public static final DeferredItem<SieveItem> SIEVE = ModItems.ITEMS.registerItem("sieve", p -> new SieveItem(p.stacksTo(16)));
    public static final DeferredItem<AgwiPouchItem> AGWI_POUCH = ModItems.ITEMS.registerItem("agwi_pouch",
            p -> new AgwiPouchItem(p.stacksTo(1).component(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY)));
    /** 장승의 오래된 목재: 통나무처럼 세워 놓을 수 있고(축 방향), 석탄만큼 탄다. */
    public static final net.neoforged.neoforge.registries.DeferredBlock<net.minecraft.world.level.block.RotatedPillarBlock> JANGSEUNG_WOOD_BLOCK =
            com.example.animalfolklore.registry.ModBlocks.BLOCKS.registerBlock("jangseung_wood", net.minecraft.world.level.block.RotatedPillarBlock::new,
                    p -> p.mapColor(net.minecraft.world.level.material.MapColor.WOOD).strength(2.0f).sound(net.minecraft.world.level.block.SoundType.WOOD)
                            .ignitedByLava().instrument(net.minecraft.world.level.block.state.properties.NoteBlockInstrument.BASS));
    public static final DeferredItem<com.example.animalfolklore.item.TooltipBlockItem> JANGSEUNG_WOOD = ModItems.ITEMS.registerItem("jangseung_wood",
            p -> new com.example.animalfolklore.item.TooltipBlockItem(JANGSEUNG_WOOD_BLOCK.get(), p, "jangseung_wood", 2));
    /** 토끼 간: 토끼·잭알로프가 드물게 떨굼 (플레이어가 잡을 때). 별주부 심부름의 마지막 물건. */
    public static final DeferredItem<TooltipItem> RABBIT_LIVER = ModItems.ITEMS.registerItem("rabbit_liver", p -> new TooltipItem(
            p.food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(3).saturationModifier(0.3f).build()), "rabbit_liver", 2));   // 먹으면 허기 1.5칸 (효과 없음)
    public static final DeferredItem<TooltipItem> CENTIPEDE_FANG = material("giant_centipede_fang", 1);
    public static final DeferredItem<TooltipItem> SERPENT_SLOUGH = material("giant_serpent_slough", 1);
    public static final DeferredItem<TooltipItem> TOAD_VENOM = material("giant_toad_venom", 1);

    private static DeferredItem<SpawnEggItem> egg(String id, java.util.function.Supplier<? extends EntityType<? extends Mob>> type) {
        return ModItems.ITEMS.registerItem(id + "_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(type.get())));
    }
    public static final DeferredItem<SpawnEggItem> SON_GAKSI_EGG = egg("son_gaksi", SON_GAKSI);
    public static final DeferredItem<SpawnEggItem> MONGDAL_EGG = egg("mongdal_ghost", MONGDAL);
    public static final DeferredItem<SpawnEggItem> BROOM_EGG = egg("broom_dokkaebi", BROOM);
    public static final DeferredItem<SpawnEggItem> AMPAENGI_EGG = egg("ampaengi", AMPAENGI);
    public static final DeferredItem<SpawnEggItem> AGWI_EGG = egg("agwi", AGWI);
    public static final DeferredItem<SpawnEggItem> JANGSEUNG_EGG = egg("jangseung", JANGSEUNG);
    public static final DeferredItem<SpawnEggItem> GAEKGWI_EGG = egg("gaekgwi", GAEKGWI);
    public static final DeferredItem<SpawnEggItem> BYEOLJUBU_EGG = egg("byeoljubu", BYEOLJUBU);
    public static final DeferredItem<SpawnEggItem> CENTIPEDE_EGG = egg("giant_centipede", CENTIPEDE);
    public static final DeferredItem<SpawnEggItem> SERPENT_EGG = egg("giant_serpent", SERPENT);
    public static final DeferredItem<SpawnEggItem> TOAD_EGG = egg("giant_toad", TOAD);

    private static List<DeferredItem<? extends Item>> eggs() {
        return List.of(SON_GAKSI_EGG, MONGDAL_EGG, BROOM_EGG, AMPAENGI_EGG, AGWI_EGG, JANGSEUNG_EGG, GAEKGWI_EGG, BYEOLJUBU_EGG,
                CENTIPEDE_EGG, SERPENT_EGG, TOAD_EGG);
    }

    private static List<DeferredItem<? extends Item>> materials() {
        return List.of(DAENGGI, GAT, TIED_KNOT, BROOM_TASSEL, AMPAENGI_SHOE, SIEVE, AGWI_POUCH, JANGSEUNG_WOOD,
                RABBIT_LIVER, CENTIPEDE_FANG, SERPENT_SLOUGH, TOAD_VENOM);
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        var all = new java.util.ArrayList<DeferredItem<? extends Item>>(eggs());
        all.addAll(materials());
        return all;
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(KfolkRegistry::attributes);
        modBus.addListener(KfolkRegistry::spawnPlacements);
        NeoForge.EVENT_BUS.addListener(AgwiPouchItem::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(ByeoljubuQuest::onClone);
        modBus.addListener((net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent e) -> e.registrar("1")
                .playToClient(ByeoljubuInvitePayload.TYPE, ByeoljubuInvitePayload.CODEC)
                .playToClient(com.example.animalfolklore.combat.BossPosePayload.TYPE, com.example.animalfolklore.combat.BossPosePayload.CODEC)
                .playToServer(ByeoljubuAnswerPayload.TYPE, ByeoljubuAnswerPayload.CODEC, ByeoljubuAnswerPayload::handle));
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(SON_GAKSI.get(), SonGaksiEntity.createAttributes().build());
        event.put(MONGDAL.get(), MongdalEntity.createAttributes().build());
        event.put(BROOM.get(), BroomDokkaebiEntity.createAttributes().build());
        event.put(AMPAENGI.get(), AmpaengiEntity.createAttributes().build());
        event.put(AGWI.get(), AgwiEntity.createAttributes().build());
        event.put(JANGSEUNG.get(), JangseungEntity.createAttributes().build());
        event.put(GAEKGWI.get(), GaekgwiEntity.createAttributes().build());
        event.put(BYEOLJUBU.get(), ByeoljubuEntity.createAttributes().build());
        event.put(CENTIPEDE.get(), GiantCentipedeEntity.createAttributes().build());
        event.put(SERPENT.get(), GiantSerpentEntity.createAttributes().build());
        event.put(TOAD.get(), GiantToadEntity.createAttributes().build());
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        for (var t : List.of(SON_GAKSI, MONGDAL, BROOM, AMPAENGI, AGWI, JANGSEUNG, GAEKGWI, CENTIPEDE, SERPENT, TOAD)) {
            @SuppressWarnings("unchecked")
            EntityType<Monster> type = (EntityType<Monster>) (EntityType<?>) t.get();
            event.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        }
        event.register(BYEOLJUBU.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            for (var e : eggs()) event.accept(e);
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            for (var e : materials()) event.accept(e);
        }
    }
}
