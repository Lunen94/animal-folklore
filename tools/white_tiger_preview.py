# 백호 미리보기 (WhiteTigerModel 기하 그대로) + 자세들 + 사람 크기 비교 + 부위 히트박스.
import math, sys
from PIL import Image, ImageDraw, ImageFont
base = sys.argv[1]; out = sys.argv[2]
src = open("/home/claude/tools/phoenix_preview.py").read().split("\npanels = []")[0]
src = src.replace('TEX = {k: Image.open(f"{base}/textures/entity/{k}.png").convert("RGBA") for k in ("phoenix", "phoenix_awakened")}', "TEX = {}")
exec(src)
T = Image.open(f"{base}/textures/entity/white_tiger.png").convert("RGBA")
FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc", 22)
def pose_of(name, t):
    p = dict(body_y=10, body_x=0, head_x=0, jaw=0, legs=[0, 0, 0, 0], tail=(-0.9, 0.5, 0.7), tail_y=0)
    sw = math.sin(t * 0.5)
    p["legs"] = [sw * 0.6, -sw * 0.6, -sw * 0.6, sw * 0.6]
    if name == "crouch":
        p.update(body_y=13, legs=[-0.6, -0.6, 0.6, 0.6], head_x=0.2)
    if name == "leap":
        p.update(body_x=-0.15, legs=[-1.1, -1.1, 1.0, 1.0], tail=(-0.2, 0.1, 0.2), jaw=0.5)
    if name == "rest":
        p.update(body_y=18, legs=[-1.5, -1.5, 1.5, 1.5], head_x=0.15, tail=(-0.1, 0.0, 0.3), tail_y=0.6)
    if name == "roar":
        p.update(head_x=-0.6, jaw=0.8)
    if name == "claw":
        p.update(legs=[-1.4, 0.1, 0.0, 0.0])
    return p
def tiger(sc, t, name="walk", scale=1.0, ox=0.0):
    p = pose_of(name, t)
    world = lambda q: (q[0] * scale + ox, 24 - (24 - q[1]) * scale, q[2] * scale)
    body = tf_of(world, (0, p["body_y"], 0), (p["body_x"], 0, 0))
    sc.box(T, body, 0, 0, -5, -5, -11, 10, 10, 22)
    head = tf_of(body, (0, -2, -11), (p["head_x"], 0, 0))
    sc.box(T, head, 64, 0, -4.5, -4, -8, 9, 8, 8)
    sc.box(T, head, 98, 0, -2.5, -0.5, -11, 5, 3, 3)
    sc.box(T, tf_of(head, (0, 2.5, -8), (p["jaw"], 0, 0)), 64, 16, -2.5, 0, -3, 5, 2, 3)
    for sx in (-1, 1):
        sc.box(T, tf_of(head, (sx * 3, -4, -3), (0, 0, sx * 0.2)), 114, 0, -1, -2, -0.5, 2, 2, 1, mirror=sx > 0)
    for i, (sx, sz) in enumerate(((-1, -7), (1, -7), (-1, 8), (1, 8))):
        leg = tf_of(body, (sx * 3, 1, sz), (p["legs"][i], 0, 0))
        sc.box(T, leg, 82, 16, -2, 0, -2, 4, 11, 4)
        sc.box(T, tf_of(leg, (0, 11, 0), (-p["legs"][i], 0, 0)), 98, 16, -2.5, 0, -3.5, 5, 2, 6)
    a, b_, c = p["tail"]
    t1 = tf_of(body, (0, -3, 11), (a, p["tail_y"] + math.sin(t * 0.2) * 0.3, 0)); sc.box(T, t1, 0, 32, -1.5, -1.5, 0, 3, 3, 7)
    t2 = tf_of(t1, (0, 0, 6.5), (b_, 0, 0)); sc.box(T, t2, 0, 32, -1.5, -1.5, 0, 3, 3, 7)
    t3 = tf_of(t2, (0, 0, 6.5), (c, 0, 0)); sc.box(T, t3, 0, 32, -1.5, -1.5, 0, 3, 3, 7)
def render2(sc, size, S, OY, yaw_deg, pitch_deg, boxes=None):
    yaw, pitch = math.radians(yaw_deg), math.radians(pitch_deg)
    def view(q):
        x, y, z = q
        x, z = x*math.cos(yaw) - z*math.sin(yaw), x*math.sin(yaw) + z*math.cos(yaw)
        y, z = y*math.cos(pitch) + z*math.sin(pitch), -y*math.sin(pitch) + z*math.cos(pitch)
        return x, y, z
    img = Image.new("RGBA", size, (52, 60, 70, 255)); d = ImageDraw.Draw(img)
    drawn = []
    for pts, col in sc.q:
        v = [view(q) for q in pts]
        drawn.append((sum(q[2] for q in v) / 4, [(size[0] / 2 - q[0] * S, OY + q[1] * S) for q in v], col))
    for _, poly, col in sorted(drawn, key=lambda x: -x[0]): d.polygon(poly, fill=col)
    for (a, b, c) in boxes or []:
        k = 16 / 6
        corners = [(x, y, z) for x in (a[0], b[0]) for y in (a[1], b[1]) for z in (a[2], b[2])]
        P = [view((x * k, 24 - y * k, -z * k)) for (x, y, z) in corners]
        P = [(size[0] / 2 - q[0] * S, OY + q[1] * S) for q in P]
        for i in range(8):
            for j in range(i + 1, 8):
                if bin(i ^ j).count("1") == 1: d.line([P[i], P[j]], fill=c, width=2)
    return img
def hitboxes():
    u = 6 / 16; L = []
    def part(mx, my, mz, w, h, c=(80, 255, 120)):
        cx, cy, cz = mx * u, (24 - my) * u, -mz * u
        L.append(((cx - w/2, cy - h/2, cz - w/2), (cx + w/2, cy + h/2, cz + w/2), c))
    part(0, 7, -16, 3.5, 3.5, (255, 220, 60)); part(0, 15, -7, 4.5, 6.5); part(0, 15, 8, 4.5, 6.5)
    part(0, 11, 14, 2, 2); part(0, 15, 19, 2, 2); part(0, 12, 24.5, 2, 2)
    L.append(((-2.25, 0, -2.25), (2.25, 7, 2.25), (255, 60, 60)))
    return L
panels = []
for name, lab, yaw in (("walk", "걷기", -40), ("crouch", "덮치기 준비 (몸을 낮춤)", -90), ("leap", "덮치기 (공중)", -90),
                       ("claw", "발톱 할퀴기", -30), ("roar", "포효", -60), ("rest", "엎드려 쉬기", -40)):
    s = Scene(); tiger(s, 3.0, name)
    panels.append((lab, render2(s, (440, 380), 9, 130, yaw, -15)))
W = 3 * 440
sheet = Image.new("RGBA", (W, 2 * 410 + 420), (52, 60, 70, 255)); dd = ImageDraw.Draw(sheet)
for i, (lab, p) in enumerate(panels):
    x, y = (i % 3) * 440, (i // 3) * 410
    sheet.paste(p, (x, y)); dd.text((x + 12, y + 380), lab, fill=(240, 240, 240), font=FONT)
s = Scene(); tiger(s, 3.0); 
sheet.paste(render2(s, (660, 400), 9, 150, -40, -18, hitboxes()), (0, 830))
dd.text((12, 1205), "히트박스: 빨강 본체 · 노랑 머리(약점 1.5배) · 초록 가슴·엉덩이·꼬리", fill=(240, 240, 240), font=FONT)
s = Scene(); tiger(s, 3.0, scale=6.0); person(s, 120)
sheet.paste(render2(s, (660, 400), 1.6, 330, -40, -12), (660, 830))
dd.text((672, 1205), "실제 크기 (6배) · 오른쪽 작은 상자가 사람(키 1.8블록)", fill=(240, 240, 240), font=FONT)
items = Image.open("/tmp/wt_items.png").resize((305, 55)); 
sheet.save(out)
