package com.example.animalfolklore.norse.dvergr;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 드베르그 대장장이 마을 + 파프니르 굴의 배치 계산 (마인크래프트 클래스를 쓰지 않는 순수 자바: tools/village 에서 따로 돌려 그림·길 검사를 한다).
 * 좌표: x = 동서, y = 마을 첫 바닥 기준 높이, v = 입구(0)에서 안쪽으로 들어간 깊이 (월드에서는 북쪽 = -z).
 * <ul>
 *   <li>동굴 벽을 깎은 단(테라스)이 안쪽으로 갈수록 약 6칸씩 높아지고, 단을 받치는 벽마다 공방·주거 굴이 파여 있다. 윗단 바닥이 아랫집 지붕이다.</li>
 *   <li>크기마다 칸(너비 10) 수와 단 수가 다르다: 소형 3칸 2단, 중형 5칸 3단, 대형 7칸 4단.</li>
 *   <li>씨앗에 따라 집 종류·자리, 계단 자리, 집 앞줄의 들쭉날쭉함(0~2칸), 바닥 단차(0~1칸), 동굴 벽·천장·종유석이 달라진다.</li>
 *   <li>맨 윗단 안벽의 굴이 내리막으로 파프니르의 보물 굴까지 이어진다.</li>
 * </ul>
 */
public final class VillagePlan {
    public static final int SMALL = 0, MEDIUM = 1, LARGE = 2;
    /** 바위가 비었거나 용암일 때만 메우는 칸. */
    public static final String SHELL = "#shell";
    private static final int SW = 10, DEPTH = 13, FRONT = 12, STEP = 6, ENTRY = 18, TUNNEL = 22, CAVE = 24, LOW = -7;

    public enum Kind { SMITH, GRIND, ORDER, STORE, TRADE, HOME }

    /** 상자(table: 마을 상자 / 파프니르 굴 상자)와 주민 자리. */
    public record Spot(int x, int y, int v, String what) {}

    public final int size, slots, tiers, half;
    public final int minX, maxX, minY, maxY, minV, maxV;
    /** 이 깊이보다 앞이 마을, 뒤가 파프니르 굴. */
    public final int villageEnd;
    public final List<Spot> chests = new ArrayList<>(), folk = new ArrayList<>();
    public final Spot fafnir;
    public final List<String> palette = new ArrayList<>();
    private final Map<String, Integer> index = new HashMap<>();
    private final short[] cells;
    private final int[][] off, jit;
    private final int channel, tunnelSlot;
    private final long seed;
    private final Random rnd;
    private final int caveX, caveV, caveY;

    public VillagePlan(int size, long seed) {
        this.size = size;
        this.seed = seed;
        this.rnd = new Random(seed);
        this.slots = new int[]{3, 5, 7}[size];
        this.tiers = new int[]{2, 3, 4}[size];
        this.half = this.slots * SW / 2;
        this.villageEnd = riser(this.tiers) + 10;
        this.channel = size == SMALL ? -1 : (size == MEDIUM ? this.slots - 2 : 4) ;
        this.palette.add("");
        this.index.put("", 0);

        // ---- 자리 정하기
        this.off = new int[this.tiers + 1][this.slots];
        this.jit = new int[this.tiers + 1][this.slots];
        for (int i = 0; i <= this.tiers; i++) for (int s = 0; s < this.slots; s++) {
            this.off[i][s] = i == 0 ? 0 : this.rnd.nextInt(2);
            this.jit[i][s] = this.rnd.nextInt(3);
        }
        int forgeRow = 1, forgeSlot;
        do forgeSlot = this.rnd.nextInt(this.slots - 1); while (forgeSlot == this.channel || forgeSlot + 1 == this.channel);
        for (int i = 1; i <= 2; i++) this.off[i][forgeSlot + 1] = this.off[i][forgeSlot];
        this.jit[forgeRow][forgeSlot + 1] = this.jit[forgeRow][forgeSlot];
        int[] stair = new int[this.tiers];
        for (int i = 0; i < this.tiers; i++) {
            int s;
            do s = this.rnd.nextInt(this.slots);
            while (s == this.channel || (i == forgeRow && (s == forgeSlot || s == forgeSlot + 1)) || (i > 0 && this.slots > 3 && s == stair[i - 1]));
            stair[i] = s;
        }
        int ts;
        do ts = this.rnd.nextInt(this.slots); while (ts == this.channel);
        this.tunnelSlot = ts;

        this.caveX = Math.max(-this.half + 6, Math.min(this.half - 6, slotX(ts) + 5 + this.rnd.nextInt(13) - 6));
        this.caveV = riser(this.tiers) + TUNNEL + CAVE - 2;
        this.caveY = this.floor(this.tiers, ts) - 8;
        this.minX = Math.min(-this.half - 9, this.caveX - CAVE - 6);
        this.maxX = Math.max(this.half + 9, this.caveX + CAVE + 6);
        this.minY = LOW;
        this.maxY = this.tiers * STEP + 1 + 11 + new int[]{3, 5, 7}[size] + 3 + 5;
        this.minV = -ENTRY - 4;
        this.maxV = this.caveV + CAVE + 6;
        this.cells = new short[(this.maxX - this.minX + 1) * (this.maxY - this.minY + 1) * (this.maxV - this.minV + 1)];

        this.carveVillage();
        this.entryTunnel();
        this.dragonCave();
        this.dragonTunnel();
        if (this.channel >= 0) this.lavaChannel();
        else this.lavaPool();

        // ---- 집 채우기: 크기마다 꼭 있어야 할 것부터
        List<int[]> free = new ArrayList<>();
        for (int i = 0; i <= this.tiers; i++) for (int s = 0; s < this.slots; s++) {
            if (s == this.channel && i < this.tiers) continue;
            if (i < this.tiers && s == stair[i]) continue;
            if (i == forgeRow && (s == forgeSlot || s == forgeSlot + 1)) continue;
            if (i == this.tiers && (s == ts || s == this.channel)) continue;
            free.add(new int[]{i, s});
        }
        List<int[]> low = new ArrayList<>(), top = new ArrayList<>();
        for (int[] f : free) (f[0] == this.tiers ? top : low).add(f);
        java.util.Collections.shuffle(low, this.rnd);
        List<Kind> want = new ArrayList<>(List.of(Kind.STORE, Kind.ORDER, Kind.SMITH, Kind.TRADE));
        if (size >= MEDIUM) want.addAll(List.of(Kind.GRIND, Kind.STORE, Kind.SMITH, Kind.HOME, Kind.HOME));
        if (size >= LARGE) want.addAll(List.of(Kind.STORE, Kind.GRIND, Kind.SMITH, Kind.HOME, Kind.ORDER, Kind.HOME, Kind.SMITH, Kind.GRIND));
        Kind[] extra = {Kind.SMITH, Kind.GRIND, Kind.HOME};
        if (size == SMALL) top.add(0, low.size() > 3 ? low.remove(low.size() - 1) : top.get(0));
        for (int i = 0; i < low.size(); i++) this.house(low.get(i)[0], low.get(i)[1], i < want.size() ? want.get(i) : extra[this.rnd.nextInt(3)]);
        for (int i = 0; i < top.size(); i++) if (i == 0 || top.get(i) != top.get(0)) this.house(top.get(i)[0], top.get(i)[1], i == 0 && size == SMALL ? Kind.GRIND : Kind.HOME);
        this.forge(forgeRow, forgeSlot);
        for (int i = 0; i < this.tiers; i++) this.stairs(i, stair[i]);
        this.fafnir = new Spot(this.caveX, this.caveY + 6, this.caveV, "fafnir");
    }

    // ---------------------------------------------------------------- 칸 읽고 쓰기
    private int at(int x, int y, int v) {
        if (x < this.minX || x > this.maxX || y < this.minY || y > this.maxY || v < this.minV || v > this.maxV) return -1;
        return ((v - this.minV) * (this.maxY - this.minY + 1) + (y - this.minY)) * (this.maxX - this.minX + 1) + (x - this.minX);
    }

    /** 블록 상태 글 ("" = 손대지 않음, SHELL = 비었으면 메움). */
    public String get(int x, int y, int v) {
        return this.palette.get(this.id(x, y, v));
    }

    public int id(int x, int y, int v) {
        int i = this.at(x, y, v);
        return i < 0 ? 0 : this.cells[i];
    }

    private void set(int x, int y, int v, String st) {
        int i = this.at(x, y, v);
        if (i < 0) return;
        Integer k = this.index.get(st);
        if (k == null) {
            k = this.palette.size();
            this.palette.add(st);
            this.index.put(st, k);
        }
        this.cells[i] = k.shortValue();
    }

    private void fill(int x, int y, int v, String st) {      // 아직 비어 있을 때만
        if (this.id(x, y, v) == 0) this.set(x, y, v, st);
    }

    private boolean air(int x, int y, int v) {
        return this.get(x, y, v).equals("air");
    }

    // ---------------------------------------------------------------- 치수
    private static int riser(int i) {
        return FRONT + i * DEPTH;
    }

    private int slotX(int s) {
        return -this.half + s * SW;
    }

    private int slotOf(int x) {
        return Math.max(0, Math.min(this.slots - 1, Math.floorDiv(x + this.half, SW)));
    }

    private int floor(int i, int s) {
        return i * STEP + this.off[i][s];
    }

    private int line(int i, int s) {
        return riser(i) + this.jit[i][s];
    }

    private int terrace(int x, int v) {
        int s = this.slotOf(x), i = 0;
        while (i < this.tiers && v >= this.line(i, s)) i++;
        return i;
    }

    private double hash(int x, int y, int z) {
        long h = x * 374761393L + y * 668265263L + z * 2147483647L + this.seed * 31 + 1442695040888963407L;
        h = (h ^ (h >>> 13)) * 1274126177L;
        return ((h ^ (h >>> 16)) & 0xFFFF) / 65535.0;
    }

    private double noise(double x, double z, double s, int salt) {
        double fx = x / s, fz = z / s;
        int ix = (int) Math.floor(fx), iz = (int) Math.floor(fz);
        double tx = fx - ix, tz = fz - iz;
        tx = tx * tx * (3 - 2 * tx);
        tz = tz * tz * (3 - 2 * tz);
        double a = this.hash(ix, salt, iz), b = this.hash(ix + 1, salt, iz), c = this.hash(ix, salt, iz + 1), d = this.hash(ix + 1, salt, iz + 1);
        return (a + (b - a) * tx) * (1 - tz) + (c + (d - c) * tx) * tz;
    }

    // ---------------------------------------------------------------- 재료
    private String rock(int x, int y, int v) {
        double n = this.noise(x + y * 0.7, v - y * 0.7, 5, 11);
        if (n > 0.72) return "blackstone";
        if (n < 0.2) return "basalt[axis=y]";
        return this.hash(x, y, v) < 0.006 ? "nether_gold_ore" : "netherrack";
    }

    private String ground(int x, int v) {
        double n = this.noise(x, v, 6, 21), m = this.noise(x, v, 4, 22);     // 덩어리로 바뀌는 바닥 (점박이로 섞지 않는다)
        if (n > 0.78) return "netherrack";
        return m > 0.62 ? "blackstone" : m < 0.22 ? "deepslate" : "cobbled_deepslate";
    }

    // ---------------------------------------------------------------- 굴 파기
    private int width(int v) {
        return this.half + 1 + (int) Math.round(this.noise(v, 7, 5, 31) * 4);
    }

    private int ceiling(int x, int v) {
        double rise = STEP * Math.max(0, Math.min(this.tiers, (v - 5) / (double) DEPTH));
        double arch = new int[]{3, 5, 7}[this.size] * Math.cos(Math.PI * 0.5 * Math.min(1, Math.abs(x) / (double) (this.half + 5)));
        int c = (int) Math.round(rise + 9 + arch + this.noise(x, v, 7, 41) * 4);
        int edge = Math.min(this.width(v) - Math.abs(x), Math.min(v + 2, riser(this.tiers) + 4 - v));
        if (edge < 4) c -= (4 - edge) * (4 - edge) / 3;
        int s = this.slotOf(x);
        return Math.max(c, this.floor(this.terrace(x, v), s) + 5);
    }

    private void carveVillage() {
        int back = riser(this.tiers) + 14;
        for (int v = -7; v <= back; v++) for (int x = this.minX; x <= this.maxX; x++) {
            int w = this.width(v), s = this.slotOf(x), t = this.terrace(x, v);
            boolean inside = v >= 0 && Math.abs(x) <= w && v < this.line(this.tiers, s);
            boolean near = v >= -5 && Math.abs(x) <= w + 5;
            if (!near) continue;
            int f = this.floor(t, s), c = this.ceiling(x, Math.max(0, Math.min(v, riser(this.tiers))));
            if (!inside) {
                for (int y = LOW; y <= c + 4; y++) this.set(x, y, v, SHELL);
                continue;
            }
            for (int y = LOW; y < f; y++) this.set(x, y, v, y < -2 ? SHELL : this.rock(x, y, v));
            this.set(x, f, v, this.ground(x, v));
            for (int y = f + 1; y <= c; y++) this.set(x, y, v, "air");
            for (int y = c + 1; y <= c + 4; y++) this.set(x, y, v, SHELL);
            // 종유석: 현무암 기둥이 천장에서 늘어진다
            double d = this.noise(x, v, 3, 51);
            if (d > 0.86 && c - f > 9) for (int y = c; y > c - (int) ((d - 0.86) * 60) - 1 && y > f + 6; y--) this.set(x, y, v, "basalt[axis=y]");
        }
        // 단차: 옆 칸이 한 칸 낮으면 낮은 쪽에 반 블록
        for (int v = 0; v < back; v++) for (int s = 0; s + 1 < this.slots; s++) {
            int xl = this.slotX(s) + SW - 1, xr = xl + 1;
            int fl = this.floor(this.terrace(xl, v), s), fr = this.floor(this.terrace(xr, v), s + 1);
            if (Math.abs(fl - fr) != 1) continue;
            int lx = fl < fr ? xl : xr, ly = Math.min(fl, fr);
            if (this.air(lx, ly + 1, v)) this.set(lx, ly + 1, v, "blackstone_slab[type=bottom]");
        }
        // 길가의 바위: 벽 가까이에 현무암·네더랙 덩이
        for (int n = 0; n < 6 + this.slots * 3; n++) {
            int v = 2 + this.rnd.nextInt(riser(this.tiers) - 3), side = this.rnd.nextBoolean() ? 1 : -1;
            int x = side * (this.half - this.rnd.nextInt(2) + 1), h = 1 + this.rnd.nextInt(3);
            int f = this.floor(this.terrace(x, v), this.slotOf(x));
            for (int y = f + 1; y <= f + h; y++) if (this.air(x, y, v)) this.set(x, y, v, "basalt[axis=y]");
            if (this.air(x - side, f + 1, v)) this.set(x - side, f + 1, v, "netherrack");
        }
    }

    /** 바깥 동굴에서 들어오는 길: 검은 돌 문틀이 선 굴. */
    private void entryTunnel() {
        for (int v = -ENTRY - 3; v <= 1; v++) for (int x = -7; x <= 7; x++) for (int y = -3; y <= 9; y++) {
            boolean open = Math.abs(x) <= 3 && y >= 1 && y <= 5 - (Math.abs(x) == 3 ? 1 : 0);
            if (open) this.set(x, y, v, "air");
            else if (v > 0) continue;
            else if (y == 0 && Math.abs(x) <= 3) this.set(x, y, v, this.ground(x, v));
            else if (v >= -ENTRY && this.id(x, y, v) == 0) this.set(x, y, v, SHELL);
            else if (v < -ENTRY && Math.abs(x) <= 3 && y < 0) this.fill(x, y, v, SHELL);
        }
        for (int v : new int[]{0, -9, -ENTRY}) {
            for (int y = 1; y <= 5; y++) for (int s = -1; s <= 1; s += 2) this.set(s * 4, y, v, "polished_blackstone_bricks");
            for (int x = -4; x <= 4; x++) this.set(x, 6, v, x == 0 ? "chiseled_polished_blackstone" : "polished_blackstone_bricks");
            for (int s = -1; s <= 1; s += 2) this.set(s * 3, 5, v, "polished_blackstone_brick_stairs[facing=" + (s < 0 ? "west" : "east") + ",half=top]");
            for (int s = -1; s <= 1; s += 2) this.set(s * 2, 5, v, "lantern[hanging=true]");
        }
    }

    // ---------------------------------------------------------------- 용암
    /** 중형·대형: 단마다 바닥을 가르는 용암 도랑, 단 사이는 용암 폭포. 단마다 다리 하나. */
    private void lavaChannel() {
        int x0 = this.slotX(this.channel), end = riser(this.tiers) - 3;
        for (int v = 3; v <= end; v++) {
            int bend = v;                                                    // 폭포 앞뒤에서는 도랑이 곧다
            for (int i = 0; i < this.tiers; i++) if (Math.abs(v - this.line(i, this.channel)) <= 2) bend = this.line(i, this.channel);
            int cx = x0 + 5 + (int) Math.round(Math.sin(bend / 6.0 + this.seed % 7) * 1.4), t = this.terrace(cx, v);
            int f = this.floor(t, this.channel);
            for (int x = cx - 2; x <= cx + 2; x++) {
                boolean wall = Math.abs(x - cx) == 2 || v == 3 || v == end;
                if (wall) {
                    for (int y = f - 4; y < f; y++) this.set(x, y, v, "basalt[axis=y]");
                    this.set(x, f, v, "polished_blackstone");
                    continue;
                }
                this.set(x, f - 4, v, "magma_block");
                for (int y = f - 3; y <= f - 2; y++) this.set(x, y, v, "lava");
                this.set(x, f - 1, v, "air");
                this.set(x, f, v, "air");
            }
            if (t > 0 && v == this.line(t - 1, this.channel)) {             // 폭포: 윗단 도랑 끝에서 아랫단 도랑으로
                int fb = this.floor(t - 1, this.channel);
                for (int x = cx - 1; x <= cx + 1; x++) {
                    for (int y = fb - 3; y <= f - 2; y++) this.set(x, y, v, "lava");
                }
                for (int y = fb - 3; y <= f; y++) for (int s = -2; s <= 2; s += 4) this.set(cx + s, y, v, "polished_basalt[axis=y]");
            }
        }
        for (int t = 0; t <= this.tiers; t++) {                              // 다리
            int v0 = t == 0 ? 5 : riser(t - 1) + 6, f = this.floor(t, this.channel);
            for (int v = v0; v <= v0 + 2; v++) for (int x = x0; x <= x0 + SW - 1; x++) {
                if (!this.get(x, f, v).equals("air") && !this.get(x, f, v).startsWith("lava")) continue;
                this.set(x, f, v, "polished_blackstone_bricks");
            }
            for (int v : new int[]{v0 - 1, v0 + 3}) for (int x = x0 + 1; x <= x0 + SW - 2; x++) {
                if (this.get(x, f, v).equals("air")) {                        // 난간 밑 널
                    this.set(x, f, v, "polished_blackstone_bricks");
                    if (this.air(x, f + 1, v)) this.set(x, f + 1, v, "crimson_fence[east=true,west=true]");
                }
            }
            for (int v : new int[]{v0 - 1, v0 + 3}) for (int x : new int[]{x0 + 1, x0 + SW - 2}) {
                if (this.solidAt(x, f, v) && this.air(x, f + 1, v) && this.air(x, f + 2, v)) {
                    this.set(x, f + 1, v, "polished_blackstone_wall");
                    this.set(x, f + 2, v, "lantern");
                }
            }
        }
    }

    /** 소형: 앞쪽 구석의 작은 용암 웅덩이. */
    private void lavaPool() {
        int side = this.rnd.nextBoolean() ? 1 : -1;
        for (int v = 1; v <= 8; v++) for (int x = 6; x <= this.half + 6; x++) {
            double d = Math.hypot((x - this.half + 1) / 5.0, (v - 4) / 3.5);
            if (d > 1.25 || !this.get(side * x, 1, v).equals("air")) continue;
            this.set(side * x, -2, v, "magma_block");
            this.set(side * x, -1, v, d > 1 ? "blackstone" : "lava");
            this.set(side * x, 0, v, d > 1 ? "blackstone" : "lava");
            if (d > 1 && this.hash(x, 9, v) < 0.4) this.set(side * x, 1, v, "basalt[axis=y]");
        }
    }

    private boolean solidAt(int x, int y, int v) {
        String s = this.get(x, y, v);
        return !s.isEmpty() && !s.equals("air") && !s.equals("lava") && !s.contains("slab") && !s.contains("lantern") && !s.contains("fence");
    }

    // ---------------------------------------------------------------- 계단
    private void stairs(int i, int s) {
        int x0 = this.slotX(s) + 3, lo = this.floor(i, s), hi = this.floor(i + 1, s), l = this.line(i, s);
        for (int k = 1; k <= hi - lo; k++) for (int x = x0; x <= x0 + 3; x++) {
            int v = l + k - 1;
            this.set(x, lo + k, v, "blackstone_stairs[facing=north]");
            this.set(x, lo + k - 1, v, "blackstone");
            for (int y = lo + k + 1; y <= hi + 3; y++) if (!this.get(x, y, v).equals(SHELL)) this.set(x, y, v, "air");
        }
        for (int k = 0; k < hi - lo - 1; k++) for (int x : new int[]{x0 - 1, x0 + 4}) if (this.air(x, hi + 1, l + k)) this.set(x, hi + 1, l + k, "blackstone_wall");
        for (int x : new int[]{x0 - 1, x0 + 4}) if (this.air(x, lo + 1, l - 1) && this.air(x, lo + 2, l - 1)) {
            this.set(x, lo + 1, l - 1, "polished_blackstone_wall");
            this.set(x, lo + 2, l - 1, "lantern");
        }
    }

    // ---------------------------------------------------------------- 집
    /** 벽을 파낸 방 한 칸: 검은 돌 벽돌 문틀 + 나무로 두른 안쪽. n = 칸 수(대장간은 2). */
    private int[] shell(int i, int s, int n, int deep, boolean wood) {
        int x0 = this.slotX(s), last = n * SW - 1, l = this.line(i, s), fl = this.floor(i, s);
        int nf = i == this.tiers ? fl + STEP : this.floor(i + 1, s);
        String br = "polished_blackstone_bricks";
        for (int c = 0; c <= last; c++) for (int k = 0; k <= deep; k++) for (int y = fl; y <= nf; y++) {
            int x = x0 + c, v = l + k;
            String st;
            if (y == fl) st = k == 0 || !wood ? (this.hash(x, y, v) < 0.12 ? "cracked_polished_blackstone_bricks" : br) : "spruce_planks";
            else if (y == nf) st = k == 0 || i == this.tiers ? br : null;
            else if (k == 0) {
                if (c == 0 || c == last) st = br;
                else if (y == nf - 1) st = br;
                else if (c == 1 || c == last - 1) st = y == nf - 2 ? br : "polished_basalt[axis=y]";
                else if (y == nf - 2 && (c == 2 || c == last - 2)) st = "polished_blackstone_brick_stairs[facing=" + (c == 2 ? "west" : "east") + ",half=top]";
                else st = "air";
            } else if (c == 0 || c == last || k == deep) {
                st = (c + k) % 4 == 3 ? "stripped_spruce_log[axis=y]" : "dark_oak_planks";
            } else if (y == nf - 1 && nf - fl >= STEP) st = k % 2 == 0 ? "stripped_spruce_log[axis=x]" : "spruce_planks";
            else st = "air";
            if (st != null) this.set(x, y, v, st);
        }
        if (i == this.tiers) for (int c = 0; c <= last; c++) for (int k = -0; k <= deep + 1; k++) for (int y = fl - 1; y <= nf + 2; y++) this.fill(x0 + c, y, l + k, SHELL);
        // 문틀 위 돌머리 (윗단 난간 노릇)
        for (int c = 1; c < last; c++) {
            boolean mid = Math.abs(c - last / 2.0) < last * 0.3;
            if (i < this.tiers && this.air(x0 + c, nf + 1, l)) this.set(x0 + c, nf + 1, l, mid ? br : "polished_blackstone_brick_slab[type=bottom]");
            else if (i == this.tiers && this.id(x0 + c, nf + 1, l - 1) != 0 && mid) this.set(x0 + c, nf, l - 1, "polished_blackstone_brick_slab[type=top]");
        }
        // 등불: 방 앞쪽 천장 양끝
        int ly = nf - fl >= STEP ? nf - 2 : nf - 1;
        this.set(x0 + 2, ly, l + 1, "lantern[hanging=true]");
        this.set(x0 + last - 2, ly, l + 1, "lantern[hanging=true]");
        if (this.air(x0, fl + 1, l - 1) && this.air(x0, fl + 2, l - 1) && this.solidAt(x0, fl, l - 1) && this.rnd.nextInt(3) > 0) {   // 집 앞 등불 기둥
            this.set(x0, fl + 1, l - 1, "polished_blackstone_wall");
            this.set(x0, fl + 2, l - 1, "lantern");
        }
        return new int[]{x0, l, fl, nf};
    }

    private void house(int i, int s, Kind kind) {
        int[] q = this.shell(i, s, 1, 6, kind == Kind.HOME || kind == Kind.TRADE);
        int x0 = q[0], l = q[1], y = q[2] + 1;
        boolean flip = this.rnd.nextBoolean();
        java.util.function.IntUnaryOperator cx = c -> x0 + (flip ? SW - 1 - c : c);
        String e = flip ? "west" : "east", w = flip ? "east" : "west";
        switch (kind) {
            case SMITH -> {
                this.set(cx.applyAsInt(2), y, l + 5, "furnace[facing=south,lit=true]");
                this.set(cx.applyAsInt(2), y + 1, l + 5, "furnace[facing=south,lit=true]");
                this.set(cx.applyAsInt(3), y, l + 5, "blast_furnace[facing=south,lit=true]");
                this.set(cx.applyAsInt(3), y + 1, l + 5, "stone_brick_wall");
                this.set(cx.applyAsInt(5), y, l + 5, "smithing_table");
                this.set(cx.applyAsInt(6), y, l + 3, "anvil[facing=" + e + "]");
                this.set(cx.applyAsInt(8), y, l + 5, "barrel[facing=up]");
                this.set(cx.applyAsInt(8), y + 1, l + 5, "barrel[facing=south]");
                this.set(cx.applyAsInt(8), y, l + 4, "water_cauldron[level=3]");
            }
            case GRIND -> {
                this.set(cx.applyAsInt(4), y, l + 3, "grindstone[face=floor,facing=" + e + "]");
                this.set(cx.applyAsInt(6), y, l + 5, "crafting_table");
                this.set(cx.applyAsInt(7), y, l + 5, "stonecutter[facing=south]");
                this.set(cx.applyAsInt(1), y, l + 5, "barrel[facing=up]");
                this.set(cx.applyAsInt(1), y, l + 4, "barrel[facing=" + e + "]");
                this.set(cx.applyAsInt(1), y + 1, l + 5, "barrel[facing=south]");
                this.set(cx.applyAsInt(8), y, l + 3, "fletching_table");
                this.set(cx.applyAsInt(3), y, l + 5, "smithing_table");
            }
            case ORDER -> {
                for (int c = 3; c <= 6; c++) this.set(cx.applyAsInt(c), y, l + 2, c == 4 ? "smithing_table" : "chiseled_nether_bricks");
                this.set(cx.applyAsInt(2), y, l + 5, "chiseled_bookshelf[facing=south,slot_0_occupied=true,slot_2_occupied=true,slot_4_occupied=true]");
                this.set(cx.applyAsInt(2), y + 1, l + 5, "bookshelf");
                this.set(cx.applyAsInt(5), y, l + 5, "anvil[facing=east]");
                this.set(cx.applyAsInt(7), y, l + 5, "lectern[facing=south]");
                this.set(cx.applyAsInt(8), y, l + 5, "blast_furnace[facing=south,lit=true]");
            }
            case TRADE -> {
                for (int c = 3; c <= 7; c++) this.set(cx.applyAsInt(c), y, l + 2, "crimson_planks");
                this.set(cx.applyAsInt(3), y + 1, l + 2, "copper_lantern");
                this.set(cx.applyAsInt(2), y, l + 5, "barrel[facing=up]");
                this.set(cx.applyAsInt(3), y, l + 5, "barrel[facing=south]");
                this.set(cx.applyAsInt(2), y + 1, l + 5, "barrel[facing=south]");
                this.set(cx.applyAsInt(6), y, l + 5, "cartography_table");
                this.set(cx.applyAsInt(7), y, l + 5, "crafting_table");
            }
            case STORE -> {
                this.set(cx.applyAsInt(1), y, l + 5, "iron_block");
                this.set(cx.applyAsInt(2), y, l + 5, "iron_block");
                this.set(cx.applyAsInt(4), y, l + 5, "gold_block");
                this.set(cx.applyAsInt(6), y, l + 5, "copper_block");
                this.set(cx.applyAsInt(7), y, l + 5, "copper_block");
                this.set(cx.applyAsInt(7), y + 1, l + 5, "copper_block");
                for (int c : new int[]{1, 8}) this.set(cx.applyAsInt(c), y, l + 4, "barrel[facing=up]");
                this.chest(cx.applyAsInt(3), y, l + 3, "south", "dvergr_village");
                this.chest(cx.applyAsInt(6), y, l + 3, "south", "dvergr_village");
            }
            case HOME -> {
                this.set(cx.applyAsInt(1), y, l + 4, "spruce_slab[type=top]");
                this.set(cx.applyAsInt(1), y, l + 5, "spruce_slab[type=top]");
                this.set(cx.applyAsInt(1), y + 1, l + 4, "red_carpet");
                this.set(cx.applyAsInt(1), y + 1, l + 5, "white_carpet");
                this.set(cx.applyAsInt(8), y, l + 5, "crafting_table");
                this.set(cx.applyAsInt(7), y, l + 5, "barrel[facing=up]");
                this.set(cx.applyAsInt(5), y, l + 5, "smoker[facing=south,lit=true]");
                this.set(cx.applyAsInt(6), y, l + 3, "spruce_fence");
                this.set(cx.applyAsInt(6), y + 1, l + 3, "spruce_pressure_plate");
                this.set(cx.applyAsInt(7), y, l + 3, "spruce_stairs[facing=" + e + "]");
                this.set(cx.applyAsInt(3), y, l + 3, "red_carpet");
                this.set(cx.applyAsInt(4), y, l + 3, "red_carpet");
            }
        }
        this.folk.add(new Spot(x0 + (flip ? 3 : 6) - (flip ? -1 : 1), y, l + 4, kind.name()));
    }

    /** 공동 대장간 (두 칸): 가운데 용암 화덕, 양옆 용광로 줄, 모루 둘. */
    private void forge(int i, int s) {
        int[] q = this.shell(i, s, 2, 8, false);
        int x0 = q[0], l = q[1], y = q[2] + 1, nf = q[3];
        for (int c = 1; c <= 18; c++) {                                       // 안벽 용광로 줄
            if (c >= 7 && c <= 12) continue;
            boolean f = c >= 3 && c <= 16;
            this.set(x0 + c, y, l + 7, f ? (c % 2 == 0 ? "blast_furnace[facing=south,lit=true]" : "furnace[facing=south,lit=true]") : "barrel[facing=up]");
            if (f && c != 3 && c != 16) this.set(x0 + c, y + 1, l + 7, "blast_furnace[facing=south,lit=true]");
        }
        for (int c = 7; c <= 12; c++) for (int k = 5; k <= 7; k++) {           // 화덕: 돌 테두리 안 용암, 벽을 타고 내리는 용암 줄기
            boolean in = c >= 8 && c <= 11 && k >= 6;
            this.set(x0 + c, y, l + k, in ? "lava" : "polished_blackstone_bricks");
            if (k == 5 && (c == 7 || c == 12)) this.set(x0 + c, y + 1, l + k, "polished_blackstone_wall");
            if (k == 7 && in) for (int yy = y + 1; yy < nf; yy++) this.set(x0 + c, yy, l + k, c == 9 || c == 10 ? "lava" : "polished_blackstone_bricks");
            if (k > 5 && (c == 7 || c == 12)) for (int yy = y + 1; yy < nf; yy++) this.set(x0 + c, yy, l + k, "polished_blackstone_bricks");
        }
        this.set(x0 + 5, y, l + 4, "anvil[facing=east]");
        this.set(x0 + 14, y, l + 4, "anvil[facing=west]");
        this.set(x0 + 3, y, l + 4, "smithing_table");
        this.set(x0 + 16, y, l + 4, "grindstone[face=floor,facing=east]");
        this.set(x0 + 1, y, l + 4, "water_cauldron[level=3]");
        this.set(x0 + 18, y, l + 4, "lava_cauldron");
        int ly = nf - (nf - q[2] >= STEP ? 2 : 1);
        for (int c : new int[]{7, 12}) this.set(x0 + c, ly, l + 3, "lantern[hanging=true]");
        for (int c : new int[]{4, 15}) if (this.air(x0 + c, nf - 1, l - 1)) this.set(x0 + c, nf - 1, l - 1, "red_wall_banner[facing=south]");
        this.folk.add(new Spot(x0 + 6, y, l + 3, "SMITH"));
        this.folk.add(new Spot(x0 + 13, y, l + 3, "SMITH"));
        this.folk.add(new Spot(x0 + 9, y, l + 2, "SMITH"));
    }

    private void chest(int x, int y, int v, String face, String table) {
        this.set(x, y, v, "chest[facing=" + face + "]");
        this.chests.add(new Spot(x, y, v, table));
    }

    // ---------------------------------------------------------------- 파프니르 굴
    private void dragonTunnel() {
        int l = this.line(this.tiers, this.tunnelSlot) - 1, top = this.floor(this.tiers, this.tunnelSlot), x0 = this.slotX(this.tunnelSlot) + 5;
        int end = this.caveV - CAVE + 6;
        for (int v = l; v <= end; v++) {
            double t = (v - l) / (double) (end - l);
            int cx = (int) Math.round(x0 + (this.caveX - x0) * t * t * (3 - 2 * t));
            int f = top - (int) Math.max(0, Math.min(8, (v - l - 3) / 2));
            int fPrev = top - (int) Math.max(0, Math.min(8, (v - 1 - l - 3) / 2));
            for (int x = cx - 9; x <= cx + 9; x++) for (int y = f - 4; y <= f + 11; y++) {
                double d = Math.hypot((x - cx) / 4.6, (y - f - 2.2) / 4.6) + (this.noise(x + y * 3, v, 3, 61) - 0.5) * 0.25;
                boolean open = y > f && d < 1;
                if (open) this.set(x, y, v, "air");
                else if (y == f && Math.abs(x - cx) <= 5) this.set(x, y, v, this.ground(x, v).equals("netherrack") ? "blackstone" : this.ground(x, v));
                else if (d < 1.45 && v > l && !this.air(x, y, v)) this.set(x, y, v, this.noise(x + y, v - y, 4, 62) < 0.65 ? "blackstone" : "basalt[axis=y]");
                else if (v > l) this.fill(x, y, v, SHELL);
            }
            if (f < fPrev) for (int x = cx - 4; x <= cx + 4; x++) if (this.air(x, f + 1, v)) this.set(x, f + 1, v, "blackstone_stairs[facing=south]");
            if ((v - l) % 6 == 2) for (int s = -1; s <= 1; s += 2) {
                int x = cx + s * 3, y = f + (f < fPrev ? 2 : 1);
                if (this.air(x, y, v) && this.air(x, y + 1, v) && f == fPrev) {
                    this.set(x, y, v, "polished_blackstone_wall");
                    this.set(x, y + 1, v, "soul_lantern");
                }
            }
        }
    }

    private void dragonCave() {
        int f = this.caveY;
        for (int v = this.caveV - CAVE - 5; v <= this.maxV; v++) for (int x = this.caveX - CAVE - 5; x <= this.caveX + CAVE + 5; x++) {
            double r = Math.hypot(x - this.caveX, v - this.caveV), rim = CAVE - 3 + this.noise(x, v, 6, 71) * 4;
            if (r > rim + 5) continue;
            double q = r / rim;
            int h = q >= 1 ? 0 : (int) Math.round(18 * Math.sqrt(1 - q * q) + this.noise(x, v, 5, 72) * 2);
            if (q < 1) h = Math.max(h, 3);
            for (int y = f - 5; y <= f + h + 5; y++) {
                if (this.id(x, y, v) != 0 && !this.get(x, y, v).equals(SHELL)) continue;
                if (q >= 1 || y > f + h || y < f - 1) this.set(x, y, v, SHELL);
                else if (y <= f) this.set(x, y, v, this.noise(x, v, 4, 73) > 0.7 ? "magma_block" : this.noise(x, v, 5, 76) < 0.6 ? "blackstone" : "smooth_basalt");
                else this.set(x, y, v, "air");
            }
            if (q < 1) {
                // 보물더미: 검은 돌 언덕을 금이 덮는다
                double m = Math.hypot(x - this.caveX, (v - this.caveV - 2) * 1.1);
                int top = (int) Math.round(5 - m * m / 16.0 + this.noise(x, v, 3, 74));
                for (int y = f + 1; y <= f + Math.min(5, top) && m < 10; y++) {
                    double g = this.hash(x, y, v);
                    boolean skin = y == f + Math.min(5, top);
                    this.set(x, y, v, !skin ? "blackstone" : g < 0.05 ? "gold_block" : g < 0.12 ? "raw_gold_block" : g < 0.16 ? "shroomlight" : "gilded_blackstone");
                }
                double lava = this.noise(x, v, 5, 75);
                if (lava > 0.74 && r > 13 && q < 0.85 && v > this.caveV - 8) {
                    this.set(x, f, v, "lava");
                    this.set(x, f - 1, v, "magma_block");
                }
            }
        }
        for (int i = 0; i < 6; i++) {                                         // 바위 기둥
            double a = i * Math.PI / 3 + 0.3 + this.rnd.nextDouble() * 0.4;
            int px = this.caveX + (int) Math.round(Math.cos(a) * 16), pv = this.caveV + (int) Math.round(Math.sin(a) * 16);
            if (pv < this.caveV - 8 && Math.abs(px - this.caveX) < 9) continue;
            for (int dx = -1; dx <= 1; dx++) for (int dv = -1; dv <= 1; dv++) {
                if (Math.abs(dx) + Math.abs(dv) == 2) continue;
                for (int y = f; y <= f + 16; y++) if (y <= f + (dx == 0 && dv == 0 ? 16 : 5 + this.rnd.nextInt(3)) && !this.get(px + dx, y, pv + dv).equals(SHELL)) this.set(px + dx, y, pv + dv, "basalt[axis=y]");
            }
        }
        // 보물 상자 셋, 뼈
        int[][] c = {{-7, 6}, {7, 6}, {0, 11}};
        for (int[] p : c) {
            int x = this.caveX + p[0], v = this.caveV + p[1], y = f + 1;
            while (!this.air(x, y, v) && y < f + 8) y++;
            if (this.get(x, y - 1, v).equals("lava")) this.set(x, y - 1, v, "blackstone");
            this.chest(x, y, v, "south", "fafnir_hoard");
        }
        for (int i = 0; i < 8; i++) {
            int x = this.caveX + this.rnd.nextInt(29) - 14, v = this.caveV + this.rnd.nextInt(29) - 14;
            if (this.air(x, f + 1, v) && this.solidAt(x, f, v)) this.set(x, f + 1, v, i % 2 == 0 ? "bone_block[axis=x]" : "skeleton_skull[rotation=" + this.rnd.nextInt(16) + "]");
        }
    }
}
