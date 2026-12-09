package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.registry.ModBlocks;
import com.example.animalfolklore.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import org.jspecify.annotations.Nullable;

/**
 * 라이주의 뇌신 신사 (사방신 신전 밖 라이주 전용 자리): 들판의 작은 신사.
 * 남쪽 붉은 문(도리이) → 돌길 → 북 모양 둥근 돌단(구리 테, 가운데 둥지 돌) → 뒤쪽 작은 신사 건물. 둘레 네 귀퉁이에 피뢰침 돌기둥.
 * 둥지 돌({@link com.example.animalfolklore.block.MidbossNestBlock}, 종류 2)이 라이주를 부른다.
 */
public class RaijuNestPiece extends StructurePiece {
    static final int HALF = 14, DRUM_R = 5;

    private final BlockPos center;   // 둥지 돌 아래 땅 높이

    public RaijuNestPiece(BlockPos center) {
        super(ModStructures.RAIJU_NEST_PIECE.get(), 0, new BoundingBox(
                center.getX() - HALF, center.getY() - 6, center.getZ() - HALF,
                center.getX() + HALF, center.getY() + 14, center.getZ() + HALF + 6));
        this.center = center;
    }

    public RaijuNestPiece(CompoundTag tag) {
        super(ModStructures.RAIJU_NEST_PIECE.get(), tag);
        this.center = new BlockPos(tag.getIntOr("CX", 0), tag.getIntOr("CY", 0), tag.getIntOr("CZ", 0));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("CX", this.center.getX());
        tag.putInt("CY", this.center.getY());
        tag.putInt("CZ", this.center.getZ());
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox box = this.getBoundingBox();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int cx = this.center.getX(), cy = this.center.getY(), cz = this.center.getZ();
        for (int x = Math.max(chunkBox.minX(), box.minX()); x <= Math.min(chunkBox.maxX(), box.maxX()); x++) {
            for (int z = Math.max(chunkBox.minZ(), box.minZ()); z <= Math.min(chunkBox.maxZ(), box.maxZ()); z++) {
                int dx = x - cx, dz = z - cz;
                for (int dy = -6; dy <= 14; dy++) {
                    BlockState s = this.blockAt(dx, dy, dz);
                    if (s != null) level.setBlock(pos.set(x, cy + dy, z), s, 2);
                }
            }
        }
    }

    private @Nullable BlockState blockAt(int dx, int dy, int dz) {
        int ax = Math.abs(dx);
        double r = Math.sqrt(dx * dx + dz * dz);
        boolean yard = ax <= 11 && dz >= -12 && dz <= 18;
        if (!yard) return null;
        // 마당: 땅을 고르고 자갈·풀, 아래는 흙으로 메움
        if (dy < 0) return dy >= -4 ? Blocks.DIRT.defaultBlockState() : null;
        if (dy == 0) {
            if (r <= DRUM_R + 1) return Blocks.POLISHED_ANDESITE.defaultBlockState();
            if (ax <= 1 && dz > DRUM_R) return Blocks.STONE_BRICKS.defaultBlockState();   // 돌길
            return (dx * 7 + dz * 13) % 5 == 0 ? Blocks.GRAVEL.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState();
        }
        // 북 모양 돌단: 2층, 구리 테
        if (r <= DRUM_R + 0.5 && dy <= 2) {
            if (dy == 2) {
                if (dx == 0 && dz == 0) return ModBlocks.MIDBOSS_NEST.get().defaultBlockState().setValue(com.example.animalfolklore.block.MidbossNestBlock.KIND, 2);
                if (r >= DRUM_R - 0.5) return Blocks.CUT_COPPER.defaultBlockState();
                return Math.floorMod(dx + dz, 2) == 0 ? Blocks.SMOOTH_STONE.defaultBlockState() : Blocks.POLISHED_DEEPSLATE.defaultBlockState();
            }
            return r >= DRUM_R - 0.5 ? Blocks.CUT_COPPER.defaultBlockState() : Blocks.SMOOTH_STONE.defaultBlockState();
        }
        if (dz == DRUM_R + 1 && ax <= 1 && dy == 1) return Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
        // 남쪽 붉은 문 (도리이), z = 14
        if (dz == 14) {
            if (ax == 3 && dy >= 1 && dy <= 6) return Blocks.STRIPPED_MANGROVE_LOG.defaultBlockState();
            if (dy == 7 && ax <= 5) return Blocks.RED_NETHER_BRICKS.defaultBlockState();
            if (dy == 8 && ax <= 6) return ax == 6 ? Blocks.RED_NETHER_BRICK_SLAB.defaultBlockState() : Blocks.DARK_OAK_PLANKS.defaultBlockState();
            if (dy == 5 && ax <= 3) return Blocks.RED_NETHER_BRICKS.defaultBlockState();
            if (dy == 6 && dx == 0) return Blocks.GOLD_BLOCK.defaultBlockState();
        }
        // 뒤쪽 작은 신사 건물: x ±5, z -11..-6
        if (ax <= 5 && dz >= -11 && dz <= -6) {
            if (dy == 1) return ax == 5 || dz == -11 || dz == -6 && ax > 1 ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState();
            boolean wall = ax == 5 || dz == -11;
            boolean post = (ax == 5) && (dz == -11 || dz == -6);
            if (dy >= 2 && dy <= 5) {
                if (post || dz == -6 && ax == 5) return Blocks.STRIPPED_MANGROVE_LOG.defaultBlockState();
                if (wall) return dy == 4 && dz == -11 && ax <= 1 ? Blocks.GOLD_BLOCK.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState();
                if (dz == -10 && dx == 0 && dy == 2) return Blocks.BELL.defaultBlockState();
                return Blocks.AIR.defaultBlockState();
            }
        }
        // 지붕 (처마를 낸 두 단)
        if (dy == 6 && ax <= 6 && dz >= -12 && dz <= -5) return ax == 6 || dz == -12 || dz == -5 ? Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState() : Blocks.DEEPSLATE_TILES.defaultBlockState();
        if (dy == 7 && ax <= 4 && dz >= -10 && dz <= -7) return Blocks.DEEPSLATE_TILES.defaultBlockState();
        if (dy == 8 && ax <= 4 && dz >= -9 && dz <= -8) return Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState();
        if (dy == 5 && ax == 6 && (dz == -5 || dz == -12)) return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        // 네 귀퉁이 피뢰침 돌기둥
        if (ax == 9 && (dz == -3 || dz == 9)) {
            if (dy >= 1 && dy <= 5) return Blocks.POLISHED_DEEPSLATE_WALL.defaultBlockState();
            if (dy == 6) return Blocks.LIGHTNING_ROD.defaultBlockState();
        }
        // 돌길 옆 석등
        if (ax == 3 && (dz == 9 || dz == 11) && dy >= 1 && dy <= 2) return dy == 1 ? Blocks.STONE_BRICK_WALL.defaultBlockState() : Blocks.LANTERN.defaultBlockState();
        if (dy <= 10) return Blocks.AIR.defaultBlockState();
        return null;
    }
}
