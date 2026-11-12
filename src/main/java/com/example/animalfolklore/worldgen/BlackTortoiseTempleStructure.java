package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.registry.ModStructures;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/**
 * 현무의 해저 신전: 깊은 바다 밑에 가라앉은 거대한 돔. 안은 공기로 차 있다 ({@link BlackTortoiseTemplePiece}).
 * 바다 위에 떠 있는 작은 정자에서 사다리 통로로 내려간다.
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
        if (sea - floor < 12) {
            return Optional.empty(); // 충분히 깊은 바다에만
        }
        // 돔 꼭대기가 수면 아래 넉넉히 잠기도록 필요하면 바닥을 더 파고 앉힌다
        int floorY = Math.min(floor, sea - BlackTortoiseTemplePiece.H - 8);
        if (floorY < context.heightAccessor().getMinY() + 20) {
            return Optional.empty();
        }
        BlockPos center = new BlockPos(x, floorY, z);
        return Optional.of(new GenerationStub(center, builder -> builder.addPiece(new BlackTortoiseTemplePiece(center, sea))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.BLACK_TORTOISE_TEMPLE.get();
    }
}
