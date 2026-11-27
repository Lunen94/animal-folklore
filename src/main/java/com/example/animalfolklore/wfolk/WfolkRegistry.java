package com.example.animalfolklore.wfolk;

import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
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
 * 세계 설화 일반급 15종 (신규 구상 2묶음): 가라카사 오바케 · 카마이타치 · 스나카케바바 (일본) / 오빈닉 · 키키모라 · 우피르 (슬라브)
 * / 코볼트 (독일) · 브라우니 (스코틀랜드) · 레프러콘 (아일랜드) / 사시 페레레 (브라질) · 코로폭쿠루 (아이누) · 알룩스 (마야)
 * · 토콜로셰 (줄루·코사) · 크라수에 (태국) · 칼루팔릭 (이누이트). 스폰·드롭·텍스처는 tools/wfolk_gen.py.
 */
public final class WfolkRegistry {
    private WfolkRegistry() {}

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> mob(String id, EntityType.EntityFactory<T> f, MobCategory c, float w, float h, float eye) {
        return ModEntities.ENTITY_TYPES.registerEntityType(id, f, c, b -> b.sized(w, h).eyeHeight(eye).clientTrackingRange(10));
    }

    public static final DeferredHolder<EntityType<?>, EntityType<KarakasaEntity>> KARAKASA = mob("karakasa", KarakasaEntity::new, MobCategory.MONSTER, 0.8f, 1.6f, 1.2f);
    public static final DeferredHolder<EntityType<?>, EntityType<KamaitachiEntity>> KAMAITACHI = mob("kamaitachi", KamaitachiEntity::new, MobCategory.MONSTER, 0.5f, 0.45f, 0.3f);
    public static final DeferredHolder<EntityType<?>, EntityType<SunakakeEntity>> SUNAKAKE = mob("sunakake_baba", SunakakeEntity::new, MobCategory.MONSTER, 0.6f, 1.5f, 1.3f);
    public static final DeferredHolder<EntityType<?>, EntityType<OvinnikEntity>> OVINNIK = mob("ovinnik", OvinnikEntity::new, MobCategory.CREATURE, 0.6f, 0.7f, 0.55f);
    public static final DeferredHolder<EntityType<?>, EntityType<KikimoraEntity>> KIKIMORA = mob("kikimora", KikimoraEntity::new, MobCategory.MONSTER, 0.6f, 1.6f, 1.4f);
    public static final DeferredHolder<EntityType<?>, EntityType<UpirEntity>> UPIR = mob("upir", UpirEntity::new, MobCategory.MONSTER, 0.7f, 1.9f, 1.65f);
    public static final DeferredHolder<EntityType<?>, EntityType<KoboldEntity>> KOBOLD = mob("kobold", KoboldEntity::new, MobCategory.MONSTER, 0.5f, 1.0f, 0.85f);
    public static final DeferredHolder<EntityType<?>, EntityType<BrownieEntity>> BROWNIE = mob("brownie", BrownieEntity::new, MobCategory.CREATURE, 0.5f, 0.9f, 0.75f);
    public static final DeferredHolder<EntityType<?>, EntityType<LeprechaunEntity>> LEPRECHAUN = mob("leprechaun", LeprechaunEntity::new, MobCategory.CREATURE, 0.5f, 0.95f, 0.8f);
    public static final DeferredHolder<EntityType<?>, EntityType<SaciEntity>> SACI = mob("saci", SaciEntity::new, MobCategory.MONSTER, 0.6f, 1.3f, 1.1f);
    public static final DeferredHolder<EntityType<?>, EntityType<KorpokkurEntity>> KORPOKKUR = mob("korpokkur", KorpokkurEntity::new, MobCategory.CREATURE, 0.4f, 0.6f, 0.5f);
    public static final DeferredHolder<EntityType<?>, EntityType<AluxEntity>> ALUX = mob("alux", AluxEntity::new, MobCategory.CREATURE, 0.4f, 0.75f, 0.6f);
    public static final DeferredHolder<EntityType<?>, EntityType<TokolosheEntity>> TOKOLOSHE = mob("tokoloshe", TokolosheEntity::new, MobCategory.MONSTER, 0.6f, 1.0f, 0.85f);
    public static final DeferredHolder<EntityType<?>, EntityType<KrasueEntity>> KRASUE = mob("krasue", KrasueEntity::new, MobCategory.MONSTER, 0.6f, 1.0f, 0.75f);
    public static final DeferredHolder<EntityType<?>, EntityType<QalupalikEntity>> QALUPALIK = mob("qalupalik", QalupalikEntity::new, MobCategory.MONSTER, 0.7f, 1.7f, 1.5f);

    private static DeferredItem<TooltipItem> material(String id) {
        return ModItems.ITEMS.registerItem(id, p -> new TooltipItem(p, id, 1));
    }
    public static final DeferredItem<TooltipItem> UMBRELLA_RIB = material("karakasa_rib");
    public static final DeferredItem<TooltipItem> SICKLE_CLAW = material("kamaitachi_claw");
    public static final DeferredItem<TooltipItem> SAND_POUCH = material("sunakake_sand_pouch");
    public static final DeferredItem<TooltipItem> SINGED_FUR = material("ovinnik_fur");
    public static final DeferredItem<TooltipItem> HEMP_THREAD = material("kikimora_thread");
    public static final DeferredItem<TooltipItem> CLOTTED_BLOOD = material("upir_blood");
    public static final DeferredItem<TooltipItem> BLUE_ORE = material("kobold_ore");
    public static final DeferredItem<TooltipItem> CLOVER = material("four_leaf_clover");
    public static final DeferredItem<TooltipItem> SACI_CAP = material("saci_cap");
    public static final DeferredItem<TooltipItem> CLAY_DOLL = material("alux_clay");
    public static final DeferredItem<TooltipItem> PEBBLE = material("tokoloshe_pebble");
    public static final DeferredItem<TooltipItem> PHOSPHOR = material("krasue_slime");
    public static final DeferredItem<TooltipItem> NAIL = material("qalupalik_nail");

    private static DeferredItem<SpawnEggItem> egg(String id, java.util.function.Supplier<? extends EntityType<? extends Mob>> type) {
        return ModItems.ITEMS.registerItem(id + "_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(type.get())));
    }
    private static final List<DeferredItem<? extends Item>> EGGS = new ArrayList<>();
    static {
        for (var t : List.of(KARAKASA, KAMAITACHI, SUNAKAKE, OVINNIK, KIKIMORA, UPIR, KOBOLD, BROWNIE, LEPRECHAUN, SACI, KORPOKKUR, ALUX, TOKOLOSHE, KRASUE, QALUPALIK)) {
            EGGS.add(egg(t.getId().getPath(), t));
        }
    }

    private static List<DeferredItem<? extends Item>> materials() {
        return List.of(UMBRELLA_RIB, SICKLE_CLAW, SAND_POUCH, SINGED_FUR, HEMP_THREAD, CLOTTED_BLOOD, BLUE_ORE, CLOVER, SACI_CAP, CLAY_DOLL, PEBBLE, PHOSPHOR, NAIL);
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        var all = new ArrayList<DeferredItem<? extends Item>>(EGGS);
        all.addAll(materials());
        return all;
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(WfolkRegistry::attributes);
        modBus.addListener(WfolkRegistry::spawnPlacements);
        modBus.addListener(WfolkRegistry::vanillaTabs);
        NeoForge.EVENT_BUS.addListener(LeprechaunEntity::onPickup);
        NeoForge.EVENT_BUS.addListener(AluxEntity::onCropBroken);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(KARAKASA.get(), KarakasaEntity.createAttributes().build());
        event.put(KAMAITACHI.get(), KamaitachiEntity.createAttributes().build());
        event.put(SUNAKAKE.get(), SunakakeEntity.createAttributes().build());
        event.put(OVINNIK.get(), OvinnikEntity.createAttributes().build());
        event.put(KIKIMORA.get(), KikimoraEntity.createAttributes().build());
        event.put(UPIR.get(), UpirEntity.createAttributes().build());
        event.put(KOBOLD.get(), KoboldEntity.createAttributes().build());
        event.put(BROWNIE.get(), BrownieEntity.createAttributes().build());
        event.put(LEPRECHAUN.get(), LeprechaunEntity.createAttributes().build());
        event.put(SACI.get(), SaciEntity.createAttributes().build());
        event.put(KORPOKKUR.get(), KorpokkurEntity.createAttributes().build());
        event.put(ALUX.get(), AluxEntity.createAttributes().build());
        event.put(TOKOLOSHE.get(), TokolosheEntity.createAttributes().build());
        event.put(KRASUE.get(), KrasueEntity.createAttributes().build());
        event.put(QALUPALIK.get(), QalupalikEntity.createAttributes().build());
    }

    private static boolean dark(ServerLevelAccessor level, BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL && Monster.isDarkEnoughToSpawn(level, pos, random);
    }

    /** 가라카사: 비 올 때만. */
    private static boolean rain(EntityType<? extends Monster> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return (reason != EntitySpawnReason.NATURAL || level.getLevel().isRainingAt(pos.above())) && Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }

    /** 코볼트: 땅속 깊은 곳(Y 40 아래). */
    private static boolean deep(EntityType<? extends Monster> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return (reason != EntitySpawnReason.NATURAL || pos.getY() < 40) && Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }

    /** 키키모라: 늪에서는 어두울 때(적대), 그 밖에서는 주민 곁(마을, 우호)에만. */
    private static boolean kikimora(EntityType<KikimoraEntity> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        if (reason != EntitySpawnReason.NATURAL) return true;
        if (level.getBiome(pos).is(BiomeTags.HAS_SWAMP_HUT) || KikimoraEntity.isSwamp(level, pos)) return dark(level, pos, random);
        return !level.getEntitiesOfClass(Villager.class, new net.minecraft.world.phys.AABB(pos).inflate(48)).isEmpty();
    }

    @SuppressWarnings("unchecked")
    private static <T extends Monster> EntityType<T> m(DeferredHolder<EntityType<?>, ? extends EntityType<?>> h) {
        return (EntityType<T>) h.get();
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        var G = SpawnPlacementTypes.ON_GROUND;
        var H = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
        var R = RegisterSpawnPlacementsEvent.Operation.REPLACE;
        event.register(KARAKASA.get(), G, H, WfolkRegistry::rain, R);
        event.register(KOBOLD.get(), G, H, WfolkRegistry::deep, R);
        for (var t : List.of(KAMAITACHI, SUNAKAKE, UPIR, SACI, TOKOLOSHE, QALUPALIK)) {
            event.register(WfolkRegistry.<Monster>m(t), G, H, Monster::checkMonsterSpawnRules, R);
        }
        event.register(KRASUE.get(), SpawnPlacementTypes.NO_RESTRICTIONS, H, (t, l, r, p, rnd) -> r != EntitySpawnReason.NATURAL || dark(l, p, rnd), R);
        event.register(KIKIMORA.get(), G, H, WfolkRegistry::kikimora, R);
        for (var t : List.of(OVINNIK, BROWNIE, LEPRECHAUN, KORPOKKUR, ALUX)) {
            @SuppressWarnings("unchecked")
            EntityType<Mob> type = (EntityType<Mob>) (EntityType<?>) t.get();
            event.register(type, G, H, Mob::checkMobSpawnRules, R);
        }
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            for (var e : EGGS) event.accept(e);
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            for (var e : materials()) event.accept(e);
        }
    }
}
