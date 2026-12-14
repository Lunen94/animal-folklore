# 일반급 재료 방어구: 누리카베 투구 · 인어의 비늘 바지 — 착용 텍스처 + 아이템 + 조합법 + 태그 + 번역
# 실행: python3 tools/folkgear_gen.py  (저장소 루트에서). 무늬 없이 덩어리마다 한 색 + 음영만.
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, wjson, save_item, outline
from sea_mobs_gen import paint

ROOT_DATA = os.path.join(D, "..")


def tone(c, d):
    return tuple(max(0, min(255, v + d)) for v in c[:3])


def shade(base, k, y, h):
    if k == "top": return tone(base, 14)
    if k == "bottom": return tone(base, -24)
    return tone(base, int(8 - 18 * (y / max(1, h - 1))))


PLASTER, MOSS = (214, 208, 192), (120, 132, 92)
SCALE, SCALE_D, BELT = (90, 170, 168), (60, 128, 132), (236, 200, 120)


def armor_textures():
    # 누리카베 투구: 회벽 덩어리 (아래 테두리에만 이끼 낀 한 줄)
    T = Tex(64, 32, 9801)
    def helm(k, x, y, w, h):
        if k in ("north", "south", "west", "east") and y == h - 1: return MOSS
        return shade(PLASTER, k, y, h)
    paint(T, 0, 0, 8, 8, 8, helm)
    p = os.path.join(A, "textures", "entity", "equipment", "humanoid", "nurikabe.png")
    T.img.save(p)
    wjson(os.path.join(A, "equipment", "nurikabe.json"), {"layers": {"humanoid": [{"texture": f"{NS}:nurikabe"}]}})
    # 인어의 비늘 바지: 청록 비늘빛 다리 + 금빛 허리띠
    T = Tex(64, 32, 9802)
    def legs(k, x, y, w, h):
        return shade(SCALE if y < h - 2 else SCALE_D, k, y, h)
    paint(T, 0, 16, 4, 12, 4, legs)
    def waist(k, x, y, w, h):
        if y <= 1: return BELT
        return shade(SCALE, k, y, h)
    paint(T, 16, 16, 8, 12, 4, waist)
    p = os.path.join(A, "textures", "entity", "equipment", "humanoid_leggings", "mermaid_scale.png")
    T.img.save(p)
    wjson(os.path.join(A, "equipment", "mermaid_scale.json"), {"layers": {"humanoid_leggings": [{"texture": f"{NS}:mermaid_scale"}]}})


def wing_point(r, y):
    """날개 한 장 (뿌리 r=0 → 끝 r=19, 위 y=0 → 아래 y=17): 'bone' | 'skin' | None(투명)."""
    import math
    pts = [(0, 17), (3, 16), (9, 15), (15, 10), (19, 3)]                   # 막 아래 가장자리 (손가락 끝)
    top = 2 - r * 0.08
    edge = None
    for (r0, y0), (r1, y1) in zip(pts, pts[1:]):
        if r0 <= r <= r1:
            t = (r - r0) / max(1, r1 - r0)
            edge = y0 + (y1 - y0) * t - 2.6 * math.sin(math.pi * t)            # 손가락 사이가 위로 파인 물결
    if edge is None or y < top - 1 or y > edge: return None
    if y <= top + 0.6: return "bone"                                           # 위쪽 팔뼈
    wx, wy = 8.0, 2.0                                                          # 손목에서 손가락 뼈가 퍼진다
    for fx, fy in ((3, 16), (9, 15), (15, 10), (19, 3)):
        dx, dy = fx - wx, fy - wy
        L = math.hypot(dx, dy)
        tt = ((r - wx) * dx + (y - wy) * dy) / (L * L)
        if 0 <= tt <= 1 and abs((r - wx) * dy - (y - wy) * dx) / L < 0.6: return "bone"
    return "skin"


def wings_texture():
    T = Tex(64, 32, 9803)
    BONE, SKIN = (58, 18, 16), (132, 36, 28)
    def face(k, x, y, w, h):
        if k not in ("north", "south"): return None
        r = w - 1 - x if k == "north" else x      # 바닐라 UV: north 는 u 가 +x 방향, south 는 반대 → 날개 뿌리(x=0)가 몸 쪽
        p = wing_point(r, y)
        if p is None: return None
        return BONE if p == "bone" else tone(SKIN, int(10 - y * 1.2))
    paint(T, 0, 0, 20, 18, 0, face)
    paint(T, 0, 20, 20, 1, 1, lambda k, x, y, w, h: BONE)
    T.img.save(os.path.join(A, "textures", "entity", "popobawa_wings.png"))


def items():
    def blob(seed, fn, oc=(40, 40, 46)):
        T = Tex(16, 16, seed)
        for x in range(16):
            for y in range(16):
                c = fn(x, y)
                if c: T.px(x, y, c, 4)
        outline(T, oc)
        return T.img
    def helm(x, y):
        if 3 <= y <= 9 and 2 <= x <= 13: return MOSS if y == 9 else tone(PLASTER, -int(y * 2))
        if 10 <= y <= 12 and (2 <= x <= 4 or 11 <= x <= 13): return tone(PLASTER, -26)
        return None
    save_item("nurikabe_helmet", blob(9811, helm))
    def legs(x, y):
        if 2 <= y <= 3 and 3 <= x <= 12: return BELT
        if 4 <= y <= 14 and (3 <= x <= 6 or 9 <= x <= 12): return SCALE if y < 13 else SCALE_D
        if 4 <= y <= 6 and 7 <= x <= 8: return SCALE
        return None
    save_item("mermaid_scale_leggings", blob(9812, legs))
    # 인어의 눈물 팔찌: 진주알이 둥글게 꿰인 고리 (위쪽 가운데에 큰 눈물 한 알)
    import math
    def bracelet(x, y):
        r = math.hypot(x - 7.5, y - 8.5)
        if math.hypot(x - 7.5, y - 3.0) < 1.9: return (236, 240, 250)
        if 4.2 < r < 6.0:
            return (226, 232, 244) if y < 10 else (196, 214, 226)
        return None
    save_item("mermaid_tear_bracelet", blob(9813, bracelet, (70, 90, 110)))
    def orn(x, y):
        for side in (-1, 1):
            xx = int(round((x - 7.5) * side - 0.5))
            if 0 <= xx <= 7:
                p = wing_point(xx * 19 / 7.0, (y - 2) * 17 / 11.0)
                if p: return (58, 18, 16) if p == "bone" else (132, 36, 28)
        return None
    save_item("popobawa_wing_ornament", blob(9814, orn, (30, 10, 10)))


def data():
    def shaped(name, pattern, key, result):
        wjson(os.path.join(D, "recipe", f"{name}.json"), {"type": "minecraft:crafting_shaped", "category": "equipment", "pattern": pattern, "key": key,
                                                          "result": {"id": result, "count": 1}})
    shaped("nurikabe_helmet", ["PPP", "C C"], {"P": f"{NS}:nurikabe_plaster", "C": "minecraft:clay_ball"}, f"{NS}:nurikabe_helmet")
    shaped("popobawa_wing_ornament", ["W W", "BSB"], {"W": f"{NS}:popobawa_wing", "B": "minecraft:bamboo", "S": f"{NS}:siren_scale"}, f"{NS}:popobawa_wing_ornament")
    shaped("mermaid_tear_bracelet", ["TPT", "P P", "TST"], {"T": f"{NS}:mermaid_tear", "P": "minecraft:prismarine_shard", "S": f"{NS}:mermaid_scale"}, f"{NS}:mermaid_tear_bracelet")
    shaped("mermaid_scale_leggings", ["ISI", "S S", "S S"], {"I": "minecraft:iron_ingot", "S": f"{NS}:mermaid_scale"}, f"{NS}:mermaid_scale_leggings")

    def add_tag(path, *ids):
        p = os.path.join(ROOT_DATA, *path)
        t = json.load(open(p, encoding="utf-8")) if os.path.exists(p) else {"replace": False, "values": []}
        for i in ids:
            if i not in t["values"]: t["values"].append(i)
        wjson(p, t)
    add_tag(("minecraft", "tags", "item", "head_armor.json"), f"{NS}:nurikabe_helmet")
    add_tag(("minecraft", "tags", "item", "leg_armor.json"), f"{NS}:mermaid_scale_leggings")
    add_tag(("curios", "tags", "item", "bracelet.json"), f"{NS}:mermaid_tear_bracelet")
    add_tag(("curios", "tags", "item", "curio.json"), f"{NS}:popobawa_wing_ornament")


LANG = {
    "item.animalfolklore.nurikabe_helmet": ("누리카베 투구", "Nurikabe Helmet"),
    "tooltip.animalfolklore.nurikabe_helmet.0": ("밤길을 막던 회벽으로 빚은 투구 (철 방어구급)", "A helmet shaped from the plaster of a road-blocking wall (iron tier)"),
    "tooltip.animalfolklore.nurikabe_helmet.1": ("벽처럼 무거워 이동 속도 -5%", "Heavy as a wall: movement speed -5%"),
    "tooltip.animalfolklore.nurikabe_helmet.2": ("가만히 서 있으면 방어 +1, 방어 강도 +1, 밀치기 저항 +5%", "While standing still: armor +1, toughness +1, knockback resistance +5%"),
    "item.animalfolklore.popobawa_wing_ornament": ("포포바와 날개 장식", "Popobawa Wing Ornament"),
    "tooltip.animalfolklore.popobawa_wing_ornament.0": ("포포바와의 날개막을 대나무 살에 펴 붙인 악마 날개", "Popobawa wing membranes stretched on bamboo ribs into demon wings"),
    "tooltip.animalfolklore.popobawa_wing_ornament.1": ("장신구 기타 칸: 등에 날개가 돋아 보인다 (성능 없음, 날 수 없음)", "Curio slot: wings appear on your back (cosmetic only, can't fly)"),
    "tooltip.animalfolklore.popobawa_wing_ornament.2": ("Curios가 없으면 보이지 않는다", "Needs Curios to show"),
    "item.animalfolklore.mermaid_tear_bracelet": ("인어의 눈물 팔찌", "Mermaid's Tear Bracelet"),
    "tooltip.animalfolklore.mermaid_tear_bracelet.0": ("인어의 눈물을 프리즈머린과 함께 꿴 팔찌", "Mermaid's tears strung with prismarine"),
    "tooltip.animalfolklore.mermaid_tear_bracelet.1": ("장신구 팔찌 칸: 물속에서 야간 투시 + 수중 호흡", "Bracelet slot: night vision and water breathing underwater"),
    "tooltip.animalfolklore.mermaid_tear_bracelet.2": ("Curios가 없으면 왼손에 들고 있을 때 효과", "Without Curios, works while held in the off hand"),
    "item.animalfolklore.mermaid_scale_leggings": ("인어의 비늘 바지", "Mermaid Scale Leggings"),
    "tooltip.animalfolklore.mermaid_scale_leggings.0": ("인어의 비늘을 엮은 바지 (철 방어구보다 방어 +1)", "Leggings woven with mermaid scales (armor +1 over iron)"),
    "tooltip.animalfolklore.mermaid_scale_leggings.1": ("물속에서 헤엄 속도 증가, 방어 +2", "In water: faster swimming, armor +2"),
}


def lang():
    for code, i in (("ko_kr", 0), ("en_us", 1)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update({k: v[i] for k, v in LANG.items()})
        wjson(p, cur)


if __name__ == "__main__":
    armor_textures(); wings_texture(); items(); data(); lang()
