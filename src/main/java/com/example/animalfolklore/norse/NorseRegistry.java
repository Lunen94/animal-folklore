package com.example.animalfolklore.norse;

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
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 네더 북유럽 라인 (신규 구상 4장). 지금은 일반급 3종: 드베르그(중립) · 무스펠의 불꽃 졸개 · 헬의 망자.
 * 엘리트·상급 엘리트·보스는 나중 묶음에서 여기에 더한다. 스폰·드롭·텍스처는 tools/norse_gen.py.
 */
public final class NorseRegistry {
    private NorseRegistry() {}

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> mob(String id, EntityType.EntityFactory<T> f, MobCategory c, float w, float h, float eye, boolean fireImmune) {
        return ModEntities.ENTITY_TYPES.registerEntityType(id, f, c, b -> {
            b.sized(w, h).eyeHeight(eye).clientTrackingRange(10);
            if (fireImmune) b.fireImmune();
            return b;
        });
    }

    public static final DeferredHolder<EntityType<?>, EntityType<DvergrEntity>> DVERGR = mob("dvergr", DvergrEntity::new, MobCategory.CREATURE, 0.6f, 1.2f, 1.0f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<MuspelMinionEntity>> MUSPEL_MINION = mob("muspel_minion", MuspelMinionEntity::new, MobCategory.MONSTER, 0.7f, 2.0f, 1.75f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<HelDeadEntity>> HEL_DEAD = mob("hel_dead", HelDeadEntity::new, MobCategory.MONSTER, 0.6f, 1.95f, 1.7f, true);

    // ---- 보스 (자연 스폰 없음: 부르는 물건으로만) ----
    public static final DeferredHolder<EntityType<?>, EntityType<JormungandrEntity>> JORMUNGANDR = mob("jormungandr", JormungandrEntity::new, MobCategory.MONSTER, 2.0f, 2.0f, 1.6f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<SurtrEntity>> SURTR = mob("surtr", SurtrEntity::new, MobCategory.MONSTER, 1.6f, 5.0f, 4.5f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<FenrirEntity>> FENRIR = mob("fenrir", FenrirEntity::new, MobCategory.MONSTER, 2.2f, 2.6f, 2.2f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<HelEntity>> HEL = mob("hel", HelEntity::new, MobCategory.MONSTER, 0.9f, 3.0f, 2.7f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<NidhoggEntity>> NIDHOGG = mob("nidhogg", NidhoggEntity::new, MobCategory.MONSTER, 3.0f, 2.4f, 1.8f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<LokiEntity>> LOKI = mob("loki", LokiEntity::new, MobCategory.MONSTER, 0.7f, 2.3f, 2.0f, true);

    public static final net.neoforged.neoforge.registries.DeferredBlock<net.minecraft.world.level.block.Block> NAGLFAR_HELM =
            com.example.animalfolklore.registry.ModBlocks.BLOCKS.registerSimpleBlock("naglfar_helm",
                    p -> p.mapColor(net.minecraft.world.level.material.MapColor.COLOR_LIGHT_GRAY).strength(-1.0f, 3600000.0f).noLootTable()
                            .sound(net.minecraft.world.level.block.SoundType.BONE_BLOCK).lightLevel(st -> 7));
    public static final DeferredItem<net.minecraft.world.item.BlockItem> NAGLFAR_HELM_ITEM = ModItems.ITEMS.registerSimpleBlockItem("naglfar_helm", NAGLFAR_HELM);

    private static DeferredItem<NorseSummonItem> summon(String id, java.util.function.Supplier<? extends EntityType<? extends Mob>> boss, NorseSummonItem.Where where) {
        return ModItems.ITEMS.registerItem(id, p -> new NorseSummonItem(p.stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC), id, boss, where));
    }
    public static final DeferredItem<NorseSummonItem> JORMUNGANDR_BAIT = summon("jormungandr_bait", JORMUNGANDR, NorseSummonItem.Where.LAVA);
    public static final DeferredItem<NorseSummonItem> SURTR_BRAND = summon("surtr_brand", SURTR, NorseSummonItem.Where.GROUND);
    public static final DeferredItem<NorseSummonItem> GLEIPNIR = summon("gleipnir_fragment", FENRIR, NorseSummonItem.Where.GROUND);
    public static final DeferredItem<NorseSummonItem> HEL_CALL = summon("hel_call", HEL, NorseSummonItem.Where.GROUND);
    public static final DeferredItem<NorseSummonItem> GNAWED_ROOT = summon("gnawed_root", NIDHOGG, NorseSummonItem.Where.GROUND);
    public static final DeferredItem<NorseSummonItem> LOKI_BOND = summon("loki_bond", LOKI, NorseSummonItem.Where.NAGLFAR);

    private static DeferredItem<TooltipItem> material(String id) {
        return ModItems.ITEMS.registerItem(id, p -> new TooltipItem(p, id, 1));
    }
    public static final DeferredItem<TooltipItem> HAMMER_SHARD = material("dvergr_hammer_shard");
    public static final DeferredItem<TooltipItem> MUSPEL_EMBER = material("muspel_ember");
    public static final DeferredItem<TooltipItem> HEL_BONE = material("hel_bone");
    public static final DeferredItem<TooltipItem> JORMUNGANDR_SCALE = material("jormungandr_scale");
    public static final DeferredItem<TooltipItem> SURTR_SHARD = material("surtr_shard");
    public static final DeferredItem<TooltipItem> FENRIR_FANG = material("fenrir_fang");
    public static final DeferredItem<TooltipItem> HEL_CROWN = material("hel_crown");
    public static final DeferredItem<TooltipItem> NIDHOGG_SCALE = material("nidhogg_scale");
    public static final DeferredItem<TooltipItem> LOKI_MASK = material("loki_mask");

    private static DeferredItem<SpawnEggItem> egg(String id, java.util.function.Supplier<? extends EntityType<? extends Mob>> type) {
        return ModItems.ITEMS.registerItem(id + "_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(type.get())));
    }
    public static final DeferredItem<SpawnEggItem> DVERGR_EGG = egg("dvergr", DVERGR);
    public static final DeferredItem<SpawnEggItem> MUSPEL_EGG = egg("muspel_minion", MUSPEL_MINION);
    public static final DeferredItem<SpawnEggItem> HEL_DEAD_EGG = egg("hel_dead", HEL_DEAD);

    public static List<DeferredItem<? extends Item>> tabItems() {
        return new ArrayList<>(List.of(DVERGR_EGG, MUSPEL_EGG, HEL_DEAD_EGG, HAMMER_SHARD, MUSPEL_EMBER, HEL_BONE,
                JORMUNGANDR_BAIT, SURTR_BRAND, GLEIPNIR, HEL_CALL, GNAWED_ROOT, LOKI_BOND,
                JORMUNGANDR_SCALE, SURTR_SHARD, FENRIR_FANG, HEL_CROWN, NIDHOGG_SCALE, LOKI_MASK, NAGLFAR_HELM_ITEM));
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(NorseRegistry::attributes);
        modBus.addListener(NorseRegistry::spawnPlacements);
        modBus.addListener(NorseRegistry::vanillaTabs);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(DVERGR.get(), DvergrEntity.createAttributes().build());
        event.put(MUSPEL_MINION.get(), MuspelMinionEntity.createAttributes().build());
        event.put(HEL_DEAD.get(), HelDeadEntity.createAttributes().build());
        event.put(JORMUNGANDR.get(), JormungandrEntity.createAttributes().build());
        event.put(SURTR.get(), SurtrEntity.createAttributes().build());
        event.put(FENRIR.get(), FenrirEntity.createAttributes().build());
        event.put(HEL.get(), HelEntity.createAttributes().build());
        event.put(NIDHOGG.get(), NidhoggEntity.createAttributes().build());
        event.put(LOKI.get(), LokiEntity.createAttributes().build());
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        var R = RegisterSpawnPlacementsEvent.Operation.REPLACE;
        event.register(DVERGR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, R);
        event.register(MUSPEL_MINION.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkAnyLightMonsterSpawnRules, R);
        event.register(HEL_DEAD.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkAnyLightMonsterSpawnRules, R);
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            for (var e : List.of(DVERGR_EGG, MUSPEL_EGG, HEL_DEAD_EGG)) event.accept(e);
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            for (var e : List.of(HAMMER_SHARD, MUSPEL_EMBER, HEL_BONE)) event.accept(e);
        }
    }
}
