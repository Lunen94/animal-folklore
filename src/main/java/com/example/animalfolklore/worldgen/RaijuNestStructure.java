package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.registry.ModStructures;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/** 라이주의 뇌신 신사: 들판의 작은 신사와 북 모양 돌단 ({@link RaijuNestPiece}). 사방신 신전과 따로, 라이주만 나온다. */
public class RaijuNestStructure extends Structure {
    public static final MapCodec<RaijuNestStructure> CODEC = simpleCodec(RaijuNestStructure::new);

    public RaijuNestStructure(StructureSettings settings) {
        super(settings);
    }

    static final int[][] CORNERS = {{-28, -41}, {28, -41}, {-28, 34}, {28, 34}, {0, -41}, {0, 35}, {-28, 0}, {28, 0}};

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX();
        int z = context.chunkPos().getMiddleBlockZ();
        int top = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int floor = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
        if (top != floor) return Optional.empty();   // 물 위엔 안 생김
        // 마당 네 귀퉁이가 너무 들쭉날쭉하면 피한다
        for (int[] o : CORNERS) {
            int h = context.chunkGenerator().getBaseHeight(x + o[0], z + o[1], Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            if (Math.abs(h - top) > 5) return Optional.empty();
        }
        BlockPos center = new BlockPos(x, top - 1, z);
        return Optional.of(new GenerationStub(center, builder -> builder.addPiece(new RaijuNestPiece(center))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.RAIJU_NEST.get();
    }
}
