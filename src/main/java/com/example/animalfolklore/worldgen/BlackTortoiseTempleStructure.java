package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.registry.ModStructures;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/**
 * 현무의 물 돔: 바닷가 얕은 바다에 반쯤 잠긴 거대한 돔. 안은 물로 가득하고 물속 깨진 틈 하나로 들어간다 ({@link BlackTortoiseTemplePiece}).
 */
public class BlackTortoiseTempleStructure extends Structure {
    public static final MapCodec<BlackTortoiseTempleStructure> CODEC = simpleCodec(BlackTortoiseTempleStructure::new);

    public BlackTortoiseTempleStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX();
        int z = context.chunkPos().getMiddleBlockZ();
        int sea = context.chunkGenerator().getSeaLevel();
        int floor = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
        if (sea - floor < 6 || sea - floor > 40) {
            return Optional.empty(); // 바닷가 얕은 바다에만
        }
        // 돔 위쪽 반이 수면 위로 드러나도록 바닥을 수면 아래 SINK 에 앉힌다
        int floorY = sea - BlackTortoiseTemplePiece.SINK;
        if (floorY < context.heightAccessor().getMinY() + 20) {
            return Optional.empty();
        }
        BlockPos center = new BlockPos(x, floorY, z);
        double rot = BlackTortoiseTemplePiece.bestRot(center, (bx, bz) -> context.chunkGenerator().getBaseHeight(bx, bz, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState()));
        return Optional.of(new GenerationStub(center, builder -> builder.addPiece(new BlackTortoiseTemplePiece(center, sea, rot))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.BLACK_TORTOISE_TEMPLE.get();
    }
}
