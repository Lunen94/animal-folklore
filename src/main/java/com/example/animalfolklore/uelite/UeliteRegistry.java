package com.example.animalfolklore.uelite;

import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 신규 상급 엘리트 7종 (신규 구상 3장): 우투리 · 백택 · 저승사자 · 미노타우로스 · 알르고이 코르코이 · 아마로크 · 가름(네더).
 * 스폰·드롭·텍스처는 tools/uelite_gen.py.
 */
public final class UeliteRegistry {
    /** 개발용 (CI 서버 시험). */
    public static void selfTest(net.minecraft.server.level.ServerLevel level) {
        GiveSpaceGoal.selfTest(level);
        GiveSpaceGoal.climbTest(level);
    }

    private UeliteRegistry() {}

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> mob(String id, EntityType.EntityFactory<T> f, MobCategory c, float w, float h, float eye, boolean fire) {
        return ModEntities.ENTITY_TYPES.registerEntityType(id, f, c, b -> {
            b.sized(w, h).eyeHeight(eye).clientTrackingRange(10);
            if (fire) b.fireImmune();
            return b;
        });
    }

    public static final DeferredHolder<EntityType<?>, EntityType<UtturiEntity>> UTTURI = mob("utturi", UtturiEntity::new, MobCategory.CREATURE, 0.6f, 1.5f, 1.3f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<BaekdaekEntity>> BAEKDAEK = mob("baekdaek", BaekdaekEntity::new, MobCategory.CREATURE, 1.4f, 1.8f, 1.6f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<JeoseungSajaEntity>> JEOSEUNG = mob("jeoseung_saja", JeoseungSajaEntity::new, MobCategory.MONSTER, 0.6f, 2.0f, 1.75f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<MinotaurEntity>> MINOTAUR = mob("minotaur", MinotaurEntity::new, MobCategory.MONSTER, 1.0f, 2.9f, 2.5f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<DeathWormEntity>> DEATH_WORM = mob("olgoi_khorkhoi", DeathWormEntity::new, MobCategory.MONSTER, 1.2f, 0.9f, 0.6f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<AmarokEntity>> AMAROK = mob("amarok", AmarokEntity::new, MobCategory.MONSTER, 1.3f, 1.7f, 1.4f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<GarmEntity>> GARM = mob("garm", GarmEntity::new, MobCategory.MONSTER, 1.3f, 1.7f, 1.4f, true);

    private static DeferredItem<TooltipItem> material(String id, int lines) {
        return ModItems.ITEMS.registerItem(id, p -> new TooltipItem(p, id, lines));
    }
    public static final DeferredItem<TooltipItem> ROASTED_BEANS = ModItems.ITEMS.registerItem("roasted_beans", p -> new TooltipItem(p
            .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.4f).build()), "roasted_beans", 2));
    public static final DeferredItem<BestiaryItem> BESTIARY = ModItems.ITEMS.registerItem("baekdaek_bestiary", p -> new BestiaryItem(p.stacksTo(1)));
    public static final DeferredItem<TooltipItem> SAJA_REGISTER = material("saja_register", 1);
    public static final DeferredItem<TooltipItem> MINOTAUR_HORN = material("minotaur_horn", 1);
    public static final DeferredItem<TooltipItem> WORM_HIDE = material("olgoi_khorkhoi_hide", 1);
    public static final DeferredItem<TooltipItem> AMAROK_FUR = material("amarok_fur", 1);
    public static final DeferredItem<TooltipItem> GARM_COLLAR = material("garm_collar", 1);

    private static final List<DeferredItem<? extends Item>> EGGS = new ArrayList<>();
    static {
        for (var t : List.of(UTTURI, BAEKDAEK, JEOSEUNG, MINOTAUR, DEATH_WORM, AMAROK, GARM)) {
            EGGS.add(ModItems.ITEMS.registerItem(t.getId().getPath() + "_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(t.get()))));
        }
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        var all = new ArrayList<DeferredItem<? extends Item>>(EGGS);
        all.addAll(List.of(ROASTED_BEANS, BESTIARY, SAJA_REGISTER, MINOTAUR_HORN, WORM_HIDE, AMAROK_FUR, GARM_COLLAR));
        return all;
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(UeliteRegistry::attributes);
        modBus.addListener(UeliteRegistry::spawnPlacements);
        NeoForge.EVENT_BUS.addListener(BestiaryItem::onPlayerTick);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(UTTURI.get(), UtturiEntity.createAttributes().build());
        event.put(BAEKDAEK.get(), BaekdaekEntity.createAttributes().build());
        event.put(JEOSEUNG.get(), JeoseungSajaEntity.createAttributes().build());
        event.put(MINOTAUR.get(), MinotaurEntity.createAttributes().build());
        event.put(DEATH_WORM.get(), DeathWormEntity.createAttributes().build());
        event.put(AMAROK.get(), AmarokEntity.createAttributes().build());
        event.put(GARM.get(), GarmEntity.createAttributes().build());
    }

    @SuppressWarnings("unchecked")
    private static <T extends Mob> EntityType<T> cast(DeferredHolder<EntityType<?>, ? extends EntityType<?>> h) {
        return (EntityType<T>) h.get();
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        var G = SpawnPlacementTypes.ON_GROUND;
        var H = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
        var R = RegisterSpawnPlacementsEvent.Operation.REPLACE;
        for (var t : List.of(JEOSEUNG, MINOTAUR, DEATH_WORM, AMAROK)) event.register(UeliteRegistry.<Monster>cast(t), G, H, Monster::checkMonsterSpawnRules, R);
        event.register(GARM.get(), G, H, Monster::checkAnyLightMonsterSpawnRules, R);
        for (var t : List.of(UTTURI, BAEKDAEK)) event.register(UeliteRegistry.<Mob>cast(t), G, H, Mob::checkMobSpawnRules, R);
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) for (var e : EGGS) event.accept(e);
    }
}
