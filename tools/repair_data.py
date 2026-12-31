"""수리 재료 태그 (조합법을 다 만든 뒤 맨 마지막에 돌린다): 장비는 그 장비를 만드는 재료로 고칠 수 있다 (사용자 요청 2026-12-26).
막대기·실·끈·점토처럼 흔한 곁재료와 밑재료가 되는 다른 장비는 뺀다. 전부터 되던 재료(OLD)는 남긴다."""
import glob, json, os
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
D = os.path.join(ROOT, "src/main/resources/data/animalfolklore")
A = "animalfolklore:"
SKIP = {"minecraft:stick", "minecraft:string", "minecraft:lead", "minecraft:clay_ball", "minecraft:shield", "minecraft:elytra"}
SKIP_END = ("_sword", "_helmet", "_chestplate", "_leggings", "_boots", "_shield", "bloody_sickle")
IRON, DIAMOND, NETHERITE = "#minecraft:iron_tool_materials", "#minecraft:diamond_tool_materials", "#minecraft:netherite_tool_materials"


def four(prefix):
    return [f"{prefix}_{p}" for p in ("helmet", "chestplate", "leggings", "boots")]


# 태그 → (그 태그로 고치는 장비, 전부터 되던 재료)
TAGS = {
    **{f"repairs_{s}_armor": (four(s), ()) for s in ("sky_feather", "raiju_hide", "heat_scale", "bifang_flame", "ink_silk", "earth_turtle", "bristle_white_fur", "luwu_pelt")},
    **{f"repairs_{s}_guard": (four(s + "_guard"), ()) for s in ("qilin", "azure_dragon", "black_tortoise", "vermilion", "white_tiger")},
    "repairs_heatproof_scale_armor": (["heatproof_scale_chestplate", "blazing_heatproof_scale_chestplate"], (A + "salamander_scale",)),
    "repairs_bristle_fur_armor": (["bristle_fur_boots", "luwu_bristle_fur_boots"], (A + "iron_bristle",)),
    "repairs_flowing_frost_armor": (["flowing_frost_helmet", "earth_turtle_flowing_frost_helmet"], (A + "frozen_armor_shard",)),
    "repairs_storm_feather_armor": (["storm_feather_leggings", "thunder_storm_feather_leggings"], (A + "harpy_feather",)),
    "repairs_black_tortoise_helmet": (["black_tortoise_helmet"], (A + "black_tortoise_shell",)),
    "repairs_vermilion_chestplate": (["vermilion_chestplate"], (A + "vermilion_plume",)),
    "repairs_azure_dragon_leggings": (["azure_dragon_leggings"], (A + "azure_dragon_scale",)),
    "repairs_white_tiger_boots": (["white_tiger_boots"], (A + "white_tiger_claw",)),
    "repairs_qilin_armor": (four("qilin") + ["qilin_sword"], (A + "qilin_scale",)),
    "repairs_four_guardian_sword": (["four_guardian_sword"], tuple(A + x for x in ("vermilion_plume", "black_tortoise_shell", "white_tiger_claw", "azure_dragon_scale"))),
    "repairs_imugi_gear": (four("imugi") + ["imugi_spear"], ()),
    "repairs_frozen_orichalcum": (four("frozen_orichalcum"), ()),
    "repairs_jormungandr_armor": (four("jormungandr"), (A + "jormungandr_scale",)),
    "repairs_laevateinn": (["laevateinn"], (A + "surtr_shard",)),
    "repairs_earth_turtle_shield": (["earth_turtle_shield"], ("minecraft:turtle_scute", "minecraft:moss_block")),
    "repairs_troll_tusk_sword": (["troll_tusk_sword"], (IRON,)),
    "repairs_qalupalik_nail_sword": (["qalupalik_nail_sword"], (IRON,)),
    "repairs_giant_slough_wings": (["giant_slough_wings"], (IRON,)),
    "repairs_nurikabe_helmet": (["nurikabe_helmet"], (IRON,)),
    "repairs_mermaid_scale_leggings": (["mermaid_scale_leggings"], (IRON,)),
    "repairs_hellfire_spear": (["hellfire_spear"], (DIAMOND,)),
    "repairs_black_silk_whip": (["black_silk_whip"], (IRON,)),
    "repairs_amarok_claw_gloves": (["amarok_claw_gloves"], (DIAMOND,)),
    "repairs_luwu_claw_battleaxe": (["luwu_claw_battleaxe"], (DIAMOND,)),
    "repairs_lesser_guardian_sword": (["lesser_guardian_sword"], (NETHERITE,)),
    "repairs_guardian_sword": (["guardian_sword"], (NETHERITE, A + "lesser_four_soul")),
    **{f"repairs_{w}": ([w], ()) for w in ("qilin_staff", "azure_dragon_staff", "black_tortoise_hammer", "white_tiger_claws", "vermilion_bow", "bifang_flame_fan", "thunder_orb_wand",
                                          "celestial_bow", "cursed_claw_blade", "frozen_war_mace", "phoenix_wings", "reaper_scythe", "scale_shield", "venom_scale_shield",
                                          "kamaitachi_sickle", "wendigo_antler_helmet", "jangseung_shield", "ampaengi_odd_shoes", "karakasa_umbrella")},
    **{f"repairs_{w}": ([w], ()) for w in ("centaur_bow", "black_shuck_dagger", "curupira_mane_spear", "minotaur_horn_spear", "cedar_forest_longbow", "qiongqi_gale_blades", "taowu_tusk_greatsword", "fenrir_fang_spear", "hundun_wand", "imugi_fang_crossbow",
                                          "taotie_horn_shield", "nidhogg_scale_shield", "hel_half_helmet", "foxfire_wand", "wendigo_antler_bow")},
    "repairs_nure_onna_scale_armor": (["nure_onna_scale_helmet", "nure_onna_scale_chestplate"], (DIAMOND,)),
    "repairs_werewolf_pelt_armor": (four("werewolf_pelt"), (DIAMOND,)),
    "repairs_norse_divine_weapon": ([], (A + "orichalcum_ingot",)),   # 묠니르·궁니르: 조합법이 없다
}


def walk(o):
    if isinstance(o, dict):
        for v in o.values():
            yield from walk(v)
    elif isinstance(o, list):
        for v in o:
            yield from walk(v)
    elif isinstance(o, str) and ":" in o:
        yield o


# 장비를 재료로 쓰는 작업대 조합: 마법부여·이름이 완성품으로 옮겨 가는 조합 종류로 바꾼다 (craft/KeepEnchantRecipe)
KEEP = ("venom_scale_shield", "scale_shield", "phoenix_wings", "cursed_claw_blade", "troll_tusk_sword", "reaper_scythe")


def keep_enchantments():
    for n in KEEP:
        p = os.path.join(D, "recipe", n + ".json")
        r = json.load(open(p))
        r["type"] = A + "crafting_keep_enchantments"
        with open(p, "w") as fh:
            json.dump(r, fh, indent=2, ensure_ascii=False)
            fh.write("\n")


def main():
    keep_enchantments()
    made = {}
    for f in sorted(glob.glob(os.path.join(D, "recipe", "**", "*.json"), recursive=True)):
        r = json.load(open(f))
        res = r.get("result")
        res = res.get("id") if isinstance(res, dict) else res
        for k in ("key", "ingredients", "base", "addition"):
            for x in walk(r.get(k, [])):
                if x not in SKIP and not x.endswith(SKIP_END) and x not in made.setdefault(res, []):
                    made[res].append(x)
    for tag, (items, old) in TAGS.items():
        out = []
        for i in items:
            out += [x for x in made.get(A + i, []) if x not in out]
        if IRON in old or DIAMOND in old:   # 철은 IRON 태그에 이미 있고, 다이아몬드급을 철로 싸게 고치지는 못한다
            out = [x for x in out if x != "minecraft:iron_ingot"]
        out += [x for x in old if x not in out]
        assert out, tag
        with open(os.path.join(D, "tags", "item", tag + ".json"), "w") as fh:
            json.dump({"replace": False, "values": out}, fh, indent=2)
            fh.write("\n")


if __name__ == "__main__":
    main()
