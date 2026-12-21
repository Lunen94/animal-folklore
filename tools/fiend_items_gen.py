# 사흉 특수 아이템 그림: 도철 항아리 (녹청 핀 청동 항아리, 도철 얼굴), 궁기의 약탈장갑 (검붉은 장갑 + 날개깃).
# 실행: python3 tools/fiend_items_gen.py (저장소 루트)
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import Tex, save_item, outline


def jar():
    T = Tex(16, 16, 77)
    bronze, dark, light, verd, eye, rim = (150, 104, 52), (96, 64, 34), (196, 148, 84), (70, 150, 120), (240, 200, 80), (120, 84, 44)
    body = {}
    widths = {2: 4, 3: 3, 4: 4, 5: 5, 6: 6, 7: 6, 8: 6, 9: 6, 10: 6, 11: 5, 12: 5, 13: 4, 14: 3}
    for y, w in widths.items():
        for x in range(8 - w, 8 + w):
            body[(x, y)] = True
    for (x, y) in body:
        c = bronze
        if y in (2, 3): c = rim
        elif x <= 8 - widths[y]: c = dark
        elif x >= 8 + widths[y] - 1: c = dark
        elif x == 9 - widths[y]: c = light
        if y in (12, 13): c = verd   # 아래쪽 녹청 띠 (점무늬 없이 통으로)
        T.px(x, y, c, 3)
    # 도철 얼굴 (가운데 몸통): 눈 둘, 뿔 무늬, 입
    for x, y in ((5, 7), (6, 7), (9, 7), (10, 7)): T.px(x, y, eye, 0)          # 부릅뜬 두 눈
    for x, y in ((4, 6), (5, 5), (6, 5), (9, 5), (10, 5), (11, 6)): T.px(x, y, dark, 0)   # 눈썹처럼 말린 뿔 무늬
    for x in range(5, 11): T.px(x, 10, dark, 0)                                 # 크게 벌린 입
    for x in (6, 8, 10): T.px(x, 9, (230, 220, 190), 0)                         # 이빨
    # 뿔 손잡이 (양옆)
    for x, y in ((1, 6), (1, 7), (2, 5), (14, 6), (14, 7), (13, 5)): T.px(x, y, (220, 210, 180), 2)
    outline(T, (30, 22, 16)); save_item("taotie_jar", T.img)


def gauntlet():
    T = Tex(16, 16, 91)
    red, dark, gold, wing, wing2 = (130, 30, 34), (80, 16, 22), (230, 190, 70), (60, 40, 48), (110, 70, 80)
    for y in range(6, 15):              # 손바닥·손목
        for x in range(4, 11):
            T.px(x, y, dark if x in (4, 10) or y == 14 else red, 3)
    for i, x in enumerate((4, 6, 8, 10)):   # 손가락
        for y in range(2 + (i % 2), 6):
            T.px(x, y, red if x != 10 else dark, 3)
    for x in range(4, 11): T.px(x, 12, gold, 0)   # 금 손목띠
    for k in range(6):                  # 손등의 날개깃
        T.px(11 + k // 2, 9 - k, wing if k % 2 else wing2, 2)
        T.px(12 + k // 2, 10 - k, wing, 2)
    outline(T, (24, 12, 16)); save_item("qiongqi_plunder_gauntlet", T.img)


def hole():
    """혼돈의 구멍: 누런 자루 살갗에 뚫린 보랏빛 소용돌이 구멍."""
    import math
    T = Tex(16, 16, 33)
    skin, skin2, rim = (214, 176, 84), (176, 138, 60), (120, 84, 40)
    for x in range(16):
        for y in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d > 7.2: continue
            if d > 5.2: c = skin if (x + y) < 15 else skin2
            elif d > 4.4: c = rim
            else:
                a = math.atan2(y - 7.5, x - 7.5) + d * 0.9
                t = (math.sin(a * 2) + 1) / 2
                c = (int(40 + 90 * t), int(10 + 20 * t), int(70 + 110 * t)) if d > 1.2 else (230, 200, 255)
            T.px(x, y, c, 0)
    outline(T, (28, 18, 12)); save_item("hundun_hole", T.img)


def mask():
    """도올의 엄니 탈: 범 얼굴 탈에 멧돼지 엄니 둘."""
    T = Tex(16, 16, 55)
    face, shade, dark, tusk, eye = (196, 120, 56), (150, 86, 40), (70, 40, 24), (236, 226, 196), (200, 30, 30)
    for y in range(2, 14):
        w = 6 if 3 <= y <= 10 else 5
        for x in range(8 - w, 8 + w):
            T.px(x, y, shade if x in (8 - w, 7 + w) else face, 3)
    for x, y in ((3, 2), (4, 1), (11, 2), (12, 1)): T.px(x, y, face, 2)        # 귀
    for x in (4, 5, 10, 11): T.px(x, 6, dark, 0)                              # 눈두덩
    for x in (5, 10): T.px(x, 7, eye, 0)                                      # 붉은 눈
    for x in range(6, 10): T.px(x, 10, dark, 0)                               # 입
    for x, y in ((5, 11), (5, 12), (4, 13), (10, 11), (10, 12), (11, 13)): T.px(x, y, tusk, 0)   # 엄니
    outline(T, (30, 18, 10)); save_item("taowu_tusk_mask", T.img)


if __name__ == "__main__":
    jar(); gauntlet(); hole(); mask()
