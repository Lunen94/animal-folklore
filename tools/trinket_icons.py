# 장신구 아이콘 32칸 + 방패 3종 입체 모델 (2026-12-23). 실행: python3 tools/trinket_icons.py
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from sea_gen import A, NS, wjson
import armor3d_designs as DZ
C, mix, sh, rnd = DZ.C, DZ.mix, DZ.sh, DZ.rnd

class P:
    """32칸 그림. 빛은 왼쪽 위."""
    def __init__(self): self.im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    def fill(self, f):
        for y in range(32):
            for x in range(32):
                c = f(x + .5, y + .5)
                if c: self.im.putpixel((x, y), c)
    def tube(self, pts, w, col, closed=False):
        """굵은 선 (둥근 대롱 빛). col(t) 또는 색, w(t) 또는 수."""
        if closed: pts = pts + [pts[0]]
        L = [math.dist(a, b) for a, b in zip(pts, pts[1:])]; T = sum(L)
        def f(x, y):
            best = None; acc = 0
            for a, b, l in zip(pts, pts[1:], L):
                if l == 0: continue
                ux, uy = (b[0] - a[0]) / l, (b[1] - a[1]) / l; q = max(0, min(l, (x - a[0]) * ux + (y - a[1]) * uy)); px, py = a[0] + ux * q, a[1] + uy * q; d = math.hypot(x - px, y - py)
                if best is None or d < best[0]: best = (d, (acc + q) / T, x - px, y - py)
                acc += l
            d, t, dx, dy = best; ww = (w(t) if callable(w) else w) / 2
            if d > ww: return None
            c = col(t) if callable(col) else col; return sh(c, 1.0 - .32 * (dx + dy) / max(ww, .6) * .7 + .08 * (rnd(int(x), int(y)) - .5))
        self.fill(f)
    def ell(self, cx, cy, rx, ry, col, hl=True, k=.45):
        def f(x, y):
            u, v = (x - cx) / rx, (y - cy) / ry
            if u * u + v * v > 1: return None
            c = col(u, v) if callable(col) else col
            if c is None: return None
            if hl and math.hypot(u + .42, v + .45) < .22: return mix(c, C("ffffff"), .8)
            return sh(c, 1.08 - k * (u + v) * .55)
        self.fill(f)
    def poly(self, pts, col):
        def f(x, y):
            ins = False
            for (x1, y1), (x2, y2) in zip(pts, pts[1:] + pts[:1]):
                if (y1 > y) != (y2 > y) and x < (x2 - x1) * (y - y1) / (y2 - y1) + x1: ins = not ins
            return (col(x, y) if callable(col) else sh(col, 1.05 - .1 * rnd(int(x), int(y)))) if ins else None
        self.fill(f)
    def done(self, name, edge=(24, 16, 22, 255)):
        s = self.im.copy()
        for y in range(32):
            for x in range(32):
                if not s.getpixel((x, y))[3] and any(0 <= x + a < 32 and 0 <= y + b < 32 and s.getpixel((x + a, y + b))[3] for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))): self.im.putpixel((x, y), edge)
        self.im.save(os.path.join(A, "textures/item", name + ".png"))
circ = lambda cx, cy, rx, ry, a0=0, a1=360, n=40: [(cx + rx * math.cos(math.radians(a0 + (a1 - a0) * k / n)), cy + ry * math.sin(math.radians(a0 + (a1 - a0) * k / n))) for k in range(n + 1)]

def trinkets():
    # 필방의 부리 반지: 비늘 고리 + 부리 + 붉은 끈
    p = P(); p.tube(circ(17, 20, 8.6, 8.4), 5, lambda t: C("ff8a1e") if int(t * 40) % 7 == 0 else C("5a5262") if int(t * 40) % 2 else C("3c3544"))
    p.tube([(22, 9), (15, 6.6), (8.6, 9), (4.4, 16)], lambda t: 6.6 * (1 - t) ** .6 + .8, lambda t: mix(C("f6e6c4"), C("d0a878"), t)); p.tube([(20.4, 7.6), (22.6, 13.4)], 2.2, C("c8281e")); p.tube([(12, 11.6), (13.4, 15.6)], 2, C("c8281e")); p.tube([(23.6, 13), (25, 17)], lambda t: 2.4 * (1 - t) + .6, C("f0dcb4")); p.tube([(11, 27), (13.4, 29.6)], 2.4, C("a81c18")); p.done("bifang_beak_ring")
    # 천상천하 유아독존 (광배): 금 고리 + 빛살 + 연꽃 가운데
    p = P()
    for k in range(16):
        a = math.radians(k * 22.5); r = 15.4 if k % 2 == 0 else 13; p.tube([(16 + 9 * math.cos(a), 16 + 9 * math.sin(a)), (16 + r * math.cos(a), 16 + r * math.sin(a))], lambda t: 3 * (1 - t) + .6, C("ffd75a") if k % 2 == 0 else C("f0a030"))
    p.ell(16, 16, 11, 11, lambda u, v: C("ffe890") if math.hypot(u, v) > .8 else C("e09a28") if math.hypot(u, v) > .7 else C("fff6d0"), False, .2)
    for k in range(8): a = math.radians(k * 45); p.tube([(16 + 2 * math.cos(a), 16 + 2 * math.sin(a)), (16 + 6 * math.cos(a), 16 + 6 * math.sin(a))], lambda t: 1 + 5 * t * (1 - t) * 2, C("ffb84a") if k % 2 else C("ffcf70"))
    p.ell(16, 16, 2.6, 2.6, C("ffffff"), False, .1); p.done("cheonsang_halo", (150, 90, 20, 255))
    # 추파카브라 송곳니 목걸이
    p = P(); p.tube(circ(16, 8, 12, 14, 10, 170), 1.8, lambda t: C("8a5a38") if int(t * 30) % 2 else C("5c3a24"))
    for x, y, l, w in ((6.6, 15.8, 6, 3), (11, 20, 7, 3.4), (16, 21.4, 10, 4.6), (21, 20, 7, 3.4), (25.4, 15.8, 6, 3)): p.tube([(x, y), (x + .3, y + l * .55), (x - .4 if x < 17 else x + .4, y + l)], lambda t, w=w: w * (1 - t) ** .7 + .5, lambda t: mix(C("fff4d8"), C("c8a878"), t)); p.ell(x, y, w * .55, 1.5, C("a82028"), False)
    p.done("chupacabra_necklace")
    # 네잎클로버 반지
    p = P(); p.tube(circ(16, 21.6, 7.4, 7.2), 3.6, lambda t: mix(C("e8c860"), C("fff0b0"), .5 + .5 * math.sin(t * 6.28 + 3.6)))
    p.tube([(16, 12), (16, 16)], 5, C("c89a34"))
    for sx in (-1, 1):
        for sy in (-1, 1): p.ell(16 + sx * 3.7, 8.6 + sy * 3.5, 4, 3.8, lambda u, v: C("2f9a3c") if abs(u * sx - v * sy) > .22 else C("8ce070"), False)
    p.ell(16, 8.6, 1.3, 1.3, C("fff0b0"), False); p.done("four_leaf_clover_ring")
    # 갓파의 접시: 청자 접시 + 물 + 연잎
    p = P(); p.ell(16, 20, 14, 8.4, lambda u, v: C("8cb8a4"), False, .6); p.ell(16, 18, 14, 7.6, lambda u, v: C("d8f0e0") if math.hypot(u, v) > .86 else C("a8d4c0"), False, .3)
    p.ell(16, 18, 11, 5.6, lambda u, v: C("8ce0ff") if abs(math.sin(u * 5 + v * 9)) > .93 else C("3c8cd8") if v > -.1 else C("5cb0ec"), False, .3); p.ell(21, 17.6, 3.6, 1.9, C("4c9a48"), False); p.ell(21.4, 16.4, 1.5, 1.2, C("ffb8d0"), False); p.ell(10.4, 16.4, 2.2, .8, C("e8fbff"), False); p.done("kappa_dish")
    # 행운의 뿔 부적
    p = P(); hn = lambda t: mix(C("b08858"), C("f4e0b4"), t)
    p.tube([(15, 28), (14.6, 20), (10, 13), (8.4, 4)], lambda t: 4.4 - 2.8 * t, hn); p.tube([(14.6, 19), (20, 14), (23, 6)], lambda t: 3.8 - 2.2 * t, hn); p.tube([(20, 14), (26, 12.6)], lambda t: 2.4 - 1.2 * t, hn); p.tube([(10.4, 14), (5, 13)], lambda t: 2.6 - 1.2 * t, hn)
    p.tube([(11.6, 22.6), (18, 21)], 2.6, C("d02428")); p.tube([(11.6, 25), (18, 23.4)], 2, C("a81820")); p.tube([(18, 22), (22, 26), (21.4, 30)], 1.8, C("d02428")); p.tube([(18.6, 23), (25, 26.6)], 1.6, C("a81820")); p.ell(15, 23, 2, 2, C("ffd75a")); p.done("lucky_antler_charm")
    # 인어의 눈물 팔찌
    p = P(); p.tube(circ(16, 14.6, 11.4, 9), 2.4, lambda t: C("d8e8f4") if int(t * 40) % 2 else C("8cb0cc"))
    for k in range(9): a = math.radians(-180 + k * 22.5 * 2); p.ell(16 + 11.4 * math.cos(a), 14.6 + 9 * math.sin(a), 2.1, 2.1, C("f4f0ff") if k % 2 else C("8ce0ea"))
    p.poly([(16, 19), (20.4, 25.6), (19, 29.6), (16, 30.8), (13, 29.6), (11.6, 25.6)], lambda x, y: C("e8fbff") if x < 15 and y < 27 else C("4cb4ec") if x + y > 44 else C("84d4fa")); p.ell(16, 19.6, 2.2, 1.6, C("e8c860"), False); p.done("mermaid_tear_bracelet")
    # 포포바와 날개 장식
    p = P()
    for s in (-1, 1):
        X = lambda x: 16 + s * x
        p.poly([(X(1), 10), (X(6), 4), (X(14.6), 5), (X(14), 13), (X(12.6), 21.4), (X(10), 17), (X(8.2), 24.6), (X(5.4), 18.6), (X(3), 25), (X(1), 18)], lambda x, y: mix(C("8a1c24"), C("3c0c14"), min(1, abs(x - 16) / 18 + (y - 4) / 40)))
        for e in ((12.6, 21), (8.2, 24.4), (3, 24.6)): p.tube([(X(6), 4.8), (X(e[0]), e[1])], lambda t: 1.9 - .9 * t, C("4a1018"))
        p.tube([(X(1), 10), (X(6), 4), (X(14.6), 5)], lambda t: 3 - 1.4 * t, C("6a1a22")); p.tube([(X(6), 4.4), (X(6.6), 1)], lambda t: 2 * (1 - t) + .4, C("e8dcc4"))
    p.ell(16, 13, 3, 4, C("c83a30")); p.ell(16, 13, 1.3, 2, C("ffb03a"), False); p.done("popobawa_wing_ornament")
    # 궁기의 약탈장갑
    p = P(); G = lambda t: C("7c1c20"); p.poly([(7, 14), (22, 14), (21.6, 24), (8, 24)], lambda x, y: sh(C("8a2226"), 1.15 - .02 * y - .012 * x + .1 * rnd(int(x), int(y))))
    for k, (x, l) in enumerate(((8.4, 7), (12, 9), (15.8, 9), (19.6, 7.4))): p.tube([(x, 15), (x + .2, 14 - l * .7)], 3.4, lambda t: C("9a2a2c") if int(t * 6) % 2 else C("6a161a")); p.tube([(x + .2, 14 - l * .7), (x + 1.2, 10 - l * .95)], lambda t: 2.8 * (1 - t) + .5, C("f0e0b8")); p.ell(x, 15.4, 1.9, 1.6, C("d8a838"))
    p.tube([(22, 20), (26.4, 15.6)], 3.8, C("8a2226")); p.tube([(26.4, 15.6), (28.8, 12)], lambda t: 2.8 * (1 - t) + .5, C("f0e0b8"))
    p.poly([(6.4, 23), (23.4, 23), (24.4, 30), (5.4, 30)], lambda x, y: C("d8a838") if y < 24.6 or y > 28.8 else C("3c1a1c") if int(x) % 4 else C("5c2a2c")); p.ell(14.6, 19.6, 2.6, 2.4, C("ff5a2a")); p.done("qiongqi_plunder_gauntlet")
    # 모켈레음벰베 가죽 장갑: 물기 도는 두꺼운 가죽 한 켤레, 비늘 돋은 손등, 앵무조개 단추, 물갈퀴
    base = P(); h0, h1, h2 = C("5f7a62"), C("3a5044"), C("8fb08a")
    for ox, oy, s, k in ((22, 13, -1, .8), (10.4, 17, 1, 1.0)):
        p = P()
        hide = lambda x, y, k=k: sh(mix(h0, h1, max(0, min(1, (y - 8) / 20))), k * (1.04 + .2 * (rnd(int(x) // 2, int(y) // 2, 5) - .5)))
        for i, (dx, l) in enumerate(((-4.6, 5.4), (-1.6, 7), (1.6, 7), (4.4, 5.6))): p.tube([(ox + dx, oy - 2), (ox + dx * 1.18, oy - 2 - l)], 3.1, lambda t, k=k: sh(mix(h0, h2, t * .7), k))
        p.poly([(ox - 5.8, oy - 6), (ox + 5.8, oy - 6), (ox + 5.4, oy - 3), (ox - 5.4, oy - 3)], lambda x, y, k=k: sh(C("4fa6a0"), k * (1.1 if int(x) % 3 else .8)))
        p.tube([(ox + s * 4.6, oy + 3.4), (ox + s * 8, oy - .6)], 3.4, lambda t, k=k: sh(h0, k)); p.poly([(ox - 6, oy - 3.4), (ox + 6, oy - 3.4), (ox + 5, oy + 6.6), (ox - 5, oy + 6.6)], hide)
        for a, b in ((-3.4, -1.6), (0, -2), (3.4, -1.6), (-1.7, .8), (1.7, .8)): p.ell(ox + a, oy + b, 1.5, 1.2, sh(h2, k), False)
        p.poly([(ox - 5.8, oy + 6.4), (ox + 5.8, oy + 6.4), (ox + 6.6, oy + 11.4), (ox - 6.6, oy + 11.4)], lambda x, y, oy=oy, k=k: sh(C("c8b088"), k) if y < oy + 7.8 or y > oy + 10.4 else sh(C("6a4c34"), k * (1.1 if int(x) % 3 else .85)))
        p.done("mokele_hide_gloves"); base.im.alpha_composite(p.im)
    p = base; p.ell(10.4, 25, 3.2, 3, lambda u, v: C("b8583a") if (math.atan2(v, u) * 1.3 + math.hypot(u, v) * 5) % 2 < .8 else C("f8ead8"), False); p.done("mokele_hide_gloves")
    # 시무르그의 깃 목걸이: 금실 끈, 늘어뜨린 공작빛 깃 한 쌍(남색 눈무늬), 가운데 눈물 보석
    p = P(); p.tube(circ(16, 6, 11, 9.4, -20, 200), 1.9, lambda t: C("f0c860") if int(t * 26) % 3 else C("2a8f8a"))
    for s in (-1, 1):
        x0, y0, x1, y1, x2, y2 = 16 + s * 7.4, 12.4, 16 + s * 9.8, 21, 16 + s * 8.6, 30
        p.tube([(x0, y0), (x1, y1), (x2, y2)], lambda t: 1.4 + 6.4 * math.sin(math.pi * min(1, t * .74 + .1)) ** 1.2 if t < .93 else 2.6, lambda t: C("f6cc54") if t > .9 else C("4a86f0") if t > .82 or .58 < t < .64 else C("14285e") if t >= .64 else mix(C("176a70"), C("4cc79a"), t * 1.6))
        p.tube([(x0, y0), (x1, y1 - 1)], 1, C("f4ecd0")); p.ell(x0, y0, 1.7, 1.6, C("ffd75a"), False)
    p.tube([(16, 15.4), (16, 21)], lambda t: 1.4 + 4 * t, C("e8ffff")); p.ell(16, 22, 3.3, 3.5, lambda u, v: mix(C("d6fbff"), C("3fa4c4"), max(0, min(1, (u + v + 1) / 2))))
    p.ell(16, 15.2, 2, 1.7, C("ffd75a"), False); p.done("simurgh_feather_necklace")
    # 크람푸스의 사슬 팔찌: 서리 낀 쇠고리를 엮은 고리, 아래 붉은 방울
    p = P()
    for k in range(10):
        a = math.radians(k * 36 + 90); cx, cy = 16 + 10.6 * math.cos(a), 14.6 + 9.4 * math.sin(a)
        if k % 2: p.tube([(cx - 2.6 * math.sin(a), cy + 2.6 * math.cos(a)), (cx + 2.6 * math.sin(a), cy - 2.6 * math.cos(a))], 2, C("6f7888"))
        else: p.tube([(cx + 3.7 * math.cos(b) * -math.sin(a) + 2.5 * math.sin(b) * math.cos(a), cy + 3.7 * math.cos(b) * math.cos(a) + 2.5 * math.sin(b) * math.sin(a)) for b in [math.radians(q * 30) for q in range(13)]], 1.8, lambda t: C("c9e6f4") if .1 < t < .3 else C("98a2b4"))
    p.ell(16, 27.4, 3, 2.9, C("b02822")); p.tube([(14.4, 28.6), (17.6, 28.6)], 1, C("3a0c0c")); p.done("krampus_chain_bracelet")
    # 지옥 파수꾼의 허리띠: 핏빛 가죽띠, 쇠징, 가운데 불씨를 문 버클
    p = P(); p.tube(circ(16, 11, 13, 4.4, 180, 360), 3, C("4a0e10")); p.tube(circ(16, 12, 13.2, 7, 0, 180), 6, lambda t: C("d8b060") if int(t * 18) % 3 == 1 and not .36 < t < .64 else C("8c1a1c") if int(t * 40) % 2 else C("741416"))
    p.poly([(16, 10.4), (23, 14.4), (22, 22), (16, 26.6), (10, 22), (9, 14.4)], lambda x, y: sh(C("5a5660"), 1.25 - (x + y) / 80 + .1 * rnd(int(x), int(y)))); p.tube([(9.6, 14.6), (8, 9.6)], lambda t: 3 * (1 - t) + .6, C("8a8494")); p.tube([(22.4, 14.6), (24, 9.6)], lambda t: 3 * (1 - t) + .6, C("8a8494"))
    p.ell(16, 19, 3.9, 4.6, lambda u, v: C("fff0a0") if math.hypot(u, v - .3) < .4 else C("ffa02c") if math.hypot(u, v - .15) < .75 else C("e0481c"), False); p.tube([(16, 15.6), (16.6, 12.4)], lambda t: 3.4 * (1 - t) + .5, C("f06a20")); p.done("hell_warden_belt")
    # 푸카의 말발굽 박차: 말발굽 쇠, 뒤꿈치 톱니바퀴, 검은 갈기 술
    p = P(); p.tube(circ(13, 12.6, 8.6, 9.4, 40, 320), 4.4, lambda t: C("3c4048") if int(t * 24) % 4 == 2 else C("a4acba"))
    p.tube([(4.6, 13), (2.6, 20), (4.4, 28)], lambda t: 4.6 * math.sin(math.pi * min(1, t * .7 + .25)), lambda t: C("241c30") if int(t * 9) % 2 else C("4a3a5e")); p.tube([(8.4, 21), (8, 26), (10, 30)], lambda t: 3.4 * math.sin(math.pi * min(1, t * .7 + .25)), lambda t: C("5a4026") if int(t * 9) % 2 else C("7c5a36"))
    p.tube([(18.6, 18.6), (23, 21.4)], 3, C("8a92a2"))
    for k in range(8): a = math.radians(k * 45 + 12); p.tube([(24.4, 22.6), (24.4 + 6.4 * math.cos(a), 22.6 + 6.4 * math.sin(a))], lambda t: 3.4 * (1 - t) + .5, C("e8c860"))
    p.ell(24.4, 22.6, 2, 2, C("fff0b0"), False); p.done("pooka_hoof_spurs")
    # 누레온나의 젖은 비늘: 겹친 뱀 비늘 석 장, 젖은 윤기와 물방울
    p = P()
    for cx, cy, r, k in ((20.6, 9.6, 6.6, .78), (10.6, 12.6, 6.8, .9), (17.6, 19.6, 8, 1.04)):
        q = P(); q.poly([(cx - r * .9, cy - r * .7), (cx, cy - r * 1.15), (cx + r * .9, cy - r * .7), (cx + r, cy + r * .1), (cx + r * .55, cy + r * .85), (cx, cy + r * 1.2), (cx - r * .55, cy + r * .85), (cx - r, cy + r * .1)],
            lambda x, y, cx=cx, cy=cy, r=r, k=k: sh(C("d8f0e4") if abs(x - cx + (y - cy) * .1 + r * .45) < .8 and y < cy + r * .3 else mix(C("3e6e64"), C("16302e"), max(0, min(1, (y - cy + r) / (2.2 * r)))) if abs(x - cx) > .7 else C("68a090"), k * (1.12 - .05 * (int(math.hypot(x - cx, (y - cy + r) * .8)) % 3))))
        q.done("nure_onna_scale"); p.im.alpha_composite(q.im)
    p.ell(8.4, 25.4, 2, 2.6, C("9ce4ff")); p.ell(26.4, 27, 1.4, 1.8, C("7cc8f0")); p.done("nure_onna_scale")
    # 바실리스크의 왕관 반지: 비늘 고리 위 금빛 왕관 볏, 초록 뱀눈
    p = P(); p.tube(circ(16, 21, 8.4, 8), 4.4, lambda t: C("f0c850") if int(t * 36) % 3 else C("9a7420"))
    for x, h in ((8.6, 6.4), (12, 8.6), (16, 11), (20, 8.6), (23.4, 6.4)): p.tube([(x, 14.6), (16 + (x - 16) * 1.18, 14.6 - h)], lambda t: 3.6 * (1 - t) + .7, lambda t: mix(C("d89a20"), C("fff2a8"), t))
    p.ell(16, 14.4, 5.4, 3.6, C("5c7a34")); p.ell(16, 14.4, 3.2, 2.7, C("b8f04a"), False); p.tube([(16, 12), (16, 16.8)], 1.3, C("14200c")); p.done("basilisk_crown_ring")
    # 코카트리스의 볏 부적: 끈에 단 붉은 볏 두 장, 가운데 흰 깃, 쇠 방울
    p = P(); p.tube([(16, 1), (16, 8)], 1.7, C("8a6a40")); p.tube(circ(16, 4.4, 3, 2.6), 1.7, C("c0a060"))
    for s in (-1, 1):
        for k, (r, h) in enumerate(((4.4, 9), (4, 12), (3.4, 14))): p.tube([(16 + s * (2 + k * 2.4), 11), (16 + s * (4 + k * 3.2), 11 + h * .6), (16 + s * (3 + k * 3.4), 11 + h)], lambda t, r=r: r * (1 - t * .55), lambda t: mix(C("e83a2c"), C("8c1414"), t))
    p.tube([(16, 10), (16.4, 18), (15.6, 28)], lambda t: 1.2 + 5 * math.sin(math.pi * min(1, t * .8 + .12)), lambda t: C("c8d0d8") if int(t * 13) % 3 == 0 else C("f8fafc")); p.tube([(16, 10), (15.8, 29)], .9, C("8a94a0"))
    p.ell(16, 9.8, 4.4, 2.6, C("ffc83c")); p.ell(16, 29, 1.8, 1.8, C("a4acba")); p.done("cockatrice_comb_charm")
    # 구미호의 여우구슬 장식: 푸른 구슬 둘, 금 고리, 흰 여우 꼬리 술
    p = P(); p.tube([(16, 1), (16, 6)], 1.5, C("b83a4a")); p.tube(circ(16, 6.6, 3.2, 2.6), 1.8, C("ffd75a"))
    for x, y, w, l in ((9.6, 21, 6.4, 10), (22.4, 21, 6.4, 10), (16, 21.6, 7, 10)): p.tube([(x, y - 3), (x + (x - 16) * .12, y + l * .5), (x + (x - 16) * .3, y + l)], lambda t, w=w: w * math.sin(math.pi * min(1, t * .75 + .22)), lambda t: C("ff9a4a") if t > .72 else C("fff4e4") if int(t * 11) % 3 else C("e0ccb8"))
    for x, y, r in ((11.4, 14, 5), (20.6, 14, 5)): p.ell(x, y, r, r, lambda u, v: mix(C("d8f8ff"), C("2a5ae0"), max(0, min(1, math.hypot(u + .3, v + .3) * .85))))
    p.ell(16, 10.4, 1.9, 1.6, C("ffe08c"), False); p.ell(16, 18.6, 1.9, 1.7, C("ffd75a"), False); p.done("gumiho_bead_charm")
    # 붉은 벌레 가죽 팔찌: 마디진 핏빛 가죽 고리, 구리 죔쇠, 튀는 불꽃과 독방울
    p = P(); p.tube(circ(16, 17, 10.4, 9.6), 6.4, lambda t: C("5c1014") if int(t * 60) % 4 == 0 else mix(C("d8423a"), C("9c2024"), abs(math.sin(t * 9))))
    p.tube(circ(16, 17, 12.2, 11.4), 1, lambda t: C("f08a78") if int(t * 60) % 4 else C("7c1a1c"))
    p.poly([(11.6, 3.6), (20.4, 3.6), (21.4, 11.4), (10.6, 11.4)], lambda x, y: sh(C("d88a50"), 1.3 - (x + y) / 60)); p.poly([(17.4, 4.4), (13.4, 8), (15.6, 8), (14.4, 11), (18.8, 7.2), (16.4, 7.2)], lambda x, y: C("fff08a"))
    for x, y in ((4.6, 13), (27.4, 13), (6, 23), (26, 23)): p.ell(x, y, 1.5, 1.5, C("ff5a3c"))
    p.ell(16, 28.6, 1.9, 2.4, C("a4e04a")); p.done("worm_hide_bracelet")
    # 훔바바의 얼굴 부적: 굽은 토판에 새긴 얼굴 (창자처럼 감긴 주름), 금빛 눈, 드러난 이빨, 꼬인 수염
    p = P(); p.tube([(9, 5), (16, 0.8), (23, 5)], 1.6, C("d8a838")); p.poly([(4.6, 4.4), (27.4, 4.4), (28.4, 8), (27.6, 23), (4.4, 23), (3.6, 8)], lambda x, y: sh(C("a89078"), 1.2 - (x + y) / 120))
    for k, y in enumerate((6.6, 9.4)): p.tube([(6 + q * 20 / 10, y + (1 if q % 2 else -1)) for q in range(11)], 1.7, lambda t: C("d8c4a4") if int(t * 20) % 2 else C("8a7058"))
    for s in (-1, 1): p.tube([(16 + s * 10, 12), (16 + s * 10.6, 17), (16 + s * 8, 21)], 1.8, lambda t: C("d8c4a4") if int(t * 9) % 2 else C("8a7058")); p.ell(16 + s * 5, 14, 3.5, 2.8, C("2a1c14")); p.ell(16 + s * 5, 14, 2.4, 2, C("ffd84a"), False); p.ell(16 + s * 4.4, 14, .9, 1.4, C("1a0c08"), False)
    p.tube([(16, 11.6), (16, 17)], 2.6, C("c8b090")); p.poly([(9.6, 18.4), (22.4, 18.4), (21.4, 22), (10.6, 22)], lambda x, y: C("3a1410") if 19.6 < y < 20.8 or int(x) % 3 == 0 else C("fff4dc"))
    for k, x in enumerate((6.4, 10.2, 14, 17.8, 21.6, 25.4)): l = (4, 6.4, 8, 8, 6.4, 4)[k]; p.tube([(x + (.8 if q % 2 else -.8), 23 + q * l / 5) for q in range(6)], 2.4, lambda t: C("c8a878") if int(t * 6) % 2 else C("7a5c44"))
    p.done("humbaba_face_charm")
    # 영혼 노리개: 매듭 + 옥 + 술 세 갈래
    p = P(); p.tube([(16, 1), (16, 5)], 1.6, C("e84a44")); p.tube(circ(16, 6, 3, 2.4), 1.8, C("d02428")); p.tube(circ(11.8, 9.6, 2.4, 2.2), 1.7, C("e84a44")); p.tube(circ(20.2, 9.6, 2.4, 2.2), 1.7, C("e84a44")); p.ell(16, 9.6, 2.6, 2.6, C("d02428"), False)
    p.ell(16, 16, 5.4, 4.2, lambda u, v: None if math.hypot(u, v) < .3 else C("4cd0a0") if math.hypot(u, v) > .8 else C("9cf0cc")); p.ell(16, 16, 1.6, 1.3, C("e8fff4"), False)
    for x, c, c2 in ((10, "d02428", "ff7a6a"), (16, "ffd04a", "fff0a8"), (22, "2f6cd8", "8cc0ff")): p.tube([(16, 19.6), (x, 21.6)], 1.3, C("d8a838")); p.ell(x, 21.8, 1.9, 1.5, C("ffe08c"), False); p.poly([(x - 1.8, 23), (x + 1.8, 23), (x + 2.8, 31), (x - 2.8, 31)], lambda px, py, c=c, c2=c2: C(c2) if int(px) % 3 == 0 else C(c))
    p.done("spirit_norigae")
    # 번개구슬 목걸이
    p = P(); p.tube(circ(16, 11, 11.6, 10), 2, lambda t: C("f2c25e") if int(t * 36) % 3 else C("3d3474"))
    for s in (-1, 1): p.tube([(16 + s * 8, 17.6), (16 + s * 6.4, 24), (16 + s * 2, 29)], lambda t: 3.4 - 1.8 * t, C("fdf2dc"))
    p.ell(16, 22.6, 6.4, 6.4, C("8a34e0"));  p.poly([(18.6, 17.6), (13.6, 23), (16, 23), (13.4, 27.6), (18.8, 21.8), (16.4, 21.8)], lambda x, y: C("ffffff")); p.ell(16, 16, 2, 1.6, C("d8a838"), False); p.done("thunder_orb_necklace")
    # 칼레우체의 뱃고동: 소라 고둥 나팔
    p = P(); p.tube([(4.6, 26), (10, 23), (16, 18), (21, 12)], lambda t: 3 + 10.4 * t, lambda t: C("5a8a98") if int(t * 11) % 3 == 0 else mix(C("c8dcd8"), C("8cb4bc"), t)); p.ell(23.4, 9.4, 6.6, 6.4, lambda u, v: C("e8f4ec") if math.hypot(u, v) > .72 else C("1c4450") if math.hypot(u, v) < .5 else C("3f8a90"), False)
    p.tube([(2.4, 28), (5.6, 25.6)], 3.4, C("d8a838")); p.tube([(9, 26.6), (14, 29.4), (20, 25), (22, 17.6)], 1.3, C("8a6a40")); p.ell(12, 20.4, 1.3, 1.3, C("5ff0d0"), False); p.ell(17, 15.8, 1.4, 1.4, C("5ff0d0"), False); p.done("caleuche_horn")

def spoils():
    """한 재료로 여러 가지 (2026-12-31): 부적·목걸이·뿔나팔·화살 둘."""
    # 로키의 속임수 부적: 반은 웃고 반은 우는 녹색 가면, 뱀 장식 금테
    p = P(); p.tube([(8, 5), (16, 1), (24, 5)], 1.6, C("d8a838"))
    p.poly([(5, 5), (27, 5), (28, 15), (24, 25), (16, 31), (8, 25), (4, 15)], lambda x, y: sh(C("e8c050"), 1.2 - (x + y) / 110)); p.poly([(7, 7), (25, 7), (25.8, 15), (22.4, 24), (16, 28.6), (9.6, 24), (6.2, 15)], lambda x, y: sh(C("2c8a5c") if x < 16 else C("174a3c"), 1.25 - (x + y) / 100))
    p.poly([(8.4, 12), (14.4, 14.4), (13, 17), (9, 16)], C("0a1a14")); p.poly([(23.6, 16.4), (17.6, 14), (18.6, 11.6), (23, 12.6)], C("0a1a14")); p.ell(11.6, 14.8, 1, 1, C("b8ffb0"), False); p.ell(20.6, 13.8, 1, 1, C("b8ffb0"), False)
    p.tube([(9.6, 20), (12, 23.4), (16, 24)], 1.6, C("fff0c0")); p.tube([(16, 24), (19.4, 21.6), (22.4, 23.4)], 1.6, C("fff0c0"))
    for a in (-1, 1): p.tube([(16 + a * 9, 7), (16 + a * 13, 4), (16 + a * 11, .8)], lambda t: 2.8 * (1 - t) + .8, C("f4d470"))
    p.done("loki_trick_charm")
    # 트롤 엄니 목걸이: 가죽끈, 굵은 엄니 둘, 가운데 에메랄드
    p = P(); p.tube(circ(16, 11, 11.4, 9.6), 2.2, lambda t: C("7a5030") if int(t * 40) % 3 else C("4a2e1c"))
    for a in (-1, 1): p.tube([(16 + a * 8.4, 17), (16 + a * 8.8, 23), (16 + a * 4.6, 29.4)], lambda t: 5.4 * (1 - t) ** .6 + .6, lambda t: mix(C("fff4d8"), C("b89868"), t * .8)); p.ell(16 + a * 8.2, 17, 3.2, 2, C("8a5a34"), False)
    p.poly([(16, 15.6), (20, 19.4), (16, 25), (12, 19.4)], lambda x, y: C("b8ffd0") if x + y < 34 else C("34c878") if x < 17 else C("188a50")); p.done("troll_tusk_necklace")
    # 미노타우로스의 뿔나팔: 굽은 황소뿔, 청동 고리, 가죽끈
    p = P(); p.tube([(5, 8), (5, 17), (10, 24.4), (18, 25), (25, 19)], lambda t: 2.6 + 8 * t, lambda t: C("d8a848") if int(t * 40) in (7, 8, 20, 21, 34, 35, 36) else mix(C("fff0d0"), C("8a6a48"), min(1, t * 1.05))); p.ell(26.4, 16.6, 4, 5.2, lambda u, v: C("f0c868") if math.hypot(u, v) > .7 else C("2a1810"), False)
    p.tube([(5, 5), (5, 9)], 3.4, C("f0c868")); p.tube([(7, 10), (15, 6), (24, 11)], 1.3, C("7a4a2c")); p.done("minotaur_war_horn")
    # 화살 둘 (바닐라 화살과 같은 방향: 촉이 오른쪽 위)
    for nm, tip, tip2, vane, vane2 in (("venom_arrow", "a8f04c", "3c8a24", "4c7a34", "8cc850"), ("golden_plume_arrow", "fff4b0", "d89a28", "e8a828", "fff0a0")):
        p = P(); p.tube([(6, 26), (25, 7)], 1.9, lambda t: C("8a6440") if int(t * 16) % 4 else C("5c4028"))
        for d in (0, 3, 6): p.tube([(5.4 + d, 26.6 - d), (1.6 + d, 25 - d)], 2, C(vane2 if d == 3 else vane)); p.tube([(5.4 + d, 26.6 - d), (7 + d, 30.4 - d)], 2, C(vane if d == 3 else vane2))
        p.poly([(30.4, 1.6), (29, 11), (25, 9.6), (22.4, 7), (21, 3)], lambda x, y: C(tip) if x + y < 34 else C(tip2)); p.ell(26.4, 6, 1.2, 1.2, C("ffffff"), False)
        if nm == "venom_arrow": p.ell(28.4, 15, 1.4, 1.9, C(tip), False)
        p.done(nm)

def spoil_shields():
    """도철의 뿔 방패(청동 도철문)와 니드호그의 비늘 방패(검푸른 비늘, 붉은 눈)."""
    BZ, BH, BL, DK = C("a8783c"), C("e8c078"), C("5c3c1c"), C("2c5c4c")
    def tao(x, y):
        m = min(x, 23 - x); c = sh(BZ, 1.05 + .14 * (rnd(x, y, 3) - .5) - .004 * y)
        d = lambda cx, cy, rx, ry: ((m + .5 - cx) / rx) ** 2 + ((y + .5 - cy) / ry) ** 2
        if d(6, 17, 4, 3) < 1: return C("ffb030") if d(7, 17, 1.6, 1.8) > .3 and d(6.4, 17, 2.6, 2) < 1 else C("2a1408") if d(6.4, 17, 2.6, 2) < 1 else BL
        b = 7 + m // 2
        if m < 10 and b <= y <= b + 2: return BH if y < b + 2 else BL                    # 치켜뜬 눈썹
        if m >= 10 and 12 <= y <= 27: return BH if m == 11 else sh(BZ, 1.2)            # 콧등
        if 29 <= y <= 34 and m > 2: return (C("fff0d0") if (m % 4 < 2) == (y < 32) else C("3c1408")) if 30 <= y <= 33 else BL   # 이빨
        spiral = ((m + 1) // 2 + (y // 2)) % 4                                          # 회문 (번개무늬)
        if (y < 7 or y > 36) and (m % 4 == 0 or y % 4 == 0): return sh(DK, 1.1)
        if spiral == 0 and (m + y) % 3 == 0: return sh(DK, 1.15)
        return c
    full = [(-6, -8, 6, 11, 2), (-5, -9.5, 5, -8, 2), (-4, -11, 4, -9.5, 2)]
    rim = [([-6.8, -8, .5], [-5.4, 11.8, 3], "rim", None), ([5.4, -8, .5], [6.8, 11.8, 3], "rim", None), ([-5.4, 10.4, .5], [5.4, 11.8, 3], "rim", None), ([-4, -11.8, .5], [4, -10.4, 3], "rim", None),
           ([-6.4, -9.8, .5], [-4.6, -7.8, 3], "rim", None), ([-5.2, -11.4, .5], [-3.6, -9.4, 3], "rim", None), ([4.6, -9.8, .5], [6.4, -7.8, 3], "rim", None), ([3.6, -11.4, .5], [5.2, -9.4, 3], "rim", None)]
    horn = []
    for s in (-1, 1): horn += [([min(s * 3, s * 8.4), 8.6, 1.6], [max(s * 3, s * 8.4), 10.8, 4], "acc", {"angle": s * 22.5, "axis": "z", "origin": [s * 3, 9.6, 2.8]}), ([min(s * 7.2, s * 8.9), 11, 2], [max(s * 7.2, s * 8.9), 15.6, 3.6], "acc", None), ([min(s * 7, s * 8.1), 15, 2.2], [max(s * 7, s * 8.1), 17.6, 3.3], "acc", {"angle": s * 22.5, "axis": "z", "origin": [s * 7.6, 15, 2.8]})]
    shield("taotie_horn_shield", tao, C("c89850"), C("6c4820"), C("b89c70"), C("fff0d0"), C("5c4028"), {"plates": full, "boxes": rim + horn + [([-.9, -1.6, 2], [.9, 7.6, 3.2], "rim", None)]})
    g = lambda x: min(1, abs(x - 11.5) / 11 + .1); nb = lambda x, y: mix(C("3c3468"), C("161a34"), g(x)); base = scale_front(nb, lambda x, y: mix(nb(x, y), C("a8c0ff"), .45), lambda x, y: C("080a16"), lambda x, y: C("7ce05c") if (x * 7 + y * 3) % 17 < 3 else C("5c58a8"))
    def nid(x, y):
        m = min(x, 23 - x); e = ((m - 6.5) / 3.6) ** 2 + ((y - 15 - (m - 6.5) * .35) / 1.9) ** 2
        return C("fff0a0") if e < .12 else C("ff4a2c") if e < .62 else C("1a0c14") if e < 1.15 else base(x, y)
    spine = [([-.9, y, 2], [.9, y + 3, 3.4], "acc", None) for y in (7, 2.6, -1.8, -6.2)]
    spk = [([s * 6.6 - .8, y, 1.2], [s * 6.6 + .8, y + 3, 2.6], "acc", {"angle": s * -45, "axis": "z", "origin": [s * 6.6, y, 1.9]}) for s in (-1, 1) for y in (7, 2.4, -2.2, -6.8)]
    fang = [([s * 2.4 - .6, -14.4, 1.4], [s * 2.4 + .6, -10.6, 2.6], "acc", {"angle": s * 22.5, "axis": "z", "origin": [s * 2.4, -10.6, 2]}) for s in (-1, 1)]
    shield("nidhogg_scale_shield", nid, C("4c4a78"), C("1c1c38"), C("8c98a8"), C("e8f4d8"), C("2c2438"), {"plates": full, "boxes": rim + spine + spk + fang})

# ================================================================= 방패 (64칸 그림, UV 16 단위: 1 단위 = 4칸)
DISP = json.load(open(os.path.join(A, "models/item/scale_shield.json")))["display"]
BLOCK = json.load(open(os.path.join(A, "models/item/scale_shield_blocking.json")))["display"]
def shield(name, front, rim, rim_lo, accent, accent_hi, wood, extra, frame=True):
    T = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    for y in range(44):
        for x in range(24):
            T.putpixel((x, y), front(x, y)); pl = (x % 6 == 0); T.putpixel((24 + x, y), sh(wood, (.7 if pl else 1.0) + .14 * (rnd(x // 1, y // 4, 3) - .5) - .004 * y))
        for x in range(4): T.putpixel((48 + x, y), sh(mix(rim, rim_lo, x / 4), 1.1 - .3 * (y % 11 == 10) + .14 * (rnd(x, y, 5) - .5)))
    for y in range(12):
        for x in range(12): T.putpixel((52 + x, y), sh(wood, .8 + .2 * rnd(x, y // 3, 7)))
    for y in range(12, 24):
        for x in range(12): T.putpixel((52 + x, y), sh(mix(accent_hi, accent, (y - 12) / 11), 1 + .16 * (rnd(x, y, 9) - .5)))
    T.save(os.path.join(A, "textures/item", name + ".png"))
    def box(f, t, kind, rot=None):
        w, h, d = (t[k] - f[k] for k in range(3)); R = lambda a, b: ([12, 0, 12 + min(1, a), min(11, max(.5, b / 2))] if kind == "rim" else [13, 3, 13 + min(3, max(.5, a / 2)), 3 + min(3, max(.5, b / 2))] if kind == "acc" else [13, 0, 16, 3])
        e = {"from": f, "to": t, "faces": {n: {"uv": R(*s), "texture": "#s"} for n, s in (("north", (w, h)), ("south", (w, h)), ("east", (d, h)), ("west", (d, h)), ("up", (w, d)), ("down", (w, d)))}}
        if rot: e["rotation"] = rot
        return e
    E = []
    for (x0, y0, x1, y1, z) in extra["plates"]:       # 앞면 조각 (그림을 그 자리에서 잘라 씀)
        u0, u1, v0, v1 = (x0 + 6) / 2, (x1 + 6) / 2, (11 - y1) / 2, (11 - y0) / 2
        E.append({"from": [x0, y0, 1], "to": [x1, y1, z], "faces": {"south": {"uv": [u0, v0, u1, v1], "texture": "#s"}, "north": {"uv": [12 - u0, v0, 12 - u1, v1], "texture": "#s"}, **{n: {"uv": [12, v0, 12.5, v1] if n in ("east", "west") else [12, 0, 12.5, (x1 - x0) / 2], "texture": "#s"} for n in ("east", "west", "up", "down")}}})
    E.append(box([-1, -3, -5], [1, 3, 1], "wood")); E += [box(f, t, k, r) for f, t, k, r in extra["boxes"]]
    for sfx, d in (("", DISP), ("_blocking", BLOCK)): wjson(os.path.join(A, "models/item", name + sfx + ".json"), {"gui_light": "front", "textures": {"s": f"{NS}:item/{name}", "particle": f"{NS}:item/{name}"}, "elements": E, "display": d})
    wjson(os.path.join(A, "items", name + ".json"), {"model": {"type": "minecraft:condition", "property": "minecraft:using_item", "on_true": {"type": "minecraft:model", "model": f"{NS}:item/{name}_blocking"}, "on_false": {"type": "minecraft:model", "model": f"{NS}:item/{name}"}}})

def scale_front(base, hi, lo, edge):
    """늘어진 겹비늘: 한 장 = 8칸 폭, 5칸마다 한 줄. 위 줄이 아래 줄을 덮고 끝은 둥글고 밝다."""
    HALF = (4, 4, 4, 4, 4, 3.5, 2.5, 1.5); px = {}
    for r in range(9, -2, -1):
        for k in range(-1, 4):
            cx, y0 = k * 8 + (4 if r % 2 else 0) + 4, r * 5
            for j, hw in enumerate(HALF):
                for x in range(cx - 4, cx + 4):
                    d = abs(x + .5 - cx); y = y0 + j
                    if d > hw or not (0 <= x < 24 and 0 <= y < 44): continue
                    nxt = HALF[j + 1] if j + 1 < len(HALF) else 0
                    if j == 0 or (d > 3 and j < 4): c = lo(x, y)
                    elif d > nxt or j == len(HALF) - 1: c = edge(x, y)
                    elif x - cx in (-2, -1) and j in (3, 4) and not (x - cx == -2 and j == 4): c = hi(x, y)
                    else: c = sh(base(x, y), .8 + .075 * j - .03 * d)
                    px[(x, y)] = c
    return lambda x, y: px[(x, y)]

def shields():
    full = [(-6, -8, 6, 11, 2), (-5, -9.5, 5, -8, 2), (-4, -11, 4, -9.5, 2)]
    frame = [([-6.6, -8, .6], [-5.4, 11.6, 2.8], "rim", None), ([5.4, -8, .6], [6.6, 11.6, 2.8], "rim", None), ([-5.4, 10.4, .6], [5.4, 11.6, 2.8], "rim", None), ([-4, -11.6, .6], [4, -10.4, 2.8], "rim", None),
             ([-6.2, -9.8, .6], [-4.6, -7.8, 2.8], "rim", None), ([-5.2, -11.2, .6], [-3.6, -9.4, 2.8], "rim", None), ([4.6, -9.8, .6], [6.2, -7.8, 2.8], "rim", None), ([3.6, -11.2, .6], [5.2, -9.4, 2.8], "rim", None)]
    riv = [([x, y, 2.6], [x + 1, y + 1, 3.3], "acc", None) for x, y in ((-6.5, 10.5), (5.5, 10.5), (-5.9, -9.2), (4.9, -9.2))]
    g = lambda x, y: min(1, abs(x - 11.5) / 11 + .1); b = lambda x, y: mix(C("3cc49a"), C("1c5c9c"), g(x, y))
    shield("scale_shield", scale_front(b, lambda x, y: mix(b(x, y), C("ffffff"), .55), lambda x, y: C("0c2c4a"), lambda x, y: mix(C("9cf4d4"), C("4ca0d8"), g(x, y))), C("8c909c"), C("585c68"), C("a8acb8"), C("e4e8f2"), C("6e4c30"), {"plates": full, "boxes": frame + riv})
    vb = lambda x, y: mix(C("46544a"), C("262f2a"), g(x, y))
    horn = [([-7.6, 11, 1], [-6, 14, 2.6], "acc", {"angle": 22.5, "axis": "z", "origin": [-6, 11, 1.8]}), ([6, 11, 1], [7.6, 14, 2.6], "acc", {"angle": -22.5, "axis": "z", "origin": [6, 11, 1.8]})] + [([s * 6.4 - .7, y, 1.2], [s * 6.4 + .7, y + 1.8, 2.4], "acc", {"angle": s * -45, "axis": "z", "origin": [s * 6.4, y, 1.8]}) for s in (-1, 1) for y in (5.4, .4, -4.6)]
    ridge = [([-.8, y, 2], [.8, y + 3, 3], "acc", None) for y in (6.6, 2, -2.6, -7.2)]
    shield("venom_scale_shield", scale_front(vb, lambda x, y: mix(vb(x, y), C("ffffff"), .3), lambda x, y: C("0c120c"), lambda x, y: C("a4f02c") if y % 5 in (1, 2) else C("5cb01c")), C("5c5e66"), C("34363c"), C("2c5c24"), C("8ce03c"), C("4a3828"), {"plates": full, "boxes": frame + horn + ridge})
    # 대지거북: 타원 등딱지 (가로 줄마다 폭이 다른 판 + 가운데가 솟음)
    def hx(x, y):
        best = sorted((math.hypot((x + .5 - cx) * 1.0, (y + .5 - cy) * .86), q) for q, (cx, cy) in enumerate(((12, 9), (12, 22), (12, 35), (3, 14.5), (21, 14.5), (3, 28.5), (21, 28.5), (3, 2), (21, 2), (3, 42), (21, 42))))
        if best[1][0] - best[0][0] < 1.7: return sh(C("a07c48"), 1 + .16 * (rnd(x, y, 3) - .5))
        if best[0][1] == 0 and (abs(x - 11.5) <= 2.6 and 6 <= y <= 8 and not (abs(x - 11.5) < .6 and y == 6) or abs(x - 11.5) <= 1.6 and y == 9 or abs(x - 11.5) <= .6 and y == 10): return C("a8e06a")
        return sh(mix(C("8c9c44"), C("53632a"), min(1, best[0][0] / 8)), 1.06 + .16 * (rnd(x, y, 4) - .5))
    rows = [(9, 11, 2.6), (7, 9, 4.2), (4, 7, 5.4), (-4, 4, 6), (-7, -4, 5.4), (-9, -7, 4.2), (-11, -9, 2.6)]
    pl = [(-w, a, w, c, 2.2) for a, c, w in rows] + [(-w + 1.4, a, w - 1.4, c, 3.0) for a, c, w in rows[1:-1]] + [(-w + 2.8, a, w - 2.8, c, 3.6) for a, c, w in rows[2:-2]]
    bx = []
    for a, c, w in rows: bx += [([-w - .9, a, .7], [-w + .3, c, 3], "rim", None), ([w - .3, a, .7], [w + .9, c, 3], "rim", None)]
    bx += [([-2.6, 10.8, .7], [2.6, 11.9, 3], "rim", None), ([-2.6, -11.9, .7], [2.6, -10.8, 3], "rim", None)]
    shield("earth_turtle_shield", hx, C("dcc48c"), C("a88850"), C("8c9c44"), C("c0d06c"), C("6e4c30"), {"plates": pl, "boxes": bx})

def jangseung_shield():
    """장승 방패: 굵은 통나무 널 + 부릅뜬 눈·주먹코·앞니, 붉고 푸른 물감, 머리 위 관모."""
    W, WL, WD = C("a87848"), C("c89a64"), C("6e4a2a")
    def face(x, y):
        c = sh(mix(W, WD, .55 if (x * 3 + int(3 * rnd(x, 0, 1))) % 8 == 0 else .12 * rnd(x, y // 5, 2)), 1.06 - .1 * abs(x - 11.5) / 11.5 + .12 * (rnd(x, y, 3) - .5))
        d = lambda cx, cy, rx, ry: ((x + .5 - cx) / rx) ** 2 + ((y + .5 - cy) / ry) ** 2
        for cx in (6.5, 17.5):
            e = d(cx, 16.5, 4.2, 4.2)
            if e < 1: return C("1c1410") if d(cx + (.6 if cx < 12 else -.6), 16.8, 1.7, 1.7) < 1 else C("fff4dc") if e < .72 else C("b82c24")
            if d(cx, 10.6, 5.2, 1.9) < 1 and y < 11.4: return C("221814")
        if d(12, 23.4, 3.6, 4) < 1: return sh(C("c45838"), 1.15 - (x + y - 30) * .02)
        if 28 <= y <= 35 and abs(x - 11.5) < 8.4 - max(0, y - 32) * 1.1:
            return C("8c1c1c") if y in (28, 35) or abs(x - 11.5) > 7.2 - max(0, y - 32) * 1.1 else (C("fff4dc") if x % 3 else C("b8a47c")) if y < 31 or y > 32 else C("3a0c0c")
        if y >= 37: return sh(C("34508c") if (x // 3) % 2 else C("28406e"), 1.05 - .1 * rnd(x, y, 4))
        if y <= 4: return sh(C("2c2830"), 1.1 - .1 * rnd(x, y, 5))
        return c
    pl = [(-5.6, -11, 5.6, 7, 2.2), (-5.2, 7, 5.2, 9, 2.4), (-4, 9, 4, 11, 2.4)]
    bx = [([-6.4, -11.4, .6], [-5.4, 7.4, 2.7], "rim", None), ([5.4, -11.4, .6], [6.4, 7.4, 2.7], "rim", None), ([-6.4, 6.6, .6], [6.4, 7.7, 3.4], "acc", None), ([-6.4, -11.8, .6], [6.4, -10.6, 2.7], "rim", None),
          ([-1.7, -3, 2.2], [1.7, .6, 3.9], "acc", None), ([-4.6, 5.2, 2.2], [-1, 6.3, 3.3], "rim", {"angle": -22.5, "axis": "z", "origin": [-2.8, 5.7, 2.7]}), ([1, 5.2, 2.2], [4.6, 6.3, 3.3], "rim", {"angle": 22.5, "axis": "z", "origin": [2.8, 5.7, 2.7]})]
    shield("jangseung_shield", face, WL, WD, C("c45838"), C("e88858"), C("6e4c30"), {"plates": pl, "boxes": bx})

if __name__ == "__main__":
    if "spoils" in sys.argv: spoils(); spoil_shields()
    else: trinkets(); shields(); jangseung_shield(); spoils(); spoil_shields()
