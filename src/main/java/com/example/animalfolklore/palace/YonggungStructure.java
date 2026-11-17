package com.example.animalfolklore.palace;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * 용궁: 깊은 바다 밑, 바닥을 파 내려간 분지 안에 앉은 궁궐 ({@link YonggungPiece} 템플릿 + {@link YonggungBasinPiece} 분지).
 * 궁궐 꼭대기가 수면 아래에 오도록 마당 바닥을 해수면 46칸 아래(또는 그보다 깊은 바닥)에 둔다.
 */
public class YonggungStructure extends Structure {
    public static final MapCodec<YonggungStructure> CODEC = simpleCodec(YonggungStructure::new);

    public YonggungStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        Rotation rotation = Rotation.getRandom(context.random());
        StructureTemplate template = context.structureTemplateManager().getOrCreate(YonggungPiece.TEMPLATE);
        BlockPos corner = new BlockPos(context.chunkPos().getMinBlockX(), 0, context.chunkPos().getMinBlockZ());
        BoundingBox box = template.getBoundingBox(YonggungPiece.makeSettings(template, rotation), corner);
        ChunkGenerator gen = context.chunkGenerator();
        int sea = gen.getSeaLevel();
        List<Integer> floors = new ArrayList<>();
        for (int i = 0; i <= 4; i++) {
            for (int j = 0; j <= 4; j++) {
                int x = box.minX() + (box.maxX() - box.minX()) * i / 4;
                int z = box.minZ() + (box.maxZ() - box.minZ()) * j / 4;
                int floor = gen.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
                if (floor > sea - 16) {
                    return Optional.empty();   // 섬이나 얕은 곳이 걸리면 짓지 않는다
                }
                floors.add(floor);
            }
        }
        Collections.sort(floors);
        int floorY = Math.min(sea - 46, floors.get(floors.size() / 2));
        BlockPos position = new BlockPos(corner.getX(), floorY, corner.getZ());
        return Optional.of(new GenerationStub(position, builder -> {
            YonggungPiece palace = new YonggungPiece(context.structureTemplateManager(), position, rotation);
            builder.addPiece(new YonggungBasinPiece(palace.getBoundingBox(), floorY, sea));
            builder.addPiece(palace);
        }));
    }

    @Override
    public StructureType<?> type() {
        return PalaceRegistry.YONGGUNG.get();
    }
}
