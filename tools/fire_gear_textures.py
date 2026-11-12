# 화서·살라만더 엔티티 텍스처 + 털·비늘·화완포 두루마기·비늘 장갑·생성 알 아이템.
import math, random, sys
from PIL import Image
out = sys.argv[1]
rnd = random.Random(1717)
def faces(u, v, w, h, d):
    return {"top": (u+d, v, w, d), "bottom": (u+d+w, v, w, d), "right": (u, v+d, d, h),
            "front": (u+d, v+d, w, h), "left": (u+d+w, v+d, d, h), "back": (u+2*d+w, v+d, w, h)}
def jit(c, a=7): return tuple(max(0, min(255, x + rnd.randint(-a, a))) for x in c) + (255,)
def mix(a, b, f): return tuple(int(a[k] + (b[k] - a[k]) * max(0, min(1, f))) for k in range(3))

# ───────── 화서 (64x32) ─────────
img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
def px(x, y, c, a=7): img.putpixel((x, y), jit(c, a))
FUR = (200, 52, 24); FUR_D = (140, 30, 18); FUR_L = (240, 120, 40); FLAME = (255, 200, 60); WHITE = (255, 244, 200)
def furry(rect, top_light=False):
    x0, y0, w, h = rect
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            c = FUR if (x * 3 + y) % 4 else FUR_D
            if top_light and rnd.random() < 0.25: c = FUR_L
            px(x, y, c)
b = faces(0, 0, 4, 3, 7)
for k in ("top", "right", "left", "back"): furry(b[k], k == "top")
for k in ("bottom", "front"): 
    x0, y0, w, h = b[k]
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h): px(x, y, FUR_L if k == "bottom" else FUR)
hd = faces(22, 0, 3, 3, 4)
for k, r in hd.items(): furry(r, k == "top")
x0, y0, w, h = hd["front"]
img.putpixel((x0, y0 + 1), (20, 10, 10, 255)); img.putpixel((x0 + 2, y0 + 1), (20, 10, 10, 255))
for k in ("right", "left"):
    x0, y0, w, h = hd[k]; ex = x0 if k == "right" else x0 + w - 1
    img.putpixel((ex, y0 + 1), (20, 10, 10, 255))
for k, r in faces(36, 0, 2, 2, 2).items():   # 주둥이: 분홍 코 끝
    x0, y0, w, h = r
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h): px(x, y, (230, 140, 120) if k == "front" else FUR_L)
for r in faces(44, 0, 2, 2, 1).values():     # 귀: 안쪽 분홍
    x0, y0, w, h = r
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h): px(x, y, (230, 130, 110) if (x + y) % 2 else FUR)
for r in faces(0, 10, 1, 1, 6).values():     # 꼬리: 맨살 분홍빛 붉은 비늘 꼬리
    x0, y0, w, h = r
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h): px(x, y, (190, 90, 70) if (x + y) % 2 else (170, 70, 56))
def flame_rect(rect):
    x0, y0, w, h = rect
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            t = (y - y0) / max(1, h - 1)      # 0 = 위
            c = WHITE if t < 0.25 else FLAME if t < 0.6 else (250, 120, 30)
            px(x, y, c, 8)
for r in faces(14, 10, 2, 3, 2).values(): flame_rect(r)       # 꼬리 끝 불꽃
for r in faces(26, 10, 1, 3, 2).values(): flame_rect(r)       # 등 불꽃 털
for r in faces(22, 10, 1, 2, 1).values():                    # 다리
    x0, y0, w, h = r
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h): px(x, y, (60, 30, 24))
img.save(f"{out}/textures/entity/fire_rat.png")

# ───────── 살라만더 (64x32): 검은 몸 + 불씨 점무늬 ─────────
img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
BLK = (28, 22, 26); BLK_L = (48, 40, 44); SPOT = (255, 150, 30); SPOT_L = (255, 210, 80); BELLY = (120, 40, 20)
def spotted(rect, density=0.22, belly=False):
    x0, y0, w, h = rect
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            if belly: px(x, y, BELLY); continue
            c = BLK if (x + y * 2) % 5 else BLK_L
            px(x, y, c, 5)
    # 점무늬 (2픽셀 덩어리)
    n = max(1, int(w * h * density / 3))
    for _ in range(n):
        sx, sy = x0 + rnd.randrange(w), y0 + rnd.randrange(h)
        for (dx, dy) in ((0, 0), (1, 0), (0, 1)):
            if x0 <= sx + dx < x0 + w and y0 <= sy + dy < y0 + h and rnd.random() < 0.85:
                px(sx + dx, sy + dy, SPOT if rnd.random() < 0.7 else SPOT_L, 6)
b = faces(0, 0, 5, 3, 10)
for k in ("top", "right", "left", "front", "back"): spotted(b[k])
spotted(b["bottom"], belly=True)
hd = faces(30, 0, 5, 2, 5)
for k in ("top", "right", "left", "back"): spotted(hd[k], 0.15)
spotted(hd["bottom"], belly=True)
x0, y0, w, h = hd["front"]
for x in range(x0, x0 + w):
    for y in range(y0, y0 + h): px(x, y, BLK)
for k in ("right", "left"):                                  # 눈: 금빛
    x0, y0, w, h = hd[k]; ex = x0 + 1 if k == "right" else x0 + w - 2
    img.putpixel((ex, y0), (255, 200, 40, 255))
x0, y0, w, h = hd["top"]
img.putpixel((x0, y0 + 1), (255, 200, 40, 255)); img.putpixel((x0 + w - 1, y0 + 1), (255, 200, 40, 255))
jw = faces(30, 7, 4, 1, 4)
for k, r in jw.items():
    if k == "top": 
        x0, y0, w, h = r
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h): px(x, y, (255, 110, 30))   # 벌린 입 안: 불빛
    else: spotted(r, 0.1, belly=(k == "bottom"))
for (u, w_, h_) in ((0, 3, 2), (18, 2, 2), (34, 1, 1)):
    tf = faces(u, 13, w_, h_, 6)
    for k, r in tf.items(): spotted(r, 0.25, belly=(k == "bottom"))
for r in faces(46, 7, 3, 1, 1).values(): spotted(r, 0.0)
for r in faces(54, 7, 1, 2, 1).values(): spotted(r, 0.0)
for r in faces(48, 13, 1, 2, 2).values():                    # 등 불꽃 지느러미
    x0, y0, w, h = r
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h): px(x, y, SPOT_L if (y - y0) == 0 else SPOT, 8)
img.save(f"{out}/textures/entity/salamander.png")

# ───────── 아이템 ─────────
def icon(name, fn):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); fn(im); im.save(f"{out}/textures/item/{name}.png"); return im
def P(im, x, y, c, a=6):
    if 0 <= x < 16 and 0 <= y < 16: im.putpixel((x, y), jit(c, a))
def fur(im):          # 붉은 털 한 줌, 끝은 불꽃빛
    for i in range(7):
        bx = 3 + i * 1.6
        for j in range(10):
            x = int(bx + math.sin(j * 0.5 + i) * 1.2); y = 14 - j
            t = j / 9
            P(im, x, y, FUR_D if t < 0.3 else FUR if t < 0.65 else (FLAME if t < 0.9 else WHITE))
            if t < 0.6: P(im, x + 1, y, FUR)
def scale(im):        # 검은 비늘 조각에 불씨 점
    for x in range(16):
        for y in range(16):
            dx = (x - 7.5) / 6.0; dy = (y - 8.0) / 6.8
            if dx * dx + dy * dy <= 1 and y > 1:
                c = BLK if (x + y) % 3 else BLK_L
                if (x - 7.5) ** 2 + (y - 8) ** 2 < 4 or (x, y) in ((4, 5), (11, 10), (5, 11), (10, 4)): c = SPOT
                P(im, x, y, c, 5)
    for x in range(4, 12): P(im, x, 2 + abs(x - 7) // 3, BLK_L)
def robe(im):         # 화완포 두루마기: 흰빛이 도는 은회색 천에 붉은 깃 테두리, 끝자락에 불꽃 무늬
    CL = (226, 220, 210); CL_D = (190, 182, 172); TRIM = (190, 40, 26)
    shape = ["   XXX  XXX    ", "  XXXXXXXXXX   ", " XXXXXXXXXXXX  ", "XXXXXXXXXXXXXX ", "XXX XXXXXXX XXX",
             "XX  XXXXXXX  XX", "    XXXXXXX    ", "    XXXXXXX    ", "    XXXXXXX    ", "   XXXXXXXXX   ",
             "   XXXXXXXXX   ", "   XXXXXXXXX   ", "  XXXXXXXXXXX  ", "  XXXXXXXXXXX  ", "  XXXXXXXXXXX  "]
    for y, row in enumerate(shape):
        for x, ch in enumerate(row):
            if ch != "X": continue
            c = CL if (x + y) % 4 else CL_D
            if x == 7 or (y < 4 and abs(x - 7) == y + 1): c = TRIM                 # 깃·앞섶
            if y >= 12 and (x + y) % 3 == 0: c = (250, 130, 40)                   # 끝자락 불꽃 무늬
            if y == 14: c = TRIM
            P(im, x, y + 1, c, 5)
def gloves(im):       # 검은 비늘 장갑 한 쌍, 손등에 불씨 점, 주황 소맷부리
    def hand(ox, flip):
        rows = ["  X X X ", " XXXXXXX", " XXXXXXX", "XXXXXXXX", "XXXXXXX ", " XXXXXX ", " OOOOOO ", " OOOOOO "]
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch == " ": continue
                xx = ox + (7 - x if flip else x)
                c = (240, 120, 30) if ch == "O" else (BLK if (x + y) % 2 else BLK_L)
                if ch == "X" and (x, y) in ((3, 2), (5, 3), (4, 4)): c = SPOT
                P(im, xx, y + 4, c, 5)
    hand(0, False); hand(8, True)
def egg(base, spot):
    def f(im):
        for x in range(16):
            for y in range(16):
                dx = (x - 7.5) / 5.6; dy = (y - 8.5) / (7.2 if y < 8.5 else 6.3); d = dx*dx + dy*dy
                if d <= 1: P(im, x, y, spot if rnd.random() < 0.25 else base)
    return f
imgs = [icon("fire_rat_fur", fur), icon("salamander_scale", scale), icon("fire_rat_robe", robe), icon("salamander_gloves", gloves),
        icon("fire_rat_spawn_egg", egg(FUR, FLAME)), icon("salamander_spawn_egg", egg(BLK, SPOT))]
sheet = Image.new("RGBA", (6 * 100 + 10, 110), (60, 60, 70, 255))
for i, im in enumerate(imgs):
    t = im.resize((96, 96), Image.NEAREST); sheet.paste(t, (5 + i * 100, 7), t)
sheet.save("/tmp/fire_gear_items.png"); print("ok")
