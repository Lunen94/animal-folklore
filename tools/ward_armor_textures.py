# 보스 막이 방어구 네 벌 (불타는 내열 비늘 / 쇠바늘 흰털 / 흐르는 물의 냉기 / 번개를 두른 깃털) 텍스처:
#   아이템 아이콘 16x16 x 8, 몸에 입힌 모습 humanoid(64x32) / humanoid_leggings(64x32) x 2.
# python3 ward_armor_textures.py <resources/assets/animalfolklore/textures>
import os, random, sys
from PIL import Image

out = sys.argv[1]
rnd = random.Random(2611)

SETS = {
    # 비늘(모서리 재료)·털(가장자리 재료)·다이아(속) 색
    "heatproof_scale": dict(
        base=[(38, 30, 28), (58, 44, 38), (82, 60, 48)],      # 살라만더의 검은 비늘
        spot=[(232, 112, 28), (255, 170, 60)],                 # 불씨 점무늬
        trim=[(176, 58, 28), (214, 92, 36), (240, 140, 52)],   # 화서의 붉은 털
        gem=(92, 219, 213)),
    "bristle_fur": dict(
        base=[(96, 104, 114), (140, 148, 158), (196, 204, 212)],  # 불가사리 쇠바늘
        spot=[(226, 232, 238), (250, 252, 255)],                 # 쇳빛 번득임
        trim=[(214, 208, 196), (236, 232, 222), (250, 248, 242)],  # 장산범 흰 털
        gem=(92, 219, 213)),
    "flowing_frost": dict(
        base=[(58, 74, 92), (96, 128, 152), (150, 196, 220)],      # 얼어붙은 갑주 (서리 낀 쇠)
        spot=[(214, 240, 252), (180, 230, 250)],                  # 얼음 결정
        trim=[(200, 210, 216), (226, 232, 236), (176, 192, 204)],  # 물에 젖은 소복 천
        gem=(92, 219, 213)),
    "storm_feather": dict(
        base=[(52, 58, 74), (78, 86, 104), (150, 164, 188)],      # 하피의 폭풍 깃털
        spot=[(250, 216, 90), (130, 190, 255)],                   # 번개 불꽃
        trim=[(238, 214, 120), (204, 170, 78), (52, 70, 150)],     # 라이주의 금빛 꼬리털
        gem=(92, 219, 213)),
}


def jit(c, a=6):
    return tuple(max(0, min(255, v + rnd.randint(-a, a))) for v in c) + (255,)


def scale_px(p, x, y):
    """비늘 무늬: 엇갈린 반달 비늘, 가끔 불씨/번득임."""
    row = y // 2
    off = (row % 2) * 2
    lx = (x + off) % 4
    edge = (y % 2 == 1) or lx == 0
    c = p["base"][0] if edge else p["base"][1 if lx in (1, 3) else 2]
    if not edge and rnd.random() < 0.08:
        c = p["spot"][rnd.randrange(2)]
    return jit(c)


def trim_px(p, x, y):
    return jit(p["trim"][(x * 7 + y * 3 + rnd.randrange(3)) % 3], 8)


# ───────── 아이템 아이콘 (16x16): # = 몸, t = 털 가장자리, . = 빈칸 ─────────
ICONS = {
    "helmet": [
        "................",
        "................",
        "................",
        "....tttttttt....",
        "...t########t...",
        "..t##########t..",
        "..t###....###t..",
        "..t##......##t..",
        "..t##......##t..",
        "..ttt......ttt..",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................"],
    "chestplate": [
        "................",
        "..ttt......ttt..",
        ".t###t....t###t.",
        ".t####tttt####t.",
        ".t############t.",
        ".tt##########tt.",
        "..t##########t..",
        "...t########t...",
        "...t########t...",
        "...t########t...",
        "...t########t...",
        "...t########t...",
        "...tttttttttt...",
        "................",
        "................",
        "................"],
    "leggings": [
        "................",
        "................",
        "...tttttttttt...",
        "...t########t...",
        "...t########t...",
        "...t###tt###t...",
        "...t###tt###t...",
        "...t###..###t...",
        "...t###..###t...",
        "...t###..###t...",
        "...t###..###t...",
        "...t###..###t...",
        "...tttt..tttt...",
        "................",
        "................",
        "................"],
    "boots": [
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "..tttt....tttt..",
        "..t##t....t##t..",
        "..t##t....t##t..",
        "..t##t....t##t..",
        ".t###t....t###t.",
        "t####t....t####t",
        "tttttt....tttttt",
        "................",
        "................",
        "................"],
}

os.makedirs(os.path.join(out, "item"), exist_ok=True)
for set_id, p in SETS.items():
    for piece, rows in ICONS.items():
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch == "#":
                    c = scale_px(p, x, y)
                    # 위쪽은 밝게, 아래쪽은 어둡게 (입체감)
                    shade = 1.12 - 0.02 * y
                    c = tuple(max(0, min(255, int(v * shade))) for v in c[:3]) + (255,)
                    img.putpixel((x, y), c)
                elif ch == "t":
                    img.putpixel((x, y), trim_px(p, x, y))
        # 바깥 테두리 한 칸 어둡게 (아이콘이 또렷해 보이게)
        edge = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        for y in range(16):
            for x in range(16):
                if img.getpixel((x, y))[3] == 0 and any(
                        0 <= x + dx < 16 and 0 <= y + dy < 16 and img.getpixel((x + dx, y + dy))[3] > 0
                        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    edge.putpixel((x, y), {"heatproof_scale": (24, 18, 16, 255), "flowing_frost": (30, 40, 52, 255), "storm_feather": (30, 32, 44, 255)}.get(set_id, (52, 56, 62, 255)))
        edge.alpha_composite(img)
        edge.save(os.path.join(out, "item", f"{set_id}_{piece}.png"))


# ───────── 입은 모습 (64x32 바닐라 방어구 배치) ─────────
def faces(u, v, w, h, d):
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h),
            "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}


def paint(img, p, rect, rows=None, trim_rows=(), trim_cols=False):
    x0, y0, w, h = rect
    for y in range(y0, y0 + h):
        ly = y - y0
        if rows is not None and ly not in rows:
            continue
        for x in range(x0, x0 + w):
            lx = x - x0
            t = ly in trim_rows or (trim_cols and lx in (0, w - 1))
            img.putpixel((x, y), trim_px(p, x, y) if t else scale_px(p, x, y))


os.makedirs(os.path.join(out, "entity/equipment/humanoid"), exist_ok=True)
os.makedirs(os.path.join(out, "entity/equipment/humanoid_leggings"), exist_ok=True)
for set_id, p in SETS.items():
    # 1층: 투구(머리) · 갑옷(몸통·팔) · 신발(다리 아래)
    a = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    head = faces(0, 0, 8, 8, 8)
    for k, r in head.items():
        if k == "front":
            # 얼굴 앞은 테두리만 (눈·코·입이 보이게)
            x0, y0, w, h = r
            for y in range(y0, y0 + h):
                for x in range(x0, x0 + w):
                    lx, ly = x - x0, y - y0
                    if ly <= 1 or lx in (0, 7) or (ly >= 6 and lx in (1, 6)):
                        a.putpixel((x, y), trim_px(p, x, y) if ly == 1 or lx in (0, 7) else scale_px(p, x, y))
        elif k == "bottom":
            continue
        else:
            paint(a, p, r, trim_rows=(r[3] - 1,) if k != "top" else ())
    body = faces(16, 16, 8, 12, 4)
    for k, r in body.items():
        if k == "top":
            paint(a, p, r)
        elif k != "bottom":
            paint(a, p, r, trim_rows=(0, r[3] - 1), trim_cols=k in ("front", "back"))
    arm = faces(40, 16, 4, 12, 4)
    for k, r in arm.items():
        if k == "top":
            paint(a, p, r)
        elif k != "bottom":
            paint(a, p, r, rows=range(0, 6), trim_rows=(5,))   # 어깨 덮개
    leg = faces(0, 16, 4, 12, 4)
    for k, r in leg.items():
        if k == "bottom":
            paint(a, p, r)
        elif k != "top":
            paint(a, p, r, rows=range(8, 12), trim_rows=(8,))   # 발목 아래
    a.save(os.path.join(out, "entity/equipment/humanoid", f"{set_id}.png"))

    # 2층: 바지 (허리 + 다리)
    b = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    for k, r in body.items():
        if k in ("top", "bottom"):
            continue
        paint(b, p, r, rows=range(7, 12), trim_rows=(7,))
    for k, r in leg.items():
        if k in ("top", "bottom"):
            continue
        paint(b, p, r, rows=range(0, 10), trim_rows=(0, 9))
    b.save(os.path.join(out, "entity/equipment/humanoid_leggings", f"{set_id}.png"))
print("ok")
