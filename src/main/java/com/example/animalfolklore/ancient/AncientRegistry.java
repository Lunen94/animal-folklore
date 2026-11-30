package com.example.animalfolklore.ancient;

import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 멸종·설화 동물 (가축처럼 기르거나 같이 다니는 동물).
 * 1차: 백록 · 불개 (같이 다님) / 글립토돈 · 스텔러바다소 (기름).
 * 2차: 매머드 · 오록스 · 엔텔로돈 · 큰뿔사슴 (기름).
 * 3차: 모아 · 도도 (기름, 도도는 알) / 암모나이트 · 삼엽충 (따뜻한 바다).
 * 모델 상자·텍스처·루트·출현·번역은 tools/ancient_gen.py.
 */
public final class AncientRegistry {
    private AncientRegistry() {}

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> mob(String id, EntityType.EntityFactory<T> f, MobCategory c, float w, float h, float eye, boolean fire) {
        return ModEntities.ENTITY_TYPES.registerEntityType(id, f, c, b -> {
            b.sized(w, h).eyeHeight(eye).clientTrackingRange(10);
            if (fire) b.fireImmune();
            return b;
        });
    }

    public static final DeferredHolder<EntityType<?>, EntityType<AncientCompanion>> BAEKROK = mob("baekrok", AncientCompanion::new, MobCategory.CREATURE, 0.9f, 1.7f, 1.55f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<AncientCompanion>> BULGAE = mob("bulgae", AncientCompanion::new, MobCategory.CREATURE, 0.8f, 1.15f, 0.95f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<AncientAnimal>> GLYPTODON = mob("glyptodon", AncientAnimal::new, MobCategory.CREATURE, 1.6f, 1.4f, 0.8f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<SeaCowEntity>> STELLER = mob("steller_sea_cow", SeaCowEntity::new, MobCategory.WATER_CREATURE, 2.0f, 1.2f, 0.7f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<AncientAnimal>> MAMMOTH = mob("mammoth", AncientAnimal::new, MobCategory.CREATURE, 2.4f, 3.2f, 2.6f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<AncientAnimal>> AUROCHS = mob("aurochs", AncientAnimal::new, MobCategory.CREATURE, 1.3f, 1.8f, 1.5f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<AncientAnimal>> ENTELODON = mob("entelodon", AncientAnimal::new, MobCategory.CREATURE, 1.2f, 1.6f, 1.2f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<AncientAnimal>> MOA = mob("moa", AncientAnimal::new, MobCategory.CREATURE, 1.1f, 2.6f, 2.4f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<AncientAnimal>> DODO = mob("dodo", AncientAnimal::new, MobCategory.CREATURE, 0.7f, 1.1f, 0.9f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<AncientFish>> AMMONITE = mob("ammonite", AncientFish::new, MobCategory.WATER_AMBIENT, 0.6f, 0.6f, 0.3f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<AncientFish>> TRILOBITE = mob("trilobite", AncientFish::new, MobCategory.WATER_AMBIENT, 0.5f, 0.25f, 0.12f, false);
    public static final DeferredHolder<EntityType<?>, EntityType<AncientAnimal>> IRISH_ELK = mob("irish_elk", AncientAnimal::new, MobCategory.CREATURE, 1.3f, 2.3f, 2.1f, false);

    private static DeferredItem<Item> food(String id, int nutrition, float sat) {
        return ModItems.ITEMS.registerSimpleItem(id, p -> p.food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(sat).build()));
    }

    private static DeferredItem<TooltipItem> material(String id) {
        return ModItems.ITEMS.registerItem(id, p -> new TooltipItem(p, id, 1));
    }

    public static final DeferredItem<Item> GLYPTODON_MEAT = food("glyptodon_meat", 3, 0.3f);
    public static final DeferredItem<Item> COOKED_GLYPTODON_MEAT = food("cooked_glyptodon_meat", 8, 0.8f);
    public static final DeferredItem<Item> STELLER_MEAT = food("steller_meat", 3, 0.3f);
    public static final DeferredItem<Item> COOKED_STELLER_MEAT = food("cooked_steller_meat", 9, 0.8f);
    public static final DeferredItem<Item> MAMMOTH_MEAT = food("mammoth_meat", 4, 0.3f);
    public static final DeferredItem<Item> COOKED_MAMMOTH_MEAT = food("cooked_mammoth_meat", 10, 0.9f);
    public static final DeferredItem<Item> AUROCHS_BEEF = food("aurochs_beef", 3, 0.3f);
    public static final DeferredItem<Item> COOKED_AUROCHS_BEEF = food("cooked_aurochs_beef", 8, 0.8f);
    public static final DeferredItem<Item> ENTELODON_PORK = food("entelodon_pork", 3, 0.3f);
    public static final DeferredItem<Item> COOKED_ENTELODON_PORK = food("cooked_entelodon_pork", 8, 0.8f);
    public static final DeferredItem<Item> ELK_VENISON = food("elk_venison", 3, 0.3f);
    public static final DeferredItem<Item> COOKED_ELK_VENISON = food("cooked_elk_venison", 7, 0.8f);
    public static final DeferredItem<Item> MOA_MEAT = food("moa_meat", 3, 0.3f);
    public static final DeferredItem<Item> COOKED_MOA_MEAT = food("cooked_moa_meat", 8, 0.7f);
    public static final DeferredItem<Item> DODO_MEAT = food("dodo_meat", 2, 0.3f);
    public static final DeferredItem<Item> COOKED_DODO_MEAT = food("cooked_dodo_meat", 6, 0.6f);
    public static final DeferredItem<Item> BOILED_DODO_EGG = food("boiled_dodo_egg", 5, 0.6f);
    public static final DeferredItem<Item> AMMONITE_MEAT = food("ammonite_meat", 2, 0.2f);
    public static final DeferredItem<Item> COOKED_AMMONITE_MEAT = food("cooked_ammonite_meat", 6, 0.7f);
    public static final DeferredItem<TooltipItem> DODO_EGG = material("dodo_egg");
    public static final DeferredItem<TooltipItem> AMMONITE_SHELL = material("ammonite_shell");
    public static final DeferredItem<TooltipItem> TRILOBITE_SHELL = material("trilobite_shell");
    public static final DeferredItem<TooltipItem> GLYPTODON_SCUTE = material("glyptodon_scute");
    public static final DeferredItem<TooltipItem> MAMMOTH_WOOL = material("mammoth_wool");
    public static final DeferredItem<TooltipItem> MAMMOTH_TUSK = material("mammoth_tusk");
    public static final DeferredItem<TooltipItem> ELK_ANTLER = material("elk_antler");
    public static final DeferredItem<TooltipItem> STELLER_BLUBBER = material("steller_blubber");
    /** 백록의 녹용: 보약이라 재생 II, 배불러도 먹는다. */
    public static final DeferredItem<TooltipItem> BAEKROK_VELVET = ModItems.ITEMS.registerItem("baekrok_velvet",
            p -> new TooltipItem(p.food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.6f).alwaysEdible().build(),
                    Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1))).build()), "baekrok_velvet", 1));

    private static final List<DeferredItem<? extends Item>> EGGS = new ArrayList<>();
    static {
        for (var t : List.of(BAEKROK, BULGAE, GLYPTODON, STELLER, MAMMOTH, AUROCHS, ENTELODON, IRISH_ELK, MOA, DODO, AMMONITE, TRILOBITE)) {
            EGGS.add(ModItems.ITEMS.registerItem(t.getId().getPath() + "_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(t.get()))));
        }
    }

    private static List<DeferredItem<? extends Item>> foods() {
        return List.of(GLYPTODON_MEAT, COOKED_GLYPTODON_MEAT, STELLER_MEAT, COOKED_STELLER_MEAT, MAMMOTH_MEAT, COOKED_MAMMOTH_MEAT,
                AUROCHS_BEEF, COOKED_AUROCHS_BEEF, ENTELODON_PORK, COOKED_ENTELODON_PORK, ELK_VENISON, COOKED_ELK_VENISON,
                MOA_MEAT, COOKED_MOA_MEAT, DODO_MEAT, COOKED_DODO_MEAT, BOILED_DODO_EGG, AMMONITE_MEAT, COOKED_AMMONITE_MEAT, BAEKROK_VELVET);
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        var all = new ArrayList<DeferredItem<? extends Item>>(EGGS);
        all.addAll(foods());
        all.add(GLYPTODON_SCUTE);
        all.add(STELLER_BLUBBER);
        all.add(MAMMOTH_WOOL);
        all.add(MAMMOTH_TUSK);
        all.add(ELK_ANTLER);
        all.add(DODO_EGG);
        all.add(AMMONITE_SHELL);
        all.add(TRILOBITE_SHELL);
        return all;
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(AncientRegistry::attributes);
        modBus.addListener(AncientRegistry::spawnPlacements);
        modBus.addListener(AncientRegistry::vanillaTabs);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(BAEKROK.get(), AncientCompanion.attributes(AncientKind.BAEKROK).build());
        event.put(BULGAE.get(), AncientCompanion.attributes(AncientKind.BULGAE).build());
        event.put(GLYPTODON.get(), AncientAnimal.attributes(AncientKind.GLYPTODON).build());
        event.put(STELLER.get(), SeaCowEntity.createAttributes().build());
        event.put(MAMMOTH.get(), AncientAnimal.attributes(AncientKind.MAMMOTH).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).build());
        event.put(AUROCHS.get(), AncientAnimal.attributes(AncientKind.AUROCHS).build());
        event.put(ENTELODON.get(), AncientAnimal.attributes(AncientKind.ENTELODON).build());
        event.put(IRISH_ELK.get(), AncientAnimal.attributes(AncientKind.IRISH_ELK).build());
        event.put(MOA.get(), AncientAnimal.attributes(AncientKind.MOA).build());
        event.put(DODO.get(), AncientAnimal.attributes(AncientKind.DODO).build());
        event.put(AMMONITE.get(), AbstractFish.createAttributes().add(Attributes.MAX_HEALTH, AncientKind.AMMONITE.health).build());
        event.put(TRILOBITE.get(), AbstractFish.createAttributes().add(Attributes.MAX_HEALTH, AncientKind.TRILOBITE.health).add(Attributes.ARMOR, AncientKind.TRILOBITE.armor).build());
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        var G = SpawnPlacementTypes.ON_GROUND;
        var H = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
        var R = RegisterSpawnPlacementsEvent.Operation.REPLACE;
        event.register(BAEKROK.get(), G, H, Animal::checkAnimalSpawnRules, R);
        for (var t : List.of(GLYPTODON, MAMMOTH, AUROCHS, ENTELODON, IRISH_ELK, MOA, DODO)) event.register(t.get(), G, H, Animal::checkAnimalSpawnRules, R);
        event.register(BULGAE.get(), G, H, Mob::checkMobSpawnRules, R);
        event.register(STELLER.get(), SpawnPlacementTypes.IN_WATER, H, SeaCowEntity::checkSpawn, R);
        event.register(AMMONITE.get(), SpawnPlacementTypes.IN_WATER, H, AncientFish::checkSpawn, R);
        event.register(TRILOBITE.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, AncientFish::checkSpawn, R);
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            for (var e : EGGS) event.accept(e);
        } else if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            for (var e : foods()) event.accept(e);
        }
    }
}
