# 멸종·설화 동물 모델 미리보기 (상자 표 + 텍스처로 옆/앞/비스듬히 그림). 실행: python3 tools/ancient_preview.py [종류…]
import math, os, sys
from PIL import Image, ImageDraw
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ancient_gen as G
from sea_gen import A, faces


def rot(rx, ry, rz):
    cx, sx, cy, sy, cz, sz = math.cos(rx), math.sin(rx), math.cos(ry), math.sin(ry), math.cos(rz), math.sin(rz)
    Rx = [[1, 0, 0], [0, cx, -sx], [0, sx, cx]]
    Ry = [[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]
    Rz = [[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]]
    def mm(a, b): return [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]
    return mm(mm(Rz, Ry), Rx)


def mv(m, v): return [sum(m[i][k] * v[k] for k in range(3)) for i in range(3)]


def world(parts):
    T = {}
    for q in parts:
        R = rot(*q["rot"]); t = list(q["pivot"])
        if q["parent"]:
            PR, Pt = T[q["parent"]]
            t = [Pt[i] + mv(PR, t)[i] for i in range(3)]
            R = [[sum(PR[i][k] * R[k][j] for k in range(3)) for j in range(3)] for i in range(3)]
        T[q["name"]] = (R, t)
    return T


def render(kind, scale=6):
    parts, leg = G.SHAPES[kind]()
    G.allocate(parts)
    tex = Image.open(os.path.join(A, "textures", "entity", f"{kind}.png")).convert("RGBA")
    T = world(parts)
    polys = []
    for q in parts:
        R, t = T[q["name"]]
        (x, y, z), (w, h, d) = q["origin"], q["size"]
        u, v = q["uv"]
        fr = faces(u, v, w, h, d)
        def P(a, b, c): return [t[i] + mv(R, [x + a, y + b, z + c])[i] for i in range(3)]
        quads = {"north": [P(0, 0, 0), P(w, 0, 0), P(w, h, 0), P(0, h, 0)], "south": [P(0, 0, d), P(w, 0, d), P(w, h, d), P(0, h, d)],
                 "west": [P(0, 0, 0), P(0, 0, d), P(0, h, d), P(0, h, 0)], "east": [P(w, 0, 0), P(w, 0, d), P(w, h, d), P(w, h, 0)],
                 "top": [P(0, 0, 0), P(w, 0, 0), P(w, 0, d), P(0, 0, d)], "bottom": [P(0, h, 0), P(w, h, 0), P(w, h, d), P(0, h, d)]}
        for k, pts in quads.items():
            fx, fy, fw, fh = fr[k]
            reg = tex.crop((fx, fy, fx + max(1, fw), fy + max(1, fh))).resize((1, 1), Image.BOX).getpixel((0, 0))
            polys.append((pts, reg[:3] if reg[3] else (255, 0, 255)))
    views = []
    for name, yaw, pitch in (("side", math.pi / 2, 0), ("front", 0, 0), ("3/4", 0.7, 0.35)):
        M = rot(pitch, yaw, 0)
        proj = [([mv(M, p) for p in pts], col) for pts, col in polys]
        xs = [p[0] for pts, _ in proj for p in pts]; ys = [p[1] for pts, _ in proj for p in pts]
        W, H = int((max(xs) - min(xs)) * scale) + 20, int((max(ys) - min(ys)) * scale) + 20
        im = Image.new("RGB", (W, H), (200, 220, 240)); dr = ImageDraw.Draw(im)
        for pts, col in sorted(proj, key=lambda pc: -sum(p[2] for p in pc[0]) / 4):
            dr.polygon([((p[0] - min(xs)) * scale + 10, (p[1] - min(ys)) * scale + 10) for p in pts], fill=col, outline=(0, 0, 0))
        views.append(im)
    W = sum(v.width for v in views) + 10 * len(views); H = max(v.height for v in views)
    out = Image.new("RGB", (W, H + 20), (255, 255, 255)); x = 0
    for v in views:
        out.paste(v, (x, 20)); x += v.width + 10
    ImageDraw.Draw(out).text((4, 4), kind, fill=(0, 0, 0))
    return out


if __name__ == "__main__":
    kinds = sys.argv[1:] or list(G.SHAPES)
    ims = [render(k) for k in kinds]
    W = max(i.width for i in ims); H = sum(i.height for i in ims)
    sheet = Image.new("RGB", (W, H), (255, 255, 255)); y = 0
    for i in ims:
        sheet.paste(i, (0, y)); y += i.height
    sheet.save("/tmp/ancient_preview.png"); print(sheet.size)
