# 엔티티·아이템 텍스처 공용 도구 (상자 UV 면 나누기, 색 흔들기, 16x16 아이콘 그리기).
import os, random
from PIL import Image

rnd = random.Random(5521)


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


def icon(out, rows, pal, name):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in pal:
                im.putpixel((x, y), jit(pal[ch], 5))
    os.makedirs(os.path.join(out, "item"), exist_ok=True)
    im.save(os.path.join(out, "item", name + ".png"))
