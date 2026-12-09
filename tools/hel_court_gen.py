# 헬의 일행: 강글로트·강글라티(하녀·하인), 헬의 망자 전사, 흐림(방패 거인), 모드구드(걀라르브루의 수문장), 헬의 악마
# 텍스처(사람꼴 UV는 wfolk/client/WHumanoidModel.java) + 생성 알 + 루트 + 번역.  실행: python3 tools/hel_court_gen.py
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, wjson, save_item, egg
from sea_mobs_gen import paint
from kfolk_gen import tone
from wfolk_gen import humanoid, eyes, noise, save


def fill(T, u, v, w, h, d, c, k=4, dd=-16):
    paint(T, u, v, w, h, d, lambda kk, x, y, ww, hh: noise(c, x, y, k, dd))


def toga(T, skin, face, hair, seed, robe_h, sandal, hair_long):
    """민무늬 흰 토가: 몸통·치마·어깨 자락 모두 흰 천 (주름은 옅은 음영만), 팔은 어깨 아래 맨살."""
    from pattern_lib import soft
    white = (234, 232, 224)
    cloth = lambda x, y, s: soft(white, x, y, 5, 4.0, seed + s)
    humanoid(T, skin, face, hair, white, white, white, skin, skin, sandal)
    paint(T, 16, 16, 8, 12, 4, lambda k, x, y, w, h: cloth(x, y, 1))
    paint(T, 40, 16, 4, 12, 4, lambda k, x, y, w, h: cloth(x, y, 2) if (y < 3 and k != "bottom") else skin)        # 짧은 소매, 맨팔
    paint(T, 0, 16, 4, 12, 4, lambda k, x, y, w, h: sandal if (y >= 11 or k == "bottom") else skin)               # 맨다리에 가죽신
    paint(T, 0, 46, 9, robe_h, 5, lambda k, x, y, w, h: None if k == "bottom" else cloth(x, y, 3))
    paint(T, 28, 46, 3, 13, 5, lambda k, x, y, w, h: cloth(x, y, 4) if k != "bottom" else None)
    if hair_long:
        paint(T, 0, 32, 9, 2, 9, lambda k, x, y, w, h: None if k == "bottom" else soft(hair, x, y, 6, 3.0, seed + 5))
        paint(T, 36, 32, 9, 14, 2, lambda k, x, y, w, h: soft(hair, x, y, 6, 3.0, seed + 6))


def ganglot():
    """헬의 하녀: 긴 머리 여인, 땅까지 내려오는 민무늬 흰 토가."""
    T = Tex(64, 64, 9801)
    skin, hair = (214, 202, 190), (74, 56, 44)
    toga(T, skin, eyes((40, 34, 32), 3, mouth=(150, 96, 92)), hair, 9801, 12, (120, 92, 62), True)
    save(T, "ganglot")


def ganglati():
    """헬의 하인: 짧은 머리 사내, 무릎까지 오는 민무늬 흰 토가."""
    T = Tex(64, 64, 9802)
    skin, hair = (206, 192, 178), (58, 46, 38)
    toga(T, skin, eyes((40, 34, 32), 3, mouth=(130, 90, 84)), hair, 9802, 7, (120, 92, 62), False)
    save(T, "ganglati")


def hrymr():
    """서리 거인 선봉장: 잿빛 푸른 살갗, 서리 낀 흰 수염, 리벳 박힌 판금 중갑, 얼음 가시, 흰 털 목도리, 두꺼운 쇠테 방패 둘."""
    from pattern_lib import soft, shade, vnoise, mix as pmix, tone as ptone
    T = Tex(64, 64, 9803)
    skin, plate, plate_d, fur, ice = (146, 166, 176), (104, 116, 128), (64, 72, 84), (226, 230, 234), (176, 220, 238)
    beard = (220, 228, 234)
    def face(x, y):
        if y == 3 and x in (1, 2, 5, 6): return (150, 240, 255) if x in (2, 5) else (30, 40, 50)   # 서리빛 눈
        if y == 2 and x in (1, 2, 5, 6): return (200, 210, 216)                                   # 흰 눈썹
        if y >= 5 and 1 <= x <= 6: return beard if not (y == 5 and x in (3, 4)) else (60, 40, 40)  # 흰 수염, 입
        return None
    humanoid(T, skin, face, beard, plate, plate_d, plate, skin, plate_d, (50, 56, 64), belt=(90, 70, 50))
    def armor(k, x, y, w, h, s):
        c = shade(plate, plate_d, k, y, h, 9810 + s, x, 5)
        if y % 4 == 0: c = ptone(c, -18)                                   # 판금 이음매
        if y % 4 == 1 and x % 3 == 1: c = (170, 176, 184)                  # 리벳
        if vnoise(x, y, 2.0, 9811 + s) > 0.82: c = pmix(c, ice, 0.5)       # 서리
        return c
    paint(T, 16, 16, 8, 12, 4, lambda k, x, y, w, h: (90, 70, 50) if y == 9 and k not in ("top", "bottom") else armor(k, x, y, w, h, 0))
    paint(T, 40, 16, 4, 12, 4, lambda k, x, y, w, h: skin if y >= 10 else armor(k, x, y, w, h, 1))
    paint(T, 0, 16, 4, 12, 4, lambda k, x, y, w, h: (50, 56, 64) if y >= 10 else armor(k, x, y, w, h, 2))
    paint(T, 0, 32, 9, 2, 9, lambda k, x, y, w, h: armor(k, x, y, w, h, 3))                     # 투구
    paint(T, 36, 32, 1, 4, 1, lambda k, x, y, w, h: (170, 176, 184))
    paint(T, 40, 32, 6, 4, 6, lambda k, x, y, w, h: armor(k, x, y, w, h, 4))                    # 어깨갑
    paint(T, 24, 45, 2, 5, 2, lambda k, x, y, w, h: pmix(ice, (240, 252, 255), 1 - y / max(1, h - 1)))   # 얼음 가시
    paint(T, 32, 45, 10, 2, 6, lambda k, x, y, w, h: ptone(fur, (vnoise(x, y, 1.3, 9812) - 0.5) * 26))   # 털 목도리
    paint(T, 24, 53, 9, 4, 5, lambda k, x, y, w, h: None if k == "bottom" else armor(k, x, y + 1, w, h, 5))   # 판금 치마
    def shield(k, x, y, w, h):
        if k in ("west", "east", "top", "bottom"): return (70, 76, 86)                      # 쇠테 두께
        cx, cy = (w - 1) / 2, (h - 1) / 2
        if x in (0, w - 1) or y in (0, h - 1): return (150, 156, 166)                        # 쇠 테두리
        if abs(x - cx) < 1.2 and abs(y - cy) < 1.2: return (200, 206, 214)                   # 가운데 돌기
        if abs(x - cx) < 0.6 or abs(y - cy) < 0.6: return (120, 126, 136)                    # 십자 덧쇠
        c = soft((70, 96, 120), x, y, 6, 3.0, 9813)                                          # 서리 낀 검푸른 판
        if vnoise(x, y, 2.0, 9814) > 0.78: c = pmix(c, ice, 0.55)
        return c
    paint(T, 0, 45, 10, 14, 2, shield)
    save(T, "hrymr")


def modgudr():
    T = Tex(64, 64, 9804)
    skin, hide, hair = (176, 150, 132), (96, 70, 50), (200, 200, 196)
    humanoid(T, skin, eyes((220, 50, 40), 3, mouth=(80, 30, 30)), hair, hide, tone(hide, -14), skin, skin, hide, (60, 44, 32), belt=(70, 50, 30))
    fill(T, 0, 32, 9, 14, 7, hair, 3, -30)                 # 헝클어진 흰 머리
    # 수염 도끼 (바이킹 도끼): 나무 자루에 가죽 감개, 쇠 소켓, 아래로 늘어진 날
    paint(T, 32, 32, 1, 14, 1, lambda k, x, y, w, h: (70, 52, 40) if y >= 10 else (120, 82, 48) if (y % 5) else (104, 70, 40))
    paint(T, 36, 32, 2, 3, 2, lambda k, x, y, w, h: (70, 72, 80) if y != 1 else (150, 120, 60))
    def blade(k, x, y, w, h):
        if k not in ("west", "east"): return None                   # 두께 쪽은 비운다 (네모 테두리 방지)
        t = (w - 1 - x) if k == "east" else x                        # 소켓에서 떨어진 칸 수 (서쪽 면은 오른쪽 끝, 동쪽 면은 왼쪽 끝이 날 끝)
        top, bot = 2.0 - t * 0.45, 3.2 + t * 0.75                    # 위는 곧고 아래로 수염처럼 늘어진다
        if y < top or y > bot: return None
        if t >= w - 1.2: return (226, 230, 236)                      # 벼린 날 끝
        return (150, 156, 166) if (y - top) > 0.6 else (110, 114, 124)
    paint(T, 44, 32, 1, 7, 6, blade)
    fill(T, 32, 48, 9, 6, 5, (110, 84, 60))
    save(T, "modgudr")


def hel_demon():
    T = Tex(64, 64, 9805)
    red, dark = (150, 30, 26), (80, 16, 14)
    humanoid(T, red, eyes((255, 220, 60), 3, mouth=(30, 10, 10)), None, red, dark, red, dark, dark, (30, 20, 20))
    fill(T, 0, 32, 2, 4, 2, (40, 30, 30))
    paint(T, 32, 32, 12, 10, 1, lambda k, x, y, w, h: (60, 14, 12) if (x * 2 + y) % 6 else (110, 26, 22))
    fill(T, 8, 32, 1, 1, 9, red)
    fill(T, 20, 52, 3, 1, 2, dark)
    fill(T, 0, 42, 1, 16, 1, (40, 36, 36))
    fill(T, 4, 42, 5, 1, 1, (90, 90, 96))
    save(T, "hel_demon")


def hel_warrior():
    T = Tex(64, 64, 9806)
    flesh, bone, rag = (110, 120, 128), (210, 214, 220), (70, 66, 60)
    def face(x, y):
        if y == 3 and x in (2, 5): return (40, 200, 220)
        if y == 6 and 2 <= x <= 5: return (30, 26, 30)
        return bone if x >= 4 and (x + y) % 3 else None
    humanoid(T, flesh, face, None, rag, tone(rag, -14), (90, 92, 96), flesh, rag, bone)
    paint(T, 0, 32, 9, 6, 5, lambda k, x, y, w, h: None if (y >= h - 2 and (x * 3) % 4 == 0) else noise(rag, x, y, 3, -16))
    fill(T, 0, 44, 9, 4, 9, (110, 90, 70), 3, -30)        # 녹슨 투구
    fill(T, 36, 32, 1, 3, 1, (70, 50, 30))
    fill(T, 40, 32, 2, 10, 1, (150, 130, 110), 3, -30)
    save(T, "hel_warrior")


LANG = {
    "entity.animalfolklore.ganglot": ("강글로트", "Ganglöt"),
    "entity.animalfolklore.ganglati": ("강글라티", "Ganglati"),
    "entity.animalfolklore.hel_warrior": ("헬의 망자 전사", "Dead Warrior of Hel"),
    "entity.animalfolklore.hrymr": ("흐림", "Hrymr"),
    "entity.animalfolklore.modgudr": ("모드구드", "Móðguðr"),
    "entity.animalfolklore.hel_demon": ("헬의 악마", "Demon of Hel"),
    "message.animalfolklore.hel.servants": ("헬의 하녀 강글로트와 하인 강글라티가 시중을 들러 나왔다", "Hel's servants Ganglöt and Ganglati come to attend her"),
    "message.animalfolklore.hel.army": ("헬이 라그나로크의 군대를 부른다 — 방패 거인 흐림과 수문장 모드구드!", "Hel calls the army of Ragnarök: shield giant Hrymr and gatekeeper Móðguðr!"),
}
for n in ("ganglot", "ganglati", "hel_warrior", "hrymr", "modgudr", "hel_demon"):
    ko, en = LANG[f"entity.animalfolklore.{n}"]
    LANG[f"item.animalfolklore.{n}_spawn_egg"] = (f"{ko} 생성 알", f"{en} Spawn Egg")


def data():
    def drop(item, lo, hi):
        return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": 0, "max": 1}}]}]}
    def loot(name, pools):
        wjson(os.path.join(D, "loot_table", "entities", f"{name}.json"), {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{name}"})
    loot("ganglot", [drop(f"{NS}:hel_bone", 1, 2), drop("minecraft:string", 1, 3)])
    loot("ganglati", [drop(f"{NS}:hel_bone", 1, 2), drop("minecraft:leather", 1, 2)])
    loot("hel_warrior", [drop(f"{NS}:hel_bone", 1, 2), drop("minecraft:iron_nugget", 1, 4)])
    loot("hrymr", [drop(f"{NS}:hel_bone", 2, 4), drop("minecraft:iron_ingot", 2, 5)])
    loot("modgudr", [drop(f"{NS}:hel_bone", 2, 4), drop("minecraft:gold_ingot", 1, 3)])
    loot("hel_demon", [drop("minecraft:blaze_powder", 0, 1)])
    for name, base, dark, spot in (("ganglot", (70, 60, 84), (150, 150, 158), (60, 200, 220)), ("ganglati", (66, 72, 64), (150, 150, 158), (60, 200, 220)),
                                   ("hel_warrior", (70, 66, 60), (210, 214, 220), (40, 200, 220)), ("hrymr", (120, 124, 130), (150, 40, 36), (190, 190, 196)),
                                   ("modgudr", (96, 70, 50), (200, 200, 196), (220, 50, 40)), ("hel_demon", (150, 30, 26), (80, 16, 14), (255, 220, 60))):
        save_item(f"{name}_spawn_egg", egg(name, base, dark, spot))
    for code, i in (("ko_kr", 0), ("en_us", 1)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update({k: v[i] for k, v in LANG.items()})
        wjson(p, cur)


if __name__ == "__main__":
    ganglot(); ganglati(); hrymr(); modgudr(); hel_demon(); hel_warrior(); data()
