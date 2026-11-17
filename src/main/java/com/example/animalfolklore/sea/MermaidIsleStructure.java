package com.example.animalfolklore.sea;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/** 인어 섬: 바다 한가운데 솟은 작은 섬 ({@link MermaidIslePiece}). 둘레에 인어가 산다. */
public class MermaidIsleStructure extends Structure {
    public static final MapCodec<MermaidIsleStructure> CODEC = simpleCodec(MermaidIsleStructure::new);

    public MermaidIsleStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX();
        int z = context.chunkPos().getMiddleBlockZ();
        int sea = context.chunkGenerator().getSeaLevel();
        int floor = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
        if (floor > sea - 5 || floor < sea - 34) {
            return Optional.empty();   // 너무 얕거나(뭍 가까이) 너무 깊은 곳은 피한다
        }
        BlockPos center = new BlockPos(x, sea - 1, z);
        return Optional.of(new GenerationStub(center, b -> b.addPiece(new MermaidIslePiece(center))));
    }

    @Override
    public StructureType<?> type() {
        return SeaMobs.MERMAID_ISLE.get();
    }
}
