# 버섯들의 전쟁: 버섯 백성·완두콩 군대 텍스처 + 아이템 + 루트테이블 + 스폰 + 번역
# 실행: python3 tools/mushroom_gen.py  (저장소 루트에서)
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, mix, wjson, save_item, outline, egg
from sea_mobs_gen import paint

GOLD, GOLD_D = (240, 200, 60), (176, 128, 30)


def mushroom(name, cap, cap_d, spots, stem, stem_d, gills, eye=(30, 24, 20), extra=None):
    T = Tex(64, 64, sum(cap) + len(name))

    def body(k, x, y, w, h):
        if k == "north":
            if y in (3, 4) and x in (2, 5): return eye                           # 눈 (대 위쪽)
            if y == 6 and x in (3, 4): return stem_d                             # 입
            if extra and (c := extra("face", x, y)): return c
        if k == "top": return gills
        return stem if (x * 3 + y * 5) % 11 else stem_d
    paint(T, 0, 0, 8, 12, 7, body)
    paint(T, 30, 0, 2, 7, 2, lambda k, x, y, w, h: stem_d if y >= 6 else stem)
    paint(T, 38, 0, 3, 5, 3, lambda k, x, y, w, h: stem_d if y >= 4 else stem)

    def capf(k, x, y, w, h):
        if k == "bottom":
            r = math.hypot(x - w / 2 + 0.5, y - h / 2 + 0.5)
            return gills if (int(r * 2) % 2 or r > 5.5) else mix(gills, (60, 50, 40), 0.25)   # 갓 아래 주름
        if spots and ((x * 7 + y * 13) % 9 == 0) and k in ("top", "north", "south", "west", "east"): return spots
        if k == "top": return cap if (x + y) % 5 else cap_d
        return cap_d if y >= h - 1 else cap
    paint(T, 0, 20, 14, 5, 14, capf)
    paint(T, 0, 39, 10, 3, 10, lambda k, x, y, w, h: (spots if (spots and (x * 5 + y * 3) % 7 == 0) else cap if (x + y) % 4 else cap_d) if k != "bottom" else cap_d)
    # 왕관 (보로비크만 보임)
    paint(T, 40, 39, 6, 3, 6, lambda k, x, y, w, h: ((230, 50, 60) if (k != "top" and y == 1 and x % 3 == 1) else GOLD if (x + y) % 3 else GOLD_D))
    T.img.save(os.path.join(A, "textures", "entity", f"{name}.png"))


def pea(name, tsar=False):
    T = Tex(64, 64, 33 + tsar)
    P, P_D, P_L = (110, 176, 60), (70, 130, 40), (160, 210, 100)
    POD, POD_D = (80, 140, 50), (50, 96, 30)

    def head(k, x, y, w, h):
        if k == "north":
            if y == 3 and x in (2, 5): return (20, 24, 16)
            if y == 3 and x in (1, 6): return (240, 240, 230)
            if tsar and y == 2 and 1 <= x <= 6: return (240, 240, 236)           # 흰 눈썹
            if y == 6 and 3 <= x <= 4: return P_D
        if (x - 2) ** 2 + (y - 2) ** 2 < 2: return P_L                            # 반들반들 윤
        return P if (x + y * 2) % 7 else P_D
    paint(T, 0, 0, 8, 8, 8, head)
    paint(T, 32, 0, 7, 3, 7, lambda k, x, y, w, h: ((60, 120, 220) if (k != "top" and y == 1 and x % 3 == 1) else GOLD if (x + y) % 3 else GOLD_D))
    paint(T, 0, 16, 9, 3, 9, lambda k, x, y, w, h: POD if (x + y) % 4 else POD_D)  # 꼬투리 투구
    paint(T, 36, 16, 1, 3, 4, lambda k, x, y, w, h: (200, 60, 50))                 # 투구 깃
    def body(k, x, y, w, h):
        if tsar:
            if k == "north" and abs(x - 2.5) < 1: return GOLD
            return (176, 40, 40) if (x + y) % 5 else (130, 24, 30)
        if y in (4,): return (120, 80, 40)                                           # 허리띠
        if k == "north" and y < 4 and x in (1, 4): return (200, 180, 90)            # 단추
        return POD if (x + y) % 5 else POD_D
    paint(T, 0, 28, 6, 10, 5, body)
    paint(T, 22, 28, 10, 13, 0, lambda k, x, y, w, h: ((236, 236, 236) if y == 0 else (170, 30, 36) if (x + y) % 4 else (120, 20, 26)))
    paint(T, 48, 28, 6, 6, 0, lambda k, x, y, w, h: None if (y > 3 and x in (0, 5)) else (240, 240, 236))
    paint(T, 0, 44, 2, 8, 2, lambda k, x, y, w, h: P_D if y >= 7 else ((176, 40, 40) if tsar else POD))
    paint(T, 8, 44, 2, 5, 2, lambda k, x, y, w, h: (60, 40, 30) if y >= 4 else POD_D)
    T.img.save(os.path.join(A, "textures", "entity", f"{name}.png"))


def items():
    def cap_icon(cap, cap_d, stem, spots=None):
        T = Tex(16, 16, sum(cap))
        for x in range(16):
            for y in range(16):
                if y <= 8 and ((x - 7.5) / 6.5) ** 2 + ((y - 8) / 6) ** 2 <= 1 and y >= 2:
                    c = cap if (x + y) % 4 else cap_d
                    if spots and (x * 5 + y * 3) % 7 == 0: c = spots
                    T.px(x, y, c, 3)
                elif 9 <= y <= 14 and 6 <= x <= 9:
                    T.px(x, y, stem, 3)
        outline(T)
        return T.img
    save_item("fly_agaric_cap", cap_icon((210, 40, 36), (150, 24, 24), (236, 230, 210), (245, 245, 240)))
    save_item("chanterelle", cap_icon((240, 176, 40), (200, 130, 20), (240, 196, 90)))
    save_item("borovik_cap", cap_icon((130, 82, 44), (96, 58, 30), (236, 224, 200)))

    T = Tex(16, 16, 11)                                       # 젖버섯 유액 병
    for x in range(16):
        for y in range(16):
            if 6 <= x <= 9 and 1 <= y <= 3: T.px(x, y, (150, 110, 80), 3)
            if ((x - 7.5) / 4.8) ** 2 + ((y - 10) / 5) ** 2 <= 1: T.px(x, y, (250, 248, 238) if (x + y) % 5 else (220, 216, 200), 3)
    outline(T)
    save_item("milk_cap_sap", T.img)

    T = Tex(16, 16, 12)                                       # 단단한 완두콩 세 알
    for (cx, cy) in ((5, 9), (10, 9), (7.5, 5)):
        for x in range(16):
            for y in range(16):
                d = math.hypot(x - cx, y - cy)
                if d <= 2.6: T.px(x, y, (150, 210, 90) if d < 1.2 and x < cx else (100, 160, 50), 3)
    outline(T)
    save_item("hard_pea", T.img)

    def pod(T, peas):                                         # 대각선으로 벌어진 꼬투리 (peas=True 면 알이 들어 있음)
        for x in range(16):
            for y in range(16):
                u = (x - y) / 1.414; v = (x + y - 17) / 1.414
                if (u / 7.2) ** 2 + (v / 3.0) ** 2 <= 1:
                    inner = (u / 6.0) ** 2 + (v / 1.6) ** 2 <= 1
                    if inner and peas:
                        T.px(x, y, (176, 230, 116) if int(u + 9) % 3 else (124, 186, 70), 3)
                    elif inner:
                        T.px(x, y, (204, 214, 150), 3)          # 빈 꼬투리 안쪽 (옅은 연두)
                    else:
                        T.px(x, y, (112, 156, 60) if peas else (150, 168, 92), 3)

    T = Tex(16, 16, 14)                                       # 삶은 완두콩: 김이 나는 꼬투리째 완두콩
    pod(T, True)
    for (x, y) in ((3, 4), (4, 3), (4, 1), (7, 2), (8, 1)): T.px(x, y, (236, 240, 236), 3)   # 김
    outline(T)
    save_item("boiled_peas", T.img)

    T = Tex(16, 16, 15)                                       # 완두콩 껍질: 알을 다 먹은 빈 꼬투리
    pod(T, False)
    outline(T)
    save_item("pea_husk", T.img)

    T = Tex(16, 16, 13)                                       # 황금 완두콩 꼬투리
    for x in range(16):
        for y in range(16):
            u = (x - y) / 1.414; v = (x + y - 15) / 1.414
            if (u / 7.5) ** 2 + (v / 2.6) ** 2 <= 1:
                pod = abs(v) > 1.2 or int(u + 8) % 3 == 0
                T.px(x, y, GOLD_D if pod else GOLD, 3)
    outline(T, (90, 60, 10))
    save_item("golden_pea_pod", T.img)

    for name, base, dark, spot in (("milk_cap", (236, 226, 200), (200, 180, 140), (250, 250, 240)),
                                   ("fly_agaric", (210, 40, 36), (236, 230, 210), (250, 250, 250)),
                                   ("chanterelle", (240, 176, 40), (200, 130, 20), (250, 220, 120)),
                                   ("borovik", (130, 82, 44), (236, 224, 200), (240, 200, 60)),
                                   ("pea_soldier", (110, 176, 60), (60, 110, 40), (160, 210, 100)),
                                   ("tsar_gorokh", (110, 176, 60), (176, 40, 40), (240, 200, 60))):
        save_item(f"{name}_spawn_egg", egg(name, base, dark, spot))


def data():
    def loot(name, pools):
        wjson(os.path.join(D, "loot_table", "entities", f"{name}.json"), {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{name}"})

    def drop(item, lo, hi, loot_lo=0, loot_hi=1):
        return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": loot_lo, "max": loot_hi}}]}]}
    loot("milk_cap", [drop(f"{NS}:milk_cap_sap", 0, 1), drop("minecraft:brown_mushroom", 0, 1)])
    loot("fly_agaric", [drop(f"{NS}:fly_agaric_cap", 0, 1), drop("minecraft:red_mushroom", 0, 1)])
    loot("chanterelle", [drop(f"{NS}:chanterelle", 1, 2)])
    loot("borovik", [drop(f"{NS}:borovik_cap", 1, 1, 0, 0), drop("minecraft:brown_mushroom", 2, 4)])
    loot("pea_soldier", [drop(f"{NS}:hard_pea", 0, 2)])
    for kind, t in (("smelting", 200), ("smoking", 100), ("campfire_cooking", 600)):    # 단단한 완두콩 → 삶은 완두콩
        suffix = "" if kind == "smelting" else f"_from_{kind}"
        wjson(os.path.join(D, "recipe", f"boiled_peas{suffix}.json"), {"type": f"minecraft:{kind}", "category": "food",
              "cookingtime": t, "experience": 0.35, "ingredient": f"{NS}:hard_pea", "result": {"id": f"{NS}:boiled_peas"}})
    wjson(os.path.join(D, "recipe", "bone_meal_from_pea_husk.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",     # 껍질 → 비료
          "group": "bonemeal", "ingredients": [f"{NS}:pea_husk"], "result": {"id": "minecraft:bone_meal", "count": 1}})
    loot("tsar_gorokh", [drop(f"{NS}:golden_pea_pod", 1, 1, 0, 0), drop(f"{NS}:hard_pea", 3, 6)])
    for mob, w, lo, hi in (("milk_cap", 12, 2, 4), ("fly_agaric", 6, 1, 2), ("chanterelle", 6, 1, 2), ("borovik", 2, 1, 1)):
        wjson(os.path.join(D, "neoforge", "biome_modifier", f"add_{mob}_spawns.json"), {
            "type": "neoforge:add_spawns", "biomes": ["minecraft:mushroom_fields"],
            "spawners": {"type": f"{NS}:{mob}", "weight": w, "minCount": lo, "maxCount": hi}})


LANG_KO = {
    "entity.animalfolklore.borovik": "보로비크", "entity.animalfolklore.milk_cap": "젖버섯", "entity.animalfolklore.fly_agaric": "광대버섯",
    "entity.animalfolklore.chanterelle": "꾀꼬리버섯", "entity.animalfolklore.tsar_gorokh": "완두콩 차르", "entity.animalfolklore.pea_soldier": "완두콩 병사",
    "entity.animalfolklore.pea": "완두콩",
    "item.animalfolklore.borovik_spawn_egg": "보로비크 생성 알", "item.animalfolklore.milk_cap_spawn_egg": "젖버섯 생성 알",
    "item.animalfolklore.fly_agaric_spawn_egg": "광대버섯 생성 알", "item.animalfolklore.chanterelle_spawn_egg": "꾀꼬리버섯 생성 알",
    "item.animalfolklore.tsar_gorokh_spawn_egg": "완두콩 차르 생성 알", "item.animalfolklore.pea_soldier_spawn_egg": "완두콩 병사 생성 알",
    "item.animalfolklore.hard_pea": "단단한 완두콩", "tooltip.animalfolklore.hard_pea.0": "완두콩 병사가 쏘던 돌처럼 단단한 완두콩. 날로 씹으면 이가 아프다 (구우면 삶은 완두콩)",
    "item.animalfolklore.boiled_peas": "삶은 완두콩", "tooltip.animalfolklore.boiled_peas.0": "꼬투리째 푹 삶아 말랑해진 완두콩. 먹으면 껍질이 남는다",
    "item.animalfolklore.pea_husk": "완두콩 껍질", "tooltip.animalfolklore.pea_husk.0": "알을 다 까먹은 꼬투리. 제작대에 올리면 비료(뼛가루)가 된다",
    "item.animalfolklore.milk_cap_sap": "젖버섯 유액", "tooltip.animalfolklore.milk_cap_sap.0": "어린 젖버섯에서 배어 나온 하얀 즙",
    "item.animalfolklore.fly_agaric_cap": "광대버섯 갓", "tooltip.animalfolklore.fly_agaric_cap.0": "독이 있다며 전쟁에서 빠진 버섯. 먹으면 독과 멀미",
    "item.animalfolklore.chanterelle": "꾀꼬리버섯",
    "item.animalfolklore.borovik_cap": "버섯 왕의 갓", "tooltip.animalfolklore.borovik_cap.0": "보로비크의 큼직한 갓. 먹으면 재생",
    "item.animalfolklore.golden_pea_pod": "황금 완두콩 꼬투리", "tooltip.animalfolklore.golden_pea_pod.0": "완두콩 차르의 꼬투리. 먹으면 성급함 2분",
    "message.animalfolklore.mushroom_war.open": "숲 어딘가에서 나팔 소리가 울린다… 버섯 왕 보로비크와 완두콩 차르의 전쟁이다!",
    "message.animalfolklore.borovik.rally": "보로비크: 버섯들아, 나를 따르라!",
    "message.animalfolklore.tsar_gorokh.volley": "완두콩 차르: 일제히 쏘아라!",
}
LANG_EN = {
    "entity.animalfolklore.borovik": "Borovik", "entity.animalfolklore.milk_cap": "Milk Cap", "entity.animalfolklore.fly_agaric": "Fly Agaric",
    "entity.animalfolklore.chanterelle": "Chanterelle", "entity.animalfolklore.tsar_gorokh": "Tsar Gorokh", "entity.animalfolklore.pea_soldier": "Pea Soldier",
    "entity.animalfolklore.pea": "Pea",
    "item.animalfolklore.borovik_spawn_egg": "Borovik Spawn Egg", "item.animalfolklore.milk_cap_spawn_egg": "Milk Cap Spawn Egg",
    "item.animalfolklore.fly_agaric_spawn_egg": "Fly Agaric Spawn Egg", "item.animalfolklore.chanterelle_spawn_egg": "Chanterelle Spawn Egg",
    "item.animalfolklore.tsar_gorokh_spawn_egg": "Tsar Gorokh Spawn Egg", "item.animalfolklore.pea_soldier_spawn_egg": "Pea Soldier Spawn Egg",
    "item.animalfolklore.hard_pea": "Hard Pea", "tooltip.animalfolklore.hard_pea.0": "A stone-hard pea the pea soldiers shoot. Hard on the teeth raw (cook it into boiled peas)",
    "item.animalfolklore.boiled_peas": "Boiled Peas", "tooltip.animalfolklore.boiled_peas.0": "Peas boiled soft in the pod. Leaves the husk behind",
    "item.animalfolklore.pea_husk": "Pea Husk", "tooltip.animalfolklore.pea_husk.0": "An empty pod. Craft it into fertilizer (bone meal)",
    "item.animalfolklore.milk_cap_sap": "Milk Cap Sap", "tooltip.animalfolklore.milk_cap_sap.0": "White sap from a young milk cap",
    "item.animalfolklore.fly_agaric_cap": "Fly Agaric Cap", "tooltip.animalfolklore.fly_agaric_cap.0": "The mushroom that skipped the war for being poisonous. Poison and nausea",
    "item.animalfolklore.chanterelle": "Chanterelle",
    "item.animalfolklore.borovik_cap": "Mushroom King's Cap", "tooltip.animalfolklore.borovik_cap.0": "Borovik's great cap. Regeneration when eaten",
    "item.animalfolklore.golden_pea_pod": "Golden Pea Pod", "tooltip.animalfolklore.golden_pea_pod.0": "Tsar Gorokh's pod. Haste for 2 minutes",
    "message.animalfolklore.mushroom_war.open": "Horns sound somewhere in the forest... Borovik the mushroom king is at war with Tsar Gorokh!",
    "message.animalfolklore.borovik.rally": "Borovik: Mushrooms, follow me!",
    "message.animalfolklore.tsar_gorokh.volley": "Tsar Gorokh: Fire all at once!",
}


def lang():
    for code, d in (("ko_kr", LANG_KO), ("en_us", LANG_EN)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update(d)
        wjson(p, cur)


if __name__ == "__main__":
    mushroom("milk_cap", (236, 226, 200), (210, 196, 160), None, (240, 236, 222), (210, 200, 180), (236, 220, 180))
    mushroom("fly_agaric", (210, 40, 36), (160, 26, 26), (248, 248, 244), (240, 236, 226), (214, 206, 190), (244, 240, 226))
    mushroom("chanterelle", (240, 176, 40), (206, 136, 24), None, (244, 196, 90), (216, 160, 60), (236, 170, 60),
             extra=lambda part, x, y: (250, 120, 140) if (y == 5 and x in (1, 6)) else None)          # 볼이 발그레 (체면 차림)
    mushroom("borovik", (130, 82, 44), (96, 58, 30), None, (238, 228, 206), (214, 200, 176), (226, 214, 160),
             extra=lambda part, x, y: (90, 60, 36) if (y == 5 and 1 <= x <= 6) else None)             # 콧수염
    pea("pea_soldier"); pea("tsar_gorokh", True)
    items(); data(); lang()
