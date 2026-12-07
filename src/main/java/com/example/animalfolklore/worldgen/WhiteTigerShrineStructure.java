package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.registry.ModStructures;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/** 백호의 바위산: 침엽수 숲에 솟은 거대한 바위산과, 산자락 굴에서 산 밑 공동의 산신각까지 내려가는 갈래 동굴 ({@link WhiteTigerShrinePiece}). */
public class WhiteTigerShrineStructure extends Structure {
    public static final MapCodec<WhiteTigerShrineStructure> CODEC = simpleCodec(WhiteTigerShrineStructure::new);

    public WhiteTigerShrineStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX();
        int z = context.chunkPos().getMiddleBlockZ();
        int top = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int floor = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
        if (top != floor || top + WhiteTigerShrinePiece.H_PEAK + 10 > context.heightAccessor().getMaxY()) {
            return Optional.empty(); // 물 위에는 생기지 않는다
        }
        BlockPos center = new BlockPos(x, top, z);
        return Optional.of(new GenerationStub(center, builder -> builder.addPiece(new WhiteTigerShrinePiece(center))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.WHITE_TIGER_SHRINE.get();
    }
}
