# 장산범 텍스처 (64x64): 몸은 잿빛 흰 살갗, 겉털은 긴 흰 털 (아래쪽 끝이 들쭉날쭉 투명). 얼굴: 창백, 검게 꺼진 눈, 붉은 입.
import math, random, sys
from PIL import Image
out = sys.argv[1]
rnd = random.Random(2468)
img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
def faces(u, v, w, h, d):
    return {"top": (u+d, v, w, d), "bottom": (u+d+w, v, w, d), "right": (u, v+d, d, h),
            "front": (u+d, v+d, w, h), "left": (u+d+w, v+d, d, h), "back": (u+2*d+w, v+d, w, h)}
def jit(c, a=6): return tuple(max(0, min(255, x + rnd.randint(-a, a))) for x in c) + (255,)
def px(x, y, c, a=6): img.putpixel((x, y), jit(c, a))
HAIR = (236, 234, 228); HAIR_D = (196, 194, 188); SKIN = (170, 168, 164); SKIN_D = (130, 128, 126)
def fill(rect, fn):
    x0, y0, w, h = rect
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            c = fn(x - x0, y - y0, w, h)
            if c is not None: px(x, y, c)
def hair(x, y, w, h):
    strand = HAIR if (x * 3 + y // 3) % 4 else HAIR_D
    return strand
def hair_side(x, y, w, h):
    # 옆면: 아래로 갈수록 가닥이 갈라져 끝이 들쭉날쭉 (투명)
    cut = h - 1 - ((x * 7 + 3) % 4)
    if y > cut: return None
    return hair(x, y, w, h)
for r in faces(0, 0, 6, 6, 12).values(): fill(r, lambda x, y, w, h: SKIN if (x + y) % 3 else SKIN_D)
hf = faces(0, 18, 7, 9, 13)
fill(hf["top"], hair)
fill(hf["bottom"], lambda x, y, w, h: None)              # 배 쪽은 털이 없어 몸이 보인다
for k in ("right", "left", "front", "back"): fill(hf[k], hair_side)
hd = faces(36, 0, 6, 6, 6)
for k, r in hd.items(): fill(r, lambda x, y, w, h: SKIN)
x0, y0, w, h = hd["front"]                               # 얼굴: 검게 꺼진 눈, 가는 붉은 입
for (x, y) in ((1, 2), (4, 2), (1, 3), (4, 3)): img.putpixel((x0 + x, y0 + y), (10, 10, 12, 255))
for x in range(1, 5): img.putpixel((x0 + x, y0 + 5), (120, 20, 24, 255))
hh = faces(0, 40, 7, 9, 7)
fill(hh["top"], hair)
fill(hh["bottom"], lambda x, y, w, h: None)
for k in ("right", "left", "back"): fill(hh[k], hair_side)
# 앞머리: 얼굴을 덮되 가운데 눈·입 쪽이 갈라져 언뜻 보인다
fill(hh["front"], lambda x, y, w, h: None if (2 <= x <= 4 and 3 <= y <= 7) or y > h - 1 - ((x * 5) % 3) else hair(x, y, w, h))
lg = faces(40, 18, 2, 11, 2)
for k, r in lg.items(): fill(r, lambda x, y, w, h: (60, 58, 58) if y >= h - 2 else SKIN_D)
img.save(f"{out}/textures/entity/jangsanbeom.png")

def jit2(c, a=5): return tuple(max(0, min(255, v + rnd.randint(-a, a))) for v in c) + (255,)
def icon(name, fn):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); fn(im); im.save(f"{out}/textures/item/{name}.png"); return im
def P(im, x, y, c, a=5):
    if 0 <= x < 16 and 0 <= y < 16: im.putpixel((x, y), jit2(c, a))
def fur(im):          # 긴 흰 털 한 다발
    for i in range(6):
        bx = 4 + i * 1.5
        for j in range(13):
            P(im, int(bx + math.sin(j * 0.4 + i) * 1.0), 1 + j, HAIR if j % 4 else HAIR_D)
    for x in range(5, 11): P(im, x, 2, (120, 110, 100))
def cloak(im):        # 흰 털 망토: 어깨에서 길게 늘어진 털
    for y in range(1, 16):
        half = 2 + min(y, 10) * 0.55
        for x in range(16):
            if abs(x - 7.5) <= half and not (y > 13 and (x * 3) % 4 == 0):
                P(im, x, y, HAIR if (x + y // 3) % 4 else HAIR_D)
    for x in range(5, 11): P(im, x, 1, (150, 40, 40))     # 붉은 끈
def egg(im):
    for x in range(16):
        for y in range(16):
            dx = (x - 7.5) / 5.6; dy = (y - 8.5) / (7.2 if y < 8.5 else 6.3)
            if dx * dx + dy * dy <= 1: P(im, x, y, (40, 40, 44) if rnd.random() < 0.18 else HAIR)
imgs = [icon("jangsanbeom_fur", fur), icon("jangsanbeom_cloak", cloak), icon("jangsanbeom_spawn_egg", egg)]
sheet = Image.new("RGBA", (3 * 100 + 10, 110), (60, 60, 70, 255))
for i, im in enumerate(imgs):
    t_ = im.resize((96, 96), Image.NEAREST); sheet.paste(t_, (5 + i * 100, 7), t_)
sheet.save("/tmp/jsb_items.png"); print("ok")
