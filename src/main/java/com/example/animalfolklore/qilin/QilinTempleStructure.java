package com.example.animalfolklore.qilin;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/**
 * 기린의 신전: 엔드 바깥 섬들 사이, 높이 {@link #TOP_Y} 에 떠 있는 섬 하나를 통째로 쓴 신전 (141×141, 섬까지 부서지지 않음,
 * tools/qilin_temple_gen.py 템플릿, 돌리지 않는다:
 * 제단이 실제 동·서·남·북을 가리켜야 하므로).
 */
public class QilinTempleStructure extends Structure {
    public static final MapCodec<QilinTempleStructure> CODEC = simpleCodec(QilinTempleStructure::new);
    /** 섬 윗면 높이. 템플릿의 TOP(26) 칸이 여기에 온다. */
    public static final int TOP_Y = 80;
    static final int TEMPLATE_TOP = 34;

    public QilinTempleStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        BlockPos corner = new BlockPos(context.chunkPos().getMinBlockX(), TOP_Y - TEMPLATE_TOP, context.chunkPos().getMinBlockZ());
        return Optional.of(new GenerationStub(corner, builder -> builder.addPiece(new QilinTemplePiece(context.structureTemplateManager(), corner))));
    }

    @Override
    public StructureType<?> type() {
        return QilinRegistry.QILIN_TEMPLE.get();
    }
}
