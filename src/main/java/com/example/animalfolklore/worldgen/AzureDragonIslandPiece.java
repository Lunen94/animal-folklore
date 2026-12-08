package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.registry.ModBlocks;
import com.example.animalfolklore.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import org.jspecify.annotations.Nullable;

/**
 * 청룡의 회오리 산 (청크마다 자기 범위만 그린다). 땅에서 가늘게 솟아 꼬이며 넓어지는, 거꾸로 선 회오리 모양의 바위산.
 * <pre>
 *   기둥: 땅에서 반지름 STEM_R 로 솟아 위로 갈수록 넓어져 꼭대기 고원(반지름 TR)이 된다. 비틀린 바위 골이 나선으로 감긴다.
 *   나선 길: 기둥 바깥을 감아 오르는 바위 턱(폭 약 8, 위로 9칸 트임, 바깥 난간). 큰 몹도 지나간다. 길목마다 하늘 계열 몹: 카마이타치 → 포포바와 → 기 → 하피 → 와이번 → 로크.
 *            길은 늘 동쪽(+X)에서 고원 위로 올라선다 (꼭대기 입구).
 *   고원: 풀밭과 들쭉날쭉한 바위 테두리, 한가운데 정자와 청룡의 제단. 꼭대기 입구에 라이주가 지킨다.
 *         라이주를 쓰러뜨린 뒤 정자에 다가가면 동쪽 하늘 구름 속에서 청룡이 나타난다 ({@link com.example.animalfolklore.block.AzureDragonAltarBlock}).
 *   구름: 기둥 둘레에 나선으로 흩어진 흰 구름 덩이.
 * </pre>
 */
public class AzureDragonIslandPiece extends StructurePiece {
    /** 고원 반지름, 고원 두께, 땅의 기둥 반지름, 길 폭. */
    public static final int TR = 40, TOP_T = 8, STEM_R = 6, LEDGE_W = 6;
    /** 길 위로 비우는 높이, 기둥 쪽으로 파고드는 깊이 (위로 넓어지는 기둥이 길을 덮지 않게). */
    static final int HEADROOM = 9, NOTCH = 2;
    /** 땅 연못 자리 (옛 구조물과 같은 이름: 구조물 자리 찾기가 쓴다). 회오리 산은 기둥 밑이 곧 땅이다. */
    public static final int COLUMN_DZ = 0;
    /** 제단 기준 라이주 자리 (꼭대기 입구 안쪽). */
    public static final int RAIJU_DX = TR - 7;
    static final int CLOUD_R = TR + 16;
    /** 길이 한 칸 오르는 데 걷는 거리. */
    static final double RUN = 3.2;

    private final BlockPos top;              // 고원 윗면 한가운데 (풀 높이)
    private final int ground;                // 기둥 밑 땅 높이
    private double @Nullable [] ledge;       // 높이별 길 각도 (땅 위 dy → 라디안, 끝 = 동쪽 0)

    public AzureDragonIslandPiece(BlockPos top, int ground) {
        super(ModStructures.AZURE_DRAGON_ISLAND_PIECE.get(), 0, new BoundingBox(
                top.getX() - CLOUD_R - 2, ground - 6, top.getZ() - CLOUD_R - 2,
                top.getX() + CLOUD_R + 2, top.getY() + 14, top.getZ() + CLOUD_R + 2));
        this.top = top;
        this.ground = ground;
    }

    public AzureDragonIslandPiece(CompoundTag tag) {
        super(ModStructures.AZURE_DRAGON_ISLAND_PIECE.get(), tag);
        this.top = new BlockPos(tag.getIntOr("TX", 0), tag.getIntOr("TY", 0), tag.getIntOr("TZ", 0));
        this.ground = tag.getIntOr("Ground", 62);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("TX", this.top.getX());
        tag.putInt("TY", this.top.getY());
        tag.putInt("TZ", this.top.getZ());
        tag.putInt("Ground", this.ground);
    }

    private int height() {
        return this.top.getY() - this.ground;
    }

    private double noise(int x, int z, int salt) {
        long h = (this.top.asLong() * 31L) ^ (x * 341873128712L) ^ (z * 132897987541L) ^ (salt * 0x9E3779B97F4A7C15L);
        h = (h ^ (h >>> 33)) * 0xff51afd7ed558ccdL;
        h ^= h >>> 33;
        return (h & 0xFFFF) / 65535.0;
    }

    // ------------------------------------------------------------------ 모양 (dy = 땅 위 높이)

    /** 높이 dy 에서 기둥의 기본 반지름. 고원 두께만큼은 TR. */
    private double stemR(double dy) {
        int h = this.height();
        if (dy >= h - TOP_T) return TR;
        double t = Math.max(0, dy) / (h - TOP_T);
        return STEM_R + (TR - 3 - STEM_R) * Math.pow(t, 2.1);
    }

    /** 비틀린 바위 골: 각도와 높이에 따라 반지름이 나선으로 들쭉날쭉. */
    private double twist(double ang, int dy) {
        return 1.0 + 0.13 * Math.sin(3 * ang + dy * 0.11) + 0.05 * Math.sin(7 * ang - dy * 0.23);
    }

    /** 높이별 길 각도: 위에서부터 거꾸로 쌓아 끝(고원 높이)이 동쪽 0 이 되게. 길은 한 칸 오를 때 RUN 만큼 둘레를 걷는다. */
    private double[] ledge() {
        if (this.ledge != null) return this.ledge;
        int h = this.height();
        double[] a = new double[h + 1];
        a[h] = 0;
        for (int y = h - 1; y >= 0; y--) {
            double r = this.stemR(y + 0.5) + LEDGE_W / 2.0 + 1;
            a[y] = a[y + 1] - RUN / r;   // 아래로 갈수록 시계 반대로 감긴다
        }
        this.ledge = a;
        return a;
    }

    /** 이 (각도, 높이) 칸이 길 바닥인가: 길이 그 각도를 지날 때의 높이(바닥)와 같으면. */
    private boolean onLedge(double ang, int dy) {
        double[] a = this.ledge();
        if (dy < 0 || dy >= a.length) return false;
        // dy 에서의 길 각도와 같은 각도(2π 차이 포함)를 지나는가
        double want = a[dy], next = dy + 1 < a.length ? a[dy + 1] : a[dy] + 0.2;
        double d = ang - want;
        d -= Math.floor(d / (Math.PI * 2)) * Math.PI * 2;   // 0..2π
        return d < (next - want) + 1e-9;
    }

    // ------------------------------------------------------------------ 그리기

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox box = this.getBoundingBox();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int cx = this.top.getX(), cz = this.top.getZ(), g = this.ground, h = this.height();
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int x = Math.max(chunkBox.minX(), box.minX()); x <= Math.min(chunkBox.maxX(), box.maxX()); x++) {
            for (int z = Math.max(chunkBox.minZ(), box.minZ()); z <= Math.min(chunkBox.maxZ(), box.maxZ()); z++) {
                int dx = x - cx, dz = z - cz;
                double r = Math.sqrt(dx * dx + dz * dz), ang = Math.atan2(dz, dx);
                if (r > CLOUD_R) continue;
                for (int dy = -3; dy <= h + 12; dy++) {
                    BlockState s = this.blockAt(dx, dy, dz, r, ang);
                    if (s != null) level.setBlock(pos.set(x, g + dy, z), s, 2);
                }
                if (r <= this.stemR(0) * 1.3 + 1) {   // 밑동이 떠 있지 않게
                    for (int y = g - 4; y > g - 30 && y > level.getMinY(); y--) {
                        BlockState cur = level.getBlockState(pos.set(x, y, z));
                        if (!cur.isAir() && !cur.liquid() && !cur.canBeReplaced()) break;
                        level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
                    }
                }
            }
        }
        // 길목 몹 (위로 갈수록 강하게)
        String[] kinds = {"kamaitachi", "kamaitachi", "popobawa", "popobawa", "kui", "kui", "harpy", "harpy", "wyvern", "roc"};
        double[] a = this.ledge();
        for (int i = 0; i < kinds.length; i++) {
            int dy = (int) Math.round(h * (0.08 + 0.86 * i / (kinds.length - 1.0)));
            double rr = this.stemR(dy) + LEDGE_W / 2.0 + 1, an = a[Math.min(dy, h)];
            boolean flyer = kinds[i].equals("wyvern") || kinds[i].equals("roc");   // 큰 날짐승은 길 바깥 하늘에서 맴돈다
            if (flyer) { rr += LEDGE_W + 10; dy += 4; }
            this.spawn(level, chunkBox, kinds[i], (int) Math.round(Math.cos(an) * rr), dy + 1, (int) Math.round(Math.sin(an) * rr));
        }
    }

    /** 높이 dy, 각도 ang 에서 기둥 겉면 반지름 (꼭대기 가까이에선 비틀림이 잦아들어 고원 가장자리와 매끈하게 이어진다). */
    private double srAt(int dy, double ang) {
        int h = this.height();
        if (dy >= h - TOP_T) return TR - (this.noise((int) Math.round(ang * 40), 0, 5) < 0.3 ? 1 : 0);
        double fade = Math.max(0, Math.min(1, (h - TOP_T - dy) / 14.0));
        return this.stemR(dy) * (1 + (this.twist(ang, dy) - 1) * fade);
    }

    private @Nullable BlockState blockAt(int dx, int dy, int dz, double r, double ang) {
        int h = this.height();
        double sr = this.srAt(dy, ang);
        // 고원 위: 테두리 바위 뿔, 정자, 풀
        if (dy > h) {
            BlockState p = this.pavilion(dx, dy - h, dz);
            if (p != null) return p;
            boolean entry = Math.abs(ang) < 0.32;   // 꼭대기 입구(동쪽)는 비운다
            if (!entry && r >= TR - 4 && r < TR) {
                int spike = (int) (this.noise((int) Math.round(ang * 30), 1, 6) * 7) + (int) ((r - (TR - 4)) * -1) + 2;
                if (dy - h <= spike) return this.noise(dx + dy, dz, 7) < 0.6 ? Blocks.STONE.defaultBlockState() : Blocks.ANDESITE.defaultBlockState();
            }
            if (r < TR + LEDGE_W + 2 && dy - h <= 10) return Blocks.AIR.defaultBlockState();
        }
        // 나선 길: 기둥 바깥 턱(폭 LEDGE_W, 기둥 쪽으로 NOTCH 만큼 파고듦), 바깥 난간, 위로 HEADROOM 칸 비움 (길 바닥 높이의 기둥 겉면 기준)
        if (dy >= 0 && dy <= h + HEADROOM) {
            for (int k = 0; k <= HEADROOM; k++) {
                int ly = dy - k;
                if (ly < 0 || ly > h || !this.onLedge(ang, ly)) continue;
                double out = r - this.srAt(ly, ang);
                if (out < -NOTCH - 0.5 || out >= LEDGE_W + 1.5) continue;
                if (k == 0) return out >= LEDGE_W + 0.5 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState()
                        : this.noise(dx, dz, 8) < 0.5 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState();
                if (k == 1 && out >= LEDGE_W + 0.5) return Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState();   // 난간
                if (out < LEDGE_W + 0.5) return Blocks.AIR.defaultBlockState();
            }
            for (int k = 1; k <= 2; k++) {   // 길 바로 아래는 받침
                int ly = dy + k;
                if (ly > h || !this.onLedge(ang, ly)) continue;
                double out = r - this.srAt(ly, ang);
                if (out >= -NOTCH - 0.5 && out < LEDGE_W + 1.5) return Blocks.STONE.defaultBlockState();
            }
        }
        // 기둥·고원 바위
        if (dy >= -3 && dy <= h && r <= sr) {
            if (dy == h) return this.noise(dx, dz, 9) < 0.75 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState();
            if (dy >= h - 2) return Blocks.DIRT.defaultBlockState();
            double n = this.noise(dx * 2 + dy, dz * 2 - dy, 10);
            if (r > sr - 1.2) {   // 겉면: 이끼 낀 바위, 비틀린 골에 풀
                if (n < 0.12) return Blocks.MOSS_BLOCK.defaultBlockState();
                return n < 0.6 ? Blocks.STONE.defaultBlockState() : n < 0.85 ? Blocks.ANDESITE.defaultBlockState() : Blocks.TUFF.defaultBlockState();
            }
            return n < 0.7 ? Blocks.STONE.defaultBlockState() : Blocks.ANDESITE.defaultBlockState();
        }
        // 구름: 기둥 둘레에 나선으로 흩어진 흰 덩이
        if (dy > 20 && dy < h - 2 && r > sr + LEDGE_W + 6) {
            double band = ang * 3 - dy * 0.09;
            double c = Math.sin(band) * 0.5 + 0.5;
            if (c > 0.93 && this.noise(dx / 3, dz / 3 + dy / 3 * 17, 11) < 0.35 && r < sr + 22) return Blocks.WHITE_WOOL.defaultBlockState();
        }
        return null;
    }

    /** 정자: 고원 한가운데 9x9 기단 위 네 기둥, 기와지붕, 가운데 청룡의 제단. ly = 고원 윗면 위 높이. */
    private @Nullable BlockState pavilion(int dx, int ly, int dz) {
        int ax = Math.abs(dx), az = Math.abs(dz);
        if (ax > 5 || az > 5) return null;
        if (ly == 1 && dx == 0 && dz == 0) return ModBlocks.AZURE_DRAGON_ALTAR.get().defaultBlockState()
                .setValue(com.example.animalfolklore.block.AzureDragonAltarBlock.SKY, true);
        if (ly == 1 && (ax == 5 || az == 5)) return Blocks.POLISHED_ANDESITE.defaultBlockState();
        boolean pillar = ax == 4 && az == 4;
        if (ly >= 1 && ly <= 5) {
            if (pillar) return Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
            if (ly == 5 && (ax == 4 || az == 4) && ax <= 4 && az <= 4) return Blocks.SPRUCE_PLANKS.defaultBlockState();
            if (ly == 4 && ax == 4 && dz == 0) return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
            return Blocks.AIR.defaultBlockState();
        }
        if (ly == 6) return ModBlocks.GIWA_TILES.get().defaultBlockState();
        if (ly == 7 && ax <= 3 && az <= 3) return ModBlocks.GIWA_TILES.get().defaultBlockState();
        if (ly == 8 && ax <= 1 && az <= 1) return ModBlocks.GIWA_TILE_SLAB.get().defaultBlockState();
        return null;
    }

    private void spawn(WorldGenLevel level, BoundingBox chunk, String id, int dx, int dy, int dz) {
        BlockPos p = new BlockPos(this.top.getX() + dx, this.ground + dy, this.top.getZ() + dz);
        if (!chunk.isInside(p)) return;
        var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(com.example.animalfolklore.AnimalFolklore.id(id));
        var e = type.create(level.getLevel(), net.minecraft.world.entity.EntitySpawnReason.STRUCTURE);
        if (!(e instanceof net.minecraft.world.entity.Mob m)) return;
        m.snapTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0, 0);
        m.setPersistenceRequired();
        level.addFreshEntityWithPassengers(m);
    }

    /** 제단 위치에서 고원 윗면 한가운데. */
    public static BlockPos islandTopFromAltar(BlockPos altar) {
        return altar.below();
    }
}
