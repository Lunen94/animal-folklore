# 주작 엔티티 텍스처 (128x64) — VermilionBirdModel UV 배치 전용. 오방색: 적(몸) 황(덮깃·부리) 청(날개깃 끝) 백(구슬·깃 끝) 흑(발톱·눈).
import math, random, sys
from PIL import Image
out = sys.argv[1]
rnd = random.Random(4242)
img = Image.new("RGBA", (128, 64), (0, 0, 0, 0))
def faces(u, v, w, h, d):
    return {"top": (u+d, v, w, d), "bottom": (u+d+w, v, w, d), "right": (u, v+d, d, h),
            "front": (u+d, v+d, w, h), "left": (u+d+w, v+d, d, h), "back": (u+2*d+w, v+d, w, h)}
def jit(c, a=7): return tuple(max(0, min(255, x + rnd.randint(-a, a))) for x in c) + (255,)
def px(x, y, c, a=7): img.putpixel((x, y), jit(c, a))
def mix(a, b, f): return tuple(int(a[k] + (b[k] - a[k]) * max(0, min(1, f))) for k in range(3))
def dark(c, k=30): return tuple(max(0, v - k) for v in c)
CRIM = (120, 10, 16); RED = (196, 24, 22); VERM = (232, 64, 28); ORNG = (248, 132, 36)
GOLD = (246, 196, 64); PALE = (255, 236, 160); WHITE = (255, 250, 228)
TEAL = (24, 150, 140); BLUE = (30, 90, 170); GREEN = (40, 150, 70); BLACK = (26, 20, 24)

def scales(rect, base, edge, a=7):
    """비늘처럼 겹친 깃 무늬."""
    x0, y0, w, h = rect
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            lx, ly = x - x0, y - y0
            c = base
            if (ly % 3 == 2) and ((lx + (ly // 3)) % 2 == 0): c = edge
            px(x, y, c)
def fill(rect, c, a=6):
    x0, y0, w, h = rect
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h): px(x, y, c, a)

# ── 몸통 6x6x12: 등은 진홍~주홍 비늘깃, 배는 금빛, 가슴(앞) 주황 ──
b = faces(0, 0, 6, 6, 12)
scales(b["top"], RED, VERM)
for k in ("right", "left"):
    x0, y0, w, h = b[k]
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            ly = (y - y0) / (h - 1)
            c = mix(RED, ORNG, ly)
            if ly > 0.7: c = mix(ORNG, GOLD, (ly - 0.7) / 0.3)
            if (x - x0 + (y - y0) * 2) % 5 == 0: c = dark(c, 28)
            px(x, y, c)
fill(b["bottom"], GOLD, 10)
scales(b["front"], ORNG, GOLD)
scales(b["back"], RED, CRIM)

# ── 목 3x3x4 (세 마디 같은 텍스처): 주홍 비늘 + 금빛 목둘레 띠 ──
n = faces(36, 0, 3, 3, 4)
for k, r in n.items():
    x0, y0, w, h = r
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            c = VERM if (x + y) % 3 else RED
            if k in ("right", "left") and x == x0 + w - 1: c = GOLD
            if k == "bottom": c = ORNG
            px(x, y, c)

# ── 머리 4x4x5: 붉은 머리, 금빛 눈테에 검은 눈동자, 뺨에 청록 무늬 ──
hd = faces(50, 0, 4, 4, 5)
for k in hd: scales(hd[k], VERM, RED)
fill(hd["bottom"], ORNG)
for k in ("right", "left"):
    x0, y0, w, h = hd[k]                                  # 옆면: 열 0 = 앞(오른쪽 면) / 열 끝 = 앞(왼쪽 면)
    ex = x0 + 1 if k == "right" else x0 + w - 2
    for dx in (-1, 0, 1):
        for dy in (-1, 0, 1):
            if 0 <= ex + dx - x0 < w: px(ex + dx, y0 + 1 + dy, GOLD, 4)
    img.putpixel((ex, y0 + 1), BLACK + (255,))
    cx = x0 + 3 if k == "right" else x0 + w - 4
    for dy in (2, 3): px(cx, y0 + dy, TEAL, 5)            # 뺨의 청록 깃
# 윗부리 2x1x4 / 아랫부리 2x1x3: 금빛, 끝은 진한 갈고리
for (u, d) in ((68, 4), (80, 3)):
    f = faces(u, 0, 2, 1, d)
    for k, r in f.items():
        x0, y0, w, h = r
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h):
                tip = (k in ("top", "bottom") and ((y - y0) == 0 if k == "top" else (y - y0) == h - 1)) or k == "front"
                px(x, y, (150, 96, 20) if tip else GOLD, 5)
# 구슬 2x2x2: 흰 금빛으로 빛남
for r in faces(90, 0, 2, 2, 2).values():
    x0, y0, w, h = r
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h): px(x, y, WHITE if (x + y) % 2 else PALE, 3)
# 볏 1x6x1: 뿌리 진홍 -> 금 -> 끝 청록 (두 마디가 같은 텍스처라 이어지면 붉은-금-청록 반복)
for k, r in faces(98, 0, 1, 6, 1).items():
    x0, y0, w, h = r
    for y in range(y0, y0 + h):
        t = (y - y0) / max(1, h - 1)                      # 0 = 위(끝), 1 = 아래(뿌리)
        c = TEAL if t < 0.2 else GOLD if t < 0.55 else RED
        for x in range(x0, x0 + w): px(x, y, c, 6)

# ── 날개 판: 위/아래 면 (열 0 = 뿌리 -> 끝, 행은 시위 방향). 옆면 두께 1 ──
def wing(u, v, W, D, paint):
    f = faces(u, v, W, 1, D)
    for key in ("top", "bottom"):
        x0, y0, ww, dd = f[key]
        for i in range(ww):
            for j in range(dd):
                trailing = j if key == "top" else dd - 1 - j      # 0 = 뒤쪽 가장자리
                front = dd - 1 - trailing                          # 0 = 앞 가장자리
                c = paint(i / max(1, ww - 1), front / max(1, dd - 1), key == "bottom")
                if c is None: continue
                px(x0 + i, y0 + j, c, 6)
    for key in ("right", "left", "front", "back"):
        x0, y0, ww, hh = f[key]
        for i in range(ww):
            for j in range(hh): px(x0 + i, y0 + j, GOLD if key == "front" else RED, 6)

def inner_paint(s, c, under):
    # 앞쪽 1/3: 금빛 비늘 덮깃, 뒤쪽: 주홍 깃 결
    if c < 0.32:
        col = GOLD if (int(s * 12) + int(c * 10)) % 2 else mix(GOLD, ORNG, 0.5)
    else:
        col = mix(VERM, RED, (c - 0.32) / 0.68)
        if int(s * 12) % 2 == 0: col = dark(col, 25)
    if under: col = mix(col, PALE, 0.35)
    return col
def outer_paint(s, c, under):
    if c < 0.25: col = mix(GOLD, ORNG, s)
    elif c < 0.7: col = mix(ORNG, VERM, (c - 0.25) / 0.45)
    else: col = mix(VERM, TEAL, (c - 0.7) / 0.3)          # 뒤쪽 가장자리에 청록 띠
    if int(s * 12) % 2 == 0 and c >= 0.25: col = dark(col, 25)
    if c > 0.92 and int(s * 12) % 3 == 1: return None      # 톱니
    if under: col = mix(col, PALE, 0.3)
    return col
def primary_paint(s, c, under):
    # 손가락 깃: 뿌리 진홍 -> 금 띠 -> 끝 청색, 맨 끝 흰빛
    if s < 0.35: col = mix(RED, VERM, s / 0.35)
    elif s < 0.55: col = GOLD
    elif s < 0.92: col = mix(TEAL, BLUE, (s - 0.55) / 0.37)
    else: col = WHITE
    if c > 0.5 and 0.1 < s < 0.92: col = dark(col, 20)     # 깃대 그림자
    if under: col = mix(col, PALE, 0.25)
    return col
wing(0, 18, 12, 10, inner_paint)
wing(44, 18, 12, 8, outer_paint)
wing(84, 18, 9, 2, primary_paint)

# ── 꼬리 부채 8x1x10: 뿌리 진홍 -> 금 띠 -> 끝 청록, 끝마다 흰 눈무늬 ──
fan = faces(0, 29, 8, 1, 10)
for key in ("top", "bottom"):
    x0, y0, ww, dd = fan[key]
    for i in range(ww):
        for j in range(dd):
            along = (dd - 1 - j) / (dd - 1) if key == "top" else j / (dd - 1)
            half = 1.6 + along * 2.4
            if abs(i - (ww - 1) / 2) > half: continue
            if along < 0.45: c = mix(CRIM, VERM, along / 0.45)
            elif along < 0.62: c = GOLD
            else: c = mix(VERM, TEAL, (along - 0.62) / 0.38)
            if along > 0.8 and i % 2 == 1: c = WHITE if along > 0.9 else GOLD
            if i % 2 == 0 and along < 0.6: c = dark(c, 22)
            px(x0 + i, y0 + j, c, 6)
for key in ("right", "left", "front", "back"): fill(fan[key], RED)

# ── 꼬리 리본 2x1x10 (세 마디가 같은 텍스처): 붉은 바탕에 금·초록 띠, 마디 끝 흰빛 ──
st = faces(36, 29, 2, 1, 10)
for key in ("top", "bottom", "right", "left"):
    x0, y0, ww, dd = st[key]
    for i in range(ww):
        for j in range(dd):
            if key in ("top", "bottom"):
                along = (dd - 1 - j) / (dd - 1) if key == "top" else j / (dd - 1)
            else:
                along = i / max(1, ww - 1)
                along = along if key == "left" else 1 - along
            if along < 0.15: c = GOLD
            elif along < 0.55: c = mix(RED, VERM, along)
            elif along < 0.7: c = GREEN
            elif along < 0.9: c = mix(ORNG, GOLD, (along - 0.7) / 0.2)
            else: c = WHITE
            px(x0 + i, y0 + j, c, 6)
fill(st["front"], GOLD); fill(st["back"], WHITE)

# ── 다리 2x5x2: 위는 붉은 깃, 아래는 검은 비늘 / 발톱 3x1x3: 검정, 끝은 금빛 ──
for k, r in faces(60, 29, 2, 5, 2).items():
    x0, y0, w, h = r
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            t = (y - y0) / max(1, h - 1)
            c = RED if (k in ("right", "left", "front", "back") and t < 0.4) or k == "top" else (BLACK if (x + y) % 2 else (54, 44, 48))
            px(x, y, c, 5)
for k, r in faces(68, 29, 3, 1, 3).items():
    x0, y0, w, h = r
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            px(x, y, GOLD if k == "front" and (x - x0) % 2 == 0 else BLACK, 4)

img.save(f"{out}/textures/entity/vermilion_bird.png"); print("entity ok")
