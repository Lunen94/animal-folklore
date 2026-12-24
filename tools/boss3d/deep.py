"""물의 보스와 용: 현무, 크라켄, 아스피도켈론, 파프니르."""
from rig import *
from beasts import V3, IV, goldm, jadem, GOLD, GOLDH, GOLDL
from beasts2 import sideflame, firehair, flatflame
from serpents import smooth, place, headto, euler
# ================================================================= 현무: 북쪽의 거북과 뱀. 육각 등딱지 틈으로 푸른 물빛
TORT = Rig((0, 19, 0), dict(x=5.6, y=18.6, z=-5.2, l1=2.6, l2=2.4, ha=1.2, rz=-.6), dict(x=5.6, y=18.6, z=5.4, l1=2.6, l2=2.4, ha=1.2, rz=.6))
SNK = [(0, 18, 9.5), (3, 16, 13), (7, 14, 10), (7.5, 13, 4), (5, 11, -1), (0, 9.5, -3), (-5, 11, -4), (-7.5, 13, -7), (-7, 10, -11), (-5, 6, -14), (-2, 3.5, -18), (0, 4.5, -22), (0, 8, -25)]
def tortoise():
    m = Model("black_tortoise", "BlackTortoise", 256, 128); S, SL, SH = V3("28333c", "10161c", "566a76"); CY = (col("0c5a78"), col("2ac8e0"), col("d4fcff")); SK, SKL, SKH = V3("33464a", "18262a", "64858a"); BE, BED = col("8a9a88"), col("48564c"); MO = col("3a6a4a"); SB, SBL, SBH = V3("16202e", "080c14", "3e6a9a")
    def hexm(size=3.0, seed=0, glow=.85):
        def f(F):
            a, b = (F.x, F.z) if not F.side else ((F.x if F.name in ("north", "south") else F.z), F.y * 1.15); q = a / size; r = b / (size * .866); r0 = np.round(r); best = np.full(F.u.shape, 9.); b2 = best.copy(); idn = np.zeros(F.u.shape)
            for dr in (-1, 0, 1):
                rr = r0 + dr; off = np.where(rr % 2 == 0, 0, .5); q0 = np.round(q - off)
                for dq in (-1, 0, 1): d = np.hypot((q - off - q0 - dq), (r - rr) * .866); mm = d < best; b2 = np.where(mm, best, np.minimum(b2, d)); idn = np.where(mm, hsh((q0 + dq).astype(int), rr.astype(int), F.i * 0 + seed), idn); best = np.where(mm, d, best)
            e = b2 - best; ring = np.abs((best * 5.2) % 1 - .5) < .14; n = fbm(F.x * .9, F.y * .9, F.z * .9, seed); c = mix(SL, S, .4 + .9 * idn * n + .25); c = mix(c, SH, np.clip((e - .3) * 1.2, 0, .5) * idn); c = np.where((ring & (e > .12))[..., None], c * .78, c); mo = noise(F.x * .4, F.y * .4, F.z * .4, seed + 7) > .74; c = np.where(mo[..., None], mix(c, MO, .5), c); g = np.clip(1 - e / .1, 0, 1); c = np.where((g > 0)[..., None], mix(CY[0], CY[1], g * 1.3), c); F.glow = glow * g; return rim(F, c, 1.12, .75)
        return f
    sk = lambda s: scale_mat(SK, SKL, SKH, 6, 5, (BE, BED), None, 0, s)
    m.add("body", None, (0, 19, 0), (0, 0, 0), (-7.4, -1.2, -8.6, 14.8, 2.4, 17.2, hexm(3.4, 1)), (-6.6, -4.4, -7.8, 13.2, 3.6, 15.6, hexm(3.2, 2)), (-5.5, -7.2, -6.2, 11, 3.2, 12.4, hexm(3.0, 3)), (-3.7, -9.2, -4.2, 7.4, 2.4, 8.4, hexm(2.8, 4)), (-6, 1, -7.4, 12, 1.2, 14.8, plates(BE, BED, 2)))
    for i in range(9):      # 테두리 갑
        for s in (-1, 1): m.add("rimspk%d_%s" % (i, "r" if s < 0 else "l"), "body", (s * 7.2, .1, -7.6 + 1.9 * i), (0, s * (.5 - .12 * i), s * -.25), (0 if s > 0 else -1.8, -.8, -.9, 1.8, 1.6, 1.9, metal(S, SH, SL, None, i)), (1.6 if s > 0 else -2.6, -.45, -.5, 1, .9, 1.1, metal(SH, SH * 1.2, S, None, i)))
    for i, (x, z, h, y) in enumerate(((0, -2.6, 2.6, -9), (0, .2, 3.2, -9), (0, 3, 2.4, -9), (-3.6, -3.6, 2, -7), (3.6, -3.6, 2, -7), (-3.8, 2.6, 2.2, -7), (3.8, 2.6, 2.2, -7), (0, -6, 1.8, -6.6), (0, 6.4, 1.8, -6.6))): m.add("spine%d" % i, "body", (x, y, z), (-.2 - .03 * z, .4 * x, x * .1), (-1.1, -h * .5, -1.1, 2.2, h * .6 + .4, 2.2, hexm(2, 20 + i, 0)), (-.7, -h, -.7, 1.4, h * .6, 1.4, ice(CY, i)))
    for i, (x, z) in enumerate(((-5, -6), (5, -3), (-5.4, 3), (4.6, 6.4))): m.add("weed%d" % i, "body", (x, -4, z), (0, i * .7, 0), (-1.4, 0, 0, 2.8, 4.6, 0, fringe(MO, MO * .5, col("7ab87a"), i)), (0, 0, -1.2, 0, 4, 2.4, fringe(MO, MO * .5, col("7ab87a"), i + 4)))
    m.add("neck", "body", (0, -2, -7.5), (.1, 0, 0), (-2.4, -2.4, -5.4, 4.8, 4.8, 6.6, sk(5)), (-1.7, -2.9, -5, 3.4, .8, 6, scale_mat(S, SL, SH, 5, 4, None, None, 0, 6)))
    m.add("head", "neck", (0, 0, -5), (-.1, 0, 0), (-2.9, -2.9, -4.4, 5.8, 4.5, 5, sk(7)), (-2.1, -1.6, -7, 4.2, 2.8, 3, sk(8)), (-1.4, -1.9, -7.4, 2.8, 2, 1.2, beak(SKL)), (-.7, -.2, -7.6, 1.4, 2, .9, beak(SKL)), (-2.3, -3.5, -4, 4.6, .9, 4.4, hexm(1.8, 9, .6)), (-1.8, 1, -6.6, 3.6, .3, 5, solid(col("7a3440"))))
    m.add("jaw", "head", (0, 1.5, -.5), (0, 0, 0), (-2.2, 0, -5.8, 4.4, 1.2, 6, sk(10)), (-1.6, -.2, -5.4, 3.2, .3, 5, solid(col("b05868")))); m.add("beard0", "jaw", (0, 1.1, -4.6), (.2, 0, 0), (-1.5, 0, 0, 3, 3.6, 0, firehair(CY[0] * .8, CY[1], CY[2], 3, False, .3)), (0, 0, -.6, 0, 3, 2.2, sideflame(CY[0] * .8, CY[1], CY[2], 4, .3)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("eye_" + n, "head", (s * 2.5, -1.5, -4), (0, s * -.6, s * -.15), (-.85, -.5, -.3, 1.7, 1, .7, eyem(CY[1], CY[2], col("04141c")))); m.add("brow_" + n, "head", (s * 2.5, -2.3, -4), (.1, s * -.5, s * -.35), (-1.2, -.4, -.4, 2.4, .8, 1.4, hexm(1.4, 11, 0)))
        m.add("horn_" + n, "head", (s * 1.9, -3, -.6), (.5, s * .35, 0), (-.6, -.6, 0, 1.2, 1.2, 3, horn_z(S, SL, SH, 1, 0, .5))); m.add("horn1_" + n, "horn_" + n, (0, 0, 2.8), (.4, 0, 0), (-.4, -.4, 0, .8, .8, 2.8, horn_z(SH, S, CY[2], 2, .4, 1))); m.add("tusk_" + n, "jaw", (s * 2, .2, -4.4), (-.2, 0, s * .25), (-.35, -2, -.35, .7, 2.2, .7, IV))
        m.add("cheek_" + n, "head", (s * 2.8, .2, -1), (0, s * -.5, s * .2), (*((0, -1.6, 0, 2.6, 3.2, 0) if s > 0 else (-2.6, -1.6, 0, 2.6, 3.2, 0)), finw(CY, s)))
    def leg(mm, i, a, l, f, sd, L):
        mm.box(a, -2.2, -1.6, -2.4, 4.4, 4.6, 4.8, sk(12 + i)); mm.box(l, -1.8, -.8, -2, 3.6, 3.6, 4, sk(16 + i)); mm.box(f, -2.3, -.3, -2.8, 4.6, 1.5, 5, sk(20 + i)); mm.box(a, sd * 2.2 - (.6 if sd > 0 else 0), -1.4, -2, .6, 3.6, 4, hexm(1.8, 24, .5))
        for k in range(4): mm.add("c_%d_%d" % (i, k), f, ((k - 1.5) * 1.15, .6, -2.6), (.25, 0, 0), (-.4, -.4, -1.4, .8, 1, 1.6, horn_z(SL, SL * .6, SH, k)))
    add_legs(m, TORT, leg)
    chain(m, "tail", "body", (0, -.6, 8.2), 3, 1.6, (-.25, 0, 0), (.1, 0, 0), lambda i: [(-1 + .25 * i, -1 + .25 * i, -.2, 2 - .5 * i, 2 - .5 * i, 2, sk(30 + i))])
    ss = scale_mat(SB, SBL, SBH, 5, 4, (col("9ab0c0"), col("4a5a6a")), CY[1], .07, 40); L = 2.5
    for i in range(24): w = (1.5 + .055 * i) if i < 14 else 2.3 - .035 * (i - 14); m.part("snake%d" % i, None, (0, 18, 0)); m.box("snake%d" % i, -w / 2, -w / 2, -.15, w, w, L + .35, scale_mat(SB, SBL, SBH, 5, 4, (col("9ab0c0"), col("4a5a6a")), CY[1], .07, 40 + i)); m.add("spine_s%d" % i, "snake%d" % i, (0, -w / 2, .8), (-.8, 0, 0), (-.18, -.8, -.4, .36, 1, .9, bone(CY[1], SB, CY[2], True, i)))
    m.add("shead", None, (0, 8, -25), (0, 0, 0), (-1.7, -1.3, -2.6, 3.4, 2.2, 3.4, scale_mat(SB, SBL, SBH, 5, 4, None, CY[1], .05, 70)), (-1.2, -.8, -4.8, 2.4, 1.5, 2.6, scale_mat(SB, SBL, SBH, 5, 4, None, None, 0, 71)), (-1, .6, -4.4, 2, .2, 4, solid(col("b04058"))))
    m.add("sjaw", "shead", (0, .8, -.4), (.1, 0, 0), (-1.2, 0, -4, 2.4, .7, 4.2, scale_mat(SB, SBL, SBH, 5, 4, None, None, 0, 72))); m.add("stongue", "sjaw", (0, -.1, -3), (0, 0, 0), (-.15, -.1, -2.6, .3, .2, 2.8, solid(col("ff4a6a"))))
    for s, n in ((-1, "r"), (1, "l")): m.add("seye_" + n, "shead", (s * 1.4, -.8, -2.4), (0, s * -.5, 0), (-.5, -.35, -.2, 1, .7, .4, eyem(col("ff5a3a"), col("ffe0a0"), col("180404")))); m.add("fang_s" + n, "shead", (s * .85, .6, -4.3), (0, 0, 0), (-.16, 0, -.16, .32, 1.3, .32, IV)); m.add("hood_" + n, "shead", (s * 1.5, -.2, .2), (0, s * -.35, 0), (*((0, -1.7, 0, 1.9, 3.4, 0) if s > 0 else (-1.9, -1.7, 0, 1.9, 3.4, 0)), finw(CY, s)))
    m.paint(); return m
def ice(CY, seed): return lambda F: (setattr(F, "glow", np.full(F.u.shape, .75)), rim(F, mix(CY[0], CY[2], (1 - F.v if F.side else 1) * .7 + .4 * noise(F.x * 2, F.y, F.z * 2, seed)), 1.2, .75))[1]
def beak(b): return lambda F: rim(F, b * (1.2 + .4 * noise(F.x * 2, F.y * 2, F.z, 3))[..., None], 1.2, .75)
def finw(CY, s):
    def f(F):
        if F.name not in ("north", "south"): F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        o = (F.x - F.box[0]) / F.box[3]; t = o if s > 0 else 1 - o; r = np.abs((F.v * 4) % 1 - .5); F.a = np.where(t > .55 + .45 * (1 - 2 * r) ** .5 if False else t > .6 + .4 * (1 - r * 2), 0, 1); F.glow = .5 * t; return mix(CY[0] * .7, CY[1], t) * np.where(r < .1, 1.4, 1)[..., None]
    return f
# ================================================================= 크라켄: 배를 감아 끄는 바다 괴물. 외투막의 흉터와 따개비, 빛나는 눈
def kraken():
    m = Model("kraken", "Kraken", 256, 256); R, RL, RH = V3("7a1c30", "3a0a1a", "c85a5a"); PU = col("4a1a4a"); SU, SUL = col("e8b8a0"), col("a86a60"); GL = (col("3a7ad8"), col("7ae8ff"), col("ffffff"))
    def skin(s, suck=False, dens=.35):
        def f(F):
            n = fbm(F.x * .35, F.y * .35, F.z * .35, s); c = mix(RL, R, n * 1.7); c = mix(c, PU, np.clip(fbm(F.x * .2 + 5, F.y * .2, F.z * .2, s + 3) * 2.6 - 1.1, 0, .7)); cid, e = voronoi(F.x / 1.6, F.y / 1.6, F.z / 1.6, s); c = np.where(((cid > 1 - dens) & (e > .32))[..., None], RH, c); c = c * (.9 + .2 * hsh(F.i, F.j, F.i * 0 + s))[..., None]; q = (cid > .965) & (e > .3); F.glow = np.where(q, .9, 0); c = np.where(q[..., None], GL[1], c); return rim(F, c, 1.08, .8)
        return f
    def sucker(F):      # 안쪽 면의 빨판 두 줄
        c = mix(SUL, SU, fbm(F.x, F.y, F.z, 3) * 1.4); w = F.box[3]; cx = np.abs(np.abs(F.x) - w * .24); cy = (F.y * .62) % 1 - .5; d = np.hypot(cx / (w * .19), cy * 1.9); c = np.where((d < 1)[..., None], SUL * .7, c); c = np.where((d < .72)[..., None], SU * 1.12, c); c = np.where((d < .34)[..., None], RL, c); return c
    m.add("mantle", None, (0, 16, 2), (-.35, 0, 0), (-8, -8, -8, 16, 9, 16, skin(1)), (-9, -17, -8.6, 18, 10, 17.2, skin(2)), (-7.6, -23.4, -7, 15.2, 7, 14, skin(3)), (-5, -28.4, -4.6, 10, 5.6, 9.2, skin(4)), (-2.6, -32, -2.4, 5.2, 4, 4.8, skin(5)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("eye_" + n, "mantle", (s * 6.6, -3.6, -7), (0, s * -.55, 0), (-3, -2.8, -1.6, 6, 5.6, 3, skin(8, dens=.1)), (-2.2, -2, -2.1, 4.4, 4, 1, eyem(col("ffb82a"), col("fff2a8"), col("140408")))); m.add("brow_" + n, "mantle", (s * 6.4, -6.6, -7.6), (.15, s * -.5, s * -.3), (-3.6, -1.1, -2, 7.2, 2.2, 3.6, skin(9)))
        fx = lambda w: 0 if s > 0 else -w
        m.add("fin_" + n, "mantle", (s * 6.4, -21, 1), (0, s * -.25, s * .2), (fx(10), -7, 0, 10, 13, 0, finb(R, RL, GL, s))); m.add("horn_" + n, "mantle", (s * 6.6, -16, -6.6), (-.4, 0, s * .8), (-1.3, -4, -1.3, 2.6, 4.4, 2.6, bone(RH, R, SU, True, 3, 1.2)))
    for i, (x, y, z) in enumerate(((-9, -12, -2), (9, -14, 2), (-5, -20, -7.2), (6, -10, 8.4), (-8.4, -9, 5), (3, -22, -7.2))): m.add("barn%d" % i, "mantle", (x, y, z), (.3 * i, i, .4), (-1.2, -1.2, -1.2, 2.4, 2.4, 2.4, barn(i)), (-.7, -1.9, -.7, 1.4, 1, 1.4, barn(i + 5)))
    for i in range(3): m.add("scar%d" % i, "mantle", (-4 + 2.2 * i, -14, -8.75), (0, 0, .35), (-.35, -4.6, -.1, .7, 9.2, .3, solid(col("d89a90"), .1)))
    m.add("jaw", None, (0, 16, -1), (0, 0, 0), (-3.4, -.6, -3.4, 6.8, 3, 6.8, solid(SUL, .2, 3)), (-2.2, 1.6, -2.6, 4.4, 3, 5, beak(col("1c1416"))), (-1.2, 3.6, -2, 2.4, 2.4, 2.6, beak(col("1c1416")))); m.add("jaw2", "jaw", (0, 1.4, 2), (.3, 0, 0), (-1.8, 0, -3, 3.6, 3.4, 3, beak(col("2c2022"))))
    for a in range(8):
        an = a * math.pi / 4; x, z = math.sin(an) * 6, -math.cos(an) * 6; pr = None
        for j in range(8):
            w = 4.4 - .46 * j; l = 4.4; m.part("arm%d_%d" % (a, j), pr, (x, 18, z) if j == 0 else (0, l, 0), (0, -an, 0) if j == 0 else (0, 0, 0)); m.box("arm%d_%d" % (a, j), -w / 2, -.3, -w / 2, w, l + .7, w, skin(20 + j), key="ar%d" % j); m.box("arm%d_%d" % (a, j), -w * .46, -.1, w / 2 - .3, w * .92, l + .4, .7, sucker, key="as%d" % j)
            if j == 7: m.box("arm%d_%d" % (a, j), -.45, 4.4, -.45, .9, 2.6, .9, skin(29), key="at")
            pr = "arm%d_%d" % (a, j)
    m.paint(); return m
def finb(R, RL, GL, s):
    def f(F):
        if F.name not in ("north", "south"): F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        o = (F.x - F.box[0]) / F.box[3]; t = o if s > 0 else 1 - o; v = np.abs(F.v - .45) * 2; F.a = np.where(t > np.sqrt(np.clip(1 - v * v, 0, 1)) * (.9 + .1 * np.sin(F.v * 26)), 0, 1); r = np.abs((F.v * 7 + t) % 1 - .5) < .08; F.glow = np.where(r, .5 * t, 0); return np.where(r[..., None], mix(R, GL[1], t), mix(RL, R, t * 1.3))
    return f
def barn(i): return lambda F: rim(F, mix(col("8a8a7a"), col("d8d4c0"), noise(F.x * 3, F.y, F.z * 3, i)) * (np.where((F.name == "top") & (np.hypot(F.u - .5, F.v - .5) < .3), .3, 1))[..., None], 1.1, .75)
# ================================================================= 아스피도켈론: 섬인 줄 알고 배를 대는 거대한 거북. 이끼·산호·따개비 덮인 얼굴
def aspido():
    m = Model("aspidochelone", "Aspidochelone", 512, 256); G, GL_, GH = V3("5a6a3a", "2a341e", "9aa860"); BE, BED = col("c8b888"), col("7a6a44"); ST, STL, STH = V3("6a6a5e", "34362e", "a4a490"); CO = V3("d86a5a", "8a2a30", "ffb8a0"); MO = V3("4a7a2a", "24400e", "9ac85a"); EY = (col("ff9a2a"), col("fff0a0"))
    def hide(s, belly=False, big=5):
        def f(F):
            cid, e = voronoi(F.x / big + 20, F.y / big + 20, F.z / big + 20, s); n = fbm(F.x * .4, F.y * .4, F.z * .4, s + 2); c = mix(GL_, G, .3 + 1.1 * n); c = mix(c, GH, np.clip((e - .15) * 1.1, 0, .55) * cid); c = c * (.62 + np.clip(e * 3.2, 0, .45))[..., None]; mo = noise(F.x * .16, F.y * .16, F.z * .16, s + 8) > (.5 if F.name == "top" else .72); c = np.where(mo[..., None], mix(c, MO[0] * (.7 + .6 * hsh(F.i, F.j, F.i * 0))[..., None], .75), c)
            if belly and F.name == "bottom": c = plates(BE, BED, 2.4, "z")(F)
            return rim(F, c, 1.06, .84)
        return f
    stone = lambda s: rock(ST, STH, None, s, 4)
    m.add("neck", None, (0, 14, -22), (0, 0, 0), (-7, -5.4, -7.4, 14, 11, 12, hide(1, True)), (-5, -6.4, -7, 10, 1.4, 11, stone(2)))
    m.add("head", None, (0, 14, -28), (0, 0, 0), (-8.4, -6.6, -10, 16.8, 10.4, 11, hide(3, True)), (-6.6, -5, -15.6, 13.2, 8.4, 6.4, hide(4)), (-4.6, -3.4, -17.8, 9.2, 5.4, 3, beak(col("4a4434"))), (-2.2, 1, -18.4, 4.4, 3.4, 2, beak(col("4a4434"))), (-7.4, -8, -8.6, 14.8, 1.8, 9, stone(5)), (-3.6, -6.2, -14.6, 7.2, 1.6, 7, stone(6)), (-6, 3.4, -15, 12, .6, 13, solid(col("7a3a3a"), .15)))
    m.add("jaw", "head", (0, 4, -1), (0, 0, 0), (-7, 0, -13.6, 14, 3.4, 14.4, hide(7, True)), (-5.4, -.5, -13, 10.8, .8, 12, solid(col("b8606a"), .15)), (-3.4, -1, -15.4, 6.8, 3.4, 3, beak(col("5a523e"))))
    for i in range(5): m.add("moss%d" % i, "jaw", (-5 + 2.5 * i, 3, -11 + 1.5 * (i % 2)), (0, .3 * i, 0), (-2, 0, 0, 4, 5 + (i % 3), 0, fringe(*MO, i)), (0, 0, -1.6, 0, 5, 3.2, fringe(*MO, i + 7)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("eye_" + n, "head", (s * 7.2, -2.4, -10), (0, s * -.6, 0), (-2.4, -1.7, -.9, 4.8, 3.4, 1.8, hide(9, big=2)), (-1.8, -1.15, -1.2, 3.6, 2.3, .8, eyem(EY[0], EY[1], col("180a04")))); m.add("brow_" + n, "head", (s * 6.8, -5, -10.4), (.1, s * -.5, s * -.3), (-3.4, -1.1, -1.4, 6.8, 2.2, 3.4, stone(10)))
        for k in range(3): m.add("coral%d_%s" % (k, n), "head", (s * (3 + 2 * k), -7.6, -6 + 2.6 * k), (-.2 * k, k, s * (.15 + .15 * k)), (-.7, -4 + .6 * k, -.7, 1.4, 4.4 - .6 * k, 1.4, solid(CO[k % 2 * 2], .2, k)), (-.45, -6 + .8 * k, -.45, .9, 2.4, .9, solid(CO[2], .15)), (-2, -3, -.4, 1.6, .9, .9, solid(CO[0], .2)), (-2, -4.6, -.4, .8, 1.8, .8, solid(CO[2], .15)), (.6, -2.2, -.4, 1.6, .9, .9, solid(CO[0], .2)), (1.4, -3.8, -.4, .8, 1.8, .8, solid(CO[2], .15)))
        m.add("nose_" + n, "head", (s * 2, -3.6, -17.6), (0, 0, 0), (-.8, -.7, -.6, 1.6, 1.4, 1.2, solid(col("1c1810"), 0)))
        fx = lambda x, w: x if s > 0 else -x - w
        m.add("front_" + n, None, (s * 24, 18, -16), (0, 0, 0), (fx(-1, 12), -2.8, -6.6, 12, 5.6, 13.2, hide(12, True)), (fx(9, 8), -2, -5.6, 8, 4, 12.4, hide(13, True))); m.add("fronta_" + n, "front_" + n, (s * 16, 0, .6), (0, s * -.12, 0), (fx(-1, 9), -1.5, -5, 9, 3, 11, hide(14, True)), (fx(6, 7), -1, -3.6, 7, 2, 8.4, hide(15, True))); m.add("frontb_" + n, "fronta_" + n, (s * 12, 0, 1), (0, s * -.2, 0), (fx(-.6, 7), -.7, -2.8, 7, 1.4, 6.4, hide(16, True)), (fx(5, 4), -.45, -1.2, 4, .9, 3.6, hide(17, True)))
        for k in range(4): m.add("c_f%d%s" % (k, n), ("front_", "fronta_")[k // 2] + n, (s * (6 + 5 * (k % 2)), 0, -5.6 + (k // 2)), (0, s * -.2, 0), (-1, -.8, -3, 2, 1.8, 3.6, horn_z(BE, BED, col("4a4030"), k)))
        for k in range(3): m.add("barn%d_%s" % (k, n), "front_" + n, (s * (4 + 4 * k), -2.8 + .4 * k, -1 + 2 * k), (0, k, s * .2), (-1.2, -1.4, -1.2, 2.4, 1.8, 2.4, barn(k)))
        m.add("back_" + n, None, (s * 22, 19, 20), (0, 0, 0), (fx(-1, 10), -2.2, -5, 10, 4.4, 10.4, hide(20, True))); m.add("backa_" + n, "back_" + n, (s * 8.4, 0, .4), (0, s * -.2, 0), (fx(-.6, 6.6), -1.4, -3.8, 6.6, 2.8, 8, hide(21, True)), (fx(5, 5), -.8, -2.4, 5, 1.6, 5.4, hide(22, True)))
    chain(m, "tail", None, (0, 19, 28), 4, 4.6, (0, 0, 0), (0, 0, 0), lambda i: [(-3.2 + .7 * i, -2.4 + .5 * i, -.3, 6.4 - 1.4 * i, 4.8 - i, 5.2, hide(24 + i, True))])
    m.paint(); return m
# ================================================================= 파프니르: 황금을 품고 누운 용. 독 품은 검붉은 비늘, 금화가 박힌 배, 왼뿔의 저주받은 반지
FAF = Rig((0, 11.4, 2), dict(x=7, y=12.6, z=-7, l1=5, l2=4.6, ha=1.9, rz=-1), dict(x=7.4, y=11.6, z=8.4, l1=5.6, l2=5.2, ha=2.2, rz=1.4))
def fafnir():
    m = Model("fafnir", "Fafnir", 256, 256); S, SL, SH = V3("4a1a20", "1c080e", "8a3a38"); BE, BED = col("c89a4a"), col("6a4418"); VE = (col("3a7a10"), col("9aee3a"), col("f0ffb0")); GO = goldm(3); HN = V3("3a2c2c", "181012", "c8a868")
    def sc(s, b=True, gold=.05):
        q = scale_mat(S, SL, SH, 7, 5, (BE, BED) if b else None, GOLDH, gold, s)
        def f(F):
            c = q(F)
            if b and F.side: low = (F.y - F.box[1]) / F.box[4] > .8; c = np.where(low[..., None], plates(BE, BED, 1.5)(F), c)
            cid, e = voronoi(F.x / 4 + 30, F.y / 4 + 30, F.z / 4 + 30, s); on = noise(F.x * .2, F.y * .2, F.z * .2 + 4, s) < .3; g = np.where(on & (F.name != "bottom"), 1 - e / .09, 0); c = np.where((g > .1)[..., None], mix(VE[0], VE[1], g), c); F.glow = np.where(g > .1, .3 + .5 * np.clip(g, 0, 1), F.glow); return c
        return f
    spk = lambda p, n, x, y, z, l, w=1.6, lean=-.6: m.add(n, p, (x, y, z), (lean, 0, 0), (-w / 2, -l * .6, -w * .7, w, l * .6 + .5, w * 1.4, metal(GOLD, GOLDH, GOLDL, None, 5)), (-w * .3, -l, -w * .4, w * .6, l * .5, w * .8, metal(GOLDH, col("ffffff"), GOLD, None, 6)))
    m.add("body", None, (0, 11.4, 2), (0, 0, 0), (-7.6, -6, -13.4, 15.2, 12.4, 12, sc(1)), (-7, -5.6, -2, 14, 11.6, 8, sc(2)), (-7.8, -6, 5.4, 15.6, 12, 8.4, sc(3)), (-5, -7.2, -12.6, 10, 1.6, 25, sc(4, False)))
    for i in range(8): spk("body", "spine%d" % i, 0, -6.8, -11.6 + 3.3 * i, 5.4 - .3 * abs(i - 3)); [spk("body", "spineb%d_%d" % (i, k), k * 4.6, -5.4, -10.6 + 3.3 * i, 2.6, 1.1) for k in (-1, 1)]
    m.add("neck", "body", (0, -1, -12), (-.42, 0, 0), (-5.6, -5, -6.8, 11.2, 10.4, 8.4, sc(6))); m.add("neckb", "neck", (0, 0, -6), (-.2, 0, 0), (-4.8, -4.3, -6.6, 9.6, 9, 7.6, sc(7))); m.add("neckc", "neckb", (0, 0, -5.6), (.2, 0, 0), (-4.2, -3.8, -5, 8.4, 8, 6, sc(8)))
    for i, p in enumerate(("neck", "neckb", "neckc")): spk(p, "spinen%d" % i, 0, -4.6 + .5 * i, -3, 4 - .4 * i, 1.4)
    m.add("torc", "neck", (0, .2, -3.4), (0, 0, 0), (-6, -5.4, -1, 12, 11.2, 2, goldm(8, GOLDH)), (-1.6, 4.6, -1.8, 3.2, 3.2, 1.6, lambda F: (setattr(F, "glow", np.full(F.u.shape, .7)), mix(col("ff5a4a"), col("6a0a14"), np.hypot(F.u - .5, F.v - .5) * 1.8))[1]))
    m.add("head", "neckc", (0, -.2, -4.4), (.42, 0, 0), (-5, -4.6, -6.4, 10, 8.2, 7.4, sc(9, False)), (-3.9, -2.6, -14.6, 7.8, 4.8, 8.6, sc(10, False)), (-2.4, -3.6, -13.6, 4.8, 1.4, 8, scale_mat(SH * .8, S, SH * 1.2, 6, 4, None, None, 0, 11)), (-3.2, -3.2, -16, 6.4, 2.6, 2.4, solid(S * 1.4, .1, 3)), (-3.4, 1.9, -14, 6.8, .6, 8.4, solid(col("7a2a2a"))))
    m.add("jaw", "head", (0, 2.5, -5.4), (.06, 0, 0), (-3.4, 0, -8.8, 6.8, 2.2, 9.6, sc(12, False)), (-2.7, -.35, -8.2, 5.4, .6, 8.6, solid(mix(VE[0], VE[1], .3), .2, 4, .25)), (-4.4, -.8, -1.4, 8.8, 3, 3.4, sc(13, False)))
    for s, n in ((-1, "r"), (1, "l")):
        hz = lambda a, b, k: horn_z(HN[0], HN[1], HN[2], k, a, b)
        m.add("horn_" + n, "head", (s * 3.6, -4, -.4), (.35, s * .35, 0), (-1.5, -1.5, 0, 3, 3, 5.4, hz(0, .35, 1))); m.add("horn1_" + n, "horn_" + n, (0, 0, 5), (.4, s * -.1, 0), (-1.1, -1.1, 0, 2.2, 2.2, 5.4, hz(.35, .7, 2))); m.add("horn2_" + n, "horn1_" + n, (0, 0, 5), (.45, s * -.2, 0), (-.7, -.7, 0, 1.4, 1.4, 5, hz(.7, 1, 3)))
        m.add("hornb_" + n, "head", (s * 4.8, -1, -.4), (.1, s * .75, 0), (-.9, -.9, 0, 1.8, 1.8, 4.6, hz(.1, 1, 4))); m.add("hornc_" + n, "jaw", (s * 4.2, 1, 1), (-.2, s * .7, 0), (-.7, -.7, 0, 1.4, 1.4, 3.8, hz(.1, 1, 5)))
        m.add("eye_" + n, "head", (s * 4.4, -2.4, -6), (0, s * -.6, s * -.2), (-1.6, -.85, -.5, 3.2, 1.7, 1.1, eyem(GOLDH, col("ffffff"), col("1a0604")))); m.add("brow_" + n, "head", (s * 4, -3.9, -6), (.12, s * -.45, s * -.4), (-2.3, -.8, -1, 4.6, 1.6, 4, sc(14, False, 0))); m.add("nose_" + n, "head", (s * 1.7, -2.8, -16), (0, 0, 0), (-.9, -.7, -.4, 1.8, 1.4, .8, solid(SL, 0)))
        for k, (z, l, w) in enumerate(((-15, 3.2, 1.1), (-12.6, 1.5, .8), (-10.6, 1.9, .8), (-8.6, 1.2, .8))): m.add("fang%d_%s" % (k, n), "head", (s * 3.2, 2, z), (0, 0, 0), (-w / 2, 0, -w / 2, w, l, w, IV))
        for k, (z, l) in enumerate(((-8, 2.4), (-6, 1.2), (-4, 1.4))): m.add("lfang%d_%s" % (k, n), "jaw", (s * 2.8, .2, z), (0, 0, 0), (-.4, -l, -.4, .8, l, .8, bone(col("f4ead2"), col("b8a888"), None, True)))
    m.add("ring", "horn1_l", (0, 0, 2.4), (0, 0, 0), (-1.9, -1.9, -.6, 3.8, 3.8, 1.2, lambda F: (setattr(F, "glow", np.full(F.u.shape, .6)), goldm(9, GOLDH)(F))[1]))
    def leg(mm, i, a, l, f, sd, L):
        w = 5 if i < 2 else 5.8; mm.box(a, -w / 2, -2.6, -3.4 if i < 2 else -4.2, w, L["l1"] + 3.4, 6.4 if i < 2 else 8.2, sc(20 + i, False)); mm.box(l, -2, -1, -2.2, 4, L["l2"] + 1.4, 4.4, sc(24 + i, False)); h = L["ha"]; mm.box(f, -3.1, h - 2.2, -4, 6.2, 2.2, 7, sc(28 + i, False)); mm.add("spk_%d" % i, l, (0, .4, 2), (-1.9, 0, 0), (-.6, -2.6, -.6, 1.2, 3, 1.2, metal(GOLD, GOLDH, GOLDL, None, 7)))
        for k in range(4): mm.add("c_%d_%d" % (i, k), f, ((k - 1.5) * 1.6, h - 1.1, -3.8), (.3, (1.5 - k) * .12, 0), (-.6, -.6, -2.8, 1.2, 1.6, 3, horn_z(HN[0], HN[1], HN[2], k)))
    add_legs(m, FAF, leg)
    chain(m, "tail", "body", (0, .4, 13), 9, 6.4, (-.1, 0, 0), (.02, 0, 0), lambda i: [(-6 * .84 ** i, -5 * .83 ** i, -.3, 12 * .84 ** i, 10.2 * .83 ** i, 7.2, sc(40 + i))] + ([(-1.6, -1.6, 5.8, 3.2, 3.2, 4, metal(GOLD, GOLDH, GOLDL, None, 8)), (-.8, -.8, 9.4, 1.6, 1.6, 4, metal(GOLDH, col("ffffff"), GOLD, None, 9))] if i == 8 else []))
    for i in range(8): spk("tail%d" % i, "spinet%d" % i, 0, -4.8 * .83 ** i, 3, 4 - .32 * i, 1.4 - .08 * i)
    m.paint(); return m
def arms(m, base, seg, curl=.0):
    P = {}
    for a in range(8):
        for j in range(8): P["arm%d_%d" % (a, j)] = {"rot": (base if j == 0 else seg + curl * j, 0, 0)}
        P["arm%d_0" % a]["scale"] = (1.5, 1.5, 1.5)
    P["mantle"] = {"scale": (.8, .8, .8)}; return P
if __name__ == "__main__":
    t = tortoise(); print("tortoise", t.used, t.th, sum(len(p["boxes"]) for p in t.parts.values())); P = stand(t, TORT); p = smooth(SNK, 2); (d, B), _ = place(t, "snake", p, 2.5, P); g = np.array([0, 15., -21]) - p[0 - 1]; g = g / np.linalg.norm(g); hb = np.array([0, 1., 0]); hb = hb - g * hb.dot(g); hb /= np.linalg.norm(hb); P["shead"] = {"pos": tuple(p[-1]), "abs": euler(np.cross(hb, -g), hb, -g)}
    k = kraken(); print("kraken", k.used, k.th); a = aspido(); print("aspido", a.used, a.th); f = fafnir(); print("fafnir", f.used, f.th)
    F = stand(f, FAF, extra={"jaw": {"rot": (.3, 0, 0)}}); [F.__setitem__("tail%d" % i, {"rot": (0, .12 * math.sin(i * .8), 0)}) for i in range(9)]
    ims = [render(t, P, 40, 14, 18, (900, 600), (0, 13, -4)), render(t, P, 16, 4, 26, (700, 600), (0, 13, -12)), render(k, arms(k, .9, .16), 25, 6, 9, (700, 700), (0, 12, 0)), render(k, arms(k, -2.4, -.22), 25, 6, 9, (900, 700), (0, 0, 0)), render(a, {"jaw": {"rot": (.35, 0, 0)}, "front_r": {"rot": (0, 0, .25)}, "front_l": {"rot": (0, 0, -.25)}}, 30, 20, 9, (900, 600), (0, 16, -12)), render(f, F, 50, 12, 11, (1000, 600), (0, 8, 10)), render(f, F, 28, 4, 22, (700, 600), (0, 4, -18))]
    o = Image.new("RGB", (2600, 1300)); o.paste(ims[0], (0, 0)); o.paste(ims[1], (900, 0)); o.paste(ims[4], (1600, 0)); o.paste(ims[2], (0, 600)); o.paste(ims[3], (700, 600)); o.paste(ims[5].resize((600, 360)), (1600, 600)); o.paste(ims[6].resize((440, 377)), (2160, 940)); o.save("/tmp/m/w.png"); sheet(ims[5:], "/tmp/m/w2.png")
