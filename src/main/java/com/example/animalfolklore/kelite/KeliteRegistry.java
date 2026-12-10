package com.example.animalfolklore.kelite;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 신규 엘리트 18종 (신규 구상 2장): 삽살개 · 도깨비 · 지하여장군 · 천하대장군 · 용마 · 와뉴도 · 기 · 누레온나 · 켄타우로스
 * · 블랙 샥 · 푸카 · 크람푸스 · 쿠루피라 · 아스왕 · 부니입 · 고독 · 스콜 · 하티(네더).
 * 스폰·드롭·텍스처는 tools/kelite_gen.py.
 */
public final class KeliteRegistry {
    private KeliteRegistry() {}

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> mob(String id, EntityType.EntityFactory<T> f, MobCategory c, float w, float h, float eye, boolean fire) {
        return ModEntities.ENTITY_TYPES.registerEntityType(id, f, c, b -> {
            b.sized(w, h).eyeHeight(eye).clientTrackingRange(10);
            if (fire) b.fireImmune();
            return b;
        });
    }

    public static final DeferredHolder<EntityType<?>, EntityType<SapsalEntity>> SAPSAL = mob("sapsal", SapsalEntity::new, MobCategory.CREATURE, 0.8f, 1.0f, 0.85f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<DokkaebiEntity>> DOKKAEBI = mob("dokkaebi", DokkaebiEntity::new, MobCategory.MONSTER, 0.9f, 2.5f, 2.2f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<GuardianPostEntity>> JIHA = mob("jiha_yeojanggun", GuardianPostEntity::new, MobCategory.MONSTER, 0.9f, 4.0f, 3.4f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<GuardianPostEntity>> CHEONHA = mob("cheonha_daejanggun", GuardianPostEntity::new, MobCategory.MONSTER, 0.9f, 4.0f, 3.4f, false);
    /** 탄 사람 자리: 안장 위 (높이 1.18 = 안장 윗면, 뒤로 0.3 = 안장 한가운데). 기본값(키 1.6, 몸 가운데)이면 붕 떠서 앞다리 위에 앉아 보였다. */
    public static final DeferredHolder<EntityType<?>, EntityType<YongmaEntity>> YONGMA = ModEntities.ENTITY_TYPES.registerEntityType("yongma", YongmaEntity::new, MobCategory.CREATURE,
            b -> b.sized(1.4f, 1.6f).eyeHeight(1.5f).passengerAttachments(new net.minecraft.world.phys.Vec3(0.0, 1.18, -0.3)).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<WanyudoEntity>> WANYUDO = mob("wanyudo", WanyudoEntity::new, MobCategory.MONSTER, 1.5f, 1.8f, 1.2f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<KuiEntity>> KUI = mob("kui", KuiEntity::new, MobCategory.MONSTER, 1.4f, 1.9f, 1.6f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<NureOnnaEntity>> NURE_ONNA = mob("nure_onna", NureOnnaEntity::new, MobCategory.MONSTER, 1.0f, 1.5f, 1.3f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<CentaurEntity>> CENTAUR = mob("centaur", CentaurEntity::new, MobCategory.CREATURE, 1.3f, 2.3f, 2.05f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<BlackShuckEntity>> BLACK_SHUCK = mob("black_shuck", BlackShuckEntity::new, MobCategory.MONSTER, 1.0f, 1.3f, 1.1f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<PookaEntity>> POOKA = mob("pooka", PookaEntity::new, MobCategory.CREATURE, 1.2f, 1.6f, 1.4f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<KrampusEntity>> KRAMPUS = mob("krampus", KrampusEntity::new, MobCategory.MONSTER, 0.8f, 2.3f, 2.0f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<CurupiraEntity>> CURUPIRA = mob("curupira", CurupiraEntity::new, MobCategory.CREATURE, 0.6f, 1.6f, 1.4f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<AswangEntity>> ASWANG = mob("aswang", AswangEntity::new, MobCategory.MONSTER, 0.6f, 1.9f, 1.65f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<BunyipEntity>> BUNYIP = mob("bunyip", BunyipEntity::new, MobCategory.MONSTER, 1.4f, 1.6f, 1.3f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<GuEntity>> GU = mob("gu", GuEntity::new, MobCategory.MONSTER, 2.0f, 2.0f, 1.4f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<SkyWolfEntity>> SKOLL = mob("skoll", SkyWolfEntity::new, MobCategory.MONSTER, 1.0f, 1.3f, 1.1f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<SkyWolfEntity>> HATI = mob("hati", SkyWolfEntity::new, MobCategory.MONSTER, 1.0f, 1.3f, 1.1f, true);

    private static DeferredItem<TooltipItem> material(String id, int lines) {
        return ModItems.ITEMS.registerItem(id, p -> new TooltipItem(p, id, lines));
    }
    public static final DeferredItem<TooltipItem> SAPSAL_ARMOR = ModItems.ITEMS.registerItem("sapsal_armor", p -> new TooltipItem(p.stacksTo(1)
            .attributes(ItemAttributeModifiers.builder()
                    .add(Attributes.ARMOR, new AttributeModifier(AnimalFolklore.id("sapsal_armor"), 12.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.BODY)
                    .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(AnimalFolklore.id("sapsal_armor_t"), 3.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.BODY)
                    .add(Attributes.MAX_HEALTH, new AttributeModifier(AnimalFolklore.id("sapsal_armor_hp"), 20.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.BODY)
                    .build()), "sapsal_armor", 2));
    /** 전용 특수 마갑: 정해진 말만 몸 칸에 걸 수 있다 (용린 마갑 = 용마, 룬 마갑 = 슬레이프니르). 효과는 각 몹 쪽에서 본다. */
    private static DeferredItem<TooltipItem> barding(String id, net.minecraft.core.Holder<EntityType<?>> who, double armor, double tough, double extraKb, double hp, double speed) {
        return ModItems.ITEMS.registerItem(id, p -> new TooltipItem(p.stacksTo(1).fireResistant()
                .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.BODY).setEquipSound(SoundEvents.HORSE_ARMOR)
                        .setAllowedEntities(net.minecraft.core.HolderSet.direct(who)).setDamageOnHurt(false).build())
                .attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ARMOR, new AttributeModifier(AnimalFolklore.id(id), armor, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.BODY)
                        .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(AnimalFolklore.id(id + "_t"), tough, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.BODY)
                        .add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(AnimalFolklore.id(id + "_kb"), extraKb, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.BODY)
                        .add(Attributes.MAX_HEALTH, new AttributeModifier(AnimalFolklore.id(id + "_hp"), hp, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.BODY)
                        .add(Attributes.MOVEMENT_SPEED, new AttributeModifier(AnimalFolklore.id(id + "_speed"), speed, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.BODY)
                        .build()), id, 3));
    }
    public static final DeferredItem<TooltipItem> YONGMA_DRAGON_BARDING = barding("yongma_dragon_barding", YONGMA, 14.0, 3.0, 0.2, 0.0, 0.0);
    public static final DeferredItem<TooltipItem> SLEIPNIR_RUNE_BARDING = barding("sleipnir_rune_barding", com.example.animalfolklore.norse.NorseRegistry.SLEIPNIR, 20.0, 5.0, 0.8, 40.0, 0.15);   // 오딘을 이겨야 받는 말이라 넉넉하게

    public static final DeferredItem<Item> BUCKWHEAT_JELLY = ModItems.ITEMS.registerItem("buckwheat_jelly", p -> new Item(p.stacksTo(16)
            .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.7f).build()).usingConvertsTo(net.minecraft.world.item.Items.BOWL)));
    public static final DeferredItem<TooltipItem> GAMTU = ModItems.ITEMS.registerItem("dokkaebi_gamtu", p -> new TooltipItem(p.stacksTo(1)
            .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD).setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER).build()), "dokkaebi_gamtu", 2));
    public static final DeferredItem<TooltipItem> JIHA_FACE = material("jiha_face", 1);
    public static final DeferredItem<TooltipItem> CHEONHA_FACE = material("cheonha_face", 1);
    public static final DeferredItem<TooltipItem> WANYUDO_SPOKE = material("wanyudo_spoke", 1);
    public static final DeferredItem<TooltipItem> KUI_BONE = material("kui_bone", 1);
    public static final DeferredItem<TooltipItem> KUI_HIDE = material("kui_hide", 1);
    public static final DeferredItem<KuiDrumItem> KUI_DRUM = ModItems.ITEMS.registerItem("kui_drum", p -> new KuiDrumItem(p.stacksTo(1)));
    public static final DeferredItem<TooltipItem> KUI_DRUMSTICK = material("kui_drumstick", 1);
    public static final DeferredItem<TooltipItem> NURE_HAIR = material("nure_onna_hair", 1);
    public static final DeferredItem<TooltipItem> HORSEHAIR = material("centaur_horsehair", 1);
    public static final DeferredItem<TooltipItem> SHUCK_FUR = material("black_shuck_fur", 1);
    public static final DeferredItem<TooltipItem> POOKA_MANE = material("pooka_mane", 1);
    public static final DeferredItem<TooltipItem> KRAMPUS_CHAIN = material("krampus_chain", 1);
    public static final DeferredItem<TooltipItem> CURUPIRA_MANE = material("curupira_mane", 1);
    public static final DeferredItem<TooltipItem> ASWANG_TONGUE = material("aswang_tongue", 1);
    public static final DeferredItem<TooltipItem> BUNYIP_HIDE = material("bunyip_hide", 1);
    public static final DeferredItem<TooltipItem> GU_SAC = material("gu_venom_sac", 1);
    public static final DeferredItem<TooltipItem> SKOLL_FUR = material("skoll_fur", 1);
    public static final DeferredItem<TooltipItem> HATI_FUR = material("hati_fur", 1);

    private static final List<DeferredItem<? extends Item>> EGGS = new ArrayList<>();
    static {
        for (var t : List.of(SAPSAL, DOKKAEBI, JIHA, CHEONHA, YONGMA, WANYUDO, KUI, NURE_ONNA, CENTAUR, BLACK_SHUCK, POOKA, KRAMPUS, CURUPIRA, ASWANG, BUNYIP, GU, SKOLL, HATI)) {
            EGGS.add(ModItems.ITEMS.registerItem(t.getId().getPath() + "_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(t.get()))));
        }
    }

    private static List<DeferredItem<? extends Item>> materials() {
        return List.of(SAPSAL_ARMOR, BUCKWHEAT_JELLY, GAMTU, JIHA_FACE, CHEONHA_FACE, WANYUDO_SPOKE, KUI_BONE, KUI_HIDE, KUI_DRUM, KUI_DRUMSTICK, NURE_HAIR, HORSEHAIR,
                SHUCK_FUR, POOKA_MANE, KRAMPUS_CHAIN, CURUPIRA_MANE, ASWANG_TONGUE, BUNYIP_HIDE, GU_SAC, SKOLL_FUR, HATI_FUR);
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        var all = new ArrayList<DeferredItem<? extends Item>>(EGGS);
        all.addAll(materials());
        return all;
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(KeliteRegistry::attributes);
        modBus.addListener(KeliteRegistry::spawnPlacements);
        modBus.addListener(KeliteRegistry::vanillaTabs);
        NeoForge.EVENT_BUS.addListener(DokkaebiEntity::onPlayerTick);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(SAPSAL.get(), SapsalEntity.createAttributes().build());
        event.put(DOKKAEBI.get(), DokkaebiEntity.createAttributes().build());
        event.put(JIHA.get(), GuardianPostEntity.createAttributes().build());
        event.put(CHEONHA.get(), GuardianPostEntity.createAttributes().build());
        event.put(YONGMA.get(), YongmaEntity.createAttributes().build());
        event.put(WANYUDO.get(), WanyudoEntity.createAttributes().build());
        event.put(KUI.get(), KuiEntity.createAttributes().build());
        event.put(NURE_ONNA.get(), NureOnnaEntity.createAttributes().build());
        event.put(CENTAUR.get(), CentaurEntity.createAttributes().build());
        event.put(BLACK_SHUCK.get(), BlackShuckEntity.createAttributes().build());
        event.put(POOKA.get(), PookaEntity.createAttributes().build());
        event.put(KRAMPUS.get(), KrampusEntity.createAttributes().build());
        event.put(CURUPIRA.get(), CurupiraEntity.createAttributes().build());
        event.put(ASWANG.get(), AswangEntity.createAttributes().build());
        event.put(BUNYIP.get(), BunyipEntity.createAttributes().build());
        event.put(GU.get(), GuEntity.createAttributes().build());
        event.put(SKOLL.get(), SkyWolfEntity.createAttributes().build());
        event.put(HATI.get(), SkyWolfEntity.createAttributes().build());
    }

    /** 기: 비(폭풍우) 올 때만. */
    private static boolean storm(EntityType<KuiEntity> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return (reason != EntitySpawnReason.NATURAL || level.getLevel().isRainingAt(pos.above())) && Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Mob> EntityType<T> cast(DeferredHolder<EntityType<?>, ? extends EntityType<?>> h) {
        return (EntityType<T>) h.get();
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        var G = SpawnPlacementTypes.ON_GROUND;
        var H = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
        var R = RegisterSpawnPlacementsEvent.Operation.REPLACE;
        for (var t : List.of(DOKKAEBI, JIHA, CHEONHA, WANYUDO, NURE_ONNA, BLACK_SHUCK, KRAMPUS, ASWANG, BUNYIP, GU)) {
            event.register(KeliteRegistry.<Monster>cast(t), G, H, Monster::checkMonsterSpawnRules, R);
        }
        event.register(KUI.get(), G, H, KeliteRegistry::storm, R);
        for (var t : List.of(SKOLL, HATI)) {
            event.register(KeliteRegistry.<Monster>cast(t), G, H, Monster::checkAnyLightMonsterSpawnRules, R);
        }
        for (var t : List.of(SAPSAL, YONGMA, CENTAUR, POOKA, CURUPIRA)) {
            event.register(KeliteRegistry.<Mob>cast(t), G, H, Mob::checkMobSpawnRules, R);
        }
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            for (var e : EGGS) event.accept(e);
        }
    }

    public static Identifier id(String s) {
        return AnimalFolklore.id(s);
    }
}
