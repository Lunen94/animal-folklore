# 악마·드래곤 날개 (등 장식): 뼈대 + 날개막 입체 모델 설계.
# 기준: mod-board [366]·[367] 시안 (사용자 첨부). 뿌리는 견갑골, 상완·전완이 뒤·위로 뻗고 손목(갈고리)에서 손가락이 뒤·아래로 접힌다.
#
# 날개 한 쪽 = mount(등 고정) → root(쓸어 넘김) → arm(상완) → fore(전완) → wrist(관절·갈고리) → f0..f3(손가락) → tip(마디·발톱)
# 날개막: 펼친 자세에서 날개막 다각형을 만들고, 막의 각 칸을 가장 가까운 뼈에 붙인다 (상완·전완·손가락마다 한 장).
#         접으면 각 조각이 제 뼈를 따라 겹쳐 접힌다 → 펼침·접힘이 같은 골격의 움직임.
# 출력: (1) Java BoneWingsGeometry.java  (2) 텍스처 wings/demon.png·dragon.png  (3) 미리보기 (--preview 경로)
# 좌표: 마크 모델 공간 (x: 플레이어 왼쪽 +, y: 아래 +, z: 뒤 +), 1 = 1픽셀. 오른쪽 날개를 만들고 왼쪽은 거울(mirror) 상자.
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
A = os.path.join(ROOT, "src/main/resources/assets/animalfolklore")
JAVA = os.path.join(ROOT, "src/main/java/com/example/animalfolklore/folkgear/client/BoneWingsGeometry.java")
D2R = math.pi / 180


def C(h, a=255): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (a,)
def mix(a, b, t): return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3)) + (255,)


# ------------------------------------------------------------------ 설계값
SPEC = {
    "demon": dict(
        mount_x=1.7, mount_y=2.5, mount=2, t_arm=2, t_fin=1, joint=3, knuckle=2,
        L1=6, L2=7,
        fingers=[(11, 9, -12), (10, 9, -10), (9, 8, -8), (8, 7, -6)],    # (마디1, 마디2, 굽힘°)
        sag=0.20, p0=(-2.0, 7.5),
        pal=dict(bone=C("221a1e"), bone_hi=C("3a2c32"), bone_lo=C("140f12"), joint=C("2e2228"), claw=C("1a1215"), claw_tip=C("5a1c1c"),
                 m_deep=C("7a0e18"), m_red=C("a81e24"), m_hot=C("cc3a26"), m_org=C("e0662e"), m_rim=C("f08a3a")),
    ),
    "dragon": dict(
        mount_x=1.7, mount_y=2.5, mount=3, t_arm=3, t_fin=2, joint=3, knuckle=2,
        L1=6, L2=7,
        fingers=[(11, 9, -10), (10, 9, -8), (9, 8, -6), (8, 7, -4)],
        sag=0.18, p0=(-2.0, 7.5),
        pal=dict(bone=C("3c393f"), bone_hi=C("56525a"), bone_lo=C("26242a"), joint=C("48444c"), scale=C("5e5a64"), scale_lo=C("2c2a30"),
                 claw=C("d8ccae"), claw_tip=C("f4eedc"), claw_lo=C("b4a684"),
                 m_edge=C("faf6ea"), m_mid=C("f0e8d2"), m_in=C("e4d8bc"), m_dark=C("cabc9c")),
    ),
}
# 자세 (오른쪽 날개 기준 각도°; 손가락은 날개 평면 안의 절대 각, 0 = 바깥, 양수 = 위)
POSE = {
    "spread": dict(root=(0.0, 0.30, 0.0), arm=30, elbow=-10, fin=[-15, -45, -75, -105], fin_y=[0, 0, 0, 0]),
    "fold":   dict(root=(0.0, 1.5708, 0.0), arm=14, elbow=-14, arm_y=-0.12, fore_y=-0.22, fin=[-50, -68, -86, -104], fin_y=[-0.28, -0.20, -0.12, -0.04]),
}


def dir2(phi): return np.array([-math.cos(phi), -math.sin(phi)])
def rot2(th): c, s = math.cos(th), math.sin(th); return np.array([[c, -s], [s, c]])


# ------------------------------------------------------------------ 상자·부위
class Box:
    def __init__(self, x, y, z, w, h, d, mat, mirror=False):
        self.x, self.y, self.z, self.w, self.h, self.d, self.mat, self.mirror = x, y, z, w, h, d, mat, mirror
        self.uv = None


class Part:
    def __init__(self, name, off=(0, 0, 0), rot=(0, 0, 0), anim=None):
        self.name, self.off, self.rot, self.anim = name, tuple(off), tuple(rot), anim
        self.boxes, self.children = [], []

    def add(self, *a, **k): self.boxes.append(Box(*a, **k)); return self
    def child(self, p): self.children.append(p); return p


def frames_of(kind, pose_name):
    s = SPEC[kind]; P = POSE[pose_name]
    a, e = P["arm"] * D2R, P["elbow"] * D2R
    E = s["L1"] * dir2(a); W = E + s["L2"] * dir2(a + e)
    fr = {"arm": (a, np.zeros(2)), "fore": (a + e, E)}
    for i in range(4): fr[f"f{i}"] = (P["fin"][i] * D2R, W)
    return fr


def wing_geometry(kind):
    """오른쪽 날개의 2D 골격(펼친 자세, root 좌표)과 날개막 조각."""
    s = SPEC[kind]; P = POSE["spread"]
    a, e = P["arm"] * D2R, P["elbow"] * D2R
    R0 = np.zeros(2); E = R0 + s["L1"] * dir2(a); W = E + s["L2"] * dir2(a + e)
    fingers = []
    for i, (s1, s2, bend) in enumerate(s["fingers"]):
        f = P["fin"][i] * D2R
        K = W + s1 * dir2(f); T = K + s2 * dir2(f + bend * D2R)
        fingers.append((f, K, T))
    P0 = np.array(s["p0"])
    # 날개막 외곽: P0 → 뿌리 → 팔꿈치 → 손목 → 첫 손가락 → (가장자리 물결) → P0
    def scallop(Pa, Pb, n=10):
        mid = (Pa + Pb) / 2; to = W - mid; to = to / (np.linalg.norm(to) + 1e-9)
        ctrl = mid + to * s["sag"] * np.linalg.norm(Pb - Pa) * 2
        return [(1 - t) ** 2 * Pa + 2 * (1 - t) * t * ctrl + t * t * Pb for t in np.linspace(0, 1, n)[1:]]
    tips = [T for _, _, T in fingers]
    edge = [tips[0]]
    for Pa, Pb in zip(tips + [], tips[1:] + [P0]):
        edge += scallop(Pa, Pb)
    poly = [P0, R0, E, W, fingers[0][1]] + edge[:-1]
    segs = {"arm": [(R0, E)], "fore": [(E, W)]}
    for i, (f, K, T) in enumerate(fingers):
        segs[f"f{i}"] = [(W, K), (K, T)]
    # 부위 → (root 좌표로 가는 2D 변환: 회전각, 원점)
    frames = {"arm": (a, R0), "fore": (a + e, E)}
    for i, (f, K, T) in enumerate(fingers):
        frames[f"f{i}"] = (f, W)
    return dict(E=E, W=W, fingers=fingers, poly=np.array(poly), edge=np.array(edge), segs=segs, frames=frames, P0=P0,
                fold=frames_of(kind, "fold"))


def mem_mask(G, g, loc):
    """뼈 g 의 좌표 loc (N,2) 중 날개막으로 칠할 칸: 펼침 다각형 안 + 가장 가까운 뼈 + 접힘·펼침 모두 뿌리 뒤(몸 안으로 안 들어감)."""
    th, org = G["frames"][g]; pts = loc @ rot2(th).T + org
    ins, names, dist, ed, dmin = membrane_info(G, pts)
    k = names.index(g)
    thf, orgf = G["fold"][g]; pf = loc @ rot2(thf).T + orgf
    ok = ins & (dist[k] <= dmin + 2.0) & (pts[:, 0] <= -0.3) & (pf[:, 0] <= -0.3)
    return ok, ed, dmin


def seg_dist(p, a, b):
    ab = b - a; t = np.clip(((p - a) @ ab) / (ab @ ab), 0, 1)
    return np.linalg.norm(p - (a + np.outer(t, ab) if p.ndim > 1 else a + t * ab), axis=-1)


def inside(poly, pts):
    x, y = pts[:, 0], pts[:, 1]; n = len(poly); res = np.zeros(len(pts), bool)
    for i in range(n):
        x1, y1 = poly[i]; x2, y2 = poly[(i + 1) % n]
        c = ((y1 > y) != (y2 > y)) & (x < (x2 - x1) * (y - y1) / (y2 - y1 + 1e-12) + x1)
        res ^= c
    return res


def membrane_info(G, pts):
    """pts (N,2) root 좌표 → (막 안?, 가장 가까운 무리, 무리별 거리, 가장자리까지 거리, 뼈까지 거리)"""
    ins = inside(G["poly"], pts)
    names = list(G["segs"]); dist = np.full((len(names), len(pts)), 1e9)
    for k, n in enumerate(names):
        for a_, b_ in G["segs"][n]:
            dist[k] = np.minimum(dist[k], seg_dist(pts, a_, b_))
    ed = np.full(len(pts), 1e9); E_ = G["edge"]
    for i in range(len(E_) - 1):
        ed = np.minimum(ed, seg_dist(pts, E_[i], E_[i + 1]))
    return ins, names, dist, ed, dist.min(0)


def panel_for(G, g):
    """무리 g 의 날개막 조각: 그 뼈의 좌표에서 (x0, y0, w, h)."""
    th, org = G["frames"][g]; M = rot2(th)
    xs, ys = np.meshgrid(np.arange(-40, 12), np.arange(-30, 30))
    loc = np.stack([xs.ravel() + 0.5, ys.ravel() + 0.5], 1)
    take, _, _ = mem_mask(G, g, loc)
    if not take.any(): return None
    lx, ly = xs.ravel()[take], ys.ravel()[take]
    return (int(lx.min()), int(ly.min()), int(lx.max() - lx.min() + 1), int(ly.max() - ly.min() + 1))


def build(kind):
    """부위 나무 (body 아래). 오른쪽을 만들고 왼쪽은 거울."""
    s = SPEC[kind]; P = POSE["spread"]; G = wing_geometry(kind)
    body = Part("body")
    back = body.child(Part("back", (0, 0, 2.0)))
    if kind == "dragon":   # 어깨를 가로지르는 비늘 등줄기 + 작은 가시 둘
        back.add(-2.5, 0.5, -1.0, 5, 3, 2, "scale")
        for sx in (-1, 1):
            sp = back.child(Part(f"spike_{'r' if sx < 0 else 'l'}", (sx * 1.2, 1.0, 0.8), (-0.7, 0, 0)))
            sp.add(-0.5, -3.0, -0.5, 1, 3, 1, "claw")
    a, e = P["arm"] * D2R, P["elbow"] * D2R
    for side in ("r", "l"):
        m = 1 if side == "r" else -1
        mir = side == "l"
        def X(x0, w): return (x0 if not mir else -(x0 + w))   # 거울 상자 위치
        def B(part, x, y, z, w, h, d, mat): part.add(X(x, w), y, z, w, h, d, mat, mirror=mir)
        mt = s["mount"]
        mount = back.child(Part(f"{side}_mount", (-m * s["mount_x"], s["mount_y"], 0)))
        # 견갑골 받침: 좌우 폭 2 (갑옷 팔 안쪽 면 |x|=3 안쪽에 머문다), 드래곤은 위아래로 길게
        B(mount, -1.0, -mt / 2, -1.0, 2, mt, 2, "joint")
        if kind == "dragon":
            B(mount, -1.0, -mt / 2 - 1, -0.5, 2, 1, 3, "scale")
        root = mount.child(Part(f"{side}_root", (0, 0, 0.5), anim=("root", m)))
        arm = root.child(Part(f"{side}_arm", anim=("arm", m)))
        t = s["t_arm"]
        B(arm, -s["L1"], -t / 2, -1.0, s["L1"], t, 2, "bone")    # 상완: 좌우 두께 2 (갑옷 팔과 안 닿게), 위아래는 종류별
        fore = arm.child(Part(f"{side}_fore", (-m * s["L1"], 0, 0), anim=("fore", m)))
        B(fore, -s["L2"], -t / 2, -t / 2, s["L2"], t, t, "bone")
        j = s["joint"]
        B(fore, -j / 2, -j / 2, -j / 2, j, j, j, "joint")   # 팔꿈치 (갑옷 팔이 닿는 깊이라 두께 ≤ 3)
        if kind == "dragon":   # 상완·전완 윗면을 덮는 비늘판 (조금씩 기울어 겹친다)
            for host, L, nm in ((arm, s["L1"], "as"), (fore, s["L2"], "fs")):
                for k in range(int(L // 3)):
                    sc = host.child(Part(f"{side}_{nm}{k}", (-m * (2.0 + 3 * k), -t / 2, 0), (0, 0, m * 0.22)))
                    wz = 2 if nm == "as" else 3
                    B(sc, -2.0, -1.0, -wz / 2, 4, 1, wz, "scale")
        wrist = fore.child(Part(f"{side}_wrist", (-m * s["L2"], 0, 0)))
        jw = j + 1 if kind == "demon" else j + 2
        B(wrist, -jw / 2, -jw / 2, -jw / 2, jw, jw, jw, "joint")
        # 손목 갈고리: 펼친 자세에서 위로 서고 바깥(접으면 뒤)으로 휜다
        hk = wrist.child(Part(f"{side}_hook", (0, -jw / 2 + 0.5, 0), (0, 0, m * (90 * D2R - (a + e)))))
        if kind == "dragon":
            B(hk, -3, -1.5, -1.5, 3, 3, 3, "claw")
            h2 = hk.child(Part(f"{side}_hook2", (-m * 3, 0, 0), (0, 0, m * -0.55))); B(h2, -3, -1, -1, 3, 2, 2, "claw")
            h3 = h2.child(Part(f"{side}_hook3", (-m * 3, 0, 0), (0, 0, m * -0.6))); B(h3, -2, -0.5, -0.5, 2, 1, 1, "claw_tip")
        else:
            B(hk, -3, -1, -1, 3, 2, 2, "claw")
            h2 = hk.child(Part(f"{side}_hook2", (-m * 3, 0, 0), (0, 0, m * -0.6))); B(h2, -3, -0.5, -0.5, 3, 1, 1, "claw")
            h3 = h2.child(Part(f"{side}_hook3", (-m * 3, 0, 0), (0, 0, m * -0.7))); B(h3, -2, -0.5, -0.5, 2, 1, 1, "claw_tip")
        # 손가락
        tf, kn = s["t_fin"], s["knuckle"]
        for i, (s1, s2, bend) in enumerate(s["fingers"]):
            f = wrist.child(Part(f"{side}_f{i}", anim=(f"f{i}", m)))
            B(f, -s1, -tf / 2, -tf / 2, s1, tf, tf, "bone")
            B(f, -s1 - kn / 2, -kn / 2, -kn / 2, kn, kn, kn, "joint")
            tip = f.child(Part(f"{side}_f{i}t", (-m * s1, 0, 0), (0, 0, m * bend * D2R)))
            B(tip, -s2, -tf / 2, -tf / 2, s2, tf, tf, "bone")
            cl = tip.child(Part(f"{side}_f{i}c", (-m * s2, 0, 0), (0, 0, m * -0.35)))
            if kind == "dragon":
                B(cl, -2, -1, -1, 2, 2, 2, "claw"); c2 = cl.child(Part(f"{side}_f{i}c2", (-m * 2, 0, 0), (0, 0, m * -0.5))); B(c2, -1, -0.5, -0.5, 1, 1, 1, "claw_tip")
            else:
                B(cl, -2, -0.5, -0.5, 2, 1, 1, "claw_tip")
            if kind == "demon" and i < 3:   # 마디 뒤 작은 가시 (뾰족한 윤곽)
                sp = f.child(Part(f"{side}_f{i}s", (-m * s1, 0, 0), (0, 0, m * 0.9))); B(sp, -2, -0.5, -0.5, 2, 1, 1, "claw")
        # 날개막 조각 (뼈 좌표의 판, 두께 0)
        hosts = {"arm": arm, "fore": fore}
        for i in range(4): hosts[f"f{i}"] = next(c for c in wrist.children if c.name == f"{side}_f{i}")
        for g, host in hosts.items():
            pn = panel_for(G, g)
            if pn is None: continue
            x0, y0, w, h = pn
            host.add(X(x0, w), y0, 0.0, w, h, 0, ("mem", g), mirror=mir)
    return body, G


# ------------------------------------------------------------------ 바닐라 Cube UV (mirror 포함)
def cube_polys(b):
    x0, y0, z0 = b.x, b.y, b.z; x1, y1, z1 = x0 + b.w, y0 + b.h, z0 + b.d
    if b.mirror: x0, x1 = x1, x0
    V = [(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0), (x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)]
    u, v = b.uv; w, h, d = b.w, b.h, b.d
    f, f1, f2, f3, f4, f5 = u, u + d, u + d + w, u + d + w + w, u + d + w + d, u + d + w + d + w
    f6, f7, f8 = v, v + d, v + d + h
    spec = [("down", (5, 4, 0, 1), f1, f6, f2, f7), ("up", (2, 3, 7, 6), f2, f7, f3, f6), ("west", (0, 4, 7, 3), f, f7, f1, f8),
            ("north", (1, 0, 3, 2), f1, f7, f2, f8), ("east", (5, 1, 2, 6), f2, f7, f4, f8), ("south", (4, 5, 6, 7), f4, f7, f5, f8)]
    out = []
    for name, idx, u1, v1, u2, v2 in spec:
        if (name in ("down", "up") and (w == 0 or d == 0)) or (name in ("west", "east") and (d == 0 or h == 0)) or (name in ("north", "south") and (w == 0 or h == 0)):
            continue
        pts = [V[i] for i in idx]; uvs = [(u2, v1), (u1, v1), (u1, v2), (u2, v2)]
        if b.mirror: pts, uvs = pts[::-1], uvs[::-1]
        out.append((name, pts, uvs))
    return out


def pack(boxes, W=128):
    x = y = rowh = 0
    for b in sorted(boxes, key=lambda b: -(b.d + b.h)):
        bw, bh = int(round(2 * (b.d + b.w))), int(round(b.d + b.h))
        if x + bw > W: x, y, rowh = 0, y + rowh, 0
        b.uv = (x, y); x += bw; rowh = max(rowh, bh)
    H = y + rowh
    return W, 1 << max(5, (H - 1).bit_length())


def all_parts(p):
    yield p
    for c in p.children: yield from all_parts(c)


def membrane_color(kind, G, g, loc):
    s = SPEC[kind]; pal = s["pal"]
    ok, ed, dmin = mem_mask(G, g, loc)
    cols = []
    for i in range(len(loc)):
        if not ok[i]: cols.append(None); continue
        e_, bd = ed[i], dmin[i]
        if kind == "demon":
            c = pal["m_rim"] if e_ < 0.8 else pal["m_org"] if e_ < 1.9 else pal["m_hot"] if e_ < 3.4 else pal["m_red"] if e_ < 6.5 else pal["m_deep"]
            if bd < 1.3 and e_ >= 1.9: c = mix(c, pal["m_deep"], 0.55)
        else:
            c = pal["m_edge"] if e_ < 1.2 else pal["m_mid"] if e_ < 4.5 else pal["m_in"]
            if bd < 1.6: c = pal["m_dark"] if e_ >= 1.2 else pal["m_mid"]
        cols.append(c)
    return cols


def texture(kind, body, G):
    boxes = [b for p in all_parts(body) for b in p.boxes if not b.mirror]
    W, H = pack(boxes)
    # 왼쪽(거울) 상자는 같은 자리의 오른쪽 상자 UV 를 쓴다
    right = {}
    for p in all_parts(body):
        if p.name.startswith("r_") or not p.name.startswith("l_"):
            for b in p.boxes: right.setdefault((p.name, len(right)), b)
    for p in all_parts(body):
        if p.name.startswith("l_"):
            twin = next(q for q in all_parts(body) if q.name == "r_" + p.name[2:])
            for b, bt in zip(p.boxes, twin.boxes): b.uv = bt.uv
    img = Image.new("RGBA", (W, H), (0, 0, 0, 0)); px = img.load()
    pal = SPEC[kind]["pal"]
    for p in all_parts(body):
        if p.name.startswith("l_"): continue
        for b in p.boxes:
            for name, pts, uvs in cube_polys(b):
                (ua, va), (ub, vb) = uvs[1], uvs[3]     # (u1,v1) … (u2,v2)
                us, vs = sorted((ua, ub)), sorted((va, vb))
                cells = [(uu, vv) for vv in range(int(vs[0]), int(vs[1])) for uu in range(int(us[0]), int(us[1]))]
                if not cells: continue
                P = np.array(pts, float)
                loc = []
                for uu, vv in cells:
                    fu = (uu + 0.5 - ua) / (ub - ua); fv = (vv + 0.5 - va) / (vb - va)
                    top = P[1] + (P[0] - P[1]) * fu; bot = P[2] + (P[3] - P[2]) * fu
                    loc.append(top + (bot - top) * fv)
                loc = np.array(loc)
                if isinstance(b.mat, tuple):
                    cols = membrane_color(kind, G, b.mat[1], loc[:, :2])
                else:
                    cols = [bone_color(kind, b, name, q) for q in loc]
                for (uu, vv), c in zip(cells, cols):
                    if c is not None and 0 <= uu < W and 0 <= vv < H: px[uu, vv] = c
    return img


def bone_color(kind, b, face, q):
    pal = SPEC[kind]["pal"]
    top = face == "down"; bot = face == "up"   # 바닐라 이름: down 면이 minY(위), up 면이 maxY(아래)
    m = b.mat
    if m in ("claw", "claw_tip"):
        if kind == "dragon":
            t = (b.x + b.w - q[0]) / max(1e-6, b.w)            # 0 뿌리 → 1 끝 (뼈는 -x 로 뻗는다)
            if m == "claw_tip": return pal["claw_tip"]
            return pal["claw_lo"] if t < 0.34 else pal["claw"] if t < 0.8 or not top else pal["claw_tip"]
        if m == "claw_tip": return pal["claw_tip"]
        return pal["bone_hi"] if top else pal["claw"]
    if m == "scale":
        if bot: return pal["scale_lo"]
        if face in ("north", "south", "west", "east") and q[1] > b.y + b.h - 0.6 and b.h > 1: return pal["scale_lo"]
        return pal["scale"] if top else mix(pal["scale"], pal["scale_lo"], 0.35)
    if m == "joint":
        return mix(pal["joint"], pal["bone_hi"], 0.5) if top else pal["bone_lo"] if bot else pal["joint"]
    return pal["bone_hi"] if top else pal["bone_lo"] if bot else pal["bone"]


# ------------------------------------------------------------------ 자세 (Java BoneWingsModel.pose 와 같은 식)
TYPE_ID = {"root": 0, "arm": 1, "fore": 2, "f0": 3, "f1": 4, "f2": 5, "f3": 6}


def anim_table(body):
    rows = []
    for p in all_parts(body):
        if not p.anim: continue
        key, side = p.anim
        Fd, Sd = POSE["fold"], POSE["spread"]
        def rot(Pd):
            if key == "root": return Pd["root"]
            if key == "arm": return (0, Pd.get("arm_y", 0.0), Pd["arm"] * D2R)
            if key == "fore": return (0, Pd.get("fore_y", 0.0), Pd["elbow"] * D2R)
            i = int(key[1]); rel = (Pd["fin"][i] - Pd["arm"] - Pd["elbow"]) * D2R
            return (0, Pd["fin_y"][i], rel)
        rows.append((p, TYPE_ID[key], side, rot(Fd), rot(Sd)))
    return rows


def pose(rows, open_, walk_pos=0.0, walk_speed=0.0, age=0.0, crouch=False, swim=False):
    amp = min(1.0, max(0.0, walk_speed)); ph = walk_pos * 0.6662 * 2
    o = 0.0 if swim else open_
    tight = (0.10 if crouch else 0.0) + (0.12 if swim else 0.0)
    for p, t, side, F, S in rows:
        x, y, z = (F[k] + (S[k] - F[k]) * o for k in range(3))
        if t == 0:
            y += tight + (1 - o) * 0.025 * math.sin(age * 0.05)
            z += 0.05 * amp * math.sin(ph); x += 0.04 * amp * math.sin(ph + 0.5)
        elif t == 1: z += 0.05 * amp * math.sin(ph - 0.6)
        elif t == 2: z += 0.06 * amp * math.sin(ph - 1.1)
        else:
            fi = t - 3
            z += 0.07 * amp * math.sin(ph - 1.5 - 0.25 * fi) - tight * 0.4
            y += 0.04 * amp * math.sin(ph - 1.8)
        p.rot = (x, side * y, side * z)


# ------------------------------------------------------------------ Java
def jf(v): return f"{v:.4f}F" if abs(v) > 1e-9 else "0.0F"


def java(models):
    L = ["package com.example.animalfolklore.folkgear.client;", "",
         "import net.minecraft.client.model.geom.PartPose;", "import net.minecraft.client.model.geom.builders.*;", "",
         "/** tools/bone_wings.py 가 만든다 — 손으로 고치지 말 것. 악마·드래곤 날개의 상자·관절·접힘/펼침 각도. */",
         "public final class BoneWingsGeometry {", "    private BoneWingsGeometry() {}", ""]
    for kind, (body, W_, H_) in models.items():
        L.append(f"    public static LayerDefinition {kind}() {{")
        L.append("        MeshDefinition mesh = new MeshDefinition();")
        L.append("        PartDefinition p0 = mesh.getRoot();")
        cnt = [0]
        def emit(p, parent):
            cnt[0] += 1; v = f"p{cnt[0]}"
            cb = "CubeListBuilder.create()"
            for b in p.boxes:
                cb += f".texOffs({b.uv[0]}, {b.uv[1]}).mirror({'true' if b.mirror else 'false'}).addBox({jf(b.x)}, {jf(b.y)}, {jf(b.z)}, {jf(b.w)}, {jf(b.h)}, {jf(b.d)})"
            x, y, z = p.off; rx, ry, rz = p.rot
            L.append(f"        PartDefinition {v} = {parent}.addOrReplaceChild(\"{p.name}\", {cb}, PartPose.offsetAndRotation({jf(x)}, {jf(y)}, {jf(z)}, {jf(rx)}, {jf(ry)}, {jf(rz)}));")
            for c in p.children: emit(c, v)
        saved = {p.name: p.rot for p in all_parts(body)}
        rows = anim_table(body); pose(rows, 0.0)   # 기본 자세 = 접힘
        emit(body, "p0")
        L.append(f"        return LayerDefinition.create(mesh, {W_}, {H_});")
        L.append("    }")
        # 움직이는 부위 표
        def path(target):
            def walk(p, acc):
                if p is target: return acc + [p.name]
                for c in p.children:
                    r = walk(c, acc + [p.name])
                    if r: return r
            return walk(body, [])
        L.append(f"    public static final String[][] {kind.upper()}_PATHS = {{" + ", ".join("{" + ", ".join(f'\"{n}\"' for n in path(p)) + "}" for p, *_ in rows) + "};")
        L.append(f"    public static final int[] {kind.upper()}_TYPE = {{" + ", ".join(str(t) for _, t, *_ in rows) + "};")
        L.append(f"    public static final float[] {kind.upper()}_SIDE = {{" + ", ".join(jf(sd) for _, _, sd, *_ in rows) + "};")
        L.append(f"    public static final float[][] {kind.upper()}_FOLD = {{" + ", ".join("{" + ", ".join(jf(v) for v in F) + "}" for *_, F, S in rows) + "};")
        L.append(f"    public static final float[][] {kind.upper()}_SPREAD = {{" + ", ".join("{" + ", ".join(jf(v) for v in S) + "}" for *_, F, S in rows) + "};")
        L.append("")
    L.append("}")
    open(JAVA, "w").write("\n".join(L) + "\n")


# ------------------------------------------------------------------ 미리보기 (게임과 같은 상자·UV, 소프트웨어 래스터)
def rotm(r):
    rx, ry, rz = r
    cx, sx, cy, sy, cz, sz = math.cos(rx), math.sin(rx), math.cos(ry), math.sin(ry), math.cos(rz), math.sin(rz)
    Rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]]); Ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]); Rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return Rz @ Ry @ Rx


def collect(p, M, t, tex, out, hidden=()):
    if p.name in hidden: return
    M2 = M @ rotm(p.rot); t2 = t + M @ np.array(p.off, float)
    for b in p.boxes:
        for name, pts, uvs in cube_polys(b):
            out.append(([M2 @ np.array(q, float) + t2 for q in pts], uvs, tex))
    for c in p.children: collect(c, M2, t2, tex, out, hidden)


PLAYER = dict(skin=C("c89a78"), hair=C("3a2818"), shirt=C("3c8c96"), pants=C("343c84"), shoe=C("3a3a40"), armor=C("b8bcc4"), armor_hi=C("d8dce2"))


def player_quads(walk_pos=0.0, walk_speed=0.0, crouch=False, armor=False):
    """단색 플레이어 (바닐라 HumanoidModel 걷기·웅크리기 식을 따름). (quads, body 변환)"""
    q = []
    sw = math.cos(walk_pos * 0.6662) * 2.0 * walk_speed * 0.5
    sw2 = math.cos(walk_pos * 0.6662) * 1.4 * walk_speed
    body_r = (0.5, 0, 0) if crouch else (0, 0, 0)
    off = {"head": (0, 4.2 if crouch else 0, 0), "body": (0, 3.2 if crouch else 0, 0),
           "rarm": (-5, 5.2 if crouch else 2, 0), "larm": (5, 5.2 if crouch else 2, 0),
           "rleg": (-1.9, 12.2 if crouch else 12, 4.0 if crouch else 0.1), "lleg": (1.9, 12.2 if crouch else 12, 4.0 if crouch else 0.1)}
    rot = {"head": (0, 0, 0), "body": body_r, "rarm": (-sw + (0.4 if crouch else 0), 0, 0), "larm": (sw + (0.4 if crouch else 0), 0, 0),
           "rleg": (sw2, 0, 0), "lleg": (-sw2, 0, 0)}
    def box(part, x, y, z, w, h, d, col, inf=0.0):
        M = rotm(rot[part]); t = np.array(off[part], float)
        b = Box(x - inf, y - inf, z - inf, w + 2 * inf, h + 2 * inf, d + 2 * inf, None); b.uv = (0, 0)
        for name, pts, uvs in cube_polys(b):
            q.append(([M @ np.array(p_, float) + t for p_ in pts], None, col))
    box("head", -4, -8, -4, 8, 8, 8, PLAYER["skin"]); box("head", -4.2, -8.2, -4.2, 8.4, 2.4, 8.4, PLAYER["hair"]); box("head", -4.2, -8.2, 0, 8.4, 6, 4.2, PLAYER["hair"])
    box("body", -4, 0, -2, 8, 12, 4, PLAYER["shirt"])
    box("rarm", -3, -2, -2, 4, 12, 4, PLAYER["skin"]); box("larm", -1, -2, -2, 4, 12, 4, PLAYER["skin"])
    box("rarm", -3.1, -2.1, -2.1, 4.2, 4, 4.2, PLAYER["shirt"]); box("larm", -1.1, -2.1, -2.1, 4.2, 4, 4.2, PLAYER["shirt"])
    for lg in ("rleg", "lleg"):
        box(lg, -2, 0, -2, 4, 12, 4, PLAYER["pants"]); box(lg, -2.1, 9, -2.1, 4.2, 3.1, 4.2, PLAYER["shoe"])
    if armor:
        box("body", -4, 0, -2, 8, 12, 4, PLAYER["armor"], 1.0)
        box("rarm", -3, -2, -2, 4, 12, 4, PLAYER["armor"], 1.0); box("larm", -1, -2, -2, 4, 12, 4, PLAYER["armor"], 1.0)
    return q, (rotm(body_r), np.array(off["body"], float))


def render(quads, yaw, pitch, S=10, W=640, H=600, cx=None, cy=190, bg=(214, 208, 204)):
    cy_, sy_, cp, sp = math.cos(yaw), math.sin(yaw), math.cos(pitch), math.sin(pitch)
    V = np.array([[cy_, 0, -sy_], [0, 1, 0], [sy_, 0, cy_]]); V = np.array([[1, 0, 0], [0, cp, -sp], [0, sp, cp]]) @ V
    cx = W / 2 if cx is None else cx
    zb = np.full((H, W), 1e9); cb = np.zeros((H, W, 3), np.uint8); cb[:] = bg[:3]
    L = np.array([-0.35, -0.85, -0.4]); L /= np.linalg.norm(L)
    for pts, uvs, tex in quads:
        Q = [V @ p for p in pts]
        n = np.cross(Q[1] - Q[0], Q[3] - Q[0])
        if np.linalg.norm(n) < 1e-9: n = np.cross(Q[2] - Q[1], Q[3] - Q[1])
        if np.linalg.norm(n) < 1e-12: continue
        nn = n / np.linalg.norm(n)
        shade = 0.6 + 0.4 * abs(nn @ L)
        sx = [cx + q[0] * S for q in Q]; sy = [cy + q[1] * S for q in Q]; sz = [q[2] for q in Q]
        for a, b_, c in ((0, 1, 2), (0, 2, 3)):
            x0, y0, x1, y1, x2, y2 = sx[a], sy[a], sx[b_], sy[b_], sx[c], sy[c]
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
            z = l0 * sz[a] + l1 * sz[b_] + l2 * sz[c]
            if uvs is not None:
                T = tex
                uu = l0 * uvs[a][0] + l1 * uvs[b_][0] + l2 * uvs[c][0]; vv = l0 * uvs[a][1] + l1 * uvs[b_][1] + l2 * uvs[c][1]
                ui = np.clip(np.floor(uu).astype(int), 0, T.shape[1] - 1); vi = np.clip(np.floor(vv).astype(int), 0, T.shape[0] - 1)
                px = T[vi, ui]; m &= px[..., 3] > 25
                rgb = (px[..., :3] * shade).astype(np.uint8)
            else:
                rgb = np.broadcast_to((np.array(tex[:3]) * shade).astype(np.uint8), xs.shape + (3,))
            sub = zb[mny:mxy + 1, mnx:mxx + 1]; upd = m & (z < sub)
            sub[upd] = z[upd]; cbs = cb[mny:mxy + 1, mnx:mxx + 1]; cbs[upd] = rgb[upd]
    return Image.fromarray(cb, "RGB")


def scene(kind, body, rows, tex, open_=0.0, walk_pos=0.0, walk_speed=0.0, age=0.0, crouch=False, armor=False, player=True):
    pose(rows, open_, walk_pos, walk_speed, age, crouch)
    q, (BM, Bt) = player_quads(walk_pos, walk_speed, crouch, armor) if player else ([], (np.eye(3), np.zeros(3)))
    back = next(c for c in body.children if c.name == "back")
    back.off = (0, 0, 2.0 + (1.0 if armor else 0.0))
    body.rot = (0.5, 0, 0) if crouch else (0, 0, 0)
    w = []
    # body 부위는 플레이어 body 자세를 그대로 (레이어가 loadPose 로 복사)
    collect_body(body, BM, Bt, tex, w)
    return q + w


def collect_body(body, BM, Bt, tex, out):
    for c in body.children: collect(c, BM, Bt, tex, out)


FONT = None
def label(im, text):
    global FONT
    if FONT is None:
        try: FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc", 22)
        except Exception: FONT = ImageFont.load_default()
    ImageDraw.Draw(im).text((14, 10), text, font=FONT, fill=(40, 30, 30))
    return im


VIEWS = {"측면": (-math.pi / 2, 0.08), "후면": (math.pi, 0.12), "후측면": (math.pi - 0.75, 0.22)}


def preview(path, models):
    rows_out = []
    for kind, (body, tex, rows) in models.items():
        tiles = []
        for lab, (yaw, pit) in VIEWS.items():
            tiles.append(label(render(scene(kind, body, rows, tex, 0.0), yaw, pit), f"{'악마' if kind == 'demon' else '드래곤'} · 접힘 · {lab}"))
        tiles.append(label(render(scene(kind, body, rows, tex, 1.0), math.pi, 0.12, S=7), f"{'악마' if kind == 'demon' else '드래곤'} · 펼침 · 후면"))
        rows_out.append(tiles)
    Wt, Ht = rows_out[0][0].size
    out = Image.new("RGB", (Wt * 4, Ht * len(rows_out)), (214, 208, 204))
    for r, tiles in enumerate(rows_out):
        for c, t in enumerate(tiles): out.paste(t, (c * Wt, r * Ht))
    out.save(path)


if __name__ == "__main__":
    models = {}; jmodels = {}
    for kind in ("demon", "dragon"):
        body, G = build(kind)
        img = texture(kind, body, G)
        os.makedirs(os.path.join(A, "textures/entity/wings"), exist_ok=True)
        img.save(os.path.join(A, "textures/entity/wings", f"{kind}.png"))
        jmodels[kind] = (body, img.width, img.height)
        models[kind] = (body, np.array(img), None)
    java(jmodels)
    for kind in models:
        body, tex, _ = models[kind]
        models[kind] = (body, tex, anim_table(body))
    outs = [a for a in sys.argv[1:] if a.endswith(".png")]
    if outs: preview(outs[0], models)
    print("ok", {k: (v[1].shape[1], v[1].shape[0]) for k, v in models.items()})
