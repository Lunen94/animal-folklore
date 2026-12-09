# 토르 텍스처 (WHumanoidModel THOR, 64x64): 날개 투구, 붉은 머리·수염, 불꽃 같은 눈, 짙은 올리브 가죽옷에 X자로 엇맨 가죽끈,
# 넓은 힘의 띠와 둥근 금 버클, 붉은 망토와 둥근 망토 고리, 가죽 팔목 보호대, 묠니르.
# 실행: python3 tools/thor_gen.py (그 뒤 thor_armor_gen.py로 2단계 갑옷 텍스처를 다시 만든다)
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import Tex
from sea_mobs_gen import paint
from wfolk_gen import save
from pattern_lib import soft, vnoise, tone

T = Tex(64, 64, 9701)
SKIN, SKIN_D = (222, 172, 132), (188, 136, 100)
HAIR, HAIR_D, HAIR_L = (176, 82, 34), (128, 54, 22), (214, 120, 56)
EYE, EYE_C = (255, 196, 80), (255, 240, 180)
TUNIC, TUNIC_D = (84, 90, 56), (60, 64, 40)
STRAP, STRAP_D = (110, 70, 38), (78, 48, 26)
STEEL, STEEL_D, STEEL_L = (168, 172, 182), (112, 116, 128), (214, 218, 228)
GOLD, GOLD_D, GOLD_L = (214, 170, 66), (150, 110, 36), (248, 220, 130)
RED, RED_D = (172, 44, 34), (120, 28, 24)
FEATHER, FEATHER_D = (240, 240, 244), (190, 194, 204)
BOOT = (70, 46, 30)


def hair(x, y, s=1):
    n = vnoise(x * 0.6, y * 0.25, 1.8, 9701 + s)                                  # 아래로 흐르는 머릿결
    return HAIR_L if n > 0.75 else HAIR_D if n < 0.25 else HAIR


def head(k, x, y, w, h):
    if k == "north":
        if y in (0, 1): return hair(x, y)                                           # 앞머리 (투구 밑)
        if y == 2 and x in (1, 2, 5, 6): return HAIR_D                               # 짙은 눈썹
        if y == 3 and x in (1, 2, 5, 6): return EYE_C if x in (2, 5) else EYE      # 불꽃 같은 눈
        if y == 4 and x in (3, 4): return SKIN_D                                     # 코
        if x in (0, 7) and y >= 2: return hair(x, y)                                 # 구레나룻
        return SKIN
    if k == "bottom": return HAIR_D
    if k in ("west", "east") and y >= 2 and ((x >= 5) if k == "west" else (x <= 2)) and y <= 4: return SKIN   # 귀 옆 살짝
    return hair(x, y, 2)                                                             # 등까지 흐르는 머리
paint(T, 0, 0, 8, 8, 8, head)


def body(k, x, y, w, h):
    if k in ("north", "south") and y <= 8:                                           # X자로 엇맨 가죽끈
        d1, d2 = x - y * 0.85, (w - 1 - x) - y * 0.85
        if abs(d1) < 1.0 or abs(d2) < 1.0: return STRAP if (x + y) % 4 else STRAP_D
    if k == "north" and y == 0: return TUNIC_D
    return soft(TUNIC, x, y, 6, 3.0, 9702)
paint(T, 16, 16, 8, 12, 4, body)
paint(T, 40, 16, 4, 12, 4, lambda k, x, y, w, h: soft(TUNIC_D, x, y, 5, 2.0, 9703) if y < 3 and k != "bottom" else (SKIN if (y < 10 or k == "bottom") else SKIN_D))   # 짧은 소매, 굵은 맨팔
paint(T, 0, 16, 4, 12, 4, lambda k, x, y, w, h: BOOT if (y >= 8 or k == "bottom") else soft((92, 70, 50), x, y, 5, 2.0, 9704))   # 바지와 가죽 장화


def helm(k, x, y, w, h):
    if k == "north" and x == 4 and y >= 1: return STEEL_D                           # 코가리개
    if k in ("north", "south", "west", "east") and y == h - 1: return GOLD_D        # 금테
    if k == "top": return soft(STEEL, x, y, 5, 3.0, 9705) if (x + y) % 9 else STEEL_L
    return soft(STEEL, x, y, 5, 3.0, 9706)
paint(T, 0, 32, 9, 3, 9, helm)
wing = lambda k, x, y, w, h: FEATHER_D if (k in ("west", "east") and x == w - 1) else FEATHER    # 흰 깃, 끝은 잿빛
paint(T, 36, 32, 1, 5, 4, wing)
paint(T, 46, 32, 1, 3, 3, wing)


def beard(k, x, y, w, h, s):
    if k == "top": return HAIR_D
    n = vnoise(x * 0.8, y * 0.3, 1.5, 9710 + s)                                   # 굽이치는 수염결 (세로 결, 줄무늬는 아님)
    return HAIR_L if n > 0.72 else HAIR_D if n < 0.22 else HAIR
paint(T, 0, 44, 8, 4, 2, lambda k, x, y, w, h: (SKIN if (k == "north" and y == 0 and 2 <= x <= 5) else beard(k, x, y, w, h, 1)))   # 볼·턱 (입 위는 살갗)
paint(T, 20, 44, 6, 3, 2, lambda k, x, y, w, h: beard(k, x, y, w, h, 2))
paint(T, 36, 44, 3, 2, 2, lambda k, x, y, w, h: beard(k, x, y, w, h, 3))
paint(T, 46, 44, 6, 1, 1, lambda k, x, y, w, h: HAIR_D)                             # 콧수염


def cape(k, x, y, w, h, s):
    if k == "north": return RED_D                                                    # 안감
    return soft(RED, x, y, 4, 4.0, 9720 + s)
paint(T, 0, 50, 10, 10, 1, lambda k, x, y, w, h: cape(k, x, y, w, h, 1))
paint(T, 22, 50, 11, 10, 1, lambda k, x, y, w, h: None if (k == "south" and y == h - 1 and x % 3 == 0) else cape(k, x, y, w, h, 2))   # 끝단이 살짝 해짐
paint(T, 46, 50, 3, 3, 1, lambda k, x, y, w, h: (GOLD_L if (x == 1 and y == 1) else GOLD if k == "north" else GOLD_D))   # 둥근 망토 고리·버클


def belt(k, x, y, w, h):
    if k in ("top", "bottom"): return STRAP_D
    return GOLD_D if y == 0 else soft(STRAP, x, y, 4, 2.0, 9730)                     # 금테 두른 넓은 가죽 띠
paint(T, 32, 0, 9, 2, 5, belt)
paint(T, 32, 7, 5, 4, 5, lambda k, x, y, w, h: STRAP_D if y in (0, h - 1) else soft(STRAP, x, y, 4, 2.0, 9731))   # 팔목 보호대
paint(T, 60, 32, 1, 10, 1, lambda k, x, y, w, h: (110, 74, 40) if y % 3 else (80, 52, 28))   # 가죽 감은 자루
paint(T, 46, 38, 5, 3, 3, lambda k, x, y, w, h: STEEL_L if (k == "top") else soft(STEEL, x, y, 4, 2.0, 9732) if (x not in (0, w - 1)) else STEEL_D)   # 묠니르 머리
save(T, "thor")
