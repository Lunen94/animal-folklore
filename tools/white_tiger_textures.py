# 백호 텍스처 (128x64, WhiteTigerModel UV) + 제단·공물·진기·발톱·생성 알.
import math, random, sys
from PIL import Image
out = sys.argv[1]
rnd = random.Random(7070)
img = Image.new("RGBA", (128, 64), (0, 0, 0, 0))
def faces(u, v, w, h, d):
    return {"top": (u+d, v, w, d), "bottom": (u+d+w, v, w, d), "right": (u, v+d, d, h),
            "front": (u+d, v+d, w, h), "left": (u+d+w, v+d, d, h), "back": (u+2*d+w, v+d, w, h)}
def jit(c, a=5): return tuple(max(0, min(255, x + rnd.randint(-a, a))) for x in c) + (255,)
def px(x, y, c, a=5): img.putpixel((x, y), jit(c, a))
WHITE = (236, 236, 228); CREAM = (222, 218, 200); GREY = (200, 200, 196); BLACK = (28, 28, 34)
EYE = (110, 190, 255); NOSE = (220, 150, 160)
def fill(rect, fn):
    x0, y0, w, h = rect
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h): px(x, y, fn(x - x0, y - y0, w, h))
def stripes_side(x, y, w, h):
    # 옆구리: 위에서 아래로 내려오며 가늘어지는 물결 줄무늬 (몸 길이 방향 = x)
    band = (x + int(2.0 * math.sin(y * 0.7 + x * 0.3))) % 5
    depth = y / max(1, h - 1)
    if band == 0 and depth < 0.75: return BLACK
    if band == 1 and depth < 0.35: return BLACK
    return CREAM if depth > 0.8 else WHITE
def stripes_top(x, y, w, h):
    # 등: 몸 길이(y) 방향으로 가로지르는 줄무늬, 등줄기 쪽이 굵다
    mid = abs(x - (w - 1) / 2) / ((w - 1) / 2)
    band = (y + int(1.5 * math.sin(x * 0.9))) % 5
    if band == 0 or (band == 1 and mid < 0.5): return BLACK
    return WHITE
b = faces(0, 0, 10, 10, 22)
fill(b["top"], stripes_top)
fill(b["bottom"], lambda x, y, w, h: CREAM)
fill(b["right"], stripes_side)
fill(b["left"], lambda x, y, w, h: stripes_side(w - 1 - x, y, w, h))
fill(b["front"], lambda x, y, w, h: CREAM if y > h * 0.5 else (BLACK if (x + y) % 6 == 0 else WHITE))
fill(b["back"], lambda x, y, w, h: BLACK if (y % 4 == 0 and abs(x - w / 2) > 1) else WHITE)
hd = faces(64, 0, 9, 8, 8)
def head_side(x, y, w, h):
    return BLACK if (y % 3 == 0 and x > w * 0.4 and y < h * 0.7) else (CREAM if y > h * 0.7 else WHITE)
fill(hd["top"], lambda x, y, w, h: BLACK if (y % 3 == 1 and abs(x - w / 2) > 1) else WHITE)
fill(hd["bottom"], lambda x, y, w, h: CREAM)
fill(hd["right"], head_side)
fill(hd["left"], lambda x, y, w, h: head_side(w - 1 - x, y, w, h))
fill(hd["back"], lambda x, y, w, h: BLACK if (x + y) % 4 == 0 else WHITE)
x0, y0, w, h = hd["front"]   # 얼굴: 이마의 왕(王)자 줄무늬, 파란 눈, 흰 볼
for x in range(w):
    for y in range(h):
        c = WHITE
        if y in (0, 2) and 2 <= x <= 6: c = BLACK
        if x == 4 and y <= 2: c = BLACK
        if y == 4 and x in (1, 2, 6, 7): c = EYE
        if y == 3 and x in (1, 2, 6, 7): c = BLACK
        if y >= 6: c = CREAM
        px(x0 + x, y0 + y, c, 3)
sn = faces(98, 0, 5, 3, 3)
for k, r in sn.items():
    fill(r, lambda x, y, w, h, k=k: NOSE if (k == "front" and y == 0 and 1 <= x <= 3) else (BLACK if (k == "front" and y == 2) else CREAM))
for r in faces(114, 0, 2, 2, 1).values():
    fill(r, lambda x, y, w, h: BLACK if y == 0 else WHITE)
for k, r in faces(64, 16, 5, 2, 3).items():   # 아래턱: 안쪽은 붉다
    fill(r, lambda x, y, w, h, k=k: (180, 60, 70) if k == "top" else CREAM)
lg = faces(82, 16, 4, 11, 4)
for k, r in lg.items():
    fill(r, lambda x, y, w, h, k=k: BLACK if (k != "top" and k != "bottom" and y % 4 == 1 and y < 8) else WHITE)
for k, r in faces(98, 16, 5, 2, 6).items():   # 발: 앞쪽에 발가락 홈
    fill(r, lambda x, y, w, h, k=k: GREY if (k == "front" and x % 2 == 1) else (CREAM if k == "bottom" else WHITE))
for k, r in faces(0, 32, 3, 3, 7).items():    # 꼬리: 검은 고리
    fill(r, lambda x, y, w, h, k=k: BLACK if (k in ("right", "left", "top", "bottom") and (x if k in ("right", "left") else y) % 3 == 0) else WHITE)
img.save(f"{out}/textures/entity/white_tiger.png")

# ── 블록·아이템 ──
def jit2(c, a=5): return tuple(max(0, min(255, v + rnd.randint(-a, a))) for v in c) + (255,)
side = Image.new("RGBA", (16, 16)); top = Image.new("RGBA", (16, 16))
for x in range(16):
    for y in range(16):
        c = (150, 150, 150) if (x % 8 == 0 or y % 8 == 0) else (196, 196, 192)
        if 5 <= y <= 10 and (x + y) % 5 == 0: c = BLACK
        side.putpixel((x, y), jit2(c, 4))
        top.putpixel((x, y), jit2((150, 150, 150) if (x in (0, 15) or y in (0, 15)) else (210, 210, 205), 4))
# 윗면: 호랑이 발자국
for (x, y) in [(6, 8), (7, 8), (8, 8), (9, 8), (6, 9), (7, 9), (8, 9), (9, 9), (7, 10), (8, 10), (5, 5), (7, 4), (9, 4), (11, 5)]:
    top.putpixel((x, y), jit2(BLACK, 3))
side.save(f"{out}/textures/block/white_tiger_altar_side.png"); top.save(f"{out}/textures/block/white_tiger_altar_top.png")
def icon(name, fn):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); fn(im); im.save(f"{out}/textures/item/{name}.png"); return im
def P(im, x, y, c, a=5):
    if 0 <= x < 16 and 0 <= y < 16: im.putpixel((x, y), jit2(c, a))
def offering(im):     # 제상: 놋그릇 위 고기와 쇠붙이
    for x in range(2, 14):
        P(im, x, 12, (180, 140, 60)); P(im, x, 13, (150, 110, 40))
    for x in range(4, 12): P(im, x, 14, (120, 90, 30))
    for x in range(3, 13):
        for y in range(7, 12):
            if (x - 7.5) ** 2 / 25 + (y - 9.5) ** 2 / 6 <= 1: P(im, x, y, (170, 80, 60) if (x + y) % 3 else (210, 120, 90))
    for y in range(2, 8): P(im, 11, y, (210, 210, 220)); P(im, 12, y, (160, 160, 170))
    for x in range(3, 7): P(im, x, 5, (240, 240, 230))
def spirit(im):       # 흰 기운 속 검은 줄무늬
    for x in range(16):
        for y in range(16):
            dx = (x - 7.5) / 5.5; dy = (y - 9) / 6.0
            top_ = y < 9 and abs(x - 7.5) < (y - 1.5) * 0.75
            if dx * dx + dy * dy <= 1 or top_:
                c = (230, 235, 240)
                if (x + y) % 5 == 0 and dx * dx + dy * dy < 0.7: c = BLACK
                if dx * dx + dy * dy < 0.15: c = EYE
                P(im, x, y, c)
def claw(im):         # 휘어진 흰 발톱
    for i in range(12):
        t = i / 11
        x = int(4 + 8 * t); y = int(13 - 10 * math.sin(t * 1.4))
        for w_ in range(max(1, 3 - i // 4)):
            P(im, x, y + w_, (235, 235, 225) if i < 9 else (190, 190, 180))
    for x in range(2, 6):
        for y in range(11, 15): P(im, x, y, (60, 50, 50))
def egg(im):
    for x in range(16):
        for y in range(16):
            dx = (x - 7.5) / 5.6; dy = (y - 8.5) / (7.2 if y < 8.5 else 6.3)
            if dx * dx + dy * dy <= 1: P(im, x, y, BLACK if (x + y) % 4 == 0 else WHITE)
imgs = [icon("white_tiger_offering", offering), icon("white_tiger_spirit", spirit), icon("white_tiger_claw", claw),
        icon("white_tiger_spawn_egg", egg), top, side]
sheet = Image.new("RGBA", (6 * 100 + 10, 110), (60, 60, 70, 255))
for i, im in enumerate(imgs):
    t_ = im.resize((96, 96), Image.NEAREST); sheet.paste(t_, (5 + i * 100, 7), t_)
sheet.save("/tmp/wt_items.png"); print("ok")
