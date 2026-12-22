package com.example.animalfolklore.norse.dvergr;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.norse.DvergrEntity;
import com.example.animalfolklore.norse.NorseRegistry;
import java.lang.ref.SoftReference;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import org.jspecify.annotations.Nullable;

/** {@link VillagePlan}을 월드에 옮기는 조각 하나 (마을 + 통로 + 파프니르 굴). 계획의 v(깊이)는 돌리기 전 북쪽(-z). */
public class DvergrVillagePiece extends StructurePiece {
    private static final Map<Long, SoftReference<VillagePlan>> PLANS = new ConcurrentHashMap<>();
    private final BlockPos origin;
    private final Rotation rot;
    private final int size;
    private final long seed;

    public DvergrVillagePiece(BlockPos origin, Rotation rot, int size, long seed) {
        super(DvergrRegistry.VILLAGE_PIECE.get(), 0, box(origin, rot, plan(size, seed)));
        this.origin = origin;
        this.rot = rot;
        this.size = size;
        this.seed = seed;
    }

    public DvergrVillagePiece(CompoundTag tag) {
        super(DvergrRegistry.VILLAGE_PIECE.get(), tag);
        this.origin = new BlockPos(tag.getIntOr("OX", 0), tag.getIntOr("OY", 0), tag.getIntOr("OZ", 0));
        this.rot = Rotation.values()[tag.getIntOr("Turn", 0) & 3];
        this.size = Math.max(0, Math.min(2, tag.getIntOr("Size", 0)));
        this.seed = tag.getLongOr("Plan", 0L);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OX", this.origin.getX());
        tag.putInt("OY", this.origin.getY());
        tag.putInt("OZ", this.origin.getZ());
        tag.putInt("Turn", this.rot.ordinal());
        tag.putInt("Size", this.size);
        tag.putLong("Plan", this.seed);
    }

    /** 마을 번호: 첫 바닥 자리 (한 차원 안에서 겹치지 않는다). */
    public long key() {
        return this.origin.asLong();
    }

    static VillagePlan plan(int size, long seed) {
        long key = seed * 3 + size;
        SoftReference<VillagePlan> ref = PLANS.get(key);
        VillagePlan p = ref == null ? null : ref.get();
        if (p == null) {
            if (PLANS.size() > 24) PLANS.clear();
            p = new VillagePlan(size, seed);
            PLANS.put(key, new SoftReference<>(p));
        }
        return p;
    }

    public VillagePlan plan() {
        return plan(this.size, this.seed);
    }

    private static BoundingBox box(BlockPos o, Rotation rot, VillagePlan p) {
        return BoundingBox.fromCorners(o.offset(new BlockPos(p.minX, p.minY, -p.maxV).rotate(rot)), o.offset(new BlockPos(p.maxX, p.maxY, -p.minV).rotate(rot)));
    }

    public BlockPos world(int x, int y, int v) {
        return this.origin.offset(new BlockPos(x, y, -v).rotate(this.rot));
    }

    /** 월드 자리 → 계획 자리 (z 자리에 v). */
    private BlockPos local(BlockPos p) {
        Rotation back = this.rot == Rotation.CLOCKWISE_90 ? Rotation.COUNTERCLOCKWISE_90 : this.rot == Rotation.COUNTERCLOCKWISE_90 ? Rotation.CLOCKWISE_90 : this.rot;
        BlockPos l = p.subtract(this.origin).rotate(back);
        return new BlockPos(l.getX(), l.getY(), -l.getZ());
    }

    /** 마을 상자인가 (파프니르 굴의 상자는 아니다). */
    public boolean isVillageChest(BlockPos p) {
        BlockPos l = this.local(p);
        for (VillagePlan.Spot c : this.plan().chests) if (c.what().equals("dvergr_village") && c.x() == l.getX() && c.y() == l.getY() && c.v() == l.getZ()) return true;
        return false;
    }

    /** 처음부터 마을에 쌓여 있던 금속 블록 자리면 그 블록 이름, 아니면 null. */
    public @Nullable String storedMetal(BlockPos p) {
        BlockPos l = this.local(p);
        VillagePlan plan = this.plan();
        if (l.getZ() > plan.villageEnd) return null;
        String s = plan.get(l.getX(), l.getY(), l.getZ());
        return s.equals("iron_block") || s.equals("gold_block") || s.equals("copper_block") ? s : null;
    }

    private static BlockState[] states(VillagePlan plan, Rotation rot) {
        BlockState[] out = new BlockState[plan.palette.size()];
        for (int i = 0; i < out.length; i++) {
            String s = plan.palette.get(i);
            if (s.isEmpty() || s.equals(VillagePlan.SHELL)) continue;
            try {
                out[i] = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK, "minecraft:" + s, false).blockState().rotate(rot);
            } catch (Exception e) {
                AnimalFolklore.LOGGER.error("Dvergr village: bad block state {}", s, e);
                out[i] = Blocks.BLACKSTONE.defaultBlockState();
            }
        }
        return out;
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random, BoundingBox chunk, ChunkPos chunkPos, BlockPos pivot) {
        VillagePlan plan = this.plan();
        BlockState[] states = states(plan, this.rot);
        BlockState fillState = Blocks.NETHERRACK.defaultBlockState();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        BoundingBox b = this.boundingBox;
        for (int x = Math.max(chunk.minX(), b.minX()); x <= Math.min(chunk.maxX(), b.maxX()); x++)
            for (int z = Math.max(chunk.minZ(), b.minZ()); z <= Math.min(chunk.maxZ(), b.maxZ()); z++) {
                BlockPos l = this.local(p.set(x, this.origin.getY(), z));
                for (int y = Math.max(chunk.minY(), b.minY()); y <= Math.min(chunk.maxY(), b.maxY()); y++) {
                    int id = plan.id(l.getX(), y - this.origin.getY(), l.getZ());
                    if (id == 0) continue;
                    p.set(x, y, z);
                    BlockState st = states[id];
                    if (st == null) {                                          // 껍데기: 비었거나 용암일 때만 바위로 메운다
                        BlockState now = level.getBlockState(p);
                        if (now.isAir() || !now.getFluidState().isEmpty()) level.setBlock(p, fillState, Block.UPDATE_CLIENTS);
                        continue;
                    }
                    level.setBlock(p, st, Block.UPDATE_CLIENTS);
                    if (st.getBlock() instanceof WallBlock || st.getBlock() instanceof CrossCollisionBlock) level.getChunk(p).markPosForPostprocessing(p.immutable());
                }
            }
        for (VillagePlan.Spot c : plan.chests) {
            BlockPos at = this.world(c.x(), c.y(), c.v());
            if (chunk.isInside(at) && level.getBlockEntity(at) instanceof RandomizableContainerBlockEntity box)
                box.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, AnimalFolklore.id("chests/" + c.what())), random.nextLong());
        }
        long village = this.key();
        for (VillagePlan.Spot f : plan.folk) {
            BlockPos at = this.world(f.x(), f.y(), f.v());
            if (!chunk.isInside(at)) continue;
            DvergrEntity d = NorseRegistry.DVERGR.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (d == null) continue;
            d.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextFloat() * 360.0f, 0.0f);
            d.settle(village, at);
            level.addFreshEntityWithPassengers(d);
        }
        BlockPos lair = this.world(plan.fafnir.x(), plan.fafnir.y(), plan.fafnir.v());
        if (chunk.isInside(lair)) {
            FafnirEntity f = DvergrRegistry.FAFNIR.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (f != null) {
                f.snapTo(lair.getX() + 0.5, lair.getY(), lair.getZ() + 0.5, this.rot.rotate(net.minecraft.core.Direction.SOUTH).toYRot(), 0.0f);
                f.settle(village, lair);
                level.addFreshEntityWithPassengers(f);
            }
        }
    }
}
