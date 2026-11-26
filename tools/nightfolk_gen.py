# 밤길의 요괴들 (그슨새·누리카베·달걀귀신·포포바와·웬디고·구미호): 텍스처 + 아이템 + 루트테이블 + 스폰 + 번역 + sounds.json
# 실행: python3 tools/nightfolk_gen.py  (저장소 루트에서). 소리는 tools/nightfolk_sounds.py
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, mix, wjson, save_item, outline, egg
from sea_mobs_gen import paint


def save(T, name):
    T.img.save(os.path.join(A, "textures", "entity", f"{name}.png"))


# ------------------------------------------------------------------ 그슨새
STRAW, STRAW_D, STRAW_W = (190, 162, 92), (146, 120, 62), (112, 98, 66)


def gusnsae():
    T = Tex(64, 64, 7101)

    def straw(k, x, y, w, h, wet=0.0):
        if k == "bottom": return None if (x + y) % 3 else STRAW_W
        if k != "top" and y == h - 1 and (x * 5) % 3 == 0: return None                 # 삐죽삐죽한 짚 끝
        c = STRAW if (x * 3 + (y // 2)) % 4 else STRAW_D
        if (x * 7 + y) % 9 == 0: c = STRAW_W
        return mix(c, STRAW_W, wet + 0.15 * (y / max(1, h)))                           # 아래로 갈수록 젖음
    paint(T, 0, 32, 12, 5, 12, lambda k, x, y, w, h: straw(k, x, y, w, h, 0.35))
    paint(T, 0, 49, 10, 5, 10, lambda k, x, y, w, h: straw(k, x, y, w, h, 0.25))

    def tier3(k, x, y, w, h):
        if k == "north" and 1 <= x <= 6 and 1 <= y <= 4:                                 # 시커먼 얼굴 구멍
            if y == 2 and x in (2, 5): return (232, 232, 220)                           # 하얀 눈
            return (18, 16, 14)
        return straw(k, x, y, w, h, 0.15)
    paint(T, 0, 19, 8, 5, 8, tier3)
    paint(T, 16, 0, 5, 5, 5, lambda k, x, y, w, h: straw(k, x, y, w, h, 0.05))
    paint(T, 36, 0, 2, 3, 2, lambda k, x, y, w, h: STRAW_D if y else (96, 76, 40))
    paint(T, 8, 0, 1, 1, 2, lambda k, x, y, w, h: (150, 138, 104))
    paint(T, 0, 0, 1, 4, 1, lambda k, x, y, w, h: (70, 60, 50) if y < 3 else (40, 34, 30))
    save(T, "gusnsae")


# ------------------------------------------------------------------ 누리카베
PLASTER, PLASTER_D, CRACK, MOSS = (200, 190, 166), (168, 156, 132), (90, 80, 66), (96, 118, 62)


def nurikabe():
    T = Tex(128, 64, 7102)

    def wall(k, x, y, w, h):
        if k == "top": return MOSS if (x + y) % 3 else mix(MOSS, PLASTER, 0.5)
        if k == "bottom": return (90, 72, 54)
        if y >= h - 3: return (110, 90, 66) if (x + y) % 3 else (90, 72, 54)            # 흙탕 튄 밑동
        if y <= 1 and (x * 3) % 5 != 0: return MOSS                                    # 머리에 낀 이끼
        if k == "north":
            if y in (26, 27) and 9 <= x <= 22 and not (y == 26 and x in (9, 22)): return (40, 34, 28)   # 입처럼 벌어진 금
            # 금: 몇 갈래 대각선
            for (x0, y0, dx) in ((3, 4, 1), (27, 14, -1), (16, 33, 1)):
                if 0 <= y - y0 < 8 and x == x0 + (y - y0) * dx // 2: return CRACK
            if y > 30 and (x * 5 + y) % 11 == 0: return MOSS
        c = PLASTER if (x * 7 + y * 3) % 13 else PLASTER_D
        if (x // 4 + y // 5) % 7 == 0: c = mix(c, PLASTER_D, 0.5)                         # 얼룩
        return c
    paint(T, 0, 0, 32, 40, 6, wall)
    paint(T, 80, 0, 5, 2, 1, lambda k, x, y, w, h: ((20, 18, 16) if x == 2 else (236, 232, 214)) if k == "north" else (60, 54, 46))
    paint(T, 80, 4, 5, 2, 1, lambda k, x, y, w, h: (CRACK if (k == "north" and y == 1) else PLASTER_D))
    save(T, "nurikabe")


# ------------------------------------------------------------------ 달걀귀신
SOBOK, SOBOK_D, HAIR, EGG = (234, 232, 224), (200, 198, 188), (20, 20, 24), (240, 238, 230)


def egg_ghost():
    T = Tex(64, 64, 7103)

    def head(k, x, y, w, h):
        if k == "north":                                                               # 눈·코·입 없는 매끈한 얼굴
            r = math.hypot(x - 3.5, y - 4)
            return EGG if r < 3.2 else mix(EGG, (210, 206, 196), 0.6)
        return HAIR
    paint(T, 0, 0, 8, 8, 8, head)

    def hair(k, x, y, w, h):
        if k == "north": return HAIR if y == 0 else None                                # 이마 위 가르마만
        if k == "bottom": return None
        return HAIR if (x + y) % 5 else (34, 34, 40)
    paint(T, 32, 0, 8, 8, 8, hair)
    paint(T, 0, 16, 8, 14, 1, lambda k, x, y, w, h: None if (y >= h - 2 and x % 2) else (HAIR if (x + y) % 4 else (34, 34, 40)))

    def cloth(k, x, y, w, h, dirt=False):
        if dirt and y >= h - 2: return (176, 170, 156)
        return SOBOK if (x * 3 + y) % 7 else SOBOK_D
    paint(T, 18, 16, 8, 12, 4, lambda k, x, y, w, h: (SOBOK_D if (k == "north" and x == 3 and y < 6) else cloth(k, x, y, w, h)))   # 저고리 섶
    paint(T, 0, 32, 10, 10, 6, lambda k, x, y, w, h: None if k == "bottom" else cloth(k, x, y, w, h, True))
    paint(T, 42, 16, 3, 12, 3, lambda k, x, y, w, h: ((218, 210, 200) if (y >= 10 or k == "bottom") else cloth(k, x, y, w, h)))
    save(T, "egg_ghost")


# ------------------------------------------------------------------ 포포바와
FUR, FUR_D, MEMB, MEMB_D = (66, 50, 54), (42, 32, 36), (78, 54, 66), (52, 36, 46)


def popobawa():
    T = Tex(64, 64, 7104)
    paint(T, 0, 0, 5, 6, 4, lambda k, x, y, w, h: FUR if (x + y) % 3 else FUR_D)

    def head(k, x, y, w, h):
        if k == "north":
            if 1 <= x <= 4 and 0 <= y <= 2:                                            # 이마 한가운데 커다란 외눈
                if x in (2, 3) and y == 1: return (16, 10, 8)
                if y == 1 or x in (2, 3): return (236, 206, 46)
                return (170, 40, 30)
            if y == 4: return (236, 230, 210) if x in (1, 4) else (90, 20, 26)         # 송곳니
        return FUR if (x + y) % 3 else FUR_D
    paint(T, 18, 0, 6, 5, 5, head)
    paint(T, 40, 0, 1, 2, 1, lambda k, x, y, w, h: FUR_D)
    paint(T, 44, 0, 1, 3, 1, lambda k, x, y, w, h: (30, 24, 22) if y < 2 else (200, 190, 170))   # 갈고리 발톱

    def memb(k, x, y, w, h):
        if k in ("top", "bottom"):
            if x % 3 == 0: return (40, 28, 34)                                         # 날개 뼈
            return MEMB if (x + y) % 4 else MEMB_D
        return (40, 28, 34)
    paint(T, 0, 16, 7, 1, 7, memb)
    paint(T, 0, 24, 7, 1, 6, lambda k, x, y, w, h: None if (k in ("top", "bottom") and y == h - 1 and x % 2) else memb(k, x, y, w, h))
    save(T, "popobawa")


# ------------------------------------------------------------------ 웬디고
SKIN, SKIN_D, BONE, BONE_D, ANTLER = (148, 138, 126), (104, 96, 88), (226, 220, 200), (180, 172, 150), (118, 98, 78)


def wendigo():
    T = Tex(64, 64, 7105)

    def torso(k, x, y, w, h):
        if k == "north" and 1 <= y <= 8 and y % 2 == 0 and 1 <= x <= 6 and x not in (3, 4): return BONE_D   # 드러난 갈비뼈
        if k == "south" and x in (3, 4) and y % 2 == 0: return BONE_D                    # 등뼈
        if (x * 5 + y * 7) % 23 == 0: return (70, 60, 56)                               # 듬성듬성 남은 털
        return SKIN if (x + y * 2) % 5 else SKIN_D
    paint(T, 0, 0, 8, 12, 4, torso)

    def skull(k, x, y, w, h):
        if k == "north":
            if y in (2, 3) and x in (0, 1, 4, 5):                                       # 퀭한 눈구멍, 차가운 눈빛
                return (176, 226, 255) if (y == 3 and x in (1, 4)) else (20, 20, 26)
        if (x + y) % 6 == 0: return BONE_D
        return BONE
    paint(T, 24, 0, 6, 6, 6, skull)

    def snout(k, x, y, w, h):
        if k == "north" and y == 0 and x in (1, 2): return (30, 26, 26)                  # 콧구멍
        if k in ("north", "west", "east") and y == h - 1: return BONE if x % 2 else (30, 26, 26)   # 이빨
        return BONE if (x + y) % 3 else BONE_D
    paint(T, 48, 0, 4, 3, 4, snout)
    paint(T, 48, 8, 1, 8, 1, lambda k, x, y, w, h: ANTLER if (y + x) % 3 else mix(ANTLER, BONE, 0.4))
    paint(T, 52, 8, 1, 5, 1, lambda k, x, y, w, h: mix(ANTLER, BONE, 0.5) if y == 0 else ANTLER)
    paint(T, 0, 16, 2, 18, 2, lambda k, x, y, w, h: (54, 50, 56) if y >= 14 else (SKIN if (x + y) % 4 else SKIN_D))   # 동상 걸린 검은 손
    paint(T, 8, 16, 3, 16, 3, lambda k, x, y, w, h: (54, 50, 56) if y >= 14 else (SKIN if (x + y) % 3 else SKIN_D))
    paint(T, 20, 16, 2, 3, 1, lambda k, x, y, w, h: (24, 22, 24))
    save(T, "wendigo")


# ------------------------------------------------------------------ 구미호 (미인 + 아홉 꼬리 여우, 분신도 같은 텍스처)
G_SKIN, G_HAIR, G_HAIR_L = (253, 247, 243), (22, 20, 28), (56, 50, 68)     # 백옥 같은 흰 피부
G_PINK, G_PINK_D, G_RED, G_RED_D, G_GOLD, G_WHITE = (246, 196, 206), (222, 160, 176), (200, 42, 54), (156, 30, 44), (226, 192, 92), (252, 246, 240)
F_FUR, F_FUR_D, F_FUR_L, F_CREAM, F_SOCK, F_AMBER, F_NOSE = (248, 246, 242), (212, 216, 228), (255, 255, 255), (238, 232, 224), (96, 90, 108), (255, 196, 48), (44, 32, 38)   # 흰 털
F_TIP = (214, 232, 255)


def gumiho():
    T = Tex(128, 64, 7106)

    # ---- 미인
    def face(k, x, y, w, h):
        if k == "north":
            if y == 2 and x in (1, 2, 5, 6): return (58, 38, 38)                       # 눈썹
            if y == 3 and x in (1, 6): return (250, 246, 240)                          # 눈 흰자
            if y == 3 and x in (2, 5): return (214, 150, 40)                           # 호박색 눈동자
            if y == 4 and x in (3, 4): return mix(G_SKIN, (214, 176, 170), 0.5)        # 코
            if y == 5 and x in (1, 6): return mix(G_SKIN, (240, 150, 160), 0.55)       # 볼
            if y == 6 and x in (3, 4): return G_RED                                    # 입술
            return G_SKIN
        return G_HAIR
    paint(T, 0, 0, 8, 8, 8, face)

    def hair(k, x, y, w, h):
        if k == "north":
            if y == 0 or (y == 1 and x in (0, 1, 6, 7)): return G_HAIR if (x + y) % 4 else G_HAIR_L
            return None
        if k == "bottom": return None
        return G_HAIR if (x * 3 + y) % 5 else G_HAIR_L
    paint(T, 32, 0, 8, 8, 8, hair)
    paint(T, 0, 16, 8, 14, 1, lambda k, x, y, w, h: None if (y >= h - 2 and x % 2) else (G_HAIR if (x + y) % 4 else G_HAIR_L))
    paint(T, 18, 16, 2, 12, 1, lambda k, x, y, w, h: G_GOLD if y >= h - 2 else (G_RED if (x + y) % 3 else G_RED_D))   # 붉은 댕기

    def jeogori(k, x, y, w, h):
        if k == "north":
            if x in (3, 4) and y <= 2: return G_WHITE                                  # 동정
            if x == 4 and 3 <= y <= 6: return G_RED                                    # 옷고름
        return G_PINK if (x * 3 + y) % 7 else G_PINK_D
    paint(T, 24, 16, 8, 7, 4, jeogori)

    def skirt(k, x, y, w, h):
        if k == "bottom": return None
        if k == "top": return G_RED
        if y == h - 2: return G_GOLD                                                   # 금박 단
        if y == h - 1: return G_RED_D
        return G_RED if (x * 5 + y) % 6 else G_RED_D
    paint(T, 0, 32, 10, 13, 6, skirt)
    paint(T, 48, 16, 3, 11, 3, lambda k, x, y, w, h: G_SKIN if y >= 8 else (G_WHITE if y == 7 else (G_PINK if (x + y) % 5 else G_PINK_D)))

    # ---- 본모습
    def fbody(k, x, y, w, h):
        if k == "bottom": return F_CREAM
        if k == "top": return F_FUR if (x + y) % 5 else F_FUR_D
        if k == "north": return F_CREAM if y > 1 else F_FUR_L
        if k == "south": return F_FUR if (x * 3 + y) % 7 else F_FUR_D
        c = F_FUR if y < 4 else mix(F_FUR, F_CREAM, (y - 3) / 4.0)
        return F_FUR_D if (x * 7 + y * 3) % 29 == 0 else c
    paint(T, 64, 0, 7, 7, 14, fbody)

    def fhead(k, x, y, w, h):
        if k == "north":
            if y == 1 and x in (1, 4): return F_AMBER                                  # 호박색 눈
            if y == 2 and x in (1, 4): return F_NOSE
            return F_CREAM if y >= 3 else F_FUR
        if k in ("west", "east"): return F_FUR if y < 3 else F_CREAM
        return F_FUR if (x + y) % 4 else F_FUR_D
    paint(T, 64, 22, 6, 5, 5, fhead)
    paint(T, 88, 22, 3, 2, 3, lambda k, x, y, w, h: F_NOSE if (k == "north" and y == 0 and x == 1) else (F_FUR_L if k == "top" else F_CREAM))
    paint(T, 100, 22, 2, 3, 1, lambda k, x, y, w, h: F_NOSE if y == 0 else ((240, 180, 170) if (k == "north" and y >= 1) else F_FUR))
    paint(T, 64, 34, 2, 7, 2, lambda k, x, y, w, h: F_SOCK if (y >= 4 or k == "bottom") else (F_FUR if (x + y) % 3 else F_FUR_D))

    def tail(k, x, y, w, h):
        if k == "top": return F_TIP                                                    # 꼬리 끝
        if k == "bottom": return F_FUR
        if y < 2: return F_TIP if (x + y) % 3 else (232, 244, 255)                      # 끝에 푸르스름한 빛
        if y < 4: return mix(F_TIP, F_FUR_L, (y - 1) / 3.0)
        return F_FUR_D if (x * 3 + y) % 9 == 0 else (F_FUR_L if y < 8 else F_FUR)
    paint(T, 72, 34, 3, 12, 3, tail)
    save(T, "gumiho")


# ------------------------------------------------------------------ 아이템
def items():
    def blob(seed, fn, outline_col=(30, 30, 36)):
        T = Tex(16, 16, seed)
        for x in range(16):
            for y in range(16):
                c = fn(x, y)
                if c: T.px(x, y, c, 4)
        outline(T, outline_col)
        return T.img

    save_item("gusnsae_wet_straw", blob(7201, lambda x, y: ((STRAW if x % 2 else STRAW_D) if y < 9 else STRAW_W) if (abs(x - 7.5) < 2.5 + y * 0.25 and 1 <= y <= 14 and not (y == 14 and x % 2)) else ((70, 120, 170) if (x, y) in ((4, 15), (11, 15)) else None)))
    save_item("nurikabe_plaster", blob(7202, lambda x, y: (MOSS if y < 5 and x > 6 else (PLASTER if (x + y) % 4 else PLASTER_D)) if (3 <= x <= 13 and 2 <= y <= 13 and x + y > 7 and x - y < 9) else None))
    save_item("egg_ghost_hair", blob(7203, lambda x, y: (HAIR if (x + y) % 3 else (44, 44, 52)) if abs(x - (7.5 + 2.5 * math.sin(y * 0.6))) < 1.6 and 1 <= y <= 14 else None, (90, 90, 100)))
    save_item("popobawa_wing", blob(7204, lambda x, y: ((40, 28, 34) if (x - y) % 4 == 0 else MEMB) if (y >= 3 and y <= 13 and x >= 2 and x <= 13 and y <= 3 + x * 0.9 and not (y == 13 and x % 3 == 0)) else None))
    def bead(x, y):                                                                    # 여우구슬: 푸른 빛이 도는 구슬
        r = math.hypot(x - 7.5, y - 8.0)
        if r > 5.2: return None
        c = mix((236, 250, 255), (70, 150, 210), r / 5.2)
        if (x, y) in ((5, 5), (6, 5), (5, 6)): return (255, 255, 255)                  # 반짝임
        if r > 3.6 and (x + y) % 4 == 0: return mix(c, (255, 200, 110), 0.5)           # 둘레의 금빛 무늬
        return c
    save_item("gumiho_bead", blob(7206, bead, (36, 70, 120)))
    save_item("wendigo_antler", blob(7205, lambda x, y: ANTLER if (abs(x - y) <= 1 and 2 <= x <= 13) or (abs(x - 5) <= 0 and 1 <= y <= 5) or (abs(y - 9) <= 0 and 9 <= x <= 13) else None))
    for name, base, dark, spot in (("gusnsae", STRAW, STRAW_W, (20, 18, 14)), ("nurikabe", PLASTER, PLASTER_D, MOSS),
                                   ("egg_ghost", SOBOK, HAIR, EGG), ("popobawa", FUR, MEMB_D, (236, 206, 46)),
                                   ("wendigo", SKIN_D, BONE, (176, 226, 255)), ("gumiho", F_FUR, G_RED, F_CREAM)):
        save_item(f"{name}_spawn_egg", egg(name, base, dark, spot))


# ------------------------------------------------------------------ 데이터
def data():
    def drop(item, lo, hi, loot_lo=0, loot_hi=1):
        return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": loot_lo, "max": loot_hi}}]}]}

    def loot(name, pools):
        wjson(os.path.join(D, "loot_table", "entities", f"{name}.json"), {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{name}"})
    loot("gusnsae", [drop(f"{NS}:gusnsae_wet_straw", 0, 1), drop("minecraft:wheat", 0, 2)])
    loot("nurikabe", [drop(f"{NS}:nurikabe_plaster", 0, 1), drop("minecraft:clay_ball", 1, 3)])
    loot("egg_ghost", [drop(f"{NS}:egg_ghost_hair", 0, 1), drop("minecraft:egg", 0, 1, 0, 0)])
    loot("popobawa", [drop(f"{NS}:popobawa_wing", 0, 1), drop("minecraft:gunpowder", 0, 1)])
    loot("wendigo", [drop(f"{NS}:wendigo_antler", 0, 1), drop("minecraft:bone", 0, 2)])
    loot("gumiho", [drop(f"{NS}:gumiho_bead", 0, 1), drop("minecraft:chicken", 0, 2)])

    def spawn(mob, biomes, w, lo=1, hi=1):
        wjson(os.path.join(D, "neoforge", "biome_modifier", f"add_{mob}_spawns.json"), {
            "type": "neoforge:add_spawns", "biomes": biomes, "spawners": {"type": f"{NS}:{mob}", "weight": w, "minCount": lo, "maxCount": hi}})
    spawn("gusnsae", "#minecraft:is_overworld", 15)          # 비 올 때만 (자리 규칙)
    spawn("nurikabe", [f"minecraft:{b}" for b in ("plains", "sunflower_plains", "meadow", "forest", "flower_forest", "birch_forest", "taiga", "cherry_grove", "dark_forest")], 8)
    spawn("egg_ghost", [f"minecraft:{b}" for b in ("plains", "meadow", "forest", "birch_forest", "old_growth_birch_forest", "dark_forest", "cherry_grove", "taiga")], 12)
    spawn("popobawa", [f"minecraft:{b}" for b in ("savanna", "savanna_plateau", "windswept_savanna", "beach", "jungle", "sparse_jungle", "bamboo_jungle")], 18)
    spawn("wendigo", [f"minecraft:{b}" for b in ("snowy_plains", "snowy_taiga", "ice_spikes", "grove", "snowy_slopes", "frozen_peaks", "jagged_peaks", "snowy_beach")], 20)
    spawn("gumiho", [f"minecraft:{b}" for b in ("forest", "birch_forest", "old_growth_birch_forest", "dark_forest", "taiga", "old_growth_pine_taiga", "old_growth_spruce_taiga", "cherry_grove", "windswept_forest", "grove")], 10)

    sp = os.path.join(A, "sounds.json")
    snd = json.load(open(sp, encoding="utf-8"))
    def ev(key, files, dist, sub):
        snd[key] = {"subtitle": f"subtitles.{NS}.{sub}", "sounds": [{"name": f"{NS}:{f}", "attenuation_distance": dist} for f in files]}
    ev("entity.gusnsae.whisper", ["nightfolk/gusnsae_whisper1", "nightfolk/gusnsae_whisper2"], 16, "gusnsae.whisper")
    ev("entity.nurikabe.rumble", ["nightfolk/nurikabe_rumble"], 24, "nurikabe.rumble")
    ev("entity.egg_ghost.scream", ["nightfolk/egg_ghost_scream"], 32, "egg_ghost.scream")
    ev("entity.egg_ghost.weep", ["nightfolk/egg_ghost_weep1", "nightfolk/egg_ghost_weep2"], 16, "egg_ghost.weep")
    ev("entity.popobawa.screech", ["nightfolk/popobawa_screech1", "nightfolk/popobawa_screech2"], 32, "popobawa.screech")
    ev("entity.wendigo.call", ["nightfolk/wendigo_call1", "nightfolk/wendigo_call2"], 48, "wendigo.call")
    ev("entity.gumiho.laugh", ["nightfolk/gumiho_laugh1", "nightfolk/gumiho_laugh2"], 24, "gumiho.laugh")
    ev("entity.gumiho.cry", ["nightfolk/gumiho_cry"], 40, "gumiho.cry")
    wjson(sp, snd)


LANG_KO = {
    "entity.animalfolklore.gusnsae": "그슨새", "entity.animalfolklore.nurikabe": "누리카베", "entity.animalfolklore.egg_ghost": "달걀귀신",
    "entity.animalfolklore.popobawa": "포포바와", "entity.animalfolklore.wendigo": "웬디고",
    "entity.animalfolklore.gumiho": "구미호", "entity.animalfolklore.gumiho_clone": "구미호의 분신",
    "item.animalfolklore.gumiho_spawn_egg": "구미호 생성 알",
    "item.animalfolklore.gumiho_bead": "구미호의 여우구슬", "tooltip.animalfolklore.gumiho_bead.0": "푸른 빛이 은은히 도는 구슬. 쥐고 있으면 누가 속삭이는 것 같다",
    "message.animalfolklore.gumiho.liver": "간이 서늘하다… 무언가 빠져나갔다!",
    "message.animalfolklore.gumiho.illusion": "뒤에서 무언가 쉭쉭거린다… 환각일까?",
    "subtitles.animalfolklore.gumiho.laugh": "어디선가 여인의 웃음소리",
    "subtitles.animalfolklore.gumiho.cry": "구미호가 본모습을 드러냄",
    "item.animalfolklore.gusnsae_spawn_egg": "그슨새 생성 알", "item.animalfolklore.nurikabe_spawn_egg": "누리카베 생성 알",
    "item.animalfolklore.egg_ghost_spawn_egg": "달걀귀신 생성 알", "item.animalfolklore.popobawa_spawn_egg": "포포바와 생성 알",
    "item.animalfolklore.wendigo_spawn_egg": "웬디고 생성 알",
    "item.animalfolklore.gusnsae_wet_straw": "그슨새의 젖은 짚", "tooltip.animalfolklore.gusnsae_wet_straw.0": "그슨새가 뒤집어쓴 주젱이에서 빠진 짚. 아무리 말려도 축축하다",
    "item.animalfolklore.nurikabe_plaster": "누리카베의 회벽 조각", "tooltip.animalfolklore.nurikabe_plaster.0": "밤길을 막던 벽에서 떨어진 이끼 낀 회벽 조각",
    "item.animalfolklore.egg_ghost_hair": "달걀귀신의 머리카락", "tooltip.animalfolklore.egg_ghost_hair.0": "길고 검은 머리카락 한 타래. 손에 감으면 서늘하다",
    "item.animalfolklore.popobawa_wing": "포포바와의 날개막", "tooltip.animalfolklore.popobawa_wing.0": "박쥐 날개막 한 장. 희미한 유황 냄새가 난다",
    "item.animalfolklore.wendigo_antler": "웬디고의 언 뿔", "tooltip.animalfolklore.wendigo_antler.0": "서리가 엉겨 붙은 뿔 조각. 쥐고 있으면 배가 고파진다",
    "message.animalfolklore.gusnsae.cover": "그슨새가 등 뒤에서 젖은 주젱이를 씌운다!",
    "message.animalfolklore.nurikabe.low": "벽 아래쪽을 두드리자 벽이 흔들린다!",
    "message.animalfolklore.nurikabe.high": "벽이 꿈쩍도 하지 않는다… 아래쪽을 쳐야 한다던데",
    "message.animalfolklore.egg_ghost.fright": "얼굴이… 없다!",
    "subtitles.animalfolklore.gusnsae.whisper": "빗속에서 무언가 속삭임",
    "subtitles.animalfolklore.nurikabe.rumble": "눈앞에 벽이 솟음",
    "subtitles.animalfolklore.egg_ghost.scream": "달걀귀신이 비명을 지름",
    "subtitles.animalfolklore.egg_ghost.weep": "어디선가 흐느끼는 소리",
    "subtitles.animalfolklore.popobawa.screech": "포포바와가 날카롭게 울음",
    "subtitles.animalfolklore.wendigo.call": "멀리서 누가 부름",
}
LANG_EN = {
    "entity.animalfolklore.gusnsae": "Geuseunsae", "entity.animalfolklore.nurikabe": "Nurikabe", "entity.animalfolklore.egg_ghost": "Egg Ghost",
    "entity.animalfolklore.popobawa": "Popobawa", "entity.animalfolklore.wendigo": "Wendigo",
    "entity.animalfolklore.gumiho": "Gumiho", "entity.animalfolklore.gumiho_clone": "Gumiho Illusion",
    "item.animalfolklore.gumiho_spawn_egg": "Gumiho Spawn Egg",
    "item.animalfolklore.gumiho_bead": "Gumiho's Fox Bead", "tooltip.animalfolklore.gumiho_bead.0": "A softly glowing blue bead. Holding it, you hear faint whispers",
    "message.animalfolklore.gumiho.liver": "Your liver feels cold... something is gone!",
    "message.animalfolklore.gumiho.illusion": "Something hisses behind you... an illusion?",
    "subtitles.animalfolklore.gumiho.laugh": "A woman laughs somewhere",
    "subtitles.animalfolklore.gumiho.cry": "Gumiho reveals her true form",
    "item.animalfolklore.gusnsae_spawn_egg": "Geuseunsae Spawn Egg", "item.animalfolklore.nurikabe_spawn_egg": "Nurikabe Spawn Egg",
    "item.animalfolklore.egg_ghost_spawn_egg": "Egg Ghost Spawn Egg", "item.animalfolklore.popobawa_spawn_egg": "Popobawa Spawn Egg",
    "item.animalfolklore.wendigo_spawn_egg": "Wendigo Spawn Egg",
    "item.animalfolklore.gusnsae_wet_straw": "Geuseunsae's Wet Straw", "tooltip.animalfolklore.gusnsae_wet_straw.0": "Straw from the rain cape a geuseunsae wore. It never dries",
    "item.animalfolklore.nurikabe_plaster": "Nurikabe Plaster Shard", "tooltip.animalfolklore.nurikabe_plaster.0": "A mossy shard of the wall that blocked the night road",
    "item.animalfolklore.egg_ghost_hair": "Egg Ghost's Hair", "tooltip.animalfolklore.egg_ghost_hair.0": "A long lock of black hair. Cold to the touch",
    "item.animalfolklore.popobawa_wing": "Popobawa Wing Membrane", "tooltip.animalfolklore.popobawa_wing.0": "A bat-wing membrane. It smells faintly of sulfur",
    "item.animalfolklore.wendigo_antler": "Wendigo's Frozen Antler", "tooltip.animalfolklore.wendigo_antler.0": "A frost-crusted antler. Holding it makes you hungry",
    "message.animalfolklore.gusnsae.cover": "A geuseunsae throws its wet straw cape over you from behind!",
    "message.animalfolklore.nurikabe.low": "You tap the foot of the wall and it shudders!",
    "message.animalfolklore.nurikabe.high": "The wall doesn't budge... they say you must strike its foot",
    "message.animalfolklore.egg_ghost.fright": "It has... no face!",
    "subtitles.animalfolklore.gusnsae.whisper": "Something whispers in the rain",
    "subtitles.animalfolklore.nurikabe.rumble": "A wall rises ahead",
    "subtitles.animalfolklore.egg_ghost.scream": "Egg Ghost screams",
    "subtitles.animalfolklore.egg_ghost.weep": "Someone weeps",
    "subtitles.animalfolklore.popobawa.screech": "Popobawa screeches",
    "subtitles.animalfolklore.wendigo.call": "Someone calls from afar",
}


def lang():
    for code, d in (("ko_kr", LANG_KO), ("en_us", LANG_EN)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update(d)
        wjson(p, cur)


if __name__ == "__main__":
    gusnsae(); nurikabe(); egg_ghost(); popobawa(); wendigo(); gumiho()
    items(); data(); lang()
