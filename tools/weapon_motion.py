# 신수 무기 전용 모션 설계·미리보기: 마인크래프트 3인칭 손에 든 아이템 계산을 그대로 흉내 낸다.
#   몸: LivingEntityRenderer (scale -1,-1,1 · translate 0,-1.501,0 · Y 180) → ModelPart.translateAndRotate (위치/16, rotationZYX)
#   손: ItemInHandLayer (translateToHand → X -90° → Y 180° → (±1/16, 0.125, -0.625)) → 아이템 display 변환 (rotationXYZ) → -0.5
# 모션 값은 gear/client/WeaponMotion.java 와 같은 식이어야 한다 (여기서 고치면 거기도 고칠 것).
# 쓰는 법: python3 tools/weapon_motion.py out.png
import os, sys, math, json
import numpy as np
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beast_weapon3d as W

def T(x, y, z):
    m = np.eye(4); m[:3, 3] = (x, y, z); return m

def Rx(a):
    c, s = math.cos(a), math.sin(a); m = np.eye(4); m[1, 1], m[1, 2], m[2, 1], m[2, 2] = c, -s, s, c; return m

def Ry(a):
    c, s = math.cos(a), math.sin(a); m = np.eye(4); m[0, 0], m[0, 2], m[2, 0], m[2, 2] = c, s, -s, c; return m

def Rz(a):
    c, s = math.cos(a), math.sin(a); m = np.eye(4); m[0, 0], m[0, 1], m[1, 0], m[1, 1] = c, -s, s, c; return m

def Sc(x, y, z):
    m = np.eye(4); m[0, 0], m[1, 1], m[2, 2] = x, y, z; return m

def part(px, py, pz, xr, yr, zr):
    return T(px / 16, py / 16, pz / 16) @ Rz(zr) @ Ry(yr) @ Rx(xr)

ENTITY = Ry(math.pi) @ Sc(-1, -1, 1) @ T(0, -1.501, 0)

# ---------------------------------------------------------------- 자세 (라디안). 값은 WeaponMotion.java 와 같게.
def ease(t): return t * t * (3 - 2 * t)

def lerp(a, b, t): return a + (b - a) * t

def q_from_m(m):
    r = m[:3, :3]; tr = r[0, 0] + r[1, 1] + r[2, 2]
    if tr > 0:
        S_ = math.sqrt(tr + 1.0) * 2; w = 0.25 * S_; x = (r[2, 1] - r[1, 2]) / S_; y = (r[0, 2] - r[2, 0]) / S_; z = (r[1, 0] - r[0, 1]) / S_
    elif r[0, 0] > r[1, 1] and r[0, 0] > r[2, 2]:
        S_ = math.sqrt(1.0 + r[0, 0] - r[1, 1] - r[2, 2]) * 2; w = (r[2, 1] - r[1, 2]) / S_; x = 0.25 * S_; y = (r[0, 1] + r[1, 0]) / S_; z = (r[0, 2] + r[2, 0]) / S_
    elif r[1, 1] > r[2, 2]:
        S_ = math.sqrt(1.0 + r[1, 1] - r[0, 0] - r[2, 2]) * 2; w = (r[0, 2] - r[2, 0]) / S_; x = (r[0, 1] + r[1, 0]) / S_; y = 0.25 * S_; z = (r[1, 2] + r[2, 1]) / S_
    else:
        S_ = math.sqrt(1.0 + r[2, 2] - r[0, 0] - r[1, 1]) * 2; w = (r[1, 0] - r[0, 1]) / S_; x = (r[0, 2] + r[2, 0]) / S_; y = (r[1, 2] + r[2, 1]) / S_; z = 0.25 * S_
    return np.array([x, y, z, w])

def m_from_q(q):
    x, y, z, w = q
    m = np.eye(4)
    m[:3, :3] = [[1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
                 [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
                 [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]]
    return m

def slerp(a, b, t):
    d = float(np.dot(a, b))
    if d < 0: b = -b; d = -d
    if d > 0.9995: q = a + (b - a) * t; return q / np.linalg.norm(q)
    th = math.acos(d); return (math.sin((1 - t) * th) * a + math.sin(t * th) * b) / math.sin(th)

def keyframes(keys, t):
    """keys: [(시각, {이름: 값})], 사이는 부드럽게."""
    for (t0, k0), (t1, k1) in zip(keys, keys[1:]):
        if t0 <= t <= t1:
            u = ease((t - t0) / (t1 - t0)) if t1 > t0 else 1
            out = {n: lerp(k0[n], k1[n], u) for n in k0 if n != "wq"}
            out["wq"] = slerp(np.array(k0["wq"]), np.array(k1["wq"]), u)
            return out
    return dict(keys[-1][1])

# ax·ay·az 오른팔, by 몸통 돌림, lx·lz 왼팔, wx·wy·wz 손목 (손에 든 아이템을 손잡이 기준으로 돌림)
IDLE = {"ax": -0.22, "ay": 0.0, "az": 0.05, "by": 0.0, "lx": 0.0, "lz": -0.1, "wq": (0.0, 0.0, 0.0, 1.0)}
# 팔·몸 장면 + 지팡이 끝이 향할 방향 (세계 좌표: 플레이어는 +z 를 봄, 오른쪽 = -x, 위 = +y). 손목 회전은 solve_wrist() 가 구한다.
STAFF_KEYS = [
    (0.00, IDLE, None),
    (0.25, {"ax": -0.55, "ay": 0.0, "az": 1.05, "by": 0.5, "lx": -0.2, "lz": -0.45}, (-0.8, 0.15, -0.55)),    # 옆으로 뻗어 눕혀 뒤로 젖힘
    (0.45, {"ax": -1.5, "ay": 0.25, "az": 0.25, "by": 0.15, "lx": -0.1, "lz": -0.3}, (-0.45, 0.05, 0.9)),     # 앞으로 휩쓸며
    (0.65, {"ax": -1.35, "ay": -0.75, "az": -0.1, "by": -0.55, "lx": 0.35, "lz": -0.2}, (0.75, 0.0, 0.65)),   # 왼쪽까지 가로질러
    (0.82, {"ax": -0.7, "ay": -0.35, "az": 0.0, "by": -0.25, "lx": 0.15, "lz": -0.1}, (0.35, 0.85, 0.4)),     # 세우며 돌아옴
    (1.00, IDLE, None),
]

# 현무 전투망치: 몬헌 해머식 내려찍기 — 두 손으로 머리 뒤로 크게 들어 올림 → 앞으로 크게 휘둘러 바닥까지 내려찍음 → 낮게 버팀 → 돌아옴
HAMMER_KEYS = [
    (0.00, IDLE, None),
    (0.30, {"ax": -2.9, "ay": 0.15, "az": 0.25, "by": 0.35, "lx": -2.6, "lz": 0.55}, (-0.15, 0.45, -0.88)),    # 머리 뒤로 들어 올림 (머리가 등 뒤)
    (0.48, {"ax": -2.6, "ay": 0.0, "az": 0.1, "by": 0.15, "lx": -2.4, "lz": 0.5}, (0.0, 1.0, 0.1)),          # 머리 위로 치켜듦
    (0.60, {"ax": -1.5, "ay": -0.2, "az": 0.0, "by": -0.15, "lx": -1.4, "lz": 0.55}, (0.05, 0.15, 1.0)),     # 앞으로 내려침
    (0.72, {"ax": -0.85, "ay": -0.3, "az": 0.0, "by": -0.25, "lx": -0.85, "lz": 0.6}, (0.1, -0.75, 0.66)),   # 바닥에 찍음
    (0.88, {"ax": -0.8, "ay": -0.25, "az": 0.0, "by": -0.2, "lx": -0.75, "lz": 0.5}, (0.1, -0.7, 0.7)),      # 버팀
    (1.00, IDLE, None),
]

# 백호 클로: 짧고 빠른 주먹 (살짝 당김 → 몸을 틀며 곧게 내지름 → 거둠). 발톱은 팔 끝 방향이라 손목은 돌리지 않는다.
PUNCH_KEYS = [
    (0.00, IDLE, None),
    (0.25, {"ax": -0.95, "ay": 0.1, "az": 0.15, "by": 0.25, "lx": -0.9, "lz": 0.25}, None),      # 살짝 당김 (반대 손은 막기)
    (0.50, {"ax": -1.62, "ay": 0.12, "az": 0.0, "by": -0.4, "lx": -1.05, "lz": 0.3}, None),     # 곧게 내지름
    (0.75, {"ax": -1.15, "ay": 0.05, "az": 0.05, "by": -0.15, "lx": -0.9, "lz": 0.25}, None),   # 거둠
    (1.00, IDLE, None),
]

def hand_frame(k):
    by = k["by"]
    arm = ENTITY @ part(-5 * math.cos(by), 2, 5 * math.sin(by), k["ax"], k["ay"] + by, k["az"])
    return arm @ Rx(-math.pi / 2) @ Ry(math.pi) @ T(1 / 16, 0.125, -0.625)

def solve_wrist(keys, display, item_axis):
    """장면마다 지팡이 끝 방향이 맞는 손목 회전 (앞 장면과 가장 가까운 해)."""
    d = display["thirdperson_righthand"]
    R = Rx(math.radians(d["rotation"][0])) @ Ry(math.radians(d["rotation"][1])) @ Rz(math.radians(d["rotation"][2]))
    out = []; prev = np.array([0.0, 0.0, 0.0, 1.0])
    for t, k, want in keys:
        k = dict(k)
        if want is None:
            k["wq"] = (0.0, 0.0, 0.0, 1.0); out.append((t, k)); prev = np.array(k["wq"]); continue
        w = np.array(want, float); w /= np.linalg.norm(w)
        H = hand_frame(k)
        cands = []
        for wx in np.arange(-math.pi, math.pi, 0.06):
            for wy in np.arange(-math.pi, math.pi, 0.06):
                for wz in (-1.2, -0.6, 0.0, 0.6, 1.2):
                    Wm = Rx(wx) @ Ry(wy) @ Rz(wz)
                    dd = (H @ Wm @ R @ item_axis)[:3]
                    err = np.linalg.norm(dd - w)
                    if err < 0.12:
                        q = q_from_m(Wm)
                        cands.append((err + 0.25 * (1 - abs(float(np.dot(q, prev)))), q))
        q = min(cands, key=lambda c: c[0])[1]
        if np.dot(q, prev) < 0: q = -q
        k["wq"] = tuple(float(v) for v in q); prev = q
        out.append((t, k))
    return out

_A = math.radians(45)
STAFF_AXIS = np.array([math.sin(_A), math.cos(_A), 0, 0])
STAFF_SWING = None

def pose_staff(t):
    global STAFF_SWING
    if STAFF_SWING is None: STAFF_SWING = solve_wrist(STAFF_KEYS, STAFF_DISPLAY, STAFF_AXIS)
    return keyframes(STAFF_SWING, t) if t is not None else dict(IDLE, wq=np.array([0.0, 0.0, 0.0, 1.0]))

# ---------------------------------------------------------------- 그리기
SKIN = {"head": ((0, 0, 0), (-4, -8, -4, 8, 8, 8), (196, 160, 120)), "body": ((0, 0, 0), (-4, 0, -2, 8, 12, 4), (60, 120, 180)),
        "right_arm": ((-5, 2, 0), (-3, -2, -2, 4, 12, 4), (200, 150, 110)), "left_arm": ((5, 2, 0), (-1, -2, -2, 4, 12, 4), (200, 150, 110)),
        "right_leg": ((-1.9, 12, 0), (-2, 0, -2, 4, 12, 4), (60, 60, 140)), "left_leg": ((1.9, 12, 0), (-2, 0, -2, 4, 12, 4), (60, 60, 140))}

def box_faces(M, x, y, z, w, h, d):
    P = [np.array([x + i * w, y + j * h, z + k * d, 1.0]) for i in (0, 1) for j in (0, 1) for k in (0, 1)]
    P = [(M @ p)[:3] for p in P]
    faces = [(0, 1, 3, 2), (4, 6, 7, 5), (0, 4, 5, 1), (2, 3, 7, 6), (0, 2, 6, 4), (1, 5, 7, 3)]
    return [[P[i] for i in f] for f in faces]

def scene(pose, display, item_boxes, item_total, view_yaw):
    polys = []
    by = pose["by"]
    parts = {"head": (0, 0, 0, 0, 0, 0), "body": (0, 0, 0, 0, by, 0),
             "right_arm": (-5 * math.cos(by), 2, 5 * math.sin(by), pose["ax"], pose["ay"] + by, pose["az"]),
             "left_arm": (5 * math.cos(by), 2, -5 * math.sin(by), pose["lx"], by, pose["lz"]),
             "right_leg": (-1.9, 12, 0, 0, 0, 0), "left_leg": (1.9, 12, 0, 0, 0, 0)}
    mats = {}
    for name, (o, b, col) in SKIN.items():
        p = parts[name]
        M = ENTITY @ part(*p)
        mats[name] = M
        # 상자 좌표는 픽셀 → /16
        for f in box_faces(M @ Sc(1 / 16, 1 / 16, 1 / 16), *b):
            polys.append((f, col))
    # 손에 든 아이템
    H = mats["right_arm"] @ Rx(-math.pi / 2) @ Ry(math.pi) @ T(1 / 16, 0.125, -0.625) @ m_from_q(np.array(pose["wq"]))
    tr = display["thirdperson_righthand"]
    rx, ry, rz = [math.radians(v) for v in tr["rotation"]]
    s = tr["scale"]
    H = H @ T(*(v / 16 for v in tr["translation"])) @ Rx(rx) @ Ry(ry) @ Rz(rz) @ Sc(*s) @ T(-0.5, -0.5, -0.5)
    for e in W.elements(item_boxes, item_total):
        f, t_ = e["from"], e["to"]
        rot = e.get("rotation")
        E = np.eye(4)
        if rot:
            o = [v / 16 for v in rot["origin"]]
            E = T(*o) @ Rz(math.radians(rot["angle"])) @ T(*(-v for v in o))
        col = W.COL[[k for k in W.KEYS if W.uv(k) == e["faces"]["north"]["uv"]][0]][:3]
        M = H @ E @ Sc(1 / 16, 1 / 16, 1 / 16)
        for fc in box_faces(M, f[0], f[1], f[2], t_[0] - f[0], t_[1] - f[1], t_[2] - f[2]):
            polys.append((fc, col))
    # 투영: 정면(남쪽에서 북쪽을 봄) 기준 view_yaw 만큼 돌려 봄
    S = 150; Wd, Ht = 520, 600
    zb = np.full((Ht, Wd), 1e9); cb = np.zeros((Ht, Wd, 3), np.uint8); cb[:] = (214, 210, 204)
    cy, sy = math.cos(view_yaw), math.sin(view_yaw)
    L = np.array([0.4, 0.8, 0.5]); L /= np.linalg.norm(L)
    for quad, col in polys:
        pts = []
        for p in quad:
            x, y, z = p
            x, z = x * cy + z * sy, -x * sy + z * cy
            pts.append((Wd / 2 + x * S, Ht * 0.86 - y * S, -z))
        n = np.cross(np.array(quad[1]) - np.array(quad[0]), np.array(quad[2]) - np.array(quad[0]))
        nn = np.linalg.norm(n)
        k = 0.65 + 0.35 * abs(float(np.dot(n / nn, L))) if nn > 1e-9 else 0.8
        c = tuple(int(v * k) for v in col)
        for tri in ((0, 1, 2), (0, 2, 3)):
            (x0, y0, z0), (x1, y1, z1), (x2, y2, z2) = pts[tri[0]], pts[tri[1]], pts[tri[2]]
            den = (y1 - y2) * (x0 - x2) + (x2 - x1) * (y0 - y2)
            if abs(den) < 1e-9: continue
            mnx, mxx = max(0, int(min(x0, x1, x2))), min(Wd - 1, int(max(x0, x1, x2)) + 1)
            mny, mxy = max(0, int(min(y0, y1, y2))), min(Ht - 1, int(max(y0, y1, y2)) + 1)
            if mxx < mnx or mxy < mny: continue
            xs, ys = np.meshgrid(np.arange(mnx, mxx + 1) + 0.5, np.arange(mny, mxy + 1) + 0.5)
            a = ((y1 - y2) * (xs - x2) + (x2 - x1) * (ys - y2)) / den
            b = ((y2 - y0) * (xs - x2) + (x0 - x2) * (ys - y2)) / den
            cc = 1 - a - b
            m = (a >= 0) & (b >= 0) & (cc >= 0)
            z = a * z0 + b * z1 + cc * z2
            sub = zb[mny:mxy + 1, mnx:mxx + 1]; up = m & (z < sub)
            sub[up] = z[up]; cb[mny:mxy + 1, mnx:mxx + 1][up] = c
    return Image.fromarray(cb, "RGB")

HAMMER_DISPLAY = {"thirdperson_righthand": {"rotation": [0, -90, 55], "translation": [0, 4.0, 0.5], "scale": [0.85, 0.85, 0.85]}}
HAMMER_SWING = None

def pose_hammer(t):
    global HAMMER_SWING
    if HAMMER_SWING is None: HAMMER_SWING = solve_wrist(HAMMER_KEYS, HAMMER_DISPLAY, STAFF_AXIS)
    return keyframes(HAMMER_SWING, t) if t is not None else dict(IDLE, wq=np.array([0.0, 0.0, 0.0, 1.0]))

# 지팡이: 늘어뜨린 손에 곧게 세워 쥠 (판 면이 앞을 봄). 손잡이(무기 좌표 y 1.6)가 손에 오게 맞춘 값.
STAFF_DISPLAY = {"thirdperson_righthand": {"rotation": [-110, -180, -140], "translation": [0.47, 1.84, 5.06], "scale": [0.85, 0.85, 0.85]}}

def sheet(path, display, boxes, total, posefn, times, yaws=(0.0, 0.9)):
    rows = []
    for yaw in yaws:
        row = [scene(posefn(t), display, boxes, total, yaw) for t in times]
        im = Image.new("RGB", (sum(r.width for r in row), row[0].height))
        x = 0
        for r in row: im.paste(r, (x, 0)); x += r.width
        rows.append(im)
    out = Image.new("RGB", (rows[0].width, sum(r.height for r in rows)))
    y = 0
    for r in rows: out.paste(r, (0, y)); y += r.height
    d = ImageDraw.Draw(out)
    for i, t in enumerate(times): d.text((i * 520 + 10, 10), "idle" if t is None else f"t={t:.2f}", fill=(0, 0, 0))
    out.save(path)

def pose_punch(t):
    return keyframes(solve_wrist(PUNCH_KEYS, HAMMER_DISPLAY, STAFF_AXIS), t) if t is not None else dict(IDLE, wq=np.array([0.0, 0.0, 0.0, 1.0]))

if __name__ == "__main__" and "--punch" in sys.argv:
    cd = W.CLAW_HAND
    sheet(sys.argv[1], cd, W.tiger_claws(), 0.0, pose_punch, [None, 0.25, 0.5, 0.75], yaws=(0.0, 1.4, 0.6))
elif __name__ == "__main__" and "--hammer" in sys.argv:
    sheet(sys.argv[1], HAMMER_DISPLAY, W.tortoise_hammer(), -45.0, pose_hammer, [None, 0.15, 0.30, 0.48, 0.60, 0.72, 0.88], yaws=(1.4, 0.5))
elif __name__ == "__main__" and "--java" not in sys.argv:
    disp = json.load(open(os.path.join(ROOT, "src/main/resources/assets/animalfolklore/models/item/qilin_staff_3d.json")))["display"]
    if "--display" in sys.argv: disp = STAFF_DISPLAY
    sheet(sys.argv[1], disp, W.qilin_staff(), -45.0, pose_staff, [None, 0.15, 0.25, 0.35, 0.45, 0.55, 0.65, 0.82], yaws=(0.0, 0.9, -1.4))

# ---------------------------------------------------------------- Java 표 내보내기 (WeaponMotionTables.java)
def emit_java(path):
    keys = solve_wrist(STAFF_KEYS, STAFF_DISPLAY, STAFF_AXIS)
    def arr(name, vals): return f"    static final float[] {name} = {{{', '.join(f'{v:.4f}F' for v in vals)}}};"
    L = ["package com.example.animalfolklore.gear.client;", "",
         "/** tools/weapon_motion.py 가 만든 무기 모션 장면 표 (손으로 고치지 말 것). 시각 t 는 휘두르기 진행(0~1). */",
         "final class WeaponMotionTables {", "    private WeaponMotionTables() {}", "",
         "    // 기린 지팡이: 옆으로 뻗어 눕혀 젖힘 → 몸 앞을 가로질러 왼쪽까지 휩쓸기 → 세우며 돌아옴 (사용자 영상 2026-12-11)"]
    def table(pre, keys):
        L.append(arr(pre + "_T", [t for t, _ in keys]))
        for n in ("ax", "ay", "az", "by", "lx", "lz"):
            L.append(arr(pre + "_" + n.upper(), [k[n] for _, k in keys]))
        for i, n in enumerate("XYZW"):
            L.append(arr(pre + "_W" + n, [k["wq"][i] for _, k in keys]))
    table("STAFF", keys)
    L.append("    // 현무 전투망치: 몬헌 해머식 — 두 손으로 머리 뒤로 들어 올림 → 앞으로 크게 내려찍음 → 버팀")
    table("HAMMER", solve_wrist(HAMMER_KEYS, HAMMER_DISPLAY, STAFF_AXIS))
    L.append("    // 백호 클로: 짧고 빠른 주먹 — 살짝 당김 → 몸을 틀며 곧게 내지름 → 거둠")
    table("PUNCH", solve_wrist(PUNCH_KEYS, HAMMER_DISPLAY, STAFF_AXIS))
    L.append("}")
    open(path, "w", encoding="utf-8").write("\n".join(L) + "\n")

if __name__ == "__main__" and "--java" in sys.argv:
    emit_java(os.path.join(ROOT, "src/main/java/com/example/animalfolklore/gear/client/WeaponMotionTables.java"))
