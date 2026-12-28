# 니드호그의 일곱 뱀: 거대 구렁이 텍스처를 뱀마다 다른 빛깔로 다시 칠함 + 생성 알 + 빈 루트 + 번역
# 실행: python3 tools/nid_serpents_gen.py (저장소 루트에서)
import json, os, sys
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, wjson, save_item, egg
from serpent_skins import paint_skin

S = [  # id, 한글, 영어, 어두운 색, 밝은 색, 무늬 색
    ("goinn", "고인", "Góinn", (40, 60, 30), (120, 150, 70), (200, 190, 60)),
    ("moinn", "모인", "Móinn", (50, 40, 30), (130, 110, 80), (90, 60, 120)),
    ("grafvitnir", "그라프비트니르", "Grafvitnir", (40, 40, 46), (120, 120, 130), (190, 60, 50)),
    ("grabakr", "그라바크", "Grábakr", (70, 72, 76), (160, 164, 170), (60, 60, 64)),
    ("grafvolludr", "그라프볼루드", "Grafvölluðr", (30, 50, 40), (90, 140, 110), (220, 220, 120)),
    ("ofnir", "오프니르", "Ófnir", (60, 30, 30), (150, 70, 50), (240, 160, 60)),
    ("svafnir", "스바프니르", "Sváfnir", (24, 24, 50), (80, 80, 150), (200, 200, 240)),
]


# 니드호그가 불러내는 뱀의 드랍: 다른 데서도 얻는 잡템 (사용자 결정 2026-12-28). 허물은 엘리트 30%, 상급 엘리트 70%
JUNK = {"goinn": ("spider_eye", 1, 2), "moinn": ("coal", 1, 2), "grafvitnir": ("leather", 1, 2), "grabakr": ("iron_nugget", 2, 4),
        "grafvolludr": ("spider_eye", 2, 3), "ofnir": ("leather", 2, 3), "svafnir": ("phantom_membrane", 1, 2)}


def drops(i):
    item, lo, hi = JUNK[i]
    chance = 0.7 if i in ("grafvolludr", "ofnir", "svafnir") else 0.3
    return {"type": "minecraft:entity", "pools": [
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"minecraft:{item}", "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": 0, "max": 1}}]}]},
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "animalfolklore:giant_serpent_slough"}], "conditions": [
            {"condition": "minecraft:random_chance_with_enchanted_bonus", "enchantment": "minecraft:looting", "unenchanted_chance": chance,
             "enchanted_chance": {"type": "minecraft:linear", "base": round(chance + 0.05, 2), "per_level_above_first": 0.05}}]}],
        "random_sequence": f"animalfolklore:entities/{i}"}


def recolor(src, dark, light, mark):
    im = src.convert("RGBA").copy()
    px = im.load()
    for x in range(im.width):
        for y in range(im.height):
            r, g, b, a = px[x, y]
            if a == 0: continue
            l = (r * 0.3 + g * 0.59 + b * 0.11) / 255
            if max(r, g, b) - min(r, g, b) > 70 and l > 0.45:   # 원래 무늬·눈처럼 색이 짙은 곳
                c = mark
            else:
                c = tuple(int(dark[i] + (light[i] - dark[i]) * l) for i in range(3))
            px[x, y] = c + (a,)
    return im


if __name__ == "__main__":
    src = Image.open(os.path.join(A, "textures", "entity", "giant_serpent.png"))
    ko = json.load(open(os.path.join(A, "lang", "ko_kr.json"), encoding="utf-8"))
    en = json.load(open(os.path.join(A, "lang", "en_us.json"), encoding="utf-8"))
    for i, k, e, dk, lt, mk in S:
        paint_skin(i)   # 무늬는 serpent_skins.py
        save_item(f"{i}_spawn_egg", egg(i, lt, dk, mk))
        wjson(os.path.join(D, "loot_table", "entities", f"{i}.json"), drops(i))
        ko[f"entity.{NS}.{i}"] = k; ko[f"item.{NS}.{i}_spawn_egg"] = f"{k} 생성 알"
        en[f"entity.{NS}.{i}"] = e; en[f"item.{NS}.{i}_spawn_egg"] = f"{e} Spawn Egg"
    ko[f"message.{NS}.nidhogg.doom"] = "세상의 종말 — 니드호그의 숨이 둘레를 시들게 한다"
    ko[f"message.{NS}.nidhogg.serpents"] = "뿌리를 함께 갉던 일곱 뱀이 땅에서 솟아오른다!"
    en[f"message.{NS}.nidhogg.doom"] = "Ragnarök — Níðhöggr's breath withers all around"
    en[f"message.{NS}.nidhogg.serpents"] = "The seven serpents that gnaw the root burst from the ground!"
    wjson(os.path.join(A, "lang", "ko_kr.json"), ko); wjson(os.path.join(A, "lang", "en_us.json"), en)
    print("ok")
