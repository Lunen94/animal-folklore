# 네더 북유럽 라인 (신규 구상 4장): 일반급 3종 텍스처 + 아이템 + 루트테이블 + 스폰 + 번역
# 실행: python3 tools/norse_gen.py  (저장소 루트에서). 사람꼴 UV는 wfolk/client/WHumanoidModel.java (DVERGR·MUSPEL·HEL_DEAD).
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, wjson, save_item, outline, egg
from sea_mobs_gen import paint
from kfolk_gen import tone
from wfolk_gen import humanoid, eyes, noise, save
from pattern_lib import lava_rock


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
    def cracked(c, x, y, seed=0):
        return lava_rock(c, lava, x, y, seed)                                   # 이어진 용암 틈
    def face(x, y):
        if y == 3 and x in (1, 2, 5, 6): return (255, 230, 120)
        if y == 6 and 2 <= x <= 5: return (255, 180, 60)
        return None
    humanoid(T, rock, face, None, rock, tone(rock, -10), rock, rock, rock, tone(rock, -10))
    for (u, v, w, h, d) in ((0, 0, 8, 8, 8), (16, 16, 8, 12, 4), (40, 16, 4, 12, 4), (0, 16, 4, 12, 4)):
        paint(T, u, v, w, h, d, lambda k, x, y, ww, hh, u=u, v=v: None if (k == "north" and (u, v) == (0, 0) and (y in (3, 6) or y < 2)) else cracked(rock, x, y, u * 7 + v * 3 + len(k)))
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


# ================================================================== 보스 6종 (요르문간드·수르트·펜리르·헬·니드호그·로키) + 부르는 물건 + 나글파르의 키
def bosses():
    from kelite_gen import big_dog

    def serpent(name, scale, net, belly, eye, seed):
        T = Tex(64, 64, seed)
        def sc(k, x, y, w, h):
            if k == "bottom": return belly
            if (x + y) % 4 == 0 or (x - y) % 4 == 0: return net
            return noise(scale, x, y, 5, 14)
        def head(k, x, y, w, h):
            if k in ("east", "west") and y == 1 and x in (1, 2): return eye if x == 1 else (20, 16, 10)
            if k == "north" and y == 3: return (60, 20, 20)
            return sc(k, x, y, w, h)
        paint(T, 0, 0, 7, 5, 7, head)
        paint(T, 28, 0, 1, 1, 3, lambda k, x, y, w, h: (200, 40, 50))
        paint(T, 0, 12, 6, 6, 6, sc)
        paint(T, 24, 12, 3, 3, 6, sc)
        save(T, name)
    # 요르문간드 텍스처는 tools/jormungandr_gen.py (전용 모델)
    from serpent_skins import paint_skin; paint_skin("nidhogg")   # 무늬는 serpent_skins.py
    big_dog("fenrir", (90, 90, 96), (50, 50, 56), (240, 200, 60), 9613, shaggy=True)

    T = Tex(64, 64, 9614)                                                           # 수르트: 검게 탄 바위 거인, 용암 틈
    rock, lava = (40, 24, 20), (255, 120, 20)
    cr = lambda c, x, y, seed=0: lava_rock(c, lava, x, y, seed, 7.0, 0.06)   # 이어진 용암 틈
    def face(x, y):
        if y == 3 and x in (1, 2, 5, 6): return (255, 240, 160)
        if y == 6 and 1 <= x <= 6: return (255, 200, 60)
        return None
    humanoid(T, rock, face, None, rock, rock, rock, rock, rock, rock)
    for (u, v, w, h, d) in ((16, 16, 8, 12, 4), (40, 16, 4, 12, 4), (0, 16, 4, 12, 4)):
        paint(T, u, v, w, h, d, lambda k, x, y, ww, hh, u=u, v=v: cr(rock, x, y, u * 7 + v * 3 + len(k)))
    paint(T, 0, 32, 2, 5, 2, lambda k, x, y, w, h: (255, 220, 100) if y == 0 else cr((70, 30, 20), x, y))
    save(T, "surtr")

    T = Tex(64, 64, 9615)                                                           # 로키: 녹색·금빛 옷, 뿔 달린 투구
    skin, green = (220, 190, 160), (30, 110, 60)
    humanoid(T, skin, eyes((120, 200, 60), 3, (150, 60, 60)), (20, 30, 20), green, tone(green, -20), green, skin, (30, 70, 40), (60, 40, 20), belt=(220, 180, 60))
    paint(T, 0, 32, 2, 5, 2, lambda k, x, y, w, h: (230, 190, 70))
    save(T, "loki")

    T = Tex(64, 64, 9616)                                                           # 헬: 반은 산 사람, 반은 썩은 시체
    alive, dead = (226, 214, 200), (90, 100, 100)
    def hface(x, y):
        if x >= 4:
            if y == 3 and x == 5: return (40, 200, 220)
            return dead if (x + y) % 3 else (60, 70, 70)
        if y == 3 and x == 2: return (60, 40, 80)
        if y == 6 and x in (2, 3): return (150, 40, 60)
        return alive
    def half(base_l, base_r):
        return lambda k, x, y, w, h: (base_l if x < w // 2 else base_r) if k in ("north", "south") else (base_l if k == "east" else base_r)
    humanoid(T, alive, hface, (20, 16, 22), (40, 20, 50), (30, 14, 40), (40, 20, 50), alive, (30, 14, 40), (30, 20, 30))
    paint(T, 0, 0, 8, 8, 8, lambda k, x, y, w, h: None if k == "north" else (dead if k == "west" else None))
    paint(T, 16, 16, 8, 12, 4, half((60, 30, 70), (60, 70, 70)))
    paint(T, 0, 32, 9, 6, 5, lambda k, x, y, w, h: noise((40, 20, 50), x, y, 3, -14))
    save(T, "hel")

    def blob(seed, fn, oc=(30, 30, 36)):
        T = Tex(16, 16, seed)
        for x in range(16):
            for y in range(16):
                c = fn(x, y)
                if c: T.px(x, y, c, 4)
        outline(T, oc)
        return T.img
    save_item("jormungandr_bait", blob(9621, lambda x, y: ((130, 70, 50) if (x + y) % 4 else (200, 120, 100)) if (x - 7.5) ** 2 / 30 + (y - 9) ** 2 / 20 <= 1 else ((230, 220, 190) if (y < 6 and (abs(x - 3) < 1 or abs(x - 12) < 1)) else None)))
    save_item("surtr_brand", blob(9622, lambda x, y: ((255, 200, 60) if y < 5 else (60, 30, 24)) if abs(x - y * 0.4 - 4) < 1.4 and 1 <= y <= 14 else None))
    save_item("gleipnir_fragment", blob(9623, lambda x, y: (230, 240, 255) if abs(y - (7.5 + 3 * math.sin(x * 0.8))) < 1.0 and 1 <= x <= 14 else None, (120, 140, 180)))
    save_item("hel_call", blob(9624, lambda x, y: ((140, 20, 20) if abs(math.hypot(x - 7.5, y - 8) - 5) < 1.2 else ((150, 200, 220) if math.hypot(x - 7.5, y - 8) < 2.5 else None))))
    save_item("gnawed_root", blob(9625, lambda x, y: ((110, 80, 50) if (x + y) % 3 else (80, 56, 34)) if abs(x - (7.5 + 2 * math.sin(y * 0.6))) < 2 - y * 0.08 and 1 <= y <= 14 else None))
    save_item("loki_bond", blob(9626, lambda x, y: ((30, 110, 60) if (x + y) % 2 else (230, 190, 70)) if abs(math.hypot(x - 7.5, y - 7.5) - 4.5) < 1.2 or abs(x - y) == 0 else None))
    save_item("jormungandr_scale", blob(9627, lambda x, y: ((40, 90, 80) if (x + y) % 3 else (20, 50, 46)) if abs(x - 7.5) + abs(y - 7.5) < 6.5 else None))
    save_item("surtr_shard", blob(9628, lambda x, y: ((255, 140, 30) if (x + y) % 3 else (255, 220, 120)) if abs(x - y) <= 1 and 2 <= x <= 13 else None, (90, 30, 10)))
    save_item("fenrir_fang", blob(9629, lambda x, y: (236, 230, 210) if abs(x - (5 + y * 0.4)) < 2.2 - y * 0.14 and 1 <= y <= 14 else None))
    save_item("hel_crown", blob(9630, lambda x, y: (((220, 180, 60) if x < 8 else (120, 130, 130)) if (7 <= y <= 11 and 2 <= x <= 13) or (3 <= y < 7 and x in (3, 7, 11)) else None)))
    save_item("nidhogg_scale", blob(9631, lambda x, y: ((60, 50, 50) if (x + y) % 3 else (110, 140, 60)) if abs(x - 7.5) + abs(y - 7.5) < 6.5 else None))
    save_item("loki_mask", blob(9632, lambda x, y: (((30, 110, 60) if (x + y) % 3 else (230, 190, 70)) if (x - 7.5) ** 2 / 36 + (y - 8) ** 2 / 25 <= 1 and not (y == 7 and x in (5, 10)) else None)))

    # 나글파르의 키 (부술 수 없는 블록): 텍스처·블록 상태·모델
    T = Tex(16, 16, 9640)
    for x in range(16):
        for y in range(16):
            T.px(x, y, (200, 196, 180) if (x + y) % 4 else (150, 146, 130), 6)
            if x in (0, 15) or y in (0, 15): T.px(x, y, (100, 96, 90), 4)
            if abs(x - 7.5) < 1 or abs(y - 7.5) < 1: T.px(x, y, (90, 80, 70), 4)
    T.img.save(os.path.join(A, "textures", "block", "naglfar_helm.png"))
    wjson(os.path.join(A, "blockstates", "naglfar_helm.json"), {"variants": {"": {"model": f"{NS}:block/naglfar_helm"}}})
    wjson(os.path.join(A, "models", "block", "naglfar_helm.json"), {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/naglfar_helm"}})
    wjson(os.path.join(A, "items", "naglfar_helm.json"), {"model": {"type": "minecraft:model", "model": f"{NS}:block/naglfar_helm"}})

    def drop(item, lo, hi):
        return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]}]}
    def loot(name, pools):
        wjson(os.path.join(D, "loot_table", "entities", f"{name}.json"), {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{name}"})
    loot("jormungandr", [drop(f"{NS}:jormungandr_scale", 2, 3), drop("minecraft:netherite_scrap", 1, 2)])
    loot("surtr", [drop(f"{NS}:surtr_shard", 2, 3), drop("minecraft:netherite_scrap", 1, 2)])
    loot("fenrir", [drop(f"{NS}:fenrir_fang", 2, 3), drop("minecraft:netherite_scrap", 1, 2)])
    loot("hel", [drop(f"{NS}:hel_crown", 1, 1), drop("minecraft:netherite_scrap", 1, 2)])
    loot("nidhogg", [drop(f"{NS}:nidhogg_scale", 3, 5), drop("minecraft:netherite_ingot", 1, 2)])
    loot("loki", [drop(f"{NS}:loki_mask", 1, 1), drop("minecraft:netherite_ingot", 1, 2)])

    def shapeless(name, ings, result):
        wjson(os.path.join(D, "recipe", f"{name}.json"), {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ings, "result": {"id": result, "count": 1}})
    shapeless("jormungandr_bait", ["minecraft:beef", "minecraft:beef", "minecraft:beef", "minecraft:leather", f"{NS}:hel_bone", f"{NS}:muspel_ember", "minecraft:string"], f"{NS}:jormungandr_bait")
    shapeless("surtr_brand", [f"{NS}:muspel_ember", f"{NS}:muspel_ember", f"{NS}:muspel_ember", f"{NS}:muspel_ember", "minecraft:blaze_rod", "minecraft:blaze_rod", f"{NS}:skoll_fur"], f"{NS}:surtr_brand")
    shapeless("gleipnir_fragment", [f"{NS}:skoll_fur", f"{NS}:hati_fur", f"{NS}:ovinnik_fur", "minecraft:string", "minecraft:feather", "minecraft:cod", "minecraft:stone"], f"{NS}:gleipnir_fragment")
    shapeless("hel_call", [f"{NS}:garm_collar", f"{NS}:hel_bone", f"{NS}:hel_bone", f"{NS}:hel_bone", f"{NS}:hel_bone", "minecraft:soul_torch"], f"{NS}:hel_call")
    shapeless("gnawed_root", [f"{NS}:jormungandr_scale", f"{NS}:surtr_shard", "minecraft:crimson_stem", "minecraft:warped_stem", "minecraft:bone_block"], f"{NS}:gnawed_root")
    shapeless("loki_bond", [f"{NS}:fenrir_fang", f"{NS}:hel_crown", "minecraft:iron_ingot", "minecraft:emerald"], f"{NS}:loki_bond")

    L = {
        "entity.animalfolklore.jormungandr": ("요르문간드", "Jörmungandr"), "entity.animalfolklore.surtr": ("수르트", "Surtr"),
        "entity.animalfolklore.fenrir": ("펜리르", "Fenrir"), "entity.animalfolklore.hel": ("헬", "Hel"),
        "entity.animalfolklore.nidhogg": ("니드호그", "Níðhöggr"), "entity.animalfolklore.loki": ("로키", "Loki"),
        "block.animalfolklore.naglfar_helm": ("나글파르의 키", "Naglfar's Helm"),
        "item.animalfolklore.jormungandr_bait": ("황소 머리 미끼", "Ox-head Bait"),
        "tooltip.animalfolklore.jormungandr_bait.0": ("네더 용암 곁(12블록 안)에서 쓰면 요르문간드가 솟는다", "Use within 12 blocks of Nether lava to raise Jörmungandr"),
        "tooltip.animalfolklore.jormungandr_bait.1": ("토르가 세계뱀을 낚을 때 쓴 미끼", "The bait Thor used to fish the World Serpent"),
        "item.animalfolklore.surtr_brand": ("무스펠의 불씨 지팡이", "Muspel Brand"),
        "tooltip.animalfolklore.surtr_brand.0": ("네더에서 쓰면 수르트를 불러낸다", "Use in the Nether to call Surtr"),
        "tooltip.animalfolklore.surtr_brand.1": ("무스펠헤임의 불이 아직 꺼지지 않았다", "Muspelheim's fire still burns in it"),
        "item.animalfolklore.gleipnir_fragment": ("글레이프니르 조각", "Gleipnir Fragment"),
        "tooltip.animalfolklore.gleipnir_fragment.0": ("네더에서 쓰면 묶여 있던 펜리르가 풀려난다", "Use in the Nether and the bound Fenrir breaks free"),
        "tooltip.animalfolklore.gleipnir_fragment.1": ("고양이 발소리·물고기 숨결·새 침으로 엮었다는 끈", "Woven from a cat's footfall, a fish's breath and a bird's spittle"),
        "item.animalfolklore.hel_call": ("헬의 부름", "Call of Hel"),
        "tooltip.animalfolklore.hel_call.0": ("네더에서 쓰면 저승의 여왕 헬이 나타난다", "Use in the Nether to summon Hel, queen of the dead"),
        "tooltip.animalfolklore.hel_call.1": ("가름의 목줄을 고리 삼아 묶었다", "Bound with Garmr's collar"),
        "item.animalfolklore.gnawed_root": ("갉힌 세계수 뿌리", "Gnawed World-root"),
        "tooltip.animalfolklore.gnawed_root.0": ("네더에서 쓰면 니드호그가 뿌리를 쫓아온다", "Use in the Nether; Níðhöggr comes for the root"),
        "tooltip.animalfolklore.gnawed_root.1": ("요르문간드의 비늘과 수르트의 검 조각이 있어야 만든다", "Made with Jörmungandr's scale and Surtr's shard"),
        "item.animalfolklore.loki_bond": ("로키의 결박", "Loki's Bond"),
        "tooltip.animalfolklore.loki_bond.0": ("나글파르의 키 12블록 안에서 쓰면 로키가 배에 오른다", "Use within 12 blocks of Naglfar's helm and Loki boards the ship"),
        "tooltip.animalfolklore.loki_bond.1": ("펜리르의 송곳니와 헬의 왕관이 있어야 만든다", "Made with Fenrir's fang and Hel's crown"),
        "item.animalfolklore.jormungandr_scale": ("요르문간드의 비늘", "Jörmungandr Scale"),
        "tooltip.animalfolklore.jormungandr_scale.0": ("세계를 감던 뱀의 비늘. 용암에도 녹지 않는다", "A scale of the world-circling serpent. Lava cannot melt it"),
        "item.animalfolklore.surtr_shard": ("수르트의 불꽃 검 조각", "Surtr's Sword Shard"),
        "tooltip.animalfolklore.surtr_shard.0": ("세상을 태울 검에서 떨어진 조각", "A shard of the sword meant to burn the world"),
        "item.animalfolklore.fenrir_fang": ("펜리르의 송곳니", "Fenrir's Fang"),
        "tooltip.animalfolklore.fenrir_fang.0": ("신의 손을 물어 끊었다는 이빨", "The tooth that bit off a god's hand"),
        "item.animalfolklore.hel_crown": ("헬의 반쪽 왕관", "Hel's Half-crown"),
        "tooltip.animalfolklore.hel_crown.0": ("반은 금빛, 반은 썩은 뼈인 왕관", "Half gold, half rotten bone"),
        "item.animalfolklore.nidhogg_scale": ("니드호그의 독 비늘", "Níðhöggr's Venom Scale"),
        "tooltip.animalfolklore.nidhogg_scale.0": ("세계수 뿌리를 갉던 용의 독이 밴 비늘", "Soaked in the venom of the root-gnawing dragon"),
        "item.animalfolklore.loki_mask": ("로키의 변신 가면", "Loki's Mask"),
        "tooltip.animalfolklore.loki_mask.0": ("쓴 사람의 얼굴이 자꾸 바뀌는 것 같다", "The wearer's face seems to keep changing"),
        "message.animalfolklore.norse.nether_only": ("네더에서만 쓸 수 있다", "Only usable in the Nether"),
        "message.animalfolklore.norse.where.lava": ("가까이(12블록)에 용암이 있어야 한다", "There must be lava nearby (12 blocks)"),
        "message.animalfolklore.norse.where.naglfar": ("나글파르의 키 곁에서 써야 한다", "Use it beside Naglfar's helm"),
        "message.animalfolklore.norse.where.ground": ("여기서는 부를 수 없다", "Can't call it here"),
    }
    for code, i in (("ko_kr", 0), ("en_us", 1)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update({k: v[i] for k, v in L.items()})
        wjson(p, cur)


if __name__ == "__main__" and "--bosses" in sys.argv:
    bosses()


# ================================================================== 토르·오딘·슬레이프니르, 신들의 물건, 왕좌, 구조물 셋
def gods():
    from wfolk_gen import humanoid as hum
    T = Tex(64, 64, 9701)                                                           # 토르: 붉은 수염, 날개 투구, 망치 (DVERGR 뼈대)
    skin, red, mail = (220, 170, 130), (190, 70, 30), (150, 150, 160)
    hum(T, skin, eyes((60, 120, 200), 3), (190, 70, 30), mail, tone(mail, -20), (180, 40, 40), skin, (90, 70, 50), (60, 40, 30), belt=(200, 170, 60))
    paint(T, 0, 32, 8, 8, 1, lambda k, x, y, w, h: None if (k == "north" and y == 0 and x in (2, 5)) else noise(red, x, y, 3, -24))
    paint(T, 18, 32, 9, 2, 9, lambda k, x, y, w, h: (230, 230, 240) if (k in ("west", "east") and y == 0) else noise(mail, x, y))
    paint(T, 56, 32, 1, 10, 1, lambda k, x, y, w, h: (120, 80, 40))
    paint(T, 0, 44, 4, 3, 3, lambda k, x, y, w, h: (170, 200, 230) if (x + y) % 3 == 0 else (110, 120, 140))
    save(T, "thor")
    T = Tex(64, 64, 9702)                                                           # 오딘: 외눈, 넓은 챙 모자, 회색 수염, 푸른 망토 (LEPRECHAUN 뼈대)
    skin, cloak, grey = (210, 180, 150), (40, 50, 90), (190, 190, 196)
    def oface(x, y):
        if y == 3 and x == 2: return (60, 90, 160)
        if y == 3 and x == 5: return (30, 26, 24)                                     # 감은 한쪽 눈 (안대)
        if y in (2, 4) and x in (4, 5, 6): return (30, 26, 24)
        return None
    hum(T, skin, oface, grey, cloak, tone(cloak, -16), cloak, skin, (60, 50, 40), (40, 30, 24), belt=(200, 170, 60))
    paint(T, 0, 32, 10, 1, 10, lambda k, x, y, w, h: noise((50, 46, 56), x, y))
    paint(T, 40, 32, 6, 5, 6, lambda k, x, y, w, h: noise((50, 46, 56), x, y))
    paint(T, 0, 44, 8, 4, 1, lambda k, x, y, w, h: noise(grey, x, y, 3, -24))
    save(T, "odin")
    T = Tex(128, 64, 9703)                                                          # 슬레이프니르: 잿빛 말, 흰 갈기, 룬 무늬
    coat, mane = (150, 150, 156), (236, 236, 240)
    c = lambda x, y: (120, 200, 230) if (x * 5 + y * 3) % 29 == 0 else noise(coat, x, y, 4, -16)
    paint(T, 0, 0, 10, 10, 20, lambda k, x, y, w, h: c(x, y))
    paint(T, 0, 30, 6, 10, 6, lambda k, x, y, w, h: c(x, y))
    paint(T, 12, 46, 2, 10, 6, lambda k, x, y, w, h: mane)
    paint(T, 24, 30, 6, 6, 10, lambda k, x, y, w, h: (120, 200, 230) if (k in ("west", "east") and y == 1 and x == 2) else c(x, y))
    paint(T, 28, 46, 1, 4, 1, lambda k, x, y, w, h: coat)
    paint(T, 32, 46, 3, 1, 1, lambda k, x, y, w, h: coat)
    paint(T, 40, 46, 11, 2, 8, lambda k, x, y, w, h: (60, 40, 30) if (x + y) % 5 else (200, 170, 60))
    paint(T, 0, 46, 3, 12, 3, lambda k, x, y, w, h: mane)
    paint(T, 64, 0, 4, 11, 4, lambda k, x, y, w, h: (60, 60, 66) if y >= 9 else c(x, y))
    save(T, "sleipnir")

    def blob(seed, fn, oc=(30, 30, 36)):
        T = Tex(16, 16, seed)
        for x in range(16):
            for y in range(16):
                cc = fn(x, y)
                if cc: T.px(x, y, cc, 4)
        outline(T, oc)
        return T.img
    from mjolnir_gen import mjolnir_img
    save_item("mjolnir", mjolnir_img())                                             # 새로 그린 묠니르 (tools/mjolnir_gen.py)
    save_item("gungnir", blob(9712, lambda x, y: ((230, 230, 240) if x + y < 9 else (140, 100, 60)) if abs(x - y) <= 0 or (abs(x - y) <= 1 and x + y < 9) else None))
    save_item("odin_helm", blob(9713, lambda x, y: ((150, 150, 160) if (x + y) % 4 else (200, 170, 60)) if (3 <= x <= 12 and 4 <= y <= 11 and not (y > 8 and 6 <= x <= 9)) else None))
    save_item("odin_cloak", blob(9714, lambda x, y: ((40, 50, 90) if (x + y) % 4 else (200, 170, 60)) if (abs(x - 7.5) < 3 + y * 0.3 and 2 <= y <= 14) else None))
    save_item("return_rune", blob(9715, lambda x, y: ((90, 90, 100) if (x + y) % 3 else (110, 110, 120)) if (x - 7.5) ** 2 / 30 + (y - 7.5) ** 2 / 40 <= 1 and not ((x == 7 or x == 8) and 3 <= y <= 12) and not (abs(x - y) == 0 and 4 <= x <= 7) else ((120, 200, 230) if (x - 7.5) ** 2 / 30 + (y - 7.5) ** 2 / 40 <= 1 else None)))
    T = Tex(16, 16, 9716)
    for x in range(16):
        for y in range(16):
            T.px(x, y, (220, 180, 60) if (x in (0, 15) or y in (0, 15) or (x + y) % 7 == 0) else (40, 36, 40), 6)
    T.img.save(os.path.join(A, "textures", "block", "odin_throne.png"))
    wjson(os.path.join(A, "blockstates", "odin_throne.json"), {"variants": {"": {"model": f"{NS}:block/odin_throne"}}})
    wjson(os.path.join(A, "models", "block", "odin_throne.json"), {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/odin_throne"}})
    wjson(os.path.join(A, "items", "odin_throne.json"), {"model": {"type": "minecraft:model", "model": f"{NS}:block/odin_throne"}})
    for name, base, dark, spot in (("thor", (150, 150, 160), (190, 70, 30), (60, 120, 200)), ("odin", (40, 50, 90), (190, 190, 196), (200, 170, 60)),
                                   ("sleipnir", (150, 150, 156), (236, 236, 240), (120, 200, 230))):
        save_item(f"{name}_spawn_egg", egg(name, base, dark, spot))

    def drop(item, lo, hi):
        return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]}]}
    wjson(os.path.join(D, "loot_table", "entities", "thor.json"), {"type": "minecraft:entity", "pools": [drop(f"{NS}:mjolnir", 1, 1), drop("minecraft:netherite_ingot", 1, 2)], "random_sequence": f"{NS}:entities/thor"})
    wjson(os.path.join(D, "loot_table", "entities", "odin.json"), {"type": "minecraft:entity", "pools": [drop("minecraft:netherite_ingot", 2, 3)], "random_sequence": f"{NS}:entities/odin"})
    wjson(os.path.join(D, "loot_table", "entities", "sleipnir.json"), {"type": "minecraft:entity", "pools": [], "random_sequence": f"{NS}:entities/sleipnir"})

    sets = {"colosseum": (40, 16, 7310341), "odin_temple": (56, 20, 7310342), "naglfar": (40, 14, 7310343)}
    for i, (name, (spacing, sep, salt)) in enumerate(sets.items()):
        st = {"type": f"{NS}:{name}", "biomes": f"#{NS}:has_structure/{name}", "step": "surface_structures", "terrain_adaptation": "none",
              "spawn_overrides": {"monster": {"bounding_box": "full", "spawns": [{"type": f"{NS}:hel_dead", "weight": 10, "minCount": 1, "maxCount": 2}] if name == "naglfar" else []}}}
        wjson(os.path.join(D, "worldgen", "structure", f"{name}.json"), st)
        wjson(os.path.join(D, "worldgen", "structure_set", f"{name}s.json"), {"placement": {"type": "minecraft:random_spread", "salt": salt, "separation": sep, "spacing": spacing},
                                                                             "structures": [{"structure": f"{NS}:{name}", "weight": 1}]})
        biomes = ["minecraft:nether_wastes", "minecraft:soul_sand_valley"] if name == "naglfar" else ["minecraft:nether_wastes", "minecraft:crimson_forest", "minecraft:warped_forest", "minecraft:soul_sand_valley", "minecraft:basalt_deltas"]
        wjson(os.path.join(D, "tags", "worldgen", "biome", "has_structure", f"{name}.json"), {"values": biomes})

    L = {
        "entity.animalfolklore.thor": ("토르", "Thor"), "entity.animalfolklore.odin": ("오딘", "Odin"), "entity.animalfolklore.sleipnir": ("슬레이프니르", "Sleipnir"),
        "block.animalfolklore.odin_throne": ("오딘의 왕좌", "Odin's Throne"),
        "item.animalfolklore.thor_spawn_egg": ("토르 생성 알", "Thor Spawn Egg"), "item.animalfolklore.odin_spawn_egg": ("오딘 생성 알", "Odin Spawn Egg"),
        "item.animalfolklore.sleipnir_spawn_egg": ("슬레이프니르 생성 알", "Sleipnir Spawn Egg"),
        "item.animalfolklore.mjolnir": ("묠니르", "Mjölnir"),
        "tooltip.animalfolklore.mjolnir.0": ("우클릭: 보고 있는 곳(32블록)에 번개 (3초에 한 번)", "Right-click: lightning where you look (32 blocks, every 3s)"),
        "tooltip.animalfolklore.mjolnir.1": ("토르를 쓰러뜨린 증표. 지니고 오딘에게 가면 자격을 인정받는다", "Proof you bested Thor. Carry it to Odin to be deemed worthy"),
        "item.animalfolklore.gungnir": ("궁니르", "Gungnir"),
        "tooltip.animalfolklore.gungnir.0": ("휘둘러 맞히면 방어력을 무시하는 피해 16", "Hits deal 16 damage that ignores armor"),
        "tooltip.animalfolklore.gungnir.1": ("오딘의 창. 겨눈 것은 반드시 맞힌다고 한다", "Odin's spear. It is said never to miss"),
        "item.animalfolklore.odin_helm": ("오딘의 투구", "Odin's Helm"),
        "tooltip.animalfolklore.odin_helm.0": ("방어 6 · 강도 4", "Armor 6, toughness 4"),
        "tooltip.animalfolklore.odin_helm.1": ("특별한 능력은 아직 정하지 않았다", "Special ability not decided yet"),
        "item.animalfolklore.odin_cloak": ("오딘의 망토", "Odin's Cloak"),
        "tooltip.animalfolklore.odin_cloak.0": ("방어 10 · 강도 4 (몸통 칸)", "Armor 10, toughness 4 (chest slot)"),
        "tooltip.animalfolklore.odin_cloak.1": ("특별한 능력은 아직 정하지 않았다", "Special ability not decided yet"),
        "item.animalfolklore.return_rune": ("귀환의 룬", "Rune of Return"),
        "tooltip.animalfolklore.return_rune.0": ("쓰면 5초 동안 서 있다가 왕좌 앞으로 간다 (어느 차원에서든, 5분에 한 번)", "Stand still 5s to return to the throne (any dimension, every 5 min)"),
        "tooltip.animalfolklore.return_rune.1": ("움직이거나 다치면 취소된다", "Moving or taking damage cancels it"),
        "message.animalfolklore.duel.yes": ("[예]", "[Yes]"), "message.animalfolklore.duel.no": ("[아니오]", "[No]"),
        "message.animalfolklore.thor.ask": ("토르: 하하! 망치가 근질근질하구나. 나와 한판 붙어 보겠느냐?", "Thor: Ha! My hammer itches. Will you fight me?"),
        "message.animalfolklore.thor.yes": ("토르: 좋다! 천둥을 견뎌 보아라!", "Thor: Good! Withstand the thunder!"),
        "message.animalfolklore.thor.no": ("토르: 겁쟁이 같으니. 마음이 바뀌면 또 오너라.", "Thor: Coward. Come back if you change your mind."),
        "message.animalfolklore.thor.refuse": ("토르가 껄껄 웃는다. 싸우고 싶으면 말로 하라고 한다", "Thor laughs; if you want a fight, ask"),
        "message.animalfolklore.odin.ask": ("오딘: 묠니르를 가져왔구나. 자격 있는 자여, 나와 겨루겠느냐?", "Odin: You bear Mjölnir. Worthy one, will you contest me?"),
        "message.animalfolklore.odin.yes": ("오딘: 그렇다면 궁니르로 답하겠다.", "Odin: Then Gungnir shall answer."),
        "message.animalfolklore.odin.no": ("오딘: 때가 아직 아닌가 보구나.", "Odin: The time is not yet, it seems."),
        "message.animalfolklore.odin.refuse": ("오딘이 외눈으로 조용히 바라볼 뿐이다", "Odin only gazes at you with his one eye"),
        "message.animalfolklore.odin.unworthy": ("오딘: 자격 없는 자와는 겨루지 않는다. (묠니르를 가져와야 한다)", "Odin: I do not contest the unworthy. (Bring Mjölnir)"),
        "message.animalfolklore.odin.won": ("오딘의 자리를 이어받았다! 슬레이프니르와 왕좌가 너의 것이다", "You have taken Odin's seat! Sleipnir and the throne are yours"),
        "message.animalfolklore.throne.empty": ("주인 없는 왕좌다", "The throne has no master"),
        "message.animalfolklore.throne.denied": ("이 왕좌의 주인이 허락하지 않았다", "The throne's master has not admitted you"),
        "message.animalfolklore.throne.added": ("%s 을(를) 권역에 들였다", "Admitted %s to the domain"),
        "message.animalfolklore.throne.removed": ("%s 을(를) 권역에서 내보냈다", "Removed %s from the domain"),
        "message.animalfolklore.throne.list": ("권역에 들인 사람: %s명", "Admitted players: %s"),
        "message.animalfolklore.throne.rune": ("왕좌가 귀환의 룬을 내어 준다", "The throne grants you a Rune of Return"),
        "message.animalfolklore.throne.pushed": ("보이지 않는 힘이 너를 밀어낸다 — 이곳은 남의 권역이다", "An unseen force pushes you out; this is another's domain"),
        "message.animalfolklore.rune.start": ("룬이 빛난다… 5초 동안 움직이지 마라", "The rune glows... hold still for 5 seconds"),
        "message.animalfolklore.rune.cancel": ("룬의 빛이 꺼졌다", "The rune's light fades"),
        "message.animalfolklore.rune.blank": ("아무 왕좌와도 이어지지 않은 룬이다", "This rune is not bound to any throne"),
    }
    for code, i in (("ko_kr", 0), ("en_us", 1)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update({k: v[i] for k, v in L.items()})
        wjson(p, cur)


if __name__ == "__main__" and "--gods" in sys.argv:
    gods()


# ================================================================== 네더 보스 6종 생성 알 (토르·오딘·슬레이프니르 알은 gods()에서)
def boss_eggs():
    eggs = {"jormungandr": ((60, 110, 70), (30, 60, 40), (200, 180, 60), "요르문간드", "Jörmungandr"),
            "surtr": ((50, 30, 26), (220, 90, 30), (255, 200, 80), "수르트", "Surtr"),
            "fenrir": ((90, 90, 96), (40, 40, 44), (190, 190, 200), "펜리르", "Fenrir"),
            "hel": ((200, 196, 186), (40, 40, 52), (120, 200, 180), "헬", "Hel"),
            "nidhogg": ((40, 50, 36), (110, 30, 30), (160, 200, 60), "니드호그", "Níðhöggr"),
            "loki": ((40, 90, 50), (190, 160, 50), (230, 230, 220), "로키", "Loki")}
    L = {}
    for name, (base, dark, spot, ko, en) in eggs.items():
        save_item(f"{name}_spawn_egg", egg(name, base, dark, spot))
        L[f"item.animalfolklore.{name}_spawn_egg"] = (f"{ko} 생성 알", f"{en} Spawn Egg")
    for code, i in (("ko_kr", 0), ("en_us", 1)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update({k: v[i] for k, v in L.items()})
        wjson(p, cur)


if __name__ == "__main__" and "--eggs" in sys.argv:
    boss_eggs()
