# 청룡 쪽 상급 엘리트 두 몹: 라이주(족제비·늑대, 128x64)·하피(128x64)
# + 아이템: 라이주의 꼬리, 하피의 깃털, 하피의 발톱, 번개를 두른 바람의 검, 생성 알 2개.
# python3 azure_elite_textures.py <resources/assets/animalfolklore/textures>
import os, random, sys
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hyeonmu_elite_textures_lib import Tex, jit, icon  # noqa: E402

out = sys.argv[1]
rnd = random.Random(4411)

# ───────────────────────── 라이주 ─────────────────────────
FUR = (238, 214, 120); FUR_D = (204, 170, 78); FUR_L = (252, 238, 176)   # 금빛 털
BOLT = (52, 70, 150); BOLT_L = (110, 150, 240)                          # 번개 무늬 (짙은 남색)
WHITE = (250, 250, 236); SPARK = (200, 236, 255)
WOLF = (92, 108, 150); WOLF_D = (64, 76, 112); WOLF_L = (140, 158, 200)  # 늑대: 먹구름 같은 청회색
GOLD = (250, 216, 90)
EYE = (120, 220, 255); NOSE = (40, 36, 44)


def zig(lx, ly, period=5):
    """지그재그 번개 무늬."""
    return (lx + (ly // 2) % 2 * 2) % period == 0


r = Tex(128, 64)


def w_body(k, lx, ly, W, H):
    if k == "bottom":
        return FUR_L
    if k in ("right", "left") and zig(lx, ly, 4) and ly < H - 1:
        return BOLT
    if k == "top" and zig(ly, lx, 4):
        return BOLT
    return FUR if (lx + ly) % 4 else FUR_D
r.box(0, 0, 4, 4, 10, FUR, fn=w_body)


def w_head(k, lx, ly, W, H):
    if k == "front":
        if ly == 1 and lx in (0, 3):
            return EYE
        return FUR_L if ly >= 2 else FUR
    if k == "bottom":
        return FUR_L
    return FUR if (lx + ly) % 3 else FUR_D
r.box(28, 0, 4, 4, 4, FUR, fn=w_head)
r.box(44, 0, 2, 2, 2, FUR_L, fn=lambda k, lx, ly, W, H: NOSE if (k == "front" and ly == 0) else FUR_L)
r.box(52, 0, 1, 2, 1, FUR_D, fn=lambda k, lx, ly, W, H: BOLT if ly == 0 else FUR_D)
r.box(56, 0, 2, 3, 2, FUR_D, fn=lambda k, lx, ly, W, H: (60, 50, 40) if (k == "bottom" or ly == H - 1) else FUR_D)


def w_tail(k, lx, ly, W, H):
    # 끝으로 갈수록 하얗게 빛난다 (꼬리 끝 = 텍스처 앞쪽 끝)
    far = {"right": lx, "left": W - 1 - lx, "top": H - 1 - ly, "bottom": ly}.get(k, 0)
    if k == "back":
        return SPARK
    if k == "front":
        return FUR
    if far >= 6:
        return SPARK if far == 7 else WHITE
    return BOLT if zig(far, lx + ly, 3) else FUR
r.box(0, 14, 3, 3, 8, FUR, fn=w_tail)


def f_body(k, lx, ly, W, H):
    if k == "bottom":
        return WOLF_L
    if k in ("right", "left", "top") and zig(lx, ly, 5):
        return GOLD
    return WOLF if (lx + ly) % 4 else WOLF_D
r.box(0, 26, 7, 7, 12, WOLF, fn=f_body)


def f_head(k, lx, ly, W, H):
    if k == "front":
        if ly == 2 and lx in (1, 4):
            return EYE
        if ly == 1 and lx in (0, 1, 4, 5):
            return GOLD     # 눈 위 번개 눈썹
        return WOLF
    return WOLF_D if (lx + ly) % 3 == 0 else WOLF
r.box(38, 26, 6, 6, 6, WOLF, fn=f_head)
r.box(62, 26, 3, 3, 4, WOLF_L, fn=lambda k, lx, ly, W, H: NOSE if (k == "front" and ly == 0) else WOLF_L)
r.box(76, 26, 2, 3, 1, WOLF_D, fn=lambda k, lx, ly, W, H: GOLD if ly == 0 else WOLF_D)
r.box(82, 26, 3, 8, 3, WOLF, fn=lambda k, lx, ly, W, H: (40, 40, 52) if (k == "bottom" or ly == H - 1)
      else (GOLD if (k in ("right", "left") and ly in (2, 5)) else WOLF))


def f_tail(k, lx, ly, W, H):
    far = {"right": lx, "left": W - 1 - lx, "top": H - 1 - ly, "bottom": ly}.get(k, 0)
    if k == "back":
        return SPARK
    if far >= 7:
        return SPARK if far == 9 else WHITE
    return GOLD if zig(far, lx + ly, 4) else WOLF
r.box(38, 45, 3, 3, 10, WOLF, fn=f_tail)
r.box(64, 45, 8, 8, 5, WOLF_L, fn=lambda k, lx, ly, W, H: GOLD if zig(lx, ly, 4) else (WOLF_L if (lx + ly) % 3 else WOLF))
os.makedirs(os.path.join(out, "entity"), exist_ok=True)
r.img.save(os.path.join(out, "entity", "raiju.png"))

# ───────────────────────── 하피 ─────────────────────────
SKIN = (222, 196, 176); SKIN_D = (190, 162, 142)
HAIR = (58, 54, 70); HAIR_L = (90, 86, 106)
FEA = (78, 86, 104); FEA_D = (52, 58, 74); FEA_L = (150, 164, 188); FEA_W = (214, 222, 236)  # 폭풍 구름 깃털
LEG = (212, 168, 70); LEG_D = (160, 120, 44); CLAW = (34, 32, 36)
YEL = (255, 210, 80)
h = Tex(128, 64)


def hp_head(k, lx, ly, W, H):
    if k == "front":
        if ly == 2 and lx in (1, 4):
            return YEL              # 맹금 같은 노란 눈
        if ly == 1 and lx in (1, 4):
            return SKIN_D
        if ly == 4 and lx in (2, 3):
            return (150, 90, 90)
        return SKIN
    if k == "top":
        return HAIR
    return SKIN_D if ly >= 4 else HAIR
h.box(0, 0, 6, 6, 6, SKIN, fn=hp_head)


def hp_hair(k, lx, ly, W, H):
    if k == "front":
        return HAIR if ly <= 1 or lx in (0, W - 1) else None
    if k == "bottom":
        return None
    if k in ("right", "left") and ly >= 5:
        return HAIR if rnd.random() < 0.7 else None
    return HAIR_L if (lx * 3 + ly) % 7 == 0 else HAIR
h.box(24, 0, 7, 7, 7, HAIR, fn=hp_hair)
h.box(52, 0, 7, 10, 1, HAIR, fn=lambda k, lx, ly, W, H: None if (ly == H - 1 and lx % 2) else (HAIR_L if (lx + ly) % 5 == 0 else HAIR))


def hp_body(k, lx, ly, W, H):
    # 목·쇄골은 맨살, 가슴부터 깃털이 덮는다
    if ly <= 1 and k in ("front", "back"):
        return SKIN
    if k == "top":
        return SKIN
    if ly % 2 == 0 and lx % 2 == (ly // 2) % 2:
        return FEA_L
    return FEA if (lx + ly) % 3 else FEA_D
h.box(0, 14, 6, 8, 3, FEA, fn=hp_body)
h.box(18, 14, 7, 4, 4, FEA, fn=lambda k, lx, ly, W, H: FEA_W if (ly == H - 1 and lx % 2 == 0) else (FEA_L if (lx + ly) % 4 == 0 else FEA))
h.box(40, 14, 10, 2, 2, FEA_D, fn=lambda k, lx, ly, W, H: FEA_D if (lx + ly) % 2 else FEA)
h.box(40, 18, 8, 2, 2, FEA_D, fn=lambda k, lx, ly, W, H: FEA_D if (lx + ly) % 2 else FEA)


def feather_plane(u, v, w, hgt, tipdark):
    for side in (0, 1):
        x0 = u + side * w
        for x in range(x0, x0 + w):
            for y in range(v, v + hgt):
                lx, ly = x - x0, y - v
                # 깃털 끝이 들쭉날쭉 (아래쪽)
                cut = hgt - 1 - (lx % 3 == 1) - (lx % 5 == 0)
                if ly > cut:
                    continue
                if lx % 3 == 0:
                    c = FEA_D                       # 깃대
                elif ly >= cut - 1:
                    c = FEA_W if tipdark else FEA_L  # 깃털 끝이 하얗게
                else:
                    c = FEA if ly % 4 else FEA_L
                h.px(x, y, c, 5)
feather_plane(64, 0, 10, 9, True)
feather_plane(84, 0, 9, 11, True)
h.box(0, 25, 2, 5, 2, FEA, fn=lambda k, lx, ly, W, H: FEA_L if (lx + ly) % 3 == 0 else FEA)
h.box(8, 25, 1, 5, 1, LEG, fn=lambda k, lx, ly, W, H: LEG_D if ly % 2 else LEG)
h.box(12, 25, 3, 1, 3, LEG, fn=lambda k, lx, ly, W, H: CLAW if (k == "front" or (k == "top" and ly == 0)) else LEG_D)
for side in (0, 1):     # 꽁지깃 (두께 0 판, 위·아래 면)
    x0 = 24 + 8 + side * 6
    for x in range(x0, x0 + 6):
        for y in range(25, 33):
            lx, ly = x - x0, y - 25
            if ly == 7 and lx % 2:
                continue
            h.px(x, y, FEA_W if ly >= 6 else (FEA_D if lx % 2 == 0 else FEA), 5)
h.img.save(os.path.join(out, "entity", "harpy.png"))

# ───────────────────────── 아이템 ─────────────────────────
icon(out, [
    "................",
    "...........ww...",
    "..........wWWw..",
    ".........wWsWw..",
    "........fBWWw...",
    ".......fFBff....",
    "......fFFBf.....",
    ".....fFBFf......",
    "....fFFBf.......",
    "...fFBFf........",
    "..fFFFf.........",
    "..fFBf..........",
    "..fff...........",
    "................",
    "................",
    "................"], {"w": WHITE, "W": SPARK, "s": (255, 255, 255), "f": FUR_D, "F": FUR, "B": BOLT}, "raiju_tail")
icon(out, [
    "................",
    "............LL..",
    "...........LFL..",
    "..........LFFL..",
    ".........LFFdL..",
    "........LFFdF...",
    ".......LFFdFL...",
    "......LFFdFL....",
    ".....LFFdFL.....",
    "....LFFdFL......",
    "...WFFdFL.......",
    "...WWdFL........",
    "..W.dL..........",
    ".d..............",
    "d...............",
    "................"], {"L": FEA_L, "F": FEA, "d": FEA_D, "W": FEA_W}, "harpy_feather")
icon(out, [
    "................",
    "................",
    "......ll........",
    ".....lLLl.......",
    ".....lLLl.......",
    "......lLl.......",
    "......lLl..c....",
    "..c...lLl.cc....",
    "..cc..lLLlc.....",
    "...cclLLLLc.....",
    "....clLLLc......",
    ".....cccc.......",
    "......c.c.......",
    ".....c...c......",
    "................",
    "................"], {"l": LEG_D, "L": LEG, "c": CLAW}, "harpy_talon")
icon(out, [
    "..............y.",
    ".............yY.",
    "............yYD.",
    "...........yYDy.",
    "..........yYDy..",
    ".........yYDy...",
    "........yYDy....",
    ".......yYDy.....",
    "..ff..yYDy......",
    "..fFfyYDy.......",
    "...fFFDy........",
    "....wfF.........",
    "...wwfFf........",
    "..ww..fF........",
    ".ww.............",
    "................"], {"y": (60, 90, 170), "Y": (130, 190, 255), "D": (230, 245, 255), "f": FEA_L, "F": FEA_W, "w": (90, 70, 50)},
     "storm_wind_sword")

mask = Image.open(os.path.join(out, "item", "jangsanbeom_spawn_egg.png")).convert("RGBA")
for name, base, spot in (("raiju_spawn_egg", (238, 214, 120), (52, 70, 150)),
                         ("harpy_spawn_egg", (78, 86, 104), (222, 196, 176))):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            a = mask.getpixel((x, y))
            if a[3] == 0:
                continue
            c = spot if sum(a[:3]) < 350 else tuple(int(v * (1.08 - 0.02 * y)) for v in base)
            im.putpixel((x, y), jit(c, 4))
    im.save(os.path.join(out, "item", name + ".png"))
print("ok")
