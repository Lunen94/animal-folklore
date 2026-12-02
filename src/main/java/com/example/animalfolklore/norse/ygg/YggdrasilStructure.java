package com.example.animalfolklore.norse.ygg;

import com.example.animalfolklore.norse.NorseRegistry;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/**
 * 위그드라실 (네더): 둘레 땅높이에 바닥을 맞춘 세계수 던전. 바닥 높이는 Y 56~88 사이의 첫 바닥(없으면 64)으로 잡고,
 * 둘레를 크게 파내어 동굴을 만든 뒤 나무·홀·제단·지하 뿌리 방을 짓는다 ({@link YggdrasilPiece}).
 */
public class YggdrasilStructure extends Structure {
    public static final MapCodec<YggdrasilStructure> CODEC = simpleCodec(YggdrasilStructure::new);

    public YggdrasilStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX(), z = context.chunkPos().getMiddleBlockZ();
        NoiseColumn col = context.chunkGenerator().getBaseColumn(x, z, context.heightAccessor(), context.randomState());
        int floor = -1;
        for (int y = 88; y >= 56 && floor < 0; y--) {
            BlockState s = col.getBlock(y);
            if (s.isAir() || !s.getFluidState().isEmpty()) continue;
            boolean open = true;
            for (int k = 1; k <= 6 && open; k++) open = col.getBlock(y + k).isAir();
            if (open) floor = y;
        }
        if (floor < 0) floor = 64;
        BlockPos center = new BlockPos(x, floor, z);
        return Optional.of(new GenerationStub(center, b -> b.addPiece(new YggdrasilPiece(center))));
    }

    @Override
    public StructureType<?> type() {
        return NorseRegistry.YGGDRASIL.get();
    }
}
