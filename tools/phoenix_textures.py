import random, sys
from PIL import Image
out = sys.argv[1]
rnd = random.Random(7310)
def jit(c, a=8): return tuple(max(0, min(255, x + rnd.randint(-a, a))) for x in c) + (255,)
def faces(u, v, w, h, d):
    return {"top": (u+d, v, w, d), "bottom": (u+d+w, v, w, d), "right": (u, v+d, d, h),
            "front": (u+d, v+d, w, h), "left": (u+d+w, v+d, d, h), "back": (u+2*d+w, v+d, w, h)}
RED = (196, 38, 24); RED_D = (132, 20, 16); ORANGE = (240, 112, 24); GOLD = (252, 184, 40)
YELLOW = (255, 232, 110); WHITE = (255, 250, 214); BEAK = (226, 160, 40); EYE = (24, 12, 8)
img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
def px(x, y, c, a=8): img.putpixel((x, y), jit(c, a))
def grad(t):
    """0=붉은 깃 뿌리 -> 1=노란 깃 끝."""
    stops = [RED_D, RED, ORANGE, GOLD, YELLOW]
    t = max(0.0, min(0.999, t)) * (len(stops) - 1)
    i = int(t); f = t - i
    a, b = stops[i], stops[i + 1]
    return tuple(int(a[k] + (b[k] - a[k]) * f) for k in range(3))
def feathers(rect, t0, t1, axis="y"):
    x0, y0, w, h = rect
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            lx, ly = x - x0, y - y0
            n = (ly / max(1, h - 1)) if axis == "y" else (lx / max(1, w - 1))
            c = grad(t0 + (t1 - t0) * n)
            if (lx + ly * 2) % 5 == 0: c = tuple(max(0, v - 30) for v in c)  # 깃 결
            px(x, y, c, 7)
def fill(rect, c, a=6):
    x0, y0, w, h = rect
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h): px(x, y, c, a)

# 몸통: 등은 진홍, 배는 금빛
b = faces(0, 0, 5, 5, 8)
for k in ("top", "right", "left", "back", "front"): feathers(b[k], 0.15, 0.55)
fill(b["bottom"], GOLD, 10)
# 머리: 붉은 주황, 옆면에 눈
hd = faces(26, 0, 4, 4, 4)
for k, r in hd.items(): feathers(r, 0.35, 0.6)
for k in ("right", "left"):
    x0, y0, w, h = hd[k]
    ex = x0 + 1 if k == "right" else x0 + 2
    img.putpixel((ex, y0 + 1), (255, 220, 80, 255)); img.putpixel((ex, y0 + 2), EYE + (255,))
# 부리
for r in faces(42, 0, 1, 2, 2).values(): fill(r, BEAK, 10)
# 볏: 아래 주황 -> 위 흰빛 (위가 v 작은 쪽)
for r in faces(48, 0, 1, 5, 1).values(): feathers(r, 1.0, 0.5)
# 다리 + 발가락: 거무스름한 금
for r in faces(52, 0, 1, 4, 1).values(): fill(r, (120, 70, 30), 8)
for r in faces(56, 0, 2, 1, 2).values(): fill(r, (90, 50, 24), 8)
# 날개: 위(뿌리) 진홍 -> 아래(깃끝) 노랑
w = faces(0, 13, 1, 6, 9)
for k in ("right", "left", "front", "back"): feathers(w[k], 0.1, 1.0)
fill(w["top"], RED, 8); fill(w["bottom"], YELLOW, 8)
# 꼬리깃: 뿌리 주황 -> 끝 노랑 (길이 방향 = 옆면 가로)
t = faces(20, 13, 1, 1, 10)
for k in ("right", "left"): feathers(t[k], 0.4, 0.95, axis="x")
for k in ("top", "bottom"): feathers(t[k], 0.4, 0.95)
fill(t["front"], ORANGE); fill(t["back"], YELLOW)
# 불꽃 뭉치: 흰 심지 + 노랑/주황 테두리
tp = faces(42, 13, 2, 2, 3)
for k, (x0, y0, ww, hh) in tp.items():
    for x in range(x0, x0 + ww):
        for y in range(y0, y0 + hh):
            r = rnd.random()
            px(x, y, WHITE if r < 0.3 else YELLOW if r < 0.75 else ORANGE, 6)
img.save(f"{out}/textures/entity/phoenix.png")

# 아이템: 불사조 깃털 (대각선 깃)
fe = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
import math
for x in range(16):
    for y in range(16):
        d = abs(x + y - 16) / math.sqrt(2)          # 깃대(x+y=16)까지 거리
        sp = (x - y + 12) / 24                      # 깃대 따라 0(뿌리)~1(끝)
        if not (0.0 <= sp <= 1.02): continue
        if abs(x + y - 16) <= 0.5 and sp <= 0.9:
            fe.putpixel((x, y), (120, 64, 24, 255)); continue
        if sp >= 0.15 and d <= 3.0 * math.sin(math.pi * min(1.0, (sp - 0.1) / 0.95)) + 0.3:
            c = grad(0.15 + sp * 0.85)
            if (x - y) % 4 == 0: c = tuple(max(0, v - 28) for v in c)
            fe.putpixel((x, y), jit(c, 6))
fe.putpixel((14, 1), (255, 250, 214, 255))
fe.save(f"{out}/textures/item/phoenix_feather.png")

# 아이템: 불사조의 재 (잿더미 속 불씨)
ash = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for x in range(16):
    for y in range(16):
        dx = (x - 7.5) / 6.5; dy = (y - 11) / 4.0
        if dx * dx + dy * dy <= 1 and y >= 7:
            v = rnd.randint(70, 110)
            c = (v, v - 4, v - 8)
            if rnd.random() < 0.12: c = ORANGE if rnd.random() < 0.6 else YELLOW
            ash.putpixel((x, y), c + (255,))
for (x, y) in ((7, 8), (8, 7), (8, 8), (7, 9), (8, 9)):
    ash.putpixel((x, y), (GOLD if (x + y) % 2 else WHITE) + (255,))
ash.putpixel((8, 6), ORANGE + (255,))
ash.save(f"{out}/textures/item/phoenix_ashes.png")

# 생성 알
egg = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for x in range(16):
    for y in range(16):
        dx = (x - 7.5) / 5.6; dy = (y - 8.5) / (7.2 if y < 8.5 else 6.3); d = dx*dx + dy*dy
        if d <= 1:
            c = RED_D if d > 0.72 else (GOLD if rnd.random() < 0.25 else RED)
            egg.putpixel((x, y), jit(c, 6))
egg.save(f"{out}/textures/item/phoenix_spawn_egg.png")
print("ok")
