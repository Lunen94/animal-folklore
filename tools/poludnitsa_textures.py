# 폴루드니차(128x64) + 피 묻은 낫·생성 알 아이콘.
# python3 poludnitsa_textures.py <resources/assets/animalfolklore/textures>
import os, random, sys
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hyeonmu_elite_textures_lib import Tex, jit, icon, faces  # noqa: E402

out = sys.argv[1]
rnd = random.Random(1206)
SKIN = (232, 226, 214); SKIN_D = (204, 196, 182)
HAIR = (240, 240, 236); HAIR_D = (206, 206, 200)
DRESS = (244, 242, 234); DRESS_D = (214, 210, 198); DIRT = (170, 156, 128); BLOOD = (128, 30, 30)
LEAF = (86, 132, 60); FLOWERS = [(214, 48, 48), (250, 210, 60), (90, 120, 220), (246, 246, 246), (200, 90, 200)]
WOOD = (110, 78, 48); WOOD_D = (80, 56, 34); STEEL = (176, 182, 188); STEEL_D = (120, 126, 132)
t = Tex(128, 64)


def head(k, lx, ly, W, H):
    if k == "front":
        if ly in (3, 4) and lx in (2, 5):
            return (40, 40, 48) if ly == 4 else (70, 70, 80)    # 퀭한 눈
        if ly == 6 and lx in (3, 4):
            return (160, 120, 120)
        return SKIN if rnd.random() > 0.12 else SKIN_D
    return HAIR if k != "bottom" else SKIN_D
t.box(0, 0, 8, 8, 8, SKIN, fn=head)


def hair(k, lx, ly, W, H):
    if k == "bottom":
        return None
    if k == "front":
        # 얼굴 둘레로만 흘러내린다
        return (HAIR if (lx + ly) % 5 else HAIR_D) if (ly <= 1 or lx <= 1 or lx >= W - 2) else None
    if k in ("right", "left") and ly == H - 1 and rnd.random() < 0.4:
        return None
    return HAIR if (lx * 3 + ly) % 11 else HAIR_D
t.box(0, 16, 9, 9, 9, HAIR, fn=hair)


def crown(k, lx, ly, W, H):
    if k == "bottom":
        return None
    if k == "top":
        # 가운데는 비우고 둘레만 화관
        if 1 < lx < W - 2 and 1 < ly < H - 2:
            return None
        return FLOWERS[rnd.randrange(len(FLOWERS))] if rnd.random() < 0.55 else LEAF
    return FLOWERS[rnd.randrange(len(FLOWERS))] if (lx + ly * 2) % 3 == 0 else LEAF
t.box(32, 0, 10, 2, 10, LEAF, fn=crown)
t.box(36, 16, 9, 16, 1, HAIR, fn=lambda k, lx, ly, W, H: None if (ly >= H - 2 and (lx + ly) % 2) else (HAIR if (lx + ly) % 4 else HAIR_D))


def bodice(k, lx, ly, W, H):
    if k == "front" and ly <= 1 and 2 <= lx <= 5:
        return SKIN                          # 목선
    if rnd.random() < 0.05:
        return DIRT
    return DRESS if rnd.random() > 0.1 else DRESS_D
t.box(0, 34, 8, 12, 4, DRESS, fn=bodice)


def gown(k, lx, ly, W, H):
    if k == "top":
        return DRESS_D
    if k == "bottom":
        return None
    # 찢어진 치맛단과 구멍
    hem = H - 1 - (lx * 7 % 4)
    if ly > hem:
        return None
    if ly > 4 and rnd.random() < 0.04:
        return None
    if ly >= hem - 1:
        return DIRT if rnd.random() < 0.6 else DRESS_D
    if k == "front" and 5 <= ly <= 7 and lx in (3, 4) and rnd.random() < 0.6:
        return BLOOD
    return DRESS if lx % 3 else DRESS_D
t.box(24, 34, 11, 13, 7, DRESS, fn=gown)
t.box(60, 16, 3, 12, 3, DRESS, fn=lambda k, lx, ly, W, H: SKIN if ly >= H - 2 else (None if (ly == H - 3 and lx % 2) else DRESS))
t.box(72, 16, 1, 1, 10, WOOD, fn=lambda k, lx, ly, W, H: WOOD_D if (lx + ly) % 3 == 0 else WOOD)
# 초승달 낫날 (두께 1 상자: 양 옆면에 초승달, 나머지 면은 날 끝만)
F = faces(92, 16, 1, 6, 6)
for k in ("right", "left"):
    x0, y0, w, h = F[k]
    for lx in range(6):
        for ly in range(6):
            cx, cy = lx - 5.5, ly - 5.5
            r = (cx * cx + cy * cy) ** 0.5
            if 3.0 <= r <= 5.6 and not (lx > 3 and ly > 3):
                c = BLOOD if (r > 5.0 and rnd.random() < 0.5) else (STEEL if r < 4.6 else STEEL_D)
                t.px(x0 + (lx if k == "right" else 5 - lx), y0 + ly, c, 4)
for k in ("front", "back", "top", "bottom"):
    x0, y0, w, h = F[k]
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            t.px(x, y, STEEL_D, 3)
t.img.save(os.path.join(out, "entity", "poludnitsa.png"))

icon(out, [
    "................",
    "......ssss......",
    "....sSSSSSs.....",
    "...sSSbbbSSs....",
    "..sSSb...bSSs...",
    "..sSb.....bSs...",
    "..sS.......Ss...",
    "...b.......w....",
    "..........ww....",
    ".........ww.....",
    "........ww......",
    ".......ww.......",
    "......ww........",
    ".....wd.........",
    "....dd..........",
    "................"], {"s": STEEL_D, "S": STEEL, "b": BLOOD, "w": WOOD, "d": WOOD_D}, "bloody_sickle")
mask = Image.open(os.path.join(out, "item", "jangsanbeom_spawn_egg.png")).convert("RGBA")
im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for y in range(16):
    for x in range(16):
        a = mask.getpixel((x, y))
        if a[3]:
            c = (214, 48, 48) if sum(a[:3]) < 350 else tuple(int(v * (1.04 - 0.015 * y)) for v in DRESS)
            im.putpixel((x, y), jit(c, 4))
im.save(os.path.join(out, "item", "poludnitsa_spawn_egg.png"))
print("ok")
