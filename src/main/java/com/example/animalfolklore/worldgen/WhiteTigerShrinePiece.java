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
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import org.jspecify.annotations.Nullable;

/**
 * 백호의 바위산 (청크마다 자기 범위만 그린다).
 * <pre>
 *   바위산: 밑 반경 R_M, 높이 약 H_PEAK. 아래는 가문비나무 숲과 이끼 낀 돌, 위로 갈수록 맨 바위, 꼭대기는 눈.
 *   동굴: 남쪽 산자락의 굴 입구에서 산 밑을 한 바퀴 휘감으며 내려가는 자연 동굴. 길목마다 넓은 방(ROOMS)과 막다른 곁굴(BRANCHES).
 *         안으로 갈수록 강한 몹: 코볼트 → 늑대인간 → 트롤 → 누에 → 아마루크 → 장산범.
 *   공동: 산 밑 FLOOR 깊이의 거대한 공동 (반경 CR, 높이 CH). 북쪽에 산신각, 그 앞 돌길에 육오가 지킨다.
 *         육오를 쓰러뜨린 뒤 산신각 안에 들어서면 백호가 나타나 공동에서 싸운다 ({@link com.example.animalfolklore.block.WhiteTigerAltarBlock}).
 * </pre>
 */
public class WhiteTigerShrinePiece extends StructurePiece {
    /** 백호 싸움터 반경, 싸움터 위로 쓰는 높이 (백호가 쓴다). */
    public static final int R = 28, CLEAR = 24;
    /** 옛 산신각(지금은 육오 자리)의 제단·굴 자리: 예전에 불린 백호가 쓴다. */
    public static final int ALTAR_DX = 21, CAVE_END = -46;

    public static final int R_M = 88, H_PEAK = 96;
    /** 공동 바닥 깊이, 반경, 높이, 산신각 가운데 z. */
    public static final int FLOOR = -40, CR = 38, CH = 28, SZ = -18;
    /** 제단 자리 (산 중심 기준). */
    public static final int ALT_DY = FLOOR + 3, ALT_DZ = SZ - 4;
    /** 제단 기준: 공동 한가운데(서 있는 높이), 육오가 서는 곳, 백호가 나타나는 곳 (z 차이). */
    public static final int ARENA_DY = FLOOR + 1 - ALT_DY, ARENA_DZ = -ALT_DZ, LUWU_DZ = SZ + 16 - ALT_DZ, TIGER_DZ = SZ - ALT_DZ;

    /** 동굴 길 (x, 높이, z): 굴 입구에서 공동 남쪽 끝까지. */
    static final double[][] PATH = {
            {0, 2, 94}, {0, 1, 76}, {18, -5, 62}, {44, -11, 46}, {56, -17, 12}, {46, -23, -30},
            {16, -27, -56}, {-28, -31, -52}, {-54, -35, -14}, {-46, -38, 26}, {-20, -39, 44}, {0, -39, 36}};
    /** 넓은 방이 있는 길 점, 반경. */
    static final int[] ROOMS = {2, 4, 6, 8};
    static final double ROOM_R = 9;
    /** 막다른 곁굴: 길 점 번호, 끝 (x, 높이, z). */
    static final double[][] BRANCHES = {{3, 50, -6, 60}, {5, 66, -21, -38}, {7, -36, -28, -70}, {9, -72, -36, 22}};
    static final double TUNNEL_R = 3.4;

    private final BlockPos center;   // 산 한가운데 땅 높이
    private final long seed;

    public WhiteTigerShrinePiece(BlockPos center) {
        super(ModStructures.WHITE_TIGER_SHRINE_PIECE.get(), 0, new BoundingBox(
                center.getX() - R_M - 2, center.getY() + FLOOR - 6, center.getZ() - R_M - 2,
                center.getX() + R_M + 2, center.getY() + H_PEAK + 30, center.getZ() + R_M + 8));
        this.center = center;
        this.seed = center.asLong() * 31L + 7L;
    }

    public WhiteTigerShrinePiece(CompoundTag tag) {
        super(ModStructures.WHITE_TIGER_SHRINE_PIECE.get(), tag);
        this.center = new BlockPos(tag.getIntOr("CX", 0), tag.getIntOr("CY", 0), tag.getIntOr("CZ", 0));
        this.seed = this.center.asLong() * 31L + 7L;
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("CX", this.center.getX());
        tag.putInt("CY", this.center.getY());
        tag.putInt("CZ", this.center.getZ());
    }

    // ------------------------------------------------------------------ 잡음

    private double noise(int x, int z, int salt) {
        long h = this.seed ^ (x * 341873128712L) ^ (z * 132897987541L) ^ (salt * 0x9E3779B97F4A7C15L);
        h = (h ^ (h >>> 33)) * 0xff51afd7ed558ccdL;
        h ^= h >>> 33;
        return (h & 0xFFFF) / 65535.0;
    }

    private double smooth(int x, int z, int salt, int cell) {
        int gx = Math.floorDiv(x, cell), gz = Math.floorDiv(z, cell);
        double fx = (x - gx * cell) / (double) cell, fz = (z - gz * cell) / (double) cell;
        double a = this.noise(gx, gz, salt), b = this.noise(gx + 1, gz, salt), c = this.noise(gx, gz + 1, salt), d = this.noise(gx + 1, gz + 1, salt);
        fx = fx * fx * (3 - 2 * fx);
        fz = fz * fz * (3 - 2 * fz);
        return (a + (b - a) * fx) * (1 - fz) + (c + (d - c) * fx) * fz;
    }

    // ------------------------------------------------------------------ 모양

    /** 바위산 높이 (땅 기준). 산 밖이면 MIN. */
    private int mountain(int dx, int dz) {
        double r = Math.sqrt(dx * dx + dz * dz);
        if (r > R_M) return Integer.MIN_VALUE;
        double k = (R_M - r) / R_M;
        double ang = Math.atan2(dz, dx);
        double ridge = 0.78 + 0.16 * Math.sin(ang * 3 + this.noise(1, 2, 3) * 6) + 0.1 * Math.sin(ang * 7 + this.noise(2, 1, 3) * 6);
        double h = H_PEAK * Math.pow(k, 1.45) * ridge;
        // 곁봉우리 둘
        for (int i = 0; i < 2; i++) {
            double pa = this.noise(i, 9, 4) * Math.PI * 2, pr = 26 + this.noise(i, 8, 4) * 14;
            double px = Math.cos(pa) * pr, pz = Math.sin(pa) * pr, d = Math.hypot(dx - px, dz - pz);
            h += 26 * Math.exp(-d * d / 180.0);
        }
        h += (this.smooth(dx, dz, 5, 6) - 0.5) * 10 + (this.smooth(dx, dz, 6, 3) - 0.5) * 5 * k;
        return (int) Math.round(h);
    }

    /** 점에서 선분까지 가로 거리와 그 자리의 길 높이. */
    private static double[] seg(double px, double pz, double[] a, double[] b) {
        double vx = b[0] - a[0], vz = b[2] - a[2], len2 = vx * vx + vz * vz;
        double t = len2 == 0 ? 0 : Math.max(0, Math.min(1, ((px - a[0]) * vx + (pz - a[2]) * vz) / len2));
        double qx = a[0] + vx * t, qz = a[2] + vz * t;
        return new double[]{Math.hypot(px - qx, pz - qz), a[1] + (b[1] - a[1]) * t};
    }

    /** 동굴(빈 곳)인가: 공동, 길, 방, 곁굴. 반환: 0 = 아님, 1 = 길·방, 2 = 공동. */
    private int cave(int dx, int dy, int dz) {
        // 공동
        if (dy > FLOOR && dy <= FLOOR + CH) {
            double ang = Math.atan2(dz, dx), cr = CR + (this.smooth((int) (ang * 12), 0, 7, 2) - 0.5) * 8;
            double ey = (dy - FLOOR) / (double) CH;
            if ((dx * dx + dz * dz) / (cr * cr) + ey * ey < 1.0) return 2;
        }
        double wob = (this.smooth(dx, dz + dy * 3, 8, 4) - 0.5) * 2.2;
        for (int i = 0; i + 1 < PATH.length; i++) {
            if (this.tube(dx, dy, dz, PATH[i], PATH[i + 1], TUNNEL_R + wob)) return 1;
        }
        for (int i : ROOMS) {
            double[] p = PATH[i];
            double hd = Math.hypot(dx - p[0], dz - p[2]), rr = ROOM_R + wob * 1.5;
            if (dy >= p[1] - 1 && (hd / rr) * (hd / rr) + ((dy - (p[1] - 1)) / 7.0) * ((dy - (p[1] - 1)) / 7.0) < 1.0) return 1;
        }
        for (double[] b : BRANCHES) {
            double[] end = {b[1], b[2], b[3]};
            if (this.tube(dx, dy, dz, PATH[(int) b[0]], end, TUNNEL_R - 0.6 + wob)) return 1;
            double hd = Math.hypot(dx - end[0], dz - end[2]);
            if (dy >= end[1] - 1 && (hd / 5.5) * (hd / 5.5) + ((dy - (end[1] - 1)) / 5.0) * ((dy - (end[1] - 1)) / 5.0) < 1.0) return 1;
        }
        return 0;
    }

    /** 굴 단면: 바닥은 길 높이 - 2 에 평평하고, 위는 둥근 아치. */
    private boolean tube(int dx, int dy, int dz, double[] a, double[] b, double rad) {
        double[] s = seg(dx, dz, a, b);
        if (s[0] >= rad) return false;
        double base = Math.floor(s[1]) - 1;
        if (dy < base) return false;
        double ey = (dy - base) / (rad + 2.0);
        return (s[0] / rad) * (s[0] / rad) + ey * ey < 1.0;
    }

    /** 이 칸 둘레에 동굴이 있을 수 있는가 (빨리 거르기). */
    private boolean nearCave(int dx, int dz) {
        if (dx * dx + dz * dz < (CR + 6) * (CR + 6)) return true;
        for (int i = 0; i + 1 < PATH.length; i++) if (seg(dx, dz, PATH[i], PATH[i + 1])[0] < ROOM_R + 3) return true;
        for (double[] b : BRANCHES) if (seg(dx, dz, PATH[(int) b[0]], new double[]{b[1], b[2], b[3]})[0] < 8) return true;
        return false;
    }

    // ------------------------------------------------------------------ 그리기

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox box = this.getBoundingBox();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int cx = this.center.getX(), cy = this.center.getY(), cz = this.center.getZ();
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int x = Math.max(chunkBox.minX(), box.minX()); x <= Math.min(chunkBox.maxX(), box.maxX()); x++) {
            for (int z = Math.max(chunkBox.minZ(), box.minZ()); z <= Math.min(chunkBox.maxZ(), box.maxZ()); z++) {
                int dx = x - cx, dz = z - cz;
                int top = this.mountain(dx, dz);
                boolean near = this.nearCave(dx, dz);
                // 1) 바위산
                if (top > -3) {
                    for (int dy = -3; dy <= top; dy++) {
                        pos.set(x, cy + dy, z);
                        level.setBlock(pos, this.rock(dx, dy, dz, top), 2);
                    }
                    if (top > 66 && this.noise(dx, dz, 21) < 0.7) level.setBlock(pos.set(x, cy + top + 1, z), Blocks.SNOW.defaultBlockState(), 2);
                    this.fillDown(level, pos, x, z, cy - 4);
                }
                // 2) 나무 (가문비나무, 잎은 썩지 않게)
                if (top != Integer.MIN_VALUE || Math.hypot(dx, dz) <= R_M + 4) this.trees(level, pos, chunkBox, dx, dz);
                // 3) 동굴 파기 · 공동 천장의 빛나는 돌
                if (near) {
                    int hi = Math.max(top, 4) + 2;
                    int below = 0;
                    for (int dy = FLOOR - 1; dy <= hi; dy++) {
                        int c = this.cave(dx, dy, dz);
                        pos.set(x, cy + dy, z);
                        if (c != 0) {
                            if (below == 0) {   // 동굴 바닥이 자연 동굴·물에 뚫려 있으면 메워 길이 끊기지 않게
                                BlockPos under = pos.below();
                                BlockState u = level.getBlockState(under);
                                if (u.isAir() || u.liquid() || u.canBeReplaced()) level.setBlock(under, Blocks.COBBLESTONE.defaultBlockState(), 2);
                            }
                            level.setBlock(pos, air, 2);
                        } else if (dy == FLOOR && dx * dx + dz * dz < (CR + 4) * (CR + 4)) {
                            level.setBlock(pos, this.caveFloor(dx, dz), 2);
                        } else if (dy > FLOOR + 10 && this.cave(dx, dy - 1, dz) == 2 && this.noise(dx * 3 + dy, dz, 22) < 0.05) {
                            level.setBlock(pos, Blocks.GLOWSTONE.defaultBlockState(), 2);   // 공동 천장의 빛나는 돌
                        }
                        below = c;
                    }
                }
                // 4) 공동: 돌길, 석등, 산신각
                if (dx * dx + dz * dz < CR * CR) {
                    for (int dy = FLOOR; dy <= FLOOR + 20; dy++) {
                        BlockState s = this.shrine(dx, dy, dz);
                        if (s == null) s = this.walk(dx, dy, dz);
                        if (s != null) level.setBlock(pos.set(x, cy + dy, z), s, 2);
                    }
                }
            }
        }
        // 5) 방의 등불과 몹 (안으로 갈수록 강하게)
        for (int i : ROOMS) {
            double[] p = PATH[i];
            this.put(level, chunkBox, (int) p[0], (int) Math.floor(p[1]) - 1, (int) p[2], Blocks.LANTERN.defaultBlockState());
        }
        this.put(level, chunkBox, 2, 1, 80, Blocks.LANTERN.defaultBlockState());
        String[][] mobs = {{}, {"kobold", "kobold"}, {"kobold", "kobold", "werewolf"}, {"werewolf"}, {"werewolf", "troll"}, {"troll"},
                {"troll", "nue"}, {"nue"}, {"nue", "amarok"}, {"amarok", "jangsanbeom"}, {"jangsanbeom"}, {}};
        for (int i = 0; i < PATH.length; i++) {
            double[] p = PATH[i];
            for (int j = 0; j < mobs[i].length; j++) {
                this.spawn(level, chunkBox, mobs[i][j], (int) p[0] + (j - 1) * 2, (int) Math.floor(p[1]) - 1, (int) p[2] + (j % 2) * 2);
            }
        }
    }

    private void put(WorldGenLevel level, BoundingBox chunk, int dx, int dy, int dz, BlockState st) {
        BlockPos p = this.center.offset(dx, dy, dz);
        if (chunk.isInside(p)) level.setBlock(p, st, 2);
    }

    private void spawn(WorldGenLevel level, BoundingBox chunk, String id, int dx, int dy, int dz) {
        BlockPos p = this.center.offset(dx, dy, dz);
        if (!chunk.isInside(p)) return;
        var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(com.example.animalfolklore.AnimalFolklore.id(id));
        var e = type.create(level.getLevel(), net.minecraft.world.entity.EntitySpawnReason.STRUCTURE);
        if (!(e instanceof net.minecraft.world.entity.Mob m)) return;
        m.snapTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0, 0);
        m.setPersistenceRequired();
        level.addFreshEntityWithPassengers(m);
    }

    /** 산 재료: 아래는 이끼 낀 돌과 흙, 위로 맨 바위, 꼭대기는 눈. */
    private BlockState rock(int dx, int dy, int dz, int top) {
        double n = this.smooth(dx * 2 + dy, dz * 2 - dy, 11, 3);
        if (dy == top) {
            if (dy > 70) return Blocks.SNOW_BLOCK.defaultBlockState();
            if (dy > 56) return n < 0.4 ? Blocks.SNOW_BLOCK.defaultBlockState() : n < 0.75 ? Blocks.STONE.defaultBlockState() : Blocks.ANDESITE.defaultBlockState();
            if (dy > 26) return n < 0.5 ? Blocks.STONE.defaultBlockState() : n < 0.8 ? Blocks.ANDESITE.defaultBlockState() : Blocks.GRAVEL.defaultBlockState();
            double g = this.noise(dx, dz, 12);
            if (g < 0.55) return Blocks.GRASS_BLOCK.defaultBlockState();
            if (g < 0.75) return Blocks.PODZOL.defaultBlockState();
            return g < 0.88 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState();
        }
        if (dy > top - 3 && top <= 26) return Blocks.DIRT.defaultBlockState();
        return n < 0.62 ? Blocks.STONE.defaultBlockState() : n < 0.82 ? Blocks.ANDESITE.defaultBlockState() : n < 0.92 ? Blocks.TUFF.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState();
    }

    private BlockState caveFloor(int dx, int dz) {
        double n = this.noise(dx, dz, 13);
        return n < 0.5 ? Blocks.STONE.defaultBlockState() : n < 0.7 ? Blocks.COARSE_DIRT.defaultBlockState() : n < 0.85 ? Blocks.GRAVEL.defaultBlockState() : Blocks.MOSS_BLOCK.defaultBlockState();
    }

    /** 가문비나무: 9칸 격자마다 하나, 산 아래쪽 흙 위에만. */
    private void trees(WorldGenLevel level, BlockPos.MutableBlockPos pos, BoundingBox chunk, int dx, int dz) {
        int gx = Math.floorDiv(dx, 9), gz = Math.floorDiv(dz, 9);
        for (int ox = -1; ox <= 1; ox++) for (int oz = -1; oz <= 1; oz++) {
            int tx = (gx + ox) * 9 + 2 + (int) (this.noise(gx + ox, gz + oz, 31) * 5), tz = (gz + oz) * 9 + 2 + (int) (this.noise(gx + ox, gz + oz, 32) * 5);
            int base = this.mountain(tx, tz);
            if (base < 2 || base > 24 || Math.hypot(tx, tz) > R_M - 5 || Math.abs(tx) < 8 && tz > 60) continue;   // 굴 입구 앞은 비운다
            if (this.noise(tx, tz, 12) >= 0.75) continue;   // 흙 위에만
            int th = 7 + (int) (this.noise(tx, tz, 33) * 5);
            int ddx = dx - tx, ddz = dz - tz;
            for (int y = 1; y <= th + 1; y++) {
                BlockState s = null;
                if (ddx == 0 && ddz == 0 && y <= th) s = Blocks.SPRUCE_LOG.defaultBlockState();
                else if (y >= 3) {
                    double rad = (th + 2 - y) * 0.42 + (y % 2 == 0 ? 0.6 : 0);
                    if (ddx * ddx + ddz * ddz <= rad * rad) s = Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
                }
                if (s == null) continue;
                pos.set(this.center.getX() + dx, this.center.getY() + base + y, this.center.getZ() + dz);
                if (chunk.isInside(pos) && (s.is(Blocks.SPRUCE_LOG) || level.getBlockState(pos).isAir())) level.setBlock(pos, s, 2);
            }
        }
    }

    /** 공동 바닥의 돌길(남쪽 동굴 끝 → 산신각 앞)과 석등. */
    private @Nullable BlockState walk(int dx, int dy, int dz) {
        if (dz < SZ + 8 || dz > CR) return null;
        if (dy == FLOOR && Math.abs(dx) <= 2) return Math.abs(dx) == 2 ? Blocks.POLISHED_ANDESITE.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState();
        if (Math.abs(dx) == 4 && Math.floorMod(dz - SZ, 8) == 4 && dz < CR - 6) {   // 석등
            if (dy == FLOOR + 1 || dy == FLOOR + 2) return Blocks.STONE_BRICK_WALL.defaultBlockState();
            if (dy == FLOOR + 3) return Blocks.LANTERN.defaultBlockState();
        }
        return null;
    }

    /** 산신각: 돌 기단 위 붉은 기둥과 흰 벽, 단청 띠, 기와지붕. 앞은 백호가 드나들 만큼 활짝 트였다. */
    private @Nullable BlockState shrine(int dx, int dy, int dz) {
        int ax = Math.abs(dx), lz = dz - SZ;
        int rel = dy - FLOOR;
        // 기단 (2층) 과 앞 계단
        if (ax <= 9 && lz >= -8 && lz <= 7 && rel >= 1 && rel <= 2) {
            if (rel == 2 && ax <= 6 && lz >= -5 && lz <= 3) return Blocks.SPRUCE_PLANKS.defaultBlockState();
            return ax == 9 || lz == -8 || lz == 7 ? Blocks.POLISHED_ANDESITE.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState();
        }
        if (lz == 8 && ax <= 3 && rel == 1) return Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
        // 제단
        if (dx == 0 && dz == ALT_DZ && dy == ALT_DY) return ModBlocks.WHITE_TIGER_ALTAR.get().defaultBlockState()
                .setValue(com.example.animalfolklore.block.WhiteTigerAltarBlock.CAVERN, true);
        if (ax == 1 && dz == ALT_DZ && dy == ALT_DY) return Blocks.CANDLE.defaultBlockState()
                .setValue(net.minecraft.world.level.block.CandleBlock.LIT, true);
        // 몸채: |x|≤7, z SZ-6..SZ+4, 높이 11
        if (ax <= 7 && lz >= -6 && lz <= 4 && rel >= 3 && rel <= 13) {
            boolean front = lz == 4, back = lz == -6, side = ax == 7;
            boolean pillar = (front || back) && (ax == 7 || ax == 4) || side && (lz == -1);
            if (pillar) return Blocks.STRIPPED_MANGROVE_LOG.defaultBlockState();
            if (rel == 13 && (front || back || side)) return Blocks.DARK_OAK_PLANKS.defaultBlockState();
            if (rel == 12 && (front || back || side)) return Blocks.CYAN_TERRACOTTA.defaultBlockState();   // 단청 띠
            if (back || side) return rel == 3 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : Blocks.CALCITE.defaultBlockState();
            return Blocks.AIR.defaultBlockState();
        }
        // 기와지붕: 아래로 갈수록 넓게 처마를 낸다
        int[][] roof = {{9, -8, 6}, {8, -7, 5}, {7, -5, 3}, {6, -3, 1}, {6, -1, -1}};
        for (int k = 0; k < roof.length; k++) {
            if (rel != 14 + k) continue;
            int[] q = roof[k];
            if (ax <= q[0] && lz >= q[1] && lz <= q[2]) {
                boolean edge = ax == q[0] || lz == q[1] || lz == q[2];
                if (k == 4) return Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();   // 용마루
                return edge && k == 0 ? Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState() : Blocks.DEEPSLATE_TILES.defaultBlockState();
            }
        }
        if (rel == 19 && ax == 6 && lz == -1) return Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState();   // 용마루 끝 장식
        // 처마 끝에 매단 등
        if (rel == 13 && ax == 9 && (lz == 6 || lz == -8)) return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        if (rel >= 3 && rel <= 13 && ax <= 9 && lz >= -8 && lz <= 6) return Blocks.AIR.defaultBlockState();   // 처마 아래 비우기
        return null;
    }

    /** 땅 아래 빈 곳(물·흙 등)을 단단한 땅에 닿을 때까지 메운다. */
    private void fillDown(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int fromY) {
        for (int y = fromY; y > fromY - 60 && y > level.getMinY(); y--) {
            pos.set(x, y, z);
            BlockState current = level.getBlockState(pos);
            boolean soft = current.isAir() || current.liquid() || current.canBeReplaced()
                    || current.is(net.minecraft.tags.BlockTags.LEAVES) || current.is(net.minecraft.tags.BlockTags.LOGS) || current.is(net.minecraft.tags.BlockTags.FLOWERS);
            if (!soft) break;   // 나무·풀은 땅이 아니다 (산이 숲 위에 떠 있지 않게)
            level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
        }
    }
}
