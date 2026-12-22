# 영혼 노리개 · 영물: 아이템 그림, 조합법, Curios 태그, 번역.  python3 tools/pet_gen.py
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, wjson, save_item, outline

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")

# 노리개: 매듭 + 옥 구슬 + 오색 술
T = Tex(16, 16, 7)
for y in range(1, 4):
    T.px(7, y, (200, 40, 40), 2); T.px(8, y, (200, 40, 40), 2)
for x in range(5, 11):
    for y in range(3, 6):
        if abs(x - 7.5) + abs(y - 4) < 3: T.px(x, y, (220, 50, 50), 3)   # 매듭
for x in range(5, 11):
    for y in range(6, 10):
        if math.hypot(x - 7.5, y - 7.8) < 2.4: T.px(x, y, (90, 200, 160) if (x + y) % 3 else (190, 250, 220), 3)   # 옥
cols = [(60, 120, 230), (230, 60, 50), (240, 240, 240), (40, 34, 50), (238, 196, 60)]
for i, x in enumerate(range(5, 11)):
    for y in range(10, 15 - (i % 2)):
        T.px(x, y, cols[i % 5], 3)   # 술
outline(T, (40, 20, 20)); save_item("spirit_norigae", T.img)

wjson(os.path.join(D, "recipe", "spirit_norigae.json"), {"type": "minecraft:crafting_shaped", "category": "misc",
      "pattern": ["CHC", "MAM", "C C"], "key": {"C": f"{NS}:alux_clay", "H": f"{NS}:saci_cap", "M": f"{NS}:mermaid_scale", "A": "minecraft:amethyst_shard"},
      "result": {"id": f"{NS}:spirit_norigae", "count": 1}})
p = os.path.join(RES, "data", "curios", "tags", "item", "charm.json")
d = json.load(open(p))
if f"{NS}:spirit_norigae" not in d["values"]:
    d["values"].append(f"{NS}:spirit_norigae")
wjson(p, d)

ko = {
    "item.animalfolklore.spirit_norigae": "영혼 노리개",
    "tooltip.animalfolklore.spirit_norigae.0": "부적 칸에 걸고 영물이 될 몹을 잡으면 혼이 쌓여 그 영물이 되살아난다",
    "tooltip.animalfolklore.spirit_norigae.1": "G: 영혼 목록 · 다른 손에 혼(아이템)을 쥐고 우클릭: 깨우기·먹이기",
    "key.animalfolklore.spirits": "영혼 목록 (영혼 노리개)", "key.category.animalfolklore.spirits": "설화 속 동물들: 영물",
    "screen.animalfolklore.spirits": "영혼 노리개", "screen.animalfolklore.spirits.resting": " — 쉬는 중 %s초",
    "screen.animalfolklore.spirits.empty": "깃든 영혼이 없다. 노리개를 건 채 사방신·기린·필방·육오·라이주·대지거북·해태를 잡아 보자.",
    "screen.animalfolklore.spirits.no_norigae": "영혼 노리개를 부적 칸에 걸어야 한다.",
    "spirit.animalfolklore.vermilion_bird": "주작", "spirit.animalfolklore.black_tortoise": "현무", "spirit.animalfolklore.white_tiger": "백호",
    "spirit.animalfolklore.azure_dragon": "청룡", "spirit.animalfolklore.qilin": "기린",
    "spirit.animalfolklore.fire_rat": "화서", "spirit.animalfolklore.bulgasari": "불가사리", "spirit.animalfolklore.raiju": "라이주", "spirit.animalfolklore.kappa": "갓파",
    "entity.animalfolklore.spirit_fire_rat": "화서 (영물)", "entity.animalfolklore.spirit_bulgasari": "불가사리 (영물)",
    "entity.animalfolklore.spirit_raiju": "라이주 (영물)", "entity.animalfolklore.spirit_kappa": "갓파 (영물)",
    "spirit.animalfolklore.stage.baby": "새끼", "spirit.animalfolklore.stage.young": "조금 자람", "spirit.animalfolklore.stage.adolescent": "청년기",
    "spirit.animalfolklore.stage.adult": "성년기",
    "message.animalfolklore.norigae.hint": "다른 손에 혼을 쥐고 우클릭하면 노리개에 영혼이 깃든다 (G: 영혼 목록)",
    "message.animalfolklore.norigae.awakened": "노리개에 %s의 영혼이 깃들었다! G 키로 불러 보자.",
    "message.animalfolklore.norigae.fed": "%s에게 혼을 먹였다 (혼 기운 +%s)",
    "message.animalfolklore.norigae.grew": "%s(이)가 %s(이)가 되었다!",
    "message.animalfolklore.norigae.fainted": "%s(이)가 쓰러져 노리개로 돌아갔다 (%s분 쉬어야 한다)",
    "message.animalfolklore.norigae.resting": "%s(이)가 쉬고 있다 (%s초)",
    "message.animalfolklore.norigae.none": "영혼 노리개를 부적 칸에 걸어야 한다",
    "message.animalfolklore.norigae.reborn": "노리개에 혼이 가득 찼다… %s(이)가 노리개에서 되살아났다! G 키로 불러 보자.",
    "message.animalfolklore.norigae.soul": "%s의 혼이 노리개에 스며들었다 (%s/%s)",
    "tooltip.animalfolklore.spirit_norigae.souls": " — 혼 %s/%s",
    "entity.animalfolklore.spirit_vermilion_bird": "주작 (영물)", "entity.animalfolklore.spirit_black_tortoise": "현무 (영물)",
    "entity.animalfolklore.spirit_white_tiger": "백호 (영물)", "entity.animalfolklore.spirit_azure_dragon": "청룡 (영물)", "entity.animalfolklore.spirit_qilin": "기린 (영물)",
    "spirit.animalfolklore.haetae": "해태", "entity.animalfolklore.spirit_haetae": "해태 (영물)",
}
en = {
    "item.animalfolklore.spirit_norigae": "Spirit Norigae",
    "tooltip.animalfolklore.spirit_norigae.0": "Wear in a charm slot; slay spirit beasts to gather their souls",
    "tooltip.animalfolklore.spirit_norigae.1": "Use with a soul in the other hand: awaken / feed · G: spirit list",
    "key.animalfolklore.spirits": "Spirit list (Spirit Norigae)", "key.category.animalfolklore.spirits": "Animal Folklore: Spirits",
    "screen.animalfolklore.spirits": "Spirit Norigae", "screen.animalfolklore.spirits.resting": " - resting %ss",
    "screen.animalfolklore.spirits.empty": "No spirits yet. Slay a guardian, the Qilin, Bifang, Luwu, Raiju, the Earth Turtle or a Haetae while wearing the norigae.",
    "screen.animalfolklore.spirits.no_norigae": "Wear the Spirit Norigae in a charm slot.",
    "spirit.animalfolklore.vermilion_bird": "Vermilion Bird", "spirit.animalfolklore.black_tortoise": "Black Tortoise", "spirit.animalfolklore.white_tiger": "White Tiger",
    "spirit.animalfolklore.azure_dragon": "Azure Dragon", "spirit.animalfolklore.qilin": "Qilin",
    "spirit.animalfolklore.fire_rat": "Fire Rat", "spirit.animalfolklore.bulgasari": "Bulgasari", "spirit.animalfolklore.raiju": "Raiju", "spirit.animalfolklore.kappa": "Kappa",
    "entity.animalfolklore.spirit_fire_rat": "Fire Rat (Spirit)", "entity.animalfolklore.spirit_bulgasari": "Bulgasari (Spirit)",
    "entity.animalfolklore.spirit_raiju": "Raiju (Spirit)", "entity.animalfolklore.spirit_kappa": "Kappa (Spirit)",
    "spirit.animalfolklore.stage.baby": "Baby", "spirit.animalfolklore.stage.young": "Young", "spirit.animalfolklore.stage.adolescent": "Adolescent",
    "spirit.animalfolklore.stage.adult": "Adult",
    "message.animalfolklore.norigae.hint": "Use with a soul in the other hand to awaken a spirit (G: spirit list)",
    "message.animalfolklore.norigae.awakened": "The spirit of the %s awakens in your norigae! Press G to call it.",
    "message.animalfolklore.norigae.fed": "Fed a soul to the %s (+%s spirit energy)",
    "message.animalfolklore.norigae.grew": "Your %s has grown: %s!",
    "message.animalfolklore.norigae.fainted": "Your %s fainted and returned to the norigae (rest %s min)",
    "message.animalfolklore.norigae.resting": "Your %s is resting (%ss)",
    "message.animalfolklore.norigae.none": "Wear the Spirit Norigae in a charm slot",
    "message.animalfolklore.norigae.reborn": "Your norigae is full of souls... the %s is reborn from it! Press G to call it.",
    "message.animalfolklore.norigae.soul": "A %s soul seeps into your norigae (%s/%s)",
    "tooltip.animalfolklore.spirit_norigae.souls": " - souls %s/%s",
    "entity.animalfolklore.spirit_vermilion_bird": "Vermilion Bird (Spirit)", "entity.animalfolklore.spirit_black_tortoise": "Black Tortoise (Spirit)",
    "entity.animalfolklore.spirit_white_tiger": "White Tiger (Spirit)", "entity.animalfolklore.spirit_azure_dragon": "Azure Dragon (Spirit)", "entity.animalfolklore.spirit_qilin": "Qilin (Spirit)",
    "spirit.animalfolklore.haetae": "Haetae", "entity.animalfolklore.spirit_haetae": "Haetae (Spirit)",
}
for code, dd in (("ko_kr", ko), ("en_us", en)):
    p = os.path.join(A, "lang", f"{code}.json")
    cur = json.load(open(p, encoding="utf-8")); cur.update(dd); wjson(p, cur)
print("pet ok")
