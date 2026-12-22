# 파프니르 (norse/client/FafnirModel.java): 모델 표 하나로 자바 모델·텍스처(256x256)·부위 판정 상자를 함께 만든다.
# 실행: python3 tools/fafnir_gen.py [미리보기.png]
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import Tex, D, faces
from wfolk_gen import save
from pattern_lib import vnoise, tone, mix

# 이름: (부모, 축점(x,y,z), 회전(x,y,z), [(x,y,z,w,h,d,칠)...])   Y=24 땅, 앞 -Z
P = {}
def part(name, parent, off, rot, *boxes): P[name] = (parent, off, rot, list(boxes))

part("body", None, (0, 11.4, 2), (0, 0, 0), (-7, -5, -13, 14, 11, 13, "hide"), (-6, 6, -11, 12, 1, 11, "gold"))
part("rump", "body", (0, 0, -1), (0, 0, 0), (-7.5, -5.5, 0, 15, 12, 14, "hide"))
part("neck0", "body", (0, -1, -12), (-0.35, 0, 0), (-5, -5, -9, 10, 10, 9, "hide"))
part("neck1", "neck0", (0, 0, -8), (-0.2, 0, 0), (-4, -4, -8, 8, 8, 8, "hide"))
part("head", "neck1", (0, 0, -7), (0.55, 0, 0), (-5, -4, -9, 10, 7, 9, "skull"), (-4, -2, -18, 8, 5, 9, "snout"), (-5.5, -5, -9.5, 4, 2, 6, "horn"), (1.5, -5, -9.5, 4, 2, 6, "horn"))
part("jaw", "head", (0, 3, -7), (0.08, 0, 0), (-3.5, 0, -10, 7, 2, 11, "jaw"))
for s, n in ((-1, "r"), (1, "l")):
    part(n + "_horn", "head", (s * 4, -3.5, -2), (0.35, s * 0.3, 0), (-1.5, -1.5, 0, 3, 3, 7, "horn"))
    part(n + "_horn_tip", n + "_horn", (0, 0, 6.5), (0.5, 0, 0), (-1, -1, 0, 2, 2, 7, "horn"))
    part(n + "_fang", "head", (s * 3, 2.5, -16.5), (0, 0, 0), (-0.5, 0, -0.5, 1, 3, 1, "bone"))
    part(n + "_arm", "body", (s * 6.5, 1, -8), (0.35, 0, s * -0.35), (-2.5, -1, -3, 5, 8, 6, "hide"))
    part(n + "_fore", n + "_arm", (0, 6.5, 0), (-0.6, 0, s * 0.35), (-2, 0, -2, 4, 6, 5, "hide"))
    part(n + "_hand", n + "_fore", (0, 5, 0), (0.25, 0, 0), (-3, 0, -5, 6, 2, 7, "foot"))
    part(n + "_leg", "rump", (s * 7, 0, 8), (-0.3, 0, s * -0.3), (-3, -2, -4, 6, 9, 8, "hide"))
    part(n + "_shin", n + "_leg", (0, 6, 1), (0.6, 0, s * 0.3), (-2, 0, -2, 4, 6, 5, "hide"))
    part(n + "_foot", n + "_shin", (0, 5, 0), (-0.3, 0, 0), (-3, 0, -5, 6, 2, 7, "foot"))
part("ring", "l_horn", (0, 0, 3), (0, 0, 0), (-2, -2, 0, 4, 4, 1, "ring"))        # 안드바리의 반지: 왼뿔에 끼었다
seg = [(12, 10, 12), (10, 8, 12), (8, 7, 12), (6, 5, 12), (4, 4, 11), (3, 3, 10)]
for i, (w, h, l) in enumerate(seg):
    part(f"tail{i}", "rump" if i == 0 else f"tail{i-1}", (0, 0.5, 13) if i == 0 else (0, 0.3, seg[i - 1][2] - 0.5), ((-0.12, -0.06, 0.04, 0.08, 0.06, 0.0)[i], 0, 0), (-w / 2, -h / 2, 0, w, h, l, "hide"))
def spine(name, parent, y, z, h): part(name, parent, (0, y, z), (-0.45, 0, 0), (-1, -h, -1.5, 2, h, 3, "spine"))
for i, (z, h) in enumerate(((-11, 4), (-6.5, 5), (-2, 6))): spine(f"spine{i}", "body", -4.5, z, h)
for i, (z, h) in enumerate(((3, 6), (7.5, 5), (12, 5))): spine(f"spine{i+3}", "rump", -5, z, h)
spine("spine_n0", "neck0", -4.5, -4.5, 4); spine("spine_n1", "neck1", -3.5, -4, 3)
for i in range(4): spine(f"spine_t{i}", f"tail{i}", -seg[i][1] / 2 + 0.5, 6, 4 if i < 2 else 3)

# ---- UV 채우기
W = H = 256
uv, boxes = {}, []
for n, (_, _, _, bs) in P.items():
    for k, b in enumerate(bs): boxes.append((n, k, b))
x = y = row = 0
for n, k, b in sorted(boxes, key=lambda t: -(t[2][4] + t[2][5])):
    w, h = math.ceil(2 * (b[3] + b[5])), math.ceil(b[4] + b[5])
    if x + w > W: x, y, row = 0, y + row, 0
    uv[(n, k)] = (x, y); x += w; row = max(row, h)
assert y + row <= H, (y + row)

# ---- 칠: 검붉은 쇳빛 비늘, 배와 등가시는 녹은 금
HIDE, HIDE_D, HIDE_L = (78, 40, 38), (40, 22, 26), (120, 66, 50)
GOLD, GOLD_D, GOLD_L = (206, 158, 54), (138, 96, 34), (246, 212, 110)
HORN, HORN_D, BONE, EYE = (62, 52, 50), (34, 28, 30), (232, 222, 196), (255, 206, 60)

def hide(k, x, y, w, h, s):
    n = vnoise(x * 0.55 + s * 3, y * 0.55, 2.2, 7700 + s) - 0.5
    if k == "bottom": return tone(mix(GOLD_D, GOLD, 0.35), n * 26)
    if k == "top": return tone(HIDE_D, n * 26)
    t = y / max(1, h - 1)
    c = mix(HIDE_D, HIDE, min(1, t * 1.8)) if t < 0.72 else mix(HIDE, GOLD_D, (t - 0.72) / 0.28 * 0.8)   # 등은 짙고 옆구리 아래로 금이 배어난다
    if n > 0.22: c = mix(c, HIDE_L, 0.22)
    return tone(c, n * 22)

def skin(kind, s):
    def f(k, x, y, w, h):
        n = vnoise(x * 0.7, y * 0.7, 2.0, 7800 + s) - 0.5
        if kind == "gold": return tone(GOLD, n * 40)
        if kind == "ring": return GOLD_L if (k in ("top", "west")) else GOLD
        if kind == "horn": return tone(mix(HORN, HORN_D, 0.5 if k == "bottom" else 0.1), n * 24)
        if kind == "bone": return BONE
        if kind == "spine": return tone(mix(GOLD_L, GOLD_D, min(1, y / max(1, h - 1))), n * 20)
        if kind == "foot":
            if k == "north": return BONE if x in (0, 1, w // 2 - 1, w // 2, w - 2, w - 1) and x % 2 == 0 else HIDE_D
            return hide("west" if k != "bottom" else "top", x, y, w, h + 2, s)
        if kind == "skull":
            fx = (w - 1 - x) if k == "west" else x                # 0 = 앞
            if k in ("west", "east") and y in (2, 3) and fx in (1, 2, 3): return (30, 10, 8) if fx == 2 else (EYE if y == 3 or fx != 3 else HIDE_D)
            if k in ("west", "east") and y == 1 and fx < 5: return HIDE_D
        if kind == "snout":
            if k == "north" and y == 1 and x in (1, 2, w - 3, w - 2): return (14, 8, 8)
            if k in ("west", "east", "north") and y == h - 1: return BONE if x % 2 == 0 else (90, 26, 26)
            if k == "bottom": return (120, 38, 40)
        if kind == "jaw":
            if k == "top": return BONE if (x in (0, w - 1) and y % 2 == 0) or (y == h - 1 and x % 2 == 0) else (150, 50, 48)
            if k == "bottom": return tone(GOLD_D, n * 20)
        return hide(k, x, y, w, h + (3 if kind != "hide" else 0), s)
    return f

def texture():
    T = Tex(W, H, 7701)
    for i, (n, k, b) in enumerate(boxes):
        u, v = uv[(n, k)]
        f = skin(b[6], i)
        for face, (x0, y0, fw, fh) in faces(u, v, int(b[3]), int(b[4]), int(b[5])).items():
            for px in range(int(fw)):
                for py in range(int(fh)): T.px(int(x0) + px, int(y0) + py, f(face, px, py, int(fw), int(fh)), 3)
    save(T, "fafnir")
    return T.img

def java():
    def F(a): return f"{float(a):g}f" if float(a) % 1 else f"{float(a):.1f}f"
    var = lambda n: "p_" + n
    L = []
    for n, (par, o, r, bs) in P.items():
        cubes = "".join(f"\n                        .texOffs({uv[(n, k)][0]}, {uv[(n, k)][1]}).addBox({', '.join(F(q) for q in b[:6])})" for k, b in enumerate(bs))
        L.append(f"        PartDefinition {var(n)} = {'root' if par is None else var(par)}.addOrReplaceChild(\"{n}\", CubeListBuilder.create(){cubes},\n                PartPose.offsetAndRotation({', '.join(F(q) for q in (*o, *r))}));")
    path = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src/main/java/com/example/animalfolklore/norse/client/FafnirModel.java")
    src = open(path, encoding="utf-8").read()
    a, b = "        // <생성 시작: tools/fafnir_gen.py>\n", "        // <생성 끝>\n"
    open(path, "w", encoding="utf-8").write(src[:src.index(a) + len(a)] + "\n".join(L) + "\n" + src[src.index(b):])

# ---- 자세 계산 (미리보기·부위 상자)
def rot(p, r):
    x, y, z = p
    a = r[0]; y, z = y * math.cos(a) - z * math.sin(a), y * math.sin(a) + z * math.cos(a)
    a = r[1]; x, z = x * math.cos(a) + z * math.sin(a), -x * math.sin(a) + z * math.cos(a)
    a = r[2]; x, y = x * math.cos(a) - y * math.sin(a), x * math.sin(a) + y * math.cos(a)
    return x, y, z
def world(n, p):
    while n:
        par, o, r, _ = P[n]
        p = rot(p, r); p = (p[0] + o[0], p[1] + o[1], p[2] + o[2]); n = par
    return p
def corners(b): return [(b[0] + i * b[3], b[1] + j * b[4], b[2] + k * b[5]) for i in (0, 1) for j in (0, 1) for k in (0, 1)]

def parts():
    out = []
    for n, k, b in boxes:
        c = [world(n, p) for p in corners(b)]
        lo = [min(q[i] for q in c) / 16 for i in range(3)]; hi = [max(q[i] for q in c) / 16 for i in range(3)]
        out.append({"n": "/" + n, "b": [round(v, 3) for v in (-hi[0], 1.5 - hi[1], lo[2], -lo[0], 1.5 - lo[1], hi[2])]})
    json.dump(out, open(os.path.join(D, "giant_parts", "fafnir.json"), "w"), separators=(",", ":"))
    print("low y", min(o["b"][1] for o in out), "len", min(o["b"][2] for o in out), max(o["b"][5] for o in out), "hgt", max(o["b"][4] for o in out))

def preview(img, out):
    from PIL import Image, ImageDraw
    S, sheet = 6, Image.new("RGB", (1500, 1000), (70, 74, 84))
    d = ImageDraw.Draw(sheet)
    for (cx, cy, yaw, pit) in ((800, 330, 1.15, 0.25), (700, 780, 2.3, 0.35)):
        quads = []
        for n, k, b in boxes:
            u, v = uv[(n, k)]; x0, y0, z0, w, h, dd = b[:6]
            f = faces(u, v, int(w), int(h), int(dd))
            # 면마다 텍셀 -> 3차원 (바닐라 큐브 UV)
            m = {"north": lambda a, c: (x0 + a, y0 + c, z0), "south": lambda a, c: (x0 + w - a, y0 + c, z0 + dd), "west": lambda a, c: (x0, y0 + c, z0 + dd - a),
                 "east": lambda a, c: (x0 + w, y0 + c, z0 + a), "top": lambda a, c: (x0 + a, y0, z0 + dd - c), "bottom": lambda a, c: (x0 + a, y0 + h, z0 + dd - c)}
            sh = {"north": 0.85, "south": 0.8, "west": 0.75, "east": 0.75, "top": 1.0, "bottom": 0.55}
            for fc, (fx, fy, fw, fh) in f.items():
                for px in range(int(fw)):
                    for py in range(int(fh)):
                        q = []
                        for a, c in ((px, py), (px + 1, py), (px + 1, py + 1), (px, py + 1)):
                            X, Y, Z = world(n, m[fc](a, c))
                            X, Z = X * math.cos(yaw) + Z * math.sin(yaw), -X * math.sin(yaw) + Z * math.cos(yaw)
                            Y, Z = Y * math.cos(pit) + Z * math.sin(pit) * -1 * -1, -Y * math.sin(pit) + Z * math.cos(pit)
                            q.append((cx + X * S, cy + (Y - 10) * S, Z))
                        col = img.getpixel((int(fx) + px, int(fy) + py))[:3]
                        quads.append((sum(t[2] for t in q) / 4, [(t[0], t[1]) for t in q], tuple(int(v * sh[fc]) for v in col)))
        quads.sort(key=lambda t: -t[0])
        for _, q, c in quads: d.polygon(q, fill=c, outline=c)
    sheet.save(out)

if __name__ == "__main__":
    img = texture(); java(); parts()
    if len(sys.argv) > 1: preview(img, sys.argv[1])
