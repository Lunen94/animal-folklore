"""무작위 한옥 마을 템플릿 생성기.

python3 hanok_gen.py <출력폴더>  ->  small_1.nbt ... large_N.nbt 와 summary.json

좌표: x(동+), y(위+), z(남+). y=0 이 지면 층. 북쪽 = z가 작은 쪽.
담장은 바깥에서 3칸 안쪽에 두르고, 대문은 동서남북 네 담장 가운데.
해태 석상: 작은 마을 없음, 중간 마을 남문 2개, 큰 마을 남문·북문 4개.
모든 건물은 남향(문이 남쪽) - 배산임수.
"""
import json
import zlib
import math
import os
import random
import sys

sys.path.insert(0, os.path.dirname(__file__))
import nbt
from nbt import Byte, Int, Float, Double, List, TAG_INT, TAG_DOUBLE, TAG_FLOAT, TAG_COMPOUND

DATA_VERSION = 4671  # Minecraft 1.21.11
SY = 15
GIWA = "animalfolklore:giwa_tile"
THATCH = "animalfolklore:thatch"
OPP = {"north": "south", "south": "north", "east": "west", "west": "east"}


def S(name, **props):
    return ("minecraft:" + name if ":" not in name else name,
            tuple(sorted((k, str(v).lower()) for k, v in props.items())))


AIR = S("air")
stairs = lambda m, f, half="bottom", shape="straight": S(m + "_stairs", facing=f, half=half, shape=shape, waterlogged="false")
slab = lambda m, t="bottom": S(m + "_slab", type=t, waterlogged="false")
log = lambda m, a="y": S(m, axis=a)
LEAVES = lambda kind: S(kind + "_leaves", distance="1", persistent="true", waterlogged="false")


class Village:
    def __init__(self, seed, inner_w, inner_d):
        self.rnd = random.Random(seed)
        self.iw, self.id = inner_w, inner_d
        self.SX, self.SZ = inner_w + 8, inner_d + 8
        self.blocks = {}
        self.entities = []
        self.occupied = set()
        self.gx = self.SX // 2              # 남북 큰길 가운데 x
        self.cz = self.SZ // 2              # 마당(우물) 가운데 z
        self.beds = 0
        self.lanterns = []
        self.buildings = []
        self.work_pool = ["lectern", "cartography_table", "loom", "smoker", "barrel",
                          "fletching_table", "stonecutter", "cauldron"]
        self.rnd.shuffle(self.work_pool)

    # ---------------- 기본 ----------------
    def put(self, x, y, z, state, tag=None):
        if 0 <= x < self.SX and 0 <= y < SY and 0 <= z < self.SZ:
            self.blocks[(x, y, z)] = (state[0], state[1], tag)

    def fill(self, x0, y0, z0, x1, y1, z1, state):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for y in range(min(y0, y1), max(y0, y1) + 1):
                for z in range(min(z0, z1), max(z0, z1) + 1):
                    self.put(x, y, z, state)

    def get(self, x, y, z):
        return self.blocks.get((x, y, z), ("minecraft:air", ()))[0]

    def inside(self, x, z):
        return 4 <= x <= self.SX - 5 and 4 <= z <= self.SZ - 5

    # ---------------- 자리 잡기 ----------------
    def reserve(self, x0, z0, x1, z1):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                self.occupied.add((x, z))

    def free(self, x0, z0, x1, z1, margin=1):
        if x0 - margin < 4 or z0 - margin < 4 or x1 + margin > self.SX - 5 or z1 + margin > self.SZ - 5:
            return False
        for x in range(x0 - margin, x1 + margin + 1):
            for z in range(z0 - margin, z1 + margin + 1):
                if (x, z) in self.occupied:
                    return False
        return True

    def find_spot(self, fw, fd, tries=None):
        """가능한 모든 자리를 무작위 순서로 검사한다 (자리가 있으면 반드시 찾는다)."""
        cands = [(x, z) for x in range(5, self.SX - 5 - fw + 1) for z in range(5, self.SZ - 5 - fd + 1)]
        self.rnd.shuffle(cands)
        for x0, z0 in cands:
            if self.free(x0, z0, x0 + fw - 1, z0 + fd - 1):
                self.reserve(x0, z0, x0 + fw - 1, z0 + fd - 1)
                return x0, z0
        return None

    # ---------------- 지붕 ----------------
    def hip_roof(self, x0, z0, x1, z1, y0, tile=GIWA, full=None, eave_under="dark_oak", upturn=True):
        full = full or tile + "s"
        k = 0
        while True:
            a0, a1, b0, b1 = x0 + k, x1 - k, z0 + k, z1 - k
            y = y0 + k
            if b1 - b0 <= 1 or a1 - a0 <= 1:
                for x in range(a0, a1 + 1):
                    for z in range(b0, b1 + 1):
                        self.put(x, y, z, S(full))
                if upturn:
                    ry = y + 1
                    for x in range(a0, a1 + 1):
                        self.put(x, ry, b0, slab(tile))
                        if b1 != b0:
                            self.put(x, ry, b1, slab(tile))
                    for zz in {b0, b1}:
                        self.put(a0, ry, zz, stairs(tile, "east"))
                        self.put(a1, ry, zz, stairs(tile, "west"))
                break
            for x in range(a0, a1 + 1):
                self.put(x, y, b0, stairs(tile, "south"))
                self.put(x, y, b1, stairs(tile, "north"))
            for z in range(b0 + 1, b1):
                self.put(a0, y, z, stairs(tile, "east"))
                self.put(a1, y, z, stairs(tile, "west"))
            self.put(a0, y, b0, stairs(tile, "south", shape="outer_right"))
            self.put(a1, y, b0, stairs(tile, "south", shape="outer_left"))
            self.put(a0, y, b1, stairs(tile, "north", shape="outer_left"))
            self.put(a1, y, b1, stairs(tile, "north", shape="outer_right"))
            if k == 0 and eave_under:
                for x in range(a0, a1 + 1):
                    if self.get(x, y - 1, b0) == "minecraft:air":
                        self.put(x, y - 1, b0, stairs(eave_under, "north", "top"))
                    if self.get(x, y - 1, b1) == "minecraft:air":
                        self.put(x, y - 1, b1, stairs(eave_under, "south", "top"))
            k += 1
        if upturn:
            for (cx, cz, f) in ((x0, z0, "south"), (x1, z0, "south"), (x0, z1, "north"), (x1, z1, "north")):
                self.put(cx, y0 + 1, cz, stairs(tile, f, shape="outer_right" if (cx == x0) == (f == "south") else "outer_left"))

    def thatch_roof(self, x0, z0, x1, z1, y0):
        self.hip_roof(x0, z0, x1, z1, y0, tile=THATCH, full=THATCH, eave_under=None, upturn=False)
        for (cx, cz) in ((x0, z0), (x1, z0), (x0, z1), (x1, z1)):
            self.put(cx, y0, cz, AIR)

    def hang_lantern(self, x, z, y_from=2):
        for y in range(y_from, SY):
            if self.get(x, y, z) != "minecraft:air":
                self.put(x, y - 1, z, S("lantern", hanging="true", waterlogged="false"))
                self.lanterns.append((x, y - 1, z))
                return
        return

    def lantern_post(self, x, z, h=2):
        for y in range(1, 1 + h):
            self.put(x, y, z, log("stripped_spruce_log"))
        self.put(x, 1 + h, z, S("lantern", hanging="false", waterlogged="false"))
        self.lanterns.append((x, 1 + h, z))

    # ---------------- 소품 ----------------
    def door(self, x, z, y, facing, wood):
        for half, yy in (("lower", y), ("upper", y + 1)):
            self.put(x, yy, z, S(wood + "_door", facing=facing, half=half, hinge="left", open="false", powered="false"))

    def window(self, x, y, z, facing, wood, wall=None):
        """창: 벽 칸은 벽 블록으로 막고(주민이 길로 알고 비비지 않게), 다락문은 바깥 칸에 벽에 붙여 단다.
        열린 다락문은 facing 반대쪽 면에 붙으므로 바깥 칸에 facing=바깥 방향으로 놓으면 벽에 딱 붙는다."""
        if wall is not None:
            self.put(x, y, z, S(wall) if isinstance(wall, str) else wall)
        dx, dz = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}[facing]
        if self.get(x + dx, y, z + dz) in (None, "minecraft:air"):
            self.put(x + dx, y, z + dz, S(wood + "_trapdoor", facing=facing, half="bottom", open="true", powered="false", waterlogged="false"))

    def bed(self, x, y, z, color):
        # 머리가 북쪽 벽에 닿도록(머리 z, 발 z+1)
        self.put(x, y, z + 1, S(color + "_bed", facing="north", part="foot", occupied="false"))
        self.put(x, y, z, S(color + "_bed", facing="north", part="head", occupied="false"))
        self.beds += 1

    def workstation(self, x, y, z, kind=None):
        kind = kind or (self.work_pool.pop() if self.work_pool else "barrel")
        st = {
            "lectern": S("lectern", facing="south", has_book="false", powered="false"),
            "cartography_table": S("cartography_table"),
            "loom": S("loom", facing="south"),
            "smoker": S("smoker", facing="south", lit="false"),
            "barrel": S("barrel", facing="up", open="false"),
            "fletching_table": S("fletching_table"),
            "stonecutter": S("stonecutter", facing="south"),
            "cauldron": S("cauldron"),
            "composter": S("composter", level="0"),
            "blast_furnace": S("blast_furnace", facing="south", lit="false"),
            "smithing_table": S("smithing_table"),
            "grindstone": S("grindstone", face="floor", facing="north"),
        }[kind]
        self.put(x, y, z, st)

    def furnish(self, x0, z0, x1, z1, door_x, n_beds, colors):
        """방 안 북쪽 벽을 따라 침대·직업 블록·궤짝을 놓는다. 문 앞 한 칸은 비워 둔다."""
        slots = [x for x in range(x0 + 1, x1) if x != door_x]
        self.rnd.shuffle(slots)
        slots.sort()
        items = ["bed"] * n_beds + ["work"] + (["chest"] if self.rnd.random() < 0.6 else [])
        items = items[:len(slots)]
        self.rnd.shuffle(items)
        for x, item in zip(slots, items):
            if item == "bed":
                self.bed(x, 2, z0 + 1, self.rnd.choice(colors))
            elif item == "work":
                self.workstation(x, 2, z0 + 1)
            else:
                self.put(x, 2, z0 + 1, S("chest", facing="south", type="single", waterlogged="false"),
                         {"id": "minecraft:chest", "LootTable": "minecraft:chests/village/village_plains_house"})

    # ---------------- 건물 ----------------
    def giwa_house(self, x0, z0, w, d):
        x1, z1 = x0 + w - 1, z0 + d - 1
        self.fill(x0 - 1, 1, z0 - 1, x1 + 1, 1, z1 + 2, S("stone_bricks"))
        self.fill(x0 + 1, 1, z0 + 1, x1 - 1, 1, z1 - 1, S("spruce_planks"))
        self.fill(x0, 1, z1 + 1, x1, 1, z1 + 1, slab("spruce", "top"))
        for x in range(x0, x1 + 1):
            self.put(x, 1, z1 + 2, stairs("stone_brick", "north"))
        for y in (2, 3, 4):
            for x in range(x0, x1 + 1):
                self.put(x, y, z0, S("calcite")); self.put(x, y, z1, S("calcite"))
            for z in range(z0, z1 + 1):
                self.put(x0, y, z, S("calcite")); self.put(x1, y, z, S("calcite"))
        self.fill(x0 + 1, 2, z0 + 1, x1 - 1, 4, z1 - 1, AIR)
        for x in range(x0, x1 + 1, 2):
            for y in (2, 3, 4):
                self.put(x, y, z0, log("stripped_spruce_log")); self.put(x, y, z1, log("stripped_spruce_log"))
                if x in (x0, x1) or (x - x0) % 4 == 0:
                    self.put(x, y, z1 + 1, log("stripped_spruce_log"))
        for z in (z0, z1):
            for y in (2, 3, 4):
                self.put(x0, y, z, log("stripped_spruce_log")); self.put(x1, y, z, log("stripped_spruce_log"))
        for x in range(x0, x1 + 1):
            for z in (z0, z1, z1 + 1):
                self.put(x, 5, z, log("stripped_spruce_log", "x"))
        for z in range(z0, z1 + 2):
            self.put(x0, 5, z, log("stripped_spruce_log", "z")); self.put(x1, 5, z, log("stripped_spruce_log", "z"))
        mid = (x0 + x1) // 2
        if (mid - x0) % 2 == 0:
            mid += 1
        for x in range(x0 + 1, x1):
            if self.get(x, 2, z1) == "minecraft:calcite":
                if x == mid:
                    self.door(x, z1, 2, "south", "birch")
                else:
                    self.window(x, 3, z1, "south", "birch", "calcite"); self.window(x, 2, z1, "south", "birch", "calcite")
        for x in range(x0 + 2, x1 - 1, 3):
            if self.get(x, 3, z0) == "minecraft:calcite":
                self.window(x, 3, z0, "north", "birch", "calcite")
        self.hip_roof(x0 - 2, z0 - 2, x1 + 2, z1 + 3, 6)
        self.furnish(x0, z0, x1, z1, mid, n_beds=min(3, (w - 3) // 3), colors=["red", "white", "light_blue"])
        # 지붕 아래 등롱 (긴 집은 두 개)
        zc = (z0 + z1) // 2
        if w >= 12:
            self.hang_lantern(x0 + w // 4, zc); self.hang_lantern(x1 - w // 4, zc)
        else:
            self.hang_lantern((x0 + x1) // 2, zc)
        # 툇마루 처마 아래 등롱 두 개 (기둥·화분 자리를 피해서)
        hung = 0
        for x in [x0 + 2, x1 - 2, x0 + 3, x1 - 3]:
            if hung >= 2:
                break
            # 기둥 자리는 피하고 (창 다락문은 벽에 붙어 있어 괜찮다)
            if self.get(x, 4, z1 + 1) == "minecraft:air" and "log" not in self.get(x, 2, z1 + 1) and self.get(x, 5, z1 + 1) != "minecraft:air":
                self.put(x, 4, z1 + 1, S("lantern", hanging="true", waterlogged="false"))
                self.lanterns.append((x, 4, z1 + 1))
                hung += 1
        # 툇마루 화분
        for x in (x0 + 1, x1 - 1):
            if self.rnd.random() < 0.6:
                self.put(x, 2, z1 + 1, S(self.rnd.choice(["potted_red_tulip", "potted_azure_bluet", "potted_cornflower", "potted_azalea_bush"])))
        return mid, z1 + 3

    def choga_house(self, x0, z0, w, d):
        x1, z1 = x0 + w - 1, z0 + d - 1
        self.fill(x0 - 1, 1, z0 - 1, x1 + 1, 1, z1 + 1, S("cobblestone"))
        self.fill(x0 + 1, 1, z0 + 1, x1 - 1, 1, z1 - 1, S("oak_planks"))
        wall = self.rnd.choice(["packed_mud", "mud_bricks", "packed_mud"])
        for y in (2, 3):
            for x in range(x0, x1 + 1):
                self.put(x, y, z0, S(wall)); self.put(x, y, z1, S(wall))
            for z in range(z0, z1 + 1):
                self.put(x0, y, z, S(wall)); self.put(x1, y, z, S(wall))
        self.fill(x0 + 1, 2, z0 + 1, x1 - 1, 3, z1 - 1, AIR)
        for (x, z) in ((x0, z0), (x1, z0), (x0, z1), (x1, z1)):
            for y in (2, 3, 4):
                self.put(x, y, z, log("stripped_oak_log"))
        for x in range(x0, x1 + 1):
            self.put(x, 4, z0, log("stripped_oak_log", "x")); self.put(x, 4, z1, log("stripped_oak_log", "x"))
        for z in range(z0, z1 + 1):
            self.put(x0, 4, z, log("stripped_oak_log", "z")); self.put(x1, 4, z, log("stripped_oak_log", "z"))
        mid = (x0 + x1) // 2
        self.door(mid, z1, 2, "south", "oak")
        if mid != x0 + 1: self.window(x0 + 1, 3, z1, "south", "oak", wall)
        if mid != x1 - 1: self.window(x1 - 1, 3, z1, "south", "oak", wall)
        self.window(x0, 3, (z0 + z1) // 2, "west", "oak", wall); self.window(x1, 3, (z0 + z1) // 2, "east", "oak", wall)
        self.thatch_roof(x0 - 1, z0 - 1, x1 + 1, z1 + 1, 5)
        self.furnish(x0, z0, x1, z1, mid, n_beds=1 if w <= 5 else self.rnd.choice([1, 2]), colors=["brown", "yellow", "green", "orange"])
        self.hang_lantern(mid, (z0 + z1) // 2)
        return mid, z1 + 2

    def smithy(self, x0, z0):
        x1, z1 = x0 + 5, z0 + 6
        self.fill(x0, 1, z0, x1, 1, z1, S("cobblestone"))
        for (x, z) in ((x0, z0), (x1, z0), (x0, z1), (x1, z1)):
            for y in (2, 3, 4):
                self.put(x, y, z, log("stripped_spruce_log"))
        self.fill(x0 + 1, 2, z0, x1 - 1, 3, z0, S("stone_bricks"))
        self.workstation(x0 + 2, 2, z0 + 1, "blast_furnace")
        self.workstation(x0 + 3, 2, z0 + 1, "smithing_table")
        self.put(x0 + 1, 2, z1 - 2, S("anvil", facing="east"))
        self.workstation(x1 - 1, 2, z1 - 2, "grindstone")
        self.put(x1 - 1, 2, z0 + 1, S("lava_cauldron"))
        self.hip_roof(x0 - 1, z0 - 1, x1 + 1, z1 + 1, 5)
        self.hang_lantern((x0 + x1) // 2, (z0 + z1) // 2 + 1)
        return (x0 + x1) // 2, z1 + 1

    def shed(self, x0, z0):
        x1, z1 = x0 + 5, z0 + 5
        for (x, z) in ((x0, z0), (x1, z0), (x0, z1), (x1, z1)):
            for y in (1, 2, 3):
                self.put(x, y, z, log("stripped_oak_log"))
        self.fill(x0 + 1, 1, z0, x1 - 1, 1, z0, S("hay_block", axis="x"))
        self.put(x0 + 1, 1, z0 + 1, S("hay_block", axis="z"))
        self.put(x1 - 1, 1, z1 - 1, S("water_cauldron", level="3"))
        self.thatch_roof(x0 - 1, z0 - 1, x1 + 1, z1 + 1, 4)
        self.hang_lantern((x0 + x1) // 2, (z0 + z1) // 2)
        for _ in range(self.rnd.randint(1, 3)):
            self.animal("cow", x0 + self.rnd.randint(2, 3), z0 + self.rnd.randint(2, 4))
        return (x0 + x1) // 2, z1 + 1

    def pavilion_pond(self, x0, z0):
        # 정자 (x0..x0+4) + 동쪽 연못
        x1, z1 = x0 + 4, z0 + 4
        self.fill(x0, 1, z0, x1, 1, z1, S("stone_bricks"))
        self.fill(x0, 2, z0, x1, 2, z1, slab("spruce"))
        for (x, z) in ((x0, z0), (x1, z0), (x0, z1), (x1, z1)):
            for y in (2, 3, 4, 5):
                self.put(x, y, z, log("stripped_spruce_log"))
        for x in range(x0, x1 + 1):
            self.put(x, 6, z0, log("stripped_spruce_log", "x")); self.put(x, 6, z1, log("stripped_spruce_log", "x"))
        for z in range(z0, z1 + 1):
            self.put(x0, 6, z, log("stripped_spruce_log", "z")); self.put(x1, 6, z, log("stripped_spruce_log", "z"))
        self.put((x0 + x1) // 2, 1, z1 + 1, stairs("stone_brick", "north"))
        self.hip_roof(x0 - 1, z0 - 1, x1 + 1, z1 + 1, 7)
        self.hang_lantern((x0 + x1) // 2, (z0 + z1) // 2, 3)
        cx, cz, r = x1 + 6, z0 + 2, self.rnd.choice([3.2, 3.6, 4.0])
        for x in range(cx - 5, cx + 6):
            for z in range(cz - 5, cz + 6):
                dd = (x - cx) ** 2 + (z - cz) ** 2
                if dd <= r * r:
                    self.put(x, 0, z, S("water", level="0"))
                    if self.rnd.random() < 0.08:
                        self.put(x, 1, z, S("lily_pad"))
                elif dd <= (r + 1.3) ** 2:
                    self.put(x, 0, z, S(self.rnd.choice(["stone", "mossy_cobblestone", "cobblestone"])))
        return (x0 + x1) // 2, z1 + 2

    def farm(self, x0, z0, w, d):
        crops = self.rnd.sample(["wheat", "carrots", "potatoes", "beetroots"], k=self.rnd.randint(1, 3))
        wz = z0 + d // 2
        for x in range(x0, x0 + w):
            for z in range(z0, z0 + d):
                if z == wz:
                    self.put(x, 0, z, S("water", level="0"))
                else:
                    self.put(x, 0, z, S("farmland", moisture="7"))
                    crop = crops[(x - x0) * len(crops) // w]
                    age = str(self.rnd.randint(1, 3)) if crop == "beetroots" else str(self.rnd.randint(2, 7))
                    self.put(x, 1, z, S(crop, age=age))
        for x in range(x0 - 1, x0 + w + 1):
            self.put(x, 0, z0 - 1, S("dirt_path")); self.put(x, 0, z0 + d, S("dirt_path"))
        self.workstation(x0 + w, 1, wz, "composter")
        if self.rnd.random() < 0.7:
            self.put(x0 - 1, 1, z0 + d - 1, S("hay_block", axis="y"))
        return x0 + w // 2, z0 + d

    def jangdokdae(self, x0, z0):
        self.fill(x0, 1, z0, x0 + 4, 1, z0 + 3, S("stone_bricks"))
        for x in range(x0, x0 + 5):
            for z in range(z0, z0 + 4):
                if self.rnd.random() < 0.7:
                    self.put(x, 2, z, S("decorated_pot", cracked="false", facing="south", waterlogged="false"))
        return None

    def tree(self, x, z):
        kind = self.rnd.choice(["oak", "oak", "birch", "cherry"])
        h = self.rnd.randint(4, 6)
        for y in range(1, h + 1):
            self.put(x, y, z, log(kind + "_log"))
        for dy in range(h - 2, h + 2):
            r = 2 if dy < h + 1 else 1
            for dx in range(-r, r + 1):
                for dz in range(-r, r + 1):
                    if (abs(dx) + abs(dz) <= r + 1 and (dx, dz) != (0, 0)) or dy >= h:
                        if self.get(x + dx, dy, z + dz) == "minecraft:air" and self.rnd.random() > 0.08:
                            self.put(x + dx, dy, z + dz, LEAVES(kind))

    # ---------------- 엔티티 ----------------
    def _entity(self, px, py, pz, tag):
        tag["Pos"] = List(TAG_DOUBLE, [Double(px), Double(py), Double(pz)])
        tag.setdefault("Rotation", List(TAG_FLOAT, [Float(self.rnd.uniform(0, 360)), Float(0.0)]))
        self.entities.append((px, py, pz, tag))

    def animal(self, kind, x, z):
        self._entity(x + 0.5, 1.0, z + 0.5, {"id": "minecraft:" + kind})

    def villager(self, x, z):
        self._entity(x + 0.5, 1.0, z + 0.5, {
            "id": "minecraft:villager",
            "VillagerData": {"profession": "minecraft:none", "level": Int(1), "type": "animalfolklore:hanok"}})

    def haetae(self, cx, cz, yaw):
        for x in (cx, cx + 1):
            for z in (cz, cz + 1):
                self.put(x, 1, z, S("chiseled_stone_bricks") if (x + z) % 2 == 0 else S("stone_bricks"))
        self._entity(cx + 1.0, 2.0, cz + 1.0, {
            "id": "animalfolklore:haetae", "Statue": Byte(1), "PersistenceRequired": Byte(1),
            "Rotation": List(TAG_FLOAT, [Float(yaw), Float(0.0)])})

    # ---------------- 길 ----------------
    def path_cell(self, x, z):
        if self.get(x, 1, z) == "minecraft:air" and self.get(x, 0, z) in ("minecraft:packed_mud", "minecraft:grass_block"):
            self.put(x, 0, z, S("dirt_path") if self.rnd.random() > 0.12 else S("gravel"))

    def connect(self, x, z):
        """문 앞 (x, z)에서 남북 큰길까지 길을 낸다: 남쪽으로 한 칸 뒤 큰길 쪽으로 가로질러."""
        for zz in range(z, min(z + 2, self.SZ - 5)):
            self.path_cell(x, zz)
        zz = min(z + 1, self.SZ - 6)
        step = 1 if x < self.gx else -1
        xx = x
        while abs(xx - self.gx) > 1:
            self.path_cell(xx, zz)
            xx += step

    # ---------------- 마을 전체 ----------------
    def build(self, size_class):
        rnd, SX, SZ, gx, cz = self.rnd, self.SX, self.SZ, self.gx, self.cz
        # 지면
        for x in range(SX):
            for z in range(SZ):
                self.put(x, 0, z, S("packed_mud") if self.inside(x, z) else S("grass_block", snowy="false"))
        # 돌담 (2칸)
        mix = [("cobblestone", .55), ("mossy_cobblestone", .3), ("stone", .15)]
        def wall_block():
            r, acc = rnd.random(), 0
            for n, p in mix:
                acc += p
                if r <= acc: return S(n)
            return S("cobblestone")
        for x in range(3, SX - 3):
            for z in (3, SZ - 4):
                self.put(x, 0, z, S("cobblestone")); self.put(x, 1, z, wall_block()); self.put(x, 2, z, wall_block())
        for z in range(3, SZ - 3):
            for x in (3, SX - 4):
                self.put(x, 0, z, S("cobblestone")); self.put(x, 1, z, wall_block()); self.put(x, 2, z, wall_block())
        # 큰길·대문·해태
        for x in range(gx - 1, gx + 2):
            for z in range(0, SZ):
                self.put(x, 0, z, S("dirt_path") if rnd.random() > .12 else S("gravel"))
        self.reserve(gx - 1, 0, gx + 1, SZ - 1)
        for zw, outward in ((3, -1), (SZ - 4, 1)):
            self.fill(gx - 1, 1, zw, gx + 1, 4, zw, AIR)
            for x in (gx - 2, gx + 2):
                for y in range(1, 5):
                    self.put(x, y, zw, log("stripped_spruce_log"))
            for x in range(gx - 2, gx + 3):
                self.put(x, 5, zw, log("stripped_spruce_log", "x"))
            for x in range(gx - 3, gx + 4):
                self.put(x, 6, zw - 1, stairs(GIWA, "south")); self.put(x, 6, zw + 1, stairs(GIWA, "north"))
                self.put(x, 6, zw, S(GIWA + "s")); self.put(x, 7, zw, slab(GIWA))
            self.put(gx - 3, 7, zw, stairs(GIWA, "east")); self.put(gx + 3, 7, zw, stairs(GIWA, "west"))
            self.hang_lantern(gx, zw)
            self.reserve(gx - 3, zw, gx + 3, zw + 1) if outward < 0 else self.reserve(gx - 3, zw - 1, gx + 3, zw)
        if size_class in ("medium", "large"):
            self.haetae(gx - 5, SZ - 2, 0.0); self.haetae(gx + 4, SZ - 2, 0.0)     # 남문: 남쪽을 봄
        if size_class == "large":
            self.haetae(gx - 5, 0, 180.0); self.haetae(gx + 4, 0, 180.0)          # 북문: 북쪽을 봄
        # 동서 큰길과 동문·서문 (사방으로 드나든다)
        for x in range(0, SX):
            for z in range(cz - 1, cz + 2):
                self.put(x, 0, z, S("dirt_path") if rnd.random() > .12 else S("gravel"))
        self.reserve(0, cz - 1, SX - 1, cz + 1)
        for xw, outward in ((3, -1), (SX - 4, 1)):
            self.fill(xw, 1, cz - 1, xw, 4, cz + 1, AIR)
            for z in (cz - 2, cz + 2):
                for y in range(1, 5):
                    self.put(xw, y, z, log("stripped_spruce_log"))
            for z in range(cz - 2, cz + 3):
                self.put(xw, 5, z, log("stripped_spruce_log", "z"))
            for z in range(cz - 3, cz + 4):
                self.put(xw - 1, 6, z, stairs(GIWA, "east")); self.put(xw + 1, 6, z, stairs(GIWA, "west"))
                self.put(xw, 6, z, S(GIWA + "s")); self.put(xw, 7, z, slab(GIWA))
            self.put(xw, 7, cz - 3, stairs(GIWA, "south")); self.put(xw, 7, cz + 3, stairs(GIWA, "north"))
            self.hang_lantern(xw, cz)
            self.reserve(xw, cz - 3, xw + 1, cz + 3) if outward < 0 else self.reserve(xw - 1, cz - 3, xw, cz + 3)
        # 마당: 우물 + 종
        self.fill(gx - 2, 1, cz - 2, gx + 2, 1, cz + 2, S("cobblestone"))
        self.fill(gx - 1, 0, cz - 1, gx + 1, 1, cz + 1, S("water", level="0"))
        for (x, z) in ((gx - 2, cz - 2), (gx + 2, cz - 2), (gx - 2, cz + 2), (gx + 2, cz + 2)):
            for y in (2, 3):
                self.put(x, y, z, log("stripped_spruce_log"))
        self.fill(gx - 2, 4, cz - 2, gx + 2, 4, cz + 2, slab(GIWA))
        self.put(gx, 5, cz, slab(GIWA))
        self.put(gx + 3, 1, cz - 3, S("bell", attachment="floor", facing="north", powered="false"))
        self.reserve(gx - 2, cz - 3, gx + 3, cz + 2)

        # 건물 목록 (크기별)
        area = self.iw * self.id
        plan = []
        if size_class == "large":
            plan += [("giwa", (rnd.randint(13, 15), 6))] * rnd.randint(1, 2)
            plan += [("smithy", None), ("pavilion", None), ("shed", None)]
            plan += [("farm", (rnd.randint(9, 12), rnd.choice([7, 9])))] * rnd.randint(2, 3)
        elif size_class == "medium":
            plan += [("giwa", (rnd.randint(11, 13), rnd.choice([5, 6])))]
            plan += [("smithy", None)] if rnd.random() < 0.8 else []
            plan += [("pavilion", None)] if rnd.random() < 0.5 else []
            plan += [("shed", None)] if rnd.random() < 0.7 else []
            plan += [("farm", (rnd.randint(8, 11), 7))] * rnd.randint(1, 2)
        else:
            plan += [("giwa", (rnd.choice([9, 11]), 5))] if rnd.random() < 0.5 else []
            plan += [("smithy", None)] if rnd.random() < 0.4 else []
            plan += [("shed", None)] if rnd.random() < 0.5 else []
            plan += [("farm", (rnd.randint(7, 9), 7))]
        n_choga = {"small": rnd.randint(3, 4), "medium": rnd.randint(4, 6), "large": rnd.randint(6, 8)}[size_class]
        plan += [("choga", (rnd.choice([5, 7, 7]), rnd.choice([5, 6])))] * n_choga
        plan += [("jang", None)] * rnd.randint(1, 2)

        # 큰 것부터 자리 잡기
        def footprint(kind, dims):
            if kind == "giwa":   w, d = dims; return w + 4, d + 6, (2, 2)
            if kind == "choga":  w, d = dims; return w + 2, d + 3, (1, 1)
            if kind == "smithy": return 8, 10, (1, 1)
            if kind == "shed":   return 8, 9, (1, 1)
            if kind == "pavilion": return 17, 11, (1, 2)
            if kind == "farm":   w, d = dims; return w + 2, d + 2, (1, 1)
            if kind == "jang":   return 5, 4, (0, 0)
        # 집이 먼저: 기와집 → 초가집 → 대장간·외양간·정자 → 텃밭 → 장독대
        prio = {"giwa": 0, "choga": 1, "smithy": 2, "shed": 3, "pavilion": 4, "farm": 5, "jang": 6}
        if size_class == "large":
            prio["pavilion"] = 0.5   # 큰 마을에는 연못 정자를 꼭 넣는다
        plan.sort(key=lambda p: (prio[p[0]], -footprint(*p)[0] * footprint(*p)[1]))
        doors = []
        for kind, dims in plan:
            fw, fd, (ox, oz) = footprint(kind, dims)
            spot = self.find_spot(fw, fd)
            while not spot and kind == "farm" and dims[0] > 5:
                dims = (dims[0] - 2, 5)                       # 텃밭은 작게라도 넣는다
                fw, fd, (ox, oz) = footprint(kind, dims)
                spot = self.find_spot(fw, fd)
            if not spot and kind == "choga" and dims != (5, 5):
                dims = (5, 5)                                  # 초가집도 작은 집으로 다시 시도
                fw, fd, (ox, oz) = footprint(kind, dims)
                spot = self.find_spot(fw, fd)
            if not spot:
                continue
            x0, z0 = spot[0] + ox, spot[1] + oz
            if kind == "giwa":     door = self.giwa_house(x0, z0, *dims)
            elif kind == "choga":  door = self.choga_house(x0, z0, *dims)
            elif kind == "smithy": door = self.smithy(x0, z0)
            elif kind == "shed":   door = self.shed(x0, z0)
            elif kind == "pavilion": door = self.pavilion_pond(x0, z0)
            elif kind == "farm":   door = self.farm(x0, z0, *dims)
            else:                  door = self.jangdokdae(x0, z0)
            self.buildings.append(kind)
            if door:
                doors.append(door)
        for (x, z) in doors:
            self.connect(x, z)

        # 나무·등롱 기둥·이끼·꽃
        for _ in range(rnd.randint(2, 3 + area // 600)):
            spot = self.find_spot(5, 5, tries=60)
            if spot:
                self.tree(spot[0] + 2, spot[1] + 2)
        for z in range(8, SZ - 8, rnd.choice([7, 8, 9])):
            for x in (gx - 3, gx + 3):
                if self.get(x, 1, z) == "minecraft:air" and self.get(x, 0, z) == "minecraft:packed_mud" and abs(z - cz) > 3:
                    self.lantern_post(x, z)
        phase = rnd.uniform(0, 6.28)
        for x in range(4, SX - 4):
            for z in range(4, SZ - 4):
                if self.get(x, 0, z) == "minecraft:packed_mud" and self.get(x, 1, z) == "minecraft:air":
                    n = math.sin(x * .55 + phase) + math.cos(z * .47 - phase) + math.sin((x + z) * .31)
                    if n > 1.1 or rnd.random() < .04:
                        self.put(x, 1, z, S("moss_carpet"))
        # 닭 몇 마리
        for _ in range(rnd.randint(2, 4)):
            for _t in range(30):
                x, z = rnd.randint(6, SX - 7), rnd.randint(6, SZ - 7)
                if self.get(x, 1, z) in ("minecraft:air", "minecraft:moss_carpet") and self.get(x, 0, z) in ("minecraft:packed_mud", "minecraft:dirt_path"):
                    self.animal("chicken", x, z); break
        # 주민: 침대 수만큼 (최대 12)
        placed = 0
        for _t in range(400):
            if placed >= min(self.beds, 12):
                break
            x, z = rnd.randint(6, SX - 7), rnd.randint(6, SZ - 7)
            if self.get(x, 1, z) in ("minecraft:air", "minecraft:moss_carpet") and self.get(x, 2, z) == "minecraft:air" \
                    and self.get(x, 0, z) in ("minecraft:packed_mud", "minecraft:dirt_path", "minecraft:gravel"):
                self.villager(x, z); placed += 1
        self.villagers = placed

    def is_void(self, x, z):
        """담장 바깥 여백: 템플릿에 넣지 않아 자연 지형을 그대로 둔다. 대문 앞(해태 석단·진입로)만 예외."""
        outside = x < 3 or x > self.SX - 4 or z < 3 or z > self.SZ - 4
        gate_front = (abs(x - self.gx) <= 6 and (z < 3 or z > self.SZ - 4)) or (abs(z - self.cz) <= 2 and (x < 3 or x > self.SX - 4))
        return outside and not gate_front

    # ---------------- 저장 ----------------
    def export(self, path):
        palette, idx, blist = [], {}, []
        for x in range(self.SX):
            for y in range(SY):
                for z in range(self.SZ):
                    if self.is_void(x, z):
                        continue
                    name, props, tag = self.blocks.get((x, y, z), ("minecraft:air", (), None))
                    key = (name, props)
                    if key not in idx:
                        idx[key] = len(palette)
                        e = {"Name": name}
                        if props: e["Properties"] = dict(props)
                        palette.append(e)
                    b = {"pos": List(TAG_INT, [Int(x), Int(y), Int(z)]), "state": Int(idx[key])}
                    if tag: b["nbt"] = tag
                    blist.append(b)
        ents = List(TAG_COMPOUND, [{
            "pos": List(TAG_DOUBLE, [Double(px), Double(py), Double(pz)]),
            "blockPos": List(TAG_INT, [Int(int(math.floor(px))), Int(int(math.floor(py))), Int(int(math.floor(pz)))]),
            "nbt": tag} for (px, py, pz, tag) in self.entities])
        nbt.save(path, {"DataVersion": Int(DATA_VERSION),
                        "size": List(TAG_INT, [Int(self.SX), Int(SY), Int(self.SZ)]),
                        "palette": List(TAG_COMPOUND, palette), "blocks": List(TAG_COMPOUND, blist), "entities": ents})


SIZES = {"small": [(35, 35), (37, 33), (35, 37), (37, 37)],
         "medium": [(45, 45), (43, 47), (47, 43), (45, 49)],
         "large": [(57, 55), (59, 57), (55, 59)]}

if __name__ == "__main__":
    out = sys.argv[1]
    os.makedirs(out, exist_ok=True)
    summary = []
    for cls, dims in SIZES.items():
        for i, (w, d) in enumerate(dims, 1):
            v = Village(seed=zlib.crc32(f"{cls}-{i}-1446".encode()), inner_w=w, inner_d=d)
            v.build(cls)
            name = f"{cls}_{i}"
            v.export(os.path.join(out, name + ".nbt"))
            summary.append({"name": name, "size": [v.SX, v.SZ], "buildings": v.buildings,
                            "beds": v.beds, "villagers": v.villagers, "lanterns": len(v.lanterns)})
            print(name, v.SX, "x", v.SZ, "beds", v.beds, "villagers", v.villagers, v.buildings)
    json.dump(summary, open(os.path.join(out, "summary.json"), "w"), ensure_ascii=False, indent=1)
