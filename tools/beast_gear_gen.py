# 신수 갑주 5벌 (기린·청룡·현무·주작·백호) + 신수 무기 5종: 입은 모습 텍스처, 아이템 그림, 미리보기.
# 외형 기준: mod-board art/armor/five-sacred-beast-armor-approved-2026-12-10.png (사용자 승인), 무기 그림 (사용자 첨부).
# 쓰는 법: python3 tools/beast_gear_gen.py [미리보기.png]
import os, sys, math, random
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
A = os.path.join(ROOT, "src/main/resources/assets/animalfolklore")
SETS = ["qilin", "azure_dragon", "black_tortoise", "vermilion", "white_tiger"]

def C(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)

def mix(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3)) + (255,)

def shade(c, k):
    return tuple(max(0, min(255, int(v * k))) for v in c[:3]) + (255,)

P = {
    "qilin": dict(base=C("e8b830"), dark=C("a8781c"), light=C("ffe27a"), trim=C("fff4d0"), trim_d=C("c9b98e"),
                  gem=C("2fc48a"), gem_l=C("8ff0c4"), gem_d=C("17785a"), cloth=C("2c9a6a"), cloth_d=C("1d6a49")),
    "azure_dragon": dict(base=C("2456c8"), dark=C("163a8c"), light=C("3fb8d8"), trim=C("d8dde6"), trim_d=C("8a93a4"),
                         gem=C("3fe0c8"), gem_l=C("b8fff2"), gem_d=C("1a8a80"), cloth=C("1e4aa8"), cloth_d=C("142f70")),
    "black_tortoise": dict(base=C("2e2c38"), dark=C("1a1920"), light=C("45434f"), trim=C("c8a860"), trim_d=C("8a7240"),
                           gem=C("38c0a0"), gem_l=C("8ff0d8"), gem_d=C("1d7a66"), cloth=C("26242e"), cloth_d=C("16151b")),
    "vermilion": dict(base=C("d0302a"), dark=C("8c1a1c"), light=C("ff8a2a"), trim=C("f0c040"), trim_d=C("a87820"),
                      gem=C("ff4030"), gem_l=C("ffb080"), gem_d=C("9a1010"), cloth=C("e85a20"), cloth_d=C("b03018")),
    "white_tiger": dict(base=C("ecebe6"), dark=C("bdbab2"), light=C("ffffff"), trim=C("9a9890"), trim_d=C("6e6c66"),
                        gem=C("e8c030"), gem_l=C("fff0a0"), gem_d=C("8a6a10"), cloth=C("deddd8"), cloth_d=C("1c1c22")),
}
STRIPE = C("1c1c22")

# ---------------------------------------------------------------- 무늬 (텍스처 좌표 기준)
def surface(s, x, y, region):
    p = P[s]
    if s == "qilin":   # 금빛 비늘 (아래로 겹친 반달)
        r = (x + (y // 2 % 2) * 2) % 4
        if y % 2 == 1 and r in (0, 3): return p["dark"]
        if y % 2 == 0 and r in (1, 2): return p["light"]
        return p["base"]
    if s == "azure_dragon":   # 청색 비늘, 아래로 갈수록 청록
        r = (x + (y // 2 % 2) * 2) % 4
        top = p["base"] if region != "leg" else mix(p["base"], p["light"], 0.25)
        if y % 2 == 1 and r in (0, 3): return p["dark"]
        if y % 2 == 0 and r == 1: return mix(top, p["light"], 0.6)
        return top
    if s == "black_tortoise":   # 검은 등갑, 금빛 육각 테
        hx = (x + (2 if (y // 4) % 2 else 0)) % 4
        hy = y % 4
        if hy == 0 and hx in (1, 2): return p["trim_d"]
        if hx == 0 and hy in (1, 2, 3): return p["trim_d"]
        return p["light"] if (hx, hy) == (1, 1) else p["base"]
    if s == "vermilion":   # 겹친 깃털: 위는 짙은 빨강, 끝은 주황
        k = y % 3
        col = p["base"] if k == 0 else (mix(p["base"], p["light"], 0.5) if k == 1 else p["light"])
        if (x + y // 3) % 3 == 0: col = shade(col, 0.8)
        return col
    if s == "white_tiger":   # 흰 털에 검은 줄 (승인 그림대로)
        w = (x * 2 + y * 3) % 11
        if w in (0, 1) and (x // 3 + y) % 5 != 0: return STRIPE
        return p["base"] if (x + y) % 5 else p["dark"]

# ---------------------------------------------------------------- 상자 면 좌표
def faces(u, v, w, h, d):
    """마크 상자 UV: 이름 → (x0, y0, 너비, 높이)."""
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h), "front": (u + d, v + d, w, h),
            "left": (u + d + w, v + d, d, h), "back": (u + d + w + d, v + d, w, h)}

HEAD = faces(0, 0, 8, 8, 8); HAT = faces(32, 0, 8, 8, 8)
BODY = faces(16, 16, 8, 12, 4); ARM = faces(40, 16, 4, 12, 4); LEG = faces(0, 16, 4, 12, 4)

def fill(img, rect, fn):
    x0, y0, w, h = rect
    for j in range(h):
        for i in range(w):
            c = fn(i, j, w, h)
            if c is not None: img.putpixel((x0 + i, y0 + j), c)

# ---------------------------------------------------------------- 입은 모습 (humanoid)
def worn(s):
    p = P[s]
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    # 투구 (머리 + 모자 겹)
    for name, r in HEAD.items():
        fill(img, r, lambda i, j, w, h, n=name: helmet_px(s, n, i, j, w, h))
    for name, r in HAT.items():
        fill(img, r, lambda i, j, w, h, n=name: helmet_hat(s, n, i, j, w, h))
    # 몸통 (가슴판)
    for name, r in BODY.items():
        fill(img, r, lambda i, j, w, h, n=name, r=r: chest_px(s, n, i, j, w, h, r))
    # 팔 (어깨·팔뚝)
    for name, r in ARM.items():
        fill(img, r, lambda i, j, w, h, n=name, r=r: arm_px(s, n, i, j, w, h, r))
    # 장화 (다리 아래 다섯 줄)
    for name, r in LEG.items():
        fill(img, r, lambda i, j, w, h, n=name, r=r: boot_px(s, n, i, j, w, h, r))
    return img

def worn_legs(s):
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    for name, r in BODY.items():
        fill(img, r, lambda i, j, w, h, n=name, r=r: belt_px(s, n, i, j, w, h, r))
    for name, r in LEG.items():
        fill(img, r, lambda i, j, w, h, n=name, r=r: leg_px(s, n, i, j, w, h, r))
    return img

def helmet_px(s, n, i, j, w, h):
    p = P[s]
    if n == "bottom": return None
    if n == "top":
        if s == "white_tiger": return STRIPE if (i + j) % 4 == 0 and 1 <= i <= 6 else p["base"]
        if s == "black_tortoise": return p["trim_d"] if i in (0, 7) or j in (0, 7) or (i == 3 or i == 4) else p["base"]
        return p["trim"] if i in (0, 7) or j in (0, 7) else surface(s, i + 8, j, "head")
    if n == "front":
        # 얼굴 구멍: 눈 줄과 그 아래 (2..6, 3..7)
        if 2 <= i <= 5 and 3 <= j <= 7: return None
        if s == "white_tiger":
            if j <= 2:   # 호랑이 이마: 王 자 대신 줄 셋
                if j == 0 and i in (2, 5): return STRIPE
                if j == 1 and 2 <= i <= 5: return STRIPE
                return p["base"]
            if i in (1, 6) and j == 3: return p["gem"]   # 노란 눈
            if (i in (0, 7)) and j >= 3: return p["trim"]
            return STRIPE if (i in (1, 6) and j == 5) else p["base"]
        if j == 0: return p["trim"]
        if j in (1, 2):
            if i in (3, 4): return p["gem"] if j == 1 else p["gem_d"]
            return p["trim"] if j == 2 else surface(s, i, j, "head")
        if i in (0, 7) or i in (1, 6): return p["trim"] if j in (3, 7) or i in (1, 6) else surface(s, i, j, "head")
        return p["trim"]
    if n == "back":
        if s == "qilin": return p["trim"] if j >= 2 and (i + j) % 3 else p["trim_d"] if j >= 2 else p["base"]   # 흰 갈기
        if s == "vermilion": return p["light"] if j % 3 == 2 else (p["base"] if j < 4 else p["light"])
        if j == 7: return p["trim"]
        return surface(s, i, j, "head")
    # 옆
    if s == "qilin" and j >= 2: return p["trim"] if (i + j) % 3 else p["trim_d"]
    if j == 7: return p["trim"]
    if j == 0: return p["trim"]
    return surface(s, i + 2, j, "head")

def helmet_hat(s, n, i, j, w, h):
    """겉 겹: 볏·뿔 끝·갈기처럼 머리 밖으로 살짝 도드라지는 것."""
    p = P[s]
    if n == "front" and j == 0 and i in (3, 4):
        return {"qilin": p["gem_l"], "azure_dragon": p["gem_l"], "black_tortoise": p["gem"], "vermilion": p["gem"], "white_tiger": None}[s]
    if n == "top":
        if s == "vermilion" and 2 <= i <= 5: return p["light"] if j % 2 else p["base"]   # 볏 자리
        if s == "black_tortoise" and i in (3, 4): return p["gem_d"]                       # 뱀 몸
        if s == "white_tiger" and j <= 1 and i in (0, 1, 6, 7): return p["base"]         # 귀
    if n in ("left", "right"):
        if s == "azure_dragon" and j in (1, 2) and i in (2, 3, 4): return p["trim"]      # 뿔 뿌리
        if s == "qilin" and j in (0, 1) and i in (2, 3, 4): return p["base"]             # 가지 뿔 뿌리
    return None

def chest_px(s, n, i, j, w, h, r):
    p = P[s]
    x, y = r[0] + i, r[1] + j
    if n in ("top", "bottom"): return p["trim"] if n == "top" else None
    if n == "front":
        if j == 0: return p["trim"]
        if j in (8, 9): # 허리띠
            if i in (3, 4):
                return p["gem"] if j == 8 else p["gem_d"]
            return p["trim"] if j == 8 else p["trim_d"]
        # 가슴 가운데 보석·장식
        if j in (2, 3) and i in (3, 4):
            if s == "black_tortoise": return p["trim"]
            return p["gem"] if j == 2 else p["gem_d"]
        if j in (1, 4) and i in (3, 4) and s != "white_tiger": return p["trim"]
        if s == "black_tortoise" and 2 <= j <= 6:
            return surface(s, x, y, "body")
        if s == "white_tiger" and j >= 10: return p["cloth"] if (i + j) % 3 else p["dark"]
        if j >= 10:   # 앞자락
            if s == "qilin": return p["cloth"] if 2 <= i <= 5 else surface(s, x, y, "body")
            if s == "vermilion": return p["light"] if (i + j) % 2 else p["base"]
            return p["trim"] if i in (0, 7) else p["cloth"]
        if i in (0, 7): return p["trim"] if s in ("qilin", "azure_dragon") else surface(s, x, y, "body")
        return surface(s, x, y, "body")
    if n == "back":
        if j in (8, 9): return p["trim"] if j == 8 else p["trim_d"]
        if j == 0: return p["trim"]
        return surface(s, x, y, "body")
    # 옆
    if j in (8, 9): return p["trim"] if j == 8 else p["trim_d"]
    return surface(s, x, y, "body")

def arm_px(s, n, i, j, w, h, r):
    p = P[s]
    x, y = r[0] + i, r[1] + j
    if n == "bottom": return None
    if n == "top": return shoulder(s, i, j, True)
    if j <= 3: return shoulder(s, i, j, False)           # 어깨 보호대
    if j in (4,): return p["trim"]
    if j in (8, 9) and n != "left": return p["trim"] if j == 8 else p["trim_d"]   # 팔찌
    if j >= 10: return p["trim_d"] if s != "white_tiger" else p["dark"]
    if s == "qilin" and n in ("front", "right") and 5 <= j <= 7:   # 흰 구름무늬 팔뚝
        return p["trim"] if (i + j) % 3 else p["trim_d"]
    return surface(s, x, y, "arm")

def shoulder(s, i, j, top):
    p = P[s]
    if s == "qilin": return p["trim"] if (i + j) % 3 else p["base"]          # 구름 어깨
    if s == "azure_dragon": return p["gem"] if (i, j) in ((1, 1), (2, 1)) else (p["trim"] if j == 3 or top and i in (0, 3) else p["base"])   # 용머리 어깨
    if s == "black_tortoise": return p["trim"] if j == 3 or (i + j) % 4 == 0 else p["base"]
    if s == "vermilion": return p["light"] if j % 2 else p["base"]              # 깃털 어깨
    if s == "white_tiger": return p["light"] if (i + j) % 2 else p["base"]      # 흰 털
    return p["base"]

def boot_px(s, n, i, j, w, h, r):
    p = P[s]
    if n == "top": return None
    if n == "bottom": return p["trim_d"]
    if j < 7: return None
    if j == 7: return p["trim"]
    if j == 11: return p["trim_d"]
    if n == "front" and j in (8, 9) and i in (1, 2):
        return {"qilin": p["trim"], "azure_dragon": p["gem"], "black_tortoise": p["gem"], "vermilion": p["gem"], "white_tiger": STRIPE}[s]
    if s == "qilin": return p["trim"] if (i + j) % 3 else p["base"]
    return surface(s, r[0] + i, r[1] + j, "leg")

def belt_px(s, n, i, j, w, h, r):
    p = P[s]
    if n in ("top", "bottom"): return None
    if j < 8: return None
    if j in (8, 9):
        if n == "front" and i in (3, 4):
            if s == "black_tortoise": return p["gem"]
            return p["gem"] if j == 8 else p["gem_d"]
        return p["trim"] if j == 8 else p["trim_d"]
    if n == "front":   # 허리 아래 앞자락
        if s == "qilin": return p["cloth"] if 2 <= i <= 5 else surface(s, r[0] + i, r[1] + j, "body")
        if s == "white_tiger": return p["base"] if 2 <= i <= 5 else surface(s, r[0] + i, r[1] + j, "body")
        if s == "black_tortoise": return p["gem_d"] if i in (2, 5) else p["base"]
        return p["cloth"] if 2 <= i <= 5 else surface(s, r[0] + i, r[1] + j, "body")
    return surface(s, r[0] + i, r[1] + j, "body")

def leg_px(s, n, i, j, w, h, r):
    p = P[s]
    if n == "top": return p["trim"]
    if n == "bottom": return None
    if j == 0: return p["trim"]
    if j in (4, 5):   # 무릎 보호대
        if s == "qilin": return p["trim"] if (i + j) % 3 else p["base"]
        if n == "front" and i in (1, 2): return p["gem"] if s not in ("white_tiger",) else STRIPE
        return p["trim"]
    if s == "qilin" and n == "front" and 1 <= i <= 2 and j < 4: return p["cloth"]   # 옥색 술
    return surface(s, r[0] + i, r[1] + j, "leg")

# ---------------------------------------------------------------- 아이템 그림 (16×16)
SHAPES = {
    "helmet": ["................", "................", "...##########...", "..############..", "..####....####..",
               "..###......###..", "..###......###..", "..###......###..", "...##......##...", "................",
               "................", "................", "................", "................", "................", "................"],
    "chestplate": ["................", "..####....####..", "..#####..#####..", "..############..", "...##########...",
                   "...##########...", "...##########...", "...##########...", "...##########...", "...##########...",
                   "...##########...", "...##########...", "....########....", "................", "................", "................"],
    "leggings": ["................", "...##########...", "...##########...", "...##########...", "...####..####...",
                 "...####..####...", "...###....###...", "...###....###...", "...###....###...", "...###....###...",
                 "...###....###...", "...###....###...", "...###....###...", "................", "................", "................"],
    "boots": ["................", "................", "................", "................", "................",
              "................", "...###....###...", "...###....###...", "...###....###...", "...###....###...",
              "..####....####..", "..####....####..", "..####....####..", "................", "................", "................"],
}

def icon(s, piece):
    p = P[s]
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    g = SHAPES[piece]
    def inside(x, y): return 0 <= x < 16 and 0 <= y < 16 and g[y][x] == "#"
    for y in range(16):
        for x in range(16):
            if not inside(x, y): continue
            edge = not (inside(x - 1, y) and inside(x + 1, y) and inside(x, y - 1) and inside(x, y + 1))
            c = surface(s, x * 2, y * 2, "icon")
            if edge: c = p["trim_d"] if not inside(x, y - 1) or not inside(x - 1, y) else shade(p["trim"], 0.9)
            img.putpixel((x, y), c)
    # 부위마다 보석·띠
    gem = lambda x, y, c=None: img.putpixel((x, y), c or p["gem"])
    if piece == "helmet":
        gem(7, 3); gem(8, 3); gem(7, 4, p["gem_d"]); gem(8, 4, p["gem_d"])
        if s == "qilin":
            for (x, y) in ((3, 0), (3, 1), (4, 1), (2, 0), (12, 0), (12, 1), (11, 1), (13, 0)): img.putpixel((x, y), p["base"])
        if s == "azure_dragon":
            for (x, y) in ((3, 1), (2, 0), (12, 1), (13, 0)): img.putpixel((x, y), p["trim"])
        if s == "vermilion":
            for (x, y) in ((7, 1), (8, 1), (8, 0), (9, 0), (7, 2), (8, 2)): img.putpixel((x, y), p["light"] if y else p["base"])
        if s == "black_tortoise":
            for (x, y) in ((6, 1), (7, 1), (8, 1), (9, 0), (10, 0)): img.putpixel((x, y), p["gem_d"])
            img.putpixel((10, 0), p["gem"])
        if s == "white_tiger":
            for (x, y) in ((3, 1), (3, 2), (12, 1), (12, 2)): img.putpixel((x, y), p["base"])
            for (x, y) in ((5, 4), (10, 4)): img.putpixel((x, y), p["gem"])
    if piece == "chestplate":
        for x in range(3, 13): img.putpixel((x, 9), p["trim"])
        gem(7, 9); gem(8, 9); gem(7, 5); gem(8, 5); gem(7, 6, p["gem_d"]); gem(8, 6, p["gem_d"])
    if piece == "leggings":
        for x in range(3, 13): img.putpixel((x, 1), p["trim"])
        gem(7, 1); gem(8, 1)
        for x in (4, 11): img.putpixel((x, 8), p["trim"])
    if piece == "boots":
        for x in (3, 4, 5, 10, 11, 12): img.putpixel((x, 6), p["trim"])
        gem(4, 8); gem(11, 8)
    return img

# ---------------------------------------------------------------- 무기 (32×32, 손에 든 그림)
def px(img, x, y, c):
    if 0 <= x < img.width and 0 <= y < img.height: img.putpixel((x, y), c)

def diag(img, x0, y0, n, fn):
    """왼쪽 아래 → 오른쪽 위 대각선 자루. fn(k, side) → 색 (side -1 아래쪽 테, 0 가운데, 1 위쪽 테)."""
    for k in range(n):
        x, y = x0 + k, y0 - k
        for side in (-1, 0, 1):
            c = fn(k, side)
            if c: px(img, x + (side if side > 0 else 0), y + (1 if side < 0 else 0), c)

def outline(img, col=(30, 24, 30, 255)):
    src = img.copy()
    for y in range(img.height):
        for x in range(img.width):
            if src.getpixel((x, y))[3]: continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                xx, yy = x + dx, y + dy
                if 0 <= xx < img.width and 0 <= yy < img.height and src.getpixel((xx, yy))[3] and src.getpixel((xx, yy))[:3] != col[:3]:
                    img.putpixel((x, y), col); break
    return img

def disc(img, cx, cy, r, fn):
    for y in range(int(cy - r - 1), int(cy + r + 2)):
        for x in range(int(cx - r - 1), int(cx + r + 2)):
            if (x - cx) ** 2 + (y - cy) ** 2 <= r * r: px(img, x, y, fn(x, y))

def qilin_staff():
    p = P["qilin"]; img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    # 자루: 상아색 + 금 고리 + 옥 마디
    def shaft(k, side):
        if k in (6, 7, 14, 15): return p["gem"] if side == 0 else p["base"]
        if k in (3, 11, 18): return p["base"]
        if side == 0: return p["trim"]
        return p["trim_d"] if side < 0 else C("ffffff")
    diag(img, 2, 29, 20, shaft)
    px(img, 1, 30, p["base"]); px(img, 2, 30, p["gem"]); px(img, 1, 29, p["base"])
    # 머리: 금빛 가지 뿔 둘이 옥 보주를 감쌈
    cx, cy = 24, 7
    disc(img, cx, cy, 2.4, lambda x, y: p["gem_l"] if (x - cx) + (y - cy) < -1 else (p["gem"] if (x - cx) + (y - cy) < 1.5 else p["gem_d"]))
    for (x, y) in ((20, 11), (19, 10), (18, 9), (18, 8), (17, 7), (18, 6), (17, 5), (19, 7), (20, 5), (19, 4),
                   (21, 12), (22, 12), (24, 11), (26, 10), (27, 9), (28, 8), (29, 7), (30, 6), (29, 5), (28, 4), (30, 4), (27, 6), (28, 3),
                   (21, 3), (22, 2), (23, 3), (25, 2), (26, 3), (24, 1)):
        px(img, x, y, p["base"] if (x + y) % 3 else p["light"])
    for (x, y) in ((21, 10), (22, 10), (26, 11), (25, 11)): px(img, x, y, p["trim"])   # 구름
    px(img, 19, 12, p["gem"]); px(img, 19, 13, p["gem_d"]); px(img, 27, 12, p["gem"]); px(img, 27, 13, p["gem_d"])   # 옥 술
    return outline(img)

def dragon_spear():
    p = P["azure_dragon"]; img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    def shaft(k, side):
        if k in (10, 11): return p["gem"] if side == 0 else p["trim"]
        if side == 0: return p["base"] if k % 2 else p["dark"]
        return p["dark"] if side < 0 else p["light"]
    diag(img, 2, 29, 21, shaft)
    for (x, y) in ((1, 30), (0, 31), (2, 30), (1, 31)): px(img, x, y, p["trim"])
    # 창날: 은빛 테에 청록 속
    for k in range(7):
        x, y = 22 + k, 9 - k
        px(img, x, y, p["gem"]); px(img, x + 1, y, p["trim"]); px(img, x, y - 1, p["trim"])
        if k < 5: px(img, x + 1, y - 1, p["gem_l"])
    px(img, 30, 1, p["trim"]); px(img, 31, 0, p["trim"])
    for (x, y) in ((20, 9), (21, 8), (22, 11), (23, 12), (19, 10), (24, 13)): px(img, x, y, p["trim"])   # 창 날개
    # 자루를 감은 청룡 (몸·머리)
    for k, (x, y) in enumerate(((10, 22), (11, 20), (13, 20), (14, 18), (16, 18), (17, 16), (19, 16), (20, 14))):
        px(img, x, y, p["light"] if k % 2 else p["base"]); px(img, x, y + 1, p["dark"])
    for (x, y, c) in ((21, 13, p["light"]), (22, 13, p["light"]), (22, 12, p["base"]), (23, 13, p["trim"]), (21, 12, p["gem_l"]), (20, 12, p["trim"])):
        px(img, x, y, c)
    for (x, y) in ((9, 18), (8, 18), (25, 16), (26, 16), (26, 15)): px(img, x, y, C("e6e8ee"))   # 구름
    return outline(img)

def tortoise_hammer():
    p = P["black_tortoise"]; img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    def shaft(k, side):
        if k in (0, 1): return p["trim"] if side == 0 else p["base"]
        if k in (5, 9): return p["gem"] if side == 0 else p["trim"]
        if side == 0: return p["light"]
        return p["dark"] if side < 0 else p["base"]
    diag(img, 4, 28, 16, shaft)
    # 머리: 등갑 둘이 기울어진 채 (가운데 금빛 고리)
    cx, cy = 22, 9
    for a in range(-7, 8):
        for b in range(-4, 5):
            x = cx + (a - b) * 0.7; y = cy - (a + b) * 0.7
            xi, yi = int(round(x)), int(round(y))
            hx, hy = (a + 20) % 4, (b + 20) % 4
            c = p["trim_d"] if (hx == 0 or hy == 0) else (p["light"] if (hx, hy) == (1, 1) else p["base"])
            if abs(a) <= 1: c = p["trim"] if abs(b) >= 3 else (p["gem"] if b == 0 else p["trim_d"])
            if abs(b) == 4 or abs(a) == 7: c = p["trim"]
            px(img, xi, yi, c)
    # 자루를 감은 뱀
    for k, (x, y) in enumerate(((9, 23), (11, 22), (12, 20), (14, 19), (15, 17), (17, 16))):
        px(img, x, y, p["gem_d"] if k % 2 else p["gem"])
    for (x, y, c) in ((19, 3, p["gem_d"]), (20, 2, p["gem"]), (21, 2, p["gem"]), (22, 2, p["gem_l"]), (23, 3, p["gem"])): px(img, x, y, c)
    return outline(img)

def vermilion_bow(stage=None):
    p = P["vermilion"]; img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    pull = {None: 0, 0: 1, 1: 2, 2: 3}[stage]
    # 활대: 오른쪽 아래 → 왼쪽 위로 굽은 깃털 활 (바닐라처럼 대각선)
    pts = []
    for t in range(0, 41):
        u = t / 40.0
        x = 3 + 26 * u; y = 28 - 26 * u
        bend = math.sin(u * math.pi) * (7 + pull * 0.6)
        x -= bend * 0.7; y -= bend * 0.7
        pts.append((x, y, u))
    for x, y, u in pts:
        xi, yi = int(round(x)), int(round(y))
        c = p["trim"] if abs(u - 0.5) < 0.06 else (p["base"] if (int(u * 20)) % 2 else p["dark"])
        px(img, xi, yi, c); px(img, xi + 1, yi, c)
        # 깃털 (바깥쪽으로)
        if 0.12 < u < 0.42 or 0.58 < u < 0.88:
            for d in range(1, 4):
                fx, fy = int(round(x - d * 0.7)), int(round(y - d * 0.7))
                px(img, fx, fy, p["light"] if d == 3 else (p["cloth"] if d == 2 else p["base"]))
    px(img, 16, 16, p["gem"]); px(img, 15, 16, p["trim"]); px(img, 16, 15, p["trim"])
    # 활시위
    sx0, sy0 = pts[0][0], pts[0][1]; sx1, sy1 = pts[-1][0], pts[-1][1]
    mx, my = (sx0 + sx1) / 2 + pull * 1.6, (sy0 + sy1) / 2 + pull * 1.6
    for seg in ((sx0, sy0, mx, my), (mx, my, sx1, sy1)):
        for t in range(0, 31):
            u = t / 30.0; x = seg[0] + (seg[2] - seg[0]) * u; y = seg[1] + (seg[3] - seg[1]) * u
            xi, yi = int(round(x)), int(round(y))
            if img.getpixel((xi, yi))[3] == 0: px(img, xi, yi, C("e8d8a8"))
    if pull:   # 걸린 화살
        for k in range(10 + pull):
            x, y = int(round(mx)) - k, int(round(my)) - k
            px(img, x, y, p["dark"] if k > 2 else p["light"])
        hx, hy = int(round(mx)) - 10 - pull, int(round(my)) - 10 - pull
        px(img, hx, hy, p["gem"]); px(img, hx - 1, hy - 1, p["trim"])
    return outline(img)

def tiger_greatsword():
    p = P["white_tiger"]; img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    # 칼날 (넓게): 대각선 따라 너비 5, 검은 줄
    for k in range(20):
        cx, cy = 9 + k, 22 - k
        for w in range(-2, 3):
            x, y = cx + (w if w > 0 else 0), cy + (-w if w < 0 else 0)
            x2, y2 = cx + w * 0.5, cy + w * 0.5
            xi, yi = int(round(cx + w * 0.5)), int(round(cy + w * 0.5))
            edge = abs(w) == 2
            c = C("c8ccd8") if edge else (STRIPE if (k % 5 in (1, 2) and w in (-1, 0)) or (k % 5 == 3 and w == 1) else p["base"])
            px(img, xi, yi, c)
            px(img, xi + 1, yi, c) if w == 2 else None
    px(img, 29, 2, C("c8ccd8")); px(img, 30, 1, C("e8ecf4"))
    # 코등이: 은회색 + 호랑이 얼굴
    for k in range(-5, 6):
        px(img, 8 + k, 22 + k, p["trim"]); px(img, 9 + k, 22 + k, p["trim_d"])
    for (x, y, c) in ((8, 21, p["base"]), (9, 21, p["base"]), (8, 22, p["gem"]), (10, 22, p["gem"]), (9, 23, p["base"]), (9, 22, STRIPE)):
        px(img, x, y, c)
    # 자루 + 흰 술
    for k in range(5):
        px(img, 6 - k, 25 + k, STRIPE if k % 2 else C("3a3a44")); px(img, 7 - k, 25 + k, C("2a2a30"))
    px(img, 2, 29, p["gem"]); px(img, 1, 30, p["base"]); px(img, 0, 31, p["base"]); px(img, 1, 31, p["dark"]); px(img, 0, 30, p["dark"])
    return outline(img)

WEAPONS = {"qilin_staff": qilin_staff, "azure_dragon_spear": dragon_spear, "black_tortoise_hammer": tortoise_hammer,
           "vermilion_bow": vermilion_bow, "white_tiger_greatsword": tiger_greatsword}

# ---------------------------------------------------------------- 미리보기 (앞·뒤, 플레이어 상자에 입힘)
def preview(path):
    S = 9
    skin = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    sk = C("6a5040")
    for y in range(64):
        for x in range(64): skin.putpixel((x, y), sk)
    def part(img, face_rect, dx, dy, dst, scale_out=0, flip=False):
        x0, y0, w, h = face_rect
        f = img.crop((x0, y0, x0 + w, y0 + h))
        if flip: f = f.transpose(Image.FLIP_LEFT_RIGHT)
        f = f.resize((w * S + scale_out * 2, h * S + scale_out * 2), Image.NEAREST)
        dst.alpha_composite(f, (dx - scale_out, dy - scale_out))
    cols = []
    for s in SETS:
        up, lo = worn(s), worn_legs(s)
        panel = Image.new("RGBA", (40 * S, 36 * S), (200, 196, 192, 255))
        for k, view in enumerate(("front", "back")):
            ox = 4 * S + k * 18 * S; oy = 2 * S
            base = Image.new("RGBA", panel.size, (0, 0, 0, 0))
            # 몸 (피부)
            for (fx, fy, w, h) in ((ox + 4 * S, oy, 8, 8), (ox + 4 * S, oy + 8 * S, 8, 12), (ox, oy + 8 * S, 4, 12), (ox + 12 * S, oy + 8 * S, 4, 12),
                                   (ox + 4 * S, oy + 20 * S, 4, 12), (ox + 8 * S, oy + 20 * S, 4, 12)):
                ImageDraw.Draw(base).rectangle((fx, fy, fx + w * S - 1, fy + h * S - 1), fill=sk)
            # 다리 겹 → 위 겹 순서 (바닐라처럼)
            fl = view == "back"
            part(lo, BODY[view], ox + 4 * S, oy + 8 * S, base, 3)
            for side, lx in ((0, ox + 4 * S), (1, ox + 8 * S)):
                part(lo, LEG[view], lx, oy + 20 * S, base, 3, flip=side == 1)
            part(up, LEG[view], ox + 4 * S, oy + 20 * S, base, 6)
            part(up, LEG[view], ox + 8 * S, oy + 20 * S, base, 6, flip=True)
            part(up, BODY[view], ox + 4 * S, oy + 8 * S, base, 6)
            part(up, ARM[view], ox, oy + 8 * S, base, 6)
            part(up, ARM[view], ox + 12 * S, oy + 8 * S, base, 6, flip=True)
            part(up, HEAD[view], ox + 4 * S, oy, base, 6)
            part(up, HAT[view], ox + 4 * S, oy, base, 9)
            panel.alpha_composite(base)
        cols.append(panel)
    # 아이콘 줄 + 무기 줄
    W = sum(c.width for c in cols)
    out = Image.new("RGBA", (W, cols[0].height + 6 * 16 + 4 * 64), (200, 196, 192, 255))
    x = 0
    for s, c in zip(SETS, cols):
        out.alpha_composite(c, (x, 0))
        for k, piece in enumerate(("helmet", "chestplate", "leggings", "boots")):
            out.alpha_composite(icon(s, piece).resize((64, 64), Image.NEAREST), (x + 20 + k * 80, c.height + 8))
        x += c.width
    for k, (name, fn) in enumerate(WEAPONS.items()):
        out.alpha_composite(fn().resize((192, 192), Image.NEAREST), (k * 40 * S + 80, cols[0].height + 100))
    for k in range(3):
        out.alpha_composite(vermilion_bow(k).resize((96, 96), Image.NEAREST), (3 * 40 * S + 280, cols[0].height + 100 + k * 100))
    out.save(path)

# 청룡 마법사 로브 아이콘 (사용자 그림 2026-12-11). 글자: B 파랑 D 짙은 파랑 S 은 T 옥빛 L 옥빛 밝게 K 얼굴 그늘 G 보석 O 테두리
ROBE_ICONS = {
    "helmet": ["................", "..S........S....", "..S........S....", "...S..TT..S.....", "...SBBTTBBS.....", "..TBBBBGBBBBT...",
               ".TBSSSSSSSSBBT..", ".TBSKKKKKKSBBT..", ".TBSKKKKKKSBBT..", "..BSKKKKKKSBB...", "..BSKKKKKKSBB...", "..BSSKKKKSSBB...",
               "...BBSSSSBBB....", "....BBBBBBB.....", "................", "................"],
    "chestplate": ["................", "..BBBSS..SSBBB..", ".BBBBBSTTSBBBBB.", ".BBBBBBSSBBBBBB.", ".BBB.BTSSTB.BBB.", ".BBB.BTLLTB.BBB.",
                   ".BBB.BTTTTB.BBB.", "BBBS.BTLLTB.SBBB", "BBBS.SSSGSS.SBBB", "SSSS.BTTTTB.SSSS", "TT...BTLLTB...TT", ".....BTTTTB.....",
                   ".....BSTTSB.....", ".....SSSSSS.....", "................", "................"],
    "leggings": ["................", "...SSSSSSSSSS...", "...BBBTTTTBBB...", "...BBBTLLTBBB...", "..BBBBTTTTBBBB..", "..BBBBTLLTBBBB..",
                 "..BBBTTTTTTBBB..", "..BBBTLLLLTBBB..", ".BBBBB....BBBBB.", ".BBSBB....BBSBB.", ".BBBBB....BBBBB.", ".BBBBBB..BBBBBB.",
                 "SSSSSSS..SSSSSSS", "................", "................", "................"],
    "boots": ["................", "................", "................", "................", "..BBBB....BBBB..", "..BBBB....BBBB..",
              "..SSSS....SSSS..", "..DDDD....DDDD..", "..DDDD....DDDD..", ".DDDDD...DDDDD..", "SSSSSD..SSSSSD..", "DDDDDD..DDDDDD..",
              "................", "................", "................", "................"],
}

def robe_icon(piece):
    p = P["azure_dragon"]
    col = {"B": C("2456c8"), "D": C("163a8c"), "S": C("dfe4ec"), "T": C("3fe0c8"), "L": C("c0fff4"), "K": C("101830"), "G": C("3fe0c8")}
    rows = ROBE_ICONS[piece]
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch in col: img.putpixel((x, y), col[ch])
    src = img.copy()   # 어두운 테두리
    for y in range(16):
        for x in range(16):
            if src.getpixel((x, y))[3]: continue
            if any(0 <= x + dx < 16 and 0 <= y + dy < 16 and src.getpixel((x + dx, y + dy))[3] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                img.putpixel((x, y), C("0e1a40"))
    return img

# 현무 중갑전사 아이콘 (사용자 그림 2026-12-11). K 검은 쇠 N 짙은 쇠 Y 청동 G 옥빛 E 옥 눈 틈
PLATE_ICONS = {
    "helmet": ["......KK........", ".....KGK........", "......KKK.......", "....KKKKKK......", "...YYYYYYYYY....", "...YKKKKKKKY....",
               "...YYYYYYYYY....", "...YEEEYEEEY....", "...YYYYYYYYY....", "...YKKKYKKKY....", "...YKKKYKKKY....", "...YKKKYKKKY....",
               "...YYYYYYYYY....", "................", "................", "................"],
    "chestplate": ["................", ".YYYY.YYY.YYYY..", "YKKKKYKKKYKKKKY.", "YKGKKYGGGYKKGKY.", "YYYYYYGKGYYYYYY.", ".YKY.YGKGY.YKY..",
                   ".YKY.YGKGY.YKY..", ".YKY.YGGGY.YKY..", ".YYY.YYYYY.YYY..", ".KKK.YKYKY.KKK..", ".YYY.YYYYY.YYY..", ".....YKKKY......",
                   ".....YYYYY......", "................", "................", "................"],
    "leggings": ["................", "..YYYYYYYYYY....", "..YKKKYYKKKY....", "..YYYY..YYYY....", "..YKKY..YKKY....", "..KKKK..KKKK....",
                 "..YYYY..YYYY....", "..YKGY..YKGY....", "..YYYY..YYYY....", "..KKKK..KKKK....", "..KKKK..KKKK....", "..NNNN..NNNN....",
                 "................", "................", "................", "................"],
    "boots": ["................", "................", "................", "................", "................", "..KKKK....KKKK..",
              "..KKKK....KKKK..", "..YYYY....YYYY..", "..KKGK....KKGK..", ".KKKKK...KKKKK..", "YYYYYY..YYYYYY..", "YYYYYY..YYYYYY..",
              "................", "................", "................", "................"],
}

def plate_icon(piece):
    col = {"K": C("2e2c38"), "N": C("1a1920"), "Y": C("c8a860"), "G": C("38c0a0"), "E": C("6ff0d0")}
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(PLATE_ICONS[piece]):
        for x, ch in enumerate(r):
            if ch in col: img.putpixel((x, y), col[ch])
    src = img.copy()
    for y in range(16):
        for x in range(16):
            if src.getpixel((x, y))[3]: continue
            if any(0 <= x + dx < 16 and 0 <= y + dy < 16 and src.getpixel((x + dx, y + dy))[3] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                img.putpixel((x, y), C("0c0b10"))
    return img

# 주작 궁수 아이콘 (사용자 그림 2026-12-11). R 진홍 D 짙은 진홍 F 빨강 깃 O 주황 깃 Y 금 G 홍옥 L 가죽
ARCHER_ICONS = {
    "helmet": [".....O.O.O......", "....OFOFOFO.....", "....FFFFFFF.....", "....FFFFFFF.....", "...RRRRRRRRR....", "...RRRRRRRRR....",
               "...YYYYGYYYY....", "...YY.YYY.YY....", "................", "................", "................", "................",
               "................", "................", "................", "................"],
    "chestplate": ["................", ".OF.RRYYYRR.FO..", "OFFRRRRRRRLRFFO.", "OF.RRRYRRLRR.FO.", "...RRYYYLRRR....", "...RRRYLRRRR....",
                   "...RRRLYRRRR....", "...RRLRRRRRR....", "...LLLYGYLLL....", "...FRFRRRFRF....", "...FOFOROFOF....", "...O.O...O.O....",
                   "................", "................", "................", "................"],
    "leggings": ["................", "...LLLYYLLLL....", "...FFRRRRFF.....", "..FOFRRRRFOF....", "..O.RRR.RRR.O...", "....RRR.RRR.....",
                 "....RRR.RRR.....", "....RRR.RRR.....", "....RRR.RRR.....", "....DDD.DDD.....", "................", "................",
                 "................", "................", "................", "................"],
    "boots": ["................", "................", "................", "................", "..YYYY....YYYY..", "..RGRR....RGRR..",
              "..RRRR....RRRR..", "..RRRR....RRRR..", ".RRRRR...RRRRR..", "YYYYYY..YYYYYY..", "................", "................",
              "................", "................", "................", "................"],
}

def archer_icon(piece):
    col = {"R": C("8e1f2a"), "D": C("5e121c"), "F": C("d0302a"), "O": C("ff8a2a"), "Y": C("f0c040"), "G": C("ff3a2a"), "L": C("5a2c1e")}
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(ARCHER_ICONS[piece]):
        for x, ch in enumerate(r):
            if ch in col: img.putpixel((x, y), col[ch])
    src = img.copy()
    for y in range(16):
        for x in range(16):
            if src.getpixel((x, y))[3]: continue
            if any(0 <= x + dx < 16 and 0 <= y + dy < 16 and src.getpixel((x + dx, y + dy))[3] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                img.putpixel((x, y), C("2a0a0e"))
    return img

# 백호 무투가 아이콘 (사용자 그림 2026-12-11). W 흰 도복 S 그늘 K 검정 P 분홍 Y 금 M 은 F 털
GI_ICONS = {
    "helmet": ["................", "...WW......WW...", "...WPW....WPW...", "..WWWWWWWWWWWW..", "..WKKWWYYWWKKW..", "..WWWKWYYWKWWW..",
               "..KWWWWWWWWWWK..", "................", "................", "................", "................", "................",
               "................", "................", "................", "................"],
    "chestplate": ["................", ".MMFFFFFFFFFMM..", "MMMWKWWWWKWWMMM.", "MMWWWKWWKWWWWMM.", ".WWWWWKKWWWWWW..", ".WWW.WWKWWW.WWW.",
                   ".KKK.WKWWWW.KKK.", ".WWW.WWWWWW.WWW.", ".....KKKKKK.....", ".....WWKKWW.....", ".....WWKKWW.....", ".....WSWWSW.....",
                   "................", "................", "................", "................"],
    "leggings": ["................", "...WWWWWWWWWW...", "...KKKKKKKKKK...", "...KKKK..KKKK...", "...KKKK..KKKK...", "...MMMK..KMMM...",
                 "...MMMK..KMMM...", "...KKKK..KKKK...", "...KKKK..KKKK...", "...KKKK..KKKK...", "................", "................",
                 "................", "................", "................", "................"],
    "boots": ["................", "................", "................", "................", "..WWWW....WWWW..", "..WWWW....WWWW..",
              "..SSSS....SSSS..", "..WWWW....WWWW..", ".KKKKK...KKKKK..", "WKKKKK..WKKKKK..", "................", "................",
              "................", "................", "................", "................"],
}

def gi_icon(piece):
    col = {"W": C("f4f3ef"), "S": C("c4c1b8"), "K": C("1c1c22"), "P": C("e8a0a0"), "Y": C("e8c030"), "M": C("b4b9c4"), "F": C("ffffff")}
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(GI_ICONS[piece]):
        for x, ch in enumerate(r):
            if ch in col: img.putpixel((x, y), col[ch])
    src = img.copy()
    for y in range(16):
        for x in range(16):
            if src.getpixel((x, y))[3]: continue
            if any(0 <= x + dx < 16 and 0 <= y + dy < 16 and src.getpixel((x + dx, y + dy))[3] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                img.putpixel((x, y), C("3a3a40"))
    return img

# ---------------------------------------------------------------- 저장
def save():
    """갑주 아이템 그림만 (입은 모습은 tools/beast_armor3d.py, 무기는 tools/beast_weapon3d.py)."""
    T = os.path.join(A, "textures")
    for s in SETS:
        for piece in ("helmet", "chestplate", "leggings", "boots"):
            (robe_icon(piece) if s == "azure_dragon" else plate_icon(piece) if s == "black_tortoise" else archer_icon(piece) if s == "vermilion" else gi_icon(piece)).save(os.path.join(T, "item", f"{s}_guard_{piece}.png"))

if __name__ == "__main__":
    save()
    if len(sys.argv) > 1: preview(sys.argv[1])
