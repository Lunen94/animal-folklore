# 네더 북유럽 라인 (신규 구상 4장): 일반급 3종 텍스처 + 아이템 + 루트테이블 + 스폰 + 번역
# 실행: python3 tools/norse_gen.py  (저장소 루트에서). 사람꼴 UV는 wfolk/client/WHumanoidModel.java (DVERGR·MUSPEL·HEL_DEAD).
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, wjson, save_item, outline, egg
from sea_mobs_gen import paint
from kfolk_gen import tone
from wfolk_gen import humanoid, eyes, noise, save


def dvergr():
    T = Tex(64, 64, 9501)
    skin, tunic, leather = (190, 140, 110), (110, 60, 40), (80, 56, 36)
    humanoid(T, skin, eyes((40, 30, 20), 3), None, tunic, tone(tunic, -20), tunic, skin, leather, (50, 40, 30), belt=(170, 140, 60))
    paint(T, 16, 16, 8, 12, 4, lambda k, x, y, w, h: (60, 54, 50) if k == "north" and 2 <= y <= 9 and 1 <= x <= 6 else None)   # 가죽 앞치마
    paint(T, 0, 32, 8, 8, 1, lambda k, x, y, w, h: None if (k == "north" and y == 0 and x in (2, 5)) else noise((170, 80, 40), x, y, 3, -24))
    paint(T, 18, 32, 9, 2, 9, lambda k, x, y, w, h: noise((120, 120, 130), x, y))
    paint(T, 56, 32, 1, 10, 1, lambda k, x, y, w, h: (110, 80, 50))
    paint(T, 0, 44, 4, 3, 3, lambda k, x, y, w, h: noise((90, 90, 100), x, y))
    save(T, "dvergr")


def muspel():
    T = Tex(64, 64, 9502)
    rock, lava = (60, 30, 24), (255, 140, 30)
    def cracked(c, x, y):
        return lava if (x * 5 + y * 3) % 11 == 0 or (x + y * 2) % 13 == 0 else noise(c, x, y, 4, 12)
    def face(x, y):
        if y == 3 and x in (1, 2, 5, 6): return (255, 230, 120)
        if y == 6 and 2 <= x <= 5: return (255, 180, 60)
        return None
    humanoid(T, rock, face, None, rock, tone(rock, -10), rock, rock, rock, tone(rock, -10))
    for (u, v, w, h, d) in ((0, 0, 8, 8, 8), (16, 16, 8, 12, 4), (40, 16, 4, 12, 4), (0, 16, 4, 12, 4)):
        paint(T, u, v, w, h, d, lambda k, x, y, ww, hh: lava if (x * 5 + y * 3) % 11 == 0 and not (k == "north" and (u, v) == (0, 0) and y in (3, 6)) else None)
    paint(T, 0, 32, 2, 5, 2, lambda k, x, y, w, h: (255, 200, 80) if y == 0 else cracked((90, 40, 30), x, y))
    save(T, "muspel_minion")


def hel_dead():
    T = Tex(64, 64, 9503)
    flesh, bone, rag = (110, 120, 128), (210, 214, 220), (60, 64, 76)
    def face(x, y):
        if x >= 4:                                                                  # 얼굴 반쪽은 해골
            if y == 3 and x == 5: return (40, 200, 220)
            if y in (2, 3, 4) and x in (5, 6): return (20, 20, 26)
            return bone if (x + y) % 3 else tone(bone, -30)
        if y == 3 and x == 2: return (40, 200, 220)
        if y == 6 and x in (2, 3): return (40, 30, 36)
        return None
    humanoid(T, flesh, face, (40, 44, 50), rag, tone(rag, -14), rag, flesh, rag, bone)
    paint(T, 0, 32, 9, 6, 5, lambda k, x, y, w, h: None if (y >= h - 2 and (x * 3) % 4 == 0) else noise(rag, x, y, 3, -16))
    save(T, "hel_dead")


def items():
    def blob(seed, fn, oc=(30, 30, 36)):
        T = Tex(16, 16, seed)
        for x in range(16):
            for y in range(16):
                c = fn(x, y)
                if c: T.px(x, y, c, 4)
        outline(T, oc)
        return T.img
    save_item("dvergr_hammer_shard", blob(9601, lambda x, y: ((110, 110, 120) if (x + y) % 4 else (150, 150, 160)) if (3 <= x <= 12 and 4 <= y <= 10 and x + y < 20) else None))
    save_item("muspel_ember", blob(9602, lambda x, y: ((255, 200, 60) if math.hypot(x - 7.5, y - 9) < 2.5 else (220, 90, 30)) if math.hypot(x - 7.5, y - 9) < 5 or (abs(x - 7.5) < 2.5 - (4 - y) * 0.5 and 1 <= y < 5) else None, (80, 30, 20)))
    save_item("hel_bone", blob(9603, lambda x, y: ((150, 200, 220) if (x + y) % 5 else (90, 150, 180)) if (abs(x - y) <= 1 and 3 <= x <= 12) or math.hypot(x - 3, y - 3) < 2 or math.hypot(x - 12, y - 12) < 2 else None))
    for name, base, dark, spot in (("dvergr", (110, 60, 40), (170, 80, 40), (120, 120, 130)), ("muspel_minion", (60, 30, 24), (255, 140, 30), (255, 230, 120)),
                                   ("hel_dead", (110, 120, 128), (60, 64, 76), (40, 200, 220))):
        save_item(f"{name}_spawn_egg", egg(name, base, dark, spot))


def data():
    def drop(item, lo, hi, loot_lo=0, loot_hi=1):
        return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": loot_lo, "max": loot_hi}}]}]}
    def loot(name, pools):
        wjson(os.path.join(D, "loot_table", "entities", f"{name}.json"), {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{name}"})
    loot("dvergr", [drop(f"{NS}:dvergr_hammer_shard", 0, 1), drop("minecraft:iron_nugget", 1, 3)])
    loot("muspel_minion", [drop(f"{NS}:muspel_ember", 0, 1), drop("minecraft:magma_cream", 0, 1)])
    loot("hel_dead", [drop(f"{NS}:hel_bone", 0, 1), drop("minecraft:bone", 0, 2)])
    def spawn(mob, biomes, w, lo=1, hi=1):
        wjson(os.path.join(D, "neoforge", "biome_modifier", f"add_{mob}_spawns.json"), {
            "type": "neoforge:add_spawns", "biomes": biomes, "spawners": {"type": f"{NS}:{mob}", "weight": w, "minCount": lo, "maxCount": hi}})
    spawn("dvergr", ["minecraft:basalt_deltas", "minecraft:nether_wastes"], 4)
    spawn("muspel_minion", ["minecraft:nether_wastes", "minecraft:basalt_deltas", "minecraft:crimson_forest"], 12, 1, 2)
    spawn("hel_dead", ["minecraft:soul_sand_valley"], 25, 1, 3)


LANG = {
    "entity.animalfolklore.dvergr": ("드베르그", "Dvergr"),
    "entity.animalfolklore.muspel_minion": ("무스펠의 불꽃 졸개", "Muspel Flame Minion"),
    "entity.animalfolklore.hel_dead": ("헬의 망자", "Dead of Hel"),
    "item.animalfolklore.dvergr_spawn_egg": ("드베르그 생성 알", "Dvergr Spawn Egg"),
    "item.animalfolklore.muspel_minion_spawn_egg": ("무스펠의 불꽃 졸개 생성 알", "Muspel Flame Minion Spawn Egg"),
    "item.animalfolklore.hel_dead_spawn_egg": ("헬의 망자 생성 알", "Dead of Hel Spawn Egg"),
    "item.animalfolklore.dvergr_hammer_shard": ("드베르그의 쇠망치 조각", "Dvergr Hammer Shard"),
    "tooltip.animalfolklore.dvergr_hammer_shard.0": ("신들의 보물을 벼리던 망치에서 떨어진 쇳조각", "A shard of the hammer that forged the gods' treasures"),
    "item.animalfolklore.muspel_ember": ("졸개의 불씨", "Muspel Ember"),
    "tooltip.animalfolklore.muspel_ember.0": ("무스펠헤임의 불이 아직 꺼지지 않은 불씨", "An ember with Muspelheim's fire still alive in it"),
    "item.animalfolklore.hel_bone": ("망자의 푸른 뼛조각", "Blue Bone of the Dead"),
    "tooltip.animalfolklore.hel_bone.0": ("헬의 나라의 냉기가 스며 푸르스름한 뼈", "A bone tinged blue by the cold of Hel's realm"),
    "message.animalfolklore.dvergr.gift": ("드베르그가 무언가를 벼려 건넨다", "The dvergr forges something and hands it over"),
    "message.animalfolklore.dvergr.busy": ("드베르그가 아직 망치질 중이다", "The dvergr is still hammering"),
    "message.animalfolklore.dvergr.more": ("드베르그가 손가락 넷을 펴 보인다 (주괴 4개)", "The dvergr holds up four fingers (4 ingots)"),
}


def lang():
    for code, i in (("ko_kr", 0), ("en_us", 1)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update({k: v[i] for k, v in LANG.items()})
        wjson(p, cur)


if __name__ == "__main__":
    dvergr(); muspel(); hel_dead(); items(); data(); lang()
