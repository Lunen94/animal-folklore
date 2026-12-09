# 로키 텍스처 (WHumanoidModel LOKI, 64x64): 삐죽 솟은 붉은 머리, 뾰족한 귀, 비웃는 입꼬리와 초록 눈,
# 금빛 덩굴무늬를 수놓은 청록 장포(높은 깃·앞섶 금테·소맷부리), 매듭지은 금빛 띠, 짙은 녹색 짧은 망토.
# 실행: python3 tools/loki_gen.py
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import Tex
from sea_mobs_gen import paint
from wfolk_gen import save
from pattern_lib import soft, vnoise

T = Tex(64, 64, 9615)
SKIN, SKIN_D = (230, 200, 170), (196, 160, 130)
HAIR, HAIR_D, HAIR_L = (212, 92, 34), (156, 58, 22), (244, 140, 64)
EYE = (120, 200, 70)
TEAL, TEAL_D, TEAL_L = (36, 112, 98), (22, 74, 66), (56, 140, 120)
GOLD, GOLD_D = (214, 176, 76), (160, 124, 44)
CAPE, CAPE_D = (30, 84, 60), (20, 58, 42)
BOOT = (54, 38, 28)

# 수놓은 덩굴무늬 한 송이 (3x3): 소용돌이 모양
CURL = ["GG.", "G.G", ".GG"]


def hair(x, y, s=0):
    n = vnoise(x * 0.7, y * 0.5, 1.6, 9615 + s)
    return HAIR_L if n > 0.74 else HAIR_D if n < 0.24 else HAIR


def head(k, x, y, w, h):
    if k == "north":
        if y in (0, 1): return hair(x, y)
        if y == 2 and x in (1, 2): return HAIR_D if x == 1 else SKIN                 # 치켜 올라간 눈썹
        if y == 2 and x in (5, 6): return HAIR_D if x == 6 else SKIN
        if y == 3 and x in (1, 2, 5, 6): return EYE if x in (2, 5) else (240, 236, 224)
        if y == 4 and x == 4: return SKIN_D
        if y == 5 and x in (2, 3, 4): return (110, 40, 40)                            # 한쪽으로 올라간 입꼬리
        if y == 5 and x == 5: return SKIN_D
        if y == 4 and x == 5: return (110, 40, 40)
        if x in (0, 7) and y <= 4: return hair(x, y, 1)
        return SKIN
    if k == "bottom": return SKIN
    if k in ("west", "east") and 2 <= y <= 6 and ((x >= 5) if k == "west" else (x <= 2)): return SKIN
    return hair(x, y, 2)
paint(T, 0, 0, 8, 8, 8, head)
paint(T, 0, 32, 9, 2, 9, lambda k, x, y, w, h: None if k == "bottom" else hair(x, y, 3))
paint(T, 36, 32, 2, 4, 2, lambda k, x, y, w, h: HAIR_L if y == 0 else hair(x, y, 4))
paint(T, 44, 32, 1, 3, 1, lambda k, x, y, w, h: SKIN if y else SKIN_D)


def robe(x, y, s):
    return soft(TEAL, x, y, 5, 3.0, 9620 + s)


def curl(x, y, cx, cy):
    u, v = x - cx, y - cy
    return 0 <= u < 3 and 0 <= v < 3 and CURL[v][u] == "G"


def body(k, x, y, w, h):
    if k == "north":
        if x in (3, 4): return GOLD if x == 4 else TEAL_D                           # 여민 앞섶과 금테
        if curl(x, y, 0, 1) or curl(x, y, 5, 1) or curl(x, y, 5, 5): return GOLD    # 가슴의 수놓은 덩굴
        if y == 0: return GOLD_D
    if k == "south" and curl(x, y, 2, 2): return GOLD
    return robe(x, y, 1)
paint(T, 16, 16, 8, 12, 4, body)


def arm(k, x, y, w, h):
    if y >= 10 or k == "bottom": return SKIN                                       # 손
    if y in (8, 9): return GOLD if y == 8 else GOLD_D                              # 금빛 소맷부리
    if k in ("west", "east") and curl(x, y, 0, 3): return GOLD                      # 소매의 덩굴
    return robe(x, y, 2)
paint(T, 40, 16, 4, 12, 4, arm)
paint(T, 0, 16, 4, 12, 4, lambda k, x, y, w, h: BOOT if (y >= 8 or k == "bottom") else soft(TEAL_D, x, y, 4, 2.0, 9623))
paint(T, 0, 43, 8, 3, 1, lambda k, x, y, w, h: GOLD if y == 0 else (TEAL_L if k == "north" else TEAL))   # 높은 깃 (끝단 금)
paint(T, 18, 43, 1, 3, 4, lambda k, x, y, w, h: GOLD if y == 0 else TEAL_L)


def coat(k, x, y, w, h):
    if k == "bottom": return None
    if y == h - 1: return GOLD                                                     # 금빛 단
    if k == "north" and x in (4, 5): return GOLD if x == 4 else TEAL_D             # 앞자락 트임
    if k in ("west", "east") and curl(x, y, 1, 3): return GOLD
    return robe(x, y, 3)
paint(T, 0, 50, 9, 9, 5, coat)
paint(T, 28, 50, 9, 2, 5, lambda k, x, y, w, h: soft(GOLD, x, y, 4, 2.0, 9625) if y == 0 else GOLD_D)   # 금빛 띠
paint(T, 56, 50, 2, 2, 1, lambda k, x, y, w, h: GOLD)
paint(T, 56, 53, 1, 5, 1, lambda k, x, y, w, h: GOLD if y < 4 else GOLD_D)
paint(T, 40, 38, 10, 11, 1, lambda k, x, y, w, h: GOLD if (k == "south" and (y == h - 1 or x in (0, w - 1))) else (CAPE_D if k == "north" else soft(CAPE, x, y, 4, 3.0, 9626)))
save(T, "loki")
