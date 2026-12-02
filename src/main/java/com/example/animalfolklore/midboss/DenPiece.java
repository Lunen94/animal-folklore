package com.example.animalfolklore.midboss;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * 보금자리: 배만 한 주인이 돌아다닐 지름 약 50블록의 둥근 마당, 둘레의 기둥 열둘, 한가운데 보금자리 돌.
 * 마당 위(높이 28)는 비워 나무·바위를 걷어 내고, 아래가 비었으면 받침을 채운다. 무늬와 재료는 주인마다 다르다.
 */
public class DenPiece extends StructurePiece {
    static final int R = 24;
    private final BlockPos c;
    private final int kind;

    public DenPiece(int kind, BlockPos center) {
        super(MidbossRegistry.DEN_PIECE.get(), 0, new BoundingBox(center.getX() - R - 2, center.getY() - 10, center.getZ() - R - 2,
                center.getX() + R + 2, center.getY() + 30, center.getZ() + R + 2));
        this.kind = kind;
        this.c = center;
    }

    public DenPiece(CompoundTag tag) {
        super(MidbossRegistry.DEN_PIECE.get(), tag);
        this.kind = tag.getIntOr("Kind", 0);
        this.c = new BlockPos(tag.getIntOr("CX", 0), tag.getIntOr("CY", 0), tag.getIntOr("CZ", 0));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("Kind", this.kind);
        tag.putInt("CX", this.c.getX());
        tag.putInt("CY", this.c.getY());
        tag.putInt("CZ", this.c.getZ());
    }

    private static int hash(int x, int z) {
        int h = x * 73428767 ^ z * 912931;
        return ((h * 1103515245 + 12345) >>> 16) & 0xFF;
    }

    private void set(WorldGenLevel level, BoundingBox chunk, int dx, int dy, int dz, BlockState st) {
        BlockPos p = this.c.offset(dx, dy, dz);
        if (chunk.isInside(p)) level.setBlock(p, st, 2);
    }

    private BlockState get(WorldGenLevel level, int dx, int dy, int dz) {
        return level.getBlockState(this.c.offset(dx, dy, dz));
    }

    private static BlockState b(net.minecraft.world.level.block.Block block) {
        return block.defaultBlockState();
    }

    /** 주인마다: 바닥 둘, 테두리, 받침, 기둥, 기둥 머리, 기둥 높이. */
    private record Style(BlockState floorA, BlockState floorB, BlockState rim, BlockState base, BlockState pillar, BlockState cap, int height) {}

    private Style style() {
        return switch (this.kind) {
            case 0 -> new Style(b(Blocks.MUD), b(Blocks.PACKED_MUD), b(Blocks.MUD_BRICKS), b(Blocks.MUD), b(Blocks.MANGROVE_LOG), b(Blocks.MANGROVE_ROOTS), 9);
            case 1 -> new Style(b(Blocks.STONE), b(Blocks.ANDESITE), b(Blocks.COBBLESTONE), b(Blocks.STONE), b(Blocks.POLISHED_ANDESITE), b(Blocks.WHITE_WOOL), 16);
            case 2 -> new Style(b(Blocks.RED_SANDSTONE), b(Blocks.TERRACOTTA), b(Blocks.CUT_RED_SANDSTONE), b(Blocks.RED_SANDSTONE), b(Blocks.ORANGE_TERRACOTTA), b(Blocks.BONE_BLOCK), 12);
            case 3 -> new Style(b(Blocks.WEATHERED_CUT_COPPER), b(Blocks.OXIDIZED_CUT_COPPER), b(Blocks.CUT_COPPER), b(Blocks.STONE), b(Blocks.CHISELED_COPPER), b(Blocks.GOLD_BLOCK), 10);
            case 4 -> new Style(b(Blocks.PODZOL), b(Blocks.MOSS_BLOCK), b(Blocks.COARSE_DIRT), b(Blocks.DIRT), b(Blocks.SPRUCE_LOG), b(Blocks.SPRUCE_LEAVES), 18);
            case 5 -> new Style(b(Blocks.JUNGLE_PLANKS), b(Blocks.STRIPPED_JUNGLE_WOOD), b(Blocks.GOLD_BLOCK), b(Blocks.JUNGLE_LOG), b(Blocks.JUNGLE_LOG), b(Blocks.GOLD_BLOCK), 14);
            case 6 -> new Style(b(Blocks.BASALT), b(Blocks.SMOOTH_BASALT), b(Blocks.POLISHED_BASALT), b(Blocks.BASALT), b(Blocks.POLISHED_BASALT), b(Blocks.MAGMA_BLOCK), 12);
            case 7 -> new Style(b(Blocks.BLACKSTONE), b(Blocks.POLISHED_BLACKSTONE), b(Blocks.POLISHED_BLACKSTONE_BRICKS), b(Blocks.BLACKSTONE), b(Blocks.POLISHED_BLACKSTONE_BRICKS), b(Blocks.MAGMA_BLOCK), 14);
            case 8 -> new Style(b(Blocks.DEEPSLATE_TILES), b(Blocks.POLISHED_DEEPSLATE), b(Blocks.DEEPSLATE_BRICKS), b(Blocks.COBBLED_DEEPSLATE), b(Blocks.OBSIDIAN), b(Blocks.CRYING_OBSIDIAN), 10);
            default -> new Style(b(Blocks.SOUL_SOIL), b(Blocks.BONE_BLOCK), b(Blocks.POLISHED_BLACKSTONE), b(Blocks.SOUL_SOIL), b(Blocks.BONE_BLOCK), b(Blocks.SOUL_LANTERN), 12);
        };
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random, BoundingBox chunk, ChunkPos chunkPos, BlockPos pivot) {
        Style st = this.style();
        BlockState air = b(Blocks.AIR);
        boolean nether = this.kind >= 6;
        int sky = nether ? 20 : 28;
        for (int dx = -R - 2; dx <= R + 2; dx++) for (int dz = -R - 2; dz <= R + 2; dz++) {
            double r = Math.sqrt(dx * dx + dz * dz);
            if (r > R + 2.5) continue;
            if (!chunk.isInside(this.c.getX() + dx, chunk.minY(), this.c.getZ() + dz)) continue;   // 이 청크 몫만
            int h = hash(dx, dz);
            // 받침: 아래가 비었으면 채운다 (요르문간드는 용암 바다 위 섬)
            for (int dy = -1; dy >= -9; dy--) {
                BlockState below = this.get(level, dx, dy, dz);
                if (!below.isAir() && below.getFluidState().isEmpty() && !below.is(net.minecraft.tags.BlockTags.LEAVES) && !below.is(net.minecraft.tags.BlockTags.LOGS)) break;
                if (r > R + 1 && dy < -3) break;
                this.set(level, chunk, dx, dy, dz, st.base);
            }
            BlockState floor = r > R ? st.rim : (h % 3 == 0 ? st.floorB : st.floorA);
            if (this.kind == 0 && r > 7 && r < R - 3 && h % 11 == 0) floor = b(Blocks.WATER);                    // 혼돈: 늪 웅덩이
            if (this.kind == 3 && (Math.abs(dx) == Math.abs(dz) || dx == 0 || dz == 0) && r < R) floor = b(Blocks.CUT_COPPER);   // 도철: 청동 무늬
            if (this.kind == 7 && h % 7 == 0 && r < R) floor = b(Blocks.MAGMA_BLOCK);                             // 수르트: 갈라진 불길
            if (this.kind == 5 && r > R - 2.5 && r <= R) floor = b(Blocks.GOLD_BLOCK);                            // 가루다: 금테
            this.set(level, chunk, dx, 0, dz, floor);
            // 마당 위를 비운다 (나무·바위)
            if (r <= R + 1) for (int dy = 1; dy <= sky; dy++) this.set(level, chunk, dx, dy, dz, air);
            // 바닥 장식
            if (r < R - 2 && r > 5 && h % 23 == 0) {
                BlockState deco = switch (this.kind) {
                    case 0 -> b(Blocks.MANGROVE_ROOTS);
                    case 1, 2, 3 -> b(Blocks.BONE_BLOCK);
                    case 4 -> b(Blocks.MOSSY_COBBLESTONE);
                    case 5 -> b(Blocks.JUNGLE_LEAVES);
                    case 6 -> b(Blocks.BASALT);
                    case 7 -> b(Blocks.BLACKSTONE);
                    case 8 -> b(Blocks.IRON_BARS);
                    default -> b(Blocks.BONE_BLOCK);
                };
                this.set(level, chunk, dx, 1, dz, deco);
            }
        }
        // 기둥 열둘 (반지름 R-2)
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6;
            int px = (int) Math.round(Math.cos(a) * (R - 2)), pz = (int) Math.round(Math.sin(a) * (R - 2));
            int ph = st.height + (i % 2 == 0 ? 2 : 0);
            for (int dy = 1; dy <= ph; dy++) {
                BlockState col = st.pillar;
                if (this.kind == 2) col = b(dy % 4 == 0 ? Blocks.WHITE_TERRACOTTA : dy % 4 == 2 ? Blocks.RED_TERRACOTTA : Blocks.ORANGE_TERRACOTTA);   // 도올: 악지 줄무늬
                this.set(level, chunk, px, dy, pz, col);
                if (this.kind == 4 || this.kind == 1) {                                                          // 훔바바·궁기: 굵은 기둥
                    this.set(level, chunk, px + 1, dy, pz, col);
                    this.set(level, chunk, px, dy, pz + 1, col);
                    this.set(level, chunk, px + 1, dy, pz + 1, col);
                }
            }
            this.set(level, chunk, px, ph + 1, pz, st.cap);
            if (this.kind == 4) {                                                                                  // 삼나무 머리
                for (int ox = -2; ox <= 3; ox++) for (int oz = -2; oz <= 3; oz++) for (int oy = 0; oy <= 2; oy++) {
                    if (Math.abs(ox - 0.5) + Math.abs(oz - 0.5) + oy * 1.5 <= 4) this.set(level, chunk, px + ox, ph + 1 + oy, pz + oz, st.cap);
                }
            }
            if (this.kind == 8 && i % 2 == 0) {                                                                    // 펜리르: 쇠사슬 (글레이프니르)
                for (int dy = 2; dy <= ph - 2; dy += 3) this.set(level, chunk, px, dy, pz + 1, b(Blocks.IRON_BARS));
            }
            if (this.kind == 5) this.set(level, chunk, px, ph + 2, pz, b(Blocks.LANTERN));
            if (this.kind == 7) this.set(level, chunk, px, ph + 2, pz, b(Blocks.CAMPFIRE));
            if (this.kind == 9) this.set(level, chunk, px, ph + 2, pz, b(Blocks.SOUL_LANTERN));
        }
        // 한가운데: 단과 보금자리 돌
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            if (dx * dx + dz * dz <= 10) this.set(level, chunk, dx, 0, dz, st.rim);
        }
        this.set(level, chunk, 0, 0, 0, MidbossRegistry.DEN_STONE.get().defaultBlockState().setValue(Den.KIND, this.kind));
    }
}
