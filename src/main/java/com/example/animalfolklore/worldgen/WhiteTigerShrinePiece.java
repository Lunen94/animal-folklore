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
 *   산길: 남쪽 산자락에서 동쪽 비탈을 휘감아 높은 곳의 굴 입구까지 오른다.
 *   동굴: 입구 굴 → 꼭대기 밑 첫 방 → 왼쪽으로 내려가 오른쪽 둘째 방 → 다시 왼쪽 아래로 → 맨 아래 공동. 산 속을 지그재그로 내려가며 막다른 곁굴(BRANCHES).
 *         아래로 갈수록 강한 몹: 코볼트 → 늑대인간 → 트롤 → 누에 → 아마로크 → 장산범.
 *   공동: 산 속에서 땅 밑까지 이어진 거대한 공동 (바닥 FLOOR, 반경 CR, 높이 CH). 북쪽에 산신각, 그 앞 돌길에 육오가 지킨다.
 *         육오를 쓰러뜨린 뒤 산신각 안에 들어서면 백호가 나타나 공동에서 싸운다 ({@link com.example.animalfolklore.block.WhiteTigerAltarBlock}).
 * </pre>
 */
public class WhiteTigerShrinePiece extends StructurePiece {
    /** 백호 싸움터 반경, 싸움터 위로 쓰는 높이 (백호가 쓴다). */
    public static final int R = 28, CLEAR = 24;
    /** 옛 산신각(지금은 육오 자리)의 제단·굴 자리: 예전에 불린 백호가 쓴다. */
    public static final int ALTAR_DX = 21, CAVE_END = -46;

    public static final int R_M = 88, H_PEAK = 112;
    /** 공동 바닥 깊이, 반경, 높이, 산신각 가운데 z. 공동은 산 밑 땅속까지 파고든다. */
    public static final int FLOOR = -28, CR = 32, CH = 36, SZ = -14;
    /** 제단 자리 (산 중심 기준). */
    public static final int ALT_DY = FLOOR + 3, ALT_DZ = SZ - 4;
    /** 제단 기준: 공동 한가운데(서 있는 높이), 육오가 서는 곳, 백호가 나타나는 곳 (z 차이). */
    public static final int ARENA_DY = FLOOR + 1 - ALT_DY, ARENA_DZ = -ALT_DZ, LUWU_DZ = SZ + 16 - ALT_DZ, TIGER_DZ = SZ - ALT_DZ;

    /** 산 속 방: 가운데 (x, 높이, z), 반지름 (x, 위, z), 바닥 높이. 위층 방에서 지그재그로 내려가 맨 아래 공동에 닿는다. */
    static final double[][] ROOMS = {
            {-8, 50, 0, 16, 12, 14, 40},     // 1: 입구 굴 안쪽 첫 방 (산 꼭대기 밑)
            {28, 22, 4, 14, 10, 12, 14},     // 2: 오른쪽 중간 방
    };
    /** 굴 (x, 높이, z 점들): 입구 굴은 따로 (entrance). */
    static final double[][][] TUBES = {
            {{-18, 41, -3}, {-34, 34, -10}, {-38, 29, 4}, {-8, 25, 12}, {16, 16, 8}},          // 첫 방 → 왼쪽으로 내려가 → 오른쪽 방
            {{20, 15, -6}, {-8, 10, -16}, {-40, 4, -12}, {-44, -4, 4}, {-46, -12, 18}, {-38, -20, 30}, {-29, -27, 33}, {-20, -27, 24}},   // 오른쪽 방 → 왼쪽 아래로 → 공동
    };
    /** 막다른 곁굴: 시작 (x,높이,z) → 끝 (x,높이,z). */
    static final double[][] BRANCHES = {{-8, 41, -10, -14, 42, -30}, {30, 15, 12, 34, 14, 30}, {-24, 7, -14, -34, 6, -34}, {-44, 0, 0, -62, -2, 10}};
    static final double TUNNEL_R = 3.4;
    /** 입구 굴 높이와 산길. */
    static final int ENTRY_Y = 42;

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

    private int entranceX = Integer.MIN_VALUE;

    /** 입구 굴이 산 동쪽 비탈로 나오는 x: 산 높이가 입구 굴 천장보다 낮아지는 곳. */
    private int entranceX() {
        if (this.entranceX == Integer.MIN_VALUE) {
            int x = 10;
            while (x < R_M - 4 && this.rawMountain(x, 0) >= ENTRY_Y + 5) x++;
            this.entranceX = x;
        }
        return this.entranceX;
    }

    /** 산길: 남쪽 산자락에서 동쪽 비탈을 휘감아 입구까지 오르는 길 점 (x, 높이, z). */
    private double[][] trail() {
        int ex = this.entranceX();
        int n = 12;
        double[][] t = new double[n + 1][];
        for (int i = 0; i <= n; i++) {
            double f = i / (double) n, ang = Math.toRadians(100 * (1 - f)), r = (R_M - 4) * (1 - f) + (ex + 2) * f;
            t[i] = new double[]{Math.cos(ang) * r, 1 + (ENTRY_Y - 2) * f, Math.sin(ang) * r};
        }
        return t;
    }

    /** 바위산 높이 (땅 기준, 산길 반영). 산 밖이면 MIN. */
    private int mountain(int dx, int dz) {
        int h = this.rawMountain(dx, dz);
        if (h == Integer.MIN_VALUE) return h;
        double[][] t = this.trail();
        for (int i = 0; i + 1 < t.length; i++) {
            double[] q = seg(dx, dz, t[i], t[i + 1]);
            if (q[0] <= 2.0) return (int) Math.floor(q[1]);   // 산길: 비탈을 깎거나 메워 그 높이로
        }
        return h;
    }

    private int rawMountain(int dx, int dz) {
        double r = Math.sqrt(dx * dx + dz * dz);
        if (r > R_M) return Integer.MIN_VALUE;
        double k = (R_M - r) / R_M;
        double ang = Math.atan2(dz, dx);
        double ridge = 0.78 + 0.16 * Math.sin(ang * 3 + this.noise(1, 2, 3) * 6) + 0.1 * Math.sin(ang * 7 + this.noise(2, 1, 3) * 6);
        double h = H_PEAK * Math.pow(k, 1.2) * ridge;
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

    /** 동굴(빈 곳)인가: 공동, 굴, 방, 곁굴. 반환: 0 = 아님, 1 = 굴·방, 2 = 공동. */
    private int cave(int dx, int dy, int dz) {
        // 공동
        if (dy > FLOOR && dy <= FLOOR + CH) {
            double ang = Math.atan2(dz, dx), cr = CR + (this.smooth((int) (ang * 12), 0, 7, 2) - 0.5) * 6;
            double ey = (dy - FLOOR) / (double) CH;
            if ((dx * dx + dz * dz) / (cr * cr) + ey * ey < 1.0) return 2;
        }
        double wob = (this.smooth(dx, dz + dy * 3, 8, 4) - 0.5) * 2.2;
        // 입구 굴: 동쪽 비탈에서 첫 방으로
        if (this.tube(dx, dy, dz, new double[]{this.entranceX() + 4, ENTRY_Y, 0}, new double[]{0, ENTRY_Y, 0}, TUNNEL_R + wob)) return 1;
        for (double[][] t : TUBES) {
            for (int i = 0; i + 1 < t.length; i++) if (this.tube(dx, dy, dz, t[i], t[i + 1], TUNNEL_R + wob)) return 1;
        }
        for (double[] r : ROOMS) {
            if (dy < r[6]) continue;
            double ex = (dx - r[0]) / (r[3] + wob), ey = (dy - r[1]) / r[4], ez = (dz - r[2]) / (r[5] + wob);
            if (ex * ex + ey * ey + ez * ez < 1.0) return 1;
        }
        for (double[] b : BRANCHES) {
            double[] st = {b[0], b[1], b[2]}, end = {b[3], b[4], b[5]};
            if (this.tube(dx, dy, dz, st, end, TUNNEL_R - 0.6 + wob)) return 1;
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
        if (Math.abs(dz) < 8 && dx > -4 && dx < this.entranceX() + 8) return true;
        for (double[][] t : TUBES) for (int i = 0; i + 1 < t.length; i++) if (seg(dx, dz, t[i], t[i + 1])[0] < 7) return true;
        for (double[] r : ROOMS) if (Math.hypot((dx - r[0]) / (r[3] + 2), (dz - r[2]) / (r[5] + 2)) < 1.0) return true;
        for (double[] b : BRANCHES) if (seg(dx, dz, new double[]{b[0], b[1], b[2]}, new double[]{b[3], b[4], b[5]})[0] < 8) return true;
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
        // 5) 방의 등불과 몹 (아래로 갈수록 강하게): 입구 굴 코볼트 → 첫 방 → 굴 → 둘째 방 → 아래 굴 → 공동 앞
        for (double[] r : ROOMS) this.put(level, chunkBox, (int) r[0], (int) r[6], (int) r[2], Blocks.LANTERN.defaultBlockState());
        this.put(level, chunkBox, this.entranceX() - 2, ENTRY_Y - 1, 2, Blocks.LANTERN.defaultBlockState());
        int ex = this.entranceX();
        Object[][] mobs = {
                {"kobold", ex - 6, ENTRY_Y - 1, 0}, {"kobold", ex - 10, ENTRY_Y - 1, 1},
                {"kobold", -8, 40, 4}, {"werewolf", -12, 40, -4}, {"werewolf", -2, 40, -2},
                {"troll", -36, 30, -4}, {"troll", -8, 24, 12},
                {"nue", 28, 14, 0}, {"troll", 32, 14, 6}, {"nue", 24, 14, 8},
                {"amarok", -8, 9, -16}, {"amarok", -42, 3, -10},
                {"jangsanbeom", -44, -5, 4}, {"jangsanbeom", -38, -21, 30}};
        for (Object[] m : mobs) this.spawn(level, chunkBox, (String) m[0], (int) m[1], (int) m[2], (int) m[3]);
        this.guide(level, chunkBox);
    }

    // ------------------------------------------------------------------ 길 안내 (사용자 지적 2026-12-24: 입구를 찾지 못한다)

    /** 산길 너비 반경, 산길 위로 비우는 높이. */
    private static final double PATH_R = 2.6;
    private static final int PATH_CLEAR = 5;

    /**
     * 산길을 돌바닥으로 깔고 (다른 산에 묻혔으면 위를 비우고), 굽이마다 석등, 남쪽 산자락과 동쪽 굴 입구에 붉은 홍살문, 그 곁에 멀리서도 보이는 연기 모닥불을 세운다.
     * 새로 생기는 신전은 땅을 만들 때, 이미 생긴 신전은 {@link WhiteTigerTrail} 이 사람이 다가올 때 한 번 부른다.
     */
    void guide(WorldGenLevel level, BoundingBox box) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockState air = Blocks.AIR.defaultBlockState();
        double[][] t = this.trail();
        int cx = this.center.getX(), cy = this.center.getY(), cz = this.center.getZ(), ex = this.entranceX();
        for (int dx = -26; dx <= R_M + 4; dx++) {
            for (int dz = -6; dz <= R_M + 4; dz++) {
                if (!box.isInside(pos.set(cx + dx, cy, cz + dz)) && !(cx + dx >= box.minX() && cx + dx <= box.maxX() && cz + dz >= box.minZ() && cz + dz <= box.maxZ())) continue;
                double best = 99, h = 0;
                for (int i = 0; i + 1 < t.length; i++) {
                    double[] q = seg(dx, dz, t[i], t[i + 1]);
                    if (q[0] < best) {
                        best = q[0];
                        h = q[1];
                    }
                }
                // 굴 입구 앞마당
                boolean yard = dx >= ex - 1 && dx <= ex + 6 && Math.abs(dz) <= 4;
                if (best > PATH_R && !yard) continue;
                int y = yard ? ENTRY_Y - 2 : Math.min((int) Math.floor(h), ENTRY_Y - 2);
                for (int k = 1; k <= (yard ? 7 : PATH_CLEAR); k++) level.setBlock(pos.set(cx + dx, cy + y + k, cz + dz), air, 2);
                double n = this.noise(dx, dz, 41);
                BlockState floor = best > 1.7 && !yard ? (n < 0.5 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE).defaultBlockState()
                        : (n < 0.7 ? Blocks.STONE_BRICKS : n < 0.88 ? Blocks.MOSSY_STONE_BRICKS : Blocks.CRACKED_STONE_BRICKS).defaultBlockState();
                level.setBlock(pos.set(cx + dx, cy + y, cz + dz), floor, 2);
                for (int k = 1; k <= 24; k++) {   // 허공에 뜬 길 밑을 받친다
                    BlockState under = level.getBlockState(pos.set(cx + dx, cy + y - k, cz + dz));
                    if (!under.isAir() && !under.liquid() && !under.canBeReplaced()) break;
                    level.setBlock(pos, Blocks.COBBLESTONE.defaultBlockState(), 2);
                }
            }
        }
        // 굽이마다 석등 (바깥쪽 가장자리)
        for (int i = 1; i + 1 < t.length; i++) {
            double r = Math.hypot(t[i][0], t[i][2]), k = (r + 2.0) / r;
            int lx = (int) Math.round(t[i][0] * k), lz = (int) Math.round(t[i][2] * k);
            double[] q = seg(lx, lz, t[i - 1], t[i]), q2 = seg(lx, lz, t[i], t[i + 1]);
            int y = Math.min((int) Math.floor(q[0] < q2[0] ? q[1] : q2[1]), ENTRY_Y - 2);
            this.put(level, box, lx, y, lz, Blocks.STONE_BRICKS.defaultBlockState());
            this.put(level, box, lx, y + 1, lz, Blocks.STONE_BRICK_WALL.defaultBlockState());
            this.put(level, box, lx, y + 2, lz, Blocks.LANTERN.defaultBlockState());
        }
        // 산자락 문: 산길이 시작하는 남쪽 끝 / 굴 입구 문: 동쪽 비탈
        this.gate(level, box, (int) Math.round(t[0][0]) + 2, 1, (int) Math.round(t[0][2]));
        this.gate(level, box, ex + 5, ENTRY_Y - 2, 0);
    }

    /** 홍살문: 동서로 지나가는 붉은 두 기둥과 살, 양옆에 연기가 높이 오르는 모닥불. y = 바닥 블록 높이. */
    private void gate(WorldGenLevel level, BoundingBox box, int x, int y, int z) {
        BlockState post = Blocks.STRIPPED_MANGROVE_LOG.defaultBlockState();
        BlockState beam = post.setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, Direction.Axis.Z);
        for (int s = -1; s <= 1; s += 2) {
            for (int k = -6; k <= 0; k++) this.put(level, box, x, y + k, z + 4 * s, Blocks.STONE_BRICKS.defaultBlockState());
            for (int k = 1; k <= 8; k++) this.put(level, box, x, y + k, z + 4 * s, post);
            this.put(level, box, x + 1, y + 5, z + 4 * s, Blocks.STRIPPED_MANGROVE_WOOD.defaultBlockState());
            this.put(level, box, x + 1, y + 4, z + 4 * s, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
            // 모닥불: 짚단 위라 연기가 24칸 높이까지 오른다
            for (int k = -6; k <= 0; k++) this.put(level, box, x, y + k, z + 6 * s, Blocks.STONE_BRICKS.defaultBlockState());
            this.put(level, box, x, y + 1, z + 6 * s, Blocks.HAY_BLOCK.defaultBlockState());
            this.put(level, box, x, y + 2, z + 6 * s, Blocks.CAMPFIRE.defaultBlockState().setValue(net.minecraft.world.level.block.CampfireBlock.SIGNAL_FIRE, true));
            for (int k = 3; k <= 6; k++) this.put(level, box, x, y + k, z + 6 * s, Blocks.AIR.defaultBlockState());
        }
        for (int d = -5; d <= 5; d++) {
            this.put(level, box, x, y + 7, z + d, beam);
            this.put(level, box, x, y + 9, z + d, beam);
            if (Math.abs(d) != 4) this.put(level, box, x, y + 8, z + d, d % 2 == 0 ? Blocks.MANGROVE_FENCE.defaultBlockState() : Blocks.AIR.defaultBlockState());
            if (d % 2 == 0) this.put(level, box, x, y + 10, z + d, Blocks.MANGROVE_FENCE.defaultBlockState());
        }
    }

    /** 이미 생긴 신전에 길 안내를 세운다. 산길이 놓인 청크가 모두 불려 있을 때만. 끝났으면(또는 이미 있으면) true. */
    boolean refit(net.minecraft.server.level.ServerLevel level) {
        BlockPos mark = this.center.offset(this.entranceX() + 5, ENTRY_Y - 2 + 9, 0);
        for (int x = this.center.getX() - 32; x <= this.center.getX() + R_M + 16; x += 16) {
            for (int z = this.center.getZ() - 16; z <= this.center.getZ() + R_M + 16; z += 16) {
                if (!level.hasChunkAt(new BlockPos(x, 0, z))) return false;
            }
        }
        if (level.getBlockState(mark).is(Blocks.STRIPPED_MANGROVE_LOG)) return true;
        BoundingBox b = this.getBoundingBox();
        this.guide(level, new BoundingBox(b.minX(), level.getMinY(), b.minZ(), b.maxX() + 4, level.getMaxY(), b.maxZ() + 4));
        return true;
    }

    long centerKey() {
        return this.center.asLong();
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
            if (base < 2 || base > 24 || Math.hypot(tx, tz) > R_M - 5) continue;
            if (this.noise(tx, tz, 12) >= 0.75) continue;   // 흙 위에만
            boolean onTrail = false;   // 산길 위엔 나무를 두지 않는다
            double[][] tr = this.trail();
            for (int i = 0; i + 1 < tr.length && !onTrail; i++) onTrail = seg(tx, tz, tr[i], tr[i + 1])[0] < 4.5;
            if (onTrail) continue;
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
