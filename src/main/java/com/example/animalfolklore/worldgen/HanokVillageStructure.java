package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.registry.ModStructures;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * 한옥 마을 구조물.
 * <ol>
 *   <li>템플릿 여러 개(크기 3종) 중 가중치에 따라 하나, 방향도 무작위로 고른다.</li>
 *   <li>마을이 놓일 자리의 지면 높이를 5x5 지점에서 잰다.
 *       높낮이 차이가 {@code max_height_difference}보다 크거나, 물 위라면 이 자리에는 짓지 않는다.</li>
 *   <li>지면 높이의 중앙값에 맞춰 놓고, 아래 빈 곳은 {@link HanokVillagePiece}가 석축과 흙으로 받친다.</li>
 * </ol>
 */
public class HanokVillageStructure extends Structure {

    public record Variant(Identifier template, int weight) {
        public static final Codec<Variant> CODEC = RecordCodecBuilder.create(i -> i.group(
                Identifier.CODEC.fieldOf("template").forGetter(Variant::template),
                Codec.INT.fieldOf("weight").forGetter(Variant::weight)
        ).apply(i, Variant::new));
    }

    public static final MapCodec<HanokVillageStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            settingsCodec(i),
            Variant.CODEC.listOf().fieldOf("variants").forGetter(s -> s.variants),
            Codec.INT.optionalFieldOf("max_height_difference", 6).forGetter(s -> s.maxHeightDifference)
    ).apply(i, HanokVillageStructure::new));

    private final List<Variant> variants;
    private final int maxHeightDifference;

    public HanokVillageStructure(StructureSettings settings, List<Variant> variants, int maxHeightDifference) {
        super(settings);
        this.variants = variants;
        this.maxHeightDifference = maxHeightDifference;
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        Variant variant = this.pickVariant(context.random().nextInt(this.totalWeight()));
        Rotation rotation = Rotation.getRandom(context.random());
        StructureTemplate template = context.structureTemplateManager().getOrCreate(variant.template());

        BlockPos corner = new BlockPos(context.chunkPos().getMinBlockX(), 0, context.chunkPos().getMinBlockZ());
        BoundingBox box = template.getBoundingBox(HanokVillagePiece.makeSettings(template, rotation), corner);

        ChunkGenerator generator = context.chunkGenerator();
        LevelHeightAccessor heightAccessor = context.heightAccessor();
        RandomState randomState = context.randomState();

        // 5x5 지점에서 지면 높이 재기
        List<Integer> heights = new ArrayList<>();
        for (int i = 0; i <= 4; i++) {
            for (int j = 0; j <= 4; j++) {
                int x = box.minX() + (box.maxX() - box.minX()) * i / 4;
                int z = box.minZ() + (box.maxZ() - box.minZ()) * j / 4;
                int surface = generator.getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, heightAccessor, randomState);
                int floor = generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, heightAccessor, randomState);
                if (surface != floor) {
                    return Optional.empty(); // 물(강·호수·바다) 위에는 짓지 않는다
                }
                heights.add(surface);
            }
        }
        Collections.sort(heights);
        if (heights.get(heights.size() - 1) - heights.get(0) > this.maxHeightDifference) {
            return Optional.empty(); // 너무 가파른 곳에는 짓지 않는다
        }
        int ground = heights.get(heights.size() / 2);
        // 템플릿의 y=0 층(마당 바닥)이 지표면 블록을 대신하도록 한 칸 내린다
        BlockPos position = new BlockPos(corner.getX(), ground - 1, corner.getZ());

        return Optional.of(new GenerationStub(position, builder ->
                builder.addPiece(new HanokVillagePiece(context.structureTemplateManager(), variant.template(), position, rotation))));
    }

    private int totalWeight() {
        int total = 0;
        for (Variant v : this.variants) {
            total += Math.max(0, v.weight());
        }
        return Math.max(1, total);
    }

    private Variant pickVariant(int roll) {
        for (Variant v : this.variants) {
            roll -= Math.max(0, v.weight());
            if (roll < 0) {
                return v;
            }
        }
        return this.variants.get(0);
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.HANOK_VILLAGE.get();
    }
}
