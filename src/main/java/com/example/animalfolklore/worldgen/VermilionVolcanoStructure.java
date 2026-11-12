package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.registry.ModStructures;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/**
 * 주작의 화산 둥지: 악지·사막에만 생기는 거대한 화산 (지름 약 112블록, 높이 약 28블록).
 * 지형을 직접 깎고 쌓는 절차적 구조물이라 템플릿이 없다 ({@link VermilionVolcanoPiece}).
 */
public class VermilionVolcanoStructure extends Structure {
    public static final MapCodec<VermilionVolcanoStructure> CODEC = simpleCodec(VermilionVolcanoStructure::new);

    public VermilionVolcanoStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX();
        int z = context.chunkPos().getMiddleBlockZ();
        int surface = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int floor = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
        if (surface != floor) {
            return Optional.empty(); // 물 위에는 생기지 않는다
        }
        BlockPos center = new BlockPos(x, surface, z);
        return Optional.of(new GenerationStub(center, builder -> builder.addPiece(new VermilionVolcanoPiece(center, context.random().nextLong()))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.VERMILION_VOLCANO.get();
    }
}
