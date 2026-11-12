import math, sys
from PIL import Image, ImageDraw, ImageFont
base = sys.argv[1]; out = sys.argv[2]
FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc", 20)
def rot(v, xr, yr, zr):
    x, y, z = v
    c, s = math.cos(xr), math.sin(xr); y, z = y*c - z*s, y*s + z*c
    c, s = math.cos(yr), math.sin(yr); x, z = x*c + z*s, -x*s + z*c
    c, s = math.cos(zr), math.sin(zr); x, y = x*c - y*s, x*s + y*c
    return (x, y, z)
def tf_of(parent, pivot, r=(0, 0, 0)):
    return lambda p: parent(tuple(a + b for a, b in zip(rot(p, *r), pivot)))
ident = lambda p: p
def box(q, tex, tf, u, v, x0, y0, z0, w, h, d, mirror=False, solid=None):
    x1, y1, z1 = x0 + w, y0 + h, z0 + d
    F = [((u + d, v + d), (w, h), (x1, y0, z0), (-1, 0, 0), (0, 1, 0)),
         ((u + 2*d + w, v + d), (w, h), (x0, y0, z1), (1, 0, 0), (0, 1, 0)),
         ((u, v + d), (d, h), (x1, y0, z1), (0, 0, -1), (0, 1, 0)),
         ((u + d + w, v + d), (d, h), (x0, y0, z0), (0, 0, 1), (0, 1, 0)),
         ((u + d, v), (w, d), (x1, y0, z1), (-1, 0, 0), (0, 0, -1)),
         ((u + d + w, v), (w, d), (x1, y1, z0), (-1, 0, 0), (0, 0, 1))]
    for fi, ((tu, tv), (cw, ch), o, ca, ra) in enumerate(F):
        cw, ch = int(cw), int(ch)
        for i in range(cw):
            for j in range(ch):
                if solid: col = tuple(int(c * (0.75 + 0.05 * fi)) for c in solid) + (255,)
                else:
                    col = tex.getpixel((tu + (cw - 1 - i if mirror else i), tv + j))
                    if col[3] == 0: continue
                q.append(([tf(tuple(o[k] + (i + di) * ca[k] + (j + dj) * ra[k] for k in range(3))) for di, dj in ((0, 0), (1, 0), (1, 1), (0, 1))], col))
def model(tex, aggressive=False, ox=0.0):
    q = []; W = lambda p: (p[0] + ox, p[1], p[2])
    hz = -1.0 - (2.0 if aggressive else 0)
    head = tf_of(W, (0, 9, hz), (0, -0.2, 0))
    box(q, tex, head, 0, 0, -3, -6, -3, 6, 6, 6); box(q, tex, head, 24, 0, -1, -3.5, -5, 2, 2, 2); box(q, tex, head, 0, 40, -2, -1, -3.2, 4, 4, 1)
    box(q, tex, tf_of(head, (-3, -3.5, 0), (0, 0.3, 0.25)), 24, 4, -3, -1, 0, 3, 2, 1)
    box(q, tex, tf_of(head, (3, -3.5, 0), (0, -0.3, -0.25)), 24, 4, 0, -1, 0, 3, 2, 1, mirror=True)
    cap = tf_of(head, (0, -5.5, 0)); box(q, tex, cap, 32, 0, -3.5, -2, -3.5, 7, 2, 7)
    mid = tf_of(cap, (0, -2, 0.5), (-0.2, 0, 0)); box(q, tex, mid, 32, 9, -2.5, -3, -2.5, 5, 3, 5)
    box(q, tex, tf_of(mid, (0, -3, 1), (-0.6, 0, 0)), 52, 9, -1.5, -3, -1.5, 3, 3, 3)
    box(q, tex, tf_of(W, (0, 10, 0), (0.4 if aggressive else 0.25, 0, 0)), 0, 12, -3, 0, -1.5, 6, 7, 3)
    ra = tf_of(W, (-4, 11, 0), (-1.1 if aggressive else -0.35, 0, 0)); box(q, tex, ra, 18, 12, -1, -1, -1, 2, 8, 2)
    pike = tf_of(ra, (0, 6, 0)); box(q, tex, pike, 0, 22, -0.5, -10, -0.5, 1, 16, 1); box(q, tex, pike, 4, 22, -0.5, -14, -1.5, 1, 4, 3)
    box(q, tex, tf_of(W, (4, 11, 0), (0.2, 0, 0)), 18, 12, -1, -1, -1, 2, 8, 2, mirror=True)
    for sx, r in ((-1.5, 0.3), (1.5, -0.3)): box(q, tex, tf_of(W, (sx, 17, 1), (r, 0, 0)), 26, 12, -1, 0, -1, 2, 7, 2, mirror=sx > 0)
    return q
def person(q, ox):
    W = lambda p: (p[0] + ox, p[1], p[2])
    for (y0, h, c) in ((12, 12, (60, 60, 110)), (0, 12, (70, 110, 170))): box(q, None, W, 0, 0, -4, y0, -2, 8, h, 4, solid=c)
    box(q, None, W, 0, 0, -4, -8, -4, 8, 8, 8, solid=(220, 180, 140))
def render(q, size, S, OY, yawd=-35):
    yaw, pitch = math.radians(yawd), math.radians(-12)
    def view(p):
        x, y, z = p
        x, z = x*math.cos(yaw) - z*math.sin(yaw), x*math.sin(yaw) + z*math.cos(yaw)
        y, z = y*math.cos(pitch) + z*math.sin(pitch), -y*math.sin(pitch) + z*math.cos(pitch)
        return x, y, z
    img = Image.new("RGBA", size, (30, 34, 32, 255)); d = ImageDraw.Draw(img); dr = []
    for pts, col in q:
        v = [view(p) for p in pts]
        dr.append((sum(p[2] for p in v) / 4, [(size[0] / 2 - p[0] * S, OY + p[1] * S) for p in v], col))
    for _, poly, col in sorted(dr, key=lambda x: -x[0]): d.polygon(poly, fill=col)
    return img
fresh = Image.open(f"{base}/textures/entity/redcap.png").convert("RGBA")
dry = Image.open(f"{base}/textures/entity/redcap_dry.png").convert("RGBA")
q = model(fresh, ox=-6); person(q, 12)
panels = [("사람과 크기 비교", render(q, (380, 480), 9, 230)),
          ("핏빛 모자 · 추격", render(model(fresh, True), (380, 480), 13, 150)),
          ("모자가 마름", render(model(dry), (380, 480), 13, 150)),
          ("정면", render(model(fresh), (380, 480), 13, 150, yawd=0))]
sheet = Image.new("RGBA", (380 * 4, 520), (30, 34, 32, 255)); dd = ImageDraw.Draw(sheet)
for i, (lab, p) in enumerate(panels):
    sheet.paste(p, (i * 380, 0)); dd.text((i * 380 + 16, 485), lab, fill=(230, 220, 190), font=FONT)
it = Image.open(f"{base}/textures/item/redcap_boots.png").resize((96, 96), Image.NEAREST); sheet.paste(it, (380 * 4 - 110, 380), it)
sheet.save(out)
