# 바다 먹거리(고등어·삼치·참치·대하·가리비·키조개·전복): 텍스처 + 모델/블록상태/아이템 정의 + 루트테이블 + 조리법 + 스폰/지형 + 번역
# 실행: python3 tools/sea_gen.py  (저장소 루트에서)
import json, math, os, random
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
A = os.path.join(ROOT, "assets", "animalfolklore")
D = os.path.join(ROOT, "data", "animalfolklore")
NS = "animalfolklore"


# 사용자 결정(2026-12-10)으로 지운 조합법: 생성기를 다시 돌려도 되살아나지 않게 막는다
_REMOVED = set(json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "removed_recipes.json"), encoding="utf-8")))


def wjson(path, obj):
    if os.path.basename(os.path.dirname(path)) == "recipe" and os.path.basename(path)[:-5] in _REMOVED:
        return
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")


def faces(u, v, w, h, d):
    # ModelPart 큐브 UV: top/bottom, 그 아래 줄에 west(머리=오른쪽) / north(앞) / east(머리=왼쪽) / south(뒤)
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "west": (u, v + d, d, h),
            "north": (u + d, v + d, w, h), "east": (u + d + w, v + d, d, h), "south": (u + 2 * d + w, v + d, w, h)}


class Tex:
    def __init__(self, w, h, seed):
        self.img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        self.rnd = random.Random(seed)

    def px(self, x, y, c, a=5):
        if 0 <= x < self.img.width and 0 <= y < self.img.height:
            alpha = c[3] if len(c) > 3 else 255
            self.img.putpixel((x, y), tuple(max(0, min(255, v + self.rnd.randint(-a, a))) for v in c[:3]) + (alpha,))

    def rect(self, r, fn):
        x0, y0, w, h = r
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h):
                c = fn(x - x0, y - y0, w, h)
                if c is not None:
                    self.px(x, y, c)


def mix(a, b, t):
    t = max(0.0, min(1.0, t))
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


# ------------------------------------------------------------------ 몸통형 물고기
SPECS = {  # name: (W, H, L, HL, TH, TL, DH, DL, texW, texH)  — FishModel.Spec 과 같아야 한다
    "mackerel": (2, 3, 7, 3, 4, 3, 2, 3, 32, 32),
    "spanish_mackerel": (2, 3, 10, 4, 5, 3, 2, 4, 64, 32),
    "tuna": (5, 7, 12, 5, 11, 4, 4, 4, 64, 64),
}
PAL = {
    "mackerel": dict(back=(38, 104, 116), bar=(16, 46, 58), flank=(150, 176, 190), belly=(224, 230, 234), fin=(96, 112, 120), eye=(20, 20, 20)),
    "spanish_mackerel": dict(back=(58, 86, 128), bar=(30, 44, 74), flank=(170, 186, 204), belly=(230, 234, 238), fin=(90, 104, 126), eye=(20, 20, 20)),
    "tuna": dict(back=(26, 36, 78), bar=(14, 20, 50), flank=(132, 152, 180), belly=(214, 220, 228), fin=(30, 40, 80), eye=(16, 16, 16), yellow=(232, 196, 60)),
}


def fish_texture(name):
    W, H, L, HL, TH, TL, DH, DL, tw, th = SPECS[name]
    p = PAL[name]
    T = Tex(tw, th, hash(name) & 0xffff)

    def flank(lx, ly, w, h, head_right, along):
        # ly: 위(등)→아래(배). along: 0=머리쪽 1=꼬리쪽
        t = ly / max(1, h - 1)
        if t < 0.38:
            c = p["back"]
            if name == "mackerel" and ((lx * 2 + ly * 3) % 5 == 0):
                c = p["bar"]                                  # 고등어 등의 물결 무늬
            if name == "tuna" and ly == 0:
                c = p["bar"]
        elif t < 0.72:
            c = mix(p["back"], p["flank"], 0.75)
            if name == "spanish_mackerel" and (lx % 3 == 1) and abs(t - 0.5) < 0.12:
                c = p["bar"]                                  # 삼치 옆구리 점 무늬
        else:
            c = p["belly"]
        if name == "tuna" and along > 0.85 and ly == h - 1:
            c = p["yellow"]                                   # 참치 꼬리 쪽 노란 토막지느러미
        return c

    # 몸통 (W, H, L)
    F = faces(0, 0, W, H, L)
    T.rect(F["top"], lambda x, y, w, h: p["bar"] if name == "mackerel" and (y % 2 == 0) and x == w // 2 else p["back"])
    T.rect(F["bottom"], lambda x, y, w, h: p["belly"])
    T.rect(F["west"], lambda x, y, w, h: flank(x, y, w, h, True, 1 - x / max(1, w - 1)))
    T.rect(F["east"], lambda x, y, w, h: flank(x, y, w, h, False, x / max(1, w - 1)))
    T.rect(F["north"], lambda x, y, w, h: flank(x, y, w, h, True, 0))
    T.rect(F["south"], lambda x, y, w, h: mix(p["back"], p["flank"], y / max(1, h - 1)))
    # 머리 (W, H, HL) — 눈은 앞쪽
    Hf = faces(0, L + H + 1, W, H, HL)
    T.rect(Hf["top"], lambda x, y, w, h: p["back"])
    T.rect(Hf["bottom"], lambda x, y, w, h: p["belly"])
    ey = max(1, H // 3)

    def head_side(x, y, w, h, eye_x):
        if x == eye_x and y == ey:
            return p["eye"]
        if name == "tuna" and abs(x - eye_x) <= 1 and abs(y - ey) <= 1:
            return (40, 40, 48) if (x, y) != (eye_x, ey) else p["eye"]
        if x == (w - 1 - eye_x if False else None):
            return None
        c = flank(x, y, w, h, True, 0)
        return mix(c, (40, 50, 60), 0.15) if ((eye_x == w - 1 and x == 0) or (eye_x == 0 and x == w - 1)) else c

    T.rect(Hf["west"], lambda x, y, w, h: head_side(x, y, w, h, w - 1 if w > 2 else 1))       # 머리가 오른쪽
    T.rect(Hf["east"], lambda x, y, w, h: head_side(x, y, w, h, 0))
    T.rect(Hf["north"], lambda x, y, w, h: (60, 60, 70) if y == h // 2 + 1 and 0 < x < w - 1 else flank(x, y, w, h, True, 0))
    # 꼬리 (0, TH, TL): west = 밑동 오른쪽, east = 밑동 왼쪽. 끝으로 갈수록 갈라진다(가운데가 빈다)
    tu = 2 * L + 2 * W + 2

    def tail(x, y, w, h, base_right):
        along = (w - 1 - x) / max(1, w - 1) if base_right else x / max(1, w - 1)
        mid = abs(y - (h - 1) / 2.0) / ((h - 1) / 2.0)
        if along > 0.35 and mid < along * 0.75:
            return None
        if along < 0.35 and mid > 0.55 + along:
            return None
        return mix(p["fin"], p["bar"], along * 0.6)

    TF = faces(tu, 0, 0, TH, TL)
    T.rect(TF["west"], lambda x, y, w, h: tail(x, y, w, h, True))
    T.rect(TF["east"], lambda x, y, w, h: tail(x, y, w, h, False))
    # 등지느러미 (0, DH, DL): 삼각형
    DF = faces(tu, TL + TH + 1, 0, DH, DL)

    def fin(x, y, w, h, base_right):
        along = (w - 1 - x) / max(1, w - 1) if base_right else x / max(1, w - 1)
        if y < (h - 1) * along * 0.9:
            return None
        return p["yellow"] if name == "tuna" and y == h - 1 and along > 0.6 else p["fin"]

    T.rect(DF["west"], lambda x, y, w, h: fin(x, y, w, h, True))
    T.rect(DF["east"], lambda x, y, w, h: fin(x, y, w, h, False))
    T.img.save(os.path.join(A, "textures", "entity", f"{name}.png"))


# ------------------------------------------------------------------ 대하 (32x32)
def prawn_texture():
    T = Tex(32, 32, 77)
    SH = (204, 176, 160); SH_D = (150, 120, 112); TR = (226, 210, 196); ST = (96, 70, 70); EYE = (16, 16, 16); RED = (196, 90, 70)

    def shell(x, y, w, h):
        c = SH if (x + y) % 4 else SH_D
        if y == 0: c = mix(c, ST, 0.4)
        return c

    for k, r in faces(0, 0, 3, 3, 4).items():
        T.rect(r, lambda x, y, w, h: EYE if k in ("west", "east") and y == 0 and ((k == "west" and x == w - 1) or (k == "east" and x == 0)) else shell(x, y, w, h))
    for k, r in faces(14, 0, 1, 1, 2).items():
        T.rect(r, lambda x, y, w, h: RED)
    for u, (w, h, d) in ((0, (3, 3, 2)), (10, (2, 2, 2)), (18, (2, 2, 2))):
        for k, r in faces(u, 7, w, h, d).items():
            T.rect(r, lambda x, y, ww, hh: ST if x == 0 and k in ("west", "east") else (TR if (y + x) % 3 else SH))
    for k, r in faces(0, 12, 4, 0, 3).items():   # 꼬리 부채 (윗면·아랫면)
        T.rect(r, lambda x, y, w, h: RED if y == h - 1 else mix(TR, RED, y / 3))
    for k, r in faces(0, 16, 0, 1, 9).items():   # 더듬이
        T.rect(r, lambda x, y, w, h: RED if x % 2 else (150, 70, 60))
    for k, r in faces(20, 0, 0, 2, 1).items():   # 다리
        T.rect(r, lambda x, y, w, h: RED)
    T.img.save(os.path.join(A, "textures", "entity", "prawn.png"))


# ------------------------------------------------------------------ 가리비 (32x32)
def scallop_texture():
    T = Tex(32, 32, 91)
    TOP = (196, 104, 84); TOP_D = (150, 66, 60); BOT = (232, 214, 186); BOT_D = (200, 180, 150)
    MANT = (232, 150, 96); EYE = (60, 120, 230)

    def ribs(x, y, w, h, a, b):
        return a if x % 2 == 0 else b

    for k, r in faces(0, 0, 7, 1, 6).items():      # 아래 껍데기
        T.rect(r, lambda x, y, w, h: ribs(x, y, w, h, BOT, BOT_D))
    for k, r in faces(0, 7, 7, 1, 6).items():      # 위 껍데기 (윗면이 겉)
        T.rect(r, lambda x, y, w, h: ribs(x, y, w, h, TOP, TOP_D) if k != "bottom" else (MANT if (x + y) % 3 else BOT))
    for k, r in faces(0, 14, 3, 1, 1).items():
        T.rect(r, lambda x, y, w, h: BOT_D)
    for k, r in faces(8, 14, 3, 1, 1).items():
        T.rect(r, lambda x, y, w, h: TOP_D)
    for k, r in faces(0, 18, 6, 1, 5).items():     # 살 + 파란 눈 줄
        T.rect(r, lambda x, y, w, h: EYE if (k != "top" and x % 2 == 0) or (k == "top" and (y in (0, h - 1) or x in (0, w - 1)) and (x + y) % 2 == 0) else MANT)
    T.img.save(os.path.join(A, "textures", "entity", "scallop.png"))


# ------------------------------------------------------------------ 아이템 아이콘 (16x16)
def icon():
    return Tex(16, 16, random.randint(0, 9999))


def outline(T, col=(30, 30, 36)):
    img = T.img
    w, h = img.size
    src = img.copy()
    for x in range(w):
        for y in range(h):
            if src.getpixel((x, y))[3] == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < w and 0 <= ny < h and src.getpixel((nx, ny))[3] > 0:
                        img.putpixel((x, y), col + (255,))
                        break


def fish_icon(back, belly, mark=None, fin=(90, 100, 110), cooked=False, length=1.0):
    T = icon()
    # 대각선(왼쪽 아래 꼬리 → 오른쪽 위 머리)
    for x in range(16):
        for y in range(16):
            u = (x - y) / 2.0                       # 몸 축과 수직
            v = (x + y - 15) / 2.0                  # 몸 축 (-7.5 꼬리 ~ +7.5 머리)
            half = 2.6 * math.sqrt(max(0, 1 - ((v - 0.8) / (5.6 * length)) ** 2))
            if v < -4.3 * length:
                tv = (-v - 4.3 * length)
                if abs(u) <= 0.6 + tv * 0.9 and tv < 2.4:
                    T.px(x, y, fin); continue
            if abs(u) <= half:
                c = back if u < -0.2 else belly
                if mark and u < -0.2 and mark(x, y): c = mark(x, y)
                if cooked: c = mix(c, (150, 96, 50), 0.5)
                T.px(x, y, c, 4)
    # 눈
    hx, hy = 11, 4
    T.px(hx, hy, (240, 240, 240) if cooked else (20, 20, 20), 0)
    outline(T)
    return T.img


def prawn_icon(cooked):
    T = icon()
    body = (230, 110, 70) if cooked else (204, 176, 160)
    dark = (190, 70, 50) if cooked else (150, 120, 112)
    for i in range(9):
        a = math.pi * 0.15 + i * 0.13 * math.pi
        cx, cy = 8 + 4.2 * math.cos(a), 7 + 4.2 * math.sin(a)
        r = 2.2 - i * 0.15
        for x in range(16):
            for y in range(16):
                if (x - cx) ** 2 + (y - cy) ** 2 <= r * r:
                    T.px(x, y, dark if i % 2 else body, 4)
    for i in range(7):                                # 더듬이
        T.px(12 + i // 3, 6 - i, (200, 80, 60) if cooked else (150, 70, 60), 0)
    T.px(11, 8, (20, 20, 20), 0)
    outline(T)
    return T.img


def scallop_icon(cooked):
    T = icon()
    a, b = ((196, 104, 84), (150, 66, 60)) if not cooked else ((236, 196, 140), (200, 150, 90))
    for x in range(16):
        for y in range(16):
            dx, dy = x - 7.5, y - 12.5
            r = math.hypot(dx, dy)
            ang = math.atan2(dy, dx)
            if 1.5 < r <= 10 and -math.pi * 0.85 < ang < -math.pi * 0.15:
                c = a if int((ang + math.pi) * 9) % 2 else b
                if cooked and r < 6: c = (240, 220, 190)     # 구운 관자
                T.px(x, y, c, 4)
            if 11 <= y <= 13 and 5 <= x <= 10:
                T.px(x, y, b, 3)                           # 경첩 귀
    outline(T)
    return T.img


def disc_icon(base, edge, grill=False, oval=False):
    T = icon()
    for x in range(16):
        for y in range(16):
            dx, dy = (x - 7.5) / (6.5 if oval else 5.0), (y - 8.5) / (4.5 if oval else 5.0)
            d = dx * dx + dy * dy
            if d <= 1:
                c = edge if d > 0.7 else base
                if grill and (x + y) % 4 == 0 and d < 0.8: c = mix(c, (60, 36, 20), 0.6)
                T.px(x, y, c, 5)
    outline(T)
    return T.img


def steak_icon(cooked):
    T = icon()
    meat = (200, 50, 60) if not cooked else (150, 120, 100)
    fat = (240, 200, 200) if not cooked else (200, 180, 160)
    for x in range(16):
        for y in range(16):
            dx, dy = (x - 7.5) / 6.5, (y - 8.5) / 4.6
            if dx * dx + dy * dy <= 1 and not (x > 11 and y < 6):
                c = fat if abs(((x - 7.5) - (y - 8.5) * 1.6) % 4.5) < 0.9 else meat
                if cooked and (x - y) % 5 == 0: c = mix(c, (70, 40, 20), 0.5)
                T.px(x, y, c, 5)
    outline(T)
    return T.img


def bucket_icon(inner):
    T = icon()
    IRON, IRON_D, WATER = (190, 190, 196), (120, 120, 128), (60, 110, 220)
    for y in range(4, 15):
        half = 5.5 - (y - 4) * 0.22
        for x in range(16):
            if abs(x - 7.5) <= half:
                edge = abs(x - 7.5) > half - 1.2 or y == 14
                T.px(x, y, IRON_D if edge else IRON, 3)
    for x in range(3, 13):
        T.px(x, 4, WATER, 6); T.px(x, 5, mix(WATER, IRON, 0.3), 6)
    inner(T)
    for x in range(2, 14):
        T.px(x, 3, IRON_D, 0)
    outline(T)
    return T.img


def egg(name, base, dark, spot):
    T = Tex(16, 16, len(name) * 7)
    for x in range(16):
        for y in range(16):
            dx = (x - 7.5) / 5.6; dy = (y - 8.5) / (7.2 if y < 8.5 else 6.3); d = dx * dx + dy * dy
            if d <= 1: T.px(x, y, dark if d > 0.72 else (spot if T.rnd.random() < 0.25 else base), 6)
    return T.img


def save_item(name, img):
    img.save(os.path.join(A, "textures", "item", f"{name}.png"))
    wjson(os.path.join(A, "items", f"{name}.json"), {"model": {"type": "minecraft:model", "model": f"{NS}:item/{name}"}})
    wjson(os.path.join(A, "models", "item", f"{name}.json"), {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/{name}"}})


# ------------------------------------------------------------------ 블록 텍스처·모델
def block_textures():
    T = Tex(16, 16, 5)
    for x in range(16):
        for y in range(16):
            c = (40, 34, 36) if x % 3 else (24, 20, 22)          # 키조개: 세로 골이 진 검은 껍데기
            if y < 2: c = mix(c, (90, 80, 70), 0.5)
            if x in (0, 15): c = (70, 60, 56)
            T.px(x, y, c, 5)
    T.img.save(os.path.join(A, "textures", "block", "pen_shell.png"))
    T = Tex(16, 16, 6)
    for x in range(16):
        for y in range(16):
            n = T.rnd.random()
            c = (96, 112, 70) if n < 0.4 else (120, 100, 70) if n < 0.7 else (70, 90, 60)   # 전복: 얼룩덜룩한 겉
            if y == 5 and x % 3 == 0: c = (30, 30, 30)                                         # 숨구멍 줄
            if x in (0, 15) or y in (0, 15): c = mix(c, (220, 210, 220), 0.5)                  # 진주층 가장자리
            T.px(x, y, c, 5)
    T.img.save(os.path.join(A, "textures", "block", "abalone.png"))

    def el(f, t, tex):
        return {"from": f, "to": t, "faces": {d: {"texture": tex} for d in ("north", "south", "east", "west", "up", "down")}}

    wjson(os.path.join(A, "models", "block", "pen_shell.json"), {
        "parent": "minecraft:block/block", "ambientocclusion": False,
        "textures": {"shell": f"{NS}:block/pen_shell", "particle": f"{NS}:block/pen_shell"},
        "elements": [el([5, 0, 7], [11, 6, 9], "#shell"), el([6, 6, 7.25], [10, 9, 8.75], "#shell"), el([7, 9, 7.5], [9, 11, 8.5], "#shell")]})
    wjson(os.path.join(A, "models", "block", "abalone.json"), {
        "parent": "minecraft:block/block", "ambientocclusion": False,
        "textures": {"shell": f"{NS}:block/abalone", "particle": f"{NS}:block/abalone"},
        "elements": [el([3, 0, 4], [13, 2, 12], "#shell"), el([4, 2, 5], [12, 3, 11], "#shell"), el([7, 3, 6], [11, 4, 10], "#shell")]})
    for b in ("pen_shell", "abalone"):
        wjson(os.path.join(A, "blockstates", f"{b}.json"), {"variants": {
            f"facing={f}": {"model": f"{NS}:block/{b}", **({"y": r} if r else {})}
            for f, r in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
        wjson(os.path.join(A, "items", f"{b}.json"), {"model": {"type": "minecraft:model", "model": f"{NS}:block/{b}"}})


# ------------------------------------------------------------------ 데이터
FOODS = [  # raw, cooked, 한글 날, 한글 익힘, 영어 날, 영어 익힘
    ("mackerel", "cooked_mackerel", "고등어", "고등어구이", "Mackerel", "Grilled Mackerel"),
    ("spanish_mackerel", "cooked_spanish_mackerel", "삼치", "삼치구이", "Spanish Mackerel", "Grilled Spanish Mackerel"),
    ("tuna", "cooked_tuna", "참치 살", "참치 스테이크", "Tuna Fillet", "Tuna Steak"),
    ("prawn", "cooked_prawn", "대하", "대하 소금구이", "Prawn", "Salt-Grilled Prawn"),
    ("scallop", "grilled_scallop", "가리비", "가리비구이", "Scallop", "Grilled Scallop"),
    ("pen_shell_meat", "grilled_pen_shell_meat", "키조개 관자", "키조개 관자구이", "Pen Shell Adductor", "Grilled Pen Shell Adductor"),
    ("abalone_meat", "grilled_abalone", "전복 살", "전복구이", "Abalone Meat", "Grilled Abalone"),
]
MOBS = {  # id: (한글, 영어)
    "mackerel": ("고등어", "Mackerel"), "spanish_mackerel": ("삼치", "Spanish Mackerel"), "tuna": ("참치", "Tuna"),
    "prawn": ("대하", "Prawn"), "scallop": ("가리비", "Scallop"),
}


def recipes():
    for raw, cooked, *_ in FOODS:
        for kind, t, xp in (("smelting", 200, 0.35), ("smoking", 100, 0.35), ("campfire_cooking", 600, 0.35)):
            suffix = "" if kind == "smelting" else f"_from_{kind}"
            wjson(os.path.join(D, "recipe", f"{cooked}{suffix}.json"), {
                "type": f"minecraft:{kind}", "category": "food", "cookingtime": t, "experience": xp,
                "ingredient": f"{NS}:{raw}", "result": {"id": f"{NS}:{cooked}"}})


def smelt_if_burning():
    return {"function": "minecraft:furnace_smelt", "conditions": [
        {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"flags": {"is_on_fire": True}}}]}


def loot():
    def ent(name, item, lo, hi, bone=0.05):
        pools = [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:{item}", "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}} if lo != hi else
            {"function": "minecraft:set_count", "count": lo}, smelt_if_burning()]}]}]
        if bone:
            pools.append({"rolls": 1, "conditions": [{"condition": "minecraft:random_chance", "chance": bone}],
                          "entries": [{"type": "minecraft:item", "name": "minecraft:bone_meal"}]})
        wjson(os.path.join(D, "loot_table", "entities", f"{name}.json"),
              {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{name}"})
    ent("mackerel", "mackerel", 1, 1)
    ent("spanish_mackerel", "spanish_mackerel", 1, 1)
    ent("tuna", "tuna", 2, 4, 0.1)
    ent("prawn", "prawn", 1, 1, 0)
    ent("scallop", "scallop", 1, 1, 0)
    silk = {"condition": "minecraft:match_tool", "predicate": {"predicates": {"minecraft:enchantments": [
        {"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}
    for b, meat in (("pen_shell", "pen_shell_meat"), ("abalone", "abalone_meat")):
        wjson(os.path.join(D, "loot_table", "blocks", f"{b}.json"), {"type": "minecraft:block", "pools": [{
            "rolls": 1, "entries": [{"type": "minecraft:alternatives", "children": [
                {"type": "minecraft:item", "name": f"{NS}:{b}", "conditions": [silk]},
                {"type": "minecraft:item", "name": f"{NS}:{meat}", "functions": [
                    {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:binomial_with_bonus_count",
                     "parameters": {"extra": 0, "probability": 0.5}}]}]}]}],
            "random_sequence": f"{NS}:blocks/{b}"})
    # 바다에서 낚시하면 가끔 새 물고기가 함께 걸린다
    wjson(os.path.join(D, "loot_table", "gameplay", "sea_fishing.json"), {"type": "minecraft:fishing", "pools": [{
        "rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:{n}", "weight": w} for n, w in
                                (("mackerel", 35), ("spanish_mackerel", 22), ("prawn", 18), ("scallop", 12), ("tuna", 6))]}],
        "random_sequence": f"{NS}:gameplay/sea_fishing"})
    wjson(os.path.join(D, "loot_modifiers", "sea_fishing.json"), {
        "type": "neoforge:add_table",
        "conditions": [{"condition": "neoforge:loot_table_id", "loot_table_id": "minecraft:gameplay/fishing/fish"},
                       {"condition": "minecraft:location_check", "predicate": {"biomes": "#minecraft:is_ocean"}},
                       {"condition": "minecraft:random_chance", "chance": 0.3}],
        "table": f"{NS}:gameplay/sea_fishing"})
    gp = os.path.join(ROOT, "data", "neoforge", "loot_modifiers", "global_loot_modifiers.json")
    g = json.load(open(gp)) if os.path.exists(gp) else {"replace": False, "entries": []}
    if f"{NS}:sea_fishing" not in g["entries"]:
        g["entries"].append(f"{NS}:sea_fishing")
    wjson(gp, g)


OCEANS = ["ocean", "deep_ocean", "lukewarm_ocean", "deep_lukewarm_ocean", "cold_ocean", "deep_cold_ocean", "warm_ocean"]
SPAWNS = {  # mob: (biomes, weight, min, max)
    "mackerel": (["ocean", "deep_ocean", "lukewarm_ocean", "deep_lukewarm_ocean", "cold_ocean", "deep_cold_ocean"], 12, 4, 7),
    "spanish_mackerel": (["ocean", "lukewarm_ocean", "deep_lukewarm_ocean", "warm_ocean"], 8, 3, 5),
    "tuna": (["deep_ocean", "deep_lukewarm_ocean", "deep_cold_ocean", "warm_ocean"], 2, 1, 3),
    "prawn": (["ocean", "lukewarm_ocean", "warm_ocean", "mangrove_swamp", "beach"], 8, 3, 6),
    "scallop": (["ocean", "cold_ocean", "deep_cold_ocean", "lukewarm_ocean"], 5, 1, 3),
}
FEATURES = {  # block: (biomes, rarity 1/n, count)
    "pen_shell": (["ocean", "lukewarm_ocean", "deep_lukewarm_ocean", "warm_ocean"], 3, 4),
    "abalone": (["ocean", "cold_ocean", "deep_cold_ocean", "lukewarm_ocean", "deep_ocean"], 3, 3),
}


def worldgen():
    for mob, (biomes, w, lo, hi) in SPAWNS.items():
        wjson(os.path.join(D, "neoforge", "biome_modifier", f"add_{mob}_spawns.json"), {
            "type": "neoforge:add_spawns", "biomes": [f"minecraft:{b}" for b in biomes],
            "spawners": {"type": f"{NS}:{mob}", "weight": w, "minCount": lo, "maxCount": hi}})
    for b, (biomes, rarity, count) in FEATURES.items():
        states = [{"weight": 1, "data": {"Name": f"{NS}:{b}", "Properties": {"facing": f, "waterlogged": "true"}}}
                  for f in ("north", "east", "south", "west")]
        wjson(os.path.join(D, "worldgen", "configured_feature", f"{b}.json"), {
            "type": "minecraft:random_patch", "config": {"tries": 8, "xz_spread": 4, "y_spread": 1, "feature": {
                "feature": {"type": "minecraft:simple_block", "config": {"to_place": {"type": "minecraft:weighted_state_provider", "entries": states}}},
                "placement": [{"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:all_of", "predicates": [
                    {"type": "minecraft:matching_blocks", "blocks": "minecraft:water"},
                    {"type": "minecraft:would_survive", "state": {"Name": f"{NS}:{b}", "Properties": {"facing": "north", "waterlogged": "true"}}}]}}]}}})
        wjson(os.path.join(D, "worldgen", "placed_feature", f"{b}.json"), {"feature": f"{NS}:{b}", "placement": [
            {"type": "minecraft:rarity_filter", "chance": rarity}, {"type": "minecraft:count", "count": count},
            {"type": "minecraft:in_square"}, {"type": "minecraft:heightmap", "heightmap": "OCEAN_FLOOR_WG"}, {"type": "minecraft:biome"}]})
        wjson(os.path.join(D, "neoforge", "biome_modifier", f"add_{b}.json"), {
            "type": "neoforge:add_features", "biomes": [f"minecraft:{x}" for x in biomes],
            "features": f"{NS}:{b}", "step": "vegetal_decoration"})
    # 공용 태그 (다른 모드 요리 호환)
    tags = os.path.join(ROOT, "data", "c", "tags", "item", "foods")
    wjson(os.path.join(tags, "raw_fish.json"), {"replace": False, "values": [f"{NS}:mackerel", f"{NS}:spanish_mackerel", f"{NS}:tuna"]})
    wjson(os.path.join(tags, "cooked_fish.json"), {"replace": False, "values": [f"{NS}:cooked_mackerel", f"{NS}:cooked_spanish_mackerel", f"{NS}:cooked_tuna"]})


def lang():
    ko, en = {}, {}
    for mob, (k, e) in MOBS.items():
        ko[f"entity.{NS}.{mob}"] = k; en[f"entity.{NS}.{mob}"] = e
        ko[f"item.{NS}.{mob}_spawn_egg"] = f"{k} 생성 알"; en[f"item.{NS}.{mob}_spawn_egg"] = f"{e} Spawn Egg"
    for raw, cooked, kr, kc, er, ec in FOODS:
        ko[f"item.{NS}.{raw}"] = kr; en[f"item.{NS}.{raw}"] = er
        ko[f"item.{NS}.{cooked}"] = kc; en[f"item.{NS}.{cooked}"] = ec
    for b, k, e in (("mackerel_bucket", "고등어 양동이", "Bucket of Mackerel"), ("spanish_mackerel_bucket", "삼치 양동이", "Bucket of Spanish Mackerel"),
                    ("prawn_bucket", "대하 양동이", "Bucket of Prawn"), ("scallop_bucket", "가리비 양동이", "Bucket of Scallop")):
        ko[f"item.{NS}.{b}"] = k; en[f"item.{NS}.{b}"] = e
    for b, k, e in (("pen_shell", "키조개", "Pen Shell"), ("abalone", "전복", "Abalone")):
        ko[f"block.{NS}.{b}"] = k; en[f"block.{NS}.{b}"] = e
    for code, d in (("ko_kr", ko), ("en_us", en)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update(d)
        wjson(p, cur)


def items():
    save_item("mackerel", fish_icon((38, 104, 116), (200, 214, 222), mark=lambda x, y: (16, 46, 58) if (x * 2 + y) % 5 == 0 else None))
    save_item("cooked_mackerel", fish_icon((38, 104, 116), (200, 214, 222), cooked=True))
    save_item("spanish_mackerel", fish_icon((58, 86, 128), (214, 222, 232), mark=lambda x, y: (30, 44, 74) if (x + y * 2) % 4 == 0 else None, length=1.15))
    save_item("cooked_spanish_mackerel", fish_icon((58, 86, 128), (214, 222, 232), cooked=True, length=1.15))
    save_item("tuna", steak_icon(False)); save_item("cooked_tuna", steak_icon(True))
    save_item("prawn", prawn_icon(False)); save_item("cooked_prawn", prawn_icon(True))
    save_item("scallop", scallop_icon(False)); save_item("grilled_scallop", scallop_icon(True))
    save_item("pen_shell_meat", disc_icon((236, 226, 210), (214, 200, 180)))
    save_item("grilled_pen_shell_meat", disc_icon((222, 180, 120), (180, 120, 60), grill=True))
    save_item("abalone_meat", disc_icon((206, 196, 150), (150, 140, 96), oval=True))
    save_item("grilled_abalone", disc_icon((190, 140, 80), (140, 90, 40), grill=True, oval=True))

    def fish_in(c1, c2):
        def f(T):
            for i in range(6):
                T.px(5 + i, 9 - (i % 2), c1 if i < 4 else c2, 3); T.px(5 + i, 10, c2, 3)
            T.px(10, 9, (20, 20, 20), 0)
        return f

    def prawn_in(T):
        for i in range(6):
            T.px(5 + i, 9 + (1 if i in (0, 5) else 0), (204, 150, 130), 3)
        T.px(11, 7, (150, 70, 60), 0); T.px(12, 6, (150, 70, 60), 0)

    def scallop_in(T):
        for x in range(5, 11):
            for y in range(8, 11):
                if abs(x - 7.5) <= (y - 7):
                    T.px(x, y, (196, 104, 84) if x % 2 else (150, 66, 60), 3)

    save_item("mackerel_bucket", bucket_icon(fish_in((38, 104, 116), (200, 214, 222))))
    save_item("spanish_mackerel_bucket", bucket_icon(fish_in((58, 86, 128), (214, 222, 232))))
    save_item("prawn_bucket", bucket_icon(prawn_in))
    save_item("scallop_bucket", bucket_icon(scallop_in))
    for name, base, dark, spot in (("mackerel", (38, 104, 116), (16, 46, 58), (200, 214, 222)),
                                   ("spanish_mackerel", (58, 86, 128), (30, 44, 74), (214, 222, 232)),
                                   ("tuna", (26, 36, 78), (14, 20, 50), (232, 196, 60)),
                                   ("prawn", (204, 176, 160), (150, 120, 112), (196, 90, 70)),
                                   ("scallop", (196, 104, 84), (150, 66, 60), (232, 214, 186))):
        save_item(f"{name}_spawn_egg", egg(name, base, dark, spot))


if __name__ == "__main__":
    # 바다 먹거리는 2026-11-30 모드에서 뺐다 (현존 동물 제외). 이 파일은 다른 생성기가 쓰는 공용 도우미로만 남긴다.
    raise SystemExit("바다 먹거리는 삭제됨: 생성하지 않음")
    for n in SPECS: fish_texture(n)
    prawn_texture(); scallop_texture(); block_textures(); items()
    recipes(); loot(); worldgen(); lang()
    print("ok")
