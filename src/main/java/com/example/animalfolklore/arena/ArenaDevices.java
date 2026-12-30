package com.example.animalfolklore.arena;

import com.example.animalfolklore.arena.GimmickPadBlock.Kind;
import com.example.animalfolklore.combat.AttackMark;
import com.example.animalfolklore.combat.Cue;
import com.example.animalfolklore.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 보스 싸움터의 파훼 장치 (물웅덩이, 돌 지붕, 화로, 돌단, 피뢰침, 솟는 바위, 지하 구덩이) 와 문양 발판.
 * 보스가 나타나면 정해진 자리에 세운다. 이미 있으면 그대로 쓰므로 새 월드도 옛 월드도 같다.
 * 상자처럼 내용물이 있는 블록이나 플레이어가 지어 놓은 것이 있는 자리는 옆으로 비켜 세운다.
 */
public final class ArenaDevices {
    enum Shape { POOL, PUDDLE, SHELTER, BRAZIER, TOWER, ROD, ROD_PADS, ROCK, PIT, WELL }

    /** 각도(도), 거리, 모양. exact = 바닥 높이를 기준점에서 그대로 쓴다. */
    record Site(double angle, double radius, Shape shape) {}

    /** 싸움터마다의 배치. 각도는 동쪽 0, 남쪽 90. */
    public enum Layout {
        VOLCANO(Blocks.POLISHED_BLACKSTONE_BRICKS, new Site(45, 25, Shape.POOL), new Site(135, 25, Shape.POOL), new Site(225, 25, Shape.POOL), new Site(315, 25, Shape.POOL),
                new Site(0, 26, Shape.SHELTER), new Site(180, 26, Shape.SHELTER), new Site(270, 26, Shape.SHELTER),
                new Site(90, 35, Shape.POOL), new Site(90, 44, Shape.PUDDLE)),   // 필방의 문 마당
        DOME(Blocks.PRISMARINE_BRICKS, new Site(40, 21, Shape.BRAZIER), new Site(140, 21, Shape.BRAZIER), new Site(5, 20, Shape.BRAZIER), new Site(175, 20, Shape.BRAZIER),
                new Site(22, 27, Shape.TOWER), new Site(158, 27, Shape.TOWER), new Site(62, 25, Shape.SHELTER), new Site(118, 25, Shape.SHELTER)),
        PLATEAU(Blocks.CHISELED_STONE_BRICKS, new Site(45, 11, Shape.ROD), new Site(135, 11, Shape.ROD), new Site(225, 11, Shape.ROD), new Site(315, 11, Shape.ROD),
                new Site(18, 25, Shape.ROD), new Site(-18, 25, Shape.ROD)),
        CAVERN(Blocks.COBBLED_DEEPSLATE, new Site(30, 16, Shape.ROCK), new Site(90, 16, Shape.ROCK), new Site(150, 16, Shape.ROCK), new Site(200, 17, Shape.ROCK), new Site(340, 17, Shape.ROCK), new Site(90, 5, Shape.ROCK)),
        COLOSSEUM(Blocks.POLISHED_BLACKSTONE_BRICKS, new Site(45, 9.9, Shape.ROD_PADS), new Site(135, 9.9, Shape.ROD_PADS), new Site(225, 9.9, Shape.ROD_PADS), new Site(315, 9.9, Shape.ROD_PADS),
                new Site(0, 8, Shape.PIT), new Site(90, 8, Shape.PIT), new Site(180, 8, Shape.PIT), new Site(270, 8, Shape.PIT)),
        /** 신전 밖 필방 둥지. */
        NEST(Blocks.POLISHED_BLACKSTONE_BRICKS, new Site(45, 5.7, Shape.POOL), new Site(135, 5.7, Shape.POOL), new Site(225, 5.7, Shape.POOL), new Site(315, 5.7, Shape.POOL)),
        /** 예전의 작은 섬 둥지. */
        NEST_OLD(Blocks.POLISHED_BLACKSTONE_BRICKS, new Site(0, 3, Shape.PUDDLE), new Site(90, 3, Shape.PUDDLE), new Site(180, 3, Shape.PUDDLE), new Site(270, 3, Shape.PUDDLE)),
        /** 라이주의 뇌신 신사: 피뢰침 기둥은 이미 있다. */
        SHRINE(Blocks.STONE_BRICKS, new Site(38.66, 19.21, Shape.ROD_PADS), new Site(141.34, 19.21, Shape.ROD_PADS), new Site(218.66, 19.21, Shape.ROD_PADS), new Site(321.34, 19.21, Shape.ROD_PADS)),
        /** 2026-12-30 전의 좁은 신사. */
        SHRINE_OLD(Blocks.STONE_BRICKS, new Site(36.03, 13.6, Shape.ROD_PADS), new Site(143.97, 13.6, Shape.ROD_PADS), new Site(216.03, 13.6, Shape.ROD_PADS), new Site(323.97, 13.6, Shape.ROD_PADS)),

        /** 궁기의 동굴. */
        PEAK(Blocks.TUFF, new Site(45, 13, Shape.ROCK), new Site(135, 13, Shape.ROCK), new Site(225, 13, Shape.ROCK), new Site(315, 13, Shape.ROCK)),
        /** 위그드라실 서쪽 홀 (수르트). */
        MUSPEL(Blocks.POLISHED_BLACKSTONE_BRICKS, new Site(90, 9, Shape.PIT), new Site(270, 9, Shape.PIT), new Site(180, 9, Shape.PIT)),
        /** 위그드라실 동쪽 홀 (요르문간드). */
        VENOM(Blocks.POLISHED_BLACKSTONE_BRICKS, new Site(90, 9, Shape.WELL), new Site(270, 9, Shape.WELL), new Site(180, 8, Shape.WELL)),
        /** 위그드라실 뿌리 방 (니드호그). */
        ROOT(Blocks.MOSSY_STONE_BRICKS, new Site(45, 20, Shape.TOWER), new Site(135, 20, Shape.TOWER), new Site(225, 20, Shape.TOWER), new Site(315, 20, Shape.TOWER)),
        /** 이무기의 소 물가. */
        SHORE(Blocks.MOSSY_COBBLESTONE, new Site(45, 20, Shape.TOWER), new Site(135, 20, Shape.TOWER), new Site(225, 20, Shape.TOWER), new Site(315, 20, Shape.TOWER)),
        /** 훔바바: 정해진 싸움터가 없으므로 발악 때 둘레에 솟았다가 사라진다. */
        FOREST(Blocks.MOSSY_COBBLESTONE, new Site(20, 9, Shape.SHELTER), new Site(110, 9, Shape.SHELTER), new Site(200, 9, Shape.SHELTER), new Site(290, 9, Shape.SHELTER)),
        /** 들판에서 만난 라이주: 발악 때 둘레에 피뢰침 기둥이 솟았다가 사라진다. */
        STORM(Blocks.STONE_BRICKS, new Site(45, 9, Shape.ROD), new Site(135, 9, Shape.ROD), new Site(225, 9, Shape.ROD), new Site(315, 9, Shape.ROD));

        final BlockState stone;
        final Site[] sites;

        Layout(Block stone, Site... sites) {
            this.stone = stone.defaultBlockState();
            this.sites = sites;
        }
    }

    /** 세워진 장치: 모양, 바닥 블록, 가운데를 바라보는 쪽. */
    record Built(Shape shape, Kind kind, BlockPos ground, Direction toCenter) {}

    private static final int TRIES = 600;
    private @Nullable Layout layout;
    private @Nullable BlockPos anchor;
    private final List<Built> built = new ArrayList<>();
    private boolean @Nullable [] done;
    private int tries;
    private @Nullable ArenaDevices extra;
    private final List<BlockPos> raised = new ArrayList<>();
    /** 잠깐 솟는 장치: 바꾼 칸과 원래 블록 (끝나면 되돌린다). */
    private java.util.@Nullable LinkedHashMap<BlockPos, BlockState> undo;

    private static Kind kind(Shape s) {
        return switch (s) {
            case POOL, PUDDLE, WELL -> Kind.WATER;
            case SHELTER, PIT -> Kind.SHELTER;
            case BRAZIER -> Kind.FIRE;
            case TOWER -> Kind.HIGH;
            case ROD, ROD_PADS -> Kind.ROD;
            case ROCK -> Kind.ROCK;
        };
    }

    /** 보스가 매 틱 부른다. anchor = 싸움터 가운데에 선 발 높이 (null 이면 아무것도 하지 않는다). */
    public void tick(ServerLevel level, Mob boss, @Nullable Layout layout, @Nullable BlockPos anchor) {
        if (layout == null || anchor == null || this.tries >= TRIES || (boss.tickCount + 7) % 10 != 0) return;
        if (this.done == null) {
            this.layout = layout;
            this.anchor = anchor.immutable();
            this.done = new boolean[layout.sites.length];
        }
        this.tries++;
        this.build(level, boss);
    }

    private void build(ServerLevel level, @Nullable Mob boss) {
        boolean all = true;
        for (int i = 0; i < this.layout.sites.length; i++) {
            if (this.done[i]) continue;
            Built b = this.place(level, boss, this.layout.sites[i]);
            if (b != null) {
                this.built.add(b);
                this.done[i] = true;
            } else {
                all = false;
            }
        }
        if (all) this.tries = TRIES;
    }

    private @Nullable Built place(ServerLevel level, @Nullable Mob boss, Site site) {
        double[][] shifts = site.shape == Shape.ROD_PADS ? new double[][]{{0, 0}} : new double[][]{{0, 0}, {0, -3}, {12, 0}, {-12, 0}, {0, 3}, {20, 0}, {-20, 0}, {12, -4}, {-12, -4}, {24, -3}, {-24, -3}, {36, 0}, {-36, 0}, {30, 4}, {-30, 4}};
        for (int pass = 0; pass < 2; pass++) {
            for (double[] sh : shifts) {
                double a = Math.toRadians(site.angle + sh[0]), r = Math.max(3, site.radius + sh[1]);
                int x = this.anchor.getX() + (int) Math.round(Math.cos(a) * r), z = this.anchor.getZ() + (int) Math.round(Math.sin(a) * r);
                if (!level.isLoaded(new BlockPos(x, this.anchor.getY(), z))) return null;
                Direction to = Direction.getApproximateNearest(this.anchor.getX() - x, 0, this.anchor.getZ() - z);
                if (pass == 0) {   // 이미 세운 것이 있는가
                    BlockPos g = this.existing(level, x, z, site.shape);
                    if (g != null) {
                        Built b = new Built(site.shape, kind(site.shape), g, to);
                        if (site.shape == Shape.ROCK) this.sink(level, g);
                        return b;
                    }
                } else {
                    BlockPos g = site.shape == Shape.ROD_PADS ? new BlockPos(x, this.anchor.getY() - 1, z) : this.ground(level, x, z, site.shape);
                    if (g == null) continue;
                    int rad = rad(site.shape);
                    AABB box = new AABB(g).inflate(rad + 0.5, 0, rad + 0.5).expandTowards(0, 8, 0);
                    if (!level.getEntitiesOfClass(LivingEntity.class, box, e -> e != boss && !e.isSpectator()).isEmpty() || boss != null && boss.getBoundingBox().intersects(box)) return null;   // 비키면 세운다
                    Built b = new Built(site.shape, kind(site.shape), g, to);
                    this.construct(level, b);
                    level.playSound(null, g, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 2.0f, 0.6f);
                    level.sendParticles(ParticleTypes.CLOUD, x + 0.5, g.getY() + 1.5, z + 0.5, 20, 1.5, 0.5, 1.5, 0.02);
                    return b;
                }
            }
        }
        return null;
    }

    /** 이 자리(가운데 칸)에 같은 종류의 발판 고리가 있으면 바닥 블록 자리. */
    private @Nullable BlockPos existing(ServerLevel level, int x, int z, Shape shape) {
        Kind kind = kind(shape);
        int need = shape == Shape.SHELTER ? 3 : shape == Shape.PUDDLE ? 5 : 10;   // 옆 장치의 발판 몇 칸이 걸친 것은 내 것이 아니다
        for (int y = this.anchor.getY() + 11; y >= this.anchor.getY() - 6; y--) {
            int n = 0;
            for (int[] c : rad(shape) == 1 ? RING1 : RING) {
                BlockState s = level.getBlockState(new BlockPos(x + c[0], y, z + c[1]));
                if (s.is(ModBlocks.GIMMICK_PAD.get()) && s.getValue(GimmickPadBlock.KIND) == kind) n++;
            }
            BlockPos g = new BlockPos(x, y - 1, z);
            if (n >= need && this.built.stream().noneMatch(b -> Math.max(Math.abs(b.ground.getX() - g.getX()), Math.abs(b.ground.getZ() - g.getZ())) < 2 * rad(shape) + 1)) return g;
        }
        return null;
    }

    /** 가운데에서 두 칸 떨어진 고리 16칸. */
    private static final int[][] RING = ring(2), RING1 = ring(1);

    /** 작은 웅덩이만 3×3, 나머지는 5×5. */
    private static int rad(Shape s) {
        return s == Shape.PUDDLE ? 1 : 2;
    }

    private static int[][] ring(int r) {
        List<int[]> l = new ArrayList<>();
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) if (Math.max(Math.abs(x), Math.abs(z)) == r) l.add(new int[]{x, z});
        return l.toArray(new int[0][]);
    }

    private static boolean solid(ServerLevel level, BlockPos p) {
        BlockState s = level.getBlockState(p);
        return s.isFaceSturdy(level, p, Direction.UP) && !s.hasBlockEntity() && !s.is(ModBlocks.GIMMICK_PAD.get());
    }

    private static boolean free(ServerLevel level, BlockPos p) {
        BlockState s = level.getBlockState(p);
        return s.isAir() || s.canBeReplaced() && s.getFluidState().isEmpty();
    }

    private boolean clear(ServerLevel level, BlockPos p) {
        return free(level, p) || (this.layout == Layout.FOREST || this.layout == Layout.STORM) && level.getBlockState(p).is(net.minecraft.tags.BlockTags.LEAVES);
    }

    /** 홀 바닥의 얕은 용암은 돌로 메운다. */
    private boolean lava(ServerLevel level, BlockPos p) {
        return (this.layout == Layout.MUSPEL || this.layout == Layout.VENOM) && level.getBlockState(p).is(Blocks.LAVA) && free(level, p.above());
    }

    /** 평평하고 비어 있는 자리의 바닥 블록. */
    private @Nullable BlockPos ground(ServerLevel level, int x, int z, Shape shape) {
        int w = rad(shape), height = switch (shape) { case SHELTER -> 7; case TOWER -> 11; case ROCK -> 5; default -> 4; };
        for (int y = this.anchor.getY() + (this.layout == Layout.ROOT ? 9 : 3); y >= this.anchor.getY() - 5; y--) {   // 예전 뿌리 방은 바닥이 여섯 칸 높다
            BlockPos g = new BlockPos(x, y, z);
            if (!(solid(level, g) && this.clear(level, g.above()) || this.lava(level, g))) continue;
            int bad = 0;
            for (int dx = -w; dx <= w; dx++) for (int dz = -w; dz <= w; dz++) {
                BlockPos c = g.offset(dx, 0, dz);
                boolean here = solid(level, c) && this.clear(level, c.above()) || this.lava(level, c), up = solid(level, c.above()) && free(level, c.above(2)), down = free(level, c) && solid(level, c.below());
                if (!here && !up && !down) return null;       // 물·용암·벼랑·건물
                if (!here) bad++;
                for (int k = 2; k <= height; k++) if (!this.clear(level, c.above(k))) return null;
                if (level.getBlockState(c).hasBlockEntity() || level.getBlockState(c.above()).hasBlockEntity()) return null;
            }
            return bad <= 12 ? g : null;
        }
        return null;
    }

    private void set(ServerLevel level, BlockPos p, BlockState s) {
        if (this.undo != null) this.undo.putIfAbsent(p.immutable(), level.getBlockState(p));
        if (!level.getBlockState(p).hasBlockEntity()) level.setBlock(p, s, Block.UPDATE_ALL);
    }

    private static BlockState pad(Kind k) {
        return ModBlocks.GIMMICK_PAD.get().defaultBlockState().setValue(GimmickPadBlock.KIND, k);
    }

    private void layPad(ServerLevel level, BlockPos p, Kind k) {
        if (free(level, p) && level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)) this.set(level, p, pad(k));
    }

    private void construct(ServerLevel level, Built b) {
        BlockPos g = b.ground;
        int w = rad(b.shape);
        BlockState stone = this.layout.stone, air = Blocks.AIR.defaultBlockState();
        Direction to = b.toCenter, side = to.getClockWise();
        if (b.shape != Shape.ROD_PADS) {   // 5×5 바닥을 고른다
            for (int dx = -w; dx <= w; dx++) for (int dz = -w; dz <= w; dz++) {
                BlockPos c = g.offset(dx, 0, dz);
                if (!solid(level, c)) set(level, c, stone);
                if (!level.getBlockState(c.above()).isAir()) set(level, c.above(), air);
                if (!level.getBlockState(c.above(2)).isAir()) set(level, c.above(2), air);
            }
        }
        switch (b.shape) {
            case POOL, PUDDLE -> {
                for (int dx = -w; dx <= w; dx++) for (int dz = -w; dz <= w; dz++) {
                    BlockPos c = g.offset(dx, 0, dz);
                    boolean rim = Math.max(Math.abs(dx), Math.abs(dz)) == w;
                    set(level, c.below(), stone);
                    set(level, c, rim ? stone : Blocks.WATER.defaultBlockState());
                }
            }
            case SHELTER -> {
                for (int s = -2; s <= 2; s++) for (int f = -2; f <= 2; f++) {
                    BlockPos c = g.relative(side, s).relative(to, f);
                    boolean wall = Math.abs(s) == 2 || f == -2;
                    for (int y = 1; y <= 3; y++) if (wall) set(level, c.above(y), stone);
                    for (int y = 4; y <= 6; y++) set(level, c.above(y), stone);      // 세 겹 지붕
                }
            }
            case BRAZIER -> {
                set(level, g.above(), stone);
                set(level, g.above(2), Blocks.CAMPFIRE.defaultBlockState());
            }
            case TOWER -> {
                for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int y = 1; y <= 8; y++) set(level, g.offset(dx, y, dz), stone);
                for (int y = 1; y <= 8; y++) set(level, g.relative(to, 2).above(y), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, to));
                for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) layPad(level, g.offset(dx, 9, dz), b.kind);
            }
            case ROD -> {
                set(level, g.above(), stone);
                set(level, g.above(2), stone);
                set(level, g.above(3), Blocks.LIGHTNING_ROD.defaultBlockState());
            }
            case PIT -> this.pit(level, b);
            case WELL -> {   // 여섯 칸 깊은 물 우물
                for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) for (int y = 0; y <= 6; y++) {
                    boolean in = Math.max(Math.abs(dx), Math.abs(dz)) < 2 && y < 6;
                    set(level, g.offset(dx, -y, dz), in ? Blocks.WATER.defaultBlockState() : stone);
                }
            }
            default -> { }
        }
        for (int dx = -w; dx <= w; dx++) for (int dz = -w; dz <= w; dz++) {
            if (b.shape == Shape.ROCK && Math.max(Math.abs(dx), Math.abs(dz)) < 2 && (dx != 0 || dz != 0)) continue;   // 바위가 솟을 자리는 가운데만 표시
            layPad(level, g.offset(dx, 1, dz), b.kind);
        }
    }

    /** 지하 구덩이: 가운데 사다리로 내려가면, 싸움터 바깥쪽에 돌 세 겹을 머리에 인 3×3 방이 있다. */
    private void pit(ServerLevel level, Built b) {
        BlockPos g = b.ground;
        BlockState stone = this.layout.stone, air = Blocks.AIR.defaultBlockState();
        Direction out = b.toCenter.getOpposite(), side = out.getClockWise();
        for (int f = -1; f <= 4; f++) for (int s = -2; s <= 2; s++) for (int y = 1; y <= 5; y++) set(level, g.relative(out, f).relative(side, s).below(y), stone);
        for (int y = 0; y <= 4; y++) set(level, g.below(y), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, out));
        for (int f = 1; f <= 3; f++) for (int s = -1; s <= 1; s++) for (int y = 3; y <= 4; y++) set(level, g.relative(out, f).relative(side, s).below(y), air);
        for (int f = 1; f <= 3; f++) for (int s = -1; s <= 1; s++) layPad(level, g.relative(out, f).relative(side, s).below(4), b.kind);
    }

    // ------------------------------------------------------------------ 발악 때

    /** 써야 할 장치를 부른다: 발판이 초록으로 빛나고, 바위가 솟는다. 초록 원 표시를 marks 에 넣는다. */
    public void call(ServerLevel level, Mob boss, int time, List<AttackMark> marks, Kind... kinds) {
        // 라이주가 싸움터 밖으로 나갔다: 20칸 안에 피뢰침이 없으면 지금 자리 둘레에 따로 세운다
        if (this.layout != null && this.extra == null && boss instanceof com.example.animalfolklore.entity.RaijuEntity && java.util.Arrays.asList(kinds).contains(Kind.ROD)
                && this.built.stream().noneMatch(b -> b.kind == Kind.ROD && b.ground.closerToCenterThan(boss.position(), 20.0))) {
            this.extra = new ArenaDevices();
            this.extra.call(level, boss, time, marks, kinds);
        }
        if (this.layout == null && java.util.Arrays.asList(kinds).contains(Kind.SHELTER) && boss instanceof com.example.animalfolklore.peril.HumbabaEntity) this.spring(level, boss.blockPosition(), Layout.FOREST);
        if (this.layout == null && java.util.Arrays.asList(kinds).contains(Kind.ROD) && boss instanceof com.example.animalfolklore.entity.RaijuEntity) this.spring(level, boss.blockPosition(), Layout.STORM);
        for (Built b : this.built) {
            if (!java.util.Arrays.asList(kinds).contains(b.kind)) continue;
            this.pads(level, b, p -> {
                level.setBlock(p, level.getBlockState(p).setValue(GimmickPadBlock.GLOW, GimmickPadBlock.CALLED), Block.UPDATE_CLIENTS);
                level.scheduleTick(p, ModBlocks.GIMMICK_PAD.get(), time + 20);
            });
            if (b.shape == Shape.ROCK) this.raise(level, b.ground);
            Vec3 at = Vec3.atBottomCenterOf(b.ground.above());
            AttackMark m = Cue.pool(level, boss, at, rad(b.shape) + 0.6, time, Cue.SAFE);
            if (m != null) marks.add(m);
            for (int y = 0; y < 12; y++) level.sendParticles(ParticleTypes.END_ROD, at.x, at.y + 6 + y, at.z, 2, 0.1, 0.4, 0.1, 0.0);   // 멀리서도 보이는 빛기둥
            level.playSound(null, b.ground, SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 1.5f, 1.4f);
        }
    }

    /** 싸움터가 없는 보스: 지금 자리 둘레에 돌 지붕이나 피뢰침을 잠깐 세운다. */
    private void spring(ServerLevel level, BlockPos at, Layout l) {
        this.layout = l;
        this.anchor = at.immutable();
        this.done = new boolean[this.layout.sites.length];
        this.undo = new java.util.LinkedHashMap<>();
        this.build(level, null);
    }

    /** 돌단 꼭대기의 빛나는 발판 위 (높이와 상관없이 안전). */
    public com.example.animalfolklore.combat.Desperation.Safe towerTop() {
        return (l, b, e) -> {
            for (Built t : this.built) if (t.shape == Shape.TOWER && e.getY() >= t.ground.getY() + 8.5 && Math.hypot(e.getX() - t.ground.getX() - 0.5, e.getZ() - t.ground.getZ() - 0.5) <= 2.4) return true;
            return false;
        };
    }

    /** 끝났다: 빛을 끄고 바위를 가라앉힌다. */
    public void quiet(ServerLevel level) {
        if (this.extra != null) {
            this.extra.quiet(level);
            this.extra = null;
        }
        for (Built b : this.built) this.pads(level, b, p -> level.setBlock(p, level.getBlockState(p).setValue(GimmickPadBlock.GLOW, GimmickPadBlock.OFF), Block.UPDATE_CLIENTS));
        for (BlockPos g : this.raised) this.sink(level, g);
        this.raised.clear();
        if (this.undo != null) {
            List<BlockPos> order = new ArrayList<>(this.undo.keySet());
            for (BlockPos p : order.reversed()) level.setBlock(p, this.undo.get(p), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            this.undo = null;
            this.built.clear();
            this.layout = null;
        }
    }

    /** 밟아서 금빛으로 켠 피뢰침의 수. */
    public int charged(ServerLevel level) {
        int n = 0;
        for (Built b : this.built) {
            if (b.kind != Kind.ROD) continue;
            boolean[] on = {false};
            this.pads(level, b, p -> on[0] |= level.getBlockState(p).getValue(GimmickPadBlock.GLOW) == GimmickPadBlock.CHARGED);
            if (on[0]) n++;
        }
        return n;
    }

    private void pads(ServerLevel level, Built b, java.util.function.Consumer<BlockPos> run) {
        int down = b.shape == Shape.PIT ? 4 : 0, up = b.shape == Shape.TOWER ? 9 : 1, wide = b.shape == Shape.PIT ? 3 : rad(b.shape);
        for (BlockPos p : BlockPos.betweenClosed(b.ground.offset(-wide, -down, -wide), b.ground.offset(wide, up, wide))) {
            if (level.getBlockState(p).is(ModBlocks.GIMMICK_PAD.get())) run.accept(p.immutable());
        }
    }

    private void raise(ServerLevel level, BlockPos g) {
        AABB box = new AABB(g).inflate(1, 0, 1).expandTowards(0, 4, 0);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box)) {   // 솟을 자리에 선 이는 옆으로 밀어낸다
            Vec3 d = new Vec3(e.getX() - g.getX() - 0.5, 0, e.getZ() - g.getZ() - 0.5);
            d = d.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : d.normalize();
            if (!(e instanceof Mob m && m.getBbWidth() > 2.0f)) e.teleportTo(g.getX() + 0.5 + d.x * 2.6, g.getY() + 1.1, g.getZ() + 0.5 + d.z * 2.6);
        }
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int y = 1; y <= 4; y++) {
            BlockPos p = g.offset(dx, y, dz);
            if (free(level, p) || level.getBlockState(p).is(ModBlocks.GIMMICK_PAD.get())) level.setBlock(p, this.layout.stone, Block.UPDATE_CLIENTS);
        }
        this.raised.add(g);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, g.getX() + 0.5, g.getY() + 1.0, g.getZ() + 0.5, 20, 1.5, 0.3, 1.5, 0.02);
        level.playSound(null, g, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 3.0f, 0.5f);
    }

    private void sink(ServerLevel level, BlockPos g) {
        boolean any = false;
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int y = 1; y <= 4; y++) {
            BlockPos p = g.offset(dx, y, dz);
            if (level.getBlockState(p).is(this.layout.stone.getBlock())) {
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                any = true;
            }
        }
        layPad(level, g.above(), Kind.ROCK);
        if (any) level.playSound(null, g, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 3.0f, 0.5f);
    }

    // ------------------------------------------------------------------ 개발용 (CI 서버 시험)

    /** 공중에 바닥을 깔고 배치마다 세운 뒤, 장치 자리에서 생존 판정이 되는지 본다. */
    public static void selfTest(ServerLevel level) {
        int ox = 40, oz = 40, y = 230;
        var boss = net.minecraft.world.entity.EntityType.IRON_GOLEM.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        var who = net.minecraft.world.entity.EntityType.VILLAGER.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        BlockPos anchor = new BlockPos(ox, y + 1, oz);
        for (Layout l : Layout.values()) {
            for (BlockPos p : BlockPos.betweenClosed(ox - 34, y - 8, oz - 34, ox + 34, y + 14, oz + 44)) {
                BlockState want = (p.getY() <= y ? Blocks.STONE : Blocks.AIR).defaultBlockState();
                if (level.getBlockState(p) != want) level.setBlock(p, want, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
            if (l == Layout.COLOSSEUM || l == Layout.SHRINE || l == Layout.SHRINE_OLD) for (Site s : l.sites) if (s.shape == Shape.ROD_PADS) {
                BlockPos r = new BlockPos(ox + (int) Math.round(Math.cos(Math.toRadians(s.angle)) * s.radius), y, oz + (int) Math.round(Math.sin(Math.toRadians(s.angle)) * s.radius));
                int h = l == Layout.COLOSSEUM ? 5 : 6;
                for (int k = 1; k <= h; k++) level.setBlock(r.above(k), Blocks.POLISHED_DEEPSLATE_WALL.defaultBlockState(), 2);
                level.setBlock(r.above(h + 1), Blocks.LIGHTNING_ROD.defaultBlockState(), 2);
            }
            boss.setPos(ox + 0.5, y + 1, oz + 0.5);
            ArenaDevices d = new ArenaDevices();
            d.layout = l;
            d.anchor = anchor;
            d.done = new boolean[l.sites.length];
            d.build(level, null);
            ArenaDevices again = new ArenaDevices();
            again.layout = l;
            again.anchor = anchor;
            again.done = new boolean[l.sites.length];
            again.build(level, null);
            boolean same = again.built.equals(d.built);
            d.call(level, boss, 40, new ArrayList<>(), Kind.values());
            StringBuilder out = new StringBuilder();
            for (Built b : d.built) {
                Vec3 at = Vec3.atBottomCenterOf(b.ground.above());
                Direction away = b.toCenter.getOpposite();
                at = switch (b.shape) {
                    case POOL, PUDDLE -> at.add(0, -1, 0);
                    case WELL -> at.add(0, -5.9, 0);
                    case BRAZIER, ROD, ROD_PADS, ROCK -> at.add(away.getStepX() * 2, 0.07, away.getStepZ() * 2);
                    case TOWER -> at.add(0, 8.07, 0);
                    case PIT -> at.add(away.getStepX() * 2, -5 + 0.07, away.getStepZ() * 2);
                    default -> at.add(0, 0.07, 0);
                };
                who.setPos(at);
                var test = new com.example.animalfolklore.combat.Desperation("x", 0.5f, 1, com.example.animalfolklore.combat.Desperation.Kind.HALF, 30);
                test.origin = boss.position();
                var safe = switch (b.kind) {
                    case WATER -> b.shape == Shape.WELL ? com.example.animalfolklore.combat.Desperation.underwater(4) : com.example.animalfolklore.combat.Desperation.inWater();
                    case SHELTER -> com.example.animalfolklore.combat.Desperation.covered(3);
                    case FIRE -> com.example.animalfolklore.combat.Desperation.nearHeat(3);
                    case HIGH -> d.towerTop();
                    case ROD -> com.example.animalfolklore.combat.Desperation.nearNamed("lightning_rod", 3);
                    case ROCK -> com.example.animalfolklore.combat.Desperation.hidden();
                };
                int[] pads = {0}, lit = {0};
                d.pads(level, b, p -> { pads[0]++; if (level.getBlockState(p).getValue(GimmickPadBlock.GLOW) == GimmickPadBlock.CALLED) lit[0]++; });
                boolean fits = level.noCollision(who, AABB.ofSize(who.position().add(0, 0.9, 0), 0.6, 1.8, 0.6));   // 플레이어 몸집
                out.append(' ').append(b.shape).append(safe.test(level, boss, who) && fits && pads[0] == lit[0] && pads[0] > 0 ? "=ok" : "=BAD").append('(').append(pads[0]).append(')');
            }
            int before = d.charged(level);
            for (Built b : d.built) if (b.kind == Kind.ROD) GimmickPadBlock.step(level, b.ground.offset(2, 1, 0), level.getBlockState(b.ground.offset(2, 1, 0)));
            int after = d.charged(level);
            d.quiet(level);
            int[] left = {0};
            for (Built b : d.built) d.pads(level, b, p -> { if (level.getBlockState(p).getValue(GimmickPadBlock.GLOW) != 0) left[0]++; });
            System.out.println("SMOKE devices " + l + " " + d.built.size() + "/" + l.sites.length + " same=" + same + " charged " + before + "->" + after + " leftover " + left[0] + out);
        }
        for (BlockPos p : BlockPos.betweenClosed(ox - 34, y - 8, oz - 34, ox + 34, y + 14, oz + 44)) if (!level.getBlockState(p).isAir()) level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    /** 진짜 구조물을 엔드의 빈 하늘에 짓고, 장치가 제 수만큼 서는지 본다. */
    public static void selfTestReal(ServerLevel end) {
        int n = 0;
        for (Layout l : Layout.values()) {
            if (l == Layout.NEST_OLD || l == Layout.FOREST || l == Layout.STORM || l == Layout.SHRINE_OLD) continue;
            BlockPos c = new BlockPos(-600, 70, -1800 + 300 * n++);
            var piece = switch (l) {
                case VOLCANO -> new com.example.animalfolklore.worldgen.VermilionVolcanoPiece(c, 7L);
                case DOME -> new com.example.animalfolklore.worldgen.BlackTortoiseTemplePiece(c, c.getY() + com.example.animalfolklore.worldgen.BlackTortoiseTemplePiece.SINK);
                case PLATEAU -> new com.example.animalfolklore.worldgen.AzureDragonIslandPiece(c.above(60), c.getY());
                case CAVERN -> new com.example.animalfolklore.worldgen.WhiteTigerShrinePiece(c);
                case COLOSSEUM -> new com.example.animalfolklore.norse.NorseSitePiece(com.example.animalfolklore.norse.NorseSitePiece.COLOSSEUM, c);
                case NEST -> new com.example.animalfolklore.worldgen.BifangNestPiece(c, 7L);
                case PEAK -> new com.example.animalfolklore.midboss.DenPiece(1, c);
                case MUSPEL, VENOM, ROOT -> new com.example.animalfolklore.norse.ygg.YggdrasilPiece(c);
                case SHORE -> new com.example.animalfolklore.imugi.ImugiPoolPiece(c);
                case SHRINE -> new com.example.animalfolklore.worldgen.RaijuNestPiece(c);
                default -> throw new IllegalStateException();
            };
            var box = piece.getBoundingBox();
            var fill = Blocks.STONE.defaultBlockState();
            for (int cx = c.getX() - 48 >> 4; cx <= c.getX() + 48 >> 4; cx++) for (int cz = c.getZ() - 48 >> 4; cz <= c.getZ() + 48 >> 4; cz++) {
                end.getChunk(cx, cz);
                if (l == Layout.COLOSSEUM || l == Layout.SHRINE || l == Layout.SHORE) for (BlockPos p : BlockPos.betweenClosed(cx << 4, c.getY() - 6, cz << 4, (cx << 4) + 15, c.getY(), (cz << 4) + 15)) end.setBlock(p, fill, 2 | 16);
                var cb = new net.minecraft.world.level.levelgen.structure.BoundingBox(cx << 4, end.getMinY(), cz << 4, (cx << 4) + 15, end.getMaxY(), (cz << 4) + 15);
                if (box.intersects(cb)) piece.postProcess(end, end.structureManager(), end.getChunkSource().getGenerator(), end.getRandom(), cb, new net.minecraft.world.level.ChunkPos(cx, cz), c);
            }
            BlockPos anchor = l == Layout.COLOSSEUM ? c.above() : l == Layout.PEAK ? com.example.animalfolklore.midboss.DenPiece.denStone(c).above() : l == Layout.MUSPEL ? c.offset(-30, 1, 0) : l == Layout.VENOM ? c.offset(30, 1, 0)
                    : l == Layout.ROOT ? c.offset(0, com.example.animalfolklore.norse.ygg.YggdrasilPiece.CH_FLOOR + 1, 0) : l == Layout.SHORE ? c : null;
            Block altar = switch (l) {
                case VOLCANO -> ModBlocks.VERMILION_ALTAR.get();
                case DOME -> ModBlocks.BLACK_TORTOISE_ALTAR.get();
                case PLATEAU -> ModBlocks.AZURE_DRAGON_ALTAR.get();
                case CAVERN -> ModBlocks.WHITE_TIGER_ALTAR.get();
                default -> ModBlocks.MIDBOSS_NEST.get();
            };
            if (anchor == null) for (BlockPos p : BlockPos.betweenClosed(c.offset(-30, -60, -30), c.offset(30, 75, 30))) if (end.getBlockState(p).is(altar)) anchor = p.immutable();
            if (anchor == null) {
                System.out.println("SMOKE arena " + l + " altar MISSING");
                continue;
            }
            if (l == Layout.CAVERN) anchor = anchor.offset(0, com.example.animalfolklore.worldgen.WhiteTigerShrinePiece.ARENA_DY, com.example.animalfolklore.worldgen.WhiteTigerShrinePiece.ARENA_DZ);
            if (l == Layout.DOME) for (BlockPos p : BlockPos.betweenClosed(anchor.offset(-34, 0, -34), anchor.offset(34, 16, 34)))
                if (end.getBlockState(p).is(Blocks.WATER) && p.distSqr(anchor.atY(p.getY())) < 34 * 34) end.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
            for (net.minecraft.world.entity.Entity e : end.getEntitiesOfClass(Mob.class, new AABB(anchor).inflate(70))) e.discard();
            ArenaDevices d = new ArenaDevices();
            d.layout = l;
            d.anchor = anchor;
            d.done = new boolean[l.sites.length];
            d.build(end, null);
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < d.done.length; i++) out.append(' ').append(l.sites[i].shape).append(d.done[i] ? "" : "-NONE");
            for (Built b : d.built) out.append(" [").append(b.ground.subtract(anchor).toShortString()).append(']');
            System.out.println("SMOKE arena " + l + " " + d.built.size() + "/" + l.sites.length + out);
            fitTest(end, anchor, l);
            if (l == Layout.CAVERN || l == Layout.DOME) com.example.animalfolklore.entity.BossScale.walkTest(end, anchor, l == Layout.CAVERN);
            var golem = net.minecraft.world.entity.EntityType.IRON_GOLEM.create(end, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            golem.setPos(Vec3.atBottomCenterOf(anchor));
            d.call(end, golem, 40, new ArrayList<>(), Kind.values());
            try {
                com.example.animalfolklore.dev.DevSection.dumpBlocks(end, anchor.offset(-34, l == Layout.NEST ? -22 : -8, -34), anchor.offset(34, 14, l == Layout.VOLCANO ? 48 : 34), "arena_" + l.name().toLowerCase(java.util.Locale.ROOT));
            } catch (Exception e) {
                System.out.println("SMOKE arena dump failed " + e);
            }
        }
        BlockPos c = new BlockPos(-600, 150, -2200);
        for (int dy = -40; dy <= 6; dy++) for (int dx = -46; dx <= 46; dx++) for (int dz = -46; dz <= 46; dz++)
            if (Math.sqrt(dx * dx + dz * dz) < 8 - dy * 0.95) end.setBlock(c.offset(dx, dy, dz), Blocks.STONE.defaultBlockState(), 2 | 16);
        var garden = new com.example.animalfolklore.worldgen.LuwuNestPiece(c);
        for (int cx = c.getX() - 48 >> 4; cx <= c.getX() + 48 >> 4; cx++) for (int cz = c.getZ() - 48 >> 4; cz <= c.getZ() + 48 >> 4; cz++)
            garden.postProcess(end, end.structureManager(), end.getChunkSource().getGenerator(), end.getRandom(), new net.minecraft.world.level.levelgen.structure.BoundingBox(cx << 4, end.getMinY(), cz << 4, (cx << 4) + 15, end.getMaxY(), (cz << 4) + 15), new net.minecraft.world.level.ChunkPos(cx, cz), c);
        try {
            com.example.animalfolklore.dev.DevSection.dumpBlocks(end, c.offset(-36, -20, -36), c.offset(36, 12, 36), "arena_luwu");
        } catch (Exception e) {
            System.out.println("SMOKE arena dump failed " + e);
        }
        springTest(end, c.offset(0, 60, 0), Layout.FOREST);
        springTest(end, c.offset(0, 60, 0), Layout.STORM);
    }

    /** 자동 시험: 커진 사방신의 몸 상자가 싸움터 가운데와 둘레 여덟 자리에 들어가는가 (장치에 막힌 자리도 센다). */
    private static void fitTest(ServerLevel end, BlockPos anchor, Layout l) {
        var type = switch (l) {
            case CAVERN -> com.example.animalfolklore.registry.ModEntities.WHITE_TIGER.get();
            case DOME -> com.example.animalfolklore.registry.ModEntities.BLACK_TORTOISE.get();
            case VOLCANO -> com.example.animalfolklore.registry.ModEntities.VERMILION_BIRD.get();
            case PLATEAU -> com.example.animalfolklore.registry.ModEntities.AZURE_DRAGON.get();
            default -> null;
        };
        if (type == null) return;
        double up = l == Layout.VOLCANO ? 30 : l == Layout.PLATEAU ? 20 : 0.3, ring = l == Layout.VOLCANO ? 18 : l == Layout.PLATEAU ? 30 : l == Layout.CAVERN ? 19 : 25;
        StringBuilder out = new StringBuilder("SMOKE fit " + l + " " + net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath() + " box " + type.getWidth() + "x" + type.getHeight());
        for (int i = -1; i < 8; i++) {
            double a = i * Math.PI / 4, r = i < 0 ? 0 : ring;
            out.append(i < 0 ? " center " : " ").append(end.noCollision(type.getDimensions().makeBoundingBox(anchor.getX() + 0.5 + Math.cos(a) * r, anchor.getY() + up, anchor.getZ() + 0.5 + Math.sin(a) * r)) ? "ok" : "blocked");
        }
        System.out.println(out);
    }

    /** 훔바바의 돌 지붕, 라이주의 피뢰침: 솟았다가 원래대로 돌아가는가. */
    private static void springTest(ServerLevel end, BlockPos c, Layout l0) {
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-16, -4, -16), c.offset(16, 9, 16))) {
            BlockState s = p.getY() < c.getY() ? Blocks.DIRT.defaultBlockState() : p.getY() == c.getY() + 6 && (p.getX() + p.getZ()) % 3 == 0 ? Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true) : Blocks.AIR.defaultBlockState();
            end.setBlock(p, s, 2 | 16);
        }
        java.util.function.Supplier<List<BlockState>> look = () -> {
            List<BlockState> l = new ArrayList<>();
            for (BlockPos p : BlockPos.betweenClosed(c.offset(-16, -6, -16), c.offset(16, 9, 16))) l.add(end.getBlockState(p));
            return l;
        };
        List<BlockState> before = look.get();
        ArenaDevices d = new ArenaDevices();
        d.spring(end, c, l0);
        int n = d.built.size();
        var who = net.minecraft.world.entity.EntityType.VILLAGER.create(end, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        int safe = 0;
        for (Built b : d.built) {
            who.setPos(Vec3.atBottomCenterOf(l0 == Layout.STORM ? b.ground.offset(2, 1, 2) : b.ground.above()));
            if ((l0 == Layout.STORM ? com.example.animalfolklore.combat.Desperation.nearNamed("lightning_rod", 3) : com.example.animalfolklore.combat.Desperation.covered(2)).test(end, who, who)) safe++;
        }
        d.quiet(end);
        System.out.println("SMOKE devices " + l0 + " spring " + n + " safe " + safe + " restored " + before.equals(look.get()));
    }
}
