"""기린의 신전 템플릿 생성기 — 엔드에 떠 있는 섬 하나를 통째로 쓴다 (사용자 그림 2026-12-11).

python3 tools/qilin_temple_gen.py [출력 nbt 경로]   (기본: data/animalfolklore/structure/qilin_temple.nbt)
python3 tools/qilin_temple_gen.py --preview out.png  (비스듬히 내려다본 그림)

좌표: x(동+), y(위+), z(남+). 가운데 (C, ., C). 마당 바닥 블록 y=TOP, 사람이 서는 칸 y=TOP+1.
  - 엔드 돌 섬: 둥근 네모(초타원) 반지름 약 60, 아래로 고드름처럼 늘어진다. 섬 전체가 구조물이라 부서지지 않는다 (StructureProtection).
  - 마당: 상아색 바닥에 금빛 구름 무늬 넷, 옥색 테, 네 제단에서 가운데로 이어지는 빛깔 줄
  - 가운데: 두 단으로 오르는 둥근 단 (금·옥 고리) — 기린이 내려오는 자리
  - 동·서·남·북 반지름 ALTAR_R 에 제단 (animalfolklore:qilin_altar, facing=그 방향, y=TOP+2) + 그 뒤에 사방신 조각과 떠 있는 보석
  - 둘레: 북·동·서는 금 머리 큰 기둥과 안쪽 작은 기둥의 두 겹 회랑, 남쪽은 난간과 등 기둥, 남쪽 가운데 문과 아래로 내려가는 큰 계단
"""
import math
import os
import random
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import nbt
from nbt import Int, List, TAG_INT, TAG_COMPOUND

DATA_VERSION = 4671
W = L = 141
C = 70
TOP = 34              # 마당 바닥 (QilinTempleStructure.TEMPLATE_TOP 과 같아야 한다)
H = TOP + 28
ALTAR_R = 42          # QilinAltarBlock.CENTER_DISTANCE 와 같아야 한다
WALL_R = 54           # 둘레 난간·기둥 (초타원 반지름)
ISLAND_R = 60
DIRS = {"east": (1, 0), "west": (-1, 0), "south": (0, 1), "north": (0, -1)}
# 방향마다: (빛줄 블록, 빛줄 등, 보석 유리, 단 테두리)
THEME = {
    "north": ("cyan_concrete", "sea_lantern", "green_stained_glass", "waxed_oxidized_cut_copper"),       # 현무
    "east": ("light_blue_concrete", "sea_lantern", "light_blue_stained_glass", "waxed_oxidized_cut_copper"),  # 청룡
    "west": ("white_concrete", "sea_lantern", "white_stained_glass", "waxed_oxidized_cut_copper"),          # 백호
    "south": ("red_concrete", "shroomlight", "red_stained_glass", "waxed_oxidized_cut_copper"),             # 주작
}
FLOOR, FLOOR2 = "smooth_sandstone", "cut_sandstone"     # 상아색 바닥 (사암 그 자체는 자연 지형이라 쓰지 않는다)
GOLD, JADE, IVORY = "gold_block", "waxed_oxidized_cut_copper", "smooth_quartz"


def S(name, **props):
    return ("minecraft:" + name if ":" not in name else name,
            tuple(sorted((k, str(v).lower()) for k, v in props.items())))


AIR = S("air")
stairs = lambda m, f, half="bottom", shape="straight": S(m + "_stairs", facing=f, half=half, shape=shape, waterlogged="false")
slab = lambda m, t="bottom": S(m + "_slab", type=t, waterlogged="false")
FACE_OF = {(1, 0): "east", (-1, 0): "west", (0, 1): "south", (0, -1): "north"}


def se(dx, dz):
    """둥근 네모 (초타원 n=4) 반지름."""
    return (abs(dx) ** 4 + abs(dz) ** 4) ** 0.25


class Temple:
    def __init__(self):
        self.rnd = random.Random(1225)
        self.blocks = {}

    def put(self, x, y, z, st):
        if 0 <= x < W and 0 <= y < H and 0 <= z < L:
            self.blocks[(x, y, z)] = st if isinstance(st, tuple) else S(st)

    def get(self, x, y, z):
        return self.blocks.get((x, y, z))

    def fill(self, x0, y0, z0, x1, y1, z1, st):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for y in range(min(y0, y1), max(y0, y1) + 1):
                for z in range(min(z0, z1), max(z0, z1) + 1):
                    self.put(x, y, z, st)

    # -------------------------------------------------------------- 섬 (엔드 돌, 아래로 고드름)
    def island(self):
        noise = [2.0 * math.sin(a * 3 + 1.3) + 1.2 * math.sin(a * 7 + 0.4) + 0.8 * math.sin(a * 13) for a in [i * math.pi / 180 for i in range(360)]]
        for x in range(W):
            for z in range(L):
                dx, dz = x - C, z - C
                a = int(math.degrees(math.atan2(dz, dx))) % 360
                rad = ISLAND_R + noise[a]
                r = se(dx, dz)
                if r > rad:
                    continue
                rr = r / rad
                depth = 6 + 22 * (1 - rr ** 2.2) + self.rnd.random() * 2
                # 가장자리 고드름: 드문드문 길게
                if rr > 0.55 and self.rnd.random() < 0.10:
                    depth += 4 + self.rnd.random() * 9 * rr
                depth = min(int(depth), TOP)
                for y in range(TOP - depth, TOP + 1):
                    self.put(x, y, z, "end_stone")
                for y in range(TOP + 1, H):
                    if r <= WALL_R + 1:
                        self.put(x, y, z, AIR)
        # 고드름 끝을 뾰족하게: 큰 고드름 몇 개 더
        for k in range(46):
            a = self.rnd.random() * math.tau
            rr = 0.62 + self.rnd.random() * 0.33
            cx, cz = C + int(math.cos(a) * ISLAND_R * rr), C + int(math.sin(a) * ISLAND_R * rr)
            ln = 8 + self.rnd.randint(0, 12)
            ys = [y for y in range(TOP, -1, -1) if self.get(cx, y, cz) == S("end_stone")]
            if not ys:
                continue
            y0 = min(ys)
            for i in range(ln):
                w = max(0, int((ln - i) / ln * 2.2))
                for ox in range(-w, w + 1):
                    for oz in range(-w, w + 1):
                        if ox * ox + oz * oz <= w * w + 1:
                            self.put(cx + ox, y0 - i, cz + oz, "end_stone")

    # -------------------------------------------------------------- 마당 바닥
    def plaza(self):
        for x in range(C - WALL_R, C + WALL_R + 1):
            for z in range(C - WALL_R, C + WALL_R + 1):
                dx, dz = x - C, z - C
                r = se(dx, dz)
                if r > WALL_R + 0.5:
                    continue
                st = FLOOR
                if WALL_R - 4.5 < r <= WALL_R - 3.5:
                    st = GOLD
                elif WALL_R - 3.5 < r <= WALL_R - 2.5:
                    st = JADE
                self.put(x, TOP, z, st)
        # 네 갈래 길: 폭 7, 가운데 빛줄 (방향 빛깔) + 양옆 금 줄
        for d, (ux, uz) in DIRS.items():
            line, lamp = THEME[d][0], THEME[d][1]
            for t in range(14, ALTAR_R - 3):
                for w in range(-3, 4):
                    x, z = C + ux * t + (w if uz else 0), C + uz * t + (w if ux else 0)
                    st = IVORY
                    if abs(w) == 3:
                        st = GOLD
                    elif w == 0:
                        st = lamp if t % 4 == 0 else line
                    self.put(x, TOP, z, st)
        # 사분면마다 옥색 네모 테 (모서리 꺾임) + 금 구름
        for sx in (-1, 1):
            for sz in (-1, 1):
                x0, x1 = 7, 44
                for i in range(x0, x1 + 1):
                    for j in (x0, x1):
                        for (a, b) in ((i, j), (j, i)):
                            if (a in (x0, x1) and b in (x0, x1)):
                                continue
                            self.put(C + sx * a, TOP, C + sz * b, JADE)
                    for j in (x0 + 2, x1 - 2):
                        if x0 + 2 <= i <= x1 - 2:
                            for (a, b) in ((i, j), (j, i)):
                                self.put(C + sx * a, TOP, C + sz * b, GOLD)
                # 모서리 꺾임 (뇌문 끝)
                for (a, b) in ((x0 + 1, x0 + 1), (x1 - 1, x1 - 1), (x0 + 1, x1 - 1), (x1 - 1, x0 + 1)):
                    self.put(C + sx * a, TOP, C + sz * b, JADE)
                self.cloud(C + sx * 26, C + sz * 26, sx, sz)
        # 바깥 테두리 안쪽 금 구름 띠 (사분면 밖, 둘레 쪽) — 남쪽 문 앞은 비운다
        for sx in (-1, 1):
            for sz in (-1, 1):
                self.cloud(C + sx * 26, C + sz * 48, sx, 1, small=True) if abs(26) < 40 else None

    def cloud(self, cx, cz, sx, sz, small=False):
        """금빛 구름 (여의 구름): 소용돌이 둘 + 꼬리."""
        k = 0.6 if small else 1.0
        for (ox, oz, rad, turns, flip) in ((-4, 0, 5.0, 1.6, 1), (5, 1, 4.2, 1.5, -1), (0, 4, 3.0, 1.2, 1)):
            for i in range(240):
                th = i / 240 * turns * math.tau
                rr = rad * k * (1 - i / 240 * 0.85)
                x = cx + int(round((ox * k + flip * rr * math.cos(th)) * sx))
                z = cz + int(round((oz * k + rr * math.sin(th)) * sz))
                if self.get(x, TOP, z) in (S(FLOOR), S(FLOOR2)):
                    self.put(x, TOP, z, GOLD)
        for i in range(int(14 * k)):          # 꼬리
            x = cx + int(round((-9 * k + i * 0.9) * sx)); z = cz + int(round((5 * k + math.sin(i * 0.6) * 1.2) * sz))
            if self.get(x, TOP, z) in (S(FLOOR), S(FLOOR2)):
                self.put(x, TOP, z, GOLD)

    # -------------------------------------------------------------- 가운데 둥근 단 (기린이 내려오는 자리)
    def dais(self):
        for x in range(C - 15, C + 16):
            for z in range(C - 15, C + 16):
                dx, dz = x - C, z - C
                r = math.hypot(dx, dz)
                if r > 14.5:
                    continue
                if r > 13.5:
                    self.put(x, TOP, z, GOLD)
                    continue
                if r > 12.5:
                    self.put(x, TOP, z, JADE)
                    continue
                # 첫째 단 (반지름 12.5 안) TOP+1, 둘째 단 (9.5 안) TOP+2
                self.put(x, TOP, z, IVORY)
                if r > 9.5:
                    if r > 11.5:
                        f = self.step_face(dx, dz)
                        self.put(x, TOP + 1, z, stairs("smooth_quartz", f))
                    else:
                        self.put(x, TOP + 1, z, GOLD if r > 10.5 else IVORY)
                    continue
                self.put(x, TOP + 1, z, IVORY)
                if r > 8.5:
                    self.put(x, TOP + 2, z, stairs("smooth_quartz", self.step_face(dx, dz)))
                    continue
                st = IVORY
                if 7.0 < r <= 8.5:
                    st = JADE
                elif 6.0 < r <= 7.0:
                    st = GOLD
                elif 2.5 < r <= 3.5:
                    st = GOLD
                elif r <= 1.5:
                    st = "glowstone"
                ang = (math.degrees(math.atan2(dz, dx)) + 360) % 360
                if 3.5 < r <= 6.0 and int(ang) % 45 < 6:
                    st = GOLD
                self.put(x, TOP + 2, z, st)

    @staticmethod
    def step_face(dx, dz):
        """계단은 가운데(높은 쪽)를 향한다."""
        if abs(dx) >= abs(dz):
            return "west" if dx > 0 else "east"
        return "north" if dz > 0 else "south"

    # -------------------------------------------------------------- 제단 단 · 조각 · 보석
    def altars(self):
        for d, (ux, uz) in DIRS.items():
            line, lamp, glass, edge = THEME[d]
            ax, az = C + ux * ALTAR_R, C + uz * ALTAR_R
            # 단: 9×9 한 칸 높이, 금 테 + 옥 안 테
            for x in range(ax - 4, ax + 5):
                for z in range(az - 4, az + 5):
                    m = max(abs(x - ax), abs(z - az))
                    self.put(x, TOP, z, IVORY)
                    self.put(x, TOP + 1, z, GOLD if m == 4 else JADE if m == 3 else IVORY)
            # 가운데 쪽 계단
            for w in range(-3, 4):
                x, z = ax - ux * 5 + (w if uz else 0), az - uz * 5 + (w if ux else 0)
                self.put(x, TOP + 1, z, stairs("smooth_quartz", FACE_OF[(ux, uz)]))
            # 제단 (facing = 방향)
            self.put(ax, TOP + 2, az, S("animalfolklore:qilin_altar", facing=d, filled="false"))
            # 네 귀 등
            for cx, cz in ((ax - 4, az - 4), (ax + 4, az - 4), (ax - 4, az + 4), (ax + 4, az + 4)):
                self.put(cx, TOP + 2, cz, GOLD)
                self.put(cx, TOP + 3, cz, S("lantern", hanging="false", waterlogged="false"))
            # 조각 받침 (제단 뒤 회랑 가운데, 반지름 +3 ~ +12, 두 단)
            bx, bz = ax + ux * 8, az + uz * 8
            for i in range(-7, 8):
                for j in range(-5, 6):
                    x, z = (bx + j, bz + i) if ux else (bx + i, bz + j)
                    for y in range(TOP + 1, TOP + 3):
                        self.put(x, y, z, IVORY)
                    self.put(x, TOP + 3, z, GOLD if abs(i) == 7 or abs(j) == 5 else edge)
                    for y in range(TOP + 4, H):
                        self.put(x, y, z, AIR)
            for i in range(-6, 7):   # 받침 앞 계단 한 단
                x, z = (bx - ux * 6, bz + i) if ux else (bx + i, bz - uz * 6)
                self.put(x, TOP + 1, z, stairs("smooth_quartz", FACE_OF[(ux, uz)]))
            self.k = 2
            # 남쪽 주작은 문으로 들어오는 사람을 맞도록 바깥을 본다, 나머지는 가운데를 본다
            f = (ux, uz) if d == "south" else (-ux, -uz)
            getattr(self, "statue_" + d)(bx, TOP + 4, bz, *f)
            self.k = 1
            # 떠 있는 보석 (조각 위)
            gx, gz = bx + ux * 2, bz + uz * 2
            gy = TOP + 22
            self.put(gx, gy, gz, glass); self.put(gx, gy + 1, gz, glass); self.put(gx, gy + 2, gz, S("end_rod", facing="up"))
            self.put(gx, gy - 1, gz, S("end_rod", facing="down"))

    # 조각: (x, y, z) 받침 위 가운데, (fx, fz) 가운데를 보는 방향
    k = 1

    def _rel(self, x, y, z, fx, fz, a, b, h, st):
        """a: 앞(가운데 쪽)+, b: 오른쪽+ (앞 기준), h: 위. self.k 배로 키워 놓는다."""
        rx, rz = -fz, fx      # 앞을 볼 때 오른쪽
        k = self.k
        for da in range(k):
            for db in range(k):
                for dh in range(k):
                    A, B_, Hh = a * k + da, b * k + db, h * k + dh
                    self.put(x + fx * A + rx * B_, y + Hh, z + fz * A + rz * B_, st)

    def statue_west(self, x, y, z, fx, fz):
        """백호: 웅크린 흰 호랑이 (검은 줄), 가운데를 노려봄."""
        W_, K = "white_concrete", "black_concrete"
        for a in range(-3, 3):
            for b in range(-1, 2):
                for h in range(0, 3):
                    st = K if (a in (-2, 0) and h >= 1) else W_
                    self._rel(x, y, z, fx, fz, a, b, h, st)
        for b in (-1, 1):   # 앞다리·뒷다리
            self._rel(x, y, z, fx, fz, 3, b, 0, W_); self._rel(x, y, z, fx, fz, -3, b, 0, W_)
        for a in range(3, 6):   # 머리
            for b in range(-1, 2):
                for h in range(1, 4):
                    self._rel(x, y, z, fx, fz, a, b, h, W_)
        self._rel(x, y, z, fx, fz, 5, -1, 3, "yellow_concrete"); self._rel(x, y, z, fx, fz, 5, 1, 3, "yellow_concrete")   # 눈
        self._rel(x, y, z, fx, fz, 5, 0, 2, "pink_concrete")
        self._rel(x, y, z, fx, fz, 4, 0, 3, K); self._rel(x, y, z, fx, fz, 3, 0, 3, K)
        self._rel(x, y, z, fx, fz, 4, -1, 4, W_); self._rel(x, y, z, fx, fz, 4, 1, 4, W_)   # 귀
        for i, h in enumerate((2, 3, 4, 5)):   # 꼬리 (위로 휨)
            self._rel(x, y, z, fx, fz, -4 - (i // 2), 0, h, K if i % 2 else W_)

    def statue_east(self, x, y, z, fx, fz):
        """청룡: 흰 구름 위에 똬리 튼 푸른 용, 고개를 들어 가운데를 봄."""
        for i in range(-3, 4):
            for j in range(-2, 3):
                self._rel(x, y, z, fx, fz, i, j, 0, "white_concrete" if (i + j) % 3 else "quartz_bricks")
        for k in range(28):   # 똬리 (위로 감아 오름)
            th = k / 28 * math.tau * 1.4
            a, b = int(round(2.4 * math.cos(th))), int(round(2.4 * math.sin(th)))
            h = 1 + k // 9
            self._rel(x, y, z, fx, fz, a, b, h, "blue_concrete" if k % 3 else "light_blue_concrete")
            self._rel(x, y, z, fx, fz, a, b, h + (1 if k % 4 == 0 else 0), "cyan_concrete" if k % 4 == 0 else "blue_concrete")
        for h in range(4, 7):   # 목
            self._rel(x, y, z, fx, fz, 1, 0, h, "blue_concrete")
        for a in range(1, 4):   # 머리 + 주둥이
            for b in (-1, 0, 1):
                self._rel(x, y, z, fx, fz, a, b, 7, "blue_concrete" if a < 3 else "light_blue_concrete")
        self._rel(x, y, z, fx, fz, 2, -1, 8, "yellow_concrete"); self._rel(x, y, z, fx, fz, 2, 1, 8, "yellow_concrete")
        self._rel(x, y, z, fx, fz, 0, -1, 8, "white_concrete"); self._rel(x, y, z, fx, fz, -1, -1, 9, "white_concrete")   # 뿔
        self._rel(x, y, z, fx, fz, 0, 1, 8, "white_concrete"); self._rel(x, y, z, fx, fz, -1, 1, 9, "white_concrete")
        self._rel(x, y, z, fx, fz, 0, 0, 8, "cyan_concrete")   # 갈기

    def statue_north(self, x, y, z, fx, fz):
        """현무: 금 테 두른 검은 등딱지 거북 + 몸을 감고 고개를 든 푸른 뱀."""
        for a in range(-3, 4):
            for b in range(-3, 4):
                r = math.hypot(a, b)
                if r > 3.6:
                    continue
                top = 3 if r < 1.6 else 2 if r < 2.8 else 1
                for h in range(0, top + 1):
                    edge = (h == top)
                    st = "gilded_blackstone" if (edge and (a + b) % 3 == 0) else "polished_blackstone" if edge else "blackstone"
                    self._rel(x, y, z, fx, fz, a, b, h, st)
        for a in range(4, 6):   # 머리
            self._rel(x, y, z, fx, fz, a, 0, 1, "blackstone")
        self._rel(x, y, z, fx, fz, 5, 0, 2, "polished_blackstone")
        for (a, b) in ((2, 3), (2, -3), (-2, 3), (-2, -3)):   # 다리
            self._rel(x, y, z, fx, fz, a, b, 0, "blackstone")
        # 뱀: 등딱지 둘레를 감고 뒤에서 솟아 앞으로 고개
        for k in range(22):
            th = k / 22 * math.tau
            self._rel(x, y, z, fx, fz, int(round(3.9 * math.cos(th))), int(round(3.9 * math.sin(th))), 1, "green_concrete" if k % 3 else "lime_concrete")
        for h in range(2, 8):
            self._rel(x, y, z, fx, fz, -3 + (h // 3), 0, h, "green_concrete")
        for a in range(0, 3):
            self._rel(x, y, z, fx, fz, a, 0, 8, "green_concrete")
        self._rel(x, y, z, fx, fz, 2, -1, 8, "lime_concrete"); self._rel(x, y, z, fx, fz, 2, 1, 8, "lime_concrete")

    def statue_south(self, x, y, z, fx, fz):
        """주작: 날개를 활짝 편 붉은 새, 금 볏."""
        R, O, Y_ = "red_concrete", "orange_concrete", "yellow_concrete"
        for h in range(0, 5):   # 몸
            for a in (-1, 0, 1):
                self._rel(x, y, z, fx, fz, a, 0, h, R)
        for h in range(5, 7):   # 목·머리
            self._rel(x, y, z, fx, fz, 1, 0, h, R)
        self._rel(x, y, z, fx, fz, 2, 0, 6, "gold_block")   # 부리
        self._rel(x, y, z, fx, fz, 1, -1, 6, Y_); self._rel(x, y, z, fx, fz, 1, 1, 6, Y_)
        for h in (7, 8):
            self._rel(x, y, z, fx, fz, 0, 0, h, O)   # 볏
        self._rel(x, y, z, fx, fz, -1, 0, 9, Y_)
        for s in (-1, 1):   # 날개: 위로 활짝, 끝은 주황·노랑
            for i in range(1, 8):
                top = 2 + int(i * 0.9)
                for h in range(top - 2, top + 1):
                    st = R if i < 4 else O if i < 6 else Y_
                    self._rel(x, y, z, fx, fz, 0, s * i, h, st)
        for i in range(4):   # 꼬리 깃
            self._rel(x, y, z, fx, fz, -1 - i, 0, max(0, 2 - i // 2), R if i < 2 else O)
            self._rel(x, y, z, fx, fz, -1 - i, -1, 0, O); self._rel(x, y, z, fx, fz, -1 - i, 1, 0, O)

    # -------------------------------------------------------------- 둘레: 회랑·난간·문
    def perimeter(self):
        # 둘레 위의 점들 (초타원 따라 일정 간격)
        pts = []
        for i in range(4000):
            a = i / 4000 * math.tau
            c, s = math.cos(a), math.sin(a)
            k = (abs(c) ** 4 + abs(s) ** 4) ** -0.25
            pts.append((C + c * k * WALL_R, C + s * k * WALL_R))
        cells = []
        for (fx, fz) in pts:
            p = (int(round(fx)), int(round(fz)))
            if not cells or cells[-1] != p:
                cells.append(p)
        cells = list(dict.fromkeys(cells))
        # 난간 (모든 둘레): 2칸 + 판, 남문 자리 비움
        def gate(x, z):
            return z > C + WALL_R - 4 and abs(x - C) <= 10
        for i, (x, z) in enumerate(cells):
            if gate(x, z):
                continue
            self.put(x, TOP + 1, z, "quartz_bricks")
            self.put(x, TOP + 2, z, "chiseled_quartz_block" if i % 6 == 3 else "quartz_bricks")
            self.put(x, TOP + 3, z, slab("smooth_quartz"))
            if i % 6 == 0:
                self.put(x, TOP + 2, z, GOLD)
        # 큰 기둥 3×3: 둘레 따라 약 9칸마다. 남쪽 앞(남 사분면)은 낮은 등 기둥
        step = 9
        big = []
        acc = 0.0
        prev = cells[0]
        for (x, z) in cells:
            acc += math.hypot(x - prev[0], z - prev[1]); prev = (x, z)
            if acc >= step:
                acc = 0.0
                big.append((x, z))
        for (x, z) in big:
            if gate(x, z) or abs(x - C) <= 13 and z > C:
                continue
            front = z - C > 20      # 남쪽 앞: 회랑 없이 등 기둥
            if front:
                for y in range(TOP + 1, TOP + 5):
                    self.put(x, y, z, "quartz_pillar" if y < TOP + 4 else GOLD)
                self.put(x, TOP + 5, z, S("lantern", hanging="false", waterlogged="false"))
                continue
            self.pillar(x, z, 11)
        # 안쪽 작은 기둥 + 대들보 (북·동·서 회랑)
        inner = []
        for i in range(0, len(pts), 40):
            fx, fz = pts[i]
            dx, dz = fx - C, fz - C
            k = (WALL_R - 5) / WALL_R
            x, z = int(round(C + dx * k)), int(round(C + dz * k))
            if z - C > 20:
                continue
            if (x, z) not in inner:
                inner.append((x, z))
        for (x, z) in inner:
            if abs(x - C) <= 8 or abs(z - C) <= 8:
                continue    # 축(제단·조각 뒤)은 비운다
            for y in range(TOP + 1, TOP + 9):
                self.put(x, y, z, "quartz_pillar")
            self.put(x, TOP + 9, z, GOLD)
        # 지붕 대들보: 바깥 기둥 머리 높이에 둘레를 잇는 보 + 안쪽 보 (남쪽 앞은 없음)
        for (fx, fz) in pts[::3]:
            dx, dz = fx - C, fz - C
            if dz > 20 or abs(dx) <= 8 or abs(dz) <= 8:
                continue
            for k, y, st in ((1.0, TOP + 11, IVORY), ((WALL_R - 5) / WALL_R, TOP + 10, IVORY)):
                x, z = int(round(C + dx * k)), int(round(C + dz * k))
                if self.get(x, y, z) is None or self.get(x, y, z) == AIR:
                    self.put(x, y, z, st)
            # 두 보 사이 지붕판 (슬래브)
            for t in range(0, 6):
                k = (WALL_R - t) / WALL_R
                x, z = int(round(C + dx * k)), int(round(C + dz * k))
                y = TOP + 12 if t < 5 else TOP + 11
                if self.get(x, y, z) in (None, AIR):
                    self.put(x, y, z, slab("smooth_quartz") if t % 2 else slab("cut_sandstone"))
        # 대들보 아래 금 띠
        for (fx, fz) in pts[::2]:
            dx, dz = fx - C, fz - C
            if dz > 20 or abs(dx) <= 8 or abs(dz) <= 8:
                continue
            x, z = int(round(fx)), int(round(fz))
            if self.get(x, TOP + 10, z) in (None, AIR):
                self.put(x, TOP + 10, z, GOLD)
        for d, (ux, uz) in DIRS.items():
            if d == "south":
                continue
            for sx in (-1, 1):
                x = C + ux * WALL_R + (sx * 9 if uz else 0)
                z = C + uz * WALL_R + (sx * 9 if ux else 0)
                self.pillar(x, z, 11)
        self.south_gate()

    def pillar(self, x, z, h):
        """금 머리 큰 기둥 (3×3), 바깥 면 가운데에 옥빛 등."""
        for ox in (-1, 0, 1):
            for oz in (-1, 0, 1):
                self.put(x + ox, TOP, z + oz, IVORY)
                for y in range(TOP + 1, TOP + h):
                    st = "quartz_pillar" if (ox == 0 and oz == 0) else "quartz_bricks"
                    if (ox == 0) != (oz == 0) and TOP + 4 <= y <= TOP + 7:
                        st = "verdant_froglight"
                    if y == TOP + 1:
                        st = "chiseled_quartz_block"
                    self.put(x + ox, y, z + oz, st)
                self.put(x + ox, TOP + h, z + oz, GOLD)
        for ox in (-2, -1, 0, 1, 2):    # 머리 장식 (넓게)
            for oz in (-2, -1, 0, 1, 2):
                if max(abs(ox), abs(oz)) == 2:
                    self.put(x + ox, TOP + h, z + oz, slab("smooth_quartz", "top"))
        self.put(x, TOP + h + 1, z, GOLD)
        self.put(x, TOP + h + 2, z, S("lantern", hanging="false", waterlogged="false"))

    def south_gate(self):
        """남문: 큰 기둥 둘 + 금·옥 상인방 (폭 넓게, 주작 받침 양옆으로 지나감) + 문 밖으로 내려가는 큰 계단."""
        zc = C + WALL_R
        for sx in (-1, 1):
            self.pillar(C + sx * 11, zc, 12)
        for x in range(C - 12, C + 13):    # 상인방
            for y in (TOP + 11, TOP + 12):
                self.put(x, y, zc, GOLD if y == TOP + 12 else (JADE if abs(x - C) <= 3 else IVORY))
            self.put(x, TOP + 13, zc, slab("smooth_quartz"))
        for x in range(C - 3, C + 4):
            self.put(x, TOP + 13, zc, GOLD)
        self.put(C, TOP + 14, zc, "verdant_froglight")
        for z in range(zc - 3, zc + 2):  # 문턱 바닥 (공기로 비움)
            for x in range(C - 9, C + 10):
                self.put(x, TOP, z, JADE if x == C else IVORY)
                for y in range(TOP + 1, TOP + 11):
                    self.put(x, y, z, AIR)
        # 계단: 문 밖으로 10칸 내려감 (폭 17, 가운데 옥 줄, 양옆 등 기둥)
        for i in range(11):
            z = zc + 2 + i
            y = TOP - i
            for x in range(C - 8, C + 9):
                self.put(x, y, z, stairs(JADE if abs(x - C) <= 1 else "smooth_quartz", "north"))
                for yy in range(y - 5, y):
                    self.put(x, yy, z, "end_stone")
                for yy in range(y + 1, y + 7):
                    self.put(x, yy, z, AIR)
            for sx in (-9, 9):
                self.put(C + sx, y, z, IVORY)
                for yy in range(y - 5, y):
                    self.put(C + sx, yy, z, "end_stone")
                if i % 3 == 0:
                    self.put(C + sx, y + 1, z, GOLD)
                    self.put(C + sx, y + 2, z, S("lantern", hanging="false", waterlogged="false"))
        # 계단 아래 넓은 터
        for x in range(C - 11, C + 12):
            for z in range(zc + 13, zc + 17):
                self.put(x, TOP - 11, z, JADE if abs(x - C) <= 1 else IVORY)
                for yy in range(TOP - 18, TOP - 11):
                    self.put(x, yy, z, "end_stone")

    def build(self):
        self.island()
        self.plaza()
        self.dais()
        self.altars()
        self.perimeter()

    def export(self, path):
        palette, idx, blist = [], {}, []
        for (x, y, z), (name, props) in sorted(self.blocks.items()):
            key = (name, props)
            if key not in idx:
                idx[key] = len(palette)
                e = {"Name": name}
                if props:
                    e["Properties"] = dict(props)
                palette.append(e)
            blist.append({"pos": List(TAG_INT, [Int(x), Int(y), Int(z)]), "state": Int(idx[key])})
        nbt.save(path, {"DataVersion": Int(DATA_VERSION), "size": List(TAG_INT, [Int(W), Int(H), Int(L)]),
                        "palette": List(TAG_COMPOUND, palette), "blocks": List(TAG_COMPOUND, blist), "entities": List(TAG_COMPOUND, [])})
        return len(blist), len(palette)

    # -------------------------------------------------------------- 미리보기: 비스듬히 내려다본 그림 (블록 빛깔)
    COL = {"end_stone": (222, 220, 160), "smooth_sandstone": (226, 210, 160), "cut_sandstone": (218, 200, 150), "gold_block": (246, 204, 60),
           "waxed_oxidized_cut_copper": (80, 168, 140), "smooth_quartz": (238, 232, 222), "quartz_bricks": (236, 230, 220),
           "chiseled_quartz_block": (230, 224, 212), "quartz_pillar": (236, 230, 220), "verdant_froglight": (150, 230, 160),
           "glowstone": (255, 230, 140), "lantern": (255, 190, 80), "white_concrete": (236, 236, 236), "black_concrete": (20, 20, 26),
           "blue_concrete": (44, 60, 160), "light_blue_concrete": (60, 160, 210), "cyan_concrete": (24, 130, 140), "red_concrete": (170, 36, 34),
           "orange_concrete": (230, 100, 20), "yellow_concrete": (240, 190, 30), "green_concrete": (80, 110, 30), "lime_concrete": (100, 180, 30),
           "blackstone": (40, 34, 40), "polished_blackstone": (54, 48, 56), "gilded_blackstone": (90, 70, 40), "pink_concrete": (220, 120, 150),
           "sea_lantern": (210, 240, 236), "shroomlight": (250, 150, 70), "end_rod": (250, 250, 240), "quartz_bricks_slab": (236, 230, 220),
           "white_stained_glass": (250, 250, 250), "red_stained_glass": (200, 40, 40), "green_stained_glass": (60, 140, 60), "light_blue_stained_glass": (100, 170, 230)}

    def preview(self, path, scale=4, crop=None):
        """남쪽 위에서 비스듬히 내려다본 그림 (사용자 그림과 같은 쪽: 남문이 앞)."""
        import numpy as np
        from PIL import Image
        S_ = scale
        Wd, Ht = W * S_ + 40, int(L * S_ * 0.62 + H * S_ * 0.85) + 40
        zb = np.full((Ht, Wd), -1e9); cb = np.zeros((Ht, Wd, 3), np.uint8); cb[:] = (24, 14, 40)
        for (x, y, z), (name, props) in self.blocks.items():
            if name == "minecraft:air":
                continue
            n = name.split(":")[1]
            base = n.replace("_stairs", "").replace("_slab", "")
            c = self.COL.get(n) or self.COL.get(base) or self.COL.get(base + "s") or (200, 180, 140)
            if "altar" in n:
                c = (250, 220, 120)
            sx = x * S_ + 20
            sy = z * S_ * 0.62 - y * S_ * 0.85 + H * S_ * 0.85 + 20
            depth = z * 0.62 + y * 0.85
            # 윗면 (높이 0.62) + 앞면 (높이 0.85)
            for (oy0, h_, k) in ((0, S_ * 0.62, 1.06), (S_ * 0.62, S_ * 0.85, 0.80)):
                X0, Y0 = int(sx), int(sy + oy0)
                X1, Y1 = min(Wd, X0 + S_), min(Ht, int(sy + oy0 + h_) + 1)
                if X0 < 0 or Y0 < 0 or X1 <= X0 or Y1 <= Y0:
                    continue
                sub = zb[Y0:Y1, X0:X1]
                m = depth + (0.01 if k > 1 else 0) > sub
                sub[m] = depth + (0.01 if k > 1 else 0)
                cb[Y0:Y1, X0:X1][m] = [min(255, int(v * k)) for v in c]
        img = Image.fromarray(cb, "RGB")
        if crop:
            img = img.crop(crop)
        img.save(path)


if __name__ == "__main__":
    t = Temple()
    t.build()
    if len(sys.argv) > 2 and sys.argv[1] == "--preview":
        t.preview(sys.argv[2], scale=int(sys.argv[3]) if len(sys.argv) > 3 else 4)
        sys.exit(0)
    root = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "data", "animalfolklore", "structure")
    out = sys.argv[1] if len(sys.argv) > 1 else os.path.join(root, "qilin_temple.nbt")
    n, pal = t.export(out)
    print("qilin_temple", W, "x", H, "x", L, "blocks", n, "palette", pal)
