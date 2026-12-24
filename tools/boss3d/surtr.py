"""수르트: 무스펠헤임의 불의 거인. 식은 용암 껍질이 갈라져 속불이 새고, 두 겹 굽은 뿔과 불꽃 수염, 흑요석 견갑과 허리 갑옷, 불타는 대검."""
from lib import *
LAVA = (col("a81c08"), col("ff7a12"), col("ffe27a")); OB, OBH = col("241a1c"), col("4c3a38"); IR, IRH, IRL, GOLD = col("4a3a34"), col("8a7058"), col("241a18"), col("c8862a")
def face(F):
    """얼굴: 푹 꺼진 눈구멍에 불씨 눈, 부러진 코, 이글거리는 입."""
    c = rock(OB, OBH, LAVA, 3, 2.6, .07, .3)(F)
    if F.name != "north": return c
    x, y = (F.i + .5) / K - 4, (F.j + .5) / K                                   # 얼굴 폭 8, 높이 8
    ax = np.abs(x); brow = y < 2.6 + ax * -.22 + .5; c = np.where(((y > 1.6) & brow & (ax < 3.6) & (ax > .3))[..., None], OBH * 1.25, c)
    sock = (ax > .8) & (ax < 3.1) & (y > 2.7 - (ax - .8) * .18) & (y < 4.3 - (ax - .8) * .1); c = np.where(sock[..., None], col("120a0a"), c); F.glow = np.where(sock, 0, F.glow)
    eye = (ax > 1.1) & (ax < 2.8) & (y > 3.35 - (ax - 1.1) * .32) & (y < 3.95 - (ax - 1.1) * .16); c = np.where(eye[..., None], mix(col("ffd860"), col("ff6a10"), (ax - 1.1) / 1.7), c); F.glow = np.where(eye, 1, F.glow)
    nose = (ax < .8 + (y - 3) * .12) & (y > 2.8) & (y < 5); c = np.where(nose[..., None], OBH * (1.35 - .2 * ax)[..., None], c); c = np.where(((ax > .3) & (ax < .8) & (y > 4.6) & (y < 5))[..., None], col("0c0606"), c)
    mouth = (ax < 2.6) & (y > 5.6 + ax * .12) & (y < 6.7 + ax * .1); teeth = mouth & (((F.i // 2) % 3) != 0) & ((y < 5.95 + ax * .12) | (y > 6.4 + ax * .1)); c = np.where(mouth[..., None], col("ff8a18"), c); F.glow = np.where(mouth, 1, F.glow)
    c = np.where(teeth[..., None], col("2a1a16"), c); F.glow = np.where(teeth, 0, F.glow); return c
def blade(F):
    """대검: 검은 날 가운데를 따라 용암이 흐르고 가장자리는 달궈져 빛난다."""
    if F.name in ("west", "east"): c = np.broadcast_to(col("ff9a2a"), F.u.shape + (3,)) * 1.0; F.glow = np.full(F.u.shape, .9); return c
    b = F.box; cx = np.abs(F.x - (b[0] + b[2 + 1] / 2)) / (b[3] / 2); n = fbm(F.x * 1.4, F.y * .7, F.z, 5); c = mix(col("1c1416"), col("4a3634"), n)
    core = cx < .2 + .16 * noise(F.y * .8, F.z * 0, F.z * 0, 9); vein = (np.abs(((F.y + F.x * .9 * np.sign(F.x)) % 3.2) - 1.6) < .22) & (cx < .75); hot = core | vein; q = np.where(core, 1 - cx * 2.2, .55); edge = cx > .86
    c = np.where(hot[..., None], mix(LAVA[0], LAVA[1], q * 1.6), c); c = np.where((core & (cx < .09))[..., None], LAVA[2], c); c = np.where(edge[..., None], mix(LAVA[1], LAVA[2], n), c); F.glow = np.where(hot, .85, np.where(edge, .9, 0)); return c
def build():
    m = Model("surtr", "Surtr", 256, 128); hot = lambda F: np.clip(1.1 - .16 * np.hypot(F.x, F.y + 3.4), 0, 1)
    R = lambda s, a=.5, w=.1, sz=3.2, heat=None: rock(OB, OBH, LAVA, s, sz, w, a, heat); plate = metal(IR, IRH, IRL, GOLD, 2); leather = cloth(col("3a221a"), col("1c100c"), col("5a3626"), 1.8, col("6a3c1c"), .5, None, 4, 1.4)
    H = lambda s, a, b: bone(col("5a4238"), col("2a1c1a"), LAVA[1], True, s, 1.2)
    # 몸통: 허리 → 가슴
    m.add("hips", None, (0, 9.5, 0), (0, 0, 0), (-5, -1.5, -3.2, 10, 4, 6.4, R(1)))
    m.add("waist", "hips", (0, -1, 0), (0, 0, 0), (-4.6, -5, -2.9, 9.2, 5.5, 5.8, R(2, .5, .1)))
    m.add("chest", "waist", (0, -4.5, 0), (.08, 0, 0), (-7.5, -8.5, -4, 15, 8.8, 8, R(5, .7, .12, 3.6, hot)), (-5.5, -9.6, -3, 11, 1.4, 6.4, R(6, .3)), (-6.4, -7.6, -4.7, 6, 5, 1.2, R(7, .5, .1, 2.4)), (.4, -7.6, -4.7, 6, 5, 1.2, R(8, .5, .1, 2.4)))
    m.add("core", "chest", (0, -3.4, -4.4), (0, 0, .785), (-1.5, -1.5, -.6, 3, 3, 1.4, lambda F: (setattr(F, "glow", np.ones_like(F.u)), mix(LAVA[2], LAVA[1], np.hypot(F.u - .5, F.v - .5) * 1.7))[1]))
    for i, (z, l) in enumerate(((-8, 3.4), (-5.4, 4.2), (-2.6, 3.4))): m.add("spine%d" % i, "chest", (0, z, 3.6), (-.75 - .1 * i, 0, 0), (-1, -l, -1, 2, l, 2, H(i, 0, 1)))
    # 견갑: 겹친 흑요석 판과 가시
    # 허리 갑옷: 넓은 띠, 해골 버클, 앞뒤 자락과 옆 판
    m.add("belt", "hips", (0, -1.8, 0), (0, 0, 0), (-5.5, 0, -3.7, 11, 2.2, 7.4, metal(col("5a3420"), col("8a5a30"), col("2c1810"), GOLD, 6)))
    m.add("buckle", "belt", (0, 1.1, -3.9), (0, 0, 0), (-1.8, -1.8, -.6, 3.6, 3.8, 1.2, skull))
    m.add("cloth_f", "belt", (0, 2, -3.5), (-.06, 0, 0), (-2.6, 0, -.3, 5.2, 9.5, .6, leather)); m.add("cloth_b", "belt", (0, 2, 3.5), (.1, 0, 0), (-3.4, 0, -.3, 6.8, 10, .6, leather))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("tasset_" + n, "belt", (s * 5, 1.6, 0), (0, 0, -s * .2), (-.6 if s > 0 else -.8, 0, -3, 1.4, 5.2, 6, plate)); m.add("tasset2_" + n, "tasset_" + n, (0, 4.4, 0), (0, 0, s * .08), (-.5 if s > 0 else -.7, 0, -2.4, 1.2, 3.6, 4.8, plate))
    # 머리
    m.add("neck", "chest", (0, -8.8, -.8), (.1, 0, 0), (-2.4, -2.4, -2.2, 4.8, 3.4, 4.6, R(9, .8, .13)))
    m.add("head", "neck", (0, -1.6, -.8), (0, 0, 0), (-4, -8, -4.4, 8, 8, 8, face), (-4.4, -8.6, -4.9, 8.8, 2.2, 3, R(12, .2)), (-3.4, -.6, -4.6, 6.8, 1.8, 4, R(13, .4)), (-4.3, -8.8, -2, 8.6, 1.4, 6.4, R(14, .3)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("horn_" + n, "head", (s * 3.6, -6.6, -1.4), (0, 0, s * 1.15), (-1.5, -3.6, -1.5, 3, 4, 3, bone(col("54403a"), col("2a1e1c"), None, True, 1, 1.2)))
        m.add("horn1_" + n, "horn_" + n, (0, -3.3, 0), (-.18, 0, -s * .55), (-1.2, -3.8, -1.2, 2.4, 4, 2.4, bone(col("5a4038"), col("30201c"), col("8a3014"), True, 2, 1.2)))
        m.add("horn2_" + n, "horn1_" + n, (0, -3.5, 0), (-.22, 0, -s * .5), (-.9, -3.4, -.9, 1.8, 3.6, 1.8, hotbone(1, .0, .6)))
        m.add("horn3_" + n, "horn2_" + n, (0, -3.1, 0), (-.25, 0, -s * .3), (-.55, -3, -.55, 1.1, 3.2, 1.1, hotbone(2, .5, 1)))
        m.add("brow_" + n, "head", (s * 2.6, -8, -3), (-.5, 0, s * .35), (-.5, -2, -.5, 1, 2.2, 1, bone(col("54403a"), col("2a1e1c"), LAVA[0], True, 4)))
        m.add("ear_" + n, "head", (s * 4, -4.2, .2), (0, s * .5, 0), (-.4, -1.2, -.2, .8, 2.6, 2.6, R(15, .2)))
    fl = lambda s, up=False: flame(LAVA[0], LAVA[1], LAVA[2], s, up)
    # 불꽃 수염(아래로)과 불꽃 갈기(위로)
    for i, (x, l, z, rx, rz) in enumerate(((0, 8, -4.9, -.16, 0), (-1.9, 6.6, -4.8, -.1, .12), (1.9, 6.6, -4.8, -.1, -.12), (-3.6, 5, -3.4, 0, .22), (3.6, 5, -3.4, 0, -.22))): m.add("beard%d" % i, "head", (x, -.9, z), (rx, 0, rz), (-1.7, 0, 0, 3.4, l, 0, fl(20 + i)), (0, 0, -1.2, 0, l * .8, 2.4, fl(30 + i)))
    for i, (z, h) in enumerate(((-2.6, 4.2), (0, 5.2), (2.6, 4.6))): m.add("mane%d" % i, "head", (0, -8.4, z), (-.3 - .22 * i, 0, 0), (-3 + .3 * i, -h, 0, 6 - .6 * i, h, 0, fl(40 + i, True)), (0, -h * .9, -1.4, 0, h * .9, 2.8, fl(50 + i, True)))
    m.add("mane3", "head", (0, -3.5, 3.8), (-1.5, 0, 0), (-3, -5, 0, 6, 5, 0, fl(44, True)))
    # 팔: 어깨 → 위팔 → 아래팔 → 주먹
    for s, n in ((-1, "right"), (1, "left")):
        m.add(n + "_arm", "chest", (s * 8.6, -6.6, 0), (0, 0, 0), (-2.4, -1.8, -2.6, 4.8, 8.6, 5.2, R(60 + s, .5)))
        m.add(n + "_pad", n + "_arm", (s * .3, -1.6, 0), (0, 0, s * .16), (-3.5, -2, -3.6, 7, 3.6, 7.2, plate), (-2.7, -3, -2.8, 5.4, 1.2, 5.6, plate)); m.add(n + "_pad2", n + "_pad", (s * .5, 1.4, 0), (0, 0, s * .1), (-3, 0, -3.2, 6, 2.4, 6.4, plate))
        for i, (z, l) in enumerate(((-2, 3), (.2, 4.4), (2.2, 3))): m.add("%s_spk%d" % (n, i), n + "_pad", (s * 1.4, -2.4, z), (-.12 + .12 * i, 0, s * .5), (-.8, -l, -.8, 1.6, l, 1.6, hotbone(5 + i, 0, .8)))
        m.add(n + "_fore", n + "_arm", (0, 6.4, .2), (-.12, 0, 0), (-2.7, 0, -2.9, 5.4, 8, 5.8, R(66 + s, .6, .1, 2.8)), (-3.1, 1.6, -3.3, 6.2, 4.6, 6.6, metal(IR, IRH, IRL, GOLD, 9)))
        m.add(n + "_fist", n + "_fore", (0, 7.8, 0), (0, 0, 0), (-2.4, 0, -2.6, 4.8, 3.4, 5.2, R(70 + s, .5, .1, 2)), (-2.6, .5, -3, 5.2, 1.5, 1.2, R(72 + s, .4, .1, 1.6)))
    # 다리
    for s, n in ((-1, "right"), (1, "left")):
        m.add(n + "_leg", "hips", (s * 2.9, 1.2, 0), (0, 0, 0), (-2.7, -.6, -2.9, 5.4, 7.4, 5.8, R(80 + s, .5)))
        m.add(n + "_shin", n + "_leg", (0, 6.2, 0), (0, 0, 0), (-2.4, 0, -2.5, 4.8, 7.2, 5, R(84 + s, .5, .1, 2.8)), (-2.7, .8, -3, 5.4, 4.8, 2, metal(IR, IRH, IRL, GOLD, 12)))
        m.add(n + "_knee", n + "_shin", (0, 0, -2.6), (.2, 0, 0), (-1.8, -1.8, -1, 3.6, 3.4, 1.6, plate)); m.add(n + "_foot", n + "_shin", (0, 5.4, 0), (0, 0, 0), (-2.8, 0, -4.4, 5.6, 1.7, 7.4, R(88 + s, .5, .1, 2.2)), (-2.5, -.9, -3.2, 5, 1, 5.6, R(90 + s, .3)))
    # 대검 (오른손): 칼자루 → 코등이 → 넓은 날, 날에서 솟는 불꽃
    m.add("sword", "right_fist", (0, 1.7, 0), (1.45, 0, 0), (-.7, -5.5, -.7, 1.4, 11, 1.4, cloth(col("4a2a1c"), col("24120c"), col("7a4a2c"), 1.2)), (-1.1, 5, -1.1, 2.2, 1.8, 2.2, metal(IR, IRH, IRL, GOLD, 15)))
    m.add("guard", "sword", (0, -5.5, 0), (0, 0, 0), (-4.4, -1.4, -1.1, 8.8, 1.8, 2.2, metal(IR, IRH, IRL, GOLD, 14)), (-1.6, -2.2, -1.4, 3.2, 3, 2.8, metal(IR, IRH, IRL, GOLD, 16)))
    m.add("blade", "guard", (0, -1.6, 0), (0, 0, 0), (-2.3, -13, -.6, 4.6, 13, 1.2, blade)); m.add("blade1", "blade", (0, -13, 0), (0, 0, 0), (-2.8, -11, -.5, 5.6, 11, 1, blade)); m.add("blade2", "blade1", (0, -11, 0), (0, 0, 0), (-1.9, -4, -.45, 3.8, 4, .9, blade)); m.add("blade3", "blade2", (0, -4, 0), (0, 0, 0), (-1, -2.6, -.4, 2, 2.6, .8, blade))
    m.add("sflame", "blade", (0, 0, 0), (0, 0, 0), (0, -26, -3.2, 0, 26, 6.4, bladefire))
    for s, n in ((-1, "r"), (1, "l")): m.add("prong_" + n, "guard", (s * 4, -.8, 0), (0, 0, s * .5), (-.7, -2.8, -.7, 1.4, 3, 1.4, hotbone(8, 0, 1)))
    m.paint(); return m
def bladefire(F):
    x = np.abs(F.z) / 3.2; n = noise(F.z * .8 + F.y * .5, F.y * .55, F.x * 0, 77); F.a = np.where(x > .2 + .8 * n, 0, 1); c = mix(LAVA[2], LAVA[1], x * 2); c = mix(c, LAVA[0], x * 2.4 - 1.2); F.glow = np.ones_like(F.u); return c
def hotbone(seed, a, b):
    def f(F):
        t = (1 - F.v) if F.side else np.full(F.u.shape, 1. if F.name == "top" else 0.); t = a + (b - a) * t; c = mix(mix(col("54403a"), col("2a1e1c"), noise(F.x * 3, F.y * .6, F.z * 3, seed)), LAVA[0], t * 1.8 - .4); c = mix(c, LAVA[1], t * 2 - 1); c = mix(c, LAVA[2], t * 4 - 3.2); F.glow = np.clip(t * 1.5 - .5, 0, 1); return rim(F, c, 1.08, .85)
    return f
def skull(F):
    c = metal(col("a8742a"), col("e8b850"), col("6a4416"), None, 3)(F)
    if F.name == "north":
        x, y = (F.u - .5) * 3.6, F.v * 3.8; e = np.hypot(np.abs(x) - .8, y - 1.5) < .55; c = np.where(e[..., None], LAVA[1], c); F.glow = np.where(e, 1, 0); t = (y > 2.7) & (y < 3.4) & ((F.i // 1) % 3 != 0) & (np.abs(x) < 1.2); c = np.where(t[..., None], col("3a2410"), c)
    return c
IDLE = {"right_arm": {"rot": (-.25, 0, .14)}, "left_arm": {"rot": (.05, 0, -.16)}, "right_fore": {"rot": (-.35, 0, 0)}, "left_fore": {"rot": (-.2, 0, 0)}, "right_leg": {"rot": (-.06, .08, .05)}, "left_leg": {"rot": (.06, -.12, -.05)}}
SMASH = {"right_arm": {"rot": (-2.55, 0, -.42)}, "left_arm": {"rot": (-2.55, 0, .42)}, "right_fore": {"rot": (-.55, 0, 0)}, "left_fore": {"rot": (-.55, 0, 0)}, "sword": {"abs": (2.7, 0, .35)}, "chest": {"rot": (-.2, 0, 0)}, "head": {"rot": (.3, 0, 0)}, "right_leg": {"rot": (-.3, 0, .1)}, "left_leg": {"rot": (.3, 0, -.1)}}
if __name__ == "__main__":
    m = build(); print(m.used, "/", m.th)
    sheet([render(m, IDLE, 28, 8, 15, (720, 900), (0, 2, 0)), render(m, IDLE, 205, 10, 15, (620, 900), (0, 2, 0)), render(m, SMASH, 35, 4, 11, (620, 900), (0, -12, 0))], "/tmp/m/surtr.png")
