# 포포바와 날개 장식 3D 미리보기: 플레이어(단색) + DemonWingsModel 기하·텍스처 그대로 (바닐라 Cube UV 규칙).
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
TEX = Image.open(os.path.join(ROOT, "src/main/resources/assets/animalfolklore/textures/entity/popobawa_wings.png")).convert("RGBA")

def rotm(rx, ry, rz):
    cx, sx, cy, sy, cz, sz = math.cos(rx), math.sin(rx), math.cos(ry), math.sin(ry), math.cos(rz), math.sin(rz)
    def ap(p):
        x, y, z = p
        y, z = y * cx - z * sx, y * sx + z * cx
        x, z = x * cy + z * sy, -x * sy + z * cy
        x, y = x * cz - y * sz, x * sz + y * cz
        return x, y, z
    return ap

def chain(*parts):
    """parts: (offset, rot) 부모→자식. 점을 자식 좌표에서 세계로."""
    def f(p):
        for off, rot in reversed(parts):
            p = rotm(*rot)(p); p = tuple(a + b for a, b in zip(p, off))
        return p
    return f

def cube_faces(x, y, z, w, h, d, u, v, mirror=False):
    X0, Y0, Z0, X1, Y1, Z1 = x, y, z, x + w, y + h, z + d
    V = [(X0, Y0, Z0), (X1, Y0, Z0), (X1, Y1, Z0), (X0, Y1, Z0), (X0, Y0, Z1), (X1, Y0, Z1), (X1, Y1, Z1), (X0, Y1, Z1)]
    f, f1, f2, f3, f4, f5 = u, u + d, u + d + w, u + d + w + w, u + d + w + d, u + d + w + d + w
    f6, f7, f8 = v, v + d, v + d + h
    spec = {"down": ((5, 4, 0, 1), f1, f6, f2, f7, (0, 1, 0)), "up": ((2, 3, 7, 6), f2, f7, f3, f6, (0, -1, 0)),
            "west": ((0, 4, 7, 3), f, f7, f1, f8, (-1, 0, 0)), "north": ((1, 0, 3, 2), f1, f7, f2, f8, (0, 0, -1)),
            "east": ((5, 1, 2, 6), f2, f7, f4, f8, (1, 0, 0)), "south": ((4, 5, 6, 7), f4, f7, f5, f8, (0, 0, 1))}
    out = []
    for k, (idx, u1, v1, u2, v2, n) in spec.items():
        uv = [(u2, v1), (u1, v1), (u1, v2), (u2, v2)]
        pts = [V[i] for i in idx]
        if mirror:   # 바닐라: 순서 뒤집고 x 법선 반전 (텍스처가 좌우 뒤집힘)
            pts = pts[::-1]; uv = uv[::-1]; n = (-n[0], n[1], n[2])
            if k in ("west", "east"): pass
        out.append((k, pts, uv, n))
    if mirror:   # mirror 는 x 를 뒤집은 위치에서 같은 면 UV — 바닐라는 west/east 면 자리도 맞바꾼다
        pass
    return out

class Scene:
    def __init__(self): self.q = []
    def box(self, xf, x, y, z, w, h, d, col=None, uv=None, mirror=False):
        R = xf
        for k, pts, uvs, n in cube_faces(x, y, z, w, h, d, *(uv or (0, 0)), mirror=mirror):
            if (w == 0 and k in ("north", "south", "up", "down")) or (h == 0 and k in ("north", "south", "west", "east")) or (d == 0 and k in ("west", "east", "up", "down")):
                continue
            P = [R(p) for p in pts]
            o = R((0, 0, 0)); nn = R(n); nn = tuple(a - b for a, b in zip(nn, o))
            self.q.append((P, uvs if uv else None, col, nn, k))

def render(sc, yaw, pitch=0.25, S=9, W=560, H=520, OY=200):
    cy, sy, cp, sp = math.cos(yaw), math.sin(yaw), math.cos(pitch), math.sin(pitch)
    def view(p):
        x, y, z = p
        x, z = x * cy - z * sy, x * sy + z * cy
        y, z = y * cp - z * sp, y * sp + z * cp
        return x, y, z
    zb = np.full((H, W), 1e9); cb = np.zeros((H, W, 4), np.uint8); cb[:] = (206, 202, 198, 255)
    tex = np.array(TEX)
    L = np.array([-0.4, -0.8, -0.45]); L /= np.linalg.norm(L)
    for P, uvs, col, n, k in sc.q:
        vn = view(n)
        if vn[2] > 1e-6: continue
        shade = 0.62 + 0.38 * max(0.0, -np.dot(L, vn) / (np.linalg.norm(vn) + 1e-9))
        Q = [view(p) for p in P]
        sx_ = [W / 2 + q[0] * S for q in Q]; sy_ = [OY + q[1] * S for q in Q]; sz_ = [q[2] for q in Q]
        for a, b, c in ((0, 1, 2), (0, 2, 3)):
            x0, y0, x1, y1, x2, y2 = sx_[a], sy_[a], sx_[b], sy_[b], sx_[c], sy_[c]
            den = (y1 - y2) * (x0 - x2) + (x2 - x1) * (y0 - y2)
            if abs(den) < 1e-9: continue
            mnx, mxx = max(0, int(min(x0, x1, x2))), min(W - 1, int(max(x0, x1, x2)) + 1)
            mny, mxy = max(0, int(min(y0, y1, y2))), min(H - 1, int(max(y0, y1, y2)) + 1)
            if mxx < mnx or mxy < mny: continue
            xs, ys = np.meshgrid(np.arange(mnx, mxx + 1) + 0.5, np.arange(mny, mxy + 1) + 0.5)
            l0 = ((y1 - y2) * (xs - x2) + (x2 - x1) * (ys - y2)) / den
            l1 = ((y2 - y0) * (xs - x2) + (x0 - x2) * (ys - y2)) / den
            l2 = 1 - l0 - l1
            m = (l0 >= -1e-6) & (l1 >= -1e-6) & (l2 >= -1e-6)
            z = l0 * sz_[a] + l1 * sz_[b] + l2 * sz_[c]
            if uvs:
                uu = l0 * uvs[a][0] + l1 * uvs[b][0] + l2 * uvs[c][0]; vv = l0 * uvs[a][1] + l1 * uvs[b][1] + l2 * uvs[c][1]
                ui = np.clip(np.floor(uu - 1e-4).astype(int), 0, tex.shape[1] - 1); vi = np.clip(np.floor(vv - 1e-4).astype(int), 0, tex.shape[0] - 1)
                px = tex[vi, ui]
                m &= px[..., 3] > 0
                rgb = (px[..., :3] * shade).astype(np.uint8)
            else:
                rgb = np.broadcast_to((np.array(col[:3]) * shade).astype(np.uint8), xs.shape + (3,))
            sub = zb[mny:mxy + 1, mnx:mxx + 1]; upd = m & (z < sub)
            sub[upd] = z[upd]
            cbs = cb[mny:mxy + 1, mnx:mxx + 1]; cbs[..., :3][upd] = rgb[upd]
    return Image.fromarray(cb, "RGBA")

SKIN, HAIR, SHIRT, PANTS, SHOE = (214, 160, 126), (70, 46, 30), (60, 150, 160), (50, 60, 130), (60, 60, 64)
def player(sc, walk=0.0, crouch=False):
    I = lambda off=(0, 0, 0), rot=(0, 0, 0): chain((off, rot))
    sc.box(I(), -4, -8, -4, 8, 8, 8, SKIN); sc.box(I(), -4.25, -8.25, -4.25, 8.5, 2.5, 8.5, HAIR)
    sc.box(I(), -4.25, -8.25, -2, 8.5, 7, 6.25, HAIR)
    sc.box(I(), -4, 0, -2, 8, 12, 4, SHIRT)
    sc.box(I((-5, 2, 0), (-walk, 0, 0.1)), -3, -2, -2, 4, 12, 4, SKIN); sc.box(I((-5, 2, 0), (-walk, 0, 0.1)), -3.1, -2.1, -2.1, 4.2, 5, 4.2, SHIRT)
    sc.box(I((5, 2, 0), (walk, 0, -0.1)), -1, -2, -2, 4, 12, 4, SKIN); sc.box(I((5, 2, 0), (walk, 0, -0.1)), -1.1, -2.1, -2.1, 4.2, 5, 4.2, SHIRT)
    for sx, s in ((-1.9, 1), (1.9, -1)):
        lg = I((sx, 12, 0), (s * walk, 0, 0)); sc.box(lg, -2, 0, -2, 4, 12, 4, PANTS); sc.box(lg, -2.1, 9, -2.1, 4.2, 3.1, 4.2, SHOE)

def wings(sc, t=0.0, crouch=False):
    flap = math.sin(t * 0.08) * 0.2; fold = 0.35 if crouch else 0.0
    body = ((0, 0, 0), (0, 0, 0))
    r = chain(body, ((-1.5, 5, 2.2), (0, 0.55 + flap + fold, 0.38)))
    l = chain(body, ((1.5, 5, 2.2), (0, -0.55 - flap - fold, -0.38)))
    sc.box(r, -20, -10, 0, 20, 18, 0, uv=(0, 0)); sc.box(r, -20, -11, -0.5, 20, 1, 1, uv=(0, 20))
    sc.box(l, 0, -10, 0, 20, 18, 0, uv=(0, 0), mirror=True); sc.box(l, 0, -11, -0.5, 20, 1, 1, uv=(0, 20), mirror=True)

FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc", 22)
shots = [("뒤 (정면)", math.pi, 0.2, 0.0), ("뒤 (비스듬히)", math.pi - 0.55, 0.25, 0.0), ("옆", -math.pi / 2, 0.1, 0.0), ("앞 (비스듬히)", 0.6, 0.15, 0.0),
         ("뒤 · 날개 접힌 순간", math.pi, 0.2, 19.6), ("뒤 · 날개 편 순간", math.pi, 0.2, 58.9)]
tiles = []
for lab, yaw, pit, t in shots:
    sc = Scene(); player(sc); wings(sc, t)
    im = render(sc, yaw, pit); ImageDraw.Draw(im).text((16, 10), lab, font=FONT, fill=(40, 30, 30))
    tiles.append(im)
W_ = 3 * tiles[0].width; out = Image.new("RGBA", (W_, 2 * tiles[0].height), (206, 202, 198, 255))
for i, im in enumerate(tiles): out.paste(im, ((i % 3) * im.width, (i // 3) * im.height))
out.save(sys.argv[1] if len(sys.argv) > 1 else "/tmp/wings3d.png")
