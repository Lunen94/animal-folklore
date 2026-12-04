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
    public static final int CAVE_Y = 20, CAVE_DZ = -46, CAVE_R = 28, CAVE_WALL = 26, CAVE_TOP = 35;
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
        return new BoundingBox(c.getX() - CAVE_R - 4, CAVE_Y - 3, c.getZ() + CAVE_DZ - CAVE_R - 4, c.getX() + CAVE_R + 4, Math.max(c.getY() + 14, CAVE_Y + CAVE_TOP + 4), c.getZ() + PIT + 4);
    }

    private boolean soft(BlockState s) {
        return s.isAir() || !s.getFluidState().isEmpty() || s.canBeReplaced() || s.is(net.minecraft.tags.BlockTags.LEAVES) || s.is(net.minecraft.tags.BlockTags.LOGS);
    }

    /** 동굴 안쪽인지 (동굴 가운데·바닥 기준: 벽은 곧게, 위는 둥근 지붕). */
    private static boolean inCave(int dx, int dy, int dz) {
        if (dy <= 0 || dy >= CAVE_TOP) return false;
        double r = Math.sqrt(dx * dx + dz * dz);
        double wall = CAVE_R + (hash(dx / 3, dz / 3 + dy / 4) % 3) - 1;
        if (dy <= CAVE_WALL) return r <= wall;
        double k = (dy - CAVE_WALL) / (double) (CAVE_TOP - CAVE_WALL);
        return r <= wall * Math.sqrt(1 - k * k);
    }

    /** 절벽 계단 구덩이 반폭(벽 안쪽까지), 사당에서 첫 벽 계단까지 돌다리 단 수, 한 바퀴 칸 수. */
    static final int PIT = 10, BRIDGE = PIT - 2, LOOP = 4 * (2 * (PIT - 2) + 1) + 4;

    /** 벽 계단 칸의 둘레 번호 (북쪽 벽 서→동, 북동 모서리, 동쪽 벽 북→남, …). 모서리 2x2 는 한 번호(층계참). */
    private static int ledgeT(int dx, int dz) {
        int side = PIT - 2, n = 2 * side + 1;                 // 곧은 칸 수 (한 면)
        int ax = Math.abs(dx), az = Math.abs(dz);
        boolean cx = ax >= PIT - 1, cz = az >= PIT - 1;
        int x = Math.max(-side, Math.min(side, dx)), z = Math.max(-side, Math.min(side, dz));
        if (cx && cz) {                                       // 모서리
            if (dz < 0 && dx > 0) return n;
            if (dz > 0 && dx > 0) return 2 * n + 1;
            if (dz > 0 && dx < 0) return 3 * n + 2;
            return 4 * n + 3;
        }
        if (dz <= -(PIT - 2) && az >= ax) return x + side;                    // 북
        if (dx >= PIT - 2 && ax >= az) return n + 1 + (z + side);              // 동
        if (dz >= PIT - 2 && az >= ax) return 2 * n + 2 + (side - x);          // 남
        return 3 * n + 3 + (side - z);                                         // 서
    }

    /** 둘레 번호 t 까지 내려간 단 수 (모서리 층계참은 평평). */
    private static int descent(int T) {
        int n = 2 * (PIT - 2) + 1;
        int loops = Math.floorDiv(T, LOOP), t = Math.floorMod(T, LOOP);
        int corners = t >= 4 * n + 3 ? 4 : t >= 3 * n + 2 ? 3 : t >= 2 * n + 1 ? 2 : t >= n ? 1 : 0;   // 모서리 자신까지 세면 층계참이 앞 칸과 같은 높이
        return loops * (LOOP - 4) + t - corners;
    }

    /** 벽 계단의 오르는 쪽 (번호가 작아지는 쪽). */
    private static net.minecraft.core.Direction ledgeUp(int dx, int dz) {
        int t = ledgeT(dx, dz), n = 2 * (PIT - 2) + 1;
        if (t < n) return net.minecraft.core.Direction.WEST;
        if (t < 2 * n + 1) return net.minecraft.core.Direction.NORTH;
        if (t < 3 * n + 2) return net.minecraft.core.Direction.EAST;
        return net.minecraft.core.Direction.SOUTH;
    }

    private BlockState getAbs(WorldGenLevel level, int dx, int y, int dz) {
        return level.getBlockState(new BlockPos(this.c.getX() + dx, y, this.c.getZ() + dz));
    }

    /** 사당 아래 5x5 나선 계단 둘레 16칸 (한 바퀴에 16칸 내려간다). */
    private static final int[][] SPIRAL = com.example.animalfolklore.worldgen.SpiralStair.PATH;

    private void setAbs(WorldGenLevel level, BoundingBox chunk, int dx, int y, int dz, BlockState st) {
        BlockPos p = new BlockPos(this.c.getX() + dx, y, this.c.getZ() + dz);
        if (chunk.isInside(p)) level.setBlock(p, st, 2);
    }

    private void cave(WorldGenLevel level, BoundingBox chunk) {
        Cave st = this.caveStyle();
        BlockState air = b(Blocks.AIR);
        int F = this.c.getY();
        int cz0 = CAVE_DZ;                       // 동굴 가운데 (사당 기준 z)
        // 1) 동굴: 둘레를 벽으로 감싸고 안을 비운다
        for (int dx = -CAVE_R - 3; dx <= CAVE_R + 3; dx++) for (int dz = -CAVE_R - 3; dz <= CAVE_R + 3; dz++) {
            if (!chunk.isInside(this.c.getX() + dx, chunk.minY(), this.c.getZ() + cz0 + dz)) continue;
            double r = Math.sqrt(dx * dx + dz * dz);
            if (r > CAVE_R + 3) continue;
            for (int dy = -2; dy <= CAVE_TOP + 2; dy++) {
                int y = CAVE_Y + dy;
                if (inCave(dx, dy, dz)) {
                    this.setAbs(level, chunk, dx, y, cz0 + dz, air);
                } else if (inCave(dx, dy + 2, dz) || inCave(dx + 2, dy, dz) || inCave(dx - 2, dy, dz) || inCave(dx, dy, dz + 2) || inCave(dx, dy, dz - 2) || inCave(dx, dy - 2, dz)) {
                    this.setAbs(level, chunk, dx, y, cz0 + dz, dy == 0 ? (hash(dx, dz) % 3 == 0 ? st.floorB : st.floorA) : st.caveWall);
                }
            }
            // 지붕의 빛 (드문드문)
            if (r < CAVE_R - 4 && hash(dx * 3, dz * 7) % 37 == 0) {
                for (int dy = CAVE_TOP; dy > 12; dy--) {
                    if (inCave(dx, dy - 1, dz) && !inCave(dx, dy, dz)) {
                        this.setAbs(level, chunk, dx, CAVE_Y + dy, cz0 + dz, st.light);
                        break;
                    }
                }
            }
        }
        // 2) 절벽 계단 구덩이: 사당 밑 21x21 구덩이(바위 천장 4칸 아래부터 동굴 바닥 높이까지). 벽을 따라 너비 2의 옛 돌계단이
        //    한 바퀴씩 돌며 내려가고, 안쪽 가장자리엔 한 칸 높이 돌 난간, 가운데는 깊게 트여 있다. 사당 바닥에서 북쪽으로 내려가는
        //    돌다리 계단이 구덩이 북쪽 벽의 첫 계단에 닿는다. 바닥 북쪽 벽에서 굴길이 동굴로 이어진다.
        int pitTop = F - 5, bottom = CAVE_Y;
        for (int dx = -PIT - 2; dx <= PIT + 2; dx++) for (int dz = -PIT - 2; dz <= PIT + 2; dz++) {
            int cheb = Math.max(Math.abs(dx), Math.abs(dz));
            for (int y = bottom - 1; y <= F - 1; y++) {
                if (cheb > PIT) {                                                         // 절벽 벽 (물·굴이 새지 않게 두 겹)
                    if (y < F - 2) this.setAbs(level, chunk, dx, y, dz, hash(dx * 5 + y, dz * 3 - y) % 23 == 0 ? st.light : st.rock);
                } else if (y >= pitTop) {                                                 // 바위 천장
                    if (!this.soft(this.getAbs(level, dx, y, dz)) && y >= F - 2) continue;
                    this.setAbs(level, chunk, dx, y, dz, st.rock);
                } else if (y == bottom - 1) {
                    this.setAbs(level, chunk, dx, y, dz, st.rock);
                } else if (y == bottom) {
                    this.setAbs(level, chunk, dx, y, dz, hash(dx, dz) % 3 == 0 ? st.floorB : st.floorA);
                } else {
                    this.setAbs(level, chunk, dx, y, dz, air);
                }
            }
            // 천장에서 늘어진 종유석
            if (cheb <= PIT - 1 && hash(dx * 7, dz * 11) % 9 == 0) {
                int len = 1 + hash(dx, dz * 5) % 3;
                for (int k = 1; k <= len; k++) {
                    this.setAbs(level, chunk, dx, pitTop - k, dz, this.kind == 1 ? b(Blocks.ICE)
                            : b(Blocks.POINTED_DRIPSTONE).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.VERTICAL_DIRECTION, net.minecraft.core.Direction.DOWN)
                                .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.DRIPSTONE_THICKNESS, k == len ? net.minecraft.world.level.block.state.properties.DripstoneThickness.TIP : net.minecraft.world.level.block.state.properties.DripstoneThickness.MIDDLE));
                }
            }
        }
        // 벽 계단 (너비 2: 벽에서 PIT, PIT-1 칸) + 난간 (PIT-2 칸). 다리가 닿는 곳(북쪽 벽, x=1)부터 동쪽으로 시작한다.
        int start = ledgeT(2, -PIT);
        int startY = F - 1 - BRIDGE - 1;
        for (int dx = -PIT; dx <= PIT; dx++) for (int dz = -PIT; dz <= PIT; dz++) {
            int cheb = Math.max(Math.abs(dx), Math.abs(dz));
            if (cheb < PIT - 2) continue;
            int t = ledgeT(dx, dz);
            boolean rail = cheb == PIT - 2;
            boolean corner = Math.abs(dx) >= PIT - 1 && Math.abs(dz) >= PIT - 1;
            for (int loop = 0; loop < 8; loop++) {
                int T = t + loop * LOOP - start;
                if (T < 0) continue;
                int yy = startY - descent(T + start) + descent(start);
                if (yy <= bottom) break;
                if (rail) {
                    for (int k = 1; k <= 3; k++) this.setAbs(level, chunk, dx, yy - k, dz, st.rock);
                    this.setAbs(level, chunk, dx, yy, dz, st.wall);
                    this.setAbs(level, chunk, dx, yy + 1, dz, st.wall);
                    if (Math.floorMod(T, 7) == 3 && !corner) this.setAbs(level, chunk, dx, yy + 2, dz, b(Blocks.LANTERN));
                } else {
                    for (int k = 1; k <= 3; k++) this.setAbs(level, chunk, dx, yy - k, dz, st.rock);
                    boolean flat = Math.abs(dx) >= PIT - 1 && Math.abs(dz) >= PIT - 1;
                    this.setAbs(level, chunk, dx, yy, dz, flat ? st.floor : st.stairs.setValue(net.minecraft.world.level.block.StairBlock.FACING, ledgeUp(dx, dz)));
                }
            }
        }
        // 사당 바닥에서 북쪽으로 내려가는 돌다리 계단 (너비 3, 양옆 난간)
        for (int i = 0; i <= BRIDGE; i++) {
            int dz = -1 - i, yy = F - 1 - i;
            for (int dx = -2; dx <= 2; dx++) {
                if (Math.abs(dx) == 2) {
                    for (int k = 1; k <= 2; k++) this.setAbs(level, chunk, dx, yy - k, dz, st.rock);
                    this.setAbs(level, chunk, dx, yy, dz, st.wall);
                    if (yy + 1 < pitTop || dz < -5) this.setAbs(level, chunk, dx, yy + 1, dz, st.wall);
                } else {
                    for (int k = 1; k <= 2; k++) this.setAbs(level, chunk, dx, yy - k, dz, st.rock);
                    this.setAbs(level, chunk, dx, yy, dz, st.stairs.setValue(net.minecraft.world.level.block.StairBlock.FACING, net.minecraft.core.Direction.SOUTH));
                    for (int k = 1; k <= 3 && yy + k <= F - 1; k++) this.setAbs(level, chunk, dx, yy + k, dz, air);
                }
            }
        }
        // 바닥 북쪽 벽에서 동굴로 가는 굴길 (너비 3·높이 4)
        int cz0b = cz0;
        for (int dz = -PIT - 1; dz >= cz0b + CAVE_R - 1; dz--) {
            for (int dx = -2; dx <= 2; dx++) {
                boolean side = Math.abs(dx) == 2;
                for (int y = bottom; y <= bottom + 5; y++) {
                    if (inCave(dx, y - CAVE_Y, dz - cz0b)) continue;
                    boolean shell = side || y == bottom + 5;
                    this.setAbs(level, chunk, dx, y, dz, y == bottom ? (side ? st.caveWall : st.floorA) : shell ? st.caveWall : air);
                }
            }
            if (dz % 4 == 0) this.setAbs(level, chunk, 0, bottom + 5, dz, st.light);
        }
        // 3) 봉인 사당: 11x11 기단, 네 귀 기둥, 세 면 낮은 벽(남쪽이 문), 계단식 지붕, 가운데 기둥 위 봉인석과 늘어진 사슬
        for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) {
            for (int dy = -1; dy >= -8; dy--) {                                           // 기단 밑이 비었으면 받친다
                BlockState below = this.get(level, dx, dy, dz);
                if (!below.isAir() && below.getFluidState().isEmpty() && !below.canBeReplaced()) break;
                if (Math.abs(dx) <= 3 && Math.abs(dz) <= 3) break;                         // 계단 굴 자리
                this.set(level, chunk, dx, dy, dz, st.wall);
            }
            boolean hole = Math.abs(dx) <= 1 && (dz == -1 || dz == -2);                        // 돌다리 첫 두 단 위만 튼다
            this.set(level, chunk, dx, 0, dz, hole ? air : (Math.abs(dx) == 5 || Math.abs(dz) == 5 ? st.wall : st.floor));
            for (int dy = 1; dy <= 14; dy++) this.set(level, chunk, dx, dy, dz, air);
            boolean edge = Math.abs(dx) == 4 || Math.abs(dz) == 4;
            boolean corner = Math.abs(dx) == 4 && Math.abs(dz) == 4;
            if (corner) for (int dy = 1; dy <= 5; dy++) this.set(level, chunk, dx, dy, dz, st.pillar);
            else if (edge && !(dz == 4 && Math.abs(dx) <= 1)) {                              // 남쪽 가운데 셋이 문
                for (int dy = 1; dy <= 2; dy++) this.set(level, chunk, dx, dy, dz, st.wall);
                if (Math.abs(dx) % 2 == 0 || Math.abs(dz) % 2 == 0) this.set(level, chunk, dx, 3, dz, b(Blocks.IRON_BARS));   // 창살
            }
            int ring = Math.max(Math.abs(dx), Math.abs(dz));                                 // 계단식 지붕
            if (ring <= 5) this.set(level, chunk, dx, 6 + (5 - ring) / 2 + (ring == 5 ? 0 : 0), dz, st.roof);
            if (ring <= 1) for (int dy = 6; dy <= 9; dy++) this.set(level, chunk, dx, dy, dz, st.roof);
        }
        this.set(level, chunk, 0, 10, 0, st.light);
        this.set(level, chunk, 0, 1, 0, b(Blocks.CHISELED_STONE_BRICKS));                    // 봉인석
        for (int dy = 2; dy <= 5; dy++) this.set(level, chunk, 0, dy, 0, b(Blocks.IRON_CHAIN));
        for (int sx = -1; sx <= 1; sx += 2) {
            this.set(level, chunk, sx * 2, 1, 5, b(Blocks.LANTERN));                       // 문 앞 등
            this.set(level, chunk, sx * 4, 6, 4, st.light);
        }
        // 4) 동굴 한가운데의 봉인: 네 방위 사슬 기둥 + 가운데로 뻗은 사슬 + 위에서 늘어뜨린 사슬
        for (int i = 0; i < 4; i++) {
            int ax = i == 0 ? 1 : i == 1 ? -1 : 0, az = i == 2 ? 1 : i == 3 ? -1 : 0;
            int px = ax * 14, pz = az * 14;
            for (int ox = -1; ox <= 1; ox++) for (int oz = -1; oz <= 1; oz++) {
                for (int dy = 1; dy <= 16; dy++) this.setAbs(level, chunk, px + ox, CAVE_Y + dy, cz0 + pz + oz, st.pillar);
            }
            this.setAbs(level, chunk, px, CAVE_Y + 17, cz0 + pz, st.light);
            var axis = ax != 0 ? net.minecraft.core.Direction.Axis.X : net.minecraft.core.Direction.Axis.Z;
            BlockState chain = b(Blocks.IRON_CHAIN).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS, axis);
            for (int d = 4; d <= 12; d++) {
                for (int h : new int[]{5, 10}) this.setAbs(level, chunk, ax * d, CAVE_Y + h, cz0 + az * d, chain);
            }
        }
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) {
            for (int dy = 12; dy < CAVE_TOP; dy++) {
                if (!inCave(sx * 6, dy, sz * 6)) break;
                this.setAbs(level, chunk, sx * 6, CAVE_Y + dy, cz0 + sz * 6, b(Blocks.IRON_CHAIN));
            }
        }
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            if (dx * dx + dz * dz <= 10) this.setAbs(level, chunk, dx, CAVE_Y, cz0 + dz, st.caveWall);
        }
        this.setAbs(level, chunk, 0, CAVE_Y, cz0, MidbossRegistry.DEN_STONE.get().defaultBlockState().setValue(Den.KIND, this.kind));
    }

    /** 사당 기준 보금자리 돌 자리. */
    public static BlockPos denStone(BlockPos shrine) {
        return new BlockPos(shrine.getX(), CAVE_Y, shrine.getZ() + CAVE_DZ);
    }
}
