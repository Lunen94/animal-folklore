# 세계의 엘리트 요괴 6종 (누에·아난시·켈피·트롤·늑대인간·닌겐): 텍스처 + 아이템 + 루트테이블 + 태그 + 번역 + sounds.json
# 실행: python3 tools/legend_gen.py  (저장소 루트에서). 소리는 tools/legend_sounds.py
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, mix, wjson, save_item, outline, egg
from sea_mobs_gen import paint


def save(T, name):
    T.img.save(os.path.join(A, "textures", "entity", f"{name}.png"))


# ------------------------------------------------------------------ 누에
TANUKI, TANUKI_D, MONKEY, TIGER, TIGER_D, SNAKE, SNAKE_D = (126, 94, 62), (90, 64, 42), (206, 96, 84), (214, 150, 60), (40, 30, 24), (88, 110, 70), (52, 70, 44)


def nue():
    T = Tex(64, 64, 8101)
    paint(T, 0, 0, 6, 6, 11, lambda k, x, y, w, h: mix(TANUKI, (200, 180, 150), 0.4) if k == "bottom" else (TANUKI if (x * 3 + y) % 5 else TANUKI_D))

    def head(k, x, y, w, h):
        if k == "north":
            if 1 <= x <= 4 and 1 <= y <= 5:                                             # 붉은 원숭이 얼굴
                if y == 2 and x in (1, 4): return (250, 230, 120)                       # 노란 눈
                if y == 4 and x in (2, 3): return (60, 20, 20)
                return MONKEY
        return TANUKI_D if (x + y) % 4 == 0 else TANUKI
    paint(T, 34, 0, 6, 6, 5, head)
    paint(T, 56, 0, 3, 2, 1, lambda k, x, y, w, h: (60, 20, 20) if (k == "north" and y == 1) else MONKEY)
    paint(T, 56, 4, 2, 2, 1, lambda k, x, y, w, h: TANUKI_D)
    paint(T, 0, 17, 2, 6, 2, lambda k, x, y, w, h: TIGER_D if (y % 2 == 0 and k not in ("top", "bottom")) else (TIGER if y < 5 else (40, 30, 24)))   # 범 무늬 다리
    paint(T, 8, 17, 2, 2, 4, lambda k, x, y, w, h: SNAKE_D if (x + y) % 3 == 0 else SNAKE)
    paint(T, 20, 17, 3, 2, 3, lambda k, x, y, w, h: ((230, 200, 60) if (k == "south" and y == 0 and x in (0, 2)) else (SNAKE_D if (x + y) % 2 else SNAKE)))
    save(T, "nue")


# ------------------------------------------------------------------ 아난시
KENTE = [(220, 170, 40), (40, 120, 60), (180, 40, 30), (30, 30, 30)]
SPIDER, SPIDER_D, WOOD, WOOD_D = (64, 44, 34), (40, 28, 22), (150, 98, 54), (100, 62, 34)


def anansi():
    T = Tex(64, 64, 8102)

    def abdomen(k, x, y, w, h):
        if k == "bottom": return SPIDER_D
        band = (x // 2 + y) % 8 if k == "top" else (y // 1) % 8
        if band in (1, 2): return KENTE[0]                                              # 켄테 천 같은 줄무늬
        if band == 4: return KENTE[1]
        if band == 6: return KENTE[2]
        return SPIDER if (x + y) % 3 else SPIDER_D
    paint(T, 0, 0, 8, 7, 9, abdomen)
    paint(T, 34, 0, 6, 5, 5, lambda k, x, y, w, h: SPIDER if (x + y) % 3 else SPIDER_D)

    def head(k, x, y, w, h):
        if k == "north":                                                               # 나무 탈 같은 얼굴
            if y in (2,) and x in (1, 4): return (240, 230, 200)
            if y == 2 and x in (2, 3): return WOOD_D
            if y == 4 and 1 <= x <= 4: return (60, 30, 20)
            if x in (0, 5) and y in (1, 3): return KENTE[0]                             # 금빛 문양
            return WOOD if (x + y) % 4 else WOOD_D
        if k == "top" and x % 2 == 0: return KENTE[0]
        return SPIDER_D if (x + y) % 2 else SPIDER
    paint(T, 34, 10, 6, 6, 5, head)
    paint(T, 0, 16, 7, 1, 1, lambda k, x, y, w, h: SPIDER if x % 3 else KENTE[0])
    paint(T, 0, 18, 8, 1, 1, lambda k, x, y, w, h: SPIDER_D if x < 6 else (20, 16, 14))
    save(T, "anansi")


# ------------------------------------------------------------------ 켈피
HORSE, HORSE_D, HORSE_L, KELP, KELP_D = (30, 40, 46), (18, 24, 30), (60, 84, 96), (60, 110, 70), (36, 74, 46)


def kelpie():
    T = Tex(64, 64, 8103)

    def hide(k, x, y, w, h):
        if (x * 5 + y * 3) % 13 == 0: return HORSE_L                                    # 젖어 번들거림
        if (x + y) % 9 == 0: return (70, 110, 90)                                       # 물풀 자국
        return HORSE if (x + y) % 4 else HORSE_D
    paint(T, 0, 0, 8, 9, 18, hide)
    paint(T, 0, 27, 4, 10, 5, hide)

    def head(k, x, y, w, h):
        if k in ("west", "east") and y == 1 and x in (2,): return (210, 230, 240)       # 창백하게 빛나는 눈
        if k == "north" and y >= 3: return HORSE_D
        return hide(k, x, y, w, h)
    paint(T, 18, 27, 5, 5, 8, head)
    paint(T, 44, 27, 1, 12, 2, lambda k, x, y, w, h: KELP if (x + y) % 3 else KELP_D)   # 다시마 갈기
    paint(T, 12, 42, 2, 10, 2, lambda k, x, y, w, h: None if (y >= 8 and x % 2) else (KELP if (x + y) % 3 else KELP_D))
    paint(T, 0, 42, 3, 11, 3, lambda k, x, y, w, h: (16, 18, 20) if y >= 10 else hide(k, x, y, w, h))
    paint(T, 20, 42, 5, 1, 1, lambda k, x, y, w, h: (200, 206, 214) if x % 3 else (120, 90, 50))   # 은빛 굴레
    save(T, "kelpie")


# ------------------------------------------------------------------ 트롤 (+ 돌 텍스처)
def troll(stone=False):
    T = Tex(128, 64, 8104 + stone)
    if stone:
        SK, SK_D, MOSS, NOSE, CLUB = (130, 130, 128), (100, 100, 98), (96, 118, 70), (120, 120, 118), (110, 110, 108)
    else:
        SK, SK_D, MOSS, NOSE, CLUB = (124, 112, 86), (92, 82, 62), (84, 110, 52), (140, 112, 90), (100, 72, 44)
    sk = lambda x, y: SK if (x * 3 + y * 5) % 7 else SK_D

    def body(k, x, y, w, h):
        if k == "south" and y < 6: return MOSS if (x + y) % 3 else SK_D                  # 등에 낀 이끼
        if k == "north" and y > 8 and (x - 7) ** 2 + (y - 11) ** 2 < 2: return SK_D       # 배꼽
        return sk(x, y)
    paint(T, 0, 0, 14, 14, 10, body)
    paint(T, 60, 24, 12, 5, 4, lambda k, x, y, w, h: MOSS if (x + y) % 4 else mix(MOSS, SK, 0.5))

    def head(k, x, y, w, h):
        if k == "north":
            if y == 3 and x in (1, 2, 5, 6): return (230, 200, 80) if x in (2, 5) else (40, 30, 24)   # 작은 눈
            if y == 2 and 1 <= x <= 6: return SK_D                                       # 툭 튀어나온 눈두덩
            if y == 6 and 1 <= x <= 6: return (50, 30, 26)                               # 큰 입
        if k == "top": return MOSS if (x + y) % 3 else (60, 70, 40)                      # 이끼 같은 머리털
        return sk(x, y)
    paint(T, 48, 0, 8, 7, 7, head)
    paint(T, 78, 0, 2, 5, 3, lambda k, x, y, w, h: NOSE if (x + y) % 3 else SK_D)
    paint(T, 88, 0, 1, 3, 1, lambda k, x, y, w, h: (220, 210, 180) if not stone else (150, 150, 148))
    paint(T, 0, 24, 5, 20, 5, lambda k, x, y, w, h: (60, 50, 40) if y >= 18 else sk(x, y))
    paint(T, 20, 24, 6, 10, 6, lambda k, x, y, w, h: (70, 56, 40) if y >= 9 else sk(x, y))
    paint(T, 44, 24, 4, 14, 4, lambda k, x, y, w, h: (CLUB if (y + x) % 3 else mix(CLUB, (40, 30, 20), 0.4)) if k not in ("top", "bottom") else (160, 130, 90) if not stone else SK)
    save(T, "troll_stone" if stone else "troll")


# ------------------------------------------------------------------ 늑대인간
FUR, FUR_D, FUR_L = (84, 74, 66), (54, 46, 40), (130, 118, 104)


def werewolf():
    T = Tex(64, 64, 8105)
    fur = lambda x, y: FUR if (x * 2 + y) % 5 else FUR_D

    def torso(k, x, y, w, h):
        if k == "north" and 2 <= y <= 8 and 2 <= x <= 6: return FUR_L                     # 가슴 털
        return fur(x, y)
    paint(T, 0, 0, 9, 12, 6, torso)

    def head(k, x, y, w, h):
        if k == "north" and y == 2 and x in (1, 4): return (240, 200, 40)                # 노란 눈
        if k == "north" and y == 1 and x in (1, 4): return FUR_D                         # 찌푸린 눈썹
        return fur(x, y)
    paint(T, 30, 0, 6, 6, 6, head)
    paint(T, 30, 12, 3, 2, 4, lambda k, x, y, w, h: (20, 16, 16) if (k == "north" and y == 0) else (TEETH if (k in ("west", "east", "north") and y == h - 1 and x % 2 == 0) else fur(x, y)))
    paint(T, 44, 12, 2, 3, 1, lambda k, x, y, w, h: (150, 90, 90) if k == "north" and y > 0 else FUR_D)
    paint(T, 0, 18, 3, 14, 3, lambda k, x, y, w, h: fur(x, y))
    paint(T, 12, 18, 4, 6, 4, lambda k, x, y, w, h: fur(x, y))
    paint(T, 28, 18, 2, 8, 2, lambda k, x, y, w, h: fur(x, y))
    paint(T, 36, 18, 3, 1, 4, lambda k, x, y, w, h: (30, 26, 24))
    paint(T, 50, 18, 3, 3, 1, lambda k, x, y, w, h: (230, 224, 200) if y == 2 else (40, 34, 30))
    paint(T, 0, 35, 2, 8, 2, lambda k, x, y, w, h: FUR_L if y >= 6 else fur(x, y))
    save(T, "werewolf")


TEETH = (236, 230, 210)


# ------------------------------------------------------------------ 닌겐
ICE, ICE_D, ICE_B = (236, 240, 244), (206, 214, 224), (180, 200, 220)


def ningen():
    T = Tex(64, 64, 8106)
    ice = lambda x, y: ICE if (x * 3 + y * 7) % 11 else ICE_D
    paint(T, 0, 0, 12, 14, 8, lambda k, x, y, w, h: ice(x, y))
    paint(T, 0, 42, 10, 8, 7, lambda k, x, y, w, h: mix(ice(x, y), (60, 90, 120), y / 10))   # 물속으로 흐려지는 아랫몸

    def head(k, x, y, w, h):
        if k == "north":
            if 3 <= y <= 4 and (x in (2, 3) or x in (6, 7)): return (14, 14, 18)         # 새까만 눈
            if y == 7 and 3 <= x <= 6: return (40, 44, 52)                               # 가는 입
        return ice(x, y)
    paint(T, 0, 22, 10, 10, 10, head)
    paint(T, 40, 20, 8, 2, 1, lambda k, x, y, w, h: ICE_D if y == 1 else ICE)
    paint(T, 40, 0, 4, 16, 4, lambda k, x, y, w, h: ICE_B if y >= 14 else ice(x, y))
    save(T, "ningen")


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
    save_item("nue_snake_scale", blob(8201, lambda x, y: (SNAKE if (x + y) % 3 else SNAKE_D) if ((x - 7.5) / 5) ** 2 + ((y - 8) / 6) ** 2 <= 1 else None))
    save_item("anansi_story_silk", blob(8202, lambda x, y: ((240, 236, 220) if (x + y) % 2 else KENTE[0]) if (abs(x - y) <= 1 or abs(x + y - 15) <= 1) and 2 <= x <= 13 else None, (110, 90, 40)))
    save_item("kelpie_bridle", blob(8203, lambda x, y: ((200, 206, 214) if (x + y) % 3 else (150, 156, 166)) if 3.5 <= math.hypot(x - 7.5, y - 7.5) <= 5.2 else ((120, 90, 50) if (x == 7 and y > 12) else None)))
    save_item("troll_tusk", blob(8204, lambda x, y: (236, 226, 196) if (abs(y - (13 - x * 0.8)) <= 1.2 + (13 - x) * 0.1 and 2 <= x <= 13) else None))
    save_item("werewolf_pelt", blob(8205, lambda x, y: (FUR if (x * 2 + y) % 5 else FUR_D) if (((x - 7.5) / 6.5) ** 2 + ((y - 8) / 6) ** 2 <= 1 + 0.1 * math.sin(x * 2)) else None))
    save_item("ningen_ice_skin", blob(8206, lambda x, y: (ICE if (x + y) % 4 else ICE_B) if (3 <= x <= 12 and 2 <= y <= 13 and abs(x - y) < 7) else None, (120, 140, 170)))
    for name, base, dark, spot in (("nue", TANUKI, SNAKE, MONKEY), ("anansi", SPIDER, KENTE[0], KENTE[2]), ("kelpie", HORSE, KELP, (210, 230, 240)),
                                   ("troll", (124, 112, 86), (84, 110, 52), (230, 200, 80)), ("werewolf", FUR, FUR_D, (240, 200, 40)), ("ningen", ICE, ICE_B, (14, 14, 18))):
        save_item(f"{name}_spawn_egg", egg(name, base, dark, spot))


# ------------------------------------------------------------------ 데이터
def data():
    def drop(item, lo, hi, loot_lo=0, loot_hi=1):
        return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": loot_lo, "max": loot_hi}}]}]}

    def loot(name, pools):
        wjson(os.path.join(D, "loot_table", "entities", f"{name}.json"), {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{name}"})
    loot("nue", [drop(f"{NS}:nue_snake_scale", 1, 2), drop("minecraft:leather", 1, 2)])
    loot("anansi", [drop(f"{NS}:anansi_story_silk", 1, 2), drop("minecraft:string", 3, 6), drop("minecraft:gold_nugget", 2, 5)])
    loot("kelpie", [drop(f"{NS}:kelpie_bridle", 1, 1, 0, 0), drop("minecraft:kelp", 2, 5)])
    loot("troll", [drop(f"{NS}:troll_tusk", 1, 2), drop("minecraft:mossy_cobblestone", 2, 4), drop("minecraft:emerald", 0, 2)])
    loot("werewolf", [drop(f"{NS}:werewolf_pelt", 1, 2), drop("minecraft:bone", 1, 3)])
    loot("ningen", [drop(f"{NS}:ningen_ice_skin", 1, 2), drop("minecraft:packed_ice", 2, 4), drop("minecraft:prismarine_crystals", 1, 3)])
    # 늑대인간이 두 배로 다치는 무기 (은이 없어서 금 연장. 은 무기가 있는 모드는 여기 더하면 된다)
    wjson(os.path.join(D, "tags", "item", "werewolf_bane.json"), {"values": [
        "minecraft:golden_sword", "minecraft:golden_axe", "minecraft:golden_pickaxe", "minecraft:golden_shovel", "minecraft:golden_hoe",
        {"id": "#c:tools/silver", "required": False}]})

    sp = os.path.join(A, "sounds.json")
    snd = json.load(open(sp, encoding="utf-8"))
    def ev(key, files, dist, sub):
        snd[key] = {"subtitle": f"subtitles.{NS}.{sub}", "sounds": [{"name": f"{NS}:{f}", "attenuation_distance": dist} for f in files]}
    ev("entity.nue.cry", ["legend/nue_cry1", "legend/nue_cry2"], 48, "nue.cry")
    ev("entity.troll.roar", ["legend/troll_roar1", "legend/troll_roar2"], 32, "troll.roar")
    ev("entity.werewolf.howl", ["legend/werewolf_howl"], 64, "werewolf.howl")
    ev("entity.ningen.call", ["legend/ningen_call1", "legend/ningen_call2"], 64, "ningen.call")
    wjson(sp, snd)


LANG_KO = {
    "entity.animalfolklore.nue": "누에", "entity.animalfolklore.anansi": "아난시", "entity.animalfolklore.kelpie": "켈피",
    "entity.animalfolklore.troll": "트롤", "entity.animalfolklore.werewolf": "늑대인간", "entity.animalfolklore.ningen": "닌겐",
    "entity.animalfolklore.troll_boulder": "트롤의 바위", "entity.animalfolklore.anansi_web": "아난시의 거미줄",
    "item.animalfolklore.nue_spawn_egg": "누에 생성 알", "item.animalfolklore.anansi_spawn_egg": "아난시 생성 알",
    "item.animalfolklore.kelpie_spawn_egg": "켈피 생성 알", "item.animalfolklore.troll_spawn_egg": "트롤 생성 알",
    "item.animalfolklore.werewolf_spawn_egg": "늑대인간 생성 알", "item.animalfolklore.ningen_spawn_egg": "닌겐 생성 알",
    "item.animalfolklore.nue_snake_scale": "누에의 뱀 꼬리 비늘", "tooltip.animalfolklore.nue_snake_scale.0": "누에의 꼬리 끝 뱀에서 떨어진 비늘. 아직도 섬뜩한 울음이 배어 있다",
    "item.animalfolklore.anansi_story_silk": "아난시의 이야기 실", "tooltip.animalfolklore.anansi_story_silk.0": "세상의 이야기를 엮었다는 금빛 거미줄",
    "item.animalfolklore.kelpie_bridle": "켈피의 굴레", "tooltip.animalfolklore.kelpie_bridle.0": "켈피를 부리는 은빛 굴레",
    "tooltip.animalfolklore.kelpie_bridle.1": "들고 다른 켈피를 우클릭하면 길들인다 (주인만 태움, 물속에서 숨 쉬기)",
    "item.animalfolklore.troll_tusk": "트롤의 엄니", "tooltip.animalfolklore.troll_tusk.0": "돌이 되기 전에 빠진 누런 엄니",
    "item.animalfolklore.werewolf_pelt": "늑대인간의 털가죽", "tooltip.animalfolklore.werewolf_pelt.0": "보름달 아래서만 반짝이는 잿빛 털가죽",
    "item.animalfolklore.ningen_ice_skin": "닌겐의 얼음 살갗", "tooltip.animalfolklore.ningen_ice_skin.0": "녹지 않는 하얀 살갗 조각. 남극 바다 냄새가 난다",
    "message.animalfolklore.nue.cry": "섬뜩한 울음소리에 몸이 으슬으슬하다…",
    "message.animalfolklore.nue.fall": "화살에 맞은 누에가 검은 구름에서 떨어졌다!",
    "message.animalfolklore.anansi.steal": "아난시가 %s을(를) 훔쳐 달아난다!",
    "message.animalfolklore.kelpie.stuck": "말갈기에 손이 들러붙어 떨어지지 않는다! (세 번 때려 떨쳐 내기)",
    "message.animalfolklore.kelpie.free": "켈피를 떨쳐 냈다!",
    "message.animalfolklore.kelpie.tamed": "굴레를 씌우자 켈피가 고개를 숙인다",
    "message.animalfolklore.troll.stone": "햇빛을 받은 트롤이 돌이 되었다!",
    "message.animalfolklore.werewolf.howl": "보름달 아래 늑대인간이 울부짖자 늑대들이 모여든다!",
    "message.animalfolklore.ningen.frost": "닌겐의 숨결에 바다가 얼어붙는다!",
    "subtitles.animalfolklore.nue.cry": "누에가 섬뜩하게 욺",
    "subtitles.animalfolklore.troll.roar": "트롤이 으르렁거림",
    "subtitles.animalfolklore.werewolf.howl": "늑대인간이 울부짖음",
    "subtitles.animalfolklore.ningen.call": "바다 밑에서 낮게 울림",
}
LANG_EN = {
    "entity.animalfolklore.nue": "Nue", "entity.animalfolklore.anansi": "Anansi", "entity.animalfolklore.kelpie": "Kelpie",
    "entity.animalfolklore.troll": "Troll", "entity.animalfolklore.werewolf": "Werewolf", "entity.animalfolklore.ningen": "Ningen",
    "entity.animalfolklore.troll_boulder": "Troll Boulder", "entity.animalfolklore.anansi_web": "Anansi's Web",
    "item.animalfolklore.nue_spawn_egg": "Nue Spawn Egg", "item.animalfolklore.anansi_spawn_egg": "Anansi Spawn Egg",
    "item.animalfolklore.kelpie_spawn_egg": "Kelpie Spawn Egg", "item.animalfolklore.troll_spawn_egg": "Troll Spawn Egg",
    "item.animalfolklore.werewolf_spawn_egg": "Werewolf Spawn Egg", "item.animalfolklore.ningen_spawn_egg": "Ningen Spawn Egg",
    "item.animalfolklore.nue_snake_scale": "Nue Snake Scale", "tooltip.animalfolklore.nue_snake_scale.0": "A scale from the snake at the end of a nue's tail. It still echoes with that eerie cry",
    "item.animalfolklore.anansi_story_silk": "Anansi's Story Silk", "tooltip.animalfolklore.anansi_story_silk.0": "Golden silk said to bind all the world's stories",
    "item.animalfolklore.kelpie_bridle": "Kelpie Bridle", "tooltip.animalfolklore.kelpie_bridle.0": "A silver bridle that masters a kelpie",
    "tooltip.animalfolklore.kelpie_bridle.1": "Use it on another kelpie to tame it (only you can ride, breathe underwater while riding)",
    "item.animalfolklore.troll_tusk": "Troll Tusk", "tooltip.animalfolklore.troll_tusk.0": "A yellowed tusk lost before it turned to stone",
    "item.animalfolklore.werewolf_pelt": "Werewolf Pelt", "tooltip.animalfolklore.werewolf_pelt.0": "A grey pelt that shimmers only under the full moon",
    "item.animalfolklore.ningen_ice_skin": "Ningen Ice Skin", "tooltip.animalfolklore.ningen_ice_skin.0": "A white flake of skin that never melts. Smells of the Antarctic sea",
    "message.animalfolklore.nue.cry": "That eerie cry chills you to the bone...",
    "message.animalfolklore.nue.fall": "Struck by the arrow, the nue falls from its black cloud!",
    "message.animalfolklore.anansi.steal": "Anansi steals your %s and runs!",
    "message.animalfolklore.kelpie.stuck": "Your hands are stuck to its mane! (hit it three times to break free)",
    "message.animalfolklore.kelpie.free": "You break free of the kelpie!",
    "message.animalfolklore.kelpie.tamed": "With the bridle on, the kelpie bows its head",
    "message.animalfolklore.troll.stone": "Caught by the sunlight, the troll turns to stone!",
    "message.animalfolklore.werewolf.howl": "The werewolf howls at the full moon and wolves gather!",
    "message.animalfolklore.ningen.frost": "The sea freezes under the ningen's breath!",
    "subtitles.animalfolklore.nue.cry": "Nue cries eerily",
    "subtitles.animalfolklore.troll.roar": "Troll roars",
    "subtitles.animalfolklore.werewolf.howl": "Werewolf howls",
    "subtitles.animalfolklore.ningen.call": "Something hums beneath the sea",
}


def lang():
    for code, d in (("ko_kr", LANG_KO), ("en_us", LANG_EN)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update(d)
        wjson(p, cur)


if __name__ == "__main__":
    nue(); anansi(); kelpie(); troll(); troll(stone=True); werewolf(); ningen()
    items(); data(); lang()
