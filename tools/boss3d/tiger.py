"""백호: 쇠의 신. 칼날 같은 쇠 등털, 이마의 왕(王) 자, 두 뺨의 갈기, 쇠발톱. 줄무늬 틈으로 푸른 기운이 흐른다."""
from rig import *
W, WL, WH, BK, IR, IRH, IRL = col("e9ebf0"), col("cdd2dd"), col("ffffff"), col("1b1d26"), col("8c97a8"), col("e6eef8"), col("454d5c"); BLUE = (col("2a62c8"), col("6fc4ff"), col("e4f8ff"))
RIG = Rig((0, 10, 0), dict(x=3.6, y=11, z=-7, l1=5.6, l2=5.4, ha=2.2, rz=-.6), dict(x=3.7, y=9.6, z=7.6, l1=6.6, l2=5.6, ha=4.0, rz=1.6))
def felid_leg(fur, dark, clawm, up=(4.4, 4.6), low=(3.2, 3.4), paw=(4.6, 5.6), haunch=(5, 7.2), bracer=None, tuft=None):
    def b(m, i, a, l, f, sd, L):
        if i < 2: m.box(a, -up[0] / 2, -3, -up[1] / 2, up[0], L["l1"] + 3.6, up[1], fur(10 + i)); m.box(a, -up[0] / 2 - .3, -3.6, -up[1] / 2 - .5, up[0] + .6, 5, up[1] + 1, fur(14 + i))
        else: m.box(a, -haunch[0] / 2, -3.4, -haunch[1] / 2, haunch[0], L["l1"] + 1.8, haunch[1], fur(12 + i)); m.box(a, -up[0] / 2 + .1, L["l1"] - 2.2, -up[1] / 2, up[0] - .2, 3.4, up[1], fur(16 + i))
        m.box(l, -low[0] / 2, -1, -low[1] / 2, low[0], L["l2"] + 1.4, low[1], fur(20 + i))
        if bracer: m.box(l, -low[0] / 2 - .35, .8, -low[1] / 2 - .35, low[0] + .7, L["l2"] - 2, low[1] + .7, bracer)
        if L["ha"] > 3: m.box(f, -low[0] / 2 + .1, -1, -low[1] / 2 + .2, low[0] - .2, L["ha"] - .6, low[1] - .6, fur(24 + i))
        h = L["ha"]; m.box(f, -paw[0] / 2, h - 2, -paw[1] * .62, paw[0], 2, paw[1], fur(28 + i), key=None)
        if tuft: m.box(l, 0, .5, low[1] / 2 - .1, 0, L["l2"] - .4, 1.6, tuft)
        for k in range(3):
            x = (k - 1) * paw[0] * .31; m.box(f, x - .72, h - 1.7, -paw[1] * .62 - .6, 1.44, 1.7, 1.2, fur(32 + k)); m.add("c_%d_%d" % (i, k), f, (x, h - .9, -paw[1] * .62 - .5), (.35, 0, 0), (-.28, -.3, -1.5, .56, .7, 1.7, clawm))
    return b
def felid_head(m, par, at, fur, facem, noseC, eye, muzzle, earin, fang, size=1.0, mouth=col("7a2a34"), cheek=None):
    """큰 고양이 머리: 이마·눈두덩·광대·주둥이·코·아래턱·송곳니·귀·뺨 갈기."""
    s = size; q = lambda *v: tuple(t * s for t in v)
    m.add("head", par, at, (0, 0, 0), (*q(-4.4, -4.6, -6.6, 8.8, 8.2, 7.4), facem), (*q(-3.7, -5.2, -5.6, 7.4, 1.2, 5.6), fur(40)), (*q(-2.7, -1.2, -9.8, 5.4, 3, 4), muzzle(1)), (*q(-1.6, -1.9, -9.4, 3.2, 1.2, 4.4), muzzle(2)), (*q(-1.1, -1.7, -10.1, 2.2, 1.2, .9), solid(noseC, .06)), (*q(-2.3, 1.4, -9.2, 4.6, .6, 5), solid(mouth)))
    m.add("jaw", "head", q(0, 1.9, -4.6), (.04, 0, 0), (*q(-2.1, 0, -4.6, 4.2, 1.7, 5.6), muzzle(3)), (*q(-1.5, -.25, -4.2, 3, .5, 4.4), solid(col("c0505a"))), (*q(-1.4, 1.3, -4.4, 2.8, .9, 2), muzzle(4)))
    for sd, n in ((-1, "r"), (1, "l")):
        m.add("ear_" + n, "head", q(sd * 3.3, -4.6, -2.2), (-.1, sd * -.25, sd * .32), (*q(-1.4, -2.6, -.5, 2.8, 3, 1), fur(42)), (*q(-.9, -2, -.75, 1.8, 2.2, .4), solid(earin)))
        m.add("eye_" + n, "head", q(sd * 2.35, -1.75, -6.55), (0, sd * -.18, sd * -.22), (*q(-1, -.6, -.25, 2, 1.2, .6), eye)); m.add("brow_" + n, "head", q(sd * 2.4, -2.75, -6.5), (.1, sd * -.15, sd * -.3), (*q(-1.5, -.5, -.5, 3, 1, 1.4), fur(44)))
        m.add("fang_" + n, "head", q(sd * 1.75, 1.5, -8.9), (0, 0, 0), (*q(-.38, 0, -.38, .76, 2.3, .76), fang)); m.add("lfang_" + n, "jaw", q(sd * 1.5, .2, -4), (0, 0, 0), (*q(-.3, -1.5, -.3, .6, 1.6, .6), fang)); m.add("quill_" + n, "head", q(sd * 2.6, .3, -8.6), (0, sd * -.5, sd * .08), (*(q(0, -1, 0, 4.6, 2.2, 0) if sd > 0 else q(-4.6, -1, 0, 4.6, 2.2, 0)), whisk))
        if cheek: m.add("cheek_" + n, "head", q(sd * 4.2, -1.2, -3), (0, sd * -.5, sd * .18), (*(q(0, -3, 0, 3.4, 7, 0) if sd > 0 else q(-3.4, -3, 0, 3.4, 7, 0)), cheek(1, sd)), (*(q(0, -2.4, 2, 2.8, 6.4, 0) if sd > 0 else q(-2.8, -2.4, 2, 2.8, 6.4, 0)), cheek(2, sd)))
def whisk(F):
    o = F.i if F.name == "north" else F.W - 1 - F.i; o = o if F.box[0] >= 0 else F.W - 1 - o; F.a = np.where((F.j == (F.H * .2 + o * .06).astype(int)) | (F.j == (F.H * .75 - o * .05).astype(int)), 1, 0) if F.name in ("north", "south") else np.zeros_like(F.u); return np.ones(F.u.shape + (1,)) * col("f4f4f8")
def sidefringe(base, lo, hi, seed, sd):
    """옆으로 뻗는 털: 바깥 끝이 뾰족."""
    def f(F):
        out = (F.x - F.box[0]) / F.box[3] if F.name in ("north", "south") else F.u * 0; t = out if sd > 0 else 1 - out; r = F.j // 5; p = (F.j % 5) / 4; l = (.4 + .6 * hsh(r, r * 0 + seed, r * 0)) * (1.05 - .7 * np.abs(p - .4)); F.a = np.where((t > l) | (F.name not in ("north", "south")), 0, 1); n = hsh(F.j, F.i // 5, F.i * 0 + seed); return mix(lo, base, .35 + .8 * n) * (1.08 - .2 * t)[..., None]
    return f
def build():
    m = Model("white_tiger", "WhiteTiger", 256, 128); st = stripes(4.2, .34, 3); F_ = lambda s: pelt(W, WL, WH, s, stripes(3.6, .36, s), BK, WH, .22, big=.08); L_ = lambda s: pelt(W, WL, WH, s, stripes(3.0, .30, s, "y"), BK, big=.08); irn = metal(IR, IRH, IRL, None, 3, 1)
    def face(F):
        c = pelt(W, WL, WH, 5, stripes(2.8, .26, 9, "y"), BK, WH, .25, big=.05)(F)
        if F.name == "north":     # 이마의 王
            x, y = F.x, F.y * 1.0 + 4.75; ink = (np.abs(x) < .28) & (y > .4) & (y < 2.1); ink |= (np.abs(y - .45) < .2) & (np.abs(x) < 1.35); ink |= (np.abs(y - 1.2) < .2) & (np.abs(x) < 1.0); ink |= (np.abs(y - 2.0) < .2) & (np.abs(x) < 1.5); c = np.where(((np.abs(x) < 1.8) & (y < 2.4))[..., None], W, c); c = np.where(ink[..., None], BLUE[0] * .5, c); F.glow = np.where(ink, .35, 0); c = np.where(ink[..., None], BLUE[1], c); so = (np.abs(np.abs(x) - 2.35) < 1.35) & (np.abs(y - 2.9) < .85); c = np.where(so[..., None], BK, c); F.glow = np.where(so, 0, F.glow)
        return c
    m.add("body", None, (0, 10, 0), (0, 0, 0), (-5.2, -5.2, -11.4, 10.4, 10.6, 9.4, F_(1)), (-4.6, -4.8, -2.6, 9.2, 9.2, 8.2, F_(2)), (-5, -5.2, 4.8, 10, 9.8, 6.6, F_(3)), (-4, -6.4, -10.6, 8, 1.6, 7.6, F_(4)), (-3.4, 5, -10.4, 6.8, 1.4, 6.6, pelt(WH, WL, WH, 6, tip=1.0)))
    m.add("ruff", "body", (0, -.6, -10.6), (.12, 0, 0), (-5.6, -5.6, -1.6, 11.2, 10.6, 4, pelt(W, WL, WH, 7, stripes(3, .3, 5, "y"), BK, tip=1.6)), (-4.9, -5, -3, 9.8, 9.6, 3, pelt(WH, WL, WH, 8, tip=1.4)))
    for i in range(9): z = -9.4 + 2.35 * i; l = 3.4 - .28 * abs(i - 2.5); m.add("spine%d" % i, "body", (0, -5.6 if i > 3 else -6.2, z), (-.95, 0, 0), (-.28, -l, -.8, .56, l, 1.7, blade_), (-1.5, -l * .55, -.1, 3, l * .6, 0, fringe(IRH, IR, WH, i, True)))
    felid_head(m, "body", (0, -2.2, -11.6), lambda s: pelt(W, WL, WH, s, stripes(2.4, .3, s, "y"), BK, big=.05), face, col("d58a92"), eyem(col("3c9cff"), BLUE[2], col("0a1830")), lambda s: pelt(WH, WL, WH, s, big=.05), col("d8a6ac"), bone(col("fffdf4"), col("cfc8b4"), None, False), cheek=lambda k, sd: sidefringe(W, WL, WH, k, sd))
    add_legs(m, RIG, felid_leg(L_, BK, metal(IRH, WH, IR, None, 5), bracer=None))
    for sd, n in ((-1, "r"), (1, "l")): m.add("plate_" + n, "body", (sd * 5.2, -3.4, -7.6), (0, 0, sd * .14), (-.5, -1.6, -2.8, 1, 5.4, 5.6, plate_), (-.35 if sd > 0 else -.65, 3.4, -2.2, 1, 2.8, 4.4, plate_))
    chain(m, "tail", "body", (0, -3.6, 11), 6, 3.9, (-.75, 0, 0), (.22, 0, 0), lambda i: [(-1.35 + .05 * i, -1.35 + .05 * i, -.3, 2.7 - .1 * i, 2.7 - .1 * i, 4.6, pelt(W, WL, WH, 60 + i, stripes(2.2, .5, i), BK, big=.05))] + ([(-1.7, -1.7, 1.6, 3.4, 3.4, 4, pelt(BK, BK * .7, IRL, 70, big=.05))] if i == 5 else []))
    m.paint(); return m
def blade_(F): t = 1 - F.v; c = mix(IRL, IRH, np.clip(.25 + t + .25 * (hsh(F.i, F.j // 3, F.i * 0) - .5), 0, 1)); e = F.name in ("north", "south"); F.glow = np.where(e & (t > .3), .3, 0); return np.where((np.asarray(e) & (F.edge >= 0))[..., None], BLUE[1] * .4 + IRH * .6, c)
def plate_(F): c = metal(IR, IRH, IRL, col("dfe8f4"), 7, 1)(F); g = (np.abs((F.z + F.y * .8) % 2.6 - 1.3) < .16) & F.side & (F.edge > 3); F.glow = np.where(g, .8, 0); return np.where(g[..., None], BLUE[1], c)
POSE = {"tail0": {"rot": (0, .2, 0)}, "jaw": {"rot": (.25, 0, 0)}}
if __name__ == "__main__":
    m = build(); print(m.used, m.th); m.save(); sheet([render(m, stand(m, RIG, extra=POSE), 38, 10, 24, (900, 700), (0, 11, -1)), render(m, stand(m, RIG, extra=POSE), 12, 4, 40, (640, 700), (0, 8, -8)), render(m, stand(m, RIG, dy=2.6, pitch=-.12, tz=(-3, 2, 0, -2), lift=(3, 0, 0, 0)), 82, 5, 22, (860, 700), (0, 12, 0))], "/tmp/m/t.png")
