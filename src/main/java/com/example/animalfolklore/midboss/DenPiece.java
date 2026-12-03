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
                ? new BoundingBox(center.getX() - RM - 2, center.getY() + CAVE_FLOOR - 4, center.getZ() - RM - 2, center.getX() + RM + 2, center.getY() + 64, center.getZ() + RM + 2)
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

    // ================================================================== 사흉의 산속 동굴 (kind 0~3)
    /** 산 반지름, 동굴 바닥(지면 기준), 동굴 벽 반지름, 굴길이 산으로 들어가는 곳(+Z), 굴길이 동굴 벽에 닿는 곳. */
    public static final int RM = 46, CAVE_FLOOR = -40, CAVE_R = 28, MOUTH = 44, WALL_Z = 28;

    /** 주인마다: 산 몸통, 겉흙, 꼭대기, 동굴 벽, 동굴 바닥 둘, 봉인 기둥, 기둥 머리. */
    private record Cave(BlockState body, BlockState sub, BlockState top, BlockState wall, BlockState floorA, BlockState floorB, BlockState pillar, BlockState cap) {}

    private Cave caveStyle() {
        return switch (this.kind) {
            case 0 -> new Cave(b(Blocks.MOSSY_COBBLESTONE), b(Blocks.MUD), b(Blocks.MOSS_BLOCK), b(Blocks.MUD_BRICKS), b(Blocks.PACKED_MUD), b(Blocks.MUDDY_MANGROVE_ROOTS), b(Blocks.MANGROVE_LOG), b(Blocks.SHROOMLIGHT));     // 혼돈: 늪 속 이끼 낀 산
            case 1 -> new Cave(b(Blocks.STONE), b(Blocks.ANDESITE), b(Blocks.SNOW_BLOCK), b(Blocks.POLISHED_ANDESITE), b(Blocks.STONE_BRICKS), b(Blocks.CRACKED_STONE_BRICKS), b(Blocks.POLISHED_DIORITE), b(Blocks.LANTERN));   // 궁기: 눈 덮인 바위산
            case 2 -> new Cave(b(Blocks.TERRACOTTA), b(Blocks.RED_SANDSTONE), b(Blocks.RED_SAND), b(Blocks.CUT_RED_SANDSTONE), b(Blocks.RED_SANDSTONE), b(Blocks.SMOOTH_RED_SANDSTONE), b(Blocks.CHISELED_RED_SANDSTONE), b(Blocks.LANTERN)); // 도올: 줄무늬 악지 산
            default -> new Cave(b(Blocks.STONE), b(Blocks.COARSE_DIRT), b(Blocks.GRASS_BLOCK), b(Blocks.CUT_COPPER), b(Blocks.WEATHERED_CUT_COPPER), b(Blocks.OXIDIZED_CUT_COPPER), b(Blocks.CHISELED_COPPER), b(Blocks.GOLD_BLOCK));  // 도철: 청동 굴
        };
    }

    /** 도올의 산은 악지처럼 높이마다 다른 색 테라코타 띠. */
    private BlockState band(int dy) {
        return switch (Math.floorMod(dy, 9)) {
            case 0, 1 -> b(Blocks.ORANGE_TERRACOTTA);
            case 2 -> b(Blocks.WHITE_TERRACOTTA);
            case 3, 4 -> b(Blocks.TERRACOTTA);
            case 5 -> b(Blocks.YELLOW_TERRACOTTA);
            case 6, 7 -> b(Blocks.RED_TERRACOTTA);
            default -> b(Blocks.BROWN_TERRACOTTA);
        };
    }

    /** 산 높이: 가운데가 높은 원뿔 + 뾰족한 봉우리 셋 + 거친 겉. 들어가는 쪽(+Z) 기슭은 낮게. */
    private int mountainHeight(int dx, int dz) {
        double r = Math.sqrt(dx * dx + dz * dz);
        if (r > RM) return Integer.MIN_VALUE;
        double h = 36.0 * Math.pow(1.0 - r / RM, 1.2);
        double[][] peaks = {{-12, -10, 20}, {13, -6, 15}, {-2, 12, 11}};
        for (double[] pk : peaks) {
            double d = Math.sqrt((dx - pk[0]) * (dx - pk[0]) + (dz - pk[1]) * (dz - pk[1]));
            if (d < 13) h += pk[2] * Math.pow(1.0 - d / 13.0, 1.6);
        }
        h += (hash(dx >> 1, dz >> 1) % 5) - 2;
        return (int) Math.round(h);
    }

    private boolean soft(BlockState s) {
        return s.isAir() || !s.getFluidState().isEmpty() || s.canBeReplaced() || s.is(net.minecraft.tags.BlockTags.LEAVES) || s.is(net.minecraft.tags.BlockTags.LOGS);
    }

    /** 동굴 안쪽인지 (바닥 위 벽은 거의 곧게, 위는 둥근 지붕). */
    private static boolean inCave(int dx, int dy, int dz) {
        if (dy <= CAVE_FLOOR || dy > -5) return false;
        double r = Math.sqrt(dx * dx + dz * dz);
        double wall = CAVE_R + (hash(dx / 3, dz / 3 + dy / 4) % 3) - 1;
        if (dy <= -14) return r <= wall;
        double k = (dy + 14) / 9.0;
        return k < 1 && r <= wall * Math.sqrt(1 - k * k);
    }

    /** 굴길 바닥 높이 (입구에서 동굴 벽까지 한 칸에 한 칸씩 내려간다). */
    private static int tunnelFloor(int dz) {
        return dz >= MOUTH ? 0 : -(MOUTH - dz);
    }

    /** 동굴 벽을 따라 내려가는 비탈길 높이 (굴길 끝 -16 에서 반 바퀴 돌아 바닥까지). 비탈 밖이면 MIN. */
    private static int rampTop(int dx, int dz) {
        double r = Math.sqrt(dx * dx + dz * dz);
        if (r < CAVE_R - 5 || r > CAVE_R + 1 || dx < 0) return Integer.MIN_VALUE;
        double phi = Math.atan2(dx, dz);                       // +Z 에서 +X 쪽으로 0 ~ π
        return tunnelFloor(WALL_Z) - (int) Math.round((tunnelFloor(WALL_Z) - CAVE_FLOOR) * phi / Math.PI);
    }

    private void cave(WorldGenLevel level, BoundingBox chunk) {
        Cave st = this.caveStyle();
        BlockState air = b(Blocks.AIR);
        for (int dx = -RM; dx <= RM; dx++) for (int dz = -RM; dz <= RM; dz++) {
            if (!chunk.isInside(this.c.getX() + dx, chunk.minY(), this.c.getZ() + dz)) continue;   // 이 청크 몫만
            double r = Math.sqrt(dx * dx + dz * dz);
            int top = this.mountainHeight(dx, dz);
            // 1) 산: 땅 위로 쌓고 (빈 곳·물·풀·나무만 채운다), 위에 걸린 나무는 걷어 낸다
            if (top != Integer.MIN_VALUE) {
                for (int dy = -6; dy <= top; dy++) {
                    if (!this.soft(this.get(level, dx, dy, dz))) continue;
                    BlockState m = dy == top ? st.top : dy >= top - 2 ? st.sub : (this.kind == 2 ? this.band(dy) : st.body);
                    if (this.kind == 1 && dy == top && top < 14) m = b(Blocks.STONE);                   // 궁기: 눈은 높은 곳에만
                    if (this.kind == 3 && dy == top && top > 30) m = b(Blocks.STONE);                   // 도철: 봉우리는 맨 바위
                    this.set(level, chunk, dx, dy, dz, m);
                }
                for (int dy = top + 1; dy <= top + 16; dy++) {
                    BlockState above = this.get(level, dx, dy, dz);
                    if (above.is(net.minecraft.tags.BlockTags.LEAVES) || above.is(net.minecraft.tags.BlockTags.LOGS)) this.set(level, chunk, dx, dy, dz, air);
                }
            }
            // 2) 동굴: 둘레를 벽돌로 감싸고 안을 비운다
            if (r <= CAVE_R + 3) {
                for (int dy = CAVE_FLOOR - 2; dy <= -3; dy++) {
                    if (inCave(dx, dy, dz)) {
                        this.set(level, chunk, dx, dy, dz, air);
                    } else if (inCave(dx, dy + 2, dz) || inCave(dx + 2, dy, dz) || inCave(dx - 2, dy, dz) || inCave(dx, dy, dz + 2) || inCave(dx, dy, dz - 2) || inCave(dx, dy - 2, dz)) {
                        this.set(level, chunk, dx, dy, dz, dy == CAVE_FLOOR ? (hash(dx, dz) % 3 == 0 ? st.floorB : st.floorA) : st.wall);
                    }
                }
                if (inCave(dx, CAVE_FLOOR + 1, dz)) this.set(level, chunk, dx, CAVE_FLOOR, dz, hash(dx, dz) % 3 == 0 ? st.floorB : st.floorA);
                // 지붕의 빛 (드문드문)
                if (r < CAVE_R - 4 && hash(dx * 3, dz * 7) % 37 == 0) {
                    for (int dy = -5; dy > CAVE_FLOOR + 10; dy--) {
                        if (inCave(dx, dy - 1, dz) && !inCave(dx, dy, dz)) {
                            this.set(level, chunk, dx, dy, dz, this.kind == 3 ? b(Blocks.GLOWSTONE) : b(Blocks.SHROOMLIGHT));
                            break;
                        }
                    }
                }
            }
            // 3) 벽을 따라 내려가는 비탈길
            int ramp = rampTop(dx, dz);
            if (ramp != Integer.MIN_VALUE) {
                for (int dy = CAVE_FLOOR + 1; dy <= ramp; dy++) this.set(level, chunk, dx, dy, dz, dy == ramp ? st.floorB : st.wall);
                if (dx > 2 && (int) Math.round(Math.sqrt(dx * dx + dz * dz)) == CAVE_R - 5 && hash(dx, dz) % 6 == 0) this.set(level, chunk, dx, ramp + 1, dz, b(Blocks.LANTERN));
            }
            // 4) 굴길: 입구에서 동굴 벽까지 너비 5, 높이 5, 한 칸에 한 칸씩 내려간다
            if (Math.abs(dx) <= 2 && dz >= WALL_Z && dz <= RM + 1) {
                int f = tunnelFloor(dz);
                this.set(level, chunk, dx, f, dz, st.floorA);
                for (int dy = f + 1; dy <= f + 5; dy++) this.set(level, chunk, dx, dy, dz, air);
                if (Math.abs(dx) == 2 && dz % 5 == 0 && dz < MOUTH) this.set(level, chunk, dx, f + 1, dz, b(Blocks.LANTERN));
            }
            // 5) 입구 문틀 (기둥 둘 + 들보)
            if (dz == MOUTH + 1 && Math.abs(dx) <= 3) {
                for (int dy = 0; dy <= 6; dy++) {
                    if (Math.abs(dx) == 3 || dy == 6) this.set(level, chunk, dx, dy, dz, st.pillar);
                }
                if (dx == 0) this.set(level, chunk, dx, 7, dz, st.cap);
            }
        }
        // 6) 봉인: 네 방위의 사슬 기둥에서 가운데로 뻗은 사슬, 대각선 위에서 늘어뜨린 사슬
        int fl = CAVE_FLOOR;
        for (int i = 0; i < 4; i++) {
            int ax = i == 0 ? 1 : i == 1 ? -1 : 0, az = i == 2 ? 1 : i == 3 ? -1 : 0;
            int px = ax * 14, pz = az * 14;
            for (int ox = -1; ox <= 1; ox++) for (int oz = -1; oz <= 1; oz++) {
                for (int dy = fl + 1; dy <= fl + 16; dy++) this.set(level, chunk, px + ox, dy, pz + oz, st.pillar);
            }
            this.set(level, chunk, px, fl + 17, pz, st.cap);
            var axis = ax != 0 ? net.minecraft.core.Direction.Axis.X : net.minecraft.core.Direction.Axis.Z;
            BlockState chain = b(Blocks.IRON_CHAIN).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS, axis);
            for (int d = 4; d <= 12; d++) {
                for (int h : new int[]{fl + 5, fl + 10}) this.set(level, chunk, ax * d, h, az * d, chain);
            }
        }
        BlockState hang = b(Blocks.IRON_CHAIN);
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) {
            for (int dy = fl + 12; dy <= -6; dy++) {
                if (!inCave(sx * 6, dy, sz * 6)) break;
                this.set(level, chunk, sx * 6, dy, sz * 6, hang);
            }
        }
        // 7) 한가운데: 단과 보금자리 돌
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            if (dx * dx + dz * dz <= 10) this.set(level, chunk, dx, fl, dz, st.wall);
        }
        this.set(level, chunk, 0, fl, 0, MidbossRegistry.DEN_STONE.get().defaultBlockState().setValue(Den.KIND, this.kind));
    }
}
