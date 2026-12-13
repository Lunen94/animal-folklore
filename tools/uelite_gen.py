# 신규 상급 엘리트 7종 (우투리·백택·저승사자·미노타우로스·알르고이 코르코이·아마로크·가름): 텍스처 + 아이템 + 루트테이블 + 스폰 + 조합법 + 번역
# 실행: python3 tools/uelite_gen.py  (저장소 루트에서). UV: WHumanoidModel(UTTURI·JEOSEUNG·MINOTAUR) · QuadBeastModel(용마 층) · SerpentModel · BigDogModel.
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, wjson, save_item, outline, egg
from sea_mobs_gen import paint
from kfolk_gen import tone
from wfolk_gen import humanoid, eyes, noise, save
from kelite_gen import big_dog


def utturi():
    T = Tex(64, 64, 10001)
    skin, cloth = (230, 190, 150), (220, 210, 190)
    humanoid(T, skin, eyes((30, 20, 16), 3, (190, 100, 90)), (24, 20, 18), cloth, tone(cloth, -20), cloth, skin, (120, 90, 60), (90, 70, 50), belt=(170, 40, 40))
    paint(T, 0, 32, 4, 6, 1, lambda k, x, y, w, h: (250, 250, 240) if (x + y) % 3 else (220, 220, 230))
    paint(T, 10, 32, 2, 2, 2, lambda k, x, y, w, h: (24, 20, 18))
    BEAN, BEAN_L, BEAN_D, BACK = (196, 146, 66), (240, 204, 112), (112, 74, 34), (70, 44, 24)
    RED, RED_D = (196, 40, 40), (130, 22, 26)

    def scale(x, y):                                                    # 볶은 콩을 비늘처럼 엮은 갑옷: 엇갈린 줄마다 둥근 콩
        r = y // 2
        cx = (x + r % 2) % 2
        cy = y % 2
        return BEAN_L if (cx, cy) == (0, 0) else BEAN_D if (cx, cy) == (1, 1) else BEAN

    def armor(k, x, y, w, h):
        if k in ("top", "bottom"): return BACK
        if y == 0 and k == "north" and 2 <= x <= 6: return RED              # 목에 맨 붉은 수건
        if y == 1 and k == "north" and x in (3, 4, 5): return RED_D
        if y in (8, 9): return RED if y == 8 else RED_D                     # 붉은 허리띠
        if y == 10 and k == "north" and x in (3, 5): return RED              # 늘어진 띠 자락
        if y == 11 and k == "north" and x == 4: return RED_D
        return scale(x, y)
    paint(T, 18, 32, 9, 13, 5, armor)

    def great_wing(k, x, y, w, h):                                     # 크게 펼친 흰 날개: 아래로 깃털 끝이 갈라진다
        if k in ("north", "south"):
            fx = x if k == "north" else w - 1 - x                           # 0 이 몸 쪽
            tip = 9 + (fx % 2) * 2 - (fx // 3)                             # 깃털마다 길이가 다르다
            if y > tip: return None
            if y <= 2: return (250, 248, 240) if (fx + y) % 2 else (230, 228, 222)
            return (244, 242, 236) if fx % 2 else (210, 210, 216)
        return (230, 228, 222)
    paint(T, 0, 50, 8, 12, 1, great_wing)
    paint(T, 18, 50, 5, 2, 5, lambda k, x, y, w, h: BACK if k == "bottom" else scale(x, y + 1))   # 콩 어깨받이
    paint(T, 32, 0, 4, 12, 4, lambda k, x, y, w, h: None if y < 2 else (RED_D if y == 2 else (BEAN_D if y >= 9 else scale(x, y))))  # 팔: 콩 비늘 소매 + 검붉은 토시
    paint(T, 48, 0, 4, 12, 4, lambda k, x, y, w, h: None if k == "top" else ((50, 34, 26) if y >= 9 else (236, 232, 222) if (x + y) % 5 else (214, 208, 196)))   # 흰 바지 + 검은 행전·신
    paint(T, 46, 32, 1, 10, 2, lambda k, x, y, w, h: (236, 238, 244) if (k in ("west", "east") and x == 0) or y == 0 else (196, 200, 212))   # 환도 날
    paint(T, 52, 32, 1, 3, 1, lambda k, x, y, w, h: (90, 30, 30) if y % 2 else (60, 20, 20))   # 붉은 손잡이
    paint(T, 46, 44, 3, 1, 3, lambda k, x, y, w, h: (210, 170, 70))                           # 금빛 코등이
    save(T, "utturi")


def jeoseung():
    T = Tex(64, 64, 10002)
    skin, robe = (196, 200, 206), (20, 20, 24)
    humanoid(T, skin, eyes((10, 10, 12), 3, (70, 40, 60)), (14, 14, 16), robe, tone(robe, 10), robe, skin, robe, (10, 10, 12))
    paint(T, 0, 32, 12, 1, 12, lambda k, x, y, w, h: (16, 16, 18) if (x + y) % 4 else (40, 40, 46))
    paint(T, 48, 32, 4, 3, 4, lambda k, x, y, w, h: (16, 16, 18))
    paint(T, 0, 48, 9, 10, 5, lambda k, x, y, w, h: noise(robe, x, y, 4, 14))
    save(T, "jeoseung_saja")


def minotaur():
    T = Tex(64, 64, 10003)
    hide, skin = (80, 56, 40), (150, 110, 80)
    def face(x, y):                                                     # 성난 황소 눈: 흰자에 핏발 선 붉은 눈동자, 짙은 눈두덩
        if y == 2 and x in (0, 1, 2, 5, 6, 7): return (40, 26, 20)
        if y == 3 and x in (0, 7): return (236, 226, 210)
        if y == 3 and x in (1, 6): return (255, 70, 40)
        if y == 3 and x in (2, 5): return (20, 12, 10)
        if y == 4 and x in (1, 2, 5, 6): return (120, 40, 30)
        return None
    humanoid(T, hide, face, None, skin, tone(skin, -16), skin, skin, hide, (40, 30, 24))
    paint(T, 0, 32, 6, 2, 2, lambda k, x, y, w, h: (230, 220, 190) if x > 2 else (200, 190, 160))
    paint(T, 16, 32, 4, 3, 2, lambda k, x, y, w, h: (60, 40, 34) if (k == "north" and y == 1 and x in (0, 3)) else (110, 80, 66))
    paint(T, 28, 32, 9, 4, 5, lambda k, x, y, w, h: noise((120, 30, 30), x, y))
    save(T, "minotaur")


def baekdaek():
    """백택 (QuadBeastModel 용마꼴 128x64): 흰 털, 금빛 갈기·뿔·꼬리, 옆구리마다 또렷한 눈 셋, 이마에 셋째 눈. 안장은 없다."""
    from pattern_lib import soft
    T = Tex(128, 64, 10004)
    white, gold = (238, 236, 228), (222, 182, 72)
    LID, SCLERA, IRIS, PUPIL = (60, 44, 40), (252, 250, 242), (70, 130, 200), (16, 14, 20)
    def eye_px(x, y, cx, cy):
        """가로로 긴 아몬드 눈 (폭 7, 높이 4): 눈꺼풀 테, 흰자, 푸른 눈동자, 세로로 긴 검은 동공. (cx, cy)는 왼쪽 위."""
        dx, dy = x - cx, y - cy
        if not (0 <= dx <= 6 and 0 <= dy <= 3): return None
        if dy in (0, 3): return LID if 1 <= dx <= 5 else None
        if dx in (0, 6): return LID
        if dx == 3: return PUPIL
        if dx in (2, 4): return IRIS
        return SCLERA
    body_eyes = ((1, 1), (7, 5), (13, 1))                                  # 옆구리 눈 셋 (면 안 좌표)
    def body(k, x, y, w, h):
        if k in ("west", "east"):
            for cx, cy in body_eyes:
                c = eye_px(x, y, cx, cy)
                if c: return c
        if k == "bottom": return soft(tone(white, -10), x, y, 4)
        return soft(white, x, y, 4, 4.0, 10005)
    paint(T, 0, 0, 10, 10, 20, body)
    paint(T, 0, 30, 6, 10, 6, lambda k, x, y, w, h: soft(white, x, y, 4, 4.0, 10006))
    paint(T, 12, 46, 2, 10, 6, lambda k, x, y, w, h: soft(gold, x, y, 8, 2.0, 10007))           # 갈기
    def head(k, x, y, w, h):
        if k == "west" and y == 1 and x in (5, 6, 7): return IRIS if x == 6 else LID      # 두 눈 (서쪽 면은 오른쪽이 앞)
        if k == "east" and y == 1 and x in (2, 3, 4): return IRIS if x == 3 else LID      # (동쪽 면은 왼쪽이 앞)
        if k == "top" and 3 <= y <= 5:                                     # 이마의 셋째 눈 (세로로 선 눈)
            if x in (2, 3) and y == 4: return PUPIL if x == 2 else IRIS
            if x in (2, 3) and y in (3, 5): return LID
            if x in (1, 4) and y == 4: return LID
        return soft(white, x, y, 4, 3.0, 10008)
    paint(T, 24, 30, 6, 6, 10, head)
    paint(T, 28, 46, 1, 4, 1, lambda k, x, y, w, h: gold)
    paint(T, 32, 46, 3, 1, 1, lambda k, x, y, w, h: gold)
    paint(T, 0, 46, 3, 12, 3, lambda k, x, y, w, h: soft(gold, x, y, 8, 2.0, 10009))            # 꼬리
    paint(T, 64, 0, 4, 11, 4, lambda k, x, y, w, h: (90, 80, 70) if y >= 9 else soft(white, x, y, 4, 3.0, 10010))
    save(T, "baekdaek")


def death_worm():
    T = Tex(64, 64, 10005)
    red, red_d = (170, 40, 40), (120, 24, 30)
    def body(k, x, y, w, h):
        if k == "bottom": return (210, 120, 110)
        return red if (x + y * 2) % 4 else red_d
    def head(k, x, y, w, h):
        if k == "north" and 1 <= y <= 3 and 1 <= x <= 5: return (40, 10, 10) if (x + y) % 2 else (240, 220, 200)   # 이빨 둘린 입
        return body(k, x, y, w, h)
    paint(T, 0, 0, 7, 5, 7, head)
    paint(T, 28, 0, 1, 1, 3, lambda k, x, y, w, h: (220, 220, 80))
    paint(T, 0, 12, 6, 6, 6, body)
    paint(T, 24, 12, 3, 3, 6, body)
    save(T, "olgoi_khorkhoi")
    from serpent_skins import paint_skin; paint_skin("olgoi_khorkhoi")   # 무늬는 serpent_skins.py


def items():
    def blob(seed, fn, oc=(30, 30, 36)):
        T = Tex(16, 16, seed)
        for x in range(16):
            for y in range(16):
                c = fn(x, y)
                if c: T.px(x, y, c, 4)
        outline(T, oc)
        return T.img
    beans = [(5, 6), (9, 5), (7, 9), (11, 9), (4, 11), (9, 12)]
    save_item("roasted_beans", blob(10101, lambda x, y: next(((150, 100, 50) if (x + y) % 2 else (110, 70, 36)) for _ in [0]) if any(math.hypot(x - bx, y - by) < 1.8 for bx, by in beans) else None))
    def book(x, y):
        if 2 <= x <= 13 and 1 <= y <= 14:
            if x == 2: return (180, 150, 60)
            if 5 <= x <= 10 and 5 <= y <= 9: return (236, 234, 226) if (x + y) % 3 else (60, 120, 200)
            return (40, 90, 70)
        return None
    save_item("baekdaek_bestiary", blob(10102, book))
    save_item("saja_register", blob(10103, lambda x, y: ((230, 220, 190) if not (y % 3 == 0 and 4 <= x <= 11) else (30, 26, 24)) if 3 <= x <= 12 and 2 <= y <= 13 else None))
    save_item("minotaur_horn", blob(10104, lambda x, y: ((230, 220, 190) if y < 8 else (180, 160, 120)) if abs(x - (4 + (14 - y) * 0.6)) < 1.6 - y * 0.06 and 1 <= y <= 14 else None))
    save_item("olgoi_khorkhoi_hide", blob(10105, lambda x, y: ((170, 40, 40) if (x + y * 2) % 4 else (120, 24, 30)) if 2 <= x <= 13 and 3 <= y <= 12 else None))
    save_item("amarok_fur", blob(10106, lambda x, y: ((210, 214, 220) if (x + y) % 3 else (150, 156, 166)) if abs(x - (7.5 + 2 * math.sin(y * 0.7))) < 3 and 2 <= y <= 13 else None))
    save_item("garm_collar", blob(10107, lambda x, y: ((140, 20, 20) if (x + y) % 3 else (90, 10, 10)) if abs(math.hypot(x - 7.5, y - 7.5) - 5) < 1.3 else ((200, 200, 210) if math.hypot(x - 7.5, y - 13) < 1.3 else None)))
    for name, base, dark, spot in (("utturi", (220, 210, 190), (150, 100, 50), (250, 250, 240)), ("baekdaek", (236, 234, 226), (220, 180, 70), (60, 120, 200)),
                                   ("jeoseung_saja", (20, 20, 24), (196, 200, 206), (90, 20, 20)), ("minotaur", (80, 56, 40), (150, 110, 80), (230, 220, 190)),
                                   ("olgoi_khorkhoi", (170, 40, 40), (120, 24, 30), (220, 220, 80)), ("amarok", (190, 196, 206), (120, 126, 136), (240, 200, 60)),
                                   ("garm", (40, 38, 42), (138, 14, 18), (255, 206, 72))):
        save_item(f"{name}_spawn_egg", egg(name, base, dark, spot))


# ------------------------------------------------------------------ 가름 (GarmModel 64x64)
def garm():
    """굶주린 가슴을 선혈로 물들인 검은 잿빛 늑대: 갈비뼈가 비치는 홀쭉한 몸, 피 젖은 가슴·목·턱·앞다리,
    번뜩이는 호박빛 눈, 붉은 목줄에 끊어진 쇠사슬."""
    from pattern_lib import soft, vnoise, tone as pt
    T = Tex(64, 64, 10007)
    ash, dark, light = (64, 62, 64), (34, 32, 35), (108, 104, 102)
    fresh, dried = (138, 14, 18), (82, 12, 16)
    def fur(c, x, y, s, k=None):
        col = soft(c, x, y, 7, 3.0, s)
        if k == "top": col = pt(col, -10)
        if vnoise(x, y * 0.4, 1.5, s + 1) > 0.78: col = pt(col, 18)           # 잿빛 털끝
        return col
    def blood(x, y, s, wet=0.55):
        return fresh if vnoise(x, y, 2.0, s) < wet else dried
    def drip(x, y, start, s):
        """start 줄부터 아래로 흘러내린 핏줄기 (기둥마다 길이가 다름)."""
        length = 2 + int(vnoise(x, 0, 1.0, s) * 5)
        return start <= y <= start + length
    # 가슴: 앞은 피범벅, 옆은 갈비뼈
    def chest(k, x, y, w, h):
        if k == "north":
            if y >= 1 or (y == 0 and x in (2, 3, 4)): return blood(x, y, 11) if y < 7 or drip(x, y, 0, 12) else fur(dark, x, y, 13)
        if k == "bottom": return blood(x, y, 14, 0.4) if y < 4 else fur(dark, x, y, 15)
        if k in ("west", "east"):
            front = (x <= 2) if k == "west" else (x >= w - 3)
            if front and 3 <= y <= 7: return blood(x, y, 16, 0.3)
            if 3 <= y <= 6 and x % 3 == 1 and vnoise(x, y, 2.0, 17) > 0.35: return pt(ash, 9)   # 가죽 밑으로 살짝 비치는 갈비뼈 (줄무늬처럼 보이지 않게 드문드문)
            if y >= 8: return fur(dark, x, y, 18)
        return fur(ash, x, y, 19, k)
    paint(T, 0, 0, 7, 9, 8, chest)
    def waist(k, x, y, w, h):
        if k == "bottom": return fur(light, x, y, 20)
        if k in ("west", "east") and 1 <= y <= 3 and ((x == w - 3) if k == "west" else (x == 2)): return (104, 100, 98)   # 튀어나온 엉덩뼈
        return fur(pt(ash, -6), x, y, 21, k)
    paint(T, 30, 0, 5, 5, 9, waist)
    paint(T, 58, 0, 1, 3, 2, lambda k, x, y, w, h: light if y == 0 else fur(dark, x, y, 22))           # 곤두선 털 (끝이 잿빛)
    def neck(k, x, y, w, h):
        if k in ("bottom", "north") or (k in ("west", "east") and y >= 3): return blood(x, y, 23, 0.5)
        return fur(ash, x, y, 24, k)
    paint(T, 0, 17, 5, 5, 5, neck)
    paint(T, 26, 28, 6, 6, 2, lambda k, x, y, w, h: (150, 150, 158) if (k == "north" and x % 3 == 1 and y % 3 == 1) else soft((112, 20, 22), x, y, 6, 2.0, 25))   # 붉은 목줄과 쇠징
    paint(T, 42, 25, 1, 2, 1, lambda k, x, y, w, h: (128, 128, 136) if y == 0 else (82, 82, 90))        # 쇠사슬 고리
    def head(k, x, y, w, h):
        if k == "north":
            if y == 2 and x in (0, 1, 4, 5): return (255, 206, 72) if x in (1, 4) else (200, 140, 40)   # 번뜩이는 호박빛 눈
            if y == 1 and x in (0, 1, 4, 5): return (18, 16, 18)                                       # 찌푸린 눈두덩
            if y >= 4: return blood(x, y, 26, 0.35)
        return fur(ash, x, y, 27, k)
    paint(T, 20, 17, 6, 6, 5, head)
    def snout(k, x, y, w, h):
        if k == "north":
            if y == 0 and x in (1, 2): return (14, 12, 14)                                             # 코
            return blood(x, y, 28, 0.45) if y == 2 else fur(dark, x, y, 29)
        if k == "bottom": return blood(x, y, 30, 0.6)
        if k in ("west", "east"): return (40, 10, 12) if y == 2 else fur(dark, x, y, 31)               # 피 묻은 입술
        return fur(pt(ash, -8), x, y, 32, k)
    paint(T, 42, 17, 4, 3, 5, snout)
    def jaw(k, x, y, w, h):
        if k == "top": return (92, 22, 26)                                                             # 입 안
        return blood(x, y, 33, 0.6)
    paint(T, 0, 27, 3, 2, 5, jaw)
    paint(T, 16, 27, 1, 2, 1, lambda k, x, y, w, h: fresh if (y == h - 1 and k != "top") else (232, 222, 198))   # 송곳니 (끝에 피)
    paint(T, 20, 28, 2, 3, 1, lambda k, x, y, w, h: (52, 30, 32) if k == "north" and y >= 1 and x == 0 else fur(dark, x, y, 34))
    def fleg(k, x, y, w, h):
        if y < 6 and k != "bottom": return blood(x, y, 35, 0.35) if y < 3 or drip(x, y, 3, 36) else fur(dark, x, y, 37)
        return fur(dark, x, y, 38, k)
    paint(T, 0, 34, 2, 11, 2, fleg)
    paint(T, 8, 34, 2, 14, 2, lambda k, x, y, w, h: fur(dark, x, y, 39, k))
    paint(T, 16, 34, 3, 2, 3, lambda k, x, y, w, h: (dried if (k == "top" and x % 2 == 0) else pt(dark, -8)))   # 발
    paint(T, 36, 34, 3, 5, 4, lambda k, x, y, w, h: fur(ash, x, y, 40, k))
    paint(T, 28, 34, 2, 10, 2, lambda k, x, y, w, h: (None if (y == h - 1 and x == 0 and k != "top") else (fur(light, x, y, 41) if y >= h - 3 else fur(dark, x, y, 42, k))))   # 가는 꼬리, 잿빛 끝
    save(T, "garm")


# ------------------------------------------------------------------ 아마로크 (AmarokModel 64x64)
def amarok():
    """이누이트의 거대한 늑대: 눈빛 같은 흰 잿빛 털에, 얼굴에는 가면처럼 그린 문양 (검정 테두리, 붉은빛·청록빛)."""
    from pattern_lib import soft, vnoise, tone as pt, shade
    T = Tex(64, 64, 10006)
    fur, back, belly = (212, 216, 222), (170, 176, 188), (238, 240, 244)
    K, R, G, I, W = (26, 24, 30), (176, 50, 46), (58, 146, 148), (186, 230, 248), (244, 242, 234)
    def f(c, x, y, k, h, s):
        col = shade(c, belly, k, y, h, s, x, 6) if k else c
        return pt(col, (vnoise(x, y * 0.4, 1.6, s) - 0.5) * 16)                # 결 따라 흐르는 긴 털
    body = lambda k, x, y, w, h: f(back if k == "top" else fur, x, y, k, h, 1)
    paint(T, 0, 0, 8, 9, 8, body)
    paint(T, 32, 0, 7, 7, 9, lambda k, x, y, w, h: f(back if k == "top" else fur, x, y, k, h, 2))
    paint(T, 0, 17, 9, 10, 3, lambda k, x, y, w, h: f(belly if k == "north" else fur, x, y, None, h, 3))     # 갈기털
    paint(T, 24, 17, 6, 6, 5, lambda k, x, y, w, h: f(fur, x, y, k, h, 4))
    FACE = ["KRRRRRK",
            "KKKRKKK",
            "KIKGKIK",
            "KKKGKKK",
            "R.....R",
            "R.....R",
            "......."]
    SIDE = ["KKKKK",
            ".KRK.",
            "KRGRK",
            ".KRK.",
            "..K..",
            "RRRRR",
            "KKKKK"]
    def head(k, x, y, w, h):
        if k == "north":
            c = FACE[y][x]
            if c != ".": return {"K": K, "R": R, "G": G, "I": I}[c]
        if k in ("west", "east"):                                                             # 볼에 그린 눈 모양 문양 (좌우 대칭)
            c = SIDE[y][x]
            if c != ".": return {"K": K, "R": R, "G": G}[c]
        if k == "top" and abs(x - 3) <= 2: return (R, K, G)[abs(x - 3)]                      # 이마를 지나 귀 사이로 뻗은 문양 줄 (가운데 붉은 줄, 검정 테, 청록)
        return f(back if k == "top" else fur, x, y, k, h, 5)
    paint(T, 0, 30, 7, 7, 5, head)
    def snout(k, x, y, w, h):
        if k == "north":
            if y == 0: return K if x in (1, 2) else G                                      # 코
            if y == 1: return R
            if y == 2: return W if x % 2 == 0 else K                                     # 드러낸 이빨 문양
            return R                                                                     # 붉은 입술
        if k == "top": return K if x in (0, w - 1) else (R if y % 2 == 0 else K)            # 콧등을 가로지르는 붉은·검정 줄
        if k in ("west", "east"):
            if y == 0: return K
            if y == 2: return W if x % 2 == 0 else K
            if y == 3: return R
            return G if x >= w // 2 else f(fur, x, y, k, h, 6)
        return f(belly, x, y, None, h, 6)
    paint(T, 24, 30, 4, 4, 5, snout)
    paint(T, 42, 30, 3, 4, 1, lambda k, x, y, w, h: (R if (k == "north" and x == 1 and y >= 1) else K if k == "north" else f(back, x, y, k, h, 7)))   # 귀 (안쪽 붉은 문양)
    leg = lambda k, x, y, w, h: f(belly if y >= h - 3 else fur, x, y, k, h, 8)
    paint(T, 0, 42, 3, 11, 3, leg)
    paint(T, 12, 42, 3, 11, 3, leg)
    paint(T, 24, 42, 4, 6, 5, lambda k, x, y, w, h: f(fur, x, y, k, h, 9))
    paint(T, 42, 42, 4, 11, 4, lambda k, x, y, w, h: f(belly if y >= h - 3 else fur, x, y, k, h, 10))
    save(T, "amarok")


def data():
    def drop(item, lo, hi, loot_lo=0, loot_hi=1):
        return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": loot_lo, "max": loot_hi}}]}]}
    def loot(name, pools):
        wjson(os.path.join(D, "loot_table", "entities", f"{name}.json"), {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{name}"})
    loot("utturi", [])
    loot("baekdaek", [])
    loot("jeoseung_saja", [drop(f"{NS}:saja_register", 1, 2), drop("minecraft:soul_torch", 1, 3)])
    loot("minotaur", [drop(f"{NS}:minotaur_horn", 1, 2), drop("minecraft:leather", 2, 5)])
    loot("olgoi_khorkhoi", [drop(f"{NS}:olgoi_khorkhoi_hide", 1, 2), drop("minecraft:redstone", 2, 6)])
    loot("amarok", [drop(f"{NS}:amarok_fur", 1, 3), drop("minecraft:bone", 2, 4)])
    loot("garm", [drop(f"{NS}:garm_collar", 1, 1), drop("minecraft:bone", 2, 4)])
    def spawn(mob, biomes, w, lo=1, hi=1):
        wjson(os.path.join(D, "neoforge", "biome_modifier", f"add_{mob}_spawns.json"), {
            "type": "neoforge:add_spawns", "biomes": biomes, "spawners": {"type": f"{NS}:{mob}", "weight": w, "minCount": lo, "maxCount": hi}})
    b = lambda *names: [f"minecraft:{n}" for n in names]
    spawn("utturi", b("river", "plains", "meadow"), 1)          # 나오는 곳은 사용자 결정 전 (억새풀·탯줄 일화와 엮을 예정)
    spawn("baekdaek", b("meadow", "stony_peaks", "plains", "cherry_grove"), 1)
    spawn("jeoseung_saja", b("plains", "dark_forest", "taiga", "forest"), 1)
    spawn("minotaur", b("badlands", "eroded_badlands", "savanna_plateau", "windswept_savanna"), 1)
    spawn("olgoi_khorkhoi", b("desert"), 2)
    spawn("amarok", b("snowy_plains", "snowy_taiga", "ice_spikes", "grove", "frozen_peaks"), 2)
    spawn("garm", ["minecraft:soul_sand_valley"], 2)
    for name, data_ in (("roasted_beans_from_cocoa", {"type": "minecraft:smelting", "category": "food", "cookingtime": 200, "experience": 0.2,
                                                       "ingredient": "minecraft:cocoa_beans", "result": {"id": f"{NS}:roasted_beans", "count": 1}}),
                        # 단단한 완두 → (화로·훈연기·모닥불) 삶은 완두콩 → 한 번 더 구우면 구운 콩 (모닥불에 완두 하나로 두 결과가 겹치던 것 정리)
                        ("roasted_beans_from_boiled_peas", {"type": "minecraft:campfire_cooking", "category": "food", "cookingtime": 300, "experience": 0.2,
                                                             "ingredient": f"{NS}:boiled_peas", "result": {"id": f"{NS}:roasted_beans", "count": 1}}),
                        ("roasted_beans_from_boiled_peas_smelting", {"type": "minecraft:smelting", "category": "food", "cookingtime": 200, "experience": 0.2,
                                                                      "ingredient": f"{NS}:boiled_peas", "result": {"id": f"{NS}:roasted_beans", "count": 1}}),
                        ("roasted_beans_from_boiled_peas_smoking", {"type": "minecraft:smoking", "category": "food", "cookingtime": 100, "experience": 0.2,
                                                                     "ingredient": f"{NS}:boiled_peas", "result": {"id": f"{NS}:roasted_beans", "count": 1}})):
        wjson(os.path.join(D, "recipe", f"{name}.json"), data_)


LANG = {
    "entity.animalfolklore.utturi": ("우투리", "Utturi"),
    "entity.animalfolklore.baekdaek": ("백택", "Baize"),
    "entity.animalfolklore.jeoseung_saja": ("저승사자", "Jeoseung Saja"),
    "entity.animalfolklore.minotaur": ("미노타우로스", "Minotaur"),
    "entity.animalfolklore.olgoi_khorkhoi": ("알르고이 코르코이", "Olgoi-khorkhoi"),
    "entity.animalfolklore.amarok": ("아마로크", "Amarok"),
    "entity.animalfolklore.garm": ("가름", "Garmr"),
    "item.animalfolklore.roasted_beans": ("구운 콩", "Roasted Beans"),
    "tooltip.animalfolklore.roasted_beans.0": ("우투리를 길들이고, 100개를 먹이면 콩 갑옷을 지어 완전체로 만든다", "Tames Utturi; feed 100 to build his bean armor"),
    "tooltip.animalfolklore.roasted_beans.1": ("웅크려 주면 한꺼번에 먹인다. 코코아 콩을 굽거나 삶은 완두콩을 한 번 더 굽는다", "Sneak to feed many at once. Smelt cocoa beans or cook boiled peas once more"),
    "item.animalfolklore.baekdaek_bestiary": ("백택의 도감", "Baize's Bestiary"),
    "tooltip.animalfolklore.baekdaek_bestiary.0": ("드러난 몹: %s", "Revealed: %s"),
    "tooltip.animalfolklore.baekdaek_bestiary.1": ("가방에 넣고 다니면 본 몹이 기록된다. 못 본 몹도 사는 곳은 적혀 있다. 쓰면 한 장씩 넘긴다(웅크리면 처음으로)", "Records creatures you see while carried. Habitats are listed even for unseen ones. Use to turn pages (sneak to go back to the start)"),
    "item.animalfolklore.saja_register": ("사자 명부 조각", "Reaper's Register Scrap"),
    "tooltip.animalfolklore.saja_register.0": ("저승 명부에서 찢겨 나온 조각. 이름 몇 개가 지워져 있다", "A torn page of the underworld register. A few names are erased"),
    "item.animalfolklore.minotaur_horn": ("미노타우로스의 뿔", "Minotaur Horn"),
    "tooltip.animalfolklore.minotaur_horn.0": ("미궁의 벽을 수없이 들이받은 단단한 뿔", "A horn hardened by ramming the labyrinth walls"),
    "item.animalfolklore.olgoi_khorkhoi_hide": ("붉은 벌레 가죽", "Red Worm Hide"),
    "tooltip.animalfolklore.olgoi_khorkhoi_hide.0": ("모래와 열을 견디는 핏빛 가죽. 만지면 찌릿하다", "Blood-red hide that resists sand and heat. It tingles to the touch"),
    "item.animalfolklore.amarok_fur": ("아마로크의 두터운 털", "Amarok's Thick Fur"),
    "tooltip.animalfolklore.amarok_fur.0": ("한겨울 바람도 뚫지 못하는 두툼한 털", "Fur too thick for the midwinter wind"),
    "item.animalfolklore.garm_collar": ("가름의 핏빛 목줄", "Garmr's Blood Collar"),
    "tooltip.animalfolklore.garm_collar.0": ("헬의 문을 지키던 개의 목줄. 늘 축축하다", "The collar of Hel's gate-hound. Always damp"),
    "message.animalfolklore.utturi.tamed": ("우투리가 콩을 받아먹고 곁에 선다", "Utturi eats the beans and stands at your side"),
    "message.animalfolklore.utturi.beans": ("콩 갑옷: %s / %s", "Bean armor: %s / %s"),
    "message.animalfolklore.utturi.full": ("콩 갑옷이 다 지어졌다! 우투리가 장수의 모습이 된다", "The bean armor is complete! Utturi becomes a full general"),
    "message.animalfolklore.baekdaek.gift": ("백택이 두툼한 도감 한 권을 건넨다", "The baize hands you a thick bestiary"),
    "message.animalfolklore.baekdaek.again": ("백택이 이미 도감을 주었다는 듯 고개를 끄덕인다", "The baize nods; it has already given you its book"),
    "message.animalfolklore.bestiary.head": ("— 백택의 도감 (%s / %s) %s/%s쪽 —", "— Baize's Bestiary (%s / %s) page %s/%s —"),
    "message.animalfolklore.bestiary.new": ("도감에 새로 적혔다: %s", "New bestiary entry: %s"),
    "message.animalfolklore.saja.marked": ("저승사자가 명부에서 네 이름을 찾았다…", "The reaper has found your name in the register..."),
    "message.animalfolklore.amarok.alone": ("혼자인 너를 아마로크가 몰아붙인다!", "The amarok presses you, alone as you are!"),
}
for _n, _ko, _en in (("utturi", "우투리", "Utturi"), ("baekdaek", "백택", "Baize"), ("jeoseung_saja", "저승사자", "Jeoseung Saja"),
                     ("minotaur", "미노타우로스", "Minotaur"), ("olgoi_khorkhoi", "알르고이 코르코이", "Olgoi-khorkhoi"),
                     ("amarok", "아마로크", "Amarok"), ("garm", "가름", "Garmr")):
    LANG[f"item.animalfolklore.{_n}_spawn_egg"] = (f"{_ko} 생성 알", f"{_en} Spawn Egg")


def lang():
    for code, i in (("ko_kr", 0), ("en_us", 1)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update({k: v[i] for k, v in LANG.items()})
        wjson(p, cur)


if __name__ == "__main__":
    utturi(); jeoseung(); minotaur(); baekdaek(); death_worm()
    amarok()
    garm()
    items(); data(); lang()
