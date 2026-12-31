"""조합 모양: 완성품처럼 보이게 놓는다 (사용자 요청 2026-12-24). 다른 생성기를 돌린 뒤 마지막에 돌린다. 재료 수가 원래와 다르면 멈춘다."""
import json, collections
D = "src/main/resources/data/animalfolklore/recipe/"; a = "animalfolklore:"; m = "minecraft:"
SHAPES = {
 # 구슬 머리에서 날이 옆으로 뻗고 자루가 내려온다 (사용자가 정한 모양)
 "reaper_scythe": (["ODD", "RS ", "R  "], {"O": a+"sin_orb", "D": m+"diamond", "R": a+"saja_register", "S": a+"bloody_sickle"}),
 # 흰 털 옷자락, 가운데 붉은 여밈, 옆구리 가죽
 "crimson_white_fur_coat": (["FBF", "LBL", "FBF"], {"F": a+"jangsanbeom_fur", "B": a+"upir_blood", "L": m+"leather"}),
 # 검은 진주가 모인 둥근 구슬
 "sin_orb": (["GPG", "PPP", "RPR"], {"P": a+"black_pearl", "G": a+"ghoul_hide", "R": m+"rotten_flesh"}),
 # 왕관과 송곳니를 금으로 잇는 사슬
 "loki_bond": (["C  ", " G ", "  F"], {"C": a+"hel_crown", "G": m+"gold_ingot", "F": a+"fenrir_fang"}),
 # 네 방위: 위 북(현무), 오른쪽 동(청룡), 아래 남(주작), 왼쪽 서(백호)
 "four_guardian_soul": ([" N ", "W E", " S "], {"N": a+"black_tortoise_soul", "E": a+"azure_dragon_soul", "S": a+"vermilion_soul", "W": a+"white_tiger_soul"}),
 "guardian_soul": ([" N ", "W E", " S "], {"N": a+"earth_turtle_heart", "E": a+"raiju_thunder_orb", "S": a+"bifang_white_beak", "W": a+"luwu_claw"}),
 "lesser_four_soul": ([" N ", "W E", " S "], {"N": a+"ink_silk", "E": a+"sky_feather", "S": a+"heat_scale", "W": a+"bristle_white_fur"}),
 # 독낭 하나를 독 여덟이 둘러싼 항아리
 "full_gu": (["VVV", "VGV", "VVV"], {"V": "#"+a+"gu_venoms", "G": a+"gu_venom_sac"}),
 "cursed_claw_blade": (["C", "C", "S"], {"C": a+"jiangshi_claw", "S": m+"iron_sword"}),
 "qalupalik_nail_sword": (["  N", " N ", "|B "], {"N": a+"qalupalik_nail", "B": a+"upir_blood", "|": m+"stick"}),
 # 위아래 가죽, 양옆 나무 울림통
 "kui_drum": ([" H ", "P P", " H "], {"H": a+"kui_hide", "P": "#"+m+"planks"}),
 "kui_drumstick": (["K", "|"], {"K": a+"kui_bone", "|": m+"stick"}),
 # 끈에 매단 토끼발 양옆으로 뿔
 "lucky_antler_charm": ([" S ", "AFA"], {"S": m+"string", "A": a+"jackalope_antler", "F": m+"rabbit_foot"}),
 # 손목 둘과 손바닥, 가운데 앵무조개 껍데기
 "mokele_hide_gloves": (["H H", "HNH"], {"H": a+"mokele_mbembe_hide", "N": m+"nautilus_shell"}),
 # 목에 거는 끈, 아래로 눈물 보석과 양옆의 깃
 "simurgh_feather_necklace": (["SSS", "S S", "FTF"], {"S": m+"string", "F": a+"simurgh_feather", "T": m+"ghast_tear"}),
 "krampus_chain_bracelet": (["CHC", "H H", "NHN"], {"C": m+"iron_chain", "H": a+"krampus_chain", "N": m+"iron_nugget"}),
 "hell_warden_belt": (["GLG", "MLM"], {"G": a+"garm_collar", "L": m+"leather", "M": a+"muspel_ember"}),
 "pooka_hoof_spurs": (["H H", "MIM"], {"H": a+"centaur_horsehair", "M": a+"pooka_mane", "I": m+"iron_ingot"}),
 "kamaitachi_sickle": (["CC", "LS", " S"], {"C": a+"kamaitachi_claw", "L": m+"lead", "S": m+"stick"}),
 "wendigo_antler_helmet": (["AIA", "I I"], {"A": a+"wendigo_antler", "I": m+"iron_ingot"}),
 "jangseung_shield": (["WIW", "WWW", " W "], {"W": a+"jangseung_wood", "I": m+"iron_ingot"}),
 "ampaengi_odd_shoes": (["S S", "L L"], {"S": a+"ampaengi_shoe", "L": m+"leather"}),
 "karakasa_umbrella": (["PPP", "BBB", "KT "], {"P": m+"paper", "B": m+"bamboo", "T": m+"string", "K": m+"stick"}),
 "centaur_bow": ([" SH", "I H", " SH"], {"S": m+"stick", "H": a+"centaur_horsehair", "I": m+"iron_ingot"}),
 "black_shuck_dagger": ([" I ", "FPF", " S "], {"I": m+"iron_ingot", "F": a+"black_shuck_fur", "P": a+"shadow_fragment", "S": m+"stick"}),
 "basilisk_crown_ring": ([" C ", "G G", "G G"], {"C": a+"basilisk_crest", "G": m+"gold_ingot"}),
 "cockatrice_comb_charm": ([" S ", "CFC", " N "], {"S": m+"string", "C": a+"cockatrice_comb", "F": m+"feather", "N": m+"iron_nugget"}),
 "garuda_golden_wings": (["F F", "FGF", "FLF"], {"F": a+"garuda_feather", "G": m+"gold_ingot", "L": m+"leather"}),
 "gumiho_bead_charm": ([" S ", "BNB", " S "], {"S": m+"string", "B": a+"gumiho_bead", "N": m+"gold_nugget"}),
 "worm_hide_bracelet": (["WCW", "R R", "W W"], {"W": a+"olgoi_khorkhoi_hide", "C": m+"copper_ingot", "R": m+"redstone"}),
 "humbaba_radiant_mantle": (["L L", "AGA", "L L"], {"L": m+"leather", "A": a+"humbaba_aura", "G": m+"gold_ingot"}),
 "humbaba_face_charm": ([" S ", "CAC", "CAC"], {"S": m+"string", "C": m+"clay_ball", "A": a+"humbaba_aura"}),
 "cedar_forest_longbow": (["AWS", "W S", "AWS"], {"A": a+"humbaba_aura", "W": m+"spruce_log", "S": m+"string"}),
 "minotaur_horn_spear": ([" DH", " SH", "S  "], {"D": m+"diamond", "H": a+"minotaur_horn", "S": m+"stick"}),
 "nure_onna_scale_helmet": (["NDN", "N N"], {"N": a+"nure_onna_scale", "D": m+"diamond"}),
 "nure_onna_scale_chestplate": (["N N", "NDN", "INI"], {"N": a+"nure_onna_scale", "D": m+"diamond", "I": m+"iron_ingot"}),
 "curupira_mane_spear": (["  I", " SM", "SM "], {"I": m+"iron_ingot", "S": m+"stick", "M": a+"curupira_mane"}),
 "werewolf_pelt_helmet": (["IDI", "W W"], {"W": a+"werewolf_pelt", "D": m+"diamond", "I": m+"iron_ingot"}),
 "werewolf_pelt_chestplate": (["W W", "IDI", "IWI"], {"W": a+"werewolf_pelt", "D": m+"diamond", "I": m+"iron_ingot"}),
 "werewolf_pelt_leggings": (["WWW", "D I", "I I"], {"W": a+"werewolf_pelt", "D": m+"diamond", "I": m+"iron_ingot"}),
 "werewolf_pelt_boots": (["W W", "D I"], {"W": a+"werewolf_pelt", "D": m+"diamond", "I": m+"iron_ingot"}),
 "fungal_hat": (["FKC", "BSR", "S S"], {"K": a+"borovik_cap", "S": a+"milk_cap_sap", "F": a+"fly_agaric_cap", "C": a+"chanterelle", "B": m+"brown_mushroom", "R": m+"red_mushroom"}),
 "elixir_of_life": ([" F ", "GBP", " A "], {"F": a+"phoenix_feather", "G": a+"wild_ginseng", "B": m+"honey_bottle", "P": a+"peach_of_immortality", "A": m+"golden_apple"}),
 # 굽이치는 끈
 "gleipnir_fragment": (["KHO", " T ", "FCS"], {"K": a+"skoll_fur", "H": a+"hati_fur", "O": a+"ovinnik_fur", "T": m+"string", "F": m+"feather", "C": m+"cod", "S": m+"stone"}),
 # 갈라진 뿌리
 "gnawed_root": (["C W", " B ", "J S"], {"C": m+"crimson_stem", "W": m+"warped_stem", "B": m+"bone_block", "J": a+"jormungandr_scale", "S": a+"surtr_shard"}),
 "sleipnir_rune_barding": ([" R ", "SAS"], {"R": a+"return_rune", "S": a+"nidhogg_scale", "A": m+"diamond_horse_armor"}),
 # 한 재료로 여러 가지 (2026-12-31)
 "qiongqi_gale_blades": (["F F", "D D", "S S"], {"F": a+"qiongqi_wing", "D": m+"diamond", "S": m+"stick"}),
 "taowu_tusk_greatsword": ([" T ", "DTD", "BSB"], {"T": a+"taowu_tusk", "D": m+"diamond", "B": m+"blaze_powder", "S": m+"stick"}),
 "fenrir_fang_spear": ([" F ", "NIN", " S "], {"F": a+"fenrir_fang", "N": a+"iron_bristle", "I": m+"netherite_ingot", "S": m+"stick"}),
 "hundun_wand": (["DHD", " B ", " B "], {"D": m+"diamond", "H": a+"hundun_heart", "B": m+"blaze_rod"}),
 "imugi_fang_crossbow": (["FOF", "THT", " O "], {"F": a+"imugi_fang", "O": a+"orichalcum_ingot", "T": m+"string", "H": m+"tripwire_hook"}),
 "taotie_horn_shield": (["HCH", "CDC", " C "], {"H": a+"taotie_horn", "C": m+"copper_ingot", "D": m+"diamond"}),
 "nidhogg_scale_shield": (["NWN", "WOW", " W "], {"N": a+"nidhogg_scale", "W": a+"wyvern_scale", "O": a+"orichalcum_ingot"}),
 "hel_half_helmet": (["CDF", "D F"], {"C": a+"hel_crown", "D": m+"diamond", "F": a+"frost_bone"}),
 "loki_trick_charm": ([" S ", "GMG", " G "], {"S": m+"string", "G": m+"gold_ingot", "M": a+"loki_mask"}),
 "foxfire_wand": (["BOB", " S ", " S "], {"B": m+"blaze_powder", "O": a+"gumiho_bead", "S": m+"stick"}),
 "wendigo_antler_bow": ([" AS", "I S", " AS"], {"A": a+"wendigo_antler", "I": m+"blue_ice", "S": m+"string"}),
 "venom_arrow": (["AAA", "AVA", "AAA"], {"A": m+"arrow", "V": "#animalfolklore:gu_venoms"}),
 "golden_plume_arrow": (["AAA", "AGA", "AAA"], {"A": m+"arrow", "G": a+"garuda_feather"}),
 "troll_tusk_necklace": (["SSS", "S S", "TET"], {"S": m+"string", "T": a+"troll_tusk", "E": m+"emerald"}),
 "wyvern_scale_cape": (["S S", "WLW", "WLW"], {"S": m+"string", "W": a+"wyvern_scale", "L": m+"leather"}),
 "minotaur_war_horn": (["  H", " HG", "LG "], {"H": a+"minotaur_horn", "G": m+"gold_ingot", "L": m+"leather"}),
}
for n, (pat, key) in SHAPES.items():
    d = json.load(open(D+n+".json"))
    want = collections.Counter(d["ingredients"]) if "ingredients" in d else collections.Counter(d["key"][c] for c in "".join(d["pattern"]) if c != " ")
    have = collections.Counter(key[c] for c in "".join(pat) if c != " ")
    assert want == have, (n, want - have, have - want)
    out = {"type": "minecraft:crafting_shaped", "category": d.get("category", "misc"), "pattern": pat, "key": key, "result": d["result"]}
    open(D+n+".json", "w").write(json.dumps(out, indent=2, ensure_ascii=False)+"\n")
print(len(SHAPES))
