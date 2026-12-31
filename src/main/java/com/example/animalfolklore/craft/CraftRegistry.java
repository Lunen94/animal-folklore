package com.example.animalfolklore.craft;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModBlocks;
import com.example.animalfolklore.registry.ModEffects;
import com.example.animalfolklore.registry.ModItems;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 드랍 재료로 만드는 장비 2묶음 (2026-12-16 사용자 지정):
 * <ul>
 *   <li>검붉은 흰 털옷 (몸 장신구): 냉기 피해 -30%, 출혈 저항 30%.</li>
 *   <li>매머드 뼈 갑옷 (몸 장신구): 냉기 피해 -60%, 방어 +2, 방어 강도 +1.</li>
 *   <li>천상천하 유아독존 (기타 장신구): 능력 없음, 머리 뒤에 해가 뜨고 둘레에 빛 알갱이가 맴돈다.</li>
 *   <li>트롤의 엄니검: 철 검 +2, 도끼 공격 속도, 때리면 15% 확률로 재생 I 5초.</li>
 *   <li>비늘 방패 · 거대 독 비늘 방패: 막으면 가시, 상대에게 약화(·독·방어 강도 감소).</li>
 *   <li>아난시의 이야기 나무 · 이야기 열매.</li>
 * </ul>
 * 효과는 {@link CraftEvents}, 그림·조합법·번역은 tools/craft_gen.py.
 */
public final class CraftRegistry {
    private CraftRegistry() {}

    // ---- 상태 효과 ----
    /** 냉기 저항: 단계마다 냉기 피해 -10%. */
    public static final DeferredHolder<MobEffect, ColdResistanceEffect> COLD_RESISTANCE =
            ModEffects.EFFECTS.register("cold_resistance", ColdResistanceEffect::new);
    /** 방어 강도 감소: 단계마다 방어 강도 -1. */
    public static final DeferredHolder<MobEffect, ToughnessDownEffect> TOUGHNESS_DOWN =
            ModEffects.EFFECTS.register("toughness_down", ToughnessDownEffect::new);

    // ---- 장신구 ----
    public static final DeferredItem<TooltipItem> FUR_COAT = ModItems.ITEMS.registerItem("crimson_white_fur_coat",
            p -> new TooltipItem(p, "crimson_white_fur_coat", 4), p -> p.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<TooltipItem> MAMMOTH_BONE_ARMOR = ModItems.ITEMS.registerItem("mammoth_bone_armor",
            p -> new TooltipItem(p, "mammoth_bone_armor", 3), p -> p.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<TooltipItem> HALO = ModItems.ITEMS.registerItem("cheonsang_halo",
            p -> new TooltipItem(p, "cheonsang_halo", 2), p -> p.stacksTo(1).rarity(Rarity.EPIC));

    /** 모켈레음벰베 가죽 장갑: 물속 채굴 ({@link CraftEvents#onBreakSpeed}). */
    public static final DeferredItem<TooltipItem> MOKELE_GLOVES = ModItems.ITEMS.registerItem("mokele_hide_gloves",
            p -> new TooltipItem(p, "mokele_hide_gloves", 4), p -> p.stacksTo(1).rarity(Rarity.RARE));

    /** 시무르그의 깃 목걸이: 회복 ({@link SimurghNecklace}). */
    public static final DeferredItem<TooltipItem> SIMURGH_NECKLACE = ModItems.ITEMS.registerItem("simurgh_feather_necklace",
            p -> new TooltipItem(p, "simurgh_feather_necklace", 5), p -> p.stacksTo(1).rarity(Rarity.RARE));

    /** 크람푸스의 사슬 팔찌 ({@link FolkTrinkets}). */
    public static final DeferredItem<TooltipItem> KRAMPUS_BRACELET = ModItems.ITEMS.registerItem("krampus_chain_bracelet",
            p -> new TooltipItem(p, "krampus_chain_bracelet", 4), p -> p.stacksTo(1).rarity(Rarity.RARE));
    /** 지옥 파수꾼의 허리띠 ({@link FolkTrinkets}). */
    public static final DeferredItem<TooltipItem> HELL_WARDEN_BELT = ModItems.ITEMS.registerItem("hell_warden_belt",
            p -> new TooltipItem(p, "hell_warden_belt", 4), p -> p.stacksTo(1).rarity(Rarity.RARE));
    /** 푸카의 말발굽 박차 ({@link FolkTrinkets}). */
    public static final DeferredItem<TooltipItem> POOKA_SPURS = ModItems.ITEMS.registerItem("pooka_hoof_spurs",
            p -> new TooltipItem(p, "pooka_hoof_spurs", 4), p -> p.stacksTo(1).rarity(Rarity.RARE));

    // ---- 무기·방패 ----
    /** 철 검(6) + 2 = 8, 도끼 공격 속도 0.9. */
    public static final DeferredItem<TooltipItem> TROLL_TUSK_SWORD = ModItems.ITEMS.registerItem("troll_tusk_sword",
            p -> new TooltipItem(p, "troll_tusk_sword", 2), p -> p.sword(ToolMaterial.IRON, 5.0f, -3.1f).repairable(com.example.animalfolklore.gear.GearRegistry.repairs("troll_tusk_sword")).rarity(Rarity.UNCOMMON));

    static Item.Properties shield(Item.Properties p, int durability, String repairTag) {
        return p.durability(durability)
                .component(DataComponents.BLOCKS_ATTACKS, new BlocksAttacks(0.25f, 1.0f,
                        List.of(new BlocksAttacks.DamageReduction(90.0f, Optional.empty(), 0.0f, 1.0f)),
                        new BlocksAttacks.ItemDamageFunction(3.0f, 1.0f, 1.0f),
                        Optional.of(DamageTypeTags.BYPASSES_SHIELD), Optional.of(SoundEvents.SHIELD_BLOCK), Optional.of(SoundEvents.SHIELD_BREAK)))
                .component(DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK)
                .equippableUnswappable(EquipmentSlot.OFFHAND)
                .repairable(net.minecraft.tags.TagKey.create(Registries.ITEM, AnimalFolklore.id(repairTag)));
    }

    public static final DeferredItem<FolkShieldItem> SCALE_SHIELD = ModItems.ITEMS.registerItem("scale_shield",
            p -> new FolkShieldItem(p, "scale_shield", 3),
            p -> shield(p, 500, "repairs_scale_shield").rarity(Rarity.UNCOMMON));
    public static final DeferredItem<FolkShieldItem> VENOM_SCALE_SHIELD = ModItems.ITEMS.registerItem("venom_scale_shield",
            p -> new FolkShieldItem(p, "venom_scale_shield", 3),
            p -> shield(p, 800, "repairs_venom_scale_shield").rarity(Rarity.RARE));

    // ---- 아난시의 이야기 나무 ----
    public static final DeferredBlock<StorySaplingBlock> STORY_SAPLING = ModBlocks.BLOCKS.registerBlock("anansi_story_tree", StorySaplingBlock::new,
            p -> p.mapColor(MapColor.GOLD).noCollision().instabreak().sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY).noOcclusion());
    public static final DeferredBlock<StoryTrunkBlock> STORY_TRUNK = ModBlocks.BLOCKS.registerBlock("anansi_silk_trunk", StoryTrunkBlock::new,
            p -> p.mapColor(MapColor.GOLD).noCollision().strength(1.5f).sound(SoundType.WOOL).noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK));
    public static final DeferredBlock<StoryCrownBlock> STORY_CROWN = ModBlocks.BLOCKS.registerBlock("anansi_story_crown", StoryCrownBlock::new,
            p -> p.mapColor(MapColor.GOLD).noCollision().strength(1.5f).sound(SoundType.WOOL).noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK));
    public static final DeferredBlock<net.minecraft.world.level.block.Block> CLOUD_LEAVES = ModBlocks.BLOCKS.registerBlock("story_cloud_leaves",
            net.minecraft.world.level.block.Block::new,
            p -> p.mapColor(MapColor.SNOW).strength(0.4f).sound(SoundType.WOOL).noLootTable().isViewBlocking((s, l, pos) -> false));
    public static final DeferredBlock<StoryFruitBlock> STORY_FRUIT_BLOCK = ModBlocks.BLOCKS.registerBlock("story_fruit_block", StoryFruitBlock::new,
            p -> p.mapColor(MapColor.GOLD).noCollision().instabreak().sound(SoundType.WOOD).noOcclusion().lightLevel(s -> 6).pushReaction(PushReaction.DESTROY));

    public static final DeferredItem<net.minecraft.world.item.BlockItem> STORY_SAPLING_ITEM = ModItems.ITEMS.registerItem("anansi_story_tree",
            p -> new com.example.animalfolklore.item.TooltipBlockItem(STORY_SAPLING.get(), p, "anansi_story_tree", 3), p -> p.rarity(Rarity.RARE));
    public static final DeferredItem<net.minecraft.world.item.BlockItem> CLOUD_LEAVES_ITEM = ModItems.ITEMS.registerSimpleBlockItem("story_cloud_leaves", CLOUD_LEAVES);
    /** 이야기 열매: 허기 1칸, 먹으면 경험치 40. */
    public static final DeferredItem<StoryFruitItem> STORY_FRUIT = ModItems.ITEMS.registerItem("story_fruit", StoryFruitItem::new,
            p -> p.food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).alwaysEdible().build()).rarity(Rarity.UNCOMMON));

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AnimalFolklore.MODID);
    public static final java.util.function.Supplier<BlockEntityType<StorySaplingBlockEntity>> STORY_SAPLING_BE =
            BLOCK_ENTITIES.register("anansi_story_tree", () -> new BlockEntityType<>(StorySaplingBlockEntity::new, java.util.Set.of(STORY_SAPLING.get())));
    public static final java.util.function.Supplier<BlockEntityType<StoryCrownBlockEntity>> STORY_CROWN_BE =
            BLOCK_ENTITIES.register("anansi_story_crown", () -> new BlockEntityType<>(StoryCrownBlockEntity::new, java.util.Set.of(STORY_CROWN.get())));

    public static List<DeferredItem<? extends Item>> tabItems() {
        List<DeferredItem<? extends Item>> out = new java.util.ArrayList<>(List.<DeferredItem<? extends Item>>of(FUR_COAT, MAMMOTH_BONE_ARMOR, HALO, MOKELE_GLOVES, SIMURGH_NECKLACE, KRAMPUS_BRACELET, HELL_WARDEN_BELT, POOKA_SPURS, TROLL_TUSK_SWORD, SCALE_SHIELD, VENOM_SCALE_SHIELD,
                STORY_SAPLING_ITEM, CLOUD_LEAVES_ITEM, STORY_FRUIT));
        out.addAll(CommonGear.tabItems());
        out.addAll(EliteGear.tabItems());
        out.addAll(FolkGear2.tabItems());
        out.addAll(HumbabaGear.tabItems());
        out.addAll(SpoilsGear.tabItems());
        return out;
    }

    public static void init(IEventBus modBus) {
        BLOCK_ENTITIES.register(modBus);
        CommonGear.init(modBus);
        EliteGear.init();
        FolkGear2.init();
        HumbabaGear.init();
        SpoilsGear.init();
        NeoForge.EVENT_BUS.addListener(CraftEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(CraftEvents::onBreakSpeed);
        NeoForge.EVENT_BUS.addListener(FolkTrinkets::onTick);
        NeoForge.EVENT_BUS.addListener(FolkTrinkets::onDamaged);
        NeoForge.EVENT_BUS.addListener(SimurghNecklace::onTick);
        NeoForge.EVENT_BUS.addListener(SimurghNecklace::onHeal);
        NeoForge.EVENT_BUS.addListener(SimurghNecklace::onDamaged);
        NeoForge.EVENT_BUS.addListener(CraftEvents::onDamage);
        NeoForge.EVENT_BUS.addListener(CraftEvents::onDamaged);
        NeoForge.EVENT_BUS.addListener(CraftEvents::onShieldBlock);
    }
}
