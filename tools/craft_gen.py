# 드랍 재료 장비 2묶음 (2026-12-16 사용자 지정): 그림 · 모델 · 조합법 · 태그 · 루트 · 번역.
#   검붉은 흰 털옷 · 매머드 뼈 갑옷 (몸 장신구) · 천상천하 유아독존 (머리) · 트롤의 엄니검 · 비늘 방패 · 거대 독 비늘 방패
#   아난시의 이야기 나무 (모종·실 줄기·매듭·구름잎·열매) · 이야기 열매 · 냉기 저항 · 방어 강도 감소
#   배 부품(뱃머리·선실·배후미) · 돛단배/범선/거북선 이름·그림 · 매머드 가죽 · 닌겐의 얼음 살점 · 삽살개 갑옷 겹
# 실행: python3 tools/craft_gen.py (저장소 루트에서). 몸·옷에는 줄무늬·점·체크 무늬를 쓰지 않는다 (덩어리 + 음영).
import json, math, os, random, sys
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
A = os.path.join(ROOT, "src/main/resources/assets/animalfolklore")
D = os.path.join(ROOT, "src/main/resources/data")
NS = "animalfolklore"


def wjson(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")


def tone(c, d):
    return tuple(max(0, min(255, int(v + d))) for v in c[:3])


def mix(a, b, t):
    t = max(0.0, min(1.0, t))
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


class Img:
    def __init__(self, w=16, h=16, seed=1):
        self.img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        self.w, self.h = w, h
        self.r = random.Random(seed)

    def px(self, x, y, c, j=0):
        if 0 <= x < self.w and 0 <= y < self.h:
            c = tone(c, self.r.randint(-j, j)) if j else tuple(c[:3])
            self.img.putpixel((x, y), c + (255,))

    def get(self, x, y):
        if 0 <= x < self.w and 0 <= y < self.h:
            return self.img.getpixel((x, y))
        return (0, 0, 0, 0)

    def outline(self, col):
        src = self.img.copy()
        for x in range(self.w):
            for y in range(self.h):
                if src.getpixel((x, y))[3]:
                    continue
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < self.w and 0 <= ny < self.h and src.getpixel((nx, ny))[3]:
                        self.img.putpixel((x, y), tuple(col) + (255,))
                        break

    def save(self, *parts):
        p = os.path.join(A, "textures", *parts)
        os.makedirs(os.path.dirname(p), exist_ok=True)
        self.img.save(p)


def blobs(seed, n, w, h, rmin, rmax):
    r = random.Random(seed)
    return [(r.uniform(0, w), r.uniform(0, h), r.uniform(rmin, rmax)) for _ in range(n)]


def in_blob(bl, x, y):
    return any((x - cx) ** 2 + (y - cy) ** 2 <= rr * rr for cx, cy, rr in bl)


def item_model(name, parent="minecraft:item/generated", tex=None):
    wjson(os.path.join(A, "items", f"{name}.json"), {"model": {"type": "minecraft:model", "model": f"{NS}:item/{name}"}})
    m = {"parent": parent, "textures": {"layer0": f"{NS}:item/{tex or name}"}}
    wjson(os.path.join(A, "models", "item", f"{name}.json"), m)


# ------------------------------------------------------------------ 상의 아이콘 (가슴 갑옷 모양)
TUNIC = {2: [(3, 5), (10, 12)], 3: [(1, 14)], 4: [(0, 15)], 5: [(0, 15)], 6: [(0, 15)], 7: [(0, 3), (4, 11), (12, 15)],
         8: [(3, 12)], 9: [(3, 12)], 10: [(3, 12)], 11: [(3, 12)], 12: [(3, 12)], 13: [(3, 12)], 14: [(3, 12)]}


def tunic_cells():
    for y, spans in TUNIC.items():
        for a, b in spans:
            for x in range(a, b + 1):
                yield x, y


def fur_coat_icon():
    T = Img(16, 16, 7101)
    BLACK, CRIMSON, WHITE = (46, 38, 44), (138, 30, 46), (240, 234, 228)
    red = blobs(79, 14, 16, 16, 1.8, 2.9)
    for x, y in tunic_cells():
        c = CRIMSON if in_blob(red, x, y) else BLACK
        c = tone(c, 10 if y < 7 else -6 if y > 11 else 0)
        T.px(x, y, c, 6)
    # 흰 털 깃: 어깨까지 덮는 풍성한 깃, 아래 가장자리는 들쭉날쭉한 털끝
    edge = [5, 6, 6, 7, 7, 8, 7, 6, 6, 7, 8, 7, 7, 6, 6, 5]
    for x in range(1, 15):
        for y in range(1, 9):
            if y <= edge[x] and not (6 <= x <= 9 and y <= 3) and (x - 7.5) ** 2 / 49 + (y - 1) ** 2 / 64 <= 1.0 + (0.3 if y < 3 else 0):
                T.px(x, y, tone(WHITE, -22 if y >= edge[x] - 1 else (-8 if x in (1, 14) else 0)), 7)
    for x in range(6, 10):
        T.px(x, 2, (30, 24, 28)); T.px(x, 1, (30, 24, 28)) if 7 <= x <= 8 else None
    T.px(7, 9, (92, 64, 44)); T.px(8, 9, (150, 150, 156))   # 가죽 여밈
    T.outline((22, 16, 20))
    T.save("item", "crimson_white_fur_coat.png")
    item_model("crimson_white_fur_coat")


def mammoth_armor_icon():
    T = Img(16, 16, 7102)
    LEATHER, FUR, BONE, STRAP = (132, 74, 44), (82, 46, 34), (232, 214, 176), (96, 54, 30)
    for x, y in tunic_cells():
        T.px(x, y, tone(LEATHER, -12 if y > 11 else 0), 7)
    for x in range(4, 12):
        T.px(x, 2, FUR, 6); T.px(x, 3, FUR, 6)
    for x in range(6, 10):
        T.px(x, 2, (40, 24, 18))
    for x in (0, 1, 14, 15):        # 소매 끝 털
        T.px(x, 7, FUR, 5)
    for x, y in [(1, 3), (2, 3), (3, 3), (12, 3), (13, 3), (14, 3), (0, 4), (1, 4), (2, 4), (13, 4), (14, 4), (15, 4)]:
        T.px(x, y, BONE, 6)         # 어깨 뼈판
    for y in (6, 9):                # 가슴 갈비뼈 두 줄 (가운데로 휘어 내려간다)
        for x in range(3, 13):
            T.px(x, y + (1 if 6 <= x <= 9 else 0), BONE, 7)
    for y in range(4, 13):          # 등뼈 기둥
        T.px(7, y, tone(BONE, -10), 5); T.px(8, y, BONE, 5)
    for x, y in [(6, 7), (9, 7), (6, 10), (9, 10)]:
        T.px(x, y, STRAP)
    T.outline((40, 22, 14))
    T.save("item", "mammoth_bone_armor.png")
    item_model("mammoth_bone_armor")


def halo_icon():
    T = Img(16, 16, 7103)
    for x in range(16):
        for y in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d <= 6.2:
                T.px(x, y, mix((255, 252, 236), (255, 200, 84), (d / 6.2) ** 1.6))
            elif d <= 7.4:
                T.px(x, y, (246, 176, 52))
    for x, y in [(1, 1), (14, 2), (0, 13), (15, 12), (13, 15)]:
        T.px(x, y, (236, 240, 250))
    T.save("item", "cheonsang_halo.png")
    item_model("cheonsang_halo")


def halo_texture():
    """광배의 빛 (HaloEffect): 256×256 에 128칸 넷 — 후광 · 빛살 · 고리 · 빛가루. 가장자리가 모두 부드럽게 사라진다."""
    import numpy as np
    from PIL import Image
    n = 128
    y, x = np.mgrid[0:n, 0:n]
    x = (x - (n - 1) / 2) / (n / 2); y = (y - (n - 1) / 2) / (n / 2)
    r = np.hypot(x, y); th = np.arctan2(y, x)
    edge = np.clip((0.97 - r) / 0.25, 0, 1)                                   # 칸 끝에서는 반드시 0
    glow = (0.62 * np.exp(-(r / 0.30) ** 2) + 0.42 * np.exp(-(r / 0.55) ** 2)) * edge
    rays = np.zeros_like(r)
    for i in range(24):
        long = i % 2 == 0
        d = np.angle(np.exp(1j * (th - i * math.pi / 12)))
        reach = (0.95, 0.80)[(i // 2) % 2] if long else 0.62
        width = (0.050 if long else 0.034) * np.clip(1.15 - r / reach, 0.05, 1)   # 끝으로 갈수록 가늘게
        body = np.exp(-((d * r) / width) ** 2) * (np.abs(d) < 0.6)
        rays = np.maximum(rays, body * np.clip((r - 0.24) / 0.16, 0, 1) * np.clip((reach - r) / (reach * 0.6), 0, 1) * (0.95 if long else 0.7))
    ring = (0.95 * np.exp(-((r - 0.52) / 0.016) ** 2) + 0.32 * np.exp(-((r - 0.52) / 0.06) ** 2)) * (0.72 + 0.28 * np.cos(3 * th))
    ring += 0.5 * np.exp(-((r - 0.62) / 0.009) ** 2) * np.clip(np.cos(12 * th) * 2, 0, 1)      # 바깥의 끊어진 가는 고리
    for i in range(8):                                                        # 고리 위 여덟 빛구슬
        a = i * math.pi / 4
        ring = np.maximum(ring, np.exp(-((x - 0.52 * math.cos(a)) ** 2 + (y - 0.52 * math.sin(a)) ** 2) / 0.032 ** 2))
    spark = (np.exp(-(r / 0.13) ** 2) + 0.35 * np.exp(-(r / 0.36) ** 2)) * edge
    cross = np.exp(-np.abs(x) / 0.035) * np.exp(-np.abs(y) / 0.26) + np.exp(-np.abs(y) / 0.035) * np.exp(-np.abs(x) / 0.26)
    spark = np.maximum(spark, cross * edge)
    out = np.zeros((2 * n, 2 * n, 4), np.uint8)
    white, gold, amber = np.array((255, 252, 232.)), np.array((255, 214, 104.)), np.array((255, 164, 48.))
    for k, img in enumerate((glow, rays, ring, spark)):
        img = np.clip(img, 0, 1)[..., None]
        if k == 0:                                                            # 가운데는 희고 밖으로 갈수록 금빛, 주황
            t = np.clip(r / 0.75, 0, 1)[..., None]
            rgb = np.where(t < 0.5, white + (gold - white) * t * 2, gold + (amber - gold) * (t * 2 - 1))
        elif k == 3:
            rgb = np.full(img.shape[:2] + (3,), 255.0)                        # 금·은은 그릴 때 물들인다
        else:
            rgb = gold + (white - gold) * img ** 1.5
        oy, ox = (k // 2) * n, (k % 2) * n
        out[oy:oy + n, ox:ox + n, :3] = rgb
        out[oy:oy + n, ox:ox + n, 3] = (img[..., 0] * 255).astype(np.uint8)
    Image.fromarray(out).save(os.path.join(A, "textures", "entity", "worn", "cheonsang_halo.png"))


def troll_sword_icon():
    T = Img(16, 16, 7105)
    IVORY, IVORY_D, IRON, GRIP = (236, 224, 196), (196, 180, 146), (168, 172, 180), (98, 66, 40)
    # 휘어진 엄니 칼날: 왼쪽 아래 자루 → 오른쪽 위 끝
    for i in range(10):
        x, y = 5 + i, 10 - i
        bend = 1 if 3 <= i <= 7 else 0
        T.px(x, y - bend, IVORY, 4)
        T.px(x - 1, y - bend, IVORY_D if i < 9 else IVORY, 4)
        if i < 7:
            T.px(x, y - bend + 1, IVORY_D, 3)
    for x, y in [(2, 9), (3, 10), (4, 11), (5, 12), (6, 13)]:
        T.px(x, y, IRON, 4)          # 코등이
    for i in range(4):
        T.px(1 + i, 14 - i, GRIP, 5)
    T.px(0, 15, IRON)
    T.outline((40, 34, 30))
    T.save("item", "troll_tusk_sword.png")
    wjson(os.path.join(A, "items", "troll_tusk_sword.json"), {"model": {"type": "minecraft:model", "model": f"{NS}:item/troll_tusk_sword"}})
    wjson(os.path.join(A, "models", "item", "troll_tusk_sword.json"), {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{NS}:item/troll_tusk_sword"}})


# ------------------------------------------------------------------ 방패 (바닐라 방패와 같은 크기·자세, 원소 모델)
SHIELD_DISPLAY = {
    "thirdperson_righthand": {"rotation": [0, 90, 0], "translation": [10, 6, -4], "scale": [1, 1, 1]},
    "thirdperson_lefthand": {"rotation": [0, 90, 0], "translation": [10, 6, 12], "scale": [1, 1, 1]},
    "firstperson_righthand": {"rotation": [0, 180, 5], "translation": [-10, 2, -10], "scale": [1.25, 1.25, 1.25]},
    "firstperson_lefthand": {"rotation": [0, 180, 5], "translation": [10, 0, -10], "scale": [1.25, 1.25, 1.25]},
    "gui": {"rotation": [15, -25, -5], "translation": [2, 3, 0], "scale": [0.65, 0.65, 0.65]},
    "fixed": {"rotation": [0, 180, 0], "translation": [-4.5, 4.5, -5], "scale": [0.55, 0.55, 0.55]},
    "ground": {"rotation": [0, 0, 0], "translation": [2, 4, 2], "scale": [0.25, 0.25, 0.25]}}
SHIELD_BLOCKING = {
    "thirdperson_righthand": {"rotation": [45, 135, 0], "translation": [3.51, 11, -2], "scale": [1, 1, 1]},
    "thirdperson_lefthand": {"rotation": [45, 135, 0], "translation": [13.51, 3, 5], "scale": [1, 1, 1]},
    "firstperson_righthand": {"rotation": [0, 180, -5], "translation": [-15, 5, -11], "scale": [1.25, 1.25, 1.25]},
    "firstperson_lefthand": {"rotation": [0, 180, -5], "translation": [5, 5, -11], "scale": [1.25, 1.25, 1.25]},
    "gui": {"rotation": [15, -25, -5], "translation": [2, 3, 0], "scale": [0.65, 0.65, 0.65]}}


def shield_texture(name, scale_a, scale_b, frame, spike=None, drip=None):
    """32×32: 앞면 12×22 (0,0) · 뒷면 (12,0) · 테두리 (24,0) 2×22 · 손잡이 (26,0)."""
    T = Img(32, 32, hash(name) & 0xFFFF)
    for x in range(12):
        for y in range(22):
            edge = x in (0, 11) or y in (0, 21)
            corner = (y >= 18 and (x < 21 - y or x > y - 10))      # 아래 모서리를 깎은 모양
            if corner:
                continue
            if edge or (y >= 17 and (x == 21 - y + 1 or x == y - 11)):
                T.px(x, y, frame, 6)
                continue
            # 비늘: 줄마다 반 칸 어긋난 반원 비늘 (덩어리 음영, 점·체크 아님)
            row = (y - 1) // 3
            off = 1.5 if row % 2 else 0
            lx = (x - 1 + off) % 3
            ly = (y - 1) % 3
            t = (x + y * 0.6) / 24
            base = mix(scale_a, scale_b, t)
            c = tone(base, 28 if ly == 0 and lx >= 1 else -26 if ly == 2 else 0)
            if drip and ly == 2 and x % 4 == 1:
                c = drip
            T.px(x, y, c, 4)
    if spike:
        for x, y in [(0, 0), (11, 0), (0, 7), (11, 7), (0, 14), (11, 14)]:
            T.px(x, y, spike)
    for x in range(12, 24):          # 뒷면: 어두운 나무판
        for y in range(22):
            T.px(x, y, (92, 70, 48) if (y // 4) % 2 else (100, 76, 52), 5)
    for x in range(24, 26):
        for y in range(22):
            T.px(x, y, frame, 5)
    for x in range(26, 32):
        for y in range(0, 6):
            T.px(x, y, (84, 58, 36), 5)
    T.save("item", f"{name}.png")


def shield_model(name):
    def u(px):
        return px / 2.0                     # 32px 텍스처 → UV 0..16
    front = [u(0), u(0), u(12), u(22)]
    back = [u(12), u(0), u(24), u(22)]
    rim = [u(24), u(0), u(26), u(22)]
    hand = [u(26), u(0), u(32), u(6)]
    tex = f"{NS}:item/{name}"
    elements = [
        {"from": [-6, -11, 1], "to": [6, 11, 2], "faces": {
            "south": {"uv": front, "texture": "#s"}, "north": {"uv": back, "texture": "#s"},
            "east": {"uv": rim, "texture": "#s"}, "west": {"uv": rim, "texture": "#s"},
            "up": {"uv": [u(24), u(0), u(26), u(1)], "texture": "#s"}, "down": {"uv": [u(24), u(0), u(26), u(1)], "texture": "#s"}}},
        {"from": [-1, -3, -5], "to": [1, 3, 1], "faces": {f: {"uv": hand, "texture": "#s"} for f in ("north", "south", "east", "west", "up", "down")}}]
    base = {"gui_light": "front", "textures": {"s": tex, "particle": tex}, "elements": elements}
    wjson(os.path.join(A, "models", "item", f"{name}.json"), dict(base, display=SHIELD_DISPLAY))
    wjson(os.path.join(A, "models", "item", f"{name}_blocking.json"), dict(base, display=SHIELD_BLOCKING))
    wjson(os.path.join(A, "items", f"{name}.json"), {"model": {"type": "minecraft:condition", "property": "minecraft:using_item",
                                                               "on_true": {"type": "minecraft:model", "model": f"{NS}:item/{name}_blocking"},
                                                               "on_false": {"type": "minecraft:model", "model": f"{NS}:item/{name}"}}})


# ------------------------------------------------------------------ 몸 장신구 착용 그림 (64×64, 갑옷 UV)
def faces(u, v, w, h, d):
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "west": (u, v + d, d, h),
            "north": (u + d, v + d, w, h), "east": (u + d + w, v + d, d, h), "south": (u + 2 * d + w, v + d, w, h)}


def paint(T, u, v, w, h, d, fn):
    for k, (x0, y0, fw, fh) in faces(u, v, w, h, d).items():
        for x in range(fw):
            for y in range(fh):
                c = fn(k, x, y, fw, fh)
                if c is not None:
                    T.px(x0 + x, y0 + y, c, 5)


def coat_worn():
    T = Img(64, 64, 7201)
    BLACK, CRIMSON, WHITE = (46, 38, 44), (130, 28, 42), (236, 230, 224)
    red = blobs(7202, 16, 64, 64, 1.8, 3.2)

    def fur(k, x, y, w, h, ox=0):
        c = CRIMSON if in_blob(red, x + ox * 7 + (len(k) * 5), y + ox * 3) else BLACK
        return tone(c, 10 if k == "top" else -18 if k == "bottom" else int(6 - 14 * y / max(1, h - 1)))

    paint(T, 16, 16, 8, 12, 4, lambda k, x, y, w, h: fur(k, x, y, w, h, 0))
    # 소매: 위 5줄만 (그 아래는 팔이 보인다)
    paint(T, 40, 16, 4, 12, 4, lambda k, x, y, w, h: (fur(k, x, y, w, h, 3) if k in ("top",) or y < 5 else None) if k != "bottom" else None)

    def collar(k, x, y, w, h):
        return tone(WHITE, 8 if k == "top" else -30 if k == "bottom" else -14 * y)
    paint(T, 0, 32, 11, 3, 7, collar)
    T.save("entity", "worn", "crimson_white_fur_coat.png")


def mammoth_worn():
    T = Img(64, 64, 7203)
    LEATHER, FUR, BONE, STRAP = (130, 74, 44), (80, 46, 32), (232, 214, 176), (92, 52, 30)

    def body(k, x, y, w, h):
        c = tone(LEATHER, int(6 - 16 * y / max(1, h - 1)))
        if k == "north":
            if y in (3, 7) or (y in (4, 8) and 2 <= x <= 5):
                c = BONE                                    # 갈비뼈 두 줄
            if x in (3, 4) and 1 <= y <= 10:
                c = tone(BONE, -8 if x == 3 else 0)         # 가운데 뼈
            if (x in (2, 5)) and y in (3, 7):
                c = STRAP
        if k == "south" and x in (3, 4):
            c = tone(BONE, -16)                             # 등뼈
        if k == "top":
            c = FUR
        return c
    paint(T, 16, 16, 8, 12, 4, body)

    def arm(k, x, y, w, h):
        if k == "bottom":
            return None
        if k == "top" or y < 2:
            return BONE                                     # 어깨 뼈판
        if y < 5:
            return tone(LEATHER, -4)
        if y == 5:
            return FUR                                      # 소매 끝 털
        return None
    paint(T, 40, 16, 4, 12, 4, arm)
    paint(T, 0, 32, 11, 3, 7, lambda k, x, y, w, h: tone(FUR, 10 if k == "top" else -10 * y))
    T.save("entity", "worn", "mammoth_bone_armor.png")


# ------------------------------------------------------------------ 삽살개 갑옷 겹 (128×128, SapsalModel UV)
def sapsal_barding(kind):
    T = Img(128, 128, 7300 + len(kind))
    if kind == "armor":
        CLOTH, FUR, TRIM, STRAP, GEM = (58, 70, 100), (96, 92, 98), (176, 180, 188), (86, 58, 38), (110, 210, 230)
    else:   # 바닐라 늑대 갑옷 (아르마딜로 인갑)
        CLOTH, FUR, TRIM, STRAP, GEM = (176, 128, 112), (150, 104, 92), (120, 84, 74), (110, 78, 66), None
    shag = blobs(7310, 30, 128, 128, 1.5, 2.6)
    plates = blobs(7320, 40, 64, 40, 1.6, 3.0)

    def body(k, x, y, w, h):
        if k == "bottom":
            return None
        if kind == "armor":
            if k in ("west", "east") and x in (5, 10):
                return STRAP
            if k == "top" and (x in (0, w - 1)):
                return TRIM
            return tone(CLOTH, 10 if k == "top" else -8)
        # 인갑: 크기가 제각각인 판 덩어리 (밝은 판 / 그늘진 판), 격자·체크 없이
        lit = in_blob(plates, x * 1.0 + len(k) * 7, y * 1.0 + len(k) * 3)
        return tone(CLOTH, 10 if lit else -10)
    paint(T, 0, 0, 8, 8, 16, body)

    def coat(k, x, y, w, h):
        if k == "bottom":
            return None
        if kind == "armor":
            ends = (k == "top" and (y < 5 or y > 11)) or (k in ("west", "east") and (x < 5 or x > 11))
            if ends:
                return tone(FUR, 8 if in_blob(shag, x * 2 + len(k), y * 2) else -6)
            if k == "top" and (x in (0, w - 1) or y in (5, 11)):
                return TRIM
            return tone(CLOTH, 12 if k == "top" else 0)
        return body(k, x, y, w, h)
    paint(T, 0, 24, 10, 4, 16, coat)

    def skirt(k, x, y, w, h):
        if k in ("top", "bottom"):
            return None
        if y == h - 1:
            return TRIM
        return tone(CLOTH, -10 - 4 * y) if kind == "armor" else body(k, x, y, w, h)
    paint(T, 0, 44, 10, 5, 14, skirt)

    def ruff(k, x, y, w, h):
        if k == "bottom":
            return None
        if kind == "armor":
            if k == "north" and y in (6, 7):
                return GEM if 4 <= x <= 6 and y == 6 else TRIM   # 은 목깃 + 보석
            return tone(FUR, 10 if in_blob(shag, x * 2 + 40, y * 2 + len(k) * 3) else -8)
        return body(k, x, y, w, h)
    paint(T, 0, 64, 11, 10, 5, ruff)
    T.save("entity", "barding", f"sapsal_{kind}.png")


# ------------------------------------------------------------------ 아난시의 이야기 나무
GOLD, IVORY, GOLD_D = (232, 180, 70), (246, 234, 206), (176, 124, 46)


def braid(x, y):
    """실 줄기: 금실·상아실 두 가닥이 꼬인 굵은 밧줄 (사선 꼬임)."""
    k = (x + y) % 8
    c = GOLD if k < 4 else IVORY
    if k in (0, 4):
        c = tone(c, -40)          # 꼬임 사이 그늘
    return c


def story_blocks():
    T = Img(16, 16, 7401)
    for x in range(16):
        for y in range(16):
            T.px(x, y, braid(x, y), 5)
    T.save("block", "anansi_silk_trunk.png")
    T = Img(16, 16, 7402)
    for x in range(16):
        for y in range(16):
            c = braid(x, y)
            if 5 <= y <= 10:
                c = tone(braid(y, x), 12)                    # 가운데 가로로 감은 매듭
            T.px(x, y, c, 5)
    T.save("block", "anansi_story_crown.png")
    T = Img(16, 16, 7403)
    puffs = blobs(7404, 9, 16, 16, 2.5, 4.5)
    for x in range(16):
        for y in range(16):
            n = sum(1 for cx, cy, rr in puffs if (x - cx) ** 2 + (y - cy) ** 2 <= rr * rr)
            c = mix((214, 226, 240), (252, 252, 255), min(1.0, n / 3))
            T.px(x, y, c, 3)
    T.save("block", "story_cloud_leaves.png")
    # 열매 블록 텍스처: 금빛 열매 껍질 (0..8) + 꼭지 실 (12..16)
    T = Img(16, 16, 7405)
    for x in range(16):
        for y in range(16):
            if x < 12:
                d = math.hypot(x - 4, y - 4)
                T.px(x, y, mix((255, 226, 120), (214, 140, 36), min(1, d / 9)), 4)
            else:
                T.px(x, y, braid(x, y), 3)
    T.save("block", "story_fruit_block.png")
    # 모종 (교차 모델): 꼬인 실 줄기 + 꼭대기 구름 한 송이
    T = Img(16, 16, 7406)
    for y in range(6, 16):
        x = 7 + (1 if (y // 2) % 2 else 0)
        T.px(x, y, GOLD, 4); T.px(x + 1, y, IVORY, 4)
    for x, y in [(5, 9), (4, 8), (10, 10), (11, 9)]:
        T.px(x, y, GOLD_D)
    for x in range(3, 13):
        for y in range(1, 7):
            if (x - 7.5) ** 2 / 25 + (y - 3.8) ** 2 / 7 <= 1:
                T.px(x, y, mix((226, 234, 246), (255, 255, 255), (6 - y) / 5), 3)
    T.save("block", "anansi_story_tree.png")

    b = os.path.join(A, "models", "block")
    post = lambda a, z: {"from": [a, 0, a], "to": [z, 16, z], "faces": {f: {"uv": [0, 0, z - a, 16] if f not in ("up", "down") else [a, a, z, z],
                                                                             "texture": "#t"} for f in ("north", "south", "east", "west", "up", "down")}}
    wjson(os.path.join(b, "anansi_silk_trunk.json"), {"parent": "minecraft:block/block", "textures": {"t": f"{NS}:block/anansi_silk_trunk", "particle": f"{NS}:block/anansi_silk_trunk"}, "elements": [post(4, 12)]})
    wjson(os.path.join(b, "anansi_story_crown.json"), {"parent": "minecraft:block/block", "textures": {"t": f"{NS}:block/anansi_story_crown", "particle": f"{NS}:block/anansi_story_crown"}, "elements": [post(3, 13)]})
    wjson(os.path.join(b, "story_cloud_leaves.json"), {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/story_cloud_leaves"}})
    wjson(os.path.join(b, "anansi_story_tree.json"), {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": f"{NS}:block/anansi_story_tree"}})

    def fruit(hang):
        y0 = 4 if hang else 0
        fr = {"from": [5, y0, 5], "to": [11, y0 + 6, 11], "faces": {f: {"uv": [1, 1, 7, 7], "texture": "#f"} for f in ("north", "south", "east", "west", "up", "down")}}
        st = {"from": [7.5, y0 + 6, 7.5], "to": [8.5, 16 if hang else y0 + 9, 8.5], "faces": {f: {"uv": [12, 0, 13, 6], "texture": "#f"} for f in ("north", "south", "east", "west", "up", "down")}}
        return {"parent": "minecraft:block/block", "textures": {"f": f"{NS}:block/story_fruit_block", "particle": f"{NS}:block/story_fruit_block"}, "elements": [fr, st]}
    wjson(os.path.join(b, "story_fruit_block.json"), fruit(False))
    wjson(os.path.join(b, "story_fruit_block_hanging.json"), fruit(True))

    bs = os.path.join(A, "blockstates")
    for n in ("anansi_silk_trunk", "anansi_story_crown", "story_cloud_leaves", "anansi_story_tree"):
        wjson(os.path.join(bs, f"{n}.json"), {"variants": {"": {"model": f"{NS}:block/{n}"}}})
    wjson(os.path.join(bs, "story_fruit_block.json"), {"variants": {"hanging=false": {"model": f"{NS}:block/story_fruit_block"},
                                                                    "hanging=true": {"model": f"{NS}:block/story_fruit_block_hanging"}}})
    wjson(os.path.join(A, "items", "story_cloud_leaves.json"), {"model": {"type": "minecraft:model", "model": f"{NS}:block/story_cloud_leaves"}})
    item_model("anansi_story_tree")

    # 아이템 아이콘: 모종 (실 줄기 + 구름)
    T = Img(16, 16, 7407)
    for y in range(5, 16):
        x = 7 + (1 if (y // 2) % 2 else 0)
        T.px(x, y, GOLD, 4); T.px(x + 1, y, IVORY, 4)
    for x in range(2, 14):
        for y in range(0, 7):
            if (x - 7.5) ** 2 / 30 + (y - 3.2) ** 2 / 9 <= 1:
                T.px(x, y, mix((214, 226, 242), (255, 255, 255), (6 - y) / 6), 3)
    T.px(4, 6, (255, 212, 96)); T.px(11, 6, (255, 212, 96))
    T.outline((70, 60, 50))
    T.save("item", "anansi_story_tree.png")
    # 이야기 열매
    T = Img(16, 16, 7408)
    for x in range(16):
        for y in range(16):
            d = math.hypot(x - 7.5, y - 9)
            if d <= 5.6:
                T.px(x, y, mix((255, 236, 140), (210, 132, 34), min(1, math.hypot(x - 6, y - 7.5) / 8)), 4)
    for i in range(5):                                       # 겉에 감긴 실 한 가닥
        T.px(4 + i * 2, 8 + (i % 2), IVORY)
    for y in range(1, 4):
        T.px(8, y, GOLD_D)
    T.px(9, 2, (110, 160, 80)); T.px(10, 2, (110, 160, 80)); T.px(10, 1, (130, 180, 96))
    T.outline((92, 58, 20))
    T.save("item", "story_fruit.png")
    item_model("story_fruit")


# ------------------------------------------------------------------ 배 부품 · 배
WOOD, WOOD_D, WOOD_L = (150, 106, 62), (104, 72, 40), (182, 136, 84)


def hull_row(T, y, x0, x1, c):
    for x in range(x0, x1 + 1):
        T.px(x, y, c, 5)


def ship_parts():
    # 뱃머리: 오른쪽으로 뾰족한 선수
    T = Img(16, 16, 7501)
    for y in range(6, 14):
        t = (y - 6) / 7
        hull_row(T, y, 1, int(14 - t * 6), WOOD if y % 3 else WOOD_D)
    hull_row(T, 5, 1, 9, WOOD_L)
    for i in range(4):
        T.px(13 + (i > 1), 5 - i, WOOD_D)                   # 뱃머리 기둥
    T.outline((50, 34, 20)); T.save("item", "ship_bow.png"); item_model("ship_bow")
    # 선실: 지붕 얹은 나무 방 + 통 둘
    T = Img(16, 16, 7502)
    for y in range(5, 14):
        hull_row(T, y, 2, 13, WOOD if y > 5 else WOOD_L)
    for x in range(1, 15):
        T.px(x, 4, (120, 80, 48)); T.px(x, 3, (120, 80, 48) if 2 <= x <= 13 else (0, 0, 0))
    for x in (5, 6, 9, 10):
        for y in (7, 8):
            T.px(x, y, (60, 76, 96))                         # 창
    for x, y in [(3, 11), (4, 11), (3, 12), (4, 12), (11, 11), (12, 11), (11, 12), (12, 12)]:
        T.px(x, y, (128, 88, 52))
    T.img.putpixel((1, 3), (0, 0, 0, 0)); T.img.putpixel((14, 3), (0, 0, 0, 0))
    T.outline((50, 34, 20)); T.save("item", "ship_cabin.png"); item_model("ship_cabin")
    # 배후미: 왼쪽이 높은 고물 + 키
    T = Img(16, 16, 7503)
    for y in range(4, 14):
        t = (y - 4) / 9
        hull_row(T, y, int(2 + t * 3), 14, WOOD if y % 3 else WOOD_D)
    hull_row(T, 3, 2, 8, WOOD_L)
    for y in range(9, 15):
        T.px(1 + (y > 12), y, (88, 60, 34))                  # 키
    T.px(4, 6, (250, 220, 120)); T.px(6, 6, (250, 220, 120))   # 고물 창 불빛
    T.outline((50, 34, 20)); T.save("item", "ship_stern.png"); item_model("ship_stern")


def ship_icons():
    SAIL, SAIL_D = (244, 242, 232), (206, 202, 190)
    # 돛단배
    T = Img(16, 16, 7511)
    for y in range(11, 15):
        hull_row(T, y, 2 + (y - 11), 13 - (y - 11) // 2, WOOD if y < 13 else WOOD_D)
    for y in range(1, 11):
        T.px(7, y, WOOD_D)
    for y in range(2, 10):
        for x in range(8, 8 + (y - 1)):
            if x <= 14:
                T.px(x, y, SAIL if x < 12 else SAIL_D, 3)
    T.outline((40, 32, 26)); T.save("item", "sailboat_capsule.png")
    # 범선: 돛대 셋, 겹돛, 붉은 깃발
    T = Img(16, 16, 7512)
    for y in range(11, 15):
        hull_row(T, y, 1 + (y - 11), 14 - (y - 11) // 2, (60, 44, 34) if y < 13 else (40, 30, 24))
    hull_row(T, 11, 1, 14, (150, 40, 36))
    for mx in (4, 8, 12):
        for y in range(1 if mx == 8 else 3, 11):
            T.px(mx, y, WOOD_D)
        top = 2 if mx == 8 else 4
        for y in range(top, 10):
            if y in (top + 2, top + 5):
                continue
            for x in range(mx - 1, mx + 2):
                T.px(x, y, SAIL if x != mx else SAIL_D, 3)
    T.px(9, 1, (190, 30, 36)); T.px(10, 1, (190, 30, 36)); T.px(9, 2, (160, 24, 30))
    T.outline((34, 28, 24)); T.save("item", "galleon_capsule.png")
    # 거북선: 쇠못 박힌 거북 등 지붕 + 용머리
    T = Img(16, 16, 7513)
    for y in range(10, 15):
        hull_row(T, y, 2 + (y - 10) // 2, 13 - (y - 10) // 2, WOOD if y < 13 else WOOD_D)
    for x in range(2, 14):
        for y in range(5, 10):
            if (x - 7.5) ** 2 / 36 + (y - 9.5) ** 2 / 20 <= 1:
                T.px(x, y, (52, 96, 74), 6)
    for x, y in [(5, 6), (8, 5), (11, 7), (4, 8), (10, 8)]:
        T.px(x, y, (190, 190, 196))
    for x, y in [(14, 8), (15, 7), (14, 7), (15, 8), (14, 9)]:
        T.px(x, y, (196, 150, 60))                          # 용머리
    T.outline((28, 30, 26)); T.save("item", "turtle_ship_capsule.png")


# ------------------------------------------------------------------ 바뀐 재료 그림
def mammoth_hide_icon():
    """펼친 털가죽: 몸통 + 네 다리 + 머리 자락, 가장자리에 긴 털."""
    T = Img(16, 16, 7521)
    HIDE, HIDE_D, FUR = (140, 88, 52), (112, 66, 38), (84, 54, 38)
    def inside(x, y):
        body = (x - 7.5) ** 2 / 20 + (y - 8) ** 2 / 26 <= 1
        legs = any(abs(x - lx) <= 1 and abs(y - ly) <= 1.5 for lx, ly in [(2, 4), (13, 4), (2, 12), (13, 12)])
        head = 6 <= x <= 9 and 0 <= y <= 2
        return body or legs or head
    for x in range(16):
        for y in range(16):
            if inside(x, y):
                rim = not all(inside(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                c = FUR if rim else (HIDE if (x - 6) ** 2 + (y - 7) ** 2 < 14 else HIDE_D)
                T.px(x, y, c, 6)
    T.outline((52, 30, 18)); T.save("item", "mammoth_wool.png")


def ningen_flesh_icon():
    T = Img(16, 16, 7522)
    MEAT, MEAT_D, FAT, ICE, ICE_D = (204, 72, 76), (150, 40, 50), (244, 196, 176), (206, 228, 246), (150, 184, 218)
    for x in range(16):
        for y in range(16):
            u, v = x - 7.5, y - 8
            a, b = (u * 0.8 + v * 0.6), (-u * 0.6 + v * 0.8)
            if a * a / 46 + b * b / 13 <= 1:
                frost = a > 1.5 + 0.8 * math.sin(b)
                c = (ICE if b < 1 else ICE_D) if frost else (MEAT if b < 1 else MEAT_D)
                if not frost and a < -4.5:
                    c = FAT
                T.px(x, y, c, 6)
    T.outline((96, 30, 40)); T.save("item", "ningen_ice_skin.png")


def effect_icons():
    T = Img(18, 18, 7531)
    for i in range(-6, 7):                               # 눈꽃 여섯 갈래
        for ang in (0, 60, 120):
            a = math.radians(ang)
            x, y = int(round(9 + i * math.cos(a))), int(round(9 + i * math.sin(a)))
            T.px(x, y, (196, 232, 252) if abs(i) < 5 else (240, 250, 255))
    T.save("mob_effect", "cold_resistance.png")
    T = Img(18, 18, 7532)
    for x in range(3, 15):
        for y in range(2, 16):
            if y <= 9 or abs(x - 8.5) <= (16 - y) * 0.9:
                T.px(x, y, (120, 150, 80), 6)
    for i, (x, y) in enumerate([(9, 3), (8, 5), (10, 7), (8, 9), (9, 11), (8, 13)]):
        T.px(x, y, (40, 50, 30)); T.px(x + (1 if i % 2 else -1), y + 1, (40, 50, 30))
    T.outline((40, 46, 30)); T.save("mob_effect", "toughness_down.png")


# ------------------------------------------------------------------ 조합법 · 태그 · 루트
def recipe(name, obj):
    wjson(os.path.join(D, NS, "recipe", f"{name}.json"), obj)


def shaped(name, pattern, key, result, count=1, cat="equipment"):
    recipe(name, {"type": "minecraft:crafting_shaped", "category": cat, "pattern": pattern, "key": key, "result": {"id": result, "count": count}})


def recipes():
    af = lambda n: f"{NS}:{n}"
    shaped("qilin_staff", ["H#H", "SHS", " H "], {"H": af("qilin_horn"), "#": af("qilin_spirit"), "S": af("qilin_scale")}, af("qilin_staff"))
    recipe("crimson_white_fur_coat", {"type": "minecraft:crafting_shapeless", "category": "equipment", "ingredients":
           [af("jangsanbeom_fur")] * 4 + [af("upir_blood")] * 3 + ["minecraft:leather"] * 2,
           "result": {"id": af("crimson_white_fur_coat"), "count": 1}})
    shaped("mammoth_bone_armor", ["H H", "HTH", "HTH"], {"H": af("mammoth_wool"), "T": af("mammoth_tusk")}, af("mammoth_bone_armor"))
    shaped("troll_tusk_sword", ["TI ", "TW ", " | "], {"T": af("troll_tusk"), "I": "minecraft:iron_ingot", "W": "minecraft:iron_sword", "|": "minecraft:stick"}, af("troll_tusk_sword"))
    shaped("cheonsang_halo", ["J C", "WMW", " W "], {"J": af("jiha_face"), "C": af("cheonha_face"), "W": af("jangseung_wood"), "M": af("loki_mask")}, af("cheonsang_halo"))
    shaped("anansi_story_tree", ["SSS", "SSS", " P "], {"S": af("anansi_story_silk"), "P": "#minecraft:saplings"}, af("anansi_story_tree"), cat="misc")
    shaped("sapsal_armor", ["WWW", " AD", " II"], {"W": af("werewolf_pelt"), "A": "minecraft:wolf_armor", "D": "minecraft:diamond", "I": "minecraft:iron_ingot"}, af("sapsal_armor"))
    shaped("scale_shield", ["N N", "SHS", " S "], {"N": af("nue_snake_scale"), "S": af("siren_scale"), "H": "minecraft:shield"}, af("scale_shield"))
    shaped("venom_scale_shield", ["WAW", "NAN", " N "], {"W": af("wyvern_scale"), "A": af("scale_shield"), "N": af("nue_snake_scale")}, af("venom_scale_shield"))
    # 배: 나무 종류 상관없이 (태그)
    wood = {"T": "#minecraft:wooden_stairs", "S": "#minecraft:wooden_slabs", "L": "#minecraft:logs", "P": "#minecraft:planks"}
    shaped("ship_bow", ["TS ", "LPP", " LL"], wood, af("ship_bow"), cat="misc")
    shaped("ship_cabin", ["SSS", "BIB", "LLL"], {"S": "#minecraft:wooden_slabs", "B": "minecraft:barrel", "I": "minecraft:iron_block", "L": "#minecraft:logs"}, af("ship_cabin"), cat="misc")
    shaped("ship_stern", [" ST", "PPL", "LL "], wood, af("ship_stern"), cat="misc")
    shaped("sailboat_capsule", ["CF ", "CFX", "BKS"], {"C": af("sail_cloth"), "F": "#minecraft:wooden_fences", "X": "minecraft:chest",
                                                       "B": af("ship_bow"), "K": af("ship_cabin"), "S": af("ship_stern")}, af("sailboat_capsule"), cat="misc")
    shaped("galleon_capsule", ["CFC", "RAH", "BKS"], {"C": af("sail_cloth"), "F": "#minecraft:wooden_fences", "R": af("red_sail_cloth"), "A": af("sailboat_capsule"),
                                                      "H": "minecraft:heart_of_the_sea", "B": af("ship_bow"), "K": af("ship_cabin"), "S": af("ship_stern")}, af("galleon_capsule"), cat="misc")
    old = os.path.join(D, NS, "recipe", "white_wool_from_mammoth_wool.json")
    if os.path.exists(old):
        os.remove(old)
    recipe("mammoth_hide", {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [af("mammoth_wool")], "result": {"id": "minecraft:leather", "count": 2}})


def tags_and_loot():
    def tag(path, values):
        p = os.path.join(D, path)
        cur = json.load(open(p)) if os.path.exists(p) else {"replace": False, "values": []}
        for v in values:
            if v not in cur["values"]:
                cur["values"].append(v)
        wjson(p, cur)
    tag("curios/tags/item/body.json", [f"{NS}:crimson_white_fur_coat", f"{NS}:mammoth_bone_armor"])
    tag("curios/tags/item/curio.json", [f"{NS}:cheonsang_halo"])
    tag("minecraft/tags/block/climbable.json", [f"{NS}:anansi_silk_trunk", f"{NS}:anansi_story_crown"])
    tag("minecraft/tags/item/swords.json", [f"{NS}:troll_tusk_sword"])
    tag(f"{NS}/tags/item/repairs_scale_shield.json", [f"{NS}:siren_scale", f"{NS}:nue_snake_scale"])
    tag(f"{NS}/tags/item/repairs_venom_scale_shield.json", [f"{NS}:wyvern_scale", f"{NS}:nue_snake_scale"])
    pl = os.path.join(D, NS, "curios", "entities", "players.json")
    j = json.load(open(pl))
    if "body" not in j["slots"]:
        j["slots"].append("body")
    wjson(pl, j)

    def drop_self(block, item):
        wjson(os.path.join(D, NS, "loot_table", "blocks", f"{block}.json"), {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:{item}"}],
                                                                                                                "conditions": [{"condition": "minecraft:survives_explosion"}]}],
                                                                              "random_sequence": f"{NS}:blocks/{block}"})
    drop_self("anansi_story_tree", "anansi_story_tree")
    drop_self("story_fruit_block", "story_fruit")


# ------------------------------------------------------------------ 번역
LANG = {
    "item.animalfolklore.crimson_white_fur_coat": ("검붉은 흰 털옷", "Crimson-Black White-Collared Fur Coat"),
    "tooltip.animalfolklore.crimson_white_fur_coat.0": ("몸 장신구", "Body accessory"),
    "tooltip.animalfolklore.crimson_white_fur_coat.1": ("냉기 피해 -30%", "Cold damage -30%"),
    "tooltip.animalfolklore.crimson_white_fur_coat.2": ("출혈 저항 30% (출혈이 걸리려 할 때 30% 확률로 버틴다)", "30% Bleeding resistance (30% chance to shrug off bleeding)"),
    "tooltip.animalfolklore.crimson_white_fur_coat.3": ("방어 +1 · 방어 강도 +1", "+1 Armor · +1 Armor Toughness"),
    "item.animalfolklore.mammoth_bone_armor": ("매머드 뼈 갑옷", "Mammoth Bone Armor"),
    "tooltip.animalfolklore.mammoth_bone_armor.0": ("몸 장신구", "Body accessory"),
    "tooltip.animalfolklore.mammoth_bone_armor.1": ("냉기 피해 -60%", "Cold damage -60%"),
    "tooltip.animalfolklore.mammoth_bone_armor.2": ("방어 +2 · 방어 강도 +1", "+2 Armor · +1 Armor Toughness"),
    "item.animalfolklore.cheonsang_halo": ("천상천하 유아독존", "Heaven and Earth, I Alone"),
    "tooltip.animalfolklore.cheonsang_halo.0": ("기타 장신구 · 능력 없음", "Curio accessory · no abilities"),
    "tooltip.animalfolklore.cheonsang_halo.1": ("머리 뒤에 해가 뜨고, 둘레에 금빛·은빛 알갱이가 맴돈다", "A sun rises behind your head while gold and silver motes circle you"),
    "item.animalfolklore.troll_tusk_sword": ("트롤의 엄니검", "Troll Tusk Sword"),
    "tooltip.animalfolklore.troll_tusk_sword.0": ("철 검보다 공격력 +2, 도끼처럼 느리게 휘두른다", "+2 damage over an iron sword, swung slowly like an axe"),
    "tooltip.animalfolklore.troll_tusk_sword.1": ("때리면 15% 확률로 재생 I 5초", "15% chance on hit: Regeneration I for 5s"),
    "item.animalfolklore.scale_shield": ("비늘 방패", "Scale Shield"),
    "tooltip.animalfolklore.scale_shield.0": ("막으면 가시 I", "Thorns I when blocking"),
    "tooltip.animalfolklore.scale_shield.1": ("막아 낸 상대에게 약화 I 10초", "Blocked attacker: Weakness I for 10s"),
    "tooltip.animalfolklore.scale_shield.2": ("세이렌의 비늘 · 누에의 뱀 꼬리 비늘로 고친다", "Repair with Siren Scales or Nue Snake-Tail Scales"),
    "item.animalfolklore.venom_scale_shield": ("거대 독 비늘 방패", "Giant Venom Scale Shield"),
    "tooltip.animalfolklore.venom_scale_shield.0": ("막으면 가시 II", "Thorns II when blocking"),
    "tooltip.animalfolklore.venom_scale_shield.1": ("막아 낸 상대에게 5초간 독 II · 약화 I · 방어 강도 감소 II", "Blocked attacker for 5s: Poison II · Weakness I · Toughness Down II"),
    "tooltip.animalfolklore.venom_scale_shield.2": ("와이번의 독비늘 · 누에의 뱀 꼬리 비늘로 고친다", "Repair with Wyvern Venom Scales or Nue Snake-Tail Scales"),
    "item.animalfolklore.anansi_story_tree": ("아난시의 이야기 나무", "Anansi's Story Tree"),
    "block.animalfolklore.anansi_story_tree": ("아난시의 이야기 나무", "Anansi's Story Tree"),
    "tooltip.animalfolklore.anansi_story_tree.0": ("흙에 심으면 하늘에 닿을 듯 높이 자란다", "Plant it in soil and it grows up to touch the sky"),
    "tooltip.animalfolklore.anansi_story_tree.1": ("실 줄기는 덩굴처럼 타고 오른다 (안에서 점프)", "Climb the silk trunk like a vine (jump while inside)"),
    "tooltip.animalfolklore.anansi_story_tree.2": ("꼭대기 구름잎에 30초마다 이야기 열매 (최대 5개)", "Story Fruit grows on the cloud leaves every 30s (max 5)"),
    "block.animalfolklore.anansi_silk_trunk": ("아난시의 실 줄기", "Anansi's Silk Trunk"),
    "block.animalfolklore.anansi_story_crown": ("이야기 나무의 매듭", "Story Tree Knot"),
    "block.animalfolklore.story_cloud_leaves": ("구름잎", "Cloud Leaves"),
    "block.animalfolklore.story_fruit_block": ("이야기 열매", "Story Fruit"),
    "item.animalfolklore.story_fruit": ("이야기 열매", "Story Fruit"),
    "tooltip.animalfolklore.story_fruit.0": ("먹으면 경험치 40", "Grants 40 experience when eaten"),
    "tooltip.animalfolklore.story_fruit.1": ("허기 1칸", "Restores 1 hunger"),
    "effect.animalfolklore.cold_resistance": ("냉기 저항", "Cold Resistance"),
    "effect.animalfolklore.toughness_down": ("방어 강도 감소", "Toughness Down"),
    "item.animalfolklore.ship_bow": ("뱃머리", "Ship Bow"),
    "tooltip.animalfolklore.ship_bow.0": ("배 부품 · 돛단배와 범선의 아랫줄 왼쪽", "Ship part · bottom-left of a sailboat or galleon recipe"),
    "item.animalfolklore.ship_cabin": ("선실", "Ship Cabin"),
    "tooltip.animalfolklore.ship_cabin.0": ("배 부품 · 돛단배와 범선의 아랫줄 가운데", "Ship part · bottom-middle of a sailboat or galleon recipe"),
    "item.animalfolklore.ship_stern": ("배후미", "Ship Stern"),
    "tooltip.animalfolklore.ship_stern.0": ("배 부품 · 돛단배와 범선의 아랫줄 오른쪽", "Ship part · bottom-right of a sailboat or galleon recipe"),
    "item.animalfolklore.sailboat_capsule": ("돛단배", "Sailboat"),
    "item.animalfolklore.galleon_capsule": ("범선", "Galleon"),
    "item.animalfolklore.turtle_ship_capsule": ("거북선", "Turtle Ship"),
    "tooltip.animalfolklore.ship_capsule.how": ("물가에서 쓰면 바라보는 쪽 물 위에 배를 띄운다. 배를 우클릭하면 보관함, 아래 단추로 조타·회수",
                                                "Use at the shore to launch it on the water you face. Right-click the ship for storage; the buttons below steer or pick it up"),
    "message.animalfolklore.ship.packed": ("배를 거두어 들었다", "You hauled the ship in"),
    "message.animalfolklore.ship.capsule_empty": ("빈 배다", "This ship is empty"),
    "item.animalfolklore.mammoth_wool": ("매머드 가죽", "Mammoth Hide"),
    "tooltip.animalfolklore.mammoth_wool.0": ("조합대에 하나 넣으면 가죽 2", "Craft one into 2 Leather"),
    "item.animalfolklore.ningen_ice_skin": ("닌겐의 얼음 살점", "Ningen's Icy Flesh"),
    "tooltip.animalfolklore.ningen_ice_skin.0": ("녹지 않는 하얀 살점. 남극 바다 냄새가 난다", "Pale flesh that never thaws. It smells of the Antarctic sea"),
    "tooltip.animalfolklore.ningen_ice_skin.1": ("먹으면 허기 1.5칸, 1분간 냉기 저항 I(-10%) · 수중 호흡", "Restores 1.5 hunger; 1 min of Cold Resistance I (-10%) and Water Breathing"),
}


def lang():
    for i, code in enumerate(("ko_kr", "en_us")):
        p = os.path.join(A, "lang", f"{code}.json")
        j = json.load(open(p, encoding="utf-8"))
        for k, v in LANG.items():
            j[k] = v[i]
        wjson(p, j)


if __name__ == "__main__":
    fur_coat_icon(); mammoth_armor_icon(); halo_icon(); halo_texture(); troll_sword_icon()
    shield_texture("scale_shield", (70, 200, 170), (40, 110, 170), (150, 154, 162))
    shield_texture("venom_scale_shield", (52, 64, 54), (40, 46, 42), (70, 72, 76), spike=(120, 200, 70), drip=(150, 220, 70))
    shield_model("scale_shield"); shield_model("venom_scale_shield")
    coat_worn(); mammoth_worn(); sapsal_barding("armor"); sapsal_barding("wolf")
    story_blocks(); ship_parts(); ship_icons(); mammoth_hide_icon(); ningen_flesh_icon(); effect_icons()
    recipes(); tags_and_loot(); lang()
    print("craft_gen done")
