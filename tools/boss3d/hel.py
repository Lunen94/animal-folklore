"""헬: 반은 산 여인, 반은 서리 낀 주검인 저승의 여왕. 층층이 퍼지는 진홍 드레스, 검은 털 망토, 얼음 가지 관, 긴 은발, 푸른 넋불 지팡이."""
from lib import *
SK, SKD, SKL = col("ecc9b4"), col("b98a78"), col("fbe6d8"); DD, DDD, DDL, BONE = col("5f86a6"), col("2c4a66"), col("9cc6da"), col("c9d6da")
HR, HRD, HRL = col("cfd4e0"), col("8d94aa"), col("f6f8ff"); RED, REDD, REDL, GOLD = col("8e1626"), col("4a0a18"), col("c23040"), col("d8a83c"); ICE = (col("1c6fb0"), col("4fd0f0"), col("e4ffff")); BLK, BLKL = col("1d1720"), col("4a3e50")
def skin(F, dead):
    n = fbm(F.x * 1.2, F.y * 1.2, F.z * 1.2, 3); a = mix(SKD, SK, .7 + .5 * n); a = mix(a, SKL, np.clip(n * 1.6 - .9, 0, 1)); b = mix(DDD, DD, .35 + 1.0 * n); b = mix(b, DDL, np.clip(n * 2 - 1.15, 0, 1))
    vx = np.abs(np.sin(F.x * 1.7 + 1.6 * np.sin(F.y * .8) + F.z * 1.3)); vein = vx < .10; b = np.where(vein[..., None], col("20486c"), b); return np.where(dead[..., None], b, a)
def face(F):
    c = skin(F, F.x > .12 * np.sin(F.y * 2.1))
    if F.name != "north": return c * (1 - .12 * F.v)[..., None]
    x, y = (F.i - F.W / 2 + .5) / K, (F.j + .5) / K; ax = np.abs(x); L = x < 0; D = ~L
    c = c * (1.04 - .07 * (ax > 2.9) - .10 * (y > 7))[..., None]
    ck = L & (np.hypot((ax - 2.2) / 1.1, (y - 5) / .7) < 1); c = np.where(ck[..., None], mix(c, col("e08a86"), .35), c); hol = D & (np.hypot((ax - 2.3) / .95, (y - 5.4) / 1.3) < 1); c = np.where(hol[..., None], c * .62, c)
    br = (np.abs(y - (2.75 - .22 * (ax - 1) + .12 * (ax - 1.8) ** 2)) < .22) & (ax > .8) & (ax < 3.1); c = np.where(br[..., None], np.where(L[..., None], col("6e6470"), col("27405a")), c)
    ey, ex = (y - 3.95) / .58, (ax - 1.95) / 1.05; eye = (ex ** 2 + ey ** 2) < 1; sh = ((ax - 1.95) / 1.35) ** 2 + ((y - 3.9) / .95) ** 2 < 1; c = np.where(sh[..., None], np.where(L[..., None], mix(c, col("8a3a50"), .5), col("122436")), c)
    wh = eye & L; c = np.where(wh[..., None], col("f6f2f4"), c); ir = L & (np.hypot(ax - 1.95, (y - 3.95)) < .5) & eye; c = np.where(ir[..., None], col("6a3aa0"), c); c = np.where((ir & (np.abs(ax - 1.95) < .16) & (np.abs(y - 3.95) < .3))[..., None], col("1a0c2c"), c); c = np.where((L & eye & (np.abs(ax - 1.7) < .13) & (np.abs(y - 3.75) < .13))[..., None], col("ffffff"), c)
    lash = L & (np.abs(y - (3.36 + .28 * (ax - 1.95) ** 2 * .6)) < .2) & (ax > .85) & (ax < 3.3); c = np.where(lash[..., None], col("2a1a28"), c)
    gl = D & (np.hypot(ex, ey * 1.1) < .78); c = np.where(gl[..., None], ICE[1], c); c = np.where((D & (np.hypot(ax - 1.95, y - 3.95) < .28))[..., None], ICE[2], c); F.glow = np.where(gl, 1, 0)
    ns = (ax < .42) & (y > 3.4) & (y < 5.4); c = np.where((ns & L)[..., None], c * 1.05, c); c = np.where(((ax < .75) & (y > 5.15) & (y < 5.5))[..., None], c * .78, c); hole = D & (ax < .7) & (y > 4.5) & (y < 5.4) & (ax < (y - 4.3) * .75); c = np.where(hole[..., None], col("0c1826"), c)
    lip = L & (ax < 1.35) & (np.abs(y - 6.45) < .42 * (1 - (ax / 1.5) ** 2) + .1); c = np.where(lip[..., None], col("b41a34"), c); c = np.where((lip & (np.abs(y - 6.42) < .13))[..., None], col("5c0a1a"), c); c = np.where((lip & (np.abs(y - 6.7) < .13) & (np.abs(ax - .5) < .3))[..., None], col("e8607a"), c)
    gum = D & (ax < 2.5) & (np.abs(y - 6.45) < .72 - .1 * ax); c = np.where(gum[..., None], col("0e1c2a"), c); tooth = gum & ((F.i % 3) != 0) & (np.abs(y - 6.45) < .6 - .1 * ax) & (np.abs(y - 6.45) > .1); c = np.where(tooth[..., None], BONE, c)
    seam = np.abs(x - .12 * np.sin(y * 2.1)) < .14; return np.where(seam[..., None], mix(c, DDD, .45), c)
def bodice(F):
    b = cloth(RED, REDD, REDL, 1.6, None, seed=3)(F)
    if F.name == "north":
        x, y = (F.u - .5) * F.W / K, F.v * F.H / K; ax = np.abs(x); neck = y < 3.4 - ax * 1.05; b = np.where(neck[..., None], skin(F, x > 0), b); line = np.abs(y - (3.4 - ax * 1.05)) < .3; b = np.where((line & (ax < 3.4))[..., None], GOLD, b)
        lace = (ax < 1.1) & (y > 3.8); b = np.where(lace[..., None], REDD * .9, b); cr = lace & (np.minimum((y + ax) % 1.3, (y - ax) % 1.3) < .26); b = np.where(cr[..., None], GOLD, b)
    return rim(F, b, 1.05, .82)
def emb(period, h, seed=0):
    """끝단 위 금빛 룬·가지 무늬."""
    def f(F):
        ax = F.x if F.name in ("north", "south") else F.z; yb = (1 - F.v) * F.H / K; t = (ax - 4.3 + period * 5.5) % period - period / 2; at = np.abs(t); m = (at < .16) & (yb > 1.1) & (yb < h); m |= (np.abs(yb - (h * .55 + at)) < .17) & (at < 1); m |= (np.abs(yb - (h * .85 + at)) < .17) & (at < .7); m |= np.hypot(t, yb - h - .3) < .3
        return m & F.side, GOLD
    return f
def ghost(seed, up=True):
    b = flame(ICE[0], ICE[1], ICE[2], seed, up); return b
def ice(F):
    n = fbm(F.x * 1.1, F.y * .7, F.z * 1.1, 8); c = mix(ICE[0], ICE[1], n * 1.6 - .2); c = np.where((n > .62)[..., None], ICE[2], c); c = np.where((np.abs(F.u - F.v) < .06)[..., None], mix(c, ICE[2], .6), c); F.glow = np.full(F.u.shape, .75); return rim(F, c, 1.2, .8)
def tine(F):
    t = 1 - F.v if F.side else np.full(F.u.shape, 1. if F.name == "top" else 0.); c = mix(col("1c1a26"), col("3a4058"), noise(F.x * 3, F.y, F.z * 3, 2)); c = mix(c, ICE[1], t * 1.7 - .9); F.glow = np.clip(t * 1.6 - .8, 0, .9); return rim(F, c, 1.15, .8)
def build():
    m = Model("hel", "Hel", 256, 128); hr = lambda s, r=1.: hair(HR, HRD, HRL, s, r); fu = lambda s, t=.0: fur(col("2a222e"), col("100c14"), col("5c5064"), s, t)
    g = lambda s, h, rag=0.: cloth(RED, REDD, REDL, 1.9, GOLD, .55, col("5a1018"), s, rag, emb(8.6, h))
    sk = lambda dead: (lambda F: skin(F, np.full(F.u.shape, dead)) * (1.05 - .15 * F.v)[..., None])
    # 드레스: 허리에서 땅까지 네 층으로 퍼진다
    m.add("hips", None, (0, 9, 0), (0, 0, 0), (-3.6, -1, -2.4, 7.2, 3.4, 4.8, cloth(RED, REDD, REDL, 1.7, None, seed=1)))
    m.add("gown", "hips", (0, 1.6, 0), (0, 0, 0), (-4.4, 0, -3.1, 8.8, 5, 6.2, cloth(RED, REDD, REDL, 1.9, None, seed=5))); m.add("gown1", "gown", (0, 4, 0), (0, 0, 0), (-5.3, 0, -3.9, 10.6, 5.2, 7.8, cloth(RED, REDD, REDL, 2.1, None, seed=9)))
    m.add("gown2", "gown1", (0, 4.2, 0), (0, 0, 0), (-6.3, 0, -4.8, 12.6, 5.2, 9.8, g(13, 3.4)))
    bk = lambda sd, tr=None, e=None: cloth(BLK, col("0c0a10"), BLKL, 1.2, tr, .5, None, sd, 0, e)
    for t, (w, z, h, x) in enumerate(((3.0, -3.1, 4.2, 4.4), (3.8, -3.9, 4.4, 5.3), (4.6, -4.8, 5.2, 6.3))):   # 앞섶과 옆선의 검은 천: 층마다 겉에
        n = "gown" + ("" if t == 0 else str(t)); m.box(n, -w / 2, 0, z - .3, w, h, .4, bk(21 + t, GOLD if t == 2 else None, None))
        for q in (-1, 1): m.box(n, x - .1 if q > 0 else -x - .3, 0, -1.6 - .4 * t, .4, h, 3.2 + .8 * t, bk(24 + t, GOLD if t == 2 else None))
    m.add("train", "hips", (0, 1.5, 2.6), (.42, 0, 0), (-5, 0, 0, 10, 14.4, .5, g(17, 5, 1.0)))
    m.add("belt", "hips", (0, -1, 0), (0, 0, 0), (-3.8, -.8, -2.7, 7.6, 1.6, 5.4, metal(col("b8862c"), col("f4d070"), col("70480e"), None, 2)), (-1.1, -1.3, -3.1, 2.2, 2.6, .8, ice))
    # 몸통 · 목 · 어깨 털 망토
    m.add("chest", "hips", (0, -1.4, 0), (0, 0, 0), (-3.4, -4, -2.1, 6.8, 4.4, 4.2, cloth(RED, REDD, REDL, 1.6, None, seed=2)), (-4, -8.6, -2.5, 8, 5, 5, bodice), (-3.2, -5.2, -3.1, 2.9, 2.2, 1, cloth(RED, REDD, REDL, 1.6, None, seed=6)), (.3, -5.2, -3.1, 2.9, 2.2, 1, cloth(RED, REDD, REDL, 1.6, None, seed=7)))
    m.add("mantle", "chest", (0, -8.6, .3), (0, 0, 0), (-6.2, -.8, -2.9, 12.4, 2.8, 6.4, fu(3, 1.0)), (-5, -1.9, -1, 10, 2, 4.4, fu(5)))
    m.add("cape", "mantle", (0, 1, 3.2), (.13, 0, 0), (-6, 0, 0, 12, 21, .6, cloth(col("2a1420"), col("10080e"), col("4e2a3c"), 2.4, None, None, None, 31, 3.2)))
    m.add("collar", "mantle", (0, -1.4, 2.4), (-.32, 0, 0), (-4.4, -4.6, 0, 8.8, 5, .5, cloth(REDD, col("24060e"), RED, 1.5, None, seed=33)), (-4.4, -5.1, -.1, 8.8, .8, .7, metal(GOLD, col("f8dc88"), col("7a5210"), None, 4)))
    m.add("neck", "chest", (0, -8.4, -.2), (0, 0, 0), (-1.4, -2.6, -1.3, 2.8, 3.2, 2.8, lambda F: skin(F, F.x > 0) * .92), (-1.8, -1, -1.7, 3.6, .8, 3.6, metal(GOLD, col("f8dc88"), col("7a5210"), None, 5)))
    # 머리: 얼굴 · 은발 · 얼음 가지 관
    m.add("head", "neck", (0, -2.2, -.2), (0, 0, 0), (-4, -8, -4, 8, 8, 8, face), (-4.4, -8.5, -3.6, 8.8, 3, 8, hr(3, 0)), (-4.4, -8.5, -4.4, 8.8, 1.7, 1, hr(4, .8)))
    m.add("hair_b", "head", (0, -6.4, 3.8), (.06, 0, 0), (-4.7, 0, -.4, 9.4, 14, 1.6, hr(6, 2)), (-3.8, 1, .8, 7.6, 16.5, 1, hr(7, 3)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("lock_" + n, "head", (s * 4.1, -7, -3.2), (0, 0, -s * .02), (-.7, 0, -1, 1.4, 11.5, 1.6, hr(10 + s, 2)), (-.6, .4, .6, 1.2, 9.5, 5.6, hr(13 + s, 2)))
        m.add("lock1_" + n, "lock_" + n, (0, 10, -.2), (-.05, 0, s * .06), (-.55, 0, -.9, 1.1, 6, 1.2, hr(16 + s, 2)))
    m.add("crown", "head", (0, -7.4, -.4), (-.06, 0, 0), (-4.6, -.9, -4.4, 9.2, 1.5, 9, metal(col("2a2a38"), col("6a7088"), col("101018"), None, 6)), (-.9, -1.6, -4.9, 1.8, 2.6, .8, ice))
    for i in range(7):
        a = (i - 3) / 3; h = 6.6 - 3.0 * abs(a); x, z = 4.3 * math.sin(a * 1.45), -4.1 * math.cos(a * 1.45); m.add("tine%d" % i, "crown", (x, -.6, z), (.16 * math.cos(a * 1.4) * -1, 0, a * .5), (-.5, -h, -.5, 1, h, 1, tine))
        if i % 2 == 1:
            for s in (-1, 1): m.add("twig%d%s" % (i, "a" if s < 0 else "b"), "tine%d" % i, (0, -h * .5, 0), (0, 0, s * .75), (-.3, -2, -.3, .6, 2.1, .6, tine))
        if i == 3:
            for s in (-1, 1): m.add("twig3%s" % ("c" if s < 0 else "d"), "tine3", (0, -h * .35, 0), (0, 0, s * .85), (-.35, -2.8, -.35, .7, 2.9, .7, tine))
    # 팔: 오른팔(보는 쪽 왼편)은 산 팔, 왼팔은 뼈가 드러난 주검의 팔
    sl = lambda s: cloth(RED, REDD, REDL, 1.5, GOLD, .4, None, s, 0)
    m.add("right_arm", "chest", (-5, -7.4, 0), (0, 0, 0), (-1.6, -.8, -1.7, 3.2, 6.2, 3.4, sl(41))); m.add("right_fore", "right_arm", (0, 5.2, 0), (0, 0, 0), (-1.3, 0, -1.4, 2.6, 5.6, 2.8, sk(False)), (-1.6, .1, -1.7, 3.2, 1.2, 3.4, metal(GOLD, col("f8dc88"), col("7a5210"), None, 7)), (-1.5, 3.6, -1.6, 3, 1.1, 3.2, metal(GOLD, col("f8dc88"), col("7a5210"), None, 8)))
    m.add("right_drape", "right_arm", (0, 4.4, 1.2), (.25, 0, 0), (-1.8, 0, -1, 3.6, 8, 2.4, cloth(RED, REDD, REDL, 1.4, GOLD, .5, None, 43, 0)))
    m.add("right_hand", "right_fore", (0, 5.6, 0), (0, 0, 0), (-1.2, 0, -1.4, 2.4, 2.4, 2.8, sk(False)))
    m.add("left_arm", "chest", (5, -7.4, 0), (0, 0, 0), (-1.6, -.8, -1.7, 3.2, 5.4, 3.4, cloth(RED, REDD, REDL, 1.5, None, None, None, 42, 1.6)), (-.9, 3, -.9, 1.8, 3, 1.8, sk(True)))
    m.add("left_fore", "left_arm", (0, 5.4, 0), (0, 0, 0), (-.9, -.4, -.5, .8, 6, 1, bone(BONE, col("7e95a4"), None, True, 5)), (.2, -.4, -.5, .8, 6, 1, bone(BONE, col("7e95a4"), None, True, 6)), (-1.1, -.8, -1.1, 2.2, 2, 2.2, sk(True)))
    m.add("left_hand", "left_fore", (0, 5.4, 0), (0, 0, 0), (-1.1, 0, -1.2, 2.2, 1.6, 2.4, sk(True)))
    for i, (x, z, l) in enumerate(((-.8, -.9, 3), (-.8, -.2, 3.4), (-.8, .5, 3.1), (.9, -.6, 2.4))): m.add("finger%d" % i, "left_hand", (x, 1.3, z), (0, 0, .25 if i < 3 else -.45), (-.3, 0, -.3, .6, l, .6, bone(BONE, col("6e8798"), col("24384a"), False, 9 + i)))
    m.add("palm_fire", "left_hand", (0, 3, 0), (0, 0, 0), (-1.8, -3.6, 0, 3.6, 4, 0, ghost(61)), (0, -3.6, -1.8, 0, 4, 3.6, ghost(62)))
    # 지팡이: 뒤틀린 검은 나무, 두 갈래 뼈 가지 사이 얼음 불꽃
    wood = bone(col("3a2a34"), col("140e14"), None, True, 4, 2.0)
    m.add("staff", "right_hand", (0, 1.2, -.2), (0, 0, 0), (-.6, -15, -.6, 1.2, 28, 1.2, wood), (-.9, -2, -.9, 1.8, 4, 1.8, cloth(REDD, col("20060c"), RED, 1)), (-.8, 12, -.8, 1.6, 1.4, 1.6, metal(col("5a6070"), col("9aa4b8"), col("262a34"), None, 9)))
    m.add("staff_top", "staff", (0, -15, 0), (0, 0, 0), (-1.1, -1.4, -1.1, 2.2, 1.8, 2.2, metal(col("5a6070"), col("9aa4b8"), col("262a34"), GOLD, 10)))
    m.add("orb", "staff_top", (0, -4.6, 0), (.6, .78, 0), (-1.4, -1.4, -1.4, 2.8, 2.8, 2.8, ice)); m.add("orb_fire", "staff_top", (0, -4, 0), (0, 0, 0), (-2.4, -6, 0, 4.8, 7, 0, ghost(63)), (0, -6, -2.4, 0, 7, 4.8, ghost(64)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("claw_" + n, "staff_top", (s * .8, -.8, 0), (0, 0, s * .75), (-.45, -4, -.45, .9, 4.2, .9, bone(BONE, col("6e8798"), None, True, 12))); m.add("claw1_" + n, "claw_" + n, (0, -3.8, 0), (0, 0, -s * 1.1), (-.4, -3.6, -.4, .8, 3.8, .8, bone(BONE, col("6e8798"), ICE[1], True, 13)))
    m.paint(); return m
IDLE = {"right_arm": {"rot": (-.62, 0, .16)}, "right_fore": {"rot": (-.55, 0, 0)}, "staff": {"rot": (1.17, 0, -.16)}, "right_drape": {"rot": (.5, 0, 0)}, "left_arm": {"rot": (-.25, 0, -.2)}, "left_fore": {"rot": (-.95, 0, 0)}, "left_hand": {"rot": (-1.5, 0, 0)}, "head": {"rot": (0, 0, .05)}, "palm_fire": {"scale": (0.01, .01, .01)}}
CURSE = dict(IDLE, left_arm={"rot": (-.35, 0, -2.0)}, left_fore={"rot": (0, 0, -.65)}, left_hand={"rot": (0, 0, 0)}, palm_fire={"abs": (3.14, 0, 0), "at": (0, 1.5, 0), "scale": (1.7, 1.7, 1.7)}, head={"rot": (-.1, .15, .05)})
if __name__ == "__main__":
    m = build(); print(m.used, "/", m.th)
    sheet([render(m, IDLE, 25, 6, 17, (640, 920), (0, -1, 0)), render(m, IDLE, 200, 8, 17, (560, 920), (0, -1, 0)), render(m, CURSE, 25, 4, 13, (520, 920), (0, -4, 0)), render(m, IDLE, 12, 2, 46, (560, 920), (0, -10, 0))], "/tmp/m/hel.png")
