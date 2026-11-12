# 불가사리 텍스처 (128x64) + 쇠바늘·팔찌·생성 알
import random, sys
from PIL import Image
out = sys.argv[1]
def faces(u, v, w, h, d):
    return {"top": (u+d, v, w, d), "bottom": (u+d+w, v, w, d), "right": (u, v+d, d, h),
            "front": (u+d, v+d, w, h), "left": (u+d+w, v+d, d, h), "back": (u+2*d+w, v+d, w, h)}
rnd = random.Random(404)
img = Image.new("RGBA", (128, 64), (0, 0, 0, 0))
def px(x, y, c, a=6): img.putpixel((x, y), tuple(max(0, min(255, v + rnd.randint(-a, a))) for v in c) + (255,))
IRON = (112, 116, 124); IRON_D = (72, 74, 82); IRON_L = (168, 172, 180); RUST = (140, 84, 52)
SKIN = (96, 92, 96); STRIPE = (40, 36, 40); LEG = (150, 120, 80); TUSK = (230, 224, 200); EYE = (220, 60, 30)
def bristles(rect):
    x0, y0, w, h = rect
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            lx, ly = x - x0, y - y0
            c = IRON_L if (lx + ly * 2) % 4 == 0 else IRON_D if (lx * 3 + ly) % 5 == 0 else IRON
            if rnd.random() < 0.05: c = RUST
            px(x, y, c, 6)
for r in faces(0, 0, 10, 9, 16).values(): bristles(r)
H = faces(52, 0, 8, 7, 7)
for k, r in H.items(): bristles(r)
x0, y0, w, h = H["front"]
for x in range(x0, x0 + w):
    for y in range(y0 + 2, y0 + h): px(x, y, SKIN, 5)          # 털 없는 얼굴
for dx in (1, 6): px(x0 + dx, y0 + 2, EYE, 0); px(x0 + dx, y0 + 3, (30, 10, 10), 0)   # 작은 무소 눈
for (u, w, h, d) in ((82, 3, 4, 3), (94, 2, 4, 2), (102, 2, 3, 2)):                    # 코끼리 코: 주름
    for r in faces(u, 0, w, h, d).values():
        x0, y0, fw, fh = r
        for x in range(x0, x0 + fw):
            for y in range(y0, y0 + fh): px(x, y, SKIN if (y - y0) % 2 else (78, 74, 80), 4)
for r in faces(110, 0, 1, 1, 3).values():
    x0, y0, fw, fh = r
    for x in range(x0, x0 + fw):
        for y in range(y0, y0 + fh): px(x, y, TUSK, 4)
for r in faces(118, 0, 1, 4, 3).values():
    x0, y0, fw, fh = r
    for x in range(x0, x0 + fw):
        for y in range(y0, y0 + fh): px(x, y, SKIN, 5)
for k, r in faces(0, 25, 4, 9, 4).items():                     # 범 무늬 다리 + 발톱
    x0, y0, fw, fh = r
    for x in range(x0, x0 + fw):
        for y in range(y0, y0 + fh):
            ly = y - y0
            c = STRIPE if ly % 3 == 1 and k != "top" and k != "bottom" else LEG
            if k == "bottom": c = (50, 46, 42)
            px(x, y, c, 6)
for r in faces(16, 25, 2, 8, 2).values():                      # 소 꼬리 + 끝 털
    x0, y0, fw, fh = r
    for x in range(x0, x0 + fw):
        for y in range(y0, y0 + fh): px(x, y, (40, 36, 40) if (y - y0) >= fh - 2 else SKIN, 5)
for r in faces(24, 25, 1, 3, 1).values():                      # 쇠바늘
    x0, y0, fw, fh = r
    for x in range(x0, x0 + fw):
        for y in range(y0, y0 + fh): px(x, y, IRON_L if (y - y0) == 0 else IRON, 4)
img.save(f"{out}/textures/entity/bulgasari.png")

def item(name, fn):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); fn(im); im.save(f"{out}/textures/item/{name}.png"); return im
def put(im, x, y, c): im.putpixel((x, y), c + (255,))
def bristle(im):         # 쇠바늘 다발 (세 가닥)
    for k, (x0, y0) in enumerate(((3, 14), (6, 14), (9, 13))):
        for i in range(10):
            x, y = x0 + i // 2 + k // 2, y0 - i
            if 0 <= x < 16 and 0 <= y < 16: put(im, x, y, IRON_L if i > 7 else IRON if i % 2 else IRON_D)
    for x in range(4, 11): put(im, x, 14, RUST)
def bracelet(im):        # 쇠바늘 팔찌: 고리에 바늘이 돋음
    import math
    for a in range(0, 360, 12):
        r = math.radians(a)
        x, y = int(round(7.5 + math.cos(r) * 5)), int(round(8 + math.sin(r) * 3.5))
        put(im, x, y, IRON if a % 24 else IRON_D)
    for a in range(0, 360, 45):
        r = math.radians(a)
        x, y = int(round(7.5 + math.cos(r) * 7)), int(round(8 + math.sin(r) * 5.5))
        if 0 <= x < 16 and 0 <= y < 16: put(im, x, y, IRON_L)
imgs = [item("iron_bristle", bristle), item("bristle_bracelet", bracelet)]
egg = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for x in range(16):
    for y in range(16):
        dx = (x - 7.5) / 5.6; dy = (y - 8.5) / (7.2 if y < 8.5 else 6.3); d = dx*dx + dy*dy
        if d <= 1:
            c = IRON_D if d > 0.72 else (LEG if rnd.random() < 0.2 else IRON)
            egg.putpixel((x, y), c + (255,))
egg.save(f"{out}/textures/item/bulgasari_spawn_egg.png"); imgs.append(egg)
sheet = Image.new("RGBA", (330, 110), (60, 60, 70, 255))
for i, im in enumerate(imgs):
    t = im.resize((96, 96), Image.NEAREST); sheet.paste(t, (5 + i * 108, 7), t)
sheet.save("/tmp/bulgasari_items.png")
print("ok")
