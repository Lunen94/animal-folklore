# 불사조 미리보기: 평소(앵무새 크기) 서기/날기, 각성(2배) 서기/태우고 날기. 사람 크기 비교용 상자 포함.
import math, sys
from PIL import Image, ImageDraw, ImageFont
base = sys.argv[1]; out = sys.argv[2]
TEX = {k: Image.open(f"{base}/textures/entity/{k}.png").convert("RGBA") for k in ("phoenix", "phoenix_awakened")}
FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc", 20)

def rot(v, xr, yr, zr):
    x, y, z = v
    c, s = math.cos(xr), math.sin(xr); y, z = y*c - z*s, y*s + z*c
    c, s = math.cos(yr), math.sin(yr); x, z = x*c + z*s, -x*s + z*c
    c, s = math.cos(zr), math.sin(zr); x, y = x*c - y*s, x*s + y*c
    return (x, y, z)
def tf_of(parent, pivot, r=(0, 0, 0)):
    return lambda p: parent(tuple(a + b for a, b in zip(rot(p, *r), pivot)))

class Scene:
    def __init__(self): self.q = []
    def box(self, tex, tf, u, v, x0, y0, z0, w, h, d, mirror=False, solid=None):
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
                    if solid:
                        col = tuple(int(c * (0.75 + 0.05 * fi)) for c in solid) + (255,)
                    else:
                        col = tex.getpixel((tu + (cw - 1 - i if mirror else i), tv + j))
                        if col[3] == 0: continue
                    pts = [tf(tuple(o[k] + (i + di) * ca[k] + (j + dj) * ra[k] for k in range(3)))
                           for di, dj in ((0, 0), (1, 0), (1, 1), (0, 1))]
                    self.q.append((pts, col))

def phoenix(sc, pose, awakened, scale, t, ox=0.0):
    tex = TEX["phoenix_awakened" if awakened else "phoenix"]
    world = lambda p: (p[0] * scale + ox, 24 - (24 - p[1]) * scale, p[2] * scale)
    flying = pose == "fly"
    body_x = 0.05 if flying else -0.35
    head = [0.0, 13.5 + (1 if flying else 0), -3.0 - (1 if flying else 0)]
    body = tf_of(world, (0, 16, 0), (body_x, 0, 0))
    sc.box(tex, body, 0, 0, -2.5, -2.5, -4, 5, 5, 8)
    spread = flying or awakened
    if spread:
        if flying:
            sp = 0.4 if awakened else 0.5
            inner, outer = math.sin(t * sp) * 0.6 + 0.1, math.sin(t * sp - 0.9) * 0.45
        else:
            inner, outer = 1.05, -0.55
        for side in (-1, 1):
            r = side < 0
            wing = tf_of(body, (side * 2.5, -2, -3), (0, 0.15 * (1 if r else -1), inner * (1 if r else -1)))
            sc.box(tex, wing, 64, 0, -10 if r else 0, -0.5, 0, 10, 1, 8, mirror=not r)
            o = tf_of(wing, (side * 10, 0, 0.5), (0, 0, outer * (1 if r else -1)))
            sc.box(tex, o, 64, 10, -9 if r else 0, -0.5, 0, 9, 1, 7, mirror=not r)
            if awakened:
                sc.box(tex, tf_of(o, (side * 9, 0, 0)), 100, 0, -5 if r else 0, -0.5, 0, 5, 1, 7, mirror=not r)
    else:
        sc.box(tex, tf_of(body, (-2.5, -2, -3.5), (0, 0, 0.08)), 0, 13, -1, 0, 0, 1, 6, 9)
        sc.box(tex, tf_of(body, (2.5, -2, -3.5), (0, 0, -0.08)), 0, 13, 0, 0, 0, 1, 6, 9, mirror=True)
    tail_x = (0.1 if flying else (-0.35 if awakened else -0.2))
    tail = tf_of(body, (0, -1, 3.5), (tail_x, math.sin(t * 0.09) * 0.12, 0))
    for yaw, ln in ((0.0, 10), (-0.28, 8), (0.28, 8)):
        f = tf_of(tail, (0, 0, 0), (0.0 if yaw == 0 else 0.1, yaw, 0))
        sc.box(tex, f, 20, 13, -0.5, -0.5, 0, 1, 1, ln)
        sc.box(tex, tf_of(f, (0, 0, ln - 0.5)), 42, 13, -1, -1, 0, 2, 2, 3)
    if awakened:
        for side in (-1, 1):
            f = tf_of(tail, (0, 0, 0), (0.05, side * 0.5, 0))
            sc.box(tex, f, 0, 30, -0.5, -0.5, 0, 1, 1, 14)
            sc.box(tex, tf_of(f, (0, 0, 13.5)), 42, 13, -1, -1, 0, 2, 2, 3)
        sc.box(tex, tf_of(tail, (0, 0.6, 1), (0.05, 0, 0)), 32, 30, -3, 0, 0, 6, 1, 12)
    h = tf_of(world, tuple(head), (0, -0.3, 0))
    sc.box(tex, h, 26, 0, -2, -4, -2.5, 4, 4, 4)
    sc.box(tex, h, 42, 0, -0.5, -2.5, -4.5, 1, 2, 2)
    for i, tilt in enumerate((-0.55, -0.85, -1.15)):
        sc.box(tex, tf_of(h, (0, -3.5, -1 + i * 0.9), (tilt, 0, 0)), 48, 0, -0.5, -5, -0.5, 1, 5, 1)
    for side in (-1, 1):
        leg = tf_of(world, (side * 1.5, 19 - (2 if flying else 0), 0.5 + (1.5 if flying else 0)), (1.2 if flying else 0, 0, 0))
        sc.box(tex, leg, 52, 0, -0.5, 0, -0.5, 1, 4, 1)
        sc.box(tex, leg, 56, 0, -1, 4, -1.5, 2, 1, 2)

def person(sc, ox, seat_y=None, oz=0.0):
    """사람 크기 비교용 단색 상자 (키 1.8블록 = 28.8px)."""
    ident = lambda p: (p[0] + ox, p[1], p[2] + oz)
    shirt, skin, pants = (70, 110, 170), (220, 180, 140), (60, 60, 110)
    if seat_y is None:
        sc.box(None, ident, 0, 0, -4, 12, -2, 8, 12, 4, solid=pants)
        sc.box(None, ident, 0, 0, -4, 0, -2, 8, 12, 4, solid=shirt)
        sc.box(None, ident, 0, 0, -4, -8, -4, 8, 8, 8, solid=skin)
    else:   # 앉은 자세: 엉덩이가 seat_y, 다리는 앞으로
        sc.box(None, ident, 0, 0, -4, seat_y - 12, -2, 8, 12, 4, solid=shirt)
        sc.box(None, ident, 0, 0, -4, seat_y - 20, -4, 8, 8, 8, solid=skin)
        sc.box(None, ident, 0, 0, -4, seat_y - 4, -12, 8, 4, 10, solid=pants)

def render(sc, size, S, OY, OX=None):
    yaw, pitch = math.radians(-35), math.radians(-18)
    def view(p):
        x, y, z = p
        x, z = x*math.cos(yaw) - z*math.sin(yaw), x*math.sin(yaw) + z*math.cos(yaw)
        y, z = y*math.cos(pitch) + z*math.sin(pitch), -y*math.sin(pitch) + z*math.cos(pitch)
        return x, y, z
    img = Image.new("RGBA", size, (34, 30, 44, 255)); d = ImageDraw.Draw(img)
    OX = size[0] / 2 if OX is None else OX
    drawn = []
    for pts, col in sc.q:
        v = [view(p) for p in pts]
        drawn.append((sum(p[2] for p in v) / 4, [(OX - p[0] * S, OY + p[1] * S) for p in v], col))
    for _, poly, col in sorted(drawn, key=lambda x: -x[0]):
        d.polygon(poly, fill=col)
    return img

panels = []
s = Scene(); phoenix(s, "stand", False, 0.7, 5, ox=-6); person(s, 10)
panels.append(("평소 (앵무새 크기) · 사람과 비교", render(s, (420, 480), 7, 200)))
s = Scene(); phoenix(s, "fly", False, 0.7, 3)
panels.append(("평소 · 날 때", render(s, (420, 480), 9, 150)))
s = Scene(); phoenix(s, "stand", True, 2.0, 5)
panels.append(("진 각성 · 땅에서 날개를 치켜든 모습", render(s, (560, 480), 4.6, 235)))
s = Scene(); phoenix(s, "fly", True, 2.0, 3.0); person(s, 0, seat_y=24 - 21, oz=-1)
panels.append(("진 각성 · 주인을 태우고 날기", render(s, (560, 480), 4.6, 215)))
W = sum(p.width for _, p in panels)
sheet = Image.new("RGBA", (W, 520), (34, 30, 44, 255)); dd = ImageDraw.Draw(sheet); x = 0
for lab, p in panels:
    sheet.paste(p, (x, 0)); dd.text((x + 16, 488), lab, fill=(240, 220, 200), font=FONT); x += p.width
sheet.save(out)
