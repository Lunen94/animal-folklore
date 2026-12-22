# 일반급 재료 정리 (2026-12-10 사용자 결정): 코볼트 부스러기 → 자수정 조각, 도깨비불 → 영혼 횃불, 갓파의 접시를 그릇 대신,
# 잭알로프 뿔 → 뼛가루, 죄악의 구슬·사신의 낫·합성 버섯 모자 (아이템 그림·모델·조합법·번역).
# 실행: python3 tools/folk_rewards_gen.py
import json, math, os
from collections import OrderedDict
from PIL import Image

R = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
A, D = os.path.join(R, "assets", "animalfolklore"), os.path.join(R, "data", "animalfolklore")
NS = "animalfolklore"


def wj(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "w").write(json.dumps(obj, indent=2, ensure_ascii=False) + "\n")


def shaped(name, pattern, key, result, count=1):
    wj(os.path.join(D, "recipe", name + ".json"), {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
                                                   "result": {"id": result, "count": count}})


def shapeless(name, ings, result, count=1):
    wj(os.path.join(D, "recipe", name + ".json"), {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ings,
                                                   "result": {"id": result, "count": count}})


# ---- 조합법
shaped("amethyst_from_kobold_ore", ["KKK", "KKK", "KKK"], {"K": f"{NS}:kobold_ore"}, "minecraft:amethyst_shard")
shaped("soul_torch_from_blue_ember", ["E", "S"], {"E": f"{NS}:blue_ember", "S": "minecraft:stick"}, "minecraft:soul_torch", 4)
shapeless("bone_meal_from_jackalope_antler", [f"{NS}:jackalope_antler"], "minecraft:bone_meal", 4)
# 갓파의 접시를 그릇 대신 (바닐라 그릇 요리 셋)
shapeless("mushroom_stew_kappa_dish", ["minecraft:brown_mushroom", "minecraft:red_mushroom", f"{NS}:kappa_dish"], "minecraft:mushroom_stew")
shapeless("beetroot_soup_kappa_dish", ["minecraft:beetroot"] * 6 + [f"{NS}:kappa_dish"], "minecraft:beetroot_soup")
shapeless("rabbit_stew_kappa_dish", ["minecraft:baked_potato", "minecraft:cooked_rabbit", f"{NS}:kappa_dish", "minecraft:carrot", "minecraft:brown_mushroom"], "minecraft:rabbit_stew")
shapeless("sin_orb", [f"{NS}:siren_scale", f"{NS}:black_pearl", f"{NS}:ghoul_hide", f"{NS}:wendigo_antler", f"{NS}:gumiho_bead",
                      "minecraft:rotten_flesh", "minecraft:rotten_flesh", "minecraft:rotten_flesh", f"{NS}:agwi_pouch"], f"{NS}:sin_orb")
shapeless("reaper_scythe", [f"{NS}:bloody_sickle", f"{NS}:sin_orb", f"{NS}:kamaitachi_claw", f"{NS}:krampus_chain", f"{NS}:dokkaebi_gamtu",
                            f"{NS}:saja_register"], f"{NS}:reaper_scythe")
shapeless("fungal_hat", [f"{NS}:borovik_cap", f"{NS}:milk_cap_sap", f"{NS}:milk_cap_sap", f"{NS}:milk_cap_sap", f"{NS}:fly_agaric_cap",
                         f"{NS}:chanterelle", "minecraft:brown_mushroom", "minecraft:red_mushroom"], f"{NS}:fungal_hat")
wj(os.path.join(D, "tags", "item", "repairs_reaper_scythe.json"), {"replace": False, "values": [f"{NS}:sin_orb"]})


# ---- 그림 (16x16)
def save(im, name):
    im.save(os.path.join(A, "textures", "item", name + ".png"))


def sin_orb():
    """검은 구슬 속, 절규하며 눈물 흘리는 흰 영혼."""
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    # 절규하는 영혼 (1 흐림 · 2 중간 · 3 밝음): 안쪽이 들린 슬픈 눈썹, 꼭 감은 눈, 흘러내리는 눈물, 세로로 길게 벌린 입, 아래로 흩어지는 연기
    face = {(6, 4): 3, (5, 5): 2, (9, 4): 3, (10, 5): 2,                       # 안쪽 끝이 올라간 눈썹 (슬픔)
            (5, 6): 2, (6, 6): 2, (9, 6): 2, (10, 6): 2,                       # 꼭 감은 눈
            (5, 7): 1, (5, 8): 1, (4, 9): 1, (10, 7): 1, (10, 8): 1, (11, 9): 1,   # 흘러내리는 눈물
            (7, 8): 3, (8, 8): 3, (6, 9): 3, (9, 9): 3, (6, 10): 3, (9, 10): 3, (6, 11): 2, (9, 11): 2, (7, 12): 2, (8, 12): 2,   # 벌린 입
            (6, 13): 1, (8, 13): 1, (7, 14): 1}                                 # 흩어지는 연기
    for x in range(16):
        for y in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d > 7.2: continue
            if d > 6.4: c = (120, 140, 170)                                  # 푸르스름한 테두리 빛
            else:
                v = 14 + int(10 * (1 - d / 6.4))
                c = (v, v, v + 6)
                if (x, y) in face:
                    w = face[(x, y)]
                    c = [(120, 124, 136), (190, 194, 206), (236, 238, 244)][w - 1]
                if (x, y) in ((11, 3), (12, 4)): c = (170, 190, 220)    # 유리 반사 (눈썹과 떨어뜨림)
            im.putpixel((x, y), tuple(c) + (255,))
    save(im, "sin_orb")


def reaper_scythe():
    """검은 대낫: 휘어진 검은 자루(붉은 가죽 감개), 해골 장식 목, 크게 휜 희끄무레한 날."""
    rows = ["................",
            "......BB.SSSS...",
            ".....BHBSSSSSS..",
            ".....kHBs...SSS.",
            "......H......SSs",
            ".....rH.......SS",
            ".....H........Ss",
            "....rH.........S",
            "....H.........s.",
            "...rH...........",
            "...H............",
            "..rH............",
            "..H.............",
            ".rH.............",
            ".H..............",
            "G..............."]
    pal = {"S": (210, 214, 222), "s": (130, 134, 146), "k": (150, 154, 164), "H": (30, 28, 34), "r": (126, 30, 34),
           "B": (214, 208, 190), "G": (170, 30, 40)}
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c in pal: im.putpixel((x, y), pal[c] + (255,))
    save(im, "reaper_scythe")


def fungal_hat():
    """붉은 갓에 흰 점, 금빛 주름 테, 진주 꿴 끈, 양옆에 작은 버섯."""
    rows = ["................",
            "......RRRR......",
            ".....RWRRRR.....",
            "....RRRRWRRR....",
            "...RWRRRRRWRR...",
            "..bRRRRRRRRRRr..",
            "..bbDDDPDDDDrw..",
            "..sDDPDDDPDDs...",
            ".YYDDDDDDDDDYY..",
            "YYOYYOYYOYYOYYY.",
            "YOYYYOYYYOYYYOY.",
            ".YYKKKKKKKKKYY..",
            "...KKKKKKKKK....",
            "................",
            "................",
            "................"]
    pal = {"R": (196, 34, 30), "W": (244, 232, 214), "D": (150, 64, 32), "P": (236, 230, 222), "Y": (240, 176, 40), "O": (214, 130, 24),
           "K": (90, 40, 20), "b": (150, 92, 56), "s": (230, 214, 190), "r": (224, 40, 36), "w": (240, 230, 214)}
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c in pal: im.putpixel((x, y), pal[c] + (255,))
    save(im, "fungal_hat")


sin_orb()
reaper_scythe()
fungal_hat()
for n, parent in (("sin_orb", "generated"), ("reaper_scythe", "handheld"), ("fungal_hat", "generated")):
    wj(os.path.join(A, "models", "item", n + ".json"), {"parent": f"minecraft:item/{parent}", "textures": {"layer0": f"{NS}:item/{n}"}})
    wj(os.path.join(A, "items", n + ".json"), {"model": {"type": "minecraft:model", "model": f"{NS}:item/{n}"}})

# ---- 번역
TEXT = {
    "item.animalfolklore.sin_orb": ("죄악의 구슬", "Orb of Sin"),
    "tooltip.animalfolklore.sin_orb.0": ("뭔가 섬뜩한 기운이 느껴지는 구슬", "An orb that gives off an eerie chill"),
    "tooltip.animalfolklore.sin_orb.1": ("검은 구슬 안에서 흰 영혼이 절규하며 눈물을 흘린다", "Inside the black glass, a white soul screams and weeps"),
    "item.animalfolklore.reaper_scythe": ("사신의 낫", "Reaper's Scythe"),
    "tooltip.animalfolklore.reaper_scythe.0": ("맞은 적은 10초 동안 시든다", "Withers whatever it strikes for 10 seconds"),
    "tooltip.animalfolklore.reaper_scythe.1": ("휘두를 때마다 내 체력이 반 칸 줄어든다 (이것으로 죽지는 않는다)", "Every swing costs you half a heart (it cannot kill you)"),
    "tooltip.animalfolklore.reaper_scythe.2": ("죽음이 드리운 검은 대낫", "A black great scythe in the shadow of death"),
    "item.animalfolklore.fungal_hat": ("합성 버섯 모자", "Fungal Patchwork Hat"),
    "tooltip.animalfolklore.fungal_hat.0": ("장신구 머리 칸 (Curios가 없으면 왼손)", "Accessory head slot (off hand without Curios)"),
    "tooltip.animalfolklore.fungal_hat.1": ("주변의 버섯 백성이 공격하지 않는다", "Mushroom folk nearby will not attack you"),
    "tooltip.animalfolklore.fungal_hat.2": ("30초마다 10초 동안 재생 II · 힘 I · 신속 I", "Every 30 s: Regeneration II, Strength I, Speed I for 10 s"),
    "tooltip.animalfolklore.kappa_dish.1": ("물속에서 호흡 I (숨이 천천히 준다). 그릇 대신 버섯 스튜·비트 수프·토끼 스튜를 만들 수 있다", "Underwater: like Respiration I. Can stand in for a bowl in mushroom stew, beetroot soup and rabbit stew"),
    "jei.animalfolklore.info.kappa_dish.1": ("장신구 부적 칸(Curios): 물속에서 호흡 I처럼 숨이 천천히 준다. Curios가 없으면 왼손에 들고 있을 때. 버섯 스튜·비트 수프·토끼 스튜를 만들 때 그릇 대신 쓸 수 있다.", "Charm slot (Curios): underwater your air runs out slowly, like Respiration I. Without Curios, hold it in the off hand. Can replace the bowl in mushroom stew, beetroot soup and rabbit stew."),
}
for f, i in (("ko_kr", 0), ("en_us", 1)):
    p = os.path.join(A, "lang", f + ".json")
    j = json.load(open(p), object_pairs_hook=OrderedDict)
    for k, v in TEXT.items(): j[k] = v[i]
    open(p, "w").write(json.dumps(j, indent=2, ensure_ascii=False) + "\n")
print("ok")
