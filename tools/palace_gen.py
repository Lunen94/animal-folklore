# 용궁: 용왕·메기 신하 텍스처 + 아이템 + 루트테이블 + 구조물 정의 + 번역. 템플릿은 yonggung_gen.py
# 실행: python3 tools/palace_gen.py  (저장소 루트에서)
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, faces, mix, wjson, save_item, outline, egg
from sea_mobs_gen import paint

GOLD, GOLD_D = (238, 196, 60), (176, 128, 30)


# ------------------------------------------------------------------ 용왕 (128x128)
def dragon_king():
    T = Tex(128, 128, 1219)
    SC, SC_D, SC_L = (52, 132, 112), (30, 88, 76), (120, 190, 160)        # 청록 비늘
    BELLY = (222, 206, 150)
    RED, RED_D = (176, 34, 38), (120, 18, 24)
    EYE = (250, 210, 40)

    def scale(x, y):
        return SC_L if (x + 2 * y) % 6 == 0 else SC if (x * 3 + y) % 5 else SC_D

    def skull(k, x, y, w, h):
        if k == "north":
            if y in (3, 4) and x in (1, 2, 5, 6):
                return (20, 20, 20) if x in (2, 5) and y == 4 else EYE      # 노란 눈
            if y == 2 and 1 <= x <= 6: return SC_D                          # 굵은 눈썹
        return scale(x, y)
    paint(T, 0, 0, 8, 8, 8, skull)

    def snout(k, x, y, w, h):
        if k == "north" and y == 1 and x in (1, 4): return (20, 30, 26)    # 콧구멍
        if k == "bottom": return BELLY
        if k in ("west", "east") and y == h - 1: return (240, 236, 220) if x % 2 else (90, 20, 20)   # 이빨
        return scale(x, y)
    paint(T, 32, 0, 6, 4, 5, snout)
    paint(T, 32, 10, 5, 2, 5, lambda k, x, y, w, h: (240, 236, 220) if (k != "bottom" and y == 0 and x % 2) else BELLY if k == "bottom" else SC_D)
    paint(T, 56, 0, 1, 6, 1, lambda k, x, y, w, h: mix((236, 220, 170), (150, 120, 70), y / 6))   # 뿔
    paint(T, 64, 0, 10, 12, 0, lambda k, x, y, w, h: None if (y > 8 and (x + y) % 3 == 0) else
          mix((240, 240, 236), (200, 210, 220), y / 12) if (x + y) % 2 else (180, 190, 200))     # 흰 갈기
    # 면류관: 검은 판, 금 테, 앞뒤로 구슬 줄
    def crown(k, x, y, w, h):
        if k == "top": return (20, 20, 26) if 1 <= x <= 8 and 1 <= y <= 8 else GOLD
        return GOLD if y == 0 else (24, 24, 30)
    paint(T, 84, 0, 10, 2, 10, crown)
    paint(T, 64, 12, 10, 4, 0, lambda k, x, y, w, h: ((230, 60, 60) if y % 2 == 0 else (240, 210, 60) if x % 3 == 0 else (90, 160, 230)) if x % 2 == 0 else None)
    paint(T, 0, 120, 8, 1, 0, lambda k, x, y, w, h: mix((240, 220, 160), (220, 200, 140), x / 8))   # 수염
    paint(T, 100, 18, 4, 6, 0, lambda k, x, y, w, h: None if (y > 3 and x in (0, 3)) else (236, 236, 230))   # 턱수염

    # 곤룡포: 붉은 비단, 가슴·어깨에 금 오조룡 보, 허리에 옥대
    def torso(k, x, y, w, h):
        if y in (8, 9): return GOLD if x % 3 else (60, 140, 110)       # 옥대
        if k == "north":
            r = math.hypot(x - 4.5, y - 4.0)
            if r <= 3.2: return GOLD if (r > 2.4 or (x + y) % 3 == 0) else (60, 40, 40) if r < 1 else GOLD_D   # 용 보(둥근 흉배)
            if abs(x - 4.5) < 1 and y < 3: return (240, 236, 226)     # 깃
        if k in ("west", "east") and 2 <= y <= 5 and 1 <= x <= 4: return GOLD if (x + y) % 2 else GOLD_D   # 어깨 보
        return RED if (x + y * 3) % 7 else RED_D
    paint(T, 0, 18, 10, 12, 6, torso)

    def skirt(k, x, y, w, h):
        if y >= h - 2: return (36, 60, 120) if (x + y) % 2 else (24, 44, 96)    # 아래 단: 남색 물결
        if y == h - 3: return GOLD
        return RED if (x * 2 + y) % 9 else RED_D
    paint(T, 0, 38, 12, 10, 8, skirt)

    def sleeve(k, x, y, w, h):
        if y >= h - 2: return (226, 206, 170) if k != "bottom" else (226, 206, 170)   # 손
        if y == h - 3: return GOLD
        return RED if (x + y) % 5 else RED_D
    paint(T, 40, 18, 4, 12, 5, sleeve)
    paint(T, 60, 18, 4, 12, 5, sleeve)
    paint(T, 80, 18, 1, 14, 1, lambda k, x, y, w, h: GOLD if (y < 3 or y % 4 == 0) else GOLD_D)   # 홀
    paint(T, 86, 18, 3, 3, 3, lambda k, x, y, w, h: (255, 250, 236) if (x + y) % 3 == 0 else (236, 230, 214))   # 여의주
    paint(T, 42, 38, 4, 2, 5, lambda k, x, y, w, h: (30, 30, 34) if y == h - 1 else (60, 46, 40))   # 신(목화)
    T.img.save(os.path.join(A, "textures", "entity", "dragon_king.png"))


# ------------------------------------------------------------------ 메기 신하 (64x64)
def catfish_minister():
    T = Tex(64, 64, 912)
    SK, SK_D, BELLY = (98, 92, 70), (66, 60, 46), (190, 180, 150)
    ROBE, ROBE_D = (36, 48, 104), (24, 32, 74)

    def head(k, x, y, w, h):
        if k == "north":
            if y == 2 and x in (1, 7): return (16, 16, 16)               # 양옆으로 벌어진 작은 눈
            if y == 2 and x in (0, 8): return (220, 210, 170)
            if y == 5 and 1 <= x <= 7: return (40, 30, 30)                # 넓은 입
            if y == 6 and 1 <= x <= 7: return BELLY
            return SK if (x + y) % 4 else SK_D
        if k == "bottom": return BELLY
        return SK if (x * 2 + y) % 5 else SK_D
    paint(T, 0, 0, 9, 7, 9, head)
    paint(T, 40, 0, 1, 1, 7, lambda k, x, y, w, h: mix(SK_D, (140, 130, 100), (x + y) / 8))    # 수염
    # 사모: 검은 비단, 날개
    paint(T, 0, 16, 6, 4, 6, lambda k, x, y, w, h: (22, 22, 26) if (x + y) % 3 else (36, 36, 42))
    paint(T, 24, 16, 16, 3, 0, lambda k, x, y, w, h: None if (x in (6, 7, 8, 9)) else (26, 26, 30) if (x + y) % 2 else (40, 40, 46))
    # 단령: 남색, 가슴에 흉배(학), 각대
    def torso(k, x, y, w, h):
        if y == 8: return (180, 150, 70) if x % 2 else (140, 110, 50)     # 각대
        if k == "north" and 2 <= x <= 5 and 2 <= y <= 6:
            if (x, y) in ((3, 3), (4, 3), (3, 4), (2, 5), (5, 5)): return (240, 240, 236)   # 흰 학
            return (30, 30, 70) if x in (2, 5) or y in (2, 6) else (60, 70, 140)
        if k == "north" and y < 2 and abs(x - 3.5) < 1.5: return (240, 240, 232)   # 둥근 깃 안 흰 동정
        return ROBE if (x + y * 2) % 7 else ROBE_D
    paint(T, 0, 28, 8, 12, 5, torso)
    paint(T, 26, 28, 9, 11, 6, lambda k, x, y, w, h: ROBE if (x + y) % 6 else ROBE_D)
    def sleeve(k, x, y, w, h):
        if y >= h - 1: return SK
        return ROBE if (x + y) % 5 else ROBE_D
    paint(T, 0, 46, 4, 11, 4, sleeve)
    paint(T, 16, 46, 4, 11, 4, sleeve)
    paint(T, 32, 46, 2, 5, 1, lambda k, x, y, w, h: (236, 226, 200))          # 홀(상아)
    paint(T, 40, 46, 3, 1, 4, lambda k, x, y, w, h: (24, 24, 28))              # 목화
    T.img.save(os.path.join(A, "textures", "entity", "catfish_minister.png"))


# ------------------------------------------------------------------ 아이템
def items():
    T = Tex(16, 16, 501)                                     # 용궁의 영약: 푸른 병, 금 마개, 물결
    for x in range(16):
        for y in range(16):
            if 6 <= x <= 9 and 1 <= y <= 3: T.px(x, y, GOLD if y < 3 else GOLD_D, 3)
            if 7 <= x <= 8 and 4 <= y <= 5: T.px(x, y, (190, 220, 230), 3)
            dx, dy = (x - 7.5) / 5.2, (y - 10.5) / 5.0
            if dx * dx + dy * dy <= 1 and y >= 6:
                c = (40, 150, 200) if (y + (x // 2)) % 4 else (150, 230, 240)
                if y < 8: c = (200, 236, 244)
                T.px(x, y, c, 4)
    T.px(5, 9, (255, 255, 255), 0); T.px(5, 10, (230, 250, 255), 0)
    outline(T)
    save_item("yonggung_elixir", T.img)

    T = Tex(16, 16, 77)                                      # 여의주: 빛나는 진주와 불꽃 무늬
    for x in range(16):
        for y in range(16):
            d = math.hypot(x - 7.5, y - 8.5)
            if d <= 5.5:
                c = mix((255, 252, 240), (200, 210, 236), d / 6)
                if math.hypot(x - 6, y - 6.5) < 1.6: c = (255, 255, 255)
                a = math.atan2(y - 8.5, x - 7.5)
                if 3.5 < d and (math.sin(a * 5) > 0.6): c = (250, 190, 70)
                T.px(x, y, c, 2)
    outline(T, (60, 50, 40))
    save_item("dragon_pearl", T.img)

    save_item("dragon_king_spawn_egg", egg("dragon_king", (176, 34, 38), (52, 132, 112), (238, 196, 60)))
    save_item("catfish_minister_spawn_egg", egg("catfish_minister", (36, 48, 104), (98, 92, 70), (22, 22, 26)))


# ------------------------------------------------------------------ 데이터
def data():
    wjson(os.path.join(D, "loot_table", "entities", "dragon_king.json"), {"type": "minecraft:entity", "random_sequence": f"{NS}:entities/dragon_king", "pools": [
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:dragon_pearl"}]},
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:mermaid_tear",
                                  "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 3, "max": 6}}]}]},
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "minecraft:gold_ingot",
                                  "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 8, "max": 16}}]}]},
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "minecraft:heart_of_the_sea"}]},
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:turtle_ship_capsule"}]}]})   # 거북선은 용궁 보상으로만
    wjson(os.path.join(D, "loot_table", "entities", "catfish_minister.json"), {"type": "minecraft:entity", "random_sequence": f"{NS}:entities/catfish_minister", "pools": [
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "minecraft:cod",
                                  "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 0, "max": 1}}]}]}]})
    wjson(os.path.join(D, "tags", "worldgen", "biome", "has_structure", "yonggung.json"),
          {"values": [f"minecraft:{b}" for b in ("deep_lukewarm_ocean", "deep_ocean", "deep_cold_ocean")]})
    wjson(os.path.join(D, "worldgen", "structure", "yonggung.json"), {
        "type": f"{NS}:yonggung", "biomes": f"#{NS}:has_structure/yonggung", "step": "surface_structures",
        "spawn_overrides": {"monster": {"bounding_box": "full", "spawns": []},
                            "water_creature": {"bounding_box": "full", "spawns": [{"type": "minecraft:dolphin", "weight": 1, "minCount": 1, "maxCount": 2}]},
                            "water_ambient": {"bounding_box": "full", "spawns": [{"type": "minecraft:tropical_fish", "weight": 4, "minCount": 4, "maxCount": 8},
                                                                                   {"type": f"{NS}:mackerel", "weight": 2, "minCount": 3, "maxCount": 6}]}},
        "terrain_adaptation": "none"})
    wjson(os.path.join(D, "worldgen", "structure_set", "yonggungs.json"), {
        "placement": {"type": "minecraft:random_spread", "salt": 520417193, "separation": 20, "spacing": 52,
                      "exclusion_zone": {"other_set": f"{NS}:black_tortoise_temples", "chunk_count": 8}},
        "structures": [{"structure": f"{NS}:yonggung", "weight": 1}]})


LANG_KO = {
    "entity.animalfolklore.dragon_king": "용왕", "entity.animalfolklore.catfish_minister": "메기 신하",
    "entity.animalfolklore.dragon_king.guard": "용궁 수병",
    "item.animalfolklore.dragon_king_spawn_egg": "용왕 생성 알", "item.animalfolklore.catfish_minister_spawn_egg": "메기 신하 생성 알",
    "item.animalfolklore.yonggung_elixir": "용궁의 영약",
    "tooltip.animalfolklore.yonggung_elixir.0": "용궁 메기 신하가 토끼발을 받고 내어 준 영약",
    "tooltip.animalfolklore.yonggung_elixir.1": "해로운 효과를 씻고 재생 II·수중 호흡·야간 투시·돌고래의 은총",
    "tooltip.animalfolklore.yonggung_elixir.2": "마시면 최대 체력 +1칸 (최대 6번)",
    "item.animalfolklore.dragon_pearl": "여의주",
    "tooltip.animalfolklore.dragon_pearl.0": "용왕이 손에 쥐고 있던 구슬",
    "tooltip.animalfolklore.dragon_pearl.1": "지니고 물에 들면 숨이 막히지 않고 빨리 헤엄치며, 물속이 밝게 보인다",
    "life_source.animalfolklore.yonggung": "용궁의 영약",
    "message.animalfolklore.dragon_king.talk.0": "용왕: 먼 길을 왔구나, 뭍의 손님. 용궁에 온 것을 환영하노라.",
    "message.animalfolklore.dragon_king.talk.1": "용왕: 예전에 병이 들어 토끼의 간을 구하려 한 적이 있었지… 그 토끼, 참으로 꾀가 많았느니라.",
    "message.animalfolklore.dragon_king.talk.2": "용왕: 토끼를 만나거든 발 하나만 얻어 오너라. 신하가 영약으로 갚아 줄 것이다.",
    "message.animalfolklore.dragon_king.talk.3": "용왕: 내 신하들을 해치는 자는 이 바다가 용서치 않으리라.",
    "message.animalfolklore.dragon_king.rabbit_foot": "용왕: 오오, 토끼발이로구나! 그것은 저기 메기 신하에게 건네거라.",
    "message.animalfolklore.dragon_king.angry": "용왕이 노하였다! 바닷물이 들끓는다…",
    "message.animalfolklore.dragon_king.summon": "용왕: 수병들아, 나오너라!",
    "message.animalfolklore.dragon_king.death": "용왕이 쓰러졌다. 용궁에 긴 물결이 인다…",
    "message.animalfolklore.catfish_minister.hint": "메기 신하: 토끼의… 아니, 토끼발을 가져오시면 용궁의 영약을 드리지요.",
    "message.animalfolklore.catfish_minister.trade": "메기 신하: 간은 아니지만… 용왕님께서 기뻐하실 겁니다. 영약을 받으시지요.",
    "jade.animalfolklore.tier.dragon_king": "사방신급",
}
LANG_EN = {
    "entity.animalfolklore.dragon_king": "Dragon King", "entity.animalfolklore.catfish_minister": "Catfish Minister",
    "entity.animalfolklore.dragon_king.guard": "Palace Guard",
    "item.animalfolklore.dragon_king_spawn_egg": "Dragon King Spawn Egg", "item.animalfolklore.catfish_minister_spawn_egg": "Catfish Minister Spawn Egg",
    "item.animalfolklore.yonggung_elixir": "Elixir of the Dragon Palace",
    "tooltip.animalfolklore.yonggung_elixir.0": "Given by the catfish minister in exchange for a rabbit's foot",
    "tooltip.animalfolklore.yonggung_elixir.1": "Cleanses harmful effects; Regeneration II, Water Breathing, Night Vision, Dolphin's Grace",
    "tooltip.animalfolklore.yonggung_elixir.2": "+1 max heart when drunk (up to 6)",
    "item.animalfolklore.dragon_pearl": "Dragon Pearl",
    "tooltip.animalfolklore.dragon_pearl.0": "The pearl the Dragon King held",
    "tooltip.animalfolklore.dragon_pearl.1": "Carried in water: breathe, swim fast, and see clearly underwater",
    "life_source.animalfolklore.yonggung": "Elixir of the Dragon Palace",
    "message.animalfolklore.dragon_king.talk.0": "Dragon King: You came a long way, guest from the land. Welcome to the Dragon Palace.",
    "message.animalfolklore.dragon_king.talk.1": "Dragon King: Once, when I fell ill, I sought a rabbit's liver... that rabbit was clever indeed.",
    "message.animalfolklore.dragon_king.talk.2": "Dragon King: If you meet a rabbit, bring me its foot. My minister will repay you with an elixir.",
    "message.animalfolklore.dragon_king.talk.3": "Dragon King: The sea will not forgive those who harm my ministers.",
    "message.animalfolklore.dragon_king.rabbit_foot": "Dragon King: Oh, a rabbit's foot! Hand it to my catfish minister over there.",
    "message.animalfolklore.dragon_king.angry": "The Dragon King is enraged! The sea begins to boil...",
    "message.animalfolklore.dragon_king.summon": "Dragon King: Guards, come forth!",
    "message.animalfolklore.dragon_king.death": "The Dragon King has fallen. A long wave rolls through the palace...",
    "message.animalfolklore.catfish_minister.hint": "Catfish Minister: Bring me a rabbit's... foot, and I shall give you the palace elixir.",
    "message.animalfolklore.catfish_minister.trade": "Catfish Minister: Not a liver, but... His Majesty will be pleased. Please, take the elixir.",
    "jade.animalfolklore.tier.dragon_king": "Guardian",
}


def lang():
    for code, d in (("ko_kr", LANG_KO), ("en_us", LANG_EN)):
        p = os.path.join(A, "lang", f"{code}.json")
        import json
        cur = json.load(open(p, encoding="utf-8"))
        d = {k: v for k, v in d.items() if not k.startswith("jade.")}
        cur.update(d)
        wjson(p, cur)


if __name__ == "__main__":
    dragon_king(); catfish_minister(); items(); data(); lang()
