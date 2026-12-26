"""거대 독충 일곱(지네·구렁이·두꺼비·말벌·전갈·나방·독거미)과 고독(금잠고)·항아리 (2026-12-26 사용자 요청).
부위에 적힌 각도가 곧 쉬는 자세이고, 움직임(vermin/client/*Model)은 거기에 더한다."""
import sys
from rig import *
from beasts import V3
from humans import claw_y

def shell(P, seed=0, gloss=.55, spot=None, band=None):
    """딱딱하고 반들거리는 껍데기: 위쪽 빛줄기, 어두운 마디 끝, 잔 점. band(F) → (자리, 색)."""
    b, l, h = P
    def f(F):
        n = fbm(F.x * .9 + 3, F.y * .9, F.z * .9, seed); c = mix(l, b, .35 + .9 * n)
        g = np.clip(1 - np.abs(F.u - .36) * 5.5, 0, 1) * (1 if F.name == "top" else .5) * gloss * (np.clip(1 - np.abs(F.v - .4) * 1.5, .2, 1)); c = mix(c, h, g)
        if F.side: c = c * (1.1 - .38 * F.v)[..., None]
        if F.name == "bottom": c = c * .7
        if band is not None: m, bc = band(F); c = np.where(m[..., None], np.asarray(bc) * (.85 + .3 * n)[..., None], c)
        if spot is not None: s_ = hsh(F.i // 2, F.j // 2, F.i * 0 + seed) > .94; c = np.where(s_[..., None], spot, c)
        return rim(F, c, 1.16, .66)
    return f
def hairy(P, seed=0, tip=0.0, mark=None, mc=None): return pelt(*P, seed, mark, mc, tip=tip)
def leg(m, n, par, at, s, yaw, up, down, l1, l2, th, mat, mat2=None, l3=0, d3=0.0, foot=None):
    """마디 다리: 허벅지는 위로, 정강이는 아래로. n → n, n+'b', n+'c'."""
    X = lambda l: 0 if s > 0 else -l
    m.add(n, par, at, (0, s * yaw, -s * up), (X(l1), -th / 2, -th / 2, l1, th, th, mat)); t2 = th * .78
    m.add(n + "b", n, (s * (l1 - .2), 0, 0), (0, 0, s * down), (X(l2), -t2 / 2, -t2 / 2, l2, t2, t2, mat2 or mat))
    if l3: t3 = th * .55; m.add(n + "c", n + "b", (s * (l2 - .2), 0, 0), (0, 0, s * d3), (X(l3), -t3 / 2, -t3 / 2, l3, t3, t3, foot or mat2 or mat))
def gem_eye(c, dark, glow=.8):
    def f(F): r = np.hypot((F.u - .38) * 1.6, (F.v - .32) * 1.6); k = np.clip(1 - r, 0, 1); hx = ((F.i // 2 + F.j // 2) % 2) * .12; F.glow = np.full(F.u.shape, glow * .6); return rim(F, mix(dark, c, .3 + k + hx), 1.1, .7)
    return f
def wingm(base, vein, edge, s, seed=0, net=2.2, round_=.8, dither=True):
    """곤충 날개: 위·아래 면에 그물 시맥, 막은 점점이 뚫려 비쳐 보인다."""
    def f(F):
        if F.side: F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        b = F.box; t = (F.x - b[0]) / b[3]; t = t if s > 0 else 1 - t; z = (F.z - b[2]) / b[5]; w = np.where(t < .12, .35 + t * 3, np.sqrt(np.clip(1 - ((t - .55) / .5) ** 2 * round_, 0, 1))); ins = np.abs(z - .5) * 2 < w
        cid, e = voronoi(F.x / net + 9, F.z * 0, F.z / net + 4, seed); v = (e < .1) | (np.abs(z - .22 - t * .06) < .05) | (np.abs(z - .5 + t * .1) < .035); rimm = np.abs(z - .5) * 2 > w - .12
        c = np.where((v | rimm)[..., None], vein, mix(base, edge, t)); F.a = np.where(ins & (v | rimm | (((F.i + F.j) % 2 == 0) if dither else True)), 1, 0); return c
    return f

# ================================================================= 1 지네: 검붉은 등판, 주황 다리, 큰 독턱
def centipede():
    m = Model("giant_centipede", "GiantCentipede", 256, 128); BK = V3("3a1418", "16070a", "a85a4c"); RD = V3("b0301c", "5c1008", "ff9a5c"); OR = V3("e07a24", "8a3a0c", "ffc878"); bel = shell(V3("b8863c", "6a4418", "e8c878"), 3, .2)
    m.part("mid", None, (0, 20.6, 0))
    def seg(n, par, at, rot, w, i, sg):
        m.add(n, par, at, rot, (-w / 2, -1.7, 0 if sg > 0 else -4, w, 2.9, 4, shell(BK, i, .6)), (-w / 2 - .4, -2.1, .3 if sg > 0 else -3.9, w + .8, 1.3, 3.5, shell(BK, i + 20, .9, band=lambda F: ((F.z - F.box[2] > 2.9) & (F.name == "top"), col("7a2418")))), (-w / 2 + .6, 1, .2 if sg > 0 else -3.8, w - 1.2, .7, 3.6, bel))
        for s, q in ((-1, "r"), (1, "l")): leg(m, "lg_%s_%s" % (n, q), n, (s * (w / 2 - .4), .4, 2 * sg), s, .12 * sg, .5, 1.35, 3.6, 4.6, 1.05, shell(OR, i), shell(OR, i + 1), 1.8, .3, shell(V3("5c1008", "2a0604", "a03018"), i))
    p, at = "mid", (0, 0, 0)
    for i in range(6): seg("bk%d" % i, p, at, (0, 0, 0), 7 - .35 * i, i, 1); p, at = "bk%d" % i, (0, 0, 3.8)
    for s, q in ((-1, "r"), (1, "l")): leg(m, "tl_" + q, p, (s * 1.6, .1, 3.7), s, 0, 0, 0, .1, .1, .1, shell(RD)); m.add("trail0_" + q, p, (s * 1.7, -.2, 3.6), (.25, s * .35, 0), (-.6, -.6, 0, 1.2, 1.2, 5, shell(RD, 5))); m.add("trail1_" + q, "trail0_" + q, (0, 0, 4.8), (-.45, s * .1, 0), (-.4, -.4, 0, .8, .8, 5, shell(OR, 6)))
    p, at = "mid", (0, 0, 0)
    for i in range(4): seg("fr%d" % i, p, at, (0, 0, 0), 7 - .2 * i, i + 9, -1); p, at = "fr%d" % i, (0, 0, -3.8)
    m.add("head", p, at, (0, 0, 0), (-3.3, -1.9, -4.6, 6.6, 3.2, 4.8, shell(RD, 7, .9)), (-2.6, -2.2, -4, 5.2, .7, 3.6, shell(RD, 8, 1)), (-2.4, .9, -4.8, 4.8, .9, 4, shell(BK, 9)))
    for s, q in ((-1, "r"), (1, "l")):
        m.add("jaw_" + q, "head", (s * 2.9, .7, -2), (0, s * -.12, 0), (-.95 if s < 0 else -.95, -.95, -3.6, 1.9, 1.9, 4, shell(RD, 10, .8))); m.add("jawt_" + q, "jaw_" + q, (0, .1, -3.3), (0, s * .75, 0), (-.6, -.6, -3.4, 1.2, 1.2, 3.6, claw(col("4a100a"), col("0c0506")))); m.add("eyeb_" + q, "head", (s * 2.5, -1.6, -3.6), (0, 0, 0), (-.7, -.6, -.7, 1.4, 1.2, 1.4, gem_eye(col("ffd040"), col("6a2a08"))))
        a = "head"; at2 = (s * 1.4, -1.6, -4.3); r = (-.35, s * -.45, 0)
        for k in range(3): n = "ant%d_%s" % (k, q); m.add(n, a, at2, r, (-.4 + .08 * k, -.4 + .08 * k, -4.2, .8 - .16 * k, .8 - .16 * k, 4.4, shell(OR if k < 2 else RD, 11 + k))); a, at2, r = n, (0, 0, -4), (.22, s * -.18, 0)
    m.paint(); return m
# ================================================================= 2 구렁이
def serpent():
    m = Model("giant_serpent", "GiantSerpent", 256, 128); G = V3("6e6a34", "2c2a14", "c4b85c"); BEL = (col("e0cc8a"), col("8c7638"))
    def sc(s, w):
        g = scale_mat(G[0], G[1], G[2], 5, 4, None, None, 0, s)
        def f(F):
            c = g(F)
            if F.name == "top" or F.side:
                a = np.abs(F.x) if F.name == "top" else np.full(F.u.shape, w / 2) + (F.y - F.box[1]) * .9; d = np.abs(((F.z + 40) % 5.8) / 5.8 - .5) * 2; q = a / (w * .95) + d; c = np.where((q < .72)[..., None], c * np.array([.38, .32, .3]), c); c = np.where(((q >= .72) & (q < .9))[..., None], mix(c, col("f0d870"), .6), c)
            if F.name == "bottom" or (F.side and False): c = plates(*BEL, 1.5)(F)
            if F.side: c = np.where((F.v > .78)[..., None], plates(*BEL, 1.5)(F), c)
            return c
        return f
    body = lambda s, w, h, l, sg: [(-w / 2, -h, 0 if sg > 0 else -l, w, h, l, sc(s, w)), (-w / 2 + .9, -h - .55, .2 if sg > 0 else -l + .2, w - 1.8, .7, l - .4, sc(s + 1, w))]
    m.part("mid", None, (0, 24, 2)); p, at = "mid", (0, 0, 0)
    for i in range(7): w = (7, 7, 6.6, 6, 5, 3.8, 2.6)[i]; m.add("bk%d" % i, p, at, (0, (.55, -.5, -.65, -.45, .5, .6, .5)[i], 0), *body(i, w, w * .86, 6.4, 1)); p, at = "bk%d" % i, (0, 0, 6)
    m.add("tipt", p, (0, -.4, 6), (0, .3, 0), (-.8, -1.4, 0, 1.6, 1.4, 5, sc(9, 2)))
    p, at = "mid", (0, 0, 0)
    for i, rx in enumerate((-.35, -.5, .15, .45)): w = (7, 6.6, 6, 5.4)[i]; m.add("fr%d" % i, p, at if i else (0, 0, .4), (rx, 0, 0), *body(i + 11, w, w * .86, 5.2, -1), (-w / 2 + .35, -w * .86 + .25, -.6, w - .7, w * .86 - .5, 2.6, sc(i + 40, w))); p, at = "fr%d" % i, (0, 0, -4.8)
    m.add("head", p, (0, -2.4, -4.6), (.25, 0, 0), (-3.6, -2.5, -5, 7.2, 3.4, 5.6, sc(20, 7)), (-2.7, -2, -8.4, 5.4, 2.6, 3.8, sc(21, 6)), (-2.3, .5, -8, 4.6, .3, 7, solid(col("8a3038"))), (-3.2, -3, -4.4, 6.4, .8, 3.4, sc(22, 7)))
    m.add("jaw", "head", (0, .8, .2), (.06, 0, 0), (-3.1, 0, -5, 6.2, 1.5, 5, sc(23, 6)), (-2.3, 0, -8, 4.6, 1.2, 3.2, sc(24, 5)), (-2, -.2, -7.6, 4, .3, 7, solid(col("c85a62"))))
    for s, q in ((-1, "r"), (1, "l")): m.add("eyes_" + q, "head", (s * 3.1, -1.5, -4.2), (0, s * -.3, 0), (-.8, -.9, -.9, 1.6, 1.7, 1.8, eyem(col("ffb020"), col("ffe890"), col("100804"))), (-1, -1.5, -1.2, 2, .8, 2.4, sc(25, 6))); m.add("fang_" + q, "head", (s * 1.7, .6, -7.4), (.12, 0, 0), (-.35, 0, -.35, .7, 2.6, .7, claw_y(col("e8e0c8"), col("ffffff"))))
    m.add("tongue", "head", (0, .7, -7.6), (.05, 0, 0), (-.4, 0, -4, .8, .25, 4.4, solid(col("d02840"))), (-.9, 0, -5.6, .5, .25, 1.9, solid(col("d02840"))), (.4, 0, -5.6, .5, .25, 1.9, solid(col("d02840"))))
    m.paint(); return m
# ================================================================= 3 두꺼비
def wart(P, seed=0, belly=None, glow=True):
    b, l, h = P
    def f(F):
        n = fbm(F.x * .7 + 5, F.y * .7, F.z * .7, seed); c = mix(l, b, .2 + 1.1 * n); bl = fbm(F.x * .28, F.y * .28, F.z * .28, seed + 3) > .55; c = np.where(bl[..., None], c * np.array([.62, .7, .55]), c)
        cid, e = voronoi(F.x / 1.7 + 20, F.y / 1.7 + 20, F.z / 1.7 + 20, seed + 5); w = (cid > .5) & (e > .3); wc = (cid > .5) & (e > .62); c = np.where(w[..., None], h, c); c = np.where(((cid > .5) & (e > .2) & (e <= .3))[..., None], l * .8, c); c = np.where((wc & (cid > .82))[..., None], col("d8e85a"), c); F.glow = np.where(wc & (cid > .82) & glow, .5, 0)
        if belly is not None and F.side: c = mix(c, belly, np.clip((F.v - .62) * 4, 0, .9))
        if belly is not None and F.name == "bottom": c = np.asarray(belly) * (.8 + .3 * n)[..., None]
        return rim(F, c, 1.08, .78)
    return f
def toad():
    m = Model("giant_toad", "GiantToad", 256, 128); P = V3("6c6a3a", "2e3018", "a89c58"); BE = col("c8bc84"); w = lambda s: wart(P, s, BE)
    m.add("body", None, (0, 17.6, 1), (-.22, 0, 0), (-6.6, -5, -6.4, 13.2, 9, 13.4, w(1)), (-5.4, -6.4, -4.6, 10.8, 2, 10.4, w(2)), (-7.4, -2.6, -4, 14.8, 6, 9.6, w(3)))
    m.add("throat", "body", (0, 2.6, -5.6), (.2, 0, 0), (-4.4, -1.8, -2.2, 8.8, 4, 4, lambda F: rim(F, mix(BE * .8, BE * 1.08, fbm(F.x, F.y, F.z, 4)), 1.05, .8)))
    m.add("head", "body", (0, -1.6, -5.6), (.18, 0, 0), (-5.8, -3.4, -5.6, 11.6, 4.4, 6.4, w(5)), (-4.4, -2.6, -7.2, 8.8, 3.4, 2, w(6)), (-5, .7, -6.6, 10, .4, 6.4, solid(col("7a2c34"))))
    m.add("jaw", "head", (0, 1, -.2), (.04, 0, 0), (-5.6, 0, -5.4, 11.2, 1.9, 5.8, w(7)), (-4.2, 0, -7, 8.4, 1.6, 2, w(8)), (-4.8, -.2, -6.4, 9.6, .3, 6, solid(col("a84a52"))))
    for s, q in ((-1, "r"), (1, "l")):
        def eye(F):
            r = np.hypot((F.u - .5) * 2, (F.v - .5) * 2); c = mix(col("ffe070"), col("c87a10"), r); p = (np.abs(F.v - .5) < .17) & (np.abs(F.u - .5) < .36); F.glow = np.where(p, 0, .75) if F.name in ("north", "east", "west") else 0 * F.u; return np.where(p[..., None], col("100a04"), c)
        m.add("eyet_" + q, "head", (s * 4, -3.2, -2.8), (0, s * -.35, s * .12), (-1.6, -2.2, -1.6, 3.2, 2.8, 3.2, eye), (-1.9, -2.8, -1.7, 3.8, 1.2, 3.8, w(9)), (-1.9, -.2, -1.8, 3.8, 1, 3.8, w(10)))
        m.add("gland_" + q, "body", (s * 5, -4.6, -3.2), (0, s * .2, s * .35), (-1.6, -1.6, -2.4, 3.2, 2.6, 6.4, wart(V3("8a7c3c", "4a4018", "d8c868"), 11)))
        m.add("arm_" + q, "body", (s * 6, 1.4, -4.2), (-.1, 0, s * -.35), (-1.7, -1, -1.8, 3.4, 5, 3.6, w(12))); m.add("fore_" + q, "arm_" + q, (0, 3.4, 0), (.3, 0, s * .55), (-1.4, -.4, -1.5, 2.8, 3.4, 3, w(13))); 
        for k in range(4): m.add("fing_%d%s" % (k, q), "fore_" + q, (0, 2.7, -.6), (0, (k - 1.5) * -.42, 0), (-.5, -.3, -3.6, 1, .9, 3.8, w(14)), (-.7, -.35, -4.2, 1.4, 1, 1.2, solid(col("a89c58"))))
        m.add("thigh_" + q, "body", (s * 6.2, .4, 4.2), (.22, s * -.35, 0), (-2.2, -2.4, -6, 4.4, 5, 8, w(15)), (-1.9, 1.6, -4.4, 3.8, 2.4, 6.6, w(16)))
        m.add("foot_" + q, "thigh_" + q, (s * .6, 4, 1.6), (0, s * -.25, 0), (-1.5, -.6, -5, 3, 1.5, 6.4, w(17)))
        for k in range(4): m.add("fing_h%d%s" % (k, q), "foot_" + q, ((k - 1.5) * .8, .5, -4.6), (0, (1.5 - k) * .28, 0), (-.5, -.3, -3.4, 1, .8, 3.6, w(18)))
        m.add("fingw" + q, "foot_" + q, (0, .6, -4.4), (0, 0, 0), (-2.4, 0, -3, 4.8, .1, 3, lambda F: np.zeros(F.u.shape + (3,)) + col("8a8048")))
    m.add("tongue", "head", (0, .7, -6), (0, 0, 0), (-1.1, -.2, -1, 2.2, .6, 1, solid(col("e0606c"))))
    m.paint(); return m
# ================================================================= 4 말벌
def wasp():
    m = Model("giant_wasp", "GiantWasp", 256, 128); Y = V3("f0a818", "9a5a08", "ffe48a"); B = V3("241a14", "0a0706", "7a6450"); st = lambda s, d=.5: shell(Y, s, .7, band=lambda F: (((F.z - F.box[2]) / F.box[5] > d) & (F.name != "bottom") | (np.abs(F.x) < .5) & (F.name == "top"), B[0]))
    m.add("thorax", None, (0, 16, 0), (0, 0, 0), (-2.8, -2.8, -3, 5.6, 5.4, 6, hairy(V3("3a2a1c", "160e08", "a07a38"), 1)), (-2.2, -3.3, -2.2, 4.4, .8, 4.4, shell(B, 2, .8)), (-3.1, -1.6, -1.6, 6.2, 2, 2.6, shell(Y, 3, .7)))
    m.add("head", "thorax", (0, -.4, -3), (.1, 0, 0), (-2.7, -2.6, -3.4, 5.4, 5, 3.6, shell(Y, 4, .7)), (-1.4, -2.9, -3.1, 2.8, 1, 2.8, shell(B, 5, .8)), (-1.6, 1.2, -3.9, 3.2, 1.6, 1.4, shell(Y, 6)))
    for s, q in ((-1, "r"), (1, "l")):
        m.add("eye_" + q, "head", (s * 2.4, -.6, -2), (0, 0, s * .18), (-1, -1.8, -1.6, 2, 3.8, 2.8, gem_eye(col("b8401c"), col("2c0806"), .5)))
        m.add("mand_" + q, "head", (s * 1.2, 2.2, -3.4), (.2, 0, s * -.1), (-.7, -.3, -.8, 1.4, 2.4, 1.3, claw_y(col("8a4a10"), col("140a06"))))
        m.add("ant0_" + q, "head", (s * .9, -2, -3.2), (-.6, s * -.4, 0), (-.35, -.35, -2.8, .7, .7, 3, shell(Y, 7))); m.add("ant1_" + q, "ant0_" + q, (0, 0, -2.7), (1, s * -.2, 0), (-.35, -.35, -4.4, .7, .7, 4.6, shell(B, 8)))
        X = lambda l: 0 if s > 0 else -l
        m.add("wingf_" + q, "thorax", (s * 1.8, -2.8, -.8), (0, s * -.42, 0), (X(13), -.05, -2, 13, .1, 5.4, wingm(col("e0a850"), col("5a3010"), col("ffe0a0"), s, 3))); m.add("wingb_" + q, "thorax", (s * 1.8, -2.6, 1), (0, s * -.75, 0), (X(9), -.05, -1.4, 9, .1, 4, wingm(col("e0a850"), col("5a3010"), col("ffe0a0"), s, 4)))
        for k in range(3): leg(m, "lg%d_%s" % (k, q), "thorax", (s * 2.2, 2, -1.8 + 1.8 * k), s, (.5, 0, -.5)[k], -.35, .75, 3, 3.6, .9, shell(B, 9), shell(Y, 10), 3, .3, shell(B, 11))
    m.add("waist", "thorax", (0, .2, 2.8), (-.1, 0, 0), (-.8, -.8, 0, 1.6, 1.6, 2, shell(B, 12)))
    p, at, r = "waist", (0, 0, 1.6), (-.12, 0, 0)
    for i, (w, l) in enumerate(((4.2, 3), (5.6, 3.4), (5, 3.2), (3.4, 3))): m.add("ab%d" % i, p, at, r, (-w / 2, -w / 2 + .1, 0, w, w - .2, l, st(13 + i, .52)), (-w / 2 + .6, -w / 2 - .4, .1, w - 1.2, .8, l - .4, st(17 + i, .52))); p, at, r = "ab%d" % i, (0, 0, l - .2), (-.2, 0, 0)
    m.add("sting", p, at, (-.15, 0, 0), (-.7, -.7, -.2, 1.4, 1.4, 1.6, shell(B, 21)), (-.32, -.32, 1.2, .64, .64, 4.4, horn_z(col("4a2a10"), col("1c0e06"), col("f0ffb0"), 1)))
    m.paint(); return m
# ================================================================= 5 전갈
def scorpion():
    m = Model("giant_scorpion", "GiantScorpion", 256, 128); S = V3("a86a2a", "4c2a0e", "f0c06a"); D = V3("5c3214", "2a1408", "c08038"); K = V3("2a1a14", "0e0806", "8a6a4a"); sh = lambda s, g=.7: shell(S, s, g, col("3c200c")); dk = lambda s: shell(D, s, .7)
    m.add("body", None, (0, 19, -2), (0, 0, 0), (-4.2, -2.2, -5.6, 8.4, 4, 6, sh(1)), (-3.2, -2.7, -4.8, 6.4, .8, 4.8, sh(2, 1)), (-3.4, 1.4, -5, 6.8, .8, 5.4, shell(V3("d0a058", "8a5a20", "f0d090"), 3, .2)), (-1, -3.2, -3.4, .9, .9, .9, gem_eye(col("ff5a20"), col("300804"))), (.1, -3.2, -3.4, .9, .9, .9, gem_eye(col("ff5a20"), col("300804"))), (-3.3, -2.1, -5.9, 1, .7, .6, gem_eye(col("ff5a20"), col("300804"))), (2.3, -2.1, -5.9, 1, .7, .6, gem_eye(col("ff5a20"), col("300804"))))
    p, at = "body", (0, 0, .2)
    for i in range(5): w = (9, 9.2, 8.6, 7.4, 5.6)[i]; m.add("ab%d" % i, p, at, (0, 0, 0), (-w / 2, -2.1, 0, w, 3.8, 2.5, sh(4 + i)), (-w / 2 - .2, -2.6, .5, w + .4, 1.2, 1.9, dk(9 + i))); p, at = "ab%d" % i, (0, 0, 2.3)
    r = .55
    for i in range(5): w = 3.6 - .22 * i; m.add("tl%d" % i, p, (0, -.6, 2.2) if i == 0 else (0, 0, 3.7), (r if i == 0 else (.5, .55, .6, .62)[i - 1], 0, 0), (-w / 2, -w / 2, 0, w, w, 4, sh(15 + i)), (-w / 2 - .15, -w / 2 - .35, .3, .8, .8, 3.4, dk(20 + i)), (w / 2 - .65, -w / 2 - .35, .3, .8, .8, 3.4, dk(25 + i))); p = "tl%d" % i
    m.add("telson", p, (0, 0, 3.7), (.55, 0, 0), (-2, -2.2, 0, 4, 4.2, 4.4, shell(V3("7a3a14", "341406", "ff9a48"), 30, .9, col("c8f050")))); m.add("sting", "telson", (0, -.6, 4), (.5, 0, 0), (-.7, -.7, 0, 1.4, 1.4, 2.6, dk(31)), (-.36, -.5, 2.4, .72, .8, 2.6, horn_z(col("1c0e08"), col("0a0504"), col("c8ff60"), 2)))
    for s, q in ((-1, "r"), (1, "l")):
        X = lambda l, o=0: o if s > 0 else -l - o
        m.add("chel_" + q, "body", (s * 1.3, .4, -5.4), (.1, 0, 0), (-.9, -.9, -1.8, 1.8, 1.8, 2, sh(32)), (-.5, .6, -2.4, .9, 1.2, .9, claw_y(col("4c2a0e"), col("120804"))))
        m.add("arm_" + q, "body", (s * 3.6, 0, -4.6), (0, s * .95, -s * .12), (X(5), -1, -1, 5, 2, 2, sh(33))); m.add("fore_" + q, "arm_" + q, (s * 4.7, 0, 0), (0, s * 1.05, 0), (X(4.6), -1.3, -1.3, 4.6, 2.6, 2.6, sh(34)))
        m.add("claw_" + q, "fore_" + q, (s * 4.4, 0, 0), (0, s * -.55, 0), (X(4.6), -1.9, -2.2, 4.6, 3.8, 4.4, sh(35, .9)), (X(5.4, 4.2), -1, -2.1, 5.4, 2, 1.7, dk(36)), (X(1.6, 9.2), -.7, -1.7, 1.6, 1.4, 1.3, shell(K, 37))); m.add("nip_" + q, "claw_" + q, (s * 4.2, 0, 1.4), (0, s * -.12, 0), (X(5), -.9, -.7, 5, 1.8, 1.5, dk(38)), (X(1.5, 4.7), -.6, -.6, 1.5, 1.2, 1.1, shell(K, 39)))
        for k in range(4): leg(m, "lg%d_%s" % (k, q), ("body", "body", "ab0", "ab1")[k], (s * 3.8, .8, (-2.8, -.4, .8, .8)[k]), s, (.55, .15, -.2, -.55)[k], .55, 1.35, 5, 5.6, 1.3, sh(40 + k), dk(44 + k), 2.4, .15, shell(K, 48))
    m.paint(); return m
# ================================================================= 6 나방
def mothwing(s, hind=False):
    A, B_, C_, E = col("8a4a24"), col("d8a860"), col("f4e6c0"), col("3a1c10")
    def f(F):
        if F.side: F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        b = F.box; t = (F.x - b[0]) / b[3]; t = t if s > 0 else 1 - t; z = (F.z - b[2]) / b[5]; n = fbm(F.x * .7, F.z * .7, F.z * 0, 3)
        if hind: r = np.hypot((t - .42) / .56, (z - .45) / .52); ins = (r < 1 + .05 * np.sin(12 * np.arctan2(z - .45, t - .42))); ex, ez, rr = .55, .5, .17
        else: ins = (z > .5 - .5 * np.sqrt(np.clip(t * 1.6, 0, 1)) + .16 * np.clip(t - .6, 0, 1)) & (z < .42 + .58 * np.sin(np.clip(t * 1.25 + .12, 0, 1.45)) - .5 * np.clip(t - .78, 0, 1) - .03 * np.sin(t * 34)); r = np.clip(t * .75 + np.abs(z - .45) * .5, 0, 1); ex, ez, rr = .6, .48, .13
        c = mix(A, B_, n * 1.5 - .15); w1 = np.abs(t + .12 * np.sin(z * 7) - .3) < .035; w2 = np.abs(t + .08 * np.sin(z * 9 + 1) - .82) < .03; c = np.where((w1 | w2)[..., None], C_, c); c = np.where((np.abs(t + .08 * np.sin(z * 9 + 1) - .87) < .025)[..., None], E, c); d = np.hypot((t - ex) * b[3], (z - ez) * b[5]) / (rr * b[3])
        for k, q in ((1.0, E), (.82, C_), (.6, col("c84a1c")), (.36, col("180a08")), (.13, col("f8f4ff"))): c = np.where((d < k)[..., None], q, c)
        v = (np.abs(((z - .4) / (t + .2) * 4) % 1 - .5) < .05) & (d > 1); c = np.where(v[..., None], c * .75, c); F.a = np.where(ins, 1, 0); F.glow = np.where((d < .13), .6, 0); return c * (.9 + .2 * n)[..., None]
    return f
def moth():
    m = Model("giant_moth", "GiantMoth", 256, 128); C_ = V3("d8c49a", "8a6c44", "fff2d4"); R = V3("9a5228", "5a2a12", "e0a060"); fu = lambda P, s, t=0: hairy(P, s, t)
    m.add("body", None, (0, 16, 0), (-.12, 0, 0), (-2.7, -2.6, -2.8, 5.4, 5, 5.6, fu(C_, 1)), (-3.1, -3, -3.4, 6.2, 3.6, 2.4, fu(C_, 2, .8)), (-2.2, -3, -.8, 4.4, 1, 3.4, fu(R, 3)))
    m.add("head", "body", (0, -.6, -3.2), (.15, 0, 0), (-1.9, -1.8, -2.4, 3.8, 3.4, 2.8, fu(R, 4)), (-1, -.4, -3, 2, 2, 1, fu(C_, 5, .6)), (-.3, 1.2, -3, .6, 2.2, .6, solid(col("3a1c10"))))
    for s, q in ((-1, "r"), (1, "l")):
        X = lambda l: 0 if s > 0 else -l
        m.add("eye_" + q, "head", (s * 1.8, -.4, -1.5), (0, 0, 0), (-.8, -1.1, -1, 1.6, 2.1, 2, gem_eye(col("40302a"), col("0a0608"), .9)))
        def feather(F, s=s):
            if F.side: F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
            b = F.box; t = 1 - (F.z - b[2]) / b[5]; x = np.abs((F.x - b[0]) / b[3] - .5) * 2; mid = x < .16; ln = np.sin(np.pi * np.clip(t * .9 + .06, 0, 1)) ** .6; F.a = np.where(mid | ((x < ln) & ((F.j + (x * 5).astype(int)) % 3 == 0)), 1, 0); return np.where(mid[..., None], col("5a2a12"), col("e8c890"))
        m.add("ant0_" + q, "head", (s * 1, -1.6, -1.8), (-.55, s * -.55, 0), (-1.9, -.05, -8, 3.8, .1, 8, feather))
        m.add("wingf_" + q, "body", (s * 2, -2.2, -1), (0, s * .12, 0), (X(16), -.05, -4.4, 16, .1, 11, mothwing(s))); m.add("wingb_" + q, "body", (s * 2, -1.9, 1.6), (0, s * -.4, 0), (X(11.5), -.05, -2, 11.5, .1, 10, mothwing(s, True)))
        for k in range(3): leg(m, "lg%d_%s" % (k, q), "body", (s * 1.8, 2, -1.8 + 1.5 * k), s, (.6, .1, -.4)[k], -.45, .6, 2.4, 3, .8, fu(R, 8), fu(C_, 9))
    p, at = "body", (0, .2, 2.4)
    for i, w in enumerate((4.8, 4.4, 3.8, 2.8)): m.add("ab%d" % i, p, at, (-.06, 0, 0), (-w / 2, -w / 2, 0, w, w, 2.8, fu(C_ if i % 2 == 0 else R, 10 + i, 0)), (-w / 2 - .2, -w / 2 - .2, 1.9, w + .4, w + .4, .7, fu(R, 14 + i))); p, at = "ab%d" % i, (0, 0, 2.5)
    m.paint(); return m
# ================================================================= 7 독거미
def spider():
    m = Model("giant_venom_spider", "GiantVenomSpider", 256, 128); K = V3("2c2230", "100a14", "7a5c80"); V_ = V3("5a2a78", "28103c", "b070e0"); GN = col("a8f040")
    def mark(F):
        c = pelt(*K, 3)(F)
        if F.name in ("top", "south"):
            y = (F.z - F.box[2]) / F.box[5] if F.name == "top" else F.v; x = np.abs(F.x) / (F.box[3] / 2); q = (np.abs(x - .32 - .2 * np.abs((y * 4) % 1 - .5) * 2) < .09) & (y > .1) & (y < .92) | (x < .1) & (np.abs((y * 5) % 1 - .5) < .28); c = np.where(q[..., None], GN * (.8 + .2 * hsh(F.i, F.j, F.i * 0))[..., None], c); F.glow = np.where(q, .75, 0)
        return c
    hp = lambda s, t=0: pelt(*K, s, tip=t)
    band = lambda s: (lambda F: np.where((((F.x / 2.1) % 1 < .3) & (F.name != "bottom"))[..., None], V_[2] * .8, pelt(*K, s)(F)))
    m.add("body", None, (0, 15.6, -2), (0, 0, 0), (-3.6, -2.4, -4.4, 7.2, 4.6, 7.6, hp(1)), (-2.8, -3.1, -3.6, 5.6, 1, 5.6, shell(V_, 2, .6)))
    m.add("abdomen", "body", (0, -.8, 3), (.2, 0, 0), (-1.1, -1, -.6, 2.2, 2, 1.6, hp(4)), (-4.8, -5.4, .6, 9.6, 8.6, 10, mark), (-3.8, -6.2, 1.8, 7.6, 1, 7.6, mark), (-5.5, -4, 2.2, 11, 5.8, 6.6, hp(5)), (-3.4, -4.2, 10.4, 6.8, 6, 1.2, mark), (-1, 1, 11, .8, .8, 1.6, hp(6)), (.2, 1, 11, .8, .8, 1.6, hp(7)))
    m.add("head", "body", (0, 0, -4), (.08, 0, 0), (-2.9, -2.3, -3.2, 5.8, 4.2, 3.6, hp(8)))
    for i, (x, y, r) in enumerate(((-.95, -1.1, 1.5), (.95, -1.1, 1.5), (-2.3, -1.4, .9), (2.3, -1.4, .9), (-.7, -2.3, .7), (.7, -2.3, .7), (-1.8, -2.4, .6), (1.8, -2.4, .6))): m.box("head", x - r / 2, y - r / 2, -3.55, r, r, .8, gem_eye(GN, col("1c3008"), 1.0))
    for s, q in ((-1, "r"), (1, "l")):
        m.add("chel_" + q, "head", (s * 1.35, 1, -2.8), (-.1, 0, 0), (-1.25, -.6, -1.5, 2.5, 3.6, 2.4, shell(V_, 9, .7))); m.add("venomf_" + q, "chel_" + q, (0, 2.7, -.6), (.2, 0, s * .12), (-.5, 0, -.5, 1, 3, 1, claw_y(col("2a1030"), col("c8ff50"))))
        m.add("palp_" + q, "head", (s * 2.6, .8, -2.4), (.1, s * -.25, 0), (-.7, -.7, -4, 1.4, 1.4, 4.4, hp(10))); m.add("palpb_" + q, "palp_" + q, (0, 0, -3.8), (.9, 0, 0), (-.6, -.6, -3, 1.2, 1.2, 3.2, hp(11)))
        for k in range(4): leg(m, "lg%d_%s" % (k, q), "body", (s * 3, .4, -2.6 + 1.6 * k), s, (.85, .3, -.25, -.8)[k], .75, 1.55, 7.2, 8, 1.7, hp(12 + k), band(16 + k), 7.4, .32, band(20 + k))
    m.paint(); return m
# ================================================================= 고독: 황금 누에(금잠고)에 일곱 독충이 섞였다 + 봉한 항아리
def octa(m, n, par, at, layers):
    """팔각 기둥을 쌓는다. layers: (아래에서 위로) (높이, 안반지름, 재질)."""
    m.part(n, par, at); m.part(n + "d", n, (0, 0, 0), (0, math.pi / 4, 0)); y = 0
    for q, (h, r, mat) in enumerate(layers):
        y -= h; a = r * .8284
        for p in (n, n + "d"): m.box(p, -r, y, -a / 2, 2 * r, h, a, mat); m.box(p, -a / 2, y + .001, -r, a, h, 2 * r, mat)
    return -y
def gu():
    m = Model("gu", "Gu", 256, 256); GD = V3("e6b030", "8c5410", "fff2a8"); CR = V3("f2dc94", "b08838", "fffbe0"); RD = V3("b0301c", "5c1008", "ff9a5c"); BK = V3("3a1418", "16070a", "a85a4c"); VE = col("a8f040"); SC_ = V3("8a5a20", "3c220a", "f0c06a")
    # ---- 항아리 (배율 2 로 그려 높이 약 2.6 블록)
    def onggi(seed, motif=0, crack=.0):
        def f(F):
            n = fbm(F.x * .5 + seed, F.y * .5, F.z * .5, 5); c = mix(col("3a2014"), col("7c4a2a"), n * 1.3 - .1); dr = noise(F.x * .8 + F.z * .8, F.y * 0, F.y * 0, 7); c = np.where((F.side & (F.v < dr * 1.1 - .15))[..., None], mix(c, col("24120a"), .55), c)
            g = np.clip(1 - np.abs(F.u - .3) * 6, 0, 1) * .4; c = mix(c, col("d8a078"), g)
            if motif and F.side:       # 벌레 무늬 띠
                a = (F.i % 14) - 6.5; b = F.j - F.H * .5; seg = (np.abs(b) < 1.6 + .8 * np.sin(F.i * .45)) ; lg = (np.abs(b) < 5.5) & (F.i % 4 == 0); eye = np.hypot(a, b) < 1.2; c = np.where((lg | seg)[..., None], col("d8a040"), c); c = np.where(eye[..., None], col("7a2414"), c); ed = (F.j < 2) | (F.j >= F.H - 2); c = np.where(ed[..., None], col("a87430"), c)
            if crack: cid, e = voronoi(F.x / 4 + seed, F.y / 4, F.z / 4, seed); q = (e < .03) & (noise(F.x * .2, F.y * .2, F.z * .2, seed) < crack); c = np.where(q[..., None], VE, c); F.glow = np.where(q, .85, 0)
            return rim(F, c, 1.08, .8)
        return f
    cl = lambda s: cloth(col("a02824"), col("581010"), col("d85a48"), 1.5, None, .5, None, s); rope = lambda F: rim(F, np.where((((F.i + F.j) // 2) % 3 == 0)[..., None], col("6a4e26"), np.where((((F.i + F.j) // 2) % 3 == 1)[..., None], col("e0c080"), col("b08c50"))), 1.05, .85)
    octa(m, "jar", None, (0, 24, 0), [(1.2, 5, onggi(1)), (2.4, 6.6, onggi(2, 0, .5)), (3, 7.7, onggi(3, 0, .55)), (3, 8, onggi(4, 1)), (2.6, 7.8, onggi(5, 0, .5)), (2, 6.8, onggi(6, 0, .45)), (1.2, 5.4, onggi(7)), (1.4, 4.4, onggi(8)), (1.2, 5.3, onggi(9))])
    rag = lambda F: (lambda c: (setattr(F, "a", np.where(F.side & ((1 - F.v) * F.H / K < 1.1 * np.abs(np.sin(F.u * 6.3))), 0, F.a)), c)[1])(cl(4)(F))
    octa(m, "lid", "jar", (0, -15.5, 0), [(2.4, 5.75, rag), (1.1, 5.3, cl(1)), (.9, 4.3, cl(2)), (.5, 2.6, cl(3))]); octa(m, "ropej", "jar", (0, -16.6, 0), [(.9, 5.95, rope)])
    def tal(F):
        c = np.zeros(F.u.shape + (3,)) + col("e8cc70"); c = c * (.88 + .2 * fbm(F.x * 2, F.y * 2, F.z, 3))[..., None]; x, y = F.i - F.W / 2 + .5, F.j; ax = np.abs(x); r = (y > 2) & (y < 5) & (ax < 4) & (y != 3) | (ax < 1) & (y > 4) & (y < 24) | (y % 5 == 1) & (y > 6) & (y < 22) & (ax < 4) | (np.abs(ax - 3.5) < .8) & (y > 11) & (y < 18) | (np.abs(x - 3 * np.sin(y * .9)) < 1) & (y > 21) & (y < 27)
        F.a = np.where((F.v > .93) & (F.i % 5 == 0), 0, 1); return np.where(r[..., None] if min(F.W, F.H) > 3 else np.zeros(F.u.shape + (1,), bool), col("b01c18"), c)
    for q in range(4): m.add("ta%d" % q, "jar", (0, 0, 0), (0, q * math.pi / 2 + .12 * (-1) ** q, 0)); m.add("tal%d" % q, "ta%d" % q, (.3 * (-1) ** q, -14.3, -6), (-.42, 0, .05 * (-1) ** q), (-1.6, 0, -.1, 3.2, 7.4, .12, tal))
    m.add("knotj", "jar", (4.6, -17, -3.8), (0, -.9, .1), (-1, -.8, -.6, 2, 1.8, 1.2, rope), (-.8, .6, -.3, .5, 4.6, .4, rope), (.3, .6, -.3, .5, 3.6, .4, rope))
    # ---- 몸: 살찐 황금 누에. 마디마다 말벌 줄, 등에 두꺼비 사마귀
    def silk(s, wart_=True, stripe=False):
        def f(F):
            n = fbm(F.x * .8, F.y * .8, F.z * .8, s); c = mix(GD[1], GD[0], .45 + .9 * n); t = (F.z - F.box[2]) / F.box[5]; r = np.sin(np.pi * np.clip(t, 0, 1)); c = mix(c * .7, c, np.clip(r * 2.2, 0, 1)); c = mix(c, GD[2], np.clip(1 - np.abs(F.u - .35) * 4, 0, 1) * .5 * r) if F.name in ("top",) else c
            if F.side: c = mix(c, CR[0], np.clip((F.v - .55) * 2.4, 0, .85))
            if F.name == "bottom": c = CR[1] * (.9 + .2 * n)[..., None]
            if stripe: c = np.where(((t > .62) & (F.name != "bottom"))[..., None], BK[0] * 1.1, c)
            if wart_ and F.name in ("top", "east", "west"): cid, e = voronoi(F.x / 1.9 + 9, F.y / 1.9, F.z / 1.9 + 3, s); w = (cid > .74) & (e > .35) & (F.v < .6); c = np.where(w[..., None], VE, c); F.glow = np.where(w, .7, 0)
            return rim(F, c, 1.1, .75)
        return f
    ld = lambda s: shell(BK, s, .6); lo = lambda s: shell(V3("e07a24", "8a3a0c", "ffc878"), s)
    def seg(n, par, at, rot, w, h, l, s, sg, stripe=False, legs=True):
        z = 0 if sg > 0 else -l; m.add(n, par, at, rot, (-w / 2, -h / 2, z, w, h, l, silk(s, True, stripe)), (-w / 2 + 1, -h / 2 - .9, z + .3, w - 2, 1.4, l - .6, silk(s + 30, True, stripe)), (-w / 2 - .8, -h / 2 + 1.4, z + .4, w + 1.6, h - 2.8, l - .8, silk(s + 60, True, stripe)))
        if legs:
            for sd, q in ((-1, "r"), (1, "l")): leg(m, "lg_%s_%s" % (n, q), n, (sd * (w / 2 + .3), h / 2 - 1.8, sg * l / 2), sd, 0, .35, 1.25, 3.4, 3.9, 1.1, lo(s), lo(s + 1), 1.6, .3, ld(s))
    m.part("mid", None, (0, 19.4, 1)); p, at = "mid", (0, 0, 0)
    for i in range(4): w = (9.4, 9.2, 8.4, 7)[i]; h = (8, 7.8, 7.2, 6)[i]; seg("bk%d" % i, p, at, (.0 if i < 2 else -.04, 0, 0), w, h, 3.8, i, 1, i % 2 == 1); p, at = "bk%d" % i, (0, .15, 3.5)
    # 꼬리: 비늘 진 구렁이 꼬리 끝에 전갈의 독침
    sc = lambda s: scale_mat(col("6e6a34"), col("2c2a14"), col("e0c85c"), 5, 4, (col("e0cc8a"), col("8c7638")), GD[2], .05, s)
    for i, (w, rx) in enumerate(((5, .05), (4.2, .35), (3.5, .6), (3, .7), (2.7, .7))): m.add("tl%d" % i, p, at if i == 0 else (0, 0, 3.7), (rx, 0, 0), (-w / 2, -w / 2, 0, w, w, 4.1, sc(i))); p = "tl%d" % i
    m.add("telson", p, (0, 0, 3.6), (.6, 0, 0), (-1.9, -2, 0, 3.8, 3.9, 4, shell(V3("7a3a14", "341406", "ff9a48"), 30, .9, VE))); m.add("sting", "telson", (0, -.5, 3.6), (.5, 0, 0), (-.6, -.6, 0, 1.2, 1.2, 2.2, ld(31)), (-.35, -.45, 2, .7, .8, 2.8, horn_z(col("1c0e08"), col("0a0504"), col("c8ff60"), 2)))
    # 앞몸: 곧추세운다
    p, at = "mid", (0, 0, .2)
    for i, rx in enumerate((-.4, -.5, .1)): w = (9.2, 8.4, 7.4)[i]; h = (7.8, 7.2, 6.6)[i]; seg("fr%d" % i, p, at, (rx, 0, 0), w, h, 3.8, 10 + i, -1, i == 1, i == 0); p, at = "fr%d" % i, (0, 0, -3.5)
    # 머리: 작은 누에 얼굴, 거미 눈 여덟, 지네 독턱, 더듬이
    m.add("head", p, (0, .4, -3.4), (.62, 0, 0), (-3, -2.8, -4.2, 6, 5.6, 4.6, shell(V3("a8641c", "5a2c08", "ffd070"), 40, .9)), (-2.2, -3.4, -3.4, 4.4, 1, 3.4, shell(V3("a8641c", "5a2c08", "ffd070"), 41, 1)), (-1.6, 1.6, -4.7, 3.2, 1.6, 1.4, shell(BK, 42)))
    for x, y, r in ((-.95, -.8, 1.4), (.95, -.8, 1.4), (-2.2, -1.2, .9), (2.2, -1.2, .9), (-.65, -2, .7), (.65, -2, .7), (-1.6, -2.2, .6), (1.6, -2.2, .6)): m.box("head", x - r / 2, y - r / 2, -4.55, r, r, .8, gem_eye(col("ff4a24"), col("3a0806"), 1.0))
    for s, q in ((-1, "r"), (1, "l")):
        X = lambda l, o=0: o if s > 0 else -l - o
        m.add("jaw_" + q, "head", (s * 2.5, 1.6, -2.6), (.1, s * -.1, 0), (-.8, -.8, -3, 1.6, 1.6, 3.4, shell(RD, 43, .8))); m.add("jawt_" + q, "jaw_" + q, (0, 0, -2.7), (0, s * .8, 0), (-.5, -.5, -3, 1, 1, 3.2, claw(col("4a100a"), VE)))
        a, at2, r = "head", (s * 1.3, -2.8, -3), (-.7, s * -.5, 0)
        for k in range(2): n = "ant%d_%s" % (k, q); m.add(n, a, at2, r, (-.35, -.35, -4.4, .7, .7, 4.6, lo(44 + k))); a, at2, r = n, (0, 0, -4.2), (.5, s * -.2, 0)
        # 전갈 집게
        m.add("arm_" + q, "fr1", (s * 4.2, .8, -2), (.5, s * .75, 0), (X(4.8), -.95, -.95, 4.8, 1.9, 1.9, shell(SC_, 46))); m.add("fore_" + q, "arm_" + q, (s * 4.6, 0, 0), (0, s * .85, 0), (X(3.8), -1.15, -1.15, 3.8, 2.3, 2.3, shell(SC_, 47)))
        m.add("claw_" + q, "fore_" + q, (s * 3.6, 0, 0), (0, s * -.3, 0), (X(4), -1.7, -1.9, 4, 3.4, 3.8, shell(SC_, 48, .9)), (X(4.6, 3.6), -.85, -1.8, 4.6, 1.7, 1.4, shell(BK, 49))); m.add("nip_" + q, "claw_" + q, (s * 3.6, 0, 1.2), (0, s * -.16, 0), (X(4.4), -.75, -.6, 4.4, 1.5, 1.3, shell(BK, 50)))
        # 덜 자란 나방 날개
        m.add("wing_" + q, "bk0", (s * 2.6, -4.6, 0), (.25, s * -.55, s * -.45), (X(11), -.05, -3.4, 11, .1, 8.4, mothwing(s)))
    m.paint(); return m
VERMIN = dict(giant_centipede=centipede, giant_serpent=serpent, giant_toad=toad, giant_wasp=wasp, giant_scorpion=scorpion, giant_moth=moth, giant_venom_spider=spider)
ALL = dict(VERMIN, gu=gu)
if __name__ == "__main__":
    ns = sys.argv[2:] or list(VERMIN); ims = []
    for n in ns:
        m = ALL[n](); print(n, len(m.order), sum(len(p["boxes"]) for p in m.parts.values()), m.used, "/", m.th); a = dict(scale=11, size=(520, 400), center=(0, 17, 0))
        if n == "gu": a.update(center=(0, 14, 2)); ims.append([render(m, yaw=y, pitch=p, hide=("mid",), **a) for y, p in ((32, 22), (0, 8), (90, 8), (205, 30))]); ims.append([render(m, yaw=y, pitch=p, hide=("jar",), **a) for y, p in ((32, 22), (0, 8), (90, 8), (205, 30))]); continue
        ims.append([render(m, yaw=y, pitch=p, **a) for y, p in ((32, 22), (0, 8), (90, 8), (205, 30))])
    o = Image.new("RGB", (520 * 4, 400 * len(ims)))
    for j, r in enumerate(ims):
        for i, im in enumerate(r): o.paste(im, (i * 520, j * 400))
    o.save(sys.argv[1])
