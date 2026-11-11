package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.registry.ModStructures;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProcessorRule;
import net.minecraft.world.level.levelgen.structure.templatesystem.RandomBlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * 한옥 마을 템플릿 한 장을 놓는 구조물 조각.
 * 놓을 때 돌 일부를 이끼 끼거나 금 간 돌로 바꾸고(풍화), 마을 아래 빈 곳을 석축과 흙으로 메운다.
 */
public class HanokVillagePiece extends TemplateStructurePiece {
    /** 아래로 메우는 최대 깊이. */
    private static final int MAX_FOUNDATION_DEPTH = 24;

    private static final RuleProcessor WEATHERING = new RuleProcessor(List.of(
            new ProcessorRule(new RandomBlockMatchTest(Blocks.COBBLESTONE, 0.15f), AlwaysTrueTest.INSTANCE, Blocks.MOSSY_COBBLESTONE.defaultBlockState()),
            new ProcessorRule(new RandomBlockMatchTest(Blocks.STONE_BRICKS, 0.10f), AlwaysTrueTest.INSTANCE, Blocks.MOSSY_STONE_BRICKS.defaultBlockState()),
            new ProcessorRule(new RandomBlockMatchTest(Blocks.STONE_BRICKS, 0.08f), AlwaysTrueTest.INSTANCE, Blocks.CRACKED_STONE_BRICKS.defaultBlockState()),
            new ProcessorRule(new RandomBlockMatchTest(Blocks.STONE, 0.25f), AlwaysTrueTest.INSTANCE, Blocks.ANDESITE.defaultBlockState())
    ));

    public HanokVillagePiece(StructureTemplateManager manager, Identifier template, BlockPos position, Rotation rotation) {
        super(ModStructures.HANOK_VILLAGE_PIECE.get(), 0, manager, template, template.toString(),
                makeSettings(manager.getOrCreate(template), rotation), position);
    }

    /** 저장된 청크에서 다시 불러올 때. */
    public HanokVillagePiece(StructureTemplateManager manager, CompoundTag tag) {
        super(ModStructures.HANOK_VILLAGE_PIECE.get(), tag, manager,
                id -> makeSettings(manager.getOrCreate(id), Rotation.valueOf(tag.getStringOr("Rot", "NONE"))));
    }

    /** 회전 중심을 마을 한가운데로 두어, 어느 방향으로 돌려도 같은 자리를 차지하게 한다. */
    public static StructurePlaceSettings makeSettings(StructureTemplate template, Rotation rotation) {
        Vec3i size = template.getSize();
        return new StructurePlaceSettings()
                .setRotation(rotation)
                .setMirror(Mirror.NONE)
                .setRotationPivot(new BlockPos(size.getX() / 2, 0, size.getZ() / 2))
                .setFinalizeEntities(true)
                .addProcessor(WEATHERING);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        tag.putString("Rot", this.placeSettings.getRotation().name());
    }

    @Override
    protected void handleDataMarker(String name, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox box) {
        // 데이터 표식은 쓰지 않는다
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        super.postProcess(level, structureManager, generator, random, chunkBox, chunkPos, pivot);
        this.fillFoundation(level, random, chunkBox);
    }

    /**
     * 마을 바닥 아래의 빈 곳(공기·물·풀)을 메운다.
     * 담장 바깥 여백은 템플릿에 들어 있지 않아 자연 지형 그대로이므로, 마을 바닥이 실제로 놓인 칸 아래만 메운다.
     * 담장 줄과 그 바깥(테두리에서 3칸 이내)은 돌로 쌓은 석축, 안쪽은 위 3칸 흙 + 그 아래 돌.
     */
    private void fillFoundation(WorldGenLevel level, RandomSource random, BoundingBox chunkBox) {
        BoundingBox box = this.boundingBox;
        int baseY = box.minY();
        int minX = Math.max(box.minX(), chunkBox.minX());
        int maxX = Math.min(box.maxX(), chunkBox.maxX());
        int minZ = Math.max(box.minZ(), chunkBox.minZ());
        int maxZ = Math.min(box.maxZ(), chunkBox.maxZ());
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                pos.set(x, baseY, z);
                if (level.getBlockState(pos).isAir()) {
                    continue; // 마을 바닥이 없는 칸(담장 바깥 자연 지형)
                }
                boolean edge = x - box.minX() <= 3 || box.maxX() - x <= 3 || z - box.minZ() <= 3 || box.maxZ() - z <= 3;
                for (int y = baseY - 1; y >= baseY - MAX_FOUNDATION_DEPTH && y > level.getMinY(); y--) {
                    pos.set(x, y, z);
                    BlockState current = level.getBlockState(pos);
                    if (!current.isAir() && !current.liquid() && !current.canBeReplaced()) {
                        break; // 단단한 땅에 닿았다
                    }
                    BlockState fill;
                    if (edge) {
                        float r = random.nextFloat();
                        fill = r < 0.55f ? Blocks.COBBLESTONE.defaultBlockState()
                                : r < 0.85f ? Blocks.MOSSY_COBBLESTONE.defaultBlockState()
                                : Blocks.STONE.defaultBlockState();
                    } else {
                        fill = y >= baseY - 3 ? Blocks.DIRT.defaultBlockState() : Blocks.STONE.defaultBlockState();
                    }
                    level.setBlock(pos, fill, 2);
                }
            }
        }
    }
}
