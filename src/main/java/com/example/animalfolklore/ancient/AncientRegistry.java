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
import net.minecraft.world.entity.animal.Animal;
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
    public static final DeferredItem<TooltipItem> GLYPTODON_SCUTE = material("glyptodon_scute");
    public static final DeferredItem<TooltipItem> STELLER_BLUBBER = material("steller_blubber");
    /** 백록의 녹용: 보약이라 재생 II, 배불러도 먹는다. */
    public static final DeferredItem<TooltipItem> BAEKROK_VELVET = ModItems.ITEMS.registerItem("baekrok_velvet",
            p -> new TooltipItem(p.food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.6f).alwaysEdible().build(),
                    Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1))).build()), "baekrok_velvet", 1));

    private static final List<DeferredItem<? extends Item>> EGGS = new ArrayList<>();
    static {
        for (var t : List.of(BAEKROK, BULGAE, GLYPTODON, STELLER)) {
            EGGS.add(ModItems.ITEMS.registerItem(t.getId().getPath() + "_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(t.get()))));
        }
    }

    private static List<DeferredItem<? extends Item>> foods() {
        return List.of(GLYPTODON_MEAT, COOKED_GLYPTODON_MEAT, STELLER_MEAT, COOKED_STELLER_MEAT, BAEKROK_VELVET);
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        var all = new ArrayList<DeferredItem<? extends Item>>(EGGS);
        all.addAll(foods());
        all.add(GLYPTODON_SCUTE);
        all.add(STELLER_BLUBBER);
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
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        var G = SpawnPlacementTypes.ON_GROUND;
        var H = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
        var R = RegisterSpawnPlacementsEvent.Operation.REPLACE;
        event.register(BAEKROK.get(), G, H, Animal::checkAnimalSpawnRules, R);
        event.register(GLYPTODON.get(), G, H, Animal::checkAnimalSpawnRules, R);
        event.register(BULGAE.get(), G, H, Mob::checkMobSpawnRules, R);
        event.register(STELLER.get(), SpawnPlacementTypes.IN_WATER, H, SeaCowEntity::checkSpawn, R);
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            for (var e : EGGS) event.accept(e);
        } else if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            for (var e : foods()) event.accept(e);
        }
    }
}
