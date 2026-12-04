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
 * 현무의 해저 신전 (청크마다 자기 범위만 그린다).
 * <pre>
 *   돔: 안쪽 반경 32, 높이 24, 벽 두께 2. 아래는 프리즈머린 벽돌과 바다 랜턴 기둥, 가운데 띠는 유리창, 위는 어두운 프리즈머린.
 *   바닥: 어두운 프리즈머린에 프리즈머린 벽돌 동심원, 바다 랜턴. 한가운데 현무의 제단.
 *   북쪽 연못: 바닥 북쪽(-Z 16)의 깊은 물웅덩이 (반경 10, 깊이 12). 현무가 여기서 솟아오른다.
 *   남쪽 통로: 돔 남쪽 벽 밖의 나선 계단 굴(SpiralStair)이 수면 위 정자까지 이어진다. 남쪽에서 북쪽의 현무를 만나러 간다.
 * </pre>
 */
public class BlackTortoiseTemplePiece extends StructurePiece {
    public static final int R = 32;          // 돔 안쪽 반경
    public static final int H = 24;          // 돔 안쪽 높이
    public static final int WALL = 2;
    public static final int POOL_DZ = -16;   // 북쪽 연못 중심 (바닥 중심 기준)
    public static final int POOL_R = 10;
    public static final int POOL_DEPTH = 12;
    static final int SHAFT_Z = R + 2;        // 통로 안쪽 시작 z (3칸: SHAFT_Z ~ SHAFT_Z + 2)

    private final BlockPos center;           // 바닥 한가운데 (제단 바로 아래)
    private final int sea;

    public BlackTortoiseTemplePiece(BlockPos center, int sea) {
        super(ModStructures.BLACK_TORTOISE_TEMPLE_PIECE.get(), 0, new BoundingBox(
                center.getX() - R - WALL - 2, center.getY() - POOL_DEPTH - 6, center.getZ() - R - WALL - 2,
                center.getX() + R + WALL + 2, Math.max(center.getY() + H + WALL + 2, sea + 6), center.getZ() + SHAFT_Z + 9));
        this.center = center;
        this.sea = sea;
    }

    public BlackTortoiseTemplePiece(CompoundTag tag) {
        super(ModStructures.BLACK_TORTOISE_TEMPLE_PIECE.get(), tag);
        this.center = new BlockPos(tag.getIntOr("CX", 0), tag.getIntOr("CY", 0), tag.getIntOr("CZ", 0));
        this.sea = tag.getIntOr("Sea", 63);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("CX", this.center.getX());
        tag.putInt("CY", this.center.getY());
        tag.putInt("CZ", this.center.getZ());
        tag.putInt("Sea", this.sea);
    }

    /** 돔 안쪽(공기)인가. dy = 바닥 위 높이 (1부터). */
    public static boolean insideDome(int dx, int dy, int dz) {
        return dy >= 1 && (dx * dx + dz * dz) / (double) (R * R) + (dy * dy) / (double) (H * H) < 1.0;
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
                for (int y = box.minY(); y <= box.maxY(); y++) {
                    BlockState state = this.blockAt(dx, y - fy, dz, y);
                    if (state != null) {
                        pos.set(x, y, z);
                        level.setBlock(pos, state, 2);
                    }
                }
                // 떠 있지 않도록 기초 아래를 메운다
                double r = Math.sqrt(dx * dx + dz * dz);
                double pr = Math.sqrt(dx * dx + (dz - POOL_DZ) * (dz - POOL_DZ));
                if (pr <= POOL_R + 1) {
                    this.fillDown(level, pos, x, z, fy - POOL_DEPTH - 2);
                } else if (r <= R + WALL + 0.5) {
                    this.fillDown(level, pos, x, z, fy - 5);
                } else if (Math.abs(dx) <= 4 && dz >= R - 4 && dz <= SHAFT_Z + 5) {
                    this.fillDown(level, pos, x, z, fy - 1);
                }
            }
        }
    }

    /** 이 자리에 놓을 블록 (null = 그대로 둔다). */
    private @Nullable BlockState blockAt(int dx, int dy, int dz, int y) {
        double r = Math.sqrt(dx * dx + dz * dz);
        int seaDy = this.sea - this.center.getY();

        // ── 남쪽 나선 계단 굴 (안 5x5, 가운데 3x3 기둥, 벽 1): 수면 위 정자에서 한 칸에 한 단씩 돔 바닥까지 ──
        int sdz = dz - (SHAFT_Z + 2);                                              // 계단 굴 가운데 기준
        boolean shaftOuter = Math.abs(dx) <= 3 && Math.abs(sdz) <= 3;
        boolean shaftInner = Math.abs(dx) <= 2 && Math.abs(sdz) <= 2;
        if (shaftOuter && dy >= 0 && dy <= seaDy + 3) {
            if (dy == 0) {
                return Blocks.PRISMARINE_BRICKS.defaultBlockState();
            }
            if (sdz == -3 && Math.abs(dx) <= 1 && dy >= 1 && dy <= 3) {
                return Blocks.AIR.defaultBlockState();                       // 돔으로 들어가는 문
            }
            if (shaftInner) {
                if (Math.abs(dx) <= 1 && Math.abs(sdz) <= 1) {
                    return dy < seaDy ? Blocks.DARK_PRISMARINE.defaultBlockState() : dy == seaDy ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.AIR.defaultBlockState();   // 가운데 기둥
                }
                int p = SpiralStair.index(dx, sdz);
                if (sdz == -2 && dy <= 3) {
                    return Blocks.AIR.defaultBlockState();                       // 문 앞 칸은 비워 둔다 (마지막 몇 단은 3칸 이하로 뛰어내림)
                }
                if (dy == seaDy) {
                    return SpiralStair.isOpening(dx, sdz) ? Blocks.AIR.defaultBlockState() : Blocks.PRISMARINE_BRICKS.defaultBlockState();   // 정자 바닥: 첫 두 계단 위만 트임
                }
                if (dy < seaDy && SpiralStair.isStep(seaDy, p, dy)) {
                    return SpiralStair.step(Blocks.PRISMARINE_BRICK_STAIRS.defaultBlockState(), p);
                }
                if (dy < seaDy && SpiralStair.isStep(seaDy, p, dy + 1)) {
                    return Blocks.PRISMARINE_BRICKS.defaultBlockState();             // 계단 밑받침
                }
                return Blocks.AIR.defaultBlockState();
            }
            if (dy >= seaDy) {
                return dy == seaDy ? Blocks.PRISMARINE_BRICKS.defaultBlockState() : Blocks.AIR.defaultBlockState();
            }
            boolean window = dy % 6 == 3 && (dx == 0 || sdz == 0);
            return window ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.PRISMARINE_BRICKS.defaultBlockState();
        }
        // 통로와 돔을 잇는 문 (3칸 폭, 3칸 높이)
        if (Math.abs(dx) <= 1 && dz >= R - 4 && dz < SHAFT_Z && dy >= 1 && dy <= 3) {
            return Blocks.AIR.defaultBlockState();
        }
        if (Math.abs(dx) <= 2 && dz >= R - 4 && dz < SHAFT_Z && dy >= 0 && dy <= 4 && !insideDome(dx, dy, dz)) {
            return dy == 4 ? Blocks.DARK_PRISMARINE.defaultBlockState() : Blocks.PRISMARINE_BRICKS.defaultBlockState();
        }
        // ── 수면 위 정자 ──
        if (dy == seaDy && Math.abs(dx) <= 4 && dz >= SHAFT_Z - 3 && dz <= SHAFT_Z + 5) {
            return Blocks.PRISMARINE_BRICKS.defaultBlockState();
        }
        if (Math.abs(dx) == 4 && (dz == SHAFT_Z - 3 || dz == SHAFT_Z + 5) && dy > seaDy && dy <= seaDy + 4) {
            return dy == seaDy + 4 ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.DARK_PRISMARINE.defaultBlockState();
        }
        if (dy == seaDy + 5 && Math.abs(dx) <= 4 && dz >= SHAFT_Z - 3 && dz <= SHAFT_Z + 5) {
            return Blocks.DARK_PRISMARINE_SLAB.defaultBlockState();
        }

        // ── 제단 ──
        if (dx == 0 && dz == 0 && dy == 1) {
            return ModBlocks.BLACK_TORTOISE_ALTAR.get().defaultBlockState();
        }

        // ── 북쪽 연못 ──
        double pr = Math.sqrt(dx * dx + (dz - POOL_DZ) * (dz - POOL_DZ));
        if (pr <= POOL_R + 1 && dy <= 0 && dy >= -POOL_DEPTH - 1) {
            if (pr <= POOL_R && dy >= -POOL_DEPTH) {
                return Blocks.WATER.defaultBlockState();
            }
            return dy == 0 ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.DARK_PRISMARINE.defaultBlockState();
        }

        // ── 돔 ──
        if (r > R + WALL + 0.5) {
            return null;
        }
        if (dy >= 1) {
            if (insideDome(dx, dy, dz)) {
                return Blocks.AIR.defaultBlockState();
            }
            double outer = (dx * dx + dz * dz) / (double) ((R + WALL) * (R + WALL)) + (dy * dy) / (double) ((H + WALL) * (H + WALL));
            if (outer >= 1.0) {
                return null;
            }
            double angle = Mth.atan2(dz, dx);
            int seg = Mth.floor((angle + Math.PI) / (Math.PI / 8.0));
            double edge = Math.abs(((angle + Math.PI) / (Math.PI / 8.0)) - Math.round((angle + Math.PI) / (Math.PI / 8.0)));
            if (dy <= 8) {
                if (edge < 0.12 && dy >= 2 && dy <= 7) {
                    return Blocks.SEA_LANTERN.defaultBlockState();       // 바다 랜턴 기둥
                }
                return Blocks.PRISMARINE_BRICKS.defaultBlockState();
            }
            if (dy <= 14) {
                if (seg % 2 == 0 && edge > 0.2 && dy >= 10 && dy <= 13) {
                    return Blocks.GLASS.defaultBlockState();             // 바다가 내다보이는 창
                }
                return dy == 9 || dy == 14 ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.DARK_PRISMARINE.defaultBlockState();
            }
            if (r < 3.0) {
                return Blocks.SEA_LANTERN.defaultBlockState();           // 꼭대기 등
            }
            return Blocks.DARK_PRISMARINE.defaultBlockState();
        }
        if (dy == 0) {
            // 바닥: 동심원 무늬 + 바다 랜턴
            if (r < 1.0) {
                return Blocks.PRISMARINE_BRICKS.defaultBlockState();
            }
            int ring = (int) Math.floor(r);
            if (ring % 6 == 0) {
                double angle = Mth.atan2(dz, dx);
                double step = (angle + Math.PI) / (Math.PI / 6.0);
                if ((ring == 12 || ring == 24) && Math.abs(step - Math.round(step)) < 0.08) {
                    return Blocks.SEA_LANTERN.defaultBlockState();
                }
                return Blocks.PRISMARINE_BRICKS.defaultBlockState();
            }
            return r < 4.0 ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.DARK_PRISMARINE.defaultBlockState();
        }
        if (dy >= -4) {
            return Blocks.PRISMARINE_BRICKS.defaultBlockState();                 // 기초
        }
        return null;
    }

    /** 기초 아래 빈 곳(물·모래 등)을 단단한 땅에 닿을 때까지 메운다. */
    private void fillDown(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int fromY) {
        for (int y = fromY; y > fromY - 30 && y > level.getMinY(); y--) {
            pos.set(x, y, z);
            BlockState current = level.getBlockState(pos);
            if (!current.isAir() && !current.liquid() && !current.canBeReplaced()) {
                break;
            }
            level.setBlock(pos, Blocks.PRISMARINE.defaultBlockState(), 2);
        }
    }

}
