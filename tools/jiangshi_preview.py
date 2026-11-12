import math, sys
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, "/home/claude/tools")
tex = Image.open(sys.argv[1]).convert("RGBA"); out = sys.argv[2]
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
def box(q, tf, u, v, x0, y0, z0, w, h, d, mirror=False):
    x1, y1, z1 = x0 + w, y0 + h, z0 + d
    F = [((u + d, v + d), (w, h), (x1, y0, z0), (-1, 0, 0), (0, 1, 0)),
         ((u + 2*d + w, v + d), (w, h), (x0, y0, z1), (1, 0, 0), (0, 1, 0)),
         ((u, v + d), (d, h), (x1, y0, z1), (0, 0, -1), (0, 1, 0)),
         ((u + d + w, v + d), (d, h), (x0, y0, z0), (0, 0, 1), (0, 1, 0)),
         ((u + d, v), (w, d), (x1, y0, z1), (-1, 0, 0), (0, 0, -1)),
         ((u + d + w, v), (w, d), (x1, y1, z0), (-1, 0, 0), (0, 0, 1))]
    for (tu, tv), (cw, ch), o, ca, ra in F:
        cw, ch = int(cw), int(ch)
        for i in range(cw):
            for j in range(ch):
                col = tex.getpixel((tu + (cw - 1 - i if mirror else i), tv + j))
                if col[3] == 0: continue
                q.append(([tf(tuple(o[k] + (i + di) * ca[k] + (j + dj) * ra[k] for k in range(3)))
                           for di, dj in ((0, 0), (1, 0), (1, 1), (0, 1))], col))
def model(hop, sealed, lift=0.0):
    q = []
    base = lambda p: (p[0], p[1] - lift, p[2])
    head = tf_of(base, (0, 0, 0), (0, 0, 0))
    box(q, head, 0, 0, -4, -8, -4, 8, 8, 8)
    box(q, head, 0, 16, -5, -9, -5, 10, 1, 10)
    box(q, head, 32, 0, -3.5, -12, -3.5, 7, 3, 7)
    box(q, head, 40, 16, -1, -14, -1, 2, 2, 2)
    if sealed:
        box(q, tf_of(head, (0, -9, -5.1), (-0.06, 0, 0)), 48, 16, -2, 0, 0, 4, 9, 0)
    box(q, base, 0, 28, -4, 0, -2, 8, 12, 4)
    box(q, tf_of(base, (0, 12, 0), (0.3 if hop else 0, 0, 0)), 24, 28, -4.5, 0, -2.5, 9, 7, 5)
    arm = -math.pi / 2 - (0.18 if hop else 0)
    box(q, tf_of(base, (-6, 2, 0), (arm, 0, 0)), 0, 44, -2, -2, -2, 4, 12, 4)
    box(q, tf_of(base, (6, 2, 0), (arm, 0, 0)), 0, 44, -2, -2, -2, 4, 12, 4, mirror=True)
    for sx in (-2, 2):
        box(q, tf_of(base, (sx, 12, 0), (0.12 if hop else 0, 0, 0)), 16, 44, -2, 0, -2, 4, 12, 4, mirror=sx > 0)
    return q
def render(q, size, S, OY, yawd=-35):
    yaw, pitch = math.radians(yawd), math.radians(-12)
    def view(p):
        x, y, z = p
        x, z = x*math.cos(yaw) - z*math.sin(yaw), x*math.sin(yaw) + z*math.cos(yaw)
        y, z = y*math.cos(pitch) + z*math.sin(pitch), -y*math.sin(pitch) + z*math.cos(pitch)
        return x, y, z
    img = Image.new("RGBA", size, (28, 32, 30, 255)); d = ImageDraw.Draw(img)
    dr = []
    for pts, col in q:
        v = [view(p) for p in pts]
        dr.append((sum(p[2] for p in v) / 4, [(size[0] / 2 - p[0] * S, OY + p[1] * S) for p in v], col))
    for _, poly, col in sorted(dr, key=lambda x: -x[0]): d.polygon(poly, fill=col)
    return img
panels = [("서 있을 때", render(model(False, False), (360, 520), 11, 200)),
          ("콩콩 뛰는 중", render(model(True, False, lift=5), (360, 520), 11, 245)),
          ("부적이 붙어 굳음", render(model(False, True), (360, 520), 11, 200, yawd=-15)),
          ("정면", render(model(False, False), (360, 520), 11, 200, yawd=0))]
sheet = Image.new("RGBA", (360 * 4, 560), (28, 32, 30, 255)); dd = ImageDraw.Draw(sheet)
for i, (lab, p) in enumerate(panels):
    sheet.paste(p, (i * 360, 0)); dd.text((i * 360 + 16, 525), lab, fill=(230, 220, 190), font=FONT)
sheet.save(out)
