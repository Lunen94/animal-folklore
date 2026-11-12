# 불사조 날개: 등에 그려지는 날개(겉날개 64x32 배치) + 아이템 아이콘
import math, random, sys
from PIL import Image
out = sys.argv[1]; rnd = random.Random(77)
STOPS = [(132, 20, 16), (196, 38, 24), (240, 112, 24), (252, 184, 40), (255, 232, 110), (255, 250, 214)]
def grad(t):
    t = max(0.0, min(0.999, t)) * (len(STOPS) - 1); i = int(t); f = t - i
    a, b = STOPS[i], STOPS[i + 1]
    return tuple(int(a[k] + (b[k] - a[k]) * f) for k in range(3))
def jit(c, a=6): return tuple(max(0, min(255, v + rnd.randint(-a, a))) for v in c) + (255,)
img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
# 겉날개 날개 상자: texOffs(22,0), 크기 10 x 20 x 2
u, v, w, h, d = 22, 0, 10, 20, 2
faces = {"top": (u+d, v, w, d), "bottom": (u+d+w, v, w, d), "right": (u, v+d, d, h),
         "front": (u+d, v+d, w, h), "left": (u+d+w, v+d, d, h), "back": (u+2*d+w, v+d, w, h)}
for key, (x0, y0, fw, fh) in faces.items():
    for x in range(x0, x0 + fw):
        for y in range(y0, y0 + fh):
            lx, ly = x - x0, y - y0
            # 위(어깨) 진홍 -> 아래(깃 끝) 노랑·흰 불꽃, 바깥쪽일수록 밝게
            t = (ly / max(1, fh - 1)) * 0.75 + (lx / max(1, fw - 1)) * 0.2
            c = grad(t)
            if key in ("front", "back") and (lx + ly // 2) % 3 == 0: c = tuple(max(0, q - 30) for q in c)   # 깃 결
            # 깃 끝 갈라짐
            if key in ("front", "back") and ly >= fh - 3 and (lx % 2 == (ly % 2)): continue
            img.putpixel((x, y), jit(c, 6))
img.save(f"{out}/textures/entity/equipment/wings/phoenix_wings.png")

# 아이콘: 겉날개처럼 늘어진 한 쌍의 불꽃 날개
from PIL import ImageDraw
it = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
mask = Image.new("L", (16, 16), 0); md = ImageDraw.Draw(mask)
md.polygon([(8, 2), (14, 2), (15, 6), (13, 14), (11, 15), (9, 9)], fill=255)    # 오른쪽 날개
md.polygon([(7, 2), (1, 2), (0, 6), (2, 14), (4, 15), (6, 9)], fill=255)        # 왼쪽 날개
for x in range(16):
    for y in range(16):
        if mask.getpixel((x, y)):
            outward = abs(x - 7.5) / 7.5
            c = grad(0.1 + (y - 2) / 13 * 0.75 + outward * 0.15)
            if (x + y) % 3 == 0 and y > 4: c = tuple(max(0, q - 35) for q in c)   # 깃 결
            if y <= 3: c = grad(0.05)
            it.putpixel((x, y), jit(c, 4))
for (x, y) in ((12, 15), (3, 15), (14, 12), (1, 12)): it.putpixel((x, y), (255, 250, 214, 255))  # 깃 끝 불티
it.save(f"{out}/textures/item/phoenix_wings.png")
big = Image.new("RGBA", (64 * 6 + 170, 32 * 6), (50, 46, 60, 255))
t = img.resize((384, 192), Image.NEAREST); big.paste(t, (0, 0), t)
t = it.resize((160, 160), Image.NEAREST); big.paste(t, (394, 16), t)
big.save("/tmp/phoenix_wings.png")
print("ok")
