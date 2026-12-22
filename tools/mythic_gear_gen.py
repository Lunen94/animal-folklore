# 신화 금속 장비 (이무기 금속가죽·이무기 갑옷·이무기 창 / 얼어붙은 오리할콘 전쟁갑옷·전쟁둔기): 아이콘, 조합법, 태그, 번역.
# 실행: python3 tools/mythic_gear_gen.py (저장소 루트). 입체 모델은 tools/beast_armor3d.py --write, tools/beast_weapon3d.py --write.
# 조합법은 사용자 지정 (2026-12-22).
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
os.environ.setdefault("SC", "16")
from PIL import Image
from sea_gen import A, D, NS, ROOT, Tex, wjson, save_item, outline
import beast_armor3d as AR

af = lambda n: f"{NS}:{n}"
PIECES = ("helmet", "chestplate", "leggings", "boots")
GROUPS = {"helmet": ("helm",), "chestplate": ("chest", "rarm", "larm"), "leggings": ("belt", "rgreave", "lgreave"), "boots": ("rboot", "lboot")}


def armor_icons():
    """입체 모델을 앞에서 비스듬히 본 그림을 32칸으로 줄이고 어두운 테를 두른다."""
    for s, prefix in (("imugi_metalhide", "imugi_"), ("frozen_orichalcum", "frozen_orichalcum_")):
        cubes = AR.cubes_of(s); uvs = AR.pack(cubes); tex = AR.texture(s, cubes, uvs)
        for piece in PIECES:
            sel = [(c, u) for c, u in zip(cubes, uvs) if c.group in GROUPS[piece]]
            gap = {"leggings": 3.3, "boots": 4.6}.get(piece, 1.9)      # 아이콘에서는 두 다리를 벌려 바지·신발 모양이 보이게
            AR.PARTS["right_leg"], AR.PARTS["left_leg"] = (-gap, 12, 0), (gap, 12, 0)
            pose = {"right_arm": (0, 0, 0.14), "left_arm": (0, 0, -0.14)}
            img = AR.render(s, [c for c, _ in sel], [u for _, u in sel], tex, {"helmet": 0.62, "boots": 0.45}.get(piece, 0.25), pose)
            bg = img.getpixel((0, 0))
            img.putdata([(0, 0, 0, 0) if p == bg else p for p in img.getdata()])
            img = img.crop(img.getbbox()); side = max(img.size)
            sq = Image.new("RGBA", (side, side), (0, 0, 0, 0)); sq.paste(img, ((side - img.width) // 2, (side - img.height) // 2))
            small = sq.resize((30, 30), Image.BOX); ic = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
            for y in range(30):
                for x in range(30):
                    c = small.getpixel((x, y))
                    if c[3] > 120: ic.putpixel((x + 1, y + 1), c[:3] + (255,))
            src = ic.copy()
            for y in range(32):
                for x in range(32):
                    if not src.getpixel((x, y))[3] and any(0 <= x + dx < 32 and 0 <= y + dy < 32 and src.getpixel((x + dx, y + dy))[3] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                        ic.putpixel((x, y), (24, 16, 22, 255))
            save_item(prefix + piece, ic)


def metalhide_icon():
    """접힌 금속가죽: 위쪽은 붉은 금빛 큰 비늘, 아래 자락은 어두운 작은 비늘."""
    T = Tex(16, 16, 7713)
    rows = [(6, 12), (3, 14), (2, 15), (1, 15), (1, 15), (2, 15), (2, 14), (1, 15), (0, 14), (0, 11), (1, 8), (2, 5)]
    for k, (a, b) in enumerate(rows):
        y = k + 2
        for x in range(a, b + 1):
            r = k // 3; j = k % 3; i = (x + (2 if r % 2 else 0)) % 4; hot = k + (x - 7) * 0.25 < 6
            c = (48, 22, 26) if j == 0 and i in (0, 3) else (76, 36, 28)
            if j == 2: c = ((240, 164, 84) if hot and i in (1, 2) else (142, 68, 38)) if i != 0 else (48, 22, 26)
            elif j == 1: c = (168, 80, 44) if hot else (92, 44, 32)
            T.px(x, y, c, 4)
    for x, y in ((12, 2), (13, 3), (14, 4), (14, 5), (14, 6), (13, 7)): T.px(x, y, (240, 164, 84), 0)     # 접힌 가장자리의 금속 반사
    for x, y in ((10, 9), (11, 8), (12, 8), (9, 10), (8, 11)): T.px(x, y, (30, 14, 18), 0)                # 접힌 골의 그늘
    outline(T, (20, 10, 14)); save_item("imugi_metalhide", T.img)


H, O, AD, F = af("imugi_metalhide"), af("orichalcum_ingot"), af("adamantite_ingot"), af("imugi_fang")
S, B = af("frozen_armor_shard"), af("frost_bone")
SHAPED = {
    "imugi_helmet": (["MMM", "MOM"], {"M": H, "O": O}),
    "imugi_chestplate": (["O O", "MOM", "MMM"], {"M": H, "O": O}),
    "imugi_leggings": (["MMM", "M M", "O O"], {"M": H, "O": O}),
    "imugi_boots": (["M M", "O O"], {"M": H, "O": O}),
    "imugi_spear": ([" FF", "MOF", "AM "], {"M": H, "O": O, "F": F, "A": AD}),
    "frozen_orichalcum_helmet": (["SSS", "O O"], {"S": S, "O": O}),
    "frozen_orichalcum_chestplate": (["S O", "SOS", "OSS"], {"S": S, "O": O}),
    "frozen_orichalcum_leggings": (["SOS", "S S", "O O"], {"S": S, "O": O}),
    "frozen_orichalcum_boots": (["S S", "O O"], {"S": S, "O": O}),
    "frozen_war_mace": ([" BB", "OBO", "|B "], {"B": B, "O": O, "|": "minecraft:stick"}),
}


def effect_icon():
    """광폭화: 푸른 서리 불꽃 속 붉은 눈."""
    im = Image.new("RGBA", (18, 18), (0, 0, 0, 0))
    rows = ["........1.........", ".......12....1....", "...1...122..12....", "...21.1222.122....", "..122.12322222.1..", "..1222233322221...", ".122233333332221..", ".122333333333221..",
            ".12R33333333R221..", ".12RR333333RR21...", ".1223RR33RR3321...", ".12233333333321...", "..122333333321....", "...1223443221.....", "....12244221......", "......1221........"]
    pal = {"1": (34, 74, 120), "2": (86, 160, 216), "3": (188, 228, 248), "4": (34, 74, 120), "R": (214, 40, 40)}
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch in pal: im.putpixel((x, y + 1), pal[ch] + (255,))
    im.save(os.path.join(A, "textures", "mob_effect", "frost_berserk.png"))


def data():
    for n, (pat, key) in SHAPED.items():
        wjson(os.path.join(D, "recipe", n + ".json"), {"type": "minecraft:crafting_shaped", "category": "equipment", "pattern": pat, "key": key, "result": {"id": af(n), "count": 1}})
    wjson(os.path.join(D, "recipe", "imugi_metalhide.json"), {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [af("imugi_hide"), AD], "result": {"id": H, "count": 1}})
    wjson(os.path.join(D, "tags", "item", "repairs_imugi_gear.json"), {"values": [H, F]})
    wjson(os.path.join(D, "tags", "item", "repairs_frozen_orichalcum.json"), {"values": [S]})
    wjson(os.path.join(D, "tags", "item", "repairs_frozen_war_mace.json"), {"values": [B]})
    slots = dict(zip(PIECES, ("head", "chest", "leg", "foot")))
    for t, vals in [(f"{slots[p]}_armor", [af("imugi_" + p), af("frozen_orichalcum_" + p)]) for p in PIECES] + [("swords", [af("imugi_spear")])]\
            + [("enchantable/" + e, [af("frozen_war_mace")]) for e in ("weapon", "melee_weapon", "sharp_weapon", "fire_aspect", "durability", "vanishing")]:
        path = os.path.join(ROOT, "data", "minecraft", "tags", "item", t + ".json")
        cur = json.load(open(path, encoding="utf-8")) if os.path.exists(path) else {"replace": False, "values": []}
        if t == "swords" and af("frozen_war_mace") in cur["values"]: cur["values"].remove(af("frozen_war_mace"))   # 둔기: 휩쓸기 없음
        cur["values"] += [v for v in vals if v not in cur["values"]]
        wjson(path, cur)


NETH = ("네더라이트와 같은 방어, 강도 3.5", "Netherite defense, toughness 3.5")
LANG = {
    "item.animalfolklore.imugi_metalhide": ("이무기의 금속가죽", "Imugi Metalhide"),
    "tooltip.animalfolklore.imugi_metalhide.0": ("이무기의 가죽에 아다만타이트를 입힌 재료: 이무기 가죽 방어구, 이무기 창", "Imugi hide fused with adamantite: for Imugi armor and the Imugi Spear"),
    "tooltip.animalfolklore.imugi_hide.0": ("아다만타이트와 합치면 이무기의 금속가죽", "Combine with adamantite for Imugi Metalhide"),
    "tooltip.animalfolklore.imugi_fang.0": ("이무기 창 재료", "Material for the Imugi Spear"),
    "item.animalfolklore.imugi_helmet": ("이무기 가죽 투구", "Imugi Hide Helmet"),
    "item.animalfolklore.imugi_chestplate": ("이무기 가죽 갑옷", "Imugi Hide Chestplate"),
    "item.animalfolklore.imugi_leggings": ("이무기 가죽 바지", "Imugi Hide Leggings"),
    "item.animalfolklore.imugi_boots": ("이무기 가죽 부츠", "Imugi Hide Boots"),
    "tooltip.animalfolklore.imugi_helmet.0": ("물속에서 숨 쉬고, 물속이 밝게 보인다", "Breathe and see clearly underwater"),
    "tooltip.animalfolklore.imugi_chestplate.0": ("독에 걸리지 않는다", "Immune to poison"),
    "tooltip.animalfolklore.imugi_leggings.0": ("물속에서 돌고래처럼 빨리 헤엄친다", "Swim fast like a dolphin"),
    "tooltip.animalfolklore.imugi_boots.0": ("물속에서 땅처럼 걷는다", "Walk underwater like on land"),
    **{f"tooltip.animalfolklore.imugi_{p}.1": NETH for p in PIECES},
    "item.animalfolklore.imugi_spear": ("이무기 창", "Imugi Spear"),
    "tooltip.animalfolklore.imugi_spear.0": ("피해 12, 사거리 +1블록, 찌를 때마다 독 II 5초 (언데드는 시듦)", "12 damage, +1 block reach, Poison II 5s on hit (Wither on undead)"),
    "tooltip.animalfolklore.imugi_spear.1": ("이미 중독된 상대에게 +4", "+4 against poisoned targets"),
    "item.animalfolklore.frozen_orichalcum_helmet": ("얼어붙은 오리할콘 전쟁헬멧", "Frozen Orichalcum War Helmet"),
    "item.animalfolklore.frozen_orichalcum_chestplate": ("얼어붙은 오리할콘 전쟁갑옷", "Frozen Orichalcum War Armor"),
    "item.animalfolklore.frozen_orichalcum_leggings": ("얼어붙은 오리할콘 전쟁바지", "Frozen Orichalcum War Leggings"),
    "item.animalfolklore.frozen_orichalcum_boots": ("얼어붙은 오리할콘 전쟁부츠", "Frozen Orichalcum War Boots"),
    **{f"tooltip.animalfolklore.frozen_orichalcum_{p}.0": ('받는 냉기 피해 -15%, 주는 냉기 피해 +5%', 'Cold damage taken -15%, cold damage dealt +5%') for p in PIECES},
    "tooltip.animalfolklore.frozen_orichalcum_helmet.1": ("둘레 4블록의 적에게 1초마다 냉기 피해 1", "Deals 1 cold damage per second to foes within 4 blocks"),
    "tooltip.animalfolklore.frozen_orichalcum_chestplate.1": ("공격받으면 5% 확률로 10초 광폭화 (주는 피해 +30%, 받는 피해 +10%)", "5% chance when hit to go berserk for 10s (+30% damage dealt, +10% taken)"),
    "tooltip.animalfolklore.frozen_orichalcum_boots.1": ("무겁다: 이동 속도 -15%", "Heavy: -15% movement speed"),
    "effect.animalfolklore.frost_berserk": ("광폭화", "Berserk"),
    "item.animalfolklore.frozen_war_mace": ("얼어붙은 전쟁둔기", "Frozen War Mace"),
    "tooltip.animalfolklore.frozen_war_mace.0": ("피해 11 + 냉기 5 · 공격 속도 0.8", "11 damage + 5 cold · 0.8 attack speed"),
    "tooltip.animalfolklore.frozen_war_mace.1": ("15% 확률로 기절 2초, 25% 확률로 얼어붙음 5초", "15% chance to stun for 2s, 25% chance to freeze for 5s"),
    "tooltip.animalfolklore.frozen_war_mace.2": ("휩쓸기 없음", "No sweeping"),
    "jei.animalfolklore.info.imugi_metalhide.0": ("이무기의 가죽 1 + 아다만타이트 1. 이무기 가죽 방어구 4종과 이무기 창의 재료이자 수리 재료.", "1 Imugi Hide + 1 Adamantite. Used to craft and repair Imugi armor and the Imugi Spear."),
    "jei.animalfolklore.info.imugi_spear.0": ("피해 12, 공격 속도 1.2, 사거리 +1. 찌를 때마다 독 II 5초(언데드는 시듦), 이미 중독된 상대에게 +4.", "12 damage, 1.2 speed, +1 reach. Poison II 5s on hit (Wither on undead), +4 against poisoned targets."),
    "jei.animalfolklore.info.frozen_orichalcum.0": ("얼어붙은 갑주 조각과 오리할콘으로 만든다. 방어 3·8·6·3, 강도 3, 밀치기 저항 10%씩. 부위마다 받는 냉기 피해 -15%·주는 냉기 피해 +5%. 헬멧은 둘레 적에게 냉기, 갑옷은 광폭화, 부츠는 이동 속도 -15%. 얼어붙은 갑주 조각으로 수리.", "Made from Frozen Armor Shards and Orichalcum. Armor 3/8/6/3, toughness 3, 10% knockback resistance each. Each piece: -15% cold damage taken, +5% cold dealt. Helmet: cold aura. Chest: berserk. Boots: -15% speed. Repaired with Frozen Armor Shards."),
    "jei.animalfolklore.info.frozen_war_mace.0": ("서리뼈와 오리할콘으로 만든다. 피해 11 + 냉기 5, 공격 속도 0.8. 기절 15%·얼어붙음 25%, 휩쓸기 없음. 힘이 다 차지 않은 공격은 냉기 피해가 줄고 기절·얼어붙음이 없다. 서리뼈로 수리.", "Made from Frost Bones and Orichalcum. 11 damage + 5 cold, 0.8 speed. 15% stun, 25% freeze, no sweep. Weak swings deal less cold and never stun or freeze. Repaired with Frost Bones."),
    "jei.animalfolklore.info.frozen_armor_shard.0": ("드라우그가 떨어뜨린다. 오리할콘과 함께 얼어붙은 오리할콘 전쟁장비를 만들고 고친다.", "Dropped by the Draugr. Used with orichalcum to craft and repair Frozen Orichalcum war gear."),
    "jei.animalfolklore.info.frost_bone.0": ("드라우그가 떨어뜨린다. 오리할콘과 함께 얼어붙은 전쟁둔기를 만들고 고친다.", "Dropped by the Draugr. Used with orichalcum to craft and repair the Frozen War Mace."),
}


def lang():
    for i, code in enumerate(("ko_kr", "en_us")):
        p = os.path.join(A, "lang", code + ".json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update({k: v[i] for k, v in LANG.items()})
        wjson(p, cur)


if __name__ == "__main__":
    armor_icons(); metalhide_icon(); effect_icon(); data(); lang()
    print("mythic gear ok")
