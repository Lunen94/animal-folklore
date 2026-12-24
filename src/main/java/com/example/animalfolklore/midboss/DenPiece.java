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
        super(MidbossRegistry.DEN_PIECE.get(), 0, kind <= 3
                ? caveBox(center)
                : new BoundingBox(center.getX() - R - 2, center.getY() - 10, center.getZ() - R - 2, center.getX() + R + 2, center.getY() + 30, center.getZ() + R + 2));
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
        if (this.kind <= 3) {
            this.cave(level, chunk);
            return;
        }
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

    // ================================================================== 사흉의 봉인 사당 + 지하 동굴 (kind 0~3)
    // 땅 위엔 봉인 사당 하나. 사당 안 네모 나선 계단으로 고정 높이(바닥 Y 20)의 큰 동굴까지 내려가고, 짧은 굴길로 동굴에 들어간다.
    // 동굴은 사당에서 북쪽(-Z)으로 CAVE_DZ 떨어진 곳 아래. 지면 높이와 상관없이 늘 같은 동굴이 생긴다.
    public static final int CAVE_Y = 20, CAVE_DZ = -20, CAVE_R = 28, CAVE_TOP = 35;   // CAVE_TOP 은 최소 높이: 실제 지붕은 지면 6칸 아래까지
    /** 예전 산 동굴과의 호환용 (dev 확인 명령이 쓴다). */
    public static final int RM = CAVE_R + 4;

    /** 주인마다: 사당 벽, 사당 바닥, 기둥, 지붕, 동굴 벽, 동굴 바닥 둘, 빛. */
    private record Cave(BlockState wall, BlockState floor, BlockState pillar, BlockState roof, BlockState caveWall, BlockState floorA, BlockState floorB, BlockState light, BlockState stairs, BlockState rock) {}

    private Cave caveStyle() {
        return switch (this.kind) {
            case 0 -> new Cave(b(Blocks.MUD_BRICKS), b(Blocks.PACKED_MUD), b(Blocks.MANGROVE_LOG), b(Blocks.DARK_OAK_PLANKS),
                    b(Blocks.MUD_BRICKS), b(Blocks.PACKED_MUD), b(Blocks.MUDDY_MANGROVE_ROOTS), b(Blocks.SHROOMLIGHT), b(Blocks.MUD_BRICK_STAIRS), b(Blocks.MOSSY_COBBLESTONE));          // 혼돈: 늪의 진흙 사당
            case 1 -> new Cave(b(Blocks.STONE_BRICKS), b(Blocks.POLISHED_ANDESITE), b(Blocks.POLISHED_DIORITE), b(Blocks.DEEPSLATE_TILES),
                    b(Blocks.POLISHED_ANDESITE), b(Blocks.STONE_BRICKS), b(Blocks.CRACKED_STONE_BRICKS), b(Blocks.SEA_LANTERN), b(Blocks.STONE_BRICK_STAIRS), b(Blocks.PACKED_ICE));  // 궁기: 바위 사당
            case 2 -> new Cave(b(Blocks.CUT_RED_SANDSTONE), b(Blocks.SMOOTH_RED_SANDSTONE), b(Blocks.CHISELED_RED_SANDSTONE), b(Blocks.RED_TERRACOTTA),
                    b(Blocks.CUT_RED_SANDSTONE), b(Blocks.RED_SANDSTONE), b(Blocks.TERRACOTTA), b(Blocks.SHROOMLIGHT), b(Blocks.RED_SANDSTONE_STAIRS), b(Blocks.TERRACOTTA));           // 도올: 붉은 사암 사당
            default -> new Cave(b(Blocks.CUT_COPPER), b(Blocks.WEATHERED_CUT_COPPER), b(Blocks.CHISELED_COPPER), b(Blocks.OXIDIZED_CUT_COPPER),
                    b(Blocks.CUT_COPPER), b(Blocks.WEATHERED_CUT_COPPER), b(Blocks.OXIDIZED_CUT_COPPER), b(Blocks.GLOWSTONE), b(Blocks.WEATHERED_CUT_COPPER_STAIRS), b(Blocks.TUFF));     // 도철: 청동 사당
        };
    }

    private static BoundingBox caveBox(BlockPos c) {
        return new BoundingBox(c.getX() - CAVE_R - 4, CAVE_Y - 3, c.getZ() + CAVE_DZ - CAVE_R - 4, c.getX() + CAVE_R + 4, Math.max(c.getY() + 14, CAVE_Y + CAVE_TOP + 4), c.getZ() + 8);
    }

    private boolean soft(BlockState s) {
        return s.isAir() || !s.getFluidState().isEmpty() || s.canBeReplaced() || s.is(net.minecraft.tags.BlockTags.LEAVES) || s.is(net.minecraft.tags.BlockTags.LOGS);
    }

    /** 동굴 안쪽인지 (동굴 가운데·바닥 기준). top = 지붕 높이(바닥 기준): 벽은 지붕 9칸 아래까지 곧게, 그 위는 둥근 지붕. */
    private static boolean inCave(int dx, int dy, int dz, int top) {
        if (dy <= 0 || dy >= top || dz > FLAT) return false;   // 남쪽은 곧은 절벽 (계단이 붙는 벽)
        double r = Math.sqrt(dx * dx + dz * dz);
        double wall = CAVE_R + (hash(dx / 3, dz / 3 + dy / 4) % 3) - 1;
        int straight = top - 9;
        if (dy <= straight) return r <= wall;
        double k = (dy - straight) / 9.0;
        return r <= wall * Math.sqrt(1 - k * k);
    }

    /** 남쪽 곧은 절벽 (동굴 가운데 기준 z). 계단은 이 벽에 붙어 지그재그로 내려간다: 벽 줄(걷는 칸 FLAT-1·FLAT, 난간 FLAT-2)과
     *  바깥 줄(걷는 칸 FLAT-4·FLAT-3, 난간 FLAT-5)을 번갈아, 한 줄은 x -RUN..RUN 을 한 칸에 한 단씩, 끝에서 층계참으로 줄을 바꾼다. */
    static final int FLAT = 20, RUN = 16;

    private BlockState getAbs(WorldGenLevel level, int dx, int y, int dz) {
        return level.getBlockState(new BlockPos(this.c.getX() + dx, y, this.c.getZ() + dz));
    }

    /** 지그재그 계단 한 칸 (걷는 칸 둘 + 난간, 밑은 바위 턱, 위는 머리 공간). dir: 내려가는 쪽 (+1 동, -1 서). */
    private void ledgeCell(WorldGenLevel level, BoundingBox chunk, Cave st, int x, int y, int row, int dir, int F, int cz0) {
        int walkA = row == 0 ? FLAT - 1 : FLAT - 4, rail = row == 0 ? FLAT - 2 : FLAT - 5;
        var face = dir > 0 ? net.minecraft.core.Direction.WEST : net.minecraft.core.Direction.EAST;
        for (int dzr = rail; dzr <= walkA + 1; dzr++) {
            for (int d = 1; d <= 3; d++) this.setAbs(level, chunk, x, y - d, cz0 + dzr, st.rock);
            if (dzr == rail) {
                this.setAbs(level, chunk, x, y, cz0 + dzr, st.wall);
                this.setAbs(level, chunk, x, y + 1, cz0 + dzr, st.wall);
                if (Math.floorMod(x, 6) == 3) this.setAbs(level, chunk, x, y + 2, cz0 + dzr, b(Blocks.LANTERN));
            } else {
                this.setAbs(level, chunk, x, y, cz0 + dzr, st.stairs.setValue(net.minecraft.world.level.block.StairBlock.FACING, face));
                for (int d = 1; d <= 3; d++) if (y + d < F) this.setAbs(level, chunk, x, y + d, cz0 + dzr, b(Blocks.AIR));
            }
        }
    }

    /** 사당 바닥(dy 0)에서 머리 위가 트여야 하는 벽 계단 칸 (계단 높이가 바닥 2칸 아래 이내). */
    private boolean ledgeHole(int dx, int dz) {
        int rz = dz - CAVE_DZ;
        return dx >= 0 && dx <= 2 && (rz == FLAT - 1 || rz == FLAT);                    // 첫 세 단 위 (셋째 단으로 내려설 때 머리가 바닥에 닿지 않게)
    }

    /** 사당 아래 5x5 나선 계단 둘레 16칸 (한 바퀴에 16칸 내려간다). */
    private static final int[][] SPIRAL = com.example.animalfolklore.worldgen.SpiralStair.PATH;

    private void setAbs(WorldGenLevel level, BoundingBox chunk, int dx, int y, int dz, BlockState st) {
        BlockPos p = new BlockPos(this.c.getX() + dx, y, this.c.getZ() + dz);
        if (chunk.isInside(p)) level.setBlock(p, st, 2);
    }

    // ------------------------------------------------------------------ 주인마다 다른 재질과 꾸밈 (2026-12-24)

    private static double h3(int x, int y, int z, int salt) {
        long h = x * 341873128712L ^ y * 132897987541L ^ z * 42317861L ^ salt * 0x9E3779B97F4A7C15L;
        h = (h ^ (h >>> 33)) * 0xff51afd7ed558ccdL;
        h ^= h >>> 33;
        return (h & 0xFFFF) / 65535.0;
    }

    /** 부드러운 3차원 잡음 (0..1). */
    private static double vn(double x, double y, double z, double scale, int salt) {
        x /= scale;
        y /= scale;
        z /= scale;
        int ix = (int) Math.floor(x), iy = (int) Math.floor(y), iz = (int) Math.floor(z);
        double fx = x - ix, fy = y - iy, fz = z - iz, v = 0;
        fx = fx * fx * (3 - 2 * fx);
        fy = fy * fy * (3 - 2 * fy);
        fz = fz * fz * (3 - 2 * fz);
        for (int a = 0; a < 2; a++) for (int c = 0; c < 2; c++) for (int d = 0; d < 2; d++)
            v += h3(ix + a, iy + c, iz + d, salt) * (a == 0 ? 1 - fx : fx) * (c == 0 ? 1 - fy : fy) * (d == 0 ? 1 - fz : fz);
        return v;
    }

    private static final net.minecraft.world.level.block.Block[] STRATA = {Blocks.TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.YELLOW_TERRACOTTA, Blocks.TERRACOTTA, Blocks.BROWN_TERRACOTTA,
            Blocks.RED_TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.TERRACOTTA, Blocks.WHITE_TERRACOTTA, Blocks.LIGHT_GRAY_TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.RED_TERRACOTTA};

    private static BlockState strata(int x, int y, int z) {
        return b(STRATA[Math.floorMod(y + (int) Math.round(vn(x, 0, z, 14, 5) * 3), STRATA.length)]);
    }

    /** 동굴 벽·천장. x, z 는 동굴 가운데 기준, dy 는 바닥 기준. */
    private BlockState wallAt(int x, int dy, int z) {
        double n = vn(x, dy * 1.4, z, 5, 11), h = h3(x, dy, z, 12);
        return switch (this.kind) {
            case 0 -> n < 0.3 ? b(Blocks.MOSS_BLOCK) : n < 0.44 ? b(Blocks.MUDDY_MANGROVE_ROOTS) : n < 0.62 ? b(Blocks.PACKED_MUD) : n < 0.72 ? b(Blocks.ROOTED_DIRT) : b(Blocks.MUD);
            case 1 -> h < 0.004 ? b(Blocks.SEA_LANTERN) : n < 0.3 ? b(Blocks.PACKED_ICE) : n < 0.42 ? b(Blocks.CALCITE) : n < 0.6 ? b(Blocks.ANDESITE) : n < 0.7 ? b(Blocks.TUFF) : b(Blocks.STONE);
            case 2 -> strata(x, dy, z);
            default -> {
                double a = Math.toDegrees(Math.atan2(z, x));
                if (dy % 9 == 1) yield b(Blocks.WAXED_CHISELED_COPPER);
                if (Math.floorMod((int) Math.round(a), 30) < 4) yield b(Blocks.WAXED_EXPOSED_CUT_COPPER);
                yield n < 0.36 ? b(Blocks.WAXED_OXIDIZED_CUT_COPPER) : n < 0.52 ? b(Blocks.WAXED_WEATHERED_CUT_COPPER) : n < 0.66 ? b(Blocks.TUFF_BRICKS) : b(Blocks.WAXED_WEATHERED_COPPER);
            }
        };
    }

    private BlockState floorAt(int x, int z) {
        double n = vn(x, 0, z, 6, 21), h = h3(x, 0, z, 22), r = Math.sqrt(x * x + z * z);
        return switch (this.kind) {
            case 0 -> n > 0.63 && r > 8 && r < 25 && z < FLAT - 7 ? b(Blocks.WATER) : n > 0.55 ? b(Blocks.MUD) : n > 0.4 ? b(Blocks.PACKED_MUD) : h < 0.5 ? b(Blocks.MOSS_BLOCK) : b(Blocks.ROOTED_DIRT);
            case 1 -> n > 0.66 ? b(Blocks.PACKED_ICE) : n > 0.48 ? b(Blocks.SNOW_BLOCK) : n > 0.32 ? b(Blocks.STONE) : h < 0.5 ? b(Blocks.GRAVEL) : b(Blocks.ANDESITE);
            case 2 -> n > 0.6 ? b(Blocks.SMOOTH_RED_SANDSTONE) : n > 0.36 ? b(Blocks.RED_SANDSTONE) : h < 0.6 ? b(Blocks.TERRACOTTA) : b(Blocks.COARSE_DIRT);
            default -> {
                int ring = (int) Math.round(r), m = Math.floorMod(x, 8), k = Math.floorMod(z, 8);
                if (ring == 9 || ring == 18 || ring == 26) yield b(Blocks.WAXED_CUT_COPPER);
                // 뇌문(雷文): 네모 소용돌이
                boolean spiral = m == 0 || k == 0 && m < 7 || m == 6 && k < 7 && k > 0 || k == 6 && m > 1 && m < 7 || m == 2 && k > 1 && k < 7 || k == 2 && m > 1 && m < 5;
                yield spiral ? b(Blocks.WAXED_OXIDIZED_CUT_COPPER) : h < 0.5 ? b(Blocks.TUFF_BRICKS) : b(Blocks.POLISHED_TUFF);
            }
        };
    }

    /** 동굴 안에서만 놓는다 (dy = 바닥 기준). */
    private void in(WorldGenLevel level, BoundingBox chunk, int x, int dy, int z, int top, BlockState st) {
        if (dy == 0 || inCave(x, dy, z, top)) this.setAbs(level, chunk, x, CAVE_Y + dy, CAVE_DZ + z, st);
    }

    private static int ceiling(int x, int z, int top) {
        for (int dy = 1; dy <= top; dy++) if (!inCave(x, dy, z, top)) return dy;
        return top;
    }

    private void decorate(WorldGenLevel level, BoundingBox chunk, int top) {
        switch (this.kind) {
            case 0 -> this.swamp(level, chunk, top);
            case 1 -> this.eyrie(level, chunk, top);
            case 2 -> this.canyon(level, chunk, top);
            default -> this.treasury(level, chunk, top);
        }
    }

    /** 혼돈: 천장까지 뒤엉킨 맹그로브, 늘어진 뿌리, 커다란 버섯. */
    private void swamp(WorldGenLevel level, BoundingBox chunk, int top) {
        int[][] trees = {{14, 6}, {-13, 9}, {-15, -8}, {5, -17}, {17, -10}, {-4, -21}};
        for (int t = 0; t < trees.length; t++) {
            int tx = trees[t][0], tz = trees[t][1], c = ceiling(tx, tz, top);
            for (int dy = 0; dy < c; dy++) {
                double sway = Math.sin(dy * 0.35 + t) * 1.6, sw2 = Math.cos(dy * 0.3 + t * 2) * 1.4;
                int cx = tx + (int) Math.round(sway), cz = tz + (int) Math.round(sw2);
                double rad = 1.3 + Math.max(0, 3.5 - dy) * 0.75 + Math.max(0, dy - (c - 5)) * 0.8;
                for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) {
                    double d = Math.sqrt(x * x + z * z);
                    if (d > rad) continue;
                    if (d > 1.5 && h3(cx + x, dy, cz + z, 31) < 0.45) continue;
                    this.in(level, chunk, cx + x, dy, cz + z, top, d > 1.4 ? b(Blocks.MANGROVE_ROOTS) : b(Blocks.MANGROVE_WOOD));
                }
            }
        }
        for (int i = 0; i < 46; i++) {   // 늘어진 뿌리와 빛 덩이
            int x = (int) ((h3(i, 1, 0, 32) - 0.5) * 50), z = (int) ((h3(i, 2, 0, 32) - 0.5) * 50), c = ceiling(x, z, top), len = 3 + (int) (h3(i, 3, 0, 32) * 9);
            if (c < 14) continue;
            for (int k = 1; k <= len; k++) this.in(level, chunk, x, c - k, z, top, k == len ? i % 3 == 0 ? b(Blocks.SHROOMLIGHT) : b(Blocks.MANGROVE_ROOTS) : b(Blocks.MANGROVE_ROOTS));
        }
        int[][] shrooms = {{20, 2, 7}, {-21, 1, 6}, {-9, -20, 8}, {13, -19, 6}, {-20, -13, 5}, {22, -5, 5}};
        for (int i = 0; i < shrooms.length; i++) {
            int[] m = shrooms[i];
            BlockState cap = (i % 2 == 0 ? Blocks.RED_MUSHROOM_BLOCK : Blocks.BROWN_MUSHROOM_BLOCK).defaultBlockState();
            for (int dy = 1; dy < m[2]; dy++) this.in(level, chunk, m[0], dy, m[1], top, b(Blocks.MUSHROOM_STEM));
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
                int q = x * x + z * z;
                if (q <= 10) this.in(level, chunk, m[0] + x, m[2], m[1] + z, top, q <= 1 ? b(Blocks.SHROOMLIGHT) : cap);
                if (q <= 4) this.in(level, chunk, m[0] + x, m[2] + 1, m[1] + z, top, cap);
                if (q > 7 && q <= 11) this.in(level, chunk, m[0] + x, m[2] - 1, m[1] + z, top, cap);
            }
        }
    }

    /** 궁기: 얼음 바위 이빨 사이의 새 둥지. */
    private void eyrie(WorldGenLevel level, BoundingBox chunk, int top) {
        int[][] spires = {{21, 4, 15}, {-20, 8, 13}, {-22, -7, 19}, {-10, -21, 14}, {8, -22, 20}, {21, -10, 12}, {19, 12, 9}};
        for (int[] sp : spires) for (int dy = 0; dy <= sp[2]; dy++) {
            double rad = 3.4 * (1 - dy / (sp[2] + 1.0)) + 0.35;
            int lx = (int) Math.round(-sp[0] * 0.012 * dy), lz = (int) Math.round(-sp[1] * 0.012 * dy);
            for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++)
                if (Math.sqrt(x * x + z * z) <= rad + (h3(sp[0] + x, dy / 2, z, 41) - 0.5) * 0.9)
                    this.in(level, chunk, sp[0] + lx + x, dy, sp[1] + lz + z, top, dy > sp[2] * 0.72 ? b(Blocks.BLUE_ICE) : dy > sp[2] * 0.5 ? b(Blocks.PACKED_ICE) : h3(x, dy, z, 42) < 0.3 ? b(Blocks.TUFF) : b(Blocks.STONE));
        }
        for (int i = 0; i < 40; i++) {   // 고드름 바위
            int x = (int) ((h3(i, 1, 0, 43) - 0.5) * 50), z = (int) ((h3(i, 2, 0, 43) - 0.5) * 50), c = ceiling(x, z, top), len = 3 + (int) (h3(i, 3, 0, 43) * 8);
            if (c < 16) continue;
            for (int k = 1; k <= len; k++) {
                int w = k < len * 0.45 ? 1 : 0;
                for (int ox = -w; ox <= w; ox++) for (int oz = -w; oz <= w; oz++) if (Math.abs(ox) + Math.abs(oz) <= w) this.in(level, chunk, x + ox, c - k, z + oz, top, k > len - 2 ? b(Blocks.BLUE_ICE) : b(Blocks.PACKED_ICE));
            }
        }
        for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) {   // 뼈와 통나무로 엮은 둥지 (낮은 테두리, 네 군데 트임)
            double d = Math.sqrt(x * x + z * z);
            if (d < 5.6 && d > 3.3) this.in(level, chunk, x, 0, z, top, h3(x, 0, z, 44) < 0.7 ? b(Blocks.HAY_BLOCK) : b(Blocks.WHITE_WOOL));
            if (d < 5.6 || d > 7.6 || Math.abs(x) <= 1 || Math.abs(z) <= 1) continue;
            double h = h3(x, 1, z, 45);
            var axis = h < 0.5 ? net.minecraft.core.Direction.Axis.X : net.minecraft.core.Direction.Axis.Z;
            BlockState log = (h < 0.3 ? Blocks.BONE_BLOCK : h < 0.65 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_LOG).defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS, axis);
            this.in(level, chunk, x, 1, z, top, log);
            if (d > 6.4 && h > 0.6) this.in(level, chunk, x, 2, z, top, log);
        }
    }

    /** 도올: 층진 붉은 협곡, 버섯바위와 거대한 짐승의 갈비뼈. */
    private void canyon(WorldGenLevel level, BoundingBox chunk, int top) {
        int[][] hoodoos = {{17, 7, 12}, {-17, 8, 15}, {-20, -8, 11}, {20, -8, 17}, {-23, 1, 8}};
        for (int[] hd : hoodoos) for (int dy = 0; dy <= hd[2]; dy++) {
            double t = dy / (double) hd[2], rad = t > 0.8 ? 3.3 : 2.5 - 1.3 * Math.sin(t / 0.8 * Math.PI) + (h3(hd[0], dy, 0, 51) - 0.5) * 0.7;
            for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) if (Math.sqrt(x * x + z * z) <= rad) this.in(level, chunk, hd[0] + x, dy, hd[1] + z, top, t > 0.8 ? b(Blocks.RED_SANDSTONE) : strata(hd[0] + x, dy + 3, hd[1] + z));
        }
        for (int k = 0; k < 5; k++) {   // 갈비뼈: 북쪽 벽에서 가운데 쪽으로 줄지어 선 뼈 아치
            int z = -11 - k * 3, half = 8 - Math.abs(k - 1), high = 10 - Math.abs(k - 1);
            for (int sx = -1; sx <= 1; sx += 2) for (double a = 0; a <= 1.42; a += 0.03) {
                int x = (int) Math.round(sx * half * Math.cos(a * 0.98)), y = (int) Math.round(high * Math.sin(a));
                boolean broken = k == 2 && sx > 0 && a > 0.8;
                if (!broken && y >= 0) this.in(level, chunk, x, y, z, top, b(Blocks.BONE_BLOCK));
                if (!broken && y >= 0 && a < 0.7) this.in(level, chunk, x, y, z - 1, top, b(Blocks.BONE_BLOCK));
            }
        }
        for (int z = -25; z <= -9; z++) {   // 등뼈
            this.in(level, chunk, 0, 10, z, top, b(Blocks.BONE_BLOCK).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS, net.minecraft.core.Direction.Axis.Z));
            if (Math.floorMod(z, 3) == 1) this.in(level, chunk, 0, 11, z, top, b(Blocks.BONE_BLOCK));
        }
        for (int i = 0; i < 26; i++) {   // 바닥의 돌 부스러기와 마른 덤불, 벽 틈의 불빛
            int x = (int) ((h3(i, 1, 0, 53) - 0.5) * 48), z = (int) ((h3(i, 2, 0, 53) - 0.5) * 44);
            if (Math.hypot(x, z) < 9 || z > FLAT - 7) continue;
            if (i % 3 == 0) {
                this.in(level, chunk, x, 0, z, top, b(Blocks.RED_SAND));
                this.in(level, chunk, x, 1, z, top, b(Blocks.DEAD_BUSH));
            } else {
                this.in(level, chunk, x, 1, z, top, b(Blocks.RED_SANDSTONE_SLAB));
            }
        }
    }

    /** 도철: 청동 보물간. 거대한 솥과 쏟아진 금. */
    private void treasury(WorldGenLevel level, BoundingBox chunk, int top) {
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) {   // 큰 기둥 넷 (모서리), 받침과 금띠
            int cx = sx * 15, cz = sz * 11 - 2, c = ceiling(cx, cz, top);
            for (int dy = 0; dy < c; dy++) {
                int w = dy <= 2 || dy >= c - 3 ? 2 : 1;
                for (int x = -w; x <= w; x++) for (int z = -w; z <= w; z++) {
                    if (w == 2 && Math.abs(x) == 2 && Math.abs(z) == 2) continue;
                    BlockState st = dy == 3 || dy == c - 4 || dy == 12 ? b(Blocks.GOLD_BLOCK) : (Math.abs(x) + Math.abs(z)) == w ? b(Blocks.WAXED_CHISELED_COPPER) : b(Blocks.WAXED_EXPOSED_CUT_COPPER);
                    this.in(level, chunk, cx + x, dy, cz + z, top, st);
                }
            }
        }
        int zc = -20;   // 네모난 세발솥(鼎): 다리 넷, 배, 두 귀, 끓는 속
        for (int x = -6; x <= 6; x++) for (int z = -4; z <= 4; z++) for (int dy = 1; dy <= 13; dy++) {
            boolean ex = Math.abs(x) == 6, ez = Math.abs(z) == 4, wall = ex || ez;
            BlockState st = null;
            if (dy <= 3) st = Math.abs(x) >= 5 && Math.abs(z) >= 3 ? b(Blocks.WAXED_WEATHERED_CUT_COPPER) : null;
            else if (dy == 4) st = b(Blocks.WAXED_WEATHERED_CUT_COPPER);
            else if (dy <= 10) {
                if (wall) st = ex && ez ? b(Blocks.WAXED_CUT_COPPER) : dy == 10 || dy == 5 ? b(Blocks.WAXED_EXPOSED_CUT_COPPER) : b(Blocks.WAXED_OXIDIZED_CUT_COPPER);
                else if (dy <= 8) st = b(Blocks.MAGMA_BLOCK);
                if (z == 4 && dy >= 6 && dy <= 9) {   // 도철문 얼굴: 두 눈, 콧등, 이빨
                    int ax = Math.abs(x);
                    if (dy == 8 && (ax == 2 || ax == 3)) st = ax == 2 ? b(Blocks.GLOWSTONE) : b(Blocks.GOLD_BLOCK);
                    if (x == 0) st = b(Blocks.WAXED_CHISELED_COPPER);
                    if (dy == 9 && ax >= 1 && ax <= 4) st = b(Blocks.WAXED_COPPER_BLOCK);
                    if (dy == 6 && ax >= 1 && ax <= 3) st = ax == 2 ? b(Blocks.BONE_BLOCK) : b(Blocks.BLACK_CONCRETE);
                }
            } else if (ex && Math.abs(z) <= 2) st = Math.abs(z) == 2 || dy == 13 ? b(Blocks.WAXED_CUT_COPPER) : null;   // 귀
            if (st != null) this.in(level, chunk, x, dy, zc + z, top, st);
        }
        int[][] heaps = {{21, 3, 4}, {-21, 4, 3}, {20, -12, 3}, {-19, -14, 4}, {10, -21, 3}, {-11, -20, 3}};
        for (int[] g : heaps) for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) for (int dy = 1; dy <= g[2]; dy++) {   // 금 더미
            double d = Math.sqrt(x * x + z * z) + dy * 1.15 + h3(g[0] + x, dy, z, 61) * 1.2;
            if (d < g[2] + 1.2) this.in(level, chunk, g[0] + x, dy, g[1] + z, top, h3(x, dy, g[1] + z, 62) < 0.6 ? b(Blocks.GOLD_BLOCK) : h3(x, dy, z, 63) < 0.7 ? b(Blocks.RAW_GOLD_BLOCK) : b(Blocks.BONE_BLOCK));
        }
        for (int i = 0; i < 10; i++) {   // 천장에 매단 청동 등
            double a = i * Math.PI / 5;
            int x = (int) Math.round(Math.cos(a) * 19), z = (int) Math.round(Math.sin(a) * 17) - 2, c = ceiling(x, z, top);
            if (c < 16 || z > FLAT - 6) continue;
            for (int dy = 13; dy < c; dy++) this.in(level, chunk, x, dy, z, top, b(Blocks.IRON_CHAIN));
            this.in(level, chunk, x, 12, z, top, b(Blocks.GLOWSTONE));
            this.in(level, chunk, x, 11, z, top, b(Blocks.WAXED_CUT_COPPER));
        }
    }

    // ------------------------------------------------------------------ 땅 위 봉인 사당 (주인마다 다른 모양, 계단 자리는 같다)

    private void shrine(WorldGenLevel level, BoundingBox chunk, Cave st, int dx, int dz) {
        int ax = Math.abs(dx), az = Math.abs(dz), ring = Math.max(ax, az);
        boolean edge = ax == 4 && az <= 4 || az == 4 && ax <= 4, corner = ax == 4 && az == 4, door = dz == 4 && ax <= 1;
        double h = h3(dx, 0, dz, 71);
        BlockState thatch = com.example.animalfolklore.registry.ModBlocks.THATCH.get().defaultBlockState();
        switch (this.kind) {
            case 0 -> {   // 진흙 움막: 둥근 벽, 이엉 지붕, 지붕을 뚫고 자란 맹그로브
                double r = Math.sqrt(dx * dx + dz * dz);
                if (r > 3.6 && r <= 5.1 && !(dz > 0 && ax <= 1)) for (int dy = 1; dy <= 3; dy++) this.set(level, chunk, dx, dy, dz, h3(dx, dy, dz, 72) < 0.3 ? b(Blocks.MUDDY_MANGROVE_ROOTS) : h3(dx, dy, dz, 73) < 0.5 ? b(Blocks.MUD_BRICKS) : b(Blocks.PACKED_MUD));
                for (int dy = 4; dy <= 9; dy++) if (r <= 6.3 - (dy - 4) * 1.15 && (r > 6.3 - (dy - 3) * 1.15 - 0.9 || dy == 9)) this.set(level, chunk, dx, dy, dz, thatch);
                if (ax + az <= 1) for (int dy = 9; dy <= 12; dy++) this.set(level, chunk, dx, dy, dz, ax + az == 0 ? b(Blocks.MANGROVE_WOOD) : dy > 10 ? b(Blocks.MANGROVE_ROOTS) : thatch);
                if (corner) for (int dy = 1; dy <= 3; dy++) this.set(level, chunk, dx, dy, dz, dy == 3 ? b(Blocks.SHROOMLIGHT) : b(Blocks.MANGROVE_ROOTS));
            }
            case 1 -> {   // 이층 바위 탑: 넓은 처마 둘, 흰 깃발
                if (corner) for (int dy = 1; dy <= 5; dy++) this.set(level, chunk, dx, dy, dz, st.pillar());
                else if (edge && !door) for (int dy = 1; dy <= 4; dy++) this.set(level, chunk, dx, dy, dz, dy == 3 && (ax == 2 || az == 2) ? b(Blocks.PACKED_ICE) : dy == 4 ? b(Blocks.POLISHED_ANDESITE) : st.wall());
                else if (door) this.set(level, chunk, dx, 4, dz, b(Blocks.POLISHED_ANDESITE));
                if (ring == 5) this.set(level, chunk, dx, ax == 5 && az == 5 ? 6 : 5, dz, st.roof());
                if (ring <= 4) this.set(level, chunk, dx, 6, dz, st.roof());
                if (ring == 3) for (int dy = 7; dy <= 9; dy++) this.set(level, chunk, dx, dy, dz, ax == 3 && az == 3 ? st.pillar() : dy == 8 && (ax == 0 || az == 0) ? st.light() : st.wall());
                if (ring == 4) this.set(level, chunk, dx, ax == 4 && az == 4 ? 11 : 10, dz, st.roof());
                if (ring <= 3) this.set(level, chunk, dx, 11, dz, st.roof());
                if (ring <= 1) this.set(level, chunk, dx, 12, dz, st.roof());
                if (ring == 0) this.set(level, chunk, 0, 13, 0, b(Blocks.BLUE_ICE));
                if (dz == 5 && ax == 3) for (int dy = 2; dy <= 4; dy++) this.set(level, chunk, dx, dy, dz, b(Blocks.WHITE_WOOL));
            }
            case 2 -> {   // 무너진 사암 신전: 지붕 한쪽이 깨지고, 네 귀에 굽은 엄니
                boolean ruin = dx > 0 && dz < 1 && h < 0.75;
                if (corner) for (int dy = 1; dy <= 6; dy++) this.set(level, chunk, dx, dy, dz, st.pillar());
                else if (edge && !door) for (int dy = 1; dy <= (ruin ? 1 + (int) (h * 3) : 4); dy++) this.set(level, chunk, dx, dy, dz, dy == 4 ? b(Blocks.CHISELED_RED_SANDSTONE) : st.wall());
                else if (door) this.set(level, chunk, dx, 4, dz, b(Blocks.CHISELED_RED_SANDSTONE));
                if (!ruin) for (int k = 0; k <= 4; k++) if (ring == 5 - k || k == 4 && ring == 0) this.set(level, chunk, dx, 5 + k, dz, k % 2 == 0 ? b(Blocks.CUT_RED_SANDSTONE) : b(Blocks.RED_TERRACOTTA));
                if (ax == 5 && az == 5) for (int dy = 1; dy <= 9; dy++) this.set(level, chunk, dy > 6 ? Integer.signum(dx) * 4 : dx, dy, dy > 8 ? Integer.signum(dz) * 4 : dz, b(Blocks.BONE_BLOCK));
            }
            default -> {   // 청동 솥 모양 사당: 배가 부른 몸통, 두 귀, 안에서 새는 금빛
                if (corner) for (int dy = 1; dy <= 4; dy++) this.set(level, chunk, dx, dy, dz, b(Blocks.WAXED_CUT_COPPER));
                else if (edge && !door) for (int dy = 1; dy <= 3; dy++) this.set(level, chunk, dx, dy, dz, dy == 2 && (ax == 2 || az == 2) ? b(Blocks.WAXED_COPPER_GRATE) : b(Blocks.WAXED_WEATHERED_CUT_COPPER));
                if (ring <= 5) this.set(level, chunk, dx, 5, dz, ring == 5 ? b(Blocks.WAXED_CUT_COPPER) : b(Blocks.WAXED_WEATHERED_CUT_COPPER));
                if (ring == 5) for (int dy = 6; dy <= 9; dy++) {
                    int t = ax == 5 ? az : ax;
                    BlockState body = dy == 9 ? b(Blocks.WAXED_CUT_COPPER) : b(Blocks.WAXED_OXIDIZED_CUT_COPPER);
                    if (dy == 8 && t == 2) body = b(Blocks.GLOWSTONE);
                    if (dy == 8 && t == 3 || dy == 6 && t == 0) body = b(Blocks.GOLD_BLOCK);
                    if (dy == 7 && t <= 1 || t == 5) body = b(Blocks.WAXED_CHISELED_COPPER);
                    this.set(level, chunk, dx, dy, dz, body);
                }
                if (ring < 5) this.set(level, chunk, dx, 8, dz, h < 0.12 ? b(Blocks.GOLD_BLOCK) : b(Blocks.WAXED_OXIDIZED_COPPER));
                if (ax == 5 && az <= 2) for (int dy = 10; dy <= 12; dy++) if (az == 2 || dy == 12) this.set(level, chunk, dx, dy, dz, b(Blocks.WAXED_CUT_COPPER));
            }
        }
    }

    private void cave(WorldGenLevel level, BoundingBox chunk) {
        Cave st = this.caveStyle();
        BlockState air = b(Blocks.AIR);
        int F = this.c.getY();
        int cz0 = CAVE_DZ;                       // 동굴 가운데 (사당 기준 z)
        int top = Math.max(CAVE_TOP, F - 6 - CAVE_Y);   // 지붕은 지면 6칸 아래 (지형이 높으면 동굴도 높다)
        // 1) 동굴: 둘레를 벽으로 감싸고 안을 비운다
        for (int dx = -CAVE_R - 3; dx <= CAVE_R + 3; dx++) for (int dz = -CAVE_R - 3; dz <= CAVE_R + 3; dz++) {
            if (!chunk.isInside(this.c.getX() + dx, chunk.minY(), this.c.getZ() + cz0 + dz)) continue;
            double r = Math.sqrt(dx * dx + dz * dz);
            if (r > CAVE_R + 3) continue;
            for (int dy = -2; dy <= top + 2; dy++) {
                int y = CAVE_Y + dy;
                if (inCave(dx, dy, dz, top)) {
                    this.setAbs(level, chunk, dx, y, cz0 + dz, air);
                } else if (inCave(dx, dy + 2, dz, top) || inCave(dx + 2, dy, dz, top) || inCave(dx - 2, dy, dz, top) || inCave(dx, dy, dz + 2, top) || inCave(dx, dy, dz - 2, top) || inCave(dx, dy - 2, dz, top)) {
                    this.setAbs(level, chunk, dx, y, cz0 + dz, dy == 0 && inCave(dx, 1, dz, top) ? this.floorAt(dx, dz) : this.wallAt(dx, dy, dz));
                }
            }
            // 지붕의 빛 (드문드문)
            if (r < CAVE_R - 4 && hash(dx * 3, dz * 7) % 37 == 0) {
                for (int dy = top; dy > 12; dy--) {
                    if (inCave(dx, dy - 1, dz, top) && !inCave(dx, dy, dz, top)) {
                        this.setAbs(level, chunk, dx, CAVE_Y + dy, cz0 + dz, st.light);
                        break;
                    }
                }
            }
        }
        // 3) 봉인 사당: 11x11 기단, 네 귀 기둥, 세 면 낮은 벽(남쪽이 문), 계단식 지붕, 가운데 기둥 위 봉인석과 늘어진 사슬
        for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) {
            for (int dy = -1; dy >= -8; dy--) {                                           // 기단 밑이 비었으면 받친다
                BlockState below = this.get(level, dx, dy, dz);
                if (!below.isAir() && below.getFluidState().isEmpty() && !below.canBeReplaced()) break;
                if (Math.abs(dx) <= 3 && Math.abs(dz) <= 3) break;                         // 계단 굴 자리
                this.set(level, chunk, dx, dy, dz, st.wall);
            }
            boolean hole = this.ledgeHole(dx, dz);                                         // 벽 계단 첫 단 위만 튼다
            this.set(level, chunk, dx, 0, dz, hole ? air : (Math.abs(dx) == 5 || Math.abs(dz) == 5 ? st.wall : st.floor));
            for (int dy = 1; dy <= 14; dy++) this.set(level, chunk, dx, dy, dz, air);
            this.shrine(level, chunk, st, dx, dz);
        }
        this.set(level, chunk, 0, 1, 2, b(Blocks.CHISELED_STONE_BRICKS));                    // 봉인석 (계단 입구 남쪽)
        for (int dy = 2; dy <= (this.kind == 3 ? 4 : this.kind == 0 ? 7 : 5); dy++) this.set(level, chunk, 0, dy, 2, b(Blocks.IRON_CHAIN));
        for (int sx = -1; sx <= 1; sx += 2) {
            this.set(level, chunk, sx * 2, 1, 5, b(Blocks.LANTERN));                       // 문 앞 등
        }
        // 2) (사당을 지은 뒤에 판다: 사당 기단이 빈 굴을 메우지 않게) 절벽 지그재그 계단: 사당 바로 밑(벽 줄, x 0)에서 시작해 동쪽으로 내려가고, 끝 층계참에서 바깥 줄로 돌아 서쪽으로, 다시 벽 줄로 …
        {
            int y = F - 1, x = 0, dir = 1, row = 0;                                       // row 0: 벽 줄, 1: 바깥 줄
            for (int guard = 0; guard < 400 && y > CAVE_Y; guard++) {
                if (Math.abs(x) <= RUN) {
                    this.ledgeCell(level, chunk, st, x, y, row, dir, F, cz0);
                    x += dir;
                    y--;
                } else {                                                                 // 층계참: 두 줄을 잇는 3칸 너비
                    int lx = x;
                    for (int ox = 0; ox < 3; ox++) for (int dzr = FLAT - 5; dzr <= FLAT; dzr++) {
                        int px = lx + dir * ox;
                        boolean edge = dzr == FLAT - 5 || ox == 2;
                        for (int d = 1; d <= 3; d++) this.setAbs(level, chunk, px, y - d, cz0 + dzr, st.rock);
                        this.setAbs(level, chunk, px, y, cz0 + dzr, edge ? st.wall : st.floor);
                        if (edge) this.setAbs(level, chunk, px, y + 1, cz0 + dzr, st.wall);
                        for (int d = edge ? 2 : 1; d <= 3; d++) if (y + d < F) this.setAbs(level, chunk, px, y + d, cz0 + dzr, air);
                    }
                    this.setAbs(level, chunk, lx + dir * 2, y + 2, cz0 + FLAT - 5, b(Blocks.LANTERN));
                    dir = -dir;
                    row = 1 - row;
                    x = dir < 0 ? RUN : -RUN;                                               // 층계참에서 돌아 반대쪽으로
                    y--;
                }
            }
        }
        // 4) 꾸밈 (주인마다 다름). 계단 쪽(남쪽)은 비워 둔다
        this.decorate(level, chunk, top);
        // 5) 동굴 한가운데의 봉인: 바닥의 말뚝 넷과 천장에서 늘어뜨린 사슬
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) this.setAbs(level, chunk, sx * 4, CAVE_Y + 1, cz0 + sz * 4, b(Blocks.CHISELED_DEEPSLATE));
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) {
            for (int dy = 12; dy < Math.min(top, 40); dy++) {
                if (!inCave(sx * 6, dy, sz * 6, top)) break;
                this.setAbs(level, chunk, sx * 6, CAVE_Y + dy, cz0 + sz * 6, b(Blocks.IRON_CHAIN));
            }
        }
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            if (dx * dx + dz * dz <= 10) this.setAbs(level, chunk, dx, CAVE_Y, cz0 + dz, dx * dx + dz * dz >= 8 ? st.pillar : st.caveWall);
        }
        this.setAbs(level, chunk, 0, CAVE_Y, cz0, MidbossRegistry.DEN_STONE.get().defaultBlockState().setValue(Den.KIND, this.kind));
    }

    /** 사당 기준 보금자리 돌 자리. */
    public static BlockPos denStone(BlockPos shrine) {
        return new BlockPos(shrine.getX(), CAVE_Y, shrine.getZ() + CAVE_DZ);
    }
}
