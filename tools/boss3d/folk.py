"""일반 몹 가운데 새로 만든 사람 모습: 칼루팔릭 (사용자가 준 그림, 2026-12-26). 뼈대 이름은 client/geo/Human 과 같다."""
from rig import *
from beasts import V3
import sys
from humans import claw_y

def finm(base, lo, ray, seed=0, up=True, n=4):
    """지느러미: 살이 뻗고 끝이 톱니처럼 갈라진 얇은 막."""
    def f(F):
        if min(F.W, F.H) < 2 or not F.side: F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,)) + lo
        t = 1 - F.v if up else F.v; k = F.u * n; d = np.abs((k % 1) - .5) * 2; r = d > .72; F.a = np.where(t > .62 + .38 * d - .1 * hsh(np.floor(k + .5).astype(int), F.i * 0 + seed, F.i * 0), 0, 1)
        c = mix(lo, base, .25 + .75 * t); c = np.where(r[..., None], ray, c); return c * (.9 + .2 * fbm(F.x * 1.2, F.y * 1.2, F.z * 1.2, seed))[..., None]
    return f
def nob(mat):
    """끝이 해진 상자: 밑면을 뚫어 조각이 떠 보이지 않게."""
    def f(F):
        c = mat(F)
        if F.name == "bottom": F.a = np.zeros_like(F.u)
        return c
    return f
def weed(seed=0, rag=2.0): return nob(hair(col("22322a"), col("0c1512"), col("48684a"), seed, rag))

def wetskin(SK, seed=0):
    """젖은 비늘 살갗: 잔비늘 위에 얼룩과 울퉁불퉁한 혹."""
    g = scale_mat(SK[0], SK[1], SK[2], 4, 3, None, col("b4d0ce"), .025, seed)
    def f(F):
        c = g(F); n = fbm(F.x * .8 + 4, F.y * .8, F.z * .8, seed + 2); c = mix(c, np.asarray(SK[0]) * .62, np.clip((n - .52) * 4, 0, .75)); cid, e = voronoi(F.x / 1.5 + 20, F.y / 1.5 + 20, F.z / 1.5 + 20, seed + 6)
        w = (cid > .82) & (e > .38); c = np.where(w[..., None], np.asarray(SK[2]) * 1.08, c); return rim(F, c * (1.08 - .2 * F.v if F.side else np.ones_like(F.u))[..., None], 1.06, .82)
    return f

def qalupalik():
    m = Model("qalupalik", "Qalupalik", 256, 128); BR = V3("73553c", "3d2a1d", "ae8861"); MO = col("56682e"); SK = V3("566d74", "3d5159", "7e9a9f"); FN = V3("4f8890", "1f3f48", "a8d8d4"); CL = claw_y(col("2e3438"), col("0c0e10")); RO = V3("b08c50", "6a4e26", "e0c080")
    sk = lambda s=0, bl=True: wetskin(SK, s)
    hem = lambda F: np.clip((F.v - .45) * 2.2, 0, 1) * (fbm(F.x * .7 + 5, F.y * .7, F.z * .7, 21) > .46)
    fu = lambda s, t=0.0, wet=True: (nob if t else (lambda q: q))(pelt(*BR, s, hem if wet else None, MO, tip=t))
    rope = lambda F: rim(F, np.where((((F.i + F.j) // 2) % 3 == 0)[..., None], RO[1], np.where((((F.i + F.j) // 2) % 3 == 1)[..., None], RO[2], RO[0])), 1.05, .85)
    def face(F):
        c = sk(3, False)(F)
        if F.name in ("east", "west"):       # 볼의 아가미
            z = F.z; g = (np.abs((z * 1.0 + .25 * (F.y + 4)) % 1.1 - .55) < .16) & (F.y > -3.6) & (F.y < -.6) & (z > -.4) & (z < 2.8); c = np.where(g[..., None], col("5a1e24"), c)
        return c * (1.06 - .2 * F.v)[..., None]
    def eye(F):
        r = np.hypot((F.u - .5) * 2, (F.v - .5) * 2); c = np.where((r < .95)[..., None], mix(col("ffd890"), col("ff7a1c"), r), col("12181a")); p = (np.abs(F.u - .5) < .13) & (r < .8); F.glow = np.where((r < .95) & ~p, 1.0, 0) if F.side else np.zeros_like(F.u); return np.where(p[..., None], col("140804"), c)
    def beak(F):
        c = mix(col("7e989a"), col("38484c"), np.clip(F.v * .9, 0, 1)); n = fbm(F.x * 1.4, F.y * 1.4, F.z * 1.4, 8); return rim(F, c * (.85 + .3 * n)[..., None], 1.12, .75)
    def maw(F):
        c = np.zeros(F.u.shape + (3,)) + col("3a1014"); t = ((F.i % 4) < 2) & (F.v < .45); return np.where((t & F.side)[..., None], col("e8e4cc"), c)
    # 뼈대: 짧고 굽은 몸통, 긴 팔, 개구리 같은 다리
    m.add("hips", None, (0, 11, 0), (0, 0, 0), (-3.4, -1.4, -2.1, 6.8, 3, 4.2, fu(1)))
    m.add("waist", "hips", (0, -1, 0), (0, 0, 0), (-3.5, -4.6, -2.3, 7, 5.2, 4.6, fu(2, 0, False)))
    m.add("chest", "waist", (0, -4, 0), (0, 0, 0), (-4.4, -6.6, -2.7, 8.8, 7.4, 5.4, fu(3, 0, False)), (-3.6, -.4, -2.95, 7.2, 3, 5.9, fu(4, 1.2, False)))
    m.add("head", "chest", (0, -6.2, -1.6), (0, 0, 0), (-1.5, -.9, -1.4, 3, 2.4, 2.8, sk(5)), (-3.3, -7.2, -3.4, 6.6, 6.8, 6.8, face), (-2.7, -8, -2.8, 5.4, 1, 5.6, sk(6, False)))
    m.add("beaku", "head", (0, -3.4, -3.2), (.14, 0, 0), (-2.1, -1.3, -2, 4.2, 2.3, 2.4, beak), (-1.3, -.8, -3.4, 2.6, 1.8, 1.6, beak), (-.6, .5, -3.7, 1.2, 1.2, .8, beak), (-1.75, .8, -1.8, 3.5, .5, 2, maw))
    m.add("jaw", "head", (0, -1.6, -2.8), (.1, 0, 0), (-1.8, 0, -2.6, 3.6, 1.2, 3, beak), (-1.5, -.45, -2.4, 3, .5, 2.4, maw))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("eye_" + n, "head", (s * 2.35, -4.9, -3.2), (0, s * -.42, 0), (-.85, -.75, -.5, 1.7, 1.5, 1, eye), (-1.25, -1.35, -.7, 2.5, .8, 1.3, sk(8, False)), (-1.15, .6, -.45, 2.3, .6, 1, sk(9, False)))
        m.add("fine_" + n, "head", (s * 3.2, -3.6, .6), (0, s * -.55, s * .1), (0 if s > 0 else 0, -2.6, 0, .1, 5.4, 4, lambda F, q=s: finh(FN, 4)(F)))
    m.add("crest", "head", (0, -7.6, .2), (0, 0, 0), (-.05, -3, -3, .1, 3.2, 6.6, finm(FN[0], FN[1], FN[2], 2, True, 6)))
    # 해초 머리카락: 옆 가닥은 얼굴을 비켜 늘어지고, 뒤쪽은 세 마디로 흔들린다
    for s, n in ((-1, "r"), (1, "l")):
        m.add("lock0_" + n, "head", (s * 3.3, -7.4, -2.4), (0, 0, s * -.07), (-.45, 0, -.8, .9, 11, 1.7, weed(1 + s)))
        m.add("lock1_" + n, "head", (s * 3.5, -7.6, -.2), (.05, 0, s * -.13), (-.4, 0, -1.3, .8, 13, 2.6, weed(4 + s, 3)))
    m.add("scalp", "head", (0, -7.6, .6), (0, 0, 0), (-3.6, -.7, -3.6, 7.2, 1.7, 6.6, weed(9, .9)))
    p, at = "head", (0, -6.8, 3.2)
    for i in range(3): m.add("hairb%d" % i, p, at, (.12 if i == 0 else 0, 0, 0), (-3.5 + .4 * i, 0, -.5, 7 - .8 * i, 5.6, 1.1, weed(12 + i, 3 if i == 2 else 0))); p, at = "hairb%d" % i, (0, 5.3, 0)
    # 아마우티: 목둘레 깃과 등의 커다란 주머니
    m.add("collar", "chest", (0, -6.2, -.2), (.12, 0, 0), (-5, -1.2, -3.4, 10, 2.4, 2, fu(6, .7, False)), (-5.2, -1.2, -1.8, 2.4, 2.4, 5, fu(7, .7, False)), (2.8, -1.2, -1.8, 2.4, 2.4, 5, fu(8, .7, False)))
    dark = solid(col("1a110b"), .1)
    m.add("pouch", "chest", (0, -5.6, 2.4), (.1, 0, 0), (-4.4, .2, 0, 8.8, 9.4, 4.4, fu(9)), (-3.6, 8.8, .4, 7.2, 2, 3.4, fu(10, 1.2)), (-3.7, -.05, .6, 7.4, .3, 3.2, dark), (-4.9, -1.2, 3.4, 9.8, 2.2, 1.7, fu(11, .5, False)), (-5, -1.1, -.2, 1.5, 2, 4.4, fu(12, .5, False)), (3.5, -1.1, -.2, 1.5, 2, 4.4, fu(13, .5, False)))
    # 밧줄 허리띠와 매듭
    m.add("belt", "waist", (0, -.7, 0), (0, 0, 0), (-3.9, -.6, -2.7, 7.8, 1.2, 5.4, rope), (.7, -.9, -3.3, 1.6, 1.6, .8, rope))
    m.add("knot", "belt", (1.5, .4, -3), (-.05, 0, -.08), (-1.7, -.7, -.3, 1.5, 2.6, .5, loop(RO)), (.2, -.7, -.3, 1.5, 2.6, .5, loop(RO)), (-.7, 0, -.2, .5, 6.4, .4, rope), (.2, 0, -.2, .5, 5, .4, rope), (-.95, 6, -.35, 1, 1.2, .8, fringe(*RO, 3)))
    # 치마 자락과 뒤로 끌리는 꼬리 자락
    m.add("skirtf", "hips", (0, .6, -2), (-.06, 0, 0), (-3.7, 0, -.5, 7.4, 6.4, 1, fu(14, 2)))
    for s, n in ((-1, "r"), (1, "l")): m.add("skirts_" + n, "hips", (s * 3.3, .6, 0), (0, 0, s * -.12), (-.5, 0, -2.4, 1, 5.6, 4.8, fu(15 + s, 2)))
    p, at = "hips", (0, .2, 2)
    for i in range(3): w = 7.4 - 1.5 * i; m.add("tailf%d" % i, p, at, ((.3, .28, .3)[i], 0, 0), (-w / 2, 0, -.5, w, 4.3, 1.1, fu(18 + i, 2.2 if i == 2 else 0))); p, at = "tailf%d" % i, (0, 4, 0)
    for s, sd, n in ((-1, "right", "r"), (1, "left", "l")):
        # 팔: 넓은 털 소매 → 마른 비늘 팔뚝 → 물갈퀴 손과 긴 손톱
        m.add(sd + "_arm", "chest", (s * 4.7, -5.2, -.2), (0, 0, 0), (-1.2, -1.2, -1.2, 2.4, 8.4, 2.4, sk(20)), (-2, -1.7, -2.1, 4, 5.6, 4.2, fu(21, 0, False)), (-2.5, 2.4, -2.5, 5, 4.6, 5, fu(22, 2)))
        m.add(sd + "_fore", sd + "_arm", (0, 7, 0), (0, 0, 0), (-1.05, -.4, -1.05, 2.1, 7.4, 2.1, sk(23)), (-1.3, -.9, -1.2, 2.6, 1.9, 2.5, sk(24)))
        m.add("fina_" + n, sd + "_fore", (0, 3.2, .8), (0, 0, 0), (-.05, -3, 0, .1, 6, 2.8, lambda F: finh(FN, 5)(F)))
        m.add(sd + "_hand", sd + "_fore", (0, 6.6, 0), (0, 0, 0), (-.7, 0, -1.5, 1.5, 2.2, 3, sk(25)))
        m.add("web_" + n, sd + "_hand", (0, 2, 0), (0, 0, 0), (-.05, -.2, -1.9, .1, 2.6, 3.8, finm(FN[0], FN[1], FN[2], 5, False, 3)))
        for k in range(4): a = (k - 1.5); m.add("fing%d%s" % (k, n), sd + "_hand", (0, 1.9, a * .9), (a * .16, 0, s * .1), (-.35, 0, -.35, .7, 2.6, .7, sk(26, False))); m.add("c_h%d%s" % (k, n), "fing%d%s" % (k, n), (0, 2.4, 0), (0, 0, s * .3), (-.25, 0, -.28, .5, 2.8 - .3 * abs(a), .56, CL))
        m.add("c_t" + n, sd + "_hand", (s * -.6, .5, -1.4), (-.5, 0, s * .5), (-.3, 0, -.3, .6, 2.6, .6, CL))
        # 다리: 개구리처럼 마른 허벅지·정강이, 물갈퀴 발
        m.add(sd + "_leg", "hips", (s * 2.1, .8, 0), (0, 0, 0), (-1.5, -.8, -1.7, 3, 6.8, 3.4, sk(27)))
        m.add(sd + "_shin", sd + "_leg", (0, 5.8, 0), (0, 0, 0), (-1.15, -.5, -1.2, 2.3, 5.6, 2.4, sk(28)), (-1.35, -1, -1.45, 2.7, 1.8, 2.7, sk(29)))
        m.add("finl_" + n, sd + "_shin", (0, 2.6, 1), (0, 0, 0), (-.05, -2.4, 0, .1, 4.8, 2.4, lambda F: finh(FN, 4)(F)))
        m.add(sd + "_foot", sd + "_shin", (0, 4.6, 0), (0, 0, 0), (-1.2, -.6, -1.4, 2.4, 2, 2.8, sk(30)), (-2.2, 1.15, -4.8, 4.4, .1, 4, webt(FN, 3)))
        for k in range(3): m.add("fingf%d%s" % (k, n), sd + "_foot", ((k - 1) * .8, .9, -1.2), (0, (1 - k) * .3, 0), (-.4, -.4, -3.2, .8, .9, 3.4, sk(31, False)), (-.25, -.2, -4.6, .5, .6, 1.6, claw(col("2e3438"), col("0c0e10"))))
    m.paint(); return m
def finh(FN, n):
    """옆면에 그리는 지느러미: 뒤(+z)로 뻗는다."""
    def f(F):
        if F.name not in ("east", "west"): F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        b = F.box; t = (F.z - b[2]) / b[5]; k = F.v * n; d = np.abs((k % 1) - .5) * 2; env = np.sin(np.pi * np.clip(F.v * .9 + .08, 0, 1)); F.a = np.where(t > env * (.6 + .4 * d), 0, 1); c = mix(FN[1], FN[0], .2 + .8 * t); return np.where((d > .7)[..., None], FN[2], c)
    return f
def webt(FN, n):
    """발의 물갈퀴 (위·아래 면)."""
    def f(F):
        if F.side: F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        b = F.box; t = 1 - (F.z - b[2]) / b[5]; x = np.abs((F.x - b[0]) / b[3] - .5) * 2; d = np.abs((F.u * n) % 1 - .5) * 2; F.a = np.where((x > .3 + .7 * t) | (t > .72 + .25 * (1 - d)), 0, 1); return mix(FN[1], FN[0], .3 + .6 * t)
    return f
def loop(RO):
    def f(F): r = np.hypot((F.u - .5) * 2, (F.v - .5) * 2); F.a = np.where((r > .55) & (r < 1.05), 1, 0) if F.name in ("north", "south") else np.zeros_like(F.u); return np.where((((F.i + F.j) // 2) % 2 == 0)[..., None], RO[0], RO[2])
    return f
def pickhead(c, hi, lo):
    """쇠 곡괭이 날: 위 모서리가 밝고 군데군데 이가 빠졌다."""
    return metal(c, hi, lo, None, 11, .8)
def kobold():
    """코볼트: 독일 광산 요정. 뾰족한 붉은 두건, 수염, 가죽 앞치마, 허리 등불, 등짐의 푸른 광석, 두 손보다 큰 쇠 곡괭이."""
    m = Model("kobold", "Kobold", 256, 128); SK = col("8d9a86"); SKD = col("5c6a5c"); RE = V3("a02c26", "5a1214", "d85a44"); TU = V3("5d5a46", "38362a", "8a866a"); LE = V3("6e4a2c", "3c2616", "a07448"); BE = V3("c8c4b4", "8c8878", "f2f0e4"); IR = V3("9aa2ae", "e2e8f0", "4e5560"); BL = V3("2f62d8", "16307a", "9ad0ff"); GO = V3("c8963c", "ffd98a", "7a5418")
    red = lambda s, trim=True: cloth(RE[0], RE[1], RE[2], 2.0, LE[2] if trim else None, .5, None, s); tu = lambda s: cloth(TU[0], TU[1], TU[2], 1.7, None, .5, None, s); lea = lambda s: metal(LE[0], LE[2], LE[1], None, s, .6); sk = lambda s=0: skin_(SK, s); br = lambda s, r=1.4: nob(hair(BE[0], BE[1], BE[2], s, r))
    def lamp(F):
        e = (F.edge < 2) | (F.i % 7 == 3); c = np.where(e[..., None], GO[2], mix(col("ffb040"), col("fff2b0"), 1 - np.hypot(F.u - .5, F.v - .5) * 1.6)); F.glow = np.where(e, 0, 1.0); return c
    def ore(F):
        cid, e = voronoi(F.x * 1.1 + 9, F.y * 1.1, F.z * 1.1, 4); c = mix(BL[0], BL[2], cid * 1.2 - .2); F.glow = np.clip(.35 + .65 * cid, 0, 1); return rim(F, c * (.75 + .4 * np.clip(e * 3, 0, 1))[..., None], 1.3, .7)
    m.add("hips", None, (0, 17, 0), (0, 0, 0), (-3.6, -1.6, -2.5, 7.2, 3, 5, tu(1)))
    m.add("waist", "hips", (0, -1, 0), (0, 0, 0), (-3.9, -3, -2.8, 7.8, 3.4, 5.6, tu(2)), (-4.1, -1, -3, 8.2, 1.4, 6, lea(3)), (-1.1, -1.2, -3.4, 2.2, 1.8, .7, metal(GO[0], GO[1], GO[2], None, 2)))
    m.add("chest", "waist", (0, -2.6, 0), (0, 0, 0), (-4.2, -5, -2.7, 8.4, 5.4, 5.4, tu(4)))
    m.add("head", "chest", (0, -4.8, -.4), (0, 0, 0), (-4.4, -8.4, -4.2, 8.8, 8.4, 8.2, hface(SK, col("b8b4a4"), col("ffc83a"), col("5a3a34"), .9, .75, None, None, 8.8, eyeglow=1.0, seed=5)))
    m.add("nose", "head", (0, -3.8, -4.1), (.12, 0, 0), (-.75, -1.3, -.9, 1.5, 1.8, 1.4, skin_(col("a07a6a"), 6)), (-1.15, -.1, -1.9, 2.3, 1.9, 2.2, skin_(col("b87c68"), 7)))
    m.add("browb", "head", (0, -6, -4.2), (0, 0, 0), (-3.5, -.5, -.6, 2.7, .9, 1, br(8, .3)), (.8, -.5, -.6, 2.7, .9, 1, br(9, .3)))
    m.add("beard", "head", (0, -1.9, -3.9), (-.06, 0, 0), (-3.9, 0, -.7, 7.8, 5, 1.5, br(10, 1.4)), (-2.6, .3, -1.3, 5.2, 6.8, 1.4, br(11, 1.8)), (-3.2, -.7, -1.1, 6.4, 1.4, 1.3, br(12, .6)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("ear_" + n, "head", (s * 4.3, -4.4, .2), (0, s * -.45, s * .28), (0 if s > 0 else -4.4, -1.4, -.4, 4.4, 2.6, .9, skin_(SK * .96, 13)), (4.2 if s > 0 else -6.4, -1, -.3, 2.2, 1.5, .7, skin_(SKD * 1.2, 14)))
    # 뾰족한 두건과 어깨 덮개
    m.add("hood", "head", (0, -6.4, 0), (0, 0, 0), (-4.9, -2.9, -4.6, 9.8, 3, 9.2, red(15)), (-4.9, 0, -.6, 9.8, 7, 5.2, red(16, False)), (-4.2, -4.4, -3.8, 8.4, 1.8, 7.8, red(17, False)))
    p_, at = "hood", (0, -4, .4)
    for i, (w, l, r) in enumerate(((6.4, 3, -.32), (4.4, 3, -.5), (2.6, 3.2, -.65))): m.add("tip%d" % i, p_, at, (r, 0, 0), (-w / 2, -l, -w / 2, w, l + .5, w, red(18 + i, False))); p_, at = "tip%d" % i, (0, -l + .2, 0)
    m.add("bell", "tip2", (0, -3.2, 0), (0, 0, 0), (-1, -1.4, -1, 2, 2, 2, metal(GO[0], GO[1], GO[2], None, 5)))
    m.add("cowl", "chest", (0, -5, 0), (0, 0, 0), (-5.6, -.7, -3.6, 11.2, 3.2, 7.2, nob(cloth(RE[0], RE[1], RE[2], 1.8, None, .5, None, 21, 1.0))))
    m.add("apron", "waist", (0, .3, -2.9), (-.05, 0, 0), (-3, 0, -.3, 6, 5, .6, nob(cloth(LE[0], LE[1], LE[2], 3.4, None, .5, None, 22, .6)))); m.add("tailp", "hips", (0, -.6, 2.6), (.1, 0, 0), (-3.4, 0, -.3, 6.8, 4.6, .6, nob(cloth(LE[0], LE[1], LE[2], 3.4, None, .5, None, 23, .8))))
    # 허리 등불
    m.add("lamp", "waist", (4.4, .2, -1.6), (0, 0, 0), (-.2, -.6, -.2, .4, 1.4, .4, solid(GO[2])), (-1.2, .7, -1.2, 2.4, .6, 2.4, metal(GO[0], GO[1], GO[2], None, 3)), (-1, 1.3, -1, 2, 2.3, 2, lamp), (-1.2, 3.5, -1.2, 2.4, .5, 2.4, metal(GO[0], GO[1], GO[2], None, 4)))
    # 등짐: 푸른 광석이 삐져나온 자루
    m.add("sack", "chest", (0, -2.4, 2.8), (.08, 0, 0), (-3.4, -.6, 0, 6.8, 6.4, 4, cloth(col("8a7448"), col("54442a"), col("b89c68"), 2.6, None, .5, None, 24)), (-2.8, -1.3, .5, 5.6, 1, 3, solid(col("4a3a22"))))
    for k, (x, z, rx, rz, h) in enumerate(((-1.7, 1.4, -.1, -.35, 2.6), (.2, 2.2, .3, .1, 3.2), (1.8, 1.5, -.15, .4, 2.4))): m.add("spk_o%d" % k, "sack", (x, -.9, z), (rx, .4 * k, rz), (-.8, -h, -.8, 1.6, h + .6, 1.6, ore))
    for s, sd, n in ((-1, "right", "r"), (1, "left", "l")):
        m.add(sd + "_arm", "chest", (s * 4.9, -3.8, 0), (0, 0, 0), (-1.5, -1.4, -1.6, 3, 5.2, 3.2, tu(25 + s)))
        m.add(sd + "_fore", sd + "_arm", (0, 3.6, 0), (0, 0, 0), (-1.25, -.4, -1.3, 2.5, 4, 2.6, sk(27)), (-1.75, -.7, -1.8, 3.5, 1.7, 3.6, tu(28)), (-1.45, 2.2, -1.5, 2.9, 1.2, 3, lea(29)))
        m.add(sd + "_hand", sd + "_fore", (0, 3.5, 0), (0, 0, 0), (-1.5, 0, -1.7, 3, 2.5, 3.4, sk(30)), (s * -1.7 - .5, .2, -1.3, 1, 1.6, 1.3, sk(31)))
        m.add(sd + "_leg", "hips", (s * 1.95, .4, 0), (0, 0, 0), (-1.6, -.5, -1.7, 3.2, 3.4, 3.4, cloth(col("4a4238"), col("2c2720"), col("6e6452"), 1.6, None, .5, None, 32)))
        m.add(sd + "_shin", sd + "_leg", (0, 2.6, 0), (0, 0, 0), (-1.45, -.3, -1.5, 2.9, 2.8, 3, lea(33)), (-1.75, -.2, -1.8, 3.5, .9, 3.6, cloth(LE[2], LE[0], BE[1], 1.2, None, .5, None, 34)))
        m.add(sd + "_foot", sd + "_shin", (0, 2.2, 0), (0, 0, 0), (-1.8, -.3, -1.8, 3.6, 2.1, 3.8, lea(35)), (-1.7, .3, -3.7, 3.4, 1.5, 2.1, lea(36)), (-1.2, -.5, -4.4, 2.4, 1.2, 1.4, lea(37)))
    # 쇠 곡괭이: 자루는 앞(-z)으로, 날은 위아래(y)로 활처럼 휜다. 손보다 훨씬 크다
    wood = bone(col("9a6c3c"), col("5e3d1e"), None, True, 3); st = lambda s: metal(IR[0], IR[1], IR[2], None, s, .9)
    m.add("pick", "right_hand", (0, 1.3, 2.4), (0, .42, .75), (-.7, -.7, -11, 1.4, 1.4, 16, lambda F: rim(F, mix(col("5e3d1e"), col("a87844"), noise(F.x * 3, F.y * 3, F.z * .6, 3)), 1.15, .75)), (-.95, -.95, 3.6, 1.9, 1.9, 1.6, lea(38)), (-1.3, -1.9, -12.4, 2.6, 3.8, 3, st(39)))
    for s, n in ((-1, "u"), (1, "d")):
        q, at = "pick", (0, s * 1.6, -11)
        for i, (w, d, l, r) in enumerate(((2.1, 2.5, 3.1, .22), (1.7, 2, 2.9, .3), (1.1, 1.4, 2.5, .34))): m.add("pk%d_%s" % (i, n), q, at, (s * r, 0, 0), (-w / 2, 0 if s > 0 else -l, -d / 2, w, l, d, st(40 + i) if i < 2 else metal(IR[1], col("ffffff"), IR[0], None, 45, .4))); q, at = "pk%d_%s" % (i, n), (0, s * (l - .3), 0)
    m.paint(); return m
def skin_(c, seed=0):
    from humans import skinm
    return skinm(np.asarray(c), seed)
ALL = dict(qalupalik=qalupalik, kobold=kobold)
def kidle(m):
    P = {"waist": {"rot": (.06, 0, 0)}, "head": {"rot": (-.04, 0, 0)}, "right_arm": {"rot": (-.4, 0, .42)}, "right_fore": {"rot": (-.8, 0, 0)}, "left_arm": {"rot": (.1, 0, -.22)}, "left_fore": {"rot": (-.4, 0, 0)}}
    return P
def idle(m, dy=1.3, arms=((-.55, .3, -.75), (-.35, .26, -.6)), tz=(-1.4, 1.2), lean=.55, side=.3, head=.0):
    P = {"hips": {"at": (0, dy, 0)}, "waist": {"rot": (lean * .45, 0, 0)}, "chest": {"rot": (lean * .55, 0, 0)}, "head": {"rot": (-lean * .8 + head, 0, 0)}}
    for i, (sd, s) in enumerate((("right", 1), ("left", -1))):
        x, o, e = arms[i]; P[sd + "_arm"] = {"rot": (x, 0, s * o)}; P[sd + "_fore"] = {"rot": (e, 0, 0)}
        hy = m.parts["hips"]["at"][1] + dy + .8; ank = 24 - 11 - .8 - 5.8 - 4.6; u, l = ik(tz[i], 24 - ank - hy, 5.8, 4.6, -1); P[sd + "_leg"] = {"rot": (u, 0, s * side)}; P[sd + "_shin"] = {"rot": (l, 0, 0)}; P[sd + "_foot"] = {"rot": (-u - l, 0, -s * side)}
    return P
if __name__ == "__main__":
    n = sys.argv[2] if len(sys.argv) > 2 else "qalupalik"; m = ALL[n](); P = idle(m) if n == "qalupalik" else kidle(m); a = dict(scale=17, size=(560, 680), center=(0, 7, 0) if n == "qalupalik" else (0, 8, -2))
    sheet([render(m, P, yaw=y, pitch=p, **a) for y, p in ((30, 8), (0, 5), (90, 5), (205, 12))], sys.argv[1])
    print(m.used)
