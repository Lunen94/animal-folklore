"""기린의 신전 템플릿 생성기 (엔드의 큰 떠 있는 섬).

python3 tools/qilin_temple_gen.py [출력 nbt 경로]   (기본: data/animalfolklore/structure/qilin_temple.nbt)
python3 tools/qilin_temple_gen.py --preview out.png  (위에서 본 그림)

좌표: x(동+), y(위+), z(남+). 가운데 (C, ., C). 섬 윗면 블록 y=TOP, 사람이 서는 칸 y=TOP+1.
  - 엔드 돌 섬 (반지름 약 46, 아래로 뾰족)
  - 가운데 마당 (반지름 24): 오방색 바닥 (가운데 황색 = 기린, 동 청·남 적·서 백·북 흑), 낮은 난간
  - 반지름 17 둘레에 붉은 기둥 16개와 둥근 기와 지붕 (가운데 반지름 13 은 하늘이 뚫려 있다). 기둥은 동서남북 축을 비켜 선다
  - 동서남북 길 (폭 5) 끝 반지름 ALTAR_R 에 제단 단: 제단(animalfolklore:qilin_altar, facing=그 방향) 은 y=TOP+2
템플릿 안 마당·길 위 공기도 넣어 둔다 (엔드의 다른 섬이 겹쳐도 싸움터가 비도록).
"""
import math
import os
import random
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import nbt
from nbt import Int, List, TAG_INT, TAG_COMPOUND

DATA_VERSION = 4671
W = L = 101
C = 50
TOP = 26              # 섬 윗면
H = TOP + 22
ALTAR_R = 42          # QilinAltarBlock.CENTER_DISTANCE 와 같아야 한다
PLAZA_R = 24
RING_R = 17
OPEN_R = 13
GIWA, GIWAS = "animalfolklore:giwa_tile", "animalfolklore:giwa_tiles"
DIRS = {"east": (1, 0), "west": (-1, 0), "south": (0, 1), "north": (0, -1)}
# 방향마다 빛깔: (길 바닥, 길 무늬, 단, 단 테두리, 등)
THEME = {
    "east": ("cyan_terracotta", "lapis_block", "prismarine_bricks", "dark_prismarine", "sea_lantern"),        # 청룡
    "west": ("white_terracotta", "quartz_bricks", "smooth_quartz", "chiseled_quartz_block", "sea_lantern"),   # 백호
    "south": ("red_terracotta", "red_nether_bricks", "red_nether_bricks", "nether_bricks", "shroomlight"),     # 주작
    "north": ("black_terracotta", "polished_blackstone_bricks", "polished_blackstone", "gilded_blackstone", "crying_obsidian"),  # 현무
}


def S(name, **props):
    return ("minecraft:" + name if ":" not in name else name,
            tuple(sorted((k, str(v).lower()) for k, v in props.items())))


AIR = S("air")
stairs = lambda m, f, half="bottom", shape="straight": S(m + "_stairs", facing=f, half=half, shape=shape, waterlogged="false")
slab = lambda m, t="bottom": S(m + "_slab", type=t, waterlogged="false")


class Temple:
    def __init__(self):
        self.rnd = random.Random(1225)
        self.blocks = {}

    def put(self, x, y, z, st):
        if 0 <= x < W and 0 <= y < H and 0 <= z < L:
            self.blocks[(x, y, z)] = st

    def fill(self, x0, y0, z0, x1, y1, z1, st):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for y in range(min(y0, y1), max(y0, y1) + 1):
                for z in range(min(z0, z1), max(z0, z1) + 1):
                    self.put(x, y, z, st)

    # -------------------------------------------------------------- 섬
    def island(self):
        noise = [2.5 * math.sin(a * 3 + 1.3) + 1.5 * math.sin(a * 7 + 0.4) for a in [i * math.pi / 180 for i in range(360)]]
        for x in range(W):
            for z in range(L):
                dx, dz = x - C, z - C
                r = math.hypot(dx, dz)
                a = int(math.degrees(math.atan2(dz, dx))) % 360
                rad = 46 + noise[a]
                # 동서남북 길 끝 제단 단은 늘 섬 위
                on_road = (abs(dx) <= 4 and abs(dz) <= ALTAR_R + 5) or (abs(dz) <= 4 and abs(dx) <= ALTAR_R + 5)
                if r > rad and not on_road:
                    continue
                rr = min(1.0, r / max(rad, ALTAR_R + 5))
                depth = int(2 + 20 * (1 - rr ** 1.6) + self.rnd.random() * 2)
                for y in range(TOP - depth, TOP + 1):
                    self.put(x, y, z, S("end_stone"))
                if r > PLAZA_R + 2 and not on_road and self.rnd.random() < 0.05:
                    self.put(x, TOP, z, S("end_stone_bricks"))

    # -------------------------------------------------------------- 마당
    def plaza(self):
        for x in range(C - PLAZA_R, C + PLAZA_R + 1):
            for z in range(C - PLAZA_R, C + PLAZA_R + 1):
                dx, dz = x - C, z - C
                r = math.hypot(dx, dz)
                if r > PLAZA_R + 0.5:
                    continue
                if r <= 2.5:
                    st = "gold_block" if r <= 1 else "yellow_glazed_terracotta"
                elif r <= 5.5:
                    st = "yellow_concrete" if (int(r * 2) % 2) else "gold_block" if int(math.degrees(math.atan2(dz, dx)) + 360) % 45 < 6 else "yellow_terracotta"
                elif r <= 8.5:
                    # 오방: 동 청 · 남 적 · 서 백 · 북 흑
                    ang = (math.degrees(math.atan2(dz, dx)) + 360) % 360
                    side = "east" if ang < 45 or ang >= 315 else "south" if ang < 135 else "west" if ang < 225 else "north"
                    st = {"east": "blue_concrete", "south": "red_concrete", "west": "white_concrete", "north": "black_concrete"}[side]
                    if r > 7.5:
                        st = "gold_block" if int(ang) % 15 < 3 else "smooth_quartz"
                elif r <= RING_R - 1.5:
                    st = "smooth_quartz" if (int(r) + (1 if int(math.degrees(math.atan2(dz, dx)) + 360) % 30 < 15 else 0)) % 2 else "polished_diorite"
                elif r <= RING_R + 1.5:
                    st = "chiseled_quartz_block"
                else:
                    st = "polished_andesite" if (x + z) % 2 else "smooth_stone"
                self.put(x, TOP, z, S(st))
                for y in range(TOP + 1, H):
                    self.put(x, y, z, AIR)
        # 난간 (길 자리는 비운다)
        for i in range(720):
            a = i * math.pi / 360
            x, z = C + round(math.cos(a) * PLAZA_R), C + round(math.sin(a) * PLAZA_R)
            dx, dz = x - C, z - C
            if abs(dx) <= 2 or abs(dz) <= 2:
                continue
            self.put(x, TOP + 1, z, S("quartz_slab", type="bottom", waterlogged="false") if i % 24 else S("quartz_pillar", axis="y"))
            if i % 24 == 0:
                self.put(x, TOP + 2, z, S("lantern", hanging="false", waterlogged="false"))

    # -------------------------------------------------------------- 기둥과 지붕 (가운데는 하늘)
    def colonnade(self):
        for k in range(16):
            a = math.radians(11.25 + 22.5 * k)
            x, z = C + round(math.cos(a) * RING_R), C + round(math.sin(a) * RING_R)
            self.put(x, TOP, z, S("chiseled_quartz_block"))
            for y in range(TOP + 1, TOP + 10):
                self.put(x, y, z, S("stripped_mangrove_log", axis="y"))
            self.put(x, TOP + 10, z, S("gold_block"))
            self.put(x, TOP + 6, z, S("gold_block"))
        # 지붕: 반지름 OPEN_R+1 ~ RING_R+5 의 둥근 띠, 바깥으로 갈수록 낮아진다
        for x in range(C - RING_R - 6, C + RING_R + 7):
            for z in range(C - RING_R - 6, C + RING_R + 7):
                r = math.hypot(x - C, z - C)
                if r < OPEN_R + 0.5 or r > RING_R + 5.5:
                    continue
                if r < OPEN_R + 1.5:
                    # 하늘 구멍 테: 금빛 대들보 + 단청
                    self.put(x, TOP + 11, z, S("gold_block") if (x + z) % 3 == 0 else S("cyan_terracotta"))
                    self.put(x, TOP + 12, z, slab("smooth_quartz"))
                    continue
                y = TOP + 11 + max(0, int((RING_R + 1 - r) / 2.2))
                if r <= RING_R + 1.5:
                    self.put(x, TOP + 11, z, S("dark_oak_planks"))         # 들보
                self.put(x, y, z, S(GIWAS))
                if r > RING_R + 3.5:
                    self.put(x, y, z, slab(GIWA, "top" if (x + z) % 2 else "bottom"))
        # 들보 아래 단청 띠와 처마 등
        for i in range(360):
            a = math.radians(i)
            x, z = C + round(math.cos(a) * (RING_R + 1)), C + round(math.sin(a) * (RING_R + 1))
            self.put(x, TOP + 10, z, S("red_terracotta") if i % 20 < 10 else S("green_terracotta"))
            if i % 30 == 15:
                xo, zo = C + round(math.cos(a) * (RING_R + 4)), C + round(math.sin(a) * (RING_R + 4))
                self.put(xo, TOP + 10, zo, S("lantern", hanging="true", waterlogged="false"))
        # 동서남북 문: 축 위 처마 아래 현판
        for d, (dx, dz) in DIRS.items():
            x, z = C + dx * (RING_R + 1), C + dz * (RING_R + 1)
            for o in (-1, 0, 1):
                px, pz = (x, z + o) if dx else (x + o, z)
                self.put(px, TOP + 9, pz, S("gold_block") if o == 0 else S(THEME[d][1]))

    # -------------------------------------------------------------- 길과 제단
    def roads(self):
        for d, (dx, dz) in DIRS.items():
            floor, stripe, plat, edge, light = THEME[d]
            for t in range(PLAZA_R - 1, ALTAR_R - 3):
                for w in range(-2, 3):
                    x, z = C + dx * t + (w if dz else 0), C + dz * t + (w if dx else 0)
                    self.put(x, TOP, z, S(stripe if w == 0 or abs(w) == 2 and t % 4 == 0 else floor))
                    for y in range(TOP + 1, H - 6):
                        self.put(x, y, z, AIR)
                if t % 5 == 0:
                    for w in (-3, 3):
                        x, z = C + dx * t + (w if dz else 0), C + dz * t + (w if dx else 0)
                        self.put(x, TOP, z, S("end_stone_bricks"))
                        self.put(x, TOP + 1, z, S("end_stone_brick_wall", east="none", west="none", north="none", south="none", up="true", waterlogged="false"))
                        self.put(x, TOP + 2, z, S(light))
            # 제단 단: 7x7, 한 칸 높이, 테두리 + 네 귀 기둥과 불
            ax, az = C + dx * ALTAR_R, C + dz * ALTAR_R
            for x in range(ax - 3, ax + 4):
                for z in range(az - 3, az + 4):
                    border = abs(x - ax) == 3 or abs(z - az) == 3
                    self.put(x, TOP, z, S("end_stone_bricks"))
                    self.put(x, TOP + 1, z, S(edge if border else plat))
                    for y in range(TOP + 2, H - 6):
                        self.put(x, y, z, AIR)
            for cx, cz in ((ax - 3, az - 3), (ax + 3, az - 3), (ax - 3, az + 3), (ax + 3, az + 3)):
                self.put(cx, TOP + 2, cz, S(edge))
                self.put(cx, TOP + 3, cz, S(edge))
                self.put(cx, TOP + 4, cz, S(light))
            # 단으로 오르는 계단 (마당 쪽)
            back = {"east": "west", "west": "east", "south": "north", "north": "south"}[d]
            for w in range(-2, 3):
                x, z = ax - dx * 3 + (w if dz else 0), az - dz * 3 + (w if dx else 0)
                self.put(x - dx, TOP + 1, z - dz, stairs("end_stone_brick", d))
            # 제단: facing = 방향
            self.put(ax, TOP + 2, az, S("animalfolklore:qilin_altar", facing=d, filled="false"))
            # 제단 뒤 비석 (방향 빛깔)
            for y in range(TOP + 2, TOP + 6):
                self.put(ax + dx * 2, y, az + dz * 2, S(edge))
            self.put(ax + dx * 2, TOP + 6, az + dz * 2, S(light))

    def build(self):
        self.island()
        self.plaza()
        self.colonnade()
        self.roads()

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

    def preview(self, path):
        from PIL import Image
        col = {"end_stone": (220, 222, 160), "end_stone_bricks": (200, 200, 150), "gold_block": (250, 210, 60), "giwa_tiles": (60, 66, 80),
               "giwa_tile_slab": (70, 76, 90), "smooth_quartz": (236, 230, 222), "polished_diorite": (200, 200, 200)}
        img = Image.new("RGB", (W * 4, L * 4), (10, 6, 20))
        top = {}
        for (x, y, z), (name, props) in self.blocks.items():
            if name != "minecraft:air" and y >= top.get((x, z), (-1, None))[0]:
                top[(x, z)] = (y, name)
        for (x, z), (y, name) in top.items():
            n = name.split(":")[1]
            c = col.get(n)
            if c is None:
                h = (sum(map(ord, n)) * 2654435761) & 0xFFFFFF
                c = (h >> 16 & 255, h >> 8 & 255, h & 255)
            k = 0.6 + 0.4 * y / H
            for i in range(4):
                for j in range(4):
                    img.putpixel((x * 4 + i, z * 4 + j), tuple(int(v * k) for v in c))
        img.save(path)


if __name__ == "__main__":
    t = Temple()
    t.build()
    if len(sys.argv) > 2 and sys.argv[1] == "--preview":
        t.preview(sys.argv[2])
        sys.exit(0)
    root = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "data", "animalfolklore", "structure")
    out = sys.argv[1] if len(sys.argv) > 1 else os.path.join(root, "qilin_temple.nbt")
    n, pal = t.export(out)
    print("qilin_temple", W, "x", H, "x", L, "blocks", n, "palette", pal)
