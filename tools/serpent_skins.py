# 뱀 모델(kfolk/client/SerpentModel.java, 64x64)을 쓰는 몹들의 무늬: 등은 짙고 배는 옅고, 뱀마다 있을 법한 무늬 하나.
# 머리 7x5x7 @(0,0) · 혀 1x1x3 @(28,0) · 몸 마디 6x6x6 @(0,12) · 꼬리 3x3x6 @(24,12)
# 실행: python3 tools/serpent_skins.py [이름 ...]
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, Tex
from sea_mobs_gen import paint
from pattern_lib import shade, mix, tone, vnoise, soft

# 이름: (바탕, 배, 무늬 색, 무늬, 눈, 씨)
SKINS = {
    "giant_serpent": ((150, 120, 60), (220, 200, 140), (70, 50, 26), "blotch", (230, 190, 40), 1),   # 업구렁이: 누런 몸에 등 얼룩
    "goinn": ((84, 104, 50), (190, 190, 120), (40, 50, 24), "blotch", (220, 200, 60), 2),            # 올리브빛, 등에 짙은 얼룩
    "moinn": ((110, 88, 64), (196, 176, 140), (78, 52, 96), "band", (200, 170, 60), 3),              # 갈색, 보랏빛 가로띠
    "grafvitnir": ((96, 96, 104), (186, 186, 190), (150, 50, 40), "zigzag", (220, 60, 50), 4),       # 잿빛, 등 붉은 지그재그
    "grabakr": ((122, 126, 132), (206, 208, 210), (78, 80, 86), "back", (200, 200, 120), 5),         # '회색 등': 등만 짙은 잿빛
    "grafvolludr": ((46, 74, 58), (170, 186, 140), (200, 196, 120), "band", (230, 220, 100), 6),     # 짙은 녹색에 연노랑 띠
    "ofnir": ((120, 56, 40), (214, 170, 110), (220, 140, 50), "diamond", (240, 180, 60), 7),         # 녹빛, 등 마름모 사슬
    "svafnir": ((44, 46, 88), (170, 170, 210), (150, 150, 210), "lateral", (200, 200, 250), 8),      # 검푸른 몸, 옆구리 엷은 줄
    "nidhogg": ((58, 48, 46), (150, 130, 96), (110, 140, 60), "back", (120, 220, 60), 9),            # 검붉은 독룡, 등줄기 이끼빛
    "olgoi_khorkhoi": ((168, 44, 44), (196, 92, 80), (124, 30, 34), "rings", (40, 20, 20), 10),      # 핏빛 벌레, 마디 고리
}


def _mark(kind, k, x, y, w, h, seed):
    """무늬가 있으면 True. 몸 마디는 z(길이) 방향이 옆면 x, 윗면 y."""
    along = x if k in ("west", "east") else y
    if k == "top":
        across = abs(x - (w - 1) / 2) / max(1, (w - 1) / 2)      # 0 가운데 .. 1 가장자리
        v = 0.0
    elif k in ("west", "east"):
        across, v = 1.0, y / max(1, h - 1)                         # v: 0 위 .. 1 아래
    else:
        return False
    ph = (along + (vnoise(x, y, 2.5, seed) - 0.5) * 1.6) % 6
    if kind == "blotch":
        return (k == "top" and 1 <= ph < 4.2 and across < 0.85) or (k != "top" and 1.5 <= ph < 3.8 and v < 0.35)
    if kind == "band":
        return 0.5 <= ph < 1.9 and v < 0.85
    if kind == "zigzag":
        if k != "top": return False
        z = abs(((along % 4) - 2) / 2)                            # 0..1 톱니
        return abs(across - z * 0.7) < 0.3
    if kind == "diamond":
        if k == "top":
            return across + abs(ph - 3) / 3 < 0.95
        return v < 0.25 and abs(ph - 3) < 1
    if kind == "lateral":
        return k != "top" and 0.38 <= v <= 0.58
    if kind == "back":
        return (k == "top" and across < 0.6) or (k != "top" and v < 0.15)
    if kind == "rings":
        return along % 3 == 0
    return False


def paint_skin(name):
    base, belly, mark, kind, eye, seed = SKINS[name]
    T = Tex(64, 64, 9700 + seed)

    def body(k, x, y, w, h):
        if k == "bottom":
            c = tone(belly, -12) if y % 2 == 0 and kind != "rings" else belly   # 배비늘판
            return soft(c, x, y, 4, 4.0, seed)
        c = shade(base, belly, k, y, h, seed, x)
        if _mark(kind, k, x, y, w, h, seed):
            c = soft(mark, x, y, 5, 4.0, seed + 1)
        return c

    def head(k, x, y, w, h):
        if kind == "rings":                                                   # 눈 없는 벌레: 이빨 둘린 둥근 입
            if k == "north" and 1 <= y <= 3 and 1 <= x <= 5:
                return (40, 10, 10) if (x, y) == (3, 2) or abs(x - 3) + abs(y - 2) == 1 else (240, 220, 200)
            return body(k, x, y, w, h)
        if k in ("east", "west") and y == 1 and x in (1, 2):
            return eye if x == 1 else (20, 16, 10)
        if k == "north" and y == 3:
            return (60, 20, 20)
        if k == "top":
            c = shade(base, belly, k, y, h, seed, x)
            if kind in ("blotch", "back", "diamond") and abs(x - 3) <= 1 and 2 <= y <= 5:
                c = soft(mark, x, y, 4, 4.0, seed)                                # 머리 위 무늬
            return c
        if k == "bottom":
            return soft(belly, x, y, 4, 4.0, seed)
        return shade(base, belly, k, y, h, seed, x)

    paint(T, 0, 0, 7, 5, 7, head)
    paint(T, 28, 0, 1, 1, 3, lambda k, x, y, w, h: (200, 40, 50))
    paint(T, 0, 12, 6, 6, 6, body)
    paint(T, 24, 12, 3, 3, 6, body)
    T.img.save(os.path.join(A, "textures", "entity", f"{name}.png"))


if __name__ == "__main__":
    for n in (sys.argv[1:] or SKINS):
        paint_skin(n)
    print("ok")
