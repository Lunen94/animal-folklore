# 사방신의 중간보스: 필방 텍스처 + 핵심 재료 4종·생성 알 아이콘 + 루트테이블 + 사방신 혼 조합법 + 피해 유형 + 제단 블록 상태 + 번역
# 실행: python3 tools/midboss_gen.py  (저장소 루트에서)
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, mix, wjson, save_item, outline, egg, icon
from sea_mobs_gen import paint
from pattern_lib import fbm, vnoise, soft, tiger, tone as ptone

ROOT_DATA = os.path.join(os.path.dirname(D), "minecraft")

# ------------------------------------------------------------------ 필방 텍스처 (128x64)
# 『산해경』: 학처럼 생겼고 다리가 하나, 푸른 바탕(靑質)에 붉은 무늬(赤文), 흰 부리(白喙)
T = Tex(128, 64, 815)
BLUE, BLUE_D, BLUE_L = (46, 104, 140), (24, 60, 92), (88, 150, 180)
REDM, REDM_D = (200, 44, 36), (140, 24, 22)
WHITE, BEAK_D = (236, 232, 220), (196, 190, 176)
FLAME, FLAME_L, FLAME_D = (250, 140, 30), (255, 220, 90), (220, 70, 20)
LEG, LEG_D = (60, 50, 50), (36, 28, 30)

def red_mark(x, y):
    # 붉은 무늬(赤文): 푸른 깃 사이사이 불규칙한 붉은 얼룩
    return fbm(x, y, 3.0, 815) > 0.66

def body(k, x, y, w, h):
    if k == "bottom":
        return mix(BLUE_L, WHITE, 0.35)
    if red_mark(x, y):
        return soft(REDM, x, y, 8, 3.0, 816)
    return soft(mix(BLUE, BLUE_D, (y / max(1, h)) * 0.35) if k != "top" else BLUE, x, y, 7, 4.0, 817)
paint(T, 0, 0, 7, 7, 12, body)

def tail_fan(k, x, y, w, h):
    t = y / max(1, h)
    return soft(mix(BLUE_D, FLAME_D, t * 1.3), x, y, 8, 3.0, 818)
paint(T, 40, 0, 6, 1, 7, tail_fan)

def flame(k, x, y, w, h):
    t = vnoise(x, y * 0.5, 1.6, 819)                               # 일렁이는 불꽃
    return FLAME_L if t > 0.7 else FLAME if t > 0.35 else FLAME_D
paint(T, 40, 10, 3, 2, 6, flame)

def neck(k, x, y, w, h):
    if red_mark(x, y + 3): return REDM
    return mix(BLUE_L, BLUE, y / max(1, h))
paint(T, 0, 20, 3, 8, 3, neck)
paint(T, 14, 20, 2, 7, 2, lambda k, x, y, w, h: mix((120, 170, 196), BLUE_L, y / max(1, h)))

def head(k, x, y, w, h):
    if k == "top":
        return soft((214, 38, 32), x, y, 10, 2.5, 820)                # 붉은 정수리
    if k in ("west", "east"):
        # 눈: 옆면 앞쪽
        ex = 1 if k == "west" else w - 2
        if y == 1 and x == ex: return (20, 16, 14)
        if y == 1 and abs(x - ex) == 1: return (250, 200, 60)
    return mix(BLUE_L, (200, 220, 230), 0.25)
paint(T, 24, 20, 4, 3, 5, head)
paint(T, 44, 20, 1, 2, 7, lambda k, x, y, w, h: BEAK_D if (k == "bottom" or (k in ("west", "east") and y == h - 1)) else WHITE)
paint(T, 62, 20, 1, 1, 6, lambda k, x, y, w, h: BEAK_D if k == "top" else WHITE)
paint(T, 78, 20, 1, 3, 3, flame)

def folded(k, x, y, w, h):
    # 옆면(13x6): 앞은 푸르고, 뒤로 갈수록 짙어지며 깃 끝은 붉다
    t = x / max(1, w)
    if k in ("west", "east"):
        if y >= h - 1: return soft(REDM_D, x, y, 8, 2.0, 821)
        if red_mark(x, y): return REDM
        return soft(mix(BLUE, BLUE_D, t), x, y, 7, 3.0, 822)
    return BLUE_D
paint(T, 0, 32, 1, 6, 13, folded)

def wing(k, x, y, w, h, outer=False):
    # 윗면(w x d): x는 날개 끝 쪽, y는 앞에서 뒤
    if k not in ("top", "bottom"):
        return REDM_D
    if k == "bottom":
        return soft(mix(BLUE_L, WHITE, 0.3), x, y, 6, 3.0, 823)
    t = x / max(1, w)
    feather = (x // 2) % 2 == 0
    c = mix(BLUE, BLUE_D, (t * 0.5 + (0.5 if outer else 0.0)))
    if not feather: c = mix(c, BLUE_D, 0.12)                       # 칸칸이 늘어선 깃
    c = soft(c, x, y, 5, 3.0, 824)
    if y >= h - 2: c = soft(REDM, x, y, 10, 2.0, 825)             # 뒤쪽 깃 끝: 붉은 테
    if outer and y >= h - 3 and x > w - 4: c = flame(k, x, y, w, h)   # 날개 끝 불꽃
    if red_mark(x, y): c = REDM
    return c
paint(T, 30, 32, 13, 1, 9, lambda k, x, y, w, h: wing(k, x, y, w, h))
paint(T, 30, 44, 12, 1, 8, lambda k, x, y, w, h: wing(k, x, y, w, h, True))
paint(T, 76, 32, 2, 4, 2, lambda k, x, y, w, h: mix(BLUE_D, LEG, 0.5))
paint(T, 86, 32, 1, 8, 1, lambda k, x, y, w, h: LEG if y % 3 else LEG_D)
paint(T, 92, 32, 3, 1, 4, lambda k, x, y, w, h: LEG_D)
os.makedirs(os.path.join(A, "textures", "entity"), exist_ok=True)
T.img.save(os.path.join(A, "textures", "entity", "bifang.png"))

# ------------------------------------------------------------------ 육오 텍스처 (128x128)
# 『산해경』: 범의 몸에 아홉 꼬리, 사람의 얼굴에 범의 발톱
T = Tex(128, 128, 4431)
FUR, FUR_D, BELLY = (226, 196, 128), (196, 160, 92), (240, 228, 200)
STRIPE = (52, 38, 30)
SKIN, SKIN_D = (232, 196, 160), (206, 166, 130)
HAIR, HAIR_L = (28, 24, 26), (54, 48, 52)
TAILC, TIP = (232, 206, 140), (248, 244, 232)

def stripe(x, y):
    return tiger(x, y, 5.0, 0.3, 4431)                             # 끝이 가늘고 휘어진 범 줄

def tbody(k, x, y, w, h):
    if k == "bottom":
        return BELLY
    if k in ("west", "east"):
        if y > h * 0.75: return mix(FUR, BELLY, 0.6)
        return STRIPE if stripe(x, y) else soft(mix(FUR_D, FUR, y / max(1, h) * 1.6), x, y, 6, 4.0, 4432)
    if k == "top":
        return STRIPE if tiger(y, x, 5.0, 0.3, 4433) else soft(FUR_D, x, y, 6, 4.0, 4434)
    return FUR_D
paint(T, 0, 0, 10, 10, 22, tbody)

def tleg(k, x, y, w, h):
    if y >= h - 2: return BELLY if k != "bottom" else (90, 80, 70)
    return STRIPE if (k in ("west", "east", "north") and tiger(y, x, 4.0, 0.28, 4435)) else soft(FUR, x, y, 6, 3.0, 4436)
paint(T, 64, 0, 4, 10, 4, tleg)

paint(T, 0, 32, 12, 12, 6, lambda k, x, y, w, h: ptone(HAIR, (vnoise(x, y * 0.35, 1.6, 4437) - 0.5) * 26))   # 흐르는 검은 갈기

def thead(k, x, y, w, h):
    if k == "north":
        # 사람 얼굴: 범의 금빛 눈, 짙은 눈썹, 곧은 코, 붉은 입술
        if y <= 1: return HAIR
        if y == 2 and x in (1, 2, 5, 6): return HAIR
        if y == 3 and x in (1, 6): return (245, 240, 230)
        if y == 3 and x in (2, 5): return (230, 170, 40)
        if y in (4, 5) and x in (3, 4): return SKIN_D
        if y == 6 and x in (2, 3, 4, 5): return (170, 60, 60)
        if (x in (0, 7)) and y >= 2: return HAIR
        return SKIN
    if k in ("west", "east"):
        return HAIR if y < 3 or x > w - 3 else SKIN
    return HAIR
paint(T, 40, 32, 8, 9, 7, thead)
paint(T, 72, 32, 9, 2, 7, lambda k, x, y, w, h: ptone(HAIR, (vnoise(x, y * 0.35, 1.6, 4438) - 0.5) * 26))
paint(T, 106, 32, 4, 4, 2, lambda k, x, y, w, h: HAIR)

def ttail(k, x, y, w, h, tip=False):
    if k in ("north", "south"):
        return TIP if tip else TAILC
    t = x / max(1, w)
    if tip and t > 0.5: return TIP
    return STRIPE if tiger(x, y, 4.5, 0.3, 4439) else soft(TAILC, x, y, 6, 3.0, 4440)
paint(T, 0, 52, 2, 2, 14, lambda k, x, y, w, h: ttail(k, x, y, w, h))
paint(T, 34, 52, 2, 2, 10, lambda k, x, y, w, h: ttail(k, x, y, w, h, True))
T.img.save(os.path.join(A, "textures", "entity", "luwu.png"))

# ------------------------------------------------------------------ 아이콘
def feather_icon():
    T = icon()
    for i in range(14):
        x, y = 2 + i * 0.85, 13 - i * 0.85   # 대각선 깃대
        for w in range(-3, 4):
            px, py = int(x + w * 0.6), int(y + w * 0.6)
            if abs(w) <= 3 - (i < 3) * 1 and i > 1:
                c = FLAME_L if i > 10 else FLAME if i > 6 else mix(BLUE, REDM, 0.3) if abs(w) > 1 else BLUE
                if abs(w) == 3: c = REDM_D if i <= 10 else FLAME_D
                T.px(px, py, c, 6)
        T.px(int(x), int(y), WHITE, 2)
    outline(T); return T.img

def heart_icon():
    T = icon()
    for x in range(16):
        for y in range(16):
            dx, dy = (x - 7.5) / 6.0, (y - 7.5) / 6.0
            # 하트 모양 쇳덩이에 쇠바늘이 돋음
            hx, hy = dx * 1.1, -dy * 1.2 + 0.25
            heart = (hx * hx + hy * hy - 0.6) ** 3 - hx * hx * hy ** 3 <= 0
            if heart:
                c = (150, 154, 162) if (x + y) % 3 else (196, 200, 208)
                if x + y < 12: c = (214, 218, 226)
                if (x * 7 + y * 3) % 11 == 0: c = (120, 30, 30)
                T.px(x, y, c, 6)
    for (x, y) in ((2, 3), (13, 3), (7, 0), (1, 9), (14, 9), (7, 15)):
        T.px(x, y, (90, 94, 100), 4)
    outline(T); return T.img

def tail_hair_icon():
    # 아홉 가닥으로 묶은 꼬리털 다발 (금빛, 끝이 희다)
    T = icon()
    for i in range(9):
        a = -0.75 + i * 0.19
        for r in range(2, 14):
            x = int(7.5 + math.sin(a) * r * 0.55)
            y = int(14 - r)
            c = (248, 244, 232) if r > 10 else ((52, 38, 30) if r % 4 == 0 else (226, 196, 128))
            T.px(x, y, c, 6)
    for x in range(6, 10):
        T.px(x, 12, (170, 40, 40), 3)   # 붉은 끈
    outline(T); return T.img

def orb_icon():
    T = icon()
    for x in range(16):
        for y in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d <= 6.2:
                c = mix((255, 245, 170), (90, 70, 200), d / 6.2)
                if abs((x - 7.5) * 0.8 - (y - 7.5) * 0.3) < 0.9 and abs(y - 7.5) < 5: c = (255, 255, 230)   # 번개 줄기
                T.px(x, y, c, 4)
    outline(T, (40, 30, 80)); return T.img

def carapace_icon():
    T = icon()
    for x in range(16):
        for y in range(16):
            dx, dy = (x - 7.5) / 7.0, (y - 8.0) / 5.6
            if dx * dx + dy * dy <= 1:
                hexa = ((x // 3) + (y // 3)) % 2 == 0
                c = (96, 120, 70) if hexa else (70, 92, 52)
                if y < 6 and (x * 3 + y) % 5 == 0: c = (110, 170, 70)   # 이끼
                if dx * dx + dy * dy > 0.75: c = (150, 130, 80)
                T.px(x, y, c, 6)
    outline(T); return T.img

save_item("bifang_flame_feather", feather_icon())
save_item("luwu_tail_hair", tail_hair_icon())
save_item("luwu_spawn_egg", egg("luwu", (226, 196, 128), (52, 38, 30), (28, 24, 26)))
save_item("raiju_thunder_orb", orb_icon())
save_item("earth_turtle_carapace", carapace_icon())
save_item("bifang_spawn_egg", egg("bifang", BLUE, BLUE_D, REDM))

# ------------------------------------------------------------------ 루트테이블
def count(lo, hi, loot=(0, 1)):
    f = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]
    if loot:
        f.append({"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting",
                  "count": {"type": "minecraft:uniform", "min": loot[0], "max": loot[1]}})
    return f

def pool(name, lo, hi, loot=(0, 1)):
    return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": name, "functions": count(lo, hi, loot)}]}

def loot(entity, pools):
    wjson(os.path.join(D, "loot_table", "entities", f"{entity}.json"),
          {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{entity}"})

CORE = (2, 2)
loot("bifang", [pool(f"{NS}:bifang_flame_feather", *CORE), pool("minecraft:feather", 4, 8, None), pool("minecraft:blaze_powder", 2, 5)])
loot("luwu", [pool(f"{NS}:luwu_tail_hair", *CORE), pool("minecraft:iron_ingot", 3, 6), pool("minecraft:bone", 2, 5, None)])
loot("raiju", [pool(f"{NS}:raiju_thunder_orb", *CORE), pool(f"{NS}:raiju_tail", 3, 5)])
loot("aspidochelone", [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:earth_turtle_shield"}]},
                       pool(f"{NS}:earth_turtle_carapace", *CORE),
                       pool("minecraft:turtle_scute", 4, 8, None), pool("minecraft:moss_block", 6, 12, None)])

# ------------------------------------------------------------------ 사방신의 혼: 보스 재료 6 + 중간보스 재료 2 + 네더라이트 주괴
for soul, mat, core in (("vermilion_soul", "vermilion_plume", "bifang_flame_feather"),
                        ("black_tortoise_soul", "black_tortoise_shell", "earth_turtle_carapace"),
                        ("white_tiger_soul", "white_tiger_claw", "luwu_tail_hair"),
                        ("azure_dragon_soul", "azure_dragon_scale", "raiju_thunder_orb")):
    wjson(os.path.join(D, "recipe", f"{soul}.json"), {"type": "minecraft:crafting_shaped", "category": "misc",
          "pattern": ["MMM", "CNC", "MMM"], "key": {"M": f"{NS}:{mat}", "C": f"{NS}:{core}", "N": "minecraft:netherite_ingot"},
          "result": {"id": f"{NS}:{soul}", "count": 1}})

# ------------------------------------------------------------------ 피해 유형 (필방의 불)
wjson(os.path.join(D, "damage_type", "bifang_fire.json"), {"message_id": "animalfolklore.bifang_fire", "scaling": "never",
      "exhaustion": 0.1, "effects": "burning"})
p = os.path.join(ROOT_DATA, "tags", "damage_type", "is_fire.json")
cur = json.load(open(p, encoding="utf-8"))
if f"{NS}:bifang_fire" not in cur["values"]: cur["values"].append(f"{NS}:bifang_fire")
wjson(p, cur)

# ------------------------------------------------------------------ 제단 블록 상태: 중간보스 자리(lair 0~2, lair_day 0~63)는 모양과 상관없다
for altar in ("vermilion_altar", "black_tortoise_altar", "white_tiger_altar", "azure_dragon_altar"):
    model = {"model": f"{NS}:block/{altar}"}
    wjson(os.path.join(A, "blockstates", f"{altar}.json"),
          {"variants": {f"lair={s},lair_day={d}": model for s in range(3) for d in range(64)}})

# ------------------------------------------------------------------ 번역
ko = {
    "entity.animalfolklore.bifang": "필방",
    "item.animalfolklore.bifang_spawn_egg": "필방 생성 알",
    "item.animalfolklore.bifang_flame_feather": "필방의 불깃",
    "tooltip.animalfolklore.bifang_flame_feather.0": "주작의 중간보스 필방의 꼬리깃. 아직도 불이 꺼지지 않았다",
    "tooltip.animalfolklore.bifang_flame_feather.1": "주작의 혼 재료 (주작의 깃 6 + 이것 2 + 네더라이트 주괴)",
    "item.animalfolklore.bulgasari_iron_heart": "불가사리의 쇠심장",
    "tooltip.animalfolklore.bulgasari_iron_heart.0": "세상의 쇠를 먹고 자란 불가사리의 심장. 불에 달궈야 겨우 식는다",
    "tooltip.animalfolklore.bulgasari_iron_heart.1": "백호의 혼 재료 (백호의 발톱 6 + 이것 2 + 네더라이트 주괴)",
    "item.animalfolklore.raiju_thunder_orb": "뇌수의 번개 구슬",
    "tooltip.animalfolklore.raiju_thunder_orb.0": "라이주가 몸에 두르던 번개가 뭉친 구슬. 손끝이 저릿하다",
    "tooltip.animalfolklore.raiju_thunder_orb.1": "청룡의 혼 재료 (청룡의 비늘 6 + 이것 2 + 네더라이트 주괴)",
    "item.animalfolklore.earth_turtle_carapace": "대지거북의 등딱지",
    "tooltip.animalfolklore.earth_turtle_carapace.0": "섬을 지고 잠들던 아스피도켈론의 등딱지. 이끼 냄새가 난다",
    "tooltip.animalfolklore.earth_turtle_carapace.1": "현무의 혼 재료 (현무의 등딱지 조각 6 + 이것 2 + 네더라이트 주괴)",
    "death.attack.animalfolklore.bifang_fire": "%1$s이(가) 괴이한 불에 탔다",
    "death.attack.animalfolklore.bifang_fire.player": "%1$s이(가) %2$s의 괴이한 불에 탔다",
    "message.animalfolklore.midboss.bifang": "화산 위로 외다리 새의 울음이 울린다… 필방이 날아온다! 그가 나는 곳마다 불이 일어난다.",
    "message.animalfolklore.midboss.bulgasari": "돌 마당 밑에서 쇠 씹는 소리가 난다… 불가사리가 산신각을 막아선다! 쇠로는 죽일 수 없다. 불을 준비하라.",
    "message.animalfolklore.midboss.raiju": "마른하늘에 벼락이 친다… 번개와 함께 라이주가 떨어졌다!",
    "message.animalfolklore.midboss.aspidochelone": "정자 남쪽의 섬이 꿈틀거린다… 아스피도켈론이 깨어났다!",
    "message.animalfolklore.bifang.cry": "필방의 괴이한 울음에 몸에 불이 붙었다!",
    "message.animalfolklore.bulgasari.immortal": "쇠의 몸은 쓰러지지 않는다… 불로 태워야 한다!",
    "jade.animalfolklore.midboss.ready": "중간보스 %s: 영역에 들어서면 나타남",
    "jade.animalfolklore.midboss.awake": "중간보스 %s: 깨어 있음",
    "jade.animalfolklore.midboss.resting": "중간보스 %s: 쓰러짐 (%s일 뒤 다시 나타남)",
    "jei.animalfolklore.info.bifang_spawn_egg.0": "필방: 『산해경』의 외다리 불새. 학처럼 생겼고 푸른 바탕에 붉은 무늬, 흰 부리. 나타나는 곳마다 괴이한 불이 일어난다. 주작의 중간보스(체력 520, 방어 12). 주작의 화산 둥지에 들어서면 날아오고, 악지에도 하루 한 번쯤 나온다.",
    "jei.animalfolklore.info.bifang_spawn_egg.1": "불씨 뿌리기(떨어진 자리에 5초 불길, 0.5초마다 4 + 불), 불 날개바람(앞쪽 14블록, 0.2초마다 4 + 불), 외발 내려찍기(반경 6, 14 + 불 + 밀침, 내려앉은 1.5초가 빈틈), 괴이한 울음(24블록 안 모두 5초 불). 체력 절반 아래에선 더 잦다.",
    "jei.animalfolklore.info.bifang_spawn_egg.2": "불 면역, 물·비에 약함(1초마다 2, 비 속에선 불바람을 못 씀). 화염 저항이 있으면 편하다. 드롭: 필방의 불깃 2(주작의 혼 재료), 깃털, 블레이즈 가루. 쓰러지면 마크 7일 뒤 다시 나온다.",
    "jei.animalfolklore.info.bulgasari_spawn_egg.0": "불가사리: 쇠를 먹고 자라는 괴물. 백호의 중간보스(체력 480~720, 키 약 3~4.5블록). 백호의 산신각 돌 마당에 들어서면 막아서고, 동굴 깊은 곳(높이 40 아래)에도 하루 한 번쯤 나온다. 중립: 먼저 건드리지 않으면 공격하지 않는다.",
    "jei.animalfolklore.info.bulgasari_spawn_egg.1": "맨눈에 보이는 가까운 철광석(5초에 하나, 돌로 바뀜)과 바닥에 떨어진 쇠붙이를 먹고 더 커진다(체력 480→720, 방어 16→22, 공격 18→26). 싸우면 쇠바늘을 곤두세워 둘레를 찌르고(반경 6, 10 + 출혈) 멀리서 들이받는다(20 + 크게 밀침).",
    "jei.animalfolklore.info.bulgasari_spawn_egg.2": "불사의 쇠 몸: 불이 붙어 있지 않으면 체력 1에서 버틴다. 불로 태워야 쓰러뜨릴 수 있고, 불 피해는 3배. 쇠 무기는 절반만 들어가고 내구도가 3배로 닳는다. 맞으면 쇠·사슬 장비도 3배로 닳는다.",
    "jei.animalfolklore.info.bulgasari_spawn_egg.3": "드롭: 불가사리의 쇠심장 2(백호의 혼 재료), 쇠바늘 3~5, 철 원석 4~8 + 먹은 쇠 x1.5. 산신각의 불가사리는 쓰러지면 마크 7일 뒤 다시 나온다.",
    "jei.animalfolklore.info.iron_bristle.0": "불가사리(중간보스)가 3~5개 떨군다 (약탈 단계마다 +0~1).",
    "jei.animalfolklore.info.iron_bristle.1": "하위 신수의 혼(쇠) 재료(장산범의 흰 털과 함께)와 쇠바늘 검의 견본. 쇠바늘 흰털 방어구 수리.",
    "jei.animalfolklore.info.raiju_spawn_egg.0": "라이주(뇌수): 뇌신이 데리고 다니며 번개와 함께 떨어지는 짐승(일본 설화). 청룡의 중간보스(체력 420, 늑대가 되면 546). 청룡 하늘섬 아래 승천 연못가에 다가가면 벼락과 함께 떨어지고, 들판·숲의 뇌우 치는 밤에도 드물게 나온다. 번개 피해에 면역.",
    "jei.animalfolklore.info.raiju_spawn_egg.1": "커다란 족제비(키 약 1.4블록). 0.75초 앉아 번개를 두른 뒤 일직선으로 박치기(18 + 마비 한 겹 + 밀침), 벽에 박으면 2초 기절. 뇌운을 불러 상대와 둘레 서너 곳에 1.25초 뒤 벼락(12 + 마비). 원거리 공격을 40% 확률로 피한다.",
    "jei.animalfolklore.info.raiju_spawn_egg.2": "싸움이 10초 이어지면 번개가 터지며(반경 8, 피해 10 + 마비) 키 약 3블록의 늑대로 진화: 최대 체력 1.3배, 체력 절반 회복. 드롭: 뇌수의 번개 구슬 2(청룡의 혼 재료), 라이주의 꼬리 3~5.",
    "jei.animalfolklore.info.raiju_tail.0": "라이주(중간보스)가 3~5개 떨군다. 하위 신수의 혼(나무)과 번개를 두른 바람의 검 재료.",
}
en = {
    "entity.animalfolklore.bifang": "Bifang",
    "item.animalfolklore.bifang_spawn_egg": "Bifang Spawn Egg",
    "item.animalfolklore.bifang_flame_feather": "Bifang Flame Feather",
    "tooltip.animalfolklore.bifang_flame_feather.0": "A tail feather of the Bifang, the Vermilion Bird's mid-boss. It still burns",
    "tooltip.animalfolklore.bifang_flame_feather.1": "Vermilion Soul ingredient (6 Vermilion Plumes + 2 of these + Netherite Ingot)",
    "item.animalfolklore.bulgasari_iron_heart": "Bulgasari Iron Heart",
    "tooltip.animalfolklore.bulgasari_iron_heart.0": "The heart of a beast that ate the world's iron. Only fire cools it",
    "tooltip.animalfolklore.bulgasari_iron_heart.1": "White Tiger Soul ingredient (6 White Tiger Claws + 2 of these + Netherite Ingot)",
    "item.animalfolklore.raiju_thunder_orb": "Raiju Thunder Orb",
    "tooltip.animalfolklore.raiju_thunder_orb.0": "Lightning the Raiju wore, packed into an orb. Your fingers tingle",
    "tooltip.animalfolklore.raiju_thunder_orb.1": "Azure Dragon Soul ingredient (6 Azure Dragon Scales + 2 of these + Netherite Ingot)",
    "item.animalfolklore.earth_turtle_carapace": "Earth Turtle Carapace",
    "tooltip.animalfolklore.earth_turtle_carapace.0": "A plate from the Aspidochelone that slept under an island. Smells of moss",
    "tooltip.animalfolklore.earth_turtle_carapace.1": "Black Tortoise Soul ingredient (6 Black Tortoise Shell Pieces + 2 of these + Netherite Ingot)",
    "death.attack.animalfolklore.bifang_fire": "%1$s was burned by an uncanny fire",
    "death.attack.animalfolklore.bifang_fire.player": "%1$s was burned by %2$s's uncanny fire",
    "message.animalfolklore.midboss.bifang": "A one-legged bird cries over the volcano... the Bifang is coming! Fire breaks out wherever it flies.",
    "message.animalfolklore.midboss.bulgasari": "Iron grinds beneath the courtyard... the Bulgasari blocks the shrine! Iron can't kill it. Bring fire.",
    "message.animalfolklore.midboss.raiju": "Lightning strikes from a clear sky... the Raiju has fallen with it!",
    "message.animalfolklore.midboss.aspidochelone": "The island south of the pavilion stirs... the Aspidochelone wakes!",
    "message.animalfolklore.bifang.cry": "The Bifang's uncanny cry sets you ablaze!",
    "message.animalfolklore.bulgasari.immortal": "A body of iron will not fall... burn it with fire!",
    "jade.animalfolklore.midboss.ready": "Mid-boss %s: appears when you enter",
    "jade.animalfolklore.midboss.awake": "Mid-boss %s: awake",
    "jade.animalfolklore.midboss.resting": "Mid-boss %s: defeated (returns in %s days)",
    "jei.animalfolklore.info.bifang_spawn_egg.0": "Bifang: the one-legged fire bird of the Classic of Mountains and Seas. Crane-like, blue with red markings and a white beak; uncanny fires break out wherever it appears. The Vermilion Bird's mid-boss (520 HP, 12 armor). It flies in when you enter the Vermilion volcano, and appears in badlands about once a day.",
    "jei.animalfolklore.info.bifang_spawn_egg.1": "Scatters embers (5 s of flames where they land, 4 + fire every 0.5 s), fans fire (14-block cone, 4 + fire every 0.2 s), one-legged stomp (radius 6, 14 + fire + knockback; 1.5 s opening after landing), uncanny cry (sets everything within 24 blocks ablaze for 5 s). More often below half health.",
    "jei.animalfolklore.info.bifang_spawn_egg.2": "Immune to fire, weak to water and rain (2 per second; can't fan fire in rain). Fire Resistance helps. Drops: 2 Bifang Flame Feathers (Vermilion Soul ingredient), feathers, blaze powder. Returns 7 days after it falls.",
    "jei.animalfolklore.info.bulgasari_spawn_egg.0": "Bulgasari: a beast that grows by eating iron. The White Tiger's mid-boss (480-720 HP, about 3-4.5 blocks tall). It blocks the courtyard of the White Tiger Shrine and also appears deep in caves (below Y 40) about once a day. Neutral: it won't attack unless provoked.",
    "jei.animalfolklore.info.bulgasari_spawn_egg.1": "It eats exposed iron ore and iron lying on the ground to grow larger (health 480 to 720, armor 16 to 22, attack 18 to 26). In a fight it bristles its iron spines (radius 6, 10 + bleeding) and charges from afar (20 + heavy knockback).",
    "jei.animalfolklore.info.bulgasari_spawn_egg.2": "Body of iron: unless it is on fire it holds on at 1 health. Only fire can finish it, and fire deals triple damage. Iron weapons deal half damage and wear 3 times faster; its hits wear iron and chainmail gear 3 times faster.",
    "jei.animalfolklore.info.bulgasari_spawn_egg.3": "Drops: 2 Bulgasari Iron Hearts (White Tiger Soul ingredient), 3-5 iron bristles, 4-8 raw iron + 1.5x the iron eaten. The shrine's Bulgasari returns 7 days after it falls.",
    "jei.animalfolklore.info.iron_bristle.0": "Dropped by the Bulgasari (mid-boss): 3-5 (+0-1 per Looting level).",
    "jei.animalfolklore.info.iron_bristle.1": "Ingredient of the Lesser Soul (Metal) with jangsanbeom fur, and the template for the Iron Bristle Sword. Repairs bristle-fur armor.",
    "jei.animalfolklore.info.raiju_spawn_egg.0": "Raiju: the thunder god's beast that falls with lightning (Japanese folklore). The Azure Dragon's mid-boss (420 HP, 546 as a wolf). It falls with a bolt when you approach the ascension pond below the Azure Dragon's sky island, and rarely on thundery nights in plains and forests. Immune to lightning.",
    "jei.animalfolklore.info.raiju_spawn_egg.1": "A huge weasel (about 1.4 blocks tall). Crouches 0.75 s in lightning, then rams in a line (18 + a paralysis stack + knockback); hitting a wall stuns it for 2 s. Calls storm clouds: bolts strike you and 3-5 spots around after 1.25 s (12 + paralysis). Dodges 40% of projectiles.",
    "jei.animalfolklore.info.raiju_spawn_egg.2": "After 10 seconds of fighting, lightning bursts out (radius 8, 10 + paralysis) and it becomes a wolf about 3 blocks tall: 1.3x max health, heals half. Drops: 2 Raiju Thunder Orbs (Azure Dragon Soul ingredient), 3-5 raiju tails.",
    "jei.animalfolklore.info.raiju_tail.0": "Dropped by the Raiju (mid-boss): 3-5. Ingredient of the Lesser Soul (Wood) and the storm wind sword.",
}
# ---- 백호의 중간보스를 불가사리 → 육오로 바꿈, 필방·라이주는 자리에 앉아 기다림 ----
DEL = [k for k in list(ko) if "bulgasari_iron_heart" in k] + ["message.animalfolklore.midboss.bulgasari"]
for k in DEL:
    ko.pop(k, None); en.pop(k, None)
ko.update({
    "entity.animalfolklore.luwu": "육오",
    "item.animalfolklore.luwu_spawn_egg": "육오 생성 알",
    "item.animalfolklore.luwu_tail_hair": "육오의 꼬리털",
    "tooltip.animalfolklore.luwu_tail_hair.0": "곤륜의 문지기 육오의 아홉 꼬리에서 뽑은 털. 쇠처럼 단단하다",
    "tooltip.animalfolklore.luwu_tail_hair.1": "백호의 혼 재료 (백호의 발톱 6 + 이것 2 + 네더라이트 주괴)",
    "message.animalfolklore.midboss.bifang": "화산 한가운데 제단 위에서, 외다리 새가 날개로 제단을 감싸고 앉아 있다… 필방이다. 다가가면 깨어난다.",
    "message.animalfolklore.midboss.luwu": "산신각 돌 마당에 범의 몸, 사람의 얼굴, 아홉 꼬리를 가진 문지기가 앉아 있다… 육오가 길을 막는다.",
    "message.animalfolklore.midboss.raiju": "하늘섬 위로 벼락이 떨어졌다… 입구 돌길에서 번개 짐승이 웅크리고 기다린다.",
    "message.animalfolklore.luwu.roar": "육오가 사람의 목소리로 꾸짖는다: \"이곳은 천제의 땅이다!\"",
    "jei.animalfolklore.info.luwu_spawn_egg.0": "육오: 『산해경』의 곤륜산을 맡은 신. 범의 몸에 아홉 꼬리, 사람의 얼굴에 범의 발톱. 백호의 중간보스(체력 620, 방어 18·강도 10, 몸 높이 약 3블록). 백호의 산신각 돌 마당 한가운데 앉아 있다가, 24블록 안에 들어오거나 때리면 일어나 포효한다.",
    "jei.animalfolklore.info.luwu_spawn_egg.1": "할퀴기 16 / 덮치기: 0.8초 엎드렸다 뛰어올라 덮침(반경 4, 18 + 출혈) / 아홉 꼬리 휘두르기: 꼬리를 치켜세웠다 한 바퀴(반경 7.5, 12 + 크게 밀침) / 아홉 경계: 상대 자리와 둘레 여덟 곳(체력 절반 아래 열두 곳)에 표시가 뜨고 1.5초 뒤 쇠 칼날(14 + 출혈) / 천제의 문지기: 14블록 안 나약함 6초·구속 II 2초 + 4.",
    "jei.animalfolklore.info.luwu_spawn_egg.2": "넉백 면역. 드롭: 육오의 꼬리털 2(백호의 혼 재료), 철 주괴 3~6, 뼈. 쓰러지면 마크 7일 뒤 다시 앉아 있다. 싸울 상대가 없으면 마당으로 돌아가 다시 앉는다.",
    "jei.animalfolklore.info.bulgasari_spawn_egg.0": "불가사리: 쇠를 먹고 자라는 괴물(상급 엘리트, 체력 160~240). 동굴 깊은 곳(높이 40 아래)에 드물게 나타나는 중립 몹으로, 먼저 건드리지 않으면 공격하지 않는다.",
    "jei.animalfolklore.info.bulgasari_spawn_egg.1": "맨눈에 보이는 가까운 철광석(5초에 하나, 돌로 바뀜)과 바닥에 떨어진 쇠붙이(주괴·원석·조각·블록, 버리거나 떨어뜨린 쇠 갑옷·도구)를 먹고 최대 2배까지 자란다(체력 160→240, 방어 12→18, 공격 14→21).",
    "jei.animalfolklore.info.bulgasari_spawn_egg.2": "불사의 쇠 몸: 불이 붙어 있지 않으면 체력 1에서 버틴다. 불로 태워야 쓰러뜨릴 수 있고, 불 피해는 3배. 맞으면 쇠·사슬 장비 내구도가 3배로 닳고, 쇠 무기로 때려도 3배로 닳는다(피해는 절반). 쓰러뜨리면 먹은 쇠를 1.5배의 철 원석으로 돌려준다.",
    "jei.animalfolklore.info.bulgasari_spawn_egg.3": "드롭: 철 원석 1~3개 + 먹은 쇠 x1.5, 불가사리 쇠바늘 1~2개(약탈 적용).",
    "jei.animalfolklore.info.iron_bristle.0": "불가사리(상급 엘리트)가 1~2개 떨군다 (약탈 단계마다 +0~1).",
    "jei.animalfolklore.info.raiju_spawn_egg.0": "라이주(뇌수): 뇌신이 데리고 다니며 번개와 함께 떨어지는 짐승(일본 설화). 청룡의 중간보스(체력 420, 늑대가 되면 546). 청룡의 하늘섬에 올라오면 물기둥 입구의 돌길에 웅크리고 기다리다 12블록 안에 들어오면 덤빈다. 들판·숲의 뇌우 치는 밤에도 드물게 나온다. 번개 피해에 면역.",
    "jei.animalfolklore.info.raiju_spawn_egg.1": "키 약 1블록의 족제비. 0.75초 앉아 번개를 두른 뒤 일직선으로 박치기(18 + 마비 한 겹 + 밀침), 벽에 박으면 2초 기절. 뇌운을 불러 상대와 둘레 서너 곳에 1.25초 뒤 벼락(12 + 마비). 원거리 공격을 40% 확률로 피한다.",
    "jei.animalfolklore.info.raiju_spawn_egg.2": "싸움이 10초 이어지면 번개가 터지며(반경 8, 피해 10 + 마비) 키 약 5블록의 늑대로 변신: 최대 체력 1.3배, 체력 절반 회복. 드롭: 뇌수의 번개 구슬 2(청룡의 혼 재료), 라이주의 꼬리 3~5.",
    "jei.animalfolklore.info.bifang_spawn_egg.0": "필방: 『산해경』의 외다리 불새. 학처럼 생겼고 푸른 바탕에 붉은 무늬, 흰 부리. 나타나는 곳마다 괴이한 불이 일어난다. 주작의 중간보스(체력 520, 방어 12, 키 약 7블록, 날개 폭 약 11블록). 주작의 화산 둥지 한가운데 제단을 날개로 감싸고 앉아 있다가, 다리를 건너오면(22블록) 날개를 활짝 펴고 깨어난다. 악지에도 하루 한 번쯤 나온다.",
    "jei.animalfolklore.info.bifang_spawn_egg.1": "불씨 뿌리기(떨어진 자리에 5초 불길, 0.5초마다 4 + 불), 불 날개바람(앞쪽 18블록, 0.2초마다 4 + 불), 외발 내려찍기(반경 8, 14 + 불 + 밀침, 내려앉은 1.5초가 빈틈), 괴이한 울음(24블록 안 모두 5초 불). 체력 절반 아래에선 더 잦다.",
})
en.update({
    "entity.animalfolklore.luwu": "Luwu",
    "item.animalfolklore.luwu_spawn_egg": "Luwu Spawn Egg",
    "item.animalfolklore.luwu_tail_hair": "Luwu Tail Hair",
    "tooltip.animalfolklore.luwu_tail_hair.0": "Hair from the nine tails of Luwu, gatekeeper of Kunlun. Hard as iron",
    "tooltip.animalfolklore.luwu_tail_hair.1": "White Tiger Soul ingredient (6 White Tiger Claws + 2 of these + Netherite Ingot)",
    "message.animalfolklore.midboss.bifang": "On the altar at the heart of the volcano, a one-legged bird sits with its wings wrapped around it... the Bifang. It wakes when you approach.",
    "message.animalfolklore.midboss.luwu": "A gatekeeper with a tiger's body, a human face and nine tails sits in the shrine courtyard... Luwu bars the way.",
    "message.animalfolklore.midboss.raiju": "Lightning strikes the sky island... a thunder beast crouches on the path by the entrance.",
    "message.animalfolklore.luwu.roar": "Luwu rebukes you in a human voice: \"This is the land of the Heavenly Emperor!\"",
    "jei.animalfolklore.info.luwu_spawn_egg.0": "Luwu: the god who keeps Mount Kunlun in the Classic of Mountains and Seas, with a tiger's body, nine tails, a human face and tiger claws. The White Tiger's mid-boss (620 HP, 18 armor, 10 toughness, about 3 blocks tall). It sits in the middle of the White Tiger Shrine courtyard and rises with a roar when you come within 24 blocks or strike it.",
    "jei.animalfolklore.info.luwu_spawn_egg.1": "Claws 16 / Pounce: crouches 0.8 s and leaps on you (radius 4, 18 + bleeding) / Nine-tail sweep: raises its tails and spins (radius 7.5, 12 + heavy knockback) / Nine boundaries: marks your spot and 8 around it (12 below half health); iron blades rise 1.5 s later (14 + bleeding) / Gatekeeper's rebuke: Weakness 6 s, Slowness II 2 s and 4 damage within 14 blocks.",
    "jei.animalfolklore.info.luwu_spawn_egg.2": "Immune to knockback. Drops: 2 Luwu Tail Hairs (White Tiger Soul ingredient), 3-6 iron ingots, bones. It sits there again 7 days after it falls, and returns to its seat when no one is left to fight.",
    "jei.animalfolklore.info.bulgasari_spawn_egg.0": "Bulgasari: an upper-elite beast that grows by eating iron (160-240 HP). A rare neutral mob deep in caves (below Y 40); it won't attack unless provoked.",
    "jei.animalfolklore.info.bulgasari_spawn_egg.1": "It eats exposed iron ore next to it (one every 5 seconds, turning it to stone) and iron lying on the ground, growing up to twice its size (health 160 to 240, armor 12 to 18, attack 14 to 21).",
    "jei.animalfolklore.info.bulgasari_spawn_egg.2": "Body of iron: unless it is on fire it holds on at 1 health, so only fire can finish it; fire deals triple damage. Its hits wear iron and chainmail gear 3 times faster, and iron weapons wear 3 times faster on it (for half damage). When defeated it returns 1.5 times the iron it ate as raw iron.",
    "jei.animalfolklore.info.bulgasari_spawn_egg.3": "Drops: 1-3 raw iron + 1.5 times the iron eaten, 1-2 Bulgasari Iron Bristles (Looting applies).",
    "jei.animalfolklore.info.iron_bristle.0": "Dropped by the bulgasari (upper elite): 1-2 (+0-1 per Looting level).",
    "jei.animalfolklore.info.raiju_spawn_egg.0": "Raiju: the thunder god's beast that falls with lightning (Japanese folklore). The Azure Dragon's mid-boss (420 HP, 546 as a wolf). It crouches on the path at the water-column entrance of the Azure Dragon's sky island and attacks when you come within 12 blocks. Also appears rarely on thundery nights in plains and forests. Immune to lightning.",
    "jei.animalfolklore.info.raiju_spawn_egg.1": "A weasel about 1 block tall. Crouches 0.75 s in lightning, then rams in a line (18 + a paralysis stack + knockback); hitting a wall stuns it for 2 s. Calls storm clouds: bolts strike you and 3-5 spots around after 1.25 s (12 + paralysis). Dodges 40% of projectiles.",
    "jei.animalfolklore.info.raiju_spawn_egg.2": "After 10 seconds of fighting, lightning bursts out (radius 8, 10 + paralysis) and it becomes a wolf about 5 blocks tall: 1.3x max health, heals half. Drops: 2 Raiju Thunder Orbs (Azure Dragon Soul ingredient), 3-5 raiju tails.",
    "jei.animalfolklore.info.bifang_spawn_egg.0": "Bifang: the one-legged fire bird of the Classic of Mountains and Seas, blue with red markings and a white beak; uncanny fires break out wherever it appears. The Vermilion Bird's mid-boss (520 HP, 12 armor, about 7 blocks tall, 11-block wingspan). It sits wrapped around the altar at the heart of the Vermilion volcano and spreads its wings and wakes when you cross the bridge (22 blocks). Also appears in badlands about once a day.",
    "jei.animalfolklore.info.bifang_spawn_egg.1": "Scatters embers (5 s of flames where they land, 4 + fire every 0.5 s), fans fire (18-block cone, 4 + fire every 0.2 s), one-legged stomp (radius 8, 14 + fire + knockback; 1.5 s opening after landing), uncanny cry (sets everything within 24 blocks ablaze for 5 s). More often below half health.",
})
for code, dd in (("ko_kr", ko), ("en_us", en)):
    p = os.path.join(A, "lang", f"{code}.json")
    cur = json.load(open(p, encoding="utf-8")); cur.update(dd)
    for k in DEL: cur.pop(k, None)
    wjson(p, cur)
print("midboss ok")
