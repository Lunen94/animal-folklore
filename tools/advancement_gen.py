#!/usr/bin/env python3
"""발전과제: 제작 진행 순서를 알려 주는 탭 넷 (사용자 요청 2026-12-26).

- 아래 TABS 만 고치고 다시 돌리면 된다: python3 tools/advancement_gen.py
- 재료와 개수는 조합법(recipe/*.json)에서, 얻는 곳은 전리품 표와 백택의 도감 힌트에서 가져온다 → 조합법이 바뀌면 다시 돌린다.
- 달성 조건은 전부 '그 아이템을 가방에 넣기'. 아이템이 여럿이면 하나만 있어도 된다 (all=True 면 모두).
"""
import glob, json, os, re, shutil
from collections import OrderedDict
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__))); R = os.path.join(ROOT, "src/main/resources"); D = os.path.join(R, "data/animalfolklore"); NS = "animalfolklore"
LANG = {l: json.load(open(f"{R}/assets/{NS}/lang/{l}.json"), object_pairs_hook=OrderedDict) for l in ("ko_kr", "en_us")}
KO = LANG["ko_kr"]; PRE = f"advancements.{NS}."
VBLOCK = set("chest obsidian sunflower glowstone copper_block white_wool black_wool iron_block diamond_block barrel brown_mushroom red_mushroom crimson_stem warped_stem bone_block stone bamboo".split())

def tkey(i):
    ns, n = i.split(":")
    if ns == "minecraft": return ("block." if n in VBLOCK else "item.") + "minecraft." + n
    for p in ("item.", "block."):
        if p + NS + "." + n in KO: return p + NS + "." + n
    raise SystemExit("이름 없음 " + i)
SRC = {}
for f in glob.glob(f"{D}/loot_table/entities/*.json"):
    for n in re.findall(r'"name": *"animalfolklore:(\w+)"', open(f).read()): SRC.setdefault(n, set()).add(os.path.basename(f)[:-5])
# 전리품 표에 없는 것 (코드가 준다)
SRC.update(mermaid_scale={"mermaid"}, gungnir={"odin"}, odin_helm={"odin"}, odin_cloak={"odin"}, shun_essence={"shun"})
SRC["jangseung_wood"] = {"jangseung"}; SRC["hel_bone"] = {"hel_dead"}; SRC["upir_blood"] = {"upir"}
REC = {}
for f in sorted(glob.glob(f"{D}/recipe/*.json")):
    d = json.load(open(f)); r = d.get("result"); r = r if isinstance(r, str) else (r or {}).get("id", "")
    ing = OrderedDict()
    def put(v, n=1):
        v = v[0] if isinstance(v, list) else v; v = v if isinstance(v, str) else ("#" + v["tag"] if "tag" in v else v["item"]); ing[v] = ing.get(v, 0) + n
    if "key" in d:
        for k, v in d["key"].items(): put(v, sum(x.count(k) for x in d["pattern"]))
    elif "ingredients" in d: [put(v) for v in d["ingredients"]]
    elif "smithing" in d["type"]: put(d["base"]); put(d["addition"])
    else: continue
    REC.setdefault(r, (d["type"], ing))

T, G, C = "task", "goal", "challenge"
def set_(p, *q): return [f"{p}_{x}" for x in (q or ("helmet", "chestplate", "leggings", "boots"))]
# (이름, 부모, 아이템들, 틀, 한국어 제목, 한국어 한마디, 영어 제목, 영어 한마디)
TABS = OrderedDict()
TABS["gear"] = ("minecraft:block/dark_prismarine", "baekdaek_bestiary", "설화 장비: 사방신의 길", "네 방위의 소재 → 다이아 장비 강화 → 중간보스 → 사방신 → 기린 순서로 올라간다", "Folklore Gear: Path of the Four Guardians", "Four materials, diamond upgrades, mid-bosses, guardians, then the Qilin", [
  ("ink_silk", None, ["ink_silk"], T, "북쪽: 먹빛 물비단", "현무의 길 첫걸음", "North: Ink Silk", "First step on the Black Tortoise's path"),
  ("ink_silk_armor", "ink_silk", set_("ink_silk"), T, "물비단 한 벌", "먹빛 물비단으로 방어구를 짓는다", "Dressed in Ink Silk", "Make armor out of ink silk"),
  ("north_1", "ink_silk", ["flowing_frost_helmet"], T, "먹빛 물 비단 투구", "다이아 투구에 물비단을 씌운다", "Flowing Silk Helmet", "Wrap a diamond helmet in ink silk"),
  ("north_2", "north_1", ["earth_turtle_flowing_frost_helmet"], G, "대지거북의 힘", "아스피도켈론을 쓰러뜨리고 투구를 한 단계 올린다", "Strength of the Earth Turtle", "Defeat the Aspidochelone and raise the helmet"),
  ("north_3", "north_2", ["black_tortoise_helmet"], G, "현무의 투구", "북방의 수호신이 깃든 투구", "Helm of the Black Tortoise", "The guardian of the north dwells within"),
  ("north_4", "north_3", ["qilin_helmet"], C, "기린의 투구", "북쪽 길의 끝", "Helm of the Qilin", "The end of the northern path"),
  ("heat_scale", None, ["heat_scale"], T, "남쪽: 내열 비늘", "주작의 길 첫걸음", "South: Heatproof Scale", "First step on the Vermilion Bird's path"),
  ("heat_scale_armor", "heat_scale", set_("heat_scale"), T, "내열 비늘 한 벌", "내열 비늘로 방어구를 짓는다", "Dressed in Scales", "Make armor out of heatproof scales"),
  ("south_1", "heat_scale", ["heatproof_scale_chestplate"], T, "불타는 내열 비늘 갑옷", "다이아 흉갑에 내열 비늘을 입힌다", "Burning Scale Chestplate", "Cover a diamond chestplate in scales"),
  ("south_2", "south_1", ["blazing_heatproof_scale_chestplate"], G, "필방의 힘", "필방을 쓰러뜨리고 갑옷을 한 단계 올린다", "Strength of the Bifang", "Defeat the Bifang and raise the chestplate"),
  ("south_3", "south_2", ["vermilion_chestplate"], G, "주작의 갑옷", "남방의 수호신이 깃든 갑옷", "Chestplate of the Vermilion Bird", "The guardian of the south dwells within"),
  ("south_wing", "south_3", ["vermilion_winged_chestplate"], C, "날개 돋친 주작의 갑옷", "주작의 갑옷에 불사조 날개를 단다. 둘에 붙어 있던 마법은 모두 이어진다", "Winged Vermilion Cuirass", "Graft phoenix wings onto the chestplate. Enchantments of both carry over"),
  ("south_4", "south_3", ["qilin_chestplate", "qilin_winged_chestplate"], C, "기린의 갑옷", "남쪽 길의 끝", "Chestplate of the Qilin", "The end of the southern path"),
  ("sky_feather", None, ["sky_feather"], T, "동쪽: 하늘 깃털", "청룡의 길 첫걸음", "East: Sky Feather", "First step on the Azure Dragon's path"),
  ("sky_feather_armor", "sky_feather", set_("sky_feather"), T, "하늘 깃털 한 벌", "하늘 깃털로 방어구를 짓는다", "Dressed in Feathers", "Make armor out of sky feathers"),
  ("east_1", "sky_feather", ["storm_feather_leggings"], T, "폭풍의 하늘깃털바지", "다이아 각반에 하늘 깃털을 단다", "Storm Feather Leggings", "Line diamond leggings with sky feathers"),
  ("east_2", "east_1", ["thunder_storm_feather_leggings"], G, "라이주의 힘", "라이주를 쓰러뜨리고 바지를 한 단계 올린다", "Strength of the Raiju", "Defeat the Raiju and raise the leggings"),
  ("east_3", "east_2", ["azure_dragon_leggings"], G, "청룡의 각반", "동방의 수호신이 깃든 각반", "Leggings of the Azure Dragon", "The guardian of the east dwells within"),
  ("east_4", "east_3", ["qilin_leggings"], C, "기린의 각반", "동쪽 길의 끝", "Leggings of the Qilin", "The end of the eastern path"),
  ("bristle_fur", None, ["bristle_white_fur"], T, "서쪽: 쇠바늘 흰털", "백호의 길 첫걸음", "West: Bristle White Fur", "First step on the White Tiger's path"),
  ("bristle_fur_armor", "bristle_fur", set_("bristle_white_fur"), T, "쇠바늘 흰털 한 벌", "쇠바늘 흰털로 방어구를 짓는다", "Dressed in Fur", "Make armor out of bristle fur"),
  ("west_1", "bristle_fur", ["bristle_fur_boots"], T, "쇠바늘 흰털 신발", "다이아 부츠에 흰털을 두른다", "Bristle Fur Boots", "Wrap diamond boots in fur"),
  ("west_2", "west_1", ["luwu_bristle_fur_boots"], G, "육오의 힘", "육오를 쓰러뜨리고 신발을 한 단계 올린다", "Strength of the Luwu", "Defeat the Luwu and raise the boots"),
  ("west_3", "west_2", ["white_tiger_boots"], G, "백호의 신발", "서방의 수호신이 깃든 신발", "Boots of the White Tiger", "The guardian of the west dwells within"),
  ("west_4", "west_3", ["qilin_boots"], C, "기린의 신발", "서쪽 길의 끝", "Boots of the Qilin", "The end of the western path"),
  ("soul_1", None, ["lesser_four_soul"], T, "검의 길: 소혼", "네 방위의 소재를 하나씩 모아 혼을 빚는다", "Way of the Sword: Lesser Soul", "Bring together one material from each direction"),
  ("sword_1", "soul_1", ["lesser_guardian_sword"], T, "소혼검", "다이아 검에 소혼을 담는다", "Lesser Soul Sword", "Bind the lesser soul to a diamond sword"),
  ("soul_2", "sword_1", ["guardian_soul"], G, "수호혼", "중간보스 넷을 모두 쓰러뜨려야 빚을 수 있다", "Guardian Soul", "All four mid-bosses must fall"),
  ("sword_2", "soul_2", ["guardian_sword"], G, "수호신 검", "소혼검에 수호혼을 담는다", "Guardian Sword", "Bind the guardian soul to the blade"),
  ("soul_3", "sword_2", ["four_guardian_soul"], G, "사방혼", "사방신의 혼 넷을 하나로 합친다", "Soul of the Four", "Merge the souls of the four guardians"),
  ("sword_3", "soul_3", ["four_guardian_sword"], G, "사방신 검", "수호신 검에 사방혼을 담는다", "Sword of the Four Guardians", "Bind the soul of the four to the blade"),
  ("soul_4", "sword_3", ["qilin_soul"], G, "기린의 혼", "사방신 장비와 검을 기린 장비로 올리는 마지막 혼", "Soul of the Qilin", "The last soul, for armor and sword alike"),
  ("sword_4", "soul_4", ["qilin_sword"], C, "기린검", "검의 길 끝에 선 검", "Qilin Sword", "The blade at the end of the way"),
])
def boss(d, pre, mid_item, mid_ko, mid_en, midset, midset_ko, midset_en, midw, spirit, god_ko, god_en, guard, gset_ko, gset_en, godw, soul):
    n = d
    return [(n + "_mid", None, [mid_item], G, mid_ko + " 사냥", pre[0], mid_en + " Hunter", pre[1]),
        (n + "_mid_armor", n + "_mid", set_(midset), T, midset_ko, "중간보스의 소재로 지은 방어구", midset_en, "Armor made from the mid-boss's remains"),
        (n + "_mid_weapon", n + "_mid", midw[0], T, midw[1], midw[2], midw[3], midw[4]),
        (n + "_god", n + "_mid", [spirit], C, god_ko + " 토벌", mid_ko + " 다음 상대. 진기는 혼·갑주·무기의 재료이고 먹으면 체력이 는다", god_en + " Slain", "Next after the " + mid_en + ". Its spirit makes souls, armor and weapons"),
        (n + "_soul", n + "_god", [soul], G, god_ko + "의 혼", "앞 단계 장비를 " + god_ko + " 장비로 올리는 혼", "Soul of the " + god_en, "Raises the earlier gear to guardian gear"),
        (n + "_god_armor", n + "_god", set_(guard), G, gset_ko, "신수의 소재로 지은 갑주", gset_en, "Armor made from a divine beast"),
        (n + "_god_weapon", n + "_god", [godw[0]], G, godw[1], "신수의 힘을 담은 무기", godw[2], "A weapon holding a divine beast's power")]
TABS["guardian"] = ("minecraft:block/chiseled_quartz_block", "four_guardian_soul", "수호신 사냥", "중간보스 넷 → 사방신 넷 → 기린. 방위마다 중간보스를 먼저 쓰러뜨린다", "Guardian Hunt", "Four mid-bosses, four guardians, then the Qilin", 
  boss("north", ("북쪽의 중간보스", "Mid-boss of the north"), "earth_turtle_heart", "아스피도켈론", "Aspidochelone", "earth_turtle", "대지거북 등딱지 갑주", "Earth Turtle Armor", (["earth_turtle_shield"], "대지거북의 방패", "등딱지로 만든 방패", "Earth Turtle Shield", "A shield made of carapace"), "black_tortoise_spirit", "현무", "Black Tortoise", "black_tortoise_guard", "현무 갑주", "Black Tortoise Armor", ("black_tortoise_hammer", "현무 전투망치", "Black Tortoise Hammer"), "black_tortoise_soul") +
  boss("east", ("동쪽의 중간보스", "Mid-boss of the east"), "raiju_thunder_orb", "라이주", "Raiju", "raiju_hide", "라이주 가죽 갑주", "Raiju Hide Armor", (["thunder_orb_wand", "thunder_orb_necklace"], "번개를 손에", "번개 구슬로 완드나 목걸이를 만든다", "Lightning in Hand", "Make a wand or a necklace from the orb"), "azure_dragon_spirit", "청룡", "Azure Dragon", "azure_dragon_guard", "청룡 갑주", "Azure Dragon Armor", ("azure_dragon_staff", "청룡 스테프", "Azure Dragon Staff"), "azure_dragon_soul") +
  boss("south", ("남쪽의 중간보스", "Mid-boss of the south"), "bifang_white_beak", "필방", "Bifang", "bifang_flame", "필방 불깃 갑주", "Bifang Flame Armor", (["bifang_flame_fan"], "필방의 불깃 부채", "불길을 부치는 부채", "Bifang Flame Fan", "A fan that blows fire"), "vermilion_spirit", "주작", "Vermilion Bird", "vermilion_guard", "주작 갑주", "Vermilion Bird Armor", ("vermilion_bow", "주작 활", "Vermilion Bow"), "vermilion_soul") +
  boss("west", ("서쪽의 중간보스", "Mid-boss of the west"), "luwu_claw", "육오", "Luwu", "luwu_pelt", "육오 털가죽 갑주", "Luwu Pelt Armor", (["luwu_claw_battleaxe"], "육오의 발톱 전투도끼", "발톱을 날로 세운 도끼", "Luwu Claw Battleaxe", "An axe edged with claws"), "white_tiger_spirit", "백호", "White Tiger", "white_tiger_guard", "백호 갑주", "White Tiger Armor", ("white_tiger_claws", "백호 클로", "White Tiger Claws"), "white_tiger_soul") + [
  ("four", None, ["black_tortoise_spirit", "azure_dragon_spirit", "vermilion_spirit", "white_tiger_spirit"], C, "사방신의 진기 넷", "넷을 모두 모으면 엔드의 떠 있는 신전에서 기린을 만날 수 있다. 먹지 말고 남겨 둘 것", "Four Spirits", "Gather all four to meet the Qilin in the End. Do not eat them"),
  ("qilin", "four", ["qilin_spirit"], C, "기린 토벌", "사방의 한가운데를 다스리는 신수", "Qilin Slain", "The beast that rules the center"),
  ("qilin_armor", "qilin", set_("qilin_guard"), C, "기린 갑주", "기린의 비늘로 지은 갑주", "Qilin Armor", "Armor made of qilin scales"),
  ("qilin_staff", "qilin", ["qilin_staff"], C, "기린 지팡이", "기린의 뿔로 깎은 지팡이", "Qilin Staff", "A staff carved from qilin horn"),
  ("fiend_1", None, ["taotie_jar"], G, "사흉: 도철", "봉인 사당 아래의 흉수. 증표로 항아리를 만든다", "Four Perils: Taotie", "A fiend under a sealed shrine"),
  ("fiend_2", "fiend_1", ["taowu_tusk_mask"], G, "사흉: 도올", "두 번째 봉인 사당", "Four Perils: Taowu", "The second shrine"),
  ("fiend_3", "fiend_2", ["qiongqi_plunder_gauntlet"], G, "사흉: 궁기", "세 번째 봉인 사당", "Four Perils: Qiongqi", "The third shrine"),
  ("fiend_4", "fiend_3", ["hundun_hole"], G, "사흉: 혼돈", "네 번째 봉인 사당", "Four Perils: Hundun", "The fourth shrine"),
  ("shun", "fiend_4", ["shun_essence"], C, "순임금의 시험", "사흉의 증표 넷을 지니고 하늘 아래 서면 찾아온다", "Trial of Emperor Shun", "Stand beneath the sky with all four tokens"),
])
TABS["norse"] = ("minecraft:block/blackstone", "gungnir", "북쪽 신화의 길", "네더의 드베르그 마을에서 신화의 금속을 얻고, 거인과 신에게 차례로 도전한다", "Road of the Norse Myths", "Find mythic metal in the Nether, then challenge giants and gods", [
  ("metal", None, ["orichalcum_ingot", "adamantite_ingot"], T, "신화의 금속", "광맥이 없다: 드베르그와 교환하거나, 마을 상자를 뒤지거나, 파프니르를 쓰러뜨린다", "Mythic Metal", "No ore exists: trade with dvergar, search their chests, or slay Fafnir"),
  ("draugr", "metal", ["frozen_armor_shard"], T, "얼어붙은 전사", "드라우그의 갑주 조각을 모은다", "Frozen Warrior", "Gather shards of draugr armor"),
  ("frozen_armor", "draugr", set_("frozen_orichalcum"), G, "오리할콘 전쟁갑옷", "얼어붙은 조각을 오리할콘으로 잇는다", "Orichalcum War Armor", "Join the frozen shards with orichalcum"),
  ("frozen_mace", "draugr", ["frozen_war_mace"], G, "얼어붙은 전쟁둔기", "서리뼈로 만든 둔기", "Frozen War Mace", "A mace of frost bone"),
  ("imugi", "metal", ["imugi_metalhide"], G, "이무기의 금속가죽", "이무기의 가죽에 아다만타이트를 입힌다", "Imugi Metalhide", "Coat imugi hide in adamantite"),
  ("imugi_armor", "imugi", set_("imugi"), G, "이무기 가죽 갑옷", "용이 되지 못한 뱀의 갑옷", "Imugi Armor", "Armor of the serpent that never became a dragon"),
  ("imugi_spear", "imugi", ["imugi_spear"], C, "이무기 창", "독니를 날로 세운 창", "Imugi Spear", "A spear edged with fangs"),
  ("jormungandr", None, ["jormungandr_scale"], C, "요르문간드 토벌", "세계를 휘감은 뱀", "Jormungandr Slain", "The serpent that encircles the world"),
  ("venom_scale", "jormungandr", ["jormungandr_venom_scale"], T, "맹독비늘", "비늘을 네더라이트 파편에 물린다", "Venom Scale", "Fuse scales with netherite scrap"),
  ("venom_armor", "venom_scale", set_("jormungandr"), C, "요르문간드의 맹독갑옷", "네더라이트 방어구를 한 단계 올린다", "Jormungandr's Venom Armor", "Raise netherite armor one step"),
  ("surtr", None, ["surtr_shard"], C, "수르트 토벌", "불꽃 거인을 쓰러뜨리고 검 조각을 얻는다", "Surtr Slain", "Fell the fire giant and take a shard of his sword"),
  ("surtr_ember", "surtr", ["surtr_ember"], T, "수르트의 불꽃조각", "검 조각을 네더라이트 파편에 물린다", "Surtr's Ember", "Fuse the shards with netherite scrap"),
  ("laevateinn", "surtr_ember", ["laevateinn"], C, "레바테인", "네더라이트 검에 불꽃 거인의 불을 담는다", "Laevateinn", "Bind the giant's fire to a netherite sword"),
  ("world_root", "surtr", ["gnawed_root"], G, "갉힌 세계수 뿌리", "위그드라실 제단에 바치면 뿌리 방이 열린다 (수르트와 요르문간드를 둘 다 쓰러뜨린 뒤)", "Gnawed World Root", "Offer it at the Yggdrasil altar once Surtr and Jormungandr are dead"),
  ("nidhogg", "world_root", ["nidhogg_scale"], C, "니드호그 토벌", "세계수 뿌리를 갉는 용", "Nidhogg Slain", "The dragon that gnaws the root"),
  ("gleipnir", None, ["gleipnir_fragment"], T, "글레이프니르 조각", "네더에서 쓰면 묶여 있던 펜리르가 풀려난다", "Gleipnir Fragment", "Use it in the Nether to unbind Fenrir"),
  ("fenrir", "gleipnir", ["fenrir_fang"], C, "펜리르 토벌", "신의 손을 문 늑대", "Fenrir Slain", "The wolf that bit off a god's hand"),
  ("hel", "fenrir", ["hel_crown"], C, "헬 토벌", "나글파르 갑판의 저승 여왕", "Hel Slain", "Queen of the dead on Naglfar's deck"),
  ("loki_bond", "hel", ["loki_bond"], G, "로키의 결박", "나글파르의 키 12블록 안에서 쓰면 로키가 배에 오른다", "Loki's Bond", "Use it within 12 blocks of Naglfar's helm"),
  ("loki", "loki_bond", ["loki_mask"], C, "로키 토벌", "변신하는 장난의 신", "Loki Slain", "The shapeshifting trickster"),
  ("thor", None, ["mjolnir"], C, "묠니르", "토르를 쓰러뜨린 증표. 지니고 가면 오딘이 자격을 인정한다", "Mjolnir", "Proof of victory over Thor. Odin will accept its bearer"),
  ("odin", "thor", ["gungnir", "odin_helm", "odin_cloak"], C, "오딘의 유산", "왕좌의 오딘을 쓰러뜨리면 궁니르·투구·망토 가운데 하나를 준다", "Legacy of Odin", "Odin yields his spear, helm or cloak"),
  ("barding", "odin", ["sleipnir_rune_barding"], G, "룬 마갑", "니드호그의 비늘과 귀환의 룬으로 두른 마갑", "Rune Barding", "Barding of Nidhogg's scales and the return rune"),
])
TABS["craft"] = ("minecraft:block/spruce_planks", "celestial_bow", "장신구·무기·탈것", "곁가지로 만들어 두면 좋은 것들", "Trinkets, Weapons and Vessels", "Side projects worth making", [
  ("claw", None, ["cursed_claw_blade"], T, "저주받은 손톱 칼", "철검이 있으면 곧바로 노려 볼 첫 무기", "Cursed Claw Blade", "A first weapon, one iron sword away"),
  ("tusk", "claw", ["troll_tusk_sword"], T, "트롤의 엄니검", "철검에 엄니를 박는다", "Troll Tusk Sword", "Set tusks into an iron sword"),
  ("nail", "tusk", ["qalupalik_nail_sword"], T, "칼루팔릭 손톱검", "물가 마녀의 손톱을 날로", "Qalupalik Nail Sword", "The nails of the shore hag"),
  ("whip", "nail", ["black_silk_whip"], T, "검은 비단 채찍", "물비단을 꼬아 만든 채찍", "Black Silk Whip", "A whip of braided ink silk"),
  ("sickle", "claw", ["sin_orb"], T, "죄악의 구슬", "사신의 낫에 박힐 구슬", "Orb of Sin", "The orb for the reaper's scythe"),
  ("scythe", "sickle", ["reaper_scythe"], C, "사신의 낫", "저승사자의 명부와 피 묻은 낫을 잇는다", "Reaper's Scythe", "Join the register of the dead to a bloody sickle"),
  ("harpy_bow", "claw", ["celestial_bow"], G, "천상의 궁", "화살이 두 발 나가는 활", "Celestial Bow", "A bow that looses two arrows"),
  ("hellspear", "claw", ["hellfire_spear"], T, "지옥불꽃 창", "화서의 앞니를 촉으로", "Hellfire Spear", "Tipped with fire rat incisors"),
  ("clover", None, ["four_leaf_clover_ring"], T, "네잎클로버 반지", "첫 장신구", "Four-leaf Clover Ring", "A first trinket"),
  ("antler", "clover", ["lucky_antler_charm"], T, "행운의 뿔 부적", "잭알로프의 뿔로 엮은 부적", "Lucky Antler Charm", "Woven from jackalope antlers"),
  ("fangs", "antler", ["chupacabra_necklace"], T, "추파카브라 송곳니 목걸이", "송곳니 셋을 꿴 목걸이", "Chupacabra Fang Necklace", "Three fangs on a string"),
  ("tear", "clover", ["mermaid_tear_bracelet"], G, "인어의 눈물 팔찌", "인어의 눈물로 만든다. 인어에게 물고기를 주면 가끔 흘린다", "Mermaid Tear Bracelet", "Made with mermaid tears. Give a mermaid fish and she may shed one"),
  ("norigae", "clover", ["spirit_norigae"], G, "영혼 노리개", "부적 칸에 걸고 영물이 될 몹을 잡으면 혼이 쌓인다", "Spirit Norigae", "Wear it and gather the souls of the beasts you fell"),
  ("simurgh", "antler", ["simurgh_feather_necklace"], T, "시무르그의 품", "시무르그의 깃과 가스트의 눈물을 꿴 목걸이. 상처가 천천히 아문다", "Under the Simurgh's Wing", "A necklace of simurgh feathers and a ghast tear. Wounds slowly close"),
  ("chain", "antler", ["krampus_chain_bracelet"], T, "겨울밤의 사슬", "크람푸스의 사슬 고리를 엮은 팔찌. 때리면 가끔 묶인다", "Chains of a Winter Night", "A bracelet of Krampus chain links. Hits sometimes bind"),
  ("warden", "antler", ["hell_warden_belt"], T, "헬의 문지기", "가름의 핏빛 목줄에 무스펠의 불씨를 박은 허리띠", "Keeper of Hel's Gate", "Garm's collars set with embers of Muspelheim"),
  ("spurs", "antler", ["pooka_hoof_spurs"], T, "바람을 타는 말발굽", "켄타우로스의 말털과 푸카의 갈기로 만든 박차", "Hooves on the Wind", "Spurs of centaur horsehair and pooka mane"),
  ("wind_sickle", "antler", ["kamaitachi_sickle"], T, "바람을 베는 낫", "카마이타치의 낫발톱으로 만든 낫. 휘두르면 칼바람이 난다", "Sickle of the Wind", "Made from kamaitachi claws. Swings loose a cutting wind"),
  ("horns", "antler", ["wendigo_antler_helmet"], T, "굶주린 뿔", "웬디고의 언 뿔을 세운 투구", "Hungry Horns", "A helmet crowned with frozen wendigo antlers"),
  ("post_shield", "antler", ["jangseung_shield"], T, "길목 지킴이", "장승의 오래된 목재로 짠 방패", "Crossroads Guardian", "A shield of old jangseung wood"),
  ("odd_shoes", "antler", ["ampaengi_odd_shoes"], T, "짝이 안 맞아", "암팽이가 훔쳐 간 신발 두 짝으로 만든 신", "Not a Pair", "Shoes from two that ampaengi stole"),
  ("umbrella", "antler", ["karakasa_umbrella"], T, "외다리 우산", "대나무와 종이로 만든 우산. 높은 곳에서 펼쳐 보자", "One-legged Umbrella", "An umbrella of bamboo and paper. Try it from somewhere high"),
  ("centaur", "antler", ["centaur_bow"], T, "달리는 활", "켄타우로스의 말털로 시위를 건 활. 타거나 달리며 쏘면 더 아프다", "The Galloping Bow", "Strung with centaur horsehair. Hits harder from the saddle or on the run"),
  ("dagger", "antler", ["black_shuck_dagger"], T, "등 뒤의 그림자", "블랙 샥의 털로 감은 단검. 뒤에서 노려라", "Shadow at Your Back", "A dagger wrapped in black shuck fur. Strike from behind"),
  ("red_spear", "antler", ["curupira_mane_spear"], T, "숲의 붉은 창", "쿠루피라의 갈기를 묶은 창. 숲에서 더 세다", "Red Spear of the Woods", "Tied with curupira mane. Stronger among trees"),
  ("wolf_armor", "antler", ["werewolf_pelt_helmet", "werewolf_pelt_chestplate", "werewolf_pelt_leggings", "werewolf_pelt_boots"], T, "늑대의 밤", "늑대인간의 털가죽으로 지은 옷. 밤에 깨어난다", "Night of the Wolf", "Clothes of werewolf pelt that wake at night"),
  ("serpent_ring", "clover", ["basilisk_crown_ring"], T, "뱀왕의 반지", "바실리스크의 볏을 물린 반지. 독과 시듦을 버틴다", "Ring of the Serpent King", "Set with a basilisk crest. Shrugs off poison and wither"),
  ("comb_charm", "clover", ["cockatrice_comb_charm"], T, "굳지 않는 몸", "코카트리스의 볏으로 엮은 부적", "Never Petrified", "A charm of cockatrice combs"),
  ("golden_wings", "clover", ["garuda_golden_wings"], G, "새들의 왕처럼", "가루다의 금빛 깃을 엮은 날개. 공중에서 웅크려 보자", "Like the King of Birds", "Wings of garuda feathers. Try sneaking in the air"),
  ("fox_bead", "clover", ["gumiho_bead_charm"], T, "여우의 속삭임", "구미호의 여우구슬을 엮은 장식", "Whispers of the Fox", "An ornament of gumiho beads"),
  ("worm_bracelet", "clover", ["worm_hide_bracelet"], T, "고비의 붉은 악몽", "알르고이 코르코이의 가죽을 감은 팔찌. 때리면 독과 전기가 옮는다", "Red Nightmare of the Gobi", "A bracelet of death worm hide. Hits spread venom and sparks"),
  ("radiant_mantle", "clover", ["humbaba_radiant_mantle"], G, "일곱 겹의 빛", "훔바바가 둘렀던 광휘를 걸친다. 세게 맞으면 한 겹씩 벗겨진다", "Seven Layers of Light", "Wear the radiance of Humbaba. Hard hits strip it layer by layer"),
  ("humbaba_face", "clover", ["humbaba_face_charm"], G, "액막이 얼굴", "옛사람들이 문가에 걸던 훔바바의 얼굴. 적이 벽 너머로 보인다", "Face Against Evil", "The face the ancients hung by their doors. Enemies show through walls"),
  ("cedar_bow", "antler", ["cedar_forest_longbow"], G, "삼나무 숲의 수호자", "훔바바의 광휘를 두른 장궁. 숲에서 더 세다", "Guardian of the Cedar Forest", "A longbow wrapped in Humbaba's radiance, stronger in the woods"),
  ("gale_blades", "antler", ["qiongqi_gale_blades"], G, "바람을 가르는 두 날", "궁기의 날개깃으로 벼린 쌍검. 상대의 힘을 빼앗는다", "Two Blades of Wind", "Twin blades of qiongqi wings that steal the foe's strength"),
  ("tusk_greatsword", "antler", ["taowu_tusk_greatsword"], G, "물러서지 않는 엄니", "도올의 엄니를 통째로 세운 대검. 다칠수록 매섭다", "The Tusk That Never Retreats", "A greatsword of taowu tusk, fiercer the more you bleed"),
  ("fang_spear", "antler", ["fenrir_fang_spear"], G, "신의 손을 문 이빨", "펜리르의 송곳니를 세운 창", "The Fang That Bit a God", "A spear tipped with Fenrir's fang"),
  ("chaos_wand", "antler", ["hundun_wand"], G, "얼굴 없는 노래", "혼돈의 심장을 얹은 완드. 어떤 속성이 나올지는 아무도 모른다", "Faceless Song", "A wand bearing hundun's heart. No one knows which element comes next"),
  ("fang_crossbow", "antler", ["imugi_fang_crossbow"], G, "독니를 쏘다", "이무기의 독니로 만든 석궁", "Shoot the Fang", "A crossbow of imugi fangs"),
  ("foxfire_wand", "antler", ["foxfire_wand"], T, "푸른 여우불", "구미호의 여우구슬을 얹은 완드", "Blue Foxfire", "A wand bearing a gumiho's bead"),
  ("antler_bow", "antler", ["wendigo_antler_bow"], T, "얼어붙은 시위", "웬디고의 언 뿔을 이은 활", "Frozen String", "A bow of frozen wendigo antlers"),
  ("special_arrows", "antler", ["venom_arrow", "golden_plume_arrow"], T, "화살통 채우기", "맹독 화살과 금빛 깃 화살을 만든다", "Fill the Quiver", "Make venom arrows and golden plume arrows"),
  ("war_horn", "antler", ["minotaur_war_horn"], T, "미궁의 함성", "미노타우로스의 뿔나팔을 불어 아군의 힘을 돋운다", "Cry of the Labyrinth", "Blow a minotaur's horn to rally your allies"),
  ("hel_helm", "antler", ["hel_half_helmet"], G, "반은 산 자, 반은 죽은 자", "헬의 반쪽 왕관을 이은 투구", "Half Living, Half Dead", "A helm grown from Hel's half crown"),
  ("trick_charm", "clover", ["loki_trick_charm"], G, "방금 거기 있었는데", "로키의 변신 가면으로 만든 부적", "Was Just There", "A charm made of Loki's shifting mask"),
  ("troll_necklace", "clover", ["troll_tusk_necklace"], T, "트롤의 끈질김", "트롤의 엄니를 엮은 목걸이. 상처가 천천히 아문다", "Troll Tenacity", "A necklace of troll tusks that slowly mends wounds"),
  ("wyvern_cape", "clover", ["wyvern_scale_cape"], T, "독비늘 자락", "와이번의 독비늘을 겹친 망토", "Hem of Venom Scales", "A cape of layered wyvern scales"),
  ("horn_spear", "antler", ["minotaur_horn_spear"], T, "미궁의 뿔", "미노타우로스의 뿔을 세운 창. 멀리서 찌르고 가끔 기절시킨다", "Horn of the Labyrinth", "A spear crowned with minotaur horns. Long reach, and it sometimes stuns"),
  ("wet_scale", "antler", ["nure_onna_scale_helmet", "nure_onna_scale_chestplate"], T, "마르지 않는 비늘", "누레온나의 젖은 비늘로 지은 갑옷. 물속에서 깨어난다", "Scales That Never Dry", "Armor of nure-onna scales that wakes under water"),
  ("gloves", "clover", ["mokele_hide_gloves"], T, "강을 멈추는 손", "모켈레음벰베의 가죽으로 만든 장갑. 물속에서도 땅처럼 캔다", "River-stopping Hands", "Gloves of mokele-mbembe hide. Mine underwater as if on land"),
  ("belt", "clover", ["light_white_tiger_belt"], G, "가벼운 흰 범 허리띠", "육오의 발톱을 채운 허리띠", "Light White Tiger Belt", "Fastened with a luwu claw"),
  ("cape", "clover", ["black_wave_silk_cape"], G, "검은 물결비단 망토", "대지거북의 심장을 단 망토", "Black Wave Silk Cape", "Clasped with the earth turtle's heart"),
  ("beak", "clover", ["bifang_beak_ring"], G, "필방의 부리 반지", "필방의 흰 부리를 물린 반지", "Bifang Beak Ring", "Set with the bifang's white beak"),
  ("scale_shield", None, ["scale_shield"], T, "비늘 방패", "방패에 비늘을 덧댄다. 붙어 있던 마법은 그대로 남는다", "Scale Shield", "Cover a shield in scales. Its enchantments stay"),
  ("venom_shield", "scale_shield", ["venom_scale_shield"], G, "거대 독 비늘 방패", "비늘 방패 둘을 와이번의 독비늘로 잇는다", "Great Venom Scale Shield", "Join two scale shields with wyvern scales"),
  ("taotie_shield", "scale_shield", ["taotie_horn_shield"], G, "삼키는 방패", "도철의 얼굴을 새긴 방패. 막은 피해를 삼킨다", "The Devouring Shield", "A shield with the taotie's face that swallows blows"),
  ("nidhogg_shield", "venom_shield", ["nidhogg_scale_shield"], G, "세계수를 갉던 독", "니드호그의 비늘로 만든 방패", "Venom of the World Tree", "A shield of Nidhogg's scales"),
  ("slough", None, ["giant_slough_wings"], G, "거대 허물 날개", "거대 독충의 소재로 만든 첫 날개", "Giant Slough Wings", "A first pair of wings, from giant vermin"),
  ("dawn", "slough", ["dawn_essence"], T, "새벽의 정수", "아침 이슬을 모아 빚는다", "Essence of Dawn", "Shaped from morning dew"),
  ("treat", "dawn", ["phoenix_treat"], T, "불사의 환단", "불사조와 가까워지는 환단", "Pill of Undying", "A treat to befriend the phoenix"),
  ("fire", "treat", ["fire_essence"], T, "불의 정수", "길들인 불사조에게 먹이면 탈 수 있을 만큼 커진다", "Essence of Fire", "Feed it to a tamed phoenix and it grows large enough to ride"),
  ("feather", "treat", ["phoenix_feather"], G, "불사조 깃털", "불사의 환단으로 불사조(사바나·악지)를 길들인다", "Phoenix Feather", "Tame a phoenix of the savanna and badlands with the pill"),
  ("wings", "feather", ["phoenix_wings"], C, "불사조 날개", "겉날개에 불사조의 깃털을 단다. 붙어 있던 마법은 그대로 남는다", "Phoenix Wings", "Phoenix feathers on an elytra. Its enchantments stay"),
  ("elixir", "feather", ["elixir_of_life"], C, "불로장생 영약", "마시면 최대 체력이 한 칸 늘고 체력이 절반 찬다", "Elixir of Life", "Adds one heart and heals half of max health"),
  ("gu_sac", None, ["gu_venom_sac"], G, "고독의 독낭", "부적으로 봉한 항아리에서 나온, 일곱 독충을 이긴 놈", "Venom Sac of the Gu", "Taken from the one that outlived seven vermin"),
  ("full_gu", "gu_sac", ["full_gu"], C, "가득 찬 고독", "거대 독충들의 독 여덟을 채워 내 편으로 삼는다", "The Filled Gu", "Fill it with eight venoms and it fights for you"),
  ("sail", None, ["sail_cloth"], T, "돛천", "배의 시작", "Sail Cloth", "Where every ship begins"),
  ("sailboat", "sail", ["sailboat_capsule"], G, "돛단배", "뱃머리·선실·배후미를 먼저 만들어 돛으로 잇는다", "Sailboat", "Build the bow, cabin and stern first"),
  ("galleon", "sailboat", ["galleon_capsule"], C, "범선", "돛단배를 범선으로 키운다", "Galleon", "Grow the sailboat into a galleon"),
])

def lang(k, ko, en): LANG["ko_kr"][PRE + k] = ko; LANG["en_us"][PRE + k] = en
def tr(k, *w): d = {"translate": k}; d.update({"with": list(w)} if w else {}); return d
WAYS = json.load(open(os.path.join(ROOT, "tools/advancement_ways.json")))   # 몹이 떨구지 않는 재료를 얻는 법
TAGS = {"minecraft:planks": ("나무 판자", "planks"), "minecraft:logs": ("원목", "logs"), "minecraft:coals": ("석탄류", "coal"), "minecraft:wooden_fences": ("나무 울타리", "wooden fences"), "animalfolklore:gu_venoms": ("거대 독충의 독 소재", "giant vermin venoms")}

def sources(items):
    out = []
    for i in items:
        n = i.split(":")[-1]
        if not i.startswith(NS) or NS + ":" + n in REC: continue
        if n in WAYS: out.append("@" + n); continue
        m = sorted(x for x in SRC.get(n, ()) if f"bestiary.{NS}.hint.{x}" in KO)
        if m: out.append(m[0]); continue
        print("출처 모름", i)
    return list(OrderedDict.fromkeys(out))

def describe(tab, name, items, all_, extra_src=True):
    ex = [tr(f"{PRE}{tab}.{name}.desc")]; it = f"{NS}:{items[0]}"; rec = REC.get(it); gray = lambda c: dict(c, color="gray")
    if all_: src = sources([f"{NS}:{i}" for i in items])
    elif rec and len(items) == 1 or rec and (items[0].endswith("_helmet") or name == "south_4"):
        ty, ing = rec; ex.append("\n"); one = items[0].endswith("_helmet") and len(items) > 1; parts = []
        for v, n in ing.items():
            if v[0] == "#":
                if v[1:] not in TAGS: raise SystemExit("태그 이름 없음 " + v)
                c = tr(PRE + "tag." + v[1:].replace(":", ".")); lang("tag." + v[1:].replace(":", "."), *TAGS[v[1:]])
            else: c = tr(tkey(v))
            parts.append(c if one or n == 1 else tr(PRE + "count", c, str(n)))
        if one and "smithing" in ty: parts[0] = tr(PRE + "netherite_piece")
        line = []
        for k, c in enumerate(parts): line += ([" + "] if k else []) + [c]
        ex.append(gray(tr(PRE + ("smith" if "smithing" in ty else "materials"), {"text": "", "extra": line}))); src = sources(ing)
    elif rec: src = sources(rec[1])
    else: src = sources([it] if name != "metal" else [])
    for s in src:
        ex.append("\n")
        ex.append(dict(tr(PRE + "way." + s[1:]), color="dark_aqua") if s[0] == "@" else dict(tr(PRE + "found", tr(f"entity.{NS}.{s}"), tr(f"bestiary.{NS}.hint.{s}")), color="dark_aqua"))
    return {"text": "", "extra": ex}

def main():
    for l in LANG.values():
        for k in [k for k in l if k.startswith(PRE)]: del l[k]
    lang("materials", "재료: %s", "Materials: %s"); lang("smith", "대장장이 작업대: %s", "Smithing table: %s"); lang("count", "%s %s개", "%s x%s"); lang("found", "%s: %s", "%s: %s")
    lang("netherite_piece", "네더라이트 방어구", "Netherite armor")
    [lang("way." + k, *v) for k, v in WAYS.items()]
    out = f"{D}/advancement"; shutil.rmtree(out, ignore_errors=True); os.makedirs(out); total = 0
    for tab, (bg, icon, ko, dko, en, den, nodes) in TABS.items():
        os.makedirs(f"{out}/{tab}"); lang(f"{tab}.root.title", ko, en); lang(f"{tab}.root.desc", dko, den)
        def write(n, d): json.dump(d, open(f"{out}/{tab}/{n}.json", "w"), ensure_ascii=False, indent=2)
        write("root", {"display": {"icon": {"id": f"{NS}:{icon}"}, "title": tr(f"{PRE}{tab}.root.title"), "description": tr(f"{PRE}{tab}.root.desc"), "background": bg, "show_toast": False, "announce_to_chat": False}, "criteria": {"start": {"trigger": "minecraft:tick"}}})
        ids = {"root"}
        for name, parent, items, frame, tko, dk, ten, de in nodes:
            assert name not in ids and (parent or "root") in ids, (tab, name); ids.add(name); all_ = name == "four"
            for i in items: tkey(f"{NS}:{i}")
            lang(f"{tab}.{name}.title", tko, ten); lang(f"{tab}.{name}.desc", dk, de)
            crit = {i: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": f"{NS}:{i}"}]}} for i in items}
            d = {"parent": f"{NS}:{tab}/{parent or 'root'}", "display": {"icon": {"id": f"{NS}:{items[1 if len(items) == 4 and not all_ else 0]}"}, "title": tr(f"{PRE}{tab}.{name}.title"), "description": describe(tab, name, items, all_), "frame": frame, "announce_to_chat": frame == C}, "criteria": crit}
            if not all_ and len(items) > 1: d["requirements"] = [list(crit)]
            write(name, d); total += 1
    for l, d in LANG.items(): json.dump(d, open(f"{R}/assets/{NS}/lang/{l}.json", "w"), ensure_ascii=False, indent=2); open(f"{R}/assets/{NS}/lang/{l}.json", "a").write("\n")
    print("발전과제", total, "+ 뿌리", len(TABS))
main()

