# 펜리르 (norse/client/FenrirModel.java, 128x64) · 헬 (WHumanoidModel HEL_GODDESS, 64x64) 텍스처.
# 실행: python3 tools/fenrir_hel_gen.py   (norse_gen.bosses() 도 이걸 부른다)
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import Tex
from sea_mobs_gen import paint
from wfolk_gen import save
from pattern_lib import vnoise, tone, mix


def fenrir():
    """검푸른 긴 털(결 따라 흐르는 음영, 등은 짙고 배는 옅게), 타오르는 주황 눈, 흰 이빨, 쇠고리."""
    T = Tex(128, 64, 9613)
    FUR, FUR_D, FUR_L = (34, 38, 56), (18, 20, 32), (78, 90, 122)
    BELLY = (58, 64, 86)
    EYE, EYE_D, FANG, IRON = (255, 176, 40), (200, 90, 20), (232, 228, 214), (128, 130, 142)

    def fur(k, x, y, h, salt):
        n = vnoise(x * 0.9, y * 0.3, 1.4, 9613 + salt)                             # 결 따라 흐르는 긴 털
        if k == "bottom": return tone(BELLY, (n - 0.5) * 16)
        if k == "top": c = FUR_D
        else: c = mix(FUR_D, FUR, min(1.0, y / max(1, h - 1) * 1.6))               # 등쪽은 짙고 아래로 갈수록 옅게
        if n > 0.72: c = mix(c, FUR_L, 0.55)                                       # 달빛 받은 털 끝
        return tone(c, (n - 0.5) * 14)

    paint(T, 0, 0, 7, 9, 9, lambda k, x, y, w, h: fur(k, x, y, h, 1))              # 가슴
    paint(T, 32, 0, 5, 6, 9, lambda k, x, y, w, h: fur(k, x, y, h, 2))             # 허리
    def ruff(k, x, y, w, h):                                                       # 갈기: 아래 가장자리가 들쭉날쭉
        if k in ("north", "south", "west", "east") and y == h - 1 and (x * 5 + 3) % 3 == 0: return None
        return fur(k, x, y, h + 3, 3)
    paint(T, 60, 0, 9, 7, 5, ruff)
    paint(T, 88, 0, 5, 5, 5, lambda k, x, y, w, h: fur(k, x, y, h, 4))             # 목

    def skull(k, x, y, w, h):
        if k == "north":                                                           # 앞: 이마 아래 날카로운 눈
            if y == 3 and x in (0, 5): return EYE
            if y == 3 and x in (1, 4): return EYE_D
            if y == 2 and x in (0, 1, 4, 5): return FUR_D                           # 찌푸린 눈두덩
        if k in ("west", "east"):
            fx = (w - 1 - x) if k == "west" else x                                 # 0 이 앞쪽
            if y == 3 and fx == 0: return EYE
        return fur(k, x, y, h, 5)
    paint(T, 0, 20, 6, 6, 5, skull)
    def snout(k, x, y, w, h):
        if k == "north" and y == 0 and x in (0, 2): return (10, 10, 14)            # 코
        if k == "north" and y == 0 and x == 1: return (24, 24, 30)
        if k in ("west", "east") and y == h - 1: return FANG if x % 2 == 0 else (120, 30, 30)   # 드러난 윗니
        if k == "north" and y == h - 1: return FANG
        return fur(k, x, y, h + 4, 6)
    paint(T, 22, 20, 3, 3, 5, snout)
    paint(T, 38, 20, 3, 1, 5, lambda k, x, y, w, h: FANG if (k in ("top", "north") and x % 2 == 0) else (140, 40, 40) if k == "top" else FUR_D)   # 아래턱 (윗면은 이빨과 붉은 잇몸)
    paint(T, 54, 20, 2, 4, 1, lambda k, x, y, w, h: (70, 40, 50) if (k == "north" and y > 0 and x == 0) else fur(k, x, y, h, 7))   # 귀
    paint(T, 60, 20, 3, 6, 3, lambda k, x, y, w, h: fur(k, x, y, h + 3, 8))       # 앞 위팔
    paint(T, 72, 20, 2, 5, 2, lambda k, x, y, w, h: fur(k, x, y + 4, h + 4, 9))   # 앞 아래팔
    paint(T, 80, 20, 3, 1, 4, lambda k, x, y, w, h: (16, 16, 22) if k in ("bottom", "top") else ((200, 196, 186) if (k == "north" and x != 1) else FUR_D))   # 발 + 발톱
    paint(T, 94, 20, 4, 6, 4, lambda k, x, y, w, h: fur(k, x, y, h + 2, 10))      # 넓적다리
    paint(T, 110, 20, 2, 9, 2, lambda k, x, y, w, h: fur(k, x, y + 3, h + 3, 11)) # 정강이
    paint(T, 0, 34, 3, 3, 6, lambda k, x, y, w, h: fur(k, x, y, h, 12))           # 꼬리 뿌리
    paint(T, 18, 34, 4, 4, 8, lambda k, x, y, w, h: mix(fur(k, x, y, h, 13), FUR_L, 0.35) if (k == "south" or x >= 14) else fur(k, x, y, h, 13))   # 덥수룩한 꼬리 끝
    paint(T, 42, 34, 3, 1, 3, lambda k, x, y, w, h: IRON if (x + y) % 3 else (90, 92, 104))   # 발목 고리
    paint(T, 54, 34, 1, 5, 1, lambda k, x, y, w, h: IRON if y % 2 == 0 else (90, 92, 104))    # 끊어진 사슬
    save(T, "fenrir")


def hel():
    """이쁜 죽음의 여왕: 은빛 긴 머리, 왼쪽은 하얀 살결·오른쪽은 서리 낀 푸른 살결(가는 푸른 결), 보랏빛·청록 눈, 붉은 입술,
    붉은 드레스에 금빛 띠, 검은 털 망토, 검은 가지 관, 푸른 불꽃 보석 지팡이."""
    T = Tex(64, 64, 9616)
    SKIN, SKIN_S = (244, 228, 218), (226, 206, 198)
    FROST, FROST_S, VEIN = (168, 186, 206), (140, 158, 184), (80, 98, 140)
    HAIR, HAIR_S, HAIR_L = (222, 224, 234), (184, 184, 204), (246, 246, 252)
    RED, RED_D, RED_L, GOLD = (150, 22, 40), (92, 12, 28), (186, 40, 58), (222, 184, 80)
    FURC, FURL = (40, 34, 40), (92, 84, 96)
    ANT, CYAN, CYAN_D = (36, 30, 40), (120, 240, 250), (40, 150, 200)

    def hair(x, y, salt=0):
        n = vnoise(x * 1.3, y * 0.25, 1.0, 9616 + salt)                            # 세로로 흐르는 머릿결
        return HAIR_L if n > 0.75 else HAIR_S if n < 0.3 else HAIR

    def face(x, y):
        frost = x >= 4                                                              # 오른쪽(보는 이의 오른쪽) 반은 서리
        if y == 0 or (y == 1 and x in (0, 1, 6, 7)) or x in (0, 7) and y < 6: return hair(x, y)   # 앞머리와 옆머리
        if y == 2 and x in (1, 2): return HAIR_S                                   # 가는 눈썹
        if y == 2 and x in (5, 6): return (120, 130, 160)
        if y == 3:
            if x == 1: return (250, 248, 246)
            if x == 2: return (130, 90, 200)                                       # 보랏빛 눈
            if x == 5: return CYAN                                                 # 빛나는 청록 눈
            if x == 6: return (214, 230, 240)
        if y == 4 and x == 1: return (240, 196, 196)                               # 볼 홍조
        if y == 5 and x in (3, 4): return (176, 28, 52)                            # 붉은 입술
        if frost:
            if (x, y) in ((6, 4), (5, 6), (6, 6), (4, 6), (6, 1)): return VEIN      # 가는 서리 결
            return FROST if (x + y) % 4 else FROST_S
        return SKIN if (x + y) % 5 else SKIN_S

    def head(k, x, y, w, h):
        if k == "north": return face(x, y)
        if k == "bottom": return SKIN
        return hair(x, y, len(k))
    paint(T, 0, 0, 8, 8, 8, head)

    def bodice(k, x, y, w, h):
        if k == "north" and y < 4 and abs(x - 3.5) < (4 - y) * 0.75: return SKIN   # V 깃
        if k == "north" and y < 5 and abs(x - 3.5) < (5 - y) * 0.75 + 0.6: return GOLD   # 깃 테두리
        if y == 7 and k not in ("top", "bottom"): return GOLD                      # 금빛 허리띠
        if k == "top": return RED_D
        c = RED if y < 7 else RED_D
        return RED_L if (k == "north" and x in (2, 5) and 1 <= y <= 6) else c       # 가슴선 주름
    paint(T, 16, 16, 8, 12, 4, bodice)
    paint(T, 40, 16, 3, 12, 4, lambda k, x, y, w, h: SKIN if (y >= 10 or k == "bottom") else (RED_D if y < 2 else (32, 20, 30) if (x + y) % 6 else (60, 36, 52)))   # 긴 소매, 흰 손
    paint(T, 0, 16, 4, 12, 4, lambda k, x, y, w, h: (20, 14, 20) if y >= 10 else (60, 20, 34))   # 다리 (드레스 아래 검은 신)

    def gown(k, x, y, w, h):
        if y == h - 1 and k not in ("top", "bottom"): return GOLD                  # 금빛 단
        if k in ("top", "bottom"): return RED_D
        fold = x % 3 == 0                                                          # 세로 주름
        c = mix(RED, RED_D, y / h * 0.8)
        return tone(c, -14) if fold else c
    paint(T, 0, 32, 9, 13, 5, gown)

    def hair_back(k, x, y, w, h):
        if k in ("north", "south") and y >= h - 2 and (x * 7) % 3 == 0: return None   # 끝이 가지런하지 않게
        return hair(x, y, 20)
    paint(T, 28, 32, 8, 14, 1, hair_back)
    paint(T, 52, 32, 2, 8, 1, lambda k, x, y, w, h: hair(x, y, 30))                # 얼굴 옆 머리 타래
    paint(T, 46, 32, 1, 4, 1, lambda k, x, y, w, h: (80, 70, 90) if y == 0 else ANT)   # 검은 가지 관
    paint(T, 46, 44, 2, 3, 2, lambda k, x, y, w, h: CYAN if (x + y) % 2 else CYAN_D)   # 지팡이 보석 (푸른 불꽃)
    paint(T, 58, 32, 1, 24, 1, lambda k, x, y, w, h: (196, 200, 214) if y % 7 == 0 else (48, 34, 42))   # 지팡이: 검은 나무에 은테

    def mantle(k, x, y, w, h):                                                     # 털 망토: 끝이 밝은 덥수룩한 털
        n = vnoise(x * 1.1, y * 0.6, 1.0, 9617)
        if k in ("west", "east", "north", "south") and y == h - 1 and n < 0.35: return None
        return FURL if n > 0.68 else FURC if n > 0.3 else (26, 22, 28)
    paint(T, 0, 50, 11, 3, 6, mantle)
    save(T, "hel")


def odin():
    """오딘 (WHumanoidModel ODIN 64x64): 황금 갑옷·두 뿔 황금 투구·긴 흰 수염·외눈 안대·푸른 망토·창 궁니르."""
    T = Tex(64, 64, 9702)
    GOLD, GOLD_D, GOLD_L = (214, 168, 60), (150, 108, 34), (250, 222, 130)
    BLUE, BLUE_D = (40, 60, 132), (26, 38, 88)
    SKIN, SKIN_D, WHITE, WHITE_S = (214, 176, 146), (176, 136, 110), (236, 236, 240), (196, 198, 206)
    LEATHER = (60, 40, 30)

    def gold(x, y, salt=0):
        n = vnoise(x, y, 2.5, 9702 + salt)
        return GOLD_L if n > 0.78 else GOLD_D if n < 0.22 else GOLD

    def face(x, y):
        if y in (0, 1): return WHITE if y == 0 else (WHITE if x in (0, 7) else SKIN_D)    # 흰 머리, 이마 주름
        if y == 2 and x in (1, 2): return WHITE_S                                          # 흰 눈썹
        if y == 2 and x in (5, 6): return LEATHER                                         # 안대 끈
        if y == 3 and x == 1: return (240, 240, 236)
        if y == 3 and x == 2: return (70, 110, 190)                                       # 남은 푸른 눈
        if y in (3, 4) and x in (5, 6): return (24, 18, 16)                               # 안대
        if y == 3 and x == 7: return LEATHER
        if y == 4 and x in (3, 4): return SKIN_D                                          # 코
        if y >= 5: return WHITE if (x + y) % 3 else WHITE_S                               # 수염
        if x in (0, 7): return WHITE                                                      # 옆머리
        return SKIN
    def head(k, x, y, w, h):
        if k == "north": return face(x, y)
        if k == "bottom": return WHITE_S
        return WHITE if (x * 3 + y) % 5 else WHITE_S
    paint(T, 0, 0, 8, 8, 8, head)

    def body(k, x, y, w, h):
        if y == 7 and k not in ("top", "bottom"): return GOLD_L if (k == "north" and x in (3, 4)) else LEATHER   # 가죽 띠와 금 고리
        if y >= 8:
            if k == "north" and 2 <= x <= 5: return (180, 176, 168) if x not in (2, 5) else (150, 146, 140)   # 앞자락
            return BLUE
        if k == "north":
            if x in (3, 4) and y >= 2: return GOLD_D                                       # 가슴판 가운데 골
            if y in (2, 5) and x in (1, 2, 5, 6): return GOLD_L                            # 가슴·배 갑옷 마디
            if y == 0: return GOLD_L
        return gold(x, y, 1)
    paint(T, 16, 16, 8, 12, 4, body)
    paint(T, 40, 16, 4, 12, 4, lambda k, x, y, w, h: (gold(x, y, 2) if (y < 2 or y >= 6) else BLUE) if k != "bottom" else GOLD_D)   # 어깨·건틀릿 금, 소매 푸름
    paint(T, 0, 16, 4, 12, 4, lambda k, x, y, w, h: GOLD_D if (y == 11 or k == "bottom") else (gold(x, y, 3) if y >= 6 else BLUE if y > 0 else LEATHER))   # 푸른 바지, 금 정강이받이

    def helm(k, x, y, w, h):
        if k == "north" and x == 4 and y >= 1: return GOLD_D                               # 코가리개
        if k in ("north", "south", "west", "east") and y == h - 1: return GOLD_D            # 투구 테
        if k in ("north", "south", "west", "east") and y == 1 and x % 3 == 0: return GOLD_L  # 장식 못
        return gold(x, y, 4)
    paint(T, 0, 32, 9, 3, 9, helm)
    paint(T, 36, 32, 1, 5, 1, lambda k, x, y, w, h: GOLD if y > 1 else GOLD_L)             # 뿔 뿌리
    paint(T, 40, 32, 1, 4, 1, lambda k, x, y, w, h: GOLD_L if y < 2 else GOLD)            # 뿔 끝
    paint(T, 0, 44, 8, 5, 1, lambda k, x, y, w, h: None if (y == h - 1 and x in (0, 7)) else (WHITE if (x + y) % 3 else WHITE_S))   # 긴 흰 수염

    def cape(k, x, y, w, h):
        if k in ("north", "south") and (x in (0, w - 1) or y == h - 1): return GOLD_D      # 금빛 테두리
        n = vnoise(x * 0.8, y * 0.2, 1.5, 9703)
        return BLUE_D if n < 0.4 else BLUE
    paint(T, 18, 44, 10, 18, 1, cape)
    paint(T, 44, 38, 5, 3, 5, lambda k, x, y, w, h: GOLD_L if (k == "top" and (x + y) % 3 == 0) or (y == 0 and k != "bottom") else gold(x, y, 5))   # 어깨받이
    paint(T, 60, 0, 1, 28, 1, lambda k, x, y, w, h: GOLD if y < 3 or y % 9 == 0 else (60, 90, 170))   # 창대: 푸른 자루에 금테
    paint(T, 40, 0, 4, 1, 1, lambda k, x, y, w, h: GOLD_L)                                 # 창날 밑 가로대
    paint(T, 32, 0, 1, 6, 3, lambda k, x, y, w, h: None if (y == 0 and x != 1 and k in ("west", "east")) else (236, 236, 244) if x == 1 or k in ("north", "south") else (196, 200, 214))   # 은빛 창날
    save(T, "odin")


if __name__ == "__main__":
    fenrir(); hel(); odin()
