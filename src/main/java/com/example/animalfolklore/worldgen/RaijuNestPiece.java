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
 * 라이주의 뇌신 신사 (사방신 신전 밖 라이주 전용 자리): 들판의 신사.
 * 남쪽 큰 붉은 문(가미나리몬: 가운데 거대한 붉은 등롱, 좌우 칸에 뇌신·풍신 석상) → 돌길 → 둥근 난간을 두른 소용돌이 연못,
 * 그 가운데 구리 테 북 모양 돌단(둥지 돌) → 북쪽 돌다리 → 돌 기단 위의 본전. 하늘에는 검은 먹구름이 걸려 있다.
 * 2026-12-30: 연못이 싸울 땅을 다 차지해 신사 밖으로 밀려나던 것을 고쳤다. 마당 51×70 (다른 중간보스 자리와 같은 폭 50칸쯤), 가운데는 평평한 소용돌이 문양 돌바닥, 둘레는 담장.
 * 예전 크기로 이미 만들어지기 시작한 신사(big = false)는 예전 모양 그대로 이어 짓는다.
 * 둥지 돌({@link com.example.animalfolklore.block.MidbossNestBlock}, 종류 2)이 라이주를 부른다.
 */
public class RaijuNestPiece extends StructurePiece {
    static final int HALF = 24, DRUM_R = 5, POOL_R = 9, LO = -6, HI = 30;
    static final int GATE_Z0 = 17, GATE_Z1 = 20, SHRINE_Z0 = -25, SHRINE_Z1 = -14;

    /** 넓은 마당: 폭 ±BX, 북 BZ0 ~ 남 BZ1. 문은 예전보다 GATE_SHIFT 남쪽, 본전은 HALL_SHIFT 북쪽. */
    static final int BX = 25, BZ0 = -38, BZ1 = 31, GATE_SHIFT = 9, HALL_SHIFT = 11, BLO = -10, STEPS = 7;
    /** 피뢰침 돌기둥 (±x, ±z). ArenaDevices 의 SHRINE 배치와 같아야 한다. */
    static final int ROD_X = 15, ROD_Z = 12;

    private final BlockPos center;   // 둥지 돌 아래 땅 높이
    private final boolean big;

    public RaijuNestPiece(BlockPos center) {
        super(ModStructures.RAIJU_NEST_PIECE.get(), 0, new BoundingBox(
                center.getX() - BX - 4, center.getY() + BLO, center.getZ() + BZ0 - 1,
                center.getX() + BX + 4, center.getY() + HI, center.getZ() + BZ1 + STEPS));
        this.center = center;
        this.big = true;
    }

    public RaijuNestPiece(CompoundTag tag) {
        super(ModStructures.RAIJU_NEST_PIECE.get(), tag);
        this.center = new BlockPos(tag.getIntOr("CX", 0), tag.getIntOr("CY", 0), tag.getIntOr("CZ", 0));
        this.big = tag.getBooleanOr("Big", false);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("CX", this.center.getX());
        tag.putInt("CY", this.center.getY());
        tag.putInt("CZ", this.center.getZ());
        tag.putBoolean("Big", this.big);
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
                for (int dy = this.big ? BLO : LO; dy <= HI; dy++) {
                    BlockState s = this.big ? this.bigAt(dx, dy, dz) : this.blockAt(dx, dy, dz);
                    if (this.big && dz > BZ1) s = this.steps(level, pos.set(x, cy + dy, z), Math.abs(dx), dy, dz - BZ1);
                    if (s != null) level.setBlock(pos.set(x, cy + dy, z), s, 2);
                }
            }
        }
    }

    /** 문 앞이 마당보다 낮으면 돌계단으로 내려간다. 이미 땅이 있는 칸은 그대로 둔다. */
    private @Nullable BlockState steps(WorldGenLevel level, BlockPos p, int ax, int dy, int out) {
        if (ax > 3) return null;
        if (dy >= 1) return dy <= 5 ? AIR : null;
        if (dy > 1 - out) return null;
        BlockState now = level.getBlockState(p);
        if (!now.isAir() && !now.canBeReplaced() && now.getFluidState().isEmpty()) return null;
        return dy == 1 - out ? stair(Direction.NORTH) : Blocks.STONE_BRICKS.defaultBlockState();
    }

    private static BlockState stair(Direction d) {
        return Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, d);
    }

    private static final BlockState RED = Blocks.RED_CONCRETE.defaultBlockState();
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    /** 먹구름 두께 (0 이하면 없음). */
    static double cloud(int dx, int dz, int reach) {
        double r = Math.sqrt(dx * dx + dz * dz);
        if (r > reach) return 0;
        double n = Math.sin(dx * 0.31 + dz * 0.17) + Math.sin(dz * 0.29 - dx * 0.13) + Math.sin((dx + dz) * 0.21 + 1.3) * 0.8;
        return (n - 0.3) * 1.6 - Math.max(0, r - reach + 5) * 0.5;
    }

    /** 나무 자리: x, z, 종류(0 벚나무, 1 소나무). */
    private static final int[][] TREES = {{-11, 13, 0}, {12, -3, 0}, {-11, -9, 1}, {11, 14, 1}, {-12, 1, 0}, {12, -18, 0}, {-12, -20, 1}};
    private static final int[][] ROCKS = {{-6, 14, 1}, {7, 12, 0}, {-12, -6, 0}, {12, 3, 1}};

    /** 섬 위의 작은 벚나무 (줄기 h칸). */
    private static @Nullable BlockState isleTree(int ox, int dy, int oz, int h) {
        if (ox == 0 && oz == 0 && dy >= 1 && dy <= h) return Blocks.CHERRY_LOG.defaultBlockState();
        double rad = h >= 3 ? 2.3 : 1.5;
        double d = Math.sqrt(ox * ox + oz * oz + (dy - h - 1) * (dy - h - 1) * 2.0);
        if (d <= rad && dy >= h) return Blocks.CHERRY_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);
        return null;
    }

    private @Nullable BlockState trees(int[][] where, int dx, int dy, int dz) {
        for (int[] t : where) {
            int ox = dx - t[0], oz = dz - t[1];
            if (Math.abs(ox) > 3 || Math.abs(oz) > 3) continue;
            boolean cherry = t[2] == 0;
            int trunk = cherry ? 4 : 5;
            if (ox == 0 && oz == 0 && dy >= 1 && dy <= trunk) return cherry ? Blocks.CHERRY_LOG.defaultBlockState() : Blocks.SPRUCE_LOG.defaultBlockState();
            int cy = trunk + 1;
            double d = Math.sqrt(ox * ox + oz * oz + (dy - cy) * (dy - cy) * (cherry ? 2.2 : 3.0));
            if (d <= 3.0 && dy >= trunk - 1 && ((ox * 5 + oz * 3 + dy) & 7) != 0) {
                return (cherry ? Blocks.CHERRY_LEAVES : Blocks.SPRUCE_LEAVES).defaultBlockState()
                        .setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);
            }
        }
        return null;
    }

    /** 넓은 신사의 나무와 바위: 싸울 자리를 비우고 담장 가까이에만 둔다. */
    private static final int[][] BIG_TREES = {{-21, 26, 0}, {20, 25, 1}, {21, 13, 0}, {-21, 14, 1}, {-21, -12, 0}, {21, -13, 1}, {-20, -24, 1}, {20, -23, 0}, {-15, -33, 0}, {15, -33, 1}, {-14, 28, 1}};
    private static final int[][] BIG_ROCKS = {{-17, 24, 1}, {15, 28, 0}, {-23, 8, 0}, {22, 7, 1}, {23, -18, 0}, {-20, -30, 1}};

    /** 2026-12-30 넓은 신사. */
    private @Nullable BlockState bigAt(int dx, int dy, int dz) {
        int ax = Math.abs(dx), adz = Math.abs(dz);
        double r = Math.sqrt(dx * dx + dz * dz);
        if (dy >= 20) {   // 먹구름
            double t = cloud(dx, dz, 30);
            if (t <= 0) return null;
            int lo = 24 - (int) Math.round(t), hi = 24 + (int) Math.round(t * 0.6);
            if (dy < lo || dy > hi) return null;
            return dy == lo ? Blocks.GRAY_WOOL.defaultBlockState() : Blocks.BLACK_WOOL.defaultBlockState();
        }
        if (ax > BX || dz < BZ0 || dz > BZ1) return null;
        boolean rim = ax == BX || dz == BZ0 || dz == BZ1;
        if (dy < -4) return rim ? ((dx * 3 + dz * 7 + dy) & 3) == 0 ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.MOSSY_STONE_BRICKS.defaultBlockState() : null;
        // 동서 물가의 작은 연못 (담장 곁)
        double px = ax - 20.5, pz = dz;
        double pr = Math.sqrt(px * px + pz * pz * 0.5);
        if (dy <= 0 && pr <= 3.2) {
            if (pr > 2.4) return dy == 0 ? Blocks.POLISHED_ANDESITE.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState();
            return dy >= -1 ? Blocks.WATER.defaultBlockState() : Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState();
        }
        if (dy < 0) return rim ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.DIRT.defaultBlockState();
        boolean path = ax <= 2 && (dz > 0 ? dz < GATE_Z0 + GATE_SHIFT : dz > SHRINE_Z1 - HALL_SHIFT);
        if (dy == 0) {
            if (rim) return Blocks.STONE_BRICKS.defaultBlockState();
            if (r <= 9.5) {   // 소용돌이 문양 돌바닥
                double a = Math.atan2(dz, dx);
                int band = Math.floorMod((int) Math.floor(a * 2 / Math.PI + r * 0.5), 4);
                return band == 0 ? Blocks.WHITE_CONCRETE.defaultBlockState() : band == 2 ? Blocks.CYAN_TERRACOTTA.defaultBlockState() : Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState();
            }
            if (r <= 10.5) return Blocks.WAXED_CUT_COPPER.defaultBlockState();
            if (r <= 12.5) return Blocks.POLISHED_ANDESITE.defaultBlockState();
            if (path || ax <= 7 && dz >= GATE_Z0 + GATE_SHIFT && dz <= GATE_Z1 + GATE_SHIFT) return ((dx * 5 + dz * 3) & 7) == 0 ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState();
            if (Math.abs(ax - ROD_X) <= 2 && Math.abs(adz - ROD_Z) <= 2) return Blocks.STONE_BRICKS.defaultBlockState();
            return Blocks.GRASS_BLOCK.defaultBlockState();
        }
        if (dx == 0 && dz == 0 && dy == 1) return ModBlocks.MIDBOSS_NEST.get().defaultBlockState().setValue(com.example.animalfolklore.block.MidbossNestBlock.KIND, 2);
        int gz = dz - GATE_SHIFT, hz = dz + HALL_SHIFT;
        if (ax <= 9 && gz >= GATE_Z0 - 2 && gz <= GATE_Z1 + 2) {
            BlockState g = this.gate(ax, dx, dy, gz);
            if (g != null) return g;
        }
        if (ax <= 9 && hz >= SHRINE_Z0 - 2 && hz <= SHRINE_Z1 + 2) {
            BlockState h = this.hall(ax, dx, dy, hz);
            if (h != null) return h;
        }
        if (rim && !(dz == BZ1 && ax <= 9) && dy <= 4) {   // 담장: 돌 아래단, 붉은 기둥, 기와
            boolean post = (dz == BZ0 || dz == BZ1 ? ax : adz) % 6 == 0 || ax == BX && (dz == BZ0 || dz == BZ1) || dz == BZ1 && ax == 10;
            if (dy == 4) return Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState();
            if (dy == 1) return Blocks.STONE_BRICKS.defaultBlockState();
            return post ? RED : Blocks.WHITE_TERRACOTTA.defaultBlockState();
        }
        BlockState tree = this.trees(BIG_TREES, dx, dy, dz);
        if (tree != null) return tree;
        for (int[] b : BIG_ROCKS) {
            if (dx == b[0] && dz == b[1] && dy == 1) return Blocks.MOSSY_COBBLESTONE.defaultBlockState();
            if (dx == b[0] + 1 && dz == b[1] && dy == 1) return Blocks.COBBLESTONE.defaultBlockState();
            if (dx == b[0] && dz == b[1] && dy == 2 && b[2] == 1) return Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        }
        // 돌길 옆 석등
        if (ax == 4 && (dz == 15 || dz == 21 || dz == -15 || dz == -21) && dy <= 2) return dy == 1 ? Blocks.STONE_BRICK_WALL.defaultBlockState() : Blocks.LANTERN.defaultBlockState();
        // 피뢰침 돌기둥
        if (ax == ROD_X && adz == ROD_Z) {
            if (dy <= 6) return Blocks.POLISHED_DEEPSLATE_WALL.defaultBlockState();
            if (dy == 7) return Blocks.LIGHTNING_ROD.defaultBlockState();
        }
        return AIR;
    }

    private @Nullable BlockState blockAt(int dx, int dy, int dz) {
        int ax = Math.abs(dx);
        double r = Math.sqrt(dx * dx + dz * dz);
        // 하늘의 먹구름
        if (dy >= 20) {
            double t = cloud(dx, dz, 22);
            if (t <= 0) return null;
            int lo = 24 - (int) Math.round(t), hi = 24 + (int) Math.round(t * 0.6);
            if (dy < lo || dy > hi) return null;
            return dy == lo ? Blocks.GRAY_WOOL.defaultBlockState() : Blocks.BLACK_WOOL.defaultBlockState();
        }
        boolean yard = ax <= 13 && dz >= -27 && dz <= 22;
        if (!yard) return null;

        // ---- 소용돌이 연못과 가운데 이끼 섬 (둥지 돌)
        if (r <= POOL_R + 0.5) {
            if (r <= DRUM_R + 0.5) {
                if (dy < LO + 2) return null;
                if (dy <= -1) return dy >= -2 ? Blocks.DIRT.defaultBlockState() : Blocks.STONE.defaultBlockState();
                if (dy == 0) {
                    if (r >= DRUM_R - 0.5) return ((dx * 3 + dz * 5) & 3) == 0 ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.MOSSY_COBBLESTONE.defaultBlockState();
                    return ((dx * 7 + dz * 3) & 7) == 0 ? Blocks.MOSS_BLOCK.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState();
                }
                if (dx == 0 && dz == 0 && dy == 1) return ModBlocks.MIDBOSS_NEST.get().defaultBlockState().setValue(com.example.animalfolklore.block.MidbossNestBlock.KIND, 2);
                BlockState isle = isleTree(dx - 3, dy, dz + 2, 3);   // 섬 위 벚나무
                if (isle != null) return isle;
                if (dy == 1 && ((dx == -3 && dz == 2) || (dx == -2 && dz == 3))) return Blocks.MOSSY_COBBLESTONE.defaultBlockState();
                if (dy == 1 && r >= DRUM_R - 0.5 && ((dx * 5 + dz * 7) & 7) == 1) return Blocks.SHORT_GRASS.defaultBlockState();
                if (dy <= 19 && Math.abs(dz) <= DRUM_R) return AIR;
            }
            // 작은 섬 (서쪽)
            int sx = dx + 7, sz = dz + 3;
            if (sx * sx + sz * sz <= 2) {
                if (dy <= -1 && dy >= -4) return Blocks.STONE.defaultBlockState();
                if (dy == 0) return Blocks.MOSS_BLOCK.defaultBlockState();
                BlockState isle = isleTree(sx, dy, sz, 2);
                if (isle != null) return isle;
                if (dy >= 1 && dy <= 19) return AIR;
            }
            // 남북 돌다리 (연못 위 한 칸 높이)
            boolean bridge = ax <= 2 && Math.abs(dz) > DRUM_R;
            if (bridge) {
                int adz = Math.abs(dz);
                Direction toDrum = dz > 0 ? Direction.NORTH : Direction.SOUTH;
                if (ax == 2) {
                    if (dy == 1) return Blocks.STONE_BRICKS.defaultBlockState();
                    if (dy == 2) return Blocks.MANGROVE_FENCE.defaultBlockState();
                    if (dy == 0) return Blocks.STONE_BRICKS.defaultBlockState();
                } else {
                    if (adz == DRUM_R + 1) {
                        if (dy == 1) return stair(toDrum.getOpposite());   // 섬으로 내려서는 계단
                        if (dy == 0) return Blocks.STONE_BRICKS.defaultBlockState();
                    } else {
                        if (dy == 1) return Blocks.STONE_BRICK_SLAB.defaultBlockState().setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.TOP);
                        if (dy == 0 && adz == POOL_R) return Blocks.STONE_BRICKS.defaultBlockState();
                    }
                }
                if (dy >= 2 && dy <= 6) return AIR;
            }
            if (r > DRUM_R + 0.5 && !(bridge && dy >= 0)) {
                if (dy == -4) {   // 바닥에 소용돌이 무늬
                    double a = Math.atan2(dz, dx);
                    int band = Math.floorMod((int) Math.floor(a * 2 / Math.PI + r * 0.5), 4);
                    return band == 0 ? Blocks.WHITE_CONCRETE.defaultBlockState() : Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState();
                }
                if (dy == -5) return Blocks.STONE.defaultBlockState();
                if (dy >= -3 && dy <= -1) return Blocks.WATER.defaultBlockState();
                if (dy == 0) return Blocks.WATER.defaultBlockState();
            }
            if (dy >= 0 && dy <= 19) return AIR;
            return null;
        }
        // 연못 둘레 돌 테와 난간
        if (r <= POOL_R + 2.5) {
            if (dy == 0) return Blocks.POLISHED_ANDESITE.defaultBlockState();
            if (dy == -1) return Blocks.STONE_BRICKS.defaultBlockState();
            boolean post = r <= POOL_R + 1.5 && ((ax == 10 && dz == 0) || (ax == 7 && Math.abs(dz) == 7) || (ax == 3 && Math.abs(dz) == 10));
            if (post && dy == 1) return Blocks.STONE_BRICKS.defaultBlockState();
            if (post && dy == 2) return Blocks.LANTERN.defaultBlockState();
            if (dy == 1 && r <= POOL_R + 1.5 && ax > 2) return Blocks.STONE_BRICK_WALL.defaultBlockState();
            if (dy < -1) return dy >= -5 ? Blocks.DIRT.defaultBlockState() : null;
            if (dy <= 19) return AIR;
            return null;
        }

        // ---- 마당 땅 (가장자리는 이끼 낀 돌 축대)
        boolean rim = ax == 13 || dz == -27 || dz == 22;
        if (rim && dy <= 0 && dy >= -5) return ((dx * 3 + dz * 7 + dy) & 3) == 0 ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        if (dy < 0) return dy >= -4 ? Blocks.DIRT.defaultBlockState() : null;
        if (dy == 0) {
            if (ax <= 1 && dz > POOL_R && dz < GATE_Z0) return Blocks.STONE_BRICKS.defaultBlockState();   // 남쪽 돌길
            if (ax <= 1 && dz < -POOL_R && dz > SHRINE_Z1) return Blocks.STONE_BRICKS.defaultBlockState();
            if (ax <= 7 && dz >= GATE_Z0 && dz <= GATE_Z1) return Blocks.STONE_BRICKS.defaultBlockState();
            return Blocks.GRASS_BLOCK.defaultBlockState();
        }

        // ---- 가미나리몬
        if (ax <= 9 && dz >= GATE_Z0 - 2 && dz <= GATE_Z1 + 2) {
            BlockState g = this.gate(ax, dx, dy, dz);
            if (g != null) return g;
        }
        // ---- 본전
        if (ax <= 9 && dz >= SHRINE_Z0 - 2 && dz <= SHRINE_Z1 + 2) {
            BlockState h = this.hall(ax, dx, dy, dz);
            if (h != null) return h;
        }
        // 벚나무와 소나무, 바위
        BlockState tree = this.trees(TREES, dx, dy, dz);
        if (tree != null) return tree;
        for (int[] b : ROCKS) {
            if (dx == b[0] && dz == b[1] && dy == 1) return Blocks.MOSSY_COBBLESTONE.defaultBlockState();
            if (dx == b[0] + 1 && dz == b[1] && dy == 1) return Blocks.COBBLESTONE.defaultBlockState();
            if (dx == b[0] && dz == b[1] && dy == 2 && b[2] == 1) return Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        }
        // 문 앞 석등 (둥근 돌 등롱)
        if (ax == 9 && dz == GATE_Z1 + 1) {
            if (dy == 1) return Blocks.STONE_BRICKS.defaultBlockState();
            if (dy == 2) return Blocks.STONE_BRICK_WALL.defaultBlockState();
            if (dy == 3) return Blocks.LANTERN.defaultBlockState();
            if (dy == 4) return Blocks.STONE_BRICK_SLAB.defaultBlockState();
        }
        // 돌길 옆 석등
        if (ax == 3 && (dz == 12 || dz == 15 || dz == -11) && dy >= 1 && dy <= 2) return dy == 1 ? Blocks.STONE_BRICK_WALL.defaultBlockState() : Blocks.LANTERN.defaultBlockState();
        // 피뢰침 돌기둥
        if (ax == 11 && (dz == -8 || dz == 8)) {
            if (dy >= 1 && dy <= 6) return Blocks.POLISHED_DEEPSLATE_WALL.defaultBlockState();
            if (dy == 7) return Blocks.LIGHTNING_ROD.defaultBlockState();
        }
        if (dy <= 19) return AIR;   // 먹구름 아래까지 나무를 걷어 낸다
        return null;
    }

    /** 큰 붉은 문: 가운데 통로(폭 3) 위로 거대한 붉은 등롱, 좌우 칸에 철창 너머 석상. */
    private @Nullable BlockState gate(int ax, int dx, int dy, int dz) {
        boolean in = ax <= 7 && dz >= GATE_Z0 && dz <= GATE_Z1;
        // 지붕 (처마가 넓게 나온 세 단)
        if (dy == 10 && ax == 9 && (dz == GATE_Z0 - 2 || dz == GATE_Z1 + 2)) return Blocks.GOLD_BLOCK.defaultBlockState();
        if (dy == 9 && ax <= 9 && dz >= GATE_Z0 - 2 && dz <= GATE_Z1 + 2)
            return ax == 9 || dz == GATE_Z0 - 2 || dz == GATE_Z1 + 2 ? Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState() : Blocks.DEEPSLATE_TILES.defaultBlockState();
        if (dy == 10 && ax <= 8 && dz >= GATE_Z0 - 1 && dz <= GATE_Z1 + 1) return Blocks.DEEPSLATE_TILES.defaultBlockState();
        if (dy == 11 && ax <= 6 && dz >= GATE_Z0 && dz <= GATE_Z1) return Blocks.DEEPSLATE_TILES.defaultBlockState();
        if (dy == 12 && ax <= 5 && dz >= GATE_Z0 + 1 && dz <= GATE_Z1 - 1) return ax == 5 ? Blocks.GOLD_BLOCK.defaultBlockState() : Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState();
        if (!in) return null;
        boolean edgeZ = dz == GATE_Z0 || dz == GATE_Z1;
        // 붉은 기둥
        if ((ax == 2 || ax == 7) && edgeZ && dy >= 1 && dy <= 8) return RED;
        // 들보
        if (dy == 7 && (edgeZ || ax == 7)) return Blocks.RED_NETHER_BRICKS.defaultBlockState();
        if (dy == 8) return dx == 0 && dz == GATE_Z1 ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.RED_NETHER_BRICKS.defaultBlockState();
        // 가운데 통로와 거대한 등롱
        if (ax <= 1) {
            if (dz == GATE_Z0 + 1 || dz == GATE_Z0 + 2) {
                if (dy == 4) return Blocks.POLISHED_BLACKSTONE.defaultBlockState();
                if (dy == 5 || dy == 6) return dy == 5 && dx == 0 ? Blocks.BLACK_WOOL.defaultBlockState() : Blocks.RED_WOOL.defaultBlockState();
                if (dy == 7) return Blocks.POLISHED_BLACKSTONE.defaultBlockState();
            }
            return dy <= 7 ? AIR : null;
        }
        // 좌우 칸: 뒤 벽 + 앞 철창 + 석상 (동쪽 뇌신은 붉게, 서쪽 풍신은 푸르게)
        if (ax >= 3 && ax <= 6) {
            if (dy <= 6) {
                if (dz == GATE_Z0) return Blocks.SPRUCE_PLANKS.defaultBlockState();
                if (dz == GATE_Z1) return dy <= 5 ? Blocks.IRON_BARS.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState();
                if ((ax == 4 || ax == 5) && dz == GATE_Z0 + 1) {
                    if (dy <= 2) return dx > 0 ? Blocks.RED_CONCRETE.defaultBlockState() : Blocks.GREEN_CONCRETE.defaultBlockState();
                    if (dy == 3 && ax == 4) return dx > 0 ? Blocks.RED_TERRACOTTA.defaultBlockState() : Blocks.GREEN_TERRACOTTA.defaultBlockState();
                    if (dy == 3 && ax == 5) return dx > 0 ? Blocks.YELLOW_WOOL.defaultBlockState() : Blocks.WHITE_WOOL.defaultBlockState();   // 뇌신의 북 / 풍신의 바람주머니
                }
                return AIR;
            }
        }
        return null;
    }

    /** 본전: 2단 돌 기단, 붉은 기둥, 앞이 트인 마루와 금줄, 처마 넓은 기와지붕. */
    private @Nullable BlockState hall(int ax, int dx, int dy, int dz) {
        int z0 = SHRINE_Z0, z1 = SHRINE_Z1;
        // 지붕
        if (dy == 9 && ax == 9 && (dz == z0 - 2 || dz == z1 + 2)) return Blocks.GOLD_BLOCK.defaultBlockState();
        if (dy == 8 && ax <= 9 && dz >= z0 - 2 && dz <= z1 + 2)
            return ax == 9 || dz == z0 - 2 || dz == z1 + 2 ? Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState() : Blocks.DEEPSLATE_TILES.defaultBlockState();
        if (dy == 9 && ax <= 8 && dz >= z0 - 1 && dz <= z1 + 1) return Blocks.DEEPSLATE_TILES.defaultBlockState();
        if (dy == 10 && ax <= 6 && dz >= z0 + 1 && dz <= z1 - 1) return Blocks.DEEPSLATE_TILES.defaultBlockState();
        if (dy == 11 && ax <= 5 && dz >= z0 + 3 && dz <= z1 - 3) return Blocks.DEEPSLATE_TILES.defaultBlockState();
        if (dy == 12 && ax <= 5 && dz >= z0 + 5 && dz <= z1 - 5) return ax == 5 ? Blocks.GOLD_BLOCK.defaultBlockState() : Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState();
        if (dy >= 8) return null;
        // 기단 (z1+1 앞에 계단)
        if (ax <= 1 && dz == z1 + 1 && dy == 1) return stair(Direction.NORTH);
        if (ax == 3 && dz == z1 + 1 && dy >= 1 && dy <= 3) return dy == 3 ? Blocks.LANTERN.defaultBlockState() : Blocks.STONE_BRICK_WALL.defaultBlockState();
        if (ax > 7 || dz < z0 || dz > z1) return null;
        if (dy == 1) return Blocks.STONE_BRICKS.defaultBlockState();
        if (dy == 2) return ax == 7 || dz == z0 || dz == z1 ? Blocks.POLISHED_ANDESITE.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState();
        // 기단 가장자리 난간 (앞 가운데는 트임)
        if (dy == 3 && (ax == 7 || dz == z0 || dz == z1)) return dz == z1 && ax <= 1 ? AIR : Blocks.MANGROVE_FENCE.defaultBlockState();
        // 건물: x ±5, z z0+1..z1-2
        int bz0 = z0 + 1, bz1 = z1 - 2;
        if (ax <= 5 && dz >= bz0 && dz <= bz1) {
            boolean post = ax == 5 && (dz == bz0 || dz == bz1 || dz == (bz0 + bz1) / 2);
            if (post || ax == 1 && dz == bz1) return RED;
            boolean wall = ax == 5 || dz == bz0;
            if (dy == 7) return Blocks.RED_NETHER_BRICKS.defaultBlockState();
            if (wall) return dy == 5 && dz == bz0 && ax <= 1 ? Blocks.GOLD_BLOCK.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState();
            if (dz == bz1) {   // 앞쪽: 가운데 트이고 금줄
                if (ax <= 1) return dy == 6 ? Blocks.WHITE_WOOL.defaultBlockState() : AIR;
                return dy >= 5 ? Blocks.SPRUCE_PLANKS.defaultBlockState() : Blocks.SPRUCE_TRAPDOOR.defaultBlockState();
            }
            if (dz == bz0 + 1 && dx == 0 && dy == 3) return Blocks.BELL.defaultBlockState();
            return AIR;
        }
        if (dy == 7 && ax == 6 && (dz == bz0 - 1 || dz == bz1 + 1)) return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        return AIR;
    }
}
