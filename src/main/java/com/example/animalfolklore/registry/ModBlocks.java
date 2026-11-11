package com.example.animalfolklore.registry;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.block.ThatchBlocks;
import net.minecraft.world.level.block.Block;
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

    private ModBlocks() {}

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
