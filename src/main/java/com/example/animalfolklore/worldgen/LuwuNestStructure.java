package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.registry.ModStructures;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/** 육오의 산신각 마당: 높은 산봉우리를 깎아 만든 둥근 마당 ({@link LuwuNestPiece}). 사방신 신전과 따로, 육오만 나온다. */
public class LuwuNestStructure extends Structure {
    public static final MapCodec<LuwuNestStructure> CODEC = simpleCodec(LuwuNestStructure::new);

    public LuwuNestStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX();
        int z = context.chunkPos().getMiddleBlockZ();
        int top = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        if (top < 120) {
            return Optional.empty(); // 높은 봉우리에만
        }
        BlockPos center = new BlockPos(x, top - 3, z);
        return Optional.of(new GenerationStub(center, builder -> builder.addPiece(new LuwuNestPiece(center))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.LUWU_NEST.get();
    }
}
