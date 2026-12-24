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
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import org.jspecify.annotations.Nullable;

/**
 * 육오의 옥 정원 (사방신 신전 밖 육오 전용 자리): 높은 봉우리 꼭대기를 깎아 구름 위에 얹은 둥근 옥 정원.
 * 옥빛 돌(프리즈머린 벽돌·방해석) 바닥에 동심원 무늬, 둘레에 복숭아꽃(벚나무) 여덟 그루와 옥 난간, 정원 아래로 구름 고리.
 * 한가운데 둥지 돌({@link com.example.animalfolklore.block.MidbossNestBlock}, 종류 1)이 육오를 부른다.
 */
public class LuwuNestPiece extends StructurePiece {
    static final int R = 21, CLOUD_R = 31;

    private final BlockPos center;   // 정원 바닥 한가운데

    public LuwuNestPiece(BlockPos center) {
        super(ModStructures.LUWU_NEST_PIECE.get(), 0, new BoundingBox(
                center.getX() - CLOUD_R - 1, center.getY() - 30, center.getZ() - CLOUD_R - 1,
                center.getX() + CLOUD_R + 1, center.getY() + 24, center.getZ() + CLOUD_R + 1));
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

    private double noise(int x, int z, int salt) {
        long h = (this.center.asLong() * 31L) ^ (x * 341873128712L) ^ (z * 132897987541L) ^ (salt * 0x9E3779B97F4A7C15L);
        h = (h ^ (h >>> 33)) * 0xff51afd7ed558ccdL;
        h ^= h >>> 33;
        return (h & 0xFFFF) / 65535.0;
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
                double r = Math.sqrt(dx * dx + dz * dz);
                for (int dy = -30; dy <= 24; dy++) {
                    BlockState s = this.blockAt(dx, dy, dz, r);
                    if (s != null) level.setBlock(pos.set(x, cy + dy, z), s, 2);
                }
            }
        }
    }

    private @Nullable BlockState blockAt(int dx, int dy, int dz, double r) {
        // 구름 고리: 정원 아래 4~7칸, 바깥으로 둥글게
        if (r > R + 1 && r <= CLOUD_R && dy >= -7 && dy <= -4) {
            double band = Math.abs(dy + 5.5) / 2.0 + Math.abs(r - (R + 5)) / 5.0;
            if (band < 1.0 && this.noise(dx / 2, dz / 2 + dy * 13, 3) < 0.75) return Blocks.WHITE_WOOL.defaultBlockState();
            return null;
        }
        if (r > R + 0.5) return null;
        // 받침: 바닥 아래는 봉우리 바위로 채운다 (아래로 갈수록 좁게)
        if (dy < 0) {
            double rr = R + 0.5 + dy * 0.45;
            if (r <= rr) return dy == -1 ? Blocks.CALCITE.defaultBlockState() : this.noise(dx, dz * 3 + dy, 4) < 0.6 ? Blocks.STONE.defaultBlockState() : Blocks.ANDESITE.defaultBlockState();
            return null;
        }
        if (dy == 0) {   // 옥 바닥: 동심원 무늬
            if (dx == 0 && dz == 0) return ModBlocks.MIDBOSS_NEST.get().defaultBlockState().setValue(com.example.animalfolklore.block.MidbossNestBlock.KIND, 1);
            int ring = (int) Math.floor(r);
            if (r >= R - 0.5) return Blocks.PRISMARINE_BRICKS.defaultBlockState();
            if (ring == 3 || ring == 9 || ring == 15) return Blocks.PRISMARINE_BRICKS.defaultBlockState();
            if (ring < 3) return Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState();
            return this.noise(dx, dz, 5) < 0.85 ? Blocks.CALCITE.defaultBlockState() : Blocks.DARK_PRISMARINE.defaultBlockState();
        }
        // 옥 난간: 가장자리에 낮은 벽, 네 방위는 트임
        if (dy == 1 && r >= R - 0.5) {
            boolean gate = Math.abs(dx) <= 1 || Math.abs(dz) <= 1;
            if (gate) return Blocks.AIR.defaultBlockState();
            return Math.floorMod(dx + dz, 6) == 0 ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.PRISMARINE_WALL.defaultBlockState();
        }
        // 복숭아꽃 나무 여섯 그루 (반지름 17, 가장자리)
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4 + Math.PI / 8;
            int tx = (int) Math.round(Math.cos(a) * 17), tz = (int) Math.round(Math.sin(a) * 17);
            int ddx = dx - tx, ddz = dz - tz;
            if (ddx == 0 && ddz == 0 && dy >= 1 && dy <= 4) return Blocks.CHERRY_LOG.defaultBlockState();
            if (dy >= 4 && dy <= 7) {
                double rad = dy == 7 ? 1.2 : dy == 4 ? 2.2 : 2.8;
                if (ddx * ddx + ddz * ddz <= rad * rad && this.noise(dx, dz + dy * 7, 6) < 0.9) return Blocks.CHERRY_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
            }
            if (dy == 1 && ddx * ddx + ddz * ddz <= 4 && (ddx != 0 || ddz != 0) && this.noise(dx, dz, 7) < 0.35) return Blocks.PINK_PETALS.defaultBlockState();
        }
        // 가운데 둘레 네 석등
        if ((Math.abs(dx) == 13 && dz == 0 || Math.abs(dz) == 13 && dx == 0) && dy >= 1 && dy <= 3) {
            if (dy <= 2) return Blocks.QUARTZ_PILLAR.defaultBlockState();
            return Blocks.LANTERN.defaultBlockState();
        }
        if (dy <= 20) return Blocks.AIR.defaultBlockState();   // 정원 위 봉우리는 깎아 낸다
        return null;
    }
}
