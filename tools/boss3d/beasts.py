"""네발짐승 보스: 도올·궁기·육오·펜리르·해태."""
from rig import *
import tiger
from tiger import felid_leg, felid_head, sidefringe
V3 = lambda a, b, c: (col(a), col(b), col(c)); IV = bone(col("f4ead2"), col("b8a888"), None, False)
# ================================================================= 도올: 사람 얼굴에 범의 발, 멧돼지 엄니, 열여덟 자 꼬리. 싸움에서 물러설 줄 모르는 흉수
TAOWU = Rig((0, 11.5, 0), dict(x=3.3, y=12, z=-6.8, l1=5, l2=4.8, ha=2.2, rz=-.4), dict(x=3.4, y=11, z=7, l1=5.8, l2=5.0, ha=3.7, rz=1.4))
def taowu():
    m = Model("taowu", "Taowu", 256, 128); O, OL, OH = V3("a8642a", "6a3818", "d89a4c"); BK = col("1c1210"); BE = col("d8c090"); SK = col("a86248"); RUN = col("ff5a1e")
    B = lambda s, **k: pelt(O, OL, OH, s, stripes(3.4, .4, s), BK, BE, .2, **k); L = lambda s: pelt(O, OL, OH, s, stripes(2.8, .36, s, "y"), BK); H = lambda s, t=1.6: pelt(col("2a1c18"), col("120a0a"), col("5a3a2a"), s, tip=t)
    m.add("body", None, (0, 11.5, 0), (0, 0, 0), (-5, -5.4, -10.4, 10, 10.2, 9, B(1)), (-4.2, -4.6, -2, 8.4, 8.6, 7.6, B(2)), (-4.6, -4.8, 4.6, 9.2, 9, 6, B(3)), (-3.6, -7, -9.4, 7.2, 2.4, 8.4, H(4, 0)), (-2.6, -5.6, -1.4, 5.2, 1.4, 11, H(5, 0)))
    for i in range(8): z = -9 + 2.3 * i; l = 4.6 - .42 * abs(i - 1.5); m.add("spine%d" % i, "body", (0, -6.4 if i < 4 else -4.8, z), (-.8, 0, 0), (-2.2, -l, 0, 4.4, l, 0, fringe(col("2a1c18"), col("120a0a"), col("6a4630"), i, True)), (0, -l, -1, 0, l, 2.4, fringe(col("2a1c18"), col("120a0a"), col("6a4630"), i + 9, True)))
    m.add("ruff", "body", (0, -1, -9.8), (.1, 0, 0), (-5.8, -6, -2, 11.6, 11.6, 4.4, H(6, 2.4)), (-5.2, -5.4, -3.6, 10.4, 11, 3, H(7, 2.6)))
    # 머리: 성난 사람 얼굴, 앞으로 나온 턱과 엄니
    m.add("head", "body", (0, -1.4, -11.4), (0, 0, 0), (-4, -4.8, -6, 8, 8.4, 6.6, hface(SK, col("1c1210"), col("ffb020"), col("6a2a22"), 1, 1, col("4a2a20"), lambda x, y: ((np.abs(np.abs(x) - 3.1 + (y - 5) * .2) < .2) & (y > 4.4) & (y < 7), RUN * .8), eyeglow=1, seed=3)), (-4.5, -6, -5.4, 9, 2.2, 7, H(8, .4)), (-4.7, -4.6, -3.6, 9.4, 8.6, 4.4, H(9, 1.8)), (-3, 1.6, -7.2, 6, 2.4, 2, solid(SK, .1, 2)), (-.9, -.9, -7, 1.8, 2, 1.4, solid(SK * 1.05, .08)))
    m.add("jaw", "head", (0, 3, -3), (.05, 0, 0), (-3.2, 0, -4.8, 6.4, 1.9, 5, solid(SK * .9, .12, 4)), (-2.6, -.2, -4.5, 5.2, .5, 4, solid(col("8a2a28")))); m.add("beard0", "jaw", (0, 1.5, -4), (.15, 0, 0), (-2.8, 0, 0, 5.6, 4.6, 0, fringe(col("2a1c18"), col("120a0a"), col("6a4630"), 31)), (-2.6, 0, 2, 5.2, 3.8, 0, fringe(col("2a1c18"), col("120a0a"), col("6a4630"), 32)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("tusk_" + n, "jaw", (s * 2.9, .8, -4), (-.35, 0, s * .4), (-.8, -3, -.8, 1.6, 3.2, 1.6, bone(col("e8d8b0"), col("9a8460"), None, True, 1, 1))); m.add("tusk1_" + n, "tusk_" + n, (0, -2.8, 0), (.3, 0, s * -.5), (-.55, -3, -.55, 1.1, 3.2, 1.1, bone(col("f4ead2"), col("b8a888"), col("fffbe8"), True, 2)))
        m.add("horn_" + n, "head", (s * 2.6, -5.4, -3.4), (-.55, 0, s * .5), (-.8, -2.8, -.8, 1.6, 3, 1.6, bone(col("4a3428"), col("241814"), None, True, 3, 1))); m.add("horn1_" + n, "horn_" + n, (0, -2.6, 0), (.5, 0, s * -.3), (-.5, -2.6, -.5, 1, 2.8, 1, bone(col("6a4a34"), col("3a2418"), RUN, True, 4)))
        m.add("ear_" + n, "head", (s * 4.4, -2.4, -1.6), (0, s * -.4, s * .9), (-.9, -2.8, -.4, 1.8, 3, .8, pelt(O, OL, OH, 8)))
    add_legs(m, TAOWU, felid_leg(L, BK, claw(col("2a1c18"), col("e8d8b0")), up=(4, 4.2), low=(3, 3.2), paw=(4.4, 5.4), haunch=(4.4, 6.4), tuft=fringe(O, OL, OH, 5)))
    chain(m, "tail", "body", (0, -3.4, 10), 9, 4.4, (-.35, 0, 0), (.09, 0, 0), lambda i: [(-1.1 + .03 * i, -1.1 + .03 * i, -.3, 2.2 - .06 * i, 2.2 - .06 * i, 5, pelt(O, OL, OH, 60 + i, stripes(2.4, .5, i), BK))] + ([(0, -2.6, 0, 0, 2, 4.4, fringe(col("2a1c18"), col("120a0a"), col("6a4630"), i, True))] if i > 4 else []) + ([(-1.5, -1.5, 1.4, 3, 3, 5, H(71, 0)), (-2.4, 0, 2, 4.8, 0, 6, solid(col("2a1c18")))] if i == 8 else []))
    m.paint(); return m
# ================================================================= 궁기: 날개 돋친 붉은 범. 착한 사람을 물어뜯고 악인에게 상을 준다
QIONG = Rig((0, 11, 0), dict(x=3.0, y=11.4, z=-6.2, l1=5.4, l2=5.0, ha=2.1, rz=-.4), dict(x=3.1, y=10.2, z=6.6, l1=6.2, l2=5.4, ha=3.9, rz=1.4))
def qiongqi():
    m = Model("qiongqi", "Qiongqi", 256, 128); R, RL, RH = V3("9a2a1c", "56120e", "d0563a"); BK, BE = col("170d10"), col("caa078"); BN = col("d8c8a8"); MB, ML = col("3c2f3e"), col("1a1420")
    B = lambda s, **k: pelt(R, RL, RH, s, stripes(3.2, .4, s), BK, BE, .18, **k); L = lambda s: pelt(R, RL, RH, s, stripes(2.6, .36, s, "y"), BK); H = lambda s, t=1.4: pelt(BK, BK * .5, col("4a2a2c"), s, tip=t)
    m.add("body", None, (0, 11, 0), (0, 0, 0), (-4.5, -4.8, -9.6, 9, 9.2, 8.4, B(1)), (-3.7, -4.2, -1.8, 7.4, 7.6, 7.2, B(2)), (-4.1, -4.4, 4.4, 8.2, 8.2, 5.6, B(3)), (-3, -5.6, -9, 6, 1.6, 8, H(4, 0)))
    for i in range(7): z = -8 + 2.4 * i; l = 3.2 - .3 * abs(i - 1.5); m.add("spine%d" % i, "body", (0, -4.6 if i > 3 else -5.2, z), (-.85, 0, 0), (-.5, -l, -.5, 1, l, 1, bone(col("4a3034"), col("22141a"), BN, True, i)))
    m.add("ruff", "body", (0, -.8, -9.2), (.1, 0, 0), (-5, -5.2, -1.6, 10, 9.8, 3.8, H(6, 2)), (-4.4, -4.8, -2.8, 8.8, 9.2, 2.6, H(7, 2)))
    def face(F):
        c = pelt(R, RL, RH, 5, stripes(2.4, .3, 9, "y"), BK, BE, .2)(F)
        if F.name == "north": so = np.hypot((np.abs(F.x) - 2.2) / 1.5, (F.y + 1.5) / .9) < 1; c = np.where(so[..., None], BK, c); m_ = (np.abs(F.x) < .3 + .25 * (F.y + 4.2)) & (F.y < -2.4); c = np.where(m_[..., None], BK, c)
        return c
    felid_head(m, "body", (0, -1.8, -10.2), lambda s: pelt(R, RL, RH, s, stripes(2.4, .3, s, "y"), BK), face, col("2a1216"), eyem(col("ffb81e"), col("fff2a0"), col("2a0a04")), lambda s: pelt(BE, BE * .7, BE * 1.15, s), col("5a2420"), IV, .9, cheek=lambda k, sd: sidefringe(BK, BK * .5, col("5a2c2a"), k, sd))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("horn_" + n, "head", (s * 1.9, -4.4, -4), (-.5, 0, s * .3), (-.7, -2.8, -.7, 1.4, 3, 1.4, bone(col("4a3034"), col("22141a"), None, True, 3, 1))); m.add("horn1_" + n, "horn_" + n, (0, -2.7, 0), (-.55, 0, 0), (-.45, -2.8, -.45, .9, 3, .9, bone(col("7a5a50"), col("4a3034"), BN, True, 4)))
        fx = lambda w: 0 if s > 0 else -w
        m.add("wing_" + n, "body", (s * 3.2, -4.4, -5), (0, 0, 0), (fx(9), -1, -1, 9, 2, 2, pelt(MB, ML, col("6a5668"), 40)), (fx(9), 0, .6, 9, 0, 11, wing_mem(col("6a2228"), col("2a0e16"), col("1a0a10"), 3, s))); m.add("wing1_" + n, "wing_" + n, (s * 8.7, 0, 0), (0, 0, 0), (fx(12), -.75, -.75, 12, 1.5, 1.5, pelt(MB, ML, col("6a5668"), 41)), (fx(12), .02, .4, 12, 0, 12, wing_mem(col("7a262a"), col("34101a"), col("1a0a10"), 4, s)))
        m.add("wing2_" + n, "wing1_" + n, (s * 11.7, 0, 0), (0, 0, 0), (fx(9), -.5, -.5, 9, 1, 1, bone(col("4a3034"), col("22141a"), BN, True, 6)), (fx(9), .04, .3, 9, 0, 10, wing_mem(col("8a2c2c"), col("401420"), col("1a0a10"), 5, s))); m.add("c_w" + n, "wing1_" + n, (0, -.4, -.6), (.6, 0, 0), (-.4, -2.6, -.4, .8, 2.8, .8, bone(BN, BN * .6, None, True, 7)))
        for k, (p, x, l, a) in enumerate((("wing_", 8.4, 10.8, -.1), ("wing1_", 6, 11.8, .06), ("wing1_", 11.4, 11.4, -.02), ("wing2_", 5, 9.4, .14))): m.add("fing%d_%s" % (k, n), p + n, (s * x, .05, .4), (0, s * a, 0), (-.35, -.35, 0, .7, .7, l, horn_z(col("4a3440"), ML, BN, k)))
    add_legs(m, QIONG, felid_leg(L, BK, claw(col("2a1216"), BN), up=(3.7, 4), low=(2.8, 3), paw=(4, 5), haunch=(4.2, 6.2), tuft=fringe(BK, BK * .5, RH, 5)))
    chain(m, "tail", "body", (0, -3.2, 9.6), 6, 3.8, (-.6, 0, 0), (.2, 0, 0), lambda i: [(-1.05 + .04 * i, -1.05 + .04 * i, -.3, 2.1 - .08 * i, 2.1 - .08 * i, 4.4, pelt(R, RL, RH, 60 + i, stripes(2.2, .5, i), BK))] + ([(-1.5, -1.5, 1.4, 3, 3, 4, H(70, 0)), (0, -2.6, 2, 0, 5.2, 5, solid(BK))] if i == 5 else []))
    m.paint(); return m
# ================================================================= 육오: 곤륜산을 지키는 신. 범의 몸, 사람의 얼굴, 아홉 꼬리. 옥과 금 장식
LUWU = Rig((0, 9, 0), dict(x=3.8, y=10, z=-7.2, l1=6, l2=5.8, ha=2.3, rz=-.5), dict(x=3.8, y=8.8, z=7.4, l1=7, l2=6, ha=4.2, rz=1.6))
JADE, JADEH, GOLD, GOLDH, GOLDL = col("2f9a78"), col("a8f0cc"), col("c8922a"), col("ffe08a"), col("6a4410")
def goldm(s=0, trim=None): return metal(GOLD, GOLDH, GOLDL, trim, s, .8)
def jadem(s=0, glow=.35):
    def f(F): n = fbm(F.x * .8, F.y * .8, F.z * .8, s); F.glow = np.full(F.u.shape, glow); return rim(F, mix(JADE, JADEH, n * 1.5 - .3), 1.15, .7)
    return f
def luwu():
    m = Model("luwu", "Luwu", 256, 256); Y, YL, YH = V3("d8a850", "a87830", "f4d488"); BK, BE = col("241810"), col("f4e6c4"); HR, HRL, HRH = V3("1e1a20", "0a080c", "4a4450"); SK = col("e0b48c")
    B = lambda s, **k: pelt(Y, YL, YH, s, stripes(3.6, .36, s), BK, BE, .2, **k); L = lambda s: pelt(Y, YL, YH, s, stripes(3, .32, s, "y"), BK); H = lambda s, t=1.6: hair(HR, HRL, HRH, s, t)
    m.add("body", None, (0, 9, 0), (0, 0, 0), (-5.3, -5.4, -11.2, 10.6, 10.8, 9.4, B(1)), (-4.6, -4.8, -2.4, 9.2, 9.2, 8, B(2)), (-5, -5.2, 4.6, 10, 9.8, 6.6, B(3)))
    m.add("saddle", "body", (0, -5.3, -2), (0, 0, 0), (-5.6, -.5, -5.4, 11.2, 1, 9.6, cloth(col("1e5a52"), col("0e322e"), col("3a8a7a"), 3, None)), (-5.9, -.2, -5.6, 1, 6.6, 10, cloth(col("1e5a52"), col("0e322e"), col("3a8a7a"), 2.4, GOLD, .9, GOLDH)), (4.9, -.2, -5.6, 1, 6.6, 10, cloth(col("1e5a52"), col("0e322e"), col("3a8a7a"), 2.4, GOLD, .9, GOLDH)))
    m.add("ruff", "body", (0, -1.4, -10.6), (.12, 0, 0), (-6, -6.4, -2, 12, 12, 5.4, H(6, 2.6)), (-5.4, -5.8, -3.8, 10.8, 11.6, 3, H(7, 2.8)))
    m.add("collar", "ruff", (0, 3.4, -3.6), (.2, 0, 0), (-4.8, -.9, -.8, 9.6, 1.8, 1.8, goldm(3)), (-1.6, -.2, -1.6, 3.2, 3.4, 1.2, jadem(4)))
    m.add("head", "body", (0, -3, -12.4), (0, 0, 0), (-4.1, -5, -6.6, 8.2, 9.2, 7, hface(SK, col("241a1c"), col("2f9a78"), col("a85048"), .5, .7, None, lambda x, y: (np.hypot(x / .5, (y - 1.5) / .75) < 1, JADEH), eyeglow=.9, seed=4)), (-4.7, -6, -5.6, 9.4, 2.4, 7.4, H(8, .5)), (-4.9, -4.4, -3.8, 9.8, 9.6, 4.6, H(9, 2)), (-.8, -.7, -7.4, 1.6, 2.2, 1.2, solid(SK * 1.04, .06)))
    m.add("crown", "head", (0, -5.8, -2.8), (-.08, 0, 0), (-3.6, -1.6, -3.2, 7.2, 1.8, 6.4, goldm(5, GOLDH)), (-2.2, -4, -2, 4.4, 2.6, 4, goldm(6)), (-1, -3.6, -3.2, 2, 2.4, 1.4, jadem(7, .6)))
    m.add("jaw", "head", (0, 3.6, -3.2), (0, 0, 0), (-2.6, -.6, -3.3, 5.2, 1.6, 3.6, solid(SK * .96, .08))); m.add("beard0", "jaw", (0, .6, -3.1), (.12, 0, 0), (-1.8, 0, 0, 3.6, 6.4, 0, fringe(HR, HRL, HRH, 21)), (-1.7, 0, .7, 3.4, 5.4, 0, fringe(HR, HRL, HRH, 22)))
    for s, n in ((-1, "r"), (1, "l")): m.add("pin_" + n, "crown", (s * 2.2, -3, .4), (0, 0, s * 1.2), (-.3, -4, -.3, .6, 4.4, .6, goldm(8)), (-.7, -5, -.7, 1.4, 1.4, 1.4, jadem(9, .6))); m.add("mous_" + n, "head", (s * .6, 1.3, -6.85), (0, 0, s * .75), (*((0, -.5, 0, 5.6, 1, 0) if s > 0 else (-5.6, -.5, 0, 5.6, 1, 0)), sidefringe(HR, HRL, HRH, 3, s)))
    add_legs(m, LUWU, felid_leg(L, BK, claw(col("6a4a20"), col("fff0c0")), bracer=goldm(11, GOLDH)))
    m.part("tails", "body", (0, -3, 10.5))
    for t in range(9):
        k = t - 4; pr = "tails"
        for i in range(5): m.part("tail%d_%d" % (t, i), pr, (k * .55, 0, 0) if i == 0 else (0, 0, 5), (.75 - abs(k) * .06, k * .2, 0) if i == 0 else (.12, 0, 0)); w = 1.7 - .06 * i; m.box("tail%d_%d" % (t, i), -w / 2, -w / 2, -.3, w, w, 5.5, pelt(Y, YL, YH, 60 + i, stripes(2.8, .5, i), BK), key="tl%d" % i); pr = "tail%d_%d" % (t, i)
        m.box(pr, -1.3, -1.3, 2.4, 2.6, 2.6, 4.6, pelt(BE, BE * .8, col("ffffff"), 70), key="tlt")
    m.paint(); return m
# ================================================================= 펜리르: 글레이프니르를 끊은 늑대. 턱이 하늘과 땅에 닿는다
FENRIR = Rig((0, 9, 0), dict(x=2.7, y=10.4, z=-6.2, l1=5.6, l2=6, ha=2.2, rz=-.4), dict(x=2.7, y=9.4, z=6.8, l1=6, l2=6, ha=4.4, rz=1.5))
def fenrir():
    m = Model("fenrir", "Fenrir", 256, 128); D, DL, DH = V3("2c323e", "12151c", "66738a"); G, GL = col("7f8a9c"), col("4a5364"); ICE = (col("1e6ad0"), col("66c8ff"), col("e8fbff")); CH = metal(col("8a8f98"), col("e0e6ee"), col("3a3e48"), None, 2, 1)
    B = lambda s, **k: pelt(D, DL, DH, s, None, None, G, .22, **k); L = lambda s: pelt(D, DL, DH, s, tip=0); FR = lambda s, up=True: fringe(D, DL, DH, s, up)
    m.add("body", None, (0, 9, 0), (0, 0, 0), (-4, -5, -9.6, 8, 10.2, 8.6, B(1, tip=1)), (-3.1, -4.4, -1.6, 6.2, 7.6, 7.2, B(2)), (-3.5, -4.6, 4.4, 7, 7.6, 5.4, B(3)), (-3, -6.4, -9, 6, 2, 8.4, pelt(D, DL, DH, 4)))
    for i in range(9): z = -9.2 + 2.1 * i; l = 4.4 - .34 * abs(i - 1.5); m.add("spine%d" % i, "body", (0, -5.6 if i < 4 else -4, z), (-.9, 0, 0), (-1.8, -l, 0, 3.6, l, 0, FR(i)), (0, -l, -.8, 0, l, 2.6, FR(i + 9)))
    m.add("ruff", "body", (0, -1.2, -8.8), (.1, 0, 0), (-4.9, -5.8, -2, 9.8, 11, 4.8, pelt(D, DL, DH, 6, tip=2.4)), (-4.3, -5.2, -3.6, 8.6, 10.6, 3, pelt(G, GL, col("c4cedc"), 7, tip=2.6)))
    m.add("neck", "body", (0, -1.8, -10), (.35, 0, 0), (-3.2, -3.4, -5.6, 6.4, 7, 7, pelt(D, DL, DH, 8, tip=1.4)))
    def face(F):
        c = pelt(D, DL, DH, 5, None, None, G, .3)(F)
        if F.name in ("east", "west"): sc = (np.abs(F.z + 3.4 - (F.y + 1) * .4) < .16) & (F.y < 1.4); c = np.where(sc[..., None], col("8a4a4a"), c)
        return c
    m.add("head", "neck", (0, -.6, -5), (-.3, 0, 0), (-3.6, -3.8, -5.6, 7.2, 7, 6.2, face), (-2.8, -4.4, -4.6, 5.6, 1, 5, pelt(D, DL, DH, 9)), (-1.9, -1.6, -11, 3.8, 2.9, 6, pelt(D, DL, DH, 10, None, None, G, .4)), (-1.3, -2.3, -10.4, 2.6, 1.1, 5.4, pelt(D * .8, DL, DH, 11)), (-1, -2, -11.7, 2, 1.5, 1.2, solid(col("0c0c10"), .05)), (-1.7, 1.1, -10.6, 3.4, .5, 6, solid(col("8a2430"))))
    m.add("jaw", "head", (0, 1.7, -5), (.05, 0, 0), (-1.6, 0, -5.4, 3.2, 1.5, 6.4, pelt(G, GL, col("c4cedc"), 12, tip=.5)), (-1.1, -.3, -5, 2.2, .5, 5, solid(col("c04858"))))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("ear_" + n, "head", (s * 2.3, -3.6, -1.4), (-.15, s * -.2, s * .16), (-1.2, -2.6, -.5, 2.4, 2.8, 1.1, pelt(D, DL, DH, 13)), (-.8, -4.4, -.35, 1.6, 2, .8, pelt(D, DL, DH, 14)), (-.7, -2.2, -.7, 1.4, 2.2, .3, solid(col("5a4650"))))
        m.add("eye_" + n, "head", (s * 2.1, -1.5, -5.6), (0, s * -.35, s * -.3), (-.95, -.5, -.3, 1.9, 1, .7, eyem(ICE[1], ICE[2], col("061020")))); m.add("brow_" + n, "head", (s * 2.1, -2.3, -5.6), (.1, s * -.2, s * -.38), (-1.4, -.5, -.4, 2.8, 1, 1.6, pelt(D * .8, DL, DH, 15)))
        for k, (z, l) in enumerate(((-10.2, 2.2), (-8.4, 1.1), (-7.2, 1.3), (-6, .9))): m.add("fang%d_%s" % (k, n), "head", (s * 1.45, 1.2, z), (0, 0, 0), (-.3, 0, -.3, .6, l, .6, IV))
        for k, (z, l) in enumerate(((-4.6, 1.9), (-3.2, .9), (-2, 1))): m.add("lfang%d_%s" % (k, n), "jaw", (s * 1.25, .2, z), (0, 0, 0), (-.28, -l, -.28, .56, l, .56, IV))
        m.add("cheek_" + n, "head", (s * 3.4, -.6, -2.4), (0, s * -.6, s * .15), (*((0, -2.6, 0, 3, 6.4, 0) if s > 0 else (-3, -2.6, 0, 3, 6.4, 0)), sidefringe(D, DL, DH, 1, s)), (*((0, -2, 1.8, 2.6, 6, 0) if s > 0 else (-2.6, -2, 1.8, 2.6, 6, 0)), sidefringe(G, GL, col("c4cedc"), 2, s)))
    m.add("collar", "neck", (0, .2, -.6), (0, 0, 0), (-3.7, -3.9, -.7, 7.4, 8, 1.4, CH))
    for i in range(5): m.part("chain%d" % i, "collar" if i == 0 else "chain%d" % (i - 1), (1.6, 3.8, 0) if i == 0 else (0, 1.7, 0), (.1, 0, .12) if i == 0 else (0, 1.57, 0)); m.box("chain%d" % i, -.7, 0, -.25, 1.4, 2.1, .5, CH, key="lk")
    felid = felid_leg(L, D, claw(col("12151c"), col("b8c4d4")), up=(3.2, 3.8), low=(2.4, 2.6), paw=(3.6, 5), haunch=(3.8, 6.2), tuft=fringe(D, DL, DH, 5))
    def leg(mm, i, a, l, f, sd, L_):
        felid(mm, i, a, l, f, sd, L_)
        if i < 2: mm.box(l, -1.7, L_["l2"] - 2, -1.8, 3.4, 1.5, 3.6, CH); mm.part("cuff%d" % i, l, (sd * 1.6, L_["l2"] - 1.2, 0), (0, 0, sd * -.2)); mm.box("cuff%d" % i, -.5, 0, -.25, 1, 2, .5, CH, key="cf"); mm.part("cuffb%d" % i, "cuff%d" % i, (0, 1.6, 0), (0, 1.57, 0)); mm.box("cuffb%d" % i, -.5, 0, -.25, 1, 2, .5, CH, key="cf")
    add_legs(m, FENRIR, leg)
    W_ = (2.4, 3.4, 4.2, 4.4, 3.6, 2.2)
    chain(m, "tail", "body", (0, -3.2, 9), 6, 3.3, (-.55, 0, 0), (.02, 0, 0), lambda i: [(-W_[i] / 2, -W_[i] / 2, -.3, W_[i], W_[i], 3.9, pelt(D, DL, DH, 60 + i, tip=1 if i else 0) if i < 5 else pelt(G, GL, col("c4cedc"), 66))] + ([(0, -W_[i] / 2 - 1.2, 0, 0, W_[i] + 2.4, 4.4, solid(DL))] if 0 else []))
    m.paint(); return m
# ================================================================= 해태: 불을 다스리고 옳고 그름을 가리는 짐승. 푸른 비늘 몸, 곱슬 갈기, 외뿔, 방울
HAETAE = Rig((0, 10, 0), dict(x=3.5, y=11.6, z=-5.6, l1=5, l2=4.8, ha=2.3, rz=-.3), dict(x=3.6, y=10.6, z=5.2, l1=5.6, l2=5, ha=3.6, rz=1.2))
def haetae(stone=False):
    m = Model("haetae_stone" if stone else "haetae", "Haetae", 256, 128); S, SL, SH = V3("2f7a8a", "164450", "7ad0cc"); MA = V3("e0a43c", "8a5418", "ffe39a"); BE, BED = col("f0e4c0"), col("b89c6a"); RD = col("d0402a")
    sc = lambda s: scale_mat(S, SL, SH, 7, 5, (BE, BED), col("c8f4e4"), .05, s); cu = lambda s: curls(*MA, 2.4, s); FL = (col("d0401c"), col("ff9a2a"), col("ffe890"))
    m.add("body", None, (0, 10, 0), (0, 0, 0), (-5.2, -5.4, -8.6, 10.4, 10.6, 8.4, sc(1)), (-4.6, -4.8, -.6, 9.2, 9.4, 9.2, sc(2)), (-3.4, 4.6, -8.2, 6.8, 1, 14, plates(BE, BED, 1.5)))
    for i in range(7): z = -7 + 2.4 * i; m.add("spine%d" % i, "body", (0, -5.2 if i < 4 else -4.6, z), (-.5, 0, 0), (-1.2, -2.2, -.9, 2.4, 2.6, 2.2, cu(i)))
    m.add("head", "body", (0, -3, -8), (0, 0, 0), (-4.5, -5.4, -6.4, 9, 9.2, 7, sc(5)), (-3.2, -.6, -9.8, 6.4, 3, 4.4, solid(S * 1.05, .1, 3)), (-2.2, -1.8, -10.2, 4.4, 1.8, 3, solid(SH * .85, .1, 4)), (-2.8, 2, -9.4, 5.6, .6, 5, solid(col("a03030"))))
    m.add("ruff", "head", (0, -.6, .4), (0, 0, 0), (-6.4, -6.8, -2.6, 12.8, 12.6, 4, cu(11)), (-5.6, -6, 1, 11.2, 11.6, 2.4, cu(12)))
    for i in range(10): a = math.pi * (.08 + i / 9 * .84) + math.pi; m.add("curl%d" % i, "head", (6.2 * math.cos(a), -.6 + 6.2 * math.sin(a), -.4), (0, 0, a), (-1.5, -1.6, -1.8, 3.4, 3.2, 3.6, cu(20)))
    m.add("jaw", "head", (0, 2.5, -5), (.12, 0, 0), (-2.8, 0, -4.4, 5.6, 1.9, 5.4, solid(S * .95, .1, 6)), (-2, -.3, -4, 4, .6, 4.4, solid(col("e05858"))), (-2.2, 1.5, -4.2, 4.4, 1.8, 2, cu(13)))
    m.add("horn", "head", (0, -5.2, -4), (-.3, 0, 0), (-1.2, -2.4, -1.2, 2.4, 2.6, 2.4, goldm(3))); m.add("horn1", "horn", (0, -2.3, 0), (-.25, 0, 0), (-.8, -3, -.8, 1.6, 3.2, 1.6, bone(col("ffe39a"), col("c8922a"), col("fff8dc"), True, 2, 1)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("eye_" + n, "head", (s * 2.5, -1.9, -6.5), (0, s * -.12, 0), (-1.25, -1.05, -.5, 2.5, 2.1, 1, eyem(col("ffb030"), col("fff0a8"), None, col("fbf4e4"), .7))); m.add("pup_" + n, "eye_" + n, (0, .1, -.55), (0, 0, 0), (-.4, -.4, -.05, .8, .8, .1, solid(col("180c08"), 0)))
        m.add("brow_" + n, "head", (s * 2.6, -3.4, -6.4), (.1, 0, s * -.24), (-1.8, -.9, -.9, 3.6, 1.6, 1.8, cu(14))); m.add("ear_" + n, "head", (s * 4.6, -4, -2.4), (0, s * -.3, s * .7), (-1, -2.8, -.5, 2, 3, 1, solid(S, .1, 7))); m.add("nose_" + n, "head", (s * 1.3, -.9, -10.1), (0, 0, 0), (-.9, -.8, -.5, 1.8, 1.5, .9, solid(SH, .08)))
        m.add("fang_" + n, "head", (s * 2.3, 2.2, -9), (0, 0, 0), (-.4, 0, -.4, .8, 2.1, .8, IV)); m.add("lfang_" + n, "jaw", (s * 1.9, .1, -3.8), (0, 0, 0), (-.32, -1.3, -.32, .64, 1.4, .64, IV))
        m.add("flame_" + n, "body", (s * 5.2, 1, -6), (0, s * .35, 0), (-.05, -5.6, 0, 0, 7, 7, flame(*FL, 7 + s, True)))
    m.add("bellband", "body", (0, 2.6, -8.4), (.25, 0, 0), (-4.4, -1.2, -.7, 8.8, 1.8, 1.4, solid(RD, .1))); m.add("bell", "bellband", (0, .7, -.8), (0, 0, 0), (-1.5, 0, -1.5, 3, 3, 3, goldm(9)), (-1.7, 1.1, -1.7, 3.4, .7, 3.4, goldm(10)))
    add_legs(m, HAETAE, felid_leg(sc, S, claw(BED, col("fff8dc")), up=(4.2, 4.4), low=(3.3, 3.5), paw=(4.8, 5.6), haunch=(4.8, 6.4), tuft=fringe(*MA, 5)))
    chain(m, "tail", "body", (0, -3, 8.2), 4, 2.8, (1.0, 0, 0), (.45, 0, 0), lambda i: [(-1.2, -1.2, -.3, 2.4, 2.4, 3.4, sc(60 + i))] + ([(-2.4, -2.4, .6, 4.8, 4.8, 4.4, cu(30)), (-1.6, -3.4, 2.4, 3.2, 6.8, 3.6, cu(31))] if i == 3 else []))
    m.paint()
    if stone:
        g = m.tex[..., :3].astype(float) @ np.array([.3, .59, .11]); g = 70 + g * .52; yy, xx = np.mgrid[0:g.shape[0], 0:g.shape[1]]; n = hsh(xx // 2, yy // 2, xx * 0 + 3); m.tex[..., :3] = np.clip(g[..., None] * np.array([1, .99, .95]) * (.9 + .2 * n)[..., None], 0, 255).astype(np.uint8)
        mo = noise(xx / 26., yy / 26., xx * 0., 5) > .72; m.tex[..., :3] = np.where(mo[..., None], (m.tex[..., :3] * np.array([.72, .9, .6])).astype(np.uint8), m.tex[..., :3]); m.glow[:] = 0
    return m
ALL = dict(taowu=(taowu, TAOWU), qiongqi=(qiongqi, QIONG), luwu=(luwu, LUWU), fenrir=(fenrir, FENRIR), haetae=(haetae, HAETAE))
if __name__ == "__main__":
    import sys
    rows = []
    for n in (sys.argv[1:] or ALL):
        f, R = ALL[n]; m = f(); print(n, m.used, "/", m.th, sum(len(p["boxes"]) for p in m.parts.values())); E = {"jaw": {"rot": (.25, 0, 0)}, "wing_r": {"rot": (0, .2, .5)}, "wing_l": {"rot": (0, -.2, -.5)}, "wing1_r": {"rot": (0, -.3, -.5)}, "wing1_l": {"rot": (0, .3, .5)}, "wing2_r": {"rot": (0, -.3, -.4)}, "wing2_l": {"rot": (0, .3, .4)}}
        E = {k: v for k, v in E.items() if k in m.parts}; rows.append([render(m, stand(m, R, extra=E), 38, 10, 17, (900, 560), (0, 9, 0)), render(m, stand(m, R, extra=E), 14, 4, 30, (560, 560), (0, 7, -8)), render(m, stand(m, R, dy=1.5, tz=(-3, 2, 1, -2), lift=(2.5, 0, 0, 1), extra=E), 84, 5, 17, (840, 560), (0, 11, 3))])
    o = Image.new("RGB", (2300, 560 * len(rows)))
    for r, row in enumerate(rows):
        x = 0
        for i in row: o.paste(i, (x, r * 560)); x += i.width
    o.save("/tmp/m/b.png")
