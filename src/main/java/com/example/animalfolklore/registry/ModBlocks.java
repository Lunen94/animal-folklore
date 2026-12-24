package com.example.animalfolklore.registry;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.block.ThatchBlocks;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 한옥 건축 블록. */
public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AnimalFolklore.MODID);

    // ---- 기와: 벽돌을 숯·석탄과 함께 구워 만든 검은 기와. 곡괭이로 캔다. ----

    private static BlockBehaviour.Properties giwa(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_GRAY).requiresCorrectToolForDrops().strength(2.0f, 6.0f).sound(SoundType.DEEPSLATE_TILES);
    }

    public static final DeferredBlock<Block> GIWA_TILES =
            BLOCKS.registerSimpleBlock("giwa_tiles", ModBlocks::giwa);
    public static final DeferredBlock<StairBlock> GIWA_TILE_STAIRS =
            BLOCKS.registerBlock("giwa_tile_stairs", p -> new StairBlock(GIWA_TILES.get().defaultBlockState(), p), ModBlocks::giwa);
    public static final DeferredBlock<SlabBlock> GIWA_TILE_SLAB =
            BLOCKS.registerBlock("giwa_tile_slab", SlabBlock::new, ModBlocks::giwa);

    // ---- 초가: 짚을 엮은 이엉. 괭이로 빨리 캐고, 불에 잘 탄다. ----

    private static BlockBehaviour.Properties thatch(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_YELLOW).strength(0.5f).sound(SoundType.GRASS).ignitedByLava();
    }

    public static final DeferredBlock<ThatchBlocks.Thatch> THATCH =
            BLOCKS.registerBlock("thatch", ThatchBlocks.Thatch::new, ModBlocks::thatch);
    public static final DeferredBlock<ThatchBlocks.ThatchStairs> THATCH_STAIRS =
            BLOCKS.registerBlock("thatch_stairs", p -> new ThatchBlocks.ThatchStairs(THATCH.get().defaultBlockState(), p), ModBlocks::thatch);
    public static final DeferredBlock<ThatchBlocks.ThatchSlab> THATCH_SLAB =
            BLOCKS.registerBlock("thatch_slab", ThatchBlocks.ThatchSlab::new, ModBlocks::thatch);

    // ---- 산삼: 거대 타이가·어두운 숲 깊은 곳에 드물게 나는 약초. 캐면 산삼(먹으면 최대 체력 +1칸). ----

    public static final DeferredBlock<FlowerBlock> WILD_GINSENG =
            BLOCKS.registerBlock("wild_ginseng", p -> new FlowerBlock(MobEffects.REGENERATION, 8.0f, p),
                    p -> p.mapColor(MapColor.PLANT).noCollision().instabreak().sound(SoundType.GRASS)
                            .offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY));

    // ---- 주작의 제단: 화산 둥지 한가운데. 주작의 공물을 바치면 주작이 날아온다. 흑요석만큼 단단하다. ----

    /** 중간보스 둥지 돌 (사방신 신전 밖 중간보스 전용 자리). 아이템 없음. */
    public static final DeferredBlock<com.example.animalfolklore.block.MidbossNestBlock> MIDBOSS_NEST =
            BLOCKS.registerBlock("midboss_nest", com.example.animalfolklore.block.MidbossNestBlock::new,
                    p -> p.mapColor(MapColor.COLOR_BLACK).strength(-1.0f, 3600000.0f).lightLevel(state -> 10).sound(SoundType.POLISHED_DEEPSLATE));

    /** 문양 발판 (보스 싸움터의 파훼 장치 자리). 아이템 없음. */
    public static final DeferredBlock<com.example.animalfolklore.arena.GimmickPadBlock> GIMMICK_PAD =
            BLOCKS.registerBlock("gimmick_pad", com.example.animalfolklore.arena.GimmickPadBlock::new,
                    p -> p.mapColor(MapColor.STONE).strength(3.0f, 3600000.0f).noLootTable().forceSolidOn().pushReaction(PushReaction.BLOCK).sound(SoundType.POLISHED_DEEPSLATE)
                            .lightLevel(s -> s.getValue(com.example.animalfolklore.arena.GimmickPadBlock.GLOW) == 0 ? 2 : s.getValue(com.example.animalfolklore.arena.GimmickPadBlock.GLOW) == 1 ? 10 : 15));

    public static final DeferredBlock<com.example.animalfolklore.block.VermilionAltarBlock> VERMILION_ALTAR =
            BLOCKS.registerBlock("vermilion_altar", com.example.animalfolklore.block.VermilionAltarBlock::new,
                    p -> p.mapColor(MapColor.COLOR_RED).requiresCorrectToolForDrops().strength(50.0f, 1200.0f)
                            .lightLevel(state -> 12).sound(SoundType.POLISHED_DEEPSLATE));

    // ---- 현무의 제단: 해저 신전 한가운데. 현무의 공물을 바치면 현무가 북쪽 연못에서 솟아오른다. ----

    public static final DeferredBlock<com.example.animalfolklore.block.BlackTortoiseAltarBlock> BLACK_TORTOISE_ALTAR =
            BLOCKS.registerBlock("black_tortoise_altar", com.example.animalfolklore.block.BlackTortoiseAltarBlock::new,
                    p -> p.mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(50.0f, 1200.0f)
                            .lightLevel(state -> 12).sound(SoundType.POLISHED_DEEPSLATE));

    // ---- 백호의 제단: 산봉우리 산신각 안. 백호의 공물을 바치면 백호가 서쪽 굴에서 뛰쳐나온다. ----

    public static final DeferredBlock<com.example.animalfolklore.block.WhiteTigerAltarBlock> WHITE_TIGER_ALTAR =
            BLOCKS.registerBlock("white_tiger_altar", com.example.animalfolklore.block.WhiteTigerAltarBlock::new,
                    p -> p.mapColor(MapColor.SNOW).requiresCorrectToolForDrops().strength(50.0f, 1200.0f)
                            .lightLevel(state -> 12).sound(SoundType.STONE));

    // ---- 청룡의 제단: 하늘섬 정자 안. 청룡의 공물을 바치면 동쪽 구름 속에서 청룡이 나타난다. ----

    public static final DeferredBlock<com.example.animalfolklore.block.AzureDragonAltarBlock> AZURE_DRAGON_ALTAR =
            BLOCKS.registerBlock("azure_dragon_altar", com.example.animalfolklore.block.AzureDragonAltarBlock::new,
                    p -> p.mapColor(MapColor.COLOR_LIGHT_BLUE).requiresCorrectToolForDrops().strength(50.0f, 1200.0f)
                            .lightLevel(state -> 12).sound(SoundType.STONE));

    private ModBlocks() {}

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
