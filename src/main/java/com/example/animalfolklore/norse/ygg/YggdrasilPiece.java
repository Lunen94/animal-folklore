package com.example.animalfolklore.norse.ygg;

import com.example.animalfolklore.midboss.Den;
import com.example.animalfolklore.midboss.MidbossRegistry;
import com.example.animalfolklore.norse.NorseRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * 위그드라실 한 조각. 바닥 F를 기준으로 (앞 = +Z 남쪽):
 * <ul>
 *   <li>동굴: 반지름 58을 비워 둥근 굴을 만들고 바닥을 고른다. 동서남북으로 40블록씩 길을 뚫어 둘레 동굴과 잇는다.</li>
 *   <li>세계수: 밑동 반지름 14(뿌리 펼침) → 12 → 꼭대기 8, 높이 최대 Y 112. 가지 열두 갈래가 천장 아래로 퍼지고 잎이 덮는다.</li>
 *   <li>홀: 줄기 둘레 반지름 46의 고리 벽(높이 26) 안을 반으로 나눈다. 서쪽은 수르트의 무스펠 홀(용암 틈이 갈라진 흑암 바닥),
 *       동쪽은 요르문간드의 독의 바다(용암 호수에 현무암 섬). 남쪽 문에서 줄기까지 복도가 두 홀을 가르고, 복도 양옆 문으로 홀에 들어간다.</li>
 *   <li>제단: 복도 끝 줄기 앞 (0, F+1, 17). 그 앞 바닥(Z 20~24)의 봉인을 열면 아래로 계단이 이어진다.</li>
 *   <li>뿌리 방: 지하 F-12 ~ F-38, 반지름 40의 큰 굴. 세계수 뿌리 열 갈래가 천장에서 바닥으로 뻗고 니드호그가 날아다닌다.</li>
 * </ul>
 */
public class YggdrasilPiece extends StructurePiece {
    public static final int R_CAVE = 58, R_WALL = 46, HALL_H = 26, ALTAR_Z = 17, SEAL_Z0 = 20, SEAL_Z1 = 24;
    public static final int TUNNEL = 40;      // 굴 밖으로 뚫린 네 갈래 길의 길이
    public static final int CH_TOP = -8, CH_FLOOR = -50, CH_R = 54, CH_CY = -31, CH_HALF = 23;   // 니드호그(거북선 세 배)가 날 수 있게 넓힌 뿌리 방
    private final BlockPos c;
    private final int top;                       // 줄기 꼭대기 (절대 Y)
    private List<double[]> roots, branches, blobs;

    public YggdrasilPiece(BlockPos center) {
        super(NorseRegistry.YGG_PIECE.get(), 0, new BoundingBox(center.getX() - R_CAVE - TUNNEL, center.getY() - 56, center.getZ() - R_CAVE - TUNNEL,
                center.getX() + R_CAVE + TUNNEL, 122, center.getZ() + R_CAVE + TUNNEL));
        this.c = center;
        this.top = Math.min(center.getY() + 72, 112);
    }

    public YggdrasilPiece(CompoundTag tag) {
        super(NorseRegistry.YGG_PIECE.get(), tag);
        this.c = new BlockPos(tag.getIntOr("CX", 0), tag.getIntOr("CY", 0), tag.getIntOr("CZ", 0));
        this.top = Math.min(this.c.getY() + 72, 112);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("CX", this.c.getX());
        tag.putInt("CY", this.c.getY());
        tag.putInt("CZ", this.c.getZ());
    }

    // ---------------------------------------------------------------- 잡음
    private static double hash(int x, int y, int z) {
        long h = x * 374761393L + y * 668265263L + z * 2147483647L + 1442695040888963407L;
        h = (h ^ (h >>> 13)) * 1274126177L;
        return ((h ^ (h >>> 16)) & 0xFFFF) / 65535.0;
    }

    private static double noise(double x, double z, double s, int seed) {
        double fx = x / s, fz = z / s;
        int ix = Mth.floor(fx), iz = Mth.floor(fz);
        double tx = fx - ix, tz = fz - iz;
        tx = tx * tx * (3 - 2 * tx);
        tz = tz * tz * (3 - 2 * tz);
        double a = hash(ix, seed, iz), b = hash(ix + 1, seed, iz), cc = hash(ix, seed, iz + 1), d = hash(ix + 1, seed, iz + 1);
        return Mth.lerp(tz, Mth.lerp(tx, a, b), Mth.lerp(tx, cc, d));
    }

    // ---------------------------------------------------------------- 뿌리·가지·잎 (선분 묶음)
    private void plan() {
        if (this.roots != null) return;
        int F = this.c.getY();
        this.roots = new ArrayList<>();
        for (int i = 0; i < 14; i++) {                                  // 큰 뿌리 열넷: 천장을 따라 퍼지다가 벽을 타고 바닥으로, 바닥을 기어 벽까지
            double a0 = i * Math.PI * 2 / 14 + hash(i, 1, 7) * 0.4;
            double px = 0, py = 0, pz = 0;
            for (int k = 0; k <= 30; k++) {
                double t = k / 30.0;
                double a = a0 + 0.3 * Math.sin(t * 5 + i);
                double rr, y;
                if (t < 0.55) {                                         // 천장 아래
                    rr = 5 + 26 * (t / 0.55);
                    y = F + CH_CY + CH_HALF * Math.sqrt(Math.max(0, 1 - (rr / CH_R) * (rr / CH_R))) - 2.5;
                } else if (t < 0.8) {                                   // 벽을 타고 내려감
                    double u = (t - 0.55) / 0.25;
                    rr = 31 + 5 * u;
                    double yTop = F + CH_CY + CH_HALF * Math.sqrt(Math.max(0, 1 - (31.0 / CH_R) * (31.0 / CH_R))) - 2.5;
                    y = yTop + (F + CH_FLOOR + 1.5 - yTop) * u;
                } else {                                                // 바닥을 기어감
                    rr = 36 - 22 * (t - 0.8) / 0.2 * (i % 2 == 0 ? 1 : -0.1);
                    y = F + CH_FLOOR + 1.5;
                }
                double x = Math.cos(a) * rr, z = Math.sin(a) * rr;
                if (k > 0) this.roots.add(new double[]{px, py, pz, x, y, z, Math.max(1.4, 4.2 - 2.6 * t)});
                px = x; py = y; pz = z;
            }
        }
        for (int i = 0; i < 9; i++) {                                   // 천장에서 바닥까지 늘어진 기둥 뿌리 아홉
            double a = hash(i, 2, 5) * Math.PI * 2, rr = 12 + hash(i, 6, 1) * 18;
            double bx = Math.cos(a) * rr, bz = Math.sin(a) * rr;
            double yTop = F + CH_CY + CH_HALF * Math.sqrt(Math.max(0, 1 - (rr / CH_R) * (rr / CH_R)));
            double px = bx, py = yTop, pz = bz;
            for (int k = 1; k <= 10; k++) {
                double t = k / 10.0;
                double x = bx + 2.5 * Math.sin(t * 4 + i), z = bz + 2.5 * Math.cos(t * 3 + i), y = yTop + (F + CH_FLOOR + 1 - yTop) * t;
                this.roots.add(new double[]{px, py, pz, x, y, z, 2.8 - 0.8 * t + (k == 10 ? 1.2 : 0)});
                px = x; py = y; pz = z;
            }
        }
        this.branches = new ArrayList<>();
        this.blobs = new ArrayList<>();
        for (int i = 0; i < 12; i++) {                                  // 우듬지: 가지 열두 갈래, 끝마다 잎 덩이
            double a = i * Math.PI * 2 / 12 + hash(i, 3, 9) * 0.4;
            double y0 = this.top - 12 + (i % 3) * 4, yEnd = Math.min(119, this.top + 4 + hash(i, 4, 2) * 6);
            double rEnd = 40 + hash(i, 5, 1) * 12;
            double px = Math.cos(a) * 4, py = y0, pz = Math.sin(a) * 4;
            for (int k = 1; k <= 12; k++) {
                double t = k / 12.0;
                double rr = 4 + (rEnd - 4) * t;
                double y = y0 + (yEnd - y0) * Math.sin(t * Math.PI / 2);
                double x = Math.cos(a + 0.2 * Math.sin(t * 3 + i)) * rr, z = Math.sin(a + 0.2 * Math.sin(t * 3 + i)) * rr;
                this.branches.add(new double[]{px, py, pz, x, y, z, Math.max(1.0, 3.2 - 2.2 * t)});
                if (k >= 4 && k % 2 == 0) this.blobs.add(new double[]{x, Math.min(116, y), z, 8 + hash(i, k, 3) * 4});
                px = x; py = y; pz = z;
            }
        }
        this.blobs.add(new double[]{0, Math.min(114, this.top + 2), 0, 18});   // 꼭대기 잎 덩이
    }

    private static double segDist(double[] s, double x, double y, double z) {
        double vx = s[3] - s[0], vy = s[4] - s[1], vz = s[5] - s[2];
        double wx = x - s[0], wy = y - s[1], wz = z - s[2];
        double t = Mth.clamp((wx * vx + wy * vy + wz * vz) / (vx * vx + vy * vy + vz * vz + 1e-9), 0, 1);
        double dx = wx - vx * t, dy = wy - vy * t, dz = wz - vz * t;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** 선분 묶음 안이면 0..1 (1 = 가운데), 밖이면 -1. */
    private static double inTube(List<double[]> segs, double x, double y, double z) {
        double best = -1;
        for (double[] s : segs) {
            if (y < Math.min(s[1], s[4]) - s[6] - 1 || y > Math.max(s[1], s[4]) + s[6] + 1) continue;
            double d = segDist(s, x, y, z);
            if (d <= s[6]) best = Math.max(best, 1 - d / s[6]);
        }
        return best;
    }

    // ---------------------------------------------------------------- 짓기
    private void set(WorldGenLevel level, BoundingBox chunk, BlockPos.MutableBlockPos p, BlockState st) {
        if (chunk.isInside(p)) level.setBlock(p, st, Block.UPDATE_CLIENTS);
    }

    private double trunkR(int dy, double ang) {
        int h = this.top - this.c.getY();
        double r = 12 - 4.0 * Math.max(0, dy) / Math.max(1, h) + 2.0 * Math.exp(-(dy - 1) / 3.0);
        return r + 1.1 * (noise(ang * 6, dy * 0.15, 1.0, 77) - 0.5) * 2 + 0.6 * Math.sin(ang * 9 + dy * 0.05);
    }

    private static BlockState leaves(boolean azalea) {
        return (azalea ? Blocks.AZALEA_LEAVES : Blocks.OAK_LEAVES).defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random, BoundingBox chunk, ChunkPos chunkPos, BlockPos pivot) {
        this.plan();
        int F = this.c.getY();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int x0 = Math.max(chunk.minX(), this.boundingBox.minX()), x1 = Math.min(chunk.maxX(), this.boundingBox.maxX());
        int z0 = Math.max(chunk.minZ(), this.boundingBox.minZ()), z1 = Math.min(chunk.maxZ(), this.boundingBox.maxZ());
        for (int wx = x0; wx <= x1; wx++) {
            for (int wz = z0; wz <= z1; wz++) {
                int dx = wx - this.c.getX(), dz = wz - this.c.getZ();
                double r = Math.sqrt(dx * dx + dz * dz), ang = Math.atan2(dz, dx);
                if (r > R_CAVE + 3) {                                                // 네 갈래 길: 굴 밖 동굴과 이어 준다
                    if (Math.min(Math.abs(dx), Math.abs(dz)) > 3) continue;
                    for (int wy = Math.max(chunk.minY(), F); wy <= Math.min(chunk.maxY(), F + 8); wy++) {
                        p.set(wx, wy, wz);
                        BlockState st = wy == F ? (hash(dx, 0, dz) < 0.5 ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.NETHERRACK.defaultBlockState()) : Blocks.AIR.defaultBlockState();
                        if (wy == F + 8 && Math.min(Math.abs(dx), Math.abs(dz)) == 3) continue;   // 둥근 천장
                        this.set(level, chunk, p, st);
                    }
                    continue;
                }
                for (int wy = Math.max(chunk.minY(), F + CH_FLOOR - 4); wy <= Math.min(chunk.maxY(), 121); wy++) {
                    p.set(wx, wy, wz);
                    BlockState st = this.block(dx, wy - F, dz, r, ang, level, p);
                    if (st != null) this.set(level, chunk, p, st);
                }
            }
        }
    }

    /** 한 칸에 놓을 블록 (null = 그대로 둠). dy는 바닥 F 기준. */
    private BlockState block(int dx, int dy, int dz, double r, double ang, WorldGenLevel level, BlockPos p) {
        int F = this.c.getY();
        int wy = F + dy;
        double h = hash(dx, dy, dz);
        // ---------- 땅 밑: 뿌리 방과 그 껍질, 바닥 받침
        if (dy <= 0) {
            if (r <= CH_R + 6 && dy >= CH_FLOOR - 4) {
                double q = (r / CH_R) * (r / CH_R) + Math.pow((dy - CH_CY) / (double) CH_HALF, 2);
                boolean stair = this.stairAt(dx, dy, dz);
                if (stair) return this.stairBlock(dx, dy, dz);
                if (this.stairSpace(dx, dy, dz)) return Blocks.AIR.defaultBlockState();
                if (q < 1 && dy > CH_FLOOR) {                                     // 뿌리 방
                    double root = inTube(this.roots, dx, wy, dz);
                    if (root >= 0) {
                        if (h < 0.015) return Blocks.SHROOMLIGHT.defaultBlockState();
                        return root < 0.3 ? Blocks.MANGROVE_ROOTS.defaultBlockState() : Blocks.DARK_OAK_WOOD.defaultBlockState();
                    }
                    if (this.stairSupport(dx, dy, dz)) return Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
                    double qAbove = (r / CH_R) * (r / CH_R) + Math.pow((dy + 1 - CH_CY) / (double) CH_HALF, 2);
                    if (qAbove >= 1 && dy > CH_CY && h < 0.25) return Blocks.HANGING_ROOTS.defaultBlockState();   // 천장에 늘어진 잔뿌리
                    return Blocks.AIR.defaultBlockState();
                }
                if (q < 1 && dy == CH_FLOOR) return h < 0.06 ? Blocks.BONE_BLOCK.defaultBlockState() : h < 0.3 ? Blocks.ROOTED_DIRT.defaultBlockState() : Blocks.SOUL_SOIL.defaultBlockState();
                if (q < 1.4 || dy > CH_CY) {                                       // 껍질과 바닥 아래 흙
                    if (dy == 0) return this.floor(dx, dz, r, ang, h);
                    if (dy > CH_CY && r < 13 && inTube(this.roots, dx, wy, dz) < 0) return Blocks.DARK_OAK_WOOD.defaultBlockState();  // 뿌리목
                    return h < 0.5 ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.NETHERRACK.defaultBlockState();
                }
                return null;
            }
            if (r <= R_CAVE && dy >= -6) return dy == 0 ? this.floor(dx, dz, r, ang, h) : Blocks.NETHERRACK.defaultBlockState();
            return null;
        }
        // ---------- 땅 위
        // 세계수 줄기
        if (wy <= this.top && r <= this.trunkR(dy, ang)) {
            if (r > this.trunkR(dy, ang) - 2.2 && h < 0.04) return Blocks.MOSS_BLOCK.defaultBlockState();
            return Blocks.DARK_OAK_WOOD.defaultBlockState();
        }
        // 가지와 잎 (꼭대기 근처)
        if (wy >= this.top - 22) {
            if (inTube(this.branches, dx, wy, dz) >= 0) return Blocks.DARK_OAK_WOOD.defaultBlockState();
            for (double[] b : this.blobs) {
                double ex = (dx - b[0]) / b[3], ey = (wy - b[1]) / (b[3] * 0.6), ez = (dz - b[2]) / b[3];
                double d = ex * ex + ey * ey + ez * ez;
                if (d <= 1 - noise(dx + wy, dz - wy, 3.0, 55) * 0.35) {
                    if (h < 0.012) return Blocks.SHROOMLIGHT.defaultBlockState();
                    return leaves(h > 0.8);
                }
            }
        }
        // 홀
        if (dy <= HALL_H + 1 && r < R_WALL + 3) {
            BlockState hall = this.hall(dx, dy, dz, r, ang, h);
            if (hall != null) return hall;
        }
        // 동굴 비우기
        double rc = dy <= 50 ? R_CAVE : R_CAVE - (dy - 50) * 1.2;
        if (r <= rc) return Blocks.AIR.defaultBlockState();
        return null;
    }

    private BlockState floor(int dx, int dz, double r, double ang, double h) {
        boolean corridor = dz > 0 && Math.abs(dx) <= 5;
        if (r >= R_WALL) return h < 0.5 ? Blocks.BLACKSTONE.defaultBlockState() : h < 0.8 ? Blocks.NETHERRACK.defaultBlockState() : Blocks.SOUL_SOIL.defaultBlockState();
        if (Math.abs(dx) <= 2 && dz >= SEAL_Z0 && dz <= SEAL_Z1) return Blocks.REINFORCED_DEEPSLATE.defaultBlockState();   // 봉인
        if (dz == 0 && (dx == -30 || dx == 30))                                 // 홀 보금자리 돌: 서쪽 수르트(7), 동쪽 요르문간드(6)
            return MidbossRegistry.DEN_STONE.get().defaultBlockState().setValue(Den.KIND, dx < 0 ? 7 : 6);
        if (corridor) return Math.abs(dx) == 3 ? Blocks.GILDED_BLACKSTONE.defaultBlockState() : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        if (dx < 0) {                                                           // 무스펠 홀: 용암 틈이 갈라진 흑암
            double cr = 1 - Math.abs(noise(dx, dz, 7.0, 31) - 0.5) / 0.05;
            boolean nearDen = Math.hypot(dx + 30, dz) < 6;
            if (!nearDen && r < R_WALL - 3 && cr > 0.6) return Blocks.LAVA.defaultBlockState();
            if (cr > 0.1) return Blocks.MAGMA_BLOCK.defaultBlockState();
            if (h < 0.012) return Blocks.NETHERRACK.defaultBlockState();
            return h < 0.6 ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        }
        // 독의 바다: 용암 호수와 현무암 섬
        boolean island = noise(dx, dz, 6.0, 41) > 0.62 || Math.hypot(dx - 30, dz) < 7 || dx < 8 || r > R_WALL - 3 || r < 17 || (dz < 0 && dx < 3);
        if (!island) return Blocks.LAVA.defaultBlockState();
        double edge = noise(dx, dz, 6.0, 41);
        if (edge < 0.66 && edge > 0.58 && dx >= 8 && r <= R_WALL - 3) return Blocks.MAGMA_BLOCK.defaultBlockState();
        return h < 0.5 ? Blocks.BASALT.defaultBlockState() : h < 0.8 ? Blocks.SMOOTH_BASALT.defaultBlockState() : Blocks.MOSS_BLOCK.defaultBlockState();
    }

    private BlockState hall(int dx, int dy, int dz, double r, double ang, double h) {
        boolean west = dx < 0;
        // 바깥 고리 벽 + 성가퀴, 남쪽 문
        if (r >= R_WALL && r < R_WALL + 3) {
            if (dz > 0 && Math.abs(dx) <= 3 && dy <= 8) return Blocks.AIR.defaultBlockState();
            if (dy == HALL_H + 1) return ((int) ((ang + Math.PI) * 30) % 2 == 0) ? this.wall(west, h) : null;
            if (dy <= HALL_H) return this.wall(west, h);
        }
        if (r >= R_WALL || r <= this.trunkR(dy, ang)) return null;
        // 북쪽 칸막이 벽
        if (dz < 0 && Math.abs(dx) <= 1 && dy <= HALL_H) return Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        // 복도 벽 (양옆 문)
        if (dz > 0 && Math.abs(dx) >= 4 && Math.abs(dx) <= 5 && dy <= 14) {
            if (dz >= 30 && dz <= 34 && dy <= 7) return Blocks.AIR.defaultBlockState();
            if (dy == 14) return Blocks.GILDED_BLACKSTONE.defaultBlockState();
            return Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        }
        if (dz > 0 && Math.abs(dx) <= 3) {                                      // 복도 안: 제단 단, 등불
            if (dy == 1 && Math.abs(dx) <= 2 && dz >= ALTAR_Z - 1 && dz <= ALTAR_Z + 1) {
                if (dx == 0 && dz == ALTAR_Z) return NorseRegistry.YGG_ALTAR.get().defaultBlockState();
                return Blocks.POLISHED_BLACKSTONE.defaultBlockState();
            }
            if (dy == 2 && Math.abs(dx) == 2 && dz == ALTAR_Z + 1) return Blocks.SOUL_CAMPFIRE.defaultBlockState();
            if (dy == 1 && Math.abs(dx) == 3 && dz > ALTAR_Z + 2 && dz % 6 == 0) return Blocks.SOUL_LANTERN.defaultBlockState();
            return Blocks.AIR.defaultBlockState();
        }
        if (west) {                                                             // 무스펠 홀: 현무암 기둥 여섯, 영원히 타는 불
            for (int i = 0; i < 6; i++) {
                double a = Math.PI / 2 + (i + 0.5) * Math.PI / 6;
                double px = Math.cos(a) * 34, pz = Math.sin(a) * 34;
                if (Math.hypot(dx - px, dz - pz) <= 1.8 && dy <= 10 + i % 3 * 3) return Blocks.POLISHED_BASALT.defaultBlockState();
            }
            if (dy == 1 && h < 0.012 && r < R_WALL - 3) return Blocks.FIRE.defaultBlockState();
        }
        return Blocks.AIR.defaultBlockState();
    }

    private BlockState wall(boolean west, double h) {
        if (west) return h < 0.15 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        return h < 0.15 ? Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState() : Blocks.DEEPSLATE_TILES.defaultBlockState();
    }

    // ---------------------------------------------------------------- 봉인 밑 계단 (북쪽으로 한 칸에 한 단씩 내려가 뿌리 방 바닥까지)
    private static int stepY(int dz) {
        return -1 - (SEAL_Z1 - dz);               // 봉인 남쪽 끝(dz 24)에서 -1, 한 칸 북쪽마다 한 단 아래
    }

    private boolean stairAt(int dx, int dy, int dz) {
        if (Math.abs(dx) > 2) return false;
        int y = stepY(dz);
        return y >= CH_FLOOR && y <= -1 && dy == y;
    }

    private boolean stairSpace(int dx, int dy, int dz) {
        if (Math.abs(dx) > 2) return false;
        int y = stepY(dz);
        if (y < CH_FLOOR || y > -1) return false;
        return dy > y && dy <= y + 4 && dy < 0;
    }

    private boolean stairSupport(int dx, int dy, int dz) {
        if (Math.abs(dx) > 2) return false;
        int y = stepY(dz);
        return y >= CH_FLOOR && y <= -1 && dy < y;
    }

    private BlockState stairBlock(int dx, int dy, int dz) {
        if (Math.abs(dx) == 2) return Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        return Blocks.POLISHED_BLACKSTONE_STAIRS.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING, net.minecraft.core.Direction.SOUTH);
    }

    /** 홀 보금자리 돌 (수르트 서쪽, 요르문간드 동쪽) — 바닥 블록 자리에. */
    public static BlockPos surtrDen(BlockPos center) { return center.offset(-30, 0, 0); }
    public static BlockPos jormDen(BlockPos center) { return center.offset(30, 0, 0); }
}
