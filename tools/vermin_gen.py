# 독충 일반급 4종(거대 말벌·거대 전갈·거대 나방·거대 독거미) + 독충 장비: 텍스처 + 아이템 + 루트테이블 + 스폰 + 조합법 + 태그 + 번역
# 실행: python3 tools/vermin_gen.py  (저장소 루트에서). UV는 vermin/client/*Model.java 와 같아야 한다.
# 무늬(줄무늬·점·체크)는 쓰지 않는다: 덩어리마다 한 색 + 위가 밝고 아래가 어두운 음영만.
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, wjson, save_item, outline, egg
from sea_mobs_gen import paint

ROOT_DATA = os.path.join(D, "..")


def save(T, name):
    T.img.save(os.path.join(A, "textures", "entity", f"{name}.png"))


def tone(c, d):
    return tuple(max(0, min(255, v + d)) for v in c[:3]) + tuple(c[3:])


def shade(base, k, y, h):
    """윗면 밝게, 아랫면 어둡게, 옆면은 위에서 아래로 조금씩 어둡게."""
    if k == "top": return tone(base, 18)
    if k == "bottom": return tone(base, -28)
    return tone(base, int(10 - 22 * (y / max(1, h - 1))))


def solid(base):
    return lambda k, x, y, w, h: shade(base, k, y, h)


# ------------------------------------------------------------------ 거대 말벌
def wasp():
    T = Tex(64, 64, 9701)
    BLACK, AMBER, YEL, EYE = (36, 32, 30), (196, 120, 36), (226, 176, 50), (120, 30, 24)
    paint(T, 0, 0, 5, 5, 6, solid(BLACK))                                      # 가슴
    def head(k, x, y, w, h):
        if k == "north" and y == 1 and x in (0, 3): return EYE                 # 겹눈
        if k == "north" and y == h - 1: return AMBER                           # 큰턱
        return shade(BLACK, k, y, h)
    paint(T, 0, 12, 4, 4, 3, head)
    paint(T, 30, 12, 1, 4, 0, lambda k, x, y, w, h: (60, 52, 46))               # 더듬이
    def belly(k, x, y, w, h):
        # 앞쪽 2/3 누런 배, 끝 1/3 검은 배 (가로 줄무늬 대신 두 덩어리)
        if k in ("west", "east"): tip = x >= w * 2 // 3
        elif k in ("top", "bottom"): tip = y >= h * 2 // 3
        else: tip = k == "south"
        return shade(BLACK if tip else YEL, k, y, h)
    paint(T, 0, 20, 6, 6, 8, belly)
    paint(T, 28, 20, 1, 1, 3, lambda k, x, y, w, h: (30, 26, 24))              # 독침
    paint(T, 0, 36, 10, 0, 5, lambda k, x, y, w, h: (214, 224, 232, 150) if 0 < x < w - 1 or 0 < y < h - 1 else (150, 140, 110, 210))   # 날개 (반투명)
    paint(T, 40, 0, 1, 5, 1, lambda k, x, y, w, h: AMBER if y < 2 else (60, 46, 30))
    pass   # giant_wasp 겉모습은 tools/boss3d/vermin.py


# ------------------------------------------------------------------ 거대 전갈
def scorpion():
    T = Tex(64, 64, 9702)
    SHELL, DARK, STING = (150, 102, 52), (110, 72, 38), (60, 36, 24)
    paint(T, 0, 0, 8, 4, 10, solid(SHELL))
    def head(k, x, y, w, h):
        if k == "top" and y == 0 and x in (2, 3): return (20, 16, 14)          # 머리 위 눈 한 쌍
        return shade(SHELL, k, y, h)
    paint(T, 0, 14, 6, 3, 3, head)
    paint(T, 20, 14, 2, 2, 5, solid(DARK))                                     # 팔
    paint(T, 36, 0, 3, 3, 4, solid(tone(SHELL, 10)))                           # 집게
    paint(T, 0, 22, 3, 3, 4, solid(tone(SHELL, -8)))                           # 꼬리 마디
    paint(T, 16, 22, 2, 2, 3, lambda k, x, y, w, h: STING if (k != "north" or y > 0) else (200, 180, 120))
    paint(T, 40, 14, 6, 1, 1, lambda k, x, y, w, h: DARK if x < 4 else STING)
    pass   # giant_scorpion 겉모습은 tools/boss3d/vermin.py


# ------------------------------------------------------------------ 거대 나방
def moth():
    T = Tex(64, 64, 9703)
    FUZZ, WING, WING_E, EYE = (176, 160, 132), (150, 136, 116), (108, 96, 84), (30, 26, 24)
    paint(T, 0, 0, 3, 3, 8, solid(FUZZ))
    def head(k, x, y, w, h):
        if k == "north" and y == 1 and x in (0, 2): return EYE
        return shade(tone(FUZZ, 10), k, y, h)
    paint(T, 0, 12, 3, 3, 2, head)
    paint(T, 12, 12, 2, 4, 0, lambda k, x, y, w, h: (190, 170, 130))           # 깃털 더듬이
    def wing(k, x, y, w, h):
        # 몸 쪽이 짙고 끝으로 갈수록 옅어지는 날개, 가장자리만 한 줄 더 짙게 (무늬 없음)
        fx = x / max(1, w - 1)
        if k == "bottom": fx = 1 - fx                                          # 아랫면은 좌우가 뒤집혀 있다
        if y == 0 or y == h - 1 or (fx > 0.95): return WING_E
        t = min(1.0, fx * 1.2)
        return tuple(int(WING[i] * (1 - t) + (196, 184, 160)[i] * t) for i in range(3))
    paint(T, 0, 20, 12, 0, 10, wing)
    paint(T, 24, 0, 1, 3, 1, lambda k, x, y, w, h: (120, 104, 84))
    pass   # giant_moth 겉모습은 tools/boss3d/vermin.py


# ------------------------------------------------------------------ 거대 독거미
def spider():
    T = Tex(64, 64, 9704)
    HAIR, HAIR_D, FANG, EYE = (70, 50, 40), (52, 36, 30), (30, 22, 20), (190, 40, 36)
    paint(T, 0, 0, 10, 8, 11, solid(HAIR))                                     # 배
    paint(T, 0, 20, 6, 6, 6, solid(HAIR_D))                                    # 머리가슴
    def head(k, x, y, w, h):
        if k == "north" and y == 1 and x in (1, 2, 3, 4): return EYE           # 눈 네 개가 한 줄로
        return shade(HAIR_D, k, y, h)
    paint(T, 26, 20, 6, 5, 5, head)
    paint(T, 48, 20, 1, 2, 1, lambda k, x, y, w, h: FANG)
    paint(T, 0, 34, 14, 2, 2, lambda k, x, y, w, h: shade(HAIR if x < 10 else HAIR_D, k, y, h))
    pass   # giant_venom_spider 겉모습은 tools/boss3d/vermin.py


# ------------------------------------------------------------------ 거대 허물 날개 (겉날개 모양 날개 층, 64x32)
def slough_wings():
    T = Tex(64, 32, 9705)
    PALE, PALE_D, DUST = (214, 204, 176), (176, 164, 136), (150, 138, 150)
    def wing(k, x, y, w, h):
        if k not in ("north", "south"): return PALE_D
        # 위쪽 넓고 아래로 좁아지는 날개 모양 (모양 밖은 투명)
        half = (w - 1) * (1.0 - 0.55 * (y / (h - 1)))
        xx = x if k == "north" else w - 1 - x
        if xx > half + 0.5: return None
        t = y / (h - 1)                                                        # 아래로 갈수록 나방 날개의 잿빛
        c = tuple(int(PALE[i] * (1 - t * 0.7) + DUST[i] * t * 0.7) for i in range(3))
        if xx > half - 0.6 or y == 0: c = PALE_D                               # 가장자리
        return c
    paint(T, 22, 0, 10, 20, 2, wing)
    p = os.path.join(A, "textures", "entity", "equipment", "wings", "giant_slough_wings.png")
    os.makedirs(os.path.dirname(p), exist_ok=True)
    T.img.save(p)
    wjson(os.path.join(A, "equipment", "giant_slough_wings.json"), {"layers": {"wings": [{"texture": f"{NS}:giant_slough_wings"}]}})


# ------------------------------------------------------------------ 아이템
def items():
    def blob(seed, fn, oc=(30, 30, 36)):
        T = Tex(16, 16, seed)
        for x in range(16):
            for y in range(16):
                c = fn(x, y)
                if c: T.px(x, y, c, 4)
        outline(T, oc)
        return T.img
    # 말벌 독침: 비스듬한 검은 바늘 + 뿌리의 누런 독주머니
    def wasp_sting(x, y):
        if (x - 4) ** 2 + (y - 11) ** 2 < 7: return (226, 176, 50)
        if abs((x - 4) - (11 - y)) < 1.0 and 5 <= x <= 13 and y >= 2: return (40, 34, 30) if x < 11 else (90, 80, 70)
        return None
    save_item("giant_wasp_stinger", blob(9711, wasp_sting))
    # 전갈 독침: 둥근 독샘 + 휜 갈고리
    def scorp(x, y):
        if (x - 6) ** 2 / 9 + (y - 10) ** 2 / 6 <= 1: return (150, 102, 52)
        r = math.hypot(x - 9, y - 6)
        if 3.2 < r < 4.6 and (x > 9 or y < 6) and not (x < 9 and y > 6): return (70, 44, 28)
        return None
    save_item("giant_scorpion_stinger", blob(9712, scorp))
    # 나방 독날개: 넓은 날개 한 장, 몸 쪽 짙고 끝 옅게
    def mwing(x, y):
        # 앞날개(크고 둥근) + 뒷날개(작은) 두 장이 겹친 한쪽 날개
        fore = ((x - 8.5) / 6.5) ** 2 + ((y - 6.0) / 4.5) ** 2 <= 1
        hind = ((x - 6.5) / 4.5) ** 2 + ((y - 11.0) / 3.5) ** 2 <= 1
        if not (fore or hind or (1 <= x <= 3 and 5 <= y <= 12)): return None
        if 1 <= x <= 3 and 5 <= y <= 12: return (120, 104, 84)                 # 몸 쪽 뿌리
        t = min(1.0, (x - 2) / 12.0)
        c = tuple(int((150, 136, 116)[i] * (1 - t) + (204, 192, 168)[i] * t) for i in range(3))
        return c if fore else tuple(v - 18 for v in c)
    save_item("giant_moth_wing", blob(9713, mwing, (90, 80, 70)))
    # 독거미 독니: 털 난 뿌리 + 검은 갈고리 독니
    def sfang(x, y):
        if 2 <= x <= 7 and 2 <= y <= 6: return (70, 50, 40)
        r = math.hypot(x - 4, y - 7)
        if 4.2 < r < 6.0 and x > 4 and y > 6: return (30, 22, 20)
        return None
    save_item("giant_venom_spider_fang", blob(9714, sfang))
    # 가득 찬 고독: 뚜껑 덮인 질항아리 (초록 독기가 새어 나옴)
    def jar(x, y):
        if 2 <= y <= 3 and 5 <= x <= 10: return (90, 70, 50)                   # 뚜껑
        if y == 1 and 7 <= x <= 8: return (120, 200, 90)                        # 새는 독기
        if 4 <= y <= 14 and (x - 7.5) ** 2 / (6 - abs(y - 9) * 0.25) ** 2 + 0 <= 1: return (170, 96, 60) if y < 10 else (140, 76, 48)
        return None
    save_item("full_gu", blob(9715, jar))
    # 칼루팔릭 손톱검: 길쭉한 검푸른 손톱 날 + 짧은 손잡이
    def nail_sword(x, y):
        d = x - (15 - y)
        if 9 <= x and y <= 6 and abs(d) < 1.2: return (70, 96, 86) if d < 0 else (40, 56, 50)
        if 5 <= x <= 10 and 5 <= y <= 10 and abs(d) < 1.3: return (96, 130, 118)
        if abs((x - 4) - (y - 11)) <= 0 and 3 <= x <= 7: return (100, 30, 34)   # 굳은 피 감은 자루
        if 1 <= x <= 3 and 12 <= y <= 14 and abs(x - (15 - y)) < 1.5: return (90, 66, 40)
        return None
    save_item("qalupalik_nail_sword", blob(9716, nail_sword))
    # 네잎클로버 반지: 실 고리 + 작은 네잎
    def ring(x, y):
        r = math.hypot(x - 7.5, y - 9.5)
        if 3.6 < r < 5.0 and y > 6: return (226, 220, 200)
        for cx, cy in ((6.5, 3.5), (8.5, 3.5), (6.5, 5.5), (8.5, 5.5)):
            if math.hypot(x - cx, y - cy) < 1.2: return (70, 160, 70)
        return None
    save_item("four_leaf_clover_ring", blob(9717, ring, (40, 60, 40)))
    # 거대 허물 날개: 접힌 날개 한 쌍
    def swings(x, y):
        # 가운데에서 위로 벌어진 날개 한 쌍 (위가 넓고 아래로 좁다)
        for side in (-1, 1):
            xx = (x - 7.5) * side
            ex, ey = 4.2, 6.5 - (y - 7) * 0.0
            if ((xx - 4.0) / 3.8) ** 2 + ((y - 6.0) / 5.5) ** 2 <= 1 or (0.5 <= xx <= 2 and 3 <= y <= 12):
                t = y / 14.0
                c = tuple(int((214, 204, 176)[i] * (1 - t * 0.6) + (150, 138, 150)[i] * t * 0.6) for i in range(3))
                return c if xx > 1.5 else tuple(v - 30 for v in c)
        return None
    save_item("giant_slough_wings", blob(9718, swings, (110, 100, 84)))
    for name, base, dark, spot in (("giant_wasp", (226, 176, 50), (36, 32, 30), (196, 120, 36)),
                                   ("giant_scorpion", (150, 102, 52), (60, 36, 24), (110, 72, 38)),
                                   ("giant_moth", (176, 160, 132), (108, 96, 84), (200, 188, 164)),
                                   ("giant_venom_spider", (70, 50, 40), (30, 22, 20), (190, 40, 36))):
        save_item(f"{name}_spawn_egg", egg(name, base, dark, spot))


# ------------------------------------------------------------------ 데이터
def data():
    def drop(item, lo, hi, loot_lo=0, loot_hi=1):
        return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": loot_lo, "max": loot_hi}}]}]}

    def loot(name, pools):
        wjson(os.path.join(D, "loot_table", "entities", f"{name}.json"), {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{name}"})
    loot("giant_wasp", [drop(f"{NS}:giant_wasp_stinger", 0, 1), drop("minecraft:honeycomb", 0, 1, 0, 0)])
    loot("giant_scorpion", [drop(f"{NS}:giant_scorpion_stinger", 0, 1), drop("minecraft:bone", 0, 1)])
    loot("giant_moth", [drop(f"{NS}:giant_moth_wing", 0, 1), drop("minecraft:string", 0, 2)])
    loot("giant_venom_spider", [drop(f"{NS}:giant_venom_spider_fang", 0, 1), drop("minecraft:string", 0, 2), drop("minecraft:spider_eye", 0, 1, 0, 0)])

    def spawn(mob, biomes, w, lo=1, hi=1):
        wjson(os.path.join(D, "neoforge", "biome_modifier", f"add_{mob}_spawns.json"), {
            "type": "neoforge:add_spawns", "biomes": biomes, "spawners": {"type": f"{NS}:{mob}", "weight": w, "minCount": lo, "maxCount": hi}})
    b = lambda *names: [f"minecraft:{n}" for n in names]
    spawn("giant_wasp", b("flower_forest", "forest", "birch_forest", "meadow", "plains", "sunflower_plains"), 6, 1, 2)
    spawn("giant_scorpion", b("desert", "badlands", "eroded_badlands", "wooded_badlands", "savanna"), 7)
    spawn("giant_moth", b("dark_forest", "taiga", "old_growth_pine_taiga", "forest", "birch_forest"), 6)
    spawn("giant_venom_spider", b("jungle", "bamboo_jungle", "sparse_jungle", "swamp", "mangrove_swamp", "lush_caves"), 6)

    def recipe(name, ings, result, count=1, cat="equipment"):
        wjson(os.path.join(D, "recipe", f"{name}.json"), {"type": "minecraft:crafting_shapeless", "category": cat, "ingredients": ings,
                                                          "result": {"id": result, "count": count}})
    recipe("qalupalik_nail_sword", [f"{NS}:qalupalik_nail", f"{NS}:qalupalik_nail", f"{NS}:upir_blood", "minecraft:stick"], f"{NS}:qalupalik_nail_sword")
    def shaped(name, pattern, key, result, count=1, cat="equipment"):
        wjson(os.path.join(D, "recipe", f"{name}.json"), {"type": "minecraft:crafting_shaped", "category": cat, "pattern": pattern, "key": key,
                                                          "result": {"id": result, "count": count}})
    shaped("four_leaf_clover_ring", ["CSC"], {"C": f"{NS}:four_leaf_clover", "S": "minecraft:string"}, f"{NS}:four_leaf_clover_ring")
    shaped("giant_slough_wings", ["SSS", "VSV", "WSW"], {"S": f"{NS}:giant_serpent_slough", "V": f"{NS}:giant_toad_venom", "W": f"{NS}:giant_moth_wing"}, f"{NS}:giant_slough_wings")
    recipe("full_gu", [f"{NS}:gu_venom_sac"] + [f"#{NS}:gu_venoms"] * 8, f"{NS}:full_gu", cat="misc")

    # 고독에 넣는 독: 독침·독날개·독니·독 점액 (종류 상관없이)
    wjson(os.path.join(D, "tags", "item", "gu_venoms.json"), {"replace": False, "values": [f"{NS}:{n}" for n in (
        "giant_wasp_stinger", "giant_scorpion_stinger", "giant_moth_wing", "giant_venom_spider_fang", "giant_centipede_fang", "giant_toad_venom")]})

    def add_tag(path, *ids):
        p = os.path.join(ROOT_DATA, *path)
        t = json.load(open(p, encoding="utf-8")) if os.path.exists(p) else {"replace": False, "values": []}
        for i in ids:
            if i not in t["values"]: t["values"].append(i)
        wjson(p, t)
    add_tag(("minecraft", "tags", "item", "swords.json"), f"{NS}:qalupalik_nail_sword")
    add_tag(("minecraft", "tags", "item", "chest_armor.json"), f"{NS}:giant_slough_wings")
    add_tag(("curios", "tags", "item", "ring.json"), f"{NS}:four_leaf_clover_ring")
    # 반지 칸 크기는 Curios 기본(1칸) 그대로: slots/ring.json 을 두지 않는다 (ADD 1을 두면 2칸이 된다)
    ep = os.path.join(D, "curios", "entities", "players.json")
    e = json.load(open(ep, encoding="utf-8"))
    for s in ("ring", "bracelet", "curio"):   # 팔찌·기타 칸은 아직 쓰는 아이템 없이 열어 둔다 (사용자 요청: 장신구 12칸)
        if s not in e["slots"]: e["slots"].append(s)
    wjson(ep, e)


LANG = {  # 키: (한국어, 영어)
    "entity.animalfolklore.giant_wasp": ("거대 말벌", "Giant Wasp"),
    "entity.animalfolklore.giant_scorpion": ("거대 전갈", "Giant Scorpion"),
    "entity.animalfolklore.giant_moth": ("거대 나방", "Giant Moth"),
    "entity.animalfolklore.giant_venom_spider": ("거대 독거미", "Giant Venom Spider"),
    "entity.animalfolklore.gu_summon": ("고독", "Gu"),
    "entity.animalfolklore.gu_stinger": ("고독의 독침", "Gu Stinger"),
    "item.animalfolklore.giant_wasp_stinger": ("거대 말벌의 독침", "Giant Wasp Stinger"),
    "tooltip.animalfolklore.giant_wasp_stinger.0": ("끝이 바늘처럼 가는 검은 독침", "A black stinger as fine as a needle"),
    "tooltip.animalfolklore.giant_wasp_stinger.1": ("고독의 독낭에 넣는 독 재료", "A venom for the gu venom sac"),
    "item.animalfolklore.giant_scorpion_stinger": ("거대 전갈의 독침", "Giant Scorpion Stinger"),
    "tooltip.animalfolklore.giant_scorpion_stinger.0": ("독샘이 달린 갈고리 꼬리 끝", "A hooked tail tip with its venom gland"),
    "tooltip.animalfolklore.giant_scorpion_stinger.1": ("고독의 독낭에 넣는 독 재료", "A venom for the gu venom sac"),
    "item.animalfolklore.giant_moth_wing": ("거대 나방의 독날개", "Giant Moth Venom Wing"),
    "tooltip.animalfolklore.giant_moth_wing.0": ("만지면 가루가 묻어나는 독나방 날개", "A venomous moth wing that leaves dust on your fingers"),
    "tooltip.animalfolklore.giant_moth_wing.1": ("고독의 독낭에 넣는 독 재료. 거대 허물 날개의 재료", "A venom for the gu venom sac. Used for giant slough wings"),
    "item.animalfolklore.giant_venom_spider_fang": ("거대 독거미의 독니", "Giant Venom Spider Fang"),
    "tooltip.animalfolklore.giant_venom_spider_fang.0": ("털 난 뿌리에 굽은 검은 독니", "A curved black fang on a hairy base"),
    "tooltip.animalfolklore.giant_venom_spider_fang.1": ("고독의 독낭에 넣는 독 재료", "A venom for the gu venom sac"),
    "item.animalfolklore.full_gu": ("가득 찬 고독", "Filled Gu Jar"),
    "tooltip.animalfolklore.full_gu.0": ("고독의 독낭에 독 여덟 가지를 채운 항아리", "A jar where the gu sac has eaten eight venoms"),
    "tooltip.animalfolklore.full_gu.1": ("들고 쓰면 내 편 고독이 나와 그 자리 반경 20칸 안을 지키며 다가오는 적을 모두 공격한다 (죽거나 사라질 때까지, 나와 내 동물은 건드리지 않음)", "Use to release a friendly gu that guards that spot (20-block radius) and attacks every enemy that comes near, until it dies or despawns (spares you and your pets)"),
    "tooltip.animalfolklore.full_gu.2": ("물기 피해 8, 독침 피해 5 (4~16블록). 30% 확률로 독 Ⅱ 4초", "Bite 8 damage, sting 5 damage (4-16 blocks). 30% chance of Poison II for 4 s"),
    "item.animalfolklore.qalupalik_nail_sword": ("칼루팔릭 손톱검", "Qalupalik Nail Sword"),
    "tooltip.animalfolklore.qalupalik_nail_sword.0": ("얼음 밑에서 아이를 낚아채던 긴 손톱을 벼린 검 (철 검급)", "A sword forged from the long nails that snatched children under the ice (iron tier)"),
    "tooltip.animalfolklore.qalupalik_nail_sword.1": ("벨 때 10% 확률로 냉기 피해 10 (얼어붙고 잠깐 느려짐)", "10% chance on hit to deal 10 frost damage (freezes and slows briefly)"),
    "item.animalfolklore.four_leaf_clover_ring": ("네잎클로버 반지", "Four-Leaf Clover Ring"),
    "tooltip.animalfolklore.four_leaf_clover_ring.0": ("네잎클로버 두 잎을 실로 엮은 반지", "Two four-leaf clovers knotted into a ring with string"),
    "tooltip.animalfolklore.four_leaf_clover_ring.1": ("장신구 반지 칸에 끼면 늘 행운 I, 잡은 몹이 약탈 I만큼 더 떨군다", "In the ring slot: always Luck I, and mobs you kill drop as if with Looting +1"),
    "tooltip.animalfolklore.four_leaf_clover_ring.2": ("Curios가 없으면 왼손에 들고 있을 때 효과", "Without Curios, works while held in the off hand"),
    "item.animalfolklore.giant_slough_wings": ("거대 허물 날개", "Giant Slough Wings"),
    "tooltip.animalfolklore.giant_slough_wings.0": ("구렁이 허물에 독나방 날개를 붙인 날개옷 (철 갑옷급 상의)", "A wing-cloak of serpent slough and venom-moth wings (iron-tier chest)"),
    "tooltip.animalfolklore.giant_slough_wings.1": ("독 내성 +1: 독 Ⅰ은 걸리지 않고, Ⅱ 이상은 한 단계 약하게", "Poison resistance +1: immune to Poison I, higher levels one step weaker"),
    "tooltip.animalfolklore.giant_slough_wings.2": ("떨어지는 중 점프를 한 번 더 누르면 5초 동안 느린 낙하 (내구도 1)", "Press jump again while falling for 5 s of slow falling (1 durability)"),
    "bestiary.animalfolklore.hint.giant_wasp": ("꽃숲·숲·초원의 밤", "flower forests, forests, plains at night"),
    "bestiary.animalfolklore.hint.giant_scorpion": ("사막·악지", "deserts, badlands"),
    "bestiary.animalfolklore.hint.giant_moth": ("어두운 숲·타이가의 밤", "dark forests, taiga at night"),
    "bestiary.animalfolklore.hint.giant_venom_spider": ("정글·늪·무성한 동굴", "jungles, swamps, lush caves"),
}
for _n, _ko, _en in (("giant_wasp", "거대 말벌", "Giant Wasp"), ("giant_scorpion", "거대 전갈", "Giant Scorpion"),
                     ("giant_moth", "거대 나방", "Giant Moth"), ("giant_venom_spider", "거대 독거미", "Giant Venom Spider")):
    LANG[f"item.animalfolklore.{_n}_spawn_egg"] = (f"{_ko} 생성 알", f"{_en} Spawn Egg")


def lang():
    for code, i in (("ko_kr", 0), ("en_us", 1)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update({k: v[i] for k, v in LANG.items()})
        wjson(p, cur)


if __name__ == "__main__":
    wasp(); scorpion(); moth(); spider(); slough_wings()
    items(); data(); lang()
