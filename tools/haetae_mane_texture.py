# 해태 갈기: 옥빛 곱슬 털 뭉치 (해태 텍스처의 갈기 색)
import sys, random
from PIL import Image
out = sys.argv[1]; rnd = random.Random(31)
MANE = (40, 112, 102); MANE_L = (78, 156, 136); MANE_D = (24, 72, 66); TIE = (176, 34, 38)
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
# 소용돌이 곱슬 덩어리 세 개 + 아래로 늘어진 털
import math
for (cx, cy, r) in ((6, 6, 3.3), (10, 7, 3.0), (8, 10, 3.2)):
    for x in range(16):
        for y in range(16):
            d = math.hypot(x - cx, y - cy)
            if d <= r:
                ang = math.atan2(y - cy, x - cx)
                k = int((ang * 2 + d * 1.7) * 1.3) % 3
                c = MANE_L if k == 0 else MANE if k == 1 else MANE_D
                if d > r - 0.8: c = MANE_D
                img.putpixel((x, y), c + (255,))
for (x, y) in ((5, 13), (6, 14), (9, 13), (10, 14), (7, 13), (11, 12)):
    img.putpixel((x, y), MANE_D + (255,))
for (x, y) in ((7, 3), (8, 3), (9, 3)): img.putpixel((x, y), TIE + (255,))   # 붉은 끈으로 묶음
img.save(f"{out}/textures/item/haetae_mane.png")
img.resize((160, 160), Image.NEAREST).save("/tmp/haetae_mane.png")
print("ok")
