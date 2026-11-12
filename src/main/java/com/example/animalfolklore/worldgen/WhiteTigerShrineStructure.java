package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.registry.ModStructures;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/** 백호의 산신각: 높은 산봉우리를 깎아 만든 둥근 마당과 산신각, 서쪽 호랑이 굴 ({@link WhiteTigerShrinePiece}). */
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
        if (top < 120) {
            return Optional.empty(); // 높은 봉우리에만
        }
        BlockPos center = new BlockPos(x, top - 3, z);
        return Optional.of(new GenerationStub(center, builder -> builder.addPiece(new WhiteTigerShrinePiece(center))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.WHITE_TIGER_SHRINE.get();
    }
}
