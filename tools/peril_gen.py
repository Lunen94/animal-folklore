# 독립 중간보스 (사흉: 혼돈·궁기·도올·도철 · 훔바바 · 가루다): 텍스처 + 아이템 + 루트테이블 + 태그 + 번역 + sounds.json
# 실행: python3 tools/peril_gen.py  (저장소 루트에서). 소리는 tools/peril_sounds.py
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, mix, wjson, save_item, outline, egg
from sea_mobs_gen import paint
from pattern_lib import fbm, vnoise, soft, shade, tiger, curls, tone as ptone


def save(T, name):
    T.img.save(os.path.join(A, "textures", "entity", f"{name}.png"))


BRONZE, BRONZE_D, BRONZE_L, VERD = (150, 110, 60), (100, 70, 36), (196, 156, 90), (70, 130, 110)


def hundun():
    """혼돈: 얼굴 없는 붉은 자루 몸. 가운데는 누렇게 달아오르고 가장자리는 불꽃처럼 일렁인다 (사흉도의 둥근 불덩이 느낌)."""
    T = Tex(128, 64, 9301)
    SACK, RED, DEEP = (232, 168, 70), (206, 72, 38), (150, 40, 26)

    def body(k, x, y, w, h):
        r = math.hypot(x - (w - 1) / 2, y - (h - 1) / 2) / (w / 2)
        r += (fbm(x, y, 3.0, 9311 + len(k)) - 0.5) * 0.5               # 불꽃처럼 일렁이는 경계
        c = mix(SACK, RED, (r - 0.25) * 1.6) if r < 0.9 else mix(RED, DEEP, (r - 0.9) * 2.5)
        return soft(c, x, y, 6, 3.0, 9312)                              # 얼굴은 없다
    paint(T, 0, 0, 14, 12, 14, body)
    paint(T, 0, 26, 2, 4, 2, lambda k, x, y, w, h: soft((110, 50, 28), x, y, 5) if y >= 3 else soft(RED, x, y, 6))
    def wing(k, x, y, w, h):                                           # 날개 넷: 끝으로 갈수록 노란 불꽃 혀
        if k not in ("top", "bottom"): return DEEP
        t = x / max(1, w - 1) + (vnoise(x, y, 2.0, 9313) - 0.5) * 0.5
        return soft(mix(RED, (250, 196, 80), t), x, y, 6, 2.0, 9314)
    paint(T, 8, 26, 10, 1, 6, wing)
    save(T, "hundun")


def qiongqi():
    """궁기: 검붉은 털에 끝이 가는 검은 범 줄, 엷은 배, 잿빛 푸른 깃의 날개."""
    T = Tex(128, 64, 9302)
    FUR, STRIPE, BELLY = (156, 58, 38), (34, 18, 18), (214, 176, 136)
    WING, WING_D = (96, 110, 128), (52, 60, 74)

    def fur(x, y, k, h=8, salt=0):
        if k == "bottom": return soft(BELLY, x, y, 5, 4.0, 9320)
        c = shade(FUR, BELLY, k, y, h, 9321 + salt, x, 6)
        if k == "top":
            return soft(STRIPE, x, y, 4) if tiger(y, x, 4.5, 0.3, 9322 + salt) else c
        if k in ("west", "east") and y / max(1, h - 1) < 0.78 and tiger(x, y, 4.5, 0.32, 9323 + salt):
            return soft(STRIPE, x, y, 4)
        return c
    paint(T, 0, 0, 8, 8, 18, lambda k, x, y, w, h: fur(x, y, k, h))

    def head(k, x, y, w, h):
        if k == "north" and y == 2 and x in (1, 5): return (250, 210, 40)
        if k == "north" and y >= 5: return soft(BELLY, x, y, 4)
        if k == "north" and y < 2 and tiger(x, y, 3.0, 0.3, 9324): return STRIPE    # 이마 줄
        return fur(x, y, k, h, 1)
    paint(T, 52, 0, 7, 7, 6, head)
    paint(T, 78, 0, 4, 3, 2, lambda k, x, y, w, h: (40, 20, 20) if (k == "north" and y == 0) else soft(BELLY, x, y, 4))

    def wing(k, x, y, w, h):                                           # 칸칸이 겹친 깃, 끝으로 갈수록 짙어짐
        if k not in ("top", "bottom"): return WING_D
        c = mix(WING, WING_D, x / max(1, w - 1) * 0.8)
        j = int(vnoise(x, 0, 2.0, 9325) * 2)
        if (y + j) % 3 == 2: c = mix(c, WING_D, 0.35)
        return soft(c if k == "top" else mix(c, (160, 170, 180), 0.3), x, y, 5, 3.0, 9326)
    paint(T, 12, 26, 14, 1, 9, wing)
    paint(T, 58, 26, 2, 12, 2, lambda k, x, y, w, h: soft(STRIPE, x, y, 4) if tiger(y, x, 3.5, 0.35, 9327) else soft(FUR, x, y, 6))
    paint(T, 0, 26, 3, 9, 3, lambda k, x, y, w, h: (40, 30, 30) if y >= 8 else fur(x, y, k, h, 2))
    save(T, "qiongqi")


def taowu():
    """도올: 범의 몸(누런 바탕에 검은 범 줄), 성난 사람 얼굴을 덮수룩한 검은 갈기가 감싸고, 긴 꼬리 끝은 검은 털뭉치."""
    T = Tex(128, 64, 9303)
    FUR, STRIPE, BELLY, MANE = (196, 128, 58), (40, 28, 22), (230, 206, 160), (52, 44, 40)

    def fur(x, y, k, h=9, salt=0):
        if k == "bottom": return soft(BELLY, x, y, 5, 4.0, 9330)
        c = shade(FUR, BELLY, k, y, h, 9331 + salt, x, 6)
        if k == "top" and tiger(y, x, 5.0, 0.3, 9332 + salt): return soft(STRIPE, x, y, 4)
        if k in ("west", "east") and y / max(1, h - 1) < 0.8 and tiger(x, y, 5.0, 0.3, 9333 + salt): return soft(STRIPE, x, y, 4)
        return c
    mane = lambda x, y, salt=0: ptone(MANE, (vnoise(x, y * 0.35, 1.6, 9334 + salt) - 0.5) * 30)   # 결 따라 흐르는 갈기
    paint(T, 0, 0, 9, 9, 20, lambda k, x, y, w, h: fur(x, y, k, h))

    def head(k, x, y, w, h):
        if k == "north":                                          # 험상궂은 범 얼굴: 치켜 찢어진 눈썹, 노려보는 금빛 눈, 콧등 주름
            FACE, FACE_D, BLK = (204, 126, 54), (150, 84, 36), (26, 18, 16)
            if x in (0, 7) or y == 0: return mane(x, y)          # 갈기 테두리
            if (x, y) in ((1, 1), (2, 1), (3, 2), (6, 1), (5, 1), (4, 2)): return BLK   # 가운데로 내리꽂힌 눈썹
            if y == 3 and x in (1, 6): return (255, 196, 40)       # 금빛 눈
            if y == 3 and x in (2, 5): return BLK                  # 좁은 동공
            if y == 2 and x in (1, 2, 5, 6): return FACE_D         # 눈 위 그늘
            if y == 4 and x in (1, 2, 5, 6): return FACE_D         # 눈 밑 그늘
            if x in (3, 4) and y in (3, 4): return FACE_D          # 콧등 주름
            if y == 1 and x in (3, 4): return BLK                  # 이마의 범 줄
            if y >= 5 and x in (1, 6): return STRIPE               # 볼의 범 줄
            return soft(FACE, x, y, 4)
        return mane(x, y, 1)
    paint(T, 58, 0, 8, 8, 7, head)
    def muzzle(k, x, y, w, h):                                    # 주둥이 6x3x3: 앞은 코·윗니·송곳니·붉은 입속
        TAN, BLK = (226, 190, 140), (26, 18, 16)
        if k == "north":
            if y == 0: return BLK if x in (2, 3) else TAN          # 검은 코
            if y == 1: return (240, 232, 210) if x not in (0, 5) else TAN   # 윗니
            return (240, 232, 210) if x in (1, 4) else (120, 20, 24)   # 송곳니 + 붉은 입속
        if k == "top": return BLK if (y == h - 1 and x in (2, 3)) else soft((204, 126, 54), x, y, 4)
        if k in ("west", "east") and y == 2: return (120, 20, 24)   # 벌어진 입꼬리
        if k == "bottom": return (100, 20, 22)
        return TAN
    paint(T, 92, 0, 6, 3, 3, muzzle)
    paint(T, 88, 0, 1, 4, 1, lambda k, x, y, w, h: (236, 226, 196))
    paint(T, 16, 29, 2, 2, 10, lambda k, x, y, w, h: mane(x, y, 2) if (k in ("north", "south") or x >= 6) else fur(x, y, k, 2, 3))
    paint(T, 0, 29, 4, 8, 4, lambda k, x, y, w, h: (40, 34, 30) if y >= 7 else fur(x, y, k, h, 4))
    save(T, "taowu")


def taotie():
    """도철: 잿빛 녹색 가죽에 붉은 얼룩, 등줄기는 짙고, 몸은 곱슬 털. 뼈빛 뿔에는 마디가 지고, 부릅뜬 금빛 눈과 큰 이빨."""
    T = Tex(128, 64, 9304)
    HIDE, HIDE_D, RUST, BONE, WOOL = (92, 104, 88), (54, 62, 54), (150, 64, 48), (226, 214, 184), (120, 124, 104)

    def hide(x, y, k="west", h=12, salt=0):
        c = shade(HIDE, (150, 150, 126), k, y, h, 9340 + salt, x, 7)
        if fbm(x, y, 3.5, 9341 + salt) > 0.64: c = soft(mix(c, RUST, 0.6), x, y, 6)   # 붉은 얼룩
        return c

    def head(k, x, y, w, h):
        if k == "north":
            cx = abs(x - 7.5)
            if 2 <= y <= 4 and 2.5 <= cx <= 5.5:
                return (250, 210, 80) if (y == 3 and 3 <= cx <= 4) else (30, 24, 18)   # 부릅뜬 큰 눈
            if y == 1 and 2 <= cx <= 6: return HIDE_D                                   # 찌푸린 눈두덩
            if y >= 9 and int(cx) % 2 == 0: return BONE                                 # 윗니
            return hide(x, y, k, h, 1)
        return hide(x, y, k, h, 2)
    paint(T, 0, 0, 16, 12, 12, head)
    paint(T, 56, 0, 2, 8, 2, lambda k, x, y, w, h: ptone(BONE, -18 if y % 2 == 0 else 0) if y >= 2 else ptone(BONE, -40))   # 마디진 뿔
    paint(T, 0, 24, 14, 2, 10, lambda k, x, y, w, h: (BONE if (k == "north" or (k == "top" and y == 0)) and x % 2 == 0 else ((120, 30, 30) if k == "top" else hide(x, y, k, 2, 3))))
    def wool(k, x, y, w, h):                                        # 곱슬곱슬한 몸 털
        if k == "bottom": return soft(HIDE_D, x, y, 5)
        return ptone(soft(WOOL, x, y, 6, 4.0, 9342), curls(x, y, 9343) * 18)
    paint(T, 48, 24, 12, 10, 10, wool)
    paint(T, 0, 36, 3, 8, 3, lambda k, x, y, w, h: (40, 30, 24) if y >= 7 else hide(x, y, k, h, 4))
    save(T, "taotie")


def humbaba():
    T = Tex(128, 64, 9305)
    SKIN, SKIN_D, MANE, MOSS = (160, 120, 90), (120, 86, 60), (110, 70, 30), (80, 110, 50)

    def head(k, x, y, w, h):
        if k == "north":                                          # 얽힌 창자처럼 구불구불한 얼굴
            if y == 2 and x in (1, 2, 5, 6): return (250, 200, 50) if x in (2, 5) else (40, 20, 20)
            if y == 6 and 1 <= x <= 6: return (60, 20, 20) if x % 2 else (236, 220, 190)
            return (170, 70, 60) if (x + y * 2) % 3 == 0 else (200, 120, 100) if (x * 2 + y) % 4 == 0 else SKIN
        return SKIN_D
    paint(T, 0, 0, 8, 8, 8, head)
    paint(T, 32, 0, 10, 10, 6, lambda k, x, y, w, h: None if k == "north" and 1 <= x <= 8 and 1 <= y <= 8 else (MANE if (x + y) % 3 else (80, 50, 20)))
    paint(T, 0, 16, 10, 12, 6, lambda k, x, y, w, h: MOSS if (k == "south" and (x + y) % 3 == 0) else (SKIN if (x * 3 + y) % 5 else SKIN_D))
    paint(T, 32, 16, 4, 13, 4, lambda k, x, y, w, h: MANE if y < 3 else (SKIN if (x + y) % 4 else SKIN_D))
    paint(T, 48, 16, 4, 3, 4, lambda k, x, y, w, h: (30, 24, 20) if (k == "north" or y == 2) else SKIN_D)
    SCALE, SCALE_D, CLAW, HORN, HORN_D = (210, 170, 70), (170, 130, 50), (40, 34, 30), (226, 214, 180), (170, 150, 110)
    SNAKE, SNAKE_D = (90, 120, 60), (50, 76, 40)
    # 독수리 다리: 위는 털, 아래는 누런 비늘
    paint(T, 64, 16, 5, 10, 5, lambda k, x, y, w, h: (MANE if y < 4 else (SCALE if (x + y) % 2 else SCALE_D)))
    paint(T, 88, 16, 6, 2, 6, lambda k, x, y, w, h: CLAW if (k == "north" and x % 2 == 0) or (k == "up" and y == 0) else (SCALE if (x + y) % 2 else SCALE_D))
    paint(T, 88, 26, 2, 2, 3, lambda k, x, y, w, h: CLAW if k == "south" else SCALE_D)
    # 소뿔: 뿌리는 짙고 끝은 상아빛
    paint(T, 64, 0, 4, 2, 2, lambda k, x, y, w, h: HORN_D if (k in ("east", "west") or (x + y) % 3 == 0) else HORN)
    paint(T, 80, 0, 2, 4, 2, lambda k, x, y, w, h: (60, 50, 40) if (k == "up" or y == 0) else (HORN if y < 3 else HORN_D))
    # 뱀 꼬리: 등은 짙은 비늘, 배는 밝은 띠
    def snake(k, x, y, w, h):
        if k == "down": return (200, 190, 130) if y % 2 else (170, 160, 100)
        return SNAKE if (x + y) % 2 else SNAKE_D
    paint(T, 0, 36, 3, 3, 8, snake)
    paint(T, 24, 36, 2, 2, 7, snake)
    def shead(k, x, y, w, h):
        if k == "south":                                           # 꼬리 끝(뒤쪽)이 뱀의 얼굴
            if y == 0 and x in (0, 2): return (250, 210, 40)
            if y == 2: return (120, 20, 20) if x == 1 else SNAKE_D
            return SNAKE
        return snake(k, x, y, w, h)
    paint(T, 44, 36, 3, 3, 4, shead)
    save(T, "humbaba")


def garuda():
    T = Tex(128, 64, 9306)
    GOLD, GOLD_D, RED, SKIN = (236, 190, 60), (190, 140, 30), (180, 40, 40), (210, 160, 90)

    def head(k, x, y, w, h):
        if k in ("north", "west", "east") and y == 2 and (k != "north" or x in (1, 4)): return (250, 250, 220) if k != "north" else (30, 20, 10)
        return (240, 230, 210) if y > 3 else GOLD_D                 # 흰 목털, 금빛 머리
    paint(T, 0, 0, 6, 7, 7, head)
    paint(T, 26, 0, 2, 3, 3, lambda k, x, y, w, h: (240, 200, 60) if y < 2 else (200, 150, 40))
    paint(T, 36, 0, 7, 2, 7, lambda k, x, y, w, h: ((60, 160, 200) if (k != "top" and x % 3 == 1 and y == 0) else GOLD))   # 보석 박힌 금관
    paint(T, 0, 14, 8, 12, 5, lambda k, x, y, w, h: (GOLD if y < 2 else RED if y > 6 else SKIN))
    paint(T, 26, 14, 3, 12, 3, lambda k, x, y, w, h: GOLD if y in (3, 4, 9) else SKIN)
    paint(T, 38, 14, 4, 12, 4, lambda k, x, y, w, h: (40, 30, 20) if y >= 11 else (GOLD_D if y >= 6 else RED))

    def wing(k, x, y, w, h):
        if k in ("north", "south"):
            if y >= h - 3 and (x * 2) % 3 == 0: return None          # 깃 끝
            return GOLD if (x + y // 3) % 3 else (RED if y < 4 else GOLD_D)
        return GOLD_D
    paint(T, 0, 31, 16, 20, 1, wing)
    save(T, "garuda")


def shun():
    T = Tex(128, 64, 9307)
    YEL, YEL_D, YEL_L, RED, BLK, JADE = (226, 180, 50), (176, 130, 30), (246, 216, 110), (170, 40, 40), (34, 30, 34), (120, 200, 160)
    SKIN, SKIN_D, BEARD = (214, 170, 130), (180, 136, 100), (60, 56, 56)

    from pattern_lib import soft
    def robe(x, y, k):
        return soft(YEL, x, y, 6, 3.0, 9307)                                          # 민바탕 황색 비단 (점무늬 없이 옅은 결만)

    # 용 보 (둥근 흉배): 금빛 테두리 안 상아빛 바탕에 서린 검붉은 용, 붉은 여의주
    GOLD, IVORY, DRAG, PEARL = (196, 140, 34), (242, 228, 186), (86, 46, 30), (200, 44, 40)
    ROUNDEL = [".ooooo.",
               "oiDDiio",
               "oDiiDPo",
               "oiDDDio",
               "oDiiiDo",
               "oiDDDio",
               ".ooooo."]
    def roundel(x, y, cx, cy):
        u, v = x - cx, y - cy
        if 0 <= u < 7 and 0 <= v < 7:
            return {"o": GOLD, "i": IVORY, "D": DRAG, "P": PEARL}.get(ROUNDEL[v][u])
        return None
    SMALL = [".o.", "oDo", ".o."]
    def small(x, y, cx, cy):
        u, v = x - cx, y - cy
        if 0 <= u < 3 and 0 <= v < 3:
            return {"o": GOLD, "D": DRAG}.get(SMALL[v][u])
        return None

    def body(k, x, y, w, h):
        if y == 10: return BLK
        if y == 11: return RED
        if k in ("north", "south"):
            r = roundel(x, y, 2, 2)                                                   # 가슴·등의 용 보
            if r: return r
        return robe(x, y, k)

    def skirt(k, x, y, w, h):
        if y >= h - 1: return RED
        if y == h - 2: return GOLD                                                    # 금빛 단
        if k in ("north", "south"):
            r = roundel(x, y, 3 if k == "north" else 2, 2)                            # 아랫자락 용 보
            if r: return r
        return robe(x, y, k)

    def sleeve(k, x, y, w, h):
        if k in ("west", "east"):
            r = small(x, y, 0, 1)                                                     # 어깨의 작은 용 보
            if r: return r
        return robe(x, y, k)

    def head(k, x, y, w, h):
        if k == "north":
            if y == 3 and x in (1, 2, 5, 6): return BLK if x in (2, 5) else (240, 236, 226)   # 겹눈동자: 검은 눈동자 둘
            if y == 3 and x in (3, 4): return SKIN_D
            if y == 2 and x in (1, 2, 5, 6): return BEARD                                    # 눈썹
            if y >= 5 and x in (1, 6): return BEARD                                          # 구레나룻
            if y == 6 and x in (2, 5): return BEARD                                          # 콧수염
            if y == 5 and x in (3, 4): return SKIN_D
            return SKIN
        if k == "top": return BLK
        if y < 3: return BLK                                                                 # 상투 튼 검은 머리
        return BEARD if k != "south" and y >= 5 and x in (0, w - 1) else (BLK if k == "south" else SKIN)
    paint(T, 0, 0, 8, 8, 8, head)
    paint(T, 32, 0, 12, 1, 14, lambda k, x, y, w, h: (YEL if (x + y) % 3 else YEL_D) if k == "top" else BLK)        # 면류관 판
    paint(T, 84, 0, 6, 4, 6, lambda k, x, y, w, h: BLK if y else YEL)
    paint(T, 108, 0, 1, 5, 1, lambda k, x, y, w, h: (RED, JADE, YEL, JADE, RED)[y % 5])                            # 구슬 줄
    paint(T, 112, 0, 4, 5, 1, lambda k, x, y, w, h: BEARD if (x + y) % 3 else (90, 86, 86))
    paint(T, 0, 16, 10, 12, 6, body)                                                  # 저고리 (검은 허리띠 · 붉은 띠)
    paint(T, 32, 16, 12, 12, 8, skirt)
    paint(T, 72, 16, 4, 12, 4, lambda k, x, y, w, h: SKIN if y >= 11 else sleeve(k, x, y, w, h))
    paint(T, 88, 16, 6, 6, 6, lambda k, x, y, w, h: RED if y >= 5 else (GOLD if y == 4 else robe(x, y + 3, k)))   # 넓은 소맷부리
    paint(T, 88, 28, 4, 2, 5, lambda k, x, y, w, h: BLK if y else RED)
    paint(T, 0, 36, 2, 24, 2, lambda k, x, y, w, h: YEL if y % 6 == 0 else (130, 80, 40))
    paint(T, 8, 36, 4, 6, 1, lambda k, x, y, w, h: JADE if (x + y) % 3 else (90, 170, 130))
    save(T, "shun")


def items():
    def blob(seed, fn, oc=(30, 30, 36)):
        T = Tex(16, 16, seed)
        for x in range(16):
            for y in range(16):
                c = fn(x, y)
                if c: T.px(x, y, c, 4)
        outline(T, oc)
        return T.img
    save_item("hundun_heart", blob(9401, lambda x, y: mix((226, 176, 70), (210, 70, 40), math.hypot(x - 7.5, y - 8) / 6) if math.hypot(x - 7.5, y - 8) < 6 else None))
    save_item("qiongqi_wing", blob(9402, lambda x, y: ((60, 30, 30) if (x + y) % 4 == 0 else (110, 40, 40)) if y >= 2 and y <= 14 and x >= 2 and y >= 16 - x else None))
    save_item("taowu_tusk", blob(9403, lambda x, y: (236, 226, 196) if abs(y - (14 - x * 0.9 + 0.04 * (x - 7) ** 2)) <= 1.3 and 2 <= x <= 13 else None))
    save_item("taotie_horn", blob(9404, lambda x, y: (BRONZE_L if (x + y) % 3 else VERD) if abs(x - (4 + y * 0.5)) <= 1.6 - y * 0.05 and 1 <= y <= 14 else None))
    save_item("humbaba_aura", blob(9405, lambda x, y: ((255, 240, 160) if math.hypot(x - 7.5, y - 7.5) < 2 else (236, 200, 90)) if math.hypot(x - 7.5, y - 7.5) < 6 and (math.hypot(x - 7.5, y - 7.5) < 2.5 or int(math.atan2(y - 7.5, x - 7.5) * 7 / math.pi) % 2 == 0) else None, (120, 90, 20)))
    save_item("garuda_feather", blob(9406, lambda x, y: ((180, 40, 40) if abs(x - y) == 0 else ((236, 190, 60) if (x + y) % 3 else (190, 140, 30))) if abs(x - y) <= 2 and 1 <= x <= 14 else None))
    save_item("shun_essence", blob(9408, lambda x, y: ((255, 250, 210) if math.hypot(x - 7.5, y - 7.5) < 2 else mix((246, 216, 110), (120, 200, 160), math.hypot(x - 7.5, y - 7.5) / 5.5)) if math.hypot(x - 7.5, y - 7.5) < 5.5 else None, (120, 90, 20)))
    for name, base, dark, spot in (("shun", (226, 180, 50), (34, 30, 34), (170, 40, 40)), ("hundun", (226, 176, 70), (210, 70, 40), (240, 120, 60)), ("qiongqi", (150, 60, 40), (40, 20, 20), (110, 40, 40)),
                                   ("taowu", (110, 100, 84), (76, 68, 56), (236, 226, 196)), ("taotie", BRONZE, VERD, (250, 230, 120)),
                                   ("humbaba", (160, 120, 90), (80, 110, 50), (250, 200, 50)), ("garuda", (236, 190, 60), (180, 40, 40), (60, 160, 200))):
        save_item(f"{name}_spawn_egg", egg(name, base, dark, spot))


def data():
    def drop(item, lo, hi, loot_lo=0, loot_hi=1):
        return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": loot_lo, "max": loot_hi}}]}]}

    def loot(name, pools):
        wjson(os.path.join(D, "loot_table", "entities", f"{name}.json"), {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{name}"})
    loot("hundun", [drop(f"{NS}:hundun_heart", 2, 2), drop("minecraft:gold_ingot", 4, 8)])
    loot("qiongqi", [drop(f"{NS}:qiongqi_wing", 2, 2), drop("minecraft:phantom_membrane", 3, 6)])
    loot("taowu", [drop(f"{NS}:taowu_tusk", 2, 2), drop("minecraft:leather", 6, 10)])
    loot("taotie", [drop(f"{NS}:taotie_horn", 2, 2), drop("minecraft:copper_ingot", 8, 16), drop("minecraft:emerald", 3, 6)])
    loot("humbaba", [drop(f"{NS}:humbaba_aura", 2, 2), drop("minecraft:spruce_log", 8, 16), drop("minecraft:moss_block", 4, 8)])
    loot("garuda", [drop(f"{NS}:garuda_feather", 2, 2), drop("minecraft:gold_ingot", 4, 8), drop("minecraft:feather", 6, 10)])
    loot("shun", [])
    wjson(os.path.join(D, "tags", "entity_type", "serpents.json"), {"values": [f"{NS}:basilisk", f"{NS}:imugi", f"{NS}:azure_dragon"]})

    sp = os.path.join(A, "sounds.json")
    snd = json.load(open(sp, encoding="utf-8"))
    def ev(key, files, dist, sub):
        snd[key] = {"subtitle": f"subtitles.{NS}.{sub}", "sounds": [{"name": f"{NS}:{f}", "attenuation_distance": dist} for f in files]}
    ev("entity.hundun.song", ["peril/hundun_song1", "peril/hundun_song2"], 48, "hundun.song")
    ev("entity.peril.roar", ["peril/roar1", "peril/roar2"], 64, "peril.roar")
    ev("entity.taotie.gulp", ["peril/taotie_gulp1", "peril/taotie_gulp2"], 32, "taotie.gulp")
    ev("entity.humbaba.roar", ["peril/humbaba_roar"], 96, "humbaba.roar")
    ev("entity.garuda.cry", ["peril/garuda_cry1", "peril/garuda_cry2"], 96, "garuda.cry")
    ev("entity.shun.song", ["peril/shun_song"], 64, "shun.song")
    ev("entity.shun.gong", ["peril/shun_gong"], 96, "shun.gong")
    wjson(sp, snd)


LANG_KO = {
    "entity.animalfolklore.hundun": "혼돈", "entity.animalfolklore.qiongqi": "궁기", "entity.animalfolklore.taowu": "도올",
    "entity.animalfolklore.taotie": "도철", "entity.animalfolklore.humbaba": "훔바바", "entity.animalfolklore.garuda": "가루다",
    "item.animalfolklore.hundun_spawn_egg": "혼돈 생성 알", "item.animalfolklore.qiongqi_spawn_egg": "궁기 생성 알",
    "item.animalfolklore.taowu_spawn_egg": "도올 생성 알", "item.animalfolklore.taotie_spawn_egg": "도철 생성 알",
    "item.animalfolklore.humbaba_spawn_egg": "훔바바 생성 알", "item.animalfolklore.garuda_spawn_egg": "가루다 생성 알",
    "item.animalfolklore.hundun_heart": "혼돈의 심장", "tooltip.animalfolklore.hundun_heart.0": "얼굴 없는 흉수의 심장. 쥐고 있으면 귓가에 노랫소리가 들린다",
    "item.animalfolklore.qiongqi_wing": "궁기의 날개깃", "tooltip.animalfolklore.qiongqi_wing.0": "날개 달린 범의 검붉은 날개막",
    "item.animalfolklore.taowu_tusk": "도올의 엄니", "tooltip.animalfolklore.taowu_tusk.0": "아무리 두드려도 휘지 않는 고집 센 엄니",
    "item.animalfolklore.taotie_horn": "도철의 뿔", "tooltip.animalfolklore.taotie_horn.0": "청동처럼 녹청이 핀 뿔",
    "item.animalfolklore.humbaba_aura": "훔바바의 광휘", "tooltip.animalfolklore.humbaba_aura.0": "삼나무 숲 수호자가 두른 일곱 겹 빛 가운데 한 조각",
    "item.animalfolklore.garuda_feather": "가루다의 금빛 깃", "tooltip.animalfolklore.garuda_feather.0": "해처럼 빛나는 새들의 왕의 깃털",
    "message.animalfolklore.hundun.dance": "혼돈이 노래하며 춤추자 사방이 뒤죽박죽이 된다!",
    "message.animalfolklore.hundun.hole": "혼돈에게 구멍이 뚫렸다 (%s/7)",
    "message.animalfolklore.hundun.seven": "일곱 구멍이 다 뚫렸다! 혼돈이 죽어 간다",
    "message.animalfolklore.taowu.dazed": "벽에 머리를 박은 도올이 멍하니 서 있다!",
    "message.animalfolklore.taotie.stuffed": "너무 많이 삼킨 도철의 배가 터질 듯하다!",
    "message.animalfolklore.humbaba.woken": "숲의 나무를 베자 훔바바가 깨어났다!",
    "message.animalfolklore.humbaba.aura": "훔바바의 광휘를 한 겹 벗겼다 (남은 광휘 %s)",
    "message.animalfolklore.humbaba.bare": "일곱 광휘를 모두 벗겼다! 이제 훔바바가 다친다",
    "message.animalfolklore.humbaba.heard": "훔바바가 그 소리를 들었다! 숲의 수호자가 다가온다",
    "message.animalfolklore.humbaba.glare": "훔바바의 눈이 번뜩인다 — 눈을 돌려라!",
    "message.animalfolklore.humbaba.petrified": "훔바바의 눈을 보고 몸이 굳었다",
    "message.animalfolklore.garuda.amrita": "가루다가 불사의 감로를 마셨다!",
    "subtitles.animalfolklore.hundun.song": "혼돈이 노래함",
    "subtitles.animalfolklore.peril.roar": "흉수가 포효함",
    "subtitles.animalfolklore.taotie.gulp": "도철이 꿀꺽 삼킴",
    "subtitles.animalfolklore.humbaba.roar": "훔바바가 포효함",
    "subtitles.animalfolklore.garuda.cry": "가루다가 외침",
    "entity.animalfolklore.shun": "순임금", "item.animalfolklore.shun_spawn_egg": "순임금 생성 알",
    "item.animalfolklore.shun_essence": "순임금의 진기", "tooltip.animalfolklore.shun_essence.0": "천하를 바로잡은 성군의 덕이 맺힌 구슬",
    "message.animalfolklore.shun.arrive": "사흉의 증표에 이끌려 하늘에서 순임금이 내려온다",
    "message.animalfolklore.shun.name": "<순임금> ",
    "message.animalfolklore.shun.need": "사방 끝으로 쫓아낸 사흉이 다시 풀려났네. 아직 %s이(가) 모자라는군. 사흉의 증표 넷을 모두 가져와 주게.",
    "message.animalfolklore.shun.thanks": "오오, 혼돈·궁기·도올·도철을 다시 봉인해 주었구먼. 참으로 고맙네.",
    "message.animalfolklore.shun.reward": "천하를 대신해 내 작은 정성을 받아 주게.",
    "message.animalfolklore.shun.warning": "하지만 사흉은 언젠가 또다시 사방의 끝을 빠져나올 걸세.",
    "message.animalfolklore.shun.farewell": "그때가 오면, 다시 잘 부탁하네.",
    "subtitles.animalfolklore.shun.song": "오현금 소리",
    "subtitles.animalfolklore.shun.gong": "징이 울림",
}
LANG_EN = {
    "entity.animalfolklore.hundun": "Hundun", "entity.animalfolklore.qiongqi": "Qiongqi", "entity.animalfolklore.taowu": "Taowu",
    "entity.animalfolklore.taotie": "Taotie", "entity.animalfolklore.humbaba": "Humbaba", "entity.animalfolklore.garuda": "Garuda",
    "item.animalfolklore.hundun_spawn_egg": "Hundun Spawn Egg", "item.animalfolklore.qiongqi_spawn_egg": "Qiongqi Spawn Egg",
    "item.animalfolklore.taowu_spawn_egg": "Taowu Spawn Egg", "item.animalfolklore.taotie_spawn_egg": "Taotie Spawn Egg",
    "item.animalfolklore.humbaba_spawn_egg": "Humbaba Spawn Egg", "item.animalfolklore.garuda_spawn_egg": "Garuda Spawn Egg",
    "item.animalfolklore.hundun_heart": "Hundun's Heart", "tooltip.animalfolklore.hundun_heart.0": "The heart of the faceless beast. Hold it and you hear singing",
    "item.animalfolklore.qiongqi_wing": "Qiongqi Wing", "tooltip.animalfolklore.qiongqi_wing.0": "A dark red wing membrane of the winged tiger",
    "item.animalfolklore.taowu_tusk": "Taowu Tusk", "tooltip.animalfolklore.taowu_tusk.0": "A stubborn tusk that never bends",
    "item.animalfolklore.taotie_horn": "Taotie Horn", "tooltip.animalfolklore.taotie_horn.0": "A horn crusted with verdigris like old bronze",
    "item.animalfolklore.humbaba_aura": "Humbaba's Radiance", "tooltip.animalfolklore.humbaba_aura.0": "One of the seven auras worn by the guardian of the Cedar Forest",
    "item.animalfolklore.garuda_feather": "Garuda's Golden Feather", "tooltip.animalfolklore.garuda_feather.0": "A feather of the king of birds, shining like the sun",
    "message.animalfolklore.hundun.dance": "Hundun sings and dances, and everything is thrown into chaos!",
    "message.animalfolklore.hundun.hole": "You bored a hole in Hundun (%s/7)",
    "message.animalfolklore.hundun.seven": "All seven holes are bored! Hundun is dying",
    "message.animalfolklore.taowu.dazed": "Taowu rammed the wall and stands dazed!",
    "message.animalfolklore.taotie.stuffed": "Taotie has swallowed too much and is about to burst!",
    "message.animalfolklore.humbaba.woken": "You cut the forest's trees, and Humbaba awakens!",
    "message.animalfolklore.humbaba.aura": "You stripped one of Humbaba's auras (%s left)",
    "message.animalfolklore.humbaba.bare": "All seven auras are gone! Now Humbaba can be hurt",
    "message.animalfolklore.humbaba.heard": "Humbaba heard that! The forest's guardian is coming",
    "message.animalfolklore.humbaba.glare": "Humbaba's eyes flash — look away!",
    "message.animalfolklore.humbaba.petrified": "You met Humbaba's gaze and froze",
    "message.animalfolklore.garuda.amrita": "Garuda drinks the nectar of immortality!",
    "subtitles.animalfolklore.hundun.song": "Hundun sings",
    "subtitles.animalfolklore.peril.roar": "Beast roars",
    "subtitles.animalfolklore.taotie.gulp": "Taotie gulps",
    "subtitles.animalfolklore.humbaba.roar": "Humbaba roars",
    "subtitles.animalfolklore.garuda.cry": "Garuda cries",
    "entity.animalfolklore.shun": "Emperor Shun", "item.animalfolklore.shun_spawn_egg": "Emperor Shun Spawn Egg",
    "item.animalfolklore.shun_essence": "Essence of Emperor Shun", "tooltip.animalfolklore.shun_essence.0": "A bead holding the virtue of the sage king",
    "message.animalfolklore.shun.arrive": "Drawn by the tokens of the Four Perils, Emperor Shun descends from the sky",
    "message.animalfolklore.shun.name": "<Emperor Shun> ",
    "message.animalfolklore.shun.need": "The Four Perils I banished to the ends of the world have broken loose. You still lack %s. Bring me all four tokens.",
    "message.animalfolklore.shun.thanks": "Ah, you have sealed Hundun, Qiongqi, Taowu and Taotie once more. I am truly grateful.",
    "message.animalfolklore.shun.reward": "Accept this small token on behalf of all under heaven.",
    "message.animalfolklore.shun.warning": "But someday the Four Perils will slip out of the ends of the world again.",
    "message.animalfolklore.shun.farewell": "When that day comes, I will be counting on you once more.",
    "subtitles.animalfolklore.shun.song": "Zither plays",
    "subtitles.animalfolklore.shun.gong": "Gong sounds",
}


def lang():
    for code, d in (("ko_kr", LANG_KO), ("en_us", LANG_EN)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update(d)
        wjson(p, cur)


if __name__ == "__main__":
    hundun(); qiongqi(); taowu(); taotie(); humbaba(); garuda(); shun()
    items(); data(); lang()
