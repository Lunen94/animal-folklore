package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.registry.ModStructures;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/** 육오의 옥 정원: 높은 봉우리 꼭대기, 구름 위 둥근 정원 ({@link LuwuNestPiece}). 사방신 신전과 따로, 육오만 나온다. */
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
        if (top < 120 || top + 30 > context.heightAccessor().getMaxY()) {
            return Optional.empty(); // 높은 봉우리 꼭대기에만
        }
        BlockPos center = new BlockPos(x, top - 6, z);   // 꼭대기를 조금 깎아 정원을 얹는다
        return Optional.of(new GenerationStub(center, builder -> builder.addPiece(new LuwuNestPiece(center))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.LUWU_NEST.get();
    }
}
