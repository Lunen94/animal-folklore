# 우호 신수 (시무르그 · 아세나 · 시무르그의 토템): 텍스처 + 아이템 + 효과 아이콘 + 루트 + 출현 + 번역 + sounds.json
# 실행: python3 tools/friend_gen.py  (저장소 루트에서). 소리는 tools/friend_sounds.py
import json, math, os, sys
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, mix, wjson, save_item, outline, egg
from sea_mobs_gen import paint


def save(T, name):
    T.img.save(os.path.join(A, "textures", "entity", f"{name}.png"))


TEAL, TEAL_D, GOLD, GOLD_D, CREAM = (40, 150, 150), (24, 96, 104), (236, 196, 80), (180, 130, 40), (240, 226, 190)
EYE_BLUE = (60, 120, 220)


def simurgh():
    T = Tex(128, 64, 9501)

    def feather(x, y, k):
        # 비늘처럼 겹친 깃: 청록 바탕에 금빛 깃 끝
        return GOLD if (y % 3 == 2 and (x + y // 3) % 2 == 0) else (TEAL_D if (x + y) % 5 == 0 else TEAL)

    paint(T, 0, 0, 8, 8, 14, lambda k, x, y, w, h: CREAM if k == "bottom" else feather(x, y, k))
    paint(T, 44, 0, 4, 6, 4, lambda k, x, y, w, h: GOLD if (x + y) % 3 == 0 else TEAL)

    def head(k, x, y, w, h):
        if k in ("west", "east") and y == 2 and x in (1, 2): return (250, 230, 120) if x == (1 if k == "west" else 2) else (20, 20, 30)
        if k == "north" and y == 2 and x in (0, 4): return (20, 20, 30)
        return GOLD if y < 2 else (TEAL if (x + y) % 4 else TEAL_D)
    paint(T, 60, 0, 5, 5, 6, head)
    paint(T, 86, 0, 2, 3, 3, lambda k, x, y, w, h: (60, 50, 40) if y == h - 1 else (230, 180, 60) if y == 0 else (200, 150, 50))
    paint(T, 96, 0, 1, 3, 5, lambda k, x, y, w, h: (220, 60, 60) if y == 0 else GOLD)

    def wing(k, x, y, w, h):
        if k in ("top", "bottom"):
            if y >= h - 2: return GOLD if x % 2 == 0 else (200, 80, 60)       # 붉은·금빛 깃 끝
            return TEAL if (x // 2 + y) % 3 else TEAL_D
        return TEAL_D
    paint(T, 0, 22, 16, 1, 10, wing)
    paint(T, 0, 33, 14, 1, 8, wing)

    def tail(k, x, y, w, h):
        if k in ("top", "bottom"):
            # 공작 꽁지깃의 눈 무늬 (끝 쪽)
            yy = y
            if yy >= h - 5:
                d = math.hypot(x - (w - 1) / 2, yy - (h - 3))
                return (20, 30, 80) if d < 0.8 else EYE_BLUE if d < 1.4 else GOLD if d < 2.2 else TEAL
            return (TEAL if x % 2 else (60, 170, 140)) if yy % 4 else GOLD_D
        return TEAL_D
    paint(T, 52, 22, 4, 1, 20, tail)
    paint(T, 100, 22, 2, 7, 2, lambda k, x, y, w, h: (200, 150, 60) if y < 6 else (90, 70, 40))
    save(T, "simurgh")


def asena():
    T = Tex(128, 64, 9502)
    FUR, FUR_D, FUR_L, BLUE = (128, 136, 150), (86, 92, 108), (196, 204, 214), (110, 150, 200)

    def fur(x, y, k):
        if k == "bottom": return FUR_L
        if (x * 5 + y * 3) % 17 == 0: return BLUE                             # 푸른 빛이 도는 털
        return FUR_D if (x + y * 3) % 9 == 0 else FUR
    paint(T, 0, 0, 8, 8, 14, lambda k, x, y, w, h: FUR_D if (k == "top" and x in (3, 4)) else fur(x, y, k))
    paint(T, 44, 0, 10, 10, 6, lambda k, x, y, w, h: FUR_L if (x + y) % 3 else FUR)

    def head(k, x, y, w, h):
        if k == "north":
            if y == 2 and x in (1, 5): return (120, 200, 255)                  # 푸르게 빛나는 눈
            if y == 2 and x in (2, 4): return (30, 34, 44)
            if y >= 4: return FUR_L
        return fur(x, y, k)
    paint(T, 76, 0, 7, 6, 6, head)
    paint(T, 102, 0, 3, 3, 4, lambda k, x, y, w, h: (30, 30, 36) if (k == "north" and y == 0) else (FUR_L if y >= 2 else FUR))
    paint(T, 116, 0, 2, 3, 1, lambda k, x, y, w, h: (200, 150, 150) if (k == "north" and x == 0 and y >= 1) else FUR_D)
    paint(T, 0, 22, 3, 9, 3, lambda k, x, y, w, h: (60, 60, 70) if y >= 8 else fur(x, y, k))
    paint(T, 12, 22, 2, 2, 12, lambda k, x, y, w, h: FUR_L if y >= 9 else fur(x, y, k))
    save(T, "asena")


def totem():
    T = Tex(64, 32, 9503)
    WOOD, WOOD_D = (140, 96, 56), (100, 66, 36)
    paint(T, 0, 0, 2, 18, 2, lambda k, x, y, w, h: GOLD if y in (3, 9, 15) else (WOOD if (x + y) % 3 else WOOD_D))
    paint(T, 8, 0, 6, 2, 6, lambda k, x, y, w, h: (150, 150, 160) if (x + y) % 4 else (110, 110, 120))
    paint(T, 8, 8, 5, 1, 5, lambda k, x, y, w, h: GOLD if (x + y) % 2 else GOLD_D)

    def feather(k, x, y, w, h):
        if k in ("north", "south"):
            if y < 2 and x in (0, 3): return None
            if x in (1, 2) and y > 1: return GOLD if y % 3 == 0 else (220, 210, 170)   # 깃대
            return (200, 80, 60) if y < 3 else (TEAL if (x + y) % 3 else (60, 170, 140))
        return TEAL_D
    paint(T, 32, 0, 4, 12, 1, feather)
    paint(T, 44, 0, 2, 2, 2, lambda k, x, y, w, h: (120, 200, 255) if (x + y) % 2 else EYE_BLUE)
    save(T, "simurgh_totem")


def items():
    T = Tex(16, 16, 9601)
    for x in range(16):
        for y in range(16):
            u = (x + (15 - y)) / 2.0          # 깃대 방향 (왼쪽 아래 → 오른쪽 위)
            v = (x - (15 - y)) / 2.0          # 깃대에서 떨어진 거리
            if not (1.5 <= u <= 14.5): continue
            wdt = 2.6 * math.sin(math.pi * (u - 1.5) / 13.0) + (0.6 if u > 4 else 0)
            if abs(v) <= 0.5 and u < 4.5: c = (220, 210, 170)                    # 깃대 아래쪽
            elif abs(v) > wdt: continue
            elif u > 10.5 and math.hypot(u - 11, v) < 1.2: c = (20, 30, 80)
            elif u > 10 and math.hypot(u - 11, v) < 2.2: c = EYE_BLUE if math.hypot(u - 11, v) < 1.8 else GOLD
            elif abs(v) <= 0.5: c = (220, 210, 170)
            else: c = TEAL if int(u + v) % 3 else (60, 170, 140)
            T.px(x, y, c, 4)
    outline(T, (20, 50, 60))
    save_item("simurgh_feather", T.img)
    save_item("simurgh_spawn_egg", egg("simurgh", TEAL, GOLD, (200, 80, 60)))
    save_item("asena_spawn_egg", egg("asena", (128, 136, 150), (196, 204, 214), (110, 150, 200)))

    # 효과 아이콘 (18x18): 푸르게 빛나는 눈의 늑대 얼굴 (정면)
    im = Image.new("RGBA", (18, 18), (0, 0, 0, 0))
    F, L, DK, EYE, NOSE = (120, 140, 180, 255), (200, 214, 236, 255), (60, 70, 100, 255), (140, 220, 255, 255), (20, 24, 36, 255)
    for x in range(18):
        for y in range(18):
            cx = x - 8.5
            ear = 1 <= y <= 6 and (abs(cx) - 4.5) ** 2 < (y - 0.5) * 0.9 and abs(cx) > 2
            head = (cx / 6.8) ** 2 + ((y - 8.5) / 5.2) ** 2 <= 1
            snout = 10 <= y <= 15 and abs(cx) <= 3.2 - (y - 10) * 0.35
            if ear or head or snout:
                c = F
                if ear and abs(cx) < 5.5 and y >= 3: c = DK
                if snout or (head and y >= 10 and abs(cx) < 5): c = L
                im.putpixel((x, y), c)
    for (x, y) in ((5, 8), (6, 8), (11, 8), (12, 8)): im.putpixel((x, y), EYE)
    for (x, y) in ((8, 14), (9, 14), (8, 13), (9, 13)): im.putpixel((x, y), NOSE)
    im.save(os.path.join(A, "textures", "mob_effect", "asena_blessing.png"))


def data():
    def drop(item, lo, hi):
        return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]}]}

    def loot(name, pools):
        wjson(os.path.join(D, "loot_table", "entities", f"{name}.json"), {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{name}"})
    loot("simurgh", [drop("minecraft:feather", 2, 4)])
    loot("asena", [drop("minecraft:bone", 1, 2)])
    loot("simurgh_totem", [])

    def spawns(name, biomes, weight):
        wjson(os.path.join(D, "neoforge", "biome_modifier", f"add_{name}_spawns.json"), {
            "type": "neoforge:add_spawns", "biomes": [f"minecraft:{b}" for b in biomes],
            "spawners": {"type": f"{NS}:{name}", "weight": weight, "minCount": 1, "maxCount": 1}})
    spawns("simurgh", ["jagged_peaks", "stony_peaks", "meadow", "cherry_grove"], 1)
    spawns("asena", ["snowy_taiga", "grove", "taiga", "old_growth_spruce_taiga", "windswept_hills"], 2)

    sp = os.path.join(A, "sounds.json")
    snd = json.load(open(sp, encoding="utf-8"))
    def ev(key, files, dist, sub):
        snd[key] = {"subtitle": f"subtitles.{NS}.{sub}", "sounds": [{"name": f"{NS}:{f}", "attenuation_distance": dist} for f in files]}
    ev("entity.simurgh.call", ["friend/simurgh_call1", "friend/simurgh_call2"], 64, "simurgh.call")
    ev("entity.asena.howl", ["friend/asena_howl1", "friend/asena_howl2"], 64, "asena.howl")
    ev("entity.asena.bark", ["friend/asena_bark1", "friend/asena_bark2"], 24, "asena.bark")
    ev("entity.simurgh_totem.chime", ["friend/totem_chime"], 24, "simurgh_totem.chime")
    wjson(sp, snd)


LANG_KO = {
    "entity.animalfolklore.simurgh": "시무르그", "entity.animalfolklore.asena": "아세나", "entity.animalfolklore.simurgh_totem": "시무르그의 토템",
    "item.animalfolklore.simurgh_spawn_egg": "시무르그 생성 알", "item.animalfolklore.asena_spawn_egg": "아세나 생성 알",
    "item.animalfolklore.simurgh_feather": "시무르그의 깃털",
    "tooltip.animalfolklore.simurgh_feather.0": "땅에 쓰면 30초 동안 치유의 토템이 선다",
    "tooltip.animalfolklore.simurgh_feather.1": "둘레 6블록의 생물을 1초마다 체력 2씩 직접 치유 (재생과 다름)",
    "effect.animalfolklore.asena_blessing": "아세나의 축복",
    "message.animalfolklore.simurgh.feather": "시무르그가 깃털 하나를 내려 준다",
    "message.animalfolklore.simurgh.rest": "시무르그가 아직 깃을 고르고 있다 (약 %s분)",
    "message.animalfolklore.simurgh.wary": "시무르그가 경계하며 고개를 돌린다",
    "message.animalfolklore.asena.blessing": "아세나가 길게 울부짖으며 축복을 내린다",
    "message.animalfolklore.asena.rest": "아세나가 아직 쉬고 있다 (약 %s분)",
    "message.animalfolklore.asena.wary": "아세나가 이를 드러내며 물러선다",
    "subtitles.animalfolklore.simurgh.call": "시무르그가 노래함",
    "subtitles.animalfolklore.asena.howl": "아세나가 울부짖음",
    "subtitles.animalfolklore.asena.bark": "늑대가 컹컹 짖음",
    "subtitles.animalfolklore.simurgh_totem.chime": "토템이 맑게 울림",
}
LANG_EN = {
    "entity.animalfolklore.simurgh": "Simurgh", "entity.animalfolklore.asena": "Asena", "entity.animalfolklore.simurgh_totem": "Simurgh Totem",
    "item.animalfolklore.simurgh_spawn_egg": "Simurgh Spawn Egg", "item.animalfolklore.asena_spawn_egg": "Asena Spawn Egg",
    "item.animalfolklore.simurgh_feather": "Simurgh Feather",
    "tooltip.animalfolklore.simurgh_feather.0": "Use on the ground to raise a healing totem for 30 seconds",
    "tooltip.animalfolklore.simurgh_feather.1": "Directly heals creatures within 6 blocks by 2 each second (not Regeneration)",
    "effect.animalfolklore.asena_blessing": "Asena's Blessing",
    "message.animalfolklore.simurgh.feather": "The Simurgh lets fall one of its feathers",
    "message.animalfolklore.simurgh.rest": "The Simurgh is still preening (about %s min)",
    "message.animalfolklore.simurgh.wary": "The Simurgh turns away warily",
    "message.animalfolklore.asena.blessing": "Asena howls long and grants her blessing",
    "message.animalfolklore.asena.rest": "Asena is still resting (about %s min)",
    "message.animalfolklore.asena.wary": "Asena bares her teeth and backs away",
    "subtitles.animalfolklore.simurgh.call": "Simurgh sings",
    "subtitles.animalfolklore.asena.howl": "Asena howls",
    "subtitles.animalfolklore.asena.bark": "Wolf barks",
    "subtitles.animalfolklore.simurgh_totem.chime": "Totem chimes",
}


def lang():
    for code, d in (("ko_kr", LANG_KO), ("en_us", LANG_EN)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update(d)
        wjson(p, cur)


if __name__ == "__main__":
    simurgh(); asena(); totem(); items(); data(); lang()
