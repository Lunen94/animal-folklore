# 와이번 (상급 엘리트): 텍스처 + 아이템 + 루트테이블 + 번역 + sounds.json
# 실행: python3 tools/wyvern_gen.py  (저장소 루트에서). 소리는 tools/wyvern_sounds.py
# 상급 엘리트는 EliteEncounters로 나오므로 biome_modifier는 없다.
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, mix, wjson, save_item, outline, egg
from sea_mobs_gen import paint

SC, SCD, SCL = (66, 98, 56), (36, 60, 40), (92, 128, 74)                    # 독 기운이 도는 이끼빛 비늘
BELLY, BELLY_D = (200, 200, 130), (150, 152, 92)
BONE, BONE_D = (222, 210, 172), (168, 156, 120)
MEM, MEM_D, VEIN = (106, 68, 108), (74, 46, 80), (70, 160, 72)               # 보랏빛 날개막, 초록 핏줄
FANG, VENOM, EYE = (236, 238, 190), (122, 230, 62), (214, 240, 60)


def save(T, name):
    T.img.save(os.path.join(A, "textures", "entity", f"{name}.png"))


def scl(x, y):
    """겹쳐진 비늘: 3줄마다 반 칸씩 어긋난 어두운 이음매."""
    off = ((y // 3) % 2) * 2
    if (x + off) % 4 == 0 or y % 3 == 2: return SCD
    return SCL if (x * 7 + y * 3) % 11 == 0 else SC


def wyvern():
    T = Tex(128, 128, 9301)

    # 몸통 12x10x22: 등줄기는 어둡고 뼈판, 배는 띠 무늬
    def body(k, x, y, w, h):
        if k == "bottom": return BELLY if y % 3 else BELLY_D
        if k == "top": return BONE_D if abs(x - (w - 1) / 2) < 1.2 and y % 2 == 0 else scl(x, y)
        if k in ("west", "east") and y >= h - 3: return BELLY_D if (x + y) % 2 else BELLY
        return scl(x, y)
    paint(T, 0, 0, 12, 10, 22, body)
    paint(T, 68, 0, 7, 7, 8, lambda k, x, y, w, h: (BELLY if y % 3 else BELLY_D) if (k == "bottom" or (k == "north" and y > 4)) else scl(x, y))     # 목

    def head(k, x, y, w, h):
        if k == "north":
            if y == 0 and x in (0, 1, 2, 5, 6, 7): return SCD                              # 눈두덩 (주둥이 위로 보이는 줄)
            if y == 1 and x in (0, 1, 6, 7): return EYE                                    # 앞에서 보이는 눈
            if y == 1 and x in (2, 5): return (20, 24, 10)
        if k in ("west", "east"):                                                          # 옆얼굴의 큰 눈 (서쪽은 x 큰 쪽이 앞, 동쪽은 작은 쪽)
            fx = (w - 1 - x) if k == "west" else x
            if y == 0 and 1 <= fx <= 4: return SCD                                         # 눈두덩
            if y in (1, 2) and 1 <= fx <= 4: return (20, 24, 10) if fx == 2 else EYE       # 노란 눈 + 세로 동공
            if y == 3 and 2 <= fx <= 3: return SCD
        if k == "bottom": return BELLY_D
        return scl(x, y)
    paint(T, 0, 32, 8, 7, 9, head)
    paint(T, 34, 32, 6, 4, 6, lambda k, x, y, w, h: (20, 20, 14) if (k == "north" and y == 1 and x in (1, 4)) else (BELLY_D if k == "bottom" else scl(x, y)))   # 주둥이 + 콧구멍
    paint(T, 58, 32, 5, 2, 6, lambda k, x, y, w, h: BELLY_D if (x + y) % 3 else BELLY)                                                                    # 아래턱
    paint(T, 80, 32, 1, 2, 1, lambda k, x, y, w, h: VENOM if y == 1 else FANG)                                                                            # 독니
    paint(T, 84, 32, 2, 2, 7, lambda k, x, y, w, h: BONE if (x + y) % 4 else BONE_D)                                                                      # 뿔
    paint(T, 0, 48, 6, 8, 6, lambda k, x, y, w, h: scl(x, y))                                                                                              # 허벅지
    paint(T, 24, 48, 4, 8, 4, lambda k, x, y, w, h: scl(x + 1, y))                                                                                         # 정강이
    paint(T, 40, 48, 5, 2, 7, lambda k, x, y, w, h: (BONE if (k == "north" and x % 2 == 0) else (BONE_D if k == "bottom" else scl(x, y))))                 # 발 + 발톱
    paint(T, 64, 48, 12, 3, 3, lambda k, x, y, w, h: scl(x, y))                                                                                            # 날개 위팔
    paint(T, 94, 48, 14, 2, 2, lambda k, x, y, w, h: SCL if x in (0, 13) else scl(x, y))                                                                   # 날개 아래팔·손가락: 위팔과 같은 비늘 가죽

    def membrane(k, x, y, w, h, scallop):
        if k in ("top", "bottom"):
            cut = int(scallop * abs(math.sin(x * 0.55)) + 1)
            if y >= h - cut and h > 4: return None                                         # 박쥐 날개처럼 파인 뒷가장자리
            if x % 5 == 1: return VEIN                           # 초록 핏줄
            return MEM if (x * 3 + y) % 7 else MEM_D
        return MEM_D
    paint(T, 0, 64, 16, 1, 16, lambda k, x, y, w, h: membrane(k, x, y, w, h, 3.5))
    paint(T, 64, 64, 12, 1, 12, lambda k, x, y, w, h: membrane(k, x, y, w, h, 2.5))

    for (u, w, hh) in ((0, 6, 6), (28, 5, 5), (54, 4, 4), (78, 3, 3)):                     # 꼬리 토막
        paint(T, u, 82, w, hh, 8, lambda k, x, y, ww, h: (BELLY_D if k == "bottom" else scl(x, y)))
    paint(T, 0, 96, 6, 1, 8, lambda k, x, y, w, h: VENOM if (x + y) % 3 else (60, 150, 40))                                # 독침 날
    paint(T, 0, 106, 1, 6, 8, lambda k, x, y, w, h: VENOM if (x + y) % 3 else (60, 150, 40))
    def fold(k, x, y, w, h):                                                               # 접은 날개막 1x9x16: 아래 가장자리가 물결로 파인다
        if k in ("west", "east"):
            cut = int(2.2 * abs(math.sin(x * 0.6)))
            if y >= h - cut: return None
            if y == 0: return MEM_D
            if (x + (y // 3)) % 6 == 0: return VEIN                                         # 접힌 주름마다 핏줄
            return MEM if (x * 3 + y) % 7 else MEM_D
        return MEM_D
    paint(T, 40, 100, 1, 9, 16, fold)
    paint(T, 76, 100, 2, 2, 16, lambda k, x, y, w, h: SCL if (x + y) % 4 == 0 else scl(x, y))                              # 접은 날개 손가락
    paint(T, 28, 96, 1, 3, 1, lambda k, x, y, w, h: BONE if y < 2 else BONE_D)                                              # 등 가시
    save(T, "wyvern")


def items():
    T = Tex(16, 16, 9302)
    for x in range(16):
        for y in range(16):
            r = math.hypot((x - 7.5) * 0.95, (y - 8.5) * 1.1)
            if r > 6.2: continue
            c = scl(x, y)
            if r > 5.0: c = SCD                                                            # 가장자리 이음매
            if y <= 4 and 5 <= x <= 9 and (x + y) % 2 == 0: c = mix(c, VENOM, 0.6)         # 스며든 독
            T.px(x, y, c, 4)
    for (x, y) in ((6, 5), (7, 5)):
        T.px(x, y, SCL, 0)
    T.px(8, 13, VENOM, 0); T.px(8, 14, VENOM, 0)                                           # 독 한 방울
    outline(T, (20, 34, 22))
    save_item("wyvern_scale", T.img)
    save_item("wyvern_spawn_egg", egg("wyvern", SC, MEM, VENOM))


def data():
    def drop(item, lo, hi, loot_lo=0, loot_hi=1):
        return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": loot_lo, "max": loot_hi}}]}]}
    wjson(os.path.join(D, "loot_table", "entities", "wyvern.json"), {"type": "minecraft:entity", "pools": [
        drop(f"{NS}:wyvern_scale", 1, 3), drop("minecraft:leather", 2, 5), drop("minecraft:spider_eye", 1, 3)], "random_sequence": f"{NS}:entities/wyvern"})

    sp = os.path.join(A, "sounds.json")
    snd = json.load(open(sp, encoding="utf-8"))
    snd["entity.wyvern.roar"] = {"subtitle": f"subtitles.{NS}.wyvern.roar", "sounds": [{"name": f"{NS}:beast/wyvern_roar{i}", "attenuation_distance": 96} for i in (1, 2)]}
    snd["entity.wyvern.hiss"] = {"subtitle": f"subtitles.{NS}.wyvern.hiss", "sounds": [{"name": f"{NS}:beast/wyvern_hiss", "attenuation_distance": 32}]}
    wjson(sp, snd)


LANG_KO = {
    "entity.animalfolklore.wyvern": "와이번", "item.animalfolklore.wyvern_spawn_egg": "와이번 생성 알",
    "item.animalfolklore.wyvern_scale": "와이번의 독비늘", "tooltip.animalfolklore.wyvern_scale.0": "독이 밴 단단한 비늘. 칼날이 좀처럼 들어가지 않는다",
    "message.animalfolklore.wyvern.spit": "와이번이 독액을 뱉었다! 발밑이 퍼렇게 물든다",
    "message.animalfolklore.wyvern.dive": "와이번이 하늘에서 내리꽂는다!",
    "subtitles.animalfolklore.wyvern.roar": "와이번이 울부짖음", "subtitles.animalfolklore.wyvern.hiss": "와이번이 독을 뿜음",
}
LANG_EN = {
    "entity.animalfolklore.wyvern": "Wyvern", "item.animalfolklore.wyvern_spawn_egg": "Wyvern Spawn Egg",
    "item.animalfolklore.wyvern_scale": "Wyvern's Venom Scale", "tooltip.animalfolklore.wyvern_scale.0": "A hard scale soaked in venom. Blades barely bite into it",
    "message.animalfolklore.wyvern.spit": "The wyvern spits venom! The ground turns green",
    "message.animalfolklore.wyvern.dive": "The wyvern dives from the sky!",
    "subtitles.animalfolklore.wyvern.roar": "Wyvern roars", "subtitles.animalfolklore.wyvern.hiss": "Wyvern hisses venom",
}


def lang():
    for code, d in (("ko_kr", LANG_KO), ("en_us", LANG_EN)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update(d)
        wjson(p, cur)


if __name__ == "__main__":
    wyvern(); items(); data(); lang()
