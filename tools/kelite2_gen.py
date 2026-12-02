# 신규 엘리트 2차 9종 (블랙 샥·푸카·크람푸스·쿠루피라·아스왕·부니입·고독·스콜·하티): 텍스처 + 아이템 + 루트테이블 + 스폰 + 번역
# 실행: python3 tools/kelite2_gen.py  (저장소 루트에서). UV는 BigDogModel · PookaModel · GuModel · WHumanoidModel(KRAMPUS·CURUPIRA·ASWANG).
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, wjson, save_item, outline, egg
from sea_mobs_gen import paint
from kfolk_gen import tone
from wfolk_gen import humanoid, eyes, noise, save
from kelite_gen import big_dog


def pooka():
    T = Tex(128, 64, 9901)
    black = (24, 22, 28)
    f = lambda x, y: noise(black, x, y, 4, 14)
    paint(T, 0, 0, 8, 8, 18, lambda k, x, y, w, h: f(x, y))
    paint(T, 64, 16, 4, 9, 4, lambda k, x, y, w, h: f(x, y))
    paint(T, 0, 26, 5, 5, 8, lambda k, x, y, w, h: (220, 30, 30) if (k in ("west", "east") and y == 1 and x == 2) else f(x, y))
    paint(T, 52, 13, 2, 10, 2, lambda k, x, y, w, h: f(x, y))
    paint(T, 26, 26, 6, 6, 12, lambda k, x, y, w, h: noise((60, 56, 60), x, y, 3, -14))
    paint(T, 0, 39, 4, 5, 5, lambda k, x, y, w, h: (220, 30, 30) if (k == "north" and y == 1 and x in (0, 3)) else noise((60, 56, 60), x, y))
    paint(T, 18, 39, 1, 4, 3, lambda k, x, y, w, h: (110, 100, 90))
    paint(T, 26, 44, 1, 3, 1, lambda k, x, y, w, h: (90, 86, 90))
    paint(T, 30, 44, 6, 5, 8, lambda k, x, y, w, h: noise((40, 36, 40), x, y))
    paint(T, 0, 49, 4, 4, 4, lambda k, x, y, w, h: (220, 30, 30) if (k == "north" and y == 1 and x in (0, 3)) else noise((40, 36, 40), x, y))
    paint(T, 16, 49, 1, 6, 1, lambda k, x, y, w, h: (40, 36, 40))
    paint(T, 64, 0, 3, 8, 3, lambda k, x, y, w, h: (16, 14, 18) if y >= 6 else f(x, y))
    save(T, "pooka")


def gu():
    """고독 (GuModel 128x64): 항아리 / 지네·구렁이·두꺼비가 한 몸이 된 독충."""
    from pattern_lib import soft, shade, spots, vnoise, tone as ptone, mix as pmix
    T = Tex(128, 64, 9902)
    clay = (150, 90, 60)
    def jar(k, x, y, w, h):
        if k == "top": return (40, 30, 24) if math.hypot(x - 5.5, y - 5.5) < 3 else soft(clay, x, y, 6)
        if y in (3, 4) and k != "bottom": return (200, 180, 120)                    # 봉인 끈
        if k == "north" and 5 <= y <= 9 and 4 <= x <= 7: return (180, 30, 30) if (x, y) in ((5, 7), (6, 6), (5, 6)) else (220, 200, 150)   # 부적
        return soft(clay, x, y, 8, 3.0, 9903)
    paint(T, 0, 0, 12, 14, 12, jar)
    TOAD, BELLY, WART = (96, 104, 60), (206, 196, 140), (70, 78, 40)
    PLATE, PLATE_D, LEG = (150, 50, 30), (70, 24, 16), (220, 150, 40)
    SNAKE, SNAKE_D = (150, 122, 62), (74, 56, 28)
    def toad(k, x, y, w, h, s=0):
        if k == "bottom": return soft(BELLY, x, y, 5)
        c = shade(TOAD, BELLY, k, y, h, 9904 + s, x, 6)
        if spots(x, y, 4, 0.9, 9905 + s, 0.7): return ptone(WART, 6) if vnoise(x, y, 1.0, s) > 0.5 else WART   # 사마귀
        return c
    paint(T, 0, 26, 10, 6, 12, toad)
    paint(T, 48, 0, 9, 1, 3, lambda k, x, y, w, h: PLATE_D if (k in ("north", "south") or (k == "top" and y == 0)) else soft(PLATE, x, y, 8, 2.0, 9906))   # 지네 등딱지
    def head(k, x, y, w, h):
        if k == "north" and y == 3 and 1 <= x <= 6: return (60, 20, 20)            # 넓은 두꺼비 입
        return toad(k, x, y, w, h, 1)
    paint(T, 0, 44, 8, 5, 6, head)
    paint(T, 48, 4, 2, 2, 2, lambda k, x, y, w, h: ((20, 16, 10) if y == 1 and k == "north" else (232, 196, 60)) if k in ("north", "top", "west", "east") else WART)   # 금빛 눈, 가로 눈동자
    paint(T, 56, 4, 1, 1, 4, lambda k, x, y, w, h: (30, 16, 14) if (k in ("west", "east") and x == 0) or k == "north" else (180, 40, 30))   # 지네 독 집게
    paint(T, 48, 10, 1, 1, 7, lambda k, x, y, w, h: LEG)                                                # 더듬이
    paint(T, 66, 4, 4, 1, 1, lambda k, x, y, w, h: ptone(LEG, -30) if (k in ("west",) or x == 0) else LEG)   # 지네 다리
    paint(T, 72, 0, 3, 3, 6, lambda k, x, y, w, h: toad(k, x, y, w, h, 2))                          # 두꺼비 허벅지
    paint(T, 90, 0, 3, 1, 4, lambda k, x, y, w, h: soft(BELLY, x, y, 4) if k == "bottom" else toad(k, x, y, w, h, 3))
    def snake(k, x, y, w, h, s):
        if k == "bottom": return ptone(BELLY, -14) if y % 2 == 0 else BELLY                  # 배비늘판
        c = shade(SNAKE, BELLY, k, y, h, 9907 + s, x, 5)
        along = x if k in ("west", "east") else y
        ph = (along + (vnoise(x, y, 2.5, s) - 0.5) * 1.6) % 6
        if (k == "top" and 1 <= ph < 4) or (k in ("west", "east") and 1.5 <= ph < 3.5 and y < h * 0.4): return soft(SNAKE_D, x, y, 4)   # 등 얼룩
        return c
    for idx, (w, h, u) in enumerate(((5, 4, 44), (4, 3, 66), (3, 3, 86), (2, 2, 104))):
        paint(T, u, 26, w, h, 6, lambda k, x, y, fw, fh, idx=idx: snake(k, x, y, fw, fh, idx))
    save(T, "gu")


def krampus():
    T = Tex(64, 64, 9903)
    fur, skin = (50, 36, 30), (90, 50, 46)
    def face(x, y):
        if y == 3 and x in (2, 5): return (255, 200, 40)
        if y == 6 and 2 <= x <= 5: return (230, 220, 200) if x in (2, 5) else (60, 10, 10)
        return None
    humanoid(T, skin, face, fur, fur, tone(fur, -10), fur, (40, 30, 30), fur, (30, 26, 24))
    paint(T, 0, 32, 2, 6, 2, lambda k, x, y, w, h: (60, 50, 40) if y % 2 else (90, 80, 70))
    paint(T, 8, 32, 1, 6, 1, lambda k, x, y, w, h: (200, 60, 80))
    paint(T, 12, 32, 9, 6, 5, lambda k, x, y, w, h: (160, 160, 170) if (k == "north" and y == 2) else noise(fur, x, y, 3, 14))   # 허리에 두른 사슬
    save(T, "krampus")


def curupira():
    T = Tex(64, 64, 9904)
    skin, leaf = (140, 100, 70), (60, 110, 50)
    humanoid(T, skin, eyes((40, 160, 60), 3, (120, 60, 50)), (220, 70, 30), leaf, tone(leaf, -16), skin, skin, leaf, skin)
    paint(T, 0, 32, 9, 6, 6, lambda k, x, y, w, h: (255, 120, 40) if (x + y) % 3 == 0 else (210, 50, 30))
    paint(T, 30, 32, 4, 2, 3, lambda k, x, y, w, h: tone(skin, -20))
    save(T, "curupira")


def aswang():
    T = Tex(64, 64, 9905)
    skin, robe = (150, 120, 110), (50, 30, 40)
    def face(x, y):
        if y == 3 and x in (2, 5): return (230, 40, 30)
        if y == 6 and 2 <= x <= 5: return (40, 10, 10)
        return None
    humanoid(T, skin, face, (14, 12, 16), robe, tone(robe, -10), robe, (90, 70, 70), robe, (40, 30, 30))
    def wing(k, x, y, w, h):
        if k in ("north", "south"):
            if y == 0 or x % 4 == 0: return (40, 26, 30)
            return (90, 50, 60)
        return (40, 26, 30)
    paint(T, 32, 32, 12, 10, 1, wing)
    paint(T, 0, 32, 1, 1, 8, lambda k, x, y, w, h: (120, 30, 50) if y % 2 else (160, 50, 70))
    save(T, "aswang")
    T = Tex(64, 64, 9906)                                                         # 낮의 변장: 평범한 이웃
    skin, dress = (200, 160, 130), (200, 180, 120)
    humanoid(T, skin, eyes((50, 30, 20), 3, (180, 90, 80)), (30, 22, 18), dress, tone(dress, -20), dress, skin, (90, 80, 120), (60, 40, 30))
    save(T, "aswang_disguise")


def items():
    def blob(seed, fn, oc=(30, 30, 36)):
        T = Tex(16, 16, seed)
        for x in range(16):
            for y in range(16):
                c = fn(x, y)
                if c: T.px(x, y, c, 4)
        outline(T, oc)
        return T.img
    fur = lambda base, alt: (lambda x, y: (base if (x + y) % 3 else alt) if abs(x - (7.5 + 2 * math.sin(y * 0.7))) < 3 and 2 <= y <= 13 else None)
    save_item("black_shuck_fur", blob(9951, fur((20, 18, 22), (120, 20, 20)), (60, 50, 60)))
    save_item("pooka_mane", blob(9952, fur((24, 22, 28), (70, 60, 80)), (80, 70, 90)))
    save_item("krampus_chain", blob(9953, lambda x, y: (160, 160, 170) if abs(math.hypot(x - 7.5, y - 7.5) - 4.5) < 1.1 else None))
    save_item("curupira_mane", blob(9954, fur((210, 50, 30), (255, 140, 40))))
    save_item("aswang_tongue", blob(9955, lambda x, y: ((160, 50, 70) if (x + y) % 3 else (230, 220, 200)) if abs(y - x) <= 1 and 1 <= x <= 14 else None))
    save_item("bunyip_hide", blob(9956, lambda x, y: ((80, 70, 50) if (x * 3 + y) % 5 else (60, 80, 60)) if 2 <= x <= 13 and 3 <= y <= 12 else None))
    save_item("gu_venom_sac", blob(9957, lambda x, y: ((120, 160, 50) if (x + y) % 4 else (200, 60, 40)) if (x - 7.5) ** 2 + (y - 9) ** 2 < 22 or (abs(x - 7.5) < 1.5 and 2 <= y <= 5) else None))
    save_item("skoll_fur", blob(9958, fur((255, 140, 30), (255, 220, 80)), (110, 50, 20)))
    save_item("hati_fur", blob(9959, fur((60, 200, 220), (180, 250, 255)), (20, 80, 100)))
    for name, base, dark, spot in (("black_shuck", (20, 18, 22), (40, 36, 40), (200, 20, 20)), ("pooka", (24, 22, 28), (60, 56, 60), (220, 30, 30)),
                                   ("krampus", (50, 36, 30), (90, 50, 46), (160, 160, 170)), ("curupira", (60, 110, 50), (210, 50, 30), (140, 100, 70)),
                                   ("aswang", (50, 30, 40), (150, 120, 110), (230, 40, 30)), ("bunyip", (80, 70, 50), (60, 80, 60), (230, 220, 200)),
                                   ("gu", (150, 90, 60), (90, 100, 60), (200, 60, 40)), ("skoll", (200, 90, 30), (255, 140, 30), (255, 230, 120)),
                                   ("hati", (40, 60, 90), (60, 200, 220), (180, 250, 255))):
        save_item(f"{name}_spawn_egg", egg(name, base, dark, spot))


def data():
    def drop(item, lo, hi, loot_lo=0, loot_hi=1):
        return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": loot_lo, "max": loot_hi}}]}]}
    def loot(name, pools):
        wjson(os.path.join(D, "loot_table", "entities", f"{name}.json"), {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{name}"})
    loot("black_shuck", [drop(f"{NS}:black_shuck_fur", 1, 2), drop("minecraft:bone", 1, 3)])
    loot("pooka", [drop(f"{NS}:pooka_mane", 1, 2), drop("minecraft:leather", 1, 2)])
    loot("krampus", [drop(f"{NS}:krampus_chain", 1, 2), drop("minecraft:iron_nugget", 2, 6)])
    loot("curupira", [drop(f"{NS}:curupira_mane", 1, 2), drop("minecraft:cocoa_beans", 1, 3)])
    loot("aswang", [drop(f"{NS}:aswang_tongue", 1, 1), drop("minecraft:phantom_membrane", 0, 1)])
    loot("bunyip", [drop(f"{NS}:bunyip_hide", 1, 2), drop("minecraft:cod", 1, 3)])
    loot("gu", [drop(f"{NS}:gu_venom_sac", 1, 1), drop("minecraft:spider_eye", 1, 2), drop("minecraft:brick", 1, 3)])
    loot("skoll", [drop(f"{NS}:skoll_fur", 1, 2), drop("minecraft:blaze_powder", 0, 2)])
    loot("hati", [drop(f"{NS}:hati_fur", 1, 2), drop("minecraft:soul_sand", 0, 2)])

    def spawn(mob, biomes, w, lo=1, hi=1):
        wjson(os.path.join(D, "neoforge", "biome_modifier", f"add_{mob}_spawns.json"), {
            "type": "neoforge:add_spawns", "biomes": biomes, "spawners": {"type": f"{NS}:{mob}", "weight": w, "minCount": lo, "maxCount": hi}})
    b = lambda *names: [f"minecraft:{n}" for n in names]
    spawn("black_shuck", b("plains", "swamp", "taiga", "old_growth_spruce_taiga", "meadow"), 3)
    spawn("pooka", b("plains", "swamp", "meadow", "windswept_hills"), 2)
    spawn("krampus", b("snowy_plains", "snowy_taiga", "grove", "snowy_slopes", "ice_spikes"), 3)
    spawn("curupira", b("jungle", "sparse_jungle", "bamboo_jungle"), 2)
    spawn("aswang", b("plains", "savanna", "jungle", "sparse_jungle", "forest"), 3)
    spawn("bunyip", b("swamp", "mangrove_swamp", "river"), 3)
    spawn("gu", b("swamp", "mangrove_swamp", "dark_forest", "dripstone_caves", "lush_caves"), 3)
    spawn("skoll", ["minecraft:nether_wastes"], 3)
    spawn("hati", ["minecraft:soul_sand_valley"], 3)


LANG = {
    "entity.animalfolklore.black_shuck": ("블랙 샥", "Black Shuck"),
    "entity.animalfolklore.pooka": ("푸카", "Púca"),
    "entity.animalfolklore.krampus": ("크람푸스", "Krampus"),
    "entity.animalfolklore.curupira": ("쿠루피라", "Curupira"),
    "entity.animalfolklore.aswang": ("아스왕", "Aswang"),
    "entity.animalfolklore.bunyip": ("부니입", "Bunyip"),
    "entity.animalfolklore.gu": ("고독", "Gu"),
    "entity.animalfolklore.skoll": ("스콜", "Sköll"),
    "entity.animalfolklore.hati": ("하티", "Hati"),
    "item.animalfolklore.black_shuck_fur": ("블랙 샥의 그림자 털", "Black Shuck Shadow Fur"),
    "tooltip.animalfolklore.black_shuck_fur.0": ("빛을 빨아들이는 듯 새까만 털", "Fur so black it seems to swallow light"),
    "item.animalfolklore.pooka_mane": ("푸카의 검은 갈기", "Púca's Black Mane"),
    "tooltip.animalfolklore.pooka_mane.0": ("쥐면 모양이 조금씩 바뀌는 갈기", "A mane that shifts shape in your hand"),
    "item.animalfolklore.krampus_chain": ("크람푸스의 사슬 고리", "Krampus Chain Link"),
    "tooltip.animalfolklore.krampus_chain.0": ("겨울밤의 냉기가 서린 묵직한 쇠고리", "A heavy iron link cold with winter night"),
    "item.animalfolklore.curupira_mane": ("쿠루피라의 붉은 갈기", "Curupira's Red Mane"),
    "tooltip.animalfolklore.curupira_mane.0": ("불꽃처럼 붉은 숲 수호자의 머리칼", "The flame-red hair of the forest guardian"),
    "item.animalfolklore.aswang_tongue": ("아스왕의 가시 혀", "Aswang's Barbed Tongue"),
    "tooltip.animalfolklore.aswang_tongue.0": ("대롱처럼 속이 빈 길고 가는 혀", "A long, thin, hollow tongue like a straw"),
    "item.animalfolklore.bunyip_hide": ("부니입의 가죽", "Bunyip Hide"),
    "tooltip.animalfolklore.bunyip_hide.0": ("늪물이 스며 미끈한 두꺼운 가죽", "Thick hide, slick with swamp water"),
    "item.animalfolklore.gu_venom_sac": ("고독의 독낭", "Gu Venom Sac"),
    "tooltip.animalfolklore.gu_venom_sac.0": ("항아리 속 독충들의 독이 모두 모인 주머니", "A sac holding the venom of every bug in the jar"),
    "item.animalfolklore.skoll_fur": ("스콜의 불꽃 털", "Sköll's Flame Fur"),
    "tooltip.animalfolklore.skoll_fur.0": ("해를 쫓던 늑대의 털. 늘 따뜻하다", "Fur of the wolf that chases the sun. Always warm"),
    "item.animalfolklore.hati_fur": ("하티의 푸른 털", "Hati's Blue Fur"),
    "tooltip.animalfolklore.hati_fur.0": ("달을 쫓던 늑대의 털. 영혼 불꽃처럼 푸르다", "Fur of the wolf that chases the moon. Blue as soul fire"),
    "message.animalfolklore.pooka.thrown": ("푸카가 히힝 웃으며 너를 내던졌다!", "The púca whinnies with laughter and throws you off!"),
    "message.animalfolklore.curupira.whistle": ("휘파람 소리… 어느 쪽에서 왔는지 모르겠다", "A whistle... you can't tell which way you came from"),
    "message.animalfolklore.bunyip.roar": ("물속에서 무언가 울부짖는다… 다리가 떨린다", "Something roars from the water... your legs tremble"),
}
for _n, _ko, _en in (("black_shuck", "블랙 샥", "Black Shuck"), ("pooka", "푸카", "Púca"), ("krampus", "크람푸스", "Krampus"),
                     ("curupira", "쿠루피라", "Curupira"), ("aswang", "아스왕", "Aswang"), ("bunyip", "부니입", "Bunyip"),
                     ("gu", "고독", "Gu"), ("skoll", "스콜", "Sköll"), ("hati", "하티", "Hati")):
    LANG[f"item.animalfolklore.{_n}_spawn_egg"] = (f"{_ko} 생성 알", f"{_en} Spawn Egg")


def lang():
    for code, i in (("ko_kr", 0), ("en_us", 1)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update({k: v[i] for k, v in LANG.items()})
        wjson(p, cur)


if __name__ == "__main__":
    big_dog("black_shuck", (20, 18, 22), (34, 30, 36), (220, 20, 20), 9907, one_eye=True)
    big_dog("skoll", (200, 90, 30), (150, 50, 20), (255, 240, 160), 9908, glow=(255, 200, 60))
    big_dog("hati", (40, 60, 90), (30, 40, 70), (180, 250, 255), 9909, glow=(80, 220, 240))
    big_dog("bunyip", (80, 70, 50), (56, 70, 50), (230, 220, 200), 9910)
    pooka(); gu(); krampus(); curupira(); aswang()
    items(); data(); lang()
