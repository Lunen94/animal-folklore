# 불사조 텍스처 (128x64): 평소 / 진 각성 두 벌 + 아이템 텍스처.
import math, random, sys
from PIL import Image
out = sys.argv[1]

def faces(u, v, w, h, d):
    return {"top": (u+d, v, w, d), "bottom": (u+d+w, v, w, d), "right": (u, v+d, d, h),
            "front": (u+d, v+d, w, h), "left": (u+d+w, v+d, d, h), "back": (u+2*d+w, v+d, w, h)}

NORMAL = dict(stops=[(132, 20, 16), (196, 38, 24), (240, 112, 24), (252, 184, 40), (255, 232, 110)],
              belly=(252, 184, 40), white=(255, 250, 214))
AWAKE = dict(stops=[(200, 40, 16), (250, 110, 20), (255, 176, 40), (255, 226, 110), (255, 250, 214)],
             belly=(255, 226, 120), white=(255, 255, 240))
BEAK = (226, 160, 40); EYE = (24, 12, 8)

def build(pal, seed, awakened):
    rnd = random.Random(seed)
    img = Image.new("RGBA", (128, 64), (0, 0, 0, 0))
    def jit(c, a=8): return tuple(max(0, min(255, x + rnd.randint(-a, a))) for x in c) + (255,)
    def px(x, y, c, a=8): img.putpixel((x, y), jit(c, a))
    def grad(t):
        st = pal["stops"]; t = max(0.0, min(0.999, t)) * (len(st) - 1)
        i = int(t); f = t - i; a, b = st[i], st[i + 1]
        return tuple(int(a[k] + (b[k] - a[k]) * f) for k in range(3))
    def feathers(rect, t0, t1, axis="y", flip=False):
        x0, y0, w, h = rect
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h):
                lx, ly = x - x0, y - y0
                n = (ly / max(1, h - 1)) if axis == "y" else (lx / max(1, w - 1))
                if flip: n = 1 - n
                c = grad(t0 + (t1 - t0) * n)
                if (lx + ly * 2) % 5 == 0: c = tuple(max(0, v - 30) for v in c)
                px(x, y, c, 7)
    def fill(rect, c, a=6):
        x0, y0, w, h = rect
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h): px(x, y, c, a)
    def flame(rect, a=6):
        x0, y0, w, h = rect
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h):
                r = rnd.random()
                px(x, y, pal["white"] if r < 0.3 else grad(0.95) if r < 0.75 else grad(0.6), a)

    # 몸통 / 머리 / 부리 / 볏 / 다리
    b = faces(0, 0, 5, 5, 8)
    for k in ("top", "right", "left", "back", "front"): feathers(b[k], 0.15, 0.55)
    fill(b["bottom"], pal["belly"], 10)
    hd = faces(26, 0, 4, 4, 4)
    for r in hd.values(): feathers(r, 0.35, 0.6)
    for k in ("right", "left"):
        x0, y0, w, h = hd[k]; ex = x0 + 1 if k == "right" else x0 + 2
        img.putpixel((ex, y0 + 1), (255, 220, 80, 255)); img.putpixel((ex, y0 + 2), EYE + (255,))
    for r in faces(42, 0, 1, 2, 2).values(): fill(r, BEAK, 10)
    for r in faces(48, 0, 1, 5, 1).values(): feathers(r, 1.0, 0.5)
    for r in faces(52, 0, 1, 4, 1).values(): fill(r, (120, 70, 30), 8)
    for r in faces(56, 0, 2, 1, 2).values(): fill(r, (90, 50, 24), 8)

    # 접은 날개
    w = faces(0, 13, 1, 6, 9)
    for k in ("right", "left", "front", "back"): feathers(w[k], 0.1, 1.0)
    fill(w["top"], grad(0.2), 8); fill(w["bottom"], grad(0.95), 8)

    # 꼬리깃 + 불꽃 뭉치
    t = faces(20, 13, 1, 1, 10)
    for k in ("right", "left"): feathers(t[k], 0.4, 0.95, axis="x")
    for k in ("top", "bottom"): feathers(t[k], 0.4, 0.95)
    fill(t["front"], grad(0.5)); fill(t["back"], grad(0.95))
    for r in faces(42, 13, 2, 2, 3).values(): flame(r)

    # 펼친 날개 판: 위/아래 면은 (열 = 뿌리 -> 끝, 행 = 시위 방향). 옆면(두께 1)은 한 줄 색.
    def wing_plate(u, v, W, D, t0, t1, edge_cut):
        f = faces(u, v, W, 1, D)
        for key in ("top", "bottom"):
            x0, y0, ww, dd = f[key]
            for i in range(ww):
                for j in range(dd):
                    trailing = j if key == "top" else dd - 1 - j      # 0 = 뒤쪽(깃끝) 가장자리
                    span = i / max(1, ww - 1)
                    c = grad(t0 + (t1 - t0) * span + (0.25 if trailing <= 1 else 0.0))
                    # 날개깃 결: 뒤쪽 가장자리로 길게 갈라진 깃
                    if (i % 2 == 0 and trailing <= 2): c = tuple(max(0, v - 35) for v in c)
                    if j == (dd - 1 if key == "top" else 0): c = tuple(max(0, v - 40) for v in c)  # 앞 가장자리 진하게
                    # 뒤쪽 가장자리 톱니 (각성 깃만 깊게)
                    if trailing == 0 and edge_cut and (i % 3 == 1): continue
                    px(x0 + i, y0 + j, c, 6)
        for key in ("right", "left", "front", "back"):
            x0, y0, ww, hh = f[key]
            for i in range(ww):
                for j in range(hh):
                    n = i / max(1, ww - 1) if key in ("front", "back") else 0.5
                    px(x0 + i, y0 + j, grad(t0 + (t1 - t0) * n), 6)
    wing_plate(64, 0, 10, 8, 0.05, 0.6, False)   # 안쪽
    wing_plate(64, 10, 9, 7, 0.55, 0.95, True)   # 바깥쪽

    # 날개 끝 불꽃 깃 (각성): 위/아래 면에 혀처럼 뻗는 불꽃, 옆면은 비운다
    def plume(u, v, W, D):
        f = faces(u, v, W, 1, D)
        for key in ("top", "bottom"):
            x0, y0, ww, dd = f[key]
            for i in range(ww):
                reach = dd - 1 - int(abs(math.sin(i * 1.7 + 0.4)) * 3)   # 뒤로 뻗는 길이
                for j in range(dd):
                    trailing = j if key == "top" else dd - 1 - j
                    front = dd - 1 - trailing
                    if front > reach or i > ww - 1 - (trailing // 3): continue
                    tt = i / max(1, ww - 1)
                    c = pal["white"] if (tt > 0.6 and rnd.random() < 0.5) else grad(0.75 + 0.25 * tt)
                    px(x0 + i, y0 + j, c, 6)
    plume(100, 0, 5, 7)

    # 긴 꼬리깃 (각성)
    lt = faces(0, 30, 1, 1, 14)
    for k in ("right", "left"): feathers(lt[k], 0.45, 1.0, axis="x")
    for k in ("top", "bottom"): feathers(lt[k], 0.45, 1.0)
    fill(lt["front"], grad(0.5)); fill(lt["back"], pal["white"])

    # 불꽃 꼬리 부채 (각성): 끝으로 갈수록 넓어지는 불꽃, 옆면 비움
    fan = faces(32, 30, 6, 1, 12)
    for key in ("top", "bottom"):
        x0, y0, ww, dd = fan[key]
        for i in range(ww):
            for j in range(dd):
                along = (dd - 1 - j) / (dd - 1) if key == "top" else j / (dd - 1)  # 0 = 뿌리, 1 = 끝
                half = 0.8 + along * 2.4
                if abs(i - (ww - 1) / 2) > half: continue
                if along > 0.85 and (i + j) % 2 == 0: continue   # 끝이 불꽃처럼 갈라짐
                c = grad(0.5 + along * 0.5)
                if along > 0.7 and rnd.random() < 0.35: c = pal["white"]
                px(x0 + i, y0 + j, c, 8)
    return img

build(NORMAL, 7310, False).save(f"{out}/textures/entity/phoenix.png")
build(AWAKE, 7311, True).save(f"{out}/textures/entity/phoenix_awakened.png")

# ---- 아이템 텍스처 ----
rnd = random.Random(99)
def jit(c, a=8): return tuple(max(0, min(255, x + rnd.randint(-a, a))) for x in c) + (255,)
def g(t):
    st = NORMAL["stops"]; t = max(0.0, min(0.999, t)) * (len(st) - 1)
    i = int(t); f = t - i; a, b = st[i], st[i + 1]
    return tuple(int(a[k] + (b[k] - a[k]) * f) for k in range(3))

fe = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for x in range(16):
    for y in range(16):
        d = abs(x + y - 16) / math.sqrt(2); sp = (x - y + 12) / 24
        if not (0.0 <= sp <= 1.02): continue
        if abs(x + y - 16) <= 0.5 and sp <= 0.9:
            fe.putpixel((x, y), (120, 64, 24, 255)); continue
        if sp >= 0.15 and d <= 3.0 * math.sin(math.pi * min(1.0, (sp - 0.1) / 0.95)) + 0.3:
            c = g(0.15 + sp * 0.85)
            if (x - y) % 4 == 0: c = tuple(max(0, v - 28) for v in c)
            fe.putpixel((x, y), jit(c, 6))
fe.save(f"{out}/textures/item/phoenix_feather.png")

ash = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for x in range(16):
    for y in range(16):
        dx = (x - 7.5) / 6.5; dy = (y - 11) / 4.0
        if dx * dx + dy * dy <= 1 and y >= 7:
            v = rnd.randint(70, 110); c = (v, v - 4, v - 8)
            if rnd.random() < 0.12: c = (240, 112, 24) if rnd.random() < 0.6 else (255, 232, 110)
            ash.putpixel((x, y), c + (255,))
for (x, y) in ((7, 8), (8, 7), (8, 8), (7, 9), (8, 9)):
    ash.putpixel((x, y), ((252, 184, 40) if (x + y) % 2 else (255, 250, 214)) + (255,))
ash.putpixel((8, 6), (240, 112, 24, 255))
ash.save(f"{out}/textures/item/phoenix_ashes.png")

egg = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for x in range(16):
    for y in range(16):
        dx = (x - 7.5) / 5.6; dy = (y - 8.5) / (7.2 if y < 8.5 else 6.3); d = dx*dx + dy*dy
        if d <= 1:
            c = (132, 20, 16) if d > 0.72 else ((252, 184, 40) if rnd.random() < 0.25 else (196, 38, 24))
            egg.putpixel((x, y), jit(c, 6))
egg.save(f"{out}/textures/item/phoenix_spawn_egg.png")

# 불의 정수: 불꽃 모양 결정 (아래 붉은 심 -> 위로 노랑·흰빛 불꽃)
es = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for y in range(1, 16):
    for x in range(16):
        h = (15 - y) / 14.0                               # 0 아래 ~ 1 위
        half = 5.2 * math.sin(math.pi * min(1.0, h * 1.15 + 0.08)) * (1 - 0.35 * h)
        sway = math.sin(h * 5.0) * 1.2 * h
        dx = x - 7.5 - sway
        if abs(dx) > half: continue
        core = 1 - abs(dx) / max(0.5, half)
        t = 0.25 + h * 0.5 + core * 0.35
        c = (255, 252, 230) if (core > 0.7 and 0.25 < h < 0.7) else g(t)
        if abs(dx) > half - 1.0: c = tuple(max(0, v - 50) for v in g(0.15 + h * 0.4))
        es.putpixel((x, y), jit(c, 5))
for (x, y) in ((3, 4), (12, 3), (13, 9)):
    es.putpixel((x, y), (255, 214, 96, 255))
es.save(f"{out}/textures/item/fire_essence.png")
print("ok")
