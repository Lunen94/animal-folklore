"""새 보스: 주작, 필방. 깃털 하나하나를 얇은 판으로 겹친다."""
from rig import *
from beasts import V3, IV, goldm, jadem, GOLD, GOLDH, GOLDL
from beasts2 import sideflame, firehair, flatflame
def feath(c0, c1, c2, ax="z", sg=1, bar=None, eye=None, seed=0, glow=0.0, notch=0.0):
    """깃 하나 (위·아래 면만). ax = 뻗는 방향, sg = 방향 부호. 뿌리 c0 → c1 → 끝 c2, 깃대와 깃가지, 둥근 끝."""
    def f(F):
        if F.side: F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        b = F.box; X, Z = (F.x - b[0]) / b[3], (F.z - b[2]) / b[5]; t, w = (Z, X) if ax == "z" else (X, Z); t = t if sg > 0 else 1 - t; W, L = (b[3], b[5]) if ax == "z" else (b[5], b[3]); d = np.abs(w - .5) * 2
        c = mix(c0, c1, np.clip(t * 1.9, 0, 1)); c = mix(c, c2, np.clip(t * 2.6 - 1.6, 0, 1)); br = ((t * L * K + d * W * K * .55) / 2.0).astype(int) % 2; c = c * np.where(br == 0, .9, 1.04)[..., None]
        if bar is not None: q = np.abs((t * L) % 3.2 - 1.6) < .42; c = np.where((q & (t < .85) & (t > .25))[..., None], bar, c)
        if eye is not None: r = np.hypot((t - .84) * L / (W * .5), (w - .5) * 2); c = np.where((r < .92)[..., None], eye[0], c); c = np.where((r < .62)[..., None], eye[1], c); c = np.where((r < .32)[..., None], eye[2], c)
        c = np.where((d < .16)[..., None], np.asarray(c2) * .55 + np.asarray(c0) * .45, c); F.glow = glow * np.clip(t * 1.6 - .5, 0, 1); lim = 1 - .5 * (W / L) * (1 - np.sqrt(np.clip(1 - d * d, 0, 1))) * 1.6; cut = notch and (noise(t * L * 1.2, F.i * 0., F.i * 0., seed) > .8) & (d > .6); F.a = np.where((t > lim) | (d > .55 + 1.6 * t) | bool(0) | (cut if notch is not False and notch else False), 0, 1); return c
    return f
def coverts(c0, c1, c2, n=3, seed=0, glow=0.0):
    """덮깃: 뒤(+z)로 겹친 둥근 깃 줄."""
    def f(F):
        if F.side: F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        b = F.box; Z = (F.z - b[2]) / b[5]; ch = 1.0 / n; r = np.floor(Z / ch); cw = 1.7; X = F.x / cw + (r % 2) * .5; u = X - np.floor(X); v = Z / ch - r; d = np.abs(u - .5) * 2; tip = v - .55 * np.sqrt(np.clip(1 - d * d, 0, 1)) - .42; r2 = np.where(tip > 0, r + 1, r); h = hsh(np.floor(X).astype(int), r.astype(int), F.i * 0 + seed); k = np.clip(r2 / max(1, n - 1), 0, 1); c = mix(c0, c1, k * 1.4); c = mix(c, c2, k * 2 - 1.2); c = c * (.86 + .24 * h)[..., None]; c = np.where((np.abs(tip) < .09)[..., None], c * .6, c); c = np.where(((tip < -.09) & (tip > -.24))[..., None], c * 1.22, c); F.a = np.where((r == n - 1) & (tip > 0), 0, 1); F.glow = np.full(F.u.shape, glow); return c
    return f
def plume(base, lo, hi, seed=0, belly=None, glow=0): 
    g = scale_mat(base, lo, hi, 6, 5, None, None, 0, seed)
    def f(F):
        c = g(F)
        if belly is not None: low = (F.y - F.box[1]) / F.box[4] > .62 + .1 * np.sin(F.z * 2 + F.x * 2); m = (low & F.side) | (F.name == "bottom"); c = np.where(m[..., None], scale_mat(belly, belly * .7, np.minimum(255, belly * 1.2), 6, 5, None, None, 0, seed + 1)(F), c)
        F.glow = np.full(F.u.shape, float(glow)); return c
    return f
def beakm(a, b, tip): return lambda F: rim(F, mix(mix(b, a, .5 + .5 * noise(F.x * 2, F.y * 2, F.z * .7, 2)), tip, np.clip((F.box[2] + F.box[5] - F.z) / F.box[5] * 1.3 - .4, 0, 1)), 1.12, .78)
# ================================================================= 주작: 남쪽의 붉은 신조. 오색 깃과 공작 꼬리, 부리에 문 여의주
def vermilion():
    m = Model("vermilion_bird", "VermilionBird", 256, 256); R, RL, RH = V3("c8261a", "7a0e10", "ff6a34"); O, Y, GY = col("ff8a1e"), col("ffd040"), col("fff2a8"); TE, TEH, BLU = col("128a86"), col("4ae0c8"), col("1c3a9a"); PEAR = (col("ffb84a"), col("ffffff"))
    from serpents import orb
    m.add("body", None, (0, 16, 0), (0, 0, 0), (-3.4, -3.4, -6.4, 6.8, 7, 6.4, plume(R, RL, RH, 1, O)), (-3, -3, -.4, 6, 6.2, 4.4, plume(R, RL, RH, 2, O)), (-2.2, -2.4, 3.6, 4.4, 4.6, 3.4, plume(R, RL, RH, 3, O)), (-2.6, -4.2, -5.6, 5.2, 1.2, 9, plume(TE, TE * .5, TEH, 4)))
    pr = "body"; rx = (-.6, -.3, .7); W = (4, 3.4, 3)
    for i in range(3):
        w = W[i]; m.part("neck%d" % i, pr, (0, -1.5, -6) if i == 0 else (0, 0, -3.5), (rx[i], 0, 0)); m.box("neck%d" % i, -w / 2, -w / 2, -4.2, w, w, 5, plume(R, RL, RH, 6 + i, O)); m.box("neck%d" % i, -w / 2 - .5, -w * .3, -3, w + 1, w * .95, 1.4, coll(GOLD, GOLDH) if i == 0 else plume(O, R, Y, 10 + i)); pr = "neck%d" % i
        for k in range(2): m.add("hack%d_%d" % (i, k), "neck%d" % i, (0, -w * .45, -.4 - 2 * k), (.5, 0, 0), (-1.5, 0, 0, 3, 0, 4.6, feath(R, O, Y, "z", 1, None, None, k, .4)), (-1.9, .15, .2, 1.8, 0, 3.8, feath(RL, R, O, "z", 1)), (.1, .15, .2, 1.8, 0, 3.8, feath(RL, R, O, "z", 1)))
    m.add("head", pr, (0, 0, -3.5), (.2, 0, 0), (-2.1, -2.6, -4.6, 4.2, 4.2, 5, plume(R, RL, RH, 14, None)), (-1.6, -3, -4.2, 3.2, .8, 4, plume(O, R, Y, 15)), (-1.1, -1.3, -7.8, 2.2, 1.5, 3.6, beakm(Y, col("c8761a"), col("fff0c0"))), (-.7, -1.1, -9.2, 1.4, 1.5, 1.6, beakm(Y, col("c8761a"), col("fff0c0"))), (-.45, -.3, -9.2, .9, 1.5, .9, beakm(Y, col("a85a14"), col("fff0c0"))))
    m.add("jaw", "head", (0, .2, -4.4), (0, 0, 0), (-.9, 0, -3.4, 1.8, .8, 3.8, beakm(col("e8a030"), col("a85a14"), Y)), (-1, .6, -2.2, 2, 1.8, 1.4, solid(col("d81c2a"), .1))); m.add("pearl", "jaw", (0, .2, -4.4), (0, 0, 0), (-1.1, -1.1, -1.1, 2.2, 2.2, 2.2, orb(*PEAR)), (-1.4, -.6, -.6, 2.8, 1.2, 1.2, orb(*PEAR)), (-.6, -1.4, -.6, 1.2, 2.8, 1.2, orb(*PEAR)))
    for s, n in ((-1, "r"), (1, "l")): m.add("eye_" + n, "head", (s * 2.1, -1.1, -3), (0, 0, 0), (-.2, -.65, -.95, .4, 1.3, 1.9, eyem(Y, col("ffffff"), None, col("180808")))); m.add("brow_" + n, "head", (s * 2, -2, -3.2), (.2, 0, s * .1), (-.4, -.4, -1.4, .8, .8, 4.4, plume(TE, TE * .5, TEH, 16)))
    for i in range(5):
        x = (i - 2) * .75; m.part("crest%d" % i, "head", (x, -2.7, -2.6 + .7 * abs(i - 2)), (.75 + .12 * (i % 2), (i - 2) * -.14, 0)); m.box("crest%d" % i, -.5, 0, 0, 1, 0, 5.6, feath(R, O, Y, "z", 1, None, None, i, .5)); m.part("crestb%d" % i, "crest%d" % i, (0, 0, 5), (.34, 0, 0)); m.box("crestb%d" % i, -.95, 0, 0, 1.9, 0, 5, feath(O, Y, TEH, "z", 1, None, (GOLDH, TE, BLU), i, .5))
    # 날개: 팔뼈 → 덮깃 → 둘째날개깃 → 첫째날개깃 부채
    for s, n in ((-1, "r"), (1, "l")):
        fx = lambda x, w: x if s > 0 else -x - w
        m.add("wing_" + n, "body", (s * 3, -2.5, -3), (0, 0, 0), (fx(0, 12.4), -1, -.9, 12.4, 2, 2.4, plume(R, RL, RH, 20)), (fx(.2, 12), -.25, 1, 12, 0, 5, coverts(TE, TEH, O, 3, 1, .1)), (fx(.2, 12), .55, .9, 12, 0, 4, coverts(RL, R, O, 2, 2)))
        for k in range(6): m.box("wing_" + n, fx(.3 + 1.95 * k, 2.7), .12 + .04 * (k % 2), 2.2, 2.7, 0, 8.4 + .28 * k, feath(RL, R, O if k % 2 else Y, "z", 1, None, None, k, .35))
        m.add("outer_" + n, "wing_" + n, (s * 12, 0, .5), (0, 0, 0), (fx(-.4, 11.4), -.75, -.8, 11.4, 1.5, 1.9, plume(R, RL, RH, 21)), (fx(0, 11.4), -.2, .8, 11.4, 0, 4.4, coverts(TE, TEH, O, 3, 3, .1)), (fx(0, 11), .45, .8, 11, 0, 3.4, coverts(RL, R, O, 2, 4)))
        for k in range(5): m.box("outer_" + n, fx(.1 + 2 * k, 2.8), .14 + .04 * (k % 2), 1.6, 2.8, 0, 9.4 - .1 * k, feath(RL, R, Y if k % 2 else O, "z", 1, None, None, k + 8, .4))
        for k in range(6): m.add("prim%d_%s" % (k, n), "outer_" + n, (s * (10.8 - .35 * k), .02 + .05 * k, .1 + .75 * k), (0, s * -(.06 + .19 * k), 0), (fx(0, 12.6 - .5 * k), 0, -1.2, 12.6 - .5 * k, 0, 2.5, feath(R, O, GY, "x", s, None, None, k + 14, .6)))
    # 꼬리: 넓은 부채와 긴 리본 넷
    m.add("tail", "body", (0, -1, 6), (.1, 0, 0), (-1.6, -.9, -.6, 3.2, 1.8, 2.6, plume(R, RL, RH, 24)))
    for k in range(7): a = (k - 3) * .2; m.add("fan%d" % k, "tail", (a * 3, .04 * (3 - abs(k - 3)) - .1, .6), (0, a, 0), (-1.5, 0, 0, 3, 0, 11.4 - .5 * abs(k - 3), feath(RL, R, Y, "z", 1, None, (GOLDH, TE, BLU), k, .35)))
    for j in range(4):
        s = -1 if j % 2 == 0 else 1; o = j // 2; pr = "tail"
        for k in range(3): m.part("ribbon%d_%d" % (j, k), pr, (s * (2 - 1.2 * o), -.3 * o - .2, 2) if k == 0 else (0, 0, 9.5), (.0 + .16 * o, s * (.3 - .22 * o), 0) if k == 0 else (.2, s * .1 * (1 - o), 0)); w = 1.4 + .3 * k; m.box("ribbon%d_%d" % (j, k), -w / 2, 0, 0, w, 0, 10, ribbon(R, O, Y, TE, TEH, j)); m.box("ribbon%d_%d" % (j, k), 0, -w * .3, 0, 0, w * .6, 10, ribbon2(O, Y)); pr = "ribbon%d_%d" % (j, k)
        m.add("fan_eye%d" % j, pr, (0, 0, 9), (.1, 0, 0), (-2.6, 0, 0, 5.2, 0, 7.4, feath(R, O, Y, "z", 1, None, (GOLDH, TE, BLU), j, .5)), (-1.6, .1, -.6, 3.2, 0, 5, feath(R, O, Y, "z", 1)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("leg_" + n, "body", (s * 1.6, 3, 1.8), (.9, 0, 0), (-1.2, -1, -1.2, 2.4, 3.4, 2.6, plume(O, R, Y, 26)), (-.55, 2, -.6, 1.1, 3.4, 1.2, solid(GOLD, .15, 3))); m.add("foot_" + n, "leg_" + n, (0, 5, 0), (0, 0, 0), (-.7, -.4, -.8, 1.4, 1, 1.6, solid(GOLD, .15, 4)))
        for k in range(4): a = (k - 1) * .5 if k < 3 else math.pi; m.add("c_%d%s" % (k, n), "foot_" + n, (0, 0, 0), (.1, a, 0), (-.35, -.2, -2.4, .7, .8, 2.4, solid(GOLD, .15, 5)), (-.25, 0, -3.6, .5, .9, 1.4, claw(col("5a2a10"), GOLDH)))
    m.paint(); return m
def coll(a, b): return lambda F: rim(F, mix(a, b, .5 + .5 * np.sin(F.x * 3 + F.z * 2 + F.y * 2)), 1.2, .7)
def ribbon(R, O, Y, T, TH, seed):
    def f(F):
        if F.side: F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        q = (F.z / 2.5) % 4; c = np.where((q < 1)[..., None], R, np.where((q < 2)[..., None], O, np.where((q < 3)[..., None], T, Y))); d = np.abs(F.u - .5) * 2; c = c * (1.1 - .3 * d)[..., None]; e = np.abs((F.z * 1.6) % 1 - .5); F.a = np.where(d > .62 + .7 * e, 0, 1); F.glow = np.full(F.u.shape, .35); return np.where((d < .2)[..., None], TH, c)
    return f
def ribbon2(O, Y):
    def f(F):
        if F.name not in ("east", "west"): F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        F.a = np.where(np.abs(F.v - .5) * 2 > .4 + .8 * np.abs((F.z * 1.1) % 1 - .5), 0, 1); F.glow = np.full(F.u.shape, .4); return mix(O, Y, np.abs(F.v - .5) * 2)
    return f
# ================================================================= 필방: 외다리 불새. 푸른 몸에 붉은 무늬, 흰 부리
def bifang():
    m = Model("bifang", "Bifang", 256, 256); B, BL, BH = V3("2a5a9a", "122a54", "6ab4e8"); R, RL, RH = V3("d0341e", "7a1610", "ff7a3a"); WH, WHL = col("f4efe2"), col("c0b498"); FL = (col("d8361a"), col("ff9a28"), col("fff0a0")); DK = col("1a1a26"); LG = col("2a2430")
    def blaze(s):
        g = plume(B, BL, BH, s); r = plume(R, RL, RH, s + 1)
        def f(F): c = g(F); c2 = r(F); n = fbm(F.x * .5 + 3, F.y * .5, F.z * .4, s); q = np.abs(n - .5) < .075; F.glow = np.where(q, .3, 0); return np.where(q[..., None], c2, c)
        return f
    m.add("body", None, (0, 9, 0), (0, 0, 0), (-3.6, -3.7, -6, 7.2, 7.4, 6, blaze(1)), (-3.2, -3.3, -.4, 6.4, 6.6, 4, blaze(2)), (-2.4, -2.8, 3.2, 4.8, 5, 3.4, blaze(3)), (-2.6, 2.6, -5, 5.2, 1.6, 8, plume(R, RL, RH, 4, O_(FL))))
    m.add("tail", "body", (0, -1.5, 5.5), (.35, 0, 0), (-1.4, -.8, -.8, 2.8, 1.6, 2.4, blaze(5)))
    for k in range(7): a = (k - 3) * .17; m.add("fan%d" % k, "tail", (a * 3, .04 * (3 - abs(k - 3)), .4), (0, a, (k - 3) * .24), (-1.2, 0, 0, 2.4, 0, 8.4 - .4 * abs(k - 3), feath(BL, B, R, "z", 1, None, None, k)))
    m.add("flame", "tail", (0, 0, 2.2), (-.2, 0, 0), (0, -3.4, 0, 0, 6.8, 11, sideflame(*FL, 3, .9)), (-3.4, 0, 0, 6.8, 0, 11, flatflame(*FL, 4))); m.add("flame1", "tail", (0, -.4, 1), (.15, 0, 0), (0, -2.4, 0, 0, 4.8, 9, sideflame(*FL, 6, .9)))
    pr = "body"; NK = ((-2, -5, 3.4, 4.6), (0, 0, 2.9, 4.2), (0, 0, 2.5, 4), (0, 0, 2.2, 3.8))
    for i in range(4):
        w, l = NK[i][2], NK[i][3]; m.part("neck%d" % i, pr, (0, -2, -5) if i == 0 else (0, -NK[i - 1][3] + .35, 0), (0, 0, 0)); m.box("neck%d" % i, -w / 2, -l, -w / 2, w, l + .6, w, blaze(6 + i) if i < 3 else plume(R, RL, RH, 9)); m.add("ruf%d" % i, "neck%d" % i, (0, -l * .5, w * .45), (.5, 0, 0), (-1.2, 0, 0, 2.4, 3.6, 0, firehair(*FL, i, False, .6)), (0, 0, -.6, 0, 3.4, 2.6, sideflame(*FL, i + 4, .6))); pr = "neck%d" % i
    m.add("head", pr, (0, -3.6, 0), (0, 0, 0), (-2, -3.2, -3.2, 4, 3.6, 5.2, plume(R, RL, RH, 12)), (-1.5, -3.7, -2.6, 3, .8, 4, plume(DK, DK * .5, B, 13)), (-.85, -2.3, -7, 1.7, 1.7, 4, beakm(WH, WHL, col("ffffff"))), (-.55, -2, -11.4, 1.1, 1.3, 4.6, beakm(WH, WHL, col("ffffff"))), (-.3, -1.7, -13.2, .6, .9, 2, beakm(WH, WHL, FL[1])))
    m.add("jaw", "head", (0, -.6, -3), (0, 0, 0), (-.7, 0, -4, 1.4, .8, 4.4, beakm(WHL, WHL * .7, WH)), (-.4, .05, -8.8, .8, .6, 5, beakm(WHL, WHL * .7, WH)))
    for i in range(3): m.add("crest%d" % i, "head", (0, -3.4 + .3 * i, -1.6 + 1.6 * i), (-.35 - .3 * i, 0, 0), (0, -6 + .8 * i, -1.6, 0, 6.4 - .8 * i, 4.2, crestf(FL, i)), (-1.4, -5 + .8 * i, 0, 2.8, 5.4 - .8 * i, 0, firehair(*FL, i + 9, True, .9)))
    for s, n in ((-1, "r"), (1, "l")): m.add("eye_" + n, "head", (s * 2, -1.9, -1.6), (0, 0, 0), (-.2, -.65, -.85, .4, 1.3, 1.7, eyem(col("ffd040"), col("ffffff"), None, DK)))
    for s, n in ((-1, "r"), (1, "l")):
        fx = lambda x, w: x if s > 0 else -x - w
        m.add("wing_" + n, "body", (s * 3.3, -2.5, -4), (0, 0, 0), (fx(0, 13.2), -.9, -.8, 13.2, 1.8, 2.2, blaze(20)), (fx(.2, 13), -.22, 1, 13, 0, 4.6, coverts(BL, B, BH, 3, 1)), (fx(.2, 13), .5, .9, 13, 0, 3.6, coverts(RL, R, RH, 2, 2)))
        for k in range(6): m.box("wing_" + n, fx(.3 + 2.1 * k, 2.8), .12 + .04 * (k % 2), 2, 2.8, 0, 7.4 + .3 * k, feath(BL, B, R, "z", 1, None, None, k, .2))
        m.add("outer_" + n, "wing_" + n, (s * 12.8, 0, .4), (0, 0, 0), (fx(-.4, 9.4), -.65, -.7, 9.4, 1.3, 1.7, blaze(21)), (fx(0, 9.2), -.18, .7, 9.2, 0, 4, coverts(BL, B, BH, 3, 3)))
        for k in range(4): m.box("outer_" + n, fx(.1 + 2.1 * k, 2.8), .14 + .04 * (k % 2), 1.4, 2.8, 0, 8.4, feath(BL, B, RH, "z", 1, None, None, k + 8, .25))
        for k in range(6): m.add("prim%d_%s" % (k, n), "outer_" + n, (s * (8.8 - .3 * k), .02 + .05 * k, .1 + .6 * k), (0, s * -(.05 + .2 * k), 0), (fx(0, 10.4 - .5 * k), 0, -1.05, 10.4 - .5 * k, 0, 2.2, feath(DK, R, FL[1], "x", s, None, None, k + 14, .7)))
    # 외다리
    sc = scale_mat(LG, LG * .6, col("6a5a70"), 5, 4, None, None, 0, 30)
    m.add("leg0", None, (0, 12, 1), (0, 0, 0), (-1.7, -1.4, -1.8, 3.4, 5, 3.6, blaze(24)), (-1.1, 3, -1.2, 2.2, 2, 2.4, plume(R, RL, RH, 25))); m.add("low0", "leg0", (0, 4.6, 0), (0, 0, 0), (-.65, -.5, -.7, 1.3, 7, 1.4, sc)); m.add("foot0", "low0", (0, 6.2, 0), (0, 0, 0), (-.9, -.4, -1, 1.8, 1.4, 2, sc))
    for k in range(4): a = (k - 1) * .55 if k < 3 else math.pi; m.add("c_%d" % k, "foot0", (0, .4, 0), (0, a, 0), (-.5, -.2, -3.6, 1, 1, 3.6, sc), (-.35, 0, -5.2, .7, 1, 1.9, claw(col("100a10"), FL[1])))
    m.paint(); return m
def O_(FL): return FL[1]
def crestf(FL, seed):
    def f(F):
        if F.name not in ("east", "west"): F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        t = 1 - F.v; z = (F.z - F.box[2]) / F.box[5]; F.a = np.where(t > .25 + .8 * noise(F.z * 1.4, t * 2, t * 0, seed) * (1.2 - np.abs(z - .4 - t * .4)), 0, 1); F.glow = np.ones_like(F.u); return mix(mix(FL[2], FL[1], t * 1.8), FL[0], t * 2 - 1)
    return f
FOLD = lambda n, s, k=1: {("wing_" + n): {"abs": (-1.45 * k, s * -1.5 * k, 0)}, ("outer_" + n): {"abs": (0, s * -.12, 0), "scale": (.62, 1, 1)}}
if __name__ == "__main__":
    v = vermilion(); print("vermilion", v.used, v.th, sum(len(p["boxes"]) for p in v.parts.values())); b = bifang(); print("bifang", b.used, b.th)
    P = {"wing_r": {"abs": (0, 0, .35)}, "wing_l": {"abs": (0, 0, -.35)}, "outer_r": {"abs": (0, 0, -.25)}, "outer_l": {"abs": (0, 0, .25)}}
    Q = {"body": {"rot": (-.25, 0, 0)}, "neck0": {"rot": (.75, 0, 0)}, "neck1": {"rot": (-.15, 0, 0)}, "neck2": {"rot": (-.35, 0, 0)}, "neck3": {"rot": (-.3, 0, 0)}, "head": {"rot": (.3, 0, 0)}, "leg0": {"rot": (.35, 0, 0)}, "low0": {"rot": (-.55, 0, 0)}, "foot0": {"rot": (.2, 0, 0)}, **FOLD("r", -1), **FOLD("l", 1)}
    r1 = [render(v, P, 40, 28, 11, (1000, 640), (0, 12, 6)), render(v, P, 52, 6, 24, (800, 640), (0, 9, -12))]; r2 = [render(b, Q, 45, 8, 17, (800, 640), (0, 3, 2)), render(b, {**P, "leg0": {"rot": (1.3, 0, 0)}, "neck0": {"rot": (1.1, 0, 0)}, "neck3": {"rot": (.2, 0, 0)}, "head": {"rot": (-1.3, 0, 0)}}, 35, 26, 12, (1000, 640), (0, 4, 0))]
    o = Image.new("RGB", (1800, 1280)); o.paste(r1[0], (0, 0)); o.paste(r1[1], (1000, 0)); o.paste(r2[0], (0, 640)); o.paste(r2[1], (800, 640)); o.save("/tmp/m/v.png")
