package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.registry.ModBlocks;
import com.example.animalfolklore.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * 주작의 화산 (청크마다 자기 범위만 그린다). 땅 위에 솟은 거대한 화산: 산등성이 길 → 필방이 지키는 분화구 문 → 분화구 안 둥지의 주작.
 * <pre>
 *   산: 밑 반경 74, 테두리 높이 약 58에 들쭉날쭉한 봉우리 (아래는 붉은 테라코타, 위로 갈수록 현무암·흑암, 테두리엔 마그마).
 *   분화구: 반경 32의 곧은 안벽, 높이 30의 둥근 턱(바닥), 가운데 반경 18의 용암 호수(높이 27), 한가운데 반경 7의 둥지 섬과 남쪽 다리.
 *   문: 남쪽 바깥 비탈(높이 30)에 너비 7·높이 9의 굴문이 분화구 턱으로 뚫려 있고, 문 양옆에 용암 줄기, 앞에 19x14 돌 마당(필방).
 *   산등성이: 문 마당 남쪽에서 땅까지 내려오는 능선 위 돌길 (너비 5, 두 칸에 한 칸씩 내려감). 길목마다 불 계열 몹.
 *   주작: 필방을 쓰러뜨린 뒤 분화구에 들어서면 용암 호수에서 솟아오른다 ({@link com.example.animalfolklore.block.VermilionAltarBlock}).
 * </pre>
 */
public class VermilionVolcanoPiece extends StructurePiece {
    static final int R_OUT = 74, R_CRATER = 32, R_LAKE = 18, R_ISLAND = 7;
    static final int H_RIM = 58, FLOOR = 30, LAVA = 27;
    /** 문 마당 (남쪽, 높이 FLOOR): z 범위와 반폭, 굴문 반폭·높이, 산등성이 끝(땅에 닿는 z). */
    static final int GATE_FACE = 49, YARD_Z0 = 49, YARD_Z1 = 62, YARD_HALF = 9, DOOR_HALF = 3, DOOR_H = 9, RIDGE_END = 122;
    /** 제단(둥지 한가운데) 기준 필방 자리. */
    public static final int ALTAR_DY = FLOOR + 2, BIFANG_DZ = (YARD_Z0 + YARD_Z1) / 2, BIFANG_DY = FLOOR + 1 - ALTAR_DY;
    private static final int DEPTH = 10;

    private final BlockPos center;
    private final long seed;

    public VermilionVolcanoPiece(BlockPos center, long seed) {
        super(ModStructures.VERMILION_VOLCANO_PIECE.get(), 0, new BoundingBox(
                center.getX() - R_OUT - 2, center.getY() - DEPTH, center.getZ() - R_OUT - 2,
                center.getX() + R_OUT + 2, center.getY() + H_RIM + 26, center.getZ() + RIDGE_END + 2));
        this.center = center;
        this.seed = seed;
    }

    public VermilionVolcanoPiece(CompoundTag tag) {
        super(ModStructures.VERMILION_VOLCANO_PIECE.get(), tag);
        this.center = new BlockPos(tag.getIntOr("CX", 0), tag.getIntOr("CY", 0), tag.getIntOr("CZ", 0));
        this.seed = tag.getLongOr("Seed", 0L);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("CX", this.center.getX());
        tag.putInt("CY", this.center.getY());
        tag.putInt("CZ", this.center.getZ());
        tag.putLong("Seed", this.seed);
    }

    /** 위치마다 같은 값이 나오는 잡음 (청크를 나눠 그려도 모양이 이어지게). */
    private double noise(int x, int z, int salt) {
        long h = this.seed ^ (x * 341873128712L) ^ (z * 132897987541L) ^ (salt * 0x9E3779B97F4A7C15L);
        h = (h ^ (h >>> 33)) * 0xff51afd7ed558ccdL;
        h ^= h >>> 33;
        return (h & 0xFFFF) / 65535.0;
    }

    /** 부드러운 잡음: 4블록 격자 값을 이어 붙인다. */
    private double smooth(int x, int z, int salt) {
        int gx = Math.floorDiv(x, 4), gz = Math.floorDiv(z, 4);
        double fx = (x - gx * 4) / 4.0, fz = (z - gz * 4) / 4.0;
        double a = noise(gx, gz, salt), b = noise(gx + 1, gz, salt), c = noise(gx, gz + 1, salt), d = noise(gx + 1, gz + 1, salt);
        return Mth.lerp(fz, Mth.lerp(fx, a, b), Mth.lerp(fx, c, d));
    }

    /** 바깥 산의 높이 (땅 기준). 산 밖이면 MIN. */
    private int mountain(int dx, int dz) {
        double r = Math.sqrt(dx * dx + dz * dz);
        if (r > R_OUT) return Integer.MIN_VALUE;
        double k = Math.max(0, (R_OUT - r) / (double) (R_OUT - R_CRATER));
        double h = H_RIM * Math.pow(Math.min(1, k), 1.25);
        if (r < R_CRATER + 12) {                                           // 테두리의 들쭉날쭉한 봉우리
            double ang = Math.atan2(dz, dx);
            double peak = Math.max(0, Math.sin(ang * 5 + this.noise(1, 1, 7) * 6) * 0.6 + Math.sin(ang * 11 + 1.3) * 0.4);
            h += 22 * peak * (R_CRATER + 12 - r) / 12.0;
        }
        h += (this.smooth(dx, dz, 3) - 0.5) * 6;
        return (int) Math.round(h);
    }

    /** 높이별 산 재료. */
    private BlockState rock(int dx, int dy, int dz, boolean surface) {
        double n = this.smooth(dx * 2 + dy, dz * 2 - dy, 5);
        if (dy < 10) return n < 0.35 ? Blocks.TERRACOTTA.defaultBlockState() : n < 0.7 ? Blocks.RED_TERRACOTTA.defaultBlockState() : Blocks.ORANGE_TERRACOTTA.defaultBlockState();
        if (dy < 22) return n < 0.3 ? Blocks.RED_TERRACOTTA.defaultBlockState() : n < 0.75 ? Blocks.BASALT.defaultBlockState() : Blocks.TUFF.defaultBlockState();
        if (surface && dy > H_RIM - 4 && n > 0.62) return Blocks.MAGMA_BLOCK.defaultBlockState();
        return n < 0.45 ? Blocks.BLACKSTONE.defaultBlockState() : n < 0.8 ? Blocks.BASALT.defaultBlockState() : Blocks.TUFF.defaultBlockState();
    }

    /** 산등성이 길 높이 (땅 기준). 능선 밖이면 MIN. */
    private static int ridgePath(int dz) {
        if (dz < YARD_Z1 || dz > RIDGE_END) return Integer.MIN_VALUE;
        return FLOOR - (dz - YARD_Z1) / 2;
    }

    private void put(WorldGenLevel level, BoundingBox chunk, int dx, int dy, int dz, BlockState st) {
        BlockPos p = this.center.offset(dx, dy, dz);
        if (chunk.isInside(p)) level.setBlock(p, st, 2);
    }

    private BlockState get(WorldGenLevel level, int dx, int dy, int dz) {
        return level.getBlockState(this.center.offset(dx, dy, dz));
    }

    private static boolean soft(BlockState s) {
        return s.isAir() || !s.getFluidState().isEmpty() || s.canBeReplaced() || s.is(net.minecraft.tags.BlockTags.LEAVES) || s.is(net.minecraft.tags.BlockTags.LOGS);
    }

    /** 빈 땅을 아래로 채운다 (공중에 뜨지 않게). */
    private void fillDown(WorldGenLevel level, BoundingBox chunk, int dx, int fromDy, int dz, BlockState st) {
        for (int dy = fromDy; dy > -DEPTH - 30; dy--) {
            BlockPos p = this.center.offset(dx, dy, dz);
            if (!chunk.isInside(p.getX(), chunk.minY(), p.getZ())) return;
            if (!soft(level.getBlockState(p))) return;
            level.setBlock(p, st, 2);
        }
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BlockState air = Blocks.AIR.defaultBlockState(), lava = Blocks.LAVA.defaultBlockState();
        BlockState path = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), pathEdge = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        for (int dx = -R_OUT - 2; dx <= R_OUT + 2; dx++) for (int dz = -R_OUT - 2; dz <= RIDGE_END + 2; dz++) {
            int x = this.center.getX() + dx, z = this.center.getZ() + dz;
            if (x < chunkBox.minX() || x > chunkBox.maxX() || z < chunkBox.minZ() || z > chunkBox.maxZ()) continue;
            double r = Math.sqrt(dx * dx + dz * dz);
            // 1) 산과 분화구
            int top = this.mountain(dx, dz);
            if (top != Integer.MIN_VALUE) {
                if (r < R_CRATER) {
                    int floorTop = r < R_LAKE ? LAVA - 5 : FLOOR;
                    for (int dy = -3; dy <= floorTop; dy++) this.put(level, chunkBox, dx, dy, dz, this.rock(dx, Math.max(dy, 22), dz, false));
                    if (r >= R_LAKE) this.put(level, chunkBox, dx, FLOOR, dz, this.smooth(dx, dz, 9) > 0.7 ? Blocks.MAGMA_BLOCK.defaultBlockState()
                            : this.smooth(dx, dz, 11) > 0.5 ? Blocks.BASALT.defaultBlockState() : Blocks.BLACKSTONE.defaultBlockState());
                    for (int dy = floorTop + 1; dy <= H_RIM + 24; dy++) this.put(level, chunkBox, dx, dy, dz, r < R_LAKE && dy <= LAVA ? lava : air);
                } else if (top > 0) {
                    for (int dy = -3; dy <= top; dy++) {
                        if (dy < 0 && !soft(this.get(level, dx, dy, dz))) continue;
                        this.put(level, chunkBox, dx, dy, dz, this.rock(dx, dy, dz, dy == top));
                    }
                    for (int dy = top + 1; dy <= top + 14; dy++) {
                        BlockState above = this.get(level, dx, dy, dz);
                        if (!above.isAir() && soft(above)) this.put(level, chunkBox, dx, dy, dz, air);
                    }
                    this.fillDown(level, chunkBox, dx, -4, dz, Blocks.TERRACOTTA.defaultBlockState());
                }
            }
            // 2) 굴문: 분화구 턱에서 남쪽 바깥 비탈까지 (너비 7, 높이 9, 위는 둥근 아치)
            if (Math.abs(dx) <= DOOR_HALF + 1 && dz >= R_CRATER - 1 && dz <= GATE_FACE + 1) {
                for (int dy = FLOOR; dy <= FLOOR + DOOR_H + 1; dy++) {
                    boolean inside = Math.abs(dx) <= DOOR_HALF && (dy <= FLOOR + DOOR_H - 2 || Math.abs(dx) <= DOOR_HALF - (dy - (FLOOR + DOOR_H - 2)));
                    if (dy == FLOOR) this.put(level, chunkBox, dx, dy, dz, Math.abs(dx) <= DOOR_HALF ? path : pathEdge);
                    else if (inside) this.put(level, chunkBox, dx, dy, dz, air);
                    else this.put(level, chunkBox, dx, dy, dz, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
                }
                if (dz % 6 == 0 && Math.abs(dx) == DOOR_HALF) this.put(level, chunkBox, dx, FLOOR + 1, dz, Blocks.SOUL_CAMPFIRE.defaultBlockState());
            }
            // 3) 문 마당 (필방 자리)
            if (Math.abs(dx) <= YARD_HALF && dz >= YARD_Z0 && dz <= YARD_Z1) {
                boolean edge = Math.abs(dx) == YARD_HALF || dz == YARD_Z1;
                for (int dy = FLOOR - 3; dy <= FLOOR; dy++) this.put(level, chunkBox, dx, dy, dz, dy == FLOOR ? (edge ? pathEdge : path) : Blocks.BLACKSTONE.defaultBlockState());
                for (int dy = FLOOR + 1; dy <= FLOOR + 16; dy++) {
                    if (dz < GATE_FACE + 1 && !(Math.abs(dx) <= DOOR_HALF)) continue;   // 문 둘레 바위는 남긴다
                    this.put(level, chunkBox, dx, dy, dz, air);
                }
                if (edge && !(dz == YARD_Z1 && Math.abs(dx) <= 2)) {
                    this.put(level, chunkBox, dx, FLOOR + 1, dz, Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState());
                    if ((dx + dz) % 4 == 0) this.put(level, chunkBox, dx, FLOOR + 2, dz, Blocks.LANTERN.defaultBlockState());
                }
                this.fillDown(level, chunkBox, dx, FLOOR - 4, dz, Blocks.BASALT.defaultBlockState());
            }
            // 4) 산등성이: 능선 몸통과 꼭대기 돌길
            int py = ridgePath(dz);
            if (py != Integer.MIN_VALUE && py > -2) {
                double half = 3.5 + (py + 2) * 0.55 + (this.smooth(dx, dz, 13) - 0.5) * 3;
                if (Math.abs(dx) <= half) {
                    int ridgeTop = Math.abs(dx) <= 2 ? py : py - (int) Math.round((Math.abs(dx) - 2) / 0.9);
                    for (int dy = -3; dy <= ridgeTop; dy++) {
                        if (dy < 0 && !soft(this.get(level, dx, dy, dz))) continue;
                        BlockState m = Math.abs(dx) <= 2 && dy == ridgeTop ? (Math.abs(dx) == 2 ? pathEdge : path) : this.rock(dx, dy, dz, dy == ridgeTop);
                        this.put(level, chunkBox, dx, dy, dz, m);
                    }
                    for (int dy = ridgeTop + 1; dy <= ridgeTop + 6; dy++) this.put(level, chunkBox, dx, dy, dz, air);
                    if (Math.abs(dx) <= 1 && (dz - YARD_Z1) % 2 == 1) {   // 내려가는 칸엔 계단 (오르는 쪽 = 북쪽)
                        this.put(level, chunkBox, dx, py + 1, dz, Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState()
                                .setValue(net.minecraft.world.level.block.StairBlock.FACING, net.minecraft.core.Direction.NORTH));
                    }
                    if (Math.abs(dx) == 2 && dz % 9 == 0) this.put(level, chunkBox, dx, py + 1, dz, Blocks.CAMPFIRE.defaultBlockState());
                    this.fillDown(level, chunkBox, dx, -4, dz, Blocks.TERRACOTTA.defaultBlockState());
                }
            }
            // 5) 문 양옆 용암 줄기 (붉은 유리 뒤에 갇힌 용암)
            if ((dx == DOOR_HALF + 3 || dx == -(DOOR_HALF + 3)) && dz >= GATE_FACE - 2 && dz <= GATE_FACE) {
                for (int dy = FLOOR + 1; dy <= FLOOR + 18; dy++) {
                    this.put(level, chunkBox, dx, dy, dz, dz == GATE_FACE ? Blocks.RED_STAINED_GLASS.defaultBlockState() : lava);
                }
                for (int ox = -1; ox <= 1; ox += 2) for (int dy = FLOOR + 1; dy <= FLOOR + 18; dy++) {
                    if (dz < GATE_FACE) this.put(level, chunkBox, dx + ox, dy, dz, Blocks.BLACKSTONE.defaultBlockState());
                }
                if (dz < GATE_FACE) this.put(level, chunkBox, dx, FLOOR + 19, dz, Blocks.BLACKSTONE.defaultBlockState());
            }
            // 6) 둥지 섬과 다리
            if (r <= R_ISLAND) {
                for (int dy = LAVA - 5; dy <= FLOOR + 1; dy++) this.put(level, chunkBox, dx, dy, dz, dy == FLOOR + 1
                        ? (r < 2.2 ? Blocks.GILDED_BLACKSTONE.defaultBlockState() : r > R_ISLAND - 1.2 ? Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState() : path)
                        : Blocks.BLACKSTONE.defaultBlockState());
                if (r > R_ISLAND - 2.2 && r <= R_ISLAND - 1.2) this.put(level, chunkBox, dx, FLOOR + 2, dz, Blocks.RED_NETHER_BRICK_WALL.defaultBlockState());   // 둥지 테
            } else if (Math.abs(dx) <= 1 && dz > R_ISLAND && dz < R_LAKE + 1) {
                for (int dy = LAVA - 5; dy <= FLOOR; dy++) this.put(level, chunkBox, dx, dy, dz, dy == FLOOR ? path : Blocks.BLACKSTONE.defaultBlockState());
            }
        }
        // 둥지 테의 문(남쪽)과 네 귀퉁이 불기둥, 한가운데 제단
        for (int dx = -1; dx <= 1; dx++) for (int dz = R_ISLAND - 2; dz <= R_ISLAND; dz++) this.put(level, chunkBox, dx, FLOOR + 2, dz, air);
        for (int[] q : new int[][]{{4, 4}, {-4, 4}, {4, -4}, {-4, -4}}) {
            for (int dy = FLOOR + 2; dy <= FLOOR + 4; dy++) this.put(level, chunkBox, q[0], dy, q[1], Blocks.RED_NETHER_BRICKS.defaultBlockState());
            this.put(level, chunkBox, q[0], FLOOR + 5, q[1], Blocks.NETHERRACK.defaultBlockState());
            this.put(level, chunkBox, q[0], FLOOR + 6, q[1], Blocks.FIRE.defaultBlockState());
        }
        this.put(level, chunkBox, 0, ALTAR_DY, 0, ModBlocks.VERMILION_ALTAR.get().defaultBlockState()
                .setValue(com.example.animalfolklore.block.VermilionAltarBlock.NEST, true));
        // 분화구 턱에 피어오르는 연기 (건초 위 모닥불)
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3 + 0.4;
            int dx = (int) Math.round(Math.cos(a) * 26), dz = (int) Math.round(Math.sin(a) * 26);
            if (dz > 24) continue;
            this.put(level, chunkBox, dx, FLOOR, dz, Blocks.HAY_BLOCK.defaultBlockState());
            this.put(level, chunkBox, dx, FLOOR + 1, dz, Blocks.CAMPFIRE.defaultBlockState());
        }
        // 7) 길목 불 계열 몹 (안쪽으로 갈수록 강하게): 도깨비불 → 화서 → 와뉴도 → 살라만더
        int[][] mobs = {{0, 2, 116}, {1, 2, 108}, {0, 3, 104}, {1, 4, 96}, {-1, 5, 92}, {0, 6, 86}, {1, 9, 76}, {-1, 11, 70},
                {6, FLOOR + 1, 58}, {-6, FLOOR + 1, 58}, {20, FLOOR + 1, 14}, {-20, FLOOR + 1, 14}, {16, FLOOR + 1, -20}, {-16, FLOOR + 1, -20}};
        String[] kinds = {"dokkaebi_fire", "dokkaebi_fire", "fire_rat", "fire_rat", "fire_rat", "wanyudo", "wanyudo", "wanyudo",
                "salamander", "salamander", "wanyudo", "wanyudo", "salamander", "salamander"};
        for (int i = 0; i < mobs.length; i++) {
            int dz = mobs[i][2];
            int dy = dz >= YARD_Z1 ? ridgePath(dz) + 1 : mobs[i][1];
            this.spawn(level, chunkBox, kinds[i], mobs[i][0], dy, dz);
        }
    }

    private void spawn(WorldGenLevel level, BoundingBox chunk, String id, int dx, int dy, int dz) {
        BlockPos p = this.center.offset(dx, dy, dz);
        if (!chunk.isInside(p)) return;
        var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(com.example.animalfolklore.AnimalFolklore.id(id));
        var e = type.create(level.getLevel(), net.minecraft.world.entity.EntitySpawnReason.STRUCTURE);
        if (!(e instanceof net.minecraft.world.entity.Mob m)) return;
        m.snapTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 180.0f, 0);
        m.setPersistenceRequired();
        level.addFreshEntityWithPassengers(m);
    }
}
