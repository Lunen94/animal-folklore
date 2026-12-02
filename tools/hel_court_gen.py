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


def ganglot():
    T = Tex(64, 64, 9801)
    skin, dress, scarf = (150, 150, 158), (70, 60, 84), (110, 100, 120)
    humanoid(T, skin, eyes((60, 200, 220), 3, mouth=(50, 40, 50)), (60, 60, 66), dress, tone(dress, -14), dress, skin, dress, (40, 36, 40))
    fill(T, 0, 32, 9, 5, 9, scarf)
    paint(T, 0, 46, 9, 12, 5, lambda k, x, y, w, h: (120, 110, 130) if k == "north" and 1 <= x <= 7 and 1 <= y <= 8 else noise(dress, x, y, 3, -14))   # 앞치마
    save(T, "ganglot")


def ganglati():
    T = Tex(64, 64, 9802)
    skin, coat, hood = (150, 150, 158), (66, 72, 64), (54, 58, 52)
    humanoid(T, skin, eyes((60, 200, 220), 3), None, coat, tone(coat, -14), coat, skin, (50, 46, 40), (36, 32, 30), belt=(90, 70, 40))
    fill(T, 0, 32, 9, 9, 9, hood)
    fill(T, 36, 32, 6, 7, 1, (170, 170, 176), 3, -24)
    save(T, "ganglati")


def hrymr():
    T = Tex(64, 64, 9803)
    skin, mail, cloak = (170, 150, 140), (120, 124, 130), (100, 40, 36)
    humanoid(T, skin, eyes((200, 60, 40), 3, mouth=(60, 30, 30)), (90, 70, 50), mail, tone(mail, -20), cloak, skin, (70, 60, 50), (50, 40, 34), belt=(140, 110, 60))
    fill(T, 0, 32, 9, 4, 9, (110, 112, 118), 3, -24)
    fill(T, 36, 32, 1, 4, 1, (150, 150, 156))
    # 둥근 방패: 붉은 바탕에 쇠 테두리와 가운데 돌기
    def shield(k, x, y, w, h):
        if k not in ("north", "south"): return (90, 70, 50)
        cx, cy = (w - 1) / 2, (h - 1) / 2
        d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
        if d < 1.6: return (190, 190, 196)
        if d > 5.2: return (130, 130, 136)
        return (150, 40, 36) if (x + y) % 5 else (120, 30, 30)
    paint(T, 0, 45, 12, 12, 1, shield)
    fill(T, 40, 32, 1, 3, 1, (80, 60, 40))
    fill(T, 44, 32, 2, 12, 1, (200, 204, 210), 3, -30)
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
