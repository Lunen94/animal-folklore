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
 * 육오의 산신각 마당 (사방신 신전 밖 육오 전용 자리, 예전 백호 산신각 모양). 마당 한가운데 둥지 돌({@link com.example.animalfolklore.block.MidbossNestBlock})이 육오를 부른다.
 * <pre>
 *   마당: 봉우리를 깎은 반경 28의 둥근 돌 마당, 위로 22칸을 비운다. 가장자리에 낮은 돌담.
 *   산신각: 마당 동쪽(+X 21)에 기와지붕을 얹은 정자, 그 안에 백호의 제단.
 *   호랑이 굴: 마당 서쪽 끝에서 서쪽으로 20칸 들어가는 큰 굴 (폭 12, 높이 9). 백호가 여기서 뛰쳐나온다.
 *   돌계단: 동쪽 담의 문에서 산비탈을 따라 내려간다 (동쪽에서 올라와 서쪽의 백호를 만나러 간다).
 * </pre>
 */
public class LuwuNestPiece extends StructurePiece {
    public static final int R = 28;              // 마당 반경
    public static final int CLEAR = 22;          // 마당 위로 비우는 높이
    public static final int ALTAR_DX = 21;       // 제단 (마당 중심 기준)
    public static final int CAVE_START = -R + 2; // 굴 입구
    public static final int CAVE_END = -46;      // 굴 끝 (백호가 기다리는 곳)
    static final int STAIRS = 36;

    private final BlockPos center;               // 마당 바닥 한가운데

    public LuwuNestPiece(BlockPos center) {
        super(ModStructures.LUWU_NEST_PIECE.get(), 0, new BoundingBox(
                center.getX() + CAVE_END - 4, center.getY() - STAIRS - 6, center.getZ() - R - 2,
                center.getX() + R + STAIRS + 2, center.getY() + CLEAR + 2, center.getZ() + R + 2));
        this.center = center;
    }

    public LuwuNestPiece(CompoundTag tag) {
        super(ModStructures.LUWU_NEST_PIECE.get(), tag);
        this.center = new BlockPos(tag.getIntOr("CX", 0), tag.getIntOr("CY", 0), tag.getIntOr("CZ", 0));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("CX", this.center.getX());
        tag.putInt("CY", this.center.getY());
        tag.putInt("CZ", this.center.getZ());
    }

    /** 굴 단면 안(공기)인가: 폭 12, 높이 9의 아치. */
    static boolean insideCave(int dx, int dy, int dz) {
        if (dx > CAVE_START + 2 || dx < CAVE_END || dy < 1) {
            return false;
        }
        double ez = dz / 6.0, ey = (dy - 1.0) / 8.5;
        return ez * ez + ey * ey < 1.0 || (Math.abs(dz) <= 5 && dy <= 3);
    }

    /** 굴 벽 (빈 곳만 돌로 채워, 낭떠러지 위에서도 굴 모양이 남게). */
    static boolean caveShell(int dx, int dy, int dz) {
        if (dx > CAVE_START + 2 || dx < CAVE_END - 2 || dy < 0) {
            return false;
        }
        double ez = dz / 8.0, ey = (dy - 1.0) / 10.5;
        return ez * ez + ey * ey < 1.0 && !insideCave(dx, dy, dz);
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
                for (int y = box.minY(); y <= box.maxY(); y++) {
                    int dy = y - fy;
                    pos.set(x, y, z);
                    if (caveShell(dx, dy, dz) && r > R - 1) {
                        BlockState cur = level.getBlockState(pos);
                        if (cur.isAir() || cur.canBeReplaced() || cur.liquid()) {
                            level.setBlock(pos, (dx + dy + dz) % 5 == 0 ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.STONE.defaultBlockState(), 2);
                        }
                        continue;
                    }
                    BlockState state = this.blockAt(dx, dy, dz, r);
                    if (state != null) {
                        level.setBlock(pos, state, 2);
                    }
                }
                // 떠 있지 않도록 아래를 메운다
                if (r <= R + 1 || (dx <= CAVE_START + 2 && dx >= CAVE_END - 2 && Math.abs(dz) <= 8)) {
                    this.fillDown(level, pos, x, z, fy - 4);
                } else if (dx > R && dx <= R + STAIRS && Math.abs(dz) <= 3) {
                    this.fillDown(level, pos, x, z, fy - (dx - R) - 3);
                }
            }
        }
    }

    private @Nullable BlockState blockAt(int dx, int dy, int dz, double r) {
        // ── 동쪽 돌계단: 담의 문에서 한 칸에 한 단씩 내려간다 ──
        if (dx > R && dx <= R + STAIRS && Math.abs(dz) <= 3) {
            int step = dx - R;
            if (dy == -step) {
                if (Math.abs(dz) == 3) {
                    return Blocks.STONE_BRICKS.defaultBlockState();
                }
                return Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST);
            }
            if (dy < -step && dy >= -step - 2) {
                return Blocks.STONE_BRICKS.defaultBlockState();
            }
            if (dy > -step && dy <= -step + 4) {
                if (Math.abs(dz) == 3 && dy == -step + 1 && step % 6 == 0) {
                    return Blocks.LANTERN.defaultBlockState();
                }
                return Math.abs(dz) == 3 && dy == -step + 1 ? Blocks.STONE_BRICK_WALL.defaultBlockState() : Blocks.AIR.defaultBlockState();
            }
            return null;
        }
        // ── 서쪽 호랑이 굴 ──
        if (insideCave(dx, dy, dz) && r > R - 3) {
            if (dy == 1 && dx == CAVE_START + 1 && Math.abs(dz) == 5) {
                return Blocks.SOUL_LANTERN.defaultBlockState();
            }
            return Blocks.AIR.defaultBlockState();
        }
        if (dy == 0 && dx <= CAVE_START + 2 && dx >= CAVE_END && Math.abs(dz) <= 6 && r > R - 3) {
            return (dx + dz) % 4 == 0 ? Blocks.GRAVEL.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState();  // 굴 바닥
        }
        if (r > R + 1.5) {
            return null;
        }
        // ── 산신각 (동쪽) ──
        int sx = dx - ALTAR_DX;
        if (Math.abs(sx) <= 4 && Math.abs(dz) <= 5) {
            BlockState shrine = this.shrine(sx, dy, dz);
            if (shrine != null) {
                return shrine;
            }
        }
        if (dy == 0 && dx == 0 && dz == 0) {   // 마당 한가운데 육오의 둥지 돌
            return ModBlocks.MIDBOSS_NEST.get().defaultBlockState().setValue(com.example.animalfolklore.block.MidbossNestBlock.KIND, 1);
        }
        if (dy == 0) {
            // 마당 바닥: 돌벽돌에 매끄러운 안산암 고리, 가운데는 깎은 돌벽돌
            if (r < 2.5) {
                return Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
            }
            int ring = (int) Math.floor(r);
            if (ring % 7 == 0) {
                return Blocks.POLISHED_ANDESITE.defaultBlockState();
            }
            return (dx * 7 + dz * 3) % 11 == 0 ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState()
                    : (dx + dz * 5) % 13 == 0 ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState();
        }
        if (dy < 0 && dy >= -3) {
            return Blocks.STONE_BRICKS.defaultBlockState();
        }
        if (dy >= 1 && dy <= CLEAR) {
            // 가장자리 낮은 돌담 (동쪽 문, 서쪽 굴 입구는 비운다)
            if (dy == 1 && r >= R - 0.5 && r <= R + 0.5) {
                boolean eastGate = dx > 0 && Math.abs(dz) <= 3;
                boolean westCave = dx < 0 && Math.abs(dz) <= 7;
                if (!eastGate && !westCave) {
                    return Blocks.STONE_BRICK_WALL.defaultBlockState();
                }
            }
            if (dy == 2 && r >= R - 0.5 && r <= R + 0.5 && Math.abs(dz) == 4 && dx > 0) {
                return Blocks.LANTERN.defaultBlockState();
            }
            return Blocks.AIR.defaultBlockState();
        }
        return null;
    }

    /** 산신각: 9x11 기단 위 네 기둥, 기와지붕, 가운데 제단. sx = 제단 기준 x. */
    private @Nullable BlockState shrine(int sx, int dy, int dz) {
        if (dy == 1) {
            return Math.abs(sx) == 4 || Math.abs(dz) == 5 ? Blocks.POLISHED_ANDESITE.defaultBlockState() : Blocks.SMOOTH_STONE.defaultBlockState();
        }
        if (dy == 2 && sx == 0 && dz == 0) {
            return Blocks.CHISELED_STONE_BRICKS.defaultBlockState();   // 예전 백호 제단 자리
        }
        boolean pillar = Math.abs(sx) == 3 && Math.abs(dz) == 4;
        if (dy >= 2 && dy <= 5) {
            if (pillar) {
                return Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
            }
            if (dy == 5 && (Math.abs(sx) == 3 || Math.abs(dz) == 4) && Math.abs(sx) <= 3 && Math.abs(dz) <= 4) {
                return Blocks.DARK_OAK_PLANKS.defaultBlockState();   // 들보
            }
            if (dy == 4 && Math.abs(dz) == 4 && Math.abs(sx) == 1) {
                return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
            }
            return Blocks.AIR.defaultBlockState();
        }
        if (dy == 6) {
            return ModBlocks.GIWA_TILES.get().defaultBlockState();
        }
        if (dy == 7 && Math.abs(sx) <= 2 && Math.abs(dz) <= 3) {
            return ModBlocks.GIWA_TILES.get().defaultBlockState();
        }
        if (dy == 8 && Math.abs(sx) <= 1 && Math.abs(dz) <= 2) {
            return ModBlocks.GIWA_TILE_SLAB.get().defaultBlockState();
        }
        return null;
    }

    private void fillDown(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int fromY) {
        for (int y = fromY; y > fromY - 60 && y > level.getMinY(); y--) {
            pos.set(x, y, z);
            BlockState current = level.getBlockState(pos);
            if (!current.isAir() && !current.liquid() && !current.canBeReplaced()) {
                break;
            }
            level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
        }
    }
}
