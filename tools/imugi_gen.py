# 이무기 (사방신급) · 신룡 · 이무기 장비 · 신역의 제단: 텍스처 + 아이템/블록 정의 + 조합법 + 루트 + 태그 + 번역
# 실행: python3 tools/imugi_gen.py  (저장소 루트에서)
import colorsys, json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from sea_gen import A, D, NS, Tex, mix, wjson, save_item, outline, egg
from sea_mobs_gen import paint
import divine_gear_gen as G

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
TEX = os.path.join(A, "textures")

# ------------------------------------------------------------------ 이무기 몸 (128x64)
T = Tex(128, 64, 1001)
SC, SC_D, SC_L = (34, 62, 58), (18, 36, 34), (64, 102, 90)
BELLY, BELLY_D = (196, 176, 110), (150, 130, 80)
def scales(k, x, y, w, h):
    if k == "bottom": return BELLY if (y % 3) else BELLY_D
    row = y // 2
    lx = (x + (row % 2) * 2) % 4
    if y % 2 == 1 or lx == 0: return SC_D
    return SC_L if (x * 7 + y * 5) % 13 == 0 else SC
paint(T, 0, 0, 7, 7, 10, scales)
paint(T, 0, 20, 1, 4, 4, lambda k, x, y, w, h: (120, 140, 96) if y == 0 else SC_D)   # 등줄기 돌기 (목은 높게)
paint(T, 0, 44, 1, 11, 2, lambda k, x, y, w, h: (150, 170, 120) if y < 3 else (SC_L if y < 6 else SC_D))   # 머리 뒤 가시 갈기
paint(T, 8, 44, 3, 2, 5, lambda k, x, y, w, h: SC_D if k in ("top", "north") else SC)   # 눈두덩
paint(T, 30, 24, 1, 2, 1, lambda k, x, y, w, h: (236, 232, 214))   # 윗니 송곳니
paint(T, 20, 20, 2, 2, 2, lambda k, x, y, w, h: (150, 140, 110))   # 돋다 만 뿔 혹
paint(T, 30, 20, 1, 1, 1, lambda k, x, y, w, h: (236, 232, 214))   # 독니
paint(T, 0, 30, 3, 3, 8, scales)
def head(k, x, y, w, h):
    if k in ("west", "east") and y in (1, 2) and 2 <= x <= 4:          # 눈 (옆)
        return (226, 180, 40) if x != 3 else (16, 12, 10)
    if k == "bottom": return BELLY
    return scales(k, x, y, w, h)
paint(T, 40, 0, 9, 7, 12, head)
paint(T, 84, 0, 6, 4, 6, lambda k, x, y, w, h: (20, 16, 14) if (k == "north" and y == 1 and x in (1, 4)) else ((130, 34, 44) if k == "bottom" else scales(k, x, y, w, h)))   # 입천장 (벌리면 붉다)
paint(T, 84, 12, 6, 2, 8, lambda k, x, y, w, h: (150, 40, 50) if k == "top" else BELLY)
os.makedirs(os.path.join(TEX, "entity"), exist_ok=True)
T.img.save(os.path.join(TEX, "entity", "imugi.png"))

# ------------------------------------------------------------------ 신룡: 청룡 몸 텍스처를 금빛으로
src = Image.open(os.path.join(TEX, "entity", "azure_dragon.png")).convert("RGBA")
out = Image.new("RGBA", src.size)
for x in range(src.width):
    for y in range(src.height):
        r, g, b, a = src.getpixel((x, y))
        if a == 0:
            out.putpixel((x, y), (0, 0, 0, 0)); continue
        h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
        if 0.45 < h < 0.75 and s > 0.2:      # 푸른 비늘 -> 금빛 비늘
            h = 0.12 + (h - 0.6) * 0.1
            s = min(1.0, s * 0.95 + 0.1)
            v = min(1.0, v * 1.15 + 0.08)
        elif s < 0.15 and v > 0.7:           # 흰 배·갈기 -> 상아빛
            h, s = 0.13, 0.12
        rr, gg, bb = colorsys.hsv_to_rgb(h, s, v)
        out.putpixel((x, y), (int(rr * 255), int(gg * 255), int(bb * 255), a))
out.save(os.path.join(TEX, "entity", "divine_dragon.png"))

# ------------------------------------------------------------------ 재료 · 검 · 방어구
T = Tex(16, 16, 77)
for i in range(11):                      # 휘어진 독니
    x = 5 + int(round(math.sin(i / 10 * 1.3) * 4)); y = 2 + i
    w = max(1, 3 - i // 4)
    for k in range(w):
        T.px(x + k, y, (236, 232, 214) if k < w - 1 or w == 1 else (190, 184, 160), 4)
    if i > 6: T.px(x, y, (110, 170, 60), 6)   # 끝에 맺힌 독
outline(T, (30, 26, 20)); save_item("imugi_fang", T.img)

T = Tex(16, 16, 78)
for x in range(16):
    for y in range(16):
        dx, dy = (x - 7.5) / 6.8, (y - 7.5) / 5.8
        if dx * dx + dy * dy <= 1 and not (x in (1, 14) and y in (4, 11)):
            row = y // 2; lx = (x + (row % 2) * 2) % 4
            c = SC_D if (y % 2 == 1 or lx == 0) else SC
            if abs(y - 7.5) < 1.2: c = BELLY
            T.px(x, y, c, 5)
outline(T, (14, 22, 20)); save_item("imugi_hide", T.img)

T = Tex(16, 16, 79)
for i in range(10):
    x, y = 5 + i, 10 - i
    T.px(x, y, (220, 216, 196), 3); T.px(x - 1, y, (250, 248, 236), 3); T.px(x, y + 1, (160, 156, 130) if i < 9 else (220, 216, 196), 3)
    if i in (3, 6): T.px(x, y, (110, 170, 60), 2)
for k in range(-2, 3): T.px(4 + k, 11 + k, SC_L, 2)
for i in range(3): T.px(3 - i, 12 + i, SC_D, 2)
T.px(4, 11, (226, 180, 40), 0)
outline(T, (20, 18, 24)); save_item("imugi_fang_sword", T.img)

G.SETS["imugi"] = dict(base=[SC_D, SC, SC_L], spot=[(110, 170, 60), (226, 180, 40)], trim=[BELLY, BELLY_D, (226, 180, 40)])
for piece in ("helmet", "chestplate", "leggings", "boots"):
    G.icon("imugi", piece, False).save(os.path.join(TEX, "item", f"imugi_{piece}.png"))
    wjson(os.path.join(A, "items", f"imugi_{piece}.json"), {"model": {"type": "minecraft:model", "model": f"{NS}:item/imugi_{piece}"}})
    wjson(os.path.join(A, "models", "item", f"imugi_{piece}.json"), {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/imugi_{piece}"}})
G.worn("imugi")
wjson(os.path.join(A, "equipment", "imugi.json"), {"layers": {"humanoid": [{"texture": f"{NS}:imugi"}], "humanoid_leggings": [{"texture": f"{NS}:imugi"}]}})

save_item("imugi_spawn_egg", egg("imugi", SC, SC_D, BELLY))
save_item("divine_dragon_spawn_egg", egg("divine_dragon", (236, 190, 60), (180, 120, 30), (255, 246, 210)))

# ------------------------------------------------------------------ 신역의 제단 (블록)
def altar_tex(name, fn):
    T = Tex(16, 16, len(name) * 11)
    for x in range(16):
        for y in range(16):
            c = fn(x, y)
            if c is not None: T.px(x, y, c, 4)
    os.makedirs(os.path.join(TEX, "block"), exist_ok=True)
    T.img.save(os.path.join(TEX, "block", f"{name}.png"))
JADE, JADE_D, GOLD = (96, 186, 150), (52, 120, 96), (238, 196, 60)
def top(x, y):
    d = math.hypot(x - 7.5, y - 7.5)
    if x in (0, 15) or y in (0, 15): return GOLD
    if d < 2.2: return (255, 244, 200)
    if d < 3.4: return GOLD
    return JADE if (x + y) % 4 else JADE_D
def side(x, y):
    if y in (0, 1, 14, 15): return GOLD
    if 5 <= x <= 10 and 5 <= y <= 10:
        return (255, 244, 200) if abs(x - 7.5) + abs(y - 7.5) < 2.5 else GOLD if abs(x - 7.5) + abs(y - 7.5) < 3.6 else JADE_D
    return JADE if (x * 3 + y) % 5 else JADE_D
altar_tex("sanctuary_altar_top", top)
altar_tex("sanctuary_altar_side", side)
altar_tex("sanctuary_altar_bottom", lambda x, y: (60, 64, 70) if (x + y) % 3 else (90, 94, 100))
wjson(os.path.join(A, "blockstates", "sanctuary_altar.json"), {"variants": {"": {"model": f"{NS}:block/sanctuary_altar"}}})
wjson(os.path.join(A, "models", "block", "sanctuary_altar.json"), {"parent": "minecraft:block/cube_bottom_top", "textures": {
    "top": f"{NS}:block/sanctuary_altar_top", "side": f"{NS}:block/sanctuary_altar_side", "bottom": f"{NS}:block/sanctuary_altar_bottom"}})
wjson(os.path.join(A, "items", "sanctuary_altar.json"), {"model": {"type": "minecraft:model", "model": f"{NS}:block/sanctuary_altar"}})

# ------------------------------------------------------------------ 데이터
def smith(base, add, result):
    wjson(os.path.join(D, "recipe", f"{result}.json"), {"type": "minecraft:smithing_transform", "base": base,
          "addition": f"{NS}:{add}", "result": {"id": f"{NS}:{result}"}})
smith("minecraft:netherite_sword", "imugi_fang", "imugi_fang_sword")
for piece in ("helmet", "chestplate", "leggings", "boots"):
    smith(f"minecraft:netherite_{piece}", "imugi_hide", f"imugi_{piece}")
wjson(os.path.join(D, "tags", "item", "repairs_imugi_gear.json"), {"values": [f"{NS}:imugi_hide", f"{NS}:imugi_fang"]})
wjson(os.path.join(D, "loot_table", "entities", "imugi.json"), {"type": "minecraft:entity", "pools": [
    {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:imugi_fang", "functions": [
        {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 0, "max": 1}}]}]},
    {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:imugi_hide", "functions": [
        {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 3}}]}]}],
    "random_sequence": f"{NS}:entities/imugi"})
wjson(os.path.join(D, "loot_table", "blocks", "sanctuary_altar.json"), {"type": "minecraft:block", "pools": [{"rolls": 1,
      "entries": [{"type": "minecraft:item", "name": f"{NS}:sanctuary_altar"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}],
      "random_sequence": f"{NS}:blocks/sanctuary_altar"})

def add_tag(path, values):
    p = os.path.join(RES, "data", path)
    cur = json.load(open(p, encoding="utf-8")) if os.path.exists(p) else {"replace": False, "values": []}
    for v in values:
        if v not in cur["values"]: cur["values"].append(v)
    wjson(p, cur)
add_tag("minecraft/tags/block/mineable/pickaxe.json", [f"{NS}:sanctuary_altar"])
add_tag("minecraft/tags/block/needs_diamond_tool.json", [f"{NS}:sanctuary_altar"])
add_tag("animalfolklore/tags/entity_type/divine_beasts.json", [f"{NS}:imugi", f"{NS}:divine_dragon"])
add_tag("animalfolklore/tags/entity_type/element/water.json", [f"{NS}:imugi"])
for slot in ("head", "chest", "leg", "foot"):
    pass
add_tag("minecraft/tags/item/swords.json", [f"{NS}:imugi_fang_sword"])
add_tag("minecraft/tags/item/head_armor.json", [f"{NS}:imugi_helmet"])
add_tag("minecraft/tags/item/chest_armor.json", [f"{NS}:imugi_chestplate"])
add_tag("minecraft/tags/item/leg_armor.json", [f"{NS}:imugi_leggings"])
add_tag("minecraft/tags/item/foot_armor.json", [f"{NS}:imugi_boots"])

# ------------------------------------------------------------------ 번역
ko = {
    "entity.animalfolklore.imugi": "이무기",
    "entity.animalfolklore.divine_dragon": "신룡",
    "item.animalfolklore.imugi_spawn_egg": "이무기 생성 알",
    "item.animalfolklore.divine_dragon_spawn_egg": "신룡 생성 알",
    "item.animalfolklore.imugi_fang": "이무기의 독니",
    "item.animalfolklore.imugi_hide": "이무기의 가죽",
    "item.animalfolklore.imugi_fang_sword": "이무기 독니검",
    "item.animalfolklore.imugi_helmet": "이무기 비늘 투구",
    "item.animalfolklore.imugi_chestplate": "이무기 비늘 갑옷",
    "item.animalfolklore.imugi_leggings": "이무기 비늘 각반",
    "item.animalfolklore.imugi_boots": "이무기 비늘 장화",
    "block.animalfolklore.sanctuary_altar": "신역의 제단",
    "tooltip.animalfolklore.imugi_fang.0": "칼 재료: 대장장이 작업대에서 네더라이트 검과 합치면 이무기 독니검",
    "tooltip.animalfolklore.imugi_hide.0": "방어구 재료: 대장장이 작업대에서 네더라이트 방어구와 합치면 이무기 비늘 방어구",
    "tooltip.animalfolklore.imugi_fang_sword.0": "피해 10, 벨 때마다 독 II 5초 (언데드는 시듦)",
    "tooltip.animalfolklore.imugi_fang_sword.1": "이미 중독된 상대에게 +4",
    "tooltip.animalfolklore.imugi_helmet.0": "물속이 밝게 보인다",
    "tooltip.animalfolklore.imugi_helmet.1": "네더라이트와 같은 방어, 강도 3.5",
    "tooltip.animalfolklore.imugi_chestplate.0": "독에 걸리지 않는다",
    "tooltip.animalfolklore.imugi_chestplate.1": "네더라이트와 같은 방어, 강도 3.5",
    "tooltip.animalfolklore.imugi_leggings.0": "물속에서 돌고래처럼 빨리 헤엄친다",
    "tooltip.animalfolklore.imugi_leggings.1": "네더라이트와 같은 방어, 강도 3.5",
    "tooltip.animalfolklore.imugi_boots.0": "물속에서 땅처럼 걷는다",
    "tooltip.animalfolklore.imugi_boots.1": "네더라이트와 같은 방어, 강도 3.5",
    "bossbar.animalfolklore.imugi.spirit": "이무기의 기운",
    "bossbar.animalfolklore.imugi.ascend": "승천",
    "message.animalfolklore.imugi.appears": "폭포 아래 소 깊은 곳에서 거대한 그림자가 솟아오른다… 이무기다!",
    "message.animalfolklore.imugi.hidden": "빗소리 사이로 서글픈 울음소리가 들린다… 여의주에 이끌려 이무기가 떠올랐다.",
    "message.animalfolklore.imugi.wants_pearl": "이무기가 먹구름 낀 하늘을 올려다보며 운다. 천 년을 기다렸지만 여의주가 없다… (여의주를 들고 우클릭)",
    "message.animalfolklore.imugi.ascend_start": "여의주를 문 이무기가 하늘로 오르기 시작한다! 잡귀들이 몰려온다 — 90초 동안 이무기를 지켜라!",
    "message.animalfolklore.imugi.wave": "잡귀의 무리가 몰려온다! (%s/4)",
    "message.animalfolklore.imugi.dont_hurt": "승천하는 이무기를 해쳐서는 안 된다!",
    "message.animalfolklore.imugi.ascend_failed": "기운이 다한 이무기가 호수로 떨어진다… 승천에 실패한 이무기가 분노한다!",
    "message.animalfolklore.imugi.ascended": "천둥과 함께 이무기가 신룡이 되어 하늘로 올랐다! 신룡이 당신에게 가호와 신역의 제단을 내렸다.",
    "message.animalfolklore.imugi.angered": "이무기가 분노했다!",
    "message.animalfolklore.imugi.leaves": "비가 그치자 이무기가 호수 깊이 가라앉았다…",
    "message.animalfolklore.imugi.constricted": "이무기가 몸을 휘감았다! 움직일 수 없다 (공격해서 풀려나라)",
    "message.animalfolklore.imugi.tail_exposed": "꼬리가 땅 위에 드러났다! 지금이 기회다",
    "message.animalfolklore.divine_blessing": "신룡의 가호를 받았다! 모든 능력이 영원히 강해졌다.",
    "message.animalfolklore.divine_blessing.again": "이미 신룡의 가호를 받았다. 신룡이 고개를 끄덕인다.",
}
en = {
    "entity.animalfolklore.imugi": "Imugi",
    "entity.animalfolklore.divine_dragon": "Divine Dragon",
    "item.animalfolklore.imugi_spawn_egg": "Imugi Spawn Egg",
    "item.animalfolklore.divine_dragon_spawn_egg": "Divine Dragon Spawn Egg",
    "item.animalfolklore.imugi_fang": "Imugi Fang",
    "item.animalfolklore.imugi_hide": "Imugi Hide",
    "item.animalfolklore.imugi_fang_sword": "Imugi Fang Sword",
    "item.animalfolklore.imugi_helmet": "Imugi Scale Helmet",
    "item.animalfolklore.imugi_chestplate": "Imugi Scale Chestplate",
    "item.animalfolklore.imugi_leggings": "Imugi Scale Leggings",
    "item.animalfolklore.imugi_boots": "Imugi Scale Boots",
    "block.animalfolklore.sanctuary_altar": "Sanctuary Altar",
    "tooltip.animalfolklore.imugi_fang.0": "Sword material: smith with a netherite sword for the Imugi Fang Sword",
    "tooltip.animalfolklore.imugi_hide.0": "Armor material: smith with netherite armor for Imugi Scale armor",
    "tooltip.animalfolklore.imugi_fang_sword.0": "10 damage, Poison II 5s on hit (Wither on undead)",
    "tooltip.animalfolklore.imugi_fang_sword.1": "+4 against poisoned targets",
    "tooltip.animalfolklore.imugi_helmet.0": "See clearly underwater",
    "tooltip.animalfolklore.imugi_helmet.1": "Netherite defense, toughness 3.5",
    "tooltip.animalfolklore.imugi_chestplate.0": "Immune to poison",
    "tooltip.animalfolklore.imugi_chestplate.1": "Netherite defense, toughness 3.5",
    "tooltip.animalfolklore.imugi_leggings.0": "Swim fast like a dolphin",
    "tooltip.animalfolklore.imugi_leggings.1": "Netherite defense, toughness 3.5",
    "tooltip.animalfolklore.imugi_boots.0": "Walk underwater like on land",
    "tooltip.animalfolklore.imugi_boots.1": "Netherite defense, toughness 3.5",
    "bossbar.animalfolklore.imugi.spirit": "Imugi's Spirit",
    "bossbar.animalfolklore.imugi.ascend": "Ascension",
    "message.animalfolklore.imugi.appears": "Something huge stirs deep in the mountain lake... an Imugi!",
    "message.animalfolklore.imugi.hidden": "A mournful cry rises through the rain... drawn by the dragon pearl, an Imugi surfaces.",
    "message.animalfolklore.imugi.wants_pearl": "The Imugi looks up at the storm and weeps. A thousand years of waiting, but no dragon pearl... (right-click with a Dragon Pearl)",
    "message.animalfolklore.imugi.ascend_start": "Holding the pearl, the Imugi begins to ascend! Evil spirits gather - protect it for 90 seconds!",
    "message.animalfolklore.imugi.wave": "A horde of evil spirits approaches! (%s/4)",
    "message.animalfolklore.imugi.dont_hurt": "You must not harm the ascending Imugi!",
    "message.animalfolklore.imugi.ascend_failed": "Its spirit spent, the Imugi falls back into the lake... the failed Imugi is enraged!",
    "message.animalfolklore.imugi.ascended": "With a thunderclap the Imugi becomes a Divine Dragon and rises to the heavens! It grants you its blessing and a Sanctuary Altar.",
    "message.animalfolklore.imugi.angered": "The Imugi is enraged!",
    "message.animalfolklore.imugi.leaves": "As the rain stops, the Imugi sinks deep into the lake...",
    "message.animalfolklore.imugi.constricted": "The Imugi coils around you! You can't move (attack to break free)",
    "message.animalfolklore.imugi.tail_exposed": "Its tail lies exposed on the ground! Strike now",
    "message.animalfolklore.divine_blessing": "You received the Divine Dragon's Blessing! All your abilities are forever strengthened.",
    "message.animalfolklore.divine_blessing.again": "You already bear the Divine Dragon's Blessing. The dragon nods to you.",
}
for code, dd in (("ko_kr", ko), ("en_us", en)):
    p = os.path.join(A, "lang", f"{code}.json")
    cur = json.load(open(p, encoding="utf-8")); cur.update(dd); wjson(p, cur)
print("imugi ok")

# ------------------------------------------------------------------ 이무기의 소 (구조물) + 용소의 심장
wjson(os.path.join(A, "blockstates", "imugi_pool_heart.json"), {"variants": {"": {"model": f"{NS}:block/imugi_pool_heart"}}})
wjson(os.path.join(A, "models", "block", "imugi_pool_heart.json"), {"parent": "minecraft:block/cube_column",
      "textures": {"end": "minecraft:block/prismarine_bricks", "side": "minecraft:block/dark_prismarine"}})
wjson(os.path.join(D, "tags", "worldgen", "biome", "has_structure", "imugi_pool.json"), {"values": [
    "minecraft:meadow", "minecraft:cherry_grove", "minecraft:windswept_hills", "minecraft:windswept_forest",
    "minecraft:windswept_gravelly_hills", "minecraft:taiga", "minecraft:old_growth_pine_taiga", "minecraft:old_growth_spruce_taiga",
    "minecraft:forest", "minecraft:flower_forest", "minecraft:birch_forest", "minecraft:dark_forest"]})
wjson(os.path.join(D, "worldgen", "structure", "imugi_pool.json"), {"type": f"{NS}:imugi_pool", "biomes": f"#{NS}:has_structure/imugi_pool",
      "step": "surface_structures", "spawn_overrides": {"monster": {"bounding_box": "full", "spawns": []}}, "terrain_adaptation": "none"})
wjson(os.path.join(D, "worldgen", "structure_set", "imugi_pools.json"), {"placement": {"type": "minecraft:random_spread", "salt": 731905563,
      "separation": 16, "spacing": 44}, "structures": [{"structure": f"{NS}:imugi_pool", "weight": 1}]})
for code, dd in (("ko_kr", {"block.animalfolklore.imugi_pool_heart": "용소의 심장"}), ("en_us", {"block.animalfolklore.imugi_pool_heart": "Imugi Pool Heart"})):
    p = os.path.join(A, "lang", f"{code}.json")
    cur = json.load(open(p, encoding="utf-8")); cur.update(dd); wjson(p, cur)
print("imugi pool ok")
