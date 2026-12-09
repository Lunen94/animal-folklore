# 돛천 블록 (흰 천·붉은 천): 텍스처·모델·블록 상태·아이템·루트·조합법·번역.  실행: python3 tools/sail_cloth_gen.py
# 양털의 보풀 대신 촘촘한 무명 결(아주 옅은 날실·씨실)과 폭을 이어 붙인 솔기, 바람에 늘어진 옅은 음영.
import json, os
from collections import OrderedDict
from PIL import Image
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
A, D = os.path.join(R, "assets", "animalfolklore"), os.path.join(R, "data", "animalfolklore")


def wj(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "w").write(json.dumps(obj, indent=2, ensure_ascii=False) + "\n")


def tex(base, seam, name):
    im = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            c = list(base)
            weave = 3 if (x + y) % 2 == 0 else -3                    # 날실·씨실 결 (눈에 띄지 않을 만큼)
            sag = -int(4 * abs((x - 7.5) / 7.5) ** 2)                # 가운데가 조금 밝고 가장자리가 그늘진 천
            if y in (0, 15): c = list(seam)                          # 폭을 이어 붙인 솔기
            elif y == 1: c = [v + 6 for v in base]                   # 솔기 옆 접힌 단
            c = [max(0, min(255, v + weave + sag)) for v in c]
            im.putpixel((x, y), tuple(c) + (255,))
    im.save(os.path.join(A, "textures", "block", name + ".png"))


tex((236, 230, 212), (206, 198, 176), "sail_cloth")
tex((172, 46, 40), (132, 30, 28), "red_sail_cloth")
for n in ("sail_cloth", "red_sail_cloth"):
    wj(os.path.join(A, "blockstates", n + ".json"), {"variants": {"axis=x": {"model": f"animalfolklore:block/{n}"},
                                                                  "axis=z": {"model": f"animalfolklore:block/{n}", "y": 90}}})
    t = f"animalfolklore:block/{n}"
    wj(os.path.join(A, "models", "block", n + ".json"), {"parent": "minecraft:block/block", "textures": {"cloth": t, "particle": t},   # 얇은 천 한 장 (두께 2)
        "elements": [{"from": [0, 0, 7], "to": [16, 16, 9], "faces": {
            "north": {"uv": [0, 0, 16, 16], "texture": "#cloth"}, "south": {"uv": [16, 0, 0, 16], "texture": "#cloth"},
            "west": {"uv": [7, 0, 9, 16], "texture": "#cloth"}, "east": {"uv": [7, 0, 9, 16], "texture": "#cloth"},
            "up": {"uv": [0, 7, 16, 9], "texture": "#cloth"}, "down": {"uv": [0, 7, 16, 9], "texture": "#cloth"}}}]})
    wj(os.path.join(A, "items", n + ".json"), {"model": {"type": "minecraft:model", "model": f"animalfolklore:block/{n}"}})
    wj(os.path.join(D, "loot_table", "blocks", n + ".json"), {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"animalfolklore:{n}"}],
                                                                                             "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
# 조합: 양털 둘 + 실 → 얇은 돛천 여섯 (현수막처럼 한 장씩) (붉은 천은 돛천 + 빨간 염료)
wj(os.path.join(D, "recipe", "sail_cloth.json"), {"type": "minecraft:crafting_shapeless", "category": "building",
                                                  "ingredients": ["minecraft:white_wool", "minecraft:white_wool", "minecraft:string"],
                                                  "result": {"id": "animalfolklore:sail_cloth", "count": 6}})
wj(os.path.join(D, "recipe", "red_sail_cloth.json"), {"type": "minecraft:crafting_shapeless", "category": "building",
                                                      "ingredients": ["animalfolklore:sail_cloth", "minecraft:red_dye"],
                                                      "result": {"id": "animalfolklore:red_sail_cloth", "count": 1}})
for f, names in (("ko_kr", ("돛천", "붉은 돛천")), ("en_us", ("Sail Cloth", "Red Sail Cloth"))):
    p = os.path.join(A, "lang", f + ".json")
    j = json.load(open(p), object_pairs_hook=OrderedDict)
    j["block.animalfolklore.sail_cloth"] = names[0]
    j["block.animalfolklore.red_sail_cloth"] = names[1]
    open(p, "w").write(json.dumps(j, indent=2, ensure_ascii=False) + "\n")
print("ok")
