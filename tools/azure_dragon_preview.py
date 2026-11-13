# 청룡 미리보기 (AzureDragonModel 기하 그대로) + 히트박스 + 사람 크기 + 하늘섬 단면.
import math, sys
from PIL import Image, ImageDraw, ImageFont
base = sys.argv[1]; out = sys.argv[2]
src = open("/home/claude/tools/phoenix_preview.py").read().split("\npanels = []")[0]
src = src.replace('TEX = {k: Image.open(f"{base}/textures/entity/{k}.png").convert("RGBA") for k in ("phoenix", "phoenix_awakened")}', "TEX = {}")
exec(src)
T = Image.open(f"{base}/textures/entity/azure_dragon.png").convert("RGBA")
FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc", 22)
N, SEG, BASE_Y = 10, 12.0, 18.0
def points(time, fast=1.0, coil=1.0):
    p = []; ph = time * 0.12 * fast
    for i in range(N):
        k = min(1.0, i / 2.0)
        p.append((8 * coil * k * math.sin(ph - i * 0.75), BASE_Y + 4 * coil * math.sin(ph * 0.8 - i * 0.6), -54 + i * SEG))
    return p
def aim_rot(a, b):
    d = [b[k] - a[k] for k in range(3)]; L = math.sqrt(sum(v * v for v in d))
    return math.asin(max(-1, min(1, -d[1] / L))), math.atan2(d[0], d[2]), L
def dragon(sc, time, scale=1.0, jaw=0.1, blades=False):
    W = lambda q: (q[0] * scale, 24 - (24 - q[1]) * scale, q[2] * scale)
    p = points(time)
    segfn = []
    for i in range(N - 1):
        xr, yr, L = aim_rot(p[i], p[i + 1])
        seg = tf_of(W, p[i], (xr, yr, 0)); segs = (lambda q, seg=seg, L=L: seg((q[0], q[1], q[2] * L / SEG)))
        sc.box(T, segs, 0, 0, -4, -4, 0, 8, 8, 12)
        sc.box(T, tf_of(segs, (0, -4, 6), (-0.3, 0, 0)), 74, 21, -0.5, -5, -2.5, 1, 5, 5)
        segfn.append(segs)
    for i in range(4):
        side = -1 if i % 2 == 0 else 1
        segs = segfn[1 if i < 2 else 5]
        lx = -1.1 if (blades and i == 0) else 0.6 + math.sin(time * 0.12 + i * 1.6) * 0.35
        leg = tf_of(segs, (side * 3.5, 3, 4), (lx, 0, side * 0.5)); sc.box(T, leg, 26, 21, -1.5, 0, -1.5, 3, 7, 3)
        claw = tf_of(leg, (0, 7, 0)); sc.box(T, claw, 38, 21, -2.5, 0, -2.5, 5, 1, 5)
        if i == 0: sc.box(T, tf_of(claw, (0, 2.5, -1)), 58, 21, -2, -2, -2, 4, 4, 4)
    nd = [p[0][k] - p[1][k] for k in range(3)]; ahead = [p[0][k] + nd[k] for k in range(3)]
    xr, yr, L = aim_rot(p[0], ahead)
    head = tf_of(W, p[0], (-xr, yr + math.pi, 0))
    sc.box(T, head, 40, 0, -5, -4.5, -12, 10, 9, 12); sc.box(T, head, 84, 0, -3, -1.5, -19, 6, 5, 7)
    sc.box(T, tf_of(head, (0, 3.5, -12), (jaw, 0, 0)), 84, 12, -3, 0, -7, 6, 2, 7)
    for side in (-1, 1):
        sc.box(T, tf_of(head, (side * 3, -4.5, -4), (0.7, side * 0.35, 0)), 110, 0, -0.5, -0.5, 0, 1, 1, 7)
        sc.box(T, tf_of(head, (side * 3, 1, -17), (0.1 + math.sin(time * 0.15) * 0.25, side * 0.45, 0)), 0, 21, -0.5, -0.5, 0, 1, 1, 12)
    sc.box(T, tf_of(head, (0, -3, -1), (0.35, 0, 0)), 0, 34, -5, -1.5, 0, 10, 3, 7)
    last, prev = p[-1], p[-2]; beyond = [last[k] + (last[k] - prev[k]) for k in range(3)]
    xr, yr, L = aim_rot(last, beyond)
    sc.box(T, tf_of(W, last, (xr, yr, math.sin(time * 0.2) * 0.3)), 86, 21, -4, -0.5, 0, 8, 1, 10)
def render2(sc, size, S, OY, yaw_deg, pitch_deg, OX=None, bg=(120, 170, 220, 255), boxes=None):
    yaw, pitch = math.radians(yaw_deg), math.radians(pitch_deg)
    def view(q):
        x, y, z = q
        x, z = x*math.cos(yaw) - z*math.sin(yaw), x*math.sin(yaw) + z*math.cos(yaw)
        y, z = y*math.cos(pitch) + z*math.sin(pitch), -y*math.sin(pitch) + z*math.cos(pitch)
        return x, y, z
    img = Image.new("RGBA", size, bg); d = ImageDraw.Draw(img)
    OX = size[0] / 2 if OX is None else OX
    drawn = []
    for pts, col in sc.q:
        v = [view(q) for q in pts]
        drawn.append((sum(q[2] for q in v) / 4, [(OX - q[0] * S, OY + q[1] * S) for q in v], col))
    for _, poly, col in sorted(drawn, key=lambda x: -x[0]): d.polygon(poly, fill=col)
    for (c, w, colr) in boxes or []:
        corners = [(c[0] + sx * w / 2, c[1] + sy * w / 2, c[2] + sz * w / 2) for sx in (-1, 1) for sy in (-1, 1) for sz in (-1, 1)]
        P = [view(q) for q in corners]; P = [(OX - q[0] * S, OY + q[1] * S) for q in P]
        for i in range(8):
            for j in range(i + 1, 8):
                if bin(i ^ j).count("1") == 1: d.line([P[i], P[j]], fill=colr, width=2)
    return img
def hitboxes(time):
    p = points(time); k = 16 / 4.5; L = []
    hx = p[0][0] + (p[0][0] - p[1][0]) * 0.6; hy = p[0][1] + (p[0][1] - p[1][1]) * 0.6; hz = p[0][2] - 7
    L.append(((hx, hy, hz), 3.5 * k, (255, 220, 60)))
    for i in range(N - 1):
        L.append((((p[i][0] + p[i+1][0]) / 2, (p[i][1] + p[i+1][1]) / 2, (p[i][2] + p[i+1][2]) / 2), 2.8 * k, (80, 255, 120)))
    L.append(((p[-1][0], p[-1][1], p[-1][2] + 6), 2.5 * k, (80, 255, 120)))
    return L
sheet = Image.new("RGBA", (1500, 1000), (120, 170, 220, 255)); dd = ImageDraw.Draw(sheet)
s = Scene(); dragon(s, 10.0)
sheet.paste(render2(s, (750, 480), 4.6, 230, -35, -20), (0, 0)); dd.text((14, 450), "비스듬히", fill=(255, 255, 255), font=FONT)
s = Scene(); dragon(s, 30.0, jaw=0.6, blades=True)
sheet.paste(render2(s, (750, 480), 4.6, 230, -150, -10, boxes=hitboxes(30.0)), (750, 0))
dd.text((764, 450), "앞쪽 · 입 벌림·여의주 내밂 · 히트박스(노랑 머리 약점)", fill=(255, 255, 255), font=FONT)
s = Scene(); dragon(s, 50.0); 
sheet.paste(render2(s, (750, 480), 4.6, 230, -90, -60), (0, 500)); dd.text((14, 950), "위에서 (몸이 물결친다)", fill=(255, 255, 255), font=FONT)
s = Scene(); dragon(s, 10.0, scale=4.5); person(s, 60)
sheet.paste(render2(s, (750, 480), 1.0, 300, -35, -15), (750, 500)); dd.text((764, 950), "실제 크기 (4.5배, 약 37블록) · 오른쪽 작은 상자가 사람", fill=(255, 255, 255), font=FONT)
sheet.save(out)
