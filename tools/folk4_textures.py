# 도깨비불 · 갓파(접시 참/빔) · 어둑시니 · 잭알로프 텍스처 + 드롭·장신구 아이템 + 생성 알
import math, random, sys
from PIL import Image, ImageDraw
out = sys.argv[1]
def faces(u, v, w, h, d):
    return {"top": (u+d, v, w, d), "bottom": (u+d+w, v, w, d), "right": (u, v+d, d, h),
            "front": (u+d, v+d, w, h), "left": (u+d+w, v+d, d, h), "back": (u+2*d+w, v+d, w, h)}
class Tex:
    def __init__(self, w, h, seed):
        self.img = Image.new("RGBA", (w, h), (0, 0, 0, 0)); self.rnd = random.Random(seed)
    def px(self, x, y, c, a=6):
        self.img.putpixel((x, y), tuple(max(0, min(255, v + self.rnd.randint(-a, a))) for v in c) + (255,))
    def fill(self, rect, c, a=6):
        x0, y0, w, h = rect
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h): self.px(x, y, c, a)
    def clear(self, x, y): self.img.putpixel((x, y), (0, 0, 0, 0))
def mix(a, b, t): return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))

# ---------------- 도깨비불 (64x32) ----------------
T = Tex(64, 32, 1)
CORE = (235, 255, 255); BLUE = (60, 150, 255); BLUE_D = (30, 80, 210); CYAN = (130, 230, 255)
for r in faces(0, 0, 4, 4, 4).values(): T.fill(r, CORE, 8)
for k, (x0, y0, w, h) in faces(16, 0, 6, 6, 6).items():
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            lx, ly = x - x0, y - y0
            if (lx * 3 + ly * 5) % 7 in (0, 3) and 0 < lx < w - 1:
                T.clear(x, y)                       # 불꽃 껍질의 틈 (안의 심지가 보인다)
            else:
                T.px(x, y, CYAN if ly < 2 else BLUE if (lx + ly) % 3 else BLUE_D, 8)
for (u, w, h, d) in ((40, 2, 4, 2), (48, 1, 3, 1)):
    for r in faces(u, 0, w, h, d).values():
        x0, y0, fw, fh = r
        for x in range(x0, x0 + fw):
            for y in range(y0, y0 + fh): T.px(x, y, mix(CORE, CYAN, (y - y0) / max(1, fh)), 6)
T.img.save(f"{out}/textures/entity/dokkaebi_fire.png")

# ---------------- 갓파 (64x64, 접시 물 있음/없음) ----------------
GREEN = (78, 140, 70); GREEN_D = (52, 100, 50); BELLY = (170, 196, 110); BEAK = (226, 186, 60)
HAIR = (40, 64, 40); SHELL = (96, 76, 44); SHELL_D = (64, 50, 28); SHELL_L = (130, 108, 66)
WATER = (70, 140, 220); WATER_L = (150, 200, 255); DISH = (220, 222, 210); DRY = (176, 172, 150)
def kappa(full):
    T = Tex(64, 64, 2)
    H = faces(0, 0, 6, 6, 6)
    for k, r in H.items(): T.fill(r, GREEN, 8)
    x0, y0, w, h = H["front"]
    for (dx, dy) in ((1, 2), (4, 2)): T.px(x0 + dx, y0 + dy, (250, 240, 120), 0); T.px(x0 + dx, y0 + dy + 1, (20, 20, 20), 0)
    for r in faces(24, 0, 2, 2, 3).values(): T.fill(r, BEAK, 6)
    # 단발 머리: 옆·뒤로 늘어진 덥수룩한 머리, 윗면 가운데는 접시 자리라 비움
    for k, (x0, y0, w, h) in faces(0, 12, 7, 2, 7).items():
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h):
                lx, ly = x - x0, y - y0
                if k == "top" and 1 <= lx <= 5 and 1 <= ly <= 5: T.clear(x, y); continue
                if k == "bottom": T.clear(x, y); continue
                T.px(x, y, HAIR if (lx + ly) % 3 else (28, 46, 28), 6)
    # 접시: 흰 테두리 + 안쪽 물(또는 마른 바닥)
    for k, (x0, y0, w, h) in faces(28, 12, 5, 1, 5).items():
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h):
                lx, ly = x - x0, y - y0
                inner = k == "top" and 1 <= lx <= 3 and 1 <= ly <= 3
                if inner:
                    T.px(x, y, (WATER_L if (lx + ly) % 3 == 0 else WATER) if full else DRY, 6)
                else:
                    T.px(x, y, DISH, 5)
    B = faces(0, 21, 6, 7, 4)
    for k, r in B.items(): T.fill(r, GREEN, 8)
    T.fill(B["front"], BELLY, 8)
    for k, (x0, y0, w, h) in faces(20, 21, 6, 7, 2).items():     # 등딱지: 육각 무늬
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h):
                lx, ly = x - x0, y - y0
                c = SHELL_D if (lx % 3 == 0 or ly % 3 == 0) else SHELL
                if k == "back" and lx % 3 == 1 and ly % 3 == 1: c = SHELL_L
                T.px(x, y, c, 5)
    for k, (x0, y0, w, h) in faces(36, 21, 2, 7, 2).items():
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h): T.px(x, y, GREEN_D if (y - y0) >= h - 1 else GREEN, 6)
    for k, (x0, y0, w, h) in faces(44, 21, 2, 6, 2).items():
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h): T.px(x, y, GREEN_D if (y - y0) >= h - 2 else GREEN, 6)
    return T.img
kappa(True).save(f"{out}/textures/entity/kappa.png")
kappa(False).save(f"{out}/textures/entity/kappa_dry.png")

# ---------------- 어둑시니 (64x64) ----------------
T = Tex(64, 64, 3)
INK = (14, 12, 20); INK2 = (26, 20, 38); INK3 = (40, 30, 58)
def shadow(rect, ragged_bottom=False):
    x0, y0, w, h = rect
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            ly = y - y0
            if ragged_bottom and ly >= h - 2 and T.rnd.random() < 0.5: T.clear(x, y); continue
            r = T.rnd.random()
            T.px(x, y, INK if r < 0.6 else INK2 if r < 0.9 else INK3, 3)
for r in faces(0, 0, 8, 8, 8).values(): shadow(r)
x0, y0, w, h = faces(0, 0, 8, 8, 8)["front"]
for (dx, dy) in ((1, 3), (2, 3), (5, 3), (6, 3)): T.px(x0 + dx, y0 + dy, (245, 245, 235), 0)   # 흰 눈
T.px(x0 + 2, y0 + 4, (150, 150, 150), 0); T.px(x0 + 5, y0 + 4, (150, 150, 150), 0)
for k, r in faces(16, 16, 8, 12, 4).items(): shadow(r, ragged_bottom=k in ("front", "back", "right", "left"))
for k, r in faces(40, 16, 3, 18, 3).items(): shadow(r, ragged_bottom=k != "top")
for k, r in faces(0, 16, 4, 12, 4).items(): shadow(r, ragged_bottom=k != "top")
T.img.save(f"{out}/textures/entity/eodukshini.png")

# ---------------- 잭알로프 (64x32) ----------------
T = Tex(64, 32, 4)
FUR = (150, 112, 72); FUR_D = (112, 82, 52); FUR_L = (196, 170, 128); WHITE = (236, 232, 222)
ANT = (210, 196, 160); ANT_D = (160, 140, 104); EAR_IN = (210, 150, 140)
def fur(rect, belly=False):
    x0, y0, w, h = rect
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            T.px(x, y, FUR_L if belly else (FUR_D if T.rnd.random() < 0.12 else FUR), 7)
B = faces(0, 0, 5, 5, 8)
for k, r in B.items(): fur(r, belly=(k == "bottom"))
H = faces(26, 0, 4, 4, 5)
for k, r in H.items(): fur(r, belly=(k == "bottom"))
x0, y0, w, h = H["front"]
T.px(x0, y0 + 1, (20, 16, 14), 0); T.px(x0 + 3, y0 + 1, (20, 16, 14), 0)          # 눈 (옆으로 붙음)
T.px(x0 + 1, y0 + 3, (200, 120, 120), 0); T.px(x0 + 2, y0 + 3, (200, 120, 120), 0)  # 코
E = faces(44, 0, 1, 4, 2)
for k, r in E.items(): fur(r)
T.fill(E["front"], EAR_IN, 5)
for (u, w, h, d) in ((50, 1, 5, 1), (54, 1, 1, 2)):
    for r in faces(u, 0, w, h, d).values():
        x0, y0, fw, fh = r
        for x in range(x0, x0 + fw):
            for y in range(y0, y0 + fh): T.px(x, y, ANT if (y - y0) % 2 else ANT_D, 5)
for r in faces(0, 13, 1, 3, 1).values(): fur(r)
for r in faces(4, 13, 2, 3, 3).values(): fur(r)
for r in faces(14, 13, 2, 2, 2).values(): T.fill(r, WHITE, 4)
T.img.save(f"{out}/textures/entity/jackalope.png")

# ---------------- 아이템 ----------------
def item(draw_fn, name):
    I = Tex(16, 16, hash(name) & 0xffff); draw_fn(I); I.img.save(f"{out}/textures/item/{name}.png"); return I.img
def ember(I):            # 푸른 불씨: 흰 심지를 감싼 푸른 불꽃 방울
    for x in range(16):
        for y in range(16):
            h = (15 - y) / 13.0
            half = 4.2 * math.sin(math.pi * min(1.0, h * 1.1 + 0.05)) * (1 - 0.3 * h)
            dx = x - 7.5 - math.sin(h * 4) * h
            if y < 2 or abs(dx) > half: continue
            core = 1 - abs(dx) / max(0.5, half)
            c = CORE if core > 0.6 and 0.2 < h < 0.6 else mix(BLUE_D, CYAN, min(1, core + h * 0.4))
            I.px(x, y, c, 5)
def fragment(I):         # 그림자 조각: 뾰족한 검보라 결정
    d = ImageDraw.Draw(I.img); d.polygon([(8, 1), (12, 6), (11, 14), (6, 15), (3, 8)], fill=INK + (255,))
    for x in range(16):
        for y in range(16):
            if I.img.getpixel((x, y))[3]:
                I.px(x, y, INK3 if (x - y) % 4 == 0 else INK2 if x < 7 else INK, 3)
    I.px(7, 5, (120, 90, 170), 0); I.px(8, 4, (180, 150, 230), 0)
def antler(I):           # 잭알로프 뿔: 가지 친 뿔 하나
    pts = [(4, 14), (5, 13), (5, 12), (6, 11), (6, 10), (7, 9), (7, 8), (8, 7), (8, 6), (9, 5), (9, 4), (10, 3), (10, 2)]
    for (x, y) in pts: I.px(x, y, ANT, 5); I.px(x + 1, y, ANT_D, 5)
    for (x, y) in ((8, 10), (9, 10), (10, 9), (11, 9), (10, 6), (11, 6), (12, 5), (13, 5)): I.px(x, y, ANT, 5)
    I.px(4, 15, (130, 100, 70), 0)
def dish(I):             # 갓파의 접시: 물 담긴 흰 접시 (비스듬히)
    for x in range(16):
        for y in range(16):
            dx = (x - 7.5) / 7.0; dy = (y - 8.5) / 4.5; d = dx * dx + dy * dy
            if d <= 1:
                inner = (x - 7.5) ** 2 / 25 + (y - 8.0) ** 2 / 7 <= 1
                I.px(x, y, (WATER_L if (x + y) % 4 == 0 else WATER) if inner else (DISH if y < 9 else (190, 192, 180)), 5)
    I.px(5, 7, (255, 255, 255), 0)
def cloak(I):            # 그림자 망토: 끝이 너덜너덜한 검은 망토
    d = ImageDraw.Draw(I.img); d.polygon([(5, 1), (10, 1), (13, 13), (2, 13)], fill=INK + (255,))
    for x in range(16):
        for y in range(16):
            if I.img.getpixel((x, y))[3]: I.px(x, y, INK2 if (x + y) % 3 else INK3, 3)
    for x in range(2, 14):
        if x % 2 == 0: I.px(x, 14, INK, 2)
        if x % 3 == 0: I.px(x, 15, INK, 2)
    for x in range(6, 10): I.px(x, 1, (120, 90, 170), 2)          # 보라 깃
def charm(I):            # 행운의 뿔 부적: 끈에 매단 작은 뿔 + 토끼발
    for i in range(5): I.px(7 - i // 2, 1 + i, (200, 180, 140), 2); I.px(8 + i // 2, 1 + i, (200, 180, 140), 2)
    for (x, y) in ((6, 6), (7, 6), (8, 6), (9, 6)): I.px(x, y, (176, 34, 38), 0)
    for (x, y) in ((6, 8), (6, 9), (5, 10), (5, 11), (4, 12), (7, 10), (8, 9)): I.px(x, y, ANT, 4)
    for (x, y) in ((10, 8), (10, 9), (11, 9), (10, 10), (11, 10), (10, 11), (11, 11), (11, 12)): I.px(x, y, FUR_L, 5)
imgs = [item(ember, "blue_ember"), item(fragment, "shadow_fragment"), item(antler, "jackalope_antler"),
        item(dish, "kappa_dish"), item(cloak, "shadow_cloak"), item(charm, "lucky_antler_charm")]
def egg(name, base, dark, spot):
    I = Tex(16, 16, len(name))
    for x in range(16):
        for y in range(16):
            dx = (x - 7.5) / 5.6; dy = (y - 8.5) / (7.2 if y < 8.5 else 6.3); d = dx * dx + dy * dy
            if d <= 1: I.px(x, y, dark if d > 0.72 else (spot if I.rnd.random() < 0.25 else base), 6)
    I.img.save(f"{out}/textures/item/{name}_spawn_egg.png"); return I.img
imgs += [egg("dokkaebi_fire", BLUE_D, (20, 40, 120), CYAN), egg("kappa", GREEN, GREEN_D, SHELL),
         egg("eodukshini", INK2, INK, (230, 230, 230)), egg("jackalope", FUR, FUR_D, ANT)]
sheet = Image.new("RGBA", (len(imgs) * 100 + 10, 110), (60, 60, 70, 255))
for i, im in enumerate(imgs):
    t = im.resize((96, 96), Image.NEAREST); sheet.paste(t, (5 + i * 100, 7), t)
sheet.save("/tmp/folk4_items.png")
print("ok")
