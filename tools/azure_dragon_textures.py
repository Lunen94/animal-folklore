# 청룡 텍스처 (128x64, AzureDragonModel UV) + 제단·공물·진기·비늘·생성 알.
import math, random, sys
from PIL import Image
out = sys.argv[1]
rnd = random.Random(9191)
img = Image.new("RGBA", (128, 64), (0, 0, 0, 0))
def faces(u, v, w, h, d):
    return {"top": (u+d, v, w, d), "bottom": (u+d+w, v, w, d), "right": (u, v+d, d, h),
            "front": (u+d, v+d, w, h), "left": (u+d+w, v+d, d, h), "back": (u+2*d+w, v+d, w, h)}
def jit(c, a=5): return tuple(max(0, min(255, x + rnd.randint(-a, a))) for x in c) + (255,)
def px(x, y, c, a=5): img.putpixel((x, y), jit(c, a))
def fill(rect, fn):
    x0, y0, w, h = rect
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h): px(x, y, fn(x - x0, y - y0, w, h))
BLUE = (34, 70, 190); BLUE_D = (20, 40, 130); BLUE_L = (80, 120, 230); WHITE = (238, 240, 246); CREAM = (220, 226, 236)
GOLD = (236, 196, 80); RED = (200, 40, 50)
def scales(x, y, w, h):
    # 비늘: 반원 모양이 엇갈려 겹친다 (테두리는 밝게)
    row = y // 3; off = 2 if row % 2 else 0
    cx = (x + off) % 4; cy = y % 3
    if cy == 2 and cx in (0, 3): return BLUE_L
    if cy == 0 and cx in (1, 2): return BLUE_D
    return BLUE
def belly(x, y, w, h):
    return CREAM if y % 3 == 2 else WHITE          # 가로로 마디진 배 비늘
s = faces(0, 0, 8, 8, 12)
fill(s["top"], scales); fill(s["right"], lambda x, y, w, h: belly(x, y, w, h) if y >= h - 2 else scales(x, y, w, h))
fill(s["left"], lambda x, y, w, h: belly(x, y, w, h) if y >= h - 2 else scales(x, y, w, h))
fill(s["bottom"], lambda x, y, w, h: belly(x, y, w, h)); fill(s["front"], scales); fill(s["back"], scales)
hd = faces(40, 0, 10, 9, 12)
for k, r in hd.items(): fill(r, scales)
fill(hd["bottom"], belly)
for k in ("right", "left"):                         # 눈: 금빛, 붉은 눈썹
    x0, y0, w, h = hd[k]; ex = x0 + 2 if k == "right" else x0 + w - 4
    for dx in (0, 1):
        img.putpixel((ex + dx, y0 + 3), GOLD + (255,)); img.putpixel((ex + dx, y0 + 2), RED + (255,))
    img.putpixel((ex + (1 if k == "right" else 0), y0 + 3), (20, 20, 20, 255))
x0, y0, w, h = hd["front"]
fill((x0, y0, w, h), lambda x, y, w_, h_: scales(x, y, w_, h_))
sn = faces(84, 0, 6, 5, 7)
for k, r in sn.items(): fill(r, lambda x, y, w, h, k=k: WHITE if k in ("bottom",) or (k in ("right", "left") and y >= h - 2) else scales(x, y, w, h))
x0, y0, w, h = sn["front"]
img.putpixel((x0 + 1, y0 + 1), (20, 20, 40, 255)); img.putpixel((x0 + 4, y0 + 1), (20, 20, 40, 255))   # 콧구멍
for x in range(w): img.putpixel((x0 + x, y0 + h - 1), WHITE + (255,))                                 # 윗니
jw = faces(84, 12, 6, 2, 7)
for k, r in jw.items(): fill(r, lambda x, y, w, h, k=k: (180, 40, 60) if k == "top" else (WHITE if (k == "front" or y == 0) else belly(x, y, w, h)))
for r in faces(110, 0, 1, 1, 7).values(): fill(r, lambda x, y, w, h: GOLD if (x + y) % 3 else (200, 160, 60))   # 뿔
for r in faces(0, 21, 1, 1, 12).values(): fill(r, lambda x, y, w, h: WHITE)                                        # 수염
for k, r in faces(26, 21, 3, 7, 3).items(): fill(r, lambda x, y, w, h: scales(x, y, w, h))                        # 다리
for k, r in faces(38, 21, 5, 1, 5).items(): fill(r, lambda x, y, w, h: WHITE if (x + y) % 2 else CREAM)           # 발톱
for k, r in faces(58, 21, 4, 4, 4).items():                                                                        # 여의주
    fill(r, lambda x, y, w, h: (255, 255, 255) if (x in (1, 2) and y in (1, 2)) else (150, 220, 255))
for k, r in faces(74, 21, 1, 5, 5).items():                                                                        # 등지느러미
    fill(r, lambda x, y, w, h: WHITE if y == 0 else (BLUE_D if y < h - 1 else BLUE))
for k, r in faces(86, 21, 8, 1, 10).items():                                                                       # 꼬리 끝 술
    fill(r, lambda x, y, w, h, k=k: (WHITE if (x + y) % 3 == 0 else BLUE_L) if k in ("top", "bottom") else BLUE)
for k, r in faces(0, 34, 10, 3, 7).items():                                                                        # 갈기
    fill(r, lambda x, y, w, h: WHITE if (x * 2 + y) % 3 else BLUE_L)
img.save(f"{out}/textures/entity/azure_dragon.png")

def jit2(c, a=5): return tuple(max(0, min(255, v + rnd.randint(-a, a))) for v in c) + (255,)
side = Image.new("RGBA", (16, 16)); top = Image.new("RGBA", (16, 16))
for x in range(16):
    for y in range(16):
        c = (60, 90, 150) if (x % 8 == 0 or y % 8 == 0) else (120, 150, 200)
        if 6 <= y <= 9 and (x + y) % 4 == 0: c = (230, 236, 250)
        side.putpixel((x, y), jit2(c, 4))
        top.putpixel((x, y), jit2((60, 90, 150) if (x in (0, 15) or y in (0, 15)) else (140, 170, 215), 4))
for i in range(28):                                 # 윗면: 구름 위의 여의주
    a = i / 28 * math.pi * 2
    top.putpixel((int(7.5 + math.cos(a) * 5), int(7.5 + math.sin(a) * 5)), jit2((40, 70, 180), 3))
for (x, y) in [(7, 7), (8, 7), (7, 8), (8, 8), (6, 7), (9, 8)]: top.putpixel((x, y), jit2((235, 245, 255), 3))
side.save(f"{out}/textures/block/azure_dragon_altar_side.png"); top.save(f"{out}/textures/block/azure_dragon_altar_top.png")
def icon(name, fn):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); fn(im); im.save(f"{out}/textures/item/{name}.png"); return im
def P(im, x, y, c, a=5):
    if 0 <= x < 16 and 0 <= y < 16: im.putpixel((x, y), jit2(c, a))
def offering(im):     # 구름 위 여의주와 번개
    for x in range(16):
        for y in range(9, 15):
            if ((x - 4) ** 2 / 16 + (y - 12) ** 2 / 6 <= 1) or ((x - 10) ** 2 / 20 + (y - 11.5) ** 2 / 7 <= 1): P(im, x, y, WHITE)
    for x in range(16):
        for y in range(16):
            if (x - 8) ** 2 + (y - 6) ** 2 <= 9: P(im, x, y, (255, 255, 255) if (x - 7) ** 2 + (y - 5) ** 2 <= 1 else (150, 220, 255))
    for (x, y) in [(12, 1), (11, 2), (12, 3), (11, 4)]: P(im, x, y, GOLD)
def spirit(im):
    for x in range(16):
        for y in range(16):
            dx = (x - 7.5) / 5.5; dy = (y - 9) / 6.0
            top_ = y < 9 and abs(x - 7.5) < (y - 1.5) * 0.75
            if dx * dx + dy * dy <= 1 or top_:
                c = BLUE
                if dx * dx + dy * dy < 0.35: c = (150, 220, 255) if (x + y) % 3 else (255, 255, 255)
                P(im, x, y, c)
def scale_icon(im):
    for x in range(16):
        for y in range(16):
            dx = (x - 7.5) / 6.5; dy = (y - 7.0) / 7.0
            if dx * dx + dy * dy <= 1 and y >= 2:
                c = BLUE_L if (x - 7.5) ** 2 + (y - 4) ** 2 < 6 else (BLUE if y < 11 else BLUE_D)
                P(im, x, y, c)
def egg(im):
    for x in range(16):
        for y in range(16):
            dx = (x - 7.5) / 5.6; dy = (y - 8.5) / (7.2 if y < 8.5 else 6.3)
            if dx * dx + dy * dy <= 1: P(im, x, y, WHITE if rnd.random() < 0.2 else BLUE)
imgs = [icon("azure_dragon_offering", offering), icon("azure_dragon_spirit", spirit), icon("azure_dragon_scale", scale_icon),
        icon("azure_dragon_spawn_egg", egg), top, side]
sheet = Image.new("RGBA", (6 * 100 + 10, 110), (60, 60, 70, 255))
for i, im in enumerate(imgs):
    t_ = im.resize((96, 96), Image.NEAREST); sheet.paste(t_, (5 + i * 100, 7), t_)
sheet.save("/tmp/ad_items.png"); print("ok")
