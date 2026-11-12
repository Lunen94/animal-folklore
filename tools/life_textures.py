# 산삼(풀 + 뿌리) · 천도복숭아 · 불로장생 영약
import sys, random, math
from PIL import Image
out = sys.argv[1]; rnd = random.Random(12)
def put(im, x, y, c, a=0):
    c = tuple(max(0, min(255, v + (rnd.randint(-a, a) if a else 0))) for v in c)
    im.putpixel((x, y), c + (255,))
LEAF = (64, 140, 52); LEAF_D = (40, 96, 36); STEM = (90, 120, 50); BERRY = (210, 30, 30); BERRY_L = (255, 90, 80)
# 산삼 풀(블록 cross): 줄기 끝에 다섯 갈래 손바닥 잎 + 가운데 붉은 열매 송이
pl = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for y in range(6, 16): put(pl, 8, y, STEM, 4)
for (sx, sy) in ((8, 9), (5, 7), (11, 7)):
    for ang in range(-60, 61, 30):
        r = math.radians(ang - 90)
        for t in range(1, 4):
            x, y = int(round(sx + math.cos(r) * t * (1 if sx == 8 else 0.9) + (sx - 8) * 0.3 * t)), int(round(sy + math.sin(r) * t))
            if 0 <= x < 16 and 0 <= y < 16: put(pl, x, y, LEAF if t < 3 else LEAF_D, 6)
for (x, y) in ((8, 4), (7, 5), (9, 5), (8, 5), (8, 3)): put(pl, x, y, BERRY if (x + y) % 2 else BERRY_L)
pl.save(f"{out}/textures/block/wild_ginseng.png")
# 산삼 (아이템): 사람 모양으로 갈라진 뿌리 + 잎
it = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
ROOT = (226, 206, 160); ROOT_D = (180, 156, 110)
for y in range(5, 11):
    for x in range(6, 10): put(it, x, y, ROOT if x < 8 else ROOT_D, 5)
for i in range(4):
    put(it, 6 - i // 2, 11 + i, ROOT_D, 4); put(it, 9 + i // 2, 11 + i, ROOT_D, 4)   # 다리
    put(it, 5 - i, 6 + i // 2, ROOT, 4); put(it, 10 + i, 6 + i // 2, ROOT, 4)         # 팔(잔뿌리)
for (x, y) in ((7, 4), (8, 4), (7, 3), (8, 2), (6, 1), (9, 1), (10, 2), (5, 2)): put(it, x, y, LEAF, 6)
put(it, 8, 0, BERRY)
it.save(f"{out}/textures/item/wild_ginseng.png")
# 천도복숭아: 분홍빛 큰 복숭아 + 잎
pc = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for x in range(16):
    for y in range(16):
        d = ((x - 7.5) / 6.0) ** 2 + ((y - 9.0) / 6.0) ** 2
        if d <= 1:
            t = (x - 2) / 13
            c = (255, int(150 + 60 * t), int(150 + 50 * t)) if d > 0.4 else (255, 196, 160)
            if x < 6 and y < 9: c = (255, 230, 210)
            if abs(x - 7.5 + (y - 9) * 0.3) < 0.6 and y > 4: c = (230, 110, 120)   # 골
            put(pc, x, y, c, 4)
for (x, y) in ((8, 2), (9, 2), (10, 1), (11, 1), (9, 3), (10, 2)): put(pc, x, y, LEAF, 5)
put(pc, 8, 3, (110, 80, 50))
pc.save(f"{out}/textures/item/peach_of_immortality.png")
# 불로장생 영약: 호리병에 금빛 약
ex = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
GOURD = (200, 160, 90); GOURD_D = (150, 110, 60); GOLD = (255, 220, 100); CORD = (176, 34, 38)
for x in range(16):
    for y in range(16):
        top = ((x - 7.5) / 2.6) ** 2 + ((y - 5.0) / 2.6) ** 2 <= 1
        bot = ((x - 7.5) / 4.4) ** 2 + ((y - 11.0) / 4.0) ** 2 <= 1
        if top or bot:
            put(ex, x, y, GOURD if x < 8 else GOURD_D, 4)
for x in range(5, 11): put(ex, x, 8, CORD)                       # 허리 끈
for (x, y) in ((6, 10), (6, 11), (7, 12)): put(ex, x, y, GOLD)     # 금빛 기운
for (x, y) in ((7, 1), (8, 1), (7, 2), (8, 2)): put(ex, x, y, (120, 80, 40))   # 마개
for (x, y) in ((12, 2), (3, 5), (13, 9)): put(ex, x, y, (255, 240, 170))
ex.save(f"{out}/textures/item/elixir_of_life.png")
sheet = Image.new("RGBA", (440, 110), (60, 60, 70, 255))
for i, im in enumerate((pl, it, pc, ex)):
    t = im.resize((96, 96), Image.NEAREST); sheet.paste(t, (5 + i * 108, 7), t)
sheet.save("/tmp/life_items.png"); print("ok")
