package com.example.animalfolklore.imugi;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

/**
 * 이무기의 소 (청크마다 자기 범위만 그린다). 중심 = 땅 높이(dy 0), 북쪽이 -z.
 * <pre>
 *   호수: 타원(동서 반지름 14, 남북 12), 가운데 깊이 10, 가장자리 3. 물낯은 dy -1. 바닥 한가운데 용소의 심장.
 *   절벽: 호수 북쪽 가장자리에서 솟는 바위 절벽 (가운데 높이 24, 옆으로 낮아짐), 꼭대기에 물길.
 *   폭포: 절벽 꼭대기 물길(폭 3)에서 호수로 쏟아진다.
 *   물가: 이끼·풀·자갈 둘레, 이끼 낀 바위, 연잎, 남쪽에 용소비(돌비석 + 등롱), 가문비나무 몇 그루.
 * </pre>
 */
public class ImugiPoolPiece extends StructurePiece {
    static final int RX = 14, RZ = 12, MAX_DEPTH = 10, CLEAR = 18, CLIFF = 24;
    private final BlockPos center;
    /** 돌림: 0 이면 절벽이 북쪽, 1 동쪽, 2 남쪽, 3 서쪽 (높은 땅 쪽에 절벽을 세운다). */
    private final int rot;

    public ImugiPoolPiece(BlockPos center) {
        this(center, 0);
    }

    public ImugiPoolPiece(BlockPos center, int rot) {
        super(ImugiRegistry.IMUGI_POOL_PIECE.get(), 0, new BoundingBox(center.getX() - 34, center.getY() - MAX_DEPTH - 6, center.getZ() - 34,
                center.getX() + 34, center.getY() + CLIFF + 12, center.getZ() + 34));
        this.center = center;
        this.rot = rot & 3;
    }

    /** 땅 좌표(dx, dz) → 소 기준 좌표 (북쪽이 절벽). */
    private int lx(int dx, int dz) {
        return switch (this.rot) { case 1 -> dz; case 2 -> -dx; case 3 -> -dz; default -> dx; };
    }

    private int lz(int dx, int dz) {
        return switch (this.rot) { case 1 -> -dx; case 2 -> -dz; case 3 -> dx; default -> dz; };
    }

    /** 소 기준 좌표 → 땅 좌표. */
    private int wx(int lx, int lz) {
        return switch (this.rot) { case 1 -> -lz; case 2 -> -lx; case 3 -> lz; default -> lx; };
    }

    private int wz(int lx, int lz) {
        return switch (this.rot) { case 1 -> lx; case 2 -> -lz; case 3 -> -lx; default -> lz; };
    }

    public ImugiPoolPiece(CompoundTag tag) {
        super(ImugiRegistry.IMUGI_POOL_PIECE.get(), tag);
        this.center = new BlockPos(tag.getIntOr("CX", 0), tag.getIntOr("CY", 0), tag.getIntOr("CZ", 0));
        this.rot = tag.getIntOr("Rot", 0);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("CX", this.center.getX());
        tag.putInt("CY", this.center.getY());
        tag.putInt("CZ", this.center.getZ());
        tag.putInt("Rot", this.rot);
    }

    /** 0이면 호수 가운데, 1이면 호숫가. */
    static double lake(int dx, int dz) {
        double a = dx / (double) RX, b = dz / (double) RZ;
        return a * a + b * b;
    }

    static int depth(int dx, int dz) {
        double e = lake(dx, dz);
        return e >= 1 ? 0 : 3 + (int) Math.round((MAX_DEPTH - 3) * (1 - e));
    }

    /** 절벽 앞면 (이 z 이하가 바위). */
    static int front(int dx) {
        return -RZ - (dx * dx) / 30;
    }

    static int noise(int x, int z) {
        int h = x * 73428767 ^ z * 912931;
        h = h * 1103515245 + 12345;
        return (h >>> 16) & 0xFF;
    }

    /** 절벽 높이 (0이면 절벽 아님). */
    static int cliff(int dx, int dz) {
        if (dz > front(dx) || Math.abs(dx) > 22 || dz < -33) return 0;
        double h = Math.abs(dx) <= 3 ? CLIFF : CLIFF - (Math.abs(dx) - 3) * 1.1;
        int back = front(dx) - dz;                       // 앞면에서 얼마나 뒤인가
        if (back > 9) h -= (back - 9) * 1.6;               // 뒤로 갈수록 비탈
        h += (noise(dx, dz) % 3) - 1;
        return Math.max(0, (int) h);
    }

    /** 폭포 물길 (가운데 폭 3, 꼭대기). */
    static boolean channel(int dx, int dz) {
        return Math.abs(dx) <= 1 && dz <= front(0) && dz >= front(0) - 6;
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random,
                            BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox box = this.getBoundingBox();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int cx = this.center.getX(), fy = this.center.getY(), cz = this.center.getZ();
        for (int x = Math.max(chunkBox.minX(), box.minX()); x <= Math.min(chunkBox.maxX(), box.maxX()); x++) {
            for (int z = Math.max(chunkBox.minZ(), box.minZ()); z <= Math.min(chunkBox.maxZ(), box.maxZ()); z++) {
                int dx = this.lx(x - cx, z - cz), dz = this.lz(x - cx, z - cz);   // 소 기준 좌표
                double e = lake(dx, dz);
                int h = cliff(dx, dz);
                boolean shore = h == 0 && e >= 1 && e < 1.8;
                if (h == 0 && e >= 1.8) continue;
                for (int y = box.minY(); y <= box.maxY(); y++) {
                    int dy = y - fy;
                    pos.set(x, y, z);
                    BlockState st = this.blockAt(dx, dy, dz, e, h, shore);
                    if (st != null) {
                        level.setBlock(pos, st, 2);
                        if (st.getFluidState().is(Fluids.WATER) && !st.getFluidState().isSource()) level.scheduleTick(pos, Fluids.WATER, 1);
                    }
                }
                int bottom = h > 0 ? -2 : e < 1 ? -depth(dx, dz) - 2 : -4;
                fillDown(level, pos, x, z, fy + bottom, h > 0 ? Blocks.STONE.defaultBlockState() : Blocks.DIRT.defaultBlockState());
            }
        }
        // 용소의 심장 (바닥 한가운데)
        BlockPos heart = new BlockPos(cx, fy - depth(0, 0) - 2, cz);
        if (chunkBox.isInside(heart)) {
            level.setBlock(heart, ImugiRegistry.IMUGI_POOL_HEART.get().defaultBlockState(), 2);
            level.scheduleTick(heart, ImugiRegistry.IMUGI_POOL_HEART.get(), 40);
        }
        // 가문비나무 (물가)
        for (int[] t : new int[][]{{-15, 7}, {16, 5}, {-9, 14}, {11, 13}, {-17, -3}, {17, -5}}) {
            this.tree(level, chunkBox, pos, cx + this.wx(t[0], t[1]), fy + 1, cz + this.wz(t[0], t[1]), 6 + noise(t[0], t[1]) % 3);
        }
    }

    private @Nullable BlockState blockAt(int dx, int dy, int dz, double e, int h, boolean shore) {
        int n = noise(dx * 3 + dy, dz * 5 - dy);
        if (h > 0) {   // 절벽
            if (channel(dx, dz)) {
                if (dy == CLIFF - 2) return Blocks.WATER.defaultBlockState();     // 물길의 물 (근원)
                if (dy > CLIFF - 2) return dy <= CLIFF + 8 ? Blocks.AIR.defaultBlockState() : null;
            }
            if (dy > h) return dy <= CLIFF + 8 ? Blocks.AIR.defaultBlockState() : null;
            if (dy == h) return n % 5 == 0 ? Blocks.MOSS_BLOCK.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState();
            if (dy < -MAX_DEPTH - 4) return null;
            return rock(n, dz == front(dx));
        }
        if (e < 1) {   // 호수
            int d = depth(dx, dz);
            // 폭포 물기둥: 절벽 앞 한 칸
            if (Math.abs(dx) <= 1 && dz == front(0) + 1 && dy >= 0 && dy <= CLIFF - 2) {
                return Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, 8);
            }
            if (dy > CLEAR) return null;
            if (dy >= 0) {
                if (dy == 0 && e > 0.45 && n % 23 == 0 && !(Math.abs(dx) <= 3 && dz < -6)) return Blocks.LILY_PAD.defaultBlockState();
                return Blocks.AIR.defaultBlockState();
            }
            if (dy >= -d) return Blocks.WATER.defaultBlockState();
            if (dy == -d - 1) return e < 0.35 ? (n % 3 == 0 ? Blocks.CLAY.defaultBlockState() : Blocks.GRAVEL.defaultBlockState())
                    : n % 4 == 0 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : n % 4 == 1 ? Blocks.SAND.defaultBlockState() : Blocks.GRAVEL.defaultBlockState();
            if (dy >= -d - 3) return Blocks.STONE.defaultBlockState();
            return null;
        }
        if (shore) {
            boolean stele = dx == 0 && dz == RZ + 3;
            if (stele && dy >= 1 && dy <= 3) {
                return dy == 3 ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
            }
            if (stele && dy == 4) return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false);
            boolean boulder = n % 29 == 0 || noise(dx + 1, dz) % 29 == 0;
            if (dy > CLEAR) return null;
            if (dy == 1 && boulder) return Blocks.MOSSY_COBBLESTONE.defaultBlockState();
            if (dy == 1 && n % 7 == 0) return Blocks.FERN.defaultBlockState();
            if (dy == 1 && n % 11 == 0) return Blocks.SHORT_GRASS.defaultBlockState();
            if (dy >= 1) return Blocks.AIR.defaultBlockState();
            if (dy == 0) return e < 1.15 ? (n % 3 == 0 ? Blocks.GRAVEL.defaultBlockState() : Blocks.MOSS_BLOCK.defaultBlockState())
                    : n % 6 == 0 ? Blocks.COARSE_DIRT.defaultBlockState() : n % 6 == 1 ? Blocks.PODZOL.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState();
            if (dy >= -3) return Blocks.DIRT.defaultBlockState();
            return null;
        }
        return null;
    }

    private static BlockState rock(int n, boolean face) {
        if (face && n % 4 == 0) return Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        return switch (n % 9) {
            case 0, 1 -> Blocks.ANDESITE.defaultBlockState();
            case 2 -> Blocks.COBBLESTONE.defaultBlockState();
            case 3 -> Blocks.MOSSY_COBBLESTONE.defaultBlockState();
            case 4 -> Blocks.TUFF.defaultBlockState();
            default -> Blocks.STONE.defaultBlockState();
        };
    }

    private void tree(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos pos, int x, int y, int z, int height) {
        for (int i = 0; i < height; i++) {
            pos.set(x, y + i, z);
            if (chunkBox.isInside(pos)) level.setBlock(pos, Blocks.SPRUCE_LOG.defaultBlockState(), 2);
        }
        for (int ly = 2; ly <= height + 1; ly++) {
            int r = ly >= height ? (ly == height + 1 ? 0 : 1) : (height - ly) / 2 + 1;
            for (int ox = -r; ox <= r; ox++) {
                for (int oz = -r; oz <= r; oz++) {
                    if ((ox == 0 && oz == 0 && ly < height) || Math.abs(ox) + Math.abs(oz) > r + 1) continue;
                    pos.set(x + ox, y + ly, z + oz);
                    if (chunkBox.isInside(pos) && level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, Blocks.SPRUCE_LEAVES.defaultBlockState()
                                .setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true), 2);
                    }
                }
            }
        }
        pos.set(x, y - 1, z);
        if (chunkBox.isInside(pos)) level.setBlock(pos, Blocks.DIRT.defaultBlockState(), 2);
    }

    private static void fillDown(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int fromY, BlockState with) {
        for (int y = fromY; y > fromY - 40 && y > level.getMinY(); y--) {
            pos.set(x, y, z);
            BlockState cur = level.getBlockState(pos);
            if (!cur.isAir() && !cur.liquid() && !cur.canBeReplaced()) break;
            level.setBlock(pos, with, 2);
        }
    }

}
