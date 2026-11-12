# 강시 손톱 / 추파카브라 송곳니 목걸이 / 저주받은 손톱 칼
import random, sys
from PIL import Image
out = sys.argv[1]
rnd = random.Random(808)
def put(img, x, y, c, a=0):
    c = tuple(max(0, min(255, v + (rnd.randint(-a, a) if a else 0))) for v in c)
    img.putpixel((x, y), c + (255,))

# 강시 손톱: 길고 굽은 검은 손톱 세 개 (뿌리는 창백한 살빛)
claw = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
NAIL = (44, 42, 40); NAIL_L = (92, 88, 80); ROOT = (150, 168, 150)
for k, (x0, y0) in enumerate(((3, 13), (6, 14), (9, 13))):
    pts = [(x0, y0), (x0, y0 - 1), (x0 + 1, y0 - 2), (x0 + 1, y0 - 3), (x0 + 2, y0 - 4), (x0 + 2, y0 - 5),
           (x0 + 3, y0 - 6), (x0 + 3, y0 - 7), (x0 + 4, y0 - 8), (x0 + 5, y0 - 9)]
    if k == 1: pts += [(x0 + 5, y0 - 10)]
    for i, (x, y) in enumerate(pts):
        if 0 <= x < 16 and 0 <= y < 16:
            put(claw, x, y, ROOT if i < 2 else NAIL, 4)
            if 2 <= i < len(pts) - 2 and x + 1 < 16: put(claw, x + 1, y, NAIL_L, 4)
claw.save(f"{out}/textures/item/jiangshi_claw.png")

# 송곳니 목걸이: V자로 늘어진 실 + 가죽 매듭 + 가운데 큰 송곳니
nk = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
STRING = (210, 200, 180); STRING_D = (160, 150, 130); LEATHER = (130, 80, 44); FANG = (236, 230, 206); FANG_D = (190, 180, 150)
for i in range(7):
    put(nk, 1 + i, 1 + i, STRING if i % 2 == 0 else STRING_D)
    put(nk, 14 - i, 1 + i, STRING if i % 2 == 0 else STRING_D)
for (x, y) in ((6, 7), (7, 8), (8, 8), (9, 7), (7, 7), (8, 7)): put(nk, x, y, LEATHER, 6)
for (x, y) in ((7, 9), (8, 9), (7, 10), (8, 10), (7, 11), (8, 11), (8, 12), (8, 13), (7, 12)):
    put(nk, x, y, FANG if x == 7 else FANG_D, 4)
put(nk, 8, 14, FANG_D)
for (x, y) in ((4, 5), (11, 5)):          # 작은 송곳니 둘
    put(nk, x, y + 1, FANG); put(nk, x, y + 2, FANG_D)
nk.save(f"{out}/textures/item/chupacabra_necklace.png")

# 저주받은 손톱 칼: 철 검 날에 검은 손톱이 감겨 붙고, 날 끝은 검푸르게 물듦
bl = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
IRON = (206, 210, 214); IRON_D = (140, 146, 152); CURSE = (60, 70, 110); CURSE_L = (110, 150, 200)
HILT = (70, 50, 36); GUARD = (44, 42, 40)
for i in range(10):                       # 날: (5,10) -> (14,1) 대각선
    x, y = 5 + i, 10 - i
    t = i / 9
    edge = IRON if t < 0.5 else CURSE if t < 0.85 else CURSE_L
    core = IRON_D if t < 0.5 else (40, 46, 80)
    put(bl, x, y, edge, 4)
    if x + 1 < 16: put(bl, x + 1, y, core, 4)
    if y + 1 < 16 and i < 9: put(bl, x, y + 1, core, 4)
for (x, y) in ((7, 9), (9, 7), (11, 5)):  # 날에 박힌 손톱 가시
    put(bl, x - 1, y - 1, NAIL, 2); put(bl, x - 2, y - 1, NAIL_L, 2)
for (x, y) in ((3, 10), (4, 11), (5, 12), (6, 13), (4, 10), (6, 12)): put(bl, x, y, GUARD, 4)   # 코등이
for i in range(4): put(bl, 3 - i + 1, 12 + i if 12 + i < 16 else 15, HILT, 6)                  # 손잡이
put(bl, 1, 15, (150, 168, 150))           # 손잡이 끝: 창백한 손가락뼈
put(bl, 14, 0, CURSE_L)
bl.save(f"{out}/textures/item/cursed_claw_blade.png")
print("ok")
