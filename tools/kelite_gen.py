# 신규 엘리트 1차 9종 (삽살개·도깨비·지하여장군·천하대장군·용마·와뉴도·기·누레온나·켄타우로스): 텍스처 + 아이템 + 루트테이블 + 스폰 + 조합법 + 태그 + 번역
# 실행: python3 tools/kelite_gen.py  (저장소 루트에서). UV는 kelite/client/*Model.java · WHumanoidModel(DOKKAEBI) · JangseungModel 과 같아야 한다.
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, mix, wjson, save_item, outline, egg
from sea_mobs_gen import paint
from kfolk_gen import tone
from wfolk_gen import humanoid, eyes, noise, save

ROOT_DATA = os.path.join(D, "..")


# ------------------------------------------------------------------ 큰 개 (BigDogModel 64x64)
def big_dog(name, fur, fur_d, eye, seed, shaggy=False, one_eye=False, glow=None):
    """큰 개·늑대 (BigDogModel 64x64). 등은 짙고 배는 옅은 털, 긴 털은 결 따라 흐르는 음영, 불·영혼 늑대는 드문드문 타는 털."""
    from pattern_lib import shade, vnoise, spots, tone as ptone, soft
    T = Tex(64, 64, seed)
    belly = ptone(fur, 28)
    def f(c, x, y, k="west", h=8, salt=0):
        col = shade(c, ptone(c, 28) if c == fur else c, k, y, h, seed + salt, x, 6)
        if shaggy:
            col = ptone(col, (vnoise(x, y * 0.35, 1.6, seed + salt) - 0.5) * 22)   # 결 따라 흐르는 긴 털
        if glow and k != "bottom" and spots(x, y, 6, 0.9, seed + salt, 0.45): return glow
        return col
    paint(T, 0, 0, 8, 8, 16, lambda k, x, y, w, h: f(fur, x, y, k, h, 1))
    paint(T, 0, 24, 10, 3, 2, lambda k, x, y, w, h: f(fur_d, x, y, k, h, 2))
    paint(T, 48, 0, 3, 10, 3, lambda k, x, y, w, h: f(fur, x, y, k, h, 3))
    def head(k, x, y, w, h):
        if k == "north":
            if shaggy and y < 3: return f(fur_d, x, y, k, h, 4)                       # 눈을 덮은 털
            if y == 3 and (x == 2 or (x == 4 and not one_eye)): return eye
        return f(fur, x, y, k, h, 4)
    paint(T, 0, 32, 7, 7, 4, head)
    paint(T, 22, 32, 4, 4, 3, lambda k, x, y, w, h: (30, 26, 26) if (k == "north" and y == 0 and x in (1, 2)) else f(tone(fur, 10), x, y, k, h, 5))
    paint(T, 36, 32, 2, 4, 2, lambda k, x, y, w, h: f(fur_d, x, y, k, h, 6))
    paint(T, 46, 16, 3, 7, 3, lambda k, x, y, w, h: tone(fur_d, -20) if y >= 6 else f(fur, x, y, k, h, 7))
    save(T, name)


# ------------------------------------------------------------------ 삽살개 (SapsalModel 128x128): 긴 털, 눈을 가린 앞머리(틈으로 눈이 비친다)
def sapsal():
    T = Tex(128, 128, 9700)
    base, dark, light, cream = (180, 154, 114), (128, 102, 70), (216, 194, 154), (228, 212, 176)
    SIDES = ("west", "north", "east", "south")

    def fur(c, d, l, x, y, salt=0):
        sc = (x * 3 + salt) % 5
        col = d if sc == 0 else (l if sc == 3 and (y // 2) % 3 == 0 else c)
        if (x * 5 + y * 3 + salt) % 11 == 0: col = tone(col, -14)
        return col

    def hem(k, y, fh, x, c):
        """아랫단을 들쭉날쭉하게 (옆면만)."""
        if k in SIDES and y == fh - 1 and x % 2 == 0: return None
        return c

    paint(T, 0, 0, 8, 8, 16, lambda k, x, y, w, h: fur(base, dark, light, x, y))
    paint(T, 0, 24, 10, 4, 16, lambda k, x, y, w, h: fur(base, dark, light, x, y, 1))
    paint(T, 0, 44, 10, 5, 14, lambda k, x, y, w, h: hem(k, y, h, x, fur(base, dark, light, x, y, 2)))
    paint(T, 0, 64, 11, 10, 5, lambda k, x, y, w, h: hem(k, y, h, x, fur(cream, light, (240, 228, 196), x, y, 3)))
    # 머리
    def head(k, x, y, w, h):
        if k == "north" and y == 3 and x in (1, 5): return (30, 24, 20)               # 앞머리 틈으로 비치는 눈
        return fur(base, dark, light, x, y, 4)
    paint(T, 64, 0, 7, 7, 5, head)
    def muzzle(k, x, y, w, h):
        if k == "north":
            if y == 0 and x in (1, 2): return (28, 24, 24)                             # 코
            if y == 2: return (96, 70, 60)                                             # 입
        return tone(cream, -6) if (x + y) % 3 else cream
    paint(T, 64, 12, 4, 3, 3, muzzle)
    def fringe(k, x, y, w, h):
        if k == "north" and y == h - 1 and (x in (2, 6) or x % 2 == 1): return None   # 아랫단 + 눈구멍
        c = fur(tone(base, -6), dark, base, x, y, 5)
        return c
    paint(T, 64, 18, 9, 5, 7, fringe)
    paint(T, 64, 30, 6, 3, 3, lambda k, x, y, w, h: hem(k, y, h, x, fur(cream, light, (240, 228, 196), x, y, 6)))
    paint(T, 96, 0, 3, 5, 2, lambda k, x, y, w, h: hem(k, y, h, x, fur(dark, tone(dark, -16), base, x, y, 7)))
    # 꼬리: 굵은 깃털꼬리
    paint(T, 96, 10, 4, 9, 4, lambda k, x, y, w, h: hem(k, y, h, x, fur(base, dark, light if y > 5 else base, x, y, 8)))
    # 다리: 보송한 털, 발목은 밝게
    paint(T, 64, 40, 4, 7, 4, lambda k, x, y, w, h: hem(k, y, h, x, (cream if y >= 5 else fur(base, dark, light, x, y, 9))))
    save(T, "sapsal")


# ------------------------------------------------------------------ 도깨비 (WHumanoid DOKKAEBI)
def dokkaebi():
    """한국 도깨비: 덩치 큰 사내, 그을린 피부에 온몸 털, 짙은 눈썹·콧수염·턱수염, 삐죽삐죽 뻗친 검은 머리,
    흰 바지저고리에 대님, 짚신, 나무 방망이. 붉은 것을 싫어한다니 붉은빛은 쓰지 않는다."""
    from pattern_lib import soft, vnoise
    T = Tex(64, 64, 9701)
    skin, hair, white = (184, 130, 96), (28, 24, 22), (236, 232, 220)
    def face(x, y):
        if y == 2 and 0 <= x <= 7 and x not in (3, 4): return hair                               # 굵고 짙은 눈썹
        if y == 3 and x in (1, 2, 5, 6): return (250, 248, 240) if x in (1, 6) else (24, 20, 18)  # 눈
        if y == 4 and x in (3, 4): return tone(skin, -24)                                          # 큰 코
        if y == 5 and 1 <= x <= 6: return hair                                                     # 팔자 콧수염
        if y >= 6: return hair                                                                     # 턱수염
        if y == 4 and x in (1, 6): return tone(skin, 10)                                           # 불그레한 볼은 쓰지 않고 그을린 볼
        return None
    humanoid(T, skin, face, hair, white, tone(white, -14), white, skin, white, (196, 166, 110))
    hairy = lambda c, x, y, s=0: hair if vnoise(x, y, 1.2, 9702 + s) > 0.8 else soft(c, x, y, 5, 3.0, 9703 + s)   # 털 많은 살갗
    def body(k, x, y, w, h):
        if k == "north" and y <= 4 and 3 <= x <= 4 + (y // 2) - (y // 2) and abs(x - 3.5) <= 0.5 + y * 0.35: return hairy(skin, x, y)   # 앞섶 사이 털 난 가슴
        if k == "north" and y <= 5 and abs(x - 3.5) <= 0.5 + y * 0.35 + 1: return white            # 깃
        if y == 9 and k not in ("top", "bottom"): return (200, 196, 186)                          # 허리끈
        return soft(white if y < 9 else tone(white, -10), x, y, 4, 4.0, 9704)
    paint(T, 16, 16, 8, 12, 4, body)
    paint(T, 40, 16, 4, 12, 4, lambda k, x, y, w, h: hairy(skin, x, y, 1) if (y >= 10 or k == "bottom") else soft(white, x, y, 4, 3.0, 9705))
    paint(T, 0, 16, 4, 12, 4, lambda k, x, y, w, h: ((176, 146, 92) if (k == "bottom" or y == h - 1) else (196, 166, 110) if y >= 10 else soft(white, x, y, 4, 3.0, 9706)))   # 짚신
    paint(T, 0, 32, 2, 5, 2, lambda k, x, y, w, h: soft(hair, x, y, 6, 2.0, 9707))                       # 뻗친 머리털
    paint(T, 8, 32, 8, 3, 1, lambda k, x, y, w, h: soft(hair, x, y, 6, 2.0, 9708))                       # 덥수룩한 턱수염
    paint(T, 26, 32, 2, 8, 2, lambda k, x, y, w, h: soft((120, 84, 50), x, y, 6, 3.0, 9709))            # 방망이 자루
    wood = lambda k, x, y, c, s: tone(c, -10) if k == "top" else soft(c, x, y, 5, 4.0, s)                    # 민무늬 나무 (끝 마구리만 조금 짙게)
    paint(T, 24, 46, 3, 6, 3, lambda k, x, y, w, h: wood(k, x, y, (126, 88, 52), 9710))                        # 방망이 가운데 (자루보다 조금 굵게)
    paint(T, 40, 46, 4, 7, 4, lambda k, x, y, w, h: wood(k, x, y, (132, 92, 54), 9712))                        # 방망이 끝 (가장 굵은 곳)
    def baji(k, x, y, w, h):
        if k == "bottom": return None
        if y == h - 1: return (120, 130, 150)                                                     # 대님
        return soft(tone(white, -6 if (x % 5 == 0) else 0), x, y, 4, 3.0, 9711)                  # 주름
    paint(T, 36, 32, 5, 9, 5, baji)
    save(T, "dokkaebi")


# ------------------------------------------------------------------ 지하여장군 · 천하대장군 (JangseungModel 128x128)
WOOD, WOOD_D, WOOD_L = (150, 118, 82), (112, 86, 58), (176, 146, 106)


def post(name, seed, hat, cheek, beard):
    T = Tex(128, 128, seed)
    def grain(x, y):
        c = WOOD if (x * 3 + y // 3) % 7 else WOOD_D
        if (y * 5 + x) % 29 == 0: c = WOOD_L
        return c
    def pole(k, x, y, w, h):
        if k in ("top", "bottom"): return WOOD_L if int(math.hypot(x - 4.5, y - 4.5)) % 2 else WOOD
        if k == "north" and 2 <= x <= 7 and 2 <= y <= 38 and (y % 6) in (1, 2, 3) and (x * 3 + y) % 4:
            return (30, 24, 20)                                                     # 세로로 쓴 큰 글씨 (먹)
        return grain(x, y)
    paint(T, 0, 0, 10, 40, 10, pole)
    def head(k, x, y, w, h):
        if k == "north":
            if y in (3, 4) and (1 <= x <= 4 or 7 <= x <= 10): return (30, 24, 22)
            if 5 <= y <= 8 and (1 <= x <= 4 or 7 <= x <= 10): return (190, 40, 36)
            if cheek and y == 9 and x in (1, 2, 9, 10): return cheek                # 볼연지
            if 11 <= y <= 13 and 2 <= x <= 9:
                if y == 12 and x in (2, 9): return (240, 236, 220)
                return (130, 30, 28) if y != 11 else (40, 30, 26)
            if beard and y >= 14 and 2 <= x <= 9 and (x + y) % 2: return (40, 30, 26)
        if k == "top": return WOOD_D
        return grain(x + 3, y)
    paint(T, 0, 50, 12, 16, 12, head)
    paint(T, 48, 50, 3, 3, 1, lambda k, x, y, w, h: ((20, 16, 14) if x == 1 and y == 1 else (240, 236, 222)) if k == "north" else (190, 40, 36))
    paint(T, 56, 50, 3, 4, 2, lambda k, x, y, w, h: (196, 70, 56) if k == "north" else WOOD)
    paint(T, 0, 78, 18, 1, 18, lambda k, x, y, w, h: hat if (x + y) % 5 else tone(hat, -16))
    paint(T, 72, 78, 8, 7, 8, lambda k, x, y, w, h: hat if (x * 2 + y) % 5 else tone(hat, -16))
    save(T, name)


# ------------------------------------------------------------------ 네발 짐승 (QuadBeastModel 128x64)
def yongma():
    T = Tex(128, 64, 9702)
    hide, scale, mane = (70, 110, 130), (50, 84, 104), (40, 160, 150)
    sc = lambda x, y: scale if (x + y) % 3 == 0 or (x - y) % 3 == 0 else hide
    paint(T, 0, 0, 10, 10, 20, lambda k, x, y, w, h: (200, 220, 210) if k == "bottom" else sc(x, y))
    paint(T, 0, 30, 6, 10, 6, lambda k, x, y, w, h: sc(x, y))
    paint(T, 12, 46, 2, 10, 6, lambda k, x, y, w, h: noise(mane, x, y, 3, -30))
    def head(k, x, y, w, h):
        if k in ("west", "east") and y == 1 and x in (2, 3): return (240, 200, 40) if x == 2 else (20, 20, 20)
        if k == "north" and y == 3 and x in (1, 4): return (20, 30, 30)
        return sc(x, y)
    paint(T, 24, 30, 6, 6, 10, head)
    paint(T, 28, 46, 1, 4, 1, lambda k, x, y, w, h: (230, 210, 150))
    paint(T, 32, 46, 3, 1, 1, lambda k, x, y, w, h: (230, 210, 150))
    paint(T, 40, 46, 11, 2, 8, lambda k, x, y, w, h: (120, 60, 30) if (x + y) % 6 else (200, 160, 50))
    paint(T, 0, 46, 3, 12, 3, lambda k, x, y, w, h: noise(mane, x, y, 3, -30))
    paint(T, 64, 0, 4, 11, 4, lambda k, x, y, w, h: (40, 40, 44) if y >= 9 else sc(x, y))
    save(T, "yongma")


def centaur():
    T = Tex(128, 64, 9703)
    coat, skin = (130, 90, 56), (210, 160, 120)
    paint(T, 0, 0, 10, 10, 20, lambda k, x, y, w, h: noise(coat, x, y))
    paint(T, 0, 30, 8, 12, 4, lambda k, x, y, w, h: (150, 40, 40) if (k in ("north", "south") and x == y % 8) else noise(skin, x, y))   # 가죽 띠
    def head(k, x, y, w, h):
        if k == "north":
            c = eyes((60, 90, 50), 3, (150, 90, 80))(x, y)
            if c: return c
            if y < 2: return (70, 50, 30)
            return skin
        return (70, 50, 30) if k != "bottom" else skin
    paint(T, 24, 30, 8, 8, 8, head)
    paint(T, 64, 16, 3, 11, 3, lambda k, x, y, w, h: noise(skin, x, y))
    paint(T, 12, 46, 1, 12, 1, lambda k, x, y, w, h: (110, 80, 40) if y not in (0, 11) else (60, 40, 20))
    paint(T, 0, 46, 3, 12, 3, lambda k, x, y, w, h: noise((60, 40, 26), x, y, 3, -10))
    paint(T, 64, 0, 4, 11, 4, lambda k, x, y, w, h: (40, 30, 24) if y >= 9 else noise(coat, x, y))
    save(T, "centaur")


# ------------------------------------------------------------------ 와뉴도 (WheelModel 64x64)
def wanyudo():
    T = Tex(64, 64, 9704)
    def face(k, x, y, w, h):
        if k == "north":
            if y in (2, 3) and x in (2, 3, 6, 7): return (255, 230, 120) if y == 3 else (40, 20, 10)
            if y == 1 and x in (1, 2, 3, 6, 7, 8): return (30, 20, 16)
            if y in (6, 7) and 2 <= x <= 7: return (60, 10, 10) if y == 7 else (240, 230, 210)
            return (210, 150, 110)
        return (255, 140, 30) if (x + y) % 3 == 0 else (90, 50, 30)
    paint(T, 0, 0, 10, 10, 6, face)
    paint(T, 0, 16, 12, 2, 3, lambda k, x, y, w, h: (255, 150, 40) if (x * 3 + y) % 4 == 0 else (90, 60, 40))
    paint(T, 32, 16, 1, 8, 1, lambda k, x, y, w, h: (120, 80, 50))
    save(T, "wanyudo")


# ------------------------------------------------------------------ 기 (KuiModel 128x64)
def kui():
    T = Tex(128, 64, 9705)
    hide = (90, 110, 120)
    f = lambda x, y: (150, 200, 230) if (x * 7 + y * 3) % 19 == 0 else noise(hide, x, y, 4, -16)   # 번개 무늬
    paint(T, 0, 0, 14, 12, 20, lambda k, x, y, w, h: f(x, y))
    def head(k, x, y, w, h):
        if k == "north" and y == 3 and x in (2, 7): return (240, 240, 255)
        if k == "north" and y == 3 and x in (1, 8): return (40, 60, 80)
        return f(x, y)
    paint(T, 0, 32, 10, 9, 8, head)
    paint(T, 36, 32, 6, 4, 3, lambda k, x, y, w, h: (60, 70, 80) if (k == "north" and y == 1 and x in (1, 4)) else tone(hide, 20))
    paint(T, 54, 32, 2, 10, 2, lambda k, x, y, w, h: f(x, y))
    paint(T, 64, 32, 6, 10, 6, lambda k, x, y, w, h: (50, 50, 56) if y >= 8 else f(x, y))
    save(T, "kui")


# ------------------------------------------------------------------ 누레온나 (NureOnnaModel 64x64)
def nure_onna():
    T = Tex(64, 64, 9706)
    skin, hair, snake, belly = (220, 226, 220), (16, 20, 22), (60, 80, 70), (170, 180, 150)
    def head(k, x, y, w, h):
        if k == "north":
            if y < 2 or x in (0, 7): return hair
            if y == 3 and x in (2, 5): return (200, 160, 40)                       # 뱀 눈
            if y == 6 and x in (3, 4): return (120, 40, 60)
            return skin
        return hair if k != "bottom" else skin
    paint(T, 0, 0, 8, 8, 8, head)
    paint(T, 44, 32, 9, 16, 1, lambda k, x, y, w, h: (40, 60, 70) if (x + y) % 5 == 0 else hair)   # 물에 젖은 머리
    paint(T, 16, 16, 8, 10, 4, lambda k, x, y, w, h: (40, 60, 80) if y < 7 else noise(snake, x, y))
    paint(T, 40, 16, 3, 10, 3, lambda k, x, y, w, h: skin if y >= 7 else (40, 60, 80))
    paint(T, 0, 50, 5, 4, 3, lambda k, x, y, w, h: (200, 190, 160) if (x + y) % 3 else (160, 150, 120))
    def seg(k, x, y, w, h):
        if k == "bottom": return belly
        return (40, 56, 48) if (x + y) % 4 == 0 else snake
    paint(T, 0, 32, 7, 6, 6, seg)
    save(T, "nure_onna")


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
    save_item("sapsal_armor", blob(9801, lambda x, y: ((140, 120, 90) if (x + y) % 3 else (60, 130, 120)) if (2 <= x <= 13 and 4 <= y <= 12 and not (y < 7 and 5 <= x <= 10)) else None))
    save_item("buckwheat_jelly", blob(9802, lambda x, y: ((120, 100, 80) if (x + y) % 5 else (150, 130, 110)) if (3 <= x <= 12 and 4 <= y <= 9) else ((220, 220, 220) if (2 <= x <= 13 and 10 <= y <= 12) else None)))
    save_item("dokkaebi_gamtu", blob(9803, lambda x, y: ((40, 36, 44) if (x + y) % 4 else (70, 60, 80)) if ((x - 7.5) ** 2 / 36 + (y - 9) ** 2 / 20 <= 1 and y >= 5) or (abs(x - 7.5) < 1.5 and 2 <= y < 5) else None))
    save_item("jiha_face", blob(9804, lambda x, y: ((190, 40, 36) if (y == 6 and x in (5, 10)) else ((WOOD if (x * 3 + y) % 5 else WOOD_D))) if (3 <= x <= 12 and 2 <= y <= 13) else None))
    save_item("cheonha_face", blob(9805, lambda x, y: ((20, 16, 14) if (y == 6 and x in (5, 10)) or (y == 11 and 5 <= x <= 10) else ((WOOD if (x * 3 + y) % 5 else WOOD_D))) if (3 <= x <= 12 and 2 <= y <= 13) else None))
    save_item("wanyudo_spoke", blob(9806, lambda x, y: ((90, 60, 40) if (x + y) % 3 else (255, 140, 30)) if abs(x - y) <= 1 and 1 <= x <= 14 else None))
    save_item("kui_bone", blob(9807, lambda x, y: (220, 226, 236) if (abs(x - y) <= 1 and 3 <= x <= 12) or math.hypot(x - 3, y - 3) < 2.2 or math.hypot(x - 12, y - 12) < 2.2 else None))
    save_item("kui_hide", blob(9808, lambda x, y: ((90, 110, 120) if (x * 7 + y * 3) % 11 else (150, 200, 230)) if (2 <= x <= 13 and 3 <= y <= 12 and not (x in (2, 13) and y in (3, 12))) else None))
    def drum(x, y):
        if 4 <= y <= 11 and 2 <= x <= 13:
            if y in (4, 11): return (220, 210, 180)
            return (180, 40, 40) if (x // 2) % 2 else (40, 80, 160)
        return None
    save_item("kui_drum", blob(9809, drum))
    save_item("kui_drumstick", blob(9810, lambda x, y: ((220, 226, 236) if math.hypot(x - 11, y - 4) < 2.5 else (120, 90, 60)) if (abs(x + y - 15) <= 1 and 2 <= x <= 12) or math.hypot(x - 11, y - 4) < 2.5 else None))
    save_item("nure_onna_hair", blob(9811, lambda x, y: ((16, 20, 22) if (x + y) % 3 else (40, 70, 80)) if abs(x - (7.5 + 3 * math.sin(y * 0.5))) < 1.8 and 1 <= y <= 14 else None, (60, 80, 90)))
    save_item("centaur_horsehair", blob(9812, lambda x, y: ((60, 40, 26) if (x + y) % 2 else (90, 64, 40)) if abs(x - (4 + y * 0.5)) < 2 and 1 <= y <= 14 else None))
    for name, base, dark, spot in (("sapsal", (150, 130, 100), (90, 76, 60), (40, 30, 26)), ("dokkaebi", (170, 60, 50), (230, 170, 50), (250, 250, 240)),
                                   ("jiha_yeojanggun", WOOD, (140, 40, 40), (190, 40, 36)), ("cheonha_daejanggun", WOOD, (40, 36, 34), (190, 40, 36)),
                                   ("yongma", (70, 110, 130), (40, 160, 150), (240, 200, 40)), ("wanyudo", (90, 60, 40), (255, 140, 30), (210, 150, 110)),
                                   ("kui", (90, 110, 120), (60, 70, 80), (150, 200, 230)), ("nure_onna", (60, 80, 70), (16, 20, 22), (220, 226, 220)),
                                   ("centaur", (130, 90, 56), (210, 160, 120), (60, 40, 26))):
        save_item(f"{name}_spawn_egg", egg(name, base, dark, spot))


# ------------------------------------------------------------------ 데이터
def data():
    def drop(item, lo, hi, loot_lo=0, loot_hi=1, chance=None):
        pool = {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": loot_lo, "max": loot_hi}}]}]}
        if chance:
            pool["conditions"] = [{"condition": "minecraft:random_chance_with_enchanted_bonus", "enchantment": "minecraft:looting",
                                   "unenchanted_chance": chance, "enchanted_chance": {"type": "minecraft:linear", "base": chance + 0.03, "per_level_above_first": 0.03}}]
        return pool
    def loot(name, pools):
        wjson(os.path.join(D, "loot_table", "entities", f"{name}.json"), {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{name}"})
    loot("sapsal", [])
    loot("dokkaebi", [drop(f"{NS}:dokkaebi_gamtu", 1, 1, 0, 0, chance=0.05), drop("minecraft:gold_nugget", 2, 6), drop("minecraft:emerald", 0, 2)])
    loot("jiha_yeojanggun", [drop(f"{NS}:jiha_face", 1, 1), drop(f"{NS}:jangseung_wood", 2, 4)])
    loot("cheonha_daejanggun", [drop(f"{NS}:cheonha_face", 1, 1), drop(f"{NS}:jangseung_wood", 2, 4)])
    loot("yongma", [])
    loot("wanyudo", [drop(f"{NS}:wanyudo_spoke", 1, 2), drop("minecraft:blaze_powder", 0, 2)])
    loot("kui", [drop(f"{NS}:kui_bone", 1, 2), drop(f"{NS}:kui_hide", 1, 2)])
    loot("nure_onna", [drop(f"{NS}:nure_onna_hair", 1, 2), drop("minecraft:prismarine_shard", 0, 2)])
    book = {"rolls": 1, "conditions": [{"condition": "minecraft:random_chance", "chance": 0.08}],
            "entries": [{"type": "minecraft:item", "name": "minecraft:book", "functions": [
                {"function": "minecraft:enchant_randomly", "options": ["minecraft:power", "minecraft:punch", "minecraft:flame", "minecraft:infinity"]}]}]}
    loot("centaur", [drop(f"{NS}:centaur_horsehair", 1, 2), drop("minecraft:arrow", 2, 6), book])

    def spawn(mob, biomes, w, lo=1, hi=1):
        wjson(os.path.join(D, "neoforge", "biome_modifier", f"add_{mob}_spawns.json"), {
            "type": "neoforge:add_spawns", "biomes": biomes, "spawners": {"type": f"{NS}:{mob}", "weight": w, "minCount": lo, "maxCount": hi}})
    b = lambda *names: [f"minecraft:{n}" for n in names]
    spawn("sapsal", b("plains", "meadow", "sunflower_plains", "cherry_grove"), 2)
    spawn("dokkaebi", b("plains", "forest", "birch_forest", "dark_forest", "meadow", "taiga"), 3)
    spawn("cheonha_daejanggun", b("plains", "meadow", "windswept_hills", "cherry_grove", "savanna"), 1)   # 지하여장군은 짝으로 같이 나온다
    spawn("yongma", b("river", "beach", "plains", "meadow"), 2)
    spawn("wanyudo", b("badlands", "wooded_badlands", "eroded_badlands", "savanna", "plains"), 3)
    spawn("kui", b("forest", "taiga", "windswept_hills", "windswept_forest", "jagged_peaks", "stony_peaks", "dark_forest"), 4)
    spawn("nure_onna", b("river", "beach", "swamp", "mangrove_swamp", "stony_shore"), 3)
    spawn("centaur", b("plains", "savanna", "meadow", "forest", "sunflower_plains"), 2)

    def shapeless(name, ings, result, count=1):
        wjson(os.path.join(D, "recipe", f"{name}.json"), {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ings, "result": {"id": result, "count": count}})
    shapeless("sapsal_armor", [f"{NS}:werewolf_pelt", f"{NS}:haetae_mane", f"{NS}:nue_snake_scale", f"{NS}:mermaid_scale", "minecraft:leather", "minecraft:leather"], f"{NS}:sapsal_armor")
    shapeless("buckwheat_jelly", ["minecraft:bowl", "minecraft:wheat", "minecraft:wheat", "minecraft:wheat", "minecraft:water_bucket"], f"{NS}:buckwheat_jelly")
    shapeless("kui_drum", [f"{NS}:kui_hide", f"{NS}:kui_hide", "#minecraft:planks", "#minecraft:planks"], f"{NS}:kui_drum")
    shapeless("kui_drumstick", [f"{NS}:kui_bone", "minecraft:stick"], f"{NS}:kui_drumstick")

    gp = os.path.join(D, "tags", "entity_type", "ghosts.json")
    g = json.load(open(gp, encoding="utf-8"))
    have = {v["id"] if isinstance(v, dict) else v for v in g["values"]}
    for extra in (f"{NS}:ghoul", f"{NS}:jiangshi", f"{NS}:gusnsae"):
        if extra not in have: g["values"].append({"id": extra, "required": False})
    wjson(gp, g)


LANG = {
    "entity.animalfolklore.sapsal": ("삽살개", "Sapsal Dog"),
    "entity.animalfolklore.dokkaebi": ("도깨비", "Dokkaebi"),
    "entity.animalfolklore.jiha_yeojanggun": ("지하여장군", "Jiha Yeojanggun"),
    "entity.animalfolklore.cheonha_daejanggun": ("천하대장군", "Cheonha Daejanggun"),
    "entity.animalfolklore.yongma": ("용마", "Yongma"),
    "entity.animalfolklore.wanyudo": ("와뉴도", "Wanyudo"),
    "entity.animalfolklore.kui": ("기", "Kui"),
    "entity.animalfolklore.nure_onna": ("누레온나", "Nure-onna"),
    "entity.animalfolklore.centaur": ("켄타우로스", "Centaur"),
    "item.animalfolklore.sapsal_armor": ("삽살개 방어구", "Sapsal Armor"),
    "tooltip.animalfolklore.sapsal_armor.0": ("길들인 삽살개에게 들고 우클릭하면 입힌다 (방어 +12 · 강도 +3 · 체력 +20)", "Right-click your tamed sapsal to equip (+12 armor, +3 toughness, +20 health)"),
    "tooltip.animalfolklore.sapsal_armor.1": ("빈손으로 웅크려 우클릭하면 벗긴다", "Sneak-right-click with an empty hand to remove"),
    "item.animalfolklore.buckwheat_jelly": ("메밀묵", "Buckwheat Jelly"),
    "item.animalfolklore.dokkaebi_gamtu": ("도깨비감투", "Dokkaebi Gamtu"),
    "tooltip.animalfolklore.dokkaebi_gamtu.0": ("머리에 쓰면 모습이 보이지 않게 된다", "Wear it on your head to turn invisible"),
    "tooltip.animalfolklore.dokkaebi_gamtu.1": ("도깨비가 아끼던 낡은 감투", "A worn cap a dokkaebi treasured"),
    "item.animalfolklore.jiha_face": ("지하여장군의 오래된 얼굴 조각", "Jiha Yeojanggun Face Fragment"),
    "tooltip.animalfolklore.jiha_face.0": ("볼연지가 남은 여장군 장승의 얼굴 조각", "A fragment of the female guardian post's face, rouge still on it"),
    "item.animalfolklore.cheonha_face": ("천하대장군의 오래된 얼굴 조각", "Cheonha Daejanggun Face Fragment"),
    "tooltip.animalfolklore.cheonha_face.0": ("부릅뜬 눈이 남은 대장군 장승의 얼굴 조각", "A fragment of the great general's face, eyes still glaring"),
    "item.animalfolklore.wanyudo_spoke": ("그슬린 바퀴살", "Scorched Wheel Spoke"),
    "tooltip.animalfolklore.wanyudo_spoke.0": ("불바퀴에서 떨어진, 아직 뜨거운 바퀴살", "A spoke from the burning wheel, still hot"),
    "item.animalfolklore.kui_bone": ("기의 뼈", "Kui Bone"),
    "tooltip.animalfolklore.kui_bone.0": ("천둥소리를 품은 외다리 뇌수의 뼈", "A bone of the one-legged thunder beast"),
    "item.animalfolklore.kui_hide": ("기의 가죽", "Kui Hide"),
    "tooltip.animalfolklore.kui_hide.0": ("두드리면 우레처럼 울리는 질긴 가죽", "Tough hide that booms like thunder when struck"),
    "item.animalfolklore.kui_drum": ("기의 북", "Kui Drum"),
    "tooltip.animalfolklore.kui_drum.0": ("다른 손에 북채를 들고 치면 16블록 안 모두에게 힘·신속 20초", "Strike with the drumstick in your other hand: Strength and Speed for 20s to all within 16 blocks"),
    "tooltip.animalfolklore.kui_drum.1": ("한 번 치면 1분 쉰다", "1 minute cooldown"),
    "item.animalfolklore.kui_drumstick": ("기의 북채", "Kui Drumstick"),
    "tooltip.animalfolklore.kui_drumstick.0": ("기의 뼈로 깎은 북채", "A drumstick carved from a kui bone"),
    "item.animalfolklore.nure_onna_hair": ("누레온나의 젖은 머리칼", "Nure-onna's Wet Hair"),
    "tooltip.animalfolklore.nure_onna_hair.0": ("아무리 말려도 물이 뚝뚝 떨어지는 머리칼", "Hair that keeps dripping no matter how you dry it"),
    "item.animalfolklore.centaur_horsehair": ("켄타우로스의 말털", "Centaur Horsehair"),
    "tooltip.animalfolklore.centaur_horsehair.0": ("활시위로 쓰면 좋을 질기고 긴 꼬리털", "Long, tough tail hair, good for a bowstring"),
    "message.animalfolklore.dokkaebi.muk": ("도깨비가 메밀묵을 받아 들고 싱글벙글한다", "The dokkaebi takes the jelly and grins"),
    "message.animalfolklore.nure_onna.coil": ("안고 있던 것은 아기가 아니었다… 뱀 몸이 휘감는다!", "That was no baby... a serpent's body coils around you!"),
    "message.animalfolklore.kui_drum.stick": ("다른 손에 기의 북채를 들어야 한다", "Hold a kui drumstick in your other hand"),
}
for _n, _ko, _en in (("sapsal", "삽살개", "Sapsal Dog"), ("dokkaebi", "도깨비", "Dokkaebi"), ("jiha_yeojanggun", "지하여장군", "Jiha Yeojanggun"),
                     ("cheonha_daejanggun", "천하대장군", "Cheonha Daejanggun"), ("yongma", "용마", "Yongma"), ("wanyudo", "와뉴도", "Wanyudo"),
                     ("kui", "기", "Kui"), ("nure_onna", "누레온나", "Nure-onna"), ("centaur", "켄타우로스", "Centaur")):
    LANG[f"item.animalfolklore.{_n}_spawn_egg"] = (f"{_ko} 생성 알", f"{_en} Spawn Egg")


def lang():
    for code, i in (("ko_kr", 0), ("en_us", 1)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update({k: v[i] for k, v in LANG.items()})
        wjson(p, cur)


if __name__ == "__main__":
    sapsal()
    dokkaebi(); yongma(); centaur(); wanyudo(); kui(); nure_onna()
    import jangseung_skins; jangseung_skins.post("jiha_yeojanggun", 9711, jangseung_skins.WOOD, (150, 40, 38), (206, 70, 70), False, "地下女將軍", "lady")
    jangseung_skins.post("cheonha_daejanggun", 9712, jangseung_skins.WOOD, (36, 32, 30), None, True, "天下大將軍", "smile")
    items(); data(); lang()
