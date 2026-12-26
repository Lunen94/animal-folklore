# 아스피도켈론: 잠든 섬 템플릿, 텍스처, 블록·아이템 모델, 루트, 구조물, 번역.  python3 tools/aspido_gen.py
import json, math, os, random, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import nbt
from nbt import Int, List, TAG_INT, TAG_COMPOUND
from sea_gen import A, D, NS, Tex, mix, wjson, save_item, outline, egg
from sea_mobs_gen import paint

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
rnd = random.Random(1120)


def S(name, **props):
    return ("minecraft:" + name if ":" not in name else name, tuple(sorted((k, str(v).lower()) for k, v in props.items())))


# ------------------------------------------------------------------ 템플릿 (17 x 16 x 17, 심장 8,7,8)
W, H, C, HY = 17, 16, 8, 7
blocks = {}
def put(x, y, z, st):
    if 0 <= x < W and 0 <= y < H and 0 <= z < W:
        blocks[(x, y, z)] = st

for y in range(3, HY + 1):
    r = 4.0 + (y - 3) * 0.9
    for x in range(W):
        for z in range(W):
            d = math.hypot(x - C, z - C)
            if d > r: continue
            if d > r - 1.3:
                st = S("mossy_cobblestone") if rnd.random() < 0.6 else S("tuff")
            else:
                # 등딱지 비늘 무늬
                hx = (x + (z // 3) % 2 * 2) % 4
                st = S("polished_tuff") if hx == 0 or z % 3 == 0 else S("tuff_bricks") if (x + z) % 2 else S("chiseled_tuff")
            if y == HY and d > 5.5:
                st = S("moss_block") if rnd.random() < 0.5 else S("mossy_cobblestone")
            put(x, y, z, st)
put(C, HY, C, S("animalfolklore:sleeping_island_heart"))
# 모래섬
for x in range(W):
    for z in range(W):
        d = math.hypot(x - C, z - C) + rnd.random() * 0.6
        if d <= 6.2:
            put(x, HY + 1, z, S("sand") if rnd.random() > 0.08 else S("gravel"))
        if d <= 4.0:
            put(x, HY + 2, z, S("grass_block", snowy="false") if d < 3.3 else S("sand"))
            if d < 3.3 and rnd.random() < 0.3:
                put(x, HY + 3, z, rnd.choice([S("short_grass"), S("fern"), S("dandelion"), S("short_grass")]))
        elif 5.0 < d <= 6.0 and rnd.random() < 0.12:
            put(x, HY + 2, z, S("dead_bush"))
# 야자수
tx, tz = C + 1, C - 1
for y in range(HY + 3, HY + 8):
    put(tx + (1 if y > HY + 6 else 0), y, tz, S("jungle_log", axis="y"))
top = HY + 8
for dx in range(-3, 4):
    for dz in range(-3, 4):
        if abs(dx) + abs(dz) <= 3 and (dx == 0 or dz == 0 or abs(dx) + abs(dz) <= 2):
            put(tx + 1 + dx, top - (1 if abs(dx) + abs(dz) == 3 else 0), tz + dz, S("jungle_leaves", persistent="true", distance="1", waterlogged="false"))
put(tx + 1, top, tz, S("jungle_leaves", persistent="true", distance="1", waterlogged="false"))
put(tx + 1, top - 1, tz, S("jungle_log", axis="y"))
for (cx, cz) in ((0, 1), (1, 0)):
    put(tx + 1 + cx, top - 2, tz + cz, S("cocoa", age="2", facing="west" if cx else "north"))

palette, idx, blist = [], {}, []
for (x, y, z), (name, props) in sorted(blocks.items()):
    key = (name, props)
    if key not in idx:
        idx[key] = len(palette)
        e = {"Name": name}
        if props: e["Properties"] = dict(props)
        palette.append(e)
    blist.append({"pos": List(TAG_INT, [Int(x), Int(y), Int(z)]), "state": Int(idx[key])})
os.makedirs(os.path.join(D, "structure"), exist_ok=True)
nbt.save(os.path.join(D, "structure", "sleeping_island.nbt"), {"DataVersion": Int(4671), "size": List(TAG_INT, [Int(W), Int(H), Int(W)]),
         "palette": List(TAG_COMPOUND, palette), "blocks": List(TAG_COMPOUND, blist), "entities": List(TAG_COMPOUND, [])})

# ------------------------------------------------------------------ 텍스처 (128x128)
T = Tex(128, 128, 77)
SK, SK_D, SK_L = (96, 112, 70), (62, 74, 44), (140, 150, 96)
MOSS = (70, 120, 50)
def skin(k, x, y, w, h):
    if (x * 7 + y * 13) % 11 == 0: return SK_L
    if (x // 3 + y // 3) % 3 == 0: return SK_D
    if (x * y) % 17 == 0: return MOSS
    return SK
def head(k, x, y, w, h):
    if k == "north" and y == 3 and x in (2, 3, 12, 13): return (230, 200, 60) if x in (2, 13) else (20, 20, 16)
    if k == "north" and y >= h - 2: return (120, 104, 70)
    return skin(k, x, y, w, h)
paint(T, 0, 0, 16, 10, 14, head)
paint(T, 60, 0, 14, 3, 13, lambda k, x, y, w, h: (200, 186, 150) if k == "top" else (120, 104, 70) if y == 0 else SK_D)
paint(T, 0, 26, 30, 4, 12, lambda k, x, y, w, h: SK_L if k == "bottom" else MOSS if (x + y) % 9 == 0 else skin(k, x, y, w, h))
paint(T, 0, 42, 18, 4, 10, lambda k, x, y, w, h: SK_L if k == "bottom" else skin(k, x, y, w, h))
paint(T, 0, 56, 6, 4, 10, skin)
T.img.save(os.path.join(A, "textures", "entity", "aspidochelone.png"))

# 대지거북의 방패: 이끼 낀 둥근 등딱지
T = Tex(16, 16, 9)
for x in range(16):
    for y in range(16):
        d = math.hypot((x - 7.5) / 6.8, (y - 7.5) / 7.2)
        if d <= 1:
            hx = (x + (y // 3) % 2 * 2) % 4
            c = (78, 84, 70) if hx == 0 or y % 3 == 0 else (110, 116, 96)
            if d > 0.8: c = (60, 64, 50)
            if (x * 5 + y * 3) % 7 == 0 or (d > 0.7 and (x + y) % 3 == 0): c = (70, 130, 50)
            T.px(x, y, c, 3)
outline(T, (24, 26, 20)); save_item("earth_turtle_shield", T.img)
save_item("aspidochelone_spawn_egg", egg("aspidochelone", (96, 112, 70), (70, 130, 50), (220, 200, 140)))

# 잠든 섬의 심장 (숨어 있는 블록)
wjson(os.path.join(A, "blockstates", "sleeping_island_heart.json"), {"variants": {"": {"model": f"{NS}:block/sleeping_island_heart"}}})
wjson(os.path.join(A, "models", "block", "sleeping_island_heart.json"), {"parent": "minecraft:block/cube_column",
      "textures": {"end": "minecraft:block/moss_block", "side": "minecraft:block/chiseled_tuff"}})

# ------------------------------------------------------------------ 데이터
wjson(os.path.join(D, "loot_table", "entities", "aspidochelone.json"), {"type": "minecraft:entity", "pools": [
    {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:earth_turtle_shield"}]},
    {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:earth_turtle_carapace", "functions": [   # 현무의 혼 재료 (midboss_gen.py)
        {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 2}},
        {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": 0, "max": 1}}]}]},
    {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "minecraft:turtle_scute",
        "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 4, "max": 8}}]}]},
    {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "minecraft:moss_block",
        "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 6, "max": 12}}]}]}],
    "random_sequence": f"{NS}:entities/aspidochelone"})
wjson(os.path.join(D, "tags", "item", "repairs_earth_turtle_shield.json"), {"values": ["minecraft:turtle_scute", "minecraft:moss_block"]})
wjson(os.path.join(D, "tags", "worldgen", "biome", "has_structure", "sleeping_island.json"),
      {"values": ["minecraft:warm_ocean", "minecraft:lukewarm_ocean", "minecraft:deep_lukewarm_ocean"]})
wjson(os.path.join(D, "worldgen", "structure", "sleeping_island.json"), {"type": f"{NS}:sleeping_island", "biomes": f"#{NS}:has_structure/sleeping_island",
      "step": "surface_structures", "spawn_overrides": {}, "terrain_adaptation": "none"})
wjson(os.path.join(D, "worldgen", "structure_set", "sleeping_islands.json"), {"placement": {"type": "minecraft:random_spread", "salt": 1120017,
      "separation": 12, "spacing": 32}, "structures": [{"structure": f"{NS}:sleeping_island", "weight": 1}]})

ko = {
    "entity.animalfolklore.aspidochelone": "아스피도켈론",
    "item.animalfolklore.aspidochelone_spawn_egg": "아스피도켈론 생성 알",
    "item.animalfolklore.earth_turtle_shield": "대지거북의 방패",
    "block.animalfolklore.sleeping_island_heart": "잠든 섬의 심장",
    "tooltip.animalfolklore.earth_turtle_shield.0": "손에 들고만 있으면 앞쪽 반원(180°)의 공격을 막는다",
    "tooltip.animalfolklore.earth_turtle_shield.1": "한 번 막으면 0.3초 뒤 다시 막는다, 막은 피해만큼 내구도가 준다",
    "tooltip.animalfolklore.earth_turtle_shield.2": "대지거북의 등딱지나 심장, 거북 인갑, 이끼 블록으로 고친다",
    "message.animalfolklore.aspidochelone.stir": "발밑의 섬이 꿈틀거린 것 같다…",
    "message.animalfolklore.aspidochelone.awake": "섬이 숨을 내쉬며 일어선다… 아스피도켈론이다!",
    "message.animalfolklore.aspidochelone.collapse": "바다가 꺼진다!",
}
en = {
    "entity.animalfolklore.aspidochelone": "Aspidochelone",
    "item.animalfolklore.aspidochelone_spawn_egg": "Aspidochelone Spawn Egg",
    "item.animalfolklore.earth_turtle_shield": "Earth Turtle Shield",
    "block.animalfolklore.sleeping_island_heart": "Sleeping Island Heart",
    "tooltip.animalfolklore.earth_turtle_shield.0": "Blocks attacks from the front half (180°) just by being held",
    "tooltip.animalfolklore.earth_turtle_shield.1": "Blocks again after 0.3s; loses durability equal to the damage",
    "tooltip.animalfolklore.earth_turtle_shield.2": "Repair with Earth Turtle Carapace or Hearts, turtle scutes or moss blocks",
    "message.animalfolklore.aspidochelone.stir": "The island under your feet seems to stir...",
    "message.animalfolklore.aspidochelone.awake": "The island breathes out and rises... it is the Aspidochelone!",
    "message.animalfolklore.aspidochelone.collapse": "The sea is collapsing!",
}
for code, dd in (("ko_kr", ko), ("en_us", en)):
    p = os.path.join(A, "lang", f"{code}.json")
    cur = json.load(open(p, encoding="utf-8")); cur.update(dd); wjson(p, cur)
print("aspido ok", len(blist), "blocks")
