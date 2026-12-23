# 시안: 요르문간드의 맹독갑옷 A·B, 레바테인 A·B (2026-12-23). 아직 게임에 넣지 않은 디자인.
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beast_armor3d as AR, armor3d_designs as D, beast_weapon3d as W, weapon3d_designs as WD
from armor3d_designs import *
from armor3d_designs import C, sh, mix, rnd

def jormungandr(v="A"):
    Cube, S = AR.Cube, AR.S
    if v == "A":   # 게임 속 세계뱀 그대로: 별이 박힌 남색 비늘, 금빛 배, 붉은 입, 보랏빛 독
        B, H, L = C("222a52"), C("3f4c86"), C("12162e"); G, GH, GL = C("d8a83c"), C("ffe08c"), C("8a6220"); R, RH = C("8c1c1e"), C("cc3230"); EY, VN, VH = C("4ff0f0"), C("8e3cd0"), C("d08cff"); spark = GH
    else:          # 비늘 아이템 색: 짙은 청록 비늘, 뼈빛 배, 형광 초록 독
        B, H, L = C("1f4a42"), C("3a7a68"), C("0f2622"); G, GH, GL = C("b8b088"), C("e8e2bc"), C("6e6848"); R, RH = C("2c6a24"), C("5cb830"); EY, VN, VH = C("d8ff4a"), C("6cd820"), C("d0ff70"); spark = VN
    sc = lambda s, r=.08: scales(B, L, H, spark, r, s, 4, 3); pl = lambda s: plate(B, H, L, s); gp = lambda s: plate(G, GH, GL, s); trim = lambda s: plate(B, H, L, s, G); red = plate(R, RH, sh(R, .6), 3); bl = lambda q: blade(B if q % 2 else sh(B, 1.2), H, L, VN if q % 3 == 0 else None, VH, q); und = cloth(C("231f2c") if v == "A" else C("1b2523"), C("14111b") if v == "A" else C("0e1514"), 1)
    belly = lambda face, i, j, w, h: sh(GL if j % 3 == 2 else GH if j % 3 == 0 else G, 1.04 - .1 * rnd(i, j, 3))
    fin = lambda s: (lambda face, i, j, w, h: None if face in ("up", "down") or (face in ("north", "south", "east", "west") and w > 1 and j >= h - (i + s) % 3) else sh(GH if i % 3 == 0 else mix(R, RH, j / max(1, h - 1)), 1))
    c = [skull(sc(1), 1.0, (1, 6), (3, 7)), torso(sc(2)), arm(und), hips(und), leg(und), boot(pl(3))]
    # ---- 투구: 벌린 뱀 머리가 이마를 덮는다
    c += [Cube("helm", -5, -11, -6, 10, 4, 11.4, sc(4)), Cube("helm", -4.2, -10.6, -10, 8.4, 3, 4.4, sc(5, .14)), Cube("helm", -3.2, -10.2, -11.6, 6.4, 2.4, 2, pl(6)), Cube("helm", -3.9, -7.8, -9.8, 7.8, .8, 4.4, red), Cube("helm", -4.4, -8.2, -10.2, 8.8, .8, .8, gp(7)),
          S(Cube("helm", -5.2, -10.2, -8.6, 1.2, 1.6, 2.2, solid(EY))), S(Cube("helm", -5.35, -9.9, -7.8, .5, 1, .7, solid(C("101018")))), S(Cube("helm", -5.4, -11.2, -9, 1.6, 1.2, 3.8, gp(8), 0)), S(Cube("helm", -1.6, -10.4, -11.9, .8, .8, .6, solid(C("101018"))))]
    c += [S(Cube("helm", -.7, 0, -.7, 1.4, 4.2, 1.4, bone(1), 0, pivot=(-2.8, -7.6, -9.6), rot=(.14, 0, .06), local=True)), S(Cube("helm", -.4, 0, -.4, .8, 1.3, .8, solid(VH), 0, pivot=(-2.8, -3.6, -9.1), rot=(.14, 0, 0), local=True)), S(Cube("helm", -.4, 0, -.4, .9, 2, .9, bone(2), 0, pivot=(-3.9, -7.6, -7), rot=(0, 0, .1), local=True))]
    for q in range(5): c.append(Cube("helm", -.7, -3.2 + q * .2, -.8, 1.4, 3.4 - q * .2, 1.8, gp(9 + q), 0, pivot=(0, -10.8 + q * .2 + max(0, q - 2) * 1.5, -5 + q * 2.6), rot=(-.6 - q * .22, 0, 0), local=True))
    for q in range(3): c.append(S(side("helm", -5.2, -9 + q * 2.6, 3.2 + q * .5, 5.2 - q * .8, 6 - q, fin(q), rz=.9 - q * .12, rx=.5, d=.7)))
    c += [S(Cube("helm", -5.7, -5.4, -5.6, 1.8, 5.8, 2, trim(12))), S(Cube("helm", -5.4, -.6, -6.6, 2.4, 1.8, 6.4, gp(13))), Cube("helm", -3.4, -.4, -7.2, 6.8, 1.6, 1.6, gp(14)), S(Cube("helm", -2.6, -1.8, -7, .8, 1.6, .8, bone(4)))]
    c += ring("helm", -5.2, -1, 5.2, 5.4, -4.6, 3.4, 4.2, [bl(1), bl(2), bl(3)], .22, 3, 2, "BRL")
    # ---- 갑옷: 금빛 배딱지 가슴 · 목을 두른 뱀 몸통 · 독 구슬
    c += [Cube("chest", -2.6, -.4, -4.2, 5.2, 11, 1.4, belly), S(Cube("chest", -5, -.6, -3.8, 2.6, 7.4, 1.2, trim(20)))]
    for r in range(3): c += [S(hang("chest", -3.7, 1.2 + r * 2.8, -4.2, 2.8, 3.6, bl(20 + r), rx=-.1, rz=-.12, d=.9))]
    c += diamond("chest", 0, 3, -4.7, 1.5, gem(VN), gp(21)) + ring("chest", -4.4, -3.1, 4.4, 3.2, 1, 3.4, 4.2, [bl(4), bl(5)], .1, 3, 1, "B") + ring("chest", -4.4, -3.1, 4.4, 3.1, 5, 3.4, 4.4, [bl(5), bl(7)], .1, 3, 1, "B")
    for q in range(5): c.append(Cube("chest", -.7, -2.8, -.8, 1.4, 3, 1.6, gp(22 + q), 0, pivot=(0, .8 + q * 2.3, 3.4), rot=(-1.0, 0, 0), local=True))
    co = [(-5, -2.2, -4.4, 4, 2.6, 3), (-1.6, -1.4, -5, 4.2, 2.6, 2.4), (2, -2.2, -4.4, 3.4, 2.6, 3), (3.8, -2.6, -2.2, 2.4, 2.6, 5), (-6.2, -2.6, -2.2, 2.4, 2.6, 5), (-5, -2.8, 2.6, 10, 2.8, 2.6)]
    c += [Cube("chest", *b, sc(30 + q, .16)) for q, b in enumerate(co)] + [Cube("chest", b[0] + .3, b[1] + b[4] - .5, b[2] - .15, b[3] - .6, .7, .5, gp(40 + q)) for q, b in enumerate(co[:3])]
    # ---- 어깨 겹판과 가시 · 팔뚝을 감은 뱀
    c += [Cube("rarm", -5.4, -4.4, -3.8, 7, 2.8, 7.6, trim(50)), Cube("rarm", -5.6, -1.9, -3.7, 5.6, 2.4, 7.4, trim(51), 0, pivot=(0, -1.9, 0), rot=(0, 0, .12)), Cube("rarm", -5.2, .5, -3.4, 5, 2.2, 6.8, trim(52), 0, pivot=(0, .5, 0), rot=(0, 0, .12))]
    for q, z in enumerate((-2.2, 0, 2.2)): c.append(Cube("rarm", -.7, -3.6 + abs(z) * .3, -.7, 1.4, 3.6 - abs(z) * .3, 1.4, gp(53 + q), 0, pivot=(-3.8, -4, z), rot=(0, 0, -.5), local=True))
    c += [Cube("rarm", -3.8, 3.4, -2.8, 5.6, 6.8, 5.6, pl(56))]
    for q in range(4): c.append(Cube("rarm", -4.3, -.8, -3.3, 6.6, 1.6, 6.6, sc(60 + q, .12), 0, pivot=(0, 4.2 + q * 1.75, 0), rot=(0, 0, .16 if q % 2 else -.16), local=True))
    c += [Cube("rarm", -5.2, 8.4, -4.2, 2.6, 2.2, 3.6, sc(66)), Cube("rarm", -5.35, 8.8, -3.6, .5, .8, .8, solid(EY)), Cube("rarm", -4.6, 10.4, -4.1, .6, 1.4, .6, bone(5)), Cube("rarm", -3.6, 10.4, -4.1, .6, 1.4, .6, bone(6))]
    # ---- 허리: 제 꼬리를 문 뱀(우로보로스) · 배딱지 앞자락 · 꼬리
    c += [Cube("belt", -5.4, 9, -3.6, 10.8, 2.2, 7.2, sc(70, .14)), Cube("belt", -5.5, 10.8, -3.7, 11, .6, 7.4, gp(71)), Cube("belt", -2.8, 8.4, -5, 3.8, 3.2, 1.8, sc(72)), Cube("belt", -2, 9, -5.3, .9, .9, .5, solid(EY)), Cube("belt", -.2, 9, -5.3, .9, .9, .5, solid(EY)), Cube("belt", 1, 9.2, -4.8, 2.6, 1.6, 1.2, gp(73))]
    c += [hang("belt", 0, 11, -3.9, 3.8, 8.4, belly, rx=-.1, d=1), S(hang("belt", -3.4, 10.8, -3.5, 3, 7, bl(74), rx=-.14, rz=.08, d=.9)), hang("belt", 0, 10.8, 3.6, 8.8, 6.4, sc(75), rx=.16, d=1)]
    c += [Cube("belt", -1.5, 0, -1.4, 3, 5.4, 2.8, sc(76), 0, pivot=(0, 11, 4), rot=(.5, 0, 0), local=True), Cube("belt", -1.1, 0, -1, 2.2, 5, 2, sc(77), 0, pivot=(0, 15.4, 6.4), rot=(.24, 0, .1), local=True), Cube("belt", -.7, 0, -.6, 1.4, 3.4, 1.2, gp(78), 0, pivot=(-.4, 20, 7.6), rot=(.1, 0, .2), local=True)]
    for r in range(3): c += [side("rgreave", -2.8, -1.2 + r * 2.1, 0, 6.2 - r * .4, 3.4, trim(80 + r), rz=.28 - r * .04, d=1), hang("rgreave", -1.2, -1 + r * 2.1, -2.8, 3, 3.2, bl(83 + r), rx=-.18, d=.9)]
    c += [Cube("rgreave", -2.5, 5.2, -3.7, 5, 3, 1.5, trim(88)), Cube("rgreave", -.7, 5, -4.6, 1.4, 2.2, 1.2, gp(89)), Cube("rgreave", -2.8, 8, -2.8, 5.6, 1, 5.6, gp(90))]
    # ---- 신발: 용암을 밟는 뱀 머리 장화 (달아오른 바닥)
    lava = lambda face, i, j, w, h: C("ffd860") if rnd(i, j, 4) > .72 else C("ff8420") if rnd(i, j, 4) > .35 else C("8a2408")
    c += toe(sc(91, .1)) + [Cube("rboot", -3.15, 11.7, -5.1, 6.3, 1, 8.3, lava), Cube("rboot", -3.2, 10.8, -5.05, 6.4, .9, 8.2, plate(L, B, sh(L, .7), 92)), Cube("rboot", -3.2, 6.8, -3.2, 6.2, 1.3, 6.4, gp(93)), Cube("rboot", -2.4, 9.4, -5.2, .8, .8, .5, solid(EY)), Cube("rboot", 1.6, 9.4, -5.2, .8, .8, .5, solid(EY)), Cube("rboot", -.6, 7.6, -4.4, 1.2, 2.4, 1.4, gp(94))]
    return c

def laevateinn(v="A"):
    B, Cv, grip = WD.B, WD.Cv, WD.grip
    if v == "A":   # 식은 용암: 검은 칼날의 갈라진 틈으로 불이 샌다
        cv = Cv(.7)
        def hw(y): return (2.5 + .55 * math.sin(y * 1.15) + .5 * (y > 22)) * (1 if y < 25 else max(0, (31 - y) / 6))
        crack = lambda y: math.sin(y * .95) * .75
        def cc(x, y):
            o = x - 8; w = hw(y); d = o - crack(y)
            if abs(o) > w - .7: return ("ffd860", "ff9a28", "f0601c")[int(y * .7 + (1 if o > 0 else 0)) % 3]
            if y > 28: return "ff9a28"
            if abs(d) < .36: return "fff0a8" if 8 < y < 24 else "ffb43c"
            if abs(d) < .95: return "c8401a"
            return "4a302a" if o < 0 else "2a1a18"
        cv.shape(lambda x, y: 6 <= y <= 31 and abs(x - 8) <= hw(y), cc, lambda x, y: .7 if abs(x - 8) > hw(y) - .75 else 1.3)
        for y, s in ((11, 1), (16.4, -1), (21.6, 1)): cv.path([(8 + s * 2.2, y), (8 + s * 4.2, y + 2.8)], lambda t: 1.7 * (1 - t) + .4, lambda t, o: "ffd860" if t > .6 else "ff8a20", .7)
        L = cv.boxes() + grip(-3, 4, ("2a1814", "7c2c14", "3a221a"), 1.6, 1.6, .7)
        L += [B(8, 3.8, 8, 4.4, 2.4, 2.8, "3a2a28"), B(8, 4.2, 8, 1.6, 1.6, 3.3, "ff8a20"), B(8, 4.6, 8, .8, .8, 3.5, "fff0a8"), B(8, -4.8, 8, 2.6, 2, 2.6, "3a2a28"), B(8, -4.4, 8, 1.3, 1.2, 2.9, "ff8a20")]
        for s in (-1, 1): L += [B(8 + s * 3.4, 3.8, 8, 2.8, 1.8, 2, "4e3a34", rot=s * 22.5, pivot=(8 + s * 2, 4.6, 8)), B(8 + s * 5.2, 5.2, 8, 1.7, 3, 1.6, "3a2a28"), B(8 + s * 5.4, 8, 8, 1.1, 2.2, 1.1, "c8b48c", rot=s * 22.5, pivot=(8 + s * 5.2, 8, 8)), B(8 + s * 3.2, 4.3, 8, .9, .8, 2.2, "ff8a20")]
        return L + [B(4.4, 26, 8, .8, .8, .8, "ff8a20"), B(12, 28, 8, .7, .7, .7, "ffd860"), B(5.2, 30, 8, .6, .6, .6, "ffb43c")]
    cv = Cv(.7)        # 타오르는 불꽃 날: 룬이 새겨진 금빛 심, 물결치는 불
    def e(y, s): return (2.0 + 1.25 * abs(math.sin(y * .62 + (0 if s > 0 else 1.2))) + (1.3 if 7 < y < 10 else 0)) * (1 if y < 23 else max(0, (31.5 - y) / 8.5))
    def cc(x, y):
        o = x - 8; w = e(y, 1 if o > 0 else -1)
        if abs(o) < .75 and y < 27: return ("5a1e10" if int(y * .8) % 3 == 1 and int(y * 2.9) % 2 else "fff2b8") if 9 < y < 25 else "ffe07a"
        t = (abs(o) - .7) / max(.1, w - .7); return "ffd24a" if t < .3 else "ff9a24" if t < .6 else "f05a18" if t < .85 else "b82a10"
    cv.shape(lambda x, y: 6 <= y <= 31.5 and abs(x - 8) <= e(y, 1 if x > 8 else -1), cc, lambda x, y: 1.3 if abs(x - 8) < .75 else .8)
    L = cv.boxes() + grip(-3, 4, ("3a1c14", "8a3418"), 1.5, 1.5, .8) + [B(8, 3.8, 8, 3.8, 2.2, 2.6, "2c2024"), B(8, 4.2, 8, 1.6, 1.5, 3.1, "ffd24a"), B(8, -4.6, 8, 2.2, 1.8, 2.2, "2c2024"), B(8, -5.8, 8, 1.2, 1.4, 1.2, "ff9a24")]
    for s in (-1, 1): L += [B(8 + s * 2.9, 4, 8, 2.4, 1.6, 1.8, "3e2e32"), B(8 + s * 4.6, 3.2, 8, 1.6, 2.2, 1.5, "2c2024", rot=-s * 22.5, pivot=(8 + s * 4, 4, 8)), B(8 + s * 5.5, 1.4, 8, 1.1, 2.4, 1.1, "2c2024"), B(8 + s * 5.5, .4, 8, .7, 1.2, .7, "ff9a24"), B(8 + s * 4.4, 5.4, 8, 1, 2.6, .8, "ff9a24", rot=s * 22.5, pivot=(8 + s * 4.2, 5.4, 8)), B(8 + s * 5.4, 7.2, 8, .7, 1.8, .6, "ffd24a", rot=s * 22.5, pivot=(8 + s * 5, 7.2, 8))]
    return L + [B(4, 25, 8, .8, .8, .8, "ff9a24"), B(12.4, 27.6, 8, .7, .7, .7, "ffd24a"), B(11.4, 30.4, 8, .6, .6, .6, "f05a18")]
