# 주작 미리보기 (VermilionBirdModel 기하 그대로): 비스듬히 / 옆 / 정면 + 사람 크기 비교.
import math, sys
from PIL import Image, ImageDraw, ImageFont
base = sys.argv[1]; out = sys.argv[2]
src = open("/home/claude/tools/phoenix_preview.py").read().split("panels = []")[0]
src = src.replace('TEX = {k: Image.open(f"{base}/textures/entity/{k}.png").convert("RGBA") for k in ("phoenix", "phoenix_awakened")}', "TEX = {}")
exec(src)
TEX = Image.open(f"{base}/textures/entity/vermilion_bird.png").convert("RGBA")
FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc", 22)

def bird(sc, t, scale, attacking=False, scattering=False):
    world = lambda p: (p[0] * scale, 24 - (24 - p[1]) * scale, p[2] * scale)
    body = tf_of(world, (0, 16, 0))
    sc.box(TEX, body, 0, 0, -3, -3, -6, 6, 6, 12)
    breathe = math.sin(t * 0.08) * 0.06
    n1x, n2x, n3x, lb = -0.6 + breathe, -0.3, 0.7, 0.0
    if attacking: n1x, n2x, n3x, lb = -0.25, -0.05, 0.25, 0.5
    n1 = tf_of(body, (0, -1.5, -6), (n1x, 0, 0)); sc.box(TEX, n1, 36, 0, -1.5, -1.5, -4, 3, 3, 4)
    n2 = tf_of(n1, (0, 0, -3.5), (n2x, 0, 0)); sc.box(TEX, n2, 36, 0, -1.5, -1.5, -4, 3, 3, 4)
    n3 = tf_of(n2, (0, 0, -3.5), (n3x, 0, 0)); sc.box(TEX, n3, 36, 0, -1.5, -1.5, -4, 3, 3, 4)
    hd = tf_of(n3, (0, 0, -3.5), (0.2, 0, 0))
    sc.box(TEX, hd, 50, 0, -2, -2.5, -5, 4, 4, 5); sc.box(TEX, hd, 68, 0, -1, -1, -9, 2, 1, 4)
    lbk = tf_of(hd, (0, 0, -5), (lb, 0, 0)); sc.box(TEX, lbk, 80, 0, -1, 0, -3, 2, 1, 3)
    sc.box(TEX, tf_of(lbk, (0, 0, -3.5)), 90, 0, -1, -1, -1, 2, 2, 2)
    for i in range(3):
        c = tf_of(hd, ((i - 1) * 0.8, -2.5, -3.5 + i * 1.2), (-0.5 - i * 0.2 + math.sin(t * 0.2 + i) * 0.06, 0, (i - 1) * 0.25))
        sc.box(TEX, c, 98, 0, -0.5, -6, -0.5, 1, 6, 1)
        sc.box(TEX, tf_of(c, (0, -6, 0), (-0.7, 0, 0)), 98, 0, -0.5, -6, -0.5, 1, 6, 1)
    speed = 0.6 if scattering else 0.22
    flap, lag, lag2 = math.sin(t * speed), math.sin(t * speed - 0.8), math.sin(t * speed - 1.5)
    inner = 0.9 + flap * 0.25 if scattering else 0.15 + flap * 0.55
    outer = -0.3 + lag * 0.3 if scattering else lag * 0.4
    for side in (-1, 1):
        r = side < 0; sg = 1 if r else -1
        w = tf_of(body, (side * 3, -2.5, -3), (0, 0, inner * sg))
        sc.box(TEX, w, 0, 18, -12 if r else 0, -0.5, 0, 12, 1, 10, mirror=not r)
        o = tf_of(w, (side * 12, 0, 0.5), (0, 0, outer * sg))
        sc.box(TEX, o, 44, 18, -12 if r else 0, -0.5, 0, 12, 1, 8, mirror=not r)
        for i in range(4):
            sw = 0.05 + i * 0.17; p = lag2 * 0.25 + i * 0.04
            pr = tf_of(o, (side * 12, 0, 1 + i * 2), (0, sw if r else -sw, p * sg))
            sc.box(TEX, pr, 84, 18, -9 if r else 0, -0.5, -1, 9, 1, 2, mirror=not r)
    tail = tf_of(body, (0, -1, 6), (0.1 + math.sin(t * 0.1) * 0.05, 0, 0))
    sc.box(TEX, tail, 0, 29, -4, 0, 0, 8, 1, 10)
    for s in range(2):
        side = -1 if s == 0 else 1
        seg = tf_of(tail, (side * 2, 0, 2), (0.0 + math.sin(t * 0.15 + s * 1.6) * 0.12, side * 0.3, 0))
        sc.box(TEX, seg, 36, 29, -1, -0.5, 0, 2, 1, 10)
        for i in (1, 2):
            seg = tf_of(seg, (0, 0, 9.5), (0.2 + math.sin(t * 0.15 + i * 0.9 + s * 1.6) * 0.12, side * 0.1, 0))
            sc.box(TEX, seg, 36, 29, -1, -0.5, 0, 2, 1, 10)
    for side in (-1, 1):
        leg = tf_of(body, (side * 1.5, 3, 2), (0.9, 0, 0))
        sc.box(TEX, leg, 60, 29, -1, 0, -1, 2, 5, 2)
        sc.box(TEX, tf_of(leg, (0, 5, 0)), 68, 29, -1.5, 0, -2, 3, 1, 3)

def render2(sc, size, S, OY, yaw_deg, pitch_deg, OX=None):
    yaw, pitch = math.radians(yaw_deg), math.radians(pitch_deg)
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
    for _, poly, col in sorted(drawn, key=lambda x: -x[0]): d.polygon(poly, fill=col)
    return img

panels = []
s = Scene(); bird(s, 3.0, 1.0); panels.append(("비스듬히 (날갯짓)", render2(s, (620, 520), 7, 150, -35, -18)))
s = Scene(); bird(s, 3.0, 1.0, attacking=True); panels.append(("옆 · 불꽃 숨결 (목을 뻗고 부리를 벌림)", render2(s, (620, 520), 7, 150, -90, -5)))
s = Scene(); bird(s, 9.0, 1.0); panels.append(("정면 위에서", render2(s, (620, 520), 7, 200, 0, -40)))
W = sum(p.width for _, p in panels)
sheet = Image.new("RGBA", (W, 980), (34, 30, 44, 255)); dd = ImageDraw.Draw(sheet); x = 0
for lab, p in panels:
    sheet.paste(p, (x, 0)); dd.text((x + 16, 482), lab, fill=(240, 220, 200), font=FONT); x += p.width
# 실제 크기 (6배) + 사람
s = Scene(); bird(s, 3.0, 6.0); person(s, 150)
big = render2(s, (W, 440), 1.25, 260, -35, -18)
sheet.paste(big, (0, 530))
dd.text((16, 940), "실제 크기 (6배, 날개 폭 약 26블록) · 오른쪽 작은 상자가 사람(키 1.8블록)", fill=(240, 220, 200), font=FONT)
sheet.save(out)
