# 신수 장비 (사방신 4부위 + 기린 5종) · 신수 단조 견본 · 한계 돌파석 · 마법부여 · 오행 태그 · 조합법 · 번역.
# 실행: python3 tools/divine_gear_gen.py  (저장소 루트에서)
import json, math, os, random, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from sea_gen import A, D, NS, Tex, wjson, save_item, outline

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "src", "main", "resources")
MC = os.path.join(RES, "data", "minecraft")
TEX = os.path.join(A, "textures")
rnd = random.Random(1118)

# 보스 막이 방어구 아이콘 모양을 그대로 빌린다
_src = open(os.path.join(HERE, "ward_armor_textures.py"), encoding="utf-8").read()
ICONS = {}
exec(re.search(r"^ICONS = \{.*?^\}", _src, re.S | re.M).group(0), {}, ns := {})
ICONS = ns["ICONS"]

SETS = {
    "black_tortoise": dict(base=[(26, 40, 36), (44, 70, 58), (72, 108, 90)], spot=[(120, 210, 186), (70, 150, 140)],
                           trim=[(24, 26, 32), (44, 48, 58), (96, 106, 118)]),
    "vermilion": dict(base=[(140, 26, 22), (192, 50, 30), (232, 96, 40)], spot=[(255, 204, 70), (255, 150, 40)],
                      trim=[(238, 196, 60), (204, 150, 40), (255, 232, 130)]),
    "azure_dragon": dict(base=[(28, 56, 126), (46, 94, 178), (92, 150, 222)], spot=[(250, 220, 96), (200, 240, 255)],
                         trim=[(226, 234, 244), (160, 186, 224), (238, 196, 60)]),
    "white_tiger": dict(base=[(212, 212, 206), (238, 238, 232), (196, 196, 192)], spot=[(28, 28, 32), (58, 58, 64)],
                        trim=[(176, 176, 184), (146, 146, 156), (238, 196, 60)]),
    "qilin": dict(base=[(36, 112, 84), (62, 150, 110), (150, 210, 160)], spot=[(255, 222, 96), (236, 110, 40)],
                  trim=[(238, 196, 60), (204, 150, 40), (255, 236, 150)]),
}
PIECES = {"black_tortoise_helmet": ("black_tortoise", "helmet"), "vermilion_chestplate": ("vermilion", "chestplate"),
          "vermilion_winged_chestplate": ("vermilion", "chestplate"), "azure_dragon_leggings": ("azure_dragon", "leggings"),
          "white_tiger_boots": ("white_tiger", "boots"), "qilin_helmet": ("qilin", "helmet"), "qilin_chestplate": ("qilin", "chestplate"),
          "qilin_winged_chestplate": ("qilin", "chestplate"), "qilin_leggings": ("qilin", "leggings"), "qilin_boots": ("qilin", "boots")}


def jit(c, a=6):
    return tuple(max(0, min(255, v + rnd.randint(-a, a))) for v in c) + (255,)


def scale_px(p, x, y):
    row = y // 2
    lx = (x + (row % 2) * 2) % 4
    edge = (y % 2 == 1) or lx == 0
    c = p["base"][0] if edge else p["base"][1 if lx in (1, 3) else 2]
    if not edge and rnd.random() < 0.1:
        c = p["spot"][rnd.randrange(2)]
    return jit(c)


def trim_px(p, x, y):
    return jit(p["trim"][(x * 7 + y * 3 + rnd.randrange(3)) % 3], 8)


def icon(set_id, piece, winged):
    p = SETS[set_id]
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(ICONS[piece]):
        for x, ch in enumerate(row):
            if ch == "#":
                c = scale_px(p, x, y)
                shade = 1.12 - 0.02 * y
                img.putpixel((x, y), tuple(max(0, min(255, int(v * shade))) for v in c[:3]) + (255,))
            elif ch == "t":
                img.putpixel((x, y), trim_px(p, x, y))
    if winged:   # 양옆에 불꽃 깃
        for i in range(6):
            for side in (0, 15):
                x = side if side == 0 else 15
                y = 3 + i
                img.putpixel((x if i % 2 else (1 if side == 0 else 14), y), (255, 140 + i * 15, 40, 255))
    edge = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            if img.getpixel((x, y))[3] == 0 and any(0 <= x + dx < 16 and 0 <= y + dy < 16 and img.getpixel((x + dx, y + dy))[3] > 0
                                                     for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                edge.putpixel((x, y), (30, 26, 24, 255))
    edge.alpha_composite(img)
    return edge


def faces(u, v, w, h, d):
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h),
            "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}


def paint(img, p, rect, rows=None, trim_rows=(), trim_cols=False):
    x0, y0, w, h = rect
    for y in range(y0, y0 + h):
        ly = y - y0
        if rows is not None and ly not in rows:
            continue
        for x in range(x0, x0 + w):
            lx = x - x0
            t = ly in trim_rows or (trim_cols and lx in (0, w - 1))
            img.putpixel((x, y), trim_px(p, x, y) if t else scale_px(p, x, y))


def worn(set_id):
    p = SETS[set_id]
    a = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    for k, r in faces(0, 0, 8, 8, 8).items():
        if k == "front":
            x0, y0, w, h = r
            for y in range(y0, y0 + h):
                for x in range(x0, x0 + w):
                    lx, ly = x - x0, y - y0
                    if ly <= 1 or lx in (0, 7) or (ly >= 6 and lx in (1, 6)):
                        a.putpixel((x, y), trim_px(p, x, y) if ly == 1 or lx in (0, 7) else scale_px(p, x, y))
        elif k != "bottom":
            paint(a, p, r, trim_rows=(r[3] - 1,) if k != "top" else ())
    # 투구 위 장식: 현무 등딱지 무늬 / 기린 외뿔 자리 (윗면 가운데 금)
    if set_id in ("qilin", "black_tortoise"):
        x0, y0, w, h = faces(0, 0, 8, 8, 8)["top"]
        for x in range(x0 + 3, x0 + 5):
            for y in range(y0 + 2, y0 + 6):
                a.putpixel((x, y), jit((238, 196, 60)))
    body = faces(16, 16, 8, 12, 4)
    for k, r in body.items():
        if k == "top":
            paint(a, p, r)
        elif k != "bottom":
            paint(a, p, r, trim_rows=(0, r[3] - 1), trim_cols=k in ("front", "back"))
    # 가슴 한가운데 문장 (금 테 + 점)
    fx, fy, _, _ = body["front"]
    for x in range(fx + 2, fx + 6):
        for y in range(fy + 3, fy + 7):
            edge = x in (fx + 2, fx + 5) or y in (fy + 3, fy + 6)
            a.putpixel((x, y), jit((238, 196, 60)) if edge else jit(p["spot"][0]))
    for k, r in faces(40, 16, 4, 12, 4).items():
        if k == "top":
            paint(a, p, r)
        elif k != "bottom":
            paint(a, p, r, rows=range(0, 6), trim_rows=(5,))
    leg = faces(0, 16, 4, 12, 4)
    for k, r in leg.items():
        if k == "bottom":
            paint(a, p, r)
        elif k != "top":
            paint(a, p, r, rows=range(8, 12), trim_rows=(8,))
    a.save(os.path.join(TEX, "entity/equipment/humanoid", f"{set_id}.png"))
    b = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    for k, r in body.items():
        if k not in ("top", "bottom"):
            paint(b, p, r, rows=range(7, 12), trim_rows=(7,))
    for k, r in leg.items():
        if k not in ("top", "bottom"):
            paint(b, p, r, rows=range(0, 10), trim_rows=(0, 9))
    b.save(os.path.join(TEX, "entity/equipment/humanoid_leggings", f"{set_id}.png"))


def textures():
    for s in SETS:
        worn(s)
        layers = {"humanoid": [{"texture": f"{NS}:{s}"}], "humanoid_leggings": [{"texture": f"{NS}:{s}"}]}
        wjson(os.path.join(A, "equipment", f"{s}.json"), {"layers": layers})
    for s in ("vermilion", "qilin"):
        wjson(os.path.join(A, "equipment", f"{s}_winged.json"), {"layers": {
            "humanoid": [{"texture": f"{NS}:{s}"}], "wings": [{"texture": f"{NS}:phoenix_wings"}]}})
    for name, (s, piece) in PIECES.items():
        save_item(name, icon(s, piece, "winged" in name))
    # 신수 단조 견본: 네더라이트 견본 모양 + 오방색 테
    T = Tex(16, 16, 9)
    for x in range(3, 13):
        for y in range(1, 15):
            edge = x in (3, 12) or y in (1, 14)
            c = [(60, 120, 230), (230, 60, 50), (240, 240, 240), (40, 34, 50)][(x + y) % 4] if edge else (52, 48, 56) if (x * y) % 5 else (90, 84, 96)
            T.px(x, y, c, 3)
    for x, y in ((7, 5), (8, 5), (6, 6), (9, 6), (7, 7), (8, 7), (7, 8), (8, 8), (6, 9), (9, 9), (7, 10), (8, 10)):
        T.px(x, y, (238, 196, 60), 2)
    outline(T, (20, 18, 24)); save_item("divine_smithing_template", T.img)

    def stone(name, core, glow):
        T = Tex(16, 16, len(name))
        for x in range(16):
            for y in range(16):
                d = abs(x - 7.5) / 5.5 + abs(y - 7.5) / 7.0
                if d <= 1:
                    c = glow if d < 0.35 else core if (x + y) % 3 else tuple(min(255, v + 40) for v in core)
                    T.px(x, y, c, 3)
        outline(T, (24, 20, 30)); save_item(name, T.img)
    stone("limit_break_stone", (110, 60, 170), (255, 220, 120))
    stone("qilin_break_stone", (40, 140, 100), (255, 250, 200))


# ------------------------------------------------------------------ 데이터
def tag(path, values, replace=False):
    p = os.path.join(RES, "data", path)
    cur = {"replace": replace, "values": []}
    if os.path.exists(p):
        cur = json.load(open(p))
    for v in values:
        if v not in cur["values"]:
            cur["values"].append(v)
    wjson(p, cur)


def data():
    ns = lambda *ids: [f"{NS}:{i}" for i in ids]
    # 수리 재료
    for t, item in (("repairs_black_tortoise_helmet", "black_tortoise_shell"), ("repairs_vermilion_chestplate", "vermilion_plume"),
                    ("repairs_azure_dragon_leggings", "azure_dragon_scale"), ("repairs_white_tiger_boots", "white_tiger_claw"),
                    ("repairs_qilin_armor", "qilin_scale")):
        tag(f"{NS}/tags/item/{t}.json", ns(item))
    tag(f"{NS}/tags/item/guardian_materials.json", ns("black_tortoise_shell", "vermilion_plume", "azure_dragon_scale", "white_tiger_claw"))
    tag(f"{NS}/tags/item/divine_materials.json", ["#" + f"{NS}:guardian_materials"] + ns("qilin_scale"))
    # 바닐라 방어구 태그 (마법부여·장식 등)
    tag("minecraft/tags/item/head_armor.json", ns("black_tortoise_helmet", "qilin_helmet"))
    tag("minecraft/tags/item/chest_armor.json", ns("vermilion_chestplate", "vermilion_winged_chestplate", "qilin_chestplate", "qilin_winged_chestplate"))
    tag("minecraft/tags/item/leg_armor.json", ns("azure_dragon_leggings", "qilin_leggings"))
    tag("minecraft/tags/item/foot_armor.json", ns("white_tiger_boots", "qilin_boots"))
    # 오행
    el_items = {"water": ns("frost_diamond_sword", "black_tortoise_helmet"), "fire": ns("vermilion_chestplate", "vermilion_winged_chestplate"),
                "metal": ns("bristle_mace", "white_tiger_boots"), "wood": ns("storm_wind_sword", "azure_dragon_leggings"),
                "earth": ns("qilin_helmet", "qilin_chestplate", "qilin_winged_chestplate", "qilin_leggings", "qilin_boots")}
    el_mobs = {"water": ns("black_tortoise", "dragon_king", "draugr", "water_ghost"), "fire": ns("vermilion_bird", "salamander", "fire_rat"),
               "metal": ns("white_tiger", "bulgasari", "jangsanbeom"), "wood": ns("azure_dragon", "raiju", "harpy"), "earth": ns("qilin")}
    for e in el_items:
        tag(f"{NS}/tags/item/element/{e}.json", el_items[e])
        tag(f"{NS}/tags/entity_type/element/{e}.json", el_mobs[e])
    tag(f"{NS}/tags/entity_type/divine_beasts.json", ns("vermilion_bird", "black_tortoise", "white_tiger", "azure_dragon", "dragon_king", "qilin", "haetae", "umibozu"))
    # 마법부여
    tag(f"{NS}/tags/item/enchantable/divine_weapon.json", ["#minecraft:enchantable/sharp_weapon", "#minecraft:enchantable/bow",
                                                         "#minecraft:enchantable/crossbow", "#minecraft:enchantable/trident", "#minecraft:enchantable/mace"])
    wjson(os.path.join(D, "enchantment", "divine_bane.json"), {
        "description": {"translate": "enchantment.animalfolklore.divine_bane"},
        "supported_items": f"#{NS}:enchantable/divine_weapon", "weight": 2, "max_level": 5,
        "min_cost": {"base": 5, "per_level_above_first": 8}, "max_cost": {"base": 25, "per_level_above_first": 8},
        "anvil_cost": 4, "slots": ["mainhand"], "exclusive_set": "#minecraft:exclusive_set/damage",
        "effects": {"minecraft:damage": [{"effect": {"type": "minecraft:add", "value": {"type": "minecraft:linear", "base": 3.0, "per_level_above_first": 3.0}},
                                          "requirements": {"condition": "minecraft:entity_properties", "entity": "this",
                                                           "predicate": {"type": f"#{NS}:divine_beasts"}}}]}})
    wjson(os.path.join(D, "enchantment", "armor_pierce.json"), {
        "description": {"translate": "enchantment.animalfolklore.armor_pierce"},
        "supported_items": f"#{NS}:enchantable/divine_weapon", "weight": 2, "max_level": 4,
        "min_cost": {"base": 10, "per_level_above_first": 9}, "max_cost": {"base": 40, "per_level_above_first": 9},
        "anvil_cost": 4, "slots": ["mainhand"], "effects": {}})
    tag("minecraft/tags/enchantment/exclusive_set/damage.json", ns("divine_bane"))
    tag("minecraft/tags/enchantment/in_enchanting_table.json", ns("divine_bane", "armor_pierce"))
    tag("minecraft/tags/enchantment/non_treasure.json", ns("divine_bane", "armor_pierce"))
    tag("minecraft/tags/enchantment/tradeable.json", ns("divine_bane", "armor_pierce"))
    # 조합법
    R = os.path.join(D, "recipe")
    wjson(os.path.join(R, "divine_smithing_template.json"), {"type": "minecraft:crafting_shaped", "category": "misc",
          "pattern": [" M ", "MNM", " M "], "key": {"M": f"#{NS}:divine_materials", "N": "minecraft:netherite_scrap"},
          "result": {"id": f"{NS}:divine_smithing_template", "count": 1}})
    wjson(os.path.join(R, "limit_break_stone.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
          "ingredients": [f"#{NS}:guardian_materials", f"#{NS}:guardian_materials", "minecraft:lapis_block", "minecraft:amethyst_shard"],
          "result": {"id": f"{NS}:limit_break_stone", "count": 2}})
    wjson(os.path.join(R, "qilin_break_stone.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
          "ingredients": [f"{NS}:qilin_scale", f"{NS}:qilin_scale", "minecraft:diamond_block", "minecraft:echo_shard"],
          "result": {"id": f"{NS}:qilin_break_stone", "count": 1}})
    smith = [("netherite_helmet", "black_tortoise_shell", "black_tortoise_helmet"), ("netherite_chestplate", "vermilion_plume", "vermilion_chestplate"),
             ("netherite_leggings", "azure_dragon_scale", "azure_dragon_leggings"), ("netherite_boots", "white_tiger_claw", "white_tiger_boots"),
             (f"{NS}:black_tortoise_helmet", "qilin_scale", "qilin_helmet"), (f"{NS}:vermilion_chestplate", "qilin_scale", "qilin_chestplate"),
             (f"{NS}:vermilion_winged_chestplate", "qilin_scale", "qilin_winged_chestplate"),
             (f"{NS}:azure_dragon_leggings", "qilin_scale", "qilin_leggings"), (f"{NS}:white_tiger_boots", "qilin_scale", "qilin_boots")]
    for base, add, out in smith:
        wjson(os.path.join(R, f"{out}_smithing.json"), {"type": "minecraft:smithing_transform", "template": f"{NS}:divine_smithing_template",
              "base": base if ":" in base else f"minecraft:{base}", "addition": f"{NS}:{add}", "result": {"id": f"{NS}:{out}"}})
    # 날개 달기: 견본 자리에 불사조 날개
    for base, out in (("vermilion_chestplate", "vermilion_winged_chestplate"), ("qilin_chestplate", "qilin_winged_chestplate")):
        wjson(os.path.join(R, f"{out}.json"), {"type": "minecraft:smithing_transform", "template": f"{NS}:phoenix_wings",
              "base": f"{NS}:{base}", "addition": f"{NS}:phoenix_feather", "result": {"id": f"{NS}:{out}"}})


def lang():
    ko = {
        "item.animalfolklore.black_tortoise_helmet": "현무의 투구",
        "item.animalfolklore.vermilion_chestplate": "주작의 갑옷",
        "item.animalfolklore.vermilion_winged_chestplate": "날개 돋친 주작의 갑옷",
        "item.animalfolklore.azure_dragon_leggings": "청룡의 각반",
        "item.animalfolklore.white_tiger_boots": "백호의 신발",
        "item.animalfolklore.qilin_helmet": "기린의 투구",
        "item.animalfolklore.qilin_chestplate": "기린의 갑옷",
        "item.animalfolklore.qilin_winged_chestplate": "날개 돋친 기린의 갑옷",
        "item.animalfolklore.qilin_leggings": "기린의 각반",
        "item.animalfolklore.qilin_boots": "기린의 신발",
        "item.animalfolklore.divine_smithing_template": "신수 단조 견본",
        "item.animalfolklore.limit_break_stone": "한계 돌파석",
        "item.animalfolklore.qilin_break_stone": "신수의 돌파석",
        "enchantment.animalfolklore.divine_bane": "신수 사냥",
        "enchantment.animalfolklore.armor_pierce": "갑옷 꿰뚫기",
        "message.animalfolklore.vermilion_rebirth": "주작의 불꽃 속에서 다시 일어났다! (%s분 뒤 다시)",
    }
    tips = {
        "black_tortoise_helmet": ["숨이 줄지 않는다 (물속에서 끝없이)", "오행: 물 — 주작에게 1.5배", "네더라이트보다 한 단 단단하다"],
        "vermilion_chestplate": ["쓰러지면 체력 40%로 불꽃 속에서 다시 일어난다 (5분에 한 번)", "오행: 불 — 백호에게 1.5배", "대장장이 작업대에서 불사조 날개를 달 수 있다"],
        "vermilion_winged_chestplate": ["쓰러지면 다시 일어난다 (5분에 한 번), 겉날개처럼 난다", "활공 중 스페이스: 날갯짓 가속, 불꽃 자취·화염 저항", "오행: 불 — 백호에게 1.5배"],
        "azure_dragon_leggings": ["공중에서 스페이스: 구름을 밟고 한 번 더 뛴다", "비·뇌우 속에서 이동 +25%·공격 속도 +20%, 번개·마비·기절 면역", "오행: 나무 — 기린에게 1.5배"],
        "white_tiger_boots": ["달리면 +30%, 한 칸 반을 그냥 오른다, 낙하 피해 없음", "출혈 면역, 근접 공격에 25% 확률로 출혈 3초", "오행: 쇠 — 청룡에게 1.5배"],
        "qilin_helmet": ["현무의 투구 능력 + 더 단단함", "오행: 흙 — 현무에게 1.5배", "기린 네 벌: 오행 조화 (사방신의 오라를 모두 막음)"],
        "qilin_chestplate": ["주작의 갑옷 능력 + 더 단단함", "오행: 흙 — 현무에게 1.5배", "기린 네 벌: 오행 조화 (사방신의 오라를 모두 막음)"],
        "qilin_winged_chestplate": ["날개 돋친 주작의 갑옷 능력 + 더 단단함", "오행: 흙 — 현무에게 1.5배", "기린 네 벌: 오행 조화 (사방신의 오라를 모두 막음)"],
        "qilin_leggings": ["청룡의 각반 능력 + 더 단단함", "오행: 흙 — 현무에게 1.5배", "기린 네 벌: 오행 조화 (사방신의 오라를 모두 막음)"],
        "qilin_boots": ["백호의 신발 능력 + 더 단단함", "오행: 흙 — 현무에게 1.5배", "기린 네 벌: 오행 조화 (사방신의 오라를 모두 막음)"],
        "divine_smithing_template": ["대장장이 작업대: 네더라이트 장비 + 사방신 재료 → 사방신 장비", "사방신 장비 + 기린의 비늘 → 기린 장비"],
        "limit_break_stone": ["모루 오른쪽에 넣으면 상한에 닿은 마법부여가 한 단 오른다", "상한 +2까지 (날카로움 VII, 보호 VI, 내구성 V)", "보호는 바닐라 한도 때문에 V 넘게는 효과가 작다"],
        "qilin_break_stone": ["모루 오른쪽에 넣으면 상한에 닿은 마법부여가 한 단 오른다", "상한의 두 배까지 (날카로움 X, 보호 VIII, 내구성 VI)", "기린의 비늘로 만든다"],
    }
    for k, lines in tips.items():
        for i, t in enumerate(lines):
            ko[f"tooltip.animalfolklore.{k}.{i}"] = t
    en = {
        "item.animalfolklore.black_tortoise_helmet": "Black Tortoise Helm", "item.animalfolklore.vermilion_chestplate": "Vermilion Cuirass",
        "item.animalfolklore.vermilion_winged_chestplate": "Winged Vermilion Cuirass", "item.animalfolklore.azure_dragon_leggings": "Azure Dragon Greaves",
        "item.animalfolklore.white_tiger_boots": "White Tiger Boots", "item.animalfolklore.qilin_helmet": "Qilin Helm",
        "item.animalfolklore.qilin_chestplate": "Qilin Cuirass", "item.animalfolklore.qilin_winged_chestplate": "Winged Qilin Cuirass",
        "item.animalfolklore.qilin_leggings": "Qilin Greaves", "item.animalfolklore.qilin_boots": "Qilin Boots",
        "item.animalfolklore.divine_smithing_template": "Divine Smithing Template", "item.animalfolklore.limit_break_stone": "Limit Break Stone",
        "item.animalfolklore.qilin_break_stone": "Divine Break Stone",
        "enchantment.animalfolklore.divine_bane": "Divine Bane", "enchantment.animalfolklore.armor_pierce": "Armor Pierce",
        "message.animalfolklore.vermilion_rebirth": "You rise again from the Vermilion flames! (again in %s min)",
    }
    en_tips = {
        "black_tortoise_helmet": ["Your breath never runs out", "Element: Water - x1.5 vs Vermilion Bird", "One step above netherite"],
        "vermilion_chestplate": ["When you fall, rise again at 40% health (once per 5 min)", "Element: Fire - x1.5 vs White Tiger", "Phoenix wings can be added at a smithing table"],
        "vermilion_winged_chestplate": ["Rise again (once per 5 min), glides like an elytra", "Space while gliding: wing beat, flame trail, fire resistance", "Element: Fire - x1.5 vs White Tiger"],
        "azure_dragon_leggings": ["Space in midair: jump once more on a cloud", "In rain: +25% speed, +20% attack speed; immune to lightning, paralysis, stun", "Element: Wood - x1.5 vs Qilin"],
        "white_tiger_boots": ["+30% sprint speed, step up 1.5 blocks, no fall damage", "Immune to bleeding; melee hits 25% bleed for 3s", "Element: Metal - x1.5 vs Azure Dragon"],
        "qilin_helmet": ["Black Tortoise Helm abilities, tougher", "Element: Earth - x1.5 vs Black Tortoise", "Full Qilin set: blocks every guardian aura"],
        "qilin_chestplate": ["Vermilion Cuirass abilities, tougher", "Element: Earth - x1.5 vs Black Tortoise", "Full Qilin set: blocks every guardian aura"],
        "qilin_winged_chestplate": ["Winged Vermilion Cuirass abilities, tougher", "Element: Earth - x1.5 vs Black Tortoise", "Full Qilin set: blocks every guardian aura"],
        "qilin_leggings": ["Azure Dragon Greaves abilities, tougher", "Element: Earth - x1.5 vs Black Tortoise", "Full Qilin set: blocks every guardian aura"],
        "qilin_boots": ["White Tiger Boots abilities, tougher", "Element: Earth - x1.5 vs Black Tortoise", "Full Qilin set: blocks every guardian aura"],
        "divine_smithing_template": ["Smithing: netherite gear + guardian material -> guardian gear", "Guardian gear + Qilin scale -> Qilin gear"],
        "limit_break_stone": ["In an anvil, raises every maxed enchantment by one", "Up to max +2 (Sharpness VII, Protection VI, Unbreaking V)", "Protection past V does little (vanilla cap)"],
        "qilin_break_stone": ["In an anvil, raises every maxed enchantment by one", "Up to double the max (Sharpness X, Protection VIII, Unbreaking VI)", "Made from Qilin scales"],
    }
    for k, lines in en_tips.items():
        for i, t in enumerate(lines):
            en[f"tooltip.animalfolklore.{k}.{i}"] = t
    for code, d in (("ko_kr", ko), ("en_us", en)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update(d)
        wjson(p, cur)


if __name__ == "__main__":
    textures(); data(); lang()
    print("divine gear ok")
