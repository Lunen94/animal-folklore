# 현무 쪽 상급 엘리트 두 몹: 드라우그(128x64, 분노 판 포함)·물귀신(128x64)
# + 아이템: 얼어붙은 갑주 조각, 서리뼈, 물에 젖은 소복, 냉기 다이아몬드 검, 생성 알 2개.
# python3 hyeonmu_elite_textures.py <resources/assets/animalfolklore/textures>
import os, random, sys
from PIL import Image

out = sys.argv[1]
rnd = random.Random(3307)


def faces(u, v, w, h, d):
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h),
            "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}


def jit(c, a=6):
    return tuple(max(0, min(255, x + rnd.randint(-a, a))) for x in c[:3]) + ((c[3],) if len(c) > 3 else (255,))


class Tex:
    def __init__(self, w, h):
        self.img = Image.new("RGBA", (w, h), (0, 0, 0, 0))

    def px(self, x, y, c, a=6):
        self.img.putpixel((x, y), jit(c, a))

    def fill(self, rect, c, a=6, fn=None):
        x0, y0, w, h = rect
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h):
                col = fn(x - x0, y - y0, w, h) if fn else c
                if col is not None:
                    self.px(x, y, col, a)

    def box(self, u, v, w, h, d, c, a=6, fn=None):
        for k, r in faces(u, v, w, h, d).items():
            self.fill(r, c, a, (lambda lx, ly, W, H, k=k: fn(k, lx, ly, W, H)) if fn else None)


# ───────────────────────── 드라우그 ─────────────────────────
SKIN = (128, 150, 160); SKIN_D = (92, 112, 124); SKIN_L = (168, 188, 198)
IRON = (74, 80, 88); IRON_D = (48, 52, 58); IRON_L = (120, 128, 138)
FROST = (214, 236, 246); ICE = (170, 214, 232)
BEARD = (196, 200, 204); BEARD_D = (150, 156, 162)
LEATHER = (82, 58, 42); LEATHER_D = (58, 40, 30); STRAP = (40, 30, 24)
FUR = (70, 62, 56); FUR_D = (48, 42, 38); FUR_TIP = (200, 214, 222)
WOOD = (104, 74, 46); WOOD_D = (74, 52, 32)
STEEL = (150, 158, 166); STEEL_L = (200, 208, 214)


def draugr(enraged):
    t = Tex(128, 64)
    eye = (180, 236, 255) if not enraged else (120, 220, 255)
    glow = (240, 252, 255) if enraged else (210, 244, 255)

    # 머리: 서리 낀 창백한 얼굴, 퀭한 눈에 차가운 빛
    def head(k, lx, ly, W, H):
        if k == "top":
            return IRON_D
        if k == "front":
            if ly in (3, 4) and lx in (1, 2, 5, 6):
                return glow if (ly == 3 and lx in (2, 5)) else eye
            if ly == 2 and lx in (1, 2, 5, 6):
                return SKIN_D
            if ly >= 5 and lx in (0, 7):
                return BEARD_D
            if ly == 6 and 2 <= lx <= 5:
                return (56, 62, 70)                 # 벌어진 입
            return SKIN if rnd.random() > 0.15 else SKIN_D
        if k in ("right", "left"):
            return BEARD_D if ly >= 5 and ((k == "right" and lx < 3) or (k == "left" and lx > 4)) else (SKIN_D if lx % 3 == 0 else SKIN)
        if k == "back":
            return (60, 64, 70) if ly < 6 else SKIN_D   # 땋은 뒷머리
        return SKIN_D
    t.box(0, 0, 8, 8, 8, SKIN, fn=head)

    # 쇠투구: 띠와 리벳, 서리
    def helm(k, lx, ly, W, H):
        if k == "top":
            if lx == W // 2 or ly == H // 2:
                return IRON_L                       # 십자 띠
            return FROST if rnd.random() < 0.06 else IRON
        if ly == H - 1:
            return IRON_D
        if lx % 3 == 1 and ly == 1:
            return IRON_L                           # 리벳
        return FROST if (ly == 0 and rnd.random() < 0.3) else IRON
    t.box(32, 0, 9, 3, 9, IRON, fn=helm)
    t.box(68, 0, 1, 3, 1, IRON_L)

    # 수염: 땋아 내린 회백색, 끝에 고드름
    def beard(k, lx, ly, W, H):
        if ly == H - 1 and lx % 2 == 0:
            return ICE
        if lx in (2, 4) and k == "front":
            return BEARD_D                          # 땋은 결
        return BEARD if (lx + ly) % 3 else BEARD_D
    t.box(72, 0, 7, 6, 2, BEARD, fn=beard)

    # 몸통: 해진 가죽 조끼, 가슴 띠, 드러난 창백한 가슴
    def torso(k, lx, ly, W, H):
        if k in ("top", "bottom"):
            return LEATHER_D
        if k == "front":
            if abs(lx - (ly * W // H)) <= 0 and ly < H - 1:
                return STRAP                        # 대각선 가죽 띠
            if 3 <= lx <= W - 4 and ly <= 4:
                return SKIN if rnd.random() > 0.2 else SKIN_D   # 열린 앞섶
            if ly == H - 1 or ly == H - 2:
                return STRAP                        # 허리띠
            if ly == H - 2 and lx == W // 2:
                return IRON_L
        if k == "back" and abs(lx - (W - 1 - ly * W // H)) <= 0:
            return STRAP
        if rnd.random() < 0.06:
            return FROST
        return LEATHER if (lx * 5 + ly * 3) % 7 else LEATHER_D
    t.box(0, 16, 12, 12, 6, LEATHER, fn=torso)

    # 털 두른 치마
    def kilt(k, lx, ly, W, H):
        if k in ("top", "bottom"):
            return FUR_D
        if ly == H - 1:
            return FUR_TIP if lx % 2 == 0 else FUR      # 서리 앉은 털끝
        if ly == 0:
            return STRAP
        return FUR if (lx + ly * 2) % 4 else FUR_D
    t.box(36, 16, 13, 5, 7, FUR, fn=kilt)

    # 털 어깨
    def shoulder(k, lx, ly, W, H):
        if k == "bottom":
            return FUR_D
        return FUR_TIP if (ly == H - 1 and lx % 2 == 0) else (FUR if (lx + ly) % 3 else FUR_D)
    t.box(76, 16, 6, 4, 6, FUR, fn=shoulder)

    # 팔: 굵은 창백한 팔, 가죽 팔목 감개
    def arm(k, lx, ly, W, H):
        if k == "bottom":
            return SKIN_D                           # 주먹 아래
        if k == "top":
            return SKIN
        if 9 <= ly <= 12:
            return STRAP if ly in (9, 12) else LEATHER
        if ly == 13:
            return SKIN_D
        if rnd.random() < 0.08:
            return ICE
        return SKIN if (lx + ly) % 5 else SKIN_D
    t.box(0, 34, 5, 14, 5, SKIN, fn=arm)

    # 다리: 털 감개 + 가죽 신
    def leg(k, lx, ly, W, H):
        if k in ("top",):
            return FUR_D
        if k == "bottom":
            return LEATHER_D
        if ly >= 9:
            return LEATHER_D if ly == 11 else LEATHER
        if ly in (2, 5, 8):
            return STRAP                            # 감개 끈
        return FUR if (lx + ly) % 3 else (FUR_TIP if rnd.random() < 0.08 else FUR_D)
    t.box(20, 34, 5, 12, 5, FUR, fn=leg)

    # 도끼 자루와 날
    def handle(k, lx, ly, W, H):
        if (k in ("right", "left", "top", "bottom") and lx % 4 == 0) or (k in ("front", "back")):
            return WOOD_D
        return WOOD
    t.box(40, 34, 1, 1, 13, WOOD, fn=handle)

    def blade(k, lx, ly, W, H):
        if k in ("right", "left"):
            # 옆면이 넓은 날: 앞쪽(작은 lx 쪽)이 서리 날
            edge = lx == 0 if k == "right" else lx == W - 1
            if edge:
                return FROST
            return STEEL_L if ly in (0, H - 1) else STEEL
        return STEEL
    t.box(68, 34, 1, 7, 3, STEEL, fn=blade)
    if enraged:
        # 분노: 몸 곳곳이 얼음처럼 갈라져 빛난다
        for _ in range(70):
            x, y = rnd.randrange(0, 40), rnd.randrange(16, 52)
            if t.img.getpixel((x, y))[3] > 0:
                t.px(x, y, (190, 238, 255), 4)
    return t.img


os.makedirs(os.path.join(out, "entity"), exist_ok=True)
draugr(False).save(os.path.join(out, "entity", "draugr.png"))
draugr(True).save(os.path.join(out, "entity", "draugr_enraged.png"))

# ───────────────────────── 물귀신 ─────────────────────────
PALE = (214, 220, 222); PALE_D = (176, 186, 190); HAIR = (18, 18, 22); HAIR_L = (40, 42, 50)
WHITE = (236, 238, 236); WHITE_D = (200, 206, 208); WET = (176, 188, 196); LIP = (120, 128, 140)
g = Tex(128, 64)


def ghead(k, lx, ly, W, H):
    if k == "front":
        if ly in (3, 4) and lx in (2, 5):
            return (24, 24, 28)                     # 텅 빈 검은 눈
        if ly == 6 and lx in (3, 4):
            return LIP
        return PALE if rnd.random() > 0.15 else PALE_D
    if k == "top":
        return HAIR
    return HAIR if ly < 7 or k == "back" else PALE_D
g.box(0, 0, 8, 8, 8, PALE, fn=ghead)


def hair(k, lx, ly, W, H):
    if k == "front":
        return None                                 # 얼굴은 비워 둔다 (앞 머리채가 따로 가린다)
    if k == "bottom":
        return None
    return HAIR_L if (lx * 3 + ly) % 7 == 0 else HAIR
g.box(0, 16, 9, 9, 9, HAIR, fn=hair)

# 얼굴 앞 머리채 (두께 0 판: 앞면만 쓰인다) — 가운데가 갈라져 얼굴이 조금 보인다
for side in ("front", "back"):
    x0, y0, w, h = faces(32, 0, 9, 12, 0)[side]
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            lx, ly = x - x0, y - y0
            gap = 2 <= lx <= 6 and 1 <= ly <= 8 and not (lx in (2, 6) and (ly <= 2 or ly >= 7))
            if not gap or ly > 8:
                if ly > 9 and rnd.random() < 0.35:
                    continue                        # 머리끝은 들쭉날쭉
                g.px(x, y, HAIR_L if (lx * 2 + ly) % 5 == 0 else HAIR, 4)

# 등 뒤 긴 머리
def hair_back(k, lx, ly, W, H):
    if ly == H - 1 and rnd.random() < 0.5:
        return None
    return HAIR_L if (lx * 3 + ly) % 6 == 0 else HAIR
g.box(36, 16, 9, 14, 1, HAIR, fn=hair_back)

# 소복 저고리: 흰 무명, 젖어서 회색 얼룩, 옷고름
def jeogori(k, lx, ly, W, H):
    if k == "front" and (lx == ly // 2 + 1 or lx == W - 2 - ly // 2) and ly < 6:
        return WHITE_D                              # 깃
    if k == "front" and lx == W // 2 and 5 <= ly <= 9:
        return WHITE_D                              # 옷고름
    if rnd.random() < 0.18:
        return WET
    return WHITE if (lx + ly) % 6 else WHITE_D
g.box(0, 34, 8, 12, 4, WHITE, fn=jeogori)

def chima(k, lx, ly, W, H):
    if k == "top":
        return WHITE_D
    if k == "bottom":
        return WET
    if ly >= H - 3 and rnd.random() < 0.5:
        return WET                                  # 젖은 치맛단
    if lx % 3 == 0:
        return WHITE_D                              # 주름
    return WHITE
g.box(24, 34, 10, 12, 6, WHITE, fn=chima)

def sleeve(k, lx, ly, W, H):
    if k == "bottom":
        return WHITE_D
    if ly >= H - 2:
        return WET
    return WHITE if (lx + ly) % 5 else WHITE_D
g.box(56, 16, 4, 12, 4, WHITE, fn=sleeve)
g.box(72, 16, 3, 3, 3, PALE, fn=lambda k, lx, ly, W, H: PALE_D if (lx + ly) % 3 == 0 else PALE)
g.img.save(os.path.join(out, "entity", "water_ghost.png"))

# ───────────────────────── 아이템 ─────────────────────────
os.makedirs(os.path.join(out, "item"), exist_ok=True)


def icon(rows, pal, name):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in pal:
                im.putpixel((x, y), jit(pal[ch], 5))
    im.save(os.path.join(out, "item", name + ".png"))


icon([
    "................",
    "................",
    "......o.........",
    ".....oIo........",
    "....oIIIoo......",
    "...oIIffIIo.....",
    "..oIIfffIIIo....",
    "..oIIIffIIIIo...",
    "...oIIIIIrIIo...",
    "...oIIrIIIIIo...",
    "....oIIIIIIIfo..",
    ".....oIIIIfffo..",
    "......ooIIIffo..",
    "........oooIo...",
    "...........o....",
    "................"], {"o": IRON_D, "I": IRON, "f": FROST, "r": IRON_L}, "frozen_armor_shard")
icon([
    "................",
    "..........ff....",
    ".........fBBf...",
    "........fBBBf...",
    ".......fBBbf....",
    "......fBBb......",
    ".....fBBb.......",
    "....fBBb........",
    "...fBBb.........",
    "..fBBbf.........",
    ".fBBBf..........",
    ".fBBf...........",
    "..ff............",
    "................",
    "................",
    "................"], {"f": ICE, "B": (226, 236, 240), "b": (176, 196, 206)}, "frost_bone")
icon([
    "................",
    "....wwwwwwww....",
    "...wWWWwwWWWw...",
    "..wWWWWwwWWWWw..",
    "..wWWWgWWgWWWw..",
    "...wWWWggWWWw...",
    "....wWWWWWWw....",
    "....wWWwwWWw....",
    "....wWWWWWWw....",
    "...wWWWWWWWWw...",
    "...wWWdWWdWWw...",
    "..wWWWWWWWWWWw..",
    "..wWdWWWWWdWWw..",
    "..wdWdWdWdWdWw..",
    "...d.d.d.d.d....",
    "................"], {"w": WHITE_D, "W": WHITE, "g": (180, 160, 120), "d": WET}, "soaked_sobok")
icon([
    "................",
    ".............ff.",
    "............fFDf",
    "...........fFDf.",
    "..........fFDf..",
    ".........fFDf...",
    "........fFDf....",
    ".......fFDf.....",
    "..BB..fFDf......",
    "..bBBfFDf.......",
    "...bBBDf........",
    "....wBB.........",
    "...wwbBB........",
    "..ww..bB........",
    ".ww.............",
    "................"], {"f": (40, 120, 140), "F": (120, 236, 236), "D": (200, 250, 255), "B": (226, 236, 240),
                         "b": (176, 196, 206), "w": WOOD}, "frost_diamond_sword")

# 생성 알: 기존 알의 모양(투명도)을 빌려 새 색으로
mask = Image.open(os.path.join(out, "item", "jangsanbeom_spawn_egg.png")).convert("RGBA")
for name, base, spot in (("draugr_spawn_egg", (120, 142, 154), (214, 236, 246)),
                         ("water_ghost_spawn_egg", (232, 234, 232), (24, 24, 30))):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            a = mask.getpixel((x, y))
            if a[3] == 0:
                continue
            dark = sum(a[:3]) < 350
            c = spot if dark else tuple(int(v * (1.08 - 0.02 * y)) for v in base)
            im.putpixel((x, y), jit(c, 4))
    im.save(os.path.join(out, "item", name + ".png"))
print("ok")
