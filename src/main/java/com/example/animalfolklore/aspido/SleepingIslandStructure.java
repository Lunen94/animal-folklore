package com.example.animalfolklore.aspido;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/** 잠든 섬: 따뜻한 바다 위 작은 섬 (tools/aspido_gen.py 템플릿). 심장(템플릿 높이 {@link #HEART_Y})이 바다 맨 윗칸에 오게 놓는다. */
public class SleepingIslandStructure extends Structure {
    public static final MapCodec<SleepingIslandStructure> CODEC = simpleCodec(SleepingIslandStructure::new);
    /** 템플릿 안 심장 높이 (가운데 8, 7, 8). */
    static final int HEART_Y = 7;

    public SleepingIslandStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        BlockPos corner = new BlockPos(context.chunkPos().getMinBlockX(), context.chunkGenerator().getSeaLevel() - 1 - HEART_Y, context.chunkPos().getMinBlockZ());
        return Optional.of(new GenerationStub(corner, builder -> builder.addPiece(new SleepingIslandPiece(context.structureTemplateManager(), corner))));
    }

    @Override
    public StructureType<?> type() {
        return AspidoRegistry.SLEEPING_ISLAND.get();
    }
}
