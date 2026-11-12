# 현무 텍스처 (128x64, BlackTortoiseModel UV) + 제단·공물·진기·등딱지 조각·생성 알.
import math, random, sys
from PIL import Image
out = sys.argv[1]
rnd = random.Random(3131)
img = Image.new("RGBA", (128, 64), (0, 0, 0, 0))
def faces(u, v, w, h, d):
    return {"top": (u+d, v, w, d), "bottom": (u+d+w, v, w, d), "right": (u, v+d, d, h),
            "front": (u+d, v+d, w, h), "left": (u+d+w, v+d, d, h), "back": (u+2*d+w, v+d, w, h)}
def jit(c, a=6): return tuple(max(0, min(255, x + rnd.randint(-a, a))) for x in c) + (255,)
def px(x, y, c, a=6): img.putpixel((x, y), jit(c, a))
def fill(rect, fn):
    x0, y0, w, h = rect
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h): px(x, y, fn(x - x0, y - y0, w, h))
SHELL = (30, 38, 36); SHELL_L = (40, 50, 48); SEAM = (50, 160, 170); SEAM_D = (34, 108, 116); RIM = (54, 52, 44); PLASTRON = (150, 146, 116)
SKIN = (52, 62, 64); SKIN_L = (74, 88, 90); CLAW = (26, 24, 24); EYE = (130, 240, 255)
SNK = (22, 22, 30); SNK_P = (40, 80, 150); BELLY = (120, 128, 112); GOLD = (230, 200, 60)

def hexplates(lx, ly, w, h, scale=4.0):
    """육각 등딱지 판 무늬: 판 가장자리는 청록 실금."""
    # 육각 격자 근사: 엇갈린 벽돌 + 대각선
    row = int(ly // scale)
    off = (scale / 2) if row % 2 else 0
    cx = (lx + off) % scale; cy = ly % scale
    if cy < 0.9 or cx < 0.9:
        return SEAM_D
    return SHELL_L if ((lx + ly) % 5 == 0) else SHELL

b = faces(0, 0, 14, 2, 16)          # 등딱지 테두리
fill(b["top"], lambda x, y, w, h: hexplates(x, y, w, h, 5.0))
fill(b["bottom"], lambda x, y, w, h: PLASTRON if (x % 5 and y % 4) else (120, 116, 92))
for k in ("right", "left", "front", "back"):
    fill(b[k], lambda x, y, w, h: RIM if y == 0 else (40, 40, 34) if x % 3 else SEAM_D)
for (u, v, w_, h_, d_, off) in ((60, 0, 13, 3, 15, 1), (0, 18, 11, 3, 12, 3), (46, 18, 7, 2, 8, 2)):
    f = faces(u, v, w_, h_, d_)
    for k in ("top", "right", "left", "front", "back"):
        fill(f[k], lambda x, y, w, h, off=off: hexplates(x + off, y + off, w, h, 5.0))
    fill(f["bottom"], lambda x, y, w, h: SHELL)
for r in faces(76, 18, 3, 1, 3).values():   # 등 위 판: 가운데가 빛나는 청록
    fill(r, lambda x, y, w, h: SEAM if (x in (0, w - 1) or y in (0, h - 1)) else (90, 210, 220))
def scaly(x, y, w, h): return SKIN_L if (x + 2 * y) % 4 == 0 else SKIN
for r in faces(88, 18, 4, 4, 5).values(): fill(r, scaly)             # 목
hd = faces(0, 33, 5, 4, 6)                                           # 머리
for k, r in hd.items(): fill(r, scaly)
for k in ("right", "left"):
    x0, y0, w, h = hd[k]; ex = x0 + 1 if k == "right" else x0 + w - 2
    img.putpixel((ex, y0 + 1), EYE + (255,)); img.putpixel((ex + (1 if k == "right" else -1), y0 + 1), (60, 140, 160, 255))
x0, y0, w, h = hd["front"]
for x in range(x0, x0 + w): px(x, y0 + h - 1, (30, 30, 30))
for r in faces(22, 33, 4, 1, 5).values(): fill(r, lambda x, y, w, h: (40, 44, 44))
lg = faces(40, 33, 4, 5, 4)
for k, r in lg.items():
    fill(r, lambda x, y, w, h, k=k: CLAW if (k != "top" and y >= h - 1 and x % 2 == 0) else scaly(x, y, w, h))
for r in faces(56, 33, 2, 2, 3).values(): fill(r, scaly)
def snake_body(x, y, w, h):
    if (x + y) % 4 == 0 or (x - y) % 4 == 0: return SNK_P
    return SNK
for k, r in faces(66, 33, 2, 2, 5).items(): fill(r, lambda x, y, w, h, k=k: BELLY if k == "bottom" else snake_body(x, y, w, h))
sh = faces(80, 33, 3, 2, 5)
for k, r in sh.items(): fill(r, lambda x, y, w, h, k=k: (70, 80, 70) if k == "bottom" else snake_body(x, y, w, h))
for k in ("right", "left"):
    x0, y0, w, h = sh[k]; ex = x0 + w - 2 if k == "right" else x0 + 1
    img.putpixel((ex, y0), GOLD + (255,))
x0, y0, w, h = sh["back"]
img.putpixel((x0, y0 + 1), (200, 40, 40, 255)); img.putpixel((x0 + 2, y0 + 1), (200, 40, 40, 255))
for r in faces(96, 33, 3, 1, 4).values(): fill(r, lambda x, y, w, h: (70, 80, 70))
img.save(f"{out}/textures/entity/black_tortoise.png")

# ── 블록·아이템 ──
def jit2(c, a=5): return tuple(max(0, min(255, v + rnd.randint(-a, a))) for v in c) + (255,)
side = Image.new("RGBA", (16, 16)); top = Image.new("RGBA", (16, 16))
for x in range(16):
    for y in range(16):
        c = (40, 54, 56) if (x % 8 == 0 or y % 8 == 0) else (24, 32, 34)
        if 6 <= y <= 9: c = SEAM if (x + y) % 4 else (200, 230, 230)
        side.putpixel((x, y), jit2(c, 3))
        edge = x in (0, 15) or y in (0, 15)
        top.putpixel((x, y), jit2(SEAM if edge else (24, 32, 34), 3))
# 윗면: 거북 등딱지 + 뱀 고리
for (x, y) in [(6, 4), (7, 4), (8, 4), (9, 4), (5, 5), (10, 5), (4, 6), (11, 6), (4, 7), (11, 7), (4, 8), (11, 8), (4, 9), (11, 9), (5, 10), (10, 10), (6, 11), (7, 11), (8, 11), (9, 11)]:
    top.putpixel((x, y), jit2((90, 210, 220), 4))
for (x, y) in [(7, 6), (8, 6), (6, 7), (9, 7), (6, 8), (9, 8), (7, 9), (8, 9), (7, 2), (8, 3), (8, 12), (7, 13)]:
    top.putpixel((x, y), jit2((60, 100, 170), 4))
side.save(f"{out}/textures/block/black_tortoise_altar_side.png"); top.save(f"{out}/textures/block/black_tortoise_altar_top.png")
def icon(name, fn):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); fn(im); im.save(f"{out}/textures/item/{name}.png"); return im
def P(im, x, y, c, a=5):
    if 0 <= x < 16 and 0 <= y < 16: im.putpixel((x, y), jit2(c, a))
def offering(im):     # 노틸러스 껍데기 위에 푸른 바다의 심장
    for x in range(16):
        for y in range(16):
            d = math.hypot(x - 7.5, y - 9)
            ang = math.atan2(y - 9, x - 7.5)
            if d < 6.5 and y > 3:
                c = (220, 200, 170) if (int(d + ang * 1.2) % 2) else (180, 120, 80)
                P(im, x, y, c)
    for x in range(16):
        for y in range(16):
            if math.hypot(x - 7.5, y - 8.5) < 2.6: P(im, x, y, (60, 160, 220) if (x + y) % 2 else (140, 220, 250))
def spirit(im):       # 검푸른 물방울 속 거북 등 무늬
    for x in range(16):
        for y in range(16):
            dx = (x - 7.5) / 5.5; dy = (y - 9) / 6.0
            top_ = y < 9 and abs(x - 7.5) < (y - 1.5) * 0.75
            if dx * dx + dy * dy <= 1 or top_:
                c = (30, 60, 110)
                if dx * dx + dy * dy < 0.35: c = (90, 210, 220) if (x + y) % 3 else (180, 240, 250)
                P(im, x, y, c)
def shell(im):        # 육각 판이 있는 검은 등딱지 조각
    for x in range(16):
        for y in range(16):
            dx = (x - 7.5) / 7.0; dy = (y - 8.0) / 6.0
            if dx * dx + dy * dy <= 1 and not (y > 12 and abs(x - 7.5) > 4):
                row = y // 4; off = 2 if row % 2 else 0
                c = SEAM if ((x + off) % 4 == 0 or y % 4 == 0) else SHELL_L
                P(im, x, y, c)
def egg(im):
    for x in range(16):
        for y in range(16):
            dx = (x - 7.5) / 5.6; dy = (y - 8.5) / (7.2 if y < 8.5 else 6.3); d = dx*dx + dy*dy
            if d <= 1: P(im, x, y, SEAM if rnd.random() < 0.25 else SHELL)
imgs = [icon("black_tortoise_offering", offering), icon("black_tortoise_spirit", spirit), icon("black_tortoise_shell", shell),
        icon("black_tortoise_spawn_egg", egg), top, side]
sheet = Image.new("RGBA", (6 * 100 + 10, 110), (60, 60, 70, 255))
for i, im in enumerate(imgs):
    t_ = im.resize((96, 96), Image.NEAREST); sheet.paste(t_, (5 + i * 100, 7), t_)
sheet.save("/tmp/bt_items.png"); print("ok")
