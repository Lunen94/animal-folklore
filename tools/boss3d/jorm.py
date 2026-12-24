"""요르문간드: 온 세상을 감은 바다뱀. 납작하고 각진 뱀 머리, 겹뿔과 볏 지느러미, 청록으로 빛나는 눈과 옆줄, 청동빛 배 판, 등에 늘어선 붉은 가시 지느러미."""
from lib import *
SC, SCD, SCH = col("1c2f52"), col("0c1526"), col("3f6a92"); BE, BED = col("b99a5c"), col("6a5230"); FIN, FIND, FINT = col("a8262c"), col("4c0f1a"), col("ff7a3a"); GLOW, GLOWH = col("38e8d0"), col("d8fff4"); BN, BND = col("e8dcc0"), col("9a8460")
def body(F, seed=0):
    c = scale_mat(SC, SCD, SCH, 8, 6, (BE, BED), GLOW * .8, .014, seed)(F)
    if F.side:   # 배 쪽은 청동 판이 옆으로 올라오고, 옆줄이 빛난다
        b = F.box; low = F.y > b[1] + b[4] * .78; c = np.where((low & (F.name in ("east", "west")))[..., None], plates(BE, BED, 1.25)(F) * .92, c)
    return c
def back(F): return scale_mat(mix(SC, SCD, .35)[None, None] * 1.0, SCD, SC * 1.25, 8, 6, None, None, 0, 3)(F)
def line(F):
    k = (F.z % 2.5) / 2.5; on = np.abs(k - .5) < .34; c = np.where(on[..., None], mix(GLOW, GLOWH, 1 - np.abs(F.v - .5) * 2.4), SCD); F.glow = np.where(on, .9, 0); return c
def fin(seed, up=True, rag=.35):
    """가시 지느러미: 살(뼈대) 사이 얇은 막, 끝이 톱니."""
    def f(F):
        t = 1 - F.v if up else F.v; ax = F.z if F.name in ("east", "west") else F.x; r = (ax * 1.0) % 1.5; ray = r < .38; top = 1 - rag * (np.abs(r - .19 - .75) < .75) * (1 - np.abs(r - .94) / .9 * -.0) * np.where(ray, 0, .3 + np.minimum(r, 1.5 - r) * .9)
        F.a = np.where(t > top, 0, 1) if F.side else np.zeros_like(F.u); c = mix(FIND, FIN, t * 1.4); c = np.where(ray[..., None], mix(FIN * .8, FINT, t), c); return c * (.9 + .2 * noise(ax * 2, F.y * 2, F.z * 0, seed))[..., None]
    return f
def head_mat(F):
    c = scale_mat(SC, SCD, SCH, 6, 5, (BE, BED), None, 0, 5)(F); n = fbm(F.x * .6, F.y * .6, F.z * .6, 8); return rim(F, c * (.85 + .35 * n)[..., None], 1.12, .8)
def eye(F):
    if not F.side: return SCD[None, None] * np.ones(F.u.shape + (1,))
    x, y = (F.u - .5) * 2, (F.v - .5) * 2; r = np.hypot(x * .8, y); c = np.where((r < 1)[..., None], mix(GLOWH, GLOW, r * 1.2), SCD); pu = np.abs(x) < .2 * (1.1 - np.abs(y)); c = np.where((pu & (r < .95))[..., None], col("04201e"), c); F.glow = np.where((r < 1) & ~pu, 1, 0); return c
def gum(F): c = mix(col("7a1c2c"), col("b8405a"), noise(F.x * 2, F.y * 2, F.z * 1.2, 4)); return np.where(((F.z % 1.1) < .22)[..., None], c * .75, c)
NECK, BODY, SEG, W = 7, 19, 10., 9.
def build():
    m = Model("jormungandr", "Jorm", 256, 128); hd = head_mat; hz = lambda a, b, s=0: horn_z(col("7a2a28"), col("3a1016"), col("ffb060"), s, a, b); tooth = bone(BN, BND, col("fffaf0"), False, 3)
    for i in range(NECK + BODY):   # 단면이 여덟모처럼 둥글게 보이도록 상자 셋을 겹친다
        n = "seg%d" % i; m.part(n); w = W
        m.box(n, -w / 2, -w * .34, 0, w, w * .68, SEG + .6, body, key="s_a"); m.box(n, -w * .36, -w / 2, .02, w * .72, w * .98, SEG + .55, body, key="s_b"); m.box(n, -1.6, -w * .58, 0, 3.2, 1.2, SEG + .6, back, key="s_c")
        for s in (-1, 1): m.box(n, s * w * .505 - .15, -.5, .4, .3, .8, SEG - .8, line, key="s_l%d" % s)
        m.part("fin%d" % i, n, (0, -w * .55, 1), (0, 0, 0)); m.box("fin%d" % i, 0, -5.2, 0, 0, 5.4, SEG - .6, fin(i % 2), key="fin")
        if i % 2 == 0:
            for s, q in ((-1, "r"), (1, "l")): m.part("quill%d%s" % (i, q), n, (s * 3, -w * .46, 3), (-.9, 0, s * .55)); m.box("quill%d%s" % (i, q), -.5, -3.6, -.5, 1, 3.8, 1, bone(col("7a2a28"), col("3a1016"), FINT, True, 2), key="quill")
    # 꼬리 끝: 넓은 갈퀴 지느러미
    m.add("tail", None, (0, 0, 0), (0, 0, 0), (-2.4, -2.4, 0, 4.8, 4.8, 9, body), (-1.6, -1.6, 8.6, 3.2, 3.2, 7, body))
    m.add("fan", "tail", (0, 0, 10), (0, 0, 0), (0, -9, 0, 0, 18, 15, tailfin), (-7, 0, 1, 14, 0, 12, tailfan))
    # 머리: 뒤통수 → 이마 → 좁아지는 주둥이, 아래턱
    m.add("head", None, (0, 0, 0), (0, 0, 0), (-5.6, -8.6, -5, 11.2, 8, 10, hd), (-6.4, -6.2, -1.5, 12.8, 5, 6.5, hd), (-4.6, -8, -11.5, 9.2, 5.6, 7, hd), (-3.7, -6.9, -18.5, 7.4, 4.2, 7.6, hd), (-3, -7.6, -17.5, 6, 1.2, 12, hd), (-2.9, -2.9, -18, 5.8, .6, 13, gum))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("brow_" + n, "head", (s * 4.3, -8.1, -9.5), (.12, s * .18, s * .22), (-1.4, -1, -2.6, 2.8, 1.8, 8.5, hd)); m.add("eye_" + n, "head", (s * 4.7, -6.2, -8.2), (0, s * .1, 0), (-.3, -1.1, -1.8, .8, 2, 3.6, eye))
        m.add("nose_" + n, "head", (s * 1.9, -7.1, -18.2), (.3, 0, 0), (-1, -.6, -.6, 2, 1.4, 2.4, hd)); m.add("whisk_" + n, "head", (s * 3.4, -4, -16.5), (.1, s * 1.0, 0), (-.25, -.25, 0, .5, .5, 13, horn_z(FIN, FIND, FINT, 5))); m.add("whisk1_" + n, "whisk_" + n, (0, 0, 12.7), (-.35, -s * .5, 0), (-.2, -.2, 0, .4, .4, 10, horn_z(FIN, FINT, FINT, 6)))
        # 겹뿔: 큰 뿔 세 마디 + 그 밑 작은 뿔
        m.add("horn_" + n, "head", (s * 3.9, -7.6, 1.5), (.55, s * .38, 0), (-1.3, -1.3, 0, 2.6, 2.6, 7.5, hz(0, .3))); m.add("horn1_" + n, "horn_" + n, (0, 0, 7.1), (-.3, -s * .12, 0), (-1, -1, 0, 2, 2, 7, hz(.3, .65, 1))); m.add("horn2_" + n, "horn1_" + n, (0, 0, 6.6), (-.38, -s * .15, 0), (-.65, -.65, 0, 1.3, 1.3, 6.5, hz(.65, 1, 2)))
        m.add("shorn_" + n, "head", (s * 5.4, -5, 2.5), (.1, s * .75, 0), (-.8, -.8, 0, 1.6, 1.6, 5.5, hz(0, .5, 3))); m.add("shorn1_" + n, "shorn_" + n, (0, 0, 5.2), (.3, -s * .35, 0), (-.5, -.5, 0, 1, 1, 4.5, hz(.5, 1, 4)))
        m.add("frill_" + n, "head", (s * 6, -4.5, 2), (0, s * .62, 0), (0, -5.5, 0, 0, 10.5, 11, frill))
        for k, (z, l) in enumerate(((-17.4, 4.6), (-14.6, 2.2), (-12.2, 1.8), (-10, 1.5))): m.add("fang%d_%s" % (k, n), "head", (s * (2.9 + .25 * k), -3, z), (-.12 if k == 0 else 0, 0, 0), (-.5 if k == 0 else -.35, 0, -.5 if k == 0 else -.35, 1 if k == 0 else .7, l, 1 if k == 0 else .7, tooth))
    m.add("crest", "head", (0, -8.2, -8), (.16, 0, 0), (0, -6.5, 0, 0, 7, 14, fin(7, True, .4)))
    m.add("jaw", "head", (0, -2.4, -5), (0, 0, 0), (-3.3, 0, -12.6, 6.6, 1.9, 13, hd), (-4.6, -.6, -3, 9.2, 2.8, 7, hd), (-2.7, -.35, -12.2, 5.4, .5, 12, gum)); m.add("beard", "jaw", (0, 1.7, -11), (0, 0, 0), (0, 0, 0, 0, 4.2, 10, fin(9, False, .5)))
    m.add("tongue", "jaw", (0, -.5, -5), (-.12, 0, 0), (-.8, -.2, -10, 1.6, .4, 10, lambda F: mix(col("7a1030"), col("e0406a"), F.v if not F.side else F.u)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("fork_" + n, "tongue", (s * .3, 0, -9.8), (.15, -s * .28, 0), (-.35, -.18, -4.5, .7, .36, 4.7, lambda F: np.ones(F.u.shape + (1,)) * col("e0406a")))
        for k, (z, l) in enumerate(((-11.6, 2.6), (-9, 1.6), (-6.6, 1.4))): m.add("lfang%d_%s" % (k, n), "jaw", (s * 2.7, .2, z), (0, 0, 0), (-.35, -l, -.35, .7, l, .7, bone(BN, BND, col("fffaf0"), True, 5)))
    m.paint(); return m
def tailfin(F):
    y, z = F.y / 9, F.z / 15; e = .25 + .75 * np.sqrt(np.clip(z, 0, 1)); q = np.arctan2(F.y, F.z + 5); ray = (q * 7) % 1 < .24; edge = np.abs(y) / e; tip = z > .68 + .3 * (np.abs(((q * 7) % 1) - .12) < .3); F.a = np.where((edge > 1) | tip, 0, 1) if F.side else np.zeros_like(F.u)
    c = mix(FIND, FIN, z * 1.3); return np.where(ray[..., None], mix(FIN * .8, FINT, z * 1.1), c)
def tailfan(F):
    x, z = F.x / 7, (F.z - 1) / 12; e = .2 + .8 * np.sqrt(np.clip(z, 0, 1)); q = np.arctan2(F.x, F.z + 4); ray = (q * 7) % 1 < .24; tip = z > .7 + .28 * (np.abs(((q * 7) % 1) - .12) < .3); F.a = np.where((np.abs(x) > e) | tip, 0, 1) if not F.side else np.zeros_like(F.u)
    c = mix(FIND, FIN, z * 1.3); return np.where(ray[..., None], mix(FIN * .8, FINT, z * 1.1), c)
def frill(F):
    """볼 뒤 부채 지느러미."""
    q = np.arctan2(F.y, F.z + 3); r = np.hypot(F.y, F.z + 3) / 14; p = (q * 5.2 + .5) % 1; ray = np.abs(p - .5) < .13; lim = .72 + .26 * (1 - np.abs(p - .5) * 2); F.a = np.where(r > lim, 0, 1) if F.side else np.zeros_like(F.u); c = mix(FIND, FIN, r * 1.4); spot = np.abs(r - .5) < .05; c = np.where((spot & ~ray)[..., None], GLOW, c); F.glow = np.where(spot & ~ray, .8, 0); return np.where(ray[..., None], mix(FIN * .8, FINT, r * 1.1), c)
# ---- 자세 (JormungandrModel.points 와 같은 계산)
def girth(i): return .92 + .08 * i / NECK if i <= NECK else (1.0 + .12 * math.sin(math.pi * min(1, (i - NECK) / 9))) * (1 - .68 * max(0, (i - NECK - 5) / (BODY - 5)) ** 1.15)
def bez(a, b, c, d, t): u = 1 - t; return [u**3 * a[k] + 3 * u * u * t * b[k] + 3 * u * t * t * c[k] + t**3 * d[k] for k in range(3)]
def points(t=20., move=0., mode=0, look=0.):
    N = NECK + BODY; p = []; lift = 16. if mode == 1 else 0; sw = math.sin(t * .06); top, c1, c2, base = [sw * 3, -26 - lift, -20 - lift * .3], [sw * 1.5, -31 - lift, 2], [0, 20, -26], [0, 24 - W * .5, 6]
    for i in range(NECK + 1): p.append(bez(top, c1, c2, base, i / NECK))
    ph = t * (.07 + move * .12); x, z = 0., base[2]
    for j in range(1, BODY + 1):
        amp = .32 + .2 * j / BODY; h = amp * (math.sin(ph - j * .5) - math.sin(ph)); x += math.sin(h) * SEG; z += math.cos(h) * SEG; p.append([x, 24 - W * girth(NECK + j) * .5, z])
    return p
def pose(t=20., mode=0, jaw=.35, head=(.15, 0), **k):
    p = points(t, mode=mode); P = {}
    def aim(a, b): d = [b[q] - a[q] for q in range(3)]; l = math.sqrt(sum(v * v for v in d)); return (math.asin(-d[1] / l), math.atan2(d[0], d[2]), 0), l
    prev = None
    for i in range(NECK + BODY - 1, -1, -1):
        r, l = aim(p[i], p[i + 1])
        if prev is not None and math.cos(r[1] - prev) < 0: r = (math.pi - r[0], r[1] + math.pi, 0)   # 목이 뒤로 넘어가도 등과 배가 뒤집히지 않게
        prev = r[1]; g = (girth(i) + girth(i + 1)) / 2; P["seg%d" % i] = {"pos": p[i], "abs": r, "scale": (g, g, l / SEG)}
    r, _ = aim(p[-2], p[-1]); P["tail"] = {"pos": p[-1], "abs": r, "scale": (.7, .7, .9)}; P["head"] = {"pos": (p[0][0], p[0][1] + 3.5, p[0][2]), "abs": (head[0], head[1], 0)}; P["jaw"] = {"rot": (jaw, 0, 0)}; return P
if __name__ == "__main__":
    m = build(); print(m.used, "/", m.th)
    sheet([render(m, pose(), 40, 14, 6.2, (1150, 800), (0, 0, 60)), render(m, pose(), 32, 6, 17, (850, 800), (0, -22, -22))], "/tmp/m/jorm.png")
