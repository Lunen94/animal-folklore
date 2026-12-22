# 드베르그 마을·파프니르·신화 금속 데이터: 아이콘, 루트테이블, 구조물·태그 JSON, 번역.
# 실행: python3 tools/dvergr_village_gen.py (저장소 루트). 마을 배치는 VillagePlan.java(검사: tools/village), 파프니르 모델은 tools/fafnir_gen.py.
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, ROOT, Tex, wjson, save_item, outline, egg


def ingot(name, base, light, dark, seed, edge):
    T = Tex(16, 16, seed)
    for y in range(5, 12):                       # 비스듬히 놓인 주괴: 위 면(밝음)·앞 면·옆 면(어두움)
        for x in range(1, 15):
            top = 5 <= y <= 7 and 4 - (y - 5) <= x <= 13 - (y - 5)
            front = 8 <= y <= 11 and 1 <= x <= 10
            side = 6 <= y <= 11 and 11 <= x <= 13 and x + y >= 17 and x + y <= 23
            if top: T.px(x, y, light if y == 5 or x < 6 else base, 4)
            elif front: T.px(x, y, dark if y == 11 else base, 4)
            elif side: T.px(x, y, dark, 4)
    for x in range(3, 7): T.px(x, 9, light, 0)     # 윤기
    outline(T, edge)
    save_item(name, T.img)


def cnt(lo, hi): return [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]
def item(n, lo=1, hi=1, w=1): return {"type": "minecraft:item", "name": n, "weight": w, "functions": cnt(lo, hi)}
def pool(rolls, *e, chance=None):
    p = {"rolls": rolls if isinstance(rolls, int) else {"type": "minecraft:uniform", "min": rolls[0], "max": rolls[1]}, "entries": list(e)}
    if chance: p["conditions"] = [{"condition": "minecraft:random_chance", "chance": chance}]
    return p


def data():
    O, AD = f"{NS}:orichalcum_ingot", f"{NS}:adamantite_ingot"
    # 마을 상자 (사용자 결정): 철·구리 많이, 금 조금, 오리할콘 0.5%, 아다만타이트 1%
    wjson(os.path.join(D, "loot_table", "chests", "dvergr_village.json"), {"type": "minecraft:chest", "pools": [
        pool((3, 5), item("minecraft:iron_ingot", 5, 12)), pool((3, 5), item("minecraft:copper_ingot", 6, 16)),
        pool((1, 2), item("minecraft:gold_ingot", 2, 6)), pool(1, item(O), chance=0.005), pool(1, item(AD), chance=0.01)], "random_sequence": f"{NS}:chests/dvergr_village"})
    wjson(os.path.join(D, "loot_table", "chests", "fafnir_hoard.json"), {"type": "minecraft:chest", "pools": [
        pool((3, 5), item("minecraft:gold_ingot", 6, 16)), pool((1, 2), item("minecraft:diamond", 1, 4), item("minecraft:emerald", 2, 6)),
        pool((1, 2), item("minecraft:golden_apple", 1, 2), item("minecraft:netherite_scrap", 1, 2), item("minecraft:gold_block", 1, 2))], "random_sequence": f"{NS}:chests/fafnir_hoard"})
    wjson(os.path.join(D, "loot_table", "entities", "fafnir.json"), {"type": "minecraft:entity", "pools": [
        pool(1, item(O, 1, 3)), pool(1, item(AD, 1, 3)), pool(1, item("minecraft:gold_ingot", 8, 16))], "random_sequence": f"{NS}:entities/fafnir"})
    W = os.path.join(D, "worldgen")
    wjson(os.path.join(W, "structure", "dvergr_village.json"), {"type": f"{NS}:dvergr_village", "biomes": f"#{NS}:has_structure/dvergr_village", "step": "underground_structures", "terrain_adaptation": "none", "spawn_overrides": {"monster": {"bounding_box": "piece", "spawns": []}}})
    wjson(os.path.join(W, "structure_set", "dvergr_villages.json"), {"placement": {"type": "minecraft:random_spread", "salt": 7321222, "separation": 14, "spacing": 32}, "structures": [{"structure": f"{NS}:dvergr_village", "weight": 1}]})
    wjson(os.path.join(D, "tags", "worldgen", "biome", "has_structure", "dvergr_village.json"), {"values": ["minecraft:nether_wastes", "minecraft:crimson_forest", "minecraft:warped_forest", "minecraft:soul_sand_valley", "minecraft:basalt_deltas"]})
    wjson(os.path.join(D, "tags", "worldgen", "structure", "dvergr_village.json"), {"values": [f"{NS}:dvergr_village"]})
    C = os.path.join(ROOT, "data", "c", "tags", "item", "ingots")
    wjson(os.path.join(C, "orichalcum.json"), {"replace": False, "values": [O]})
    wjson(os.path.join(C, "adamantite.json"), {"replace": False, "values": [AD]})
    wjson(os.path.join(ROOT, "data", "c", "tags", "item", "ingots.json"), {"replace": False, "values": ["#c:ingots/orichalcum", "#c:ingots/adamantite"]})


LANG = {
    "item.animalfolklore.orichalcum_ingot": ("오리할콘", "Orichalcum"),
    "tooltip.animalfolklore.orichalcum_ingot.0": ("은백색에 차가운 푸른빛이 도는 신화의 금속", "A silver-white mythic metal with a cold blue sheen"),
    "tooltip.animalfolklore.orichalcum_ingot.1": ("광맥이 없다: 드베르그와의 교환, 마을 상자, 파프니르", "No ore veins: trade with the dvergar, village chests, Fafnir"),
    "item.animalfolklore.adamantite_ingot": ("아다만타이트", "Adamantite"),
    "tooltip.animalfolklore.adamantite_ingot.0": ("무엇으로도 깨지지 않는다는 붉은 황금빛 금속", "A red-gold metal said to be unbreakable"),
    "tooltip.animalfolklore.adamantite_ingot.1": ("광맥이 없다: 드베르그와의 교환, 마을 상자, 파프니르", "No ore veins: trade with the dvergar, village chests, Fafnir"),
    "entity.animalfolklore.fafnir": ("파프니르", "Fafnir"),
    "item.animalfolklore.fafnir_spawn_egg": ("파프니르 생성 알", "Fafnir Spawn Egg"),
    "menu.animalfolklore.dvergr": ("드베르그 대장간", "Dvergr Forge"),
    "menu.animalfolklore.dvergr.have": ("(보유 %s)", "(have %s)"),
    "menu.animalfolklore.dvergr.cost": ("필요한 재료:", "Materials needed:"),
    "menu.animalfolklore.dvergr.random": ("마법이 무작위로 붙어 나온다 (30레벨 수준)", "Comes with random enchantments (level 30)"),
    "menu.animalfolklore.dvergr.order": ("장비 제작 의뢰", "Commission Gear"),
    "menu.animalfolklore.dvergr.order.0": ("재료를 주면 마법이 깃든 장비를 벼려 준다", "Bring the materials and get enchanted gear"),
    "menu.animalfolklore.dvergr.order.1": ("철·금·구리·다이아 장비와 설화 장비 전부", "Iron, gold, copper, diamond and all folklore gear"),
    "menu.animalfolklore.dvergr.order.2": ("이미 마법이 붙은 물건은 재료로 받지 않는다", "Enchanted items are never taken as materials"),
    "menu.animalfolklore.dvergr.back": ("처음으로", "Back"),
    "menu.animalfolklore.dvergr.prev": ("이전 쪽", "Previous page"),
    "menu.animalfolklore.dvergr.next": ("다음 쪽", "Next page"),
    "menu.animalfolklore.dvergr.tab.iron": ("철 장비", "Iron gear"),
    "menu.animalfolklore.dvergr.tab.gold": ("금 장비", "Gold gear"),
    "menu.animalfolklore.dvergr.tab.copper": ("구리 장비", "Copper gear"),
    "menu.animalfolklore.dvergr.tab.diamond": ("다이아몬드 장비", "Diamond gear"),
    "menu.animalfolklore.dvergr.tab.folklore": ("설화 장비", "Folklore gear"),
    "message.animalfolklore.dvergr.short": ("재료가 모자란다", "You don't have the materials"),
    "message.animalfolklore.dvergr.refuse": ("도둑과는 거래하지 않는다!", "No trade with thieves!"),
    "message.animalfolklore.dvergr.theft": ("망치 소리가 멎고 온 마을이 이쪽을 돌아본다… 도둑이다!", "The hammers fall silent and the whole village turns to you... Thief!"),
    "message.animalfolklore.fafnir.curse": ("지닌 금이 살을 태운다! 안드바리의 저주다", "The gold you carry burns! It is Andvari's curse"),
    "message.animalfolklore.fafnir.freed": ("파프니르가 쓰러졌다! 드베르그 마을은 이제 무엇을 가져가도 탓하지 않는다", "Fafnir has fallen! The dvergr village will no longer begrudge you anything"),
    "desperation.animalfolklore.fafnir.0": ("저주받은 황금 — 안드바리의 반지", "Cursed Gold — Andvari's Ring"),
    "desperation.animalfolklore.fafnir.0.hint": ("지닌 금을 모두 버려라!", "Throw away all the gold you carry!"),
}
GONE = ["message.animalfolklore.dvergr.gift", "message.animalfolklore.dvergr.busy", "message.animalfolklore.dvergr.more"]


def lang():
    for code, i in (("ko_kr", 0), ("en_us", 1)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        for k in GONE: cur.pop(k, None)
        cur.update({k: v[i] for k, v in LANG.items()})
        wjson(p, cur)


if __name__ == "__main__":
    ingot("orichalcum_ingot", (178, 190, 216), (240, 244, 253), (104, 126, 166), 7711, (40, 50, 78))   # 은백 + 차가운 청색 반사 (사용자 시안 2026-12-22)
    ingot("adamantite_ingot", (190, 84, 56), (246, 198, 134), (120, 38, 38), 7712, (44, 14, 30))   # 붉은 황금
    save_item("fafnir_spawn_egg", egg("fafnir", (78, 40, 38), (40, 22, 26), (206, 158, 54)))
    data(); lang()
