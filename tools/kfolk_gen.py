# 한국 설화 일반급 11종 (신규 구상 1묶음): 텍스처 + 아이템 + 루트테이블 + 스폰 + 조합법 + 땔감 + 태그 + 번역
# 실행: python3 tools/kfolk_gen.py  (저장소 루트에서). UV는 kfolk/client/*Model.java 와 같아야 한다.
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, mix, wjson, save_item, outline, egg
from sea_mobs_gen import paint

ROOT_DATA = os.path.join(D, "..")


def save(T, name):
    T.img.save(os.path.join(A, "textures", "entity", f"{name}.png"))


def tone(c, d):
    return tuple(max(0, min(255, v + d)) for v in c)


# ------------------------------------------------------------------ 사람꼴 공용
SOBOK, SOBOK_D = (236, 234, 226), (204, 201, 190)
HAIR, HAIR_D = (22, 22, 28), (38, 38, 46)
RED = (186, 28, 38)


def cloth(base, shade, seam=None):
    def fn(k, x, y, w, h):
        c = base if (x + y * 3) % 7 else shade
        if k in ("west", "east") and x == 0: c = shade
        if seam and k == "north" and x == w // 2: c = seam
        return c
    return fn


def arms(T, sleeve, sleeve_d, hand, cuff=6):
    """팔 3x12x3 (40,16): 위는 소매, 손목 아래로 손."""
    def fn(k, x, y, w, h):
        if k == "bottom": return hand
        if k == "top": return sleeve
        return hand if y >= h - 2 else (sleeve if (x + y) % 5 else sleeve_d)
    paint(T, 40, 16, 3, 12, 3, fn)


def legs(T, cloth_c, cloth_d, foot):
    def fn(k, x, y, w, h):
        if k == "bottom" or y >= h - 2: return foot
        return cloth_c if (x * 3 + y) % 6 else cloth_d
    paint(T, 0, 16, 4, 12, 4, fn)


def ghost_head(T, skin, eye, lip, hair, hair_d, long_bangs=False, tear=None):
    def fn(k, x, y, w, h):
        if k == "north":
            if y < (2 if not long_bangs else 3) or x == 0 or x == 7 or (long_bangs and x == 1 and y < 6):
                return hair if (x + y) % 3 else hair_d
            if y == 4 and x in (2, 5): return eye
            if y == 4 and x in (3, 4) and long_bangs: return skin
            if y == 3 and x in (2, 5): return mix(skin, (40, 40, 50), 0.6)          # 퀭한 눈두덩
            if tear and y in (5, 6) and x in (2, 5): return tear                 # 피눈물
            if y == 6 and x in (3, 4): return lip
            return skin if (x + y) % 5 else tone(skin, -8)
        if k == "bottom": return skin
        return hair if (x + y * 2) % 5 else hair_d
    paint(T, 0, 0, 8, 8, 8, fn)


def braid_and_ribbon(T, hair, hair_d, ribbon):
    paint(T, 52, 32, 2, 10, 2, lambda k, x, y, w, h: hair if (y + x) % 3 else hair_d)
    paint(T, 52, 46, 3, 4, 1, lambda k, x, y, w, h: ribbon if (x + y) % 4 else tone(ribbon, -40))


# ------------------------------------------------------------------ 손각시
def son_gaksi():
    T = Tex(64, 64, 9101)
    skin = (226, 230, 236)
    ghost_head(T, skin, (120, 10, 16), (150, 30, 40), HAIR, HAIR_D, long_bangs=True, tear=(150, 20, 24))
    paint(T, 16, 16, 8, 12, 4, cloth(SOBOK, SOBOK_D, seam=(220, 218, 208)))     # 흰 저고리 (고름은 하얗게)
    def goreum(k, x, y, w, h):
        if k == "north" and 3 <= y <= 6 and x in (3, 4, 5): return (214, 212, 204)
        return None
    paint(T, 16, 16, 8, 12, 4, goreum)
    arms(T, SOBOK, SOBOK_D, skin)
    def skirt(k, x, y, w, h):
        if k == "top": return SOBOK_D
        if k == "bottom": return None if (x + y) % 2 else SOBOK_D                  # 밑단이 비침
        if y >= h - 2 and (x * 3) % 4 == 0: return None                            # 해진 밑단
        c = SOBOK if (x // 2) % 3 else SOBOK_D                                     # 주름
        return mix(c, (200, 206, 214), y / h * 0.5)                                # 아래로 갈수록 희미하게
    paint(T, 0, 32, 10, 14, 7, skirt)
    paint(T, 34, 32, 8, 16, 1, lambda k, x, y, w, h: HAIR if (x * 2 + y) % 5 else HAIR_D)
    braid_and_ribbon(T, HAIR, HAIR_D, RED)
    save(T, "son_gaksi")


# ------------------------------------------------------------------ 몽달귀신
def mongdal():
    T = Tex(64, 64, 9102)
    skin = (204, 210, 212)
    ghost_head(T, skin, (20, 20, 24), (110, 100, 104), HAIR, HAIR_D)
    paint(T, 16, 16, 8, 12, 4, cloth(SOBOK, SOBOK_D, seam=(180, 178, 170)))
    def belt(k, x, y, w, h):
        return (120, 116, 108) if y == 10 and k != "top" and k != "bottom" else None   # 허리띠
    paint(T, 16, 16, 8, 12, 4, belt)
    arms(T, SOBOK, SOBOK_D, skin)
    def baji(k, x, y, w, h):
        if k == "bottom" or y >= h - 2: return (60, 56, 52)                        # 짚신 자리
        if y == h - 3: return (180, 176, 166)                                      # 대님
        return SOBOK if (x + y) % 6 else SOBOK_D
    paint(T, 0, 16, 4, 12, 4, baji)
    braid_and_ribbon(T, HAIR, HAIR_D, (40, 44, 92))
    save(T, "mongdal_ghost")


# ------------------------------------------------------------------ 객귀
HEMP, HEMP_D = (150, 136, 108), (112, 100, 78)
STRAW, STRAW_D = (196, 168, 100), (150, 124, 66)


def gaekgwi():
    T = Tex(64, 64, 9103)
    skin = (150, 162, 150)
    ghost_head(T, skin, (230, 230, 200), (80, 80, 70), (40, 38, 34), (60, 56, 50))
    def rag(k, x, y, w, h):
        if (x * 7 + y * 3) % 23 == 0: return (70, 62, 50)                          # 구멍
        if (x // 3 + y // 4) % 5 == 0: return (126, 120, 96)                       # 덧댄 천
        return HEMP if (x + y) % 4 else HEMP_D
    paint(T, 16, 16, 8, 12, 4, rag)
    arms(T, HEMP, HEMP_D, skin)
    legs(T, HEMP, HEMP_D, (90, 80, 60))
    def hat(k, x, y, w, h):
        if k == "bottom": return STRAW_D
        if k == "top":
            r = math.hypot(x - 5, y - 5)
            return (STRAW if int(r) % 2 else STRAW_D) if (x + y) % 9 else (120, 96, 52)
        return STRAW_D
    paint(T, 0, 40, 11, 1, 11, hat)
    paint(T, 44, 40, 5, 2, 5, lambda k, x, y, w, h: STRAW if (x + y) % 3 else STRAW_D)
    def gourd(k, x, y, w, h):
        if k == "top": return (120, 90, 50)
        if (x + y * 2) % 7 == 0: return (130, 100, 60)                             # 금 간 바가지
        return (204, 172, 112) if y > 0 else (180, 148, 92)
    paint(T, 34, 32, 3, 4, 3, gourd)
    save(T, "gaekgwi")


# ------------------------------------------------------------------ 아귀
AGWI, AGWI_D, VEIN = (128, 124, 140), (100, 96, 112), (84, 62, 92)


def agwi():
    T = Tex(64, 64, 9104)
    def head(k, x, y, w, h):
        if k == "north":
            if y == 2 and x in (1, 4): return (255, 210, 60)                       # 이글거리는 눈
            if y == 2 and x in (2, 3): return (40, 30, 36)
            if y == 4 and x in (2, 3): return (20, 10, 14)                         # 바늘구멍 같은 입
            if y == 5 and x in (2, 3): return (230, 120, 40)                       # 입에서 새어 나오는 불
            if y == 1 and x in (1, 4): return (40, 36, 44)
        if k == "top" and (x + y) % 3 == 0: return (60, 56, 66)                    # 듬성듬성한 머리털
        return AGWI if (x + y) % 4 else AGWI_D
    paint(T, 0, 0, 6, 6, 6, head)
    paint(T, 24, 0, 2, 4, 2, lambda k, x, y, w, h: AGWI_D if y % 2 else VEIN)
    def chest(k, x, y, w, h):
        if k in ("north", "south") and y in (1, 3) and 0 < x < w - 1: return AGWI_D   # 드러난 갈비뼈
        return AGWI
    paint(T, 16, 16, 6, 5, 4, chest)
    def belly(k, x, y, w, h):
        if k == "north" and x in (4, 5) and y == 5: return (70, 60, 74)            # 배꼽
        if (x * 3 + y * 5) % 17 == 0: return VEIN                                  # 불거진 핏줄
        return mix((156, 146, 158), AGWI_D, abs(y - h / 2) / h)
    paint(T, 0, 32, 10, 9, 9, belly)
    def limb(k, x, y, w, h):
        if y >= h - 1: return (60, 56, 64)
        return AGWI if (x + y) % 5 else VEIN
    paint(T, 40, 16, 2, 14, 2, limb)
    paint(T, 0, 16, 2, 11, 2, limb)
    save(T, "agwi")


# ------------------------------------------------------------------ 빗자루 도깨비
BAMBOO, BAMBOO_D = (176, 146, 92), (140, 112, 66)
SORG, SORG_D = (194, 152, 82), (140, 100, 50)


def broom():
    T = Tex(64, 32, 9105)
    paint(T, 0, 0, 2, 12, 2, lambda k, x, y, w, h: (BAMBOO_D if y % 5 == 0 else BAMBOO))
    paint(T, 8, 0, 5, 2, 4, lambda k, x, y, w, h: (130, 100, 56) if (x + y) % 2 else (100, 76, 40))
    def bristle(k, x, y, w, h):
        if k == "north" and y == 1 and x in (1, 4): return (250, 240, 200)        # 부릅뜬 눈
        if k == "north" and y == 2 and x in (1, 4): return (20, 16, 12)
        if k == "north" and y == 4 and 1 <= x <= 4: return (60, 30, 20)            # 씩 웃는 입
        if k == "bottom": return SORG_D
        if y == h - 1 and x % 2: return None                                        # 삐죽한 끝
        return SORG if (x * 5 + y) % 4 else SORG_D
    paint(T, 0, 14, 6, 8, 5, bristle)
    save(T, "broom_dokkaebi")


# ------------------------------------------------------------------ 암팽이
IMP, IMP_D = (64, 62, 96), (44, 42, 70)


def ampaengi():
    T = Tex(64, 32, 9106)
    def head(k, x, y, w, h):
        if k == "north":
            if y in (2, 3) and x in (1, 2, 3, 4) and not (x in (2, 3) and y == 3 and False):
                if x in (1, 4): return (255, 236, 110)                              # 밤에 빛나는 눈 (야광귀)
                return (255, 250, 200) if y == 2 else IMP
            if y == 4 and x in (2, 3): return (160, 60, 70)
        return IMP if (x + y) % 4 else IMP_D
    paint(T, 0, 0, 6, 6, 6, head)
    paint(T, 24, 0, 1, 2, 1, lambda k, x, y, w, h: (230, 222, 196))
    def body(k, x, y, w, h):
        if y >= 3: return (150, 120, 70) if (x + y) % 3 else (120, 92, 52)         # 허리에 두른 짚
        return IMP
    paint(T, 0, 12, 5, 6, 3, body)
    paint(T, 16, 12, 2, 6, 2, lambda k, x, y, w, h: IMP if y < 5 else IMP_D)
    paint(T, 24, 12, 2, 5, 2, lambda k, x, y, w, h: IMP_D if y < 4 else (30, 28, 40))
    save(T, "ampaengi")


# ------------------------------------------------------------------ 장승
WOOD, WOOD_D, WOOD_L = (150, 118, 82), (112, 86, 58), (176, 146, 106)


def jangseung():
    T = Tex(128, 128, 9107)
    def grain(x, y):
        c = WOOD if (x * 3 + y // 3) % 7 else WOOD_D
        if (y * 5 + x) % 29 == 0: c = WOOD_L
        return c
    def pole(k, x, y, w, h):
        if k in ("top", "bottom"):
            r = math.hypot(x - 4.5, y - 4.5)
            return WOOD_L if int(r) % 2 else WOOD
        if k == "north" and 3 <= x <= 6 and 2 <= y <= 36 and (y % 7) in (1, 2, 4) and (x + y) % 3:
            return (34, 28, 24)                                                     # 세로로 쓴 글씨 (먹)
        return grain(x, y)
    paint(T, 0, 0, 10, 40, 10, pole)
    def head(k, x, y, w, h):
        if k == "north":
            if y in (3, 4) and (1 <= x <= 4 or 7 <= x <= 10): return (30, 24, 22)  # 치켜 올라간 짙은 눈썹
            if 5 <= y <= 8 and (1 <= x <= 4 or 7 <= x <= 10): return (190, 40, 36) # 붉게 칠한 눈 둘레
            if 11 <= y <= 13 and 2 <= x <= 9:
                if y == 12 and x in (2, 9): return (240, 236, 220)                  # 송곳니
                return (130, 30, 28) if y != 11 else (40, 30, 26)                   # 벌린 입
            if y == 14 and 3 <= x <= 8 and x % 2: return (40, 30, 26)               # 수염
        if k == "top": return WOOD_D
        return grain(x + 3, y)
    paint(T, 0, 50, 12, 16, 12, head)
    def eye(k, x, y, w, h):
        if k == "north": return (20, 16, 14) if x == 1 and y == 1 else (240, 236, 222)
        return (190, 40, 36)
    paint(T, 48, 50, 3, 3, 1, eye)
    paint(T, 56, 50, 3, 4, 2, lambda k, x, y, w, h: (196, 70, 56) if k == "north" else WOOD)
    BLACK, BLACK_D = (40, 36, 34), (26, 24, 22)
    paint(T, 0, 78, 18, 1, 18, lambda k, x, y, w, h: BLACK if (x + y) % 5 else BLACK_D)
    paint(T, 72, 78, 8, 7, 8, lambda k, x, y, w, h: BLACK if (x * 2 + y) % 5 else BLACK_D)
    save(T, "jangseung")
    import jangseung_skins; jangseung_skins.post("jangseung", 9107, jangseung_skins.OLD, None, None, True, None, "carved")   # 텍스처는 jangseung_skins.py


# ------------------------------------------------------------------ 별주부
SHELL, SHELL_D, TSKIN = (92, 104, 62), (66, 76, 44), (146, 140, 92)


def byeoljubu():
    T = Tex(64, 64, 9108)
    def shell(k, x, y, w, h):
        if k == "top":
            if (x % 4 == 0) or (y % 5 == 0): return SHELL_D                        # 등딱지 무늬
            return SHELL if (x + y) % 3 else tone(SHELL, 12)
        if k == "bottom": return (200, 188, 140)
        return mix(SHELL_D, TSKIN, 0.3) if y == h - 1 else SHELL_D
    paint(T, 0, 0, 12, 5, 14, shell)
    paint(T, 0, 19, 10, 1, 12, lambda k, x, y, w, h: (206, 194, 146) if (x + y) % 4 else (182, 170, 124))
    def head(k, x, y, w, h):
        if k in ("east", "west") and y == 1 and x == 1: return (20, 20, 16)
        if k == "north" and y == 2 and x in (1, 2): return (60, 54, 36)              # 콧구멍
        return TSKIN if (x + y) % 4 else tone(TSKIN, -18)
    paint(T, 0, 32, 4, 4, 5, head)
    paint(T, 18, 32, 3, 3, 3, lambda k, x, y, w, h: TSKIN if y < 2 else (90, 84, 56))
    paint(T, 30, 32, 1, 1, 3, lambda k, x, y, w, h: TSKIN)
    save(T, "byeoljubu")


# ------------------------------------------------------------------ 거대 지네
def centipede():
    T = Tex(64, 64, 9109)
    HEAD, SEG, SEG_D, LEG = (192, 70, 32), (52, 30, 30), (34, 18, 20), (226, 166, 44)
    def head(k, x, y, w, h):
        if k == "north" and y == 1 and x in (1, 4): return (20, 10, 8)
        return HEAD if (x + y) % 4 else tone(HEAD, -30)
    paint(T, 0, 0, 6, 4, 4, head)
    paint(T, 20, 0, 1, 1, 3, lambda k, x, y, w, h: (30, 20, 18) if y == 0 else (226, 166, 44))
    paint(T, 28, 0, 1, 1, 6, lambda k, x, y, w, h: (200, 120, 40))
    def seg(k, x, y, w, h):
        if k == "top": return tone(SEG, 30) if x in (2, 3) else SEG                 # 등의 윤기
        if k == "bottom": return (170, 120, 50)
        return SEG_D if y == h - 1 else SEG
    paint(T, 0, 8, 6, 4, 3, seg)
    paint(T, 18, 8, 5, 1, 1, lambda k, x, y, w, h: LEG if x < 4 else (150, 90, 30))
    paint(T, 30, 8, 1, 1, 4, lambda k, x, y, w, h: LEG)
    save(T, "giant_centipede")


# ------------------------------------------------------------------ 거대 구렁이
SNAKE, NET, BELLY = (168, 142, 70), (60, 48, 28), (214, 198, 150)


def serpent():
    T = Tex(64, 64, 9110)
    def scale(k, x, y, w, h):
        if k == "bottom": return BELLY if x % 2 else tone(BELLY, -16)
        if (x + y) % 4 == 0 or (x - y) % 4 == 0: return NET                         # 그물 무늬
        return SNAKE if (x * 3 + y) % 5 else tone(SNAKE, 14)
    def head(k, x, y, w, h):
        if k in ("east", "west") and y == 1 and x in (1, 2): return (230, 190, 40) if x == 1 else (20, 16, 10)
        if k == "north" and y == 3: return (90, 50, 40)                              # 입 선
        return scale(k, x, y, w, h)
    paint(T, 0, 0, 7, 5, 7, head)
    paint(T, 28, 0, 1, 1, 3, lambda k, x, y, w, h: (196, 40, 50))
    paint(T, 0, 12, 6, 6, 6, scale)
    paint(T, 24, 12, 3, 3, 6, scale)
    save(T, "giant_serpent")
    from serpent_skins import paint_skin; paint_skin("giant_serpent")   # 무늬는 serpent_skins.py


# ------------------------------------------------------------------ 거대 두꺼비
TOAD, TOAD_D, WART, TBELLY = (122, 96, 60), (86, 66, 40), (156, 128, 80), (204, 192, 152)


def toad():
    T = Tex(64, 64, 9111)
    def skin(k, x, y, w, h):
        if k == "bottom": return TBELLY
        if (x * 7 + y * 11) % 13 == 0: return WART                                  # 사마귀 같은 돌기
        if (x * 5 + y * 3) % 17 == 0: return (190, 170, 60)                           # 노란 독샘
        return TOAD if (x + y) % 3 else TOAD_D
    paint(T, 0, 0, 14, 9, 14, skin)
    def head(k, x, y, w, h):
        if k == "north" and y == 4: return (60, 40, 30)                              # 넓적한 입
        if k == "bottom": return TBELLY
        return skin(k, x, y, w, h)
    paint(T, 0, 23, 12, 6, 5, head)
    def eye(k, x, y, w, h):
        if k == "bottom": return TOAD
        if k == "top": return TOAD_D
        return (20, 16, 10) if x == 1 else (212, 172, 40)
    paint(T, 34, 23, 3, 2, 3, eye)
    paint(T, 46, 23, 3, 5, 3, lambda k, x, y, w, h: TBELLY if y >= 4 else skin(k, x, y, w, h))
    paint(T, 0, 34, 4, 5, 8, skin)
    paint(T, 24, 34, 2, 1, 1, lambda k, x, y, w, h: (214, 110, 130))
    save(T, "giant_toad")


# ------------------------------------------------------------------ 아이템
def items():
    def blob(seed, fn, outline_col=(30, 30, 36)):
        T = Tex(16, 16, seed)
        for x in range(16):
            for y in range(16):
                c = fn(x, y)
                if c: T.px(x, y, c, 4)
        outline(T, outline_col)
        return T.img
    save_item("son_gaksi_daenggi", blob(9201, lambda x, y: (RED if (x + y) % 4 else tone(RED, -40)) if (abs(x - (6 + 3 * math.sin(y * 0.5))) < 2 and 1 <= y <= 14) or (y in (1, 2) and 3 <= x <= 12) else None))
    def gat(x, y):
        if 9 <= y <= 10 and 1 <= x <= 14: return (30, 28, 30)                         # 넓은 양태
        if 3 <= y <= 8 and 5 <= x <= 10: return (40, 38, 42) if (x + y) % 3 else (60, 58, 64)
        if y == 11 and x in (4, 11): return (120, 90, 60)                             # 갓끈
        if 12 <= y <= 14 and x in (4, 11): return (120, 90, 60)
        return None
    save_item("mongdal_gat", blob(9202, gat))
    def knot(x, y):
        d = math.hypot(x - 7.5, y - 7.5)
        if 2.5 < d < 5.2 and x < 8: return RED
        if 2.5 < d < 5.2: return (40, 38, 42)
        if abs(x - 7.5) < 1.2 and y > 11: return (200, 160, 60)                       # 매듭 끝 술
        return None
    save_item("tied_knot", blob(9203, knot))
    save_item("broom_tassel", blob(9204, lambda x, y: ((SORG if x % 2 else SORG_D) if abs(x - 7.5) < 1.5 + (y - 2) * 0.35 and 2 <= y <= 14 else None) if y > 4 else ((130, 100, 56) if abs(x - 7.5) < 2 and y >= 2 else None)))
    def shoe(x, y):
        if 8 <= y <= 12 and 2 <= x <= 13 and not (y == 8 and x > 9): return (120, 92, 52) if (x + y) % 3 else (96, 72, 40)
        if 6 <= y <= 7 and 2 <= x <= 7: return (140, 110, 64)
        return None
    save_item("ampaengi_shoe", blob(9205, shoe))
    def sieve(x, y):
        d = math.hypot(x - 7.5, y - 7.5)
        if 5.2 < d < 7.2: return (176, 140, 84)                                       # 쳇바퀴
        if d <= 5.2: return (90, 74, 50) if (x % 2 == 0 or y % 2 == 0) else None      # 촘촘한 쳇불 (구멍)
        return None
    save_item("sieve", blob(9206, sieve))
    def pouch(x, y):
        if 1 <= y <= 3 and 6 <= x <= 9: return (90, 70, 60)                           # 졸라맨 주둥이
        dx, dy = (x - 7.5) / 6.0, (y - 9.5) / 5.5
        if dx * dx + dy * dy <= 1 and y >= 4: return AGWI if (x + y) % 4 else AGWI_D
        return None
    save_item("agwi_pouch", blob(9207, pouch))
    save_item("jangseung_wood", blob(9208, lambda x, y: (WOOD if (x * 3 + y // 2) % 5 else WOOD_D) if 2 <= x <= 13 and 4 <= y <= 11 else ((176, 146, 106) if 2 <= x <= 13 and y in (3, 12) else None)))
    def gourd(x, y):
        dx, dy = (x - 7.5) / 6.5, (y - 9.0) / 4.5
        if dx * dx + dy * dy <= 1 and y >= 6:
            return (120, 90, 50) if (x + y * 2) % 9 == 0 else ((204, 172, 112) if y > 7 else (230, 210, 160))
        return None
    save_item("gaekgwi_gourd", blob(9209, gourd))
    def liver(x, y):   # 토끼 간: 두 엽으로 갈라진 검붉은 간 (무늬 없이 위쪽만 살짝 밝게)
        a = ((x - 5.5) / 4.6) ** 2 + ((y - 8.0) / 4.0) ** 2 <= 1
        b = ((x - 10.0) / 3.8) ** 2 + ((y - 9.0) / 3.4) ** 2 <= 1
        if not (a or b): return None
        if y <= 5: return (178, 52, 56)
        return (150, 36, 44) if y <= 9 else (118, 26, 36)
    save_item("rabbit_liver", blob(9210, liver))
    save_item("giant_centipede_fang", blob(9211, lambda x, y: ((226, 166, 44) if y < 10 else (60, 30, 28)) if abs(x - (4 + y * 0.6)) < 1.6 - y * 0.05 and 1 <= y <= 14 else None))
    save_item("giant_serpent_slough", blob(9212, lambda x, y: ((220, 210, 180) if (x + y) % 3 else (180, 168, 140)) if abs(y - (7.5 + 3.5 * math.sin(x * 0.6))) < 2.2 and 1 <= x <= 14 else None, (120, 110, 90)))
    def venom(x, y):
        dx, dy = (x - 7.5) / 5.0, (y - 9.5) / 5.0
        if dx * dx + dy * dy <= 1 or (abs(x - 7.5) < 2 - (6 - y) * 0.3 and 2 <= y <= 6): return (170, 190, 70) if (x + y) % 4 else (210, 220, 120)
        return None
    save_item("giant_toad_venom", blob(9213, venom))
    for name, base, dark, spot in (("son_gaksi", SOBOK, HAIR, RED), ("mongdal_ghost", SOBOK, HAIR, (40, 44, 92)),
                                   ("broom_dokkaebi", SORG, BAMBOO_D, (250, 240, 200)), ("ampaengi", IMP, IMP_D, (255, 236, 110)),
                                   ("agwi", AGWI, VEIN, (255, 210, 60)), ("jangseung", WOOD, (40, 36, 34), (190, 40, 36)),
                                   ("gaekgwi", HEMP, STRAW_D, (204, 172, 112)), ("byeoljubu", SHELL, SHELL_D, TSKIN),
                                   ("giant_centipede", (52, 30, 30), (192, 70, 32), (226, 166, 44)),
                                   ("giant_serpent", SNAKE, NET, BELLY), ("giant_toad", TOAD, TOAD_D, (190, 170, 60))):
        save_item(f"{name}_spawn_egg", egg(name, base, dark, spot))


# ------------------------------------------------------------------ 데이터
def data():
    def drop(item, lo, hi, loot_lo=0, loot_hi=1, chance=None):
        pool = {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": loot_lo, "max": loot_hi}}]}]}
        if chance:
            pool["conditions"] = [{"condition": "minecraft:random_chance_with_enchanted_bonus", "enchantment": "minecraft:looting",
                                   "unenchanted_chance": chance, "enchanted_chance": {"type": "minecraft:linear", "base": chance + 0.05, "per_level_above_first": 0.05}}]
        return pool

    def loot(name, pools):
        wjson(os.path.join(D, "loot_table", "entities", f"{name}.json"), {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{name}"})
    loot("son_gaksi", [drop(f"{NS}:son_gaksi_daenggi", 0, 1), drop("minecraft:string", 0, 1)])
    loot("mongdal_ghost", [drop(f"{NS}:mongdal_gat", 0, 1), drop("minecraft:bone", 0, 1)])
    loot("broom_dokkaebi", [drop(f"{NS}:broom_tassel", 1, 2), drop("minecraft:stick", 0, 2)])
    loot("ampaengi", [drop(f"{NS}:ampaengi_shoe", 0, 1), drop("minecraft:leather", 0, 1, 0, 0)])
    loot("agwi", [drop(f"{NS}:agwi_pouch", 1, 1, 0, 0, chance=0.15), drop("minecraft:rotten_flesh", 0, 2)])
    loot("jangseung", [drop(f"{NS}:jangseung_wood", 1, 2), drop("minecraft:stick", 1, 3)])
    loot("gaekgwi", [drop(f"{NS}:gaekgwi_gourd", 0, 1), drop("minecraft:bowl", 0, 1, 0, 0)])
    loot("byeoljubu", [drop("minecraft:turtle_scute", 1, 2), drop("minecraft:kelp", 0, 2)])
    # 토끼 간: 바닐라 토끼 (전역 전리품 수정자로 덧붙임) · 잭알로프 (folk4 전리품에 직접) — 플레이어가 잡을 때 5%
    liver = {"rolls": 1, "conditions": [{"condition": "minecraft:killed_by_player"},
                                        {"condition": "minecraft:random_chance_with_enchanted_bonus", "enchantment": "minecraft:looting",
                                         "unenchanted_chance": 0.05, "enchanted_chance": {"type": "minecraft:linear", "base": 0.07, "per_level_above_first": 0.02}}],
             "entries": [{"type": "minecraft:item", "name": f"{NS}:rabbit_liver"}]}
    wjson(os.path.join(D, "loot_table", "inject", "rabbit_liver.json"), {"type": "minecraft:entity", "pools": [liver]})
    wjson(os.path.join(D, "loot_modifiers", "rabbit_liver.json"), {"type": "neoforge:add_table",
          "conditions": [{"condition": "neoforge:loot_table_id", "loot_table_id": "minecraft:entities/rabbit"}], "table": f"{NS}:inject/rabbit_liver"})
    glm = os.path.join(os.path.dirname(D), "neoforge", "loot_modifiers", "global_loot_modifiers.json")
    g = json.load(open(glm, encoding="utf-8"))
    if f"{NS}:rabbit_liver" not in g["entries"]: g["entries"].append(f"{NS}:rabbit_liver")
    wjson(glm, g)
    jp = os.path.join(D, "loot_table", "entities", "jackalope.json")
    j = json.load(open(jp, encoding="utf-8"))
    j["pools"] = [x for x in j["pools"] if not any(e.get("name") == f"{NS}:rabbit_liver" for e in x["entries"])] + [liver]
    wjson(jp, j)
    wjson(os.path.join(D, "tags", "worldgen", "structure", "yonggung.json"), {"values": [f"{NS}:yonggung"]})
    loot("giant_centipede", [drop(f"{NS}:giant_centipede_fang", 0, 1), drop("minecraft:spider_eye", 0, 1)])
    loot("giant_serpent", [drop(f"{NS}:giant_serpent_slough", 1, 1, 0, 0, chance=0.3), drop("minecraft:leather", 0, 1)])
    loot("giant_toad", [drop(f"{NS}:giant_toad_venom", 0, 1), drop("minecraft:slime_ball", 0, 2)])

    def spawn(mob, biomes, w, lo=1, hi=1):
        wjson(os.path.join(D, "neoforge", "biome_modifier", f"add_{mob}_spawns.json"), {
            "type": "neoforge:add_spawns", "biomes": biomes, "spawners": {"type": f"{NS}:{mob}", "weight": w, "minCount": lo, "maxCount": hi}})
    b = lambda *names: [f"minecraft:{n}" for n in names]
    spawn("son_gaksi", b("forest", "birch_forest", "dark_forest", "flower_forest", "plains", "cherry_grove", "meadow"), 8)
    spawn("mongdal_ghost", b("forest", "birch_forest", "dark_forest", "taiga", "plains", "old_growth_birch_forest"), 7)
    spawn("broom_dokkaebi", b("plains", "sunflower_plains", "meadow", "savanna", "forest", "snowy_plains"), 7)
    spawn("ampaengi", b("plains", "snowy_plains", "meadow", "forest", "birch_forest", "taiga", "snowy_taiga"), 9, 1, 2)
    spawn("agwi", b("dark_forest", "swamp", "old_growth_spruce_taiga", "badlands", "desert", "plains"), 7)
    spawn("jangseung", b("plains", "meadow", "windswept_hills", "windswept_forest", "cherry_grove", "savanna"), 3)
    spawn("gaekgwi", b("plains", "desert", "savanna", "taiga", "forest", "windswept_hills", "badlands"), 7)
    spawn("byeoljubu", b("river", "beach", "swamp", "mangrove_swamp", "stony_shore"), 6)
    spawn("giant_centipede", b("dark_forest", "jungle", "bamboo_jungle", "lush_caves", "dripstone_caves", "old_growth_spruce_taiga"), 6)
    spawn("giant_serpent", b("plains", "forest", "meadow", "taiga", "birch_forest", "cherry_grove"), 4)
    spawn("giant_toad", b("swamp", "mangrove_swamp", "river"), 8)

    wjson(os.path.join(D, "recipe", "tied_knot.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
          "ingredients": [f"{NS}:son_gaksi_daenggi", f"{NS}:mongdal_gat"], "result": {"id": f"{NS}:tied_knot", "count": 1}})
    wjson(os.path.join(D, "recipe", "sieve.json"), {"type": "minecraft:crafting_shaped", "category": "misc",
          "pattern": [" S ", "SWS", " S "], "key": {"S": "minecraft:stick", "W": "minecraft:string"}, "result": {"id": f"{NS}:sieve", "count": 2}})

    fp = os.path.join(ROOT_DATA, "neoforge", "data_maps", "item", "furnace_fuels.json")
    fuels = json.load(open(fp, encoding="utf-8"))
    fuels["values"][f"{NS}:broom_tassel"] = {"burn_time": 50}                    # 0.25개 분량 (아이템 1개 = 200틱)
    wjson(fp, fuels)

    ghosts = [f"{NS}:{n}" for n in ("son_gaksi", "mongdal_ghost", "gaekgwi", "agwi", "egg_ghost", "water_ghost", "ghost_sailor", "dead_captain")]
    wjson(os.path.join(D, "tags", "entity_type", "ghosts.json"), {"replace": False, "values": [{"id": g, "required": False} for g in ghosts]})
    up = os.path.join(ROOT_DATA, "minecraft", "tags", "entity_type", "undead.json")
    und = json.load(open(up, encoding="utf-8"))
    for g in (f"{NS}:son_gaksi", f"{NS}:mongdal_ghost", f"{NS}:gaekgwi", f"{NS}:agwi"):
        if g not in und["values"]: und["values"].append(g)
    wjson(up, und)


LANG = {  # 키: (한국어, 영어)
    "entity.animalfolklore.son_gaksi": ("손각시", "Son-gaksi"),
    "entity.animalfolklore.mongdal_ghost": ("몽달귀신", "Mongdal Ghost"),
    "entity.animalfolklore.broom_dokkaebi": ("빗자루 도깨비", "Broom Dokkaebi"),
    "entity.animalfolklore.ampaengi": ("암팽이", "Ampaengi"),
    "entity.animalfolklore.agwi": ("아귀", "Agwi"),
    "entity.animalfolklore.jangseung": ("장승", "Jangseung"),
    "entity.animalfolklore.gaekgwi": ("객귀", "Gaekgwi"),
    "entity.animalfolklore.byeoljubu": ("별주부", "Byeoljubu"),
    "entity.animalfolklore.giant_centipede": ("거대 지네", "Giant Centipede"),
    "entity.animalfolklore.giant_serpent": ("거대 구렁이", "Giant Serpent"),
    "entity.animalfolklore.giant_toad": ("거대 두꺼비", "Giant Toad"),
    "item.animalfolklore.son_gaksi_daenggi": ("손각시의 붉은 댕기", "Son-gaksi's Red Ribbon"),
    "tooltip.animalfolklore.son_gaksi_daenggi.0": ("시집갈 날을 기다리며 땋은 머리에 매던 붉은 댕기", "A red hair ribbon she tied while waiting for her wedding day"),
    "item.animalfolklore.mongdal_gat": ("몽달귀신의 쓰지 못한 갓", "Mongdal's Unworn Gat"),
    "tooltip.animalfolklore.mongdal_gat.0": ("장가가면 쓰려던 갓. 한 번도 써 보지 못했다", "The hat he meant to wear once married. Never worn"),
    "item.animalfolklore.tied_knot": ("이어진 매듭", "Tied Knot"),
    "tooltip.animalfolklore.tied_knot.0": ("붉은 댕기와 갓끈을 하나로 엮은 매듭", "A red ribbon and a hat string woven into one knot"),
    "tooltip.animalfolklore.tied_knot.1": ("손각시나 몽달귀신에게 쓰면 짝을 불러 영혼 결혼식을 올려 준다", "Use on a son-gaksi or mongdal ghost to call its match and hold a spirit wedding"),
    "item.animalfolklore.broom_tassel": ("빗자루 술", "Broom Tassel"),
    "tooltip.animalfolklore.broom_tassel.0": ("닳고 닳은 수숫대 빗자루 끝", "The worn-out sorghum tip of an old broom"),
    "tooltip.animalfolklore.broom_tassel.1": ("땔감으로 쓸 수 있다 (하나에 물건 0.25개를 굽는다)", "Burns as fuel (smelts 0.25 items each)"),
    "item.animalfolklore.ampaengi_shoe": ("암팽이의 신발 한 짝", "Ampaengi's Stolen Shoe"),
    "tooltip.animalfolklore.ampaengi_shoe.0": ("설날 밤 누군가의 집에서 훔쳐 온 신 한 짝", "One shoe stolen from somebody's house on New Year's night"),
    "item.animalfolklore.sieve": ("체", "Sieve"),
    "tooltip.animalfolklore.sieve.0": ("구멍이 촘촘한 체. 쓰면 앞으로 던진다", "A fine-meshed sieve. Use to toss it ahead"),
    "tooltip.animalfolklore.sieve.1": ("암팽이는 체를 보면 구멍을 세느라 꼼짝하지 못한다", "An ampaengi that sees a sieve can't stop counting its holes"),
    "item.animalfolklore.agwi_pouch": ("아귀의 가죽 주머니", "Agwi's Hide Pouch"),
    "tooltip.animalfolklore.agwi_pouch.0": ("음식만 넣을 수 있다 (꾸러미처럼 넣고 꺼낸다)", "Holds food only (works like a bundle)"),
    "tooltip.animalfolklore.agwi_pouch.1": ("배가 조금이라도 고프면 안의 음식을 저절로 꺼내 먹는다", "Eats food from inside whenever you're even a little hungry"),
    "item.animalfolklore.jangseung_wood": ("장승의 오래된 목재", "Old Jangseung Wood"),
    "tooltip.animalfolklore.jangseung_wood.0": ("마을 어귀를 지키던 장승에서 떨어진 단단한 나무", "Hard wood from a jangseung that guarded the village road"),
    "item.animalfolklore.gaekgwi_gourd": ("객귀의 헌 바가지", "Gaekgwi's Old Gourd Bowl"),
    "tooltip.animalfolklore.gaekgwi_gourd.0": ("밥을 담아 내던지던 금 간 바가지", "A cracked gourd bowl once tossed out with rice in it"),
    "item.animalfolklore.rabbit_liver": ("토끼 간", "Rabbit Liver"),
    "tooltip.animalfolklore.rabbit_liver.0": ("용왕의 병을 고친다는 바로 그 간", "The very liver said to cure the Dragon King"),
    "tooltip.animalfolklore.rabbit_liver.1": ("토끼·잭알로프가 드물게 떨군다. 별주부가 애타게 찾는다", "Rarely dropped by rabbits and jackalopes. The Byeoljubu longs for it"),
    "message.animalfolklore.byeoljubu.ask_foot": ("별주부: 뭍의 손님, 용왕님 병환에 쓸 토끼발이 필요하오. 하나만 구해다 주시겠소? (%s/%s)", "Byeoljubu: Land-walker, I need a rabbit's foot for the Dragon King's illness. Could you bring me one? (%s/%s)"),
    "message.animalfolklore.byeoljubu.ask_foot_more": ("별주부: 토끼발이 아직 모자라오. (%s/%s)", "Byeoljubu: Still not enough rabbit's feet. (%s/%s)"),
    "message.animalfolklore.byeoljubu.got_foot": ("별주부: 고맙소! 용궁의 영약으로 갚겠소. (%s/%s)", "Byeoljubu: Thank you! Take this palace elixir. (%s/%s)"),
    "message.animalfolklore.byeoljubu.got_foot_last": ("별주부: 이것으로 발은 다 모였소. 영약을 받으시오. (%s/%s)", "Byeoljubu: That's all the feet. Take this elixir. (%s/%s)"),
    "message.animalfolklore.byeoljubu.ask_liver": ("별주부: 실은… 용왕님 병에는 토끼의 간이 있어야 하오. 토끼 간을 구하거든 들고 나를 찾아 주시오.", "Byeoljubu: In truth… the King's illness needs a rabbit's liver. Bring one to me in your hand."),
    "message.animalfolklore.byeoljubu.liver_thanks": ("별주부: 아아, 토끼 간이로구려! 지금 내게는 드릴 것이 없으니 용궁으로 모시고 싶소.", "Byeoljubu: Ah, a rabbit's liver! I have nothing to give you now, so let me take you to the Dragon Palace."),
    "message.animalfolklore.byeoljubu.declined": ("별주부: 그렇다면 마음이 바뀌면 다시 찾아 주시오.", "Byeoljubu: Then come back if you change your mind."),
    "message.animalfolklore.byeoljubu.no_palace": ("별주부: 이런, 가까운 바다에 용궁이 보이지 않소… 깊은 바다 가까이에서 다시 불러 주시오.", "Byeoljubu: Hm, I can't find a Dragon Palace in nearby seas… call me again closer to the deep ocean."),
    "message.animalfolklore.byeoljubu.king_thanks": ("용왕: 먼 길을 왔구나, 뭍의 손님. 그 간 덕에 내 병이 나았노라. 참으로 고맙도다!", "Dragon King: You came a long way, land-walker. Your liver has cured me. I am truly grateful!"),
    "message.animalfolklore.byeoljubu.king_reward": ("용왕: 이 영약 셋과 내 거북선을 받거라. 바다가 늘 너를 반기리라.", "Dragon King: Take these three elixirs and my turtle ship. The sea will always welcome you."),
    "message.animalfolklore.byeoljubu.done": ("별주부: 덕분에 용왕님이 쾌차하셨소. 은혜는 잊지 않겠소.", "Byeoljubu: Thanks to you the King has recovered. I won't forget it."),
    "screen.animalfolklore.byeoljubu_invite.title": ("별주부의 초대", "The Byeoljubu's Invitation"),
    "screen.animalfolklore.byeoljubu_invite.body": ("지금은 드릴 보상이 없으니 용궁으로 모시겠소. 함께 가시겠소? (가까운 용궁으로 곧장 옮겨집니다)", "I have no reward for you now, so let me take you to the Dragon Palace. Will you come? (You will be moved straight to the nearest palace)"),
    "item.animalfolklore.giant_centipede_fang": ("거대 지네의 독니", "Giant Centipede Fang"),
    "tooltip.animalfolklore.giant_centipede_fang.0": ("끝에 독이 맺힌 갈고리 같은 독니", "A hooked fang with venom beading at the tip"),
    "item.animalfolklore.giant_serpent_slough": ("거대 구렁이의 허물", "Giant Serpent Slough"),
    "tooltip.animalfolklore.giant_serpent_slough.0": ("업구렁이가 벗어 둔 허물. 지니면 재물이 든다는 말이 있다", "Skin shed by a house serpent. Said to bring wealth"),
    "item.animalfolklore.giant_toad_venom": ("거대 두꺼비의 독 점액", "Giant Toad Venom"),
    "tooltip.animalfolklore.giant_toad_venom.0": ("두꺼비 등의 독샘에서 짜낸 끈적한 점액", "Sticky venom squeezed from a toad's back glands"),
    "message.animalfolklore.lovelorn.wedding": ("두 영혼이 마주 서서 혼례를 올린다…", "Two spirits face each other and wed..."),
    "message.animalfolklore.ampaengi.shoe": ("암팽이가 신발을 잡아 뜯었다!", "The ampaengi tore at your shoes!"),
    "message.animalfolklore.gaekgwi.appeased": ("객귀가 밥을 먹고 고개를 숙인다. 이제 물러갈 것이다", "The gaekgwi eats, bows its head, and will now leave"),
}
for _n, _ko, _en in (("son_gaksi", "손각시", "Son-gaksi"), ("mongdal_ghost", "몽달귀신", "Mongdal Ghost"), ("broom_dokkaebi", "빗자루 도깨비", "Broom Dokkaebi"),
                     ("ampaengi", "암팽이", "Ampaengi"), ("agwi", "아귀", "Agwi"), ("jangseung", "장승", "Jangseung"), ("gaekgwi", "객귀", "Gaekgwi"),
                     ("byeoljubu", "별주부", "Byeoljubu"), ("giant_centipede", "거대 지네", "Giant Centipede"),
                     ("giant_serpent", "거대 구렁이", "Giant Serpent"), ("giant_toad", "거대 두꺼비", "Giant Toad")):
    LANG[f"item.animalfolklore.{_n}_spawn_egg"] = (f"{_ko} 생성 알", f"{_en} Spawn Egg")


def lang():
    for code, i in (("ko_kr", 0), ("en_us", 1)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update({k: v[i] for k, v in LANG.items()})
        wjson(p, cur)


if __name__ == "__main__":
    son_gaksi(); mongdal(); gaekgwi(); agwi(); broom(); ampaengi(); jangseung(); byeoljubu(); centipede(); serpent(); toad()
    items(); data(); lang()
