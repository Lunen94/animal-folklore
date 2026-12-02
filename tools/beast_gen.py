# 전설의 괴수 (로크·모켈레음벰베·바실리스크·코카트리스): 텍스처 + 아이템 + 루트테이블 + 번역 + sounds.json
# 실행: python3 tools/beast_gen.py  (저장소 루트에서). 소리는 tools/beast_sounds.py
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, mix, wjson, save_item, outline, egg
from sea_mobs_gen import paint
from pattern_lib import vnoise, soft, tone as ptone


def save(T, name):
    T.img.save(os.path.join(A, "textures", "entity", f"{name}.png"))


# ------------------------------------------------------------------ 로크
SAND_F, SAND_FD, WING_TIP, BEAK, TALON = (196, 160, 104), (150, 116, 70), (90, 66, 44), (230, 190, 80), (60, 50, 40)


def roc():
    T = Tex(128, 64, 9101)
    def feather(x, y):                                                   # 비늘처럼 겹친 깃: 줄마다 끝이 조금 짙다
        j = int(vnoise(x, 0, 2.0, 9102) * 2)
        c = soft(SAND_F, x, y, 7, 4.0, 9103)
        return ptone(c, -16) if (y + j) % 3 == 2 else c
    paint(T, 0, 0, 8, 8, 16, lambda k, x, y, w, h: mix(feather(x, y), (236, 220, 190), 0.4) if k == "bottom" else feather(x, y))

    def head(k, x, y, w, h):
        if k in ("west", "east") and y == 1 and x in (1, 4): return (250, 200, 40)      # 매서운 눈
        return mix(feather(x, y), (240, 230, 210), 0.3)
    paint(T, 80, 0, 5, 5, 6, head)
    paint(T, 102, 0, 3, 3, 5, lambda k, x, y, w, h: soft(BEAK, x, y, 6, 2.0, 9105))

    def wing(k, x, y, w, h, outer=False):
        if k in ("top", "bottom"):
            if outer and x < 4: return soft(mix(WING_TIP, (70, 50, 34), x / 4), x, y, 6, 3.0, 9104)   # 짙은 날개 끝
            return feather(x, y)
        return SAND_FD
    paint(T, 0, 24, 14, 1, 10, wing)
    paint(T, 0, 35, 14, 1, 9, lambda k, x, y, w, h: wing(k, x, y, w, h, True))
    paint(T, 48, 0, 8, 1, 8, lambda k, x, y, w, h: (WING_TIP if y > 5 else feather(x, y)) if k in ("top", "bottom") else SAND_FD)
    paint(T, 48, 24, 2, 6, 2, lambda k, x, y, w, h: (200, 170, 90))
    paint(T, 56, 24, 3, 1, 4, lambda k, x, y, w, h: TALON if (k == "north" or y == 0) else (200, 170, 90))
    save(T, "roc")


# ------------------------------------------------------------------ 모켈레음벰베
HIDE, HIDE_D, BELLY = (104, 106, 92), (74, 76, 66), (150, 146, 120)


def mokele():
    T = Tex(128, 64, 9102)
    hide = lambda x, y: HIDE if (x * 3 + y * 5) % 9 else HIDE_D
    paint(T, 0, 0, 12, 11, 18, lambda k, x, y, w, h: BELLY if k == "bottom" else ((60, 90, 60) if (k == "top" and (x + y) % 7 == 0) else hide(x, y)))   # 등에 낀 물풀
    paint(T, 0, 29, 4, 8, 4, lambda k, x, y, w, h: (54, 50, 44) if y >= 7 else hide(x, y))
    paint(T, 16, 29, 4, 8, 4, lambda k, x, y, w, h: BELLY if k == "north" else hide(x, y))

    def head(k, x, y, w, h):
        if k in ("west", "east") and y == 1 and x == 1: return (30, 26, 20)
        if k == "north" and y == 3: return (60, 50, 44)
        return hide(x, y)
    paint(T, 32, 29, 4, 4, 6, head)
    paint(T, 60, 0, 5, 4, 8, lambda k, x, y, w, h: BELLY if k == "bottom" else hide(x, y))
    save(T, "mokele_mbembe")


# ------------------------------------------------------------------ 바실리스크
SCALE, SCALE_D, GOLD, GOLD_D = (78, 98, 52), (48, 64, 34), (232, 196, 60), (176, 128, 30)


def basilisk():
    T = Tex(64, 64, 9103)
    scale = lambda x, y: SCALE_D if (x + (y // 2) * 2) % 4 == 0 else SCALE

    def head(k, x, y, w, h):
        if k == "north":
            if y == 1 and x in (1, 4): return (250, 60, 40)                               # 핏빛 눈
            if y == 1 and x in (0, 5): return (30, 20, 16)
            if y == 4 and 1 <= x <= 4: return (40, 20, 20)
        if k == "bottom": return (176, 170, 120)
        return scale(x, y)
    paint(T, 0, 0, 6, 5, 7, head)
    paint(T, 26, 0, 1, 3, 1, lambda k, x, y, w, h: GOLD if y else (255, 230, 120))          # 왕관 볏
    paint(T, 0, 12, 5, 5, 6, lambda k, x, y, w, h: (176, 170, 120) if k == "bottom" else scale(x, y))
    paint(T, 22, 12, 4, 4, 6, lambda k, x, y, w, h: (196, 186, 130) if k == "north" else scale(x, y))
    save(T, "basilisk")


# ------------------------------------------------------------------ 코카트리스
PLUME, PLUME_D, COMB, SCALE_C, MEMB = (210, 180, 120), (160, 120, 70), (200, 40, 40), (90, 110, 80), (110, 70, 60)


def cockatrice():
    T = Tex(64, 64, 9104)

    def body(k, x, y, w, h):
        if k == "bottom" or y >= h - 2: return SCALE_C if (x + y) % 2 else (60, 80, 56)       # 아래는 비늘
        return PLUME if (x * 2 + y) % 5 else PLUME_D
    paint(T, 0, 0, 6, 7, 8, body)

    def head(k, x, y, w, h):
        if k in ("west", "east") and y == 1 and x in (1, 2): return (250, 230, 60) if x == 1 else (20, 16, 10)
        return PLUME if (x + y) % 3 else (230, 210, 160)
    paint(T, 28, 0, 4, 6, 4, head)
    paint(T, 44, 0, 2, 2, 3, lambda k, x, y, w, h: (220, 180, 60))
    paint(T, 44, 5, 1, 3, 4, lambda k, x, y, w, h: COMB if (x + y) % 3 else (160, 20, 20))
    paint(T, 54, 0, 1, 2, 1, lambda k, x, y, w, h: COMB)
    paint(T, 0, 15, 8, 1, 7, lambda k, x, y, w, h: ((50, 30, 26) if x % 3 == 0 else MEMB) if k in ("top", "bottom") else (50, 30, 26))
    paint(T, 30, 15, 2, 7, 2, lambda k, x, y, w, h: (220, 180, 60) if y < 6 else (60, 50, 30))
    paint(T, 38, 15, 2, 2, 6, lambda k, x, y, w, h: SCALE_C if (x + y) % 3 else (60, 80, 56))
    paint(T, 54, 15, 3, 1, 2, lambda k, x, y, w, h: (40, 30, 26))
    save(T, "cockatrice")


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
    save_item("roc_feather", blob(9201, lambda x, y: ((240, 230, 210) if abs(x - y) == 0 else (SAND_F if (x + y) % 3 else SAND_FD)) if abs(x - y) <= 2 - (x + y < 6) and 1 <= x <= 14 and 1 <= y <= 14 else None))
    save_item("mokele_mbembe_hide", blob(9202, lambda x, y: (HIDE if (x * 3 + y * 5) % 9 else HIDE_D) if 2 <= x <= 13 and 3 <= y <= 12 and not (y in (3, 12) and x in (2, 13)) else None))
    save_item("basilisk_crest", blob(9203, lambda x, y: (GOLD if (x + y) % 3 else GOLD_D) if (y >= 9 and 2 <= x <= 13 and y <= 12) or (y >= 3 and y < 9 and x in (3, 5, 8, 10, 12) and y >= 3 + abs(x - 8) // 2) else ((250, 60, 40) if (x, y) == (8, 10) else None), (100, 70, 20)))
    save_item("cockatrice_comb", blob(9204, lambda x, y: (COMB if (x + y) % 3 else (160, 20, 20)) if (y >= 8 and 3 <= x <= 12 and y <= 12) or (4 <= y < 8 and x in (4, 5, 7, 8, 10, 11) and y >= 8 - (x % 3 + 2)) else None))
    for name, base, dark, spot in (("roc", SAND_F, WING_TIP, BEAK), ("mokele_mbembe", HIDE, HIDE_D, BELLY),
                                   ("basilisk", SCALE, SCALE_D, GOLD), ("cockatrice", PLUME, SCALE_C, COMB)):
        save_item(f"{name}_spawn_egg", egg(name, base, dark, spot))


def data():
    def drop(item, lo, hi, loot_lo=0, loot_hi=1):
        return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": loot_lo, "max": loot_hi}}]}]}

    def loot(name, pools):
        wjson(os.path.join(D, "loot_table", "entities", f"{name}.json"), {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{name}"})
    loot("roc", [drop(f"{NS}:roc_feather", 1, 3), drop("minecraft:feather", 4, 8)])
    loot("mokele_mbembe", [drop(f"{NS}:mokele_mbembe_hide", 1, 3), drop("minecraft:leather", 3, 6)])
    loot("basilisk", [drop(f"{NS}:basilisk_crest", 1, 1, 0, 0), drop("minecraft:spider_eye", 1, 3)])
    loot("cockatrice", [drop(f"{NS}:cockatrice_comb", 1, 1, 0, 0), drop("minecraft:feather", 2, 4), drop("minecraft:egg", 0, 1, 0, 0)])

    sp = os.path.join(A, "sounds.json")
    snd = json.load(open(sp, encoding="utf-8"))
    def ev(key, files, dist, sub):
        snd[key] = {"subtitle": f"subtitles.{NS}.{sub}", "sounds": [{"name": f"{NS}:{f}", "attenuation_distance": dist} for f in files]}
    ev("entity.roc.screech", ["beast/roc_screech1", "beast/roc_screech2"], 96, "roc.screech")
    ev("entity.mokele_mbembe.bellow", ["beast/mokele_bellow1", "beast/mokele_bellow2"], 48, "mokele_mbembe.bellow")
    ev("entity.basilisk.hiss", ["beast/basilisk_hiss1", "beast/basilisk_hiss2"], 24, "basilisk.hiss")
    ev("entity.cockatrice.screech", ["beast/cockatrice_screech1", "beast/cockatrice_screech2"], 32, "cockatrice.screech")
    wjson(sp, snd)


LANG_KO = {
    "entity.animalfolklore.roc": "로크", "entity.animalfolklore.mokele_mbembe": "모켈레음벰베",
    "entity.animalfolklore.basilisk": "바실리스크", "entity.animalfolklore.cockatrice": "코카트리스",
    "item.animalfolklore.roc_spawn_egg": "로크 생성 알", "item.animalfolklore.mokele_mbembe_spawn_egg": "모켈레음벰베 생성 알",
    "item.animalfolklore.basilisk_spawn_egg": "바실리스크 생성 알", "item.animalfolklore.cockatrice_spawn_egg": "코카트리스 생성 알",
    "item.animalfolklore.roc_feather": "로크의 깃털", "tooltip.animalfolklore.roc_feather.0": "사람 키보다 긴 모랫빛 깃털",
    "item.animalfolklore.mokele_mbembe_hide": "모켈레음벰베의 가죽", "tooltip.animalfolklore.mokele_mbembe_hide.0": "강물을 멈추게 하는 짐승의 두껍고 질긴 가죽",
    "item.animalfolklore.basilisk_crest": "바실리스크의 왕관 볏", "tooltip.animalfolklore.basilisk_crest.0": "뱀의 왕이 썼던 금빛 볏. 아직도 눈빛이 서려 있다",
    "item.animalfolklore.cockatrice_comb": "코카트리스의 볏", "tooltip.animalfolklore.cockatrice_comb.0": "만지면 손끝이 굳는 듯 저릿한 붉은 볏",
    "message.animalfolklore.roc.grab": "로크가 발톱으로 움켜쥐고 날아오른다! (두 번 때리면 놓친다)",
    "message.animalfolklore.roc.free": "로크가 발톱을 놓쳤다!",
    "message.animalfolklore.mokele_mbembe.capsize": "모켈레음벰베가 배를 뒤집었다!",
    "message.animalfolklore.basilisk.gaze": "바실리스크의 눈과 마주쳤다…!",
    "message.animalfolklore.basilisk.reflect": "방패에 되비친 제 눈빛에 바실리스크가 쓰러진다!",
    "message.animalfolklore.cockatrice.stone": "코카트리스에게 쪼인 곳부터 몸이 굳는다!",
    "subtitles.animalfolklore.roc.screech": "로크가 하늘에서 외침",
    "subtitles.animalfolklore.mokele_mbembe.bellow": "모켈레음벰베가 울부짖음",
    "subtitles.animalfolklore.basilisk.hiss": "바실리스크가 쉿쉿거림",
    "subtitles.animalfolklore.cockatrice.screech": "코카트리스가 꽥 울음",
}
LANG_EN = {
    "entity.animalfolklore.roc": "Roc", "entity.animalfolklore.mokele_mbembe": "Mokele-mbembe",
    "entity.animalfolklore.basilisk": "Basilisk", "entity.animalfolklore.cockatrice": "Cockatrice",
    "item.animalfolklore.roc_spawn_egg": "Roc Spawn Egg", "item.animalfolklore.mokele_mbembe_spawn_egg": "Mokele-mbembe Spawn Egg",
    "item.animalfolklore.basilisk_spawn_egg": "Basilisk Spawn Egg", "item.animalfolklore.cockatrice_spawn_egg": "Cockatrice Spawn Egg",
    "item.animalfolklore.roc_feather": "Roc Feather", "tooltip.animalfolklore.roc_feather.0": "A sand-colored feather longer than a man is tall",
    "item.animalfolklore.mokele_mbembe_hide": "Mokele-mbembe Hide", "tooltip.animalfolklore.mokele_mbembe_hide.0": "Thick, tough hide of the one who stops the rivers",
    "item.animalfolklore.basilisk_crest": "Basilisk Crown Crest", "tooltip.animalfolklore.basilisk_crest.0": "The golden crest of the king of serpents. Its glare still lingers",
    "item.animalfolklore.cockatrice_comb": "Cockatrice Comb", "tooltip.animalfolklore.cockatrice_comb.0": "A red comb that numbs your fingertips like stone",
    "message.animalfolklore.roc.grab": "The roc seizes you and takes off! (hit it twice to break free)",
    "message.animalfolklore.roc.free": "The roc loses its grip!",
    "message.animalfolklore.mokele_mbembe.capsize": "Mokele-mbembe capsizes your boat!",
    "message.animalfolklore.basilisk.gaze": "You met the basilisk's eyes...!",
    "message.animalfolklore.basilisk.reflect": "Its own glare, reflected by your shield, fells the basilisk!",
    "message.animalfolklore.cockatrice.stone": "Where the cockatrice pecked, you start turning to stone!",
    "subtitles.animalfolklore.roc.screech": "Roc screeches overhead",
    "subtitles.animalfolklore.mokele_mbembe.bellow": "Mokele-mbembe bellows",
    "subtitles.animalfolklore.basilisk.hiss": "Basilisk hisses",
    "subtitles.animalfolklore.cockatrice.screech": "Cockatrice shrieks",
}


def lang():
    for code, d in (("ko_kr", LANG_KO), ("en_us", LANG_EN)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update(d)
        wjson(p, cur)


if __name__ == "__main__":
    roc(); mokele(); basilisk(); cockatrice()
    items(); data(); lang()
