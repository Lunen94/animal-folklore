"""보스 모델 도구 (2026-12-24): 부위·상자 설계 → 텍스처(한 칸을 4×4 점으로 그림) + 빛나는 그림 + Java 모델 정의 + 미리보기.
좌표는 마인크래프트 모델과 같다: x 오른쪽(보는 쪽에서), y 아래, z 뒤. 지면 y=24, 앞 -z."""
import os, math, numpy as np
from PIL import Image
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..")
TEXDIR = os.path.join(ROOT, "src/main/resources/assets/animalfolklore/textures/entity")
JAVADIR = os.path.join(ROOT, "src/main/java/com/example/animalfolklore/norse/client")
K = 4
FACES = ("top", "bottom", "west", "north", "east", "south")

def col(h): return np.array([int(h[i:i+2], 16) for i in (0, 2, 4)], float)
def mix(a, b, t):
    t = np.clip(np.asarray(t, float), 0, 1)[..., None]; return np.asarray(a, float) * (1 - t) + np.asarray(b, float) * t
def hsh(*v):
    n = np.zeros(np.broadcast(*v).shape, np.int64)
    for k, a in zip((374761393, 668265263, 1274126177, 69069), v): n = n + np.asarray(a).astype(np.int64) * k
    n = (n ^ (n >> 13)) * 1274126177 & 0x7fffffff; n = (n ^ (n >> 16)) * 60493 & 0x7fffffff
    return ((n ^ (n >> 11)) & 0xffff) / 65535.0
def noise(x, y, z, seed=0):
    x, y, z = np.broadcast_arrays(x, y, z); xi, yi, zi = np.floor(x), np.floor(y), np.floor(z); f = [a - b for a, b in ((x, xi), (y, yi), (z, zi))]
    f = [t * t * (3 - 2 * t) for t in f]; r = 0
    for dx in (0, 1):
        for dy in (0, 1):
            for dz in (0, 1):
                w = (f[0] if dx else 1 - f[0]) * (f[1] if dy else 1 - f[1]) * (f[2] if dz else 1 - f[2]); r = r + w * hsh(xi + dx, yi + dy, zi + dz, np.full(x.shape, seed))
    return r
def fbm(x, y, z, seed=0): return 0.55 * noise(x, y, z, seed) + 0.3 * noise(x * 2.1, y * 2.1, z * 2.1, seed + 1) + 0.15 * noise(x * 4.3, y * 4.3, z * 4.3, seed + 2)
def voronoi(x, y, z, seed=0):
    """(가장 가까운 칸 번호값, 두 번째와의 거리 차 = 금까지의 거리)"""
    xi, yi, zi = np.floor(x), np.floor(y), np.floor(z); d1 = np.full(x.shape, 9.0); d2 = d1.copy(); cid = np.zeros(x.shape)
    for dx in (-1, 0, 1):
        for dy in (-1, 0, 1):
            for dz in (-1, 0, 1):
                a, b, c = xi + dx, yi + dy, zi + dz; s = np.full(x.shape, seed)
                d = np.sqrt((a + hsh(a, b, c, s) - x) ** 2 + (b + hsh(a, b, c, s + 7) - y) ** 2 + (c + hsh(a, b, c, s + 13) - z) ** 2)
                m = d < d1; d2 = np.where(m, d1, np.minimum(d2, d)); cid = np.where(m, hsh(a, b, c, s + 29), cid); d1 = np.where(m, d, d1)
    return cid, d2 - d1

class Face:
    """재질 함수가 받는 면 정보. x,y,z = 부위 안 좌표(칸), u,v = 면 안 0~1, i,j = 점 번호, W,H = 점 수."""
    def __init__(s, name, b):
        x0, y0, z0, w, h, d = b; s.name = name; k = K
        W, H = {"top": (w, d), "bottom": (w, d), "north": (w, h), "south": (w, h)}.get(name, (d, h)); s.W, s.H = max(1, round(W * k)), max(1, round(H * k))
        s.j, s.i = np.mgrid[0:s.H, 0:s.W]; s.u, s.v = (s.i + .5) / s.W, (s.j + .5) / s.H; o = np.ones_like(s.u)
        if name in ("top", "bottom"): s.x, s.y, s.z = x0 + s.u * w, o * (y0 if name == "top" else y0 + h), z0 + d - s.v * d
        elif name == "north": s.x, s.y, s.z = x0 + s.u * w, y0 + s.v * h, o * z0
        elif name == "south": s.x, s.y, s.z = x0 + w - s.u * w, y0 + s.v * h, o * (z0 + d)
        elif name == "west": s.x, s.y, s.z = o * x0, y0 + s.v * h, z0 + d - s.u * d
        else: s.x, s.y, s.z = o * (x0 + w), y0 + s.v * h, z0 + s.u * d
        s.side = name not in ("top", "bottom"); s.edge = np.minimum.reduce([s.i, s.j, s.W - 1 - s.i, s.H - 1 - s.j]); s.box = b
        s.a = np.ones_like(s.u); s.glow = np.zeros_like(s.u)   # 재질이 고친다: a = 0 이면 뚫림, glow = 빛남

class Model:
    def __init__(s, name, cls, tw=256, th=256): s.name, s.cls, s.tw, s.th = name, cls, tw, th; s.parts = {}; s.order = []
    def part(s, name, parent=None, at=(0, 0, 0), rot=(0, 0, 0)):
        assert name not in s.parts, name
        s.parts[name] = dict(name=name, parent=parent, at=list(map(float, at)), rot=list(map(float, rot)), boxes=[]); s.order.append(name); return name
    def box(s, part, x, y, z, w, h, d, mat, grow=0.0, key=None):
        s.parts[part]["boxes"].append(dict(b=(x, y, z, w, h, d), mat=mat, grow=grow, key=key))
    def add(s, name, parent, at, rot, *boxes):
        s.part(name, parent, at, rot)
        for b in boxes: s.box(name, *b)
        return name
    # ---- 텍스처 배치
    def pack(s):
        items = {}
        for n in s.order:
            for q, bx in enumerate(s.parts[n]["boxes"]):
                key = bx["key"] or (n, q); bx["k"] = key
                if key not in items: items[key] = bx
                else: assert items[key]["b"][3:] == bx["b"][3:], key
        dims = {k: (math.ceil(2 * (b["b"][3] + b["b"][5])), math.ceil(b["b"][4] + b["b"][5])) for k, b in items.items()}
        x = y = rowh = 0; s.uv = {}
        for k in sorted(items, key=lambda k: (-dims[k][1], -dims[k][0])):
            w, h = dims[k]
            if x + w > s.tw: x, y, rowh = 0, y + rowh, 0
            assert y + h <= s.th, (s.name, "텍스처 넘침", y + h, s.th)
            s.uv[k] = (x, y); x += w; rowh = max(rowh, h)
        s.used = y + rowh; s.items = items
    def paint(s):
        s.pack(); s.tex = np.zeros((s.th * K, s.tw * K, 4), np.uint8); s.glow = np.zeros_like(s.tex)
        for k, bx in s.items.items():
            u, v = s.uv[k]; x0, y0, z0, w, h, d = bx["b"]
            for f in FACES:
                F = Face(f, bx["b"])
                U, V = {"top": (u + d, v), "bottom": (u + d + w, v), "west": (u, v + d), "north": (u + d, v + d), "east": (u + d + w, v + d), "south": (u + d + w + d, v + d)}[f]
                if min(w if f in ("top", "bottom", "north", "south") else d, h if F.side else d) <= 0: continue
                rgb = np.clip(bx["mat"](F), 0, 255); px, py = round(U * K), round(V * K)
                t = s.tex[py:py + F.H, px:px + F.W]; t[..., :3] = np.round(rgb)[:t.shape[0], :t.shape[1]]; t[..., 3] = np.where(F.a > .5, 255, 0)[:t.shape[0], :t.shape[1]]
                g = s.glow[py:py + F.H, px:px + F.W]; m = (F.glow > .02) & (F.a > .5); g[..., :3] = np.round(rgb); g[..., 3] = np.round(np.clip(F.glow, 0, 1) * 255); g[~m] = 0
    def save(s):
        Image.fromarray(s.tex).save(os.path.join(TEXDIR, s.name + ".png")); has = s.glow[..., 3].any()
        if has: Image.fromarray(s.glow).save(os.path.join(TEXDIR, s.name + "_glow.png"))
        n = sum(len(p["boxes"]) for p in s.parts.values()); print(s.name, "부위", len(s.order), "상자", n, "텍스처", s.tw * K, "x", s.th * K, "쓴 높이", s.used * K, "빛" if has else "")
    def path(s, n): p = s.parts[n]["parent"]; return (s.path(p) + "/" if p else "") + n
    def leafy(s, n): return n.startswith(("spine", "tine", "twig", "fang", "lfang", "quill", "fing", "horn", "brow", "c_")) or "spk" in n or "spike" in n
    # ---- Java
    def java(s):
        f = lambda v: ("%.4f" % v).rstrip("0").rstrip(".") + ("" if "." in ("%.4f" % v).rstrip("0").rstrip(".") else ".0") + "f"
        L = []; var = {None: "root"}
        for q, n in enumerate(s.order):
            p = s.parts[n]; var[n] = "p%d" % q; b = "CubeListBuilder.create()"
            for bx in p["boxes"]:
                u, v = s.uv[bx["k"]]; b += ".texOffs(%d, %d).addBox(%s%s)" % (u, v, ", ".join(f(t) for t in bx["b"]), ", new CubeDeformation(%s)" % f(bx["grow"]) if bx["grow"] else "")
            pose = "PartPose.offsetAndRotation(%s)" % ", ".join(f(t) for t in p["at"] + p["rot"]) if any(p["rot"]) else "PartPose.offset(%s)" % ", ".join(f(t) for t in p["at"])
            child = any(s.parts[m]["parent"] == n for m in s.order)
            L.append("        %s%s.addOrReplaceChild(\"%s\", %s,\n                %s);" % ("PartDefinition %s = " % var[n] if child else "", var[p["parent"]], n, b, pose))
        return "\n".join(L)

def write_java(models):
    body = "".join("""
    static LayerDefinition %s() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
%s
        return LayerDefinition.create(mesh, %d, %d);
    }

    /** 부위 이름 → 뿌리에서의 길. */
    static final String %s_PATHS = "%s";
""" % (m.name, m.java(), m.tw, m.th, m.name.upper(), ";".join(n + "=" + m.path(n) for n in m.order if not m.leafy(n))) for m in models)
    open(os.path.join(JAVADIR, "NorseBossGeo.java"), "w").write("""package com.example.animalfolklore.norse.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** tools/boss3d/build.py 가 만든 파일. 손으로 고치지 말고 설계(tools/boss3d)를 고친 뒤 다시 만든다. 텍스처 한 칸은 4×4 점. */
final class NorseBossGeo {
    private NorseBossGeo() {}

    /** 이름으로 부위를 찾는다. */
    static net.minecraft.client.model.geom.ModelPart find(net.minecraft.client.model.geom.ModelPart root, String paths, String name) {
        for (String e : paths.split(";")) {
            if (!e.startsWith(name + "=")) continue;
            net.minecraft.client.model.geom.ModelPart p = root;
            for (String n : e.substring(name.length() + 1).split("/")) p = p.getChild(n);
            return p;
        }
        throw new IllegalArgumentException(name);
    }
%s}
""" % body)

# ================================================================= 미리보기 (직교 투영, 깊이 버퍼)
def rotm(r):
    x, y, z = r; cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    return np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]]) @ np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]) @ np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
def render(m, pose=None, yaw=35, pitch=12, scale=14, size=(900, 900), center=(0, 4, 0), bg=(126, 160, 196), hide=(), dark=False):
    """pose: {부위: {"rot":(더함) | "at":(더함) | "abs":(rot 바꿈) | "pos":(at 바꿈) | "scale":(x,y,z)}}"""
    pose = pose or {}; W, H = size; img = np.zeros((H, W, 3)); img[:] = bg if not dark else (22, 24, 34); zb = np.full((H, W), 1e9)
    V = rotm((math.radians(pitch), 0, 0)) @ rotm((0, math.radians(yaw), 0)); C = np.array(center, float); mats = {}
    light = np.array([-.45, -.8, -.55]); light /= np.linalg.norm(light)
    for n in m.order:
        p = m.parts[n]; q = pose.get(n, {}); at = np.array(q.get("pos", p["at"]), float) + np.array(q.get("at", (0, 0, 0)), float)
        r = np.array(q.get("abs", p["rot"]), float) + np.array(q.get("rot", (0, 0, 0)), float); M = rotm(r) @ np.diag(q.get("scale", (1, 1, 1)))
        if p["parent"]: PM, PT, hid = mats[p["parent"]]
        else: PM, PT, hid = np.eye(3), np.zeros(3), False
        M, T = PM @ M, PM @ at + PT; hid = hid or n in hide; mats[n] = (M, T, hid)
        if hid: continue
        for bx in p["boxes"]:
            x0, y0, z0, w, h, d = bx["b"]; g = bx["grow"]; u, v = m.uv[bx["k"]]; X0, Y0, Z0, X1, Y1, Z1 = x0 - g, y0 - g, z0 - g, x0 + w + g, y0 + h + g, z0 + d + g
            for f, (o, a, b, U, Vv, fw, fh) in {"top": ((X0, Y0, Z1), (X1, Y0, Z1), (X0, Y0, Z0), u + d, v, w, d), "bottom": ((X0, Y1, Z1), (X1, Y1, Z1), (X0, Y1, Z0), u + d + w, v, w, d),
                    "west": ((X0, Y0, Z1), (X0, Y0, Z0), (X0, Y1, Z1), u, v + d, d, h), "north": ((X0, Y0, Z0), (X1, Y0, Z0), (X0, Y1, Z0), u + d, v + d, w, h),
                    "east": ((X1, Y0, Z0), (X1, Y0, Z1), (X1, Y1, Z0), u + d + w, v + d, d, h), "south": ((X1, Y0, Z1), (X0, Y0, Z1), (X1, Y1, Z1), u + d + w + d, v + d, w, h)}.items():
                if fw <= 0 or fh <= 0: continue
                O, A, B = [V @ (M @ np.array(t, float) + T - C) for t in (o, a, b)]; e1, e2 = A - O, B - O; nrm = np.cross(M @ (np.array(a, float) - o), M @ (np.array(b, float) - o)); ln = np.linalg.norm(nrm)
                det = e1[0] * e2[1] - e1[1] * e2[0]
                if abs(det) < 1e-6 or ln < 1e-9: continue
                nrm = nrm / ln; mid = (M @ np.array([(X0 + X1) / 2, (Y0 + Y1) / 2, (Z0 + Z1) / 2]) + T); fc = M @ ((np.array(a, float) + b) / 2) + T
                if np.dot(nrm, fc - mid) < 0: nrm = -nrm
                sh = .62 + .42 * max(0, float(np.dot(nrm, light))) + (.06 if abs(nrm[1]) > .7 else 0); sh = sh * (.33 if dark else 1)
                px = np.array([O, A, B, A + B - O]); sx, sy = W / 2 + px[:, 0] * scale, H / 2 + px[:, 1] * scale
                i0, i1, j0, j1 = max(0, int(sx.min())), min(W - 1, int(sx.max()) + 1), max(0, int(sy.min())), min(H - 1, int(sy.max()) + 1)
                if i1 < i0 or j1 < j0: continue
                jj, ii = np.mgrid[j0:j1 + 1, i0:i1 + 1]; qx, qy = (ii + .5 - W / 2) / scale - O[0], (jj + .5 - H / 2) / scale - O[1]
                s_, t_ = (qx * e2[1] - qy * e2[0]) / det, (qy * e1[0] - qx * e1[1]) / det; ok = (s_ >= 0) & (s_ < 1) & (t_ >= 0) & (t_ < 1)
                if not ok.any(): continue
                dep = O[2] + s_ * e1[2] + t_ * e2[2]; tx, ty = np.clip(((U + s_ * fw) * K).astype(int), 0, m.tex.shape[1] - 1), np.clip(((Vv + t_ * fh) * K).astype(int), 0, m.tex.shape[0] - 1)
                c = m.tex[ty, tx]; ok &= (c[..., 3] > 127) & (dep < zb[j0:j1 + 1, i0:i1 + 1] - 1e-4)
                out = np.minimum(255, c[..., :3] * sh + m.glow[ty, tx][..., :3] * (m.glow[ty, tx][..., 3:] / 255.0) * (1.0 if dark else .55)); img[j0:j1 + 1, i0:i1 + 1][ok] = out[ok]; zb[j0:j1 + 1, i0:i1 + 1][ok] = dep[ok]
    return Image.fromarray(np.clip(img, 0, 255).astype(np.uint8))
def sheet(ims, fn):
    W = sum(i.width for i in ims); H = max(i.height for i in ims); o = Image.new("RGB", (W, H), (30, 30, 36)); x = 0
    for i in ims: o.paste(i, (x, 0)); x += i.width
    o.save(fn)

# ================================================================= 재질
def rim(F, c, hi=1.16, lo=.74):
    """상자 모서리: 위·왼쪽 밝게, 아래·오른쪽 어둡게."""
    if F.W < 6 or F.H < 6: return c
    k = np.ones_like(F.u); k = np.where((F.j == 0) | (F.i == 0), hi, k); k = np.where((F.j == F.H - 1) | (F.i == F.W - 1), lo, k); return c * k[..., None]
def rock(base, hi, lava=None, seed=0, size=3.2, width=.10, amount=.55, heat=None):
    """갈라진 바위. lava 를 주면 틈에서 용암이 빛난다. heat(F) → 0~1 이면 그 자리만 뜨겁다."""
    def f(F):
        x, y, z = F.x / size + 50, F.y / size + 50, F.z / size + 50; w = fbm(F.x * .9, F.y * .9, F.z * .9, seed + 5) - .5
        cid, e = voronoi(x + w * .5, y + w * .5, z + w * .5, seed); n = fbm(F.x * 1.3, F.y * 1.3, F.z * 1.3, seed + 3)
        c = mix(base, hi, .15 + .7 * cid * n + .25 * (n - .4)); c = c * (0.72 + .5 * np.clip(e * 3, 0, .62))[..., None]; c = rim(F, c, 1.12, .8)
        if lava is not None:
            h = heat(F) if heat else np.ones_like(F.u); on = noise(F.x * .28 + 9, F.y * .28, F.z * .28, seed + 11) < amount * h + .001; q = np.where(on, 1 - e / (width * (0.5 + h)), 0); q = np.clip(q, 0, 1)
            lc = mix(lava[0], lava[1], q * 1.3 - .1); lc = np.where((q > .72)[..., None], lava[2], lc); c = np.where((q > .08)[..., None], lc, c); near = on & (q <= .08) & (e < width * 2.6)
            c = np.where(near[..., None], mix(c, lava[0], .35), c); F.glow = np.where(q > .08, .55 + .45 * q, np.where(near, .18, F.glow))
        return c
    return f
def scale_mat(base, lo, hi, cw=6, ch=5, belly=None, glint=None, rate=.03, seed=0, top=None):
    """기와처럼 겹친 비늘 (점 단위 cw×ch). belly = 아래쪽 색(배), glint = 드문 반짝 비늘."""
    def f(F):
        r = F.j // ch; jj = F.j % ch; off = np.where(r % 2 == 1, cw // 2, 0); ii = (F.i + off) % cw; cc = (F.i + off) // cw; v = hsh(cc, r, np.full(F.u.shape, seed + FACES.index(F.name)))
        cx = np.abs(ii - (cw - 1) / 2) / (cw / 2); d = jj / (ch - 1); c = mix(lo, base, .35 + .75 * d); c = np.where((cx > .75)[..., None], mix(c, lo, .6), c)
        c = np.where(((jj == ch - 1) & (cx < .7))[..., None], hi, c); c = np.where(((jj == 0))[..., None], mix(c, lo, .7), c); c = c * (.86 + .28 * v)[..., None]
        big = noise(F.x * .35, F.y * .35, F.z * .35, seed + 4); c = c * (.86 + .3 * big)[..., None]
        if top is not None and F.name == "top": c = mix(c, top, .45)
        if glint is not None: m = (v < rate) & (cx < .7) & (jj > 0); c = np.where(m[..., None], np.asarray(glint) * (.8 + .3 * d)[..., None], c)
        if belly is not None and F.name == "bottom": c = plates(belly[0], belly[1])(F)
        return c
    return f
def plates(base, lo, n=1.6, axis="z"):
    """배 비늘: 가로로 긴 판."""
    def f(F):
        t = (F.z if axis == "z" else F.y) / n; k = t - np.floor(t); c = mix(base, lo, np.clip((k - .62) * 2.6, 0, 1)); c = np.where((k > .9)[..., None], np.asarray(lo) * .7, c)
        c = c * (.92 + .16 * noise(F.x * 1.5, F.y * 1.5, F.z * 1.5, 3))[..., None]; e = np.minimum(F.u, 1 - F.u); return c * (.72 + .28 * np.clip(e * 7, 0, 1))[..., None]
    return f
def bone(base, lo, tip=None, up=True, seed=0, ring=0.0):
    """뿔·이빨·뼈: 결이 있고 끝으로 갈수록 tip 색."""
    def f(F):
        t = (1 - F.v if up else F.v) if F.side else np.full(F.u.shape, 1.0 if (F.name == "top") == up else 0.0); g = noise(F.x * 3.1, F.y * .5, F.z * 3.1, seed); c = mix(lo, base, .35 + .65 * g)
        if tip is not None: c = mix(c, tip, np.clip(t * 1.25 - .2, 0, 1))
        if ring: c = c * np.where((F.j // 2) % max(2, int(ring * K / 2)) == 0, .8, 1.0)[..., None]
        return rim(F, c, 1.1, .78)
    return f
def horn_z(base, lo, tip, seed=0, frac0=0.0, frac1=1.0):
    """뒤(z)로 뻗은 뿔: 뿌리에서 끝으로 색이 바뀌고 마디 테가 있다."""
    def f(F):
        b = F.box; t = (F.z - b[2]) / b[5]; t = frac0 + (frac1 - frac0) * t; c = mix(mix(lo, base, noise(F.x * 2, F.y * 2, F.z * .6, seed)), tip, np.clip(t * 1.1 - .1, 0, 1)); r = (F.z * 1.0) % 1.5 < .3
        return rim(F, np.where(r[..., None], c * .74, c), 1.1, .8)
    return f
def cloth(base, lo, hi, fold=2.2, trim=None, trimw=.7, trim2=None, seed=0, rag=0.0, emb=None):
    """주름진 천. trim = 끝단 색, rag = 해진 끝 길이(칸), emb(F) → 무늬 마스크와 색."""
    def f(F):
        ax = F.x if F.name in ("north", "south", "top", "bottom") else F.z; w = ax + .45 * np.sin(F.y * .35 + seed) ; s = np.sin(w * 2 * math.pi / fold + seed) + .45 * np.sin(w * 2 * math.pi / (fold * .47) + seed * 2)
        c = mix(base, hi, np.clip(s * .5, 0, 1) * .75); c = mix(c, lo, np.clip(-s * .62, 0, 1)); c = c * (1.06 - .2 * F.v + .08 * (hsh(F.i, F.j, np.full(F.u.shape, seed)) - .5))[..., None]
        if emb is not None: m, ec = emb(F); c = np.where(m[..., None], np.asarray(ec) * (.9 + .2 * np.clip(s, -1, 1))[..., None], c)
        yb = (1 - F.v) * F.H / K
        if F.side and trim is not None:
            c = np.where((yb < trimw)[..., None], np.asarray(trim) * (.88 + .2 * np.clip(s, -1, 1))[..., None], c)
            if trim2 is not None: c = np.where(((yb >= trimw) & (yb < trimw + .25))[..., None], trim2, c)
        if F.side and rag: F.a = np.where(yb < rag * noise(ax * 1.7 + 3, np.zeros_like(ax), np.zeros_like(ax), seed + 8), 0, F.a)
        return c
    return f
def metal(base, hi, lo, trim=None, seed=0, wear=.5):
    def f(F):
        n = fbm(F.x * 1.2, F.y * 1.2, F.z * 1.2, seed); c = mix(base, hi, np.clip((n - .55) * 2.2, 0, 1)); c = mix(c, lo, np.clip((.42 - n) * 2.4, 0, 1)); c = c * (1.12 - .3 * F.v)[..., None]
        scr = hsh(F.i // 5, F.j, np.full(F.u.shape, seed)) > 1 - .05 * wear; c = np.where(scr[..., None], np.asarray(hi) * .95, c)
        if trim is not None and min(F.W, F.H) > 6: e = F.edge; c = np.where((e < 2)[..., None], np.asarray(trim) * (1.12 - .32 * (F.j / max(1, F.H - 1)))[..., None], c); c = np.where((e == 2)[..., None], np.asarray(lo) * .7, c)
        return rim(F, c, 1.2, .7)
    return f
def fur(base, lo, hi, seed=0, tip=0.0):
    def f(F):
        n = hsh(F.i, F.j // 5 + (hsh(F.i, np.zeros_like(F.i)) * 5).astype(int), np.full(F.u.shape, seed)); c = mix(lo, base, n * 1.4); c = np.where((n > .82)[..., None], hi, c); c = c * (1.08 - .3 * ((F.j % 7) / 7))[..., None]
        if tip and F.side: yb = (1 - F.v) * F.H / K; F.a = np.where(yb < tip * hsh(F.i // 2, np.full(F.i.shape, seed + 3)), 0, F.a)
        return c
    return f
def hair(base, lo, hi, seed=0, rag=1.0):
    def f(F):
        ax = F.i + np.round(1.5 * np.sin(F.j * .11 + seed)).astype(int); n = hsh(ax // 2, np.full(F.i.shape, seed)); c = mix(lo, base, .2 + n); c = np.where((n > .78)[..., None], hi, c); c = c * (1.1 - .26 * F.v)[..., None]
        if rag and F.side: yb = (1 - F.v) * F.H / K; F.a = np.where(yb < rag * hsh(F.i // 3, np.full(F.i.shape, seed + 5)), 0, F.a)
        return c
    return f
def flame(c0, c1, c2, seed=0, up=True):
    """불꽃 자락: 끝으로 갈수록 뾰족하게 뚫린다. 스스로 빛난다."""
    def f(F):
        t = 1 - F.v if up else F.v; ax = (F.x + F.z); n = noise(ax * 1.1, F.y * .45, np.full(F.u.shape, seed * 3.7), seed); F.a = np.where(t > .28 + .8 * n * (1 - .35 * np.abs(F.u - .5) * 2), 0, 1) if F.side else np.zeros_like(F.u)
        k = np.clip(t / (.3 + .8 * n), 0, 1); c = mix(c2, c1, k * 1.7); c = mix(c, c0, k * 2 - .9); F.glow = np.ones_like(F.u); return c
    return f
