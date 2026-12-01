# 토르 2단계 갑옷 텍스처: thor.png 위에 은빛 판금 흉갑·팔 보호대·정강이받이와 날개 투구를 덧칠한다.
# 실행: python3 tools/thor_armor_gen.py (저장소 루트에서). 표준 사람형 UV (64x64).
import os, random
from PIL import Image
T = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "animalfolklore", "textures", "entity")
im = Image.open(os.path.join(T, "thor.png")).convert("RGBA")
px = im.load()
rnd = random.Random(7)
STEEL, DARK, LIGHT, GOLD, BLUE = (170, 176, 188), (110, 116, 128), (214, 220, 230), (220, 180, 70), (120, 190, 255)


def plate(x0, y0, x1, y1, rim=True):
    for x in range(x0, x1):
        for y in range(y0, y1):
            c = STEEL if rnd.random() > 0.15 else LIGHT
            if rim and (y in (y0, y1 - 1)): c = DARK
            px[x, y] = c + (255,)


# 몸통 (16,16)~(40,32): 흉갑, 가운데 번개 문양
plate(16, 20, 40, 32)
for i, (x, y) in enumerate(((22, 21), (21, 22), (22, 23), (21, 24), (22, 25), (21, 26))):
    px[x, y] = BLUE + (255,)
for x in range(16, 40): px[x, 27] = GOLD + (255,)    # 허리띠 (메긴기외르드)
# 팔 (40,16)~(56,32): 아래팔 보호대
plate(40, 26, 56, 32)
# 다리 (0,16)~(16,32): 정강이받이
plate(0, 24, 16, 32)
# 머리 (0,0)~(32,16): 위쪽 줄은 투구, 옆면 위에 흰 날개
for x in range(0, 32):
    for y in range(0, 10):
        if y < 8 or (8 <= x < 32 and y < 9):
            if 8 <= x < 16 and y < 8: px[x, y] = (STEEL if (x + y) % 3 else LIGHT) + (255,)   # 정수리
            elif y >= 8 and y < 10: px[x, y] = (DARK if y == 9 else STEEL) + (255,)        # 이마 띠
for x0 in (0, 16):   # 옆면(오른쪽 0~8, 왼쪽 16~24)의 위쪽에 날개
    for x in range(x0 + 1, x0 + 7):
        for y in range(8, 11):
            if (x - x0) + (y - 8) * 2 < 8: px[x, y] = (240, 240, 244, 255)
im.save(os.path.join(T, "thor_armored.png"))
print("ok")
