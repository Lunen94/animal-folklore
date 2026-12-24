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
 * 필방의 화산 둥지 (사방신 신전 밖, 장비 재료를 얻으러 오는 필방 전용 자리). 예전 주작 화산 둥지 모양을 그대로 쓴다.
 * 가운데 섬의 둥지 돌({@link com.example.animalfolklore.block.MidbossNestBlock})이 필방을 부른다.
 * <pre>
 *   바깥 비탈 (반경 24~56): 붉은 테라코타 -> 현무암·흑암 -> 꼭대기 테두리는 마그마
 *   분화구 (반경 24 안): 가파른 안벽, 바닥은 용암 호수
 *   가운데 섬 (반경 13): 숯이 된 나무와 뼈로 엮은 큰 새 둥지, 한가운데 필방의 둥지 돌, 테두리 네 곳에 꺼지지 않는 불기둥
 *   북쪽 다리: 북쪽 테두리에서 섬까지 이어지는 흑암 다리 
 * </pre>
 */
public class BifangNestPiece extends StructurePiece {
    static final int R_OUT = 56;
    static final int R_RIM = 24;
    static final int R_ISLAND = 13;
    static final int H_RIM = 28;
    static final int LAVA = 12;       // 용암 호수 높이 (바닥 기준)
    static final int H_ISLAND = 20;   // 섬 꼭대기 높이
    private static final int DEPTH = 30;

    private final BlockPos center;
    private final long seed;

    public BifangNestPiece(BlockPos center, long seed) {
        super(ModStructures.BIFANG_NEST_PIECE.get(), 0, new BoundingBox(
                center.getX() - R_OUT, center.getY() - DEPTH, center.getZ() - R_OUT,
                center.getX() + R_OUT, center.getY() + H_RIM + 8, center.getZ() + R_OUT));
        this.center = center;
        this.seed = seed;
    }

    public BifangNestPiece(CompoundTag tag) {
        super(ModStructures.BIFANG_NEST_PIECE.get(), tag);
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

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        int cx = this.center.getX(), cy = this.center.getY(), cz = this.center.getZ();
        int top = cy + H_RIM + 8;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = Math.max(chunkBox.minX(), cx - R_OUT); x <= Math.min(chunkBox.maxX(), cx + R_OUT); x++) {
            for (int z = Math.max(chunkBox.minZ(), cz - R_OUT); z <= Math.min(chunkBox.maxZ(), cz + R_OUT); z++) {
                int dx = x - cx, dz = z - cz;
                double d = Math.sqrt(dx * dx + dz * dz) + (smooth(x, z, 1) - 0.5) * 6.0; // 울퉁불퉁한 가장자리
                if (d > R_OUT) {
                    continue;
                }
                boolean bridge = Math.abs(dx) <= 2 && -dz > R_ISLAND - 2 && -dz < R_RIM + 2; // 북쪽(-Z)
                if (d >= R_RIM) {
                    this.slope(level, pos, x, z, d, cy, top);
                } else {
                    this.crater(level, pos, x, z, d, cy, top, bridge);
                }
            }
        }
        // 섬 위의 제단과 불기둥
        this.placeIfInside(level, chunkBox, pos.set(cx, cy + H_ISLAND + 1, cz), ModBlocks.MIDBOSS_NEST.get().defaultBlockState());
        // 둥지: 숯이 된 통나무와 뼈로 엮은 테두리 (네 방위는 트임), 안쪽엔 재와 깃털
        for (int dx = -12; dx <= 12; dx++) for (int dz = -12; dz <= 12; dz++) {
            double r = Math.sqrt(dx * dx + dz * dz), h = this.noise(cx + dx, cz + dz, 11);
            int y = cy + H_ISLAND;
            if (r > 1.5 && r < 9.7) this.placeIfInside(level, chunkBox, pos.set(cx + dx, y, cz + dz), (h < 0.1 ? Blocks.MAGMA_BLOCK : h < 0.32 ? Blocks.SOUL_SOIL : h < 0.6 ? Blocks.BASALT : h < 0.8 ? Blocks.SMOOTH_BASALT : Blocks.BLACKSTONE).defaultBlockState());
            if (r >= 9.5 && r <= 11.8 && Math.abs(dx) > 1 && Math.abs(dz) > 1) {
                var axis = h < 0.5 ? net.minecraft.core.Direction.Axis.X : net.minecraft.core.Direction.Axis.Z;
                int high = r > 10.2 && r < 11.2 ? 2 + (this.noise(cx + dx, cz + dz, 12) < 0.35 ? 1 : 0) : 1;
                for (int k = 1; k <= high; k++) {
                    double g = this.noise(cx + dx + k * 7, cz + dz, 13);
                    this.placeIfInside(level, chunkBox, pos.set(cx + dx, y + k, cz + dz), (g < 0.22 ? Blocks.BONE_BLOCK : g < 0.6 ? Blocks.DARK_OAK_LOG : Blocks.STRIPPED_DARK_OAK_LOG).defaultBlockState()
                            .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS, axis));
                }
            } else if (r > 7.6 && r < 9.5 && h > 0.9) {
                this.placeIfInside(level, chunkBox, pos.set(cx + dx, y + 1, cz + dz), (h > 0.95 ? Blocks.RED_CARPET : Blocks.BLUE_CARPET).defaultBlockState());   // 떨어진 깃털
            }
        }
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                int px = cx + sx * 8, pz = cz + sz * 8;
                for (int h = 0; h <= 5; h++) {
                    this.placeIfInside(level, chunkBox, pos.set(px, cy + H_ISLAND + h, pz), (h == 4 ? Blocks.CHISELED_NETHER_BRICKS : Blocks.RED_NETHER_BRICKS).defaultBlockState());
                    if (h <= 1) for (int[] o : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) this.placeIfInside(level, chunkBox, pos.set(px + o[0], cy + H_ISLAND + h, pz + o[1]), Blocks.BLACKSTONE.defaultBlockState());
                }
                this.placeIfInside(level, chunkBox, pos.set(px, cy + H_ISLAND + 6, pz), Blocks.NETHERRACK.defaultBlockState());
                this.placeIfInside(level, chunkBox, pos.set(px, cy + H_ISLAND + 7, pz), Blocks.FIRE.defaultBlockState());
            }
        }
        for (int dz = -R_RIM - 1; dz <= -R_ISLAND; dz += 3) for (int sx = -1; sx <= 1; sx += 2) {   // 다리 난간 기둥
            double t = Mth.clamp((-dz - R_ISLAND) / (double) (R_RIM - R_ISLAND), 0.0, 1.0);
            this.placeIfInside(level, chunkBox, pos.set(cx + sx * 2, cy + H_ISLAND + (int) Math.round((H_RIM - H_ISLAND) * t) + 1, cz + dz), Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
        }
    }

    private void placeIfInside(WorldGenLevel level, BoundingBox chunkBox, BlockPos pos, BlockState state) {
        if (chunkBox.isInside(pos)) {
            level.setBlock(pos, state, 2);
        }
    }

    /** 바깥 비탈: 아래는 붉은 테라코타, 위로 갈수록 현무암·흑암, 테두리는 마그마. */
    private void slope(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, double d, int cy, int top) {
        double t = (R_OUT - d) / (R_OUT - R_RIM);                   // 0 바깥 ~ 1 테두리
        int h = (int) Math.round(H_RIM * Math.pow(t, 1.2) + (smooth(x, z, 2) - 0.5) * 3.0);
        int surfaceY = cy + h;
        this.fillDown(level, pos, x, z, surfaceY);
        for (int y = surfaceY; y >= cy - 2 && y >= surfaceY - 6; y--) {
            double layer = (y - cy) / (double) H_RIM + (smooth(x, y, 3) - 0.5) * 0.25;
            BlockState block;
            if (y == surfaceY && t > 0.92) {
                block = noise(x, z, 4) < 0.5 ? Blocks.MAGMA_BLOCK.defaultBlockState() : Blocks.BLACKSTONE.defaultBlockState();
            } else if (layer < 0.3) {
                block = noise(x, y * 31 + z, 5) < 0.5 ? Blocks.RED_TERRACOTTA.defaultBlockState() : Blocks.ORANGE_TERRACOTTA.defaultBlockState();
            } else if (layer < 0.7) {
                block = noise(x, y * 31 + z, 6) < 0.6 ? Blocks.BASALT.defaultBlockState() : Blocks.TUFF.defaultBlockState();
            } else {
                block = noise(x, y * 31 + z, 7) < 0.15 ? Blocks.MAGMA_BLOCK.defaultBlockState() : Blocks.BLACKSTONE.defaultBlockState();
            }
            pos.set(x, y, z);
            level.setBlock(pos, block, 2);
        }
        this.clearAbove(level, pos, x, z, surfaceY + 1, top);
    }

    /** 분화구: 가파른 안벽, 용암 호수, 가운데 섬, 북쪽 다리. */
    private void crater(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, double d, int cy, int top, boolean bridge) {
        int surfaceY;
        BlockState surface;
        if (d < R_ISLAND) {
            surfaceY = cy + H_ISLAND;                                   // 섬
            surface = d < R_ISLAND - 1.5 ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : Blocks.BLACKSTONE.defaultBlockState();
        } else if (d > R_RIM - 4) {
            double t = (d - (R_RIM - 4)) / 4.0;                         // 안벽: 테두리에서 용암까지 가파르게
            surfaceY = cy + LAVA + (int) Math.round((H_RIM - LAVA) * t);
            surface = Blocks.BLACKSTONE.defaultBlockState();
        } else {
            surfaceY = cy + LAVA - 1;                                   // 용암 호수 바닥
            surface = Blocks.BASALT.defaultBlockState();
        }
        this.fillDown(level, pos, x, z, surfaceY);
        for (int y = surfaceY; y >= surfaceY - 3; y--) {
            pos.set(x, y, z);
            level.setBlock(pos, y == surfaceY ? surface : Blocks.BLACKSTONE.defaultBlockState(), 2);
        }
        int airFrom = surfaceY + 1;
        if (d >= R_ISLAND && d <= R_RIM - 4) {
            pos.set(x, cy + LAVA, z);
            level.setBlock(pos, Blocks.LAVA.defaultBlockState(), 2);   // 용암 호수
            airFrom = cy + LAVA + 1;
        }
        if (bridge) {
            // 북쪽 다리: 섬 높이에서 북쪽 테두리 쪽으로 완만하게 오른다
            int dz = this.center.getZ() - z;
            double t = Mth.clamp((dz - R_ISLAND) / (double) (R_RIM - R_ISLAND), 0.0, 1.0);
            int by = cy + H_ISLAND + (int) Math.round((H_RIM - H_ISLAND) * t);
            for (int y = by - 1; y <= by; y++) {
                pos.set(x, y, z);
                level.setBlock(pos, y == by ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : Blocks.BLACKSTONE.defaultBlockState(), 2);
            }
            this.clearAbove(level, pos, x, z, Math.max(airFrom, by + 1), top);
            for (int y = airFrom; y < by - 1; y++) {
                pos.set(x, y, z);
                if (!level.getBlockState(pos).is(Blocks.LAVA)) {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                }
            }
            return;
        }
        this.clearAbove(level, pos, x, z, airFrom, top);
    }

    /** 표면 아래 빈 곳을 단단한 땅에 닿을 때까지 메운다 (떠 있지 않게). */
    private void fillDown(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int surfaceY) {
        for (int y = surfaceY - 1; y > surfaceY - DEPTH - H_RIM && y > level.getMinY(); y--) {
            pos.set(x, y, z);
            BlockState current = level.getBlockState(pos);
            if (!current.isAir() && !current.liquid() && !current.canBeReplaced()) {
                break;
            }
            level.setBlock(pos, Blocks.BLACKSTONE.defaultBlockState(), 2);
        }
    }

    private void clearAbove(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int fromY, int toY) {
        for (int y = fromY; y <= toY; y++) {
            pos.set(x, y, z);
            if (!level.getBlockState(pos).isAir()) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            }
        }
    }
}
