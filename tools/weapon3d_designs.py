# 무기 입체 모델 디자인 2차 (2026-12-23): 납작한 16칸 그림이던 무기를 모두 입체로. beast_weapon3d.py 가 불러 WEAPONS 에 넣는다.
# 칸 그림(Cv)에 모양을 그린 뒤 같은 색 칸을 모아 상자로 바꾼다. 좌표는 세운 상태, 손잡이 = (8, 1.6).
import math
g = {}
def C(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
def col(h):
    """16진 색 → 팔레트 이름 (없으면 넣는다)."""
    if h in g["COL"]: return h
    k = "x" + h
    if k not in g["COL"]: g["COL"][k] = C(h); g["KEYS"].append(k)
    return k
def B(cx, y, cz, w, h, d, c, **k): return g["B"](cx, y, cz, w, h, d, col(c), **k)

class Cv:
    """세운 무기 앞면 그림: 칸 (i, j) → (색, 두께, z 어긋남). s = 칸 크기."""
    def __init__(self, s=0.8): self.s, self.p = s, {}
    def ij(self, x, y): return int(math.floor((x - 8) / self.s + 0.5)), int(math.floor(y / self.s))
    def xy(self, i, j): return 8 + i * self.s, (j + 0.5) * self.s
    def put(self, i, j, c, d, z=0.0): self.p[(i, j)] = (c, d, z)
    def shape(self, inside, color, d, box=(-8, -8, 24, 32), z=0.0):
        """inside(x, y) 이 참인 칸을 칠한다. color(x, y) 또는 색. d 도 함수 가능."""
        i0, j0 = self.ij(box[0], box[1]); i1, j1 = self.ij(box[2], box[3])
        for i in range(i0, i1 + 1):
            for j in range(j0, j1 + 1):
                x, y = self.xy(i, j)
                if inside(x, y):
                    c = color(x, y) if callable(color) else color
                    if c: self.put(i, j, c, d(x, y) if callable(d) else d, z)
        return self
    def path(self, pts, width, color, d, z=0.0):
        """점들을 잇는 굵은 선. width(t), color(t, o) (o = -1..1 가로 위치). t = 0..1."""
        seg = [(a, b) for a, b in zip(pts, pts[1:])]; L = [math.hypot(b[0] - a[0], b[1] - a[1]) for a, b in seg]; T = sum(L) or 1
        xs = [p[0] for p in pts]; ys = [p[1] for p in pts]; m = max(width(k / 10) for k in range(11)) if callable(width) else width
        i0, j0 = self.ij(min(xs) - m, min(ys) - m); i1, j1 = self.ij(max(xs) + m, max(ys) + m)
        for i in range(i0, i1 + 1):
            for j in range(j0, j1 + 1):
                x, y = self.xy(i, j); best = None; acc = 0
                for (a, b), l in zip(seg, L):
                    ux, uy = (b[0] - a[0]) / (l or 1), (b[1] - a[1]) / (l or 1); q = max(0, min(l, (x - a[0]) * ux + (y - a[1]) * uy)); px, py = a[0] + ux * q, a[1] + uy * q
                    dist = math.hypot(x - px, y - py); sg = (x - a[0]) * uy - (y - a[1]) * ux
                    if best is None or dist < best[0]: best = (dist, (acc + q) / T, sg)
                    acc += l
                dist, t, sg = best; t = max(0.0, min(1.0, t)); w = (width(t) if callable(width) else width) / 2
                if dist <= w + 1e-6:
                    c = color(t, (1 if sg > 0 else -1) * dist / max(w, 0.01)) if callable(color) else color
                    if c: self.put(i, j, c, d(t) if callable(d) else d, z)
        return self
    def outline(self, c, d, only=None):
        """가장자리 칸을 c 로 (only = 색 모음이면 그 색 칸만)."""
        e = [k for k, v in self.p.items() if (only is None or v[0] in only) and any((k[0] + a, k[1] + b) not in self.p for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))]
        for k in e: self.p[k] = (c, d, self.p[k][2])
        return self
    def boxes(self):
        left = dict(self.p); out = []; s = self.s
        for k in sorted(left, key=lambda k: (k[1], k[0])):
            if k not in left: continue
            v = left[k]; i, j = k; w = 1
            while left.get((i + w, j)) == v: w += 1
            h = 1
            while all(left.get((i + q, j + h)) == v for q in range(w)): h += 1
            if w == 1 or h == 1:      # 세로로 길게 잡는 편이 낫면 바꾼다
                hh = 1
                while left.get((i, j + hh)) == v: hh += 1
                if hh > w * h: w, h = 1, hh
            for a in range(w):
                for b in range(h): del left[(i + a, j + b)]
            c, d, z = v
            out.append(g["Box"](8 + (i - 0.5) * s, j * s, 8 - d / 2 + z, w * s, h * s, d, col(c)))
        return out

def grip(y0, y1, cs, w=1.5, d=1.5, step=1.0):
    """손잡이: 감은 띠 무늬."""
    out = []; y = y0; k = 0
    while y < y1 - 1e-6:
        h = min(step, y1 - y); e = 0.12 if k % 2 else 0; out.append(B(8, y, 8, w + e, h, d + e, cs[k % len(cs)])); y += h; k += 1
    return out
def ball(x, y, z, r, c, cl, cd):
    return [B(x, y - r, z, 2 * r * .8, 2 * r, 2 * r * .8, c), B(x, y - r * .72, z, 2 * r, 1.44 * r, 2 * r * .8, cd), B(x, y - r * .72, z, 2 * r * .8, 1.44 * r, 2 * r, c), B(x - r * .35, y + r * .15, z, r * .5, r * .5, 2 * r + .15, cl)]
def lerp(a, b, t): return a + (b - a) * t
def pick(cs, t): return cs[max(0, min(len(cs) - 1, int(t * len(cs))))]

# ================================================================= 검·칼
def straight(cv, y0, y1, w, cols, tip=4, d=0.7, core=1.1, wfn=None):
    """곧은 양날검: cols = (왼날, 왼면, 홈, 오른면, 오른날)."""
    def ins(x, y):
        hw = (wfn(y) if wfn else w) / 2; hw *= 1 if y < y1 - tip else max(0.0, (y1 - y) / tip); return y0 <= y <= y1 and abs(x - 8) <= hw + .01
    def cc(x, y):
        hw = (wfn(y) if wfn else w) / 2; hw *= 1 if y < y1 - tip else max(0.01, (y1 - y) / tip); o = (x - 8) / hw
        return cols[0] if o < -.55 else cols[1] if o < -.2 else cols[2] if o <= .2 else cols[3] if o <= .55 else cols[4]
    return cv.shape(ins, cc, lambda x, y: core if abs(x - 8) < w * .22 else d)

def qilin_sword():
    cv = Cv(.7); straight(cv, 6, 29.5, 3.6, ("fff6dc", "f0dca0", "34c890", "e4c878", "c8963c"), 5, .7, 1.2, lambda y: 3.6 + (.9 if 10 < y < 13 or 21 < y < 23.4 else 0))
    L = cv.boxes() + grip(-2, 4, ("f4ead0", "1f9a68"), 1.5, 1.5, .8) + [B(8, -4, 8, 2.6, 2, 2.6, "gold"), B(8, -5, 8, 1.6, 1.2, 1.6, "2fc48a"), B(8, -3.4, 8, 1.4, .9, 3, "5fe0a8")]
    L += [B(8, 4, 8, 4, 2.2, 2.4, "gold"), B(8, 4.4, 8, 1.8, 1.8, 3.1, "2fc48a"), B(8, 5, 8, .8, .8, 3.4, "b8ffe0"), B(8, 6, 8, 2.6, 1.6, 1.8, "gold_l"), B(8, 7.4, 8, 1.6, 1.4, 1.5, "gold")]
    for s in (-1, 1):     # 가지 뿔 코등이 + 갈기
        L += [B(8 + s * 2.9, 4.6, 8, 3, 1.3, 1.5, "gold", rot=s * 22.5, pivot=(8 + s * 1.6, 5, 8)), B(8 + s * 4.6, 5.6, 8, 1.2, 4, 1.2, "gold_l"), B(8 + s * 5.4, 7, 8, 1, 2.6, 1, "gold", rot=-s * 45, pivot=(8 + s * 4.8, 7, 8)), B(8 + s * 4.1, 8.6, 8, .9, 2, .9, "gold_l", rot=s * 22.5, pivot=(8 + s * 4.4, 8.6, 8)),
              B(8 + s * 2.4, 2.6, 8, 2, 1.8, 1.3, "f8f0de"), B(8 + s * 2.8, 1.4, 8, 1, 1.4, 1, "e4d6b8"), B(8 + s * 1.7, 9 + 0, 8, .5, 6, .9, "gold")]
    return L + [B(8, 24.6, 8, 1.4, 1.4, 1.5, "gold"), B(8, 17, 8, 1.2, 1.2, 1.5, "gold_l")]

def cutlass(edge, mid, back, spine, gold, gold_l, gr, extra):
    cv = Cv(.7)
    pts = [(8, 5), (8, 11), (8.5, 16), (9.7, 21), (11.8, 25.4), (13.6, 28)]
    cv.path(pts, lambda t: 3.2 + 1.1 * math.sin(min(1, t * 1.15) * math.pi * .8) if t < .78 else max(.7, 4 * (1 - t) / .22 * .95), lambda t, o: spine if o < -.62 else back if o < -.1 else mid if o < .5 else edge, .8)
    L = cv.boxes() + grip(-2.4, 4, gr, 1.5, 1.5, .8) + [B(8, -4, 8, 2.4, 1.7, 2.4, gold), B(8, -4.6, 8, 1.2, .8, 1.2, gold_l), B(8, 4, 8, 5, 1.2, 2.8, gold), B(8, 5, 8, 3.2, .7, 2, gold_l), B(4.9, 4.2, 8, 1.5, 2, 1.5, gold_l)]
    # 손 덮개 (칼날 등 반대쪽)
    L += [B(11.4, 3.6, 8, 2, 1.3, 2.2, gold), B(12.2, -.6, 8, 1.2, 4.6, 2.2, gold), B(11.4, -2.4, 8, 1.2, 2.2, 1.6, gold, rot=-22.5, pivot=(12, -.6, 8)), B(9.6, -3.2, 8, 2.6, 1, 1.4, gold), B(12.9, .8, 8, .5, 1.8, 1.4, gold_l)]
    return L + extra
def dead_captain_cutlass():
    return cutlass("c8fff4", "6ce4d8", "38a8b0", "1f6c80", "a8883c", "e4c878", ("22303e", "3c5468"),
                   [B(8.2, 9, 8, 1, 1, 1.5, "ece6d0"), B(8.2, 9.2, 8, .45, .45, 1.7, "16222e"), B(6.4, 14.4, 8, 1.2, 1.2, 1.2, "cfc6a8"), B(6.8, 15.6, 8, .8, .8, 1, "a89c7c"), B(6.6, 6.4, 8, 1, 1, 1.3, "cfc6a8"), B(8, -6.2, 8.6, .7, 2.2, .7, "4c7a4a"), B(7.4, -7.2, 8.2, .6, 2.6, .6, "3a6238"), B(8, 4.2, 8, 1.4, 1, 3.2, "5ff0d0")])
def ghost_sailor_cutlass():
    return cutlass("e8b48c", "c07c50", "8e5434", "5c3424", "7a6a50", "a89474", ("5c4430", "a88c5c"),
                   [B(8.4, 12, 8, 1.2, 1.4, 1.1, "5c8a78"), B(9.4, 18, 8, 1, 1, 1.1, "5c8a78"), B(7.4, 8, 8, 1, 1.4, 1.1, "7a3c22"), B(6.8, 10.2, 8, .9, .9, 1.2, "cfc6a8"), B(8, -6, 8, .7, 1.8, .7, "a88c5c"), B(8.5, -7.4, 8, .5, 1.8, .5, "7a6238")])

def cursed_claw_blade():
    cv = Cv(.7)
    cv.path([(8, 5), (7.6, 11), (8.4, 17), (10.6, 23), (13.6, 28)], lambda t: 3.2 * (1 - t) ** .55 + .5, lambda t, o: ("8ab4f8" if t > .8 else "a8b0d0") if o > .5 else ("5c74c8" if t > .7 else "7c80a4") if o > 0 else "4c4a6c" if o > -.55 else "2c2844", 1.0)
    for (x, y, r) in ((6.2, 8.4, 0), (6.3, 13, 0), (7.4, 18, 0)): cv.path([(x + .6, y), (x - 1.6, y + 2.4)], lambda t: 1.7 * (1 - t) + .4, lambda t, o: "6a5a9c" if t > .5 else "2c2844", .8)
    L = cv.boxes() + grip(-3, 4, ("4a3a34", "6a564a", "3a2c28"), 1.5, 1.5, .7)
    L += [B(8, 3.6, 8, 3.8, 2, 2.6, "d8ceb0"), B(8, 5.2, 8, 2.8, 1.2, 2, "b4a684"), B(8, 4, 8, 1.2, 1.2, 3, "9a5cf0"), B(5.6, 3.4, 8, 1.6, 1.2, 1.4, "b4a684", rot=22.5, pivot=(6.4, 4, 8)), B(10.4, 3.4, 8, 1.6, 1.2, 1.4, "b4a684", rot=-22.5, pivot=(9.6, 4, 8)), B(4.6, 2, 8, 1, 2, 1, "ece6d2"), B(11.4, 2, 8, 1, 2, 1, "ece6d2"),
          B(8, -4.6, 8, 2.2, 1.8, 2.2, "d8ceb0"), B(8, -5.6, 8, 1.2, 1.2, 1.2, "9a5cf0")]
    return L + [B(8.1, 9, 8, .7, 3.4, 1.35, "b48cff"), B(8.5, 15, 8, .7, 2.8, 1.35, "b48cff"), B(9.9, 20.4, 8, .7, 1.8, 1.3, "8ab4f8")]

def bloody_sickle():
    cv = Cv(.7); cx, cy, r = 11.4, 18.4, 7.2
    pts = [(cx + r * math.cos(a), cy + r * math.sin(a)) for a in [math.radians(200 - q * 14) for q in range(16)]]
    cv.path(pts, lambda t: (2.7 if t < .55 else 2.7 * max(.12, (1 - t) / .45)), lambda t, o: ("a81420" if (t * 23) % 5 < 2.6 and t > .25 else "f0f2f6") if o > .35 else ("7c1018" if (t * 17) % 6 < 1.7 else "a8aeb8") if o > -.3 else "5c626e", .8)
    L = cv.boxes() + [B(8, -5, 8, 1.5, 17, 1.5, "7a5030"), B(8, -6, 8, 2.1, 1.4, 2.1, "4e3220")] + grip(-1, 4.6, ("8a2028", "5c1218"), 1.7, 1.7, .8)
    L += [B(6.6, 11.6, 8, 3.4, 2, 2, "5c626e"), B(5.4, 12.6, 8, 2, 4, 1.4, "7c828e"), B(8, 11, 8, 2.4, 1, 2.4, "3c4048"), B(8, 6, 8, 1.7, 2, 1.7, "7c1018"), B(7.6, 8.8, 7.2, .5, 1.9, .2, "a81420"), B(16.4, 11.2, 8, .5, 1.4, .5, "a81420"), B(13, 22.6, 8, .5, 1.5, .5, "a81420")]
    return L

def qalupalik_nail_sword():
    cv = Cv(.7)
    cv.path([(8, 5.4), (8.6, 12), (8.2, 19), (6.8, 25), (4.8, 29.4)], lambda t: 3.8 * (1 - t) ** .5 + .5, lambda t, o: "a8d8b8" if o < -.55 else ("6c9c88" if (int(t * 34) % 5) else "3c6458") if o < .05 else "3c6458" if o < .6 else "1f3a36", 1.0)
    for k in range(4): cv.path([(9.6 - k * .15, 8.6 + k * 4.2), (11.8 - k * .5, 10.6 + k * 4.4)], lambda t: 1.5 * (1 - t) + .4, "1f3a36", .7)
    L = cv.boxes() + grip(-3, 4, ("8a2434", "3a2a28", "8a2434", "5c1822"), 1.6, 1.6, .7)
    return L + [B(8, 3.8, 8, 4.6, 1.8, 2.6, "4e4a44"), B(8, 5.2, 8, 3.4, 1.2, 2.2, "2c3a38"), B(6, 4.2, 8, .8, 1.2, 2.9, "8a2434"), B(10, 4.2, 8, .8, 1.2, 2.9, "8a2434"), B(8, 4.2, 8, 1, 1, 3, "b8f0dc"), B(8, -4.6, 8, 2.4, 1.8, 2.4, "4e4a44"), B(7.4, -7.4, 8, .6, 3, .6, "8a2434"), B(8.6, -6.6, 8, .6, 2.4, .6, "5c1822"), B(5.2, 2.2, 8, .7, 2.2, .7, "8a2434"), B(11, 7, 8.4, .8, 3, .5, "4c7a5a")]

def troll_tusk_sword():
    cv = Cv(.8)
    cv.path([(8, 4.6), (7.2, 10), (7.6, 16), (10, 22), (13.6, 26.6)], lambda t: 4.6 * (1 - t) ** .6 + .5, lambda t, o: "fff8e4" if o > .5 else ("ece0c0" if (int(t * 26) % 6) else "c0a878") if o > -.15 else "c8b48a" if o > -.6 else "8e7850", 1.6)
    L = cv.boxes() + grip(-3.4, 3.6, ("5c4228", "7c5c38", "4a3420"), 1.8, 1.8, .8)
    return L + [B(8, 3.2, 8, 5.4, 2.2, 3.4, "7a7e88"), B(8, 3.6, 8, 5.8, .8, 3.7, "a8aebc"), B(8, 5.4, 8, 4.6, 1.2, 2.8, "5c4228"), B(8, 6.6, 8, 4.4, .7, 2.6, "a88c5c"), B(8, 8, 8, 4.4, .7, 2.5, "a88c5c"), B(5, 4, 8, 1.4, 1.2, 1.6, "5a5e68"), B(11, 4, 8, 1.4, 1.2, 1.6, "5a5e68"), B(8, -5.4, 8, 2.8, 2.2, 2.8, "7a7e88"), B(8, -6.2, 8, 1.6, 1, 1.6, "5c7a3c"), B(7.6, 13, 8, 3.8, .8, 1.9, "9a8458"), B(10.8, 1.4, 8, 1, 2.2, 1, "ece0c0"), B(5.2, 1.4, 8, 1, 2.2, 1, "ece0c0")]

def soul_sword(blade, guard, guard_l, gems, lesser):
    """소혼검·수호신 검: 네 신수의 기운을 하나씩 얹은 검."""
    cv = Cv(.7); straight(cv, 6, 29 if not lesser else 27.5, 3.8 if not lesser else 3.2, blade, 5, .7, 1.2)
    L = cv.boxes() + [B(8, 3.8, 8, 7.4, 1.6, 2, guard), B(8, 5, 8, 4, 1.3, 1.8, guard_l), B(8, -4.2, 8, 2.4, 1.8, 2.4, guard)]
    for q, c in enumerate(gems): L.append(B(8, 8.4 + q * 3.6, 8, 1.2, 1.5, 1.6, c)); L.append(B(8, 8.7 + q * 3.6, 8, .5, .8, 1.75, "ffffff"))
    return L
def lesser_guardian_sword():
    L = soul_sword(("d4d0dc", "7a7286", "4a4256", "6a6276", "38323f"), "4b4048", "6f6068", ("ff8a1e", "5470d0", "a4b0d0", "f2eeec"), True)
    L += grip(-2.6, 3.8, ("2a2c4e", "3a4478"), 1.5, 1.5, .8) + [B(8, 4, 8, 1.6, 1.3, 2.6, "a8e06a")]
    # 내열 비늘(왼) · 하늘 깃(오른) · 흰 털(밑동) · 비단 끈(자루 끝)
    L += [B(4.6, 3.4, 8, 1.8, 2.4, 1.7, "443d4c"), B(4.6, 3, 8, 1.2, .8, 1.9, "ff8a1e"), B(3.6, 5, 8, 1.2, 1.6, 1.3, "5a5262"), B(11.6, 4.2, 8, 1.4, 4.4, .7, "8a96b8", rot=-22.5, pivot=(11, 4.4, 8)), B(12.6, 4, 8, 1.1, 3.4, .6, "ead9b8", rot=-45, pivot=(11.4, 4.4, 8)), B(6.2, 5.8, 8, 1, 2, 1.5, "f2eeec"), B(9.8, 5.8, 8, 1, 2, 1.5, "e4dedc"), B(7.3, -7, 8, .7, 3, .7, "2a2c4e"), B(8.7, -6.4, 8, .7, 2.4, .7, "5470d0"), B(7.3, -7.5, 8, .7, .6, .7, "dcdcec")]
    return L
def guardian_sword():
    L = soul_sword(("ffffff", "e8e4d8", "c8b478", "d4ccba", "9a9080"), "gold", "gold_l", ("d0302a", "2f8cf0", "2fae6a", "f4f3ef"), False)
    L += grip(-2.6, 3.8, ("ece6da", "2c2a2e", "ece6da", "ece6da", "2c2a2e"), 1.6, 1.6, .7) + [B(8, 3.9, 8, 2.8, 1.9, 2.7, "2b322c"), B(8, 4.3, 8, 1.4, 1, 3, "4c8a3c")]
    for s, c, c2 in ((-1, "d0302a", "ff8a2a"), (1, "2456c8", "3fc8e8")):   # 왼: 주작 깃, 오른: 청룡 뿔
        L += [B(8 + s * 4.6, 4.2, 8, 1.6, 3, 1.4, c, rot=-s * 22.5, pivot=(8 + s * 4.2, 4.6, 8)), B(8 + s * 5.6, 5.8, 8, 1.2, 2.8, 1, c2, rot=-s * 45, pivot=(8 + s * 4.6, 5.6, 8)), B(8 + s * 3.4, 5.6, 8, 1, 2.2, 1.2, "gold_l"), B(8 + s * 3.8, 2.6, 8, 1.2, 1.5, 1.4, "gold")]
    return L + [B(8, -5.2, 8, 1.4, 1.2, 1.4, "d0302a"), B(7.2, -7.8, 8, .9, 2.8, .7, "e8402a"), B(8.7, -8, 8, .9, 3, .7, "ff8a2a"), B(8, 5.9, 8, 3, 1.5, 1.5, "gold")]

# ================================================================= 창·도끼·낫·채찍·부채·지팡이
def hellfire_spear():
    L = [B(8, -8, 8, 1.7, 1.6, 1.7, "2c2733"), B(8, -7.2, 8, 1.1, 24, 1.1, "332d3a")]
    k = 0
    for q in range(24):       # 겹 비늘을 감은 자루, 틈에서 새는 불빛
        y = -6.2 + q * .95; s = (-1, 1)[q % 2]; L.append(B(8 + s * .35, y, 8 + (.25 if q % 4 < 2 else -.25), 1.2, 1, 1.5, ("443d4c", "5a5262", "3a3341")[q % 3]))
        if q % 3 == 1: L.append(B(8 + s * .75, y + .1, 8, .5, .6, 1.2, "ff8a1e" if q % 2 else "ffb84a"))
    for y in (-5, 5.4, 15.6):  # 붉은 털끈
        L += [B(8, y, 8, 2.2, 1.3, 2.2, "a81c18"), B(8, y + .4, 8, 2.4, .5, 2.4, "dc3c26")]
        for s in (-1, 1): L.append(B(8 + s * .9, y - 1.5, 8, .7, 1.7, 1.2, "c8281e")); L.append(B(8 + s * .9, y - 2.1, 8, .5, .8, .9, "ffb06a"))
    cv = Cv(.6)               # 앞니 날
    cv.path([(8, 16.4), (7.7, 20), (8.2, 24), (9.4, 28.6)], lambda t: (2.2 + t * 6 if t < .28 else 3.9 * (1 - t) ** .75 * 1.27 + .3), lambda t, o: "fff2d6" if o < -.45 else "ecd8b0" if o < .2 else "d0b484" if o < .7 else "a08458", 1.1)
    cv.path([(9.6, 18.6), (11.4, 18.2), (12, 16.4), (11.6, 14.8)], lambda t: 1.7 * (1 - t) + .4, lambda t, o: "ecd8b0" if o < 0 else "c0a070", .9)
    L += cv.boxes() + [B(8, 16.6, 8, 2.8, 1, 2, "443d4c"), B(8, 17, 8, 1, 1, 2.4, "ff8a1e")]
    return L + [B(x, y, 8, s, s, s, c) for x, y, s, c in ((5.2, 24, .9, "ff8a1e"), (4.4, 21, .6, "ffc850"), (11.6, 25.4, .8, "ffb03a"), (6, 28, .7, "ff6a10"), (12.4, 22.2, .6, "ffc850"))]

def luwu_claw_battleaxe():
    L = [B(8, -7.2, 8, 1.6, 33, 1.6, "5e3a26")]
    for y, h, c in ((-3.4, 1.2, "9aa0ae"), (4.4, .9, "8a5a38"), (9, .9, "8a5a38"), (13.6, .9, "8a5a38"), (15.6, 1.2, "9aa0ae")): L.append(B(8, y, 8, 2.1, h, 2.1, c))
    for q in range(5): L.append(B(8, 5.3 + q * .74, 8, 1.85, .74, 1.85, "2e2623" if q % 2 else "d88a28"))
    for y in (14.2, 18.6): L += [B(8, y, 8, .7, 2.8, 2, "7c4c30", rot=45), B(8, y, 8, .7, 2.8, 2, "7c4c30", rot=-45)]
    cv = Cv(.8)               # 강철 도끼머리 + 발톱 날 (오른쪽), 뒤 갈고리 + 위 발톱
    cx, cy = 8.4, 20
    def ins(x, y):
        dx, dy = x - cx, y - cy; r = math.hypot(dx * .92, dy); return dx > .6 and r < 9.6 and math.hypot(dx - .4, dy + 6.2) > 4.6 and math.hypot(dx - .2, dy - 6.4) > 3.6 and abs(dy) < 2.4 + dx * 1.05
    def cc(x, y):
        dx, dy = x - cx, y - cy; r = math.hypot(dx * .92, dy); a = math.degrees(math.atan2(dy, dx))
        if r > 6.2:
            k = (a + 90) % 15; return "a88858" if k < 2.6 else "f6ead0" if r > 8.6 or k < 6 else "e0c898"
        return "9a9eac" if r > 5.2 else "6c7080" if (int(x * 1.3) + int(y)) % 4 else "565a68"
    cv.shape(ins, cc, lambda x, y: .8 if math.hypot((x - cx) * .92, y - cy) > 6.2 else 1.3)
    for a in range(-60, 75, 15):  # 톱니처럼 나온 발톱 끝
        r = 9.7; x, y = cx + r * math.cos(math.radians(a)) / .92, cy + r * math.sin(math.radians(a))
        if ins(cx + 8.6 * math.cos(math.radians(a)) / .92, cy + 8.6 * math.sin(math.radians(a))): cv.path([(x - .5, y), (x + 1.0, y + 1.3)], .9, "fff6e0", .7)
    cv.path([(7.6, 19.6), (5, 19.4), (3.6, 17.6), (3.4, 15.2)], lambda t: 2.6 * (1 - t) + .6, lambda t, o: "8a8e9c" if o > 0 else "5a5e6c", 1.0)
    cv.path([(8, 24.6), (7.4, 27), (8.6, 29.6), (11, 31.4)], lambda t: 3.2 * (1 - t) + .5, lambda t, o: "fff2d6" if o < 0 else "d8bc88", 1.0)
    L += cv.boxes() + [B(8, 23.6, 8, 2.8, 2.4, 2.4, "7c8090"), B(8, 24.4, 8, 1, 1, 2.7, "c0c4d0"), B(8, 19, 8, 2.4, 2, 2.3, "7c8090")]
    for q in range(5): L.append(B(8, -4.6 - q * .75, 8, 2.6 - abs(q - 1.6) * .4, .8, 2.6 - abs(q - 1.6) * .4, ("d88a28", "2e2623", "eab055", "2e2623", "f0d09a")[q]))
    return L

def reaper_scythe():
    L = [B(8, -7.6, 8, 1.3, 16, 1.3, "2a2024"), B(8.3, 8, 8, 1.3, 9, 1.3, "332830"), B(8, 16.6, 8, 1.3, 9, 1.3, "2a2024")]
    L += grip(-1, 4, ("7c1420", "a82030", "5c0e18"), 1.7, 1.7, .7) + grip(10.4, 14, ("7c1420", "a82030"), 1.7, 1.7, .7) + [B(8, -8.4, 8, 2, 1.4, 2, "b0b4c0"), B(6, 7.6, 8, 3, 1, 1.1, "332830"), B(4.8, 7.2, 8, 1, 1.8, 1.3, "7c1420")]
    cv = Cv(.75)
    cv.path([(8.4, 24), (13, 25.6), (18, 24.6), (21.6, 21), (23, 16.4)], lambda t: 4 * (1 - t) ** .7 + .5, lambda t, o: "f4f6fc" if o > .55 else "b8c0d0" if o > .1 else ("6c7488" if (int(t * 26) % 7) else "a82030") if o > -.55 else "343a48", .9)
    cv.path([(7.4, 24.6), (4.6, 26), (3, 28.4)], lambda t: 2.2 * (1 - t) + .5, lambda t, o: "8a92a4" if o < 0 else "4a5060", .9)
    L += cv.boxes() + [B(8, 22.6, 8, 3, 3.4, 2.4, "ddd6c0"), B(7.3, 24, 8, .7, .8, 2.6, "7c1420"), B(8.8, 24, 8, .7, .8, 2.6, "7c1420"), B(8, 22, 8, 2, .8, 2, "b4a988"), B(8, 26, 8, 2.2, 1, 1.8, "4a5060"), B(9.2, 20.4, 8, .5, 2, .5, "b0b4c0"), B(9.2, 19, 8, .9, 1.4, .5, "7c1420")]
    return L

def gungnir():
    L = [B(8, -8, 8, 1.8, 1.8, 1.8, "gold"), B(8, -6.4, 8, 1.2, 25, 1.2, "8a6844")]
    for q in range(11): L.append(B(8, -5.4 + q * 2, 7.95, .55, 1.1, 1.35, "7cd8ff" if q % 2 == 0 else "5c4228"))
    for y in (-2.6, 5, 12.6): L += [B(8, y, 8, 1.8, 1.1, 1.8, "gold"), B(8, y + .3, 8, 2, .5, 2, "gold_l")]
    L += [B(8, 17.4, 8, 2.4, 1.6, 2.4, "gold"), B(8, 17.8, 8, 1, .9, 2.8, "4fb4ff")]
    cv = Cv(.65)
    cv.shape(lambda x, y: 18.6 <= y <= 31.2 and abs(x - 8) <= (min(1, (y - 18.6) / 3.4) * 2.9 if y < 22 else 2.9 * (31.2 - y) / 9.2) + .02, lambda x, y: ("8ce0ff" if (int(y * 1.1) % 3) else "e8fbff") if abs(x - 8) < .5 and y < 28 else "c0c8dc" if abs(x - 8) < 1.2 else "f4f8ff" if x < 8 else "98a2bc", lambda x, y: 1.3 if abs(x - 8) < .5 else .8)
    for s in (-1, 1): cv.path([(8 + s * 1.2, 18.6), (8 + s * 3.4, 19.4), (8 + s * 4.2, 21.8)], lambda t: 1.4 * (1 - t) + .4, "gold_l", .9)
    return L + cv.boxes() + [B(6.4, 15.6, 8, .7, 2.2, .7, "2c4a8c"), B(9.6, 15.2, 8, .7, 2.6, .7, "2c4a8c"), B(6.4, 14.8, 8, .9, .9, .5, "1c1c22"), B(9.6, 14.4, 8, .9, .9, .5, "1c1c22")]

def black_silk_whip():
    L = grip(-3, 4, ("5e3a26", "7c5034"), 1.6, 1.6, .9) + [B(8, -4.2, 8, 2, 1.4, 2, "c4ccdc"), B(8, 4, 8, 2.1, 1.6, 2.1, "c4ccdc"), B(8, 4.4, 8, 1, .8, 2.4, "5470d0"), B(7.4, -7.4, 8, .5, 3.2, .5, "2a2c4e"), B(8.6, -6.8, 8, .5, 2.6, .5, "2a2c4e"), B(7.4, -8, 8, .6, .8, .6, "dcdcec"), B(8.6, -7.4, 8, .6, .8, .6, "dcdcec")]
    cv = Cv(.7); pts = []
    for q in range(46):       # 물결치며 뻗는 비단 끈
        t = q / 45; pts.append((8 + math.sin(t * 9.2) * (1.2 + 5.6 * t), 5.4 + 24.5 * t))
    cv.path(pts, lambda t: 2.6 - .7 * t, lambda t, o: "dcdcec" if o > .62 else ("5470d0" if (t * 9) % 1 < .3 else "3a4a8c") if -.2 < o < .3 else "2a2c4e" if o > 0 else "191a32", lambda t: 1.0 + .5 * abs(math.sin(t * 9)))
    return L + cv.boxes()

def bifang_flame_fan():
    L = [B(8, -3.4, 8, 1.6, 2, 1.6, "5a2e1c")]; cv = Cv(.8); cx, cy = 8, 1
    for a in range(-60, 61, 20):
        q = math.radians(90 - a); cv.path([(cx, cy), (cx + 10.5 * math.cos(q), cy + 10.5 * math.sin(q))], .9 if abs(a) < 60 else 1.6, "9a5a34" if abs(a) < 60 else "7c4426", .9 if abs(a) < 60 else 1.6)
    def rim(a): return 20.5 + 3.6 * max(math.cos(math.radians(a) * 3.0), 0) + 1.6 * abs(math.sin(math.radians(a * 9)))
    def ins(x, y): dx, dy = x - cx, y - cy; a = math.degrees(math.atan2(dx, dy)); r = math.hypot(dx, dy); return abs(a) < 66 and 9.4 - 1.2 * abs(math.sin(math.radians(a * 9))) < r < rim(a)
    def cc(x, y):
        dx, dy = x - cx, y - cy; a = math.degrees(math.atan2(dx, dy)); r = math.hypot(dx, dy); w = 1.7 * abs(math.sin(math.radians(a * 9))); t = (r - 9 + w) / (rim(a) - 9)
        sh = int((a + 90) / 5) % 2
        return ("1f7f92" if sh else "3fa9b4") if t < .34 else ("125060" if t < .4 else ("d0202c" if sh else "f03a34") if t < .62 else ("f0501c" if sh else "ff7a18") if t < .8 else "ffa628" if t < .92 else "ffd84a")
    cv.shape(ins, cc, .8, (-14, 0, 30, 30))
    return L + cv.boxes() + [B(8, -1.2, 8, 3.4, 1.8, 2.4, "f4ead4"), B(8, -2.6, 8, 2, 4.4, 2.8, "e8dcc4"), B(8, -4.4, 8, 1.1, 2.2, 1.8, "c8b898"), B(8, 1.4, 8, 2.6, 1, 2, "d0202c")]

def thunder_orb_wand():
    L = [B(8, -6.4, 8, 1.7, 9, 1.7, "7a4e30"), B(8, -7, 8, 2, 1.2, 2, "4e301c")] + [B(8, -5 + q * 2, 8, 1.95, .6, 1.95, "5a3822") for q in range(4)]
    for q in range(14):       # 라이주 꼬리 두 가닥이 꼬여 오른다
        t = q / 13; y = 2 + q * .95; a = t * 6.6; r = .9 + t * 1.2
        for ph, cs in ((0, ("f2c25e", "dfa339")), (math.pi, ("dfa339", "c08430"))):
            L.append(B(8 + r * math.cos(a + ph), y, 8 + .6 * math.sin(a + ph), 2.2, 1.2, 1.9, cs[q % 2]))
            if q % 4 == (1 if ph else 3): L.append(B(8 + r * math.cos(a + ph), y + .2, 8 + .6 * math.sin(a + ph), 1.1, .7, 2.2, "3d3474"))
    for s in (-1, 1):         # 흰 꼬리 끝이 구슬을 감싼다
        L += [B(8 + s * 2.9, 14.6, 8, 2, 2.6, 2, "f2c25e", rot=-s * 22.5, pivot=(8 + s * 2, 15, 8)), B(8 + s * 4.2, 16.6, 8, 1.7, 3, 1.8, "fdf2dc"), B(8 + s * 4.4, 19.2, 8, 1.2, 2.2, 1.3, "fffaf0", rot=s * 22.5, pivot=(8 + s * 4.4, 19.2, 8))]
    L += ball(8, 20.4, 8, 3.1, "8a34e0", "e4b8ff", "5a18a8") + [B(8.8, 21, 8, 1, 1.9, 6.4, "ffffff"), B(8, 20.2, 8, 2, .9, 6.4, "ffffff"), B(7.3, 18.4, 8, 1, 1.9, 6.4, "ffffff")]
    return L + [B(4.2, 24, 8, .9, 1.8, .7, "c08cff"), B(11.8, 24.4, 8, .9, 1.6, .7, "c08cff"), B(6.4, 25.4, 8, .8, 1.3, .7, "a45cf0"), B(12.8, 21.6, 8, .8, 1.3, .7, "d8b4ff")]

def celestial_bow(stage):
    """하늘 활: 깃털로 감싼 활대 (볼록한 쪽 +x). beast_weapon3d.bow 와 같은 좌표·당김."""
    pull = {None: 0, 0: 1, 1: 2, 2: 3}[stage]; k_b = .16 + pull * .02; xat = lambda y: 8 + 2.6 - k_b * (y - 8) ** 2 / 3.0; L = []
    for q in range(13):
        y = -1.6 + q * 1.5; n = abs(y + .75 - 8); L.append(B(xat(y + .75), y, 8, 1.2, 1.6, 1.3, "2c2426" if n < 1.6 else "6a4428" if q % 2 else "7c5234"))
        if n >= 1.6:
            s = 1 if y > 8 else -1; far = n / 9.6
            L += [B(xat(y + .75) + 1.4, y, 8, 1.9, 1.5, .8, "f4e8cc" if n < 4 else "e0ceaa"), B(xat(y + .75) + 2.7, y + s * .3, 8, 1.7, 1.4, .6, ("8a96b8", "6c7694")[q % 2], rot=-22.5 * s, pivot=(xat(y + .75) + 2, y + .75, 8)), B(xat(y + .75) + 3.7, y + s * .8, 8, 1.2, 1, .45, ("4a5270", "5c6484")[q % 2], rot=-22.5 * s, pivot=(xat(y + .75) + 2, y + .75, 8)), B(xat(y + .75) + 1.4, y + .55, 8, 1.9, .35, 1, "fffaf0")]
    top, bot = 17.5, -1.5; tx = xat(top)
    for y, s in ((top, 1), (bot - .6, -1)): L += [B(tx, y, 8, 1.8, 1.1, 1.8, "gold"), B(tx + .4, y + s * 1, 8, 1, 1.4, 1, "2a2c3a"), B(tx + 1.4, y + s * 1.8, 8, 1.6, .8, .9, "2a2c3a")]
    L += [B(xat(8) + .8, 7.5, 8, .6, 1, 1.5, "gold")]
    if pull == 0: L.append(g["Box"](tx - .95, bot, 7.9, .3, top - bot + .5, .2, col("f4ecd8")))
    else:
        nx = tx - .8 - 9.5 * math.tan(math.radians(22.5)); ln = 9.5 / math.cos(math.radians(22.5)); X = g["Box"]; st = col("f4ecd8")
        L += [X(nx - .15, 8, 7.9, .3, ln, .2, st, rot=-22.5, pivot=(nx, 8, 8)), X(nx - .15, 8 - ln, 7.9, .3, ln, .2, st, rot=22.5, pivot=(nx, 8, 8))]
        al = 12 + pull; L += [X(nx, 7.8, 7.8, al, .4, .4, col("7c5234")), X(nx + al, 7.5, 7.7, 1.4, 1, .6, col("dfe4ec")), X(nx - .3, 7.3, 7.9, 1.8, 1.4, .2, col("8a96b8"))]
    return L

def laevateinn():
    """레바테인 (사용자 확정 B안): 룬이 새겨진 금빛 심에 물결치는 불길."""
    cv = Cv(.7)        # 타오르는 불꽃 날: 룬이 새겨진 금빛 심, 물결치는 불
    def e(y, s): return (2.0 + 1.25 * abs(math.sin(y * .62 + (0 if s > 0 else 1.2))) + (1.3 if 7 < y < 10 else 0)) * (1 if y < 23 else max(0, (31.5 - y) / 8.5))
    def cc(x, y):
        o = x - 8; w = e(y, 1 if o > 0 else -1)
        if abs(o) < .75 and y < 27: return ("5a1e10" if int(y * .8) % 3 == 1 and int(y * 2.9) % 2 else "fff2b8") if 9 < y < 25 else "ffe07a"
        t = (abs(o) - .7) / max(.1, w - .7); return "ffd24a" if t < .3 else "ff9a24" if t < .6 else "f05a18" if t < .85 else "b82a10"
    cv.shape(lambda x, y: 6 <= y <= 31.5 and abs(x - 8) <= e(y, 1 if x > 8 else -1), cc, lambda x, y: 1.3 if abs(x - 8) < .75 else .8)
    L = cv.boxes() + grip(-3, 4, ("3a1c14", "8a3418"), 1.5, 1.5, .8) + [B(8, 3.8, 8, 3.8, 2.2, 2.6, "2c2024"), B(8, 4.2, 8, 1.6, 1.5, 3.1, "ffd24a"), B(8, -4.6, 8, 2.2, 1.8, 2.2, "2c2024"), B(8, -5.8, 8, 1.2, 1.4, 1.2, "ff9a24")]
    for s in (-1, 1): L += [B(8 + s * 2.9, 4, 8, 2.4, 1.6, 1.8, "3e2e32"), B(8 + s * 4.6, 3.2, 8, 1.6, 2.2, 1.5, "2c2024", rot=-s * 22.5, pivot=(8 + s * 4, 4, 8)), B(8 + s * 5.5, 1.4, 8, 1.1, 2.4, 1.1, "2c2024"), B(8 + s * 5.5, .4, 8, .7, 1.2, .7, "ff9a24"), B(8 + s * 4.4, 5.4, 8, 1, 2.6, .8, "ff9a24", rot=s * 22.5, pivot=(8 + s * 4.2, 5.4, 8)), B(8 + s * 5.4, 7.2, 8, .7, 1.8, .6, "ffd24a", rot=s * 22.5, pivot=(8 + s * 5, 7.2, 8))]
    return L + [B(4, 25, 8, .8, .8, .8, "ff9a24"), B(12.4, 27.6, 8, .7, .7, .7, "ffd24a"), B(11.4, 30.4, 8, .6, .6, .6, "f05a18")]

def kamaitachi_sickle():
    """카마이타치의 낫: 낫발톱 둘을 겹친 희푸른 초승달 날, 족제비 털을 감은 자루, 바람 술."""
    cv = Cv(.7); cx, cy, r = 11.6, 19, 7.6
    arc = lambda r, a0, a1: [(cx + r * math.cos(a), cy + r * math.sin(a)) for a in [math.radians(a0 + (a1 - a0) * q / 15) for q in range(16)]]
    cv.path(arc(r, 205, -18), lambda t: 2.6 * max(.1, 1 - t) ** .55 + .3, lambda t, o: "f6fdff" if o > .4 else "c4e4ec" if o > -.2 else "7fb0c0" if o > -.6 else "4c7486", .8)
    cv.path(arc(r - 3, 190, 20), lambda t: 1.7 * max(.1, 1 - t) ** .6 + .2, lambda t, o: "e8f8fc" if o > .2 else "94c4d2", .6)
    L = cv.boxes() + [B(8, -5, 8, 1.4, 17.4, 1.4, "6a4a30"), B(8, -6.2, 8, 1.9, 1.4, 1.9, "4a3020")] + grip(-1.4, 4.4, ("b8864c", "9a6c38", "d4a868"), 1.8, 1.8, .7)
    L += [B(8, 11, 8, 2.3, 1.6, 2.3, "b8864c"), B(6.6, 11.8, 8, 3, 2, 1.9, "4c7486"), B(5.6, 13, 8, 1.8, 3.6, 1.3, "7fb0c0"), B(8, 7, 8, 1.7, 1, 1.7, "e8f8fc"), B(8, 8.6, 8, 1.7, .7, 1.7, "94c4d2")]
    for q, c in enumerate(("d4a868", "b8864c", "9a6c38", "f2e4c8")): L.append(B(9.3 + q * .25, -8.2 - q * 1.2, 8, 1.7 - q * .25, 2.2, 1.3 - q * .15, c))
    return L

def karakasa_umbrella():
    """가라카사 우산: 대나무 자루, 층층이 좁아지는 기름종이 갓, 갓 앞에 외눈과 늘어진 혀."""
    L = [B(8, -6, 8, 1.3, 18, 1.3, "8a9a48"), B(8, 12, 8, 1.3, 17, 1.3, "8a9a48"), B(8, -7, 8, 2, 1.4, 2, "5a4028")] + [B(8, y, 8, 1.6, .6, 1.6, "a8b85c") for y in (-1, 5, 11, 17)] + grip(-5.4, -1.4, ("8a2028", "5c1218"), 1.7, 1.7, .8)
    A_, B_, D_, R_ = "b8402c", "d86a44", "8a2a20", "f0dcb0"
    for k, (y, w) in enumerate(((23.4, 21), (24.7, 18.4), (26, 14.8), (27.3, 10.4), (28.6, 5.6))):   # 갓: 한 층마다 팔각 (엇갈린 두 상자)
        c = (A_, B_)[k % 2]
        L += [B(8, y, 8, w, 1.5, w * .62, c), B(8, y, 8, w * .62, 1.5, w, c), B(8, y + .02, 8, w * .84, 1.46, w * .84, c)]
    L += [B(8, 23, 8, 21.4, .5, 1, R_), B(8, 23, 8, 1, .5, 21.4, R_), B(8, 23.1, 8, 17.4, .4, 17.4, D_), B(8, 29.9, 8, 2, 1.3, 2, "5a4028"), B(8, 31.1, 8, 1.1, .8, 1.1, "a8b85c")]
    for s in (-1, 1):   # 앞뒤로 눈과 혀
        L += [B(8, 23.8, 8 + s * 9.3, 5.4, 3.6, .7, "fff8e8"), B(8, 24.5, 8 + s * 9.7, 2.4, 2.3, .5, "2a1c18"), B(8.6, 25.8, 8 + s * 9.95, .7, .7, .3, "ffffff"), B(8, 19.8, 8 + s * 10.2, 2.6, 4, .5, "e04858"), B(8, 18.6, 8 + s * 10.2, 1.7, 1.4, .5, "b02c40")]
    return L

def black_shuck_dagger():
    """그림자 단검: 검은 털을 감은 손잡이, 붉은 외눈 코등이, 연기처럼 갈라진 먹빛 날."""
    cv = Cv(.6); cv.path([(8, 6.6), (7.7, 11), (8.3, 15.4), (9.6, 20.4)], lambda t: (3.9 if t < .3 else 3.9 * (1 - t) ** .6 * 1.24) + .3, lambda t, o: "b8b0d0" if o > .62 else "2a2438" if o > .1 else "191424" if o > -.5 else "4a3e68", 1)
    L = cv.boxes() + grip(-1.6, 4.4, ("1a1620", "2c2636", "100c16"), 1.9, 1.9, .8)
    for q, (x, y, s) in enumerate(((5.6, 13.6, 1.2), (5, 15.6, .8), (10.8, 10.6, 1), (11.4, 12.4, .7), (10.8, 19.6, .7))): L.append(B(x, y, 8, s, s * 1.3, s * .7, ("4a3e68", "2a2438")[q % 2]))
    L += [B(8, 4.4, 8, 6.4, 1.6, 2.4, "2c2636"), B(4.6, 5, 8, 1.4, 2.2, 1.6, "191424"), B(11.4, 5, 8, 1.4, 2.2, 1.6, "191424"), B(8, 4.5, 8, 1.7, 1.5, 3, "e02828"), B(8, 4.9, 8, .7, .7, 3.2, "ffb0a0"), B(8, -3.2, 8, 2.4, 1.7, 2.4, "2c2636")]
    for q in range(4): L.append(B(8 + (q - 1.5) * .7, -5.4 - (q % 2) * .8, 8, .8, 2.6, 1.1, ("1a1620", "3a3248")[q % 2]))
    return L

def curupira_mane_spear():
    """붉은 갈기 창: 덩굴 감은 나무 자루, 흑요석빛 잎사귀 날, 날 밑에 불꽃 같은 갈기."""
    L = [B(8, -8, 8, 1.3, 25, 1.3, "6e4a2c"), B(8, -9, 8, 1.8, 1.4, 1.8, "4a3020")]
    for q in range(9): L.append(B(8 + (-1, 1)[q % 2] * .4, -6 + q * 2.3, 8, 1.1, .8, 1.7, ("5c8a34", "3f6a26")[q % 2]))
    cv = Cv(.6); cv.path([(8, 18.6), (7.8, 23), (8, 30.4)], lambda t: (1.6 + t * 9 if t < .32 else 4.5 * (1 - t) ** .8 * 1.36 + .2), lambda t, o: "8cb8a0" if o > .6 else "3c5c50" if abs(o) < .18 else "2a4038" if o > 0 else "4e7464", 1)
    L += cv.boxes() + [B(8, 17, 8, 2.4, 1.8, 2.2, "4a3020"), B(8, 17.6, 8, 2.6, .6, 2.4, "e8c060")]
    cs = ("c8281c", "e8481c", "ff8a2a", "a81c18")
    for s in (-1, 1):
        for q in range(5): L.append(B(8 + s * (1.4 + q * .55), 13.2 - q * 1.1 + (q % 2) * .6, 8, 1.3, 4.6 - q * .3, 1.6 - q * .12, cs[(q + (s > 0)) % 4], rot=s * 22.5, pivot=(8 + s * 1.2, 17, 8)))
    for z in (-1, 1): L += [B(8, 12.4, 8 + z * 1.2, 1.8, 4.8, .9, cs[0]), B(8.3, 10.8, 8 + z * 1.5, 1.1, 3, .7, cs[2])]
    return L

def minotaur_horn_spear():
    """미노타우로스의 뿔 창: 가죽 감은 참나무 자루, 청동 황소 이마판, 앞으로 뻗은 큰 뿔과 옆으로 휜 작은 뿔."""
    L = [B(8, -8, 8, 1.5, 25, 1.5, "5a3a22"), B(8, -9.4, 8, 2.1, 1.8, 2.1, "a8703a")]
    for q in range(12): L.append(B(8, -3 + q * .8, 8, 1.9, .55, 1.9, ("7a3a24", "93482c")[q % 2]))
    for y in (-4, 6.8, 13.4): L += [B(8, y, 8, 2.2, 1, 2.2, "b07a3c"), B(8, y + .35, 8, 2.4, .3, 2.4, "e8b868")]
    # 이마판
    L += [B(8, 14.8, 8, 4.6, 3.6, 2.6, "8a5a2c"), B(8, 15.4, 8, 3.4, 2.4, 3.1, "c08a44"), B(8, 16, 8, 1.3, 1.3, 3.5, "e8c070"), B(8, 18.2, 8, 3, .9, 2.6, "5c3a1c")]
    for s in (-1, 1): L += [B(8 + s * 1.5, 13.4, 8, 1, 2, 1.6, "4a2c1a"), B(8 + s * .9, 11.6, 8.2, .8, 3, 1, ("3a2014", "5c3420")[s > 0])]
    cv = Cv(.6); horn = lambda t, o: "f4e8cc" if o < -.4 else "dcc8a0" if t < .55 and o < .3 else "a88a60" if t < .55 else "6a5238" if o > .1 else "8c7050"
    cv.path([(8, 18.4), (8.7, 22), (8.6, 26.4), (7.4, 31.6)], lambda t: 3.6 * (1 - t) ** .75 + .35, horn, 1.5)                       # 가운데 찌르는 뿔
    for s in (-1, 1): cv.path([(8 + s * 1.8, 16.6), (8 + s * 5, 17), (8 + s * 6.4, 20), (8 + s * 5.4, 24)], lambda t: 2.7 * (1 - t) ** .8 + .35, horn, 1.3)   # 옆 뿔
    L += cv.boxes()
    for y, w in ((19.4, 3.7), (21.2, 3.3)): L.append(B(8.4, y, 8, w, .45, 2, "7c6040"))
    return L

def centaur_bow(stage):
    """켄타우로스의 활: 물소뿔과 밤나무를 겹친 되휜 활, 밤색 말털 술, 말굽쇠 줌통."""
    pull = {None: 0, 0: 1, 1: 2, 2: 3}[stage]; k_b = .2 + pull * .02; xat = lambda y: 8 + 2.8 - k_b * (y - 8) ** 2 / 3.0 + max(0, abs(y - 8) - 7) * 1.1; L = []
    for q in range(13):
        y = -1.6 + q * 1.5; n = abs(y + .75 - 8); x = xat(y + .75); wd = 1.9 - n * .07
        L += [B(x, y, 8, wd, 1.6, 1.5, "3a241a" if n < 1.6 else ("8a5630", "74461f")[q % 2]), B(x + wd * .55, y, 8, .6, 1.6, 1.1, "2a2620" if q % 3 else "d8c08a")]
        if q in (3, 9): L += [B(x, y + .3, 8, wd + .7, .8, 2, "c89a3c")]
    top, bot = 17.5, -1.5; tx = xat(top)
    for y, s in ((top, 1), (bot - .6, -1)): L += [B(tx, y, 8, 1.6, 1.1, 1.6, "d8c08a"), B(tx + .7, y + s * 1, 8, 1.2, 1.3, 1.1, "f0e0b0")]
    L += [B(xat(8) - .1, 6.2, 8, 2.2, 3.6, 2, "5c3a26"), B(xat(8) + 1.3, 6.4, 8, .8, 3.2, 2.2, "a4acba")]
    for q in range(4): L.append(B(xat(8) + 1.2 + q * .35, 2.6 - q * .6, 8, .8, 3.6, 1 - q * .12, ("5a3a20", "7c5230", "3c2614", "9a6a40")[q]))
    st = col("3a2c20")
    if pull == 0: L.append(g["Box"](tx - .95, bot, 7.9, .3, top - bot + .5, .2, st))
    else:
        nx = tx - .8 - 9.5 * math.tan(math.radians(22.5)); ln = 9.5 / math.cos(math.radians(22.5)); X = g["Box"]
        L += [X(nx - .15, 8, 7.9, .3, ln, .2, st, rot=-22.5, pivot=(nx, 8, 8)), X(nx - .15, 8 - ln, 7.9, .3, ln, .2, st, rot=22.5, pivot=(nx, 8, 8))]
        al = 12 + pull; L += [X(nx, 7.8, 7.8, al, .4, .4, col("7c5234")), X(nx + al, 7.5, 7.7, 1.4, 1, .6, col("dfe4ec")), X(nx - .3, 7.3, 7.9, 1.8, 1.4, .2, col("a84830"))]
    return L

def cedar_forest_longbow(stage):
    """삼나무 숲의 장궁: 결 고운 삼나무 장궁, 감아 오른 뿌리와 바늘잎, 줌통의 광휘 구슬과 금 고리 일곱."""
    pull = {None: 0, 0: 1, 1: 2, 2: 3}[stage]; k_b = .2 + pull * .02; xat = lambda y: 8 + 2.8 - k_b * (y - 8) ** 2 / 3.4; L = []
    for q in range(16):
        y = -4 + q * 1.5; n = abs(y + .75 - 8); x = xat(y + .75); wd = 2.1 - n * .075
        L += [B(x, y, 8, wd, 1.6, 1.6, ("8a4a2a", "9c5a34")[q % 2]), B(x - wd * .4, y, 8, .5, 1.6, 1.2, "c88850")]
        if q % 2 and not 5 < q < 10: L += [B(x, y + .5, 8, wd + .5, .5, 1.9, "f0c040")]
        if q % 3 == 0: L += [B(x + wd * .6, y + .2, 8.5, .7, 1.5, .7, "3e6a38"), B(x + wd * .9, y + .9, 7.5, .6, 1.3, .6, "5c8c48")]
    cv = Cv(.6); cv.path([(xat(2) + 1, 2), (xat(5) - .6, 4.6), (xat(7) + 1.3, 7), (xat(9.4) - .8, 9.4), (xat(12) + 1.1, 12), (xat(14.6) - .3, 14.6)], lambda t: 1.3 - .7 * t, lambda t, o: "4c3420" if o < 0 else "6c4c2e", 1.2); L += cv.boxes()
    top, bot = 19.6, -3.6; tx = xat(top)
    for y, s in ((top, 1), (bot - .4, -1)): L += [B(tx, y, 8, 1.5, 1, 1.5, "f0c040"), B(tx + .7, y + s * .9, 8, .9, 1.3, .9, "fff0a0"), B(tx + 1.3, y + s * .2, 8, 1.4, 1.1, .5, "4c8044")]
    L += [B(xat(8), 5.8, 8, 2.4, 4.4, 2.1, "5a3420"), B(xat(8) + 1.1, 6.8, 8, 1.6, 2.4, 2.4, "f0c040"), B(xat(8) + 1.5, 7.2, 8, 1.5, 1.6, 1.6, "fffbe0")]
    st = col("f4e6b0")
    if pull == 0: L.append(g["Box"](tx - .95, bot, 7.9, .3, top - bot + .5, .2, st))
    else:
        h = (top - bot) / 2; nx = tx - .8 - h * math.tan(math.radians(22.5)); ln = h / math.cos(math.radians(22.5)); X = g["Box"]
        L += [X(nx - .15, 8, 7.9, .3, ln, .2, st, rot=-22.5, pivot=(nx, 8, 8)), X(nx - .15, 8 - ln, 7.9, .3, ln, .2, st, rot=22.5, pivot=(nx, 8, 8))]
        al = 13 + pull; L += [X(nx, 7.8, 7.8, al, .4, .4, col("7c5234")), X(nx + al, 7.5, 7.7, 1.4, 1, .6, col("ffe070")), X(nx - .3, 7.3, 7.9, 1.8, 1.4, .2, col("4c8044"))]
    return L

# ================================================================= 한 재료로 여러 가지 (2026-12-31)
def qiongqi_gale_blades():
    """궁기의 돌풍 쌍검: 바람에 휜 깃날, 날개깃 코등이, 청록 바람결. 빈손에도 한 자루를 더 그린다 (CraftClient)."""
    cv = Cv(.7)
    cv.path([(8, 5), (8.2, 10), (9.4, 15.4), (11.8, 20), (15, 23.4)], lambda t: 3.6 * (1 - t) ** .5 + .5, lambda t, o: "f4fffc" if o > .55 else ("7ce0d0" if int(t * 26) % 4 else "c8fff4") if o > .05 else "3c8a90" if o > -.5 else "4a3a30", .9)
    for k in range(5): cv.path([(6.8 + k * .5, 7 + k * 2.9), (4.6 + k * .7, 9.6 + k * 3)], lambda t: 1.6 * (1 - t) + .5, lambda t, o: "8a6440" if t < .5 else "d8b888", .7)
    L = cv.boxes() + grip(-3, 3.8, ("3a4a50", "5c7478"), 1.4, 1.4, .8)
    L += [B(8, 3.6, 8, 3.4, 1.8, 2.2, "c89a4c"), B(8, 4.2, 8, 1.3, 1.3, 2.7, "7ce0d0"), B(8, -4.4, 8, 2, 1.6, 2, "c89a4c"), B(8, -5.4, 8, 1, 1.2, 1, "7ce0d0")]
    for k, (h, c) in enumerate(((4.6, "8a6440"), (3.6, "b08a5c"), (2.6, "e4cca0"))): L.append(B(10.2 + k * 1.1, 3.8 - k * .5, 8, 1.1, h, .9, c, rot=-45, pivot=(9.8 + k * .8, 3.8, 8)))
    return L + [B(7.6, -8, 8, .5, 2.8, .4, "e4cca0"), B(8.5, -7.2, 8, .5, 2, .4, "8a6440")]

def taowu_tusk_greatsword():
    """도올의 엄니 대검: 넓게 휜 엄니를 통째로 날로 세우고, 금 간 틈으로 불길이 비친다. 붉은 갈기."""
    cv = Cv(.8)
    cv.path([(8, 5.4), (8.4, 12), (8.2, 19), (6.8, 25), (4.4, 29.4)], lambda t: 7.2 * (1 - t) ** .42 + .5, lambda t, o: "fff8e4" if o > .6 else "ecdcb4" if o > .1 else "d0b884" if o > -.45 else "8c6c44" if o > -.75 else "5c4028", lambda t: 1.6 - .7 * t)
    for pts in ([(9, 8), (7.4, 11), (9, 13.6), (7.6, 16.4), (8.6, 19.4), (7.2, 22.4)], [(7.6, 11), (5.8, 12.6)], [(8.8, 13.6), (10.4, 15.2)], [(7.8, 16.4), (6, 17.8)]): cv.path(pts, .9, lambda t, o: "ffd060" if int(t * 12) % 3 == 0 else "ff6a1c", 1.9)
    L = cv.boxes() + grip(-6, 3.4, ("5c1c18", "7c2c20", "3c1410"), 1.8, 1.8, .9)
    L += [B(8, 3.2, 8, 7.4, 2, 2.8, "4c4038"), B(8, 5, 8, 5.6, 1.2, 2.4, "7c6a54"), B(8, 3.5, 8, 1.8, 1.6, 3.4, "ff6a1c"), B(8, -8, 8, 2.8, 2, 2.8, "4c4038"), B(8, -8.8, 8, 1.4, 1, 1.4, "ff6a1c")]
    for s in (-1, 1): L += [B(8 + s * 4.4, 3, 8, 1.6, 3.4, 1.8, "d0b884", rot=-s * 22.5, pivot=(8 + s * 3.8, 3.4, 8)), B(8 + s * 5.2, 6, 8, .9, 2, 1, "fff8e4")]
    for k, (x, h, c) in enumerate(((5.6, 4.2, "a82c1c"), (6.6, 5.4, "d8482c"), (9.4, 5, "a82c1c"), (10.5, 3.8, "d8482c"))): L.append(B(x, 3.2 - h, 8 + (.7 if k % 2 else -.7), .9, h, .8, c))
    return L

def fenrir_fang_spear():
    """펜리르의 송곳니 창: 늑대 송곳니 촉, 끊어진 글레이프니르 사슬, 잿빛 갈기."""
    cv = Cv(.6)
    cv.path([(8, 18.6), (8.4, 22), (8, 26), (6.6, 30.4)], lambda t: 3.8 * (1 - t) ** .5 + .4, lambda t, o: "ffffff" if o > .5 else "e8ecf0" if o > -.1 else "b0bac6" if o > -.6 else "7c8896", lambda t: 1.6 - .9 * t)
    cv.path([(9.6, 19), (11.8, 21), (12, 23.6)], lambda t: 1.8 * (1 - t) + .4, lambda t, o: "e8ecf0" if o > 0 else "9aa6b4", .9)
    L = cv.boxes() + [B(8, -14, 8, 1.3, 32, 1.3, "3a3c46"), B(8, -15.4, 8, 1.9, 1.8, 1.9, "8a94a4")] + [B(8, y, 8, 1.7, 1, 1.7, "8a94a4") for y in (-8, -2, 6, 12)]
    L += [B(8, 16.4, 8, 3.2, 2.4, 2.6, "545c6a"), B(8, 18.4, 8, 2.4, 1, 2.2, "8a94a4"), B(8, 16.8, 8, 1.2, 1.4, 3, "ff5a4a")]
    for k, (x, y, h, c) in enumerate(((5.8, 11.4, 5, "5a6070"), (6.7, 10.2, 6.4, "8a92a4"), (9.4, 10.4, 6.2, "5a6070"), (10.3, 11.8, 4.6, "b4bccc"))): L.append(B(x, y, 8 + (.6 if k % 2 else -.6), 1, h, .8, c))
    for k in range(5): L.append(B(9.6 + (.5 if k % 2 else 0), 15 - k * 1.6, 9.2, 1.1 if k % 2 else .6, 1.7, .6 if k % 2 else 1.1, "f0d070" if k % 2 else "c8a040"))
    return L

def hundun_wand():
    """혼돈의 완드: 구멍 일곱 난 살덩이 심장, 네 속성 빛이 샌다. 자루는 뒤틀린 힘줄."""
    L = []
    for k in range(13): x = 8 + .7 * math.sin(k * .9); L.append(B(x, -6 + k * 1.6, 8 + .5 * math.cos(k * .9), 1.7, 1.8, 1.7, ("5a2c3c", "7c4050", "3c1c2c")[k % 3]))
    L += [B(8, -7.4, 8, 2.4, 1.6, 2.4, "3c1c2c"), B(8, 14, 8, 3, 1.2, 3, "3c1c2c")] + ball(8, 19.4, 8, 4, "8c4a5c", "c88494", "6c3446")
    for x, y, c in ((6.2, 21, "ff7a2c"), (9.8, 21, "48a8ff"), (6, 18.2, "9cf4c8"), (10, 18.2, "e8ecf4"), (8, 19.4, "fff4e0"), (7.2, 16.6, "ffd060"), (9, 16.6, "c078ff")): L += [B(x, y - .8, 8, 1.7, 1.7, 8.3, "1a0c14"), B(x, y - .4, 8, .9, .9, 8.7, c)]
    for s in (-1, 1): L += [B(8 + s * 3.6, 21.6, 8, 1, 3.6, 1, "6c3446", rot=-s * 22.5, pivot=(8 + s * 3.4, 21.6, 8)), B(8 + s * 5, 24.4, 8, .8, 2.4, .8, "c88494"), B(8 + s * 3.8, 14.6, 8, .9, 2.6, .9, "5a2c3c", rot=s * 45, pivot=(8 + s * 3, 15.4, 8))]
    return L

def foxfire_wand():
    """여우불 완드: 흰 자작 자루, 구슬을 감싼 여우 꼬리 셋과 푸른 여우불."""
    L = [B(8, -6, 8, 1.4, 20, 1.4, "f0e8dc"), B(8, -7, 8, 2, 1.4, 2, "d8a040")] + [B(8, y, 8, 1.6, .8, 1.6, c) for y, c in ((-2, "8a5a34"), (1, "8a5a34"), (4, "d8a040"), (9, "8a5a34"), (12, "d8a040"))]
    cv = Cv(.6)
    for pts in ([(8, 13), (4.4, 15.6), (3.4, 20), (5.6, 24.4)], [(8, 13), (11.6, 15.6), (12.6, 20), (10.4, 24.4)]): cv.path(pts, lambda t: 1.4 + 2.2 * math.sin(math.pi * min(1, t * .9 + .05)), lambda t, o: "fff8f0" if t > .72 else "f09038" if o > -.3 else "c86420", 1.6)
    L += cv.boxes() + ball(8, 19.2, 8, 2.6, "5cc8ff", "ffffff", "2c84e0") + [B(8, 22.4, 8, 2, 2, 1.8, "8ce0ff"), B(8.5, 24.2, 8, 1.3, 1.8, 1.2, "c8f4ff"), B(8, 25.8, 8, .7, 1.4, .7, "ffffff")]
    return L + [B(6.4, 7.6, 8.8, .5, 4, .4, "e04838"), B(6.4, 6, 8.8, 1.1, 1.8, .8, "ff7a5c")]

def wendigo_antler_bow(stage):
    """언 뿔 활: 갈래 진 언 사슴뿔 한 쌍을 이은 활대, 서리 고드름, 푸른 시위."""
    pull = {None: 0, 0: 1, 1: 2, 2: 3}[stage]; k_b = .2 + pull * .02; xat = lambda y: 8 + 2.8 - k_b * (y - 8) ** 2 / 3.4; L = []
    for q in range(16):
        y = -4 + q * 1.5; n = abs(y + .75 - 8); x = xat(y + .75); wd = 2.2 - n * .08; ice = n > 7
        L += [B(x, y, 8, wd, 1.6, 1.6, ("a8d8ec" if ice else ("8c7458", "a08868")[q % 2])), B(x - wd * .4, y, 8, .5, 1.6, 1.2, "e4f8ff" if ice else "c4ae8c")]
    for y, s, h in ((13, 1, 4.4), (16.4, 1, 3.4), (1.4, -1, 4.4), (-1.6, -1, 3)):
        x = xat(y) + .6; L += [B(x, y if s > 0 else y - h, 8, 1.2, h, 1.2, "a08868", rot=-s * 45, pivot=(x, y, 8)), B(x + h * .72, y + (h * .72 if s > 0 else -h * .72 - 1.4), 8, .8, 1.6, .8, "d8f4ff")]
    for y, h in ((10.4, 2.2), (4.2, 1.8), (14.4, 1.6)): L.append(B(xat(y) + .9, y - h, 8, .7, h, .7, "c8f0ff"))
    top, bot = 19.6, -3.6; tx = xat(top); L += [B(xat(8), 5.8, 8, 2.4, 4.4, 2.1, "4c5c70"), B(xat(8), 6.6, 8, 2.6, .7, 2.3, "bfe8f8"), B(xat(8), 8.6, 8, 2.6, .7, 2.3, "bfe8f8")]
    return L + bow_string(tx, top, bot, pull, "a8ecff", "d8f4ff", "7cb8d8")

def bow_string(tx, top, bot, pull, string, tip, vane):
    st = col(string)
    if pull == 0: return [g["Box"](tx - .95, bot, 7.9, .3, top - bot + .5, .2, st)]
    h = (top - bot) / 2; nx = tx - .8 - h * math.tan(math.radians(22.5)); ln = h / math.cos(math.radians(22.5)); X = g["Box"]; al = 13 + pull
    return [X(nx - .15, 8, 7.9, .3, ln, .2, st, rot=-22.5, pivot=(nx, 8, 8)), X(nx - .15, 8 - ln, 7.9, .3, ln, .2, st, rot=22.5, pivot=(nx, 8, 8)),
            X(nx, 7.8, 7.8, al, .4, .4, col("7c5234")), X(nx + al, 7.5, 7.7, 1.4, 1, .6, col(tip)), X(nx - .3, 7.3, 7.9, 1.8, 1.4, .2, col(vane))]

def imugi_fang_crossbow(stage):
    """이무기의 독니 석궁: 앞(+y)으로 뻗은 검푸른 틀, 활대 양 끝에 독니, 녹색 독 구슬. stage: None 쉬는 모습, 0·1·2 당김, 3 메긴 화살."""
    L = [B(8, -3, 8, 1.6, 15, 2.2, "48708c"), B(8, -4.4, 8, 2.6, 4, 2.6, "2c3c4c"), B(8, -1.4, 8, 2.4, .9, 2.6, "aab6d6"), B(8, 5, 8, 2.4, .9, 2.6, "aab6d6"), B(8, -3.6, 6, 1.1, 1.6, 2.4, "1e2a38"), B(8, 12, 8, 3.4, 3.4, 2.6, "3c5468"), B(8, 13, 8, 1.8, 1.8, 3.2, "8ce03c"), B(8, 15.2, 8, 2.2, 1.6, 2, "aab6d6"), B(8, 16.6, 8, 1.2, 1.8, 1.2, "5f76a4")]
    for y in (1, 3, 7.4, 9.4): L.append(B(8, y, 9.2, 1.4, 1, .5, "48708c"))
    tense = {None: 0, 0: 0, 1: 1, 2: 2, 3: 2}[stage]; tipx, tipy = 9.4 - tense * .5, 10.4 - tense * .8
    for s in (-1, 1):
        for k in range(8):
            t = (k + .5) / 8; L.append(B(8 + s * (1.4 + (tipx - 1.6) * t), 13.4 - (13.4 - tipy) * t * t, 8, 1.4, 2.4 - .6 * t, 1.7 - .5 * t, ("5c8ca8", "48708c")[k % 2]))
        L += [B(8 + s * tipx, tipy - .6, 8, 1.6, 1.4, 1.5, "aab6d6"), B(8 + s * (tipx + .5), tipy + .6, 8, 1.3, 2, 1.2, "ece6d2"), B(8 + s * (tipx + .3), tipy + 2.4, 8, .8, 1.6, .8, "fff8e8"), B(8 + s * (tipx + .3), tipy + 3.8, 8, .4, .6, .4, "8ce03c")]
    st = col("e8f0dc"); X = g["Box"]
    if stage is None: L.append(X(8 - tipx, tipy - .2, 8.8, tipx * 2, .5, .5, st))
    else:
        a = 22.5 if tense < 2 else 45; ln = tipx / math.cos(math.radians(a)); ny = tipy - tipx * math.tan(math.radians(a))
        L += [X(8, ny, 8.9, ln, .5, .5, st, rot=a, pivot=(8, ny, 9)), X(8 - ln, ny, 8.9, ln, .5, .5, st, rot=-a, pivot=(8, ny, 9))]
        if stage == 3: L += [B(8, ny, 9.6, .5, 14, .5, "7c5234"), B(8, ny + 14, 9.6, 1.1, 1.8, .8, "8ce03c"), B(8, ny, 9.6, 1.5, 1.8, .3, "48708c")]
    return L

NEW = {f.__name__: f for f in (black_shuck_dagger, curupira_mane_spear, minotaur_horn_spear, kamaitachi_sickle, karakasa_umbrella, cursed_claw_blade, bloody_sickle, qilin_sword, dead_captain_cutlass, ghost_sailor_cutlass, qalupalik_nail_sword, troll_tusk_sword, hellfire_spear,
       black_silk_whip, luwu_claw_battleaxe, lesser_guardian_sword, guardian_sword, bifang_flame_fan, thunder_orb_wand, reaper_scythe, gungnir, laevateinn,
       qiongqi_gale_blades, taowu_tusk_greatsword, fenrir_fang_spear, hundun_wand, foxfire_wand)}
def register(gg):
    g.update(gg)
    for n, f in NEW.items(): f(); gg["WEAPONS"][n] = f      # 한 번 불러 색을 팔레트에 넣는다
    for s in (None, 0, 1, 2): celestial_bow(s); centaur_bow(s); cedar_forest_longbow(s); wendigo_antler_bow(s)
    for s in (None, 0, 1, 2, 3): imugi_fang_crossbow(s)
    gg["tiger_claws"]()
