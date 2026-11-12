import math, sys
_src = open("/home/claude/tools/folk4_preview.py").read().split("panels = []")[0]
exec(_src)  # 렌더러 함수만 빌려 쓴다
from PIL import Image, ImageDraw, ImageFont
base = sys.argv[1]; out = sys.argv[2]
FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc", 20)
tex = Image.open(f"{base}/textures/entity/bulgasari.png").convert("RGBA")
def bulga(q, ox, scale=1.0, eating=0.0):
    W = place(ox, scale)
    body = tf(W, (0, 11, 2)); box(q, tex, body, 0, 0, -5, -5, -8, 10, 9, 16)
    for i in range(5):
        for side in (-1, 1): box(q, tex, tf(body, (side * 2, -5, -6 + i * 3), (0.35, 0, side * 0.3)), 24, 25, -0.5, -3, -0.5, 1, 3, 1)
    box(q, tex, tf(body, (0, -3, 8), (0.4, 0, 0)), 16, 25, -1, 0, -1, 2, 8, 2)
    head = tf(W, (0, 9, -6), (eating * 0.6, -0.3, 0))
    box(q, tex, head, 52, 0, -4, -4, -7, 8, 7, 7); box(q, tex, head, 110, 0, -3.5, 1, -8, 1, 1, 3); box(q, tex, head, 110, 0, 2.5, 1, -8, 1, 1, 3)
    box(q, tex, tf(head, (-4, -2, -3), (0, -0.5, -0.3)), 118, 0, -1, -2, -1.5, 1, 4, 3); box(q, tex, tf(head, (4, -2, -3), (0, 0.5, 0.3)), 118, 0, 0, -2, -1.5, 1, 4, 3)
    t1 = tf(head, (0, 0, -7), (0.15 - eating * 0.6, 0, 0)); box(q, tex, t1, 82, 0, -1.5, 0, -1.5, 3, 4, 3)
    t2 = tf(t1, (0, 4, 0), (0.15 - eating * 0.9, 0, 0)); box(q, tex, t2, 94, 0, -1, 0, -1, 2, 4, 2)
    box(q, tex, tf(t2, (0, 4, 0), (0.2 - eating, 0, 0)), 102, 0, -1, 0, -1, 2, 3, 2)
    for (x, z) in ((-3, -3.5), (3, -3.5), (-3, 7.5), (3, 7.5)): box(q, tex, tf(W, (x, 15, z)), 0, 25, -2, 0, -2, 4, 9, 4, mirror=x > 0)
panels = []
q = []; bulga(q, -10); person(q, 14); panels.append(("불가사리 (처음 크기, 사람과 비교)", render(q, (460, 440), 6, 250)))
q = []; bulga(q, 0, eating=1.0); panels.append(("철광석을 먹는 중", render(q, (420, 440), 9, 200)))
q = []; bulga(q, -6, 2.0); person(q, 26); panels.append(("쇠를 잔뜩 먹고 2배로 자람", render(q, (500, 440), 4.2, 330)))
W = sum(p.width for _, p in panels)
sheet = Image.new("RGBA", (W, 480), (30, 34, 32, 255)); dd = ImageDraw.Draw(sheet); x = 0
for lab, p in panels:
    sheet.paste(p, (x, 0)); dd.text((x + 12, 448), lab, fill=(230, 220, 190), font=FONT); x += p.width
sheet.save(out)
