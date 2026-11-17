package com.example.animalfolklore.palace;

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
 * 용궁 둘레 분지: 궁궐 자리는 바닥(floorY) 위를 모두 바닷물로 비우고 아래는 돌로 받친다.
 * 둘레 {@link #RIM}칸은 바깥으로 갈수록 높아지는 비탈 (프리즈머린·자갈·모래가 섞인 벽). 템플릿보다 먼저 그린다.
 */
public class YonggungBasinPiece extends StructurePiece {
    static final int RIM = 12;
    private final BoundingBox foot;
    private final int floorY;
    private final int sea;

    public YonggungBasinPiece(BoundingBox foot, int floorY, int sea) {
        super(PalaceRegistry.YONGGUNG_BASIN_PIECE.get(), 0, new BoundingBox(foot.minX() - RIM, floorY - 24, foot.minZ() - RIM,
                foot.maxX() + RIM, sea, foot.maxZ() + RIM));
        this.foot = foot;
        this.floorY = floorY;
        this.sea = sea;
    }

    public YonggungBasinPiece(CompoundTag tag) {
        super(PalaceRegistry.YONGGUNG_BASIN_PIECE.get(), tag);
        this.foot = new BoundingBox(tag.getIntOr("FX0", 0), tag.getIntOr("FY0", 0), tag.getIntOr("FZ0", 0),
                tag.getIntOr("FX1", 0), tag.getIntOr("FY1", 0), tag.getIntOr("FZ1", 0));
        this.floorY = tag.getIntOr("Floor", 17);
        this.sea = tag.getIntOr("Sea", 63);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("FX0", this.foot.minX()); tag.putInt("FY0", this.foot.minY()); tag.putInt("FZ0", this.foot.minZ());
        tag.putInt("FX1", this.foot.maxX()); tag.putInt("FY1", this.foot.maxY()); tag.putInt("FZ1", this.foot.maxZ());
        tag.putInt("Floor", this.floorY);
        tag.putInt("Sea", this.sea);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockState water = Blocks.WATER.defaultBlockState();
        BoundingBox box = this.getBoundingBox();
        for (int x = Math.max(chunkBox.minX(), box.minX()); x <= Math.min(chunkBox.maxX(), box.maxX()); x++) {
            for (int z = Math.max(chunkBox.minZ(), box.minZ()); z <= Math.min(chunkBox.maxZ(), box.maxZ()); z++) {
                int dx = Math.max(0, Math.max(this.foot.minX() - x, x - this.foot.maxX()));
                int dz = Math.max(0, Math.max(this.foot.minZ() - z, z - this.foot.maxZ()));
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > RIM) continue;
                int bottom;
                if (d == 0) {
                    bottom = this.floorY;
                    // 바닥 아래 빈 곳은 돌로 받친다
                    for (int y = this.floorY - 1; y > this.floorY - 24; y--) {
                        pos.set(x, y, z);
                        BlockState cur = level.getBlockState(pos);
                        if (!cur.isAir() && !cur.liquid() && !cur.canBeReplaced()) break;
                        level.setBlock(pos, y > this.floorY - 3 ? Blocks.PRISMARINE_BRICKS.defaultBlockState() : Blocks.STONE.defaultBlockState(), 2);
                    }
                } else {
                    double t = d / RIM;
                    bottom = this.floorY + (int) Math.round(t * t * (this.sea - 8 - this.floorY));
                    // 비탈 겉면을 바다 바위로 덮는다
                    pos.set(x, bottom, z);
                    BlockState cur = level.getBlockState(pos);
                    if (!cur.isAir() && !cur.liquid()) {
                        float r = random.nextFloat();
                        level.setBlock(pos, r < 0.35f ? Blocks.PRISMARINE.defaultBlockState() : r < 0.6f ? Blocks.GRAVEL.defaultBlockState()
                                : r < 0.8f ? Blocks.SAND.defaultBlockState() : Blocks.DARK_PRISMARINE.defaultBlockState(), 2);
                    }
                }
                int top = Mth.clamp(this.sea - 1, bottom + 1, this.sea - 1);
                for (int y = bottom + 1; y <= top; y++) {
                    pos.set(x, y, z);
                    BlockState cur = level.getBlockState(pos);
                    if (!cur.is(Blocks.WATER)) level.setBlock(pos, water, 2);
                }
            }
        }
    }
}
