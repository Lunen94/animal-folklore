# 바늘 철퇴 아이템 + 출혈 효과 아이콘(18x18)
import sys, random
from PIL import Image
out = sys.argv[1]; rnd = random.Random(8)
def put(im, x, y, c): im.putpixel((x, y), c + (255,))
IRON = (150, 154, 162); IRON_D = (96, 98, 106); IRON_L = (206, 210, 216); WOOD = (110, 78, 46); WOOD_D = (80, 56, 32); BLOOD = (154, 14, 20)
im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for i in range(8):                                   # 자루: 왼쪽 아래 -> 가운데
    put(im, 1 + i, 14 - i, WOOD if i % 2 else WOOD_D)
for x in range(8, 14):                               # 머리: 둥근 쇠뭉치
    for y in range(2, 8):
        if (x - 10.5) ** 2 + (y - 4.5) ** 2 <= 7.5:
            put(im, x, y, IRON_L if (x + y) % 4 == 0 else IRON if x < 12 else IRON_D)
for (x, y) in ((10, 0), (10, 1), (14, 4), (15, 4), (7, 4), (13, 1), (8, 7), (13, 8), (14, 7)):   # 바늘
    put(im, x, y, IRON_L)
put(im, 14, 8, BLOOD); put(im, 15, 4, BLOOD)
im.save(f"{out}/textures/item/bristle_mace.png")
ef = Image.new("RGBA", (18, 18), (0, 0, 0, 0))     # 출혈: 핏방울
for x in range(18):
    for y in range(18):
        cx, cy = 9, 11
        if ((x - cx) / 5.0) ** 2 + ((y - cy) / 5.0) ** 2 <= 1 or (y < cy and abs(x - cx) <= (y - 2) * 0.6):
            c = (200, 30, 36) if x < 9 else (150, 14, 20)
            if (x, y) in ((7, 9), (7, 10), (8, 8)): c = (255, 140, 140)
            put(ef, x, y, c)
import os; os.makedirs(f"{out}/textures/mob_effect", exist_ok=True)
ef.save(f"{out}/textures/mob_effect/bleeding.png")
sheet = Image.new("RGBA", (220, 110), (60, 60, 70, 255))
t = im.resize((96, 96), Image.NEAREST); sheet.paste(t, (5, 7), t)
t = ef.resize((90, 90), Image.NEAREST); sheet.paste(t, (115, 10), t)
sheet.save("/tmp/mace.png"); print("ok")
