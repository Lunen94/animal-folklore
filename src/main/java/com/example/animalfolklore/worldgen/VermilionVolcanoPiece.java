package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.registry.ModBlocks;
import com.example.animalfolklore.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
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
 * 주작의 화산 (청크마다 자기 범위만 그린다). 땅 위에 솟은 거대한 화산: 산등성이 길 → 필방이 지키는 분화구 문 → 분화구 안 둥지의 주작.
 * <pre>
 *   산: 밑 반경 74, 테두리 높이 약 58에 들쭉날쭉한 봉우리 (아래는 붉은 테라코타, 위로 갈수록 현무암·흑암, 테두리엔 마그마).
 *   분화구: 반경 32의 곧은 안벽, 높이 30의 둥근 턱(바닥), 가운데 반경 18의 용암 호수(높이 27), 한가운데 반경 7의 둥지 섬과 남쪽 다리.
 *   남쪽 골짜기: 산 남쪽이 깎여 열려 있다. 분화구 턱에서 이어진 문 마당(19칸 폭, 필방)과 돌 문, 양옆 벼랑의 용암 줄기,
 *             거기서 땅까지 완만히 내려가는 골짜기 돌길(너비 5). 길목마다 불 계열 몹.
 *   주작: 필방을 쓰러뜨린 뒤 분화구에 들어서면 용암 호수에서 솟아오른다 ({@link com.example.animalfolklore.block.VermilionAltarBlock}).
 * </pre>
 */
public class VermilionVolcanoPiece extends StructurePiece {
    static final int R_OUT = 100, R_CRATER = 32, R_LAKE = 18, R_ISLAND = 7;
    static final int H_RIM = 58, FLOOR = 30, LAVA = 27;
    /** 남쪽 골짜기: 분화구 턱에서 이어지는 문 마당(높이 FLOOR, z YARD_Z0~YARD_Z1, 반폭 YARD_HALF)과, 거기서 땅(z PATH_END)까지 내려가는 골짜기 길.
     *  골짜기는 산 비탈 아래로 파고들어 양옆이 곧은 벼랑이고, 분화구에서 흘러나온 용암이 길 양옆 물길로 흘러내린다. 마당 남쪽 끝엔 돌 문. */
    static final int YARD_Z0 = R_CRATER, YARD_Z1 = 46, YARD_HALF = 9, DOOR_HALF = 4, DOOR_H = 10, PATH_END = 100, DELTA_END = 122;
    /** 터진 골짜기 계단식 단 높이 (마당 끝에서부터 TIER_LEN 칸마다). */
    static final int[] TIERS = {22, 15, 9, 4, 0};
    static final int TIER_LEN = 9;
    /** 제단(둥지 한가운데) 기준 필방 자리. */
    public static final int ALTAR_DY = FLOOR + 2, BIFANG_DZ = (YARD_Z0 + YARD_Z1) / 2, BIFANG_DY = FLOOR + 1 - ALTAR_DY;
    private static final int DEPTH = 10;

    private final BlockPos center;
    private final long seed;

    public VermilionVolcanoPiece(BlockPos center, long seed) {
        super(ModStructures.VERMILION_VOLCANO_PIECE.get(), 0, new BoundingBox(
                center.getX() - R_OUT - 2, center.getY() - DEPTH, center.getZ() - R_OUT - 2,
                center.getX() + R_OUT + 2, center.getY() + H_RIM + 26, center.getZ() + DELTA_END + 2));
        this.center = center;
        this.seed = seed;
    }

    public VermilionVolcanoPiece(CompoundTag tag) {
        super(ModStructures.VERMILION_VOLCANO_PIECE.get(), tag);
        this.center = new BlockPos(tag.getIntOr("CX", 0), tag.getIntOr("CY", 0), tag.getIntOr("CZ", 0));
        this.seed = tag.getLongOr("Seed", 0L);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("CX", this.center.getX());
        tag.putInt("CY", this.center.getY());
        tag.putInt("CZ", this.center.getZ());
        tag.putLong("Seed", this.seed);
    }

    /** 위치마다 같은 값이 나오는 잡음 (청크를 나눠 그려도 모양이 이어지게). */
    private double noise(int x, int z, int salt) {
        long h = this.seed ^ (x * 341873128712L) ^ (z * 132897987541L) ^ (salt * 0x9E3779B97F4A7C15L);
        h = (h ^ (h >>> 33)) * 0xff51afd7ed558ccdL;
        h ^= h >>> 33;
        return (h & 0xFFFF) / 65535.0;
    }

    /** 부드러운 잡음: 4블록 격자 값을 이어 붙인다. */
    private double smooth(int x, int z, int salt) {
        int gx = Math.floorDiv(x, 4), gz = Math.floorDiv(z, 4);
        double fx = (x - gx * 4) / 4.0, fz = (z - gz * 4) / 4.0;
        double a = noise(gx, gz, salt), b = noise(gx + 1, gz, salt), c = noise(gx, gz + 1, salt), d = noise(gx + 1, gz + 1, salt);
        return Mth.lerp(fz, Mth.lerp(fx, a, b), Mth.lerp(fx, c, d));
    }

    /** 바깥 산의 높이 (땅 기준). 산 밖이면 MIN. */
    private int mountain(int dx, int dz) {
        double r = Math.sqrt(dx * dx + dz * dz);
        if (r > R_OUT) return Integer.MIN_VALUE;
        double k = Math.max(0, (R_OUT - r) / (double) (R_OUT - R_CRATER));
        double h = profile(r);
        if (r < R_CRATER + 12) {                                           // 테두리의 들쭉날쭉한 봉우리
            double ang = Math.atan2(dz, dx);
            double peak = Math.max(0, Math.sin(ang * 5 + this.noise(1, 1, 7) * 6) * 0.6 + Math.sin(ang * 11 + 1.3) * 0.4);
            h += 22 * peak * (R_CRATER + 12 - r) / 12.0;
        }
        h += (this.smooth(dx, dz, 3) - 0.5) * 6;
        // 남쪽이 쐐기 모양으로 찢긴 골짜기: 아래로 갈수록 넓어지고, 양옆은 솟구친 곧은 벼랑, 바닥은 계단식 단
        if (dz >= YARD_Z0 - 1) {
            double half = breachHalf(dz), ax = Math.abs(dx);
            if (dz > YARD_Z1 && ax >= half && ax < half + 10) h += 14 * (1 - (ax - half) / 10.0) * Math.min(1, (R_OUT - dz) / 25.0);
            double cut = tierY(dz) + Math.max(0, ax - half) * 20 + (ax > half ? (this.smooth(dx, dz, 17) - 0.5) * 6 : 0);
            h = Math.min(h, cut);
        }
        return (int) Math.round(h);
    }

    /** 골짜기 길 높이 (땅 기준): 마당 끝(FLOOR)에서 PATH_END(0)까지 고르게 내려간다. */
    static int pathY(int dz) {
        if (dz <= YARD_Z1) return FLOOR;
        int i = (dz - YARD_Z1 - 1) / TIER_LEN;
        if (i >= TIERS.length) return 0;
        int prev = i == 0 ? FLOOR : TIERS[i - 1], k = (dz - YARD_Z1 - 1) - i * TIER_LEN;
        return Math.max(TIERS[i], prev - k - 1);   // 단마다 앞머리에서 한 칸씩 내려가는 돌계단
    }

    /** 골짜기 바닥(단) 높이. */
    static int tierY(int dz) {
        if (dz <= YARD_Z1) return FLOOR;
        int i = (dz - YARD_Z1 - 1) / TIER_LEN;
        return i >= TIERS.length ? 0 : TIERS[i];
    }

    /** 골짜기 반폭: 마당에선 YARD_HALF+1, 그 아래로 쐐기처럼 넓어진다. */
    static double breachHalf(int dz) {
        return dz <= YARD_Z1 ? YARD_HALF + 1 : 12 + (dz - YARD_Z1) * 0.5;
    }

    /** 용암 강 한가운데 (오른쪽; 왼쪽은 부호만 바꾼 자리에 다른 흔들림). */
    private double river(int dz, int side) {
        double base = 6 + Math.max(0, dz - YARD_Z1) * 0.16 + Math.max(0, dz - PATH_END) * 0.55;
        double off = base + 2.2 * Math.sin(dz * 0.19 + (side > 0 ? 0 : 2.1)) + 1.5 * Math.sin(dz * 0.07 + 1 + side);
        if (dz <= YARD_Z1 + 2) off = 6;   // 마당 물길과 이어지게
        return side * Math.max(5.5, Math.min(off, breachHalf(dz) + Math.max(0, dz - PATH_END) * 0.6 - 2));
    }

    /** 바깥 산의 기본 비탈 높이 (반경 r). */
    static double profile(double r) {
        if (r >= R_OUT) return 0;
        return H_RIM * Math.pow(Math.min(1, (R_OUT - r) / (double) (R_OUT - R_CRATER)), 1.1);
    }

    /** 높이별 산 재료. */
    private BlockState rock(int dx, int dy, int dz, boolean surface) {
        double n = this.smooth(dx * 2 + dy, dz * 2 - dy, 5);
        if (dz > YARD_Z0 && Math.abs(dx) >= breachHalf(dz) && Math.abs(dx) < breachHalf(dz) + 3 && dy > tierY(dz)) {   // 찢긴 벼랑 안쪽 면: 달아오른 바위
            double g = this.noise(dx, dy * 31 + dz, 41);
            if (g < 0.22) return Blocks.MAGMA_BLOCK.defaultBlockState();
            if (g < 0.3) return Blocks.CRYING_OBSIDIAN.defaultBlockState();
            return n < 0.5 ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.BASALT.defaultBlockState();
        }
        if (dy < 10) return n < 0.35 ? Blocks.TERRACOTTA.defaultBlockState() : n < 0.7 ? Blocks.RED_TERRACOTTA.defaultBlockState() : Blocks.ORANGE_TERRACOTTA.defaultBlockState();
        if (dy < 22) return n < 0.3 ? Blocks.RED_TERRACOTTA.defaultBlockState() : n < 0.75 ? Blocks.BASALT.defaultBlockState() : Blocks.TUFF.defaultBlockState();
        if (surface && dy > H_RIM - 4 && n > 0.62) return Blocks.MAGMA_BLOCK.defaultBlockState();
        return n < 0.45 ? Blocks.BLACKSTONE.defaultBlockState() : n < 0.8 ? Blocks.BASALT.defaultBlockState() : Blocks.TUFF.defaultBlockState();
    }

    private void put(WorldGenLevel level, BoundingBox chunk, int dx, int dy, int dz, BlockState st) {
        BlockPos p = this.center.offset(dx, dy, dz);
        if (chunk.isInside(p)) level.setBlock(p, st, 2);
    }

    private BlockState get(WorldGenLevel level, int dx, int dy, int dz) {
        return level.getBlockState(this.center.offset(dx, dy, dz));
    }

    private static boolean soft(BlockState s) {
        return s.isAir() || !s.getFluidState().isEmpty() || s.canBeReplaced() || s.is(net.minecraft.tags.BlockTags.LEAVES) || s.is(net.minecraft.tags.BlockTags.LOGS);
    }

    /** 빈 땅을 아래로 채운다 (공중에 뜨지 않게). */
    private void fillDown(WorldGenLevel level, BoundingBox chunk, int dx, int fromDy, int dz, BlockState st) {
        for (int dy = fromDy; dy > -DEPTH - 30; dy--) {
            BlockPos p = this.center.offset(dx, dy, dz);
            if (!chunk.isInside(p.getX(), chunk.minY(), p.getZ())) return;
            if (!soft(level.getBlockState(p))) return;
            level.setBlock(p, st, 2);
        }
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BlockState air = Blocks.AIR.defaultBlockState(), lava = Blocks.LAVA.defaultBlockState();
        BlockState path = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), pathEdge = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        for (int dx = -R_OUT - 2; dx <= R_OUT + 2; dx++) for (int dz = -R_OUT - 2; dz <= DELTA_END; dz++) {
            int x = this.center.getX() + dx, z = this.center.getZ() + dz;
            if (x < chunkBox.minX() || x > chunkBox.maxX() || z < chunkBox.minZ() || z > chunkBox.maxZ()) continue;
            double r = Math.sqrt(dx * dx + dz * dz);
            // 1) 산과 분화구
            int top = this.mountain(dx, dz);
            if (top != Integer.MIN_VALUE) {
                if (r < R_CRATER) {
                    int floorTop = r < R_LAKE ? LAVA - 5 : FLOOR;
                    for (int dy = -3; dy <= floorTop; dy++) this.put(level, chunkBox, dx, dy, dz, this.rock(dx, Math.max(dy, 22), dz, false));
                    if (r >= R_LAKE) this.put(level, chunkBox, dx, FLOOR, dz, this.smooth(dx, dz, 9) > 0.7 ? Blocks.MAGMA_BLOCK.defaultBlockState()
                            : this.smooth(dx, dz, 11) > 0.5 ? Blocks.BASALT.defaultBlockState() : Blocks.BLACKSTONE.defaultBlockState());
                    for (int dy = floorTop + 1; dy <= H_RIM + 24; dy++) this.put(level, chunkBox, dx, dy, dz, r < R_LAKE && dy <= LAVA ? lava : air);
                } else if (top > 0) {
                    for (int dy = -3; dy <= top; dy++) {
                        if (dy < 0 && !soft(this.get(level, dx, dy, dz))) continue;
                        this.put(level, chunkBox, dx, dy, dz, this.rock(dx, dy, dz, dy == top));
                    }
                    for (int dy = top + 1; dy <= top + 14; dy++) {
                        BlockState above = this.get(level, dx, dy, dz);
                        if (!above.isAir() && soft(above)) this.put(level, chunkBox, dx, dy, dz, air);
                    }
                    this.fillDown(level, chunkBox, dx, -4, dz, Blocks.TERRACOTTA.defaultBlockState());
                }
            }
            // 2) 문 마당 · 계단식 골짜기 · 용암 강 · 들판으로 흘러나가는 용암 삼각주
            if (dz >= YARD_Z0 - 1 && dz <= DELTA_END) this.breach(level, chunkBox, dx, dz, air, lava, path, pathEdge);
            // 3) 마당 남쪽 끝의 돌 문 (기둥 둘 + 들보) 과 양옆 벼랑의 용암 줄기 (붉은 유리 뒤에 갇힌 용암)
            if (dz == YARD_Z1 - 1 && Math.abs(dx) <= DOOR_HALF + 1) {
                for (int dy = FLOOR + 1; dy <= FLOOR + DOOR_H; dy++) {
                    if (Math.abs(dx) >= DOOR_HALF) this.put(level, chunkBox, dx, dy, dz, Blocks.RED_NETHER_BRICKS.defaultBlockState());
                }
                this.put(level, chunkBox, dx, FLOOR + DOOR_H + 1, dz, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
                if (Math.abs(dx) <= DOOR_HALF + 1) this.put(level, chunkBox, dx, FLOOR + DOOR_H + 2, dz, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB.defaultBlockState());
            }
            if ((dx == YARD_HALF + 1 || dx == -(YARD_HALF + 1)) && dz >= YARD_Z1 - 8 && dz <= YARD_Z1 - 5) {
                for (int dy = FLOOR + 1; dy <= FLOOR + 16; dy++) this.put(level, chunkBox, dx, dy, dz, Blocks.RED_STAINED_GLASS.defaultBlockState());
                int ox = dx > 0 ? 1 : -1;
                for (int dy = FLOOR + 1; dy <= FLOOR + 16; dy++) {
                    this.put(level, chunkBox, dx + ox, dy, dz, lava);
                    this.put(level, chunkBox, dx + 2 * ox, dy, dz, Blocks.BLACKSTONE.defaultBlockState());
                }
                this.put(level, chunkBox, dx + ox, FLOOR + 17, dz, Blocks.BLACKSTONE.defaultBlockState());
                if (dz == YARD_Z1 - 8 || dz == YARD_Z1 - 5) {
                    int cz = dz == YARD_Z1 - 8 ? -1 : 1;
                    for (int dy = FLOOR + 1; dy <= FLOOR + 16; dy++) this.put(level, chunkBox, dx + ox, dy, dz + cz, Blocks.BLACKSTONE.defaultBlockState());
                }
            }
            // 6) 둥지 섬과 다리
            if (r <= R_ISLAND) {
                for (int dy = LAVA - 5; dy <= FLOOR + 1; dy++) this.put(level, chunkBox, dx, dy, dz, dy == FLOOR + 1
                        ? (r < 2.2 ? Blocks.GILDED_BLACKSTONE.defaultBlockState() : r > R_ISLAND - 1.2 ? Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState() : path)
                        : Blocks.BLACKSTONE.defaultBlockState());
                if (r > R_ISLAND - 2.2 && r <= R_ISLAND - 1.2) this.put(level, chunkBox, dx, FLOOR + 2, dz, Blocks.RED_NETHER_BRICK_WALL.defaultBlockState());   // 둥지 테
            } else if (Math.abs(dx) <= 1 && dz > R_ISLAND && dz < R_LAKE + 1) {
                for (int dy = LAVA - 5; dy <= FLOOR; dy++) this.put(level, chunkBox, dx, dy, dz, dy == FLOOR ? path : Blocks.BLACKSTONE.defaultBlockState());
            }
        }
        // 둥지 테의 문(남쪽)과 네 귀퉁이 불기둥, 한가운데 제단
        for (int dx = -1; dx <= 1; dx++) for (int dz = R_ISLAND - 2; dz <= R_ISLAND; dz++) this.put(level, chunkBox, dx, FLOOR + 2, dz, air);
        for (int[] q : new int[][]{{4, 4}, {-4, 4}, {4, -4}, {-4, -4}}) {
            for (int dy = FLOOR + 2; dy <= FLOOR + 4; dy++) this.put(level, chunkBox, q[0], dy, q[1], Blocks.RED_NETHER_BRICKS.defaultBlockState());
            this.put(level, chunkBox, q[0], FLOOR + 5, q[1], Blocks.NETHERRACK.defaultBlockState());
            this.put(level, chunkBox, q[0], FLOOR + 6, q[1], Blocks.FIRE.defaultBlockState());
        }
        this.put(level, chunkBox, 0, ALTAR_DY, 0, ModBlocks.VERMILION_ALTAR.get().defaultBlockState()
                .setValue(com.example.animalfolklore.block.VermilionAltarBlock.NEST, true));
        // 분화구 턱에 피어오르는 연기 (건초 위 모닥불)
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3 + 0.4;
            int dx = (int) Math.round(Math.cos(a) * 26), dz = (int) Math.round(Math.sin(a) * 26);
            if (dz > 24) continue;
            this.put(level, chunkBox, dx, FLOOR, dz, Blocks.HAY_BLOCK.defaultBlockState());
            this.put(level, chunkBox, dx, FLOOR + 1, dz, Blocks.CAMPFIRE.defaultBlockState());
        }
        // 7) 길목 불 계열 몹 (안쪽으로 갈수록 강하게): 도깨비불 → 화서 → 와뉴도 → 살라만더
        int[][] mobs = {{0, 0, 98}, {14, 0, 94}, {-14, 0, 88}, {12, 0, 85}, {-10, 0, 78}, {9, 0, 70}, {-8, 0, 62}, {0, 0, 52},
                {6, FLOOR + 1, 36}, {-6, FLOOR + 1, 36}, {20, FLOOR + 1, 14}, {-20, FLOOR + 1, 14}, {16, FLOOR + 1, -20}, {-16, FLOOR + 1, -20}};
        String[] kinds = {"dokkaebi_fire", "dokkaebi_fire", "fire_rat", "fire_rat", "fire_rat", "wanyudo", "wanyudo", "wanyudo",
                "salamander", "salamander", "wanyudo", "wanyudo", "salamander", "salamander"};
        for (int i = 0; i < mobs.length; i++) {
            int dz = mobs[i][2];
            int dy = dz > YARD_Z1 ? (Math.abs(mobs[i][0]) <= 2 ? pathY(dz) : tierY(dz)) + 1 : mobs[i][1];
            this.spawn(level, chunkBox, kinds[i], mobs[i][0], dy, dz);
        }
    }

    /** 골짜기 한 칸: 마당(분화구 턱 높이), 계단식 단과 가운데 돌계단 길, 양옆 용암 강(단 끝에서 폭포), 산 밖 들판의 용암 삼각주와 바위 뿔. */
    private void breach(WorldGenLevel level, BoundingBox chunkBox, int dx, int dz, BlockState air, BlockState lava, BlockState path, BlockState pathEdge) {
        int ax = Math.abs(dx);
        double half = breachHalf(dz);
        boolean yard = dz <= YARD_Z1;
        if (yard) {
            if (ax > YARD_HALF) return;
            boolean edge = ax == YARD_HALF;
            for (int dy = FLOOR - 3; dy <= FLOOR; dy++) this.put(level, chunkBox, dx, dy, dz, dy == FLOOR ? (edge ? pathEdge : path) : Blocks.BLACKSTONE.defaultBlockState());
            for (int dy = FLOOR + 1; dy <= FLOOR + 14; dy++) this.put(level, chunkBox, dx, dy, dz, air);
            if (ax == 6) {   // 분화구에서 흘러나와 골짜기 용암 강으로 이어지는 물길
                this.put(level, chunkBox, dx, FLOOR, dz, lava);
            } else if (ax == 5 || ax == 7) this.put(level, chunkBox, dx, FLOOR + 1, dz, Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState());
            if (edge && dz % 4 == 0) this.put(level, chunkBox, dx, FLOOR + 1, dz, Blocks.LANTERN.defaultBlockState());
            this.fillDown(level, chunkBox, dx, FLOOR - 4, dz, Blocks.BASALT.defaultBlockState());
            return;
        }
        boolean inside = dz <= PATH_END && ax <= half;
        double dHalf = half + Math.max(0, dz - PATH_END) * 0.6;
        if (!inside && !(dz > PATH_END && ax <= dHalf)) return;
        int gy;
        if (inside) {
            gy = tierY(dz);
            BlockState floor = this.noise(dx, dz, 43) < 0.15 ? Blocks.MAGMA_BLOCK.defaultBlockState()
                    : this.smooth(dx, dz, 44) < 0.5 ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.BASALT.defaultBlockState();
            for (int dy = gy - 3; dy <= gy; dy++) this.put(level, chunkBox, dx, dy, dz, dy == gy ? floor : Blocks.BLACKSTONE.defaultBlockState());
            for (int dy = gy + 1; dy <= gy + 24; dy++) this.put(level, chunkBox, dx, dy, dz, air);
            this.fillDown(level, chunkBox, dx, gy - 4, dz, Blocks.BASALT.defaultBlockState());
            int k = (dz - YARD_Z1 - 1) % TIER_LEN;
            if (k == 0 && ax > 2) this.put(level, chunkBox, dx, gy, dz, Blocks.POLISHED_BLACKSTONE.defaultBlockState());   // 단 끝 테두리
        } else {   // 산 밖: 들판 겉흙을 검은 화산 지대로
            int x = this.center.getX() + dx, z = this.center.getZ() + dz;
            gy = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1 - this.center.getY();
            if (gy < -8 || gy > 12) return;
            double fade = (ax - half) / Math.max(1, dHalf - half);
            if (this.noise(dx, dz, 45) < 1 - fade * 0.8) {
                BlockState crust = this.noise(dx, dz, 46) < 0.12 ? Blocks.MAGMA_BLOCK.defaultBlockState()
                        : this.smooth(dx, dz, 47) < 0.55 ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.BASALT.defaultBlockState();
                for (int dy = gy - 1; dy <= gy; dy++) this.put(level, chunkBox, dx, dy, dz, crust);
                for (int dy = gy + 1; dy <= gy + 3; dy++) if (soft(this.get(level, dx, dy, dz))) this.put(level, chunkBox, dx, dy, dz, air);
            }
            // 바위 뿔
            for (int i = 0; i < 12; i++) {
                double px = (this.noise(i, 0, 51) - 0.5) * 2 * (half + 22), pz = PATH_END - 4 + this.noise(i, 1, 51) * (DELTA_END - PATH_END);
                if (Math.abs(px) < 6) continue;
                double d = Math.sqrt((dx - px) * (dx - px) + (dz - pz) * (dz - pz)), rad = 2 + this.noise(i, 2, 51) * 1.5;
                if (d < rad) {
                    int hgt = (int) ((5 + this.noise(i, 3, 51) * 9) * (1 - d / rad)) + 1;
                    for (int dy = gy + 1; dy <= gy + hgt; dy++) this.put(level, chunkBox, dx, dy, dz, (dy + i) % 3 == 0 ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.BASALT.defaultBlockState());
                }
            }
        }
        // 용암 강: 둑(양옆 같은 높이 돌) 사이로 흘러 단 끝에서 아래 단으로 떨어진다
        for (int side = -1; side <= 1; side += 2) {
            double c = this.river(dz, side);
            if (Math.abs(dx - c) <= 1.2) {
                this.put(level, chunkBox, dx, gy - 1, dz, Blocks.BLACKSTONE.defaultBlockState());
                this.put(level, chunkBox, dx, gy, dz, lava);
                if (inside && (dz - YARD_Z1 - 1) % TIER_LEN == TIER_LEN - 1 && tierY(dz + 1) < gy) {   // 단 끝: 벼랑 면에 파인 홈으로 쏟아지는 용암 폭포
                    for (int dy = tierY(dz + 1); dy <= gy; dy++) this.put(level, chunkBox, dx, dy, dz, lava);
                }
            } else if (Math.abs(dx - c) <= 2.4 && !inside) this.put(level, chunkBox, dx, gy, dz, Blocks.BLACKSTONE.defaultBlockState());
        }
        // 가운데 돌계단 길 (단 앞머리에선 둑길로 한 칸씩 내려간다)
        if (inside && ax <= 3) {
            int py = pathY(dz);
            boolean raised = py > gy;
            for (int dy = gy; dy <= py; dy++) this.put(level, chunkBox, dx, dy, dz, dy == py ? (ax >= 2 ? pathEdge : path) : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            if (ax == 3) {
                if (raised || dz % 3 == 0) this.put(level, chunkBox, dx, py + 1, dz, Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState());
                if (!raised && dz % 9 == 4) this.put(level, chunkBox, dx, py + 2, dz, Blocks.LANTERN.defaultBlockState());
            } else {
                for (int dy = py + 1; dy <= py + 4; dy++) this.put(level, chunkBox, dx, dy, dz, air);
                if (ax <= 2 && pathY(dz - 1) > py) this.put(level, chunkBox, dx, py + 1, dz, Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.StairBlock.FACING, net.minecraft.core.Direction.NORTH));
            }
        }
    }

    private void spawn(WorldGenLevel level, BoundingBox chunk, String id, int dx, int dy, int dz) {
        BlockPos p = this.center.offset(dx, dy, dz);
        if (!chunk.isInside(p)) return;
        var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(com.example.animalfolklore.AnimalFolklore.id(id));
        var e = type.create(level.getLevel(), net.minecraft.world.entity.EntitySpawnReason.STRUCTURE);
        if (!(e instanceof net.minecraft.world.entity.Mob m)) return;
        m.snapTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 180.0f, 0);
        m.setPersistenceRequired();
        level.addFreshEntityWithPassengers(m);
    }
}
