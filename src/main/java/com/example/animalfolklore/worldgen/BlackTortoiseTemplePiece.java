package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.registry.ModBlocks;
import com.example.animalfolklore.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import org.jspecify.annotations.Nullable;

/**
 * 현무의 물 돔 (청크마다 자기 범위만 그린다). 바닷가 얕은 바다에 반쯤 잠긴 거대한 돔.
 * <pre>
 *   바깥 껍데기: 안쪽 반경 RO, 높이 HO. 위쪽 반은 수면 위로 드러난다. 둘레 어딘가 물속에 깨진 틈 하나가 유일한 입구.
 *   고리 회랑: 껍데기와 가운데 방 사이, 바닥에서 RING_H 높이까지 물로 가득. 부채꼴 칸막이 8개가 번갈아 안쪽·바깥쪽에 틈이 나 있고,
 *             입구 옆 칸막이(0번)와 7번은 막혀 있다. 6번 칸 천장 구멍으로 위층 미로에 오른다. 칸마다 물 계열 몹.
 *   위층 미로: 회랑 위, 가운데 방 돔과 껍데기 사이를 5층(층마다 물 5칸 + 바닥 1칸)으로 나눈 물 미로. 층마다 가장 먼 칸의 구멍으로 위층에 오르고,
 *             3층의 우물 칸에서 막힌 우물을 타고 내려가면 회랑 7번 칸(가운데 방 문)이다. 4·5층은 곁가지.
 *   가운데 방: 반경 R, 높이 H 의 돔. 바닥에서 W 높이까지 물이 차 있고 그 위에 잠든 섬(아스피도켈론)이 뜬다.
 *             아스피도켈론을 쓰러뜨리면 물이 빠지고, 방에 들어서면 북쪽 연못에서 현무가 솟아오른다 ({@link com.example.animalfolklore.block.BlackTortoiseAltarBlock}).
 * </pre>
 */
public class BlackTortoiseTemplePiece extends StructurePiece {
    public static final int R = 34;          // 가운데 방 안쪽 반경 (현무 싸움터)
    public static final int H = 30;          // 가운데 방 안쪽 높이
    public static final int WALL = 2;
    public static final int POOL_DZ = -16;   // 북쪽 연못 중심 (바닥 중심 기준)
    public static final int POOL_R = 10;
    public static final int POOL_DEPTH = 12;
    /** 가운데 방 물 높이 (바닥 위). 제단 WATER 한 단 = 2층. */
    public static final int W = 14, WATER_STEPS = W / 2;
    public static final int RO = 56, HO = 44, RING_H = 8;
    /** 수면에서 바닥까지 깊이. */
    public static final int SINK = 20;

    private final BlockPos center;           // 바닥 한가운데 (제단 바로 아래)
    private final int sea;
    private final double rot;                // 입구 방향

    public BlackTortoiseTemplePiece(BlockPos center, int sea) {
        this(center, sea, rotOf(center));
    }

    /** rot: 입구(0번 칸 가운데)가 바라보는 각도에서 22.5도 뺀 값. {@link #bestRot} 로 바다 쪽을 고른다. */
    public BlackTortoiseTemplePiece(BlockPos center, int sea, double rot) {
        super(ModStructures.BLACK_TORTOISE_TEMPLE_PIECE.get(), 0, new BoundingBox(
                center.getX() - RO - WALL - 16, center.getY() - POOL_DEPTH - 6, center.getZ() - RO - WALL - 16,
                center.getX() + RO + WALL + 16, center.getY() + HO + WALL + 2, center.getZ() + RO + WALL + 16));
        this.center = center;
        this.sea = sea;
        this.rot = rot;
    }

    // ------------------------------------------------------------------ 위층 물 미로

    /** 고리 회랑 위, 가운데 방 돔과 껍데기 사이의 미로 층: 층마다 5칸 높이 물 + 1칸 바닥, 6칸 격자(5칸 넓은 길 + 1칸 벽). 예전 4칸 격자(3칸 길)는 너무 길어 피곤했다. */
    static final int MAZE_Y0 = RING_H + 3, MAZE_STEP = 6, MAZE_LEVELS = 5, MAZE_TOP = MAZE_Y0 + MAZE_STEP * MAZE_LEVELS - 1, P = 6, CELLS = 10;
    private static final int VALID = 1, EAST = 2, SOUTH = 4, HOLE = 8, SHAFT = 16;
    private byte @Nullable [][][] maze;
    private int shaftI, shaftJ;
    private final java.util.List<int[]> mazeMobs = new java.util.ArrayList<>();

    private static int cellOf(int d) {
        return Math.floorDiv(d + 1, P);
    }

    /** 미로를 (구조물마다 같게) 만든다: 회랑 6번 칸 천장 구멍 → 층마다 가장 먼 칸의 구멍으로 위층 → 3층의 우물 칸에서 막힌 우물을 타고 회랑 7번 칸(가운데 방 문)으로. 4·5층은 곁가지. */
    private byte[][][] maze() {
        if (this.maze != null) return this.maze;
        int n = CELLS * 2 + 1;
        byte[][][] m = new byte[MAZE_LEVELS][n][n];
        java.util.Random rng = new java.util.Random(this.center.asLong() ^ 0x7E57B1ACL);
        for (int l = 0; l < MAZE_LEVELS; l++) {
            int a = MAZE_Y0 + l * MAZE_STEP, b = a + MAZE_STEP - 2;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
                int x0 = (i - CELLS) * P - 1, z0 = (j - CELLS) * P - 1;
                boolean ok = true;
                for (int cx = x0; cx <= x0 + P - 1 && ok; cx += P - 1) for (int cz = z0; cz <= z0 + P - 1 && ok; cz += P - 1) for (int dy : new int[]{a, b}) {
                    if (ell(cx, dy, cz, RO, HO) >= 1.0 || ell(cx, dy, cz, R + WALL, H + WALL) < 1.0) { ok = false; break; }
                }
                if (ok) m[l][i][j] = VALID;
            }
        }
        // 회랑 7번 칸 위로 내려가는 막힌 우물 (1·2층은 미로에서 빼고, 3층에선 보통 칸: 거기서 내려간다)
        int[] s = this.nearest(m, 0, this.rot + 7.5 * Math.PI / 4, R + WALL + 4, 2);
        this.shaftI = s[0];
        this.shaftJ = s[1];
        for (int l = 0; l < 2; l++) m[l][s[0]][s[1]] = SHAFT;
        m[2][s[0]][s[1]] |= HOLE;
        int[] entry = this.nearest(m, 0, this.rot + 6.5 * Math.PI / 4, (R + WALL + RO) / 2.0, 0);
        m[0][entry[0]][entry[1]] |= HOLE;
        for (int l = 0; l < MAZE_LEVELS; l++) {
            int[][] dist = this.carve(m[l], entry, rng);
            this.shortcuts(m[l], rng);
            // 위층 구멍: 가장 먼 칸 말고 최대 거리의 절반쯤 되는 칸 (미로를 다 돌지 않아도 되게)
            int max = 0;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) max = Math.max(max, dist[i][j]);
            int[] far = null;
            int best = Integer.MAX_VALUE;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
                if (dist[i][j] < 0 || l + 1 >= MAZE_LEVELS || (m[l + 1][i][j] & VALID) == 0) continue;
                int diff = Math.abs(dist[i][j] - max / 2);
                if (diff < best) { best = diff; far = new int[]{i, j}; }
            }
            for (int k = 0; k < 2; k++) {   // 층마다 물 계열 몹 둘
                int i = rng.nextInt(n), j = rng.nextInt(n);
                if (dist[i][j] >= 0) this.mazeMobs.add(new int[]{l, i, j});
            }
            if (far == null) break;
            m[l + 1][far[0]][far[1]] |= HOLE;
            entry = far;
        }
        this.maze = m;
        return m;
    }

    /** 각도 a, 반경 rr 에 가장 가까운 칸 (levels 개 층 모두에서 미로 칸이어야). */
    private int[] nearest(byte[][][] m, int from, double a, double rr, int levels) {
        int n = CELLS * 2 + 1, bi = CELLS, bj = CELLS;
        double px = Math.cos(a) * rr, pz = Math.sin(a) * rr, best = Double.MAX_VALUE;
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
            boolean ok = true;
            for (int l = from; l <= from + levels; l++) ok &= (m[l][i][j] & VALID) != 0;
            double d = Math.hypot((i - CELLS) * P - px, (j - CELLS) * P - pz);
            if (ok && d < best) { best = d; bi = i; bj = j; }
        }
        return new int[]{bi, bj};
    }

    /** 막다른 길을 줄이는 지름길: 이웃한 두 칸 사이 벽을 4개 중 1개꼴로 더 튼다. */
    private void shortcuts(byte[][] g, java.util.Random rng) {
        int n = g.length;
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
            if ((g[i][j] & VALID) == 0) continue;
            if (i + 1 < n && (g[i + 1][j] & VALID) != 0 && rng.nextInt(4) == 0) g[i][j] |= EAST;
            if (j + 1 < n && (g[i][j + 1] & VALID) != 0 && rng.nextInt(4) == 0) g[i][j] |= SOUTH;
        }
    }

    /** 한 층 미로 파기 (깊이 우선). 반환: 들어온 칸에서의 거리 (-1 = 닿지 않음). */
    private int[][] carve(byte[][] g, int[] start, java.util.Random rng) {
        int n = g.length;
        int[][] dist = new int[n][n];
        for (int[] row : dist) java.util.Arrays.fill(row, -1);
        if ((g[start[0]][start[1]] & VALID) == 0) return dist;
        java.util.ArrayDeque<int[]> stack = new java.util.ArrayDeque<>();
        stack.push(start);
        dist[start[0]][start[1]] = 0;
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!stack.isEmpty()) {
            int[] c = stack.peek();
            java.util.List<int[]> next = new java.util.ArrayList<>();
            for (int[] d : dirs) {
                int i = c[0] + d[0], j = c[1] + d[1];
                if (i >= 0 && j >= 0 && i < n && j < n && (g[i][j] & VALID) != 0 && dist[i][j] < 0) next.add(new int[]{i, j, d[0], d[1]});
            }
            if (next.isEmpty()) { stack.pop(); continue; }
            int[] t = next.get(rng.nextInt(next.size()));
            if (t[2] == 1) g[c[0]][c[1]] |= EAST;
            else if (t[2] == -1) g[t[0]][t[1]] |= EAST;
            else if (t[3] == 1) g[c[0]][c[1]] |= SOUTH;
            else g[t[0]][t[1]] |= SOUTH;
            dist[t[0]][t[1]] = dist[c[0]][c[1]] + 1;
            stack.push(new int[]{t[0], t[1]});
        }
        return dist;
    }

    private int flags(int l, int i, int j) {
        int n = CELLS * 2 + 1;
        return i < 0 || j < 0 || i >= n || j >= n ? 0 : this.maze()[l][i][j];
    }

    /** 위층 미로 블록 (dy ≥ MAZE_Y0). */
    private BlockState mazeBlock(int dx, int dy, int dz) {
        BlockState water = Blocks.WATER.defaultBlockState(), wall = Blocks.PRISMARINE_BRICKS.defaultBlockState();
        if (dy > MAZE_TOP) return Blocks.DARK_PRISMARINE.defaultBlockState();
        int l = (dy - MAZE_Y0) / MAZE_STEP, local = (dy - MAZE_Y0) % MAZE_STEP;
        int ci = cellOf(dx), cj = cellOf(dz), i = ci + CELLS, j = cj + CELLS;
        int ox = dx + 1 - ci * P, oz = dz + 1 - cj * P;
        boolean open = ox < P - 1 && oz < P - 1;
        if (local == MAZE_STEP - 1) {   // 위층 바닥
            if (l + 1 >= MAZE_LEVELS) return Blocks.DARK_PRISMARINE.defaultBlockState();
            int up = this.flags(l + 1, i, j), here = this.flags(l, i, j);
            if (open && ((up & HOLE) != 0 || (here & SHAFT) != 0)) return water;
            if (open && (up & VALID) != 0) {
                int mid = (P - 1) / 2;
                if (ox == mid && oz == mid && this.breather(l + 1, ci, cj)) return Blocks.MAGMA_BLOCK.defaultBlockState();   // 숨 돌릴 거품 기둥
                if (ox == mid && oz == mid && Math.floorMod(ci * 7 + cj * 3, 5) == 0) return Blocks.SEA_LANTERN.defaultBlockState();
            }
            return Blocks.DARK_PRISMARINE.defaultBlockState();
        }
        int f = this.flags(l, i, j);
        if ((f & SHAFT) != 0) return open ? water : wall;
        if ((f & VALID) == 0) return wall;
        if (open) return water;
        if (ox == P - 1 && oz < P - 1) return (f & EAST) != 0 ? water : wall;
        if (oz == P - 1 && ox < P - 1) return (f & SOUTH) != 0 ? water : wall;
        return wall;
    }

    /** 미로 칸 바닥 가운데에 마그마(물속 숨 쉴 거품 기둥)를 둘 칸인가: 대략 세 칸에 하나. */
    private boolean breather(int l, int ci, int cj) {
        return this.noise(ci * 13 + l, cj * 17 - l, 21) < 0.33;
    }

    /** 회랑·가운데 방 바닥의 마그마 무더기 (7칸 격자마다 2x2, 일부 격자만). */
    private boolean magmaPatch(int dx, int dz, double chance) {
        int gx = Math.floorDiv(dx, 7), gz = Math.floorDiv(dz, 7);
        int ox = Math.floorMod(dx, 7), oz = Math.floorMod(dz, 7);
        return ox >= 3 && ox <= 4 && oz >= 3 && oz <= 4 && this.noise(gx, gz, 22) < chance;
    }

    /** 회랑 천장(dy RING_H+1, +2)에 1층으로 오르는 구멍·우물 자리면 true. */
    private boolean ceilingHole(int dx, int dz) {
        int ci = cellOf(dx), cj = cellOf(dz);
        if (dx + 1 - ci * P >= P - 1 || dz + 1 - cj * P >= P - 1) return false;
        int f = this.flags(0, ci + CELLS, cj + CELLS);
        return (f & (HOLE | SHAFT)) != 0;
    }

    /** 돔 둘레 16 방향 중 바다 바닥이 가장 깊은 쪽으로 입구를 낸다 (floorAt: 월드 x, z → 바다 바닥 높이). */
    public static double bestRot(BlockPos center, java.util.function.IntBinaryOperator floorAt) {
        double best = 0;
        int lowest = Integer.MAX_VALUE;
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8;
            int sum = 0;
            for (int rr = RO + 6; rr <= RO + 18; rr += 6) {
                sum += floorAt.applyAsInt(center.getX() + (int) Math.round(Math.cos(a) * rr), center.getZ() + (int) Math.round(Math.sin(a) * rr));
            }
            if (sum < lowest) { lowest = sum; best = a; }
        }
        return best - Math.PI / 8;
    }

    public BlackTortoiseTemplePiece(CompoundTag tag) {
        super(ModStructures.BLACK_TORTOISE_TEMPLE_PIECE.get(), tag);
        this.center = new BlockPos(tag.getIntOr("CX", 0), tag.getIntOr("CY", 0), tag.getIntOr("CZ", 0));
        this.sea = tag.getIntOr("Sea", 63);
        this.rot = tag.getDoubleOr("Rot", rotOf(this.center));
    }

    private static double rotOf(BlockPos c) {
        long h = c.getX() * 341873128712L ^ c.getZ() * 132897987541L;
        h = (h ^ (h >>> 33)) * 0xff51afd7ed558ccdL;
        return ((h >>> 40) & 0xFFFF) / 65535.0 * Math.PI * 2;
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("CX", this.center.getX());
        tag.putInt("CY", this.center.getY());
        tag.putInt("CZ", this.center.getZ());
        tag.putInt("Sea", this.sea);
        tag.putDouble("Rot", this.rot);
    }

    /** 가운데 방 안쪽인가. dy = 바닥 위 높이 (1부터). */
    public static boolean insideDome(int dx, int dy, int dz) {
        return dy >= 1 && ell(dx, dy, dz, R, H) < 1.0;
    }

    private static double ell(int dx, int dy, int dz, int r, int h) {
        return (dx * dx + dz * dz) / (double) (r * r) + (dy * dy) / (double) (h * h);
    }

    private double noise(int x, int z, int salt) {
        long h = (this.center.getX() * 31L + this.center.getZ()) ^ (x * 341873128712L) ^ (z * 132897987541L) ^ (salt * 0x9E3779B97F4A7C15L);
        h = (h ^ (h >>> 33)) * 0xff51afd7ed558ccdL;
        h ^= h >>> 33;
        return (h & 0xFFFF) / 65535.0;
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox box = this.getBoundingBox();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int cx = this.center.getX(), fy = this.center.getY(), cz = this.center.getZ();
        for (int x = Math.max(chunkBox.minX(), box.minX()); x <= Math.min(chunkBox.maxX(), box.maxX()); x++) {
            for (int z = Math.max(chunkBox.minZ(), box.minZ()); z <= Math.min(chunkBox.maxZ(), box.maxZ()); z++) {
                int dx = x - cx, dz = z - cz;
                double r = Math.sqrt(dx * dx + dz * dz);
                if (r > RO + WALL + 16) continue;
                for (int y = box.minY(); y <= box.maxY(); y++) {
                    BlockState state = this.blockAt(dx, y - fy, dz);
                    if (state != null) {
                        pos.set(x, y, z);
                        level.setBlock(pos, state, 2);
                        if (state.is(Blocks.MAGMA_BLOCK)) level.scheduleTick(pos.immutable(), Blocks.MAGMA_BLOCK, 20);   // 위 물에 거품 기둥이 서게
                    }
                }
                double pr = Math.sqrt(dx * dx + (dz - POOL_DZ) * (dz - POOL_DZ));
                this.fillDown(level, pos, x, z, pr <= POOL_R + 1 ? fy - POOL_DEPTH - 2 : fy - 5);
            }
        }
        // 칸마다 물 계열 몹 (안쪽으로 갈수록 강하게): 갓파 → 칼루팔릭 → 누레온나 → 물귀신 → 부니입 → 닌겐 → 우미보즈
        String[] kinds = {"kappa", "qalupalik", "nure_onna", "water_ghost", "bunyip", "ningen", "umibozu"};
        double mid = (R + WALL + RO) / 2.0;
        for (int k = 1; k <= 7; k++) {
            double a = this.rot + (k + 0.5) * Math.PI / 4;
            for (int j = 0; j < (k >= 4 ? 2 : 1); j++) {
                double rr = mid + (j == 0 ? -3 : 4);
                this.spawn(level, chunkBox, kinds[k - 1], (int) Math.round(Math.cos(a) * rr), 3, (int) Math.round(Math.sin(a) * rr));
            }
        }
        String[] mazeKinds = {"nure_onna", "water_ghost", "qalupalik", "bunyip", "water_ghost"};
        this.maze();
        for (int[] mm : this.mazeMobs) {
            this.spawn(level, chunkBox, mazeKinds[mm[0]], (mm[1] - CELLS) * P + 1, MAZE_Y0 + mm[0] * MAZE_STEP + 1, (mm[2] - CELLS) * P + 1);
        }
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

    /** 각도 a 쪽 반직선 (회전 rot 기준) 에서의 앞·옆 거리. */
    private double[] along(int dx, int dz, double a) {
        double c = Math.cos(a), s = Math.sin(a);
        return new double[]{dx * c + dz * s, -dx * s + dz * c};
    }

    /** 이 자리에 놓을 블록 (null = 그대로 둔다). */
    private @Nullable BlockState blockAt(int dx, int dy, int dz) {
        double r = Math.sqrt(dx * dx + dz * dz);
        int seaDy = this.sea - this.center.getY();
        BlockState water = Blocks.WATER.defaultBlockState();

        // ── 제단 ──
        if (dx == 0 && dz == 0 && dy == 1) {
            return ModBlocks.BLACK_TORTOISE_ALTAR.get().defaultBlockState()
                    .setValue(com.example.animalfolklore.block.BlackTortoiseAltarBlock.DOME, true)
                    .setValue(com.example.animalfolklore.block.BlackTortoiseAltarBlock.WATER, WATER_STEPS);
        }
        // ── 북쪽 연못 ──
        double pr = Math.sqrt(dx * dx + (dz - POOL_DZ) * (dz - POOL_DZ));
        if (pr <= POOL_R + 1 && dy <= 0 && dy >= -POOL_DEPTH - 1) {
            if (pr <= POOL_R && dy >= -POOL_DEPTH) return water;
            return dy == 0 ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.DARK_PRISMARINE.defaultBlockState();
        }
        double eo = ell(dx, dy, dz, RO, HO), eoWall = ell(dx, dy, dz, RO + WALL, HO + WALL);
        if (eoWall >= 1.0 && dy >= 0) {   // 껍데기 밖: 깨진 틈 앞을 바다까지 터 둔다 (바닥이 높으면 짧은 물길)
            double[] d = this.along(dx, dz, this.rot + 0.5 * Math.PI / 4);
            if (d[0] > 0 && r <= RO + WALL + 14 && Math.abs(d[1]) <= 2.5 && dy < seaDy) {
                if (dy == 0) return null;
                if (dy <= 8) return water;
                return null;
            }
            return null;
        }
        if (r > RO + WALL + 1.5) return null;
        if (dy < -4) return null;
        if (dy <= -1) return Blocks.PRISMARINE_BRICKS.defaultBlockState();   // 기초
        double ang = Mth.atan2(dz, dx);
        if (dy == 0) {   // 바닥
            if (r > R + WALL && this.magmaPatch(dx, dz, 0.35)) return Blocks.MAGMA_BLOCK.defaultBlockState();   // 회랑 숨 돌릴 곳
            if (r > 8 && r < R - 2 && this.magmaPatch(dx, dz, 0.2) && Math.sqrt(dx * dx + (dz - POOL_DZ) * (dz - POOL_DZ)) > POOL_R + 3)
                return Blocks.MAGMA_BLOCK.defaultBlockState();   // 가운데 방: 아스피도켈론과 물속에서 싸우는 동안 숨 돌릴 곳
            if (r > R + WALL) return this.noise(dx, dz, 3) < 0.08 ? Blocks.SEA_LANTERN.defaultBlockState()
                    : this.noise(dx, dz, 4) < 0.5 ? Blocks.PRISMARINE.defaultBlockState() : Blocks.PRISMARINE_BRICKS.defaultBlockState();
            int ring = (int) Math.floor(r);
            if (ring % 6 == 0) {
                double step = (ang + Math.PI) / (Math.PI / 6.0);
                if ((ring == 12 || ring == 24) && Math.abs(step - Math.round(step)) < 0.08) return Blocks.SEA_LANTERN.defaultBlockState();
                return Blocks.PRISMARINE_BRICKS.defaultBlockState();
            }
            return r < 4.0 ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.DARK_PRISMARINE.defaultBlockState();
        }

        // ── 가운데 방: 물이 W 까지, 그 위는 빈 공간 ──
        if (insideDome(dx, dy, dz)) return dy <= W ? water : Blocks.AIR.defaultBlockState();
        double door = this.rot + 7.5 * Math.PI / 4;   // 7번 칸 가운데
        // ── 가운데 방 벽 ──
        if (ell(dx, dy, dz, R + WALL, H + WALL) < 1.0) {
            double[] d = this.along(dx, dz, door);
            if (d[0] > 0 && Math.abs(d[1]) <= 2 && dy <= 5) return water;   // 회랑에서 들어오는 문
            double seg = (ang + Math.PI) / (Math.PI / 8.0), edge = Math.abs(seg - Math.round(seg));
            if (edge < 0.1 && dy >= 2 && dy <= W + 4) return Blocks.SEA_LANTERN.defaultBlockState();
            if (dy > W + 2 && dy <= W + 8 && (int) Math.floor(seg) % 2 == 0 && edge > 0.18) return Blocks.GLASS.defaultBlockState();   // 물 찬 회랑 위 공간이 비치는 창
            return dy > W + 8 ? Blocks.DARK_PRISMARINE.defaultBlockState() : Blocks.PRISMARINE_BRICKS.defaultBlockState();
        }
        // ── 바깥 껍데기 ──
        if (eo >= 1.0) {
            double entrance = this.rot + 0.5 * Math.PI / 4;   // 0번 칸 가운데
            double[] d = this.along(dx, dz, entrance);
            double jag = this.noise(dx + dy, dz - dy, 9);
            if (d[0] > 0 && dy >= 2 && dy <= 7 + (jag < 0.4 ? 1 : 0) && Math.abs(d[1]) <= 1.5 + (dy >= 3 && dy <= 6 ? 1 : 0) + (jag < 0.3 ? 1 : 0)) return water;   // 깨진 틈
            if (d[0] > 0 && Math.abs(d[1]) <= 5 && dy >= 1 && dy <= 10 && this.noise(dx, dz * 7 + dy, 10) < 0.25)
                return Blocks.CRACKED_STONE_BRICKS.defaultBlockState();   // 틈 둘레 금 간 자국
            if (dy >= seaDy - 1 && dy <= seaDy + 1) {   // 물가 띠: 따개비처럼 붙은 산호
                double n = this.noise(dx, dz, 11);
                boolean wet = dy < seaDy;
                if (n < 0.3) return wet ? Blocks.BRAIN_CORAL_BLOCK.defaultBlockState() : Blocks.DEAD_BRAIN_CORAL_BLOCK.defaultBlockState();
                if (n < 0.5) return wet ? Blocks.TUBE_CORAL_BLOCK.defaultBlockState() : Blocks.DEAD_TUBE_CORAL_BLOCK.defaultBlockState();
            }
            double seg = (ang + Math.PI) / (Math.PI / 12.0), edge = Math.abs(seg - Math.round(seg));
            if (edge < 0.08 && dy > seaDy + 1) return Blocks.DARK_PRISMARINE.defaultBlockState();   // 갈비뼈 같은 줄기
            if (r < 4) return Blocks.SEA_LANTERN.defaultBlockState();   // 꼭대기 등
            if (dy > seaDy + 1 && (dy - seaDy) % 9 == 5) return Blocks.SEA_LANTERN.defaultBlockState();
            double n = this.noise(dx * 3 + dy, dz * 3 - dy, 12);
            if (dy < seaDy) return n < 0.35 ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState() : n < 0.7 ? Blocks.PRISMARINE.defaultBlockState() : Blocks.DARK_PRISMARINE.defaultBlockState();
            return n < 0.55 ? Blocks.PRISMARINE_BRICKS.defaultBlockState() : n < 0.85 ? Blocks.PRISMARINE.defaultBlockState() : Blocks.DARK_PRISMARINE.defaultBlockState();
        }
        // ── 고리 회랑 ──
        if (dy <= RING_H) {
            double a = Mth.positiveModulo(ang - this.rot, Math.PI * 2);
            double inner = R + WALL, outer = RO * Math.sqrt(Math.max(0, 1 - dy * dy / (double) (HO * HO)));
            for (int k = 0; k < 8; k++) {   // 칸막이
                double[] d = this.along(dx, dz, this.rot + k * Math.PI / 4);
                if (d[0] > 0 && d[1] >= -1 && d[1] < 1) {
                    if (k != 0 && k != 7 && dy <= 5) {   // 0번·7번은 막힘: 7번 칸(가운데 방 문)은 위층 미로의 우물로만 닿는다
                        boolean gapIn = k % 2 == 1;
                        if (gapIn ? r < inner + 5 : r > outer - 5) return water;
                    }
                    return k == 0 ? Blocks.DARK_PRISMARINE.defaultBlockState() : Blocks.PRISMARINE_BRICKS.defaultBlockState();
                }
            }
            double n = this.noise(dx, dz, 13);   // 다시마 숲 · 해초
            if (n < 0.05 && this.noise(dx, dz, 14) * 7 + 1 > dy) {
                return this.noise(dx, dz, 14) * 7 + 1 < dy + 1 ? Blocks.KELP.defaultBlockState() : Blocks.KELP_PLANT.defaultBlockState();
            }
            if (dy == 1 && n < 0.15) return Blocks.SEAGRASS.defaultBlockState();
            return water;
        }
        if (dy <= RING_H + 2) {   // 회랑 천장 (1층 미로로 오르는 구멍과 내려오는 우물만 뚫림)
            if (this.ceilingHole(dx, dz)) return water;
            if (dy == RING_H + 2) {
                int ci = cellOf(dx), cj = cellOf(dz), mid = (P - 1) / 2;
                if (dx + 1 - ci * P == mid && dz + 1 - cj * P == mid && (this.flags(0, ci + CELLS, cj + CELLS) & VALID) != 0 && this.breather(0, ci, cj))
                    return Blocks.MAGMA_BLOCK.defaultBlockState();
            }
            return dy == RING_H + 2 ? Blocks.DARK_PRISMARINE.defaultBlockState() : Blocks.PRISMARINE_BRICKS.defaultBlockState();
        }
        return this.mazeBlock(dx, dy, dz);   // 가운데 방 돔과 바깥 껍데기 사이: 층층이 물 미로
    }

    /** 기초 아래 빈 곳(물·모래 등)을 단단한 땅에 닿을 때까지 메운다. */
    private void fillDown(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int fromY) {
        for (int y = fromY; y > fromY - 40 && y > level.getMinY(); y--) {
            pos.set(x, y, z);
            BlockState current = level.getBlockState(pos);
            if (!current.isAir() && !current.liquid() && !current.canBeReplaced()) {
                break;
            }
            level.setBlock(pos, Blocks.PRISMARINE.defaultBlockState(), 2);
        }
    }
}
