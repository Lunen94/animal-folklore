# 현무 미리보기 (BlackTortoiseModel 기하 그대로) + 사람 크기 비교 + 해저 신전 단면.
import math, sys
from PIL import Image, ImageDraw, ImageFont
base = sys.argv[1]; out = sys.argv[2]
src = open("/home/claude/tools/phoenix_preview.py").read().split("panels = []")[0]
src = src.replace('TEX = {k: Image.open(f"{base}/textures/entity/{k}.png").convert("RGBA") for k in ("phoenix", "phoenix_awakened")}', "TEX = {}")
exec(src)
TEXB = Image.open(f"{base}/textures/entity/black_tortoise.png").convert("RGBA")
FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc", 22)
# 뱀의 몸 마디 점 (모델 좌표, y 아래가 +). Java BlackTortoiseModel.SNAKE 와 같다.
SNAKE = [(0, 18, 9.5), (3, 16, 13), (7, 14, 10), (7.5, 13, 4), (5, 11, -1), (0, 9.5, -3), (-5, 11, -4),
         (-7.5, 13, -7), (-7, 10, -11), (-5, 6, -14), (-2, 3.5, -18), (0, 4.5, -22), (0, 8, -25)]
def snake_points(t, strike=0.0):
    pts = []
    n = len(SNAKE)
    for i, (x, y, z) in enumerate(SNAKE):
        k = max(0.0, (i - 7) / (n - 8))          # 앞쪽 마디일수록 크게 흔들린다
        x += math.sin(t * 0.12 + i * 0.6) * 0.8 * k
        y += math.sin(t * 0.09 + i * 0.5) * 0.6 * k - strike * 4.0 * k
        z += -strike * 6.0 * k
        pts.append((x, y, z))
    return pts
def tortoise(sc, t, scale=1.0, shell=False, swim=False, strike=0.0, ox=0.0):
    world = lambda p: (p[0] * scale + ox, 24 - (24 - p[1]) * scale, p[2] * scale)
    drop = 3 if shell else 0
    body = tf_of(world, (0, 19 + drop, 0), (0.15 if swim else 0, 0, 0))
    sc.box(TEXB, body, 0, 0, -7, -1, -8, 14, 2, 16)
    sc.box(TEXB, body, 60, 0, -6.5, -4, -7.5, 13, 3, 15)
    sc.box(TEXB, body, 0, 18, -5.5, -7, -6, 11, 3, 12)
    sc.box(TEXB, body, 46, 18, -3.5, -9, -4, 7, 2, 8)
    for z in (-3.5, -1, 1.5):
        sc.box(TEXB, body, 76, 18, -1.5, -10, z, 3, 1, 3)
    neck = tf_of(body, (0, -2, -7.5 + (5 if shell else 0)), (0.1, 0, 0))
    sc.box(TEXB, neck, 88, 18, -2, -2, -5, 4, 4, 5)
    head = tf_of(neck, (0, 0, -5), (-0.1, 0, 0))
    sc.box(TEXB, head, 0, 33, -2.5, -2.5, -6, 5, 4, 6)
    sc.box(TEXB, tf_of(head, (0, 1.5, -0.5)), 22, 33, -2, 0, -5, 4, 1, 5)
    for sx in (-1, 1):
        for sz in (-1, 1):
            r = (0, 0, sx * (0.6 + math.sin(t * 0.2 + sz) * 0.4)) if swim else (math.sin(t * 0.1 + sx * sz) * 0.2, 0, 0)
            leg = tf_of(body, (sx * 5, 1 - (4 if shell else 0), sz * 5), r)
            sc.box(TEXB, leg, 40, 33, -2, 0, -2, 4, 5, 4)
    sc.box(TEXB, tf_of(body, (0, -1, 8)), 56, 33, -1, -1, 0, 2, 2, 3)
    pts = [(x, y + drop, z) for (x, y, z) in snake_points(t, strike)]
    for i in range(len(pts) - 1):
        a, b = pts[i], pts[i + 1]
        d = [b[k] - a[k] for k in range(3)]
        L = math.sqrt(sum(v * v for v in d))
        seg = tf_of(world, a, (math.asin(-d[1] / L), math.atan2(d[0], d[2]), 0))
        segs = lambda p, seg=seg, L=L: seg((p[0], p[1], p[2] * L / 5.0))
        sc.box(TEXB, segs, 66, 33, -1, -1, 0, 2, 2, 5)
    b = pts[-1]
    tgt = (0, 15 + drop, -21)
    d = [tgt[k] - b[k] for k in range(3)]; L = math.sqrt(sum(v * v for v in d))
    sh = tf_of(world, b, (math.asin(-d[1] / L), math.atan2(d[0], d[2]), 0))
    sc.box(TEXB, sh, 80, 33, -1.5, -1, 0, 3, 2, 5)
    sc.box(TEXB, tf_of(sh, (0, 1, 0.5), (0.35 if strike else 0.1, 0, 0)), 96, 33, -1.5, 0, 0, 3, 1, 4)
def render2(sc, size, S, OY, yaw_deg, pitch_deg):
    yaw, pitch = math.radians(yaw_deg), math.radians(pitch_deg)
    def view(p):
        x, y, z = p
        x, z = x*math.cos(yaw) - z*math.sin(yaw), x*math.sin(yaw) + z*math.cos(yaw)
        y, z = y*math.cos(pitch) + z*math.sin(pitch), -y*math.sin(pitch) + z*math.cos(pitch)
        return x, y, z
    img = Image.new("RGBA", size, (16, 34, 48, 255)); d = ImageDraw.Draw(img)
    drawn = []
    for pts, col in sc.q:
        v = [view(p) for p in pts]
        drawn.append((sum(p[2] for p in v) / 4, [(size[0] / 2 - p[0] * S, OY + p[1] * S) for p in v], col))
    for _, poly, col in sorted(drawn, key=lambda x: -x[0]): d.polygon(poly, fill=col)
    return img
panels = []
s = Scene(); tortoise(s, 3.0); panels.append(("비스듬히", render2(s, (560, 480), 12, 70, -40, -20)))
s = Scene(); tortoise(s, 3.0); panels.append(("옆", render2(s, (560, 480), 12, 100, -90, -5)))
s = Scene(); tortoise(s, 3.0); panels.append(("앞에서 (거북과 뱀이 마주 본다)", render2(s, (560, 480), 12, 100, 180, -10)))
W = sum(p.width for _, p in panels)
sheet = Image.new("RGBA", (W, 1000), (16, 34, 48, 255)); dd = ImageDraw.Draw(sheet); x = 0
for lab, p in panels:
    sheet.paste(p, (x, 0)); dd.text((x + 14, 440), lab, fill=(220, 236, 240), font=FONT); x += p.width
s = Scene(); tortoise(s, 6.0, shell=True, ox=-40); tortoise(s, 6.0, strike=1.0, ox=20)
panels2 = [("등딱지 숨기", None)]
sheet.paste(render2(s, (W // 2, 480), 6, 230, -40, -18), (0, 490))
dd.text((14, 950), "등딱지 숨기 · 뱀의 독니 (내리무는 순간)", fill=(220, 236, 240), font=FONT)
s = Scene(); tortoise(s, 3.0, scale=10.0); person(s, 150)
sheet.paste(render2(s, (W // 2, 480), 1.05, 400, -40, -15), (W // 2, 490))
dd.text((W // 2 + 14, 950), "실제 크기 (10배) · 오른쪽 작은 상자가 사람(키 1.8블록)", fill=(220, 236, 240), font=FONT)
sheet.save(out)
