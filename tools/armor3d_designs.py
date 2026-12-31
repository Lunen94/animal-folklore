# 방어구 입체 모델 디자인 (2026-12-23 전면 재제작). 사용자 시안을 기준으로 한 세트씩.
# beast_armor3d.py 가 불러 DESIGNS 에 넣는다. 재질은 함수: f(face, i, j, w, h) → 색 또는 None(뚫림).
import math

def C(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
def mix(a, b, t):
    t = max(0.0, min(1.0, t)); return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3)) + (255,)
def sh(c, k): return tuple(max(0, min(255, int(v * k))) for v in c[:3]) + (255,)
def rnd(i, j, s=0):
    n = (i * 374761393 + j * 668265263 + s * 1274126177) & 0xffffffff
    n = ((n ^ (n >> 13)) * 1274126177) & 0xffffffff
    return ((n ^ (n >> 16)) & 0xffff) / 65535.0
FS = {"north": 1, "south": 2, "east": 3, "west": 4, "up": 5, "down": 6}

# ================================================================= 재질
def plate(base, hi, lo, seed=0, trim=None, n=0.10):
    """판금: 위 모서리 광택, 아래 그늘, 얼룩. trim 이 있으면 네 가장자리를 그 색 테로."""
    def f(face, i, j, w, h):
        t = j / max(1, h - 1)
        if trim and w > 2 and h > 1 and face not in ("up", "down") and (i in (0, w - 1) or j in (0, h - 1)):
            return sh(trim, (1.12 if j == 0 or i == 0 else 0.82) + 0.12 * (rnd(i, j, seed + 9) - 0.5))
        k = 1.05 - 0.18 * t + n * 2 * (rnd(i, j, seed + FS[face]) - 0.5)
        if face not in ("up", "down"):
            if j == 0 and h > 1: return sh(hi, k)
            if j == h - 1 and h > 2: return sh(lo, k * 1.05)
            if i == 0 and w > 3: return sh(mix(base, hi, 0.5), k)
            if i == w - 1 and w > 3: return sh(mix(base, lo, 0.5), k)
        return sh(base, k)
    return f

def cloth(base, lo, seed=0, fold=3, hem=None, hem2=None, rag=0):
    """천: 세로 주름, 아래로 짙어짐. hem = 끝단 색, rag = 해진 끝(뚫림) 줄 수."""
    def f(face, i, j, w, h):
        if face == "down" and (rag or hem): return None if rag else sh(hem, 0.8)
        side = face not in ("up", "down"); t = j / max(1, h - 1)
        if side and rag and h - j <= rag and rnd(i, seed, 3) > (h - j) / (rag + 0.6): return None
        if side and hem and j == h - 1 and h > 1: return sh(hem, 0.94 + 0.12 * rnd(i, 1, seed))
        if side and hem2 and j == h - 2 and h > 3: return sh(hem2, 0.96)
        k = 1.06 - 0.2 * t + 0.09 * (rnd(i, j, seed + FS[face]) - 0.5)
        f_ = (i + seed + (j // 5)) % fold
        c = mix(base, lo, 0.55) if f_ == 0 else (sh(base, 1.1) if f_ == 1 else base)
        return sh(c, k)
    return f

def scales(base, lo, hi, glow=None, rate=0.0, seed=0, cw=4, ch=3):
    """겹친 비늘: 비늘마다 위 그늘·가운데 바탕·아래 끝 밝음, 드문드문 glow."""
    def f(face, i, j, w, h):
        r = j // ch; jj = j % ch; ii = (i + (cw // 2 if r % 2 else 0)) % cw; col = (i + (cw // 2 if r % 2 else 0)) // cw
        k = 1.1 - 0.2 * (j / max(1, h - 1)); v = rnd(col, r, seed + FS[face])
        edge = ii in (0, cw - 1)
        if jj == 0: c = lo if edge else mix(base, lo, 0.45)
        elif jj < ch - 1: c = mix(base, lo, 0.5) if edge else base
        else: c = lo if edge else ((glow if (glow and v < rate) else hi))
        if glow and v < rate and jj == ch - 2 and not edge: c = mix(c, glow, 0.55)
        return sh(c, k * (0.95 + 0.12 * v))
    return f

def feather(root, tip, shaft=None, end=None, up=False, seed=0):
    """깃털 한 장: 넓은 면은 끝이 뾰족하게 뚫림, 가운데 깃대. end = 맨 끝 색."""
    def f(face, i, j, w, h):
        if face == "up": return sh(root, 0.95)
        if face == "down": return None
        if up: j = h - 1 - j
        t = j / max(1, h - 1)
        if w == 1 and h > 2:
            return None if t > 0.7 else sh(mix(root, tip, t), 0.8)
        c0 = (w - 1) / 2.0; half = w / 2.0 * (1.0 if t < 0.55 else max(0.18, 1.0 - (t - 0.55) / 0.45 * 0.95))
        if abs(i - c0) > half: return None
        c = mix(root, tip, (t ** 1.3) * 1.05)
        if end is not None and t > 0.62: c = mix(c, end, 0.55 if t < 0.76 else 1.0)
        elif abs(i - c0) < 0.6 and w >= 3: c = mix(c, shaft, 0.6) if shaft else sh(c, 1.14)
        elif (i + j + seed) % 3 == 0: c = sh(c, 0.88)
        return sh(c, 1.03 - 0.06 * rnd(i, j, seed))
    return f

def blade(base, hi, lo, glow=None, gl2=None, seed=0):
    """큰 비늘판 한 장: 아래가 둥글게 좁아지고 끝에 불씨(glow)."""
    def f(face, i, j, w, h):
        if face == "down": return None
        t = j / max(1, h - 1)
        if face == "up": return hi
        if w == 1 and h > 2: return None if t > 0.8 else sh(base, 0.8)
        if h > 2 and j == h - 1 and i in (0, w - 1): return None
        v = rnd(i, j, seed); c = mix(base, hi, 0.75) if j == 0 else (mix(base, hi, 0.3) if i == 0 else (mix(base, lo, 0.6) if i == w - 1 else base))
        if glow is not None and rnd(seed, 7, 3) < 0.6:
            if j == h - 1: c = glow
            elif j == h - 2 and abs(i - (w - 1) / 2) < w / 3: c = gl2 or mix(base, glow, 0.6)
        elif j == h - 1: c = lo
        return sh(c, 1.04 - 0.1 * t + 0.1 * (v - 0.5))
    return f

def fur(cols, seed=0, jag=2, tip=None):
    """털: 세로 털 뭉치, 끝이 들쭉날쭉 뚫림."""
    def f(face, i, j, w, h):
        if face == "down": return None if jag else sh(cols[-1], 0.8)
        s = seed + FS[face]
        if face != "up" and jag and h - j <= min(jag, h - 1):
            cut = int(rnd(i // (1 if w < 5 else 1), 5, s) * (min(jag, h - 1) + 0.99))
            if h - j <= cut: return None
        t = j / max(1, h - 1); q = (j + int(rnd(i, 1, s) * 3)) // 3
        c = cols[int(rnd(i, q, s) * len(cols)) % len(cols)]
        if tip is not None and face != "up" and t > 0.55: c = mix(c, tip, (t - 0.55) * 2.0)
        if (j + int(rnd(i, 1, s) * 3)) % 3 == 2: c = sh(c, 0.86)
        return sh(c, 1.06 - 0.14 * t)
    return f

def tiger(base, dark, light, seed=0, period=6.0, width=1.9, jag=0, tip=None):
    """줄무늬 털가죽: 물결치는 검은 줄, 밝은 털 섞임."""
    def f(face, i, j, w, h):
        s = seed + FS[face]
        if face == "down" and jag: return None
        if face not in ("up", "down") and jag and h - j <= int(rnd(i, 5, s) * (jag + 0.99)): return None
        v = (i * 0.45 + j * 1.0 + 0.9 * math.sin(i * 0.5 + seed) + seed) % period; t = j / max(1, h - 1)
        c = dark if v < width else (light if v > period - 1.2 else base)
        if tip is not None and t > 0.7: c = mix(c, tip, (t - 0.7) * 2.8)
        return sh(c, 1.05 - 0.14 * t + 0.14 * (rnd(i, j, s) - 0.5))
    return f

def silk(base, dark, glint, hem=None, seed=0, rag=0):
    """물비단: 비스듬히 흐르는 푸른 광택, 흰 끝단."""
    def f(face, i, j, w, h):
        side = face not in ("up", "down")
        if side and rag and h - j <= int(rnd(i // 2, 5, seed) * (rag + 0.99)): return None
        cut = int(rnd(i // 2, 5, seed) * (rag + 0.99)) if rag else 0
        if side and hem and h > 2 and j == h - 1 - cut: return sh(hem, 0.92 + 0.12 * rnd(i, 1, seed))
        if face == "down" and rag: return None
        v = (i * 0.8 + j * 0.55 + 1.3 * math.sin(j * 0.6 + seed) + seed * 1.7) % 8.0
        c = glint if v < 0.9 else (mix(base, glint, 0.35) if v < 1.9 else (dark if 4.0 < v < 5.8 else base))
        return sh(c, 1.08 - 0.16 * (j / max(1, h - 1)) + 0.1 * (rnd(i, j, seed) - 0.5))
    return f

def zig(base, light, mark, seed=0, at=0.35, n=1, bw=1.3, stitch=None):
    """라이주 가죽: 노란 털가죽에 남색 번개무늬. 옆·앞면마다 n 줄."""
    seq = [0, 1, 2, 3, 1.4, 2.4, 3.4, 4.4, 2.8, 3.8, 4.8]
    def f(face, i, j, w, h):
        k = 1.06 - 0.14 * (j / max(1, h - 1)) + 0.12 * (rnd(i, j, seed + FS[face]) - 0.5)
        if face not in ("up", "down") and w >= 4:
            for q in range(n):
                x0 = w * (at if q == 0 else 1 - at) - 2; d = 1 if q == 0 else -1
                if q: x0 = w - 1 - (w * at - 2)
                x = x0 + d * (seq[j % len(seq)] * (0.8 if w < 6 else 1.0))
                if 1 <= j < h - 1 and abs(i - x) < bw: return sh(mark, k)
            if stitch and i == w // 2 and j % 2 == 0: return sh(stitch, k)
        return sh(light if rnd(i // 2, j // 2, seed) > 0.72 else base, k)
    return f

def hexes(base, hi, seam, rim=None, seed=0, cw=6, ch=4):
    """등딱지: 육각 칸과 갈색 솔기, 칸마다 가운데가 밝다. rim = 가장자리 테."""
    def f(face, i, j, w, h):
        if rim and w > 3 and h > 3 and (i in (0, w - 1) or j in (0, h - 1)): return sh(rim, 1.08 if j == 0 or i == 0 else 0.84)
        r = j // ch; jj = j % ch; ii = (i + (cw // 2 if r % 2 else 0)) % cw
        k = 1.08 - 0.18 * (j / max(1, h - 1)) + 0.12 * (rnd(i, j, seed + FS[face]) - 0.5)
        if (jj == 0 and 1 <= ii <= cw - 2) or (ii == 0 and jj): return sh(seam, k)
        return sh(hi if jj == 1 and 1 < ii < cw - 1 else base, k)
    return f

def leather(base, seed=0, st=None):
    lo = sh(base, 0.72)
    def f(face, i, j, w, h):
        k = 1.05 - 0.14 * (j / max(1, h - 1)) + 0.12 * (rnd(i, j, seed + FS[face]) - 0.5)
        if face not in ("up", "down"):
            if st and h >= 3 and j in (1, h - 2) and i % 3 == 1: return sh(st, k)
            if j == h - 1 and h > 1: return sh(lo, k)
            if j == 0 and h > 1: return sh(base, k * 1.16)
        return sh(base, k)
    return f

def gem(c):
    def f(face, i, j, w, h):
        if w * h == 1: return c
        if i + j == 0: return mix(c, C("ffffff"), 0.45 if w * h <= 4 else 0.75)
        return sh(c, 0.68) if (i == w - 1 or j == h - 1) and w > 1 else c
    return f
def solid(c, n=0.08, seed=0):
    return lambda face, i, j, w, h: sh(c, 1 + n * 2 * (rnd(i, j, seed + FS[face]) - 0.5))
def bone(seed=0): return plate(C("d8c8a4"), C("f0e6cc"), C("a08c68"), seed)
def art(rows, pal, bg):
    """넓은 면에 도트 그림 (면 크기에 맞춰 늘리거나 줄임). bg=None 이면 그림 밖은 뚫린다."""
    n = max(len(r) for r in rows); rows = [r.ljust(n, " ") for r in rows]
    def f(face, i, j, w, h):
        if face not in ("up", "down") and w >= 2:
            c = pal.get(rows[min(len(rows) - 1, int((j + 0.5) * len(rows) / h))][min(n - 1, int((i + 0.5) * n / w))])
            if c: return sh(c, 1.04 - 0.08 * rnd(i, j, 5))
        return bg(face, i, j, w, h) if bg else None
    return f


# ================================================================= 조각 도우미
Cube = S = None
def face_hole(cols=(1, 6), rows=(3, 7)):
    return lambda face, i, j, w, h: "none" if face == "north" and cols[0] <= i <= cols[1] and rows[0] <= j <= rows[1] else None
def open_head(from_row):
    # 두건처럼 아래가 트인 머리쓰개: 옆면의 from_row 줄부터 비운다
    return lambda face, i, j, w, h: "none" if face == "down" or (face != "up" and j >= from_row) else None
def skull(m, inf=1.0, cols=(1, 6), rows=(3, 7)): return Cube("helm", -4, -8, -4, 8, 8, 8, m, inf, front=face_hole(cols, rows))
def torso(m, inf=1.0): return Cube("chest", -4, 0, -2, 8, 12, 4, m, inf)
def arm(m, y=-2, h=12, inf=0.9): return Cube("rarm", -3, y, -2, 4, h, 4, m, inf)
def hips(m, inf=0.6): return Cube("belt", -4, 7, -2, 8, 5, 4, m, inf)
def leg(m, h=10, inf=0.55): return Cube("rgreave", -2, 0, -2, 4, h, 4, m, inf)
def boot(m, y=7, inf=0.95): return Cube("rboot", -2, y, -2, 4, 12 - y, 4, m, inf)
def toe(m, sole=None):
    out = [Cube("rboot", -2.9, 9.6, -4.9, 5.8, 2.6, 2.4, m)]
    if sole: out.append(Cube("rboot", -3.15, 11.9, -5.1, 6.3, 1.2, 8.3, sole))
    return out
def hang(group, x, y, z, w, h, m, rx=0.0, ry=0.0, rz=0.0, d=0.7):
    return Cube(group, -w / 2, 0, -d / 2, w, h, d, m, 0, pivot=(x, y, z), rot=(rx, ry, rz), local=True)
def side(group, x, y, z, w, h, m, rz=0.0, rx=0.0, d=0.7):
    return Cube(group, -d / 2, 0, -w / 2, d, h, w, m, 0, pivot=(x, y, z), rot=(rx, 0, rz), local=True)
def ring(group, x0, z0, x1, z1, y, w, h, mats, tilt=0.2, nx=3, nz=2, sides="FBRL", spread=0.12, dy=0.0):
    """상자 둘레에 깃·비늘·털을 늘어뜨린다 (F 앞 · B 뒤 · R 오른쪽(-x) · L 왼쪽)."""
    out = []; q = 0
    cx = (x0 + x1) / 2; hw = max(0.1, (x1 - x0) / 2)
    for fc in "FB":
        if fc not in sides: continue
        for k in range(nx):
            x = x0 + (x1 - x0) * (k + 0.5) / nx; m = mats[q % len(mats)]; q += 1
            yy = y + dy * (1 - abs(x - cx) / hw)
            out.append(hang(group, x, yy, z0 if fc == "F" else z1, w, h, m, rx=(-tilt if fc == "F" else tilt), rz=-spread * (x - cx) / hw * (1)))
    for fc in "RL":
        if fc not in sides: continue
        for k in range(nz):
            z = z0 + (z1 - z0) * (k + 0.5) / nz; m = mats[q % len(mats)]; q += 1
            out.append(side(group, x0 if fc == "R" else x1, y, z, w, h, m, rz=(tilt if fc == "R" else -tilt)))
    return out
def fringe(group, x0, z0, x1, z1, y, h, mk, tilt=0.15, sides="FBRL", d=0.9, seed=0):
    """상자 둘레에 넓은 털 띠를 한 면에 한 장씩. mk(seed) → 재질."""
    W, Z = x1 - x0, z1 - z0; cx, cz = (x0 + x1) / 2, (z0 + z1) / 2; out = []
    if "F" in sides: out.append(hang(group, cx, y, z0, W + 0.6, h, mk(seed), rx=-tilt, d=d))
    if "B" in sides: out.append(hang(group, cx, y, z1, W + 0.6, h, mk(seed + 1), rx=tilt, d=d))
    if "R" in sides: out.append(side(group, x0, y, cz, Z + 0.6, h, mk(seed + 2), rz=tilt, d=d))
    if "L" in sides: out.append(side(group, x1, y, cz, Z + 0.6, h, mk(seed + 3), rz=-tilt, d=d))
    return out
def box_band(group, x0, y, z0, x1, h, z1, m): return Cube(group, x0, y, z0, x1 - x0, h, z1 - z0, m)
def claws(group, pts, m=None, h=2.4, rx=-0.25):
    return [hang(group, x, y, z, 0.8, h, m or bone(3), rx=rx, d=0.8) for x, y, z in pts]
def diamond(group, x, y, z, r, m, edge=None):
    out = []
    if edge: out.append(Cube(group, -r - 0.6, -r - 0.6, -0.3, 2 * r + 1.2, 2 * r + 1.2, 0.6, edge, 0, pivot=(x, y, z + 0.15), rot=(0, 0, 0.785), local=True))
    out.append(Cube(group, -r, -r, -0.4, 2 * r, 2 * r, 0.8, m, 0, pivot=(x, y, z - 0.15), rot=(0, 0, 0.785), local=True)); return out

# ================================================================= 디자인
# ---- 내열 비늘 (살라만더 비늘 + 화서의 털)
def set_heat_scale():
    B, H, L = C("443d4c"), C("6a6174"), C("231e29"); GL, G2 = C("ff8a1e"), C("c8420e")
    M = scales(B, L, H, GL, 0.16, 1); P = plate(B, H, L, 2)
    def bl(k): return [blade(B if q % 2 else sh(B, 1.15), H, L, GL, G2, k * 7 + q) for q in range(9)]
    F = lambda s: fur([C("c8281e"), C("a81c18"), C("dc3c26")], s, 2, C("ffb06a"))
    c = [skull(M), torso(M), arm(M), hips(M), leg(M), boot(P)]
    # 투구: 가운데 능선 · 이마판과 불씨 보석 · T자 얼굴 · 겹 비늘 옆
    c += [Cube("helm", -1.2, -10.6, -5.6, 2.4, 2, 10.4, plate(H, C("857b90"), B, 3)), Cube("helm", -1.2, -9.4, 4.4, 2.4, 6, 1.4, P),
          Cube("helm", -5.4, -6.6, -5.9, 10.8, 2, 1.4, plate(B, H, L, 4)), Cube("helm", -1, -6.9, -6.5, 2, 2, 1, gem(GL)),
          S(Cube("helm", -3.4, -6.2, -6.2, 1.4, 1, 0.6, solid(C("d8421a")))),
          S(Cube("helm", -5.5, -5, -5.8, 2.6, 5.6, 1.4, P)), S(Cube("helm", -3.0, -2.2, -5.7, 1.2, 2.6, 1.0, plate(L, B, L, 6))),
          S(Cube("helm", -5.8, -9.8, -5.4, 4.6, 3.4, 5, plate(B, H, L, 7)))]
    c += ring("helm", -5.2, -4, 5.2, 5.2, -7.2, 3.4, 3.6, bl(1), 0.18, 3, 3, "BRL") + ring("helm", -5.4, -4, 5.4, 5.4, -4, 3.4, 3.8, bl(2), 0.24, 3, 3, "BRL")
    # 가슴: 비늘 네 겹 (V자) · 붉은 털 깃
    for r in range(4): c += ring("chest", -4.6, -3.2, 4.6, 3.2, 0.6 + r * 2.5, 3.4, 4.0, bl(3 + r), 0.13, 3 if r % 2 else 4, 2, "FB", 0.1, 0.9)
    c += fringe("chest", -4.4, -3.6, 4.4, 3.8, -1.3, 4.2, F, 0.42, "FB", 1.4, 3)
    c += [S(Cube("chest", -4.9, -1.9, -3.9, 3.2, 1.4, 7.8, fur([C("c8281e"), C("dc3c26")], 8, 0)))]
    # 어깨 세 겹 비늘 + 털 깃 · 팔 털 소매
    c += [Cube("rarm", -4.6, -4.0, -3.4, 6, 2, 6.8, plate(B, H, L, 5))]
    for r in range(3): c += ring("rarm", -4.5 + r * 0.2, -3.2, 1.4, 3.2, -2.6 + r * 2.1, 3.2, 3.4, bl(10 + r), 0.34 - r * 0.07, 2, 2, "FBR")
    c += [hang("rarm", 0.6, -4.2, -3.2, 3.6, 4.6, F(20), rx=-0.35, rz=0.5, d=1.2), hang("rarm", 0.6, -4.2, 3.2, 3.6, 4.6, F(21), rx=0.35, rz=0.5, d=1.2),
          Cube("rarm", -2.4, -4.6, -3, 3.8, 1.2, 6, fur([C("c8281e"), C("dc3c26")], 22, 0))]
    c += [Cube("rarm", -4.2, 4.4, -3.2, 6.4, 1.2, 6.4, solid(C("b0221a")))] + fringe("rarm", -4.1, -3.1, 2.1, 3.1, 5.0, 3.4, F, 0.24, "FBRL", 1, 23)
    # 띠와 불씨 버클 · 비늘 치마 · 무릎 아래 털
    c += [Cube("belt", -5, 9.6, -3.2, 10, 1.6, 6.4, leather(C("a8241c"), 1)), Cube("belt", -1.5, 9.1, -4.0, 3, 2.6, 1, P), Cube("belt", -0.8, 9.7, -4.4, 1.6, 1.5, 0.8, gem(GL)),
          hang("belt", 0, 11, -3.1, 3.6, 5, blade(B, H, L, GL, G2, 4), rx=-0.12), hang("belt", 0, 11, 3.1, 3.6, 5, blade(B, H, L, GL, G2, 4), rx=0.12)]
    for r in range(3): c += ring("rgreave", -2.7, -2.7, 2.5, 2.7, -0.6 + r * 2.3, 3.2, 3.8, bl(20 + r), 0.2 - r * 0.03, 2, 2, "FBR")
    c += fringe("rgreave", -2.7, -2.7, 2.5, 2.7, 6.2, 3.0, F, 0.24, "FBRL", 1, 30)
    c += toe(P) + [Cube("rboot", -1.1, 9.2, -5.1, 2.2, 1, 2.2, gem(GL)), Cube("rboot", -3.2, 11.9, -5.1, 6.2, 1, 8.2, plate(L, B, L))] + ring("rboot", -3, -3, 2.8, 3, 7.0, 3, 3.6, bl(26), 0.14, 2, 2, "FBR")
    return c

# ---- 필방 불깃
def set_bifang_flame():
    T, TL, TD = C("1f7f92"), C("3fa9b4"), C("125060"); R, RL = C("d0202c"), C("f03a34"); O, Y = C("ff8416"), C("ffc22e")
    ft = [feather(TL, T, TD, None, seed=q) for q in range(3)]; fr = feather(RL, R, C("8e1420"), O, seed=4); fo = feather(R, O, C("a01a20"), Y, seed=5); fto = feather(T, TD, TL, O, seed=6)
    under = cloth(C("4a3a3e"), C("33272b"), 3); beak = plate(C("e8dcc4"), C("fff8e6"), C("b8a688"), 1); tl = plate(T, TL, TD, 3)
    c = [skull(feathered := scales(T, TD, TL, C("d0202c"), 0.18, 2, 4, 3), 1.0, (1, 6), (3, 7)), torso(under), arm(under), hips(under), leg(under), boot(tl)]
    # 투구: 뒤로 젖혀진 깃 볏 (여러 겹) · 이마 부리
    crest = [(-3.6, -8.6, -4, 1.95, .55), (-1.8, -9, -4.4, 1.95, .2), (0, -9, -4.6, 1.95, 0), (1.8, -9, -4.4, 1.95, -.2), (3.6, -8.6, -4, 1.95, -.55),
             (-4.2, -8.4, -1, 1.85, .7), (-2, -9, -1, 1.98, .28), (0, -9, -1.2, 2.15, 0), (2, -9, -1, 1.98, -.28), (4.2, -8.4, -1, 1.85, -.7),
             (-3.6, -8, 2.4, 1.7, .6), (-1.3, -8.6, 2.6, 1.9, .2), (1.3, -8.6, 2.6, 1.9, -.2), (3.6, -8, 2.4, 1.7, -.6),
             (-3, -6, 4.6, 1.2, .5), (0, -6.4, 4.8, 1.35, 0), (3, -6, 4.6, 1.2, -.5), (-2.4, -3.4, 4.8, .75, .3), (2.4, -3.4, 4.8, .75, -.3)]
    for q, (x, y, z, rx, rz) in enumerate(crest):
        m = [ft[0], fr, fo, ft[1], fo][q % 5]
        c.append(hang("helm", x, y, z, 3.2, 8.5 if q < 14 else 7, m, rx=rx, rz=rz, d=0.8))
    for z, m, y, rz in ((-3, ft[0], -6.4, .3), (-0.4, fr, -6.8, .42), (2.4, fo, -6.6, .5)):
        c.append(S(side("helm", -5.0, y, z, 3.4, 7, m, rz=rz, rx=0.95)))
    c += [Cube("helm", -5.2, -6.8, -5.6, 10.4, 1.8, 1.2, tl), S(Cube("helm", -5.3, -5.2, -5.3, 1.5, 5, 1.6, tl)),
          Cube("helm", -1.8, -7.4, -6.4, 3.6, 1.6, 1.2, beak), Cube("helm", -1, -7.8, -6.9, 2, 3, 1.2, beak), Cube("helm", -0.5, -5, -6.7, 1, 2, 0.9, plate(C("d2c4a8"), C("e8dcc4"), C("a89678")))]
    # 가슴: 깃 망토 V자 + 부리 여밈
    for r, (y, ms) in enumerate(((7.6, [ft[0], fto, ft[1]]), (5.2, [ft[1], fr, ft[0]]), (2.8, [fr, ft[0], fo]), (0.4, [ft[0], ft[1]]))):
        c += ring("chest", -4.7, -3.2 - r * 0.12, 4.7, 3.2 + r * 0.12, y, 3.6, 5.2, ms, 0.12, 4 if r % 2 else 3, 2, "FB", 0.16, 1.2)
    c += [hang("chest", 0, 5, -4.0, 2.6, 6, fr, rx=-0.08), S(hang("chest", -3.2, -1.4, -3.6, 3.6, 6, ft[1], rx=-0.2, rz=-0.65, d=1)), S(hang("chest", -3.2, -1.4, 3.6, 3.6, 6, ft[1], rx=0.2, rz=-0.65, d=1)),
          S(Cube("chest", -4.8, -1.8, -3.6, 3, 1.4, 7.2, tl)),
          Cube("chest", -2, 1.0, -4.9, 4, 1.6, 1.2, beak), Cube("chest", -1.1, 0.6, -5.4, 2.2, 3.4, 1.2, beak), Cube("chest", -0.6, 3.8, -5.2, 1.2, 1.8, 0.9, beak)]
    # 어깨 깃 세 겹 · 팔찌
    c += [Cube("rarm", -4.4, -3.9, -3.2, 5.8, 1.8, 6.4, tl)]
    c += ring("rarm", -4.4, -3.2, 1.2, 3.2, 0.6, 3.2, 5, [fo, fto], 0.3, 2, 3, "FBR", 0.2) + ring("rarm", -4.5, -3.3, 1.2, 3.3, -1.2, 3.2, 4.4, [fr, ft[0]], 0.42, 2, 3, "FBR", 0.2) + ring("rarm", -4.4, -3.3, 1.4, 3.3, -3.4, 3.2, 3.8, ft, 0.55, 2, 3, "FBR", 0.2)
    c += [Cube("rarm", -4.2, 4.6, -3.2, 6.4, 3.4, 6.4, plate(T, TL, TD, 9)), Cube("rarm", -4.4, 5.8, -3.4, 6.8, 1, 6.8, plate(TL, C("62c4cc"), T, 9))] + ring("rarm", -4.2, -3.2, 2, 3.2, 7.2, 3, 3.4, [ft[0], fto], 0.2, 2, 2, "FBR")
    # 깃 치마 · 정강이 V
    c += [Cube("belt", -5, 9.4, -3.1, 10, 1.6, 6.2, tl)] + ring("belt", -4.2, -3.2, 4.2, 3.2, 10.2, 3.4, 5.4, [ft[0], fr, ft[1]], 0.16, 3, 2, "FB")
    for r, ms in enumerate(([fo, fto], [ft[0], fr], ft)): c += ring("rgreave", -2.8, -2.8, 2.4, 2.8, 3.4 - r * 1.9, 3.2, 5, ms, 0.2 + 0.05 * r, 2, 2, "FBR", 0.12)
    c += [Cube("rgreave", -2.3, 6, -3.1, 4.6, 4, 1, tl), side("rgreave", -2.8, 6, 0.6, 4, 4.6, fo, rz=0.2)]
    c += [hang("rboot", -1.2, 5.6, -3.4, 1.8, 4.2, solid(R), rx=-0.02, rz=-0.38), hang("rboot", 1.2, 5.6, -3.4, 1.8, 4.2, solid(R), rx=-0.02, rz=0.38)]
    c += toe(tl) + [Cube("rboot", -1.6, 9.2, -4.6, 3.2, 1, 3, solid(RL)), Cube("rboot", -3.1, 10.6, -5.4, 6.2, 2.2, 2.4, plate(O, Y, C("e0600c"))), Cube("rboot", -3.1, 11.8, -3, 6.2, 1, 6, leather(C("8a4a2a")))]
    return c

# ---- 먹빛 물비단
def set_ink_silk():
    N, D, G, W = C("2a2c4e"), C("191a32"), C("5470d0"), C("dcdcec")
    k = lambda s=0, rag=0, hem=W: silk(N, D, G, hem, s, rag); plain = lambda s=0: silk(N, D, G, None, s); wh = cloth(C("e2e6f0"), C("b4bccf"), 1)
    dark = cloth(C("2a2f42"), C("1a1e2c"), 2)
    c = [Cube("helm", -4, -8, -4, 8, 8, 8, plain(1), 0.8, front=open_head(3)), torso(plain(2)), hips(plain(4)), leg(k(5), 11, 0.8), boot(cloth(C("2c3052"), C("1a1c34"), 2, 2))]
    # 두건: 감아 올린 천 겹 · 매듭 · 긴 드림
    for q, (y, e, h) in enumerate(((-6.4, 5.7, 1.9), (-7.9, 5.9, 1.9), (-9.3, 5.4, 1.8))):
        c.append(Cube("helm", -e, y, -e, 2 * e, h, 2 * e, silk(N, D, G, None, q * 3 + 1)))
    c += [Cube("helm", -4.2, -10.4, -4.2, 8.4, 1.6, 8.4, plain(8)), Cube("helm", -5.95, -6.6, -5.95, 11.9, 0.7, 11.9, solid(W)),
          hang("helm", 2.2, -9.4, -6.0, 2.2, 7, plain(4), rx=0.03, rz=0.72, d=0.8), hang("helm", -3, -9.6, -6.0, 2, 5.4, plain(7), rx=0.03, rz=-0.8, d=0.8),
          Cube("helm", 4.8, -7.6, -3, 2, 3, 3, silk(N, D, G, W, 5)), Cube("helm", 5.1, -7, -3.6, 1.2, 1.6, 0.9, solid(C("c4ccdc"))),
          side("helm", 5.9, -5.6, -1.6, 3, 9, k(6, 1), rz=-0.12, rx=0.06), side("helm", 5.7, -5.6, 1.0, 2.6, 12, k(9, 1), rz=-0.2, rx=0.12),
          hang("helm", 0, -5.4, 5.6, 9, 6.4, k(3, 1), rx=0.1)]
    # 엇여민 깃 · 옷자락
    c += [hang("chest", -2.5, -0.6, -3.4, 2.2, 8.4, solid(W), rx=0, rz=-0.5, d=0.6), hang("chest", 2.5, -0.6, -3.7, 2.2, 9.4, solid(W), rx=0, rz=0.5, d=0.6),
          hang("chest", -3.0, -0.8, -3.6, 2.4, 9, k(1, 0, None), rx=0, rz=-0.46, d=0.8), hang("chest", 3.0, -0.8, -3.9, 2.4, 10, k(4, 0, None), rx=0, rz=0.46, d=0.8),
          S(Cube("chest", -4.5, -1.5, -3.3, 3, 1.2, 6.8, k(2, 0, None))), Cube("chest", -4.5, -1.4, 2.6, 9, 3.4, 1.2, k(6)),
          Cube("chest", -5.2, 8.2, -3.3, 10.4, 2.6, 6.6, silk(C("28324e"), D, G, None, 2)), Cube("chest", -5.3, 8.9, -3.45, 10.6, 0.7, 6.9, solid(W))]
    c += ring("chest", -4.6, -3.1, 4.6, 3.1, 1.2, 4.6, 7, [k(3), k(5)], 0.05, 2, 2, "B")
    # 어깨는 드러나고, 위팔 띠에서 넓게 벌어지는 긴 소매
    c += [Cube("rarm", -3.7, 0.6, -2.7, 5.4, 1.4, 5.4, solid(W)), Cube("rarm", -3.9, 1.4, -2.9, 5.8, 3, 5.8, plain(11)), Cube("rarm", -4.3, 4.2, -3.3, 6.6, 2.8, 6.6, plain(12)),
          Cube("rarm", -4.8, 6.8, -3.9, 7.4, 3.2, 7.8, k(13))]
    c += ring("rarm", -4.6, -3.7, 2.4, 3.7, 8.8, 7, 5.6, [k(14, 1), k(16, 1)], 0.12, 1, 1, "FBRL") + [side("rarm", -3.4, 9.4, 1.6, 4.4, 7, k(17, 1), rz=0.1)]
    # 흰 매듭 띠 · 비대칭 긴 치마
    c += [Cube("belt", 1.4, 8.8, -4.6, 2.6, 2.4, 1.2, solid(W)), hang("belt", 2, 10.6, -4.2, 1.6, 7, wh, rx=-0.08, rz=0.1), hang("belt", 3.6, 10.6, -4.0, 1.6, 5.4, wh, rx=-0.08, rz=-0.16),
          hang("belt", -2.4, 10.2, -3.4, 5.4, 11.4, k(2, 2), rx=-0.12, rz=0.08), hang("belt", 2.8, 10.2, -3.3, 4.6, 7.4, k(7, 2), rx=-0.14, rz=-0.1),
          hang("belt", 0, 10.2, 3.3, 10.4, 11.6, k(5, 2), rx=0.12), side("belt", -4.8, 10.2, 0, 6.6, 11, k(9, 2), rz=0.16), side("belt", 4.8, 10.2, 0, 6.6, 8.6, k(12, 2), rz=-0.16)]
    c += [Cube("rgreave", -2.9, 6, -2.9, 5.8, 4.6, 5.8, k(15))]
    c += toe(cloth(C("222a44"), C("141a2c"), 1, 2)) + [Cube("rboot", -2.6, 10.0, -5.15, 5.2, 0.8, 0.8, solid(W)), Cube("rboot", -3.1, 8.6, -3.1, 6.2, 0.8, 6.2, solid(C("8fa4d0"))), Cube("rboot", -3.15, 11.9, -5.1, 6.3, 1, 8.3, solid(C("c4ccdc")))]
    return c

# ---- 대지거북
def set_earth_turtle():
    B, H, D = C("6c7a34"), C("93a04c"), C("414c1e"); T, TL, TD = C("c2a468"), C("e2cc92"), C("8a6c3c"); LG = C("a8e06a")
    hx = hexes(B, H, D, T, 1); hx2 = hexes(B, H, D, None, 2); pl = plate(B, H, D, 3, T); belly = plate(T, TL, TD, 4); cl = cloth(C("4c4a2c"), C("34321e"), 1)
    c = [skull(hx2), torso(cl), arm(cl), hips(cl), leg(cl), boot(plate(C("5c6a2c"), H, D, 5))]
    # 둥근 등딱지 투구
    c += [Cube("helm", -5.4, -9.6, -5.4, 10.8, 2.6, 10.8, hexes(B, H, D, None, 3)), Cube("helm", -4.2, -11, -4.2, 8.4, 1.6, 8.4, hexes(B, H, D, None, 4)), Cube("helm", -2.6, -11.9, -2.6, 5.2, 1.2, 5.2, hexes(H, C("aab862"), D, None, 5)),
          Cube("helm", -5.9, -7.1, -5.9, 11.8, 1.5, 11.8, plate(T, TL, TD, 6)), Cube("helm", -1.6, -8.8, -6.5, 3.2, 3.6, 1, plate(T, TL, TD, 7)), Cube("helm", -0.7, -8, -7, 1.4, 1.6, 0.8, gem(LG)),
          S(Cube("helm", -5.8, -5.8, -5.7, 2.4, 5.8, 1.4, pl)), S(Cube("helm", -6.1, -5.8, -4.4, 1.2, 5, 8.6, hexes(B, H, D, T, 8))), Cube("helm", -5, -5.8, 4.8, 10, 5.4, 1.4, hexes(B, H, D, T, 9))]
    # 가슴 등딱지 + 연두 심장 + 배딱지, 등에는 큰 껍데기
    c += [Cube("chest", -4.8, -0.6, -4.2, 9.6, 6.6, 1.6, hexes(B, H, D, T, 10, 5, 3)), Cube("chest", -3.2, 0.8, -4.9, 6.4, 4.2, 1.1, pl), Cube("chest", -1.6, 1.4, -5.4, 3.2, 3, 0.9, plate(T, TL, TD)), Cube("chest", -0.9, 2, -5.8, 1.8, 1.8, 0.8, gem(LG)),
          Cube("chest", -4.0, 5.8, -3.9, 8, 2, 1.2, belly), Cube("chest", -3.7, 7.8, -3.8, 7.4, 2, 1.1, belly), S(Cube("chest", -5.1, 5.6, -3.4, 1.4, 4.4, 6.8, pl)),
          Cube("chest", -5.4, -1, 2.8, 10.8, 11.4, 1.6, hexes(B, H, D, T, 12, 5, 4)), Cube("chest", -4.2, 0.2, 4.2, 8.4, 9, 1.5, hexes(B, H, D, T, 13, 5, 4)), Cube("chest", -2.8, 1.6, 5.5, 5.6, 6, 1.1, hexes(H, C("aab862"), D, T, 14, 4, 3)),
          S(Cube("chest", -4.6, -1.7, -3.4, 2.8, 1.4, 6.6, plate(T, TL, TD, 15)))]
    # 어깨 겹판
    c += [Cube("rarm", -5.2, -4.6, -3.9, 6.8, 2.6, 7.8, hexes(B, H, D, T, 16, 4, 3)), Cube("rarm", -4.4, -5.5, -3, 5, 1.2, 6, hexes(H, C("aab862"), D, None, 17, 4, 3)),
          Cube("rarm", -5.0, -1.8, -3.6, 5.6, 2.4, 7.2, pl, 0, pivot=(0, -1.8, 0), rot=(0, 0, 0.12)), Cube("rarm", -4.7, 0.6, -3.4, 5, 2.4, 6.8, pl, 0, pivot=(0, 0.6, 0), rot=(0, 0, 0.12)),
          Cube("rarm", -4.3, 5, -3.3, 6.6, 3.8, 6.6, hexes(B, H, D, T, 18, 5, 4)), Cube("rarm", -4.8, 5.8, -2, 1, 2.2, 4, belly)]
    # 허리 · 옆구리 판 · 무릎 껍데기
    c += [Cube("belt", -5, 9.8, -3.2, 10, 1.8, 6.4, leather(C("6e4c28"), 2, T)), Cube("belt", -1.6, 9.2, -4.2, 3.2, 3, 1.2, plate(T, TL, TD)), Cube("belt", -0.8, 9.9, -4.6, 1.6, 1.6, 0.8, gem(LG)),
          hang("belt", 0, 11.4, -3.3, 4, 5, pl, rx=-0.1, d=1), hang("belt", 0, 11.4, 3.3, 8, 5, hexes(B, H, D, T, 19, 4, 3), rx=0.14, d=1)]
    c += [hang("rgreave", -1, -1, -2.9, 3.8, 3.2, pl, rx=-0.24, d=1), hang("rgreave", -1, 1.4, -2.8, 3.8, 3.2, pl, rx=-0.18, d=1), side("rgreave", -2.8, -1, 0, 5.6, 3.2, pl, rz=0.3, d=1), side("rgreave", -2.8, 1.4, 0, 5.6, 3.4, pl, rz=0.22, d=1),
          Cube("rgreave", -2.5, 4.2, -3.8, 5, 3.6, 1.4, hexes(B, H, D, T, 20, 4, 3)), Cube("rgreave", -1.3, 5, -4.5, 2.6, 2, 1, plate(H, C("b4c26c"), B)), Cube("rgreave", -2.8, 7.6, -2.9, 5.6, 1.6, 5.8, pl)]
    c += toe(plate(B, H, D, 21), leather(C("a8865a"), 3)) + [Cube("rboot", -3.2, 6.6, -3.2, 6.4, 1.4, 6.4, plate(T, TL, TD, 22)), Cube("rboot", -2, 9.0, -5.3, 4, 1.4, 2, plate(T, TL, TD, 23))]
    return c

# ---- 쇠바늘 흰털 (흰 늑대 털 + 어두운 속옷, 붉은·청록 구슬, 상아 엄니)
def set_bristle_white_fur():
    W, G = [C("e4dedc"), C("d2cac8"), C("f2eeec")], C("9c9296"); K, KH, KL = C("453a4a"), C("6a5e74"), C("2a232f")
    f = lambda s, jag=2: fur(W, s, jag, G); und = cloth(K, KL, 1); pl = plate(C("6a6280"), C("a29ab8"), C("443e54"), 2); RB, TB = gem(C("b0282c")), gem(C("23888a"))
    def beads(gr, x, y, z, n=3): return [Cube(gr, x, y + q * 1.1, z, 0.9, 0.9, 0.9, (RB, TB, RB)[q % 3]) for q in range(n)]
    c = [skull(fur(W, 1, 0, None), 1.0, (1, 6), (2, 7)), torso(und), arm(und), hips(und), leg(und), boot(plate(K, KH, KL, 3))]
    # 두건: 귀 · 얼굴 둘레 털 · 뒤로 흘러내린 털
    c += [Cube("helm", -5.4, -9.7, -5.7, 10.8, 3, 3, f(2)), S(Cube("helm", -5.7, -7.4, -5.8, 2.2, 8, 2.4, f(3))), Cube("helm", -4.2, -0.6, -5.4, 8.4, 1.4, 1.4, f(4, 1)),
          S(Cube("helm", -1.5, -4, -0.8, 3, 4, 1.6, f(5, 0), 0, pivot=(-3.8, -9, -1.4), rot=(0, 0, -0.35), local=True)), S(Cube("helm", -0.8, -2.8, -1.1, 1.6, 2.8, 0.8, solid(KL), 0, pivot=(-3.8, -9, -1.4), rot=(0, 0, -0.35), local=True)),
          Cube("helm", -4.4, -10.4, -3, 8.8, 1.6, 7.6, f(6, 0))]
    for r in range(3): c += fringe("helm", -5 - r * .1, -2, 5 + r * .1, 5 + r * .3, -8.6 + r * 2.8, 4.4, lambda s: f(s + 7), 0.3, "BRL", 1.2, r * 4)
    # 털 어깨 망토 · 가슴 털 · 구슬
    c += [S(hang("chest", -2.6, -1, -3.5, 4.6, 7.4, f(20, 3), rx=-0.12, rz=-0.38, d=1.4)), hang("chest", 0, 1.4, -3.9, 4.6, 7.6, f(21, 3), rx=-0.1, d=1.2),
          hang("chest", 0, -1, 3.5, 9.6, 5.4, f(22), rx=0.24, d=1.4), hang("chest", 0, 3, 3.3, 8.4, 5.4, f(23, 3), rx=0.14, d=1.1), S(Cube("chest", -4.7, -1.7, -3.4, 3, 1.5, 6.8, f(24, 0)))]
    c += [S(q) for q in beads("chest", -4.3, 3.4, -3.7)] + fringe("chest", -4.6, -3.2, 4.6, 3.2, 7.6, 2.6, lambda s: f(s + 25), 0.12, "FBRL", 1)
    for r in range(3): c += fringe("rarm", -4.2 + r * .1, -3.1, 1.2, 3.1, -3.6 + r * 1.9, 4.2, lambda s: f(s + 30, 3), 0.55 - r * .13, "FBR", 1.3, r * 4)
    c += [Cube("rarm", -4.4, -4.2, -3.3, 5.8, 1.6, 6.6, f(43, 0))]
    c += fringe("rarm", -4.1, -3.1, 2.1, 3.1, 3.4, 4, lambda s: f(s + 45), 0.24, "FBRL", 1.1) + fringe("rarm", -4.1, -3.1, 2.1, 3.1, 7, 3, lambda s: f(s + 50), 0.2, "FBRL", 1.1) + [Cube("rarm", -4.2, 6.4, -3.2, 6.4, 1, 6.4, leather(KL))] + beads("rarm", -4.9, 5.4, -3.9, 2)
    # 허리띠: 상아 엄니 + 검은 발톱
    c += [Cube("belt", -5, 9.4, -3.2, 10, 1.7, 6.4, leather(K, 2)), Cube("belt", -1.2, 9, -4.4, 2.4, 2.4, 1.4, bone(1)), Cube("belt", -0.8, 11, -4.5, 1.6, 2.6, 1.1, bone(2), 0, pivot=(0, 11, -4), rot=(0, 0, -0.18))]
    c += [S(Cube("belt", -2.9, 9.6, -4.0, 1.1, 3.4, 1, plate(KH, C("8a7e96"), K, 5)))] + [S(q) for q in beads("belt", -4.4, 9.6, -3.9, 3)]
    c += [S(hang("belt", -3, 10.8, -3.3, 4, 6.4, f(60, 3), rx=-0.18, rz=0.1, d=1.1)), hang("belt", 0, 10.8, 3.4, 9, 7, f(61, 3), rx=0.18, d=1.2)]
    c += [side("rgreave", -2.6, -1, 0, 5.6, 6, f(62, 3), rz=0.26, d=1.2)]
    for r in range(2): c += fringe("rgreave", -2.7, -2.7, 2.3, 2.7, 4.2 + r * 2.5, 3.8, lambda s: f(s + 65), 0.22, "FBR", 1.1, r * 5)
    c += toe(pl, plate(KL, K, KL)) + fringe("rboot", -3, -3, 2.8, 3, 6.4, 3.2, lambda s: f(s + 75), 0.16, "FBRL", 1) + beads("rboot", -3.8, 8.6, -2.6, 2) + [side("rboot", -3.2, 8.4, 1.4, 3.6, 3.2, f(80), rz=0.18, d=1)]
    return c

# ---- 육오 털가죽 (호랑이 가죽 + 발톱 + 가죽 끈, 꼬리)
def set_luwu_pelt():
    O, K, L, CR = C("d88a28"), C("2e2623"), C("eab055"), C("f0d09a"); BR = C("5e3a26")
    t = lambda s, jag=0, tip=None: tiger(O, K, L, s, 5.6, 1.9, jag, tip); f = lambda s, jag=2: fur([C("e8b468"), C("f0c886"), C("d89c48")], s, jag, C("f6dfb4"))
    lea = leather(BR, 1, C("8a6a50")); dark = cloth(C("35302f"), C("221e1e"), 2); bn = bone(1)
    c = [skull(t(1), 1.0, (1, 6), (2, 7)), torso(t(2)), arm(dark), hips(t(4)), leg(t(5)), boot(leather(BR, 2))]
    # 두건
    c += [Cube("helm", -4.4, -10.4, -4.4, 8.8, 1.8, 8.8, t(6)), Cube("helm", -5.3, -9.4, -5.8, 10.6, 2.4, 1.8, t(7)), hang("helm", 0, -7.2, -5.6, 10.4, 2.8, f(8), rx=-0.05, d=1), S(Cube("helm", -5.7, -7, -5.7, 1.9, 7.4, 2, f(9))),
          S(Cube("helm", -1.6, -3.8, -0.8, 3.2, 3.8, 1.6, t(10), 0, pivot=(-3.9, -9, -1), rot=(0, 0, -0.4), local=True)), S(Cube("helm", -0.9, -2.8, -1.1, 1.8, 2.8, 0.8, solid(C("e6cda6")), 0, pivot=(-3.9, -9, -1), rot=(0, 0, -0.4), local=True))]
    for r in range(3): c += fringe("helm", -5 - r * .1, -2.4, 5 + r * .1, 5 + r * .3, -7.8 + r * 2.7, 4.6, lambda s, r=r: t(s + 11, 3, CR), 0.3, "BRL", 1.2, r * 4)
    # 깃 털 · 어깨 · 비스듬한 끈 · 발톱 여밈
    c += [S(hang("chest", -2.9, -1.2, -3.5, 4.8, 5.4, f(20, 3), rx=-0.2, rz=-0.3, d=1.4)), hang("chest", 0, 0.2, -3.8, 4.4, 5, f(21, 3), rx=-0.14, d=1.1), hang("chest", 0, -1.2, 3.5, 10, 5, f(22, 3), rx=0.32, d=1.4), hang("chest", 0, 2.6, 3.4, 8.8, 7.4, t(23, 3, CR), rx=0.16, d=1.2),
          S(Cube("chest", -4.8, -1.8, -3.5, 3, 1.5, 7, f(24, 0))), Cube("chest", -0.8, -6, -0.5, 1.7, 12, 0.9, lea, 0, pivot=(0, 4.8, -3.6), rot=(0, 0, 0.75), local=True), Cube("chest", -4.4, 1.4, -5, 2.6, 1.3, 1.6, leather(BR, 3))]
    c += claws("chest", [(-3.8, 2.4, -4.6), (-2.5, 2.4, -4.6)], bn, 2.8) + fringe("chest", -4.6, -3.2, 4.6, 3.2, 10, 3, lambda s: f(s + 25), 0.18, "FBRL", 0.9)
    for r in range(3): c += fringe("rarm", -4.2 + r * .1, -3.1, 1.3, 3.1, -3.4 + r * 2.0, 4.6, (lambda s: f(s + 30, 3)) if r == 0 else (lambda s: t(s + 31, 3, CR)), 0.58 - r * .13, "FBR", 1.3, r * 4)
    c += [Cube("rarm", -4.4, -4.2, -3.4, 5.9, 1.7, 6.8, f(43, 0)), Cube("rarm", -4.1, 6, -3.1, 6.2, 2.6, 6.2, lea), Cube("rarm", -4.3, 7, -3.3, 6.6, 0.8, 6.6, leather(C("40281b")))] + fringe("rarm", -4, -3.1, 2, 3.1, 3.8, 3.2, lambda s: f(s + 45), 0.28, "FBRL", 1.1)
    # 띠 · 발톱 · 치마 · 꼬리
    c += [Cube("belt", -5.1, 9.2, -3.3, 10.2, 2, 6.6, lea), Cube("belt", -2, 8.8, -4.1, 4, 2.6, 1, leather(C("6e4630"), 4))] + claws("belt", [(-1.1, 11, -4), (1.1, 11, -4)], bn, 3.4)
    c += [S(hang("belt", -3.2, 10.8, -3.2, 4, 7.6, t(50, 3, CR), rx=-0.2, rz=0.1, d=1)), hang("belt", 0, 10.8, 3.4, 8.8, 8.2, t(52, 3, CR), rx=0.2, d=1.1)]
    c += [Cube("belt", -1.4, 0, -1.4, 2.8, 6, 2.8, t(53), 0, pivot=(-3, 10, 3.4), rot=(0.75, 0, 0.2), local=True), Cube("belt", -1.7, 0, -1.7, 3.4, 5, 3.4, t(54), 0, pivot=(-4, 14, 7.4), rot=(0.3, 0, 0.12), local=True), Cube("belt", -1.5, 0, -1.5, 3, 4.6, 3, f(55, 3), 0, pivot=(-4.5, 18.6, 8.8), rot=(0.05, 0, 0.05), local=True)]
    c += [side("rgreave", -2.6, -1.2, 0, 5.8, 6.6, t(56, 3, CR), rz=0.26, d=1.1), Cube("rgreave", -2.8, 5.2, -2.8, 5.6, 0.9, 5.6, lea)]
    c += toe(f(60, 0), leather(C("4a2e20"), 5)) + fringe("rboot", -3, -3, 2.8, 3, 6.2, 3.6, lambda s: f(s + 61, 3), 0.22, "FBRL", 1.1) + [Cube("rboot", -3.2, 9.2, -3.2, 6.2, 0.9, 6.2, leather(C("40281b")))]
    return c

# ---- 하늘 깃털
def set_sky_feather():
    B, BL, BD = C("6c7694"), C("9aa4c0"), C("4a5270"); CRM, OC, TP = C("ead9b8"), C("d0943c"), C("4a2e1e"); SFT = C("b4bdd6")
    fb = [feather(BL, B, SFT, None, seed=1), feather(B, BD, SFT, None, seed=2), feather(B, BL, SFT, CRM, seed=3)]; fc = feather(B, CRM, C("fff4dc"), CRM, seed=4); fo = feather(C("e2ae5c"), OC, C("f0cc88"), None, seed=5); fot = feather(CRM, OC, C("f0cc88"), TP, seed=6)
    st = cloth(C("5c6480"), C("444b64"), 1); cord = leather(C("5a3a26"), 1); pl = plate(C("646e8c"), BL, BD, 2); cw = feather(CRM, C("f8ecd2"), C("fffaf0"), None, seed=7)
    c = [skull(scales(B, BD, BL, None, 0, 1, 4, 3), 1.0, (1, 6), (3, 7)), torso(st), hips(st), leg(st), boot(pl)]
    crest = [(-3.4, -8.6, -4.2, 1.85, .5, 0), (0, -9, -4.7, 1.9, 0, 1), (3.4, -8.6, -4.2, 1.85, -.5, 0), (-1.8, -9, -3.4, 1.98, .22, 0), (1.8, -9, -3.4, 1.98, -.22, 1),
             (-4, -8.4, -1, 1.95, .6, 3), (4, -8.4, -1, 1.95, -.6, 3), (-1.6, -9, -0.6, 2.2, .2, 5), (1.6, -9, -0.6, 2.2, -.2, 5), (0, -9, 0.8, 2.3, 0, 4),
             (-3.2, -8.4, 2.4, 1.85, .45, 5), (3.2, -8.4, 2.4, 1.85, -.45, 5), (0, -8.8, 3, 1.95, 0, 3), (-2.6, -6.4, 4.6, 1.2, .35, 5), (2.6, -6.4, 4.6, 1.2, -.35, 5), (0, -6.8, 4.8, 1.4, 0, 0), (-2, -4, 4.8, .7, .2, 0), (2, -4, 4.8, .7, -.2, 1)]
    ms = [fb[0], fb[1], fb[2], fc, fo, fot]
    c += [hang("helm", x, y, z, 3.2, 8.4, ms[m], rx=rx, rz=rz, d=0.8) for x, y, z, rx, rz, m in crest]
    for z, m, y, rx in ((-3.2, fb[0], -7, .7), (-1.2, fc, -5.6, .55), (1.4, fot, -6.4, .75), (3, fb[1], -4.4, .5)): c.append(S(side("helm", -5.1, y, z, 3.2, 6.6, m, rz=.25, rx=rx)))
    c += [S(Cube("helm", -5.6, -1, -0.5, 5.8, 2, 1, plate(CRM, C("fff4dc"), OC, 3), 0, pivot=(0, -5.4, -5.6), rot=(0, 0, 0.34), local=True)),
          Cube("helm", -0.9, -0.9, -0.5, 1.8, 1.8, 1, plate(CRM, C("fff4dc"), OC, 4), 0, pivot=(0, -5.2, -6), rot=(0, 0, 0.785), local=True), S(Cube("helm", -5.4, -5.4, -5.3, 1.4, 5.4, 1.4, plate(OC, C("eebc6c"), C("9a6824"), 5)))]
    # V 깃 · 가운데로 긴 가슴 깃 · 옆구리 끈
    for y in (4.4, 6.8, 9.2): c.append(Cube("chest", -5.2, y, -3.2, 10.4, 0.8, 6.4, cord))
    for r, (y, h, w) in enumerate(((7.4, 8.4, 3.4), (4.8, 6.6, 3.2), (2.2, 5.6, 3.2))):
        c += [hang("chest", 0, y + 0.8, -3.9 - r * .1, w, h, fb[r % 2], rx=-0.08), S(hang("chest", -2.4, y - 0.4, -3.6 - r * .1, w, h - 1.6, fb[(r + 1) % 3], rx=-0.1, rz=0.16))]
    c += ring("chest", -4.2, -3.1, 4.2, 3.1, 8.6, 3.2, 5.4, [fc, fot], 0.18, 3, 2, "FBRL", 0.2)
    for r, y in enumerate((6.4, 3.4, 0.4)): c += ring("chest", -4.2, -3.1, 4.2, 3.3 + r * .15, y, 3.6, 6, [fb[r % 3], fb[(r + 1) % 3], fc][:3 if r else 2], 0.14, 3, 1, "B", 0.14, 1)
    for q, m in ((0, fo), (1, cw)): c.append(S(hang("chest", -3.9 + q * .9, -1.0, -3.9 - q * .4, 2.8 - q * .4, 7.2, m, rx=-0.12, rz=-0.52, d=0.8)))
    c += [S(Cube("chest", -4.8, -1.7, -3.6, 2.6, 1.2, 7.2, plate(OC, C("eebc6c"), C("9a6824"), 6)))]
    # 어깨 깃 (팔은 맨살)
    c += [Cube("rarm", -4, -3.6, -2.9, 5.2, 1.6, 5.8, pl)]
    for r, (y, m, tl, h) in enumerate(((2.6, [fc, fot], .22, 5.4), (0.6, [fo, fb[2]], .34, 5.2), (-1.4, [fb[0], fc], .5, 5), (-3.2, [fb[0], fb[1]], .72, 4.6))): c += ring("rarm", -3.6, -2.9, 1, 2.9, y, 3, h, m, tl, 2, 3, "FBR", 0.25)
    # 골반·종아리 깃, 무릎 마름모, 신발 날개
    c += [Cube("belt", -4.9, 9.6, -3, 9.8, 1, 6, cord), Cube("belt", -1, 9.3, -3.6, 2, 1.6, 0.9, leather(C("6e4830")))] + ring("belt", -3.8, -3, 3.8, 3, 10.4, 3.2, 5, [fb[2], fb[1]], 0.16, 3, 1, "B", 0.15)
    for r, (y, m) in enumerate(((3.4, [fc, fot]), (1, [fb[1], fc]), (-1.2, [fb[0], fb[2]]))): c += [side("rgreave", -2.7, y, -1.4, 3, 5.2, m[0], rz=0.26), side("rgreave", -2.7, y + .5, 1.4, 3, 5.2, m[1], rz=0.26), hang("rgreave", -1.4, y, -2.7, 2.8, 5, m[1], rx=-0.18, rz=0.2), hang("rgreave", -1, y, 2.7, 3, 5, m[0], rx=0.18, rz=0.1)]
    c += [side("rgreave", -2.7, 6, -0.6, 3.2, 4.6, fb[2], rz=0.2), hang("rgreave", -1.2, 6.4, -2.7, 3, 4.4, fb[0], rx=-0.14, rz=0.1), hang("rgreave", 0, 6.2, 2.7, 3.2, 4.6, fot, rx=0.16)] + diamond("rgreave", 0, 5.6, -3.4, 1.4, plate(OC, C("eebc6c"), C("9a6824"), 7))
    c += toe(pl, plate(C("3c3a40"), C("545056"), C("2a282c"))) + list((hang("rboot", -1.9, 6.4, -3.3, 2, 4.4, cw, rx=-0.06, rz=-0.45), hang("rboot", 1.9, 6.4, -3.3, 2, 4.4, cw, rx=-0.06, rz=0.45), side("rboot", -3.2, 7, 0.4, 3.4, 4.4, fot, rz=0.2, rx=0.4), side("rboot", 3.0, 7, 0.4, 3.4, 4.4, fot, rz=-0.2, rx=0.4)))
    return c

# ---- 라이주 가죽
def set_raiju_hide():
    Y, YL, V, BR = C("dfa339"), C("f2c25e"), C("3d3474"), C("6a4228"); CRM = [C("f2dfb8"), C("e4cc9c"), C("faecd0")]
    z = lambda s, at=0.35, n=1, bw=0.95: zig(Y, YL, V, s, at, n, bw, C("8a5a24")); y = zig(Y, YL, Y, 9); f = lambda s, jag=1: fur(CRM, s, jag); lea = leather(BR, 1); und = cloth(C("4a3a32"), C("33282a"), 2)
    c = [skull(z(1, 0.5), 1.0, (1, 6), (2, 7)), torso(y), arm(und), hips(y), leg(z(2, 0.4), 11, 0.75), boot(plate(Y, YL, C("a87424"), 3))]
    # 귀 두건: 털 챙 · 갈색 끈 X · 뒤쪽 흰 털
    c += [Cube("helm", -4.4, -10.4, -4.4, 8.8, 1.8, 8.8, z(4, 0.3, 2)), Cube("helm", -5.5, -7.6, -6, 11, 1.9, 1.8, f(5)), S(Cube("helm", -5.5, -5.9, -5.7, 1.6, 6.4, 1.5, plate(YL, C("fbdc92"), Y, 6))),
          S(Cube("helm", -1.7, -4.4, -0.9, 3.4, 4.4, 1.8, y, 0, pivot=(-3.9, -9, -0.6), rot=(0, 0, -0.3), local=True)), S(Cube("helm", -0.9, -3.2, -1.2, 1.8, 3.2, 0.8, solid(C("8a5426")), 0, pivot=(-3.9, -9, -0.6), rot=(0, 0, -0.3), local=True)), S(Cube("helm", -1.7, -5.4, -0.9, 1.4, 1.4, 1.8, y, 0, pivot=(-3.9, -9, -0.6), rot=(0, 0, -0.3), local=True)),
          Cube("helm", -5.4, -3.8, -3.6, 10.8, 1.4, 9, lea), S(Cube("helm", -5.9, -4.4, -2.6, 0.9, 2.6, 2.6, leather(C("7a4e30"), 2))),
          S(Cube("helm", -6.2, -4.2, -1.7, 0.6, 2.4, 0.7, solid(YL), 0)), S(Cube("helm", -6.25, -3.35, -2.4, 0.6, 0.7, 2.2, solid(YL), 0))]
    for q, (yy, rx) in enumerate(((-6.6, .9), (-5, .7), (-3.4, .5))): c.append(S(hang("helm", -3.4, yy, 4.8, 3, 5.4, feather(CRM[0], CRM[2], None, None, seed=q), rx=rx, rz=0.35, d=0.9)))
    # 웃옷: 털 깃 · 보라 번개 구슬 · 가죽 단추 · 번개무늬 앞섶
    c += [Cube("chest", -4.9, -0.2, -3.5, 4.7, 11, 1.1, z(10, 0.4)), Cube("chest", 0.2, -0.2, -3.5, 4.7, 11, 1.1, z(11, 0.62)), Cube("chest", -4.9, -0.2, 2.5, 9.8, 11, 1.1, z(12, 0.3, 2, 1.0)), S(Cube("chest", -5.4, 0.6, -2.6, 1.1, 10.2, 5.2, y)),
          Cube("chest", -0.35, 2, -3.75, 0.7, 8.6, 0.6, solid(BR)), Cube("chest", -1.7, 5.4, -4.1, 3.4, 1.1, 0.9, leather(C("7a4e30"), 3)), Cube("chest", -1.7, 8, -4.1, 3.4, 1.1, 0.9, leather(C("7a4e30"), 4)),
          Cube("chest", -2.8, 2, -4.2, 5.6, 1.4, 0.9, lea), Cube("chest", -2, 0.8, -4.9, 4, 4, 1.3, plate(C("8a5a38"), C("b07c50"), BR, 5)), Cube("chest", -1.5, 1.3, -5.3, 3, 3, 0.9, art([".w.", "ww.", "w.."], {"w": C("ffffff")}, gem(C("8a48d8"))))]
    c += [S(hang("chest", -3, -1.4, -3.7, 3.8, 4.6, f(20, 2), rx=-0.2, rz=-0.45, d=1.4)), hang("chest", 0, -1.4, 3.6, 10, 3.8, f(21, 2), rx=0.28, d=1.4), S(Cube("chest", -4.9, -2, -3.6, 3, 1.6, 7.2, f(22, 0)))] + fringe("chest", -5, -3.3, 5, 3.3, 10.4, 2.4, lambda s: f(s + 23), 0.16, "FBRL", 1.2)
    c += [Cube("rarm", -4.6, -3.6, -3.3, 6.2, 3.4, 6.6, y), Cube("rarm", -4.3, -0.6, -3.2, 6.2, 5.8, 6.4, z(30, 0.5, 1, 1.0)), Cube("rarm", -4.8, -0.9, -3.5, 5.8, 0.9, 7, plate(YL, C("fbdc92"), Y, 7))] + fringe("rarm", -4.3, -3.2, 2, 3.2, 4.8, 2.6, lambda s: f(s + 31), 0.22, "FBRL", 1.3)
    # 바지 · 무릎받이 · 신발
    c += [Cube("belt", -4.9, 9.8, -2.9, 9.8, 1.6, 5.8, plate(C("c08430"), Y, C("8a5a20"), 8)), Cube("belt", -1.4, 9.6, -3.4, 2.8, 2, 0.9, lea)]
    c += [Cube("rgreave", -3, 4.6, -3, 6, 0.9, 6, lea), Cube("rgreave", -1.9, 3.6, -4, 3.8, 3, 1.5, plate(Y, YL, C("a87424"), 9))] + fringe("rgreave", -2.9, -2.9, 2.7, 2.9, 7.6, 2.2, lambda s: f(s + 35), 0.18, "FBRL", 1.1)
    c += toe(plate(Y, YL, C("a87424"), 10), plate(V, C("5a50a0"), C("261f4e"))) + [Cube("rboot", -3.2, 8.4, -3.3, 6.4, 1.1, 6.6, lea), Cube("rboot", -0.8, 8.2, -3.8, 1.6, 1.5, 0.8, solid(YL)), Cube("rboot", -3.3, 6.2, -3.3, 6.6, 1.7, 6.6, f(40))]
    return c

# ---- 네더라이트 위에 덧댄 진화 장비 (하위·중간 단계)
NB, NH, NL = C("4b4048"), C("6f6068"), C("2b2429"); PB, PH, PL = C("5c4468"), C("80638e"), C("382842")
def _nether(seed=0, purple=False): return plate(PB, PH, PL, seed) if purple else plate(NB, NH, NL, seed)
def set_heatproof_scale(mid=False):
    n = _nether(1, True); B, H, L = C("443d4c"), C("6a6174"), C("231e29"); GL, G2 = C("ff8a1e"), C("c8420e"); F = lambda s: fur([C("c8281e"), C("a81c18"), C("dc3c26")], s, 2, C("ffb06a"))
    bl = lambda k: [blade(B if q % 2 else sh(B, 1.15), H, L, GL if mid or q % 3 == 0 else None, G2, k * 7 + q) for q in range(9)]
    c = [torso(n), arm(n), Cube("chest", -4.9, 8.6, -3.3, 9.8, 2.6, 6.6, _nether(2, True)), Cube("rarm", -4.4, -3.8, -3.3, 6, 3, 6.6, _nether(3, True)), Cube("chest", -1.8, 0, -3.9, 3.6, 2.4, 1.2, plate(PH, C("a585b4"), PB, 4))]
    for r in range(4 if mid else 3): c += ring("chest", -4.4 + r * .5, -3.3 - .1 * (3 - r), 4.4 - r * .5, 3.4, 5.8 - r * 1.9 + (1.4 if mid else 0), 3.4, 4, bl(r), 0.15, 3 if r % 2 else 2, 1, "FB", 0.1, 1.6)
    for r in range(2): c += ring("rarm", -4.4, -3.3, 1.4, 3.3, -1 + (1 - r) * 1.8, 3.2, 3.2, bl(6 + r), 0.3, 2, 2, "FBR")
    if mid:
        c += [S(hang("chest", -3.2, -1.4, -3.7, 3.4, 5.4, F(1), rx=-0.2, rz=-0.3, d=1.4)), hang("chest", 0, -1.2, 3.6, 9.4, 4.4, F(3), rx=0.3, d=1.4), S(Cube("chest", -4.9, -1.9, -3.6, 3, 1.5, 7.2, fur([C("c8281e"), C("dc3c26")], 8, 0))), Cube("chest", -1, 3, -4.9, 2, 2, 0.9, gem(GL))]
        c += [hang("rarm", -1, -3.9, -3.3, 5, 3.6, F(5), rx=-0.4, d=1.2), hang("rarm", -1, -3.9, 3.3, 5, 3.6, F(6), rx=0.4, d=1.2)]
    return c
def set_blazing_heatproof_scale(): return set_heatproof_scale(True)
def set_flowing_frost(mid=False):
    n = _nether(1, True); N, D, G, W = C("2a2c4e"), C("191a32"), C("5470d0"), C("dcdcec"); ice = plate(C("a9d4f0"), C("e8f8ff"), C("6c9ccc"), 2)
    k = lambda s, rag=0, hem=W: silk(N, D, G, hem, s, rag)
    c = [skull(n, 1.0, (1, 6), (4, 7)), Cube("helm", -4.6, -9.8, -4.6, 9.2, 1.4, 9.2, _nether(2, True)), Cube("helm", -1, -5.4, -5.8, 2, 3.2, 1.2, _nether(3, True)), S(Cube("helm", -5.5, -3.6, -5.6, 3, 4, 1.5, _nether(4, True))),
         Cube("helm", -5.8, -8, -5.8, 11.6, 1.8, 11.6, k(2, 0, None)), Cube("helm", -5.9, -6.3, -5.9, 11.8, 0.6, 11.8, solid(W)), Cube("helm", -5.4, -9.8, -5.5, 10.8, 1.9, 11, k(5, 0, None)), hang("helm", 3, -9.8, -6, 2.4, 6.4, k(4, 0, None), rx=0, rz=0.9, d=0.9),
         Cube("helm", 4.9, -7.8, -3.4, 2, 2.8, 2.8, k(6)), side("helm", 6, -5.6, -2, 2.6, 8, k(7, 1), rz=-0.14, rx=0.05), side("helm", 5.8, -5.6, 0.4, 3, 10.6, k(8, 1), rz=-0.24, rx=0.12)]
    if mid:
        B, H, DD, T = C("6c7a34"), C("93a04c"), C("414c1e"), C("c2a468")
        c += [Cube("helm", -5.2, -11.2, -5.2, 10.4, 2, 10.4, hexes(B, H, DD, None, 3)), Cube("helm", -4, -12.4, -4, 8, 1.5, 8, hexes(B, H, DD, None, 4)), Cube("helm", -2.4, -13.2, -2.4, 4.8, 1.1, 4.8, hexes(H, C("aab862"), DD, None, 5)), Cube("helm", -5.6, -9.7, -5.6, 11.2, 0.9, 11.2, plate(T, C("e2cc92"), C("8a6c3c"), 6)), Cube("helm", -1, -9.4, -6.4, 2, 2, 0.9, gem(C("a8e06a")))]
    else:
        for x, h, rz in ((-3, 2.6, -.2), (-1, 3.6, -.06), (1.4, 3, .1), (3.4, 2.2, .24)): c.append(Cube("helm", -0.7, -h, -0.7, 1.4, h, 1.4, ice, 0, pivot=(x, -9.6, -3.6), rot=(0.1, 0, rz), local=True))
        c += [Cube("helm", -1, -8.6, -6.4, 2, 2, 0.9, gem(C("7cc8f8")))]
    return c
def set_earth_turtle_flowing_frost(): return set_flowing_frost(True)
def set_storm_feather(mid=False):
    n = _nether(1, True); B, BL, BD, CRM = C("6c7694"), C("a4b0d0"), C("4a5270"), C("ead9b8"); f1, f2, f3 = feather(BL, B, C("c4cce4"), None, seed=1), feather(B, CRM, C("fff4dc"), CRM, seed=2), feather(B, BD, C("b4bdd6"), None, seed=3)
    bolt = art(["..w", ".ww", "ww.", ".ww", ".w.", "ww.", "w.."], {"w": C("cfe6ff")}, None)
    c = [hips(n), leg(n, 11), Cube("belt", -4.9, 9.4, -2.9, 9.8, 2, 5.8, _nether(2, True)), Cube("belt", -1.5, 9, -3.7, 3, 2.8, 1, plate(C("c0c4d0"), C("f0f2f8"), C("80869a"), 3)), Cube("rgreave", -2.7, 4.4, -3.2, 5, 2.6, 1.2, _nether(4, True))]
    for r, y in enumerate((2.4, 0.4, -1.4)): c += [side("rgreave", -2.7, y, -1.3, 3, 5, (f2, f1, f3)[r], rz=0.28), side("rgreave", -2.7, y, 1.4, 3, 5, (f1, f3, f2)[r], rz=0.28), hang("rgreave", -1.4, y, -2.7, 2.6, 4.6, (f3, f2, f1)[r], rx=-0.18, rz=0.2), hang("rgreave", -0.8, y, 2.7, 3, 5, (f1, f3, f2)[r], rx=0.2)]
    c += [side("rgreave", -2.7, 6.2, 0.6, 3.2, 4.4, f2, rz=0.24), hang("rgreave", 0.2, 6.6, 2.7, 3, 4.2, f1, rx=0.2)]
    if mid:
        c += [Cube("rgreave", -0.6, -0.2, -2.95, 3, 7, 0.6, bolt), Cube("belt", -0.9, 9.6, -4.3, 1.8, 1.7, 0.9, gem(C("9a5cf0"))), Cube("rgreave", -0.8, 4.9, -3.8, 1.6, 1.6, 0.9, gem(C("9a5cf0"))), hang("rgreave", 1.6, 7, -2.8, 1, 3.6, solid(C("cfe6ff")), rz=0.4)]
    return c
def set_thunder_storm_feather(): return set_storm_feather(True)
def set_bristle_fur(mid=False):
    n = _nether(1); W = [C("e4dedc"), C("d2cac8"), C("f2eeec")]; f = lambda s: fur(W, s, 2, C("9c9296"))
    c = [boot(n), *toe(_nether(2), plate(NL, NB, NL)), Cube("rboot", -3.2, 9, -3.4, 6.4, 1, 6.6, leather(C("453a4a")))]
    if mid:
        t = lambda s: tiger(C("d88a28"), C("2e2623"), C("eab055"), s, 5, 1.8, 3, C("f0d09a"))
        c += fringe("rboot", -3, -3, 2.8, 3, 7.4, 4, lambda s: t(s + 1), 0.24, "FBRL", 1) + fringe("rboot", -3, -3, 2.8, 3, 5.6, 3, lambda s: f(s + 5), 0.24, "FBRL", 1.2) + claws("rboot", [(-1.6, 10.4, -5.2), (0, 10.4, -5.3), (1.6, 10.4, -5.2)], bone(1), 1.8, -0.5)
    else:
        c += fringe("rboot", -3, -3, 2.8, 3, 7.6, 3.6, lambda s: f(s + 1), 0.22, "FBRL", 1) + fringe("rboot", -3, -3, 2.8, 3, 5.8, 3, lambda s: f(s + 5), 0.24, "FBRL", 1.2) + [Cube("rboot", -3.7, 8.6, -2.6, 0.8, 1, 1, gem(C("b0282c"))), Cube("rboot", -3.7, 9.7, -2.6, 0.8, 1, 1, gem(C("23888a")))]
    return c
def set_luwu_bristle_fur(): return set_bristle_fur(True)

# ---- 기린 수호 갑주 / 기린 신장비 (divine: 네더라이트 바탕에 금)
def set_qilin(divine=False):
    G, GH, GL = C("e2b03e"), C("ffe08a"), C("a06e1c"); J, JH, JD = C("1f9a68"), C("5fd8a0"), C("0f5a3c"); IV = [C("f4ecdc"), C("e6dac4"), C("fffaf0")]
    if divine: body, bh, bl_ = C("463c44"), C("6a5c66"), C("282126")
    else: body, bh, bl_ = C("ece2d0"), C("fffaf0"), C("bcae94")
    gold = plate(G, GH, GL, 1); iv = plate(body, bh, bl_, 2, G); ivn = plate(body, bh, bl_, 3); gs = scales(G, GL, GH, None, 0, 4, 4, 3); jade = gem(C("2fc48a")); mane = lambda s, jag=2: fur(IV, s, jag, C("d8c8a8")); und = cloth(C("5a4632") if not divine else C("332b31"), C("3c2e20") if not divine else C("211b20"), 1)
    jc = cloth(J, JD, 2, 3, G, JH)
    cloud = lambda s: art(["ggggggg", "gwwwwwg", "gwg.gwg", "gwggwwg", "gwwwwgg", "ggggggg"], {"g": G, "w": C("fffaf0"), ".": C("e0d2ba")}, plate(body, bh, bl_, s, G))
    c = [skull(ivn, 1.0, (1, 6), (3, 7)), torso(gs), arm(und), hips(und), leg(und), boot(ivn)]
    # 투구: 이마 관 · 옥 · 뺨가리개 · 갈기
    c += [Cube("helm", -5.4, -7.2, -5.8, 10.8, 1.7, 1.4, gold), Cube("helm", -3.6, -8.8, -5.9, 7.2, 1.8, 1.2, gold), Cube("helm", -1.8, -10.4, -5.9, 3.6, 1.8, 1.2, gold), Cube("helm", -0.7, -12, -5.7, 1.4, 1.8, 1, gold), S(Cube("helm", -5.5, -5.6, -5.7, 2.2, 5.8, 1.4, plate(body, bh, bl_, 5, G))), Cube("helm", -0.7, -5.8, -6.1, 1.4, 2.2, 1, gold)]
    c += diamond("helm", 0, -7.9, -6.4, 1.1, jade) + [S(Cube("helm", -5.7, -6.6, -4.2, 1, 1.2, 9, gold)), S(hang("helm", -4.2, -8.6, -4.4, 2, 3.6, gold, rx=math.pi - .5, rz=.5, d=1))]
    for r in range(3): c += fringe("helm", -4.8 - r * .1, -1.4, 4.8 + r * .1, 5 + r * .4, -9 + r * 2.8, 5, lambda s: mane(s + 5, 3), 0.42 - r * .06, "BRL", 1.3, r * 4)
    # 가지 뿔 + 옥 술
    def horn(x, y, z, h, rx, rz, m=gold, w=1.2): return S(Cube("helm", -w / 2, -h, -w / 2, w, h, w, m, 0, pivot=(x, y, z), rot=(rx, 0, rz), local=True))
    c += [horn(-3.6, -8.6, -1.5, 5, -.1, -.55, gold, 1.6), horn(-6.1, -12.6, -1.1, 4.6, -.1, -1.15, gold, 1.4), horn(-6.0, -12.4, -1.1, 5, .1, .02, gold, 1.3), horn(-9.8, -14.2, -.9, 4, 0, -.1), horn(-8.2, -13.6, -.9, 2.6, .5, .1), horn(-6, -17, -1.4, 2.6, 0, .75, plate(GH, C("fff4c4"), G, 6), 1), horn(-6, -16.6, -1.4, 2.4, 0, -.6, plate(GH, C("fff4c4"), G, 7), 1), horn(-4.6, -10.4, -1.4, 2.6, -.5, .35, gold, 1)]
    c += [S(Cube("helm", -10.4, -14.2, -1.4, 1.1, 1.1, 1.1, gold)), S(Cube("helm", -10.3, -13.1, -1.3, 0.9, 3.6, 0.9, plate(J, JH, JD, 8)))]
    # 가슴: 금비늘 + 상아 앞섶 + 옥
    c += [S(Cube("chest", -5, -0.8, -3.7, 2.6, 7.4, 1.2, plate(body, bh, bl_, 9, G))), Cube("chest", -5.1, -1.2, 2.6, 10.2, 9.6, 1.2, art(["gggggggggg", "gwwwwwwwwg", "gw.gggg.wg", "gwg.ww.gwg", "gwgw..wgwg", "gwg.ww.gwg", "gw.gggg.wg", "gwwggggwwg", "ggggggggg"], {"g": G, "w": body, ".": GH}, iv)), S(Cube("chest", -4.9, -1.9, -3.6, 3, 1.3, 7.2, gold)), S(Cube("chest", -2.6, 0.4, -3.9, 1, 7, 0.8, plate(J, JH, JD, 10)))]
    c += [hang("chest", 0, 1.4, -4.1, 4.2, 3.4, blade(G, GH, GL), d=1), hang("chest", 0, 3.6, -3.9, 4, 3.4, blade(G, GH, GL), d=1), Cube("chest", -2.4, 0, -4.4, 4.8, 1, 1, gold)] + diamond("chest", 0, 1.4, -4.9, 1.2, jade, gold)
    # 구름 어깨 + 금 뿔
    c += [Cube("rarm", -5.6, -4.2, -3.9, 7.2, 6, 7.8, cloud(11)), Cube("rarm", -4.8, -5.4, -3, 5.6, 1.4, 6, gold), Cube("rarm", -6, 1.4, -4.2, 7.8, 1, 8.4, gold), hang("rarm", -4.4, -4.6, -2, 1.6, 3.2, gold, rx=math.pi, rz=.7, d=1.2), hang("rarm", -4.4, -4.6, 1.6, 1.6, 3.2, gold, rx=math.pi, rz=.7, d=1.2)]
    c += ring("rarm", -4.8, -3.4, 1.2, 3.4, 2.2, 3.4, 3, [jc], 0.14, 2, 2, "FBR") + [Cube("rarm", -4.3, 5, -3.3, 6.6, 4, 6.6, cloud(12)), Cube("rarm", -4.5, 4.6, -3.5, 7, 0.9, 7, gold), Cube("rarm", -4.5, 8.7, -3.5, 7, 0.9, 7, gold)]
    # 허리: 옥 버클 · 술 · 비늘 치마
    c += [Cube("belt", -5.2, 9, -3.4, 10.4, 2, 6.8, gold), Cube("belt", -1.9, 8.2, -4.2, 3.8, 3.6, 1.1, gold)] + diamond("belt", 0, 10, -4.7, 1.3, jade)
    c += [hang("belt", 0, 11, -3.7, 3.6, 8, plate(body, bh, bl_, 13, G), rx=-.1), Cube("belt", -0.8, 0, -0.5, 1.6, 6, 1, plate(J, JH, JD, 14), 0, pivot=(0, 11.6, -4.7), rot=(-.1, 0, 0), local=True), hang("belt", 0, 11, 3.5, 8.6, 9.6, scales(G, GL, GH, None, 0, 15), rx=.14, d=1), S(hang("belt", -3.4, 10.8, -3.4, 3, 9, jc, rx=-.08, rz=.06))]
    for r in range(3): c += [side("rgreave", -2.8 - r * .02, -1.4 + r * 2.2, 0, 6.4, 3.6, plate(G if r != 1 else body, GH if r != 1 else bh, GL if r != 1 else bl_, 16 + r, None if r != 1 else G), rz=.3 - r * .04, d=1), hang("rgreave", -1.6, -1.2 + r * 2.2, -2.8, 2.6, 3.4, blade(G, GH, GL), rx=-.2, d=.9)]
    c += [Cube("rgreave", -2.7, 5.4, -3.6, 5.2, 3, 1.4, cloud(19)), Cube("rgreave", -2.9, 8, -2.9, 5.6, 1, 5.8, gold)]
    c += toe(gold, plate(GL, G, C("704a10"))) + [Cube("rboot", -3.2, 6.6, -3.3, 6.2, 1.2, 6.6, gold), Cube("rboot", -2, 8.8, -4.6, 4, 1.6, 2.6, ivn), (Cube("rboot", -3.6, 8.2, -1.8, 0.8, 2.8, 3.6, cloud(20)))]
    return c
def set_qilin_divine(): return set_qilin(True)

# ---- 청룡 마법사
def set_azure_dragon():
    B, BH, BD = C("1f49b8"), C("3f74e4"), C("122a78"); SV, SH, SD = C("c4cce0"), C("f2f6ff"), C("8690b0"); T, TH, TD = C("1fb4c4"), C("6cf0ec"), C("0f6c88")
    rb = lambda s, rag=0: cloth(B, BD, s, 3, SV, SD, rag); sil = plate(SV, SH, SD, 1); ts = scales(T, TD, TH, None, 0, 2, 4, 3); fin = feather(T, TH, C("b4fff4"), None, seed=3); fb = feather(BH, T, TH, None, seed=4); gm = gem(C("4ff0f0"))
    curl = lambda s: art(["ssssssss", "s.ss.ss.", "s..s..s.", "sss.sss."], {"s": SV}, cloth(B, BD, s, 3))
    c = [skull(cloth(B, BD, 1), 1.1, (1, 6), (2, 7)), torso(cloth(B, BD, 2)), arm(cloth(B, BD, 3), -2, 8), hips(cloth(B, BD, 4)), leg(cloth(BD, C("0c1c54"), 5)), boot(plate(B, BH, BD, 6))]
    # 두건: 은 테 · 뿔 · 물빛 갈기 · 뾰족한 뒤
    c += [Cube("helm", -5.6, -10, -5.4, 11.2, 3, 11, cloth(B, BD, 7)), Cube("helm", -4, -11.2, -3.4, 8, 1.6, 8.6, cloth(BH, B, 8)), Cube("helm", -2.2, -10.6, 4, 4.4, 5, 2.8, cloth(B, BD, 9)), Cube("helm", -5.8, -8.2, -6.2, 11.6, 1.5, 1.4, sil), S(Cube("helm", -5.9, -6.8, -6.1, 1.8, 6.4, 1.4, sil)), S(Cube("helm", -4.6, -1, -6, 1.6, 2, 1.3, sil)), S(Cube("helm", -6, -7, -4.8, 1.2, 7.4, 10, art(["bbbbbbbbbb", "bbsssbbbbb", "bsbbbsbbbb", "bsbssbbsss", "bsbbbbsbbs", "bbssssbbsb", "bbbbbbbbbb"], {"s": SV}, cloth(B, BD, 10)))), Cube("helm", -5.8, -5.8, 5, 11.6, 6.6, 1.3, rb(11))] + diamond("helm", 0, -8, -6.7, 1.4, gm, sil)
    def horn(x, y, z, h, rx, rz, w): return S(Cube("helm", -w / 2, -h, -w / 2, w, h, w, sil, 0, pivot=(x, y, z), rot=(rx, 0, rz), local=True))
    c += [horn(-2.6, -10.6, -3, 3.6, -.5, -.5, 1.7), horn(-4.2, -13.6, -1.3, 3.4, -.9, -.2, 1.4), horn(-4.7, -15.6, 1.2, 2.6, -.2, .1, 1.1)]
    for q, (y, z, rx) in enumerate(((-11, 0, 2.3), (-10.8, 2.6, 2.0), (-9.6, 5, 1.7), (-7.4, 6.4, 1.3), (-5, 6.4, 1))): c += [hang("helm", 0, y, z, 3.2, 6.4, fin, rx=rx), S(hang("helm", -2.2, y + .6, z - .6, 2.8, 5, fb, rx=rx - .1, rz=.4))]
    # 어깨 망토 · 앞 비늘 · 등 용무늬
    c += [S(hang("chest", -2.9, -1.2, -3.9, 4.6, 5.6, rb(12), rx=-.12, rz=-.18, d=1)), S(Cube("chest", -5.2, -2, -3.8, 4, 1.4, 7.6, cloth(BH, B, 13))), Cube("chest", -1.9, 0, -3.8, 3.8, 11, 1, ts), S(Cube("chest", -2.8, 0, -4.1, 1, 11.4, 1, sil)), hang("chest", 0, -1.4, 3.8, 10.6, 5, rb(14), rx=.16, d=1),
          Cube("chest", -4.4, 2.6, 3.0, 8.8, 8, 1, art(["..sss....", ".ss.sss..", ".s.c.sss.", ".sss..ss.", "....sss..", "..sss....", ".ss...s..", "..sssss.."], {"s": SH, "c": C("4ff0f0")}, cloth(B, BD, 15)))] + diamond("chest", 0, 0.6, -4.8, 1.1, gm, sil)
    c += [Cube("rarm", -4.9, -3.6, -3.6, 6.6, 3.2, 7.2, cloth(BH, B, 16, 3, SV)), Cube("rarm", -5.2, -0.6, -3.8, 5.6, 1, 7.6, sil), Cube("rarm", -4.2, 3.6, -3.4, 6.4, 3, 6.8, cloth(B, BD, 17)), Cube("rarm", -4.8, 6.4, -4.2, 7.4, 3, 8.4, cloth(B, BD, 18)), Cube("rarm", -5, 8.8, -4.4, 7.8, 1, 8.8, sil), Cube("rarm", -5.1, 6.6, -3.6, 0.7, 2.4, 7.2, curl(19)), hang("rarm", -1.2, 9.4, 3, 6.6, 4.6, rb(20), rx=.2, d=1), side("rarm", -4.4, 9.4, 1, 5.6, 4.2, rb(21), rz=.12, d=1), side("rarm", 2.2, 9.4, 1.4, 4.4, 3.2, cloth(T, TD, 22, 3, SV), rz=0, d=.8)] + ring("rarm", -4.6, -3.3, 1, 3.3, 0.2, 3, 3.6, [feather(T, TH, None, None, seed=5)], .2, 2, 2, "BR")
    # 띠 · 넓은 옷자락 · 물빛 비늘 깃
    c += [Cube("belt", -5.2, 9.2, -3.6, 10.4, 1.8, 7.2, sil)] + diamond("belt", 0, 10, -4.4, 1.3, gm, sil)
    c += [hang("belt", 0, 10.8, -4, 3.8, 9, plate(B, BH, BD, 23, SV), rx=-.14, d=1), Cube("belt", -0.9, 0, -0.5, 1.8, 7, 0.9, ts, 0, pivot=(0, 11, -4.6), rot=(-.14, 0, 0), local=True), hang("belt", 0, 10.8, 3.6, 9.6, 11.6, art(["sbbbbbbbbs", "sbbbccbbbs", "sbbccbbbbs", "sbbbcccbbs", "sbbbbccbbs", "sbbbccbbbs", "sbbccbbbbs", "sbbbbcbbbs", "sbsbbbbsbs", "sssbbbbsss", "s.ssbbss.s", "ssssssssss"], {"s": SV, "c": C("4ff0f0")}, cloth(B, BD, 24)), rx=.16, d=1),
          S(hang("belt", -4, 10.8, -3.2, 3.6, 11.4, rb(25), rx=-.18, rz=.1, d=1)), side("belt", -5, 10.8, 0, 7, 11.6, rb(26), rz=.24, d=1), side("belt", 5, 10.8, 0, 7, 11.6, rb(26), rz=-.24, d=1)]
    for y, h in ((14, 5), (12.2, 4.6), (10.6, 4.2)): c += [S(hang("belt", -2.9, y, -4.0 - (y - 10) * .16, 2.4, h, feather(T, TH, C("b4fff4"), None, seed=int(y)), rx=-.2, rz=.12)), S(side("belt", -5.2 - (y - 10.6) * .24, y, -1.4, 3, h, feather(T, TH, C("b4fff4"), None, seed=int(y) + 1), rz=.3)), S(side("belt", -5.2 - (y - 10.6) * .24, y, 1.6, 3, h, feather(BH, T, TH, None, seed=int(y) + 2), rz=.3))]
    c += toe(plate(B, BH, BD, 27), sil) + [Cube("rboot", -2.2, 9.2, -5.2, 4.4, 1, 2.6, sil), Cube("rboot", -3.2, 7, -3.2, 6.2, 1, 6.4, sil)]
    return c

# ---- 현무 중갑전사
def set_black_tortoise():
    K, KH, KL = C("3a3438"), C("5c5458"), C("1e1a1e"); BZ, BH, BD = C("a07a44"), C("d0a868"), C("62451f"); TE, TH = C("1fa87c"), C("4ff0b4")
    pl = lambda s=0: plate(K, KH, KL, s, BZ); hx = lambda s, cw=5, ch=3: hexes(K, KH, C("1f7a5c"), BZ, s, cw, ch); bz = plate(BZ, BH, BD, 1); g = gem(TH); und = cloth(C("332c30"), C("1e191c"), 1); sn = scales(C("5e4a30"), C("35281a"), C("8a6c3c"), TE, .15, 3, 3, 2)
    c = [skull(plate(K, KH, KL, 2), 1.0, (1, 6), (4, 4)), torso(und), arm(plate(K, KH, KL, 3)), hips(und), leg(plate(KL, K, KL, 4)), boot(plate(K, KH, KL, 5))]
    # 통투구: 눈 틈 빛 · 청동 테 · 머리 위 뱀
    c += [Cube("helm", -5.5, -9.8, -5.5, 11, 3.6, 11, hx(6, 5, 4)), Cube("helm", -5.7, -6.4, -6, 11.4, 1.3, 1.6, bz), Cube("helm", -0.9, -10.4, -6.2, 1.8, 10.6, 1.4, bz), S(Cube("helm", -4.2, -4.4, -5.35, 3.2, 1.1, 0.6, solid(TH))), S(Cube("helm", -5.7, -3.4, -5.9, 4.6, 4.2, 1.5, pl(7))), S(Cube("helm", -6, -9, -3.5, 1.1, 8.6, 8, pl(8))), Cube("helm", -5.2, -8, 4.9, 10.4, 8, 1.4, pl(9)), Cube("helm", -4, -11, -4, 8, 1.4, 8, hexes(K, KH, C("1f7a5c"), None, 10, 4, 3))]
    def seg(x, y, z, w, h, d, rx=0, ry=0, rz=0): return Cube("helm", -w / 2, -h / 2, -d / 2, w, h, d, sn, 0, pivot=(x, y, z), rot=(rx, ry, rz), local=True)
    c += [seg(2, -10.6, 4.8, 2, 6, 2, .3), seg(1.6, -12.4, 1.8, 2, 2, 6, -.1, .2), seg(-1.4, -12.4, -.6, 5, 2, 2, 0, -.3), seg(-2.4, -13.6, -2.4, 2, 4, 2, .5), seg(-1.4, -16, -1.4, 2, 3.6, 2, -.4, 0, .3), seg(-.4, -17.6, -3, 2, 2, 4), Cube("helm", -1.9, -19, -7.2, 3, 2.2, 3.6, sn), (Cube("helm", -2.15, -18.5, -6.2, 0.6, 0.9, 0.9, solid(TH))), Cube("helm", 0.75, -18.5, -6.2, 0.6, 0.9, 0.9, solid(TH)), Cube("helm", -0.8, -17.1, -8.6, 0.8, 0.5, 1.8, solid(C("c83a4a")))]
    # 육각 가슴·등딱지
    c += [Cube("chest", -5, -0.8, -4.2, 10, 8.4, 1.6, hx(11, 6, 4)), Cube("chest", -3, 1, -5, 6, 5, 1.1, hexes(K, KH, C("1f9a70"), BZ, 12, 6, 5)), S(Cube("chest", -4.7, -0.2, -4.7, 1.6, 1.6, 0.9, g)), Cube("chest", -5.4, -1.2, 2.6, 10.8, 11.8, 1.8, hx(13, 6, 4)), Cube("chest", -4.2, 0, 4.2, 8.4, 9.4, 1.6, hx(14, 6, 4)), Cube("chest", -2.8, 1.8, 5.6, 5.6, 5.8, 1.1, hexes(KH, C("766c70"), C("1f9a70"), BZ, 15, 6, 4)), S(Cube("chest", -5.3, 2.6, -3, 1.4, 7.4, 6, pl(16))), S(Cube("chest", -5, -2, -3.8, 3.4, 1.6, 7.6, bz))]
    # 커다란 어깨
    c += [Cube("rarm", -6, -5, -4.4, 7.8, 3.4, 8.8, hx(17, 5, 3)), Cube("rarm", -5, -6, -3.4, 5.8, 1.3, 6.8, bz), Cube("rarm", -5.8, -1.8, -4.1, 6.6, 2.8, 8.2, pl(18), 0, pivot=(0, -1.8, 0), rot=(0, 0, .1)), Cube("rarm", -5.4, 1, -3.8, 6, 2.4, 7.6, pl(19), 0, pivot=(0, 1, 0), rot=(0, 0, .1)),
          Cube("rarm", -4.5, 4.8, -3.5, 7, 4.2, 7, pl(20)), Cube("rarm", -5, 5.4, -2, 1, 3, 4, art(["tttt", "t..t", "t.tt"], {"t": TE, ".": KL}, bz)), Cube("rarm", -4.1, 9, -3.1, 6.2, 1.4, 6.2, bz)]
    # 뱀 매듭 버클 · 겹 치마 · 팔각 무릎
    c += [Cube("belt", -5.4, 9, -3.6, 10.8, 2.2, 7.2, bz), Cube("belt", -2.8, 8.8, -4.6, 2.8, 2.8, 1.2, sn), Cube("belt", 0, 8.8, -4.6, 2.8, 2.8, 1.2, sn), Cube("belt", -2, 9.6, -4.9, 1.2, 1.2, .8, solid(KL)), Cube("belt", 0.8, 9.6, -4.9, 1.2, 1.2, .8, solid(KL)), S(Cube("belt", -4.8, 9.3, -4.2, 1.5, 1.5, .9, g))]
    c += [hang("belt", 0, 11, -3.9, 4, 6, pl(21), rx=-.08, d=1), hang("belt", 0, 11, 3.8, 8.6, 6.4, hx(22), rx=.14, d=1.1)]
    for r in range(3): c += [hang("rgreave", -1, -1.3 + r * 1.9, -3 + r * .12, 4.6 - r * .3, 3, pl(23 + r), rx=-.24, d=1), side("rgreave", -2.9, -1.3 + r * 1.9, 0, 6.4 - r * .3, 3, pl(26 + r), rz=.28, d=1)]
    c += [Cube("rgreave", -2.7, 5, -4, 5.4, 3.6, 1.6, pl(29)), Cube("rgreave", -1.7, 4.4, -4.3, 3.4, 4.8, 1.6, plate(K, KH, KL, 30, BZ)), Cube("rgreave", -0.8, 6, -4.8, 1.6, 1.6, .8, g), Cube("rgreave", -2.9, 8.4, -2.9, 5.8, 1.2, 5.8, bz)]
    c += toe(pl(31), bz) + [Cube("rboot", -3.4, 6.8, -3.4, 6.6, 1.5, 6.8, bz), Cube("rboot", -1.2, 8.4, -5, 2.4, 1.6, 2.4, bz), Cube("rboot", -3.3, 8.6, -3.3, 6.4, 1.2, 6.6, pl(32))]
    return c

# ---- 주작 궁수
def set_vermilion():
    R, RH, RD = C("8e1c24"), C("b8303a"), C("52101a"); G, GH, GL = C("e0a236"), C("ffd878"), C("965e16"); F1, F2 = C("cc2a26"), C("f08a28"); BR = C("5a2e22")
    lt = leather(R, 1); ltd = leather(C("6a1820"), 2); gold = plate(G, GH, GL, 1); gm = gem(C("f0303c")); ff = [feather(R, F1, C("f0504a"), None, seed=1), feather(F1, F2, C("f8b050"), None, seed=2), feather(F2, C("ffc04a"), GH, None, seed=3), feather(F1, R, C("f0504a"), None, seed=4)]
    und = cloth(C("5e1a20"), C("3c1016"), 2)
    c = [Cube("helm", -4, -8, -4, 8, 8, 8, lt, 1.0, front=open_head(4)), torso(cloth(R, RD, 3)), hips(und), leg(und), boot(plate(R, RH, RD, 4))]
    # 관: 금 이마띠 · 붉은 보석 · 한쪽으로 뻗은 깃
    c += [Cube("helm", -4.6, -10, -4.6, 9.2, 1.6, 9.2, lt), Cube("helm", -5.4, -6, -5.4, 10.8, 1.3, 10.8, gold), Cube("helm", -2.2, -8, -6, 4.4, 2.2, 1.2, gold), Cube("helm", -1.1, -9.4, -5.9, 2.2, 1.8, 1, gold), S(Cube("helm", -4.4, -7, -5.9, 2.4, 1.4, 1, gold)), S(Cube("helm", -5.6, -4.8, -4, 1, 3.4, 3, lt))] + diamond("helm", 0, -6.8, -6.5, 1.1, gm)
    for q, (x, y, z, rx, rz) in enumerate(((3.6, -8.4, -4, 1.9, -.5), (4.6, -8, -2.8, 1.8, -.9), (2, -9.2, -4, 2.05, -.2), (4.9, -7.2, -1, 1.6, -.9), (3.4, -9.4, -1.4, 2.1, -.5), (0.4, -9.8, -3.6, 2.1, 0), (4.6, -6.6, 1.6, 1.4, -.6), (2, -9.6, 1, 2, -.3), (-1.4, -9.8, -2.6, 2.05, .2))): c.append(hang("helm", x, y, z, 3, 8 - q * .25, ff[q % 3 if q != 5 else 0], rx=rx, rz=rz, d=.8))
    c += [side("helm", 5.4, -7.4, -2.6, 3, 6.4, ff[1], rz=-.3, rx=1.1), side("helm", 5.5, -6, -1, 3, 6, ff[0], rz=-.3, rx=.9), side("helm", 5.4, -7.6, .6, 3, 6, ff[2], rz=-.35, rx=1.2)]
    # 가죽 갑옷: 금 깃 · 불사조 문장 · 비스듬한 화살통 끈 · 화살통
    c += [Cube("chest", -4.8, -0.8, -3.5, 9.6, 9.4, 1, art(["gg......gg", ".gg....gg.", "..gggggg..", "......g...", ".....gGg..", "....gGGgg.", "...g.Ggg..", ".....g.g..", "..........", ".........."], {"g": G, "G": GH}, lt)), Cube("chest", -4.8, -0.8, 2.6, 9.6, 9.4, 1, lt), S(Cube("chest", -4.9, -1.8, -3.4, 2.6, 1.3, 6.8, gold)),
          Cube("chest", -0.9, -6.6, -.5, 1.8, 13.2, .9, leather(BR, 3, G), 0, pivot=(0, 4.2, -3.9), rot=(0, 0, -.72), local=True), Cube("chest", -1.3, -1.3, -.6, 2.6, 2.6, 1.1, gold, 0, pivot=(-.6, 4.7, -4.2), rot=(0, 0, -.72), local=True), Cube("chest", -0.9, -6.6, -.5, 1.8, 13.2, .9, leather(BR, 3), 0, pivot=(0, 4.2, 3.8), rot=(0, 0, .72), local=True)]
    q0 = dict(pivot=(1.4, 4.6, 5.8), rot=(0, 0, .42), local=True)
    c += [Cube("chest", -2, -5, -1.5, 4, 10, 3, art(["gggg", "rrrr", "rgrg", "rggr", "rggr", "rrgr", "rrrr", "rrrr", "gggg", "gggg"], {"g": G, "r": R}, ltd), 0, **q0), Cube("chest", -2.2, -5.4, -1.7, 4.4, 1.2, 3.4, gold, 0, **q0)]
    for x, h, zz in ((-1.2, 4.6, -.6), (0, 5.4, .5), (1.2, 4.4, -.4)): c += [Cube("chest", x - .3, -5 - h, zz - .3, .6, h, .6, solid(C("7a5030")), 0, **q0), Cube("chest", x - .8, -5.4 - h, zz - .4, 1.6, 2.4, .8, plate(C("d83030"), C("f8605a"), C("8e1c24"), 5), 0, **q0)]
    # 오른어깨: 깃 견갑 (왼쪽도 같은 모양으로 복사됨) · 보석 팔보호대
    c += [Cube("rarm", -4.6, -4, -3.3, 6, 1.8, 6.6, plate(R, RH, RD, 6, G))]
    for r, (y, m, tl) in enumerate(((.8, [ff[2], ff[1]], .22), (-1, [ff[1], ff[0]], .34), (-2.8, [ff[0], ff[3]], .5))): c += ring("rarm", -4.2, -3, 1, 3, y, 3.2, 4.8, m, tl, 2, 3, "FBR", .2)
    c += [Cube("rarm", -3.9, 3, -2.9, 5.8, .9, 5.8, leather(BR, 4)), Cube("rarm", -4.2, 5, -3.2, 6.4, 4, 6.4, plate(R, RH, RD, 7, G)), Cube("rarm", -5, 5.4, -1.6, 1.1, 3.2, 3.2, gold), Cube("rarm", -5.4, 6.2, -.8, .8, 1.6, 1.6, gm), Cube("rarm", -4, 9, -3, 6, 1.4, 6, leather(BR, 5))]
    # 깃 치마 · 보석 정강이받이
    c += [Cube("belt", -5, 9.2, -3.3, 10, 1.8, 6.6, leather(BR, 6, G)), Cube("belt", -1.8, 8.8, -4.1, 3.6, 2.8, 1, gold)] + diamond("belt", 0, 10.1, -4.5, 1, gm) + [hang("belt", 0, 11, -3.8, 3.4, 5, plate(R, RH, RD, 8, G), rx=-.1, d=1)]
    for r, (y, m, h) in enumerate(((11.6, [ff[2], ff[1]], 5.6), (10.6, [ff[0], ff[1], ff[3]], 5))): c += ring("belt", -4.6, -3.1 - r * .2, 4.6, 3.1 + r * .2, y, 3.2, h, m, .2 + r * .05, 4, 3, "FBRL", .2)
    c += [Cube("rgreave", -2.6, 6, -3.5, 5.2, 4.6, 1.2, plate(R, RH, RD, 9, G)), Cube("rgreave", -2.9, 5.4, -2.9, 5.7, 1.1, 5.8, gold)] + diamond("rgreave", 0, 6.8, -4.1, 1, gm, gold)
    c += toe(plate(R, RH, RD, 10), gold) + [Cube("rboot", -3.2, 8.2, -3.2, 6.2, 1, 6.4, gold), Cube("rboot", -1, 8.8, -5.2, 2, 1.2, 2.4, gold)]
    return c

# ---- 백호 무투가
def set_white_tiger():
    W, WH, WD = C("e8e4e0"), C("ffffff"), C("b8b2b0"); K, KH, KD = C("2c2a2e"), C("4a474e"), C("18161a"); SV, SH, SD = C("a8a6b6"), C("dcdcec"), C("6c6a7c"); AM = gem(C("ffb428"))
    wc = lambda s, hem=None: cloth(W, WD, s, 4, hem); kc = lambda s: cloth(K, KD, s, 3); sil = lambda s=0: plate(SV, SH, SD, s); st = lambda s: tiger(W, K, WH, s, 5, 1.4); f = lambda s, jag=2: fur([W, C("f8f6f4"), C("d4cecc")], s, jag)
    c = [Cube("helm", -4, -8, -4, 8, 8, 8, kc(1), 1.0, front=open_head(4)), torso(wc(2)), arm(wc(3), -2, 8), hips(wc(4)), leg(kc(5), 8, .8), boot(wc(6, None), 6)]
    # 검은 머리쓰개 · 호랑이 머리띠 · 귀 · 호박 보석
    c += [Cube("helm", -4.8, -10.2, -4.8, 9.6, 2, 9.6, kc(7)), Cube("helm", -5.6, -7.4, -5.6, 11.2, 2.4, 11.2, st(8)), Cube("helm", -5.8, -5.4, -5.8, 11.6, .7, 11.6, sil(1)), Cube("helm", -1.8, -8, -6.3, 3.6, 3.2, 1, sil(2)), S(hang("helm", -3.4, -5, -5.4, 3, 2.8, fur([K, KH, KD], 3, 2), rx=-.02)), S(side("helm", -5.4, -4.8, -2, 5, 4, fur([K, KH, KD], 5, 3), rz=.06)),
          S(Cube("helm", -1.6, -3.4, -.8, 3.2, 3.4, 1.6, plate(W, WH, WD, 9), 0, pivot=(-4, -9.4, -1.4), rot=(0, 0, -.35), local=True)), S(Cube("helm", -.8, -2.4, -1.1, 1.6, 2.4, .8, solid(C("e8b4b8")), 0, pivot=(-4, -9.4, -1.4), rot=(0, 0, -.35), local=True))] + diamond("helm", 0, -6.4, -6.7, 1, AM)
    # 도복: 검은 깃 엇여밈 · 발톱 줄 · 등 호랑이 얼굴 · 흰 털 목깃
    c += [hang("chest", -2.4, -.8, -3.6, 2, 9.4, kc(10), rx=0, rz=-.46, d=.8), hang("chest", 2.6, -.8, -3.9, 2.2, 10, kc(11), rx=0, rz=.46, d=.8), S(Cube("chest", -4.6, 5.4, -3.5, 2.4, 3, .7, art([".kk", "kk.", ".kk"], {"k": K}, None))),
          Cube("chest", -4.2, .8, 2.8, 8.4, 8, .8, art(["kk....kk", "k.kkkk.k", ".k.kk.k.", "k.akka.k", "kk....kk", ".k.pp.k.", "k.k..k.k", "..kkkk.."], {"k": K, "a": C("ffb428"), "p": C("d08a90")}, wc(12))), S(hang("chest", -3.2, -1.4, -3.4, 3.6, 3, f(13), rx=-.3, rz=-.3, d=1.4)), hang("chest", 0, -1.4, 3.5, 9.6, 3.2, f(14), rx=.4, d=1.5), S(Cube("chest", -4.8, -2, -3.4, 2.8, 1.5, 6.8, f(15, 0)))]
    # 은 겹 견갑 · 소매 끝 털 · 손목 감개
    c += [Cube("rarm", -5, -4.2, -3.6, 6.6, 2, 7.2, sil(16)), Cube("rarm", -4.2, -5, -2.6, 4.6, 1.1, 5.2, plate(SH, WH, SV, 17)), Cube("rarm", -5.2, -2.2, -3.6, 5.4, 1.8, 7.2, sil(18), 0, pivot=(0, -2.2, 0), rot=(0, 0, .12)), Cube("rarm", -4.9, -.4, -3.4, 4.8, 1.8, 6.8, sil(19), 0, pivot=(0, -.4, 0), rot=(0, 0, .12)), Cube("rarm", -4.2, 2, -3.1, 6.2, 3.4, 6.2, st(20))] + fringe("rarm", -4, -3, 2, 3, 4.6, 2.4, lambda s: f(s + 21), .3, "FBRL", 1.2) + [Cube("rarm", -3.8, 6.4, -2.8, 5.6, 3.6, 5.6, kc(25)), Cube("rarm", -4, 7.6, -3, 6, .8, 6, sil(26))]
    # 검은 띠와 늘어진 끝 · 도복 자락
    c += [Cube("belt", -5, 9, -3.3, 10, 1.8, 6.6, kc(27)), Cube("belt", -1.4, 8.7, -4.2, 2.8, 2.4, 1.2, plate(K, KH, KD, 28)), hang("belt", -1, 11, -4.1, 1.7, 7.4, kc(29), rx=-.12, rz=.12), hang("belt", 1, 11, -4, 1.7, 6.4, kc(30), rx=-.12, rz=-.14),
          S(hang("belt", -2.7, 10.6, -3.3, 4.8, 6, art(["......", "..kk..", ".kk...", "kk..kk", "...kk.", "ssssss"], {"k": K, "s": SV}, wc(31)), rx=-.16, rz=.06)), hang("belt", 0, 10.6, 3.3, 9.6, 6.6, art([".........." , ".kk....kk.", "..kk..kk..", "k..k..k..k", "kk......kk", "..........", "ssssssssss"], {"k": K, "s": SV}, wc(32)), rx=.18), S(side("belt", -5, 10.6, 0, 6.4, 6, wc(33, SV), rz=.22))]
    c += [Cube("rgreave", -2, 3.6, -3.9, 4, 3.8, 1.4, sil(34)), Cube("rgreave", -1.3, 4.2, -4.4, 2.6, 2.4, .9, plate(SH, WH, SV, 35)), Cube("rgreave", -3, 4.6, -3, 5.8, .9, 6, kc(36))]
    for y in (6.4, 7.8, 9.2): c.append(Cube("rboot", -3.15, y, -3.15, 6.2, .8, 6.3, plate(W, WH, WD, int(y))))
    c += toe(plate(K, KH, KD, 37), plate(W, WH, WD, 38)) + [Cube("rboot", -3, 10.2, -3.2, 6, 1.6, 6.4, plate(K, KH, KD, 39)), Cube("rboot", -.8, 9.3, -5.1, 1.6, 1.4, 2.6, plate(W, WH, WD, 40))]
    return c

# ---- 사신수 진화 갑옷 (네더라이트 바탕 + 부위마다 한 신수)
def set_evo_guardian():
    n = lambda s: _nether(s); GR, GRH, GRD = C("4c8a3c"), C("7cc05c"), C("2c5a26"); SH_ = lambda s, cw=7, ch=5: hexes(C("2b322c"), C("414c42"), C("3f7434"), None, s, cw, ch); V1, V2 = C("a8141c"), C("e8402a"); OR = C("f8842a")
    f = [feather(C("c42026"), V2, C("f8705a"), OR, seed=1), feather(V1, C("d8302a"), C("f05a48"), C("f06a28"), seed=2), feather(V1, C("c82424"), C("e84a40"), None, seed=3)]
    bs = lambda q: blade(*((C("2a78c4"), C("5cb4f0"), C("164a8c")) if q % 2 else (C("2468b4"), C("4ca4e8"), C("123f7c"))), None, None, q)
    c = [skull(n(1), 1.0, (1, 6), (4, 5)), torso(n(2)), arm(n(3)), hips(n(4)), leg(n(5)), boot(n(6), 6)]
    # 현무: 흰 눈 투구 + 등딱지 지붕
    c += [S(Cube("helm", -3.4, -4.2, -5.2, 2, 1.7, .5, solid(C("f4f4f0")))), Cube("helm", -1, -6, -5.8, 2, 3.8, 1.2, n(7)), S(Cube("helm", -5.4, -2.2, -5.7, 4.2, 2.8, 1.2, n(8))), S(Cube("helm", -5.6, -5, -5.7, 1.8, 3, 1.2, n(9))),
          Cube("helm", -6.1, -7.8, -6.1, 12.2, 1.9, 12.2, plate(GR, GRH, GRD, 10)), Cube("helm", -5.5, -10, -5.5, 11, 2.4, 11, SH_(11)), Cube("helm", -4.5, -11.6, -4.5, 9, 1.8, 9, SH_(12)), Cube("helm", -3, -12.7, -3, 6, 1.3, 6, SH_(13))]
    # 주작: 깃 어깨 + 등 망토 + 금 여밈
    c += [S(Cube("chest", -4.2, .2, -4.3, 2, 2, 1.2, plate(C("e8a030"), C("ffd070"), C("9a6018"), 14))), S(Cube("chest", -3.6, .8, -4.6, .8, .8, .6, solid(C("fff0b0")))), Cube("chest", -4.8, 8.6, -3.3, 9.6, 1.6, .8, n(15))]
    for r, (y, h, m) in enumerate(((9.6, 12, 0), (6, 9, 1), (2.6, 8, 0), (-1, 6.6, 1))):
        for q in range(4 if r % 2 else 3):
            nn = 4 if r % 2 else 3; x = -4.6 + 9.2 * (q + .5) / nn; c.append(hang("chest", x, y - abs(x) * .25, 3.4 + r * .25, 3.6, h - abs(x) * .5, f[(m + q) % 2], rx=.12 + .02 * r, rz=-.05 * x, d=.8))
    c += [S(hang("chest", -4, -1.4, -3.6, 3, 4.6, f[2], rx=-.24, rz=.2)), S(Cube("chest", -5, -1.9, -3.6, 3.2, 1.2, 7.2, plate(V1, V2, C("6e0c14"), 16)))]
    for r, (y, tl) in enumerate(((.2, .28), (-1.6, .42), (-3.4, .6))): c += ring("rarm", -4.2, -3.1, 1.2, 3.1, y, 3.2, 5, [f[r % 2], f[(r + 1) % 3]], tl, 2, 3, "FBR", .2)
    c += [Cube("rarm", -4.3, -4, -3.2, 5.7, 1.6, 6.4, plate(V1, V2, C("6e0c14"), 17))]
    # 청룡: 세 겹 푸른 비늘 치마
    c += [Cube("belt", -5, 9.4, -3.2, 10, 1.6, 6.4, leather(C("3c3438"), 1)), Cube("belt", -1.3, 9, -4, 2.6, 2.4, 1, plate(C("7c767e"), C("b0aab4"), C("4a444c"), 18))] + ring("belt", -4.8, -3.2, 4.8, 3.2, 10.8, 3.4, 4, [bs(1), bs(2)], .24, 3, 2, "FBRL", .1)
    for r in range(2): c += ring("rgreave", -3.0 - .3 * (1 - r) * 0, -3.3 + r * .3, 2.4, 3.3 - r * .3, .6 + (1 - r) * 2.2, 3.2, 4, [bs(3 + r), bs(4 + r)], .22, 2, 2, "FBR", .1)
    # 백호: 줄무늬 털 장화 + 검은 발톱
    WT = lambda s, jag=0: tiger(C("e8e2dc"), C("26242a"), C("fbf8f4"), s, 5, 1.6, jag); fw = lambda s: fur([C("ece6e0"), C("fbf8f4"), C("d2cac4")], s, 2)
    c += [Cube("rboot", -3.2, 5.8, -3.2, 6.2, 5.6, 6.4, WT(1))] + toe(fur([C("ece6e0"), C("fbf8f4"), C("d2cac4")], 4, 0), plate(C("2a282e"), C("44424a"), C("16141a"), 19)) + fringe("rboot", -3.2, -3.2, 3, 3.2, 4.8, 2.8, lambda s: fw(s + 5), .14, "FBRL", 1.1) + claws("rboot", [(-1.8, 10.8, -5), (0, 10.8, -5.1), (1.8, 10.8, -5)], plate(C("2a282e"), C("5a5862"), C("16141a"), 20), 1.8, -.4)
    return c

# ---- 망자 선장 (낡은 남색 외투 · 금 견장 · 따개비와 해초 · 청록 유령빛)
def set_dead_captain():
    N, NH, ND = C("27384a"), C("3c5468"), C("16222e"); G, GH, GL = C("a8883c"), C("dcc070"), C("66501e"); BN = C("cfc6a8"); GH_ = C("5ff0d0"); SW = C("4c7a4a"); BR = C("4e3626")
    nv = lambda s, rag=0: cloth(N, ND, s, 4, None if rag else G, None, rag); gold = plate(G, GH, GL, 1); br = leather(BR, 2); wt = cloth(C("b8b098"), C("8c846c"), 3, 2); weed = lambda s: cloth(SW, C("2e5232"), s, 2, None, None, 3)
    bar = plate(C("b4ac98"), C("e0d8c4"), C("7a7262"), 4)
    c = [Cube("helm", -4, -8, -4, 8, 8, 8, cloth(C("2e2a28"), C("1c1918"), 1), .9, front=open_head(3)), torso(wt), arm(nv(2)), hips(cloth(C("4a4438"), C("322d25"), 5)), leg(cloth(C("4a4438"), C("322d25"), 6), 10), boot(leather(C("33251c"), 7), 5)]
    # 삼각모: 넓은 챙 세 면을 접어 올림 · 해골 · 깃
    c += [Cube("helm", -7, -7.2, -6.4, 14, 1.1, 13, cloth(N, ND, 8)), Cube("helm", -4.6, -11.4, -4.6, 9.2, 4.4, 9.2, cloth(NH, N, 9)), S(Cube("helm", -.6, -4.2, -6.4, 1.2, 4.6, 12.8, plate(N, NH, ND, 10, G), 0, pivot=(-6.8, -6.6, .4), rot=(0, .28, .22), local=True)), Cube("helm", -6, -4.4, -.6, 12, 4.8, 1.2, plate(N, NH, ND, 11, G), 0, pivot=(0, -6.6, 6.4), rot=(-.2, 0, 0), local=True), Cube("helm", -4.4, -3.6, -.6, 8.8, 4, 1.2, plate(N, NH, ND, 12, G), 0, pivot=(0, -6.6, -6.2), rot=(.16, 0, 0), local=True),
          Cube("helm", -1.8, -10.4, -7.6, 3.6, 2.6, 1, art(["bbbb", "bkkb", "bbbb"], {"b": BN, "k": GH_}, solid(BN))), Cube("helm", -1.1, -7.9, -7.6, 2.2, 1, .8, solid(sh(BN, .85))), hang("helm", 5.4, -9, 1, 2.6, 8.6, feather(C("8fa8a4"), C("d8e4dc"), C("ffffff"), None, seed=3), rx=2.0, rz=-.3), hang("helm", -5.6, -6.4, 3.4, 1.6, 6, weed(13), rx=.1), Cube("helm", 4.6, -8.2, -5.4, 1.6, 1.6, 1.4, bar), hang("helm", 0, -5.6, 4.9, 8.6, 6, fur([C("6a7468"), C("4e5850"), C("7e8a7c")], 6, 3), rx=.12)]
    # 외투: 젖힌 앞섶 · 금단추 두 줄 · 레이스 목장식 · 갈비뼈 빛
    c += [S(Cube("chest", -5.1, -.8, -3.8, 3.4, 12, 1.4, nv(14))), S(Cube("chest", -3.5, -.8, -4.3, 1.4, 8, .9, plate(C("7a2a2c"), C("9c3e3e"), C("4a1618"), 15, G))), Cube("chest", -5.1, -.8, 2.5, 10.2, 12, 1.4, nv(16)), S(Cube("chest", -5.3, .6, -2.8, 1.2, 10.4, 5.6, nv(17))), hang("chest", 0, -.8, -3.9, 3, 4, cloth(C("dcd4bc"), C("a89e84"), 18, 2, None, None, 1), d=1), hang("chest", 0, 1, -3.6, 2.4, 4, cloth(C("dcd4bc"), C("a89e84"), 19, 2, None, None, 1), d=1)]
    c += [S(Cube("chest", -4.8, y, -4.2, 1, 1, .8, gold)) for y in (1, 3.4, 5.8)] + [Cube("chest", -1, -6.4, -.5, 2, 12.8, 1, br, 0, pivot=(0, 5, -4.4), rot=(0, 0, .7), local=True), Cube("chest", -1.4, -1.4, -.6, 2.8, 2.8, 1.2, gold, 0, pivot=(.6, 4.4, -4.8), rot=(0, 0, .7), local=True), Cube("chest", 2.6, 6.6, -4.4, 1.6, 1.6, 1, bar), S(Cube("chest", -4.8, -2.2, -3.4, 2.6, 2.6, 6.8, nv(20))), hang("chest", -2.4, 0, 4, 1.6, 7.6, weed(21), rx=.05)]
    # 금 견장 술 · 넓게 접은 소매
    c += [Cube("rarm", -5, -4, -3.4, 6.4, 1.6, 6.8, gold)] + ring("rarm", -4.6, -3.2, 1.2, 3.2, -2.6, 3.2, 3, [fur([G, GH, GL], 22, 1), fur([GH, G, GL], 23, 1)], .24, 2, 2, "FBR") + [Cube("rarm", -4.6, 4.6, -3.6, 7.2, 3.6, 7.2, plate(C("7a2a2c"), C("9c3e3e"), C("4a1618"), 24, G)), (Cube("rarm", -5, 5.4, -1, .8, 1, 1, gold)), hang("rarm", -1, 7.8, -3.2, 5.4, 2.4, cloth(C("dcd4bc"), C("a89e84"), 25, 2, None, None, 1), rx=-.08), hang("rarm", -1, 7.8, 3.2, 5.4, 2.4, cloth(C("dcd4bc"), C("a89e84"), 26, 2, None, None, 1), rx=.08), Cube("rarm", -5.1, 6.6, 1, 1, 1.4, 1.4, bar)]
    # 외투 자락 · 큰 버클 · 유령 등불
    c += [Cube("belt", -5.3, 9, -3.7, 10.6, 2, 7.4, br), Cube("belt", -1.8, 8.6, -4.5, 3.6, 2.8, 1, gold), Cube("belt", -.9, 9.4, -4.8, 1.8, 1.2, .6, solid(BR)), Cube("belt", 3, 11, -4.8, 2.2, 3, 2.2, art(["gg", "cc", "gg"], {"g": GL, "c": GH_}, solid(GH_))), hang("belt", 0, 10.8, 3.5, 10, 10.6, nv(27, 3), rx=.14, d=1), S(side("belt", -5, 10.8, .6, 6.4, 10, nv(28, 3), rz=.18, d=1)), S(hang("belt", -4, 10.8, -3.2, 2.8, 9.4, nv(29, 3), rx=-.12, rz=.08, d=1)), hang("belt", 2.6, 11, 4.2, 1.4, 7, weed(30), rx=.14)]
    c += [Cube("rgreave", -2.8, 4, -2.8, 5.5, .9, 5.6, br)] + toe(leather(C("33251c"), 31), plate(C("1e1612"), C("33251c"), C("120d0a"))) + [Cube("rboot", -3.5, 4, -3.5, 6.8, 2.4, 7, leather(C("4e3828"), 32, G)), Cube("rboot", -1.3, 9.4, -5.3, 2.6, 1.8, .9, gold), Cube("rboot", -3.6, 9.6, 1.4, 1, 1.6, 1.6, bar)]
    return c

# ---- 유령 선원 (빛바랜 줄무늬 셔츠 · 털모자 · 해진 바지)
def set_ghost_sailor():
    S1, S2 = C("c4ccc0"), C("4c6c80"); D, DL = C("5a6a70"), C("3a464c"); BR = C("5c4430"); SW = C("4c7a4a"); GH_ = C("6ff0d8")
    def stripe(s, rag=0):
        b1, b2 = cloth(S1, C("98a298"), s, 4, None, None, rag), cloth(S2, C("344c5c"), s, 4, None, None, rag)
        return lambda face, i, j, w, h: (b2 if (j + s) % 4 in (2, 3) else b1)(face, i, j, w, h)
    knit = lambda s: (lambda face, i, j, w, h: sh(mix(C("7a3a34"), C("50221f"), .8 if (i + (j // 2)) % 2 else 0), 1.05 - .14 * j / max(1, h - 1) + .08 * (rnd(i, j, s) - .5)))
    den = lambda s, rag=0: cloth(D, DL, s, 3, None, None, rag); weed = cloth(SW, C("2e5232"), 3, 2, None, None, 3); rope = leather(C("a88c5c"), 1, C("7a6238")); bar = plate(C("b4ac98"), C("e0d8c4"), C("7a7262"), 4)
    c = [Cube("helm", -4, -8, -4, 8, 8, 8, knit(1), .9, front=open_head(3)), torso(stripe(0)), arm(stripe(2), -2, 9), hips(den(1)), leg(den(2, 3), 11, .7), boot(leather(C("4a382a"), 3), 8)]
    c += [Cube("helm", -5.4, -7.2, -5.4, 10.8, 2.2, 10.8, plate(C("8a463e"), C("b0645a"), C("50221f"), 5)), Cube("helm", -4.4, -10.4, -4.2, 8.8, 2, 8.8, knit(6)), Cube("helm", -3, -11.6, -1.6, 6, 1.6, 6.4, knit(7)), Cube("helm", -1.5, -1.5, -1.5, 3, 3, 3, fur([S1, C("e4e8dc"), C("98a298")], 8, 0), 0, pivot=(0, -11.4, 4.4), rot=(.3, .4, 0), local=True), hang("helm", 0, -5.4, 4.8, 8.4, 5, fur([C("8a968c"), C("6a766e")], 9, 3), rx=.1), Cube("helm", 3.2, -7.4, -6, 1.6, 1.6, 1.2, bar), hang("helm", -5, -5.6, 1.6, 1.4, 5.4, weed, rx=.05)]
    c += [hang("chest", 0, -.6, -3.5, 4.4, 3.2, cloth(C("b04a3c"), C("702a22"), 2, 2), d=1), hang("chest", 1, 1.6, -3.8, 1.8, 4, cloth(C("b04a3c"), C("702a22"), 4, 2, None, None, 2), rz=-.14, d=.9), Cube("chest", -4.6, -1.6, -3.4, 9.2, 1.5, 6.8, cloth(C("b04a3c"), C("702a22"), 5, 3)), hang("chest", 0, -.8, 3.4, 7.6, 4.4, cloth(C("b04a3c"), C("702a22"), 6, 3, None, None, 2), rx=.1, d=1)]
    c += [S(Cube("chest", -5, .4, -3.5, 2.6, 10.8, 1.1, cloth(C("4e4236"), C("342b23"), 7, 3, None, None, 2))), Cube("chest", -5, -.6, 2.6, 10, 11.6, 1, cloth(C("4e4236"), C("342b23"), 8, 3, None, None, 2)), S(Cube("chest", -5.2, .8, -2.6, 1.1, 9.6, 5.2, cloth(C("4e4236"), C("342b23"), 9, 3))), Cube("chest", -.5, -6.4, -.5, 1.1, 12.8, 1, rope, 0, pivot=(0, 5, -4.2), rot=(0, 0, -.7), local=True), Cube("chest", 2.6, 6.4, -4.1, 1.8, 1.8, .7, art(["..", ".o"], {"o": GH_}, leather(C("7a6238")))), Cube("chest", -4.4, 7.6, -4, 1.4, 1.4, 1, bar)]
    c += [Cube("rarm", -4.3, -3.6, -3.2, 5.8, 2.2, 6.4, cloth(C("4e4236"), C("342b23"), 10, 3)), Cube("rarm", -4.2, 5.8, -3.2, 6.4, 1.8, 6.4, stripe(5)), Cube("rarm", -3.7, 8.6, -2.7, 5.4, 1.1, 5.4, rope), Cube("rarm", -4.6, .6, -1, .8, 2.4, 2.4, art(["c.c", ".c.", "ccc"], {"c": GH_}, None))]
    c += [Cube("belt", -5, 9.4, -3.2, 10, 1.4, 6.4, rope), Cube("belt", 1.2, 9, -4, 2.2, 2.2, 1.2, rope), hang("belt", 1.8, 11, -3.8, .9, 5.4, rope, rx=-.05, rz=.1), hang("belt", 2.9, 11, -3.7, .9, 4, rope, rx=-.05, rz=-.14), S(hang("belt", -4.2, 10.4, -3, 2.4, 4.6, cloth(C("4e4236"), C("342b23"), 11, 3, None, None, 2), rx=-.14)), hang("belt", 0, 10.4, 3.2, 9.4, 5.4, cloth(C("4e4236"), C("342b23"), 12, 3, None, None, 2), rx=.14)]
    c += [Cube("rgreave", -1.6, 3.6, -3.1, 3.4, 3.2, .8, plate(C("7c6a4c"), C("9c8a68"), C("50432e"), 13)), Cube("rgreave", -2.9, 8, -2.9, 5.6, 1.4, 5.6, den(14, 1)), hang("rgreave", -1.8, 6, 2.8, 1.4, 5, weed, rx=.06)] + toe(leather(C("4a382a"), 15), plate(C("2a1f17"), C("4a382a"), C("1a130e"))) + [Cube("rboot", -3.2, 7.6, -3.2, 6.2, 1.2, 6.4, leather(C("6a5440"), 16)), Cube("rboot", -1, 9.4, -5.2, 2, 1.2, .8, rope)]
    return c

# ---- 누리카베 투구 (회벽 · 기와 · 이끼 · 성난 눈)
def set_nurikabe():
    P, PH, PD = C("c4bca8"), C("e2dcca"), C("8c8472"); K, KH, KD = C("4a5058"), C("6c747e"), C("2a2e34"); WD = leather(C("6a4a30"), 1); MS = [C("5c7a3c"), C("7a9a50"), C("3f5a2a")]
    def wall(s):
        b = plate(P, PH, PD, s, None, .16); return lambda face, i, j, w, h: sh(C("6e6656"), 1) if (i * 7 + j * 3 + s) % 23 == 0 or (i + 2 * j + s) % 19 == 0 else b(face, i, j, w, h)
    c = [skull(wall(1), 1.1, (1, 6), (4, 5)), Cube("helm", -5.6, -8.2, -5.8, 11.2, 3.4, 1.8, wall(2)), S(Cube("helm", -5.7, -4.8, -5.9, 2, 3, 1.6, wall(3))), Cube("helm", -5.7, -2.4, -5.9, 11.4, 3.2, 1.8, wall(4)), Cube("helm", -.8, -5.2, -6, 1.6, 3.2, 1.4, wall(5)), S(Cube("helm", -6, -8, -4.4, 1.3, 8.6, 9.4, wall(6))), Cube("helm", -5.4, -8, 4.9, 10.8, 8.6, 1.4, wall(7)),
         S(Cube("helm", -2, -.6, -.5, 3.6, 1.2, 1.2, plate(KD, K, KD, 8), 0, pivot=(-2.7, -5.6, -6), rot=(0, 0, .28), local=True)), S(Cube("helm", -3.2, -4.5, -5.35, 1.2, 1, .6, solid(C("ffcc40"))))]
    # 기와지붕
    c += [Cube("helm", -6.6, -9.2, -6.8, 13.2, 1.2, 13.4, WD), Cube("helm", -1, -13.4, -6.6, 2, 1.6, 13, plate(K, KH, KD, 9)), Cube("helm", -1.4, -13.8, -7.2, 2.8, 2.4, 1.2, plate(KH, C("8c949e"), K, 10))]
    tile = lambda face, i, j, w, h: sh(KD if i % 3 == 2 else (KH if i % 3 == 0 else K), 1.1 - .06 * (j % 4) - .04 * rnd(i, j, 3))
    c += [S(Cube("helm", -7.4, -.7, -6.8, 7.4, 1.4, 13.4, tile, 0, pivot=(0, -12.4, 0), rot=(0, 0, -.42), local=True)), Cube("helm", -4, -11.4, -6.2, 8, 2.4, .8, wall(12)), Cube("helm", -4, -11.4, 5.2, 8, 2.4, .8, wall(13))]
    c += [hang("helm", -4.4, -8.2, -6.1, 3, 4, fur(MS, 14, 2), rx=0), side("helm", 6.2, -6, 2, 4, 5, fur(MS, 15, 3)), Cube("helm", 2.8, -1.2, -6.4, 3, 2, 1, fur(MS, 16, 0)), Cube("helm", -5.4, -9.6, 1, 3, .8, 3.4, fur(MS, 17, 0))]
    return c

# ---- 웬디고의 뿔투구 (쇠 투구 · 서리 낀 사슴뿔 · 이마의 두개골)
def set_wendigo_antler():
    ST = plate(C("7c8694"), C("b4c0d0"), C("4a5260"), 1); DK = plate(C("545c6a"), C("8490a0"), C("343a46"), 2); BN = lambda s: plate(C("d4ccb8"), C("f4f0e0"), C("8c8470"), s); ICE = C("bfeaff")
    horn = lambda s: (lambda face, i, j, w, h: sh(mix(mix(C("5c4a3c"), C("9a8468"), rnd(i, j, s)), ICE, max(0, .85 - j / max(1, h - 1) * 1.2)), 1.04))
    c = [skull(ST, 1.0, (1, 6), (4, 7)), Cube("helm", -5.3, -4.8, -5.3, 10.6, 1.4, 10.6, DK), Cube("helm", -.8, -9.4, -4.8, 1.6, 1.2, 9.8, DK)]
    c += [Cube("helm", -2.6, -9, -6.2, 5.2, 4.2, 1.6, BN(3)), S(Cube("helm", -2.1, -7.6, -6.4, 1.4, 1.5, .5, solid(C("1c1820")))), Cube("helm", -1.4, -5, -6.8, 2.8, 2.6, 1.6, BN(4)), Cube("helm", -1.1, -2.6, -6.6, .5, 1, .5, BN(5)), Cube("helm", .6, -2.6, -6.6, .5, 1, .5, BN(6))]
    c += [S(Cube("helm", -1, -6.4, -1, 2, 6.8, 2, horn(7), 0, pivot=(-4, -8, -.6), rot=(.1, 0, -.72), local=True)), S(Cube("helm", -.85, -7, -.85, 1.7, 7.2, 1.7, horn(8), 0, pivot=(-8.1, -12.6, -1.2), rot=(.05, 0, -.12), local=True)),
          S(Cube("helm", -.6, -4.4, -.6, 1.2, 4.4, 1.2, horn(9), 0, pivot=(-6.2, -10.4, -.9), rot=(-.5, 0, .28), local=True)), S(Cube("helm", -.6, -4.2, -.6, 1.2, 4.2, 1.2, horn(10), 0, pivot=(-8.3, -14.6, -1.2), rot=(.1, 0, -.95), local=True)), S(Cube("helm", -.5, -3.4, -.5, 1, 3.4, 1, horn(11), 0, pivot=(-8.6, -17, -1.4), rot=(-.55, 0, .5), local=True)),
          S(Cube("helm", -5, -9.2, -1.8, 2, 1.6, 2.6, fur([C("8a8074"), C("a89c8c"), C("6a6056")], 12, 0)))]
    return c + [S(side("helm", -5.4, -3.4, 0, 5, 4.6, fur([C("8a8074"), C("a89c8c"), C("6a6056")], 13, 3, ICE), rz=.12)), hang("helm", 0, -3.4, 5.2, 9, 5, fur([C("8a8074"), C("a89c8c"), C("6a6056")], 14, 3, ICE), rx=.12)]

# ---- 늑대인간 털가죽 (늑대 머리 두건 · 갈기 어깨 · 찢긴 바지 · 발톱 신)
def set_werewolf_pelt():
    W, G = [C("6a6058"), C("7e7268"), C("564c46")], C("a89c8c"); BL = [C("b0a290"), C("c4b6a2"), C("988a7a")]; LT, LD = C("5c3e2a"), C("3a261a"); f = lambda s, jag=2: fur(W, s, jag, G); b = lambda s, jag=2: fur(BL, s, jag); lea = lambda s: leather(LT, s, C("8a6444")); NOSE = solid(C("1e1a1c")); TH = plate(C("ece4d0"), C("ffffff"), C("b0a488"), 9)
    c = [skull(fur(W, 1, 0, None), 1.0, (1, 6), (3, 7)), torso(lea(1)), arm(lea(2)), hips(lea(3)), leg(lea(4), 11, .6), boot(lea(5))]
    # 두건: 늑대 주둥이가 이마 위로, 귀, 노란 눈, 뒷갈기
    c += [Cube("helm", -5.2, -10, -5.6, 10.4, 4.2, 4, f(2, 0)), Cube("helm", -2.7, -8.6, -9.4, 5.4, 2.8, 4.4, f(3, 0)), Cube("helm", -1.1, -9, -10, 2.2, 1.5, 1.4, NOSE), S(Cube("helm", -2.6, -6, -9.1, .8, 1.6, .8, TH)), S(Cube("helm", -1.4, -6, -9.3, .6, .9, .6, TH)),
          S(Cube("helm", -4.2, -8.8, -5.95, 1.8, .9, .6, solid(C("ffcc30")))), S(Cube("helm", -1.5, -4.4, -.8, 3, 4.6, 1.6, f(4, 0), 0, pivot=(-3.8, -9.6, -2.6), rot=(-.1, 0, -.22), local=True)), S(Cube("helm", -.8, -3.2, -1.1, 1.6, 3.2, .8, solid(C("4a3430")), 0, pivot=(-3.8, -9.6, -2.6), rot=(-.1, 0, -.22), local=True))]
    for r in range(3): c += fringe("helm", -5 - r * .15, -1.6, 5 + r * .15, 5 + r * .3, -8.6 + r * 2.9, 4.6, lambda s: f(s + 7, 3), .3, "BRL", 1.2, r * 4)
    # 어깨 갈기 · 배 털 · 가죽끈과 발톱 목걸이
    c += [S(hang("chest", -2.8, -1.2, -3.5, 5, 6, f(20, 3), rx=-.14, rz=-.4, d=1.4)), hang("chest", 0, -1.4, 3.5, 10.4, 7, f(21, 3), rx=.24, d=1.5), hang("chest", 0, 4, 3.3, 7.6, 6.4, f(22, 3), rx=.12, d=1.1), hang("chest", 0, 2.6, -3.8, 4.6, 7.6, b(23, 3), rx=-.06, d=1), S(Cube("chest", -5, -2.2, -3.6, 3.6, 2, 7.2, f(24, 0)))]
    c += [S(Cube("chest", -4.4, 6.4, -3.6, 3, .9, .8, solid(LD))), S(Cube("chest", -4.4, 9, -3.6, 3, .9, .8, solid(LD)))] + [Cube("chest", x - .4, 1.6 + abs(x) * -.3, -4.6, .8, 2.2, .8, TH) for x in (-2.4, -.8, .8, 2.4)]
    for r in range(2): c += fringe("rarm", -4.4 + r * .1, -3.2, 1.2, 3.2, -3.8 + r * 2.1, 4.4, lambda s: f(s + 30, 3), .55 - r * .15, "FBR", 1.3, r * 4)
    c += [Cube("rarm", -4.6, -4.4, -3.4, 6, 1.7, 6.8, f(43, 0))] + fringe("rarm", -4, -3, 2, 3, 4.6, 3.6, lambda s: f(s + 45), .24, "FBRL", 1.1) + [Cube("rarm", -4.1, 5.6, -3.1, 6.2, .9, 6.2, solid(LD)), Cube("rarm", -4.1, 8.2, -3.1, 6.2, .9, 6.2, solid(LD))]
    # 허리: 늑대 꼬리
    c += [Cube("belt", -5, 9.4, -3.2, 10, 1.8, 6.4, leather(LD, 6)), Cube("belt", -1.3, 9.1, -4.2, 2.6, 2.4, 1.2, bone(7)), Cube("belt", -1.6, 0, -1.2, 3.2, 8.4, 2.4, f(60, 3), 0, pivot=(1, 11, 3.6), rot=(.32, 0, -.12), local=True), S(hang("belt", -3.2, 10.8, -3.3, 3.8, 5, f(61, 3), rx=-.16, rz=.1, d=1))]
    c += fringe("rgreave", -2.7, -2.7, 2.3, 2.7, 6.2, 4, lambda s: f(s + 65, 3), .22, "FBR", 1.1) + [Cube("rgreave", -2.8, 2.6, -2.8, 5.2, .9, 5.4, solid(LD)), side("rgreave", -2.6, -.8, 0, 5, 5.4, f(66, 3), rz=.24, d=1.1)]
    c += toe(f(74, 0), leather(LD, 7)) + fringe("rboot", -3.1, -3, 2.9, 3, 6.4, 3.4, lambda s: f(s + 75), .18, "FBRL", 1.1) + [Cube("rboot", x - .45, 10.6, -6.6, .9, 1.3, 2, TH) for x in (-1.6, 0, 1.6)]
    return c

# ---- 암팽이의 짝짝이 신 (한 짝은 헌 짚신, 한 짝은 붉은 꽃신)
def set_ampaengi_shoes():
    ST, SD = C("c8a45c"), C("8c6c34"); straw = lambda s: (lambda face, i, j, w, h: sh(ST if (i + j * 2 + s) % 4 else SD, 1.08 - .2 * rnd(i, j, s))); R, RD, G = cloth(C("b8303c"), C("7c1c2c"), 1, 3), cloth(C("8c2030"), C("5c1420"), 2, 3), plate(C("e8c050"), C("fff0a0"), C("a07820"), 3)
    c = [Cube("rboot", -2, 9, -2, 4, 3, 4, straw(1), .9), Cube("rboot", -2.6, 10.2, -5, 5.2, 1.9, 2.6, straw(2)), Cube("rboot", -1, 8.4, -3.6, 2, 2.2, 1, straw(3)), Cube("rboot", -3.1, 8.2, -.6, 6.2, 1, 1.2, straw(4)), Cube("rboot", -2.9, 11.6, -4.8, 5.8, .8, 7.8, solid(C("6c5028")))]
    for q in c: q.single = True
    c += [Cube("lboot", -2, 9, -2, 4, 3, 4, R, .85), Cube("lboot", -2.4, 9.8, -5.2, 4.8, 2.2, 2.8, R), Cube("lboot", -1.2, 8.6, -6.2, 2.4, 2, 1.6, RD), Cube("lboot", -.6, 7.8, -6.6, 1.2, 1.4, 1, G), Cube("lboot", -3, 8.4, -2.9, 6, .9, 5.8, G), Cube("lboot", -1.4, 9.4, -5.5, 2.8, 1.6, .6, art([".w.", "wyw", ".w."], {"w": C("ffe8f0"), "y": C("ffd040")}, None)), Cube("lboot", -2.8, 11.6, -5, 5.6, .8, 8, solid(C("f4ecd8")))]
    return c

# ---- 인어 비늘 바지
def set_mermaid_scale():
    T, TH, TD = C("2fa39a"), C("8cf0d8"), C("1a5e6c"); PK, PH = C("d888b0"), C("ffc4dc"); PR = plate(C("ece8f4"), C("ffffff"), C("b0a8c4"), 1); G, GH, GL = C("d8b45c"), C("fce49c"), C("94702c")
    sc = lambda s: scales(T, TD, TH, PK, .16, s, 4, 3); gold = plate(G, GH, GL, 2)
    def fin(s, a=T, b=TH): return lambda face, i, j, w, h: None if face == "down" or (face != "up" and (j >= h - 1 - (i + s) % 3)) else sh(mix(a, b, j / max(1, h - 1)) if i % 2 else sh(mix(a, b, j / max(1, h - 1)), .78), 1.04)
    c = [hips(sc(1)), leg(sc(2), 11, .7), Cube("belt", -5, 9, -3.2, 10, 1.8, 6.4, gold), S(Cube("belt", -4.4, 9.3, -3.7, 1, 1, .8, PR)), S(Cube("belt", -2.8, 9.3, -3.7, 1, 1, .8, PR))]
    c += [Cube("belt", -1.8, 8.4, -4.1, 3.6, 3.2, 1.1, art(["ohoo", "phph", "phph"], {"o": PH, "p": PK, "h": PH}, plate(PK, PH, C("9c5478"), 3))), Cube("belt", -.6, 10.6, -4.6, 1.2, 1.2, 1, PR), S(hang("belt", -3, 10.6, -3.2, 4, 6.4, fin(1), rx=-.2, rz=.12)), hang("belt", 0, 10.6, 3.2, 9, 9, fin(2), rx=.22, d=.9), hang("belt", 0, 10.6, 3.6, 5, 6.6, fin(4, PK, PH), rx=.26, d=.8), hang("belt", 0, 10.8, -3.7, 2.6, 5, fin(3, PK, PH), rx=-.1)]
    c += [side("rgreave", -2.8, -1.2, .4, 5.4, 7, fin(5), rz=.3, d=.8), side("rgreave", -2.8, 5.2, .6, 5, 5.4, fin(6), rz=.34, d=.8), side("rgreave", -3, 5, 1.6, 3, 3.6, fin(7, PK, PH), rz=.5, d=.7), Cube("rgreave", -2.9, 4.4, -2.9, 5.5, 1, 5.8, gold), Cube("rgreave", -1.1, 3.6, -3.6, 2.2, 2.2, 1, plate(PK, PH, C("9c5478"), 8)), Cube("rgreave", -2.9, 10, -2.9, 5.5, 1, 5.8, gold), hang("rgreave", 0, 6, 2.8, 4, 4.6, fin(8), rx=.3, d=.8)]
    return c

# ================================================================= 장신구 겉옷·오딘 장비
def set_mammoth_bone_armor():
    H, D = C("8e4a26"), C("5a2c1a"); hide = leather(H, 1, C("d09050")); bn = lambda s: plate(C("e8cc98"), C("fff0c8"), C("b08c58"), s); f = lambda s, jag=1: fur([C("4e2a28"), C("3a1e1e"), C("5e3632")], s, jag); cord = solid(C("4a2616"))
    c = [torso(hide, 1.05), arm(hide, -2, 6, 1.0)] + fringe("rarm", -4, -3, 2, 3, 3.6, 2.2, lambda s: f(s), .12, "FBRL", 1.2) + fringe("chest", -5, -3.1, 5, 3.1, 11.2, 2.2, lambda s: f(s + 5), .08, "FBRL", 1.2)
    c += [Cube("chest", -1, 1.2, -4.6, 2, 9.4, 1.2, bn(2)), Cube("chest", -1.3, .6, -4.7, 2.6, 1.4, 1.3, bn(3))]
    for q, y in enumerate((3, 5.7, 8.4)):
        c += [S(Cube("chest", -4.2, -.8, -.5, 4.2, 1.7, 1.1, bn(4 + q), 0, pivot=(-.6, y + .4, -3.9), rot=(0, 0, .16), local=True)), S(Cube("chest", -1.8, y - .7, -4.55, .6, 2.2, 1.1, cord)), S(Cube("chest", -4.7, y - 1.4, -4.3, .6, 2, 1, cord)), Cube("chest", -1.6, -.3, -.5, 3.2, .6, 1.1, cord, 0, pivot=(0, y + .2, -4.8), rot=(0, 0, .7), local=True), Cube("chest", -1.6, -.3, -.5, 3.2, .6, 1.1, cord, 0, pivot=(0, y + .2, -4.8), rot=(0, 0, -.7), local=True),
              S(Cube("chest", -4.4, y - .6, 2.9, 3.4, 1.7, 1, bn(8 + q)))]
    c += [Cube("chest", -1, 1.4, 3, 2, 9.4, 1.2, bn(12)), S(Cube("chest", -5, -2, -3.8, 3, 2.2, 7.6, f(14, 0))), hang("chest", 0, -1.6, -3.7, 6, 2.8, f(15), rx=-.2, d=1.4), hang("chest", 0, -1.8, 3.5, 10, 3, f(16), rx=.24, d=1.5)]
    c += [Cube("rarm", -5.4, -3.8, -3.6, 5.8, 2.6, 7.2, bn(17), 0, pivot=(0, -3, 0), rot=(0, 0, -.14)), Cube("rarm", -5.6, -1.2, -3.4, 4.8, 2.2, 6.8, bn(18), 0, pivot=(0, -1.2, 0), rot=(0, 0, -.06)), Cube("rarm", -3.6, -3.6, -3.9, .8, 4, 7.8, cord)]
    return c

def set_crimson_white_fur_coat():
    K = [C("35303a"), C("28242c"), C("433c48")]; R = [C("7c1430"), C("94203c"), C("5e0e24")]; W = [C("ece6e0"), C("fbf7f2"), C("cfc6c0")]
    m = lambda s: fur(R if rnd(s, 3, 1) < .42 else K, s, 3); c = [torso(fur(K, 1, 0), 1.0), arm(fur(K, 2, 0), -2, 7, 1.0)]
    for r in range(5): c += ring("chest", -4.6, -3.1 - (4 - r) * .1, 4.6, 3.1 + (4 - r) * .1, 9.4 - r * 2.2, 3.4, 4.2, [m(r * 11 + q) for q in range(10)], .14, 4 if r % 2 else 3, 2, "FBRL" if r == 0 else "FB", .1)
    for r in range(4): c += ring("rarm", -4.3, -3.1, 1.6, 3.1, 2.8 - r * 1.9, 3.4, 4.2, [m(r * 7 + 60 + q) for q in range(8)], .22 + r * .1, 2, 2, "FBR", .15)
    w = lambda s: fur(W, s, 3, C("b4aaa8"))
    c += [S(hang("chest", -3.2, -1.8, -4, 4.6, 6.6, w(1), rx=-.22, rz=-.42, d=1.6)), S(hang("chest", -1.6, 1.6, -4.4, 3, 4.4, w(2), rx=-.1, rz=-.25, d=1.2)), hang("chest", 0, -2, 3.7, 11, 5.6, w(3), rx=.36, d=1.6), S(Cube("chest", -5.2, -2.3, -3.9, 3.4, 2, 7.8, fur(W, 4, 0))), S(side("chest", -5, -1.6, 0, 7, 4.4, w(5), rz=.5, d=1.4)), Cube("chest", -1.3, 4.6, -5, 2.6, 1.1, 1, leather(C("3e2a22"), 1)), Cube("chest", -.6, 4.5, -5.3, 1.2, 1.3, .8, plate(C("a8a4a8"), C("d8d4d8"), C("6c686c")))]
    return c

def set_amarok_claw_gloves():
    K = leather(C("453a4a"), 1); ST = plate(C("8a90a8"), C("d4daf0"), C("565c74"), 2); f = lambda s: fur([C("e4dedc"), C("d2cac8"), C("f2eeec")], s, 2, C("9c9296"))
    c = [Cube("rarm", -3, 4, -2, 4, 6, 4, K, .7)]
    c += fringe("rarm", -3.9, -2.9, 1.9, 2.9, 3.4, 3.4, lambda s: f(s), .3, "FBRL", 1.2) + fringe("rarm", -3.8, -2.8, 1.8, 2.8, 5.8, 2.4, lambda s: f(s + 5), .24, "FBRL", 1.1) + [Cube("rarm", -4, 5.3, -3, 6, .9, 6, leather(C("2a232f"), 3)), Cube("rarm", -4.4, 5.1, -.4, .8, 1.2, 1.2, gem(C("b0282c"))), Cube("rarm", -4.4, 5.1, .9, .8, 1.2, 1.2, gem(C("23888a")))]
    for q in range(4):
        z = -2.4 + q * 1.6; c += [Cube("rarm", -3.9, 8.4, z - .6, 1.6, 2.8, 1.2, plate(C("5a4c60"), C("7c6c84"), C("2a232f"), q)), Cube("rarm", -.6, 0, -.45, 1.1, 2.6, .9, ST, 0, pivot=(-3.2, 10.8, z), rot=(0, 0, -.1), local=True), Cube("rarm", -.45, 0, -.35, .9, 2.2, .7, plate(C("c4cce4"), C("ffffff"), C("8a90a8"), q), 0, pivot=(-2.9, 13.2, z), rot=(0, 0, -.55), local=True)]
    return c

def set_light_white_tiger_belt():
    K = leather(C("3e3444"), 1); f = lambda s: fur([C("e4dedc"), C("d2cac8"), C("f2eeec")], s, 2, C("9c9296")); RB, TB = gem(C("b0282c")), gem(C("23888a"))
    c = [Cube("chest", -5.1, 9.2, -3.2, 10.2, 2, 6.4, K), hang("chest", 0, 9, 3.3, 10.6, 4.4, f(1), rx=.2, d=1.1), side("chest", -5.2, 9, .2, 6, 4.4, f(2), rz=.22, d=1.1), side("chest", 5.2, 9, .2, 6, 4.4, f(3), rz=-.22, d=1.1), S(hang("chest", -3.9, 9, -3.4, 2.8, 4, f(4), rx=-.16, d=1.1))]
    for q in range(3): c.append(S(Cube("chest", -2.7, 9 + q * .9, -4.2, .9, .9, .9, (RB, TB, RB)[q])))
    return c + [Cube("chest", -1.1, 8.8, -4.5, 2.2, 2.2, 1.3, bone(1)), Cube("chest", -.8, 0, -.5, 1.6, 2.4, 1.1, bone(2), 0, pivot=(0, 10.8, -4), rot=(0, 0, .12), local=True), Cube("chest", -.5, 0, -.45, 1, 1.4, .9, bone(3), 0, pivot=(-.2, 13, -4), rot=(0, 0, .3), local=True), S(Cube("chest", -1.8, 10.6, -4, .8, 2.6, .8, plate(C("6a5e74"), C("8a7e96"), C("453a4a"))))]

def set_wyvern_scale_cape():
    """와이번 비늘 망토: 겹친 독비늘 등판, 갈비뼈 같은 날개뼈 둘, 발톱 여밈, 삐죽한 자락."""
    N, D, H, GL = C("3c5a3c"), C("1e3026"), C("8cb86c"), C("b4f04c"); k = lambda s: scales(N, D, H, GL, .1, s, 4, 3); BN = plate(C("c8bc98"), C("f4ecd0"), C("8a7c58"), 3); LT = leather(C("4a3424"), 2, C("8a6a44"))
    c = [Cube("chest", -5.4, -1.8, -3.8, 10.8, 2.2, 8.4, k(1)), Cube("chest", -5.6, .3, -4, 11.2, .8, 8.8, LT)]
    c += [hang("chest", 0, -.8, 4.6, 6.4, 18, k(3), rx=.03, d=1), S(hang("chest", -3.9, -.6, 4.4, 5, 17, k(5), rx=.04, ry=.25, rz=.08, d=1)), S(hang("chest", -5.6, -.4, 3.4, 3, 15, k(8), rx=0, ry=.7, rz=.14, d=1))]
    for q in range(4): c.append(Cube("chest", -.7, 1.2 + q * 3.6, 5 + q * .1, 1.4, 1.8, 1.3, BN))
    c += [S(Cube("chest", -.5, 0, -.5, 1, 14, 1, BN, 0, pivot=(-2.2, .4, 5.4), rot=(.04, 0, .2), local=True)), S(Cube("chest", -.6, -3.4, -.6, 1.2, 3.6, 1.2, BN, 0, pivot=(-5.2, -1.6, 2.4), rot=(-.3, 0, -.5), local=True)), S(Cube("chest", -.5, -2.6, -.5, 1, 2.8, 1, BN, 0, pivot=(-5.6, -1.4, 0), rot=(0, 0, -.8), local=True))]
    return c + [Cube("chest", -1.2, -.6, -4.8, 2.4, 2.2, 1.1, gem(GL)), S(Cube("chest", -2.2, -.2, -4.7, .9, 2.8, .9, BN))]

# ---- 헬의 반쪽 투구: 오른쪽은 고운 은관, 왼쪽은 드러난 해골 (거울 복사를 쓰지 않는다)
def set_hel_half():
    SV, SH, SD = C("8c98b4"), C("dce8ff"), C("4a5270"); st = plate(SV, SH, SD, 1); dk = plate(C("3c4058"), C("6c7498"), C("20222f"), 2); BN = lambda s: plate(C("d8ccb0"), C("fff6dc"), C("7c6c50"), s); IC = gem(C("7cd8ff")); BL = solid(C("120e16")); FL = solid(C("5cf0d0"))
    c = [skull(dk, 1.0, (1, 6), (4, 7))]
    # 살아 있는 쪽 (+x): 은관과 푸른 보석, 뺨가리개
    c += [Cube("helm", .2, -6.2, -5.7, 5.4, 1.8, 1.2, st), Cube("helm", 4.6, -6.2, -5.4, 1.2, 1.8, 10.8, st), Cube("helm", 4.6, -4.4, -5.2, 1.2, 4.8, 3.2, st), Cube("helm", 1.8, -8.4, -5.6, 1.4, 2.4, 1, st), Cube("helm", 4, -10.2, -5.4, 1.4, 4.2, 1.2, st), Cube("helm", 4.8, -9, -2, 1.2, 3, 1.4, st), Cube("helm", 4.8, -8.4, 2, 1.2, 2.4, 1.4, st), Cube("helm", 4.2, -8, -5.9, 1, 1.2, .6, IC), Cube("helm", 2, -5.8, -6.1, 1, 1, .6, IC)]
    # 죽은 쪽 (-x): 이마뼈·눈구멍·광대·이빨, 부러진 가시관
    c += [Cube("helm", -5.6, -9, -5.7, 5.8, 3.8, 1.5, BN(3)), Cube("helm", -5.7, -9, -4.4, 1.4, 6.4, 7, BN(4)), Cube("helm", -4.2, -5.4, -5.5, 2.8, 2, .8, BL), Cube("helm", -3.3, -5, -5.9, 1, 1, .6, FL), Cube("helm", -5.4, -3.4, -5.7, 3.4, 1.5, 1.4, BN(5))]
    c += [Cube("helm", -4.8 + q * 1.1, -1.9, -5.6, .8, 1.4, .8, BN(6 + q)) for q in range(4)]
    for (x, z, h, rz) in ((-1.4, -5, 3.4, -.1), (-4, -4.8, 4.8, -.35), (-5.4, -1.4, 3.8, -.6), (-5.4, 2, 3, -.7)): c.append(Cube("helm", -.6, -h, -.6, 1.2, h, 1.2, BN(int(20 + h)), 0, pivot=(x, -8.6, z), rot=(0, 0, rz), local=True))
    H1, H2 = [C("c8d0e8"), C("9aa4c4"), C("e8f0ff")], [C("3a3440"), C("544c5c"), C("241f2a")]
    return c + [hang("helm", 2.6, -4, 5.1, 5, 7, fur(H1, 14, 2), rx=.1), hang("helm", -2.6, -4, 5.1, 5, 6, fur(H2, 15, 4), rx=.1)]

def set_black_wave_silk_cape():
    N, D, G, W = C("2a2c4e"), C("191a32"), C("5470d0"), C("dcdcec"); k = lambda s, rag=2: silk(N, D, G, W, s, rag); T = plate(C("6c8a3c"), C("a4c464"), C("40581f"), 1)
    c = [Cube("chest", -5.4, -1.6, -3.8, 10.8, 2, 8.4, silk(N, D, G, None, 1)), Cube("chest", -5.6, .2, -4, 11.2, .7, 8.8, solid(W)), S(hang("chest", -4.6, .4, -3.9, 2.4, 6, k(2, 1), rx=-.06, rz=.12, d=.8))]
    c += [hang("chest", 0, -.8, 4.6, 6.4, 19, k(3), rx=.02, d=.9), S(hang("chest", -3.8, -.6, 4.4, 5, 18.4, k(5), rx=.03, ry=.25, rz=.07, d=.9)), S(hang("chest", -5.4, -.4, 3.4, 3, 16.8, k(8), rx=0, ry=.7, rz=.12, d=.9))]
    return c + [Cube("chest", -1.4, -.6, -4.9, 2.8, 2.4, 1.2, hexes(C("6c8a3c"), C("a4c464"), C("40581f"), None, 1, 3, 2)), Cube("chest", -.6, -1.4, -4.7, 1.2, 1, .9, T), S(Cube("chest", -2.1, -.5, -4.6, .8, .7, .7, T)), S(Cube("chest", -2, 1.2, -4.6, .8, .7, .7, T))]

def set_odin():
    G, GH, GL = C("d8a838"), C("ffe08c"), C("8a621c"); B, BD = C("24386c"), C("142244"); gold = plate(G, GH, GL, 1); st = plate(C("4c5468"), C("7c86a0"), C("2a3040"), 2); stg = plate(C("4c5468"), C("7c86a0"), C("2a3040"), 3, G); rune = C("7cd8ff"); W = [C("d8d2c8"), C("f0ece4"), C("b4aca0")]
    cl = lambda s, rag=0: cloth(B, BD, s, 4, G, C("1a2c58"), rag)
    c = [skull(st, 1.0, (1, 6), (3, 7)), Cube("helm", -5.4, -6.6, -5.7, 10.8, 1.6, 11.2, gold), Cube("helm", -.9, -10.6, -5.6, 1.8, 2, 11, gold), Cube("helm", -.8, -8.8, -6, 1.6, 6.6, 1.1, gold), S(Cube("helm", -5.4, -5, -5.6, 2, 5.4, 1.4, stg)), Cube("helm", -4.4, -10, -4.4, 8.8, 1.4, 8.8, stg), Cube("helm", 1.2, -4.8, -5.7, 2.6, 2, .8, plate(C("2a2024"), C("4a3a40"), C("181014"))), S(Cube("helm", -4.6, -6.3, -6.1, .8, 1, .6, gem(rune)))]
    # 황금 두 뿔 + 까마귀 깃
    for (x, y, z, h, rx, rz, w) in ((-5, -7.6, -1, 3.6, 0, -1.25, 2), (-8, -9, -1, 3.8, -.1, -.6, 1.7), (-9.8, -12, -1.3, 3.4, -.2, -.1, 1.3), (-10, -15, -2, 2.4, -.3, .3, .9)): c.append(S(Cube("helm", -w / 2, -h, -w / 2, w, h, w, gold, 0, pivot=(x, y, z), rot=(rx, 0, rz), local=True)))
    for q in range(3): c.append(S(side("helm", -5.6, -6.4 + q * 1.2, 1 + q * .8, 2.6, 6 - q * .6, feather(C("1c1e2a"), C("3c4460"), C("6474a0"), None, seed=q), rz=.35, rx=1.0)))
    # 망토: 사슬 갑옷 위 푸른 망토, 털 어깨, 까마귀 두 마리 브로치
    ch = lambda face, i, j, w, h: sh(C("8a92a8") if (i + j) % 2 else C("4c5468"), 1.05 - .15 * j / max(1, h - 1))
    c += [torso(ch, .9), arm(ch, -2, 9, .85), Cube("chest", -4.9, 7.6, -3.3, 9.8, 1.6, 6.6, leather(C("4e3424"), 1, G)), Cube("chest", -1.3, 7.2, -3.9, 2.6, 2.4, 1, gold), Cube("chest", -.6, 7.8, -4.2, 1.2, 1.2, .7, gem(rune)), Cube("chest", -3, 1.4, -3.7, 6, 4.4, .9, art(["g....g", ".gccg.", "..cc..", ".gccg.", "g....g"], {"g": G, "c": rune}, st))]
    f = lambda s, jag=3: fur(W, s, jag, C("8c8478")); c += [S(hang("chest", -3.6, -1.8, -4, 4.4, 4.8, f(1), rx=-.24, rz=-.2, d=1.6)), hang("chest", 0, -2, 4.6, 11, 5, f(3), rx=.3, d=1.6), S(Cube("chest", -5.2, -2.2, -3.9, 3.6, 1.9, 8.2, f(4, 0))), S(Cube("chest", -3.4, .6, -5.2, 1.9, 1.9, 1, gold)), S(Cube("chest", -2.8, 1.1, -5.5, .8, .8, .6, solid(C("1c1e2a")))), Cube("chest", -1.6, 1.3, -5, 3.2, .6, .6, gold)]
    c += [hang("chest", 0, 0, 4, 10.4, 20.6, art(["bbbbbbbbbb", "bbbbggbbbb", "bbbgbbgbbb", "bbgbccbgbb", "bbbgbbgbbb", "bbgbggbgbb", "bbbbbbbbbb", "bbbgbbgbbb", "bbbbggbbbb", "bbbbbbbbbb", "bbbbbbbbbb", "bgbgbgbgbg", "gggggggggg"], {"g": G, "c": rune}, cl(5)), rx=.1, d=1), S(hang("chest", -5.2, .2, 2.8, 4.4, 19.6, cl(6), rx=.04, ry=.8, rz=.1, d=1))]
    c += [Cube("rarm", -4.6, -4, -3.5, 6.2, 2.6, 7, f(8, 0))] + fringe("rarm", -4.4, -3.2, 1.4, 3.2, -2, 3.6, lambda s: f(s + 9), .4, "FBR", 1.3) + [Cube("rarm", -4.1, 5.6, -3.1, 6.2, 3.4, 6.2, stg), Cube("rarm", -4.5, 6.6, -.7, .8, 1.4, 1.4, gem(rune))]
    return c

def set_dokkaebi_gamtu():
    # 도깨비감투: 말총 감투 + 도깨비불 + 뿔
    K, KH, KD = C("2a2830"), C("4a4654"), C("141218"); hair = lambda face, i, j, w, h: sh(KH if (i + 2 * j) % 5 == 0 else K if (i - j) % 3 else KD, 1.08 - .16 * j / max(1, h - 1)); FI = C("5ce8ff")
    c = [Cube("helm", -5.2, -8.4, -5.2, 10.4, 3.2, 10.4, hair), Cube("helm", -5.4, -5.4, -5.4, 10.8, 1.1, 10.8, plate(C("6a4a8c"), C("9a78c4"), C("3e2858"), 1)), Cube("helm", -4.4, -11, -4.2, 8.8, 2.8, 8.4, hair), Cube("helm", -4.8, -13.2, .4, 9.6, 5.2, 4.2, hair), Cube("helm", -5, -13.6, .2, 10, .8, 4.6, plate(C("6a4a8c"), C("9a78c4"), C("3e2858"), 2))]
    c += [Cube("helm", -1.2, -7.6, -6, 2.4, 2.4, 1, plate(C("d8a838"), C("ffe08c"), C("8a621c"), 3)), Cube("helm", -.6, -7, -6.4, 1.2, 1.2, .8, gem(FI)), S(Cube("helm", -.9, -3, -.9, 1.8, 3, 1.8, plate(C("c8683c"), C("f0a068"), C("7c3418"), 4), 0, pivot=(-3, -10.6, -2.6), rot=(-.2, 0, -.3), local=True)), S(Cube("helm", -.5, -2, -.5, 1, 2, 1, bone(1), 0, pivot=(-3.8, -13.2, -2.1), rot=(-.1, 0, 0), local=True))]
    return c + [S(Cube("helm", -7.6, -12, -1, 1.4, 1.8, 1.4, solid(FI))), S(Cube("helm", -7.3, -13.4, -.7, .8, 1.4, .8, solid(C("c8f8ff")))), S(hang("helm", -5.6, -4.6, -1, 1, 5, solid(C("6a4a8c")), rz=.06))]

# ---- 그림(아이콘)만 쓰는 장신구
def ico_shadow_cloak():
    K, D, P = C("2c2440"), C("16101f"), C("8a5cd8"); k = lambda s, rag=4: silk(K, D, C("4c3a78"), None, s, rag)
    return [Cube("chest", -4.4, -7, -3.6, 8.8, 6.6, 8, silk(K, D, C("4c3a78"), None, 1), front=lambda face, i, j, w, h: "none" if face == "north" and 2 <= i <= w - 3 and j >= 2 else None), Cube("chest", -3, -8.4, -2.6, 6, 1.6, 6, silk(K, D, P, None, 2)), Cube("chest", -2.6, -5, 2.4, 5.2, 5, .6, solid(C("0a0710"))), S(Cube("chest", -1.9, -3.6, 1.6, 1.1, .8, .6, solid(C("c89cff")))),
            Cube("chest", -5.6, -.8, -4, 11.2, 2.4, 8.4, silk(K, D, C("4c3a78"), None, 3)), S(hang("chest", -3.6, 1.2, -4, 5, 16.4, k(4), rx=-.05, rz=.1, d=1)), hang("chest", 0, 1.2, 3.6, 10, 17, k(6), rx=.08, d=1), S(side("chest", -5.4, 1.2, 0, 7, 16, k(7), rz=.2, d=1)), Cube("chest", -1.1, -.4, -5, 2.2, 2.2, 1.1, gem(P)), S(Cube("chest", -2.4, 0, -4.6, 1.4, .9, .8, plate(C("8a86a0"), C("c4c0d8"), C("56526c"))))]
def ico_taowu_tusk_mask():
    O, H, L = C("a8562a"), C("d07c40"), C("6a3218"); p = lambda s: plate(O, H, L, s); bn = bone; r = solid(C("ff3a24"))
    return [Cube("helm", -4.6, -8, -5, 9.2, 9, 2, p(1)), Cube("helm", -5, -9.6, -5.4, 10, 2.4, 2.4, fur([C("4a2a1c"), C("33201a"), C("6a4028")], 2, 0)), S(Cube("helm", -4.4, -.7, -.6, 3.8, 1.5, 1.2, plate(L, O, C("3e1c10"), 3), 0, pivot=(-.4, -5.4, -5.4), rot=(0, 0, .3), local=True)), S(Cube("helm", -3.3, -4.6, -5.3, 1.9, 1, .5, r)), Cube("helm", -1.4, -4.6, -6.4, 2.8, 3, 1.6, p(4)), S(Cube("helm", -1, -2.6, -6.7, .7, .7, .5, solid(C("2a120a")))), Cube("helm", -3.4, -1, -5.4, 6.8, 1.4, .6, solid(C("2a120a"))),
            S(Cube("helm", -.7, -5, -.7, 1.4, 5, 1.4, bn(1), 0, pivot=(-3.4, .4, -5.6), rot=(-.2, 0, -.25), local=True)), S(Cube("helm", -.5, -2.6, -.5, 1, 2.6, 1, bn(2), 0, pivot=(-4.6, -4.2, -4.8), rot=(-.2, 0, .3), local=True)), S(Cube("helm", -1.2, -.4, -5.8, .8, 1.4, .8, bn(3))), S(Cube("helm", -1, -3.6, -.8, 2, 3.6, 1.6, p(5), 0, pivot=(-3.6, -9, -4.2), rot=(0, 0, -.4), local=True)), S(side("helm", -4.8, -8, -3.6, 2, 8, fur([C("4a2a1c"), C("33201a"), C("6a4028")], 6, 3), rz=.2)), S(Cube("helm", -4.4, -3.2, -5.4, 1.2, .6, .5, solid(C("f0d090"))))]
def ico_fungal_hat():
    R, RH, RD = C("c42a24"), C("ec5a48"), C("7c1414"); cap = plate(R, RH, RD, 1); wt = solid(C("fff4e4")); g1 = lambda face, i, j, w, h: sh(C("e8d4b0") if i % 2 else C("c4a880"), 1)
    c = [Cube("helm", -7, -6.6, -7, 14, 2.6, 14, cap), Cube("helm", -6, -9, -6, 12, 2.6, 12, cap), Cube("helm", -4.4, -10.8, -4.4, 8.8, 2, 8.8, cap), Cube("helm", -2.4, -11.8, -2.4, 4.8, 1.2, 4.8, plate(RH, C("ff8c78"), R, 2)), Cube("helm", -6.4, -4.2, -6.4, 12.8, .9, 12.8, g1), Cube("helm", -3.4, -3.6, -3.4, 6.8, 3.4, 6.8, plate(C("f0e2c4"), C("fff8e4"), C("b89c70"), 3)), hang("helm", 0, -3.4, -3.8, 8, 2, fur([C("fff4e4"), C("e4d0b0")], 4, 1), rx=-.3, d=.8)]
    for x, y, z, s in ((-3.4, -8.4, -6.5, 2.2), (2.6, -7.6, -6.6, 1.8), (-5.2, -6, -7.4, 1.6), (4.4, -6, -7.4, 1.8), (0, -10.6, -4.9, 1.8), (-7.4, -6.2, -2, 2), (-6.4, -8.6, 2, 2), (-2, -12, -1.4, 2)): c.append(Cube("helm", x, y, z, s, s * .8, s, wt))
    return c + [Cube("helm", 4.4, -4, -5.2, 1.6, 3, 1.6, plate(C("e8b040"), C("ffd878"), C("9a6418"), 5)), Cube("helm", 3.8, -5, -5.8, 2.8, 1.4, 2.8, plate(C("e88a28"), C("ffb858"), C("9a5010"), 6))]
def ico_sapsal_armor():
    T, TH, TD = C("3c8a7c"), C("7cc8b4"), C("1f5248"); L_ = leather(C("6e4c30"), 1, C("d0a868")); G = plate(C("d8a838"), C("ffe08c"), C("8a621c"), 1); sc = scales(T, TD, TH, None, 0, 1, 4, 3)
    return [Cube("chest", -5, 0, -4, 10, 9, 8, sc), Cube("chest", -5.4, -1, -4.4, 10.8, 1.6, 8.8, G), Cube("chest", -5.3, 7.6, -4.3, 10.6, 1.4, 8.6, L_), Cube("chest", -5.3, 3.4, -4.3, 10.6, 1.2, 8.6, L_), Cube("chest", -2.4, 1.4, -5.4, 4.8, 5, 1.4, plate(T, TH, TD, 2, C("d8a838"))), Cube("chest", -1.2, 2.6, -5.9, 2.4, 2.4, .9, gem(C("ff9a3c"))), S(Cube("chest", -7, -1.6, -3.2, 2.6, 4.6, 6.4, plate(T, TH, TD, 3, C("d8a838")))), S(hang("chest", -3, 8.6, -4.2, 3.6, 4, fur([C("e8d8b4"), C("d0b888"), C("fff0d0")], 4, 2), rx=-.1)), hang("chest", 0, 8.6, -4.2, 2.4, 4.6, blade(T, TH, TD), d=1), Cube("chest", -.9, -2.6, -4.6, 1.8, 2, 1.2, G)]
def ico_redcap_boots():
    I = plate(C("6c707c"), C("a8aebc"), C("3c4048"), 1); R = [C("a81c20"), C("c83430"), C("7c1014")]
    return [Cube("rboot", -2, 3, -2, 4, 9, 4, I, 1), Cube("rboot", -3.3, 4, -3.3, 6.6, 1, 6.6, plate(C("4a4e58"), C("7c828e"), C("2a2d34"), 2)), Cube("rboot", -3.3, 7.6, -3.3, 6.6, 1, 6.6, plate(C("4a4e58"), C("7c828e"), C("2a2d34"), 3))] + toe(plate(C("7c828e"), C("c0c6d4"), C("4a4e58"), 4), plate(C("2a2d34"), C("4a4e58"), C("16181c"), 5)) + fringe("rboot", -3.1, -3.1, 2.9, 3.1, 1.6, 3, lambda s: fur(R, s, 2), .16, "FBRL", 1.2) + [Cube("rboot", x, 10, -6, 1, 1.4, 1.4, plate(C("c0c6d4"), C("ffffff"), C("7c828e"), 6)) for x in (-2.4, -.5, 1.4)] + [Cube("rboot", 0, 9.4, -4.95, 2, 1.4, .3, solid(C("8a1218"))), Cube("rboot", -3.7, 5.6, -.6, .8, 1.4, 1.4, plate(C("c0c6d4"), C("ffffff"), C("7c828e"), 7))]
def ico_saci_cap():
    R, D = C("d02428"), C("8c1218"); k = lambda s: cloth(R, D, s, 4)
    c = [Cube("helm", -5, -4, -5, 10, 2.4, 10, plate(C("a8181e"), C("e84a44"), C("6a0c12"), 1)), Cube("helm", -4.6, -7, -4.6, 9.2, 3.2, 9.2, k(2))]
    for x, y, z, w, h, rz in ((-.4, -6.6, 0, 7.6, 3, .1), (.4, -9, .2, 5.8, 3, .3), (1.8, -11, .6, 4.4, 3, .65), (4, -12.4, .8, 3.2, 3, 1.15), (6.4, -12.6, 1, 2.4, 2.6, 1.7)): c.append(Cube("helm", -w / 2, -h, -w / 2, w, h, w, k(int(w)), 0, pivot=(x, y, z), rot=(0, 0, rz), local=True))
    return c + [Cube("helm", 7.6, -11.6, -.4, 2.6, 2.6, 2.6, fur([C("fff0e0"), C("e8d0b8")], 3, 0)), Cube("helm", -4, -3.6, -5.6, 1.6, 1.6, .8, gem(C("ffc040"))), Cube("helm", -1.6, -5.4, -5, 2.4, 2.2, .5, plate(C("a8181e"), C("d8403a"), C("6a0c12"), 4))]

def set_jormungandr():
    """요르문간드의 맹독갑옷 (사용자 확정 A안)."""
    import mock_norse
    return mock_norse.jormungandr("A")

# ---- 누레온나의 젖은 비늘 (투구·상의): 젖은 검은 머리, 뱀 비늘, 배 비늘, 물풀
def set_nure_onna_scale():
    T, H, L_ = C("2c5a52"), C("74b09c"), C("122a28"); wet = C("bfeee0"); sc = lambda s, r=.12: scales(T, L_, H, wet, r, s, 4, 3); BL = plate(C("a8c0a8"), C("dcecd4"), C("64806c"), 3); HR = [C("14181e"), C("232a34"), C("0a0c10")]; hr = lambda s, jag=3: fur(HR, s, jag, C("4a6070")); G = plate(C("c8a860"), C("f4e0a0"), C("80622c"), 4); W = [C("3c7a3c"), C("5aa050"), C("285a2c")]
    c = [skull(sc(1), 1.0, (1, 6), (3, 7)), torso(sc(2)), arm(sc(3))]
    # 투구: 이마의 뱀 머리, 지느러미 귀, 뒤로 늘어진 젖은 머리
    c += [Cube("helm", -3, -10.2, -6.6, 6, 2.6, 5, sc(4, .2)), Cube("helm", -2, -9, -8.2, 4, 1.6, 2.4, sc(5)), S(Cube("helm", -2.7, -9.6, -6.95, 1.1, .9, .6, solid(C("ffd84a")))), S(Cube("helm", -1.5, -7.5, -8, .6, 1.4, .6, plate(C("f4ecd8"), C("ffffff"), C("b0a488"), 9)))]
    c += [S(Cube("helm", -.4, -3.6, 0, .8, 4.6, 4.6, blade(C("3f8a7c"), C("a4e4cc"), C("1c443e")), 0, pivot=(-5, -4.4, -1), rot=(-.35, -.5, -.25), local=True))]
    for r in range(3): c += fringe("helm", -4.8 - r * .1, -2.4 + r, 4.8 + r * .1, 4.9 + r * .25, -9 + r * 2.6, 6.4 + r * 1.6, lambda s: hr(s + 7), .1, "BRL", 1, r * 4)
    c += [hang("helm", 0, -4, 5.4, 7.4, 13, hr(30), rx=.06, d=1.1), S(hang("helm", -4.5, -5.4, -3.6, 1.8, 9, hr(34), rx=-.05, rz=.05, d=.9)), Cube("helm", 1.6, -9.4, 1, 3.6, 1.2, 1, G)]
    # 상의: 배 비늘, 층층 비늘 치마, 젖은 어깨 비늘, 물풀 띠
    for q in range(5): c.append(Cube("chest", -2.4 + q * .12, .8 + q * 2.1, -3.6, 4.8 - q * .24, 1.8, .9, BL))
    c += [Cube("chest", -4.9, -1.2, -3.2, 9.8, 1.8, 6.6, sc(6, .25)), Cube("chest", -1.2, -.4, -4.3, 2.4, 2, 1.1, gem(C("5ad0e0")))]
    for r in range(2): c += fringe("chest", -4.6, -2.9, 4.6, 2.9, 7.4 + r * 2.4, 4, lambda s: blade(T, H, L_, None, None, s), .16 + r * .06, "FBRL", .8, r * 4 + 40)
    for r in range(3): c.append(S(Cube("rarm", -4.6 + r * .2, -3.8 + r * 2, -3.2 + r * .1, 5.4 - r * .4, 2.4, 6.4 - r * .2, sc(10 + r, .2))))
    c = [q for q in c]
    c += [Cube("rarm", -4, 6.4, -3, 6, 3.4, 6, sc(14)), S(hang("rarm", -3.6, 6, 0, 1.4, 4.6, blade(C("3f8a7c"), C("a4e4cc"), C("1c443e")), rz=.5, d=.8))]
    c += [S(hang("chest", -3.4, 5.6, -3.5, 1.6, 7, fur(W, 5, 2), rx=-.05, rz=.1, d=.6)), hang("chest", 1.6, 4, 3.4, 1.8, 9, fur(W, 6, 2), rx=.08, d=.6), hang("chest", -1.8, 3, 3.4, 1.8, 8, fur(W, 8, 2), rx=.06, d=.6)]
    return c

# ---- 가루다의 금빛 날개 (등 장신구): 반쯤 편 세 겹 금빛 깃 날개
def set_garuda_golden_wings():
    R1, R2, R3 = (C("c8541c"), C("f8b830")), (C("e89a24"), C("ffe070")), (C("f4c848"), C("fff6c8")); G = plate(C("e0a830"), C("fff0a0"), C("946018"), 1)
    c = [Cube("chest", -2.4, .6, 2.6, 4.8, 5, 1.6, G), Cube("chest", -1.2, 1.8, 3.8, 2.4, 2.4, .9, gem(C("ff5a2a"))), S(Cube("chest", -4.8, -1.4, -2.9, 1.8, 1.2, 6, leather(C("8a5a2c"), 2, C("c89a54"))))]
    c.append(S(Cube("chest", -7.4, -.9, -.7, 7.6, 1.8, 1.4, G, 0, pivot=(-1.6, 2, 4), rot=(0, .5, .62), local=True)))
    for q in range(8):   # 긴 칼깃: 안쪽은 아래로, 바깥쪽은 옆으로
        a, b = (R1, R2, R3)[q % 3]; t = q / 7
        c.append(S(hang("chest", -2.2 - t * 5.4, 2.4 - t * 3.6, 4.5 + t * 2.6 + (q % 2) * .3, 3.2, 12 + 5 * math.sin(math.pi * (.25 + t * .6)), feather(a, b, None, C("fff0b0"), seed=q), rx=.12, rz=.12 + t * 1.15, d=.7)))
    for q in range(6):   # 덮깃
        a, b = (R3, R2)[q % 2]; t = q / 5
        c.append(S(hang("chest", -1.8 - t * 5.4, 1.2 - t * 3.4, 5.2 + t * 2.6, 3, 7 - t, feather(a, b, None, None, seed=q + 20), rx=.2, rz=.1 + t * 1.0, d=.8)))
    return c

# ---- 일곱 광휘의 겉옷 (몸 장신구): 삼나무 껍질빛 겉옷, 사자 갈기 깃, 등 뒤 일곱 갈래 빛살, 가슴의 광휘
def set_humbaba_radiant_mantle():
    H = leather(C("6a4426"), 1, C("a8783c")); G = plate(C("f0bc3c"), C("fff2a8"), C("a87418"), 1); M = [C("9a5a24"), C("c07c34"), C("6e3c18")]; mn = lambda s, j=3: fur(M, s, j, C("e0a850")); LF = [C("2f5a34"), C("4c8044"), C("1e3c24")]; ray = lambda s: feather(C("e8a424"), C("fff8d0"), None, C("ffffff"), seed=s)
    c = [torso(H, 1.0), arm(leather(C("6a4426"), 2, C("a8783c")), -2, 7, 1.0)]
    c += fringe("chest", -4.9, -3.1, 4.9, 3.1, 8.6, 5.6, lambda s: fur(LF, s + 3, 3, C("7cb05c")), .14, "FBRL", 1) + fringe("rarm", -4.1, -3, 2, 3, 3.4, 3, lambda s: fur(LF, s + 13, 2, C("7cb05c")), .2, "FBRL", 1)
    for r in range(2): c += ring("chest", -5 - r * .5, -3.6 - r * .4, 5 + r * .5, 3.6 + r * .4, -1.8 + r * .6, 3.6, 4.6 - r * .6, [mn(r * 9 + q) for q in range(8)], .42 + r * .14, 3, 2, "FBRL", .25)
    c += [Cube("chest", -2.2, 2.6, -4.6, 4.4, 4.4, 1.1, G), Cube("chest", -1.2, 3.6, -5.1, 2.4, 2.4, .9, gem(C("fff0a0"))), Cube("chest", -5, 7.4, -3.3, 10, 1.4, 6.6, G)]
    for q in range(7):   # 일곱 광휘: 등 뒤로 부채꼴
        a = (q - 3) * .42; c.append(Cube("chest", -1.1, -9.5 - (3 - abs(q - 3)) * .9, -.35, 2.2, 8.4 + (3 - abs(q - 3)) * .9, .7, (lambda f: (lambda face, i, j, w, h: None if face == "up" else C("e8a424") if face == "down" else f(face, i, h - 1 - j, w, h)))(ray(q)), 0, pivot=(0, 3, 4.2), rot=(-.16, 0, a), local=True))
    c += [Cube("chest", -2, 1.2, 3.4, 4, 4, 1.2, G), Cube("chest", -1, 2.2, 4.4, 2, 2, .7, gem(C("fff0a0")))]
    return c

#DESIGNS#

def register(g):
    global Cube, S
    Cube, S = g["Cube"], g["S"]
    for k, fn in list(globals().items()):
        if k.startswith("ico_"): g["ICONS_ONLY"][k[4:]] = fn; g["EXACT"].add(k[4:])
        if k.startswith("set_"):
            name = k[4:]
            g["DESIGNS"][name] = fn; g["EXACT"].add(name); g["PAL"].setdefault(name, {})
