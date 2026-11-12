# 아침 이슬(병) / 새벽의 정수 텍스처
import math, random, sys
from PIL import Image
out = sys.argv[1]
rnd = random.Random(515)
def put(img, x, y, c): img.putpixel((x, y), tuple(c) + (255,))
def mix(a, b, t): return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))

# ---- 아침 이슬: 둥근 유리병에 맑은 하늘빛 이슬, 반짝임 ----
dew = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
GLASS = (196, 222, 236); GLASS_D = (120, 160, 186); CORK = (150, 110, 70); CORK_D = (110, 78, 48)
LIQ = (150, 214, 245); LIQ_L = (214, 242, 255); LIQ_D = (96, 168, 214)
cx, cy, r = 7.5, 10.0, 4.6
for x in range(16):
    for y in range(16):
        d = math.hypot(x - cx, y - cy)
        if d <= r:
            if d > r - 1.0:
                put(dew, x, y, GLASS_D)          # 유리 테두리
            elif y >= 8:
                put(dew, x, y, mix(LIQ_L, LIQ_D, (y - 8) / 6))   # 이슬
            else:
                put(dew, x, y, GLASS)            # 빈 유리
# 목
for y in (3, 4, 5):
    for x in (6, 7, 8, 9):
        put(dew, x, y, GLASS_D if x in (6, 9) else GLASS)
# 코르크
for x in (6, 7, 8, 9):
    put(dew, x, 2, CORK); put(dew, x, 1, CORK_D if x in (6, 9) else CORK)
# 수면선 + 반사광 + 반짝임
for x in range(5, 11): put(dew, x, 8, LIQ_L)
put(dew, 5, 9, (255, 255, 255)); put(dew, 5, 10, (240, 250, 255))
put(dew, 9, 11, (255, 255, 255))
for (x, y) in ((12, 3), (2, 6)): put(dew, x, y, (255, 255, 230))
dew.save(f"{out}/textures/item/morning_dew.png")

# ---- 새벽의 정수: 새벽하늘 그라데이션의 결정 (아래 쪽빛 -> 분홍 -> 금빛), 위로 햇살 ----
es = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
NIGHT = (70, 76, 150); PINK = (236, 140, 160); GOLD = (255, 214, 110); WHITE = (255, 250, 230)
# 마름모꼴 결정 (가운데 세로로 긴 팔면체)
for x in range(16):
    for y in range(16):
        dx = abs(x - 7.5); dy = (y - 8.0)
        half = 5.0 - abs(dy) * (5.0 / 7.0) if abs(dy) <= 7 else -1
        if dx <= half:
            t = (15 - y) / 15
            c = mix(NIGHT, PINK, min(1, t * 1.8)) if t < 0.55 else mix(PINK, GOLD, min(1, (t - 0.55) * 2.2))
            if x < 7.5 and dx > half - 1.6: c = mix(c, WHITE, 0.35)        # 왼쪽 면 밝게
            if x > 7.5 and dx > half - 1.0: c = mix(c, (40, 30, 70), 0.35)  # 오른쪽 가장자리 어둡게
            put(es, x, y, c)
# 가운데 빛나는 심 (떠오르는 해)
for (x, y) in ((7, 6), (8, 6), (7, 7), (8, 7)): put(es, x, y, WHITE)
for (x, y) in ((7, 5), (8, 8), (6, 6), (9, 7)): put(es, x, y, GOLD)
# 햇살
for (x, y) in ((7, 0), (2, 3), (13, 3), (1, 9), (14, 9)): put(es, x, y, (255, 236, 160))
es.save(f"{out}/textures/item/dawn_essence.png")
print("ok")
