# 상태 효과 아이콘 (18x18): 눈가림, 마비, 기절. python3 tools/effect_icons.py
from PIL import Image
import os
OUT = os.path.join(os.path.dirname(__file__), "..", "src/main/resources/assets/animalfolklore/textures/mob_effect")
def img():
    return Image.new("RGBA", (18, 18), (0, 0, 0, 0))
def px(im, x, y, c):
    if 0 <= x < 18 and 0 <= y < 18:
        im.putpixel((x, y), c)

# 눈가림: 크게 뜬 눈을 검은 천 띠가 가로로 가림 (위아래로 눈이 조금 보임)
im = img()
white, iris, edge = (236, 236, 228, 255), (110, 80, 52, 255), (40, 34, 30, 255)
for x in range(1, 17):
    d = abs(x - 8.5) / 7.6
    if d >= 1:
        continue
    h = int(round(5.0 * (1 - d * d) ** 0.5))
    for y in range(9 - h, 9 + h + 1):
        px(im, x, y, iris if abs(x - 8.5) < 3 and abs(y - 9) < 4 else white)
    px(im, x, 9 - h - 1, edge); px(im, x, 9 + h + 1, edge)
cloth, clothd, clothl = (52, 44, 60, 255), (26, 22, 30, 255), (92, 82, 104, 255)
for x in range(0, 18):
    for y in range(7, 11):
        px(im, x, y, cloth)
    px(im, x, 6, clothl); px(im, x, 11, clothd)
for (x, y) in [(16, 12), (17, 13), (16, 13), (15, 12), (17, 14)]:
    px(im, x, y, cloth)
im.save(os.path.join(OUT, "blindness.png"))

# 마비: 노란 번개
im = img()
bolt = [(10, 1), (9, 2), (8, 3), (7, 4), (6, 5), (5, 6), (5, 7), (6, 7), (7, 7), (8, 7), (9, 7), (10, 7), (9, 8), (8, 9), (7, 10), (6, 11), (5, 12), (4, 13), (4, 14), (3, 15)]
for (x, y) in bolt:
    for dx in (0, 1, 2):
        px(im, x + dx, y, (255, 222, 60, 255))
    px(im, x - 1, y, (150, 110, 20, 255)); px(im, x + 3, y, (150, 110, 20, 255))
for (x, y) in bolt[::3]:
    px(im, x + 1, y, (255, 252, 210, 255))
im.save(os.path.join(OUT, "paralysis.png"))

# 기절: 머리 위를 도는 별 세 개
im = img()
def star(cx, cy, c):
    for (dx, dy) in [(0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)]:
        px(im, cx + dx, cy + dy, c)
    for (dx, dy) in [(2, 0), (-2, 0), (0, 2), (0, -2)]:
        px(im, cx + dx, cy + dy, (200, 160, 30, 255))
for x in range(3, 15):
    px(im, x, 11, (190, 190, 200, 160))
px(im, 2, 10, (190, 190, 200, 160)); px(im, 15, 10, (190, 190, 200, 160))
for x in range(4, 14):
    px(im, x, 6, (190, 190, 200, 120))
star(4, 9, (255, 236, 120, 255)); star(13, 8, (255, 236, 120, 255)); star(8, 4, (255, 250, 200, 255))
im.save(os.path.join(OUT, "stun.png"))
# 뿔나팔의 함성: 황소뿔과 퍼지는 소리
im = img()
for (x, y, w) in [(2, 3, 2), (2, 5, 2), (3, 7, 3), (4, 9, 4), (6, 11, 4), (8, 12, 5), (10, 10, 5)]:
    for dx in range(w):
        for dy in range(3): px(im, x + dx, y + dy, (246, 226, 180, 255) if dy == 0 else (206, 166, 104, 255) if dy == 1 else (138, 98, 56, 255))
for y in range(8, 14): px(im, 14, y, (240, 190, 80, 255))
for (x, y) in [(12, 3), (13, 4), (14, 5), (14, 6), (14, 1), (15, 2), (16, 3), (17, 5), (17, 6)]: px(im, x, y, (255, 120, 60, 255))
im.save(os.path.join(OUT, "horn_rally.png"))
print("ok")
