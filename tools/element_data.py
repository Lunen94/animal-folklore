# 피해 종류·속성 태그, 맹독갑옷·레바테인 데이터와 말 (2026-12-23). 실행: python3 tools/element_data.py
import json, os
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../src/main/resources"); D = R + "/data/"; N = "animalfolklore:"
def w(p, o): os.makedirs(os.path.dirname(D + p), exist_ok=True); open(D + p, "w", encoding="utf-8").write(json.dumps(o, ensure_ascii=False, indent=2) + "\n")
q = lambda s: s if ":" in s else N + s
def tag(p, *v): w(f"{p}.json", {"replace": False, "values": [x if isinstance(x, dict) else q(x) for x in v]})
def add(p, *v):
    f = D + p + ".json"; o = json.load(open(f)) if os.path.exists(f) else {"replace": False, "values": []}
    o["values"] += [q(x) for x in v if q(x) not in o["values"]]; w(p + ".json", o)
def remove(p, *v):
    o = json.load(open(D + p + ".json")); o["values"] = [x for x in o["values"] if x not in [q(y) for y in v]]; w(p + ".json", o)
for k in ("entity_type", "item"):
    for e in ("earth", "wood") if k == "entity_type" else ("earth", "wood", "fire", "water", "wind", "metal", "gold"):
        f = D + f"animalfolklore/tags/{k}/element/{e}.json"
        if os.path.exists(f): os.remove(f)
M, I, T = "animalfolklore/tags/entity_type/element/", "animalfolklore/tags/item/element/", "animalfolklore/tags/damage_type/"
tag(M + "fire", "vermilion_bird", "salamander", "fire_rat", "bifang", "surtr", "muspel_minion", "loki", "fafnir", "phoenix", "bulgae", "dokkaebi_fire", "wanyudo", "taowu")
tag(M + "water", "black_tortoise", "dragon_king", "draugr", "water_ghost", "imugi", "jormungandr", "haetae", "umibozu", "kraken", "aspidochelone", "qalupalik", "kappa", "kelpie", "siren", "ningen")
tag(M + "wind", "azure_dragon", "raiju", "harpy", "thor", "nidhogg", "roc", "garuda", "wyvern", "qiongqi")
tag(M + "metal", "white_tiger", "bulgasari", "jangsanbeom", "luwu", "fenrir", "kamaitachi", "taotie")
tag(M + "gold", "qilin", "odin", "divine_dragon")
tag(T + "element/fire", "#minecraft:is_fire")
tag(T + "element/water", "#minecraft:is_freezing", "drowning_grip")
tag(T + "element/wind", "#minecraft:is_lightning", "harpy_gale")
tag(T + "element/metal", "white_tiger_gale")
tag(T + "element/gold")
tag(T + "magic", "minecraft:magic", "minecraft:indirect_magic", "minecraft:dragon_breath", {"id": "neoforge:poison", "required": False}, "qilin_energy", "azure_lightning", "thunder_orb")
dt = lambda n, **k: w(f"animalfolklore/damage_type/{n}.json", {"message_id": f"animalfolklore.{n}", "scaling": "never", "exhaustion": 0.1, **k})
dt("true_damage"); dt("qilin_energy"); dt("azure_lightning"); dt("gungnir_throw"); dt("laevateinn_fire", effects="burning")
V = "minecraft/tags/damage_type/"
add(V + "bypasses_armor", "true_damage", "gungnir_throw", "qilin_energy", "azure_lightning", "laevateinn_fire", "thunder_orb", "frost_blade", "bifang_fan_vortex")
for t in ("bypasses_effects", "bypasses_enchantments", "bypasses_resistance"): add(V + t, "true_damage", "gungnir_throw")
add(V + "bypasses_cooldown", "laevateinn_fire", "true_damage", "gungnir_throw"); add(V + "no_knockback", "laevateinn_fire"); add(V + "is_fire", "laevateinn_fire"); add(V + "is_lightning", "azure_lightning")
# 마법부여
E = "minecraft/tags/item/enchantable/"
for t in ("sharp_weapon", "weapon", "melee_weapon", "fire_aspect", "durability", "vanishing"): add(E + t, "gungnir")
add("minecraft/tags/item/swords", "laevateinn"); add("animalfolklore/tags/item/enchantable/pierce_weapon", "gungnir"); add("animalfolklore/tags/item/tier/qilin", "gungnir", "qilin_staff")
tag("animalfolklore/tags/item/enchantable/impaling", "#minecraft:enchantable/trident", "gungnir", "imugi_spear", "hellfire_spear")
add("minecraft/tags/entity_type/sensitive_to_impaling", "#animalfolklore:element/water")
w("minecraft/enchantment/impaling.json", {"anvil_cost": 4, "description": {"translate": "enchantment.minecraft.impaling"}, "effects": {"minecraft:damage": [{"effect": {"type": "minecraft:add", "value": {"type": "minecraft:linear", "base": 2.5, "per_level_above_first": 2.5}},
  "requirements": {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"type": "#minecraft:sensitive_to_impaling"}}}]}, "exclusive_set": "#minecraft:exclusive_set/damage", "max_cost": {"base": 21, "per_level_above_first": 8}, "max_level": 5,
  "min_cost": {"base": 1, "per_level_above_first": 8}, "slots": ["mainhand"], "supported_items": "#animalfolklore:enchantable/impaling", "weight": 2})
# 네더라이트 강화
C = "animalfolklore/recipe/"
for out, src in (("jormungandr_venom_scale", "jormungandr_scale"), ("surtr_ember", "surtr_shard")):
    w(C + out + ".json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": [" S ", "SNS", " S "], "key": {"S": q(src), "N": "minecraft:netherite_scrap"}, "result": {"id": q(out), "count": 1}})
for p in ("helmet", "chestplate", "leggings", "boots"): w(C + f"jormungandr_{p}.json", {"type": "minecraft:smithing_transform", "base": f"minecraft:netherite_{p}", "addition": q("jormungandr_venom_scale"), "result": {"id": q(f"jormungandr_{p}")}})
w(C + "laevateinn.json", {"type": "minecraft:smithing_transform", "base": "minecraft:netherite_sword", "addition": q("surtr_ember"), "result": {"id": q("laevateinn")}})
tag("animalfolklore/tags/item/repairs_jormungandr_armor", "jormungandr_scale"); tag("animalfolklore/tags/item/repairs_laevateinn", "surtr_shard")
# 말
ko = {
 "element.animalfolklore.fire": "불", "element.animalfolklore.water": "물", "element.animalfolklore.wind": "바람", "element.animalfolklore.metal": "쇠", "element.animalfolklore.gold": "황금",
 "tooltip.animalfolklore.damage.element": "%s 속성 피해 +%s", "tooltip.animalfolklore.damage.magic": "마법 피해 %s", "tooltip.animalfolklore.damage.true": "고정 피해 +%s",
 "tooltip.animalfolklore.element.armor.fire": "불 속성 +%1$s (쇠 피해 -%1$s%%, 불 피해 -%2$s%%)", "tooltip.animalfolklore.element.armor.water": "물 속성 +%1$s (불 피해 -%1$s%%, 물 피해 -%2$s%%)", "tooltip.animalfolklore.element.armor.wind": "바람 속성 +%1$s (물 피해 -%1$s%%, 바람 피해 -%2$s%%)",
 "tooltip.animalfolklore.element.armor.metal": "쇠 속성 +%1$s (바람 피해 -%1$s%%, 쇠 피해 -%2$s%%)", "tooltip.animalfolklore.element.armor.gold": "황금 속성 +%1$s (불·물·바람·쇠 피해 -%1$s%%, 황금 피해 -%2$s%%)",
 "tooltip.animalfolklore.magic_defense": "마법 방어 +%s%%", "tooltip.animalfolklore.poison_resistance": "독 저항 +%s%%",
 "item.animalfolklore.jormungandr_venom_scale": "요르문간드의 맹독비늘", "tooltip.animalfolklore.jormungandr_venom_scale.0": "네더라이트 방어구와 대장장이 작업대에서 합치면 요르문간드의 맹독갑옷이 된다",
 "item.animalfolklore.surtr_ember": "수르트의 불꽃조각", "tooltip.animalfolklore.surtr_ember.0": "네더라이트 검과 대장장이 작업대에서 합치면 레바테인이 된다",
 "item.animalfolklore.jormungandr_helmet": "요르문간드의 맹독투구", "tooltip.animalfolklore.jormungandr_helmet.0": "시듦에 걸리지 않는다",
 "item.animalfolklore.jormungandr_chestplate": "요르문간드의 맹독갑옷", "tooltip.animalfolklore.jormungandr_chestplate.0": "공격받으면 80% 확률로 상대에게 독 II 10초",
 "item.animalfolklore.jormungandr_leggings": "요르문간드의 맹독각반", "tooltip.animalfolklore.jormungandr_leggings.0": "이동 속도 증가 (신속 I)",
 "item.animalfolklore.jormungandr_boots": "요르문간드의 맹독신발", "tooltip.animalfolklore.jormungandr_boots.0": "용암 위를 걷는다 (웅크리면 가라앉는다)",
 **{f"tooltip.animalfolklore.jormungandr_{p}.1": "네 벌: 용암에 다치지 않고, 독에 걸리지 않는다" for p in ("helmet", "chestplate", "leggings", "boots")},
 "item.animalfolklore.laevateinn": "레바테인", "tooltip.animalfolklore.laevateinn.0": "수르트의 불꽃을 먹인 검. 때리면 불 2초", "tooltip.animalfolklore.laevateinn.1": "우클릭: 10초 동안 피해 +2, 불 피해 +5 (60초마다)", "tooltip.animalfolklore.laevateinn.2": "네더라이트 검에서 강화한다",
 "effect.animalfolklore.laevateinn_blaze": "수르트의 불길",
 "death.attack.animalfolklore.true_damage": "%1$s이(가) 피할 수 없는 일격에 쓰러졌다", "death.attack.animalfolklore.true_damage.player": "%1$s이(가) %2$s의 피할 수 없는 일격에 쓰러졌다",
 "death.attack.animalfolklore.qilin_energy": "%1$s이(가) 기린의 기운에 맞았다", "death.attack.animalfolklore.qilin_energy.player": "%1$s이(가) %2$s의 기린의 기운에 맞았다",
 "death.attack.animalfolklore.azure_lightning": "%1$s이(가) 청룡의 벼락에 맞았다", "death.attack.animalfolklore.azure_lightning.player": "%1$s이(가) %2$s이(가) 부른 벼락에 맞았다",
 "death.attack.animalfolklore.laevateinn_fire": "%1$s이(가) 레바테인의 불에 탔다", "death.attack.animalfolklore.laevateinn_fire.player": "%1$s이(가) %2$s의 레바테인에 탔다",
 "tooltip.animalfolklore.qilin_sword.0": "벨 때마다 40% 확률로 두 가지 기운", "tooltip.animalfolklore.gungnir.0": "우클릭: 창을 던진다. 고정 피해 15, 맞히면 손으로 돌아온다", "tooltip.animalfolklore.gungnir.2": "검 마법부여와 찌르기가 붙는다 · 마법부여 최대 단계 +3", "entity.animalfolklore.gungnir_thrown": "궁니르", "death.attack.animalfolklore.gungnir_throw": "%1$s이(가) 궁니르에 꿰뚫렸다", "death.attack.animalfolklore.gungnir_throw.player": "%1$s이(가) %2$s이(가) 던진 궁니르에 꿰뚫렸다",
 "tooltip.animalfolklore.qilin_staff.1": "좌클릭: 휘두를 때마다 옥에서 금빛·옥빛 기린의 기운이 약 16칸 날아간다",
 "tooltip.animalfolklore.black_tortoise_helmet.1": "현무의 혹한·냉기 피해 완전 차단", "tooltip.animalfolklore.vermilion_chestplate.1": "주작의 열기 완전 차단, 불 피해 -50%", "tooltip.animalfolklore.element.accessory": "주는 %s 피해 +5%%",
 "tooltip.animalfolklore.qilin_helmet.2": "기린 네 벌: 사방신의 오라를 모두 막는다",
 "tooltip.animalfolklore.imugi_chestplate.0": "네 벌이면 독에 걸리지 않는다",
}
en = {
 "element.animalfolklore.fire": "Fire", "element.animalfolklore.water": "Water", "element.animalfolklore.wind": "Wind", "element.animalfolklore.metal": "Metal", "element.animalfolklore.gold": "Gold",
 "tooltip.animalfolklore.damage.element": "%s damage +%s", "tooltip.animalfolklore.damage.magic": "Magic damage %s", "tooltip.animalfolklore.damage.true": "True damage +%s",
 "tooltip.animalfolklore.element.armor.fire": "Fire +%1$s (metal damage -%1$s%%, fire damage -%2$s%%)", "tooltip.animalfolklore.element.armor.water": "Water +%1$s (fire damage -%1$s%%, water damage -%2$s%%)", "tooltip.animalfolklore.element.armor.wind": "Wind +%1$s (water damage -%1$s%%, wind damage -%2$s%%)",
 "tooltip.animalfolklore.element.armor.metal": "Metal +%1$s (wind damage -%1$s%%, metal damage -%2$s%%)", "tooltip.animalfolklore.element.armor.gold": "Gold +%1$s (fire, water, wind and metal damage -%1$s%%, gold damage -%2$s%%)",
 "tooltip.animalfolklore.magic_defense": "Magic defense +%s%%", "tooltip.animalfolklore.poison_resistance": "Poison resistance +%s%%",
 "item.animalfolklore.jormungandr_venom_scale": "Jörmungandr's Venom Scale", "tooltip.animalfolklore.jormungandr_venom_scale.0": "Upgrades netherite armor into Jörmungandr's venom armor at a smithing table",
 "item.animalfolklore.surtr_ember": "Surtr's Ember", "tooltip.animalfolklore.surtr_ember.0": "Upgrades a netherite sword into Laevateinn at a smithing table",
 "item.animalfolklore.jormungandr_helmet": "Jörmungandr Venom Helmet", "tooltip.animalfolklore.jormungandr_helmet.0": "Immune to Wither",
 "item.animalfolklore.jormungandr_chestplate": "Jörmungandr Venom Chestplate", "tooltip.animalfolklore.jormungandr_chestplate.0": "When hit: 80% chance to inflict Poison II for 10 s",
 "item.animalfolklore.jormungandr_leggings": "Jörmungandr Venom Leggings", "tooltip.animalfolklore.jormungandr_leggings.0": "Speed I",
 "item.animalfolklore.jormungandr_boots": "Jörmungandr Venom Boots", "tooltip.animalfolklore.jormungandr_boots.0": "Walk on lava (sneak to sink)",
 **{f"tooltip.animalfolklore.jormungandr_{p}.1": "Full set: immune to lava and poison" for p in ("helmet", "chestplate", "leggings", "boots")},
 "item.animalfolklore.laevateinn": "Laevateinn", "tooltip.animalfolklore.laevateinn.0": "A sword fed with Surtr's fire. Sets targets ablaze for 2 s", "tooltip.animalfolklore.laevateinn.1": "Right-click: +2 damage and +5 fire damage for 10 s (every 60 s)", "tooltip.animalfolklore.laevateinn.2": "Upgraded from a netherite sword",
 "effect.animalfolklore.laevateinn_blaze": "Surtr's Blaze",
 "death.attack.animalfolklore.true_damage": "%1$s fell to an unavoidable blow", "death.attack.animalfolklore.true_damage.player": "%1$s fell to an unavoidable blow by %2$s",
 "death.attack.animalfolklore.qilin_energy": "%1$s was struck by Qilin energy", "death.attack.animalfolklore.qilin_energy.player": "%1$s was struck by %2$s's Qilin energy",
 "death.attack.animalfolklore.azure_lightning": "%1$s was struck by the Azure Dragon's bolt", "death.attack.animalfolklore.azure_lightning.player": "%1$s was struck by a bolt called by %2$s",
 "death.attack.animalfolklore.laevateinn_fire": "%1$s was burned by Laevateinn", "death.attack.animalfolklore.laevateinn_fire.player": "%1$s was burned by %2$s's Laevateinn",
 "tooltip.animalfolklore.qilin_sword.0": "40% chance per hit for two random energies", "tooltip.animalfolklore.gungnir.0": "Right-click: throw it for 15 true damage; it returns to your hand", "tooltip.animalfolklore.gungnir.2": "Takes sword enchantments and Impaling · max enchantment level +3", "entity.animalfolklore.gungnir_thrown": "Gungnir", "death.attack.animalfolklore.gungnir_throw": "%1$s was impaled by Gungnir", "death.attack.animalfolklore.gungnir_throw.player": "%1$s was impaled by Gungnir thrown by %2$s",
 "tooltip.animalfolklore.qilin_staff.1": "Left-click: each swing sends golden and jade Qilin energy about 16 blocks",
 "tooltip.animalfolklore.black_tortoise_helmet.1": "Blocks the Black Tortoise's frost and cold damage", "tooltip.animalfolklore.vermilion_chestplate.1": "Blocks the Vermilion Bird's heat, fire damage -50%", "tooltip.animalfolklore.element.accessory": "%s damage dealt +5%%",
 "tooltip.animalfolklore.qilin_helmet.2": "Full Qilin set: blocks all four guardians' auras",
 "tooltip.animalfolklore.imugi_chestplate.0": "Full set: immune to poison",
}
NUM = [((k, a), b) for k, a, b in (
 ("tooltip.animalfolklore.black_tortoise_hammer.0", "피해 16", "피해 14 + 물 10"), ("tooltip.animalfolklore.white_tiger_claws.0", "피해 9", "피해 7 + 쇠 5"),
 ("tooltip.animalfolklore.azure_dragon_staff.1", "번개 피해 12", "마법 피해 9 + 바람 8"), ("tooltip.animalfolklore.azure_dragon_staff.2", "0.5초마다 피해 6", "0.5초마다 마법 4.5 + 바람 4"),
 ("tooltip.animalfolklore.thunder_orb_wand.0", "피해 9", "마법 6 + 바람 5"), ("tooltip.animalfolklore.thunder_orb_wand.1", "피해 6", "마법 4 + 바람 3"),
 ("tooltip.animalfolklore.imugi_spear.0", "피해 12", "피해 10 + 물 6"), ("jei.animalfolklore.info.imugi_spear.0", "피해 12", "피해 10 + 물 6"), ("tooltip.animalfolklore.qilin_staff.2", "피해 50", "마법 42 + 황금 18"))]
NUM_EN = [((k, a), b) for k, a, b in (
 ("tooltip.animalfolklore.black_tortoise_hammer.0", "16 damage", "14 + 10 water damage"), ("tooltip.animalfolklore.white_tiger_claws.0", "9 damage", "7 + 5 metal damage"),
 ("tooltip.animalfolklore.azure_dragon_staff.1", "12 lightning damage", "9 magic + 8 wind damage"), ("tooltip.animalfolklore.azure_dragon_staff.2", "6 damage every", "4.5 magic + 4 wind damage every"),
 ("tooltip.animalfolklore.thunder_orb_wand.0", "(9 damage)", "(6 magic + 5 wind damage)"), ("tooltip.animalfolklore.thunder_orb_wand.1", "(6 damage", "(4 magic + 3 wind damage"),
 ("tooltip.animalfolklore.imugi_spear.0", "12 damage", "10 + 6 water damage"), ("jei.animalfolklore.info.imugi_spear.0", "12 damage", "10 + 6 water damage"), ("tooltip.animalfolklore.qilin_staff.2", "50 damage", "42 magic + 18 gold damage"))]
STEP2 = {'14 + 물 5': '14 + 물 10', '7 + 쇠 3': '7 + 쇠 5', '9 + 바람 4': '9 + 바람 8', '4.5 + 바람 2': '4.5 + 바람 4', '6 + 바람 3': '6 + 바람 5', '4 + 바람 2': '4 + 바람 3', '10 + 물 3': '10 + 물 6', '42 + 황금 8': '42 + 황금 18', '14 + 5 water': '14 + 10 water', '7 + 3 metal': '7 + 5 metal', '9 magic + 4 wind': '9 magic + 8 wind', '4.5 magic + 2 wind': '4.5 magic + 4 wind', '(6 magic + 3 wind': '(6 magic + 5 wind', '(4 magic + 2 wind': '(4 magic + 3 wind', '10 + 3 water': '10 + 6 water', '42 magic + 8 gold': '42 magic + 18 gold'}
for lang, d in (("ko_kr", ko), ("en_us", en)):
    f = R + f"/assets/animalfolklore/lang/{lang}.json"; L = json.load(open(f, encoding="utf-8")); K = lang == "ko_kr"
    L.update(d)
    for old in ("tooltip.animalfolklore.element.weapon", "tooltip.animalfolklore.damage.gold"): L.pop(old, None)
    for a, b in ((x, y) for x, y in STEP2.items()):   # 2차: 속성 피해 올림
        for k, v in L.items():
            if k.startswith(("tooltip.", "jei.")) and a in v: L[k] = v = v.replace(a, b)
    for a, b in (NUM if K else NUM_EN):   # 무기 수치가 적힌 설명
        for k, v in L.items():
            if k.startswith(a[0]) and a[1] in v: L[k] = v.replace(a[1], b)
    for p in ("helmet", "chestplate", "winged_chestplate", "leggings", "boots"):
        L[f"tooltip.animalfolklore.qilin_{p}.1"] = "마법부여 최대 단계 +3" if K else "Max enchantment level +3"; L[f"tooltip.animalfolklore.qilin_{p}.2"] = d["tooltip.animalfolklore.qilin_helmet.2"]
    for p in ("helmet", "chestplate", "leggings", "boots"): L[f"tooltip.animalfolklore.frozen_orichalcum_{p}.0"] = "받는 냉기 피해 -15%" if K else "Cold damage taken -15%"
    if K:
        for k, v in L.items():
            if "칼바람" in v: L[k] = v.replace("칼바람이", "칼날참격이").replace("칼바람을", "칼날참격을").replace("칼바람과", "칼날참격과").replace("칼바람", "칼날참격")
            if k.startswith("jei.animalfolklore.info.frozen_orichalcum"): L[k] = v.replace("받는 냉기 피해 -15%·주는 냉기 피해 +5%", "받는 냉기 피해 -15%")
    L["jei.animalfolklore.info.frozen_orichalcum.0"] = L["jei.animalfolklore.info.frozen_orichalcum.0"].replace(", +5% cold dealt", "")
    open(f, "w", encoding="utf-8").write(json.dumps(L, ensure_ascii=False, indent=2) + "\n")
