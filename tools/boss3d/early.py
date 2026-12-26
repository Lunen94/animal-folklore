"""초반 몹 새 모델 (2026-12-27): 우피르·강시·레드캡·추파카브라. 사람 모습의 뼈대 이름은 client/geo/Human 과 같다."""
from rig import *
from beasts import V3
from humans import claw_y
from folk import nob
import sys

def legs(m, w, mat_t, mat_s, l1=5.4, l2=4.6, y=.4, x=2.0):
    for s, sd in ((-1, "right"), (1, "left")):
        m.add(sd + "_leg", "hips", (s * x, y, 0), (0, 0, 0), (-w, -.6, -w - .1, 2 * w, l1 + 1, 2 * w + .2, mat_t(s)))
        m.add(sd + "_shin", sd + "_leg", (0, l1, 0), (0, 0, 0), (-w + .15, -.4, -w + .05, 2 * w - .3, l2 + .7, 2 * w - .1, mat_s(s)))
def skinm(c, lo, vein, seed=0):
    """죽은 살: 얼룩과 핏줄."""
    def f(F):
        n = fbm(F.x * .7, F.y * .7, F.z * .7, seed); c1 = mix(lo, c, np.clip(.2 + 1.1 * n, 0, 1)); v = np.abs(noise(F.x * 1.1 + 3, F.y * .8, F.z * 1.1, seed + 3) - .5) < .035; c1 = np.where((v & (n < .6))[..., None], mix(c1, vein, .55), c1); return rim(F, c1 * (1.06 - .18 * F.v if F.side else np.ones_like(F.u))[..., None], 1.06, .82)
    return f

# ================================================================= 우피르
def upir():
    m = Model("upir", "Upir", 256, 256); SK, SKD, VN = col("c2b6bc"), col("8a7a86"), col("6a3c58"); CO = V3("2c1c2a", "120a14", "4e3448"); LI = V3("6a1420", "34080e", "9c2a34"); WM = (col("5a2432"), col("24101c"), col("140a10")); GO = V3("b08a48", "f0d49a", "6a4c20"); NA = claw_y(col("4a3a3e"), col("120c0e"))
    co = lambda s, rag=0.0, tr=True: cloth(CO[0], CO[1], CO[2], 2.4, LI[0] if tr else None, .45, None, s, rag); sk = lambda s=0: skinm(SK, SKD, VN, s)
    face = hface(SK, col("2a1a20"), col("ff2a1c"), col("5a1018"), 1.0, 1.0, None, None, 7.6, sclera=col("1c0a0e"), eyeglow=1.0, seed=3)
    def maw(F): c = np.zeros(F.u.shape + (3,)) + col("2c060a"); return np.where(((F.i % 4 < 2) & (F.v < .35))[..., None], col("ece4d0"), c)
    m.add("hips", None, (0, 12, 0), (0, 0, 0), (-3.5, -1.4, -2, 7, 2.6, 4, co(1, 0, False)))
    m.add("waist", "hips", (0, -1, 0), (0, 0, 0), (-3.5, -4.2, -2, 7, 4.8, 4, co(2, 0, False)), (-1.5, -4.2, -2.25, 3, 4.6, .5, cloth(LI[0], LI[1], LI[2], 1.6, None, .5, None, 3)), (-3.7, -.8, -2.2, 7.4, 1.1, 4.4, metal(CO[1], GO[0], CO[1], GO[2], 3)))
    m.add("chest", "waist", (0, -3.8, 0), (0, 0, 0), (-4.2, -6.4, -2.3, 8.4, 7, 4.6, co(4, 0, False)), (-1.7, -6, -2.55, 3.4, 6.4, .5, cloth(col("d8d0c8"), col("8c8088"), col("f4f0ea"), 1.1, None, .5, None, 5)), (-5.1, -6.7, -2.6, 2.4, 2, 5.2, co(6)), (2.7, -6.7, -2.6, 2.4, 2, 5.2, co(7)))
    m.add("medal", "chest", (0, -3.6, -2.7), (0, 0, 0), (-1, 0, -.4, 2, 2, .5, lambda F: (lambda r: (setattr(F, "glow", np.where(r < .5, .9, 0)), np.where((r < .5)[..., None], col("ff3a2a"), GO[0] * (1.2 - .4 * r)[..., None]))[1])(np.hypot((F.u - .5) * 2, (F.v - .5) * 2))))
    # 머리: 길쭉한 얼굴, 벗어진 이마의 뾰족한 머리선, 귀
    m.add("head", "chest", (0, -6.2, -.4), (0, 0, 0), (-1.5, -.8, -1.4, 3, 2, 2.8, sk(8)), (-3.8, -8.6, -3.6, 7.6, 8, 7.2, face), (-2.6, -1.4, -3.75, 5.2, 1.6, 3.4, sk(9)))
    m.add("jaw", "head", (0, -1.4, -3.3), (.08, 0, 0), (-1.7, -.5, -.75, 3.4, 1.1, 2, maw), (-1.5, .5, -.8, 3, .7, 2, sk(10)))
    for s in (-1, 1): m.add("fang_%d" % (s + 1), "head", (s * 1.15, -1.7, -3.9), (0, 0, 0), (-.3, 0, -.3, .6, 1.7, .6, bone(col("f4ecd8"), col("b0a48c"), None, False, 2)))
    m.add("nose", "head", (0, -4.2, -3.5), (.1, 0, 0), (-.55, -1, -1, 1.1, 2.4, 1.2, sk(11)))
    hr = lambda s, r: nob(hair(col("1a1216"), col("080508"), col("4a3a48"), s, r))
    m.add("scalp", "head", (0, -8.4, 0), (0, 0, 0), (-4.1, -.7, -2.6, 8.2, 2.2, 6.6, hr(12, .6)), (-.9, -.5, -3.9, 1.8, 1.8, 1.6, hr(13, .9)), (-4.05, .8, .2, 8.1, 5.4, 3.7, hr(14, 1.2)))
    m.add("hairb0", "head", (0, -3.6, 3.4), (.1, 0, 0), (-3.6, 0, -.5, 7.2, 5.4, 1.1, hr(15, 0))); m.add("hairb1", "hairb0", (0, 5.2, 0), (0, 0, 0), (-3.2, 0, -.45, 6.4, 5, .95, hr(16, 3)))
    for s, n in ((-1, "r"), (1, "l")):
        X = lambda w: 0 if s > 0 else -w
        m.add("ear_" + n, "head", (s * 3.6, -4.4, .2), (0, s * -.5, s * -.45), (X(3.6), -1.1, -.35, 3.6, 2.1, .8, sk(17)), (X(1.6) + s * 3.2, -1, -.25, 1.6, 1.1, .6, sk(18)))
        # 세운 깃
        m.add("coll_" + n, "chest", (s * 2.6, -6.2, -.4), (.05, s * -.5, s * .24), (-1.9, -5, -.4, 3.8, 5.4, .8, lambda F, s=s: (co(19) if F.name != ("north") else cloth(LI[0], LI[1], LI[2], 1.4, None, .5, None, 20))(F)))
    m.add("coll_b", "chest", (0, -6.2, 2), (-.14, 0, 0), (-3.4, -5.4, -.4, 6.8, 5.8, .8, co(21)))
    # 날개: 세 마디. 막은 납작한 판 (x 바깥, z 아래로 드리움)
    for s, n in ((-1, "r"), (1, "l")):
        X = lambda w: 0 if s > 0 else -w; arm = lambda k: pelt(CO[1] * 1.5, CO[1], col("6a4a5c"), k)
        m.add("wing_" + n, "chest", (s * 1.8, -4.8, 2.3), (-1.42, s * -.62, s * -.62), (X(8), -.6, -.7, 8, 1.2, 1.4, arm(22)), (X(8), -.05, .4, 8, .1, 11, wing_mem(*WM, 3, s)))
        m.add("wing1_" + n, "wing_" + n, (s * 7.8, 0, 0), (0, s * -.75, 0), (X(10), -.5, -.55, 10, 1, 1.1, arm(23)), (X(10), -.04, .3, 10, .1, 12, wing_mem(col("64283a"), WM[1], WM[2], 4, s)))
        m.add("wing2_" + n, "wing1_" + n, (s * 9.8, 0, 0), (0, s * -.7, 0), (X(8), -.35, -.4, 8, .7, .8, arm(24)), (X(8), -.03, .2, 8, .1, 10, wing_mem(col("70303e"), col("30141e"), WM[2], 5, s)))
        m.add("c_w" + n, "wing1_" + n, (0, 0, -.4), (0, 0, 0), (-.35, -.35, -2.6, .7, .7, 2.8, claw(col("5a4a4c"), col("e0d4c0"))))
    # 외투 자락: 앞은 벌어지고 뒤는 길게 찢겼다
    for s, n in ((-1, "r"), (1, "l")): m.add("coat_" + n, "hips", (s * 2.6, 0, 0), (0, 0, s * -.1), (-1.1, 0, -2.4, 2.4, 8.6, 4.8, nob(co(25 + s, 2.4))))
    p, at = "hips", (0, -.4, 2)
    for i in range(3): m.add("cape%d" % i, p, at, ((.08, 0, 0)[i], 0, 0), (-3.7 - .2 * i, 0, -.4, 7.4 + .4 * i, 4.2, .8, nob(co(28 + i, 3.0 if i == 2 else 0, i == 2)))); p, at = "cape%d" % i, (0, 4, 0)
    legs(m, 1.45, lambda s: cloth(col("241a22"), col("100a10"), col("40303c"), 1.8, None, .5, None, 32), lambda s: metal(col("1e1618"), col("5a4a4c"), col("0a0608"), None, 33, .4), x=1.8)
    for s, sd, n in ((-1, "right", "r"), (1, "left", "l")):
        m.add(sd + "_foot", sd + "_shin", (0, 4.6, 0), (0, 0, 0), (-1.55, -.5, -1.6, 3.1, 2.1, 3.3, metal(col("1e1618"), col("5a4a4c"), col("0a0608"), None, 34, .4)), (-1.35, .3, -3.9, 2.7, 1.3, 2.5, metal(col("1e1618"), col("5a4a4c"), col("0a0608"), None, 35, .4)))
        m.add(sd + "_arm", "chest", (s * 4.8, -5.2, 0), (0, 0, 0), (-1.5, -1.3, -1.6, 3, 6.6, 3.2, co(36, 0, False)))
        m.add(sd + "_fore", sd + "_arm", (0, 5, 0), (0, 0, 0), (-1.05, -.3, -1.1, 2.1, 5.8, 2.2, sk(37)), (-1.8, -.6, -1.9, 3.6, 4.8, 3.8, nob(co(38, 1.4))))
        m.add(sd + "_hand", sd + "_fore", (0, 5.3, 0), (0, 0, 0), (-.8, 0, -1.4, 1.6, 2.2, 2.8, sk(39)))
        for k in range(4): a = k - 1.5; m.add("fing%d%s" % (k, n), sd + "_hand", (0, 2, a * .75), (a * .12, 0, s * .08), (-.35, 0, -.33, .7, 2.4, .66, sk(40))); m.add("c_h%d%s" % (k, n), "fing%d%s" % (k, n), (0, 2.2, 0), (0, 0, s * .25), (-.25, 0, -.25, .5, 2.2, .5, NA))
        m.add("c_t" + n, sd + "_hand", (s * -.5, .5, -1.3), (-.5, 0, s * .4), (-.3, 0, -.3, .6, 2.4, .6, NA))
    m.paint(); return m

# ================================================================= 강시
def jiangshi():
    m = Model("jiangshi", "Jiangshi", 256, 256); SK, SKD, VN = col("9db09c"), col("5e7464"), col("3e5a4c"); RO = V3("1f2c5c", "0d1430", "3c5096"); GO = V3("c89a3c", "f4d88a", "74541c"); RE = V3("b02820", "5c100e", "e0604a"); BK = V3("26222a", "100e14", "4a444e"); WH = V3("d8d4c4", "9a9684", "f6f4ea")
    sk = lambda s=0: skinm(SK, SKD, VN, s)
    def silk(s, rag=0.0, hem=False):
        g = cloth(RO[0], RO[1], RO[2], 2.6, GO[0], .5, None, s, rag)
        def f(F):
            c = g(F)
            if F.side:      # 구름무늬 비단, 아랫단은 물결과 무지개 줄
                a = (F.i + (F.j // 10 % 2) * 6) % 12 - 5.5; b = F.j % 10 - 4.5; r = np.hypot(a / 1.4, b); c = np.where(((r > 2.1) & (r < 2.9))[..., None], mix(c, RO[2], .55), c)
                if hem: yb = (1 - F.v) * F.H / K; w = yb + .5 * np.sin(F.x * 2.2 if F.name in ("north", "south") else F.z * 2.2); k = np.floor(w / .55).astype(int); st = (w > .5) & (w < 2.7); pal = np.array([col("d8e0e8"), col("3a7a9c"), col("c84a34"), col("d8e0e8"), col("2c5a8c"), col("c89a3c")]); c = np.where(st[..., None], pal[np.clip(k, 0, 5)] * (.8 + .25 * fbm(F.x, F.y, F.z, s))[..., None], c)
            return c
        return nob(f) if rag or hem else f
    def face(F):
        c = hface(SK, col("2a3430"), col("f0f4c8"), col("3a2c34"), 1.0, .2, None, None, 7.8, sclera=col("10181a"), eyeglow=.9, seed=5)(F)
        if F.name == "north":       # 볼의 연지, 꿰맨 입
            b = F.box; x = np.abs(F.x - b[0] - b[3] / 2); y = F.y - b[1]; st = (np.abs(y - 6.55) < .16) & (x < 2.3); ti = (np.abs((x * 1.6) % 1 - .5) < .16) & (np.abs(y - 6.55) < .6) & (x < 2.3); c = np.where((st | ti)[..., None], col("1c1416"), c)
        return c
    def badge(F):                   # 흉배: 금테 안의 학
        if F.name != "north": return np.zeros(F.u.shape + (3,)) + GO[2]
        x = (F.u - .5) * 2; y = (F.v - .5) * 2; e = np.maximum(np.abs(x), np.abs(y)); c = mix(col("16305a"), col("2a5a84"), fbm(F.x * 1.2, F.y * 1.2, F.z, 3)); wv = y > .45 + .12 * np.sin(x * 9); c = np.where(wv[..., None], np.where(((F.i + F.j) % 5 < 2)[..., None], col("d8e8f0"), col("3a8ab0")), c)
        bird = (np.hypot(x / .34, (y + .02) / .2) < 1) | ((np.abs(x + .3 + (y + .3) * .5) < .09) & (y < -.05) & (y > -.6)) | ((np.abs(y + .18 + np.abs(x - .1) * -.5) < .1) & (np.abs(x - .1) < .6)); c = np.where(bird[..., None], col("f4f4f0"), c); c = np.where((np.hypot(x + .02, y + .62) < .12)[..., None], col("d83a2a"), c)
        return np.where((e > .8)[..., None], np.where(((F.i + F.j) % 4 < 2)[..., None], GO[1], GO[0]), c)
    def paper(F):                   # 부적
        x, y = F.i - F.W / 2 + .5, F.j; ax = np.abs(x); c = np.zeros(F.u.shape + (3,)) + col("ecd070"); c = c * (.9 + .16 * fbm(F.x * 2, F.y * 2, F.z, 3))[..., None]; r = ((y > 1) & (y < 4) & (ax < 3)) | ((ax < 1) & (y > 3) & (y < F.H - 3)) | ((y % 5 == 1) & (y > 6) & (ax < 4)) | ((np.abs(ax - 3.5) < .8) & (y > 10) & (y < 17)) | ((np.abs(x - 2.6 * np.sin(y * .9)) < 1) & (y > F.H - 9))
        return np.where((r & (min(F.W, F.H) > 3))[..., None], col("b01a16"), c)
    bk = lambda s, r=0.0: cloth(BK[0], BK[1], BK[2], 1.8, None, .5, None, s, r)
    m.add("hips", None, (0, 12, 0), (0, 0, 0), (-3.7, -1.4, -2.2, 7.4, 2.8, 4.4, silk(1)))
    m.add("waist", "hips", (0, -1, 0), (0, 0, 0), (-3.9, -4.2, -2.3, 7.8, 4.8, 4.6, silk(2)))
    m.add("chest", "waist", (0, -3.8, 0), (0, 0, 0), (-4.4, -6.6, -2.5, 8.8, 7.2, 5, silk(3)), (-2.6, -4.6, -2.85, 5.2, 5.2, .5, badge), (-2.6, -4.6, 2.35, 5.2, 5.2, .5, lambda F: badge(F) if F.name != "south" else GO[2] * np.ones(F.u.shape + (1,))), (-2.7, -7.2, -2.2, 5.4, 1.4, 4.4, bk(5)))
    bead = lambda F: rim(F, np.where(((F.i // 3) % 5 == 0)[..., None], col("c83a28"), np.where(((F.i // 3) % 2 == 0)[..., None], col("8a5a30"), col("4a2c18"))) * (1.15 - .35 * F.v)[..., None], 1.1, .8)
    for s, n in ((-1, "r"), (1, "l")): m.add("bead_" + n, "chest", (s * 2.6, -6.4, -2.9), (-.03, 0, s * .16), (-.35, 0, -.4, .7, 7.2, .7, lambda F: rim(F, np.where(((F.j // 3) % 5 == 0)[..., None], col("c83a28"), np.where(((F.j // 3) % 2 == 0)[..., None], col("9a6a3c"), col("4a2c18"))), 1.1, .8)))
    m.add("head", "chest", (0, -6.6, -.3), (0, 0, 0), (-1.5, -.8, -1.4, 3, 2, 2.8, sk(8)), (-3.9, -8.4, -3.8, 7.8, 8, 7.6, face), (-4.05, -5.4, .2, 8.1, 4.4, 3.8, hair(col("1c1a1c"), col("0a090a"), col("444048"), 9, .5)))
    m.add("jaw", "head", (0, -1, -3.7), (0, 0, 0), (-1.4, 0, -.3, 2.8, 1, 1.4, sk(10)))
    # 관모: 치켜든 챙, 붉은 술, 구슬과 공작 깃
    m.add("hat", "head", (0, -7.6, 0), (-.06, 0, 0), (-5.4, -1.2, -5.4, 10.8, 1.2, 10.8, bk(11)), (-5.8, -2.8, -5.8, 11.6, 1.7, 1, bk(12)), (-5.8, -2.8, 4.8, 11.6, 1.7, 1, bk(13)), (-5.8, -2.8, -5.8, 1, 1.7, 11.6, bk(14)), (4.8, -2.8, -5.8, 1, 1.7, 11.6, bk(15)), (-3.9, -4, -3.9, 7.8, 3, 7.8, bk(16)))
    red = lambda s, r=0.0: hair(RE[0], RE[1], RE[2], s, r)
    m.add("tassel", "hat", (0, -4.2, 0), (0, 0, 0), (-3.3, -1.2, -3.3, 6.6, 1.4, 6.6, red(17)), (-4.2, -.3, -4.2, 8.4, 2.6, 8.4, nob(red(18, 1.4))), (-.8, -2.2, -.8, 1.6, 1.2, 1.6, metal(GO[0], GO[1], GO[2], None, 3)), (-.65, -3.5, -.65, 1.3, 1.4, 1.3, lambda F: (setattr(F, "glow", np.full(F.u.shape, .5)), solid(col("4ac0a8"), .2)(F))[1]))
    m.add("plume", "hat", (0, -4.6, 2.6), (.75, 0, 0), (-.8, -.1, 0, 1.6, .25, 9, lambda F: (lambda t, x: np.where((np.hypot(x * .8, (t - .82) * 6) < .7)[..., None], np.where((np.hypot(x * .8, (t - .82) * 6) < .35)[..., None], col("142a6a"), col("2ab8b0")), np.where((np.abs(x) < .2)[..., None], col("d8c890"), mix(col("1c5a3a"), col("4a9a5a"), hsh(F.i, F.j // 2, F.i * 0)))))((F.z - F.box[2]) / F.box[5], (F.x - F.box[0] - .8) / .8)))
    m.add("paper", "hat", (1.3, -1.3, -5.7), (.1, 0, -.05), (-1.4, 0, -.1, 2.8, 8.4, .12, paper))
    p, at = "head", (0, -2.4, 3.9)
    for i in range(3): m.add("braid%d" % i, p, at, ((.12, 0, 0)[i], 0, 0), (-.75 + .1 * i, 0, -.6, 1.5 - .2 * i, 4.4, 1.2, lambda F: rim(F, np.where((((F.j + np.abs(F.i - F.W // 2)) // 3) % 2 == 0)[..., None], col("2a262a"), col("0e0c10")), 1.1, .8)), *(((-.9, 4, -.7, 1.8, 1.4, 1.4, red(20, .8)),) if i == 2 else ())); p, at = "braid%d" % i, (0, 4.2, 0)
    # 관복 자락: 앞뒤와 옆이 트여 뛸 때 펄럭인다
    m.add("skirtf", "hips", (0, .6, -2.1), (-.04, 0, 0), (-3.9, 0, -.4, 7.8, 8.8, .9, silk(21, 0, True))); m.add("skirtb", "hips", (0, .6, 2.1), (.05, 0, 0), (-3.9, 0, -.4, 7.8, 8.8, .9, silk(22, 0, True)))
    for s, n in ((-1, "r"), (1, "l")): m.add("skirts_" + n, "hips", (s * 3.5, .6, 0), (0, 0, s * -.07), (-.45, 0, -2.3, .9, 8.6, 4.6, silk(23 + s, 0, True)))
    legs(m, 1.45, lambda s: bk(26), lambda s: bk(27), x=1.9)
    for s, sd, n in ((-1, "right", "r"), (1, "left", "l")):
        m.add(sd + "_foot", sd + "_shin", (0, 4.6, 0), (0, 0, 0), (-1.7, -.7, -1.8, 3.4, 1.8, 3.7, bk(28)), (-1.55, -.2, -3.7, 3.1, 1.3, 2.1, bk(29)), (-1.75, 1, -3.8, 3.5, .7, 5.8, cloth(WH[0], WH[1], WH[2], 1.4, None, .5, None, 30)))
        m.add(sd + "_arm", "chest", (s * 5, -5, 0), (0, 0, 0), (-1.8, -1.6, -1.9, 3.6, 6.8, 3.8, silk(31)))
        m.add(sd + "_fore", sd + "_arm", (0, 4.8, 0), (0, 0, 0), (-1.1, 2, -1.1, 2.2, 3.8, 2.2, sk(32)), (-2.1, -.4, -2.2, 4.2, 4.4, 4.4, silk(33)), (-2.35, 3.2, -2.45, 4.7, 2, 4.9, nob(cloth(WH[0], WH[1], WH[2], 1.6, GO[0], .4, None, 34))))
        m.add(sd + "_hand", sd + "_fore", (0, 5.3, 0), (0, 0, 0), (-.8, 0, -1.5, 1.6, 2.2, 3, sk(35)))
        for k in range(4): a = k - 1.5; m.add("fing%d%s" % (k, n), sd + "_hand", (0, 2, a * .78), (a * .08, 0, s * .1), (-.35, 0, -.34, .7, 2, .68, sk(36))); m.add("c_h%d%s" % (k, n), "fing%d%s" % (k, n), (0, 1.8, 0), (0, 0, s * .12), (-.22, 0, -.22, .44, 2.8, .44, claw_y(col("8a8a6c"), col("e4dcae"))))
        m.add("c_t" + n, sd + "_hand", (0, .6, -1.5), (-.4, 0, 0), (-.3, 0, -.3, .6, 2.4, .6, claw_y(col("8a8a6c"), col("e4dcae"))))
    m.paint(); return m

# ================================================================= 레드캡
def redcap(dry=False):
    m = Model("redcap_dry" if dry else "redcap", "Redcap", 256, 256); SK, SKD, VN = col("b08a74"), col("745044"), col("5c2c2c"); CP = V3("7a4a3c", "3e241e", "a06e58") if dry else V3("b01410", "4e0506", "ea3a2a"); TU = V3("5c4632", "30241a", "866a4c"); LE = V3("4a3222", "281a10", "7a563a"); IR = V3("7c828c", "d0d8e0", "3c4048"); BE = V3("d0cabc", "8a8272", "f6f2e6"); BL = col("8a0c0c")
    sk = lambda s=0: skinm(SK, SKD, VN, s); tu = lambda s, r=0.0: cloth(TU[0], TU[1], TU[2], 1.9, None, .5, None, s, r); br = lambda s, r=1.2: nob(hair(BE[0], BE[1], BE[2], s, r)); ir = lambda s: metal(IR[0], IR[1], IR[2], None, s, 1.0)
    def capm(s, drip=0.0):
        g = cloth(CP[0], CP[1], CP[2], 2.2, None, .5, None, s, drip)
        def f(F):
            c = g(F)
            if not dry and F.side: w = noise(F.x * 1.6 + F.z * 1.6 + 4, F.y * .25, F.y * 0, s); c = np.where((w > .62)[..., None], mix(c, col("3a0204"), .6), c); c = np.where(((w > .56) & (w < .6))[..., None], CP[2], c)
            return c
        return nob(f) if drip else f
    face = hface(SK, BE[1], col("ff3418"), col("4a1414"), 1.2, 1.0, None, None, 8.4, sclera=col("f0d8a0"), eyeglow=1.0, seed=7)
    def grin(F): t = (F.i % 5); c = np.where((t < 4)[..., None], col("e0d0a0") * (1.1 - .5 * F.v)[..., None], col("2a0a08")); return c if F.name == "north" else np.zeros(F.u.shape + (3,)) + col("2a0a08")
    m.add("hips", None, (0, 13, 0), (0, 0, 0), (-3.2, -1.4, -2.2, 6.4, 2.8, 4.4, tu(1)))
    m.add("waist", "hips", (0, -1, 0), (0, 0, 0), (-3.3, -3.6, -2.2, 6.6, 4.2, 4.4, tu(2)), (-3.6, -1.1, -2.5, 7.2, 1.4, 5, metal(LE[0], LE[2], LE[1], None, 3, .6)), (-1.2, -1.5, -2.9, 2.4, 2.2, .7, ir(4)))
    m.add("chest", "waist", (0, -3.2, 0), (0, 0, 0), (-4, -5.4, -2.5, 8, 6, 5, tu(5)), (-3.4, -4.6, 1.8, 6.8, 5, 1.8, tu(6)), (-4.9, -5.9, -2.8, 9.8, 2.4, 5.6, nob(pelt(col("4c3c30"), col("261c16"), col("786454"), 7, tip=.8))))
    m.add("head", "chest", (0, -4.6, -1.8), (0, 0, 0), (-4.2, -7.4, -4, 8.4, 7.6, 7.6, face), (-3.4, -1.2, -4.15, 6.8, 1.7, 3, sk(8)), (-2.4, -1.9, -4.3, 4.8, 1.05, .6, grin))
    m.add("nose", "head", (0, -4.4, -3.9), (.2, 0, 0), (-.8, -.9, -1.6, 1.6, 1.8, 2, sk(9)), (-1.05, -.2, -3.2, 2.1, 2, 2, sk(10))); m.add("nosetip", "nose", (0, 1.2, -2.6), (.7, 0, 0), (-.75, -.4, -1.6, 1.5, 1.4, 2, sk(11)))
    m.add("browb", "head", (0, -5.6, -4), (0, 0, 0), (-3.6, -.6, -.8, 3, 1.1, 1.2, br(12, .4)), (.6, -.6, -.8, 3, 1.1, 1.2, br(13, .4)))
    m.add("beard0", "head", (0, -.3, -3.2), (-.12, 0, 0), (-3.3, 0, -.8, 6.6, 4.4, 1.7, br(14, 0))); m.add("beard1", "beard0", (0, 4.2, 0), (0, 0, 0), (-2.4, 0, -.7, 4.8, 4.2, 1.4, br(15, 2.4)))
    for s, n in ((-1, "r"), (1, "l")):
        X = lambda w: 0 if s > 0 else -w
        m.add("ear_" + n, "head", (s * 4, -3.8, .2), (0, s * -.5, s * -.2), (X(4.2), -1.3, -.4, 4.2, 2.4, .9, sk(16)), (X(2.4) + s * 3.8, -1.1, -.3, 2.4, 1.3, .7, sk(17)))
        m.add("hairs_" + n, "head", (s * 4, -5.4, .6), (0, 0, s * -.14), (-.6, 0, -1.6, 1.2, 8.6, 4.2, br(18 + s, 2.4)))
    m.add("hairb", "head", (0, -5, 3.4), (.14, 0, 0), (-3.8, 0, -.6, 7.6, 8.6, 1.3, br(21, 2.6)))
    # 피에 젖은 모자
    m.add("cap", "head", (0, -6.2, -.2), (-.05, 0, 0), (-4.7, -2.4, -4.5, 9.4, 2.8, 8.8, capm(22, 0)), (-4.95, -.6, -4.75, 9.9, 2.4, 9.3, capm(23, 1.7)), (-4, -4.3, -3.6, 8, 2.2, 7.2, capm(24)))
    p, at = "cap", (0, -4.1, .4)
    for i, (w, l, r) in enumerate(((6.2, 2.8, -.42), (4.6, 2.8, -.62), (3, 3.4, -.8))): m.add("tip%d" % i, p, at, (r, 0, .08), (-w / 2, -l, -w / 2, w, l + .5, w, capm(25 + i))); p, at = "tip%d" % i, (0, -l + .25, 0)
    if not dry: m.add("drop", "tip2", (0, -3.3, 0), (0, 0, 0), (-.5, -1.4, -.5, 1, 1.6, 1, solid(col("8a0608"), .2)))
    else: m.add("drop", "tip2", (0, -3.3, 0), (0, 0, 0), (-.5, -.3, -.5, 1, .5, 1, solid(CP[1], .2)))
    m.add("skirtf", "hips", (0, .8, -2.1), (-.05, 0, 0), (-3.3, 0, -.4, 6.6, 4.2, .8, nob(tu(30, 1.8)))); m.add("skirtb", "hips", (0, .8, 2.1), (.08, 0, 0), (-3.3, 0, -.4, 6.6, 4.6, .8, nob(tu(31, 1.8))))
    legs(m, 1.2, lambda s: cloth(col("3c3430"), col("201a18"), col("5e544c"), 1.5, None, .5, None, 32), lambda s: ir(33), 4.8, 4, .5, 1.8)
    for s, sd, n in ((-1, "right", "r"), (1, "left", "l")):     # 쇠장화
        m.add(sd + "_foot", sd + "_shin", (0, 4, 0), (0, 0, 0), (-1.7, -1.8, -1.8, 3.4, 1.2, 3.6, ir(34)), (-1.6, -.8, -1.7, 3.2, 2.5, 3.6, ir(35)), (-1.75, 0, -4.2, 3.5, 1.7, 2.8, ir(36)))
        m.add("spk_f" + n, sd + "_foot", (0, .8, -4), (0, 0, 0), (-.5, -.5, -1.7, 1, 1, 1.9, claw(IR[0], IR[1])))
        m.add(sd + "_arm", "chest", (s * 4.6, -4.2, 0), (0, 0, 0), (-1.4, -1.3, -1.5, 2.8, 6.2, 3, tu(37)))
        m.add(sd + "_fore", sd + "_arm", (0, 4.6, 0), (0, 0, 0), (-1, -.4, -1, 2, 6, 2, sk(38)), (-1.6, -.6, -1.7, 3.2, 2.6, 3.4, nob(tu(39, 1))), (-1.2, 3.4, -1.25, 2.4, 1.6, 2.5, metal(LE[0], LE[2], LE[1], None, 40, .6)))
        m.add(sd + "_hand", sd + "_fore", (0, 5.4, 0), (0, 0, 0), (-1.05, 0, -1.4, 2.1, 2.2, 2.8, sk(41)))
        for k in range(3): a = k - 1; m.add("fing%d%s" % (k, n), sd + "_hand", (0, 2, a * .85), (a * .1, 0, s * .3), (-.38, 0, -.38, .76, 1.5, .76, sk(42))); m.add("c_h%d%s" % (k, n), "fing%d%s" % (k, n), (0, 1.3, 0), (0, 0, s * .4), (-.28, 0, -.28, .56, 1.6, .56, claw_y(col("4a3a30"), col("16100c"))))
    # 미늘창: 자루는 위아래로, 날에는 피가 묻었다
    def blade(F): c = metal(IR[0], IR[1], IR[2], None, 43, 1.0)(F); n = noise(F.x * 1.4, F.y * .9, F.z * 1.4, 9); return np.where((n > .6)[..., None], mix(c, BL, .85), c)
    m.add("pike", "right_hand", (0, 1.2, 0), (0, 0, 0), (-.6, -17, -.6, 1.2, 27, 1.2, lambda F: rim(F, mix(col("3e2814"), col("7a5430"), noise(F.x * 3, F.y * .6, F.z * 3, 3)), 1.15, .75)), (-.85, -17.4, -.85, 1.7, 2.6, 1.7, ir(44)), (-.45, -24, -1, .9, 7, 2, blade), (-.3, -26.4, -.55, .6, 2.6, 1.1, blade), (-.35, -18.2, -5, .7, 4.4, 4.4, blade), (-.3, -17.4, -6.2, .6, 2.8, 1.4, blade), (-.4, -16.6, .7, .8, 1, 3.2, blade))
    m.add("rag", "pike", (0, -14.6, 0), (0, 0, 0), (-.9, 0, -.9, 1.8, 1, 1.8, capm(45)), (-.1, .6, .5, .2, 5, 2, nob(capm(46, 2))))
    m.paint(); return m

# ================================================================= 추파카브라
def chupacabra():
    m = Model("chupacabra", "Chupacabra", 256, 128); SK = V3("6e7460", "3a4034", "9aa084"); BE = V3("b0a888", "7c745a", "d0c8a8"); SP = V3("4a3a34", "1e1614", "c8b89c"); NA = (col("3a302a"), col("120e0c"))
    def hide(s, belly=True, ribs=False):
        def f(F):
            n = fbm(F.x * .8, F.y * .8, F.z * .8, s); c = mix(SK[1], SK[0], np.clip(.1 + 1.3 * n, 0, 1)); cid, e = voronoi(F.x / 1.1 + 9, F.y / 1.1, F.z / 1.1, s + 4); c = c * (.86 + .22 * np.clip(e * 3, 0, 1))[..., None]; sp = noise(F.x * .55 + 7, F.y * .55, F.z * .55, s + 9) > .66; c = np.where((sp & (F.name != "bottom"))[..., None], c * .66, c); c = np.where((cid > .9)[..., None], SK[2], c)
            if belly: k = {"bottom": 1.0, "north": .0}.get(F.name, 0) * np.ones_like(F.u); k = np.where(F.side, np.clip((F.v - .62) * 3, 0, .9), k); c = mix(c, BE[0] * (.85 + .3 * n)[..., None], k)
            if ribs and F.name in ("east", "west"): r = np.abs((F.z * .8 + .35 * F.y) % 1.5 - .75) < .2; c = np.where((r & (F.v > .2) & (F.v < .85))[..., None], c * .68, c)
            return rim(F, c, 1.06, .8)
        return f
    quil = lambda: (lambda F: rim(F, mix(SP[0], SP[2], np.clip((1 - F.v if F.side else 0 * F.u + .5) * 1.1 - .1, 0, 1)), 1.1, .8))
    def maw(F): c = np.zeros(F.u.shape + (3,)) + col("5a141a"); return c
    # 앞으로 굽은 몸: 엉덩이가 축
    m.add("body", None, (0, 13.2, 2.4), (.62, 0, 0), (-2.9, -4.4, -2.5, 5.8, 5.4, 5.2, hide(1)), (-2.4, -1.6, -2.9, 4.8, 3, 1, hide(2)))
    m.add("chest", "body", (0, -4, 0), (.16, 0, 0), (-3.4, -6, -2.9, 6.8, 6.6, 5.8, hide(3, True, True)), (-2.6, -5, -3.3, 5.2, 4.6, .8, lambda F: BE[0] * (.8 + .3 * fbm(F.x, F.y, F.z, 5))[..., None]))
    m.add("neck", "chest", (0, -5.4, -.6), (.35, 0, 0), (-1.7, -3.6, -1.7, 3.4, 4.4, 3.6, hide(6)))
    m.add("head", "neck", (0, -3.2, -.4), (-1.1, 0, 0), (-3, -4.6, -3.4, 6, 5, 6, hide(7)), (-2.5, -5.4, -2.2, 5, 1.2, 4.6, hide(8, False)), (-2, -2.4, -6.6, 4, 2.2, 3.8, hide(9)), (-1.5, -2.7, -7.4, 3, 1.8, 1.4, hide(10)), (-1.7, -.35, -6.4, 3.4, .5, 3.4, maw))
    m.add("jaw", "head", (0, -.2, -2.8), (.16, 0, 0), (-1.8, 0, -3.9, 3.6, 1.2, 4.6, hide(11)), (-1.5, -.3, -3.7, 3, .4, 3.8, maw))
    for x, z, l, u in ((-1.35, -7, 2, 0), (1.35, -7, 2, 0), (-1.5, -5.2, 1.1, 0), (1.5, -5.2, 1.1, 0)): m.add("fang_%d%d" % (x > 0, z < -6), "head", (x, -.6, z), (0, 0, 0), (-.32, 0, -.32, .64, l, .64, bone(col("f0e8d0"), col("a89878"), None, False, 2)))
    for x in (-1.2, 1.2): m.add("lfang_%d" % (x > 0), "jaw", (x, .2, -3.5), (0, 0, 0), (-.28, -1.3, -.28, .56, 1.4, .56, bone(col("f0e8d0"), col("a89878"), None, True, 3)))
    for s, n in ((-1, "r"), (1, "l")):       # 치켜 올라간 커다란 붉은 눈
        m.add("eye_" + n, "head", (s * 2.3, -2.9, -3), (0, s * -.62, s * -.42), (-1.5, -1, -.7, 3, 2, 1.2, lambda F: (lambda r, g: (setattr(F, "glow", np.where(r < 1, 1.0, 0) * (F.side)), np.where((r < 1)[..., None], np.where((g < .5)[..., None], col("ffb070"), mix(col("ff3010"), col("8a0404"), np.clip(r, 0, 1))), col("20100e")))[1])(np.hypot((F.u - .5) * 2.05, (F.v - .5) * 2.05), np.hypot((F.u - .36) * 5, (F.v - .32) * 5))), (-1.7, -1.4, -.4, 3.4, .7, 1.3, hide(12, False)))
        m.add("ear_" + n, "head", (s * 2.6, -4.2, 1.2), (-.5, s * -.3, s * .5), (-.8, -3.4, -.3, 1.6, 3.8, .7, hide(13, False)), (-.4, -4.6, -.2, .8, 1.4, .5, hide(14, False)))
        # 앞발: 마르고 길다, 발톱 셋
        m.add("arm_" + n, "chest", (s * 3.3, -4.4, -1.2), (-1.2, 0, s * -.12), (-1.1, -1, -1.2, 2.2, 6.2, 2.4, hide(15, False))); m.add("fore_" + n, "arm_" + n, (0, 4.9, 0), (-.95, 0, 0), (-.85, -.4, -.9, 1.7, 5.4, 1.8, hide(16, False)))
        m.add("hand_" + n, "fore_" + n, (0, 4.8, 0), (.7, 0, 0), (-1.1, 0, -.8, 2.2, 1.6, 1.6, hide(17, False)))
        for k in range(3): a = k - 1; m.add("c_a%d%s" % (k, n), "hand_" + n, (a * .8, 1.3, -.2), (-.25, 0, a * -.22), (-.32, 0, -.32, .64, 3, .64, claw_y(*NA)))
        # 뒷다리: 캥거루처럼 꺾인 세 마디
        m.add("thigh_" + n, None, (s * 2.7, 13.4, 2.6), (-.62, s * -.12, 0), (-1.7, -1.6, -2, 3.4, 6.6, 4, hide(18, False))); m.add("shin_" + n, "thigh_" + n, (0, 4.4, -.4), (1.35, 0, 0), (-1.1, -.6, -1.1, 2.2, 6, 2.2, hide(19, False)))
        m.add("foot_" + n, "shin_" + n, (0, 5, 0), (-1.15, 0, 0), (-.9, -.5, -.9, 1.8, 4.2, 1.8, hide(20, False))); m.add("toe_" + n, "foot_" + n, (0, 3.3, 0), (.42, 0, 0), (-1.4, -.4, -2.6, 2.8, 1.2, 3.6, hide(21, False)))
        for k in range(3): a = k - 1; m.add("c_f%d%s" % (k, n), "toe_" + n, (a * .95, .2, -2.4), (.1, a * -.2, 0), (-.35, -.35, -2, .7, .8, 2.2, claw(*NA)))
    # 등줄기 가시: 마디마다 셋씩, 사냥할 때 곤두선다
    for i, (par, y, z, l) in enumerate((("head", -5.2, 1, 2.6), ("chest", -5.2, 2.6, 4.6), ("chest", -3.2, 2.8, 5.4), ("chest", -1.2, 2.8, 5), ("body", -2.8, 2.5, 4.4), ("body", -.8, 2.5, 3.4))):
        m.add("ridge%d" % i, par, (0, y, z), (-1.0 if i else -.5, 0, 0), (-.5, -l, -.5, 1, l + .6, 1, quil()))
        for s in (-1, 1): m.add("spk_%d%d" % (i, s + 1), "ridge%d" % i, (s * .9, .2, 0), (0, 0, s * .36), (-.38, -l * .72, -.38, .76, l * .72 + .5, .76, quil()))
    p, at, w = "body", (0, .2, 2.2), 3
    for i in range(4): w = (2.8, 2.2, 1.6, 1.1)[i]; m.add("tail%d" % i, p, at, ((-1.0, .16, .2, .24)[i], 0, 0), (-w / 2, -w / 2, 0, w, w, 4.2, hide(24 + i, False))); p, at = "tail%d" % i, (0, 0, 4)
    m.paint(); return m
ALL = dict(upir=upir, jiangshi=jiangshi, redcap=redcap, chupacabra=chupacabra)
def hpose(m, n):
    P = {"jiangshi": {"right_arm": {"rot": (-1.5, 0, 0)}, "left_arm": {"rot": (-1.5, 0, 0)}}, "redcap": {"waist": {"rot": (.3, 0, 0)}, "chest": {"rot": (.25, 0, 0)}, "head": {"rot": (-.5, 0, 0)}, "right_arm": {"rot": (-.7, 0, .15)}, "right_fore": {"rot": (-.7, 0, 0)}, "pike": {"rot": (.85, 0, -.15)}, "left_arm": {"rot": (-.3, 0, -.2)}, "left_fore": {"rot": (-.8, 0, 0)}},
         "upir": {"right_arm": {"rot": (-.5, 0, .25)}, "right_fore": {"rot": (-.9, 0, 0)}, "left_arm": {"rot": (-.2, 0, -.25)}, "left_fore": {"rot": (-.7, 0, 0)}}}
    return P.get(n, {})
if __name__ == "__main__":
    ims = []
    for n in sys.argv[2:] or list(ALL):
        m = ALL[n](); print(n, len(m.order), m.used, "/", m.th); a = dict(scale=13, size=(520, 560), center=(0, 6, 0) if n != "chupacabra" else (0, 12, 1))
        ims.append([render(m, hpose(m, n), yaw=y, pitch=p, **a) for y, p in ((30, 10), (0, 5), (90, 5), (205, 14))])
    o = Image.new("RGB", (520 * 4, 560 * len(ims)))
    for j, r in enumerate(ims):
        for i, im in enumerate(r): o.paste(im, (i * 520, j * 560))
    o.save(sys.argv[1])
