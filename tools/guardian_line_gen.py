# 주작·현무·백호 계열 장비 (2026-12-17 사용자 지정, 외형은 게시판 [411] 시안): 그림 · 모델 · 장비 겉모습 · 조합법 · 태그 · 번역.
# 실행: python3 tools/guardian_line_gen.py (craft_gen.py · sky_gen.py 의 도우미를 쓴다).
# 몸·옷은 줄무늬·점·체크 없이 비늘·깃털·털 덩어리·비단 광택·등딱지 판으로만.
import json, math, os, random, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from craft_gen import A, D, NS, Img, wjson, tone, mix, blobs, in_blob, item_model, paint, SHIELD_DISPLAY, SHIELD_BLOCKING
from sky_gen import SHAPES, cells, FACE_OFF

af = lambda n: f"{NS}:{n}"
PARTS = ("helmet", "chestplate", "leggings", "boots")

# ------------------------------------------------------------------ 팔레트
CHAR, CHAR_D, EMBER, EMBER_L, RFUR, RFUR_L = (58, 50, 56), (36, 32, 38), (236, 108, 36), (255, 176, 74), (190, 56, 40), (232, 98, 56)
TEAL, TEAL_L, TEAL_D, BRED, BORANGE, BYELLOW, BEAK = (38, 126, 140), (74, 172, 178), (24, 82, 96), (206, 44, 48), (244, 136, 38), (252, 206, 82), (242, 238, 224)
NAVY_D, NAVY, SHEEN, SHEEN_L, SILVER = (22, 24, 46), (36, 40, 74), (66, 82, 156), (112, 132, 214), (204, 208, 220)
OLIVE, OLIVE_L, OLIVE_D, SEAM, BELLY = (106, 122, 44), (140, 156, 62), (74, 86, 30), (168, 132, 80), (216, 194, 142)
FUR_W, FUR_G, FUR_DK, NEEDLE, KNOT_R, KNOT_T = (240, 238, 234), (192, 192, 198), (60, 56, 66), (140, 146, 162), (168, 40, 40), (40, 128, 128)
LU_O, LU_OD, LU_C, LU_B, CLAW = (214, 164, 92), (180, 132, 70), (242, 228, 198), (58, 38, 28), (238, 230, 208)
WOOD, WOOD_D, STEEL = (116, 74, 42), (82, 52, 30), (150, 152, 160)


_NOISE = {}


def vnoise(x, y, seed, cell=3.0):
    """부드러운 값 잡음 (0..1): 격자마다 난수를 두고 이웃끼리 섞는다. 줄무늬·점 대신 덩어리 음영을 만든다."""
    def g(ix, iy):
        k = (seed, ix, iy)
        if k not in _NOISE:
            _NOISE[k] = random.Random(seed * 1000003 + ix * 9176 + iy * 131).random()
        return _NOISE[k]
    fx, fy = x / cell, y / cell
    ix, iy = math.floor(fx), math.floor(fy)
    tx, ty = fx - ix, fy - iy
    tx, ty = tx * tx * (3 - 2 * tx), ty * ty * (3 - 2 * ty)
    a = g(ix, iy) + (g(ix + 1, iy) - g(ix, iy)) * tx
    b = g(ix, iy + 1) + (g(ix + 1, iy + 1) - g(ix, iy + 1)) * tx
    return a + (b - a) * ty


def lump(base, x, y, seed, amp=36, cell=3.0):
    return tone(base, (vnoise(x, y, seed, cell) - 0.5) * amp)


def scale_px(x, y, base, seed, glow=None):
    """반 칸씩 어긋난 둥근 비늘: 위는 밝고 아래 끝은 어둡다. glow 가 있으면 비늘 틈 몇 군데가 불씨처럼 달아오른다."""
    row = y // 3
    lx = (x + (2 if row % 2 else 0)) % 4
    ly = y % 3
    c = tone(base, 18 if ly == 0 and lx in (1, 2) else -18 if ly == 2 else 0)
    if glow and ly == 2 and lx in (1, 2) and in_blob(glow, x, y):
        c = EMBER if lx == 1 else EMBER_L
    return c


def feather_px(x, y, base, tip_a, tip_b, seed):
    """겹친 깃털: 줄마다 어긋나고, 끝 한 줄은 붉은색·주황색 덩어리."""
    row = y // 3
    lx = (x + (2 if row % 2 else 0)) % 4
    ly = y % 3
    warm = in_blob(blobs(seed, 12, 64, 64, 2.0, 3.6), x, y)
    if ly == 2:
        return tip_a if warm else (tip_b if lx in (1, 2) else tone(base, -24))
    return tone(base, 20 if ly == 0 else 0)


def silk_px(x, y, seed=0):
    """먹빛 비단: 짙은 남색에 물결처럼 휘는 푸른 광택 몇 가닥."""
    v = math.sin(x * 0.33 + y * 0.16 + 1.6 * math.sin(y * 0.27 + seed) + seed)
    if v > 0.93:
        return SHEEN_L
    if v > 0.78:
        return SHEEN
    return NAVY if v > -0.4 else NAVY_D


def shell_px(x, y, s=5.0):
    """등딱지: 육각 판(가운데 밝고 가장자리 어두움) + 황토색 판 사이 금."""
    q = (x * 0.57735 * 2) / s
    r = (y - x * 0.57735) / s
    # 가장 가까운 육각 칸 (축 좌표 반올림)
    cx, cz = q, r
    cy = -cx - cz
    rx, ry, rz = round(cx), round(cy), round(cz)
    dx, dy, dz = abs(rx - cx), abs(ry - cy), abs(rz - cz)
    if dx > dy and dx > dz:
        rx = -ry - rz
    elif dy > dz:
        ry = -rx - rz
    else:
        rz = -rx - ry
    d = max(abs(rx - cx), abs(ry - cy), abs(rz - cz))
    if d > 0.40:
        return SEAM
    return tone(OLIVE, int(24 - 70 * d)) if d < 0.3 else OLIVE_D


def fur_px(x, y, base, light, dark, seed):
    """뾰족한 털 다발: 줄마다 어긋난 아래로 뾰족한 털끝."""
    row = y // 3
    lx = (x + (1 if row % 2 else 0)) % 3
    ly = y % 3
    if ly == 2 and lx != 1:
        return dark
    if ly == 0:
        return light
    return tone(base, random.Random(seed + x * 31 + y * 7).randint(-6, 6))


# ------------------------------------------------------------------ 세트별 겉모습 색
def heat_color(part, k, x, y, gx, gy):
    glow = blobs(31, 16, 64, 64, 1.5, 2.6)
    if part in ("arm",) and y <= 1:
        return RFUR if (x + y) % 3 else RFUR_L          # 어깨 붉은 털
    if part == "body" and y in (8, 9) and k in ("north", "south", "west", "east"):
        return (150, 36, 30) if y == 8 else (120, 28, 24)  # 붉은 허리띠
    if part == "boot" and y == 7:
        return RFUR
    e = vnoise(gx, gy, 33, 2.2)
    if e > 0.86:
        return EMBER_L if e > 0.92 else EMBER                # 비늘 틈 불씨 (드물게)
    return lump(CHAR, gx, gy, 31, 44, 2.6)


def bifang_color(part, k, x, y, gx, gy):
    if part == "head" and k == "north" and y == 1 and 3 <= x <= 4:
        return BEAK                                      # 이마의 흰 부리 장식
    if part == "body" and k == "north" and 3 <= x <= 4 and 1 <= y <= 2:
        return BEAK
    if part == "boot" and y >= 11:
        return BORANGE if x % 2 else BYELLOW              # 발끝 불꽃 깃
    if part in ("arm", "body", "leg") and k != "top":
        hem = {"arm": 7, "body": 11, "leg": 10}[part]
        if y == hem or (y == hem - 1 and (x + gx) % 3 == 0):
            return BORANGE if (x + gy) % 2 else BYELLOW      # 아랫단 불꽃 깃 끝
    w = vnoise(gx, gy, 43, 2.8)
    if w > 0.70:
        return BRED if w < 0.84 else BORANGE                 # 붉은 깃 덩어리
    return lump(TEAL, gx, gy, 41, 40, 2.4)


def ink_color(part, k, x, y, gx, gy):
    if part == "body" and y == 7:
        return SILVER                                    # 허리끈
    if part == "arm" and y == 7:
        return SILVER                                    # 넓은 소매 끝단
    if part == "boot" and y in (7, 11):
        return SILVER
    if part == "head" and k != "top" and y == 2:
        return SILVER                                    # 두건 띠
    if part == "body" and k == "north" and abs(x - 3.5) <= 3.5 - y * 0.6 and y < 5:
        return SILVER if abs(x - 3.5) > 2.4 - y * 0.6 else silk_px(gx, gy)   # 교차 깃
    return silk_px(gx, gy, 0.7)


def turtle_color(part, k, x, y, gx, gy):
    if part == "body" and k == "north" and y >= 6:
        return SEAM if y in (6, 9) else BELLY            # 배딱지
    if part == "body" and k == "north" and 3 <= x <= 4 and y in (2, 3):
        return (150, 172, 58)                             # 가슴의 심장 무늬
    if part == "boot" and y >= 11:
        return SEAM
    return shell_px(gx, gy)


def bristle_color(part, k, x, y, gx, gy):
    if part == "head" and k == "top" and x in (1, 6) and y <= 1:
        return FUR_W                                      # 귀
    if part == "body" and y == 8:
        return FUR_DK
    if part == "body" and k == "north" and y == 8 and x in (3, 4):
        return CLAW                                       # 허리의 송곳니
    if part == "boot" and y >= 9:
        return tone(FUR_DK, 10 if y == 9 else 0)          # 짙은 신발 밑
    if part == "arm" and y == 5 and k in ("west", "east"):
        return KNOT_R if x % 2 else KNOT_T                # 팔의 붉은·청록 매듭 (한 곳)
    if part in ("arm", "body", "leg") and k != "top":
        hem = {"arm": 7, "body": 11, "leg": 10}[part]
        if y == hem and (x + gx) % 2 == 0:
            return FUR_G                                     # 들쭉날쭉한 털끝
    n = vnoise(gx, gy, 53, 1.6)
    if n > 0.88:
        return NEEDLE                                        # 털 사이 쇠바늘
    g = vnoise(gx, gy, 51, 2.8)
    return FUR_G if g < 0.22 else lump(FUR_W, gx, gy, 52, 22, 2.0)


def luwu_color(part, k, x, y, gx, gy):
    patches = blobs(61, 14, 64, 64, 1.6, 2.8)
    if part == "head" and k == "top" and x in (1, 6) and y <= 1:
        return LU_C                                       # 귀 안쪽
    if part == "body" and y == 8:
        return LU_B                                       # 가죽 허리띠
    if part == "body" and k == "north" and y == 8 and x in (3, 4):
        return CLAW                                       # 허리 발톱
    if part == "arm" and y == 0 and k != "bottom":
        return CLAW if x % 2 else LU_C                    # 어깨 발톱
    if part == "boot" and y >= 11:
        return LU_B
    if part in ("arm", "body", "leg") and k != "top":
        hem = {"arm": 7, "body": 11, "leg": 10}[part]
        if y == hem and (x + gx) % 2 == 0:
            return LU_C                                      # 크림색 털끝
    # 원본 육오처럼 호랑이 줄무늬: 물결치며 군데군데 끊기는 짙은 갈색 띠
    wave = gy + 1.4 * math.sin(gx * 0.55 + gy * 0.2) + 0.6 * math.sin(gx * 1.3)
    if wave % 5.0 < 1.1 and vnoise(gx, gy, 67, 2.0) > 0.28:
        return LU_B
    return lump(LU_O, gx, gy, 61, 26, 2.4)


# 덮는 자리: 투구 얼굴은 비우고, 팔은 어깨부터 7줄, 신발은 아래 5줄, 바지는 허리 4줄 + 다리 11줄
def cover(part, k, x, y):
    if part == "head":
        return not (k == "bottom" or (k == "north" and 2 <= x <= 5 and y >= 3))
    if part == "arm":
        return k == "top" or y <= 7
    if part == "boot":
        return k != "top" and y >= 7
    if part == "waist":
        return k == "bottom" or y <= 3
    if part == "leg":
        return y <= 10
    return True


def equipment(name, color):
    T = Img(64, 32, 9900 + len(name))
    for part, (u, v, w, h, d) in (("head", (0, 0, 8, 8, 8)), ("body", (16, 16, 8, 12, 4)), ("arm", (40, 16, 4, 12, 4)), ("boot", (0, 16, 4, 12, 4))):
        paint(T, u, v, w, h, d, lambda k, x, y, fw, fh, part=part: color(part, k, x, y, x + FACE_OFF[k], y + (40 if part == "arm" else 20 if part == "boot" else 0))
              if cover(part, k, x, y) else None)
    T.save("entity", "equipment", "humanoid", f"{name}.png")
    L = Img(64, 32, 9950 + len(name))
    for part, (u, v, w, h, d) in (("waist", (16, 16, 8, 12, 4)), ("leg", (0, 16, 4, 12, 4))):
        def fn(k, x, y, fw, fh, part=part):
            if not cover(part, k, x, y):
                return None
            mapped = "body" if part == "waist" else "boot"
            if part == "leg" and y >= 7:
                mapped = "legx"                          # 다리 아래쪽은 신발 장식 없이
            gx, gy = x + FACE_OFF[k], y + (0 if part == "waist" else 30)
            return color(mapped if mapped != "legx" else "leg", k, x, y if part == "leg" else min(y, 7), gx, gy)
        paint(L, u, v, w, h, d, fn)
    L.save("entity", "equipment", "humanoid_leggings", f"{name}.png")
    wjson(os.path.join(A, "equipment", f"{name}.json"), {"layers": {"humanoid": [{"texture": f"{NS}:{name}"}], "humanoid_leggings": [{"texture": f"{NS}:{name}"}]}})


# ------------------------------------------------------------------ 갑옷 아이콘
def armor_icons(name, color, outline, accent, hem=None):
    for i, kind in enumerate(PARTS):
        T = Img(16, 16, 9800 + i + len(name))
        for x, y in cells(kind):
            T.px(x, y, color("plain", "south", 0, 0, x + 3, y + 2), 3)      # 무늬 바탕만, 장식은 accent 가
        if hem:
            bottom = {}
            for x, y in cells(kind):
                bottom[x] = max(bottom.get(x, -1), y)
            for x, y in bottom.items():
                if kind != "helmet" and (x % 2 == 0 or kind == "boots"):
                    T.px(x, y, hem)
        accent(T, kind)
        T.outline(outline)
        T.save("item", f"{name}_{kind}.png")
        item_model(f"{name}_{kind}")


def acc_heat(T, kind):
    if kind == "chestplate":
        for x in (1, 2, 3, 12, 13, 14):
            T.px(x, 3, RFUR_L if x % 2 else RFUR); T.px(x, 4, RFUR)
        for x in range(3, 13):
            T.px(x, 11, (150, 36, 30))
    if kind == "helmet":
        for x in range(4, 12):
            T.px(x, 3, CHAR_D)
        T.px(7, 5, EMBER); T.px(8, 5, EMBER_L)
    if kind == "boots":
        for x in (2, 3, 4, 5, 10, 11, 12, 13):
            T.px(x, 7, RFUR)


def acc_bifang(T, kind):
    if kind == "helmet":
        for x, y in [(4, 1), (5, 0), (6, 1), (7, 0), (8, 0), (9, 1), (10, 0), (11, 1)]:
            T.px(x, y, BRED if x % 2 else BORANGE)        # 솟은 깃
        T.px(7, 4, BEAK); T.px(8, 4, BEAK); T.px(7, 5, BEAK)
    if kind == "chestplate":
        T.px(7, 4, BEAK); T.px(8, 4, BEAK); T.px(7, 5, BEAK); T.px(8, 5, (210, 204, 190))
    if kind == "boots":
        for x in (1, 2, 3, 4, 5, 6, 9, 10, 11, 12, 13, 14):
            T.px(x, 12, BORANGE if x % 2 else BYELLOW)


def acc_ink(T, kind):
    if kind == "chestplate":
        for i in range(4):
            T.px(5 + i, 3 + i, SILVER); T.px(10 - i, 3 + i, SILVER)
        for x in range(3, 13):
            T.px(x, 9, SILVER)
        for x in (0, 1, 14, 15):
            T.px(x, 7, SILVER)
    if kind == "helmet":
        for x in range(3, 13):
            T.px(x, 5, SILVER)
        T.px(12, 6, SILVER); T.px(12, 7, SILVER); T.px(13, 8, SILVER)
    if kind == "leggings":
        for x in range(3, 13):
            T.px(x, 2, SILVER)
    if kind == "boots":
        for x in (2, 3, 4, 5, 10, 11, 12, 13):
            T.px(x, 7, SILVER)


def acc_turtle(T, kind):
    if kind == "chestplate":
        for y in (9, 10, 11, 12, 13):
            for x in range(4, 12):
                T.px(x, y, SEAM if y in (9, 12) else BELLY)
        T.px(7, 5, (150, 172, 58)); T.px(8, 5, (150, 172, 58)); T.px(7, 6, (150, 172, 58))
    if kind == "boots":
        for x in (1, 2, 3, 4, 5, 6, 9, 10, 11, 12, 13, 14):
            T.px(x, 12, SEAM)


def acc_bristle(T, kind):
    if kind == "helmet":
        for x, y in [(3, 1), (4, 1), (4, 2), (11, 1), (12, 1), (11, 2)]:
            T.px(x, y, FUR_W)
        for x in range(5, 11):
            T.px(x, 6, FUR_DK)
    if kind == "chestplate":
        for x in range(3, 13):
            T.px(x, 11, FUR_DK)
        T.px(7, 11, CLAW); T.px(8, 11, CLAW); T.px(7, 12, CLAW)
    if kind == "boots":
        for y in (10, 11, 12):
            for x in (1, 2, 3, 4, 5, 6, 9, 10, 11, 12, 13, 14):
                if T.get(x, y)[3]:
                    T.px(x, y, FUR_DK if y > 10 else (80, 76, 86))


def acc_luwu(T, kind):
    # 원본 육오의 호랑이 줄무늬: 양옆에서 안쪽으로 들어오다 끊기는 짙은 갈색 띠 (가운데는 비운다)
    for y0 in range(2, 16, 3):
        for x in range(16):
            y = y0 + (1 if (x // 2) % 3 == 1 else 0)
            if T.get(x, y)[3] and T.get(x, y)[:3] != LU_C and not (6 <= x <= 9) and (x + y0) % 6 != 0:
                T.px(x, y, LU_B)
    if kind == "helmet":
        for x, y in [(3, 1), (4, 1), (4, 2), (11, 1), (12, 1), (11, 2)]:
            T.px(x, y, LU_O)
        T.px(4, 2, LU_C); T.px(11, 2, LU_C)
    if kind == "chestplate":
        for x in range(3, 13):
            T.px(x, 11, LU_B)
        T.px(1, 4, CLAW); T.px(14, 4, CLAW); T.px(7, 11, CLAW); T.px(8, 12, CLAW)
    if kind == "boots":
        for x in (1, 2, 3, 4, 5, 6, 9, 10, 11, 12, 13, 14):
            T.px(x, 12, LU_B)


SETS = [("heat_scale", heat_color, (24, 16, 18), acc_heat, None), ("bifang_flame", bifang_color, (14, 40, 48), acc_bifang, BORANGE),
        ("ink_silk", ink_color, (10, 10, 24), acc_ink, None), ("earth_turtle", turtle_color, (52, 40, 22), acc_turtle, None),
        ("bristle_white_fur", bristle_color, (48, 46, 56), acc_bristle, FUR_G), ("luwu_pelt", luwu_color, (60, 36, 20), acc_luwu, LU_C)]


def icon_color(fn):
    """아이콘은 머리 부위 규칙(얼굴 구멍)을 쓰지 않도록 'icon'을 몸통으로 바꿔 부른다."""
    return lambda part, k, x, y, gx, gy: fn("body" if part in ("icon", "leg") else part, k, x, y if part != "leg" else min(y, 7), gx, gy)


# ------------------------------------------------------------------ 재료 · 장신구 · 무기 아이콘
def handheld(name):
    wjson(os.path.join(A, "items", f"{name}.json"), {"model": {"type": "minecraft:model", "model": f"{NS}:item/{name}"}})
    wjson(os.path.join(A, "models", "item", f"{name}.json"), {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{NS}:item/{name}"}})


def line(T, x0, y0, x1, y1, c, j=0, w=1):
    n = max(abs(x1 - x0), abs(y1 - y0)) * 2 + 1
    for i in range(n + 1):
        t = i / n
        x, y = x0 + (x1 - x0) * t, y0 + (y1 - y0) * t
        for d in range(w):
            T.px(int(round(x)) + d, int(round(y)), c, j)


def misc_icons():
    # 내열 비늘: 검은 비늘 판, 가운데 불씨, 아래 붉은 털
    T = Img(16, 16, 10001)
    for x in range(16):
        for y in range(16):
            if (x - 7.5) ** 2 / 42 + (y - 7) ** 2 / 34 <= 1 and y < 13:
                c = scale_px(x, y, CHAR, 0)
                if (x - 7.5) ** 2 + (y - 7) ** 2 < 5:
                    c = EMBER_L if (x - 7.5) ** 2 + (y - 7) ** 2 < 2 else EMBER
                T.px(x, y, c, 4)
    for x in range(4, 13):
        T.px(x, 12 + (x % 3 == 0), RFUR if x % 2 else RFUR_L)
        T.px(x, 13, RFUR) if x % 3 else None
    T.outline((22, 14, 16)); T.save("item", "heat_scale.png"); item_model("heat_scale")
    # 먹빛 물비단: 접힌 비단 한 필, 은빛 단
    T = Img(16, 16, 10002)
    for x in range(1, 15):
        for y in range(4, 14):
            if y - 4 <= x * 0.2 + 7 and not (y > 11 and x < 3):
                T.px(x, y, silk_px(x * 2, y * 2, 1.0), 3)
    for x in range(1, 15):
        T.px(x, 4, tone(SHEEN, 10)); T.px(x, 13, SILVER) if x > 2 else None
    for y in range(5, 13):
        T.px(14, y, SILVER)
    T.outline((10, 10, 22)); T.save("item", "ink_silk.png"); item_model("ink_silk")
    # 쇠바늘 흰털: 흰 털 다발에서 회색 쇠바늘이 비죽
    T = Img(16, 16, 10003)
    for x in range(16):
        for y in range(16):
            if (x - 7.5) ** 2 / 40 + (y - 9) ** 2 / 22 <= 1:
                T.px(x, y, fur_px(x, y, FUR_W, (252, 252, 250), FUR_G, 3), 3)
    for x0, y0, x1, y1 in [(4, 6, 2, 1), (7, 5, 7, 0), (10, 6, 12, 1), (12, 8, 15, 5), (3, 8, 0, 5)]:
        line(T, x0, y0, x1, y1, NEEDLE)
        T.px(x1, y1, (210, 214, 226))
    T.outline((60, 60, 70)); T.save("item", "bristle_white_fur.png"); item_model("bristle_white_fur")
    # 필방의 부리 반지: 검은 비늘 고리 + 붉은 끈 + 위에 흰 부리 발톱
    T = Img(16, 16, 10004)
    for k in range(80):
        a = 2 * math.pi * k / 80
        for rr in (4.2, 5.0, 5.8):
            x, y = 7.5 + rr * math.cos(a), 9.5 + rr * 0.8 * math.sin(a)
            T.px(int(round(x)), int(round(y)), EMBER if (k % 20 == 3 and rr == 5.0) else tone(CHAR, -10 if rr == 5.8 else 8 if rr == 4.2 else 0), 3)
    for x, y in [(3, 7), (4, 6), (11, 6), (12, 7), (3, 12), (12, 12)]:
        T.px(x, y, RFUR)
    for i in range(7):                                 # 위로 휜 흰 부리
        x = 4 + i
        y = 4 - int(round(2.4 * math.sin(i / 6 * math.pi * 0.9)))
        T.px(x, y, BEAK); T.px(x, y + 1, tone(BEAK, -26)) if i < 5 else None
    T.px(11, 4, (200, 190, 170)); T.px(12, 5, (180, 170, 150))
    T.outline((24, 16, 18)); T.save("item", "bifang_beak_ring.png"); item_model("bifang_beak_ring")
    # 검은 물결비단 망토: 퍼지는 망토, 흰 안감 가장자리, 목에 거북 고리
    T = Img(16, 16, 10005)
    for y in range(2, 16):
        half = 2.5 + (y - 2) * 0.48
        for x in range(16):
            if abs(x - 7.5) <= half:
                edge = abs(x - 7.5) > half - 1.0 or y == 15
                T.px(x, y, SILVER if edge else silk_px(x * 2, y * 2, 2.0), 3)
    for x in range(5, 11):
        T.px(x, 1, NAVY_D); T.px(x, 2, SHEEN)
    T.px(7, 3, (120, 150, 50)); T.px(8, 3, (120, 150, 50)); T.px(7, 4, (90, 116, 40)); T.px(8, 4, (90, 116, 40))
    T.outline((8, 8, 20)); T.save("item", "black_wave_silk_cape.png"); item_model("black_wave_silk_cape")
    # 가벼운 흰 범 허리띠: 흰 털 고리 + 가운데 상아 송곳니 + 양옆 회색 발톱
    T = Img(16, 16, 10006)
    for k in range(90):
        a = 2 * math.pi * k / 90
        for rr in (5.4, 6.2, 7.0):
            x, y = 7.5 + rr * math.cos(a), 6.5 + rr * 0.45 * math.sin(a)
            inner = rr == 5.4 and math.sin(a) < 0
            T.px(int(round(x)), int(round(y)), FUR_DK if inner else (FUR_W if (k + int(rr)) % 4 else FUR_G), 3)
    for x, y in [(3, 8), (4, 8), (11, 8), (12, 8)]:
        T.px(x, y, KNOT_R if x in (3, 12) else KNOT_T)
    for i in range(6):
        T.px(7, 8 + i, CLAW); T.px(8, 8 + i, tone(CLAW, -16)) if i < 4 else None
    for x in (5, 10):
        for i in range(4):
            T.px(x + (i // 2) * (1 if x > 7 else -1), 9 + i, (120, 120, 132))
    T.outline((40, 38, 46)); T.save("item", "light_white_tiger_belt.png"); item_model("light_white_tiger_belt")


def weapon_icons():
    # 지옥불꽃 창: 검은 비늘 자루 + 붉은 끈 + 화서의 앞니 창끝 + 불꽃
    T = Img(16, 16, 10101)
    line(T, 1, 14, 11, 4, CHAR, 4)
    line(T, 2, 14, 12, 4, CHAR_D, 3)
    for k in (3, 7):
        T.px(1 + k, 13 - k, RFUR); T.px(2 + k, 13 - k, RFUR_L)
    for i in range(4):                                # 상아 창끝
        T.px(11 + i, 4 - i, BEAK); T.px(12 + i, 4 - i, tone(BEAK, -30)) if i < 3 else None
    T.px(15, 0, (250, 248, 240))
    for x, y, c in [(10, 2, EMBER), (13, 5, EMBER_L), (9, 4, BORANGE), (14, 3, EMBER)]:
        T.px(x, y, c)
    T.outline((24, 14, 14)); T.save("item", "hellfire_spear.png"); handheld("hellfire_spear")
    # 필방의 불깃 부채: 반원으로 편 부채, 청록 깃 + 붉은·주황·노랑 끝, 갈색 살, 흰 부리 사북
    T = Img(16, 16, 10102)
    cx, cy = 7.5, 14.0
    for x in range(16):
        for y in range(16):
            dx, dy = x - cx, cy - y
            r = math.hypot(dx, dy)
            if dy < 0 or r > 8.8 or r < 2.0:
                continue
            a = math.degrees(math.atan2(dy, dx))
            if a < 12 or a > 168:
                continue
            ribbon = int(a // 26)
            c = TEAL if r < 5.5 else (BRED if r < 7.0 else (BORANGE if r < 8.0 else BYELLOW))
            if ribbon % 2:
                c = tone(c, -14)
            T.px(x, y, c, 4)
    for ang in (20, 46, 72, 98, 124, 150):
        a = math.radians(ang)
        for rr in range(2, 6):
            T.px(int(round(cx + rr * math.cos(a))), int(round(cy - rr * math.sin(a))), WOOD)
    T.px(7, 13, BEAK); T.px(8, 13, BEAK); T.px(7, 14, BEAK); T.px(8, 14, (200, 196, 184))
    T.outline((30, 20, 16)); T.save("item", "bifang_flame_fan.png"); handheld("bifang_flame_fan")
    # 검은 비단 채찍: 나무 손잡이 + 은빛 술 + 물결치며 뻗는 먹빛 비단 띠 (끝으로 갈수록 가늘다)
    T = Img(16, 16, 10103)
    for i in range(4):
        T.px(1 + i, 14 - i, WOOD, 3); T.px(2 + i, 14 - i, WOOD_D, 3)
    T.px(0, 15, SILVER); T.px(1, 15, SILVER); T.px(0, 14, SILVER)
    for k in range(80):
        t = k / 79
        x = 5.0 + 10.0 * t
        y = 10.5 - 9.5 * t + 2.4 * math.sin(t * math.pi * 2.2)
        w = 2 if t < 0.7 else 1
        for d in range(w):
            c = SHEEN if (k // 6) % 4 == 0 else NAVY
            T.px(int(round(x)), int(round(y)) + d, c if d == 0 else NAVY_D, 2)
    T.px(15, 1, SILVER)
    T.outline((8, 8, 20)); T.save("item", "black_silk_whip.png"); handheld("black_silk_whip")
    # 아마로크 발톱 장갑: 짙은 장갑 + 흰 털 소매 + 휜 회색 발톱 넷
    T = Img(16, 16, 10104)
    for x in range(3, 12):
        for y in range(6, 14):
            if not (y > 11 and x > 9):
                T.px(x, y, FUR_DK if y < 11 else (FUR_W if (x + y) % 3 else FUR_G), 4)
    for x in range(3, 12):
        T.px(x, 11, KNOT_R if x == 6 else KNOT_T if x == 7 else FUR_W)
    for i, x0 in enumerate((3, 5, 7, 9)):
        for k in range(6):
            x = x0 + int(round(1.6 * math.sin(k / 5 * 1.4)))
            T.px(x, 6 - k, (200, 202, 214) if k > 3 else (120, 120, 132))
    T.outline((24, 22, 30)); T.save("item", "amarok_claw_gloves.png")
    wjson(os.path.join(A, "models", "item", "amarok_claw_gloves.json"), {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{NS}:item/amarok_claw_gloves"}})
    # 3인칭에선 손에 든 그림 대신 두 손의 장갑 (CraftWearLayer) 이 보인다
    wjson(os.path.join(A, "items", "amarok_claw_gloves.json"), {"model": {"type": "minecraft:select", "property": "minecraft:display_context",
          "cases": [{"when": ["thirdperson_righthand", "thirdperson_lefthand"], "model": {"type": "minecraft:empty"}}],
          "fallback": {"type": "minecraft:model", "model": f"{NS}:item/amarok_claw_gloves"}}})
    # 육오의 발톱 전투도끼: 긴 자루(갈색, 아래 꼬리털 술) + 쇠 머리 + 상아 발톱 날
    T = Img(16, 16, 10105)
    line(T, 2, 15, 11, 4, WOOD, 4)
    line(T, 3, 15, 12, 4, WOOD_D, 3)
    for k in (4, 7):
        T.px(2 + k, 14 - k, LU_B)
    T.px(1, 15, LU_O); T.px(2, 14, LU_C); T.px(0, 15, LU_O)
    for x in range(16):
        for y in range(11):
            out = (x - 9.6) ** 2 + (y - 4.6) ** 2 <= 5.8 ** 2
            inn = (x - 7.4) ** 2 + (y - 4.6) ** 2 <= 4.9 ** 2
            if out and not inn and x >= 10:
                T.px(x, y, CLAW if (x - 9.6) ** 2 + (y - 4.6) ** 2 > 4.4 ** 2 else tone(CLAW, -34), 3)   # 발톱 초승달 날
    for x, y in [(9, 4), (10, 4), (9, 5), (10, 5), (9, 3), (10, 6)]:
        T.px(x, y, STEEL)                                   # 쇠 자루끼움
    for x, y in [(8, 3), (7, 2), (8, 6), (7, 7)]:
        T.px(x, y, CLAW)                                    # 뒤쪽 작은 발톱
    T.outline((40, 26, 16)); T.save("item", "luwu_claw_battleaxe.png"); handheld("luwu_claw_battleaxe")


def mid_ward_icons():
    """중간 단계 아이콘: 하위 방어구 그림에 중간보스 재료 장식을 더한다."""
    from PIL import Image
    for low, mid, marks in (
            ("heatproof_scale_chestplate", "blazing_heatproof_scale_chestplate", [(7, 4, BEAK), (8, 4, BEAK), (7, 5, BEAK), (8, 5, (210, 204, 190)),
                                                                                  (4, 9, EMBER_L), (11, 9, EMBER_L), (5, 12, EMBER), (10, 12, EMBER)]),
            ("flowing_frost_helmet", "earth_turtle_flowing_frost_helmet", [(7, 4, (150, 172, 58)), (8, 4, (150, 172, 58)), (7, 3, (120, 150, 50)), (8, 3, (120, 150, 50)),
                                                                           (5, 4, SEAM), (10, 4, SEAM)]),
            ("bristle_fur_boots", "luwu_bristle_fur_boots", [(2, 10, CLAW), (3, 11, CLAW), (13, 10, CLAW), (12, 11, CLAW), (4, 8, LU_O), (11, 8, LU_O)])):
        src = Image.open(os.path.join(A, "textures", "item", f"{low}.png")).convert("RGBA")
        T = Img(16, 16, 1)
        T.img = src.copy()
        for x, y, c in marks:
            if T.get(x, y)[3]:
                T.px(x, y, c)
        T.save("item", f"{mid}.png")
        item_model(mid)


# ------------------------------------------------------------------ 몸에 보이는 장신구·장갑
def worn():
    # 장갑 (64×64, 팔 40,16 · 발톱 0,32): 팔 아래 반쯤 짙은 가죽 + 흰 털 소매
    T = Img(64, 64, 10301)

    def arm(k, x, y, w, h):
        if k == "top" or y < 5:
            return None
        if y in (5, 6):
            return FUR_W if (x + y) % 3 else FUR_G
        if y == 7 and k in ("west", "east"):
            return KNOT_R if x % 2 else KNOT_T
        return tone(FUR_DK, -int(10 * (y - 7) / 5))
    paint(T, 40, 16, 4, 12, 4, arm)
    for i in range(3):
        paint(T, i * 4, 32, 1, 4, 1, lambda k, x, y, w, h: (200, 204, 216) if y >= 2 else (120, 120, 132))
    T.save("entity", "worn", "amarok_claw_gloves.png")
    # 망토 (64×32, 상자 11×18×1 at 0,0): 겉은 먹빛 비단, 안은 은빛, 가장자리 은색 단
    T = Img(64, 32, 10302)

    def cape(k, x, y, w, h):
        if k == "north":
            return tone(SILVER, -10)
        if k in ("west", "east", "top", "bottom"):
            return SILVER
        if y >= h - 1 or x in (0, w - 1):
            return SILVER
        if y == 0 and 4 <= x <= 6:
            return (120, 150, 50)                    # 거북 고리
        return silk_px(x * 2, y * 2, 2.5)
    paint(T, 0, 0, 11, 18, 1, cape)
    T.save("entity", "worn", "black_wave_silk_cape.png")
    # 허리띠 (32×32, 띠 8×2×4 at 0,0 · 송곳니 1×3×1 at 0,12)
    T = Img(32, 32, 10303)
    paint(T, 0, 0, 8, 2, 4, lambda k, x, y, w, h: FUR_W if (x + y) % 3 else FUR_G)
    paint(T, 0, 12, 1, 3, 1, lambda k, x, y, w, h: CLAW if y < 2 else tone(CLAW, -30))
    T.save("entity", "worn", "light_white_tiger_belt.png")


def effect_icon():
    T = Img(18, 18, 10401)
    for x in range(18):
        for y in range(18):
            if (x - 8.5) ** 2 + (y - 9) ** 2 <= 49:
                T.px(x, y, LU_O if (x - 8.5) ** 2 + (y - 9) ** 2 > 16 else LU_C, 6)
    for i, x0 in enumerate((5, 8, 11)):              # 할퀸 발톱 자국 셋
        for k in range(7):
            T.px(x0 + k // 3, 5 + k, (150, 30, 24))
    T.outline((60, 34, 16)); T.save("mob_effect", "luwu_fury.png")


# ------------------------------------------------------------------ 조합법 · 태그
def shaped(name, pattern, key, result, cat="equipment"):
    wjson(os.path.join(D, NS, "recipe", f"{name}.json"), {"type": "minecraft:crafting_shaped", "category": cat, "pattern": pattern, "key": key, "result": {"id": result, "count": 1}})


def shapeless(name, items, result):
    wjson(os.path.join(D, NS, "recipe", f"{name}.json"), {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": items, "result": {"id": result, "count": 1}})


def smith(name, base, addition, result):
    wjson(os.path.join(D, NS, "recipe", f"{name}.json"), {"type": "minecraft:smithing_transform", "base": base, "addition": addition, "result": {"id": result}})


VANILLA = {"helmet": ["MMM", "M M"], "chestplate": ["M M", "MMM", "MMM"], "leggings": ["MMM", "M M", "M M"], "boots": ["M M", "M M"]}
ONE_GAP = {"helmet": ["MMM", "MOM"], "chestplate": ["MOM", "MMM", "MMM"], "leggings": ["MMM", "MOM", "M M"], "boots": ["MOM", "M M"]}


def recipes():
    S, STR, STICK, IRON = "minecraft:string", "minecraft:string", "minecraft:stick", "minecraft:iron_ingot"
    # 주작
    shaped("bifang_beak_ring", ["FSF", "C C", "IBI"], {"F": af("fire_rat_fur"), "S": S, "C": af("salamander_scale"),
                                                     "I": af("fire_rat_incisor"), "B": af("bifang_white_beak")}, af("bifang_beak_ring"))
    shapeless("heat_scale", [af("salamander_scale"), af("fire_rat_fur")], af("heat_scale"))
    for k in PARTS:
        shaped(f"heat_scale_{k}", VANILLA[k], {"M": af("heat_scale")}, af(f"heat_scale_{k}"))
        shaped(f"bifang_flame_{k}", ONE_GAP[k], {"M": af("bifang_flame_feather"), "O": af("bifang_white_beak")}, af(f"bifang_flame_{k}"))
        shaped(f"ink_silk_{k}", VANILLA[k], {"M": af("ink_silk")}, af(f"ink_silk_{k}"))
        shaped(f"earth_turtle_{k}", ONE_GAP[k], {"M": af("earth_turtle_carapace"), "O": af("earth_turtle_heart")}, af(f"earth_turtle_{k}"))
        shaped(f"bristle_white_fur_{k}", VANILLA[k], {"M": af("bristle_white_fur")}, af(f"bristle_white_fur_{k}"))
        shaped(f"luwu_pelt_{k}", ONE_GAP[k], {"M": af("luwu_tail_hair"), "O": af("luwu_claw")}, af(f"luwu_pelt_{k}"))
    shaped("hellfire_spear", ["IH ", "H| ", "  I"], {"I": af("fire_rat_incisor"), "H": af("heat_scale"), "|": STICK}, af("hellfire_spear"))
    smith("heatproof_scale_chestplate_from_heat_scale", "minecraft:diamond_chestplate", af("heat_scale"), af("heatproof_scale_chestplate"))
    shaped("bifang_flame_fan", ["FFF", "|B|"], {"F": af("bifang_flame_feather"), "B": af("bifang_white_beak"), "|": STICK}, af("bifang_flame_fan"))
    # 현무
    shaped("black_wave_silk_cape", ["SHS", "RWR", "I I"], {"S": af("soaked_sobok"), "H": af("earth_turtle_heart"), "R": af("umibozu_torn_robe"),
                                                         "W": "minecraft:white_wool", "I": af("umibozu_ink")}, af("black_wave_silk_cape"))
    shapeless("ink_silk", [af("umibozu_torn_robe"), af("soaked_sobok")], af("ink_silk"))
    shaped("black_silk_whip", ["SSS", "I T", "  |"], {"S": af("ink_silk"), "I": af("umibozu_ink"), "T": "minecraft:lead", "|": STICK}, af("black_silk_whip"))
    smith("flowing_frost_helmet_from_ink_silk", "minecraft:diamond_helmet", af("ink_silk"), af("flowing_frost_helmet"))
    # 대지거북의 방패 (아스피도켈론 드랍) 를 만들 수도 있게
    shaped("earth_turtle_shield", ["CHC", " | "], {"C": af("earth_turtle_carapace"), "H": af("earth_turtle_heart"), "|": STICK}, af("earth_turtle_shield"))
    # 백호
    shaped("light_white_tiger_belt", ["ASA", "J J", "CLC"], {"A": af("amarok_fur"), "S": S, "J": af("jangsanbeom_fur"),
                                                           "C": af("amarok_claw"), "L": af("luwu_claw")}, af("light_white_tiger_belt"))
    shapeless("bristle_white_fur", [af("jangsanbeom_fur"), af("amarok_fur")], af("bristle_white_fur"))
    shaped("amarok_claw_gloves", ["CCC", "BIB"], {"C": af("amarok_claw"), "B": af("bristle_white_fur"), "I": IRON}, af("amarok_claw_gloves"))
    smith("bristle_fur_boots_from_bristle_white_fur", "minecraft:diamond_boots", af("bristle_white_fur"), af("bristle_fur_boots"))
    shaped("luwu_claw_battleaxe", ["CI ", "C| ", " |T"], {"C": af("luwu_claw"), "I": IRON, "|": STICK, "T": af("luwu_tail_hair")}, af("luwu_claw_battleaxe"))
    # 사방신의 혼 (청룡과 같은 방식: 보스 재료 · 진기 · 보스 재료) → 하위 방어구 + 혼 → 사방신 방어구
    for soul, mat, spirit in (("vermilion_soul", "vermilion_plume", "vermilion_spirit"), ("black_tortoise_soul", "black_tortoise_shell", "black_tortoise_spirit"),
                              ("white_tiger_soul", "white_tiger_claw", "white_tiger_spirit")):
        shaped(f"{soul}_from_spirit", ["MSM"], {"M": af(mat), "S": af(spirit)}, af(soul), "misc")
    # 중간 단계 (번개폭풍 바지처럼 중간보스 재료): 하위 + 필방의 흰 부리 / 대지거북의 심장 / 육오의 발톱
    smith("blazing_heatproof_scale_chestplate", af("heatproof_scale_chestplate"), af("bifang_white_beak"), af("blazing_heatproof_scale_chestplate"))
    smith("earth_turtle_flowing_frost_helmet", af("flowing_frost_helmet"), af("earth_turtle_heart"), af("earth_turtle_flowing_frost_helmet"))
    smith("luwu_bristle_fur_boots", af("bristle_fur_boots"), af("luwu_claw"), af("luwu_bristle_fur_boots"))
    smith("vermilion_chestplate_from_soul", af("blazing_heatproof_scale_chestplate"), af("vermilion_soul"), af("vermilion_chestplate"))
    smith("black_tortoise_helmet_from_soul", af("earth_turtle_flowing_frost_helmet"), af("black_tortoise_soul"), af("black_tortoise_helmet"))
    smith("white_tiger_boots_from_soul", af("luwu_bristle_fur_boots"), af("white_tiger_soul"), af("white_tiger_boots"))


def tags():
    def tag(path, values):
        p = os.path.join(D, path)
        cur = json.load(open(p)) if os.path.exists(p) else {"replace": False, "values": []}
        for v in values:
            if v not in cur["values"]:
                cur["values"].append(v)
        wjson(p, cur)
    tag("curios/tags/item/ring.json", [af("bifang_beak_ring")])
    tag("curios/tags/item/back.json", [af("black_wave_silk_cape")])
    tag("curios/tags/item/belt.json", [af("light_white_tiger_belt")])
    p = os.path.join(D, NS, "curios", "entities", "players.json")
    j = json.load(open(p))
    if "belt" not in j["slots"]:
        j["slots"].append("belt")
    wjson(p, j)
    for i, slot in enumerate(("head", "chest", "leg", "foot")):
        tag(f"minecraft/tags/item/{slot}_armor.json", [af(f"{s}_{PARTS[i]}") for s, *_ in SETS])
    tag("minecraft/tags/item/chest_armor.json", [af("blazing_heatproof_scale_chestplate")])
    tag("minecraft/tags/item/head_armor.json", [af("earth_turtle_flowing_frost_helmet")])
    tag("minecraft/tags/item/foot_armor.json", [af("luwu_bristle_fur_boots")])
    tag(f"{NS}/tags/item/tier/lesser.json", [af("blazing_heatproof_scale_chestplate"), af("earth_turtle_flowing_frost_helmet"), af("luwu_bristle_fur_boots")])
    for s, mat in (("heat_scale", "heat_scale"), ("bifang_flame", "bifang_flame_feather"), ("ink_silk", "ink_silk"),
                   ("earth_turtle", "earth_turtle_carapace"), ("bristle_white_fur", "bristle_white_fur"), ("luwu_pelt", "luwu_tail_hair")):
        tag(f"{NS}/tags/item/repairs_{s}_armor.json", [af(mat)])
    tag(f"{NS}/tags/item/repairs_bifang_flame_fan.json", [af("bifang_flame_feather")])
    tag("minecraft/tags/item/swords.json", [af(n) for n in ("hellfire_spear", "black_silk_whip", "amarok_claw_gloves", "luwu_claw_battleaxe")])
    tag("minecraft/tags/item/enchantable/durability.json", [af("bifang_flame_fan")])
    tag("minecraft/tags/damage_type/bypasses_cooldown.json", [af("amarok_claw_slash"), af("bifang_fan_vortex")])
    tag(f"{NS}/tags/damage_type/magic.json", [af("bifang_fan_flame"), af("bifang_fan_vortex")])   # 마법 + 불 (DamageRules)
    wjson(os.path.join(D, NS, "damage_type", "amarok_claw_slash.json"), {"message_id": "animalfolklore.amarok_claw_slash", "scaling": "never", "exhaustion": 0.1})
    wjson(os.path.join(D, NS, "damage_type", "bifang_fan_vortex.json"), {"message_id": "animalfolklore.bifang_fan_vortex", "scaling": "never", "exhaustion": 0.1, "effects": "burning"})


# ------------------------------------------------------------------ 번역
NAMES = {
    "heat_scale": ("내열 비늘", "Heatproof Scale", ["투구", "흉갑", "각반", "장화"], ["Helmet", "Chestplate", "Leggings", "Boots"]),
    "bifang_flame": ("필방 불깃", "Bifang Flame Feather", ["투구", "흉갑", "각반", "장화"], ["Helmet", "Chestplate", "Leggings", "Boots"]),
    "ink_silk": ("먹빛 물비단", "Ink Silk", ["두건", "저고리", "바지", "신"], ["Hood", "Jacket", "Trousers", "Shoes"]),
    "earth_turtle": ("대지거북 등딱지", "Earth Turtle Shell", ["투구", "갑옷", "각반", "신발"], ["Helmet", "Chestplate", "Leggings", "Boots"]),
    "bristle_white_fur": ("쇠바늘 흰털", "Bristle White Fur", ["투구", "흉갑", "각반", "장화"], ["Helmet", "Chestplate", "Leggings", "Boots"]),
    "luwu_pelt": ("육오 털가죽", "Luwu Pelt", ["투구", "갑옷", "각반", "신발"], ["Helmet", "Chestplate", "Leggings", "Boots"]),
}
SET_TIP = {
    "heat_scale": ("내열 비늘 갑옷 · 불에 타지 않는다 · 내열 비늘로 고친다", "Heatproof scale armor · fireproof · repair with Heatproof Scales"),
    "bifang_flame": ("필방 불깃 갑옷 · 불에 타지 않는다 · 필방의 불깃이나 흰 부리로 고친다", "Bifang flame feather armor · fireproof · repair with Bifang Flame Feathers or White Beaks"),
    "ink_silk": ("먹빛 물비단 옷 · 먹빛 물비단으로 고친다", "Ink silk clothes · repair with Ink Silk"),
    "earth_turtle": ("대지거북 등딱지 갑옷 · 밀치기 저항 +5%씩 · 대지거북의 등딱지나 심장으로 고친다", "Earth turtle shell armor · +5% knockback resistance each · repair with Earth Turtle Carapace or Hearts"),
    "bristle_white_fur": ("쇠바늘 흰털 갑옷 · 쇠바늘 흰털로 고친다", "Bristle white fur armor · repair with Bristle White Fur"),
    "luwu_pelt": ("육오 털가죽 갑옷 · 육오의 꼬리털이나 발톱으로 고친다", "Luwu pelt armor · repair with Luwu Tail Hair or Claws"),
}
LANG = {
    "item.animalfolklore.heat_scale": ("내열 비늘", "Heatproof Scale"),
    "tooltip.animalfolklore.heat_scale.0": ("살라만더 비늘에 화서의 털가죽을 엮었다", "Salamander scale bound with fire rat pelt"),
    "item.animalfolklore.ink_silk": ("먹빛 물비단", "Ink Silk"),
    "tooltip.animalfolklore.ink_silk.0": ("바다 중의 승복과 물귀신의 소복을 하나로 짰다", "The sea monk's robe and the drowned ghost's mourning dress, woven as one"),
    "item.animalfolklore.bristle_white_fur": ("쇠바늘 흰털", "Bristle White Fur"),
    "tooltip.animalfolklore.bristle_white_fur.0": ("장산범의 흰 털과 아마로크의 두터운 털을 꼬았다", "Jangsanbeom white fur twisted with amarok fur"),
    "item.animalfolklore.bifang_beak_ring": ("필방의 부리 반지", "Bifang Beak Ring"),
    "tooltip.animalfolklore.bifang_beak_ring.0": ("반지 장신구", "Ring accessory"),
    "tooltip.animalfolklore.bifang_beak_ring.1": ("불 피해 -60%", "Fire damage -60%"),
    "tooltip.animalfolklore.bifang_beak_ring.2": ("불붙는 시간 -60%", "Burning time -60%"),
    "tooltip.animalfolklore.bifang_beak_ring.3": ("공격 속도 +10%", "+10% Attack speed"),
    "item.animalfolklore.black_wave_silk_cape": ("검은 물결비단 망토", "Black Wave Silk Cape"),
    "tooltip.animalfolklore.black_wave_silk_cape.0": ("등 장신구 · 입으면 등에 망토가 보인다", "Back accessory · shows on your back"),
    "tooltip.animalfolklore.black_wave_silk_cape.1": ("냉기 피해 -60%", "Freezing damage -60%"),
    "tooltip.animalfolklore.black_wave_silk_cape.2": ("수중 호흡 +1", "+1 Oxygen bonus"),
    "tooltip.animalfolklore.black_wave_silk_cape.3": ("물속 이동 속도 +10%", "+10% Water movement"),
    "item.animalfolklore.light_white_tiger_belt": ("가벼운 흰 범 허리띠", "Light White Tiger Belt"),
    "tooltip.animalfolklore.light_white_tiger_belt.0": ("허리 장신구 · 차면 허리에 띠가 보인다", "Belt accessory · shows on your waist"),
    "tooltip.animalfolklore.light_white_tiger_belt.1": ("출혈 저항 60% (출혈이 걸리려 할 때 60% 확률로 버틴다)", "60% Bleeding resistance"),
    "tooltip.animalfolklore.light_white_tiger_belt.2": ("낙하 피해 -30%", "Fall damage -30%"),
    "tooltip.animalfolklore.light_white_tiger_belt.3": ("이동 속도 +10%", "+10% Movement speed"),
    "item.animalfolklore.hellfire_spear": ("지옥불꽃 창", "Hellfire Spear"),
    "tooltip.animalfolklore.hellfire_spear.0": ("찌르면 5초 동안 불이 붙는다 · 휘두르면 창끝에서 불꽃이 튄다", "Sets foes ablaze for 5s · sparks fly from the tip when swung"),
    "tooltip.animalfolklore.hellfire_spear.1": ("사거리 +1블록", "+1 block reach"),
    "item.animalfolklore.bifang_flame_fan": ("필방의 불깃 부채", "Bifang Flame Fan"),
    "tooltip.animalfolklore.bifang_flame_fan.0": ("좌클릭: 바라보는 쪽으로 불꽃을 날린다 (16블록, 마법 4 + 불 6)", "Left-click: hurl a flame where you look (16 blocks, 4 magic + 6 fire damage)"),
    "tooltip.animalfolklore.bifang_flame_fan.1": ("우클릭: 불꽃 소용돌이가 7블록 나아가 2초 머문다 (1초마다 마법 2 + 불 4, 10초마다)", "Right-click: a fire whirl travels 7 blocks and lingers 2s (2 magic + 4 fire damage per second, every 10s)"),
    "tooltip.animalfolklore.bifang_flame_fan.2": ("필방의 불깃이나 흰 부리로 고친다", "Repair with Bifang Flame Feathers or White Beaks"),
    "item.animalfolklore.black_silk_whip": ("검은 비단 채찍", "Black Silk Whip"),
    "tooltip.animalfolklore.black_silk_whip.0": ("맞으면 실명 3초 · 느려짐 5초", "Blinds for 3s and slows for 5s"),
    "tooltip.animalfolklore.black_silk_whip.1": ("빠르고 가볍다 · 사거리 +1.5블록", "Fast and light · +1.5 block reach"),
    "item.animalfolklore.blazing_heatproof_scale_chestplate": ("필방의 불타는 내열 비늘 갑옷", "Bifang's Blazing Heatproof Scale Chestplate"),
    "tooltip.animalfolklore.blazing_heatproof_scale_chestplate.0": ("주작의 열기 완전 차단, 불 피해 -50%", "Fully blocks the Vermilion Bird's heat, fire damage -50%"),
    "tooltip.animalfolklore.blazing_heatproof_scale_chestplate.1": ("+ 주작의 혼 → 주작의 갑옷 (대장장이 작업대) · 마법부여 최대 단계 +1", "+ Vermilion Soul → Vermilion Chestplate (smithing table) · enchantment max level +1"),
    "item.animalfolklore.earth_turtle_flowing_frost_helmet": ("대지거북의 먹빛 물 비단 투구", "Earth Turtle Ink Silk Frost Helmet"),
    "tooltip.animalfolklore.earth_turtle_flowing_frost_helmet.0": ("현무의 혹한·냉기 피해 완전 차단, 물속 호흡", "Fully blocks the Black Tortoise's frost, water breathing"),
    "tooltip.animalfolklore.earth_turtle_flowing_frost_helmet.1": ("+ 현무의 혼 → 현무의 투구 (대장장이 작업대) · 마법부여 최대 단계 +1", "+ Black Tortoise Soul → Black Tortoise Helmet (smithing table) · enchantment max level +1"),
    "item.animalfolklore.luwu_bristle_fur_boots": ("육오의 쇠바늘 흰털 신발", "Luwu Bristle Fur Boots"),
    "tooltip.animalfolklore.luwu_bristle_fur_boots.0": ("백호의 칼바람·출혈 피해 완전 차단", "Fully blocks the White Tiger's gale and bleeding"),
    "tooltip.animalfolklore.luwu_bristle_fur_boots.1": ("+ 백호의 혼 → 백호의 신발 (대장장이 작업대) · 마법부여 최대 단계 +1", "+ White Tiger Soul → White Tiger Boots (smithing table) · enchantment max level +1"),
    "tooltip.animalfolklore.heatproof_scale_armor.1": ("+ 필방의 흰 부리 → 필방의 불타는 내열 비늘 갑옷 (대장장이 작업대) · 마법부여 최대 단계 +1", "+ Bifang's White Beak → Bifang's Blazing Heatproof Scale Chestplate (smithing table) · enchantment max level +1"),
    "tooltip.animalfolklore.bristle_fur_armor.1": ("+ 육오의 발톱 → 육오의 쇠바늘 흰털 신발 (대장장이 작업대) · 마법부여 최대 단계 +1", "+ Luwu Claw → Luwu Bristle Fur Boots (smithing table) · enchantment max level +1"),
    "tooltip.animalfolklore.flowing_frost_helmet.1": ("+ 대지거북의 심장 → 대지거북의 먹빛 물 비단 투구 (대장장이 작업대) · 마법부여 최대 단계 +1", "+ Earth Turtle Heart → Earth Turtle Ink Silk Frost Helmet (smithing table) · enchantment max level +1"),
    "tooltip.animalfolklore.vermilion_soul.0": ("필방의 불타는 내열 비늘 갑옷 + 이 혼 → 주작의 갑옷 (대장장이 작업대)", "Bifang's Blazing Heatproof Scale Chestplate + this soul → Vermilion Chestplate (smithing table)"),
    "tooltip.animalfolklore.white_tiger_soul.0": ("육오의 쇠바늘 흰털 신발 + 이 혼 → 백호의 신발 (대장장이 작업대)", "Luwu Bristle Fur Boots + this soul → White Tiger Boots (smithing table)"),
    "jei.animalfolklore.info.heatproof_scale_armor.1": ("하위신수: 방어 8·강도 2.5, 중간보스: 방어 8·강도 3.25. 불에 타지 않음.", "Lower: 8 armor, 2.5 toughness; middle: 8 armor, 3.25 toughness. Fireproof."),
    "jei.animalfolklore.info.bristle_fur_armor.1": ("하위신수: 방어 3·강도 2.5, 중간보스: 방어 4·강도 3.25.", "Lower: 3 armor, 2.5 toughness; middle: 4 armor, 3.25 toughness."),
    "jei.animalfolklore.info.flowing_frost_armor.2": ("하위신수: 방어 3·강도 2.5, 중간보스: 방어 4·강도 3.25.", "Lower: 3 armor, 2.5 toughness; middle: 4 armor, 3.25 toughness."),
    "item.animalfolklore.amarok_claw_gloves": ("아마로크 발톱 장갑", "Amarok Claw Gloves"),
    "tooltip.animalfolklore.amarok_claw_gloves.0": ("한 번 휘두르면 두 번 벤다 (두 번째는 공격력의 60%)", "Each swing slashes twice (second slash 60% damage)"),
    "tooltip.animalfolklore.amarok_claw_gloves.1": ("벨 때마다 출혈 3초", "Each slash bleeds for 3s"),
    "tooltip.animalfolklore.amarok_claw_gloves.2": ("들면 두 손에 장갑을 낀다", "Worn on both hands while held"),
    "item.animalfolklore.luwu_claw_battleaxe": ("육오의 발톱 전투도끼", "Luwu Claw Battleaxe"),
    "tooltip.animalfolklore.luwu_claw_battleaxe.0": ("무겁고 느리다 · 25% 확률로 출혈 5초", "Heavy and slow · 25% chance to bleed for 5s"),
    "tooltip.animalfolklore.luwu_claw_battleaxe.1": ("우클릭: 산군의 노기 15초 (공격 속도 +0.2, 공격력 +2, 이동 속도 +20%, 받는 피해 -2)", "Right-click: Mountain Lord's Fury for 15s (+0.2 attack speed, +2 attack, +20% speed, -2 damage taken)"),
    "tooltip.animalfolklore.luwu_claw_battleaxe.2": ("대신 자신도 피를 흘린다 · 60초에 한 번", "But you bleed too · once every 60s"),
    "effect.animalfolklore.luwu_fury": ("산군의 노기", "Mountain Lord's Fury"),
    "death.attack.animalfolklore.amarok_claw_slash": ("%1$s이(가) %2$s의 발톱에 두 번 베였다", "%1$s was slashed twice by %2$s's claws"),
    "death.attack.animalfolklore.amarok_claw_slash.item": ("%1$s이(가) %2$s의 %3$s에 두 번 베였다", "%1$s was slashed twice by %2$s using %3$s"),
    "death.attack.animalfolklore.bifang_fan_vortex": ("%1$s이(가) %2$s의 불꽃 소용돌이에 휩쓸렸다", "%1$s was swept up in %2$s's fire whirl"),
    "death.attack.animalfolklore.bifang_fan_vortex.item": ("%1$s이(가) %2$s의 %3$s 소용돌이에 휩쓸렸다", "%1$s was swept up in the whirl of %2$s's %3$s"),
    # 하위 사방신 방어구 (이름·만드는 법 바뀜)
    "item.animalfolklore.flowing_frost_helmet": ("먹빛 물 비단 투구", "Ink Silk Frost Helmet"),
    "jei.animalfolklore.info.heatproof_scale_armor.0": ("대장장이 작업대: 다이아몬드 흉갑 + 내열 비늘.", "Smithing table: diamond chestplate + Heatproof Scale."),
    "jei.animalfolklore.info.flowing_frost_armor.0": ("대장장이 작업대: 다이아몬드 투구 + 먹빛 물비단.", "Smithing table: diamond helmet + Ink Silk."),
    "jei.animalfolklore.info.bristle_fur_armor.0": ("대장장이 작업대: 다이아몬드 부츠 + 쇠바늘 흰털.", "Smithing table: diamond boots + Bristle White Fur."),
    "tooltip.animalfolklore.black_tortoise_soul.0": ("대지거북의 먹빛 물 비단 투구 + 이 혼 → 현무의 투구 (대장장이 작업대)", "Earth Turtle Ink Silk Frost Helmet + this soul → Black Tortoise Helmet (smithing table)"),
}
for s, (ko, en, kp, ep) in NAMES.items():
    for i, k in enumerate(PARTS):
        LANG[f"item.animalfolklore.{s}_{k}"] = (f"{ko} {kp[i]}", f"{en} {ep[i]}")
    LANG[f"tooltip.animalfolklore.{s}_armor.0"] = SET_TIP[s]


def lang():
    for i, code in enumerate(("ko_kr", "en_us")):
        p = os.path.join(A, "lang", f"{code}.json")
        j = json.load(open(p, encoding="utf-8"))
        for k, v in LANG.items():
            j[k] = v[i]
        wjson(p, j)


if __name__ == "__main__":
    for name, color, outline, accent, hem in SETS:
        equipment(name, color)
        armor_icons(name, color, outline, accent, hem)
    misc_icons(); weapon_icons(); mid_ward_icons(); worn(); effect_icon()
    recipes(); tags(); lang()
    print("guardian_line_gen done")
