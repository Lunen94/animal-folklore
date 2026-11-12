# 현무·주작 위에 부위 히트박스(초록 선)와 본체 히트박스(빨간 선)를 겹쳐 그린다. (엔티티 코드의 tickParts 와 같은 계산)
import math, sys
from PIL import Image, ImageDraw, ImageFont
base = sys.argv[1]; out = sys.argv[2]
ns = {"__name__": "x"}
src = open("/home/claude/tools/black_tortoise_preview.py").read().split("\npanels = []")[0]
sys.argv = ["x", base, "/tmp/_"]
exec(src, ns)
vb = open("/home/claude/tools/vermilion_preview.py").read().split("\ndef render2")[0]
vb = vb.split("\nexec(src)")[1]
exec(vb, ns)
Scene, tortoise, bird, person = ns["Scene"], ns["tortoise"], ns["bird"], ns["person"]
FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc", 22)
def boxes_turtle():
    u = 10 / 16; L = []
    def part(mx, my, mz, w, h, c=(80, 255, 120)):
        cx, cy, cz = mx * u, (24 - my) * u, -mz * u       # 블록 단위 (x 왼쪽, y 위, z 앞)
        L.append(((cx - w/2, cy - h/2, cz - w/2), (cx + w/2, cy + h/2, cz + w/2), c))
    part(0, 16.5, -16.5, 3.5, 3.5, (255, 220, 60)); part(0, 17, -10, 3, 3); part(0, 11.5, 0, 6.5, 3)
    for p in [(3, 16, 13), (7, 14, 10), (7.5, 13, 4), (5, 11, -1), (0, 9.5, -3), (-5, 11, -4), (-7.5, 13, -7), (-7, 10, -11), (-5, 6, -14), (-2, 3.5, -18), (0, 4.5, -22)]:
        part(*p, 2, 2)
    part(0, 9, -25.5, 2.5, 2.5, (255, 220, 60))
    L.append(((-4.5, 0, -4.5), (4.5, 7, 4.5), (255, 60, 60)))
    return L, 16 / 10
def boxes_bird(t):
    u = 6 / 16; L = []
    def part(mx, my, mz, w, h, c=(80, 255, 120)):
        cx, cy, cz = mx * u, (24 - my) * u - 1.5, -mz * u
        L.append(((cx - w/2, cy - h/2, cz - w/2), (cx + w/2, cy + h/2, cz + w/2), c))
    speed = 0.22; flap = math.sin(t * speed); lag = math.sin(t * speed - 0.8)
    inner = 0.15 + flap * 0.55; outer = lag * 0.4
    part(0, 9, -17, 2, 2, (255, 220, 60)); part(0, 12, -11, 1.6, 1.6)
    for sx in (-1, 1):
        jx, jy = 3 + 12 * math.cos(inner), 13.5 - 12 * math.sin(inner)
        part(sx * (3 + 6 * math.cos(inner)), 13.5 - 6 * math.sin(inner), 2, 3.5, 3)
        part(sx * (jx + 6 * math.cos(inner + outer)), jy - 6 * math.sin(inner + outer), 4.5, 3.5, 3)
        part(sx * (jx + 16 * math.cos(inner + outer)), jy - 16 * math.sin(inner + outer), 6, 3.5, 3)
        part(sx * 3.5, 15, 12.5, 2.2, 2); part(sx * 6, 14, 21.5, 2.2, 2); part(sx * 8, 11.5, 30, 2.2, 2)
    part(0, 15, 11, 3, 1.5)
    L.append(((-2, 0, -2), (2, 3, 2), (255, 60, 60)))
    return L, 16 / 6
def render(sc, boxes, unit_to_model, size, S, OY, yaw_deg, pitch_deg):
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
    k = unit_to_model   # 블록 -> 모델 장면 단위 (장면은 모델 좌표 1:1, y 아래가 +, 발 = 24, 앞 = -z)
    for (a, b, c) in boxes:
        corners = [(x, y, z) for x in (a[0], b[0]) for y in (a[1], b[1]) for z in (a[2], b[2])]
        P = [view((x * k, 24 - y * k, -z * k)) for (x, y, z) in corners]
        P = [(size[0] / 2 - p[0] * S, OY + p[1] * S) for p in P]
        for i in range(8):
            for j in range(i + 1, 8):
                if bin(i ^ j).count("1") == 1: d.line([P[i], P[j]], fill=c, width=2)
    return img
s = ns["Scene"](); tortoise(s, 3.0, scale=1.0)
bt, kt = boxes_turtle()
im1 = render(s, bt, kt, (800, 560), 14, 120, -40, -20)
s = ns["Scene"](); bird(s, 3.0, 1.0)
bb, kb = boxes_bird(3.0)
im2 = render(s, bb, kb, (800, 560), 9, 230, -35, -18)
sheet = Image.new("RGBA", (1600, 600), (16, 34, 48, 255)); sheet.paste(im1, (0, 0)); sheet.paste(im2, (800, 0))
dd = ImageDraw.Draw(sheet)
dd.text((14, 565), "현무: 빨강 = 본체, 노랑 = 약점(거북 머리 1.5배·뱀 머리 1.25배), 초록 = 부위", fill=(230, 240, 240), font=FONT)
dd.text((814, 565), "주작: 빨강 = 본체, 노랑 = 약점(머리 1.5배), 초록 = 날개·꼬리 (날갯짓 따라 움직임)", fill=(230, 240, 240), font=FONT)
sheet.save(out)
