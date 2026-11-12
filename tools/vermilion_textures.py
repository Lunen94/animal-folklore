# 주작 텍스처: 불사조(각성) 배치 그대로, 주홍·진홍·금빛 + 검붉은 깃 끝. 제단·아이템도.
import sys, random, math
from PIL import Image
out = sys.argv[1]
src = open("/home/claude/tools/phoenix_textures.py").read()
exec(src.split("build(NORMAL, 7310, False)")[0])     # faces, build, 팔레트만 가져온다
VERMILION = dict(stops=[(90, 6, 10), (178, 18, 22), (227, 66, 26), (250, 160, 40), (255, 222, 120)],
                 belly=(250, 160, 40), white=(255, 246, 200))
build(VERMILION, 9001, True).save(f"{out}/textures/entity/vermilion_bird.png")
rnd = random.Random(55)
def jit(c, a=6): return tuple(max(0, min(255, v + rnd.randint(-a, a))) for v in c) + (255,)
# 제단: 옆면은 광택 흑암에 붉은 무늬 띠, 윗면은 금테 안의 붉은 새 문양
side = Image.new("RGBA", (16, 16)); top = Image.new("RGBA", (16, 16))
BLK = (42, 36, 44); BLK_L = (66, 58, 68); RED = (190, 30, 26); GOLD = (232, 180, 60)
for x in range(16):
    for y in range(16):
        c = BLK_L if (x % 8 == 0 or y % 8 == 0) else BLK
        if 6 <= y <= 9: c = RED if (x + y) % 4 else GOLD
        side.putpixel((x, y), jit(c, 4))
        edge = x in (0, 15) or y in (0, 15)
        top.putpixel((x, y), jit(GOLD if edge else (120, 16, 16) if (x - 7.5) ** 2 + (y - 7.5) ** 2 < 42 else BLK, 4))
bird = [(7, 3), (8, 3), (7, 4), (8, 4), (6, 5), (9, 5), (4, 6), (5, 6), (10, 6), (11, 6), (3, 7), (12, 7), (7, 6), (8, 6), (7, 7), (8, 7),
        (7, 8), (8, 8), (6, 9), (9, 9), (7, 10), (8, 10), (6, 11), (9, 11), (5, 12), (10, 12)]
for (x, y) in bird: top.putpixel((x, y), jit((255, 120, 40), 6))
side.save(f"{out}/textures/block/vermilion_altar_side.png"); top.save(f"{out}/textures/block/vermilion_altar_top.png")
def icon(name, fn):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); fn(im); im.save(f"{out}/textures/item/{name}.png"); return im
def offering(im):     # 붉은 끈으로 묶은 깃털 다발 + 가운데 불꽃 구슬
    for i in range(5):
        for j in range(8):
            x, y = 4 + i * 2 - j // 3, 13 - j
            if 0 <= x < 16: im.putpixel((x, y), jit((227, 66, 26) if j < 5 else (250, 160, 40), 5))
    for x in range(4, 12): im.putpixel((x, 11), jit((150, 20, 20), 3))
    for (x, y) in ((7, 6), (8, 6), (7, 7), (8, 7), (7, 5), (8, 8)): im.putpixel((x, y), jit((255, 240, 180), 3))
def spirit(im):       # 주홍 불꽃이 감싼 빛 구슬
    for x in range(16):
        for y in range(16):
            d = math.hypot(x - 7.5, y - 8.5)
            if d < 3: im.putpixel((x, y), jit((255, 246, 200), 4))
            elif d < 5: im.putpixel((x, y), jit((250, 160, 40), 6))
            elif d < 6.5 and (math.atan2(y - 8.5, x - 7.5) * 3 + d) % 2 < 1.1: im.putpixel((x, y), jit((227, 66, 26), 6))
def plume(im):        # 길고 붉은 깃
    for i in range(14):
        x, y = 2 + i, 15 - i
        im.putpixel((x, y), jit((90, 20, 10), 3))
        for k in range(1, 3 + min(i, 13 - i) // 3):
            for (xx, yy) in ((x - k, y - k + 1), (x + k - 1, y + k)):
                if 0 <= xx < 16 and 0 <= yy < 16:
                    t = i / 13
                    im.putpixel((xx, yy), jit((178, 18, 22) if t < 0.4 else (227, 66, 26) if t < 0.75 else (250, 200, 80), 6))
def egg(im):
    for x in range(16):
        for y in range(16):
            dx = (x - 7.5) / 5.6; dy = (y - 8.5) / (7.2 if y < 8.5 else 6.3); d = dx*dx + dy*dy
            if d <= 1: im.putpixel((x, y), jit((90, 6, 10) if d > 0.72 else ((250, 160, 40) if rnd.random() < 0.25 else (200, 30, 26)), 6))
imgs = [icon("vermilion_offering", offering), icon("vermilion_spirit", spirit), icon("vermilion_plume", plume), icon("vermilion_bird_spawn_egg", egg), top, side]
sheet = Image.new("RGBA", (6 * 100 + 10, 110), (60, 60, 70, 255))
for i, im in enumerate(imgs):
    t = im.resize((96, 96), Image.NEAREST); sheet.paste(t, (5 + i * 100, 7), t)
sheet.save("/tmp/vermilion_items.png"); print("ok")
