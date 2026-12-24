"""긴 몸 보스: 청룡·신룡, 이무기. 몸 마디는 seg0…, Java 쪽 짝은 client/geo/Serpent (점을 이어 배가 뒤집히지 않게 돌린다)."""
from rig import *
from beasts import V3, IV, goldm, jadem, GOLD, GOLDH, GOLDL
from beasts2 import sideflame, firehair, sidefire, hornm
def euler(X, Y, Z): return (math.atan2(Y[2], Z[2]), math.asin(max(-1, min(1, -X[2]))), math.atan2(X[1], X[0]))
def smooth(p, sub):
    p = [np.array(q, float) for q in p]; o = []; n = len(p)
    for i in range(n - 1):
        a, b, c, d = p[max(0, i - 1)], p[i], p[i + 1], p[min(n - 1, i + 2)]
        for k in range(sub): t = k / sub; o.append(.5 * ((2 * b) + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t ** 3))
    return o + [p[-1]]
def place(m, prefix, pts, seg, P):
    B = np.array([0, 1., 0]); n = len(pts) - 1; dirs = []
    for i in range(n - 1, -1, -1):
        d = pts[i + 1] - pts[i]; L = np.linalg.norm(d); d = d / L; B = B - d * np.dot(B, d); B = B / np.linalg.norm(B); X = np.cross(B, d); P["%s%d" % (prefix, i)] = {"pos": tuple(pts[i]), "abs": euler(X, B, d), "scale": (1, 1, L / seg)}; dirs.append((d, B))
    return dirs[-1], dirs[0]
def headto(d, B): f = -d; return euler(np.cross(B, -f), B, -f)      # 머리 상자는 -z 로 뻗는다
PALD = {"azure_dragon": (V3("1c4fa8", "0c2458", "6fb8ff"), V3("eaf2fa", "a8bcd4", "ffffff"), V3("2ad0c8", "a8fff0", "ffffff"), col("9ae8ff")),
        "divine_dragon": (V3("d89a28", "8a5410", "fff0a8"), V3("fff8e4", "d8bc88", "ffffff"), V3("ffd850", "fff4b8", "ffffff"), col("fff4b0"))}
def dragon(name="azure_dragon"):
    m = Model(name, "AzureDragon", 256, 256); (S, SL, SH), (BE, BED, BEH), (F0, F1, F2), G = PALD[name]; N, L = 18, 6.0
    sc = lambda s, b=True: glowline(scale_mat(S, SL, SH, 7, 6, (BE, BED) if b else None, G, .035, s), G, .5 if b else -1); W_ = lambda i: 9.4 - .5 * abs(i - 5) * (.5 if i < 5 else 1) if i < 11 else 9.4 - .5 * 6 - .72 * (i - 10)
    for i in range(N):
        w = max(1.8, W_(i)); m.part("seg%d" % i, None, (0, 18, -54 + 6 * i)); m.box("seg%d" % i, -w / 2, -w * .5, -.3, w, w * .92, L + .8, sc(i)); m.box("seg%d" % i, -w * .34, -w * .6, -.2, w * .68, 1.2, L + .5, scale_mat(SL * 1.3, SL * .7, S, 6, 5, None, None, 0, i + 30)); m.box("seg%d" % i, -w * .36, w * .36, -.2, w * .72, 1.2, L + .4, plates(BE, BED, 1.5))
        h = 5.2 - .16 * i; m.add("fin%d" % i, "seg%d" % i, (0, -w * .56, .6), (.0, 0, 0), (0, -h, 0, 0, h + .4, 7.6, finm(F0, F1, F2, i))); m.add("spine%d" % i, "seg%d" % i, (0, -w * .5, 1.6), (-.75, 0, 0), (-.5, -2.6 + .06 * i, -.7, 1, 2.8, 1.5, bone(BEH, BED, F1, True, i)))
    # 다리
    for i in range(4):
        sd = -1 if i % 2 == 0 else 1; sg = "seg%d" % (3 if i < 2 else 11); w = W_(3 if i < 2 else 11); m.add("leg%d" % i, sg, (sd * w * .42, w * .28, 3), (0, 0, 0), (-1.9, -1.4, -2, 3.8, 6, 4, sc(40 + i, False)), (0 if sd > 0 else 0, 1, 1.4, 0, 4, 4.4, sideflame(F0, F1, F2, 70 + i))); m.add("low%d" % i, "leg%d" % i, (0, 4.2, 0), (0, 0, 0), (-1.35, -.4, -1.4, 2.7, 5.6, 2.8, sc(44 + i, False)), (0, .6, 1, 0, 3.6, 4, sideflame(F0, F1, F2, 74 + i)))
        m.add("foot%d" % i, "low%d" % i, (0, 5, 0), (0, 0, 0), (-1.8, -.3, -1.9, 3.6, 1.6, 3.6, sc(48 + i, False)))
        for k in range(4): a = (k - 1) * .5 if k < 3 else math.pi; m.add("toe%d_%d" % (i, k), "foot%d" % i, (math.sin(-a) * 1.4, .5, -math.cos(a) * 1.5), (.25, a, 0), (-.5, -.45, -2.2, 1, 1, 2.4, sc(52 + k, False)), (-.32, -.3, -3.9, .64, .8, 2, horn_z(GOLD, GOLDL, GOLDH, k)))
    m.add("pearl", "foot0", (0, 3.1, -.6), (0, 0, 0), (-2, -2, -2, 4, 4, 4, orb(G, F1)), (-2.4, -1.2, -1.2, 4.8, 2.4, 2.4, orb(G, F1)), (-1.2, -2.4, -1.2, 2.4, 4.8, 2.4, orb(G, F1)), (-1.2, -1.2, -2.4, 2.4, 2.4, 4.8, orb(G, F1)))
    # 머리: 낙타 머리, 사슴 뿔, 토끼 눈, 소 귀 (머리 상자는 -z)
    m.add("head", None, (0, 18, -54), (0, 0, 0), (-4.4, -4.6, -9, 8.8, 8.4, 10, sc(60, False)), (-3.3, -2.4, -17.6, 6.6, 4.6, 9.4, sc(61, False)), (-2, -3.6, -16.4, 4, 1.6, 9, solid(SH * .9, .1, 2)), (-3.6, -3.6, -19, 7.2, 2.6, 3, solid(S * 1.15, .1, 3)), (-2.8, 1.9, -17, 5.6, .6, 9, solid(col("8a2434"))), (-3.8, -5.4, -7.4, 7.6, 1.2, 7.6, curls(F0, F0 * .5, F1, 2, 4)))
    m.add("jaw", "head", (0, 2.5, -8.4), (.05, 0, 0), (-2.8, 0, -8, 5.6, 2, 9, sc(62, False)), (-2.2, -.3, -7.4, 4.4, .6, 8, solid(col("e0607a"))), (-2.4, 1.6, -7.6, 4.8, 1, 6, plates(BE, BED, 1.4)))
    m.add("beard0", "jaw", (0, 1.9, -6.6), (.25, 0, 0), (-2.2, 0, 0, 4.4, 6.4, 0, firehair(F0, F1, F2, 5)), (0, 0, -1, 0, 5.4, 3.6, sideflame(F0, F1, F2, 6)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("horn_" + n, "head", (s * 2.6, -4.8, -3), (.45, s * .3, 0), (-.95, -.95, 0, 1.9, 1.9, 5, horn_z(GOLD, GOLDL, GOLDH, 1, 0, .4))); m.add("horn1_" + n, "horn_" + n, (0, 0, 4.7), (.35, s * .12, 0), (-.75, -.75, 0, 1.5, 1.5, 5, horn_z(GOLD, GOLDL, GOLDH, 2, .4, .7))); m.add("horn2_" + n, "horn1_" + n, (0, 0, 4.7), (-.45, s * -.2, 0), (-.5, -.5, 0, 1, 1, 4.4, horn_z(GOLD, GOLDL, col("ffffff"), 3, .7, 1)))
        m.add("tine_" + n, "horn_" + n, (0, 0, 3), (1.0, s * .5, 0), (-.55, -.55, 0, 1.1, 1.1, 3.6, horn_z(GOLD, GOLDL, GOLDH, 4, .3, 1))); m.add("tine1_" + n, "horn1_" + n, (0, 0, 3), (.9, s * -.5, 0), (-.45, -.45, 0, .9, .9, 3, horn_z(GOLD, GOLDL, GOLDH, 5, .5, 1)))
        m.add("ear_" + n, "head", (s * 4.2, -3, -.8), (.2, s * .9, 0), (-.4, -1.3, 0, .8, 2.6, 4.6, sc(63, False))); m.add("eye_" + n, "head", (s * 3.5, -2.9, -8.8), (0, s * -.45, s * -.2), (-1.45, -.9, -.4, 2.9, 1.8, 1, eyem(col("ffd040") if name[0] == "a" else col("5ac8ff"), col("ffffff"), col("1a0a08")))); m.add("brow_" + n, "head", (s * 3.4, -4.2, -8.8), (.1, s * -.4, s * -.36), (-2.1, -.6, -.7, 4.2, 1.3, 2, curls(F0, F0 * .5, F1, 1.7, 12)))
        m.add("nose_" + n, "head", (s * 1.8, -3, -18.9), (0, 0, 0), (-1.2, -1, -.6, 2.4, 2, 1.2, solid(S * 1.25, .1, 4)))
        for k, (z, l) in enumerate(((-16.4, 2.6), (-14, 1.2), (-12, 1.5), (-10, 1))): m.add("fang%d_%s" % (k, n), "head", (s * 2.7, 2, z), (0, 0, 0), (-.4, 0, -.4, .8, l, .8, IV))
        for k, (z, l) in enumerate(((-7.2, 1.9), (-5, .9), (-3, 1))): m.add("lfang%d_%s" % (k, n), "jaw", (s * 2.3, .2, z), (0, 0, 0), (-.35, -l, -.35, .7, l, .7, IV))
        pr = "head"
        for k in range(4): m.part("wisk%s%d" % (n, k), pr, (s * 3, -1, -17.4) if k == 0 else (0, 0, 4.6), (.1, s * .6, 0) if k == 0 else (0, s * -.12, 0)); t = .42 - .08 * k; m.box("wisk%s%d" % (n, k), -t, -t, 0, 2 * t, 2 * t, 4.8, solid(F1, .05, 0, .5)); pr = "wisk%s%d" % (n, k)
        m.add("cheek_" + n, "head", (s * 4.4, -.4, -2), (0, s * -.6, s * .15), (*((0, -4, 0, 6.4, 8, 0) if s > 0 else (-6.4, -4, 0, 6.4, 8, 0)), sidefire(F0, F1, F2, 5, s))); m.add("cheekb_" + n, "head", (s * 4, 0, .6), (0, s * -.8, s * .1), (*((0, -4.4, 0, 6, 8, 0) if s > 0 else (-6, -4.4, 0, 6, 8, 0)), sidefire(F0, F1, F2, 8, s)))
    for i in range(3): m.add("mane%d" % i, "head", (0, -4.6 + .6 * i, -1 + 1.2 * i), (.5 - .16 * i, 0, 0), (-4.4 + .4 * i, 0, 0, 8.8 - .8 * i, 0, 8, flat2(F0, F1, F2, 20 + i)), (0, -2.4, 0, 0, 4.4, 9, sideflame(F0, F1, F2, 24 + i)))
    m.add("tuft", None, (0, 18, 54), (0, 0, 0), (-.8, -.8, -.4, 1.6, 1.6, 4, sc(66, False)), (-5, 0, 1, 10, 0, 12, flat2(F0, F1, F2, 30)), (0, -4.4, 1, 0, 8.8, 12, sideflame(F0, F1, F2, 31)))
    m.paint()
    if name[0] == "a":       # 폭풍 때: 온몸에 번개가 흐른다
        m.storm = m.glow.copy(); yy, xx = np.mgrid[0:m.tex.shape[0], 0:m.tex.shape[1]].astype(float); z = np.abs(((xx * .8 + 13 * np.abs((yy * .045) % 2 - 1) + 5 * noise(xx / 9, yy / 9, xx * 0, 3)) % 34) - 17); on = (noise(xx / 40, yy / 40, xx * 0, 8) > .42) & (m.tex[..., 3] > 0); q = on & (z < 1.1); e = on & (z < 2.4) & ~q; m.storm[q] = (255, 255, 255, 255); m.storm[e] = (120, 200, 255, 170)
    return m
def flat2(c0, c1, c2, seed=0):
    from beasts2 import flatflame
    return flatflame(c0, c1, c2, seed)
def glowline(mat, g, h):
    def f(F):
        c = mat(F)
        if h > 0 and F.name in ("east", "west"): v = (F.y - F.box[1]) / F.box[4]; q = np.abs(v - h - .04 * np.sin(F.z * 2.1)) < .045; F.glow = np.where(q, .8, F.glow); c = np.where(q[..., None], g, c)
        return c
    return f
def finm(c0, c1, c2, seed):
    """등지느러미: 뒤로 눕는 불꽃 갈기."""
    def f(F):
        if F.name not in ("east", "west"): F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        t = 1 - F.v; z = (F.z - F.box[2]) / F.box[5]; w = (F.z * 1.3 - t * 3.2 + .5 * np.sin(F.y + seed)) % 1.9 / 1.9; l = .45 + .5 * hsh(np.floor((F.z * 1.3 - t * 3.2) / 1.9).astype(int), F.i * 0 + seed, F.i * 0); F.a = np.where((t > l * (1.1 - .8 * np.abs(w - .5) * 2 * t)) | (z < t * .3), 0, 1); c = mix(mix(c0 * .8, c1, t * 1.5), c2, t * 2 - 1); c = np.where((w < .14)[..., None], c * .7, c); F.glow = .45 * np.clip(t * 1.5, .1, 1); return c
    return f
def orb(a, b):
    def f(F): r = np.hypot(F.u - .4, F.v - .35); F.glow = np.ones_like(F.u); return mix(col("ffffff"), mix(a, b, fbm(F.x, F.y, F.z, 3)), r * 2.2)
    return f
# ================================================================= 이무기: 용이 되지 못한 천 년 묵은 뱀. 이끼 낀 검푸른 비늘, 뿔 자국 두 혹, 상처
def imugi():
    m = Model("imugi", "Imugi", 256, 256); S, SL, SH = V3("1e4038", "0a1a18", "5a9a78"); BE, BED = col("c8b070"), col("6a5428"); G = col("ffd23a"); MO = col("5a7a2a"); FR = V3("5a8a4a", "26401e", "c8d888"); N, L = 22, 5.0
    def sc(s, b=True):
        q = scale_mat(S, SL, SH, 8, 6, (BE, BED) if b else None, col("9ad0a0"), .03, s)
        def f(F):
            c = q(F); mo = noise(F.x * .35, F.y * .35 + 4, F.z * .35, s + 9) > (.66 if F.name == "top" else .78); c = np.where(mo[..., None], mix(c, MO, .55), c)
            if b and F.side: sr = np.abs((F.z * 1.1 + F.y * .5 + s * 1.7) % 9 - 4.5) < .16; on = noise(F.z * .4, F.y * .4, F.z * 0, s + 21) > .66; c = np.where((sr & on)[..., None], col("a87868"), c)
            return c
        return f
    W_ = lambda i: 7.8 + .12 * min(i, 8) if i < 13 else 8.8 - .72 * (i - 12)
    for i in range(N):
        w = max(2.2, W_(i)); m.part("seg%d" % i, None, (0, 22, 5 * i)); m.box("seg%d" % i, -w / 2, -w * .5, -.3, w, w * .94, L + .8, sc(i)); m.box("seg%d" % i, -w * .32, -w * .6, -.2, w * .64, 1.2, L + .5, scale_mat(SL * 1.4, SL * .7, S, 6, 5, None, None, 0, i + 30)); m.box("seg%d" % i, -w * .36, w * .38, -.2, w * .72, 1.2, L + .4, plates(BE, BED, 1.6))
        h = (4.4 if i < 9 else 3) - .06 * i; m.add("spine%d" % i, "seg%d" % i, (0, -w * .52, 1.6), (-.85, 0, 0), (-.55, -h, -.9, 1.1, h + .4, 1.8, bone(SH, SL, col("c8d888"), True, i, 1.2)))
        if i in (2, 5, 9, 14): m.add("weed%d" % i, "seg%d" % i, ((-1) ** i * w * .4, w * .3, 1), (0, 0, 0), (-1.8, 0, 0, 3.6, 6, 0, fringe(MO, MO * .5, col("9ab84a"), i)), (0, 0, -1.4, 0, 5, 3.6, fringe(MO, MO * .5, col("9ab84a"), i + 5)))
    m.add("head", None, (0, 22, 0), (0, 0, 0), (-4.9, -4, -9.4, 9.8, 7.8, 10, sc(60, False)), (-3.7, -2.4, -17.4, 7.4, 4.6, 8.4, sc(61, False)), (-2.2, -3.4, -16, 4.4, 1.4, 8, scale_mat(S * 1.2, SL, SH, 6, 5, None, None, 0, 62)), (-3.1, 2, -16.6, 6.2, .6, 8.4, solid(col("a04858"))), (-3.4, -4.8, -8, 6.8, 1.2, 8, scale_mat(SL * 1.5, SL * .8, S, 7, 5, None, None, 0, 63)))
    m.add("jaw", "head", (0, 2.4, -8), (.05, 0, 0), (-3.3, 0, -8.6, 6.6, 1.9, 9.6, sc(64, False)), (-2.6, -.3, -8, 5.2, .6, 8.4, solid(col("d87888"))), (-2.8, 1.5, -8, 5.6, 1, 8, plates(BE, BED, 1.4))); m.add("tongue", "jaw", (0, -.5, -7), (-.1, 0, 0), (-.5, -.15, -5, 1, .3, 5.4, solid(col("c02848"))), (-1.1, -.15, -7.4, .7, .3, 2.6, solid(col("c02848"))), (.4, -.15, -7.4, .7, .3, 2.6, solid(col("c02848"))))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("nub_" + n, "head", (s * 2.6, -4.4, -4.4), (-.4, 0, s * .3), (-1.2, -1.8, -1.2, 2.4, 2.2, 2.4, bone(col("8a7a58"), col("4a3e28"), None, True, 3)), (-.7, -2.6, -.7, 1.4, 1, 1.4, bone(col("c8b888"), col("8a7a58"), None, True, 4)))
        m.add("eye_" + n, "head", (s * 4, -2.2, -9.2), (0, s * -.5, s * -.24), (-1.5, -.85, -.4, 3, 1.7, 1, eyem(G, col("fff6b8"), col("180a04")))); m.add("brow_" + n, "head", (s * 3.9, -3.5, -9.2), (.1, s * -.45, s * -.42), (-2.2, -.7, -.8, 4.4, 1.4, 4.4, scale_mat(SL * 1.6, SL * .8, SH, 6, 4, None, None, 0, 65)))
        m.add("nose_" + n, "head", (s * 1.7, -2, -17.4), (0, 0, 0), (-.9, -.7, -.4, 1.8, 1.4, .8, solid(SL * 1.6, .1)))
        for k, (z, l, w) in enumerate(((-16.2, 4.2, 1.1), (-13.6, 1.2, .7), (-11.6, 1.5, .7), (-9.8, 1, .7))): m.add("fang%d_%s" % (k, n), "head", (s * 2.9, 2, z), (-.08, 0, 0), (-w / 2, 0, -w / 2, w, l, w, IV))
        for k, (z, l) in enumerate(((-7.8, 2), (-5.6, .9), (-3.4, 1))): m.add("lfang%d_%s" % (k, n), "jaw", (s * 2.7, .2, z), (0, 0, 0), (-.35, -l, -.35, .7, l, .7, IV))
        for k in range(4): a = (.15, .62, 1.1, 1.6)[k]; m.add("frill%d_%s" % (k, n), "head", (s * (1.6 + 3 * math.sin(a)), -4 + 3.6 * (1 - math.cos(a)), .2), (-.65 + .1 * k, 0, s * a), (-.5, -7.6 + .7 * k, -.6, 1, 8 - .7 * k, 1.2, bone(SH, S, col("e8e0a0"), True, k, 1.4)), (*((0, -6.4 + .6 * k, .1, 3.2, 6.4 - .6 * k, 0) if s > 0 else (-3.2, -6.4 + .6 * k, .1, 3.2, 6.4 - .6 * k, 0)), webm(FR)))
    m.add("tail", None, (0, 22, 110), (0, 0, 0), (-.9, -.9, -.3, 1.8, 1.8, 6, sc(68, False)), (-.5, -.5, 5.4, 1, 1, 5, horn_z(col("8a7a58"), col("4a3e28"), col("e8dcb0"), 3)), (0, -3, .6, 0, 6, 8, sideflame(FR[1], FR[0], FR[2], 7, 0)))
    m.paint(); return m
def webm(P):
    def f(F): r = np.abs((F.u * 4) % 1 - .5) < .1; F.a = np.where(F.v < .25 * np.abs(np.sin(F.u * 9)), 0, 1) if F.side else F.u * 0; c = mix(P[0], P[1], F.v); return np.where(r[..., None], P[2], c)
    return f
def curve(n, seg, base, amp=6, y=18, z0=-54): return [(amp * min(1, i / 2) * math.sin(1.2 - i * .75), y + 3 * math.sin(.9 - i * .6), z0 + seg * i) for i in range(n)]
def dpose(m, pts, seg, tail="tuft"):
    P = {}; p = smooth(pts, 2); (d, B), (dt, Bt) = place(m, "seg", p, seg, P); P["head"] = {"pos": tuple(p[0]), "abs": headto(d, B)}; P[tail] = {"pos": tuple(p[-1]), "abs": euler(np.cross(Bt, dt), Bt, dt)}; P["jaw"] = {"rot": (.35, 0, 0)}; return P
if __name__ == "__main__":
    a = dragon(); print("azure", a.used, a.th, sum(len(p["boxes"]) for p in a.parts.values())); P = dpose(a, curve(10, 12, 18), 6)
    for i in range(4): P["leg%d" % i] = {"rot": (.7, 0, (-1 if i % 2 == 0 else 1) * -.5)}; P["low%d" % i] = {"rot": (-.9, 0, 0)}; P["foot%d" % i] = {"rot": (.4, 0, 0)}
    P["leg0"] = {"rot": (-.7, 0, .4)}
    i = imugi(); print("imugi", i.used, i.th); RZ, RY = (0, 9, 15, 17, 22, 30, 40), (-11, -14, -6, 5, 15, 21, 22); ip = [(0 if k > 6 else 0, RY[k] if k < 7 else 22, RZ[k] if k < 7 else 40 + 10 * (k - 6)) for k in range(12)]; ip = [(x + (4 * math.sin(k * .7) if k > 6 else 0), y, z) for k, (x, y, z) in enumerate(ip)]; Q = dpose(i, ip, 5, "tail")
    d = dragon("divine_dragon")
    r1 = [render(a, P, 55, 14, 9, (1100, 560), (0, 14, -8)), render(a, P, 24, 6, 20, (760, 560), (0, 14, -62))]; r2 = [render(i, Q, 55, 8, 9, (1100, 560), (0, 6, 34)), render(i, Q, 20, 4, 18, (760, 560), (0, -8, -4))]; r3 = [render(d, P, 55, 14, 9, (1100, 560), (0, 14, -8)), render(d, P, 60, 6, 18, (760, 560), (0, 14, -58))]
    o = Image.new("RGB", (1860, 1680)); [o.paste(q, (x, r * 560)) for r, row in enumerate((r1, r2, r3)) for q, x in zip(row, (0, 1100))]; o.save("/tmp/m/s.png")
