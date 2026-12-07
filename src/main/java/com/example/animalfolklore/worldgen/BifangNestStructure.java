package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.registry.ModStructures;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/** 필방의 화산 둥지: 악지·사바나 고원의 작은 화산 ({@link BifangNestPiece}). 사방신 신전과 따로, 필방만 나온다. */
public class BifangNestStructure extends Structure {
    public static final MapCodec<BifangNestStructure> CODEC = simpleCodec(BifangNestStructure::new);

    public BifangNestStructure(StructureSettings settings) {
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
        return Optional.of(new GenerationStub(center, builder -> builder.addPiece(new BifangNestPiece(center, context.random().nextLong()))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.BIFANG_NEST.get();
    }
}
