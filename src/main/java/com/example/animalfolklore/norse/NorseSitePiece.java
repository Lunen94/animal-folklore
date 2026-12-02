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
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * 네더 북유럽 구조물 셋을 한 조각으로 짓는다 (블록을 직접 놓는다).
 * <ul>
 *   <li>0 콜로세움: 지름 43의 둥근 투기장, 아치창이 열린 바깥벽, 계단식 관중석, 네 곳의 문. 한가운데 토르가 서 있다.</li>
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
            case COLOSSEUM -> new BoundingBox(c.getX() - 21, c.getY() - 5, c.getZ() - 21, c.getX() + 21, c.getY() + 17, c.getZ() + 21);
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

    private static Direction outward(int dx, int dz) {
        return Math.abs(dx) >= Math.abs(dz) ? (dx >= 0 ? Direction.EAST : Direction.WEST) : (dz >= 0 ? Direction.SOUTH : Direction.NORTH);
    }

    private BlockState floorAt(int dx, int dz, double r) {
        if (r <= 2.7) return Blocks.GILDED_BLACKSTONE.defaultBlockState();
        if ((r >= 10 && r < 11) || (r >= 6 && r < 6.8)) return Blocks.RED_NETHER_BRICKS.defaultBlockState();
        if ((dx == 0 || dz == 0) && r < 10) return Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
        return hash(dx, dz) % 9 == 0 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
    }

    /**
     * 콜로세움: 가운데 둥근 모래판(여기선 검은 돌판, 붉은 고리와 금빛 중심), 낮은 담(단상), 바깥으로 오를수록 높아지는 계단식 관중석,
     * 맨 위 둘레길, 아치창이 열린 두꺼운 바깥벽과 성가퀴. 동서남북 네 곳에 문이 뚫려 있고, 판 안쪽에는 번개 기둥 넷과 횃불 기둥 여덟이 선다.
     */
    private void colosseum(WorldGenLevel level, BoundingBox chunk) {
        BlockState pbb = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), base = Blocks.BLACKSTONE.defaultBlockState(),
                air = Blocks.AIR.defaultBlockState(), seatFill = Blocks.NETHER_BRICKS.defaultBlockState(),
                chiseled = Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState(), gild = Blocks.GILDED_BLACKSTONE.defaultBlockState();
        BlockState seat = Blocks.RED_NETHER_BRICK_STAIRS.defaultBlockState(), aisle = Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState();
        for (int dx = -21; dx <= 21; dx++) for (int dz = -21; dz <= 21; dz++) {
            double r = Math.sqrt(dx * dx + dz * dz);
            if (r > 21.5) continue;
            boolean gateX = Math.abs(dz) <= 2 && Math.abs(dx) >= 12, gateZ = Math.abs(dx) <= 2 && Math.abs(dz) >= 12, gate = gateX || gateZ;
            int perp = gateX ? Math.abs(dz) : Math.abs(dx);
            for (int dy = -4; dy <= -1; dy++) this.set(level, chunk, dx, dy, dz, base);
            this.set(level, chunk, dx, 0, dz, r <= 11.5 ? this.floorAt(dx, dz, r) : (gate ? pbb : base));
            int top = 0;
            if (r <= 11.5) {
                top = 0;
            } else if (r <= 12.5) {                                                   // 단상 (담)
                if (!gate) {
                    for (int dy = 1; dy <= 3; dy++) this.set(level, chunk, dx, dy, dz, pbb);
                    this.set(level, chunk, dx, 4, dz, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB.defaultBlockState());
                    top = 4;
                }
            } else if (r <= 18.5) {                                                   // 계단식 관중석
                int h = 4 + (int) (r - 12.5);
                if (gate && r < 16.5) {
                    top = 0;                                                          // 앞쪽은 하늘이 열린 통로
                } else {
                    int from = gate ? 7 : 1;
                    for (int dy = from; dy < h; dy++) this.set(level, chunk, dx, dy, dz, seatFill);
                    this.set(level, chunk, dx, h, dz, (perp <= 1 ? aisle : seat).setValue(StairBlock.FACING, outward(dx, dz)));
                    top = h;
                }
            } else if (r <= 19.5) {                                                   // 맨 위 둘레길
                for (int dy = gate ? 7 : 1; dy <= 9; dy++) this.set(level, chunk, dx, dy, dz, pbb);
                top = 9;
            } else {                                                                  // 바깥벽
                double ang = (Math.toDegrees(Math.atan2(dz, dx)) + 360) % 360, off = ang % 22.5, half = Math.toDegrees(1.5 / r);
                boolean win = !gate && Math.abs(off - 11.25) <= half;
                boolean win2 = !gate && Math.abs(off - 11.25) <= Math.toDegrees(0.6 / r);
                boolean pier = !gate && (off < Math.toDegrees(0.8 / r) || off > 22.5 - Math.toDegrees(0.8 / r));
                for (int dy = 1; dy <= 13; dy++) {
                    BlockState st = pbb;
                    if (gate) {
                        if (dy <= 6 && perp <= 2) st = air;
                        else if (dy <= 6 && perp == 3) st = chiseled;
                        else if (dy == 7 && perp <= 3) st = gild;
                    } else {
                        if ((dy == 10 || dy == 11) && win) st = air;
                        else if (dy == 12 && win2) st = air;
                        else if (dy == 13 && win) st = chiseled;
                        else if (pier && dy >= 9 && dy <= 12) st = chiseled;
                    }
                    this.set(level, chunk, dx, dy, dz, st);
                }
                if ((dx + dz) % 2 == 0) this.set(level, chunk, dx, 14, dz, Blocks.NETHER_BRICK_FENCE.defaultBlockState());     // 성가퀴
                if (pier && r > 20 && r < 21) this.set(level, chunk, dx, 14, dz, Blocks.SOUL_LANTERN.defaultBlockState());
                top = 14;
            }
            for (int dy = top + 1; dy <= 16; dy++) {
                if (gate && r >= 19.5 && dy <= 6) continue;
                if (dy <= 13 && r > 19.5 && top == 14) continue;
                this.set(level, chunk, dx, dy, dz, air);
            }
        }
        // 문 위에 매단 영혼 등불
        for (int[] g : new int[][]{{20, 0}, {-20, 0}, {0, 20}, {0, -20}})
            this.set(level, chunk, g[0], 6, g[1], Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        // 단상 위 횃불 기둥 여덟
        for (int k = 0; k < 8; k++) {
            double a = Math.toRadians(22.5 + k * 45);
            int x = (int) Math.round(12 * Math.cos(a)), z = (int) Math.round(12 * Math.sin(a));
            this.set(level, chunk, x, 4, z, pbb);
            this.set(level, chunk, x, 5, z, Blocks.NETHER_BRICK_FENCE.defaultBlockState());
            this.set(level, chunk, x, 6, z, Blocks.SOUL_CAMPFIRE.defaultBlockState());
        }
        // 판 안쪽 번개 기둥 넷
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) {
            for (int dy = 1; dy <= 5; dy++) this.set(level, chunk, sx * 7, dy, sz * 7, chiseled);
            this.set(level, chunk, sx * 7, 6, sz * 7, Blocks.LIGHTNING_ROD.defaultBlockState());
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
        this.spawn(level, chunk, NorseRegistry.ODIN.get(), 0, 1, 4, null);
        this.spawn(level, chunk, NorseRegistry.SLEIPNIR.get(), 4, 1, 6, null);   // 오딘 곁에 따로 서 있다가 2단계에 불려 온다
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
        this.spawn(level, chunk, NorseRegistry.HRYMR.get(), 0, 2, 9, null);   // 선장 흐림 (키 곁, 악마 둘이 따라 나온다)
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
                r.startRiding(m);
            }
        }
        level.addFreshEntityWithPassengers(m);
    }
}
