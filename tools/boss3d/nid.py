"""니드호그: 세계수의 뿌리를 갉는 검은 용. 썩은 나무껍질 같은 비늘 틈으로 독이 빛나고, 뼈가 드러난 머리, 네 쌍 뿔, 손가락뼈 날개와 찢긴 막, 뼈 가시 꼬리."""
from lib import *
SC, SCD, SCH = col("2a2430"), col("120f18"), col("51485e"); BE, BED = col("6a5a5e"), col("33292f"); VEN = (col("2f6a10"), col("7ae02a"), col("e6ffa0")); BN, BND = col("cfc4a8"), col("7d6f58"); MEM, MEMD, MEML = col("4a2347"), col("22102a"), col("7a3a66")
def hide(seed=0, belly=True, vein=.0):
    base = scale_mat(SC, SCD, SCH, 7, 5, (BE, BED) if belly else None, None, 0, seed)
    def f(F):
        c = base(F)
        if belly and F.side and F.name in ("east", "west"): b = F.box; low = F.y > b[1] + b[4] * .82; c = np.where(low[..., None], plates(BE, BED, 1.4)(F), c)
        if vein:
            w = fbm(F.x * .7, F.y * .7, F.z * .7, seed + 5) - .5; cid, e = voronoi(F.x / 4.5 + 40 + w, F.y / 4.5 + 40 + w, F.z / 4.5 + 40, seed); on = noise(F.x * .2, F.y * .2 + 5, F.z * .2, seed + 2) < vein; q = np.where(on & (F.name != "bottom"), 1 - e / .13, 0)
            c = np.where((q > .1)[..., None], mix(VEN[0], VEN[1], q * 1.3), c); c = np.where((q > .8)[..., None], VEN[2], c); F.glow = np.where(q > .1, .35 + .6 * np.clip(q, 0, 1), F.glow)
        return rim(F, c, 1.1, .8)
    return f
def skullm(seed=0, teeth=False):
    """드러난 머리뼈: 금 가고 이끼 낀 뼈."""
    def f(F):
        n = fbm(F.x * .9, F.y * .9, F.z * .9, seed); c = mix(BND, BN, n * 1.5 - .1); cid, e = voronoi(F.x / 3 + 20, F.y / 3 + 20, F.z / 3 + 20, seed); c = np.where((e < .03)[..., None], BND * .45, c); mo = noise(F.x * .5, F.y * .5 + 3, F.z * .5, seed + 9) > .68; c = np.where(mo[..., None], mix(c, col("5a7a3a"), .5), c); return rim(F, c, 1.12, .72)
    return f
def membrane(sg):
    """날개 막: 뿌리는 짙고 끝은 자줏빛, 핏줄, 뒷자락이 물결로 파이고 군데군데 찢어졌다."""
    def f(F):
        if F.side: F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        b = F.box; t = (F.x - b[0]) / b[3]; t = t if sg > 0 else 1 - t; z = (F.z - b[2]) / b[5]; n = fbm(F.x * .5, F.z * .5, F.z * 0, 5); c = mix(MEMD, MEM, z * 1.2 + n * .5); c = mix(c, MEML, np.clip(n * 2 - 1.1, 0, 1)); w = np.abs(((F.x * .9 + F.z * .35 + 2 * n) % 4.2) - 2.1); c = np.where((w < .16)[..., None], MEMD * .8, c); glow = (w < .13) & (z < .75) & (n > .52); c = np.where(glow[..., None], VEN[1] * .9, c); F.glow = np.where(glow, .55, 0)
        lim = .80 + .2 * np.abs(np.sin(t * math.pi * 2.0 + .3)) - .1 * noise(F.x * .9, F.z * 0, F.z * 0, 7); hole = (noise(F.x * .42, F.z * .42, F.z * 0, 17) > .80) & (z > .35); F.a = np.where((z > lim) | hole, 0, 1); ed = (z > lim - .05) & (z <= lim); return np.where(ed[..., None], c * .6, c)
    return f
def eye(F):
    c = np.ones(F.u.shape + (1,)) * SCD
    if F.side: r = np.hypot((F.u - .5) * 1.7, (F.v - .5) * 2.0); c = np.where((r < 1)[..., None], mix(VEN[2], VEN[1], r * 1.2), c); F.glow = np.where(r < 1, 1, 0); pu = np.abs(F.u - .5) < .09; c = np.where((pu & (r < .9))[..., None], col("0a1404"), c); F.glow = np.where(pu, 0, F.glow)
    return c
NECK, TAIL = 5, 8
def build():
    m = Model("nidhogg", "Nid", 256, 256); hn = lambda a, b, s=0: horn_z(BN, BND, col("3a2c2a"), s, a, b); cl = bone(BN, BND, col("2a2020"), False, 4); sp = lambda s=0: bone(BND, col("3a3030"), BN, True, s, 1.6)
    def spike(p, n, x, y, z, l, lean, w=1.6, rz=0): m.add(n, p, (x, y, z), (lean, 0, rz), (-w / 2, -l, -w / 2, w, l, w, sp(1)), (-w * .32, -l - w * .9, -w * .32, w * .64, w * 1.2, w * .64, sp(2)))
    # 몸통: 가슴이 깊고 허리가 잘록하다
    m.add("body", None, (0, 4, 0), (0, 0, 0), (-7, -6.5, -13, 14, 13, 12, hide(1, True, .55)), (-6, -6, -1.5, 12, 10.5, 9, hide(2, True, .45)), (-6.4, -5.6, 6.5, 12.8, 10, 8, hide(3, True, .4)), (-5, -7.6, -12, 10, 1.6, 25, hide(4, False)), (-5.2, 5.6, -11.5, 10.4, 1.8, 9.5, plates(BE, BED, 1.6)))
    for i in range(7): spike("body", "spike%d" % i, 0, -7.2, -11 + i * 3.7, 4.6 - .35 * abs(i - 2), -.5)
    for s, n in ((-1, "r"), (1, "l")):
        for i in range(3): m.add("rib%d_%s" % (i, n), "body", (s * 7, -3 + .4 * i, -8.5 + 3.4 * i), (.12, 0, s * -.06), (-.3 if s > 0 else -.6, 0, -.6, .9, 7.4 - i, 1.2, bone(BN, BND, None, True, 7 + i, 2)))
        m.add("shoulder_" + n, "body", (s * 6, -4.5, -8), (0, 0, s * .25), (-2.5, -1.8, -3.5, 5, 6, 7, hide(9, False, .3))); spike("shoulder_" + n, "sspk_" + n, s * 1.6, -1.4, 1, 3.4, -.5, 1.4, s * .7)
    # 목 다섯 마디
    pr = "body"; W = (10, 9.2, 8.4, 7.6, 7)
    for i in range(NECK):
        w = W[i]; l = 6.2; m.part("neck%d" % i, pr, (0, -1.6 if i == 0 else 0, -12 if i == 0 else -5.6), ((-.62, -.3, -.08, .28, .36)[i], 0, 0)); m.box("neck%d" % i, -w / 2, -w * .42, -l, w, w * .88, l + .8, hide(12 + i, True, .5)); m.box("neck%d" % i, -w * .3, -w * .52, -l, w * .6, 1.2, l + .6, hide(18 + i, False)); m.box("neck%d" % i, -w * .32, w * .4, -l + .1, w * .64, 1.1, l + .4, plates(BE, BED, 1.5))
        spike("neck%d" % i, "nspk%d" % i, 0, -w * .5, -1.6, 3.8 - .2 * i, -.62, 1.4); spike("neck%d" % i, "nspkb%d" % i, 0, -w * .5, -4.4, 3 - .2 * i, -.62, 1.1); pr = "neck%d" % i
    # 머리: 살이 벗겨진 뼈 주둥이와 이마, 비늘 덮인 뒤통수
    m.add("head", pr, (0, -.4, -5.4), (.5, 0, 0), (-5, -5.5, -7, 10, 8, 8.5, hide(25, False, .3)), (-4.2, -6.2, -10, 8.4, 3.4, 9, skullm(1)), (-3.6, -4.2, -19, 7.2, 4.6, 10, skullm(2)), (-2.6, -5, -18, 5.2, 1.4, 9.5, skullm(3)), (-4.6, -1.8, -11, 9.2, 3.4, 5, hide(26, False)), (-3.1, .2, -18.4, 6.2, .5, 11, lambda F: mix(col("3a1a30"), col("6a3050"), noise(F.x, F.y, F.z * 2, 2))))
    m.add("jaw", "head", (0, 1.4, -7), (.12, 0, 0), (-3.2, 0, -11, 6.4, 2, 12, skullm(5)), (-4.4, -1, -2, 8.8, 3.6, 6, hide(27, False)), (-2.6, -.35, -10.6, 5.2, .5, 10, lambda F: mix(VEN[0] * .6, VEN[1] * .7, noise(F.x, F.y, F.z, 3)))); m.add("chin", "jaw", (0, 1.8, -9.5), (.55, 0, 0), (-.8, 0, -.8, 1.6, 4, 1.6, sp(4)))
    for s, n in ((-1, "r"), (1, "l")):
        m.add("eye_" + n, "head", (s * 4.3, -3.7, -7.6), (0, s * .12, 0), (-.5, -1, -1.6, 1, 1.9, 3.2, eye)); m.add("brow_" + n, "head", (s * 3.9, -5.4, -10.4), (.16, s * .16, s * .24), (-1.3, -.9, 0, 2.6, 1.8, 7.5, skullm(7))); m.add("nose_" + n, "head", (s * 1.8, -4.6, -18.7), (.35, 0, 0), (-.9, -.7, -.5, 1.8, 1.8, 2.6, skullm(8)))
        m.add("horn_" + n, "head", (s * 3.6, -5.4, -.6), (.5, s * .34, 0), (-1.5, -1.5, 0, 3, 3, 7.5, hn(0, .3))); m.add("horn1_" + n, "horn_" + n, (0, 0, 7.1), (-.32, -s * .1, 0), (-1.15, -1.15, 0, 2.3, 2.3, 7, hn(.3, .65, 1))); m.add("horn2_" + n, "horn1_" + n, (0, 0, 6.6), (-.42, -s * .16, 0), (-.75, -.75, 0, 1.5, 1.5, 6.5, hn(.65, 1, 2)))
        m.add("hornb_" + n, "head", (s * 4.8, -3, -.4), (.15, s * .7, 0), (-1, -1, 0, 2, 2, 6, hn(0, .5, 3))); m.add("hornb1_" + n, "hornb_" + n, (0, 0, 5.6), (.22, -s * .35, 0), (-.65, -.65, 0, 1.3, 1.3, 5.5, hn(.5, 1, 4))); m.add("hornc_" + n, "jaw", (s * 4, 1, 2.6), (-.1, s * .75, 0), (-.7, -.7, 0, 1.4, 1.4, 5.5, hn(.2, 1, 5)))
        for k, (z, l, w) in enumerate(((-18.1, 3.6, 1.1), (-15.8, 1.8, .8), (-13.8, 2.3, .8), (-11.9, 1.6, .7))): m.add("fang%d_%s" % (k, n), "head", (s * 3, .2, z), (0, 0, 0), (-w / 2, 0, -w / 2, w, l, w, cl))
        for k, (z, l, w) in enumerate(((-10.2, 2.8, .9), (-8, 1.7, .7), (-6, 1.9, .7), (-4.2, 1.4, .7))): m.add("lfang%d_%s" % (k, n), "jaw", (s * 2.7, .2, z), (0, 0, 0), (-w / 2, -l, -w / 2, w, l, w, bone(BN, BND, None, True, 6)))
        # 다리 (앞·뒤): 허벅지 → 정강이 → 발등 → 발톱
        for nm, at, r1, th, r2, sh_, r3 in (("arm", (s * 6.4, 2.6, -9), .5, (4.6, 9.5, 5.6), -.95, (3.4, 9, 4), .75), ("leg", (s * 6.2, 2, 9.5), .35, (6.4, 11, 8.4), .75, (3.8, 10, 4.6), -.55)):
            m.add("%s_%s" % (n, nm), "body", at, (r1, 0, 0), (-th[0] / 2, -1.5, -th[2] / 2, th[0], th[1] + 1.5, th[2], hide(30, False, .3))); m.add("%s_%s1" % (n, nm), "%s_%s" % (n, nm), (0, th[1] - .6, 0), (r2, 0, 0), (-sh_[0] / 2, 0, -sh_[2] / 2, sh_[0], sh_[1], sh_[2], hide(31, False)))
            m.add("%s_%s2" % (n, nm), "%s_%s1" % (n, nm), (0, sh_[1] - .5, 0), (r3, 0, 0), (-2.4, -.4, -4.4, 4.8, 2.2, 6.6, hide(32, False))); spike("%s_%s1" % (n, nm), "%s_%sspk" % (n, nm), 0, 1, sh_[2] * .45, 2.8, -1.9, 1.2)
            for k in range(3): m.add("%s_%sc%d" % (n, nm, k), "%s_%s2" % (n, nm), ((k - 1) * 1.7, .5, -4), (.35, (1 - k) * .18, 0), (-.6, -.5, -3, 1.2, 1.4, 3.2, horn_z(col("2a2020"), col("181214"), BND, 6, 0, 1)))
            m.add("%s_%sc3" % (n, nm), "%s_%s2" % (n, nm), (0, .5, 1.8), (-.35, 0, 0), (-.5, -.4, 0, 1, 1.2, 2.4, horn_z(BND, col("2a2020"), col("181214"), 7, 0, 1)))
        # 날개: 위팔 → 아래팔 → 손가락뼈 넷, 사이마다 막
        fx = lambda L: (-L if s < 0 else 0)
        m.add(n + "_wing", "body", (s * 6.2, -5.6, -8.5), (0, 0, 0), (fx(20), -1.7, -1.7, 20, 3.4, 3.4, hide(40, False, .25)), (fx(20), 0, 1.2, 20, 0, 20, membrane(s)))
        m.add(n + "_tip", n + "_wing", (s * 19.4, 0, 0), (0, 0, 0), (fx(24), -1.2, -1.2, 24, 2.4, 2.4, hide(41, False)), (fx(24), .02, .8, 24, 0, 23, membrane(s))); spike(n + "_tip", n + "_thumb", 0, -.6, -.8, 3.6, .7, 1.4)
        m.add(n + "_end", n + "_tip", (s * 23.6, 0, 0), (0, 0, 0), (fx(17), -.8, -.8, 17, 1.6, 1.6, bone(BND, col("3a3030"), None, True, 3)), (fx(17), .04, .5, 17, 0, 19, membrane(s)))
        for k, (par, x, L, a) in enumerate(((n + "_wing", 19, 19.5, -.12), (n + "_tip", 12, 22, .1), (n + "_tip", 23, 21.5, .0), (n + "_end", 9, 17.5, .16))): m.add("%s_fing%d" % (n, k), par, (s * x, .1, .6), (0, s * a, 0), (-.55, -.55, 0, 1.1, 1.1, L, horn_z(BND, col("3a3030"), BN, 8 + k, 0, 1)))
    # 꼬리 여덟 마디 → 뼈 철퇴
    pr = "body"; w, h = 10, 8.6
    for i in range(TAIL):
        l = 8.6; m.part("tail%d" % i, pr, (0, -.8 if i == 0 else 0, 13.6 if i == 0 else 8), ((-.05, .1, .1, .07, .04, 0, -.05, -.08)[i], 0, 0)); m.box("tail%d" % i, -w / 2, -h / 2, 0, w, h, l + .5, hide(50 + i, True, .45 - .03 * i)); spike("tail%d" % i, "tspk%d" % i, 0, -h / 2, 2.4, 3.8 - .28 * i, -.7, 1.4 - .06 * i); spike("tail%d" % i, "tspkb%d" % i, 0, -h / 2, 6.4, 3.4 - .28 * i, -.7, 1.3 - .06 * i); pr = "tail%d" % i; w *= .84; h *= .84
    m.add("mace", pr, (0, 0, 8), (0, 0, 0), (-1.7, -1.7, 0, 3.4, 3.4, 5.6, skullm(9)), (-.8, -.8, 5, 1.6, 1.6, 6, horn_z(BN, BND, col("3a2c2a"), 3)))
    for k in range(4): a = k * math.pi / 2 + .78; m.add("mspk%d" % k, "mace", (1.3 * math.cos(a), 1.3 * math.sin(a), 2.4), (0, 0, a + math.pi / 2), (-.6, -5, -.6, 1.2, 5.2, 1.2, bone(BN, BND, col("3a2c2a"), True, 5)))
    m.paint(); return m
def pose(t=10.):
    f = math.sin(t * .13); P = {}; r = -.28 - f * .5; tp = .38 - math.sin(t * .13 - .8) * .4
    P["r_wing"] = {"rot": (0, .1, -r)}; P["l_wing"] = {"rot": (0, -.1, r)}; P["r_tip"] = {"rot": (0, -.18, -tp)}; P["l_tip"] = {"rot": (0, .18, tp)}; P["r_end"] = {"rot": (0, -.3, -tp * .7)}; P["l_end"] = {"rot": (0, .3, tp * .7)}
    for i in range(TAIL): P["tail%d" % i] = {"rot": (0, math.sin(t * .09 - i * .55) * .12, 0)}
    P["jaw"] = {"rot": (.3, 0, 0)}; return P
if __name__ == "__main__":
    m = build(); print(m.used, "/", m.th)
    sheet([render(m, pose(), 38, 16, 7.2, (1050, 800), (0, 2, 12)), render(m, pose(), 42, 4, 17, (900, 800), (0, -4, -28))], "/tmp/m/nid.png"); render(m, pose(), 180, 40, 6, (1000, 700), (0, 0, 15)).save("/tmp/m/nid2.png")
