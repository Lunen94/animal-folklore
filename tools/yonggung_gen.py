"""용궁 템플릿 생성기.

python3 tools/yonggung_gen.py [출력 nbt 경로]   (기본: data/animalfolklore/structure/yonggung.nbt)

좌표: x(동+), y(위+), z(남+). y=0 이 마당 바닥 층. 정문이 남쪽(z 큰 쪽), 용궁전이 북쪽.
  - 담장(가장자리 3칸 안) + 남쪽 정문(용궁문, 무지개문 셋 + 문루)
  - 마당: 가운데 파란 길(금 테두리), 석등, 산호 정원 네 곳, 둥근 단 위 큰 조개와 진주, 금빛 용이 감긴 기둥 넷, 양옆 회랑
  - 좌우 5층 탑
  - 2단 월대 위 용궁전 (1층 차양 지붕 + 2층 + 우진각 지붕). 용궁전 안만 공기, 나머지는 바닷물.
    안: 진주빛 바닥, 파란 융단, 금빛 용이 감긴 붉은 기둥, 메기 신하 여섯, 비취 용 석상, 옥좌로 오르는 계단, 일월오봉도
템플릿에 없는 칸(마당의 물)은 구조물 조각이 바닷물로 채운다. 물에 잠기는 블록은 waterlogged=true 로 넣고,
용궁전 안쪽 공기와 맞닿는 블록은 false 로 둔다(물이 새지 않게).
"""
import math
import os
import random
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import nbt
from nbt import Byte, Int, Float, Double, List, TAG_INT, TAG_DOUBLE, TAG_FLOAT, TAG_COMPOUND, TAG_STRING

DATA_VERSION = 4671
W, H, L = 79, 44, 107
CX = 39
GIWA, GIWAS = "animalfolklore:giwa_tile", "animalfolklore:giwa_tiles"
PILLAR = "stripped_mangrove_log"
DIRS = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}


def S(name, **props):
    return ("minecraft:" + name if ":" not in name else name,
            tuple(sorted((k, str(v).lower()) for k, v in props.items())))


AIR = S("air")
stairs = lambda m, f, half="bottom", shape="straight": S(m + "_stairs", facing=f, half=half, shape=shape, waterlogged="false")
slab = lambda m, t="bottom": S(m + "_slab", type=t, waterlogged="false")


class Palace:
    def __init__(self):
        self.rnd = random.Random(1219)
        self.blocks = {}
        self.inside = set()        # 용궁전 안쪽 공기 칸
        self.entities = []

    def put(self, x, y, z, st, tag=None):
        if 0 <= x < W and 0 <= y < H and 0 <= z < L:
            self.blocks[(x, y, z)] = (st[0], st[1], tag)

    def fill(self, x0, y0, z0, x1, y1, z1, st):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for y in range(min(y0, y1), max(y0, y1) + 1):
                for z in range(min(z0, z1), max(z0, z1) + 1):
                    self.put(x, y, z, st)

    def get(self, x, y, z):
        b = self.blocks.get((x, y, z))
        return b[0] if b else None

    def mirror(self, fn):
        """x 좌우 대칭으로 두 번 짓는다 (fn(sign) 안에서 CX ± 를 쓴다)."""
        fn(-1); fn(1)

    # ------------------------------------------------------------ 지붕
    def hip_roof(self, x0, z0, x1, z1, y0, under="warped", max_k=99):
        k = 0
        while True:
            a0, a1, b0, b1 = x0 + k, x1 - k, z0 + k, z1 - k
            y = y0 + k
            if k >= max_k:
                # 지붕 위를 평평하게 덮고 가운데 용마루를 올린다
                for x in range(a0, a1 + 1):
                    for z in range(b0, b1 + 1):
                        self.put(x, y, z, S(GIWAS))
                along_x = (a1 - a0) >= (b1 - b0)
                mid = (b0 + b1) // 2 if along_x else (a0 + a1) // 2
                ends = (a0, a1) if along_x else (b0, b1)
                for t in range(ends[0], ends[1] + 1):
                    xx, zz = (t, mid) if along_x else (mid, t)
                    self.put(xx, y + 1, zz, S(GIWAS))
                    for o, f in ((-1, 'south' if along_x else 'east'), (1, 'north' if along_x else 'west')):
                        self.put(xx + (0 if along_x else o), y + 1, zz + (o if along_x else 0), stairs(GIWA, f))
                for t in ends:
                    xx, zz = (t, mid) if along_x else (mid, t)
                    self.put(xx, y + 2, zz, S("gold_block"))
                    self.put(xx, y + 3, zz, S("gold_block"))
                break
            if b1 - b0 <= 1 or a1 - a0 <= 1:
                for x in range(a0, a1 + 1):
                    for z in range(b0, b1 + 1):
                        self.put(x, y, z, S(GIWAS))
                for x in range(a0, a1 + 1):
                    for zz in {b0, b1}:
                        self.put(x, y + 1, zz, slab(GIWA))
                for zz in {b0, b1}:
                    self.put(a0, y + 1, zz, stairs(GIWA, "east"))
                    self.put(a1, y + 1, zz, stairs(GIWA, "west"))
                # 용마루 양끝 금 장식(취두)
                for xx in (a0, a1):
                    self.put(xx, y + 2, b0, S("gold_block"))
                    self.put(xx, y + 3, b0, S("gold_block") if a1 - a0 > 6 else AIR)
                break
            self.ring_stairs(a0, b0, a1, b1, y)
            if k == 0 and under:
                for x in range(a0, a1 + 1):
                    for zz, f in ((b0, "north"), (b1, "south")):
                        if self.get(x, y - 1, zz) is None:
                            self.put(x, y - 1, zz, stairs(under, f, "top"))
                for z in range(b0 + 1, b1):
                    for xx, f in ((a0, "west"), (a1, "east")):
                        if self.get(xx, y - 1, z) is None:
                            self.put(xx, y - 1, z, stairs(under, f, "top"))
            k += 1
        self.upturn(x0, z0, x1, z1, y0)

    def ring_stairs(self, a0, b0, a1, b1, y):
        for x in range(a0, a1 + 1):
            self.put(x, y, b0, stairs(GIWA, "south"))
            self.put(x, y, b1, stairs(GIWA, "north"))
        for z in range(b0 + 1, b1):
            self.put(a0, y, z, stairs(GIWA, "east"))
            self.put(a1, y, z, stairs(GIWA, "west"))
        self.put(a0, y, b0, stairs(GIWA, "south", shape="outer_right"))
        self.put(a1, y, b0, stairs(GIWA, "south", shape="outer_left"))
        self.put(a0, y, b1, stairs(GIWA, "north", shape="outer_left"))
        self.put(a1, y, b1, stairs(GIWA, "north", shape="outer_right"))

    def upturn(self, x0, z0, x1, z1, y0):
        """처마 네 귀를 한 칸 들어 올린다 (추녀)."""
        for (cx, cz, f) in ((x0, z0, "south"), (x1, z0, "south"), (x0, z1, "north"), (x1, z1, "north")):
            self.put(cx, y0 + 1, cz, stairs(GIWA, f, shape="outer_right" if (cx == x0) == (f == "south") else "outer_left"))

    def skirt(self, x0, z0, x1, z1, y0, depth, under="warped"):
        """2층 건물의 아래층 차양: 가장자리부터 안쪽으로 depth 줄."""
        for k in range(depth):
            self.ring_stairs(x0 + k, z0 + k, x1 - k, z1 - k, y0 + k)
        for x in range(x0, x1 + 1):
            for zz, f in ((z0, "north"), (z1, "south")):
                if self.get(x, y0 - 1, zz) is None:
                    self.put(x, y0 - 1, zz, stairs(under, f, "top"))
        for z in range(z0 + 1, z1):
            for xx, f in ((x0, "west"), (x1, "east")):
                if self.get(xx, y0 - 1, z) is None:
                    self.put(xx, y0 - 1, z, stairs(under, f, "top"))
        self.upturn(x0, z0, x1, z1, y0)

    # ------------------------------------------------------------ 소품
    def dancheong(self, x, y, z, along_x):
        """단청 띠: 청록·금·붉은 무늬가 번갈아."""
        i = x if along_x else z
        return S(("warped_planks", "waxed_oxidized_cut_copper", "warped_planks", "gold_block")[i % 4] if y % 2 else
                 ("waxed_oxidized_cut_copper", "prismarine_bricks")[i % 2])

    def gold_dragon_pillar(self, x, z, y0, y1, phase=0.0, head=True):
        """붉은 기둥에 금빛 용이 감아 오른다."""
        self.fill(x, y0, z, x, y1, z, S(PILLAR, axis="y"))
        ring = [(1, 0), (1, 1), (0, 1), (-1, 1), (-1, 0), (-1, -1), (0, -1), (1, -1)]
        for y in range(y0 + 1, y1):
            i = int((y - y0) * 1.0 + phase) % 8
            dx, dz = ring[i]
            self.put(x + dx, y, z + dz, S("gold_block"))
        if head:
            dx, dz = ring[int((y1 - y0) + phase) % 8]
            self.put(x + dx, y1, z + dz, S("gold_block"))
            self.put(x + dx * 2 if abs(dx) else x + dx, y1, z + dz * 2 if abs(dz) else z + dz, S("pearlescent_froglight", axis="y"))

    def sign(self, x, y, z, facing, lines, color="yellow"):
        msgs = List(TAG_STRING, [lines[i] if i < len(lines) else "" for i in range(4)])
        text = {"messages": msgs, "color": color, "has_glowing_text": Byte(1)}
        self.put(x, y, z, S("dark_oak_wall_sign", facing=facing, waterlogged="false"),
                 {"id": "minecraft:sign", "front_text": text,
                  "back_text": {"messages": List(TAG_STRING, ["", "", "", ""]), "color": "black", "has_glowing_text": Byte(0)},
                  "is_waxed": Byte(1)})

    def entity(self, px, py, pz, tag, yaw=None):
        tag["Pos"] = List(TAG_DOUBLE, [Double(px), Double(py), Double(pz)])
        tag["Rotation"] = List(TAG_FLOAT, [Float(self.rnd.uniform(0, 360) if yaw is None else yaw), Float(0.0)])
        self.entities.append((px, py, pz, tag))

    def stone_lantern(self, x, z, y=1):
        self.put(x, y, z, S("chiseled_quartz_block"))
        self.put(x, y + 1, z, S("quartz_pillar", axis="y"))
        self.put(x, y + 2, z, S("sea_lantern"))
        self.put(x, y + 3, z, slab("smooth_quartz"))

    # ------------------------------------------------------------ 짓기
    def build(self):
        self.ground()
        self.walls()
        self.gate()
        self.corridors()
        self.courtyard()
        self.pagoda(9, 24)
        self.pagoda(W - 1 - 9, 24)
        self.platform()
        self.hall()
        self.interior()

    def ground(self):
        for x in range(W):
            for z in range(L):
                dx = abs(x - CX)
                if 47 <= z <= 101 and dx <= 4:
                    st = "blue_concrete" if dx <= 2 else "gold_block" if dx == 3 else "smooth_quartz"
                elif x % 6 == 3 or z % 6 == 3:
                    st = "prismarine_bricks"
                else:
                    st = "polished_diorite"
                if x < 2 or x > W - 3 or z < 2 or z > L - 3:
                    st = "dark_prismarine"
                self.put(x, 0, z, S(st))

    def walls(self):
        x0, x1, z0, z1 = 2, W - 3, 2, L - 3
        line = [(x, z0) for x in range(x0, x1 + 1)] + [(x, z1) for x in range(x0, x1 + 1)] + \
               [(x0, z) for z in range(z0 + 1, z1)] + [(x1, z) for z in range(z0 + 1, z1)]
        for (x, z) in line:
            if z == z1 and abs(x - CX) <= 10:
                continue                                   # 정문 자리
            self.put(x, 1, z, S("quartz_bricks"))
            for y in range(2, 5):
                round_win = (y == 3 and ((x - x0) % 8 == 4 if z in (z0, z1) else (z - z0) % 8 == 4))
                self.put(x, y, z, S("sea_lantern") if round_win else S("calcite"))
            self.put(x, 5, z, self.dancheong(x, 5, z, z in (z0, z1)))
            self.put(x, 6, z, S(GIWAS))
            self.put(x, 7, z, slab(GIWA))
            if z in (z0, z1):
                for zz, f in ((z - 1, "south"), (z + 1, "north")):
                    if z0 <= zz <= z1 or True:
                        self.put(x, 6, zz, stairs(GIWA, f))
            else:
                for xx, f in ((x - 1, "east"), (x + 1, "west")):
                    self.put(xx, 6, z, stairs(GIWA, f))

    def gate(self):
        """용궁문: 흰 돌 석축에 무지개문 셋, 위에 문루와 우진각 지붕."""
        x0, x1, z0, z1 = CX - 11, CX + 11, L - 7, L - 1
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                for y in range(1, 8):
                    dx = abs(x - CX)
                    arch = (dx <= 2 and (y <= 4 or (y == 5 and dx <= 1))) or \
                           (5 <= dx <= 7 and (y <= 2 or (y == 3 and dx == 6)))
                    if arch:
                        continue
                    edge = arch is False and ((dx == 3 and y <= 5) or (dx == 2 and y == 5) or (dx in (4, 8) and y <= 3)
                                              or (dx == 7 and y == 3) or (dx <= 1 and y == 6))
                    st = "chiseled_quartz_block" if edge and z in (z0, z1) else "quartz_bricks"
                    if y == 7:
                        st = "smooth_quartz"
                    self.put(x, y, z, S(st))
        # 문루
        for x in range(x0 + 1, x1):
            for z in range(z0 + 1, z1):
                self.put(x, 8, z, S("polished_diorite"))
        px = [x0 + 1, CX - 5, CX - 1, CX + 1, CX + 5, x1 - 1]
        for x in px:
            for z in (z0 + 1, z1 - 1):
                self.fill(x, 8, z, x, 12, z, S(PILLAR, axis="y"))
                self.put(x, 13, z, S("gold_block"))
        for x in range(x0 + 1, x1):
            for z in (z0 + 1, z1 - 1):
                if x not in px:
                    self.put(x, 9, z, S("mangrove_planks"))
                    for y in (10, 11):
                        self.put(x, y, z, S("mangrove_trapdoor", facing="south" if z == z1 - 1 else "north",
                                            half="bottom", open="true", powered="false", waterlogged="false"))
                    self.put(x, 12, z, self.dancheong(x, 12, z, True))
                    self.put(x, 13, z, self.dancheong(x, 13, z, True))
        self.hip_roof(x0 - 1, z0 - 1, x1 + 1, z1 + 1, 14)
        # 현판 "용궁문"
        self.put(CX, 12, z1, S("gold_block"))
        self.sign(CX, 12, z1 + 1, "south", ["", "용 궁 문", "龍 宮 門"])
        # 문 앞 석등 한 쌍
        for s in (-1, 1):
            self.stone_lantern(CX + s * 13, L - 4)

    def corridors(self):
        """마당 양옆 회랑: 담장에 기댄 붉은 기둥 줄과 한쪽으로 기운 기와 지붕."""
        for side in (-1, 1):
            wall_x = 2 if side < 0 else W - 3
            col_x = wall_x - side * 5
            f = "west" if side < 0 else "east"
            for z in range(48, L - 8, 4):
                self.fill(col_x, 1, z, col_x, 7, z, S(PILLAR, axis="y"))
                self.put(col_x, 0, z, S("chiseled_quartz_block"))
            for z in range(47, L - 8):
                self.put(col_x, 7, z, S(PILLAR, axis="z") if (z - 48) % 4 else S("gold_block"))
                for i in range(6):                         # i=0: 처마(기둥 바깥 1칸) -> i=5: 담장 옆
                    x = col_x - side * (i - 1)
                    y = 8 + i // 2
                    self.put(x, y, z, stairs(GIWA, f) if i % 2 == 0 else slab(GIWA, "top"))
                if z % 4 == 2:
                    self.put(col_x - side, 8, z, S("lantern", hanging="true", waterlogged="true"))

    def courtyard(self):
        # 석등
        for z in (56, 66, 86, 96):
            for s in (-1, 1):
                self.stone_lantern(CX + s * 7, z)
        # 금빛 용 기둥 (월대 앞)
        for s in (-1, 1):
            self.put(CX + s * 7, 0, 51, S("chiseled_quartz_block"))
            self.gold_dragon_pillar(CX + s * 7, 51, 1, 15, phase=0 if s < 0 else 4)
            self.put(CX + s * 13, 0, 51, S("chiseled_quartz_block"))
            self.gold_dragon_pillar(CX + s * 13, 51, 1, 12, phase=2 if s < 0 else 6)
        # 둥근 단 + 큰 조개 + 진주
        cz = 76
        for x in range(CX - 6, CX + 7):
            for z in range(cz - 6, cz + 7):
                r = math.hypot(x - CX, z - cz)
                if r <= 6.2:
                    self.put(x, 1, z, S("chiseled_quartz_block") if r > 5.3 else S("smooth_quartz"))
        for x in range(CX - 5, CX + 6):
            for y in range(2, 9):
                for z in range(cz - 5, cz + 1):
                    r = math.sqrt((x - CX) ** 2 + (y - 2) ** 2 * 0.9 + (z - cz) ** 2 * 1.6)
                    if 4.3 <= r <= 5.3 and z <= cz - 1:
                        ang = math.atan2(y - 2, x - CX)
                        rib = int((ang + math.pi) / (math.pi / 7)) % 2
                        self.put(x, y, z, S("pink_terracotta" if rib else "white_terracotta"))
        for x in range(CX - 2, CX + 3):
            for y in range(2, 7):
                for z in range(cz - 3, cz + 2):
                    if math.sqrt((x - CX) ** 2 + (y - 3.8) ** 2 + (z - (cz - 1)) ** 2) <= 1.9:
                        self.put(x, y, z, S("pearlescent_froglight", axis="y"))
        # 거북이와 열대어
        for (x, z) in ((CX - 8, cz - 3), (CX + 8, cz + 2), (CX - 5, cz + 8), (CX + 6, cz - 7)):
            self.entity(x + 0.5, 1.0, z + 0.5, {"id": "minecraft:turtle", "PersistenceRequired": Byte(1)})
        for i in range(10):
            self.entity(CX + self.rnd.uniform(-20, 20), self.rnd.uniform(3, 10), self.rnd.uniform(50, 95),
                        {"id": "minecraft:tropical_fish", "PersistenceRequired": Byte(1)})
        # 산호 정원 네 곳
        for (gx0, gz0) in ((11, 56), (W - 30, 56), (11, 84), (W - 30, 84)):
            self.coral_garden(gx0, gz0, 19, 14)

    def coral_garden(self, x0, z0, w, d):
        rnd = self.rnd
        kinds = ["tube", "brain", "bubble", "fire", "horn"]
        cx, cz = x0 + w / 2, z0 + d / 2
        ph = rnd.uniform(0, 6)
        for x in range(x0, x0 + w):
            for z in range(z0, z0 + d):
                if self.get(x, 1, z):
                    continue
                e = ((x - cx) / (w / 2)) ** 2 + ((z - cz) / (d / 2)) ** 2
                if e > 1:
                    continue
                n = math.sin(x * 0.7 + ph) + math.cos(z * 0.6 - ph) + math.sin((x + z) * 0.4)
                h = int(max(0, (1 - e) * 3 + n * 0.8))
                kind = kinds[int((math.sin(x * 0.35 + z * 0.21 + ph) + 1) * 2.49) % 5]
                for y in range(1, 1 + h):
                    self.put(x, y, z, S(kind + "_coral_block"))
                top = 1 + h
                r = rnd.random()
                if r < 0.45:
                    self.put(x, top, z, S(kind + "_coral", waterlogged="true"))
                elif r < 0.65:
                    self.put(x, top, z, S(kind + "_coral_fan", waterlogged="true"))
                elif r < 0.75:
                    self.put(x, top, z, S("sea_pickle", pickles=rnd.randint(1, 4), waterlogged="true"))
                elif r < 0.88 and h == 0:
                    self.put(x, top, z, S("seagrass"))
                elif r < 0.91 and h <= 1:
                    k = rnd.randint(3, 6)
                    for y in range(top, top + k):
                        self.put(x, y, z, S("kelp_plant"))
                    self.put(x, top + k, z, S("kelp", age=rnd.randint(18, 24)))

    def pagoda(self, cx, cz):
        """5층 탑: 흰 기단, 층마다 붉은 기둥과 유리창, 기와 처마. 꼭대기에 금 상륜과 진주."""
        self.fill(cx - 5, 1, cz - 5, cx + 5, 2, cz + 5, S("quartz_bricks"))
        for x in range(cx - 5, cx + 6):
            for z in (cz - 5, cz + 5):
                self.put(x, 2, z, S("chiseled_quartz_block") if x % 2 else S("quartz_bricks"))
        y = 3
        for t, h in enumerate((4, 3, 3, 2, 2)):
            for x in range(cx - h, cx + h + 1):
                for z in range(cz - h, cz + h + 1):
                    edge = abs(x - cx) == h or abs(z - cz) == h
                    corner = abs(x - cx) == h and abs(z - cz) == h
                    for yy in range(y, y + 3):
                        if corner:
                            self.put(x, yy, z, S(PILLAR, axis="y"))
                        elif edge:
                            mid = (x == cx or z == cz)
                            self.put(x, yy, z, S("glass") if (mid and yy == y + 1) else S("calcite"))
                        else:
                            self.put(x, yy, z, S("calcite"))
                    if edge:
                        self.put(x, y + 3, z, self.dancheong(x + z, y + 3, 0, True))
                    else:
                        self.put(x, y + 3, z, S("calcite"))
            r = h + 2
            self.skirt(cx - r, cz - r, cx + r, cz + r, y + 4, 2)
            for x in range(cx - r + 2, cx + r - 1):
                for z in range(cz - r + 2, cz + r - 1):
                    if self.get(x, y + 5, z) is None:
                        self.put(x, y + 5, z, S(GIWAS))
            y += 6
        # 상륜
        self.put(cx, y, cz, S("gold_block"))
        self.put(cx, y + 1, cz, S("gold_block"))
        self.put(cx, y + 2, cz, S("pearlescent_froglight", axis="y"))
        self.put(cx, y + 3, cz, S("lightning_rod", facing="up", powered="false", waterlogged="true"))

    def platform(self):
        """2단 월대 + 앞 계단 + 난간 + 비취 용 석상."""
        T1 = (17, 3, W - 18, 46)          # x0 z0 x1 z1, 높이 y1..2
        T2 = (20, 4, W - 21, 41)          # y3..5
        self.fill(T1[0], 1, T1[1], T1[2], 2, T1[3], S("quartz_bricks"))
        for x in range(T1[0], T1[2] + 1):
            for z in range(T1[1], T1[3] + 1):
                self.put(x, 2, z, S("smooth_quartz") if (x + z) % 2 else S("polished_diorite"))
        self.fill(T2[0], 3, T2[1], T2[2], 5, T2[3], S("quartz_bricks"))
        for x in range(T2[0], T2[2] + 1):
            for z in range(T2[1], T2[3] + 1):
                self.put(x, 5, z, S("smooth_quartz") if (x + z) % 2 else S("polished_diorite"))
        # 기단 옆면 무늬
        for x in range(T1[0], T1[2] + 1, 3):
            self.put(x, 1, T1[3], S("chiseled_quartz_block"))
        for x in range(T2[0], T2[2] + 1, 3):
            self.put(x, 4, T2[3], S("chiseled_quartz_block"))
        # 계단 (가운데 11칸, 가운데 3칸은 답도)
        for x in range(CX - 5, CX + 6):
            mat = "prismarine_brick" if abs(x - CX) <= 1 else "quartz"
            self.put(x, 1, T1[3] + 2, stairs(mat, "north"))
            self.put(x, 1, T1[3] + 1, S("quartz_bricks") if mat == "quartz" else S("prismarine_bricks"))
            self.put(x, 2, T1[3] + 1, stairs(mat, "north"))
            for k in range(3):
                z = T2[3] + 3 - k
                for yy in range(3, 3 + k):
                    self.put(x, yy, z, S("quartz_bricks") if mat == "quartz" else S("prismarine_bricks"))
                self.put(x, 3 + k, z, stairs(mat, "north"))
        for s in (-1, 1):
            for z in range(T1[3] - 4, T1[3] + 3):
                self.put(CX + s * 6, 1, z, S("gold_block") if z > T1[3] else self.get(CX + s * 6, 1, z) and S("quartz_bricks"))
        # 난간 (벽 블록, 이음은 export 때 맞춘다)
        def rail(x0, z0, x1, z1, y, gap):
            for x in range(x0, x1 + 1):
                for z in range(z0, z1 + 1):
                    if not (x in (x0, x1) or z in (z0, z1)):
                        continue
                    if z == z1 and abs(x - CX) <= gap:
                        continue
                    self.put(x, y, z, S("diorite_wall"))
        rail(T1[0], T1[1], T1[2], T1[3], 3, 6)
        rail(T2[0], T2[1], T2[2], T2[3], 6, 6)
        # 비취 용 석상 (계단 양옆, 1단 위)
        for s in (-1, 1):
            self.jade_dragon(CX + s * 9, 3, T1[3] - 2, s)
        # 월대 위 석등
        for s in (-1, 1):
            self.stone_lantern(CX + s * 15, T1[3] - 2, y=3)

    def jade_dragon(self, x, y, z, s):
        """비취(산화 구리) 용 석상: 앉아서 앞(남쪽)을 본다."""
        C, CC = "waxed_oxidized_copper", "waxed_oxidized_cut_copper"
        self.fill(x - 1, y, z - 1, x + 1, y, z + 1, S("gold_block"))
        self.fill(x - 1, y + 1, z - 1, x + 1, y + 2, z, S(C))
        self.put(x, y + 1, z + 1, stairs(CC, "north"))
        self.put(x - 1, y + 1, z + 1, S(C)); self.put(x + 1, y + 1, z + 1, S(C))
        self.fill(x, y + 3, z - 1, x, y + 4, z, S(C))
        self.put(x, y + 4, z + 1, stairs(CC, "north"))            # 주둥이
        self.put(x, y + 5, z, S("gold_block"))                     # 뿔
        self.put(x - 1, y + 4, z, stairs(CC, "east", "top")); self.put(x + 1, y + 4, z, stairs(CC, "west", "top"))
        self.put(x, y + 3, z - 2, S(C)); self.put(x, y + 2, z - 3, stairs(CC, "south"))   # 꼬리
        self.put(x, y + 3, z + 1, S("pearlescent_froglight", axis="y"))                    # 물고 있는 여의주

    # ------------------------------------------------------------ 용궁전
    HX0, HX1, HZ0, HZ1 = 25, 53, 8, 36        # 벽 줄
    FLOOR = 5
    TOP = 19                                  # 안쪽 공기 맨 위
    CEIL = 20

    def hall(self):
        X0, X1, Z0, Z1, F, T, C = self.HX0, self.HX1, self.HZ0, self.HZ1, self.FLOOR, self.TOP, self.CEIL
        pxs = list(range(X0, X1 + 1, 4))
        pzs = list(range(Z0, Z1 + 1, 4))
        # 안쪽 공기
        for x in range(X0 + 1, X1):
            for z in range(Z0 + 1, Z1):
                for y in range(F + 1, T + 1):
                    self.inside.add((x, y, z))
                    self.put(x, y, z, AIR)
        # 벽
        for x in range(X0, X1 + 1):
            for z in range(Z0, Z1 + 1):
                if not (x in (X0, X1) or z in (Z0, Z1)):
                    continue
                along_x = z in (Z0, Z1)
                pillar = (along_x and x in pxs) or (not along_x and z in pzs)
                for y in range(F + 1, T + 1):
                    if pillar:
                        st = S(PILLAR, axis="y") if y < T else S("gold_block")
                    elif y <= F + 2:
                        st = S("calcite")
                    elif y <= F + 10 and z != Z0:
                        st = S("glass")
                    elif y == F + 11:
                        st = S("waxed_oxidized_cut_copper")
                    elif y <= F + 10:
                        st = S("calcite")
                    else:
                        st = self.dancheong(x if along_x else z, y, 0, True)
                    self.put(x, y, z, st)
        # 문 셋
        for x, hinge in ((CX - 1, "left"), (CX, "left"), (CX + 1, "right")):
            for half, yy in (("lower", F + 1), ("upper", F + 2)):
                self.put(x, yy, Z1, S("mangrove_door", facing="north", half=half, hinge=hinge, open="false", powered="false"))
        for x in range(CX - 1, CX + 2):
            self.put(x, F + 3, Z1, S("gold_block"))
        # 바깥 기둥 줄 (차양 아래)
        for x in pxs:
            for z in (Z0 - 2, Z1 + 3):
                self.fill(x, F + 1, z, x, T, z, S(PILLAR, axis="y"))
                self.put(x, T, z, S("gold_block"))
        for z in pzs:
            for x in (X0 - 2, X1 + 2):
                self.fill(x, F + 1, z, x, T, z, S(PILLAR, axis="y"))
                self.put(x, T, z, S("gold_block"))
        # 천장 (우물반자: 청록 바탕에 금 격자, 사이사이 진주빛 등)
        for x in range(X0, X1 + 1):
            for z in range(Z0, Z1 + 1):
                grid = (x - X0) % 4 == 0 or (z - Z0) % 4 == 0
                glow = (x - X0) % 4 == 2 and (z - Z0) % 4 == 2
                self.put(x, C, z, S("gold_block") if grid else S("pearlescent_froglight", axis="y") if glow else S("dark_prismarine"))
        # 1층 차양 지붕
        self.skirt(X0 - 3, Z0 - 3, X1 + 3, Z1 + 4, C, 4)
        # 2층
        X2a, X2b, Z2a, Z2b = X0 + 4, X1 - 4, Z0 + 2, Z1 - 2
        for x in range(X0 + 1, X1):
            for z in range(Z0 + 1, Z1):
                for y in range(C + 1, C + 4):
                    if self.get(x, y, z) is None:
                        self.put(x, y, z, S("dark_prismarine"))
        p2x = list(range(X2a, X2b + 1, 4))
        for x in range(X2a, X2b + 1):
            for z in range(Z2a, Z2b + 1):
                if not (x in (X2a, X2b) or z in (Z2a, Z2b)):
                    for y in range(C + 4, C + 10):
                        self.put(x, y, z, S("dark_prismarine"))
                    continue
                along_x = z in (Z2a, Z2b)
                pillar = (along_x and x in p2x) or (not along_x and (z - Z2a) % 4 == 0) or (x in (X2a, X2b) and z in (Z2a, Z2b))
                for y in range(C + 4, C + 10):
                    if pillar:
                        st = S(PILLAR, axis="y") if y < C + 9 else S("gold_block")
                    elif y == C + 4:
                        st = S("calcite")
                    elif y <= C + 7:
                        f = "north" if z == Z2a else "south" if z == Z2b else "west" if x == X2a else "east"
                        st = S("mangrove_trapdoor", facing=f, half="bottom", open="true", powered="false", waterlogged="false")
                        # 격자창 뒤 (2층 안은 막혀 있다)
                    else:
                        st = self.dancheong(x if along_x else z, y, 0, True)
                    self.put(x, y, z, st)
        # 현판 "용궁전"
        for x in range(CX - 1, CX + 2):
            for y in range(C + 6, C + 9):
                self.put(x, y, Z2b, S("gold_block"))
        self.sign(CX, C + 7, Z2b + 1, "south", ["", "용 궁 전", "龍 宮 殿"])
        # 큰 지붕
        self.hip_roof(X2a - 4, Z2a - 3, X2b + 4, Z2b + 3, C + 10, max_k=9)

    def interior(self):
        X0, X1, Z0, Z1, F, T = self.HX0, self.HX1, self.HZ0, self.HZ1, self.FLOOR, self.TOP
        # 바닥: 진주빛 마름모 무늬
        for x in range(X0 + 1, X1):
            for z in range(Z0 + 1, Z1):
                d = (x + z) % 4 == 0 or (x - z) % 4 == 0
                self.put(x, F, z, S("smooth_quartz") if d else S("polished_diorite"))
        # 옥좌 단 (z 13..18, 높이 F+1..F+5) + 계단
        DZ0, DZ1, DY = Z0 + 1, Z0 + 6, F + 5
        for x in range(CX - 7, CX + 8):
            for z in range(DZ0, DZ1 + 1):
                for y in range(F + 1, DY + 1):
                    edge = abs(x - CX) == 7 or z == DZ1
                    self.put(x, y, z, S("gold_block") if (edge and y == DY) else S("dark_prismarine"))
        for k in range(5):
            z = DZ1 + 5 - k
            for x in range(CX - 3, CX + 4):
                for y in range(F + 1, F + 1 + k):
                    self.put(x, y, z, S("dark_prismarine"))
                self.put(x, F + 1 + k, z, stairs("prismarine_brick", "north"))
            for s in (-1, 1):
                for y in range(F + 1, F + 2 + k):
                    self.put(CX + s * 4, y, z, S("gold_block"))
        # 옥좌
        ty = DY + 1
        self.put(CX, ty, DZ0 + 1, stairs("quartz", "north"))
        self.fill(CX - 1, ty, DZ0, CX + 1, ty + 2, DZ0, S("gold_block"))
        self.put(CX, ty + 3, DZ0, S("pearlescent_froglight", axis="y"))
        self.put(CX - 1, ty, DZ0 + 1, S("gold_block")); self.put(CX + 1, ty, DZ0 + 1, S("gold_block"))
        # 단 위 양옆 등
        for s in (-1, 1):
            self.put(CX + s * 5, ty, DZ0 + 3, S("gold_block"))
            self.put(CX + s * 5, ty + 1, DZ0 + 3, S("sea_lantern"))
        # 일월오봉도 (옥좌 뒤, z = Z0+1 한 겹)
        self.irworobongdo(CX - 11, DY + 1, Z0 + 1, 23, T - DY)
        # 융단
        for z in range(DZ1 + 6, Z1):
            for x in range(CX - 3, CX + 4):
                edge = abs(x - CX) == 3
                medal = any(abs(z - m) <= 1 for m in (Z0 + 17, Z0 + 23)) and abs(x - CX) <= 1 and not (x == CX and z in (Z0 + 17, Z0 + 23))
                self.put(x, F + 1, z, S("yellow_carpet") if edge or medal else S("blue_carpet"))
        # 금빛 용이 감긴 기둥 (안쪽 두 줄)
        for x in (CX - 8, CX + 8):
            for z in (Z0 + 9, Z0 + 16, Z0 + 23):
                self.put(x, F + 1, z, S("chiseled_quartz_block"))
                self.gold_dragon_pillar(x, z, F + 2, T, phase=(z + x) % 8, head=False)
        # 난간과 메기 신하
        for s in (-1, 1):
            for z in range(DZ1 + 7, Z1 - 1):
                self.put(CX + s * 5, F + 1, z, S("mangrove_fence"))
            for z in (Z1 - 12, Z1 - 8, Z1 - 4):
                self.entity(CX + s * 6 + 0.5, F + 1.0, z + 0.5,
                            {"id": "animalfolklore:catfish_minister", "PersistenceRequired": Byte(1)},
                            yaw=90.0 if s > 0 else -90.0)
        # 비취 용 석상 (계단 앞 양옆)
        for s in (-1, 1):
            x, z = CX + s * 6, DZ1 + 4
            self.put(x, F + 1, z, S("gold_block"))
            self.put(x, F + 2, z, S("waxed_oxidized_copper"))
            self.put(x, F + 3, z, stairs("waxed_oxidized_cut_copper", "north"))
            self.put(x, F + 4, z, S("pearlescent_froglight", axis="y"))
        # 산호 화분 (자수정·벚잎)
        for s in (-1, 1):
            x = CX + s * 12
            for z in range(Z0 + 3, Z1 - 1, 3):
                self.put(x, F + 1, z, S("prismarine_bricks"))
                if (z // 3) % 2:
                    self.put(x, F + 2, z, S("amethyst_block"))
                    self.put(x, F + 3, z, S("amethyst_cluster", facing="up", waterlogged="false"))
                else:
                    self.put(x, F + 2, z, S("cherry_leaves", distance="7", persistent="true", waterlogged="false"))
                    self.put(x, F + 3, z, S("cherry_leaves", distance="7", persistent="true", waterlogged="false"))
        # 매단 등
        for x in (CX - 10, CX - 4, CX + 4, CX + 10):
            for z in (Z0 + 9, Z0 + 15, Z0 + 21, Z0 + 27):
                if self.get(x, T, z) == "minecraft:air":
                    self.put(x, T, z, S("lantern", hanging="true", waterlogged="false"))
        # 용왕 (옥좌 앞)
        self.entity(CX + 0.5, DY + 1.0, DZ0 + 3.5, {"id": "animalfolklore:dragon_king", "PersistenceRequired": Byte(1)}, yaw=0.0)

    def irworobongdo(self, x0, y0, z, w, h):
        """일월오봉도: 남색 하늘, 다섯 봉우리, 왼쪽 흰 달, 오른쪽 붉은 해, 아래 물결, 양옆 붉은 소나무."""
        peaks = [(3, 0.55), (7, 0.75), (11, 1.0), (15, 0.75), (19, 0.55)]
        for i in range(w):
            for j in range(h):
                v = h - 1 - j                       # 아래에서 위로
                hh = max(pk * (h - 2) - abs(i - px) * 1.15 * (h / 9) for px, pk in peaks) + 1.5
                st = "blue_wool"
                if v <= 1:
                    st = "white_wool" if (i + v * 2) % 4 == 0 else "light_blue_wool"
                elif v < hh:
                    st = "green_wool" if (v + i) % 3 else "cyan_wool"
                    if any(abs(i - px) == 0 for px, _ in peaks) and v >= hh - 1:
                        st = "lime_wool"
                if math.hypot(i - 3.5, v - (h - 2.6)) <= 1.3:
                    st = "white_wool"
                if math.hypot(i - 18.5, v - (h - 2.6)) <= 1.3:
                    st = "red_wool"
                if i in (0, w - 1) and 1 < v < h - 2:
                    st = "red_terracotta"
                if i in (0, 1, w - 2, w - 1) and v in (h - 3, h - 4) and st != "red_terracotta":
                    st = "green_wool"
                self.put(x0 + i, y0 + j, z, S(st))
        for j in range(h):
            self.put(x0 - 1, y0 + j, z, S("gold_block"))
            self.put(x0 + w, y0 + j, z, S("gold_block"))

    # ------------------------------------------------------------ 마무리
    WATERTIGHT_SKIP = ("minecraft:air",)

    def finish(self):
        """벽·울타리 이음, 물에 잠긴 블록 waterlogged, 물샘 검사."""
        conn = {}
        def solid(p):
            n = self.get(*p)
            return n is not None and n != "minecraft:air" and not n.endswith(("_coral", "_fan", "seagrass", "kelp", "kelp_plant", "sea_pickle", "lantern", "_sign"))
        for (x, y, z), (name, props, tag) in list(self.blocks.items()):
            p = dict(props)
            if name.endswith("_wall"):
                sides = {}
                for d, (dx, dz) in DIRS.items():
                    n = self.get(x + dx, y, z + dz)
                    sides[d] = "low" if (n and (n.endswith("_wall") or solid((x + dx, y, z + dz)))) else "none"
                straight = (sides["north"] != "none" and sides["south"] != "none" and sides["east"] == "none" and sides["west"] == "none") or \
                           (sides["east"] != "none" and sides["west"] != "none" and sides["north"] == "none" and sides["south"] == "none")
                p.update(sides)
                p["up"] = "false" if straight and (x + z) % 3 else "true"
            elif name.endswith("_fence") or name.endswith("_pane"):
                for d, (dx, dz) in DIRS.items():
                    n = self.get(x + dx, y, z + dz)
                    p[d] = "true" if (n and (n.endswith("_fence") or n.endswith("_pane") or solid((x + dx, y, z + dz)))) else "false"
            if "waterlogged" in p:
                wet = (x, y, z) not in self.inside and not any(
                    (x + dx, y + dy, z + dz) in self.inside for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1), (0, -1, 0)))
                p["waterlogged"] = "true" if wet else "false"
            if p != dict(props):
                self.blocks[(x, y, z)] = (name, tuple(sorted(p.items())), tag)
        # 물샘 검사: 안쪽 공기 칸의 이웃은 안쪽이거나, 물을 막는 블록이어야 한다
        leaks = []
        passable = ("_coral", "_fan", "seagrass", "kelp", "sea_pickle")
        for (x, y, z) in self.inside:
            for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
                q = (x + dx, y + dy, z + dz)
                if q in self.inside:
                    continue
                b = self.blocks.get(q)
                if b is None or b[0] == "minecraft:air" or b[0].endswith(passable) or ("waterlogged", "true") in b[1]:
                    leaks.append(q)
        return leaks

    def export(self, path):
        palette, idx, blist = [], {}, []
        for (x, y, z), (name, props, tag) in sorted(self.blocks.items()):
            key = (name, props)
            if key not in idx:
                idx[key] = len(palette)
                e = {"Name": name}
                if props:
                    e["Properties"] = dict(props)
                palette.append(e)
            b = {"pos": List(TAG_INT, [Int(x), Int(y), Int(z)]), "state": Int(idx[key])}
            if tag:
                b["nbt"] = tag
            blist.append(b)
        ents = List(TAG_COMPOUND, [{
            "pos": List(TAG_DOUBLE, [Double(px), Double(py), Double(pz)]),
            "blockPos": List(TAG_INT, [Int(int(math.floor(px))), Int(int(math.floor(py))), Int(int(math.floor(pz)))]),
            "nbt": tag} for (px, py, pz, tag) in self.entities])
        nbt.save(path, {"DataVersion": Int(DATA_VERSION), "size": List(TAG_INT, [Int(W), Int(H), Int(L)]),
                        "palette": List(TAG_COMPOUND, palette), "blocks": List(TAG_COMPOUND, blist), "entities": ents})
        return len(blist), len(palette)


if __name__ == "__main__":
    root = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "data", "animalfolklore", "structure")
    out = sys.argv[1] if len(sys.argv) > 1 else os.path.join(root, "yonggung.nbt")
    p = Palace()
    p.build()
    leaks = p.finish()
    if leaks:
        print("물샘", len(leaks), sorted(set(leaks))[:20])
        sys.exit(1)
    n, pal = p.export(out)
    print("yonggung", W, "x", H, "x", L, "blocks", n, "palette", pal, "entities", len(p.entities), "inside air", len(p.inside))
