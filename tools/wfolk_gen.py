# 세계 설화 일반급 15종 (신규 구상 2묶음): 텍스처 + 아이템 + 루트테이블 + 스폰 + 조합법 + 번역
# 실행: python3 tools/wfolk_gen.py  (저장소 루트에서). UV는 wfolk/client/*Model.java 와 같아야 한다.
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, mix, wjson, save_item, outline, egg
from sea_mobs_gen import paint
from kfolk_gen import tone


def save(T, name):
    T.img.save(os.path.join(A, "textures", "entity", f"{name}.png"))


def noise(c, x, y, k=5, d=-14):
    return c   # 사선 줄무늬 없앰 (예전: (x * 3 + y * 7) % k 마다 어둡게)


def humanoid(T, skin, face, hair, top, top_d, sleeve, hand, pants, foot, hair_top=True, belt=None):
    """기본 사람꼴 (머리 8, 몸 8x12x4, 팔다리 4x12x4). face(x, y) -> 색 또는 None."""
    def head(k, x, y, w, h):
        if k == "north":
            c = face(x, y)
            if c: return c
            if hair and y < 2: return hair
            return noise(skin, x, y)
        if k == "bottom": return skin
        if hair and (k == "top" or y < 5 or k == "south"): return noise(hair, x, y, 4, -18)
        return noise(skin, x, y)
    paint(T, 0, 0, 8, 8, 8, head)
    def body(k, x, y, w, h):
        if belt and y == 7 and k not in ("top", "bottom"): return belt
        return noise(top if y < 9 else top_d, x, y)
    paint(T, 16, 16, 8, 12, 4, body)
    paint(T, 40, 16, 4, 12, 4, lambda k, x, y, w, h: hand if (y >= 10 or k == "bottom") else noise(sleeve, x, y))
    paint(T, 0, 16, 4, 12, 4, lambda k, x, y, w, h: foot if (y >= 10 or k == "bottom") else noise(pants, x, y))


def eyes(col, row=3, mouth=None, extra=None):
    def f(x, y):
        if extra:
            c = extra(x, y)
            if c: return c
        if y == row and x in (2, 5): return col
        if y == row and x in (1, 6): return (236, 236, 228)
        if mouth and y == 6 and x in (3, 4): return mouth
        return None
    return f


# ------------------------------------------------------------------ 스나카케바바
def sunakake():
    T = Tex(64, 64, 9301)
    skin, kimono, kimono_d = (196, 168, 140), (104, 92, 112), (76, 66, 84)
    humanoid(T, skin, eyes((30, 24, 20), 3, (110, 60, 60), lambda x, y: (150, 120, 100) if y == 4 and x in (1, 6) else None),
             (206, 204, 200), kimono, kimono_d, kimono, skin, kimono_d, (90, 70, 50))
    paint(T, 32, 0, 4, 3, 4, lambda k, x, y, w, h: noise((206, 204, 200), x, y))
    paint(T, 0, 32, 9, 12, 5, lambda k, x, y, w, h: (200, 170, 90) if y == 0 else noise(kimono_d if (x // 2) % 2 else kimono, x, y))
    save(T, "sunakake_baba")


# ------------------------------------------------------------------ 키키모라
def kikimora():
    T = Tex(64, 64, 9302)
    skin, dress, dress_d = (176, 170, 150), (96, 104, 80), (72, 80, 60)
    humanoid(T, skin, eyes((200, 120, 20), 3), (44, 40, 36), dress, dress_d, dress, (150, 140, 120), dress_d, (70, 60, 50))
    paint(T, 32, 0, 2, 2, 3, lambda k, x, y, w, h: (214, 170, 60) if k != "bottom" else (180, 130, 40))
    paint(T, 42, 0, 1, 3, 4, lambda k, x, y, w, h: (190, 40, 40))
    paint(T, 0, 32, 9, 12, 5, lambda k, x, y, w, h: (160, 150, 120) if (x * 5 + y * 3) % 11 == 0 else noise(dress_d if y > 8 else dress, x, y))
    save(T, "kikimora")


# ------------------------------------------------------------------ 우피르
def upir():
    T = Tex(64, 64, 9303)
    skin, coat, coat_d = (180, 176, 186), (40, 30, 40), (26, 20, 28)
    def face(x, y):
        if y == 3 and x in (2, 5): return (210, 30, 30)
        if y == 6 and x in (2, 5): return (240, 240, 236)                          # 송곳니
        if y == 6 and x in (3, 4): return (110, 20, 30)
        return None
    humanoid(T, skin, face, (20, 18, 22), coat, coat_d, coat, (150, 140, 160), coat_d, (20, 16, 18), belt=(120, 20, 30))
    def wing(k, x, y, w, h):
        if k in ("north", "south"):
            if y == 0 or x % 4 == 0: return (36, 26, 30)                           # 날개 뼈
            if y >= h - 2 and x % 4 in (1, 2) and y == h - 1: return None           # 들쭉날쭉한 끝
            return (72, 52, 60)
        return (36, 26, 30)
    paint(T, 32, 32, 12, 10, 1, wing)
    save(T, "upir")


# ------------------------------------------------------------------ 코볼트
def kobold():
    T = Tex(64, 64, 9304)
    skin, tunic = (120, 130, 110), (90, 70, 50)
    humanoid(T, skin, eyes((250, 200, 60), 4, (60, 40, 30)), None, tunic, tone(tunic, -20), tunic, skin, (70, 60, 50), (50, 40, 30), belt=(40, 30, 20))
    paint(T, 0, 32, 9, 3, 9, lambda k, x, y, w, h: noise((150, 40, 36), x, y))
    paint(T, 36, 32, 4, 3, 4, lambda k, x, y, w, h: noise((150, 40, 36), x, y))
    paint(T, 52, 32, 1, 10, 1, lambda k, x, y, w, h: (120, 90, 50))
    paint(T, 36, 40, 6, 1, 1, lambda k, x, y, w, h: (150, 150, 160) if x not in (0, 5) else (110, 110, 120))
    save(T, "kobold")


# ------------------------------------------------------------------ 브라우니
def brownie():
    T = Tex(64, 64, 9305)
    skin, cloth = (200, 160, 120), (120, 82, 48)
    humanoid(T, skin, eyes((40, 30, 20), 3, None, lambda x, y: (210, 130, 110) if y == 4 and x in (1, 6) else None),
             (100, 70, 40), cloth, tone(cloth, -20), cloth, skin, tone(cloth, -30), (70, 50, 30), belt=(60, 40, 24))
    paint(T, 0, 32, 9, 3, 9, lambda k, x, y, w, h: noise((100, 70, 40), x, y, 3, -20))
    paint(T, 36, 32, 6, 4, 1, lambda k, x, y, w, h: noise((110, 78, 46), x, y, 3, -16))
    save(T, "brownie")


# ------------------------------------------------------------------ 레프러콘
def leprechaun():
    T = Tex(64, 64, 9306)
    skin, green = (220, 176, 140), (40, 120, 60)
    humanoid(T, skin, eyes((40, 90, 40), 3), (200, 90, 40), green, tone(green, -20), green, skin, (40, 80, 40), (40, 30, 20), belt=(40, 30, 20))
    def belt_buckle(k, x, y, w, h):
        return (230, 190, 50) if k == "north" and y == 7 and x in (3, 4) else None
    paint(T, 16, 16, 8, 12, 4, belt_buckle)
    paint(T, 0, 32, 10, 1, 10, lambda k, x, y, w, h: noise((30, 90, 40), x, y))
    paint(T, 40, 32, 6, 5, 6, lambda k, x, y, w, h: ((20, 20, 20) if y == 4 else ((230, 190, 50) if (k == "north" and y == 4 and x in (2, 3)) else noise((30, 100, 44), x, y))))
    paint(T, 0, 44, 8, 4, 1, lambda k, x, y, w, h: noise((200, 90, 40), x, y, 3, -20))
    save(T, "leprechaun")


# ------------------------------------------------------------------ 사시 페레레
def saci():
    T = Tex(64, 64, 9307)
    skin = (96, 64, 44)
    humanoid(T, skin, eyes((250, 230, 200), 3, (200, 60, 50)), (30, 20, 16), skin, tone(skin, -10), skin, skin, (200, 190, 170), skin)
    paint(T, 16, 16, 8, 12, 4, lambda k, x, y, w, h: (200, 190, 170) if y >= 9 else None)   # 짧은 바지
    paint(T, 0, 32, 9, 3, 9, lambda k, x, y, w, h: noise((200, 30, 36), x, y))
    paint(T, 36, 32, 3, 3, 3, lambda k, x, y, w, h: noise((200, 30, 36), x, y))
    save(T, "saci")


# ------------------------------------------------------------------ 코로폭쿠루
def korpokkur():
    T = Tex(64, 64, 9308)
    skin, attus = (210, 170, 130), (70, 80, 110)
    def pattern(k, x, y, w, h):
        if k == "north" and (y in (2, 3) or x in (3, 4)) and y < 9: return (230, 230, 220)   # 아이누 무늬
        return None
    humanoid(T, skin, eyes((30, 20, 16), 3, (150, 80, 70)), (30, 24, 20), attus, tone(attus, -16), attus, skin, attus, (90, 70, 50))
    paint(T, 16, 16, 8, 12, 4, pattern)
    paint(T, 0, 32, 1, 14, 1, lambda k, x, y, w, h: (110, 140, 60))
    def leaf(k, x, y, w, h):
        if k in ("top", "bottom"):
            r = math.hypot(x - 6.5, y - 6.5)
            if r > 7.2: return None
            if abs(x - 6.5) < 0.6 or abs(x - y) < 0.7 or abs(x + y - 13) < 0.7: return (120, 160, 70)   # 잎맥
            return noise((70, 130, 50), x, y)
        return (60, 110, 40)
    paint(T, 4, 32, 14, 1, 14, leaf)
    save(T, "korpokkur")


# ------------------------------------------------------------------ 알룩스
def alux():
    T = Tex(64, 64, 9309)
    clay = (170, 110, 80)
    humanoid(T, clay, eyes((20, 20, 20), 3, (110, 60, 40)), (40, 30, 26), (220, 210, 190), (200, 190, 170), clay, clay, clay, tone(clay, -30))
    paint(T, 0, 32, 1, 5, 2, lambda k, x, y, w, h: (30, 140, 110) if y < 3 else (220, 60, 40))
    save(T, "alux")


# ------------------------------------------------------------------ 토콜로셰
def tokoloshe():
    T = Tex(64, 64, 9310)
    fur, skin = (70, 54, 40), (110, 84, 64)
    humanoid(T, fur, eyes((240, 200, 60), 3, (200, 200, 190)), None, fur, tone(fur, -12), fur, skin, fur, skin)
    def furry(k, x, y, w, h):
        return tone(fur, 16) if (x * 7 + y * 5) % 6 == 0 else None
    paint(T, 16, 16, 8, 12, 4, furry)
    paint(T, 0, 32, 3, 4, 1, lambda k, x, y, w, h: skin if k in ("north", "south") else fur)
    save(T, "tokoloshe")


# ------------------------------------------------------------------ 칼루팔릭
def qalupalik():
    T = Tex(64, 64, 9311)
    skin, parka = (110, 150, 130), (220, 214, 200)
    humanoid(T, skin, eyes((20, 30, 30), 3, (60, 90, 80), lambda x, y: (40, 60, 56) if y == 6 and x in (2, 5) else None),
             (30, 40, 40), parka, tone(parka, -20), parka, skin, (120, 100, 80), (90, 70, 56))
    def trim(k, x, y, w, h):
        return (90, 70, 56) if y in (0, 11) and k not in ("top", "bottom") else None   # 털 테두리
    paint(T, 16, 16, 8, 12, 4, trim)
    paint(T, 0, 32, 8, 14, 1, lambda k, x, y, w, h: noise((30, 44, 42), x, y, 3, -10))
    paint(T, 18, 32, 8, 10, 3, lambda k, x, y, w, h: noise(tone(parka, -30), x, y))
    save(T, "qalupalik")


# ------------------------------------------------------------------ 가라카사 오바케
PAPER, PAPER_D, RIB = (190, 60, 50), (150, 44, 38), (210, 190, 150)


def karakasa():
    T = Tex(64, 64, 9312)
    def canopy(k, x, y, w, h):
        if k == "top":
            if x == w // 2 or y == w // 2 or x == y or x == w - 1 - y: return PAPER_D  # 우산살 자국
            return PAPER
        if k == "bottom":
            return RIB if (x == w // 2 or y == w // 2 or x == y or x == w - 1 - y) else (120, 40, 34)
        return PAPER_D
    paint(T, 0, 0, 16, 2, 16, canopy)
    def mid(k, x, y, w, h):
        if k == "north" and x in (5, 6) and y in (0, 1): return (250, 250, 240) if x == 5 else (20, 16, 16)   # 외눈
        return canopy(k, x, y, w, h)
    paint(T, 0, 18, 12, 2, 12, mid)
    paint(T, 0, 32, 6, 2, 6, canopy)
    paint(T, 24, 32, 1, 3, 1, lambda k, x, y, w, h: (60, 40, 30))
    paint(T, 28, 32, 2, 12, 2, lambda k, x, y, w, h: (190, 160, 100) if y % 4 else (150, 120, 70))
    paint(T, 36, 32, 3, 1, 4, lambda k, x, y, w, h: (120, 90, 60))
    paint(T, 50, 32, 2, 1, 4, lambda k, x, y, w, h: (220, 90, 110))
    save(T, "karakasa")


# ------------------------------------------------------------------ 카마이타치
def kamaitachi():
    T = Tex(64, 32, 9313)
    fur, belly = (170, 120, 60), (230, 210, 170)
    paint(T, 0, 0, 3, 3, 10, lambda k, x, y, w, h: belly if k == "bottom" else noise(fur, x, y))
    def head(k, x, y, w, h):
        if k == "north":
            if y == 1 and x in (0, 2): return (20, 16, 12)
            if y == 2 and x == 1: return (40, 30, 26)
            return belly if y >= 2 else fur
        return noise(fur, x, y)
    paint(T, 26, 0, 3, 3, 4, head)
    paint(T, 60, 0, 1, 1, 1, lambda k, x, y, w, h: fur)
    paint(T, 40, 0, 2, 2, 8, lambda k, x, y, w, h: (240, 240, 236) if y >= 6 and k not in ("north",) else noise(fur, x, y))
    paint(T, 0, 13, 1, 3, 1, lambda k, x, y, w, h: tone(fur, -30))
    paint(T, 4, 13, 1, 1, 3, lambda k, x, y, w, h: (210, 214, 220))
    paint(T, 12, 13, 3, 2, 2, lambda k, x, y, w, h: (120, 160, 80))
    save(T, "kamaitachi")


# ------------------------------------------------------------------ 오빈닉
def ovinnik():
    T = Tex(64, 32, 9314)
    fur = (26, 24, 28)
    paint(T, 0, 0, 6, 6, 12, lambda k, x, y, w, h: (200, 180, 120) if (x * 5 + y * 3) % 23 == 0 else noise(fur, x, y, 4, 10))   # 털에 낀 건초
    def head(k, x, y, w, h):
        if k == "north" and y == 2 and x in (1, 4): return (255, 150, 40)          # 불씨 같은 눈
        if k == "north" and y == 3 and x in (2, 3): return (60, 40, 44)
        return noise(fur, x, y, 4, 10)
    paint(T, 36, 0, 6, 5, 5, head)
    paint(T, 58, 0, 1, 2, 1, lambda k, x, y, w, h: fur)
    paint(T, 0, 18, 2, 5, 2, lambda k, x, y, w, h: fur)
    paint(T, 8, 18, 2, 2, 10, lambda k, x, y, w, h: noise(fur, x, y, 4, 10))
    save(T, "ovinnik")


# ------------------------------------------------------------------ 크라수에
def krasue():
    T = Tex(64, 32, 9315)
    skin, hair = (236, 220, 206), (14, 12, 16)
    def head(k, x, y, w, h):
        if k == "north":
            if y < 2 or x in (0, 7): return hair
            if y == 3 and x in (2, 5): return (30, 20, 20)
            if y == 6 and x in (3, 4): return (200, 40, 60)
            return skin
        if k == "bottom": return (170, 40, 50)                                      # 잘린 목
        return hair
    paint(T, 0, 0, 8, 8, 8, head)
    paint(T, 32, 0, 9, 6, 7, lambda k, x, y, w, h: None if k in ("north", "bottom") else noise(hair, x, y, 4, 14))
    paint(T, 0, 16, 3, 3, 3, lambda k, x, y, w, h: noise((190, 30, 50), x, y))
    paint(T, 12, 16, 2, 4, 2, lambda k, x, y, w, h: noise((220, 130, 140), x, y))
    paint(T, 20, 16, 1, 8, 1, lambda k, x, y, w, h: (200, 150, 140) if y % 2 else (170, 110, 110))
    save(T, "krasue")


# ------------------------------------------------------------------ 아이템
def items():
    def blob(seed, fn, oc=(30, 30, 36)):
        T = Tex(16, 16, seed)
        for x in range(16):
            for y in range(16):
                c = fn(x, y)
                if c: T.px(x, y, c, 4)
        outline(T, oc)
        return T.img
    save_item("karakasa_rib", blob(9401, lambda x, y: RIB if abs(x - y) <= 0 and 1 <= x <= 14 else ((150, 110, 70) if abs(x - y) == 1 and x > 11 else None)))
    save_item("kamaitachi_claw", blob(9402, lambda x, y: (210, 214, 220) if (math.hypot(x - 2, y - 14) < 13 and math.hypot(x - 2, y - 14) > 10.5 and x > 2 and y < 13) else None))
    save_item("sunakake_sand_pouch", blob(9403, lambda x, y: ((200, 170, 90) if y < 4 else (140, 110, 80)) if (abs(x - 7.5) < 2 and 1 <= y <= 4) or ((x - 7.5) ** 2 / 30 + (y - 10) ** 2 / 20 <= 1 and y > 4) else None))
    save_item("ovinnik_fur", blob(9404, lambda x, y: ((26, 24, 28) if (x + y) % 3 else (255, 140, 40)) if abs(x - (7.5 + 2 * math.sin(y * 0.8))) < 2.5 and 2 <= y <= 13 else None, (70, 50, 40)))
    save_item("kikimora_thread", blob(9405, lambda x, y: (190, 176, 140) if any(abs(math.hypot(x - cx, y - cy) - 3.5) < 0.7 for cx, cy in ((6, 7), (9, 9), (7, 10))) else None, (90, 80, 60)))
    save_item("upir_blood", blob(9406, lambda x, y: ((110, 10, 20) if (x + y) % 4 else (160, 30, 40)) if (x - 7.5) ** 2 + (y - 8.5) ** 2 < 26 and not (y < 6 and abs(x - 7.5) > 6 - y) else None))
    save_item("kobold_ore", blob(9407, lambda x, y: ((40, 70, 200) if (x * 3 + y) % 4 else (120, 160, 240)) if (abs(x - 5) + abs(y - 9) < 4 or abs(x - 10) + abs(y - 7) < 3 or abs(x - 8) + abs(y - 12) < 2) else None))
    def clover(x, y):
        for cx, cy in ((5, 5), (10, 5), (5, 10), (10, 10)):
            if math.hypot(x - cx, y - cy) < 3: return (60, 160, 70) if (x + y) % 4 else (90, 190, 90)
        if abs(x - y) <= 0 and 10 <= x <= 14: return (50, 120, 50)
        return None
    save_item("four_leaf_clover", blob(9408, clover))
    save_item("saci_cap", blob(9409, lambda x, y: (200, 30, 36) if (y >= 8 and abs(x - 7.5) < 6) or (y < 8 and abs(x - (7.5 + (8 - y) * 0.5)) < 1 + y * 0.6) else None))
    save_item("alux_clay", blob(9410, lambda x, y: ((170, 110, 80) if (x + y) % 5 else (140, 86, 60)) if (math.hypot(x - 7.5, y - 4) < 3 or (abs(x - 7.5) < 3 and 6 <= y <= 13)) else None))
    save_item("tokoloshe_pebble", blob(9411, lambda x, y: ((80, 90, 100) if (x * 2 + y) % 5 else (120, 130, 140)) if (x - 7.5) ** 2 / 25 + (y - 8.5) ** 2 / 16 <= 1 else None))
    save_item("krasue_slime", blob(9412, lambda x, y: ((140, 240, 180) if (x + y) % 3 else (200, 255, 220)) if (x - 7.5) ** 2 + (y - 9) ** 2 < 25 or (abs(x - 7.5) < 1.5 and 2 <= y < 5) else None, (40, 90, 70)))
    save_item("qalupalik_nail", blob(9413, lambda x, y: ((60, 80, 70) if x + y < 20 else (30, 40, 36)) if abs(x - (14 - y * 0.8)) < 1.4 and 1 <= y <= 14 else None))
    for name, base, dark, spot in (("karakasa", PAPER, RIB, (250, 250, 240)), ("kamaitachi", (170, 120, 60), (230, 210, 170), (210, 214, 220)),
                                   ("sunakake_baba", (104, 92, 112), (206, 204, 200), (200, 170, 90)), ("ovinnik", (26, 24, 28), (60, 50, 50), (255, 150, 40)),
                                   ("kikimora", (96, 104, 80), (214, 170, 60), (190, 40, 40)), ("upir", (40, 30, 40), (180, 176, 186), (210, 30, 30)),
                                   ("kobold", (120, 130, 110), (150, 40, 36), (40, 70, 200)), ("brownie", (120, 82, 48), (200, 160, 120), (70, 50, 30)),
                                   ("leprechaun", (40, 120, 60), (200, 90, 40), (230, 190, 50)), ("saci", (96, 64, 44), (200, 30, 36), (200, 190, 170)),
                                   ("korpokkur", (70, 80, 110), (70, 130, 50), (230, 230, 220)), ("alux", (170, 110, 80), (220, 210, 190), (30, 140, 110)),
                                   ("tokoloshe", (70, 54, 40), (110, 84, 64), (240, 200, 60)), ("krasue", (236, 220, 206), (14, 12, 16), (190, 30, 50)),
                                   ("qalupalik", (110, 150, 130), (220, 214, 200), (30, 44, 42))):
        save_item(f"{name}_spawn_egg", egg(name, base, dark, spot))


# ------------------------------------------------------------------ 데이터
def data():
    def drop(item, lo, hi, loot_lo=0, loot_hi=1):
        return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": loot_lo, "max": loot_hi}}]}]}

    def loot(name, pools):
        wjson(os.path.join(D, "loot_table", "entities", f"{name}.json"), {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{name}"})
    loot("karakasa", [drop(f"{NS}:karakasa_rib", 0, 1), drop("minecraft:paper", 0, 2)])
    loot("kamaitachi", [drop(f"{NS}:kamaitachi_claw", 0, 1), drop("minecraft:rabbit_hide", 0, 1, 0, 0)])
    loot("sunakake_baba", [drop(f"{NS}:sunakake_sand_pouch", 0, 1), drop("minecraft:sand", 0, 2)])
    loot("ovinnik", [drop(f"{NS}:ovinnik_fur", 0, 1), drop("minecraft:wheat", 0, 2)])
    loot("kikimora", [drop(f"{NS}:kikimora_thread", 0, 1), drop("minecraft:feather", 0, 2)])
    loot("upir", [drop(f"{NS}:upir_blood", 0, 1), drop("minecraft:bone", 0, 1)])
    loot("kobold", [drop(f"{NS}:kobold_ore", 0, 1), drop("minecraft:cobblestone", 0, 2)])
    loot("brownie", [])
    loot("leprechaun", [drop(f"{NS}:four_leaf_clover", 0, 1), drop("minecraft:gold_nugget", 0, 2)])
    loot("saci", [drop(f"{NS}:saci_cap", 0, 1), drop("minecraft:brown_mushroom", 1, 2), drop("minecraft:red_mushroom", 0, 1, 0, 0)])
    loot("korpokkur", [])
    loot("alux", [drop(f"{NS}:alux_clay", 0, 1), drop("minecraft:clay_ball", 0, 2)])
    loot("tokoloshe", [drop(f"{NS}:tokoloshe_pebble", 0, 1), drop("minecraft:gravel", 0, 1)])
    loot("krasue", [drop(f"{NS}:krasue_slime", 0, 1), drop("minecraft:glow_ink_sac", 0, 1, 0, 0)])
    loot("qalupalik", [drop(f"{NS}:qalupalik_nail", 0, 1), drop("minecraft:cod", 0, 2)])

    def spawn(mob, biomes, w, lo=1, hi=1):
        wjson(os.path.join(D, "neoforge", "biome_modifier", f"add_{mob}_spawns.json"), {
            "type": "neoforge:add_spawns", "biomes": biomes, "spawners": {"type": f"{NS}:{mob}", "weight": w, "minCount": lo, "maxCount": hi}})
    b = lambda *names: [f"minecraft:{n}" for n in names]
    spawn("karakasa", b("plains", "forest", "cherry_grove", "bamboo_jungle", "meadow", "birch_forest", "flower_forest"), 12)
    spawn("kamaitachi", b("snowy_slopes", "grove", "snowy_taiga", "windswept_hills", "windswept_gravelly_hills", "snowy_plains"), 7, 3, 3)
    spawn("sunakake_baba", b("desert", "beach", "badlands", "bamboo_jungle"), 7)
    spawn("ovinnik", b("plains", "sunflower_plains", "savanna", "taiga", "snowy_plains", "meadow"), 3)
    spawn("kikimora", b("swamp", "mangrove_swamp", "plains", "savanna", "taiga", "snowy_plains", "desert", "meadow"), 6)
    spawn("upir", b("plains", "forest", "dark_forest", "taiga", "old_growth_pine_taiga", "birch_forest"), 6)
    spawn("kobold", "#minecraft:is_overworld", 6)
    spawn("brownie", b("plains", "meadow", "forest", "flower_forest", "sunflower_plains", "birch_forest"), 3)
    spawn("leprechaun", b("plains", "meadow", "flower_forest", "sunflower_plains", "cherry_grove"), 3)
    spawn("saci", b("savanna", "savanna_plateau", "jungle", "sparse_jungle", "plains", "forest"), 6)
    spawn("korpokkur", b("forest", "birch_forest", "taiga", "old_growth_birch_forest", "old_growth_spruce_taiga"), 4, 1, 2)
    spawn("alux", b("jungle", "sparse_jungle", "bamboo_jungle", "savanna"), 4)
    spawn("tokoloshe", b("swamp", "mangrove_swamp", "river", "savanna"), 6)
    spawn("krasue", b("swamp", "mangrove_swamp", "jungle", "bamboo_jungle", "sparse_jungle"), 6)
    spawn("qalupalik", b("frozen_river", "snowy_beach", "ice_spikes", "frozen_peaks", "snowy_plains"), 7)

    wjson(os.path.join(D, "recipe", "kobold_ore_to_blue_dye.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
          "ingredients": [f"{NS}:kobold_ore"], "result": {"id": "minecraft:blue_dye", "count": 2}})


LANG = {
    "entity.animalfolklore.karakasa": ("가라카사 오바케", "Kasa-obake"),
    "entity.animalfolklore.kamaitachi": ("카마이타치", "Kamaitachi"),
    "entity.animalfolklore.sunakake_baba": ("스나카케바바", "Sunakake-babaa"),
    "entity.animalfolklore.ovinnik": ("오빈닉", "Ovinnik"),
    "entity.animalfolklore.kikimora": ("키키모라", "Kikimora"),
    "entity.animalfolklore.upir": ("우피르", "Upir"),
    "entity.animalfolklore.kobold": ("코볼트", "Kobold"),
    "entity.animalfolklore.brownie": ("브라우니", "Brownie"),
    "entity.animalfolklore.leprechaun": ("레프러콘", "Leprechaun"),
    "entity.animalfolklore.saci": ("사시 페레레", "Saci Pererê"),
    "entity.animalfolklore.korpokkur": ("코로폭쿠루", "Koropokkur"),
    "entity.animalfolklore.alux": ("알룩스", "Alux"),
    "entity.animalfolklore.tokoloshe": ("토콜로셰", "Tokoloshe"),
    "entity.animalfolklore.krasue": ("크라수에", "Krasue"),
    "entity.animalfolklore.qalupalik": ("칼루팔릭", "Qalupalik"),
    "item.animalfolklore.karakasa_rib": ("우산살", "Umbrella Rib"),
    "tooltip.animalfolklore.karakasa_rib.0": ("백 년 묵은 우산에서 빠진 단단한 대나무 살", "A hard bamboo rib from a hundred-year-old umbrella"),
    "item.animalfolklore.kamaitachi_claw": ("카마이타치의 낫발톱", "Kamaitachi Sickle Claw"),
    "tooltip.animalfolklore.kamaitachi_claw.0": ("바람처럼 베는 낫 모양 발톱", "A sickle-shaped claw that cuts like the wind"),
    "item.animalfolklore.sunakake_sand_pouch": ("모래 주머니", "Sand Pouch"),
    "tooltip.animalfolklore.sunakake_sand_pouch.0": ("스나카케바바가 뿌리던 고운 모래가 든 주머니", "A pouch of fine sand the old woman threw"),
    "item.animalfolklore.ovinnik_fur": ("그을린 검은 털", "Singed Black Fur"),
    "tooltip.animalfolklore.ovinnik_fur.0": ("오빈닉의 털. 끝이 아직 따뜻하다", "Ovinnik fur. The tips are still warm"),
    "item.animalfolklore.kikimora_thread": ("엉킨 삼실", "Tangled Hemp Thread"),
    "tooltip.animalfolklore.kikimora_thread.0": ("키키모라가 밤새 잣다 엉킨 실뭉치", "Thread the kikimora spun all night, now in a tangle"),
    "item.animalfolklore.upir_blood": ("굳은 피 덩어리", "Clotted Blood"),
    "tooltip.animalfolklore.upir_blood.0": ("우피르가 빨아들인 피가 검붉게 굳은 것", "Blood an upir drank, dried dark red"),
    "item.animalfolklore.kobold_ore": ("푸른 광석 부스러기", "Blue Ore Crumbs"),
    "tooltip.animalfolklore.kobold_ore.0": ("코볼트가 쥐고 있던 푸른 돌 부스러기. 빻으면 파란 염료가 된다", "Blue stone crumbs a kobold carried. Grind into blue dye"),
    "item.animalfolklore.four_leaf_clover": ("네잎클로버", "Four-leaf Clover"),
    "tooltip.animalfolklore.four_leaf_clover.0": ("레프러콘이 모자에 꽂고 다니던 행운의 잎", "The lucky leaf a leprechaun wore in its hat"),
    "item.animalfolklore.saci_cap": ("사시의 붉은 모자", "Saci's Red Cap"),
    "tooltip.animalfolklore.saci_cap.0": ("사시 페레레의 힘이 깃든 붉은 모자", "The red cap that holds a saci's power"),
    "item.animalfolklore.alux_clay": ("알룩스의 흙 인형 조각", "Alux Clay Shard"),
    "tooltip.animalfolklore.alux_clay.0": ("밭을 지키던 흙 인형에서 떨어진 조각", "A shard of the clay figure that guarded the field"),
    "item.animalfolklore.tokoloshe_pebble": ("토콜로셰의 조약돌", "Tokoloshe's Pebble"),
    "tooltip.animalfolklore.tokoloshe_pebble.0": ("삼키면 보이지 않게 된다는 물가의 조약돌", "A riverside pebble said to make you unseen"),
    "item.animalfolklore.krasue_slime": ("인광 점액", "Phosphorescent Slime"),
    "tooltip.animalfolklore.krasue_slime.0": ("어둠 속에서 푸르스름하게 빛나는 끈적한 점액", "Sticky slime that glows bluish in the dark"),
    "item.animalfolklore.qalupalik_nail": ("칼루팔릭의 긴 손톱", "Qalupalik's Long Nail"),
    "tooltip.animalfolklore.qalupalik_nail.0": ("얼음 밑에서 아이를 낚아채던 긴 손톱", "A long nail that snatched children from under the ice"),
    "message.animalfolklore.sunakake.sand": ("누군가 모래를 뿌렸다!", "Someone threw sand in your eyes!"),
    "message.animalfolklore.brownie.leaves": ("브라우니가 옷을 받고는 고맙다며 떠나 버렸다…", "The brownie takes the clothes, thanks you, and leaves..."),
    "message.animalfolklore.leprechaun.angry": ("레프러콘이 금을 주운 너를 노려본다!", "The leprechaun glares at you for taking the gold!"),
    "message.animalfolklore.korpokkur.gift": ("코로폭쿠루가 먹을 것을 슬쩍 건넨다", "A koropokkur slips you something to eat"),
    "message.animalfolklore.alux.prank": ("밭을 해쳤다… 어디선가 키득거리는 소리가 들린다", "You harmed the field... something giggles nearby"),
    "message.animalfolklore.qalupalik.hum": ("어디선가 허밍 소리가 들린다… 물가로 가고 싶어진다", "Humming from somewhere... you feel drawn to the water"),
}
for _n, _ko, _en in (("karakasa", "가라카사 오바케", "Kasa-obake"), ("kamaitachi", "카마이타치", "Kamaitachi"), ("sunakake_baba", "스나카케바바", "Sunakake-babaa"),
                     ("ovinnik", "오빈닉", "Ovinnik"), ("kikimora", "키키모라", "Kikimora"), ("upir", "우피르", "Upir"), ("kobold", "코볼트", "Kobold"),
                     ("brownie", "브라우니", "Brownie"), ("leprechaun", "레프러콘", "Leprechaun"), ("saci", "사시 페레레", "Saci Pererê"),
                     ("korpokkur", "코로폭쿠루", "Koropokkur"), ("alux", "알룩스", "Alux"), ("tokoloshe", "토콜로셰", "Tokoloshe"),
                     ("krasue", "크라수에", "Krasue"), ("qalupalik", "칼루팔릭", "Qalupalik")):
    LANG[f"item.animalfolklore.{_n}_spawn_egg"] = (f"{_ko} 생성 알", f"{_en} Spawn Egg")


def lang():
    import json
    for code, i in (("ko_kr", 0), ("en_us", 1)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update({k: v[i] for k, v in LANG.items()})
        wjson(p, cur)


if __name__ == "__main__":
    sunakake(); kikimora(); upir(); kobold(); brownie(); leprechaun(); saci(); korpokkur(); alux(); tokoloshe(); qalupalik()
    karakasa(); kamaitachi(); ovinnik(); krasue()
    items(); data(); lang()
