package com.example.animalfolklore.sea;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * 인어 섬 (청크마다 자기 범위만 그린다). S = 맨 위 물 높이(해수면 - 1).
 * <pre>
 *   가운데 바위 언덕(돌·안산암·이끼 낀 조약돌, S+5까지) → 풀밭(S+2) → 모래 해변(S) → 얕은 모래 여울(S-2) → 비탈(S-4)
 *   둘레 반경 12쯤에 인어가 걸터앉는 바위 3개(물 높이와 같은 높이), 해변 한쪽에 야자수 한 그루.
 *   물속 바닥엔 해초·바다 피클·키조개·전복. 처음 생길 때 인어 3마리가 둘레에 산다.
 * </pre>
 */
public class MermaidIslePiece extends StructurePiece {
    static final int R = 16;
    private final BlockPos center;

    public MermaidIslePiece(BlockPos center) {
        super(SeaMobs.MERMAID_ISLE_PIECE.get(), 0, new BoundingBox(center.getX() - R, center.getY() - 40, center.getZ() - R,
                center.getX() + R, center.getY() + 12, center.getZ() + R));
        this.center = center;
    }

    public MermaidIslePiece(CompoundTag tag) {
        super(SeaMobs.MERMAID_ISLE_PIECE.get(), tag);
        this.center = new BlockPos(tag.getIntOr("CX", 0), tag.getIntOr("CY", 62), tag.getIntOr("CZ", 0));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("CX", this.center.getX());
        tag.putInt("CY", this.center.getY());
        tag.putInt("CZ", this.center.getZ());
    }

    static double radius(int dx, int dz) {
        double a = Math.atan2(dz, dx);
        return Math.sqrt(dx * dx + dz * dz) * (1.0 - 0.08 * Math.sin(a * 3 + 1.3) - 0.05 * Math.sin(a * 5 + 0.4));
    }

    /** 바다 위 바위 자리 (반경 12, 120도 간격). */
    static boolean isSeatRock(int dx, int dz) {
        for (int i = 0; i < 3; i++) {
            double a = i * Math.PI * 2 / 3 + 0.5;
            int rx = (int) Math.round(Math.cos(a) * 12), rz = (int) Math.round(Math.sin(a) * 12);
            if (Math.abs(dx - rx) <= 1 && Math.abs(dz - rz) <= 1 && !(Math.abs(dx - rx) == 1 && Math.abs(dz - rz) == 1)) return true;
        }
        return false;
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager sm, ChunkGenerator gen, RandomSource random,
                            BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        int S = this.center.getY();
        int cx = this.center.getX(), cz = this.center.getZ();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = Math.max(chunkBox.minX(), cx - R); x <= Math.min(chunkBox.maxX(), cx + R); x++) {
            for (int z = Math.max(chunkBox.minZ(), cz - R); z <= Math.min(chunkBox.maxZ(), cz + R); z++) {
                int dx = x - cx, dz = z - cz;
                double r = radius(dx, dz);
                boolean seat = isSeatRock(dx, dz);
                int top;
                if (seat) top = S;
                else if (r < 3.5) top = S + 5 - (int) r;
                else if (r < 7) top = S + 2;
                else if (r < 10) top = S;
                else if (r < 12.5) top = S - 2;
                else if (r < 15) top = S - 4;
                else continue;
                // 바닥 찾기
                int floor = S;
                while (floor > S - 40) {
                    p.set(x, floor, z);
                    BlockState st = level.getBlockState(p);
                    if (!st.getFluidState().isEmpty() || st.isAir()) floor--; else break;
                }
                if (floor >= top) continue;
                long h = (x * 341873128712L + z * 132897987541L) ^ 0x5DEECE66DL;
                for (int y = floor + 1; y <= top; y++) {
                    p.set(x, y, z);
                    BlockState st;
                    if (seat || r < 3.5) {
                        int k = (int) ((h >> (y & 15)) & 7);
                        st = k < 3 ? Blocks.STONE.defaultBlockState() : k < 5 ? Blocks.ANDESITE.defaultBlockState()
                                : k < 7 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState();
                    } else if (r < 7) {
                        st = y == top ? Blocks.GRASS_BLOCK.defaultBlockState() : y > top - 3 ? Blocks.DIRT.defaultBlockState() : Blocks.SAND.defaultBlockState();
                    } else if (r < 12.5) {
                        st = y > top - 3 ? Blocks.SAND.defaultBlockState() : Blocks.SANDSTONE.defaultBlockState();
                    } else {
                        st = ((h >> 3) & 3) == 0 ? Blocks.GRAVEL.defaultBlockState() : Blocks.SAND.defaultBlockState();
                    }
                    level.setBlock(p, st, 2);
                }
                // 위쪽 장식
                p.set(x, top + 1, z);
                int roll = (int) ((h >>> 20) & 63);
                if (top < S) {
                    if (!level.getFluidState(p).isEmpty()) {
                        if (roll < 14) level.setBlock(p, Blocks.SEAGRASS.defaultBlockState(), 2);
                        else if (roll < 17) level.setBlock(p, Blocks.SEA_PICKLE.defaultBlockState().setValue(SeaPickleBlock.PICKLES, 1 + (roll & 3)), 2);
                        else if (roll < 19) level.setBlock(p, SeaRegistry.PEN_SHELL.get().defaultBlockState().setValue(ShellfishBlock.FACING, Direction.from2DDataValue(roll & 3)), 2);
                        else if (roll < 21) level.setBlock(p, SeaRegistry.ABALONE.get().defaultBlockState().setValue(ShellfishBlock.FACING, Direction.from2DDataValue(roll & 3)), 2);
                    }
                } else if (top > S && r >= 3.5 && level.getBlockState(p).isAir()) {
                    if (roll < 18) level.setBlock(p, Blocks.SHORT_GRASS.defaultBlockState(), 2);
                    else if (roll < 21) level.setBlock(p, Blocks.FERN.defaultBlockState(), 2);
                }
            }
        }
        this.palm(level, chunkBox, cx + 5, S + 1, cz - 3);
        // 처음 생길 때 인어 3마리
        if (chunkBox.isInside(this.center)) {
            for (int i = 0; i < 3; i++) {
                double a = i * Math.PI * 2 / 3 + 1.4;
                BlockPos at = new BlockPos(cx + (int) Math.round(Math.cos(a) * 11), S - 1, cz + (int) Math.round(Math.sin(a) * 11));
                MermaidEntity m = SeaMobs.MERMAID.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
                if (m == null) continue;
                m.setPos(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
                m.setHome(this.center);
                level.addFreshEntityWithPassengers(m);
            }
        }
    }

    /** 바닷가 야자수: 정글나무 줄기가 살짝 휘고, 꼭대기에 별 모양 잎. */
    private void palm(WorldGenLevel level, BoundingBox box, int x, int y, int z) {
        BlockState log = Blocks.JUNGLE_LOG.defaultBlockState();
        BlockState leaf = Blocks.JUNGLE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        int tx = x, tz = z;
        for (int i = 0; i < 6; i++) {
            if (i == 3) tx++;
            this.put(level, box, tx, y + i, tz, log);
        }
        int ty = y + 6;
        this.put(level, box, tx, ty, tz, leaf);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            for (int k = 1; k <= 3; k++) {
                this.put(level, box, tx + d.getStepX() * k, ty - (k == 3 ? 1 : 0), tz + d.getStepZ() * k, leaf);
            }
            this.put(level, box, tx + d.getStepX() + d.getClockWise().getStepX(), ty, tz + d.getStepZ() + d.getClockWise().getStepZ(), leaf);
        }
        this.put(level, box, tx, ty - 1, tz + 1, Blocks.COCOA.defaultBlockState().setValue(net.minecraft.world.level.block.CocoaBlock.FACING, Direction.NORTH)
                .setValue(net.minecraft.world.level.block.CocoaBlock.AGE, 2));
    }

    private void put(WorldGenLevel level, BoundingBox box, int x, int y, int z, BlockState st) {
        BlockPos p = new BlockPos(x, y, z);
        if (box.isInside(p) && (level.getBlockState(p).isAir() || level.getBlockState(p).canBeReplaced())) level.setBlock(p, st, 2);
    }
}
