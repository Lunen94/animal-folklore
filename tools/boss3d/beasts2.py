"""네발짐승 보스 2: 기린(보통·금신·서리), 라이주(족제비·늑대), 도철."""
from rig import *
from beasts import V3, IV, goldm, jadem, GOLD, GOLDH, GOLDL, JADE, JADEH
from tiger import felid_leg, sidefringe
# ================================================================= 기린: 사슴 몸, 용 머리, 소 꼬리, 말 발굽, 오색 비늘. 신들의 으뜸
QILIN = Rig((0, 11, 0), dict(x=3.5, y=11.6, z=-10.6, l1=5.6, l2=5.2, ha=2.6, rz=-.2), dict(x=3.6, y=10.4, z=10.6, l1=6.2, l2=5.4, ha=4.2, rz=1.2))
def firehair(c0, c1, c2, seed=0, up=False, glow=.45):
    """불꽃처럼 갈라지는 갈기 판."""
    def f(F):
        if not F.side: F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        t = 1 - F.v if up else F.v; w = F.i + 1.8 * np.sin(t * 7 + seed); r = np.floor(w / 5).astype(int); p = (w % 5) / 4; l = .5 + .5 * hsh(r, r * 0 + seed, r * 0); F.a = np.where(t > l * (1.12 - .75 * np.abs(p - .5) * 2 * t), 0, 1); c = mix(c0, c1, t * 1.5); c = mix(c, c2, t * 2 - 1); c = np.where(((w % 5) < 1)[..., None], c * .72, c); F.glow = np.full(F.u.shape, glow) * np.clip(t * 1.4, .2, 1); return c
    return f
PAL = {"qilin": (V3("1f8a68", "0d4a3a", "7ff0c0"), V3("d8451c", "ff8a24", "ffe07a"), V3("e8d6a0", "a88848", "fff6d8"), col("ffd860")),
       "qilin_golden": (V3("d89a24", "8a5410", "fff0a0"), V3("ffb020", "ffd850", "fffbd8"), V3("fff0c0", "c89a48", "ffffff"), col("ffffff")),
       "qilin_frost": (V3("1f8a68", "0d4a3a", "7ff0c0"), V3("7ab8f0", "c4ecff", "ffffff"), V3("e8d6a0", "a88848", "fff6d8"), col("c4f0ff"))}
def qilin(pal="qilin"):
    m = Model(pal, "Qilin", 256, 128); (S, SL, SH), (F0, F1, F2), (BE, BED, BEH), EY = PAL[pal]; hot = pal == "qilin_golden"
    def sc(s, belly=True):
        b = scale_mat(S, SL, SH, 6, 5, (BE, BED) if belly else None, col("ffd860"), .09, s)
        def f(F):
            c = b(F); v = np.clip((F.x * 0 + F.y - F.box[1]) / F.box[4], 0, 1) if F.side else F.u * 0; c = mix(c, mix(col("2a5ac8"), col("a050c0"), v) * (.6 + .5 * hsh(F.i // 6, F.j // 5, F.i * 0 + s))[..., None], .0 if hot else .22 * v)
            if hot: F.glow = np.full(F.u.shape, .35)
            return c
        return f
    GM = goldm(3); hf = lambda s, up=False, g=.45: firehair(F0, F1, F2, s, up, g)
    m.add("body", None, (0, 11, 0), (0, 0, 0), (-5.3, -5.8, -14.6, 10.6, 10.4, 10, sc(1)), (-4.5, -5.2, -5, 9, 8.6, 11, sc(2)), (-5, -5.6, 5.6, 10, 9.4, 9, sc(3)), (-3.4, 4.2, -14, 6.8, 1, 9, plates(BE, BED, 1.4)))
    for i in range(10): z = -12.6 + 2.8 * i; m.add("spine%d" % i, "body", (0, -5.4, z), (-.7, 0, 0), (-.5, -2.6, -.9, 1, 3, 2, bone(F1, F0, F2, True, i)), (0, -4.6, -.6, 0, 4.4, 3.4, hf(i, True)))
    m.add("neck", "body", (0, -3, -12), (.45, 0, 0), (-3.4, -6, -3.8, 6.8, 9, 7.6, sc(5, False)), (-2.8, -12, -3.2, 5.6, 6.6, 6.4, sc(6, False)), (-2.4, -16.4, -2.8, 4.8, 5, 5.6, sc(7, False)), (-2, -15, -4, 4, 16.4, 1.2, plates(BE, BED, 1.5, "y")))
    for i in range(6): m.add("mane%d" % i, "neck", (0, -15.6 + 2.8 * i, 2.2 + .28 * i), (.55, 0, 0), (0, -1.6, 0, 0, 4.6, 6.4, sideflame(F0, F1, F2, i)), (-1.6, -1.2, .4, 3.2, 3.2, 2.2, curls(F1, F0, F2, 2, i)))
    m.add("head", "neck", (0, -16, 0), (-.45, 0, 0), (-3.7, -5.6, -5, 7.4, 6.8, 7.4, sc(8, False)), (-2.6, -2.5, -11.6, 5.2, 2.9, 7, sc(9, False)), (-1.4, -3.3, -10.8, 2.8, 1.1, 6.4, solid(SH * .8, .1, 2)), (-2.3, -3, -12.2, 4.6, 1.7, 1.9, solid(S * 1.1, .1, 3)), (-2.4, .3, -11.2, 4.8, .5, 7, solid(col("8a2a34"))), (-2.4, -6.4, -4, 4.8, 1.2, 5, curls(F1, F0, F2, 2, 30)))
    m.add("jaw", "head", (0, .9, -4.8), (.05, 0, 0), (-2.2, 0, -6, 4.4, 1.7, 7, sc(10, False)), (-1.7, -.3, -5.4, 3.4, .5, 6, solid(col("e06468")))); m.add("beard0", "jaw", (0, 1.4, -5), (.2, 0, 0), (-1.8, 0, 0, 3.6, 5.6, 0, hf(41)), (0, 0, -.6, 0, 4.6, 3, sideflame(F0, F1, F2, 42)))
    m.add("horn", "head", (0, -5.6, -3), (-.5, 0, 0), (-1.1, -3, -1.1, 2.2, 3.2, 2.2, goldm(4))); m.add("horn1", "horn", (0, -2.8, 0), (-.12, 0, 0), (-.8, -4.2, -.8, 1.6, 4.4, 1.6, hornm(col("fff0b0"), GOLD, .5))); m.add("horn2", "horn1", (0, -4, 0), (-.12, 0, 0), (-.5, -4.2, -.5, 1, 4.4, 1, hornm(col("ffffe8"), GOLDH, .9)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("ant_" + n, "head", (s * 2.4, -5.2, -.6), (-.7, 0, s * .45), (-.65, -4, -.65, 1.3, 4.2, 1.3, hornm(GOLDH, GOLD, .25))); m.add("ant1_" + n, "ant_" + n, (0, -3.8, 0), (-.35, 0, s * -.35), (-.5, -4, -.5, 1, 4.2, 1, hornm(col("fff0b0"), GOLD, .35))); m.add("tine_" + n, "ant_" + n, (0, -2.4, 0), (.9, 0, s * .3), (-.4, -3, -.4, .8, 3.2, .8, hornm(col("fff0b0"), GOLD, .35))); m.add("tine1_" + n, "ant1_" + n, (0, -1.8, 0), (-.9, 0, s * .2), (-.35, -2.6, -.35, .7, 2.8, .7, hornm(col("fff0b0"), GOLD, .35)))
        m.add("ear_" + n, "head", (s * 3.5, -4, .6), (0, s * -.5, s * 1.1), (-.8, -3.4, -.35, 1.6, 3.6, .7, sc(11, False))); m.add("eye_" + n, "head", (s * 2.6, -3.7, -5.1), (0, s * -.4, s * -.2), (-1.25, -.75, -.3, 2.5, 1.5, .9, eyem(EY, col("fffbe0"), col("3a1404")))); m.add("brow_" + n, "head", (s * 2.6, -4.9, -5.1), (.1, s * -.35, s * -.36), (-1.7, -.5, -.5, 3.4, 1.1, 1.6, curls(F1, F0, F2, 1.6, 12)))
        m.add("whisker_" + n, "head", (s * 2.4, -2, -11.4), (.1, s * -.5, s * .3), (*((0, -.25, 0, 9, .5, 0) if s > 0 else (-9, -.25, 0, 9, .5, 0)), solid(F2, .05, 0, .5))); m.add("fang_" + n, "head", (s * 2, .5, -10.6), (0, 0, 0), (-.35, 0, -.35, .7, 1.8, .7, IV)); m.add("fangb_" + n, "head", (s * 2, .5, -8.4), (0, 0, 0), (-.25, 0, -.25, .5, 1, .5, IV)); m.add("lfang_" + n, "jaw", (s * 1.6, .1, -5.2), (0, 0, 0), (-.28, -1.3, -.28, .56, 1.4, .56, IV))
        m.add("cheek_" + n, "head", (s * 3.5, -1.6, -1), (0, s * -.5, s * .2), (*((0, -2.6, 0, 5, 5.2, 0) if s > 0 else (-5, -2.6, 0, 5, 5.2, 0)), sidefire(F0, F1, F2, 5, s)))
        m.add("cloud_" + n, "body", (s * 5.2, -1, -10), (0, s * .3, 0), (-.05, -6, 0, 0, 8.4, 8.4, sideflame(F0, F1, F2, 50 + s))); m.add("cloudb_" + n, "body", (s * 4.9, -1, 9), (0, s * .3, 0), (-.05, -5.4, 0, 0, 7.6, 7.6, sideflame(F0, F1, F2, 54 + s)))
    m.add("collar", "neck", (0, -1, 0), (0, 0, 0), (-3.9, -1, -4.3, 7.8, 2, 8.6, goldm(6, GOLDH)), (-1.4, .6, -5.2, 2.8, 2.8, 1.4, jadem(6, .7)))
    HO = metal(GOLD * .55, GOLD, GOLDL, None, 8)
    def leg(mm, i, a, l, f, sd, L):
        w, d = (4, 4.4) if i < 2 else (4.4, 6.6); mm.box(a, -w / 2, -3, -d / 2, w, L["l1"] + 3.4 - (1.2 if i > 1 else 0), d, sc(20 + i)); mm.box(a, -1.6, L["l1"] - 1.8, -1.7, 3.2, 2.6, 3.4, sc(22 + i)); mm.box(l, -1.35, -.8, -1.45, 2.7, L["l2"] + 1, 2.9, sc(24 + i)); mm.box(f, -1.25, -.8, -1.3, 2.5, L["ha"] - 1, 2.6, sc(26 + i)); h = L["ha"]; mm.box(f, -1.8, h - 2, -2.3, 3.6, 2, 4.2, HO)
        mm.box(l, 0, .5, 1.2, 0, L["l2"], 4, sideflame(F0, F1, F2, 60 + i)); mm.box(f, -2.4, h - 3.4, 1, 4.8, 2.6, 0, hf(64 + i)); mm.box(f, -2.3, h - 2.6, -2.2, 0, 2.6, 5, sideflame(F0, F1, F2, 66)); mm.box(f, 2.3, h - 2.6, -2.2, 0, 2.6, 5, sideflame(F0, F1, F2, 66))
    add_legs(m, QILIN, leg)
    chain(m, "tail", "body", (0, -4, 14.4), 6, 3.2, (-.55, 0, 0), (.1, 0, 0), lambda i: [(-1.1 + .06 * i, -1.1 + .06 * i, -.3, 2.2 - .12 * i, 2.2 - .12 * i, 3.8, sc(70 + i, False))] + ([(0, -1.8 - .5 * i, 0, 0, 3.6 + i, 4.6, sideflame(F0, F1, F2, 80 + i))] if i > 1 else []) + ([(-1.8, -1.8, 1.4, 3.6, 3.6, 4.4, curls(F1, F0, F2, 2, 9)), (0, -3.6, 3, 0, 7.2, 8, sideflame(F0, F1, F2, 90)), (-3.6, 0, 3, 7.2, 0, 8, flatflame(F0, F1, F2, 91))] if i == 5 else []))
    m.paint()
    if pal != "qilin": m.name = pal
    return m
def hornm(a, b, g):
    def f(F): t = 1 - F.v if F.side else F.u * 0 + (F.name == "top"); F.glow = np.full(F.u.shape, g); return rim(F, mix(b, a, t * .8 + .3 * noise(F.x * 3, F.y * .8, F.z * 3, 2)) * np.where(F.j % 6 == 0, .82, 1)[..., None], 1.1, .8)
    return f
def sideflame(c0, c1, c2, seed=0, glow=.5):
    """옆면(동·서)에 그린, 뒤(+z)로 휘날리는 불꽃 털."""
    def f(F):
        if F.name not in ("east", "west"): F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        t = (F.z - F.box[2]) / F.box[5]; w = F.j + 2.2 * np.sin(t * 5 + seed) + t * 3; r = np.floor(w / 6).astype(int); p = (w % 6) / 5; l = .55 + .5 * hsh(r, r * 0 + seed, r * 0); F.a = np.where(t > l * (1.1 - .8 * np.abs(p - .5) * 2 * np.clip(t * 1.4, 0, 1)), 0, 1); c = mix(c0, c1, t * 1.5); c = mix(c, c2, t * 2 - 1); c = np.where(((w % 6) < 1)[..., None], c * .7, c); F.glow = np.full(F.u.shape, glow) * np.clip(t * 1.5, .2, 1); return c
    return f
def flatflame(c0, c1, c2, seed=0):
    g = sideflame(c0, c1, c2, seed)
    def f(F):
        if F.side: F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        t = (F.z - F.box[2]) / F.box[5]; w = F.i + 2 * np.sin(t * 5 + seed); r = np.floor(w / 6).astype(int); p = (w % 6) / 5; l = .55 + .5 * hsh(r, r * 0 + seed, r * 0); F.a = np.where(t > l * (1.1 - .8 * np.abs(p - .5) * 2 * t), 0, 1); c = mix(mix(c0, c1, t * 1.5), c2, t * 2 - 1); F.glow = .5 * np.clip(t * 1.5, .2, 1); return c
    return f
def sidefire(c0, c1, c2, seed, sd):
    def f(F):
        if F.name not in ("north", "south"): F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        o = (F.x - F.box[0]) / F.box[3]; t = o if sd > 0 else 1 - o; w = F.j + 2 * np.sin(t * 5 + seed); r = np.floor(w / 5).astype(int); p = (w % 5) / 4; l = .5 + .5 * hsh(r, r * 0 + seed, r * 0); F.a = np.where(t > l * (1.1 - .7 * np.abs(p - .5) * 2 * t), 0, 1); F.glow = .5 * t; return mix(mix(c0, c1, t * 1.5), c2, t * 2 - 1)
    return f
# ================================================================= 라이주: 벼락과 함께 떨어지는 짐승. 족제비 → 늑대
WEASEL = Rig((0, 18, 0), dict(x=1.35, y=18.6, z=-3.6, l1=2, l2=1.8, ha=1, rz=-.1), dict(x=1.4, y=18.4, z=3.6, l1=2.1, l2=1.9, ha=1.3, rz=.5))
RWOLF = Rig((0, 11, 1), dict(x=2.3, y=11.8, z=-4, l1=4.6, l2=4.8, ha=1.9, rz=-.3), dict(x=2.3, y=11, z=6, l1=5, l2=4.8, ha=3.5, rz=1.2))
def raiju():
    m = Model("raiju", "Raiju", 256, 128); BO = (col("3a6af0"), col("9ad8ff"), col("fcffff")); YE = V3("f0c83a", "a87a14", "fff4a8"); N, NL, NH = V3("2c3a6a", "141c3c", "6a86c8"); C, CL, CH = V3("e8d49a", "b08c4a", "fff6d6")
    def bolt(base, s, dens=.5):
        def f(F):
            c = base(F); a, b = (F.z, F.y) if F.name in ("east", "west") else (F.x, F.y) if F.side else (F.z, F.x); zig = np.abs(((a * .9 + s * 1.3 + 1.1 * np.abs((b * .55 % 2) - 1)) % 3.4) - 1.7) < .17; on = noise(a * .3 + s, b * .3, a * 0, s) < dens; q = zig & on; F.glow = np.where(q, 1, F.glow); return np.where(q[..., None], BO[1], c)
        return f
    def spike(s): return lambda F: (setattr(F, "a", np.where((1 - F.v) > .25 + .75 * (1 - np.abs(((F.i % 7) / 6) - .5) * 2) * (.6 + .4 * hsh(F.i // 7, F.i * 0 + s, F.i * 0)), 0, 1) if F.side else F.u * 0), setattr(F, "glow", np.clip(1 - F.v, 0, 1) * .8), mix(YE[0], BO[2], (1 - F.v) * 1.2))[2]
    for pre, R, k, base in (("weasel", WEASEL, 0, lambda s, **q: pelt(C, CL, CH, s, None, None, col("fffaf0"), .25, **q)), ("wolf", RWOLF, 1, lambda s, **q: pelt(N, NL, NH, s, None, None, col("c8d4f0"), .2, **q))):
        q_ = "w_" if not k else "f_"; m.part(pre)
        B = lambda s: bolt(base(s), s, .55)
        if not k:
            m.add(q_ + "body", pre, (0, 18, 0), (0, 0, 0), (-2, -1.8, -5, 4, 3.8, 4.6, B(1)), (-1.8, -1.6, -.8, 3.6, 3.5, 3, B(2)), (-2, -1.8, 1.8, 4, 3.8, 3.4, B(3)))
            for i in range(6): m.add("spine%d" % i, q_ + "body", (0, -1.7, -4 + 1.6 * i), (-.7, 0, 0), (-.9, -1.8, 0, 1.8, 1.9, 0, spike(i)))
            m.add(q_ + "neck", q_ + "body", (0, -.6, -4.6), (0, 0, 0), (-1.7, -1.6, -1.4, 3.4, 3.4, 2.4, base(4)))
            m.add(q_ + "head", q_ + "neck", (0, -.4, -1.1), (0, 0, 0), (-2, -1.9, -3.2, 4, 3.4, 3.5, base(5)), (-1.1, -.4, -4.8, 2.2, 1.6, 2, pelt(col("fffaf0"), C, CH, 6)), (-.4, -.6, -5, .8, .6, .5, solid(col("2a1a1a"), 0)), (-2.05, -1.3, -3.25, 4.1, 1.1, 1.6, solid(NL, .05))); m.add(q_ + "jaw", q_ + "head", (0, 1, -2.4), (.03, 0, 0), (-.9, 0, -2, 1.8, .6, 2.4, solid(col("fff0e0"), .05)))
            for s, n in ((-1, "r"), (1, "l")): m.add("w_ear_" + n, "w_head", (s * 1.4, -1.6, -1.2), (0, 0, s * .35), (-.8, -1.7, -.3, 1.6, 1.9, .6, base(7)), (-.45, -1.2, -.4, .9, 1.2, .2, solid(col("e8a0a0"), 0))); m.add("w_eye_" + n, "w_head", (s * 1.15, -.75, -3.2), (0, 0, 0), (-.5, -.4, -.15, 1, .8, .3, eyem(BO[1], BO[2])))
            def lg(mm, i, a, l, f, sd, L): mm.box(a, -.8, -1.2, -.95, 1.6, 3.2, 1.9 if i < 2 else 2.2, base(8)); mm.box(l, -.6, -.4, -.65, 1.2, 2.4, 1.3, solid(NL, .1)); mm.box(f, -.8, L["ha"] - .9, -1.5, 1.6, .9, 2.4, solid(NL, .1)); mm.box(f, -.5, -.3, -.5, 1, L["ha"] - .3, 1, solid(NL, .1))
            add_legs(m, R, lg, q_, pre); W_ = (1.9, 2.4, 2.8, 2.6, 1.8); chain(m, q_ + "tail", q_ + "body", (0, -.8, 4.8), 5, 1.9, (.55, 0, 0), (.16, 0, 0), lambda i: [(-W_[i] / 2, -W_[i] / 2, -.2, W_[i], W_[i], 2.3, base(20 + i) if i < 3 else solid(NL, .15, i)), (0, -W_[i] / 2 - .8, 0, 0, W_[i] + 1.6, 2.4, boltedge)])
        else:
            m.add(q_ + "body", pre, (0, 11, 1), (0, 0, 0), (-3.4, -3.6, -6.8, 6.8, 7.6, 6.2, B(31)), (-2.7, -3.2, -1, 5.4, 6, 5, B(32)), (-3, -3.4, 3.2, 6, 6.2, 4, B(33)), (-2.4, -4.6, -6.4, 4.8, 1.4, 6, pelt(NL, NL * .6, N, 34)))
            for i in range(7): l = 4 - .35 * abs(i - 1.5); m.add("fspine%d" % i, q_ + "body", (0, -4 if i < 3 else -3, -5.6 + 1.9 * i), (-.8, 0, 0), (-1.7, -l, 0, 3.4, l, 0, spike(i + 10)), (0, -l, -.4, 0, l, 2.2, spike(i + 20)))
            m.add("ruff", q_ + "body", (0, -.6, -6), (.1, 0, 0), (-4.2, -4.4, -1.6, 8.4, 9, 3.6, pelt(YE[0], YE[1], YE[2], 35, tip=2)), (-3.7, -4, -2.8, 7.4, 8.4, 2, pelt(C, CL, CH, 36, tip=2)))
            m.add(q_ + "neck", q_ + "body", (0, -1.4, -7), (.15, 0, 0), (-2.4, -2.6, -2.6, 4.8, 5, 4, base(37)))
            m.add(q_ + "head", q_ + "neck", (0, -.8, -2.2), (-.1, 0, 0), (-3, -3.2, -4.6, 6, 5.8, 5, B(38)), (-1.6, -.8, -8.8, 3.2, 2.5, 4.8, base(39)), (-1, -1.4, -8.4, 2, .9, 4.4, pelt(NL, NL * .6, N, 40)), (-.8, -1.1, -9.3, 1.6, 1.2, .9, solid(col("0a0a12"), 0)), (-1.4, 1.5, -8.4, 2.8, .4, 4.6, solid(col("7a2a4a"))), (-3.05, -2.2, -4.7, 6.1, 1.5, 1.8, solid(YE[0], .1)))
            m.add(q_ + "jaw", q_ + "head", (0, 1.6, -4.2), (.05, 0, 0), (-1.3, 0, -4.2, 2.6, 1.2, 5, base(41)), (-.9, -.2, -3.8, 1.8, .4, 4, solid(col("c05070"))))
            for s, n in ((-1, "r"), (1, "l")):
                m.add("f_ear_" + n, "f_head", (s * 2, -3, -1), (-.1, 0, s * .22), (-1.1, -2.6, -.45, 2.2, 2.8, .9, base(42)), (-.7, -4.2, -.3, 1.4, 1.9, .6, solid(YE[0], .1)), (-.65, -2.1, -.6, 1.3, 2, .3, solid(col("c87a8a"), 0))); m.add("f_eye_" + n, "f_head", (s * 1.8, -1.2, -4.6), (0, s * -.25, s * -.25), (-.85, -.5, -.25, 1.7, 1, .5, eyem(BO[1], BO[2], col("0a1440"))))
                m.add("fang_" + n, "f_head", (s * 1.2, 1.6, -8), (0, 0, 0), (-.28, 0, -.28, .56, 1.7, .56, IV)); m.add("lfang_" + n, "f_jaw", (s * 1, .1, -3.6), (0, 0, 0), (-.24, -1.2, -.24, .48, 1.3, .48, IV))
                m.add("cheek_" + n, "f_head", (s * 2.8, -.4, -1.6), (0, s * -.6, s * .15), (*((0, -2.2, 0, 2.8, 5, 0) if s > 0 else (-2.8, -2.2, 0, 2.8, 5, 0)), sidefringe(YE[0], YE[1], YE[2], 1, s)))
            add_legs(m, R, felid_leg(lambda s: bolt(pelt(N, NL, NH, s), s, .4), N, claw(col("f0c83a"), col("fffbe0")), up=(2.8, 3.2), low=(2.1, 2.3), paw=(3.2, 4.2), haunch=(3.4, 5.2), tuft=fringe(YE[0], YE[1], YE[2], 5)), q_, pre)
            W2 = (2, 2.8, 3.4, 3.4, 2.4); chain(m, q_ + "tail", q_ + "body", (0, -2, 6.6), 5, 2.8, (.35, 0, 0), (.14, 0, 0), lambda i: [(-W2[i] / 2, -W2[i] / 2, -.2, W2[i], W2[i], 3.3, base(50 + i) if i < 3 else pelt(YE[0], YE[1], YE[2], 50 + i)), (0, -W2[i] / 2 - 1.1, 0, 0, W2[i] + 2.2, 3.6, boltedge)])
    m.paint(); return m
def boltedge(F):
    if F.name not in ("east", "west"): F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
    d = np.abs(F.v - .5) * 2; z = np.abs(((F.z * 1.3) % 2) - 1); F.a = np.where((d > .4 + .6 * z) | (d < .4), 0, 1); F.glow = np.ones_like(F.u); return mix(col("9ad8ff"), col("ffffff"), d)
# ================================================================= 도철: 몸은 거의 얼굴뿐, 청동 그릇의 무늬 그대로. 끝없이 먹는 흉수
TAOTIE = Rig((0, 14, 2), dict(x=6.6, y=16, z=-3.2, l1=3.2, l2=3, ha=2.1, rz=-.6), dict(x=5, y=14.4, z=8.6, l1=4, l2=3.6, ha=2.8, rz=.8))
def taotie():
    m = Model("taotie", "Taotie", 256, 128); BR, BRH, BRL = V3("5a6e58", "a8b078", "26342c"); CO = col("b87a3a"); PA = col("3f9a80"); MO, MOL = col("8a1e28"), col("3a0a12"); IVB = bone(col("e8dcb8"), col("9a8858"), None, False)
    def bronze(s, glyph=1.0, size=4.2):
        """청동: 뇌문(네모 소용돌이)을 돋을새김하고 푸른 녹이 슬었다."""
        def f(F):
            a, b = (F.x, F.y) if F.name in ("north", "south") else (F.z, F.y) if F.side else (F.x, F.z); n = fbm(F.x * .8, F.y * .8, F.z * .8, s); c = mix(BR, BRH, np.clip(n * 1.7 - .6, 0, 1)); c = mix(c, PA, np.clip(noise(F.x * .4, F.y * .4, F.z * .4, s + 4) * 3 - 1.7, 0, .8)); c = np.where((noise(F.x * .6, F.y * .6, F.z * .6, s + 9) > .78)[..., None], mix(c, CO, .6), c)
            if glyph and min(F.W, F.H) > 14:
                fx = np.floor(a / size); u, v = a / size - fx - .5, b / size - np.floor(b / size) - .5; u = np.where(fx % 2 == 0, u, -u); d = np.maximum(np.abs(u), np.abs(v)); ang = (np.arctan2(v, u) / (2 * math.pi)) % 1; sp = (d * 7.5 - ang) % 1; g = (sp < .42) & (d < .46) & (F.edge > 1); c = np.where(g[..., None], BRL, c); hi = (sp > .42) & (sp < .56) & (d < .46); c = np.where((hi & (F.edge > 1))[..., None], c * 1.22, c)
            return rim(F, c, 1.22, .68)
        return f
    def face(F):
        c = bronze(3, 1, 4)(F)
        if F.name != "north": return c
        x, y = F.x, F.y + 12.4; ax = np.abs(x)       # 폭 17, 높이 13
        for lo, hi, cc in ((0, 1.1, BRL), (1.1, 1.6, BRH * 1.05)): ey = np.hypot((ax - 4.4) / 2.7, (y - 5.2) / 1.9); c = np.where(((ey > 1 + (lo - 0) * .28) & (ey < 1 + hi * .28))[..., None], cc, c)
        no = (ax < 1.1 + np.clip(y - 5, 0, 4) * .42); c = np.where(no[..., None], mix(BR, BRH, .5 + .3 * np.cos(x * 2.4)), c); c = np.where((np.abs(ax - 1.3 - np.clip(y - 5, 0, 4) * .42) < .2)[..., None], BRL, c); br = np.abs(y - 1.9 - (ax - 4.4) ** 2 * .06 + (ax - 4.4) * .16) < .7; c = np.where((br & (ax > 1.2) & (ax < 7.6))[..., None], CO * (1.1 - .2 * ((F.i // 2) % 2))[..., None], c); ri = ax < .32; c = np.where((ri & (y < 5))[..., None], BRH * 1.15, c); return c
    m.add("head", None, (0, 16, -2), (0, 0, 0), (-8.5, -12.4, -8, 17, 12.6, 12, face), (-9.1, -13.4, -7.2, 18.2, 2.4, 11, bronze(5)), (-9.3, -7.6, -5.6, 18.6, 6.4, 8.6, bronze(6)), (-7.6, .1, -7.6, 15.2, .6, 10.8, solid(MO)), (-2.6, -4.4, -9.4, 5.2, 3.2, 2.4, bronze(7, 0)), (-1.1, -10.4, -8.7, 2.2, 6, 1.2, bronze(8, 0)))
    m.add("throat", "head", (0, .4, 1.4), (0, 0, 0), (-6.8, 0, 0, 13.6, 6, 2, lambda F: (setattr(F, "glow", np.clip(1 - np.hypot(F.u - .5, F.v - .5) * 2, 0, 1) * .9), mix(col("ff7a2a"), MOL, np.hypot(F.u - .5, F.v - .5) * 2.2))[1]))
    m.add("jaw", "head", (0, .6, 2.4), (.15, 0, 0), (-8, 0, -11, 16, 3.4, 11.4, bronze(9)), (-7, -.4, -10.2, 14, .7, 10.4, solid(MO)), (-8.4, 1.6, -11.6, 16.8, 1.4, 4, bronze(10, 0))); m.add("tongue", "jaw", (0, -.6, -1), (-.08, 0, 0), (-3.2, -.6, -8.6, 6.4, 1, 9, solid(col("d0505a"), .15, 3)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("eye_" + n, "head", (s * 4.4, -7.2, -8), (0, 0, s * -.12), (-2.1, -1.35, -.6, 4.2, 2.7, 1.2, eyem(col("ff9a1e"), col("fff4a0"), col("200804"), None, 1))); m.add("nose_" + n, "head", (s * 1.7, -1.9, -9.2), (0, 0, 0), (-1.2, -1, -.5, 2.4, 2, 1.2, bronze(11, 0)), (-.6, -.4, -.7, 1.2, 1, .4, solid(BRL, 0)))
        m.add("horn_" + n, "head", (s * 6, -12.6, -2.6), (0, 0, s * .7), (-1.9, -4, -1.9, 3.8, 4.6, 3.8, bronze(12, 0))); m.add("horn1_" + n, "horn_" + n, (0, -3.6, 0), (0, 0, s * .55), (-1.5, -4.2, -1.5, 3, 4.6, 3, bone(col("c8b888"), col("6a6a48"), None, True, 1, 1.2))); m.add("horn2_" + n, "horn1_" + n, (0, -3.8, 0), (0, 0, s * -.95), (-1.1, -4, -1.1, 2.2, 4.4, 2.2, bone(col("d8c898"), col("8a7a50"), None, True, 2, 1.2))); m.add("horn3_" + n, "horn2_" + n, (0, -3.6, 0), (0, 0, s * -.95), (-.7, -3.6, -.7, 1.4, 4, 1.4, bone(col("e8dcb8"), col("a89868"), col("fffbe8"), True, 3)))
        m.add("ear_" + n, "head", (s * 9, -8.6, -1.6), (0, s * -.5, s * 1.0), (-1.6, -4.6, -.6, 3.2, 5, 1.2, bronze(13, 0)), (-.9, -3.6, -.9, 1.8, 3.4, .5, solid(CO * .7))); m.add("fin_" + n, "head", (s * 9.1, -4, 2), (0, s * .5, 0), (-.5, -3.6, 0, 1, 7, 5, bronze(14, 0)))
        for k, (x, l, w) in enumerate(((1.5, 1.6, 1.3), (3.6, 2, 1.4), (6.6, 3.8, 1.8))): m.add("fang%d_%s" % (k, n), "head", (s * x, .2, -7.2), (0, 0, 0), (-w / 2, 0, -w / 2, w, l, w, IVB)); m.add("lfang%d_%s" % (k, n), "jaw", (s * (x + .9 if k < 2 else 5.2), .2, -10.4), (0, 0, 0), (-w / 2, -l * .75, -w / 2, w, l * .8, w, bone(col("e8dcb8"), col("9a8858"), None, True)))
        for k in range(3): m.add("fang%d_%s" % (k + 3, n), "head", (s * 7.2, .2, -4.6 + 2.6 * k), (0, 0, 0), (-.6, 0, -.8, 1.2, 1.8, 1.6, IVB)); m.add("lfang%d_%s" % (k + 3, n), "jaw", (s * 7, .2, -7.6 + 2.6 * k), (0, 0, 0), (-.6, -1.4, -.8, 1.2, 1.6, 1.6, bone(col("e8dcb8"), col("9a8858"), None, True)))
    m.add("body", None, (0, 14, 2), (0, 0, 0), (-7, -7, 0, 14, 12, 7, bronze(20)), (-6, -6.2, 6, 12, 10.6, 5.6, bronze(21)), (-1, -8.8, -.6, 2, 2.4, 11, bronze(22, 0)))
    for i in range(4): m.add("spine%d" % i, "body", (0, -8, 1.6 + 2.6 * i), (-.5, 0, 0), (-.6, -2.4, -.7, 1.2, 2.8, 1.8, bronze(23, 0)))
    def leg(mm, i, a, l, f, sd, L): mm.box(a, -2.3, -2.4, -2.5, 4.6, L["l1"] + 3, 5, bronze(30 + i)); mm.box(l, -1.8, -.8, -2, 3.6, L["l2"] + 1.4, 4, bronze(32 + i, 0)); h = L["ha"]; mm.box(f, -2.6, h - 2.1, -3.4, 5.2, 2.1, 5.8, bronze(34 + i, 0)); [mm.add("c_%d_%d" % (i, k), f, ((k - 1) * 1.7, h - .9, -3.2), (.3, 0, 0), (-.5, -.6, -2, 1, 1.4, 2.3, IVB)) for k in range(3)]
    add_legs(m, TAOTIE, leg)
    chain(m, "tail", "body", (0, -3.4, 11.4), 4, 2.4, (-.3, 0, 0), (.25, 0, 0), lambda i: [(-1.3 + .15 * i, -1.3 + .15 * i, -.3, 2.6 - .3 * i, 2.6 - .3 * i, 3, bronze(40 + i, 0))] + ([(-1.6, -1.6, 1.6, 3.2, 3.2, 2.6, bronze(45, 0))] if i == 3 else []))
    m.paint(); return m
if __name__ == "__main__":
    rows = []
    for n in ("qilin", "qilin_golden", "qilin_frost"):
        m = qilin(n); print(n, m.used, m.th, sum(len(p["boxes"]) for p in m.parts.values())); E = {"jaw": {"rot": (.2, 0, 0)}}
        rows.append([render(m, stand(m, QILIN, extra=E), 40, 10, 15, (800, 600), (0, 4, 0)), render(m, stand(m, QILIN, extra=E), 20, 4, 24, (600, 600), (0, -8, -16))])
    m = raiju(); print("raiju", m.used, m.th); a = [render(m, stand(m, RWOLF, extra={}, pre="f_"), 40, 10, 24, (700, 600), (0, 11, 0), hide=("weasel",)), render(m, stand(m, WEASEL, pre="w_"), 40, 10, 44, (700, 600), (0, 18, 0), hide=("wolf",))]
    m = taotie(); print("taotie", m.used, m.th); b = [render(m, stand(m, TAOTIE), 30, 8, 18, (700, 600), (0, 9, 0)), render(m, stand(m, TAOTIE, extra={"jaw": {"rot": (.7, 0, 0)}, "head": {"rot": (-.2, 0, 0), "at": (0, -2, 0)}}), 12, 0, 18, (700, 600), (0, 9, 0))]
    o = Image.new("RGB", (2100, 1800)); [o.paste(i, (x, r * 600)) for r, row in enumerate(rows) for i, x in zip(row, (0, 800))]; [o.paste(i, (1400, k * 600)) for k, i in enumerate(a)]; o.paste(b[0], (1400, 1200)); o.save("/tmp/m/c.png"); sheet(b, "/tmp/m/d.png")
