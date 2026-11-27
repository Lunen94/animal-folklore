package com.example.animalfolklore.norse;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * 네더 북유럽 구조물 셋을 한 조각으로 짓는다 (블록을 직접 놓는다).
 * <ul>
 *   <li>0 콜로세움: 지름 34의 둥근 투기장, 벽마다 아치, 계단식 관중석. 한가운데 토르가 서 있다.</li>
 *   <li>1 신전과 왕좌: 기둥이 늘어선 흑요암·금빛 신전, 안쪽 단 위에 오딘의 왕좌. 슬레이프니르를 탄 오딘이 있다.</li>
 *   <li>2 나글파르: 용암 바다에 뜬 죽은 자의 손발톱(뼈)으로 만든 배, 고물에 나글파르의 키. 헬의 망자가 꼬인다.</li>
 * </ul>
 */
public class NorseSitePiece extends StructurePiece {
    public static final int COLOSSEUM = 0, TEMPLE = 1, NAGLFAR = 2;
    private final BlockPos c;
    private final int kind;

    public NorseSitePiece(int kind, BlockPos center) {
        super(NorseRegistry.SITE_PIECE.get(), 0, box(kind, center));
        this.kind = kind;
        this.c = center;
    }

    public NorseSitePiece(CompoundTag tag) {
        super(NorseRegistry.SITE_PIECE.get(), tag);
        this.kind = tag.getIntOr("Kind", 0);
        this.c = new BlockPos(tag.getIntOr("CX", 0), tag.getIntOr("CY", 0), tag.getIntOr("CZ", 0));
    }

    private static BoundingBox box(int kind, BlockPos c) {
        return switch (kind) {
            case COLOSSEUM -> new BoundingBox(c.getX() - 21, c.getY() - 5, c.getZ() - 21, c.getX() + 21, c.getY() + 13, c.getZ() + 21);
            case TEMPLE -> new BoundingBox(c.getX() - 12, c.getY() - 5, c.getZ() - 17, c.getX() + 12, c.getY() + 16, c.getZ() + 17);
            default -> new BoundingBox(c.getX() - 7, c.getY() - 4, c.getZ() - 19, c.getX() + 7, c.getY() + 16, c.getZ() + 19);
        };
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("Kind", this.kind);
        tag.putInt("CX", this.c.getX());
        tag.putInt("CY", this.c.getY());
        tag.putInt("CZ", this.c.getZ());
    }

    private void set(WorldGenLevel level, BoundingBox chunk, int dx, int dy, int dz, BlockState st) {
        BlockPos p = this.c.offset(dx, dy, dz);
        if (chunk.isInside(p)) level.setBlock(p, st, 2);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random, BoundingBox chunk, ChunkPos chunkPos, BlockPos pivot) {
        switch (this.kind) {
            case COLOSSEUM -> this.colosseum(level, chunk);
            case TEMPLE -> this.temple(level, chunk);
            default -> this.naglfar(level, chunk);
        }
    }

    private static int hash(int x, int z) {
        int h = x * 73428767 ^ z * 912931;
        return ((h * 1103515245 + 12345) >>> 16) & 0xFF;
    }

    private void colosseum(WorldGenLevel level, BoundingBox chunk) {
        BlockState floor = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), wall = Blocks.RED_NETHER_BRICKS.defaultBlockState(),
                base = Blocks.BLACKSTONE.defaultBlockState(), air = Blocks.AIR.defaultBlockState(), seat = Blocks.NETHER_BRICKS.defaultBlockState();
        for (int dx = -21; dx <= 21; dx++) for (int dz = -21; dz <= 21; dz++) {
            double r = Math.sqrt(dx * dx + dz * dz);
            if (r > 21) continue;
            for (int dy = -4; dy <= 0; dy++) this.set(level, chunk, dx, dy, dz, r < 15 && dy == 0 ? (hash(dx, dz) % 9 == 0 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : floor) : base);
            if (r < 15) {
                for (int dy = 1; dy <= 12; dy++) this.set(level, chunk, dx, dy, dz, air);
            } else if (r < 17) {
                double ang = Math.toDegrees(Math.atan2(dz, dx)) + 360;
                boolean arch = (ang % 30) < 7;
                for (int dy = 1; dy <= 9; dy++) this.set(level, chunk, dx, dy, dz, arch && dy <= 4 ? air : wall);
                if (((int) ang) % 30 == 15) this.set(level, chunk, dx, 10, dz, Blocks.SOUL_LANTERN.defaultBlockState());
            } else {
                int h = 2 + (int) ((r - 17) * 1.8);
                for (int dy = 1; dy <= Math.min(h, 9); dy++) this.set(level, chunk, dx, dy, dz, seat);
                for (int dy = Math.min(h, 9) + 1; dy <= 12; dy++) this.set(level, chunk, dx, dy, dz, air);
            }
        }
        this.spawn(level, chunk, NorseRegistry.THOR.get(), 0, 1, 0, null);
    }

    private void temple(WorldGenLevel level, BoundingBox chunk) {
        BlockState floor = Blocks.POLISHED_BLACKSTONE.defaultBlockState(), base = Blocks.BLACKSTONE.defaultBlockState(),
                pillar = Blocks.QUARTZ_PILLAR.defaultBlockState(), gild = Blocks.GILDED_BLACKSTONE.defaultBlockState(),
                roof = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), air = Blocks.AIR.defaultBlockState(), gold = Blocks.GOLD_BLOCK.defaultBlockState();
        for (int dx = -12; dx <= 12; dx++) for (int dz = -17; dz <= 17; dz++) {
            boolean in = Math.abs(dx) <= 10 && Math.abs(dz) <= 15;
            for (int dy = -4; dy <= 0; dy++) this.set(level, chunk, dx, dy, dz, dy == 0 && in ? (Math.abs(dx) <= 1 ? Blocks.RED_NETHER_BRICKS.defaultBlockState() : floor) : base);
            for (int dy = 1; dy <= 15; dy++) {
                BlockState st = air;
                boolean col = in && (Math.abs(dx) == 10 && Math.abs(dz) % 5 == 0);
                if (col && dy <= 10) st = dy == 1 || dy == 10 ? gild : pillar;
                if (in && dy == 11) st = Math.abs(dx) == 10 || Math.abs(dz) == 15 ? gild : roof;
                if (in && dy == 12 && Math.abs(dx) <= 10 - (Math.abs(dz) % 2)) st = Math.abs(dx) <= 2 ? gild : roof;
                this.set(level, chunk, dx, dy, dz, st);
            }
        }
        // 왕좌 단 (안쪽 끝)
        for (int dx = -3; dx <= 3; dx++) for (int dz = -14; dz <= -11; dz++) this.set(level, chunk, dx, 1, dz, gold);
        for (int dx = -2; dx <= 2; dx++) for (int dz = -14; dz <= -12; dz++) this.set(level, chunk, dx, 2, dz, gild);
        this.set(level, chunk, 0, 3, -13, NorseRegistry.ODIN_THRONE.get().defaultBlockState());
        this.set(level, chunk, -1, 3, -14, gild);
        this.set(level, chunk, 1, 3, -14, gild);
        this.set(level, chunk, 0, 4, -14, gild);
        this.set(level, chunk, 0, 5, -14, Blocks.SHROOMLIGHT.defaultBlockState());
        for (int dz : new int[]{-8, -2, 4, 10}) {
            this.set(level, chunk, -6, 1, dz, Blocks.SOUL_CAMPFIRE.defaultBlockState());
            this.set(level, chunk, 6, 1, dz, Blocks.SOUL_CAMPFIRE.defaultBlockState());
        }
        this.spawn(level, chunk, NorseRegistry.SLEIPNIR.get(), 0, 1, 4, NorseRegistry.ODIN.get());
    }

    private void naglfar(WorldGenLevel level, BoundingBox chunk) {
        BlockState hull = Blocks.BONE_BLOCK.defaultBlockState(), deck = Blocks.MUD_BRICKS.defaultBlockState(),
                rail = Blocks.NETHER_BRICK_FENCE.defaultBlockState(), air = Blocks.AIR.defaultBlockState(), mast = Blocks.POLISHED_BASALT.defaultBlockState();
        for (int dz = -18; dz <= 18; dz++) {
            double t = dz / 18.0;
            int half = (int) Math.round(6 * Math.sqrt(Math.max(0, 1 - t * t)));
            for (int dx = -half; dx <= half; dx++) {
                for (int dy = -3; dy <= 0; dy++) {
                    int w = (int) Math.round(half * (1 + dy * 0.18));
                    if (Math.abs(dx) <= w) this.set(level, chunk, dx, dy, dz, hull);
                }
                this.set(level, chunk, dx, 1, dz, Math.abs(dx) == half ? hull : deck);
                for (int dy = 2; dy <= 14; dy++) this.set(level, chunk, dx, dy, dz, air);
                if (Math.abs(dx) == half) {
                    this.set(level, chunk, dx, 2, dz, rail);
                    if (hash(dx, dz) % 4 == 0) this.set(level, chunk, dx, 3, dz, Blocks.POINTED_DRIPSTONE.defaultBlockState());   // 삐죽삐죽한 손발톱
                }
            }
        }
        for (int dy = 2; dy <= 13; dy++) {
            this.set(level, chunk, 0, dy, -4, mast);
            if (dy >= 6) this.set(level, chunk, 0, dy, 5, mast);
        }
        for (int dx = -4; dx <= 4; dx++) for (int dy = 7; dy <= 12; dy++) this.set(level, chunk, dx, dy, -3, Blocks.BLACK_WOOL.defaultBlockState());
        // 뱃머리·고물 장식과 키
        for (int dy = 1; dy <= 4; dy++) this.set(level, chunk, 0, dy, -18, hull);
        this.set(level, chunk, 0, 5, -18, Blocks.SKELETON_SKULL.defaultBlockState());
        this.set(level, chunk, 0, 2, 13, NorseRegistry.NAGLFAR_HELM.get().defaultBlockState());
        this.set(level, chunk, 0, 2, 14, Blocks.SOUL_LANTERN.defaultBlockState());
        for (int i = 0; i < 3; i++) this.spawn(level, chunk, NorseRegistry.HEL_DEAD.get(), i * 2 - 2, 2, -8 + i * 6, null);
    }

    private void spawn(WorldGenLevel level, BoundingBox chunk, net.minecraft.world.entity.EntityType<? extends Mob> type, int dx, int dy, int dz,
                       net.minecraft.world.entity.@org.jspecify.annotations.Nullable EntityType<? extends Mob> rider) {
        BlockPos p = this.c.offset(dx, dy, dz);
        if (!chunk.isInside(p)) return;
        Mob m = type.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
        if (m == null) return;
        m.snapTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 180.0f, 0);
        m.setPersistenceRequired();
        if (rider != null) {
            Mob r = rider.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (r != null) {
                r.snapTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 180.0f, 0);
                r.setPersistenceRequired();
                r.startRiding(m, true);
            }
        }
        level.addFreshEntityWithPassengers(m);
    }
}
