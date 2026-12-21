# 검 진화 라인 정리 (사용자 결정 2026-12-21):
#   소혼검 = 네더라이트 검 + 소혼 (내열 비늘 + 쇠바늘 흰털 + 먹빛 물비단 + 하늘 깃털)
#   수호신 검 = 소혼검 + 수호혼 (필방의 흰 부리 + 육오의 발톱 + 대지거북의 심장 + 뇌수의 번개 구슬)
#   사방신 검 = 수호신 검 + 사방혼 (주작·현무·백호·청룡의 혼)
#   기린 장비 = 사방신 장비 + 기린의 혼 (기린의 비늘 2 + 기린의 진기, 다른 사방신의 혼과 같은 꼴)
# 새 그림: 수호혼·수호신 검. 실행: python3 tools/guardian_tier_gen.py (저장소 루트)
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, NS, Tex, wjson, save_item, outline

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "src", "main", "resources")
R = os.path.join(RES, "data", NS, "recipe")


def soul(name, core, glow, ring=None):   # divine_gear_gen.py 의 혼 그림과 같은 꼴
    T = Tex(16, 16, len(name) * 3)
    for x in range(16):
        for y in range(16):
            dx, dy = (x - 7.5) / 5.0, (y - 9.0) / 5.0
            flame = y < 9 and abs(x - 7.5) < (y - 1) * 0.55
            if dx * dx + dy * dy <= 1 or flame:
                d = math.hypot(dx, dy)
                c = glow if d < 0.45 else core
                if ring and d > 0.8 and not flame:
                    c = ring[(x + y) % len(ring)]
                T.px(x, y, c, 4)
    outline(T, (20, 18, 28)); save_item(name, T.img)


def sword(name, blade, edge, guard, grip, gem=None):   # divine_gear_gen.py 의 검 그림과 같은 꼴
    T = Tex(16, 16, len(name))
    for i in range(10):
        x, y = 5 + i, 10 - i
        T.px(x, y, blade, 3); T.px(x - 1, y, edge, 3); T.px(x, y + 1, edge if i < 9 else blade, 3)
    for k in range(-2, 3):
        T.px(4 + k, 11 + k, guard, 2)
    for i in range(3):
        T.px(3 - i, 12 + i, grip, 2)
    if gem: T.px(4, 11, gem, 0)
    outline(T, (20, 18, 24)); save_item(name, T.img)


def ns(*xs):
    return [x if ":" in x else f"{NS}:{x}" for x in xs]


def shapeless(file, ings, result):
    wjson(os.path.join(R, f"{file}.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
                                             "ingredients": ns(*ings), "result": {"id": f"{NS}:{result}", "count": 1}})


def smith(file, base, addition, result):
    wjson(os.path.join(R, f"{file}.json"), {"type": "minecraft:smithing_transform", "base": ns(base)[0],
                                             "addition": ns(addition)[0], "result": {"id": f"{NS}:{result}"}})


def add_tag(path, values):
    p = os.path.join(RES, "data", path)
    d = json.load(open(p, encoding="utf-8")) if os.path.exists(p) else {"replace": False, "values": []}
    for v in ns(*values):
        if v not in d["values"]: d["values"].append(v)
    wjson(p, d)


def main():
    # 그림
    soul("guardian_soul", (150, 110, 60), (255, 236, 180), [(255, 190, 70), (200, 206, 216), (70, 150, 120), (250, 226, 90)])
    sword("guardian_sword", (200, 196, 176), (250, 246, 226), (200, 150, 60), (70, 50, 40), (250, 226, 90))
    # 혼
    shapeless("lesser_four_soul", ["heat_scale", "bristle_white_fur", "ink_silk", "sky_feather"], "lesser_four_soul")
    shapeless("guardian_soul", ["bifang_white_beak", "luwu_claw", "earth_turtle_heart", "raiju_thunder_orb"], "guardian_soul")
    shapeless("four_guardian_soul", ["vermilion_soul", "black_tortoise_soul", "white_tiger_soul", "azure_dragon_soul"], "four_guardian_soul")
    wjson(os.path.join(R, "qilin_soul.json"), {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["SOS"],
          "key": {"S": f"{NS}:qilin_scale", "O": f"{NS}:qilin_spirit"}, "result": {"id": f"{NS}:qilin_soul", "count": 1}})
    # 검
    smith("lesser_guardian_sword", "minecraft:netherite_sword", "lesser_four_soul", "lesser_guardian_sword")
    smith("guardian_sword", "lesser_guardian_sword", "guardian_soul", "guardian_sword")
    smith("four_guardian_sword", "guardian_sword", "four_guardian_soul", "four_guardian_sword")
    smith("qilin_sword", "four_guardian_sword", "qilin_soul", "qilin_sword")
    # 기린 방어구 (사방신 한 부위 + 기린의 혼)
    for base, res in [("black_tortoise_helmet", "qilin_helmet"), ("vermilion_chestplate", "qilin_chestplate"),
                      ("vermilion_winged_chestplate", "qilin_winged_chestplate"), ("azure_dragon_leggings", "qilin_leggings"),
                      ("white_tiger_boots", "qilin_boots")]:
        smith(f"{res}_from_soul", base, "qilin_soul", res)
    # 태그
    add_tag("animalfolklore/tags/item/tier/lesser.json", ["guardian_sword"])
    add_tag("minecraft/tags/item/swords.json", ["lesser_guardian_sword", "guardian_sword"])


if __name__ == "__main__":
    main()
