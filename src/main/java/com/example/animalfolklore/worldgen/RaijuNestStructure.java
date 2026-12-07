package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.registry.ModStructures;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/** 라이주의 하늘섬: 강·늪의 승천 연못 물기둥 위 섬 ({@link RaijuNestPiece}). 사방신 신전과 따로, 라이주만 나온다. */
public class RaijuNestStructure extends Structure {
    public static final MapCodec<RaijuNestStructure> CODEC = simpleCodec(RaijuNestStructure::new);

    public RaijuNestStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX();
        int z = context.chunkPos().getMiddleBlockZ();
        int ground = context.chunkGenerator().getBaseHeight(x, z + RaijuNestPiece.COLUMN_DZ, Heightmap.Types.WORLD_SURFACE_WG,
                context.heightAccessor(), context.randomState());
        int maxY = context.heightAccessor().getMaxY();
        int island = Math.min(ground + 120, maxY - 30);
        if (island - ground < 60) {
            return Optional.empty();
        }
        BlockPos top = new BlockPos(x, island, z);
        return Optional.of(new GenerationStub(top, builder -> builder.addPiece(new RaijuNestPiece(top, ground))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.RAIJU_NEST.get();
    }
}
