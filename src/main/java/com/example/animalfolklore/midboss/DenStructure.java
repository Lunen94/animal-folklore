package com.example.animalfolklore.midboss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/**
 * 독립 중간보스의 보금자리 (구조물 하나에 kind로 열 가지). 오버월드는 땅 위, 네더는 빈 동굴 바닥(요르문간드는 용암 바다 Y 31 위).
 */
public class DenStructure extends Structure {
    public static final MapCodec<DenStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(settingsCodec(i),
            Codec.INT.fieldOf("kind").forGetter(s -> s.kind)).apply(i, DenStructure::new));
    private final int kind;

    public DenStructure(StructureSettings settings, int kind) {
        super(settings);
        this.kind = kind;
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX(), z = context.chunkPos().getMiddleBlockZ();
        int floor;
        if (this.kind <= 5) {
            floor = context.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            NoiseColumn col = context.chunkGenerator().getBaseColumn(x, z, context.heightAccessor(), context.randomState());
            if (this.kind != 0 && !col.getBlock(floor).getFluidState().isEmpty()) return Optional.empty();   // 늪(혼돈) 말고는 물 위에 짓지 않는다
            if (floor < context.chunkGenerator().getSeaLevel() - 2) return Optional.empty();
        } else {
            NoiseColumn col = context.chunkGenerator().getBaseColumn(x, z, context.heightAccessor(), context.randomState());
            floor = -1;
            if (this.kind == 6) {
                if (col.getBlock(31).getFluidState().isEmpty() || !col.getBlock(33).isAir()) return Optional.empty();
                floor = 31;
            } else {
                for (int y = 33; y < 100 && floor < 0; y++) {
                    if (col.getBlock(y).isAir() || !col.getBlock(y).getFluidState().isEmpty()) continue;
                    boolean clear = true;
                    for (int k = 1; k <= 12 && clear; k++) clear = col.getBlock(y + k).isAir();
                    if (clear) floor = y;
                }
                if (floor < 0) return Optional.empty();
            }
        }
        BlockPos center = new BlockPos(x, floor, z);
        int k = this.kind;
        return Optional.of(new GenerationStub(center, b -> b.addPiece(new DenPiece(k, center))));
    }

    @Override
    public StructureType<?> type() {
        return MidbossRegistry.DEN.get();
    }
}
