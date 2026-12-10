# 신수 갑주 5벌·무기 5종 데이터: 장비 자산(빈 층 → 바닐라 평면 방어구는 안 그림), 갑주 아이템 모델, 일반 제작법, 태그, 언어.
# 제작법 (사용자 지정, 2026-12-10): 재료 = 그 신수의 드롭, 가운데 # = 그 신수의 진기.
#   각반  MMM / M#M / M M      갑옷  M#M / MMM / MMM
#   투구  MMM / M#M            장화  M#M / M M        (투구·장화·무기 배치는 Claude 안)
#   무기  기린 지팡이 M#M / .M. / .|.   청룡 장창 ..M / .#. / |..   현무 전투망치 MMM / M#M / .|.
#         주작 활 .M~ / #.~ / .M~      백호 대검 .M. / M#M / .|.      (| 막대기, ~ 실)
import os, json

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
A = os.path.join(ROOT, "src/main/resources/assets/animalfolklore")
D = os.path.join(ROOT, "src/main/resources/data")
NS = "animalfolklore"

SETS = {   # 세트: (재료, 진기, 한국어, 영어)
    "qilin": ("qilin_scale", "qilin_spirit", "기린", "Qilin"),
    "azure_dragon": ("azure_dragon_scale", "azure_dragon_spirit", "청룡", "Azure Dragon"),
    "black_tortoise": ("black_tortoise_shell", "black_tortoise_spirit", "현무", "Black Tortoise"),
    "vermilion": ("vermilion_plume", "vermilion_spirit", "주작", "Vermilion Bird"),
    "white_tiger": ("white_tiger_claw", "white_tiger_spirit", "백호", "White Tiger"),
}
PIECES = {"helmet": (["MMM", "M#M"], "투구", "Helmet", "head_armor"),
          "chestplate": (["M#M", "MMM", "MMM"], "갑옷", "Chestplate", "chest_armor"),
          "leggings": (["MMM", "M#M", "M M"], "각반", "Leggings", "leg_armor"),
          "boots": (["M#M", "M M"], "장화", "Boots", "foot_armor")}
WEAPONS = {   # 아이템: (세트, 배치, 한국어, 영어, 설명 ko, en)
    "qilin_staff": ("qilin", ["M#M", " M ", " | "], "기린 지팡이", "Qilin Staff", "피해 16 · 공격 속도 1.6", "16 damage · 1.6 attack speed"),
    "azure_dragon_spear": ("azure_dragon", ["  M", " # ", "|  "], "청룡 장창", "Azure Dragon Spear", "피해 12 · 공격 속도 1.4 · 닿는 거리 +1.5", "12 damage · 1.4 attack speed · +1.5 reach"),
    "black_tortoise_hammer": ("black_tortoise", ["MMM", "M#M", " | "], "현무 전투망치", "Black Tortoise War Hammer", "피해 16 · 공격 속도 0.9", "16 damage · 0.9 attack speed"),
    "vermilion_bow": ("vermilion", [" M~", "# ~", " M~"], "주작 활", "Vermilion Bow", "화살 피해 1.5배, 쏜 화살에 불이 붙는다", "Arrows deal 1.5x damage and are set on fire"),
    "white_tiger_greatsword": ("white_tiger", [" M ", "M#M", " | "], "백호 대검", "White Tiger Greatsword", "피해 14 · 공격 속도 1.2", "14 damage · 1.2 attack speed"),
}
DESC = {"qilin": ("금빛 비늘에 옥과 구름, 가지 뿔을 단 기린의 갑주", "Qilin armor of golden scales, jade, clouds and branching antlers"),
        "azure_dragon": ("푸른 비늘에 은 뿔, 어깨에 용머리를 얹은 청룡의 갑주", "Azure Dragon armor of blue scales, silver horns and dragon-head pauldrons"),
        "black_tortoise": ("검은 등갑에 금 테, 투구에 뱀이 똬리 튼 현무의 갑주", "Black Tortoise armor of dark shell plates, gold rims and a coiled serpent"),
        "vermilion": ("붉은 깃털이 겹겹이 타오르는 주작의 갑주", "Vermilion Bird armor of layered blazing feathers"),
        "white_tiger": ("흰 털에 검은 줄, 호랑이 머리 투구를 쓴 백호의 갑주", "White Tiger armor of striped white fur and a tiger-head helm")}

def wjson(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "w", encoding="utf-8").write(json.dumps(obj, ensure_ascii=False, indent=2) + "\n")

def tag_add(path, values):
    cur = json.load(open(path, encoding="utf-8")) if os.path.exists(path) else {"replace": False, "values": []}
    for v in values:
        if v not in cur["values"]: cur["values"].append(v)
    wjson(path, cur)

def main():
    lang_ko, lang_en = {}, {}
    for s, (mat, spirit, ko, en) in SETS.items():
        # 장비 자산 파일(assets/animalfolklore/equipment/beast_*.json)은 일부러 두지 않는다: 없으면 바닐라 방어구 층은 아무것도 그리지 않고 입체 모델만 보인다
        tag_add(os.path.join(D, NS, "tags/item", f"repairs_{s}_guard.json"), [f"{NS}:{mat}"])
        for piece, (pattern, pko, pen, vtag) in PIECES.items():
            name = f"{s}_guard_{piece}"
            wjson(os.path.join(A, "models/item", name + ".json"), {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/{name}"}})
            wjson(os.path.join(A, "items", name + ".json"), {"model": {"type": "minecraft:model", "model": f"{NS}:item/{name}"}})
            wjson(os.path.join(D, NS, "recipe", name + ".json"), {"type": "minecraft:crafting_shaped", "category": "equipment", "pattern": pattern,
                  "key": {"M": f"{NS}:{mat}", "#": f"{NS}:{spirit}"}, "result": {"id": f"{NS}:{name}", "count": 1}})
            tag_add(os.path.join(D, "minecraft/tags/item", vtag + ".json"), [f"{NS}:{name}"])
            lang_ko[f"item.{NS}.{name}"] = f"{ko} 갑주 {pko}"; lang_en[f"item.{NS}.{name}"] = f"{en} Guard {pen}"
            lang_ko[f"tooltip.{NS}.{name}.0"] = DESC[s][0]; lang_en[f"tooltip.{NS}.{name}.0"] = DESC[s][1]
    for w, (s, pattern, ko, en, dko, den) in WEAPONS.items():
        mat, spirit = SETS[s][0], SETS[s][1]
        key = {"M": f"{NS}:{mat}", "#": f"{NS}:{spirit}"}
        if "|" in "".join(pattern): key["|"] = "minecraft:stick"
        if "~" in "".join(pattern): key["~"] = "minecraft:string"
        wjson(os.path.join(D, NS, "recipe", w + ".json"), {"type": "minecraft:crafting_shaped", "category": "equipment", "pattern": pattern,
              "key": key, "result": {"id": f"{NS}:{w}", "count": 1}})
        lang_ko[f"item.{NS}.{w}"] = ko; lang_en[f"item.{NS}.{w}"] = en
        lang_ko[f"tooltip.{NS}.{w}.0"] = dko; lang_en[f"tooltip.{NS}.{w}.0"] = den
    melee = [f"{NS}:{w}" for w in WEAPONS if w != "vermilion_bow"]
    tag_add(os.path.join(D, "minecraft/tags/item/swords.json"), melee)
    tag_add(os.path.join(D, "minecraft/tags/item/enchantable/bow.json"), [f"{NS}:vermilion_bow"])
    tag_add(os.path.join(D, "minecraft/tags/item/enchantable/durability.json"), [f"{NS}:vermilion_bow"])
    for code, extra in (("ko_kr", lang_ko), ("en_us", lang_en)):
        p = os.path.join(A, "lang", code + ".json")
        cur = json.load(open(p, encoding="utf-8")); cur.update(extra)
        wjson(p, cur)

if __name__ == "__main__":
    main()
