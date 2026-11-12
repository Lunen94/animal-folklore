# 화서·살라만더 미리보기 (모델 기하 그대로, 걷는 중간 자세) + 사람 크기 비교.
import math, sys
from PIL import Image, ImageDraw, ImageFont
base = sys.argv[1]; out = sys.argv[2]
src = open("/home/claude/tools/phoenix_preview.py").read().split("panels = []")[0]
src = src.replace('TEX = {k: Image.open(f"{base}/textures/entity/{k}.png").convert("RGBA") for k in ("phoenix", "phoenix_awakened")}', "TEX = {}")
exec(src)
exec(open("/home/claude/tools/vermilion_preview.py").read().split("def render2")[1].join(["def render2", ""]).split("panels = []")[0]) if False else None
def render2(sc, size, S, OY, yaw_deg, pitch_deg):
    yaw, pitch = math.radians(yaw_deg), math.radians(pitch_deg)
    def view(p):
        x, y, z = p
        x, z = x*math.cos(yaw) - z*math.sin(yaw), x*math.sin(yaw) + z*math.cos(yaw)
        y, z = y*math.cos(pitch) + z*math.sin(pitch), -y*math.sin(pitch) + z*math.cos(pitch)
        return x, y, z
    img = Image.new("RGBA", size, (40, 30, 34, 255)); d = ImageDraw.Draw(img)
    drawn = []
    for pts, col in sc.q:
        v = [view(p) for p in pts]
        drawn.append((sum(p[2] for p in v) / 4, [(size[0] / 2 - p[0] * S, OY + p[1] * S) for p in v], col))
    for _, poly, col in sorted(drawn, key=lambda x: -x[0]): d.polygon(poly, fill=col)
    return img
FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc", 20)
RAT = Image.open(f"{base}/textures/entity/fire_rat.png").convert("RGBA")
SAL = Image.open(f"{base}/textures/entity/salamander.png").convert("RGBA")
I = lambda p: p
def rat(sc, t, fleeing=False, ox=0.0):
    W = lambda p: (p[0] + ox, p[1], p[2])
    body = tf_of(W, (0, 20.5, 0)); sc.box(RAT, body, 0, 0, -2, -1.5, -3.5, 4, 3, 7)
    for i in range(3):
        sc.box(RAT, tf_of(body, (0, -1.5, -2 + i * 2), (0.4, 0, 0)), 26, 10, -0.5, -3, -1, 1, 3, 2)
    t1 = tf_of(body, (0, -0.5, 3.5), (0.5 if fleeing else 0.15, math.sin(t * 0.25) * 0.3, 0)); sc.box(RAT, t1, 0, 10, -0.5, -0.5, 0, 1, 1, 6)
    t2 = tf_of(t1, (0, 0, 5.5), (0.4, 0, 0)); sc.box(RAT, t2, 0, 10, -0.5, -0.5, 0, 1, 1, 6)
    sc.box(RAT, tf_of(t2, (0, 0, 6)), 14, 10, -1, -3, -1, 2, 3, 2)
    hd = tf_of(W, (0, 20, -3.5)); sc.box(RAT, hd, 22, 0, -1.5, -1.5, -4, 3, 3, 4); sc.box(RAT, hd, 36, 0, -1, -0.5, -6, 2, 2, 2)
    for side in (-1, 1):
        sc.box(RAT, tf_of(hd, (side * 1.3, -1.5, -1.5), (0, 0, side * 0.3)), 44, 0, -1, -2, -0.5, 2, 2, 1, mirror=side > 0)
        for z in (-2.5, 2.5): sc.box(RAT, tf_of(W, (side * 1.4, 22, z)), 22, 10, -0.5, 0, -0.5, 1, 2, 1)
def sal(sc, t, spitting=False, ox=0.0):
    W = lambda p: (p[0] + ox, p[1], p[2])
    body = tf_of(W, (0, 21, 0), (0, 0.15, 0)); sc.box(SAL, body, 0, 0, -2.5, -1.5, -5, 5, 3, 10)
    hd = tf_of(body, (0, -0.2, -5), (-0.25 if spitting else 0, -0.2, 0)); sc.box(SAL, hd, 30, 0, -2.5, -1.5, -5, 5, 2, 5)
    sc.box(SAL, tf_of(hd, (0, 0.5, -0.5), (0.6 if spitting else 0, 0, 0)), 30, 7, -2, 0, -4, 4, 1, 4)
    for i in range(3): sc.box(SAL, tf_of(body, (0, -1.5, -3 + i * 3), (0.3, 0, 0)), 48, 13, -0.5, -2, -1, 1, 2, 2)
    a = tf_of(body, (0, -0.3, 5), (0, -0.2, 0)); sc.box(SAL, a, 0, 13, -1.5, -1, 0, 3, 2, 6)
    b = tf_of(a, (0, 0.2, 5.5), (0, -0.3, 0)); sc.box(SAL, b, 18, 13, -1, -1, 0, 2, 2, 6)
    c = tf_of(b, (0, 0.3, 5.5), (0, -0.35, 0)); sc.box(SAL, c, 34, 13, -0.5, -0.5, 0, 1, 1, 6)
    for i, (side, z) in enumerate(((-1, -3.5), (1, -3.5), (-1, 3.5), (1, 3.5))):
        leg = tf_of(body, (side * 2.5, 0.5, z), (0, 0.3 * (1 if i in (0, 3) else -1), 0))
        sc.box(SAL, leg, 46, 7, -3 if side < 0 else 0, -0.5, -0.5, 3, 1, 1, mirror=side > 0)
        sc.box(SAL, tf_of(leg, (side * 2.5, 0, 0)), 54, 7, -0.5, 0, -0.5, 1, 2, 1)
panels = []
s = Scene(); rat(s, 4.0); panels.append(("화서 (불쥐)", render2(s, (420, 360), 16, -130, -35, -20)))
s = Scene(); rat(s, 4.0, True); panels.append(("화서 · 도망칠 때 (꼬리 불꽃)", render2(s, (420, 360), 16, -130, -120, -15)))
s = Scene(); sal(s, 4.0); panels.append(("살라만더", render2(s, (420, 360), 13, -110, -35, -25)))
s = Scene(); sal(s, 4.0, True); panels.append(("살라만더 · 불덩이 뱉기 직전", render2(s, (420, 360), 13, -110, -150, -20)))
for _, p in panels: pass
W_ = sum(p.width for _, p in panels)
sheet = Image.new("RGBA", (W_, 760), (40, 30, 34, 255)); dd = ImageDraw.Draw(sheet); x = 0
for lab, p in panels:
    sheet.paste(p, (x, 0)); dd.text((x + 12, 330), lab, fill=(240, 220, 200), font=FONT); x += p.width
s = Scene(); rat(s, 4.0, ox=-30); sal(s, 4.0, ox=-6); person(s, 22)
sheet.paste(render2(s, (W_ - 640, 340), 6, 150, -30, -15), (0, 370))
dd.text((12, 720), "크기 비교: 화서 · 살라만더 · 사람(키 1.8블록)", fill=(240, 220, 200), font=FONT)
items = Image.open("/tmp/fire_gear_items.png"); sheet.paste(items, (W_ - items.width - 10, 380))
sheet.save(out)
