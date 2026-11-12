import math, sys
from PIL import Image, ImageDraw, ImageFont
base = sys.argv[1]; out = sys.argv[2]
FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc", 20)
def T(n): return Image.open(f"{base}/textures/entity/{n}.png").convert("RGBA")
def rot(v, xr, yr, zr):
    x, y, z = v
    c, s = math.cos(xr), math.sin(xr); y, z = y*c - z*s, y*s + z*c
    c, s = math.cos(yr), math.sin(yr); x, z = x*c + z*s, -x*s + z*c
    c, s = math.cos(zr), math.sin(zr); x, y = x*c - y*s, x*s + y*c
    return (x, y, z)
def tf(parent, pivot, r=(0, 0, 0), sc=(1, 1, 1)):
    return lambda p: parent(tuple(a + b for a, b in zip(rot(tuple(q * k for q, k in zip(p, sc)), *r), pivot)))
def place(ox, scale=1.0): return lambda p: (p[0] * scale + ox, 24 - (24 - p[1]) * scale, p[2] * scale)
def box(q, tex, f, u, v, x0, y0, z0, w, h, d, mirror=False, solid=None):
    x1, y1, z1 = x0 + w, y0 + h, z0 + d
    F = [((u + d, v + d), (w, h), (x1, y0, z0), (-1, 0, 0), (0, 1, 0)), ((u + 2*d + w, v + d), (w, h), (x0, y0, z1), (1, 0, 0), (0, 1, 0)),
         ((u, v + d), (d, h), (x1, y0, z1), (0, 0, -1), (0, 1, 0)), ((u + d + w, v + d), (d, h), (x0, y0, z0), (0, 0, 1), (0, 1, 0)),
         ((u + d, v), (w, d), (x1, y0, z1), (-1, 0, 0), (0, 0, -1)), ((u + d + w, v), (w, d), (x1, y1, z0), (-1, 0, 0), (0, 0, 1))]
    for fi, ((tu, tv), (cw, ch), o, ca, ra) in enumerate(F):
        cw, ch = int(cw), int(ch)
        for i in range(cw):
            for j in range(ch):
                if solid: col = tuple(int(c * (0.75 + 0.05 * fi)) for c in solid) + (255,)
                else:
                    col = tex.getpixel((tu + (cw - 1 - i if mirror else i), tv + j))
                    if col[3] == 0: continue
                q.append(([f(tuple(o[k] + (i + di) * ca[k] + (j + dj) * ra[k] for k in range(3))) for di, dj in ((0, 0), (1, 0), (1, 1), (0, 1))], col))
def person(q, ox):
    W = place(ox)
    box(q, None, W, 0, 0, -4, 12, -2, 8, 12, 4, solid=(60, 60, 110)); box(q, None, W, 0, 0, -4, 0, -2, 8, 12, 4, solid=(70, 110, 170))
    box(q, None, W, 0, 0, -4, -8, -4, 8, 8, 8, solid=(220, 180, 140))
def fire(q, ox, t=3.0):
    tex = T("dokkaebi_fire"); W = place(ox)
    fl = tf(W, (0, 20 + math.sin(t * 0.15) * 1.2 - 8, 0), (0, t * 0.08, 0))
    box(q, tex, fl, 0, 0, -2, -2, -2, 4, 4, 4); box(q, tex, tf(fl, (0, 0, 0), (0.3, -t * 0.17, 0)), 16, 0, -3, -3, -3, 6, 6, 6)
    for i, (x, z) in enumerate(((0, 0), (-1.5, 1), (1.5, -1))):
        box(q, tex, tf(fl, (x, -3, z)), 40 if i == 0 else 48, 0, *((-1, -4, -1, 2, 4, 2) if i == 0 else (-0.5, -3, -0.5, 1, 3, 1)))
def kappa(q, ox, dry=False, bow=0.0):
    tex = T("kappa_dry" if dry else "kappa"); W = place(ox)
    body = tf(W, (0, 18, 0), (bow * 0.9, 0, 0)); box(q, tex, body, 0, 21, -3, -7, -2, 6, 7, 4)
    box(q, tex, tf(body, (0, 0, 2), (-0.05, 0, 0)), 20, 21, -3, -7, 0, 6, 7, 2)
    head = tf(body, (0, -7, 0), (bow * 0.5, -0.3, 0))
    box(q, tex, head, 0, 0, -3, -6, -3, 6, 6, 6); box(q, tex, head, 24, 0, -1, -3, -5.5, 2, 2, 3); box(q, tex, head, 0, 12, -3.5, -6.5, -3.5, 7, 2, 7)
    box(q, tex, tf(head, (0, -6.5, 0)), 28, 12, -2.5, -1, -2.5, 5, 1, 5)
    for sx in (-4, 4): box(q, tex, tf(body, (sx, -6, 0), (-bow * 0.3, 0, (0.3 if sx < 0 else -0.3) * bow)), 36, 21, -1, -1, -1, 2, 7, 2, mirror=sx > 0)
    for sx in (-1.5, 1.5): box(q, tex, tf(W, (sx, 18, 0)), 44, 21, -1, 0, -1, 2, 6, 2, mirror=sx > 0)
def eoduk(q, ox, scale=1.0, reach=False):
    tex = T("eodukshini"); W = place(ox, scale)
    box(q, tex, tf(W, (0, 0, 0), (0.15, 0, 0)), 0, 0, -4, -8, -4, 8, 8, 8); box(q, tex, W, 16, 16, -4, 0, -2, 8, 12, 4)
    for sx in (-5.5, 5.5): box(q, tex, tf(W, (sx, 2, 0), (-1.2 if reach else 0.05, 0, 0.08 if sx < 0 else -0.08)), 40, 16, -1.5, -1, -1.5, 3, 18, 3, mirror=sx > 0)
    for sx in (-2, 2): box(q, tex, tf(W, (sx, 12, 0)), 0, 16, -2, 0, -2, 4, 12, 4, mirror=sx > 0)
def jack(q, ox, charging=False):
    tex = T("jackalope"); W = place(ox)
    body = tf(W, (0, 19, 0.5), (-0.15, 0, 0)); box(q, tex, body, 0, 0, -2.5, -2.5, -4, 5, 5, 8); box(q, tex, tf(body, (0, -1.5, 4)), 14, 13, -1, -1, 0, 2, 2, 2)
    head = tf(W, (0, 17, -4.5 if charging else -3.5), (0.7 if charging else 0, -0.3, 0)); box(q, tex, head, 26, 0, -2, -3, -4, 4, 4, 5)
    for side in (-1, 1):
        box(q, tex, tf(head, (side * 1.6, -3, 0.5), (1.2 if charging else 0.5, 0, side * 0.25)), 44, 0, -0.5, -4, -1, 1, 4, 2, mirror=side > 0)
        an = tf(head, (side * 0.9, -3, -1.5), (0.35, 0, side * 0.35)); box(q, tex, an, 50, 0, -0.5, -5, -0.5, 1, 5, 1, mirror=side > 0)
        box(q, tex, tf(an, (0, -2, 0), (-0.4, 0, 0)), 54, 0, -0.5, -0.5, -2, 1, 1, 2); box(q, tex, tf(an, (0, -4.5, 0), (-0.7, side * 0.4, 0)), 54, 0, -0.5, -0.5, -2, 1, 1, 2)
        box(q, tex, tf(W, (side * 1.3, 21, -2.5), (-0.6 if charging else 0, 0, 0)), 0, 13, -0.5, 0, -0.5, 1, 3, 1)
        box(q, tex, tf(W, (side * 1.8, 21, 2.5), (0.6 if charging else 0, 0, 0)), 4, 13, -1, 0, -1.5, 2, 3, 3)
def render(q, size, S, OY, yawd=-35, bg=(30, 34, 32)):
    yaw, pitch = math.radians(yawd), math.radians(-14)
    def view(p):
        x, y, z = p
        x, z = x*math.cos(yaw) - z*math.sin(yaw), x*math.sin(yaw) + z*math.cos(yaw)
        y, z = y*math.cos(pitch) + z*math.sin(pitch), -y*math.sin(pitch) + z*math.cos(pitch)
        return x, y, z
    img = Image.new("RGBA", size, bg + (255,)); d = ImageDraw.Draw(img); dr = []
    for pts, col in q:
        v = [view(p) for p in pts]
        dr.append((sum(p[2] for p in v) / 4, [(size[0] / 2 - p[0] * S, OY + p[1] * S) for p in v], col))
    for _, poly, col in sorted(dr, key=lambda x: -x[0]): d.polygon(poly, fill=col)
    return img
panels = []
q = []; fire(q, -10); fire(q, 6, 9.0); person(q, 22); panels.append(("도깨비불 (사람과 비교)", render(q, (380, 460), 7, 230, bg=(18, 22, 34))))
q = []; kappa(q, -6); person(q, 12); panels.append(("갓파", render(q, (380, 460), 8, 220)))
q = []; kappa(q, 0, dry=True, bow=1.0); panels.append(("갓파: 절하다 접시 물을 쏟음", render(q, (380, 460), 14, 160)))
q = []; eoduk(q, -14, 0.6); person(q, 0); eoduk(q, 22, 2.2, reach=True); panels.append(("어둑시니: 올려다봐서 커짐 / 내려다봐서 작아짐", render(q, (460, 460), 4.2, 330, bg=(22, 20, 30))))
q = []; jack(q, -8); jack(q, 10, charging=True); panels.append(("잭알로프: 평소 / 돌진 자세", render(q, (380, 460), 11, 160)))
W = sum(p.width for _, p in panels)
sheet = Image.new("RGBA", (W, 500), (30, 34, 32, 255)); dd = ImageDraw.Draw(sheet); x = 0
for lab, p in panels:
    sheet.paste(p, (x, 0)); dd.text((x + 12, 466), lab, fill=(230, 220, 190), font=FONT); x += p.width
sheet.save(out)
