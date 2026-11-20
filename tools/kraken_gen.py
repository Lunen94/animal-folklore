# 크라켄 (중간보스): 텍스처 + 아이템(거대 오징어 살·구운 살·크라켄의 먹물·생성 알) + 조리법 + 루트테이블 + 번역
# 실행: python3 tools/kraken_gen.py  (저장소 루트에서)
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, mix, wjson, save_item, outline, egg, icon
from sea_mobs_gen import paint

# ------------------------------------------------------------------ 텍스처 (128x128)
T = Tex(128, 128, 404)
RED, RED_D, RED_L = (150, 40, 52), (92, 20, 34), (196, 82, 88)
BELLY = (214, 150, 150)
def mantle(k, x, y, w, h):
    if k == "bottom": return BELLY
    if (x * 5 + y * 3) % 13 == 0: return RED_L
    if (x // 2 + y // 3) % 4 == 0: return RED_D
    return mix(RED, RED_D, y / max(1, h) * 0.4) if k in ("north", "south", "east", "west") else RED
paint(T, 0, 0, 16, 22, 16, mantle)
paint(T, 64, 0, 10, 6, 10, lambda k, x, y, w, h: RED_D if (x + y) % 3 == 0 else RED)
def eye(k, x, y, w, h):
    if k in ("west", "east"):
        d = math.hypot(x - 2, y - 2)
        return (20, 12, 10) if d < 1.2 else (230, 190, 40) if d < 2.2 else RED_D
    return RED_D
paint(T, 64, 16, 1, 5, 5, eye)
paint(T, 80, 16, 6, 4, 6, lambda k, x, y, w, h: (40, 30, 26) if (x + y) % 2 else (64, 50, 40))
for j in range(4):
    def arm(k, x, y, w, h, j=j):
        if k == "north" or k == "bottom":   # 안쪽: 빨판
            return (236, 196, 186) if (x % 2 == 1 and y % 3 == 1) else BELLY
        return mix(RED, RED_D, 0.2 + j * 0.15) if (y + x) % 5 else RED_L
    paint(T, 0, 40 + j * 14, 4, 9, 4, arm)
os.makedirs(os.path.join(A, "textures", "entity"), exist_ok=True)
T.img.save(os.path.join(A, "textures", "entity", "kraken.png"))

# ------------------------------------------------------------------ 아이템
def squid_icon(cooked):
    T = icon()
    base = (226, 160, 160) if not cooked else (214, 150, 90)
    dark = (170, 90, 100) if not cooked else (150, 90, 44)
    for x in range(16):
        for y in range(16):
            # 두툼한 촉수 토막: 대각선 띠
            d = abs((x - y) * 0.7071)
            if d < 3.4 and 2 <= x <= 13 and 2 <= y <= 13:
                c = base
                if d > 2.4: c = dark
                if (x + y) % 3 == 0 and (x - y) > 0 and d < 2.4: c = (245, 220, 210) if not cooked else (240, 200, 140)
                if cooked and (x * 3 + y) % 7 == 0: c = mix(c, (80, 44, 20), 0.6)
                T.px(x, y, c, 4)
    outline(T)
    return T.img
save_item("giant_squid", squid_icon(False))
save_item("cooked_giant_squid", squid_icon(True))
T = icon()
for x in range(16):
    for y in range(16):
        # 유리병에 든 검보랏빛 먹물
        if 6 <= x <= 9 and 1 <= y <= 3: T.px(x, y, (150, 110, 70) if y == 1 else (200, 220, 230), 2)
        dx, dy = (x - 7.5) / 5.2, (y - 9.5) / 5.4
        if dx * dx + dy * dy <= 1 and y >= 4:
            c = (22, 14, 30) if y > 6 else (200, 220, 230)
            if y > 6 and x == 5 and y < 11: c = (90, 70, 120)
            T.px(x, y, c, 3)
outline(T); save_item("kraken_ink", T.img)
save_item("kraken_spawn_egg", egg("kraken", (150, 40, 52), (92, 20, 34), (236, 196, 186)))

# ------------------------------------------------------------------ 조리법·루트
for kind, t in (("smelting", 200), ("smoking", 100), ("campfire_cooking", 600)):
    suffix = "" if kind == "smelting" else f"_from_{kind}"
    wjson(os.path.join(D, "recipe", f"cooked_giant_squid{suffix}.json"), {"type": f"minecraft:{kind}", "category": "food",
          "cookingtime": t, "experience": 0.35, "ingredient": f"{NS}:giant_squid", "result": {"id": f"{NS}:cooked_giant_squid"}})
wjson(os.path.join(D, "recipe", "black_dye_from_kraken_ink.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
      "ingredients": [f"{NS}:kraken_ink"], "result": {"id": "minecraft:black_dye", "count": 8}})
wjson(os.path.join(D, "recipe", "ink_sac_from_kraken_ink.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
      "ingredients": [f"{NS}:kraken_ink", "minecraft:glass_bottle"], "result": {"id": "minecraft:ink_sac", "count": 8}})
wjson(os.path.join(D, "loot_table", "entities", "kraken.json"), {"type": "minecraft:entity", "pools": [
    {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:giant_squid", "functions": [
        {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 12, "max": 24}},
        {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": 0, "max": 2}},
        {"function": "minecraft:furnace_smelt", "conditions": [{"condition": "minecraft:entity_properties", "entity": "this",
            "predicate": {"flags": {"is_on_fire": True}}}]}]}]},
    {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:kraken_ink", "functions": [
        {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 4}}]}]}],
    "random_sequence": f"{NS}:entities/kraken"})

ko = {
    "entity.animalfolklore.kraken": "크라켄",
    "item.animalfolklore.kraken_spawn_egg": "크라켄 생성 알",
    "item.animalfolklore.giant_squid": "거대 오징어 살",
    "item.animalfolklore.cooked_giant_squid": "구운 거대 오징어 살",
    "item.animalfolklore.kraken_ink": "크라켄의 먹물",
    "tooltip.animalfolklore.kraken_ink.0": "빛 한 점 없는 먹물. 검은 염료 8개, 유리병과 함께 먹물 주머니 8개가 된다",
    "message.animalfolklore.kraken.appears": "배 밑의 바다가 검게 물든다… 크라켄이다! 배를 붙잡히기 전에 잡아라!",
    "message.animalfolklore.kraken.squeezed": "촉수에 휘감겼다! 움직일 수 없다 (공격은 할 수 있다)",
    "message.animalfolklore.ship.broken": "배가 산산이 부서졌다!",
    "message.animalfolklore.ship.repaired": "선체를 고쳤다 (%s/%s)",
    "hud.animalfolklore.ship.hull": "선체 %s/%s",
}
en = {
    "entity.animalfolklore.kraken": "Kraken",
    "item.animalfolklore.kraken_spawn_egg": "Kraken Spawn Egg",
    "item.animalfolklore.giant_squid": "Giant Squid Meat",
    "item.animalfolklore.cooked_giant_squid": "Cooked Giant Squid",
    "item.animalfolklore.kraken_ink": "Kraken Ink",
    "tooltip.animalfolklore.kraken_ink.0": "Lightless ink. Makes 8 black dye, or 8 ink sacs with a glass bottle",
    "message.animalfolklore.kraken.appears": "The sea beneath the ship turns black... the Kraken! Kill it before it crushes the hull!",
    "message.animalfolklore.kraken.squeezed": "A tentacle has you! You can't move (but you can still attack)",
    "message.animalfolklore.ship.broken": "The ship has been smashed to pieces!",
    "message.animalfolklore.ship.repaired": "Hull repaired (%s/%s)",
    "hud.animalfolklore.ship.hull": "Hull %s/%s",
}
for code, dd in (("ko_kr", ko), ("en_us", en)):
    p = os.path.join(A, "lang", f"{code}.json")
    cur = json.load(open(p, encoding="utf-8")); cur.update(dd); wjson(p, cur)
print("kraken ok")
