package com.example.animalfolklore.norse.dvergr;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/**
 * 드베르그 대장장이 마을 (네더 지하): 네 방향 가운데 입구 앞이 트인 동굴이고 마을 자리는 바위인 쪽을 골라, 동굴 벽을 파고 들어간다.
 * 크기는 소형 50% · 중형 35% · 대형 15%. 배치는 {@link VillagePlan}, 짓기는 {@link DvergrVillagePiece}.
 */
public class DvergrVillageStructure extends Structure {
    public static final MapCodec<DvergrVillageStructure> CODEC = simpleCodec(DvergrVillageStructure::new);
    private static final int ROOF = 121;

    public DvergrVillageStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
        int roll = ctx.random().nextInt(100);
        int size = roll < 50 ? VillagePlan.SMALL : roll < 85 ? VillagePlan.MEDIUM : VillagePlan.LARGE;
        long seed = ctx.random().nextLong();
        VillagePlan plan = DvergrVillagePiece.plan(size, seed);
        BlockPos mid = new BlockPos(ctx.chunkPos().getMiddleBlockX(), 0, ctx.chunkPos().getMiddleBlockZ());
        int first = ctx.random().nextInt(4), best = -1;
        BlockPos bestAt = null;
        Rotation bestRot = Rotation.NONE;
        for (int i = 0; i < 4; i++) {
            Rotation rot = Rotation.values()[(first + i) % 4];
            BlockPos o = mid.subtract(new BlockPos(0, 0, -(plan.minV + plan.maxV) / 2).rotate(rot));
            BlockPos door = o.offset(new BlockPos(0, 0, -(plan.minV - 1)).rotate(rot));
            NoiseColumn col = this.column(ctx, door);
            NoiseColumn[] in = null;
            for (int y = 34; y <= ROOF - plan.maxY; y++) {
                if (!solid(col, y)) continue;
                boolean open = true;
                for (int k = 1; k <= 5 && open; k++) open = col.getBlock(y + k).isAir();
                if (!open) continue;
                if (in == null) {
                    in = new NoiseColumn[5];
                    for (int k = 0; k < 5; k++) {
                        int v = plan.villageEnd * (k + 1) / 5, x = (k % 2 == 0 ? 1 : -1) * plan.half / 2;
                        in[k] = this.column(ctx, o.offset(new BlockPos(x, 0, -v).rotate(rot)));
                    }
                }
                int rock = 0;
                for (NoiseColumn c : in) for (int k = 2; k <= plan.maxY; k += 4) if (solid(c, y + k)) rock++;
                if (rock > best) {
                    best = rock;
                    bestAt = new BlockPos(o.getX(), y, o.getZ());
                    bestRot = rot;
                }
            }
        }
        if (bestAt == null) return Optional.empty();
        BlockPos at = bestAt;
        Rotation rot = bestRot;
        return Optional.of(new GenerationStub(new BlockPos(mid.getX(), at.getY() + 1, mid.getZ()), b -> b.addPiece(new DvergrVillagePiece(at, rot, size, seed))));
    }

    private NoiseColumn column(GenerationContext ctx, BlockPos p) {
        return ctx.chunkGenerator().getBaseColumn(p.getX(), p.getZ(), ctx.heightAccessor(), ctx.randomState());
    }

    private static boolean solid(NoiseColumn c, int y) {
        var s = c.getBlock(y);
        return !s.isAir() && s.getFluidState().isEmpty();
    }

    @Override
    public StructureType<?> type() {
        return DvergrRegistry.VILLAGE.get();
    }
}
