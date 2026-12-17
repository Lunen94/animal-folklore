# 하늘·번개 장비와 새 드랍 재료 (2026-12-16 사용자 지정): 그림 · 모델 · 장비 겉모습 · 조합법 · 태그 · 루트 · 번역 · 소리 등록.
# 실행: python3 tools/sky_gen.py (craft_gen.py 의 도우미를 쓴다). 몸·옷은 줄무늬·점·체크 없이 덩어리·깃털·번개 모양만.
import json, math, os, random, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from craft_gen import A, D, NS, Img, wjson, tone, mix, blobs, in_blob, item_model, paint

# ------------------------------------------------------------------ 팔레트
STORM, STORM_D, IVORY, TAN = (96, 108, 130), (70, 78, 98), (236, 224, 196), (206, 168, 112)
GOLD, NAVY, CREAM, LEATHER = (238, 204, 104), (52, 62, 140), (244, 232, 204), (110, 70, 40)
ORB, ORB_L, ORB_D = (140, 60, 210), (200, 150, 250), (70, 24, 120)
DUSK, DUSK_L, BOLT = (60, 46, 72), (84, 66, 100), (236, 196, 96)

# ------------------------------------------------------------------ 갑옷 부위 아이콘 모양
SHAPES = {
    "helmet": {3: [(4, 11)], 4: [(3, 12)], 5: [(3, 12)], 6: [(3, 5), (10, 12)], 7: [(3, 5), (10, 12)], 8: [(3, 4), (11, 12)]},
    "chestplate": {2: [(3, 5), (10, 12)], 3: [(1, 14)], 4: [(0, 15)], 5: [(0, 15)], 6: [(0, 15)], 7: [(0, 3), (4, 11), (12, 15)],
                   **{y: [(3, 12)] for y in range(8, 15)}},
    "leggings": {2: [(3, 12)], 3: [(3, 12)], 4: [(3, 12)], **{y: [(3, 6), (9, 12)] for y in range(5, 15)}},
    "boots": {7: [(2, 5), (10, 13)], 8: [(2, 5), (10, 13)], 9: [(2, 5), (10, 13)], 10: [(2, 5), (10, 13)], 11: [(1, 6), (9, 14)], 12: [(1, 6), (9, 14)]},
}


def cells(kind):
    for y, spans in SHAPES[kind].items():
        for a, b in spans:
            for x in range(a, b + 1):
                yield x, y


def feather_px(x, y, seed=0, warm=None):
    """하늘 깃털: 비늘처럼 겹친 깃털 (위 밝고 끝이 어두움), 청회색과 황갈색이 덩어리로 섞인다."""
    row = y // 3
    lx = (x + (2 if row % 2 else 0)) % 4
    ly = y % 3
    w = warm if warm is not None else in_blob(blobs(9100 + seed, 10, 64, 64, 2.0, 4.0), x, y)
    base = TAN if w else STORM
    c = tone(base, 22 if ly == 0 else (-22 if ly == 2 else 0))
    if ly == 2 and lx in (0, 3):
        c = IVORY if w else tone(STORM, 34)     # 깃털 끝
    return c


def sky_icons():
    for kind in SHAPES:
        T = Img(16, 16, 9200 + len(kind))
        for x, y in cells(kind):
            T.px(x, y, feather_px(x, y + 1, 3), 4)
        if kind == "helmet":                   # 이마 위 솟은 깃
            for x, y in [(5, 2), (6, 1), (7, 1), (8, 0), (9, 1), (10, 2), (7, 2), (8, 2), (9, 2), (6, 2)]:
                T.px(x, y, TAN if x % 3 else IVORY, 3)
        if kind == "chestplate":               # 가운데 V자 상아 깃
            for i in range(4):
                T.px(5 + i, 4 + i, IVORY); T.px(10 - i, 4 + i, IVORY)
        T.outline((40, 44, 56))
        T.save("item", f"sky_feather_{kind}.png")
        item_model(f"sky_feather_{kind}")


def raiju_icons():
    for kind in SHAPES:
        T = Img(16, 16, 9300 + len(kind))
        for x, y in cells(kind):
            T.px(x, y, GOLD, 5)
        # 남색 번개 하나 (지그재그)
        zz = {"helmet": [(6, 4), (7, 4), (7, 5), (8, 5), (8, 6)], "chestplate": [(4, 9), (5, 9), (5, 10), (6, 10), (6, 11), (9, 9), (10, 9), (10, 10), (11, 10), (11, 11)],
              "leggings": [(4, 7), (5, 7), (5, 8), (4, 9), (10, 7), (11, 7), (11, 8), (10, 9)], "boots": [(3, 9), (4, 9), (11, 9), (12, 9)]}[kind]
        for x, y in zz:
            T.px(x, y, NAVY)
        # 흰 털 테두리
        rim = {"helmet": [(x, 3) for x in range(4, 12)] + [(3, 8), (4, 8), (11, 8), (12, 8)],
               "chestplate": [(x, 3) for x in range(4, 12)] + [(0, 7), (1, 7), (2, 7), (3, 7), (12, 7), (13, 7), (14, 7), (15, 7)] + [(x, 14) for x in range(3, 13)],
               "leggings": [(x, 14) for x in (3, 4, 5, 6, 9, 10, 11, 12)],
               "boots": [(x, 7) for x in (2, 3, 4, 5, 10, 11, 12, 13)]}[kind]
        for x, y in rim:
            T.px(x, y, CREAM, 4)
        if kind == "helmet":
            for x, y in [(4, 1), (4, 2), (5, 2), (11, 1), (11, 2), (10, 2)]:
                T.px(x, y, GOLD)                # 귀
        if kind == "chestplate":
            for x, y in [(7, 5), (8, 5), (7, 6), (8, 6)]:
                T.px(x, y, ORB)
            T.px(7, 5, ORB_L)
        if kind == "boots":
            for x in (1, 2, 3, 4, 5, 6, 9, 10, 11, 12, 13, 14):
                T.px(x, 12, NAVY)
        T.outline((70, 50, 20))
        T.save("item", f"raiju_hide_{kind}.png")
        item_model(f"raiju_hide_{kind}")


# ------------------------------------------------------------------ 장비 겉모습 (64×32)
def equipment(name, painter, leg_painter):
    T = Img(64, 32, 9400 + len(name))
    paint(T, 0, 0, 8, 8, 8, lambda k, x, y, w, h: painter("head", k, x, y, w, h))
    paint(T, 16, 16, 8, 12, 4, lambda k, x, y, w, h: painter("body", k, x, y, w, h))
    paint(T, 40, 16, 4, 12, 4, lambda k, x, y, w, h: painter("arm", k, x, y, w, h))
    paint(T, 0, 16, 4, 12, 4, lambda k, x, y, w, h: painter("boot", k, x, y, w, h))
    T.save("entity", "equipment", "humanoid", f"{name}.png")
    L = Img(64, 32, 9500 + len(name))
    paint(L, 16, 16, 8, 12, 4, lambda k, x, y, w, h: leg_painter("waist", k, x, y, w, h))
    paint(L, 0, 16, 4, 12, 4, lambda k, x, y, w, h: leg_painter("leg", k, x, y, w, h))
    L.save("entity", "equipment", "humanoid_leggings", f"{name}.png")
    wjson(os.path.join(A, "equipment", f"{name}.json"), {"layers": {"humanoid": [{"texture": f"{NS}:{name}"}], "humanoid_leggings": [{"texture": f"{NS}:{name}"}]}})


FACE_OFF = {"top": 0, "bottom": 9, "west": 17, "north": 29, "east": 41, "south": 53}


def sky_part(part, k, x, y, w, h):
    gx, gy = x + FACE_OFF[k], y + (40 if part == "arm" else 20 if part == "boot" else 0)
    if part == "head":
        if k == "bottom" or (k == "north" and 2 <= x <= 5 and y >= 3):
            return None                         # 얼굴은 열려 있다
        return feather_px(gx, gy, 1)
    if part == "body":
        if k == "north" and (abs(x - 3.5) <= (4 - y) * 0.9 and y < 4):
            return IVORY if (x + y) % 2 else TAN      # 가슴 V자 상아·황갈 깃 (작은 덩어리)
        return feather_px(gx, gy, 2)
    if part == "arm":
        return feather_px(gx, gy, 4) if y < 6 or k == "top" else None    # 어깨 깃 망토
    if part == "boot":
        if y < 8 or k == "top":
            return None
        if y >= 10:
            return tone(STORM_D, -10)
        return feather_px(gx, gy, 5, warm=(x % 3 == 0))
    return None


def sky_leg(part, k, x, y, w, h):
    gx, gy = x + FACE_OFF[k], y + (0 if part == "waist" else 30)
    if part == "waist":
        if y > 3 and k != "bottom":
            return None
        return LEATHER if y == 0 else feather_px(gx, gy, 6)
    if y > 9:
        return None
    return feather_px(gx, gy, 7)


def raiju_part(part, k, x, y, w, h):
    fur = tone(GOLD, 8 if k == "top" else -int(12 * y / max(1, h)))
    if part == "head":
        if k == "bottom" or (k == "north" and 1 <= x <= 6 and y >= 2):
            return None
        if k == "north" and (y == 1 or (x in (0, 7) and y >= 2)):
            return CREAM                        # 얼굴 둘레 흰 털
        if k == "top" and x in (3, 4) and 1 <= y <= 6:
            return NAVY if y % 3 else GOLD      # 정수리 번개 한 줄기
        return fur
    if part == "body":
        if y == 0 or y == h - 1:
            return CREAM
        if k == "north":
            if 3 <= x <= 4 and 1 <= y <= 2:
                return ORB_L if (x, y) == (3, 1) else ORB
            if x in (3, 4) and y in (4, 6, 8):
                return LEATHER                  # 가죽 여밈
            bolt = {(0, 3), (1, 3), (1, 4), (0, 5), (7, 3), (6, 3), (6, 4), (7, 5)}
            if (x, y) in bolt:
                return NAVY
        if k == "south" and (x, y) in {(2, 3), (3, 4), (4, 4), (5, 5), (4, 6), (3, 7)}:
            return NAVY                         # 등의 번개
        return fur
    if part == "arm":
        if y > 6 and k != "top":
            return None
        if y == 6:
            return CREAM
        if k in ("west", "east") and (x, y) in {(1, 2), (2, 2), (2, 3), (1, 4)}:
            return NAVY
        return fur
    if part == "boot":
        if y < 7 or k == "top":
            return None
        if y == 7:
            return CREAM
        if y >= 11:
            return NAVY
        return LEATHER if y == 9 and k in ("north", "south") else fur
    return None


def raiju_leg(part, k, x, y, w, h):
    fur = tone(GOLD, -int(10 * y / max(1, h)))
    if part == "waist":
        if y > 3 and k != "bottom":
            return None
        return LEATHER if y == 0 else fur
    if y > 9:
        return None
    if y == 9:
        return CREAM
    if k in ("north", "west", "east") and (x, y) in {(1, 1), (2, 1), (2, 2), (1, 3), (1, 4)}:
        return NAVY
    if k == "north" and y in (5, 6) and 0 <= x <= 3:
        return tone(GOLD, -26)                  # 무릎 덧댐
    return fur


def storm_leg(part, k, x, y, w, h):
    """번개바지: 검보라 판갑 + 금빛 번개 금 + 엉덩이·종아리 옆 청회색·상아 깃털 다발."""
    plate = tone(DUSK, 14 if (y % 5 == 0) else 0)
    if part == "waist":
        if y > 3 and k != "bottom":
            return None
        if y == 0:
            return (120, 124, 132) if (k == "north" and 3 <= x <= 4) else tone(DUSK, -16)
        return plate
    if y > 11:
        return None
    side = k in ("west", "east")
    if side and (1 <= y <= 4 or 7 <= y <= 9):
        return (IVORY if x % 2 else STORM) if y % 2 else (TAN if x % 2 else STORM_D)   # 옆 깃털 다발
    if k == "north" and (x, y) in {(1, 2), (2, 3), (1, 4), (2, 5), (2, 8), (1, 9)}:
        return BOLT
    if k == "north" and y in (6, 7):
        return DUSK_L                           # 무릎 판
    return plate


def storm_icon():
    T = Img(16, 16, 9601)
    for x, y in cells("leggings"):
        T.px(x, y, DUSK if y > 2 else tone(DUSK, -14), 5)
    for x, y in [(4, 6), (5, 7), (4, 8), (10, 6), (11, 7), (10, 8), (5, 11), (4, 12), (11, 11), (10, 12)]:
        T.px(x, y, BOLT)
    for x, y in [(2, 4), (2, 5), (1, 6), (13, 4), (13, 5), (14, 6), (2, 10), (1, 11), (13, 10), (14, 11)]:
        T.px(x, y, STORM if y % 2 else IVORY)
    T.px(7, 2, (130, 134, 142)); T.px(8, 2, (130, 134, 142))
    T.outline((24, 18, 30))
    T.save("item", "storm_feather_leggings.png")


# ------------------------------------------------------------------ 그 밖의 아이콘
def misc_icons():
    # 하늘 깃털: 넓은 깃 (한쪽 청회색, 한쪽 황갈) + 상아 깃대, 끝은 상아
    T = Img(16, 16, 9701)
    for x in range(16):
        for y in range(16):
            u, v = (x + y - 15) / 1.414, (x - y) / 1.414     # u: 깃대에 수직, v: 깃대 방향 (왼쪽 아래 → 오른쪽 위)
            half = 2.6 * math.sin(max(0.0, min(1.0, (v + 8.5) / 15.0)) * math.pi) ** 0.8
            if -7.5 <= v <= 8.5 and abs(u) <= half:
                c = STORM if u > 0 else TAN
                if v > 4.5:
                    c = IVORY
                T.px(x, y, tone(c, -16 * abs(u) / max(half, 0.1) + 6), 4)
    for k in range(1, 14):
        T.px(k, 15 - k, IVORY if k > 2 else (120, 100, 80))
    T.outline((40, 44, 56)); T.save("item", "sky_feather.png"); item_model("sky_feather")
    # 번개구슬 목걸이: 위로 둥근 줄 + 양쪽 깃털 + 발톱에 물린 보라 구슬
    T = Img(16, 16, 9702)
    for k in range(40):
        a = math.pi * k / 39
        x, y = int(round(7.5 + 6.0 * math.cos(a))), int(round(7.0 - 6.0 * math.sin(a)))
        T.px(x, y, (64, 56, 84))
    for x in range(5, 11):
        for y in range(8, 15):
            if (x - 7.5) ** 2 + (y - 11.0) ** 2 <= 7.8:
                T.px(x, y, ORB, 6)
    T.px(6, 9, ORB_L); T.px(8, 10, (250, 244, 220)); T.px(7, 11, (250, 244, 220)); T.px(8, 11, (250, 244, 220)); T.px(7, 12, (250, 244, 220))
    for x, y in [(5, 13), (10, 13), (4, 12), (11, 12)]:
        T.px(x, y, (40, 36, 40))
    T.px(7, 7, (190, 140, 60)); T.px(8, 7, (190, 140, 60))
    for x, y, c in [(2, 8, STORM), (2, 9, STORM), (2, 10, STORM_D), (3, 9, IVORY), (3, 10, IVORY), (3, 11, TAN),
                    (13, 8, STORM), (13, 9, STORM), (13, 10, STORM_D), (12, 9, IVORY), (12, 10, IVORY), (12, 11, TAN)]:
        T.px(x, y, c)
    T.outline((30, 24, 40)); T.save("item", "thunder_orb_necklace.png"); item_model("thunder_orb_necklace")
    # 번개구슬 완드: 나무 손잡이 + 금빛 꼬리 두 가닥이 감은 보라 구슬
    T = Img(16, 16, 9703)
    for i in range(6):
        T.px(1 + i, 14 - i, (112, 72, 40), 4)
    for i in range(5):
        x, y = 6 + i, 9 - i
        T.px(x, y, GOLD, 5); T.px(x + 1, y, tone(GOLD, -20), 4)
        if i in (1, 3):
            T.px(x, y, NAVY)
    for x in range(9, 15):
        for y in range(0, 6):
            if (x - 11.8) ** 2 + (y - 2.6) ** 2 <= 6.5:
                T.px(x, y, ORB, 6)
    T.px(11, 1, ORB_L); T.px(12, 2, (250, 244, 220)); T.px(11, 3, (250, 244, 220))
    for x, y in [(8, 3), (8, 2), (9, 6), (10, 6)]:
        T.px(x, y, CREAM)                       # 꼬리 흰 끝
    T.outline((40, 26, 60)); T.save("item", "thunder_orb_wand.png")
    wjson(os.path.join(A, "items", "thunder_orb_wand.json"), {"model": {"type": "minecraft:model", "model": f"{NS}:item/thunder_orb_wand"}})
    wjson(os.path.join(A, "models", "item", "thunder_orb_wand.json"), {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{NS}:item/thunder_orb_wand"}})


def bow_icons():
    """천상의 궁: 휜 나무 활대(왼쪽), 양 날개에 청회색·상아 깃털, 검은 발톱 끝, 상아 시위. 바닐라 활처럼 대각선."""
    for stage, pull in (("", 0), ("_pulling_0", 1), ("_pulling_1", 2), ("_pulling_2", 3)):
        T = Img(16, 16, 9800)
        # 대각선 축: 활대는 (1,13)→(13,1) 근처에서 왼쪽 위로 불룩, 시위는 곧은 대각선
        def at(t, off):
            # t: 0..1 활대 위치, off: 축에서 바깥(왼쪽 위) 거리
            bx, by = 1.5 + 11.5 * t, 13.5 - 11.5 * t
            return bx - off * 0.707, by - off * 0.707
        for k in range(60):
            t = k / 59
            bow = 3.6 * math.sin(math.pi * t) - pull * 0.5 * math.sin(math.pi * t)
            x, y = at(t, bow)
            c = (60, 54, 54) if 0.44 < t < 0.56 else (122, 78, 42)
            T.px(int(round(x)), int(round(y)), c)
            if 0.12 < t < 0.40 or 0.60 < t < 0.88:          # 깃털 날개 (활대 바깥쪽)
                for o, cc in ((1.0, TAN), (2.0, STORM), (2.8, STORM_D)):
                    fx, fy = at(t, bow + o)
                    if o < 2.8 or 0.18 < t < 0.34 or 0.66 < t < 0.82:
                        T.px(int(round(fx)), int(round(fy)), IVORY if (o == 1.0 and k % 5 == 0) else cc)
        for t in (0.0, 1.0):
            x, y = at(t, 0)
            T.px(int(round(x)), int(round(y)), (36, 34, 40))
        for k in range(1, 30):                             # 시위
            t = k / 30
            sag = pull * 0.9 * math.sin(math.pi * t)
            x, y = at(t, -sag)
            if T.get(int(round(x)), int(round(y)))[3] == 0:
                T.px(int(round(x)), int(round(y)), (226, 218, 200))
        if pull:
            for k in range(3 + pull * 2):                  # 걸린 화살
                x, y = at(0.5, -pull * 0.9 + 0.0)
                T.px(int(round(x)) + k - 2, int(round(y)) + k - 2, (176, 176, 182))
        T.save("item", f"celestial_bow{stage}.png")
        wjson(os.path.join(A, "models", "item", f"celestial_bow{stage}.json"), {"parent": "minecraft:item/bow", "textures": {"layer0": f"{NS}:item/celestial_bow{stage}"}})
    wjson(os.path.join(A, "items", "celestial_bow.json"), {"model": {"type": "minecraft:condition", "property": "minecraft:using_item",
        "on_false": {"type": "minecraft:model", "model": f"{NS}:item/celestial_bow"},
        "on_true": {"type": "minecraft:range_dispatch", "property": "minecraft:use_duration", "scale": 0.05,
                    "fallback": {"type": "minecraft:model", "model": f"{NS}:item/celestial_bow_pulling_0"},
                    "entries": [{"threshold": 0.65, "model": {"type": "minecraft:model", "model": f"{NS}:item/celestial_bow_pulling_1"}},
                                {"threshold": 0.9, "model": {"type": "minecraft:model", "model": f"{NS}:item/celestial_bow_pulling_2"}}]}}})


def drop_icons():
    def claw(name, col, tip):
        T = Img(16, 16, hash(name) & 0xFFF)
        for k in range(3):                     # 세 개의 휜 발톱
            for i in range(9):
                a = i / 8
                x = 3 + k * 4 + int(round(2.2 * math.sin(a * 2.2)))
                y = 3 + i
                T.px(x, y, tip if i > 6 else col, 4)
                if i < 6:
                    T.px(x + 1, y, tone(col, -24), 3)
        T.outline((30, 26, 24)); T.save("item", f"{name}.png"); item_model(name)
    claw("luwu_claw", (226, 220, 204), (40, 38, 44))
    claw("amarok_claw", (70, 70, 78), (230, 236, 244))
    # 필방의 흰 부리
    T = Img(16, 16, 9811)
    for x in range(16):
        for y in range(16):
            u, v = x - 3, y - 8
            if 0 <= u <= 11 and abs(v) <= (11 - u) * 0.42 + 0.5:
                T.px(x, y, tone((246, 244, 236), -30 if v > 0 else 0), 3)
    T.px(5, 7, (60, 50, 40)); T.px(12, 8, (220, 90, 60))
    T.outline((90, 80, 70)); T.save("item", "bifang_white_beak.png"); item_model("bifang_white_beak")
    # 화서의 앞니: 끝이 주황으로 달아오른, 안으로 휜 앞니 하나
    T = Img(16, 16, 9812)
    for k in range(13):
        t = k / 12
        x = 5 + int(round(6 * t - 2.5 * math.sin(t * math.pi)))
        y = 2 + k
        w = 3 if k < 8 else 2 if k < 11 else 1
        for d in range(w):
            T.px(x + d, y, mix((250, 238, 210), (240, 128, 52), t ** 1.4), 3)
    for x in range(3, 9):
        T.px(x, 1, (160, 70, 50)); T.px(x, 2, (176, 84, 60))      # 잇몸 뿌리
    T.outline((90, 40, 20)); T.save("item", "fire_rat_incisor.png"); item_model("fire_rat_incisor")
    # 대지거북의 심장: 흙빛 돌에 이끼, 가운데 붉은 맥
    T = Img(16, 16, 9813)
    for x in range(16):
        for y in range(16):
            if (x - 7.5) ** 2 / 36 + (y - 8.5) ** 2 / 42 <= 1:
                c = (128, 96, 70) if (x + y * 2) % 7 else (104, 78, 56)
                if (x - 7.5) ** 2 + (y - 8.5) ** 2 < 6:
                    c = (196, 60, 52)
                if y < 5:
                    c = (92, 126, 70)
                T.px(x, y, c, 6)
    T.outline((52, 38, 28)); T.save("item", "earth_turtle_heart.png"); item_model("earth_turtle_heart")
    # 우미보즈의 찢어진 승복: 먹빛 장삼 자락, 아랫단이 찢김
    T = Img(16, 16, 9814)
    for x in range(2, 14):
        for y in range(2, 15):
            torn = y > 11 and (x * 7 + y * 3) % 5 < 2
            if not torn and not (y < 4 and 6 <= x <= 9):
                T.px(x, y, tone((44, 48, 58), 10 if y < 6 else 0), 5)
    for y in range(4, 12):
        T.px(7, y, (30, 32, 40)); T.px(8, y, (70, 74, 86))
    T.outline((16, 18, 24)); T.save("item", "umibozu_torn_robe.png"); item_model("umibozu_torn_robe")


# ------------------------------------------------------------------ 조합법 · 태그 · 루트 · 소리
def recipes():
    af = lambda n: f"{NS}:{n}"

    def shaped(name, pattern, key, result, cat="equipment"):
        wjson(os.path.join(D, NS, "recipe", f"{name}.json"), {"type": "minecraft:crafting_shaped", "category": cat, "pattern": pattern, "key": key, "result": {"id": result, "count": 1}})
    shaped("thunder_orb_necklace", ["HSH", "R R", "TOT"], {"H": af("harpy_feather"), "S": "minecraft:string", "R": af("roc_feather"),
                                                           "T": af("harpy_talon"), "O": af("raiju_thunder_orb")}, af("thunder_orb_necklace"))
    wjson(os.path.join(D, NS, "recipe", "sky_feather.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
          "ingredients": [af("harpy_feather"), af("roc_feather")], "result": {"id": af("sky_feather"), "count": 1}})
    pats = {"helmet": ["MMM", "M M"], "chestplate": ["M M", "MMM", "MMM"], "leggings": ["MMM", "M M", "M M"], "boots": ["M M", "M M"]}
    for k, p in pats.items():
        shaped(f"sky_feather_{k}", p, {"M": af("sky_feather")}, af(f"sky_feather_{k}"))
    # 라이주 가죽: 바닐라 모양의 빈칸 하나에 뇌수의 번개구슬
    rp = {"helmet": ["MMM", "MOM"], "chestplate": ["MOM", "MMM", "MMM"], "leggings": ["MMM", "MOM", "M M"], "boots": ["MOM", "M M"]}
    for k, p in rp.items():
        shaped(f"raiju_hide_{k}", p, {"M": af("raiju_tail"), "O": af("raiju_thunder_orb")}, af(f"raiju_hide_{k}"))
    shaped("celestial_bow", ["FTS", "| S", "FTS"], {"F": af("sky_feather"), "T": af("harpy_talon"), "S": "minecraft:string", "|": "minecraft:stick"}, af("celestial_bow"))
    shaped("thunder_orb_wand", ["TOT", " | "], {"T": af("raiju_tail"), "O": af("raiju_thunder_orb"), "|": "minecraft:stick"}, af("thunder_orb_wand"))
    wjson(os.path.join(D, NS, "recipe", "storm_feather_leggings.json"), {"type": "minecraft:smithing_transform",
          "base": "minecraft:netherite_leggings", "addition": af("sky_feather"), "result": {"id": af("storm_feather_leggings")}})


def tags_loot_misc():
    def tag(path, values):
        p = os.path.join(D, path)
        cur = json.load(open(p)) if os.path.exists(p) else {"replace": False, "values": []}
        for v in values:
            if v not in cur["values"]:
                cur["values"].append(v)
        wjson(p, cur)
    tag("curios/tags/item/necklace.json", [f"{NS}:thunder_orb_necklace"])
    tag(f"{NS}/tags/item/tier/lesser.json", [f"{NS}:celestial_bow"])
    tag(f"{NS}/tags/item/repairs_sky_feather_armor.json", [f"{NS}:sky_feather"])
    tag(f"{NS}/tags/item/repairs_celestial_bow.json", [f"{NS}:sky_feather"])
    tag(f"{NS}/tags/item/repairs_raiju_hide_armor.json", [f"{NS}:raiju_tail"])
    tag(f"{NS}/tags/item/repairs_thunder_orb_wand.json", [f"{NS}:raiju_tail"])
    tag("minecraft/tags/item/bow_enchantable.json", [f"{NS}:celestial_bow"])
    tag("minecraft/tags/item/durability_enchantable.json", [f"{NS}:celestial_bow", f"{NS}:thunder_orb_wand"])
    tag("minecraft/tags/item/head_armor.json", [f"{NS}:sky_feather_helmet", f"{NS}:raiju_hide_helmet"])
    tag("minecraft/tags/item/chest_armor.json", [f"{NS}:sky_feather_chestplate", f"{NS}:raiju_hide_chestplate"])
    tag("minecraft/tags/item/leg_armor.json", [f"{NS}:sky_feather_leggings", f"{NS}:raiju_hide_leggings"])
    tag("minecraft/tags/item/foot_armor.json", [f"{NS}:sky_feather_boots", f"{NS}:raiju_hide_boots"])
    tag("minecraft/tags/damage_type/is_lightning.json", [f"{NS}:thunder_orb"])
    wjson(os.path.join(D, NS, "damage_type", "thunder_orb.json"), {"message_id": "animalfolklore.thunder_orb", "scaling": "when_caused_by_living_non_player", "exhaustion": 0.1})

    def add_drop(mob, item, lo, hi, chance=None):
        p = os.path.join(D, NS, "loot_table", "entities", f"{mob}.json")
        j = json.load(open(p))
        if any(e.get("name") == item for pl in j["pools"] for e in pl["entries"]):
            return
        fn = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
              {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": 0, "max": 1}}]
        pool = {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": fn}]}
        j["pools"].insert(1, pool)
        wjson(p, j)
    add_drop("luwu", f"{NS}:luwu_claw", 2, 2)
    add_drop("amarok", f"{NS}:amarok_claw", 1, 2)
    add_drop("bifang", f"{NS}:bifang_white_beak", 1, 1)
    add_drop("fire_rat", f"{NS}:fire_rat_incisor", 1, 2)
    add_drop("aspidochelone", f"{NS}:earth_turtle_heart", 1, 1)
    add_drop("umibozu", f"{NS}:umibozu_torn_robe", 1, 2)
    # 아스피도켈론 거북 방패: 10%
    p = os.path.join(D, NS, "loot_table", "entities", "aspidochelone.json")
    j = json.load(open(p))
    for pl in j["pools"]:
        if any(e.get("name") == f"{NS}:earth_turtle_shield" for e in pl["entries"]):
            pl["conditions"] = [{"condition": "minecraft:random_chance", "chance": 0.1}]
    wjson(p, j)
    # 소리
    sp = os.path.join(A, "sounds.json")
    sj = json.load(open(sp))
    sj["item.celestial_bow.shoot"] = {"subtitle": "subtitles.animalfolklore.celestial_bow", "sounds": [{"name": f"{NS}:gear/celestial_harp1"}, {"name": f"{NS}:gear/celestial_harp2"}]}
    wjson(sp, sj)


LANG = {
    "item.animalfolklore.luwu_claw": ("육오의 발톱", "Luwu Claw"),
    "tooltip.animalfolklore.luwu_claw.0": ("곤륜산을 지키던 호랑이 신의 발톱", "A claw of the tiger god who guarded Mount Kunlun"),
    "item.animalfolklore.amarok_claw": ("아마로크의 발톱", "Amarok Claw"),
    "tooltip.animalfolklore.amarok_claw.0": ("밤 사냥꾼을 혼자 덮치던 거대한 늑대의 발톱", "A claw of the giant wolf that stalks lone night hunters"),
    "item.animalfolklore.bifang_white_beak": ("필방의 흰 부리", "Bifang's White Beak"),
    "tooltip.animalfolklore.bifang_white_beak.0": ("외다리 불새의 하얀 부리. 아직 따뜻하다", "The white beak of the one-legged fire bird. Still warm"),
    "item.animalfolklore.fire_rat_incisor": ("화서의 앞니", "Fire Rat Incisor"),
    "tooltip.animalfolklore.fire_rat_incisor.0": ("불 속에 사는 쥐의 앞니. 쇠도 갉는다", "The incisor of a rat that lives in fire. It gnaws iron"),
    "item.animalfolklore.earth_turtle_heart": ("대지거북의 심장", "Earth Turtle Heart"),
    "tooltip.animalfolklore.earth_turtle_heart.0": ("섬만 한 거북의 심장. 천천히 뛴다", "The heart of an island-sized turtle. It beats slowly"),
    "item.animalfolklore.umibozu_torn_robe": ("우미보즈의 찢어진 승복", "Umibozu's Torn Robe"),
    "tooltip.animalfolklore.umibozu_torn_robe.0": ("바다 중의 먹빛 장삼 자락", "A scrap of the sea monk's ink-black robe"),
    "item.animalfolklore.sky_feather": ("하늘 깃털", "Sky Feather"),
    "tooltip.animalfolklore.sky_feather.0": ("하피의 깃털과 로크의 깃털을 엮었다", "Harpy and roc feathers woven together"),
    "item.animalfolklore.thunder_orb_necklace": ("번개구슬 목걸이", "Thunder Orb Necklace"),
    "tooltip.animalfolklore.thunder_orb_necklace.0": ("목 장신구", "Necklace accessory"),
    "tooltip.animalfolklore.thunder_orb_necklace.1": ("번개 피해 -60%", "Lightning damage -60%"),
    "tooltip.animalfolklore.thunder_orb_necklace.2": ("마비 저항 60% (마비가 걸리려 할 때 60% 확률로 버틴다)", "60% Paralysis resistance"),
    "tooltip.animalfolklore.thunder_orb_necklace.3": ("밀치기 저항 +10%", "+10% Knockback resistance"),
    "item.animalfolklore.celestial_bow": ("천상의 궁", "Celestial Bow"),
    "tooltip.animalfolklore.celestial_bow.0": ("시위를 놓으면 화살이 두 발 나간다", "Looses two arrows at once"),
    "tooltip.animalfolklore.celestial_bow.1": ("마법부여 최대 단계 +1 (모루에서 최고 단계를 합치면 한 단 위로)", "Enchantment max level +1 (combine a max-level enchantment at an anvil)"),
    "tooltip.animalfolklore.celestial_bow.2": ("쏠 때 하프 줄을 튕기는 소리가 난다", "Each shot rings like a plucked harp"),
    "subtitles.animalfolklore.celestial_bow": ("천상의 궁 하프 소리", "Celestial bow chimes"),
    "item.animalfolklore.thunder_orb_wand": ("뇌수의 번개구슬 완드", "Raiju Thunder Orb Wand"),
    "tooltip.animalfolklore.thunder_orb_wand.0": ("좌클릭: 바라보는 쪽 16칸 안 첫 적에게 번개 (피해 9)", "Left-click: lightning strikes the first foe within 16 blocks (9 damage)"),
    "tooltip.animalfolklore.thunder_orb_wand.1": ("우클릭: 둘레 10칸 안 적 모두에게 번개 (피해 6, 5초마다)", "Right-click: lightning strikes every foe within 10 blocks (6 damage, every 5s)"),
    "tooltip.animalfolklore.thunder_orb_wand.2": ("라이주의 꼬리로 고친다", "Repair with Raiju Tails"),
    "death.attack.animalfolklore.thunder_orb": ("%1$s이(가) %2$s의 번개구슬에 맞았다", "%1$s was struck by %2$s's thunder orb"),
    "death.attack.animalfolklore.thunder_orb.item": ("%1$s이(가) %2$s의 %3$s에 맞았다", "%1$s was struck by %2$s using %3$s"),
    "item.animalfolklore.sky_feather_helmet": ("하늘 깃털 투구", "Sky Feather Helmet"),
    "item.animalfolklore.sky_feather_chestplate": ("하늘 깃털 갑옷", "Sky Feather Tunic"),
    "item.animalfolklore.sky_feather_leggings": ("하늘 깃털 바지", "Sky Feather Leggings"),
    "item.animalfolklore.sky_feather_boots": ("하늘 깃털 신발", "Sky Feather Boots"),
    "item.animalfolklore.raiju_hide_helmet": ("라이주 가죽 두건", "Raiju Hide Hood"),
    "item.animalfolklore.raiju_hide_chestplate": ("라이주 가죽 웃옷", "Raiju Hide Coat"),
    "item.animalfolklore.raiju_hide_leggings": ("라이주 가죽 바지", "Raiju Hide Trousers"),
    "item.animalfolklore.raiju_hide_boots": ("라이주 가죽 장화", "Raiju Hide Boots"),
    "tooltip.animalfolklore.storm_feather_leggings.1": ("+ 뇌수의 번개 구슬 → 번개폭풍의 하늘깃털바지 (대장장이 작업대) · 마법부여 최대 단계 +1", "+ Raiju Thunder Orb → Thunderstorm Sky Feather Leggings (smithing table) · enchantment max level +1"),
}
for k in ("helmet", "chestplate", "leggings", "boots"):
    LANG[f"tooltip.animalfolklore.sky_feather_{k}.0"] = ("하늘 깃털 갑옷 · 하늘 깃털로 고친다", "Sky feather armor · repair with Sky Feathers")
    LANG[f"tooltip.animalfolklore.raiju_hide_{k}.0"] = ("라이주 가죽 갑옷 · 라이주의 꼬리로 고친다", "Raiju hide armor · repair with Raiju Tails")


def lang():
    for i, code in enumerate(("ko_kr", "en_us")):
        p = os.path.join(A, "lang", f"{code}.json")
        j = json.load(open(p, encoding="utf-8"))
        for k, v in LANG.items():
            j[k] = v[i]
        wjson(p, j)


if __name__ == "__main__":
    sky_icons(); raiju_icons(); storm_icon(); misc_icons(); bow_icons(); drop_icons()
    equipment("sky_feather", sky_part, sky_leg)
    equipment("raiju_hide", raiju_part, raiju_leg)
    equipment("storm_feather", lambda *a: None, storm_leg)
    recipes(); tags_loot_misc(); lang()
    print("sky_gen done")
