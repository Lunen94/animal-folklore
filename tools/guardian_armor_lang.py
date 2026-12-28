# 진화 갑옷 16벌의 설명 줄 (2026-12-24 사용자 결정). divine_gear_gen.py·element_data.py 를 다시 돌렸다면 마지막에 실행: python3 tools/guardian_armor_lang.py
import json, os
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../src/main/resources/assets/animalfolklore/lang/")
T, G, I = "tooltip.animalfolklore.", "tooltip.animalfolklore.guardian.", "jei.animalfolklore.info."
OLD = ["heatproof_scale_armor", "bristle_fur_armor", "flowing_frost_helmet", "storm_feather_leggings", "thunder_storm_feather_leggings", "blazing_heatproof_scale_chestplate",
       "earth_turtle_flowing_frost_helmet", "luwu_bristle_fur_boots", "black_tortoise_helmet", "vermilion_chestplate", "vermilion_winged_chestplate", "azure_dragon_leggings", "white_tiger_boots",
       "qilin_helmet", "qilin_chestplate", "qilin_winged_chestplate", "qilin_leggings", "qilin_boots"]
S = {   # 갈래: (빨라지는 때, 상태 1, 상태 2, 피해)
 "ko_kr": {"water": ("물속에서 헤엄·공격 속도", "둔화 면역", "빙결 면역", "냉기 피해 면역"), "fire": ("몸에 불이 붙었거나 네더에 있으면 이동·공격 속도", "화상 면역", "시듦 면역", "화염 피해 면역"),
           "wind": ("비·뇌우 속에서 이동·공격 속도", "기절 면역", "마비 면역", "번개 피해 면역"), "metal": ("달리는 동안 이동·공격 속도", "출혈 면역", "속박 면역", "칼날참격·출혈 피해 면역")},
 "en_us": {"water": ("Swim and attack speed underwater", "Slowness immunity", "Freezing immunity", "Cold damage immunity"), "fire": ("Move and attack speed while burning or in the Nether", "Burning immunity", "Wither immunity", "Fire damage immunity"),
           "wind": ("Move and attack speed in rain and storms", "Stun immunity", "Paralysis immunity", "Lightning damage immunity"), "metal": ("Move and attack speed while sprinting", "Bleeding immunity", "Binding immunity", "Blade and bleeding damage immunity")}}
OWN = {
 "ko_kr": {"flowing_frost_helmet.0": "물속에서 숨을 쉰다", "earth_turtle_flowing_frost_helmet.0": "물속에서 숨을 쉰다", "black_tortoise_helmet.0": "숨이 줄지 않는다", "qilin_helmet.0": "숨이 줄지 않는다",
   "vermilion_chestplate.0": "쓰러지면 체력 40%로 다시 일어난다 (5분에 한 번)", "qilin_chestplate.0": "쓰러지면 체력 40%로 다시 일어난다 (5분에 한 번)",
   "vermilion_winged_chestplate.0": "쓰러지면 다시 일어난다 (5분에 한 번), 겉날개처럼 난다", "qilin_winged_chestplate.0": "쓰러지면 다시 일어난다 (5분에 한 번), 겉날개처럼 난다",
   "vermilion_winged_chestplate.1": "활공 중 스페이스: 날갯짓 가속, 불꽃 자취·화염 저항", "qilin_winged_chestplate.1": "활공 중 스페이스: 날갯짓 가속, 불꽃 자취·화염 저항",
   "azure_dragon_leggings.0": "공중에서 스페이스: 구름을 밟고 한 번 더 뛴다", "qilin_leggings.0": "공중에서 스페이스: 구름을 밟고 한 번 더 뛴다",
   "white_tiger_boots.0": "한 칸 반을 그냥 오른다, 낙하 피해 없음", "qilin_boots.0": "한 칸 반을 그냥 오른다, 낙하 피해 없음",
   "white_tiger_boots.1": "공격력 +2, 때리면 15% 확률로 출혈 5초, 출혈 중인 적에게 주는 피해 +15%", "qilin_boots.1": "공격력 +2, 때리면 20% 확률로 출혈 5초, 출혈 중인 적에게 주는 피해 +20%"},
 "en_us": {"flowing_frost_helmet.0": "Breathe underwater", "earth_turtle_flowing_frost_helmet.0": "Breathe underwater", "black_tortoise_helmet.0": "Air never runs out", "qilin_helmet.0": "Air never runs out",
   "vermilion_chestplate.0": "Rise again with 40% health when slain (every 5 min)", "qilin_chestplate.0": "Rise again with 40% health when slain (every 5 min)",
   "vermilion_winged_chestplate.0": "Rise again when slain (every 5 min), glides like an elytra", "qilin_winged_chestplate.0": "Rise again when slain (every 5 min), glides like an elytra",
   "vermilion_winged_chestplate.1": "Space while gliding: wing boost, fire trail and fire resistance", "qilin_winged_chestplate.1": "Space while gliding: wing boost, fire trail and fire resistance",
   "azure_dragon_leggings.0": "Space in mid-air: jump once more off a cloud", "qilin_leggings.0": "Space in mid-air: jump once more off a cloud",
   "white_tiger_boots.0": "Step up one and a half blocks, no fall damage", "qilin_boots.0": "Step up one and a half blocks, no fall damage",
   "white_tiger_boots.1": "Melee hits have a 25% chance to bleed for 3 s", "qilin_boots.1": "Melee hits have a 25% chance to bleed for 3 s"}}
JEI = {
 "ko_kr": {"heatproof_scale_armor.2": "화상·시듦 면역 확률과 화염 피해 감소가 단계마다 오른다. 필방의 흰 부리 → 주작의 혼 → 기린의 혼 순서로 진화한다.",
   "bristle_fur_armor.2": "출혈·속박 면역 확률과 칼날참격·출혈 피해 감소가 단계마다 오른다. 육오의 발톱 → 백호의 혼 → 기린의 혼 순서로 진화한다.",
   "flowing_frost_armor.1": "물속에서 숨 쉰다. 둔화·빙결 면역 확률과 냉기 피해 감소가 단계마다 오른다. 대지거북의 심장 → 현무의 혼 → 기린의 혼 순서로 진화한다.",
   "storm_feather_armor.1": "기절·마비 면역 확률과 번개 피해 감소가 단계마다 오른다. 번개폭풍의 하늘깃털바지 + 청룡의 혼 → 청룡의 각반.",
   "storm_feather_armor.2": "폭풍 바지: 방어 6·강도 2.5, 번개폭풍 바지: 방어 7·강도 3.25. 불에 타지 않음."},
 "en_us": {"heatproof_scale_armor.2": "Burning and wither immunity chance and fire damage reduction grow with each tier. Evolves with Bifang's white beak, then the Vermilion Bird's soul, then the Qilin's soul.",
   "bristle_fur_armor.2": "Bleeding and binding immunity chance and blade damage reduction grow with each tier. Evolves with Luwu's claw, then the White Tiger's soul, then the Qilin's soul.",
   "flowing_frost_armor.1": "Breathe underwater. Slowness and freezing immunity chance and cold damage reduction grow with each tier. Evolves with the earth turtle's heart, then the Black Tortoise's soul, then the Qilin's soul.",
   "storm_feather_armor.1": "Stun and paralysis immunity chance and lightning damage reduction grow with each tier. Evolves with the raiju's thunder orb, then the Azure Dragon's soul, then the Qilin's soul.",
   "storm_feather_armor.2": "Storm: 6 armor, 2.5 toughness. Thunderstorm: 7 armor, 3.25 toughness. Fireproof."}}
for lang, ko in (("ko_kr", True), ("en_us", False)):
    L = json.load(open(R + lang + ".json", encoding="utf-8"))
    for k in OLD:
        for i in range(4): L.pop(f"{T}{k}.{i}", None)
    for e, (h, a, b, d) in S[lang].items():
        L.update({f"{G}{e}.haste": h + " +%s%%", f"{G}{e}.status1": a + " +%s%%", f"{G}{e}.status2": b + " +%s%%", f"{G}{e}.damage": d + " +%s%%"})
    L[G + "enchant"] = "마법부여 최대 단계 +%s" if ko else "Max enchantment level +%s"
    L[G + "knockback"] = "밀치기 저항 +%s%%" if ko else "Knockback resistance +%s%%"
    L.update({T + k: v for k, v in OWN[lang].items()}); L.update({I + k: v for k, v in JEI[lang].items()})
    open(R + lang + ".json", "w", encoding="utf-8").write(json.dumps(L, ensure_ascii=False, indent=2) + "\n")
