# 입는 장비 전부의 연결표 + 아이콘 (2026-12-23). 실행: python3 tools/worn_gear.py
#  1) beast_armor3d.py --write 와 같은 일 (텍스처 + BeastArmorModels.java)   2) WornGear.java (아이템 → 모델 표)
#  3) 평면 갑옷 층 비우기 (날개 층은 남김)   4) 모든 입는 장비 아이콘을 입체 모델에서 32칸으로
import json, os, sys, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
os.environ.setdefault("SC", "16"); os.environ["SKIN"] = "0"
from PIL import Image
from sea_gen import A, save_item
import beast_armor3d as AR
import armor3d_designs as DZ

P4 = ("helmet", "chestplate", "leggings", "boots")
four = lambda p: {f"{p}_{x}": x for x in P4}
# 모델 이름 → {아이템: 아이콘에 그릴 칸}
WORN = {
    "qilin": four("qilin_guard"), "azure_dragon": four("azure_dragon_guard"), "black_tortoise": four("black_tortoise_guard"),
    "vermilion": four("vermilion_guard"), "white_tiger": four("white_tiger_guard"),
    "evo_guardian": {"black_tortoise_helmet": "helmet", "vermilion_chestplate": "chestplate", "vermilion_winged_chestplate": "chestplate", "azure_dragon_leggings": "leggings", "white_tiger_boots": "boots"},
    "imugi_metalhide": four("imugi"), "frozen_orichalcum": four("frozen_orichalcum"), "jormungandr": four("jormungandr"),
    "qilin_divine": {**four("qilin"), "qilin_winged_chestplate": "chestplate"},
    "heat_scale": four("heat_scale"), "bifang_flame": four("bifang_flame"), "ink_silk": four("ink_silk"), "earth_turtle": four("earth_turtle"),
    "bristle_white_fur": four("bristle_white_fur"), "luwu_pelt": four("luwu_pelt"), "sky_feather": four("sky_feather"), "raiju_hide": four("raiju_hide"),
    "heatproof_scale": {"heatproof_scale_chestplate": "chestplate"}, "blazing_heatproof_scale": {"blazing_heatproof_scale_chestplate": "chestplate"},
    "flowing_frost": {"flowing_frost_helmet": "helmet"}, "earth_turtle_flowing_frost": {"earth_turtle_flowing_frost_helmet": "helmet"},
    "storm_feather": {"storm_feather_leggings": "leggings"}, "thunder_storm_feather": {"thunder_storm_feather_leggings": "leggings"},
    "bristle_fur": {"bristle_fur_boots": "boots"}, "luwu_bristle_fur": {"luwu_bristle_fur_boots": "boots"},
    "dead_captain": {"dead_captain_hat": "helmet", "dead_captain_coat": "chestplate", "dead_captain_trousers": "leggings", "dead_captain_boots": "boots"},
    "ghost_sailor": {"ghost_sailor_cap": "helmet", "ghost_sailor_shirt": "chestplate", "ghost_sailor_trousers": "leggings", "ghost_sailor_boots": "boots"},
    "nurikabe": {"nurikabe_helmet": "helmet"}, "werewolf_pelt": four("werewolf_pelt"), "nure_onna_scale": {"nure_onna_scale_helmet": "helmet", "nure_onna_scale_chestplate": "chestplate"}, "wendigo_antler": {"wendigo_antler_helmet": "helmet"}, "ampaengi_shoes": {"ampaengi_odd_shoes": "boots"}, "mermaid_scale": {"mermaid_scale_leggings": "leggings"},
    "odin": {"odin_helm": "helmet", "odin_cloak": "chestplate"}, "dokkaebi_gamtu": {"dokkaebi_gamtu": "helmet"},
    # 장신구 겉옷: 장신구 칸이라 WornGear 표에는 아이템이 없고 CraftWearLayer 가 이름으로 부른다
    "mammoth_bone_armor": {}, "humbaba_radiant_mantle": {}, "crimson_white_fur_coat": {}, "amarok_claw_gloves": {}, "light_white_tiger_belt": {}, "black_wave_silk_cape": {}, "garuda_golden_wings": {}, "wyvern_scale_cape": {}, "hel_half": {"hel_half_helmet": "helmet"},
}
EXTRA = {"mammoth_bone_armor": "chestplate", "humbaba_radiant_mantle": "chestplate", "crimson_white_fur_coat": "chestplate", "amarok_claw_gloves": "gloves", "light_white_tiger_belt": "chestplate", "black_wave_silk_cape": "chestplate", "garuda_golden_wings": "chestplate", "wyvern_scale_cape": "chestplate",
         "shadow_cloak": "chestplate", "taowu_tusk_mask": "mask", "fungal_hat": "mask", "sapsal_armor": "chestplate", "redcap_boots": "boots", "saci_cap": "mask"}
GROUPS = {"gloves": ("rarm", "larm"), "mask": ("helm",), "helmet": ("helm",), "chestplate": ("chest", "rarm", "larm"), "leggings": ("belt", "rgreave", "lgreave"), "boots": ("rboot", "lboot")}


def wings(gold):
    """날개 돋친 갑옷 아이콘용: 등 뒤로 펼친 불깃 날개."""
    C = DZ.C; out = []
    cols = [(C("a8141c"), C("f07028")), (C("d8402a"), C("ffb040")), (C("f08a28"), C("ffe08a"))] if not gold else [(C("d8a030"), C("ffe08a")), (C("f4e4b8"), C("ffffff")), (C("e8b848"), C("fff4c8"))]
    for q in range(7):
        a, b = cols[q % 3]; out.append(AR.S(DZ.hang("chest", -3.4, -0.5 + q * .5, 4.4, 4, 15 - q * 1.1, DZ.feather(a, b, None, None, seed=q), rx=0.05, rz=2.35 - q * .2, d=.8)))
    return out


def icon(item, s, piece):
    cubes = (AR.DESIGNS.get(s) or AR.ICONS_ONLY[s])()
    if "winged" in item: cubes = cubes + wings(s == "qilin_divine")
    cubes = AR.mirror_arm(AR.mirror_x(cubes))
    for c in cubes: c.exact = s in AR.EXACT
    uvs = AR.pack(cubes); tex = AR.texture(s, cubes, uvs)
    sel = [(c, u) for c, u in zip(cubes, uvs) if c.group in GROUPS[piece]]
    gap = {"leggings": 3.3, "boots": 4.6}.get(piece, 1.9)
    old = dict(AR.PARTS); AR.PARTS["right_leg"], AR.PARTS["left_leg"] = (-gap, 12, 0), (gap, 12, 0)
    img = AR.render(s, [c for c, _ in sel], [u for _, u in sel], tex, {"helmet": 0.62, "boots": 0.45, "mask": 0.35}.get(piece, 0.25), {"right_arm": (0, 0.0 if piece != "gloves" else -1.1, 0.14), "left_arm": (0, 0 if piece != "gloves" else 1.1, -0.14)})
    AR.PARTS.update(old)
    bg = img.getpixel((0, 0)); img.putdata([(0, 0, 0, 0) if p == bg else p for p in img.getdata()])
    img = img.crop(img.getbbox()); side = max(img.size)
    sq = Image.new("RGBA", (side, side), (0, 0, 0, 0)); sq.paste(img, ((side - img.width) // 2, (side - img.height) // 2))
    small = sq.resize((30, 30), Image.BOX); ic = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); px = small.load()
    for y in range(30):
        for x in range(30):
            r, g, b, a = px[x, y]
            if a > 110: ic.putpixel((x + 1, y + 1), (r, g, b) + (255,))
    src = ic.copy()
    for y in range(32):
        for x in range(32):
            if not src.getpixel((x, y))[3] and any(0 <= x + dx < 32 and 0 <= y + dy < 32 and src.getpixel((x + dx, y + dy))[3] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                ic.putpixel((x, y), (24, 16, 22, 255))
    return ic


def java():
    fn = lambda s: (lambda w: w[0].lower() + w[1:])("".join(x.capitalize() for x in s.split("_")))
    names = list(WORN)
    assert set(names) == set(AR.DESIGNS), set(names) ^ set(AR.DESIGNS)
    L = ["package com.example.animalfolklore.gear.client;\n", "import com.example.animalfolklore.AnimalFolklore;", "import java.util.IdentityHashMap;", "import java.util.Map;", "import java.util.function.Supplier;",
         "import net.minecraft.client.model.geom.builders.LayerDefinition;", "import net.minecraft.core.registries.BuiltInRegistries;", "import net.minecraft.resources.Identifier;", "import net.minecraft.world.item.Item;", "import net.minecraft.world.item.ItemStack;\n",
         "/** 입는 장비 → 입체 모델 표 (tools/worn_gear.py 가 만든다, 손으로 고치지 말 것). */", "public final class WornGear {\n    private WornGear() {}\n",
         "    public static final String[] SETS = {" + ", ".join(f'"{n}"' for n in names) + "};",
         "    public static final Identifier[] TEXTURES = new Identifier[SETS.length];", "    static {\n        for (int i = 0; i < SETS.length; i++) TEXTURES[i] = AnimalFolklore.id(\"textures/entity/beast_armor/\" + SETS[i] + \".png\");\n    }\n",
         "    @SuppressWarnings(\"unchecked\")\n    static final Supplier<LayerDefinition>[] MODELS = new Supplier[] {"]
    L += [f"            (Supplier<LayerDefinition>) BeastArmorModels::{fn(n)}," for n in names] + ["    };\n", "    private static final String[][] ITEMS = {"]
    L += ["            {" + ", ".join(f'"{i}"' for i in WORN[n]) + "}," for n in names] + ["    };\n",
         "    /** 장신구 겉옷 (장비 칸 아이템 없음). */\n    static boolean isAccessory(int set) {\n        return ITEMS[set].length == 0;\n    }\n", "    private static Map<Item, Integer> map;\n",
         "    /** 이 아이템을 그리는 모델 번호, 없으면 -1. */\n    public static int of(ItemStack stack) {\n        if (stack.isEmpty()) return -1;\n        if (map == null) {\n            Map<Item, Integer> m = new IdentityHashMap<>();\n            for (int s = 0; s < ITEMS.length; s++) for (String id : ITEMS[s]) m.put(BuiltInRegistries.ITEM.getValue(AnimalFolklore.id(id)), s);\n            map = m;\n        }\n        return map.getOrDefault(stack.getItem(), -1);\n    }\n}"]
    open(os.path.join(os.path.dirname(AR.JAVA), "WornGear.java"), "w", encoding="utf-8").write("\n".join(L) + "\n")


if __name__ == "__main__":
    if "--icons" not in sys.argv:
        sets = {}
        for s in AR.DESIGNS:
            cubes = AR.cubes_of(s); uvs = AR.pack(cubes); sets[s] = (cubes, uvs)
            AR.texture(s, cubes, uvs).save(os.path.join(A, "textures/entity/beast_armor", f"{s}.png"))
        AR.java(sets); java()
        E = os.path.join(A, "equipment")
        for f in os.listdir(E):
            d = json.load(open(os.path.join(E, f)))
            if any(k in d["layers"] for k in ("humanoid", "humanoid_leggings")):
                d["layers"] = {k: v for k, v in d["layers"].items() if not k.startswith("humanoid")}
                json.dump(d, open(os.path.join(E, f), "w"), indent=2)
        print({s: len(v[0]) for s, v in sets.items()})
    if "--models" not in sys.argv:
        for s, items in WORN.items():
            for item, piece in items.items(): save_item(item, icon(item, s, piece))
        for item, piece in EXTRA.items(): icon(item, item, piece).save(os.path.join(A, "textures/item", item + ".png"))   # 모델·정의 파일은 그대로
