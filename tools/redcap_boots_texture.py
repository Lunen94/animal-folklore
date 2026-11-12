# 레드캡의 쇠장화: 낡은 쇠장화 한 켤레 (발목에 붉은 끈 매듭)
import sys, random
from PIL import Image
out = sys.argv[1]; rnd = random.Random(9)
IRON = (176, 178, 184); IRON_L = (214, 216, 220); IRON_D = (108, 110, 118); RIVET = (80, 82, 90); STRAP = (150, 30, 34)
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
def boot(ox, oy):
    # 목(세로) + 발(가로, 앞코가 살짝 들림)
    for y in range(oy, oy + 7):
        for x in range(ox, ox + 4):
            c = IRON_L if x == ox else IRON_D if x == ox + 3 else IRON
            img.putpixel((x, y), c + (255,))
    for y in range(oy + 7, oy + 10):
        for x in range(ox, ox + 7):
            c = IRON_D if y == oy + 9 else IRON
            if y == oy + 7 and x > ox + 3: c = IRON_L
            img.putpixel((x, y), c + (255,))
    img.putpixel((ox + 7, oy + 8), IRON + (255,))          # 들린 앞코
    img.putpixel((ox + 7, oy + 7), IRON_L + (255,))
    for x in range(ox, ox + 4): img.putpixel((x, oy + 1), STRAP + (255,))   # 붉은 끈
    img.putpixel((ox + 1, oy + 4), RIVET + (255,)); img.putpixel((ox + 2, oy + 6), RIVET + (255,))
boot(1, 3)
boot(7, 5)
img.save(f"{out}/textures/item/redcap_boots.png")
img.resize((160, 160), Image.NEAREST).save("/tmp/redcap_boots.png")
print("ok")
