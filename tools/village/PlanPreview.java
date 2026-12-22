import com.example.animalfolklore.norse.dvergr.VillagePlan;
import java.io.PrintWriter;
import java.util.*;

/** 마을 배치를 게임 없이 검사: 입구→각 주민·파프니르까지 걸어갈 수 있는지, 상자·용암 새는 곳. 인자: 크기 씨앗 [출력.blocks] | check 개수 */
public class PlanPreview {
    static boolean pass(VillagePlan p, int x, int y, int v) {
        String s = p.get(x, y, v);
        return s.equals("air") || s.contains("carpet") || s.contains("pressure_plate") || s.contains("banner") || s.contains("lantern[hanging") ;
    }
    static boolean stand(VillagePlan p, int x, int y, int v) {
        String b = p.get(x, y - 1, v);
        if (!pass(p, x, y, v) && !p.get(x, y, v).contains("slab[type=bottom") ) return false;
        if (!pass(p, x, y + 1, v)) return false;
        return !b.isEmpty() && !pass(p, x, y - 1, v) && !b.equals("lava") && !b.contains("fence") && !b.contains("_wall");
    }
    static Set<Long> reach(VillagePlan p) {
        ArrayDeque<int[]> q = new ArrayDeque<>(); Set<Long> seen = new HashSet<>();
        q.add(new int[]{0, 1, -10}); seen.add(key(0, 1, -10));
        while (!q.isEmpty()) {
            int[] c = q.poll();
            for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) for (int dy = 1; dy >= -3; dy--) {
                int x = c[0] + d[0], y = c[1] + dy, v = c[2] + d[1];
                if (!stand(p, x, y, v)) continue;
                if (dy == 1 && !pass(p, c[0], c[1] + 2, c[2])) continue;
                boolean ok = true;
                for (int k = 1; k <= -dy; k++) ok &= pass(p, x, y + 1 + k, v);
                if (ok && seen.add(key(x, y, v))) q.add(new int[]{x, y, v});
            }
        }
        return seen;
    }
    static long key(int x, int y, int v) { return ((x + 512L) << 40) | ((y + 512L) << 20) | (v + 512L); }
    static String check(VillagePlan p) {
        Set<Long> r = reach(p); StringBuilder sb = new StringBuilder();
        for (var f : p.folk) if (!r.contains(key(f.x(), f.y(), f.v()))) sb.append(" folk ").append(f);
        boolean dragon = false;
        for (int dx = -4; dx <= 4; dx++) for (int dy = -3; dy <= 3; dy++) dragon |= r.contains(key(p.fafnir.x() + dx, p.fafnir.y() + dy, p.fafnir.v()));
        if (!dragon) sb.append(" NO DRAGON PATH");
        for (var c : p.chests) {
            boolean near = false;
            for (int dx = -1; dx <= 1; dx++) for (int dv = -1; dv <= 1; dv++) for (int dy = -1; dy <= 1; dy++) near |= r.contains(key(c.x() + dx, c.y() + dy, c.v() + dv));
            if (!near || !p.get(c.x(), c.y(), c.v()).startsWith("chest")) sb.append(" chest ").append(c);
        }
        // 입구에서 되돌아오는 길(파프니르 → 입구)은 계단이 한 칸씩이라 같은 길. 용암 새는 곳: 용암 옆이 트인 곳
        int leak = 0; String ex = "";
        for (int x = p.minX; x <= p.maxX; x++) for (int y = p.minY; y <= p.maxY; y++) for (int v = p.minV; v <= p.maxV; v++)
            if (p.get(x, y, v).equals("lava")) for (int[] d : new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {0, -1, 0}}) {
                if (d[2] == -1 && p.get(x, y - 1, v - 1).matches("air|lava") && v > 5 && v < p.villageEnd) continue;   // 폭포가 아랫도랑으로 떨어지는 앞면은 괜찮다
                String s = p.get(x + d[0], y + d[1], v + d[2]);
                if (s.equals("air") || s.isEmpty()) { leak++; ex = x + "," + y + "," + v; }
            }
        if (leak > 0) sb.append(" lava leaks ").append(leak).append(" e.g. ").append(ex);
        return sb.toString();
    }
    public static void main(String[] a) throws Exception {
        if (a[0].equals("check")) {
            int bad = 0;
            for (int s = 0; s < 3; s++) for (int k = 0; k < Integer.parseInt(a[1]); k++) {
                String r = check(new VillagePlan(s, k * 7919L + 13));
                if (!r.isEmpty()) { if (bad++ < 12) System.out.println("size " + s + " seed " + k + ":" + r); }
            }
            System.out.println("bad " + bad);
            return;
        }
        VillagePlan p = new VillagePlan(Integer.parseInt(a[0]), Long.parseLong(a[1]));
        Map<String, Integer> n = new TreeMap<>();
        for (int x = p.minX; x <= p.maxX; x++) for (int y = p.minY; y <= p.maxY; y++) for (int v = p.minV; v <= p.maxV; v++) n.merge(p.get(x, y, v).split("\\[")[0], 1, Integer::sum);
        System.out.println("box x " + p.minX + ".." + p.maxX + " y " + p.minY + ".." + p.maxY + " v " + p.minV + ".." + p.maxV + " folk " + p.folk.size() + " chests " + p.chests.size());
        System.out.println("gold " + n.get("gold_block") + " raw " + n.get("raw_gold_block") + " iron " + n.get("iron_block") + " copper " + n.get("copper_block") + check(p));
        if (a.length < 3) return;
        int v0 = a.length > 3 ? Integer.parseInt(a[3]) : p.minV, v1 = a.length > 4 ? Integer.parseInt(a[4]) : p.maxV;
        Map<String, Integer> pal = new LinkedHashMap<>(); StringBuilder sb = new StringBuilder(); int k = 0;
        for (int y = p.minY; y <= p.maxY; y++) for (int z = -v1; z <= -v0; z++) for (int x = p.minX; x <= p.maxX; x++) {
            String s = p.get(x, y, -z);
            if (s.isEmpty() || s.equals(VillagePlan.SHELL)) s = "air";
            sb.append(pal.computeIfAbsent("minecraft:" + s.split("\\[")[0] + (s.contains("axis=") ? "|axis" : ""), q -> pal.size())).append(k++ % 64 == 63 ? '\n' : ' ');
        }
        try (PrintWriter w = new PrintWriter(a[2])) {
            w.println(p.minX + " " + p.minY + " " + (-v1) + " " + (p.maxX - p.minX + 1) + " " + (p.maxY - p.minY + 1) + " " + (v1 - v0 + 1));
            for (String s : pal.keySet()) w.println("P " + s);
            w.println("D"); w.print(sb);
        }
    }
}
