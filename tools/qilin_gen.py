# 기린: 텍스처(보통·금신·서리 갈기) + 아이템 + 제단 블록 + 피해 종류 + 루트 + 신전 구조물 정의 + 번역.
# 실행: python3 tools/qilin_gen.py  (저장소 루트에서). 신전 템플릿은 qilin_temple_gen.py
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, mix, wjson, save_item, outline, egg
from sea_mobs_gen import paint

GOLD, GOLD_D, GOLD_L = (238, 196, 60), (176, 128, 30), (255, 236, 150)
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")


# ------------------------------------------------------------------ 기린 (128x128)
def qilin(variant):
    T = Tex(128, 128, 1225)
    if variant == "golden":
        SC, SC_D, SC_L = (246, 200, 60), (206, 150, 30), (255, 244, 170)
        BELLY = (255, 230, 140)
    else:
        SC, SC_D, SC_L = (64, 150, 110), (34, 96, 70), (150, 210, 160)       # 비취빛 비늘
        BELLY = (236, 206, 120)
    HOOF = (40, 32, 30) if variant != "golden" else (200, 150, 40)
    EYE = (250, 210, 40)
    if variant == "frost":
        MANE, MANE_D, MANE_L = (224, 240, 255), (170, 210, 240), (255, 255, 255)
    elif variant == "golden":
        MANE, MANE_D, MANE_L = (255, 220, 90), (230, 170, 40), (255, 250, 200)
    else:
        MANE, MANE_D, MANE_L = (236, 110, 40), (196, 52, 30), (255, 196, 80)   # 불꽃 갈기

    def scale(x, y):
        # 비늘: 엇갈린 반원 무늬, 금테
        cx, cy = x % 4, (y + (x // 4) % 2 * 2) % 4
        if cy == 3: return GOLD_D if variant != "golden" else (180, 120, 20)
        return SC_L if (cx == 1 and cy == 0) else SC if cy < 2 else SC_D

    def body(k, x, y, w, h):
        if k == "bottom": return BELLY if (x + y) % 5 else mix(BELLY, (200, 160, 80), 0.3)
        if k in ("east", "west") and y >= h - 3: return BELLY
        return scale(x, y)
    paint(T, 0, 0, 12, 10, 30, body)
    paint(T, 40, 64, 2, 2, 28, lambda k, x, y, w, h: MANE_L if (y + x) % 3 == 0 else MANE if (x + y) % 2 else MANE_D)   # 등 지느러미
    paint(T, 0, 40, 6, 16, 6, lambda k, x, y, w, h: BELLY if k == "north" and y > 2 else scale(x, y))                    # 목

    def skull(k, x, y, w, h):
        if k == "north":
            if y == 3 and x in (1, 2, 5, 6): return (20, 20, 20) if x in (2, 5) else EYE
            if y == 2 and 1 <= x <= 6: return SC_D
        if k == "top" and 2 <= x <= 5 and y < 3: return GOLD
        return scale(x, y)
    paint(T, 24, 40, 8, 7, 9, skull)

    def snout(k, x, y, w, h):
        if k == "north" and y == 1 and x in (1, 4): return (20, 30, 26)
        if k == "bottom": return BELLY
        if k in ("west", "east") and y == h - 1: return (240, 236, 220) if x % 2 else (90, 20, 20)
        return scale(x, y)
    paint(T, 58, 40, 6, 5, 7, snout)
    paint(T, 84, 40, 5, 2, 6, lambda k, x, y, w, h: (240, 236, 220) if (k != "bottom" and y == 0 and x % 2) else BELLY if k == "bottom" else SC_D)
    # 외뿔: 금빛, 끝으로 갈수록 희게 (서리면 얼음빛)
    tip = (220, 240, 255) if variant == "frost" else (255, 250, 230)
    paint(T, 88, 0, 2, 9, 2, lambda k, x, y, w, h: mix(tip, GOLD_D, y / 9) if (y % 3) else GOLD)
    paint(T, 96, 0, 0, 16, 5, lambda k, x, y, w, h: None if (y > 11 and (x + y) % 3 == 0) or (y > 13 and x % 2) else
          MANE_L if (x + y * 2) % 7 == 0 else MANE if (x + y) % 3 else MANE_D)
    paint(T, 108, 0, 2, 3, 1, lambda k, x, y, w, h: SC if k != "north" else (230, 150, 130))
    paint(T, 108, 8, 4, 5, 0, lambda k, x, y, w, h: None if (y > 2 and x in (0, 3)) else MANE_L)
    paint(T, 0, 124, 8, 1, 0, lambda k, x, y, w, h: mix(GOLD_L, GOLD, x / 8))

    def leg(k, x, y, w, h):
        if y >= h - 3: return HOOF if y < h - 1 or k != "bottom" else (24, 20, 20)
        if y == h - 4: return MANE_L                                 # 발굽 위 갈기 털
        if k == "bottom": return HOOF
        return scale(x, y) if y < 6 else BELLY if k in ("north",) else scale(x, y)
    paint(T, 0, 64, 4, 13, 4, leg)
    paint(T, 16, 64, 2, 12, 2, lambda k, x, y, w, h: SC_D if (y % 3) else SC)
    paint(T, 24, 64, 4, 6, 4, lambda k, x, y, w, h: MANE if (x + y) % 3 else MANE_D)
    name = "qilin" if variant == "normal" else f"qilin_{variant}"
    T.img.save(os.path.join(A, "textures", "entity", f"{name}.png"))


# ------------------------------------------------------------------ 아이템
def items():
    # 기린의 진기: 오색 구슬 (가운데 금)
    T = Tex(16, 16, 31)
    for x in range(16):
        for y in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d <= 6.2:
                ang = (math.degrees(math.atan2(y - 7.5, x - 7.5)) + 360) % 360
                ring = [(60, 120, 230), (230, 60, 50), (240, 240, 240), (50, 40, 60)][int(ang // 90)]
                c = GOLD_L if d < 2.2 else GOLD if d < 3.4 else ring
                if x in (5, 6) and y in (4, 5): c = (255, 255, 255)
                T.px(x, y, c, 2)
    outline(T, (90, 60, 10)); save_item("qilin_spirit", T.img)
    # 기린의 뿔: 휘어진 금빛 외뿔
    T = Tex(16, 16, 32)
    for i in range(12):
        x, y = 3 + i, 13 - int(i * 0.9 + (i * i) * 0.02)
        for w in range(max(1, 3 - i // 4)):
            T.px(x, y + w, mix((255, 250, 230), GOLD_D, 1 - i / 12) if w == 0 else GOLD, 2)
    outline(T, (70, 50, 10)); save_item("qilin_horn", T.img)
    # 기린의 비늘: 비취빛 반달 비늘 + 금테
    T = Tex(16, 16, 33)
    for x in range(16):
        for y in range(16):
            d = math.hypot((x - 7.5) / 6.0, (y - 6) / 7.0)
            if d <= 1 and y >= 2:
                T.px(x, y, GOLD if d > 0.8 else (150, 210, 160) if (x + y) % 5 == 0 else (64, 150, 110), 3)
    outline(T, (20, 50, 36)); save_item("qilin_scale", T.img)
    save_item("qilin_spawn_egg", egg("qilin", (64, 150, 110), (238, 196, 60), (236, 110, 40)))


# ------------------------------------------------------------------ 제단 블록
def altar():
    theme = {"east": ("lapis_block", "light_blue_stained_glass"), "west": ("quartz_block_side", "white_stained_glass"),
             "south": ("red_nether_bricks", "red_stained_glass"), "north": ("polished_blackstone", "purple_stained_glass")}
    F = lambda t: {d: {"texture": t} for d in ("north", "south", "east", "west", "up", "down")}
    variants = {}
    for d, (stone, glass) in theme.items():
        for filled in (False, True):
            name = f"qilin_altar_{d}" + ("_filled" if filled else "")
            el = [{"from": [1, 0, 1], "to": [15, 3, 15], "faces": F("#gold")},
                  {"from": [3, 3, 3], "to": [13, 10, 13], "faces": F("#stone")},
                  {"from": [2, 10, 2], "to": [14, 12, 14], "faces": F("#gold")},
                  {"from": [5, 12, 5], "to": [11, 13, 11], "faces": F("#glass")}]
            if filled:
                el.append({"from": [5.5, 13, 5.5], "to": [10.5, 18, 10.5], "faces": F("#glass")})
                el.append({"from": [6.5, 14, 6.5], "to": [9.5, 17, 9.5], "faces": F("#core")})
            wjson(os.path.join(A, "models", "block", f"{name}.json"), {"parent": "minecraft:block/block", "render_type": "minecraft:translucent",
                  "textures": {"particle": f"minecraft:block/{stone}", "stone": f"minecraft:block/{stone}", "gold": "minecraft:block/gold_block",
                               "glass": f"minecraft:block/{glass}", "core": "minecraft:block/sea_lantern" if d != "south" else "minecraft:block/shroomlight"},
                  "elements": el})
            variants[f"facing={d},filled={str(filled).lower()}"] = {"model": f"{NS}:block/{name}"}
    wjson(os.path.join(A, "blockstates", "qilin_altar.json"), {"variants": variants})
    wjson(os.path.join(A, "items", "qilin_altar.json"), {"model": {"type": "minecraft:model", "model": f"{NS}:block/qilin_altar_east"}})


# ------------------------------------------------------------------ 데이터
def data():
    dd = os.path.join(ROOT, "data")
    wjson(os.path.join(D, "damage_type", "qilin_thunder.json"), {"message_id": "animalfolklore.qilin_thunder", "scaling": "never", "exhaustion": 0.1})
    wjson(os.path.join(D, "damage_type", "qilin_frost.json"), {"message_id": "animalfolklore.qilin_frost", "scaling": "never", "exhaustion": 0.1, "effects": "freezing"})
    for tag, ids in (("is_lightning", ["qilin_thunder"]), ("is_freezing", ["qilin_frost"]), ("bypasses_armor", ["qilin_frost"]),
                     ("no_knockback", ["qilin_thunder", "qilin_frost"])):
        p = os.path.join(dd, "minecraft", "tags", "damage_type", f"{tag}.json")
        cur = json.load(open(p))
        for i in ids:
            if f"{NS}:{i}" not in cur["values"]:
                cur["values"].append(f"{NS}:{i}")
        wjson(p, cur)
    count = lambda lo, hi, loot=(0, 2): [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
                                         {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting",
                                          "count": {"type": "minecraft:uniform", "min": loot[0], "max": loot[1]}}]
    wjson(os.path.join(D, "loot_table", "entities", "qilin.json"), {"type": "minecraft:entity", "pools": [
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:qilin_spirit"}]},
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:qilin_horn"}]},
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:qilin_scale", "functions": count(8, 12, (0, 3))}]}],
        "random_sequence": f"{NS}:entities/qilin"})
    # 신전: 엔드 바깥 섬 (가운데 큰 섬은 빼고)
    wjson(os.path.join(D, "tags", "worldgen", "biome", "has_structure", "qilin_temple.json"),
          {"values": ["minecraft:end_highlands", "minecraft:end_midlands", "minecraft:end_barrens", "minecraft:small_end_islands"]})
    wjson(os.path.join(D, "worldgen", "structure", "qilin_temple.json"), {"type": f"{NS}:qilin_temple", "biomes": f"#{NS}:has_structure/qilin_temple",
          "step": "surface_structures", "spawn_overrides": {"monster": {"bounding_box": "full", "spawns": []}}, "terrain_adaptation": "none"})
    wjson(os.path.join(D, "worldgen", "structure_set", "qilin_temples.json"), {"placement": {"type": "minecraft:random_spread", "salt": 1225019,
          "separation": 16, "spacing": 40, "exclusion_zone": {"other_set": "minecraft:end_cities", "chunk_count": 6}},
          "structures": [{"structure": f"{NS}:qilin_temple", "weight": 1}]})


def lang():
    ko = {
        "entity.animalfolklore.qilin": "기린",
        "block.animalfolklore.qilin_altar": "기린의 제단",
        "item.animalfolklore.qilin_spirit": "기린의 진기",
        "item.animalfolklore.qilin_horn": "기린의 뿔",
        "item.animalfolklore.qilin_scale": "기린의 비늘",
        "item.animalfolklore.qilin_spawn_egg": "기린 생성 알",
        "tooltip.animalfolklore.qilin_spirit.0": "먹으면 최대 체력 +5칸 (한 번)",
        "tooltip.animalfolklore.qilin_spirit.1": "사방신의 한가운데를 다스리는 신수, 그 기운",
        "tooltip.animalfolklore.qilin_horn.0": "번개를 뿜던 기린의 외뿔",
        "life_source.animalfolklore.spirit_qilin": "기린의 진기",
        "death.attack.animalfolklore.qilin_thunder": "%1$s은(는) 기린의 번개에 맞았다",
        "death.attack.animalfolklore.qilin_thunder.player": "%1$s은(는) %2$s의 번개에 맞았다",
        "death.attack.animalfolklore.qilin_frost": "%1$s은(는) 기린의 서리에 얼어붙었다",
        "death.attack.animalfolklore.qilin_frost.player": "%1$s은(는) %2$s의 서리에 얼어붙었다",
        "message.animalfolklore.qilin.summoned": "사방의 진기가 모였다… 뚫린 하늘로 기린이 내려온다!",
        "message.animalfolklore.qilin.golden": "기린의 몸이 금빛으로 빛난다! 때린 만큼 되돌아온다…",
        "message.animalfolklore.qilin.death": "기린이 쓰러졌다. 사방과 한가운데의 기운이 흩어진다…",
        "message.animalfolklore.qilin_altar.needs.east": "동쪽 제단: 청룡의 진기를 바쳐야 한다",
        "message.animalfolklore.qilin_altar.needs.west": "서쪽 제단: 백호의 진기를 바쳐야 한다",
        "message.animalfolklore.qilin_altar.needs.south": "남쪽 제단: 주작의 진기를 바쳐야 한다",
        "message.animalfolklore.qilin_altar.needs.north": "북쪽 제단: 현무의 진기를 바쳐야 한다",
        "message.animalfolklore.qilin_altar.side.east": "동쪽 청룡",
        "message.animalfolklore.qilin_altar.side.west": "서쪽 백호",
        "message.animalfolklore.qilin_altar.side.south": "남쪽 주작",
        "message.animalfolklore.qilin_altar.side.north": "북쪽 현무",
        "message.animalfolklore.qilin_altar.filled": "%s의 진기를 바쳤다 (%s/4)",
        "message.animalfolklore.qilin_altar.already": "기린이 이미 신전에 있다",
        "jade.animalfolklore.tier.god": "신급",
        "jade.animalfolklore.domain.qilin": "영역: 한가운데 — 독을 받지 않는다",
        "jei.animalfolklore.info.qilin_spirit.0": "기린을 쓰러뜨리면 얻는다. 먹으면 최대 체력 +5칸 (한 사람에 한 번).",
        "jei.animalfolklore.info.qilin_horn.0": "기린이 1개 떨군다. 장비 재료가 될 예정.",
        "jei.animalfolklore.info.qilin_scale.0": "기린이 8~12개 떨군다 (약탈 적용). 장비 재료가 될 예정.",
        "jei.animalfolklore.info.qilin_spawn_egg.0": "엔드 바깥 섬들 사이(높이 80)에 떠 있는 큰 섬, 하늘이 뚫린 '기린의 신전'에서 부른다.",
        "jei.animalfolklore.info.qilin_spawn_egg.1": "동·서·남·북 끝 제단에 청룡·백호·주작·현무의 진기를 하나씩 바치면 가운데로 내려온다.",
        "jei.animalfolklore.info.qilin_spawn_egg.2": "신급 · 체력 3000. 앞발 차기, 사방 돌진, 번개 방출, 독기의 늪, 칼날바람, 금신, 비늘 비, 서리 갈기.",
    }
    en = {
        "entity.animalfolklore.qilin": "Qilin",
        "block.animalfolklore.qilin_altar": "Qilin Altar",
        "item.animalfolklore.qilin_spirit": "Qilin Spirit",
        "item.animalfolklore.qilin_horn": "Qilin Horn",
        "item.animalfolklore.qilin_scale": "Qilin Scale",
        "item.animalfolklore.qilin_spawn_egg": "Qilin Spawn Egg",
        "tooltip.animalfolklore.qilin_spirit.0": "Eat for +5 max hearts (once)",
        "tooltip.animalfolklore.qilin_spirit.1": "The essence of the beast that rules the centre of the four guardians",
        "tooltip.animalfolklore.qilin_horn.0": "The single horn that once spat lightning",
        "life_source.animalfolklore.spirit_qilin": "Qilin Spirit",
        "death.attack.animalfolklore.qilin_thunder": "%1$s was struck by the Qilin's lightning",
        "death.attack.animalfolklore.qilin_thunder.player": "%1$s was struck by %2$s's lightning",
        "death.attack.animalfolklore.qilin_frost": "%1$s was frozen by the Qilin's frost",
        "death.attack.animalfolklore.qilin_frost.player": "%1$s was frozen by %2$s's frost",
        "message.animalfolklore.qilin.summoned": "The four spirits gather... the Qilin descends through the open sky!",
        "message.animalfolklore.qilin.golden": "The Qilin glows gold! What you deal will come back...",
        "message.animalfolklore.qilin.death": "The Qilin has fallen. The power of the four quarters and the centre disperses...",
        "message.animalfolklore.qilin_altar.needs.east": "East altar: offer the Azure Dragon Spirit",
        "message.animalfolklore.qilin_altar.needs.west": "West altar: offer the White Tiger Spirit",
        "message.animalfolklore.qilin_altar.needs.south": "South altar: offer the Vermilion Bird Spirit",
        "message.animalfolklore.qilin_altar.needs.north": "North altar: offer the Black Tortoise Spirit",
        "message.animalfolklore.qilin_altar.side.east": "the eastern Azure Dragon",
        "message.animalfolklore.qilin_altar.side.west": "the western White Tiger",
        "message.animalfolklore.qilin_altar.side.south": "the southern Vermilion Bird",
        "message.animalfolklore.qilin_altar.side.north": "the northern Black Tortoise",
        "message.animalfolklore.qilin_altar.filled": "Offered the spirit of %s (%s/4)",
        "message.animalfolklore.qilin_altar.already": "The Qilin is already in the temple",
        "jade.animalfolklore.tier.god": "God",
        "jade.animalfolklore.domain.qilin": "Domain: Centre - immune to poison",
        "jei.animalfolklore.info.qilin_spirit.0": "Dropped by the Qilin. Eat for +5 max hearts (once per player).",
        "jei.animalfolklore.info.qilin_horn.0": "The Qilin drops 1. Future gear material.",
        "jei.animalfolklore.info.qilin_scale.0": "The Qilin drops 8-12 (Looting applies). Future gear material.",
        "jei.animalfolklore.info.qilin_spawn_egg.0": "Summoned at the Qilin Temple, a large floating island with a sky-open shrine among the outer End islands (y 80).",
        "jei.animalfolklore.info.qilin_spawn_egg.1": "Offer the Azure Dragon, White Tiger, Vermilion Bird and Black Tortoise spirits at the east, west, south and north altars.",
        "jei.animalfolklore.info.qilin_spawn_egg.2": "God tier, 3000 health. Hoof kick, four-way charge, lightning, miasma swamp, gale blades, golden body, scale rain, frost mane.",
    }
    for code, d in (("ko_kr", ko), ("en_us", en)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update(d)
        wjson(p, cur)


if __name__ == "__main__":
    for v in ("normal", "golden", "frost"):
        qilin(v)
    items(); altar(); data(); lang()
    print("qilin ok")
