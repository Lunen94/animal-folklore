# 맹독비늘·불꽃조각 아이콘 32칸, 상태 효과 아이콘 (2026-12-23). 실행: python3 tools/norse_upgrade_icons.py
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from sea_gen import A, save_item
hx = lambda s: tuple(int(s[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
def outline(im, c):
    src = im.copy(); w, h = im.size
    for y in range(h):
        for x in range(w):
            if not src.getpixel((x, y))[3] and any(0 <= x + a < w and 0 <= y + b < h and src.getpixel((x + a, y + b))[3] for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))): im.putpixel((x, y), hx(c))
    return im
def scale_icon():
    im = Image.new("RGBA", (32, 32))
    def one(cx, cy, r, cols, edge):   # 아래가 뾰족한 비늘 하나
        for y in range(32):
            for x in range(32):
                dx, dy = x - cx, y - cy; w = r * (1 if dy < 0 else 1 - (dy / (r * 1.5)) ** 1.6 if dy < r * 1.5 else 0) if dy >= 0 else math.sqrt(max(0, r * r - dy * dy * 1.6))
                if abs(dx) > w or w < .6: continue
                t = (dx + dy * .6) / r; c = cols[0] if t < -.55 else cols[1] if t < .25 else cols[2]
                if abs(dx) > w - 1.3: c = edge
                if abs(dx) < .6 and dy > -r * .5: c = cols[0]
                im.putpixel((x, y), hx(c))
    B = ("5a6ab0", "3f4c86", "222a52")
    one(16, 6, 6, B, "8a6220"); one(8, 11, 6.5, B, "8a6220"); one(24, 11, 6.5, B, "8a6220"); one(16, 16, 8, ("7484cc", "46549a", "2a3468"), "d8a83c")
    for x, y, c in ((16, 26, "d08cff"), (16, 27, "8e3cd0"), (15, 27, "d08cff"), (17, 27, "8e3cd0"), (16, 28, "8e3cd0"), (8, 21, "d08cff"), (8, 22, "8e3cd0"), (24, 21, "d08cff"), (24, 22, "8e3cd0"), (13, 11, "ffffff"), (13, 12, "c8d4ff")): im.putpixel((x, y), hx(c))
    return outline(im, "0c0e20")
def ember_icon():
    im = Image.new("RGBA", (32, 32))
    for y in range(32):
        for x in range(32):
            u, v = (x + (31 - y)) / 2 - 15.5, (x - (31 - y)) / 2    # u 칼날 길이, v 폭
            w = 4.6 - abs(u) * .18 + 1.2 * math.sin(u * .9)
            if -10 < u < 12 and abs(v) < min(w, (12 - u) * .8, (u + 10) * 1.6):
                a = abs(v) / max(1, w); im.putpixel((x, y), hx("fff2b8" if a < .22 else "ffd24a" if a < .45 else "ff9a24" if a < .7 else "c8401a" if a < .88 else "5a1e10"))
    for x, y in ((6, 9), (9, 5), (24, 22), (27, 17), (5, 15)):
        im.putpixel((x, y), hx("ffd24a")); im.putpixel((x, y + 1), hx("ff7a1e"))
    return outline(im, "2a0e0a")
def flame():
    im = Image.new("RGBA", (18, 18))
    for y in range(18):
        for x in range(18):
            h = (16 - y) / 14; w = 5.6 * math.sin(min(1, max(0, 1 - h)) ** .7 * 2.4) if 0 <= h <= 1 else 0; d = abs(x - 8.5 - math.sin(y * .8) * .9)
            if d < w: im.putpixel((x, y), hx("fff2b8" if d < w * .3 and h < .55 else "ffd24a" if d < w * .55 else "ff8a20" if d < w * .85 else "c8401a"))
    return outline(im, "3a1008")
save_item("jormungandr_venom_scale", scale_icon()); save_item("surtr_ember", ember_icon()); flame().save(os.path.join(A, "textures/mob_effect/laevateinn_blaze.png"))
