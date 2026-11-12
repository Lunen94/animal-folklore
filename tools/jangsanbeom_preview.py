import math, sys
from PIL import Image, ImageDraw, ImageFont
base = sys.argv[1]; out = sys.argv[2]
src = open("/home/claude/tools/phoenix_preview.py").read().split("\npanels = []")[0]
src = src.replace('TEX = {k: Image.open(f"{base}/textures/entity/{k}.png").convert("RGBA") for k in ("phoenix", "phoenix_awakened")}', "TEX = {}")
exec(src)
T = Image.open(f"{base}/textures/entity/jangsanbeom.png").convert("RGBA")
FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc", 20)
def jsb(sc, t, scale=1.6, ox=0.0):
    W = lambda q: (q[0] * scale + ox, 24 - (24 - q[1]) * scale, q[2] * scale)
    body = tf_of(W, (0, 12, 0)); sc.box(T, body, 0, 0, -3, -3, -6, 6, 6, 12); sc.box(T, body, 0, 18, -3.5, -3.5, -6.5, 7, 9, 13)
    head = tf_of(W, (0, 10, -6), (0.25, 0, math.sin(t * 0.05) * 0.15)); sc.box(T, head, 36, 0, -3, -3, -6, 6, 6, 6); sc.box(T, head, 0, 40, -3.5, -3.8, -6.5, 7, 9, 7)
    sw = math.cos(t * 0.9) * 0.6
    for i, (x, z) in enumerate(((-2.5, -4.5), (2.5, -4.5), (-2.5, 4.5), (2.5, 4.5))):
        sc.box(T, tf_of(W, (x, 13, z), (sw if i in (0, 3) else -sw, 0, 0)), 40, 18, -1, 0, -1, 2, 11, 2)
def render2(sc, size, S, OY, yaw_deg, pitch_deg):
    yaw, pitch = math.radians(yaw_deg), math.radians(pitch_deg)
    def view(q):
        x, y, z = q
        x, z = x*math.cos(yaw) - z*math.sin(yaw), x*math.sin(yaw) + z*math.cos(yaw)
        y, z = y*math.cos(pitch) + z*math.sin(pitch), -y*math.sin(pitch) + z*math.cos(pitch)
        return x, y, z
    img = Image.new("RGBA", size, (30, 34, 40, 255)); d = ImageDraw.Draw(img)
    drawn = []
    for pts, col in sc.q:
        v = [view(q) for q in pts]
        drawn.append((sum(q[2] for q in v) / 4, [(size[0] / 2 - q[0] * S, OY + q[1] * S) for q in v], col))
    for _, poly, col in sorted(drawn, key=lambda x: -x[0]): d.polygon(poly, fill=col)
    return img
panels = []
for lab, yaw, pitch in (("비스듬히", -35, -15), ("정면 (털 사이로 얼굴)", 180, -5), ("옆", -90, -5)):
    s = Scene(); jsb(s, 2.0); panels.append((lab, render2(s, (380, 360), 9, 80, yaw, pitch)))
s = Scene(); jsb(s, 2.0, ox=-12); person(s, 10)
panels.append(("사람과 크기 비교", render2(s, (380, 360), 6, 160, -30, -10)))
sheet = Image.new("RGBA", (4 * 380, 480), (30, 34, 40, 255)); dd = ImageDraw.Draw(sheet)
for i, (lab, p) in enumerate(panels):
    sheet.paste(p, (i * 380, 0)); dd.text((i * 380 + 10, 362), lab, fill=(240, 240, 240), font=FONT)
items = Image.open("/tmp/jsb_items.png"); sheet.paste(items, (10, 365 + 0 * 0 + 0) if False else (4 * 380 - items.width - 10, 362))
sheet.save(out)
