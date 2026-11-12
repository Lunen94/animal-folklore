# 레드캡 텍스처 (64x64): 핏빛 모자 / 마른 모자 두 벌 + 모자 아이템 + 생성 알
import random, sys
from PIL import Image
out = sys.argv[1]
def faces(u, v, w, h, d):
    return {"top": (u+d, v, w, d), "bottom": (u+d+w, v, w, d), "right": (u, v+d, d, h),
            "front": (u+d, v+d, w, h), "left": (u+d+w, v+d, d, h), "back": (u+2*d+w, v+d, w, h)}
SKIN = (176, 150, 128); SKIN_D = (136, 112, 94); EYE = (230, 30, 30); PUPIL = (60, 0, 0)
BEARD = (214, 210, 200); BEARD_D = (170, 166, 156)
CLOTH = (96, 70, 46); CLOTH_D = (66, 48, 30); PATCH = (120, 96, 60)
IRON = (168, 170, 174); IRON_D = (110, 112, 118)
WOOD = (110, 78, 46); BLADE = (190, 194, 200); BLADE_D = (120, 124, 130)
CAP_FRESH = [(150, 10, 18), (190, 20, 26), (110, 6, 14)]
CAP_DRY = [(110, 68, 52), (132, 86, 66), (86, 52, 40)]

def build(cap, seed):
    rnd = random.Random(seed)
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    def px(x, y, c, a=6): img.putpixel((x, y), tuple(max(0, min(255, v + rnd.randint(-a, a))) for v in c) + (255,))
    def fill(rect, c, a=6):
        x0, y0, w, h = rect
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h): px(x, y, c, a)
    def capfill(rect):
        x0, y0, w, h = rect
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h):
                px(x, y, cap[0] if (x + y) % 3 else cap[1] if rnd.random() < 0.5 else cap[2], 6)
    # 머리: 주름진 살갗, 붉은 눈, 흰 머리카락(옆·뒤)
    H = faces(0, 0, 6, 6, 6)
    for k, r in H.items(): fill(r, SKIN, 8)
    for k in ("right", "left", "back"):
        x0, y0, w, h = H[k]
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h):
                if (k == "back") or (y - y0) < 4 and ((k == "right" and x - x0 >= 3) or (k == "left" and x - x0 <= 2)):
                    px(x, y, BEARD if (x + y) % 2 else BEARD_D, 6)
    x0, y0, w, h = H["front"]
    for (dx, c) in ((1, EYE), (4, EYE)): px(x0 + dx, y0 + 2, c, 0); px(x0 + dx, y0 + 3, PUPIL, 0)
    for x in range(x0, x0 + w): px(x, y0 + 1, SKIN_D, 4)          # 찌푸린 눈썹
    px(x0 + 2, y0 + 5, (40, 30, 26), 0); px(x0 + 3, y0 + 5, (230, 220, 190), 0)   # 이빨 하나
    for r in faces(24, 0, 2, 2, 2).values(): fill(r, SKIN_D, 6)   # 매부리코
    for r in faces(24, 4, 3, 2, 1).values(): fill(r, SKIN, 6)     # 귀
    for r in faces(0, 40, 4, 4, 1).values():                      # 수염
        x0, y0, w, h = r
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h): px(x, y, BEARD if (x + y) % 2 else BEARD_D, 5)
    # 모자
    for (u, v, w, h, d) in ((32, 0, 7, 2, 7), (32, 9, 5, 3, 5), (52, 9, 3, 3, 3)):
        for r in faces(u, v, w, h, d).values(): capfill(r)
    # 몸통: 해진 갈색 옷 + 기운 자국 + 허리끈
    B = faces(0, 12, 6, 7, 3)
    for r in B.values(): fill(r, CLOTH, 8)
    x0, y0, w, h = B["front"]
    px(x0 + 1, y0 + 2, PATCH, 3); px(x0 + 2, y0 + 2, PATCH, 3); px(x0 + 1, y0 + 3, PATCH, 3)
    for k in ("front", "back", "right", "left"):
        x0, y0, w, h = B[k]
        for x in range(x0, x0 + w): px(x, y0 + 4, CLOTH_D, 3)
        for x in range(x0, x0 + w, 2): img.putpixel((x, y0 + h - 1), (0, 0, 0, 0))   # 해진 밑단
    # 팔: 소매 + 앙상한 손과 손톱
    A = faces(18, 12, 2, 8, 2)
    for k, r in A.items():
        x0, y0, w, h = r
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h):
                px(x, y, CLOTH if (y - y0) < h - 3 or k in ("top",) else SKIN, 6)
    fill(A["bottom"], (60, 50, 44), 4)
    # 다리: 갈색 바지 + 쇠장화(아래 3줄)
    L = faces(26, 12, 2, 7, 2)
    for k, r in L.items():
        x0, y0, w, h = r
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h):
                px(x, y, (IRON if (x + y) % 2 else IRON_D) if (y - y0) >= h - 3 else CLOTH_D, 5)
    fill(L["bottom"], IRON_D, 4)
    # 창: 자루 + 날 (날 끝에 핏자국)
    for r in faces(0, 22, 1, 16, 1).values(): fill(r, WOOD, 8)
    S = faces(4, 22, 1, 4, 3)
    for k, r in S.items():
        x0, y0, w, h = r
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h): px(x, y, BLADE if (x + y) % 2 else BLADE_D, 4)
    x0, y0, w, h = S["right"]; px(x0 + 1, y0 + h - 1, cap[0], 0)
    return img

build(CAP_FRESH, 11).save(f"{out}/textures/entity/redcap.png")
build(CAP_DRY, 11).save(f"{out}/textures/entity/redcap_dry.png")

# 아이템: 레드캡의 모자 (끝이 처진 핏빛 고깔)
it = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
rnd = random.Random(5)
shape = {13: range(2, 14), 12: range(2, 14), 11: range(3, 13), 10: range(4, 12), 9: range(4, 11), 8: range(5, 11),
         7: range(5, 10), 6: range(6, 10), 5: range(7, 11), 4: range(9, 12), 3: range(10, 13), 2: range(11, 13)}
for y, xs in shape.items():
    for x in xs:
        c = CAP_FRESH[1] if (x + y) % 3 else CAP_FRESH[0]
        if y >= 12: c = CAP_FRESH[2]
        it.putpixel((x, y), c + (255,))
for (x, y) in ((6, 9), (7, 8), (8, 7)): it.putpixel((x, y), (220, 60, 60, 255))   # 젖은 광택
for (x, y) in ((4, 14), (9, 14), (12, 15)): it.putpixel((x, y), CAP_FRESH[2] + (255,))  # 떨어지는 핏방울
it.save(f"{out}/textures/item/redcap_cap.png")

egg = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for x in range(16):
    for y in range(16):
        dx = (x - 7.5) / 5.6; dy = (y - 8.5) / (7.2 if y < 8.5 else 6.3); d = dx*dx + dy*dy
        if d <= 1:
            c = CLOTH_D if d > 0.72 else (CAP_FRESH[1] if rnd.random() < 0.25 else CLOTH)
            egg.putpixel((x, y), c + (255,))
egg.save(f"{out}/textures/item/redcap_spawn_egg.png")
print("ok")
