"""배 설계 (캡슐에 든 배) + 캡슐 아이템 그림 + 조합법 + 번역.

python3 tools/ship_designs.py [미리보기.png]

배 기준 좌표: x(오른쪽+), y(위+), z(뒤+). 뱃머리 = 북쪽(-z), 조타륜도 북쪽을 본다. 원점 = 가운데 칸 바닥(용골).
저장 형식은 ShipEntity 저장값과 같다: Palette(블록 상태 목록) / Pos·State(정수 배열) / Helm / Facing / Draft(물에 잠기는 층 수).
"""
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import nbt
from nbt import List, Int, Float, IntArray, TAG_COMPOUND

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
SHIPS = os.path.join(ROOT, "data", "animalfolklore", "ships")


def S(name, **p):
    return ("minecraft:" + name if ":" not in name else name, tuple(sorted((k, str(v).lower()) for k, v in p.items())))


def stairs(m, f, half="bottom"):
    return S(m + "_stairs", facing=f, half=half, shape="straight", waterlogged="false")


def slab(m, t="bottom"):
    return S(m + "_slab", type=t, waterlogged="false")


class Ship:
    def __init__(self):
        self.b = {}
        self.helm = None

    def put(self, x, y, z, st):
        self.b[(x, y, z)] = st

    def get(self, x, y, z):
        return self.b.get((x, y, z))

    def fill(self, x0, y0, z0, x1, y1, z1, st):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for y in range(min(y0, y1), max(y0, y1) + 1):
                for z in range(min(z0, z1), max(z0, z1) + 1):
                    self.put(x, y, z, st)

    def hull(self, zs, half, depth, plank, deck, rim, narrow=1):
        """배 몸통: zs = 뒤에서 앞까지 z 범위, half(z) = 그 자리 반폭, depth 층 (0 = 바닥). 맨 위층이 갑판."""
        for z in zs:
            hw = half(z)
            if hw < 0:
                continue
            for y in range(depth + 1):
                w = max(0, hw - max(0, narrow - y))          # 아래로 갈수록 좁아진다
                for x in range(-w, w + 1):
                    edge = abs(x) == w or y == 0 or half(z - 1) < 0 or half(z + 1) < 0 or abs(x) > half(z - 1) - max(0, narrow - y) or abs(x) > half(z + 1) - max(0, narrow - y)
                    if y == depth:
                        self.put(x, y, z, S(deck) if not edge or abs(x) < w else S(plank))
                    elif edge:
                        self.put(x, y, z, S(plank))
            # 뱃전 난간
            for x in (-hw, hw):
                self.put(x, depth + 1, z, rim)
        # 앞뒤 끝 난간
        for z in (zs[0], zs[-1]):
            for x in range(-half(z), half(z) + 1):
                self.put(x, depth + 1, z, rim)

    def sail(self, x0, x1, y0, y1, z, color="white_wool", stripe=None, bulge=True):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                mid = bulge and (x0 < x < x1) and (y0 < y < y1)
                st = S(stripe) if (stripe and y == (y0 + y1) // 2) else S(color)
                self.put(x, y, z + (1 if mid else 0), st)   # 바람에 부풀어 뒤로 볼록

    def mast(self, z, y0, y1, x=0):
        self.fill(x, y0, z, x, y1, z, S("stripped_spruce_log", axis="y"))

    def set_helm(self, x, y, z):
        self.helm = (x, y, z)
        self.put(x, y, z, S("animalfolklore:ship_helm", facing="north"))

    # ------------------------------------------------------------------
    def export(self, path, draft):
        palette, idx, pos, st = [], {}, [], []
        for (x, y, z), (name, props) in sorted(self.b.items()):
            key = (name, props)
            if key not in idx:
                idx[key] = len(palette)
                e = {"Name": name}
                if props:
                    e["Properties"] = dict(props)
                palette.append(e)
            pos.append(pack(x, y, z))
            st.append(idx[key])
        root = {"Palette": List(TAG_COMPOUND, palette), "Pos": IntArray(pos), "State": IntArray(st),
                "BlockEntities": List(TAG_COMPOUND, []), "Helm": Int(pack(*self.helm)), "Facing": Int(2),
                "ShipYaw": Float(0.0), "Draft": Int(draft), "Count": Int(len(self.b))}
        nbt.save(path, root)
        return len(self.b)


def pack(x, y, z):
    v = ((x + 512) & 1023) << 20 | ((y + 512) & 1023) << 10 | ((z + 512) & 1023)
    return v - (1 << 32) if v >= (1 << 31) else v


# ------------------------------------------------------------------ 돛단배
def sailboat():
    s = Ship()
    half = lambda z: {-4: 0, -3: 1}.get(z, 2 if -2 <= z <= 3 else (1 if z == 4 else -1))
    s.hull(list(range(-4, 5)), half, 1, "spruce_planks", "oak_planks", S("spruce_slab", type="bottom", waterlogged="false"), narrow=1)
    s.mast(-1, 2, 8)
    s.sail(-2, 2, 4, 8, 0)
    s.put(0, 9, -1, S("red_wool"))                       # 깃발
    s.set_helm(0, 2, 3)
    s.put(1, 2, 1, S("barrel", facing="up", open="false"))
    return s


# ------------------------------------------------------------------ 범선
def galleon():
    s = Ship()

    def half(z):
        if z < -12 or z > 12:
            return -1
        return {-12: 0, -11: 1, -10: 2, -9: 3}.get(z, 3 if z >= 10 else 4)
    D = 3
    s.hull(list(range(-12, 13)), half, D, "dark_oak_planks", "spruce_planks", S("dark_oak_fence", north="false", south="false", east="false", west="false", waterlogged="false"), narrow=2)
    # 뱃전 아래 띠
    for z in range(-11, 13):
        hw = half(z)
        for x in (-hw, hw):
            s.put(x, D - 1, z, S("stripped_dark_oak_log", axis="z"))
    # 고물 선루(뒤쪽 높은 갑판, 선장실)
    for z in range(7, 13):
        hw = half(z)
        for x in range(-hw, hw + 1):
            for y in range(D + 1, D + 4):
                wall = abs(x) == hw or z == 12 or z == 7
                if wall:
                    win = (y == D + 2 and (z in (9, 11) or (z == 7 and abs(x) in (1, 2)) or (z == 12 and abs(x) == 1)))
                    s.put(x, y, z, S("glass") if win else S("dark_oak_planks"))
                else:
                    s.b.pop((x, y, z), None)
            s.put(x, D + 4, z, S("spruce_planks"))
            if abs(x) == hw or z == 12:
                s.put(x, D + 5, z, S("dark_oak_fence", north="false", south="false", east="false", west="false", waterlogged="false"))
    s.put(0, D + 1, 7, S("dark_oak_door", facing="north", half="lower", hinge="left", open="false", powered="false"))
    s.put(0, D + 2, 7, S("dark_oak_door", facing="north", half="upper", hinge="left", open="false", powered="false"))
    for z in (8, 10):
        s.put(-2, D + 3, z, S("lantern", hanging="true", waterlogged="false"))
        s.put(2, D + 3, z, S("lantern", hanging="true", waterlogged="false"))
    # 선루 오르는 계단
    # 선루로 오르는 계단 (왼쪽)
    for i, z in enumerate(range(3, 7)):
        for y in range(D + 1, D + 1 + i):
            s.put(-3, y, z, S("spruce_planks"))
        s.put(-3, D + 1 + i, z, stairs("spruce", "south"))
    # 물에서 갑판으로 오르는 발판 (왼쪽 가운데)
    s.put(-5, D - 1, 1, stairs("spruce", "east"))
    s.put(-4, D, 1, stairs("spruce", "east"))
    s.b.pop((-4, D + 1, 1), None)
    # 이물 선루(앞쪽 낮은 갑판)
    for z in range(-10, -6):
        hw = half(z)
        for x in range(-hw, hw + 1):
            s.put(x, D + 1, z, S("spruce_planks"))
            if abs(x) == hw or z == -10:
                s.put(x, D + 2, z, S("dark_oak_fence", north="false", south="false", east="false", west="false", waterlogged="false"))
    # 돛대 셋 + 돛 (흰 돛에 붉은 띠)
    s.mast(-1, D + 1, D + 15)
    s.sail(-4, 4, D + 4, D + 9, 0, stripe="red_wool")
    s.sail(-3, 3, D + 11, D + 14, 0)
    s.put(0, D + 16, -1, S("red_wool"))
    s.mast(-7, D + 2, D + 12)
    s.sail(-3, 3, D + 4, D + 8, -6, stripe="red_wool")
    s.sail(-2, 2, D + 10, D + 11, -6)
    s.mast(9, D + 5, D + 13)
    s.sail(-2, 2, D + 7, D + 11, 10)
    s.put(0, D + 14, 9, S("red_wool"))
    # 가로 활대
    for z, y, w in ((-1, D + 9, 4), (-1, D + 14, 3), (-7, D + 8, 3), (9, D + 11, 2)):
        for x in range(-w, w + 1):
            if x != 0:
                s.put(x, y + 1, z, S("stripped_spruce_log", axis="x"))
    # 이물 기움 돛대
    for i, z in enumerate(range(-13, -16, -1)):
        s.put(0, D + 1 + i, z, S("stripped_spruce_log", axis="z"))
    # 대포 자리(장식), 짐통
    for z in (-4, 0, 4):
        for x in (-3, 3):
            s.put(x, D + 1, z, S("polished_blackstone"))
    for (x, z) in ((-2, 2), (-1, 2), (1, 2), (2, 2)):
        s.put(x, D + 1, z, S("barrel", facing="up", open="false"))
    s.set_helm(0, D + 5, 10)
    return s


# ------------------------------------------------------------------ 거북선
def turtle_ship():
    s = Ship()

    def half(z):
        if z < -11 or z > 11:
            return -1
        return {-11: 2, -10: 3, 10: 3, 11: 2}.get(z, 4)
    D = 2
    s.hull(list(range(-11, 12)), half, D, "dark_oak_planks", "spruce_planks", S("dark_oak_planks"), narrow=1)
    # 벽 (y3~4): 붉은·푸른 단청 띠, 포구, 노
    for z in range(-11, 12):
        hw = half(z)
        for x in (-hw, hw):
            s.put(x, D + 1, z, S("dark_oak_planks"))
            s.put(x, D + 2, z, S("polished_blackstone") if z % 3 == 0 and abs(z) < 10 else (S("red_terracotta") if z % 2 else S("blue_terracotta")))
            if z % 3 == 1 and abs(z) < 9:                     # 노
                s.put(x + (1 if x > 0 else -1), D, z, S("spruce_fence", north="false", south="false", east="false", west="false", waterlogged="false"))
        if z in (-11, 11):
            for x in range(-hw, hw + 1):
                s.put(x, D + 1, z, S("dark_oak_planks"))
                s.put(x, D + 2, z, S("red_terracotta"))
    # 덮개 지붕 (거북 등): 초록·청록 육각 무늬, 쇠꼬챙이
    for z in range(-11, 12):
        hw = half(z)
        for k, y in enumerate((D + 3, D + 4, D + 5)):
            w = hw - k
            for x in range(-w, w + 1):
                if k < 2 and abs(x) < w and not (k == 1 and abs(x) < w):
                    continue
                hexa = ((x + 2 * (z % 2)) % 4 == 0) or (z % 2 == 0 and x % 4 == 2)
                s.put(x, y, z, S("dark_oak_planks") if hexa else (S("green_terracotta") if (x + z) % 3 else S("cyan_terracotta")))
            for x in (-w, w):
                if (z + k) % 2 == 0:
                    s.put(x + (1 if x > 0 else -1) * 0, y + 1, z, S("iron_bars", north="false", south="false", east="false", west="false", waterlogged="false")) if k == 2 else None
        # 지붕 가운데 길과 꼬챙이
        w = hw - 2
        for x in range(-w, w + 1):
            if x == 0:
                s.put(0, D + 5, z, S("spruce_planks"))
            elif (x + z) % 2 == 0:
                s.put(x, D + 6, z, S("iron_bars", north="false", south="false", east="false", west="false", waterlogged="false"))
    # 지붕 안을 비운다 (사람이 들어가 조타한다)
    for z in range(-10, 11):
        for x in range(-half(z) + 1, half(z)):
            for y in (D + 1, D + 2):
                s.b.pop((x, y, z), None)
    # 용머리 (이물)
    R, G = "red_terracotta", "gold_block"
    for (x, y, z, st) in [(0, D + 1, -12, R), (-1, D + 1, -12, R), (1, D + 1, -12, R), (0, D + 2, -12, R), (-1, D + 2, -12, R), (1, D + 2, -12, R),
                          (0, D + 3, -12, R), (0, D + 2, -13, R), (-1, D + 2, -13, "black_terracotta"), (1, D + 2, -13, "black_terracotta"),
                          (0, D + 1, -13, "white_terracotta"), (0, D + 3, -13, R), (0, D + 2, -14, R), (0, D + 1, -14, "white_terracotta"),
                          (-1, D + 3, -12, G), (1, D + 3, -12, G), (-1, D + 4, -11, G), (1, D + 4, -11, G), (0, D + 4, -12, R)]:
        s.put(x, y, z, S(st))
    s.put(-1, D + 2, -12, S("gold_block"))          # 눈
    s.put(1, D + 2, -12, S("gold_block"))
    # 꼬리 (고물)
    s.put(0, D + 2, 12, S(R)); s.put(0, D + 3, 12, S(R)); s.put(0, D + 4, 13, S(R))
    # 돛대 둘 (지붕 위) + 누런 돛
    for z, h, w in ((-4, 9, 3), (4, 7, 2)):
        s.mast(z, D + 6, D + 6 + h)
        s.sail(-w, w, D + 8, D + 5 + h, z + 1, color="yellow_wool", stripe="red_wool")
    # 물에서 오르는 발판과 옆문 (왼쪽 뒤)
    s.put(-5, D - 1, 8, stairs("spruce", "east"))
    s.put(-4, D, 8, stairs("spruce", "east"))
    s.b.pop((-4, D + 1, 8), None); s.b.pop((-4, D + 2, 8), None)
    # 안: 조타륜, 등, 짐통
    s.set_helm(0, D + 1, 7)
    for z in (-6, 0, 5):
        s.put(-2, D + 2, z, S("lantern", hanging="true", waterlogged="false"))
        s.put(2, D + 2, z, S("lantern", hanging="true", waterlogged="false"))
    for (x, z) in ((-3, -8), (3, -8), (-3, 9), (3, 9)):
        s.put(x, D + 1, z, S("barrel", facing="up", open="false"))
    return s


def capsule_textures():
    from sea_gen import Tex, save_item, outline
    def cap(band, name, full=True):
        T = Tex(16, 16, sum(band))
        for x in range(16):
            for y in range(16):
                u = (x - 7.5) / 4.6
                v = (y - 7.5) / 6.6
                if u * u + v * v ** 4 <= 1:
                    top = y < 7
                    c = (236, 236, 240) if top else (210, 210, 218)
                    if 6 <= y <= 8: c = band
                    if top and x in (5, 6) and 2 <= y <= 4: c = (255, 255, 255)
                    T.px(x, y, c, 2)
        for x in range(6, 10):                               # 단추
            T.px(x, 1, (120, 120, 130), 0)
        if full:
            T.px(7, 7, (255, 240, 120), 0); T.px(8, 7, (255, 240, 120), 0)
        outline(T, (50, 50, 60))
        save_item(name, T.img)
    cap((90, 90, 100), "ship_capsule", full=False)
    cap((60, 140, 220), "sailboat_capsule")
    cap((200, 50, 50), "galleon_capsule")
    cap((60, 160, 90), "turtle_ship_capsule")


def data():
    D = os.path.join(ROOT, "data", "animalfolklore")
    A = os.path.join(ROOT, "assets", "animalfolklore")
    def w(p, o):
        os.makedirs(os.path.dirname(p), exist_ok=True)
        json.dump(o, open(p, "w", encoding="utf-8"), indent=2, ensure_ascii=False); open(p, "a").write("\n")
    w(os.path.join(D, "recipe", "ship_capsule.json"), {"type": "minecraft:crafting_shaped", "category": "misc",
        "pattern": [" I ", "IEI", " I "], "key": {"I": "minecraft:iron_ingot", "E": "minecraft:ender_pearl"}, "result": {"id": "animalfolklore:ship_capsule", "count": 1}})
    w(os.path.join(D, "recipe", "sailboat_capsule.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": ["animalfolklore:ship_capsule", "animalfolklore:ship_helm", "#minecraft:planks", "#minecraft:planks", "#minecraft:planks", "#minecraft:planks",
                        "minecraft:white_wool", "minecraft:white_wool", "minecraft:barrel"], "result": {"id": "animalfolklore:sailboat_capsule", "count": 1}})
    w(os.path.join(D, "recipe", "galleon_capsule.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": ["animalfolklore:sailboat_capsule", "#minecraft:logs", "#minecraft:logs", "#minecraft:logs", "minecraft:white_wool", "minecraft:white_wool",
                        "minecraft:red_wool", "minecraft:iron_block", "minecraft:barrel"], "result": {"id": "animalfolklore:galleon_capsule", "count": 1}})
    w(os.path.join(D, "recipe", "turtle_ship_capsule.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": ["animalfolklore:sailboat_capsule", "minecraft:dark_oak_log", "minecraft:dark_oak_log", "minecraft:iron_block", "minecraft:iron_block",
                        "minecraft:green_terracotta", "minecraft:red_terracotta", "minecraft:gold_ingot", "minecraft:iron_bars"], "result": {"id": "animalfolklore:turtle_ship_capsule", "count": 1}})
    ko = {"item.animalfolklore.ship_capsule": "배 캡슐", "item.animalfolklore.sailboat_capsule": "돛단배 캡슐",
          "item.animalfolklore.galleon_capsule": "범선 캡슐", "item.animalfolklore.turtle_ship_capsule": "거북선 캡슐",
          "tooltip.animalfolklore.ship_capsule.empty": "비어 있음",
          "tooltip.animalfolklore.ship_capsule.full": "배가 들어 있음 (블록 %s개)",
          "tooltip.animalfolklore.sailboat_capsule": "작은 돛단배 (조타륜·짐통 하나)",
          "tooltip.animalfolklore.galleon_capsule": "돛대 셋 범선 (선장실·짐통 넷)",
          "tooltip.animalfolklore.turtle_ship_capsule": "덮개에 쇠꼬챙이를 두른 거북선 (조타는 지붕 안에서)",
          "tooltip.animalfolklore.ship_capsule.how_empty": "멈춰 있는 배를 우클릭하면 배를 담는다",
          "tooltip.animalfolklore.ship_capsule.how_full": "물가에서 쓰면 바라보는 쪽 물 위에 배가 나온다",
          "message.animalfolklore.ship.capsule_empty": "빈 캡슐이다. 멈춰 있는 배를 우클릭해서 담자",
          "message.animalfolklore.ship.capsule_no_water": "바라보는 쪽에 물이 없다",
          "message.animalfolklore.ship.capsule_blocked": "배가 나올 자리에 다른 블록이 있다",
          "message.animalfolklore.ship.captured": "펑! 블록 %s개짜리 배를 캡슐에 담았다"}
    en = {"item.animalfolklore.ship_capsule": "Ship Capsule", "item.animalfolklore.sailboat_capsule": "Sailboat Capsule",
          "item.animalfolklore.galleon_capsule": "Galleon Capsule", "item.animalfolklore.turtle_ship_capsule": "Turtle Ship Capsule",
          "tooltip.animalfolklore.ship_capsule.empty": "Empty",
          "tooltip.animalfolklore.ship_capsule.full": "Holds a ship (%s blocks)",
          "tooltip.animalfolklore.sailboat_capsule": "A small sailboat (helm and one barrel)",
          "tooltip.animalfolklore.galleon_capsule": "A three-masted galleon (captain's cabin, four barrels)",
          "tooltip.animalfolklore.turtle_ship_capsule": "A turtle ship with an iron-spiked roof (steer from inside)",
          "tooltip.animalfolklore.ship_capsule.how_empty": "Right-click a stopped ship to store it",
          "tooltip.animalfolklore.ship_capsule.how_full": "Use by the water to release the ship where you look",
          "message.animalfolklore.ship.capsule_empty": "The capsule is empty. Right-click a stopped ship to store it",
          "message.animalfolklore.ship.capsule_no_water": "There is no water where you are looking",
          "message.animalfolklore.ship.capsule_blocked": "Something is in the way of the ship",
          "message.animalfolklore.ship.captured": "Poof! Stored a ship of %s blocks"}
    for code, d in (("ko_kr", ko), ("en_us", en)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8")); cur.update(d); w(p, cur)


def preview(ships, out):
    from PIL import Image, ImageDraw
    import yonggung_preview as P
    P.COL.update({"dark_oak_planks": (66, 43, 20), "spruce_planks": (114, 84, 48), "spruce": (114, 84, 48), "oak_planks": (162, 130, 78),
                  "stripped_spruce_log": (115, 89, 52), "stripped_dark_oak_log": (96, 76, 49), "dark_oak_fence": (66, 43, 20),
                  "spruce_fence": (114, 84, 48), "spruce_slab": (114, 84, 48), "barrel": (134, 100, 58), "polished_blackstone": (54, 49, 57),
                  "green_terracotta": (76, 83, 42), "cyan_terracotta": (86, 91, 91), "blue_terracotta": (74, 59, 91), "black_terracotta": (37, 22, 16),
                  "yellow_wool": (248, 197, 39), "iron_bars": (150, 150, 150), "ship_helm": (200, 150, 60), "dark_oak_door": (66, 43, 20),
                  "red_wool": (160, 39, 34), "white_terracotta": (209, 178, 161)})
    imgs = []
    for name, s in ships:
        bl = {(x + 20, y, 20 - z if False else z + 20): (n, p, None) for (x, y, z), (n, p) in s.b.items() if n != "minecraft:air"}
        class Fake: pass
        f = Fake(); f.blocks = bl
        import yonggung_gen as G
        G.W, G.H, G.L = 41, 26, 41
        P.G.W, P.G.H, P.G.L = 41, 26, 41
        tmp = f"/tmp/ship_{name}.png"
        P.render(f, tmp, 99, 9)
        im = Image.open(tmp)
        im = im.crop(im.convert("L").point(lambda v: 255 if v > 60 else 0).getbbox() or (0, 0, im.width, im.height))
        imgs.append(im)
    W = sum(i.width for i in imgs) + 40 * len(imgs); H = max(i.height for i in imgs) + 20
    canvas = Image.new("RGB", (W, H), (12, 40, 80)); x = 20
    for i in imgs:
        canvas.paste(i, (x, 10)); x += i.width + 40
    canvas.save(out)


if __name__ == "__main__":
    os.makedirs(SHIPS, exist_ok=True)
    ships = [("sailboat", sailboat(), 1), ("galleon", galleon(), 2), ("turtle_ship", turtle_ship(), 1)]
    for name, s, draft in ships:
        print(name, s.export(os.path.join(SHIPS, name + ".nbt"), draft))
    capsule_textures()
    data()
    if len(sys.argv) > 1:
        preview([(n, s) for n, s, _ in ships], sys.argv[1])
