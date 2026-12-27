"""초반 몹 새 모델 3차 (2026-12-27): 하피·잭알로프·화서(불쥐)·살라만더·도깨비불. 작은 몹은 크게 빚어 렌더러가 줄인다."""
from rig import *
from beasts import V3
from tiger import felid_leg
from birds import feath, coverts, plume
from early import skinm
from early2 import IV, IVU
from humans import claw_y
from folk import nob
import sys
FL = (col("d8361a"), col("ff9a28"), col("fff0a0")); FB = (col("1c4ad8"), col("4ac0ff"), col("f4ffff"))
def zflame(c, seed=0, tooth=3):
    """옆면(동·서)에 그리는 불꽃 갈기: 위로 뾰족뾰족. 가장자리가 짙고 뿌리가 희다."""
    def f(F):
        if not F.side or min(F.W, F.H) < 2: F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        t = 1 - F.v; a = (F.x + F.z); n = noise(a * .9, a * 0, a * 0, seed) * .55 + .45 * (1 - np.abs(((a / tooth) % 1) - .5) * 2); w = t / (.22 + .78 * n); F.a = np.where(w > 1, 0, 1); c1 = mix(c[2], c[1], np.clip(w * 1.9, 0, 1)); c1 = mix(c1, c[0], np.clip(w * 2.2 - 1.1, 0, 1)); F.glow = np.full(F.u.shape, .9); return c1
    return f
def ember(c, s=0, g=1.0): return lambda F: (setattr(F, "glow", np.full(F.u.shape, g)), mix(c[1], c[2], fbm(F.x * 1.2, F.y * 1.2, F.z * 1.2, s)))[1]

# ================================================================= 하피
def harpy():
    m = Model("harpy", "Harpy", 256, 256); SK, SKD, VN = col("d8b094"), col("946450"), col("8a4a40"); B = V3("5a5f7a", "2a2c42", "9aa2c0"); P = V3("3a3450", "191626", "6a6088"); CR = V3("c8c4cc", "84808e", "f4f2f4"); LG = V3("d09a30", "7e5414", "f4cc6c"); NA = claw_y(col("3a3038"), col("0c0a10"))
    sk = lambda s=0: skinm(SK, SKD, VN, s); pl = lambda s, C=B: plume(C[0], C[1], C[2], s); hr = lambda s, r=0.0: nob(hair(P[0], P[1], P[2], s, r)); sca = lambda s: scale_mat(LG[0], LG[1], LG[2], 5, 3, None, None, 0, s)
    m.add("hips", None, (0, 13.4, .4), (0, 0, 0), (-2.9, -2, -2.1, 5.8, 4.2, 4.4, pl(1)), (-3.3, -.4, -2.5, 6.6, 3.4, 5.2, nob(fur(B[0], B[1], B[2], 2, 1.4))))
    m.add("chest", "hips", (0, -1.6, 0), (0, 0, 0), (-2.5, -4.2, -1.7, 5, 4.8, 3.4, pl(3)), (-3.3, -8, -2, 6.6, 4.4, 4, pl(4)), (-2.9, -7.6, -2.9, 5.8, 3.2, 1.4, pl(5, P)), (-1.4, -9, -1.3, 2.8, 1.4, 2.6, sk(6)))
    # 어깨와 목둘레의 솜깃
    for i, (x, z, a, b) in enumerate(((-2.6, -1.2, .5, -.5), (0, -1.9, .75, 0), (2.6, -1.2, .5, .5), (-2.4, 1.6, -.5, -.45), (2.4, 1.6, -.5, .45))): m.add("ruff%d" % i, "chest", (x, -8, z), (-a, 0, b * -1), (-1.8, -.3, -.5, 3.6, 3, 1, nob(fur(CR[0], CR[1], CR[2], 8 + i, 1.6))))
    m.add("head", "chest", (0, -8.6, -.2), (0, 0, 0), (-3, -6.4, -3, 6, 6.4, 6, hface(SK, col("2a2236"), col("ffc020"), col("7a2430"), .5, 1.0, None, None, 6.1, sclera=col("1a1008"), eyeglow=.9, seed=4)))
    m.add("nose", "head", (0, -3.1, -3), (.2, 0, 0), (-.45, -.8, -.9, .9, 1.7, 1, sk(7))); m.add("jaw", "head", (0, -.9, -2.9), (.02, 0, 0), (-1.2, 0, -.35, 2.4, .8, 1.4, sk(8)))
    for x in (-.8, .8): m.add("fang%d" % (x > 0), "head", (x, -1.35, -3.15), (0, 0, 0), (-.2, 0, -.2, .4, .9, .4, IV))
    m.add("scalp", "head", (0, -6.4, 0), (0, 0, 0), (-3.4, -.7, -3.2, 6.8, 1.9, 6.8, hr(10)), (-3.35, 1, .1, 6.7, 5.4, 3.4, hr(11)))
    for s, n in ((-1, "r"), (1, "l")):
        X = lambda w: 0 if s > 0 else -w
        m.add("lock_" + n, "head", (s * 3, -6, -1.9), (0, 0, s * -.12), (-.5, 0, -1.2, 1, 7.4, 2.8, hr(12 + s, 3))); m.add("ear_" + n, "head", (s * 2.9, -3.6, -.2), (0, s * -.5, s * -.4), (X(3.2), -.8, -.3, 3.2, 1.6, .6, sk(14)))
        for k in range(3): m.add("quill%d_%s" % (k, n), "head", (s * (1.6 + .5 * k), -6.6 + 1.1 * k, .6 + .9 * k), (1.1 - .15 * k, 0, s * (.35 + .2 * k)), (-.8, 0, 0, 1.6, 0, 5.4 - .6 * k, feath(P[0], B[0], CR[2], "z", 1, None, None, k)))
    m.add("quillm", "head", (0, -7, -1.4), (1.25, 0, 0), (-.9, 0, 0, 1.8, 0, 6.4, feath(P[0], B[0], CR[2], "z", 1, None, None, 9)))
    p, at = "head", (0, -5.8, 3.2)
    for i in range(3): w = (6.4, 6, 5)[i]; m.add("hairb%d" % i, p, at, ((.12, 0, 0)[i], 0, 0), (-w / 2, 0, -.5, w, 4.8, 1, hr(16 + i, 3.4 if i == 2 else 0))); p, at = "hairb%d" % i, (0, 4.6, 0)
    # 날개: 팔 대신. +z 가 아래로 드리운다
    for s, n in ((-1, "r"), (1, "l")):
        fx = lambda x, w: x if s > 0 else -x - w
        m.add("wing_" + n, "chest", (s * 3, -7, .6), (-1.35, 0, 0), (fx(-.4, 9), -.9, -1, 9, 1.8, 2, pl(20)), (fx(0, 8.8), -.2, .8, 8.8, 0, 3.8, coverts(P[0], B[0], B[2], 3, 1)), (fx(0, 8.8), .35, .8, 8.8, 0, 3.2, coverts(P[1], P[0], B[0], 2, 2)))
        for k in range(5): m.box("wing_" + n, fx(.1 + 1.75 * k, 2.4), .08 + .04 * (k % 2), 2, 2.4, 0, 6.8 + .3 * k, feath(P[0], B[0], CR[0] if k % 2 else B[2], "z", 1, P[1], None, k))
        m.add("outer_" + n, "wing_" + n, (s * 8.4, 0, 0), (0, 0, 0), (fx(-.3, 7.6), -.7, -.8, 7.6, 1.4, 1.6, pl(21)), (fx(0, 7.6), -.15, .6, 7.6, 0, 3.4, coverts(P[0], B[0], B[2], 3, 3)), (fx(0, 7.4), .3, .6, 7.4, 0, 2.8, coverts(P[1], P[0], B[0], 2, 4)))
        for k in range(4): m.box("outer_" + n, fx(.1 + 1.75 * k, 2.4), .1 + .04 * (k % 2), 1.6, 2.4, 0, 8.4, feath(P[0], B[0], CR[0] if k % 2 else B[2], "z", 1, P[1], None, k + 8))
        for k in range(6): m.add("prim%d_%s" % (k, n), "outer_" + n, (s * (7 - .3 * k), .02 + .05 * k, .1 + .55 * k), (0, s * -(.1 + .22 * k), 0), (fx(0, 10.6 - .5 * k), 0, -1.1, 10.6 - .5 * k, 0, 2.2, feath(P[0], B[0], CR[2], "x", s, P[1], None, k + 14)))
        for k in range(2): m.add("c_w%d%s" % (k, n), "outer_" + n, (s * (.2 + .9 * k), 0, -.8), (0, s * -.3, 0), (-.25, -.25, -1.8, .5, .5, 2, claw(col("3a3038"), col("0c0a10"))))
        # 새 다리
        m.add("leg_" + n, "hips", (s * 1.6, 1.4, 0), (0, 0, 0), (-1.45, -1, -1.6, 2.9, 4.6, 3.2, nob(fur(B[0], B[1], B[2], 24, 1.2)))); m.add("shank_" + n, "leg_" + n, (0, 3, .3), (0, 0, 0), (-.6, -.2, -.65, 1.2, 4.8, 1.3, sca(25)))
        m.add("foot_" + n, "shank_" + n, (0, 4.4, 0), (0, 0, 0), (-.85, -.5, -.95, 1.7, 1.2, 1.9, sca(26)))
        for k in range(4): a = (k - 1) * .5 if k < 3 else math.pi; m.add("toe%d%s" % (k, n), "foot_" + n, (0, .2, 0), (.12, a, 0), (-.42, -.35, -2.7, .84, .8, 2.6, sca(27))); m.add("c_t%d%s" % (k, n), "toe%d%s" % (k, n), (0, -.1, -2.5), (.55, 0, 0), (-.3, -.3, -2.2, .6, .7, 2.4, claw(col("3a3038"), col("0c0a10"))))
    m.add("tail", "hips", (0, .8, 2), (-.75, 0, 0), (-1.5, -.8, -.6, 3, 1.6, 2, pl(28)))
    for k in range(5): a = (k - 2) * .24; m.add("fan%d" % k, "tail", (a * 2.4, .05 * abs(k - 2), .6), (0, a, 0), (-1.3, 0, 0, 2.6, 0, 9.4 - .6 * abs(k - 2), feath(P[0], B[0], CR[2], "z", 1, P[1], None, k + 30)))
    m.paint(); return m

# ================================================================= 잭알로프 (렌더러가 0.5배)
def jackalope():
    m = Model("jackalope", "Jackalope", 256, 128); C = V3("9a7650", "644628", "c8a67a"); W = V3("e8dcc4", "b8a888", "fff8e8"); AN = (col("c8a87a"), col("6e4c2c"), col("f4e8cc")); DK = V3("3a2a1c", "1a120c", "6a4e34")
    tick = lambda s: (lambda F: np.clip((hsh(F.i // 2, F.j // 3, F.i * 0 + s) - .82) * 6, 0, .8)); f = lambda s, b=.2, **q: pelt(C[0], C[1], C[2], s, tick(s), DK[0], W[0], b, **q); w = lambda s, **q: pelt(W[0], W[1], W[2], s, **q)
    m.add("body", None, (0, 16.4, 3), (0, 0, 0), (-3.6, -4.2, -3.4, 7.2, 7.4, 7.4, f(1, .25)), (-3, -3.6, 3.2, 6, 6, 1.8, f(2, .3)))
    m.add("tail", "body", (0, -1.4, 4.6), (-.5, 0, 0), (-1.4, -2.4, -.4, 2.8, 3.2, 2.6, w(3, tip=.6)), (-1.2, -2.8, -.8, 2.4, 3, 1, pelt(DK[0], DK[1], DK[2], 4)))
    m.add("chest", "body", (0, -.4, -3), (0, 0, 0), (-3, -3.6, -5.2, 6, 6.8, 6, f(5, .25)), (-2.4, -1.4, -5.8, 4.8, 4.4, 1.4, w(6, tip=.8)))
    m.add("neck", "chest", (0, -2, -3.8), (-.5, 0, 0), (-2.1, -3.2, -2.2, 4.2, 5, 4.2, f(7, 0)), (-1.7, -2, -2.6, 3.4, 4, 1, w(8, tip=.8)))
    m.add("head", "neck", (0, -2.8, -.6), (.5, 0, 0), (-2.6, -3.6, -4, 5.2, 5, 5.4, f(9, .2)), (-1.7, -1.7, -6.2, 3.4, 2.9, 2.6, f(10, .4)), (-1.35, -.6, -6.6, 2.7, 1.7, .9, w(11)), (-.6, -1.5, -6.55, 1.2, .8, .6, solid(col("3a1c1c"), .1)), (-.55, .9, -6.4, 1.1, .9, .5, IV))
    m.add("jaw", "head", (0, 1, -3), (.02, 0, 0), (-1.2, 0, -2.6, 2.4, .9, 3, w(12)))
    whisk = lambda F: (setattr(F, "a", np.where((F.j % 4 == 1) & F.side, 1, 0)), np.zeros(F.u.shape + (3,)) + col("f4ecdc"))[1]
    for s, n in ((-1, "r"), (1, "l")):
        X = lambda q: 0 if s > 0 else -q
        m.add("eye_" + n, "head", (s * 2.55, -1.4, -2), (0, 0, 0), (-.35, -1.05, -1.15, .7, 2.1, 2.3, w(13)), (-.5, -.75, -.85, 1, 1.5, 1.7, eyem(col("6a3410"), col("1a0c06"), None, None, .0)), (-.55, -.55, -.6, 1.1, .5, .5, solid(col("ffffff"), 0, 0, .3)))
        m.add("cheek_" + n, "head", (s * 2.2, .2, -2.2), (0, s * -.3, 0), (-.7, -1.1, -1.4, 1.4, 2.2, 3, f(14 + s, .5))); m.add("whisk_" + n, "head", (s * 1.6, -.2, -5.4), (0, s * -.4, 0), (X(4), -.9, 0, 4, 2, 0, whisk))
        inner = lambda F: (lambda q: np.where(((F.name == "north") & (F.u > .25) & (F.u < .75) & (F.v < .95))[..., None], col("d89a88") * (.8 + .3 * F.v)[..., None], q))(f(16, 0)(F))
        m.add("ear_" + n, "head", (s * 1.5, -3.2, .3), (-.35, s * -.25, s * .3), (-1.1, -5.2, -.45, 2.2, 5.6, .9, inner)); m.add("eartip_" + n, "ear_" + n, (0, -5, 0), (-.2, 0, 0), (-.95, -3.8, -.4, 1.9, 4.2, .8, inner), (-.7, -4.8, -.35, 1.4, 1.4, .7, pelt(DK[0], DK[1], DK[2], 17)))
        # 뿔: 밖·뒤로 휘며 가지 넷
        am = lambda s=0: bone(AN[0], AN[1], None, True, 18 + s, .8)
        m.add("hornA_" + n, "head", (s * 1.3, -3.4, -2.1), (-.2, 0, s * .55), (-.75, -.7, -.75, 1.5, 1.2, 1.5, am(1)), (-.55, -4.4, -.55, 1.1, 4.8, 1.1, am())); m.add("hornB_" + n, "hornA_" + n, (0, -4.2, 0), (-.35, 0, s * -.2), (-.48, -4, -.48, .96, 4.3, .96, am(2))); m.add("hornC_" + n, "hornB_" + n, (0, -3.8, 0), (-.2, 0, s * -.5), (-.36, -3.6, -.36, .72, 3.9, .72, bone(AN[0], AN[1], AN[2], True, 21)))
        for k, (par, y, rx, rz, l) in enumerate((("hornA_", -1.4, .95, .1, 2.8), ("hornB_", -.4, .8, .35, 3), ("hornB_", -2.8, .2, .85, 2.8), ("hornC_", -1.4, .7, -.3, 2.2))): m.add("tine%d_%s" % (k, n), par + n, (0, y, 0), (rx, 0, s * rz), (-.32, -l, -.32, .64, l + .2, .64, bone(AN[0], AN[1], AN[2], True, 22 + k)))
        # 앞다리와 긴 뒷다리
        m.add("arm_" + n, "chest", (s * 1.9, 1.6, -2.8), (0, 0, 0), (-1, -2, -1.2, 2, 4.4, 2.4, f(26, 0))); m.add("paw_" + n, "arm_" + n, (0, 2.2, 0), (0, 0, 0), (-.75, -.2, -.8, 1.5, 3.2, 1.6, f(27, .3)), (-.9, 2.2, -1.6, 1.8, 1.4, 2.5, w(28)))
        m.add("thigh_" + n, "body", (s * 3.1, .4, .6), (0, 0, 0), (-1.3, -3, -2.8, 2.6, 6.2, 5.6, f(29 + s, .1))); m.add("shank_" + n, "thigh_" + n, (0, 2.4, 1.6), (0, 0, 0), (-.9, -.6, -.9, 1.8, 4.6, 1.8, f(31, 0)))
        m.add("foot_" + n, "shank_" + n, (0, 3.6, 0), (0, 0, 0), (-1.1, -.7, -5.6, 2.2, 1.7, 6.6, f(32, .5)), *((-1.1 + .75 * k, -.1, -6.1, .7, 1, 1, w(33)) for k in range(3)))
    m.paint(); return m

# ================================================================= 화서 (불쥐, 렌더러가 0.4배)
RAT = Rig((0, 16.4, 0), dict(x=2.2, y=17.6, z=-4.4, l1=2.9, l2=2.7, ha=1.5, rz=-.4), dict(x=2.6, y=17, z=4.4, l1=3.2, l2=3, ha=1.8, rz=.4))
def fire_rat():
    m = Model("fire_rat", "FireRat", 256, 128); R = V3("b8341c", "6a120c", "f0743a"); BE = col("f0b878"); PK = V3("d8887a", "8a4438", "f4b8a8"); AS = V3("3a1a16", "180808", "7a3426")
    def hot(g, s, lo=.55):          # 털 사이로 불씨가 비친다
        def f(F): c = g(F); q = hsh(F.i // 2, F.j // 3, F.i * 0 + s) > .93; v = (noise(F.x * .8 + 3, F.y * .5, F.z * .8, s) > .66) & q; F.glow = np.where(v, .9, 0); return np.where(v[..., None], FL[1], c)
        return f
    f = lambda s, b=.22, **q: hot(pelt(R[0], R[1], R[2], s, None, None, BE, b, **q), s); pk = lambda s: solid(PK[0], .2, s)
    m.add("body", None, (0, 16.4, 0), (0, 0, 0), (-3.3, -3.4, -6, 6.6, 6.8, 5.4, f(1)), (-3.9, -4, -1.2, 7.8, 7.8, 6.6, f(2)), (-3.2, -3.2, 5, 6.4, 6.2, 1.8, f(3)))
    m.add("neck", "body", (0, -.8, -5.4), (.1, 0, 0), (-2.8, -2.6, -2.4, 5.6, 5.6, 3.4, f(4)), (-3.3, -2.8, -1, 6.6, 6.2, 1.6, nob(f(5, .2, tip=1))))
    m.add("head", "neck", (0, -.4, -2), (.1, 0, 0), (-2.5, -2.6, -4, 5, 4.8, 4.4, f(6)), (-1.7, -1.4, -6.4, 3.4, 3.2, 3, f(7, .4)), (-1.05, -.8, -7.8, 2.1, 2.3, 1.8, pelt(BE, BE * .7, BE * 1.1, 8)), (-.6, -.9, -8.2, 1.2, 1, .7, solid(col("e87a7a"), .1)), (-.7, 1.4, -7.5, 1.4, 1.7, .5, lambda F: np.where((np.abs(F.u - .5) < .08)[..., None], col("7a5018"), col("f4d088") * (1.1 - .3 * F.v)[..., None])))
    m.add("jaw", "head", (0, 1.5, -3.4), (.04, 0, 0), (-1.1, 0, -3, 2.2, 1, 3.4, pelt(BE, BE * .7, BE * 1.1, 9)))
    whisk = lambda F: (setattr(F, "a", np.where((F.j % 4 == 1) & F.side, 1, 0)), setattr(F, "glow", np.full(F.u.shape, .5)), np.zeros(F.u.shape + (3,)) + col("ffd890"))[2]
    for s, n in ((-1, "r"), (1, "l")):
        X = lambda q: 0 if s > 0 else -q
        m.add("eye_" + n, "head", (s * 2.1, -.9, -3.7), (0, s * -.5, 0), (-.75, -.7, -.5, 1.5, 1.4, .9, eyem(col("ffb020"), col("fff4c0"), None, col("2a0806")))); m.add("whisk_" + n, "head", (s * 1.2, .4, -6.6), (0, s * -.4, 0), (X(4), -.9, 0, 4, 2, 0, whisk))
        m.add("ear_" + n, "head", (s * 2, -2, -.8), (-.15, s * -.35, s * .45), (-1.8, -3.4, -.35, 3.6, 3.8, .7, f(10, 0)), (-1.3, -2.9, -.5, 2.6, 3, .3, pk(11)), (-1.4, -3.9, -.3, 2.8, .7, .6, f(12, 0)))
    def lg(mm, i, a, l, ft, sd, L):
        if i < 2: mm.box(a, -1.2, -1.8, -1.4, 2.4, 5, 2.8, f(13 + i, 0))
        else: mm.box(a, -1.5, -2.8, -2.4, 3, 6, 5, f(15 + i, 0))
        mm.box(l, -.65, -.6, -.7, 1.3, L["l2"] + 1, 1.4, solid(AS[0], .2, 5)); mm.box(ft, -.95, L["ha"] - 1.1, -2.4, 1.9, 1.1, 3.4, pk(18)); mm.box(ft, -.6, -.4, -.6, 1.2, L["ha"], 1.2, solid(AS[0], .2, 6))
        for k in range(3): mm.add("c_%d_%d" % (i, k), ft, ((k - 1) * .62, L["ha"] - .5, -2.3), (.2, (k - 1) * -.2, 0), (-.22, -.25, -1.4, .44, .55, 1.6, claw(col("4a2018"), col("ffb050"))))
    add_legs(m, RAT, lg)
    # 등줄기의 불꽃 갈기: 겹친 판 셋씩
    for i, (z, l, h) in enumerate(((-5, 5, 4.4), (-1.4, 5.4, 6), (2.6, 5, 5))): m.add("fire%d" % i, "body", (0, -3.4, z), (-.12, 0, 0), *((x, -h * k, -1, 0, h * k + .6, l, zflame(FL, i * 5 + j)) for j, (x, k) in enumerate(((0, 1), (-1.5, .72), (1.5, .72)))))
    m.add("firen", "neck", (0, -2.2, -1), (-.2, 0, 0), *((x, -3.4 * k, -1.2, 0, 3.4 * k + .5, 3.4, zflame(FL, 30 + j)) for j, (x, k) in enumerate(((0, 1), (-1.2, .7), (1.2, .7)))))
    def tailm(s): return lambda F: rim(F, np.where(((F.z * 1.6).astype(int) % 2 == 0)[..., None], PK[0], PK[0] * .78) * (.9 + .2 * fbm(F.x, F.y, F.z, s))[..., None], 1.08, .8)
    W = (1.5, 1.3, 1.1, .95, .8, .7); chain(m, "tail", "body", (0, .4, 6.2), 6, 3.4, (-.15, 0, 0), (.12, 0, 0), lambda i: [(-W[i] / 2, -W[i] / 2, -.2, W[i], W[i], 3.8, tailm(20 + i))])
    m.add("tflame", "tail5", (0, 0, 3), (0, 0, 0), (-.9, -1.6, -.9, 1.8, 2, 1.8, ember((FL[0], FL[1], FL[2]), 3)), (-1.9, -5.6, 0, 3.8, 6.4, 0, flame(*FL, 3)), (0, -5.6, -1.9, 0, 6.4, 3.8, flame(*FL, 4)), (-1.4, -4, -.7, 2.8, 4.4, 1.4, flame(*FL, 5)))
    m.paint(); return m

# ================================================================= 살라만더 (렌더러가 0.5배)
def salamander():
    m = Model("salamander", "Salamander", 256, 128); K_ = V3("2c2220", "0e0a0a", "5a443c"); LV = (col("e8481a"), col("ffb030"), col("fff0a0")); NA = claw(col("4a2a1c"), col("ff9a3a"))
    def rock_(s, belly=True, spot=True):   # 식은 용암 껍질: 갈라진 틈과 노란 불점
        def f(F):
            cid, e = voronoi(F.x / 1.6 + 20, F.y / 1.6 + 20, F.z / 1.6 + 20, s); c = mix(K_[1], K_[0], np.clip(e * 2.6, 0, 1)) * (.8 + .5 * cid)[..., None]; c = np.where((e > .5)[..., None], mix(c, K_[2], .5), c); act = noise(F.x * .35 + 2, F.y * .35, F.z * .35, s + 3); cr = (e < .1) & (act > .42); c = np.where(cr[..., None], mix(LV[0], LV[1], np.clip(act * 1.4 - .4, 0, 1)), c); g = np.where(cr, 1.0, 0)
            if spot: c2, e2 = voronoi(F.x / 3.4 + 7, F.y / 3.4 + 7, F.z / 3.4 + 7, 11); sp = (c2 > .55) & (e2 > .42) & (F.name != "bottom"); c = np.where(sp[..., None], mix(LV[1], LV[2], np.clip(e2 - .3, 0, 1)), c); g = np.where(sp, .75, g)
            if belly: b = (F.v - .72) * 4 if F.side else np.where(F.name == "bottom", 1.0, 0.0) * np.ones_like(F.u); k = np.clip(b, 0, 1); pl = np.where((F.z % 1.8 < .35), .7, 1.0); c = mix(c, col("c84a20") * (pl * (.8 + .35 * act))[..., None], k); g = np.where(k > .5, .3, g)
            F.glow = g; return rim(F, c, 1.06, .8)
        return f
    r = rock_
    m.add("body", None, (0, 18.6, -1), (0, 0, 0), (-4.2, -3, -7.6, 8.4, 6.2, 5, r(1)), (-4.7, -3.4, -3, 9.4, 6.8, 5.2, r(2)))
    m.add("rump", "body", (0, 0, 1.6), (0, 0, 0), (-4.6, -3.2, -.4, 9.2, 6.4, 5.4, r(3)), (-3.7, -2.7, 4.6, 7.4, 5.6, 3.6, r(4)))
    m.add("head", "body", (0, -.6, -7), (0, 0, 0), (-3.4, -2.4, -2.2, 6.8, 4.8, 3, r(5)), (-4.4, -2.7, -6.6, 8.8, 3.4, 5, r(6, False)), (-3.5, -2.3, -9.6, 7, 2.9, 3.4, r(7, False)), (-2.4, -1.9, -10.6, 4.8, 2.3, 1.4, r(8, False, False)), (-3, .4, -9.4, 6, .5, 7, solid(col("ff7a20"), .2, 2, .8)))
    tooth = lambda F: (setattr(F, "a", np.where((F.i % 4 < 3) & (np.abs(F.i % 4 - 1) * .4 + F.v < .95) & F.side, 1, 0)), np.zeros(F.u.shape + (3,)) + col("f0e0c0"))[1]
    m.add("teeth", "head", (0, .5, 0), (0, 0, 0), (-3.1, 0, -9.3, 6.2, 1, 6, tooth))
    m.add("jaw", "head", (0, 1, -1.6), (.02, 0, 0), (-3.9, 0, -4.8, 7.8, 1.9, 5, r(9)), (-3, 0, -7.6, 6, 1.6, 3.2, r(10)), (-2.6, -.25, -7.2, 5.2, .5, 7, solid(LV[1], .2, 3, 1.0)))
    m.add("tongue", "jaw", (0, -.2, -5), (0, 0, 0), (-.8, -.3, -3.4, 1.6, .5, 4, solid(LV[2], .1, 4, 1.0)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("eye_" + n, "head", (s * 3.3, -2.5, -5.2), (0, s * -.35, 0), (-1.2, -1.4, -1.3, 2.4, 2.4, 2.6, eyem(col("ffc030"), col("fff8d0"), col("1a0804"), col("241210"))), (-1.35, -1.8, -1.45, 2.7, .9, 2.9, r(12, False, False)))
        for k in range(3): m.add("gill%d_%s" % (k, n), "head", (s * 3.2, -1 + 1.2 * k, -.8), (0, s * (.9 - .15 * k), s * (-.35 + .3 * k)), *((((0 if s > 0 else -5), -1.1, 0, 5, 2.2, 0, finf(s, k)),)))
    # 다리: 옆으로 벌린 위뼈 → 아래뼈 → 발가락
    for i in range(4):
        s = -1 if i % 2 == 0 else 1; fx = lambda x, w: x if s > 0 else -x - w
        m.add("leg%d" % i, "body" if i < 2 else "rump", (s * 3.8, 1, -5.6 if i < 2 else 4.4), (0, 0, 0), (fx(-.8, 5.8), -1.2, -1.3, 5.8, 2.5, 2.7, r(14 + i, False)))
        m.add("low%d" % i, "leg%d" % i, (s * 4.4, .2, 0), (0, 0, 0), (-1.05, -.8, -1.1, 2.1, 4, 2.2, r(18 + i, False, False))); m.add("foot%d" % i, "low%d" % i, (0, 3.2, 0), (0, 0, 0), (-1.4, 0, -2, 2.8, 1, 3.4, r(22 + i, False, False)))
        for k in range(4): a = (k - 1.5) * .42; m.add("fing%d_%d" % (i, k), "foot%d" % i, ((k - 1.5) * .8, .5, -1.6), (.05, -a, 0), (-.35, -.4, -2.2, .7, .85, 2.4, r(26, False, False)), (-.25, -.25, -3.2, .5, .6, 1.2, NA))
    # 등불꽃과 꼬리
    for i, (par, z, h, l) in enumerate((("body", -6.6, 4, 5), ("body", -2.4, 5.6, 5), ("rump", 1.2, 5, 5))): m.add("fire%d" % i, par, (0, -2.9, z), (-.1, 0, 0), *((x, -h * k, -1, 0, h * k + .5, l, zflame(LV, i * 5 + j, 2.6)) for j, (x, k) in enumerate(((0, 1), (-1.4, .65), (1.4, .65)))))
    W, H = (6.2, 5, 4, 3, 2), (5, 4.2, 3.4, 2.6, 1.8)
    p = "rump"
    for i in range(5): m.add("tail%d" % i, p, (0, .2, 7.6) if i == 0 else (0, .15, 5), (0, 0, 0), (-W[i] / 2, -H[i] / 2, -.6, W[i], H[i], 5.8, r(30 + i)), (0, -H[i] / 2 - 2.6 + .25 * i, 0, 0, 3 - .2 * i, 5, zflame(LV, 40 + i, 2.4))); p = "tail%d" % i
    m.add("tflame", "tail4", (0, 0, 5), (0, 0, 0), (-1.1, -1.1, -.8, 2.2, 2.2, 1.8, ember(LV, 5)), (-2.4, -4.6, .4, 4.8, 6, 0, flame(*LV, 6)), (0, -4.6, -1.8, 0, 6, 4.6, flame(*LV, 7)))
    m.paint(); return m
def finf(s, k):
    """목덜미의 불꽃 아가미: 바깥으로 갈수록 가늘어진다."""
    def f(F):
        if F.name not in ("north", "south"): F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        t = (F.x - F.box[0]) / F.box[3]; t = t if s > 0 else 1 - t; d = np.abs(F.v - .5) * 2; F.a = np.where(d > (1 - t) * (.75 + .35 * np.sin(t * 16 + k)) + .08, 0, 1); F.glow = np.full(F.u.shape, .9); return mix(col("ffb030"), col("c82a10"), t)
    return f

# ================================================================= 도깨비불 (렌더러가 1/3)
def dokkaebi_fire():
    m = Model("dokkaebi_fire", "DokkaebiFire", 256, 128); D, M_, H = FB; W = col("ffffff")
    CO = mix(M_, H, .45)
    def core(F):                    # 불덩이에 어른거리는 도깨비 얼굴. 가운데가 희고 가장자리로 갈수록 푸르다
        n = fbm(F.x * .6, F.y * .45, F.z * .6, 2); r = np.sqrt(F.x ** 2 + F.y ** 2 + F.z ** 2) / 6.4; ed = np.hypot((F.u - .5) * 2, (F.v - .5) * 2); c = mix(H, M_, np.clip(ed * .75 + .7 * (n - .45), 0, 1)); c = mix(c, D, np.clip(ed * 1.1 - .75 + .8 * (n - .5), 0, .75)); F.glow = np.full(F.u.shape, 1.0)
        if F.name == "north" and F.box[3] > 6:
            x = F.x; y = F.y; ax = np.abs(x); e = (np.hypot((ax - 2) / 1.35, (y + .9 + (2 - ax) * -.45) / .95) < 1) & (y > -1.6 + (2 - ax) * .4); my = 1.9 - .15 * ax * ax; mo = (y > my - .1) & (y < my + 1.0 - .04 * ax * ax) & (ax < 3); fg = mo & (np.abs(ax - 1.35) < .2) & (y < my + .6); k = (e | mo) & ~fg; c = np.where(k[..., None], col("0a1c68"), c); pu = np.hypot((ax - 1.75) / .42, (y + .75) / .42) < 1; c = np.where((pu & e)[..., None], W, c); F.glow = np.where(k & ~(pu & e), .3, 1.0)
        return c
    fl = lambda s: flame(D, M_, CO, s)
    def lick(s):                    # 아래도 불꽃처럼 말려 올라간 자락
        g = fl(s)
        def f(F): c = g(F); yb = (1 - F.v) * F.H / K; lo = 3.4 * np.abs(F.u - .5) * 2 + 1.6 * noise((F.x + F.z) * 1.2, F.x * 0, F.x * 0, s + 50); F.a = np.where(yb < lo, 0, F.a) if F.side else F.a; return mix(D, c, np.clip(yb / 5, .35, 1))
        return f
    m.add("core", None, (0, 12, 0), (0, 0, 0), (-4, -3.7, -4.6, 8, 7.4, 9.2, core), (-4.9, -3, -3.4, 9.8, 6, 6.8, core), (-3.2, -4.9, -3.3, 6.4, 9.8, 6.6, core), (-1.9, 4.6, -1.8, 3.8, 1.5, 3.6, core), (-.9, 5.8, -.9, 1.8, 1.5, 1.8, ember((D, D, M_), 5)))
    for s, n in ((-1, "r"), (1, "l")): m.add("hornf_" + n, "core", (s * 2.6, -4, -3), (.1, 0, s * .4), (-1.1, -4.4, 0, 2.2, 5.4, 0, flame(M_, H, W, 6 + s)), (0, -4.4, -1.1, 0, 5.4, 2.2, flame(M_, H, W, 8 + s)))
    # 겉불꽃: 얼굴은 비워 두고 옆·뒤를 감싼다
    m.add("shell", None, (0, 12, 0), (0, 0, 0))
    for i in range(7): a = math.pi + (i - 3) * .62; m.add("lick%d" % i, "shell", (-math.sin(a) * 5.3, 5.6, -math.cos(a) * 5.3), (0, a, 0), (-3.2, -15 + 1.5 * abs(i - 3), 0, 6.4, 16 - 1.5 * abs(i - 3), 0, lick(12 + i)))
    for i, (x, z, w, h) in enumerate(((0, .6, 7, 12.5), (-2.4, 2, 5, 9), (2.6, 1.4, 5, 10), (0, 3.6, 6, 9))): m.add("lap%d" % i, "core", (x, -3.6, z), (0, i * .7, 0), (-w / 2, -h, 0, w, h + 1.4, 0, fl(20 + i)), (0, -h * .85, -w / 2, 0, h * .85 + 1.4, w, fl(26 + i)))
    # 둘레를 도는 작은 불씨 셋
    m.add("orbit", None, (0, 12, 0), (0, 0, 0))
    for i in range(3): a = i * 2 * math.pi / 3; m.add("spark%d" % i, "orbit", (math.sin(a) * 10.5, (-3, 2.5, -.5)[i], math.cos(a) * 10.5), (0, 0, 0), (-.9, -.9, -.9, 1.8, 1.8, 1.8, ember((D, M_, H), 30 + i)), (-1.5, -4, 0, 3, 4.8, 0, fl(32 + i)), (0, -4, -1.5, 0, 4.8, 3, fl(35 + i)))
    m.paint(); return m
ALL = dict(harpy=harpy, jackalope=jackalope, fire_rat=fire_rat, salamander=salamander, dokkaebi_fire=dokkaebi_fire)
R3 = lambda *a: {"rot": a}
def pose(m, n):
    if n == "harpy": P = {"leg_r": R3(.3, 0, 0), "leg_l": R3(.1, 0, 0), "shank_r": R3(.35, 0, 0), "shank_l": R3(.3, 0, 0), "foot_r": R3(-.2, 0, 0)}; [P.update({"wing_" + q: R3(0, 0, s * -.25), "outer_" + q: R3(0, 0, s * .15)}) for s, q in ((-1, "r"), (1, "l"))]; return P
    if n == "jackalope": P = {}; [P.update({"arm_" + q: R3(.12, 0, 0), "paw_" + q: R3(-.12, 0, 0), "thigh_" + q: R3(-.35, 0, 0), "shank_" + q: R3(.9, 0, 0), "foot_" + q: R3(-.55, 0, 0)}) for q in "rl"]; return P
    if n == "fire_rat": return stand(m, RAT)
    return {}
if __name__ == "__main__":
    ims = []; Z = {"harpy": (12, (0, 9, 0)), "jackalope": (17, (0, 10, 0)), "fire_rat": (15, (0, 15, 3)), "salamander": (11, (0, 18, 6)), "dokkaebi_fire": (17, (0, 9, 0))}
    for n in sys.argv[2:] or list(ALL):
        m = ALL[n](); print(n, len(m.order), m.used, "/", m.th); sc, c = Z[n]; ims.append([render(m, pose(m, n), yaw=y, pitch=p, scale=sc, size=(560, 480), center=c) for y, p in ((32, 14), (0, 5), (90, 5), (205, 20))])
    o = Image.new("RGB", (560 * 4, 480 * len(ims)))
    for j, r in enumerate(ims):
        for i, im in enumerate(r): o.paste(im, (i * 560, j * 480))
    o.save(sys.argv[1])
