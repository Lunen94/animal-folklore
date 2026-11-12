# 강시 텍스처 (64x64) + 부적·생성 알 아이템
import random, sys
from PIL import Image
out = sys.argv[1]
rnd = random.Random(2468)
def faces(u, v, w, h, d):
    return {"top": (u+d, v, w, d), "bottom": (u+d+w, v, w, d), "right": (u, v+d, d, h),
            "front": (u+d, v+d, w, h), "left": (u+d+w, v+d, d, h), "back": (u+2*d+w, v+d, w, h)}
def jit(c, a=6): return tuple(max(0, min(255, x + rnd.randint(-a, a))) for x in c) + (255,)
img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
def px(x, y, c, a=6): img.putpixel((x, y), jit(c, a))
def fill(rect, c, a=6):
    x0, y0, w, h = rect
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h): px(x, y, c, a)

SKIN = (150, 168, 150); SKIN_D = (112, 128, 112); SOCKET = (60, 66, 62); EYE = (214, 220, 206)
HAIR = (26, 24, 30); LIP = (88, 84, 96)
ROBE = (34, 40, 78); ROBE_D = (22, 26, 54); ROBE_L = (52, 62, 108)
GOLD = (214, 172, 70); GOLD_D = (160, 120, 40); WHITE = (226, 226, 214); RED = (176, 30, 34); RED_D = (120, 18, 24)
BLACK = (28, 26, 30); FELT = (40, 32, 30); CORAL = (220, 60, 50)
YELLOW = (236, 204, 84); CINNABAR = (190, 30, 24)

def robe(rect, pattern=True):
    x0, y0, w, h = rect
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            lx, ly = x - x0, y - y0
            c = ROBE
            if pattern and (lx * 2 + ly) % 7 == 0: c = ROBE_L       # 구름 무늬 결
            if pattern and (lx + ly * 3) % 11 == 0: c = ROBE_D
            px(x, y, c, 5)

# ---- 머리 ----
H = faces(0, 0, 8, 8, 8)
fill(H["top"], HAIR, 4)                       # 관모에 가려진다
fill(H["bottom"], SKIN_D)
for k in ("right", "left"):
    x0, y0, w, h = H[k]
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            lx = x - x0
            back = lx >= 4 if k == "right" else lx <= 3
            px(x, y, HAIR if (back and y - y0 < 6) else SKIN, 5)
fill(H["back"], HAIR, 4)
x0, y0, w, h = H["back"]                       # 변발
for y in range(y0 + 2, y0 + h): px(x0 + 3, y, (14, 12, 18), 3); px(x0 + 4, y, (14, 12, 18), 3)
fill(H["front"], SKIN)
x0, y0, w, h = H["front"]
for x in range(x0, x0 + w): px(x, y0, HAIR, 3)   # 이마 머리선 (관모 아래)
for ex in (1, 5):                              # 퀭한 눈: 짙은 눈두덩 + 흰 눈동자 없는 눈
    for dx in (0, 1):
        px(x0 + ex + dx, y0 + 3, SOCKET, 3)
        px(x0 + ex + dx, y0 + 4, EYE if dx == (0 if ex == 1 else 1) else SOCKET, 3)
for x in range(x0 + 2, x0 + 6): px(x, y0 + 6, LIP, 3)
px(x0 + 2, y0 + 7, WHITE, 2); px(x0 + 5, y0 + 7, WHITE, 2)  # 송곳니
px(x0 + 1, y0 + 5, SKIN_D, 3); px(x0 + 6, y0 + 5, SKIN_D, 3)

# ---- 관모 ----
C = faces(32, 0, 7, 3, 7)
x0, y0, w, h = C["top"]                        # 정수리: 사방으로 퍼지는 붉은 술
for x in range(x0, x0 + w):
    for y in range(y0, y0 + h):
        lx, ly = x - x0 - 3, y - y0 - 3
        px(x, y, RED if (abs(lx) + abs(ly)) % 2 == 0 else RED_D, 5)
for k in ("right", "left", "front", "back"):
    x0, y0, w, h = C[k]
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            px(x, y, (RED if (x % 2 == 0) else RED_D) if y - y0 < 2 else FELT, 5)
fill(C["bottom"], FELT)
B = faces(0, 16, 10, 1, 10)
for r in B.values(): fill(r, FELT, 4)
x0, y0, w, h = B["top"]
for x in range(x0, x0 + w):                    # 챙 가장자리 금테
    px(x, y0, GOLD_D, 4); px(x, y0 + h - 1, GOLD_D, 4)
for r in faces(40, 16, 2, 2, 2).values(): fill(r, CORAL, 8)   # 꼭대기 산호 구슬

# ---- 부적: 노란 종이에 붉은 주사 글씨 ----
T = faces(48, 16, 4, 9, 0)
for key in ("front", "back"):
    x0, y0, w, h = T[key]
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h): px(x, y, YELLOW, 5)
    for (lx, ly) in ((1, 1), (2, 1), (1, 2), (2, 3), (1, 4), (2, 4), (1, 5), (2, 6), (1, 7), (2, 7), (0, 3), (3, 5)):
        img.putpixel((x0 + lx, y0 + ly), CINNABAR + (255,))

# ---- 몸통: 관복 + 흉배 + 조주(목걸이) + 허리띠 ----
Bd = faces(0, 28, 8, 12, 4)
for k in ("right", "left", "back", "front"): robe(Bd[k])
fill(Bd["top"], ROBE_D); fill(Bd["bottom"], ROBE_D)
x0, y0, w, h = Bd["front"]
for x in range(x0 + 1, x0 + 7):                # 흉배: 금테 두른 네모, 안에 흰 학
    for y in range(y0 + 3, y0 + 9):
        edge = x in (x0 + 1, x0 + 6) or y in (y0 + 3, y0 + 8)
        px(x, y, GOLD if edge else (60, 90, 140), 5)
for (lx, ly) in ((3, 5), (4, 5), (2, 6), (3, 6), (4, 6), (4, 4), (5, 4)):
    px(x0 + lx, y0 + ly, WHITE, 4)
px(x0 + 4, y0 + 4, RED, 2)                     # 학 머리 붉은 점
for (lx, ly) in ((1, 0), (2, 1), (5, 1), (6, 0), (3, 2), (4, 2)):   # 조주 구슬
    px(x0 + lx, y0 + ly, (120, 180, 120), 6)
for x in range(x0, x0 + w): px(x, y0 + 11, GOLD_D, 4)              # 허리띠
for k in ("right", "left", "back"):
    xx, yy, ww, hh = Bd[k]
    for x in range(xx, xx + ww): px(x, yy + 11, GOLD_D, 4)

# ---- 아랫자락: 물결(해수강애) 무늬 단 ----
S = faces(24, 28, 9, 7, 5)
for k in ("right", "left", "back", "front"):
    robe(S[k])
    x0, y0, w, h = S[k]
    for x in range(x0, x0 + w):
        lx = x - x0
        px(x, y0 + h - 3, WHITE if lx % 3 == 0 else ROBE_L, 4)
        px(x, y0 + h - 2, (70, 120, 170) if lx % 2 == 0 else WHITE, 4)
        px(x, y0 + h - 1, GOLD_D, 4)
fill(S["top"], ROBE_D); fill(S["bottom"], ROBE_D)

# ---- 팔: 소매 + 금빛 소맷부리 + 창백한 손과 검은 손톱 ----
A = faces(0, 44, 4, 12, 4)
for k in ("right", "left", "back", "front"):
    x0, y0, w, h = A[k]
    robe((x0, y0, w, h - 3))
    for x in range(x0, x0 + w):
        px(x, y0 + h - 4, GOLD, 4)             # 마제수(말굽 소맷부리)
        px(x, y0 + h - 3, SKIN, 4); px(x, y0 + h - 2, SKIN, 4)
        px(x, y0 + h - 1, SKIN_D, 4)
fill(A["top"], ROBE_D)
x0, y0, w, h = A["bottom"]                     # 손끝: 길고 검은 손톱
for x in range(x0, x0 + w):
    for y in range(y0, y0 + h):
        px(x, y, (40, 40, 36) if (x - x0) % 2 == 0 else SKIN_D, 4)

# ---- 다리: 검은 바지 + 장화 ----
L = faces(16, 44, 4, 12, 4)
for k in ("right", "left", "back", "front"):
    x0, y0, w, h = L[k]
    fill((x0, y0, w, h), BLACK, 4)
    for x in range(x0, x0 + w): px(x, y0 + h - 1, WHITE, 3)   # 흰 밑창
fill(L["top"], BLACK); fill(L["bottom"], WHITE, 3)

img.save(f"{out}/textures/entity/jiangshi.png")

# ---- 아이템: 부적 ----
it = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for x in range(5, 11):
    for y in range(1, 15):
        it.putpixel((x, y), jit(YELLOW, 6))
for x in range(5, 11): it.putpixel((x, 1), jit((206, 170, 60), 4)); it.putpixel((x, 14), jit((206, 170, 60), 4))
for (x, y) in ((7, 3), (8, 3), (6, 4), (9, 4), (7, 5), (8, 5), (7, 6), (7, 7), (8, 7), (6, 8), (7, 9), (8, 9), (9, 10),
               (7, 11), (6, 12), (8, 12), (7, 13)):
    it.putpixel((x, y), CINNABAR + (255,))
it.save(f"{out}/textures/item/talisman.png")

# ---- 생성 알: 관복 남색 바탕에 노란 부적 점 ----
egg = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for x in range(16):
    for y in range(16):
        dx = (x - 7.5) / 5.6; dy = (y - 8.5) / (7.2 if y < 8.5 else 6.3); d = dx*dx + dy*dy
        if d <= 1:
            c = ROBE_D if d > 0.72 else (YELLOW if rnd.random() < 0.22 else ROBE)
            egg.putpixel((x, y), jit(c, 6))
egg.save(f"{out}/textures/item/jiangshi_spawn_egg.png")
print("ok")
