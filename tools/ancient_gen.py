# 멸종·설화 동물 (백록·불개·글립토돈·스텔러바다소 …): 모델 상자 표(AncientShapes.java) + 몸 텍스처 + 아이템 + 루트 + 출현 + 조리법 + 번역
# 실행: python3 tools/ancient_gen.py  (저장소 루트에서)
# 모델 상자의 크기·위치와 텍스처 UV를 이 파일 한 곳에서 정해, 자바 모델(AncientModel)과 텍스처가 늘 맞게 한다.
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, faces, mix, wjson, save_item, outline, egg, icon

JAVA = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "java", "com", "example", "animalfolklore", "ancient", "client", "AncientShapes.java")


# ------------------------------------------------------------------ 모델 상자
def P(name, parent, pivot, origin, size, rot=(0, 0, 0), mirror=False):
    return dict(name=name, parent=parent, pivot=pivot, origin=origin, size=size, rot=rot, mirror=mirror)


def legs4(lw, lh, x, zf, zb, top):
    out = []
    for i, (sx, sz) in enumerate(((-x, zf), (x, zf), (-x, zb), (x, zb))):
        out.append(P(f"leg{i}", "", (sx, top, sz), (-lw / 2, 0, -lw / 2), (lw, lh, lw), mirror=sx > 0))
    return out


def baekrok():
    p = [P("body", "", (0, 9, 0), (-4, -4, -8), (8, 8, 16)),
         P("neck", "body", (0, -2, -7), (-2, -9, -2), (4, 10, 4), (0.35, 0, 0)),
         P("tail", "body", (0, -3, 8), (-1, 0, 0), (2, 3, 2), (0.3, 0, 0)),
         P("head", "", (0, -1, -10), (-2.5, -3, -4), (5, 5, 5)),
         P("snout", "head", (0, 0, -4), (-1.5, -1, -3), (3, 3, 3)),
         P("ear_r", "head", (-2.5, -2.5, 0), (-2, -0.5, -1), (2, 1, 2), (0, 0, 0.4)),
         P("ear_l", "head", (2.5, -2.5, 0), (0, -0.5, -1), (2, 1, 2), (0, 0, -0.4), True)]
    for side, sx, rz in (("r", -1.5, -0.35), ("l", 1.5, 0.35)):
        p += [P(f"antler_{side}", "head", (sx, -3, -0.5), (-0.5, -6, -0.5), (1, 6, 1), (-0.3, 0, rz)),
              P(f"tine_{side}1", f"antler_{side}", (0, -3, 0), (-0.5, -3, -0.5), (1, 3, 1), (0.8, 0, 0)),
              P(f"tine_{side}2", f"antler_{side}", (0, -6, 0), (-0.5, -2, -0.5), (1, 2, 1), (0, 0, rz * 1.5))]
    return p + legs4(3, 11, 2.5, -6, 6, 13), 11


def bulgae():
    p = [P("body", "", (0, 12, 0), (-3, -3, -7), (6, 7, 14)),
         P("mane", "body", (0, 0, 0), (-4, -4.5, -8), (8, 8, 6)),
         P("tail", "body", (0, -2, 7), (-1.5, -1.5, 0), (3, 3, 9), (0.5, 0, 0)),
         P("head", "", (0, 10, -7), (-3, -3, -4), (6, 6, 5)),
         P("snout", "head", (0, 1, -4), (-1.5, -1, -3), (3, 3, 3)),
         P("ear_r", "head", (-2, -3, -1), (-1, -3, 0), (2, 3, 1)),
         P("ear_l", "head", (2, -3, -1), (-1, -3, 0), (2, 3, 1), mirror=True)]
    return p + legs4(3, 8, 2, -5, 5, 16), 8


def glyptodon():
    p = [P("body", "", (0, 15, 0), (-6, -5, -9), (12, 9, 18)),
         P("shell", "body", (0, 0, 0), (-7, -7, -10), (14, 8, 20)),
         P("shell_top", "body", (0, 0, 0), (-5, -9, -8), (10, 2, 16)),
         P("tail", "body", (0, 0, 9), (-2, -2, 0), (4, 4, 9), (-0.25, 0, 0)),
         P("head", "", (0, 16, -9), (-2.5, -2, -4), (5, 4, 4)),
         P("helm", "head", (0, 0, 0), (-3, -3, -3.5), (6, 2, 4)),
         P("snout", "head", (0, 0, -4), (-1.5, -0.5, -2), (3, 3, 2))]
    return p + legs4(4, 5, 4, -6, 6, 19), 5


def steller():
    p = [P("body", "", (0, 18, 0), (-6, -5, -10), (12, 10, 20)),
         P("rear", "body", (0, 0, 10), (-5, -4, 0), (10, 8, 10)),
         P("fluke", "rear", (0, 0, 10), (-8, -1, 0), (16, 2, 5)),
         P("flipper_r", "body", (-6, 3, -6), (-5, 0, -1.5), (5, 1, 3), (0, 0, -0.5)),
         P("flipper_l", "body", (6, 3, -6), (0, 0, -1.5), (5, 1, 3), (0, 0, 0.5), True),
         P("head", "", (0, 18, -10), (-3.5, -3, -6), (7, 6, 6)),
         P("snout", "head", (0, 0.5, -6), (-3, -1.5, -3), (6, 5, 3))]
    return p, 0


SHAPES = {"baekrok": baekrok, "bulgae": bulgae, "glyptodon": glyptodon, "steller_sea_cow": steller}


def allocate(parts, tw=128):
    """선반 채우기: 상자마다 UV 자리 (폭 2(w+d), 높이 h+d)."""
    order = sorted(range(len(parts)), key=lambda i: -(parts[i]["size"][1] + parts[i]["size"][2]))
    x = y = shelf = 0
    for i in order:
        w, h, d = parts[i]["size"]
        fw, fh = 2 * (w + d), h + d
        if x + fw > tw:
            x, y, shelf = 0, y + shelf, 0
        parts[i]["uv"] = (x, y)
        x += fw
        shelf = max(shelf, fh)
    th = y + shelf
    return tw, (64 if th <= 64 else 128 if th <= 128 else 256)


def f(v):
    return f"{float(v)}f"


def write_java(shapes):
    out = ["package com.example.animalfolklore.ancient.client;", "",
           "/** 자동 생성: tools/ancient_gen.py (손으로 고치지 말 것). 상자: 이름, 부모, 회전축, 상자 시작점, 크기, UV, 회전, 좌우 뒤집기. */",
           "final class AncientShapes {", "    private AncientShapes() {}", "",
           "    record P(String name, String parent, float px, float py, float pz, float x, float y, float z, int w, int h, int d, int u, int v, float rx, float ry, float rz, boolean mirror) {}",
           "", "    record Shape(int texW, int texH, float legLen, P[] parts) {}", ""]
    for kind, (parts, tw, th, leg) in shapes.items():
        out.append(f"    static final Shape {kind.upper()} = new Shape({tw}, {th}, {f(leg)}, new P[]{{")
        for q in parts:
            (px, py, pz), (x, y, z), (w, h, d), (rx, ry, rz), (u, v) = q["pivot"], q["origin"], q["size"], q["rot"], q["uv"]
            out.append(f'            new P("{q["name"]}", "{q["parent"]}", {f(px)}, {f(py)}, {f(pz)}, {f(x)}, {f(y)}, {f(z)}, {w}, {h}, {d}, {u}, {v}, {f(rx)}, {f(ry)}, {f(rz)}, {str(q["mirror"]).lower()}),')
        out.append("    });")
    out += ["", "    static Shape get(String kind) {", "        return switch (kind) {"]
    for kind in shapes:
        out.append(f'            case "{kind}" -> {kind.upper()};')
    out += ['            default -> throw new IllegalArgumentException(kind);', "        };", "    }", "}", ""]
    os.makedirs(os.path.dirname(JAVA), exist_ok=True)
    open(JAVA, "w", encoding="utf-8").write("\n".join(out))


# ------------------------------------------------------------------ 몸 텍스처
PAL = {
    "baekrok": dict(base=(236, 238, 242), dark=(196, 204, 216), belly=(250, 250, 252), eye=(30, 30, 40), nose=(190, 150, 160),
                    hoof=(120, 116, 112), horn=(232, 214, 176), horn_d=(196, 170, 120), inner=(236, 190, 196)),
    "bulgae": dict(base=(70, 22, 18), dark=(36, 10, 10), belly=(110, 40, 24), eye=(255, 236, 90), nose=(20, 8, 8),
                   hoof=(30, 10, 10), flame=(255, 120, 30), flame_l=(255, 214, 80), inner=(200, 70, 30)),
    "glyptodon": dict(base=(120, 98, 76), dark=(78, 60, 46), belly=(150, 128, 104), eye=(20, 16, 14), nose=(60, 44, 36),
                      hoof=(66, 56, 48), shell=(108, 78, 52), shell_d=(70, 48, 30), shell_l=(156, 120, 80)),
    "steller_sea_cow": dict(base=(92, 86, 82), dark=(60, 56, 54), belly=(132, 124, 116), eye=(16, 16, 16), nose=(150, 140, 126),
                            hoof=(70, 66, 62)),
}


def role(name):
    for r in ("antler", "tine", "horn", "tusk", "shell_top", "shell", "snout", "head", "helm", "ear", "neck", "mane", "tail", "leg", "fluke", "flipper", "rear", "body"):
        if name.startswith(r):
            return r
    return "body"


def eye_at(k, x, y, w, h):
    """머리 옆면(west/east)의 앞쪽 위에 눈 한 칸."""
    ey = max(1, h // 3)
    if k == "west" and x == w - 2 and y == ey: return True
    if k == "east" and x == 1 and y == ey: return True
    return False


def paint_kind(kind, parts, tw, th):
    T = Tex(tw, th, sum(map(ord, kind)))
    c = PAL[kind]
    for q in parts:
        u, v = q["uv"]
        w, h, d = q["size"]
        r = role(q["name"])
        for k, (x0, y0, fw, fh) in faces(u, v, w, h, d).items():
            for x in range(fw):
                for y in range(fh):
                    col = pixel(kind, c, r, k, x, y, fw, fh, T)
                    if col is not None:
                        T.px(x0 + x, y0 + y, col)
    T.img.save(os.path.join(A, "textures", "entity", f"{kind}.png"))


def pixel(kind, c, r, k, x, y, w, h, T):
    rnd = T.rnd.random()
    base, dark, belly = c["base"], c["dark"], c["belly"]
    fur = base if rnd > 0.15 else dark
    if r in ("antler", "tine", "horn", "tusk"):
        return c.get("horn", base) if (x + y) % 3 else c.get("horn_d", dark)
    if kind == "bulgae":
        if r in ("mane", "tail"):
            # 불꽃: 위·끝으로 갈수록 밝게, 불티 얼룩
            t = (1 - y / max(1, h - 1)) if k not in ("top", "bottom") else (0.8 if k == "top" else 0.2)
            if r == "tail" and k in ("top", "bottom"): t = y / max(1, h - 1)
            col = mix(c["flame"], c["flame_l"], t)
            return mix(col, c["inner"], 0.4) if rnd < 0.2 else col
        if r == "head" and eye_at(k, x, y, w, h): return c["eye"]
        if r == "snout" and k == "north" and y <= 1: return c["nose"]
        if r == "ear" and k == "north": return c["inner"]
        if r == "leg" and y >= h - 2: return c["hoof"]
        if rnd < 0.06: return c["flame"]                      # 털 사이 불씨
        return belly if k == "bottom" else fur
    if kind == "glyptodon":
        if r in ("shell", "shell_top", "helm") or (r == "tail" and k != "bottom"):
            if r == "tail":
                return c["shell_d"] if y % 3 == 0 and k in ("west", "east", "south", "north") or (k == "top" and y % 3 == 0) else c["shell"]
            # 거북 등딱지처럼 작은 육각 판(로제트)
            cx, cy = (x % 4), (y % 4) + (2 if (x // 4) % 2 else 0)
            cy %= 4
            edge = cx == 0 or cy == 0
            if k == "bottom": return c["shell_d"]
            return c["shell_d"] if edge else (c["shell_l"] if cx == 2 and cy == 2 else c["shell"])
        if r == "head" and eye_at(k, x, y, w, h): return c["eye"]
        if r == "snout" and k == "north": return c["nose"]
        if r == "leg":
            return c["hoof"] if y >= h - 1 else (dark if (x + y) % 2 else base)
        return belly if k == "bottom" else fur
    if kind == "steller_sea_cow":
        if r in ("fluke", "flipper"): return dark if rnd > 0.2 else base
        if r == "head" and eye_at(k, x, y, w, h): return c["eye"]
        if r == "snout":
            if k == "north" and rnd < 0.25: return (200, 196, 186)       # 입가의 뻣뻣한 털
            return c["nose"]
        # 나무껍질 같은 거친 가죽: 가로 주름
        if k == "bottom": return belly
        if y % 4 == 0 and rnd < 0.7: return dark
        return mix(base, belly, 0.5) if (k in ("west", "east") and y > h * 0.7) else fur
    if kind == "baekrok":
        if r == "head" and eye_at(k, x, y, w, h): return c["eye"]
        if r == "snout" and k == "north" and y <= 1: return c["nose"]
        if r == "ear" and k == "north": return c["inner"]
        if r == "leg" and y >= h - 1: return c["hoof"]
        if r == "tail" and k == "south": return belly
        if rnd < 0.08: return dark
        return belly if k == "bottom" else base
    return fur


# ------------------------------------------------------------------ 아이템 그림
def meat_icon(raw, fat, cooked, seed):
    T = Tex(16, 16, seed)
    meat = raw if not cooked else mix(raw, (110, 70, 40), 0.65)
    fa = fat if not cooked else mix(fat, (190, 150, 100), 0.6)
    for x in range(16):
        for y in range(16):
            dx, dy = (x - 7.5) / 6.5, (y - 8.5) / 4.8
            if dx * dx + dy * dy <= 1 and not (x > 11 and y < 6):
                col = fa if abs(((x - 7.5) - (y - 8.5) * 1.6) % 4.5) < 0.9 else meat
                if cooked and (x - y) % 5 == 0: col = mix(col, (70, 40, 20), 0.5)
                T.px(x, y, col, 5)
    outline(T)
    return T.img


def scute_icon():
    T = icon()
    for x in range(16):
        for y in range(16):
            # 육각 판
            ax, ay = abs(x - 7.5), abs(y - 7.5)
            if ax <= 6.5 and ay <= 5.5 and ax + ay * 0.6 <= 7.5:
                edge = ax > 5.4 or ay > 4.6 or ax + ay * 0.6 > 6.6
                col = (70, 48, 30) if edge else ((156, 120, 80) if (x + y) % 5 == 0 else (110, 80, 52))
                T.px(x, y, col, 6)
    outline(T, (40, 28, 18))
    return T.img


def blubber_icon():
    T = icon()
    for x in range(16):
        for y in range(16):
            if 3 <= x <= 12 and 4 <= y <= 12 and not (x + y < 9) and not (x - y > 6):
                col = (240, 224, 168) if y > 5 else (200, 180, 130)
                if (x * 3 + y) % 7 == 0: col = (252, 240, 200)
                T.px(x, y, col, 5)
    outline(T, (120, 100, 60))
    return T.img


def velvet_icon():
    T = icon()
    pts = set()
    def line(x0, y0, x1, y1, r):
        n = int(max(abs(x1 - x0), abs(y1 - y0)) * 2) + 1
        for i in range(n + 1):
            t = i / n
            cx, cy = x0 + (x1 - x0) * t, y0 + (y1 - y0) * t
            for x in range(16):
                for y in range(16):
                    if (x - cx) ** 2 + (y - cy) ** 2 <= r * r: pts.add((x, y))
    line(4, 14, 9, 5, 1.6); line(7, 9, 12, 7, 1.1); line(9, 5, 12, 2, 1.0); line(9, 5, 7, 2, 0.9)
    for (x, y) in pts:
        T.px(x, y, (150, 96, 70) if (x + y) % 3 else (196, 140, 110), 6)
    for x, y in ((4, 14), (3, 14), (4, 13)):
        T.px(x, y, (230, 200, 190), 4)     # 잘린 단면
    outline(T, (70, 40, 30))
    return T.img


ITEMS = {  # id: (그림, 종류)
    "glyptodon_meat": lambda: meat_icon((176, 72, 70), (236, 200, 190), False, 11),
    "cooked_glyptodon_meat": lambda: meat_icon((176, 72, 70), (236, 200, 190), True, 12),
    "steller_meat": lambda: meat_icon((150, 40, 50), (244, 226, 196), False, 13),
    "cooked_steller_meat": lambda: meat_icon((150, 40, 50), (244, 226, 196), True, 14),
    "glyptodon_scute": scute_icon,
    "steller_blubber": blubber_icon,
    "baekrok_velvet": velvet_icon,
}
EGGS = {"baekrok": ((236, 238, 242), (190, 196, 206), (232, 214, 176)), "bulgae": ((70, 22, 18), (36, 10, 10), (255, 140, 40)),
        "glyptodon": ((108, 78, 52), (70, 48, 30), (156, 120, 80)), "steller_sea_cow": ((92, 86, 82), (60, 56, 54), (150, 140, 126))}
COOK = [("glyptodon_meat", "cooked_glyptodon_meat"), ("steller_meat", "cooked_steller_meat")]


def items():
    for k, fn in ITEMS.items():
        save_item(k, fn())
    for k, (a, b, s) in EGGS.items():
        save_item(f"{k}_spawn_egg", egg(k, a, b, s))


# ------------------------------------------------------------------ 데이터
def burn():
    return {"function": "minecraft:furnace_smelt", "conditions": [
        {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"flags": {"is_on_fire": True}}}]}


def pool(item, lo, hi, looting=True, smelt=False):
    fns = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]
    if smelt: fns.append(burn())
    if looting: fns.append({"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": 0, "max": 1}})
    return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": fns}]}


LOOT = {
    "baekrok": [],
    "bulgae": [],
    "glyptodon": [pool(f"{NS}:glyptodon_meat", 1, 3, smelt=True), pool(f"{NS}:glyptodon_scute", 1, 2)],
    "steller_sea_cow": [pool(f"{NS}:steller_meat", 3, 6, smelt=True), pool(f"{NS}:steller_blubber", 1, 3), pool("minecraft:leather", 1, 3)],
}
SPAWNS = {  # id: (바이옴, 무게, 최소, 최대)
    "baekrok": (["meadow", "cherry_grove"], 2, 1, 1),
    "bulgae": (["crimson_forest", "nether_wastes"], 2, 1, 2),
    "glyptodon": (["savanna", "savanna_plateau", "wooded_badlands"], 5, 1, 3),
    "steller_sea_cow": (["cold_ocean", "deep_cold_ocean", "frozen_ocean", "deep_frozen_ocean"], 3, 1, 3),
}


def data():
    for k, pools in LOOT.items():
        wjson(os.path.join(D, "loot_table", "entities", f"{k}.json"), {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{k}"})
    for k, (biomes, w, lo, hi) in SPAWNS.items():
        wjson(os.path.join(D, "neoforge", "biome_modifier", f"add_{k}_spawns.json"), {
            "type": "neoforge:add_spawns", "biomes": [f"minecraft:{b}" for b in biomes],
            "spawners": {"type": f"{NS}:{k}", "weight": w, "minCount": lo, "maxCount": hi}})
    for raw, cooked in COOK:
        for kind, t in (("smelting", 200), ("smoking", 100), ("campfire_cooking", 600)):
            suffix = "" if kind == "smelting" else f"_from_{kind}"
            wjson(os.path.join(D, "recipe", f"{cooked}{suffix}.json"), {
                "type": f"minecraft:{kind}", "category": "food", "cookingtime": t, "experience": 0.35,
                "ingredient": f"{NS}:{raw}", "result": {"id": f"{NS}:{cooked}"}})
    wjson(os.path.join(D, "recipe", "armadillo_scute_from_glyptodon_scute.json"), {
        "type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [f"{NS}:glyptodon_scute"],
        "result": {"id": "minecraft:armadillo_scute", "count": 2}})
    wjson(os.path.join(D, "recipe", "candle_from_steller_blubber.json"), {
        "type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [f"{NS}:steller_blubber", "minecraft:string"],
        "result": {"id": "minecraft:candle", "count": 2}})
    root = os.path.join(D, "..")
    fp = os.path.join(root, "neoforge", "data_maps", "item", "furnace_fuels.json")   # 다른 연료(불사조 깃털 등)와 합친다
    fuels = json.load(open(fp, encoding="utf-8")) if os.path.exists(fp) else {"values": {}}
    fuels["values"][f"{NS}:steller_blubber"] = {"burn_time": 2400}
    wjson(fp, fuels)
    raws = [r for r, _ in COOK]
    for tag, vals in (("raw_meat", raws), ("cooked_meat", [c for _, c in COOK])):
        tp = os.path.join(root, "c", "tags", "item", "foods", f"{tag}.json")
        cur = json.load(open(tp, encoding="utf-8")) if os.path.exists(tp) else {"replace": False, "values": []}
        for v in vals:
            if f"{NS}:{v}" not in cur["values"]: cur["values"].append(f"{NS}:{v}")
        wjson(tp, cur)


LANG_KO = {
    "entity.animalfolklore.baekrok": "백록", "entity.animalfolklore.bulgae": "불개",
    "entity.animalfolklore.glyptodon": "글립토돈", "entity.animalfolklore.steller_sea_cow": "스텔러바다소",
    "item.animalfolklore.baekrok_spawn_egg": "백록 생성 알", "item.animalfolklore.bulgae_spawn_egg": "불개 생성 알",
    "item.animalfolklore.glyptodon_spawn_egg": "글립토돈 생성 알", "item.animalfolklore.steller_sea_cow_spawn_egg": "스텔러바다소 생성 알",
    "item.animalfolklore.glyptodon_meat": "글립토돈 고기", "item.animalfolklore.cooked_glyptodon_meat": "구운 글립토돈 고기",
    "item.animalfolklore.steller_meat": "바다소 고기", "item.animalfolklore.cooked_steller_meat": "구운 바다소 고기",
    "item.animalfolklore.glyptodon_scute": "글립토돈 등딱지 조각", "item.animalfolklore.steller_blubber": "바다소 기름",
    "item.animalfolklore.baekrok_velvet": "백록의 녹용",
    "tooltip.animalfolklore.glyptodon_scute.0": "조합대에 하나 넣으면 아르마딜로 인갑 2개 (늑대 갑옷 재료)",
    "tooltip.animalfolklore.steller_blubber.0": "화로 연료 (아이템 12개를 구움), 실과 함께 초 2개",
    "tooltip.animalfolklore.baekrok_velvet.0": "먹으면 재생 II 10초 (배불러도 먹을 수 있음)",
    "message.animalfolklore.baekrok.velvet": "백록이 녹용을 떨어뜨렸다",
}
LANG_EN = {
    "entity.animalfolklore.baekrok": "Baengnok", "entity.animalfolklore.bulgae": "Bulgae",
    "entity.animalfolklore.glyptodon": "Glyptodon", "entity.animalfolklore.steller_sea_cow": "Steller's Sea Cow",
    "item.animalfolklore.baekrok_spawn_egg": "Baengnok Spawn Egg", "item.animalfolklore.bulgae_spawn_egg": "Bulgae Spawn Egg",
    "item.animalfolklore.glyptodon_spawn_egg": "Glyptodon Spawn Egg", "item.animalfolklore.steller_sea_cow_spawn_egg": "Steller's Sea Cow Spawn Egg",
    "item.animalfolklore.glyptodon_meat": "Raw Glyptodon", "item.animalfolklore.cooked_glyptodon_meat": "Cooked Glyptodon",
    "item.animalfolklore.steller_meat": "Raw Sea Cow", "item.animalfolklore.cooked_steller_meat": "Cooked Sea Cow",
    "item.animalfolklore.glyptodon_scute": "Glyptodon Scute", "item.animalfolklore.steller_blubber": "Sea Cow Blubber",
    "item.animalfolklore.baekrok_velvet": "Baengnok Velvet Antler",
    "tooltip.animalfolklore.glyptodon_scute.0": "Craft one into 2 Armadillo Scutes (for Wolf Armor)",
    "tooltip.animalfolklore.steller_blubber.0": "Furnace fuel (smelts 12 items); with String makes 2 Candles",
    "tooltip.animalfolklore.baekrok_velvet.0": "Eat for Regeneration II for 10s (even when full)",
    "message.animalfolklore.baekrok.velvet": "The Baengnok shed its velvet antler",
}


def lang():
    for code, d in (("ko_kr", LANG_KO), ("en_us", LANG_EN)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update(d)
        wjson(p, cur)


if __name__ == "__main__":
    built = {}
    for kind, fn in SHAPES.items():
        parts, leg = fn()
        tw, th = allocate(parts)
        built[kind] = (parts, tw, th, leg)
        paint_kind(kind, parts, tw, th)
    write_java(built)
    items(); data(); lang()
    print("ok", {k: (v[1], v[2]) for k, v in built.items()})
