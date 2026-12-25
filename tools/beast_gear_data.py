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
    "qilin_staff": ("qilin", ["M#M", " M ", " | "], "기린 지팡이", "Qilin Staff", "기린의 기운을 다루는 지팡이 (직접 때리지 않는다)", "A staff that wields the Qilin's energy (it never strikes directly)"),
    "azure_dragon_staff": ("azure_dragon", ["M#M", " M ", " | "], "청룡 스테프", "Azure Dragon Staff", "여의주로 번개를 부리는 스테프 (직접 때리지 않는다)", "A staff whose dragon pearl commands lightning (it never strikes directly)"),
    "black_tortoise_hammer": ("black_tortoise", ["MMM", "M#M", " | "], "현무 전투망치", "Black Tortoise War Hammer", "피해 16 · 공격 속도 0.9", "16 damage · 0.9 attack speed"),
    "vermilion_bow": ("vermilion", [" M~", "# ~", " M~"], "주작 활", "Vermilion Bow", "화살 피해 1.5배, 쏜 화살에 불이 붙는다", "Arrows deal 1.5x damage and are set on fire"),
    "white_tiger_claws": ("white_tiger", ["M M", "M#M", " M "], "백호 클로", "White Tiger Claws", "짧고 빠른 주먹 공격 · 피해 9 · 공격 속도 2.0", "Short, fast punches · 9 damage · 2.0 attack speed"),
}
DESC = {"qilin": ("금빛 비늘에 옥과 구름, 가지 뿔을 단 기린의 갑주", "Qilin armor of golden scales, jade, clouds and branching antlers"),
        "azure_dragon": ("은 뿔과 옥빛 갈기의 두건, 옥빛 비늘을 두른 청룡 마법사의 로브", "Azure Dragon mage robes: a horned hood with jade mane and jade-scaled vestments"),
        "black_tortoise": ("뱀이 똬리 튼 통투구와 둥근 등갑을 두른 현무 중갑전사의 갑주", "Black Tortoise heavy armor: a snake-crowned great helm and domed shell plates"),
        "vermilion": ("깃털 볏 모자와 깃털 어깨, 등에 화살통을 멘 주작 궁수의 경갑", "Vermilion archer light armor: a feather-crested cap, feathered shoulders and a quiver on the back"),
        "white_tiger": ("호랑이 귀 머리띠에 흰 도복과 은 어깨판을 두른 백호 무투가의 옷", "White Tiger martial artist garb: a tiger-eared headband, white gi and silver shoulder plates")}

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
    # 기린 지팡이 능력 설명 (QilinStaff)
    extra = [("좌클릭: 휘두를 때마다 옥에서 금빛·옥빛 기린의 기운이 약 16칸 날아간다 (피해 30)", "Left click: every swing fires golden-jade Qilin energy about 16 blocks (30 damage)"),
             ("우클릭 1초: 기를 모아 바닥을 내려찍으면 등 뒤에서 길이 15칸짜리 거대한 기린의 영혼이 50칸을 달려나간다 (피해 50, 10초마다)", "Hold right click 1s: slam the ground and a giant 15-block Qilin spirit charges 50 blocks forward from behind you (50 damage, every 10 s)"),
             ("대길: 기운이 적을 맞히면 20% 로 나에게 이로운 효과 하나 (10초)", "Great Fortune: 20% on hit to gain a random blessing (10 s)"),
             ("황룡의 분노: 기운이 적을 맞히면 20% 로 마비·출혈·화상·빙결 중 하나", "Yellow Dragon's Wrath: 20% on hit to inflict paralysis, bleeding, burning or freezing")]
    for i, (ko, en) in enumerate(extra, start=1):
        lang_ko[f"tooltip.{NS}.qilin_staff.{i}"] = ko; lang_en[f"tooltip.{NS}.qilin_staff.{i}"] = en
    azure = [("좌클릭: 바라보는 곳(최대 36칸)에서 번개가 터진다 (둘레 2.5칸 번개 피해 12, 마크 낙뢰·불은 없음)", "Left click: lightning bursts where you look, up to 36 blocks (12 lightning damage in 2.5 blocks, no vanilla bolt or fire)"),
             ("우클릭 유지: 바라보는 방향으로 청룡의 브레스 (약 14칸, 0.5초마다 피해 6, 최대 3초, 12초마다)", "Hold right click: Azure Dragon breath ahead (about 14 blocks, 6 damage every 0.5 s, up to 3 s, every 12 s)")]
    for i, (ko, en) in enumerate(azure, start=1):
        lang_ko[f"tooltip.{NS}.azure_dragon_staff.{i}"] = ko; lang_en[f"tooltip.{NS}.azure_dragon_staff.{i}"] = en
    lang_ko[f"message.{NS}.qilin_staff.fortune"] = "대길!"; lang_en[f"message.{NS}.qilin_staff.fortune"] = "Great Fortune!"
    lang_ko[f"entity.{NS}.qilin_bolt"] = "기린의 기운"; lang_en[f"entity.{NS}.qilin_bolt"] = "Qilin Energy"
    lang_ko[f"entity.{NS}.qilin_spirit"] = "기린의 영혼"; lang_en[f"entity.{NS}.qilin_spirit"] = "Qilin Spirit"
    melee = [f"{NS}:{w}" for w in WEAPONS if w != "vermilion_bow"]
    tag_add(os.path.join(D, "minecraft/tags/item/swords.json"), [m for m in melee if not m.endswith("_staff")])   # 지팡이는 animalfolklore:enchantable/magic_weapon
    tag_add(os.path.join(D, "minecraft/tags/item/enchantable/bow.json"), [f"{NS}:vermilion_bow"])
    tag_add(os.path.join(D, "minecraft/tags/item/enchantable/durability.json"), [f"{NS}:vermilion_bow"])
    for code, extra in (("ko_kr", lang_ko), ("en_us", lang_en)):
        p = os.path.join(A, "lang", code + ".json")
        cur = json.load(open(p, encoding="utf-8")); cur.update(extra)
        wjson(p, cur)

if __name__ == "__main__":
    main()
