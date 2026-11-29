# 칼레우체 (유령선) · 망자 선장 · 유령 선원: 배 설계 + 텍스처 + 아이템 정의 + 루트 + 태그 + 번역
# 실행: python3 tools/caleuche_gen.py  (저장소 루트에서)
import json, math, os, random, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, mix, wjson, save_item, outline, egg
from sea_mobs_gen import paint
import divine_gear_gen as G
import ship_designs as SD

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
TEX = os.path.join(A, "textures")
rnd = random.Random(1835)

# ------------------------------------------------------------------ 배 설계: 범선을 유령선으로
s = SD.galleon()
REMAP = {"minecraft:spruce_planks": "minecraft:pale_oak_planks", "minecraft:white_wool": "minecraft:light_gray_wool",
         "minecraft:red_wool": "minecraft:black_wool", "minecraft:lantern": "minecraft:soul_lantern",
         "minecraft:glass": "minecraft:cyan_stained_glass", "minecraft:spruce_stairs": "minecraft:pale_oak_stairs",
         "minecraft:stripped_spruce_log": "minecraft:stripped_pale_oak_log"}
out = {}
for (x, y, z), (name, props) in s.b.items():
    name = REMAP.get(name, name)
    if name == "minecraft:light_gray_wool":
        r = rnd.random()
        if r < 0.16: continue                              # 찢어진 돛
        if r < 0.40: name = "minecraft:gray_wool"
    out[(x, y, z)] = (name, props)
s.b = out
# 돛대·활대에 거미줄, 뱃전에 넋 등롱
for (x, y, z), (name, props) in list(s.b.items()):
    if name.endswith("pale_oak_log") and rnd.random() < 0.25:
        for dx in (-1, 1):
            if (x + dx, y, z) not in s.b and rnd.random() < 0.5:
                s.put(x + dx, y, z, SD.S("cobweb"))
for z in (-9, -3, 3):
    for x in (-4, 4):
        if (x, 4, z) in s.b and (x, 5, z) not in s.b:
            pass
s.put(0, 3 + 2, -14, SD.S("soul_lantern", hanging="false", waterlogged="false"))   # 뱃머리 등불
os.makedirs(SD.SHIPS, exist_ok=True)
print("caleuche blocks", s.export(os.path.join(SD.SHIPS, "caleuche.nbt"), 2))

# ------------------------------------------------------------------ 망자 텍스처 (유령 64x64, 반투명): GhostModel 과 UV 같게
# 머리 (0,0) · 몸 (16,16) · 팔 (40,16) · 꼬리 세 마디 (0,32) (0,40) (0,48)
def ghost(name, skin, skin_d, glow, cloth, cloth_d, stripes=False, coat=False):
    T = Tex(64, 64, len(name) * 13)

    def al(c, a):
        return (c[0], c[1], c[2], a)

    def head(k, x, y, w, h):
        if k == "north":
            if y in (3, 4) and x in (1, 2, 5, 6): return al(glow, 255)                 # 속이 빈 듯 빛나는 눈
            if y in (2, 5) and x in (1, 2, 5, 6): return al(mix(skin_d, glow, 0.35), 230)   # 눈 둘레 번짐
            if y in (6, 7) and x in (3, 4): return al((14, 30, 50), 235)                # 벌어진 입
            if y >= 6 and x in (2, 5): return al(skin_d, 210)
        if y == 0 or (y < 3 and k in ("east", "west", "south", "top")): return al(mix(skin_d, cloth_d, 0.5), 215)   # 흐트러진 머리칼
        return al(skin if (x * 3 + y * 5) % 7 else skin_d, 225)
    paint(T, 0, 0, 8, 8, 8, head)

    def body(k, x, y, w, h):
        a = 215 - y * 5
        if y >= 10 and x % 2 == 0: return None                                         # 해진 자락
        if (x + y * 2) % 9 == 0: return al(skin_d, a - 60)                              # 해진 구멍으로 비치는 속
        c = cloth if not (stripes and y % 2 == 1) else (196, 214, 222)
        if coat and k == "north" and x in (3, 4) and y % 3 == 1: return al((226, 186, 70), 245)   # 금단추
        if coat and k == "north" and x in (2, 5) and y < 9: return al(cloth_d, a)
        return al(c if (x + y) % 5 else cloth_d, a)
    paint(T, 16, 16, 8, 12, 4, body)

    def arm(k, x, y, w, h):
        if y >= 8:
            if y >= 10 and x % 2 == 1: return None                                      # 흩어지는 손
            return al(skin if (x + y) % 3 else skin_d, 190 - (y - 8) * 25)
        return al(cloth if (x + y) % 4 else cloth_d, 215)
    paint(T, 40, 16, 4, 12, 4, arm)

    def tail(shift, alpha):
        def f(k, x, y, w, h):
            if y == h - 1 and (x + shift) % 2 == 0: return None
            if (x * 5 + y * 3 + shift) % 11 == 0: return None
            c = mix(cloth_d, glow, 0.2 + 0.12 * shift) if (x + y + shift) % 4 else mix(cloth, glow, 0.35)
            return al(c, max(40, alpha - y * 8))
        return f
    paint(T, 0, 32, 7, 4, 4, tail(0, 190))
    paint(T, 0, 40, 6, 4, 3, tail(1, 140))
    paint(T, 0, 48, 4, 4, 2, tail(2, 95))
    T.img.save(os.path.join(TEX, "entity", f"{name}.png"))


ghost("ghost_sailor", (168, 206, 200), (110, 150, 146), (120, 255, 220), (44, 60, 92), (30, 40, 66), stripes=True)
ghost("dead_captain", (176, 214, 210), (116, 156, 150), (150, 255, 235), (24, 28, 56), (14, 16, 36), coat=True)

# ------------------------------------------------------------------ 방어구 · 칼 · 뱃고동
G.SETS["dead_captain"] = dict(base=[(20, 24, 48), (34, 40, 74), (56, 64, 104)], spot=[(226, 186, 70), (120, 255, 220)],
                              trim=[(226, 186, 70), (190, 150, 50), (250, 220, 120)])
G.SETS["ghost_sailor"] = dict(base=[(52, 70, 72), (76, 98, 98), (110, 130, 126)], spot=[(184, 110, 60), (120, 255, 220)],
                              trim=[(184, 110, 60), (150, 90, 50), (210, 140, 80)])
PIECES = {"dead_captain": {"helmet": "hat", "chestplate": "coat", "leggings": "trousers", "boots": "boots"},
          "ghost_sailor": {"helmet": "cap", "chestplate": "shirt", "leggings": "trousers", "boots": "boots"}}
for set_id, names in PIECES.items():
    for piece, n in names.items():
        G.icon(set_id, piece, False).save(os.path.join(TEX, "item", f"{set_id}_{n}.png"))
        wjson(os.path.join(A, "items", f"{set_id}_{n}.json"), {"model": {"type": "minecraft:model", "model": f"{NS}:item/{set_id}_{n}"}})
        wjson(os.path.join(A, "models", "item", f"{set_id}_{n}.json"), {"parent": "minecraft:item/handheld" if False else "minecraft:item/generated",
              "textures": {"layer0": f"{NS}:item/{set_id}_{n}"}})
    G.worn(set_id)
    wjson(os.path.join(A, "equipment", f"{set_id}.json"), {"layers": {"humanoid": [{"texture": f"{NS}:{set_id}"}], "humanoid_leggings": [{"texture": f"{NS}:{set_id}"}]}})

def cutlass(name, blade, edge, guard, grip):
    T = Tex(16, 16, len(name) * 5)
    for i in range(10):                     # 휘어진 넓은 날
        x = 5 + i; y = 10 - i + (1 if 3 <= i <= 7 else 0)
        T.px(x, y, blade, 3); T.px(x, y + 1, blade, 3); T.px(x - 1, y, edge, 3)
    for k in range(-2, 3): T.px(4 + k, 11 + abs(k) // 2 + (1 if k > 0 else 0), guard, 2)   # 바구니 손잡이
    T.px(2, 11, guard, 2); T.px(2, 12, guard, 2)
    for i in range(3): T.px(3 - i, 12 + i, grip, 2)
    outline(T, (18, 18, 24))
    T.img.save(os.path.join(TEX, "item", f"{name}.png"))
    wjson(os.path.join(A, "items", f"{name}.json"), {"model": {"type": "minecraft:model", "model": f"{NS}:item/{name}"}})
    wjson(os.path.join(A, "models", "item", f"{name}.json"), {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{NS}:item/{name}"}})
cutlass("dead_captain_cutlass", (120, 220, 214), (210, 250, 248), (226, 186, 70), (40, 30, 30))
cutlass("ghost_sailor_cutlass", (184, 110, 60), (226, 160, 110), (110, 80, 50), (60, 44, 30))

T = Tex(16, 16, 909)                         # 뱃고동 (소라)
for x in range(16):
    for y in range(16):
        dx, dy = (x - 8) / 6.0, (y - 8) / 4.5
        if dx * dx + dy * dy <= 1 or (x < 4 and abs(y - 8) <= (4 - x) * 0.6 + 1):
            c = (214, 220, 230) if (x + y) % 4 else (150, 200, 210)
            if x > 10 and abs(y - 8) < 2: c = (40, 60, 70)
            T.px(x, y, c, 4)
outline(T, (20, 30, 40)); save_item("caleuche_horn", T.img)
save_item("ghost_sailor_spawn_egg", egg("ghost_sailor", (168, 206, 200), (44, 60, 92), (120, 255, 220)))
save_item("dead_captain_spawn_egg", egg("dead_captain", (24, 28, 56), (226, 186, 70), (150, 255, 235)))

# ------------------------------------------------------------------ 루트
def item(name, lo, hi, weight=1):
    e = {"type": "minecraft:item", "name": name if ":" in name else f"{NS}:{name}", "weight": weight}
    if (lo, hi) != (1, 1):
        e["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]
    return e
def pool(rolls, entries):
    return {"rolls": rolls, "entries": entries}
wjson(os.path.join(D, "loot_table", "ships", "caleuche.json"), {"type": "minecraft:chest", "pools": [
    pool(6, [item("minecraft:iron_ingot", 4, 10, 3), item("minecraft:copper_ingot", 6, 14, 3), item("minecraft:coal", 8, 16, 3),
             item("minecraft:redstone", 6, 14, 2), item("minecraft:lapis_lazuli", 6, 14, 2), item("minecraft:raw_iron", 4, 10, 2),
             item("minecraft:amethyst_shard", 4, 8, 1)]),
    pool(4, [item("minecraft:gold_ingot", 4, 10, 4), item("minecraft:gold_block", 1, 2, 1), item("minecraft:emerald", 3, 8, 3),
             item("minecraft:diamond", 1, 3, 2), item("minecraft:gold_nugget", 10, 30, 3)]),
    pool(5, [item("minecraft:dark_oak_planks", 16, 32, 3), item("minecraft:dark_oak_log", 6, 12, 2), item("minecraft:string", 6, 14, 2),
             item("minecraft:white_wool", 6, 12, 2), item("cannonball", 6, 12, 2), item("minecraft:gunpowder", 6, 12, 2),
             item("ship_cannon", 1, 2, 1), item("minecraft:ender_pearl", 1, 2, 1), item("minecraft:iron_block", 1, 1, 1)]),
    {"rolls": 1, "conditions": [{"condition": "minecraft:random_chance", "chance": 0.1}], "entries": [item("galleon_capsule", 1, 1)]},
    pool(4, [item("mackerel", 2, 5, 2), item("spanish_mackerel", 2, 4, 2), item("tuna", 1, 3, 2), item("prawn", 2, 5, 2),
             item("scallop", 2, 4, 2), item("abalone_meat", 1, 3, 1), item("minecraft:cod", 2, 5, 1), item("minecraft:salmon", 2, 5, 1)])],
    "random_sequence": f"{NS}:ships/caleuche"})
WORN = {"function": "minecraft:set_damage", "damage": {"type": "minecraft:uniform", "min": 0.5, "max": 1.0}}
def crew_loot(name, set_id, cutlass_name, bones):
    names = PIECES[set_id]
    wjson(os.path.join(D, "loot_table", "entities", f"{name}.json"), {"type": "minecraft:entity", "pools": [
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:{set_id}_{n}", "functions": [WORN]} for n in names.values()]},
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:{cutlass_name}", "functions": [WORN]}]},
        {"rolls": 1, "entries": [item("minecraft:bone", bones[0], bones[1])]}],
        "random_sequence": f"{NS}:entities/{name}"})
crew_loot("dead_captain", "dead_captain", "dead_captain_cutlass", (1, 3))
crew_loot("ghost_sailor", "ghost_sailor", "ghost_sailor_cutlass", (0, 2))

def add_tag(path, values):
    p = os.path.join(RES, "data", path)
    cur = json.load(open(p, encoding="utf-8")) if os.path.exists(p) else {"replace": False, "values": []}
    for v in values:
        if v not in cur["values"]: cur["values"].append(v)
    wjson(p, cur)
CREW = [f"{NS}:ghost_sailor", f"{NS}:dead_captain"]
add_tag("minecraft/tags/entity_type/undead.json", CREW)
add_tag("minecraft/tags/entity_type/sensitive_to_smite.json", CREW)
add_tag("minecraft/tags/entity_type/can_breathe_under_water.json", CREW)
add_tag("minecraft/tags/item/swords.json", [f"{NS}:dead_captain_cutlass", f"{NS}:ghost_sailor_cutlass"])
for piece, tag in (("helmet", "head_armor"), ("chestplate", "chest_armor"), ("leggings", "leg_armor"), ("boots", "foot_armor")):
    add_tag(f"minecraft/tags/item/{tag}.json", [f"{NS}:{sid}_{PIECES[sid][piece]}" for sid in PIECES])

# ------------------------------------------------------------------ 번역
ko = {
    "entity.animalfolklore.caleuche": "칼레우체",
    "entity.animalfolklore.ghost_sailor": "유령 선원",
    "entity.animalfolklore.dead_captain": "망자 선장",
    "item.animalfolklore.caleuche_horn": "칼레우체의 뱃고동",
    "item.animalfolklore.ghost_sailor_spawn_egg": "유령 선원 생성 알",
    "item.animalfolklore.dead_captain_spawn_egg": "망자 선장 생성 알",
    "item.animalfolklore.dead_captain_hat": "망자 선장의 삼각모",
    "item.animalfolklore.dead_captain_coat": "망자 선장의 코트",
    "item.animalfolklore.dead_captain_trousers": "망자 선장의 바지",
    "item.animalfolklore.dead_captain_boots": "망자 선장의 장화",
    "item.animalfolklore.dead_captain_cutlass": "망자 선장의 커틀러스",
    "item.animalfolklore.ghost_sailor_cap": "유령 선원의 두건",
    "item.animalfolklore.ghost_sailor_shirt": "유령 선원의 줄무늬 옷",
    "item.animalfolklore.ghost_sailor_trousers": "유령 선원의 바지",
    "item.animalfolklore.ghost_sailor_boots": "유령 선원의 장화",
    "item.animalfolklore.ghost_sailor_cutlass": "유령 선원의 커틀러스",
    "message.animalfolklore.caleuche.appears": "짙은 안개 너머로 불을 환히 밝힌 배가 다가온다… 음악 소리가 들린다. 칼레우체다!",
    "message.animalfolklore.caleuche.grapple": "칼레우체가 갈고리를 던져 배를 묶었다! 망자들이 넘어온다!",
    "message.animalfolklore.caleuche.sunk": "칼레우체가 산산이 부서져 가라앉는다… 실려 있던 보물이 물 위로 떠오른다!",
    "message.animalfolklore.caleuche.fades": "날이 밝자 칼레우체가 안개 속으로 사라졌다…",
    "message.animalfolklore.caleuche.no_sea": "가까이에 칼레우체가 떠오를 바다가 없다",
}
en = {
    "entity.animalfolklore.caleuche": "Caleuche",
    "entity.animalfolklore.ghost_sailor": "Ghost Sailor",
    "entity.animalfolklore.dead_captain": "Dead Captain",
    "item.animalfolklore.caleuche_horn": "Caleuche Horn",
    "item.animalfolklore.ghost_sailor_spawn_egg": "Ghost Sailor Spawn Egg",
    "item.animalfolklore.dead_captain_spawn_egg": "Dead Captain Spawn Egg",
    "item.animalfolklore.dead_captain_hat": "Dead Captain's Tricorne",
    "item.animalfolklore.dead_captain_coat": "Dead Captain's Coat",
    "item.animalfolklore.dead_captain_trousers": "Dead Captain's Trousers",
    "item.animalfolklore.dead_captain_boots": "Dead Captain's Boots",
    "item.animalfolklore.dead_captain_cutlass": "Dead Captain's Cutlass",
    "item.animalfolklore.ghost_sailor_cap": "Ghost Sailor's Bandana",
    "item.animalfolklore.ghost_sailor_shirt": "Ghost Sailor's Striped Shirt",
    "item.animalfolklore.ghost_sailor_trousers": "Ghost Sailor's Trousers",
    "item.animalfolklore.ghost_sailor_boots": "Ghost Sailor's Boots",
    "item.animalfolklore.ghost_sailor_cutlass": "Ghost Sailor's Cutlass",
    "message.animalfolklore.caleuche.appears": "Through the thick fog comes a brightly lit ship... music drifts over the water. The Caleuche!",
    "message.animalfolklore.caleuche.grapple": "The Caleuche hooks onto your ship! The dead are boarding!",
    "message.animalfolklore.caleuche.sunk": "The Caleuche breaks apart and sinks... its treasure floats to the surface!",
    "message.animalfolklore.caleuche.fades": "As day breaks, the Caleuche vanishes into the fog...",
    "message.animalfolklore.caleuche.no_sea": "There is no sea nearby for the Caleuche to rise from",
}
for code, dd in (("ko_kr", ko), ("en_us", en)):
    p = os.path.join(A, "lang", f"{code}.json")
    cur = json.load(open(p, encoding="utf-8")); cur.update(dd); wjson(p, cur)
print("caleuche ok")
