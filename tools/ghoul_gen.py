# 구울 (아랍 설화의 사막 식시귀): 텍스처(하이에나 둔갑 + 정체) + 아이템 + 루트테이블 + 스폰 + 번역 + sounds.json
# 실행: python3 tools/ghoul_gen.py  (저장소 루트에서). 소리는 tools/ghoul_sounds.py
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, mix, wjson, save_item, outline, egg
from sea_mobs_gen import paint

# 하이에나: 모래빛 바탕에 짙은 갈색 점, 검은 주둥이
SAND, SAND_D, SPOT, MANE, MUZZLE = (196, 160, 110), (168, 132, 88), (92, 64, 40), (100, 72, 44), (54, 42, 34)
# 구울: 잿빛 살갗, 드러난 갈비뼈, 노랗게 빛나는 눈, 검은 손톱, 누런 허리 천
SKIN, SKIN_D, RIB, EYE, SOCKET = (150, 142, 124), (112, 104, 90), (186, 178, 160), (246, 222, 80), (40, 34, 30)
CLAW, CLOTH, CLOTH_D, MOUTH, TOOTH = (34, 30, 28), (168, 148, 108), (118, 100, 70), (90, 24, 24), (236, 230, 210)


def spotted(x, y, seed=0):
    """하이에나 점박이 무늬."""
    return SPOT if ((x * 7 + y * 11 + seed) % 13 == 0 or (x * 5 + y * 3 + seed) % 17 == 0) else (SAND if (x + y) % 5 else SAND_D)


def texture():
    T = Tex(128, 64, 9401)

    # ---------------- 구울 (왼쪽 절반) ----------------
    def torso(k, x, y, w, h):
        if k == "north" and 2 <= y <= 8 and y % 2 == 0 and 1 <= x <= 6: return RIB if x not in (3, 4) else SKIN_D   # 갈비뼈
        if k == "south" and 1 <= y <= 10 and x in (3, 4): return RIB if y % 2 else SKIN_D                           # 등뼈 마디
        return SKIN if (x * 3 + y) % 7 else SKIN_D
    paint(T, 0, 0, 8, 12, 4, torso)

    def head(k, x, y, w, h):
        if k == "north":
            if y in (1, 2, 3) and x in (0, 1, 2, 3, 4, 5) and x not in (2, 3):
                if y == 2 and x in (1, 4): return EYE                                  # 빛나는 눈
                return SOCKET                                                          # 움푹 꺼진 눈두덩
            if y == 5: return SKIN_D
        if k == "top" and (x * 5 + y * 3) % 7 == 0: return (70, 62, 54)                 # 듬성듬성한 머리털
        return SKIN if (x + y * 2) % 5 else SKIN_D
    paint(T, 24, 0, 6, 6, 6, head)

    def snout(k, x, y, w, h):
        if k == "north": return TOOTH if (y == 1 and x % 2 == 0) else (MOUTH if y == 1 else SKIN_D)
        if k == "bottom": return MOUTH
        if k in ("west", "east") and y == 1: return TOOTH if x % 2 else MOUTH            # 귀까지 찢어진 입
        if k == "top" and y == 0 and x in (1, 2): return SOCKET                            # 콧구멍
        return SKIN
    paint(T, 48, 0, 4, 2, 3, snout)
    paint(T, 48, 6, 1, 3, 2, lambda k, x, y, w, h: SKIN_D if y == 0 else SKIN)            # 뾰족한 귀
    paint(T, 0, 16, 2, 15, 2, lambda k, x, y, w, h: (SKIN_D if y in (6, 7) else SKIN if (x + y) % 4 else SKIN_D))   # 긴 팔 (팔꿈치 마디)
    paint(T, 8, 16, 3, 12, 3, lambda k, x, y, w, h: (SKIN_D if y in (5, 6) or y >= 11 else SKIN if (x + y) % 3 else SKIN_D))
    paint(T, 20, 16, 2, 3, 1, lambda k, x, y, w, h: CLAW if y else SKIN_D)                 # 검은 손톱

    def cloth(k, x, y, w, h):
        if k in ("top",): return None
        if k == "bottom": return None
        if y == h - 1 and (x * 3) % 4 == 0: return None                                    # 너덜너덜 해진 끝단
        return CLOTH if (x + y) % 3 else CLOTH_D
    paint(T, 26, 16, 9, 4, 5, cloth)

    # ---------------- 하이에나 (오른쪽 절반, x 64~) ----------------
    def hbody(k, x, y, w, h):
        if k == "bottom": return mix(SAND, (230, 210, 170), 0.4)
        if k == "top" and abs(x - 2.5) < 1: return MANE
        return spotted(x, y, {"north": 1, "south": 2, "west": 3, "east": 4, "top": 5}.get(k, 0))
    paint(T, 64, 0, 6, 7, 13, hbody)
    paint(T, 102, 0, 1, 2, 9, lambda k, x, y, w, h: MANE if (x + y) % 3 else (70, 50, 30))

    def hhead(k, x, y, w, h):
        if k == "north" and y == 1 and x in (0, 4): return (226, 190, 60)                 # 노란 눈
        if k == "north" and y == 1 and x in (1, 3): return MUZZLE
        if k in ("west", "east") and y >= 3: return mix(SAND, MUZZLE, 0.3)
        return spotted(x, y, 7)
    paint(T, 64, 20, 5, 5, 4, hhead)

    def hsnout(k, x, y, w, h):
        if k == "north" and y == 0 and x == 1: return (20, 16, 14)                        # 코
        if k == "north" and y == 2: return MOUTH if x != 1 else MUZZLE
        return MUZZLE if (x + y) % 3 else (40, 30, 24)
    paint(T, 82, 20, 3, 3, 3, hsnout)
    paint(T, 94, 20, 2, 2, 1, lambda k, x, y, w, h: (MUZZLE if k == "north" else SAND_D))
    paint(T, 64, 30, 2, 9, 2, lambda k, x, y, w, h: (MUZZLE if y >= 8 else spotted(x, y, 9)))
    paint(T, 72, 30, 2, 8, 2, lambda k, x, y, w, h: (MUZZLE if y >= 7 else spotted(x, y, 11)))
    paint(T, 80, 30, 2, 6, 2, lambda k, x, y, w, h: ((24, 20, 18) if y >= 4 else MANE))  # 꼬리 끝은 검다
    T.img.save(os.path.join(A, "textures", "entity", "ghoul.png"))


def items():
    T = Tex(16, 16, 9402)                          # 구울의 얼룩 가죽: 점박이 하이에나 가죽 한 장
    for x in range(16):
        for y in range(16):
            dx, dy = (x - 7.5) / 6.8, (y - 8) / 6.2
            ragged = 0.12 * math.sin(x * 1.7) + 0.1 * math.cos(y * 2.3)
            if dx * dx + dy * dy <= 1 + ragged and not (y in (1, 14) and x in (3, 12)):
                c = SPOT if ((x * 5 + y * 7) % 11 == 0 or (x * 3 + y * 5) % 13 == 0) else (SAND if (x + y) % 4 else SAND_D)
                if abs(x - 7.5) < 0.6: c = MANE
                T.px(x, y, c, 4)
    for (x, y) in ((1, 4), (14, 4), (1, 11), (14, 11)):                                        # 네 다리 자리 가죽 끝
        T.px(x, y, SAND_D, 3)
    outline(T, (60, 40, 24))
    save_item("ghoul_hide", T.img)
    save_item("ghoul_spawn_egg", egg("ghoul", SAND, SKIN_D, SPOT))


def data():
    def drop(item, lo, hi, loot_lo=0, loot_hi=1):
        return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": loot_lo, "max": loot_hi}}]}]}
    wjson(os.path.join(D, "loot_table", "entities", "ghoul.json"), {"type": "minecraft:entity", "pools": [
        drop(f"{NS}:ghoul_hide", 0, 1), drop("minecraft:rotten_flesh", 0, 2), drop("minecraft:bone", 0, 1, 0, 0)],
        "random_sequence": f"{NS}:entities/ghoul"})
    wjson(os.path.join(D, "neoforge", "biome_modifier", "add_ghoul_spawns.json"), {
        "type": "neoforge:add_spawns", "biomes": ["minecraft:desert"],
        "spawners": {"type": f"{NS}:ghoul", "weight": 25, "minCount": 2, "maxCount": 3}})

    sp = os.path.join(A, "sounds.json")
    snd = json.load(open(sp, encoding="utf-8"))
    def ev(key, files, dist, sub):
        snd[key] = {"subtitle": f"subtitles.{NS}.{sub}", "sounds": [{"name": f"{NS}:{f}", "attenuation_distance": dist} for f in files]}
    ev("entity.ghoul.laugh", ["ghoul/laugh1", "ghoul/laugh2", "ghoul/laugh3"], 32, "ghoul.laugh")
    ev("entity.ghoul.shriek", ["ghoul/shriek"], 32, "ghoul.shriek")
    ev("entity.ghoul.growl", ["ghoul/growl1", "ghoul/growl2"], 16, "ghoul.growl")
    wjson(sp, snd)


LANG_KO = {
    "entity.animalfolklore.ghoul": "구울",
    "item.animalfolklore.ghoul_spawn_egg": "구울 생성 알",
    "item.animalfolklore.ghoul_hide": "구울의 얼룩 가죽",
    "tooltip.animalfolklore.ghoul_hide.0": "구울이 둔갑할 때 뒤집어쓰던 점박이 하이에나 가죽. 아직 모래 냄새가 난다",
    "message.animalfolklore.ghoul.down": "구울이 쓰러졌다… 한 번 더 치면 다시 일어난다던데",
    "message.animalfolklore.ghoul.rise": "두 번째 일격에 구울이 되살아났다!",
    "subtitles.animalfolklore.ghoul.laugh": "하이에나가 낄낄 웃음",
    "subtitles.animalfolklore.ghoul.shriek": "구울이 비명을 지름",
    "subtitles.animalfolklore.ghoul.growl": "구울이 그르렁거림",
}
LANG_EN = {
    "entity.animalfolklore.ghoul": "Ghoul",
    "item.animalfolklore.ghoul_spawn_egg": "Ghoul Spawn Egg",
    "item.animalfolklore.ghoul_hide": "Ghoul's Spotted Hide",
    "tooltip.animalfolklore.ghoul_hide.0": "The spotted hyena skin a ghoul wears to hide. Still smells of sand",
    "message.animalfolklore.ghoul.down": "The ghoul falls... they say a second blow brings it back",
    "message.animalfolklore.ghoul.rise": "The second blow revived the ghoul!",
    "subtitles.animalfolklore.ghoul.laugh": "Hyena giggles",
    "subtitles.animalfolklore.ghoul.shriek": "Ghoul shrieks",
    "subtitles.animalfolklore.ghoul.growl": "Ghoul growls",
}


def lang():
    for code, d in (("ko_kr", LANG_KO), ("en_us", LANG_EN)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update(d)
        wjson(p, cur)


if __name__ == "__main__":
    texture(); items(); data(); lang()
