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

# 2026-12-21: 하위 신수의 혼 4종 삭제, 소혼·검 진화 라인은 tools/guardian_tier_gen.py 가 맡는다.
# 이 스크립트를 그대로 돌리면 예전 소혼 조합법·번역(하위 신수의 혼)을 다시 써 버리므로 --force 없이는 멈춘다.
if __name__ == "__main__" and "--force" not in sys.argv:
    sys.exit("divine_gear_gen.py: 예전 생성기 (2026-12-21 이후 guardian_tier_gen.py 와 충돌). 꼭 필요하면 --force")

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
    # 혼: 빛나는 불꽃 모양 구슬 (속성 빛깔)
    def soul(name, core, glow, ring=None):
        T = Tex(16, 16, len(name) * 3)
        for x in range(16):
            for y in range(16):
                dx, dy = (x - 7.5) / 5.0, (y - 9.0) / 5.0
                flame = y < 9 and abs(x - 7.5) < (y - 1) * 0.55
                if dx * dx + dy * dy <= 1 or flame:
                    d = math.hypot(dx, dy)
                    c = glow if d < 0.45 else core
                    if ring and d > 0.8 and not flame:
                        c = ring[(x + y) % len(ring)]
                    T.px(x, y, c, 4)
        outline(T, (20, 18, 28)); save_item(name, T.img)
    soul("lesser_four_soul", (120, 110, 130), (230, 230, 240), [(220, 80, 30), (170, 176, 186), (60, 120, 200), (70, 150, 90)])
    soul("vermilion_soul", (200, 30, 30), (255, 220, 90), [(238, 196, 60)])
    soul("black_tortoise_soul", (30, 40, 60), (120, 210, 190), [(238, 196, 60)])
    soul("white_tiger_soul", (230, 230, 230), (255, 255, 255), [(30, 30, 34), (238, 196, 60)])
    soul("azure_dragon_soul", (40, 90, 200), (190, 230, 255), [(238, 196, 60)])
    soul("four_guardian_soul", (110, 80, 150), (255, 240, 200), [(60, 120, 230), (230, 60, 50), (240, 240, 240), (40, 34, 50)])
    soul("qilin_soul", (60, 150, 110), (255, 236, 150), [(238, 196, 60), (236, 110, 40)])

    # 검: 날·가드·손잡이
    def sword(name, blade, edge, guard, grip, gem=None):
        T = Tex(16, 16, len(name))
        for i in range(10):            # 날 (오른쪽 위로)
            x, y = 5 + i, 10 - i
            T.px(x, y, blade, 3); T.px(x - 1, y, edge, 3); T.px(x, y + 1, edge if i < 9 else blade, 3)
        for k in range(-2, 3):         # 가드
            T.px(4 + k, 11 + k, guard, 2)
        for i in range(3):             # 손잡이
            T.px(3 - i, 12 + i, grip, 2)
        if gem: T.px(4, 11, gem, 0)
        outline(T, (20, 18, 24)); save_item(name, T.img)
    sword("lesser_guardian_sword", (170, 176, 190), (230, 234, 244), (90, 80, 100), (50, 40, 60), (120, 200, 180))
    sword("flame_scale_sword", (226, 96, 40), (255, 190, 90), (60, 40, 36), (90, 40, 30), (255, 230, 120))
    sword("iron_bristle_sword", (186, 192, 202), (240, 244, 250), (90, 96, 106), (220, 214, 200), (154, 14, 20))
    sword("four_guardian_sword", (200, 210, 230), (255, 255, 255), (238, 196, 60), (60, 40, 70), (110, 80, 150))   # 그림은 tools/beast_weapon3d.py --write 가 사용자 그림(tools/art/four_guardian_sword_icon.png)으로 덮어쓴다
    sword("qilin_sword", (150, 220, 170), (255, 250, 210), (238, 196, 60), (36, 112, 84), (236, 110, 40))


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
    el_items = {"water": ns("frost_diamond_sword", "black_tortoise_helmet"), "fire": ns("flame_scale_sword", "vermilion_chestplate", "vermilion_winged_chestplate"),
                "metal": ns("iron_bristle_sword", "white_tiger_boots"), "wood": ns("storm_wind_sword", "azure_dragon_leggings"),
                "earth": ns("qilin_helmet", "qilin_chestplate", "qilin_winged_chestplate", "qilin_leggings", "qilin_boots", "qilin_sword")}
    el_mobs = {"water": ns("black_tortoise", "dragon_king", "draugr", "water_ghost"), "fire": ns("vermilion_bird", "salamander", "fire_rat"),
               "metal": ns("white_tiger", "bulgasari", "jangsanbeom"), "wood": ns("azure_dragon", "raiju", "harpy"), "earth": ns("qilin")}
    for e in el_items:
        tag(f"{NS}/tags/item/element/{e}.json", el_items[e])
        tag(f"{NS}/tags/entity_type/element/{e}.json", el_mobs[e])
    tag(f"{NS}/tags/entity_type/divine_beasts.json", ns("vermilion_bird", "black_tortoise", "white_tiger", "azure_dragon", "dragon_king", "qilin", "haetae", "umibozu"))
    # 마법부여
    tag(f"{NS}/tags/item/enchantable/divine_weapon.json", ["#minecraft:enchantable/sharp_weapon", "#minecraft:enchantable/bow",
                                                         "#minecraft:enchantable/crossbow", "#minecraft:enchantable/trident", "#minecraft:enchantable/mace"])
    tag(f"{NS}/tags/item/enchantable/pierce_weapon.json", ["#minecraft:swords", "#minecraft:enchantable/bow"])
    wjson(os.path.join(D, "enchantment", "divine_bane.json"), {
        "description": {"translate": "enchantment.animalfolklore.divine_bane"},
        "supported_items": f"#{NS}:enchantable/divine_weapon", "weight": 2, "max_level": 5,
        "min_cost": {"base": 5, "per_level_above_first": 8}, "max_cost": {"base": 25, "per_level_above_first": 8},
        "anvil_cost": 4, "slots": ["mainhand"], "exclusive_set": "#minecraft:exclusive_set/damage",
        "effects": {"minecraft:damage": [{"effect": {"type": "minecraft:add", "value": {"type": "minecraft:linear", "base": 1.5, "per_level_above_first": 1.5}},
                                          "requirements": {"condition": "minecraft:entity_properties", "entity": "this",
                                                           "predicate": {"type": f"#{NS}:divine_beasts"}}}]}})
    wjson(os.path.join(D, "enchantment", "armor_pierce.json"), {
        "description": {"translate": "enchantment.animalfolklore.armor_pierce"},
        "supported_items": f"#{NS}:enchantable/pierce_weapon", "weight": 2, "max_level": 10,
        "min_cost": {"base": 10, "per_level_above_first": 9}, "max_cost": {"base": 40, "per_level_above_first": 9},
        "anvil_cost": 4, "slots": ["mainhand"], "effects": {}})
    tag("minecraft/tags/enchantment/exclusive_set/damage.json", ns("divine_bane"))
    tag("minecraft/tags/enchantment/in_enchanting_table.json", ns("divine_bane", "armor_pierce"))
    tag("minecraft/tags/enchantment/non_treasure.json", ns("divine_bane", "armor_pierce"))
    tag("minecraft/tags/enchantment/tradeable.json", ns("divine_bane", "armor_pierce"))
    # 진화 단계 태그 (마법부여 최대 단계)
    wards = ["flowing_frost_helmet", "heatproof_scale_chestplate", "storm_feather_leggings", "bristle_fur_boots"]
    tag(f"{NS}/tags/item/tier/lesser.json", ns(*wards, "lesser_guardian_sword", "flame_scale_sword", "iron_bristle_sword", "frost_diamond_sword", "storm_wind_sword"))
    tag(f"{NS}/tags/item/tier/divine.json", ns("black_tortoise_helmet", "vermilion_chestplate", "vermilion_winged_chestplate", "azure_dragon_leggings",
                                               "white_tiger_boots", "four_guardian_sword"))
    tag(f"{NS}/tags/item/tier/qilin.json", ns("qilin_helmet", "qilin_chestplate", "qilin_winged_chestplate", "qilin_leggings", "qilin_boots", "qilin_sword"))
    tag(f"{NS}/tags/item/repairs_four_guardian_sword.json", ns("vermilion_plume", "black_tortoise_shell", "white_tiger_claw", "azure_dragon_scale"))
    tag("minecraft/tags/item/swords.json", ns("flame_scale_sword", "iron_bristle_sword", "four_guardian_sword", "qilin_sword"))
    # 조합법
    R = os.path.join(D, "recipe")
    shaped = lambda name, pat, key, out, n=1, cat="misc": wjson(os.path.join(R, f"{name}.json"), {"type": "minecraft:crafting_shaped", "category": cat,
                                                                                               "pattern": pat, "key": key, "result": {"id": out, "count": n}})
    smith = lambda name, base, add, out, tmpl=None: wjson(os.path.join(R, f"{name}.json"), dict(
        {"type": "minecraft:smithing_transform"}, **({"template": tmpl} if tmpl else {}), base=base, addition=add, result={"id": out}))
    # 1) 하위 신수의 혼: 상급 엘리트 재료 8 + 다이아몬드 (예전 막이 방어구 모양 그대로, 가운데만 다이아몬드)
    lesser = {"fire": ("salamander_scale", "fire_rat_fur", "heatproof_scale"), "metal": ("iron_bristle", "jangsanbeom_fur", "bristle_fur"),
              "water": ("frozen_armor_shard", "soaked_sobok", "flowing_frost"), "wood": ("harpy_feather", "raiju_tail", "storm_feather")}
    for el, (a_, b_, st) in lesser.items():
        shaped(f"lesser_soul_{el}", ["SFS", "FDF", "SFS"], {"S": f"{NS}:{a_}", "F": f"{NS}:{b_}", "D": "minecraft:diamond"}, f"{NS}:lesser_soul_{el}")
        # 2) 네더라이트 방어구 + 하위 혼 → 하위 신수 방어구 (투구 현무·물, 갑옷 주작·불, 바지 청룡·나무, 신발 백호·쇠)
        pc = {"water": "helmet", "fire": "chestplate", "wood": "leggings", "metal": "boots"}[el]
        smith(f"{st}_{pc}", f"minecraft:netherite_{pc}", f"{NS}:lesser_soul_{el}", f"{NS}:{st}_{pc}")
    wjson(os.path.join(R, "lesser_four_soul.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
          "ingredients": ns("lesser_soul_fire", "lesser_soul_metal", "lesser_soul_water", "lesser_soul_wood"), "result": {"id": f"{NS}:lesser_four_soul", "count": 1}})
    smith("lesser_guardian_sword", "minecraft:netherite_sword", f"{NS}:lesser_four_soul", f"{NS}:lesser_guardian_sword")
    # 하위 검: 네더라이트 검 + 하위 혼, 견본 자리에 그 검의 재료
    for out, el, tmpl in (("flame_scale_sword", "fire", "salamander_scale"), ("iron_bristle_sword", "metal", "iron_bristle"),
                          ("frost_diamond_sword", "water", "frost_bone"), ("storm_wind_sword", "wood", "harpy_talon")):
        smith(out, "minecraft:netherite_sword", f"{NS}:lesser_soul_{el}", f"{NS}:{out}", f"{NS}:{tmpl}")
    # 3) 신수의 혼: 보스 재료 8 + 네더라이트 주괴
    # 사방신의 혼: 보스 재료 6 + 그 사방신의 중간보스 재료 2 + 네더라이트 주괴 (midboss_gen.py와 같게)
    for soul_, mat, core in (("vermilion_soul", "vermilion_plume", "bifang_flame_feather"), ("black_tortoise_soul", "black_tortoise_shell", "earth_turtle_carapace"),
                             ("white_tiger_soul", "white_tiger_claw", "luwu_tail_hair"), ("azure_dragon_soul", "azure_dragon_scale", "raiju_thunder_orb")):
        if soul_ == "azure_dragon_soul":   # 2026-12-17 사용자: 청룡의 비늘 · 청룡의 진기 · 청룡의 비늘
            shaped(soul_, ["MSM"], {"M": f"{NS}:{mat}", "S": f"{NS}:azure_dragon_spirit"}, f"{NS}:{soul_}")
            continue
        shaped(soul_, ["MMM", "CNC", "MMM"], {"M": f"{NS}:{mat}", "C": f"{NS}:{core}", "N": "minecraft:netherite_ingot"}, f"{NS}:{soul_}")
    wjson(os.path.join(R, "four_guardian_soul.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
          "ingredients": ns("vermilion_soul", "black_tortoise_soul", "white_tiger_soul", "azure_dragon_soul"), "result": {"id": f"{NS}:four_guardian_soul", "count": 1}})
    shaped("qilin_soul", [" M ", "MDM", " M "], {"M": f"{NS}:qilin_scale", "D": "minecraft:diamond_block"}, f"{NS}:qilin_soul")
    # 하위 방어구 + 신수의 혼 → 사방신 방어구
    for base, soul_, out in (("flowing_frost_helmet", "black_tortoise_soul", "black_tortoise_helmet"), ("heatproof_scale_chestplate", "vermilion_soul", "vermilion_chestplate"),
                             ("thunder_storm_feather_leggings", "azure_dragon_soul", "azure_dragon_leggings"), ("bristle_fur_boots", "white_tiger_soul", "white_tiger_boots")):
        smith(out, f"{NS}:{base}", f"{NS}:{soul_}", f"{NS}:{out}")
    # 하위 검 (사방검·속성 검 넷 어느 것이든) + 사방의 혼 → 사신검
    for sw in ("lesser_guardian_sword", "flame_scale_sword", "iron_bristle_sword", "frost_diamond_sword", "storm_wind_sword"):
        smith(f"four_guardian_sword_from_{sw}", f"{NS}:{sw}", f"{NS}:four_guardian_soul", f"{NS}:four_guardian_sword")
    # 4) 사방신 장비 + 기린의 혼 → 기린 장비, 사신검 + 기린의 혼 (견본 자리에 기린의 뿔) → 기린검
    for base, out in (("black_tortoise_helmet", "qilin_helmet"), ("vermilion_chestplate", "qilin_chestplate"), ("vermilion_winged_chestplate", "qilin_winged_chestplate"),
                      ("azure_dragon_leggings", "qilin_leggings"), ("white_tiger_boots", "qilin_boots")):
        smith(out, f"{NS}:{base}", f"{NS}:qilin_soul", f"{NS}:{out}")
    smith("qilin_sword", f"{NS}:four_guardian_sword", f"{NS}:qilin_soul", f"{NS}:qilin_sword", f"{NS}:qilin_horn")
    # 날개 달기: 견본 자리에 불사조 날개
    for base, out in (("vermilion_chestplate", "vermilion_winged_chestplate"), ("qilin_chestplate", "qilin_winged_chestplate")):
        smith(out + "_wings", f"{NS}:{base}", f"{NS}:phoenix_feather", f"{NS}:{out}", f"{NS}:phoenix_wings")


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
    }
    ko.update({
        "item.animalfolklore.lesser_soul_fire": "하위 신수의 혼 (불)", "item.animalfolklore.lesser_soul_metal": "하위 신수의 혼 (쇠)",
        "item.animalfolklore.lesser_soul_water": "하위 신수의 혼 (물)", "item.animalfolklore.lesser_soul_wood": "하위 신수의 혼 (나무)",
        "item.animalfolklore.vermilion_soul": "주작의 혼", "item.animalfolklore.black_tortoise_soul": "현무의 혼",
        "item.animalfolklore.white_tiger_soul": "백호의 혼", "item.animalfolklore.azure_dragon_soul": "청룡의 혼",
        "item.animalfolklore.four_guardian_soul": "사방의 혼", "item.animalfolklore.qilin_soul": "기린의 혼",
        "item.animalfolklore.lesser_four_soul": "하위 사방의 혼", "item.animalfolklore.lesser_guardian_sword": "사방검",
        "item.animalfolklore.flame_scale_sword": "화염 비늘 검", "item.animalfolklore.iron_bristle_sword": "쇠바늘 검",
        "item.animalfolklore.frost_diamond_sword": "냉기의 검", "item.animalfolklore.four_guardian_sword": "사신검", "item.animalfolklore.qilin_sword": "기린검",
    })
    tips.update({
        "lesser_four_soul": ["네더라이트 검 + 이 혼 → 사방검 (대장장이 작업대)", "하위 신수의 혼 넷을 합쳤다"],
        "lesser_guardian_sword": ["피해 10, 벨 때마다 15% 확률로 불·서리·마비·출혈 가운데 하나", "하위 신수 무기: 마법부여 최대 단계 +1"],
        "lesser_soul_fire": ["네더라이트 갑옷 + 이 혼 → 불타는 내열 비늘 갑옷 (대장장이 작업대)", "네더라이트 검 + 이 혼 (견본 자리 살라만더 비늘) → 화염 비늘 검"],
        "lesser_soul_metal": ["네더라이트 부츠 + 이 혼 → 쇠바늘 흰털 신발 (대장장이 작업대)", "네더라이트 검 + 이 혼 (견본 자리 불가사리 쇠바늘) → 쇠바늘 검"],
        "lesser_soul_water": ["네더라이트 투구 + 이 혼 → 흐르는 물의 냉기 투구 (대장장이 작업대)", "네더라이트 검 + 이 혼 (견본 자리 서리뼈) → 냉기의 검"],
        "lesser_soul_wood": ["네더라이트 레깅스 + 이 혼 → 번개를 두른 깃털 바지 (대장장이 작업대)", "네더라이트 검 + 이 혼 (견본 자리 하피의 발톱) → 번개를 두른 바람의 검"],
        "vermilion_soul": ["불타는 내열 비늘 갑옷 + 이 혼 → 주작의 갑옷 (대장장이 작업대)", "넷을 모으면 사방의 혼"],
        "black_tortoise_soul": ["흐르는 물의 냉기 투구 + 이 혼 → 현무의 투구 (대장장이 작업대)", "넷을 모으면 사방의 혼"],
        "white_tiger_soul": ["쇠바늘 흰털 신발 + 이 혼 → 백호의 신발 (대장장이 작업대)", "넷을 모으면 사방의 혼"],
        "azure_dragon_soul": ["번개를 두른 깃털 바지 + 이 혼 → 청룡의 각반 (대장장이 작업대)", "넷을 모으면 사방의 혼"],
        "four_guardian_soul": ["하위 검 (사방검·화염 비늘·쇠바늘·냉기·번개) + 이 혼 → 사신검", "주작·현무·백호·청룡의 혼을 합쳤다"],
        "qilin_soul": ["사방신 장비 + 이 혼 → 기린 장비 (대장장이 작업대)", "사신검 + 이 혼 (견본 자리 기린의 뿔) → 기린검"],
        "flame_scale_sword": ["피해 10, 벨 때마다 4초 불 · 오행: 불 (백호에게 1.5배)", "하위 신수 무기: 마법부여 최대 단계 +1"],
        "iron_bristle_sword": ["피해 10, 벨 때마다 3초 출혈 · 오행: 쇠 (청룡에게 1.5배)", "하위 신수 무기: 마법부여 최대 단계 +1"],
        "four_guardian_sword": ["피해 13, 벨 때마다 30% 확률로 불·서리·마비·출혈 가운데 하나", "사방신 무기: 마법부여 최대 단계 +2", "사방의 혼으로 하위 검을 진화시켰다"],
        "qilin_sword": ["피해 16, 벨 때마다 40% 확률로 두 가지 기운 · 오행: 흙 (현무에게 1.5배)", "기린 무기: 마법부여 최대 단계 +3", "기린의 혼과 뿔로 사신검을 진화시켰다"],
    })
    for k in ("black_tortoise_helmet", "vermilion_chestplate", "vermilion_winged_chestplate", "azure_dragon_leggings", "white_tiger_boots"):
        tips[k][2] = "사방신 장비: 마법부여 최대 단계 +2"
    for k in ("qilin_helmet", "qilin_chestplate", "qilin_winged_chestplate", "qilin_leggings", "qilin_boots"):
        tips[k][1] = "오행: 흙 (현무에게 1.5배) · 마법부여 최대 단계 +3"
    ko.update({
        "item.animalfolklore.frost_diamond_sword": "냉기의 검",
        "tooltip.animalfolklore.frost_diamond_sword.0": "피해 10, 벨 때마다 냉기 피해 4, 느려짐과 서리 · 오행: 물",
        "tooltip.animalfolklore.frost_diamond_sword.1": "하위 신수 무기: 마법부여 최대 단계 +1",
        "tooltip.animalfolklore.storm_wind_sword.0": "피해 10, 벨 때마다 번개 피해 4, 밀침, 25% 마비 · 오행: 나무",
        "tooltip.animalfolklore.storm_wind_sword.1": "하위 신수 무기: 마법부여 최대 단계 +1",
        "jei.animalfolklore.info.frost_diamond_sword.0": "대장장이 작업대: 서리뼈(견본) + 네더라이트 검 + 하위 신수의 혼 (물). 피해 10.",
        "jei.animalfolklore.info.frost_bone.0": "드라우그가 떨어뜨린다. 대장장이 작업대 견본 자리에 넣어 냉기의 검을 만든다.",
        "jei.animalfolklore.info.heatproof_scale_armor.0": "대장장이 작업대: 네더라이트 흉갑 + 하위 신수의 혼 (불: 살라만더 비늘 4 + 화서의 털가죽 4 + 다이아몬드).",
        "jei.animalfolklore.info.heatproof_scale_armor.2": "이 갑옷 하나로 주작 2단계의 열기를 완전히 막고, 불 피해 -50%. 주작의 혼으로 주작의 갑옷이 된다.",
        "tooltip.animalfolklore.heatproof_scale_armor.0": "주작의 열기 완전 차단, 불 피해 -50%",
        "tooltip.animalfolklore.heatproof_scale_armor.1": "주작 하위 갑옷 · 주작의 혼으로 진화 · 마법부여 최대 단계 +1",
        "tooltip.animalfolklore.bristle_fur_armor.0": "백호의 칼바람·출혈 피해 완전 차단",
        "tooltip.animalfolklore.bristle_fur_armor.1": "백호 하위 신발 · 백호의 혼으로 진화 · 마법부여 최대 단계 +1",
        "tooltip.animalfolklore.flowing_frost_helmet.0": "현무의 혹한·냉기 피해 완전 차단, 물속 호흡",
        "tooltip.animalfolklore.flowing_frost_helmet.1": "현무 하위 투구 · 현무의 혼으로 진화 · 마법부여 최대 단계 +1",
        "tooltip.animalfolklore.storm_feather_leggings.0": "청룡의 번개 두르기·번개 피해 완전 차단, 마비 확률 절반",
        "tooltip.animalfolklore.storm_feather_leggings.1": "청룡 하위 바지 · 청룡의 혼으로 진화 · 마법부여 최대 단계 +1",
        "jei.animalfolklore.info.flowing_frost_armor.0": "대장장이 작업대: 네더라이트 투구 + 하위 신수의 혼 (물: 얼어붙은 갑주 조각 4 + 물에 젖은 소복 4 + 다이아몬드).",
        "jei.animalfolklore.info.flowing_frost_armor.1": "현무의 혹한과 냉기 피해를 완전히 막고 물속에서 숨 쉰다. 현무의 혼으로 현무의 투구가 된다.",
        "jei.animalfolklore.info.storm_feather_armor.0": "대장장이 작업대: 네더라이트 레깅스 + 하위 신수의 혼 (나무: 하피의 깃털 4 + 라이주의 꼬리 4 + 다이아몬드).",
        "jei.animalfolklore.info.storm_feather_armor.1": "청룡의 번개 두르기와 번개 피해를 완전히 막고 마비 확률 절반. 청룡의 혼으로 청룡의 각반이 된다.",
        "jei.animalfolklore.info.heatproof_scale_armor.1": "네더라이트보다 조금 단단함 (강도 3.5), 불에 타지 않음. 살라만더 비늘로 고친다. 마법부여 최대 단계 +1.",
        "jei.animalfolklore.info.bristle_fur_armor.2": "이 신발 하나로 백호 2단계의 칼바람과 출혈 피해를 완전히 막는다. 백호의 혼으로 백호의 신발이 된다.",
        "jei.animalfolklore.info.bristle_fur_armor.0": "대장장이 작업대: 네더라이트 부츠 + 하위 신수의 혼 (쇠: 불가사리 쇠바늘 4 + 장산범의 흰 털 4 + 다이아몬드).",
        "jei.animalfolklore.info.bristle_fur_armor.1": "네더라이트보다 조금 단단함 (강도 3.5), 불에 타지 않음. 불가사리 쇠바늘로 고친다. 마법부여 최대 단계 +1.",
    })
    for k, lines in tips.items():
        for i, t in enumerate(lines):
            ko[f"tooltip.animalfolklore.{k}.{i}"] = t
    en = {
        "item.animalfolklore.black_tortoise_helmet": "Black Tortoise Helm", "item.animalfolklore.vermilion_chestplate": "Vermilion Cuirass",
        "item.animalfolklore.vermilion_winged_chestplate": "Winged Vermilion Cuirass", "item.animalfolklore.azure_dragon_leggings": "Azure Dragon Greaves",
        "item.animalfolklore.white_tiger_boots": "White Tiger Boots", "item.animalfolklore.qilin_helmet": "Qilin Helm",
        "item.animalfolklore.qilin_chestplate": "Qilin Cuirass", "item.animalfolklore.qilin_winged_chestplate": "Winged Qilin Cuirass",
        "item.animalfolklore.qilin_leggings": "Qilin Greaves", "item.animalfolklore.qilin_boots": "Qilin Boots", "item.animalfolklore.limit_break_stone": "Limit Break Stone",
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
    }
    en.update({
        "item.animalfolklore.lesser_soul_fire": "Lesser Spirit Soul (Fire)", "item.animalfolklore.lesser_soul_metal": "Lesser Spirit Soul (Metal)",
        "item.animalfolklore.lesser_soul_water": "Lesser Spirit Soul (Water)", "item.animalfolklore.lesser_soul_wood": "Lesser Spirit Soul (Wood)",
        "item.animalfolklore.vermilion_soul": "Vermilion Soul", "item.animalfolklore.black_tortoise_soul": "Black Tortoise Soul",
        "item.animalfolklore.white_tiger_soul": "White Tiger Soul", "item.animalfolklore.azure_dragon_soul": "Azure Dragon Soul",
        "item.animalfolklore.four_guardian_soul": "Soul of the Four Quarters", "item.animalfolklore.qilin_soul": "Qilin Soul",
        "item.animalfolklore.lesser_four_soul": "Lesser Soul of the Four Quarters", "item.animalfolklore.lesser_guardian_sword": "Four Quarters Sword",
        "item.animalfolklore.flame_scale_sword": "Flame Scale Sword", "item.animalfolklore.iron_bristle_sword": "Iron Bristle Sword",
        "item.animalfolklore.frost_diamond_sword": "Frost Sword", "item.animalfolklore.four_guardian_sword": "Sword of the Four Guardians", "item.animalfolklore.qilin_sword": "Qilin Sword",
    })
    for k in ("lesser_soul_fire", "lesser_soul_metal", "lesser_soul_water", "lesser_soul_wood", "vermilion_soul", "black_tortoise_soul",
              "white_tiger_soul", "azure_dragon_soul", "four_guardian_soul", "qilin_soul", "lesser_four_soul"):
        en_tips[k] = ["Smithing upgrade material (see JEI)", ""]
    en_tips["lesser_guardian_sword"] = ["10 damage, 15% fire/frost/paralysis/bleed", "Lesser gear: enchantment caps +1"]
    en_tips["flame_scale_sword"] = ["10 damage, sets targets on fire · Element: Fire", "Lesser gear: enchantment caps +1"]
    en_tips["iron_bristle_sword"] = ["10 damage, 3s bleeding · Element: Metal", "Lesser gear: enchantment caps +1"]
    en_tips["four_guardian_sword"] = ["13 damage, 30% fire/frost/paralysis/bleed", "Guardian gear: enchantment caps +2", ""]
    en_tips["qilin_sword"] = ["16 damage, 40% two effects · Element: Earth", "Qilin gear: enchantment caps +3", ""]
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
