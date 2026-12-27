"""초반 몹 새 모델 4·5차 (2026-12-27).
4차: 웬디고·구미호(미인/여우)·달걀귀신·장산범·늑대인간. 5차: 손각시·몽달귀신·객귀·아귀·저승사자.
옷·머리 사슬 이름(hairb, lockr/l, sider/l, skirtf/b/r/l, rib, braid, sleeve_)은 client/geo/Drape 가 찾아 흔든다."""
from rig import *
from beasts import V3
from tiger import felid_leg
from humans import claw_y
from folk import nob
from early import legs, skinm
from early2 import IV, IVU
import sys
BK = V3("16141a", "070609", "464250")
def hr_(C=BK): return lambda s, r=0.0: nob(hair(C[0], C[1], C[2], s, r))
def cl(C, fold=1.9, trim=None, tw=.5, emb=None):
    def g(s, rag=0.0): m = cloth(C[0], C[1], C[2], fold, trim, tw, None, s, rag, emb); return nob(m) if rag else m
    return g
def stain(g, c, k=.6, th=.6, low=0.0):
    """얼룩: 때·핏물."""
    def mk(s, rag=0.0):
        h = g(s, rag)
        def f(F): q = h(F); n = fbm(F.x * .55 + 5, F.y * .4, F.z * .55, s + 21) + (low * (F.v - .5) if F.side else 0); return np.where((n > th)[..., None], mix(q, c, k), q)
        return f
    return mk

# ---------------------------------------------------------------- 한복 짓기
def torso_(m, T, belt=None, w=7.4, hipy=12.0, git=None, rib=None, par=None, tall=1.0):
    m.add("hips", par, (0, hipy, 0), (0, 0, 0), (-w / 2 + .2, -1.6, -2.1, w - .4, 3, 4.2, T(1)))
    m.add("waist", "hips", (0, -1, 0), (0, 0, 0), (-w / 2 + .3, -4.2, -1.95, w - .6, 4.8, 3.9, T(2)), *(((-w / 2, -4.7, -2.25, w, 1.3, 4.5, belt),) if belt else ()))
    m.add("chest", "waist", (0, -3.8, 0), (0, 0, 0), (-w / 2 - .2, -6, -2.15, w + .4, 6.4, 4.3, T(3)))
    if git:
        for s, n in ((-1, "r"), (1, "l")): m.add("git_" + n, "chest", (s * 1.4, -4, -2.35), (0, 0, s * .42), (-.6, -2.6, -.2, 1.2, 6, .5, git))
    if rib: m.add("rib0", "chest", (.9, -1.4, -2.6), (-.05, 0, .1), (-.55, 0, -.15, 1.1, 5, .3, nob(rib(4)))); m.add("rib1", "rib0", (0, 4.8, 0), (0, 0, 0), (-.55, 0, -.13, 1.1, 5.2, .26, nob(rib(5, 1.0))))
def arms_(m, S, sk, nail, x=4.6, y=-4.8, wide=1.0, hang=5.0, rag=1.2, l1=4.9, l2=5.4, nl=1.4, cuff=None, thin=1.0):
    for s, sd, n in ((-1, "right", "r"), (1, "left", "l")):
        q = 1.5 * wide; m.add(sd + "_arm", "chest", (s * x, y, 0), (0, 0, 0), (-q, -1.3, -q - .1, 2 * q, l1 + 1.7, 2 * q + .2, S(34)))
        m.add(sd + "_fore", sd + "_arm", (0, l1, 0), (0, 0, 0), (-.8 * thin, 0, -.85 * thin, 1.6 * thin, l2 + .6, 1.7 * thin, sk(35)), (-q - .25, -.5, -q - .3, 2 * q + .5, l2 - 1, 2 * q + .6, S(36, rag)))
        if hang: m.add("sleeve_" + n, sd + "_fore", (0, l2 * .5, .5), (0, 0, 0), (-q - .2, 0, -.9, 2 * q + .4, hang, 2.9 * wide, S(37, rag)))
        if cuff: m.box(sd + "_fore", -q - .4, l2 - 2.3, -q - .45, 2 * q + .8, 1.4, 2 * q + .9, cuff)
        m.add(sd + "_hand", sd + "_fore", (0, l2, 0), (0, 0, 0), (-.6, 0, -1.1, 1.2, 1.9, 2.2, sk(38)))
        for k in range(4): a = k - 1.5; m.add("fing%d%s" % (k, n), sd + "_hand", (0, 1.7, a * .58), (a * .09, 0, s * .06), (-.27, 0, -.26, .54, 1.7, .52, sk(39))); m.add("c_h%d%s" % (k, n), "fing%d%s" % (k, n), (0, 1.5, 0), (0, 0, s * .12), (-.2, 0, -.2, .4, nl, .4, nail))
def skirt_(m, S, rag=0.0, w=7.4, l1=6.6, l2=5.2, flare=.1, top=0.0, z=2.0):
    for nm, zz, r in (("skirtf", -z, -flare * .6), ("skirtb", z, flare)): m.add(nm + "0", "hips", (0, top, zz), (r, 0, 0), (-w / 2, 0, -.4, w, l1 + .2, .9, S(24))); m.add(nm + "1", nm + "0", (0, l1, 0), (0, 0, 0), (-w / 2 - .5, 0, -.4, w + 1, l2, .9, S(25, rag)))
    for s, n in ((-1, "r"), (1, "l")): m.add("skirt%s0" % n, "hips", (s * (w / 2 - .4), top, 0), (0, 0, s * -flare), (-.45, 0, -z - .4, .9, l1 + .2, 2 * z + .8, S(26 + s))); m.add("skirt%s1" % n, "skirt%s0" % n, (0, l1, 0), (0, 0, 0), (-.4, 0, -z - .8, .8, l2, 2 * z + 1.6, S(28 + s, rag)))
def feet_(m, mat, l2=4.6, w=1.05):
    for s, sd in ((-1, "right"), (1, "left")): m.add(sd + "_foot", sd + "_shin", (0, l2, 0), (0, 0, 0), (-w, -.4, -w - .05, 2 * w, 2, 2 * w + .2, mat(32)), (-w - .05, .5, -3, 2 * w + .1, 1.1, 2.2, mat(33)))
def headbox(m, sk, face, y=-5.8, neck=1.0): m.add("head", "chest", (0, y, -.4), (0, 0, 0), (-1.3 * neck, -.8, -1.2 * neck, 2.6 * neck, 2, 2.4 * neck, sk(8)), (-3.5, -8, -3.3, 7, 8, 6.6, face))
def longhair(m, hr, back=(8, 6, 6, 5), locks=None, side=True, rag=3.4):
    m.add("scalp", "head", (0, -8, 0), (0, 0, 0), (-3.85, -.6, -3.5, 7.7, 1.8, 7.3, hr(9)), (-3.8, 1, .3, 7.6, 7.2, 3.5, hr(10)))
    for s, n in ((-1, "r"), (1, "l")):
        if locks: w, a, b = locks[0 if s < 0 else 1]; x0 = -3.8 if s < 0 else 3.8 - w; m.add("lock%s0" % n, "head", (0, -7.8, -3.45), (-.04, 0, 0), (x0, 0, -.45, w, a + .2, .9, hr(11 + s))); m.add("lock%s1" % n, "lock%s0" % n, (0, a, 0), (.05, 0, 0), (x0 + .15, 0, -.4, w - .3, b, .8, hr(13 + s, rag)))
        if side: m.add("side%s0" % n, "head", (s * 3.6, -7.4, -.6), (0, 0, s * -.05), (-.45, 0, -2.5, .9, 8.4, 5.4, hr(15 + s))); m.add("side%s1" % n, "side%s0" % n, (0, 8.2, .2), (0, 0, s * -.03), (-.4, 0, -1.9, .8, 5.4, 4.2, hr(17 + s, rag)))
    p, at = "head", (0, -7.6, 3.4)
    for i, l in enumerate(back): w = 7.6 - .5 * i; m.add("hairb%d" % i, p, at, ((.1 if i == 0 else 0), 0, 0), (-w / 2, 0, -.6, w, l + .2, 1.2, hr(20 + i, rag if i == len(back) - 1 else 0))); p, at = "hairb%d" % i, (0, l, 0)
def braid_(m, C, R, n=4, at=(0, -2.6, 3.9), l=3.6, bow=3.0):
    """땋은 머리와 댕기."""
    p = "head"; g = lambda F: rim(F, np.where((((F.j + np.abs(F.i - F.W // 2)) // 3) % 2 == 0)[..., None], C[2] * .8, C[1]), 1.1, .8)
    for i in range(n): w = 1.9 - .12 * i; m.add("braid%d" % i, p, at, ((.14 if i == 0 else 0), 0, 0), (-w / 2, 0, -.75, w, l + .2, 1.5, g)); p, at = "braid%d" % i, (0, l, 0)
    q = cl(R, 1.0); m.add("braid%d" % n, p, at, (0, 0, 0), (-.9, -1, -.9, 1.8, 1.1, 1.8, q(3)), (-bow / 2, 0, -.3, bow, 5.4, .6, q(4, 1.6)))
def paint(face, *fs):
    """앞면 위에 덧그리기. fs: (x, y, ax, c, F) → c"""
    def f(F):
        c = face(F)
        if F.name == "north":
            b = F.box; x = F.x - b[0] - b[3] / 2; y = F.y - b[1]
            for g in fs: c = g(x, y, np.abs(x), c, F)
        return c
    return f
def hollow(c1="10141c", ex=1.7, ey=3.95, rx=1.25, ry=.95):
    """퀭한 눈가."""
    return lambda x, y, ax, c, F: np.where(((np.hypot((ax - ex) / rx, (y - ey) / ry) < 1) & (np.asarray(F.glow) <= 0))[..., None], mix(c, col(c1), .8), c)

# ================================================================= 웬디고
def wendigo():
    m = Model("wendigo", "Wendigo", 256, 256); SK, SKD, VN = col("8e8478"), col("4c4440"), col("3a2a2e"); FU = V3("3a322e", "181412", "6e625a"); BO = (col("ddd2b4"), col("8e8064")); AN = (col("8a7356"), col("4a3a28"), col("d8c8a4")); BL = col("6a1210"); NA = claw_y(col("2e2624"), col("0a0808"))
    sk = lambda s=0: skinm(SK, SKD, VN, s); fu = lambda s, t=1.6: nob(pelt(FU[0], FU[1], FU[2], s, tip=t))
    def ribbed(F):
        c = sk(52)(F)
        if F.name in ("north", "east", "west"): r = np.abs(((F.y + .3 * np.abs(F.x)) % 1.45) - .72); c = np.where((r < .3)[..., None], c * .42, np.where((r > .58)[..., None], c * 1.2, c))
        return c
    def spine_(F): c = sk(53)(F); r = np.abs(F.y % 1.6 - .8) < .52; return np.where(r[..., None], BO[0] * (.8 + .3 * fbm(F.x, F.y, F.z, 3))[..., None], c)
    sku = lambda s: (lambda F: (lambda c: np.where((np.abs(noise(F.x * 1.2 + 3, F.y * .9, F.z * 1.2, s) - .5) < .018)[..., None], BO[1] * .6, c))(bone(BO[0], BO[1], None, True, s)(F)))
    m.add("hips", None, (0, 7.9, 0), (0, 0, 0), (-2.9, -1.5, -1.9, 5.8, 2.8, 3.8, sk(1)), (-3.3, -1.2, -2.3, 6.6, 2.6, 4.6, fu(2, 1.8)))
    m.add("waist", "hips", (0, -1, 0), (0, 0, 0), (-2, -4.4, -1.4, 4, 5, 2.8, sk(3)), (-.6, -4.6, 1.1, 1.2, 5, .8, spine_))
    m.add("chest", "waist", (0, -4, 0), (0, 0, 0), (-4.1, -7, -2.5, 8.2, 7, 5, ribbed), (-.7, -7, 2.2, 1.4, 7.2, .9, spine_), (-5, -8, -3, 10, 3.4, 6.2, fu(4, 2)))
    for s, n in ((-1, "r"), (1, "l")): m.add("mane_" + n, "chest", (s * 4.6, -7.2, 0), (0, 0, s * -.12), (-.5, 0, -2.9, 1, 6.4, 5.8, fu(5 + s, 3.4)))
    p, at = "chest", (0, -7, 3.2)
    for i in range(3): w = (9.4, 8.6, 7.4)[i]; m.add("cape%d" % i, p, at, ((.1, 0, 0)[i], 0, 0), (-w / 2, 0, -.6, w, 5.2, 1.3, fu(8 + i, 3.6 if i == 2 else .01))); p, at = "cape%d" % i, (0, 5, 0)
    # 사슴 두개골 머리
    m.add("neck", "chest", (0, -6.6, -.8), (.5, 0, 0), (-1.3, -3.4, -1.3, 2.6, 4.4, 2.6, sk(12)), (-2.2, -2.6, .2, 4.4, 4, 2.2, fu(13, 1.4)))
    def eye(F): r = np.hypot((F.u - .5) * 2, (F.v - .5) * 2); F.glow = np.where(r < .55, 1.0, 0); return np.where((r < .55)[..., None], mix(col("ffffff"), col("9adcff"), np.clip(r * 2, 0, 1)), col("0a0808"))
    teeth = lambda F: np.where(((F.i % 4 < 3) & (F.v < .8))[..., None], BO[0] * 1.05, col("1a0c0a"))
    m.add("head", "neck", (0, -3.2, -.4), (-.5, 0, 0), (-2.6, -4.4, -3.4, 5.2, 4.6, 5, sku(14)), (-2.1, -3.4, -6.4, 4.2, 3, 3.4, sku(15)), (-1.5, -2.8, -9.8, 3, 2.3, 3.8, sku(16)), (-1.2, -2.5, -11, 2.4, 1.8, 1.4, sku(17)), (-.8, -2.7, -11.1, 1.6, 1, .8, solid(col("140c0a"), .05)), (-1.6, -.6, -9.6, 3.2, .7, 5.4, teeth))
    m.add("jaw", "head", (0, .1, -3), (.12, 0, 0), (-1.5, 0, -6.6, 3, 1, 7.4, sku(18)), (-1.3, -.55, -6.4, 2.6, .6, 4.6, teeth), (-.9, .9, -4, 1.8, 1.8, 2.4, fu(19, 1.4)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("eye_" + n, "head", (s * 2.2, -2.6, -4), (0, s * -.75, 0), (-1.1, -1, -.6, 2.2, 1.9, 1, eye)); m.add("ear_" + n, "head", (s * 2.4, -3.6, .4), (0, s * -.4, s * -.1), ((0 if s > 0 else -3.2), -.8, -.4, 3.2, 1.6, .8, fu(20, .3)))
        am = lambda q=0: bone(AN[0], AN[1], AN[2], True, 22 + q)
        m.add("hornA_" + n, "head", (s * 1.7, -4.2, -.6), (-.35, 0, s * .75), (-.65, -5.6, -.65, 1.3, 6, 1.3, bone(AN[0], AN[1], None, True, 21, .8))); m.add("hornB_" + n, "hornA_" + n, (0, -5.4, 0), (.1, 0, s * -.55), (-.52, -5.4, -.52, 1.04, 5.8, 1.04, am(1))); m.add("hornC_" + n, "hornB_" + n, (0, -5.2, 0), (.25, 0, s * -.45), (-.38, -4.8, -.38, .76, 5.2, .76, am(2)))
        for k, (par, y, rx, rz, l) in enumerate((("hornA_", -1.6, 1.0, -.2, 3.4), ("hornA_", -4.6, .7, .5, 3.6), ("hornB_", -2.6, .5, .8, 3.8), ("hornB_", -4.6, -.6, .5, 3.2), ("hornC_", -2.4, .3, .8, 2.8))): m.add("tine%d_%s" % (k, n), par + n, (0, y, 0), (rx, 0, s * rz), (-.36, -l, -.36, .72, l + .2, .72, am(3 + k)))
    # 뿔에 걸린 넝마
    m.add("rag0", "hornB_l", (0, -2.6, 0), (0, 0, 0), (-.1, 0, -.6, .2, 4.4, 1.2, cl(V3("5a2a22", "2a100c", "8a4a3c"), 1)(6, 2)))
    legs(m, 1.05, lambda s: sk(24), lambda s: sk(25), 7.4, 6.6, .4, 1.9)
    for s, sd, n in ((-1, "right", "r"), (1, "left", "l")):
        m.box(sd + "_leg", -1.5, -.8, -1.6, 3, 4.4, 3.2, fu(26, 1.8)); m.box(sd + "_shin", -1.3, .3, -1.35, 2.6, 1.2, 2.7, sk(27))
        m.add(sd + "_foot", sd + "_shin", (0, 6.6, 0), (0, 0, 0), (-1, -.5, -1.1, 2, 1.8, 2.2, sk(28)), (-1.3, .5, -3.4, 2.6, 1.2, 3, sk(29)))
        for k in range(3): m.add("c_f%d%s" % (k, n), sd + "_foot", ((k - 1) * .85, 1, -3.2), (.15, (k - 1) * -.2, 0), (-.3, -.3, -1.8, .6, .75, 2, claw(col("2e2624"), col("0a0808"))))
        m.add(sd + "_arm", "chest", (s * 4.7, -5.6, 0), (0, 0, 0), (-1.05, -1.2, -1.1, 2.1, 9, 2.2, sk(30))); m.add(sd + "_fore", sd + "_arm", (0, 7.8, 0), (0, 0, 0), (-.85, -.5, -.9, 1.7, 9.2, 1.8, sk(31)), (-1.1, -.7, -1.15, 2.2, 1.4, 2.3, sk(32)))
        def bloody(F): c = sk(33)(F); return np.where((noise(F.x * 1.4, F.y * .8, F.z * 1.4, 7) > .5)[..., None], mix(c, BL, .8), c)
        m.add(sd + "_hand", sd + "_fore", (0, 8.6, 0), (0, 0, 0), (-.75, 0, -1.5, 1.5, 2.4, 3, bloody))
        for k in range(4): a = k - 1.5; m.add("fing%d%s" % (k, n), sd + "_hand", (0, 2.2, a * .8), (a * .15, 0, s * .1), (-.34, 0, -.34, .68, 2.8, .68, bloody)); m.add("c_h%d%s" % (k, n), "fing%d%s" % (k, n), (0, 2.6, 0), (0, 0, s * .22), (-.26, 0, -.26, .52, 3, .52, NA))
    m.paint(); return m

# ================================================================= 구미호: 미인 + 아홉 꼬리 여우
FOX = Rig((0, 12.6, 1), dict(x=2.1, y=13.2, z=-4.4, l1=4.4, l2=4.4, ha=1.7, rz=-.3), dict(x=2.2, y=13, z=5.4, l1=4.4, l2=4.4, ha=2.6, rz=1.0))
def gumiho():
    m = Model("gumiho", "Gumiho", 256, 256); m.part("human"); m.part("fox")
    SK = col("f4dccc"); PK = V3("f0a8b8", "c06a82", "ffdce4"); RE = V3("c01c34", "6e0a1a", "ee5066"); GO = V3("e0b04a", "8a5c18", "fff0b0"); WHI = V3("f6f2f0", "bab4bc", "ffffff")
    sk = lambda s=0: solid(SK, .08, s); hr = hr_()
    def flower(F): a = ((F.x + F.z) * 1.1) % 3.4 - 1.7; b = (F.y * 1.1 + (np.floor((F.x + F.z) * 1.1 / 3.4) % 2) * 1.7) % 3.4 - 1.7; r = np.hypot(a, b); t = np.arctan2(b, a); return r < .55 + .22 * np.cos(5 * t), GO[2]
    ch = cl(RE, 1.5, GO[0], .7, flower); jg = cl(PK, 2.2)
    face = paint(hface(SK, col("2a1c20"), col("ffb020"), col("c8142e"), 0, .75, None, None, 7, eyeglow=.8, seed=2), lambda x, y, ax, c, F: np.where(((np.abs(y - 3.55 + (ax - 1.9) * .3) < .16) & (ax > .85) & (ax < 3.05))[..., None], col("1a0c10"), c), lambda x, y, ax, c, F: np.where((np.hypot((ax - 2.75) / .5, (y - 3.5) / .3) < 1)[..., None], mix(c, col("d8304a"), .7), c), lambda x, y, ax, c, F: np.where((np.hypot(x / .32, (y - 2.1) / .5) < 1)[..., None], col("d01c34"), c))
    torso_(m, jg, None, 6.8, git=cl(V3("fbfaf6", "c8c4c0", "ffffff"), 1)(4), rib=cl(RE, 1), par="human")
    m.box("waist", -3.7, -4.4, -2.3, 7.4, 2.2, 4.6, cl(RE, 1.2, GO[0], .4)(6))
    headbox(m, sk, face); longhair(m, hr, (8, 5, 5), ((1.5, 5, 3.4), (1.5, 5, 3.4)), rag=1.6)
    m.add("crown", "head", (0, -8.2, .6), (0, 0, 0), (-1.6, -2.2, -1.4, 3.2, 2.4, 3, hr(40)), (-3.2, -1.4, .1, 6.4, .5, .5, metal(GO[0], GO[2], GO[1], None, 3))); 
    for s, n in ((-1, "r"), (1, "l")): m.add("drop_" + n, "crown", (s * 3.1, -1.1, .3), (0, 0, 0), (-.35, -.5, -.35, .7, .9, .7, solid(col("d01c34"), .2)), (-.14, .4, -.14, .28, 2.6, .28, metal(GO[0], GO[2], GO[1], None, 4)), (-.3, 2.8, -.3, .6, .7, .6, solid(col("5ac8a8"), .2)))
    braid_(m, BK, RE, 4, (0, -3, 4.3), 3.4, 2.8)
    skirt_(m, ch, 0, 7.8, 6.4, 5.4, .16, -1.6, 2.4)
    legs(m, 1.0, lambda s: cl(WHI)(s), lambda s: cl(WHI)(s), x=1.5); feet_(m, lambda s: cl(WHI, 1)(s), w=.95)
    arms_(m, jg, sk, claw_y(col("e8b8b0"), col("d01c34")), 4.3, wide=.95, hang=4.4, rag=0, nl=1, cuff=cl(V3("fbfaf6", "c8c4c0", "ffffff"), 1)(7))
    # ---- 본모습
    W = V3("f0ecf2", "b0a8c0", "ffffff"); DK = V3("4a3a54", "241a2c", "7e6a8c"); RD = col("c82840"); FI = (col("3a6af0"), col("8ae0ff"), col("ffffff"))
    B = lambda s, **q: pelt(W[0], W[1], W[2], s, **q); dk = lambda s, **q: pelt(DK[0], DK[1], DK[2], s, **q)
    def mk(s):          # 어깨·이마의 붉은 불꽃 무늬
        g = B(s)
        def f(F): c = g(F); w = np.sin(F.z * 1.3 + F.y * .9 + 2 * noise(F.x * .4, F.y * .4, F.z * .4, 3)); k = (w > .93) & F.side & (F.v < .6); return np.where(k[..., None], RD, c)
        return f
    m.add("f_body", "fox", (0, 12.6, 1), (0, 0, 0), (-3, -3.8, -6.2, 6, 7, 5.6, mk(1)), (-2.6, -3.2, -1, 5.2, 5.6, 4.6, B(2)), (-2.8, -3.4, 3, 5.6, 6, 3.8, mk(3)))
    m.add("f_ruff", "f_body", (0, -.4, -5.4), (.1, 0, 0), (-3.4, -3.4, -1.4, 6.8, 7.2, 2.4, nob(B(4, tip=1.8))), (-2.2, 2, -1.9, 4.4, 4, 2, nob(B(5, tip=2))))
    m.add("f_neck", "f_body", (0, -1.8, -5.6), (-.25, 0, 0), (-2, -2.4, -3.2, 4, 4.8, 4.2, B(6)), (-2.6, -1.8, -2, 5.2, 5, 1.8, nob(B(7, tip=1.6))))
    m.add("f_head", "f_neck", (0, -1.2, -2.8), (.3, 0, 0), (-2.6, -2.8, -3.6, 5.2, 4.6, 4.2, B(8)), (-1.6, -.9, -5.6, 3.2, 2.4, 2.6, B(9)), (-1, -.6, -7.8, 2, 1.8, 2.6, B(10)), (-.65, -.8, -8.2, 1.3, 1, .8, solid(col("1a1018"), .05)), (-.35, -2.95, -3.75, .7, 1.8, .4, solid(RD, .1, 1, .6)))
    m.add("f_jaw", "f_head", (0, 1.1, -3), (.04, 0, 0), (-.95, 0, -4.5, 1.9, .9, 5, B(11)), (-.7, -.1, -4.2, 1.4, .2, 4, solid(col("a83a50"))))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("f_ear_" + n, "f_head", (s * 1.8, -2.6, -.9), (-.1, s * -.25, s * .28), (-1.15, -3, -.4, 2.3, 3.4, .9, B(12)), (-.75, -4.3, -.35, 1.5, 1.6, .8, dk(13)), (-.65, -2.7, -.6, 1.3, 2.7, .3, solid(col("e07a90"), .15)))
        m.add("f_eye_" + n, "f_head", (s * 1.5, -1.2, -3.65), (0, s * -.2, s * -.35), (-.95, -.45, -.2, 1.9, .9, .5, eyem(col("ffb020"), col("fff6c0"), col("200808"))), (-1.2, -.8, -.25, 2.6, .4, .5, solid(RD, .1)))
        m.add("f_cheek_" + n, "f_head", (s * 2.4, -.2, -1.4), (0, s * -.7, s * .1), (-.3, -1.6, -.4, .6, 3.8, 2.8, nob(B(14, tip=1.8)))); m.add("f_fang_" + n, "f_head", (s * .75, 1.1, -7.3), (0, 0, 0), (-.2, 0, -.2, .4, 1.1, .4, IV))
    def lg(mm, i, a, l, f, sd, L):
        if i < 2: mm.box(a, -1.2, -2.2, -1.5, 2.4, 7, 3, B(20 + i))
        else: mm.box(a, -1.5, -2.6, -2.4, 3, 6.6, 5, B(22 + i))
        mm.box(l, -.8, -.7, -.9, 1.6, L["l2"] + 1.2, 1.8, dk(26)); h = L["ha"]; mm.box(f, -.7, -.5, -.8, 1.4, h - .4, 1.6, dk(27)); mm.box(f, -1.05, h - 1.4, -2.1, 2.1, 1.4, 3.1, dk(28))
        for k in range(3): mm.add("c_%d_%d" % (i, k), f, ((k - 1) * .65, h - .6, -2), (.25, 0, 0), (-.2, -.2, -1.1, .4, .5, 1.3, claw(col("2a2030"), col("e8d8f0"))))
    add_legs(m, FOX, lg, "f_", "fox")
    # 아홉 꼬리: 네 마디, 끝에 여우불
    def tip(F): c = B(38)(F); t = F.v if F.side else np.where(F.name == "top", 0, 1) * np.ones_like(F.u); k = np.clip(1.25 - t * 1.6, 0, 1); F.glow = k * .85; return mix(c, FI[1], k)
    for i in range(9):
        a = (i - 4) * .27; p, at, r = "f_body", ((i - 4) * .32, -2, 6.2), (-.55 - .05 * abs(i - 4), 0, a)
        for k in range(4): w = (1.9, 2.7, 3, 2.2)[k]; l = 4.4; m.add("nt%d_%d" % (i, k), p, at, r, (-w / 2, -l, -w / 2, w, l + .4, w, tip if k == 3 else B(30 + i + k))); p, at, r = "nt%d_%d" % (i, k), (0, -l + .1, 0), (0, 0, 0)
        m.add("nf%d" % i, p, at, (0, 0, 0), (-1.2, -3.6, 0, 2.4, 4.4, 0, flame(*FI, i)), (0, -3.6, -1.2, 0, 4.4, 2.4, flame(*FI, i + 9)))
    m.paint(); return m

# ================================================================= 달걀귀신
def egg_ghost():
    m = Model("egg_ghost", "EggGhost", 256, 256); WH = V3("e8e4dc", "a8a29c", "fcfaf4"); SK = col("eadccc"); hr = hr_()
    so = stain(cl(WH), col("b0a890"), .5, .66, .25); sk = lambda s=0: solid(SK, .08, s)
    def egg(F):         # 눈·코·입이 있어야 할 자리가 매끈하다: 은은한 광택과 희미한 눌린 자국
        n = fbm(F.x * .35, F.y * .35, F.z * .35, 4); c = np.zeros(F.u.shape + (3,)) + SK; c = c * (.95 + .09 * n)[..., None]; F.glow = np.full(F.u.shape, .08)
        if F.name == "north":
            b = F.box; x = F.x - b[0] - b[3] / 2; y = F.y - b[1]; ax = np.abs(x); d = np.hypot(x / 3.6, (y - 4) / 4.6); c = c * (1.1 - .3 * d * d)[..., None]; hi = np.hypot((x + 1.2) / 1.3, (y - 2.1) / 1.0); c = mix(c, col("ffffff"), np.clip(.75 - hi * .75, 0, 1)); e = np.hypot((ax - 1.7) / 1.0, (y - 4.1) / .6); c = c * (1 - .13 * np.clip(1.1 - e, 0, 1))[..., None]; mo = np.hypot(x / 1.1, (y - 6.3) / .4); c = c * (1 - .1 * np.clip(1.1 - mo, 0, 1))[..., None]
        return rim(F, c, 1.03, .9)
    torso_(m, so, cl(V3("d8d2c6", "948e84", "f4f0e6"), 1)(3), git=cl(V3("fbfaf6", "c8c4c0", "ffffff"), 1)(4), rib=cl(WH, 1))
    m.add("head", "chest", (0, -5.8, -.4), (0, 0, 0), (-1.3, -.8, -1.2, 2.6, 2, 2.4, sk(8)), (-3.5, -7.6, -3.2, 7, 6.6, 6.4, sk(5)), (-3.1, -8, -3.55, 6.2, 8.1, 6.6, egg), (-2.2, -.3, -3, 4.4, .8, 5, sk(6)))
    longhair(m, hr, (8, 7, 6, 5), ((1.0, 7.6, 7), (1.0, 7.6, 7)), rag=3)
    skirt_(m, so, 2.4, 7.6, 6.4, 5.6, .12)
    legs(m, 1.0, lambda s: sk(30), lambda s: sk(31), x=1.5); feet_(m, lambda s: cl(WH, 1)(s))
    arms_(m, so, sk, claw_y(col("d8c0b0"), col("9a8478")), rag=.8, hang=5, nl=.8)
    m.paint(); return m

# ================================================================= 장산범 (렌더러가 1.35배)
JSB = Rig((0, 11.6, 0), dict(x=2.5, y=12.4, z=-5, l1=5.4, l2=5.0, ha=1.6, rz=-.6), dict(x=2.5, y=12.4, z=5.4, l1=5.2, l2=4.8, ha=2.0, rz=.8))
def jangsanbeom():
    m = Model("jangsanbeom", "Jangsanbeom", 256, 256); W = V3("e6e4e0", "9c9a9e", "ffffff"); SK, SKD, VN = col("c4bcb8"), col("7c7276"), col("5a4a58"); NA = claw(col("4a4044"), col("121014"))
    sk = lambda s=0: skinm(SK, SKD, VN, s); hw = lambda s, r=0.0: nob(hair(W[0], W[1], W[2], s, r)); B = lambda s, **q: pelt(W[0], W[1], W[2], s, **q)
    m.add("body", None, (0, 11.6, 0), (0, 0, 0), (-3.2, -3.2, -7, 6.4, 6.4, 7.2, B(1)), (-2.8, -2.8, 0, 5.6, 5.8, 7, B(2)))
    # 등에서 갈라져 땅까지 늘어진 긴 털: 옆마다 세 폭 두 마디
    for s, n in ((-1, "r"), (1, "l")):
        for k, z in enumerate((-6.6, -2, 2.8)):
            m.add("fur%s%d" % (n, k), "body", (s * 2.9, -3, z + 2.2), (0, 0, s * -.16), (-.6, 0, -2.5, 1.2, 6.2, 5, hw(4 + k + s))); m.add("furt%s%d" % (n, k), "fur%s%d" % (n, k), (0, 6, 0), (0, 0, s * .08), (-.5, 0, -2.4, 1, 6, 4.8, hw(8 + k + s, 4)))
    m.add("ridge", "body", (0, -3.2, 0), (0, 0, 0), (-3.5, -.6, -7.2, 7, 1.2, 14.4, B(12))); m.add("rumph", "body", (0, -2.8, 7), (.16, 0, 0), (-2.8, 0, -.5, 5.6, 9, 1.2, hw(13, 4)))
    m.add("neck", "body", (0, -1.2, -6.4), (-.1, 0, 0), (-1.9, -2, -3.6, 3.8, 4.2, 4.6, sk(14)), (-2.8, -2.6, -2.8, 5.6, 1.4, 4, B(15)))
    for s, n in ((-1, "r"), (1, "l")): m.add("nfur_" + n, "neck", (s * 2.5, -2, -1), (0, 0, s * -.12), (-.5, 0, -2.2, 1, 9.4, 4.2, hw(16 + s, 4)))
    # 털 사이의 창백한 사람 얼굴: 뻥 뚫린 검은 눈, 귀까지 찢어진 입
    def face(F):
        c = sk(18)(F)
        if F.name == "north":
            b = F.box; x = F.x - b[0] - b[3] / 2; y = F.y - b[1]; ax = np.abs(x); r = np.hypot((ax - 1.45) / 1.0, (y - 3) / 1.15); c = np.where((r < 1.35)[..., None], c * .6, c); c = np.where((r < 1)[..., None], col("050406"), c); p = np.hypot((ax - 1.45) / .28, (y - 3.05) / .28) < 1; c = np.where(p[..., None], col("ffffff"), c); F.glow = np.where(p, 1.0, 0); no = (ax < .4) & (y > 4.1) & (y < 4.6); c = np.where(no[..., None], c * .45, c)
        return c
    tooth = lambda F: np.where(((F.i % 4 < 3) & (F.v < .55 + .4 * hsh(F.i // 4, F.i * 0, F.i * 0)))[..., None], col("e4dcc4"), col("1c0608"))
    m.add("head", "neck", (0, -.6, -3.2), (.2, 0, 0), (-2.6, -3.4, -4, 5.2, 5.6, 4.6, face), (-2.3, 1.7, -4.2, 4.6, .9, 3, tooth))
    m.add("jaw", "head", (0, 2.2, -.8), (.06, 0, 0), (-2.4, 0, -3.3, 4.8, 1.3, 3.8, sk(19)), (-2.1, -.7, -3.35, 4.2, .9, .4, tooth), (-2, -.1, -3, 4, .2, 3.2, solid(col("5a1018"))))
    m.add("mop", "head", (0, -3.4, -1.6), (0, 0, 0), (-3.1, -.8, -2.7, 6.2, 1.8, 5.6, hw(20)), (-3, .8, .5, 6, 5, 2.4, hw(21)))
    for s, n in ((-1, "r"), (1, "l")):
        x0 = -3.1 if s < 0 else 1.2; m.add("bang_" + n, "head", (0, -3.2, -4.15), (-.05, 0, s * -.04), (x0, 0, -.4, 1.9, 9.4, .8, hw(22 + s, 5))); m.add("hside_" + n, "head", (s * 2.9, -3.2, -1.6), (0, 0, s * -.1), (-.45, 0, -2.3, .9, 10.4, 5, hw(24 + s, 4)))
    m.add("wisp", "head", (.3, -3.4, -4.3), (-.04, 0, .03), (-.6, 0, -.3, 1, 6, .5, hw(26, 4)))
    def lg(mm, i, a, l, f, sd, L):
        w = 1.25 if i < 2 else 1.5; mm.box(a, -w, -2.4, -w - .1, 2 * w, L["l1"] + 3, 2 * w + .3, B(28 + i)); mm.box(a, -w - .35, -1, -w - .5, 2 * w + .7, L["l1"] + 1.4, 2 * w + 1.1, hw(32 + i, 3)); mm.box(l, -.8, -.7, -.85, 1.6, L["l2"] + 1.2, 1.7, sk(36 + i)); h = L["ha"]
        mm.box(f, -1.2, h - 1.3, -2, 2.4, 1.3, 3, sk(40)); mm.box(f, -.75, -.4, -.8, 1.5, h, 1.6, sk(41))
        for k in range(4): x = (k - 1.5) * .68; mm.add("fing%d_%d" % (i, k), f, (x, h - .7, -1.8), (.08, (k - 1.5) * -.18, 0), (-.28, -.3, -2.2, .56, .8, 2.4, sk(42))); mm.add("c_%d_%d" % (i, k), "fing%d_%d" % (i, k), (0, 0, -2), (.25, 0, 0), (-.22, -.25, -1.9, .44, .55, 2, NA))
    add_legs(m, JSB, lg)
    chain(m, "tail", "body", (0, -1.6, 6.8), 3, 3, (-.9, 0, 0), (.2, 0, 0), lambda i: [(-.7, -.7, -.2, 1.4, 1.4, 3.4, B(44 + i)), (-.9, .2, 0, 1.8, (3.6, 4.4, 5)[i], 3, hw(47 + i, 3))])
    m.paint(); return m

# ================================================================= 늑대인간
def werewolf():
    m = Model("werewolf", "Werewolf", 256, 256); C = V3("5a4c44", "2c2420", "8e7c6e"); G = V3("8a7c70", "4e443c", "b8aa9a"); SK = col("3a3030"); SH = V3("7a6a58", "42382c", "a89680"); PA = V3("3a4258", "1c2030", "5e6a86"); NA = claw_y(col("3a3030"), col("0e0a0a"))
    B = lambda s, **q: pelt(C[0], C[1], C[2], s, **q); g = lambda s, **q: pelt(G[0], G[1], G[2], s, **q); fr = lambda s, t=1.6: nob(B(s, tip=t)); pa = stain(cl(PA), col("1a1410"), .6, .62)
    m.add("hips", None, (0, 11, 0), (0, 0, 0), (-3.7, -1.8, -2.5, 7.4, 3.6, 5, pa(1)), (-4, -2, -2.8, 8, 1.1, 5.6, metal(col("4a3020"), col("8a6240"), col("20140c"), None, 2, .6)), (-.9, -2.3, -3.2, 1.8, 1.7, .7, metal(col("9a9aa0"), col("e0e0e8"), col("50505a"), None, 3)))
    m.add("waist", "hips", (0, -1.2, 0), (0, 0, 0), (-3.4, -4.2, -2.3, 6.8, 5, 4.6, B(4)), (-2.4, -4.2, -2.6, 4.8, 4.8, .8, g(5)))
    m.add("chest", "waist", (0, -3.8, 0), (0, 0, 0), (-5.4, -7.4, -3.3, 10.8, 7.8, 6.6, B(6)), (-3.4, -6.4, -3.8, 6.8, 6.4, 1.2, g(7)), (-4.6, -7.9, 1.6, 9.2, 5.4, 2.8, fr(8, 1.4)))
    m.add("shirt", "chest", (0, -7.2, 0), (0, 0, 0), (-5.7, 0, -3.6, 3.2, 6.8, 7.2, stain(cl(SH), col("5a1410"), .7, .6)(9, 3.4)), (3.2, 0, -3.6, 2.5, 4.6, 7.2, cl(SH)(10, 3)))
    # 목덜미 갈기
    m.add("mane", "chest", (0, -7, .6), (.1, 0, 0), (-3.9, -2.6, -2.6, 7.8, 5.6, 5, fr(11, 2)), (-3, -2.9, .4, 6, 4.6, 3.2, fr(12, 1)), (0, -4.4, 0, 0, 4, 4.4, fringe(C[1], C[1] * .6, C[2], 13)))
    m.add("neck", "chest", (0, -6.4, -1.4), (.45, 0, 0), (-2.3, -4, -2.2, 4.6, 5.4, 4.4, B(14)), (-1.7, -2.8, -2.7, 3.4, 4, .9, g(15)))
    m.add("head", "neck", (0, -3.6, -.6), (-.45, 0, 0), (-3, -3.6, -3.6, 6, 5.2, 5, B(16)), (-2.2, -1.6, -5.6, 4.4, 3, 2.6, B(17)), (-1.5, -1.2, -8.8, 3, 2.3, 3.8, g(18)), (-1.1, -1.7, -8.2, 2.2, .8, 4.2, B(19)), (-.8, -1.6, -9.2, 1.6, 1.1, .9, solid(col("120c0c"), .05)))
    m.add("jaw", "head", (0, 1.1, -3), (.08, 0, 0), (-1.3, 0, -5.4, 2.6, 1.2, 6, g(20)), (-1, -.15, -5, 2, .3, 4.8, solid(col("a03a44"))), (-1.5, .9, -2, 3, 1.6, 2.6, nob(g(21, tip=1.2))))
    m.add("tongue", "jaw", (0, -.2, -3), (.05, 0, 0), (-.6, -.15, -2.6, 1.2, .4, 3, solid(col("d05a66"), .1)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("ear_" + n, "head", (s * 2.1, -3.2, .2), (-.15, s * -.3, s * .22), (-1.1, -3.2, -.45, 2.2, 3.6, 1, B(22)), (-.7, -4.2, -.35, 1.4, 1.2, .8, B(23)), (-.65, -2.8, -.65, 1.3, 2.8, .3, solid(col("8a5a56"), .15)))
        m.add("eye_" + n, "head", (s * 1.75, -1.6, -3.7), (0, s * -.25, s * -.3), (-.85, -.45, -.25, 1.7, .95, .5, eyem(col("ffc81e"), col("fffce0"), None, col("1a0c08"))), (-1.2, -1, -.4, 2.4, .7, .9, B(24)))
        m.add("cheek_" + n, "head", (s * 2.9, -.6, -1.4), (0, s * -.6, s * .1), (-.35, -1.8, -.6, .7, 4.8, 3, fr(25, 2)))
        for k, (z, l) in enumerate(((-8.2, 1.9), (-6.6, 1.1), (-5.4, 1))): m.add("fang%d_%s" % (k, n), "head", (s * (1.05 if k == 0 else 1.3), .9, z), (0, 0, 0), (-.27, 0, -.27, .54, l, .54, IV))
        m.add("lfang_" + n, "jaw", (s * .95, .1, -4.8), (0, 0, 0), (-.24, -1.4, -.24, .48, 1.5, .48, IVU))
    # 짐승 다리: 발목이 높고 발끝으로 선다
    legs(m, 1.75, lambda s: pa(26 + s, 1.8), lambda s: B(28 + s), 4.6, 4.2, .4, 2.4)
    for s, sd, n in ((-1, "right", "r"), (1, "left", "l")):
        m.box(sd + "_leg", -1.6, 2.6, -1.7, 3.2, 2.6, 3.4, B(30))
        m.add(sd + "_foot", sd + "_shin", (0, 4.2, 0), (0, 0, 0)); m.add("hock_" + n, sd + "_foot", (0, 0, 0), (-.55, 0, 0), (-1.1, -.8, -1.1, 2.2, 4.4, 2.2, B(31))); m.box(sd + "_foot", -1.6, 2.3, -4.2, 3.2, 1.5, 4, B(32))
        for k in range(3): m.add("c_f%d%s" % (k, n), sd + "_foot", ((k - 1) * 1.05, 3.1, -4), (.2, (k - 1) * -.15, 0), (-.38, -.4, -1.7, .76, .9, 1.9, claw(col("3a3030"), col("0e0a0a"))))
        m.add(sd + "_arm", "chest", (s * 6.2, -5.4, 0), (0, 0, 0), (-1.8, -1.8, -2, 3.6, 8, 4, B(33)), (-2.1, -2.1, -2.3, 4.2, 4, 4.6, fr(34, 1.4)))
        m.add(sd + "_fore", sd + "_arm", (0, 5.8, 0), (0, 0, 0), (-1.5, -.6, -1.7, 3, 6.4, 3.4, B(35)), (0, 0, 1.4, 0, 6, 2.4, fringe(C[0], C[1], C[2], 36)), (-1.9, 1, -2, 3.8, 4, 4, fr(37, 1.6)))
        m.add(sd + "_hand", sd + "_fore", (0, 5.8, 0), (0, 0, 0), (-1.2, 0, -1.8, 2.4, 2.4, 3.6, solid(SK, .2, 5)), (-1.35, -.4, -1.9, 2.7, 1.6, 3.8, fr(38, .8)))
        for k in range(4): a = k - 1.5; m.add("fing%d%s" % (k, n), sd + "_hand", (0, 2.1, a * .95), (a * .14, 0, s * .1), (-.44, 0, -.42, .88, 1.9, .84, solid(SK, .2, 6))); m.add("c_h%d%s" % (k, n), "fing%d%s" % (k, n), (0, 1.7, 0), (0, 0, s * .28), (-.32, 0, -.32, .64, 2.6, .64, NA))
    chain(m, "tail", "hips", (0, -.4, 2.4), 3, 3.4, (-.8, 0, 0), (-.1, 0, 0), lambda i: [(-(.9, 1.3, 1)[i], -(.9, 1.3, 1)[i], -.3, *((1.8, 2.6, 2)[i],) * 2, 4, B(40 + i)), (0, 0, 0, 0, 2.6, 3.6, fringe(C[0], C[1], C[2], 43 + i))])
    m.paint(); return m

# ================================================================= 손각시
def son_gaksi():
    m = Model("son_gaksi", "SonGaksi", 256, 256); WH = V3("e4e2e4", "9a98a6", "fafafc"); RE = V3("b41826", "5a0810", "e84a50"); hr = hr_(); SK, SKD, VN = col("dcdce4"), col("9a9cae"), col("6a6488")
    so = cl(WH); bl = stain(so, col("8a1018"), .8, .72); sk = lambda s=0: skinm(SK, SKD, VN, s)
    blood = lambda x, y, ax, c, F: np.where((((np.hypot(x / 1.15, (y - 6.45) / .42) < 1) | ((np.abs(ax - .75) < .17) & (y > 6.4) & (y < 7.7 + .5 * np.sign(x))) | ((np.abs(x + .1) < .14) & (y > 6.4) & (y < 7.4)))[..., None]), col("a00c18"), c)
    face = paint(hface(SK, col("20202a"), col("ff3040"), col("a00c18"), 0, -.6, None, None, 7, sclera=col("f4f0f4"), eyeglow=1.0, seed=3), hollow("2a1c34"), blood)
    torso_(m, so, None, git=cl(V3("fcfcfc", "c0c0c8", "ffffff"), 1)(4), rib=cl(RE, 1)); m.box("chest", -2, -4.4, -2.45, 4, 4.4, .5, bl(5))
    headbox(m, sk, face); longhair(m, hr, (8, 6.5, 6, 5), ((2.0, 8, 6), (1.2, 8, 7)), rag=3.6); braid_(m, BK, RE, 4, (0, -2.4, 4.4), 3.8, 3.4)
    skirt_(m, so, 4.4, 7.8, 6.6, 6, .14)
    legs(m, .7, lambda s: sk(30), lambda s: sk(31, ), 3, 2.4, x=1.3); feet_(m, lambda s: sk(s), 2.4, .6)
    arms_(m, so, sk, claw_y(col("a02030"), col("50080e")), rag=1.6, hang=5.6, nl=2.4)
    m.paint(); return m

# ================================================================= 몽달귀신
def mongdal():
    m = Model("mongdal_ghost", "MongdalGhost", 256, 256); WH = V3("dcdad2", "908e8c", "f4f2ea"); NV = V3("2a3a7a", "121a3e", "5a70b8"); hr = hr_(); SK, SKD, VN = col("c0cad2"), col("7c8a98"), col("4a5a72")
    so = stain(cl(WH), col("7a7468"), .5, .62, .3); sk = lambda s=0: skinm(SK, SKD, VN, s)
    tear = lambda x, y, ax, c, F: np.where(((np.abs(ax - 1.8) < .2) & (y > 4.6) & (y < 6.8 - .5 * np.sign(x)))[..., None], mix(c, col("5a90c8"), .7), c)
    mouth = lambda x, y, ax, c, F: np.where(((np.abs(y - 6.5 - .13 * ax * ax) < .22) & (ax < 1.5))[..., None], col("2a2430"), c)
    face = paint(hface(SK, col("1c1c24"), col("9ae0ff"), col("5a5a70"), .5, -.9, None, None, 7, sclera=col("0c1018"), eyeglow=1.0, seed=6), hollow("20283a"), tear, mouth)
    torso_(m, so, cl(V3("c8c4b8", "7a766e", "e8e4d8"), 1)(3), 7.8, git=cl(V3("f4f2ec", "b0aea8", "ffffff"), 1)(4), rib=cl(WH, 1)); m.box("hips", -4, 1, -2.4, 8, 3.2, 4.8, so(6, 1.6))
    headbox(m, sk, face)
    m.add("scalp", "head", (0, -8, 0), (0, 0, 0), (-3.8, -.6, -3.5, 7.6, 2, 7.2, hr(9)), (-3.75, 1.2, .4, 7.5, 5.8, 3.4, hr(10, .8)), (-.2, -.8, -3.6, .4, .4, 7, solid(SK * .7, .1)))
    for s, n in ((-1, "r"), (1, "l")): m.add("lock%s0" % n, "head", (0, -6.6, -3.5), (0, 0, s * .08), ((-3.7 if s < 0 else 2.9), 0, -.3, .8, 5.6 - s, .6, hr(12 + s, 2.6)))
    braid_(m, BK, NV, 5, (0, -2.4, 3.7), 3.4, 3.2)
    ba = lambda s: so(s); legs(m, 1.75, lambda s: ba(20 + s), lambda s: ba(22 + s), x=2.0)
    for s, sd in ((-1, "right"), (1, "left")): m.box(sd + "_shin", -1.8, 2.8, -1.9, 3.6, 1.1, 3.8, cl(NV, 1)(25))
    feet_(m, lambda s: cl(V3("c4c0b4", "6e6a62", "e8e4d8"), 1)(s), w=1.35)
    arms_(m, so, sk, claw_y(col("7a8a98"), col("3a4652")), 4.9, wide=1.05, hang=3.4, rag=1.6, nl=1.3)
    # 명치에 맺힌 푸른 혼불
    m.add("soul", "chest", (0, -2.4, -3.6), (0, 0, 0), (-.9, -.9, -.9, 1.8, 1.8, 1.8, lambda F: (setattr(F, "glow", np.full(F.u.shape, 1.0)), mix(col("6ac8ff"), col("ffffff"), fbm(F.x, F.y, F.z, 2)))[1]), (-1.6, -4.2, 0, 3.2, 5.2, 0, flame(col("2a5ae0"), col("6ac8ff"), col("e8faff"), 3)), (0, -4.2, -1.6, 0, 5.2, 3.2, flame(col("2a5ae0"), col("6ac8ff"), col("e8faff"), 4)))
    m.paint(); return m

# ================================================================= 객귀
def gaekgwi():
    m = Model("gaekgwi", "Gaekgwi", 256, 256); CO = V3("8a7650", "4c3e26", "b8a274"); ST = V3("c8a458", "7a5a24", "f0d890"); BU = V3("5a4a6a", "2c2236", "86749a"); hr = hr_(V3("2a2622", "100e0c", "5a5248")); SK, SKD, VN = col("94a694"), col("566a5a"), col("38483e")
    patch = lambda g: (lambda s, rag=0.0: (lambda h: (lambda F: (lambda c, q: np.where((q & F.side)[..., None], mix(col("6a5a68"), c, .25), c))(h(F), hsh(np.floor(F.x / 2.1).astype(int), np.floor(F.y / 2.4).astype(int), np.floor(F.z / 2.1).astype(int) + s) > .86)))(g(s, rag)))
    co = patch(stain(cl(CO), col("3a2e1a"), .6, .6, .3)); sk = lambda s=0: skinm(SK, SKD, VN, s)
    def straw(F):       # 갈대로 엮은 삿갓: 꼭지에서 흘러내린 결과 둥근 테
        r = np.hypot(F.x, F.z); a = np.arctan2(F.z, F.x); n = hsh(np.floor(a * 14).astype(int), np.floor(r * .5).astype(int), F.i * 0); c = mix(ST[1], ST[0], .3 + .8 * n); c = np.where((n > .85)[..., None], ST[2], c); ring = np.abs((r % 2.2) - 1.1) < .16; return rim(F, np.where(ring[..., None], ST[1] * .8, c), 1.1, .75)
    face = paint(hface(SK, col("2a2822"), col("d8f07a"), col("3a4238"), 1.0, .2, None, None, 7, sclera=col("10160e"), eyeglow=.9, seed=8), hollow("1c261e"), lambda x, y, ax, c, F: np.where(((np.abs(y - 6.5) < .4) & (ax < 1.6))[..., None], np.where(((F.i % 4 < 2) & (y < 6.6))[..., None], col("d8d0a0"), col("14100c")), c))
    torso_(m, co, lambda F: rim(F, mix(ST[1], ST[0], np.abs(((F.i + F.j) % 6) / 3 - 1)), 1.1, .8), 7.4, git=co(4)); m.box("hips", -3.9, .8, -2.4, 7.8, 5, 4.8, co(6, 3))
    headbox(m, sk, face); m.add("scalp", "head", (0, -8, 0), (0, 0, 0), (-3.75, .6, -.6, 7.5, 6.4, 4.3, hr(9, 1.8)))
    for s, n in ((-1, "r"), (1, "l")): m.add("lock%s0" % n, "head", (0, -7, -3.5), (0, 0, s * .06), ((-3.8 if s < 0 else 2.4), 0, -.3, 1.4, 7.4 + s, .6, hr(12 + s, 3.4)))
    p, at = "head", (0, -3, 3.6)
    for i in range(2): m.add("hairb%d" % i, p, at, ((.12, 0)[i], 0, 0), (-3.2, 0, -.5, 6.4, 5, 1, hr(14 + i, 3 if i else 0))); p, at = "hairb%d" % i, (0, 4.8, 0)
    m.add("hat", "head", (0, -7.2, 0), (.1, 0, .05), *((-w, -h - 1.25, -w, 2 * w, 1.35, 2 * w, straw) for w, h in ((7.4, -1.2), (6, 0), (4.6, 1.2), (3.1, 2.4), (1.6, 3.5))))
    legs(m, 1.4, lambda s: co(20 + s), lambda s: co(22 + s, 1.6), x=1.9)
    for s, sd in ((-1, "right"), (1, "left")): m.add(sd + "_foot", sd + "_shin", (0, 4.6, 0), (0, 0, 0), (-1.05, -.8, -1.1, 2.1, 2.3, 2.3, sk(32)), (-1.1, .3, -3, 2.2, 1, 2.2, sk(33)), (-1.35, 1.2, -3.3, 2.7, .45, 4.9, straw), (-1.25, .1, -1.9, 2.5, .4, 1.1, straw))
    arms_(m, co, sk, claw_y(col("5a5a44"), col("20201a")), 4.7, wide=1.0, hang=3.6, rag=2, nl=1.5)
    # 허리춤의 바가지, 등의 봇짐, 지팡이
    m.add("gourd", "hips", (3.7, .2, -1.4), (0, 0, -.12), (-1.5, .8, -1.5, 3, 3.2, 3, lambda F: rim(F, mix(col("b8803a"), col("e8c078"), fbm(F.x, F.y, F.z, 4)), 1.15, .7)), (-.9, -.8, -.9, 1.8, 1.8, 1.8, lambda F: rim(F, mix(col("b8803a"), col("e8c078"), fbm(F.x, F.y, F.z, 5)), 1.15, .7)), (-.3, -1.6, -.3, .6, .9, .6, solid(col("5a3a1a"))))
    m.add("pack", "chest", (0, -2, 2.2), (0, 0, .12), (-3.4, -2.4, 0, 6.8, 4.8, 3.4, cl(BU, 1.6)(40)), (-2.6, -3.1, .4, 5.2, 1, 2.6, cl(BU, 1.2)(41)), (-.8, -4.2, .8, 1.6, 1.4, 1.6, cl(BU, 1)(42))); m.add("strap", "chest", (0, -3, -2.45), (0, 0, .75), (-.6, -4.6, -.2, 1.2, 9, .5, cl(BU, 1)(43)))
    m.add("staff", "right_hand", (0, 1.1, 0), (0, 0, 0), (-.5, -10, -.5, 1, 23.6, 1, lambda F: rim(F, mix(col("4a3218"), col("8a6a40"), noise(F.x * 3, F.y * .6, F.z * 3, 3)), 1.15, .75)), (-.9, -11.4, -.9, 1.8, 1.8, 1.8, lambda F: rim(F, mix(col("4a3218"), col("8a6a40"), noise(F.x * 2, F.y * 2, F.z * 2, 4)), 1.15, .75)))
    m.paint(); return m

# ================================================================= 아귀
def agwi():
    m = Model("agwi", "Agwi", 256, 256); SK, SKD, VN = col("8c7c94"), col("4c3e56"), col("5a1c38"); FI = (col("d8361a"), col("ff9a28"), col("fff0a0")); hr = hr_(V3("34283a", "140e18", "6a5874")); CL = V3("5a3a2c", "2a1812", "8a6450"); NA = claw_y(col("3a2c38"), col("100a10")); sk = lambda s=0: skinm(SK, SKD, VN, s)
    def belly(F):       # 터질 듯 부푼 배: 핏줄이 불거지고 안에서 불빛이 비친다
        c = sk(5)(F); v = np.abs(noise(F.x * .55 + 4, F.y * .55, F.z * .55, 12) - .5) < .03; c = np.where(v[..., None], mix(VN, col("ff6a20"), .45), c); F.glow = np.where(v, .5, 0); b = F.box
        if F.name == "north": x = F.x - b[0] - b[3] / 2; y = F.y - b[1] - b[4] * .55; r = np.hypot(x, y); c = mix(c, col("c86a40"), np.clip(.5 - r / 7, 0, 1)); c = np.where((r < .5)[..., None], col("1e1020"), c)
        return c
    def ribbed(F): c = sk(6)(F); r = np.abs(((F.y + .25 * np.abs(F.x)) % 1.3) - .65); return np.where(((r < .27) & F.side)[..., None], c * .5, c)
    m.add("hips", None, (0, 13, .4), (0, 0, 0), (-2.6, -1.4, -1.9, 5.2, 2.8, 3.8, sk(1)), (-3.1, .2, -2.4, 6.2, 4, 4.8, cl(CL, 1.6)(2, 2.8)))
    m.add("waist", "hips", (0, -1, 0), (0, 0, 0), (-2.4, -4.6, -1.4, 4.8, 5, 3, sk(3)))
    m.add("belly", "waist", (0, -1.8, -.8), (0, 0, 0), (-4.4, -3.9, -4.6, 8.8, 7.6, 7, belly), (-3.6, -4.6, -3.9, 7.2, 9, 5.8, belly), (-3.6, -3.1, -5.5, 7.2, 6, 2, belly))
    m.add("chest", "waist", (0, -4.4, .2), (0, 0, 0), (-3.3, -4.8, -1.9, 6.6, 5, 3.8, ribbed))
    m.add("neck0", "chest", (0, -4.6, -.2), (.35, 0, 0), (-.6, -3, -.6, 1.2, 3.4, 1.2, sk(8))); m.add("head", "neck0", (0, -2.8, 0), (-.35, 0, 0), (-3.1, -6, -3.2, 6.2, 5, 6, paint(hface(SK, col("2a1c30"), col("ffb020"), None, 1.4, .3, None, None, 6.4, sclera=col("1a0a10"), eyeglow=1.0, seed=9, top=.6), hollow("1c0e20", 1.55, 2.75, 1.15, .85))), (-2.7, -1.2, -3.35, 5.4, 1, 5.4, sk(9)), (-2.3, -.35, -3.2, 4.6, .8, .5, lambda F: np.where(((F.i % 4 < 3) & (F.v < .5 + .5 * hsh(F.i // 4, F.i * 0, F.i * 0)))[..., None], col("e0d4b0"), col("3a0c08"))))
    m.add("jaw", "head", (0, -.4, -.6), (.32, 0, 0), (-2.6, .4, -2.7, 5.2, 1.4, 4, sk(10)), (-2.1, -.2, -2.65, 4.2, .9, .5, lambda F: np.where(((F.i % 4 < 3) & (F.v > .45 * hsh(F.i // 4, F.i * 0, F.i * 0 + 3)))[..., None], col("e0d4b0"), col("3a0c08"))), (-2, .1, -2.3, 4, .4, 3.4, lambda F: (setattr(F, "glow", np.full(F.u.shape, 1.0)), mix(FI[0], FI[1], fbm(F.x, F.y, F.z, 3)))[1]))
    # 입에서 새는 불: 먹으려는 것마다 불로 변한다
    m.add("fire0", "jaw", (0, .2, -1.2), (.2, 0, 0), (-1.5, -3.2, 0, 3, 3.6, 0, flame(*FI, 3)), (0, -3.2, -1.5, 0, 3.6, 3, flame(*FI, 4)))
    m.add("scalp", "head", (0, -6, 0), (0, 0, 0), (-3.3, -.4, -1.6, 6.6, 1.2, 4.8, hr(11, .6)), (-3.2, .7, .6, 6.4, 3.4, 2.4, hr(12, 1.8)))
    p, at = "head", (0, -5, 2.8)
    for i in range(3): m.add("hairb%d" % i, p, at, ((.12, 0, 0)[i], 0, 0), (-2.7 + .3 * i, 0, -.4, 5.4 - .6 * i, 4.4, .8, hr(13 + i, 3.4 if i == 2 else .8))); p, at = "hairb%d" % i, (0, 4.2, 0)
    for s, n in ((-1, "r"), (1, "l")): m.add("lock%s0" % n, "head", (s * 3, -5.4, -1.2), (0, 0, s * -.06), (-.35, 0, -.9, .7, 6.6 + s, 2, hr(17 + s, 3.6))); m.add("ear_" + n, "head", (s * 2.9, -3, .2), (0, s * -.6, s * -.35), ((0 if s > 0 else -2.6), -.9, -.3, 2.6, 1.8, .6, sk(19)))
    legs(m, .75, lambda s: sk(20), lambda s: sk(21), 5, 4, .4, 1.8)
    for s, sd, n in ((-1, "right", "r"), (1, "left", "l")):
        m.box(sd + "_shin", -.95, -.7, -1, 1.9, 1.4, 2, sk(22)); m.add(sd + "_foot", sd + "_shin", (0, 4, 0), (0, 0, 0), (-.75, -.4, -.8, 1.5, 1.8, 1.6, sk(23)), (-1.1, .6, -2.8, 2.2, 1, 2.6, sk(24)))
        for k in range(3): m.add("c_f%d%s" % (k, n), sd + "_foot", ((k - 1) * .75, 1.1, -2.6), (.1, (k - 1) * -.2, 0), (-.25, -.25, -1.1, .5, .6, 1.3, claw(col("3a2c38"), col("100a10"))))
        m.add(sd + "_arm", "chest", (s * 3.7, -4, 0), (0, 0, 0), (-.75, -1, -.8, 1.5, 7.2, 1.6, sk(25))); m.add(sd + "_fore", sd + "_arm", (0, 6, 0), (0, 0, 0), (-.65, -.3, -.7, 1.3, 7, 1.4, sk(26)), (-.9, -.7, -.95, 1.8, 1.4, 1.9, sk(27)))
        m.add(sd + "_hand", sd + "_fore", (0, 6.5, 0), (0, 0, 0), (-.6, 0, -1.3, 1.2, 1.9, 2.6, sk(28)))
        for k in range(4): a = k - 1.5; m.add("fing%d%s" % (k, n), sd + "_hand", (0, 1.7, a * .7), (a * .14, 0, s * .1), (-.3, 0, -.3, .6, 2, .6, sk(29))); m.add("c_h%d%s" % (k, n), "fing%d%s" % (k, n), (0, 1.8, 0), (0, 0, s * .2), (-.23, 0, -.23, .46, 1.7, .46, NA))
    m.paint(); return m

# ================================================================= 저승사자
def jeoseung_saja():
    m = Model("jeoseung_saja", "JeoseungSaja", 256, 256); RO = V3("1e1c26", "0a0910", "3e3a4e"); SI = V3("2c2a3a", "12111a", "565270"); WH = V3("e8e6ea", "a09ea8", "ffffff"); hr = hr_(); SK, SKD, VN = col("e4e6ee"), col("a4a8bc"), col("7c7e9c"); RE = V3("8a1420", "44060c", "c83a44"); GO = V3("a88a4a", "5c4418", "e8d08a")
    ro = cl(RO, 2.4); si = cl(SI, 2.0, RE[0], .35); sk = lambda s=0: skinm(SK, SKD, VN, s)
    lips = lambda x, y, ax, c, F: np.where((np.hypot(x / 1.0, (y - 6.5) / .3) < 1)[..., None], col("1a1420"), c)
    face = paint(hface(SK, col("0c0a10"), col("8ab8ff"), col("1a1420"), .2, .7, None, None, 7, sclera=col("08080e"), eyeglow=1.0, seed=5), hollow("181824"), lips)
    torso_(m, ro, cl(RE, 1)(3), 7.8, git=cl(WH, 1)(4), rib=cl(RE, 1))
    headbox(m, sk, face); m.add("scalp", "head", (0, -8, 0), (0, 0, 0), (-3.7, .8, -.4, 7.4, 4.6, 4, hr(9, .4)))
    # 갓: 넓은 챙은 성긴 말총이라 비쳐 보인다. 턱으로 늘어진 구슬 갓끈
    def brim(F):
        if F.side: F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        r = np.hypot(F.x, F.z); c = np.where((((F.i + F.j) % 4 < 2))[..., None], RO[0] * 1.3, RO[1]); F.a = np.where(r > 7.5, 0, np.where((r > 4) & (r < 7) & (F.i % 3 == 1) & (F.j % 3 == 1), 0, 1)); return np.where((r > 7)[..., None], RO[2], c)
    m.add("hat", "head", (0, -7.9, 0), (-.05, 0, 0), (-7.6, -.2, -7.6, 15.2, .35, 15.2, brim), (-2.9, -4.2, -2.9, 5.8, 4.2, 5.8, cl(RO, 1)(11)), (-3.1, -1.2, -3.1, 6.2, 1, 6.2, cl(SI, 1)(12)), (-2.5, -4.7, -2.5, 5, .7, 5, cl(SI, 1)(13)), (-3.7, -.15, -3.6, 7.4, 1.7, 7.3, cl(RO, 1)(14)))
    bead = lambda F: rim(F, np.where(((F.j // 3) % 4 == 0)[..., None], GO[0], np.where(((F.j // 3) % 2 == 0)[..., None], col("3a3a52"), col("14141e"))), 1.2, .8)
    for s, n in ((-1, "r"), (1, "l")): m.add("bead%s0" % n, "hat", (s * 3.95, 0, -2.4), (0, 0, s * .06), (-.3, 0, -.3, .6, 7.4, .6, bead)); m.add("bead%s1" % n, "bead%s0" % n, (0, 7.2, 0), (0, 0, s * .16), (-.3, 0, -.3, .6, 6.6, .6, bead))
    # 도포: 넓은 소매, 앞이 트인 긴 자락, 뒷자락
    skirt_(m, ro, 2.2, 8.4, 6.2, 5.6, .13, -.8, 2.5); m.add("over0", "hips", (0, -1, -2.9), (-.05, 0, 0), (-1.4, 0, -.2, 2.8, 5.6, .4, si(14))); m.add("over1", "over0", (0, 5.4, 0), (0, 0, 0), (-1.4, 0, -.2, 2.8, 5, .4, nob(si(15, 1))))
    legs(m, 1.3, lambda s: ro(20), lambda s: cl(WH, 1)(21), x=1.8); feet_(m, lambda s: ro(s), w=1.25)
    arms_(m, ro, sk, claw_y(col("6a6a84"), col("1c1c28")), 4.9, wide=1.2, hang=7, rag=1, nl=1.2, cuff=cl(SI, 1)(22))
    p, at = "chest", (0, -5.6, 2.3)
    for i in range(4): w = 8.4 + .3 * i; m.add("cape%d" % i, p, at, ((.06 if i == 0 else 0), 0, 0), (-w / 2, 0, -.4, w, 4.8, .8, ro(30 + i, 2.6 if i == 3 else .01))); p, at = "cape%d" % i, (0, 4.6, 0)
    # 왼손의 명부(적패지)
    def book(F): c = np.zeros(F.u.shape + (3,)) + col("d8c89a"); c = c * (.9 + .16 * fbm(F.x * 2, F.y * 2, F.z * 2, 3))[..., None]; t = (F.i % 5 < 2) & (hsh(F.i // 5, F.j // 2, F.i * 0) > .4) & (F.v > .1) & (F.v < .9); return np.where((t & (min(F.W, F.H) > 5))[..., None], np.where((F.i // 5 == 1)[..., None], col("a01c20"), col("1c1814")), c)
    m.add("scroll", "left_hand", (0, 1.6, -.4), (0, 0, 0), (-.6, -.6, -2.6, 1.2, 1.2, 5.2, lambda F: rim(F, RE[0] * np.ones(F.u.shape + (1,)), 1.2, .7)), (-.45, -.45, -3.2, .9, .9, 6.4, metal(GO[0], GO[2], GO[1], None, 3))); m.add("page", "scroll", (0, .5, 0), (0, 0, 0), (-.12, 0, -2.2, .24, 6.4, 4.4, book))
    m.paint(); return m
ALL4 = dict(wendigo=wendigo, gumiho=gumiho, egg_ghost=egg_ghost, jangsanbeom=jangsanbeom, werewolf=werewolf)
ALL5 = dict(son_gaksi=son_gaksi, mongdal_ghost=mongdal, gaekgwi=gaekgwi, agwi=agwi, jeoseung_saja=jeoseung_saja)
ALL = {**ALL4, **ALL5}; RIGS = {"gumiho": FOX, "jangsanbeom": JSB}
R3 = lambda *a: {"rot": a}
def pose(n):
    P = {"right_arm": R3(-.25, 0, .16), "left_arm": R3(-.15, 0, -.16), "right_fore": R3(-.5, 0, 0), "left_fore": R3(-.4, 0, 0)}
    if n == "wendigo": P.update({"waist": R3(.2, 0, 0), "chest": R3(.2, 0, 0), "head": R3(-.4, 0, 0), "right_arm": R3(-.9, 0, .2), "left_arm": R3(-.5, 0, -.15), "cape0": R3(-.3, 0, 0)})
    if n == "werewolf": P.update({"waist": R3(.25, 0, 0), "chest": R3(.25, 0, 0), "head": R3(-.45, 0, 0), "right_arm": R3(-1.0, 0, .25), "left_arm": R3(-.6, 0, -.25), "right_leg": R3(-.55, 0, 0), "left_leg": R3(-.55, 0, 0), "right_shin": R3(1.0, 0, 0), "left_shin": R3(1.0, 0, 0), "right_foot": R3(-.45, 0, 0), "left_foot": R3(-.45, 0, 0)})
    if n == "agwi": P.update({"right_arm": R3(-.9, 0, .25), "left_arm": R3(-.4, 0, -.25)})
    if n in ("son_gaksi",): P.update({"right_arm": R3(-1.3, 0, .1), "left_arm": R3(-1.1, 0, -.1), "right_fore": R3(-.1, 0, 0), "left_fore": R3(-.1, 0, 0), "sleeve_r": R3(1.35, 0, 0), "sleeve_l": R3(1.15, 0, 0)})
    if n == "gumiho": P.update({"right_arm": R3(-.75, 0, -.12), "left_arm": R3(-.75, 0, .12), "right_fore": R3(-.75, 0, -.35), "left_fore": R3(-.75, 0, .35), "sleeve_r": R3(1.4, 0, 0), "sleeve_l": R3(1.4, 0, 0)})
    return P
if __name__ == "__main__":
    ims = []; V = ((30, 10), (0, 5), (90, 5), (205, 14))
    names = {"4": list(ALL4), "5": list(ALL5)}.get(sys.argv[2], sys.argv[2:]) if len(sys.argv) > 2 else list(ALL)
    for n in names:
        m = ALL[n](); print(n, len(m.order), m.used, "/", m.th); a = dict(scale=11 if n in ("wendigo", "werewolf") else 13, size=(480, 520), center=(0, 7 if n != "wendigo" else 3, 0))
        if n == "jangsanbeom": ims.append([render(m, stand(m, JSB), yaw=y, pitch=p, scale=14, size=(480, 520), center=(0, 13, -1)) for y, p in V]); continue
        ims.append([render(m, pose(n), yaw=y, pitch=p, **a, **(dict(hide=("fox",)) if n == "gumiho" else {})) for y, p in V])
        if n == "gumiho": ims.append([render(m, stand(m, FOX, pre="f_"), yaw=y, pitch=p, hide=("human",), **{**a, "center": (0, 9, 2), "scale": 12}) for y, p in V])
    o = Image.new("RGB", (480 * 4, 520 * len(ims)))
    for j, r in enumerate(ims):
        for i, im in enumerate(r): o.paste(im, (i * 480, j * 520))
    o.save(sys.argv[1])
