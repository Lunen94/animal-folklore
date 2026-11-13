package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.registry.ModStructures;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/** 청룡의 하늘섬: 강·늪의 승천 연못에서 하늘까지 솟은 물기둥, 그 위에 떠 있는 섬 ({@link AzureDragonIslandPiece}). */
public class AzureDragonIslandStructure extends Structure {
    public static final MapCodec<AzureDragonIslandStructure> CODEC = simpleCodec(AzureDragonIslandStructure::new);

    public AzureDragonIslandStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX();
        int z = context.chunkPos().getMiddleBlockZ();
        int ground = context.chunkGenerator().getBaseHeight(x, z + AzureDragonIslandPiece.COLUMN_DZ, Heightmap.Types.WORLD_SURFACE_WG,
                context.heightAccessor(), context.randomState());
        int maxY = context.heightAccessor().getMaxY();
        int island = Math.min(ground + 120, maxY - 30);
        if (island - ground < 60) {
            return Optional.empty();
        }
        BlockPos top = new BlockPos(x, island, z);
        return Optional.of(new GenerationStub(top, builder -> builder.addPiece(new AzureDragonIslandPiece(top, ground))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.AZURE_DRAGON_ISLAND.get();
    }
}
