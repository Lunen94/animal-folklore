"""네발짐승 공용: 다리 뼈대(발을 땅에 붙이는 관절 계산)와 자주 쓰는 털·눈·발톱 재질. Java 쪽 짝은 client/geo/BeastRig."""
from lib import *
GEODIR = os.path.join(ROOT, "src/main/java/com/example/animalfolklore/client/geo")

def eyem(iris, core, slit=None, white=None, glow=1.0):
    """눈 상자: 앞·옆면에 빛나는 눈동자."""
    def f(F):
        r = np.hypot((F.u - .5) * 1.9, (F.v - .5) * 1.9); c = mix(core, iris, np.clip(r * 1.1, 0, 1)); F.glow = np.where(r < 1.25, glow, .0)
        if white is not None: c = np.where((r > .72)[..., None], white, c); F.glow = np.where(r > .72, 0, F.glow)
        if slit is not None: p = np.abs(F.u - .5) < .12; c = np.where((p & (r < .95))[..., None], slit, c); F.glow = np.where(p, 0, F.glow)
        return c
    return f
def pelt(base, lo, hi, seed=0, mark=None, markc=None, belly=None, bellyh=.2, tip=0.0, big=.18):
    """결이 살아 있는 털가죽. mark(F) → 무늬 0~1, belly = 배 색(아래쪽 비율 bellyh)."""
    def f(F):
        ln = 6 + (hsh(F.i // 2, F.i * 0 + 1, F.i * 0 + seed) * 4).astype(int); j = F.j + (hsh(F.i // 2, F.i * 0, F.i * 0 + seed) * 9).astype(int); k = (j % ln) / ln; n = hsh(F.i // 2, j // ln, F.i * 0 + seed + 3)
        c = mix(lo, base, .35 + .8 * n); c = np.where((n > .84)[..., None], hi, c); c = c * (1.1 - .3 * k)[..., None]; c = c * (1 - big + 2 * big * fbm(F.x * .35 + 7, F.y * .35, F.z * .35, seed + 5))[..., None]
        if belly is not None:
            b = F.box; e = b[1] + b[4] * (1 - bellyh) + .8 * (noise(F.x * .9, F.z * .9, F.z * 0, seed + 8) - .5); m = (F.y > e) & (F.name != "top"); c = np.where(m[..., None], np.asarray(belly) * (.86 + .2 * n)[..., None], c)
        if mark is not None: q = mark(F); q = np.clip(q * (1.15 if belly is None else np.where(F.y > e, .35, 1.15)), 0, 1); c = mix(c, np.asarray(markc) * 1.0, q * (.8 + .2 * n))
        if tip and F.side: yb = (1 - F.v) * F.H / K; F.a = np.where(yb < tip * hsh(F.i // 2, F.i * 0 + seed + 9, F.i * 0), 0, F.a)
        return c
    return f
def stripes(period=3.4, width=.32, seed=0, axis="z", taper=True):
    """호랑이 줄무늬: 등에서 굵고 배로 갈수록 가늘게, 가지를 친다."""
    def f(F):
        a = F.z if axis == "z" else F.y; o = F.y if axis == "z" else F.x + F.z; w = 2.4 * (fbm(F.x * .25 + 3, F.y * .28, F.z * .16, seed) - .5) + .9 * np.sin(o * .8 + a * .35); t = ((a + w * 1.6) / period) % 1.0; d = np.abs(t - .5) * 2
        b = F.box; v = np.clip((F.y - b[1]) / max(1, b[4]), 0, 1) if taper and axis == "z" else 0; ww = width * (1.25 - .85 * v) * (.6 + .9 * noise(F.x * .5, F.y * .45, F.z * .5, seed + 2)); return np.clip((ww - d) * 9, 0, 1)
    return f
def spots(size=2.2, seed=0, th=.36):
    def f(F): cid, e = voronoi(F.x / size + 30, F.y / size + 30, F.z / size + 30, seed); return np.clip((e - th) * 6, 0, 1) * (cid > .3)
    return f
def fringe(base, lo, hi, seed=0, up=False, sharp=1.0):
    """얇은 판에 그린 털 자락: 끝이 뾰족뾰족."""
    def f(F):
        if min(F.W, F.H) < 1: return np.zeros(F.u.shape + (3,))
        t = 1 - F.v if up else F.v; ax = F.i // 1; p = (F.i % 5) / 4.0; tooth = 1 - np.abs(p - .5) * 1.2; l = .45 + .55 * hsh(F.i // 5, F.i * 0 + seed, F.i * 0); F.a = np.where(t > np.clip(l * (.45 + .6 * tooth * sharp), .2, 1), 0, 1) if F.side else np.where(F.v * 0 > 1, 1, 0)
        n = hsh(ax, F.i * 0 + seed + 2, F.i * 0); c = mix(lo, base, .3 + n); c = np.where((n > .8)[..., None], hi, c); return c * (1.12 - .35 * t)[..., None]
    return f
def claw(base, tip): return lambda F: rim(F, mix(base, tip, np.clip((F.box[2] + F.box[5] - F.z) / F.box[5], 0, 1)), 1.15, .75)
def solid(c, v=.12, seed=0, glow=0.0):
    def f(F): F.glow = np.full(F.u.shape, float(glow)); return rim(F, np.asarray(c) * (1 - v + 2 * v * fbm(F.x * 1.1, F.y * 1.1, F.z * 1.1, seed))[..., None], 1.12, .78)
    return f
def curls(base, lo, hi, size=2.4, seed=0):
    """소용돌이 곱슬 갈기 (해태·기린·석사자)."""
    def f(F):
        a, b = (F.x, F.y) if F.name in ("north", "south") else (F.z, F.y) if F.side else (F.x, F.z); r = np.floor(b / size); a = a + np.where(r % 2 == 0, 0, size / 2); u, v = (a / size) % 1 - .5, (b / size) % 1 - .5; d = np.hypot(u, v); th = np.arctan2(v, u); s = np.sin(d * 21 - th); c = mix(base, hi, np.clip(s, 0, 1) * .7); c = mix(c, lo, np.clip(-s, 0, 1) * .85); c = np.where((d > .52)[..., None], np.asarray(lo) * .75, c); return rim(F, c, 1.05, .85)
    return f

# ---------------------------------------------------------------- 뼈대
class Rig:
    """front/hind: 엉덩이 관절 (x, y, z), 위뼈 L1, 아래뼈 L2, 발 높이 hA, 발이 놓이는 앞뒤 자리 rz."""
    def __init__(s, body, front, hind): s.body, s.f, s.h = body, front, hind
    def legs(s): return [(i, (s.f if i < 2 else s.h), -1 if i % 2 == 0 else 1) for i in range(4)]
def add_legs(m, rig, build, pre="", root=None):
    """build(m, i, name_up, name_low, name_foot, side, L) 이 상자를 단다."""
    for i, L, sd in rig.legs():
        a, l, f = [pre + n + str(i) for n in ("leg", "low", "foot")]; m.part(a, root, (sd * L["x"], L["y"], L["z"])); m.part(l, a, (0, L["l1"], 0)); m.part(f, l, (0, L["l2"], 0)); build(m, i, a, l, f, sd, L)
def ik(dz, dy, l1, l2, sign):
    D = max(abs(l1 - l2) + .05, min(l1 + l2 - .02, math.hypot(dz, dy))); a = math.atan2(dz, dy); A = math.acos(max(-1, min(1, (l1 * l1 + D * D - l2 * l2) / (2 * l1 * D)))); B = math.acos(max(-1, min(1, (l1 * l1 + l2 * l2 - D * D) / (2 * l1 * l2)))); up = a + sign * A; return up, -sign * (math.pi - B)
def stand(m, rig, dy=0, pitch=0, tz=(0, 0, 0, 0), lift=(0, 0, 0, 0), extra=None, pre=""):
    """선 자세 (미리보기용): 몸을 dy 만큼 내리고 pitch 만큼 기울여도 발은 땅에."""
    P = {pre + "body": {"rot": (pitch, 0, 0), "at": (0, dy, 0)}}; by, bz = rig.body[1] + dy, rig.body[2]
    for i, L, sd in rig.legs():
        oy, oz = L["y"] - rig.body[1], L["z"] - rig.body[2]; c, s_ = math.cos(pitch), math.sin(pitch); hy, hz = by + oy * c - oz * s_, bz + oy * s_ + oz * c
        u, l = ik(L["z"] + L["rz"] + tz[i] - hz, 24 - L["ha"] - lift[i] - hy, L["l1"], L["l2"], 1 if i < 2 else -1); P[pre + "leg%d" % i] = {"pos": (sd * L["x"], hy, hz), "abs": (u, 0, 0)}; P[pre + "low%d" % i] = {"abs": (l, 0, 0)}; P[pre + "foot%d" % i] = {"abs": (-u - l + (.35 * lift[i] / 3 if lift[i] else 0), 0, 0)}
    for k, v in (extra or {}).items(): P[k] = {**P.get(k, {}), **v}
    return P
def chain(m, prefix, parent, at, n, seg, first=(0, 0, 0), bend=(0, 0, 0), boxes=None):
    """꼬리·목 같은 사슬. boxes(i) → 상자 목록. seg = 마디 길이 (뒤 +z)."""
    p = parent
    for i in range(n): m.part("%s%d" % (prefix, i), p, at if i == 0 else (0, 0, seg), first if i == 0 else bend); [m.box("%s%d" % (prefix, i), *b) for b in boxes(i)]; p = "%s%d" % (prefix, i)
    return p

def write_geo(m, rig=None, doc=""):
    """client/geo/<Cls>Geo.java"""
    cls = m.cls + "Geo"; r = ""
    if rig: r = "\n    /** 앞·뒤 발의 {발 높이, 발이 놓이는 앞뒤 자리}. */\n    public static final float[] RIG = {%sf, %sf, %sf, %sf};\n" % (rig.f["ha"], rig.f["rz"], rig.h["ha"], rig.h["rz"])
    os.makedirs(GEODIR, exist_ok=True)
    open(os.path.join(GEODIR, cls + ".java"), "w").write("""package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** %s (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class %s {
    private %s() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "%s";
%s
    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
%s
        return LayerDefinition.create(mesh, %d, %d);
    }
}
""" % (doc, cls, cls, ";".join(n + "=" + m.path(n) for n in m.order if not m.leafy(n)), r, m.java(), m.tw, m.th))

def hface(skin, brow, iris, lip=None, wrinkle=0.0, anger=0.0, stub=None, mark=None, w=8.0, top=0.0, one=0, sclera=col("f0ece4"), eyeglow=0.0, seed=0):
    """사람 얼굴 (앞면). 높이 기준: 상자 위에서 눈까지 약 45%. anger 0~1 눈썹이 안쪽으로 내려온다. one=1 이면 왼눈(그림 오른쪽)을 가린다."""
    lip = skin * .72 if lip is None else lip
    def f(F):
        n = fbm(F.x * .9, F.y * .9, F.z * .9, seed); c = np.asarray(skin) * (.9 + .2 * n)[..., None]
        if F.name != "north": return rim(F, c, 1.05, .85)
        b = F.box; s = b[3] / 8.0; x = (F.x - b[0] - b[3] / 2) / s; y = (F.y - b[1]) / (b[4] / 8.6) - top; ax = np.abs(x)
        c = c * (1 - .16 * np.clip((ax - 2.4) / 1.6, 0, 1) - .1 * np.clip((y - 6.2) / 2, 0, 1))[..., None]; cheek = np.hypot((ax - 2.4) / 1.3, (y - 5.3) / 1.0) < 1; c = np.where(cheek[..., None], c * np.array([1.05, .95, .94]), c)
        so = (ax > .7) & (ax < 3.1) & (y > 3.1) & (y < 4.9); c = np.where(so[..., None], c * .84, c); ye = 4.15 - (ax - 1.9) * .22 * anger; e = np.hypot((ax - 1.9) / 1.05, (y - ye) / .52) < 1; ir = np.hypot((ax - 1.85) / .46, (y - ye) / .6) < 1
        c = np.where(e[..., None], sclera, c); c = np.where((e & ir)[..., None], iris, c); c = np.where((e & (np.hypot((ax - 1.85) / .2, (y - ye) / .26) < 1))[..., None], iris * .25, c); F.glow = np.where(e & ir, eyeglow, 0); lid = (np.abs(y - ye + .52) < .16) & (np.abs(ax - 1.9) < 1.15); c = np.where(lid[..., None], brow * .6, c)
        yb = 3.0 + (ax - 1.9) * -.42 * anger + .14 * np.abs(ax - 1.9); br = (np.abs(y - yb) < .3 + .12 * (ax < 2)) & (ax > .65) & (ax < 3.2); c = np.where(br[..., None], np.asarray(brow) * (.85 + .4 * hsh(F.i, F.j, F.i * 0))[..., None], c)
        no = (ax < .42 + np.clip(y - 4, 0, 2) * .14) & (y > 3.4) & (y < 5.85); c = np.where(no[..., None], np.asarray(skin) * (1.1 - .22 * ax)[..., None], c); c = np.where(((ax > .22) & (ax < .62) & (np.abs(y - 5.75) < .18))[..., None], skin * .5, c)
        mo = (ax < 1.45) & (np.abs(y - 6.85 - .12 * ax * (1 if anger else -.6)) < .3); c = np.where(mo[..., None], lip, c); c = np.where((mo & (np.abs(y - 6.85 - .12 * ax * (1 if anger else -.6)) < .11))[..., None], lip * .45, c)
        if wrinkle: w_ = (np.abs(((y * 1.0 + .12 * ax * ax) % .9) - .45) < .1) & (y < 2.6) & (ax < 2.8) | (np.abs(ax - 1.5 - (y - 5) * .55) < .12) & (y > 5) & (y < 6.8) | (np.abs(y - 4.95 - .1 * ax) < .1) & (ax > 1.1) & (ax < 2.8); c = np.where(w_[..., None], c * (1 - .28 * wrinkle), c)
        if stub is not None: st = (y > 5.9 - .25 * ax) & ~mo & (hsh(F.i, F.j, F.i * 0 + 5) > .25); c = np.where(st[..., None], stub, c)
        if one: pt = np.hypot((x - 1.9) / 1.6, (y - 4.1) / 1.25) < 1; st = np.abs(y - 3.6 + (x - 1.9) * .45) < .2; c = np.where((pt | st)[..., None], col("1a1418"), c); F.glow = np.where(pt | st, 0, F.glow); sc = pt & (np.abs(x - 1.9 - (y - 4) * .1) < .13); c = np.where(sc[..., None], col("c8a040"), c)
        if mark is not None: q, mc = mark(x, y); c = np.where(q[..., None], mc, c)
        return c
    return f
def wing_mem(base, lo, vein, seed=0, sg=1, scallop=2.0, glow=None):
    """박쥐·용 날개 막 (위·아래 면만)."""
    def f(F):
        if F.side: F.a = np.zeros_like(F.u); return np.zeros(F.u.shape + (3,))
        b = F.box; t = (F.x - b[0]) / b[3]; t = t if sg > 0 else 1 - t; z = (F.z - b[2]) / b[5]; n = fbm(F.x * .5, F.z * .5, F.z * 0, seed); c = mix(lo, base, z * 1.0 + n * .6); v = np.abs(((F.x * .9 * sg + F.z * .35 + 2 * n) % 3.4) - 1.7) < .15; c = np.where(v[..., None], vein, c); F.glow = np.where(v & (glow is not None), glow or 0, 0)
        lim = .82 + .18 * np.abs(np.sin(t * math.pi * scallop + .3)) - .08 * noise(F.x * .9, F.z * 0, F.z * 0, seed + 7); F.a = np.where(z > lim, 0, 1); return np.where((z > lim - .06)[..., None], c * .6, c)
    return f
