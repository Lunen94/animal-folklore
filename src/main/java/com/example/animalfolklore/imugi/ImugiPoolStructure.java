package com.example.animalfolklore.imugi;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/** 이무기의 소: 산골 바위 절벽에서 폭포가 쏟아지는 깊은 호수 ({@link ImugiPoolPiece}). */
public class ImugiPoolStructure extends Structure {
    public static final MapCodec<ImugiPoolStructure> CODEC = simpleCodec(ImugiPoolStructure::new);

    public ImugiPoolStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX(), z = context.chunkPos().getMiddleBlockZ();
        int top = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        if (top < 64 || top > 180) return Optional.empty();
        NoiseColumn col = context.chunkGenerator().getBaseColumn(x, z, context.heightAccessor(), context.randomState());
        if (!col.getBlock(top - 1).getFluidState().isEmpty()) return Optional.empty();   // 물 위에는 안 짓는다
        BlockPos center = new BlockPos(x, top, z);
        // 절벽은 땅이 가장 높은 쪽에 세운다 (산을 등지고 소가 생기게)
        int[][] dirs = {{0, -24}, {24, 0}, {0, 24}, {-24, 0}};
        int rot = 0, best = Integer.MIN_VALUE;
        for (int i = 0; i < 4; i++) {
            int h = context.chunkGenerator().getBaseHeight(x + dirs[i][0], z + dirs[i][1], Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            if (h > best) { best = h; rot = i; }
        }
        int r = rot;
        return Optional.of(new GenerationStub(center, b -> b.addPiece(new ImugiPoolPiece(center, r))));
    }

    @Override
    public StructureType<?> type() {
        return ImugiRegistry.IMUGI_POOL.get();
    }
}
