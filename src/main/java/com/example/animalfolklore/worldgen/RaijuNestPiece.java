package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.registry.ModBlocks;
import com.example.animalfolklore.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import org.jspecify.annotations.Nullable;

/**
 * 라이주의 하늘섬 (사방신 신전 밖 라이주 전용 자리, 예전 청룡 하늘섬 모양). 정자의 둥지 돌({@link com.example.animalfolklore.block.MidbossNestBlock})이 라이주를 부른다.
 * <pre>
 *   하늘섬: 땅 위 약 120블록, 윗면 반경 약 26의 풀밭. 아래는 거꾸로 선 바위 뿔. 둘레에 구름(흰 양털 덩이)이 떠 있다.
 *   정자: 섬 한가운데, 기와지붕 아래 청룡의 제단.
 *   승천 물길: 섬 남쪽(+Z 14) 아래, 땅의 승천 연못(반경 6)에서 섬 윗면까지 솟은 1칸 물기둥(영혼 모래 거품 기둥).
 *             연못 가운데로 뛰어들면 하늘섬까지 올라간다. 둘레는 이끼 낀 돌벽돌, 군데군데 푸른 유리 창.
 * </pre>
 */
public class RaijuNestPiece extends StructurePiece {
    public static final int R = 26;          // 섬 윗면 반경
    public static final int DEPTH = 24;      // 섬 아래 바위 뿔 깊이
    public static final int COLUMN_DZ = 14;  // 물기둥 위치 (섬 중심 기준 남쪽)
    static final int POND_R = 6;
    static final int CLOUD_R = 40;

    private final BlockPos top;              // 섬 윗면 한가운데 (풀 높이)
    private final int ground;                // 승천 연못 수면 높이

    public RaijuNestPiece(BlockPos top, int ground) {
        super(ModStructures.RAIJU_NEST_PIECE.get(), 0, new BoundingBox(
                top.getX() - CLOUD_R - 6, ground - 6, top.getZ() - CLOUD_R - 6,
                top.getX() + CLOUD_R + 6, top.getY() + 12, top.getZ() + CLOUD_R + 6));
        this.top = top;
        this.ground = ground;
    }

    public RaijuNestPiece(CompoundTag tag) {
        super(ModStructures.RAIJU_NEST_PIECE.get(), tag);
        this.top = new BlockPos(tag.getIntOr("TX", 0), tag.getIntOr("TY", 0), tag.getIntOr("TZ", 0));
        this.ground = tag.getIntOr("Ground", 62);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("TX", this.top.getX());
        tag.putInt("TY", this.top.getY());
        tag.putInt("TZ", this.top.getZ());
        tag.putInt("Ground", this.ground);
    }

    /** 섬 가장자리의 들쭉날쭉한 반경. */
    static double edge(int dx, int dz) {
        double a = Math.atan2(dz, dx);
        return R + 2.5 * Math.sin(a * 3.0 + 0.7) + 1.5 * Math.sin(a * 7.0 + 2.1);
    }

    /** 섬 아래 바위 뿔의 깊이 (가운데가 가장 깊다). */
    static int depthAt(int dx, int dz) {
        double r = Math.sqrt(dx * dx + dz * dz) / edge(dx, dz);
        if (r >= 1.0) {
            return -1;
        }
        double wobble = 2.0 * Math.sin(dx * 0.37) * Math.cos(dz * 0.29);
        return (int) Math.max(1.0, (1.0 - Math.pow(r, 1.4)) * DEPTH + wobble * (1.0 - r));
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox box = this.getBoundingBox();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int cx = this.top.getX(), ty = this.top.getY(), cz = this.top.getZ();
        for (int x = Math.max(chunkBox.minX(), box.minX()); x <= Math.min(chunkBox.maxX(), box.maxX()); x++) {
            for (int z = Math.max(chunkBox.minZ(), box.minZ()); z <= Math.min(chunkBox.maxZ(), box.maxZ()); z++) {
                int dx = x - cx, dz = z - cz;
                for (int y = box.minY(); y <= box.maxY(); y++) {
                    BlockState state = this.blockAt(dx, y - ty, dz, y);
                    if (state != null) {
                        pos.set(x, y, z);
                        level.setBlock(pos, state, 2);
                    }
                }
            }
        }
    }

    private @Nullable BlockState blockAt(int dx, int dy, int dz, int y) {
        int cdz = dz - COLUMN_DZ;
        // ── 승천 물길: 1칸 거품 기둥 + 둘레 벽 ──
        if (Math.abs(dx) <= 1 && Math.abs(cdz) <= 1 && y >= this.ground - 3 && dy <= 0) {
            boolean center = dx == 0 && cdz == 0;
            if (center) {
                if (y == this.ground - 3) {
                    return Blocks.SOUL_SAND.defaultBlockState();
                }
                return Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(BubbleColumnBlock.DRAG_DOWN, false);
            }
            if (y <= this.ground) {
                return Blocks.WATER.defaultBlockState();        // 연못 속에선 벽 없이 열려 있다
            }
            boolean window = (y - this.ground) % 9 == 4 && (dx == 0 || cdz == 0);
            return window ? Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState()
                    : (y + dx + cdz) % 4 == 0 ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState();
        }
        // ── 승천 연못 (땅) ──
        double pr = Math.sqrt(dx * dx + cdz * cdz);
        if (pr <= POND_R + 1.5 && y >= this.ground - 4 && y <= this.ground + 3) {
            int py = y - this.ground;
            if (pr <= POND_R) {
                if (py >= -3 && py <= 0) {
                    return Blocks.WATER.defaultBlockState();
                }
                if (py == -4) {
                    return Blocks.MUD.defaultBlockState();
                }
                if (py >= 1) {
                    return Blocks.AIR.defaultBlockState();
                }
            } else {
                if (py == 1 && ((int) (Math.atan2(cdz, dx) * 4) & 1) == 0) {
                    return Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState();
                }
                if (py <= 0) {
                    return Blocks.MOSSY_COBBLESTONE.defaultBlockState();   // 연못 둘레 돌
                }
            }
            return null;
        }
        if (dy < -DEPTH - 2) {
            return null;
        }
        // ── 하늘섬 ──
        int depth = depthAt(dx, dz);
        if (depth >= 0) {
            if (dy == 0) {
                if (Math.abs(dx) <= 4 && Math.abs(dz) <= 4) {
                    return Math.abs(dx) == 4 || Math.abs(dz) == 4 ? Blocks.POLISHED_ANDESITE.defaultBlockState() : Blocks.SMOOTH_STONE.defaultBlockState();
                }
                if (Math.abs(dx) <= 1 && dz > 4 && dz < COLUMN_DZ) {
                    return Blocks.MOSSY_STONE_BRICKS.defaultBlockState();   // 물길에서 정자로 가는 돌길
                }
                return Blocks.GRASS_BLOCK.defaultBlockState();
            }
            if (dy < 0 && dy >= -depth) {
                return dy >= -3 ? Blocks.DIRT.defaultBlockState()
                        : ((dx * 3 + dy * 7 + dz) % 9 == 0 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.STONE.defaultBlockState());
            }
            if (dy >= 1) {
                BlockState pavilion = this.pavilion(dx, dy, dz);
                if (pavilion != null) {
                    return pavilion;
                }
                if (dy == 1 && Math.abs(dx) > 5 || dy == 1 && Math.abs(dz) > 5) {
                    int h = Math.floorMod(dx * 73 + dz * 31, 23);
                    if (Math.abs(dx) <= 1 && dz > 4 && dz < COLUMN_DZ) {
                        return null;
                    }
                    if (h == 0) {
                        return Blocks.BLUE_ORCHID.defaultBlockState();
                    }
                    if (h == 1) {
                        return Blocks.LILY_OF_THE_VALLEY.defaultBlockState();
                    }
                    if (h < 6) {
                        return Blocks.SHORT_GRASS.defaultBlockState();
                    }
                }
            }
            return null;
        }
        // ── 섬 둘레의 구름 ──
        if (dy >= -6 && dy <= 6) {
            double r = Math.sqrt(dx * dx + dz * dz);
            if (r > R + 4 && r < CLOUD_R + 4) {
                for (int i = 0; i < 7; i++) {
                    double a = i * Math.PI * 2.0 / 7.0 + 0.4;
                    double cr = CLOUD_R - 4 + (i % 3) * 3;
                    double ccx = Math.cos(a) * cr, ccz = Math.sin(a) * cr, ccy = -3 + (i % 4) * 2;
                    double ex = (dx - ccx) / 5.5, ey = (dy - ccy) / 1.6, ez = (dz - ccz) / 3.5;
                    if (ex * ex + ey * ey + ez * ez < 1.0) {
                        return Blocks.WHITE_WOOL.defaultBlockState();
                    }
                }
            }
        }
        return null;
    }

    /** 정자: 섬 한가운데 7x7 기단 위 네 기둥, 기와지붕, 가운데 제단. */
    private @Nullable BlockState pavilion(int dx, int dy, int dz) {
        if (Math.abs(dx) > 4 || Math.abs(dz) > 4) {
            return null;
        }
        if (dy == 1 && dx == 0 && dz == 0) {
            return ModBlocks.MIDBOSS_NEST.get().defaultBlockState().setValue(com.example.animalfolklore.block.MidbossNestBlock.KIND, 2);   // 라이주의 둥지 돌 (예전 청룡 제단 자리)
        }
        boolean pillar = Math.abs(dx) == 3 && Math.abs(dz) == 3;
        if (dy >= 1 && dy <= 4) {
            if (pillar) {
                return Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
            }
            if (dy == 4 && (Math.abs(dx) == 3 || Math.abs(dz) == 3) && Math.abs(dx) <= 3 && Math.abs(dz) <= 3) {
                return Blocks.SPRUCE_PLANKS.defaultBlockState();
            }
            if (dy == 3 && Math.abs(dx) == 3 && dz == 0) {
                return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
            }
            return Blocks.AIR.defaultBlockState();
        }
        if (dy == 5) {
            return ModBlocks.GIWA_TILES.get().defaultBlockState();
        }
        if (dy == 6 && Math.abs(dx) <= 2 && Math.abs(dz) <= 2) {
            return ModBlocks.GIWA_TILES.get().defaultBlockState();
        }
        if (dy == 7 && Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
            return ModBlocks.GIWA_TILE_SLAB.get().defaultBlockState();
        }
        return null;
    }

    /** 제단 위치에서 섬 윗면 한가운데. */
    public static BlockPos islandTopFromAltar(BlockPos altar) {
        return altar.below();
    }
}
