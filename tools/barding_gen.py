# 마갑 겹 그림 (용마·슬레이프니르 QuadBeastModel 128x64 UV): 말 갑옷 6종 + 전용 특수 마갑 2종,
# 특수 마갑 아이템 그림·모델·조합법·번역.  실행: python3 tools/barding_gen.py
# 덮는 곳: 몸통 윗면 전체·옆면 위쪽(아래 끝에 테)·가슴·엉덩이 위쪽, 목 전체(밑면 빼고), 머리 윗면·앞이마·볼 위쪽. 다리·꼬리·갈기·안장은 투명.
import json, os, sys
from collections import OrderedDict
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import Tex
from sea_mobs_gen import paint
from pattern_lib import soft
from PIL import Image

R = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
A, D = os.path.join(R, "assets", "animalfolklore"), os.path.join(R, "data", "animalfolklore")
OUT = os.path.join(A, "textures", "entity", "barding")
os.makedirs(OUT, exist_ok=True)

#        바탕, 그늘, 밝은 면, 테두리
MATS = {
    "leather":   ((236, 232, 226), (196, 190, 182), (250, 248, 244), (170, 164, 156)),   # 흰 바탕: 물들인 색을 곱한다
    "copper":    ((192, 112, 72), (150, 80, 52), (226, 150, 104), (120, 150, 120)),
    "iron":      ((196, 200, 208), (150, 154, 164), (228, 230, 236), (120, 124, 134)),
    "gold":      ((236, 196, 70), (196, 150, 40), (252, 230, 130), (170, 120, 30)),
    "diamond":   ((86, 216, 206), (50, 168, 164), (160, 240, 232), (40, 130, 130)),
    "netherite": ((74, 66, 70), (50, 44, 48), (104, 96, 100), (40, 34, 38)),
    "dragon":    ((44, 150, 120), (26, 104, 84), (84, 196, 160), (222, 182, 72)),         # 용린: 청옥빛 비늘에 금테
    "rune":      ((62, 66, 78), (40, 44, 54), (96, 100, 114), (176, 182, 196)),          # 룬: 검은 쇠에 은테, 푸른 룬
}
RUNE = (120, 204, 255)
GLYPH = ["X.X", ".X.", "X.X", ".X."]          # 작은 룬 한 자 (3x4)


def make(name):
    base, dark, light, trim = MATS[name]
    T = Tex(128, 64, 4400 + len(name))

    def plate(x, y, s):
        if name == "dragon":                                           # 비늘: 한 줄씩 엇갈린 반달
            sx = (x + (y // 2) % 2) % 2
            if y % 2 == 1 and sx == 0: return dark
            return soft(base, x, y, 4, 2.0, s)
        return soft(base, x, y, 5, 3.0, s)

    def rune_at(x, y, cx, cy):
        u, v = x - cx, y - cy
        return name == "rune" and 0 <= u < 3 and 0 <= v < 4 and GLYPH[v][u] == "X"

    # 몸통 (0,0) 10x10x20
    def body(k, x, y, w, h):
        if k == "top": return trim if x in (0, w - 1) else plate(x, y, 1)
        if k == "bottom": return None
        if k in ("west", "east"):
            if y > 6: return None
            if y == 6: return trim
            if name == "dragon" and 2 <= y <= 4 and x in (9, 10): return trim                      # 옆구리 금장식
            if rune_at(x, y, 4, 1) or rune_at(x, y, 13, 1): return RUNE
            return plate(x, y, 2) if y > 0 else light
        if k == "north":
            if y > 7: return None
            return trim if (y == 7 or x in (0, w - 1)) else plate(x, y, 3)
        if k == "south":
            if y > 4: return None
            return trim if y == 4 else plate(x, y, 4)
        return None
    paint(T, 0, 0, 10, 10, 20, body)

    # 목 (0,30) 6x10x6
    def neck(k, x, y, w, h):
        if k == "bottom": return None
        if k == "top": return trim
        if y == h - 1: return trim
        if rune_at(x, y, 1, 3) and k in ("west", "east"): return RUNE
        return plate(x, y, 5)
    paint(T, 0, 30, 6, 10, 6, neck)

    # 머리 (24,30) 6x6x10
    def head(k, x, y, w, h):
        if k == "top": return trim if x in (0, w - 1) else plate(x, y, 6)
        if k == "north": return (trim if y == 2 else plate(x, y, 7)) if y <= 2 else None
        if k in ("west", "east"):
            if y > 2: return None
            return trim if y == 2 else plate(x, y, 8)
        return None
    paint(T, 24, 30, 6, 6, 10, head)
    T.img.save(os.path.join(OUT, name + ".png"))


for m in MATS: make(m)


# 아이템 그림 (16x16): 옆에서 본 마갑 한 벌 (몸 덮개 + 목·머리 가리개)
SHAPE = ["................",
         "................",
         "..TTT...........",
         ".TPPPT..........",
         ".TPPPPT.........",
         "..TPPPPTTTTTTT..",
         "...TPPPPPPPPPPT.",
         "...TPPPPPPPPPPPT",
         "....TPPPEPPPPPPT",
         "....TPPPPPPPPPPT",
         "....TTPPPPPPPPTT",
         ".....TPPPPPPPPT.",
         ".....TTTTTTTTTT.",
         "................",
         "................",
         "................"]


def icon(name, iname):
    base, dark, light, trim = MATS[name]
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(SHAPE):
        for x, c in enumerate(row):
            if c == "T": col = trim
            elif c == "E": col = RUNE if name == "rune" else (240, 220, 120)
            elif c == "P":
                if name == "dragon" and y % 2 == 1 and (x + (y // 2) % 2) % 2 == 0: col = dark
                elif y <= 5: col = light
                else: col = base
            else: continue
            im.putpixel((x, y), col + (255,))
    im.save(os.path.join(A, "textures", "item", iname + ".png"))


def wj(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "w").write(json.dumps(obj, indent=2, ensure_ascii=False) + "\n")


ITEMS = {
    "yongma_dragon_barding": ("dragon", {"pattern": [" KK", " HN", "B B"], "key": {"K": "animalfolklore:kui_bone", "H": "minecraft:diamond_horse_armor",
                                                                                 "N": "animalfolklore:iron_bristle", "B": "animalfolklore:bunyip_hide"}},
        ("물의 기운 마갑", "기의 뼈와 부니입의 가죽을 불가사리 쇠바늘로 기운 용마 전용 마갑", "방어 14 · 강인함 3 · 밀쳐내기 저항 20%", "물 위에서 30% 더 빨리 달리고, 탄 사람은 물속에서 숨을 쉰다"),
        ("Water-Spirit Barding", "Yongma-only barding of Kui bone and Bunyip hide, stitched with Bulgasari needles", "Armor 14 · Toughness 3 · Knockback Resistance 20%", "Runs 30% faster on water; the rider can breathe underwater")),
    "sleipnir_rune_barding": ("rune", ["minecraft:diamond_horse_armor", "animalfolklore:return_rune", "animalfolklore:nidhogg_scale", "animalfolklore:nidhogg_scale"],
        ("룬 마갑", "룬을 새긴 검은 쇠, 슬레이프니르 전용 마갑", "방어 20 · 강인함 5 · 밀쳐내기 저항 80% · 체력 +40 · 속도 +15%", "안장 주머니 15칸, 탄 사람에게 저항 I, 낙하 피해 없음, 차원 도약이 절반 만에 끝나고 1분마다 뛸 수 있다"),
        ("Rune Barding", "Sleipnir-only barding of rune-carved black iron", "Armor 20 · Toughness 5 · Knockback Resistance 80% · Health +40 · Speed +15%", "15-slot saddlebags; rider gets Resistance I; no fall damage; realm leap winds up twice as fast, every minute")),
}
for iname, (mat, ings, ko, en) in ITEMS.items():
    icon(mat, iname)
    wj(os.path.join(A, "models", "item", iname + ".json"), {"parent": "minecraft:item/generated", "textures": {"layer0": f"animalfolklore:item/{iname}"}})
    wj(os.path.join(A, "items", iname + ".json"), {"model": {"type": "minecraft:model", "model": f"animalfolklore:item/{iname}"}})
    if isinstance(ings, dict):   # 모양 있는 조합
        wj(os.path.join(D, "recipe", iname + ".json"), {"type": "minecraft:crafting_shaped", "category": "equipment", "pattern": ings["pattern"], "key": ings["key"],
                                                        "result": {"id": f"animalfolklore:{iname}", "count": 1}})
    else:
        wj(os.path.join(D, "recipe", iname + ".json"), {"type": "minecraft:crafting_shapeless", "category": "equipment", "ingredients": ings,
                                                        "result": {"id": f"animalfolklore:{iname}", "count": 1}})
    for f, t in (("ko_kr", ko), ("en_us", en)):
        p = os.path.join(A, "lang", f + ".json")
        j = json.load(open(p), object_pairs_hook=OrderedDict)
        j[f"item.animalfolklore.{iname}"] = t[0]
        for i in range(3): j[f"tooltip.animalfolklore.{iname}.{i}"] = t[i + 1]
        open(p, "w").write(json.dumps(j, indent=2, ensure_ascii=False) + "\n")
print("ok")
