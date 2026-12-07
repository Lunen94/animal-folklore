package com.example.animalfolklore.norse;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/** 네더 북유럽 구조물의 자리 찾기: 콜로세움·신전은 네더 땅 위 빈 공간(높이 13 이상), 나글파르는 용암 바다(Y 31) 위. */
public abstract class NorseSiteStructure extends Structure {
    protected NorseSiteStructure(StructureSettings settings) {
        super(settings);
    }

    protected abstract int kind();

    private static boolean open(BlockState s) {
        return s.isAir();
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX(), z = context.chunkPos().getMiddleBlockZ();
        NoiseColumn col = context.chunkGenerator().getBaseColumn(x, z, context.heightAccessor(), context.randomState());
        int floor = -1;
        if (this.kind() == NorseSitePiece.NAGLFAR) {
            // 배와 광장 자리가 모두 넓은 용암 바다여야 한다
            int[][] pts = {{0, 0}, {-40, 0}, {40, 0}, {0, 14}, {0, -14}, {0, 50}, {-18, 50}, {18, 50}, {0, 68}};
            for (int[] p : pts) {
                NoiseColumn cc = context.chunkGenerator().getBaseColumn(x + p[0], z + p[1], context.heightAccessor(), context.randomState());
                if (cc.getBlock(31).getFluidState().isEmpty() || !open(cc.getBlock(33)) || !open(cc.getBlock(46))) return Optional.empty();   // 위로도 트여 있어야
            }
            floor = 31;
        } else {
            for (int y = 33; y < 100 && floor < 0; y++) {
                if (col.getBlock(y).isAir() || !col.getBlock(y).getFluidState().isEmpty()) continue;
                boolean clear = true;
                for (int k = 1; k <= 13 && clear; k++) clear = open(col.getBlock(y + k));
                if (clear) floor = y;
            }
            if (floor < 0) return Optional.empty();
        }
        BlockPos center = new BlockPos(x, floor, z);
        int k = this.kind();
        return Optional.of(new GenerationStub(center, b -> b.addPiece(new NorseSitePiece(k, center))));
    }

    public static class Colosseum extends NorseSiteStructure {
        public static final MapCodec<Colosseum> CODEC = simpleCodec(Colosseum::new);
        public Colosseum(StructureSettings s) { super(s); }
        @Override protected int kind() { return NorseSitePiece.COLOSSEUM; }
        @Override public StructureType<?> type() { return NorseRegistry.COLOSSEUM.get(); }
    }

    public static class Temple extends NorseSiteStructure {
        public static final MapCodec<Temple> CODEC = simpleCodec(Temple::new);
        public Temple(StructureSettings s) { super(s); }
        @Override protected int kind() { return NorseSitePiece.TEMPLE; }
        @Override public StructureType<?> type() { return NorseRegistry.ODIN_TEMPLE.get(); }
    }

    public static class Naglfar extends NorseSiteStructure {
        public static final MapCodec<Naglfar> CODEC = simpleCodec(Naglfar::new);
        public Naglfar(StructureSettings s) { super(s); }
        @Override protected int kind() { return NorseSitePiece.NAGLFAR; }
        @Override public StructureType<?> type() { return NorseRegistry.NAGLFAR.get(); }
    }
}
