"""초반 몹 새 모델 2차 (2026-12-27): 갓파·물귀신·어둑시니·드라우그·구울(하이에나 둔갑 포함)."""
from rig import *
from beasts import V3
from beasts2 import felid_leg
from humans import claw_y
from folk import nob, wetskin, finm
from early import legs, skinm
import sys
IV = bone(col("eee4ca"), col("a08e6c"), None, False, 2); IVU = bone(col("eee4ca"), col("a08e6c"), None, True, 2)
def glowbox(c0, c1, g=1.0): return lambda F: (setattr(F, "glow", np.full(F.u.shape, g)), mix(c0, c1, np.clip(np.hypot((F.u - .5) * 2, (F.v - .5) * 2), 0, 1)))[1]

# ================================================================= 갓파
def kappa(dry=False):
    m = Model("kappa_dry" if dry else "kappa", "Kappa", 256, 256); SK = V3("7a8a58", "4c5638", "a0aa7c") if dry else V3("4f8a4a", "2a5434", "8cc070"); PL = V3("d8c884", "9a8448", "f2e8b4"); SH = V3("5a4a2a", "2c2212", "8e7a48"); BK = V3("d8a02c", "8a5c12", "f6d468"); HA = V3("1c1a18", "0a0908", "4a4238"); RO = V3("b89a58", "6e5426", "e0c888"); NA = claw_y(col("4a4a30"), col("16160e"))
    def frog(s=0):      # 개구리 살갗: 매끈한 바탕에 짙은 얼룩과 잔 혹
        def f(F):
            n = fbm(F.x * .6, F.y * .6, F.z * .6, s); c = mix(SK[1], SK[0], np.clip(.25 + 1.1 * n, 0, 1)); cid, e = voronoi(F.x / 1.7 + 9, F.y / 1.7 + 9, F.z / 1.7 + 9, s + 2); c = np.where(((cid > .68) & (e > .22))[..., None], SK[1] * .9, c); d = hsh(F.i // 2, F.j // 2, F.i * 0 + s) > .955; c = np.where(d[..., None], SK[2], c)
            return rim(F, c * (1.1 - .24 * F.v if F.side else np.ones_like(F.u))[..., None], 1.08, .8)
        return f
    sk = frog; hr = lambda s, r=1.0: nob(hair(HA[0], HA[1], HA[2], s, r)); rope = lambda F: rim(F, mix(RO[1], RO[0], np.abs(((F.i + F.j) % 6) / 3 - 1)), 1.1, .8)
    def plast(F): c = PL[0] * (.86 + .24 * fbm(F.x, F.y, F.z, 5))[..., None]; r = (F.y % 1.9) < .3; mid = np.abs(F.x) < .16; return rim(F, np.where((r | mid)[..., None], PL[1], c), 1.1, .8)
    def scute(s):       # 등딱지: 육각 판과 이끼
        def f(F):
            a, b = (F.x, F.y) if F.name in ("north", "south") else (F.z, F.y) if F.side else (F.x, F.z); cid, e = voronoi(a / 2.3 + 11, b / 2.3 + 11, F.x * 0 + .5, 4); c = mix(SH[1], SH[0], np.clip(e * 3, 0, 1)); c = np.where((np.abs(e - .34) < .05)[..., None], SH[2], c); mo = fbm(a * .6, b * .6, F.x * 0, s + 3) > .6; c = np.where(mo[..., None], mix(c, col("4a6a30"), .65), c); return rim(F, c * (.9 + .2 * cid)[..., None], 1.1, .75)
        return f
    m.add("hips", None, (0, 13, 0), (0, 0, 0), (-3.4, -1.6, -2.4, 6.8, 3.4, 4.8, sk(1)), (-3.8, -1.7, -2.8, 7.6, 1.1, 5.6, rope))
    m.add("cuke", "hips", (3.3, -.9, -2.6), (.1, 0, -.18), (-.8, 0, -.8, 1.6, 4.6, 1.6, lambda F: rim(F, np.where(((F.i % 3 == 0) | (hsh(F.i, F.j, F.i * 0 + 3) > .9))[..., None], col("8cc04a"), col("2f6a24")), 1.15, .75)), (-.3, -.7, -.3, .6, .9, .6, solid(col("6a8a3a"))))
    m.add("waist", "hips", (0, -1.2, 0), (0, 0, 0), (-3.7, -3.8, -2.6, 7.4, 4.4, 5.2, sk(2)), (-2.7, -3.9, -3, 5.4, 4.2, .7, plast))
    m.add("chest", "waist", (0, -3.4, 0), (0, 0, 0), (-4, -5.4, -2.6, 8, 5.9, 5.2, sk(3)), (-2.9, -5, -3.05, 5.8, 5.4, .8, plast))
    m.add("shell", "chest", (0, .6, 2.3), (-.06, 0, 0), (-4.6, -6.6, -.2, 9.2, 11, 1.5, scute(4)), (-5, -5.6, .1, 10, 9, .9, bone(SH[2], SH[1], None, True, 5)), (-3.8, -5.6, 1.1, 7.6, 9.2, 1.4, scute(6)), (-2.5, -4.4, 2.2, 5, 7, 1, scute(7)))
    m.add("head", "chest", (0, -5, -.7), (0, 0, 0), (-1.7, -.8, -1.4, 3.4, 1.8, 2.9, sk(8)), (-3.7, -6.4, -3.5, 7.4, 6, 7, sk(9)))
    m.add("beak", "head", (0, -2.7, -3.3), (.1, 0, 0), (-1.9, -.9, -1.8, 3.8, 1.6, 2.2, bone(BK[0], BK[1], None, True, 10)), (-1.3, -.7, -3.2, 2.6, 1.3, 1.6, bone(BK[0], BK[1], None, True, 11)), (-.7, -.2, -3.9, 1.4, 1.4, 1, bone(BK[2], BK[1], None, True, 12)))
    m.add("jaw", "head", (0, -1.9, -3), (.05, 0, 0), (-1.5, 0, -2.6, 3, .9, 2.9, bone(BK[0], BK[1], None, True, 13)), (-1.1, -.15, -2.3, 2.2, .3, 2.4, solid(col("7a2a30"))))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("eye_" + n, "head", (s * 2.1, -4.2, -3.3), (0, s * -.2, 0), (-1.2, -1.1, -.7, 2.4, 2.2, 1.6, eyem(col("ffd84a"), col("fff4a8"), col("1a1408"), col("f0ecc8"), .8)), (-1.35, -1.5, -.85, 2.7, .8, 1.9, sk(14)))
        m.add("cheek_" + n, "head", (s * 3.5, -1.8, .4), (0, s * -.5, 0), *(((0, -1.6, 0, 2.2, 3.2, 0) if s > 0 else (-2.2, -1.6, 0, 2.2, 3.2, 0)) + (finm(col("6ab05a"), SK[1], SK[2], 3, False, 3),),))
        m.add("hairs_" + n, "head", (s * 3.6, -5.6, .3), (0, 0, s * -.24), (-.5, 0, -2.9, 1, 4.2, 6, hr(15 + s, 1.8)))
    # 접시: 테두리·물, 둘레의 짧은 머리
    m.add("dish", "head", (0, -6.4, 0), (0, 0, 0), (-3.2, -.9, -3.2, 6.4, 1.1, 6.4, bone(col("e8e0cc"), col("b0a488"), None, True, 17)), *(((-2.6, -1.05, -2.6, 5.2, .3, 5.2, lambda F: rim(F, np.where((voronoi(F.x + 5, F.z + 5, F.x * 0, 3)[1] < .1)[..., None], col("7a6a4c"), col("c8b890")), 1, .8)),) if dry else ((-2.6, -1.15, -2.6, 5.2, .5, 5.2, lambda F: (setattr(F, "glow", np.full(F.u.shape, .45)), mix(col("2a7ac0"), col("c0f0ff"), np.clip((np.sin(np.hypot(F.x, F.z) * 5) * .5 + .5) * .7, 0, 1)))[1]),)))
    m.add("mop", "head", (0, -5.8, 0), (0, 0, 0), (-4.1, -.9, -3.9, 8.2, 1.5, 7.8, hr(18, 0)), (-3.9, .4, -4.05, 7.8, 1.5, 1, hr(19, 1.2)))
    m.add("hairb", "head", (0, -5.3, 3.4), (.2, 0, 0), (-3.9, 0, -.4, 7.8, 4.6, 1, hr(20, 2)))
    legs(m, 1.35, lambda s: sk(21), lambda s: sk(22), 4.8, 4, .6, 2.1)
    for s, sd, n in ((-1, "right", "r"), (1, "left", "l")):
        m.add(sd + "_foot", sd + "_shin", (0, 4, 0), (0, 0, 0), (-1.3, -.6, -1.4, 2.6, 2.2, 2.8, sk(23)), (-1.7, .8, -3.4, 3.4, .75, 4, sk(24)))
        m.add("web_" + n, sd + "_foot", (0, 1.35, -3), (0, 0, 0), (-2.3, 0, -2.2, 4.6, .15, 3, lambda F: (setattr(F, "a", np.where((F.z - F.box[2]) / 3 < .45 * np.abs(((F.u * 3) % 1) - .5) * 2 * (1 if not F.side else 0), 0, 1)), np.where(((np.abs(((F.u * 3) % 1) - .5) < .14) & (not F.side))[..., None], SK[2], SK[1] * 1.25))[1]))
        for k in range(3): m.add("c_f%d%s" % (k, n), sd + "_foot", ((k - 1) * 1.35, 1.1, -4.4), (.15, (k - 1) * -.2, 0), (-.3, -.3, -1.3, .6, .6, 1.5, claw(col("4a4a30"), col("16160e"))))
        m.add(sd + "_arm", "chest", (s * 4.5, -4, 0), (0, 0, 0), (-1.15, -1.2, -1.25, 2.3, 6.2, 2.5, sk(25)))
        m.add(sd + "_fore", sd + "_arm", (0, 4.8, 0), (0, 0, 0), (-1, -.3, -1.1, 2, 5.6, 2.2, sk(26)))
        m.add("finr_" + n, sd + "_fore", (0, 2.4, 1), (0, 0, 0), (0, -2.2, 0, 0, 4.4, 2, lambda F: (setattr(F, "a", np.where((F.z - F.box[2]) / 2 > .5 + .5 * np.sin(F.v * math.pi) - .2 * ((F.j // 3) % 2), 0, 1)), np.where((F.j % 5 == 0)[..., None], SK[2], col("6ab05a")))[1]))
        m.add(sd + "_hand", sd + "_fore", (0, 5.1, 0), (0, 0, 0), (-.8, 0, -1.4, 1.6, 1.8, 2.8, sk(27)), (-.15, 1.4, -1.7, .3, 2, 3.4, finm(col("6ab05a"), SK[1], SK[2], 4, False, 3)))
        for k in range(4): a = k - 1.5; m.add("fing%d%s" % (k, n), sd + "_hand", (0, 1.6, a * .85), (a * .16, 0, s * .1), (-.35, 0, -.35, .7, 1.8, .7, sk(28))); m.add("c_h%d%s" % (k, n), "fing%d%s" % (k, n), (0, 1.6, 0), (0, 0, s * .2), (-.25, 0, -.25, .5, 1.1, .5, NA))
    m.paint(); return m

# ================================================================= 물귀신
def water_ghost():
    m = Model("water_ghost", "WaterGhost", 256, 256); SK, SKD, VN = col("b4c6cc"), col("6e8894"), col("3e5e70"); WH = V3("cdd6d8", "8498a0", "f2f7f6"); HA = V3("12161a", "050708", "3a4a54"); GR = col("3c5a3a")
    sk = lambda s=0: skinm(SK, SKD, VN, s); hr = lambda s, r=0.0: nob(hair(HA[0], HA[1], HA[2], s, r))
    def so(s, rag=0.0, wet=.5):         # 물에 젖은 소복: 아래로 갈수록 푸르스름하고 물때가 낀다
        g = cloth(WH[0], WH[1], WH[2], 1.9, None, .5, None, s, rag)
        def f(F):
            c = g(F); t = np.clip(wet * (.35 + F.v) + .5 * (fbm(F.x * .5, F.y * .3, F.z * .5, s) - .5), 0, .8) if F.side else .2 * np.ones_like(F.u); c = mix(c, col("6c8a92"), t); st = noise(F.x * 1.1 + F.z * 1.1, F.y * .15, F.x * 0, s + 5) > .74; c = np.where((st & (F.v > .3) & F.side)[..., None], mix(c, GR, .45), c); return c
        return nob(f) if rag else f
    def face(F):
        c = hface(SK, col("3a4a52"), col("eaf8ff"), col("2a3c4a"), .4, -.5, None, None, 7.2, sclera=col("060a0e"), eyeglow=1.0, seed=3)(F)
        if F.name == "north":           # 퀭하게 번진 눈가, 벌어진 입에서 흐르는 물
            b = F.box; x = F.x - b[0] - b[3] / 2; y = F.y - b[1]; ax = np.abs(x); so_ = (np.hypot((ax - 1.75) / 1.25, (y - 4.1) / .95) < 1) & (F.glow <= 0); c = np.where(so_[..., None], col("10181e"), c); dr = (np.abs(ax - 1.75) < .3) & (y > 4.8) & (y < 6.4 + .6 * np.sign(x)); c = np.where(dr[..., None], mix(c, col("1a2a34"), .8), c); mo = np.hypot(x / 1.0, (y - 6.5) / .85) < 1; c = np.where(mo[..., None], col("0a0e14"), c); w = (ax < .35) & (y > 7); c = np.where(w[..., None], col("5a8aa0"), c)
        return c
    red = cloth(col("4a5a64"), col("26323a"), col("7a8e98"), 1.0, None, .5, None, 2)
    m.add("hips", None, (0, 12, 0), (0, 0, 0), (-3.4, -1.6, -2.1, 6.8, 3, 4.2, so(1)))
    m.add("waist", "hips", (0, -1, 0), (0, 0, 0), (-3.3, -4.2, -1.9, 6.6, 4.8, 3.8, so(2)), (-3.6, -4.6, -2.2, 7.2, 1.3, 4.4, red))
    m.add("chest", "waist", (0, -3.8, 0), (0, 0, 0), (-3.9, -6, -2.1, 7.8, 6.4, 4.2, so(3, 0, .3)))
    for s, n in ((-1, "r"), (1, "l")): m.add("git_" + n, "chest", (s * 1.4, -4, -2.3), (0, 0, s * .42), (-.65, -2.6, -.2, 1.3, 6, .5, cloth(WH[2], WH[0], col("ffffff"), 1, None, .5, None, 4)))
    m.add("rib0", "chest", (.9, -1.2, -2.5), (-.05, 0, .1), (-.55, 0, -.15, 1.1, 5, .3, nob(red))); m.add("rib1", "rib0", (0, 4.8, 0), (0, 0, 0), (-.55, 0, -.13, 1.1, 5.4, .26, nob(cloth(col("4a5a64"), col("26323a"), col("7a8e98"), 1, None, .5, None, 6, 1.4))))
    m.add("head", "chest", (0, -5.8, -.4), (0, 0, 0), (-1.3, -.8, -1.2, 2.6, 2, 2.4, sk(8)), (-3.6, -8, -3.4, 7.2, 8, 6.8, face))
    m.add("scalp", "head", (0, -8, 0), (0, 0, 0), (-3.95, -.6, -3.6, 7.9, 1.8, 7.5, hr(9)), (-3.9, 1, .2, 7.8, 7.2, 3.7, hr(10)))
    # 얼굴 앞으로 갈라져 흘러내린 머리, 가슴까지
    for s, n, w in ((-1, "r", 3.1), (1, "l", 2)):
        x0 = -3.9 if s < 0 else 3.9 - w
        m.add("lock0_" + n, "head", (0, -7.8, -3.55), (-.04, 0, 0), (x0, 0, -.45, w, 8, .9, hr(11 + s))); m.add("lock1_" + n, "lock0_" + n, (0, 7.8, 0), (.05, 0, 0), (x0 + .2, 0, -.4, w - .4, 7.6 if s < 0 else 5.6, .8, hr(13 + s, 3.4)))
        m.add("side0_" + n, "head", (s * 3.7, -7.4, -.6), (0, 0, s * -.05), (-.45, 0, -2.6, .9, 8.4, 5.6, hr(15 + s))); m.add("side1_" + n, "side0_" + n, (0, 8.2, .2), (0, 0, s * -.03), (-.4, 0, -2, .8, 6, 4.4, hr(17 + s, 3)))
    m.add("strand", "head", (.7, -7.8, -3.75), (-.03, 0, -.03), (-.35, 0, -.25, .7, 8.6, .4, hr(19, 2)))
    p, at = "head", (0, -7.6, 3.5)
    for i, l in enumerate((8, 6, 6, 5)): w = (7.8, 7.6, 6.8, 5.6)[i]; m.add("hairb%d" % i, p, at, ((.1, 0, 0, 0)[i], 0, 0), (-w / 2, 0, -.6, w, l + .2, 1.2, hr(20 + i, 3.6 if i == 3 else 0))); p, at = "hairb%d" % i, (0, l, 0)
    m.add("weedh", "head", (-2.2, -8.2, 1), (0, 0, .1), (-.5, -.5, -1.2, 1, .8, 3.6, solid(GR, .3, 3)), (-1.9, -.2, .6, 1.7, .4, .8, solid(GR, .3, 4)), (-2.2, 0, .6, .5, 6.4, .7, nob(hair(GR, GR * .5, GR * 1.6, 5, 2))))
    # 치마: 앞·뒤·옆 폭, 아래 끝은 물에 풀린 듯 해졌다
    for nm, z, r in (("skirtf", -2, -.05), ("skirtb", 2, .1)): m.add(nm + "0", "hips", (0, 0, z), (r, 0, 0), (-3.7, 0, -.4, 7.4, 6.6, .9, so(24, 0, .7))); m.add(nm + "1", nm + "0", (0, 6.4, 0), (0, 0, 0), (-4.1, 0, -.4, 8.2, 5.4, .9, so(25, 2.8, 1.0)))
    for s, n in ((-1, "r"), (1, "l")): m.add("skirts0_" + n, "hips", (s * 3.3, 0, 0), (0, 0, s * -.1), (-.45, 0, -2.3, .9, 6.6, 4.8, so(26 + s, 0, .7))); m.add("skirts1_" + n, "skirts0_" + n, (0, 6.4, 0), (0, 0, s * -.02), (-.4, 0, -2.6, .8, 5, 5.4, so(28 + s, 2.6, 1.0)))
    legs(m, 1.1, lambda s: sk(30), lambda s: sk(31), x=1.6)
    for s, sd, n in ((-1, "right", "r"), (1, "left", "l")):
        m.add(sd + "_foot", sd + "_shin", (0, 4.6, 0), (0, 0, 0), (-1.05, -.4, -1.1, 2.1, 2, 2.3, sk(32)), (-1.1, .5, -3, 2.2, 1.1, 2.2, sk(33)))
        m.add(sd + "_arm", "chest", (s * 4.5, -4.8, 0), (0, 0, 0), (-1.5, -1.3, -1.6, 3, 6.6, 3.2, so(34, 0, .35)))
        m.add(sd + "_fore", sd + "_arm", (0, 4.9, 0), (0, 0, 0), (-.8, 0, -.85, 1.6, 6.6, 1.7, sk(35)), (-1.8, -.5, -1.9, 3.6, 5, 3.8, so(36, 0, .5)))
        m.add("sleeve_" + n, sd + "_fore", (0, 3, .6), (0, 0, 0), (-1.75, 0, -.8, 3.5, 6, 3, so(37, 2, .9)))          # 늘어진 소매 배래
        m.add(sd + "_hand", sd + "_fore", (0, 6.1, 0), (0, 0, 0), (-.6, 0, -1.1, 1.2, 2, 2.2, sk(38)))
        for k in range(4): a = k - 1.5; m.add("fing%d%s" % (k, n), sd + "_hand", (0, 1.8, a * .6), (a * .1, 0, s * .06), (-.27, 0, -.26, .54, 2.2, .52, sk(39))); m.add("c_h%d%s" % (k, n), "fing%d%s" % (k, n), (0, 2, 0), (0, 0, s * .12), (-.2, 0, -.2, .4, 1.5, .4, claw_y(col("5a6a70"), col("1c262c"))))
    m.paint(); return m

# ================================================================= 어둑시니
def eodukshini():
    m = Model("eodukshini", "Eodukshini", 256, 256); D = V3("100c1a", "040308", "2a2140"); PU = col("6a4ad0")
    def sh(s, rag=0.0, up=0.0, vein=.0):    # 뭉친 어둠: 연기처럼 흐르는 결, 해진 끝
        def f(F):
            w = fbm(F.x * .5 + 2, F.y * .28 + s, F.z * .5, s); st = np.sin((F.x + F.z) * 1.4 + 6 * w + F.y * .25); c = mix(D[0], D[2], np.clip(st * .6, 0, 1) * .8); c = mix(c, D[1], np.clip(-st * .8, 0, 1))
            if vein: v = np.abs(noise(F.x * .7 + 5, F.y * .45, F.z * .7, s + 9) - .5) < .022; c = np.where(v[..., None], PU, c); F.glow = np.where(v, vein, 0)
            if F.side:
                n = noise((F.x + F.z) * 1.3 + 3, F.x * 0, F.x * 0, s + 4); lo = (1 - F.v) * F.H / K; hi = F.v * F.H / K
                if rag: F.a = np.where(lo < rag * (.15 + .85 * n), 0, F.a)
                if up: F.a = np.where(hi < up * (.3 + .7 * n), 0, F.a)
            elif (F.name == "bottom" and rag) or (F.name == "top" and up): F.a = np.zeros_like(F.u)
            return c
        return f
    def face(F):
        c = sh(8)(F)
        if F.name == "north":           # 휑하게 빛나는 두 눈, 귀까지 찢어진 옅은 입
            b = F.box; x = F.x - b[0] - b[3] / 2; y = F.y - b[1]; ax = np.abs(x); r = np.hypot((ax - 1.75) / 1.05, (y - 3.5 - (1.75 - ax) * .35) / .78); e = r < 1; c = np.where((r < 1.5)[..., None], mix(c, col("4a3a8a"), .5), c); c = np.where(e[..., None], mix(col("ffffff"), col("c8c0ff"), np.clip(r, 0, 1)), c); pu = np.hypot((ax - 1.75) / .2, (y - 3.6) / .26) < 1; c = np.where(pu[..., None], col("080610"), c)
            my = 5.9 - .1 * ax * ax + .32 * (np.abs((x * 1.7) % 1 - .5) * 2 - .5); mo = (np.abs(y - my) < .17) & (ax < 3); c = np.where(mo[..., None], col("8a7ae0"), c); F.glow = np.where(e & ~pu, 1.0, np.where(mo, .55, np.where(r < 1.5, .25, 0)))
        return c
    m.add("hips", None, (0, 12, 0), (0, 0, 0), (-2.8, -1.8, -1.7, 5.6, 3.6, 3.4, sh(1)))
    m.add("waist", "hips", (0, -1, 0), (0, 0, 0), (-2.7, -4.6, -1.6, 5.4, 5.4, 3.2, sh(2, 0, 0, .5)))
    m.add("chest", "waist", (0, -4, 0), (0, 0, 0), (-4.2, -6, -2.2, 8.4, 6.4, 4.4, sh(3, 0, 0, .5)), (-4.9, -6.4, -2.6, 9.8, 5.2, 5.2, sh(4, 2.6)))
    m.add("head", "chest", (0, -6.2, -.6), (0, 0, 0), (-1.3, -.8, -1.2, 2.6, 2, 2.4, sh(5)), (-3.7, -7.6, -3.5, 7.4, 7.6, 7, face), (-4, -8, -3.1, 8, 5, 7, sh(6, 2.4)))
    # 머리와 어깨에서 피어오르는 어둠
    for i, (x, z, l, rz, rx) in enumerate(((-2.4, -1, 4.6, -.3, .1), (0, .8, 6, .04, -.2), (2.4, -.6, 5, .32, .05), (-1.2, 2.6, 4.4, -.14, -.5), (1.6, 2.4, 4.6, .2, -.5))): m.add("wisp%d" % i, "head", (x, -7.4, z), (rx, 0, rz), (-1.2, -l, -1.1, 2.4, l + .8, 2.2, sh(10 + i, 0, 3.6)))
    for s, n in ((-1, "r"), (1, "l")): m.add("smoke_" + n, "chest", (s * 4.2, -5.6, .3), (-.25, 0, s * .5), (-1.4, -4.4, -1.3, 2.8, 5, 2.8, sh(16 + s, 0, 3.6))); m.add("smoke2_" + n, "chest", (s * 2.2, -5.4, 1.8), (-.7, 0, s * .2), (-1.2, -4.4, -.8, 2.4, 5, 1.8, sh(19 + s, 0, 3.4)))
    p, at = "chest", (0, -5.6, 2.2)
    for i in range(4): w = (8.6, 9.2, 9, 8)[i]; m.add("cape%d" % i, p, at, ((.12, 0, 0, 0)[i], 0, 0), (-w / 2, 0, -.5, w, 5.2, 1, sh(22 + i, 4 if i == 3 else 0))); p, at = "cape%d" % i, (0, 5, 0)
    for nm, z, sd in (("tatf", -1.6, 0), ("tatb", 1.6, 1)): m.add(nm, "hips", (0, .8, z), ((-.05, .08)[sd], 0, 0), (-3.2, 0, -.4, 6.4, 8.4, .8, sh(27 + sd, 5)))
    for s, n in ((-1, "r"), (1, "l")): m.add("tats_" + n, "hips", (s * 2.8, .6, 0), (0, 0, s * -.1), (-.4, 0, -1.9, .8, 7.6, 3.8, sh(30 + s, 4.6)))
    legs(m, 1.15, lambda s: sh(32), lambda s: sh(33), x=1.7)
    for s, sd, n in ((-1, "right", "r"), (1, "left", "l")):
        m.add(sd + "_foot", sd + "_shin", (0, 4.6, 0), (0, 0, 0), (-1.2, -.5, -1.3, 2.4, 2.1, 2.6, sh(34)), (-1.4, .2, -3.4, 2.8, 1.4, 2.4, sh(35)))
        for k in range(3): m.add("c_f%d%s" % (k, n), sd + "_foot", ((k - 1) * .95, 1, -3.2), (.15, (k - 1) * -.2, 0), (-.3, -.3, -1.5, .6, .8, 1.7, solid(D[1], .1)))
        # 무릎 아래까지 늘어진 긴 팔
        m.add(sd + "_arm", "chest", (s * 4.7, -5, 0), (0, 0, 0), (-1.1, -1.2, -1.2, 2.2, 8.2, 2.4, sh(36)))
        m.add(sd + "_fore", sd + "_arm", (0, 6.8, 0), (0, 0, 0), (-.95, -.4, -1, 1.9, 8, 2, sh(37, 0, 0, .6)), (-1.4, .6, -1.5, 2.8, 5.4, 3, sh(38, 4)))
        m.add(sd + "_hand", sd + "_fore", (0, 7.4, 0), (0, 0, 0), (-.8, 0, -1.5, 1.6, 2.2, 3, sh(39)))
        for k in range(4): a = k - 1.5; m.add("fing%d%s" % (k, n), sd + "_hand", (0, 2, a * .85), (a * .16, 0, s * .1), (-.34, 0, -.34, .68, 2.8, .68, sh(40))); m.add("c_h%d%s" % (k, n), "fing%d%s" % (k, n), (0, 2.6, 0), (0, 0, s * .22), (-.24, 0, -.24, .48, 2.6, .48, claw_y(D[2], D[1])))
    m.paint(); return m

# ================================================================= 드라우그
def draugr(rage=False):
    m = Model("draugr_enraged" if rage else "draugr", "Draugr", 256, 256); SK, SKD, VN = col("6e93a4"), col("33505e"), col("1c3440"); IR = V3("5c6470", "a8b4c0", "2a3038"); LE = V3("3e2a1e", "1e130c", "6a4c36"); FU = V3("4a3c34", "231a15", "8a7668"); ICE = V3("b8e4f4", "6aa8c8", "f4fdff"); BE = V3("a8b8c0", "64747e", "e8f4f8"); EY = (col("5ae0ff"), col("e8fcff")) if not rage else (col("38b0ff"), col("ffffff"))
    def cr(mat, s, k=.018):             # 격노: 온몸의 금에서 푸른 한기가 샌다
        if not rage: return mat
        def f(F): c = mat(F); v = np.abs(noise(F.x * .8 + 4, F.y * .7, F.z * .8, s + 40) - .5) < k; F.glow = np.where(v, .9, F.glow if hasattr(F, "glow") and F.glow is not None else 0); return np.where(v[..., None], col("7ae8ff"), c)
        return f
    sk = lambda s=0: cr(skinm(SK, SKD, VN, s), s, .025)
    def frost(mat, s, top=.35):         # 위쪽에 앉은 서리
        def f(F): c = mat(F); n = fbm(F.x * 1.1, F.y * 1.1, F.z * 1.1, s); t = np.clip((n - .62 + (top * (1 - F.v) if F.side else (.3 if F.name == "top" else -.4))) * 3.2, 0, .9); return mix(c, ICE[2], t)
        return f
    ir = lambda s, w=1.0: metal(IR[0], IR[1], IR[2], None, s, w); fu = lambda s, t=1.2: nob(frost(pelt(FU[0], FU[1], FU[2], s, tip=t), s, .3)); le = lambda s, r=0.0: cloth(LE[0], LE[1], LE[2], 2.0, None, .5, None, s, r)
    def mail(s, rag=0.0):
        def f(F):
            a = (F.i + (F.j // 2 % 2) * 2) % 4; b = F.j % 2; c = np.where(((a < 2) & (b == 0))[..., None], IR[1] * .85, np.where((b == 1)[..., None], IR[2], IR[0])); ru = fbm(F.x * .8, F.y * .8, F.z * .8, s) > .58; c = np.where(ru[..., None], mix(c, col("6a3a1e"), .5), c) * (1.05 - .2 * F.v)[..., None]
            if rag and F.side: F.a = np.where((1 - F.v) * F.H / K < rag * noise((F.x + F.z) * 1.4, F.x * 0, F.x * 0, s), 0, F.a)
            return c
        return nob(f) if rag else f
    def ribs(F): c = np.zeros(F.u.shape + (3,)) + col("0c1a22"); r = np.abs(((F.y + .25 * np.abs(F.x)) % 1.25) - .62) < .34; c = np.where((r | (np.abs(F.x - F.box[0] - F.box[3] / 2) < .3))[..., None], col("cfd6cc") * (.8 + .3 * fbm(F.x, F.y, F.z, 3))[..., None], c); F.glow = np.where(~r, .35 if not rage else .9, 0); return np.where((F.glow > 0)[..., None] & rage, col("2a8ac0"), c)
    m.add("hips", None, (0, 12, 0), (0, 0, 0), (-4.4, -1.8, -2.8, 8.8, 3.2, 5.6, mail(1)), (-4.7, -2.1, -3.1, 9.4, 1.6, 6.2, metal(LE[0], LE[2], LE[1], None, 2, .6)), (-1.4, -2.5, -3.6, 2.8, 2.4, .8, metal(col("8a6a34"), col("d8b468"), col("4a3414"), None, 3)))
    m.add("waist", "hips", (0, -1.2, 0), (0, 0, 0), (-4.3, -4.4, -2.7, 8.6, 5, 5.4, mail(4)))
    m.add("chest", "waist", (0, -4, 0), (0, 0, 0), (-5.6, -7, -3.2, 11.2, 7.6, 6.4, mail(5)), (.6, -5.2, -3.4, 4, 4.8, .5, ribs), (-6.4, -8, -3.8, 12.8, 3.6, 7.6, fu(6)))
    m.add("strap", "chest", (-1, -3.4, -3.35), (0, 0, .62), (-.8, -5, -.3, 1.6, 9.4, .6, le(7)))
    for s, n in ((-1, "r"), (1, "l")): m.add("pad_" + n, "chest", (s * 6, -6.4, 0), (0, 0, s * .22), (-2.3, -1.6, -3, 4.6, 3, 6, ir(8)), (-2.6, .8, -3.3, 5.2, 1.8, 6.6, fu(9, 1))); m.add("spk_p" + n, "pad_" + n, (s * .6, -1.4, 0), (0, 0, s * .3), (-.6, -2.6, -.6, 1.2, 2.8, 1.2, IVU))
    m.add("head", "chest", (0, -7, -1.2), (0, 0, 0), (-1.8, -.8, -1.6, 3.6, 2, 3.2, sk(10)), (-3.8, -7.6, -3.6, 7.6, 7.8, 7.2, cr(hface(SK, col("d0dce0"), EY[0], col("1c2c36"), 1.4, 1.0, None, None, 7.6, sclera=col("04141c"), eyeglow=1.0, seed=6), 11)))
    m.add("eyes", "head", (0, -3.95, -3.7), (0, 0, 0), *((s * 1.75 - .55, -.4, -.12, 1.1, .8, .3, glowbox(EY[1], EY[0])) for s in (-1, 1)))
    # 서리 낀 쇠투구: 눈 가리개와 코 가리개, 한쪽 뿔은 부러졌다
    hm = lambda s: frost(ir(s), s, .5)
    m.add("helm", "head", (0, -5.2, 0), (0, 0, 0), (-4.2, -2.4, -4, 8.4, 2.6, 8, hm(12)), (-3.6, -4, -3.4, 7.2, 2, 6.8, hm(13)), (-2.3, -4.8, -2.2, 4.6, 1.2, 4.4, hm(14)), (-.6, -5, -4.2, 1.2, 5, 8.4, metal(col("8a6a34"), col("d8b468"), col("4a3414"), None, 15)), (-4.4, -.5, -4.25, 8.8, 1, .8, metal(col("8a6a34"), col("d8b468"), col("4a3414"), None, 16)), (-.6, .2, -4.4, 1.2, 3.2, .8, hm(17)), (-4.3, 0, -.6, .8, 4.4, 4.4, hm(18)), (3.5, 0, -.6, .8, 4.4, 4.4, hm(19)), (-3.8, 0, 3.4, 7.6, 3.6, .8, mail(20)))
    HN = lambda t0, t1: bone(col("cdbf9c"), col("6a583c"), None, True, 21)
    for s, n, br in ((-1, "r", False), (1, "l", True)):
        X = lambda w: 0 if s > 0 else -w
        m.add("hornA_" + n, "helm", (s * 3.9, -1.8, -.4), (0, s * .15, s * -.35), (X(3.2), -1.1, -1.1, 3.2, 2.2, 2.2, HN(0, 0)))
        if not br: m.add("hornB_" + n, "hornA_" + n, (s * 2.7, 0, 0), (0, 0, s * -.75), (X(3), -.85, -.85, 3, 1.7, 1.7, HN(0, 0))); m.add("hornC_" + n, "hornB_" + n, (s * 2.6, 0, 0), (0, 0, s * -.55), (X(2.8), -.5, -.5, 2.8, 1, 1, IVU))
    be = lambda s, r=2.0: nob(frost(hair(BE[0], BE[1], BE[2], s, r), s, .1))
    m.add("jaw", "head", (0, -1, -3), (.05, 0, 0), (-2.4, 0, -.9, 4.8, 1.3, 2.6, sk(22)), (-1.7, -.35, -.95, 3.4, .5, .4, lambda F: np.where((F.i % 4 < 3)[..., None], col("d8d0b4"), col("1a1410"))))
    m.add("beard0", "jaw", (0, .3, -.7), (-.1, 0, 0), (-3, 0, -.7, 6, 3.6, 1.7, be(23, 0))); m.add("beard1", "beard0", (0, 3.4, 0), (0, 0, 0), (-2.3, 0, -.6, 4.6, 3.8, 1.4, be(24, 1.8)))
    ic = lambda F: (setattr(F, "glow", np.full(F.u.shape, .25 if not rage else .7)), mix(ICE[2], ICE[1], F.v if F.side else .3 * np.ones_like(F.u)))[1]
    for i, (x, l) in enumerate(((-1.8, 2.8), (-.5, 3.6), (.9, 2.6), (2, 1.9))): m.add("c_ice%d" % i, "beard1" if i in (1, 2) else "beard0", (x, 3.2, -.5), (0, 0, 0), (-.35, 0, -.35, .7, l, .7, ic))
    m.add("mus", "head", (0, -1.7, -3.7), (0, 0, 0), (-2.7, -.3, -.5, 5.4, 1.5, .9, be(25, .9)))
    m.add("hairb", "head", (0, -2.4, 3.4), (.15, 0, 0), (-3.6, 0, -.6, 7.2, 7, 1.3, nob(hair(BE[1], BE[1] * .5, BE[0], 26, 2.6))))
    p, at = "chest", (0, -6, 3.4)
    for i in range(3): m.add("cape%d" % i, p, at, ((.1, 0, 0)[i], 0, 0), (-5.6 + .2 * i, 0, -.5, 11.2 - .4 * i, 6.2, 1.1, nob(frost(cloth(col("2c3e4c"), col("141e28"), col("4e6a7c"), 2.6, None, .5, None, 27 + i, 4 if i == 2 else 0), 27 + i, .1)))); p, at = "cape%d" % i, (0, 6, 0)
    m.add("skirtf", "hips", (0, .8, -2.7), (-.05, 0, 0), (-4.2, 0, -.5, 8.4, 5.4, 1, mail(30, 2)), (-1.9, 0, -.8, 3.8, 6.8, .5, nob(le(31, 1.6)))); m.add("skirtb", "hips", (0, .8, 2.7), (.08, 0, 0), (-4.2, 0, -.5, 8.4, 5.6, 1, mail(32, 2)))
    legs(m, 1.9, lambda s: le(33), lambda s: fu(34, .6), x=2.4)
    for s, sd, n in ((-1, "right", "r"), (1, "left", "l")):
        m.add("skirts_" + n, "hips", (s * 4.3, .8, 0), (0, 0, s * -.1), (-.5, 0, -2.9, 1, 5.2, 5.8, mail(35 + s, 2)))
        m.add(sd + "_foot", sd + "_shin", (0, 4.6, 0), (0, 0, 0), (-2, -.6, -2, 4, 2.2, 4.2, le(37)), (-1.9, -.1, -4.2, 3.8, 1.7, 2.6, frost(le(38), 38, .3)))
        m.add(sd + "_arm", "chest", (s * 6.6, -5.4, 0), (0, 0, 0), (-1.8, -1.4, -2, 3.6, 7, 4, sk(39)))
        m.add(sd + "_fore", sd + "_arm", (0, 5.4, 0), (0, 0, 0), (-1.6, -.4, -1.8, 3.2, 6, 3.6, sk(40)), (-2, 1.2, -2.2, 4, 3.6, 4.4, frost(ir(41), 41, .2)), (-2.2, .6, -2.4, 4.4, 1, 4.8, fu(42, .4)))
        m.add(sd + "_hand", sd + "_fore", (0, 5.6, 0), (0, 0, 0), (-1.4, 0, -1.7, 2.8, 2.6, 3.4, sk(43)))
        def blade(F, s=s):
            c = metal(IR[0], IR[1], IR[2], None, 44, 1.0)(F); e = F.y > F.box[1] + F.box[4] - .9; c = np.where(e[..., None], ICE[2], c); ru = (np.abs(((F.z * 1.3 + F.y * .7) % 2.2) - 1.1) < .14) & ~e; F.glow = np.where(ru, .5 if not rage else 1, np.where(e, .25 if not rage else .7, 0)); return np.where(ru[..., None], EY[0], c)
        wd = lambda F: rim(F, mix(col("2e1e12"), col("6e4e30"), noise(F.x * 3, F.y * 3, F.z * .6, 3)), 1.15, .75)
        m.add("axe_" + n, sd + "_hand", (0, 1.5, 0), (0, 0, 0), (-.6, -.6, -13, 1.2, 1.2, 17, wd), (-.75, -.75, -3, 1.5, 1.5, 3, le(45)), (-.8, -1.4, -12.6, 1.6, 3.2, 2.6, ir(46)), (-.4, 1.6, -13, .8, 2.6, 3.6, blade), (-.35, 3.6, -14.4, .7, 2.6, 6.4, blade), (-.3, -3.4, -11.8, .6, 2.2, 1, IVU))
    m.paint(); return m

# ================================================================= 구울 (정체 + 하이에나 둔갑)
HYENA = Rig((0, 11, 1), dict(x=2.3, y=11.6, z=-4, l1=4.8, l2=4.8, ha=1.9, rz=-.3), dict(x=2.1, y=12.4, z=5.6, l1=4.2, l2=4.4, ha=3.3, rz=1.2))
def ghoul():
    m = Model("ghoul", "Ghoul", 256, 256); m.part("hyena"); m.part("ghoul")
    # ---- 점박이 하이에나: 높은 어깨, 낮은 엉덩이, 곤두선 갈기
    C = V3("b89a68", "7c6038", "e0c898"); DK = V3("2e2218", "140e0a", "5a4632"); sp = lambda s: spots(1.5, s, .3)
    B = lambda s, **q: pelt(C[0], C[1], C[2], s, sp(s), col("3a2614"), col("d8c49a"), .18, **q); dk = lambda s, **q: pelt(DK[0], DK[1], DK[2], s, **q)
    m.add("h_body", "hyena", (0, 11, 1), (0, 0, 0), (-3.2, -4.6, -6.6, 6.4, 8, 5.4, B(1)), (-2.9, -3.6, -1.8, 5.8, 6.6, 5, B(2)), (-2.7, -2.4, 2.6, 5.4, 5.4, 4, B(3)))
    m.add("mane0", "h_body", (0, -4.4, -4), (0, 0, 0), (-.9, -2.2, -3, 1.8, 2.8, 4.4, nob(pelt(DK[0], DK[1], C[1], 4)) ), (0, -3.4, -3, 0, 2.6, 5, fringe(DK[0], DK[1], C[1], 5, True))); m.add("mane1", "h_body", (0, -3.4, .4), (-.2, 0, 0), (-.7, -1.6, -1.4, 1.4, 2, 4.4, pelt(DK[0], DK[1], C[1], 6)), (0, -2.6, -1, 0, 1.8, 4.4, fringe(DK[0], DK[1], C[1], 7, True)))
    m.add("h_neck", "h_body", (0, -2.2, -6), (.12, 0, 0), (-2.2, -2.6, -3.8, 4.4, 5, 5, B(8)), (-.7, -4.2, -3.4, 1.4, 2, 4, pelt(DK[0], DK[1], C[1], 9)), (0, -5.2, -3.4, 0, 2, 4.4, fringe(DK[0], DK[1], C[1], 10, True)))
    m.add("h_head", "h_neck", (0, -.8, -3.4), (.05, 0, 0), (-2.8, -2.8, -4, 5.6, 5, 4.4, B(11)), (-1.7, -.9, -7.2, 3.4, 2.7, 3.6, dk(12)), (-1.2, -1.4, -6.4, 2.4, .9, 3, pelt(C[1], DK[0], C[0], 13)), (-.85, -1.2, -7.8, 1.7, 1.2, .9, solid(col("0c0a0a"), .05)))
    m.add("h_jaw", "h_head", (0, 1.5, -3.4), (.06, 0, 0), (-1.4, 0, -3.5, 2.8, 1.2, 4.2, dk(14)), (-1, -.15, -3.2, 2, .3, 3.2, solid(col("a84a50"))))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("h_ear_" + n, "h_head", (s * 2.2, -2.4, -1), (0, s * -.3, s * .35), (-1.2, -2.4, -.4, 2.4, 2.7, .8, B(15)), (-.75, -1.9, -.55, 1.5, 1.9, .3, dk(16))); m.add("h_eye_" + n, "h_head", (s * 1.75, -1.1, -4), (0, s * -.25, s * -.2), (-.65, -.5, -.2, 1.3, 1, .4, eyem(col("ff9a2a"), col("fff0a0"), col("180c04"))))
        m.add("h_fang_" + n, "h_head", (s * 1.2, 1.6, -6.6), (0, 0, 0), (-.28, 0, -.28, .56, 1.3, .56, IV)); m.add("h_lfang_" + n, "h_jaw", (s * .95, .1, -3), (0, 0, 0), (-.22, -1, -.22, .44, 1.1, .44, IVU))
    add_legs(m, HYENA, felid_leg(lambda s: B(s + 20), DK[0], claw(col("3a3028"), col("0c0a08")), up=(2.4, 3), low=(1.7, 1.9), paw=(2.5, 3.4), haunch=(3, 4.4)), "h_", "hyena")
    chain(m, "h_tail", "h_body", (0, -1.4, 6.2), 3, 2.6, (-.9, 0, 0), (.1, 0, 0), lambda i: [(-(.8, 1.1, 1.2)[i], -(.8, 1.1, 1.2)[i], -.2, *((1.6, 2.2, 2.4)[i],) * 2, 3, (B(40) if i == 0 else dk(40 + i)))])
    # ---- 정체: 굽은 등, 땅을 짚는 긴 팔, 해골 같은 얼굴
    SK, SKD, VN = col("9a98a0"), col("585660"), col("6a2c34"); CL = V3("6e5038", "3a2618", "a07c58"); sk = lambda s=0: skinm(SK, SKD, VN, s); NA = claw_y(col("3a3034"), col("0c0a0c")); hr = lambda s, r=2.0: nob(hair(col("24262c"), col("0e0f12"), col("5a5c66"), s, r))
    def wrap(s):        # 감은 헝겊
        def f(F): o = (F.y + .35 * np.sin((F.x + F.z) * 1.1 + s)) % 1.3; c = mix(CL[0], CL[1], np.clip((o - .9) * 4, 0, 1)); c = np.where((o < .2)[..., None], CL[2], c) * (.86 + .28 * fbm(F.x, F.y, F.z, s))[..., None]; b = fbm(F.x * .6 + 9, F.y * .6, F.z * .6, s + 2) > .64; return rim(F, np.where(b[..., None], mix(c, col("5a1010"), .6), c), 1.05, .8)
        return f
    def ribbed(F):
        c = sk(52)(F)
        if F.name in ("north", "east", "west"): r = np.abs(((F.y + .3 * np.abs(F.x)) % 1.5) - .75); c = np.where((r < .26)[..., None], c * .55, np.where((r > .6)[..., None], c * 1.14, c))
        return c
    def spine_(F): c = sk(53)(F); r = np.abs(F.y % 1.7 - .85) < .55; return np.where(r[..., None], col("d6cfb8") * (.8 + .3 * fbm(F.x, F.y, F.z, 3))[..., None], c)
    m.add("hips", "ghoul", (0, 12.5, 2), (0, 0, 0), (-3.2, -1.6, -2.3, 6.4, 3.2, 4.6, sk(50)), (-3.5, -1.8, -2.6, 7, 1.3, 5.2, wrap(51)))
    m.add("waist", "hips", (0, -1, 0), (0, 0, 0), (-3, -4.4, -2, 6, 5, 4, ribbed), (-.7, -4.6, 1.7, 1.4, 5, .9, spine_))
    m.add("chest", "waist", (0, -4, 0), (0, 0, 0), (-4.8, -6.8, -3, 9.6, 7.2, 6, ribbed), (-3.8, -6.2, 2.4, 7.6, 5, 1.5, sk(54)), (-.8, -6.6, 3.5, 1.6, 7, 1, spine_))
    for i, (x, y, z, l, rx, rz) in enumerate(((-3.8, -6.2, .6, 4.4, -.2, -.5), (3.9, -5.8, .4, 3.4, -.2, .5), (-1.7, -5.8, 3.4, 4.2, -.9, -.25), (1.8, -3.8, 3.4, 3.8, -1.1, .25), (0, -1.6, 3.8, 3, -1.3, 0))): m.add("spk_%d" % i, "chest", (x, y, z), (rx, 0, rz), (-.65, -l * .55, -.65, 1.3, l * .55 + .6, 1.3, bone(col("d8cca8"), col("8a5a48"), None, True, 5)), (-.38, -l, -.38, .76, l * .5, .76, IVU))
    def skull(F):
        c = sk(55)(F)
        if F.name == "north": b = F.box; x = F.x - b[0] - b[3] / 2; y = F.y - b[1]; ax = np.abs(x); r = np.hypot((ax - 1.55) / 1.15, (y - 3.2 + (1.55 - ax) * .3) / .95); c = np.where((r < 1)[..., None], col("0e080a"), c); e = np.hypot((ax - 1.5) / .5, (y - 3.3) / .42) < 1; c = np.where(e[..., None], col("ff5030"), c); F.glow = np.where(e, 1.0, 0); no = (ax < .75) & (ax > .1) & (y > 4.3) & (y < 5.5 - ax * .4); c = np.where(no[..., None], col("140a0c"), c); wr = (np.abs(y - 1.5 + .3 * np.cos(x * 2)) < .13) & (ax < 2); c = np.where(wr[..., None], c * .6, c)
        return c
    m.add("head", "chest", (0, -5.8, -2.2), (0, 0, 0), (-1.7, -1.4, -1.4, 3.4, 2.6, 3.4, sk(56)), (-3.2, -6.6, -4.6, 6.4, 6.2, 6.4, skull), (-2.6, -1.2, -4.9, 5.2, 1, 3, sk(57)), (-2.2, -.4, -4.7, 4.4, 1, .6, lambda F: np.where(((F.i % 4 < 3) & (F.v < .55 + .45 * hsh(F.i // 4, F.i * 0, F.i * 0)))[..., None], col("e2d6b0"), col("240a0c"))))
    m.add("jaw", "head", (0, -.4, -1.6), (.3, 0, 0), (-2.3, 0, -3.4, 4.6, 1.5, 4, sk(58)), (-1.9, -.15, -3.1, 3.8, .3, 3.2, solid(col("4a1418"))), (-1.9, -.8, -3.4, 3.8, .9, .5, lambda F: np.where(((F.i % 4 < 3) & (F.v > .4 * hsh(F.i // 4, F.i * 0, F.i * 0 + 3)))[..., None], col("e2d6b0"), col("240a0c"))))
    m.add("tongue0", "jaw", (.3, 0, -3), (.5, 0, 0), (-.8, -.1, -2.4, 1.6, .5, 2.8, solid(col("b83a4a"), .15))); m.add("tongue1", "tongue0", (0, .1, -2.3), (1.0, 0, 0), (-.65, -.1, -2.6, 1.3, .45, 2.8, solid(col("c84858"), .15)))
    m.add("scalp", "head", (0, -6.6, -.6), (0, 0, 0), (-3.5, -.5, -2.6, 7, 1.6, 5.2, hr(59, .8)), (-3.4, .8, .2, 6.8, 4.4, 2.6, hr(60, 1.4)))
    for s, n in ((-1, "r"), (1, "l")):
        X = lambda w: 0 if s > 0 else -w
        m.add("lock_" + n, "head", (s * 3.3, -6.2, -1.6), (0, 0, s * -.1), (-.4, 0, -1.6, .8, 8.6, 3.4, hr(61 + s, 4))); m.add("ear_" + n, "head", (s * 3, -3.6, -.6), (0, s * -.6, s * -.35), (X(3.4), -.9, -.3, 3.4, 1.8, .7, sk(63)))
    p, at = "head", (0, -5.6, 1.6)
    for i in range(2): m.add("hairb%d" % i, p, at, ((.2, 0)[i], 0, 0), (-3.1, 0, -.5, 6.2, 5.4, 1.1, hr(64 + i, 4 if i else 0))); p, at = "hairb%d" % i, (0, 5.2, 0)
    for nm, z, r in (("loinf", -2.4, -.05), ("loinb", 2.4, .08)): m.add(nm, "hips", (0, -.4, z), (r, 0, 0), (-2.7, 0, -.35, 5.4, 6.4, .7, nob(cloth(CL[0], CL[1], CL[2], 1.8, None, .5, None, 66, 3.4))))
    legs(m, 1.35, lambda s: sk(67), lambda s: wrap(68), 5.2, 4.6, .5, 2.2)
    for s, sd, n in ((-1, "right", "r"), (1, "left", "l")):
        m.add(sd + "_foot", sd + "_shin", (0, 4.6, 0), (0, 0, 0), (-1.2, -.5, -1.3, 2.4, 1.8, 2.6, sk(69)), (-1.5, .1, -3.6, 3, 1.1, 2.6, sk(70)))
        for k in range(3): m.add("c_f%d%s" % (k, n), sd + "_foot", ((k - 1) * 1, .6, -3.4), (.15, (k - 1) * -.2, 0), (-.35, -.35, -1.6, .7, .8, 1.8, claw(col("3a3034"), col("0c0a0c"))))
        m.add(sd + "_arm", "chest", (s * 5.4, -5, -.4), (0, 0, 0), (-1.4, -1.5, -1.6, 2.8, 8, 3.2, sk(71)))
        m.add(sd + "_fore", sd + "_arm", (0, 6.4, 0), (0, 0, 0), (-1.5, -.5, -1.7, 3, 7.4, 3.4, wrap(72)), (-1.2, 6, -1.3, 2.4, 1.4, 2.6, sk(73)))
        m.add("spk_e" + n, sd + "_fore", (0, .2, 1.3), (-1.9, 0, 0), (-.5, -3.2, -.5, 1, 3.6, 1, IVU)); m.add("rag_" + n, sd + "_fore", (s * 1.3, 4, 0), (0, 0, s * -.12), (-.15, 0, -.8, .3, 4.4, 1.6, nob(cloth(CL[0], CL[1], CL[2], 1, None, .5, None, 74, 2.4))))
        m.add(sd + "_hand", sd + "_fore", (0, 6.9, 0), (0, 0, 0), (-1.2, 0, -1.9, 2.4, 2.4, 3.8, sk(75)))
        for k in range(4): a = k - 1.5; m.add("fing%d%s" % (k, n), sd + "_hand", (0, 2.1, a * 1.0), (a * .15, 0, s * .12), (-.45, 0, -.42, .9, 2.2, .84, sk(76))); m.add("c_h%d%s" % (k, n), "fing%d%s" % (k, n), (0, 1.9, 0), (0, 0, s * .3), (-.33, 0, -.33, .66, 2.6, .66, NA))
    m.paint(); return m
ALL = dict(kappa=kappa, water_ghost=water_ghost, eodukshini=eodukshini, draugr=draugr, ghoul=ghoul)
R3 = lambda *a: {"rot": a}
POSE = {"kappa": {"right_arm": R3(-.4, 0, .25), "right_fore": R3(-.7, 0, 0), "left_arm": R3(-.2, 0, -.25), "left_fore": R3(-.6, 0, 0)}, "water_ghost": {"head": R3(.2, 0, .1), "right_arm": R3(-1.2, 0, .1), "left_arm": R3(-.2, 0, -.1)},
        "eodukshini": {"right_arm": R3(-.9, 0, .2), "right_fore": R3(-.4, 0, 0), "left_arm": R3(0, 0, -.12), "head": R3(.15, 0, 0)}, "draugr": {"right_arm": R3(-.9, 0, .2), "right_fore": R3(-.6, 0, 0), "left_arm": R3(-.1, 0, -.2), "left_fore": R3(-.5, 0, 0)},
        "ghoul": {"hips": {"at": (0, 1, 0)}, "waist": R3(.5, 0, 0), "chest": R3(.55, 0, 0), "head": R3(-.95, 0, 0), "right_arm": R3(-1.35, 0, .12), "left_arm": R3(-1.15, 0, -.12), "right_fore": R3(-.1, 0, 0), "left_fore": R3(-.1, 0, 0), "right_leg": R3(-.75, 0, 0), "left_leg": R3(-.75, 0, 0), "right_shin": R3(1.2, 0, 0), "left_shin": R3(1.2, 0, 0), "right_foot": R3(-.45, 0, 0), "left_foot": R3(-.45, 0, 0)}}
if __name__ == "__main__":
    ims = []
    for n in sys.argv[2:] or list(ALL):
        m = ALL[n](); print(n, len(m.order), m.used, "/", m.th); a = dict(scale=13, size=(520, 560), center=(0, 6 if n != "ghoul" else 11, 0)); V = ((30, 10), (0, 5), (90, 5), (205, 14))
        ims.append([render(m, POSE[n], yaw=y, pitch=p, **a, **(dict(hide=("hyena",)) if n == "ghoul" else {})) for y, p in V])
        if n == "ghoul": ims.append([render(m, stand(m, HYENA, pre="h_"), yaw=y, pitch=p, hide=("ghoul",), **a) for y, p in V])
    for f in (kappa, draugr):
        if len(sys.argv) < 3: m = f(True); ims.append([render(m, POSE[f.__name__], yaw=y, pitch=p, scale=13, size=(520, 560), center=(0, 6, 0)) for y, p in ((30, 10), (0, 5), (90, 5), (205, 14))])
    o = Image.new("RGB", (520 * 4, 560 * len(ims)))
    for j, r in enumerate(ims):
        for i, im in enumerate(r): o.paste(im, (i * 520, j * 560))
    o.save(sys.argv[1])
