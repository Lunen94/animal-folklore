# 해태의 목걸이: 붉은 매듭 끈 + 금빛 방울 + 옥빛 해태 뿔 장식
import sys
from PIL import Image
out = sys.argv[1]
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
def put(x, y, c): img.putpixel((x, y), c + (255,))
RED = (176, 34, 38); RED_D = (120, 20, 26); GOLD = (232, 186, 70); GOLD_D = (176, 128, 40); GOLD_L = (255, 232, 150)
JADE = (70, 160, 130); JADE_D = (40, 110, 90); SLOT = (60, 40, 20)
for i in range(6):                       # V자 끈
    put(2 + i, 1 + i, RED if i % 2 == 0 else RED_D)
    put(13 - i, 1 + i, RED if i % 2 == 0 else RED_D)
for (x, y) in ((7, 7), (8, 7), (7, 6), (8, 6)): put(x, y, RED)    # 매듭
put(6, 6, RED_D); put(9, 6, RED_D)
# 방울 (둥근 금빛)
for (x, y) in ((6, 9), (7, 8), (8, 8), (9, 9), (5, 10), (6, 10), (7, 10), (8, 10), (9, 10), (10, 10),
               (5, 11), (6, 11), (7, 11), (8, 11), (9, 11), (10, 11), (6, 12), (7, 12), (8, 12), (9, 12), (7, 9), (8, 9)):
    put(x, y, GOLD)
for (x, y) in ((6, 9), (5, 10), (5, 11), (6, 12)): put(x, y, GOLD_L)
for (x, y) in ((10, 10), (10, 11), (9, 12)): put(x, y, GOLD_D)
put(7, 11, SLOT); put(8, 11, SLOT)        # 방울 구멍
put(8, 13, GOLD_D)
# 양쪽 옥 장식
for (x, y) in ((3, 5), (12, 5)): put(x, y, JADE)
for (x, y) in ((3, 6), (12, 6)): put(x, y, JADE_D)
img.save(f"{out}/textures/item/haetae_necklace.png")
img.resize((160, 160), Image.NEAREST).save("/tmp/haetae_necklace.png")
print("ok")
