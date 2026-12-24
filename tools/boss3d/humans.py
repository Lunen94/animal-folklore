"""사람 모습 보스: 토르, 오딘, 로키, 순임금, 용왕, 훔바바. Java 쪽 짝은 client/geo/Human."""
from rig import *
from beasts import V3, IV, goldm, jadem, GOLD, GOLDH, GOLDL, JADE, JADEH
from beasts2 import sideflame, firehair, sidefire
from serpents import orb
ST = (col("8a929c"), col("e4ecf4"), col("3c424c")); BO = (col("2a6ae0"), col("8ad8ff"), col("ffffff"))
def rune(base, c, seed=0, glow=.9, dens=.5):
    """룬 글자가 빛나는 겉면."""
    def f(F):
        k = base(F); a = F.i // 7; b = F.j // 9; i, j = F.i % 7, F.j % 9; h = lambda n: hsh(a, b, a * 0 + seed + n) > .5; g = (i == 2) & (j > 0) & (j < 8); g |= h(1) & (i > 2) & (i < 6) & (j == i); g |= h(2) & (i > 2) & (i < 6) & (j == 8 - i); g |= h(3) & (i == 5) & (j > 0) & (j < 8); g |= ~h(1) & (i > 2) & (i < 5) & (j == i + 2); q = g & (hsh(a, b, a * 0 + seed + 9) < dens) & (F.edge > 1); F.glow = np.where(q, glow, F.glow); return np.where(q[..., None], c, k)
    return f
def mail(base, hi, lo):
    def f(F): r = F.j // 3; i = (F.i + (r % 2) * 2) % 4; j = F.j % 3; c = np.where(((i == 0) | (j == 2))[..., None], lo, base); return rim(F, np.where(((i == 2) & (j == 0))[..., None], hi, c) * (.85 + .3 * fbm(F.x, F.y, F.z, 3))[..., None], 1.1, .8)
    return f
def skinm(c, seed=0, tat=None):
    def f(F):
        n = fbm(F.x * .8, F.y * .8, F.z * .8, seed); k = np.asarray(c) * (.9 + .2 * n)[..., None]; mu = np.abs(np.sin(F.y * .9 + np.sin(F.x * 1.2) * .6)) < .14; k = np.where((mu & F.side)[..., None], k * .9, k)
        if tat is not None and F.side: z = np.abs(((F.x + F.z) * 1.1 + 1.2 * np.abs((F.y * .6) % 2 - 1) + seed) % 3.6 - 1.8) < .17; k = np.where(z[..., None], tat, k); F.glow = np.where(z, .7, 0)
        return rim(F, k, 1.05, .85)
    return f
def patt(kind, c, size=3.0, seed=0):
    """옷 무늬 (cloth 의 emb 로 쓴다)."""
    def f(F):
        a = F.x if F.name in ("north", "south") else F.z; u, v = (a / size) % 1 - .5, (F.y / size) % 1 - .5; d = np.hypot(u, v); th = np.arctan2(v, u)
        m = (np.abs(d - .3) < .055) | (d < .1) if kind == "coin" else (np.abs(np.sin(d * 16 - th * 1)) < .3) & (d < .42) if kind == "cloud" else (np.abs(np.abs(u) + np.abs(v) - .36) < .06) if kind == "dia" else (np.abs(np.abs((a / size * 2) % 2 - 1) - (F.y / size * 2) % 1) < .12); return m, c
    return f
def human(m, skin, W=8.4, D=4.6, arm=3.8, leg=4.2, chestm=None, waistm=None, armm=None, forem=None, handm=None, legm=None, shinm=None, footm=None, headm=None, neck=True, sh=6.0):
    s = skinm(skin); f = lambda a: a or s
    m.add("hips", None, (0, 12, 0), (0, 0, 0), (-W / 2 + .3, -1.4, -D / 2 + .1, W - .6, 3, D - .2, f(waistm or chestm)))
    m.add("waist", "hips", (0, -1, 0), (0, 0, 0), (-W / 2 + .5, -4.4, -D / 2 + .2, W - 1, 4.8, D - .4, f(waistm or chestm)))
    m.add("chest", "waist", (0, -4, 0), (0, 0, 0), (-W / 2 - .3, -7.2, -D / 2 - .2, W + .6, 7.8, D + .4, f(chestm)))
    m.add("head", "chest", (0, -7, 0), (0, 0, 0), *([(-1.7, -.8, -1.6, 3.4, 1.6, 3.2, s)] if neck else []), *([(-4, -8, -4, 8, 8, 8, headm)] if headm else []))
    for sd, n in ((-1, "right"), (1, "left")):
        m.add(n + "_arm", "chest", (sd * sh, -5.6, 0), (0, 0, 0), (-arm / 2, -1.6, -arm / 2, arm, 7.4, arm, f(armm))); m.add(n + "_fore", n + "_arm", (0, 5.4, 0), (0, 0, 0), (-arm / 2 + .2, -.3, -arm / 2 + .2, arm - .4, 5.4, arm - .4, f(forem or armm))); m.add(n + "_hand", n + "_fore", (0, 4.8, 0), (0, 0, 0), (-1.5, 0, -1.6, 3, 2.6, 3.2, f(handm)), (sd * -1.9 - .5, .3, -1.2, 1, 1.6, 1.2, f(handm)))
        m.add(n + "_leg", "hips", (sd * 2.15, 1, 0), (0, 0, 0), (-leg / 2, -.6, -leg / 2, leg, 6.2, leg, f(legm))); m.add(n + "_shin", n + "_leg", (0, 5.4, 0), (0, 0, 0), (-leg / 2 + .2, -.3, -leg / 2 + .2, leg - .4, 5.4, leg - .4, f(shinm or legm))); m.add(n + "_foot", n + "_shin", (0, 4.4, 0), (0, 0, 0), (-leg / 2 - .1, -.6, -leg / 2 - 1.4, leg + .2, 1.8, leg + 1.8, f(footm)))
def cape(m, mat, w0, w1, par="chest", at=(0, -6.4, 3), n=4, l=5.2, first=.1):
    p = par
    for i in range(n): w = w0 + (w1 - w0) * i / max(1, n - 1); m.part("cape%d" % i, p, at if i == 0 else (0, l, 0), (first, 0, 0) if i == 0 else (0, 0, 0)); m.box("cape%d" % i, -w / 2, 0, -.25, w, l + .3, .5, mat(i, i == n - 1)); p = "cape%d" % i
def eyesglow(iris): return dict(iris=iris, eyeglow=.9)
def beardm(P, seed, l, w=6.6): return [(-w / 2, 0, -.4, w, l, .8, hair(*P, seed, 1.6)), (-w / 2 + .6, 0, -1.1, w - 1.2, l * .8, .8, hair(*P, seed + 1, 1.4))]
# ================================================================= 토르: 붉은 수염의 천둥신
def thor():
    m = Model("thor", "Thor", 256, 128); SK = col("dca078"); RD = V3("c8501e", "7a2408", "ffa050"); LE = metal(col("5a3a24"), col("8a6040"), col("2c1a10"), None, 3); MA = mail(col("7a828c"), col("d0dae4"), col("343a44")); plate = metal(ST[0], ST[1], ST[2], GOLD, 4); FU = lambda s, t=1.2: pelt(col("6a5038"), col("3a2818"), col("a88860"), s, tip=t)
    human(m, SK, 9.4, 5.2, 4.2, 4.4, MA, LE, skinm(SK, 3, BO[1]), None, None, cloth(col("4a4038"), col("2a221e"), col("6a5c50"), 1.6), LE, FU(5, 0), hface(SK, col("9a3a14"), col("4ab8ff"), None, .25, .75, None, None, eyeglow=.8, seed=2), sh=6.9)
    m.add("chestp", "chest", (0, -3.4, -2.9), (0, 0, 0), (-4.4, -3.4, -.4, 8.8, 5.6, 1, metal(col("6a4428"), col("9a7048"), col("33200f"), GOLD, 5)), (-1.5, -1.7, -.9, 3, 3, .8, rune(metal(*ST), BO[1], 2, 1, 1)))
    m.add("belt", "waist", (0, -.6, 0), (0, 0, 0), (-4.9, -.9, -2.9, 9.8, 2.2, 5.8, metal(col("6a4428"), col("9a7048"), col("33200f"), GOLD, 6)), (-1.7, -1.4, -3.6, 3.4, 3.2, 1.2, rune(goldm(3), BO[1], 4, 1, 1)))
    m.add("kilt", "hips", (0, .2, 0), (0, 0, 0), (-4.8, 0, -2.9, 9.6, 4.8, 5.8, MA), (-2, .4, -3.3, 4, 6.4, .5, cloth(col("8a1e1e"), col("4a0c10"), col("c03a30"), 1.6, GOLD, .7, GOLDL, 2, 0, patt("dia", GOLD, 2.4))))
    m.add("furcol", "chest", (0, -6.6, .2), (0, 0, 0), (-6.2, -1.2, -3.2, 12.4, 2.8, 6.6, FU(7, 1)))
    m.add("helm", "head", (0, -5.4, 0), (0, 0, 0), (-4.4, -3, -4.4, 8.8, 3.6, 8.8, plate), (-3.4, -4.2, -3.4, 6.8, 1.6, 6.8, metal(*ST, None, 7)), (-.7, -.4, -4.9, 1.4, 3, .9, goldm(5)), (-4.6, .2, -4.6, 9.2, 1, 9.2, goldm(6)))
    fl = lambda w: (setattr(w, "a", np.where((1 - w.v) > .3 + .7 * np.abs(((w.F if 0 else w.i) % 5) / 4 - .5), 1, 1)), 0)
    for s, n in ((-1, "r"), (1, "l")):
        for k in range(4): m.add("hornw%d_%s" % (k, n), "helm", (s * 4.4, -1 - .3 * k, .6 + .5 * k), (-.35 - .22 * k, 0, s * (.18 + .1 * k)), (-.25, -6 + .7 * k, -.8, .5, 6.4 - .7 * k, 1.8, bone(col("f4f4f0"), col("b8bcc4"), col("ffffff"), True, k)))
        m.add("braid_" + n, "head", (s * 3.4, -2, -3.6), (.1, 0, s * -.06), (-.9, 0, -.7, 1.8, 6, 1.5, hair(*RD, 5, .4)), (-1, 5.2, -.8, 2, 1, 1.7, goldm(7)), (-.7, 6, -.5, 1.4, 1.8, 1.1, hair(*RD, 6, .8)))
        m.add("bracer_" + n, ("right" if s < 0 else "left") + "_fore", (0, 1, 0), (0, 0, 0), (-2.3, 0, -2.3, 4.6, 3.8, 4.6, metal(col("6a4428"), col("9a7048"), col("33200f"), GOLD, 8)))
    m.add("hairb", "head", (0, -5, 3.4), (.1, 0, 0), (-4.4, 0, 0, 8.8, 8.6, 1.4, hair(*RD, 8, 2)), (-3.8, .4, .9, 7.6, 7, 1, hair(*RD, 9, 2))); m.add("beard0", "head", (0, -2.4, -4.1), (.05, 0, 0), *beardm(RD, 11, 7.4)); m.add("mous", "head", (0, -3, -4.6), (0, 0, 0), (-2.6, 0, -.3, 5.2, 1.4, .8, hair(*RD, 14, .4)))
    cape(m, lambda i, e: cloth(col("a81c20"), col("560a10"), col("e04434"), 2.6, GOLD if e else None, .8, GOLDL, i, .8 if e else 0), 10, 13.6)
    # 갑옷 (2단계)
    for s, n in ((-1, "right"), (1, "left")):
        m.add("plate_sh_" + n, n + "_arm", (s * .4, -1.4, 0), (0, 0, s * .1), (-3, -1.6, -3, 6, 3.4, 6, plate), (-2.6, 1.6, -2.7, 5.2, 2, 5.4, plate), (-1.6, -3, -1.6, 3.2, 1.6, 3.2, rune(metal(*ST), BO[1], 6 + s, 1, 1))); m.add("plate_fa_" + n, n + "_fore", (0, .4, 0), (0, 0, 0), (-2.55, 0, -2.55, 5.1, 4.8, 5.1, rune(plate, BO[1], 9 + s, 1, .5))); m.add("plate_sn_" + n, n + "_shin", (0, 0, 0), (0, 0, 0), (-2.5, -.8, -2.7, 5, 5, 5, plate), (-1.4, -2, -3.2, 2.8, 2.6, 1.4, goldm(9)))
    m.add("plate_ch", "chest", (0, 0, 0), (0, 0, 0), (-5.3, -7, -3.2, 10.6, 6.6, 6.4, plate), (-4.4, -.8, -3, 8.8, 1.8, 6, plate), (-2, -5.6, -3.9, 4, 4, 1, rune(goldm(10), BO[1], 12, 1, 1)))
    # 묠니르
    m.add("hammer", "right_hand", (0, 1.4, 0), (1.5, 0, 0), (-.55, -6, -.55, 1.1, 8.4, 1.1, metal(col("5a3a24"), col("8a6040"), col("2c1a10"), None, 12)), (-.8, 2, -.8, 1.6, 1, 1.6, goldm(12)), (-2.3, -10, -3.9, 4.6, 4.6, 7.8, rune(metal(*ST, None, 13), BO[1], 15, 1, .8)), (-2.6, -10.3, -4.6, 5.2, 5.2, 1.4, plate), (-2.6, -10.3, 3.2, 5.2, 5.2, 1.4, plate), (-1, -5.7, -1, 2, 1, 2, goldm(13)))
    m.paint(); return m
# ================================================================= 오딘: 외눈의 만물의 아버지
def odin():
    m = Model("odin", "Odin", 256, 128); SK = col("d8a888"); GR = V3("c8ccd4", "7a808c", "ffffff"); BL = V3("1c2c5a", "0c142e", "3a5aa8"); FU = lambda s, t=1.2: pelt(col("4a4a56"), col("22222c"), col("8a8c9c"), s, tip=t); pl = metal(col("b88a30"), col("ffe8a0"), col("5a3c10"), col("e8c060"), 2); dk = metal(col("3a4258"), col("7888a8"), col("181c2a"), GOLD, 3); robe = lambda s, **k: cloth(*BL, 2.0, GOLD, .7, GOLDL, s, 0, patt("dia", col("6a86c8"), 2.6))
    human(m, SK, 9, 5, 4, 4.2, dk, robe(1), dk, None, metal(col("4a3424"), col("7a5a40"), col("22160e"), None, 4), robe(2), pl, dk, hface(SK, col("9aa0ac"), col("5ad0ff"), None, .9, .6, None, None, one=1, eyeglow=1, seed=3), sh=6.6)
    m.add("chestp", "chest", (0, -3.2, -2.7), (0, 0, 0), (-4.2, -3.4, -.4, 8.4, 6, 1, pl), (-1.4, -1.8, -1, 2.8, 2.8, .9, rune(goldm(3), BO[1], 3, 1, 1)))
    m.add("belt", "waist", (0, -.4, 0), (0, 0, 0), (-4.7, -.9, -2.8, 9.4, 2, 5.6, metal(col("4a3424"), col("7a5a40"), col("22160e"), GOLD, 5)), (-1.5, -1.3, -3.4, 3, 2.8, 1.1, goldm(4)))
    m.add("kilt", "hips", (0, .2, 0), (0, 0, 0), (-4.7, 0, -2.9, 9.4, 9.2, 5.8, robe(5)), (-1.8, .2, -3.3, 3.6, 9.4, .5, cloth(col("e8e4d8"), col("a8a294"), col("ffffff"), 1.6, GOLD, .8, GOLDL, 3, 0, patt("dia", GOLD, 2)))); m.add("kiltb", "kilt", (0, 6.4, 0), (0, 0, 0), (-5.2, 0, -3.3, 10.4, 4, 6.6, robe(6)))
    m.add("furcol", "chest", (0, -6.6, .4), (0, 0, 0), (-6.4, -1.6, -3.3, 12.8, 3.6, 7, FU(7, 1.4)))
    m.add("helm", "head", (0, -5.2, 0), (0, 0, 0), (-4.4, -3.2, -4.4, 8.8, 3.6, 8.8, pl), (-3.2, -4.4, -3.2, 6.4, 1.6, 6.4, pl), (-.9, -5, -4.9, 1.8, 6.4, .8, goldm(5)), (-4.7, 0, -4.7, 9.4, 1.1, 9.4, rune(goldm(6), BO[1], 7, 1, .6)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("horn_" + n, "helm", (s * 4.2, -1.6, -1), (0, 0, s * 1.25), (-1.3, -3, -1.3, 2.6, 3.4, 2.6, goldm(7))); m.add("horn1_" + n, "horn_" + n, (0, -2.7, 0), (-.2, 0, s * -.6), (-1.05, -3.8, -1.05, 2.1, 4, 2.1, bone(col("e8dcc0"), col("a89468"), None, True, 1, 1.2))); m.add("horn2_" + n, "horn1_" + n, (0, -3.5, 0), (-.25, 0, s * -.55), (-.75, -3.8, -.75, 1.5, 4, 1.5, bone(col("f4ead0"), col("b8a478"), None, True, 2, 1.2))); m.add("horn3_" + n, "horn2_" + n, (0, -3.5, 0), (-.25, 0, s * -.4), (-.45, -3, -.45, .9, 3.2, .9, bone(col("fff8e8"), col("c8b888"), col("ffffff"), True, 3)))
        sd = "right" if s < 0 else "left"; m.add("pauld_" + n, sd + "_arm", (s * .4, -1.2, 0), (0, 0, s * .12), (-2.9, -1.5, -2.9, 5.8, 3, 5.8, pl), (-2.5, 1.3, -2.6, 5, 1.8, 5.2, dk)); m.add("raven_" + n, "pauld_" + n, (s * .6, -1.6, 0), (0, s * -.3, 0), *raven())
        for k, sg in enumerate((-1, 1)): m.add("rwing%d_%s" % (k, n), "raven_" + n, (sg * 1.1, -2.6, -.2), (0, 0, sg * -.15), (-.25, 0, -.8, .5, 2.4, 3.6, plumed(k)))
    m.add("hairb", "head", (0, -5, 3.4), (.08, 0, 0), (-4.3, 0, 0, 8.6, 10, 1.3, hair(*GR, 8, 2.4)), (-3.6, .4, .8, 7.2, 8.4, 1, hair(*GR, 9, 2))); m.add("beard0", "head", (0, -2.4, -4.1), (.05, 0, 0), *beardm(GR, 11, 9.6)); m.add("mous", "head", (0, -3, -4.6), (0, 0, 0), (-2.5, 0, -.3, 5, 1.5, .8, hair(*GR, 14, .5)))
    cape(m, lambda i, e: cloth(*BL, 2.6, GOLD if e else None, .9, GOLDL, i, .6 if e else 0, patt("cloud", col("3a5aa8"), 5)), 11, 15)
    # 궁니르
    m.add("spear", "right_hand", (0, 1.4, 0), (0, 0, 0), (-.5, -17, -.5, 1, 30, 1, rune(metal(col("4a3424"), col("7a5a40"), col("22160e"), None, 12), BO[1], 13, .8, .4)), (-.9, -18.6, -.9, 1.8, 2, 1.8, goldm(12)), (-1.8, -21.4, -.35, 3.6, 3.4, .7, rune(metal(*ST, GOLD, 13), BO[1], 15, 1, 1)), (-1.2, -25, -.3, 2.4, 4, .6, edge(ST, BO)), (-.6, -27.4, -.25, 1.2, 2.8, .5, edge(ST, BO)), (-.7, 12.6, -.7, 1.4, 1.6, 1.4, goldm(14)))
    for s, n in ((-1, "r"), (1, "l")): m.add("hornsp_" + n, "spear", (s * 1.5, -19.6, 0), (0, 0, s * .5), (-.4, -2.6, -.3, .8, 3, .6, edge(ST, BO)))
    m.paint(); return m
def raven(): B = scale_mat(col("1c1c28"), col("08080e"), col("4a4a6a"), 4, 4, None, None, 0, 3); return [(-1.2, -3.2, -1.6, 2.4, 2.6, 4, B), (-1, -4.8, -2.4, 2, 2, 2.2, B), (-.4, -4.2, -4, .8, .8, 1.8, solid(col("2c2c34"), .1)), (-.9, -2.6, 2, 1.8, .7, 2.6, B), (-1.05, -4.3, -2, 2.1, .5, .5, solid(BO[1], 0, 0, 1)), (-.7, -.7, -.4, .5, .8, .5, solid(col("2c2c34"))), (.2, -.7, -.4, .5, .8, .5, solid(col("2c2c34")))]
def plumed(s): return scale_mat(col("20202e"), col("08080e"), col("5a5a80"), 3, 5, None, None, 0, s)
def edge(ST, BO): return lambda F: (setattr(F, "glow", np.where(np.abs(F.u - .5) > .34, .7, .15)), rim(F, mix(ST[0], ST[1], np.abs(F.u - .5) * 2.2 + .2 * noise(F.x * 2, F.y, F.z, 3)), 1.15, .85))[1]
# ================================================================= 로키: 얼굴이 자꾸 바뀌는 꾀쟁이
def loki():
    m = Model("loki", "Loki", 256, 128); SK = col("e4c0a4"); HR = V3("d8641c", "7a2c0c", "ffb050"); GN = V3("1c5a3e", "0a2a1e", "3a9a68"); DK = V3("1e2224", "0a0c0e", "464c50"); pl = metal(GOLD, GOLDH, GOLDL, None, 2); le = metal(col("26302a"), col("56685a"), col("0c120e"), GOLD, 3); MG = (col("2a9a3a"), col("8aff6a"), col("f4ffd8")); rb = lambda s, t=GOLD, e=None: cloth(*GN, 1.9, t, .6, GOLDL, s, 0, e)
    human(m, SK, 8, 4.4, 3.5, 3.8, le, le, rb(1, None, patt("wave", GOLD, 2.6)), le, metal(col("1c2420"), col("46564c"), col("0a0e0c"), None, 4), cloth(*DK, 1.6), le, metal(col("1c2420"), col("46564c"), col("0a0e0c"), GOLD, 5), hface(SK, col("8a3a10"), col("5aff5a"), col("a8524a"), 0, .55, None, lambda x, y: ((np.abs(x + 2.2) < .16) & (y > 5) & (y < 7.4) & 0 | ((np.abs(y - 6.85 + .5 * np.abs(x)) < .16) & (np.abs(x) > 1.2) & (np.abs(x) < 2.1)), col("8a3a34")), eyeglow=.9, seed=5), sh=5.7)
    m.add("chestp", "chest", (0, -3.6, -2.4), (0, 0, 0), (-1.3, -3.2, -.5, 2.6, 7, .9, pl), (-3.8, -3.4, -.3, 7.6, 1.6, .8, pl), (-1, -2, -1, 2, 2, .8, orb(MG[1], MG[0])))
    m.add("belt", "waist", (0, -.4, 0), (0, 0, 0), (-4.1, -.8, -2.5, 8.2, 1.7, 5, metal(col("3a2a1c"), col("6a4e34"), col("1a120a"), GOLD, 6)), (-1.3, -1.1, -3, 2.6, 2.3, 1, pl))
    m.add("kilt", "hips", (0, .2, 0), (0, 0, 0), (-4.2, 0, -.4, 8.4, 9, 2.8, rb(5, GOLD, patt("wave", GOLD, 3)))); 
    for s, n in ((-1, "r"), (1, "l")): m.add("tail_" + n, "hips", (s * 2.8, .2, -1.8), (-.05, 0, s * -.05), (-1.4, 0, -.7, 2.8, 8.4, 1.2, rb(7 + s, GOLD, patt("wave", GOLD, 3))))
    m.add("collarh", "chest", (0, -6.6, .8), (-.15, 0, 0), (-4.6, -3, .8, 9.2, 4, .8, rb(8)), (-4.8, -2.4, -1.8, .9, 3.4, 3.2, rb(9)), (3.9, -2.4, -1.8, .9, 3.4, 3.2, rb(9)))
    m.add("furcol", "chest", (0, -6.4, .3), (0, 0, 0), (-5.6, -.9, -2.7, 11.2, 2, 5.8, pelt(*DK, 7, tip=.8)))
    m.add("helm", "head", (0, -5.6, 0), (0, 0, 0), (-4.3, -1.4, -4.4, 8.6, 1.8, 6, pl), (-1.3, -3, -4.8, 2.6, 4, .9, pl))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("horn_" + n, "helm", (s * 2.4, -1.2, -3.6), (.5, 0, s * .16), (-.95, -3.6, -.95, 1.9, 4, 1.9, pl)); m.add("horn1_" + n, "horn_" + n, (0, -3.3, 0), (-.5, 0, s * .05), (-.78, -4, -.78, 1.56, 4.2, 1.56, bone(GOLDH, GOLD, None, True, 1, 1.2))); m.add("horn2_" + n, "horn1_" + n, (0, -3.7, 0), (-.55, 0, 0), (-.6, -4, -.6, 1.2, 4.2, 1.2, bone(GOLDH, GOLD, None, True, 2, 1.2))); m.add("horn3_" + n, "horn2_" + n, (0, -3.7, 0), (-.5, 0, 0), (-.38, -3.4, -.38, .76, 3.6, .76, bone(col("fff4cc"), GOLD, col("ffffff"), True, 3)))
        m.add("lock_" + n, "head", (s * 3.6, -5.6, -3.4), (.04, 0, s * -.05), (-.8, 0, -.7, 1.6, 7.6, 1.4, hair(*HR, 5, 1.2))); sd = "right" if s < 0 else "left"; m.add("pauld_" + n, sd + "_arm", (s * .3, -1.4, 0), (0, 0, s * .16), (-2.4, -1.2, -2.4, 4.8, 2.4, 4.8, le), (-2, -2, -1.6, 4, 1, 3.2, pl)); m.add("cuff_" + n, sd + "_fore", (0, 2.4, 0), (0, 0, 0), (-2, 0, -2, 4, 2.6, 4, pl))
    m.add("hairt", "head", (0, -8, 0), (0, 0, 0), (-4.3, -.5, -3, 8.6, 2.2, 7.4, hair(*HR, 6, 0)), (-4.35, .6, .6, 8.7, 6, 3.8, hair(*HR, 7, 1.6))); m.add("hairb", "head", (0, -4, 3.6), (.12, 0, 0), (-4, 0, 0, 8, 8.4, 1.2, hair(*HR, 8, 2.4)))
    m.add("beard0", "head", (0, -1, -4.1), (.05, 0, 0), (-.9, 0, -.4, 1.8, 2.6, .8, hair(*HR, 9, 1)))
    cape(m, lambda i, e: cloth(*GN, 2.4, GOLD if e else None, .8, GOLDL, i, 1.4 if e else 0, patt("cloud", col("2c7a54"), 5)), 9, 13, n=4)
    m.add("dagger", "right_hand", (0, 1.4, 0), (1.57, 0, 0), (-.4, -1.4, -.4, .8, 2.8, .8, metal(col("3a2a1c"), col("6a4e34"), col("1a120a"), None, 9)), (-1.4, -1.9, -.5, 2.8, .8, 1, pl), (-.75, -7.4, -.25, 1.5, 5.6, .5, dag(MG)), (-.4, -9.6, -.2, .8, 2.4, .4, dag(MG)))
    m.add("flame0", "left_hand", (0, 3.6, 0), (0, 0, 0), (-2.4, -1, 0, 4.8, 6, 0, flame(*MG, 3, False)), (0, -1, -2.4, 0, 6, 4.8, flame(*MG, 5, False)), (-.9, -.4, -.9, 1.8, 1.8, 1.8, orb(MG[1], MG[0])))
    m.paint(); return m
def dag(MG): return lambda F: (setattr(F, "glow", np.where(np.abs(F.u - .5) < .16, 1, .2)), np.where((np.abs(F.u - .5) < .16)[..., None], MG[1], mix(ST[0], ST[1], np.abs(F.u - .5) * 2)))[1]
# ================================================================= 순임금: 면류관과 십이장복의 성군
def king_robe(m, main, sub, trim, emb, skin_hand, wide=1.0):
    """넓은 소매와 층층이 퍼지는 치마."""
    rb = lambda s, t=True, e=True: cloth(*main, 2.2, trim if t else None, .9, GOLDL, s, 0, emb if e else None)
    m.add("skirt0", "hips", (0, -.4, 0), (0, 0, 0), (-4.9, 0, -3.1, 9.8, 5, 6.2, rb(11, False))); m.add("skirt1", "skirt0", (0, 4.6, 0), (0, 0, 0), (-5.6, 0, -3.8, 11.2, 4.2, 7.6, rb(12, False))); m.add("skirt2", "skirt1", (0, 3.8, 0), (0, 0, 0), (-6.3, 0, -4.5, 12.6, 4.2, 9, rb(13)))
    m.add("apron", "hips", (0, -.2, -3.2), (-.06, 0, 0), (-2, 0, -.4, 4, 10.6, .6, cloth(*sub, 1.6, trim, .8, GOLDL, 14, 0, patt("cloud", trim, 2.6))))
    for s, n in ((-1, "right"), (1, "left")): m.add(n + "_sleeve", n + "_fore", (0, -1, .2), (0, 0, 0), (-2.8, 0, -2.6, 5.6, 5.8, 5.6, rb(15 + s)), (-2.4, 5.4, .4, 4.8, 4 * wide, 3, rb(17 + s)))
    m.add("sash", "waist", (0, -.4, 0), (0, 0, 0), (-4.8, -1, -2.9, 9.6, 2.2, 5.8, metal(col("2a1c1c"), col("5a3c34"), col("140c0c"), trim, 3)), (-1.3, -1.2, -3.5, 2.6, 2.6, 1, jadem(3, .5)))
    m.add("lapel", "chest", (0, -7, -2.6), (0, 0, 0), (-3.2, 0, -.35, 6.4, 7.8, .7, lapel(sub, trim)))
def lapel(sub, trim):
    def f(F): x, y = F.x, F.y - F.box[1]; d = np.abs(x) - (3.2 - y * .42); q = np.abs(d) < .5; c = np.where(q[..., None], trim, col("f4efe4")); F.a = np.where((d > .5) & F.side, 0, 1); return np.where((np.abs(d) < .14)[..., None], GOLDL, c)
    return f
def crownbeads(m, n, y, w, z, cols, l=4.6, par="crown"):
    for i in range(n):
        for k, sg in enumerate((-1, 1)): m.add("bead%d_%d" % (k, i), par, (-w / 2 + w * i / (n - 1), y, sg * z), (0, 0, 0), (-.3, 0, -.3, .6, l, .6, beads(cols)))
def beads(cols):
    def f(F): j = F.y / .75; b = np.floor(j).astype(int); r = np.abs(j - b - .5); C = np.array(cols)[b % len(cols)]; F.a = np.where(r > .44, 0, 1); F.glow = np.full(F.u.shape, .25); return C * (1.15 - r)[..., None]
    return f
def shun():
    m = Model("shun", "Shun", 256, 128); SK = col("e4bc94"); BK = V3("1c1820", "0a080c", "443c4c"); YE = V3("d8a020", "8a5a0c", "ffdc70"); RD = V3("9a1e24", "520c12", "d04a40"); rb = cloth(*YE, 2.0, None, .7, None, 1, 0, patt("coin", col("a8302a"), 3.4))
    human(m, SK, 8.8, 5, 3.8, 3.8, rb, rb, rb, rb, skinm(SK), cloth(*RD, 1.6), cloth(*RD, 1.6), solid(col("2a1c20")), hface(SK, col("2a2228"), col("6a4a2a"), col("b06050"), .5, 0, seed=6), sh=6.2)
    king_robe(m, YE, RD, col("a82830"), patt("cloud", col("b8482a"), 4), SK, 1.3)
    m.add("hairt", "head", (0, -8, 0), (0, 0, 0), (-4.25, -.4, -4.2, 8.5, 2, 8.5, hair(*BK, 5, 0)), (-4.3, 1, -1, 8.6, 6.4, 5.3, hair(*BK, 6, .8)))
    m.add("crown", "head", (0, -8, 0), (0, 0, 0), (-3.2, -3.6, -3.2, 6.4, 3.8, 6.4, metal(col("1c1418"), col("4a3a40"), col("0a0608"), GOLD, 4)), (-3.5, -.6, -3.5, 7, 1.2, 7, goldm(5)), (-1, -2.6, -3.8, 2, 2, .8, jadem(6, .8)), (-5, -1.6, -.35, 10, .7, .7, goldm(6)), (-5.6, -4.6, -7.6, 11.2, 1.1, 15.2, metal(col("1c1418"), col("4a3a40"), col("0a0608"), GOLD, 7)), (-5.2, -4.75, -7.2, 10.4, .3, 14.4, cloth(*RD, 3)))
    crownbeads(m, 7, -3.6, 9.6, 7, [col("d83a3a"), col("fff4e0"), col("3a8ad8"), col("ffd23a"), col("2ab07a")])
    m.add("beard0", "head", (0, -2, -4.1), (.06, 0, 0), (-1.8, 0, -.35, 3.6, 8.4, .7, hair(*BK, 11, 2.4)), (-3.4, -.6, -.2, 1, 5.6, .5, hair(*BK, 12, 1.4)), (2.4, -.6, -.2, 1, 5.6, .5, hair(*BK, 13, 1.4))); m.add("mous", "head", (0, -2.6, -4.4), (0, 0, 0), (-2.4, 0, -.2, 4.8, .8, .5, hair(*BK, 14, .3)))
    m.add("scepter", "right_hand", (0, 1.4, 0), (0, 0, 0), (-.6, -12, -.6, 1.2, 25, 1.2, metal(col("6a3a20"), col("a86a3c"), col("33180c"), None, 9)), (-1, -13, -1, 2, 1.4, 2, goldm(10)), (-1.7, -19, -.5, 3.4, 6.4, 1, jadem(11, .7)), (-1, -20.4, -.5, 2, 1.6, 1, jadem(12, .7)), (-.9, 12, -.9, 1.8, 1.4, 1.8, goldm(12)))
    m.add("zither", "chest", (0, 4.6, -8), (.12, 0, 0), (-10, -.7, -2.2, 20, 1.6, 4.4, zith), (-10.6, -1, -2.4, 1.4, 2.2, 4.8, goldm(13)), (9.2, -1, -2.4, 1.4, 2.2, 4.8, goldm(13)))
    for i in range(5): m.add("orb%d" % i, "chest", (0, 0, 0), (0, 0, 0), (-1, -1, -1, 2, 2, 2, orb([col("ff6a4a"), col("ffd23a"), col("f4f4ff"), col("4ab0ff"), col("5ae08a")][i], col("ffffff"))))
    m.paint(); return m
def zith(F): c = mix(col("5a2c14"), col("a8602c"), noise(F.x * .5, F.y * 3, F.z * 3, 3)); s = np.abs(((F.z + 2.2) / .8) % 1 - .5) < .1; F.glow = np.where(s & (F.name == "top"), .8, 0); return rim(F, np.where((s & (F.name == "top") & (np.abs(F.z) < 1.8))[..., None], col("fff4c0"), c), 1.1, .8)
# ================================================================= 용왕: 바다를 다스리는 용의 머리, 붉은 곤룡포
def dragon_king():
    m = Model("dragon_king", "DragonKing", 256, 128); S, SL, SH = V3("1c8a86", "0a3e44", "7af0d8"); BE, BED = col("f0e6c0"), col("b8985a"); RD = V3("b01c22", "5a0a12", "ec5040"); BL = V3("1c3a7a", "0c1a40", "4a7ad0"); WH = V3("e4eaf0", "98a4b4", "ffffff"); sc = lambda s: scale_mat(S, SL, SH, 6, 5, None, GOLDH, .05, s); rb = cloth(*RD, 2.0, None, .7, None, 1, 0, patt("cloud", GOLD, 3.6)); GL = (S, SH, col("ffffff"))
    human(m, S, 9.2, 5.4, 4, 4, rb, rb, rb, rb, sc(3), cloth(*BL, 1.6), cloth(*BL, 1.6), goldm(4), None, True, 6.5)
    king_robe(m, RD, BL, GOLD, patt("cloud", GOLD, 4), S, 1.4)
    m.add("badge", "chest", (0, -3.2, -3), (0, 0, 0), (-2.7, -2.7, -.35, 5.4, 5.4, .7, badge)); m.add("badgeb", "chest", (0, -3.2, 3), (0, 0, 0), (-2.7, -2.7, -.35, 5.4, 5.4, .7, badge))
    m.add("skull", "head", (0, 0, 0), (0, 0, 0), (-4.2, -8, -3.8, 8.4, 7.6, 8, sc(5)), (-3, -4.8, -9, 6, 3.4, 6, sc(6)), (-1.8, -5.7, -8.4, 3.6, 1.2, 5.6, solid(SH * .85, .1, 2)), (-3.2, -5.6, -10, 6.4, 1.9, 2, solid(S * 1.2, .1, 3)), (-2.6, -1.6, -8.6, 5.2, .5, 6, solid(col("8a2a34"))))
    m.add("jaw", "skull", (0, -1.2, -3), (.05, 0, 0), (-2.5, 0, -5.4, 5, 1.6, 6.4, sc(7)), (-1.9, -.25, -5, 3.8, .5, 5.4, solid(col("e0607a"))))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("eye_" + n, "skull", (s * 3, -5.4, -3.8), (0, s * -.4, s * -.16), (-1.2, -.7, -.35, 2.4, 1.4, .9, eyem(col("ffd040"), col("ffffff"), col("1a0a08")))); m.add("brow_" + n, "skull", (s * 3, -6.7, -3.8), (.1, s * -.35, s * -.3), (-1.9, -.55, -.7, 3.8, 1.2, 1.8, curls(WH[0], WH[1], WH[2], 1.6, 4)))
        m.add("horn_" + n, "skull", (s * 2.6, -8, .6), (-.75, 0, s * .3), (-.8, -3.4, -.8, 1.6, 3.6, 1.6, bone(GOLDH, GOLD, None, True, 1, 1.2))); m.add("horn1_" + n, "horn_" + n, (0, -3.1, 0), (-.35, 0, s * -.2), (-.6, -3.6, -.6, 1.2, 3.8, 1.2, bone(GOLDH, GOLD, None, True, 2, 1.2))); m.add("horn2_" + n, "horn1_" + n, (0, -3.2, 0), (.4, 0, 0), (-.4, -2.8, -.4, .8, 3, .8, bone(col("fff6d8"), GOLD, col("ffffff"), True, 3))); m.add("tine_" + n, "horn_" + n, (0, -2, 0), (.9, 0, s * .3), (-.42, -2.6, -.42, .84, 2.8, .84, bone(col("fff6d8"), GOLD, None, True, 4)))
        pr = "skull"
        for k in range(3): m.part("wisk%s%d" % (n, k), pr, (s * 2.7, -3.2, -9) if k == 0 else (0, 0, 3.4), (-.1, s * .75, 0) if k == 0 else (-.2, s * -.12, 0)); t = .32 - .07 * k; m.box("wisk%s%d" % (n, k), -t, -t, 0, 2 * t, 2 * t, 3.6, solid(WH[0], .05, 0, .3)); pr = "wisk%s%d" % (n, k)
        for k, (z, l) in enumerate(((-8.2, 1.7), (-6.6, .8), (-5.2, 1))): m.add("fang%d_%s" % (k, n), "skull", (s * 2.4, -1.6, z), (0, 0, 0), (-.3, 0, -.3, .6, l, .6, IV))
        m.add("cheek_" + n, "skull", (s * 4.1, -3.4, -.4), (0, s * -.5, s * .15), (*((0, -3, 0, 4.4, 6, 0) if s > 0 else (-4.4, -3, 0, 4.4, 6, 0)), sidefire(WH[1], WH[0], WH[2], 5, s))); m.add("ear_" + n, "skull", (s * 4, -6.4, .4), (.2, s * .9, 0), (-.35, -1.1, 0, .7, 2.2, 3.8, sc(8)))
    m.add("beard0", "jaw", (0, 1.3, -3.6), (.3, 0, 0), (-1.9, 0, -.3, 3.8, 8, .6, hair(*WH, 11, 2.4)), (-1.4, 0, -.9, 2.8, 6.2, .6, hair(*WH, 12, 2))); m.add("hairb", "skull", (0, -7, 4), (.12, 0, 0), (-4.4, 0, 0, 8.8, 11, 1.2, hair(*WH, 8, 2.6)), (-3.6, .4, .8, 7.2, 9, 1, hair(*WH, 9, 2)))
    m.add("crown", "skull", (0, -8, -.2), (0, 0, 0), (-3.4, -2.8, -3.2, 6.8, 3, 6.4, metal(col("1c1a2a"), col("4a4664"), col("0a0a12"), GOLD, 4)), (-4.5, -.6, -4.3, 9, 1.3, 8.6, goldm(5, GOLDH)), (-1.2, -3.2, -3.9, 2.4, 2.6, 1, orb(col("7af0ff"), col("ffffff"))), (-5.4, -3.8, -6.6, 10.8, 1.1, 13.2, metal(col("1c1a2a"), col("4a4664"), col("0a0a12"), GOLD, 7))); crownbeads(m, 6, -2.8, 9, 6.1, [col("ffffff"), col("7af0ff"), col("ff9a8a")], 3.8)
    cape(m, lambda i, e: cloth(*BL, 2.4, GOLD if e else None, .9, GOLDL, i, 0, patt("wave", col("7ab0f0"), 3)), 10.4, 15)
    m.add("scepter", "right_hand", (0, 1.4, 0), (0, 0, 0), (-.6, -13, -.6, 1.2, 24, 1.2, goldm(10)), (-1.3, -14.4, -1.3, 2.6, 1.8, 2.6, goldm(11)), (-1.6, -18, -1.6, 3.2, 3.2, 3.2, orb(col("5ac8ff"), col("ffffff"))), (-.9, 10.6, -.9, 1.8, 1.4, 1.8, goldm(12)))
    for k in range(4): a = k * math.pi / 2 + .78; m.add("c_s%d" % k, "scepter", (1.7 * math.cos(a), -14, 1.7 * math.sin(a)), (-.0, -a, .28), (-.35, -5.6, -.35, .7, 5.8, .7, goldm(13)))
    m.add("pearl", "left_hand", (0, 3.8, 0), (0, 0, 0), (-1.7, -1.7, -1.7, 3.4, 3.4, 3.4, orb(col("9ae8ff"), S)), (-2.1, -1, -1, 4.2, 2, 2, orb(col("9ae8ff"), S)), (-1, -2.1, -1, 2, 4.2, 2, orb(col("9ae8ff"), S)), (-1, -1, -2.1, 2, 2, 4.2, orb(col("9ae8ff"), S)))
    m.paint(); return m
def badge(F):
    r = np.hypot(F.u - .5, F.v - .5) * 2; th = np.arctan2(F.v - .5, F.u - .5); c = np.ones(F.u.shape + (1,)) * GOLD; s = np.sin(r * 11 - th * 2); c = np.where((s > .2)[..., None], GOLDH, c); c = np.where((s < -.7)[..., None], GOLDL, c); c = np.where((r < .26)[..., None], col("ff6a4a"), c); F.a = np.where((r > 1) & (F.name in ("north", "south")), 0, 1); return np.where((r > .88)[..., None], GOLDL, c)
# ================================================================= 훔바바: 삼나무 숲의 파수꾼. 얽힌 창자 얼굴, 사자 갈기와 앞발, 소뿔, 뱀 꼬리, 일곱 광휘
def humbaba():
    m = Model("humbaba", "Humbaba", 256, 128); SK = col("8a6a48"); BR = V3("6a4a30", "33201a", "a88058"); MA = V3("5a3018", "2a120a", "b06a30"); MO = V3("4a7a30", "244014", "98c85a"); GU, GUL, GUH = V3("c8705a", "6a2420", "f0a890"); WO = V3("5a4028", "2c1c10", "8a6a44"); SN = V3("4a7a2a", "1e3a14", "a0d850"); SC = scale_mat(col("c8a040"), col("6a4a14"), col("ffe08a"), 5, 4, None, None, 0, 5)
    fu = lambda s, t=0: pelt(*BR, s, tip=t)
    def gut(F):      # 창자처럼 얽힌 얼굴
        w = fbm(F.x * .5, F.y * .5, F.z * .5, 4) * 5; v = np.sin((F.y * 1.5 + 1.6 * np.sin(F.x * 1.3 + w * .5) + w) * 1.7); c = mix(GUL, GU, v * .9 + .5); c = np.where((v > .75)[..., None], GUH, c); c = np.where((v < -.8)[..., None], GUL * .5, c)
        if F.name == "north": x, y = np.abs(F.x), F.y + 8; e = np.hypot((x - 2) / 1.35, (y - 3.4) / .8) < 1; ir = np.hypot((x - 2) / .75, (y - 3.4) / .7) < 1; c = np.where((np.hypot((x - 2) / 1.7, (y - 3.4) / 1.15) < 1)[..., None], GUL * .4, c); c = np.where(e[..., None], col("ffd23a"), c); F.glow = np.where(e, 1, 0); c = np.where((ir & (x > 1.8) & (x < 2.2))[..., None], col("180804"), c); mo = (np.abs(y - 6.3) < .8) & (x < 2.6); c = np.where(mo[..., None], col("2a0808"), c); t = mo & ((F.i % 4) < 2) & (np.abs(y - 6.3) > .3); c = np.where(t[..., None], col("f0e0b8"), c)
        return rim(F, c, 1.08, .8)
    bark = lambda s: rock(WO[0], WO[2], (MO[1], MO[0], MO[2]), s, 2.6, .1, .3)
    human(m, SK, 10, 6, 4.8, 4.8, fu(1, .6), fu(2), fu(3), fu(4), pelt(col("c89a5a"), col("7a5428"), col("f0cc8a"), 5), fu(6), SC, SC, gut, True, 7.2)
    m.add("bark_ch", "chest", (0, 0, 0), (0, 0, 0), (-5.6, -7.6, -3.7, 4.4, 5.6, 7.4, bark(3)), (1.6, -7.4, -3.6, 4, 4.8, 7.2, bark(4)), (-3, -3, -3.6, 6, 3, .8, bark(5))); m.add("kilt", "hips", (0, -.6, 0), (0, 0, 0), (-5.4, 0, -3.4, 10.8, 2, 6.8, bark(6)), (-5, 1.6, -3.2, 10, 5, .1, fringe(*MO, 3)), (-5, 1.6, 3.2, 10, 5, .1, fringe(*MO, 4)))
    m.add("mane", "head", (0, -4, .4), (0, 0, 0), (-5.6, -5.4, -2, 11.2, 11, 5, pelt(*MA, 7, tip=2.4)), (-4.9, -4.8, 2.6, 9.8, 11, 2.4, pelt(*MA, 8, tip=3)), (-4.4, -5, -4.6, 8.8, 1.6, 3.4, pelt(*MA, 9, tip=.6)))
    for i in range(9): a = math.pi * (.0 + i / 8 * 1.0) + math.pi; m.add("tuftm%d" % i, "head", (5 * math.cos(a), -4 + 5 * math.sin(a), -.6), (0, 0, a - math.pi / 2 + math.pi), (-1.7, -5, 0, 3.4, 5.4, 0, fringe(*MA, i, True)))
    m.add("beard0", "head", (0, -.4, -4), (.08, 0, 0), (-3.4, 0, -.3, 6.8, 6, .6, pelt(*MA, 12, tip=3)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("horn_" + n, "head", (s * 3.8, -7, -.6), (0, 0, s * 1.35), (-1.3, -3.4, -1.3, 2.6, 3.8, 2.6, bone(col("6a5a44"), col("33281c"), None, True, 1, 1.2))); m.add("horn1_" + n, "horn_" + n, (0, -3.1, 0), (-.15, 0, s * -.6), (-1.05, -3.8, -1.05, 2.1, 4, 2.1, bone(col("9a8a68"), col("5a4c34"), None, True, 2, 1.2))); m.add("horn2_" + n, "horn1_" + n, (0, -3.5, 0), (-.2, 0, s * -.65), (-.7, -4, -.7, 1.4, 4.2, 1.4, bone(col("e8dcb8"), col("a8986c"), col("fff8e0"), True, 3)))
        sd = "right" if s < 0 else "left"; m.add("shpad_" + n, sd + "_arm", (s * .4, -1.4, 0), (0, 0, s * .15), (-3.2, -1.6, -3, 6.4, 3.4, 6, bark(12 + s)), (-2.8, 1.4, -2.7, 5.6, 4.4, .1, fringe(*MO, 14)))
        for k in range(3): m.add("twig%d_%s" % (k, n), "shpad_" + n, (s * (.4 + .7 * k), -1.4, -1.6 + 1.6 * k), (-.25 + .25 * k, 0, s * (.3 + .2 * k)), (-.4, -3.6 + .5 * k, -.4, .8, 4 - .5 * k, .8, bark(15)), (-1.6, -4.6 + .5 * k, -1.2, 3.2, 1.8, 2.4, pelt(*MO, 16 + k, tip=.8)))
        for k in range(4): m.add("c_a%d%s" % (k, n), sd + "_hand", ((k - 1.5) * .85, 2.2, -1.2), (.45, 0, 0), (-.32, 0, -.4, .64, 2.6, .8, claw_y(col("2a1c14"), col("f0e0b8"))))
        for k in range(3): m.add("c_f%d%s" % (k, n), sd + "_foot", ((k - 1) * 1.6, .4, -3.4), (.25, (1 - k) * .2, 0), (-.5, -.5, -2.4, 1, 1.4, 2.8, horn_z(col("4a3424"), col("1c120c"), col("d8c898"), k)))
        m.add("c_h" + n, sd + "_foot", (0, .3, 2.2), (-.2, 0, 0), (-.45, -.4, 0, .9, 1.2, 2.4, horn_z(col("4a3424"), col("1c120c"), col("d8c898"), 5)))
    ss = scale_mat(SN[0], SN[1], SN[2], 5, 4, (col("d8c878"), col("8a7a3a")), GOLDH, .05, 40); chain(m, "tail", "hips", (0, .2, 2.4), 6, 3, (.35, 0, 0), (0, 0, 0), lambda i: [(-1.3 + .08 * i, -1.3 + .08 * i, -.2, 2.6 - .16 * i, 2.6 - .16 * i, 3.5, scale_mat(SN[0], SN[1], SN[2], 5, 4, (col("d8c878"), col("8a7a3a")), GOLDH, .05, 40 + i))])
    m.add("snake", "tail5", (0, 0, 3), (0, 0, 0), (-1.5, -1.2, 0, 3, 2.2, 3.4, ss), (-1.1, -.8, 3, 2.2, 1.6, 2, ss), (-1.55, -.9, 1.8, .3, .8, 1, solid(col("ffd23a"), 0, 0, 1)), (1.25, -.9, 1.8, .3, .8, 1, solid(col("ffd23a"), 0, 0, 1)), (-.15, .4, 4.6, .3, .2, 2.4, solid(col("d83a4a")))); m.add("sjaw", "snake", (0, .9, .4), (0, 0, 0), (-1, 0, 0, 2, .6, 4.4, ss))
    for i in range(7): c = [col("ffe08a"), col("9affc0"), col("8ad8ff"), col("ffb0f0"), col("ffb06a"), col("d8ff8a"), col("ffffff")][i]; m.add("aura%d" % i, "hips", (0, 0, 0), (0, 0, 0), (-1.2, -1.2, -1.2, 2.4, 2.4, 2.4, orb(c, c * .7)), (-2.6, -.1, -.1, 5.2, .2, .2, solid(c, 0, 0, 1)), (-.1, -2.6, -.1, .2, 5.2, .2, solid(c, 0, 0, 1)))
    m.paint(); return m
def claw_y(a, b): return lambda F: rim(F, mix(a, b, F.v if F.side else 1.0 * F.u * 0 + .5), 1.15, .75)
ALL = dict(thor=thor, odin=odin, loki=loki, shun=shun, dragon_king=dragon_king, humbaba=humbaba)
def idle(m, n):
    P = {"right_arm": {"rot": (-.15, 0, .12)}, "left_arm": {"rot": (.05, 0, -.14)}, "right_fore": {"rot": (-.35, 0, 0)}, "left_fore": {"rot": (-.3, 0, 0)}, "cape0": {"rot": (.1, 0, 0)}, "cape1": {"rot": (-.03, 0, 0)}, "right_leg": {"rot": (-.05, 0, .04)}, "left_leg": {"rot": (.08, 0, -.04)}}
    for q in ("spear", "scepter"):
        if q in m.parts: P["right_arm"] = {"rot": (-.45, 0, .3)}; P["right_fore"] = {"rot": (-.7, 0, -.2)}; P[q] = {"rot": (1.15, 0, -.1)}
    if "zither" in m.parts: P["zither"] = {"scale": (0, 0, 0)}
    if n == "thor": [P.__setitem__(p, {"scale": (0, 0, 0)}) for p in m.parts if p.startswith("plate_")]
    if n == "shun": [P.__setitem__("orb%d" % i, {"scale": (0, 0, 0)}) for i in range(5)]
    if n == "humbaba":
        for i in range(7): a = i * 2 * math.pi / 7; P["aura%d" % i] = {"pos": (11 * math.cos(a), -8 + 2 * math.sin(a * 2), 9 * math.sin(a))}
        for i in range(6): P["tail%d" % i] = {"rot": ((-.35 if i > 1 else .1), .1, 0)}
        P["snake"] = {"rot": (.5, 0, 0)}
    return P
if __name__ == "__main__":
    import sys
    o = Image.new("RGB", (2400, 1700)); k = 0
    for n, f in ALL.items():
        m = f(); print(n, m.used, m.th, sum(len(p["boxes"]) for p in m.parts.values())); P = idle(m, n); a = render(m, P, 28, 6, 17, (430, 850), (0, 2, 0)); b = render(m, P, 12, 2, 32, (370, 420), (0, -5, 0)); c = render(m, P, 205, 8, 11, (370, 430), (0, 2, 0)); x, y = (k % 3) * 800, (k // 3) * 850; o.paste(a, (x, y)); o.paste(b, (x + 430, y)); o.paste(c, (x + 430, y + 420)); k += 1
    o.save("/tmp/m/h.png")
