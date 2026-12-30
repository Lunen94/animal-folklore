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
 *   <li>2 나글파르 항구: 용암 바다에 떠 있는 길이 약 95의 뼈 배와, 그 남쪽 부두 광장. 광장에선 글레이프니르에 묶인 펜리르가 지키고(이기면 뼈 다리가
 *       배로 이어진다), 갑판에선 헬이 지키고(이기면 승강구가 열린다), 배 안 선창에서 로키가 기다린다. 다리·승강구는 {@link NaglfarGateBlock} 이 연다.</li>
 * </ul>
 */
public class NorseSitePiece extends StructurePiece {
    public static final int COLOSSEUM = 0, TEMPLE = 1, NAGLFAR = 2;
    private final BlockPos c;
    private final int kind;
    /** 2026-12-30: 판을 지름 23 → 40 으로 넓힌 콜로세움. 예전에 만들어지기 시작한 것은 예전 크기로 이어 짓는다. */
    private final boolean big;
    private static final double WIDER = 8.5;

    public NorseSitePiece(int kind, BlockPos center) {
        super(NorseRegistry.SITE_PIECE.get(), 0, box(kind, center));
        this.kind = kind;
        this.c = center;
        this.big = kind == COLOSSEUM;
    }

    public NorseSitePiece(CompoundTag tag) {
        super(NorseRegistry.SITE_PIECE.get(), tag);
        this.kind = tag.getIntOr("Kind", 0);
        this.c = new BlockPos(tag.getIntOr("CX", 0), tag.getIntOr("CY", 0), tag.getIntOr("CZ", 0));
        this.big = tag.getBooleanOr("Big", false);
    }

    private static BoundingBox box(int kind, BlockPos c) {
        return switch (kind) {
            case COLOSSEUM -> new BoundingBox(c.getX() - 30, c.getY() - 5, c.getZ() - 30, c.getX() + 30, c.getY() + 17, c.getZ() + 30);
            case TEMPLE -> new BoundingBox(c.getX() - 12, c.getY() - 5, c.getZ() - 17, c.getX() + 12, c.getY() + 16, c.getZ() + 17);
            default -> new BoundingBox(c.getX() - 52, c.getY() - 10, c.getZ() - 20, c.getX() + 52, c.getY() + 38, c.getZ() + 82);
        };
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("Kind", this.kind);
        tag.putInt("CX", this.c.getX());
        tag.putInt("CY", this.c.getY());
        tag.putInt("CZ", this.c.getZ());
        tag.putBoolean("Big", this.big);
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
        if ((r >= 18 && r < 19) || (r >= 10 && r < 11) || (r >= 6 && r < 6.8)) return Blocks.RED_NETHER_BRICKS.defaultBlockState();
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
        int reach = this.big ? 30 : 21, door = this.big ? 20 : 12;
        double step = this.big ? 15.0 : 22.5;
        for (int dx = -reach; dx <= reach; dx++) for (int dz = -reach; dz <= reach; dz++) {
            double far = Math.sqrt(dx * dx + dz * dz);
            double r = !this.big ? far : far <= 11.5 + WIDER ? Math.min(far, 11.5) : far - WIDER;   // 관중석과 벽은 모양 그대로 바깥으로 민다
            if (r > 21.5) continue;
            boolean gateX = Math.abs(dz) <= 2 && Math.abs(dx) >= door, gateZ = Math.abs(dx) <= 2 && Math.abs(dz) >= door, gate = gateX || gateZ;
            int perp = gateX ? Math.abs(dz) : Math.abs(dx);
            for (int dy = -4; dy <= -1; dy++) this.set(level, chunk, dx, dy, dz, base);
            this.set(level, chunk, dx, 0, dz, r <= 11.5 ? this.floorAt(dx, dz, far) : (gate ? pbb : base));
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
                double ang = (Math.toDegrees(Math.atan2(dz, dx)) + 360) % 360, off = ang % step, half = Math.toDegrees(1.5 / far);
                boolean win = !gate && Math.abs(off - step / 2) <= half;
                boolean win2 = !gate && Math.abs(off - step / 2) <= Math.toDegrees(0.6 / far);
                boolean pier = !gate && (off < Math.toDegrees(0.8 / far) || off > step - Math.toDegrees(0.8 / far));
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
        int hang = this.big ? 29 : 20;
        for (int[] g : new int[][]{{hang, 0}, {-hang, 0}, {0, hang}, {0, -hang}})
            this.set(level, chunk, g[0], 6, g[1], Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        // 단상 위 횃불 기둥 여덟
        double wall = this.big ? 20.6 : 12;
        for (int k = 0; k < 8; k++) {
            double a = Math.toRadians(22.5 + k * 45);
            int x = (int) Math.round(wall * Math.cos(a)), z = (int) Math.round(wall * Math.sin(a));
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

    // ================================================================== 나글파르 항구
    /** 갑판 높이(용암 낯 기준), 선창 바닥, 용골, 승강구 x, 광장 가운데 z, 광장 반폭, 다리 시작 z. */
    public static final int DECK = 12, HOLD = -4, KEEL = -8, HATCH_X = 21, PLAZA_Z = 50, PLAZA_R = 20, BRIDGE_Z = 29;
    /** 보금자리 돌 자리 (배 가운데 기준). */
    public static final BlockPos FENRIR_DEN = new BlockPos(0, 2, PLAZA_Z), HEL_DEN = new BlockPos(-12, DECK, 0), LOKI_DEN = new BlockPos(-20, HOLD, 0);
    /** 문 블록 자리: 0 다리(광장 바닥 속), 1 승강구(선체 바닥 속). */
    public static final BlockPos GATE_BRIDGE = new BlockPos(0, 1, 31), GATE_HATCH = new BlockPos(0, -6, 0);

    /** 갑판 높이에서 배의 반폭 (+x 가 뱃머리, 뾰족; -x 가 고물, 뭉툭). 배 밖이면 -1. */
    static double beam(int x) {
        if (x > 46 || x < -46) return -1;
        double t = Math.abs(x) / 46.0;
        return x >= 0 ? 15 * Math.sqrt(1 - t * t) : 15 * Math.pow(1 - Math.pow(t, 3), 0.5);
    }

    /** 높이 dy 에서의 반폭 (아래로 갈수록 좁아진다). */
    static double beam(int x, int dy) {
        double w = beam(x);
        if (w < 0) return -1;
        if (dy >= 4) return w;
        return w * (0.45 + 0.55 * (dy - KEEL) / (4.0 - KEEL));
    }

    private void naglfar(WorldGenLevel level, BoundingBox chunk) {
        BlockState hull = Blocks.BONE_BLOCK.defaultBlockState(), deck = Blocks.MUD_BRICKS.defaultBlockState(), air = Blocks.AIR.defaultBlockState(),
                rail = Blocks.NETHER_BRICK_FENCE.defaultBlockState(), mast = Blocks.POLISHED_BASALT.defaultBlockState(),
                floor = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), seal = Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
        // 1) 선체: 뼈 껍데기, 아래는 채우고, 가운데는 비운 선창, 위는 갑판과 손발톱 난간
        for (int x = -46; x <= 46; x++) {
            double w0 = beam(x);
            if (w0 < 0) continue;
            for (int z = -16; z <= 16; z++) {
                if (Math.abs(z) > w0 + 0.5) continue;
                for (int dy = KEEL; dy <= DECK + 2; dy++) {
                    double w = beam(x, dy);
                    if (Math.abs(z) > w + 0.5) { if (dy > 0) this.set(level, chunk, x, dy, z, air); continue; }
                    boolean edge = Math.abs(z) > w - 1.5;
                    boolean hold = Math.abs(x) <= 38 && dy > HOLD && dy < DECK && Math.abs(z) <= w - 2;
                    BlockState st;
                    if (dy == DECK) st = edge ? hull : deck;
                    else if (dy == DECK + 1) st = edge ? rail : air;
                    else if (dy == DECK + 2) st = edge && hash(x, z) % 5 == 0 ? Blocks.POINTED_DRIPSTONE.defaultBlockState() : air;   // 삐죽한 손발톱
                    else if (hold) st = air;
                    else if (dy == HOLD && Math.abs(x) <= 38 && !edge) st = floor;
                    else st = hull;
                    if (hold && Math.abs(z) >= w - 3 && Math.floorMod(x, 8) == 0) st = hull;          // 선창 갈비뼈
                    this.set(level, chunk, x, dy, z, st);
                }
            }
        }
        // 난간 틈 (다리가 닿는 남쪽 가운데)
        for (int x = -2; x <= 2; x++) for (int z = 13; z <= 16; z++) { this.set(level, chunk, x, DECK + 1, z, air); this.set(level, chunk, x, DECK + 2, z, air); }
        // 2) 돛대 셋과 검은 돛 (돛대는 선창 바닥부터 솟는다)
        for (int mx : new int[]{-34, 0, 40}) {
            int top = mx == 0 ? DECK + 24 : DECK + 18;
            for (int dy = HOLD + 1; dy <= top; dy++) this.set(level, chunk, mx, dy, 0, mast);
            int half = mx == 40 ? 6 : 10;
            for (int z = -half; z <= half; z++) for (int dy = DECK + 6; dy <= top - 2; dy++) {
                if (Math.abs(z) == half && (dy + z) % 3 == 0) continue;                                    // 찢어진 돛 가장자리
                this.set(level, chunk, mx + 1, dy, z, Blocks.BLACK_WOOL.defaultBlockState());
            }
            for (int z = -half - 1; z <= half + 1; z++) this.set(level, chunk, mx + 1, top - 1, z, mast);   // 활대
        }
        // 3) 뱃머리 장식과 고물의 키
        for (int dy = DECK; dy <= DECK + 7; dy++) this.set(level, chunk, 46, dy, 0, hull);
        this.set(level, chunk, 46, DECK + 8, 0, Blocks.WITHER_SKELETON_SKULL.defaultBlockState());
        this.set(level, chunk, -40, DECK + 1, 0, NorseRegistry.NAGLFAR_HELM.get().defaultBlockState());
        this.set(level, chunk, -40, DECK + 2, 0, Blocks.SOUL_LANTERN.defaultBlockState());
        // 4) 선창: 매달린 영혼 등불, 승강구 밑에서 내려오는 계단
        for (int x = -32; x <= 32; x += 8) for (int z : new int[]{-6, 6}) {
            this.set(level, chunk, x, DECK - 1, z, Blocks.IRON_CHAIN.defaultBlockState());
            this.set(level, chunk, x, DECK - 2, z, Blocks.SOUL_LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
        }
        BlockState stair = Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST);
        for (int i = 0; i <= 14; i++) {
            int x = HATCH_X + i, dy = DECK - 1 - i;
            for (int z = -1; z <= 1; z++) {
                this.set(level, chunk, x, dy, z, stair);
                for (int k = dy - 1; k > HOLD; k--) this.set(level, chunk, x, k, z, floor);
            }
        }
        for (int x = HATCH_X; x <= HATCH_X + 2; x++) for (int z = -1; z <= 1; z++) this.set(level, chunk, x, DECK, z, seal);   // 닫힌 승강구
        // 5) 부두 광장: 용암에서 솟은 현무암 기둥 위 검은 돌판, 둘레에 영혼 등불, 남쪽으로 짧은 잔교
        for (int x = -PLAZA_R; x <= PLAZA_R; x++) for (int z = PLAZA_Z - PLAZA_R; z <= PLAZA_Z + PLAZA_R; z++) {
            boolean pier = Math.abs(x) <= 2 && z > PLAZA_Z + PLAZA_R - 1;
            boolean edge = Math.abs(x) == PLAZA_R || z == PLAZA_Z - PLAZA_R || z == PLAZA_Z + PLAZA_R;
            for (int dy = 0; dy <= 2; dy++) this.set(level, chunk, x, dy, z, dy == 2 ? (edge ? Blocks.POLISHED_BLACKSTONE.defaultBlockState()
                    : hash(x, z) % 7 == 0 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : floor) : Blocks.BLACKSTONE.defaultBlockState());
            for (int dy = 3; dy <= 24; dy++) this.set(level, chunk, x, dy, z, air);
            if (Math.floorMod(x, 8) == 4 && Math.floorMod(z - PLAZA_Z, 8) == 4) for (int dy = -6; dy < 0; dy++) this.set(level, chunk, x, dy, z, Blocks.BASALT.defaultBlockState());
            if (edge && !pier && (x + z) % 6 == 0) {
                this.set(level, chunk, x, 3, z, Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState());
                this.set(level, chunk, x, 4, z, Blocks.SOUL_LANTERN.defaultBlockState());
            }
        }
        for (int x = -2; x <= 2; x++) for (int z = PLAZA_Z + PLAZA_R + 1; z <= PLAZA_Z + PLAZA_R + 10; z++) {
            this.set(level, chunk, x, 2, z, Math.abs(x) == 2 ? hull : floor);
            for (int dy = -6; dy < 2; dy++) if (Math.abs(x) == 2 && z % 4 == 0) this.set(level, chunk, x, dy, z, Blocks.BASALT.defaultBlockState());
        }
        // 펜리르를 묶은 글레이프니르: 네 기둥에서 가운데로 뻗은 사슬
        for (int i = 0; i < 4; i++) {
            int ax = i == 0 ? 1 : i == 1 ? -1 : 0, az = i == 2 ? 1 : i == 3 ? -1 : 0;
            int px = ax * 14, pz = PLAZA_Z + az * 14;
            for (int ox = -1; ox <= 1; ox++) for (int oz = -1; oz <= 1; oz++) for (int dy = 3; dy <= 18; dy++)
                this.set(level, chunk, px + ox, dy, pz + oz, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            this.set(level, chunk, px, 19, pz, Blocks.SOUL_LANTERN.defaultBlockState());
            BlockState chain = Blocks.IRON_CHAIN.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS,
                    ax != 0 ? Direction.Axis.X : Direction.Axis.Z);
            for (int d = 4; d <= 12; d++) for (int h : new int[]{7, 12}) this.set(level, chunk, ax * d, h, PLAZA_Z + az * d, chain);
        }
        // 6) 보금자리 돌 셋과 문 블록 둘
        BlockState den = com.example.animalfolklore.midboss.MidbossRegistry.DEN_STONE.get().defaultBlockState();
        this.set(level, chunk, FENRIR_DEN.getX(), FENRIR_DEN.getY(), FENRIR_DEN.getZ(), den.setValue(com.example.animalfolklore.midboss.Den.KIND, 8));
        this.set(level, chunk, HEL_DEN.getX(), HEL_DEN.getY(), HEL_DEN.getZ(), den.setValue(com.example.animalfolklore.midboss.Den.KIND, 9));
        this.set(level, chunk, LOKI_DEN.getX(), LOKI_DEN.getY(), LOKI_DEN.getZ(), den.setValue(com.example.animalfolklore.midboss.Den.KIND, 10));
        this.set(level, chunk, GATE_BRIDGE.getX(), GATE_BRIDGE.getY(), GATE_BRIDGE.getZ(), NorseRegistry.NAGLFAR_GATE.get().defaultBlockState().setValue(NaglfarGateBlock.GATE, 0));
        this.set(level, chunk, GATE_HATCH.getX(), GATE_HATCH.getY(), GATE_HATCH.getZ(), NorseRegistry.NAGLFAR_GATE.get().defaultBlockState().setValue(NaglfarGateBlock.GATE, 1));
    }

    /** 다리를 놓거나 걷는다 (광장 북쪽 끝에서 갑판까지 너비 5: 계단 10단 + 평평한 4칸, 양옆 난간). c = 배 가운데. */
    public static void bridge(net.minecraft.server.level.ServerLevel level, BlockPos c, boolean open) {
        BlockState air = Blocks.AIR.defaultBlockState(), bone = Blocks.BONE_BLOCK.defaultBlockState(), rail = Blocks.NETHER_BRICK_FENCE.defaultBlockState();
        BlockState step = Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
        for (int k = 0; k <= 13; k++) {
            int z = BRIDGE_Z - k, y = k <= 9 ? 3 + k : DECK;
            for (int x = -3; x <= 3; x++) {
                BlockPos p = c.offset(x, y, z);
                if (Math.abs(x) == 3) {
                    level.setBlock(p, open ? bone : air, 3);
                    level.setBlock(p.above(), open ? rail : air, 3);
                } else {
                    level.setBlock(p, open ? (k <= 9 ? step : bone) : air, 3);
                    if (open && k <= 9) level.setBlock(p.below(), bone, 3); else if (!open && k <= 9) level.setBlock(p.below(), air, 3);
                }
            }
        }
        if (open) level.playSound(null, c.getX(), c.getY() + 6, c.getZ() + 22, net.minecraft.sounds.SoundEvents.BONE_BLOCK_PLACE, net.minecraft.sounds.SoundSource.BLOCKS, 4.0f, 0.5f);
    }

    /** 승강구를 열거나 닫는다. */
    public static void hatch(net.minecraft.server.level.ServerLevel level, BlockPos c, boolean open) {
        for (int x = HATCH_X; x <= HATCH_X + 2; x++) for (int z = -1; z <= 1; z++)
            level.setBlock(c.offset(x, DECK, z), open ? Blocks.AIR.defaultBlockState() : Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState(), 3);
        if (open) level.playSound(null, c.getX() + HATCH_X, c.getY() + DECK, c.getZ(), net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_OPEN, net.minecraft.sounds.SoundSource.BLOCKS, 4.0f, 0.5f);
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
