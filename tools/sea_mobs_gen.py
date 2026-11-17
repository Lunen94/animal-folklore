# 바다 설화 몹(부 다리야·세이렌·인어·핀코야·우미보즈): 텍스처 + 아이템 + 루트테이블 + 스폰 + 인어 섬 + 조합법 + 번역 + sounds.json
# 실행: python3 tools/sea_mobs_gen.py  (저장소 루트에서). 소리는 tools/sea_sounds.py
import json, math, os, random, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, ROOT, NS, Tex, faces, mix, wjson, save_item, outline, egg

# ------------------------------------------------------------------ 공용 칠하기
def paint(T, u, v, w, h, d, fn):
    """fn(face, lx, ly, fw, fh) -> 색 또는 None(투명)."""
    for k, r in faces(u, v, w, h, d).items():
        x0, y0, fw, fh = r
        for x in range(x0, x0 + fw):
            for y in range(y0, y0 + fh):
                c = fn(k, x - x0, y - y0, fw, fh)
                if c is not None:
                    T.px(x, y, c)


def face8(k, x, y, skin, eye, lip=None, brow=None, extra=None):
    """8x8 머리: 앞(north)에 눈·입."""
    if k == "north":
        if extra:
            c = extra(x, y)
            if c: return c
        if y == 3 and x in (1, 2, 5, 6):
            return eye if x in (2, 5) else (240, 240, 240)
        if brow and y == 2 and x in (1, 2, 5, 6):
            return brow
        if lip and y == 6 and x in (3, 4):
            return lip
    return skin


def hair_overlay(T, u, v, hair, hair_d, bangs=2, sides=True):
    def fn(k, x, y, w, h):
        if k == "north":
            return (hair if (x + y) % 3 else hair_d) if y < bangs or (x in (0, 7) and y < 7) else None
        if k == "bottom":
            return None
        if k in ("west", "east"):
            return (hair if (x * 2 + y) % 4 else hair_d) if sides else (hair if y < 3 else None)
        return hair if (x + y * 2) % 5 else hair_d
    paint(T, u, v, 8, 8, 8, fn)


def scales(x, y, a, b):
    return b if (x + (y // 2) * 2) % 4 == 0 or (y % 2 == 0 and x % 4 == 2) else a


# ------------------------------------------------------------------ 인어 · 세이렌 (64x64)
def merfolk(name, skin, hair, hair_d, tail, tail_d, belly, top, eye, lip, face_extra=None, skin_shade=None):
    T = Tex(64, 64, hash(name) & 0xffff)
    shade = skin_shade or mix(skin, (0, 0, 0), 0.15)
    paint(T, 0, 0, 8, 8, 8, lambda k, x, y, w, h: face8(k, x, y, skin if k != "south" else hair, eye, lip, None, face_extra)
          if k != "top" else hair)
    hair_overlay(T, 32, 0, hair, hair_d)
    # 몸통 7x8x4: 가슴에 조개·해초 띠
    def torso(k, x, y, w, h):
        if k in ("north", "south", "west", "east") and y in (2, 3):
            return top if (x + y) % 3 else mix(top, (0, 0, 0), 0.2)
        if k == "south" and y < 6:
            return hair if (x + y) % 3 else hair_d                    # 등에 늘어진 머리
        return skin if y < 7 else mix(skin, tail, 0.5)
    paint(T, 16, 16, 7, 8, 4, torso)
    paint(T, 40, 16, 3, 9, 3, lambda k, x, y, w, h: shade if y >= 8 else skin)
    for (u, v, w, h, d) in ((0, 29, 6, 6, 4), (20, 29, 5, 5, 3), (36, 29, 3, 3, 2)):
        paint(T, u, v, w, h, d, lambda k, x, y, ww, hh: belly if k == "north" and 0 < x < ww - 1 else scales(x, y, tail, tail_d))
    # 뒷머리 판 9x14x1
    paint(T, 0, 46, 9, 14, 1, lambda k, x, y, w, h: None if (k in ("south", "north") and y == h - 1 and x % 2) else (hair if (x + y) % 3 else hair_d))
    # 꼬리지느러미 10x5x0 (부채꼴)
    def fin(k, x, y, w, h):
        cx = abs(x - 4.5)
        if y > 1 + cx * 0.55 and cx < 1.5: return None             # 가운데 홈
        return mix(tail, (255, 255, 255), 0.35) if (x % 2 == 0) else tail
    paint(T, 22, 46, 10, 5, 0, fin)
    T.img.save(os.path.join(A, "textures", "entity", f"{name}.png"))


# ------------------------------------------------------------------ 부 다리야 (64x64)
def bu_darya():
    T = Tex(64, 64, 401)
    SK, SK_D, HAIR, HAIR_D, EYE = (88, 112, 100), (60, 80, 72), (48, 70, 32), (30, 44, 20), (232, 232, 150)

    def head(k, x, y, w, h):
        if k == "north":
            if y == 3 and x in (1, 2, 5, 6): return EYE if x in (2, 5) else (20, 30, 26)
            if y == 6 and 1 <= x <= 6: return (24, 30, 28) if x % 2 else (200, 200, 180)   # 이빨 드러난 입
            if y == 5 and x in (3, 4): return SK_D
        return SK if (x * 3 + y) % 5 else SK_D
    paint(T, 0, 0, 8, 8, 8, head)

    def hair(k, x, y, w, h):
        if k == "north": return (HAIR if x % 2 else HAIR_D) if y < 2 or (x in (0, 7)) else None
        if k == "bottom": return None
        return HAIR if (x + y) % 3 else HAIR_D
    paint(T, 32, 0, 8, 8, 8, hair)
    paint(T, 0, 48, 9, 12, 0, lambda k, x, y, w, h: None if (y > 6 and x % 2 == (y % 2)) else (HAIR if (x + y) % 2 else HAIR_D))
    paint(T, 16, 16, 8, 12, 4, lambda k, x, y, w, h: (SK_D if (k == "north" and y in (2, 4, 6) and 1 <= x <= 6) else SK) if (x + y * 2) % 7 else SK_D)
    paint(T, 40, 16, 3, 15, 3, lambda k, x, y, w, h: (20, 24, 22) if y >= 13 else (SK if (x + y) % 4 else SK_D))
    paint(T, 0, 16, 3, 12, 3, lambda k, x, y, w, h: (40, 60, 50) if y >= 10 else (SK if (x + y) % 3 else SK_D))
    paint(T, 52, 0, 0, 10, 4, lambda k, x, y, w, h: None if y < x * 1.5 - 1 else (70, 110, 96) if y % 2 else (50, 84, 72))
    T.img.save(os.path.join(A, "textures", "entity", "bu_darya.png"))


# ------------------------------------------------------------------ 핀코야 (64x64)
def pincoya():
    T = Tex(64, 64, 501)
    SK, HAIR, HAIR_D, KELP, KELP_D, DRESS = (232, 196, 166), (244, 206, 96), (214, 170, 60), (82, 116, 52), (54, 82, 36), (210, 236, 228)
    paint(T, 0, 0, 8, 8, 8, lambda k, x, y, w, h: HAIR if k in ("top", "south") else face8(k, x, y, SK, (40, 90, 120), (210, 90, 100)))
    hair_overlay(T, 32, 0, HAIR, HAIR_D)
    paint(T, 0, 46, 9, 16, 1, lambda k, x, y, w, h: None if (y >= h - 2 and (x + y) % 2) else (HAIR if (x + y) % 3 else HAIR_D))
    paint(T, 16, 16, 7, 11, 4, lambda k, x, y, w, h: SK if y < 2 else (DRESS if (x + y) % 5 else (180, 220, 214)))
    paint(T, 20, 31, 9, 9, 5, lambda k, x, y, w, h: None if (y == h - 1 and x % 2) else (KELP if (x + y // 2) % 3 else KELP_D) if k != "top" else KELP)
    paint(T, 40, 16, 3, 11, 3, lambda k, x, y, w, h: SK if y > 1 else DRESS)
    paint(T, 0, 16, 3, 13, 3, lambda k, x, y, w, h: SK if y < 12 else (200, 170, 140))
    T.img.save(os.path.join(A, "textures", "entity", "pincoya.png"))


# ------------------------------------------------------------------ 우미보즈 (128x64)
def umibozu():
    T = Tex(128, 64, 601)
    BK, BK2, SHEEN, EYE, PUP = (18, 20, 28), (28, 32, 44), (52, 62, 88), (244, 240, 220), (12, 12, 12)

    def skin(x, y):
        return SHEEN if (x * 7 + y * 3) % 41 == 0 else (BK if (x * 3 + y) % 7 else BK2)
    paint(T, 0, 0, 16, 14, 10, lambda k, x, y, w, h: skin(x, y))

    def head(k, x, y, w, h):
        if k == "north":
            # 커다란 둥근 눈 두 개
            for ex in (2, 7):
                if ex <= x <= ex + 2 and 3 <= y <= 6:
                    return PUP if (x == ex + 1 and y in (4, 5)) else EYE
            if y == 9 and 4 <= x <= 7: return (60, 20, 24)
        return skin(x, y)
    paint(T, 0, 24, 12, 12, 12, head)
    paint(T, 52, 24, 10, 2, 10, lambda k, x, y, w, h: skin(x, y))
    paint(T, 56, 0, 6, 16, 6, lambda k, x, y, w, h: (8, 8, 12) if y >= 14 else skin(x, y))
    T.img.save(os.path.join(A, "textures", "entity", "umibozu.png"))


# ------------------------------------------------------------------ 아이템
def items():
    def pearl(base, hi, dark):
        T = Tex(16, 16, sum(base))
        for x in range(16):
            for y in range(16):
                d = math.hypot(x - 7.5, y - 8.5)
                if d <= 4.6:
                    c = mix(base, dark, d / 5.5)
                    if math.hypot(x - 6, y - 7) < 1.3: c = hi
                    T.px(x, y, c, 3)
        outline(T, (20, 20, 26))
        return T.img
    save_item("black_pearl", pearl((50, 46, 70), (190, 200, 240), (14, 12, 22)))
    save_item("mermaid_tear", pearl((236, 236, 246), (255, 255, 255), (170, 190, 220)))

    def scale_icon(a, b):
        T = Tex(16, 16, sum(a))
        for x in range(16):
            for y in range(16):
                dx, dy = (x - 7.5) / 5.5, (y - 9.0) / 6.0
                if dx * dx + dy * dy <= 1 and y > 2:
                    T.px(x, y, mix(a, b, (y - 3) / 12) if (x + y) % 4 else mix(a, (255, 255, 255), 0.4), 4)
        outline(T)
        return T.img
    save_item("siren_scale", scale_icon((70, 170, 160), (30, 90, 100)))
    save_item("mermaid_scale", scale_icon((240, 140, 150), (190, 70, 90)))

    T = Tex(16, 16, 77)                                     # 먹물 병
    for x in range(16):
        for y in range(16):
            if 5 <= x <= 10 and 2 <= y <= 4: T.px(x, y, (150, 110, 80), 3)
            dx, dy = (x - 7.5) / 5.0, (y - 10) / 5.2
            if dx * dx + dy * dy <= 1: T.px(x, y, (16, 16, 24) if (x + y) % 5 else (60, 70, 100), 3)
    outline(T)
    save_item("umibozu_ink", T.img)

    T = Tex(16, 16, 88)                                     # 바닥이 뚫린 양동이
    IRON, IRON_D = (190, 190, 196), (120, 120, 128)
    for y in range(4, 15):
        half = 5.5 - (y - 4) * 0.22
        for x in range(16):
            if abs(x - 7.5) <= half:
                edge = abs(x - 7.5) > half - 1.2 or y == 14
                if y >= 13 and 6 <= x <= 9: continue          # 뚫린 바닥
                T.px(x, y, IRON_D if edge else IRON, 3)
    for x in range(2, 14): T.px(x, 3, IRON_D, 0)
    for y in (14, 15): T.px(7, y, (60, 110, 220), 0)        # 새는 물
    outline(T)
    save_item("leaky_bucket", T.img)

    for name, base, dark, spot in (("bu_darya", (88, 112, 100), (40, 60, 50), (232, 232, 150)),
                                   ("siren", (70, 170, 160), (20, 70, 80), (220, 230, 235)),
                                   ("mermaid", (240, 140, 150), (170, 70, 40), (238, 200, 180)),
                                   ("pincoya", (244, 206, 96), (82, 116, 52), (232, 196, 166)),
                                   ("umibozu", (28, 32, 44), (12, 12, 16), (244, 240, 220))):
        save_item(f"{name}_spawn_egg", egg(name, base, dark, spot))


# ------------------------------------------------------------------ 데이터
def data():
    def loot(name, pools):
        wjson(os.path.join(D, "loot_table", "entities", f"{name}.json"), {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{name}"})

    def drop(item, lo, hi, loot_lo=0, loot_hi=1, player=False, chance=None):
        pool = {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": loot_lo, "max": loot_hi}}]}]}
        conds = []
        if player: conds.append({"condition": "minecraft:killed_by_player"})
        if chance: conds.append({"condition": "minecraft:random_chance_with_enchanted_bonus", "enchantment": "minecraft:looting",
                                 "unenchanted_chance": chance, "enchanted_chance": {"type": "minecraft:linear", "base": chance + 0.02, "per_level_above_first": 0.02}})
        if conds: pool["conditions"] = conds
        return pool
    loot("bu_darya", [drop(f"{NS}:black_pearl", 0, 1), drop("minecraft:kelp", 0, 2)])
    loot("siren", [drop(f"{NS}:siren_scale", 0, 1), drop("minecraft:prismarine_shard", 0, 1)])
    loot("mermaid", [drop(f"{NS}:mermaid_scale", 1, 2, player=True)])
    loot("umibozu", [drop(f"{NS}:umibozu_ink", 1, 2), drop("minecraft:ink_sac", 2, 5)])
    loot("pincoya", [])

    oceans = ["ocean", "deep_ocean", "lukewarm_ocean", "deep_lukewarm_ocean", "cold_ocean", "deep_cold_ocean", "warm_ocean"]
    for mob, biomes, w, lo, hi in (("bu_darya", oceans, 12, 1, 2), ("siren", ["ocean", "lukewarm_ocean", "deep_lukewarm_ocean", "warm_ocean", "deep_ocean"], 6, 1, 1)):
        wjson(os.path.join(D, "neoforge", "biome_modifier", f"add_{mob}_spawns.json"), {
            "type": "neoforge:add_spawns", "biomes": [f"minecraft:{b}" for b in biomes],
            "spawners": {"type": f"{NS}:{mob}", "weight": w, "minCount": lo, "maxCount": hi}})

    # 인어 섬
    wjson(os.path.join(D, "tags", "worldgen", "biome", "has_structure", "mermaid_isle.json"),
          {"values": [f"minecraft:{b}" for b in ("ocean", "lukewarm_ocean", "warm_ocean", "deep_lukewarm_ocean", "deep_ocean")]})
    wjson(os.path.join(D, "worldgen", "structure", "mermaid_isle.json"), {
        "type": f"{NS}:mermaid_isle", "biomes": f"#{NS}:has_structure/mermaid_isle", "step": "surface_structures",
        "spawn_overrides": {"water_creature": {"bounding_box": "piece", "spawns": [{"type": f"{NS}:mermaid", "weight": 1, "minCount": 1, "maxCount": 2}]},
                            "monster": {"bounding_box": "piece", "spawns": []}},
        "terrain_adaptation": "none"})
    wjson(os.path.join(D, "worldgen", "structure_set", "mermaid_isles.json"), {
        "placement": {"type": "minecraft:random_spread", "salt": 731905517, "separation": 14, "spacing": 36},
        "structures": [{"structure": f"{NS}:mermaid_isle", "weight": 1}]})

    wjson(os.path.join(D, "recipe", "leaky_bucket.json"), {
        "type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": ["minecraft:bucket", "minecraft:flint"], "result": {"id": f"{NS}:leaky_bucket", "count": 1}})

    # 소리 정의
    sp = os.path.join(A, "sounds.json")
    snd = json.load(open(sp, encoding="utf-8"))
    def ev(key, files, dist, sub):
        snd[key] = {"subtitle": f"subtitles.{NS}.{sub}", "sounds": [{"name": f"{NS}:{f}", "attenuation_distance": dist} for f in files]}
    ev("entity.bu_darya.ambient", ["sea/bu_darya_wail1", "sea/bu_darya_wail2"], 24, "bu_darya.ambient")
    ev("entity.siren.song", ["sea/siren_song1", "sea/siren_song2"], 48, "siren.song")
    ev("entity.siren.shriek", ["sea/siren_shriek"], 32, "siren.shriek")
    ev("entity.mermaid.ambient", ["sea/mermaid_hum1", "sea/mermaid_hum2"], 16, "mermaid.ambient")
    ev("entity.umibozu.ambient", ["sea/umibozu_rumble1", "sea/umibozu_rumble2"], 64, "umibozu.ambient")
    wjson(sp, snd)


LANG_KO = {
    "entity.animalfolklore.bu_darya": "부 다리야", "entity.animalfolklore.siren": "세이렌", "entity.animalfolklore.mermaid": "인어",
    "entity.animalfolklore.pincoya": "핀코야", "entity.animalfolklore.umibozu": "우미보즈",
    "item.animalfolklore.bu_darya_spawn_egg": "부 다리야 생성 알", "item.animalfolklore.siren_spawn_egg": "세이렌 생성 알",
    "item.animalfolklore.mermaid_spawn_egg": "인어 생성 알", "item.animalfolklore.pincoya_spawn_egg": "핀코야 생성 알",
    "item.animalfolklore.umibozu_spawn_egg": "우미보즈 생성 알",
    "item.animalfolklore.black_pearl": "검은 진주", "tooltip.animalfolklore.black_pearl.0": "부 다리야가 품고 있던 진주. 밤바다처럼 검다",
    "item.animalfolklore.siren_scale": "세이렌의 비늘", "tooltip.animalfolklore.siren_scale.0": "노래하던 세이렌의 꼬리 비늘",
    "item.animalfolklore.mermaid_scale": "인어의 비늘", "tooltip.animalfolklore.mermaid_scale.0": "인어를 해친 증거. 바다가 원한을 품는다",
    "item.animalfolklore.mermaid_tear": "인어의 눈물", "tooltip.animalfolklore.mermaid_tear.0": "물고기를 받은 인어가 건넨 진주",
    "item.animalfolklore.umibozu_ink": "우미보즈의 먹물", "tooltip.animalfolklore.umibozu_ink.0": "밤바다보다 검은 거인의 먹물",
    "item.animalfolklore.leaky_bucket": "바닥이 뚫린 양동이",
    "tooltip.animalfolklore.leaky_bucket.0": "우미보즈에게 건네면 싸우지 않고 넘어간다",
    "tooltip.animalfolklore.leaky_bucket.1": "멀쩡한 양동이를 주면 그걸로 물을 퍼부어 배를 가라앉힌다",
    "message.animalfolklore.umibozu.leaky": "우미보즈가 바닥 없는 양동이로 하염없이 물을 퍼다가… 지쳐서 가라앉는다",
    "message.animalfolklore.umibozu.bucket": "우미보즈가 그 양동이로 물을 퍼붓는다!",
    "message.animalfolklore.pincoya.bounty": "핀코야가 바다를 보고 춤췄다. 풍어가 들겠다",
    "message.animalfolklore.pincoya.dearth": "핀코야가 뭍을 보고 춤췄다. 물고기가 떠나간다",
    "subtitles.animalfolklore.bu_darya.ambient": "물속에서 울부짖는 소리", "subtitles.animalfolklore.siren.song": "세이렌이 노래한다",
    "subtitles.animalfolklore.siren.shriek": "세이렌이 비명을 지른다", "subtitles.animalfolklore.mermaid.ambient": "인어가 흥얼거린다",
    "subtitles.animalfolklore.umibozu.ambient": "바다 밑이 우르릉거린다",
}
LANG_EN = {
    "entity.animalfolklore.bu_darya": "Bu Darya", "entity.animalfolklore.siren": "Siren", "entity.animalfolklore.mermaid": "Mermaid",
    "entity.animalfolklore.pincoya": "Pincoya", "entity.animalfolklore.umibozu": "Umibozu",
    "item.animalfolklore.bu_darya_spawn_egg": "Bu Darya Spawn Egg", "item.animalfolklore.siren_spawn_egg": "Siren Spawn Egg",
    "item.animalfolklore.mermaid_spawn_egg": "Mermaid Spawn Egg", "item.animalfolklore.pincoya_spawn_egg": "Pincoya Spawn Egg",
    "item.animalfolklore.umibozu_spawn_egg": "Umibozu Spawn Egg",
    "item.animalfolklore.black_pearl": "Black Pearl", "tooltip.animalfolklore.black_pearl.0": "A pearl the Bu Darya hoarded, black as the night sea",
    "item.animalfolklore.siren_scale": "Siren Scale", "tooltip.animalfolklore.siren_scale.0": "A tail scale of a singing siren",
    "item.animalfolklore.mermaid_scale": "Mermaid Scale", "tooltip.animalfolklore.mermaid_scale.0": "Proof you harmed a mermaid. The sea holds a grudge",
    "item.animalfolklore.mermaid_tear": "Mermaid's Tear", "tooltip.animalfolklore.mermaid_tear.0": "A pearl from a mermaid you fed",
    "item.animalfolklore.umibozu_ink": "Umibozu Ink", "tooltip.animalfolklore.umibozu_ink.0": "Ink of the giant, darker than the night sea",
    "item.animalfolklore.leaky_bucket": "Bottomless Bucket",
    "tooltip.animalfolklore.leaky_bucket.0": "Hand it to an Umibozu to escape without a fight",
    "tooltip.animalfolklore.leaky_bucket.1": "Give it a sound bucket and it will bail water into your boat",
    "message.animalfolklore.umibozu.leaky": "The Umibozu bails endlessly with the bottomless bucket... and sinks away, exhausted",
    "message.animalfolklore.umibozu.bucket": "The Umibozu pours water on you with that bucket!",
    "message.animalfolklore.pincoya.bounty": "Pincoya danced facing the sea. The catch will be plentiful",
    "message.animalfolklore.pincoya.dearth": "Pincoya danced facing the land. The fish are leaving",
    "subtitles.animalfolklore.bu_darya.ambient": "Wailing under the water", "subtitles.animalfolklore.siren.song": "Siren sings",
    "subtitles.animalfolklore.siren.shriek": "Siren shrieks", "subtitles.animalfolklore.mermaid.ambient": "Mermaid hums",
    "subtitles.animalfolklore.umibozu.ambient": "The sea rumbles",
}


def lang():
    for code, d in (("ko_kr", LANG_KO), ("en_us", LANG_EN)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update(d)
        wjson(p, cur)


if __name__ == "__main__":
    merfolk("siren", (206, 222, 226), (22, 74, 84), (12, 46, 56), (62, 156, 146), (30, 96, 92), (190, 226, 214), (40, 110, 90),
            (40, 120, 140), (190, 60, 80))
    # 본모습: 회록색 피부, 텅 빈 검은 눈, 찢어진 입과 이빨
    merfolk("siren_revealed", (104, 132, 122), (14, 40, 44), (6, 24, 28), (40, 104, 96), (18, 60, 58), (120, 150, 136), (30, 70, 56),
            (6, 6, 6), None, face_extra=lambda x, y: ((10, 10, 10) if y in (2, 3, 4) and x in (1, 2, 5, 6) else
                                                      (240, 236, 220) if y == 6 and 1 <= x <= 6 and x % 2 else
                                                      (90, 10, 20) if y in (5, 6, 7) and 1 <= x <= 6 else None))
    merfolk("mermaid", (240, 204, 182), (172, 72, 40), (130, 50, 26), (232, 112, 124), (180, 70, 90), (250, 196, 190), (255, 226, 206),
            (60, 110, 160), (210, 90, 100))
    bu_darya(); pincoya(); umibozu(); items(); data(); lang()
    print("ok")
